---
title: "Audited results for the ledger"
id: RDR-106
type: Architecture
status: accepted
priority: medium
author: lamina
reviewed-by: self
created: 2026-12-16
accepted_date: 2026-12-16
related_issues: []
---

# RDR-106: Audited results for the ledger

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template.

## Problem Statement

lamina's results are produced, scored and recorded by agent sessions. The session that runs an experiment also chooses the bar, the readout and the seeds, then writes the RDR that reports the result. Liu et al. (2026) call this design monolithic discovery. They measured it in five agent systems on data with known truth: 18% to 66% of the claims the agents reported were false.

The ledger review of 2026-12-13 (docs/ledger/README.md) finds the same faults in this project:
- bars and readouts changed after a miss;
- constants chosen on the data that then scored them;
- probes cited but never committed.

The ledger now grades 176 rows by their evidence. A grade says what evidence exists. It does not say whether a claim was tested on data its author never saw.

### Enumerated gaps to close

#### Gap 1: no result is tested on data withheld from its producer

The result-auditor agent (.claude/agents/result-auditor.md) is independent of the producer. But it is read-only, and it grades evidence the producer generated. A second grader reading the same evidence can catch a reporting cutoff set too loosely, or a ranking by the producer's own score. It cannot catch two other faults:
- selection on the explored data (the producer reports what looked best on the draws it ran);
- adaptation to draws the producer has already seen.

When Liu et al. gave an agent the holdout, its false claims rose from 25% to 72% (their Appendix E.6).

#### Gap 2: the bar and the candidate set are not fixed before the data

The ledger review's first fault is a bar, readout, stimulus or cap changed after a result was seen. The auditor's rule grades such a result under the first bar. That repairs the grade after the change; it does not prevent the change.

One study already does this right. The RDR-103 latency decision registered its rule in T2 (lamina/latency1-decision-rule) before any data. Its scorer, docs/list-resonance/latency_rule.py, was committed before the data in 1f214fd to 07d1e8f and checked blind.

#### Gap 3: attempts that are not written up are not counted

The ledger review's fifth fault is a cited probe that was never committed. The general case is any arm or configuration that was tried and not reported. An error controller that sees only the reported claims cannot account for these.

#### Gap 4: negatives, agreements and mechanism claims have no error measure

Liu et al.'s audit covers directional claims, where a quantity θ is claimed to be positive. Much of lamina's ledger is of other kinds:
- negatives over a grid ("no gain set meets Fig 6A with selection");
- agreement with a paper figure;
- mechanism claims found by a control;
- calibrated point values.

A false-discovery rate (FDR, the expected share of reported claims that are false) cannot score a claim whose truth is the null. The ledger has 39 D rows and 17 E rows, and none of them states the smallest effect its search could have detected.

## Relationship to Prior RDRs

I searched docs/rdr for "ledger", "result-auditor", "pre-declared" and "preregist". The hits are the pre-declared-criteria sections of RDR-093 to RDR-103 and RDR-096's pre-registration. The research plugin's results ledger, RDR-269 in the nexus repository, was found by a search of the rdr corpus. No lamina RDR governs how results are graded.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-103 | Precedent | Its latency decision has a registered rule, a scorer committed before the data, a first-qualifying scan and an untouched-draw confirmation. This RDR generalises that decision. |
| RDR-093 to RDR-103 | Precedent | Each declares criteria before its runs. This RDR adds what those sections lack: the candidate set, reserved confirmation draws, and a stated effect for each claim. |
| RDR-096 | Precedent | Its Phases 3 and 4 planned a pre-registration in T2 (dyad_rdr/096-preregistration), timestamped before held-out figures were sealed by hash. RDR-096 closed after Step 0, so that record never came due and was never written (106-research-13, 106-research-16). |
| RDR-269 (nexus, accepted) | Origin of the before-check | The research plugin's results ledger, built from this ledger. Its rule 7 marks a record post-hoc when its bar file "first appears in git after the record", and its spike tests "before" by commit ancestry. Its rule 11 counts two files first added in one commit as not before. This RDR's registration uses the ancestry test, strict in the same way (106-research-16). |
| RDR-092 | Example | Its closure is graded E in the ledger. It is the case Gap 4 describes: a negative recorded with no detectable-effect line. |

## Context

### Background

This RDR comes from a research track run on 2026-12-16 by five seminar seats (Grossberg, Carpenter, interp, dynamics, Bullock). The track started from Liu et al. 2026, "Controlling False Discoveries via Auditing Scientific Agents" (arXiv 2612.23740). That paper is indexed in T3 in knowledge__research-methods.

The track's working files sit outside the repository in the session notes folder (track-agent-audit/). They are carpenter.md, interp.md, dynamics.md, bullock.md, grossberg.md and SYNTHESIS.md, plus a literature report. Their findings that this RDR depends on are restated below, so the RDR stands without them.

### Technical Environment

These are the parts of the project this RDR touches:
- the results ledger, docs/ledger/ (ledger.tsv and its tables, README.md);
- the result-auditor agent definition;
- new files under docs/ledger/registrations/ and docs/ledger/confirmations/, a vault table, and the tests beside LedgerTest that check them;
- the lab-remote runner, which runs confirmation draws.

No circuit code is affected.

## Research Findings

### Investigation

The track read the seed paper in T3. It ran a literature pass over four subjects:
- agent systems;
- benchmarks and failure modes;
- validation methods for agent claims;
- the statistical prior art.

Each seat wrote one angle: measures (Carpenter), agent behaviour (interp), guarantees and power (dynamics), feedback in sequence (Bullock), and the mapping onto the ledger (Grossberg). The power numbers come from a model script outside the repository. That script is not a run of anything in lamina.

### Key Discoveries

Each item carries its classification and its T2 research record (dyad_rdr/106-research-N). Records 1 to 3 are the checks of the Critical Assumptions below.

1. ⚠️ Documented, docs only (106-research-4). The audit works (Liu et al. §5). It has four steps:
   - the agent explores one split of the data;
   - it registers a fixed candidate list;
   - an independent audit runs one prespecified test per candidate on a holdout the agent never saw;
   - the audit applies the Benjamini–Yekutieli procedure (BY, an FDR rule valid under any dependence between tests) at q = 0.05.

   Observed FDR fell to at most 1.3% for all five agents. At a matched 5% FDR, the audit reported more true claims than the agents' own ranking: 84.8 against 31.3 per run for Claude Code on Opus.

2. ⚠️ Documented, docs only (106-research-5). Telling the agent the rules does not replace withholding the data (Liu et al. Appendix E.6). One agent was given the holdout and the full audit procedure. It still reached 39% FDR, because its own tests ignored the data's cluster structure. Given only the target ("at most 5%"), it reached 32%. So the audit has to withhold the holdout, and it has to check the test before it runs: here the audit role approves each registered test's sampling unit and null (Technical Design item 1).

3. ✅ Verified, spike (106-research-6). In a simulation lab, a holdout costs compute, not data. The numbers come from a power model outside the repository that assumes independent tests; it is not a run of lamina code. The paper's main cost is statistical power, because a split halves the data each stage sees. In lamina's seeded studies the seed draws the stimulus: the lists in the KG14 list studies, the bar geometry and strength in the LAMINART matching probes, the Mondrians and shuffled ladders in lightness, and the displays in filling-in. A holdout there is more seeds (106-research-2, 106-research-16), with one limit in the list studies: a fresh seed draws fresh lists but not always fresh item sets. Lists of 2 to 5 items from n items make 56 item sets at n = 6, 210 at n = 8 and 372 at n = 9, and at n = 6 the exploration and held-out lists of ledger row r103-07 already use 45 of the 56. A list study registered for A therefore runs at an n large enough to leave unused item sets for its confirmation (106-research-17, 106-research-18). A study whose stimulus is fixed and whose seed varies only noise would need held-back stimuli instead; none of the studies read is of that kind.
   - At 300 candidates and 80% power, BY needs 1.36 to 1.46 times the holdout size of the plain Benjamini–Hochberg rule.
   - Data fission (adding noise to split each observation in two) carries the same information as a split, so it saves no power.

4. ⚠️ Documented, docs only (106-research-7). Feedback from a holdout to its producer is nearly unaffordable (derived from the description-length bound of Dwork et al. 2015, read in its abstract). If the producer sees b bits from one shared holdout, every null's error can grow by a factor of up to 2^b. Ten bits need 3.1 times the holdout. Releasing which claims passed spends the whole budget in one round.

   Three feedback channels keep the guarantee:
   - null calibration on the exploration side;
   - an order or weights fixed at registration;
   - fresh holdout slices per round, with the number of rounds fixed in advance and FDR controlled across rounds (online batch FDR, Zrnic et al. 2019).

   In lamina's seeded studies a fresh slice is fresh seeds, so the third channel is cheap.

5. ⚠️ Documented, docs only (106-research-8). One confirmation of one chosen candidate needs no multiplicity correction for that claim. Liu et al. state the reason: holdout evidence is not biased by the exploration that selected the claim, because the list is fixed before the holdout is read and the holdout units are disjoint from the explored ones (Cox 1975). Choose one candidate on explored data, then test it once on data that did not exist when the choice was made: the test's error rate holds however the candidate was chosen. Correction comes back in two cases:
   - more than one claim is reported;
   - a failed confirmation is retried.

   On this argument, the latency decision's 70 candidate intervals would have been safe with one readout and one confirmation; latency2 found no qualifying interval, so the case did not arise (106-research-12).

6. ⚠️ Documented, docs only (106-research-9). Testing "no effect" is not testing the claim. The paper's audit tests θ = 0, but a claim states a minimum effect. On the paper's fly data, 16% of the claims BY kept at q = .10 missed their own stated minimum effect on a reserve split. lamina's bars are stated as effects, so a confirmation should test the stated effect.

7. ❓ Assumed (106-research-10). ART's own search is not an audit. This is an analogy argued from the theory, not tested. Two of its features are what the paper forbids:
   - the vigilance test reads the same input that chose the category;
   - match tracking feeds each error into the next choice.

   A circuit that learns through feedback from its own checks cannot also be the evidence that those checks are sound.

8. ✅ Verified, spike (106-research-19). Added 2026-12-16, after acceptance. The worked example of item 4 does not fit a confirmation round at n = 8. At r103-07's held-out rate (19 of 30), one round needs about 85 lists for 80% power at α = .05, but 4 × K × lists per round must fit in the 210 item sets less the explored ones, which caps a round at 52 lists with K = 1 and no exploration. Training the KG14 field at n = 8 also finished no draw in 2 h 14 min on 8 threads (docs/list-store-recall/spikes/a11-field-n8/README.md). cARTWORD's W2a restoration under deterministic noise at the default reading (ledger r093-05, 150 of 150) has no item-set ceiling: trial i is drawn from `CartwordCapability.seedFor("W2DET", i)`, and its sequential runs stop at 400 trials, so positions from 1,000,000 on are unexplored. At K = 2 and 100 draws a round, the exact test of p ≤ .90 at α/K = .025 passes at 96 or more, with power .82 at p = .97 and 1.00 at p = .99.

### Critical Assumptions

- [x] lamina's held-out checks fail often enough to matter. Status: Verified in a different form (106-research-1). The first-try pass rate cannot be counted, because almost no ledger row has a held-out step: 7 of 176 rows mention one and 5 report one that ran. Of those five, r094-08 changed its readout after the held-out run and lam-03 misses on 93 held-out samples. The finding is that withheld confirmation is mostly absent, not that it often fails.
- [x] Seed-level draws are independent units. Status: Verified with a condition (106-research-2). In the KG14 list studies the seed draws the lists, so a fresh seed is a fresh draw of lists; it is a fresh draw of item sets only while unused item sets remain, which at n = 6 they mostly do not (106-research-17). But one seed integer is turned into a stream three different ways in ResonantListStudy, and the LAMINART matching probes take their seeds from one master stream. The vault therefore records the derivation and stream position of each draw, not the seed integer.
- [x] Most decisions report one claim. Status: Verified false in part (106-research-3, qualified by 106-research-14 and 106-research-16). The pre-declared criteria of RDR-099 and RDR-103 hold 21 and 31 items, but an item is not a claim. RDR-099 states that "each criterion is stated in pairs, what must emerge and what must not", so its items are bars that must all hold; RDR-103's were not enumerated. A decision whose bars must all hold needs no correction across them (the intersection-union principle, inferred, not read). BY is for a decision that reports a subset of its candidates (Technical Design item 4).

## Proposed Solution

### Approach

Treat every seeded result the ledger may grade A (item 8 names the kinds) as a registered decision with a confirmation the producer did not run. Keep the read-only result-auditor as the evidence grader, and add the step it lacks: a confirmation run by a separate audit role, under a test the audit role approved before the producer's data existed, on draws taken from a range reserved for it, chosen by a seed for each round that the producer does not know until that round has run. Give negatives and agreements the error measure FDR cannot give them.

### Technical Design

1. **Registration record.** Before any run that a seeded result will rest on, commit a registration file under docs/ledger/registrations/, one file per decision; its file name, without the extension, is the registration id. It is never kept in T2, because a T2 write replaces an entry of the same title (106-research-13). The file is append-only and has sections written in this order:
   - Section 1, by the producer: the code commit; the results paths, the directories where the decision's data and run records will be committed; the claim kind of each candidate and the candidate set (readouts, delays, arms, parameter points), with every configuration to be tried (item 3); for each candidate with a test, the test, its sampling unit and the effect the claim states as its null (items 4 to 6); the decision-level α, and q where BY applies; the maximum number of confirmation rounds K; the draws per round, with the power of each round's test at α/K for the stated effect; and the reserved range, named by generator, derivation and stream positions, holding at least four times K times the draws per round, which no exploration run may use. A list study also states its n and the item sets its exploration has used, and its item-set universe less those must hold at least four times K times the lists per round (106-research-18).
   - Section 2, by the audit role (item 7): approval or rejection of each test, after checking that its sampling unit is a unit of independence for the draws (a seed, or in a list study an item set, per item 2) and that its null is the stated effect; and, for each of the K rounds, the SHA-256 of an independent random selection seed of at least 128 bits, which it will use to take that round's draws from the reserved range (inferred, not read: commit-reveal per round). It does not design the test. A rejected test goes back to the producer, who amends section 1 in a new registration (inferred, not read).
   - Section 3, by the producer: the scorer commit, written after the approval.
   - Then one section per confirmation round, by the audit role, pointing to its run record (item 2).

   Append-only means each committed version of the file begins with the whole previous version. The commit that adds each of sections 1 to 3 must strictly precede the first commit that adds a file under the results paths: an ancestor of it and not the same commit, as in RDR-269's before-check, where two files first added in one commit count as not before (106-research-16).

2. **Seed vault.** One table in docs/ledger/ with a row per draw: study, generator, derivation, stream position, item-set ids, session, and whether the draw was exploration or confirmation, with its registration id. A draw is named by its generator, derivation and stream position, because one seed integer gives different draws under different derivations (106-research-2). A draw that a producer has run counts as exploration from then on. The vault test (Phase 1 Step 2) fails on an exploration row inside any reserved range, and on a confirmation row whose item-set ids appear in an exploration row of the same study. Item-set ids, not list ids, are recorded, because lists repeat item sets: the 80 lists of the g_X readout are 38 item sets (106-research-16). The audit role takes each round's draws from the reserved range with that round's selection seed, after section 3 exists. In a list study the selection skips any list whose item set appears in an exploration row or an earlier confirmation list, so a round never meets an explored item set and the vault test's overlap check guards against a defect, not an expected event (106-research-18). The round's run record reveals that round's seed only, and its SHA-256 must match the round's hash in section 2; later rounds' seeds stay unrevealed until their own runs. A confirmation counts only with the audit role's run record, committed under docs/ledger/confirmations/<registration id>/: the code commit, the scorer commit, the round's selection seed, the draws, the item-set ids, the session, and a copy of the lab-remote log, which is otherwise kept only in the uncommitted lab-out/ directory. A vault draw without that record counts as exploration. The vault detects only recorded runs; Risks says what remains (106-research-15, 106-research-16).

3. **Arm count.** The registration lists every configuration to be tried. The ledger row reports how many configurations were tried and how many were written up.

4. **Test, null and error measure by claim kind.** Gap 4 names the kinds of claim the ledger holds; each candidate is registered as one of them, and a claim that fits none is graded under the ledger's existing rule (106-research-14, 106-research-16):

   | Claim kind | Example from the ledger | Registered | Test and null | Error measure |
   | --- | --- | --- | --- | --- |
   | Count over seeded draws | r103-07, "g_X recognizes 56 of 80, held-out 19 of 30" | Yes | One-sided exact test against the stated effect, on distinct draws | α/K per round per claim; BY at q/K across all registered candidates when the decision reports a subset of them |
   | Figure match on seeded runs | r094-04, "Fig 15 within .5" | Yes | The stated margin, applied to the digitized value, on each confirmation draw | The share of draws inside the margin, tested as a count |
   | Negative | "no gain set meets Fig 6A with selection" | Yes if seeded | Over a grid: none; over seeds: the smallest effect the draws could detect at α with power 0.8 | The detectable-effect line of item 6 |
   | Mechanism claim found by a control | a control arm that removes the effect | Yes if seeded | The control's effect as a count over seeded draws, against the stated effect | As for a count |
   | Deterministic bar or calibrated point value | r103-03, "80 of 80 replay" | No | None: the run at the pinned commit meets the bar or not | The ledger's existing rule |

   A decision whose bars must all hold is confirmed when each bar passes; it needs no correction across its bars (the intersection-union principle, inferred, not read). The whole ledger is never pooled.

   Worked example. Ledger row r103-07 reports that g_X recognizes 19 of 30 held-out lists. Registered as the claim "recognizes more than half of held-out lists", its null is p ≤ 0.5. The exact binomial probability of 19 or more of 30 at p = 0.5 is 0.100, so the claim is not confirmed at α = .05. The claim also cannot be re-confirmed at n = 6 under item 2: the 30 held-out lists hold 25 distinct item sets, 18 of them also in the sweep, and the exploration and held-out lists together use 45 of the 56 item sets, so too few remain for a confirmation round. Registered afresh at n = 8, where 210 item sets exist (106-research-17, 106-research-18), a round still cannot reach useful power (Key Discovery 8).

5. **Minimum-effect nulls.** For a count over seeded draws, a confirmation tests H0: θ ≤ δ, where δ is the effect the claim states, fixed at registration.

6. **Negatives and agreements.**
   - A row that says "X does not happen" states the smallest effect its grid or seed count could have detected: for a grid, its range and resolution; for seeds, the effect detectable at α with power 0.8.
   - A figure-match row states its margin and what the margin covers.
   - A row with neither carries "not detected" or "not compared" in the ledger's detectable-effect column (Phase 1 Step 3). This is a note on the row, not a new grade.

7. **An audit role that runs.** This role is a separate session, started by the user, never the session that produced the result and never an agent dispatched by that session; the run record names its session, and the vault test fails when that session equals the producer's session on any exploration row of the study. It is separate from the read-only result-auditor, which is instructed to make no edits, builds or runs, and may only recompute a number from a committed record (106-research-16). The audit role owns the vault, writes section 2 of each registration, takes the confirmation draws, and runs every registered confirmation; no other session runs one. It never designs the test it runs.

   Retries. A failed confirmation may be retried on a new slice of the reserved range, never on a draw already used, up to the K rounds fixed in section 1. Each round's tests run at α/K, and BY at q/K, so the decision's error stays at α (or q) across rounds: Bonferroni across rounds, inferred, not read, chosen over the online batch FDR of Key Discovery 4 because it needs no state between rounds. Every round section, including a void, counts toward the same K across all registrations of that ledger row id. A retry preserves the original decision's K, α, q and BY candidate family. A new candidate alias or a rewording does not reset the budget. Every round's report lists the earlier rounds and their outcomes, and the registration test (Phase 1 Step 1) fails on more than K round sections (106-research-8, 106-research-15).

8. **Grade rule.** The rule applies to the registered kinds of item 4. Such a claim is graded A only with a registration that passes the registration test, an approved test in section 2, and a passed confirmation with the audit role's run record. Without all three it is graded B at most. A deterministic bar, a calibrated point value, or a negative over a grid keeps the ledger's existing rule for A: a committed record and an assertion that could fail. The rule is not retroactive: an existing A row keeps its grade until its claim, grade or evidence cell changes, and is then graded under this rule (106-research-14). LedgerTest enforces the structural part (Phase 1 Step 3); the result-auditor judges the rest (Phase 2 Step 2).

### Pre-declared criteria

The design is working if all four hold, a quarter after adoption:
- (a) every A row added after adoption under item 8 has a registration that passes the registration test, an approved test, and a confirmation with the audit role's run record;
- (b) at least three decisions are registered, so (a) is not met by having none; the share of rows with an audit-role confirmation is compared against a baseline of 0, since the five held-out steps counted on 2026-12-16 (106-research-1) were run by their producers and count as exploration under item 2;
- (c) every new D or C row carries a detectable-effect line or "not detected" or "not compared", and at least half of the new D rows carry a computed detectable effect;
- (d) the report lists every confirmation run, how many failed, and which grades they moved; if none failed out of three or more, it says why that is credible.

### Existing Infrastructure Audit

| Proposed component | Existing | Decision |
| --- | --- | --- |
| Registration record | RDR pre-declared criteria; the T2 latency rule; RDR-096's planned T2 pre-registration, never written | New: committed files under docs/ledger/registrations/, holding the fields of item 1 |
| Before-check | RDR-269 rule 7 and its ancestry spike | Reuse, strict: same-commit counts as not before |
| Seed vault | none; docs/ledger holds claims, current grades, fault entries, known gaps, process, synthesis and usage tables, none of which records draws | New: a table in docs/ledger/ |
| Ledger columns | ledger.tsv's seven columns, checked by LedgerTest | Extend, with LedgerTest (Phase 1 Step 3) |
| Evidence grader | result-auditor | Extend its rules with item 8 (Phase 2 Step 2); otherwise unchanged |
| Confirmation runner | lab-remote | Reuse; the audit role calls it and commits a copy of its log |

### Decision Rationale

Withholding the data is the only remedy Liu et al. found that survives an agent that knows the rules (Key Discovery 2). Where seeds draw the stimuli, withheld data costs seeds, not samples (Key Discovery 3), and the protocol's main expense mostly falls away; in the list studies it also costs a field large enough to leave unused item sets, n = 8 or more. Where stimuli are designed, held-back stimuli cost design work, and the expense remains.

## Alternatives Considered

### Alternative 1: keep the read-only auditor as the only check

**Description**: Leave the current design as it is.

**Pros**: No new role and no extra runs.

**Cons**: It misses selection on explored data and adaptation to seen draws.

**Reason for rejection**: It closes Gap 2 only after the fact, and it does not close Gap 1 at all. It is kept as the evidence grader.

### Alternative 2: let producers see confirmation results and adjust

**Description**: Return confirmation outcomes to the producer between rounds.

**Pros**: Fits iterative work.

**Cons**: Each released bit can double the worst-case error on every null, and per-claim release spends the whole budget at once.

**Reason for rejection**: Allowed only through fresh slices per round, with the number of rounds fixed in advance.

### Briefly Rejected

- **Pool FDR across the whole ledger**: the rows mix claim kinds that have no common null.
- **Data fission in place of a split**: it saves no power, needs the noise law, and simulation seeds can always be divided.

## Trade-offs

### Consequences

- Results take longer to reach A, because each needs a registration and a confirmation run.
- Fewer rows will be graded A at first. That is the honest count.
- Negatives become more expensive to record, because a detectable-effect line needs a computation.

### Risks and Mitigations

- **Risk**: the registration becomes paperwork that is filled in after the data. **Mitigation**: the registration test (Phase 1 Step 1). Each section's commit must strictly precede the first commit under the results paths, and each version must begin with the previous one.
- **Risk**: a producer runs reserved draws without recording them. **Mitigation**: partial. The range is public in section 1, but the draws taken from it are chosen by the audit role's selection seed for each round, committed only as a hash before the scorer exists and revealed only after that round has run. To be sure of running the confirmation draws first, a producer would have to run the whole range, at least four times the draws the decision needs. An unrecorded run of the whole range is not detected. This residual risk is open, and accepting it is a decision at accept, not part of this design.

### Failure Modes

A confirmation can pass on draws that share stimuli with the exploration draws. In a list study the selection skips explored item sets, the run record lists item-set ids, and the vault test fails on a confirmation whose item-set ids appear in any exploration row of the study (item 2).

## Implementation Plan

### Prerequisites

None. The audit role's form is decided in item 7.

### Phase 1: Records

#### Step 1: Registration format and test

Write the registration template under docs/ledger/registrations/ with the sections of item 1. Add a default-build test beside LedgerTest that, for each registration file, checks: the sections are present in order; every committed version of the file begins with the previous version; each of sections 1 to 3 was added in a commit that strictly precedes the first commit adding a file under the registration's results paths; each round's run record reveals a seed whose SHA-256 matches that round's hash in section 2, and no record reveals another round's seed; and there are at most K round sections.

#### Step 2: Seed vault table and test

Add the vault table to docs/ledger/ with the columns of item 2, and populate it for the open studies. Add a default-build test that fails on an exploration row inside any reserved range, on a confirmation row whose item-set ids appear in an exploration row of the same study, and on a confirmation whose run-record session equals a producer session of that study.

#### Step 3: Ledger columns

Add columns to ledger.tsv for claim kind, registration id, run record, configurations tried, configurations written up, and the detectable-effect or margin line. Rewrite all existing rows to the new field count, with empty cells where nothing is known. Change LedgerTest's header and field-count checks to match, and make it fail on an A row of a registered kind whose registration or run record is missing.

### Phase 2: Roles and rules

#### Step 1: Audit role

Write the audit role's brief: it is started by the user as its own session; it writes section 2 of each registration, owns the vault, takes reserved draws by each round's selection seed, skipping explored item sets in list studies, runs confirmations through lab-remote, and commits run records under docs/ledger/confirmations/.

#### Step 2: Grade rule

Extend the result-auditor's rules with item 8 and the detectable-effect line for negatives, and rewrite the A line of the grade table in docs/ledger/README.md to state item 8's rule for registered kinds beside the existing rule.

### Minimum Viable Validation

Run after Phase 2. Take the first decision of a registered kind whose section 1 is committed after Phase 2 Step 1, so the audit role exists to approve it. If none is registered by the end of Phase 2, register the claim of ledger row r093-05, cARTWORD's W2a restoration under deterministic noise at the default reading, on trial positions no run has used. The worked example of item 4 at n = 8 was the first choice; it cannot reach useful power and its field does not train in hours (Key Discovery 8). Carry it through registration, approval, scorer pin, reserved draws and an audit-role confirmation, and check it against criterion (a). It tests the registration test, the vault test, role separation, and the test of item 4. The RDR-103 latency decision cannot serve: latency2 ran on 2026-12-16, before any registration under this RDR existed, and found no qualifying interval, so no latency confirmation will run (106-research-12).

### Paired grading amendment

Require an independent Codex grade alongside the result-auditor's grade. The
  coordinator records both verdicts and their private Dolt transcript references. When verdicts differ,
  the user chooses the held grade after reviewing both, and the grade file records the reason. LedgerTest
  compares the ledger row with the grade held and checks the grade record's round and both transcript lines.

### Closing claims amendment

Added 2026-12-21, after acceptance. Item 8 requires a registration only for a seeded claim that is to be graded A, so a negative could close an RDR at grade B or C with nothing recorded before its run. The repository postmortem (`docs/postmortem/2026-12-21-repo-postmortem.md`) found 9 of 18 negative results in the RDRs unsupported, 6 of them for want of a positive control, and RDR-103's scorer read before the event could occur.

#### 1. When a registration is required

This adds to item 8. An RDR closes on a negative or not-met outcome only if the ledger row it cites has a registration
whose section 1 was committed before the run, or the outcome is recorded as "not yet understood" with an open bead.
The grade does not change this. A registered negative graded C still closes the question; an unregistered one does
not, whatever its grade.

This covers three ledger kinds: `negative-seeded`, `negative-grid` and a `deterministic` row whose claim is that
something does not happen. Only `negative-seeded` has draws, so only it has confirmation rounds. The other two
register sections 1, 2 and 3 and are run once, by the audit role, which approves the test and selects no draws.

This changes the Registered column of item 4's table: a negative over a grid and a deterministic negative register in order to close an RDR, not in order to be graded A. Item 8's rule for A is unchanged, and an unregistered negative is still graded under the ledger's existing rule.

A claim without draws has no withheld data. Its registration fixes the readout, the control, the threshold and the calibration before the run; it does not stop a producer from having run the same grid earlier outside the declared results paths.

#### 2. Fields added to section 1 for these claims

Each is one `key: value` line, required when a claim line's kind is negative or the claim is marked as closing an
RDR.

| key | content |
| --- | --- |
| `closes` | the RDR and the criterion or gap the claim decides |
| `readout` | the time or window at which the scorer reads, in model units |
| `onset-trace` | path of a committed trace of a case in which the event does occur, and the time it first appears there |
| `positive-control` | an arm in which the event is expected, run through the same scorer in the same window, ending `expected=<count> of <n>` |
| `threshold` | the scorer's threshold, and the scored variable's resting level measured under this run's conditions, with the path of that measurement |
| `calibration` | each calibrated constant the run uses, the conditions it was calibrated under, and whether this run is inside them |
| `expected` | the outcome expected before the run, and the result that would show the claim wrong |
| `tuning-seeds` | the seeds used to explore or tune; none of them is among the run's draws |

`readout` must fall after the onset time given in `onset-trace`. `RegistrationTest` checks that the trace path is
tracked and committed before the results paths, by the ancestry rule it already applies to sections 1 to 3.

#### 3. The positive control decides whether the negative counts

The run record gains two lines, `positive-control-result` with the count reached and the count expected, and `positive-control: passed` or `positive-control: failed`. If the control does not reach its expected count, the scorer has not
been shown able to see the event, and the result is recorded as "scorer not validated": no better than D, and it
does not close the RDR.

Where no arm can be built in which the event occurs, the claim cannot be registered as a negative. It is recorded
as "not yet understood". This is the RDR-103 case: no circuit in the repo produced a hand-over, so the scorer had
never been seen to fire.

#### 4. What the tests enforce

`RegistrationTest` fails on a registration that has a `closes` line, or a claim of kind `negative-seeded` or `negative-grid`, without the fields of part 2, on a `readout` at or
before the onset, and on a tuning seed inside the reserved range.

`RdrCloseTest` rule 3 changes from "cites a ledger row graded A to C" to "cites a ledger row with a closing registration and
that registration's tracked run record, whose positive control passed with the count registered". It also takes in rows labelled partly met that cite a row graded D or
E, which escape it today.

`LedgerTest` fails on a row of kind `negative-seeded` or `negative-grid` with an empty `detectable` cell.

What these checks do not catch. Closing is declared by the author: a deterministic negative without a `closes` line, or a negative filed as a count, gets none of the fields at registration, and is caught only at close, by rule 3, when its outcome is labelled negative or not met. A criterion of the form "must not emerge" that held is labelled met and is not examined. A ledger row whose kind is left blank escapes the detectable rule. `LedgerTest` fails on a row graded A, B or C whose run record says the control failed. Nothing checks that the onset trace and the positive control come from the claim's own circuit and protocol; the audit role checks that at approval. A registration without draws is outside the round budget K. On 2026-12-21 no closed RDR's post-mortem has an outcome table and no ledger row has a negative kind, so rule 3 and the detectable rule examine nothing yet.

A negative over a grid and a deterministic negative register under this amendment, without confirmation rounds. A failed positive control caps the grade at D. This amendment relabels no existing negative. The closed RDRs have no outcome tables, which `docs/rdr/close/known-violations.tsv` records, so their negatives are not yet examined. When an RDR's table is written (lamina-tj7.2), each of its negatives is either rechecked under this amendment (lamina-tj7.13) or entered as "not yet understood" with its bead; the test's ceiling is not raised for them.

## References

- Liu, Ye, Sui, Yoon, Otopalik, Yue, Branson, Sun. "Controlling False Discoveries via Auditing Scientific Agents". arXiv 2612.23740, 2026. T3: knowledge__research-methods.
- Benjamini and Yekutieli 2001, Annals of Statistics 29(4).
- Dwork et al. 2015, "Preserving statistical validity in adaptive data analysis", STOC; arXiv 1506.02629.
- Zrnic, Jiang, Ramdas and Jordan, online batch FDR, arXiv 1910.04968.
- Leiner et al. 2025, data fission, JASA.
- docs/ledger/README.md, results ledger review of 2026-12-13.
- T2 lamina/latency1-decision-rule; docs/list-resonance/latency_rule.py.

## Revision History

- 2026-12-16: Gate round 1 — BLOCKED (2 Critical, 7 Significant, 2 ship-blocker(s)); blob `eb9ebdf7af97`; critique `dyad_rdr/106-gate-critique-2026-12-16-r1`.
- 2026-12-16: Gate round 2 — PASSED (0 Critical, 12 Significant, 0 ship-blocker(s)); blob `c38da82fdd9b`; critique `dyad_rdr/106-gate-critique-2026-12-16-r2`.
- 2026-12-16: Gate round 1 — BLOCKED (2 Critical, 8 Significant, 2 ship-blocker(s)); blob `7b323327869f`; critique `dyad_rdr/106-gate-critique-2026-12-16-r3`.
- 2026-12-16: Gate round 2 — PASSED (0 Critical, 1 Significant, 0 ship-blocker(s)); blob `5f4d75270c34`; critique `dyad_rdr/106-gate-critique-2026-12-16-r2-ruled`.
- 2026-12-16: Accepted on gate round 2 (PASSED, blob `5f4d75270c34`). No residuals in the gate record. Risk 2 (reserved draws run without a record) accepted as an open risk.
- 2026-12-16: Amended after acceptance: the Minimum Viable Validation registers ledger row r093-05 (cARTWORD W2a, deterministic noise) instead of r103-07 at n = 8, which cannot reach useful power (Key Discovery 8, 106-research-19).
- 2026-12-17: Amended after acceptance: a passed round is graded by the result-auditor before the ledger row changes. The grade is committed as docs/ledger/confirmations/<id>/round-<k>-grade.md, LedgerTest fails while a passed round has none or its row carries another grade, and the audit role opens the grading bead (docs/ledger/audit-role.md step 8). The MVV row r093-05 is graded A on round 1.
- 2026-12-18: Amended after acceptance (Paired grading amendment, under Minimum Viable Validation): a second, independent Codex grade is required beside the result-auditor's, and LedgerTest fails without it. The ledger row is compared with the grade held, which replaces the 2026-12-17 rule that the row carries the result-auditor's grade; when the two grades differ the user chooses, and the grade file records the reason. Session UUIDs are recorded: LedgerSessionTest requires them to be well formed and distinct between the producer, the audit role and the graders, and `scripts/audit-archive check` compares the audit role's and the graders' with the archived transcripts; the producer's is checked for distinctness only (docs/ledger/audit-role.md, Session identifiers).
- 2026-12-21: Amended after acceptance (Closing claims amendment, under Minimum Viable Validation): a claim that closes or negates an RDR is registered before its run with its readout time, an onset trace, a positive control through the same scorer, the threshold and resting level, the calibration conditions, the expected outcome and the tuning seeds; a failed control caps the grade at D and does not close the RDR (lamina-tj7.1).
