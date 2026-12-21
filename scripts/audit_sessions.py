# SPDX-License-Identifier: AGPL-3.0-or-later
"""Match declared audit session UUIDs to the archived records that identify them."""

import json
import re


SESSION = re.compile(r"[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}")


def session_ids(data):
    ids = set()
    for line in data.split(b"\n"):
        try:
            row = json.loads(line)
        except (ValueError, RecursionError):
            continue
        if not isinstance(row, dict):
            continue
        candidates = [row.get("sessionId")]
        if row.get("type") == "thread.started":
            candidates.append(row.get("thread_id"))
        elif row.get("type") == "session_meta" and isinstance(row.get("payload"), dict):
            candidates.append(row["payload"].get("id"))
        ids.update(v for v in candidates if isinstance(v, str) and SESSION.fullmatch(v))
    return ids


def check_session(file, role, data):
    field = {"audit-role": "session-id", "result-auditor": "grading-session",
             "codex-call": "grading-session-2"}.get(role)
    if not field:
        return None
    declared = []
    # Match LedgerSessionTest.readFields. A whitespace-only line ends the header.
    for line in file.read_text(encoding="utf-8").split("\n"):
        if not line.strip():
            break
        if line.startswith(field + ": "):
            declared.append(line[len(field) + 2:].strip())
    if len(declared) != 1 or not SESSION.fullmatch(declared[0]):
        return f"{field} must name exactly one platform session UUID"
    ids = session_ids(data)
    if ids != {declared[0]}:
        return f"archived {role} transcript does not uniquely match {field} {declared[0]} (found {sorted(ids)})"
    return None
