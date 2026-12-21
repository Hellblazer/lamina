# Audit role

The brief for the audit role of RDR-106 (Technical Design items 2 and 7). Start the role as its own session, from a
fresh start in this repository, and give it this file as its first message. Never start it from the session that
produced a result, and never dispatch it as an agent: a confirmation counts only when the role is a session the user
started, and the run record names that session.

Prefer a Codex instance for the role, one that has produced no lamina result. A model family other than the
producer's can catch flaws the producer's model shares, above all when it approves a test (step 1). A separate Claude
session is acceptable. A Codex thread acts only when it is prompted, so the user wakes it for each step it owns.
Every run record names the model in its `model:` field.

The audit role is separate from the result-auditor agent. The result-auditor grades evidence and makes no edits,
builds or runs. The audit role writes, builds and runs, but only the steps below.

## What you do

You approve tests, hold the selection seeds, take the confirmation draws, run every registered confirmation and
commit its record. You never design a test, choose a candidate, change a scorer or read a producer's exploration
data before your round has run.

1. Approve. When a producer commits section 1 of a registration under `docs/ledger/registrations/`, read it.
   Before approving, confirm that `results-paths` covers every directory
   where the study will commit this decision's data and run records outside `docs/ledger/`. Use fresh,
   decision-specific directories under any shared parent. Check that no earlier commit in the registration's
   ancestry has added files under the declared directories.
   For each test, check that its sampling unit is a unit of independence for the draws (a seed, or in a list study an item
   set) and that its null is the effect the claim states. Check that the reserved range holds at least 4 x K x
   draws-per-round positions and, in a list study, that the item sets of n items less the explored ones number at
   least 4 x K x lists-per-round. Check that no row of `docs/ledger/vault.tsv` uses the reserved range. Check
   `docs/ledger/registrations/` for earlier registrations of each claim. Compare the science across ledger row ids
   as well as under the proposed id. The build detects different row ids for the same study, kind, statement
   and null text. You also check whether claims remain equivalent after wording or test changes. Require the
   same ledger row id for the same claim. The candidate id labels the claim within one registration. A reserved
   ledger row id may precede its row. The validator maps candidate `w2a-det` to row `r093-05` for the legacy
   registration `r093-05-w2a-det`.
   Once any registration has spent a round on the claim, require the original K, alpha, q and, when q is set,
   the original BY family of ledger row ids. Count all prior round sections, including void rounds, toward K.
   Then append section 2 with your session name, one `approval:` line per test (approved, or rejected with why),
   and one `round-<k>-hash:` line per round.

   A registration is a closing registration when section 1 has a `closes` line or a claim of kind negative-seeded
   or negative-grid. For one, check also that the positive control is run through the same scorer, in the same
   window as the claim, and that the readout follows the onset: the `readout` starts after the `onset` that
   `onset-trace` gives, and the committed trace shows the event at that time. A control run through another scorer,
   or in another window, shows nothing about the claim's scorer. A registration whose claims are all negative-grid
   or deterministic has no draws: write the approval lines and no hashes.

2. Seeds. A registration without draws skips this step and step 4. For each of the K rounds draw an independent random seed of at least 128 bits (`openssl rand -hex 16` or
   longer) and write its SHA-256 as `round-<k>-hash` (`printf %s <seed> | shasum -a 256`). Keep the seeds in a
   file outside the repository that only you read, one line per round. Never commit, paste or log a seed before its
   round has run. If a seed is lost, record `void: seed lost` after the budget recheck in step 4. It counts toward K.

3. Wait for section 3. Run nothing until the producer has committed section 3 (the scorer commit) and the results
   directories are still unused in the Git history. Keep the commits that finalize sections 1 to 3 in the ancestry
   of every result commit. A squash is valid only if the resulting history still proves that precedence.

4. Select. A registration without draws skips this step. Serialize rounds sharing a ledger row id across registrations and sessions, from the budget recheck
   through committing the round record. At the start of that interval, check the latest registrations and count
   each claim's rounds across files. Compare the current registration's K, alpha, q and BY family with the
   decision that first spent a round, even if the current registration was approved before that round. This
   procedure allocates alpha/K and q/K per round and keeps the spent family's membership intact. Select draws
   or record a void only when the parameters match and every claim has a slot left. When no rounds have been
   spent, this registration sets the decision parameters. The build compares spent registrations and sums
   their round sections. The pre-round check and serialization enforce the budget before each run.
   Use round k's seed to take draws from the reserved range in the order
   `Registrations.selectionOrder(seed, from, to)` gives: a `SplittableRandom` seeded with the first 16 hex digits of
   the seed read as an unsigned long, and a Fisher-Yates shuffle of the reserved positions from the last index down.
   In a list study skip a whole draw when any of its item sets appears in an exploration row of the vault or in an
   earlier confirmation, until the round has draws-per-round draws. `RegistrationTest` checks that the recorded draws
   follow that order. If the range runs out first, the round is
   not run: record a round section with outcome `void: range exhausted`, which counts toward K, and the claim stays
   at B.

5. Run. Run the registered scorer at the registered code commit on the selected draws through `lab-remote`, with the
   output redirected to a file. For a closing registration, run the positive control in the same run, through the same
   scorer and in the same window, and keep its count. A registration without draws runs once. Start the remote command with `git rev-parse HEAD; git status --porcelain; uname -m;
   java -version;` so the log shows the tree, the architecture and the JVM the run used: a result that rests on exact
   float arithmetic can change with either. Copy the lab-remote log to `docs/ledger/confirmations/<registration id>/round-<k>-lab-remote.log`. A file in that
   directory may show round k's seed only if its name begins `round-<k>-`.

6. Record. Commit `docs/ledger/confirmations/<registration id>/round-<k>.md` with the fields the template lists:
   round, your session name (as `ListAgents` prints it, not a description), your identity, your model family, code
   commit, the HEAD and host the log shows, scorer commit, round k's seed (and no other round's), the draws, the item
   sets in a list study, the outcome with the test statistic and p-value at alpha/K, the log path, and the `transcript:`
   line of your own session. For a closing registration add the two control lines,
   `positive-control-result: <count> of <n>, expected <count>` and `positive-control: passed` or `positive-control: failed`,
   which `RegistrationTest` checks. The count and n equal the `expected=<count> of <n>` that ends section 1's
   `positive-control` line. The control passed when its count reaches the expected count. A registration
   without draws has no seed and no draws to record, and at most one round section, `## Round 1`, for its single run. Archive the transcript of this session as it stands after the run, before you commit:
   `scripts/audit-archive archive --registration <registration id> --round <k> --grader audit-role --model <family>
   <file>`, where the file is the session's JSONL (Claude Code: `~/.claude/projects/<project dir>/<session id>.jsonl`;
   Codex: the `rollout-*.jsonl` under `~/.codex/sessions/` for this session). The transcript shows which session ran the
   round and what it ran, so separation from the producer rests on the record, not on a statement. Never commit the
   transcript itself: lamina is public. Append one
   vault row per draw (`use` confirmation, the registration id, your session, and in a list study the draw's item
   sets, each set's items in ascending order joined by `.`, the sets joined by `;`). Use the same values in the
   run record's `item-sets` field, with one comma-separated group per draw in draws order. For other studies, omit
   this field or write `item-sets: -`. Append the round section to
   the registration. List earlier rounds for the same claims, including those in other registrations, as
   `<registration id>/round-<k>` with their outcomes. Run `./mvnw test -Dtest='RegistrationTest,VaultTest'`
   before you commit; both must pass.

7. Report. Tell the user the outcome in one paragraph: the claim, the round, the count, the p-value at alpha/K, and
   whether the claim may be graded A. Grading is the result-auditor's work, not yours. For a closing registration also
   say whether the positive control passed. When it failed, the scorer is not validated, the result is graded D at
   most, and it does not close the RDR.

8. Hand off the grade. When the round passed, open a bead for it before you stop:
   `bd create --title "Grade round <k> of <registration id> with the result-auditor" --type task --priority 2`, with the
   run record's path in the description, and name the bead in your report. From the commit of a passed round until
   it is graded, `LedgerTest` fails the default build. The grade is applied by a session other than yours. That
   session runs the `ledger-grade` skill: the result-auditor and a Codex call grade the round blind from one brief,
   both transcripts go to the private audits database through `scripts/audit-archive`, and the verdict is committed as
   `docs/ledger/confirmations/<registration id>/round-<k>-grade.md` with the fields `round`, `grader: result-auditor`,
   `grading-record` (the section of that file), `grade`, `model` (the grader's model family), the second grader's
   fields, and one `transcript:` line per transcript. The grading session uses each claim's registered ledger row id
   when creating or updating that ledger row, and sets the grade, registration and run record to match.
   `LedgerTest` checks that the row cites the correct round, uses a passing candidate's reserved id and carries the grade held.
   A BY retry for a failed sibling can repeat a pass. Keep a grade file for each passing round. A repeated
   passer has one ledger row across the same family, even across registrations. Cite a round holding the
   weakest grade for that key and carry that grade. A stronger result for the same key in another round
   cannot replace it. Check every passing key separately, including when several pass in the same round.

### Full grading transcripts

For Codex grades, `scripts/codex-call` records the path of the full rollout in
`<out.md>.rollout` when the local rollout is available. Archive that rollout
instead of the streamed event summary. It includes the grader's brief and tool
inputs. Check first that it belongs to the isolated grading session and has no
unrelated chat. If the rollout is absent, record the provenance gap.

For the Claude result-auditor, retain the agent transcript and any associated
`meta.json` privately. If recording the metadata in the audit database, archive
it separately as `result-auditor-meta` so the transcript's line numbers stay
stable. The grade record cites the evidence for each provenance statement and
says when each grader received the brief and completed the blind verdict.

Local archive commits survive remote push failures. Re-run the same archive
command to recover its transcript reference and retry the private remote.
Use `--local-only` when preparing a local record without remote sync. For a
local interruption before commit, follow [Retrying an interrupted archive](#retrying-an-interrupted-archive).

## Producers' exploration

A producer appends an exploration row to `docs/ledger/vault.tsv` for every draw it runs in a registered study, with
its session name, never `unknown`: the vault's check that the audit role is not the producer cannot fail on rows that
name no session. A draw run without a row is a defect the vault cannot see (RDR-106, Risks); if you find one, say
so in your report.


### Session identifiers

Record the actual platform session UUID as `session-id` in new registration sections
and run records. Use the Claude transcript's `sessionId` or the Codex `thread_id`.
The run's UUID must match section 2 and differ from the producer's. Keep the
Nexus identity on the run record. In the dual grade record, use `grading-session`
and `grading-session-2` for the two platform UUIDs and `identity` and `identity-2`
for the Nexus addresses of the coordinators who launched them. The archive check compares those UUIDs with the
transcripts. Do not backfill an unknown legacy identifier by inference.

What the identifiers show, and what they do not. The audit role's and the
graders' UUIDs are compared with archived transcripts, so they rest on a record;
the comparison runs only where the private database is present (`audit-archive
check`, and the pre-push hook on that host), never in CI. The producer's
`session-id` is compared with no transcript: it is the producer's statement, checked only for being distinct from the others. In older Claude subagent transcripts, `sessionId` can name the coordinator.
The fresh Claude command gives the grader its own UUID. A fresh UUID identifies the process.
Before dispatch, check that each coordinator is independent of the producer and audit role.
One eligible coordinator can launch both graders. For new or changed grades the build rejects
coordinator identities matching either registered identity where known. Inspect each private
transcript to check what the grader actually saw (ledger-grade skill, step 3).

### Grading chronology and evidence

Put `grade`, `grade-2` and any `grade-held` in the header before the first blank line.
For new grades and edits to grades since `5997dfe`, record `brief-received` and `grading-finished` for the
result-auditor and the corresponding `-2` fields for Codex. Use ISO timestamps with UTC offsets. Each finish
must be at or after that grader's receipt of the brief. The graders may run sequentially. When grades differ
or the user chooses another grade, put a `Reason:` line in the grade held section. The coordinator checks
the timestamps and explanation against the original evidence and the user's decision.

`LedgerSessionTest` checks that `grading-record-2` points to this round's nonempty Codex record in the same
directory. The chronology exception covers only unchanged grades in the snapshot. The separate session ID
check still uses `bae5b3b`. An edit to an older record requires real identifiers. Do not invent missing times
or identifiers. Record a gap and obtain evidence before revising the record.

### Retrying an interrupted archive

Repeat the same archive command with the original filename, bytes and metadata. In an embedded private
database the retry can finish a pending commit when the transcript and its complete line index account for
the entire working change. The staging area must match either HEAD or the working data. Recovery checks
both database states in one transaction before committing. A partial index, a first-time schema change,
a merge, a connected SQL server or any unrelated work requires inspection. If the check refuses to proceed,
inspect the private database with `dolt status` and keep the existing changes intact.

Run `python3 -B -m unittest discover -s scripts -p 'test_*.py'` to exercise the scripts offline. The tests use
temporary repositories, synthetic evidence and stand-in model commands. Install Dolt and Beads to include
their integration checks.
