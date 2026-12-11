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

Notation. R&G's circuit has two areas, V1 and V2, each with a layer 4 and a layer 2/3, fed by an LGN stage and a front-end
oriented filter (eq 10). In layer 4, y is the excitatory cell and m the inhibitory interneuron; W+ is the kernel from the
front end onto layer 4 (eq 18) and W- the kernel between layer 4 interneurons (eq 19). In layer 2/3, z is the pyramidal
cell, s its inhibitory interneuron, H the horizontal kernel by which pyramids excite each other and the interneurons, F(z) =
[z - Gamma]+ the output signal with threshold Gamma, and T+ and T- the interneuron kernels (eqs 20-21); psi is the shunting
floor in eq 20. A bipole is a cell, here the layer 2/3 pyramid, that fires for a boundary only when its two flanks along its
axis both get support; H plus T+ give R&G's pyramids that property. A lever is an `Options` field moved off print; `core5-cg4`
is the setting with five levers that holds C1 to C4. The kit is the production FP32 circuit and its harness; a settled state is
where the kit's `drive` stops. lamina-jho is the bead and commit (38a5b80) that ran K = 6. lab-m, lab-l and lab-remote are the
lab's job classes and launcher (Technical Environment). Terms used only in the statistics (Phase 3) are defined there.

### Enumerated gaps to close

#### Gap 1: Two orientation planes cannot carry the 30-against-60 comparison C2b asks for

On two planes a bar at 30 degrees and a bar at 60 degrees project onto the same two planes with their weights swapped, so the
circuit sees them as mirror images about 45 degrees. At `core5-cg4` the isolated 30 and 60 degree elements give matched V2
responses and the 30-60 pairing comes out reversed (R1). The capability is real in people (Field, Hayes and Hess 1993:
detection falls as the angle between path elements grows, R6), and no Grossberg-school paper argues it at K = 2. The fix is
more planes; what it must deliver is C2b met with C1 to C4 kept.

The causal claim here is untested. The mirror argument is about isolated elements; the failing measure is the contour gain,
and the collinear and staggered path layouts are not mirror images of each other, so the reversal could have another cause.
This RDR does not isolate K: the K = 12 circuit changes five things at once (Approach), so a pass will not say which of them
mattered, and a failure will not say that K was not the cause.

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
cell to off-axis neighbours whose orientation fits a smooth curve through both (R5). The port has none, and neither does the
Grossberg school's printed K = 12 laminar kernel at its printed scale (RGM eqs 21-22 and 26, R5, R11), which is about three
cells wide.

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
hellmini. The isolated element's V2 response is 0.2294 at 30 degrees and 0.2304 at 60, nearly symmetric about 45. The
interval half-widths (0.0054, 0.0061, 0.0067) with t(11) = 2.201 imply per-stimulus standard deviations of the three paired
differences of 0.0085, 0.0096 and 0.0105 (computed here). These are the SDs the Phase 3 sizing uses.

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

- Ross, Grossberg and Mingolla 2000 (RGM), the laminar V1/V2 model at 12 orientations. Eq 26 (907636ed) prints Z_mnok =
  sgn{m} exp{-beta (m^2 + n^2)} exp{-mu (n / m^2)^2} cos^lambda((k - o) pi / K - sgn{m} arctan(2n / m, m)), a leading sgn(m)
  and a two-argument arctan. Table 4 (f517d459): lambda 90 (orientational blur), mu 11 (curvature blur), beta 0.8 (distance
  blur), C_L 10 (bipole length), C_W 2 (bipole width), G 2.0, T 1e-5. Eqs 21-22 (ee7db3b4) use Z with scaled indices: the
  short-range bipole h^s = g sum_mno f(V^3_{i+m, j+n, k+o}) Z_{20m/C_L, 20n/C_W, o, k} and the long-range bipole h^l = sum_mno
  [V^3_{i+m, j+n, k+o} - T]+ Z_{2m/C_L, 2n/C_W, o, k}. The text (382bfe05): "The indexing of Z is scaled by C_L and C_W in
  Eqs. (21) and (22) as a way of specifying bipole length and aspect ratio", and the values "generate a 10-1 range of sizes".
  So at long range a lattice displacement (m, n) enters eq 26 as (m/5, n): the along-axis index is shrunk fivefold and the
  across-axis index is not, and beta 0.8 then gives a kernel about 12 cells long and about 3 wide (exp(-0.8 n^2) is 0.04 at
  n = 2). RGM call the kernels "narrow and biased along the positions that are aligned" (382bfe05). The scale is
  anisotropic and enters the curvature term and the arctan, not only the distance term. Eq 23 (907636ed): layer 2/3
  inhibition is a recurrent orientation-sharpening term over orientation offsets plus disynaptic inhibition D. Solved by
  iterated equilibria, not ODEs (T3 corpus note). The cos^lambda term with lambda 90 is close to a Gaussian in angle with SD
  1/sqrt(90) = 0.105 rad (6.0 degrees). Three print details are read here, not assumed. With lambda 90 even, cos^lambda has
  period pi, so the two-argument arctan (which differs from the one-argument one by 0 or pi) gives the same weight. In eq 22
  the sum runs over V^3_{k+o} while Z carries (o, k), so o is the source's orientation offset, and the (k - o) of eq 26 is
  read as the orientation difference between source and target (A3). The sgn(m) inside the cosine, taken literally, makes
  the m < 0 flank prefer the mirror image of the co-circular orientation; the kernel is then not symmetric under the half
  turn (computed here; R11 gives the cost).
- Mingolla, Ross and Grossberg 1999 (SAR boundaries) reuse the kernel (078f16a9, eq 24, the same form with sgn{m} and the
  two-argument arctan) with scaled indices z_{2m/C_lg, 2n/C_wg, o, k} at three scales, and split the two flanks by the sign
  of z: h^r takes [z]+ and h^l takes [-z]+ (eqs 22-23). The leading sgn(m) is a flank label there.
- Gove, Grossberg and Mingolla 1995, K = 12, eqs 34-37 (9e38fdbc, d8690e11), on raw lattice offsets with no scaling:
  Z = sgn(p - i) exp(-(D - rho)^2 / 2 s1^2 - F^2 / 2 s2^2 - (r pi / K - F)^2 / 2 s3^2), D the distance, F = tan^-1((p - i) /
  (s - (q - j))) the tangent at the source of the circle through the target tangent to its axis (radius s, eq 37), rho 10, s1 4,
  s2 0.3 rad, s3 0.1 rad. s3 agrees with RGM's lambda 90 to within 5%. F is a one-argument arctan, so a tangent of 120 degrees
  reads as -60: a co-circular pair at a position angle of 60 degrees gets the same F^2 penalty as one at 30 (R11).
- Bhatt, Carpenter and Grossberg 2007, O = 12. Bipole ODE A.21 (e4b1e9a1): dz/dt = -z + (1 - z)(lambda_z [v - gamma]+ +
  beta_z [h^L - gamma]+ + beta_z [h^R - gamma]+) - (1 + z)(m + g^L + g^R), beta_z 7.5. Half-kernel A.23 (1a66fdf0, edb93192):
  distance, lateral and orientation Gaussians, the orientation term exp(-(2 pi r / O - K)^2 / (2 psi_z^2)) with psi_z = 1e-4.
  Layer 2/3 orientation competition A.28 (56e01e14): m = A_m sum_pqr [z - gamma_m]+ L, A_m = 2.5, gamma_m = 0.005, L from A.19
  with omega_m = 2.5 and spatial SD sigma_m(s) = 1, 2, 3. A.19 (6569cd2b): L = A_v exp(-(O/2 - min(|r - k|, O - |r - k|))^2 /
  (2 omega^2)) G, peaked at the perpendicular orientation, the orientation part normalized to sum 1; at layer 4 omega_v = 0.84
  (A.18-A.20, ccc030fa). The spatial kernel G is A.3 (adeb02a1): G = (1 / (2 pi sigma^2)) exp(-((p - i)^2 + (q - j)^2) / (2
  sigma^2)), normalized to unit sum, so A_m multiplies a sum-normalized pool. A.19 prints min(r - k, O - r + k) without an
  absolute value; this RDR reads it as min(|r - k|, O - |r - k|), the circular distance. Interneurons A.29 (495674a4): left and right flanks inhibit each other (C_g 7.5) so the total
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
36.9 degrees and a centre distance of 10. Bars have half length 2 and half thickness 1, drawn at 8 x 8 subsamples per pixel
(`LaminartC2bRedraw.java:45`, `:110-134`), so the cells of two neighbouring bars lie from about 5 to 11 apart in the
collinear arm and from about 7 to 13 apart in the staggered arm.

R11. H support at the `c2b3` geometry, computed here (Python in the session scratchpad, no circuit; inferred, not measured).
Each interior path element gets support from its two path neighbours. A neighbour's support is the sum, over the cells of
the two rendered bars, of target coverage times source coverage times the kernel weight at their displacement, divided by
the target's coverage, with each element's activity in the plane of its own orientation (0, 30 and 60 degrees are exact
planes at K = 12). The radial factor is h(d), R&G's Fig 8 centre column by distance (V2: entries 62 to 11 over d = 0 to 9,
`h-v2-r1-k1.txt`; V1 to d = 7). Values are relative to the collinear arm at 0 degrees, signs averaged (half the pairs
opposite-sign). C_beta is collinear-arm minus staggered-arm support, the H analogue of the contour gain.

| V2, cell pairs | col 30 | stag 30 | col 60 | stag 60 | C30/C0 | C60/C0 |
| --- | --- | --- | --- | --- | --- | --- |
| RGM eq 26 at the printed long-range scale (m/5, n), times h(d) | 0.001 | 0.014 | 0.000 | 0.000 | -0.013 | 0.000 |
| RGM eq 26 printed whole (beta, scale (m/5, n), no h(d)) | 0.000 | 0.011 | 0.000 | 0.000 | -0.011 | 0.000 |
| RGM eq 26 with isotropic scale (m/5, n/5), times h(d) | 0.009 | 0.044 | 0.000 | 0.000 | -0.034 | 0.000 |
| Gove eq 34, lattice cells, own distance term | 0.001 | 0.137 | 0.010 | 0.114 | -0.136 | -0.104 |
| RGM eq 26 on lattice cells, half-turn reading, times h(d) | 0.257 | 0.046 | 0.000 | 0.000 | 0.211 | 0.000 |
| same, literal sgn(m) inside the cosine | 0.129 | 0.045 | 0.062 | 0.014 | 0.083 | 0.048 |

Centre to centre (bar centres as points, V2), the last kernel but one gives a 30-degree opposite-sign pair 0.18 of the
collinear weight and a 60-degree pair 6e-16; at the printed scale the 30-degree pair gets 6e-24. Spreading each source
element over planes by the ratio-3 front-end tuning of R7 (1, 0.78, 0.50, 0.32, 0.19 at 0 to 60 degrees off) raises the chosen
kernel's C30/C0 to 0.42 with C60/C0 at -0.003; V1 gives 0.21 (one plane) and 0.42 (tuned) as well. Three things follow. The
printed RGM kernel at its printed scale gives no 30-degree support in the collinear arm and some in the staggered arm, so its
H contrast at 30 degrees is negative. Gove's kernel favours the staggered arm at both angles, because a parallel pair 37
degrees off axis has a small tangent. Only eq 26 read on lattice cells grades 0 above 30 above 60. Centre to centre, H
cannot reach the staggered arm (distance 10 against reach 9 in V2 and 7 in V1); at the cell level it does, through the
same-sign 30-degree pairs (0.046 of the collinear weight in V2, 0.018 in V1).

R12. The sequential design's numbers, computed here (Python, fixed seeds; recursion for the boundaries, simulation for the
rest). Lan-DeMets O'Brien-Fleming-type spending in the two-sided form alpha(t) = 2 - 2 Phi(1.960 / sqrt(t)), at information
fractions 8/36, 16/36, 24/36 and 1, gives z boundaries 4.158, 2.941, 2.429, 2.017 (nominal two-sided p 3.21e-5, 3.27e-3,
1.51e-2, 4.37e-2), the critic's values. The same recursion with the one-sided-per-side form (gsDesign's sfLDOF at one-sided
0.025) gives 4.613, 3.166, 2.524, 1.994 here, and 4.333, 2.963, 2.359, 2.015 at equal spacing, which matches that form's
usual tabulation as recalled (not read). The nominal p values converted to t quantiles at each look's df (7, 15, 23, 35)
are 9.399, 3.493, 2.625, 2.092; on paired t statistics from normal null data they give a two-sided type I error of 0.0511
(10^6 runs, seed 101001), and raising the last boundary to 2.105 brings it to 0.050. Normal-scale boundaries used on t
statistics give 0.069, as the critic found. With t(5)-distributed differences the t-quantile rule gives 0.048. For pass
proportions, the exact (Clopper-Pearson) two-sided 95% lower bound at n = 36 is 0.705 at 31 passes and 0.672 at 30, so a
pass needs 31 of 36; with 5 failures allowed, not met is decided at 2 or fewer passes of 8, 10 of 16, 18 of 24, matching the
critic's figures. Power was simulated on normal paired differences at the R1 SDs, 10^5 runs per row (Phase 3 tables).

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `LaminartOrientations` (main) | Yes | 2/K on W+, W-, T, eqs 6-7; cos^2 blend; H same-plane only and unscaled; K = 2 returns the printed objects (`:72`, `:88`). |
| `LaminartCircuit` (main) | Yes | Eq 20 inhibition list has one term, T+ s (`:225`); H built r == k (`:246`); T from `tMatrix` (`:152-153`); rejects K < 2 (`:147-150`). |
| `LaminartFrontEnd` (main) | Yes | Round DOOG, sigma2 0.5, radius 3 (`:44`, `:46`, `:86-91`); 2K filters (`:63-70`); eq 12 pools k and k + K (`:155-162`). |
| `LaminartCapabilityKit` (test) | Yes | Builds K planes from the setting (`:64-70`); C1 starts at K != 2 run the same draw procedure over all K planes (`:163-172`); C4 reads planes 0 and K/2 (`:422-423`); rate tolerance 1e-5 (`:37`). |
| `Rdr098Stability` (test) | Yes | `Stepper` interface (`:64`) over m, z, s; the `Copy` stepper is FP64-only (`:232`); no kit stepper exists. |
| `LaminartCapability` (test) | Yes | `perturbStart` speckle sets a quarter of the cells of every plane (`:528-537`), so a K = 12 C1 start has about six times the active cells of a K = 2 start. |
| T3 `knowledge__art-papers` | Yes | Kernels and constants in R5, R6, R8. Read since the draft: RGM eqs 19-22 (ee7db3b4) and the scaling text (382bfe05); MRG 1999 eqs 22-24 (078f16a9); Gove eqs 34-39 (9e38fdbc, d8690e11); Bhatt A.3 (adeb02a1). Not read: Li's derivation of lambda^1 < 2. |

### Key Discoveries

- Documented: the jho K > 2 circuit cuts same-plane inhibition to 2/K and leaves the only lateral excitation whole (R3).
- Documented: the port's H is line-shaped and same-plane only, so at K > 2 it cannot link a bar to off-axis neighbours (R3, R4, R10).
- Documented: the printed K = 12 orientation tolerances agree: RGM lambda 90 is an SD of 0.105 rad, Gove s3 is 0.1 rad (R5).
- Documented: Bhatt's psi_z = 1e-4 rad admits only exact lattice matches; on a pixel grid with continuous angles almost no
  offset matches exactly, so the kernel would be nearly empty off the axis (R5; the consequence is inferred).
- Documented: R&G's text says the simple-cell kernel is elongated; their eq 10 is round (R5).
- Documented: RGM's eq 26 enters eqs 21-22 with scaled, anisotropic indices, (m/5, n) at long range (R5). The draft's
  assumption that (m, n) are lattice cells (old A2) is contradicted by the print.
- Computed: at its printed scale the RGM kernel gives the `c2b3` 30-degree pairs no support in the collinear arm and some in
  the staggered arm; Gove's kernel favours the staggered arm at 30 and 60 alike; only eq 26's angular factors read on lattice
  cells grade 0 above 30 above 60, with C30/C0 0.21 (0.42 with front-end spread) and C60/C0 about 0 (R11). No printed
  Grossberg-school kernel grades this geometry at its printed scale.
- Computed: centre to centre H cannot reach the staggered arm (10 against 9 and 7); cell to cell it reaches it through the
  same-sign 30-degree pairs, which lie 6.9 degrees off the 36.9-degree joining line (R10, R11). That is the asymmetry the
  measure carries at K = 12: the collinear arm is supported through its opposite-sign pairs, the staggered arm through its
  same-sign pairs, and at 60 degrees neither arm gets H support, so gain(60) from H is about zero by construction.
- Documented: C1's speckle start fills a quarter of every plane, so C1 at K = 12 starts from about six times the active cells
  of K = 2, and cross-plane H and competition see all of them. C1 at K = 12 is a harder test than at K = 2; a C1 miss alone
  does not show that the circuit has no stable operating point.

### Critical Assumptions

- [ ] A1. The jho saturation is caused, at least in large part, by the 2/K mass rule and the K > 2 circuit built without it
  has a stable rest at `core5-cg4` with the A_m below — **Status**: Unverified — **Method**: Spike (Phase 2: the leading
  eigenvalue on the line scene against K = 2, and settling from a family of saturated starts on the blank and line scenes)
- [x] A2. RGM eq 26's (m, n) are lattice cells, so mu = 11 applies on our grid unscaled — **Status**: Contradicted by source
  — **Method**: Source Search. RGM eqs 21-22 (ee7db3b4) scale the indices to (20m/C_L, 20n/C_W) and (2m/C_L, 2n/C_W), and
  382bfe05 says so in words (R5). Replaced by the engineering decision in the provenance table: eq 26's angular factors are
  evaluated on lattice cells, a recorded departure from the printed scale, chosen on geometry (R11) before any circuit run.
- [x] A3. The (k - o) of eq 26 is the orientation difference between source and target, and the internal sgn(m) is read so
  that the kernel is symmetric under the half turn — **Status**: Reading recorded — **Method**: Source Search (eq 22's sum over
  V^3_{k+o} with Z carrying (o, k), ee7db3b4; MRG eqs 22-24, 078f16a9). The print is ambiguous on both; the Step 4 test asserts
  the mirror and half-turn symmetries this reading implies. R11 gives the literal reading's numbers for comparison.
- [ ] A4. Power iteration on the kit's FP32 integrator resolves the leading growth rate to 10% at perturbations of 1e-4 when
  the per-round decay is kept above the FP32 floor (Calibration) — **Status**: Unverified — **Method**: Spike (Phase 1 Step 7 on
  FP32 and FP64 synthetic systems; Phase 2 compares two amplitudes)
- [ ] A5. A K = 12 circuit on a 20 x 48 C2b canvas fits 8 threads in lab-m's 16 GB — **Status**: Unverified — **Method**:
  Spike (Phase 1 Step 8 measures heap per circuit)
- [ ] A6. The calibration target is monotone in A_m: if it is met at some A_m it is met at every larger A_m up to 10 —
  **Status**: Unverified — **Method**: Spike (Phase 2 tests both ends before bisecting and verifies the accepted value from a cold
  random start; a contradiction is handled as declared in Calibration)
- [x] A7. Bhatt's A_m multiplies a sum-normalized spatial pool, so 2.5 carries over to a unit-sum G_1 without a 2 pi sigma^2
  factor — **Status**: Verified — **Method**: Source Search (A.3, adeb02a1, prints the 1/(2 pi sigma^2) factor)
- [ ] A8. The expected 30-60 contour-gain separation scales with the H support contrast: E = g0 (C30 - C60) / C0, with g0
  the measured gain at 0 degrees — **Status**: Unverified (a linear proxy, inferred) — **Method**: none in this RDR; it is used
  only for the go/no-go before the C2b budget is spent, and the README records it as a proxy

## Proposed Solution

### Approach

K = 12, with four changes to the K > 2 construction and one new term, and K = 2 left exactly as printed:

1. Same-orientation weights at their printed K = 2 values; cross-orientation weights redistributed, not scaled; no 2/K
   anywhere.
2. H at K = 12 from R&G's printed radial profile times RGM eq 26's orientation-and-direction term and curvature term,
   evaluated on lattice cells rather than at RGM's printed index scale (an engineering departure, R11).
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
| H (eq 20, eq 21's drive) | printed, same plane only | h(d) c(r, k, m, n), r and k any planes, (m, n) the displacement along and across the target's axis in lattice cells | Print for h(d), the centre column of R&G Fig 8 by distance (linear in distance between integer cells), which takes the place of eq 26's distance factor and of C_L; borrowed for c: RGM eq 26's cos^90((theta_r - theta_k) - arctan(2n/m)) times exp(-11 (n/m^2)^2), with the m = 0 column taken as the limit (n = 0: factor 1; n != 0: 0). Readings: the leading sgn(m) is a flank label (MRG eqs 22-23) that R&G's single H does not use, so both flanks are positive; the two-argument arctan equals the one-argument one under the even power 90; the internal sgn(m) is dropped so the kernel is half-turn symmetric (A3). Engineering: (m, n) in lattice cells, isotropic, in place of RGM's printed (2m/C_L, 2n/C_W) = (m/5, n), which leaves a kernel about three cells wide with no 30-degree support at this geometry (R11); no bilinear rotation of H; weights below 1e-3 of the kernel's peak dropped; R&G's side taps (about 5% of the mass) not carried |
| Orientation competition | absent | in eq 20: inhibition (z + psi)(sum_r T+_rk s_r + m_k), m_k = A_m sum_r,pq w_m'(r, k) G_1(p - i, q - j) F(z_pqr) | Borrowed: Bhatt A.28 with A.19's L (omega_m 2.5, all r including r = k, orientation part summing to 1) and spatial SD 1 (his smallest scale), G_1 his A.3 Gaussian with unit sum (A7); reading: the signal is R&G's F(z) (eq 13, threshold Gamma) in place of Bhatt's [z - 0.005]+, because every layer 2/3 output in R&G passes through F; reading: m joins eq 20's existing shunting inhibition, the place Bhatt's A.21 puts it |
| A_m | absent | 2.5 printed, raised only by the calibration rule | Borrowed value, calibration-adjusted (Calibration below) |
| Fallback: pooled normalization | absent | in eq 20's inhibition: N = 2.0 (mean over cells within distance 2 of sum_r F(z))^2 | Borrowed from Li 1998 eq A.6; reading: shunting (z + psi) N rather than Li's additive input, to keep eq 20's bounds. Built only if Phase 4 runs |

What is not changed: every printed constant of R&G; the five `core5-cg4` levers at their values (wp 0.5254, cg 4, lambda
0.9897, tp1 0.7801, Gamma 0.2582); the stimuli, readouts and pass criteria of C1 to C4 and `c2b3` (the sampling rule and
C2b's interval multiplier change for this RDR's runs, Phase 3); attention, which R&G write per
orientation and the port replicates over every plane (`LaminartCircuit.java:292-302`).

What is deleted: the cos^2 source blend, `massScale` and every 2/K factor, and K values other than 2 and 12 (`LaminartOrientations`
throws for them). The jho K = 6 record stays in the README with its commit, 38a5b80, which reproduces it.

#### Calibration of the loop

Definitions. The settled state is where the kit's `drive` stops (largest rate of change at or below 1e-5, cap t = 2500,
dt 0.1). The leading eigenvalue mu is the eigenvalue with the largest real part of the circuit's linearization about that
state: a small push along its direction grows or shrinks like e^(Re mu t). Re mu < 0 means pushes die away. Li's lambda^1 < 2
is this condition for her two-variable cell pair (R8, inferred); our cells have five state variables in each of two areas plus
the LGN, so her number does not carry over and the general form, Re mu < 0, does.

Measurement, by power iteration on the production circuit (the only method; no Krylov or Arnoldi variant). From the settled
state, add a perturbation of largest entry 1e-4 to m, z and s of V1 and V2 (RDR-098's perturbable set and bounds rule),
drawn from a seeded random start (seed 101001); continue it and an unperturbed copy for T time units; take the difference,
record its growth factor g and ln(g)/T, rescale it to largest entry 1e-4, and repeat for 40 rounds. Re mu is the mean of
ln(g)/T over the last 10 rounds. T starts at 100 (1000 Euler steps). The FP32 kit carries state near 0.4 with a rounding
step near 3e-8, so a difference that decays below about 1e-5 is mostly rounding (inferred). The round length therefore
adapts: after each round, T for the next is min(100, 2.3 / |ln(g)/T|), floored at 1, so the difference never shrinks below
about a tenth of its starting size. The estimate is accepted when the last 10 values spread by less than 10% of |mean| or by
less than 1e-5 in absolute terms; otherwise it is undecided, and undecided counts as a miss. A complex pair (an oscillation,
Li's case) does not stop the method: the norm grows at e^(Re mu T) whatever the phase. Measured over the whole circuit (V1,
V2 and the LGN coupled), with V2 alone (V1 clamped) as a diagnostic.

Scenes. The line scene is the target: the C2a lattice, 12 x 52, one horizontal line of strength 0.2 on rows 5 and 6, no gap.
The blank scene (the C1 lattice, 12 x 36, no input, from rest) is a sanity check, not a target. Blank rest is the all-zero
state, where F(z) = [z - Gamma]+ and the Hill signals are flat, so every H, T, competition and feedback path has zero
derivative and the linearization is the leaks alone, identical at K = 2 and 12 (reasoned from eqs 13 and 20, not measured).
The check asserts mu12 = mu2 on the blank scene to 10%, which tests the measurement and nothing else. A line at 30 degrees
is a diagnostic. The reference is `core5-cg4` at K = 2 on the same scenes, measured first, in Phase 2.

Target, declared now, two parts.

1. Line eigenvalue. Let mu2 and mu12 be the K = 2 and K = 12 values on the line scene. If mu2 < 0: mu12 <= mu2 / 2 (K = 12
   may relax at no less than half the two-plane rate). If mu2 >= 0: mu12 <= mu2.
2. Start family. The linear target cannot see a second, saturated attractor, which is what the K = 6 circuit had. From each
   of five starts, the circuit is settled on the blank scene and on the line scene: m, z and s of V1 and V2 all set to 0.4,
   to 0.67 (the K = 6 stored level) and to 0.9, and the first two C1 speckle starts of the kit (seed 1, `perturbStart` type 0
   at K = 12). On the blank scene every z must end at or below Gamma by t = 2500. On the line scene the settled state must
   match the state settled from rest to 1e-3 in every z. A start that does not settle by the cap is a miss.

What may move. A_m only, upward from Bhatt's printed 2.5, to the smallest value on a grid of step 0.25 in [2.5, 10] that
meets both parts. The range: 2.5 is the print and the RDR never goes below it; 10, four times the print, is the most this RDR
will call "Bhatt's term, calibrated". Above that the competition is a different term, and the RDR prefers the declared
fallback (Phase 4) to a larger free gain. A_m multiplies a sum-normalized pool in Bhatt's print and here (A7), so the range
carries no hidden 2 pi sigma^2 unit factor. Procedure: test 2.5; if it meets the target, use it. Otherwise test 10; if 10
misses, the calibration fails (Failure readings) and Phase 4 runs with A_m = 10. Otherwise bisect between the last miss and
the last pass until they are one grid step apart, one point at a time (bisection is sequential), on the assumption that the
target is monotone in A_m (A6). The accepted A_m is then verified with a cold random start (seed 101002) for the line
eigenvalue and the full start family; if the verification misses, the accepted value counts as a miss and bisection resumes
above it. A pass at a value below a recorded miss is not looked for. The calibration never reads a capability bar.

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
Rdr101Spectrum.leading(Stepper settled, double tMax, int rounds, long seed) -> Estimate(double reMu, boolean decided, double[] history, double[] roundT)  // adaptive T
Rdr101Support.contrast(Geo g, long seed, int stimuli, OrientedWeight h, float[][] planeSpread) -> C0, C30, C60  // Step 4 diagnostic, no circuit
KitSequential  // Phase 3 stopping rule: looks, curtailment, t boundaries, design-alternative futility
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
| Capability runs | `LaminartCapabilityKit`, `LaminartC2bRedraw`, `LaminartMinimal` | Reuse; add the setting keys `am` and `ln`, the selectable sequential rule (`KitSequential`, Step 9) and the C2b go/no-go. |
| Support diagnostic | `LaminartC2bRedraw.recipe`, `patch` | Reuse the generator and renderer; add `Rdr101Support` (Step 4). |
| Step cost and heap | `LaminartStepBenchmark` | Reuse at K = 12. |

### Decision Rationale

The design follows the three things every grading model has (R5, synthesis note) and takes each from a printed K = 12 source
in the Grossberg school where one exists, keeping R&G's equations as the frame: the bipole is still eq 20's H, the competition
enters eq 20's existing shunting inhibition, and the same-orientation balance that R&G's bipole property depends on is the
print's exactly.

The bipole's angular term is the one place where no printed kernel does the job, and the decision is made on R11's numbers.
RGM's eq 26 at its printed index scale is a line about three cells wide: it gives the 30-degree pairs of `c2b3` no collinear
support and leaves the staggered arm ahead (C30/C0 = -0.013). Gove's eq 34 is co-circular but penalizes the tangent's
orientation, which folds 120 degrees onto 60, so it weights 30- and 60-degree pairs alike and again favours the staggered arm
(-0.136, -0.104). Hansen's kernel links only parallel collinear cells. Bhatt's psi_z of 1e-4 admits only exact lattice
matches. Taking any of these as printed would make the K = 12 test of C2b fail by construction, which would say nothing about
whether the circuit can grade. So the RDR engineers the angular term and records it: RGM eq 26's curvature and co-circular
factors, which grade by position angle (the approximation arctan(2n/m) of the tangent 2 arctan(n/m) is 11 degrees off at a
30-degree position and 46 degrees off at 60, and the curvature factor falls from 0.93 to 0.13), evaluated on lattice cells.
That choice keeps eq 26's printed constants (lambda 90, mu 11) and drops one printed thing, the index scale (2m/C_L, 2n/C_W);
the length that C_L sets is carried by R&G's own h(d). Of the readings tried, it is the only one that orders 0, 30 and 60
the way C2b asks (R11). It was chosen on geometry, before any circuit run, and is declared with the bars; a C2b result
rests on it, and the README will say so. A Yen-Finkel co-circular Gaussian would also grade, but it comes from outside the
school and its widths would be as much an engineering choice as the scale here.

For competition, Bhatt's A.28 over RGM's eq 23: Bhatt's is an ODE-compatible term with printed gain, profile and spatial SD,
and our circuit is integrated; RGM's model is solved by iterated equilibria.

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
- Gove 1995 eq 34 as the bipole term: a 30-degree and a 60-degree co-circular pair both get about 0.002 of the collinear
  weight, and the staggered arm's parallel pairs get 0.11 to 0.14, so its H contrast is negative at both angles (R11).
- RGM eq 26 at its printed scale (eqs 21-22): about three cells wide; C30/C0 = -0.013 at the cell level (R11).
- RGM eq 26 with an isotropic scale of 5 (the printed along-axis scale applied across too): C30/C0 = -0.034 (R11).
- K = 16 (Grossberg, Kuhlmann and Mingolla 2007): more cost, constants printed for a different model.

## Trade-offs

### Consequences

- C2b becomes testable on a circuit whose 30 and 60 degree elements lie on their own planes, with a kernel that grades them.
  The grading kernel is an engineered reading of RGM eq 26 (lattice-cell scale), not RGM's printed kernel; a C2b pass is a
  capability of that circuit, not a property of the printed Grossberg-school kernels, which do not grade this geometry (R11).
- K = 2 is untouched, bit for bit; every two-plane result stands.
- The K = 12 circuit departs from R&G by the borrowed terms and engineering choices in the provenance table, each a row; a
  reader can see which results depend on which. Five things change together, so a pass does not say which of them mattered
  (Gap 1).
- Runs cost about 2 to 4 times K = 6 per sample. The declared set takes about 2 to 4.5 days of lab time on the pass path and
  much less on an early failure (Performance Expectations).
- The K = 6 path is deleted; reproducing jho needs its commit.

### Risks and Mitigations

- **Risk**: The calibration finds no A_m that meets the target.
  **Mitigation**: Declared fallback (Phase 4), then a declared stop.
- **Risk**: The measure is asymmetric at K = 12 in a way it was not at K = 2. Centre to centre, H cannot reach the staggered
  arm (centre distance 10 against reach 9 in V2 and 7 in V1); cell to cell it reaches the staggered arm's same-sign 30-degree
  pairs (0.046 of the collinear weight in V2) while the collinear arm is reached through its opposite-sign pairs (0.257), and at
  60 degrees neither arm gets H support (R11). So gain(30) - gain(60) rests on the opposite-sign half of the collinear pairs
  and is expected to be small: R11 puts the H contrast at 30 degrees at 0.21 to 0.42 of that at 0 degrees.
  **Mitigation**: The C2b criteria are not changed. Phase 1 Step 4 computes C0, C30 and C60 on the first 36 `c2b3` stimuli
  with distractors, spreading each element over planes by the production front end's measured tuning; Phase 3 uses it in a
  declared go/no-go (A8) so the C2b budget is not spent on a separation below the minimum detectable effect.
- **Risk**: The engineered H scale (lattice cells, in place of RGM's printed (m/5, n)) is the part of the design a C2b result
  depends on most, and it was chosen knowing which reading grades.
  **Mitigation**: It is declared now, on geometry alone (R11), with no circuit run; the README records it beside any C2b
  result; no other scale is tried after a run (Failure readings).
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
unsupported K. Silent: a K = 2 change (caught by the two pinned state hashes), a kernel that is empty off the axis (caught by
the Step 4 weight assertions), a power iteration that converges to a wrong rate or to the FP32 rounding floor (caught by the
FP64 and FP32 synthetic tests, the adaptive round length and the two-amplitude check). Diagnosis: the per-plane traces of the
isolated element and of the path elements, the spectrum history with its round lengths, and the start-family end states.

## Implementation Plan

### Prerequisites

- [x] A2 and A3 settled from T3 (RGM eqs 19-26, MRG eqs 22-24), recorded in R5, R11 and the provenance table.
- [ ] RDR gated and accepted.

### Minimum Viable Validation

The calibration passes at K = 12, and C1 then holds at K = 12 on its declared bar. That is the point where jho failed; it shows
the K = 12 circuit has a stable rest from the C1 starts. The capability claim itself is C1 to C4 and C2b all met (Phase 3).

### Phase 1: Code, tests first

Each step writes its tests first, against the production classes, with quantitative asserts; then the code; then the
packages' tests (`-Dtest='com.hellblazer.lamina.cortical.laminart.*Test,CorticalStructureTest,com.hellblazer.lamina.cortical.fillingin.*Test'`)
on lab-m.

#### Step 1: K = 2 pins

Tests: `LaminartCircuitOptionsTest`'s pinned state hash passes through the new constructor with `cross == null`. That hash is a
400-step run at strength 0.25 (`LaminartCircuitOptionsTest.java:17`, `:26`), where V2's z probably never passes Gamma, so it may
not exercise the H F(z), rectified-signal and eq 20 inhibition paths this RDR edits; the same test needs strength 1 and 1500
steps for every lever to act (`:58`). A second hash is therefore pinned before any code changes, from the current HEAD: strength
1, 1500 steps, attention on, with an assert that some V1 and some V2 z exceed Gamma during the run, and it must pass unchanged
through the new constructor too. Also: a non-null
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
symmetric under the half turn and under the mirror about the target's axis (A3's reading); a plane at +a and one at -a mirror
each other; planes 0 and 6, and the 30- and 60-degree planes as lattice transposes, have equal kernel mass to float precision,
and every plane's mass is written to the test report. Centre to centre at the C2b geometry (distance 8, V2), the weights match
R11 to 1e-3 relative: a 30-degree opposite-sign pair 0.180 of the collinear weight, a 60-degree opposite-sign pair below 1e-6,
same-sign pairs below 1e-6. Then a circuit test: on a 9 x 9 K = 12 lattice with z set in two cells (a co-circular 30-degree
pair) and zero elsewhere, the H F(z) scratch at the target equals the hand sum of kernel times F(z) to 1e-6.

The support diagnostic (`Rdr101Support`, no circuit loop) computes C0, C30 and C60 as in R11 on the first 36 `c2b3` stimuli
with their distractors, in V1 and V2, with each element's activity spread over planes by the production K = 12 front end's
complex-cell response to that element (the measured tuning, not R7's), and the target plane the element's own. A unit test
first reproduces R11's interior-pair values (one plane, no distractors) to 1e-3. The ratio r = (C30 - C60) / C0 in V2 is
recorded in the README before Phase 2; Phase 3's go/no-go uses it.

#### Step 5: Orientation competition in eq 20

Tests driving `LaminartCircuit` at K = 12: with z set at one position in plane 0 only, the competition scratch at plane 6 equals
A_m w_m'(0, 6) G_1(0, 0) F(z) to 1e-6; one Euler step from a constructed state gives dz equal to eq 20 evaluated term by term
(lambda [y]+, H F(z), attention, T+ s, m) to 1e-6; on a 1 x 1 position with constant drives the settled z equals the eq 20
equilibrium (E - psi I) / (1 + E + I), with I including m, to 1e-5. The fallback term N gets the same three tests with
`normalizationGain` 2.0.

#### Step 6: Setting keys

`LaminartCapability.parse` takes `am` and `ln`; `K=12` without `am` uses 2.5; the kit harness refuses `am` or `ln` at K = 2.

#### Step 7: Power iteration

Tests on `Rdr098Stability.Linear` systems (2000 variables, seeded, FP64): leading real eigenvalue -0.01 recovered to 5%; a
complex pair -0.005 plus or minus 0.05i recovered as Re mu to 5%; an unstable +0.002 recovered with the right sign. The same
three spectra on an FP32 linear stepper (float state offset to 0.4, Euler at dt 0.1, the kit's arithmetic): recovered to 10%
with the adaptive round length. Stable-mode resolution, FP32: a leading eigenvalue of -0.2 (decay per 100 time units of
e^-20, far below the rounding floor) is recovered to 10% with the adaptive round length, and with T fixed at 100 the estimator
reports undecided or a value above -0.1, which documents the floor the adaptive rule avoids. On the kit stepper: only m, z
and s are perturbed and the equilibria are rebuilt after a set.

#### Step 8: Cost and heap

`LaminartStepBenchmark` at K = 2 and 12 on 20 x 48 and 12 x 52: ms per step and retained heap per circuit, at batch 1, 2 and
6. The circuit takes a batch (`LaminartCircuit.java:118`, `:135-145`); the kit uses 1. A C2b stimulus's six settles, or the
perturbed and unperturbed copies of the power iteration, could run as one batched circuit and share the kernel structure. If
batch 6 costs less per settle than six batch-1 circuits on the same cores, or the heap would otherwise cap the thread count,
the harness runs batched, after a test that a batched run equals the batch-1 runs member by member to float precision. The
thread count for Phase 3 is set from it (at most 8, heap under 12 GB). If construction alone takes over 2 GB per circuit,
`orientedRows` moves to primitive arrays (output identical, pinned by Step 1's hashes).

#### Step 9: Sequential stopping rule in the kit harness

The Phase 3 stopping rule goes into the capability harness as a selectable rule (`KitSequential`), with the kit's existing
12-then-12 rule kept as the default so earlier runs reproduce. Tests first:

- Curtailment for pass proportions: the decision at each look against a brute-force enumeration of the remaining outcomes;
  the thresholds come out as R12's (met only at 36 with 31 or more passes; not met at 2 or fewer of 8, 10 or fewer of 16, 18
  or fewer of 24).
- Boundaries: the z values from the spending function alpha(t) = 2 - 2 Phi(1.95996 / sqrt(t)), two-sided symmetric, at
  t = 8/36, 16/36, 24/36, 1, against a stored fixture of 4.158, 2.941, 2.429, 2.017 to three decimals. The fixture was computed
  twice, independently (the gate critic's computation and R12's recursion); before acceptance of the code it is checked once
  more against gsDesign or rpact with that spending function supplied explicitly, and the output is committed beside the test.
  The t multipliers at df 7, 15, 23 are the t quantiles of the nominal p (9.399, 3.493, 2.625), stored to three decimals.
- Type I: the final multiplier is the smallest value giving two-sided type I at most 0.05 over 10^6 normal null runs at seed
  101001 (R12: 2.105); the test reproduces it to three decimals, and a second null simulation of 200,000 runs at seed 101003
  must give at most 0.05 plus three Monte Carlo standard errors. The target is "at most 0.05", not "within error of 0.05",
  because futility only removes rejections; type I is computed without futility (futility is non-binding for it).
- Futility: the design-alternative conditional power at a look against a closed-form hand value to 1e-6.
- The default rule reproduces the core5-cg4 C2b record (n = 36) exactly.
- ANCOVA diagnostic: the adjusted estimate and interval against reference values from an independent least-squares solve,
  computed once and stored, to six digits; the population means it centres on (strength 0.20 exactly; the distractor count's
  mean from 10^5 draws of the `c2b3` recipe generator, which runs no circuit) stored in the test.
- Per-contrast stopping against a scripted sequence of looks.

### Phase 2: Calibration (declared above)

1. K = 2 `core5-cg4`: Re mu on the line scene (target reference) and the blank scene (sanity), and the V2-only diagnostic.
   Also on the line at perturbation 1e-3 to check A4; the two must agree to 10%.
2. K = 12 at A_m = 2.5: the line eigenvalue, the blank sanity check (mu12 = mu2 to 10%), the start family on both scenes, the
   30-degree line diagnostic, the 1e-3 amplitude check, and the isolated-element diagnostic.
3. If the target is missed: A_m = 10, then bisection, then the cold-start verification, as declared in Calibration.
4. Record A_m, mu2, mu12, the round lengths, and the start-family end states in the README before Phase 3. If no A_m in
   [2.5, 10] passes, go to Phase 4 with A_m = 10.

### Phase 3: Capability runs, one after another, on lab-m

Setting `core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=12,am=<calibrated>`. The bars' criteria are the kit's,
unchanged: C1 to C4 seed 1, cap 36 stimuli, exact 95% lower bound at least 0.70 for pass proportions; C3 the attended-over-none
ratio with the kit's bootstrap interval; C2b `c2b3` seed 2001 (the stimuli of the K = 2 and K = 6 runs, so the three are
paired), response the larger [z]+ over the 12 V2 planes, met when all three paired t intervals on the unadjusted differences
lie above zero. Readouts as jho: C2a and C3 read plane K/2 = 6, C4 planes 0 and 6. C1 starts are drawn as the kit draws them at
K planes, with speckle in every plane (Key Discoveries). Two things change for this RDR's runs and are declared here: the
sampling rule (below, in place of the kit's 12, then 12 more while undecided, cap 36) for C1, C2a and C2b, and, for C2b only,
the multiplier of the paired t interval at each look, which is the sequential boundary below in place of t(0.975). C3 and C4
keep the kit's sampling rule: C3's percentile bootstrap (2000 resamples, `LaminartCapability.java:451-452`) cannot resolve a look-1
spend of 3.2e-5 and has no sequential guarantee at n = 8, and C4 has five fixed stimuli.

Stopping rule (declared before any K = 12 run). Looks at n = 8, 16, 24 and 36 stimuli, drawn by index from the same seeds, so a
longer run contains the shorter one.

- Pass-proportion bars (C1 by family, C2a): deterministic curtailment, exact. Met needs 31 or more passes of 36 (the exact
  lower bound is 0.705 at 31 and 0.672 at 30, R12), so met is decided only at n = 36; not met is decided at 2 or fewer passes
  of 8, 10 or fewer of 16, 18 or fewer of 24. A pass therefore always costs 36 stimuli per family; only a failure stops early.
- C2b's three paired contrasts, each its own group-sequential test on the paired t statistic of the unadjusted differences:
  met at the first look where t >= c_k, not met at the first look where t <= -c_k, with c = 9.399, 3.493, 2.625, 2.105 at
  n = 8, 16, 24, 36. These are the Lan-DeMets O'Brien-Fleming-type boundaries for the spending function alpha(t) = 2 - 2
  Phi(1.960 / sqrt(t)) at information fractions 8/36 to 1 (z 4.158, 2.941, 2.429, 2.017), converted to t quantiles of the same
  nominal p at each look's df, with the last raised from 2.092 to 2.105 so the simulated two-sided type I is 0.050 (R12). A
  contrast that reaches n = 36 without crossing is not met.
- Futility, C2b only: at looks 8, 16 and 24, for each contrast j, the conditional power under the design alternative, CP_j =
  1 - Phi((2.017 - t_j sqrt(f) - theta_j (1 - f)) / sqrt(1 - f)), with f = n/36, t_j the contrast's t statistic, and theta_j =
  6 delta_j / SD_j. The design effects delta_j are those at which this sequential rule has 80% power with the R1 SDs: 0.0042
  (gain(0), SD 0.0085), 0.0047 (gain(0) - gain(30), SD 0.0096), 0.0051 (gain(30) - gain(60), SD 0.0105). C2b stops as not met
  when any CP_j is below 0.10. Futility is followed in every run and treated as non-binding in the type I calculation. The
  draft's rule, conditional power under the current trend, was dropped: it cut power at delta = 0.005 from 0.78 to 0.67.
- Each bar's README entry records the look at which it stopped, the boundary used, and the conditional powers at that look.

Power, simulated (R12 method; normal differences at the R1 SDs; 10^5 runs per row). For the 30-60 contrast alone:

| True 30-60 difference | Fixed n = 36 | Sequential, no futility (mean n) | Sequential with futility (mean n) | Current-trend futility (dropped) |
| --- | --- | --- | --- | --- |
| 0 | 0.025 | 0.025 (35.8) | 0.025 (26.4) | 0.019 |
| 0.003 | 0.39 | 0.37 (34.2) | 0.37 (32.1) | 0.30 |
| 0.004 | 0.60 | 0.59 (32.5) | 0.59 (31.6) | 0.49 |
| 0.005 | 0.79 | 0.78 (30.3) | 0.78 (30.0) | 0.67 |
| 0.006 | 0.92 | 0.91 (27.7) | 0.91 (27.6) | 0.81 |
| 0.008 | 0.99 | 0.99 (22.7) | 0.99 (22.7) | 0.95 |

Jointly over the three contrasts, with per-stimulus gains at 0, 30 and 60 degrees modelled as independent with SDs 0.0085,
0.0045 and 0.0095 (the values that reproduce the three R1 contrast SDs; the independence is an assumption), and means g0, r
g0 and 0 as R11's support ratio suggests (A8):

| g0 | r | Contrasts (gain(0), 0-30, 30-60) | Joint power, no futility | Joint power, with futility (mean n) |
| --- | --- | --- | --- | --- |
| 0.0183 | 0.21 | 0.0183, 0.0145, 0.0038 | 0.56 | 0.56 (31.8) |
| 0.025 | 0.21 | 0.0250, 0.0198, 0.0053 | 0.82 | 0.82 (29.4) |
| 0.035 | 0.21 | 0.0350, 0.0277, 0.0074 | 0.98 | 0.98 (24.2) |
| 0.0183 | 0.42 | 0.0183, 0.0106, 0.0077 | 0.99 | 0.99 (24.1) |

g0 = 0.0183 is the K = 2 gain(0) (R1); r = 0.21 is R11's one-plane ratio and 0.42 its ratio with R7's front-end spread. Joint
power is set almost entirely by the 30-60 contrast, and in the one-plane case at the K = 2 gain(0) it is about a coin toss.

Go/no-go for C2b, declared now. C2b's look 1 runs the 0-degree arms of stimuli 0 to 7 first (two of the six settles per
stimulus). Let g0 be their mean contour gain and r the V2 ratio (C30 - C60) / C0 from the Step 4 diagnostic. The expected 30-60
separation is E = r g0 (A8, a linear proxy). If E >= 0.0051, the design effect of the 30-60 contrast, C2b continues as
declared. If not, C2b stops there and is recorded as not run at adequate power, with g0, r and E, which is not a "not met"
verdict. This spends about a third of one look before the bulk of the C2b budget.

Earlier K = 2 and K = 6 results used the kit's rule and stand as recorded; their intervals are not recomputed.

Further statistical measures, declared with the stopping rule:

- No multiplicity correction across C2b's three intervals. C2b is met only when all three clear, an intersection-union test,
  which is valid at level 0.05 with each interval at 0.05. A Bonferroni split would cost samples and protect nothing.
- Per-contrast stopping. Each of C2b's three contrasts stops at its own boundary. Once gain(0) > 0 and gain(0) - gain(30) > 0
  have both been decided met, later stimuli run only beta = 30 and 60 (four settles instead of six); once any contrast is
  decided not met, by boundary or futility, C2b stops.
- Covariate adjustment is a reported diagnostic with no role in any decision. For each contrast, an ANCOVA on two covariates
  whose population means are known before any run: the stimulus strength (U[0.10, 0.30], mean 0.20) and the number of distractor
  centres within 12 cells of a path centre (its mean computed from 10^5 draws of the recipe generator, which runs no circuit),
  each centred at its population mean. The adjusted mean and its t interval (n - 3 df) are written beside the verdict. Centring
  at sample means, or a covariate without a known mean such as the stimulus's K = 2 contrast, would give anti-conservative
  intervals (the critic's simulation: coverage 0.83 to 0.90 at multiple R^2 of 0.3 to 0.5), so neither is used.
- Pairing is kept as it is: collinear and staggered arms share every distractor raster, and the three angles share the
  distractor field, so each contrast is within stimulus.

Considered and not used: stratified or Latin-hypercube stimulus draws (they would replace the seed-2001 stimuli and lose the
pairing with K = 2 and K = 6); antithetic mirrored stimuli (the circuit is mirror-symmetric, so a mirror gives no new
information); coarser integration as a multilevel control variate (it changes the measure's settled state); a Bayesian
sequential rule (no cheaper than the group-sequential one at equal error rates, and harder to state before the run); reuse
of the distractor-only settled state across arms (it assumes a unique equilibrium, which C1 tests and does not guarantee).

Order, one bar at a time (lab-remote holds one run per worktree, so jobs from one worktree do not overlap):

1. C1. If not met, stop Phase 3 (Failure readings).
2. C2a, then C3, then C4.
3. C2b, only if C1 to C4 are all met, with the go/no-go at look 1. Diagnostics with it: path elements' V2 response by plane,
   collinear and staggered, per beta.

K = 2 is not rerun; its results stand because the circuit is bit for bit the same (Step 1).

### Phase 4: Fallback (only on a declared failure)

Add Li's normalization N (`ln=2.0`) with A_m at its Phase 2 value, or at 10 when Phase 2 found no passing value. Re-run the
calibration as a check, with nothing free: if it misses, stop. If it passes, run Phase 3 once more in the same order. No
other variant.

### Phase 5: Records

README capability section with the declaration (copied from this RDR before Phase 2), every result, costs; scoreboard row; the
two doc corrections in References; post-mortem.

#### Failure readings, fixed now

- All of C1, C2a, C3, C4 and C2b met at K = 12 (or after the fallback): the capability bar is met on one setting, with the
  departures in the provenance table.
- Calibration misses with no A_m in [2.5, 10]: Phase 4 with A_m = 10. If Phase 4's check misses too: recorded as "K = 12 with
  these terms has no operating point at `core5-cg4` that meets the declared stability target"; stop.
- Any of C1 to C4 not met: Phase 4, once. If still not met: recorded with the numbers; C2b not run; stop. A C1 miss is recorded
  with the note that C1's K = 12 starts carry about six times the active cells of K = 2's (Key Discoveries), and with the
  Phase 2 start-family result beside it.
- C2b go/no-go fails (E below 0.0051): recorded as "C2b not run at adequate power: expected 30-60 separation E below the
  minimum detectable effect", with g0, r and E; no verdict on C2b; stop.
- C2b gain(0) not met: recorded as "the K = 12 kernel does not integrate at this geometry"; stop. The fallback is not used:
  normalization adds no collinear support.
- C2b gain(0) and gain(0) - gain(30) met, gain(30) - gain(60) not met: recorded as "gain(30) and gain(60) not distinguishable at
  the minimum detectable effect of 0.0051 (80% power)", with the stopping look, the estimate and its interval, and the Step 4
  support diagnostic beside it. It is not recorded as a limit of the circuit. No variant follows (no other H scale, lambda, mu,
  A_m or K).
- In no case are the C2b criteria, the C1 to C4 bars, the seeds or the `core5-cg4` levers changed.

### Day 2 Operations

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| Run outputs under `docs/laminart/capability/out/` (`rdr101-*.txt`) | In scope (git) | README | N/A | Re-run from the launcher script and commit | git |

### New Dependencies

None.

## Test Plan

- **Scenario**: K = 2 through the new code paths — **Verify**: both pinned state hashes unchanged (the second with z past Gamma); same objects returned.
- **Scenario**: K = 12 filter shape and tuning — **Verify**: moment ratio 9 (2%); 30-degree response at most 0.6 of aligned.
- **Scenario**: Cross profiles — **Verify**: same-plane weights printed exactly; cross mass equals the print's (1e-6); peak at the perpendicular.
- **Scenario**: H at the C2b geometry — **Verify**: centre weights match R11 (30-degree opposite-sign 0.180 of collinear; 60-degree and same-sign below 1e-6); half-turn and mirror symmetry; plane masses reported; circuit H sum equals the hand sum; the support diagnostic reproduces R11's interior-pair values.
- **Scenario**: Competition and fallback in eq 20 — **Verify**: scratch value, one-step dz and analytic equilibrium to 1e-6, 1e-6 and 1e-5.
- **Scenario**: Power iteration — **Verify**: FP64 synthetic real, complex and unstable spectra to 5%; FP32 to 10% including a -0.2 stable mode with the adaptive round length; two amplitudes agree to 10% on the kit; blank-scene sanity mu12 = mu2 to 10%.
- **Scenario**: Sequential rule — **Verify**: curtailment against enumeration; boundaries against the stored fixture to three decimals; simulated type I at most 0.05; futility against hand values.
- **Scenario**: Unsupported K or misplaced options — **Verify**: exceptions, not silent fallbacks.
- **Scenario**: Calibration and bars — **Verify**: as declared in Phases 2 and 3, against the failure readings.

## Validation

### Testing Strategy

1. **Scenario**: Phase 1 unit and solver tests on the production classes.
   **Expected**: all pass on lab-m with the packages' tests.
2. **Scenario**: Phase 2 calibration.
   **Expected**: an A_m in [2.5, 10] meets the declared target, or the declared failure path.
3. **Scenario**: Phase 3 bars.
   **Expected**: each bar met or not by its kit criteria under the declared sampling rule; the reading follows the failure
   readings above.

### Performance Expectations

Measured costs are in R2; estimates here are inferred and Phase 1 Step 8 replaces them. Per circuit step, K = 12 against
K = 6: twice the cells; W+ and W- about the same taps per cell once cross weights under 1e-3 are dropped (six source planes
in both); H two to three times the taps (cross-plane co-circular terms); a new competition sum of about 300 taps per cell (12
planes, 5 x 5); 24 front-end filters of radius 5. That gives 2 to 4 times K = 6 per step. Settling time is unknown; the K = 6
runs mostly sat on a saturated state, and some hit the C1 cap of t = 1500.

Step rate. C2a at K = 6 ran 12 samples of up to 25,000 steps in 460 s, about 18 ms per step per thread on 12 x 52 if every
sample ran to the cap (more if they stopped earlier). K = 12 is then about 36 to 72 ms per step per thread. K = 6 times were
taken on a loaded chas.

Phase 2. One eigenvalue is a settle of up to 25,000 steps plus 40 rounds on two copies, 80,000 steps of work; with the copies
on two threads (or one batch-2 circuit) that is at most 65,000 step-times, 39 to 78 minutes. The adaptive round length only
shortens rounds. One A_m point (line eigenvalue plus the ten start-family settles on the remaining six cores) takes about 0.7
to 1.3 h on lab-m's 8 cores. K = 2 reference: under 1 h. K = 12 at A_m = 2.5 (five eigenvalues and the start family): 2 to 4 h.
If 2.5 passes, Phase 2 is about 3 to 5 h. If not: the A_m = 10 point, about five sequential bisection points on the 0.25 grid,
and the cold-start verification, 5 to 9 h more, about 8 to 14 h in all.

Phase 3, per bar on lab-m (8 threads, half of jho's 16), from the K = 6 times in R2 times 2 to 4 for the step and times 2 for
threads where samples run in parallel. C1: K = 6 ran 12 stimuli per family (6 for offset) in 2,895 s, which scales to 3.2 to
6.4 h; a pass needs 36 per family, so about 10 to 19 h, and a failure decided at look 8 about 2 to 4 h; C1 starts at K = 12
may settle more slowly than these figures assume. C2a: 1.5 to 3 h for a pass at 36, under 1 h for a failure at 8. C3 (kit
rule; K = 6 ran to 36): 5.3 to 10.7 h. C4: 1.6 to 3.2 h (five stimuli, threads do not help). C2b: about 0.8 to 1.6 h per
stimulus (717 s per stimulus at K = 6 on 16 threads); the go/no-go part of look 1 costs 2 to 4 h; a run to 36 costs 29 to 57 h,
and at the design effect the expected n is about 30 (24 to 48 h), less once per-contrast stopping drops the 0-degree arms.

Bars run one after another in one lab-m grant: lab-remote allows one run per worktree at a time, and three bars sharing 8
cores would take about the sum of their times anyway. Wall time on the pass path, Phase 2 through C2b: about 45 to 107 h, 2 to
4.5 days, most of it C2b and C1. A C1 failure at look 8 ends the work at about 5 to 18 h. Batching (Step 8) may lower all of
these; it was not measured.

## Finalization Gate

### Contradiction Check

Gate round 1 found three contradictions, resolved in this revision: the calibration now names one method, power iteration
(the Arnoldi bullet is gone); the C2b verdict is the paired t test on unadjusted differences with the declared sequential
multipliers, ANCOVA is a diagnostic, and the two things that change for this RDR's runs (sampling rule, C2b's interval
multiplier) are stated where the bars are; the sizing uses the `c2b3` spread from R1 in place of the older measure's.
Three tensions are recorded. RDR-100 says figure values are never fitted; the one free gain here, A_m, is set by a stability
target, not by any bar or figure, and only upward from its printed value. R&G's text calls the simple-cell kernel elongated
while their eq 10 is round; the K = 12 filter follows the text with a borrowed ratio, and K = 2 keeps the equation. The H
kernel departs from RGM's printed index scale, chosen with R11's geometry in view; it is declared before any run and no other
scale is tried after one.

### Assumption Verification

A2 was checked against the print and is contradicted; its replacement is a recorded engineering choice. A3 is a recorded
reading with a symmetry test. A7 is verified from Bhatt A.3. A1, A4, A5 and A6 are spikes in Phases 1 and 2 with declared
failure paths. A8 is a proxy used only for the C2b go/no-go and is not verified by this RDR.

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
estimate-heavy by necessity and is replaced by Step 8's numbers before Phase 3. The statistics machinery is cut back in this
revision: no Arnoldi, no covariate-adjusted verdict, C3 left on the kit's rule. What remains (curtailment, four-look boundaries,
a design-alternative futility rule, the go/no-go) is sized against R12's simulations, which show the 30-60 contrast near the
edge of detectability, so the C2b result can be read either way.

## References

- Raizada, R. D. S. and Grossberg, S. (2001), Visual Cognition 8: eqs 1-23, Figs 7-8 (TR-00-008 chunks b43b18e8, 0420d310).
- Ross, W. D., Grossberg, S. and Mingolla, E. (2000), Neural Networks 13:571: eqs 19-26, Table 4 (ee7db3b4, 907636ed,
  f517d459, 382bfe05, 596fa6ff).
- Mingolla, E., Ross, W. and Grossberg, S. (1999), A neural network for enhancing boundaries and surfaces in synthetic aperture
  radar images, Neural Networks: eqs 19-24 (9f5b6002, 078f16a9).
- Gove, A., Grossberg, S. and Mingolla, E. (1995), Visual Neuroscience 12:1027: eqs 30-39 (9e38fdbc, d8690e11).
- Bhatt, R., Carpenter, G. A. and Grossberg, S. (2007), Vision Research 47:3173: A.3, A.18-A.29 (adeb02a1, e4b1e9a1, 1a66fdf0,
  edb93192, 56e01e14, 6569cd2b, ccc030fa, 495674a4).
- Lan, K. K. G. and DeMets, D. L. (1983), the spending-function form used in Phase 3 (not read in T3; the boundary values are
  computed, R12).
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
- 2026-12-11: Gate round 1 — BLOCKED (1 Critical, 9 Significant, 1 ship-blocker(s)); blob `d916796ccfc4`; critique `dyad_rdr/101-gate-critique-2026-12-11-r1`.
- 2026-12-11: Gate round 2 — PASSED (0 Critical, 5 Significant, 0 ship-blocker(s)); blob `68cf2d6df814`; critique `dyad_rdr/101-gate-critique-2026-12-11-r2`.
