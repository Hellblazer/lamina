# Registration template

A registration is one file per registered decision, `docs/ledger/registrations/<id>.md`, where `<id>` is the
registration id (RDR-106, Technical Design item 1). This file is the template and is not checked. Copy it, delete
this preamble and the comments, and fill in the sections in order. The file is append-only: each commit of it
begins with the whole previous version. `RegistrationTest` checks every file here in the default build.

The commits that finalize sections 1 to 3 must be strict Git ancestors of every commit adding a file under the
results paths. Commit section 1 before any run the decision will rest on, section 2 before the scorer exists,
and section 3 before any result file. Use fresh, decision-specific results directories that cover the outputs the
study will commit. A squash must preserve enough ancestry to prove that the sections were committed first.

Every field is one `key: value` line with a non-blank value, and a key is given once per section; only `claim` and
`approval` repeat, one line per candidate. The three list-study keys are given together or not at all.

## Section 1: producer
study: <study name, the same as in docs/ledger/vault.tsv>
session: <the producer's session name>
session-id: <producer's actual Claude sessionId or Codex thread_id UUID>
identity: <producer's Nexus identity, i and digits>
code-commit: <commit of the code the runs use>
results-paths: <comma-separated repository-relative directories without . or .. components for this decision's data and run records outside docs/ledger/>
claim: <candidate id> | <count, figure-match, negative-seeded, mechanism, negative-grid or deterministic> | <the claim in one sentence> | null <the effect the claim states, e.g. p <= 0.5> | <ledger row id>
configurations: <every configuration to be tried: readouts, delays, arms, parameter points>
alpha: <decision-level alpha, e.g. 0.05>
q: <BY level when the decision reports a subset of its candidates, or ->
k: <maximum number of confirmation rounds, K>
draws-per-round: <draws taken from the reserved range per round>
power: <power of each round's test at alpha/K for the stated effect, and how it was computed>
reserved-range: generator=<generator> derivation=<derivation> positions=<from>-<to>
<!-- The inclusive range can hold up to 1,000,000 positions. -->
n: <list studies only: the number of items>
lists-per-round: <list studies only: lists per round>
explored-item-sets: <list studies only: how many item sets of n items the study's exploration has used>
closes: <closing registrations only: the RDR and the criterion or gap the claim decides>
readout: <closing registrations only: the time or window at which the scorer reads, in model units, as <number> or <number>-<number>, then any note>
onset-trace: <closing registrations only: the repository path of a committed trace of a case in which the event occurs> onset=<the time the event first appears in it>
positive-control: <closing registrations only: an arm in which the event is expected, run through the same scorer in the same window; the value ends with expected=<count> of <n>, the count the arm must reach out of n runs>
threshold: <closing registrations only: the scorer's threshold, the scored variable's resting level measured under this run's conditions, and the path of that measurement>
calibration: <closing registrations only: each calibrated constant the run uses, the conditions it was calibrated under, and whether this run is inside them>
expected: <closing registrations only: the outcome expected before the run, and the result that would show the claim wrong>
tuning-seeds: <closing registrations only: none, or the seeds used to explore or tune, as integers and ranges, e.g. 1-4, 9>

The candidate id labels approvals and outcomes within this registration. The ledger row id is the durable key
across registrations. Reserve it here if the ledger row has yet to be added, give each candidate its own row
id, and use that id when the result is graded. Keep it for the same claim through changes to the candidate id,
wording or test. State the conditions that distinguish each claim in its claim sentence. The build checks for
different row ids on claims with the same study, kind, statement and null text. The audit role checks whether
claims are equivalent after changes to those fields. The validator hard-codes the mapping from candidate
`w2a-det` to row `r093-05` for the legacy registration `r093-05-w2a-det`, whose preamble records that assignment.

K caps the total round sections for a claim across its registrations, including void rounds. The first spent
round fixes K, alpha, q, and, when q is set, the BY family as a set of ledger row ids. Each round uses alpha/K
and, for BY, q/K. The build checks these parameters across registrations that share a row id and contain round
sections. A registration superseded before any round spends no budget. This procedure permits retries within
the remaining slots at the original levels and with the original BY family. Keep all committed registrations
in this directory.

A registration is a closing registration when section 1 has a `closes` line or any claim has kind negative-seeded or
negative-grid. It gives each of the eight lines from `closes` to `tuning-seeds` above, none blank. `RegistrationTest`
checks that `onset-trace` is a repository path and a number; that the path is a tracked file committed before any
file under the results paths, by the rule that applies to sections 1 to 3, and equals its committed copy (every
commit that touched it must precede every result; the onset number is not compared with the trace's content);
that `readout` begins with a number or a
range of two numbers and starts after the onset; and that no tuning seed lies inside the reserved range. A claim of
a negative kind closes an RDR only through such a registration (RDR-106, closing claims amendment).

A registration whose claims are all negative-grid or deterministic has no draws. It writes exactly `-` for `alpha`,
`q`, `k`, `draws-per-round`, `power` and `reserved-range`, none of which may be left out or given a value. Its section 2
holds the approval lines and no `round-<k>-hash` lines, and it has no round section or one, for its single run, whose
run record has no `seed` or `draws` line. A ledger row that cites a registration has the kind the registration gives
its claim.

The reserved range must hold at least 4 x K x draws-per-round positions. In a list study the item sets of n items
(lists of 2 to 5 items, so C(n,2) + ... + C(n,5): 56 at n = 6, 112 at n = 7, 210 at n = 8, 372 at n = 9), less the
explored ones, must number at least 4 x K x lists-per-round.

## Section 2: audit role
session: <the audit role's session name>
session-id: <audit role's actual session UUID>
identity: <audit role's Nexus identity, i and digits>
approval: <candidate id> approved | <candidate id> rejected: <why>   (one line per claim of section 1; a rejected claim stops every round)
round-1-hash: <SHA-256, as 64 lowercase hex digits, of round 1's selection seed written as lowercase hex text>
round-2-hash: <one line per round, up to K, each of an independent random seed of at least 128 bits>

## Section 3: scorer
scorer-commit: <commit of the scorer, a descendant of the commit that added section 2>

## Round 1
run-record: docs/ledger/confirmations/<id>/round-1.md
outcome: <candidate id> pass or <candidate id> fail, one entry per candidate separated by commas
earlier-rounds: <none, or each earlier round of the same claims as registration-id/round-k with its outcome>

List every candidate exactly once. With a numeric q, record each passing candidate. With q set to
`-`, all candidates must pass together. A row for a passed decision cites its own round's run record and uses a passing
candidate's reserved ledger id, including when the grade held is below A. A repeated BY passer cites a round
holding the weakest grade for that key in its family. Keep the grade records of all passing rounds.

A round that cannot run is recorded with no run-record line and the outcome `void: seed lost` or
`void: range exhausted`; it counts toward K.

<!--
A run record, docs/ledger/confirmations/<id>/round-<k>.md, is written by the audit role and holds:
round: <k>
session: <the audit role's session name, never the producer's>
session-id: <the same platform session UUID as section 2>
identity: <the audit role's nexus identity, i and digits (nx identity show)>
model: <the model family the audit role runs on, e.g. codex or claude>
code-commit: <as section 1>
run-head: <the HEAD the run used, as the log prints it; equal to code-commit, with a clean tree>
host: <the lab host, its architecture (uname -m) and the Java version (java -version), as the log prints them>
scorer-commit: <as section 3>
seed: <this round's selection seed, lowercase hex, at least 32 digits; no other round's seed; a registration without draws omits it>
draws: <the positions taken from the reserved range, comma-separated, in the order the selection took them; draws-per-round of them; a registration without draws omits it>
item-sets: <list studies: one vault item_sets value per draw, in draws order, separated by commas, e.g. 0.2;3.4, 1.5. Other studies omit the field or write a single dash (-)>
outcome: <pass or fail per candidate, with the test statistic and p-value>
positive-control-result: <closing registrations only: <count> of <n>, expected <count>, from the positive control run through the same scorer in the same window; n and the expected count equal section 1's expected=<count> of <n>, and the expected count is at least 1>
positive-control: <closing registrations only: passed when the count reaches the expected count, otherwise failed; a failed control makes the result "scorer not validated">
(identity, model, run-head and host are absent from records written before 2026-12-17)
log: docs/ledger/confirmations/<id>/round-<k>-lab-remote.log (a file under this directory may show round k's seed only if its name begins round-<k>-)
transcript: <the audit role's session transcript as scripts/audit-archive prints it, grader audit-role; required when identity is present>
-->
