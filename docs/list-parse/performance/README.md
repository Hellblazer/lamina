# LIST PARSE performance: rehearsal and ordered recall (lamina-eka)

Status, from the held-out run (seed 20261212, `MotorParams.working()`, 2000 lists per cell): P1 (exact order) and P3 (no perseveration) hold. P2(a), that errors
are near-neighbour displacements (items moved a place or two), holds. P2(b), a bowed serial position curve (accuracy higher at both ends), is met as scored and is not evidence of recency:
the stored gradient has primacy only, and a null that makes nothing but adjacent swaps bows the same way. P4 is not met with plain
input by the printed storage; with the item-order-rank front end of lamina-gq5 (a front end that gives each item a cell for each of its positions in the list) it is met (see P4 below).
The circuit misses the first of the five Figure 15 intervals (the gaps between successive selections) by .08 units over the tolerance. The printed circuit orders the list
and then performs it again and again (perseverates); it meets none of the tests. Records are in `records/`; the script that produced them is
`run-performance.sh`. The first study (seed 20261209) is kept in `records/first-study-seed-20261209/` and is not the basis of
any claim below except where marked.

| Test | Result on the held-out run | Notes |
|------|----------------------------|-------|
| P1 exact order, L <= 4 | holds. Exact order 1.000 [.998, 1.000] at L = 2 to 7 without noise. With noise .015: L = 2 1.000, L = 3 .999 [.996, .999], L = 4 .985 [.979, .989] | every L <= 4 cell above .95, lower bounds .979 or higher |
| P2(a) error shape, L = 5 to 7 | holds. Displaced share of item errors 1.000, .999 or better; displacements within two places 1.000 with lower bounds .991, .997, .999 against nulls .70, .60, .52 | within one place: 1.000, .987, .959 |
| P2(b) bow (accuracy by position is higher at both ends) | met as scored at L = 5, 6, 7; not diagnostic | adjacent-swap null bowed in 200 of 200 replicates at every L; stored Y strictly decreasing; at 300 lists the curve is not bowed at L = 5 and 6 |
| P3 no perseveration | holds. 0 perseverated, 0 intrusions, 0 over-length in 12 cells of 2000 lists (95% upper bound .0015 each) | 5 of 2000 lists at L = 7 with noise select the last item late (89 to 121 units); see P3 |
| P4 repeated item | not met by the printed storage on plain input: exact 0.000 [0.000, 0.008] at L = 4, 5, with and without noise. Met through the learned front end (lamina-gq5): noise 0 1.000 [.962, 1.000] at L = 4 and 5 (96 lists each); noise .015 .990 [.963, .997] at L = 4 (192 lists) and .883 [.862, .901] at L = 5 (1056 lists) | a hand-supplied rank code gives 1.000 / .995 (L = 4), 1.000 / .900 (L = 5) on the same lists; distinct items give .985 and .896 |

## Tests in plain words

- P1 (exact order): from rest, the circuit performs a list of L items (L = 2 to 4) in its presented order, with and without noise.
- P2(a) (error shape): for L = 5 to 7 with noise, the wrong items are mostly displaced a place or two, more than a random arrangement would give.
- P2(b) (bow): accuracy by serial position is higher at the first and last positions than in the middle. The record says this is not evidence of recency.
- P3 (no perseveration): no item is performed more often than it was presented, and the performance does not run longer than the list.
- P4 (repeated item): a list of four or five items with one item appearing twice (for example A B A C) is performed in exact order.
- Figure 15 intervals: six noise-free items; the gaps between successive selections are compared with the paper's Figure 15 within 0.5 units.

The bead is met when P1 to P3 hold, and they hold as scored; the P2(b) entry is a pass of the declared scorer and not of the
claim it was written for. P1 and P3 hold at every lambda tried (.1 to 2). Lambda changes only the accuracy at L = 6 and 7 and the
seventh item's omission at .1.

## Declared before the first study (seed 20261209)

The bead's tests P1 to P4 were declared before any run. This section says how each is scored. A few exploratory runs
(sixteen to two hundred lists, seeds 5, 7 and 11 to 17, not the study seed) preceded this section; they set the three
engineered departures listed below and are the reason for them. The first-study seed is 20261209 and no list of that study was
seen before the declaration. The exploratory runs left no records.

Protocol (Appendix A.2, Table 3): items are pulses of .1 for one time unit every five units, onto a ten-item field
with an inert chunk field (storage W = M = 0, so only the item and order gradient of the working memory is used). V_m is 0
until the recall cue and 1 after. The cue is at `L * 5 + 5` units, one inter-item interval after the last onset plus the
five-unit delay at which A.2 reads Y. The run goes `12 L + 40` units past the cue, so a list that is performed has at
least 40 quiet units after it in which perseveration would show. Interface noise is zero-mean Gaussian, SD .015, drawn
once per trial and item and added to Y (A.2). Euler, 500 steps per unit (a 1000-step run is compared), seeded
`SplittableRandom`, lists of distinct items drawn uniformly from the ten, 1000 lists per cell in the first study.

| Test | Scored as | Met when |
|------|-----------|----------|
| P1 | performed sequence equals the list, from rest; L = 2..4, with and without noise | point estimate of exact order at least .95 for each L <= 4 at both noise levels; the lower Wilson 95% bound is reported |
| P2 | L = 5, 6, 7 with noise: (a) share of item errors that are displacements, and the share of displacements within two places, against a random-permutation null; (b) serial position accuracy (position p performed p-th) | (a) the near share's lower 95% bound is above the null; (b) both ends above the lowest interior position by non-overlapping 95% intervals |
| P3 | an item performed more often than it was presented; performance longer than the list; any selection in the final 40 units | zero perseverated and zero over-length trials in every cell (95% upper bound by the rule of three is reported); late selections of omitted items are counted apart |
| P4 | list of four or five with one repeated item (A B A C), exact order, plain input and item-order-rank input | reported either way; the plain circuit is expected to merge the repeat |

Each measure can fail: `ListParsePerformanceHarnessTest` runs every scorer on sequences built to fail it, and runs the
circuit with V_m = 0 (P1), noise 17 times the interface noise (P1), and the printed circuit (P3).

## Declared before the held-out run

The first study (seed 20261209) chose lambda = 1 after its lambda .1 result was read, and a 300-list lambda 1 run on that
seed gave a false bow at L = 5 where the 1000-list run gave a true one. The first seed is therefore spent for lambda. The
held-out run below was declared before it was run.

- Base seed 20261212. A cell's seed depends on (base seed, list length, noise, repeats) only, so every variant of the circuit
  on a cell sees the same lists and the same noise. Lists and noise come from separate random streams.
- P1, P2 and P3 for `MotorParams.working()` (lambda 1, the three departures of `engineered()`), 2000 lists per cell,
  L = 2..7, noise 0 and .015, scored exactly as in the table above. Nothing is changed after the run; a cell that fails is reported as failed.
- The P2(b) bow is read together with two checks: the adjacent-swap null (synthetic trials whose only errors are adjacent swaps, at
  the circuit's own exact-order rate, scored by the same bow scorer, 200 replicates of 2000), and the stored gradient Y at the cue
  (no noise, L = 5 to 7). If Y is strictly decreasing with position, the circuit has no recency in its storage, and a bow in
  performance is then the end effect of neighbour swaps, not evidence of recency; it is reported as such.
- The share of displaced items that moved one place is reported next to the share that moved at most two.
- Lambda sweep (.1, .25, .5, 1, 2; 300 lists per cell; `MotorParams.engineered()` with that lambda), the four ablations at
  lambda 1 (300 lists), a noise sweep at SD .01, .015, .03 and .1225 for P1 and P2 (500 lists; .1225 is the SD if the printed
  .015 is a variance), P4 (500 lists) and a step-size check (200 lists, 1/500 and 1/1000) at lambda 1.
- Figure 15: six noise-free items, cue at 35, selection intervals against the figure's, tolerance .5 units (the legacy test's), for the
  kit circuit at each lambda and for the printed circuit at lambda 1.

## Declared before the learned item-rank run (lamina-gq5)

P4 failed in the held-out run because a repeated item is one cell of the working memory. The front end of lamina-gq5
(`ListParseRankCircuit`, below) gives a cell to each (item, rank) with the rank taken from a count of onsets, with no code
supplied from outside. Its constants were set before any performance run, from a double-precision prototype of one noise-free
list of five, to carry a plain pulse's mass (.1) into the right cell and no other (`ListParseRankCircuitTest`). One 64-list
run of the P4 conditions on the held-out seed 20261212 was made after that and before the rules below; nothing was changed
after it, and its lists are the first 64 of the run. Controls on seed 5 (32 lists, L = 4, no noise): no depletion of the transmitter and no off-surround in the map each
failed; halving or doubling the drive gain did not.

Rules, fixed here:

- Seed 20261212 (the held-out seed). Cell seeds as before: the lists and noise of a cell do not depend on the arm.
- P4: lists of four and five with one nonadjacent repeat; noise 0 and .015; plain input through the front end ("learned"), with
  the plain and the hand rank-coded arms scored on the same lists. Sequential stopping: lists are added to a learned-arm cell in
  blocks of 96 until the half-width of the Wilson 95% interval of its exact-order rate is .02 or less, or 2016 lists (the
  cap). The plain and rank arms are then run on the same first n lists.
- P4 is met when, in all four learned cells: no performed item is perseverated, intruded or over-length; with noise 0 the
  exact-order point estimate is at least .95; with noise .015 the interval overlaps the held-out interval for a list of the same
  length without a repeat ([.979, .989] at L = 4 and [.882, .909] at L = 5). It is not met if any cell fails.
- P1 to P3 through the front end: the same 12 cells at 2000 lists, scored as in the first table, with the same bars (P1 point
  estimate at least .95 for L <= 4 at both noise levels, zero perseverated and zero over-length trials in every cell). The plain
  path is not changed (`ListParseBitIdentityTest.DIGEST`, and the storage-side test with the performance path on).
- 8 rank cells per item (`LEARNED_RANKS`), so a list of up to eight items; nothing is tuned between cells.

## Equations

Grossberg and Pearson 2008, Appendix, in TR-08-002 numbering. The Appendix section is given with each equation; the page
numbers of eqs 9 to 21 are not recoverable from the indexed text (the code's existing citations are eq 5, p. 97 and A.5,
p. 98), so no page is claimed. F is the plan field, Q its lagged copy, S the selection field, T the target, D the
difference vector, P the present position, G the GO signal, A and B the rate estimators, R the rehearsal wave, Y the
working-memory output, V_m volition. All are classes in `com.hellblazer.lamina.cortical.listparse`; the kit layers
are `Layer6` (leaky integrator) and `Total` (a scalar reduction) from the shared pathway code, used unchanged.

| Eq | Section | Form | Class | Status |
|----|---------|------|-------|--------|
| 9 | A.6 | 2 dF_i/dt = -.1F_i + (1-F_i)[(1+G) f3(F_i) + (1-f4(G)) f5(Y_i)] - F_i[100 [S_i-.5]+ + (1+G) sum_{k!=i} f3(Q_k) + (1-f4(G)) sum_{k!=i} f5(Y_k)] | `MotorPlanField` | printed, except the extra inhibition term `20 [T_i]+` and the exponent of f4 (below); the attentional boost E_i is omitted |
| 10 | A.6 | f3(z) = z^1.2 / (.8^1.2 + z^1.2) | `MotorPlanField` | printed |
| 11 | A.6 | f4(z) = z^2 / (.02^2 + z^2) | `MotorPlanField`, `Kernels.hill` | exponent engineered (2 to 8), half point .02 printed |
| 12 | A.6 | f5(z) = [z - .165]+ | `MotorPlanField` | printed |
| 13 | A.6 | dQ_i/dt = F_i - Q_i | `Layer6` | printed |
| 14 | A.6 | dS_i/dt = -.1S_i + (1-S_i)([R]+ F_i + [S_i-.5]+) - 20 S_i sum_{k!=i} [S_k-.5]+ | `PlanSelectionField` | printed; the lateral threshold engineered (.5 to .4) |
| 15 | A.6 | dT_i/dt = -.5T_i + (1-T_i) 100 [S_i-.5]+ | `Layer6` with a `Rectified` drive | printed |
| 16 | A.7 | dD_i/dt = -D_i + [T_i]+ - P_i | `Layer6` | printed |
| 17 | A.7 | dP_i/dt = [D_i]+ G | `PresentPosition` | printed |
| 18 | A.8 | dG/dt = -G + V_m | `Layer6` | printed |
| 19, 20 | A.9 | dA/dt = 3(-lambda A + G sum_i [D_i]+), dB/dt = 1(-lambda B + G sum_i [D_i]+), lambda printed .1 | `Layer6`, `Total` | printed at .1; `MotorParams.working()` uses 1 (`ENGINEERED_RATE_DECAY`), a departure |
| 21 | A.9 | dR/dt = -R + V_m + 10(B - A) | `Layer6` | printed |

Inhibition of return is the `100 [S_i - .5]+` term of eq 9. The rehearsal gate is `1 - f4(G)` in eq 9: the
cognitive working memory feeds the plan field only while G is low. Eq 9 is a shunting form with decay .1, ceiling 1, floor 0 and
time constant 2 (`Kernels.shuntRate`, divided by 2); eqs 14 to 16 and the others are the same kernel with their own constants.

Each production class has a solver test that drives it (`ListParseMotorCircuitTest`): one Euler step of the whole motor
circuit against `MotorEquations`, an independent double-precision transcription, over 40 random states at batch 3 (gap under
2e-6 in every variable, printed and engineered parameters); eight mutated transcriptions (a term dropped, a threshold removed, a
sum including its own cell, a rectifier removed, lambda changed) each differ from the circuit by more than 2e-5; and
analytic equilibria with one variable's inputs held: G to V_m (eq 18), T to 100[S-.5]+/(.5 + 100[S-.5]+), D to [T]+ - P,
dP/dt = [D]+ G, A and B to G sum[D]+/lambda, R to V_m + 10(B - A), the plan cell F with G = 0 (root of eq 9 by bisection),
the selection cell S under a held rehearsal signal (root of eq 14), the gate at f4's half point .02, and inhibition of return
emptying a selected plan cell. The storage side is untouched: `ListParsePerformanceCircuitTest` runs the performance circuit
beside a plain `ListParseKitCircuit` on three lists and asserts both areas' states equal at every step, with the motor
side running (it selects), so the storage side is bit-identical with the performance path on. The pinned storage digest
`ListParseBitIdentityTest.DIGEST` is unchanged.

## The item-order-rank front end (lamina-gq5)

`ListParseRankCircuit` turns the plain item input into the input of a working memory with one cell per (item, rank), cell
`i + items * r`, with no rank code supplied from outside. A repeated item has a cell at each of its ranks and stops
merging. Nothing in it learns: the rank of an item is the number of onsets before it. The print has no learning rule for
the counting cells either (SpaN's number map is fixed, lisTELOS updates its counting cells "algorithmically", sec 4.5).
"Learned" in the bead's title is read here as "produced by the circuit".

Sources: Grossberg and Repin 2003 (SpaN), Appendix A (eqs A1 to A7), for the count and its map; Silver et al. 2011 (lisTELOS)
eq 12's bottom-up term for the product of rank and item; Grossberg and Pearson 2008 for the claim that rank selectivity in
prefrontal cortex comes from the parietal number map. Item `i` is the cell index modulo the item count. The print gives forms and
no values for SpaN's symbols, so every value is engineered (`RankParams`).

| Eq | Source | Form | Class | Status |
|----|--------|------|-------|--------|
| A1 | SpaN A.1 | dx_i/dt = -A x_i + g I_i (+ alpha) | `ListParseRankCircuit`, `Layer6` at e = 0 | form printed; alpha = 0, A = 20 and g = 10 engineered |
| A2 | SpaN A.1 | dz_i/dt = B (1 - z_i) - C [x_i]+ z_i | kit `Habituated` gate on x | form printed; B = 1, C = 100 engineered; z(0) = 1 as printed at alpha = 0 |
| A3 | SpaN A.1 | y = sum over time of [x z - Y]+, Y = x(0) z(0) | `Total` of `Product`, `Layer6` integrator | form printed, read in continuous time and summed over the item cells; Y = 0 at alpha = 0 |
| A4 | SpaN A.2 | s_r = ([y - T_r]+)^n / (beta^n + ([y - T_r]+)^n) | `RankMap` | form printed, T_r linear in r as printed; beta constant (printed hyperbolic), n = 4, T_r = (r - .1) count step engineered |
| A5 | SpaN A.2 | S_r = s_r / sum_k s_k | none | omitted |
| A6 | SpaN A.2 | dp_r/dt = -D p_r + (1 - p_r) sum_k F_rk S_k - (p_r + E) sum_k G_rk S_k | `RankMap`, `Kernels.shuntRate` | form printed; on-center only its own sigmoid, off-surround only the next node's (engineered); D = .05, F = 1, G = 100, E = 0 |
| A7 | SpaN A.2 | Gaussian F_ik, G_ik | none | replaced by the one-cell kernels of A6 |
| 12 (term) | lisTELOS 4.6 | 2 mu W_i P_r f5(P_i) into M_ir | `ListParseRankCircuit.drive` | product printed; P_r is the analog map cell p_r (print: binary, algorithmic, no equation), P_i the item transient [x_i z_i - Y]+ (print: 7a cell, eqs 5 to 8); mu = W = 1; gain 7.4 engineered |

The working memory itself is not lisTELOS's eq 12 (M_ir and its interneurons, eqs 12, 16, 17): it is LIST PARSE's eqs 2 and 3
with one cell per (item, rank), `ListParseKitCircuit` unchanged, because P1 to P3 are measured on that circuit and the
Grossberg and Pearson account puts rank cells into it. The 7a transient cells (lisTELOS eqs 5 to 8) are not used; the SpaN
detector stands in for them, one printed mechanism for both the count and the item's pulse. At reset the map is at its rest
state for a count of zero, so the rank-1 cell is active before the first item. The count step (.01535), the gain and the
thresholds depend on the Euler step (1/500); they were measured at it.

A step of the front end is checked against `RankEquations`, an independent double transcription (`ListParseRankCircuitTest`):
gap under 2e-6 over 40 random states at batch 3 for four parameter settings, eight mutated transcriptions each differ by more
than 2e-5, hand-computed equilibria for x, z, y and the map, one count step per onset, the (item, rank) cell mass of lists with
and without a repeat, and zero bytes allocated by 4000 steps and drives.

## Departures from print

Each is a parameter of `MotorParams` or a stated choice of the harness. `MotorParams.printed()` is the printed circuit,
`engineered()` adds the first three rows, and `working()` is `engineered()` with the rate-estimator decay of the fourth row
(lambda = 1, `ENGINEERED_RATE_DECAY`). Every result below is for `working()` unless it says otherwise.

| Departure | Printed | Here | Why |
|-----------|---------|------|-----|
| f4 exponent, eq 11 | 2 | 8 (half point .02 kept) | The printed gate leaks 4e-4 at G = 1 and the regenerative f3 reloads the plan field; mechanism 1 below |
| Extra inhibition of return in eq 9 | none | `20 [T_i]+` added to the inhibition of F_i | T (eq 15) is the trace a selection leaves, decaying at .5; it holds the plan cell down after S_i falls under .5; mechanism 2 |
| Lateral threshold of eq 14 | .5 | .4: the off-surround is `20 sum_k [S_k-.4]+` | Near-ties are selected together under the printed form; mechanism 3. At .45, .4 and .3 co-selection is gone in 100 exploratory trials (one case at .45, L = 6); at 0 nothing is selected |
| lambda in eqs 19, 20 | .1 | 1 | The printed lambda omits the seventh item at L = 7 even without noise, and its Figure 15 intervals are 6.7 to 9.6 units against the figure's 4.1 to 4.4; the legacy circuit's Figure 15 check also needed 1 |
| E_i, the attentional boost of eq 9 | present in the paper's form | omitted | The paper uses it only in the monkey copying task (A.6); nothing tested here needs it. It is not implemented, so its effect is unmeasured |
| Interface noise, A.2 | zero-mean Gaussian, SD .015, added to Y once, in a surrogate read-out | the same Gaussian drawn once per trial and item and held as a fixed offset on each Y_i from t = 0 for the whole run | The printed gate closes about .02 units after the cue (f4's half point), so a read-out at one instant leaves no window to read; a fixed offset is the reading that lets noise reach the plan field. The paper's own protocol is not recoverable from the indexed text |
| Interface noise, SD or variance | ".015" | SD .015 | The text does not say whether .015 is an SD or a variance. If it is a variance the SD is .1225 and P1 fails (below), so the reading decides the result |
| Item-order-rank input (P4 only) | one cell per item | one cell per (item, presentation rank); performed item is the cell mod ten | A repeated item has one cell in the printed storage, so its two presentations merge; a stretch measure of the bead. The hand-supplied form is the control arm; `ListParseRankCircuit` (lamina-gq5) produces the rank from a count of onsets and replaces it |

The gate exponent, trace gain (20) and floor (.4) were set from the exploratory runs of 16 to 200 lists, not fitted to a
figure. Lambda 1 was chosen from the legacy Figure 15 check and the first study's lambda .1 result; the held-out run fixed it
beforehand. The performance circuit also adds, outside the equations: the selection log (a selection is `S` crossing .5
upward, re-armed when it falls to .5 or below) and the cue.

## What the printed equations do

The printed circuit orders the list and then performs it again, and again: one defect. With noise 0 the first pass is in
the list's order in 300 of 300 trials at L = 2 to 6 (at L = 7 the seventh item is omitted, first pass 0.000), and the
performance then never stops (perseverated 300 of 300, did not stop 300 of 300, in every one of the 12 cells of
`records/study-printed-n300.txt`). Exact order is therefore 0 in every cell because the sequence is longer than the list,
not because the order is wrong. With noise .015 the first pass is in order for .997, .947, .767, .323, .013 of L = 3 to 7.
At lambda 1 with the printed gate and no trace term (`printed-lambda-1` in `records/fig15.txt`) the six items come in
order at intervals of 4.40, 4.29, 4.15, 4.16, 4.55, then the list restarts and goes on. The defect has three mechanisms, found in
a prototype and checked by switching each departure off (records `study-working-no-*-n300.txt`, lambda 1, 300 lists):

1. The printed gate `1 - f4(G)` is 4e-4 at G = 1, not zero. Eq 9's self-excitation f3 is regenerative, so a plan cell
   above about 8e-8 grows back, and the working memory, which still holds the list, reloads it through the leak. Exponent
   back to 2 (`no-gate`): perseverated in 300 of 300 trials in every cell.
2. Inhibition of return, `100 [S_i-.5]+`, acts only while S_i is above .5. S_i decays at rate .1, so a selected item's plan
   cell is released within a unit and regrows. Without the trace term (`no-trace`): perseverated in 300 of 300 trials in
   every cell.
3. Two selection cells whose plan activities are within a percent of each other cross .5 together, because the printed
   lateral inhibition starts only above .5. Both are performed. Floor back to .5 (`no-floor`): no perseveration without
   noise; with noise .015 perseverated 1, 9, 21, 39, 63 of 300 at L = 3 to 7, and exact order falls to .997, .960, .877,
   .597, .377 (against .997, .983, .907, .670, .420 with the floor).

With inhibition of return off altogether (`no-ior`: gain 100 and trace 0) every cell has exact 0.000, first pass 0.000 and no
perseveration: only one item is selected and it stays selected, so there is no sequence at all.

## Results: held-out run

Seed 20261212, `working()`, 2000 lists per cell, 95% Wilson intervals, Euler 500 steps per unit
(`records/study-working-n2000.txt`). A 1000-step run of 200 lists per cell gives the same counts as the 500-step run in
every cell (`study-working-n200-dt500.txt`, `study-working-n200-dt1000.txt`).

### P1: exact order from rest

| L | noise 0 | noise .015 |
|---|---------|-----------|
| 2 | 1.000 [.998, 1.000] | 1.000 [.998, 1.000] |
| 3 | 1.000 [.998, 1.000] | .999 [.996, .999] |
| 4 | 1.000 [.998, 1.000] | .985 [.979, .989] |
| 5 | 1.000 [.998, 1.000] | .896 [.882, .909] |
| 6 | 1.000 [.998, 1.000] | .711 [.690, .730] |
| 7 | 1.000 [.998, 1.000] | .403 [.381, .424] |

P1 holds. The noise sweep (500 lists per cell, `study-working-n500-noisesweep.txt`) shows how much the SD reading matters:

| SD | L = 5 | L = 6 | L = 7 | L = 2, 3, 4 |
|----|-------|-------|-------|-------------|
| .01 | .994 | .942 | .740 | 1.000, 1.000, 1.000 |
| .015 | .908 | .680 | .418 | 1.000, .996, .988 |
| .03 | .390 | .232 | .058 | .998, .922, .712 |
| .1225 (.015 read as a variance) | .012 | .004 | .002 | .292, .146, .042 |

At SD .1225 P1 fails, with intrusions in 260, 240, 211 of 500 trials at L = 2 to 4 and over-length trials in 240, 212, 163.

### P2: errors for L = 5 to 7 under noise

Every item error is a displacement except three omissions at L = 7; the share of displacements within two places is 1.000 in every
cell (lower bounds .991, .997, .999; random-permutation null .70, .60, .52), and within one place 1.000, .987, .959.
Displaced items at L = 5, 6, 7: 420, 1252, 3066; none repeated. P2(a) holds.

Serial position accuracy (position p performed p-th):

| L | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|
| 5 | .979 [.972, .984] | .957 | .944 | .938 [.927, .948] | .972 [.964, .978] | | |
| 6 | .947 [.936, .956] | .899 | .893 | .866 | .850 [.833, .864] | .921 [.908, .932] | |
| 7 | .893 [.878, .905] | .806 | .800 | .752 | .685 | .680 [.659, .700] | .851 [.835, .866] |

Both ends sit above the lowest interior position by non-overlapping intervals at all three lengths, so P2(b) is met as it was
declared. It is not evidence of recency, for three reasons.

1. The stored gradient at the cue is strictly decreasing with position at every length (`records/stored-gradient.txt`, no noise):
   Y = .409 to .269 (L = 5), .396 to .256 (L = 6), .378 to .246 (L = 7). The working memory stores primacy, nothing else; the last item has
   the lowest Y.
2. A synthetic trial set whose only errors are adjacent swaps, at the circuit's own exact-order rate, bows in 200 of 200
   replicates at L = 5, 6, 7 (swap rates .027, .066, .141 per pair). The first and last positions each have one neighbour and
   the interior ones have two, so swaps alone lift the ends.
3. The bow comes and goes with the noise level and the list count. At 300 lists (lambda 1, noise .015) the curve is not
   bowed at L = 5 or 6 and is at L = 7; the null is bowed in 6, 121 and 195 of 200 replicates at L = 5, 6, 7. In the noise sweep
   the bow appears at SD .01 only at L = 7 (null 152 of 200). The first study's 300-list lambda 1 run gave L = 5 not bowed where its
   1000-list run gave bowed; that is the reason the first seed was spent.

The performed errors are near-neighbour swaps of a primacy gradient. A recency mechanism in storage, which the paper's account
of the bow would need, is not in this circuit.

### P3: perseveration

Zero perseverated trials, zero intrusions and zero over-length trials in all 12 cells of 2000 lists. The separate stop
measure, a selection later than 12 L units after the cue, is zero in every cell but L = 7 with noise, where it is 5 of 2000.
The three the record lists performed all seven items once, with one neighbour swap, and the last item 89 to 121 units after the cue. Mechanism (`records/stalls.txt`): the seventh item's drive to the plan field is `f5 = [Y - .165]+`, which is
.0807 without noise at L = 7. With the item's noise drawn, f5 of .04 delays the last selection to 84.8 units, and at .02 or
less the item is not selected in 250 units (the sixth item is the last). The noise SD .015 gives P(f5 < .04) of .0034, about seven of
2000 expected; five were seen. The performance stops once the list is exhausted; for those five it stops late.

### Figure 15 intervals

Six noise-free items, cue at 35, selection intervals in figure units against the figure's 4.11, 4.09, 4.27, 4.42, 4.13, tolerance
.5 units (the legacy test's). Residual from the figure in brackets (`records/fig15.txt`).

| circuit | interval 1 | 2 | 3 | 4 | 5 | within .5 |
|---------|-----------|---|---|---|---|-----------|
| printed | 9.58 (+5.47) | 8.39 | 7.41 | 6.65 | 9.23 | no; the performance does not stop |
| engineered, lambda .1 | 9.61 (+5.50) | 8.35 | 7.50 | 6.84 | 8.32 | no |
| lambda .25 | 6.41 (+2.30) | 5.74 | 5.34 | 5.12 | 5.23 | no |
| lambda .5 | 5.27 (+1.16) | 4.79 | 4.59 | 4.53 | 4.70 | no |
| lambda 1 = `working()` | 4.69 (+.58) | 4.34 (+.25) | 4.17 (-.10) | 4.07 (-.35) | 4.26 (+.13) | no; interval 1 misses by .08 |
| lambda 2 | 4.69 (+.58) | 4.29 | 4.02 | 3.86 (-.56) | 4.07 | no |
| printed circuit, lambda 1 | 4.40 (+.29) | 4.29 (+.20) | 4.15 (-.12) | 4.16 (-.26) | 4.55 (+.42) | yes (then it perseverates) |
| working, no trace term | 5.45 | 5.06 | 5.14 | 5.20 | 6.22 | no |
| working, no floor | 3.25 | 2.98 | 2.68 | 2.25 | 2.62 | no |

`working()` misses Figure 15 interval 1 by .08 over the tolerance. The printed equations with lambda 1 and no other departure fit
every interval. No parameter was moved to close the .08; the departures that stop perseveration (gate, trace term, floor) leave
the first interval .29 units longer than the printed form's at lambda 1 (4.69 against 4.40). This is reported, not repaired.

### Lambda sweep and ablations (300 lists per cell, seed 20261212)

Lambda sweep, noise .015, exact order (`records/study-lambda-*-n300.txt`), with the late-selection count:

| lambda | L = 5 | L = 6 | L = 7 | L = 7, noise 0 |
|--------|-------|-------|-------|----------------|
| .1 (`engineered()`) | .907 | .600 (late 28) | .127 (late 37) | 0.000 |
| .25 | .907 | .670 (late 2) | .397 (late 32) | 1.000 |
| .5 | .907 | .670 | .420 (late 5) | 1.000 |
| 1 (`working()`) | .907 | .670 | .420 (late 1) | 1.000 |
| 2 | .907 | .670 | .420 (late 1) | 1.000 |

L <= 5 is identical at every lambda, noise-free exact order is 1.000 at every cell below L = 7 and perseveration is zero everywhere:
P1 and P3 do not depend on lambda. Lambda matters at L = 6 and 7, and at lambda .1 the seventh item is omitted in every noise-free L = 7 trial
(`records/last-item.txt`): the plan cell of the seventh item, F7, is .0069, .0002, .0000 at 20, 30, 40 units after the cue at .1 against
.0251, .2306, .0000 at lambda 1; the sixth selection comes at 44.4 and the seventh never. At .25, .5, 1 and 2 the last selection is at
43.7, 35.2, 32.0, 31.5. The mechanism is the pace of selection against the competitive decay of the weakest plan cell: at the slow pace that cell has
decayed before its turn. No lambda was tuned between .25 and 2. Ablations at lambda 1 are in the mechanism list above.

### P4: a repeated item

Lists of four and five with one repeated item, nonadjacent (A B A C and its shuffles), 500 lists per cell, `working()`
(`records/p4-working-n500.txt`):

| | plain input, noise 0 / .015 | item-order-rank input, noise 0 / .015 |
|---|---|---|
| L = 4 | 0.000 [.000, .008] / 0.000 [.000, .008] | 1.000 [.992, 1.000] / .990 [.977, .996] |
| L = 5 | 0.000 [.000, .008] / 0.000 [.000, .008] | 1.000 [.992, 1.000] / .900 [.871, .923] |

P4 is not met by the circuit as printed. A repeated item is one cell, its two presentations add, and it is performed once. The
rank-coded input is an engineered representation supplied by hand: one cell per item at each rank, the performed item read from
the cell. With it a repeated item performs like distinct items (the accuracies with noise are those of lists of the same
length: .985 and .896), which says only that the performance circuit is indifferent to what the cells mean.

#### With the item-order-rank front end (lamina-gq5)

Rules declared above, held-out seed 20261212, `working()`, one nonadjacent repeat, sequential stopping at a Wilson half-width of
.02 (`records/p4-seq-learned-working-cap2016.txt`; the plain and rank arms are scored on the same first n lists as the learned
arm):

| cell | n | learned (plain input, rank from the circuit) | hand rank code | plain input, no front end | distinct items, same L (first table) |
|---|---|---|---|---|---|
| L = 4, noise 0 | 96 | 1.000 [.962, 1.000] | 1.000 [.962, 1.000] | 0.000 [.000, .038] | 1.000 [.998, 1.000] |
| L = 5, noise 0 | 96 | 1.000 [.962, 1.000] | 1.000 [.962, 1.000] | 0.000 [.000, .038] | 1.000 [.998, 1.000] |
| L = 4, noise .015 | 192 | .990 [.963, .997] | .995 [.971, .999] | 0.000 [.000, .020] | .985 [.979, .989] |
| L = 5, noise .015 | 1056 | .883 [.862, .901] | .900 [.880, .916] | 0.000 [.000, .004] | .896 [.882, .909] |

No perseverated, intruded, did-not-stop or over-length trial in any cell. Every learned cell meets the declared rule: the noise 0
cells are at 1.000 against a bar of .95, the noise cells' intervals overlap the same-length distinct-item intervals. The L = 5
noise cell stopped at 1056 lists after 11 blocks; its half-width passed .02 at block 11 (.0194). The point estimate sits .013 under
the distinct-item rate and the hand code's .900 sits .004 above it; the intervals do not separate any two of the three.

P1 to P3 through the front end (12 cells, 2000 lists each, `records/study-learned-working-n2000.txt`), against the plain path of
the first table:

| | noise 0 | noise .015, learned | noise .015, plain path |
|---|---|---|---|
| L = 2 | 1.000 [.998, 1.000] | 1.000 [.998, 1.000] | 1.000 |
| L = 3 | 1.000 [.998, 1.000] | .999 [.996, 1.000] | .999 [.996, .999] |
| L = 4 | 1.000 [.998, 1.000] | .985 [.978, .989] | .985 [.979, .989] |
| L = 5 | 1.000 [.998, 1.000] | .891 [.877, .904] | .896 [.882, .909] |
| L = 6 | 1.000 [.998, 1.000] | .650 [.628, .670] | .711 [.690, .730] |
| L = 7 | 1.000 [.998, 1.000] | .380 [.359, .401] | .403 [.381, .424] |

P1 holds through the front end (every L <= 4 cell above .95, lower bound .978), and P3 holds (0 perseverated, 0 intrusions, 0
over-length in 12 cells; 6 of 2000 lists at L = 7 with noise did not stop, against 5 on the plain path). The front end costs
accuracy under noise at L = 6: .650 against .711, with intervals that do not overlap, and at L = 7 the difference is inside the
intervals. The errors keep their shape (displaced share 1.000; within two places 1.000 at L = 5 to 7). The cause is not examined here. Below L = 5 the front end gives the plain path's accuracies within their intervals.

Controls (seed 5, 32 lists, L = 4, noise 0; not held-out; not recorded in `records/`): engineered 1.000; no transmitter depletion
(C = 0) exact 0.000, wrong order; no off-surround in the map (G = 0) exact 0.000, every list perseverated; drive gain halved or
doubled still 1.000. The gain is not at a knife edge. The same removals fail the repeat scorer in `ListParsePerformanceCircuitTest`.

## Open items

- P4 holds through the learned item-order-rank front end of lamina-gq5 and is still not met by the printed storage. Open under it:
  - "Learned" is read as "generated by the circuit". Nothing adapts: the print has no learning rule for the counting cells either
    (Grossberg and Repin's number map is fixed; lisTELOS updates its counting cells algorithmically). An adaptive map from count
    to rank cell is not built.
  - The working memory is LIST PARSE's eqs 2 and 3 with one cell per (item, rank), not lisTELOS's eq 12 with its interneurons,
    eqs 16 and 17, and not their 7a onset cells (eqs 5 to 8). Whether those would change P1 to P4 is not tested.
  - Every value in `RankParams` is engineered, set from a double prototype of one noise-free list of five and a 64-list look at
    the held-out seed's P4 conditions before the rules were written (disclosed in the declaration; nothing was changed after it).
    Seed 5 control arms were looked at after that look and changed nothing. A fresh seed would be the clean check.
  - Eight ranks per item (`LEARNED_RANKS`); the front end is checked up to L = 7 with noise only.
  - The map and count depend on the Euler step 1/500; the step-size check (1/1000) was not repeated through the front end.
  - The learned arm is lower than the plain path at L = 6 with noise (.650 against .711); cause untested.
- A recency mechanism in storage, if the paper's bow is to be reproduced for the right reason, is not built; the present circuit
  is primacy-only and its bow is a neighbour-swap end effect.
- `working()` misses Figure 15 interval 1 by .08 units over the tolerance.
- The noise protocol and the SD-or-variance reading of .015 are not settled by the indexed text. If it is a variance, P1 fails.
- E_i is not implemented, so its effect is unknown.
- The exploratory runs that set the three departures (16 to 200 lists, seeds 5, 7 and 11 to 17) were not recorded.
- Each departure was checked by removal, not by a grid; other values of the gate exponent, trace gain and floor may work as well.
- The records carry the revision `c3134cc`, to be filled at commit. The first-study records were made from uncommitted code on top
  of d870be9, so their revision line does not identify the code that made them. In `study-printed.txt` of the first study, `NaN`
  in the displacement shares means there were no displacements to take a share of.
- `ListParsePerformanceHarnessTest` is the guard that each measure can fail; the studies are run through `run-performance.sh`
  (`confirm`, then `rest`, one at a time; `gq5` for the learned front end's P4 and P1 to P3 runs).

## The first study (seed 20261209), for the record

1000 lists per cell, `engineered()` (lambda .1) and a lambda 1 run added after the lambda .1 result was read, with the same seed. It
found the same qualitative result as the held-out run: P1 and P3 hold at lambda 1, the printed circuit perseverates, and P4 fails
without rank cells. Its P2(b) bow at lambda 1 (bowed at L = 5, 6, 7) was not reproduced at 300 lists (not bowed at L = 5), the
reason it was not trusted. Those records are in `records/first-study-seed-20261209/`; the lambda .1 omission of the seventh item
and its Figure 15 intervals match the held-out lambda .1 sweep.
