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

Stage a private evidence packet for both graders. Include only named, committed evidence needed to judge the
claim. Withhold grade cells and earlier verdicts, including ones embedded in explanatory documents, run history,
or commit subjects. Preserve quoted evidence and annotate redactions with their original paths and line numbers.
For disputed claims, include the substantive objection and new measurements in both briefs without exposing
previous verdicts. When available, include only audit-role transcript evidence needed for condition 3 and check
it for unrelated chat or earlier grades. Keep archived grades, archive references, and the coordinator's notes
outside the packet. A Git worktree alone still exposes repository history and earlier grades.

The brief asks the graders to:

- grade from the named evidence only and recompute the statistic and p-value from the result file;
- check the round's draws against the reserved range and vault and check the claim wording against the evidence;
- check the session separation using the supplied run evidence, reporting any missing identity or record;
- stay inside the evidence packet. No T2/T3, Beads, Dolt, transcript lookup, MCP, or general history searches;
- answer as: grade, condition-1..3 PASS or FAIL with file:line or commit evidence, p-value, claim-wording, numbered
  defects each saying whether it changes the grade, least-trusted link and its cheapest check, and a disclosure of
  anything it saw of another verdict.

Save it as `$S/brief.txt`. The same text goes to both graders.

## 2. Run the two gradings, in parallel

- Give the Claude result-auditor a fresh context with the packet and brief. Verify the dispatch supplies neither
  the coordinator's conversation nor an earlier verdict. If a Claude subagent inherits that history, use a fresh
  Claude session for the result-auditor half.
- Run a fresh Codex call from an evidence-only Git repository containing the shared packet and copies of
  `scripts/codex-call` and `scripts/codex-call-rollout` (blind mode refuses to run without the second). Use `scripts/codex-call --blind -o $S/codex.md - < $S/brief.txt`. Keep output files outside
  the evidence repository. Blind mode disables user configuration, rules, plugins, hooks, and model delegation for
  that invocation. It requires a packet without project configuration; the read-only sandbox does not fence reads
  to that packet.

The coordinators may run the two grades separately when one grader is unavailable. Give each the identical sealed
brief and packet. Reveal previous evidence and the other grade only after both verdicts are written.

## 3. Check what each grader could see

Inspect all file reads and tool inputs through the verdict. For Codex use the fresh rollout when available as
well as the exec events. For Claude use the result-auditor's transcript and check for inherited messages.
Verify reads stayed inside the listed evidence, then check for grade-bearing records such as earlier grading
files, the grade column of `ledger.tsv`, `current-grades.tsv`, and history with verdict-bearing subjects.
Also check for audit-archive, Dolt, Beads, T2/T3 or memory access, MCP calls, outside paths, and reads of the
other grader's output. Judge a tool call from what it returned. Hook text naming a ledger is not a read.

Discard and rerun a contaminated grade in a fresh context. Keep the audit in the private record. Earlier grading
transcripts may be extracted for comparison only after both independent verdicts are written.

## 4. Archive both transcripts privately

```bash
cp <result-auditor transcript> $S/claude.jsonl
scripts/audit-archive archive --registration <reg> --round <k> --grader result-auditor --model claude $S/claude.jsonl
cp "$(cat $S/codex.md.rollout)" $S/codex-rollout.jsonl
scripts/audit-archive archive --registration <reg> --round <k> --grader codex-call --model codex $S/codex-rollout.jsonl
```

The result-auditor's transcript is the agent's own file,
`~/.claude/projects/<project dir>/<coordinator session id>/subagents/agent-<id>.jsonl`, never the coordinator's
session file; when the grader ran as a fresh Claude session, it is that session's JSONL. The Codex record is the
rollout, which holds the brief and the tool inputs. When `$S/codex.md.rollout` was not written, archive
`$S/codex.md.jsonl` and say in the grade file that the brief and tool inputs are not in the archived record.

Each prints a `transcript:` line for the grade file. The database is private (`~/.local/share/lamina-audits/db`, with
its remotes); never commit a transcript to lamina, which is public, and never use the beads database.

## 5. Write the grade file and the row

`docs/ledger/confirmations/<reg>/round-<k>-grade.md`, fields first:

```
round: <k>
grader: result-auditor
grading-record: <this file's section>
grade: <A-E>
model: claude
date: <YYYY-MM-DD>
grading-session: <platform session UUID in the result-auditor's transcript>
identity: <Nexus identity of that session>
grader-2: codex
grade-2: <A-E>
grading-record-2: docs/ledger/confirmations/<reg>/round-<k>-grade-codex.md
grading-session-2: <Codex thread id, from $S/codex.md.session>
identity-2: <Nexus identity of the session that ran codex-call>
grade-held: <the grade the row carries>
transcript: <line from audit-archive, result-auditor>
transcript: <line from audit-archive, codex>
```

Then the result-auditor's verdict in prose. When the two graders disagree, the user may ask a third reading: extract
both grading transcripts with `scripts/audit-archive show` and read how each verdict was reached before putting the
disagreement to the user. `round-<k>-grade-codex.md` holds Codex's verdict with local absolute
paths cut to repository paths. When the graders disagree, stop and put both verdicts to the user: the grade held is
the user's call, and the grade file records the reason in a section of its own.

`LedgerSessionTest` requires the four session fields on every grade file written or changed after bae5b3b, and
`audit-archive check` compares the two UUIDs with the archived transcripts (docs/ledger/audit-role.md, "Session
identifiers", says what they do and do not show).

Set the ledger row's grade, registration and run record to match. Run
`./mvnw test -Dtest='LedgerTest,LedgerSessionTest'`.

## Citing a point in a transcript

A claim about what a grader or the audit role did cites the transcript line, never a paraphrase alone:
`audit:<sha>#L<a>` or `audit:<sha>#L<a>-<b>`, with the first 12 hex digits of the transcript's SHA-256 and its JSONL
line numbers. `scripts/audit-archive find "<text>" [--in <sha prefix>]` prints the URIs of matching lines;
`scripts/audit-archive ref <uri>` shows what one names (`--raw` for the JSONL record). Put the URIs in the grade file
wherever they back a statement: a disclosure, a file a grader opened or left closed, the command
that ran a round, the verdict itself. `audit-archive check` fails on a URI that no longer resolves.

## 6. Commit and close

- Commit the two grade files and `docs/ledger/ledger.tsv` by path. The subject must not state the grade (a later
  grader reads `git log`): write "<reg> round <k> graded; two gradings and transcripts recorded".
- Keep grading digests with the private audit record. Avoid indexing verdict digests in the shared knowledge
  corpus or sending them to threads that may later grade the same claim.
- Run `scripts/audit-archive check`: every `transcript:` line under docs/ledger must verify against the database.
  It also runs whenever a spot check is wanted; CI cannot reach the private database, so this is the hash check.
- Close the grading bead with the commit.
