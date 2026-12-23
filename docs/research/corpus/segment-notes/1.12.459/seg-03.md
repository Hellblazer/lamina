# Segment 3 of 4: PDF pages 35 to 51 (printed pp. 30 to 46) of 1.12.459

Scope. PDF pages 35 to 51, covering printed pp. 30 to 46 of the Grossberg and Williamson technical report (1998). Pages 35 to 39 (printed 30 to 34) were rendered at 200 dpi and read as images; pages 40 to 51 (printed 35 to 46) were rendered at 130 dpi and read as images. Section headings as printed, with PDF pages:

- Equations (29) to (31) continuation paragraph, growth window (PDF 35, printed 30).
- Learning of Layer 2/3 Excitatory Horizontal Synaptic Weights (PDF 36, printed 31).
- Development of Layer 2/3 Disynaptic Inhibitory Connections (PDF 36 to 37, printed 31 to 32).
- Development of Layer 4 Inhibitory Connections (PDF 37 to 38, printed 32 to 33).
- Parameters for the Developmental Equations (37)-(36) (PDF 39, printed 34).
- Training Procedure (PDF 39 to 40, printed 34 to 35).
- REFERENCES (PDF 41 to 48, printed 36 to 43).
- TABLE CAPTION and FIGURE CAPTIONS for Table 1 and Figures 1 to 12 (PDF 49 to 51, printed 44 to 46).

What this part does. It finishes the developmental model. It gives the axonal growth geometry (the distance between growth cone and target, the morphogenetic gradient, and the window of growth), the two learning laws that set excitatory and inhibitory weights (instar for excitatory horizontal weights, outstar for disynaptic and layer 4 inhibitory weights), the spatial averaging of the kernels, and the training protocol: two stages, 20,000 unstructured Gaussian-noise images followed by 30,000 rectangle images, with one developmental step per image. The captions of Table 1 and Figures 1 to 12 sit on these pages; the figures themselves lie outside this segment. The reference list runs from PDF 41 to 48.

## Content by section

Growth paragraph (PDF 35, printed 30). Axonal growth from a source cell is thresholded: only a source cell active enough to make F(z,Gamma) positive can alter its axonal connections or weights, while target cells need no threshold. Growth to a target is driven by z_ijk A(E). The growth-cone distance E is the difference between the cone length kappa U and the distance D between source and target (eq 30). The gradient A falls as E grows (eq 31). Growth is restricted to a circular window (eq 32). The paper reports that horizontal connections grew to a length of 9 iso-orientation columns (citing Figure 5), and cites Figures 14d and 14h for the vertical-to-vertical U kernel before eye opening and after self-equilibration. The paragraph after eq (31) names the four parameters that control growth: U_total sets total growth per layer 2/3 cell; psi sets intracellular competition, and lowering it makes the axonal distribution more isotropic; kappa maps units of growth into distance and raising it lengthens reach; beta flattens the attractant gradient when raised, making the distribution more isotropic with respect to distance.

Learning of excitatory horizontal weights (PDF 36, printed 31). The excitatory weight V is an instar law: it tracks the presynaptic signal B F U at a rate set by the postsynaptic activity z (eq 33). B is a binary gate that switches learning on once the axon is near its target (eq 34). Four V kernels exist at each position, for the four combinations of source and target orientation; Figures 14e and 14i show the vertical-to-vertical V before eye opening and after self-equilibration. The paper justifies instar for these weights with a two-cell example: cells active 90 percent and 10 percent of the time would drive outstar weights toward 0.9 and 0.1, which widens the gap; instar weights approach 0.1 and 0.9, which narrows it. The paper cites Hess and Donahue (1994) for disynaptic inhibition preventing learning of irrelevant connections.

Layer 2/3 disynaptic inhibition (PDF 36 to 37, printed 31 to 32). Two weights, T+ and T-, are outstar-learned. T+ calibrates inhibition of layer 2/3 pyramidal cells by disynaptic interneurons (eq 26); T- calibrates the mutual inhibition between interneurons (eq 28). Both have only two spatial indices because they are short-range, limited to one hypercolumn. The paper argues outstar, not instar, is needed for inhibition: outstar tracks the expected activity of the excitatory cell, so inhibition grows with excitation, while instar would track the inhibitory cells themselves. T+ tracks the apical-dendrite activity derived from horizontal excitation (eq 35); T- tracks the target interneuron's activity s (eq 36). Figures 14f and 14j show the vertical-to-vertical T+ before eye opening and after self-equilibration. The paper says the vertical-to-vertical T- develops similar values, because the activity it tracks depends on the same horizontal sum (eq 28).

Layer 4 inhibition (PDF 37 to 38, printed 32 to 33). Two kernels, W- (mutual inhibition between layer 4 interneurons, from eq 25) and W+ (inhibition of layer 4 excitatory cells by interneurons, from eq 20), start at zero and develop by outstar learning. Learning is switched on by the source cell turning on, so weights approach the expected target activity, with both Hebbian and anti-Hebbian properties (citing Singer 1983 and Kalarickal and Marshall 1999 for scotoma-driven receptive-field changes). W- tracks m (eq 37) and W+ tracks C3 times y (eq 38). The window for these weights is circular (eq 39). Kernels are averaged over spatial position after each integration step (eq 40), N = 30 in training. Figures 14c and 14g show the vertical-to-vertical W+ before eye opening and after self-equilibration. The text says W- develops in a similar way.

Parameters for developmental equations (PDF 39, printed 34). The paper lists the developmental constants and states the training procedure (below).

Training procedure (PDF 39 to 40, printed 34 to 35). Unstructured vision is uniform random noise filtered by a Gaussian with sigma 0.5, the same sigma as eqs 10 and 11. Structured vision uses images of 7 rectangles per image, each with contrast drawn uniformly from 0 to 2; each rectangle's length and width start at zero and grow by one pixel per iteration, stopping with probability 0.1 per iteration; images wrap around in x and y. Each image is presented while eqs 3 to 28 integrate by 4th-order Runge-Kutta until the mean absolute change in layer 2/3 pyramidal activity (eq 26) falls below 0.002, about 20 passes. Then one RK4 step of the developmental equations, printed as (37)-(36) and read here as 37 to 38 (and the growth and learning laws) runs for that image. The network is trained with 20,000 unstructured images then 30,000 structured images. After about 10,000 unstructured images the learning equations stabilize; the structured images cause a new burst of learning that does not stabilize until about 15,000 structured images (PDF 40, printed 35). The time step is not stated.

Figures and table captions (PDF 49 to 51). Table 1 lists each connection type of target cell, source and target, sign, kernel, and learning equation (the table itself is an image on PDF 53, outside this segment). Figure 1 is the adult circuit schematic, panels (a) to (d). Figure 2 shows an unstructured Gaussian-noise image and a structured 7-rectangle image. Figure 3 is the projection range of pyramidal cells against age, data and model. Figure 4 is cluster index against age, data from Ruthazer and Stryker (1996) and the model bias. Figure 5 is the tree shrew polar plot (adapted from Fitzpatrick 1996, Figure 11) and the model projection field. Figure 6 is the Grinvald et al. (1994) point spread function against the model. Figure 7 is the 5 by 5 square and 5 by 3 rectangle, 5 pixel gap, with layer 4 and layer 2/3 activity. Figure 8 is two aligned vertical bars with and without a row of 2-pixel squares in the gap. Figure 9 has the Shipley and Kellman and Lesher and Mingolla curves against the model. Figure 10 is Gabor flanking detection thresholds (after Polat and Sagi 1993). Figure 11 is layer 4 and layer 2/3 activity against time in Case 1 for three input levels. Figure 12 is layer 2/3 activity in Case 2 for three input levels; its caption continues on PDF 52, outside this segment. Figures 13 and 14 are on PDF 52 and 67 and are outside this segment.

References (PDF 41 to 48). Full bibliography, alphabetical, Ahmed (1994) to Zohary (1994). Not used for data here. Works cited inside this segment are noted under Relations.

## Architecture and mechanisms

Growth cone and morphogenetic gradient (eqs 30 to 31, PDF 35): distance-based growth with activity-dependent gradient; growth only from above-threshold source cells, no threshold on targets.

Growth window (eq 32, PDF 35) and spatial window for W learning (eq 39, PDF 38): circular windows of H_range/2 and W_range/2.

Instar gate (eq 34, PDF 36): binary, B(E)=1 when |1 - A(E)| < epsilon.

Outstar disynaptic inhibition, T+ and T- (eqs 35 and 36, PDF 37): inhibitory kernels tracking pyramidal apical activity and interneuron activity.

Layer 4 inhibitory kernels W+ and W- (eqs 37 and 38, PDF 38): outstar learning gated by the source cell's sampling signal m_pqr.

Spatial averaging of kernels (eq 40, PDF 38): an N by N average with N = 30 in training, applied after each integration step.

Two-stage developmental protocol (PDF 39 to 40): unstructured then structured input, with development one step per image.

## Equations

Every numbered equation on these pages is listed. Each was read from the 200 dpi page image. Where the text layer and the image differ, the image governs. Equations 29 and earlier lie on PDF 34 and are not in this segment.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (30) | Growth-cone distance | E_pqrijk = [D_pqij - kappa U_pqrijk]+ | E growth-cone distance; D source-target distance; kappa scale; U axonal strength | 35 |
| (31) | Morphogenetic gradient | A(E_pqrijk) = beta / (beta + E_pqrijk) | A gradient; beta shape constant | 35 |
| (32) | Growth window | D_pqij < H_range / 2 | H_range window size | 35 |
| (33) | Instar law for excitatory horizontal weights V | (1/delta_V) dV_pqrijk/dt = z_ijk [B(E_pqrijk) F(z_pqr, Gamma) U_pqrijk - V_pqrijk] | V weight; z postsynaptic activity; B gate; F output signal; Gamma threshold; U axonal strength | 36 |
| (34) | Binary learning gate | B(E_pqrijk) = 1 if abs(1 - A(E_pqrijk)) < epsilon; 0 otherwise | B gate; epsilon tolerance | 36 |
| (35) | Outstar law for disynaptic T+ | (1/delta_W) dT+_rijk/dt = s_ijr [tau sum_pqR H_pqRijk F(z_pqR, Gamma) - T+_rijk] | T+ weight; s interneuron signal; tau scale; H horizontal kernel | 37 |
| (36) | Outstar law for disynaptic T- | (1/delta_W) dT-_rijk/dt = s_ijr [s_ijk - T-_rijk] | T- weight; s interneuron activity | 37 |
| (37) | Outstar law for layer 4 W- | (1/delta_W) dW-_pqrijk/dt = m_pqr (m_ijk - W-_pqrijk) | W- kernel; m sampling signal and interneuron activity | 38 |
| (38) | Outstar law for layer 4 W+ | (1/delta_W) dW+_pqrijk/dt = m_pqr (C3 y_ijk - W+_pqrijk) | W+ kernel; C3 scale; y excitatory activity | 38 |
| (39) | Spatial window for W learning | D_pqij = sqrt((p - i)^2 + (q - j)^2) < W_range / 2 | W_range window size | 38 |
| (40) | Spatial averaging of kernels | W^(-/+)_pqrijk = (1/N^2) sum_PQIJ delta[(p - i), (P - I)] delta[(q - j), (Q - J)] W^(-/+)_PQrIJk, N = 30 in training | N grid side; delta Kronecker | 38 |

Equation (40) as printed carries the same kernel symbols on both sides and the sum over capital indices PQIJ.

## Parameters

Developmental values given on PDF 39 (printed p. 34), in the order printed:

| Symbol | Value | Where used | PDF page |
|---|---|---|---|
| delta_W | 1.0 | Time scale of eqs 35 to 38 | 39 |
| C3 | 6.0 | Scale of y in eq 38 | 39 |
| W_range | 7 | Window in eq 39 | 39 |
| delta_A | 0.25 | Time scale of growth eq 29 (earlier segment) | 39 |
| U_total | 44.0 | Total axonal growth per cell, eq 29 (earlier segment) | 39 |
| psi | 0.01 | Competition term, eq 29 (earlier segment) | 39 |
| kappa | 6.0 | Growth-cone scale, eq 30 | 39 |
| beta | 8.0 | Gradient shape, eq 31 | 39 |
| H_range | 11 | Window in eq 32 | 39 |
| delta_V | 0.5 | Time scale of instar eq 33 | 39 |
| epsilon | 0.01 | Gate tolerance, eq 34 | 39 |
| tau | 1.5 | Scale in outstar eq 35 | 39 |

Other constants on these pages: N = 30, the grid side in eq (40) (PDF 38, text). Gaussian sigma = 0.5 for unstructured noise and for the simple-cell lobes of eqs 10 and 11 (PDF 39). Contrast of each rectangle uniform on 0 to 2; 7 rectangles per structured image; each rectangle dimension grows by one pixel per iteration and stops with probability 0.1 (PDF 39). Equilibrium threshold 0.002 on mean absolute change of layer 2/3 pyramidal activity; about 20 passes per image (PDF 39). Training counts: 20,000 unstructured images and 30,000 structured images (PDF 40 text, PDF 39 procedure). Integrator: 4th-order Runge-Kutta, for both activation and developmental steps (PDF 39). The paper prints no time step.

## Figures and tables

Each line gives a figure or table caption on these pages, the page, and whether the figure is data, a simulation or a schematic. The figure bodies are on other pages.

- Table 1 (caption PDF 49): connection diagram, schematic. Table image on PDF 53.
- Figure 1 (caption PDF 49): adult circuit schematic, panels a to d. Schematic.
- Figure 2 (caption PDF 49): training images, unstructured and structured. Schematic.
- Figure 3 (caption PDF 50): projection range against age, Galuske and Singer (1996) data and model. Data and simulation.
- Figure 4 (caption PDF 50): cluster index against age, Ruthazer and Stryker (1996) data and model bias. Data and simulation.
- Figure 5 (caption PDF 50): tree shrew polar plot (Fitzpatrick 1996) and model projection field. Data and simulation.
- Figure 6 (caption PDF 50): Grinvald et al. (1994) point spread function against model. Data and simulation. The caption reads the iso-orientation spacing as 450 micrometers; the text layer reads it as 150.
- Figure 7 (caption PDF 50): input 5 by 5 square and 5 by 3 rectangle with 5-pixel gap; layer 4 and layer 2/3 activity. Simulation.
- Figure 8 (caption PDF 51): two 8-pixel bars with a 6-pixel gap, with and without five 2-pixel squares in the gap. Simulation.
- Figure 9 (caption PDF 51): Shipley and Kellman (1993) clarity against support ratio and Lesher and Mingolla bar density, with model. Data and simulation. The caption cites Shipley and Kellman as 1993; the text cites 1992.
- Figure 10 (caption PDF 51): Gabor flanking detection threshold against separation, after Polat and Sagi (1993). Data and simulation.
- Figure 11 (caption PDF 51): Case 1 layer 4 and layer 2/3 activity against time for three inputs. Simulation.
- Figure 12 (caption PDF 51): Case 2 layer 2/3 activity against time for three inputs. Simulation.

## Simulations

Developmental training run (PDF 39 to 40). Input: 20,000 unstructured Gaussian-noise images, then 30,000 structured rectangle images, one image per step. Protocol: integrate eqs 3 to 28 to equilibrium by RK4 with weights fixed, then one RK4 step of the developmental laws (printed as (37)-(36); see Training procedure) per image. Changed parameters: none stated on these pages. Reported: learning equations stabilize after about 10,000 unstructured images; a burst of learning on the structured images stabilizes after about 15,000 structured images. The paper also states that the horizontal connections grew to 9 iso-orientation columns (PDF 35, citing Figure 5). Plotted results are in the figures on other pages.

## Claims, predictions, limits

The authors claim that outstar learning of inhibitory weights and instar learning of excitatory weights keep excitation and inhibition balanced and selective (PDF 36, two-cell example). They claim that the developmental rules, with their parameters, reproduce the developed horizontal kernels shown in Figure 14 (other pages). The paper says its absolute growth reach is set by H_range, which is 11 here, and the realized reach is 9 columns (PDF 35). The paper says the kernel averaging over N = 30 is used to reduce the computational load (PDF 38). The paper names no limits for the learning laws beyond the two-cell argument.

## Relations

The paper builds on Grossberg (1976a, 1980b) and Kohonen (1989) for instar learning (PDF 36), and Grossberg (1968, 1980b) for outstar learning (PDF 37). It cites Hess and Donahue (1994) for disynaptic inhibition preventing learning of irrelevant connections (PDF 36), Singer (1983) for Hebbian and anti-Hebbian properties of inhibitory learning (PDF 38), and Kalarickal and Marshall (1999) for dynamic receptive-field changes from scotomas (PDF 38). The growth rule is attributed to a morphogenetic gradient, with no named prior model on these pages. Figure 10 uses Polat and Sagi (1993) and Figure 5 uses Fitzpatrick (1996), both as data sources; Figure 3 uses Galuske and Singer (1996); Figure 4 uses Ruthazer and Stryker (1996); Figure 6 uses Grinvald et al. (1994); Figure 9 uses Shipley and Kellman (1993) and Lesher and Mingolla (1993).

## Forward and backward references

Defined earlier, used here: F(z,Gamma) (eq 23, PDF 33); z (eq 26, PDF 33); U and H (eqs 27 and 29, PDF 34); y (eq 20, PDF 32); m (eq 25, PDF 33); s (eq 28, PDF 34); Gamma (cell-activation parameters, PDF 34); the constants alpha, phi, eta, lambda, sigma2 (PDF 34). Eq 29 (growth law) is on PDF 34, earlier segment. Defined here, used later: the four learned kernels V, T+, T-, W+, W- and their roles in Figures 14, 5, 6, 7 to 13 (other pages). The paper says the later results depend on the developed kernels from these laws, and on the stated training counts.

## Page log

page_view: p. 35 (printed 30): eqs (30) to (32), growth-cone distance, morphogenetic gradient, growth window; text on the four growth parameters and the 9-column reach.
page_view: p. 36 (printed 31): eqs (33) and (34), instar law for V and binary gate; Figure 14e/14i pointer.
page_view: p. 37 (printed 32): eqs (35) and (36), outstar laws for T+ and T-; instar versus outstar argument with 0.9 and 0.1.
page_view: p. 38 (printed 33): eqs (37) to (40), layer 4 W- and W+ laws, window (39), spatial averaging (40).
page_view: p. 39 (printed 34): developmental parameter list and training procedure, first part.
page_view: p. 40 (printed 35): last line of training text, "not stabilize until presentation of about 15,000 structured images"; no equations.
page_view: p. 41 (printed 36): references, Ahmed to Chino; bibliography.
page_view: p. 42 (printed 37): references, Cohen to Grieve; bibliography.
page_view: p. 43 (printed 38): references, Grinvald to Grossberg and Olson; bibliography.
page_view: p. 44 (printed 39): references, Grossberg and Pessoa to Kanizsa; bibliography.
page_view: p. 45 (printed 40): references, Kapadia to Merzenich; bibliography.
page_view: p. 46 (printed 41): references, Miller to Redies; bibliography.
page_view: p. 47 (printed 42): references, Reid to Usher; bibliography.
page_view: p. 48 (printed 43): references, van Essen to Zohary; bibliography.
page_view: p. 49 (printed 44): Table 1 caption and Figure 1 and 2 captions; no equations.
page_view: p. 50 (printed 45): Figure 3 to 7 captions; no equations.
page_view: p. 51 (printed 46): Figure 8 to 12 captions; no equations.

Pages 41 to 48 are the reference list. Each was viewed as an image and contains bibliography only, with no equations, tables or parameters.

## Uncertain

The time step for integrating the dynamics is not printed on these pages, and the developmental step size is not printed either. Figure 6 caption reads 450 micrometers spacing, and the text layer reads 150; the image governs. Figure 9 caption dates Shipley and Kellman to 1993; the text says 1992.

## Segment check

Counted on the segment pages (PDF 35 to 51): 11 numbered equations (30 to 40), all 11 have a row. 12 developmental parameter values on PDF 39, all 12 have a row. Table 1 caption and Figure 1 to 12 captions on PDF 49 to 51 (13 entries), all present. Equation 29 and the Table 1 image on PDF 53 are outside this segment. The Page log has a line for every page from PDF 35 to 51; none was missing.

Checked against the page image (200 dpi): equations (30), (31), (33), (34), (35), (36), (37), (38), (39), (40); all 12 parameter values; Figure 6 spacing (the image reads 450 micrometers, as the note says); Figure 8 (8-pixel bars, 6-pixel gap, five 2-pixel squares); Figure 9 caption year (1993 in the image). The printed-line 15,000 structured-image claim on PDF 40 was taken from the text layer, which is clear there; that page was not re-viewed as an image in this check.

Corrected: the training paragraph gave the developmental step as "equations 37 to 38". The paper prints "(37)-(36)" in the parameter heading and in the training paragraph; the note now says so and reads it as 37 to 38. No equation row, parameter value or figure entry needed changing.
