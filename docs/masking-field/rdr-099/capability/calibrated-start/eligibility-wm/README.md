# lamina-63u: eligibility read from working memory, reset plus fast commit, from the calibrated start

Seeds 5, 6, 7. Same arm as `../eligibility/` (`resetfastset`: `MatchKind.IDENTITY`, fast commit A = 1000, horizon 300, instar eq 12 at alpha 1.0, 1,000 times the printed rate, sizeNormalized, calibrated start per chunk as read from the print), same declared bar, same scoring (frozen weights, no teacher, no search, `Kg14CapabilityLearned.score`), same plateau rule (3 unchanged checkpoints, at most 100 passes), same no-worse-than-start rule. One change: the item set that decides which chunks may learn the list is no longer the teacher's key. It is read from the circuit's item working memory. Arm name `resetfastwm`.
Files: `census.md` (before learning), `seed5/`, `seeds6-7/` (scores, resets per pass, per-chunk and per-list diagnostic, assignments, `summary.txt`, `host.txt`).

## Result

Bar MET on seeds 5, 6 and 7, every line. Each run settled in 4 passes with recognized 205/205 (Wilson [.982, 1.000]), order 500/500, no chunk holding more than one list, 205 of 205 chunks committed. In all 820 learning trials of each seed the chunks the working memory named were exactly the chunks of the list's item set (0 trials differ), and no chunk was above the selection level before the read (0 trials).

| seed | field | recognized | order | noise 10% | noise 20% | noise 30% |
|---|---|---|---|---|---|---|
| 5 | structured | 205/205 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .972 [.955, .982] | .830 [.798, .858] |
| 5 | calibrated start | 39/205 = .190 [.142, .249] | .850 [.816, .879] | .923 [.899, .942] | .835 [.803, .863] | .763 [.728, .796] |
| 5 | learned (WM eligibility) | 205/205 = 1.000 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .968 [.951, .980] | .828 [.796, .856] |
| 6 | structured | 205/205 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .970 [.953, .981] | .817 [.784, .846] |
| 6 | calibrated start | 37/205 = .180 [.134, .239] | .856 [.823, .884] | .927 [.903, .945] | .862 [.832, .887] | .748 [.712, .781] |
| 6 | learned (WM eligibility) | 205/205 = 1.000 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .972 [.955, .982] | .830 [.798, .858] |
| 7 | structured | 205/205 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .973 [.957, .984] | .832 [.800, .859] |
| 7 | calibrated start | 42/205 = .205 [.155, .265] | .878 [.846, .904] | .925 [.901, .943] | .867 [.837, .892] | .765 [.729, .797] |
| 7 | learned (WM eligibility) | 205/205 = 1.000 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .972 [.955, .982] | .828 [.796, .856] |

Bar lines, each seed: recognized >= .99 with lower >= .95 pass (lower .982); order >= .99 pass (1.000); noise 20 within 3 points of structured pass (.968, .972, .972 against .942, .940, .943); noise 30 within 5 points pass (.828, .830, .828 against .780, .767, .782); noise 20 and 30 not below the start by more than its half-width pass (the learned values are above the start's in every seed).

Training: resets per pass, seed 5: 427, 2, 0, 0; seed 6: 467, 30, 1, 0; seed 7: 460, 1, 0, 0. Resets on 4-3-2-1 in pass 1: 12, 14, 2. Credit (trial winner equals the finally assigned chunk) 1.000, .999, 1.000. End state in all three seeds: 205 of 205 tagged chunks match their tag in size and item set, cosine to the tag's crossing template median 1.0000 min 1.0000, every tagged chunk wins its own list unaided, 0 captors.

Against the teacher-key run (`../eligibility/`): the same verdict and the same scores to the third decimal (seed 7 noise 30 reads .828 here and .827 there; the assignment files differ in a few lists' chunk choices). The run is not bit for bit the teacher-key run because the mask reaches the circuit later: the key shuts the chunks outside the set from the first step, the WM rule at the end of the presentation (t = 5.25 for a four-item list). Pass 1 resets differ by one on seed 5 (427 against 426).

## The rule

A chunk is eligible on a trial when every one of its items is active in working memory and its size equals the number of active items, that is, its item set is the active set. Code: `WmEligibility` (match package), wired in `SearchLearner` through a new constructor; `IdentityTags.restrict` and `MatchReset.shutForbidden` carry it to the reset gates, which shut the chunks it does not name exactly as the teacher's key does (`IdentityTags.forbidden`, gate 1, not counted as resets).

Variable read: the gated signal `x_i Z_i`, the item activity of KG14 eq 2 times the habituative gate of eq 7. It is the signal the chunk field reads: eq 6's bottom-up sum is `3 sum_{i in J} x_i Z_i W_iJ`, and `Kg14Circuit.bottomUp` is built from it. Z stays within .005 of 1 over a presentation, so the choice between `x` and `x Z` does not move the census.

When: at the end of the presentation, the step after the last pulse (t = (n - 1)(alpha + beta) + alpha for an n-item list, 0.75, 2.25, 3.75, 5.25). Not at the start of the trial: working memory is empty there, nothing is active, and no chunk is eligible (census.md, second table: 0 of 205 lists). The end of the presentation is the presenter's event (the harness knows when it stops writing items), not the teacher's identity. The identity reset still uses the teacher's printed identity; only the set comes from WM.

Why the end of presentation is a safe time to shut the others: the circuit has no chunk-to-item path, so the WM trace of a list is the same whatever the weights and whatever the chunks do. And no chunk is above the selection level (.2) before the read. Measured on the structured field and on the calibrated start of seed 5, with no search and no learning, the first crossing of any chunk comes at least 4.6 time units after the end of the presentation on the structured field (list size 4; 5.5, 7.7, 11.1 for sizes 3, 2, 1) and at least 2.9 on the calibrated start (5.3, 6.8, 10.9). In the learning runs the counter says the same: 0 trials of 820 per seed with a chunk above .2 at the read.

Threshold, engineered: `WmEligibility.ACTIVE = X_INPUT / 4 = .0025` (tagged `engineering:`). From the trace: an item that was not presented has `x_i Z_i` exactly 0 at every step (eq 2's drive for item i is `.01 I_i + y_i`, and both are 0 until it is presented, and `y` copies `x`). A presented item reaches .0023 a quarter of a time unit into its pulse, .0042 at half, and .0058 at the pulse end; at the end of the presentation the lowest presented-item value over the 205 lists is .005786 (a four-item list's first item; one-item lists .005831), the highest absent-item value is 0. The census at nine thresholds shows the same 205 sets for every threshold from 0 to .0057 and breaks at .0058 (85 of 205 lists) and above (census.md, third table): the rule is not tuned to a knife edge, the band is the whole interval (0, .0057], and .0025 sits inside it, 2.3 times under the weakest presented item.

## Census before learning (`census.md`)

WM read at the end of the presentation, threshold .0025, against `Kg14CapabilityTeacher.setKey` (chunk j eligible for list l when its item set equals list l's):

| list size | lists | WM set equals the teacher's set | chunks WM names that the teacher does not | chunks the teacher names that WM does not | eligible chunks per list (s!) | lowest x Z of a presented item | highest x Z of an absent item |
|---|---|---|---|---|---|---|---|
| 1 | 5 | 5 | 0 | 0 | 1 | .005831 | 0 |
| 2 | 20 | 20 | 0 | 0 | 2 | .005818 | 0 |
| 3 | 60 | 60 | 0 | 0 | 6 | .005803 | 0 |
| 4 | 120 | 120 | 0 | 0 | 24 | .005786 | 0 |
| all | 205 | 205 | 0 | 0 | | | |

205 of 205 lists. The census is on the structured field of seed 5; the working memory does not depend on the weights, so it holds for the three seeds (their fields share sets and orders), and the in-run check confirms it on the real trials (820 per seed, 0 differ).

## Not shown

The learner no longer gets the item set from the teacher, but it still gets two things from outside: the list's identity (the reset's mismatch input, printed and supervised, as before) and the moment the presentation ends. A rule that reads the set from WM at the end of the presentation is a departure from RDR-100 as the key was: KG14 does not print which chunks may learn, and this shows that what the item working memory holds at the end of a list is enough to name them. It does not show that this is what KG14's network does by itself. The pass is supervised (the teacher's identity drives the reset). Not tested: the printed alpha with the rule, A = 0 with the rule, the random start with the rule, size-only eligibility, eligibility read earlier than the end of the presentation (the chunks of a prefix set would then be eligible), and a list with a repeated item.

## Writes before the read

The chunks the read shuts are not shut before it, so they can write during the presentation: eq 12's write and the fast-commit write are scaled by f(c) and every chunk has some c > 0. Measured on a 64-chunk field with fast commit A = 1000 and this rule, 24 trials (`WmEligibilityTest`): the largest change of a weight of a chunk outside the list's set is 4.9e-4 in a trial, against .94 for a chunk that learns; with the teacher's key, which shuts them from the first step, it is 6e-8 (`IdentityTagsTest`). The end-state templates are exact (cosine 1.0000) in all three seeds.

Seed 6, pass 2 had 1 trial with no winner (credit .995 in that pass); in the key arm (`../eligibility/`) the same pass had 2. The lists were won in later passes.

## Tests

Scratch clone of 47ee844 (head of develop; the match package is 68445cc's) plus these files, `lab-remote -c lab-m` (chas): 117 pass, 0 fail (114 of the earlier eligibility round plus 3). `IdentityTagsTest` 12, `MatchResetTest` 15, `SearchLearnerTest` 3, `CommitmentTest` 9, `FastCommitTest` 8, `ShapeMatchTest` 9 (the teacher-off and keyed digests, unchanged), `CorticalStructureTest` 5 (every literal tagged), `Kg14BitIdentityTest` 1, `Kg14CapabilityLearnedTest` 8, `Kg14CapabilityCalibratedTest` 2, `Kg14CapabilityTest` 11, `Kg14CapabilityStatesTest` 7, `Kg14LearningProtocolTest` 14, `Kg14LearningControlsTest` 10, `WmEligibilityTest` 3 (new: the active set names the chunks of that set; in a trial the chunks read from WM are those of the list's item set for every list of a 4-item field, none above .2 before the read, the winner of the list's set; a key with WM, no teacher or another field is refused). An earlier run of the same set failed `CorticalStructureTest.shuntingEquationHasOneOwner` on one expression in `SearchLearner` (`(list.length - 1) * ...` matches the shunting-form pattern); it was rewritten as an integer first (same arithmetic) and the set rerun green. The learning runs above were made before that rewrite.

Run: `run-calibrated.sh eligwm 1.0 100 1 3 resetfastwm 5 6 7` under `lab-remote -c lab-m` (script unchanged, in `../`); seeds in parallel threads, 242 to 247 s each. Census: `Kg14CapabilityWmCensus <out> 5`.

## Main code (additive)

`match/WmEligibility.java` (new); `IdentityTags.restrict(boolean[])` (new method, refused with a key); `MatchReset.shutForbidden()` (new method); `SearchLearner` (a new constructor with a `WmEligibility`, a read at the end of the presentation in `run`, `wm()` and `wmEarlyTrials()`; the existing constructors delegate with null and no step changes without it). Test side: `Kg14CapabilityTeacher.Config` gains `wm` (the old constructors stay), `Kg14CapabilityCalibrated` arm `resetfastwm`, `Kg14CapabilityWmCensus`, `WmEligibilityTest`.
