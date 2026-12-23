# Segment 2 of 3: pages 20-38 (of 57 PDF pages)

## Scope

PDF pages 20-38, printed pages 20-38. Printed headings in this range:

- 2.5 Anchored Lightness (p. 20)
- 3 Simulation Results (p. 20)
- 3.1 Light Adaptation (p. 20)
- 3.2 Lightness Constancy and Discounting Illumination Gradients (p. 21)
- 3.3 Lightness Contrast (p. 22)
- 3.4 Contrast Constancy: Evenly and Unevenly Illuminated Mondrians (p. 22)
- 3.5 Craik-O'Brien-Cornsweet Effect (p. 22)
- 3.6 Double Brilliant Illusion (p. 23)
- 3.7 Anchoring Properties (p. 25), with four effects: Articulation (p. 25), Configuration (p. 25), Insulation (p. 25), Area effect (p. 26)
- 4 Discussion (p. 26)
- 4.1 Retinal Adaptation (p. 26)
- 4.2 Luminance and Contrast: Multiple-Scale Filtering (p. 28)
- 4.3 Boundary Representation (p. 29)
- 4.4 Surface Filling-In (p. 29)
- 4.5 Lightness Anchoring (p. 32)
- 4.6 Area Effect in Natural Images (p. 32)
- APPENDIX A: MODEL EQUATIONS (p. 33), with subsections Retinal adaptation (p. 33), Center - Surround Stage (p. 35), Boundary System (p. 37)

Table 2 (parameters) is on p. 31. Pages 20-38 contain no bibliography; the reference list is outside this segment.

This part of the paper takes the retina-to-anchoring model from Sections 1 to 2 and tests it against classical lightness data. Section 2.5 sets out the anchoring stage (the BHCAW rule). Section 3 reports simulations: light adaptation, illuminant discounting, lightness contrast, contrast constancy, Craik-O'Brien-Cornsweet, the double-brilliant illusion and the four anchoring effects. Section 4 discusses the retinal mechanism (gated horizontal-cell diffusion), multiple-scale filtering, the boundary stage, gated-blurring filling-in, the V1/V2 placement of anchoring, and the area effect's limits. Appendix A gives the equations for the retinal, center-surround and boundary stages.

## Content by section

2.5 Anchored Lightness (p. 20). Anchoring cells take input from surface filling-in and are renormalised by a feedback signal psi. The BHCAW (Blurred-Highest-Contrast-As-White) rule blurs the filled-in activity, sets the highest blurred value to white through H, and so replaces the classical HLAW rule (Section 1.3, outside this segment). The anchoring equations are cited as A45-A53, which lie beyond p. 38. When the highest-activity area is smaller than the blur kernel, the anchored output looks self-luminous (Figure 3B, outside this segment). Figures 12B-12D (outside this segment) show a 2-D Ganzfeld run.

3.1 Light Adaptation (p. 20). The retina adapts its light sensitivity. Figure 1C (outside this segment) shows a shift of sensitivity with background, cited as emulating Werblin (1971). The model obeys Weber's law over a wide range (Grossberg 1983). Stimuli are in Appendix B, which lies outside this segment. No new equations on p. 20.

3.2 Lightness Constancy and Discounting Illumination Gradients (p. 21). Two light patches with equal reflectance sit on a dark illumination gradient (Figure 13). The anchored lightness discounts the gradient, though the model predicts a small lightness bias toward the more strongly lit patch, which it attributes to the large scale. Cited to Gilchrist et al. (1999, p. 826).

3.3 Lightness Contrast (p. 22). Two identical mid-grey squares on dark and light backgrounds (Figure 14). The model makes the square on the dark background look lighter, through small and medium scale local ratio contrasts.

3.4 Contrast Constancy (p. 22). Evenly and unevenly lit Mondrians (Figure 15). A patch cut from one square and pasted into the other shows that the square surrounded by lighter surfaces looks darker. Under a bottom-right light source, the small and medium scales override the large-scale gradient. Grossberg and Todorovic (1988) is cited as the first single-scale simulation of this effect.

3.5 Craik-O'Brien-Cornsweet (p. 22-23). A luminance cusp inside two divided surfaces (Figure 16). Boundary-gated filling-in of the small-scale contrast signals gives the left half a lighter percept. Boundaries are needed: without them the contrasts spread and cancel. Cited to Cornsweet (1970) and Grossberg and Todorovic (1988).

3.6 Double Brilliant Illusion (p. 23-25). Bressan (2001) reports that a diamond with less surround contrast looks more brilliant. The authors write that no parametric psychophysics exists to pin down the judgment. They model the effect as retinal spatial contrast adaptation (Figure 17, with stimuli A and B from Bressan (2001)). Horizontal-cell gap junctions segregate the diamond in stimulus A, and the segregated large signal suppresses photoreceptor output there (Figure 17E-F). The authors note the adaptation is taken to be retinal, hence monocular, and that dichoptic presentations would test this.

3.7 Anchoring Properties (p. 25-26). The model is said to simulate the four anchoring effects of Gilchrist and colleagues for the first time.
- Articulation: more gray patches widen the lightness range (Figures 4A-4G, outside this segment, and Figure 10). The medium and large kernels fail to suppress when patch size and filter size mismatch.
- Configuration: a Mondrian spreads lightness more than a staircase (Figures 5E-5F, outside this segment). Radially compact layouts give stronger surround inhibition.
- Insulation: a white surround widens a staircase's range (Figures 6D-6E, outside this segment). A black surround changes little, since the grays already receive little background inhibition.
- Area effect: in a two-field Ganzfeld, as the non-highest area passes half the field, its lightness approaches white and the highest area is pushed above white (Figure 7, Figure 8C, outside this segment). Self-luminosity of a small highest-luminance area follows from the BHCAW blur (Figure 3B).

4.1 Retinal Adaptation (p. 26-28). Two mechanisms. (a) At the photoreceptor outer segment, Ca2+-mediated gain control (Koutalos and Yau 1996; Carpenter and Grossberg 1981 for turtle cone data, Baylor et al. 1974). (b) At the inner segment, spatial contrast adaptation through horizontal-cell (HC) gap-junction permeability, which falls as the difference between neighbours' inputs grows (Fahrenfort et al. 1999; Verweij et al. 1996; DeVries and Schwartz 1989, 1992; McMahon 1994; Xin and Bloomfield 2000; Lu et al. 1999; Spray et al. 1979). Figure 18 (p. 27) compares a high-contrast image (A) with no adaptation (B), contrast-adapted sensitivity (C), and the HC gating variants (D-L): gated diffusion (D-F), free diffusion (G-I), no diffusion (J-L). Free diffusion gives a halo; no diffusion compresses signals. Cone-rod switch and pupillary reflex (Mills and Massey 1995; Ribelayga et al. 2002; Dowling 1987) are not simulated; Kamermans et al. (1996) on HC length constant is not needed here.

4.2 Multiple-Scale Filtering (p. 28-29). Multiple receptive-field sizes in retina (Masland 2001; Roska et al. 2000; Werblin 2001), V1 frequency maps (De Valois and De Valois 1988; Edwards et al. 1995; Issa et al. 2000), and large-scale responses in LGN, V1, V2 (Bartlett and Doty 1974; Friedman et al. 2003; Komatsu 2001; Marrocco 1972; Papaioannou and White 1972). The pooling of blob-stream multiple scales is a hypothesis not yet tested directly. Chapman and Gödecke (2002) on ferret ON/OFF segregation. The model differs from Retinex (Jobson et al. 1997a,b; Rahman et al. 1996, 1997) in reconfiguring filter shape through horizontal gating, compared in Hong and Grossberg (2004, Section 3.5).

4.3 Boundary Representation (p. 29). The model omits boundary completion (Field, Hayes and Hess 1993; Grossberg and Mingolla 1985a,b; Grossberg and Raizada 2000; Kellman and Shipley 1991; Raizada and Grossberg 2001; von der Heydt et al. 1984). Completion would explain illusory contours (Gove et al. 1995), 3-D figure-ground (Grossberg 1994; Kelly and Grossberg 2000) and noise suppression (Grossberg et al. 1995; Mingolla et al. 1999). Figure 19 shows noise suppression on a Lena image at 10 dB SNR; the simpler boundary suffices for it, with a smaller gating parameter (eps = 20 in panel D, against the Table 2 value of 100 for non-diffusive propagation).

4.4 Surface Filling-In (p. 29-31). Gated Blurring: filling-in through long-range horizontal connections, predicted in layer 2/3 of V2 and elsewhere (Angelucci et al. 2002; Gilbert and Wiesel 1979; Rockland and Lund 1982; Stettler et al. 2002; Yabuta and Callaway 1998; Grossberg 1999; Grossberg and Mingolla 1985a,b; Grossberg and Raizada 2000; Grossberg and Swaminathan 2004; Raizada and Grossberg 2003). Axo-axonal gating; Kobayashi et al. (2000) norepinephrine suppression in V1. Speed claim: 10 iterations for Figure 16B, against about 10,000 for nearest-neighbour diffusion and 100 for long-range diffusion. Compared with Sepp and Neumann (1999), Fischl and Schwartz (1997), and Grossberg and Todorovic (1988), whose model this generalises.

4.5 Lightness Anchoring (p. 32). Anchoring is placed after filling-in, in V2 or V4, under FACADE theory (Grossberg 1994). MacEvoy and Paradiso (2001) show V1 constancy, which the authors say is not unequivocal evidence that V1 is where anchoring happens (p. 32). Boundary completion in V2 (von der Heydt et al. 1984; Peterhans and von der Heydt 1989) and global integration beyond V1's horizontal reach (Angelucci et al. 2002) are the arguments. Roe and Ts'o (1995) on interstripe and thin-stripe interaction. Hung et al. (2001) show the Craik-O'Brien-Cornsweet effect in V2.

4.6 Area Effect in Natural Images (p. 32). The area effect is limited to two-region Ganzfelds (Gilchrist et al. 1999, p. 802). The authors assume the subject adapts its scales in that display, which suppresses small scales. Anchoring uses no multiple scales. Two Gaussian kernel sizes are used instead, one for two-region images (larger, Figure 7) and one for complex images (smaller). Table 2 gives the values. Kernels were picked to fit Gilchrist et al. (1999). Automatic rescaling is deferred to a later extension (Grossberg 1994, 1997; Kelly and Grossberg 2000).

## Architecture and mechanisms

- Outer segment photoreceptor, gain control z_ij with Ca2+-type feedback (p. 33, A1-A3).
- Inner segment photoreceptor, output S_ij scaled by horizontal-cell feedback H_ij (p. 33-34, A4, A4', A5).
- Horizontal-cell syncytium, gap-junction permeability P_pqij gated by |S_ij - S_pq| (p. 35, A6-A8).
- Center-surround on-center off-surround (ON) and off-center on-surround (OFF) networks, small and medium scale, shunting membrane equations, rectified outputs X+ and X- (p. 35-37, A9-A24). Large scale is the luminance L_ij = S_ij (A24).
- Boundary system: V1-like simple cells with light-dark and dark-light polarity, built from rectified ON and OFF inputs over left and right sub-fields (p. 37-38, A25-A32). Complex cell pools a pair of simple cells (A33).
- Anchoring and filling-in equations are outside this segment (A36-A53, beyond p. 38).

## Equations

Equations are transcribed from the page images. "PDF p." is the PDF page.

| Label | What it defines | Equation (from image) | Variables | PDF p. |
|---|---|---|---|---|
| A1 | Outer-segment potential | s_ij(t) = I_ij · z_ij(t) | I input; z gain term | 33 |
| A2 | Gain-control dynamics | dz_ij/dt = (B_z − z_ij) − z_ij (C_I I_ij + C_Ī Ī) | B_z asymptote; C_I, C_Ī rates; Ī spatial average | 33 |
| A3 | Equilibrium outer-segment response | s_ij = B_z I_ij / (1 + C_I I_ij + C_Ī Ī) | as A2 | 33 |
| A4 | HC-modulated inner-segment output | S_ij = s_ij / [B_h exp(H_ij)·(B_s − s_ij) + 1] | B_h small constant; B_s ≈ B_z/C_I; H_ij HC feedback | 33 |
| A4' | Generalised A4 | S_ij = s_ij / [f(H_ij)·(B_s − s_ij) + 1] | f increasing function | 33 |
| A5 | Sigmoid HC output | H_ij = a_H h_ij² / (b_H² + h_ij²) | a_H, b_H constants; h_ij HC potential | 34 |
| A6 | HC potential with gap junctions | dh_ij/dt = −h_ij + Σ_{(p,q)∈N^H_ij} P_pqij (h_pq − h_ij) + S_ij | N^H neighbourhood | 35 |
| A7 | Gap-junction permeability | P_pqij = −1 / (1 + exp[−(|S_ij − S_pq| − β_p)/λ_p]) + 1 | β_p shift; λ_p steepness | 35 |
| A8 | HC neighbourhood | N^H_ij = {(p,q): sqrt((i−p)²+(j−q)²) ≤ ε_H and (p,q) ≠ (i,j)} | ε_H size | 35 |
| A9 | ON-network membrane equation | dx+_ij/dt = −A x+_ij + (B − x+_ij) C_ij − (x+_ij + D) E_ij | A, B, D constants | 35 |
| A10 | On-centre input | C_ij = (Σ_{N^C_ij} S_pq C_pqij) · W_C / Σ_{N^C} C_pqij | W_C normaliser | 35 |
| A11 | Off-surround input | E_ij = (Σ_{N^E_ij} S_pq E_pqij) · W_E / Σ_{N^E} E_pqij | W_E normaliser | 35 |
| A12 | Excitatory Gaussian on-centre kernel | C_pqij = C exp{−((p−i)²+(q−j)²)/α²} | α centre scale | 36 |
| A13 | Inhibitory Gaussian off-surround kernel | E_pqij = E exp{−((p−i)²+(q−j)²)/β²} | β surround scale | 36 |
| A14 | Centre normaliser | C = W_C / Σ_{(p,q)∈N^C} exp{−(p²+q²)/α²} | | 36 |
| A15 | Surround normaliser | E = W_E / Σ_{(p,q)∈N^E} exp{−(p²+q²)/β²} | | 36 |
| A16 | Image-bounded on-centre neighbourhood | N^C_ij = {(p,q): sqrt((i−p)²+(j−q)²) ≤ ε_C, 0 ≤ p ≤ 199, 0 ≤ q ≤ 199} | ε_C size; 200×200 grid | 36 |
| A17 | Unbounded standard centre neighbourhood | N^C = {(p,q): sqrt((i−p)²+(j−q)²) ≤ ε_C} | | 36 |
| A18 | ON equilibrium | x+_ij = (B C_ij − D E_ij) / (A + C_ij + E_ij) | | 36 |
| A19 | OFF equilibrium | x−_ij = (B C−_ij − D E−_ij) / (A + C−_ij + E−_ij) | | 37 |
| A20 | OFF on-input swap | C−_ij = E_ij | | 37 |
| A21 | OFF off-input swap | E−_ij = C_ij | | 37 |
| A22 | Rectified ON output | X+_ij = [x+_ij]+ | [·]+ rectifier | 37 |
| A23 | Rectified OFF output | X−_ij = [x−_ij]+ | | 37 |
| A24 | Large-scale luminance | L_ij = S_ij | | 37 |
| A25 | Light-dark simple cell response | s^LD_i'j'k = [(L+_i'j'k + R−_i'j'k) − (R+_i'j'k + L−_i'j'k)]+ | L, R sub-fields; k orientation | 37 |
| A26 | Dark-light simple cell response | s^DL_i'j'k = [(R+_i'j'k + L−_i'j'k) − (L+_i'j'k + R−_i'j'k)]+ | | 37 |
| A27 | Left sub-field ON input | L+_i'j'k = (Σ_{N^B} X+_pq m+ G_pqi'j',kL) · W_B / Σ G_pqi'j',k | X+ ON output; G oriented kernel | 38 |
| A28 | Right sub-field ON input | R+_i'j'k = (Σ X+_pq m+ G_pqi'j',kR) · W_B / Σ G | | 38 |
| A29 | Left sub-field OFF input | L−_i'j' = (Σ X−_pq m− G_pqi'j',kL) · W_B / Σ G | | 38 |
| A30 | Right sub-field OFF input | R−_i'j' = (Σ X−_pq m− G_pqi'j',kR) · W_B / Σ G | | 38 |
| A31 | Simple-cell normaliser | W_B = Σ_{N^B} G_pqi'j',k | | 38 |
| A32 | Oriented Gaussian sub-field kernel | G_pqi'j',k,(L or R) = κ exp{−[(p−i')cos(πk/4) + (q−j')sin(πk/4)]²/γ_h² − [−(p−i')sin(πk/4) + (q−j')cos(πk/4) + Shift_(L or R)]²/γ_v²} | κ amplitude; γ_h, γ_v widths; Shift_(L) = −γ_v, Shift_(R) = γ_v; k in {1,2,3,4} | 38 |
| A33 | Complex cell pooling | z_i'j'k = s^LD_i'j'k + s^DL_i'j'k | | 38 |

Note on A25 and A26 on the image: the printed form pairs L+ with R− and R+ with L−. Both are as printed.

Note on A32: the image prints the exponent with a minus sign on the second bracket, and that bracket's Shift term is written with a plus. Both as printed.

## Parameters

Table 2 (p. 31), transcribed in full:

| Name | Symbol | Value |
|---|---|---|
| Upper bound of gain control at photoreceptor | B_z | 500 |
| Small-time scale input contribution rate for gain control | C_I | 200 |
| Large-time scale input contribution rate for gain control | C_Ī | 600 |
| HC feedback constant | B_h | 0.04 |
| Photoreceptor depolarization constant | B_s | (B_z/C_I) |
| Saturation amplitude | a_H | 6 |
| Half-way cut-off | b_H | 0.1 |
| Shift of permeability of HC gap junction | β_p | 0.08 |
| Steepness of permeability of HC gap junction | λ_p | 0.01 |
| Size of connected neighbour for horizontal cell | ε_H | 8 |
| Activation decay | A | 0.5 |
| Depolarization constant | B | 1 |
| Hyperpolarization constant | D | 1 |
| Centre spatial scale for the centre-surround stage | α | 0.2 |
| Surround spatial scales, small, medium | β | 3 (small); 14 (medium) |
| Amplitude of Gaussian kernel | κ | 4 |
| Vertical, horizontal widths of ON, OFF elliptic simple cell receptive fields | γ_v, γ_h | 0.1, 5γ_v |
| Shift of centres of ON, OFF simple cell receptive fields | Shift(L), Shift(R) | −γ_v, γ_v |
| Amplitude of activation function | a_B | 0.7 |
| Half-way cut-off of activation function | b_B | 0.15 |
| Vertical/horizontal width of complex cell gating field | γ_cv, γ_ch | 0.3, 0.7 |
| Small, medium, large scale weight | w_s, w_m, w_l | 0.25, 0.25, 0.5 |
| Baseline bias of multiple-scale input | b_M | 0.01 |
| Spatial constant of the cable of the filling-in unit | σ | 30 (non-diffusive); 11.2 (long-range diffusion) |
| Gating constant | ε | 100 (non-diffusive); 200 (long-range diffusion) |
| Amplitude of conductance | δ | given in A43 (non-diffusive); 0.6 (long-range diffusion) |

That is 26 rows. Text values on these pages, outside Table 2: anchoring Gaussian kernel sizes for the two-region and complex images (Section 4.6, values in Table 2 as stated, no numbers given in text); gating parameter eps = 20 for the noise figure (Figure 19 caption); 200 x 200 grid (A16 and Appendix A intro); Ī = 10² in Figure A1 (Figure A1 caption); h_ij from 0 to 0.5 (A1 panels); Figure A2 Bs = 1.2(B_z/C_I); 10 dB SNR for Figure 19 input; the text says gray surfaces are illuminated "30 times more than the background" in the insulation discussion (p. 26), a ratio in the text only, not a parameter.

## Figures and tables

- Figure 13 (p. 21): Discounting an illuminant. Two light patches on a dark gradient. Simulation, with a 1-D anchored profile.
- Figure 14 (p. 21): Simultaneous contrast. Identical squares on two backgrounds. Simulation.
- Figure 15 (p. 22): Evenly and unevenly lit Mondrians, cut-and-paste comparison. Simulation.
- Figure 16 (p. 23): Craik-O'Brien-Cornsweet stimulus, anchored lightness, boundary and small-scale contrast. Simulation.
- Figure 17 (p. 24): Double Brilliant stimuli A and B (from Bressan 2001, data source for the stimuli, not a model result), luminance profile, anchored lightness, HC activities, light-adapted output. Simulation, with A and B as inputs.
- Figure 18 (p. 27): Gated-diffusion retinal adaptation on a natural image. Sensitivity curves (schematic, B and C), then simulation across three HC coupling regimes. Simulation.
- Figure 19 (p. 30): Lena image with Gaussian noise at 10 dB SNR. Boundary and lightness outputs at two gating parameters. Simulation.
- Table 2 (p. 31): Parameter table. Transcribed above.
- Figure A1 (p. 34): Shift property of spatial contrast adaptation, four panels (A-D) on log(I_ij) vs S_ij, with the variants of A4, A5 and A4'. Simulation of the model equations.
- Figure A2 (p. 34): Ten-Mondrian Articulation with B_s = (B_z/C_I) and B_s = 1.2(B_z/C_I). Log perceived reflectance vs log target luminance. Simulation.
- Figure A3 is cited on p. 37 (A3A, A3B, A3C geometry) but is not printed in this segment.

## Simulations

- Section 3.2, Figure 13: stimulus is two light patches on a dark illumination gradient, input = reflectance x gradient. Reported: anchored lightness discounts the gradient, with a small bias toward the more lit patch.
- Section 3.3, Figure 14: two identical grey squares on dark and light backgrounds. Reported: the square on the dark background looks lighter.
- Section 3.4, Figure 15: evenly and unevenly lit Mondrian with a light source at bottom right. Reported: upper-left square looks lighter in both conditions (contrast constancy).
- Section 3.5, Figure 16: uniform background with a luminance cusp in two divided surfaces; 10 iterations of non-diffusive filling-in. Reported: left half looks lighter; boundaries required.
- Section 3.6, Figure 17: Bressan (2001) diamonds, luminance profile input. Reported: the diamond in B is more lightened than in A, via HC gap-junction gating (E-F). The authors state that no parametric psychophysical data exist to pin down the judgment (p. 23).
- Section 4.1, Figure 18: natural scene with a sky-to-tree high-contrast edge; three HC coupling variants (gated, free, none). Reported: gated diffusion gives a rescaled output with no halo; free diffusion gives a halo; none gives compression.
- Section 4.3, Figure 19: Lena with Gaussian noise at 10 dB SNR; boundary (B), output at Table 2 gating (C), output at eps = 20 (D). Reported: the smaller gating parameter suppresses noise; the default does not.
- Appendix A, Figure A1: spatial-contrast shift property with (A) full A4 and A5, (B) H = h, (C) no (B_s − s) term, (D) f(H) = H. Reported: only A shows the smooth accelerate-then-decelerate shift; B shows no deceleration; C shows compression; D lacks smooth acceleration.
- Appendix A, Figure A2: Articulation simulation with B_s = (B_z/C_I) and 1.2(B_z/C_I). Reported: a 20% deviation shows a little compression; the articulation effect stays.

## Claims, predictions, limits

- BHCAW blurring predicts that a small highest-luminance area looks self-luminous and that a large one approaches white (Section 2.5, 3.7 Area effect). Figure 8 (outside this segment) is said to fit the data closely.
- Gated Blurring predicts that filling-in is boundary-gated through long-range V2 layer 2/3 connections, at least 1000 times faster than previous nearest-neighbour diffusion models (p. 30) (Section 4.4). Speed comparison is stated from simulations, not measured against neural data.
- The authors say dichoptic presentation of different stimulus parts may yield different lightness effects of the double-brilliant illusion (Section 3.6), because they place the contrast adaptation in the monocular retina.
- Limits stated by the authors: no boundary completion (4.3); no cone-rod switch or pupillary reflex (4.1); no chromatic stages (not in these pages); the area effect is limited to two-region Ganzfelds (4.6), and kernel sizes are picked to fit Gilchrist et al. (1999), not derived; anchoring has no multiple scales (4.6); the anchoring stage's V1 vs V2 placement is argued, not demonstrated (4.5).
- Noise suppression works only with a smaller gating parameter (Figure 19, Section 4.3).
- The model is said to be sensitive to Bs being at least Bz/CI (A4 text, p. 33): compression if larger, expansion if smaller.

## Relations

- Builds on: Retinex, multiscale evolution (Jobson et al. 1997a,b; Rahman et al. 1996, 1997), compared in 4.2.
- Extends: Grossberg and Todorovic (1988) boundary-gated diffusive filling-in, generalised in 4.4; Sepp and Neumann (1999) long-range filling-in, contrasted in 4.4; Fischl and Schwartz (1997), contrasted in 4.4.
- Contrasts with: Hong and Grossberg (2004, Section 3.5) on Retinex comparison; Carpenter and Grossberg (1981) and Baylor et al. (1974a,b), used for turtle cone gain control (4.1).
- Anchoring rule replaces: classical HLAW rule (Section 1.3, outside this segment; the text says BHCAW "overcomes problems" of HLAW).
- Data sources used as targets: Gilchrist et al. (1999) for the anchoring effects and the area rule; Bressan (2001) for the double-brilliant stimuli; Werblin (1971) for light adaptation; Cornsweet (1970) for the COC effect; Hung et al. (2001) for COC in V2.

## Forward and backward references

- BHCAW anchoring rule and HLAW: defined in Section 1.3, outside this segment (not located in full_text by search, which returned only the Section 2.5 reference).
- Table 1 (anatomy and equations map): earlier in the paper, cited in the Section 4 introduction (p. 26) and in Appendix A (pp. 36 and 38, ε_C and ε_B; ε_F and ε_A are cited beyond p. 38); located in full_text as the mapping table listing A1-A3, A4-A5, A6-A8, A9-A24, A25-A32, A33-A35, A36-A44, A45-A53.
- Appendix A equations A34-A53 (filling-in and anchoring, A36-A53) are beyond p. 38, in segment 3. A43 is referenced in Table 2 (δ) and is in segment 3.
- Appendix B (stimuli for light adaptation, cited in 3.1) is outside this segment.
- Figures 1-12 cited in this segment (1A-1E, 2G, 2I-2L, 3A-3B, 4A-4G, 5E-5F, 6D-6E, 7, 8B-8C, 9, 10, 11, 12A-12D) are earlier in the paper, outside this segment.
- Later parts depend on this segment: the anchoring equations (A45-A53) rely on the BHCAW rule from 2.5. The filling-in equations (A36-A44) rely on A25-A33 boundary signals and on the gating constant in Table 2.

## Page log

page_view: p. 20 — Section 2.5 text, Section 3 start, Section 3.1 text, page number 20
page_view: p. 21 — Section 3.2 text; Figures 13 and 14 (stimulus and anchored lightness panels, captions)
page_view: p. 22 — Section 3.3 and 3.4 text; Figure 15 (four-panel Mondrian stimulus and anchored lightness, caption)
page_view: p. 23 — Section 3.5 text; Figure 16 (four panels: stimulus, anchored lightness, boundary, small-scale contrast, caption); Section 3.6 start
page_view: p. 24 — Figure 17 (five panels, caption); Section 3.6 continuation
page_view: p. 25 — Section 3.6 end; Section 3.7 with four anchoring effects (Articulation, Configuration, Insulation start)
page_view: p. 26 — Section 3.7 Insulation and Area effect; Section 4 start; Section 4.1 start
page_view: p. 27 — Figure 18 (12 panels A-L, caption)
page_view: p. 28 — Section 4.1 end; Section 4.2 start
page_view: p. 29 — Section 4.2 end; Section 4.3; Section 4.4 start
page_view: p. 30 — Figure 19 (four panels A-D, caption); Section 4.4 end
page_view: p. 31 — Table 2 (full parameter table, 26 rows)
page_view: p. 32 — Section 4.5 and 4.6 text
page_view: p. 33 — Appendix A heading; Retinal adaptation, equations A1-A4, A4' (image render at 200 dpi)
page_view: p. 34 — Figure A1 (four panels, caption); Figure A2 (two curves, caption); A5 (200 dpi)
page_view: p. 35 — A6-A8 (HC gap junction); Centre-Surround Stage A9-A11 (200 dpi)
page_view: p. 36 — A12-A18 (kernels, normalisers, ON equilibrium, 200 dpi)
page_view: p. 37 — A19-A26 (OFF equilibrium, rectifiers, luminance, simple-cell response, 200 dpi); Boundary System text
page_view: p. 38 — A27-A33 (sub-field inputs, normaliser, oriented kernel, complex cell, 200 dpi)

Bibliography: none on pp. 20-38. The reference list is outside this segment.

## Segment check

Counted: 33 numbered equations (A1 to A33) plus the generalised A4' on pp. 33-38, so 34 equation rows, all present. Table 2 on p. 31 has 26 rows, all present. Printed figures on pp. 20-38: Figures 13 to 19 and A1, A2, all present; Figure A3 is cited but not printed. Printed section headings 2.5 to 4.6 and Appendix A with its three subsections are all present.

Checked against the page images (rendered at 200 dpi): pp. 31, 34, 35, 36, 37, 38. Equation rows A5 to A33 (29 rows) and all 26 Table 2 rows agree with the page, including the A7 sign pattern, the A25 and A26 pairings, the A32 Shift term and the Table 2 values. Figure A1 and A2 descriptions agree with their captions. Figures 13 to 19 were checked against the text layer captions, not re-viewed as images.

Added: nothing. Corrected: nothing.

Page log: lines present for every page 20 to 38. Pages 31, 34, 35, 36, 37 and 38 were re-viewed in this check; the remaining page views in the log were not repeated.
