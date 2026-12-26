# Retina to lightness (Hong and Grossberg 2004)

The achromatic front end of Hong and Grossberg, "A neuromorphic model for achromatic and chromatic surface
representation of natural images", Neural Networks 17 (2004) 787-808, built from the printed Appendix A equations
(bead lamina-8cv, RDR-100). Package `com.hellblazer.lamina.cortical.lightness`. The chromatic stages (A32-A47) are
not built; they have no dynamics and are outside the lightness capability.

Equation numbers are the paper's (A1 to A47). The page in each `eq N p. PPP` tag in the code is the journal page
of the paper extract (catalog 1.12.306): A1 to A5 on p. 801, A6 and A7 on p. 802, A8 to A22 on p. 803, A23 onward on p. 804. The main text
has no numbered equations, so "eq N" in the code means appendix equation AN. Table 1 is garbled in T3; the reading
of its rows is in the table below and in `LightnessParams`.

## Tests in plain words

- L1 (illumination invariance): multiplying the illumination by k, for k from 0.1 to 10, changes the output by less than 5 percent.
- L2 (gradient discounting): a smooth illumination gradient gives a response, on the contrast channels, below 0.1 of the response to an edge.
- L2b (Fig 7 as printed): the paper's Figure 7 display gives the printed patch ratio, input ratio and background rise, compared with the paper's values.
- L3 BHLAW (anchoring): the lightest patch of a 10-patch Mondrian reads between 0.8 and 1.2 of white.
- L3 articulation: adding patches darkens the black patch (the rise), and the lightest patch stays between 0.8 and 1.2 of white. Every count uses the same 80 x 32 pixel cell, so the displays differ only in how many patches they have.
- L3 insulation: a white frame darkens the black patch; a black frame changes it by less than 10 percent.
- L3 configuration: the black patch of the ten-strip staircase reads lighter than the black patch of the same ten strips in random order (staircase minus shuffled above 0); same strips, same widths, only the arrangement differs.
- L3 area effect: the lower field gets lighter as f rises from 0.1 to 0.9, and reaches at least 0.9 of white at f = 0.9.
- L4 (simultaneous contrast): the same patch reads lighter on a dark surround than on a light one; with equal surrounds the difference is zero.

## Verdict

The lightness front end (A1 to A31) is built from the printed equations and holds the declared capabilities for illumination invariance (L1), gradient
discounting on the contrast channels (L2), Fig 7 as printed (L2b), BHLAW anchoring of the lightest patch (L3), the articulation rise (0.125 and 0.143 of
white, lower bounds 0.095 and 0.110), the white-frame insulation effect, the area-effect rise, and simultaneous contrast (L4). Four L3 claims are not
met: the top patch under articulation (0.781 on one display against 0.8), the black-frame insulation bound (0.096 with an upper bound of 0.1007 against
below 0.1; not decidable, the grid moves it by more than the miss), configuration (staircase minus the same strips shuffled 0.003 [-0.020, 0.026]: no effect, where the declaration is above 0) and the end of the
area-effect curve (0.796 against 0.9). The numbers were re-measured on 2026-12-12 after two defects in the harness and the solver were found (D2 and the
displays below), so the earlier articulation (0.071, 0.039) and configuration (-0.044, reversed) results are withdrawn: the first compared displays
that differed in patch size as well as in patch count, the second compared 16-pixel strips with 32 x 80 cells, and the horizontal-cell solver had stopped
at residuals of 1e-2 to 0.2 against its tolerance of 1e-4. With the corrected displays and solver the `noAnchoring` ablation no longer fails the
articulation rise (D2 and the ablation table), so this harness does not show that anchoring is needed for it. `LightnessCapabilityTest` asserts the met claims
and leaves the four unmet ones unasserted. The chromatic stages (A32 to A47) are not built. Every departure from print is listed under Departures from print (D1 to D6).

## Pipeline

Retinal image I (luminance on a 200 x 200 grid) goes through
photoreceptor gain control (A1-A3) to the outer-segment signal s; the horizontal-cell network (A4-A8) feeds back
on the inner segment and returns the cone output S; two center-surround scales (A9-A16, small and medium) give the
contrast channels X; the three scales pool into M (A18, with the luminance signal L = S, A17); BHLAW anchoring
(A19-A31) turns M into the lightness A.

## Equations used

P marks an equation as printed. E marks the place where the code engineers a departure (listed below).

| Eq | Content | Class | Status |
|---|---|---|---|
| A1, A2 | s = I z; dz/dt = (B_z - z) - z (C_I I + C_Ibar Ibar), Ibar the scalar mean of all inputs | `PhotoreceptorAdaptation` | P; the time stepper is E (D1) |
| A3 | s = B_z I / (1 + C_I I + C_Ibar Ibar), the equilibrium | `PhotoreceptorAdaptation.settle` | P |
| A4, A5 | S = s / (B_h e^H (B_s - s) + 1); H = a_H h^2 / (b_H^2 + h^2) | `HorizontalCellNetwork` | P |
| A6 | dh/dt = -h + sum P (h_pq - h_ij) + S_ij, over the radius-13 disc without its centre (A8) | `HorizontalCellNetwork` | P; the integrator is E (D2) |
| A7 | gap-junction permeability P = 1 - 1/(1 + exp(-(abs(dS) - beta_p)/lambda_p)) | `HorizontalCellNetwork.permeability` | P, algebraically equal form; tabulated in the solver (D4) |
| A9 | dX/dt = -A X + (B - X) C - (X + D) E | `CenterSurroundContrast`, `Kernels.shuntRate` | P |
| A10-A15 | C = W_E S; E the border-normalized Gaussian surround | `BorderNormalizedGaussian` | P; computed as one weighted mean (D3) |
| A16 | X = (B C - D E)/(A + C + E) | `CenterSurroundContrast.equilibrium`, `Kernels.shuntEquilibrium` | P |
| A17, A18 | L = S; M = [w_s (X_s + b_S) + w_m (X_m + b_M) + w_l L]+ | `LightnessFrontEnd` | P |
| A19-A21 | dA/dt = -B_A A + psi (C_A - A) M; dpsi/dt = tau {-psi + (B_psi - psi) T - psi H}; H = phi if any blurred A reaches white | `BhlawAnchoring.integrate` | P (validation path) |
| A22-A26 | the blur b of A | `BorderNormalizedGaussian` | P (D3) |
| A27-A31 | the shortcut: psi' = B_A varpi / (max(G M)(C_A - varpi)); A' = C_A psi' M/(B_A + psi' M); A = A' varpi / max(G A') | `BhlawAnchoring.shortcut` | P; the default path |
| A32-A47 | grey-to-colour mapping | not built | out of scope |

Table 1, as read (the garbled T3 text is paired to the equations in order): B_z 500, C_I 200, C_Ibar 600, B_h 0.05,
B_s = B_z/C_I = 2.5, a_H 6, b_H 0.1, beta_p 0.08, lambda_p 0.01, eps_H 13, alpha 3 and 14, eps_E 6 and 28, A 0.5,
B 1, D 1, W_E 0.6, w_s w_m w_l 0.2 0.2 0.6, b_S = b_M 0.001, B_A 1, C_A 10, tau_psi 0.01, B_psi 1.3, phi 8, T_psi 1,
varpi 0.5, anchoring blur zeta_A = eps_A = 4 (100 for the area rule), W_A 1.

Checked against the page, 2026-12-25 (lamina-tj7.13): every value above agrees with the printed Table 1, so the pairing is no longer only a reading of the garbled text, here and in D5. page_view: Hong and Grossberg 2004 p. 800.

## Departures from print

D1 (method, E). The photoreceptor gain z is advanced by the exact exponential of its linear-in-z ODE for fixed
input; the explicit Euler step is kept for comparison and the solver test shows both reach the A3 equilibrium. The
equilibrium is the printed A3.

D2 (method, E). A6 is stiff: explicit Euler needs dt below 2/(1 + 2 d_max), where d_max is the largest row sum of P; on a
uniform 200 x 200 field (interior cells have 528 neighbours inside the radius of 13, and d_max is 527.9 when P is 1) that is
1.89e-3 (`HorizontalCellNetwork.stableDt()`; an earlier version of this text said about 4e-3, and its javadoc said 540
neighbours). The production solver is backward-Euler pseudo-time with S and P taken from the previous step, each linear system
solved by Jacobi-preconditioned conjugate gradient (the matrix is symmetric positive definite because P is symmetric). The
system is written for the change of h over the step, `(1/dt + 1 + d_i) x_i - sum P_iq x_q = F_i(h)`, with F the right side of
A6 at the current h, so that the solver's relative tolerance applies to F and not to `h/dt`. With the feedback lagged and a
large step the loop chatters between two states: a bright island's cells flip, P is steep in S (lambda_p = 0.01) and S is steep in h
(through e^H). Step control halves the step when two consecutive changes have a negative dot product and grows it 1.25x otherwise
(largest step 1). The fixed point is the printed A6, F = 0. `settle` returns the number of steps only when the largest absolute
value of F at the returned state is below the tolerance (1e-4 in the harness), and returns minus the cap otherwise;
`lastResidual()` is that value.

Corrected 2026-12-12 (lamina-czf). The stop of the earlier solver was spurious: it compared the conjugate gradient's residual with
1e-6 of a right side of order h/dt, which is about 1000 at dt = 1e-3, so the solver exited after zero iterations, saw no change
and declared convergence. The residual of A6 at the state it returned was 3e-4 to 0.22 on the 36 articulation displays (for
example 1.3e-2 on seed 3004 with ten patches, 0.22 on seed 3009) against the tolerance of 1e-4, and 9e-4 to 8e-2 on 12 random 60 x 60
mosaics. Relaxing the spurious state with the true explicit integrator moved the lightness by at most 1.5e-3 of white, so the
recorded L3 numbers were close, but they were not measured at a solution. The new solver reaches F below 1e-4 on every display
tried (42 to 233 steps on the 36 articulation displays at the 80 x 32 patch size, residual 4e-5 to 9.4e-5; the old solver reported 30 to 143 steps on the 36 displays of the earlier patch sizes) and
`HorizontalCellNetworkTest.settleReportsConvergenceOnlyWhenTheRightSideOfA6IsBelowTolerance` fails on the old one. The earlier text also
said that 35 to 45 steps settle the grid and that 4e-3 is the paper's "about 100 iterations"; the second could not be found in the
paper's text, and neither is kept. `HorizontalCellNetworkTest` checks the fixed point against the true explicit integrator at the stable
step, against a bisection fixed point for the uniform field, and for step independence, at tolerances of 1e-5 and 1e-6 on grids of 12 x 16.

The FP32 floor of the right side of A6 depends on the grid. On the 12 x 16 grid of those tests a tolerance of 1e-6 is reached and 3e-7 is not,
so the floor is about 1e-6. On the 60 x 60 mosaics of the new tests (seeds 5 to 7) the residual wanders between 1.5e-5 and 3.3e-5 when the solver is run
to its cap of 300, 600 or 1200 steps, so 1e-5 is never reached and 3e-5 is reached on some seeds and not on others. On the 200 x 200 displays a run to the cap of 400 steps ends at
3.9e-5, 4.6e-5 and 6.0e-5 (seeds 3000, 3004, 3009), so the floor is about 4e-5 to 6e-5; the harness tolerance of 1e-4 is met on all 36 articulation displays,
stopping at 4e-5 to 9.4e-5 (6.8e-5 to 8.0e-5 on those three). A test that asks for a tolerance
under the floor of its grid fails with the cap, which is a defect of the test and not of the solver; an earlier text of this section gave 1e-6 as the floor
of every grid. The comparison "the solution at the harness tolerance is the solution to the accuracy of the measures" is therefore made against the state
at the floor, reached by a run to the cap at a tolerance of 1e-7 (`HorizontalCellNetworkTest.theStateAtTheToleranceIsTheStateAtTheFloorToTheAccuracyOfTheMeasuresOnTheMosaic`:
S differs by under 2e-3, in units where white is 1, on the mosaics, and the lightness by under 1e-3 of white on the seed 3004 display at 200 x 200).

Step cap and census (2026-12-12). The front end capped each horizontal-cell solve at 400 pseudo-time steps and the harness did not read the return value. One
display of the capability harness, seed 3000 with the black frame, needs 407 steps; at 400 it returned a state whose right side of A6 was 0.88 (the right side of A6 along that solve is not monotone: 0.41 after 50 steps, 8.6 after 100, 0.05 after 200, 0.88 after 400, under 1e-4 at 407), and nothing said so. The cap is now 2000 (`LightnessFrontEnd.HC_STEP_CAP`, five times the
slowest solve), the harness counts the solves that do not reach the tolerance and prints the count, and `LightnessCapabilityTest` asserts it is zero. In the rerun of 2026-12-12: 479
horizontal-cell solves, none short of 1e-4, the largest right side of A6 at a returned state 1.0e-4 (that is, at the tolerance). The slow test
`HorizontalCellNetworkTest.theSlowestHarnessDisplayReachesTheToleranceWithinTheFrontEndCap` holds that display. The same census is in the filling-in capability run (41 solves, none short).
The method that converges is the one already in use, backward-Euler pseudo-time with a conjugate gradient solve of the step. A refinement audit of the same date found that polishing the old
solver's states with explicit A6 steps (cap 20000) left 3 of 37 displays at 1.6e-4 to 7.4e-4; the production solver does not use explicit steps and reaches the tolerance on all 479 solves of the harness, so the cause of that stall was not diagnosed here. The tolerance of 1e-4 sits between one and two times the FP32 floor of the 200 x 200 grid (3.9e-5 to 6.0e-5 on three displays at the cap), which is why it is the tightest round value the solver meets everywhere;
a tolerance derived from the floor would be about 1.5 times the largest floor measured, 9e-5, and the difference moves the black-frame measure by under 1e-4 (below).

D3 (computation, E). A11-A15 and A22-A26 are a border-normalized Gaussian sum, which is algebraically the weighted
mean over the disc cut by the image border times the weight W. The class computes the mean in one pass;
`BorderNormalizedGaussianTest` transcribes the printed double normalization and compares.

D4 (tabulation, E). The exponential of A7 is 60% of the solve at 200 x 200, so the solver reads P from a table of
A7 (spacing 1e-4, interpolation error below 2e-6, tested).

D5 (reading, E). Table 1 is garbled in T3; the pairing above is this build's reading. E_ij includes the centre pixel
(A14 as printed). The Gilchrist display geometry in the harness is this build's reading of the paper's descriptions.

D6 (structure, E). The classes are not `CorticalModule` layers. The medium surround (radius 28) and the horizontal-cell
disc (radius 13, permeability a function of state) would need tens of millions of tap rows at 200 x 200. The classes
keep the kit's single owner of the shunting form (`Kernels`), FP32, structure-of-arrays buffers and no allocation after
construction (`LightnessFrontEndTest` measures it).

## Findings

The printed anchoring ODE can only anchor when the pooled maximum lies in a range. Psi is bounded in
[B_psi T/(1+T+phi), B_psi T/(1+T)] = [0.13, 0.65], so the blurred maximum of A reaches white only when the pooled
maximum M satisfies roughly 0.08 < max M < 0.41. The shortcut has no such limit. The harness records how often
psi' falls in the ODE's range (below). `BhlawAnchoringTest` shows a strong bottom-up input breaks the rule with the
floor of 0.13.

The large-scale channel carries the illumination gradient by print: L = S enters M at weight 0.6, so a smooth
gradient is discounted by the contrast channels and by the gain control, but not by the pooled M. The paper agrees
(Fig 7: slope 0.07 against 0.1, patch ratio 0.94 against an input ratio of 0.67).

## Capability results

The four capabilities and their scoring were declared before the first harness run (`LightnessCapability`
javadoc). Displays are 200 x 200, 12 sampled displays per measure, 95% confidence intervals (Student t). One smoke
run at 2 samples preceded the first full run and set no threshold. The numbers below are the rerun of 2026-12-12 (corrected solver, D2, and
corrected articulation and configuration displays). Full report: `capability-run.txt`; reproduce with
`lab-remote -c lab-m --fetch docs/lightness/capability-run.txt -- ./mvnw test -Dtest=LightnessCapabilityTest
-Dsurefire.excludedGroups=none -Dlightness.samples=12 -Dlightness.out=docs/lightness/capability-run.txt` (about 38
minutes on 8 cores).

| Measure | Result | Declared bar | Verdict |
|---|---|---|---|
| L1 illumination invariance, k = 0.1 to 10 | worst-k relative error, contrast channels 0.0061 [0.0058, 0.0064]; anchored lightness 0.0029 [0.0022, 0.0035]; pooled M 0.0109 | upper bound < 0.05 | holds |
| L2 gradient discounting | gradient response / edge response: X small 0.0002, X medium 0.0037 [0.0035, 0.0038]; pooled M 0.357, lightness A 0.406 | contrast channels < 0.1 | holds on the contrast channels |
| L2b Fig 7 as printed | patch lightness left/right 0.895 (paper 0.94); input ratio 0.667 (paper 0.67); background rise out/in 0.50 (paper 0.07/0.1 = 0.70) | 0.85 to 1.0 | holds |
| L3 BHLAW | lightest patch of the 10-patch Mondrian reads 0.854 [0.831, 0.877] of white | 0.8 to 1.2 | holds |
| L3 articulation | black patch darker with more patches, every count at the 80 x 32 cell: 2 minus 5 patches 0.125 [0.095, 0.155], 5 minus 10 patches 0.143 [0.110, 0.177] of white (before the corrected displays and solver: 0.071 and 0.039) | lower bounds above 0 | rise holds |
| L3 articulation, top patch | lightest patch stays 0.781 to 0.912 of white | 0.8 to 1.2 | misses (one display at 0.781) |
| L3 insulation | white frame darkens the black patch by 0.176 [0.157, 0.195] of white | lower bound above 0 | holds |
| L3 insulation, black frame | relative change 0.096 [0.091, 0.101] | upper bound below 0.1 | misses by 0.0007; not decidable (below) |
| L3 configuration | staircase minus the same ten strips in random order, black patch: 0.003 [-0.020, 0.026] (the first version, staircase minus a 2 x 5 Mondrian, read -0.044 and confounded arrangement with patch size) | above 0 | fails: no effect, not reversed |
| L3 area effect | lower field in white at f = 0.1 0.3 0.5 0.7 0.9: 0.263 0.424 0.477 0.570 0.796; highest field 0.996 0.999 1.001 1.138 1.603 | rises; at 0.9 at least 0.9 | rises; end misses (0.80) |
| L4 simultaneous contrast | patch on dark minus on light 0.458 [0.416, 0.501] of white; equal surrounds 0.0000 | lower bound above 0.005, control within 0.002 | holds |

The psi' of the shortcut fell in the printed ODE's reachable range [0.13, 0.65] on 100% of the 10-patch displays (mean
0.277), so the ODE and the shortcut agree there; `LightnessFrontEndTest` measures the two within 0.007 of white on the front end's own pooled
signal (asserted below 0.1).

### Ablations: each measure can fail

| Ablation | Measure | Result |
|---|---|---|
| no photoreceptor and no horizontal cells (input straight to the contrast stage) | L1 | contrast error 1.39 [1.28, 1.51], lightness 0.070 [0.062, 0.079]: fails |
| no surround (X = B C / (A + C)) | L2 | X ratio 0.553 [0.533, 0.574]: fails |
| M read as lightness (no anchoring) | L3 BHLAW | lightest patch 0.323 of white: fails |
| M read as lightness (no anchoring) | L3 articulation, configuration | rise 0.063 [0.053, 0.073] and 0.058 [0.048, 0.068]: still holds; configuration 0.012 [0.003, 0.020]: holds (the full model reads 0.003) |
| luminance only (w = 0 0 1, B_h = 0) | L4 | difference 0.0000: fails |
| luminance only (w = 0 0 1) | L3 articulation and insulation | rise 0.135 and 0.163, top patch 0.827 to 1.000, white-frame insulation 0.156, black frame 0.089: still hold; configuration -0.051 [-0.074, -0.028]: reversed |

Two rows refute declarations. The bead's reading was that the contrast channels would carry articulation and insulation. With the contrast channels
removed the effects survive in full, so in this build they come from the gain control (the global mean Ibar in A2), the horizontal-cell stage and
the anchoring, not from the center-surround stage. The contrast stage is what carries L2 and L4. The second row is new with the rerun. The
declared ablation of anchoring was to fail the articulation rise; it does not, on the corrected displays. The pooled M alone, with no anchoring, shows the
rise (0.063 and 0.058 of white against 0.125 and 0.143 with it): anchoring roughly doubles it and does not make it. The earlier text recorded the
rise without anchoring as 0.004 [-0.004, 0.012] and failing; that was measured on displays whose patch size changed with the count (160 x 80
at two patches, 80 x 32 at ten), and patch size alone moves the black patch by 0.16 of white (2 patches, 160 x 80 against 80 x 32, seeds 3000 to 3005),
so the old row measured the display change as much as the ablation. The configuration reversal of the luminance-only model (-0.051) is as large as
the full model's effect is small: with the contrast channels the staircase and the shuffled strips read alike, without them the staircase reads darker.
The harness has no test of that difference and it is recorded, not explained.

### The four unmet L3 claims

For each: whether the paper states the claim for this model (T3, knowledge__art-papers, Hong and Grossberg 2004, section 3.4),
and the likely cause. The thresholds are the declared ones. The model was not changed to meet them. What was checked, by read-only probes
on 2026-12-12, is said in the row; the rest are readings of the code and the paper, not measurements.

| Miss | Does the paper claim it? | Likely cause |
|---|---|---|
| Articulation, top patch 0.781 against 0.8 | Qualitatively: "The BHLAW process assures that the data remain anchored at white" (chunk f49375ac). No number; the 20% band is the declaration's. | A31 pins the blurred maximum to white, and that maximum sits on an edge cusp (patch maximum 1.02 to 1.15 of white), so the interior mean of the lightest patch reads lower when neighbours of similar luminance inhibit it. Seed 3004, ten patches: the pooled M at the blurred maximum is 1.32 times its interior mean, the blurred A maximum is at an edge cell (96, 87) and is pinned to white, and the interior reads 0.781. The paper says it averages over a surface with cusps (chunk 424d2470). The solver is not the cause: relaxing the state of the earlier, spuriously stopped solver with the true explicit integrator (dt 1.5e-3, 3000 steps) moved S by at most 3.9e-4 and the lightness by at most 1.5e-3 of white, and the top patch stayed at 0.7813; the corrected solver's rerun has the same minimum, 0.781. Probed on seeds 3000 to 3003 by the anchoring blur: a blur of 1 reads the top patch 0.75 to 0.84, 2 reads 0.77 to 0.86, 4 (the printed value) 0.80 to 0.89, 8 reads 0.84 to 0.92. In the first probe the 2-patch and 5-patch displays never missed; the 10-patch top patch spans 0.781 to 0.912 in the rerun. |
| Insulation, black frame 0.096 [0.091, 0.101] against below 0.1 (not decidable at this resolution, see below) | Hedged: "Insulation by a black surround, however, may not cause much difference" (chunk e3341054), reasoned by the 30:1 illumination of patches over background. No number; the 10% bound is the declaration's. The asymmetry with the white frame (0.176 of white) holds. | The bar is a point on a continuous effect (mean 0.096, upper bound 0.101). The harness "black" frame (reflectance 0.03 at E = 30, luminance 0.9) is three times brighter than the ambient surround (0.3, this harness's choice, D5), so it is a mild surround, not a dark one. Not probed. The luminance-only ablation reads 0.089 on the same display. The numerical spread of this one number is given under the table. |
| Configuration, staircase minus the same strips shuffled 0.003 [-0.020, 0.026] (declared above 0) | Yes, and for this model: the Mondrian black looks darker than the staircase black, data 8% against 25% reflectance, simulated in Fig 10C, D (chunks f49375ac, b56623a7). | The first version compared a 1 x 10 staircase (16-pixel strips) with a 2 x 5 Mondrian (32 x 80 cells) and read -0.044; the paper's own mechanism (chunk 2b42fbc4: patches smaller than the filters escape suppression and read more veridically, so darker) predicts the narrow strips read darker, which was the sign seen. The corrected display holds the strips fixed and changes only their order (staircase against random order): the effect is none, within an interval of 0.046 of white. An audit probe at fixed width (1 x 10 against 2 x 5, ordered against shuffled) read +0.03 to +0.05, the paper's sign, so the effect may be present and small against the display-to-display spread; with twelve samples it is not resolved. The model does not reverse the paper's sign here. The luminance-only ablation reads -0.051, reversed. |
| Area effect, lower field 0.796 at f = 0.9 against 0.9 | Qualitatively: "its lightness approaches white while the highest luminance area is pushed above white" (chunk e3341054; mechanism in chunk dfb6da3e). No number; 0.9 is the declaration's. The rise and the highest field above white hold (0.263 to 0.796; 0.996 to 1.603). | The lower field's value is A30's saturating map of the lower pooled signal relative to the blurred maximum, which depends on the luminance ratio of the two fields and on the Table 1 reading of the area-rule blur (zeta = eps = 100, D5). Probed on the lower field at f = 0.9, ratio 0.1: a blur of 4 gives 0.43, 30 gives 0.50, 100 (the printed reading) gives 0.76 in that probe, so the blur reading moves the end of the curve more than anything else tried. The printed anchoring ODE's range (max M between about 0.08 and 0.41) is not the cause: the shortcut is the default path, and the ODE and shortcut agreed on all 10-patch displays; not checked on the two-field displays. |

The black-frame figure and its numerical spread. The bar is below 0.1 on the upper bound of the 95% interval, and the recorded upper bound is 0.1007. Two numerical choices were varied.
The solver's stop: for seeds 3000 to 3011, the relative change at the harness tolerance of 1e-4 and at the state of a run to the cap with a tolerance of 1e-7 differ by 0.0000 on the mean and by at most 0.0001 on any seed (mean 0.0960 for both).
The earlier solver's spurious stop moved it by +0.0021 on the mean (per seed +0.0087 to -0.0022; a refinement audit on seeds 3000 to 3004, comparing that solver with its explicit polish), which is why the old figure of 0.095 was not decidable and this one is not affected by the stop.
The grid: the same audit ran two seeds (3001, 3004) at twice the resolution and found the relative change lower by 0.0021 and 0.0027, so a mean near 0.093 to 0.094, which would put the upper bound under 0.1. That run scales the radii by 2 and
the horizontal-cell coupling by 1/4 (the continuum scaling), was made with the earlier solver, and the shift is not localized: whether it comes from the small kernels being under-resolved at 200 x 200 or from the scaling is open, and the full grid-doubled rerun
of the L3 displays (about sixteen times the cost per display) was not made. So the stop is resolved (0.0001), the grid is not (0.002 to 0.003, larger than the 0.0007 by which the bound is missed), and the black-frame verdict is a miss at the printed resolution that a doubled grid may reverse. Treat it as undecided.
Note of 2026-12-25: on 48 displays at the same grid (the 12 and 36 more) the relative change is 0.0962 [0.0936, 0.0988], so the average is under the bar and the sample of 12 was too small to show it; 9 of the 48 displays are at 0.1 or more. The declared test had 12 displays and stays a miss. The doubled grid was started and stopped, so it is still not measured ([black-frame](black-frame/README.md)).
The other L3 numbers moved by less: the same audit found the top patch unchanged under the explicit polish (largest move 0.0019 on any display) and lower by 0.006 on the doubled grid (a larger miss, the verdict unchanged), the area-effect end 0.7959 to 0.7938 on the doubled grid, and the articulation
black patches within 0.0014 of white under polish.

The Gilchrist display geometry in `LightnessStimuli` is this build's reading of the paper (D5). L4's effect is
large (0.46 of white); the paper reports direction only, and this harness scores direction.
The L3 claims met are asserted by `LightnessCapabilityTest`; the four unmet are left unasserted and named in its
comments.

## Tests

Solver tests drive the production classes: `PhotoreceptorAdaptationTest` (5), `BorderNormalizedGaussianTest` (3),
`HorizontalCellNetworkTest` (17, two slow), `CenterSurroundContrastTest` (4), `BhlawAnchoringTest` (5),
`LightnessFrontEndTest` (3), 37 in all, each by hand computation or an analytic equilibrium. `LightnessCapabilityTest`
is the slow capability gate (tag `slow`, excluded from the default run).
