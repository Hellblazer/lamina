# RDR-099 Phase 0 records

Records for RDR-099 (list-chunk learning from naive weights on the kit). Design of record:
`docs/rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md`.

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
`g08_gate.out` (exact and first order columns).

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
