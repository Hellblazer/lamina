---
name: ledger-grade
description: Use when a confirmation round of a registered claim has passed and its grading bead is open, or when LedgerTest fails with "passed and has no result-auditor grade" or "needs a line transcript". Runs the two blind gradings (result-auditor and Codex), archives both transcripts privately, and commits the grade file and the ledger row.
---

# Grading a passed confirmation round

RDR-106 item 8 and docs/ledger/audit-role.md step 8. The session that grades is neither the producer of the claim nor
the audit role that ran the round. Two graders on different models grade the round without seeing each other's
verdict or any earlier grade; the result-auditor's grade is the one the ledger carries, unless the user holds another
after reading both.

Inputs: the registration id `<reg>`, the round `<k>`, the grading bead. `S` below is a fresh directory in this
session's scratchpad.

## 1. Write one brief for both graders

The brief names only committed records: the ledger row id, RDR-106 item 8, the registration file, the round's run
record and result file, the vault. It says:

- grade from the committed records only, and check each condition against the records, never against their claims
  about themselves;
- recompute the statistic and p-value from the result file; check the round's draws against the reserved range and
  the vault's confirmation rows; say whether the ledger row's claim wording matches what was confirmed;
- do not open `round-<k>-grade*.md` or read the ledger row's grade cell before reaching a verdict; read history with
  `git log --format='%h %ad'`, never with commit subjects, since a subject can state an earlier grade;
- for condition 3, when the run record carries a `transcript:` line (grader `audit-role`), the grading session
  extracts it beforehand with `scripts/audit-archive show <sha256> -o $S/run.jsonl` and names that file in the brief;
  the grader reads it for the session id, identity and the commands that ran the round, and compares them with the
  vault's exploration rows (graders run read-only and cannot reach the database themselves);
- on a regrade, or when the row is in dispute, the earlier gradings' transcripts are extracted the same way and named
  in the brief as earlier evidence, after the grader's own verdict: the grader reads them only once its verdict is
  written, and says where it differs and why;
- answer as: grade, condition-1..3 PASS or FAIL with file:line or commit evidence, p-value, claim-wording, numbered
  defects each saying whether it changes the grade, least-trusted link and its cheapest check, and a disclosure of
  anything it saw of another verdict.

Save it as `$S/brief.txt`. The same text goes to both graders.

## 2. Run the two gradings, in parallel

- Dispatch the `result-auditor` agent with the brief (background).
- Run Codex in the background: `scripts/codex-call -o $S/codex.md - < $S/brief.txt`. Its events land in
  `$S/codex.md.jsonl`.

Wait for both notifications. Do not read either verdict into the other's run.

## 3. Check that each grader stayed blind

- Codex: `grep -n 'round-<k>-grade\|ledger.tsv' $S/codex.md.jsonl` and read each command it ran on those files.
- result-auditor: its transcript is `~/.claude/projects/<project>/<session>/subagents/agent-<agentId>.jsonl` (the
  agent's task output file is a link to it); grep it the same way.

A grader that opened an earlier grade or the grade cell before its verdict is discarded and rerun. A disclosed glimpse
of a commit subject is recorded in the grade file, not discarded.

## 4. Archive both transcripts privately

```bash
cp <result-auditor transcript> $S/claude.jsonl
scripts/audit-archive archive --registration <reg> --round <k> --grader result-auditor --model claude $S/claude.jsonl
scripts/audit-archive archive --registration <reg> --round <k> --grader codex-call --model codex $S/codex.md.jsonl
```

Each prints a `transcript:` line for the grade file. The database is private (`~/.local/share/lamina-audits/db`, with
its remotes); never commit a transcript to lamina, which is public, and never use the beads database.

## 5. Write the grade file and the row

`docs/ledger/confirmations/<reg>/round-<k>-grade.md`, fields first:

```
round: <k>
grader: result-auditor
grading-record: <the auditor's T2 record, or this file's section>
grade: <A-E>
model: claude
date: <YYYY-MM-DD>
grader-2: codex
grade-2: <A-E>
grading-record-2: docs/ledger/confirmations/<reg>/round-<k>-grade-codex.md
grade-held: <the grade the row carries>
transcript: <line from audit-archive, result-auditor>
transcript: <line from audit-archive, codex>
```

Then the result-auditor's verdict in prose. When the two graders disagree, the user may ask a third reading: extract
both grading transcripts with `scripts/audit-archive show` and read how each verdict was reached before putting the
disagreement to the user. `round-<k>-grade-codex.md` holds Codex's verdict with local absolute
paths cut to repository paths. When the graders disagree, stop and put both verdicts to the user: the grade held is
the user's call, and the grade file records the reason in a section of its own.

Set the ledger row's grade, registration and run record to match. Run `./mvnw test -Dtest='LedgerTest'`.

## Citing a point in a transcript

A claim about what a grader or the audit role did cites the transcript line, never a paraphrase alone:
`audit:<sha>#L<a>` or `audit:<sha>#L<a>-<b>`, with the first 12 hex digits of the transcript's SHA-256 and its JSONL
line numbers. `scripts/audit-archive find "<text>" [--in <sha prefix>]` prints the URIs of matching lines;
`scripts/audit-archive ref <uri>` shows what one names (`--raw` for the JSONL record). Put the URIs in the grade file
and the T3 digest wherever they back a statement: a disclosure, a file a grader opened or left closed, the command
that ran a round, the verdict itself. `audit-archive check` fails on a URI that no longer resolves.

## 6. Commit, digest, close

- Commit the two grade files and `docs/ledger/ledger.tsv` by path. The subject must not state the grade (a later
  grader reads `git log`): write "<reg> round <k> graded; two gradings and transcripts recorded".
- Store one digest in T3, collection `lamina-audit-transcripts`, title `<reg> round <k> grading`, under 16 KB:
  both grades, each condition per grader, the defects, the least-trusted links, the grade held and why, and the two
  `transcript:` lines.
- Run `scripts/audit-archive check`: every `transcript:` line under docs/ledger must verify against the database.
  It also runs whenever a spot check is wanted; CI cannot reach the private database, so this is the hash check.
- Close the grading bead with the commit.
