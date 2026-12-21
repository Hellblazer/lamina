# SPDX-License-Identifier: AGPL-3.0-or-later
"""Offline archive and archive-check regressions using synthetic records only."""

import hashlib
import io
import os
import runpy
import shutil
import subprocess
import tempfile
import unittest
from argparse import Namespace
from pathlib import Path
from unittest.mock import patch

from audit_sessions import check_session

archive = runpy.run_path(str(Path(__file__).with_name("audit-archive")))


class ArchiveTest(unittest.TestCase):
    def test_guarded_sql_failure_reports_its_status_without_leaking_output(self):
        payload = "synthetic transcript contents"
        sql = f"INSERT INTO transcripts VALUES ('{payload}');"
        for detail, expected in (
            ("unknown SQL error", "could not write Dolt SQL exited with status 17."),
            ("subquery returned more than one row",
             "could not write Dolt SQL exited with status 17. An archive safety check failed."),
        ):
            with self.subTest(detail=detail):
                failure = subprocess.CompletedProcess(
                    ["dolt"], 17, stdout=payload, stderr=f"Error while executing {sql}: {detail}")
                with patch("subprocess.run", return_value=failure), self.assertRaises(SystemExit) as error:
                    archive["dolt"]("sql", "-r", "csv", stdin=sql, failure="could not write")
                self.assertEqual(expected, str(error.exception))

    def test_unusual_json_keeps_line_numbers_and_encodes_as_utf8(self):
        records = ['null', '["text"]', '42', '"a"', '{"type":"user","message":{"content":"\\ud800"}}',
                   '{"type":"assistant","message":{"content":[null]}}', 'invalid']
        records.append('{"type":"user","message":{"content":0}}')
        data = ("\n".join(records) + "\n").encode()
        sql = archive["index_sql"]("abc", data)
        sql.encode("utf-8")
        for n, record in enumerate(records, 1):
            self.assertIn(f"('abc', {n}, 'raw', '', " + archive["esc"](record) + ")", sql)

    def test_valid_unicode_and_nested_content(self):
        self.assertEqual(("text", "", "λ"), archive["render"](
            '{"type":"user","message":{"content":[{"type":"text","text":"λ"}]}}'))

    def test_only_unchanged_snapshot_records_are_legacy(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            f = root / "round-1.md"
            f.write_bytes(b"header\r\nbody\r\n")
            with patch("subprocess.check_output", return_value=""):
                self.assertFalse(archive["legacy_record"](root, f))
            for text, legacy in [("header\nbody\n", True), ("header\nchanged", False),
                                 ("header\u2028body", False), ("header\nbody\n\n", False)]:
                f.write_text(text)
                with patch("subprocess.check_output", side_effect=["round-1.md\n", "header\nbody\n"]):
                    self.assertEqual(legacy, archive["legacy_record"](root, f))

    def test_blank_line_closes_header_and_deep_input_does_not_hide_valid_session(self):
        sid = "12345678-0000-4000-8000-0123456789ab"
        event = ('{"sessionId":"' + sid + '"}').encode()
        with tempfile.TemporaryDirectory() as d:
            f = Path(d) / "round-1.md"
            for separator in ("\n \t\n", "\n\n", "\u2028"):
                f.write_text("round: 1" + separator + "session-id: " + sid + "\n")
                self.assertIn("session-id", check_session(f, "audit-role", event))
            f.write_text("session-id: " + sid + "\n\n")
            deep = b"[" * 10000 + b"]" * 10000
            self.assertEqual("raw", archive["render"](deep.decode())[0])
            self.assertIsNone(check_session(f, "audit-role", deep + b"\n" + event))

    def test_session_required_per_role(self):
        sid = "12345678-0000-4000-8000-0123456789ab"
        data = ('{"sessionId":"' + sid + '"}').encode()
        with tempfile.TemporaryDirectory() as d:
            f = Path(d) / "round-1-grade.md"
            f.write_text("title: example\n\nno header ids\n")
            for role, field in (("audit-role", "session-id"), ("result-auditor", "grading-session"),
                                ("codex-call", "grading-session-2")):
                self.assertIn(field, check_session(f, role, data))
            f.write_text("grading-session: " + sid + "\n\n")
            self.assertIsNone(check_session(f, "result-auditor", data))
            self.assertIn("grading-session-2", check_session(f, "codex-call", data))
            self.assertIn("does not uniquely match", check_session(f, "result-auditor", b"{}"))



@unittest.skipUnless(shutil.which("dolt"), "offline archive tests need Dolt")
class ArchiveRetryTest(unittest.TestCase):
    data = b'{"type":"user","message":{"content":"escaped \\\"quote\\\" and \\nnewline"}}\n{}\n'
    sha = hashlib.sha256(data).hexdigest()
    other_sha = "a" * 64

    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        root = Path(tmp.name)
        self.db = root / "fixture"
        self.db.mkdir()
        home = root / "home"
        home.mkdir()
        self.env = {
            key: value for key, value in os.environ.items()
            if not key.startswith(("DOLT_", "LAMINA_AUDITS_"))
        }
        self.env.update(HOME=str(home), DOLT_ROOT_PATH=str(home), DOLT_DISABLE_EVENT_FLUSH="true",
                        DOLT_DISABLE_VERSION_CHECKS="true", LAMINA_AUDITS_DB=str(self.db),
                        PYTHONDONTWRITEBYTECODE="1")
        self.source = root / "fixture, quote's.jsonl"
        self.source.write_bytes(self.data)
        self.run_dolt("init", "--name", "Fixture Author", "--email", "fixture@example.invalid")
        self.sql("""
            CREATE TABLE transcripts (
                sha256 CHAR(64) PRIMARY KEY, registration VARCHAR(128), round_no INT,
                grader VARCHAR(128), model VARCHAR(128), source VARCHAR(255),
                bytes BIGINT, archived_at DATETIME, transcript LONGBLOB
            );
            CREATE TABLE transcript_lines (
                sha256 CHAR(64) NOT NULL, line_no INT NOT NULL,
                kind VARCHAR(64) NOT NULL, tool VARCHAR(128) NOT NULL, text LONGTEXT NOT NULL,
                PRIMARY KEY (sha256, line_no)
            );
            CREATE TABLE other_table (id INT PRIMARY KEY);
            CALL DOLT_COMMIT('-Am', 'fixture schema');
        """)

    def run_dolt(self, *args, stdin=None):
        result = subprocess.run(["dolt", *args], cwd=self.db, env=self.env, input=stdin,
                                capture_output=True, text=True)
        self.assertEqual(0, result.returncode, result.stderr or result.stdout)
        return result.stdout.strip()

    def sql(self, sql):
        return self.run_dolt("sql", "-r", "csv", stdin=sql)

    def snapshot(self):
        return self.sql("""
            SELECT DOLT_HASHOF('HEAD'), DOLT_HASHOF_DB('STAGED'), DOLT_HASHOF_DB('WORKING');
        """).splitlines()[-1].split(",")

    def pending_archive(self):
        self.sql(
            f"INSERT INTO transcripts VALUES ('{self.sha}', 'fixture-id', 2, 'audit-role', 'fixture-model', "
            f"{archive['esc'](self.source.name)}, {len(self.data)}, '2026-11-30 00:00:00', X'{self.data.hex()}');"
            + archive["index_sql"](self.sha, self.data)
        )

    def invoke_archive(self):
        script = Path(__file__).with_name("audit-archive").resolve()
        return subprocess.run(
            [str(script), "archive", "--registration", "fixture-id", "--round", "2",
             "--grader", "audit-role", "--model", "fixture-model", "--local-only", str(self.source)],
            cwd=self.db, env=self.env, capture_output=True, text=True)

    def assert_recovers(self):
        before = self.snapshot()
        recovered = self.invoke_archive()
        self.assertEqual(0, recovered.returncode, recovered.stderr)
        head, staged, working = self.snapshot()
        self.assertNotEqual(before[0], head)
        self.assertEqual(before[2], staged)
        self.assertEqual(before[2], working)
        self.assertIn(f"transcript: {self.sha} dolt:{head} audit-role fixture-model", recovered.stdout)
        self.assertIn("nothing to commit", self.run_dolt("status"))
        self.sql("INSERT INTO other_table VALUES (10); CALL DOLT_COMMIT('-am', 'later unrelated commit');")
        after_later_commit = self.snapshot()
        retry = self.invoke_archive()
        self.assertEqual(0, retry.returncode, retry.stderr)
        self.assertEqual(recovered.stdout, retry.stdout)
        self.assertEqual(after_later_commit, self.snapshot())

    def assert_dirty_refusal(self):
        before = self.snapshot()
        refused = self.invoke_archive()
        self.assertNotEqual(0, refused.returncode)
        self.assertIn("working set is dirty", refused.stderr)
        self.assertEqual("", refused.stdout)
        self.assertEqual(before, self.snapshot())

    def test_commits_a_fresh_archive_and_reuses_its_commit_on_retry(self):
        first = self.invoke_archive()
        self.assertEqual(0, first.returncode, first.stderr)
        before = self.snapshot()
        self.assertIn(f"transcript: {self.sha} dolt:{before[0]} audit-role fixture-model", first.stdout)
        self.assertIn("nothing to commit", self.run_dolt("status"))
        retry = self.invoke_archive()
        self.assertEqual(0, retry.returncode, retry.stderr)
        self.assertEqual(first.stdout, retry.stdout)
        self.assertEqual(before, self.snapshot())

    def archive_args(self, *, local_only=True):
        return Namespace(registration="fixture-id", round=2, grader="audit-role", model="fixture-model",
                         local_only=local_only, file=str(self.source))

    def assert_checks_stored_bytes_after_commit(self):
        before = self.snapshot()

        def wrong_stored_sha(sha):
            self.assertEqual(self.sha, sha)
            self.assertNotEqual(before[0], self.snapshot()[0])
            return self.other_sha

        def unexpected_push():
            self.fail("archive attempted to push after a read-back mismatch")

        archive_impl = archive["archive_locked"].__globals__
        overrides = {"DB": self.db, "stored_sha": wrong_stored_sha, "push_archive": unexpected_push}
        with patch.dict(os.environ, self.env, clear=True), patch.dict(archive_impl, overrides):
            with patch("sys.stdout", new_callable=io.StringIO) as stdout:
                with self.assertRaisesRegex(SystemExit, "stored transcript does not hash to its key"):
                    archive["archive"](self.archive_args(local_only=False))
                self.assertEqual("", stdout.getvalue())

    def test_clean_commit_checks_stored_bytes_before_push_or_reference(self):
        self.assert_checks_stored_bytes_after_commit()

    def test_recovery_commit_checks_stored_bytes_before_push_or_reference(self):
        self.pending_archive()
        self.assert_checks_stored_bytes_after_commit()

    def test_refuses_to_commit_when_staging_omits_the_line_index(self):
        before = self.snapshot()
        archive_impl = archive["archive_locked"].__globals__
        actual_dolt = archive_impl["dolt"]

        def stage_only_transcript(*args, stdin=None, **kwargs):
            if stdin is not None:
                original = "CALL DOLT_ADD('transcripts', 'transcript_lines');"
                self.assertIn(original, stdin)
                stdin = stdin.replace(original, "CALL DOLT_ADD('transcripts');")
            return actual_dolt(*args, stdin=stdin, **kwargs)

        with patch.dict(os.environ, self.env, clear=True), patch.dict(
                archive_impl, {"DB": self.db, "dolt": stage_only_transcript}):
            with self.assertRaisesRegex(SystemExit, "could not write"):
                archive["archive"](self.archive_args())
        self.assertEqual(before, self.snapshot())

    def assert_refuses_race(self, staged):
        self.sql("DROP TABLE transcript_lines; CALL DOLT_COMMIT('-am', 'legacy fixture schema');")
        archive_impl = archive["archive_locked"].__globals__
        actual_query = archive_impl["query"]
        raced = None

        def race_after_preflight(sql):
            nonlocal raced
            result = actual_query(sql)
            if raced is None:
                self.sql("INSERT INTO other_table VALUES (44);")
                if staged:
                    self.run_dolt("add", "other_table")
                raced = self.snapshot()
            return result

        with patch.dict(os.environ, self.env, clear=True), patch.dict(
                archive_impl, {"DB": self.db, "query": race_after_preflight}):
            with self.assertRaisesRegex(SystemExit, "could not write"):
                archive["archive"](self.archive_args())
        self.assertIsNotNone(raced)
        self.assertEqual(raced, self.snapshot())

    def test_refuses_a_working_change_after_the_clean_preflight(self):
        self.assert_refuses_race(staged=False)

    def test_refuses_a_staged_change_after_the_clean_preflight(self):
        self.assert_refuses_race(staged=True)

    def test_refuses_a_lossy_source_filename_on_recovery(self):
        self.sql("ALTER TABLE transcripts MODIFY COLUMN source CHAR(255); "
                 "CALL DOLT_COMMIT('-am', 'fixture with padded source');")
        self.pending_archive()
        self.source = self.source.with_name(self.source.name + " ")
        self.source.write_bytes(self.data)
        self.assert_dirty_refusal()

    def test_rolls_back_a_lossy_source_filename(self):
        self.sql("ALTER TABLE transcripts MODIFY COLUMN source CHAR(255); "
                 "CALL DOLT_COMMIT('-am', 'fixture with padded source');")
        self.source = self.source.with_name(self.source.name + " ")
        self.source.write_bytes(self.data)
        before = self.snapshot()
        refused = self.invoke_archive()
        self.assertNotEqual(0, refused.returncode)
        self.assertIn("could not write", refused.stderr)
        self.assertEqual("", refused.stdout)
        self.assertEqual(before, self.snapshot())

    def test_bootstraps_the_line_index_for_a_clean_archive(self):
        self.sql("DROP TABLE transcript_lines; CALL DOLT_COMMIT('-am', 'legacy fixture schema');")
        first = self.invoke_archive()
        self.assertEqual(0, first.returncode, first.stderr)
        self.assertIn("nothing to commit", self.run_dolt("status"))
        self.assertEqual("2", self.sql("SELECT COUNT(*) FROM transcript_lines;").splitlines()[-1])
        retry = self.invoke_archive()
        self.assertEqual(0, retry.returncode, retry.stderr)
        self.assertEqual(first.stdout, retry.stdout)

    def test_recovers_unstaged_archive(self):
        self.pending_archive()
        self.assert_recovers()

    def test_recovers_staged_archive(self):
        self.pending_archive()
        self.run_dolt("add", "transcripts", "transcript_lines")
        self.assert_recovers()

    def test_refuses_unrelated_table_and_schema_changes(self):
        self.pending_archive()
        for mutation, reverse in [
            ("INSERT INTO other_table VALUES (1);", "DELETE FROM other_table;"),
            ("CREATE TABLE another_table (id INT PRIMARY KEY);", "DROP TABLE another_table;"),
            ("ALTER TABLE transcripts ADD COLUMN extra INT;", "ALTER TABLE transcripts DROP COLUMN extra;"),
            ("ALTER TABLE transcript_lines ADD INDEX extra (kind);", "ALTER TABLE transcript_lines DROP INDEX extra;"),
        ]:
            with self.subTest(mutation=mutation):
                self.sql(mutation)
                self.assert_dirty_refusal()
                self.sql(reverse)

    def test_refuses_unrelated_id_and_inexact_candidate(self):
        self.pending_archive()
        original = self.snapshot()
        for mutation in [
            f"INSERT INTO transcript_lines VALUES ('{self.other_sha}', 1, 'raw', '', 'unrelated');",
            f"UPDATE transcript_lines SET text='tampered' WHERE sha256='{self.sha}' AND line_no=1;",
            f"UPDATE transcripts SET grader='another-role' WHERE sha256='{self.sha}';",
            f"UPDATE transcripts SET source='another-source' WHERE sha256='{self.sha}';",
            f"UPDATE transcripts SET bytes=0 WHERE sha256='{self.sha}';",
            f"UPDATE transcripts SET archived_at=NULL WHERE sha256='{self.sha}';",
            f"UPDATE transcripts SET transcript=X'1234' WHERE sha256='{self.sha}';",
        ]:
            with self.subTest(mutation=mutation):
                self.sql(mutation)
                self.assert_dirty_refusal()
                self.run_dolt("reset", "--hard")
                self.pending_archive()
                self.assertEqual(original, self.snapshot())

    def test_refuses_an_uncommitted_initial_index_schema(self):
        self.sql("DROP TABLE transcript_lines; CALL DOLT_COMMIT('-am', 'legacy fixture schema');")
        self.sql("""
            CREATE TABLE transcript_lines (
                sha256 CHAR(64) NOT NULL, line_no INT NOT NULL,
                kind VARCHAR(64) NOT NULL, tool VARCHAR(128) NOT NULL, text LONGTEXT NOT NULL,
                PRIMARY KEY (sha256, line_no)
            );
        """)
        self.pending_archive()
        self.assert_dirty_refusal()

    def test_refuses_unrelated_staged_data_with_exact_working_data(self):
        self.pending_archive()
        self.sql("INSERT INTO other_table VALUES (1);")
        self.run_dolt("add", "transcripts", "transcript_lines", "other_table")
        self.sql("DELETE FROM other_table;")
        self.assert_dirty_refusal()

    def test_refuses_unrelated_working_data_with_exact_staged_data(self):
        self.pending_archive()
        self.run_dolt("add", "transcripts", "transcript_lines")
        self.sql("INSERT INTO other_table VALUES (1);")
        self.assert_dirty_refusal()


if __name__ == "__main__":
    unittest.main()
