# LAMINART equations audit

Scope: the FP64 reference copy `src/test/java/com/hellblazer/lamina/cortical/laminart/LaminartEquations.java` (every
RDR-097 run uses it) against Raizada & Grossberg (2001), "R&G 2001", with Grossberg & Raizada (2000), "G&R 2000", for
comparison. Paper text was read from T3 (collection art-papers); chunk ids are given as `t3:<id>`. Tests are in
`src/test/java/com/hellblazer/lamina/cortical/laminart/LaminartAuditEquationsTest.java`; the slow runs' output is
[`logs/audit-equations-runs.txt`](logs/audit-equations-runs.txt) (lab host, lamina develop working tree of 2026-12-08). Nothing in the copy, the kit or
the RDR-097 files was changed.

The short answer: every ODE and algebraic equation in the copy matches the printed equations term by term, with signs,
rectifications and parameters as printed. The class I and class T readings the copy takes are justified. None of the
named mutations is in force in any RDR run. The symptoms do not come from a transcription error. They come from balances
the printed model does not have at the printed values: the layer 6 to 4 path drives instead of being held to
modulatory, eq 19's interneuron normalisation is saturated, and eqs 20-21 cannot cancel one-sided horizontal input. The
saturation depends on the W- magnitude, a figure reading. With W- at 0.2 of its colour bar the Fig 4 line settles just
under threshold and the row split and the spread along the line go away; V2 still spreads past the attended line start
to the grid edge, which is the eq 20-21 property and does not depend on W-.

## Per-equation table

Code lines are in `LaminartEquations.java`.

| Eq | Paper (R&G 2001) | Code | Verdict |
| --- | --- | --- | --- |
| 1-2 | "u+ = I - Σ G(i,j,σ1) I", "u- = -I + Σ G I" (t3:459bc2c4) | 275-283 | match; retina at equilibrium, computed once |
| 3 | G prints (q - i)^2 (t3:459bc2c4) | 312-318 | interpretation, class I: (q - j)^2; the typo has no other reading |
| 4-5 | "(1/δv) dv+/dt = -v+ + (1 - v+)[u+]+(1 + A) - (1 + v+) B" (t3:be48ab2a) | 407-410, 426-431 | match; δv = 1.25 as a rate multiplier |
| 6 | "A = C1 Σk x_ijk" (t3:be48ab2a) | 400-401 | match |
| 7 | "B = C2 Σpqk G x_ijk" (t3:be48ab2a) | 402-403 | interpretation, class I: x_pqk (printed index gives B no spread) |
| 8-9 | "R = Σ ([v+]+ - [v-]+)[D]+", "L = Σ ([v-]+ - [v+]+)[-D]+" (t3:40fc1d5c) | 526-538 | match; rectification on the kernel, not the sum |
| 10 | "D = G(i - δcosθ, j - δsinθ) - G(i + δcosθ, ...)", δ = σ2/2, θ = π(k-1)/K (t3:40fc1d5c) | 267-274, 321-333 | interpretation, class I: (i, j) = (column, row), so k = 1 is vertical; forced by the G&R 2000 Fig 10 label "W from r = 2 to k = 1 ... kernels operating on vertically oriented cells" (t3:1092bd1d) |
| 11 | "S = γ[R + L - |R - L|]+" (G&R 2000 eq 12, t3:f2a0b23e; same form in 2001) | 539 | match |
| 12 | "C_ijk = S_ijk + S_ij(k+K)" (t3:af0d30a0) | 541 | match |
| 13 | "F(z, Γ) = max(z - Γ, 0)" (t3:af0d30a0) | 304 | match |
| 14-15 | "(1/δC) dx/dt = -x + (1 - x)(αC + φF(z) + V21 x^V2 + att) ... solved at equilibrium" (t3:395b51cd) | 559-564 | match; att in V1 and V2 ("applied both to V1 and to V2") |
| 16 | "f(x) = μ x^n/(ν^n + x^n)", μ 2, ν 1.1, n 6 (t3:f90b7a7a) | 307-310 | match |
| 17-18 | "-y + (1 - y)(C + η+x) - (y + 1) f(Σ W+ m)", equilibrium "(C + η+x - f)/(1 + C + η+x + f)" (t3:f90b7a7a) | 571-576 | match (G&R 2000 has no f, t3:bbd51336; 2001 announces the change) |
| 19 | "-m + η-x - m f(Σ W- m)" (t3:4d3824fc) | 456-460 | match (additive drive, no (1 - m)) |
| 20 | "-z + (1 - z)(λ[y]+ + Σ H F(z) + a_excit att) - (z + ψ) Σr T+_rk s_ijr" (t3:fde0550e) | 461-465 | match, signs and the (z + ψ) offset as printed |
| 21 | "-s + Σ H F(z) + a_inhib att - s T-_rk s_ijr" (t3:d3920e08) | 466-469 | interpretation, class T: summed over r ("inhibited by ... interneurons at the same position but of all orientations"); cross weights 0.04, small |
| 22 | "(1/δC) dx^V2/dt = -x^V2 + (1 - x^V2)(V12^6 F(z) + φF(z^V2) + att)" (t3:d3920e08) | 553-558 | match, at equilibrium ("exactly the same" as V1) |
| 23 | "-y^V2 + (1 - y^V2)(V12^4 F(z) + η+x^V2) - (y^V2 + 1) f(Σ W+ m^V2)" (t3:d3920e08) | 565-570 | match |
| T, V2 T+ | "T+11 = 0.9032, T+21 = 0.1384, T+12 = 0.1282, T+22 = 0.8443 ... T+ in V2 was 0.625 times" (t3:a5ebef6d) | 44-46, 183-185, 442-446 | match; T_PLUS[r][k] = T_rk, the r index summed |
| att | "peak 0.02 ... standard deviation of 1.5" (t3:a5ebef6d), "exciting all orientations equally" (t3:395b51cd) | 287-292 | match |
| δ | every ODE printed (1/δ) dx/dt (RDR-095, page images) | 429-469 | match: dx/dt = δ × rate |

Step order (K57, 394-424): reductions from t, Euler for v, m, z, s, then C from v(t + dt), then x_V2, x_V1, y_V2, y_V1 at
equilibrium. Each algebraic solve uses the newest values; no stale reduction reaches an equilibrium (wPlusM is recomputed
in `equilibria`, 545-552). `loadState` copies a stale hF, which only `state()` sees; the next step recomputes it.

## Mutations and earlier readings

`Mutation.EQ17_SIGN`, `Y_NO_FACTOR` (lamina-9jj's reading: drop eq 17's (1 - y), giving y = (P - Q)/(1 + Q), algebra
correct), `DROP_V12X`, `DROP_V12Y` and `DROP_V21` are negative controls. They are switched on only in
`LaminartV1ExpressionTest:240-243`, `LaminartArea2ExpressionTest:107-111`, `LaminartV2RunawayTest:31,70` and
`LaminartParamsTest:263`; no RDR-096 or RDR-097 run uses one. Nothing was adopted from them, so there is nothing to
justify. lamina-9jj's eq 22/23 item was the missing DROP_V12X mutation and the step-order wording (bead close reason);
it changed no equation.

## Integration

dt = 0.1f (as double 0.10000000149), explicit Euler, s the stiffest population (λdt 0.30-0.32 in every run here, bound
0.5); no stiffness restart occurred in any of the twelve runs below or in the RDR-097 records. x and y are exact algebraic
solves. The convergence test (max |dx/dt| ≤ 1e-7, which for z is a paper-unit rate of 8e-6) does not tell a stable
equilibrium from a slow saddle: the kernels audit (notes-kernels.md) shows p2-symw "converging" at t = 3347 on a
row-symmetric saddle that the identical p0-step4 control leaves by t = 40000. That bears on symptom 3 and on every
"converged" record: a converged state is an equilibrium, not necessarily an attractor.

## Measurements

`layerFourBalanceInCommittedStates` reads eq 18's terms on the horizontal plane, rows 5 and 6.

| State, cells | C (V2: V12^4 F(z_V1)) | η+x | f(Σ W+ m) | y | f(Σ W- m) | share η+x > f(W+ m) |
| --- | --- | --- | --- | --- | --- | --- |
| V21 = 0, V1 line 6-43 | 0.085 | 0.384 | 0.134 | +0.207 | 2.000 | 0.95 |
| V21 = 0, V2 line 6-43 | 0.460 | 0.555 | 0.811 | +0.064 | 2.000 | 0.05 |
| V21 = 0, V2 past end 44-51 | 0 | 0.338 | 0.193 | +0.078 | 1.999 | 0.44 |
| printed, V1 line 6-43 | 0.084 | 0.393 | 0.283 | +0.097 | 2.000 | 0.49 |
| printed, V1 past end 44-51 | 0 | 0.452 | 0.174 | +0.128 | 2.000 | 0.56 |
| printed, V2 past end 44-51 | 0.298 | 0.476 | 0.210 | +0.191 | 2.000 | 0.63 |
| printed, V2 before line 1-5 | 0.346 | 0.617 | 0.256 | +0.263 | 2.000 | 0.80 |

Three findings follow.

- Eq 19's f(Σ W- m) sits at μ = 2 on every active cell (share at least 0.9μ: 1.00 wherever m > 0), so m = η-x/3 = 0.5x
  and W-'s magnitude does nothing above a trace of activity. W-'s colour bar is 0 to 4 (sum 165 over 169 taps) in both
  papers (T2 `dyad_rdr/096-research-13` (e)), while both texts say W- has "a very similar spatial structure to the W+
  kernels, but are a little stronger" (t3:4d3824fc, t3:e574684f); W+'s bar is 0 to 0.6, so the bars make W- 6.7 times
  W+, not a little stronger.
- R&G 2001 says, after eq 18, that "the 6 – 4 off-surround spatially overlaps with the on-center, with the consequence
  that the center excitation is inhibited down into being subthreshold, or modulatory ... This property is the key to the
  attentional simulations" (t3:bbd51336 for the 2000 wording; RDR-096 Key Discoveries cites the 2001 chunk). In the copy
  the on-centre beats the off-surround on 95% of V1's line cells with V21 = 0 and on half of them in the printed coupled
  state, and on 44-80% of V2's cells off the line. Layer 4 on the line is mostly fed back activity: η+x is 0.38 against
  C 0.085, and x is mostly φF(z) (αC is 0.04). The loop z → x (φ = 2) → y (η+ = 2.1) → z (λ = 1.5) drives. The margin is
  small: f(Σ W+ m) = 0.134 needs Σ W+ m = 0.71, and it would reach η+x at about 0.89, 25% more m.
- On the line the centre tap of H (0.85 in V1, 0.64 in V2; the figures show the kernel peaked at the centre) supplies 6
  to 16% of Σ H F(z).

`oneSidedHorizontalInputIsNeverCancelledAtThePrintedPsiAndTPlus`: on a cell whose only input is horizontal input E from
one side, eq 21 gives s ≤ E, so eq 20's z* = (E - ψ T+ s)/(1 + E + T+ s) is positive whenever ψT+ < 1. Printed: ψT+_22
is 0.42 in V1 and 0.26 in V2. z* reaches Γ at E = 0.70 in V1 and 0.43 in V2; with one H lobe of 3.42 (V1) or 3.23 (V2),
that is a mean F(z) of 0.20 or 0.13 over the lobe. A V2 line at z 0.33 or more therefore pushes the next cell over Γ,
and completion walks to the grid edge. Cancellation would need ψT+ > 1, a V1 T+ scale above 2.37.

`negativeZNeedsVerticalInterneuronsAtTheLineEnds`: in the committed states the smallest horizontal-plane z on rows 5-6 is
8.6e-193 (V21 = 0, V1), 0.043 (printed, V1), 0.054 and 0.091 (V2). Negative z does occur in the copy, on the vertical
plane (to -0.034), where horizontal s inhibits through T+_12. Past the line's ends the vertical plane's z is 0.003 to
0.14, below Γ, so vertical s there is 0 and nothing can take horizontal z below 0.

Slow runs (`singleReadingRunsOnFig4`, tag slow, lab host, RDR-096 run rule, all converged, no restarts). The printed rows
reproduce the committed records to four digits (S1 0.2062, S2 0.3095, R1 0.1799, R2 0.4139, G4(a) -0.0150; V21 = 0: S1
0.0382, S2 0.3000), which checks the harness.

| Case (Fig 4, from rest) | S1 | S2 | R1 | R2 | G4(a) | V1 readout on the line (cells 6-43) |
| --- | --- | --- | --- | --- | --- | --- |
| V21 = 1, printed, att on / off | 0.2062 / 0.2375 | 0.3095 / 0.3494 | 0.1799 / 0.1798 | 0.4139 / 0.4164 | -0.0150 / -0.0145 | 0.10-0.26, uneven |
| V21 = 1, W- × 0.2, att on / off | 0 / 0 | 0 / 0 | 0.0025 / 0.0001 | 0.0001 / 0 | -0.0015 / 0 | 0.183 (att on: cell 7 0.395, cells 8-13 0.13-0.15) |
| V21 = 1, no H centre, att on / off | 0.2036 / 0.2113 | 0.3017 / 0.3100 | 0.1739 / 0.1755 | 0.4031 / 0.4069 | -0.0088 / -0.0199 | like printed |
| V21 = 0, printed, att on / off | 0.0382 / 0.0382 | 0.3000 / 0.2999 | 0.0066 / 0.0039 | 0.0579 / 0.0626 | -0.0005 / 0 | 0.19-0.36 |
| V21 = 0, W- × 0.2, att on / off | 0 / 0 | 0 / 0 | 0.0024 / 0.0001 | 0.0021 / 0 | +0.0230 / 0 | 0.183 (att on: cells 6-8 0.329, 0.314, 0.288) |
| V21 = 0, no H centre, att on / off | 0.0372 / 0.0372 | 0.2681 / 0.2681 | 0.0045 / 0.0030 | 0.0687 / 0.0695 | -0.0004 / 0 | like printed |

With W- at 0.2 of its bar (0 to 0.8, "a little stronger" than W+'s 0 to 0.6), f(Σ W- m) falls to 0.28-0.44 and the V1
line settles at 0.183 on every line cell, under Γ. With attention off, nothing in either area passes Γ: V2 is 0
everywhere, V1 is 0 off the line, and R1 and R2 are at most 1e-4. With attention on, only the attended cells pass Γ in
V1 (one cell with feedback, three without), and V2 forms a bump over cells 1-17 (peak 0.46-0.50 at the attended cells)
that still runs 5 cells past the line's start to the grid edge but no further along the line. That is a regime change:
the line sits on the subthreshold branch instead of the self-sustained one. It is not a fit and does not pass G4(a)
(attention lifts three cells and does not flow along the line, where the paper's curve stays near 0.25 to cell 30).
W- × 0.2 is outside the printed colour bars of both papers. The layer 6 to 4 path still drives on 91-100% of line cells
in these states (η+x 0.10-0.13 against f(Σ W+ m) 0.02-0.03), so W-'s scale does not act by making 6-to-4 modulatory; it
acts by keeping the line's bottom-up equilibrium (0.183) clear of Γ, where at the printed scale it sits within about
0.01 of Γ (the coordinator's decode from the V21 = 0 state puts mid-line z at 0.19-0.20 from bottom-up input alone). The
H centre tap changes nothing material.

## Symptoms

1. V2 runs away past the line's end from rest, and every setting stays spread from the probe starts. Mechanism, read from
   the measurements: eqs 20-21 at the printed ψ and T+ cannot cancel one-sided horizontal input (ψT+_V2 = 0.26), so a
   V2 line above about z 0.33 recruits the next cell; past the end V2's layer 6 to 4 loop drives (44-63% of cells), and
   once a whole row is active every cell has two-sided support, which holds it from any start that already has it. The
   runaway along the whole line needs V1's line above Γ: when V1 stays at 0.183 (W- × 0.2), V2 receives input only at
   the attended cells, and its bump there still runs 5 cells past the line's start to the grid edge.
2. V1's own tail on Fig 4 with V21 = 0. Same eq 20-21 property in V1 (ψT+ = 0.42, so z* > 0 for every E > 0), fed by a
   line end held at 0.32-0.35 by the driving 6-to-4 loop and the H loop; the tail ends at H_V1's reach. The paper's Fig
   4c goes below 0 at cell 2 (-0.044) and at cells 45-46 (-0.002, -0.039). Under eq 20 that needs ψ Σ T+ s above the
   excitatory input; on the horizontal plane with no vertical-plane interneuron activity it cannot happen at the printed
   ψ and T+ (it needs s > 2.4 E against eq 21's s ≤ E). So either the paper's vertical end-cut interneurons were active
   at the line ends (the copy's vertical z there is 0.09-0.14, under Γ), or the simulated balance of eqs 20-21 differs
   from the printed one, or the plotted quantity is not z.
3. Row asymmetry. Not an equation defect. The copy's step is mirror-equivariant to rounding with symmetric kernels
   (kernels and kit audits); the symmetric state is a slow saddle and the one-grey-level W asymmetry only seeds it. The
   ledger's Phase 2 step 5 conclusion that the asymmetry "comes from the W kernels" reads a saddle as a stable state.
   The W- × 0.2 runs end with R1 and R2 at or below 0.003, so the split also needs the self-sustained line.
4. Attention at the printed peak. Placement matches the print (eq 15 and 22 att; eq 20 (1 - z) a_excit att; eq 21
   a_inhib att). At the peak, a_excit att is 0.06 at the centre (0.054 at the first line cell) against a line cell's
   excitatory input of about 1.0 (Σ H F(z) 0.49-0.63 plus λ[y]+ 0.3-0.4), so its direct effect on z is about 0.015, and
   the H loop spreads it along the line. Attention gain A = G4(a) on minus off is -0.001 to +0.006 on the printed rows
   above. On the subthreshold branch (W- × 0.2, V21 = 0) attention does lift the attended end (cells 6-8 from 0.15-0.20 to
   0.29-0.33, A = +0.023) but the lift does not travel. Weak attention follows from the line being on the self-sustained
   branch, not from where att enters.

## Ranked defects and doubts

Confirmed transcription defects: none.

Doubtful readings and model properties, ranked by how plausibly they produce symptoms 1-4:

1. W kernel magnitudes (eqs 18, 19, 23), figure readings. W- read 0 to 4 makes eq 19's f saturate and pins m at η-x/3;
   the text calls W- "a little stronger" than W+, which the bars contradict. A single W- × 0.2 run puts the Fig 4 line
   under Γ from rest and removes symptom 2, symptom 3 (R ≤ 0.0025) and the spread along the line; V2 still spreads past
   an attended line end (row 2 below). Separately, the 6-to-4 path drives (η+x > f(Σ W+ m)) on most cells in every
   state measured, at either W- scale, against the text's "inhibited down into being subthreshold"; that is a second
   doubt about the W+ magnitude, not resolved by W-.
   Evidence: measurements above; t3:4d3824fc, t3:e574684f; T2 096-research-13 (e). Next test: re-read the Fig 7b colour
   bar ticks on the 2001 and 2000 page images (is the top label 4, or 0.4, or 0.8?); then one run each at W- × 0.1, 0.15,
   0.2 and 0.5 on Figs 4 and 5 and Figs 1b/3e (the guard), from rest, to find where the branch switches.
2. Eqs 20-21 balance (ψ, T+, s ≤ E). Printed values cannot cancel one-sided input or put horizontal z below 0, which
   the paper's Fig 4c does at both ends of its active region. Evidence: closed form in the test; committed-state minima.
   Next test: digitize whether Fig 5c also goes below 0 in the gaps beside the attended dashes; and read the vertical
   plane's z at the line ends in the W- × 0.2 state. If the paper's negatives are end-cut driven, a run in which vertical
   end cells pass Γ should show them.
3. Layer 6 to 4 balance at the grid edge (W+ truncated by zero padding): edge cells reach y 0.26 in V2 in the printed
   state (6-to-4 driving on 80% of cells 1-5). Already tested as P3 (pad, reflect): the runaway stays, so this is a
   contributor, not the cause.
4. Convergence test stops on saddles (integration). Affects symptom 3 and the meaning of every from-rest record. Test:
   for any converged record, continue 10000 time units and compare (cheap; the kernels audit did this for p2-symw).
5. Eq 21's sum over r (class T): cross weights 0.04; low. Not run.
6. H centre tap as self-excitation ("other layer 2/3 pyramidals" in the text, a peaked centre in the figure): tested,
   changes S1 by at most 0.003 and S2 by 0.03. Rejected as a cause.

Justified interpretations: eq 3 index; eq 7 x_pqk; eq 10 (column, row) with k = 1 vertical; eq 21 sum over r; T_rk
order; δ as rate multiplier; the f sigmoid in eqs 17-19, 23 (printed in 2001); att in V1 and V2 at layers 6 and 2/3.

## Answers to the coordinator's leads

X1. Lines 461-469 match eq 20 and eq 21, signs included: z's inhibition is -(z + ψ) Σr T+_rk s, s's drive is
+Σ H F(z) + a_inhib att and its inhibition -s Σr T-_rk s. z can go below 0 in the copy (vertical plane, to -0.034), but
only through another plane's interneurons, since a plane's own s is at most its H drive and ψT+ < 1. Past the line's
ends the vertical plane is under Γ, so horizontal z stays at or above 0 there. The paper's negative values at cells 2
and 45-46 are not reachable by the printed eqs 20-21 with only horizontal input; see symptom 2.

X2. The attention term sits where the print puts it. Mid-line, Σ H F(z) of 0.49-0.63 plus λ[y]+ makes the line's
excitatory input about 1.0, against a_excit att of at most 0.054 on the line; the horizontal loop and the driving 6-to-4
loop hold the line on its self-sustained branch and spread any local gain along it, so A is near 0. Bottom-up alone the
line sits at Γ, which the W- × 0.2 run shows directly: the line settles at 0.183, and attention then lifts the attended
end above Γ (to 0.33) without the lift flowing along the line.
