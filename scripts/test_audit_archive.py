# SPDX-License-Identifier: AGPL-3.0-or-later
"""Offline regressions for the private archive checker. Uses synthetic records only."""

import runpy
import tempfile
import unittest
from unittest.mock import patch
from pathlib import Path

from audit_sessions import check_session

archive = runpy.run_path(str(Path(__file__).with_name("audit-archive")))


class ArchiveTest(unittest.TestCase):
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


if __name__ == "__main__":
    unittest.main()
