---
title: "LAMINART at twelve orientations with Grossberg-school cross-orientation controls"
id: RDR-101
type: Architecture
status: deferred
close_reason: K = 2 meets the capability bar at the paper's own orientation count; twelve orientations is an extension nothing depends on
priority: high
author: lamina
reviewed-by: self
created: 2026-12-11
accepted_date: 2026-12-11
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
oriented filter (eq 10). In layer 4, y is the excitatory cell and m the inhibitory interneuron; W+ is the kernel by which the
interneurons m inhibit the pyramids y, through eq 16's Hill signal (eq 18: y = (P - Q) / (1 + P + Q), Q = f(sum W+ m),
`LaminartCircuit.java:185`), and W- the kernel between layer 4 interneurons (eq 19). A Hill signal is the sigmoid of eq 16,
mu w^n / (nu^n + w^n), with mu 2, nu 1.1 and n 6 (`LaminartCircuit.java:46-48`, `:160`); with n 6 it is flat at w = 0. In layer 2/3, z is the pyramidal
cell, s its inhibitory interneuron, H the horizontal kernel by which pyramids excite each other and the interneurons, F(z) =
[z - Gamma]+ the output signal with threshold Gamma, and T+ and T- the interneuron kernels (eqs 20-21); psi is the shunting
floor in eq 20. A bipole is a cell, here the layer 2/3 pyramid, that fires for a boundary only when its two flanks along its
axis both get support; H plus T+ give R&G's pyramids that property. Two oriented elements are co-circular when one circle
passes through both and is tangent to both; a co-circular kernel weights a neighbour by how well its orientation fits such a
circle. A kernel's mass is the sum of its weights; jho's mass rule is its 2/K scaling of those sums (Gap 2). Gamma is eq 13's
output threshold, 0.2582 at `core5-cg4`; C1's pass threshold on max z is a different number, 0.2
(`LaminartCapability.java:64`). A lever is an `Options` field moved off print; `core5-cg4`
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
(every cell near 0.67 from every start) fits it. A K > 2 circuit has to keep the printed same-orientation balance without
the 2/K cut. This RDR keeps it as nearly as the print allows: T is printed only at planes 0 and 6 and is interpolated
between, and the K = 12 H is unrotated and leaves out R&G's side taps (provenance table), so the balance matches the print at the
two printed planes and is approximate elsewhere. A pass will not isolate the mass rule as the cause.

#### Gap 3: At K > 2 the bipole kernel has no reach to bars that are off its axis

H in the port joins a plane only to itself and is a one-pixel line along the plane's axis (R3, R4). On the C2b path, a bar
turned 30 degrees has its neighbours 4 pixels off its own axis at a distance of 8. A line-shaped, same-orientation kernel
gives such neighbours no support at 30 degrees and none at 60 either, so with more planes gain(30) and gain(60) would both
sit near zero and still could not be ordered. Every model that grades by angle has a lateral, co-circular fan: it links a
cell to off-axis neighbours whose orientation fits a smooth curve through both (R5). The port has none. The Grossberg
school's printed K = 12 laminar kernel (RGM eq 26) has a fan, but at its printed index scale (eqs 21-22) the fan is about
three cells wide and gives the C2b 30-degree neighbours almost no support in the collinear arm (0.001 of the collinear
weight at 0 degrees) and little in the staggered arm (0.014) (R5, R11).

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
| RDR-100 (printed equations as the spec) | Precedent, governing | Accepted policy: printed equations are the spec; where print is silent the choice is a recorded reading. The capability programme (lamina-n9v, lamina-79q) adds the practice this RDR follows: departures are engineered and recorded. R&G is silent above K = 2. This RDR records, term by term, what is R&G's print, what is borrowed from later Grossberg-school print, and what is engineering (Proposed Solution, provenance table). |
| RDR-099 | none | Different circuit (list chunks); no overlap. |

## Context

### Background

The capability programme (lamina-n9v, lamina-79q) replaced figure reproduction with five capability bars declared before
any run, under RDR-100. `core5-cg4` holds C1, C2a, C3 and C4 on the kit (the production FP32 circuit, `LaminartCircuit`).
C2b went through three stimulus revisions; the measure of record was `c2b3`, the original-scale redraw (20 x 48 pixels, bars
4 x 2, path spacing 8, staggered arm shifted 3 rows, seed 2001). At K = 2 it fails on the 30-60 pairing (R1). A fourth,
`c2b4` (Step 4, 2026-12-12), replaces it for every run from then on: c2b3's elements were not matched in retinal drive,
the 4 x 2 bar has no orientation tuning at the plane spacing, and its footprints overlap. R1, R2 and the Step 4 pins
that name `c2b3` are results on that stimulus.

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
Heavy runs go through `lab-remote` under `lab-run`; hand runs take `lab-m`, since `lab-l` is reserved for full suites.
`lab-m` is 8 cores and 16 GB on chas and qwent, but on hellmini a `lab-m` request runs as `lab-mac-m`, 6 cores and 10 GB (lab
host rules). Phases 2 and 3 therefore run with `--host chas` or `--host qwent`, never on hellmini; on qwent only when no CI
pytest shards are queued (the lab rule caps a hand run there at `lab-4c8g` while they are), otherwise on chas.

## Research Findings

### Investigation

Code was read from the working tree at 3003f37 (paths under `src/main/java/com/hellblazer/lamina/cortical/laminart/` unless
given in full). Papers were read as T3 chunks in `knowledge__art-papers` (short chunk ids in parentheses), not from PDFs.

R1. Two-plane C2b at `core5-cg4` (README, "Result of the redraw at original scale"; `out/c2b3-core5-cg4.txt`): gain(0) 0.0183
[0.0129, 0.0238], gain(0) - gain(30) 0.0251 [0.0190, 0.0312], gain(30) - gain(60) -0.0127 [-0.0194, -0.0061], n = 12, 598 s on
hellmini. The isolated element's V2 response is 0.2294 at 30 degrees and 0.2304 at 60, nearly symmetric about 45. The
interval half-widths (0.0054, 0.0061, 0.0067) with t(11) = 2.201 imply per-stimulus standard deviations of the three paired
differences of 0.0085, 0.0096 and 0.0105 (computed here); the 12 SAMPLE rows of `out/c2b3-core5-cg4.txt` give 0.0086, 0.0096
and 0.0105 directly (recomputed here), the gain(0) difference being rounding. The RDR uses the interval-derived 0.0085 for
gain(0) wherever an SD enters a figure. The same rows give per-angle gain SDs of 0.0086, 0.0121 and 0.0122 at 0, 30 and 60
degrees, with correlations 0.62 (0 with 30), 0.24 (0 with 60) and 0.63 (30 with 60). The 24 SAMPLE rows of
`out/jho-c2b3-k6.txt` (K = 6) give contrast SDs of 0.0158, 0.0401 and 0.0632, 1.8, 4.2 and 6.0 times the K = 2 values
(recomputed here; that circuit was saturated and is not the one proposed). Whether the K = 2 spreads carry over to K = 12 is
assumption A9; Phase 3 sizes its stopping and reading decisions on the spread it observes, not on these numbers.

R2. Six-plane run (README, "Result, `core5-cg4` with K = 6"; `out/jho-c2b3-k6.txt`, `out/jho-c1c4-k6.txt`): C2b gain(0) -0.0089
[-0.0156, -0.0023], n = 24. C1 speckle 0/12, strip 0/12, offset 0/6 (each ending near 0.66 to 0.68), decay 12/12. C2a 0/12 (V2
outside the line 0.673). C3 attended over none 0.93 in V1 and V2. C4 both orderings lost (every readout about 0.63). Costs,
chas lab-l, 16 threads, under load: isolated diagnostic 621 s, C2b 17,219 s, C1 2,895 s, C2a 460 s, C3 4,797 s, C4 2,900 s,
28,892 s in all. At K = 2 the same C3 took 145 s and C4 213 s.

Correction (2026-12-12, lamina-c6e). The K = 6 build (38a5b80) had three code defects, found in an audit of the kernels, so R2's
results are confounded and are not evidence that more planes fail. (1) The front end's oriented filter was point-sampled at 30-degree
steps: the positive lobe sums to 0.229 on the axis planes and 0.275 on the oblique ones (0.383 in the continuum), which inverts the
tuning on the axis planes. An aligned 0-degree edge drives the planes 30 degrees off at 0.763, above its own plane's 0.659, and
oblique edges drive their own plane 38% harder than axis edges (0.909). (2) The turned H kept 0.91 of its mass on the line
through the source along the axis planes and 0.75 along the 30 and 60 degree planes. (3) The 2/K factor sat on the same-plane
T and W terms, which have one source plane: the isolated 0.2-strength element's V2 goes from 0.6717 to 0.3759 with T and W at their
printed values and to 0.3889 with H divided by 3 (the K = 2 value is 0.23). K = 12 already drops the 2/K factor, takes the DOOG
as lobes integrated over the lattice hat, and rescales H per plane (Step 4).

R3. What the jho construction does, from the code:

- `LaminartOrientations.massScale` returns 2/K (`LaminartOrientations.java:44`). `tMatrix` multiplies every T entry by it
  (`:80`), so the same-plane T+ entry at K = 6 is a third of the print's. `oriented` multiplies every W+ and W- entry by it
  (`:116-120`). `LaminartFrontEnd.feedback` multiplies eqs 6 and 7 by it (`LaminartFrontEnd.java:131`).
- W+ and W- from a source plane at angle D are cos^2 D times the rotated same-orientation kernel plus sin^2 D times the
  rotated cross-orientation kernel (`LaminartOrientations.java:113-121`). The T entries are the same blend (`:78-81`).
- H, the layer 2/3 horizontal (bipole) kernel of eq 20, joins a plane to itself only: the circuit builds it with weight 0
  for r != k (`LaminartCircuit.java:245-247`). It is not scaled by 2/K (`LaminartOrientations.java:91`, `:116`).
- In eq 20 the layer 2/3 pyramid z is excited by H F(z) and inhibited by (z + psi) sum_r T+_rk s_r; the interneuron s of
  eq 21 is driven by the same H F(z) (`LaminartCircuit.java:221-229`). So H is the only lateral excitation; W+ (eq 18, from
  the layer 4 interneurons m onto the pyramids y through a Hill signal, `LaminartCircuit.java:185`, `:232`), W- (eq 19,
  between layer 4 interneurons), T+ and T- are inhibitory or disinhibitory paths.
- Grossberg and Williamson 2001 describe T+ as tracking the horizontal excitation H F(z) that reaches the same pyramid's
  dendrites (c414c014): the interneuron's inhibition is built to match the excitation. With T+ at 2/K and H whole, a
  pattern in one plane gets its full excitation and a third of its matched inhibition at K = 6. The README's own reading of
  the saturation (neighbouring planes fed at cos^2 30 = 0.75 raise the loop gain) names the blend; the blend acts only on
  inhibitory paths, so the mass rule is the more direct suspect. Both readings were inferences when this was written. The mass
  rule has since been measured (R2, Correction, defect 3): restoring the print's same-plane T and W takes the isolated element
  from 0.6717 to 0.3759. The blend reading was not measured and the README's reading of it is withdrawn.

R4. Kernel sizes, from the digitized files under `src/test/resources/com/hellblazer/lamina/cortical/laminart/kernels/`:
H in V1 is 17 x 17 and nonzero along the centre column to distance 7, with side taps of index 1 to 3 at distances 0 to 4
(`h-v1-r1-k1.txt`); H in V2 is 21 x 21, nonzero to distance 9 (`h-v2-r1-k1.txt`). W+ is 13 x 13 (`w-plus-r1-k1.txt`). Note:
the capability README's reach argument for the 40 x 96 redraw ("the W+ kernel (13 x 13, reach 6)") names W+, a layer 4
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
  (s - (q - j))) the tangent at the source of the circle through the target tangent to its axis (radius s, eq 37). The
  constants are printed with eqs 31 and 34 (285149ad): E 0.15, Z 1, sigma_1 4.0, rho 10.0, sigma_2 0.3, sigma_3 0.1. sigma_3
  is 5.1% below RGM's lambda 90 equivalent, 1/sqrt(90) = 0.1054 rad. F is a one-argument arctan, so a tangent of 120 degrees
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
planes at K = 12). The radial factor is h(d), R&G's Fig 8 centre column by distance: an entry e has the value (e + 0.5) cmax
/ 64, with cmax 0.6503 in V2 and 0.9005 in V1 and entry 0 meaning 0 (the kernel files' header rule, `h-v2-r1-k1.txt` lines
1-6); V2's entries run 62 to 11 over d = 0 to 9 and V1's 60 to 13 over d = 0 to 7. h is linear in d between integer
distances, and the last segment runs from the last nonzero entry to 0 at the next integer (d = 10 in V2, 8 in V1). Values are relative to the collinear arm at 0 degrees, signs averaged (half the pairs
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
H contrast at 30 degrees is negative. Gove's kernel favours the staggered arm at both angles (its sign-averaged
staggered-arm support is 0.11 to 0.14 against 0.001 to 0.010 in the collinear arm). At 30 degrees the likely reason (inferred
from the geometry, not traced pair by pair) is that a same-sign staggered neighbour lies 6.9 degrees off the target's axis
(the 36.9-degree joining line of R10 against a 30-degree bar), so its circle's tangent and its F^2 penalty are small, while
the collinear arm's opposite-sign pairs lie 30 degrees off axis and carry a 60-degree tangent; the mechanism at 60 degrees
was not analysed. Of the readings tried, two order 0 above 30 above 60: eq 26 on lattice cells with the half-turn reading (r =
(C30 - C60) / C0 = 0.211) and the same with the literal internal sgn(m) (r = 0.035). The design takes the first, for its
margin and because a bipole's two flanks should be symmetric under the half turn (A3). The co-circular grading rests on
arctan(2n/m) missing the true tangent by 11 degrees at a 30-degree position (49.1 against 60), which cos^90 turns into 0.19
(computed here), so small changes in
lattice sampling move single-pair values; the cell-level average smooths this. Centre to centre, H
cannot reach the staggered arm (distance 10 against reach 9 in V2 and 7 in V1); at the cell level it does, through the
same-sign 30-degree pairs (0.046 of the collinear weight in V2, 0.018 in V1).

R12. The sequential design's numbers, computed here (Python, fixed seeds; recursion for the boundaries, simulation for the
rest). Lan-DeMets O'Brien-Fleming-type spending in the two-sided form alpha(t) = 2 - 2 Phi(1.960 / sqrt(t)), at information
fractions 8/36, 16/36, 24/36 and 1, gives z boundaries 4.1577, 2.9412, 2.4288, 2.0170 (nominal two-sided p 3.2145e-5,
3.2693e-3, 1.5149e-2, 4.3692e-2), the critic's values at three decimals. These come from a Simpson-rule recursion on the
continuation density (500, 1000 and 2000 panels per look agree to six decimals). The same recursion with the one-sided-per-side form (gsDesign's sfLDOF at one-sided
0.025) gives 4.613, 3.166, 2.524, 1.994 here, and 4.333, 2.963, 2.359, 2.015 at equal spacing, which matches that form's
usual tabulation as recalled (not read). The nominal p values converted to t quantiles at each look's df (7, 15, 23, 35)
are 9.3989, 3.4931, 2.6246, 2.0927. The df-7 quantile is steep in p: from z rounded to three decimals (4.158) it is 9.4007,
which is the critic's 9.401, and from p rounded to three significant figures the look-3 value moves to 2.626. Carried from z to
four decimals or better, all four agree with the unrounded values to 1e-4, so the RDR states them to three decimals (9.399,
3.493, 2.625) and the fixture stores four. On paired t statistics from normal null data these give a two-sided type I error
of 0.0511 (10^6 runs, seed 101001; 0.0512 by the recursion below), above 0.05, which is inferred to come from the t statistic's own
variance estimate varying across looks. The final multiplier is set by a grid recursion on the t statistic: the state at each look is
(S / sqrt(n), R / (n - 1)), S the sum of the differences and R their residual sum of squares, on a 641 x 641 grid; each
look's increment is integrated by 56-point Gauss-Hermite (mean) and generalized Gauss-Laguerre (sum of squares) quadrature,
mass is moved to the grid bilinearly, and the final look's tail is summed at the quadrature points without a grid. The
smallest final multiplier on a 0.001 grid with type I at most 0.05 comes out 2.110 on the 161-point grid and 2.107 on the
321-, 641- and 1281-point grids (the committed script `r12_final_multiplier.py` and its output beside it). It is taken as
2.107, where the recursion gives 0.049954 at 641 points and 0.049953 at 1281; 2.106 gives 0.050038 at 641. A 10^6-run
simulation at seed 101001 gives 0.0498. The earlier draft's 2.105 gives 0.0501 by the recursion at 641 and 1281 points. The
look-1 rule that gain(0) is not met when its mean is at or below zero (Phase 3) costs power only near the design effect: 0.80 to 0.76 at 0.488 SD, nothing measurable at
K = 2's gain(0), which is 2.1 SD (recomputed, 2 x 10^5 runs). Normal-scale boundaries used on t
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
| `LaminartCapability` (test) | Yes | `perturbStart` speckle sets a quarter of the cells of every plane (`:528-537`), so a K = 12 speckle start has about six times the active cells of a K = 2 speckle start. The strip start (type 1) is not per plane and does not scale this way. |
| T3 `knowledge__art-papers` | Yes | Kernels and constants in R5, R6, R8. Read since the draft: RGM eqs 19-22 (ee7db3b4) and the scaling text (382bfe05); MRG 1999 eqs 22-24 (078f16a9); Gove eqs 34-39 (9e38fdbc, d8690e11); Bhatt A.3 (adeb02a1). Not read: Li's derivation of lambda^1 < 2. |

### Key Discoveries

- Documented: the jho K > 2 circuit cuts same-plane inhibition to 2/K and leaves the only lateral excitation whole (R3).
- Documented: the port's H is line-shaped and same-plane only, so at K > 2 it cannot link a bar to off-axis neighbours (R3, R4, R10).
- Documented: the printed K = 12 orientation tolerances nearly agree: RGM lambda 90 is an SD of 0.1054 rad, Gove's sigma_3 is
  0.1 rad, 5.1% narrower (R5).
- Documented: Bhatt's psi_z = 1e-4 rad admits only exact lattice matches; on a pixel grid with continuous angles almost no
  offset matches exactly, so the kernel would be nearly empty off the axis (R5; the consequence is inferred).
- Documented: R&G's text says the simple-cell kernel is elongated; their eq 10 is round (R5).
- Documented: RGM's eq 26 enters eqs 21-22 with scaled, anisotropic indices, (m/5, n) at long range (R5). The draft's
  assumption that (m, n) are lattice cells (old A2) is contradicted by the print.
- Computed: at its printed scale the RGM kernel gives the `c2b3` 30-degree pairs no support in the collinear arm and some in
  the staggered arm; Gove's kernel favours the staggered arm at 30 and 60 alike; only eq 26's angular factors read on lattice
  cells grade 0 above 30 above 60 by a clear margin, with C30/C0 0.21 (0.42 with front-end spread) and C60/C0 about 0 (R11);
  the literal internal sgn(m) also orders them, with r 0.035. That is the continuous weight on interior pairs. The production lattice kernel, run on the first 36 `c2b3`
  stimuli at seed 2001 with the measured spread, orders them only unscaled and in V2 (V1 with distractors does not even then); under either per-plane rescale of H C30 is above C0 in V1 and V2 (Step 4's table). Of the printed kernels computed here, RGM eq 26 at its printed
  scale and Gove eq 34 on raw offsets, neither grades this geometry; Bhatt's A.23 and MRG's three scales were not computed.
- Computed: centre to centre H cannot reach the staggered arm (10 against 9 and 7); cell to cell it reaches it through the
  same-sign 30-degree pairs, which lie 6.9 degrees off the 36.9-degree joining line (R10, R11). That is the asymmetry the
  measure carries at K = 12: the collinear arm is supported through its opposite-sign pairs, the staggered arm through its
  same-sign pairs, and at 60 degrees neither arm gets H support, so gain(60) from H is about zero by construction.
- Documented: C1's speckle start fills a quarter of every plane, so a C1 speckle start at K = 12 has about six times the
  active cells of one at K = 2 (the strip starts do not scale with K), and cross-plane H and competition see all of them. C1 at K = 12 is a harder test than at K = 2; a C1 miss alone
  does not show that the circuit has no stable operating point.

### Critical Assumptions

- [ ] A1. The jho saturation is caused, at least in large part, by the 2/K mass rule and the K > 2 circuit built without it
  has a stable rest at `core5-cg4` with the A_m below — **Status**: Unverified — **Method**: Spike (Phase 2: the leading
  eigenvalue on the line scene against K = 2, and settling from a family of saturated starts on the blank and line scenes,
  run first at K = 2 to check that the family itself is passable)
- [x] A2. RGM eq 26's (m, n) are lattice cells, so mu = 11 applies on our grid unscaled — **Status**: Contradicted by source
  — **Method**: Source Search. RGM eqs 21-22 (ee7db3b4) scale the indices to (20m/C_L, 20n/C_W) and (2m/C_L, 2n/C_W), and
  382bfe05 says so in words (R5). Replaced by the engineering decision in the provenance table: eq 26's angular factors are
  evaluated on lattice cells, a recorded departure from the printed scale, chosen on geometry (R11) before any circuit run.
- [x] A3. The (k - o) of eq 26 is the orientation difference between source and target, and the internal sgn(m) is read so
  that the kernel is symmetric under the half turn — **Status**: Reading recorded — **Method**: Source Search (eq 22's sum over
  V^3_{k+o} with Z carrying (o, k), ee7db3b4; MRG eqs 22-24, 078f16a9). The print is ambiguous on both; the Step 4 test asserts
  the mirror and half-turn symmetries this reading implies. R11 gives the literal reading's numbers for comparison.
- [ ] A4. The leading growth rate of the kit's FP32 integrator can be measured to 10% (Calibration) — **Status**: Unverified. The first method, a power iteration on the difference of two FP32 trajectories, was wrong, and the amplitude checks written for it could not rescue it (Revision History, 2026-12-12, lamina-82r.22). A float state moves only when a step reaches half its rounding step, so a perturbation component below about ulp / (2 dt |mu|) does not move, and the iteration read the part of the perturbation that was large enough to move. On the K = 2 12 x 52 line state it read +2.98e-6 at amplitude 1e-4, +9.93e-7 at 3e-4, -0.0019436 at 1e-3 (the value the RDR took as its reference), -0.0024251 at 3e-3, -0.0027914 at 1e-2 and -0.0028703 at 3e-2: the eigenvalue depended on the amplitude. The method is now a power iteration on the circuit's linearization: the direction is kept in double and J v is a finite difference of the circuit's own FP32 rate, so nothing is differenced across a run. On the same state it reads -0.0029118 at eps 2e-2, -0.0029096 at 1e-2 and -0.0029094 at 3e-2, and -0.003085 at 5e-2, where the nonlinearity shows. At 1e-3 it reads -0.002742, 6% low: the Euler guard limits the probe step to 0.25 and the rounding of the rate difference is then a few per cent of a mode this slow at that eps. The run's eps is 2e-2 and its check 1e-2 — **Method**: Spike (Phase 1 Step 7 on FP32 and FP64 synthetic systems; Phase 2 compares two perturbation sizes)
- [x] A5. A K = 12 circuit on a 20 x 48 C2b canvas fits 8 threads in 16 GB, `lab-m` on chas or qwent — **Status**: Verified (Step 8, 1be3004): one circuit
  retains 1.17 GB on 20 x 48 (0.67 GB on 12 x 52), eight at 8 threads retain 9.3 GB, under the -Xmx12g of Phase 3; construction fits in -Xmx2g (the 6.4 GB it allocates is transient) —
  **Method**: Spike (hellmini's 6-core, 10 GB `lab-mac-m` is not used)
- [ ] A6. The calibration target is monotone in A_m: if it is met at some A_m it is met at every larger A_m up to 10 —
  **Status**: Unverified — **Method**: Spike (Phase 2 tests A_m = 2.5 first, then 10 only if 2.5 fails or its verification
  fails, bisects only between a failing value and a passing one, and verifies each passing value from a cold eigenvalue
  start and two new speckle starts; non-monotonicity is not searched for, and its consequence is stated in Calibration)
- [x] A7. Bhatt's A_m multiplies a sum-normalized spatial pool, so 2.5 carries over to a unit-sum G_1 without a 2 pi sigma^2
  factor — **Status**: Verified — **Method**: Source Search (A.3, adeb02a1, prints the 1/(2 pi sigma^2) factor)
- [ ] A8. The expected 30-60 contour-gain separation scales with the H support contrast: E = g0 (C30 - C60) / C0, with g0
  the measured gain at 0 degrees — **Status**: Unverified (a linear proxy, inferred) — **Method**: none in this RDR; it is used
  only for the cheap pre-check and the go/no-go before the C2b budget is spent, and the README records it as a proxy
- [ ] A9. The per-stimulus spreads of the three C2b contrasts at K = 12 are near the K = 2 values of R1 (0.0085, 0.0096,
  0.0105; the SAMPLE rows give 0.0086 for gain(0)) — **Status**: Unverified, and the only K > 2 evidence is against it: the K = 6 record gives 0.0158, 0.0401 and 0.0632
  (R1, recomputed), though from a saturated circuit — **Method**: Measured in Phase 3. Nothing decides on this assumption: the
  go/no-go and the failure readings use the spread observed at look 1 and at the stopping look (Phase 3); the K = 2 numbers
  are used only for the sizing tables, which say what the design could resolve if A9 holds
  Correction note, 2026-12-24 (lamina-tj7.7): the K = 6 record cited in A9 is withdrawn (ledger row lam-26). That build had three code defects
  (the 2026-12-12 revision in Revision History lists them), so its spreads are no evidence for or against A9. No original text changed.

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
cost is twice K = 6's cells (Performance Expectations).

### Technical Design

Provenance of each term. "Print" is R&G 2001; "borrowed" is a later Grossberg-school paper's print, used where R&G are
silent; "engineering" is our choice, recorded.

| Term | K = 2 | K = 12 | Source at K = 12 |
| --- | --- | --- | --- |
| Front-end filter (eq 10) | round DOOG, sigma2 0.5, radius 3 | elongated DOOG: sigma 0.5 across, 1.5 along, offset sigma2/2 across; radius 5 | Print for sigma2 and offset; borrowed for the ratio 3 (ARTSCENE eq 7), supported by R&G's own text (R5); engineering for the radius (3 SDs of the long axis); engineering also for the lattice taps: a tap is the integral of the rectified kernel, [D]+ of eq 8 or [-D]+ of eq 9, against the bilinear hat of the tap over the 2 x 2 cells around it (8 x 8 sub-samples per cell, `LaminartFrontEnd.lobeTap`), not a point sample. An SD of 0.5 across is below the lattice spacing. Point-sampled, the lobes sum to 0.23 on the axis planes and 0.37 at 15 degrees, because the dipole's zero crossing falls on a cell centre at the axes, and the first K = 12 front end rescaled each lobe to eq 10's K = 2 lattice sum, 0.229, which equalized the mass and not the drive. Integrating the rectified kernel gives every plane the continuum's lobe mass, 0.383 (the planes agree to 0.5%), with no rescale. The hat is the lattice's own interpolation: weighted by it, a field that is linear across the kernel gives its continuum value on every plane, which a box over the cell, reading the field as constant in each cell, does not. K = 2 keeps eq 10's point samples (lobe 0.229) |
| Eqs 6, 7 (LGN feedback sums over orientation) | as printed | times 1/S_12, S_12 derived from the front end | Engineering: S_12 is the response of all 12 planes to a straight edge over the edge's own plane's response, each summed over a strip along the edge (6 cells either side of its centre, 3.5 across it), over the edge planes 0 to 5 (planes 6 to 11 are their transposes and mirrors) and 8 offsets across a cell, computed by the production front end at construction (3.4996), so one edge contributes one plane's worth as at K = 2. A sum along the edge is used because the response at one cell depends on where the edge falls on the lattice: the earlier definition, plane 0's axis edge read at the centre cell, was 3.766 with the point-sampled lobes and is 4.80 with these, while S for plane 1's edge read the same way is 3.82. Summed along the edge, S is 3.38, 3.48, 3.63, 3.35, 3.63 and 3.48 on planes 0 to 5, within 4% of their mean 3.49 |
| W+, W- same orientation (r = k) | printed kernels | printed kernel turned to plane k (the jho rotation, mass-preserving) | Print, rotated (jho method kept) |
| W+, W- cross orientation (r != k) | printed cross kernel | printed cross kernel turned to plane k, times w_v(r, k) | Borrowed: w_v is Bhatt A.19's perpendicular-peaked orientation profile with omega_v = 0.84 (layer 4), normalized over r != k to sum 1, so the cross mass is the print's |
| T+, T- same orientation | printed diagonal | printed diagonal interpolated over the target's angle (jho) | Print at planes 0 and 6; engineering between |
| T+, T- cross orientation | printed off-diagonal | printed off-diagonal (interpolated over target angle) times w_m(r, k) | Borrowed: Bhatt A.19's profile with omega_m = 2.5 (layer 2/3), normalized over r != k |
| H (eq 20, eq 21's drive) | printed, same plane only | h(d) c(r, k, m, n), r and k any planes, (m, n) the displacement along and across the target's axis in lattice cells | Print for h(d), the centre column of R&G Fig 8 by distance (value rule and interpolation as in R11), which takes the place of eq 26's distance factor and of C_L; borrowed for c: RGM eq 26's cos^90((theta_r - theta_k) - arctan(2n/m)) times exp(-11 (n/m^2)^2), with the m = 0 column taken as the limit (n = 0: cos^90(theta_r - theta_k), which is 1 for r = k; n != 0: 0). Readings: the leading sgn(m) is a flank label (MRG eqs 22-23) that R&G's single H does not use, so both flanks are positive; the two-argument arctan equals the one-argument one under the even power 90; the internal sgn(m) is dropped so the kernel is half-turn symmetric (A3). Engineering: (m, n) in lattice cells, isotropic, in place of RGM's printed (2m/C_L, 2n/C_W) = (m/5, n), which leaves a kernel about three cells wide with no 30-degree support at this geometry (R11); no bilinear rotation of H; weights below 1e-3 of the kernel's peak dropped, then each target plane's taps scaled in two blocks (engineering). The total over every source plane is the printed kernel's mass (V1 7.689, V2 7.097; K = 2 reads H from the same plane only, so that is its mass per target), as W+ and W- keep theirs. And the H support at a target cell from a straight collinear line of that plane's own sources equals plane 0's when plane 0's whole kernel is scaled to the printed mass, per area. The same-plane taps take the factor that sets the line support and the cross-plane taps the factor that takes up the rest of the mass, so eq 26's distribution within each block is kept. The line runs through the target along the plane's edge direction (the direction the weight takes as m). Its sources are the lattice cells, the target's own included, whose centres lie within half a cell of the line (inclusive up to trig rounding: on the 30- and 60-degree planes the cells one row or one column from the target sit exactly half a cell off the line), inside H's reach, each in the target's own plane at unit activity, weighed by the kernel as the circuit takes it (after the drop rule, before the scale). Plane 0 is the reference and plane 6 its transpose. Eq 26's angular factor, cos^90, falls to half at 7 degrees from the target's axis, so source planes 15 degrees apart each add a share and nothing normalized the sum over them: it was 26.1 per target in V1 and 32.6 in V2, 3.4 and 4.6 times the printed mass. That excess moved s by 4.38 (V1) and 5.19 (V2) in the first Euler step at dt 0.1 from u0.9; with the mass at the printed value it moves 0.945 and 0.804. One radial profile sampled on the lattice gives the planes unequal line support, because the curvature factor exp(-11 (n/m^2)^2) is 0.064 for a cell half a cell off the line at m = 1. The factors, same-plane and cross-plane: V1 0.2945 and 0.2945 on planes 0 and 6, 0.3333 and 0.2887 on 1, 5, 7 and 11, 0.3179 and 0.2913 on 2, 4, 8 and 10, 0.3472 and 0.2870 on 3 and 9; V2 0.2175 and 0.2175, 0.2449 and 0.2141, 0.2384 and 0.2150, 0.2667 and 0.2115. The same-plane mass left is 1.02 to 1.20 in V1 and 0.79 to 0.97 in V2 by plane, and the two 15-degree neighbours together carry 1.56 to 1.61 in V1 and 1.33 to 1.38 in V2. The front end's lobes are integrated, not rescaled, Step 2. The rule replaces d991bf8's, which set each plane's total same-plane mass to plane 0's, and the whole-kernel factor of the collinear-line rule that followed it (Step 4 has the diagnostic under all three kernels). K = 2 is untouched. Not carried: R&G's side taps (8.7% of the V2 kernel's mass and 9.3% of V1's, computed
here from `h-v2-r1-k1.txt` and `h-v1-r1-k1.txt` with R11's value rule), so the same-plane on-axis H at K = 12 is
the print's centre column only |
| Orientation competition | absent | in eq 20: inhibition (z + psi)(sum_r T+_rk s_r + m_k), m_k = A_m sum_r,pq w_m'(r, k) G_1(p - i, q - j) F(z_pqr) | Borrowed: Bhatt A.28 with A.19's L (omega_m 2.5, all r including r = k, orientation part summing to 1) and spatial SD 1 (his smallest scale), G_1 his A.3 Gaussian with unit sum (A7), cut at radius 3 and normalised to unit sum over the cut window, with taps that fall outside the lattice dropped and not renormalised; reading: the signal is R&G's F(z) (eq 13, threshold Gamma) in place of Bhatt's [z - 0.005]+, because every layer 2/3 output in R&G passes through F; reading: m joins eq 20's existing shunting inhibition, the place Bhatt's A.21 puts it |
| A_m | absent | 2.5 printed, raised only by the calibration rule | Borrowed value, calibration-adjusted (Calibration below) |
| Fallback: pooled normalization | absent | in eq 20's inhibition: N = 2.0 (mean over the 13 grid points within Euclidean distance 2 of sum_r F(z))^2 | Borrowed from Li 1998 eq A.6; reading: shunting (z + psi) N rather than Li's additive input, to keep eq 20's bounds. The divisor is 13 at every cell: the stimuli are on black, so a grid point beyond the lattice's border holds F = 0 and still counts (lamina-dph; it was the in-lattice count, 9 at the border row and 6 at a corner, and no recorded run used it). Built only if Phase 4 runs |
| Euler schedule of a settle (dt) | dt 0.1 throughout | dt 0.1 from the first step of every settle, K = 12 included; RateCheck stays on for every step | None: the schedule is the print's and the Euler step is the kit's. History: from 2026-12-11 (lamina-82r.10) a K = 12 settle from a set state took its first 40 steps at dt 0.0125 (half a time unit), then dt 0.1, as an engineered departure. After the H rescale per plane (d991bf8) the first Euler step at dt 0.1 from the uniform starts and some speckle starts moved a cell by more than RateCheck's bound of 1.5; the largest dt at which the first step stays within it was 0.0771 (u0.4), 0.0260 (u0.67) and 0.0166 (u0.9). Revision, 2026-12-12 (lamina-82r.22): RateCheck's premise, that a step past 1.5 leaves [-1, 1], holds for the shunting populations only. For the additive m and s (e = 0; s reaches about 7) it was false, and RateCheck now checks the Euler stability condition of every population, dt times its decay rate under 2, with the full lambda including the self-inhibition and cross terms, and keeps the 1.5 bound on the increment of the shunting populations. With the corrected guard, 600 steps at dt 0.1 from step 0, with no warm-up, throw nowhere on the 14 starts (on the kernel of 7f8dc31 the largest dt delta_s (1 + 2 sum T- s) over the first 30 steps is 0.369 from u0.4, 0.528 from u0.67, 0.632 from u0.9 and 0.33 to 0.35 from the speckle starts, against 2; before the correction of H's mass it was 0.667, 1.033, 1.300 and 0.51 to 0.55; `KitScheduleTest` asserts the first 40 steps), so the guard does not require the warm-up. The first-step overshoot that motivated the warm-up was driven by H's mass over the source planes, which 7f8dc31 corrects (u0.9's first step moves s by 0.945 in V1 and 0.804 in V2, it moved 4.38 and 5.19). Removed (lamina-82r.22): `KitSchedule` and `KitScheduleTest` are deleted, and `KitStepGuardTest` keeps the proofs: the first 40 steps at dt 0.1 from step 0 on all 14 starts with the guard on throw nowhere and s's bound stays under 2, and the 14 starts run 640 steps at dt 0.1. Caps stay in time units; the step count of a cap is round(cap / 0.1) at every K, and the time reported is steps x the double of the float 0.1 (25,000 steps read 2500.0000373, as a K = 2 record has always read). The power iteration steps small perturbations of a settled state and kept dt 0.1 throughout. A period-2 Euler cycle (the bound above 2) does not trip RateCheck's 1.5 as a growing step; it shows as a start that does not settle by the cap, which Phase 2 records as a miss, not as a rest (lamina-82r.10) |

What is not changed: every printed constant of R&G; the five `core5-cg4` levers at their values (wp 0.5254, cg 4, lambda
0.9897, tp1 0.7801, Gamma 0.2582); the stimuli, readouts and pass criteria of C1 to C4 and `c2b3` (the sampling rule and
C2b's interval multiplier change for this RDR's runs, Phase 3); attention, which R&G write per
orientation and the port replicates over every plane (`LaminartCircuit.java:292-302`).

What is deleted: the cos^2 source blend, `massScale` and every 2/K factor, and K values other than 2 and 12 (`LaminartOrientations`
throws for them). The jho K = 6 record stays in the README with its commit, 38a5b80, which reproduces it.

#### Calibration of the loop

Definitions. The settled state is where the kit's `drive` stops (largest rate of change at or below 1e-5, cap t = 2500,
dt 0.1), except on the line scene, which is settled to the FP32 fixed point: no value of the state of either area changes by
more than 1e-7 over 100 consecutive steps (tested at the end of each 100-step window against its start), cap t = 5000 (the cap
in time units, mapped to steps as in Step 8: 50,000 at every K). A line-scene settle that reaches the cap without the fixed
point is not settled. Why: at a rate of 1e-5 the line scene's slowest mode, about -0.002 (the K = 2 reference), leaves a state
up to 1e-5 / 0.002 = 5e-3 from its fixed point, five times the start family's bar, and the K = 2 long-run diagnostic
(lamina-82r.21) found three K = 2 speckle starts at 1.5e-3 to 1.9e-3 from the rest state at that stop and at 5.5e-4 to
9.7e-4 at t 5000. The rule applies to the line scene alone (rest, the start family and the eigenvalue's base state); the blank
scene and the 30-degree and isolated-element diagnostics keep the rate rule. A stop rule does not make a state settled. Both rules stop on any state whose increments are below
the float state's rounding step, and a saddle (an equilibrium with an unstable direction) is such a state: in the Step 7 FP32 synthetic test a +0.002 mode freezes within 5e-5 of its
equilibrium however long the run goes, because its increment is below half a rounding step. A scene or start is settled only when its end state is a stable equilibrium: the stop rule was
reached, the largest rate of any integrated variable at the end state is at most 1e-4 (read as one probe step of the circuit, so a rate below the rounding step of a run step still shows;
the rate rule stops the K = 2 blank scenes at 9.98e-6, and the line scene's fixed point has residual 2.4e-7), and the leading eigenvalue there, measured as below, is decided and negative. A start whose
end state is unstable (Re mu not negative), unresolved (the eigenvalue not decided) or still moving (residual above 1e-4) is reported as that, is not settled, and is a miss in part 2.
The leading eigenvalue mu is the eigenvalue with the largest real part of the circuit's linearization about that
state: a small push along its direction grows or shrinks like e^(Re mu t). Re mu < 0 means pushes die away. Li's lambda^1 < 2
is this condition for her two-variable cell pair (R8, inferred); our cells have five state variables in each of two areas plus
the LGN, so her number does not carry over and the general form, Re mu < 0, does.

Measurement, by power iteration on the circuit's linearization (the only method; no Krylov or Arnoldi variant). The first version differenced two FP32 trajectories and is withdrawn (A4, Revision History 2026-12-12).
The state is x, the integrated variables of the circuit: V1's v+, v-, m, z and s (the LGN populations and eqs 19 to 21) and V2's m, z and s, 8,736 of them on the K = 2 12 x 52 lattice. The
circuit's x, y and C are equilibrium populations of the staged step and are rebuilt from x. The rate f(x) is the circuit's own: write x into a circuit, rebuild the equilibrium populations, take one Euler step of a probe dt D, and read
(after - before) / D. The rate's resolution is the state's rounding step over D, so a rate far below the rounding step of a run step still shows. D is the largest of 1, 1/2, 1/4 and so on that the Euler guard (on in every run) accepts
from the settled state and from a state one 1e-2 away, and it is halved for the rest of the run if the guard refuses a later state. On the K = 2 line scene it is 0.25, because s's decay rate bound delta_s (1 + 2 sum T- s) is above 2 at D = 1.
From the settled state x0, a direction v is kept in double, drawn from a seeded uniform start (seed 101001, or 101002 for a verification) and scaled to largest entry 1. J v is the finite difference (f(x0 + eps v) - f(x0)) / eps, and the iteration is
v <- v + h J v with h = 0.1, the run's dt, renormalised to largest entry 1 each step: the Euler map of the run's own integration, so what is read is ln|1 + h mu| / h, within 0.15% of mu for a slow mode and 1.4 times it at mu = -5. A round is T / h = 1,000
such steps (T = 100). The log of each step's growth is summed, and Re mu is the slope of the least-squares line of that running sum against time over the last 10 of 40 rounds (eleven points: the start of the window and the end of each of its rounds). The estimate is
decided when the fit's standard error (the residual standard deviation on n - 2 degrees, over the root of the sum of squared time deviations) is under 10% of |slope| or under 1e-6 in absolute terms (which lets a flat slope through); otherwise it is undecided, and undecided
counts as a miss. A rate that does not respond to the perturbation (J v exactly 0, every component rounded away) ends the estimate undecided, as a failure of the measurement; it is never an eigenvalue. There is no marginal verdict: an estimate
near 0 is compared with the target as the number it is. A complex pair (an oscillation, Li's case) does not stop the method: the norm grows at e^(Re mu T) whatever the phase, the largest entry of a rotating difference is not a smooth function of the phase so single rounds scatter, and the scatter of the log about the line is bounded and does
not grow with the window. The perturbation size eps is 2e-2 for every eigenvalue, and the line is also read at 1e-2, recorded beside it and gating nothing. Why 2e-2: on the K = 2 line state the estimate is flat from 1e-2 to 3e-2 (-0.0029096, -0.0029118, -0.0029094), 6% low
at 1e-3 (-0.002742, the rounding of the difference at D = 0.25, which falls as 1 / eps) and 6% high at 5e-2 (-0.003085, the nonlinearity). The FP32 synthetic systems of Step 7, at D = 1, agree across 1e-3 and 1e-2 to 1%. Measured over the whole circuit (V1,
V2 and the LGN coupled), with V2 alone (V1 held at the settled state, its variables not in the field) as a diagnostic.

Scenes. The line scene is the target: the C2a lattice, 12 x 52, one horizontal line of strength 0.2 on rows 5 and 6 in columns 8 to 43, the 8-column margin of C2a's own line scenes, no gap.
The blank scene (the C1 lattice, 12 x 36, no input, from rest) is a sanity check, not a target. Blank rest is the all-zero
state, where F(z) = [z - Gamma]+ and the Hill signals are flat, so every H, T, competition and feedback path through them has
zero derivative there. The couplings that remain (for example x into y through eq 18's P) run one way, so in a suitable order
of the variables the Jacobian is triangular and its eigenvalues are the leak terms on its diagonal, identical at K = 2 and 12
(reasoned from eqs 13 and 18-21, not measured; the rectified terms have a kink at 0, and a perturbation of either sign leaves
them at zero derivative only on the side the push takes).
The check asserts mu12 = mu2 on the blank scene to 10%, which tests the measurement and nothing else. A line at 30 degrees
is a diagnostic. The reference is `core5-cg4` at K = 2 on the same scenes, measured first, in Phase 2.

Target, declared now, two parts.

1. Line eigenvalue. Let mu2 and mu12 be the K = 2 and K = 12 values on the line scene. If mu2 < 0: mu12 <= mu2 / 2 (K = 12
   may relax at no less than half the two-plane rate). If mu2 >= 0: mu12 <= mu2.
2. Start family. The linear target cannot see a second, saturated attractor, which is what the K = 6 circuit had. From each
   of five starts, the circuit is settled on the blank scene and on the line scene: m, z and s of V1 and V2 all set to 0.4,
   to 0.67 (the K = 6 stored level) and to 0.9, and the first two C1 speckle starts of the kit (`c1Start` streams seed 1,
   indices 0 and 1, `perturbStart` type 0 at K = 12; `LaminartCapabilityKit.java:158-172`). On the blank scene every z must
   end at or below Gamma (0.2582, eq 13's threshold; C1's own bar is max z at or below 0.2) by t = 2500. On the line scene the settled state, both it and the rest state at the FP32 fixed point (Definitions), must match the state settled from rest to 1e-3 in
   every z. A start that does not settle by the cap (t = 2500; on the line scene t = 5000) is a miss, and so is a start whose end state is not a stable equilibrium (Definitions). The family is run at K = 2 first (Phase 2 step 1). If K = 2
   misses any start on a scene, the family as declared is not passable by the circuit whose C1 to C4 results stand there, and the start that
   K = 2 misses is dropped from the K = 12 target on that scene only (its other scene stays if K = 2 meets it), recorded with the K = 2 end state; the starts and scenes K = 2 meets stay. If K = 2
   misses every start on both scenes, part 2 is dropped and the calibration rests on part 1 alone, recorded as such.

What may move. A_m only, upward from Bhatt's printed 2.5, to the smallest value on a grid of step 0.25 in [2.5, 10] that
meets both parts. The range: 2.5 is the print and the RDR never goes below it; 10, four times the print, is the most this RDR
will call "Bhatt's term, calibrated". Above that the competition is a different term, and the RDR prefers the declared
fallback (Phase 4) to a larger free gain. A_m multiplies a sum-normalized pool in Bhatt's print and here (A7), so the range
carries no hidden 2 pi sigma^2 unit factor. Verification of a value that meets both parts: the line eigenvalue again from a
cold random direction (seed 101002), and the start family again with two new speckle starts (`c1Start` seed 1, indices 2 and
3, which the search never used) in place of indices 0 and 1, on both scenes. Procedure, every path:

- Test 2.5. If it meets the target, verify it. If the verification passes, A_m = 2.5.
- If 2.5 misses, or its verification misses, test 10. If 10 misses, or meets and its verification misses, the calibration
  fails (Failure readings) and Phase 4 runs with A_m = 10.
- If 10 meets and is verified, bisect on the 0.25 grid between the highest value known to miss (2.5) and the lowest value
  known to pass (10), one point at a time (bisection is sequential), on the assumption that the target is monotone in A_m
  (A6). A point that meets the target is verified at once; it counts as a pass only if the verification passes, and as a miss
  otherwise. Bisection ends when the pass and the miss are one grid step apart; the pass is A_m.
- A pass at a value below a recorded miss is not looked for. If the target is not monotone (A6), bisection can return a
  verified pass that is not the smallest one on the grid; that is accepted and recorded with every point tested.

Harness readings (lamina-82r.10; the code is the reference, and none of these has met calibration data):

- The reference mode runs seven K = 2 starts, the three uniform ones and speckle 0 to 3, so the point's starts (speckle 0 and 1) and the verification's (2 and 3) each have a K = 2 result to be compared with.
- The K = 2 drop is per scene, as part 2 above says. The first reading dropped the whole start when K = 2 missed either scene; that changed before any run.
- The line scene keeps C2a's 8-column margin (columns 8 to 43 of 52). The first reading was full width (columns 0 to 51, margin 0); that changed before any run.
- The blank sanity check agrees when the two estimates are both decided and differ by at most 10% of the reference's |Re mu|; there is no absolute floor and no marginal case.
  The report's TARGET line says `met` only when the sanity check agrees, and otherwise `met (sanity NO)`; the check does not enter the target. The report also prints an EPS line, the line's Re mu at 1e-2 against 2e-2 as a share of |Re mu(2e-2)|, for each file; it is not gated and adds no caveat.
- The line scene's stop is the fixed point of Definitions (a window of 100 steps ends against its start; the change is the largest absolute difference over every value of the state of V1 and V2); `driveToFixedPoint` takes the cap in time units and maps it to steps as round(cap / 0.1), as the rate rule does.
- The bisection takes the lower middle of the grid indices when their sum is odd, so its first point between 2.5 and 10 is 6.25.
- The K = 2 report's simulated time stays n times the double of the float dt of 0.1 (2500.0000373 at the cap), as the kit's records have always had it; a K = 12 time is the double sum of the schedule.
- Every Phase 2 and Phase 3 run takes `-Xmx12g -Dlamina.cortical.rateCheck=true` (the scripts set them), the K = 2 reference included, so a K = 2 step past the bound or not a number stops the run and is not recorded as a result; the calibration and
  capability entry points refuse to start without the property (a test launches each in a fresh JVM without it).

The calibration never reads a capability bar.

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
Rdr101Spectrum.leading(RateField settled, double tMax, int rounds, long seed) -> Estimate(double reMu, boolean decided, double[] history, double[] roundT, String reason)  // linearized power iteration
Rdr101Support.contrast(Geo g, long seed, int stimuli, OrientedWeight h, float[][] planeSpread) -> C0, C30, C60  // Step 4 diagnostic, no circuit
KitSequential  // Phase 3 stopping rule: looks, curtailment, t boundaries, design-alternative futility, per-look append and resume
KitSequential.lookOne(...)  // Step 10: gain(0) first, then the 30/60 arms, reversal check, go/no-go on E against 0.488 s_hat
KitRateField implements RateField                            // the circuit's own FP32 rate over V1's v+, v-, m, z, s and V2's m, z, s (lamina-82r.22)
setting keys: K=12, am=<A_m>, ln=<0|2.0>
```

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| K = 12 kernels | `LaminartOrientations` | Replace the blend and mass rule; keep `turned` for W+ and W-; add the H construction and the cross profiles. |
| Elongated filter | `LaminartFrontEnd.doog` | Extend: a second kernel function used at K = 12. |
| Orientation competition | `LaminartCircuit.sums`, `layers` | Extend: one more `WeightedSum` per area and one more inhibitory `Term` on eq 20, built only at K = 12. |
| Stability measurement | `Rdr098Stability` | Reuse the perturbation set (m, z and s of V1 and V2); the kit's rate field and the linearized power iteration are new (`KitRateField`, `Rdr101Spectrum`). |
| Capability runs | `LaminartCapabilityKit`, `LaminartC2bRedraw`, `LaminartMinimal` | Reuse; add the setting keys `am` and `ln`, the selectable sequential rule (`KitSequential`, Step 9) and the C2b go/no-go. |
| Support diagnostic | `LaminartC2bRedraw.recipe`, `patch` | Reuse the generator and renderer; add `Rdr101Support` (Step 4). |
| Step cost and heap | `LaminartStepBenchmark` | Reuse at K = 12. |

### Decision Rationale

The design follows the three things every grading model has (R5, synthesis note) and takes each from a printed K = 12 source
in the Grossberg school where one exists, keeping R&G's equations as the frame: the bipole is still eq 20's H, the competition
enters eq 20's existing shunting inhibition, and the same-orientation balance that R&G's bipole property depends on keeps
the printed same-plane weights with no 2/K cut. It is not the print's exactly: H loses R&G's side taps (8.7% of V2's mass,
9.3% of V1's), and T is printed only at planes 0 and 6 and interpolated between (provenance table).

The bipole's angular term is the one place where no printed kernel does the job, and the decision is made on R11's numbers.
RGM's eq 26 at its printed index scale is a line about three cells wide: it gives the 30-degree pairs of `c2b3` no collinear
support and leaves the staggered arm ahead (C30/C0 = -0.013). Gove's eq 34 is co-circular but penalizes the tangent's
orientation, which folds 120 degrees onto 60, so it weights 30- and 60-degree pairs alike and again favours the staggered arm
(-0.136, -0.104). Hansen's kernel links only parallel collinear cells. Bhatt's psi_z of 1e-4 admits only exact lattice
matches. Taking any of these as printed would make the K = 12 test of C2b fail by construction, which would say nothing about
whether the circuit can grade. So the RDR engineers the angular term and records it: RGM eq 26's curvature and co-circular
factors, which grade by position angle (the approximation arctan(2n/m) of the tangent 2 arctan(n/m) is 11 degrees off at a
30-degree position and 46 degrees off at 60, and the curvature factor falls from 0.93 to 0.13), evaluated on lattice cells.
That choice keeps eq 26's printed constants lambda 90 and mu 11 and its arctan(2n/m) term. It drops these printed things:
the index scale (2m/C_L, 2n/C_W), so C_L 10 and C_W 2; the distance factor exp(-beta (m^2 + n^2)) with beta 0.8, replaced by
R&G's own h(d), which carries the length C_L set; the leading sgn(m) as a sign (both flanks positive); the sgn(m) inside the
cosine (A3); and eqs 21-22's own signal [V - T]+ (T 1e-5), gain G 2.0 and short-range term h^s, in place of which R&G's eq 20
applies H to F(z). Of the readings tried, two order 0, 30 and 60 the way C2b asks: this one, with r = (C30 - C60) / C0 =
0.211, and the literal internal sgn(m), with r = 0.035 (R11). This one was chosen for its margin and for the half-turn
symmetry a single bipole kernel with two like flanks should have (A3). Those orderings are of the continuous weight on R11's interior pairs; the lattice kernel the circuit
takes, rescaled per plane, gave r = 0.4867 and C30 above C0 in V2 with distractors at seed 2001 (Step 4), so what the circuit's C2b can grade is a measured property of that kernel, not the ordering above. It was chosen on geometry, before any circuit run, and is declared with the bars; a C2b result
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

**Reason for rejection**: The test of the remedy is bounded (Step 8: Cost and heap; Performance Expectations) and built from printed terms. This stays the recorded outcome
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
  weight, and the staggered arm, sign-averaged over its same-sign and opposite-sign pairs, gets 0.114 to 0.137 against 0.001
  to 0.010 in the collinear arm, so its H contrast is negative at both angles (R11).
- RGM eq 26 at its printed scale (eqs 21-22): about three cells wide; C30/C0 = -0.013 at the cell level (R11).
- RGM eq 26 with an isotropic scale of 5 (the printed along-axis scale applied across too): C30/C0 = -0.034 (R11).
- K = 16 (Grossberg, Kuhlmann and Mingolla 2007): more cost, constants printed for a different model.

## Trade-offs

### Consequences

- C2b becomes testable on a circuit whose 30 and 60 degree elements lie on their own planes, with a kernel whose support was measured
  on the `c2b3` stimuli (Step 4: V2 r 0.4867 with distractors, C30 above C0, so it does not order the contrasts as R11's interior pairs do).
  The kernel is an engineered reading of RGM eq 26 (lattice-cell scale), not RGM's printed kernel; a C2b pass is a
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
  and was expected to be small: R11 puts the H contrast at 30 degrees at 0.21 to 0.42 of that at 0 degrees. The production kernel at seed 2001 (Step 4) gives
  C30/C0 = 1.29 and r = 0.4867 in V2 with distractors.
  **Mitigation**: The C2b criteria are not changed. Phase 1 Step 4 computes C0, C30 and C60 on the first 36 `c2b3` stimuli
  with distractors, spreading each element over planes by the production front end's measured tuning; Phase 3 uses it in a
  declared go/no-go (A8) so the C2b budget is not spent on a separation below the minimum detectable effect.
- **Risk**: The engineered H scale (lattice cells, in place of RGM's printed (m/5, n)) is the part of the design a C2b result
  depends on most, and it was chosen knowing which reading grades.
  **Mitigation**: It is declared now, on geometry alone (R11), with no circuit run; the README records it beside any C2b
  result; no other scale is tried after a run (Failure readings).
- **Risk**: The 4 x 2 bars of `c2b3` are too small for the elongated filter to tell 30 from 60 degrees. (Realised, and answered by
  `c2b4`'s 12 x 1 bars, Step 4, 2026-12-12.)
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
FP64 and FP32 synthetic tests, the freeze test and the two-eps check). Diagnosis: the per-plane traces of the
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
(SDs 1.5 and 0.5); each lobe, [D]+ and [-D]+, sums to the continuum's mass 0.3829 (taken by quadrature in the test) to 0.3% on every plane, and the planes agree to 0.5%; on a straight step edge of unit contrast
filling a 31 x 31 lattice, the complex-cell response of a plane 30 degrees off is at most 0.6 of the aligned plane's (R7 gives
0.50 for a continuous edge; today's filter gives about 0.87). The measured ratios at 15, 30, 45 and 60 degrees are written to
the test report.

Revision (2026-12-12, integrated lobes). Measured on a 41 x 41 lattice with unit-contrast step edges at each plane (8 x 8 coverage per cell, v from eq 4
at equilibrium with no feedback, the production simple cells), the response of the edge's own plane summed along the edge
(per unit length, mean over 16 offsets across a cell) was 0.7005, 0.6207, 0.6290 and 0.8060 on planes 0, 1, 2 and 3 with the point-sampled
lobes rescaled to eq 10's sum, a 30% spread, and the planes' tuning about the preferred plane was lopsided (plane 1: the neighbour toward
the axis 0.720, away 1.173). Read at the centre cell only, the axis planes had 26% less drive than 45 degrees (0.480 against 0.648). The
cause was in the sampling: the across-edge SD of 0.5 is below the lattice spacing, so an axis plane's lobes sit on the tails of the
dipole (at plus and minus one cell) and an oblique plane's near its peak, and the lobe mass the rescale equalized was not the drive.
The taps are now the rectified kernel integrated against the lattice hat (provenance table). Every plane's lobes then carry the
continuum's mass without a rescale, and the response summed along the edge is 0.6464, 0.6462, 0.6437 and 0.7375 on planes 0 to 3: planes 0, 1 and 2 agree to
0.4%, plane 3 is 14% above (a 15% spread over planes 0 to 3), and the tuning is symmetric (plane 1: 0.742 and 0.719). The 45-degree excess is in
eq 11's minimum, not in the filter (inferred from the two checks that follow). The lobe response R of eq 8 before the minimum, summed along the edge, is the same on every plane
to 5%, and on an edge ramped over an SD of one cell, which the lattice resolves, plane 3 is within 0.3% of plane 0. A gain on the filter scales min(R, L)
and would equalize this one edge's rendering only, so none is applied. Eight-by-eight area means of D taken before the rectifier, the first
alternative tried, left the lobe mass at 0.24 on the axis planes and 0.32 at the oblique ones. The R7 bound holds: a plane 30 degrees off
the aligned one answers 0.536 of it (the test's bound is 0.6).

#### Step 3: Cross-orientation profiles and the mass rule

Tests: for every target plane, the same-plane W+, W-, T+ and T- equal the printed same-orientation value (rotated kernel for W,
interpolated diagonal for T) to float precision; the cross weights over r != k sum to the printed cross mass to 1e-6; the cross
profile is largest at the perpendicular plane; no 2/K factor remains (`massScale` deleted, and with it the K = 4 and 6 cases of
`LaminartOrientationsTest.aTargetReceivesTheTwoPlaneMass` and the K = 6 mirror test, rewritten for K = 12). S_12 is computed at construction,
is greater than 1, is the mean over edge planes 0 to 5 of S summed along the edge (each plane within 5% of it, the test's own measure on a larger lattice) and eqs 6-7 at K = 12 equal the printed sums times 1/S_12 on a hand-built x.

#### Step 4: H at K = 12

Tests on `LaminartOrientations.bipole`: on-axis same-plane taps equal R&G's radial profile (V1 and V2); the kernel is
symmetric under the half turn and under the mirror about the target's axis (A3's reading); a plane at +a and one at -a mirror
each other; the H support from a straight collinear line of a plane's own sources (the provenance row's line, built in the test from the geometry, not from the production helper) equals plane 0's to 1e-6 on every plane, per area; each target plane's same-plane taps are the unscaled taps times one factor and its cross-plane taps times another (the first is the axis plane's line support over the plane's own, times the axis plane's factor); every target's all-source mass is the printed kernel's to 1e-9, for the kernels `LaminartOrientations.kernels` builds as well; planes 0 and 6, and the 30- and 60-degree planes as lattice transposes, have equal same-plane mass to float precision; and every plane's factors, line support, same-plane mass and all-source mass is written to the test report. Continuous-formula asserts, separate from the lattice-kernel tests:
`LaminartOrientations` exposes the weight function h(d) c(r, k, m, n) at real displacements, and the test evaluates it at the
C2b centre displacements (distance 8, V2, h by R11's value rule and interpolation). A 30-degree opposite-sign pair, at
displacement (6.928, -4) in the target's frame with the source plane 60 degrees from the target's, gets 0.1803 of the
collinear weight to 1e-3 absolute (R11's 0.18; 0.18034 recomputed by the gate critic); a 60-degree opposite-sign pair and
same-sign pairs get below 1e-6. The lattice kernel itself is tested by the symmetry and mass asserts above and by the circuit
test below, not against these values, because its taps sit at integer displacements. Then a circuit test: on a 9 x 9 K = 12 lattice with z set in two cells (a co-circular 30-degree
pair) and zero elsewhere, the H F(z) scratch at the target equals the hand sum of kernel times F(z) to 1e-6.

The support diagnostic (`Rdr101Support`, no circuit loop) computes C0, C30 and C60 as in R11 on the first 36 `c2b3` stimuli
(the stimuli of record, seed 2001) with their distractors, in V1 and V2, with each element's activity spread over planes by the production K = 12 front end's
complex-cell response to that element (the measured tuning, not R7's), and the target plane the element's own. A unit test
first reproduces R11's interior-pair values (one plane, no distractors) to 1e-3, with h(d) built by R11's rule: entry e is
(e + 0.5) cmax / 64 (0 for e = 0), linear between integer d, the last segment falling to 0 at the next integer. The ratio r =
(C30 - C60) / C0 in V2 is recorded in the README before Phase 2, with the pre-check E0 = r x 0.0183 (Phase 3); Phase 3's
go/no-go uses r.
R11's reproduction tests evaluate the continuous weight, which the rescale does not touch, and are unchanged. The production kernel is expected to order the three
contrasts C0 > C30 > C60; that expectation is stated apart from r, and the report gives (C0 - C30) / C0 beside r = (C30 - C60) / C0 (a test prints the ordering and does not assert it).
The diagnostic ran three times, in this order: with H unscaled (before any rescale), with d991bf8's same-plane-mass rescale, and with the collinear-line rescale of the provenance row. At seed 2001, the first 36
`c2b3` stimuli, the measured spread:

| area, sources | H | C0 | C30 | C60 | r | (C0 - C30) / C0 | C0 > C30 > C60 |
|---|---|---|---|---|---|---|---|
| V1 with distractors | unscaled | 0.0948 | 0.1180 | 0.1784 | -0.6373 | -0.2450 | no |
| V1 with distractors | same-plane mass | 0.0948 | 0.2493 | 0.3769 | -1.3465 | -1.6306 | no |
| V1 with distractors | collinear line | 0.0948 | 0.2554 | 0.3861 | -1.3795 | -1.6951 | no |
| V1 no distractors | unscaled | 0.9878 | 0.5603 | 0.0458 | 0.5208 | 0.4328 | yes |
| V1 no distractors | same-plane mass | 0.9878 | 1.1837 | 0.0969 | 1.1003 | -0.1983 | no |
| V1 no distractors | collinear line | 0.9878 | 1.2128 | 0.0992 | 1.1273 | -0.2277 | no |
| V2 with distractors | unscaled | 0.3028 | 0.1970 | 0.1227 | 0.2454 | 0.3493 | yes |
| V2 with distractors | same-plane mass | 0.3028 | 0.3655 | 0.2277 | 0.4553 | -0.2074 | no |
| V2 with distractors | collinear line | 0.3028 | 0.3908 | 0.2434 | 0.4867 | -0.2907 | no |
| V2 no distractors | unscaled | 0.9157 | 0.5266 | 0.0484 | 0.5222 | 0.4249 | yes |
| V2 no distractors | same-plane mass | 0.9157 | 0.9771 | 0.0899 | 0.9689 | -0.0670 | no |
| V2 no distractors | collinear line | 0.9157 | 1.0445 | 0.0961 | 1.0357 | -0.1406 | no |

C0 is the same in all three, because the 0-degree target is plane 6, whose factor is 1. Either rescale raises C30 and C60 (the targets of the oblique elements are off-axis planes) and, in V2 and in V1
without distractors, takes C30 above C0. The collinear-line rule, which equalizes what a straight line of own-plane sources gives each target, raises them a little more than the same-plane-mass rule did, so
the ordering the unscaled kernel gave in V2 is lost under it: the production kernel does not grade C0 > C30 > C60 at this seed, in V1 or V2, with or without distractors. The oblique planes' all-source
mass is 1.4 to 2.2 times the axis planes' (provenance row), and the cross-plane taps, which the line rule does not look at, carry most of it. r in V2 with distractors, 0.4867, is above the pre-check's 0.28 (Phase 3), as it was after
d991bf8 (0.4553) and not before the rescale (0.2454); the rule and the 0.28 are not changed. No Phase 2 or Phase 3 run has used H at K = 12.

Revision (2026-12-12, area-sampled H). The rescale above was large because H was read at cell centres. eq 26's angular factor,
cos^90, is narrower than a cell at the kernel's reach, so the cells of an oblique plane's line, which sit up to half a cell off its
axis, lost most of their weight, and the factor of 1.4 to 2.3 that restored the line also inflated every off-axis tap of the oblique
planes. In c2b3 the 0-degree targets are always on axis planes and the 30- and 60-degree targets never are, so the factor alone moved
C30 and C60 above where the kernel puts them. Each lattice cell of H is now the mean of the kernel over 8 x 8 points spread over the
cell (`LaminartOrientations.BIPOLE_SUBSAMPLES`), the target's own cell keeping the m = 0 limit, h(0) times the cosine factor. The
collinear-line rescale is kept and is now 1.08 to 1.18 in V1 and 1.10 to 1.23 in V2. At seed 2001, 36 stimuli:

| area, sources | C0 | C30 | C60 | r | C0 > C30 > C60 |
| --- | --- | --- | --- | --- | --- |
| V1 with distractors | 0.0839 | 0.1441 | 0.2008 | -0.6756 | no |
| V1 no distractors | 0.9860 | 0.6701 | 0.0568 | 0.6219 | yes |
| V2 with distractors | 0.2740 | 0.2279 | 0.1407 | 0.3182 | yes |
| V2 no distractors | 0.9035 | 0.6319 | 0.0555 | 0.6379 | yes |

The V2 ordering holds over the first 360 stimuli too (with distractors C0 0.294, C30 0.243, C60 0.156). V1 with distractors is out
of order under every kernel computed, the unscaled centre-sampled one included, so it is not a property of the rescale. r in V2 with
distractors, 0.3182, is above the pre-check's 0.28. The K = 12 point run at A_m 2.5 used the centre-sampled kernel; its partial
record is docs/laminart/capability/out/rdr101-k12-am2.5-partial.txt and it does not stand for the revised kernel.

Revision (2026-12-12, H at the printed mass). The area-sampled kernel still summed to 26 to 31 per target in V1 and 33 to 40 in V2
over the twelve source planes, against the printed 7.689 and 7.097, because eq 26's angular factor is narrower than the 15 degrees
between planes and nothing normalized the total over source planes (the provenance row has the arithmetic). Each target's total is
now the printed mass, split between the same-plane and cross-plane taps by eq 26 and the two block factors of the provenance row, and
the collinear line still supports every plane equally. At seed 2001, 36 stimuli, with the front end's integrated lobes:

| area, sources | C0 | C30 | C60 | r | (C0 - C30) / C0 | C0 > C30 > C60 |
| --- | --- | --- | --- | --- | --- | --- |
| V1 with distractors | 0.2526 | 0.1171 | 0.1779 | -0.2407 | 0.5365 | no |
| V1 no distractors | 0.9821 | 0.4640 | 0.0215 | 0.4506 | 0.5276 | yes |
| V2 with distractors | 0.3648 | 0.1801 | 0.1130 | 0.1841 | 0.5062 | yes |
| V2 no distractors | 0.8774 | 0.4465 | 0.0103 | 0.4973 | 0.4910 | yes |

The orderings that held still hold, with a wider margin (C30 / C0 in V2 with distractors 0.49, 0.83 before). V1 with distractors has C0
the largest and C60 above C30, as under every kernel computed. r in V2 with distractors, 0.1841, is now below the pre-check's 0.28
(Phase 3): at K = 2's gain and spread the pre-check says C2b is expected to stop at its go/no-go, a statement the README makes
before Phase 2 and nothing else follows from; the rule and the 0.28 are not changed. A first Euler step at dt 0.1 from the uniform
starts u0.9 and u0.67 moves s by 0.945 and 0.588 in V1 and 0.804 and 0.498 in V2, against 4.38, 2.79, 5.19 and 3.32 before, all under
RateCheck's 1.5.

One K = 12 result moved with the front end and is open. The isolated 0-degree element of the K = 12 calibration setting (core5-cg4, A_m 2.5, a bar 4
cells long and 2 thick on the 10 x 16 lattice, `Rdr101CalibrationTest`) gave V1 0.304 on its own plane and V2 0.045 before; it gives
V1 0.128 and V2 0 now, so the test's assertion that the element drives V2 fails. With the old front end and the new H the values are 0.302 and 0.0445,
so the cause is the front end, and A_m 3.5 and 5 leave V2 at 0. The front end's own response to that bar, summed over the lattice, is 2.20 on the
aligned plane and 1.45 on the one 15 degrees off before, 1.58 and 1.68 now: the old axis-plane lobes, point-sampled with their zero crossing on a
cell centre, answered a bar two cells thick more than the oblique planes did, as they answered a step edge less. K = 12's calibrated settings were
chosen on the old front end and need their runs repeated.

Revision (2026-12-12, readouts over the element's footprint, lamina-c24). The isolated element's V2 of 0 is a readout defect. The C2b
redraw's element, path and distractor readouts, the isolated-element diagnostic, `LaminartMinimal` and the support diagnostic averaged
boundary activity over the element's own pixels. For a bar two cells thick the response of eqs 8 to 12 lies on the cells its edges
occupy, the rows either side of the bar. `ElementFootprintTest` checks this on the 4 x 2 bar of strength 0.2 on the 10 x 16 lattice
against eqs 1 to 4 and 8 to 12 evaluated in double at a grid of 1/16 of a cell, with no lattice, sampled at the pixel centres: the
continuum puts 93.4% of plane 6's response in the bar's pixels plus their 8-neighbour ring and 15.0% in the pixels (0.1447 on the rows
flanking the bar's centre columns, 0.028 inside); the production K = 12 front end puts 91.1% and 5.0% (0.1549 and 0.002). Every readout is
now the unweighted mean of [z]+ over the element's pixels and their ring (`ElementFootprint`), and a ring cell that two elements of one
picture share is assigned to neither. Path elements of a c2b3 or c2b2 picture never share a cell. In c2b3 (200 seeds, three angles, both
arms) every picture has shared cells, between a distractor and a path element or between two distractors, and a path element gives up
17.6% of its footprint on average (a distractor 23.3%); in c2b2 it is 1.2% (2.1%). The footprint a path element keeps differs a little
between the collinear and staggered arms, since the distractors stay and the path elements move. With the readout over the
footprint the isolated 0-degree element of the K = 12 calibration setting reads V1 0.181 on plane 6 against 0.071 on plane 0 and V2
0.0041 against 0 at t = 100 (the test's cap), so its assertion that the element drives V2 holds; V2 is not near convergence there (nothing converges by t = 100 or 400).

The support diagnostic's target cells and source cells are the same footprints (a target's support is the mean over its footprint, a
source's one unit of activity spread evenly over its footprint); `Readout.COVERAGE`, R11's reading by pixel coverage, stays for R11's
reproduction test. At seed 2001, 36 stimuli, the measured spread, the printed-mass kernel:

| area, sources | C0 | C30 | C60 | r | (C0 - C30) / C0 | C0 > C30 > C60 |
| --- | --- | --- | --- | --- | --- | --- |
| V1 with distractors | 0.3643 | 0.1317 | 0.0715 | 0.1652 | 0.6385 | yes |
| V1 no distractors | 0.9255 | 0.3817 | 0.0198 | 0.3910 | 0.5876 | yes |
| V2 with distractors | 0.3537 | 0.1100 | 0.0571 | 0.1498 | 0.6889 | yes |
| V2 no distractors | 0.8343 | 0.3333 | 0.0050 | 0.3935 | 0.6005 | yes |

Read over the pixels' coverage the same four rows were r -0.2407, 0.4506, 0.1841 and 0.4973, and V1 with distractors was out of order.
Reading only the target over its footprint and keeping the sources' coverage weights gives r 0.1463, 0.4153, 0.2117 and 0.4245, with all four orderings holding. r in V2 with distractors, 0.1498, is below the pre-check's 0.28.

The scale of H's indices is an engineered departure. The lattice-cell scale (m and n in lattice cells, h(d) unchanged) was chosen
in A2 and R11 because RGM eq 22's printed scale, m/5 with n, gives a 30-degree opposite-sign pair no support. RGM's text says the
index scaling sets the bipole's length and aspect ratio and that other sizes could have been used, and the lattice-cell scale drops the printed aspect
ratio. Whatever order of C0, C30 and C60 K = 12 gives is a property of this departure and is not evidence about the printed circuit. Probe
`HScaleProbe` (R11's geometry, the continuous eq 26 weight at integer displacements, h(d) unchanged, eq 26's (m, n) scaled; this is
not the area-sampled printed-mass kernel of the pins above, so its production row's r over coverage is 0.190 and not the pinned 0.1841), seed 2001, 36 stimuli, the measured spread, r with
distractors, read over the pixels' coverage and over the footprint:

| reading of (m, n) | V2 C30/C0 one plane, coverage / footprint | V2 r, coverage / footprint | V1 r, coverage / footprint | V2 and V1 order C0 > C30 > C60, footprint |
| --- | --- | --- | --- | --- |
| lattice cells (production) | 0.211 / 0.262 | 0.190 / 0.145 | -0.230 / 0.159 | yes, yes |
| RGM eq 22 as printed (m/5, n) | -0.013 / -0.002 | -0.216 / -0.085 | -0.261 / -0.063 | no, no |
| isotropic (m/5, n/5) | -0.034 / 0.018 | -0.283 / -0.040 | -0.598 / -0.050 | no, no |
| aspect 2 (m/2, n) | 0.138 / 0.125 | -0.264 / -0.017 | -0.760 / -0.031 | no, no |
| RGM eq 21, short range (2m, 10n) | 0.023 / 0.101 | 0.022 / 0.116 | -1.104 / 0.090 | yes, yes |

Read over the pixels the lattice-cell scale was the only one of the five that ordered the three contrasts. Read over the footprint the
short-range scale of eq 21 orders them too, and V1 with distractors is no longer negative under every reading; the printed, isotropic and aspect-2 readings stay negative in
both areas, by 0.02 to 0.09.

Revision (2026-12-12, 0 degrees against 15 on a unit lattice, lamina-c24). A bar 4 cells long and 2 thick cannot separate 0 from 15
degrees at this resolution. Over its footprint the front end's response to the 0-degree bar is larger on the planes 15 degrees off than on
its own plane, in the continuum sampled at the cell centres and on the lattice: summed over the footprint, 1.620 on plane 6 and 1.822
on planes 5 and 7 (continuum), 1.436 and 1.560 (lattice); summed over the image, 1.735 and 1.960 (continuum), 1.576 and 1.684 (lattice, as
before). The settled circuit follows: for the isolated element of the K = 12 setting at t = 400 (not converged) V2's footprint mean is 0.090 on plane 6 and 0.133 on plane 5, so V2's tuning peaks
at plus and minus 15 degrees, while V1 still peaks on the aligned plane (0.246 against 0.195). This is the static pattern of eqs 8 to 12 on this bar,
before any competition. K = 12 stimuli that need 15-degree resolution need longer elements; the length is not chosen here. c2b3's
jitter of 0, 30 and 60 degrees is affected less: the response of the 0-degree bar at the plane 30 degrees off is 1.298 against 1.576 at its own plane (0.82), and
for a 30- or 60-degree bar the own plane leads the nearer neighbour by 3% on the lattice (1.334 against 1.296 over the footprint) and
10% in the continuum (2.265 against 2.060), so the three jitter angles are told apart by their own planes but by a thin margin at 30 and 60, and a 0-degree element answers on planes 5 and 7 as much as
on plane 6, which is the spread the support diagnostic already measures.

Revision (2026-12-12, the c2b4 stimulus, lamina-ucl). An audit of the elements found three defects in `c2b3` beyond its length, and the
C2b measure is redesigned before any further run.

- The elements are matched in luminance and not in retinal drive. The 0-degree element sits on pixel edges and renders as a sharp
  block, the 30 and 60 degree ones are anti-aliased: sum of |u| (eqs 1 to 3) at strength 0.2 is 1.522 at 0 and 90 degrees, 1.238
  at 15 and 75, 1.158 at 30 and 60, 1.247 at 45, and the K = 12 complex-cell total 12.29 at 0 degrees against 9.84 at 30 and 60
  (K = 2: 2.74 and 2.39). C30 against C60 is not confounded (the two are drive-equal); C0 against C30 is, and so is gain(0). At K = 2 a
  drive-matched probe (seed 1001, 8 of 12 stimuli, the 0-degree path elements scaled by 0.761) read gain(0) 0.0130 as rendered and 0.0217
  matched, and gain(0) - gain(30) positive in 8 of 8 either way (0.0113 and 0.0201); the confound there understated gain(0) and
  did not make the met difference. At K = 12 it is untested.
- A 4 x 2 bar has no orientation tuning at K = 2 at 30 and 60 degrees (the two planes are equal or inverted), and at K = 12 its own plane is
  the maximum in 11 of 24 sub-pixel phases at 0 degrees, 15 of 24 at 15, 14 of 24 at 45, 14 of 24 at 90 (24 of 24 at 30 and 60), so what
  separated the jitter angles in `c2b3` was the footprint.
- The dilated footprints of path and distractor elements share cells: path elements lost 17.6% of their footprint cells in `c2b3`.

`c2b4` (`LaminartC2b4`, test side) keeps the contour measure, the stagger (3 rows), the path of five elements, the three paired
contrasts and the footprint readout, and changes the elements:

- A 12 x 1 bar (half length 6, half thickness 0.5). At K = 2 its own plane is the maximum in 24 of 24 sub-pixel phases at every angle
  (own over other 8.3 at 0 degrees, 9.5 at 90, 2.3 at 15, 1.37 on average and 1.29 at worst at 30 and 60). At K = 12 on the lattice
  front end its own plane is the maximum at every angle in steps of 15 degrees (both signs) at every phase tried (12 phases per angle on a
  24 x 24 canvas), with a worst margin over the best other plane of 1.085 at 0 degrees, 1.223 at 15, 1.231 at 30, 1.145 at 45,
  1.228 at 60, 1.219 at 75 and 1.093 at 90. Against the continuum evaluation of eqs 1 to 4 and 8 to 12 (double precision, 1/16-cell
  sub-grid, no lattice, `ContinuumFrontEnd`) the own plane is the maximum at every phase at 15 to 75 degrees (worst margin
  1.30 to 1.32). At 0 and 90 degrees the continuum's own-plane margin is 1.36 and 1.43 on average and falls below 1 at some phases (18
  of 24 phases at 0 degrees, 19 of 24 at 90), so the margin at the two axis angles is the thin one (the lattice front end's total C is 0.52 to
  0.76 of the continuum's over a footprint, 0.59 to 0.63 at 15 to 75 degrees). Longer bars tune better at the axes (16 x 1: 23 and 24 of 24 in the
  continuum) and need about 112 columns; 12 x 1 is the design.
- Every element at every angle is rendered at a random sub-pixel phase (centre row and column plus U[0, 1)), 16 x 16 coverage, and
  scaled so that the retinal drive equals strength times a unit: the drive of a pixel-aligned horizontal 12 x 1 bar of luminance 1
  (15.005857). The retina is linear and positively homogeneous with zero padding, and does not depend on K, so the scale is exact (largest
  relative error over 3,522 rendered elements 1.7e-7).
- Spacing 16 (end-to-end gap 4, inside the W+ reach of 6), canvas 36 x 88 (3,168 cells, c2b3's 960): a distractor is placed only if its
  footprint shares no cell with a path rendering (every beta, both arms) or an earlier distractor and lies one pixel inside the border.
  The check over 36 stimuli at seed 2001 (216 pictures) finds 0 pictures with a shared cell, 10 to 13 distractors placed per
  stimulus out of 18 drawn, and the staggered and collinear arms identical off the path.

`LaminartC2b4Test` pins each property: the element's shape; own-plane tuning at K = 2 (margin 1.2 or more at every angle and phase) and K = 12
(1.05 or more), the continuum's own-plane peak at 15 to 75 degrees, the 4 x 2 bar's lack of it; drive equal to 1e-5 relative over
300 random angles and phases, with the luminance sum varying by more than 20% at equal drive; random phases (deciles); no shared footprint
cell over 120 seeds, 3 betas, 2 arms; the staggered arm the collinear arm moved by whole rows; the retina equal at K = 2 and 12.

Result at K = 2 (lamina-88e, 2026-12-12; README, "Result, K = 2"; `out/c2b4-core5-cg4-k2.txt`): `core5-cg4`, kit, seed 2001, the sequential rule with r = 1 (so the
go/no-go does not stop a K = 2 measurement: E 0.0152 against 0.488 s_hat 0.00092). Stopped at look 3 (n = 24), all three contrasts met:
gain(0) 0.0152 [0.0046, 0.0258] (n = 8, look 1), gain(0) - gain(30) 0.0144 [0.0027, 0.0262] (n = 8, look 1), gain(30) - gain(60) 0.0016
[0.0005, 0.0027] (n = 24, t 3.81 against 2.625); gain(30) 0.0013, gain(60) -0.0003 (n = 24). At c2b3 the same setting gave gain(0) 0.0183,
gain(30) -0.0067, gain(0) - gain(30) 0.0251 and a reversed 30-60 (-0.0127). The contrasts' SD is 0.0019 to 0.0035 against c2b3's 0.0085 to 0.0105. One seed, one run;
c2b4 differs from c2b3 in length, spacing, canvas, phase and drive together, so the run does not isolate which change moved the 30-60 sign. A K = 2
circuit that meets C2b on c2b4 changes what the K = 12 work (this RDR) is for: R1's failure at K = 2 was a property of the c2b3 stimulus at least in part.
K = 12 on c2b4 is not run.

Cost, measured at K = 2: 112 settles in 3,442 s wall on 6 cores (hellmini `lab-mac-m`), 30.7 s per settle (about 185 core-seconds), 3.7 times c2b3's
8.3 s per settle, the 3.3 times of the cell count. At K = 12 (117 ms a step against 3.5 ms at K = 2 on 20 x 48, a factor 33; Step 8) a settle at the same step
count is about 6,100 core-seconds, and a run that stops at look 3 as the K = 2 run did (112 settles) about 190 core-hours, 24 hours at 8 cores, up to four times that
if K = 12 settles run to the cap of t 2500. The Performance Expectations figure for a run to n = 36 with every arm (1.4 to 2.1 h per stimulus at 20 x 48, 52 to 74 h)
becomes about 4.6 to 7 h per stimulus and 170 to 245 h (inferred from the cell count). The ratio r of this step was computed on `c2b3` elements and must be recomputed on
`c2b4` before a K = 12 c2b4 run (Rdr101Support, no circuit loop); the E0 pre-check and the go/no-go use it. `c2b3` and its records stand as recorded.

#### Step 5: Orientation competition in eq 20

Tests driving `LaminartCircuit` at K = 12: with z set at one position in plane 0 only, the competition scratch at plane 6 equals
A_m w_m'(0, 6) G_1(0, 0) F(z) to 1e-6; one Euler step from a constructed state gives dz equal to eq 20 evaluated term by term
(lambda [y]+, H F(z), attention, T+ s, m) to 1e-6; on a 1 x 1 position with constant drives the settled z equals the eq 20
equilibrium (E - psi I) / (1 + E + I), with I including m, to 1e-5. The fallback term N gets the same three tests with
`normalizationGain` 2.0.

#### Step 6: Setting keys

`LaminartCapability.parse` takes `am` and `ln`; `K=12` without `am` uses 2.5; the kit harness refuses `am` or `ln` at K = 2.

#### Step 7: Power iteration

Tests on synthetic rate fields (`Rdr101SpectrumTest`, 200 variables, seeded; the FP32 fields take the rate as one float Euler step of 1 over 1, as the kit does). FP64: a leading real eigenvalue -0.01 recovered to 0.5%; an unstable +0.002 to 0.5% with the right
sign; a complex pair -0.005 plus or minus 0.05i recovered as the Euler rate of its slowest block to 5% and decided; a dense 30-variable system (A = Q diag(lambda) Q^T) to 1%. FP32: the slow modes -0.0029 (the K = 2 line state's) and -0.01 recovered to 1% at eps 1e-3 and at 1e-2
and agreeing across them to 1%; the +0.002 mode positive, decided and within 1%; the pair to 5%. Growth that does not settle stays undecided: a pair whose blocks all turn at one rate (the largest entry swings by up to sqrt 2) about an Euler rate of -2e-4 has a standard error above 10% of its slope.
The test that a trajectory cannot do this: a float state 2e-5 off its equilibrium under a -0.0029 mode does not move in 10,000 time units (an increment of 5.8e-9 is under half a rounding step at 0.4), and the linearized iteration reads the mode on the same system.
A rate that does not respond (spectra of +5e-6 and -5e-6 at eps 1e-4, every difference rounded to 0) is undecided with the reason "did not respond", has no rounds, and is not 0. On the kit (`KitRateField`, a small circuit): the field holds V1's v+, v-, m, z, s and V2's m, z, s; the circuit it reads is never written;
the rate at the base and at a perturbed state is the circuit's own Euler step from the state written, bit for bit; V2 alone has V1's variables out of the field and its rates at the base equal the whole field's V2 rates; eps 1e-2 and 2e-2 agree to 1% on the settled small circuit. Settle verdicts (`Rdr101CalibrationTest`):
a stable equilibrium is STABLE with its eigenvalue to 10%; a saddle with a +0.002 mode, whose rate is exactly 0 at its equilibrium so that every stop rule would have stopped on it, is UNSTABLE and not settled; a state 1e-2 off its equilibrium is MOVING with no eigenvalue read; a rate that does not respond is UNRESOLVED.

#### Step 8: Cost and heap

`LaminartStep8Bench` (the benchmark is that class; an earlier draft of this RDR called it `LaminartStepBenchmark`), run by `docs/laminart/bench/run-rdr101-step8.sh`, measured K = 2 and 12 on 20 x 48 and 12 x 52:
ms per step and retained heap per circuit at batch 1, 2 and 6. The circuit takes a batch (`LaminartCircuit.java:118`, `:135-145`); the kit uses 1. Commit 1be3004, on chas under a `lab-m` grant (8 CPUs, a shared and loaded host),
OpenJDK 25, -Xmx12g, dt 0.1, V1 and V2, a bar-and-line stimulus, the Euler guard off, best of three 3 s runs after 100 warm steps. One thread, one circuit (batch columns are ms per settle-step, the step time over the batch):

| K | lattice | batch 1 | batch 2 | batch 6 | retained per circuit |
|---|---|---|---|---|---|
| 2 | 20 x 48 | 3.53 | 3.33 | 3.27 | 26 MB |
| 2 | 12 x 52 | 2.06 | 1.97 | 1.93 | 15 MB |
| 12 | 20 x 48 | 117.31 | 113.04 | 110.17 | 1,165 MB |
| 12 | 12 x 52 | 65.19 | 64.52 | 63.22 | 670 MB |

Threads, each its own circuit, K = 12, 20 x 48, batch 1 (per-thread mean ms per step, the worst thread in brackets): 1 thread 120.0, 2 threads 119.6, 4 threads 118.0 (118.8), 6 threads 142.5 (171.1), 8 threads 169.0 (189.6),
which is 8.3, 16.7, 33.7, 35.1 and 42.2 settle-steps per second and 1.2, 2.3, 4.7, 7.0 and 9.3 GB retained. At batch 6, 8 threads: 891.4 ms per step, 148.6 per settle-step, 48.8 settle-steps per second. K = 2 on 20 x 48 at 1, 4 and 8 threads:
3.35, 3.80, 5.00 ms. Construction allocates 6.4 GB (K = 12, 20 x 48) and 3.8 GB (12 x 52), transient, and fits in -Xmx2g.

Findings. K = 12 costs 33 times K = 2 per step. Eight threads give 5.1 times one thread's throughput, not 8, so a per-thread step slows to about 1.4 times. Batch 6 saves 6% per settle-step on 20 x 48 and 3% on 12 x 52 on one thread, and
about 12% at 8 threads (148.6 against 169.0 ms; 48.8 against 42.2 settle-steps per second). That meets the condition this Step wrote ("if batch 6 costs less per settle than six batch-1 circuits"), and the decision is not to batch, on three grounds: a
batched settle steps every member until the slowest has finished, so it pays for the slowest member's length, and a gap between the mean and the longest settle larger than 3 to 13% cancels the saving (no spread of settle lengths was measured);
eight batch-1 circuits retain 9.3 GB, under 12 GB, so the heap does not cap the threads; and the primitive-array rows are not needed (construction fits in -Xmx2g). No batched-equality test was written. This departs from the Step's rule as first written, on those measurements.
Phase 3 runs 8 threads, -Xmx12g, one circuit per thread, circuits constructed one at a time. The same script now runs the benchmark with the Euler guard on, as every RDR-101 run does; the table above is guard-off.

A settle takes round(cap / 0.1) steps of dt 0.1 at every K: a cap of t 2500 is 25,000 steps, 2000 is 20,000, 1500 is 15,000 and 5000 (the line scene's, Calibration) is 50,000. The warm-up of lamina-82r.10 (35 extra steps per K = 12 settle) is removed (lamina-82r.22). Caps and rate tolerances stay in time units.

#### Step 9: Sequential stopping rule in the kit harness

The Phase 3 stopping rule goes into the capability harness as a selectable rule (`KitSequential`), with the kit's existing
12-then-12 rule kept as the default so earlier runs reproduce. Tests first:

- Curtailment for pass proportions: the decision at each look against a brute-force enumeration of the remaining outcomes;
  the thresholds come out as R12's (met only at 36 with 31 or more passes; not met at 2 or fewer of 8, 10 or fewer of 16, 18
  or fewer of 24).
- Boundaries: the z values from the spending function alpha(t) = 2 - 2 Phi(1.95996 / sqrt(t)), two-sided symmetric, at
  t = 8/36, 16/36, 24/36, 1, against a stored fixture of 4.1577, 2.9412, 2.4288, 2.0170 to 1e-4. The fixture comes from R12's
  Simpson-rule recursion (stable to six decimals from 500 to 2000 panels per look) and agrees with the gate critic's
  independent values at three decimals. The independent check of the z boundaries is a multivariate-normal computation
  (`fixture_check_mvn.py`, scipy), committed with its output (`fixture_check_mvn.out.txt`) beside the test: the probability of
  having crossed by each look, computed from the fixture's z values, matches the spending function to 3e-6 in alpha at the
  largest (look 4), about 3e-5 in z. `gsdesign_check.R` (gsDesign and rpact, spending function supplied explicitly) is also
  committed, marked NOT YET RUN because the build machine has no R; it is optional and not a gate. The t multipliers at df 7, 15, 23 are
  the t quantiles of the nominal p computed from the unrounded z, stored as 9.3989, 3.4931, 2.6246 and asserted to 1e-3
  (R12 gives the precision argument).
- Final multiplier: a stored fixture, 2.107, from R12's grid recursion on the t statistic (the smallest value on a 0.001 grid,
  rounded up, at which the computed two-sided type I is at most 0.05). The test does not recompute it. It simulates 10^6
  normal null runs at seed 101001 with the four stored multipliers and asserts two-sided type I at most 0.05 + 3 x 0.000218
  (three Monte Carlo standard errors at 0.05), that is at most 0.0507; R12's run gives 0.0498. The target is "at most 0.05",
  because futility only removes rejections; type I is computed without futility (futility is non-binding for it). The
  recursion script is committed beside the test.
- Futility: the design-alternative conditional power at a look against a closed-form hand value to 1e-6.
- The default rule reproduces the `c2b3` K = 2 record (`out/c2b3-core5-cg4.txt`, `core5-cg4`, seed 2001, n = 12) exactly: the
  12 SAMPLE rows and the three intervals.
- Durability. Today `main` builds each measure's report in memory and prints and appends it to the output file only after the
  measure returns (`LaminartCapabilityKit.java:437-458`, re-read), so a run stopped mid-measure loses every finished sample.
  The harness gains a per-look append: at each look it appends that look's SAMPLE lines and the look's decision line to the
  output file before the next look starts. On start, if the output file exists and holds SAMPLE lines for this measure and
  setting, it reads them, resumes at the first stimulus index not present, and re-derives the decisions of the looks already
  passed from the stored lines. Tests: a run stopped after look 1 and resumed gives SAMPLE lines and decisions identical to an
  uninterrupted run; a file whose lines come from another setting or seed is refused.
- ANCOVA diagnostic: the adjusted estimate and interval against reference values from an independent least-squares solve,
  computed once and stored, to six digits; the population means it centres on (strength 0.20 exactly; the distractor count's
  mean from 10^5 draws of the `c2b3` recipe generator, which runs no circuit) stored in the test.
- Per-contrast stopping against a scripted sequence of looks, including futility applied only to contrasts still undecided.

#### Step 10: C2b look 1 and the go/no-go

The look-1 order and the go/no-go of Phase 3 go into `KitSequential.lookOne` as their own method, separate from the boundary
logic, so they can be tested without a circuit; r is an argument. Tests first, on scripted per-stimulus contour gains for
stimuli 0 to 7:

- The pre-check E0 = r x 0.0183 against 0.005124 (0.488 x 0.0105, unrounded) from a given r, to 1e-9.
- A 0-degree mean at or below zero with no lower crossing (t0 above -9.399): gain(0) not met, read "gain(0) not above zero at
  look 1 (n = 8)" and not as a reversal; the 30 and 60 arms are not run (a settle counter asserts two settles per stimulus, not
  six) and the other two contrasts are recorded "not run".
- A 0-degree t0 at or below -9.399: gain(0) not met, recorded as a reversal; the 30 and 60 arms are not run.
- gain(0)'s conditional power cannot be below 0.10 for a positive mean at n = 8 (f = 8/36, theta = 2.928: for t0 > 0 the
  argument of Phi is negative, so CP0 exceeds 0.5). The CP0 clause stays in the code, and a property test replaces the test
  "a positive mean with CP0 below 0.10": over t0 > 0 and over scripted positive-mean data, CP0 > 0.5 and the 30 and 60 arms run.
- gain(0) passing, and E = r g0 below 0.488 s_hat: "not run at adequate power", with s_hat the SD of the eight 30-60
  differences with divisor 7, checked against a hand value to 1e-9.
- The same data with a 0-30 or 30-60 t statistic at or below -9.399: recorded as a reversal, ahead of the go/no-go (with r small
  enough that the go/no-go alone would have stopped C2b).
- E at or above 0.488 s_hat: C2b continues to look 2 with the look-1 decisions applied.
- Resume: a file that stops at look 1 (gain(0) not above zero, a gain(0) lower crossing, or the go/no-go) resumes from every cut
  to the uninterrupted file.

### Phase 2: Calibration (declared above)

All Phase 2 and Phase 3 runs use `lab-remote --host chas` or `--host qwent` with `lab-m` (Technical Environment).

1. K = 2 `core5-cg4`: Re mu on the line scene (target reference) and the blank scene (sanity), and the V2-only diagnostic.
   The line is taken at eps 2e-2 and the 1e-2 value recorded beside it as a check, not gated (Calibration). Then the start family (five starts, both
   scenes) at K = 2 (the reference mode runs seven starts); a start K = 2 misses on a scene is dropped from the K = 12 target on that scene, as declared in Calibration, and recorded.
2. K = 12 at A_m = 2.5: five eigenvalues (the line; the blank sanity check, mu12 = mu2 to 10%; the 30-degree line diagnostic;
   the line at 1e-2, the check reading; the V2-only line diagnostic), the start family on both scenes, and the
   isolated-element diagnostic. If 2.5 meets the target, its verification.
3. If the target or the verification is missed: the paths declared in Calibration (A_m = 10, then bisection, each pass
   verified).
4. Record A_m, mu2, mu12, the round lengths, and the start-family end states in the README before Phase 3. If no A_m in
   [2.5, 10] passes, go to Phase 4 with A_m = 10.

### Phase 3: Capability runs, one after another, on lab-m

Terms. A group-sequential test looks at the data at fixed sample sizes (looks) and may stop at any of them. The information
fraction t of a look is its n over the final n (8/36 at the first). A spending function alpha(t) says how much of the total
type I error may have been used by information fraction t; Lan and DeMets (1983) showed how to turn one into boundaries at
any looks, and the O'Brien-Fleming type spends almost nothing early, so early boundaries are very wide. Conditional power is
the probability that a test will end above its final boundary, given the data so far and an assumed true effect; futility
stops a test when that probability is low. Curtailment stops a pass-proportion count as soon as the remaining stimuli can no
longer change the verdict. The Clopper-Pearson interval is the exact binomial interval for a pass proportion. An
intersection-union test declares a combined claim only when every part is declared on its own. ANCOVA (analysis of
covariance) adjusts a mean difference for measured covariates by least squares. The minimum detectable effect (MDE) here is
the true difference at which a contrast's sequential test has 80% power (without the look-1 rules; see the go/no-go power paragraph).

Setting `core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=12,am=<calibrated>`. The bars' criteria are the kit's,
unchanged: C1 to C4 seed 1, cap 36 stimuli, exact 95% lower bound at least 0.70 for pass proportions; C3 the attended-over-none
ratio with the kit's bootstrap interval; C2b `c2b4` seed 2001 (Step 4, 2026-12-12; the K = 2 `c2b4` run of lamina-88e is the paired
comparison, the K = 2 and K = 6 runs of `c2b3` are not the same stimuli), response the larger [z]+ over the 12 V2 planes, met when all three paired t intervals on the unadjusted differences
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
  met at the first look where t >= c_k, reversed (not met, with the sign recorded) at the first look where t <= -c_k, with
  c = 9.399, 3.493, 2.625, 2.107 at n = 8, 16, 24, 36. These are the Lan-DeMets O'Brien-Fleming-type boundaries for the
  spending function alpha(t) = 2 - 2 Phi(1.960 / sqrt(t)) at information fractions 8/36 to 1 (z 4.1577, 2.9412, 2.4288,
  2.0170), converted to t quantiles of the same nominal p at each look's df, with the last raised from 2.093 to 2.107 so the
  two-sided type I is at most 0.05 (R12: 0.04995 by grid recursion, 0.0498 by simulation). A contrast that reaches n = 36
  without crossing is not met.
- Futility, C2b only: at looks 8, 16 and 24, for each contrast j still undecided at that look, the conditional power under
  the design alternative, CP_j = 1 - Phi((2.017 - t_j sqrt(f) - theta (1 - f)) / sqrt(1 - f)), with f = n/36, t_j the
  contrast's t statistic, and theta = 6 x 0.488 = 2.928. The design alternative is stated in units of the contrast's own
  per-stimulus SD: 0.488 SD is the effect at which this sequential rule has 80% power (R12, recomputed; 0.76 for gain(0) under the
  look-1 rules, below), so the rule does not
  depend on A9. At the R1 SDs it is 0.0041 (gain(0)), 0.0047 (gain(0) - gain(30)) and 0.0051 (gain(30) - gain(60)). A contrast
  already decided met is not subject to futility. C2b stops as not met when any undecided CP_j is below 0.10. Futility is
  followed in every run and treated as non-binding in the type I calculation. The draft's rule, conditional power under the
  current trend, was dropped: it cut power at delta = 0.005 from 0.78 to 0.67.
- Each bar's README entry records the look at which it stopped, the boundary used, and the conditional powers at that look.

Power, simulated (R12 method; normal differences at the R1 SDs; 10^5 runs per row; final multiplier 2.105, the value before
this revision; at 2.107 the power at the design effect is 0.800 against 0.80, recomputed). These tables hold only if A9
holds. For the 30-60 contrast alone:

| True 30-60 difference | Fixed n = 36 | Sequential, no futility (mean n) | Sequential with futility (mean n) | Current-trend futility (dropped) |
| --- | --- | --- | --- | --- |
| 0 | 0.025 | 0.025 (35.8) | 0.025 (26.4) | 0.019 |
| 0.003 | 0.39 | 0.37 (34.2) | 0.37 (32.1) | 0.30 |
| 0.004 | 0.60 | 0.59 (32.5) | 0.59 (31.6) | 0.49 |
| 0.005 | 0.79 | 0.78 (30.3) | 0.78 (30.0) | 0.67 |
| 0.006 | 0.92 | 0.91 (27.7) | 0.91 (27.6) | 0.81 |
| 0.008 | 0.99 | 0.99 (22.7) | 0.99 (22.7) | 0.95 |

Jointly over the three contrasts, with per-stimulus gains at 0, 30 and 60 degrees modelled as independent with SDs 0.0085 (the interval-derived value of R1),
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
The same rows with the empirical covariance of the 12 K = 2 SAMPLE rows (correlations included) give 0.55, 0.82, 0.98 and
0.99 (recomputed, 10^5 runs). With the covariance of the 24 K = 6 SAMPLE rows instead, joint power is 0.02 to 0.09 at r =
0.21 and 0.03 to 0.21 at r = 0.42 for g0 from 0.0183 to 0.035 (recomputed). If K = 12's spreads are like K = 6's, the design
cannot resolve the 30-60 contrast at these effects, and the go/no-go below is what detects that. Both tables, and these
variants, give power without the look-1 rules (gain(0) judged first and the go/no-go); the procedure as declared has lower
power, stated after the go/no-go.

Pre-check, before Phase 2. With r from Step 4 and the K = 2 gain(0), E0 = r x 0.0183 is compared with the 30-60 MDE at the
R1 spread, 0.488 x 0.0105 = 0.005124, unrounded (that is, r against 0.28). The result is written to the README before Phase 2. If E0 is
below 0.005124, the README says that at K = 2's gain and spread C2b is expected to stop at its go/no-go. Nothing else follows
from it: the calibration and C1 to C4 at K = 12 are results on their own (C1 at K = 12 is the Minimum Viable Validation), and
K = 12's gain(0) and spread are unmeasured (A8, A9), so the pre-check does not stop the work.

C2b look 1 and the go/no-go, declared now, in this order (Step 10 tests it):

1. Run the 0-degree arms (collinear and staggered, two of the six settles) of stimuli 0 to 7. Let g0 be the mean of the eight
   gain(0) values, t0 its t statistic and CP0 its conditional power. gain(0) is judged first: if t0 <= -9.399, that is a lower
   crossing and a reversal; otherwise, if g0 <= 0, gain(0) is not above zero at look 1 (n = 8); otherwise, if CP0 < 0.10, gain(0)
   is futile. Each of these is gain(0) not met and C2b stops (Failure readings); the other two contrasts are recorded "not run",
   since their arms never ran. If t0 >= 9.399, gain(0) is met. For a positive mean CP0 is above 0.5 at n = 8 (f = 8/36:
   CP0 at t0 = 0 is 0.616 and rises with t0), so the CP0 clause cannot fire at look 1; it stays as the rule. The
   screen on g0 <= 0 costs gain(0) power only near the design effect: 0.76, not 0.80, at 0.488 SD.
2. Otherwise run the 30- and 60-degree arms of the same eight stimuli, completing look 1. A lower-boundary crossing (t <=
   -9.399) by gain(0) - gain(30) or gain(30) - gain(60) ends C2b as a reversal (Failure readings).
3. Go/no-go. Let s_hat be the SD of the eight per-stimulus 30-60 differences (divisor 7, df 7) and r the V2 ratio (C30 - C60)
   / C0 from Step 4. The expected 30-60 separation is E = r g0 (A8, a linear proxy) and the minimum detectable effect at the
   observed spread is MDE_1 = 0.488 s_hat. If E >= MDE_1, C2b continues: the look-1 boundary and futility decisions apply,
   then looks 2 to 4. If E < MDE_1, C2b stops and is recorded as not run at adequate power, with g0, r, E, s_hat and MDE_1;
   that is not a "not met" verdict. With 7 df, the true SD lies between 0.71 and 1.80 times s_hat with 90% probability
   (chi-square quantiles), so this is a coarse screen and is declared as one.

At the K = 2 spread the go/no-go passes when E >= 0.005124; at the K = 6 spread (0.0632) it would need E >= 0.031, which r g0
reaches only with g0 above 0.07 at r = 0.42. Look 1 is 8 of the 36 stimuli; the go/no-go spends it before the other 28.

The go/no-go costs power, and the tables above do not show it. The figures here were recomputed by the fix check (three
independent critics, `dyad_rdr/101-fix-check-ed3eb45ef342`). When the expected separation E equals the 30-60 contrast's true
minimum detectable effect (0.488 of its true SD), the screen passes with probability about 0.55 to 0.57, because s_hat at 7 df
falls below the true SD only a little more than half the time (P(chi-square_7 <= 7) = 0.57, computed here). With the screen, the 30-60 contrast's sequential power at that
effect is 0.47, against the 0.80 that defines the MDE without it. Jointly over the three contrasts, with the look-1 rules
applied and the per-stimulus gains drawn with the empirical covariance of the 12 K = 2 SAMPLE rows, power for the four rows of
the joint table is 0.15, 0.51, 0.92 and 0.92. The baseline for these is the same covariance without the look-1 rules, 0.55,
0.82, 0.98 and 0.99 (above); the table's independence model gives 0.56, 0.82, 0.98 and 0.99. The screen is kept as declared:
it trades power near the MDE for not spending the other 28 stimuli when the expected separation is out of reach.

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
3. C2b, only if C1 to C4 are all met, with look 1 in the order declared above. Diagnostics with it: path elements' V2
   response by plane, collinear and staggered, per beta.

K = 2 is not rerun; its results stand because the circuit is bit for bit the same (Step 1).

### Phase 4: Fallback (only on a declared failure)

Add Li's normalization N (`ln=2.0`) with A_m at its Phase 2 value, or at 10 when Phase 2 found no passing value. Re-run the
calibration as a check, with nothing free: if it misses, stop. If it passes, run Phase 3 from C1 in the same order (its
first run when Phase 4 was entered from the calibration, its second when entered from a bar). No other variant.

### Phase 5: Records

README capability section with the declaration (copied from this RDR before Phase 2), every result, costs; scoreboard row; the
two doc corrections in References; post-mortem.

#### Failure readings, fixed now

- All of C1, C2a, C3, C4 and C2b met at K = 12 (or after the fallback): the capability bar is met on one setting, with the
  departures in the provenance table.
- Calibration misses with no A_m in [2.5, 10]: Phase 4 with A_m = 10. If Phase 4's check misses too: recorded as "K = 12 with
  these terms has no operating point at `core5-cg4` that meets the declared stability target"; stop.
- Any of C1 to C4 not met: Phase 4, once. If still not met: recorded with the numbers; C2b not run; stop. A C1 miss is recorded
  with the note that C1's K = 12 speckle starts carry about six times the active cells of K = 2's (Key Discoveries; the strip
  starts do not scale with K), and with the Phase 2 start-family result beside it.
- C2b. The contrasts are read in order: gain(0), then gain(0) - gain(30), then gain(30) - gain(60). C2b's record is "not met"
  plus the reading of the first contrast in that order that was decided not met; contrasts still undecided at that look are
  listed as undecided with their estimate and interval at that look's multiplier, and are not read. How a contrast was
  decided sets its wording: a lower-boundary crossing (t <= -c_k) is a reversal, recorded with its sign and never as "not
  distinguishable"; futility, or reaching n = 36 without crossing, is "not distinguishable at the minimum detectable effect
  MDE_k = 0.488 s_k", with s_k the SD of that contrast's per-stimulus differences over the n_k stimuli run (n_k - 1 df) at the
  stopping look k. Every C2b record carries the stopping look, each contrast's estimate, interval, s_k and state, and the Step 4
  support diagnostic. No C2b outcome is followed by a variant (no other H scale, lambda, mu, A_m or K), and the fallback is not
  used for C2b: normalization adds no collinear support.
- C2b gain(0) not met at look 1 by g0 <= 0 with no lower crossing: recorded as "gain(0) not above zero at look 1 (n = 8)", with
  g0 and t0; it is not called a reversal, and the other two contrasts are recorded "not run"; stop.
- C2b gain(0) not met by a lower crossing (t <= -c_k) at any look: recorded as "the K = 12 kernel does not integrate at this
  geometry", a reversal (the staggered arm gains more); at look 1 the other two contrasts are recorded "not run"; stop.
- C2b gain(0) not met by futility or at n = 36: recorded as "gain(0) not distinguishable from zero at MDE_k"; stop.
- C2b go/no-go fails (E below MDE_1 = 0.488 s_hat at look 1): recorded as "C2b not run at adequate power: expected 30-60
  separation E below the minimum detectable effect at the observed look-1 spread", with g0, r, E, s_hat and MDE_1; no verdict
  on C2b; stop.
- C2b gain(0) - gain(30) not met (gain(0) met or undecided): by a lower crossing, "reversal: gain(30) exceeds gain(0)"; by
  futility or at n = 36, "gain(0) and gain(30) not distinguishable at MDE_k". A gain(0) still undecided is listed, not read.
- C2b gain(30) - gain(60) not met with gain(0) and gain(0) - gain(30) both met: by a lower crossing, "reversal: gain(60)
  exceeds gain(30)", the K = 2 pattern (R1); by futility or at n = 36, "gain(30) and gain(60) not distinguishable at MDE_k
  (80% power, without the look-1 rules; see the go/no-go power paragraph)". It is not recorded as a limit of the circuit.
- C2b gain(30) - gain(60) not met by futility while gain(0) or gain(0) - gain(30) is still undecided (futility applies to
  undecided contrasts only, so this can happen at looks 8 to 24): recorded as "C2b not met: gain(30) and gain(60) not
  distinguishable at MDE_k; gain(0) and gain(0) - gain(30) undecided at look k", with their estimates. The same form serves a
  30-60 reversal with the other two undecided.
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
- **Scenario**: H at the C2b geometry — **Verify**: the continuous weight function at the C2b centre displacements matches R11 (30-degree opposite-sign 0.1803 of collinear to 1e-3; 60-degree and same-sign below 1e-6); half-turn and mirror symmetry; plane masses reported; circuit H sum equals the hand sum; the support diagnostic reproduces R11's interior-pair values.
- **Scenario**: Competition and fallback in eq 20 — **Verify**: scratch value, one-step dz and analytic equilibrium to 1e-6, 1e-6 and 1e-5.
- **Scenario**: Power iteration — **Verify**: synthetic real, complex, unstable and dense spectra in FP64 and FP32 to 5% or better; an FP32 slow mode a float trajectory cannot see (-0.0029) read to 1% at eps 1e-3 and 1e-2, agreeing across them; a rate that does not respond undecided and never 0; the kit's rate field (sizes, the base never written, the circuit's own step bit for bit, eps 1e-2 against 2e-2 to 1%); the settle verdicts (stable, saddle unstable, moving, unresolved); the 1e-2 line value recorded and gating nothing; blank-scene sanity mu12 = mu2 to 10%.
- **Scenario**: Sequential rule — **Verify**: curtailment against enumeration; z boundaries against the stored fixture to 1e-4 and t multipliers to 1e-3; simulated type I at most 0.0507 with the stored final multiplier 2.107; futility against hand values and applied to undecided contrasts only; the `c2b3` K = 2 record (n = 12) reproduced; per-look append and resume identical to an uninterrupted run.
- **Scenario**: C2b look 1 and go/no-go — **Verify**: gain(0) judged first (g0 <= 0 reads "gain(0) not above zero at look 1 (n = 8)", a lower crossing is a reversal, and either stops before the 30 and 60 arms, which a settle counter shows; CP0 > 0.5 for every positive mean at n = 8); reversal recorded ahead of the go/no-go; contrasts whose arms never ran recorded "not run"; E0 against 0.005124 and MDE_1 = 0.488 s_hat against hand values to 1e-9; r from the argument; resume from every cut of a file that stops at look 1.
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

Measured costs are in R2 and Step 8; the rest here is inferred. Per circuit step, K = 12 against
K = 6: twice the cells; W+ and W- about the same taps per cell once cross weights under 1e-3 are dropped (six source planes
in both); H two to three times the taps (cross-plane co-circular terms); a new competition sum of about 300 taps per cell (12
planes, 5 x 5); 24 front-end filters of radius 5. That gives 2 to 4 times K = 6 per step. Settling time is unknown; the K = 6
runs mostly sat on a saturated state, and some hit the C1 cap of t = 1500.

Step rate, measured (Step 8, 1be3004; replaces the 36 to 72 ms per step inferred from K = 6's 18 ms). One circuit on one thread: K = 12 takes 117 ms per step on 20 x 48 and 65 ms on 12 x 52 (K = 2: 3.5 and 2.1 ms).
Eight circuits on eight threads: 169 ms per step on 20 x 48, 5.1 times one thread's throughput and a per-thread cost of about 1.4 times; at 12 x 52 the same slowdown would give about 94 ms (inferred, not measured). The benchmark ran
with the Euler guard off, on a loaded host, best of three 3 s runs; a guarded run costs somewhat more per step and an idle host somewhat less. The budgets below are the earlier figures scaled by the measured step cost against the
inferred one: 65 and 94 ms against 36 and 72 (a factor 1.8 at the low end of each range, 1.3 at the high end). Settle lengths are unmeasured, as before.

Phase 2. One eigenvalue is a settle of up to 25,000 steps (up to 50,000 on the line scene, whose stop is the FP32 fixed point with cap t 5000; the K = 2 diagnostic stopped the line starts between t 1750 and 3500, and a line-scene settle costs about 1.7 times what the rate rule's did, so the line-scene settles and every figure that includes one below grow by about that factor, the eigenvalue's rounds do not), then a 10-step pilot and 40 rounds of at most 1,000 steps on each of two copies: 80,000 steps for the rounds. With the copies on two threads
that is at most 65,000 step-times, 71 minutes at 65 ms and 102 minutes at 94 ms (39 to 78 minutes before). The adaptive round length only shortens rounds. The guard repeats a round at half its length: a round of n steps
costs at most n + n/2 + n/4 = 1.75 n steps on each copy (the third discard ends the estimate), so the pilot is at most
18 steps and a round of 1,000 steps at most 1,750; if every one of the 40 rounds were guarded the rounds would cost
at most 140,000 steps on the two copies instead of 80,000, 95,000 step-times with the settle, 103 to 149 minutes, and a round the guard does not touch costs nothing extra. One A_m point (line eigenvalue plus the ten start-family settles on the remaining six cores) takes about 1.3
to 1.7 h on lab-m's 8 cores (0.7 to 1.3 h before), and a verification as much again. K = 2 reference with its start family (seven starts): about 1 to 1.5 h
(inferred: K = 2 steps cost a fraction of K = 12's, 1/33 at the measured ratio). K = 12 at A_m = 2.5 (five eigenvalues and the start family): 3.6 to 5.2 h (2 to 4 before),
plus its verification. If 2.5 passes, Phase 2 is about 7 to 9 h. If not: the A_m = 10 point and its verification, then about
five sequential bisection points on the 0.25 grid, each passing point verified, 14 to 21 h more, about 22 to 30 h in all.

Phase 3, per bar on lab-m (8 threads, half of jho's 16), from the K = 6 times in R2 times 3.6 to 5.2 for the step (the measured 65 and 94 ms against R2's 18 ms at K = 6 on 12 x 52, itself an upper bound from capped runs on a loaded chas; 2 to 4 before) and times 2 for
threads where samples run in parallel. C2b runs on 20 x 48, where a step costs 117 to 169 ms, so its figures are the least certain. C1: K = 6 ran 42 starts (12 speckle, 12 strip, 6 offset, 12 decay) in 2,895 s, which
scales to 5.8 to 8.3 h; a pass needs 36 in each of the four families, 144 starts, 3.4 times as many, so about 20 to 29 h, and a
failure decided at look 8 (32 starts) about 4.5 to 6.5 h; C1 starts at K = 12
may settle more slowly than these figures assume. C2a: 2.7 to 3.9 h for a pass at 36, under 2 h for a failure at 8. C3 (kit
rule; K = 6 ran to 36): 9.5 to 14 h. C4: 2.9 to 4.2 h (five stimuli, threads do not help). C2b: about 1.4 to 2.1 h per
stimulus (717 s per stimulus at K = 6 on 16 threads); look 1's gain(0) part costs 3.6 to 5.2 h and the whole of look 1, which
the go/no-go needs, 11.5 to 17 h; a run to 36 costs 52 to 74 h,
and at the design effect the expected n is about 30 (43 to 62 h), less once per-contrast stopping drops the 0-degree arms.

Bars run one after another in one lab-m grant: lab-remote allows one run per worktree at a time, and three bars sharing 8
cores would take about the sum of their times anyway. Wall time on the pass path, Phase 2 through C2b: about 85 to 134 h, 3.5 to
5.6 days (2 to 4.5 days before the measured step cost), most of it C2b and C1. A C1 failure at look 8 ends the work at about 12 to 16 h, or 27 to 36 h when the calibration
has to bisect. Batching was measured (Step 8) and not adopted.

## Finalization Gate

### Contradiction Check

Gate round 1 found three contradictions, resolved in this revision: the calibration now names one method, power iteration
(the Arnoldi bullet is gone); the C2b verdict is the paired t test on unadjusted differences with the declared sequential
multipliers, ANCOVA is a diagnostic, and the two things that change for this RDR's runs (sampling rule, C2b's interval
multiplier) are stated where the bars are; the sizing uses the `c2b3` spread from R1 in place of the older measure's. Gate
round 2 found that spread may not carry to K = 12 (K = 6's is 1.8 to 6 times larger); A9 records that, and the go/no-go and the
failure readings now use the spread observed at look 1 and at the stopping look.
Three tensions are recorded. RDR-100 says figure values are never fitted; the one free gain here, A_m, is set by a stability
target, not by any bar or figure, and only upward from its printed value. R&G's text calls the simple-cell kernel elongated
while their eq 10 is round; the K = 12 filter follows the text with a borrowed ratio, and K = 2 keeps the equation. The H
kernel departs from RGM's printed index scale, chosen with R11's geometry in view; it is declared before any run and no other
scale is tried after one.

### Assumption Verification

A2 was checked against the print and is contradicted; its replacement is a recorded engineering choice. A3 is a recorded
reading with a symmetry test. A7 is verified from Bhatt A.3. A1, A4, A5 and A6 are spikes in Phases 1 and 2 with declared
failure paths. A8 is a proxy used only for the pre-check and the C2b go/no-go and is not verified by this RDR. A9 is measured
in Phase 3; no decision rests on it, since the go/no-go and the readings use the observed spread.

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

The provenance table and the failure readings carry the decision; the alternatives are kept short. Performance
Expectations is estimate-heavy by necessity and is replaced by Step 8's numbers before Phase 3. The statistics machinery is cut back in this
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
- 2026-12-11: post-gate fixes (round 2 Significants, fix-check items, observations).
- 2026-12-11: Post-gate fixes (345e484) fix-checked PASS (`dyad_rdr/101-fix-check-ed3eb45ef342`); accepted.
- 2026-12-11: go/no-go power disclosed and wording fixed (lamina-82r.18); no declared value changed.
- 2026-12-11: Phase 1 batch A review (lamina-82r.7, lamina-82r.8): provenance table cells for H at m = 0, G_1, and the fallback's pool amended to match the reviewed code; Step 4's diagnostic runs at seed 2001; no declared number, bar or rule changed.
- 2026-12-11: Phase 3 batch C (lamina-82r.15, 000abcc): look-1 and go/no-go labels and constants amended to the code. Review fixes (lamina-82r.16, lamina-82r.17): the final-multiplier grid sentence now gives the committed script's numbers (161-point grid 2.110; 321 to 1281 points 2.107; type I 0.049954 at 641, 0.049953 at 1281, 0.050038 at 2.106; the draft's 2.105 gives 0.0501, not 0.0502); the CP0 sentence states CP0 = 0.616 at t0 = 0 and rising; the MDE definition and the 30-60 reading say the 80% power is without the look-1 rules; the C2b record lines carry every contrast's mean, s_k, interval and MDE_k. No declared number, bar or rule changed.
- 2026-12-11: Decision (Step 9, lamina-82r.14): the independent check of the Step 9 z boundaries is the committed scipy multivariate-normal check (largest difference 3e-6 in alpha, about 3e-5 in z); the gsDesign/rpact script stays in the tree as an optional second check, not run. No declared number, bar or rule changed.
- 2026-12-11: Decision (Step 4, lamina-82r.4; replaced below by the collinear-line rule): H is rescaled per target plane, an engineered departure recorded in the H provenance row. Each plane's whole kernel (same-plane and cross-plane taps alike) is multiplied by the factor that sets its same-plane lattice mass to plane 0's: V1 masses 7.00 / 5.18 / 3.18 to 3.31 become 7.00 on every plane, V2 6.61 / 5.04 / 3.47 to 3.56 become 6.61. Step 4's tests assert equal same-plane mass on every plane; the seed-2001 diagnostic values are in Step 4. K = 2 unchanged (both pinned hashes). The kernel's off-axis drive roughly doubles (all-source mass V1 27.4 on the axis planes against 25.8 to 26.5 elsewhere before, 35.8 to 57.4 after), which moves the Euler step of z: `LaminartCompetitionTest`'s constructed state, z random on 0 to 0.9 in every cell, took one step past the rate check's 1.5, so its z range is 0 to 0.7. No declared number, bar or rule changed.
- 2026-12-11: Step 7 as built in 5323f73 (lamina-82r.9), recorded from the reviewed code: a round is n = max(1, round(T / dt)) whole Euler steps and its rate is ln(g) / (n dt); a discarded round repeats at half its T, below 1 down to one Euler step, and three discards in a row at any T end the estimate undecided; the reported rate is the Euler step's, ln|1 + dt lambda| / dt; marginal means |mean| at or below 1e-5 and only that (+0.002 is a slow unstable mode); the +0.002 FP32 test runs at amplitude 1e-3 (it reads about 30% high at 1e-4, now said in A4); the worst-case guard cost is 140,000 steps on the two copies against 80,000. The Step 7 and Calibration text carries each. No declared target or bar changed.
- 2026-12-11: Decision (Step 7 and Calibration, lamina-82r.9): the decided-or-not rule of the power-iteration estimate is a least-squares fit of the log of the largest entry over the last 10 rounds, decided when the fit's standard error is under 10% of |rate| (or under 1e-5), and Re mu is the fitted rate; it replaces the spread of the last 10 per-round rates, which left a rotating pair undecided. The marginal rule (|Re mu| at or below 1e-5 compares as 0), the guard, the pilot and the adaptive round length are unchanged from 5323f73's (the line above). No declared target or bar changed.
- 2026-12-11: Decision (Phase 2 harness, lamina-82r.10): a K = 12 settle from a set state takes its first 40 Euler steps at dt 0.0125, then 0.1, an engineered departure in the integration schedule recorded in the Euler-schedule provenance row; K = 2 unchanged (both pinned hashes). Reason: at dt 0.1 the first step from u0.4, u0.67, u0.9 and some speckle starts passed RateCheck's bound (first-step dt limits 0.0771, 0.0260, 0.0166). No declared number, bar, target, seed or rule changed.
- 2026-12-11: Decision (Step 4, lamina-82r.4, lamina-82r.12, lamina-82r.13): the per-plane rescale of H is now the collinear-line rule in the H provenance row, replacing the same-plane-mass rule of d991bf8. Why: with d991bf8's rule V2 with distractors at seed 2001 gave C0 0.3028, C30 0.3655, C60 0.2277, C30 above C0, because equalizing total same-plane mass over-boosted the oblique planes. The new rule makes the H support at a target cell from a straight collinear line of its own plane's sources equal the axis planes' (factors V1 1.40 to 2.34, V2 1.42 to 2.06). The diagnostic was run three times, in this order: before any rescale (V2 with distractors r 0.2454, C0 > C30 > C60 in V2), after d991bf8's rescale (C30 above C0), and after this one (V2 with distractors C0 0.3028, C30 0.3908, C60 0.2434, r 0.4867, C30 above C0 again, a little more); Step 4 has the three rows side by side. The ordering expectation C0 > C30 > C60 is now stated apart from r, and (C0 - C30) / C0 is reported beside it. The expectation is not met by the production kernel at this seed. No Phase 2 or Phase 3 run has used H at K = 12. K = 2 unchanged (both pinned hashes). `LaminartCompetitionTest`'s z range stays 0 to 0.7: at 0.9 the step is 1.57, past the rate check's 1.5. No declared number, bar, target or rule, and not the pre-check rule, changed.
- 2026-12-11: Decision (Step 8, lamina-82r.11, lamina-82r.12): Phase 3 is not batched (ratified). The table of commit 1be3004 is now in Step 8: K = 12 117 ms per step at 20 x 48 and 65 ms at 12 x 52; batch 6 saves 3 to 6% per settle-step on one thread and about 12% at 8 threads; a batch runs in lockstep to its slowest member; 8 threads, -Xmx12g, circuits constructed one at a time. A5 is marked verified (9.3 GB retained at 8 threads). The benchmark class is `LaminartStep8Bench`, not `LaminartStepBenchmark`. Performance Expectations restates the Phase 2 and Phase 3 budgets from the measured step cost (the benchmark ran with the guard off, on a loaded host, best of three). No declared number, bar or rule changed.
- 2026-12-11: Batch B review fixes (lamina-82r.12, lamina-82r.13), recorded before any Phase 2 data: the Euler guard (`-Dlamina.cortical.rateCheck=true`, with `-Xmx12g` on the calibration and capability scripts) is on in every script and the entry points refuse to start without it, the K = 2 reference run included; the K = 12 step count of a cap is 40 + round((cap - 0.5) / 0.1) (the code rounds; 2500, 2000 and 1500 give 25,035, 20,035, 15,035); the harness readings are in Calibration (seven K = 2 reference starts; a start K = 2 misses is dropped on that scene only; the line scene keeps C2a's 8-column margin; agree() is 10% of the reference with a 1e-5 floor; the bisection takes the lower middle; the TARGET line carries the sanity and amplitude caveats), the last two readings changed from the first draft's (the whole-start drop and the full-width line) before any run; the K = 2 time is the double of the float dt again (2500.0000373 at the cap, as the old drive had it), so the K = 2 record is unchanged in t as well; the s-equation Euler margin is in the Euler-schedule row. No declared number, bar, target or rule changed.
- 2026-12-11: Decision (owner-approved after the K = 2 reference, lamina-82r.21): the line-scene eigenvalue is taken at amplitude 1e-3, and checked at 3e-3 to 10% (A4's amplitude check), in place of 1e-4 checked at 1e-3. Why: the reference (chas, lab-m, 325 s) read Re mu 0.0, marginal, at 1e-4 (flat 0 from round 13) and -0.0019135, decided, at 1e-3; a slow mode under the FP32 rounding step is read as marginal at 1e-4, as A4 said it could be. The 1e-4 estimate stays recorded. The blank sanity check and the 30-degree and V2-only diagnostics stay at 1e-4. No bar, target, seed, rule, kernel or other declared number changed.
- 2026-12-11: Decision (owner-approved after the K = 2 long-run diagnostic and the 1e-3 / 3e-3 disagreement, lamina-82r.21): (1) the line scene is settled to the FP32 fixed point, no state value changing by more than 1e-7 over 100 consecutive steps, cap t = 5000, at K = 2 and K = 12 alike, and the start family's 1e-3 bar is compared at that point with the rest state settled the same way; a start that reaches the cap without the fixed point is not settled and is a miss; the blank scene, the 30-degree line and the isolated element keep the rate rule (Calibration Definitions, target part 2, harness readings, the step formula of Step 8: 50,035 steps at K = 12, Phase 2 budget about 1.7 times on the line scene). Why: the K = 2 diagnostic continued speckle starts s0 to s3 and the rest to t 5000; the line starts that missed at the rate stop (1.46e-3, 1.89e-3, 1.55e-3) were 5.5e-4 to 9.7e-4 from rest at t 5000 and 3.9e-4 or less from the rest also driven on, and the rest itself moves about 6e-4 after its rate stop. (2) The line eigenvalue of K = 12 is compared with K = 2's at 1e-3; 3e-3 is recorded for both as a nonlinearity reading, not gated (it replaces the 3e-3 check of the entry above); 1e-4 stays recorded as marginal. No bar, target value, seed, rule or kernel changed.
- 2026-12-12: Revision (Step 4, lamina-82r.22): H is area-sampled, 8 x 8 points per lattice cell; the centre-sampled kernel's per-plane rescale of 1.4 to 2.3 was a sampling artifact and caused the C30 > C0 result of 2026-12-11. The rescale is now 1.08 to 1.23, and C0 > C30 > C60 holds in V2 with and without distractors and in V1 without them (Step 4). The K = 12 point run at A_m 2.5, stopped on 2026-12-12 after its eigenvalues and one isolated element, used the old kernel and is superseded.
- 2026-12-12: Revision (Calibration, Step 7, A4, Euler schedule, lamina-82r.22): the eigenvalue harness and the settle rule are replaced, and the K = 2 reference is recomputed. What was wrong: the kit integrates in FP32, and the harness read a quantity below FP32 resolution by differencing two FP32 trajectories. A float state moves only when a step reaches half its rounding step, so a perturbation component below about ulp / (2 dt |mu|) did not move, and the eigenvalue depended on the amplitude: on the K = 2 line state +2.98e-6 at 1e-4, +9.93e-7 at 3e-4, -0.0019436 at 1e-3 (the recorded reference), -0.0024251 at 3e-3, -0.0027914 at 1e-2 and -0.0028703 at 3e-2. The choice of 1e-3 with a check at 3e-3 (2026-12-11) picked a point on that slope. The same resolution limit made 'settled' mean a stagnation point: the rate rule and the fixed-point rule stop on a saddle as readily as on a stable equilibrium. What replaced it: (1) the eigenvalue is the leading one of the circuit's linearization, by power iteration on a direction kept in double with J v a finite difference of the circuit's own FP32 rate (eps 2e-2, check 1e-2, h 0.1); there is no marginal verdict, and a perturbation the float state rounds away is a failure of the measurement; (2) a scene or start is settled only when its end state is a stable equilibrium (largest rate at most 1e-4, leading Re mu decided and negative); an unstable, unresolved or moving end state is reported as that; (3) RateCheck takes the Euler stability condition of each population (dt times its decay rate under 2, the full lambda including the self-inhibition and cross terms) in place of the premise that a step past 1.5 leaves [-1, 1], which holds for the shunting populations only (their increment bound is kept) and is false for the additive m and s. The target and its bar are unchanged: mu12 <= mu2 / 2 on the line scene; only its measurement changed. K = 2: the line Re mu is -0.0029118 (it was -0.0019436), so the bar is mu12 <= -0.0014559 (it was -0.0009718); the blank, -0.0125078, is unchanged; the V2-alone line is -0.0124647, near eq 20's z leak, where it was -0.0019522; the 14 start settles reach the same times and states as before (K = 2 is unchanged) and all 14 are stable equilibria. The Euler schedule's warm-up is kept (the corrected guard does not require it; Euler schedule row). The K = 12 point run's eigenvalues must be read against the new reference. The listparse layers do not call RateCheck and are not covered (lamina-dm9). The isolated-element diagnostic reads each plane as the unweighted mean of [z]+ over the element's pixels and their 8-neighbour ring: a 2-pixel-thick bar's aligned-plane response lies on the rows beside it (a continuum check of eqs 8 to 12 on a grid of 1/16 of a cell), and the front end of 7f8dc31 no longer puts it inside the bar, where the earlier readout looked.
- 2026-12-12: Revision (Step 2, Step 4, lamina-82r.22): the front end's K = 12 lobes are the rectified kernel integrated against the lattice hat, with no per-plane rescale (own-plane drive per unit edge length 0.70, 0.62, 0.63, 0.81 on planes 0 to 3 before, 0.646, 0.646, 0.644, 0.738 now; tuning symmetric), S_12 is taken along the edge over planes 0 to 5 (3.766 to 3.4996), and each target's H total over the source planes is the printed mass (26 to 40 before, 7.689 in V1 and 7.097 in V2), with the collinear-line support kept equal on every plane. C0 > C30 > C60 holds in V2 with and without distractors, r in V2 with distractors is 0.1841, and the first Euler step from u0.9 moves s by 0.945 (V1) and 0.804 (V2).
- 2026-12-12: Revision (Step 4, readouts, lamina-c24): the C2b redraw, minimal, isolated-element and support readouts are the mean of [z]+ over an element's pixels and their 8-neighbour ring (a 4 x 2 bar's boundary response lies on the rows beside it: 93% of plane 6's response in the footprint, 15% in the pixels, in the continuum), shared ring cells assigned to neither. The support diagnostic now orders C0 > C30 > C60 in all four rows (V2 with distractors C0 0.3537, C30 0.1100, C60 0.0571, r 0.1498; 0.1841 before), the H index scale of lattice cells is recorded as an engineered departure whose C2b ordering is no evidence about the printed circuit, and a 4 x 2 bar cannot separate 0 from 15 degrees on a unit lattice.
- 2026-12-12: Revision (Step 4, R2, R3, Context, Risks, Phase 3, lamina-ucl, lamina-c6e): C2b measure redesigned as `c2b4` (12 x 1 bars, random sub-pixel phase, equal retinal drive, disjoint footprints, 36 x 88; tuning at K = 2 and K = 12 and the cost in Step 4) because `c2b3`'s elements were not drive-matched, were not tuned at the plane spacing, and shared footprint cells; Phase 3's C2b is `c2b4`. R2 corrected: the K = 6 build had point-sampled DOOG, a turned H, and the 2/K factor on same-plane T and W, so its results are confounded and are no evidence that more planes fail; R3's two unmeasured readings are replaced by the measurement and a withdrawal. The fallback pool's normalization row now says a constant 1/13 per cell (the mean over the 13 grid points within distance 2), where it was the in-lattice count (9 at a border row, 6 at a corner); no recorded run used it (lamina-dph). No declared bar, rule, seed or setting of K = 12 changed; `c2b3`'s records stand as recorded.
- 2026-12-12: Revision (Euler schedule row, Step 8, Phase 2 budget, lamina-82r.22): the K = 12 warm-up (first 40 steps of a settle at dt 0.0125) is removed; a settle takes dt 0.1 from its first step at every K, and a cap is round(cap / 0.1) steps (25,000 for t 2500, 50,000 for the line scene's 5000, where it was 25,035 and 50,035). The reason is the corrected RateCheck of 2026-12-12: with it the first steps at dt 0.1 pass on all 14 starts (s's bound dt delta_s (1 + 2 sum T- s) 0.33 to 0.63 over the first 40 steps, the largest move of s in a first step 0.945 from u0.9). `KitSchedule` and `KitScheduleTest` are deleted; `KitStepGuardTest` keeps the first-40-steps proof and the 640-step run of the 14 starts. No pinned K = 12 value moved (Rdr101SupportTest unchanged: C0 0.3537, C30 0.1100, C60 0.0571, r 0.1498 in V2 with distractors); K = 2 records are unchanged. No declared target, bar, seed or rule changed.
- 2026-12-12: Result (Step 4, lamina-88e): c2b4 at K = 2, `core5-cg4`, seed 2001, sequential rule with r = 1: all three C2b contrasts met by look 3 (n = 24): gain(0) 0.0152, gain(0) - gain(30) 0.0144, gain(30) - gain(60) 0.0016 [0.0005, 0.0027] (c2b3 gave a reversed 30-60 at -0.0127). Measured cost 30.7 s per settle at 36 x 88 (3.7 times c2b3's). K = 12 on c2b4 not run. No declared K = 12 bar, rule or setting changed.
- 2026-12-12: Deferred. At K = 2, the orientation count of Raizada & Grossberg 2001 and the other Grossberg-school laminar papers, `core5-cg4` meets C1 to C4 with C2b on `c2b4`, so twelve orientations is an extension no capability depends on. Phase 1 stands as built and reviewed: the front end integrates its lobes against the lattice (7f8dc31), H is area-sampled at the printed mass, the eigenvalue and settle harness is corrected (796b97c), contour readouts read element footprints (b613446), and the warm-up is removed (629048a). Not done: the support ratio r recomputed on `c2b4` elements, which is the go/no-go for a K = 12 run, and Phase 2 calibration. A K = 12 run of `c2b4` costs about 190 core-hours.
- 2026-12-18: Correction note (lamina-dm9): the 2026-12-12 revision above says the LIST PARSE layers do not call `RateCheck`. Since kit record K63 (RDR-099) they do, as do `GateSet` and the learning laws. No original text changed.
- 2026-12-24: Correction note, 2026-12-24 (lamina-tj7.7): the 2026-12-12 deferral above says `core5-cg4` meets C1 to C4 at K = 2. Rescored under the later rules,
  C1 and C2a are undecided at n = 12 (`docs/laminart/capability/out/rescored-older-rules.tsv`), and the ledger grades C3 E (row lam-22).
  The deferral stands; its stated reason is weaker than written. No original text changed.
