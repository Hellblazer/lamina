# lamina-0la: which departures does the pass need

`resetfastwm` (`../eligibility-wm/`) meets the capability bar on seeds 5, 6 and 7 with five engineered pieces together: the calibrated start (KG14 eq 8), the identity reset, fast commit A = 1000, alpha 1.0 (1,000 times the printed 0.001), and item-set eligibility read from working memory. This round puts one piece back at a time and runs the arm once on seed 5. An arm that passes on seed 5 also runs seeds 6 and 7.

Scoring, plateau rule (3 unchanged checkpoints, at most 100 passes), no-worse-than-start rule and the four bar lines are those of `../eligibility-wm/README.md`; the bar is declared there and was not changed. Harness: `Kg14CapabilityCalibrated`, four arms added by explicit name in `ArmConfig.of`. Each is `resetfastwm` with the piece named changed and nothing else:

| arm | alpha | fast commit | start |
|---|---|---|---|
| `resetfastwm` (reference, `../eligibility-wm/`) | 1.0 | A = 1000 | calibrated |
| `resetfastwmpa` | printed, `Kg14Params.LEARNING_RATE` = 0.001 | A = 1000 (alpha A = 1; the harness now holds alpha A = 1000, so the arm is now A = 1e6, `../printed-rate/`) | calibrated |
| `resetwm` | 1.0 | none (A = 0) | calibrated |
| `resetwmpa` | printed, 0.001 | none | calibrated |
| `resetfastwmrs` | 1.0 | A = 1000 | random, weights uniform on [0, 2 m_j] (`Kg14CapabilityLearned.randomField`) |

Correction (lamina-j3c): the conclusion below that alpha 1.0 is needed does not hold. The printed-alpha arms held A = 1000 while alpha fell from 1.0 to .001, so fast commit's rate alpha times A fell from 1000 to 1: the arm changed two things, and what it showed was a thousandfold slower fast commit. With alpha times A held at 1000 (A = 1e6) the printed alpha passes the bar on seeds 5, 6 and 7 (`../printed-rate/`). The tables and the conclusion are kept as the record of the run; where they say "printed alpha" they mean the printed alpha with fast commit a thousandth as fast. The code has changed since this run (lamina-nao, lamina-ym2), and the arms without fast commit were not rerun on it. The arm without fast commit at the printed alpha (`resetwmpa`, A = 0) stopped after 3 passes by the plateau rule, while one pass closed about 7e-5 of its distance to the learned state (probe LearnArmProbe, seed 5, not committed). The plateau rule cannot see learning that slow, so that 3-pass stop is an artifact of the rule and not a settled result.

Files: `seed5/` (four arms, scores, per-pass resets, per-chunk and per-list diagnostic, assignments, `summary.txt`, `host.txt`), `seeds6-7/` (`resetfastwmrs`).

## Result, seed 5

Wilson 95% intervals in brackets. Structured field on seed 5: recognized 205/205, order 1.000, noise 20 .972, noise 30 .830. Calibrated start: recognized 39/205, noise 20 .835, noise 30 .763.

| arm | passes to settle | recognized | order | noise 20 | noise 30 | captors (chunks / lists, most on one) | credit | bar |
|---|---|---|---|---|---|---|---|---|
| `resetfastwm` (reference) | 4 | 205/205 [.982, 1] | 1.000 [.992, 1] | .968 [.951, .980] | .828 [.796, .856] | 0 | 1.000 | MET |
| `resetfastwmpa` printed alpha, A = 1000 | 4 | 38/205 = .185 [.138, .244] | .854 [.820, .882] | .837 [.805, .864] | .763 [.728, .796] | 55 / 161, 10 | .400 | NOT MET |
| `resetwm` alpha 1.0, A = 0 | 38 | 201/205 = .980 [.951, .992] | .998 [.989, 1] | .947 [.926, .962] | .793 [.759, .824] | 1 / 2, 2 | .993 | NOT MET |
| `resetwmpa` printed alpha, A = 0 | 3 | 39/205 = .190 [.142, .249] | .850 [.816, .879] | .835 [.803, .863] | .763 [.728, .796] | 54 / 160, 10 | .395 | NOT MET |
| `resetfastwmrs` random start | 5 | 205/205 [.982, 1] | 1.000 [.992, 1] | .968 [.951, .980] | .828 [.796, .856] | 0 | 1.000 | four bar lines MET; see the keep line below |

All four arms settled by the plateau rule before the cap; none ran to 100 passes. "Captors" is chunks that hold more than one list at readout. "Credit" is the share of learning trials won by the chunk finally assigned to the list.

Bar lines per arm (threshold, value):

| arm | recognized >= .99, Wilson lower >= .95 | order >= .99 | noise 20 >= .942 | noise 30 >= .780 |
|---|---|---|---|---|
| `resetfastwmpa` | .185 fail | .854 fail | .837 fail | .763 fail |
| `resetwm` | .9805 fail (lower .9509 passes) | .998 pass | .947 pass | .793 pass |
| `resetwmpa` | .190 fail | .850 fail | .835 fail | .763 fail |
| `resetfastwmrs` | 1.000, lower .982 pass | 1.000 pass | .968 pass | .828 pass |

## Result, seeds 6 and 7 (`resetfastwmrs` only)

| seed | passes | recognized | order | noise 20 | noise 30 | captors | credit | structured noise 20 / 30 |
|---|---|---|---|---|---|---|---|---|
| 5 | 5 | 205/205 [.982, 1] | 1.000 [.992, 1] | .968 [.951, .980] | .828 [.796, .856] | 0 | 1.000 | .972 / .830 |
| 6 | 5 | 205/205 [.982, 1] | 1.000 [.992, 1] | .972 [.955, .982] | .832 [.800, .859] | 0 | 1.000 | .970 / .817 |
| 7 | 5 | 205/205 [.982, 1] | 1.000 [.992, 1] | .970 [.953, .981] | .823 [.791, .852] | 0 | .999 | .973 / .832 |

End state on all three seeds: 205 of 205 chunks committed, every tagged chunk matches its tag in size and item set, cosine to the tag's crossing template median 1.0000 (min 1.0000), every tagged chunk wins its own list unaided, 0 captors. The reference arm has the same end state. Pass 1 has more resets from the random start than from the calibrated one (878, 947, 940 against 427, 467, 460), pass 2 101, 87, 97, then 0. In every run the WM read named the item set's chunks on every trial (0 trials differ, 0 with a chunk above the selection level before the read).

## The keep line, and why `resetfastwmrs` is reported in two parts

The no-worse-than-start line was declared for the calibrated-start rounds: noise 20 and 30 not below the start's by more than the half-width of the start's Wilson interval. The harness computes it against each arm's own start, so for `resetfastwmrs` the reference is the random start, and it fails on noise 30 on all three seeds:

| seed | random start noise 30 | learned noise 30 | half-width of the start's interval | line |
|---|---|---|---|---|
| 5 | .877 | .828 | .026 | fail |
| 6 | .882 | .832 | .026 | fail |
| 7 | .855 | .823 | .028 | fail |

Noise 20 passes (learned .968, .972, .970 against .912, .927, .900). Against the calibrated start (.763, .748, .765 at noise 30; .835, .862, .867 at noise 20) both lines pass on every seed, as in `../eligibility-wm/`.

The random start's noise-30 value is high because of how the noise score is made, not because the start is good: a noisy presentation counts as correct when its winner is the chunk assigned to that list on the clean presentation (`Kg14CapabilityLearned.score`), and the random start recognizes 5, 7 and 6 of 205 lists and gives them to 36 to 45 distinct chunks (26 to 39 chunks hold several lists, up to 34 on one). A field that sends many lists to a few chunks is stable under noise by construction. I read this as the line having no force for a start that does not recognize; it is an inference from the score definition, and I did not change the line. The harness prints `NOT MET` for these three runs for that reason. The four lines of the bar itself pass on all three seeds.

## Conclusion

(Superseded by the correction at the top: the arm that did nothing had fast commit a thousand times too slow.) Alpha 1.0 is needed. At the printed alpha the arm does nothing, with or without fast commit: recognized 38/205 and 39/205 against the start's 39, 99 distinct winners in both, credit .40, captors 55 and 54 chunks. Learning at the printed rate left the assignment as it was (churn 2 in pass 1 of `resetfastwmpa`, then 0). The trial counts show no progress inside the passes run: resets per pass 452, 435, 435, 435 for `resetfastwmpa` and 456, 454, 454 for `resetwmpa`. With fast commit at the printed alpha the committed chunks have the right item sets (205 of 205) but the weights stop short of the template, cosine median .9949 and min .9729 (1.0000 at alpha 1.0), and only 82 of 205 tagged chunks win their own list unaided (205 with alpha 1.0). Both arms settled by the plateau rule at 3 and 4 passes, which tests the assignment and not the weights. A rate this slow may need many more passes; I did not run more, since the rule settled it and the cap was not hit, and I have no weight trajectory to say whether the weights are still moving. What this round shows is only that 3 to 4 passes at the printed rate do not move the assignment.

Fast commit is not needed for what the pass does, and is needed for the bar as declared and for speed. Without it (`resetwm`) the field reaches 201 of 205 lists, order .998, noise 20 .947, noise 30 .793, all bar lines except the recognized point estimate (.9805 against .99; its lower bound .9509 is above .95), with 1 captor holding 2 lists and 204 of 205 tagged chunks winning their own list. It takes 38 passes to settle against 4, with the assignment still changing at pass 35 (credit rose from .41 in pass 1 to .995 in the last passes). So the identity reset with the WM rule learns the lists without fast commit, slowly, and misses the bar on seed 5 by 4 lists. Not run on seeds 6 and 7, as the declared rule gives them to arms that pass on seed 5.

The calibrated start is not needed. From the old random start U[0, 2 m_j] the arm reaches the same end state as from the calibrated start on all three seeds: 205/205 recognized, order 1.000, noise 20 and 30 within the bar, 0 captors, 5 passes against 4, with more resets in pass 1. This bears out the inference in RDR-099's Scope paragraph that the calibrated start contributes little beyond allocation order once fast commit overwrites a chunk's template in one trial.

Summary of the five departures (as of this run, with the correction of the first row):

| piece | needed | evidence |
|---|---|---|
| alpha 1.0 (1,000 times print) | no (lamina-j3c) | the printed alpha with alpha A held at 1000 meets the bar on seeds 5, 6 and 7 (`../printed-rate/`); with A = 1000 at alpha .001 (alpha A = 1) it stays at the start's score, with fast commit and without |
| fast commit, alpha A = 1000 | for the bar and speed, not for learning | A = 0 at alpha 1.0 reaches .980 recognized in 38 passes, 4 lists short of the bar's point line; with it the bar is met in 4 passes at alpha .001 and at alpha 1.0 |
| calibrated start (eq 8) | no | random start passes the four bar lines on 3 seeds, same end state |
| identity reset (teacher) | not tested here | held fixed in every arm |
| item-set eligibility from WM | not tested here | held fixed in every arm |

## Not shown

Each arm is one run on seed 5, the design seed; `resetwm` and the printed-alpha arms were not repeated on seeds 6 and 7. Alphas between .001 and 1.0 are untested here (the earlier pilot covered .03 to 1.0 on the random start with plain eq 12, not with this rule), as are other fast-commit gains and the printed alpha with many more passes. The printed-alpha failure says what 3 to 4 passes do, not what the printed rate reaches in the limit. The cause of the printed-alpha failure is not diagnosed; the template cosines above are the only evidence. The identity reset and the WM rule are still supervised and engineered, as in the RDR. The keep line's behaviour on a non-recognizing start is read from the score definition, not tested. After the correction at the top: the printed alpha with many more passes is no longer the open question for the bar, because alpha times A held at 1000 meets it in 4 passes; the cause of the printed-alpha failure of this run is the thousandfold slower fast commit, which the cosine to the template (.9949 median, .9729 min) shows as weights short of the template.

## Checks

Existing arms are bit-identical: `resetfastwm` seed 5 rerun on the new harness gives the same assignment, per-chunk, per-list and summary files (`cmp`) as `../eligibility-wm/seed5/`, and the same result text apart from the wall times. The other four old arms take the same code path (alpha argument, calibrated start, its score and label unchanged).

Tests, scratch clone of 94e6cd0 plus the two test files, `lab-remote -c lab-m` (chas): `Kg14Capability*Test` and the match package tests, 92 pass, 0 fail, 0 skipped: Kg14CapabilityLearnedTest 8, Kg14CapabilityCalibratedTest 4 (one new, `ablationArmsPutBackOnePieceEach`, and the arm-name test extended), Kg14CapabilityStatesTest 7, Kg14CapabilityTest 11, FastCommitTest 8, WmEligibilityTest 4, CommitmentTest 9, SearchLearnerTest 3, MatchResetTest 15, IdentityTagsTest 14, ShapeMatchTest 9.

Runs: `run-calibrated.sh abl 1.0 100 1 3 resetfastwmpa,resetwm,resetwmpa,resetfastwmrs 5` (seed 5, the four arms in parallel threads, 276 to 1,038 s each) and `run-calibrated.sh abl67 1.0 100 1 3 resetfastwmrs 6 7`, both under `lab-remote -c lab-m` on chas. No main code changed; the test files touched are `Kg14CapabilityCalibrated.java` and `Kg14CapabilityCalibratedTest.java`.
