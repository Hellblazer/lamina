# SPDX-License-Identifier: AGPL-3.0-or-later
"""Offline tests. All CLIs, rollouts and audit records are temporary fixtures."""
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

from audit_sessions import check_session, session_ids

SCRIPTS = Path(__file__).resolve().parent
ID = "11111111-1111-1111-1111-111111111111"
OTHER = "22222222-2222-2222-2222-222222222222"


class LedgerTools(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.tmp = Path(temporary.name).resolve()
        self.root = self.tmp / "evidence packet"
        self.root.mkdir()
        self.tools = self.root / "scripts"
        self.tools.mkdir()
        self.env = dict(PATH=os.environ["PATH"], HOME=str(self.tmp), CODEX_HOME=str(self.tmp / "codex"),
                        GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull,
                        LAMINA_AUDITS_DB=str(self.tmp / "audit"), CODEX_BIN=str(self.tmp / "fake-codex"))
        self.call("git", "init", "-q")
        for script in ("codex-call", "codex-call-rollout", "ledger-pre-push", "ledger-hook"):
            shutil.copy2(SCRIPTS / script, self.tools / script)
        self.out = self.tmp / "result.md"

    def call(self, *args, stdin="", ok=True):
        result = subprocess.run(args, cwd=self.root, env=self.env, input=stdin, text=True, capture_output=True, timeout=15)
        self.assertEqual(ok, result.returncode == 0, result.stderr or result.stdout)
        return result

    def fake(self, path, body):
        path.write_text("#!/usr/bin/env python3\n" + body)
        path.chmod(0o700)

    def rollout(self, mode="read-only", cwd=None):
        folder = Path(self.env["CODEX_HOME"]) / "sessions/2026/01/01"
        folder.mkdir(parents=True, exist_ok=True)
        path = folder / f"rollout-now-{ID}.jsonl"
        base = str(cwd or self.root)
        rows = [{"type": "session_meta", "payload": {"id": ID, "cwd": base}},
                {"type": "turn_context", "payload": {"sandbox_policy": {"type": mode}, "cwd": base}}]
        path.write_text("".join(json.dumps(r) + "\n" for r in rows))
        return path

    def test_rollout_rejects_wrong_root_writable_duplicate_and_malformed(self):
        cli = self.tools / "codex-call-rollout"
        args = (cli, ID, self.root)
        self.call(*args, ok=False)
        self.rollout("workspace-write")
        self.call(*args, ok=False)
        self.rollout(cwd=self.tmp)
        self.call(*args, ok=False)
        path = self.rollout()
        self.assertEqual(str(path), self.call(*args).stdout.strip())
        duplicate = path.with_name(f"rollout-other-{ID}.jsonl")
        shutil.copyfile(path, duplicate)
        self.call(*args, ok=False)
        duplicate.unlink()
        with path.open("a") as f:
            f.write("[]\n")
        self.call(*args, ok=False)

    def test_blind_invocation_and_resume_gate(self):
        path = self.rollout()
        self.fake(Path(self.env["CODEX_BIN"]), f"""import json, sys
from pathlib import Path
Path(sys.argv[sys.argv.index('-o') + 1]).write_text(json.dumps(sys.argv[1:]))
print(json.dumps({{'type':'thread.started','thread_id':'{ID}'}}, separators=(',',':')))
""")
        cmd = (self.tools / "codex-call", "-o", self.out)
        self.call(*cmd, "--blind", "-", stdin="check synthetic evidence")
        args = json.loads(self.out.read_text())
        for flag in ("--ignore-user-config", "--ignore-rules", "read-only", "hooks", "plugins", "never"):
            self.assertIn(flag, args)
        self.assertEqual(str(path), Path(str(self.out) + ".rollout").read_text().strip())
        self.assertEqual(ID, Path(str(self.out) + ".session").read_text().strip())
        self.call(*cmd, "--blind", "-r", ID, "resume", ok=False)
        (self.root / "AGENTS.md").touch()
        self.call(*cmd, "--blind", "grade", ok=False)
        self.rollout("workspace-write")
        self.call(*cmd, "-r", ID, "resume", ok=False)

    def isolated_cli(self):
        # Use a fixture policy directory even on a host with real managed settings.
        wrapper = self.tmp / "runner"
        self.fake(wrapper, f"""import runpy, sys
from pathlib import Path
cli = runpy.run_path({str(SCRIPTS / "claude-result-auditor")!r})
sys.exit(cli['main']([Path.home()]))
""")
        return wrapper

    def test_managed_hooks_and_plugins_prevent_startup(self):
        import runpy
        policy = runpy.run_path(str(SCRIPTS / "claude-result-auditor"))["check_policy"]
        settings = self.tmp / "managed-settings.json"
        settings.write_text('{"channelsEnabled": true, "allowedChannelPlugins": []}')
        self.assertTrue(policy(self.tmp))
        dropins = self.tmp / "managed-settings.d"
        dropins.mkdir()
        for path in (dropins / "policy.json", settings, self.tmp / "managed-mcp.json"):
            for text in ('{"hooks": {}}', '{"enabledPlugins": {}}', 'invalid'):
                path.write_text(text)
                self.assertFalse(policy(self.tmp))
                # Missing inputs and binary must not be consulted before this rejection.
                result = self.call(self.isolated_cli(), "--verified-isolation", "missing", self.root, "missing", ok=False)
                self.assertIn("unverified managed configuration", result.stderr)
            path.unlink()

    def test_claude_blind_review_has_no_tools_or_inherited_files(self):
        fake = self.tmp / "fake-claude"
        self.env["CLAUDE_BIN"] = str(fake)
        self.fake(fake, """import json, os, sys
session = sys.argv[sys.argv.index("--session-id") + 1]
case = os.environ.get("FAKE_CASE")
data = [sys.argv[1:], os.listdir(), json.load(sys.stdin)]
if case == "hook":
    print(json.dumps(dict(type="system", subtype="hook_started", session_id=session)))
if case != "no-init":
    print(json.dumps(dict(type="system", subtype="init", session_id=session,
        tools=["Read"] if case == "tools" else [], mcp_servers=["one"] if case == "server" else [],
        plugins=["plugin"] if case == "plugin" else [], skills=["skill"] if case == "skills" else [])))
if case == "duplicate":
    print('{"type":"system","type":"rate_limit_event","session_id":"' + session + '"}')
if case == "tool":
    print(json.dumps(dict(type="assistant", session_id=session, message=dict(content=[dict(type="tool_use")]))))
if case != "missing":
    print(json.dumps(dict(type="result", subtype="success", result=json.dumps(data), is_error=case=="error",
                          session_id="other" if case=="other" else session)))
if case == "malformed":
    print("no")
if case == "failed":
    sys.exit(1)
""")
        brief = self.tmp / "brief"
        brief.write_text("same question")
        (self.root / "facts.txt").write_text("only this")
        (self.root / "unlisted").write_text("withheld")
        cmd = (self.isolated_cli(), brief, self.root)
        # No evidence goes to the CLI until the coordinator has verified the runner.
        self.assertIn("verified-isolation", self.call(*cmd, "facts.txt", ok=False).stderr)
        cmd = (*cmd, "--verified-isolation")
        result = self.call(*cmd, "facts.txt")
        flags, files, supplied = json.loads(json.loads(result.stdout.splitlines()[-1])["result"])
        self.assertEqual([], files)
        self.assertEqual({"brief": "same question", "evidence": {"facts.txt": "only this"}}, supplied)
        self.assertEqual("", flags[flags.index("--tools") + 1])
        for required in ("--safe-mode", "--strict-mcp-config", "--disable-slash-commands", "--system-prompt"):
            self.assertIn(required, flags)
        self.assertNotIn("--resume", flags)
        second = json.loads(json.loads(self.call(*cmd, "facts.txt").stdout.splitlines()[-1])["result"])[0]
        self.assertNotEqual(flags[flags.index("--session-id") + 1], second[second.index("--session-id") + 1])
        (self.root / "escape").symlink_to(brief)
        (self.root / "ledger.tsv").write_text("withheld")
        for name in ["escape", "../brief", "ledger.tsv", str(brief)]:
            self.call(*cmd, name, ok=False)

        for case in ("no-init", "duplicate", "hook", "tools", "server", "plugin", "skills", "tool", "other", "malformed", "missing", "error", "failed"):
            with self.subTest(case=case):
                self.env["FAKE_CASE"] = case
                self.assertEqual("", self.call(*cmd, "facts.txt", ok=False).stdout)

    def test_prior_verdicts_are_refused_before_claude_starts(self):
        fake = self.tmp / "fake-claude"
        self.env["CLAUDE_BIN"] = str(fake)
        self.fake(fake, "from pathlib import Path\n(Path.home() / 'launched').touch()\n")
        brief = self.tmp / "brief"
        brief.write_text("independent review")
        (self.root / "first.txt").write_text("unrelated evidence")
        cmd = (self.isolated_cli(), "--verified-isolation", brief, self.root, "first.txt")
        files = {name: "withheld" for name in (
            "ledger.tsv", "current-grades.tsv", "grades.tsv", "review.grade", "round-1-grade.md", "round-1-regrade.md",
            "confirmations/x/round-1-first-grading.md", "Grading/archive/report.txt", "proof/old-GRADES/a.tsv")}
        files.update({"renamed.md": "header\n  grade: B\n", "renamed2.md": "facts\n\tgrade-2: C\n",
                      "decision.txt": "\ufeffgrade-held: C", "notes.txt": "facts\nTranscript: private",
                      "other.tsv": "id\tgrade\twhy\n", "summary.txt": "id\tgrade\tclaim\tweakest\n"})
        for name, body in files.items():
            with self.subTest(name=name):
                path = self.root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(body, encoding="utf-8")
                (self.tmp / "launched").unlink(missing_ok=True)
                result = self.call(*cmd, name, ok=False)
                self.assertFalse((self.tmp / "launched").exists(), name)
                self.assertIn("withhold", result.stderr)
                self.assertEqual("", result.stdout)

    def launch_gate(self):
        """A fake grader that records being started and answers with a clean stream."""
        fake = self.tmp / "fake-claude"
        self.env["CLAUDE_BIN"] = str(fake)
        self.fake(fake, """import json, sys
from pathlib import Path
(Path.home() / 'launched').touch()
session = sys.argv[sys.argv.index("--session-id") + 1]
data = json.load(sys.stdin)
print(json.dumps(dict(type="system", subtype="init", session_id=session, tools=[], mcp_servers=[])))
print(json.dumps(dict(type="result", subtype="success", is_error=False, session_id=session,
                      result=json.dumps(data))))
""")
        brief = self.tmp / "brief"
        brief.write_text("independent review")
        return (self.isolated_cli(), "--verified-isolation", brief, self.root)

    def assert_withheld(self, cases):
        cmd = self.launch_gate()
        for name, body in cases:
            with self.subTest(name=name, body=body):
                path = self.root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(body, encoding="utf-8")
                (self.tmp / "launched").unlink(missing_ok=True)
                result = subprocess.run((*cmd, name), cwd=self.root, env=self.env, text=True,
                                        capture_output=True, timeout=15)
                path.unlink()
                self.assertFalse((self.tmp / "launched").exists(), "grader was started")
                self.assertNotEqual(0, result.returncode)
                self.assertIn("withhold", result.stderr)
                self.assertEqual("", result.stdout)

    def test_renamed_prose_and_markdown_verdicts_are_refused(self):
        bodies = (
            "**grade:** B", "**Grade**: B", "- grade: B", "* Grade-2: C", "> grade held: C", "### grade: B",
            "1. grade: B", "`grade`: B", "grade_held: C", "grade 2: C", "- Transcript: synthetic",
            "Final grade: B", "so the **grade**: **A** stands", "## Grade held\n\nReason: synthetic",
            "## **Grade**\n\nC", "The result-auditor graded B.", "Codex graded A on the same facts.")
        self.assert_withheld([("notes.md", "facts\n" + body + "\n") for body in bodies])

    def test_structured_grading_fields_are_refused(self):
        bodies = (
            "grader: synthetic", "grader-2: synthetic", "grading-session: x", "grading-session-2: x",
            "grading-record-2: x", "brief-received: x", "grading-finished-2: x", "- **grading_record**: x",
            '{"grade": "B"}', '{"id": 1, "grade-2":"C"}', "{'grade_held': 'C'}", '{"Transcript": "x"}',
            '{"text": "{\\"grade\\": \\"B\\"}"}')
        self.assert_withheld([("record.json", body + "\n") for body in bodies])

    def test_invisible_separators_do_not_hide_grading_material(self):
        bodies = (
            "gra\u200bde: B", "\u200egrade: B", "grade\u2060: B", "gra\u00adde: B", "gr\u034fade: B",
            "grade\ufe0f: B", "grade\uff1a B", "gr\x00ade: B", "gra\x0cde: B", "tran\u200dscript: x",
            "id\t\u200bgrade\twhy", "| id | gr\u200cade |")
        self.assert_withheld([("notes.txt", "facts\n" + body + "\n") for body in bodies])
        self.assert_withheld([(name, "facts\n") for name in (
            "gr\u200bade.md", "led\u200bger.tsv", "gra\u00adding/a.txt")])

    def test_alternate_table_headers_are_refused(self):
        bodies = (
            "| id | grade | why |", "| id | **Grade** |", "|grade|B|", "| Grade held | C |",
            "id,grade,why", '"id","Grade","why"', "id;grade-2;why", "id\tgrade-2\twhy", 'id\t"grade"\twhy',
            "id\tGrade held", "<tr><th>Grade</th></tr>")
        self.assert_withheld([("table.txt", body + "\n") for body in bodies])
        self.assert_withheld([("table.csv", "id, grade, why\n")])

    def test_grading_names_beside_benign_words_are_still_refused(self):
        self.assert_withheld([(name, "facts\n") for name in (
            "gradient-grades.md", "upgrade/regrade.md", "downgrade.md", "up\u200bgrade.md",
            "upgradeGrading.txt", "gradient.grade", "Gradient_GRADE_2.txt", "gradebook.csv")])

    def test_benign_words_reach_the_grader(self):
        cmd = self.launch_gate()
        files = {name: "facts\n" for name in (
            "gradient.txt", "upgrade-notes.md", "Gradients/run_2.tsv", "anterograde.txt",
            "degraded_input.csv", "retrograde/gradual.md", "upgrade2.txt")}
        files["words.md"] = (
            "upgrade: 2\ngradient: 0.5\n- **upgraded**: yes\n| gradient | upgrade |\nid\tgradient\tupgrade\n"
            "id,gradient,upgrade\n{\"gradient\": 1, \"upgrade\": 2}\nthe gradient graded away\n"
            "## Verdict\nverdict: PASS\n| Test | Verdict |\nmay be graded A only with a registration\n"
            "grade a claim, then record the grade, and stop\n## Grade rule\ncentigrade: 4\nstage: B\n")
        for name, body in files.items():
            path = self.root / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(body, encoding="utf-8")
        result = self.call(*cmd, *files)
        supplied = json.loads(json.loads(result.stdout.splitlines()[-1])["result"])
        self.assertEqual(files, supplied["evidence"])

    def test_malformed_utf8_is_named_without_a_traceback(self):
        cmd = self.launch_gate()
        (self.root / "good.txt").write_text("facts\n")
        (self.root / "bad.txt").write_bytes(b"ok\n" * 5000 + b"\xff\n")
        bad_brief = self.tmp / "bad-brief"
        bad_brief.write_bytes(b"ask \xc3")
        for label, args, offset in (
                ("bad.txt", (*cmd, "good.txt", "bad.txt"), 15000),
                ("brief", (cmd[0], cmd[1], bad_brief, self.root, "good.txt"), 4)):
            with self.subTest(label=label):
                result = self.call(*args, ok=False)
                self.assertFalse((self.tmp / "launched").exists())
                self.assertIn("not valid UTF-8", result.stderr)
                self.assertIn(label, result.stderr)
                self.assertIn(f"byte {offset}", result.stderr)
                self.assertNotIn("Traceback", result.stderr)
                self.assertEqual("", result.stdout)

    def test_role_specific_hook_context(self):
        for event in ("SessionStart", "SubagentStart"):
            result = self.call(self.tools / "ledger-hook", stdin=json.dumps({"hook_event_name": event}))
            hook = json.loads(result.stdout)["hookSpecificOutput"]
            self.assertEqual(event, hook["hookEventName"])
            if event == "SubagentStart":
                self.assertIn("independence", hook["additionalContext"])
                self.assertNotIn("ledger.tsv", hook["additionalContext"])
            else:
                self.assertIn("scripts/audit-archive check", hook["additionalContext"])

    def test_session_header_and_mixed_platform_ids(self):
        header = self.tmp / "record"
        header.write_text(f"grading-session-2: {ID}\n  \ngrading-session-2: {OTHER}\n")
        data = json.dumps({"type": "session_meta", "payload": {"id": ID}}).encode()
        self.assertIsNone(check_session(header, "codex-call", data))
        mixed = data + b"\nnull\n" + json.dumps({"sessionId": OTHER}).encode()
        self.assertEqual({ID, OTHER}, session_ids(mixed))
        self.assertIn("uniquely", check_session(header, "codex-call", mixed))
        self.assertIsNotNone(check_session(header, "audit-role", data))

    @unittest.skipUnless(shutil.which("bd"), "requires the optional Beads CLI")
    def test_beads_reinstall_preserves_the_ledger_hook(self):
        self.call("git", "config", "user.name", "Fixture")
        self.call("git", "config", "user.email", "fixture@example.invalid")
        self.call("bd", "init", "--non-interactive", "--prefix", "fixture")
        hook = self.root / ".beads/hooks/pre-push"
        hook.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(SCRIPTS.parent / ".beads/hooks/pre-push", hook)
        custom = hook.read_text().split("# --- BEGIN BEADS")[0]
        self.assertIn("scripts/ledger-pre-push", custom)
        for _ in range(2):
            self.call("bd", "hooks", "install", "--beads")
            self.assertTrue(hook.read_text().startswith(custom))
            self.assertTrue(os.access(hook, os.X_OK))

    def test_pre_push_resolves_the_linked_checkout_and_propagates_failure(self):
        def git(*args):
            return self.call("git", *args).stdout.strip()
        git("config", "user.name", "Fixture")
        git("config", "user.email", "fixture@example.invalid")
        git("config", "core.hooksPath", os.devnull)
        path = self.root / "docs/ledger/README.md"
        path.parent.mkdir(parents=True)
        path.write_text("baseline\n")
        git("add", "docs")
        git("commit", "-qm", "baseline")
        base = git("rev-parse", "HEAD")
        git("update-ref", "refs/remotes/origin/develop", base)
        path.write_text("proposal\n")
        git("commit", "-qam", "fixture")
        head = git("rev-parse", "HEAD")
        linked = self.tmp / "other checkout"
        git("worktree", "add", "--detach", "-q", str(linked), head)
        shutil.copytree(self.tools, linked / "scripts")
        self.root = linked
        self.env["GIT_DIR"] = git("rev-parse", "--absolute-git-dir")
        (Path(self.env["LAMINA_AUDITS_DB"]) / ".dolt").mkdir(parents=True)
        cmd = linked / "scripts/ledger-pre-push"
        update = f"HEAD {head} refs/heads/check {'0'*40}\n"
        self.fake(linked / "scripts/audit-archive", """import subprocess, sys
from pathlib import Path
root = subprocess.check_output(['git','-C',str(Path(__file__).parent),'rev-parse','--show-toplevel'], text=True).strip()
print(root)
sys.exit(0 if Path(root) == Path.cwd() and sys.argv[1:] == ['check'] else 1)
""")
        self.assertEqual(str(linked), self.call(cmd, stdin=update).stdout.strip())
        self.fake(linked / "scripts/audit-archive", "raise SystemExit(9)")
        self.assertEqual(9, self.call(cmd, stdin=update, ok=False).returncode)
        self.call(cmd, stdin=update.replace("0"*40, head))


if __name__ == "__main__":
    unittest.main()
