# Retina to lightness (Hong and Grossberg 2004)

The achromatic front end of Hong and Grossberg, "A neuromorphic model for achromatic and chromatic surface
representation of natural images", Neural Networks 17 (2004) 787-808, built from the printed Appendix A equations
(bead lamina-8cv, RDR-100). Package `com.hellblazer.lamina.cortical.lightness`. The chromatic stages (A32-A47) are
not built; they have no dynamics and are outside the lightness capability.

Equation numbers are the paper's (A1 to A47). The T3 copy of the paper has no page markers, so the page in each
`eq N p. PPP` tag in the code is inferred from the appendix span (pp. 804-805); the numbers are exact. The main text
has no numbered equations, so "eq N" in the code means appendix equation AN. Table 1 is garbled in T3; the reading
of its rows is in the table below and in `LightnessParams`.

## Tests in plain words

- L1 (illumination invariance): multiplying the illumination by k, for k from 0.1 to 10, changes the output by less than 5 percent.
- L2 (gradient discounting): a smooth illumination gradient gives a response, on the contrast channels, below 0.1 of the response to an edge.
- L2b (Fig 7 as printed): the paper's Figure 7 display gives the printed patch ratio, input ratio and background rise, compared with the paper's values.
- L3 BHLAW (anchoring): the lightest patch of a 10-patch Mondrian reads between 0.8 and 1.2 of white.
- L3 articulation: adding patches darkens the black patch (the rise), and the lightest patch stays between 0.8 and 1.2 of white.
- L3 insulation: a white frame darkens the black patch; a black frame changes it by less than 10 percent.
- L3 configuration: the black patch of a staircase reads lighter than the black patch of a 2 x 5 Mondrian (staircase minus Mondrian above 0).
- L3 area effect: the lower field gets lighter as f rises from 0.1 to 0.9, and reaches at least 0.9 of white at f = 0.9.
- L4 (simultaneous contrast): the same patch reads lighter on a dark surround than on a light one; with equal surrounds the difference is zero.

## Verdict

The lightness front end (A1 to A31) is built from the printed equations and holds the declared capabilities for illumination invariance (L1), gradient
discounting on the contrast channels (L2), Fig 7 as printed (L2b), BHLAW anchoring of the lightest patch (L3), the articulation rise, the white-frame insulation
effect, and simultaneous contrast (L4). Four L3 claims are not met: the top patch under articulation (0.781 against 0.8), the black-frame insulation bound
(0.095 against below 0.1), configuration (staircase minus Mondrian -0.044, declared above 0, the sign is opposite), and the end of the area-effect curve
(0.796 against 0.9). No fix was tried for them. `LightnessCapabilityTest` passes with 12 samples per display (rerun at 749fa6c, c262f25); it asserts the met claims and
leaves the four unmet ones unasserted. The chromatic stages (A32 to A47) are not built. Every departure from print is listed under Departures from print (D1 to D6),
and the ablations show that each measure can fail.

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

## Departures from print

D1 (method, E). The photoreceptor gain z is advanced by the exact exponential of its linear-in-z ODE for fixed
input; the explicit Euler step is kept for comparison and the solver test shows both reach the A3 equilibrium. The
equilibrium is the printed A3.

D2 (method, E). A6 is stiff: explicit Euler needs dt below 2/(1 + 2 d_max), about 4e-3 at the printed constants,
which is the paper's "about 100 iterations". The production solver is backward-Euler pseudo-time with S and P taken
from the previous step, each linear system solved by Jacobi-preconditioned conjugate gradient (the matrix is
symmetric positive definite because P is symmetric). With the feedback lagged and a large step the loop chatters
between two states: a bright island's cells flip, P is steep in S (lambda_p = 0.01) and S is steep in h (through
e^H). Step control halves the step when two consecutive changes have a negative dot product and grows it 1.25x
otherwise (largest step 1). The fixed point is the printed A6; `HorizontalCellNetworkTest` checks it against the true
explicit integrator at the stable step, against a bisection fixed point for the uniform field, and for step
independence. 35 to 45 steps settle the 200 x 200 grid.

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
run at 2 samples preceded the full run and set no threshold. Full report: `capability-run.txt`; reproduce with
`lab-remote -c lab-m --fetch docs/lightness/capability-run.txt -- ./mvnw test -Dtest=LightnessCapabilityTest
-Dsurefire.excludedGroups=none -Dlightness.samples=12 -Dlightness.out=docs/lightness/capability-run.txt` (about 32
minutes on 8 cores).

| Measure | Result | Declared bar | Verdict |
|---|---|---|---|
| L1 illumination invariance, k = 0.1 to 10 | worst-k relative error, contrast channels 0.0061 [0.0058, 0.0064]; anchored lightness 0.0029 [0.0022, 0.0035]; pooled M 0.0109 | upper bound < 0.05 | holds |
| L2 gradient discounting | gradient response / edge response: X small 0.0002, X medium 0.0037 [0.0035, 0.0038]; pooled M 0.357, lightness A 0.406 | contrast channels < 0.1 | holds on the contrast channels |
| L2b Fig 7 as printed | patch lightness left/right 0.895 (paper 0.94); input ratio 0.667 (paper 0.67); background rise out/in 0.50 (paper 0.07/0.1 = 0.70) | 0.85 to 1.0 | holds |
| L3 BHLAW | lightest patch of the 10-patch Mondrian reads 0.854 [0.831, 0.877] of white | 0.8 to 1.2 | holds |
| L3 articulation | black patch darker with more patches: 2 minus 5 patches 0.071 [0.046, 0.097], 5 minus 10 patches 0.039 [0.012, 0.066] of white | lower bounds above 0 | rise holds |
| L3 articulation, top patch | lightest patch stays 0.781 to 0.895 of white | 0.8 to 1.2 | misses (one display at 0.781) |
| L3 insulation | white frame darkens the black patch by 0.177 [0.158, 0.195] of white | lower bound above 0 | holds |
| L3 insulation, black frame | relative change 0.095 [0.089, 0.101] | upper bound below 0.1 | misses by 0.001 |
| L3 configuration | staircase minus 2 x 5 Mondrian, black patch: -0.044 [-0.057, -0.030] | above 0 | fails (opposite sign) |
| L3 area effect | lower field in white at f = 0.1 0.3 0.5 0.7 0.9: 0.263 0.424 0.478 0.570 0.796; highest field 0.996 0.999 1.001 1.138 1.603 | rises; at 0.9 at least 0.9 | rises; end misses (0.80) |
| L4 simultaneous contrast | patch on dark minus on light 0.458 [0.416, 0.501] of white; equal surrounds 0.0000 | lower bound above 0.005, control within 0.002 | holds |

The psi' of the shortcut fell in the printed ODE's reachable range [0.13, 0.65] on 100% of the 10-patch displays (mean
0.277), so the ODE and the shortcut agree there; `LightnessFrontEndTest` measures the two within 0.007 of white on the front end's own pooled
signal (asserted below 0.1).

### Ablations: each measure can fail

| Ablation | Measure | Result |
|---|---|---|
| no photoreceptor and no horizontal cells (input straight to the contrast stage) | L1 | contrast error 1.39 [1.28, 1.51], lightness 0.070 [0.062, 0.079]: fails |
| no surround (X = B C / (A + C)) | L2 | X ratio 0.553 [0.533, 0.574]: fails |
| M read as lightness (no anchoring) | L3 BHLAW | lightest patch 0.323 of white: fails; articulation rise 0.004 [-0.004, 0.012]: fails |
| luminance only (w = 0 0 1, B_h = 0) | L4 | difference 0.0000: fails |
| luminance only (w = 0 0 1) | L3 articulation and insulation | rise 0.070 and 0.053, insulation 0.157: still hold |

The last row refutes a declaration. The bead's reading was that the contrast channels would carry articulation and
insulation. With the contrast channels removed the effects survive in full, so in this build they come from the
gain control (the global mean Ibar in A2), the horizontal-cell stage and the anchoring, not from the center-surround
stage. The contrast stage is what carries L2 and L4.

### The four unmet L3 claims

For each: whether the paper states the claim for this model (T3, knowledge__art-papers, Hong and Grossberg 2004, section 3.4),
and the likely cause. No fix was tried (owner's instruction); the thresholds are the declared ones. Only the first
cause was probed (a 36-display run of the articulation displays, seeds 3000 to 3011); the others are readings of the
code and the paper, not measurements.

| Miss | Does the paper claim it? | Likely cause |
|---|---|---|
| Articulation, top patch 0.781 against 0.8 | Qualitatively: "The BHLAW process assures that the data remain anchored at white" (chunk f49375ac). No number; the 20% band is the declaration's. | A31 pins the blurred maximum to white, and that maximum sits on an edge cusp (patch maximum 1.02 to 1.15 of white), so the interior mean of the lightest patch reads lower when neighbours of similar luminance inhibit it (10-patch display, seed 3004: interior 0.781, maximum 1.016). The paper says it averages over a surface with cusps (chunk 424d2470). Probed: 2-patch 0.852 and 5-patch 0.875 to 0.895 never miss; 10-patch spans 0.781 to 0.890. |
| Insulation, black frame 0.095 [0.089, 0.101] against below 0.1 | Hedged: "Insulation by a black surround, however, may not cause much difference" (chunk e3341054), reasoned by the 30:1 illumination of patches over background. No number; the 10% bound is the declaration's. The asymmetry with the white frame (0.177 of white) holds. | The bar is a point on a continuous effect (mean 0.095, upper bound 0.101). The harness "black" frame (reflectance 0.03 at E = 30, luminance 0.9) is three times brighter than the ambient surround (0.3, this harness's choice, D5), so it is a mild surround, not a dark one. Not probed. |
| Configuration, staircase minus Mondrian -0.044 (declared above 0) | Yes, and for this model: the Mondrian black looks darker than the staircase black, data 8% against 25% reflectance, simulated in Fig 10C, D (chunks f49375ac, b56623a7). The declaration matches the paper; the model is reversed. | The harness compares a 1 x 10 staircase (16-pixel strips) with a 2 x 5 Mondrian (32 x 80 cells), so patch size is confounded with arrangement. The paper's own mechanism (chunk 2b42fbc4: patches smaller than the filters escape suppression and read more veridically, so darker) predicts the narrow strips read darker, which is the sign seen. A grid-matched comparison (both 2 x 5, ordered against shuffled) would separate the two. Not probed; this is a candidate display fault, not a model fault. |
| Area effect, lower field 0.796 at f = 0.9 against 0.9 | Qualitatively: "its lightness approaches white while the highest luminance area is pushed above white" (chunk e3341054; mechanism in chunk dfb6da3e). No number; 0.9 is the declaration's. The rise and the highest field above white hold (0.263 to 0.796; 0.996 to 1.603). | The lower field's value is A30's saturating map of the lower pooled signal relative to the blurred maximum, which depends on the luminance ratio of the two fields and on the Table 1 reading of the area-rule blur (zeta = eps = 100, D5). The printed anchoring ODE's range (max M between about 0.08 and 0.41) is not the cause: the shortcut is the default path, and the ODE and shortcut agreed on all 10-patch displays; not checked on the two-field displays. Not probed. |

The Gilchrist display geometry in `LightnessStimuli` is this build's reading of the paper (D5). L4's effect is
large (0.46 of white); the paper reports direction only, and this harness scores direction.
The L3 claims met are asserted by `LightnessCapabilityTest`; the four unmet are left unasserted and named in its
comments.

## Tests

Solver tests drive the production classes: `PhotoreceptorAdaptationTest` (5), `BorderNormalizedGaussianTest` (3),
`HorizontalCellNetworkTest` (11), `CenterSurroundContrastTest` (4), `BhlawAnchoringTest` (5),
`LightnessFrontEndTest` (3), 31 in all, each by hand computation or an analytic equilibrium. `LightnessCapabilityTest`
is the slow capability gate (tag `slow`, excluded from the default run).
