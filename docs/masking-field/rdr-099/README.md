# RDR-099 Phase 0 records

Records for RDR-099 (list-chunk learning from naive weights on the kit). Design of record:
`docs/rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md`.

## Verdict

RDR-099 closed on 2026-12-10 (b99fd8e): list-chunk learning meets the capability bar on seeds 5, 6 and 7 (205 of 205 lists, order 1.000, noise level with the structured field),
supervised, with engineered departures recorded in the RDR. The learner starts from KG14's printed calibrated start (eq 8) and uses the printed identity reset driven by a teacher, fast commit and an item-set
eligibility rule read from working memory (f141f78). The ablation (e7a2b8b) showed that the start does not matter once the eligibility rule is in, and that fast commit is needed. It also reported that alpha 1.0 is needed; that was a confound (the arm held A while alpha fell, so fast commit's rate alpha A fell a thousandfold), and with alpha A held the printed alpha meets the bar on seeds 5, 6 and 7 (lamina-j3c, `capability/calibrated-start/printed-rate/`).
The scored span runs and scorer the RDR first planned (U0 to U4, GL0 to GL3) were not run.

This directory holds the Phase 0 and Step 1 to 5 records that came before the capability work: the G08 gate, the eq 12 probe, the learning runners and their record format, controls (b), (c), (d) and (f)
(all hold on seed 5), and the span cost. The capability work and its rounds are in `capability/README.md`; the account is in the RDR's outcome section and `docs/rdr/post-mortem/099-list-chunk-learning-from-naive-weights-on-the-kit.md`.

## Step 2 (lamina-fs7.2): G08's eq 6 gate on its own start

Test: `src/test/java/com/hellblazer/lamina/cortical/listparse/ListParseG08GateTest.java`. It writes `target/g08_gate.out` by
default; `-Drdr099.g08.out=docs/masking-field/rdr-099/g08_gate.out` regenerates the tracked `g08_gate.out` (per-item A, B, W*, counts and changes for every chunk, both readings, and a dt/2 run).

Set-up. The production `ListParseKitCircuit` on the Fig 13 field (`ListParseDescription.prefixes(6, published())`,
chunk k joined to items 1 to k, W = M = .001, frozen), batch 1, from rest (OR-1). One presentation of the list by
the A.2 protocol: items at .1 for 1 time unit, 5 apart, dt 5e-5, 600,000 steps. C, X and Y are read from the
slabs before each step and the eq 6 and eq 8 integrals are accumulated in double. The gate is eq 7,
f2 = [C]+^3 / ((1e-5)^3 + [C]+^3), on the rectified C (the legacy field's `rectifyF2` default). Without the
rectification a suppressed chunk with C near -2e-3 would give f2 = C^3/((1e-5)^3 + C^3) of about +1 and open the gate. a1 = d1 = 1, h1 = 2, a2 = 1 (OR-5). Both OR-6 readings: top-down term of eq 3 off, and on
with the frozen uniform M.

Per item i of chunk k, A_ki = integral of f2(C_k) d1 X_i dt and B_ki = integral of f2(C_k)(d1 X_i + h1 sum of the
other X_l in k) dt. The presentation-averaged fixed point is W*_ki = A/B, one presentation closes 1 - exp(-B) of
the distance to it, presentations to 99% is ln(100)/B, and the change after 100 presentations is
(W* - .001)(1 - exp(-100 B)). The first-order form 100(A - .001 B) differs from it by under .03% everywhere.
Each cell below is the range over the items i of the chunk; the per-item values are in `g08_gate.out`.

The peak gate over the presentation is 9.6e-7 in both readings, against a half-point of 1e-5.

### Top-down off (OR-6 primary)

| k | W*_ki | rate B per presentation | presentations to 99% | change in W after 100 presentations |
|---|-------|-------------------------|----------------------|-------------------------------------|
| 2 | .2715 to .4015 | 8.85e-7 to 9.75e-7 | 4.72e6 to 5.21e6 | 2.64e-5 to 3.54e-5 |
| 3 | .1455 to .2641 | 1.97e-6 to 2.17e-6 | 2.12e6 to 2.34e6 | 3.14e-5 to 5.18e-5 |
| 4 | .0977 to .2026 | 3.33e-6 to 3.65e-6 | 1.26e6 to 1.38e6 | 3.52e-5 to 6.71e-5 |
| 5 | .0782 to .1618 | 4.51e-6 to 4.86e-6 | 9.47e5 to 1.02e6 | 3.75e-5 to 7.25e-5 |
| 6 | .0719 to .1175 | 2.29e-6 to 2.39e-6 | 1.93e6 to 2.01e6 | 1.70e-5 to 2.67e-5 |

### Top-down on (OR-6 second reading)

| k | W*_ki | rate B per presentation | presentations to 99% | change in W after 100 presentations |
|---|-------|-------------------------|----------------------|-------------------------------------|
| 2 | .2715 to .4015 | 8.85e-7 to 9.75e-7 | 4.72e6 to 5.21e6 | 2.64e-5 to 3.54e-5 |
| 3 | .1455 to .2641 | 1.97e-6 to 2.17e-6 | 2.12e6 to 2.34e6 | 3.14e-5 to 5.18e-5 |
| 4 | .0977 to .2026 | 3.33e-6 to 3.65e-6 | 1.26e6 to 1.38e6 | 3.52e-5 to 6.71e-5 |
| 5 | .0782 to .1618 | 4.51e-6 to 4.86e-6 | 9.47e5 to 1.02e6 | 3.75e-5 to 7.25e-5 |
| 6 | .0719 to .1175 | 2.29e-6 to 2.39e-6 | 1.93e6 to 2.01e6 | 1.70e-5 to 2.67e-5 |

The two readings agree to 3e-4 relative or better in every A and B, so the two tables are the same at this
precision; the unrounded values are in `g08_gate.out`. The test asserts that the readings are not identical in A
(the top-down term is live), and that the A, B and Am integrands are right: eq 6's integrand is checked against its
analytic fixed point on a pinned input and against the legacy `ListParseFigure13Test.weightsUnmoved` double drift. Every count
exceeds 1e5; the smallest is 9.47e5 (k = 5, item 5). That is the RDR's prediction (discovery 2), recorded and not
asserted. Phase 3 control (g) compares its 100-presentation change against the per-item change figures in
`g08_gate_printed.out` (exact and first order columns).

A dt/2 run (2.5e-5) changes B by at most 5.5e-4 and the 100-presentation change by at most 1.4e-3 relative, and
keeps the window winners. Control (h) belongs to Phase 3; this is not that control.

### Eq 8 (top-down on only, a2 = 1)

Bm_j = integral of f2(C_j) dt, M*_ji = Am_ji / Bm_j with Am_ji = integral of f2(C_j) Y_i dt. M is a full block, so
all six items are listed; the range is over the prefix members i = 1 to j.

| j | Bm_j | presentations to 99% | M*_ji over members | change in M after 100 presentations |
|---|------|----------------------|--------------------|-------------------------------------|
| 1 | 2.35e-6 | 1.96e6 | .1783 | 4.17e-5 |
| 2 | 3.97e-6 | 1.16e6 | .1393 to .2714 | 5.49e-5 to 1.07e-4 |
| 3 | 5.51e-6 | 8.36e5 | .1236 to .3249 | 6.76e-5 to 1.78e-4 |
| 4 | 6.93e-6 | 6.65e5 | .1142 to .3574 | 7.84e-5 to 2.47e-4 |
| 5 | 7.57e-6 | 6.09e5 | .1223 to .3788 | 9.18e-5 to 2.86e-4 |
| 6 | 2.93e-6 | 1.57e6 | .1771 to .3980 | 5.16e-5 to 1.16e-4 |

For a non-member i > j, Y_i is small but positive while chunk j's gate is open (Am_ji is 4e-12 to 5e-8, positive in
every entry), so M*_ji is about 2e-6 to 7e-3 and M falls from .001 toward it. The change after 100 presentations is
negative, -2.3e-7 to -6.8e-7, for every non-member including the next item (i = j + 1); the one exception is j = 5,
i = 6, where M*_56 = .0067 is above .001 and the change is +4.3e-6. These entries are in `g08_gate.out`.

### Checkpoint 0 (window winners, chunk number)

Read as `ListParseFigure13Test.winnerSequence` reads it: argmax of C at 5m - 0.1 (end of window m) and at
5(m-1) + 2.5 (middle).

| reading | windows m = 1 to 6, end | windows m = 1 to 6, middle |
|---------|-------------------------|----------------------------|
| top-down off | 1 2 3 4 5 6 | 1 2 3 4 5 6 |
| top-down on | 1 2 3 4 5 6 | 1 2 3 4 5 6 |

Under top-down off this is chunk m in window m, the order `ListParseFigure13Test` asserts (control (i); asserted
in the test). Under top-down on the order is the same, 1 2 3 4 5 6; it is the reference GE2 is scored against
(carry item 2 of the fix check). The winner's C is .80e-7 to .99e-7 in both readings and the two readings differ
in C by under 1e-3 relative at the end of every window (see the C rows in `g08_gate.out`). The dt/2 run has the
same winners in both readings.

### Notes against the RDR

Nothing disagrees with the RDR's Phase 0 Step 2 prediction. Two points the RDR does not state: W*_ki is .07 to .40,
well below 1; and the rate is not
monotone in k (it peaks at k = 5 and falls at k = 6), so the worst count is k = 2
(5.2e6) and the best is k = 5 (9.5e5).

## Step 1: KG14 eq 12 probe

See `step1_kg14_eq12.md` (criteria record, restated prediction, U0 tolerance derivation, outcome precedence) and `probe_eq12.out`.

## Printed-sum reading (owner decision 2026-12-09)

Both learning sums are over every item k != i, as printed: KG14 eq 12 (equilibrium eq 13, x_i / sum_k x_k) and G08
eq 6. The records above and `probe_eq12.out`, `g08_gate.out` were taken with the sum over the chunk's own items (OR-3)
and are kept. The printed-sum records sit beside them: `g08_gate_printed.out` (regenerate with
`-Drdr099.g08.out=docs/masking-field/rdr-099/g08_gate_printed.out`) and `probe_eq12_printed.out` with the
`probe_printed_*.json.gz` traces (`run-probe-readings.sh` reruns both readings on one numpy and writes both
summaries). `InstarLaw` computes the total of the lower slab once per update call and subtracts x_i per tap.

G08, printed sum against own-items sum: the peak gate (9.585e-7) and the checkpoint-0 winners (chunk m in window m, both
reading points) are unchanged. W* moves by up to 1.7% (k = 5: .0769 to .1589, was .0782 to .1618) and presentations
to 99% by about 1.7% (k = 5: 9.3156e5 to 1.0025e6, was 9.4738e5 to 1.0209e6). The smallest count is still above 1e5
by a factor of 9, so the RDR's discovery-2 prediction holds. The change in W after 100 presentations moves by under
.1%. The legacy-field cross-check agrees with the kit to 3.3e-6 (W) and 4.4e-6 (M).

KG14 eq 12, printed sum against own-items sum (`probe_eq12_printed.out` against `probe_eq12.out`; five seeds, 5 to 9,
one numpy for both readings, `run-probe-readings.sh`; the own-items rerun reproduces `probe_eq12.out` apart from labels).
The winner chunk's list is the set of active items, so the two sums agree there (gamma_j differs by 3e-12 relative, zero
differing steps); only the non-winner chunks change.

| seed 5 | own items | all items |
|---|---|---|
| gamma_j, 1 to 4 items | 1.312e-5, 2.955e-5, 4.833e-5, 6.979e-5 | same to the digits shown |
| nu_j min / median | 3.013e-8 / 1.801e-7 | 3.018e-8 / 1.801e-7 |
| nu_j / gamma_j, 2-, 3-, 4-item | .001019, .001549, .00258 | .001021, .00155, .00258 |
| other-lists increment norm ratio, max | .003168 | .003169 |
| N3 (largest non-winner / winner gate integral), max | .0007747 | .0007747 |
| median predicted 1 - d_j (440 passes) | .0302421 | .0302421 |
| seed tolerance, max rule / sum rule | .489% / .545% | .489% / .545% |
| first own trial, 1 - d_j against 1 - exp(-gamma_j), max | 5e-5 | 5e-5 |
| 2 passes, 1 - d_j against 1 - exp(-n gamma_j), max | .00119 | .00119 |

Median predicted 1 - d_j on seeds 6 to 9: .0302534, .0302577, .030248, .0302543 under both sums. Seed tolerances
(max rule / sum rule) on seeds 6 to 9 move in the sixth decimal only: .452% / .470%, .424% / .428%, .464% / .500%,
.467% / .482%. Every gate integral, the largest per-step |dW| over half an ulp (.0985 to .1964) and the own-wins count (205 of
205 on every seed, both passes) are unchanged. The 0.6% tolerance of the U0 derivation holds under the printed sum.

## Step 3 (lamina-fs7.7): learning runners and their records

Classes: `Kg14LearningProtocol` (cortical/kg14), `ListParseLearningProtocol` (cortical/listparse),
`LearningRecords` (cortical/learning). Tests: `Kg14LearningProtocolTest`, `ListParseLearningProtocolTest`.

Every weight in a record is the exact value hi - lo, in double. The frozen copy a checkpoint reads is float(hi - lo),
the float nearest the exact value (`InstarLaw.frozen`, `OutstarLaw.frozen`); the record carries the exact weights
beside the picks, so the scorer can recompute any control from the record alone. A checkpoint never touches hi or lo of
the learning circuit.

### Manifest and files

A run writes `manifest.txt` first, listing every record file it will write, then the files. `LearningRecords.verify(dir)`
throws `IncompleteRecords`, naming each problem, when a declared file is missing, truncated, not gzip, of the wrong kind
or has a trailer that does not match its payload; the scorer calls it before scoring (control (e)). Text format:
the line `rdr099-records 1`, `header <key> <value>` lines, then `entry <kind> <index> <file>` lines in write order.
Header keys common to both runs: `target` (kg14 or g08), `items`, `chunks`, `precision`, `checkpointEvery`, plus
whatever the caller passes (seed, host, git revision). Each record file is gzip of big-endian data:
`int 0x52444F39, int kind`, the payload, `int 0x454E4421, int payloadBytes`.

### KG14 (`Kg14LearningProtocol.run`)

Header adds `taps` (nonzero W entries, in the law's order: chunk by chunk, each chunk's items ascending), `dt`, `passes`,
`postCrossing`, `learningRate`, `gains`. Trial k presents chunk (k - 1) mod chunks's own list from rest (OR-1); the
crossing is the first step end with some c > .2, lowest index on a tie; the trial then runs 5 more time units, whatever
the time, so a crossing near T_END runs past it (no cap: OR-2 and the probe agree); with no crossing by T_END = 30 it
ends there with no winner (winner -1, cross -1).

- `checkpoint-NNNN.rec` (kind 2), NNNN passes completed: `int passes, int chunks, int taps`, `int[chunks] winner`,
  `int[chunks] step` (steps at the crossing, the horizon when none), `double[taps]` exact weights. Checkpoint 0 is W(0).
  Batched: the frozen weights go to one circuit with a batch of every chunk and no law, every list from rest, picks by
  `Kg14Readout.select`.
- `pass-NNNN.rec` (kind 1): `int firstTrial, int trials, int chunks, int taps`; per trial `int number, int chunk,
  int winner, int cross, int end`, `double[chunks] gamma`, `double[taps] dW`; then `double[taps]` exact weights at the end
  of the pass. gamma_j is the chunk's gate integral, the sum over the trial's steps of alpha f(c_j) (sum over all items
  x_k) dt read from the slabs before the step (the left point the law uses) in double: the quantity RDR-099 line 219
  calls gamma_j. dW is the change in the exact weight over the trial (carry item 1).
- Checkpoints at 0 and after every 20 passes: 23 over 440 passes (`run(d, meta, precision, dt, 440, 20, dir)`).

### G08 (`ListParseLearningProtocol.run`)

One directory per OR-6 reading (header `topDown`); eq 8 runs in both, M is recorded either way. Header adds `wTaps`, `mEntries`,
`windows`, the protocol (`stepsPerUnit`, `amplitude`, `duration`, `ioi`). Every presentation starts from rest. Window winners
are the argmax of C at the window's end (5m - .1) and middle (5(m-1) + 2.5), read before the step at that time, as
`ListParseFigure13Test.winnerSequence` reads them. W is stored per tap in the law's order (chunk by chunk, items
ascending); M item-major, entry i * chunks + j is M_ji.

- `checkpoint-NNN.rec` (kind 4), NNN presentations done: `int presentations, int windows, int chunks, int wTaps,
  int mEntries`, `int[windows] end`, `int[windows] mid`, `double[windows * chunks]` C at each window's end,
  `double[wTaps] w`, `double[mEntries] m`. Frozen weights, one presentation, no law. Checkpoint 0 is before learning.
- `block-NNN.rec` (kind 3): `int first, int count, int windows, int chunks, int wTaps, int mEntries`; per learning
  presentation `int number`, the same window block as a checkpoint, `double[wTaps]`, `double[mEntries]` (exact, after
  that presentation).
- Checkpoints at 0 and after every 10 presentations: 11 over 100; a block file per 10 presentations.

## Step 5 (lamina-fs7.9): controls (b), (c), (d), (f) and the span cost

Test: `src/test/java/com/hellblazer/lamina/cortical/kg14/Kg14LearningControlsTest.java`, in the default build (about 40 s on a
laptop). It drives the production `Kg14Circuit` with `InstarLaw` through `Kg14LearningProtocol.Learner`, reads every weight as the
exact value hi - lo (control (d) reads hi, which is its point), and writes `controls_seed5.out` (regenerate with
`-Drdr099.controls.out=docs/masking-field/rdr-099/controls_seed5.out`). References are the committed probe records,
`probe_printed_2pass_seed5.json.gz` and `probe_printed_trial0_seed5.json.gz`; nothing was regenerated.

Seed 5 is the probe's field: `Kg14Fixture.field(5, 5)`, built from the r vectors the probe's numpy generator drew
(`r-vectors.txt`). `Kg14Description.seeded(5, 5L, ...)` draws from `java.util.Random` and is a different field (W(0) differs from the
probe's by up to .09), so it cannot be compared with the probe's records. A test asserts that the production W(0) is the
probe's to float rounding (2.0e-8, the float start offset).

Relative error is measured per chunk: dW as `||a - b|| / ||b||` over the chunk's taps with b the reference, 1 - d_j as
`|a - b| / |b|`, d_j = `||W - T_j|| / ||W(start) - T_j||`, T_j the item activities of the chunk's own trial normalised over its items (the
probe's T in (b), (d) and (f); the run's own x at the end of its own trial in (c)).

| control | declared criterion | result on seed 5 |
|---|---|---|
| (b) 2 passes, dt 2^-8, against the double probe | equal winners on 410 trials; dW and 1 - d_j within 1e-3 on 200 multi-item chunks | 0 winner mismatches; worst dW 1.06e-5, worst 1 - d_j 7.4e-6. Holds |
| (c) dt 2^-9 against dt 2^-8, 2 passes | same winners; dW and 1 - d_j within 1e-2 | 0 mismatches; worst dW 5.4e-3, worst 1 - d_j 9.9e-4 (spike 2 measured 3.0e-4 to 9.9e-4 and 1.3e-3 to 5.1e-3). Holds |
| (d) plain FP32, 1 pass | no weight moves; the compensated run moves in the same pass | 0 of 705 hi differ from the start (raw bits); compensated moved 705 of 705 taps and all 200 multi-item chunks. Holds |
| (f) one trial per chunk from W(0), against 1 - exp(-gamma_j) with gamma_j from the probe | within 1e-3 on 200 multi-item chunks | worst 5.4e-5; 1 - exp(-gamma_j) is 2.96e-5 to 6.98e-5. Holds |
| (f) on the chunk's own increment in the sequential run (pass 1), gamma_j from the probe's 2-pass record | same | worst 5.4e-5. Holds |

(f) is defined as the Phase 0 critique amended it: one trial per chunk from W(0), and the same check on the trial's own increment, so the .26% to
.68% cross-learning from earlier sibling trials does not enter. The kit's own gate integral gamma_j against the probe's agrees to 3.4e-6 relative.
All 205 own lists win their own chunk in the one-trial-per-chunk run. The thresholds are the RDR's, unchanged.

Each control also rejects a wrong input, inside the suite (a law 1% fast, a changed winner, a law twice too fast at dt 2^-9, a 2% rate error, a
law 7 times too fast or 1000 times too slow, one hi moved by one ulp, a compensated run that did not move). And each fails under a source
mutation of the production class, run with the test class and then reversed (the working tree was clean after each):

| mutation | controls that failed |
|---|---|
| `Kg14Params.LEARNING_RATE` .00101 in place of .001 | (b) dW 1.0e-2; (f) 1.0e-2 on both forms; (c) passes, as it should, since both steps carry the same rate |
| `InstarLaw` scale uses 2^-8 in place of dt | (c) dW 1.0 at dt 2^-9; (b), (d), (f) pass |
| `InstarLaw` compensated for both modes | (d), 700 hi moved |
| `InstarLaw.exact` returns hi in place of hi - lo | (b) dW 6.8e-3; (c) 1.4e-2; (f) 1.1e-2 |

### Span cost

`run-span-cost.sh` runs `Kg14SpanCost` (test classpath, no JUnit) under `lab-remote -c lab-m`. Two passes of `Kg14LearningProtocol` on seed 5 at dt
2^-8, compensated, batch 1, 205 chunks, 410 trials, one cold JVM, revision eb432fe with this bead's files uncommitted. It ran twice, the host set by
`lab-remote`'s own placement, and the two records are `span_cost_qwent.out` (qwent, AMD Ryzen AI Max+ 395, 8 processors in the grant, Java 25.0.5.1) and
`span_cost_hellmini.out` (hellmini, Apple M5 Pro, `lab-m` run as `lab-mac-m`, Java 25.0.3). The qwent record is from the program before one descriptive
line was reworded (its "horizon ... at most" line is imprecise: the program now says a trial ends 5 time units, 1,280 steps, after its crossing, or at the
horizon of 7,680 steps when nothing crosses); the numbers do not depend on it. A third run pinned to qwent was cancelled while queued behind CI.

| | qwent | hellmini |
|---|---|---|
| 2 passes of the runner, checkpoint 0 and one checkpoint, manifest and records | 19.80 s | 13.11 s |
| a pass, trials plus the pass record | 6.17 s (.0301 s a trial) | 4.06 s (.0198 s a trial) |
| a checkpoint | 3.67 s | 2.27 s |
| 440 passes and 23 checkpoints | 2,800 s, **.78 h** | 1,837 s, **.51 h** |
| bound above: the 2-pass runner time x 220 (a checkpoint charged to every pass) | 4,356 s, 1.21 h | 2,884 s, .80 h |

A trial is 3,639 to 4,324 steps in all (probe record), mean 3,773, so a step costs about 8.0
microseconds on qwent (.0301 s over 3,773 steps). The RDR's "about 3,900 steps" is the whole trial, not the crossing alone. The estimate assumes a trial costs what
it does at W(0); the crossing step sets a trial's length. A trial with no crossing runs to T_END = 30, 7,680 steps, 2.04 times the mean, so even if every trial ran
that long the slower host's estimate would be about 1.6 h, under the threshold.

Decision, by the RDR's declared rule: the slower host's .78 h is under 4 h, so **seeds 6 to 9 run the full 440 passes**, and E1 and E1c apply on every seed.
The 40-pass alternative is not used.
