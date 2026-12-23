# GrossbergWilliamson-TR-2000, segment 3 of 3: PDF pp. 41-60

## Scope

PDF pages 41-60 (printed pages 37-48 and the References, printed 49 onward). Section headings as printed: Discussion (continued, PDF 41-42, printed 37-38); APPENDIX, Model Equations (PDF 42-52, printed 38-48), with subsections Retina (p. 38), Lateral Geniculate Nucleus (p. 38), Cortical Simple Cells (p. 40), Layer 6 Cells (p. 41), Layer 4 Inhibitory Interneurons (p. 42), Layer 2/3 Complex Cells and Long-Range Horizontal Connections (p. 42), Layer 2/3 Disynaptic Inhibitory Interneurons (p. 43), Parameters for Equations (3)-(28) (p. 43), Development of Layer 2/3 Excitatory Horizontal Axons (p. 43), Learning of Layer 2/3 Excitatory Horizontal Synaptic Weights (p. 45), Development of Layer 2/3 Disynaptic Inhibitory Connections (p. 45), Development of Layer 4 Inhibitory Connections (p. 47), Parameters for the Developmental Equations (37)-(36) as printed (p. 47), Training Procedure (p. 48); REFERENCES (PDF 53-60, printed 49 onward).

This part finishes the Discussion and gives the full equations of the model: a retina, an LGN with contrast gain control, a layer 6 feedback stage, layer 4 simple cells and interneurons, layer 2/3 complex cells with long-range horizontal excitation and disynaptic inhibition, and the equations that grow and learn those horizontal and inhibitory connections. The Discussion (PDF 41-42) lists predictions and argues against the No Strong Loops hypothesis of Crick and Koch (1998). The Appendix is the reference for every equation and parameter in the model. Training uses random-noise and rectangle images, then the model is run for about 50,000 images.

## Content by section

**Discussion, continued (PDF 41-42, printed 37-38).** Grouping is represented by connected regions of above-threshold layer 2/3 firing, so a high-contrast item can group while its net response is suppressed (Polat et al., 1998; Grossberg and Raizada, 2000). Models that represent grouping only by lateral facilitation (Stemmler et al., 1995; Somers et al., 1998) are said to force the conclusion that high-contrast items never group (Elder and Zucker, 1998). Li (1998) is compared: the layer 6 surround gives boundary contrast enhancement and line-end illusory-contour support that Li's single-layer model lacks. Predictions are listed for V1-LGN feedback in the critical period, V2 long-range grouping inhibiting layer 4 simple cells, and layer 4 simple cells being unable to fire supraliminally on the LGN-to-6-to-4 pathway alone. Crick and Koch (1998) argue that strong excitatory loops would cause oscillations; the authors cite stability theorems (Grossberg 1969, 1973, 1978b, 1978c, 1980a; Ellias and Grossberg 1975; Grossberg and Levine 1975; Cohen and Grossberg 1983; Hopfield 1984) and propose that modulatory circuits stabilise development and learning. The last paragraph proposes that similar laminar circuits might serve auditory and language areas (Schmidt et al., 1997b).

**Retina (p. 38).** ON and OFF retinal activities are defined by on-center off-surround and off-center on-surround Gaussian kernels; equilibrium values are given (eqs 3-5). The text says the differential equations were solved at equilibrium for constant input, which the authors state does not change the results.

**Lateral Geniculate Nucleus (p. 38-40).** ON and OFF LGN cells obey membrane equations (eqs 6-7) with contrast gain control (Grossberg 1982, 1983; Sillito et al., 1994; Gove, Grossberg and Mingolla, 1995; Przybyszewski et al., 1998). Layer 6 gives top-down on-center off-surround feedback (eqs 8-9), which selects LGN cells that have activated cortex and strengthens line-end responses.

**Cortical Simple Cells (p. 40-41).** Simple cells pair ON and OFF inputs from two Gaussian receptive fields offset left and right (eqs 10-15). Only vertical and horizontal orientations are simulated. Layer 4 pools opposite-polarity simple cells to save run time, a simplification the authors justify by Alonso and Martinez (1998) (eqs 16-19). A sparse-sampling correction term is added (eq 17). Layer 4 excitatory activity is given by eq (20), with its equilibrium form (21).

**Layer 6 Cells (p. 41-42).** Layer 6 receives oriented LGN input and layer 2/3 feedback through a threshold function (eqs 22-24), citing Ringach et al. (1999) for a polarity-independent component.

**Layer 4 Inhibitory Interneurons (p. 42).** Interneuron activity is driven by layer 6 with a quadratic on-center term (eq 25). The authors compare this to Stemmler et al. (1995) and Somers et al. (1998).

**Layer 2/3 Complex Cells and Long-Range Horizontal Connections (p. 42-43).** Pyramidal cells receive layer 4 input, long-range horizontal excitation from other layer 2/3 cells, and disynaptic inhibition (eq 26). Horizontal strength is the product of axonal growth U and synaptic weight V (eq 27). The text cites Hirsch and Gilbert (1991, Fig. 3) for the threshold-like nonlinearity.

**Layer 2/3 Disynaptic Inhibitory Interneurons (p. 43).** Interneurons are driven by horizontal excitation and inhibited by their own pool, which normalises their output (eq 28).

**Development of Layer 2/3 Excitatory Horizontal Axons (p. 43-44).** Axonal growth U is set by a competition equation with a total growth budget and a morphogenetic gradient that depends on distance (eqs 29-31). Growth is restricted to a circular window (eq 32). Simulated horizontal connections grew to about 9 iso-orientation columns (Fig. 5 cited).

**Learning of Layer 2/3 Excitatory Horizontal Synaptic Weights (p. 45).** An instar rule (Grossberg 1976a, 1980b; Kohonen 1989) learns V once the axon reaches its target (eqs 33-34). Disynaptic inhibition is said to prevent learning of irrelevant connections (Hess and Donoghue, 1994). The text (p. 46) gives a two-cell example (A active 90 percent, B 10 percent) to argue for instar over outstar on excitatory weights.

**Development of Layer 2/3 Disynaptic Inhibitory Connections (p. 45-46).** Inhibitory weights T+ and T- develop by outstar learning (eqs 35-36), citing Grossberg (1968, 1980b). The authors state that outstar keeps inhibition balanced with excitation, and that anisotropy in these kernels is used to simulate Grossberg and Raizada (2000).

**Development of Layer 4 Inhibitory Connections (p. 47).** Layer 4 inhibitory weights W- and W+ learn by a two-sided outstar rule (eqs 37-38) and are averaged over position (eq 40). The text compares the rule to Singer (1983) and Kalarickal and Marshall (1999).

**Parameters for Equations (3)-(28) (p. 43).** Given in Parameters below.

**Parameters for the Developmental Equations (37)-(36) as printed (p. 47).** Given in Parameters below.

**Training Procedure (p. 48).** Two phases are modelled, as in vivo. First, 20,000 unstructured images (Gaussian-filtered uniform noise, sigma 0.5) are presented, then 30,000 structured images of 7 random rectangles with contrast in [0, 2]. Each image is integrated (4th-order Runge-Kutta) until the mean absolute change of layer 2/3 activity falls below 0.002, about 20 iterations. Then one step of the developmental equations runs. Weights stabilise after about 10,000 unstructured images and again after about 15,000 structured images.

**References (PDF 53-60, printed 49-).** Bibliography, full list. Page 53 is the start of the list.

## Architecture and mechanisms

- Retina: ON and OFF centre-surround cells with Gaussian kernels, p. 38.
- LGN ON and OFF cells: membrane equations with on-center off-surround contrast gain control, p. 38-39.
- Layer 6 cells: oriented input C from LGN and thresholded feedback F(z) from layer 2/3 pyramidal cells; equation (22) gives the activity, eq (23) the threshold, p. 41-42. The layer 6 on-center off-surround (A, B; eqs 8-9) feeds back onto LGN cells, p. 40.
- Layer 4 simple cells: ON/OFF pooled in layer 4, with excitatory input from LGN (C), layer 6 (x), and off-surround from layer 4 inhibitory interneurons (W+ m), p. 40-41.
- Layer 4 inhibitory interneurons: input from layer 6 via a quadratic term, mutual inhibition through W-, p. 42.
- Layer 2/3 pyramidal cells: layer 4 excitation, long-range horizontal excitation H, disynaptic inhibition T+ s, p. 42-43.
- Layer 2/3 disynaptic interneurons: excited by horizontal input, inhibited by T- within their pool, p. 43.
- Mechanisms of development: competitive axonal growth U (eq 29) with a distance-dependent gradient (eq 31), instar learning of V (eq 33), outstar learning of T+ and T- (eqs 35-36) and of W+ and W- (eqs 37-38).

## Equations

Equations 3 to 40 are on PDF 42-51. Eq. 29 begins on PDF 47 and carries its label on PDF 48. Pages 41, 43 and 52 have no numbered equations. Page 52 has none and PDF 43 is Figure 14.

| Label | Defines | Equation as printed (transcribed from image) | Variables | PDF p. |
|---|---|---|---|---|
| (3) | ON retinal activity, equilibrium | u+_ij = I_ij - sum_pq G_pq(i,j,sigma1) I_pq | u, I, G, sigma1 | 42 |
| (4) | OFF retinal activity, equilibrium | u-_ij = -I_ij + sum_pq G_pq(i,j,sigma1) I_pq | u, I, G | 42 |
| (5) | 2-D Gaussian kernel | G_pq(i,j,sigma) = 1/(2 pi sigma^2) exp{-(1/(2 sigma^2))[(p-i)^2 + (q-j)^2]} | G, sigma | 42 |
| (6) | ON LGN membrane eq | (1/delta_C) d v+_ij/dt = -v+ + (1-v+)[u+]+(1+A_ij) - (v+ + 1) B_ij | v, A, B, delta_C | 42 |
| (7) | OFF LGN membrane eq | (1/delta_C) d v-_ij/dt = -v- + (1-v-)[u-]+(1+A_ij) - (v- + 1) B_ij | v, A, B | 42 |
| (8) | Layer 6 on-center feedback | A_ij = C1 sum_r x_ijr | A, x, C1 | 44 |
| (9) | Layer 6 off-surround feedback | B_ij = C2 sum_pqr G_pq(i,j,sigma1) x_pqr | B, C2 | 44 |
| (10) | Simple cell ON/OFF input R | R^{+-}_ijk = sum_pq [v^{+-}_pq]+ G_pq(i + sigma2 sin th, j - sigma2 cos th, sigma2) | R, th, sigma2 | 44 |
| (11) | Simple cell L input | L^{+-}_ijk = sum_pq [v^{+-}_pq]+ G_pq(i - sigma2 sin th, j + sigma2 cos th, sigma2) | L | 44 |
| (12) | Summed input S^R | S^R_ijk = R^+_ijk + L^-_ijk | S | 44 |
| (13) | Summed input S^L | S^L_ijk = R^-_ijk + L^+_ijk | S | 44 |
| (14) | Competition term | gamma [S^R_ijk - S^L_ijk]+ | gamma | 44 |
| (15) | Competition term | gamma [S^L_ijk - S^R_ijk]+ | gamma | 44 |
| (16) | Pooled layer 4 simple cell output | C_ijk = gamma[S^R - S^L]+ + gamma[S^L - S^R]+ | C | 45 |
| (17) | Pooled output with sparse correction | C_ijk = gamma[S^R - S^L]+ + gamma[S^L - S^R]+ - omega[S+ - S-]+ - omega[S- - S+]+ | omega | 45 |
| (18) | Sum of ON inputs | S+_ijk = R+_ijk + L+_ijk | S+ | 45 |
| (19) | Sum of OFF inputs | S-_ijk = R-_ijk + L-_ijk | S- | 45 |
| (20) | Layer 4 excitatory cell | (1/delta_C) d y_ijk/dt = -y + (1-y)[C + eta x_ijk] - (y + 1) sum_pqr W+_pqrijk m_pqr | y, C, x, m, W+ | 45 |
| (21) | Equilibrium of (20) | y_ijk = [C + eta x - sum W+ m] / [1 + C + eta x + sum W+ m] | y | 45 |
| (22) | Layer 6 cell | (1/delta_C) d x_ijk/dt = -x + (1-x)[alpha C + phi F(z_ijk, Gamma)] | x, z, alpha, phi | 46 |
| (23) | Feedback threshold | F(z, Gamma) = z if z > Gamma; 0 otherwise | F, Gamma | 46 |
| (24) | Equilibrium of (22) | x = [alpha C + phi F] / [1 + alpha C + phi F] | x | 46 |
| (25) | Layer 4 inhibitory interneuron | (1/delta_C) d m_ijk/dt = -m + eta^2 x^2_ijk - m sum W-_pqrijk m_pqr | m, x, W- | 46 |
| (26) | Layer 2/3 pyramidal cell | (1/delta_C) d z_ijk/dt = -z + (1-z)(lambda[y]+ + [sum_pqr H_pqrijk F(z_pqr,Gamma) - sum_r T+_rk s_ijr]+) | z, y, H, T+, s, lambda | 46 |
| (27) | Horizontal strength | H_pqrijk = U_pqrijk V_pqrijk | H, U, V | 47 |
| (28) | Layer 2/3 disynaptic interneuron | (1/delta_C) d s_ijk/dt = -s + sum_pqr H F(z_pqr,Gamma) - s_ijk sum_r T-_rk s_ijr | s, T- | 47 |
| (29) | Axonal growth (label on PDF 48) | (1/delta_A) d U_pqrijk/dt = F(z_pqr,Gamma)[(U_total - sum_IJK U_pqrIJK) z_ijk A(E_pqrijk) - psi U_pqrijk sum_{IJK != ijk} z_IJK A(E_pqrIJK)] | U, U_total, psi, delta_A | 47-48 |
| (30) | Growth-cone distance | E_pqrijk = [D_pqij - kappa U_pqrijk]+ | E, D, kappa | 48 |
| (31) | Morphogenetic gradient | A(E) = beta / (beta + E) | A, beta | 48 |
| (32) | Growth window | D_pqij < H_range / 2 | H_range | 48 |
| (33) | Instar learning of V | (1/delta_V) d V_pqrijk/dt = z_ijk [B(E_pqrijk) F(z_pqr,Gamma) U_pqrijk - V_pqrijk] | V, B, delta_V | 49 |
| (34) | Learning gate | B(E) = 1 if |1 - A(E)| < epsilon; 0 otherwise | B, epsilon | 49 |
| (35) | Outstar learning of T+ | (1/delta_W) d T+_rijk/dt = s_ijr [tau sum_pqR H_pqRijk F(z_pqR,Gamma) - T+_rijk] | T+, tau | 50 |
| (36) | Outstar learning of T- | (1/delta_W) d T-_rijk/dt = s_ijr [s_ijk - T-_rijk] | T- | 50 |
| (37) | Outstar learning of W- | (1/delta_W) d W-_pqrijk/dt = m_pqr (m_ijk - W-_pqrijk) | W- | 51 |
| (38) | Outstar learning of W+ | (1/delta_W) d W+_pqrijk/dt = m_pqr (C3 y_ijk - W+_pqrijk) | W+, C3 | 51 |
| (39) | Learning window | D_pqij = sqrt((p-i)^2 + (q-j)^2) < W_range / 2 | W_range | 51 |
| (40) | Spatial averaging of kernels | W^{+-}_pqrijk = (1/N^2) sum_PQIJ delta[(p-i),(P-I)] delta[(q-j),(Q-J)] W^{+-}_PQrIJk | N | 51 |

The PDF page column gives the page on which each label appears. Equations (8) to (15) are on PDF 44; (16) to (21) on PDF 45.

## Parameters

Parameters for Equations (3)-(28), PDF 47 (printed 43):

| Symbol | Value | Used in |
|---|---|---|
| sigma1 | 1.0 | Gaussian kernel, eqs 3-5, 9 |
| gamma | 10.0 | eqs 14-17 |
| omega | 6.0 | eq 17 |
| Gamma | 0.1 | threshold, eqs 23, 26, 29 |
| C1 | 1.5 | eq 8 |
| C2 | 0.075 | eq 9 |
| sigma2 | 0.5 | eqs 10-11 |
| delta_C | 0.25 | time constant, eqs 6, 7, 20, 22, 25, 26, 28 |
| alpha | 0.5 | eqs 22, 24 |
| phi | 2.0 | eqs 22, 24 |
| eta | 2.0 | eqs 20, 21, 25 |
| lambda | 1.25 | eq 26 |

Parameters for the Developmental Equations (37)-(36) as printed, PDF 51 (printed 47):

| Symbol | Value | Used in |
|---|---|---|
| delta_W | 1.0 | eqs 35-38 |
| C3 | 6.0 | eq 38 |
| W_range | 7 | eqs 39-40 |
| delta_A | 0.25 | eq 29 |
| U_total | 44.0 | eq 29 |
| psi | 0.01 | eq 29 |
| kappa | 6.0 | eq 30 |
| beta | 8.0 | eq 31 |
| H_range | 11 | eq 32 |
| delta_V | 0.5 | eq 33 |
| epsilon | 0.01 | eq 34 |
| tau | 1.5 | eq 35 |

Training values, PDF 52 (printed 48), in the text not the tables:

| Symbol | Value | Used in |
|---|---|---|
| sigma (noise filter) | 0.5 | unstructured-vision Gaussian filter |
| Contrast of rectangles | uniform in [0, 2] | structured images |
| Rectangles per image | 7 | structured images |
| Stop probability per iteration | 0.1 | rectangle size growth |
| Equilibrium threshold | 0.002 | mean absolute change of layer 2/3 activity |
| Unstructured images | 20,000 | first training phase |
| Structured images | 30,000 | second training phase |
| N | 30 | number of cells per layer during training (eq 40) |

Parameters total 24 in tables plus 8 training values: 32 in all.

## Figures and tables

- Figure 14, PDF 43 (printed 39): spatial kernels (a) to (j) for the model. Kernels (a) and (b) are prespecified; (c) to (f) are after unstructured training; (g) to (j) after structured training. Kernel panels show weight sizes for Gaussian off-surround, vertical simple-cell filter, layer 4 surround W+, layer 2/3 axonal U and synaptic V, and disynaptic T+. This is a simulation output, not data.
- No other figure or table is on PDF 41-60.

## Simulations

Developmental simulation, PDF 48-52 (printed 44-48). Protocol: the model is trained with 20,000 unstructured images then 30,000 structured images, each integrated to equilibrium with weights fixed, then one step of developmental equations (37)-(38) and (29)-(36). Inputs: the random-noise and rectangle images above. Parameter changes: none stated for this run. Reported results: kernels develop as in Fig. 14; horizontal connections grow to about 9 iso-orientation columns; the learning equations stabilise near 10,000 unstructured images and again near 15,000 structured images. Each simulation took 11 days on an SGI workstation (PDF 45, printed 41). The authors say the sparse-sampling and pooling simplifications should not influence the cortical development or adult grouping results (PDF 45).

## Claims, predictions, limits

- Claim: grouping is a representation distinct from visible contrast in layer 2/3, and high-contrast items group with each other (PDF 41).
- Claim: the layer 6 surround gives boundary contrast enhancement and line-end illusory contour support that Li (1998) lacks (PDF 41).
- Prediction: V1-LGN top-down feedback helps stabilise disparity tuning in the visual critical period (PDF 41).
- Prediction: V2 long-range horizontal grouping in layer 2/3 inhibits vertically oriented simple cells at the midpoint of the grouping in layer 4 of V1 (PDF 41).
- Prediction: layer 4 simple cells cannot be activated supraliminally if only the LGN-to-6-to-4 pathway is active (PDF 41).
- Claim: strong excitatory feedback need not oscillate; modulatory circuits stabilise development and learning (PDF 41-42).
- Limit stated by authors: simulations are sparse, one orientation pair (vertical and horizontal), rectangle images, and one run took 11 days (PDF 45). The authors say later work will use more orientations and real images (PDF 52).
- Limit stated: the sparse-sampling correction term (eq 17) corrects artifacts of the sparse cell density, and the authors say these extra terms can be eliminated in future simulations when faster computers are available (PDF 45).

## Relations

Builds on or cites as printed: Grossberg 1968, 1969, 1973, 1976a, 1976b, 1978b, 1978c, 1980a, 1980b, 1982, 1983, 1999; Grossberg and Somers 1991; Grossberg and Grunewald 1997; Grossberg and Raizada 2000; Grossberg and Levine 1975; Ellias and Grossberg 1975; Cohen and Grossberg 1983; Hopfield 1984 (stability); Kohonen 1989 (self-organising maps); Hess and Donoghue 1994; Kalarickal and Marshall 1999; Singer 1983 (learning rules); Gove, Grossberg and Mingolla 1995 (LGN feedback); Alonso and Martinez 1998 (layer 4 pooling); Ringach et al. 1999 (layer 6 polarity); Hirsch and Gilbert 1991 (layer 2/3 nonlinearity).

Contrasted with: Stemmler et al. 1995 and Somers et al. 1998 (lateral facilitation only, in the Discussion; the layer 4 quadratic term is said to play a role like their high thresholds, p. 42); Li 1998 (single-layer bipole grouping); Crick and Koch 1998 (No Strong Loops hypothesis); Elder and Zucker 1998.

Supporting: Polat et al. 1998; Hess, Dakin and Field 1998; Ito, Westheimer and Gilbert 1998; Schmidt et al. 1997b; Peterhans and von der Heydt 1991.

## Forward and backward references

- The symbols z, x, y, m, s, U, V, W, T, H, F, Gamma, A, B, E and D defined in the Discussion and simple-cell sections (PDF 40-42) are used here. The definitions of G, v, u and I are on PDF 42 (eqs 3-5), inside this segment.
- The main text (PDF 1-40) defines the layer 2/3 and layer 6 roles and the figure 1 circuit; I did not check `full_text` for those definitions.
- Later parts depend on this section for the equations, parameters, and kernel development; the figure in later pages (Fig. 2 training images, Fig. 5 horizontal growth) is referenced here but not on these pages.

## Page log

page_view: p. 41 (PDF) — printed 37, end of the Discussion: grouping, Li (1998), predictions, No Strong Loops hypothesis; no equations.
page_view: p. 42 — printed 38, Appendix start: Retina and LGN, equations (3)-(7).
page_view: p. 43 — printed 39, Figure 14 (spatial kernels a to j) with caption.
page_view: p. 44 — printed 40, LGN feedback (8)-(9), simple cells (10)-(15).
page_view: p. 45 — printed 41, pooled layer 4 (16)-(19), layer 4 excitatory cell (20)-(21), layer 6 start.
page_view: p. 46 — printed 42, layer 6 (22)-(24), layer 4 inhibitory interneurons (25), layer 2/3 (26).
page_view: p. 47 — printed 43, (27)-(28), parameter table for (3)-(28), axonal growth (29) begins.
page_view: p. 48 — printed 44, (29) label, (30)-(32).
page_view: p. 49 — printed 45, development text and instar learning (33)-(34), disynaptic inhibition text.
page_view: p. 50 — printed 46, outstar learning (35)-(36).
page_view: p. 51 — printed 47, layer 4 inhibitory learning (37)-(38), (39)-(40), developmental parameters.
page_view: p. 52 — printed 48, training procedure; text only, no equations.
page_view: p. 53 — bibliography, REFERENCES start (Ahmed to Chino).
page_view: p. 54 — bibliography (Cohen to Grieve 1991b).
page_view: p. 55 — bibliography (Grieve 1995 to Grossberg, Mingolla and Ross 1997).
page_view: p. 56 — bibliography (Grossberg and Olson 1994 to Kanizsa 1979).
page_view: p. 57 — bibliography (Kanizsa 1985 to McGuire 1991).
page_view: p. 58 — bibliography (Merzenich 1988 to Ramachandran 1976).
page_view: p. 59 — bibliography (Redies 1986 to Swindale 1980).
page_view: p. 60 — bibliography (Swindale 1982 to Zohary 1994).

Bibliography pages: 53 to 60. All of these are reference lists with no content of the model.

## Segment check

Counted: numbered equations on PDF 41-60 are (3) to (40), 38 labels, on PDF 42 (3-7), 44 (8-15), 45 (16-21), 46 (22-26), 47 (27-28), 48 (29-32), 49 (33-34), 50 (35-36), 51 (37-40). All 38 have rows. Parameter tables: 12 values for (3)-(28) on PDF 47 and 12 for (37)-(40) on PDF 51. Figures: Figure 14 on PDF 43 only. Printed headings: all present.

Checked against the page images: all 38 equation rows (every term, sign and summation range), all 24 table values, and the Figure 14 caption and panel assignments.

Added: nothing. No equation, table, figure or heading is missing.

Corrected:
- Simulations: "11 days ... (PDF 43, printed 39)" to "(PDF 45, printed 41)". The sentence is on PDF 45.
- Limits: "one run took 11 days (PDF 43, 48)" to "(PDF 45)".
- Limits: sparse-sampling correction term "(PDF 44)" to "(PDF 45)". The text is on PDF 45.
- Architecture, layer 6: "top-down on-center off-surround from layer 2/3 complex cells (feedback A, B), p. 39" to "oriented input C from LGN and thresholded feedback F(z) from layer 2/3 pyramidal cells; equation (22) gives the activity, eq (23) the threshold, p. 41-42. The layer 6 on-center off-surround (A, B; eqs 8-9) feeds back onto LGN cells, p. 40." A and B are layer 6 feedback to the LGN, not feedback to layer 6 from layer 2/3.

Not checked: the training-values table on PDF 52 (printed 48) was read from the text layer only, not the image.
