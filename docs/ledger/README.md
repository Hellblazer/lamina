# Results ledger

Every result the repository claims, from RDR-092 to RDR-108 and the top-level README, graded by the evidence that
stands behind it. The first grades, of 2026-12-13, come from five read-only passes over the working tree; later rows give their own date. No test or run
was made for this page; counts were recomputed from committed record files where that was possible.

## Grades

| grade | meaning |
| --- | --- |
| A | Seen working: a committed record and an assertion that could fail. A claim of a registered kind (a count, figure match, seeded negative or mechanism over seeded draws) also needs a registration, an approved test and a passed confirmation run by the audit role (RDR-106 item 8). |
| B | Passes its own tests or has numbers on record, and nothing more: fitted in sample, one seed, no assertion, or a test that checks the code against itself. |
| C | Negative, and the cause was found by a control or a trace. |
| D | Negative or explanatory, and the cause was not found. The result is "not yet understood". |
| E | Claim without evidence: no committed record, withdrawn, reversed, or contradicted by the project's own data. |

From 2026-12-21 a negative closes an RDR only when its row has a registration made before the run and a run record whose positive control passed, or when it is recorded as "not yet understood" with a bead (RDR-106, Closing claims amendment). Earlier closes are in the close test's baseline, `docs/rdr/close/known-violations.tsv`. A negative whose control failed is "scorer not validated" and is graded D at most. Negatives over a grid and deterministic negatives register too, without confirmation rounds; they register to close an RDR, not to be graded A. `LedgerTest` fails on a row of kind negative-seeded or negative-grid with an empty `detectable` cell, except rows listed in `detectable-known.tsv`; no row has either kind yet, and the file is empty.

A grade is about evidence. A grade of B does not say the result is wrong.

## Gaps the build refuses

`LedgerTest` fails the default build on two kinds of gap, with no exemptions. A scoreboard line in the top-level
README or in `docs/README.md` may say "Met" only if `claims.tsv` binds it to ledger rows that are all graded A;
a result that passes only on the data it was tuned on is written "In sample". A row graded A names a committed
record in its `evidence` cell and a test that exists in its `test` cell. The gaps found when the ledger was built
were held in an exemption file until 2026-12-19, when the last was closed and the file removed.

`LedgerTest` also fails on a row graded A, B or C whose tracked run record under `confirmations/` says `positive-control: failed`, and on a row of kind negative-seeded or negative-grid with an empty `detectable` cell unless `detectable-known.tsv` records it (that file holds no row today and its ceiling is 0).

To close a gap, either earn the grade or change the word. Earning it means committing the record or the test and
having the result-auditor grade the row; the session that produced the result does not grade it. A grade is never
raised to make a scoreboard line pass.

## Registered results

Since RDR-106, a seeded result that may be graded A is a registered decision. Its registration is a file under
`registrations/` (format in `registrations/TEMPLATE.md`), committed before the runs it rests on and checked by
`RegistrationTest`. Its confirmation is run by the audit role (`audit-role.md`), a session the user starts, on draws
reserved for it and recorded in `vault.tsv`, which `VaultTest` checks; the run records are under `confirmations/`.
`ledger.tsv` carries six columns for this: `kind` (count, figure-match, negative-seeded, mechanism, negative-grid or
deterministic; blank for rows graded before RDR-106), `registration`, `run_record`, `configs_tried`,
`configs_written` and `detectable` (the smallest detectable effect, a figure match's margin, or "not detected" or
"not compared"). `LedgerTest` fails on an A row of a registered kind without its registration and run record.

## What the grades show

The 192 rows in [the ledger](ledger.tsv) comprise 12 A, 94 B, 29 C, 41 D and 16 E.

Six faults recur across the areas.

1. A bar, readout, stimulus or cap was changed after a miss, and the pass was recorded under the new one. Examples:
   RDR-098's spread bar, filling-in's time cap, the C2b stimulus, RDR-093's dt, G4 and FP32 bounds, the LIST PARSE
   Figure 15 readout, RDR-103's recognition measure.
2. A constant was chosen on the data that then scored it. Examples: cARTWORD reading A, the LAMINART core5-cg4
   setting and gain 4, the KG14 gains on seeds 0 to 4, g_X, the signal exponent 8.
3. A negative was recorded without a trace of its cause. Examples: RDR-092's "grain" closure, RDR-097's "not found",
   RDR-103's grid, RDR-100's "no setting of the four gains".
4. A learned result was scored on its training lists with the teacher's tags, and the untrained field already met
   the bar.
5. A cited probe, grid or timing was never committed.
6. No capability, attention or learning verdict runs in CI, and no LAMINART figure comparison does. All are tagged slow and
   excluded. The figure tests of cARTWORD, ARTPHONE and LIST PARSE do run.

## Least trusted, in order

| # | result | grade | why | cheapest check |
| --- | --- | --- | --- | --- |
| 1 | RDR-092 closure: "the circuit adds nothing beyond its learned grain" | E | One synthetic world, oracle tools, Gaps 1, 2, 4, 5 untested, no learned list-chunk circuit coupled to a tool. Experiment 5 contradicts the premise that nothing in the coupling shrinks category boxes. Experiment 7 fails on the strict every-seed bar while one cell favours the gated teacher by .047 on the mean. | Vigilance sweep of the straddle fraction with the prime fixed. |
| 2 | RDR-103 grid: no hand-over from prefix chunk to list chunk in 17 pairs | D | At the grading of 2026-12-13 only two pairs had been traced (`usage-log.tsv`). The readout is 10 units after onset; later readings are in `docs/list-resonance/`: all 17 pairs to 50 units at delays 0, 2 and 8 (`latency2`, at most 2 of 17 transfer at any time) and to 60 units at delay 0 (`suppress1`). The .2 floor was calibrated with gates off. The screen removed every four-item prefix. Spike C on a 1.5-unit clock with KG14 items driven shows 38 of 40 at delay 0. | Trace chunk, gate, X and Y for six pairs to 30 units. |
| 3 | RDR-103 control C0 (loop open) | E | The field receives no input: gain 0, no item drive. Its zeros are structural. | Drive KG14 items in the open arm as spike C does. |
| 4 | RDR-099: "learns a chunk for each list", 205 of 205 on seeds 5 to 7 | B | Recall of teacher-tagged training lists. The untrained field already scores 205 of 205. The eligibility rule was designed with seed 5 in view. Learning is done by an unprinted fast-commit gain of 1e6. | Held-out lists, or eligibility without the teacher. |
| 5 | LAMINART C2b pass on stimulus c2b4 (30 against 60 degrees) | B | The same contrast read t = -4.2 on c2b3 and t = +3.8 on c2b4. Stimulus, readout, element length, drive and stop rule changed together. One seed. | Re-read c2b3 with the fixed footprint readout; c2b4 on four more seeds. |
| 6 | LAMINART C3 "attention enhances" still listed as met | E | The record itself says the margin measures a latch. | A bar that needs a graded response across strength. |
| 7 | RDR-097 "not found" and the row-split misses | D | The split is seeded by rounding at about 1e-11 on an unstable symmetric state, and the convergence rule can stop on a saddle. From-rest runs only. | Stability check on every setting from the probe starts. |
| 8 | RDR-098 spread closure | E | The bar moved after RDR-097's result, and the line it closes is flat under threshold. | Score against a line-presence measure. |
| 9 | LIST PARSE: "the printed model recalls every list under print timing" | E | The committed aftercue records are for the working and learned variants. No printed-model record exists. | Run the printed study under the aftercue noise reading. |
| 10 | cARTWORD: "no resonant transfer in 36 conditions" | E | The probe is not in the repository. | Commit the probe and its output. |
| 11 | Filling-in default path: 24 of 24, and "matches the lightness model" 121 of 138 | B | Hand-run harness with no test, run before the 2026-12-12 solver fixes. The time cap was raised from 2,500 to 10,000 after a miss. | Rerun at HEAD at both caps. |
| 12 | RDR-100: "no setting of the four gains gives both" | D | A 1,276-point grid, selection tested on 231 points, the continuous stage not run. | Run stages B2 and C. |
| 13 | cARTWORD reading A: 163 quantities pass | B | Reading A is the one of 72 candidates selected because it passes them. | Fit on Figs 3 and 5, score 6 and 7 blind. |
| 14 | g_X = .021125 | B | Maximum of ten counts on a non-monotone curve. The measure was switched from first crossing to settled before the sweep, and the RDR misattributes it to RDR-102. | Bootstrap the argmax; report both readings. |
| 15 | README: "about 20 ms for a 600 ms simulation", "290x", "CI runs the figure tests" | E; the CI sentence B since 2026-12-26 | The logs imply 41 ms or 10 ms. No committed timing for 290x. CI runs some figure tests and not others (row readme-04). | Time the loop; commit the JMH run; name the figure tests CI runs. |

## RDR-092: circuit and tool (closed as negative)

Records are in the ART repository under `docs/rdr-092/`.

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| Exp 1: the tool prime works only at vigilance .75 | D | Purity noise floor not measured; two bars sit inside seed spread | The random-override null the record asks for |
| Exp 2: no vigilance gives both engagement and calibration; a readout property | D | The readout explanation was not tested; one arm exempted after the signal runs | Purity-weighted readout |
| Exp 3: the prime herds by category size | C | One world | none |
| Exp 4: the likelihood prime turns a perfect tool from harmful to helpful | B | Five seeds; carried by the perfect tool | none |
| Exp 4 probe: the limit is grain | D | Inferred by ruling out one alternative; no vigilance sweep at fixed coupling | Vigilance sweep |
| Exp 5: a teacher right 80% of the time grows 100 to 260 categories and loses to a uniform grain | C | Cause isolated by manipulation | Reliability-weighted vigilance arm |
| Exp 5: a perfect teacher's placed grain beats a uniform grain on every seed | B | Contradicts the synthesis | none |
| Exp 6: the judge cannot separate pair partners | B | Leans on the exp 4 probe | none |
| Exp 7: the judged teacher does not beat the baseline | B | Fails the strict every-seed bar; one cell is higher on the mean | none |
| Exp 7: the gate passes 25 to 35 of 48 partner errors | C | Traced by counts | none |
| Synthesis: nothing in the coupling shrinks boxes | E | Contradicted by exp 5 | none |
| Store stage A: primacy break at 15 items | B | One seed | Seeds 32 to 34 |
| Store stage A cause: gradient compression | D | Read after the run | none |
| Store: write-when-idle is optimal, write control trivial | B | The model has no per-write cost | Add a write cost |
| Store stage B: the kill bar fires | D | Argument only, no run | Harness run |
| Closure | E | See the list above | A real tool on exp 7's world |

Criteria changed after data: exp 2 (one arm exempted; a 1e-6 tolerance added to the scorer), exp 3 (training
doubled after a no-go signal, which the spec allowed).

## RDR-093: cARTWORD

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| Print reproduces 34 of 60 figure rows; three readings account for the misses | C | Readings chosen by fit to the same quantities | Fit on Figs 3, 5; score 6, 7 |
| Reading A passes 60 rows, 163 quantities | B | Selected on the same data | As above |
| Held-out noise items tracked within .0115 | B | Rival readings pass 18 of 18 too | Report rival counts |
| Random per-step noise fails restoration (31 of 50; 0 of 25) | C | The per-step noise reading is this build's | Continuous-noise alternative |
| Deterministic noise restores the word, 150 of 150 | B | A relative bias of 1e-6 gives 43 of 50, 1e-4 gives 2 of 50 | Bias 1e-6 at the default |
| Word chunk wins under silence to 124 ms | B | 2 ms margin at reading A | Item 1 at 45 and 55 ms |
| Word chunking 150 of 150 | B | Readout changed after first scoring | Fresh stream |
| Bounded, 149 of 150 | B | One trial out of bound still counted as pass | State the violation |
| Thresholded item signal meets the random-noise bar | B | Engineered term; margin .522 against .5 | Fresh stream, settings frozen |
| No resonant transfer in 36 conditions | E | Probe not committed | Commit and rerun |
| Role kernel 4.0x the hand-fused step | B | Shared host; the 1.2x bar was replaced | Unshared grant |
| Factored masking 288x at 3,609 chunks, 15.6x at 205 | B | Cost only; the 20x target missed | none |
| Eq 17 self term reads f2(C Z) on p. 454 | D | One reader's page check | Publish the page crops |
| 10 ms per time unit | B | Fitted on the Fig 3 events the gates reuse | Fit Fig 3, test Fig 5 |
| dt/2 bar 1 ms; G opens before 50 ms; FP32 bound 1e-4 | B | All three changed after the measurement | Keep the first bars |
| Kit changes cost 3.6 to 7.4% | E | T2 only | Commit the JMH output |
| Steady states equal the printed closed forms (1e-6) | B | Unit level | none |
| Step allocates 0 bytes | B | Counter in place of a profiler | none |

## RDR-094: LIST PARSE, KG14 selectivity, CG87

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| LIST PARSE eqs 2, 3, 5 on the kit | B | Compared with the project's own legacy classes | Assert against printed values |
| Fig 13: order and transfer times match, magnitudes do not | D | Ten disabled cases; only b = .7 against .2 tried; ratio bar weakened | Sweep b and scale |
| LIST PARSE field picks the right set only for N >= n-1 | D | Headline set by an FP32 tie on enumeration order | Fixed tie rule, rerun |
| Working variant: exact order to length 4, Fig 15 within .5 | B | Departures and pace fitted to Fig 15 | Refit on one seed, check another |
| Printed circuit perseverates 300 of 300 | C | Departures chosen from exploratory runs | Printed model under aftercue |
| Printed model recalls all lists under print timing | E | No committed record | Run it |
| Repeated item through the rank front end | B | Engineered input stage | No-rank control |
| Fig 15 within .5 under the changed readout | B | Readout changed after the held-out run | Score both readouts |
| Floor .4 and lambda 1 reproduce Fig 15; trace gain 20 "not a fit" | B | Fit, and the "not a fit" wording is contradicted | Fix knobs first; drop the wording |
| KG14: 1,025 of 1,025 exact at 205 chunks | B | Gains fitted on the same size and seeds; 20 distinct outcomes | Seeds 10 to 14 |
| KG14 hold-out: 71 of 80; 9 superset steals | B | Pins the miss set | none |
| Fixed gains do not carry past 205 chunks | D | Mechanism untraced; counterfactual scored on the diagnosing seeds; dilution check 0 of 9 | Counterfactual on seeds 5 to 9 |
| Size-normalized pool exact at 3,609 | B | Two draws; bar relaxed | Seeds 7 to 9, full bar |
| Chosen gains fail at 3,609, length 3 | D | One draw | Two more draws |
| No gain set meets Fig 6A with selection | D | Finite grid | Refine near passers |
| Printed equations cannot reproduce Fig 6A ratios | D | The 12,288-point grid is not committed | Commit it |
| CG87 field: 3-item 1,200 of 1,200, others low | C | Two causes isolated; gradient choices are this build's | Sweep the 4-item gradient |
| CG87 printed constants are misprints | B | Fit on Fig 3 only | Per-seed residuals |

README wording: "picks the chunk for a list among thousands" is wider than the 1,099 bound the scoreboard gives.

## RDR-095 to 098 and RDR-101: LAMINART

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| Kit expresses the two-area equations; FP32 within 2.4e-5 of the FP64 copy | B | Copy and kit share the kernel assembly | Independent kernel build |
| Flankers raise the centre cells (+.076, +.124) | B | Readout is mirror-asymmetric by as much as the margin; no assertion | Score on mirror-averaged cells |
| Amounts miss by .03 to .10; 93 held-out samples miss | D | Multistable model, only from-rest runs scored | Score the non-rest end states |
| V2 runaway lifts V1 background through the feedback path | B | From rest only; convergence rule can stop on a saddle | Repeat from probe starts |
| Layer 6 to 4 drive is the Fig 1 floor mechanism | D | Not varied alone | Vary it with V2 off |
| RDR-096 step 0: null, positive and power controls | B | Power draws dominated by which stable state the start reaches | Recompute from records |
| Printed model is multistable (36 of 41 probe starts leave the rest state) | B | No assertion | Count all 11 stimuli |
| V2 runaway transition between T+ .7 and .8 | E | Retracted by the correction note of 2026-12-24 in RDR-095, where the sentence still stands; RDR-096's erratum withdraws mechanism statements from single from-rest runs in general, and its post-mortem names this one | none |
| Two levers "still runaway" | D | Not recorded whether each ran alone | Run each alone |
| W kernels are not mirror-symmetric, by one grey level | A | Digitisation and paper cannot be told apart | none |
| Fig 4 row split is a property of the printed circuit | C | Rounding-seeded instability; size depends on run length | Perturb at 0, 1e-6, 1e-3 |
| V2 settings stop the runaway | D | True only from rest | Probe starts for each |
| Fig 4's V1 spread is V1's own subthreshold tail | C | Static lever estimates were wrong | none |
| On the Fig 4 and Fig 5 lines at the printed parameters with V2, from rest, attention (peak .02 against 0) lowers the mean layer 2/3 readout by .004 and .003; V1 alone gives +.001 on the mean and a local rise of up to .026 near the attended end | D | The model has several end states per stimulus, and their spread is larger than these means, so on against off may be a change of end state; the test asserts convergence only and is tagged slow; blank-field runs exist at .02 and .05, none at peak 0 | Start attention on from the saved attention-off end state, and the reverse, on both figures |
| RDR-097 outcome: not found | D | See the list above | Stability check |
| W kernels cause the row asymmetry | E | Retracted | none |
| W- x0.2 closes the spread | E | Bar changed after data | Line-presence measure |
| From rest, W- x0.2 breaks flanker facilitation (G1 -.032 against the printed model's +.076); from probe start 1 it does not (+.158) | A | none | none |
| No setting meets the attention criteria | D | Attention never isolated at the printed peak | As above |
| Every setting holds a stable spread state from probe starts | B | Three starts per stimulus | More starts |
| C1 stable rest and C2a completion at core5-cg4, 12 of 12 | B | The search that chose the setting scored these | Fresh seeds, new start family |
| C3 attention enhancement | E | Withdrawn in the record, still listed as met | Graded bar |
| C4 flanker facilitation and Fig 3e order | B | Gain chosen on this figure; margin .0005 | Fresh Fig 1b variant |
| C2b on c2b3: 60 gains more than 30 | D | Stimulus confound and the readout defect | Re-read with the fixed readout |
| C2b on c2b4: met | B | See the list above | Seeds 2002 to 2005 |
| Six orientation planes lose everything | E | Withdrawn for three code defects; rerun queued; RDR-101 still cites it | Rerun on the fixed build |
| C2b reversal explained by lattice and footprint | D | Argument from pixel counts on the defective readout | Rerun on the fixed readout |
| Under alpha spending, 15 recorded MET blocks rescore as UNDECIDED and 4 stay MET (14 distinct runs: g11n125's C2a is recorded twice) | A | The older rules' over-spent rates (.036 and .042 against .025) are asserted by LaminartSequentialRulesTest and are not on record | Collect samples |
| K=2 stability eigenvalue "decided" | E | Reversed: read below FP32 resolution | none |
| Prime alone stays below threshold | B | No assertion; at the latched gain | Gains 2 and 8 |
| Unmatched bar's layer 4 falls 2.1% | B | No assertion; at the latched gain | As above, asserted |
| V2 feedback carries about 43% of that fall | C | Residual not attributed | Control at gain 2 |
| Direct attention does not carry the residual | C | Same | Same |
| Matched bar's layer 4 falls because the off-surround grows as fast | D | Algebra on bar means | Log the inhibitory input per pixel |
| Near nonmatch shows no drop | D | Measured at 6.5 and 8.5 px; the task asks 3 to 6 | Run 3 to 6 px |
| No transcription defect in copy or kit | B | Paper check is by reading | Independent kernel build |
| Printed W- colour bar reads 0 to 4 | D | Page images not committed | Commit the crops |
| No readout brings the deviation down by .05 | D | Rests on two digitised points the page does not show | Re-digitise |
| Eqs 20, 21 cannot cancel one-sided horizontal input | D | Arithmetic, not run | Run it |
| Fig 1c suppression ten times the paper's | D | Paper value is a digitisation | Re-digitise |
| Step cost .86 ms and 2.68 ms | B | One host | Repeat |
| Before b613446 the contour readouts took a luminance-weighted mean over an element's own pixels; a 4 x 2 bar's aligned-plane boundary response lies on the rows beside it (production lattice: 91% in the footprint, 5% on the pixels), so the own-pixel mean reads 0.0098 against the footprint's 0.0598 (continuum 0.0326 against 0.0675) | A | The old readout is removed code and no test runs it; the record's pixel mean equals it only for a uniform aligned bar | none |

The readout defect undermines every C2b number taken before commit b613446, and nothing checks whether the matching
probes are affected. README wording: "Met" sits beside two unreproduced figures and a stimulus redesigned after a
miss.

## RDR-099 and RDR-100: list-chunk learning and the printed spec

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| Instar law implements KG14 eq 12 and G08 eq 6 | B | Tests check the code against its own formula | none |
| Plain FP32 moves no tap at the printed rate and step | A | Says nothing about the papers' own scale | none |
| Compensated pair holds the increments | A | Depends on no reassociation | none |
| Learning rate matches its closed form to .03% | A | One seed | Seed 6 |
| No chunk reaches the distance bar; 2-item chunks slowest | C | none | none |
| Untrained field already recognizes 205 of 205 | C | Bar lines sit inside sampling error | none |
| Random start leaves dead chunks, so the start was changed | D | The RDR's own ablation passes the random start | Read the dead-chunk table |
| Calibrated start: 48, 120, 114 of 205 | C | Cause shown by a diagnostic, not a control | none |
| Eight captor chunks hold 83 lists | C | The control is the supervised rule itself | Size-only eligibility |
| Eligibility rule: 205 of 205 on seeds 5 to 7 | B | See the list above | Held-out lists |
| Printed alpha meets the bar in 4 passes | B | The learner is the unprinted fast-commit gain | alpha*A at 100 and 300 |
| Fast commit is needed (201 of 205 without) | D | Earlier code, confounded arm | Rerun on current code |
| Alpha 1.0 is needed | E | Withdrawn: confounded arm | none |
| Supervised reset does what the print describes | D | The same record says the counts differ in shape | none |
| Signal exponent 8 is the smallest on the plateau | D | Chosen on the scored field; counts predate a fix | Re-sweep |
| Commitment fix: 1,062 to 1,099 of 1,099 | C | Diagnosed on the field it is scored on | Fresh draw |
| Scale-learned: 2,580 of 2,580 and 3,795 of 3,795 | B | Test set is the training set; fix chosen on the same draws | Held-out lists at n = 6 |
| Order confusion comes from the commit rate | C | One sub-observation unexplained | Tag-time trace |
| G08 gate peaks at 9.6e-7 | B | Analytic | none |
| G08 learning too slow to show | D | No run | Run the deferred phase |
| G08 Fig 13 order with frozen weights | B | Not learned | none |
| A non-winner's gate integral is at most 7.75e-4 of the winner's on seed 5 (90,200 trials at the printed rate), and at most 1.206e-3 on seeds 6 to 9 (one trial per list from the initial weights, learning off, in the Python probe) | B | The 1% bound was set with the value in view and no test holds these maxima; the seed 5 pass files were not kept | Assert the per-trial ratio at or below 1.3e-3 over one full pass on seeds 5 to 9 |
| Trial-end margin "better": 7.069001 to 7.069806 | D | A fifth-digit change decides a bar line | none |
| Teacher-forced fixed point separates all 205 orders | B | Adds nothing to a bar the untrained field meets | none |
| Chosen gains put some chunks 13,600 times deeper than Fig 6A | B | Fig 6A value read by eye | Rings-only re-measure |
| 231 of 1,276 gain points match Fig 6A, none with selection | B | Selection tested on the 231 only | Stages B2, C |
| No setting of the four gains gives both | D | See the list above | Stages B2, C |
| G08's print contradicts itself; LAMINART code matches every printed equation | E | Cited to T2 only | Commit the ledgers |

Reporting defect: the column "trials won by their own chunk" in the learned-arm records counts by list index and
means nothing after learning.

## RDR-102: list store and recall

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| 300 of 300 lists replay exactly, four runs | B | Rows are the time mean, not the printed endpoint; run 4 has 221 distinct lists; gate is slow-tagged | One draw with endpoint rows |
| FP32 run equals the earlier run in every cell | B | Checks the float move only | none |
| Runs 1 to 3 hold 76 distinct lists; run 4 holds 221 | B | Counting | none |
| Zero cue and unlearned chunk perform nothing | B | Cannot fail at this row size | Unlearned row at mean size |
| The stored row is the time mean of Y, not eq 8's periodic endpoint at the printed a2 = 1: for lists of 2 to 5 items it equals the mean within 1e-6 and lies 0.083 to 0.183 below the endpoint; first-to-last ratio 10.2 against 2.0 at five items | A | The printed a2 = 1 was not re-verified by the reader | Read appendix A.5 |
| Row does not depend on a2 | E | Withdrawn by the erratum | none |
| Read-back at full strength during store destroys replay (0 of 80) | C | Print gate strength not run | Store at f1 near 1e-3 |
| Cue input form does not change replay | B | Spike script | none |
| Splitting and in-step addition agree to 3.2e-5 | B | Method check | none |
| Rest between presentations is needed (8 of 80 without) | C | none | Trace one list |
| n = 7: replay 80 of 80; 3 of 8 draws unsettled | B | Why unsettled is unexamined | Commits per pass |
| Frozen field recognizes 269 of 300 | B | "Sibling wins" inferred | Trace a missed list |
| 2.17 committed chunks per list | B | Reason inferred | Read the tags |

## RDR-103: laminar resonance

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| Gated cue read-back gives 0 of 80 | C | Depends on cue length | Cue held 5 units |
| Gate closes at 2.2 to 2.5 units | C | Cut times chosen per arm | Cuts at 3 and 7 |
| Modulatory form replays 80 of 80; drive form 0 of 80 | C | Off-list bound cannot fail | Closed-loop row learned with H |
| No prefix chunk above .2 is displaced (0 of 560) | B | 1.5-unit clock; mechanism untraced | 5-unit clock with items driven |
| X is about 10 times x; amplitude rule fails | B | Falsifier read on first crossing, then the measure changed | none |
| Feedforward off-surround raises recognition 17 to 56 | C | One of two admitted readings; the other never run | W-weighted off-surround |
| g_X recognizes 56 of 80, held-out 19 of 30 | B | See the list above | Bootstrap |
| Settled reading is RDR-102's measure | D | False as written | Correct the RDR |
| Criterion (b): 80 of 80 replay with the H form | B | Off-list bound structural | none |
| Grid under gates: none of the 17 scored calibration pairs hands over from the prefix's chunk to the longer list's at any of the 8 delays, read 10 units after the final item's onset | D | The readout falls where almost nothing is above threshold: at delay 0, in the 8 pairs where the prefix's chunk led at onset, the longer list's chunk first leads 44 to 48 units after it; no control or trace isolates the cause | Rerun the gated arm at delay 32 on the 17 pairs, read out to 60 units |
| Gates held at 1: prefix chunk holds at .91 | C | Not a transfer result | none |
| Self-term gate alone reproduces the collapse | C | none | none |
| C0 control | E | See the list above | Drive the items |
| Read-back off: list chunk leads in 35 of 136 rows | D | Unexplained | Trace read-back current |
| Screen passes 17 of 40; no four-item prefix | B | Four-item prefixes never scored | Lower the screen |
| Gate step cost 12 to 17% | B | JMH error bars only | none |
| Criterion (a), arm a1: with the loop closed and the gates on (the read-back ungated during the 15-unit cue) and RDR-102's default rows, 300 of 300 lists (76 distinct) replay exactly on seeds 100 to 129; none of 650 M = 0 cues and none of 30 unlearned-chunk cues performs | B | The bar was already full with the loop open, and every shared column equals that run, so it shows nothing gained from the loop or the gates | A registered run on fresh seeds with held-noise replay declared beside exact replay |
| Criterion (a), arm a2: as arm a1 with rows learned under b1 (loop closed, modulatory form), 300 of 300 lists (76 distinct) replay exactly; neither control performs; held-noise replay, reported only, is 269 of 300 against a1's 300 | B | Exact replay is at ceiling and the one reading with room to move got worse, unexamined | List the 31 held-noise misses by length and tap size |
| Criterion (b) on b1: none of 650 rows learned with the loop closed has an off-list tap over 1e-2 of its largest tap, and the on-list taps keep the default row's order in 300 of 300 lists (76 distinct) | B | The off-list half holds by construction of the H form; the order half has no recorded margin | Record the smallest gap between adjacent on-list taps per list |
| Gap 1 check, calibration seeds 11 and 12: another cued chunk's row in layer 6 changes the cued chunk in 35 of 35 cues with the loop closed (by at most .035 without the gates, 2.40 with them) and 0 of 35 with it open; its own row gives no lift without the gates and .003 with them (seed 11 only) | B | Changed means any bitwise difference, and without the gates some changes are near 0; a diagnostic made after the runs | Print the largest change per cue, and closed minus open for the own row, on both seeds |

One pair's readout winner is a third chunk at .206, above the floor; the grid did not count it. The four rows for
criterion (a), criterion (b) on b1 and the Gap 1 check were added on 2026-12-26.

## RDR-104 to RDR-108

Rows added on 2026-12-26.

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| With Hill exponent n = 0 the instar and outstar laws gate learning by the thresholded activity itself: at gates of .25 and .5 they match their explicit Euler closed forms to n float epsilons, and one step at a gate of 1.5 is exact | B | Gates above 1 are tested at one value for one step; no circuit uses the linear gate; no output is committed | Commit the weights against the closed form, with a run of many steps above 1 |
| Admitting n = 0 (K61) leaves the pinned cARTWORD, KG14 and LIST PARSE digests unchanged, with and without learning laws; the other circuits have no trajectory digest and construct no learning law | B | Compared with the project's own earlier code; the digest with both laws was added in the same commit | Run ListParseLearningBitIdentityTest on fa78627 and commit the output |
| The KG14 step with eq 12 attached measured 14,681 ns/op before K61 and 14,731 after (+0.34%, means of two runs a side), within run-to-run variation | D | The arm without a law, which never runs the changed code, moved -0.44% | 20 or more alternating forks a side on one host (lamina-ofy) |
| With no kit change, additive inhibition that does not read the cell's own value and a second inhibitory floor run in a Layer23 or EquilibriumLayer population with e = 1 and B + C > 0 by rules F1 and F2, and an inhibitory x coefficient above 0 by F3; eqs A16 and A10 and one d = 2 cell match their equilibria | B | Two printed laws and two made-up cells at one parameter set each; no time course, and A17 and A21 are not built | Folded against printed form over time with an input that changes sign |
| The Minimum Viable Validation ran once: one claim of a registered kind went through registration, test approval, a scorer pin, reserved draws and a confirmation run recorded under the audit role's session | A | Role separation rests on declared session names, and the 400 exploration rows name no session | scripts/audit-archive check on that session |
| STORE 1 is built from existing kit parts with no kernel, term or layer changed | B | No run output is committed, and that nothing changed rests on the diff | Commit the test summary of the three store classes |
| At B = 0 STORE's total activity over inputs 20 to 30 is within 2 percent of the eq 6 asymptote at A = 1.1, .3, .09 and .01 (worst miss 8.7e-6), and at A = 1.1 the ratios of earlier items change by less than 1 percent as later items arrive (worst 3.2e-6, eq 11) | B | A circuit whose second layer does nothing also passes, as RDR-107 says | Commit the totals and ratios beside an arm with the second layer off |
| The bow sits at the position Fig 4 marks on the 11 scored panels; on the twelfth (A = .3, B = .7) Fig 4 marks 2 and the simulation has items 1 and 2 equal to 3.9e-6 with its bow at 1, a panel declared a tie and not scored | B | The input duration of 50 is this project's reading, and six of the eleven panels have no interior bow | Repeat at one other duration that passes the relaxation test |
| The item and chunk loop matches ARTPHONE's Fig 10 landmarks and Fig 13 peaks within .008 and 5 ms and gives Fig 12's two responses with a gap below threshold; the response comes earlier as the gain rises from 1.05 to 1.2 and is absent at 1.0 | B | The time unit was chosen to match Fig 10, and the printed Fig 15 curves run 20 to 30 ms earlier, unexplained | Commit the traces and score Fig 15's onset and offset |
| The rate estimate is within 15 percent of eq 11 on all six silence distributions, 7.4 to 7.7 percent under in every one | B | A one-sided offset with no cause found, under a wide bar; the amplitude was read off the figures; the test is tagged slow | Check the estimate against the closed-form mean input |
| On the scored seeds the no-anchor cluster boundary is 65.0 ms, inside the declared 30 to 80 ms, and each of the six curves is higher at its longest silence than at its shortest | B | One seed set, a wide band and an easy direction test; the curves' levels fall short of the paper's | Commit the output per silence for several disjoint seed sets |
| The declared order of the cluster boundaries, low, no, high anchor, is missed on the scored seeds: 50.5, 65.0 and 65.0 ms; it holds in three later, overlapping seed and trial conditions | D | The design cannot resolve the expected gap, so neither the tie nor the later order decides; the later curves are not committed | Compute each boundary without sampling, from the peaks, troughs and normal probabilities (lamina-k52) |

## Lightness and filling-in

| claim | grade | weakest point | cheapest check |
| --- | --- | --- | --- |
| Illumination invariance (.0061 against .05) | A | Follows from the printed gain-control form | none |
| Gradient discounting on the contrast channels | A | Pooled signal and lightness are not discounted | none |
| Fig 7 patch ratio .895 against .94 | B | Background rise .495 against .70 printed, unscored | Score the rise |
| Lightest patch .854 of white | B | Not white; the band accepts .8 | Report against 1.0 |
| Articulation rise | B | Sign only; holds without anchoring | none |
| Top patch .781 against .8 | C | Four seeds | Blur sweep on 12 seeds |
| White frame darkens the black patch | B | Sign only | none |
| The declared test, that a black frame changes the black patch by less than 10 percent on the upper bound of a 95% interval over 12 displays, is missed: .0960 [.0912, .1007] | D | The miss is .0007 on a bound the project chose, and the grid's effect is unmeasured (the finer grid was stopped); 48 displays give .0962 [.0936, .0988], post hoc, with 9 at .1 or more | The 12 declared seeds at twice the grid |
| Configuration effect .003 | D | No committed control | Commit the fixed-width probe |
| Lower field rises with area | B | Point means, no interval | Add intervals |
| Lower field .796 at f = .9 against .9 | C | Rests on a reading of a garbled table | Blur above 100 |
| Simultaneous contrast .458 | B | Direction only | none |
| Filling-in default: 24 of 24 | B | See the list above | Rerun at HEAD |
| Filling-in interim boundary: 21 of 24 | C | Probe output not committed | Commit it |
| Gap of three links leaks | B | Bar is a 10% loss | none |
| 127 of 138 within .10 (interim), 121 of 138 (default, cap 10,000) | B | See the list above | Both caps |
| 105 of 138 at the declared cap | C | Wall open at t = 2,500 on one display | none |
| Order kept 17 of 17 | B | Pairs over .05 apart only | none |
| With the lightness-contrast boundary, removing the gate (nu = 0) drops F1 from 21 of 24 to 0 of 24 (contrast kept at g = 0 from 0.981 to 0.104) | A | The test asserts only that the ungated count is below the gated one; the LAMINART boundary's 24 of 24 predates the solver corrections of 162c254 and has no assertion | none |

## README and scoreboard claims

| claim | grade | weakest point |
| --- | --- | --- |
| Role-kernel step 4.0x and 3.8x the fused step | B | One host; no assertion |
| About 20 ms for a 600 ms simulation | E | Logs imply 41 ms or 10 ms |
| About 290x faster than the dense sum | E | No committed timing found |
| CI runs the figure tests | B | The figure tests of cARTWORD, ARTPHONE and LIST PARSE carry no slow tag and are in the CI run; 10 of the 28 Fig 13 tests are disabled, and the LAMINART figure comparisons and lightness Fig 7 are tagged slow and do not run |
| A batch of three matches three single runs exactly | B | One circuit |
| Every number in the code cites its source | B | The test checks that a tag is present |

None of the six SVG figures has a generator script.

## Second readings

Independent readings of the grades above. The tables keep the first grade; a disagreement is listed here.

A stop rule of the form |dx/dt| < eps halts near any equilibrium, saddles included. The cheap test of an end state
is to perturb it (1e-4 noise, fixed seed) and integrate a few more time constants: a stable state returns, a saddle
leaves. Several rows below need that test.

| row | first grade | second reading | run that settles it |
| --- | --- | --- | --- |
| LAMINART: printed model is multistable (36 of 41 starts leave rest) | B | Too generous. Leaving rest shows only that rest does not attract every start; multistability needs two end states that each survive perturbation. The same gap is under "every setting holds a stable spread state". | Perturb and continue on the 36 non-rest end states; count distinct survivors. |
| LAMINART: Fig 4 row split is a rounding-seeded instability | C | C holds only if the side of the split follows the sign of the seed. If it does not, the seed is a deterministic asymmetry (the one-grey-level W asymmetry is the candidate) and the row is D. | From the symmetric state with symmetrised W in FP64, kick +1e-9 and -1e-9; compare side and growth slope. |
| cARTWORD: deterministic noise restores the word, 150 of 150 | B | Overstated. A pass that a relative bias of 1e-6 removes depends on a near-tie between rival chunks; as "restores the word" it is E. | Paired bias +1e-7 and -1e-7 at the default; different winners mean a tie broken by rounding. |
| RDR-103 grid | D | Agreed. The gate closes at 2.2 to 2.5 units, so the outcome at 10 units turns on the sign of the list chunk's net input, which was not read. | The six-pair trace to 30 units, logging each list chunk's dC/dt at 10 units. |
| RDR-097 "not found"; RDR-098 spread closure | D; E | Agreed. | Perturb and continue on each end state; line-presence bar declared before scoring. |

A reading against the published theory, on four of the negatives:

| row | reading | consequence |
| --- | --- | --- |
| RDR-103 grid: no hand-over | The theory predicts the hand-over. KG14 prints its habituative gates on the bottom-up pathways from working memory, to weaken old signals and let list chunks reset. The build gates each chunk's self-excitation instead (`Kg14Gates`, recorded as departure 1, taken from Grossberg and Myers 2000 eq A2 and cARTWORD eq 17), and the grid's own row "the self-term gate alone reproduces the collapse" says that gate is what removes the prefix chunk. The miss is the build's departure until shown otherwise. | Trace with the chunk gate off and KG14's printed item gates only, beside the gated run. |
| RDR-092 closure | Wrong in kind. Match tracking is how a teacher signal changes grain in ARTMAP, and experiment 5 shows it. The data support a narrower negative: in one synthetic world with oracle tools, a noisy teacher's grain loses to a uniform grain. | Restate the closure at that scope. |
| RDR-097 row split | Undecided. Symmetry breaking is legitimate in a recurrent shunting loop with a steep signal, but layer 2/3 is built to be analog and the published figures are symmetric. | Leading eigenvalue at the symmetric state; compare the growth time from 1e-11 with the paper's run length. Longer means a run-length artifact in the print too; shorter means the build's loop gain is too high. |
| RDR-094: fixed gains fail past 205 chunks | Predicted by the print. The printed inhibition is a weighted mean whose denominator grows with the field, so the off-surround thins. The superset steals are not explained by this and stay D. | Trace one steal. |

A reading of the measures behind the least-trusted rows. Eleven of the fifteen grades were accepted; these differ.

| row | first grade | second reading |
| --- | --- | --- |
| RDR-103 grid | D | E until the grid record is committed: the 17-pair counts are in no committed file (they were committed on 2026-12-19, c0ca8b7, and the row was regraded D on 2026-12-26). Two snapshots cannot tell a late hand-over from none; a choice in ART is a resonance that persists, so the readout needs the time course. |
| RDR-099 "learns a chunk for each list" | B | E for "learns": the measure cannot detect learning when the untrained field scores 205 of 205. The measures of record are accuracy on held-out lists with the teacher absent, and the number of categories committed. "205 of 205 recall on training lists" is B. Fast commit is published ART practice and is not a fault. |
| LAMINART C2b on c2b4 | B | E as a criterion result, B as "c2b4 gives 60 above 30 on one seed". |
| Filling-in 121 of 138 | B | The declared-cap number, 105 of 138, is the result; 121 is a reading made after the miss. |
| g_X | B | Stays B, for different reasons: the peak leads its neighbours by 20 and 33 lists, so a bootstrap would keep it. The factor-2 grid places the optimum only within [1/8, 1/2], the rise at gain 8 is unexplained, and the 80 lists are 38 item sets. |
| RDR-103 "settled reading is RDR-102's measure" | D | E, or drop the row once the RDR text is corrected. |
| RDR-102 zero-cue and unlearned-chunk controls | B | Cannot fail at this row size: E as evidence. |
| Scale-learned 2,580 of 2,580 | B | Test set is the training set; belongs on the least-trusted list beside RDR-099. |
| KG14 1,025 of 1,025 | B | 20 distinct outcomes; the count overstates the evidence about fifty times. |
| W kernels not mirror-symmetric | A | One grey level is the digitisation step: B at most. |
| cARTWORD "no transfer in 36 conditions" | E | D if the capability README holds the output table without the code; the ledger does not say which. |

## Not reached

The readers ran nothing. They did not read the T2 or T3 records, the paper texts, most `out/` record files, the
specs of RDR-092 experiments 1 to 6, or the kernel, pathway and layer tests one by one. A row whose evidence was a
README sentence is graded on that sentence.
