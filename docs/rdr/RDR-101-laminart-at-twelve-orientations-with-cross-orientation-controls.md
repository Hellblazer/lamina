---
title: "LAMINART at twelve orientations with Grossberg-school cross-orientation controls"
id: RDR-101
type: Architecture
status: draft
priority: high
author: lamina
reviewed-by:
created: 2026-12-11
accepted_date:
related_issues: [lamina-jho]
---

# RDR-101: LAMINART at twelve orientations with Grossberg-school cross-orientation controls

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template. Write for a smart reader who
> may not know the jargon; define terms on first use; simplified, never
> simplistic.

## Problem Statement

Our port of Raizada and Grossberg 2001 (R&G; the LAMINART model of cortical areas V1 and V2) runs on two orientation
planes. An orientation plane is the sheet of cells, one per image position, that prefer one edge orientation; K is the
number of planes. R&G set K = 2, vertical and horizontal, "for simplicity". On the setting `core5-cg4` (five levers off
print; a lever is a field of `LaminartCircuit.Options` moved off its printed value) the circuit meets four of the five
capability bars in `docs/laminart/capability/README.md`: C1 (stable rest), C2a (contour completion without spread), C3
(attention) and C4 (two orderings from R&G's Figs 1b and 3e). It fails C2b, graded contour integration: a path of five
bars among distractors, the path bars turned by 0, 30 or 60 degrees, scored by the contour gain (the response of the path
bars laid out collinear minus the same bars staggered off the line). C2b asks gain(0) > 0, gain(0) - gain(30) > 0 and
gain(30) - gain(60) > 0, each as a paired 95% interval above zero. At K = 2 the third fails: 60 degrees gains more than 30
(Research Findings, R1).

The obvious remedy, more planes, has been tried once (lamina-jho, commit 38a5b80). It added K = 6 planes with an
engineered source blend and lost everything: C2b gain(0) went below zero and C1 to C4 all failed on a sheet stuck near 0.67
(R2). This RDR proposes a second, different K > 2 circuit, built from terms that later Grossberg-school models print at
K = 12, calibrated against a stability measurement before any bar is run, with the bars declared now.

### Enumerated gaps to close

#### Gap 1: Two orientation planes cannot carry the 30-against-60 comparison C2b asks for

On two planes a bar at 30 degrees and a bar at 60 degrees project onto the same two planes with their weights swapped, so the
circuit sees them as mirror images about 45 degrees. At `core5-cg4` the isolated 30 and 60 degree elements give matched V2
responses and the 30-60 pairing comes out reversed (R1). The capability is real in people (Field, Hayes and Hess 1993:
detection falls as the angle between path elements grows, R6), and no Grossberg-school paper argues it at K = 2. The fix is
more planes; what it must deliver is C2b met with C1 to C4 kept.

#### Gap 2: The only K > 2 circuit we have has no stable rest, and its mass rule is the likely reason

The jho construction scales every sum over source orientation by 2/K, including the layer 2/3 interneuron inhibition T+,
while the bipole excitation H is left at full strength (R3). R&G's bipole property depends on T+ tracking H (one flank
alone is cancelled by its own interneuron). Cutting same-plane T+ to a third at K = 6 while H stays whole breaks that
balance for any pattern that lives in one plane. This is a reading of the code, not a measured cause; the K = 6 result
(every cell near 0.67 from every start) fits it. A K > 2 circuit has to keep the printed same-orientation balance exactly.

#### Gap 3: At K > 2 the bipole kernel has no reach to bars that are off its axis

H in the port joins a plane only to itself and is a one-pixel line along the plane's axis (R3, R4). On the C2b path, a bar
turned 30 degrees has its neighbours 4 pixels off its own axis at a distance of 8. A line-shaped, same-orientation kernel
gives such neighbours no support at 30 degrees and none at 60 either, so with more planes gain(30) and gain(60) would both
sit near zero and still could not be ordered. Every model that grades by angle has a lateral, co-circular fan: it links a
cell to off-axis neighbours whose orientation fits a smooth curve through both (R5). The port has none.

#### Gap 4: The front end's orientation tuning is broader than the planes are apart

R&G's oriented filter (eq 10) is a difference of two offset round Gaussians, a gradient detector. A plane 30 degrees off an
edge gets about 0.87 of the aligned drive (README, jho section; cos 30 degrees analytically, R7). With 15-degree spacing at
K = 12, an edge would drive five or more planes strongly, and the planes would not stand for distinct orientations. Li 1998
puts the input at 0.26 of peak 30 degrees off (T3 synthesis note).

#### Gap 5: Nothing at layer 2/3 makes orientations compete at one position

Every Grossberg-school model above two orientations has competition or normalization across orientations at a position
(Grossberg and Mingolla 1985 Competition II; Gove et al. 1995 Competition 2F; Bhatt, Carpenter and Grossberg 2007 term m;
Ross, Grossberg and Mingolla 2000 eq 23; R5). R&G's layer 2/3 has none beyond the T matrices, which at K = 2 are a
same-versus-perpendicular split. The jho port had none.

#### Gap 6: Stability is known only after an eight-hour run

The jho circuit's saturation was found by the capability runs themselves (C1 at 2,895 s, C2b at 17,219 s on lab-l). There
is no cheap measurement, taken before the bars, that says whether a K > 2 circuit has a stable rest and a stable line, and
no declared target for it. Li 1998 states such a condition for her contour model (R8); we have no equivalent.

## Relationship to Prior RDRs

Scanned: RDR-093 to RDR-100 by title, and the capability record. lamina-jho has no RDR; it is a bead and a README section.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-095 (LAMINART on the kit) | Origin | Built the two-plane circuit and the `LaminartLattice` index this RDR extends. Its rationale for K = 2 is R&G's own ("for simplicity"), which still holds for reproducing R&G; it does not hold for C2b, a capability R&G do not claim. |
| RDR-096, RDR-097, RDR-098 | Precedent | Three searches for an unprinted difference behind R&G's figure misses, none found. RDR-098's stability check (`Rdr098Stability`: perturb, continue, compare) is the precedent for the stability measurement here; RDR-098 rejected computing eigenvalues as too costly for tens of thousands of variables. Power iteration on the integrator answers that cost objection: it needs only continuations, never a matrix. |
| RDR-100 (printed equations as the spec) | Precedent, governing | Accepted policy: printed equations are the spec; where print is silent the choice is a recorded reading; departures are engineered and recorded. R&G is silent above K = 2. This RDR records, term by term, what is R&G's print, what is borrowed from later Grossberg-school print, and what is engineering (Proposed Solution, provenance table). |
| RDR-099 | none | Different circuit (list chunks); no overlap. |

## Context

### Background

The capability programme (lamina-n9v, lamina-79q) replaced figure reproduction with five capability bars declared before
any run, under RDR-100. `core5-cg4` holds C1, C2a, C3 and C4 on the kit (the production FP32 circuit, `LaminartCircuit`).
C2b went through three stimulus revisions; the measure of record is `c2b3`, the original-scale redraw (20 x 48 pixels, bars
4 x 2, path spacing 8, staggered arm shifted 3 rows, seed 2001). At K = 2 it fails on the 30-60 pairing (R1).

lamina-jho then ran the same setting at K = 6 with kernels built by `LaminartOrientations`. Its own declared reading said
that re-tuning, a different blend or K = 12 would each be a separately declared experiment. This is that declaration, with
the blend and the mass rule replaced by printed terms rather than tuned.

A T3 literature pass (notes `laminart-c2b-synthesis-2026-12-11`, `laminart-orientation-and-contour-integration-corpus-2026-12-11`,
`contour-integration-models-outside-literature-2026-12-11`, collection art-architecture) found that no Grossberg-school paper
runs R&G's circuit at K > 2, that every Grossberg-school model above two orientations prints its kernels at K = 12 or more,
and that all of them carry three things the jho port lacked: horizontal excitation that falls steeply with orientation
mismatch, input tuning narrower than the plane spacing, and competition across orientations at a position.

### Technical Environment

Java 25, Maven, FP32 kit (`com.hellblazer.lamina.cortical`). The circuit is `LaminartCircuit` over `LaminartLattice`
(index `(k * rows + r) * cols + c`), kernels as data (`LaminartKernels`), front end `LaminartFrontEnd`, K-plane kernels
`LaminartOrientations` (main code, from lamina-jho). The capability harness is test-side: `LaminartCapabilityKit` (C1 to C4),
`LaminartC2bRedraw` (`c2b3`), `LaminartMinimal` (launcher), `LaminartCapability` (setting specs, including the key `K`).
Heavy runs go through `lab-remote` to chas, qwent or hellmini under `lab-run`; hand runs take `lab-m` (8 cores, 16 GB), since
`lab-l` is reserved for full suites.

## Research Findings

### Investigation

Code was read from the working tree at 3003f37 (paths under `src/main/java/com/hellblazer/lamina/cortical/laminart/` unless
given in full). Papers were read as T3 chunks in `knowledge__art-papers` (short chunk ids in parentheses), not from PDFs.

R1. Two-plane C2b at `core5-cg4` (README, "Result of the redraw at original scale"; `out/c2b3-core5-cg4.txt`): gain(0) 0.0183
[0.0129, 0.0238], gain(0) - gain(30) 0.0251 [0.0190, 0.0312], gain(30) - gain(60) -0.0127 [-0.0194, -0.0061], n = 12, 598 s on
hellmini. The isolated element's V2 response is 0.2294 at 30 degrees and 0.2304 at 60, nearly symmetric about 45.

R2. Six-plane run (README, "Result, `core5-cg4` with K = 6"; `out/jho-c2b3-k6.txt`, `out/jho-c1c4-k6.txt`): C2b gain(0) -0.0089
[-0.0156, -0.0023], n = 24. C1 speckle 0/12, strip 0/12, offset 0/6 (each ending near 0.66 to 0.68), decay 12/12. C2a 0/12 (V2
outside the line 0.673). C3 attended over none 0.93 in V1 and V2. C4 both orderings lost (every readout about 0.63). Costs,
chas lab-l, 16 threads, under load: isolated diagnostic 621 s, C2b 17,219 s, C1 2,895 s, C2a 460 s, C3 4,797 s, C4 2,900 s,
28,892 s in all. At K = 2 the same C3 took 145 s and C4 213 s.

R3. What the jho construction does, from the code:

- `LaminartOrientations.massScale` returns 2/K (`LaminartOrientations.java:44`). `tMatrix` multiplies every T entry by it
  (`:80`), so the same-plane T+ entry at K = 6 is a third of the print's. `oriented` multiplies every W+ and W- entry by it
  (`:116-120`). `LaminartFrontEnd.feedback` multiplies eqs 6 and 7 by it (`LaminartFrontEnd.java:131`).
- W+ and W- from a source plane at angle D are cos^2 D times the rotated same-orientation kernel plus sin^2 D times the
  rotated cross-orientation kernel (`LaminartOrientations.java:113-121`). The T entries are the same blend (`:78-81`).
- H, the layer 2/3 horizontal (bipole) kernel of eq 20, joins a plane to itself only: the circuit builds it with weight 0
  for r != k (`LaminartCircuit.java:245-247`). It is not scaled by 2/K (`LaminartOrientations.java:91`, `:116`).
- In eq 20 the layer 2/3 pyramid z is excited by H F(z) and inhibited by (z + psi) sum_r T+_rk s_r; the interneuron s of
  eq 21 is driven by the same H F(z) (`LaminartCircuit.java:221-229`). So H is the only lateral excitation; W+ (eq 18, onto
  layer 4), W- (eq 19, between layer 4 interneurons), T+ and T- are inhibitory or disinhibitory paths.
- Grossberg and Williamson 2001 describe T+ as tracking the horizontal excitation H F(z) that reaches the same pyramid's
  dendrites (c414c014): the interneuron's inhibition is built to match the excitation. With T+ at 2/K and H whole, a
  pattern in one plane gets its full excitation and a third of its matched inhibition at K = 6. The README's own reading of
  the saturation (neighbouring planes fed at cos^2 30 = 0.75 raise the loop gain) names the blend; the blend acts only on
  inhibitory paths, so the mass rule is the more direct suspect. Both readings are inferences; neither was measured.

R4. Kernel sizes, from the digitized files under `src/test/resources/com/hellblazer/lamina/cortical/laminart/kernels/`:
H in V1 is 17 x 17 and nonzero along the centre column to distance 7, with side taps of index 1 to 3 at distances 0 to 4
(`h-v1-r1-k1.txt`); H in V2 is 21 x 21, nonzero to distance 9 (`h-v2-r1-k1.txt`). W+ is 13 x 13 (`w-plus-r1-k1.txt`). Note:
the capability README's reach argument for the 40 x 96 redraw ("the W+ kernel (13 x 13, reach 6)") names W+, the layer 4
kernel; the bipole kernel whose reach matters for path integration is H, which reaches 7 in V1 and 9 in V2.

R5. Grossberg-school kernels and controls above two orientations (T3, `knowledge__art-papers`):

- Ross, Grossberg and Mingolla 2000 (RGM), the laminar V1/V2 model at 12 orientations. Eq 26 (907636ed): Z_mnok =
  sgn(m) exp(-beta (m^2 + n^2)) exp(-mu (n / m^2)^2) cos^lambda((k - o) pi / K - sgn(m) arctan(2n / m)), with (m, n) the
  displacement along and across the target axis. Table 4 (f517d459): lambda 90 (orientational blur), mu 11 (curvature blur),
  beta 0.8 (distance blur), bipole length 10, width 2. Eq 23 (907636ed): layer 2/3 inhibition is a recurrent orientation-
  sharpening term over orientation offsets plus disynaptic inhibition D. Solved by iterated equilibria, not ODEs (T3 corpus
  note). The cos^lambda term with lambda 90 is close to a Gaussian in angle with SD 1/sqrt(90) = 0.105 rad (6.0 degrees).
- Gove, Grossberg and Mingolla 1995, K = 12, eq 34 (9e38fdbc): a co-circular bipole with an angular SD s3 = 0.1 rad on the
  match between source orientation and the circle's tangent, and s2 = 0.3 rad on the tangent angle itself. s3 agrees with
  RGM's lambda 90 to within 5%.
- Bhatt, Carpenter and Grossberg 2007, O = 12. Bipole ODE A.21 (e4b1e9a1): dz/dt = -z + (1 - z)(lambda_z [v - gamma]+ +
  beta_z [h^L - gamma]+ + beta_z [h^R - gamma]+) - (1 + z)(m + g^L + g^R), beta_z 7.5. Half-kernel A.23 (1a66fdf0, edb93192):
  distance, lateral and orientation Gaussians, the orientation term exp(-(2 pi r / O - K)^2 / (2 psi_z^2)) with psi_z = 1e-4.
  Layer 2/3 orientation competition A.28 (56e01e14): m = A_m sum_pqr [z - gamma_m]+ L, A_m = 2.5, gamma_m = 0.005, L from A.19
  with omega_m = 2.5 and spatial SD sigma_m(s) = 1, 2, 3. A.19 (6569cd2b): L = A_v exp(-(O/2 - min(|r - k|, O - |r - k|))^2 /
  (2 omega^2)) G, peaked at the perpendicular orientation, the orientation part normalized to sum 1; at layer 4 omega_v = 0.84
  (A.18-A.20, ccc030fa). Interneurons A.29 (495674a4): left and right flanks inhibit each other (C_g 7.5) so the total
  inhibition is normalized.
- Grossberg and Mingolla 1987 Competition II (fca0cc01): a shunting on-centre off-surround across orientations at each
  position, with inhibition peaked at or near the perpendicular.
- Grossberg and Huang 2009 (ARTSCENE) eq 7 (69626701): the oriented simple-cell kernels are elongated Gaussians with
  long-to-short axis ratio 3 at every scale (sigma_h, sigma_v = 3/4, 1/4; 3, 1; 6, 2; 9, 3).
- R&G's own text calls the DOOG of eq 10 a kernel with "the simple cell subfield's characteristic oriented elongated shape"
  (40fc1d5c), but eq 10 is two round Gaussians with one sigma; the port follows the equation (`LaminartFrontEnd.java:86-91`).
  This is a disagreement inside the print, recorded here as a finding (RDR-100, decision 2).

R6. Outside the school: Hansen and Neumann 2008 (2ff54ef6) weight long-range input by an orientation Gaussian sigma_o = 0.5
on the orientation grid, chosen to give near-zero input at the orthogonal, and restrict it to parallel, collinear cells; no
co-circular term. Field, Hayes and Hess 1993 (ee398c5e): detection falls with path angle, above chance to 60 degrees at 1 s.
Yen and Finkel 1998 (5c53cd8f, 2e931365): a co-circular kernel with a fan of plus or minus 30 degrees; their 60-degree drop
is sharper than the human one.

R7. Front-end tuning, computed here (inferred, not measured on the lattice). For an odd-symmetric filter made from a
Gaussian with SDs sigma_v across and sigma_h along the edge, the response to a long straight step edge turned theta from
the filter's axis is proportional to cos(theta) sigma_v / sqrt(sigma_v^2 cos^2 theta + sigma_h^2 sin^2 theta). Round
(ratio 1): 0.97, 0.87, 0.71, 0.50 at 15, 30, 45, 60 degrees, which matches the README's 0.87. Ratio 3: 0.78, 0.50, 0.32,
0.19. The lattice, the cut radius and eq 11's min(R, L) will move these; Phase 1 measures them.

R8. Li 1998 (A Neural Model of Contour Integration in the Primary Visual Cortex): K = 12 (5ac1b0fa). Each edge element is an
excitatory x and inhibitory y pair, eqs 3.1-3.2 (27825c5c), with alpha_x = alpha_y = 1 and piecewise-linear gains of slope 1
in g_x's linear range (df7126a1, 5ac1b0fa). For a contour, the eigenvectors of the coupling matrix are Fourier modes along the
contour and the zero-frequency eigenvalue is lambda^1 = J_o + sum of J along the contour; "When lambda^1 < 2, the oscillation
is dampened" (f8eb51eb, c9c89787). Within a hypercolumn the inhibition spreads as psi = 1, 0.8, 0.7 at 0, 15, 30 degrees and 0
beyond (5ac1b0fa). Pooled normalization, eq A.6 (261423b3): an input of -2.0 times the square of the mean, over grid points
within distance 2, of the summed g_x over all orientations. Inferred, not read: the 2 in lambda^1 < 2 is alpha_x + alpha_y in
the trace of the pair's linearized 2 x 2 system with g_x' = 1; the chunk with the derivation was not retrieved.

R9. The lambda of eq 20 is not a loop eigenvalue. `core5-cg4` sets eq 20's lambda, the gain on layer 4 output [y]+ into
layer 2/3, to 0.9897 against the printed 1.5 (`LaminartCircuit.java:55`; README lever table). No eigenvalue of the K = 2 loop
has been measured. Phase 2 measures it before any K = 12 run.

R10. The C2b stimulus (`LaminartC2bRedraw.java:73-77`, README "C2b redraw at original scale"): every path element gets its own
random sign, so about half of neighbour pairs are turned opposite ways (+beta, -beta; these two lie on one circle,
co-circular) and half the same way (parallel, offset). Staggered neighbours are 6 rows and 8 columns apart, a joining line at
36.9 degrees and a centre distance of 10.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `LaminartOrientations` (main) | Yes | 2/K on W+, W-, T, eqs 6-7; cos^2 blend; H same-plane only and unscaled; K = 2 returns the printed objects (`:72`, `:88`). |
| `LaminartCircuit` (main) | Yes | Eq 20 inhibition list has one term, T+ s (`:225`); H built r == k (`:246`); T from `tMatrix` (`:152-153`); rejects K < 2 (`:147-150`). |
| `LaminartFrontEnd` (main) | Yes | Round DOOG, sigma2 0.5, radius 3 (`:44`, `:46`, `:86-91`); 2K filters (`:63-70`); eq 12 pools k and k + K (`:155-162`). |
| `LaminartCapabilityKit` (test) | Yes | Builds K planes from the setting (`:64-70`); C1 starts at K != 2 reuse the two-plane draws (`:163-172`); C4 reads planes 0 and K/2 (`:422-423`); rate tolerance 1e-5 (`:37`). |
| `Rdr098Stability` (test) | Yes | `Stepper` interface (`:64`) over m, z, s; the `Copy` stepper is FP64-only (`:232`); no kit stepper exists. |
| T3 `knowledge__art-papers` | Yes | Kernels and constants in R5, R6, R8. Not read: RGM eqs 21-22 (the coordinate scale of (m, n) in eq 26), Bhatt A.3 (the spatial Gaussian's normalization). |

### Key Discoveries

- Documented: the jho K > 2 circuit cuts same-plane inhibition to 2/K and leaves the only lateral excitation whole (R3).
- Documented: the port's H is line-shaped and same-plane only, so at K > 2 it cannot link a bar to off-axis neighbours (R3, R4, R10).
- Documented: the printed K = 12 orientation tolerances agree: RGM lambda 90 is an SD of 0.105 rad, Gove s3 is 0.1 rad (R5).
- Documented: Bhatt's psi_z = 1e-4 rad admits only exact lattice matches; on a pixel grid with continuous angles almost no
  offset matches exactly, so the kernel would be nearly empty off the axis (R5; the consequence is inferred).
- Documented: R&G's text says the simple-cell kernel is elongated; their eq 10 is round (R5).
- Assumed: the RGM kernel grades the C2b geometry the right way. Evaluated by hand for one opposite-sign neighbour pair at
  distance 8, taking (m, n) in lattice cells: the 30-degree pair sits at (6.93, -4) in the target's frame, where
  arctan(2n/m) is -49.1 degrees against a needed -60, so cos^90 of 10.9 degrees is 0.19 and the curvature factor
  exp(-11 (4/48)^2) is 0.93; the 60-degree pair gets cos^90 of 46 degrees, effectively 0; same-sign pairs get effectively 0 at
  both angles; a collinear pair gets 1. Arithmetic, not run; the (m, n) units are an open assumption (A2).
- Assumed: the staggered arm of `c2b3` can favour the staggered layout at K = 12, because a same-sign pair turned 30 degrees
  is 6.9 degrees off the 36.9-degree staggered joining line (R10). At K = 2 no plane could represent that. Whether the
  kernel's support reaches it (centre distance 10 against H's reach of 7 and 9) is measured in Phase 1.

### Critical Assumptions

- [ ] A1. The jho saturation is caused, at least in large part, by the 2/K mass rule and the K > 2 circuit built without it
  has a stable rest at `core5-cg4` with the A_m below — **Status**: Unverified — **Method**: Spike (Phase 2 calibration
  measures the leading eigenvalue at rest and on a line, and the decay from a uniform 0.67 start)
- [ ] A2. RGM eq 26's (m, n) are lattice cells of the layer the kernel acts on, so mu = 11 applies on our grid unscaled —
  **Status**: Unverified — **Method**: Source Search (read RGM eqs 21-22 in T3 before Phase 1 Step 4; if the paper scales
  (m, n), apply its scale to mu and record it)
- [ ] A3. The index convention of eq 26's (k - o) is target minus source orientation — **Status**: Unverified — **Method**:
  Source Search (RGM text around eqs 21-26). The Phase 1 kernel test checks the geometry (co-circular pairs weighted, mirror
  symmetry), which holds under either sign once the convention is fixed.
- [ ] A4. Power iteration on the kit's FP32 integrator resolves the leading growth rate to 10% at perturbations of 1e-4 —
  **Status**: Unverified — **Method**: Spike (Phase 1 Step 7 on synthetic linear systems; Phase 2 compares two amplitudes)
- [ ] A5. A K = 12 circuit on a 20 x 48 C2b canvas fits 8 threads in lab-m's 16 GB — **Status**: Unverified — **Method**:
  Spike (Phase 1 Step 8 measures heap per circuit)

## Proposed Solution

### Approach

K = 12, with four changes to the K > 2 construction and one new term, and K = 2 left exactly as printed:

1. Same-orientation weights at their printed K = 2 values; cross-orientation weights redistributed, not scaled; no 2/K
   anywhere.
2. H at K = 12 from R&G's printed radial profile times RGM eq 26's orientation-and-direction term and curvature term.
3. An elongated front-end filter, aspect ratio 3, at K = 12 only.
4. Eqs 6 and 7 normalized by a factor derived from the front end, at K = 12 only.
5. A layer 2/3 orientation competition term in Bhatt's form, entering eq 20's inhibition, in both areas, at K = 12 only.

One gain, the competition gain A_m, is set by a stability calibration declared below, before any bar is run.

Why 12 and not 6. Every printed constant this design borrows (lambda 90, mu 11, omega 0.84 and 2.5, A_m 2.5) was printed for
a 12-orientation model (RGM, Bhatt, and Li for the fallback); at K = 6 the constants in orientation-index units would need
rescaling, which would be a new engineering choice. A narrow kernel needs planes close enough together: with an SD near 6
degrees, an edge midway between planes is 7.5 degrees off at K = 12 (cos^90 gives 0.46) and 15 degrees off at K = 6 (0.044),
so at K = 6 bars between planes would be nearly uncoupled. K = 12 still has planes at 0, 30 and 60 degrees, the C2b angles. The
cost is twice K = 6's cells (Cost section).

### Technical Design

Provenance of each term. "Print" is R&G 2001; "borrowed" is a later Grossberg-school paper's print, used where R&G are
silent; "engineering" is our choice, recorded.

| Term | K = 2 | K = 12 | Source at K = 12 |
| --- | --- | --- | --- |
| Front-end filter (eq 10) | round DOOG, sigma2 0.5, radius 3 | elongated DOOG: sigma 0.5 across, 1.5 along, offset sigma2/2 across; radius 5 | Print for sigma2 and offset; borrowed for the ratio 3 (ARTSCENE eq 7), supported by R&G's own text (R5); engineering for the radius (3 SDs of the long axis) |
| Eqs 6, 7 (LGN feedback sums over orientation) | as printed | times 1/S_12, S_12 derived from the front end | Engineering: S_12 is the summed complex-cell response of all 12 planes to a straight edge on a plane's axis over that plane's own response, computed by the production front end at construction, so one edge contributes one plane's worth as at K = 2 |
| W+, W- same orientation (r = k) | printed kernels | printed kernel turned to plane k (the jho rotation, mass-preserving) | Print, rotated (jho method kept) |
| W+, W- cross orientation (r != k) | printed cross kernel | printed cross kernel turned to plane k, times w_v(r, k) | Borrowed: w_v is Bhatt A.19's perpendicular-peaked orientation profile with omega_v = 0.84 (layer 4), normalized over r != k to sum 1, so the cross mass is the print's |
| T+, T- same orientation | printed diagonal | printed diagonal interpolated over the target's angle (jho) | Print at planes 0 and 6; engineering between |
| T+, T- cross orientation | printed off-diagonal | printed off-diagonal (interpolated over target angle) times w_m(r, k) | Borrowed: Bhatt A.19's profile with omega_m = 2.5 (layer 2/3), normalized over r != k |
| H (eq 20, eq 21's drive) | printed, same plane only | h(d) c(r, k, m, n), r and k any planes | Print for h(d), the centre column of R&G Fig 8 by distance (linear in distance between integer cells); borrowed for c: RGM eq 26's cos^90((theta_r - theta_k) - sgn(m) arctan(2n/m)) times exp(-11 (n/m^2)^2), with the m = 0 column taken as the limit (n = 0: factor 1; n != 0: 0); engineering: no bilinear rotation of H, weights below 1e-3 of the kernel's peak dropped |
| Orientation competition | absent | in eq 20: inhibition (z + psi)(sum_r T+_rk s_r + m_k), m_k = A_m sum_r,pq w_m'(r, k) G_1(p - i, q - j) F(z_pqr) | Borrowed: Bhatt A.28 with A.19's L (omega_m 2.5, all r including r = k, orientation part summing to 1) and spatial SD 1 (his smallest scale); reading: the signal is R&G's F(z) (eq 13, threshold Gamma) in place of Bhatt's [z - 0.005]+, because every layer 2/3 output in R&G passes through F; reading: m joins eq 20's existing shunting inhibition, the place Bhatt's A.21 puts it |
| A_m | absent | 2.5 printed, raised only by the calibration rule | Borrowed value, calibration-adjusted (Calibration below) |
| Fallback: pooled normalization | absent | in eq 20's inhibition: N = 2.0 (mean over cells within distance 2 of sum_r F(z))^2 | Borrowed from Li 1998 eq A.6; reading: shunting (z + psi) N rather than Li's additive input, to keep eq 20's bounds. Built only if Phase 4 runs |

What is not changed: every printed constant of R&G; the five `core5-cg4` levers at their values (wp 0.5254, cg 4, lambda
0.9897, tp1 0.7801, Gamma 0.2582); the stimuli, readouts and pass rules of C1 to C4 and `c2b3`; attention, which R&G write per
orientation and the port replicates over every plane (`LaminartCircuit.java:292-302`).

What is deleted: the cos^2 source blend, `massScale` and every 2/K factor, and K values other than 2 and 12 (`LaminartOrientations`
throws for them). The jho K = 6 record stays in the README with its commit, 38a5b80, which reproduces it.

#### Calibration of the loop

Definitions. The settled state is where the kit's `drive` stops (largest rate of change at or below 1e-5, cap t = 2500,
dt 0.1). The leading eigenvalue mu is the eigenvalue with the largest real part of the circuit's linearization about that
state: a small push along its direction grows or shrinks like e^(Re mu t). Re mu < 0 means pushes die away. Li's lambda^1 < 2
is this condition for her two-variable cell pair (R8, inferred); our cells have five state variables in each of two areas plus
the LGN, so her number does not carry over and the general form, Re mu < 0, does.

Measurement, by power iteration on the production circuit: from the settled state, add a perturbation of largest entry 1e-4
to m, z and s of V1 and V2 (RDR-098's perturbable set and bounds rule), seeded (seed 101001); continue it and an unperturbed
copy for T = 100 time units (1000 Euler steps); take the difference, record its growth factor g, rescale it to largest entry
1e-4, and repeat. After 40 rounds, Re mu is the mean of ln(g)/T over the last 10. The estimate is accepted when those 10
values spread by less than 10% of |mean| or by less than 1e-5 in absolute terms; otherwise it is undecided. A complex pair
(an oscillation, Li's case) does not stop the method: the norm grows at e^(Re mu T) whatever the phase. Measured over the
whole circuit (V1, V2 and the LGN coupled), with V2 alone (V1 clamped) as a diagnostic.

Two scenes: blank (the C1 lattice, 12 x 36, no input, from rest) and a line (the C2a lattice, 12 x 52, one horizontal line of
strength 0.2 on rows 5 and 6, no gap). A line at 30 degrees is a diagnostic. The reference is `core5-cg4` at K = 2 on the
same scenes, measured first, in Phase 2.

Target, declared now. Let mu2 be the K = 2 value and mu12 the K = 12 value, each scene. If mu2 < 0: mu12 <= mu2 / 2 (K = 12
may relax at no less than half the two-plane rate). If mu2 >= 0 on the line: mu12 <= mu2 on the line and mu12 < 0 on the blank.
In addition, from every m, z and s of V1 and V2 set to 0.67 (the K = 6 stored level), blank input, every z must end at or below
Gamma by t = 2500. Undecided counts as a miss. The linear target alone cannot see a second, saturated attractor, which is what
the K = 6 circuit had; the uniform start is there for that.

What may move. A_m only, upward from Bhatt's 2.5, by bisection on [2.5, 10] to the smallest value that meets the target
(steps of 0.25 resolution). Everything else is fixed. If 2.5 meets the target, 2.5 is used. If no value up to 10 does, the
calibration fails (Failure readings). The calibration never reads a capability bar.

#### Interfaces

```text
// Illustrative; verify signatures during implementation.
LaminartOrientations.kernels(LaminartKernels two, int k)      // k == 2: two itself; k == 12: as above; else IllegalArgumentException
LaminartOrientations.tMatrix(float[][] t2, int k)            // same contract
LaminartOrientations.crossProfile(int k, double omega)        // [source][target] weights, rows over r != k summing to 1
LaminartOrientations.bipole(double[] radial, int k)           // OrientedWeight for H at k planes
LaminartFrontEnd(LaminartLattice lattice, int batch, float cGain)  // k == 12 builds elongated filters; k == 2 unchanged
LaminartCircuit(..., Options options, CrossOrientation cross) // cross == null at K = 2; non-null at K = 2 throws
record CrossOrientation(float competitionGain, float normalizationGain)  // A_m; 0 or 2.0 (fallback)
// test side
Rdr101Spectrum.leading(Stepper settled, double t, int rounds, long seed) -> Estimate(double reMu, boolean decided, double[] history)
KitStepper implements Rdr098Stability.Stepper                // over LaminartCircuit (FP32)
setting keys: K=12, am=<A_m>, ln=<0|2.0>
```

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| K = 12 kernels | `LaminartOrientations` | Replace the blend and mass rule; keep `turned` for W+ and W-; add the H construction and the cross profiles. |
| Elongated filter | `LaminartFrontEnd.doog` | Extend: a second kernel function used at K = 12. |
| Orientation competition | `LaminartCircuit.sums`, `layers` | Extend: one more `WeightedSum` per area and one more inhibitory `Term` on eq 20, built only at K = 12. |
| Stability measurement | `Rdr098Stability` | Reuse the `Stepper` interface and perturbation rules; add a kit stepper and the power iteration. |
| Capability runs | `LaminartCapabilityKit`, `LaminartC2bRedraw`, `LaminartMinimal` | Reuse unchanged except the setting keys `am` and `ln`. |
| Step cost and heap | `LaminartStepBenchmark` | Reuse at K = 12. |

### Decision Rationale

The design follows the three things every grading model has (R5, synthesis note) and takes each from a printed K = 12 source
in the Grossberg school, keeping R&G's equations as the frame: the bipole is still eq 20's H, the competition enters eq 20's
existing shunting inhibition, and the same-orientation balance that R&G's bipole property depends on is the print's exactly.
For the bipole's orientation term, RGM over the others: RGM is the laminar V1/V2 model of R&G's own line at K = 12; its lambda
90 agrees with Gove's s3 (two independent printed tolerances); its cosine is smooth on a pixel grid, where Bhatt's psi_z of
1e-4 is not; and it is co-circular, linking the opposite-turned bar pairs C2b contains, where Hansen's sigma_o kernel links only
parallel collinear cells and would leave gain(30) and gain(60) both near zero. For competition, Bhatt's A.28 over RGM's eq 23:
Bhatt's is an ODE-compatible term with printed gain, profile and spatial SD, and our circuit is integrated; RGM's model is
solved by iterated equilibria.

## Alternatives Considered

### Alternative 1: Stay at K = 2 and record C2b as out of reach

**Description**: Keep the two-plane circuit and close C2b with the lattice-projection argument: on two planes a 30-degree bar and
a 60-degree bar load the same two planes with swapped weights, their isolated responses are matched (R1), so the 30-60 pairing
measures the lattice.

**Pros**:

- No code, no cost, no departure from R&G's K.
- The argument is sound for K = 2 and already recorded.

**Cons**:

- It explains why K = 2 cannot pass; it says nothing about whether the circuit can, and the capability is real (R6).
- The only K > 2 evidence is jho's, and R3 points at its mass rule, not at K > 2 itself.

**Reason for rejection**: The test of the remedy is bounded (Cost) and built from printed terms. This stays the recorded outcome
if this RDR's bars fail.

### Alternative 2: Tune the jho cos^2 blend

**Description**: Narrow the blend (cos^n D for larger n) or change the 2/K rule, and rerun at K = 6 or 12.

**Pros**:

- Smallest code change; the harness already runs it.

**Cons**:

- The blend has no printed source at any width; choosing n by results is a lever search, which RDR-100 rules out for unprinted
  levers.
- The blend acts only on inhibitory paths (R3), so it cannot give H the lateral reach C2b needs (Gap 3).
- If R3's reading is right, the fault is the mass rule, and a narrower blend leaves it.

**Reason for rejection**: It tunes an engineered curve and leaves both diagnosed faults in place.

### Alternative 3: Li's pooled normalization first

**Description**: Add Li 1998's eq A.6 normalization to eq 20 at K = 12 with the jho kernels or with this RDR's kernels and no
competition term.

**Pros**:

- One printed term with a printed gain (2.0) and radius (2), from a K = 12 model that grades contours.
- Aimed at runaway activity, the K = 6 failure.

**Cons**:

- From outside the Grossberg school; it is an additive squared term, unlike R&G's shunting forms.
- It does not restore the bipole balance (Gap 2) or add lateral reach (Gap 3).
- The school's own control for the same job (orientation competition) is printed and fits eq 20 directly.

**Reason for rejection**: Kept as the fallback (Phase 4), used only on a declared failure.

### Alternative 4: Port Bhatt, Carpenter and Grossberg 2007's layer 2/3 wholesale

**Description**: Replace eqs 20-21 with Bhatt's A.21-A.29: bipole ODE, two-flank kernels A.23, interneurons A.29, competition A.28.

**Pros**:

- A complete printed K = 12 shunting stage with a parameter sensitivity table.

**Cons**:

- The circuit would no longer be R&G's; C1 to C4 were established on R&G's eqs 20-21 and would be re-earned on another model.
- psi_z = 1e-4 admits only exact lattice matches (Key Discoveries).
- Bhatt runs three scales and a texture front end; the port would pull in much more than the controls.

**Reason for rejection**: Too much of the circuit changes for the question asked; this RDR takes Bhatt's competition term only.

### Briefly Rejected

- K = 6 with this design: the borrowed constants are printed for 12, and a 6-degree tolerance leaves bars between 30-degree
  planes nearly uncoupled (Approach).
- Gove 1995 eq 34 as the bipole term: its tangent-angle SD of 0.3 rad gives a 30-degree co-circular pair about 0.002 of the
  collinear weight, too little for the C2b intervals to resolve.
- K = 16 (Grossberg, Kuhlmann and Mingolla 2007): more cost, constants printed for a different model.

## Trade-offs

### Consequences

- C2b becomes testable on a circuit whose 30 and 60 degree elements lie on their own planes, with a kernel that grades them.
- K = 2 is untouched, bit for bit; every two-plane result stands.
- The K = 12 circuit departs from R&G by five borrowed terms and four engineering choices, each a row of the provenance table;
  a reader can see which results depend on which.
- Runs cost about 2 to 4 times K = 6 per sample, and the full declared set takes one to two days of lab time.
- The K = 6 path is deleted; reproducing jho needs its commit.

### Risks and Mitigations

- **Risk**: The calibration finds no A_m that meets the target.
  **Mitigation**: Declared fallback (Phase 4), then a declared stop.
- **Risk**: The staggered arm of `c2b3` gives same-sign bars a near-collinear layout at 30 degrees (Key Discoveries), so
  gain(30) could go negative for a reason in the measure.
  **Mitigation**: The C2b criteria are not changed. Phase 1 Step 4 computes, without the circuit, the H support each arm gives
  its path elements on the first 36 `c2b3` stimuli; it is reported beside the result as a diagnostic with no verdict.
- **Risk**: RGM's mu has a unit scale we have not read (A2); mu too large in our cells removes the 30-degree support.
  **Mitigation**: A2 is resolved before Step 4; the Step 4 test reports the kernel weight at the C2b geometry, so a vanished
  30-degree weight is visible before any run.
- **Risk**: The 4 x 2 bars of `c2b3` are too small for the elongated filter to tell 30 from 60 degrees.
  **Mitigation**: The isolated-element diagnostic (by plane, V1 and V2, 0 to 90 degrees) runs in Phase 2, before the bars.
  Plane k holds edge direction 15k - 90 degrees (mod 180; plane 6 horizontal), so a 30-degree element should peak in plane 8
  or 4 and a 60-degree element in plane 10 or 2, by the sign of its turn. If they do not, it is recorded, and the run continues
  as declared.
- **Risk**: Heap: a K = 12 circuit on 20 x 48 holds about four times the kernel taps of K = 6 (inferred from tap counts), and
  `LaminartLattice.orientedRows` builds rows through boxed lists (`LaminartLattice.java:84-107`).
  **Mitigation**: Phase 1 Step 8 measures heap per circuit and sets the thread count so the run stays under 12 GB on lab-m.
- **Risk**: Attention enters all 12 planes at its printed per-plane value, so its summed drive at a position grows with K.
  **Mitigation**: None in this RDR; it is the print. C3 reports it.

### Failure Modes

Visible: a calibration miss, a bar not met, a NaN or divergence (the kit's `drive` reports divergence), an exception for an
unsupported K. Silent: a K = 2 change (caught by the pinned state hash), a kernel that is empty off the axis (caught by the Step
4 weight assertions), a power iteration that converges to a wrong rate (caught by the synthetic tests and the two-amplitude
check). Diagnosis: the per-plane traces of the isolated element and of the path elements, the spectrum history, and the
uniform-start end state.

## Implementation Plan

### Prerequisites

- [ ] A2 and A3 resolved from T3 (RGM eqs 21-26), recorded in this RDR before Phase 1 Step 4.
- [ ] RDR gated and accepted.

### Minimum Viable Validation

The calibration passes at K = 12, and C1 then holds at K = 12 on its declared bar. That is the point where jho failed; it shows
the K = 12 circuit has a stable rest from the C1 starts. The capability claim itself is C1 to C4 and C2b all met (Phase 3).

### Phase 1: Code, tests first

Each step writes its tests first, against the production classes, with quantitative asserts; then the code; then the
packages' tests (`-Dtest='com.hellblazer.lamina.cortical.laminart.*Test,CorticalStructureTest,com.hellblazer.lamina.cortical.fillingin.*Test'`)
on lab-m.

#### Step 1: K = 2 pins

Tests: `LaminartCircuitOptionsTest`'s pinned state hash passes through the new constructor with `cross == null`; a non-null
`CrossOrientation` at K = 2 throws; `LaminartOrientations` throws for K not in {2, 12}; `kernels(two, 2)` and `tMatrix(t, 2)`
return the same objects (`assertSame`). The front end at K = 2 builds filters equal, value for value, to eq 10.

#### Step 2: Elongated filter at K = 12

Tests on `LaminartFrontEnd`: at plane k the filter's second moments along and across the axis are in ratio 9 to within 2%
(SDs 1.5 and 0.5); the positive lobe sums to the same value as eq 10's within 1%; on a straight step edge of unit contrast
filling a 31 x 31 lattice, the complex-cell response of a plane 30 degrees off is at most 0.6 of the aligned plane's (R7 gives
0.50 for a continuous edge; today's filter gives about 0.87). The measured ratios at 15, 30, 45 and 60 degrees are written to
the test report.

#### Step 3: Cross-orientation profiles and the mass rule

Tests: for every target plane, the same-plane W+, W-, T+ and T- equal the printed same-orientation value (rotated kernel for W,
interpolated diagonal for T) to float precision; the cross weights over r != k sum to the printed cross mass to 1e-6; the cross
profile is largest at the perpendicular plane; no 2/K factor remains (`massScale` deleted, and with it the K = 4 and 6 cases of
`LaminartOrientationsTest.aTargetReceivesTheTwoPlaneMass` and the K = 6 mirror test, rewritten for K = 12). S_12 is computed at construction,
is greater than 1, and eqs 6-7 at K = 12 equal the printed sums times 1/S_12 on a hand-built x.

#### Step 4: H at K = 12

Tests on `LaminartOrientations.bipole`: on-axis same-plane taps equal R&G's radial profile (V1 and V2); the kernel is
symmetric under the half turn (two flanks); a plane at +a and one at -a mirror each other; at the C2b geometry (distance 8),
with the A2 units, the weight of a collinear pair is above that of a 30-degree opposite-sign pair, which is above that of a
60-degree opposite-sign pair, and both same-sign pairs are below 1e-3 of the collinear weight. Then a circuit test: on a 9 x 9
K = 12 lattice with z set in two cells (a co-circular 30-degree pair) and zero elsewhere, the H F(z) scratch at the target equals
the hand sum of kernel times F(z) to 1e-6. Diagnostic, no assert: the H support each `c2b3` arm gives its path elements on the
first 36 stimuli at beta 0, 30, 60.

#### Step 5: Orientation competition in eq 20

Tests driving `LaminartCircuit` at K = 12: with z set at one position in plane 0 only, the competition scratch at plane 6 equals
A_m w_m'(0, 6) G_1(0, 0) F(z) to 1e-6; one Euler step from a constructed state gives dz equal to eq 20 evaluated term by term
(lambda [y]+, H F(z), attention, T+ s, m) to 1e-6; on a 1 x 1 position with constant drives the settled z equals the eq 20
equilibrium (E - psi I) / (1 + E + I), with I including m, to 1e-5. The fallback term N gets the same three tests with
`normalizationGain` 2.0.

#### Step 6: Setting keys

`LaminartCapability.parse` takes `am` and `ln`; `K=12` without `am` uses 2.5; the kit harness refuses `am` or `ln` at K = 2.

#### Step 7: Power iteration

Tests on `Rdr098Stability.Linear` systems (2000 variables, seeded): leading real eigenvalue -0.01 recovered to 5%; a complex pair
-0.005 plus or minus 0.05i recovered as Re mu to 5%; an unstable +0.002 recovered with the right sign. On the kit stepper: only m,
z and s are perturbed and the equilibria are rebuilt after a set.

#### Step 8: Cost and heap

`LaminartStepBenchmark` at K = 2 and 12 on 20 x 48 and 12 x 52: ms per step and retained
heap per circuit. The thread count for Phase 3 is set from it (at most 8, heap under 12 GB). If construction alone takes over 2
GB per circuit, `orientedRows` moves to primitive arrays (output identical, pinned by Step 1's hash).

#### Step 9: Sequential stopping rule in the kit harness

The Phase 3 stopping rule (looks at 8, 16, 24, 36; curtailment for pass proportions; O'Brien-Fleming-type Lan-DeMets
boundaries and binding conditional-power futility for intervals) goes into the capability harness as a selectable rule, with
the kit's existing 12-then-12 rule kept as the default so earlier runs reproduce. Tests first: curtailment decisions at each look
against a brute-force enumeration of the remaining outcomes; boundary values at the four looks against published O'Brien-Fleming
tables to three digits; overall type I error at alpha 0.05 within Monte Carlo error over 20,000 simulated null runs at a fixed
seed; the default rule reproduces the core5-cg4 C2b record (n = 36) exactly. ANCOVA: the adjusted estimate and interval against reference values from an independent
least-squares solve, computed once and stored in the test, to six digits; per-contrast stopping against a scripted sequence of looks.

### Phase 2: Calibration (declared above)

1. K = 2 `core5-cg4`: Re mu on the blank and line scenes, and the V2-only diagnostic. Also at perturbation 1e-3 to check A4;
   the two must agree to 10%.
2. K = 12 at A_m = 2.5: the same, plus the uniform-start decay and the isolated-element diagnostic.
3. If the target is missed: bisection on [2.5, 10].
4. Record A_m, mu2, mu12 and the uniform-start end in the README before Phase 3.

### Phase 3: Capability runs, in this order, on lab-m

Setting `core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=12,am=<calibrated>`. Bars as the kit
already defines them, unchanged: C1 to C4 seed 1, cap 36 stimuli, sampling by the stopping rule below (not the kit's 12-then-12 rule), exact
95% lower bound at least 0.70 for pass proportions; C2b `c2b3` seed 2001 (the stimuli of the K = 2 and K = 6 runs, so the three
are paired), response the larger [z]+ over the 12 V2 planes, the three paired t intervals, stopping as below. Readouts as jho: C2a and C3 read plane K/2 = 6, C4 planes 0 and 6, C1 starts drawn as the two-plane draws on 12 planes.

Stopping rule (replaces the kit's 12, 12 more, cap 36 rule for this RDR's runs only; declared before any K = 12 run). Looks at
n = 8, 16, 24 and 36 stimuli, drawn by index from the same seeds, so a longer run contains the shorter one.

- Pass-proportion bars (C1, C2a): deterministic curtailment. Stop at a look when the verdict at n = 36 is already decided:
  when even passing every remaining stimulus cannot lift the exact 95% lower bound to 0.70 (not met), or when failing every
  remaining stimulus cannot drop it below 0.70 (met). The verdict is the one the full 36 would give.
- Interval bars (C2b's three paired intervals, C3's ratio): group-sequential with O'Brien-Fleming-type boundaries from the
  Lan-DeMets spending function, overall two-sided alpha 0.05 per interval across the four looks. Met at the first look whose
  boundary-adjusted interval clears its bar; not met at the first look whose adjusted interval lies wholly on the wrong side.
- Futility (C2b and C3 only, binding): at looks 8, 16 and 24, stop as not met when the conditional power to clear the bar by
  n = 36, computed under the effect estimated so far, is below 0.10.
- Sizing check: on `core5-cg4` at K = 2 the old C2b measure's paired 30-60 difference has a standard deviation of about 0.018
  (interval half-width 0.0061 at n = 36). The c2b3 measure stopped at n = 12 and gives no 30-60 spread, so this is an estimate
  borrowed from the older measure; look 1 replaces it. With that spread, n = 36 detects a true 30-60 difference of about 0.009 at 80% power; a smaller true
  effect is not distinguishable from zero within this RDR's budget, and the record says so rather than extending the cap.
- Each bar's README entry records the look at which it stopped, the boundary used and the conditional power at that look.

Earlier K = 2 and K = 6 results used the old rule and stand as recorded; their intervals are not recomputed.

Further statistical measures, declared with the stopping rule:

- No multiplicity correction across C2b's three intervals. C2b is met only when all three clear, an intersection-union test,
  which is valid at level 0.05 with each interval at 0.05. A Bonferroni split would cost samples and protect nothing.
- Per-contrast stopping. Each of C2b's three intervals stops at its own boundary. Once gain(0) > 0 and gain(0) - gain(30) > 0
  have both been decided met, later stimuli run only beta = 30 and 60 (four settles instead of six); once any interval is decided
  not met, C2b stops. An interval decided not met ends the bar, so no contrast is run past the point where the verdict is fixed.
- Covariate adjustment (ANCOVA on each paired contrast). Covariates fixed now, all known before any K = 12 run: the stimulus
  strength (U[0.10, 0.30]), the number of distractor centres within 12 cells of a path centre, and the same stimulus's contrast
  at K = 2 (measured for stimuli 0 to 11 in the K = 2 c2b3 run; stimuli 12 to 35 are run at K = 2 once, before Phase 3, at K = 2
  cost). The adjusted mean difference and its t interval
  (n - 4 degrees of freedom) replace the unadjusted ones at every look. Variance falls by the squared multiple correlation; with
  no correlation the cost is three degrees of freedom. The unadjusted interval is reported beside it.
- Pairing is kept as it is: collinear and staggered arms share every distractor raster, and the three angles share the
  distractor field, so each contrast is within stimulus.
- Calibration (Phase 2): the leading eigenvalue is computed by Arnoldi iteration (k = 8 Krylov vectors on the same
  Jacobian-vector products the power iteration would use), warm-started from the previous bisection point's eigenvector, in
  place of 40 rounds of plain power iteration. Step 7's synthetic tests apply to it unchanged. This cuts the products needed
  roughly by the ratio of the gap between the two leading eigenvalues; it changes no target.

Considered and not used: stratified or Latin-hypercube stimulus draws (they would replace the seed-2001 stimuli and lose the
pairing with K = 2 and K = 6); antithetic mirrored stimuli (the circuit is mirror-symmetric, so a mirror gives no new
information); coarser integration as a multilevel control variate (it changes the measure's settled state); a Bayesian
sequential rule (no cheaper than the group-sequential one at equal error rates, and harder to state before the run).

1. C1 alone. If not met, stop Phase 3 (Failure readings).
2. C2a, C3, C4, as three concurrent jobs.
3. C2b, only if C1 to C4 are all met. Diagnostics with it: path elements' V2 response by plane, collinear and staggered, per beta.

K = 2 is not rerun; its results stand because the circuit is bit for bit the same (Step 1).

### Phase 4: Fallback (only on a declared failure)

Add Li's normalization N (`ln=2.0`) with A_m at its Phase 2 value. Re-run the calibration as a check, with nothing free: if it
misses, stop. If it passes, run Phase 3 once more in the same order. No other variant.

### Phase 5: Records

README capability section with the declaration (copied from this RDR before Phase 2), every result, costs; scoreboard row; the
two doc corrections in References; post-mortem.

#### Failure readings, fixed now

- All of C1, C2a, C3, C4 and C2b met at K = 12 (or after the fallback): the capability bar is met on one setting, with the
  departures in the provenance table.
- Calibration misses with no A_m in [2.5, 10]: Phase 4. If Phase 4's check misses too: recorded as "K = 12 with these terms has
  no stable operating point at `core5-cg4`"; stop.
- Any of C1 to C4 not met: Phase 4, once. If still not met: recorded with the numbers; C2b not run; stop.
- C2b gain(0) not above zero: recorded as "the K = 12 kernel does not integrate at this geometry"; stop. The fallback is not
  used: normalization adds no collinear support.
- C2b gain(0) and gain(0) - gain(30) above zero, gain(30) - gain(60) not: recorded as the K = 12 circuit's limit with these
  kernels, with the Step 4 support diagnostic beside it; no variant (no other lambda, mu, A_m or K).
- In no case are the C2b criteria, the C1 to C4 bars, the seeds or the `core5-cg4` levers changed.

### Day 2 Operations

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| Run outputs under `docs/laminart/capability/out/` (`rdr101-*.txt`) | In scope (git) | README | N/A | Re-run from the launcher script and commit | git |

### New Dependencies

None.

## Test Plan

- **Scenario**: K = 2 through the new code paths — **Verify**: pinned state hash unchanged; same objects returned.
- **Scenario**: K = 12 filter shape and tuning — **Verify**: moment ratio 9 (2%); 30-degree response at most 0.6 of aligned.
- **Scenario**: Cross profiles — **Verify**: same-plane weights printed exactly; cross mass equals the print's (1e-6); peak at the perpendicular.
- **Scenario**: H at the C2b geometry — **Verify**: collinear > 30 opposite > 60 opposite; same-sign below 1e-3; circuit H sum equals the hand sum.
- **Scenario**: Competition and fallback in eq 20 — **Verify**: scratch value, one-step dz and analytic equilibrium to 1e-6, 1e-6 and 1e-5.
- **Scenario**: Power iteration — **Verify**: synthetic real, complex and unstable spectra to 5%; two amplitudes agree to 10% on the kit.
- **Scenario**: Unsupported K or misplaced options — **Verify**: exceptions, not silent fallbacks.
- **Scenario**: Calibration and bars — **Verify**: as declared in Phases 2 and 3, against the failure readings.

## Validation

### Testing Strategy

1. **Scenario**: Phase 1 unit and solver tests on the production classes.
   **Expected**: all pass on lab-m with the packages' tests.
2. **Scenario**: Phase 2 calibration.
   **Expected**: an A_m in [2.5, 10] meets the declared target, or the declared failure path.
3. **Scenario**: Phase 3 bars.
   **Expected**: each bar met or not by its existing rule; the reading follows the failure readings above.

### Performance Expectations

Measured costs are in R2; estimates here are inferred and Phase 1 Step 8 replaces them. Per circuit step, K = 12 against
K = 6: twice the cells; W+ and W- about the same taps per cell once cross weights under 1e-3 are dropped (six source planes
in both); H two to three times the taps (cross-plane co-circular terms); a new competition sum of about 300 taps per cell (12
planes, 5 x 5); 24 front-end filters of radius 5. That gives 2 to 4 times K = 6 per step. Settling time is unknown; the K = 6
runs mostly sat on a saturated state, and some hit the C1 cap of t = 1500.

Per bar at K = 12 on lab-m (8 threads, half of jho's 16), from the K = 6 times in R2 times 2 to 4, times 2 for threads where
samples run in parallel: C1 3.2 to 6.4 h; C2a 0.5 to 1 h; C3 5.3 to 10.7 h at n = 36; C4 1.6 to 3.2 h (five stimuli, threads do
not help); C2b 19 to 38 h at n = 24 and 29 to 57 h at the cap of 36. Calibration: each eigenvalue is about 55,000 steps on 12 x
52 (settle plus 40 rounds of 1000), roughly 35 to 70 minutes at K = 12 (from C2a's K = 6 rate of at most 18 ms per step per
thread: 12 samples of up to 25,000 steps in 460 s on 16 threads); two scenes and up to six bisection points run as concurrent
jobs. K = 6 times were taken on a loaded chas, so these are upper-side figures. Wall time for the declared set, with C2a, C3 and
C4 concurrent: about 1.2 to 3.3 days, most of it C2b. With the stopping rule above, C2b stops at n = 8 or 16 when it fails
early or passes clearly, about 6 to 13 h; it reaches 36 only when the effect sits near the boundary. C1 and C2a stop as soon as
curtailment decides them.

## Finalization Gate

### Contradiction Check

No contradictions found between research findings, design principles, and proposed solution. Two tensions are recorded
instead. RDR-100 says figure values are never fitted; the one free gain here, A_m, is set by a stability target, not by any
bar or figure, and only upward from its printed value. R&G's text calls the simple-cell kernel elongated while their eq 10 is
round; the K = 12 filter follows the text with a borrowed ratio, and K = 2 keeps the equation.

### Assumption Verification

A1, A4 and A5 are verified by Phases 1 and 2 as spikes; their failure paths are declared. A2 and A3 are source searches in T3
and are prerequisites to Phase 1 Step 4. None is verified at drafting.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `LaminartOrientations.kernels`, `tMatrix`, `turned` | lamina (main) | Source Search |
| `LaminartCircuit` constructor, `sums`, `layers` | lamina (main) | Source Search |
| `LaminartFrontEnd.doog`, `feedback`, `simpleCells` | lamina (main) | Source Search |
| `Rdr098Stability.Stepper`, `Linear` | lamina (test) | Source Search |
| `LaminartCapabilityKit.Kit`, `drive` | lamina (test) | Source Search |

### Scope Verification

The Minimum Viable Validation (calibration passes, then C1 met at K = 12) is Phase 2 and Phase 3 step 1. Both are in scope and
run before C2b.

### Cross-Cutting Concerns

- **Versioning**: N/A (library-internal; K = 2 behaviour pinned).
- **Build tool compatibility**: N/A.
- **Licensing**: N/A; SPDX headers as the files already carry.
- **Deployment model**: N/A.
- **IDE compatibility**: N/A.
- **Incremental adoption**: K = 2 is the default everywhere; K = 12 is reached only through the setting key.
- **Secret/credential lifecycle**: N/A.
- **Memory management**: Phase 1 Step 8 measures heap per circuit and sets threads; primitive-array row construction if
  construction exceeds 2 GB per circuit.

### Proportionality

The provenance table and the failure readings carry the decision; the alternatives are kept short. The cost section is
estimate-heavy by necessity and is replaced by Step 8's numbers before Phase 3.

## References

- Raizada, R. D. S. and Grossberg, S. (2001), Visual Cognition 8: eqs 1-23, Figs 7-8 (TR-00-008 chunks b43b18e8, 0420d310).
- Ross, W. D., Grossberg, S. and Mingolla, E. (2000), Neural Networks 13:571: eqs 23-26, Table 4 (907636ed, f517d459).
- Gove, A., Grossberg, S. and Mingolla, E. (1995), Visual Neuroscience 12:1027: eqs 30-37 (9e38fdbc).
- Bhatt, R., Carpenter, G. A. and Grossberg, S. (2007), Vision Research 47:3173: A.18-A.29 (e4b1e9a1, 1a66fdf0, edb93192,
  56e01e14, 6569cd2b, ccc030fa, 495674a4).
- Grossberg, S. and Mingolla, E. (1987), Competition II, A5-A7 (fca0cc01).
- Grossberg, S. and Williamson, J. R. (2001), T+ tracking H (c414c014).
- Grossberg, S. and Huang, T.-R. (2009), ARTSCENE eq 7 (69626701).
- Li, Z. (1998), Neural Computation: eqs 3.1-3.7, A.1-A.6, lambda^1 (27825c5c, df7126a1, 2e40fb36, f8eb51eb, c9c89787, 5ac1b0fa, 261423b3).
- Hansen, T. and Neumann, H. (2008), J Vis 8(8):8: eq 13, sigma_o (2ff54ef6).
- Field, D. J., Hayes, A. and Hess, R. F. (1993) (ee398c5e); Yen, S.-C. and Finkel, L. H. (1998) (5c53cd8f, 2e931365).
- T3 notes `laminart-c2b-synthesis-2026-12-11`, `laminart-orientation-and-contour-integration-corpus-2026-12-11`,
  `contour-integration-models-outside-literature-2026-12-11` (art-architecture).
- Code: `LaminartOrientations.java`, `LaminartCircuit.java`, `LaminartFrontEnd.java`, `LaminartLattice.java`; test side
  `LaminartCapabilityKit.java`, `LaminartC2bRedraw.java`, `Rdr098Stability.java`; kernel files under
  `src/test/resources/com/hellblazer/lamina/cortical/laminart/kernels/`.
- Records: `docs/laminart/capability/README.md` (C1-C4, `c2b3`, jho), `out/jho-*.txt`, `out/c2b3-core5-cg4.txt`; RDR-095 to RDR-100.
- Doc corrections to make in Phase 5: the capability README's 40 x 96 reach argument names W+ where the bipole kernel is H (R4);
  `docs/laminart/README.md` still says lamina-jho is running with no result recorded.

## Revision History

- 2026-12-11: drafted.
