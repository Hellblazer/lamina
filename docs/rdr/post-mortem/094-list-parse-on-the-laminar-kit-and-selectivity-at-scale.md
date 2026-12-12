# Post-Mortem: RDR-094 LIST PARSE on the laminar kit, and list-chunk selectivity at scale

> Prose: see REGISTER.md in the parent directory. The reader is the next person
> about to make the same mistake: what we expected, what happened, what to
> check first next time.

## RDR Summary

RDR-093 built a laminar kit and proved it on one paper. RDR-094 asked three things of it: run LIST PARSE's
population dynamics on the same kernels (Gap 1), carry a masking field whose winner is the chunk for the
stored list, item set and order, when there are hundreds of chunks (Gap 2), and measure what a whole step
costs at those sizes (Gap 3). Research found that no published field selects exactly over 205 to 3,609
chunks as printed, so the design carried a KG14-shaped field with four calibrated gains.

## Implementation Status

Implemented, with the scope the RDR states. Gap 1 is closed at the level of the equations: LIST PARSE eqs
2, 3 and 5 run on the kit, and 12 live tests agree with the legacy classes. Gap 2 is closed at 205 chunks
in sample only; out-of-sample evidence is the study `lamina-8jf`. Gap 3 is measured: a kit step is 2.5 to
3.3 times a hand-fused step, and one hold-out pass takes 20.9 s.

---

## Implementation vs. Plan

### What Was Implemented as Planned

- Kit changes K1, K5 and K51, bit-identical for cARTWORD at every commit (Step 1).
- `cortical.listparse` with A0 fidelity of eqs 2, 3 and 5 on the production class (Step 2).
- `cortical.kg14`: the time-step rule chose 2^-8; 320 of 320 exact at 64 chunks and 1025 of 1025 at 205,
  each equal to the probe; the hold-out at the probe's 71 of 80 (Step 3).
- A hand-fused oracle, JMH at 205 and 3,609 chunks, the role-kernel step at the hold-out sizes, and the
  pass cost written on `lamina-8jf` with the P2 rule (Step 4).

### What Diverged from the Plan

- Kit change cost: The plan expected bit-identical kit changes and recorded cost. K1's per-cell
  coefficient first cost the factored masking pass 22 to 31%, and its per-cell path 18 to 22%. Both were
  fixed (ebbf0f1, 041de99); the cARTWORD step still pays 3.6 to 7.4% against noise of about 5%. The RDR
  recorded the cost only at close (discovery 16).
- Test split: The plan said tests "split by one rule, applied in code". The rule became a
  javac-attributed classifier with a weight harness, and the surface it checks against was drawn by the
  RDR. 21 tests moved, 12 run live, 62 stay legacy-only; 24 of those touch no weight (ART-q1c2.7).
- Hold-out disposition: The plan said a difference is either the integration method or a defect.
  Three trials were neither: two chunks with identical trajectories, where FP32 rounding picks the winner.
  The rule gained a symmetric-tie case after implementation.
- Readout and description: The readout's tie rule (lowest index) and the description's validation
  (sets, orders, finite W, zero off-set weights) were added in code review, not designed.
- Oracle and bounds: One oracle could not separate fusion from algebra, so it has two feedforward
  forms. The declared free-running bound (1e-5) failed on drift accumulated over runs, and the complement
  bound (1e-8) failed at 1 ulp. The criterion became one step from the kit's state (1e-6, or 2 ulps), with
  the free-running runs held to equal winners and crossing step within one.
- Close: Two close critiques found claims stronger than the evidence: 205 chunks read as closed
  though it is in sample, the hold-out's missed 80 of 80 bar was unstated, the RDR-031 figure clause was
  called adopted unchanged though it is met only in part (neither printed model reproduces its own figure's
  magnitudes), and the slow 205-chunk gate is
  outside CI. The RDR text was corrected before close.

### Existing Infrastructure Reused Instead of New Code

- The kit's `FactoredMasking`, `WeightedSum`, `Hill` and `GateSet` carried both circuits with no new term
  kind, as discovery 11 and research 1 predicted.

### What Was Added Beyond the Plan

- `ListParseSplitTest`'s classifier and the W and M harness.
- `Kg14PassSteps`, which turns the benchmark's JSON into the pass cost.
- The symmetric-tie disposition and the readout tie rule.

### What Was Planned but Not Implemented

- The Test Plan's rate-gate scenario for RDR-095's equilibrium solves: deferred to ART-q1c2.2.6, because
  K55 and K57 belong to RDR-095.
- Moving the 24 weight-free legacy-only tests: ART-q1c2.7.

---

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Unvalidated assumption | 2 | hold-out differences assumed to be integrator or defect; free-running bound declared before the one-step difference was measured | Yes — spike |
| Framework API detail | 0 | | |
| Missing failure mode | 2 | K1's per-cell fill cost in the masking pass; symmetric ties decided by rounding | Yes — spike (JMH caught the first) |
| Missing Day 2 operation | 1 | slow 205-chunk and hold-out gates outside CI, no digest for the new circuits | Yes — source search |
| Deferred critical constraint | 1 | out-of-sample selectivity left to `lamina-8jf` | No |
| Over-specified code | 0 | | |
| Under-specified architecture | 1 | readout tie rule and description validation | Yes — review of the design |
| Scope underestimation | 1 | the test split became a classifier | No |
| Internal contradiction | 2 | Gap 2 "closed" against a missed hold-out bar; RDR-031 "adopted unchanged" against discovery 12 | Yes — reading the RDR against its own records |
| Missing cross-cutting concern | 0 | | |

---

## RDR Quality Assessment

### What the RDR Got Right

- Measuring the published fields before choosing one. Discoveries 7, 10 and 12 each killed a candidate
  with a measurement, and the chosen field came from a pre-declared calibration rule.
- Hard gates with exact counts at 64 and 205 chunks, and a hold-out compared pick by pick against the
  probe, with every difference explained or failing.
- Stating the pass cost as the unit of the next study and the rule that orders P2 against it.

### What the RDR Missed

- Which results are in sample. The 64- and 205-chunk gates rerun the sizes and weight draws the gains were
  fitted on; the RDR knew this (Risks) but its Gap 2 text read as closed.
- Who runs the slow gates after the RDR closes.
- That agreement with legacy code and A0 against printed equations do not meet a figure-fidelity rule
  when the printed model misses its figure.

### What to Check First Next Time

- For every gate, say whether its data was used to choose the design.
- For every slow gate, name the run that protects it once the work merges.
- Measure the one-step difference before declaring a free-running equivalence bound.

## Addendum, 2026-12-09

The text above is the record at close and is left as written. Two of its items have since changed.

The 24 weight-free legacy-only tests (lamina-s3h, formerly ART-q1c2.7) have been dealt with. 19 moved onto the kit, 3 turned out to reach no legacy class and are counted as legacy-free, and 2 stay legacy-only for stated reasons. The capacity check in `feedbackOption` was split into its own kept test, so the total rose from 83 to 84. The split now reads 40 moved, 3 legacy-free and 41 legacy-only. Of the 40 moved, 30 run live and pass on both circuits, one of them the slow-tagged probe, which now asserts kit and legacy agreement; the other 10 are disabled on both. The planned-but-not-implemented item for this move is done. The other 38 legacy-only tests still wait on the learning laws (lamina-fs7). RDR-094 Step 2 carries the current table.

The 205-chunk exact-selection result, in sample at close, has been checked on fresh weight draws (lamina-8jf, lamina e210759). Seeds 5 to 9 gave 1025 of 1025 exact picks over every ordered list of 1 to 4 items, against a bar declared before the run, and the LSODA probe agreed on 100 sampled lists. Correction, 2026-12-12 (lamina-mi8, lamina-95l): the field is unchanged by relabeling the items, so every list of one length in a draw has one outcome. The 1025 lists are 20 outcomes, 5 draws at 4 list lengths, all exact; the Wilson lower bound over draws is .566, and 5 draws cannot reach a bar of .95.

The nine hold-out misses at 516 to 3,609 chunks were studied under a protocol declared before any run (lamina-8jf, `docs/masking-field/kg14-scale-study/PROTOCOL.md`, results in lamina f01e6ee). Every harness and reproduction gate passed, and the LSODA probe agreed in sign on all 18 checked trials. The outcome is O2: the calibrated gains do not carry KG14's fixed-parameter claim past 205 chunks. The label is "H1 sufficient". With the masking normalizer scaled by field size, a counterfactual run that was never adopted, the right chunk wins on all 80 hold-out trials. The direct term accounting in the unchanged run does not show dilution at work, though. The normalizer comparison holds in 0 of 9 misses, and the superset-twin reading holds in 4 of 9, under the rule that both of its readings must agree. So scaling the normalizer is enough to remove the misses, but the cause is not traced inside the run. The protocol makes O2 terminal, and no gains or readings were tried.
