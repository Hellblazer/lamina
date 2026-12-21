# Post-Mortem: RDR-103 laminar resonance between list chunks and working memory

## RDR Summary

RDR-103 closed the loop between RDR-102's list store and KG14's list chunks: layer 6 of LIST PARSE reads back into the chunk field, and each chunk gets a habituative gate on its top-down output and its self-excitation, with the bottom-up path gated per item. It asked three things. Does exact replay survive the closed loop (criterion (a)); do rows learned with top-down acting in the modulatory form keep replay and order (criterion (b)); and does the gated circuit hand a prefix's chunk over to the chunk of a longer list when a later item favours it, the resonant transfer that ARTWORD shows and cARTWORD's print does not (criterion (c)).

## Implementation Status

Partly implemented: Gap 2 is closed in reading b2, Gap 1 is closed as dependence only, and Gap 3 is not closed. The gates, the closed loop and the b1 store were built behind options that leave KG14 and RDR-102's recall bit-identical when off. Both arms of criterion (a) held (300 of 300 lists exact, MET at block 3, both controls silent), criterion (b) held on b2 (80 of 80, where Key Discovery 13's additive form gave 0) and on b1 (0 of 650 rows over the off-list bound), and criterion (c) ended at calibration as T4, not found: no grid delay gave a transfer under the gates. Gap 1's dependence was test-guarded since Phase 2; its size at g_X and the reinforcement it names had no criterion and were checked at close, outside any verdict. Records: docs/list-resonance/README.md "Results" and its Gap 1 section, T2 dyad_rdr/103-outcome. These are the study's own verdicts, not ledger grades: the results ledger (docs/ledger/ledger.tsv) grades the Phase 3 results as r103-01 to r103-16, and has no row or registration for criterion (a)'s two arms, for criterion (b) on b1 or for the Gap 1 check, so those are ungraded.

| Gap | Status | Evidence |
| --- | --- | --- |
| 1: chunks and working memory do not resonate | Partly closed: the dependence is closed, a reinforcing match is not shown | With the loop open the cued chunk is identical whichever row is read into layer 6 (0 of 35 cues change); with it closed 35 of 35 change, by at most .035 without the gates (own row ends higher in 32 of 35) and 2.40 with them (35 of 35). The check swaps the cued chunk's read-back row for another chunk's; it does not load working memory by presenting another list, and it ran on seeds 11 and 12 only. The loop gives the chunk's own row no lift: .956 open and closed without gates, .229 open and .232 closed with them (README, Gap 1 section) |
| 2: no top-down at learning time obeys the matching rule | Closed in reading b2; b1 survives the bar only | b2 (calibration seeds 11 to 18, loop open): 80 of 80 lists exact with the modulatory form against 0 of 80 with the additive form (Key Discovery 13). b1 (loop closed) replays the bar, which the default rows already met, so the count cannot discriminate; its rows differ from the default by 1.44 to 3.27 times the largest tap, it loses 31 of 300 lists under held noise against none for the default rows, and its off-list bound holds by construction (ledger r103-09, structural) |
| 3: no mechanism ends a resonance and hands over to a longer chunk | Not closed; the falsifier fired | In recall the self-excitation gate lowers the cued chunk from .96 to a stationary .23, still above the selection threshold .2, so it does not end the chunk there. In the probe, under G no chunk is above .2 at readout in 16 of 17 pairs at delays 0 to 1 and 17 of 17 from delay 2, and L never leads: the field goes silent instead of handing over. T4: 0 of 17 calibration pairs transfer at all 8 delays, at the calibrated gain, on pairs with prefixes of 2 and 3 items (no 4-item prefix passed the screen), with no condition on the grid showing a transfer, so no positive control. The ledger grades the grid result r103-10 D, with a second reading E recorded while the grid record was uncommitted; it has not been regraded since the record was committed |

## What Diverged from the Plan

- Criterion (c) never reached its scored run. The RDR provided this path (no d_in means T4 and Phase 4 runs criterion (a) only), but the plan's weight was on (c), and the scored-pair rules decided for it (lamina-slm, lamina-8tb) were encoded and tested in the harness without being applied to a scored run.
- The amplitude rule for g_X failed (5 of 80 recognized against x's 71, Key Discovery 23), and the gain was chosen by a recognition sweep instead, at 1/4 of the rule's value. The sweep scored recognition at the settled chunk, which is this RDR's reading; the RDR attributed it to RDR-102, whose reading is the first crossing.
- The gated cue read-back of the first design replays nothing (spike A, 0 of 80). Recall uses an ungated read-back during the cue, an engineered bypass recorded as departure 3.
- The strict reading of criterion (c) was extended after one probe-grid run had been launched and stopped unread. The README discloses it.
- Arm a2's draws were split across three machines to free chas; declared repeats matched byte for byte.
- Under held noise the b1 rows lose 31 of 300 lists where the default rows lose none. It is reported only, and its cause was not examined.

## Corrections to the RDR's text

At close the RDR body got only checkbox annotations and close notes; the two passages below are not rewritten, and these corrections stand in for them. Sources are named in each.

1. Key Discovery 24 and Critical Assumption 10 (Research Findings and Critical Assumptions). The RDR says that from delay 6 on the prefix's chunk holds in all 40 pairs, with L's chunk at c = -2.05 (median) at the final onset and -3.23 ten units later. Spike C's record (docs/list-resonance/spikes/c-takeover-no-gates/transfer.tsv, commit 6d738ef), recounted 2026-12-20, shows instead: at every delay from 6 on (6, 8, 16 and 32), the chunk leading at the final onset still leads ten units later in all 40 pairs, and that leader is P's committed chunk in 29 pairs and an untagged superset chunk in 11. The figures -2.05 (range -5.74 to -.87) and -3.23 (at most -2.11) are L's best chunk in the 29 pairs led by P's chunk, at d = 8 only; at d = 6 they are -1.34 and -3.13, at d = 16 -3.20 and -3.38, at d = 32 -3.49 and -3.42. The sentence that control C1 "would therefore show no transfer without gates at any delay on the grid" was a prediction from the open-loop spike, labelled Verified. Phase 3's probe grid measured C1 with the loop closed (docs/list-resonance/probe-grid2/pairs.tsv and grid.txt), where a transfer is P strictly leading at the final item's onset and L strictly leading at the readout. Under C1 no pair transfers at any of the 8 delays (0 of 17), so the prediction held on this grid. At delays 0, .5 and 1, L leads the readout in 6 of 17 pairs under C1, but in none of them had P led at the onset; P leads at the onset in 6 other pairs, which L does not take over. From delay 2 on L leads the readout in none. Under G, L leads the readout in none at any delay. The C0 column carries no information (README, probe grid section).

2. The recognition measure (Technical Design, the declared g_X recognition sweep; lamina-gxc). The sweep that chose g_X scores recognition at the settled chunk, the largest chunk above .2 ten units after the presentation ends. That reading is RDR-103's own; the RDR attributes it to RDR-102, whose measure is the first crossing. For STORE 2's x on seeds 11 to 18 the two readings give 71 of 80 (first crossing, Key Discovery 23) and 61 of 80 (settled chunk, Key Discovery 23). The 61 of 80 given there is the settled figure, and the held-out check compared settled with settled.

## What Was Learned

- An analytic fixed point is cheaper than a sweep and says whether a level is the design or a bug. The cued chunk's .23 under the gates looked like a defect; the gate's equilibrium with eq 6's terms gives .18 to .26 for 3 to 6 items, and removing one gate at a time put all of it on the self-excitation gate. The same gate in cARTWORD leaves a chunk no held state at all.
- Write a criterion for the claim a gap makes, not only for its weakest reading. Gap 1's dependence was guarded since Phase 2 by `ResonantListTest.theFieldDependsOnLayer6WhenTheLoopIsClosed` (bitwise, at a fixture gain); its size at g_X and the reinforcement that "resonate" means had no criterion, and were measured only at close, where the reinforcement turned out absent.

- A bar that is already full cannot show a gain. Criterion (a) used RDR-102's bar, which RDR-102 had met at 300 of 300; both arms held, and neither could show that the loop helps. The loop's effect was shown only by a diagnostic outside the verdict (docs/list-resonance/a1/loop-effect/). Pick a bar the change can move, or say before the run that the arm tests survival only.
- Count a transfer as the declared conjunction, and recount it from the per-pair table, not from one column. The record review caught a session counting "L leads at readout" as a transfer under C1 in 6 of 17 pairs; none was.
- An open-loop spike's prediction is not a verified closed-loop result. Key Discovery 24 labelled C1's behaviour Verified from spike C, which ran open-loop on another clock; the prediction happened to hold, but only the probe grid measured it.
- Recognition has two readings in this project (settled chunk and first crossing), and they differ by 10 of 80 lists for STORE 2's x. Name the reading wherever a recognition count is quoted.

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Unvalidated assumption | 3 | Amplitude-matching g_X (Key Discovery 23); the gated cue read-back loads layer 6 (spike A); C1's behaviour taken as verified from an open-loop spike (Key Discovery 24) | Yes: spike D and spike A found the first two before Phase 3; the third needed the closed-loop grid |
| Internal contradiction | 1 | The recognition measure attributed to RDR-102 (lamina-gxc) | Yes: source search of RDR-102 |
| Scope underestimation | 1 | Gap 1's reinforcement had no criterion; only its dependence was test-guarded, and the reinforcement was measured only at close | Yes: map each gap's own claim to a criterion before acceptance |
| Under-specified architecture | 3 | b1 twins and unsettled rows (lamina-chd); scored pairs and misses (lamina-slm); the foil predicate (lamina-8tb) | Yes: decided before the runs that use them |

## Follow-ups

- lamina-lyi: the per-chunk top-down gate on cARTWORD's port, testing Key Discovery 8.
- lamina-7gc: docs and a figure that still show a per-chunk bottom-up gate.
- Why the b1 rows lose lists under held noise was not examined.
- A further lever on transfer is a new RDR. Untried or unscored: a .2 threshold on the read-back (Alternative 3; `spike-gt` removed P's burial of L on 5 pairs), a higher gain (`gain2`: at twice g_X, G holds 18 of 80 lists against 6 without read-back), the d_late runs and longer prefixes.
