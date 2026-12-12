# LAMINART audit: the production kit port

Scope: the production LAMINART assembly in `src/main/java/com/hellblazer/lamina/cortical/laminart` and the kit
classes it uses (`kernel`, `pathway`, `layer`, `module`), compared term by term with the FP64 reference copy
`src/test/java/com/hellblazer/lamina/cortical/laminart/LaminartEquations.java`. Audited on `develop` at a018a08e's
successor tree, 2026-12-08, with the RDR-097 work uncommitted in the same checkout. Nothing in `src/main` or in the
copy was changed. New tests: `LaminartAuditKitTest` (9 tests, default build, all pass) and `LaminartAuditKitFig4Test`
(slow).

## What exists

A production assembly exists. `LaminartCircuit` builds V1 (eqs 1-21) and V2 (eqs 22-23) from kit parts:
`LaminartFrontEnd` holds the retina (eqs 1-3, computed once per stimulus), the LGN (eq 4, an integrated `Layer23`
population with a `Product` term for [u]+ A), the LGN feedback sums A and B (eqs 6-7) and the simple and complex cells
(eqs 8-12, circuit code run as the `AlgebraicChain`). Layer 6 x and layer 4 y are `EquilibriumLayer`s (K55); m, z
and s are `Layer23` populations, m and s with the additive form e = 0 (K51). `LaminartLattice` is the index
(orientation plane, then row-major) and builds the sparse rows of every spatial kernel. `LaminartKernels` takes the
W+, W- and H kernels as data. Two areas are joined by an `AreaPair` with a `Projection` carrying V12 (two terms read by
V2's x and y) and V21 (one term read by V1's x). The step is K57's staged step.

The kernels the production circuit runs with are built in test code (`LaminartV1ExpressionTest.kernels`,
`LaminartArea2ExpressionTest.kernelsV2`, `LaminartGateRuns.kernels`) by the same `wSet` and the same indexing
`k.at(dr + c, dc + c)` that the copy uses. The W orientation is therefore shared by construction, not checked
independently.

The production class has fixed constants. It cannot express RDR-097's levers on T+ (V1 or V2 scale), V21, V12^4,
lambda, or the reflecting boundary. It can express the H scales, symmetrised W and the kernel draws, because those are
kernel data. Every RDR-097 run is on the copy; none drives `LaminartCircuit`.

## Term by term

Kit term against the copy's equation. "Match" means same sign, same rectification, same gain and same constant;
the only differences are FP32 rounding (constants as float, taps rounded to float, rate divided by 1/delta rather than
multiplied by delta, sums in a different order).

| Population or sum | Equation | Kit (production) | Copy | Verdict |
| --- | --- | --- | --- | --- |
| Retina u+, u- | 1-3 | `retina`: I - G*I, stored [.]+; G sigma 1, radius 4, (dr, dc) source minus target | `conv(input, g1)`, `r(input - blur)`, same G and radius | match |
| LGN v+-, eq 4 | 4-5 | `Layer23`, Shunt(decay 1, ceiling 1, floor 1, timeScale 0.8, e 1); P = [u]+ + [u]+ A (`Linear` + `Product`); Q = B | `-v + (1 - v)[u]+(1 + A) - (1 + v) B`, times delta_v 1.25 | match |
| A | 6 | `planeFromOriented(0, C1)` over x, C1 1.5 | `C1 * (x_0 + x_1)` | match |
| B | 7 | `planeFromOriented(4, C2 G)` over x_pqk, C2 0.075 | `C2 * conv(x_0 + x_1, G)` | match |
| Simple cells R, L | 8-9 | `sum(dPos, on, +1)`, `sum(dNeg, on, -1)`; on = [v+]+ - [v-]+ | `conv(on, [D]+)`, `conv(off, [-D]+)`, off = -on | match |
| D | 10 | sigma2 0.5, offset sigma2/2, theta = pi k / K, x column, y row, radius 3, k = 0..2K-1 | same | match |
| S | 11 | gamma [R + L - abs(R - L)]+, gamma 10 | same | match |
| C | 12 | S_k + S_(k+K) | same | match |
| F | 13 | `Rectified(coef, z, 0.2)`: coef [z - 0.2]+ | `pos(z - 0.2)` | match (NaN differs, below) |
| x_V1 | 14-15 | `EquilibriumLayer` Shunt(1, 1, 0, 1): P / (1 + P), P = 0.5 C + 2 F(z) + att + 1 x_V2 | same, V21 = params.v21 (1) | match |
| f | 16 | `Hill(2, ., u^6 / (1.1^6 + u^6))`, unrectified | `2 w^6 / (1.1^6 + w^6)` | match |
| y_V1 | 17-18 | `EquilibriumLayer` Shunt(1, 1, 1, 1): (P - Q) / (1 + P + Q), P = C + 2.1 x, Q = f(sum W+ m) | same | match |
| m | 19 | `Layer23` Shunt(1, 1, 0, 1/0.01875, e 0): -m + 1.5 x - m f(sum W- m) | same | match |
| z | 20 | `Layer23` Shunt(1, 1, psi 0.5, 1/0.0125, e 1): -z + (1 - z)(1.5 [y]+ + sum H F(z) + 3 att) - (z + 0.5) sum_r T+ s | same, lambda = params.lambda (1.5) | match |
| s | 21 | `Layer23` Shunt(1, 1, 0, 1/2.5, e 0): -s + sum H F(z) + 0.5 att - s sum_r T- s | same | match |
| sum H F(z) | 20-21 | `orientedRows(hr, r == k ? h[k] : 0)`, same orientation only | `conv(F(z)_k, h[k])` | match |
| sum T+ s, sum T- s | 20-21 | radius 0, T[r][k] (r source, k target), V2 T+ times 0.625 | same; V1 T+ times tPlusV1Scale (1), V2 times params (0.625) | match |
| sum W+- m | 17-19 | `orientedRows(wr, W[r][k])`, all r into k | `sum_r conv(m_r, W[r][k])` | match |
| x_V2 | 22 | P / (1 + P), P = 1 F(z_V1) + 2 F(z_V2) + att | same | match |
| y_V2 | 23 | (P - Q) / (1 + P + Q), P = 5 F(z_V1) + 2.1 x_V2, Q = f(sum W+ m_V2) | same, V12^4 = params.v12Y (5) | match |
| attention | p. 25-26 | peak exp(-d^2 / (2 1.5^2)), every orientation plane | same | match |
| step order | K57 | A at t; Euler v, m, z, s; A' = sum W+ m from t + dt; chain C from v(t + dt); x_V2, x_V1, y_V2, y_V1 | same order | match |

No kit term disagrees with the copy on a sign, a rectification, a gain or a constant. The constants list in
`LaminartCircuit` and `LaminartFrontEnd` equals the copy's constants one for one. The kit's FP32 readouts at the
reading in force agree with the copy's to at most 2.4e-5 on every gated stimulus
(`docs/laminart/gates-results/fp32-readout-error.txt`), and the existing expression tests (one step at 1e-5 relative
plus 1e-6 absolute, trajectories at 7.52e-4) pass: `LaminartV1ExpressionTest` 8, `LaminartArea2ExpressionTest` 6,
`LaminartFrontEndTest` 8.

## The four questions

### 1. Sign, rectification, gain, constant

None found (table above). Two semantic differences off the compared path:

- NaN. The copy's rectifier `pos(v) = v > 0 ? v : 0` maps NaN to 0, so a NaN in z never passes through F(z); the
  kit's `Kernels.rectified` propagates it. Test `aNaNIsCaughtByTheKitAndConfinedToOneCellByTheCopy`: with a NaN in V1 z
  at the corner cell, the copy runs 50 steps with that one cell NaN and nothing else; the kit (surefire sets
  `lamina.cortical.rateCheck=true` in pom.xml) throws at the first step, naming the cell.
- `RateGate.none(Source.cur(offset))` multiplies every cell's rate by `1 + 0 * x(cell 0)`. With rateCheck off (any run
  outside surefire, such as the JMH benchmark or a caller of the production class), a non-finite value in a
  population's first cell makes that whole population NaN in one step. The RateGate javadoc states the precondition
  (the source must be finite); it holds for every finite run, so this matters only after a divergence, and only
  for diagnostics that ask where a NaN began.

### 2. Layer 4 W orientation and boundary handling

They agree. `wOrientationIsTheSameCorrelationInKitAndCopy`: a unit of m at one cell gives, in both kit and copy, sum
W+ m at target t equal to the kernel element at (source - target + centre), for both target planes; the convolution
reading (target - source) differs at some target, so the test tells the two apart. Both build the horizontal plane's
kernels by turning the printed vertical files 90 degrees counterclockwise (`LaminartData.Kernel.rot90`).

`boundaryIsZeroPaddingInKitAndCopy`: both treat cells outside the grid as 0. The copy's `reflect` switch (RDR-097 A2)
adds the tap mirrored across the edge; the kit has no reflecting boundary.

The agreement is by construction: the production kernels are built in test code by the copy's own `wSet` and `at`. A
convention error in that reading (the counterclockwise turn, source-minus-target display) would be shared and
invisible to every kit-against-copy test. The W kernels are not point-symmetric: the largest difference between a
printed W file and its 180-degree turn is 0.0094 for W+ and 0.0625 for W- (one bin each), equal to the mirror
differences, so a clockwise turn gives different horizontal kernels. The kernel audit (`notes-kernels.md`) records
the turn sense as unstated in the paper.

### 3. One-cell shift or row/column transpose

None. `kitIsMirrorEquivariantWithSymmetricKernels` runs the kit (V1 and V2, 12 x 21 lattice, random image,
attention off every axis, 2000 steps) on an image and its three mirror images in one batch, with W symmetrised and
H already exactly symmetric. Every state variable of both areas matches its mirror to 1.36e-6 (top-bottom), 1.15e-6
(left-right) and 2.71e-6 (both), against a state scale of 0.66; the same comparison shifted by one row gives 0.83. A
one-cell shift, a transpose, a batch-stride slip or an asymmetric index in the lattice, the ping-pong buffers or the
projections would break this by orders of magnitude. With the printed W kernels the residual is 0.099 top-bottom and
0.060 left-right after t = 200: the kernel asymmetry alone moves the field by that much.

`copyIsMirrorEquivariantWithSymmetricKernels`: the copy, the same way in FP64 with its symmetrised-W switch, matches its
mirror to 1.5e-15. Neither code has an asymmetric operation of its own; what remains is rounding order.

Slab and stage checks: `everyLaminartStateValueHasOneWriter` (every V1 and V2 state value is written by exactly one
layer, except V1's C, which only the chain writes) and `stagedOrderAndPhaseAPrimeAreTheCopys` (equilibrium order
x_V2, x_V1, y_V2, y_V1; phase A' recomputes only the two sums W+ m). `mirrorRunMembersAreIndependent`: batch member 0
equals the same image run alone, bit for bit.

### 4. RDR-097 symptoms on the kit, and the fidelity test

At the printed parameters the kit reproduces the copy's readouts to 2.4e-5, so it reproduces Gap 1 (V1 spread past
the line's end, S1 about 0.21 on Fig 4) and Gap 2 (no attention gradient, G4(a) about -0.015) as they are measured on
the row-averaged readout. That readout cannot show Gap 3, since it averages rows 5 and 6 and a split to either row gives the
same mean.

`LaminartAuditKitFig4Test` (slow; run on chas, lab-m, 2026-12-08) runs the kit, V1 and V2, on Fig 4 (attention 0.02,
from rest, dt 0.1), whose stimulus and attention centre are exactly symmetric top to bottom, with three kernel sets:

| Run | t | S1 | S2 | R1 | R2 | G4(a) | mean row 6 - row 5, V1 | V2 | max abs dz/dt |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| printed W | 4000 | 0.2062 | 0.3095 | 0.1799 | 0.4139 | -0.0150 | +0.1391 | +0.3363 | 8.4e-20 |
| W mirrored top to bottom | 4000 | 0.2062 | 0.3095 | 0.1799 | 0.4139 | -0.0150 | -0.1391 | -0.3363 | 8.5e-20 |
| symmetrised W | 1000 | 0.1144 | 0.2508 | 0.0000 | 0.0000 | +0.0010 | 0.0000 | 0.0000 | 1.9e-3 |
| symmetrised W | 2000 | 0.2519 | 0.4008 | 0.0033 | 0.0033 | -0.0273 | +0.0004 | +0.0019 | 2.2e-4 |
| symmetrised W | 4000 | 0.2517 | 0.4008 | 0.0635 | 0.1118 | -0.0197 | -0.0178 | -0.0620 | 4.0e-4 |
| symmetrised W | 10000 | 0.2523 | 0.4009 | 0.1452 | 0.1385 | -0.0197 | -0.0084 | -0.0746 | 5.5e-4 |
| symmetrised W | 20000 | 0.2523 | 0.4009 | 0.1452 | 0.1624 | -0.0174 | -0.0153 | -0.0862 | 5.7e-4 |
| symmetrised W | 40000 | 0.2522 | 0.4009 | 0.1443 | 0.1509 | -0.0188 | -0.0135 | -0.0805 | 4.8e-5 |

The printed run equals the copy's printed from-rest record (`scores/p0-step0-printed.txt`: S1 0.2062, S2 0.3095,
R1 0.1799, R2 0.4139, G4(a) -0.0150) to four digits, with row 6 high, so the FP32 kit reproduces all three gaps at
the printed parameters. With the W kernels mirrored, the field is the exact mirror: row 5 high, every magnitude the
same. The row that wins is picked by the W kernels' one-bin asymmetry; the kit adds no asymmetry of its own. That
separates two of RDR-097's three explanations for Gap 3 on the printed model: the digitized W forces the side, and
no asymmetric operation of the code does (the copy's equivariance to 1.5e-15 says the same for the copy).

With W symmetrised, the kit holds the rows equal to four digits through t = 1000. Its symmetric phase matches the copy's
symmetrised-W run from rest, which the 1e-7 rate test stopped at t = 3347 with R1 = R2 = 0 (`scores/p2-symw.txt`: S1
0.251847, S2 0.400732). The kit has no convergence stop here and leaves that state on FP32 rounding: R2 0.0033 at
t = 2000, 0.11 at 4000, 0.14 to 0.16 from 10000 on, still moving at t = 40000 (rate 4.8e-5). At t = 40000 it reads
R1 0.1443 and R2 0.1509, against the copy's unperturbed control read at the same time (`scores/p0-step4-unperturbed.txt`:
R1 0.1440, R2 0.1191, rate 6.7e-4). The symmetric state is a
saddle, as the stimuli audit found on the copy (`notes-stimuli.md`, D1), and here independently in FP32 on the
production code. Under symmetric kernels the split is not one row winning: the signed row means stay small (V1
-0.008) while the largest row difference is 0.145, so it is a pattern along the line.

The kit cannot reproduce RDR-097's lever runs on T+, V21, V12^4, lambda or the reflecting boundary; their constants are
fixed in `LaminartCircuit`. A lever RDR-097 adopts needs a kit change (its own K record), and until then the copy and
the production class describe different circuits.

Fidelity test per CLAUDE.md. The circuit-level tests that drive `LaminartCircuit` (`LaminartV1ExpressionTest`,
`LaminartArea2ExpressionTest`) assert agreement with the copy, which CLAUDE.md does not count as a figure match. The
front end has one term-by-term check against the printed eq 4 (`LaminartFrontEndTest.lgnIntegratesEq4TermByTermWithANonzero`,
through `OdeFidelityChecker`), and the kit layer has an analytical-equilibrium test (`EquilibriumPopulationTest`). The
figure comparison (`LaminartGateRuns`, slow, writes kit readouts; `LaminartGateScore` scores them) is a report, and the
gates miss. No passing test asserts a quantitative match of the production circuit to a paper figure or to an
analytical equilibrium of the full circuit. This is the state RDR-095 closed in ("partial"), not a code defect.

`LaminartV2RunawayTest`, which pins the Gap 1 mechanism, drives the copy only.

## CorticalStructureTest and the LAMINART files

The literal-provenance and shunting-form scans walk all of `src/main/.../cortical`, the laminart package included,
and pass. Three of the provenance tags (`C1`, `C2`, `GAMMA` in `LaminartFrontEnd`) say their page was inferred and
not read on the image; they satisfy the pattern but are self-declared as unverified.

The one-writer check (`everyStateValueHasExactlyOneWriter`) and the role check (`oneRoleKernelPerLayerServesBothAreas`)
build `CartwordCircuit` only. LAMINART's slab is not checked by them; `everyLaminartStateValueHasOneWriter` covers it
here. LAMINART uses the `Layer23` role kernel for the LGN, the layer 4 interneurons m and the layer 2/3 z and s, and
`EquilibriumLayer` for layers 6 and 4; the `Layer6` and `Layer4` role kernels are not used. The role names do not
change the arithmetic (the same `Kernels.shuntRate`), so this is a naming observation, not a defect.

## Findings, ranked

Confirmed defects in the kit port: none. Every term matches the copy, and the kit carries no shift, transpose or
asymmetric operation (mirror equivariance to 3e-6).

Suspected defects, low severity:

1. `RateGate.none` reads the population's own first cell, so with rateCheck off one non-finite cell 0 turns a whole
   population NaN in one step. Within the documented precondition; only after a divergence.
2. NaN semantics differ between kit and copy (`Kernels.rectified` propagates, the copy's `pos` returns 0). The copy
   hides a NaN from its neighbours, so a divergence diagnostic made on the copy (its per-cell rate trace) would place
   and size a NaN differently from the kit.

Justified interpretations and gaps:

1. The W orientation, the counterclockwise turn for the horizontal plane and the zero-padded boundary are shared by
   kit and copy by construction; no kit-against-copy test can see an error in them. The turn sense changes the
   horizontal kernels by one bin, and on Fig 4 that one-bin asymmetry is what picks the winning row (the mirrored-W
   run flips it exactly). A clockwise turn is the counterclockwise kernel turned 180 degrees, which reverses its
   top-bottom asymmetry, so it would very likely move Fig 4's high row from 6 to 5 (inferred, not run; the line is
   not left-right symmetric, so the clockwise run is not exactly the mirrored one).
2. Gap 3 on the printed model is set by the digitized W asymmetry, not by an operation of the code; under symmetric
   kernels the row-symmetric state is a saddle that FP32 rounding leaves by t = 4000 (kit) and FP64 rounding by
   t = 40000 (copy).
3. RDR-097 is run on the copy only; the production class cannot express most of its levers.
4. No passing test asserts a figure match of the production circuit (the CLAUDE.md fidelity rule), consistent with
   RDR-095's partial close.
5. The structure test's one-writer and role checks do not cover LAMINART.

## Reproducing

    ./mvnw -q test -Dtest=LaminartAuditKitTest
    lab-remote -c lab-m --fetch target/audit-kit -- ./mvnw -q test -Dtest=LaminartAuditKitFig4Test -Dsurefire.excludedGroups=none

The slow test writes `target/audit-kit/fig4-kit.txt` (the copy of its run is [`logs/fig4-kit.txt`](logs/fig4-kit.txt)) and prints each checkpoint; the symmetrised run continues to
t = 40000.
