# Boundary-gated surface filling-in (lamina-y7q)

Port 2 of `docs/research/art-vision-audit.md`. Package `com.hellblazer.lamina.cortical.fillingin`, on the lightness front end
of lamina-8cv (`docs/lightness/README.md`). Verdict first: the stage is built from the printed equations and its solver tests
pass. Since 2026-12-11 (lamina-zlz) the default boundary is LAMINART's: V2 layer 2/3 of the circuit at `core5-cg4` (the LAMINART
setting with five levers moved off print), input gain 10, output gain 5.6, settle cap t = 10000. With it F1 holds (24 of 24), F2 holds,
F3b holds (17 of 17) and F3a holds (121 of 138, Wilson [0.812, 0.922]); the last section and "2026-12-10, second run" give the
runs. The boundary from the lightness contrast (departure D1) is the explicit option `SurfaceLightness.lightnessContrast`: with it F2, F3a
(127 of 138, Wilson [0.863, 0.955]) and F3b (17 of 17) hold and F1 misses (21 of 24 closed shapes keep their brightness, Wilson lower bound 0.690
against 0.70); these are the numbers of the rerun of 2026-12-12 (section "2026-12-12: rerun") with the boundary strength corrected (D1) and the
conjugate gradient stop corrected (D2). The default is engineered: the setting
moves levers off print, and the two gains were fitted on held-out squares (seeds 9000 to 9003). The sections below up to
"2026-12-10: the boundary from LAMINART" describe the first scored run, made with the lightness-contrast boundary, then the default.

## Tests in plain words

C is the share of the square's contrast that the fill keeps: 1 when a closed wall holds the fill in, lower when it leaks out.

- F1 (stays inside a closed boundary): 24 squares, each with a closed wall. A display passes when C is at least 0.95.
- F2 (leaks through a gap): the same squares with three links of one wall opened. A display passes when C is 0.90 or less, a loss of at least 10 percent.
- F3a (patch lightness): each patch's filled-in lightness is within 0.10 of white of port 1's value (port 1 is the lightness front end, docs/lightness/README.md).
- F3b (order): each pair of patches that port 1 separates by more than 0.05 keeps its order.
- Ablation, nu = 0: the boundary gate switched off, which must make F1 fail. This checks that the test can fail.

A test holds when the 95 percent lower confidence bound on its pass rate is at least 0.70.

## Sources

The printed equations are eqs 4-7 of Fang and Grossberg, "From stereogram to surface: how the brain sees the world in depth",
Spatial Vision 22 (2009), catalog 1.12.437, T3 `knowledge__art-papers` chunks 25cd6e72 and 026bc0a7. They state that the stage follows
Grossberg and Todorovic (1988), Perception & Psychophysics 43:241-277 (DOI 10.3758/BF03207869). The 1988 text, not the 2009 one, was added to T3 on
2026-12-10 (catalog 1.12.469) and the stage was checked against its appendix (pp. 276-277, read from page renders).
The filling-in equation matches A22-A25 term by term: decay M = 1, four-neighbour diffusion, no flux at the image edge, and
the equilibrium solve of A25. The differences are in the gate and its inputs: the constants mu = 1000 and nu = 10000 (G&T 300
and 1 for 40x40) and the half-offset corner sampling of the boundary come from Fang and Grossberg 2009; the 2x2 corner mean,
the half-weight border links and K = 2 orientations (G&T 12) are ours; the input X = M and the anchoring come from Grossberg and
Hong 2006. G&T's boundary Z is feedforward and computed at equilibrium (A11-A21), with no completion, so it has no unsettled
state; ours comes from a LAMINART circuit that must settle. Nothing in the stage's own equations bears on the F3a miss; the
paired drop can only come from the boundary Y. G&T prints no magnitude for Z, so the closed-wall conductance cannot be compared. Grossberg and
Hong (2006), "A neural model of surface perception: lightness, anchoring, and filling-in" (T3 chunks e1306a9e, c868a649), is the
use made of the stage here: M, the multiple-scale output of the lightness front end, is the filling-in input, and the filled-in
activity is anchored. The conductance formula of that paper is an image in T3 and was not read. Hong and Grossberg 2004
reports a retinal diffusion (their eq C2) only as a test of the horizontal-cell network. The lab code `FillingIns.cpp` was
not opened. The page in each `eq N p. PP` tag is a page of the preprint, read from the paper extract (catalog 1.12.437).

## Equations

P marks an equation as printed, E a place where the code is engineered.

| Eq | Content | Class | Status |
|---|---|---|---|
| 4 | phi_z dz/dt = -z + sum_{n(i,j)} (z_pq - z_ij) r_pqij + X_ij | `SurfaceFillIn` | P; the integrators are E (D2) |
| 5 | n(i,j) = the four nearest neighbours | `SurfaceFillIn`, `BoundaryGate` | P |
| 6 | r_pqij = mu / (1 + nu sum_omega sum_k Y_lmk), mu 1000, nu 10000 | `BoundaryGate` | P; the sum over k is taken before the gate (D4) |
| 7 | omega: the two boundary points at the ends of the segment that crosses the link; boundary lattice offset by 0.5 | `BoundaryGate` | P; a point outside the image takes the value of the other point of its pair (E) |
| (input) | X = M, the pooled output of the front end (A18) | `SurfaceLightness` | P in kind (Grossberg and Hong 2006); not checked against the equation |
| (boundary) | Y = (E(d) - E(0)) / (1 - E(0)), E = 1 - A7 of the max neighbour difference d of S | `LightnessBoundary` | E (D1) |
| (anchor) | BHLAW shortcut A27-A31 on F in place of M | `SurfaceLightness`, `BhlawAnchoring` | the front end's printed shortcut; Grossberg and Hong's own anchoring equations were not read (D6) |
| (decay) | phi_z "much smaller than one", no value printed | `FillingInParams` | E, 0.001; it moves only the time scale of `step` |

## Declarations

Declared in the javadoc of `FillingInCapability` before the first scored run, and copied here. The boundary is the interim one;
the input is M; mu and nu are the printed 1000 and 10000. The contrast kept by the fill of a square is
C = (mean F inside - mean F outside) / (mean M inside - mean M outside), the means over the square and over everything else.
Eq 4 summed over a region gives C = 1 for a wall that does not conduct.

| Test | Display | Bar |
|---|---|---|
| F1 filling-in stays inside a closed boundary | 24 squares on 96 x 96, side 24 to 48, surround luminance log-uniform in [0.1, 1], square at 1.5 to 5 times it or divided by it | a display passes iff C >= 0.95; holds iff the 95% Wilson lower bound of the pass proportion is at least 0.70 |
| F2 filling-in leaks through a gap | the same 24 with g = 3 links of the left wall opened | a display passes iff C <= 0.90 (a loss of at least 10%, over ten times the closed wall's 0.8%); Wilson lower bound at least 0.70. Reported: C at g = 0, 1, 3, 6 and whether C falls with g |
| F3a surface lightness matches port 1 | 17 displays of the lightness tests at 200 x 200: 10-patch articulation at 12 seeds, the staircase, Fig 7, three simultaneous-contrast displays; 138 patches | patch lightness (mean over the central half, in units of white) of BHLAW(F) against port 1's anchored lightness: passes iff within 0.10 of white; Wilson lower bound over patches at least 0.70 |
| F3b order | the same displays | a display passes iff every pair of patches that port 1 separates by more than 0.05 of white keeps its order; Wilson lower bound over displays at least 0.70 (16 of 17) |
| ablation | nu = 0 | must fail F1; its F3 is reported |

Two things changed before the first scored run, both told here. A smoke run of 2 squares and 2 articulation seeds found that the
boundary strength 1 - A7 is 3.35e-4 for equal cells (beta_p / lambda_p is 8), which nu = 10000 turns into an eight-fold cut of
every link; a floor f = 0.05 was added, and that smoke run is the only reason for it. The floor had no derivation (it is 1 - A7 at about
beta_p - 3 lambda_p) and cut every difference below 0.05 to nothing. On 2026-12-12 it was replaced by subtracting the one value that is the
defect, E(0) = 1 - A7(0), and rescaling: Y = (E(d) - E(0)) / (1 - E(0)). Equal cells still have Y = 0, a step still reaches 1, and a weak edge
(S differing by 0.054 to 0.065 across the wall) keeps the strength A7 gives it. The recorded results below this paragraph through "Where F3a
misses" are those of the first scored run, with the floor; the rerun with the baseline is in "2026-12-12: rerun". The first F2 bar, C <= 0.5, was dropped
after a probe of the stage on a synthetic square (X = 1 inside, 0 outside, the same wall and gap) gave C(g = 3) of 0.56,
0.74 and 0.82 at sides 24, 36 and 48: the cells' own decay limits what a three-pixel gap passes. The probe did not touch a
display of the harness. The smoke run's F3 numbers were seen and set nothing.

## Results

The first scored run of `FillingInCapabilityTest`, with the floor of 0.05 (superseded by the rerun below, whose report is `capability-run.txt`; reproduce with `lab-remote -c lab-m --fetch
docs/fillingin/capability-run.txt -- ./mvnw test -Dtest=FillingInCapabilityTest -Dsurefire.excludedGroups=none
-Dfillingin.out=docs/fillingin/capability-run.txt`, about 2 minutes on 8 cores). A second run after the assertions were written
gave the same report line for line. The Wilson intervals treat displays, and patches within a display, as independent, so they
are narrower than the sampling warrants.

| Test | Result | Bar | Verdict |
|---|---|---|---|
| F1 stays inside a closed boundary | C at g = 0: mean 0.972 [0.953, 0.992]; 20 of 24 displays at or above 0.95, Wilson [0.641, 0.933] | lower bound at least 0.70 | misses |
| F2 leaks through a gap | C at g = 3: mean 0.708 [0.668, 0.749], at most 0.82 on any display; 24 of 24 at or below 0.90, Wilson [0.862, 1.000]. C at g = 0, 1, 3, 6: 0.972, 0.782, 0.708, 0.652, falling on 24 of 24 displays | lower bound at least 0.70 | holds |
| F3a lightness against port 1 | 122 of 138 patches within 0.10 of white, Wilson [0.820, 0.927]; mean absolute difference 0.053 [0.047, 0.059], largest 0.138 | lower bound at least 0.70 | holds |
| F3b order of patches | 16 of 17 displays keep every ordered pair that port 1 separates by more than 0.05, Wilson [0.730, 0.990] | lower bound at least 0.70 | holds |
| ablation, nu = 0 | F1 0 of 24 (contrast kept 0.104); F3a 31 of 138, F3b 1 of 17 | must fail F1 | fails F1 as declared |

Where F1 misses. The four displays under 0.95 are low-contrast squares: three darker than the surround at ratios 0.52, 0.52
and 0.58 (C 0.938, 0.918, 0.787) and one brighter at 1.54 (C 0.907). Every square at a ratio of 2.4 or more, or at 0.30 or
less, holds C at 0.98 or above. On 8 of the 24 displays the weakest link across the wall has boundary sum under 1 (0.045 to
0.70; the other 16 are 1.5 to 2.0): all four misses are among them, and the other four of the eight pass at 0.964 to 0.985. So the
interim boundary is not closed where S differs across an edge by little more than beta_p = 0.08. That is a property of the
boundary input (D1), not of eq 4 to 7: the stage with a closed wall keeps C at 0.99, as the solver tests and the synthetic probe
show.

Where F3a misses. The 16 patches over 0.10 are at the light end of their displays (for example display 0, port 1 0.880, filled
0.980; display 1, 0.829 and 0.967): port 1 reads the lightest patches at 0.83 to 0.89 of white and the filled-in lightness at
0.96 to 0.99. The filled-in surface has no edge cusp, and BHLAW anchors the blurred maximum at white, so the lightest plateau
reads nearer white than in port 1, where the maximum sits on a cusp (docs/lightness/README.md, "The four unmet L3 claims", the
articulation top patch). The probe of 2026-12-12 tested this reading; its result is under D6 and in the rerun section below.
F3 compares against port 1, not against the paper's data.

## 2026-12-12: rerun with the baseline boundary and the corrected solver

Three changes since the first scored run, each made because an audit found a defect: the boundary strength subtracts E(0) and not a floor of 0.05 (D1,
"Two things changed"), the conjugate gradient stops at a tolerance the float solver can meet (D2), and a gating point off the canvas takes the value of the other
point of its link (D4). The horizontal-cell solver of the lightness stage was also corrected (`docs/lightness/README.md`, D2), which changes S and so every boundary and every
port 1 value here. One run of `FillingInCapabilityTest` with all of them (`capability-run.txt`, about 100 s on 8 cores; runs made before the gate change and before the cap below printed the same figures in every digit shown). The report now ends with a census of the horizontal-cell solves of the run: 41 solves, none short of the tolerance 1e-4 (the front end's step cap was 400 until 2026-12-12 and one lightness display needed 407, so a harness that does not count could have scored an unsettled display; it is now 2000, `docs/lightness/README.md`, D2, and `FillingInCapabilityTest` asserts the count is zero). Of the LAMINART runs below, the F1 and F2 run was rerun on 2026-12-19 at 41f6dac with the cap of 2000 and printed the same LAMINART figures ("Results, one scored run"); its report has no census. The F3 runs were not rerun: they used the cap of 400 and no census. A control run with the floor of 0.05 and the corrected solvers reproduced the recorded F1 20 of 24, F2 24 of 24, F3a 122 of 138 and F3b 16 of 17, so the solver
changes moved nothing and the differences below are the baseline's.

| Test | Floor 0.05 (first run) | Baseline subtraction (rerun) | Verdict |
|---|---|---|---|
| F1 stays inside a closed boundary | C at g = 0 mean 0.972; 20 of 24, Wilson [0.641, 0.933] | C mean 0.981 [0.972, 0.990], least 0.916; 21 of 24, Wilson [0.690, 0.957] | misses (lower bound 0.690 against 0.70) |
| F2 leaks through a gap | 24 of 24, Wilson [0.862, 1.000]; C at g = 0, 1, 3, 6: 0.972, 0.782, 0.708, 0.652 | 24 of 24, Wilson [0.862, 1.000]; C: 0.981, 0.794, 0.722, 0.666, falling on 24 of 24 | holds |
| F3a lightness against port 1 | 122 of 138, Wilson [0.820, 0.927]; mean absolute difference 0.053, largest 0.138 | 127 of 138, Wilson [0.863, 0.955]; mean 0.048 [0.042, 0.053], largest 0.125 | holds |
| F3b order of patches | 16 of 17, Wilson [0.730, 0.990] | 17 of 17, Wilson [0.816, 1.000] | holds |
| ablation, nu = 0 | F1 0 of 24; F3a 31 of 138; F3b 1 of 17 | F1 0 of 24 (contrast kept 0.104); F3a 31 of 138; F3b 1 of 17 | fails F1 as declared |

F1 still misses, by 0.01 on the lower bound. The baseline moved one square over the bar (20 to 21 of 24; square 5006 went from 0.787 to 0.916 and is still under 0.95) and did not
change the count of displays whose weakest wall link has a boundary sum above 1 (16 of 24): the eight low-contrast walls remain weak, because S across them differs by 0.054 to 0.065, only
just below beta_p = 0.08, where 1 - A7 is 0.08 to 0.18 at a point, so a wall link's boundary sum (two points) is 0.16 to 0.36 against 2 for a strong wall; the first run measured
the weakest link's sum at 0.045 to 0.70 on those eight displays. An audit probe on the first run's boundary changed nu and nothing else: nu = 1e5 held F1 on 24 of 24, nu = 1e3
gave 0 of 24, and F2 held at both. That is the scale of Y (D5) and not a result of the stage; it is a probe, not a scored run, and nu stays at the printed 10000.

## Departures from print

D1 (boundary input, E; lifted on 2026-12-10 as an option, and made the default on 2026-12-11, see the last section: `LaminartBoundary` supplies the printed source; the interim input below is the explicit option `SurfaceLightness.lightnessContrast`). The printed boundary is the V2 layer 2/3 output of LAMINART (eq 6's Y), summed over orientation. It
is not used. The kit's `LaminartCircuit` is built and validated on sparse bar displays of 12 x 52 to 20 x 48 cells with two
orientations, and its capability setting meets C1, C2a and C3 but not C2b and C4 (`docs/laminart/capability/README.md`);
nothing in it has been run on a natural 200 x 200 display, and the kit's lattice and the surface lattice are the same grid, so
an adapter would have to average its z over 2 x 2 cells to reach the half-offset boundary lattice of eq 7. Not tried. The interim
input, `LightnessBoundary`, is the lightness stage's own edge signal: 1 - A7 of the largest difference of S across the four
pairs around each corner, with the value at zero difference subtracted so that equal cells have Y = 0 (see "Two things changed"; the first version used a floor of 0.05). A7 is the permeability by which
the horizontal cells already cut the retinal diffusion at an edge, so the surface stage and the retina use one notion of edge, but
it is a contrast edge from S alone: it has no orientation, no completion across a gap and no attention. The hook for the printed
boundary is `SurfaceLightness.boundary()`, a `(rows - 1) x (cols - 1)` array the caller can fill, with `fill(pooled)` taking it as is.

D2 (integrators, E). Eq 4 is stiff (mu 1000 against a decay of 1). `equilibrium()` solves phi_z z' = 0, `(I + L) z = X`, by
Jacobi-preconditioned conjugate gradient; `step(dt)` is one backward-Euler step by the same solver, written for the change of z so that
the solver's relative tolerance applies to eq 4's rate of change and not to `X + (phi/dt) z`, which is 1000 times larger at dt = 1e-3.
Forward Euler (`stepExplicit`) is kept as the reference and is stable only below `stableExplicitStep()`. The solver test checks the equilibrium
against an independent Gauss-Seidel solve of the printed equation, both integrators against the closed-form relaxation of a uniform input, and
a 96 x 96 gated square against a double-precision conjugate gradient solve to 1e-13.

Iterations and the stop rule (corrected 2026-12-12, lamina-184). An earlier version of this section said 240 to 270 iterations; that was
never measured on the production solver. The recorded solver stopped at a relative residual of 1e-6 with a cap of 4000 iterations, and it hit
the cap on every solve (24 of 24 closed squares at 96 x 96, and the 200 x 200 displays): the float residual of this system does not go below about 1e-4 of the right
side (the links reach mu = 1000, so a cell's terms are 1000 times its value and the rounding of their sum is 1e-4 of it), so 1e-6 was never reachable and the
loop ran its 4000 iterations. The answer at the cap was not wrong: against a double-precision solve to 1e-13 the largest error was 0.6e-6 to 1.6e-6 of the largest activity. The tolerance is now 1e-5, which the float
solver reaches in 692 to 916 iterations on squares 5000, 5006 and 5016, Fig 7 and the seed 3004 articulation display, with an error against the double solve of 1.3e-6 to 2.9e-6 of the largest activity (tolerances 1e-4 and 1e-3 give 1e-5 to 3e-5 and 1e-4 to 3e-4; `SurfaceFillInProbe`, output `cg-solver-probe.txt`). The cap of 4000 stays as a guard. Three tests hold it:
`SurfaceFillInTest.theSolveStopsBeforeTheCapAndMatchesADoublePrecisionSolve` (a synthetic gated square), `theSolveOnCapabilitySquaresStopsBeforeTheCapAndMatchesADoublePrecisionSolve` (squares 5000, 5006 and 5016 with the lightness-contrast boundary: fails at half the cap or at an error of 4e-6),
and `halvingTheSpacingCutsTheErrorAgainstTheContinuumStepByFour` (a step on a two-row strip against 1 - 0.5 exp(-x / lambda), lambda^2 = mu: the error falls by 3.65 and then 3.84 as the spacing halves twice, toward the stencil's four,
at errors 3.3e-3, 9.0e-4 and 2.3e-4, so the discretization, not the solver, is what the number measures). The scored LAMINART runs below used the old stop: their solves ran to the cap, and the answer differs from the new one
by under 4e-6 of the largest activity, far under any bar of F1 to F3 (C at 0.95, patches at 0.10 of white). The F3 runs were not rerun, because one F3 display takes up to 2.2 hours; the F1 and F2 run was rerun on 2026-12-19 with the new stop.

D3 (channels, E). One non-negative channel. The ON and OFF cells of the cited model with their opponent interaction, the left
and right eyes and the depth planes are not built; M is non-negative by A18.

D4 (boundary sum, E). Eq 6 sums Y over the orientations k. The class takes the boundary already summed, one plane. A gating
point outside the image takes the value of the other gating point of its link (corrected 2026-12-12: it was taken as zero, which gave the end
links of a wall that reaches the canvas edge a conductance of 0.1 against 0.05 inside it at Y = 1; `BoundaryGateTest` checks the end links now).
The lightness-contrast run, the solver probe and the anchoring probe were rerun with the corrected gate and printed the same figures; the LAMINART runs of the sections below
were made with the zero (the kernel audit puts the difference at about 1% of the conductance on the simultaneous display). The F3 runs were not rerun; the F1 and F2 run was rerun on 2026-12-19 with the corrected gate.

D5 (scale of Y, E). The values mu = 1000 and nu = 10000 are printed for a boundary signal whose scale this build does not
know. Y here is in [0, 1]; at Y = 1 on both ends of a link, r = 1000 / 20001 = 0.05, against 1000 with no boundary. The F1
and F2 numbers depend on that scale and on the decay of 1, which limits what a gap passes (the g = 3 probe at side 48 gave
C = 0.82).

D6 (anchoring, E). The filled-in activity is anchored with the front end's printed shortcut (A27-A31). Grossberg and Hong's
BHCAW equations (their A45-A53) were not read, and their filling-in conductance (an image in T3) was not either.

The F3a light-end excess is made by this anchoring, not by the fill (`FillingInAnchoringProbe`, output `f3-anchoring-probe.txt`; rerun 2026-12-12 with the baseline boundary
and the corrected solver). The probe anchors port 1's pooled M and the filled-in F with the same A27-A31 and swaps one ingredient at a time. In all 17 displays the anchored lightness of the
lightest patch is 0.829 to 0.936 of white in port 1 and 0.951 to 0.998 filled; the ratio of the lightest patch's interior mean to the blurred maximum is 0.82 to 0.93 for M and 0.95 to 1.00 for F. The
blurred maximum of M sits 3 pixels inside an edge of the lightest patch (the cusp of `docs/lightness/README.md`, "The four unmet L3 claims"), and that of F 4 pixels inside it, where F has no
cusp to stand on: its plateau is flat, so BHLAW, which sets the blurred maximum to white, sets the whole plateau near white. The 11 patches over 0.10 (of 138) are all among the 84 light ones (port 1 above 0.40);
none of the 54 dark ones is over. On the 13 light patches of displays 0 and 1 the filled value exceeds port 1's by 0.069 of white on average; giving M the gain and normalizing maximum of F accounts for 0.051 of it,
giving F those of M for 0.016 (the two do not add exactly), so about three quarters of the excess is the normalization and one quarter is the difference between M and F themselves. This is the reading the first run only
suspected, now tested: it is a property of anchoring a smooth plateau against a cusped one, so F3 against port 1 cannot be made exact by any boundary. The probe's self-check (anchor(M) against port 1, anchor(F) against the
stage's own lightness) agrees to 6e-8.

D7 (displays, E). The F3 displays are the geometry of `LightnessStimuli`, copied into `FillingInStimuli` because that class is
package private to the lightness tests; they are this harness's reading of the paper's displays (D5 of the lightness README).
The F1 and F2 squares, the 3-pixel gap and the bars are this build's.

D8 (pages, E). The pages in the `eq N p. PP` tags are preprint pages, not journal pages; the equation numbers are Fang and Grossberg's.

## Tests

Solver tests drive the production classes: `BoundaryGateTest` (5: the coefficients of a 3 x 3 surface by hand, eq 7 transcribed
in half-integer coordinates against the gate from both ends, a wall that touches the canvas edge against an interior one, no boundary, zero allocation), `SurfaceFillInTest` (9: the four-cell
cycle by hand, the equilibrium against Gauss-Seidel, the closed-form relaxation in both integrators, both integrators reaching
the equilibrium and the explicit step diverging past its bound, a wall that holds each side at its input and conserves its sum,
zero allocation, the double-precision solve on a synthetic square and on three capability squares, the grid refinement), `LightnessBoundaryTest` (3: hand values of 1 - A7 less its value at zero, the corner geometry, zero allocation),
`SurfaceLightnessTest` (2: the boundary falls on the step and the balance of eq 4 over each side holds, anchoring puts the blurred
maximum at white; zero allocation) - 19 in all. `FillingInCapabilityTest` (1, tag `slow`, excluded from the default run) is the
scored gate: it asserts F2, F3a, F3b and the ablation, and leaves F1 unasserted. `CorticalStructureTest` passes with the new
package (5 of 5).

## 2026-12-10: the boundary from LAMINART (core5-cg4)

Declared before any LAMINART display of the scored set was run. The numbers of the two scale choices come from held-out
displays (seeds 9000 to 9003, not in 5000 to 5023), told below.

### The printed boundary

Fang and Grossberg (2009), T3 `knowledge__art-papers`: the gating coefficients of eq 6 are set "by the boundary signals Y_ijkd"
(chunk 026bc0a7, eq 6 and the text under eq 5), summed over orientation k in eq 6, and eq 7 puts the boundary lattice half a
cell off the surface lattice (chunk 397b53d2). Where the signals come from is in two places. Chunk 5313b86b: completed V2
boundaries "form compartments in V2 thin stripes within which filling-in ... occurs", and closed boundaries "can contain the
filling-in process". The 2012 spiking version of the same stage (chunk 32e3bac5) says the gating cells "respond to the boundary
signals from V2 layer 2/3". The cells are the layer 2/3 bipole cells of eq 34 (chunk 80855c7f). So Y is the output of V2 layer
2/3, summed over orientation, which is the signal the kit's `LaminartCircuit` has as F(z) of area 2, F = [z - Gamma]+ (R&G eq 13).
The paper's Matlab code reads the half-pixel boundary indexes as integers by subtracting (0.5, 0.5) (chunk 397b53d2); nothing
printed says how its boundary signal is scaled against mu = 1000 and nu = 10000, so the scale is engineered here (D5 stays open).

### The wiring

`LaminartBoundary` (package `fillingin`, additive) drives a `LaminartCircuit` (V1 and V2, batch 1, two orientations, built by the
caller from `Options` of `core5-cg4`: wp 0.5254, cg 4, lam 0.9897, tp1 0.7801, gam 0.2582, the rest at print) to rest on one image
and reads Y. `SurfaceLightness.computeBoundary(LaminartBoundary, image)` and `process(frontEnd, source, input)` put it in the
`boundary()` array; the existing `computeBoundary(float[])` (D1) and `process(frontEnd)` are unchanged and remain the default.
Engineered steps, each one of them:

| Step | Choice |
|---|---|
| L1 input | The front end's S (`retinal()`) times an input gain g_in. S is the signal D1 read, so only the boundary operator differs between the two arms. LAMINART has no luminance adaptation of its own: the scenes it was validated on are lines of strength 0.08 to 0.30 on a blank field. S for the squares has an edge step of 0.054 to 0.127 whatever the luminance, so one global gain suffices. |
| L2 grid | The kit lattice is the surface grid itself (96 x 96 for F1 and F2, 200 x 200 for F3), two orientations (0 and 90 degrees, the lattice of the capability runs). No resampling of the input. |
| L3 output | F = [z_V2 - Gamma]+ with the circuit's own Gamma (0.2582), summed over the two orientations. |
| L4 half lattice | Y at corner (a, b) is the mean of F over the four cells around it, which puts the kit's lattice on eq 7's half-offset lattice. |
| L5 output gain | Y = g_out times that mean. The scale of the paper's Y against nu = 10000 is not printed. |
| L6 settle | The circuit is zeroed and stepped at dt 0.1 until the largest per-step |dz|/dt over both areas is at most 1e-5 (at least five steps), or t = 2500: the stop rule of `LaminartCapabilityKit.drive`. A display that hits the cap is reported as not converged. |
| L7 gap | F2 opens the g links over the width of the wall (boundary columns c0-4 to c0+2 on the rows of the gap) in place of the single column of the first run, because the LAMINART wall is two cells thick (three boundary columns). For D1 the two operators give the same boundary; the report's D1 arm must reproduce `capability-run.txt` (C 0.972 at g = 0, 20 of 24). |

The two gains were set on four held-out squares (seeds 9000 to 9003, `LaminartBoundaryProbe`; ratios 0.30, 2.37, 0.52, 4.58, sides
24, 25, 48, 24), never on a scored seed. The V2 output across the wall:

| g_in | what the four squares do |
|---|---|
| 2 | no wall on any (F peak 0.05 to 0.19, nothing along a side) |
| 3 | a wall on 2 of 4 (the weak squares, ratios 0.30 and 0.52, form none; one did not settle by t = 2500) |
| 4 | a wall on 3 of 4 (ratio 0.52, side 48: corners only, not settled by t = 2500) |
| 6 | a closed two-cell wall on all four; F 0.16 to 0.18 per cell, nothing within the square or beyond 6 cells |
| 10 | the same on all four, F 0.15 to 0.18 |
| 16 | walls break on two of the four (a cell of the right wall at zero, weakest link 0.14); settle times of 1700 |

So the wall of a closed square needs an input above 4 to 6 and is bistable at the weak end (a LAMINART property, the
nucleation of a bipole group). g_in is 10: both 6 and 10 close all four, and 10 is the one farther from the weak-edge cliff, which is
the failure F1 is about. Across g_in = 6 to 16 the wall's F barely moves, because the LGN of the kit saturates. For g_out the
weakest crossing link of a held-out square had boundary sum 0.272, 0.262, 0.285 and 0.252 at g_out = 1 (g_in = 10), median 0.267. D1's well-closed
squares had 1.5 to 2.0 (README, "Where F1 misses"); g_out is 1.5 / 0.267 = 5.6, so that a typical wall's weakest link sits where D1's
closed walls sat. Raw output: `docs/fillingin/laminart-calibration.txt`.

Run time is the cost of this stage: the circuit settles in t of 700 to 2100 at dt 0.1 (7000 to 21000 steps), 700 to 1600 s on
a shared 8-core host with 12 displays in flight at 96 x 96, and 4.3 times the cells at 200 x 200 (1.4 GB per circuit).

### The bar

Unchanged. Same stimuli (squares of seeds 5000 to 5023, the 17 anchoring displays with 12 articulation seeds), same thresholds, same
rules, in the same run as the D1 arm so the two are paired:

| Test | Bar |
|---|---|
| F1 | a display passes iff C >= 0.95 at g = 0; holds iff the 95% Wilson lower bound of the pass proportion is at least 0.70 |
| F2 | a display passes iff C(g = 3) <= 0.90; holds iff the Wilson lower bound is at least 0.70. Reported: C at g = 0, 1, 3, 6 |
| F3a | a patch passes iff the filled-in lightness is within 0.10 of white of port 1's; holds iff the Wilson lower bound over patches is at least 0.70 |
| F3b | a display passes iff every pair port 1 separates by more than 0.05 keeps its order; holds iff the Wilson lower bound over displays is at least 0.70 |

The ablation (nu = 0) does not read the boundary and is not rerun. One scored run, no second pass. A display that does not settle
by t = 2500 is scored on the state it reached and listed. Reproduce with `lab-remote -c lab-l --wait 120 -- bash docs/fillingin/run-lam.sh score12 10 5.6
16 docs/fillingin/laminart-run-score12.txt` (and `score3` with `HEAP=40g` and 17 threads); the calibration is `docs/fillingin/run-probe.sh`.

### Results, one scored run (2026-12-10)

`laminart-run-score12.txt` (F1, F2) and `laminart-run-score3.txt` (F3), both from `FillingInLaminartCapability` with g_in 10 and g_out 5.6,
one run of each, on chas (`lab-l`). The D1 arm of the same run reproduces the first run line for line (C 0.972, 0.782, 0.708, 0.652; F1
20 of 24; F3a 122 of 138; F3b 16 of 17), so the paired comparison is on identical stimuli and the new gap operator changes nothing for D1.
The diagnosis before the run is `laminart-diagnosis.txt`.

`laminart-run-score12.txt` is now the report of a rerun of 2026-12-19 at 41f6dac, with the solver and gate corrections made since (one run, hellmini, `lab-mac-m`, 8 threads);
the report of 2026-12-10 is the file at 254d774. In the rerun every LAMINART figure of the F1 and F2 rows below is unchanged in the digits the report prints: F1 24 of 24, C at g = 0 mean 0.9910 and least 0.9883,
F2 24 of 24, largest C at g = 3 0.847. The D1 arm of the rerun differs from the table's D1 column, which is the run of 2026-12-10: F1 21 of 24, Wilson [0.690, 0.957], and C at g = 0, 1, 3, 6 of 0.981, 0.791, 0.718, 0.662.
At g = 0 that matches `capability-run.txt`; at g = 1, 3 and 6 it is below `capability-run.txt` in the third decimal (0.791 against 0.794 at g = 1), and the cause was not looked for.
The harness makes no assertion and has no arm with the gate removed. `laminart-run-score3.txt` (F3) was not rerun.

| Test | D1 | LAMINART core5-cg4 | Verdict with LAMINART |
|---|---|---|---|
| F1 closed boundary, C >= 0.95 at g = 0 | 20/24, Wilson [0.641, 0.933]; C mean 0.972 [0.953, 0.992] | 24/24, Wilson [0.862, 1.000]; C mean 0.991 [0.990, 0.992], least 0.988 | holds (D1 missed) |
| F2 leak through a gap, C(g = 3) <= 0.90 | 24/24, [0.862, 1.000]; C mean 0.708 [0.668, 0.749] | 24/24, [0.862, 1.000]; C mean 0.765 [0.734, 0.797], largest 0.847 | holds |
| F2 report, C at g = 0, 1, 3, 6 | 0.972, 0.782, 0.708, 0.652, falls on 24/24 | 0.991, 0.851, 0.765, 0.702, falls on 24/24 | |
| F3a patch within 0.10 of white of port 1 | 122/138, [0.820, 0.927]; mean difference 0.053 [0.047, 0.059] | 105/138, [0.683, 0.824]; mean difference 0.077 [0.069, 0.085], largest 0.381 | misses (108 of 138 would have held) |
| F3b order of pairs | 16/17, [0.730, 0.990] | 16/17, [0.730, 0.990] | holds |

F1. All four displays that D1 missed (seeds 5002, 5006, 5016, 5023; D1 C 0.938, 0.787, 0.907, 0.918) now keep C of 0.989 to 0.991. The
cause is the strength of the wall at the weak link. D1's weakest crossing link had boundary sum 0.045 to 0.206 on those four (its
edge signal is 0.025 to 0.107 at the corner, against 1.5 to 2.0 on the displays it closes), because a low-contrast edge sits at the foot
of A7's sigmoid. LAMINART's wall is two cells thick, three boundary columns, with Y of 0.91 to 1.02 on the middle column and 0.46 to 0.51 on each side (peak 1.04 to
1.07 over the 24 displays), and the weakest link is 1.4 to 1.6 on every one of the 24 squares, contrast-ratio independent (0.24 to 4.6), because the
LGN of the kit saturates and the bipole group either forms and holds or does not form (the g_in = 2 to 4 rows of the calibration). The
four squares D1 missed have the lowest S steps of the 24 (0.054 to 0.061), and the held-out calibration shows the failure mode that would
return them: below g_in of 6 a weak square forms no wall. That is a cliff in the input gain, and g_in was set on held-out squares, so the F1 result holds
at the gain declared and says nothing about 4, where one of four held-out squares failed.

F2. Both arms open the same links by the same operator and both leak, LAMINART less (C 0.765 against 0.708 at g = 3): its wall is two
cells thick, so a gap of three links leaves more of the wall's flanks in place.

F3a. 33 of 138 patches are over 0.10 from port 1 against 16 for D1; every one of the 33 is lighter than port 1's (an overshoot),
and 31 are on the 13 displays that did not settle (see below). The 4 displays that settled (Fig 7 and the three simultaneous-contrast
displays, 8 patches) give the same F3a count as D1 (6 of 8 in both; the two misses are the lightest patch of each simultaneous display, the cusp
account of F3a above). Two displays carry 17 of the 33: display 7 (9 patches over; the patch that port 1 reads at 0.169
comes out at 0.549, against 0.157 for D1, and that is the one order failure of LAMINART in F3b) and display 1 (8 over: eight of its ten
patches are 0.10 to 0.20 above port 1). Display 11 (6) and display 4 (4) follow; D1 fails the order of display 4. The overshoots are spread
over mid and light patches, and one dark patch is pulled up by 0.38. The run keeps only patch lightnesses, not the boundary of those
displays, so it does not say whether this is walls still open at the cap or the anchoring reacting to a lowered maximum; neither was tested.

Settling. Every one of the 24 squares settled (t 713 to 987 at dt 0.1, 7000 to 10000 steps). On the 200 x 200 displays 13 of 17 hit the cap
of t = 2500: all 12 articulation displays and the staircase; Fig 7 settled at 736 and the three simultaneous-contrast displays at 896
to 1000. The declared rule scored those 13 on the state they had. This run does not say whether a longer run would close the walls
that are open at t = 2500 or whether those are a slow drift, and F3a was not rerun with a larger cap, because the cap is part of the
declaration and one run was the plan. 

Cost. A LAMINART settle is 7000 to 25000 steps of a circuit that is 0.14 s per step at 200 x 200 on the 16 cores
of the laptop (measured on a loaded machine; a 96 x 96 settle of 10500 steps took 307 s). The F1 and F2 run (24 settles at 96 x 96, 16 threads) took
about 20 minutes on `lab-l` after a 14-minute queue; the F3 run
(17 settles at 200 x 200, 17 threads, 42 GB resident with `-Xmx40g`) took 2 hours 18 minutes. The D1 stage is a single conjugate-gradient solve, under a second.

### Departures from print, added 2026-12-10

D9 (boundary scale, E). Input gain 10, output gain 5.6, the 2 x 2 mean, the rectification at the circuit's Gamma, the settle rule and the
wall-width gap (L1 to L7 above). None is printed. The two gains were set on held-out displays from rules fixed before the scored run;
a different g_in near 6 to 10 is expected to change little, and 4 or 16 is known to change a lot.

D10 (setting). `core5-cg4` is the LAMINART setting that meets C1, C2a, C3 and C4; it does not meet C2b (`docs/laminart/capability/README.md`),
and its V2 output along a long strong line is not uniform: in a scratch probe (not kept in a file) a 24-cell horizontal line of strength 0.3 on
the 12 x 52 lattice gave V2 output 0.39 near its ends and 0.05 to 0.15 in the middle, where a line of 0.12 is flat at 0.43. The squares did not
show it: the weakest crossing link, a minimum over every link of the wall, is 1.4 to 1.6 on all 24.

### Tests (2026-12-10)

`LaminartBoundaryTest` (2: the read by hand, a line settling to a boundary on it and none far from it) joins the 15 solver tests of the first
run. `FillingInLaminartCapability` is a harness with a `main`, not a JUnit test; `LaminartBoundaryProbe` is the held-out calibration.
`LaminartKitSetting` (test source of package `laminart`) is the public door to the capability kit circuit. The default `SurfaceLightness`
path is untouched: the fillingin tests, the lightness tests and `CorticalStructureTest` pass (counts in the lamina-y7q hand-back).

## 2026-12-10, second run: F3 at the LAMINART boundary with the settle cap raised to t = 10000

A change to a declared criterion, made after the first result (254d774) and recorded as such. In the first run 13 of the 17 F3 displays
hit the cap of t = 2500 and were scored on the state they had; F3a missed (105 of 138, Wilson lower bound 0.683) with 31 of the 33
over-0.10 patches on those 13. The owner approved one rerun of F3 with a longer cap. Declared before the run:

- The settle rule is unchanged: dt 0.1, largest per-step |dz|/dt at most 1e-5, at least five steps. The cap goes from t = 2500 to t = 10000.
- Same code, same 17 displays (12 articulation seeds, the staircase, Fig 7, three simultaneous-contrast displays), same patches (central
  half), same thresholds (F3a: within 0.10 of white, Wilson lower bound at least 0.70; F3b: order of pairs separated by more than 0.05,
  Wilson lower bound at least 0.70), same gains (g_in 10, g_out 5.6). All 17 are rerun, so F3b's order and the four displays that settled
  are checked under the same code. F1 and F2 are not rerun: every one of their 24 squares settled before t = 1000.
- Both caps are reported. Each display is run once and read at t = 2500 (or earlier, if it settled) and at its end; the t = 2500 reading is the
  declared verdict of the first run restated, beside the t = 10000 verdict, and the first run's file (`laminart-run-score3.txt`) stays
  on record. The two should agree on the t = 2500 reading if the run is deterministic; the report says whether they do.
- A display that has not settled at t = 10000 is reported as unsettled with its last rate, and scored on that state. The cap is not raised again.
- Recorded per display: the time at which it stopped and the last largest rate, at both readings; the patch lightnesses at both; the
  weakest crossing link on each side of every patch at both (the F1 diagnosis measure, per side), with its row or column; and the
  boundary lattice at both readings (`laminart-f3-boundary/display-NN-t2500.bin.gz` and `display-NN-end.bin.gz`: gzipped big-endian float32,
  199 x 199, row-major, after the g_out scaling). `FillingInLaminartCapability` mode `score3long` (`-Dfillingin.cap=10000`).
- Reproduce with `lab-remote -c lab-l --wait 120 --fetch docs/fillingin/laminart-run-score3-cap10000.txt --fetch docs/fillingin/laminart-f3-boundary
  -- env HEAP=40g JAVA_OPTS="-Dfillingin.cap=10000 -Dfillingin.boundaryDir=docs/fillingin/laminart-f3-boundary" bash docs/fillingin/run-lam.sh score3long 10 5.6 17 docs/fillingin/laminart-run-score3-cap10000.txt`.
- The first launch of this run (14:44 to about 15:55) was killed externally by another session's `pkill -f` at t of roughly 750 on the
  displays still running, before it wrote its report; no scored output exists from it. What it left in the log: 17 progress lines at
  t = 500 (largest rate 1e-3 to 1.5e-3 on every display, all unsettled) and Fig 7 settling at t = 736.0 with rate 9.98e-6, the same time as
  the first run. It is relaunched once, unchanged (same code, gains, cap and checkpoint); it is not a second scored attempt.

### Result of the second run (declared above)

Raw report: `laminart-run-score3-cap10000.txt`; boundary lattices: `laminart-f3-boundary/` (gzipped big-endian float32, 199 x 199). One run, chas lab-l,
17 threads, `-Xmx40g`, started 16:03 and ended 23:17 (7 h 14 min; the killed first launch had run 1 h 50 min). The t = 2500 reading reproduces
the first run exactly: F3a 105 of 138, F3b 16 of 17, display 7 patch 6 at 0.549.

| | D1 | LAMINART, t = 2500 | LAMINART, cap t = 10000 |
|---|---|---|---|
| F3a, patches within 0.10 of port 1 | 122/138, [0.820, 0.927], holds | 105/138, [0.683, 0.824], misses | 121/138, [0.812, 0.922], holds |
| F3b, order kept | 16/17, [0.730, 0.990], holds | 16/17, [0.730, 0.990], holds | 17/17, [0.816, 1.000], holds |
| displays settled | | 4 of 17 | 15 of 17 |

Settle times (rate rule 1e-5): display 13 (Fig 7) 736; simultaneous 15, 14, 16 at 896, 909, 1000; articulation seeds 8, 3, 10 at 2920, 2917, 3006;
2, 5, staircase (12), 1, 4, 0 at 3718, 3787, 3841, 3939, 4099, 4455; 6 at 7433; 9 at 8218. Not settled at t = 10000: display 7, last rate 1.79e-5
(falling, 5.7e-5 at 8500 and 2.0e-5 at 9500), and display 11, last rate 8.9e-4 (no decay over the run; its lightness moved by at most 0.05 per patch
between 2500 and 10000, with order unchanged). Both are scored on the state they have; the cap is not raised again.

What the extra time did. Largest change of any patch between t = 2500 and the end: 0.00 on displays 0, 3, 8, 10 (and on the four that had settled
before 2500), 0.004 to 0.069 on displays 1, 2, 4, 5, 6, 9, 11, 12, and 0.35 on display 7. The change that matters is display 7: patch 6 goes from 0.549 to
0.199 (port 1 0.169, D1 0.157), eight of the other nine fall 0.06 to 0.14 with it and patch 7 rises 0.15 (0.817 to 0.966, port 1 0.897); the 9 patches over 0.10 from port 1 at 2500 on that display
are 0 at the end (largest difference 0.077).
In the boundary lattice of display 7, the wall between patches 6 and 7 is absent along its whole length at t = 2500 (64 of 64 central links
below 0.2, weakest 0.00) and present at the end (weakest 0.87). The wall above patch 6 (against patch 1) has a 16-link gap
at both readings, and patch 6 is still within 0.04 of port 1: the closed side matters, the gap above does not. The earlier 0.549 was patch 6 filling
in with its light neighbour, patch 7 (0.90 ratio). A wall that is open at 2500 and closes by itself later is why the first run was a statement
about a cap and not about the model.

The 17 patches still over 0.10 from port 1 at the cap (all lighter than port 1, as D1's misses are): display 1 six (patches 2, 3, 6, 7, 8, 9), display 11 four
(0, 2, 3, 4), and one each on displays 3, 4, 6, 9, 10, 14, 16. On display 1 all ten patch walls are closed at both readings (weakest
central link 0.69 or more; one gap of 5 links at 2500, patches 1|2, closes), so these are not leaks. They are the same over-brightening
as D1's light-end misses: all six patches with port 1 above 0.40 sit 0.11 to 0.19 above it.
On the staircase (display 12) walls 0|1 and 1|2, the two lowest-contrast steps (rho 0.030, 0.044, 0.064), are absent at both readings (154 of 154 central
links below 0.2), so patches 0 to 2 fill together and read 0.163, 0.169, 0.176 against port 1 0.120, 0.155, 0.197; the other steps are closed
(weakest shared-side link 0.74 or more). Staircase patches stay within 0.10 of port 1 anyway, so F3a does not see it. Side minima were taken over central links with
8 cells trimmed at each end (3 on the staircase, whose patches are 16 wide); the per-patch numbers in the report take the whole side, corners
included, and read 0.00 wherever a corner of four tiles is open.

Verdict: under the cap declared here (t = 10000, the longest simulated run before a display is scored) F3a holds (121 of 138, lower bound 0.812 against 0.70) and F3b holds (17 of 17). The t = 2500 verdict of the first
run (F3a misses) stays on record as declared; its cause was the cap, with display 7's patch 6 as the one wall that was open at the cap and closed later.
The LAMINART boundary is at D1's F3a level (121 against 122) and a little better on order (17 against 16).

## 2026-12-11: the LAMINART boundary is the default (lamina-zlz)

The owner chose it. `new SurfaceLightness(lp, fp, rows, cols)` now takes its boundary from LAMINART: the `core5-cg4` kit circuit
(`LaminartCore5Cg4`, new in main; wp 0.5254, cg 4, lam 0.9897, tp1 0.7801, gam 0.2582), the front end's S times the input gain 10
(`LaminartBoundary.INPUT_GAIN`), the output gain 5.6 (`OUTPUT_GAIN`) and the settle cap t = 10000 (`CAP_T`), the setting, gain set and cap
of the second F3 run above, which also covers the F1 and F2 squares (all 24 settled before t = 1000, so their cap does not matter).
`SurfaceLightness.process(frontEnd)` and `computeBoundary(S)` run that boundary; `SurfaceLightness.lightnessContrast(lp, fp, rows, cols)`
builds the stage with the lightness contrast instead. The explicit forms `computeBoundary(source, image)` and `process(frontEnd, source,
input)` are unchanged and apply no input gain.

The default is engineered, not printed (D9, D10 above): the setting moves levers off print, the gains were fitted on held-out
squares, and the 2 x 2 mean, the rectification and the settle rule are this build's. Eq 6's Y is the printed source; its scale is not.

The kernel data of the circuit (eight files under `kernels/`) moved from the test resources to the main resources of package `laminart`,
so that the library can build the circuit; `LaminartData` and the capability tests read them from the same classpath path as before.
`LaminartCore5Cg4` reads the bin-centre values itself. This is not a new scored run: the claim that the default is the recorded
configuration rests on two pins, which compare the library circuit with the capability harness's circuit of the same spec bit for bit
(`LaminartCore5Cg4Test`, 14 x 18 lattice, 1500 steps, both areas non-zero) and the default stage's boundary with the harness
`LaminartBoundary` built from literal gains 10, 5.6 and cap 10000 (`DefaultBoundaryTest`, 12 x 14 two-level display, settled).
Nothing was run at 96 x 96 or 200 x 200 through the new constructor beyond the cost run below.

Tests that assumed the old default now name the option: `SurfaceLightnessTest` (2), `FillingInCapability` (the first scored run's
gated and ungated stages) and `FillingInLaminartCapability` (its D1 arm). None was loosened. `DefaultBoundaryTest` (3) pins the default.
The fillingin package has 20 default tests (`DefaultBoundaryTest` 3, `LaminartBoundaryTest` 2, `SurfaceLightnessTest` 2, `SurfaceFillInTest` 6,
`BoundaryGateTest` 4, `LightnessBoundaryTest` 3), and `LaminartCore5Cg4Test` (2) and `CorticalStructureTest` (5) pass. The default build
(`./mvnw clean install` on qwent, `lab-m`): 2022 tests, 0 failures, 10 skipped. `FillingInCapabilityTest` (slow) passes with the
lightness-contrast stages (73.9 s), so the D1 verdict above is unchanged.

### Cost per display

One display, one thread, wall clock of `SurfaceLightness.process` after the front end, on `lab-m` (8 cores) through
`DefaultBoundaryCost` (`docs/fillingin/run-cost.sh`; output `cost-run.txt`):

| Display | Lightness contrast | LAMINART default |
|---|---|---|
| 96 x 96 square, seed 5000 (F1, F2 size) | 0.11 s | 129 s: settled at t 713.3 (7133 steps, 0.018 s per step) |
| 200 x 200 Fig 7 (F3 size) | 0.47 s | 581 s: settled at t 736.0 (7360 steps, 0.079 s per step) |

The LAMINART cost is the steps to settle times the cost of a step: 0.018 s at 96 x 96 and 0.079 s at 200 x 200 on this host. With the
settle times of the scored runs, a 96 x 96 square (t 713 to 987) takes 2 to 3 minutes. A 200 x 200 display takes 10 to 13 minutes if it settles by
t 1000 (Fig 7 and the simultaneous-contrast displays), 38 to 59 minutes at t 2900 to 4500 (most articulation seeds), 98 to 108 minutes
at t 7433 and 8218, and 2.2 hours (100000 steps) when it reaches the cap, as two of the 17 did. The lightness contrast is one conjugate-gradient
solve: 1100 times cheaper at 96 x 96 and 1200 times at 200 x 200. The circuit also holds 1.4 GB per stage at 200 x 200, so a parallel run
needs one per thread. The settle times of the two displays equal the recorded ones (Fig 7 at t 736.0, last rate 9.98e-6, as in the second
run), which agrees with the default being the recorded configuration; it does not check the scored numbers. The host was shared with
other jobs, so the seconds are indicative.

## 2026-12-12: canvas edge and the settle stop (audit)

The LAMINART retina is clipped at the canvas edge (zero padding, not renormalised). Its mass is 1.00 in the interior, 0.70 on the border row and 0.49 at a corner, and a uniform field of 1 gives u+ 0.300 on the border row, 0.059 on row 1 and 0.005 on row 2. On the F1 squares (96 x 96, S x 10, core5-cg4) the canvas edge drives the retina 0.87 to 2.47 times as hard as the square's own wall, which looked like a defect. It is not one in effect. Eq 11's S = gamma [R + L - |R - L|]+ needs both the ON lobe and the OFF lobe, and at the canvas edge the dark side lies off the lattice, so the one-sided halo in u+ gives no complex-cell response. The boundary is 0.000 at every corner within 3 cells of the edge; the contrast and the lightness are the same with the frame zeroed (C 0.9908, in .1135, out .4926 with it zeroed; the audit's run had the cap of 2500 and settled at t 713). Edge bars (EdgeBar, 4 x 2, core5-cg4 K = 2) give bit-identical V1 and V2 z at 2 to 6 cells from the edge; only the first two rows differ. For LAMINART's stimuli, which are on black, zero padding is exact. The recorded numbers are unchanged. Probes: probe-kernels and the kernels audit's frame runs (scratch).

The rate stop is sound on an ordinary square. On the F1 square of seed 5006 (side 34, rho .583, default boundary, input gain 10, output gain 5.6, no cap) the largest |dz|/dt falls to 9.8e-6 at t 987 and then decays at about .0105 per unit. Run on to t 2468, the largest |dY| after the stop is 1.43e-3 (0.14 percent of the maximum Y, 1.039), and the weakest wall link goes from 1.6093 to 1.6094. The stop distance matches rate over |lambda|. Slow displays (display 7 settling at t 8218; display 11 with rate 8.9e-4 and no decay) are a different regime, a mode with |lambda| near .002 to .003 or a cycle. They were not run to t 10000 (an estimated 60 to 100 minutes each), so the stop is not checked for them. CAP_T = 10000 was chosen by the score it gives (the cap under which F3a held, 121 of 138), so it is a fit and is reported as one.

## 2026-12-23: recheck against the page (build order item 5)

The catalog survey (`docs/research/corpus/build-order.md`, item 5) asked for a page check of eq 8 before anything else,
because its printed numerator could change the equilibrium, and then for the same check of eqs 35 and 36, the assignment
of mu and nu, and the grid size. Pages 22 and 23 of the preprint were viewed again for this.
page_view: Fang and Grossberg 2009 preprint p. 23

Eq 8. The page gives eq 8 as the steady-state form "derived from equation (4)" and prints its numerator as
X_ij + sum over n(i,j) of z_ijd r_pqijd: the sum carries the target cell z_ijd, where eq 4 has the neighbour z_pqd.
Setting the left side of eq 4 to zero gives z_ij = (X_ij + sum r_pqij z_pq) / (1 + sum r_pqij), with the neighbour. Read
as printed, eq 8 reduces to z_ij = X_ij and nothing fills in, which is not what the paper's figures show, so the printed
index is taken as a misprint. This build never used eq 8. `SurfaceFillIn.equilibrium()` solves the fixed point of eq 4,
and `SurfaceFillInTest.theEquilibriumIsTheFixedPointOfThePrintedEquation` checks that solve against a Gauss-Seidel
iteration of the neighbour form. No result on this page changes.

Eqs 35 and 36. These are the long-range inputs of the paper's bipole cells and carry the same index question. They are
not built here: the boundary comes from the LAMINART port, which follows Raizada and Grossberg (2001).

mu and nu. The page gives the two as a pair, "(1000, 10000)", and names them in the order diffusion rate, strength of
the gating inhibition. The build reads them in that order (mu = 1000, nu = 10000), as the equations table above says.
The page does not pair each value with its symbol separately. By arithmetic on eq 6, at a boundary sum of 1 the link is
0.1 with this reading and 10 with the other, against a cell decay of 1, so only this reading lets a boundary hold a
fill. The scale of the boundary signal itself is still engineered (D5).

Grid size. The paper prints no grid dimensions (corpus note 1.12.437 records the page views of pp. 21 to 33). The
lattices used here are the ones the declarations above give.

The recheck found no difference between the build and the page and ran no new scored run.

