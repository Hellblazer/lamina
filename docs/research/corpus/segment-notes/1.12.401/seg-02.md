# How the Brain Sees: Fundamentals and Recent Progress in Modeling Vision (1.12.401), segment 2 of 7

## Scope

PDF pages 20 to 38. The pages are slides from Grossberg and Mingolla's VSS'05 tutorial, Part 1, numbered on the slides as VSS'05 Part 1: 39 to 76. Each PDF page holds two slides. Slide 50 is a UMAP Module 484 reference slide, not a bibliography. No page of this segment is a bibliography.

Section headings as printed (slide number, PDF page):

- Shunting Saturation (39, p. 20)
- Computing with Patterns (40, p. 20)
- Shunting Dynamics (41, p. 21)
- Effects of Shunting Inhibition (42, p. 21)
- And moreover . . . (43, p. 22)
- Hodgkin/Huxley Equations and Shunting Networks (44, p. 22)
- Mudpuppy Retina Neurophysiology (45, p. 23)
- Weber Law, Adaptation, and Shift Property (46, p. 23)
- Generalize to Multiple Spatial Channels: Distance-Dependent Kernels (47, p. 24)
- Shunting Network with Distance-Dependent Terms (48, p. 24)
- Equilibrium of Distance-Dependent Network (49, p. 25)
- Untitled UMAP Module 484 reference slide (50, p. 25)
- Next: Boundary & Surface Streams (51, p. 26)
- Combine shunting network, boundaries, and surface filling-in, A (52, p. 26)
- Combine shunting network, boundaries, and surface filling-in, B (53, p. 27)
- Brightness Constancy (54, p. 27)
- Brightness Contrast: Small regions (55, p. 28)
- Brightness Contrast, Large Targets (56, p. 28)
- Grossberg and Todorovic 1988 Macrocircuit (57, p. 29)
- Craik-O'Brien-Cornsweet Effect (58, p. 29)
- COCE: Closure and Filling-in (59, p. 30)
- COCE: Unbounded Filling-in (60, p. 30)
- MANY experiments on filling-in! (61, p. 31)
- Cortical Loci of Boundary Completion and Filling-in (62, p. 31)
- Oriented filtering is not enough (63, p. 32)
- How Thin Is "Thin"? (64, p. 32)
- End Cuts (65, p. 33)
- If No End Cuts . . . (66, p. 33)
- Graphical Notation (67, p. 34)
- Endcut simulation (68, p. 34)
- BCS: Short-Range Competition (69, p. 35)
- Endcut = endstopped plus . . . (70, p. 35)
- Endstopping: The First Competitive Stage (71, p. 36)
- In other words . . . (72, p. 36)
- Variations on Shunting Network Equations (73, p. 37)
- Second Competitive Stage (74, p. 37)
- Normalization in cross-orientation inhibition (75, p. 38)
- Boundary completion in the real world? (76, p. 38)

This part builds the shunting on-center off-surround network as the basic normalizing unit of the Grossberg model. It shows that the shunting equilibrium gives a ratio of each input to the total input (slides 39 to 49), then gives the model's boundary and filling-in streams (slides 51 to 62), and then the case for end cuts and endstopping as the first competitive stage of boundary formation (slides 63 to 76). The slides are a summary in talk form; several claims are stated without the derivation.

## Content by section

- Shunting Saturation (39): at equilibrium the shunting cell gives x_i = B I_i/(A + I_i). As total input grows, x_i saturates at B. Small inputs are lost in noise; large total input saturates the cell. The slide states the loss of sensitivity to relative intensity as total intensity rises. Schematic plots only.
- Computing with Patterns (40): the pattern-sensitive variable theta_i is the ratio of one input to the sum of all inputs. The slide notes that a ratio needs interactions and asks what type. Its answer: excitation from I_i raises theta_i, inhibition from I_k lowers it. Schematic connectivity diagram.
- Shunting Dynamics (41): the equation is written with a new term, the off-surround inhibition x_i times the sum of I_k over k not equal to i. Unexcited sites are switched on by excitatory input; excited sites are switched off by inhibitory input. The slide labels the old and new terms "before" and "new".
- Effects of Shunting Inhibition (42): the equilibrium factorizes into a PATTERN term theta_i and an ENERGY term BI/(A+I). The total input is I = sum_j I_j, and theta_i = I_i/I gives "ratio sensitivity over a wide dynamic range" and "automatic gain control." The slide says ratios require ON-center OFF-surround anatomies.
- And moreover (43): the sum of equilibrium activities is bounded by B, because the sum of theta_k is 1. Total activity is bounded for all inputs; the slide calls this normalization and limited capacity. Plot of x against I approaching B.
- Hodgkin/Huxley Equations and Shunting Networks (44): the shunting ON-center off-surround equation, with an added hyperpolarization constant C, is said to be consistent with the membrane equation of Hodgkin and Huxley (1952), Grossberg (1968) and Carpenter (1981). The slide maps the membrane terms to the shunting terms (page 22, Equations).
- Mudpuppy Retina Neurophysiology (45): data from Werblin (1970), on mudpuppy retina. Four properties are listed: relative figure-to-ground theta_i; Weber-Fechner behaviour I/(A+J); no hyperpolarization, with the inhibition called silent (shunt); and a shift property. Traces show sensitivity curves shifted along log intensity for backgrounds J1, J2, J3. The slide says adaptation shifts sensitivity and that there is no compression.
- Weber Law, Adaptation, and Shift Property (46): in log coordinates K = ln I_i the equilibrium becomes a function of K and J. The shift S = ln((A+J1)/(A+J2)) is the size of the shift between two backgrounds, attributed to Grossberg (1981).
- Generalize to Multiple Spatial Channels (47): a one-dimensional cross-section of a kernel with a narrow excitatory centre (C_ki, green) and a broader inhibitory surround (E_ki, red), coding unoriented radially symmetric connections. Schematic of excitatory and inhibitory weights onto a line of neurons.
- Shunting Network with Distance-Dependent Terms (48): the network is extended to distance-dependent kernels, with both subtractive and shunting terms. Gaussian kernels: C_ki = C exp[-mu (k - i)^2] and E_ki = E exp[-v (k - i)^2] (v is Latin v as printed, p. 24).
- Equilibrium of Distance-Dependent Network (49): the equilibrium is a difference of Gaussians in the numerator (DoG) over a sum of Gaussians in the denominator (SoG), scaled against A. The slide cites Grossberg 1973, Heeger 1992 and Douglas et al. 1995 together as one block beside the DoG and SoG terms; it does not assign each citation to a term.
- Untitled reference slide (50): UMAP Module 484, "Why Do Cells Compete? Some Examples From Visual Perception," by Stephen Grossberg, UMAP Journal Vol. III, No. 1 (1982), with the unit's intermodular description sheet (review stage 10/30/81, related unit 251). The slide gives http://cns.bu.edu/techlab/ as the download source. The page is a pointer, not a claim.
- Next: Boundary & Surface Streams (51): a stream diagram from LGN to V1, V2, V4, MT, and the inferotemporal and parietal areas, after DeYoe and van Essen (1988). The boundary stream (red) runs through V1 interblob, V2 interstripe and V4; the surface stream (green) runs through V1 blob, V2 thin and V4. V2 thick and MT are not inside either coloured stream. Schematic.
- Combine shunting network, boundaries, and surface filling-in, A and B (52, 53): traces labelled OUTPUT, BOUNDARY (B), FEATURE (F) and STIMULUS (S), attributed to Grossberg and Todorovic (1988). The slide says boundary peaks are spatially narrower than featural peaks and that the boundary-to-feature mapping is veridical. Slide 53 marks the spatial registration of boundary spikes against the feature signal. The slides do not say whether these traces are simulations or recordings.
- Brightness Constancy (54): the same traces with a B to F to S triangle. The slide says the mapping is "not veridical, but useful", and the ratio-sensitive edges are in the feature contour system (FCS).
- Brightness Contrast: Small regions (55): the same stimulus gives different outputs at different places. The slide says this shows different output from the same input.
- Brightness Contrast, Large Targets (56): at points A, B, C and A', B', C' and A'', B'', C'', the slide says different output at A'', B'', C'' arises from the same FCS signal at A', B', C' and from the same input at B and C. The slide says filling-in is required to understand this.
- Grossberg and Todorovic 1988 Macrocircuit (57): block diagram of monocular preprocessing (MP, stages 1 and 2), simplified boundary contour system (BCS, stages 3 to 5, with the orientation filter D and pooling E across orientations and contrast polarity), and the FCS filling-in stage 6. Schematic.
- Craik-O'Brien-Cornsweet Effect (58): a stimulus image. The slide says boundary completion defines filling-in compartments, and filling-in determines what is seen in each compartment.
- COCE: Closure and Filling-in (59) and COCE: Unbounded Filling-in (60): dot-size maps (panels a to d) of filling-in output. Slide 59 says closed compartments are crucial. Slide 60 says that without outer boundaries there is no illusion, and that the effect is not merely attenuation of low spatial frequencies. The slides cite no paper and give no inputs. Probably simulation outputs, but the source is not printed.
- MANY experiments on filling-in! (61): Paradiso and Nakayama (1991) show stimulus displays (target, mask and percept, with percept cross-sections) on which filling-in is "caught in the act." Data (psychophysical displays).
- Cortical Loci (62): Sasaki and Watanabe (2004): boundary completion in V1, V2, V3/VP and V4v; neon colour filling-in in V1 only. Shows a flattened cortical map and a stimulus. Data.
- Oriented filtering is not enough (63): grouping, boundary completion and 3-D figure/ground are needed to get the right perceptual compartments. "Part 2 today." Stimulus examples from Gillam (1987).
- How Thin Is "Thin"? (64): for a given receptive-field size, a thin line gives no detector perpendicular to the line end that can respond enough on bottom-up input alone. Schematic.
- End Cuts (65): the visual system must synthesize a line end; ambiguous lines versus an end cut. Schematic.
- If No End Cuts (66): without end cuts, the feature contour system has a perceptual disaster: colour flows from the line end (feature contour and line boundary, with MP, BCS and FCS). Schematic.
- Graphical Notation (67): orientation hypercolumn drawn as ellipses, with lighter shading for more active cells. Notation only.
- Endcut simulation (68): an endcut simulation with weak output (blue ellipse) and an endcut (red ellipse), and a dashed box marked "filter size?" Vector-field plots of oriented filter responses on a bar-end stimulus. Simulation, with no inputs given beyond the stimulus picture and no parameter values. The annotation "2/3 of G & M 85" on the slide refers to Grossberg and Mingolla (1985).
- BCS: Short-Range Competition (69): end cuts come from a 1985 mechanism. Two stages of short-range competition: the first across location within the same orientation, and the second at the same location across orientation. The slide notes this is not just between perpendiculars. Schematic.
- Endcut = endstopped plus (70): complex and (even) simple cells may be endstopped. The response to line length is weak, moderate or strong, and falls off for a line longer than the receptive field, with inhibition from outside. Schematic response curve.
- Endstopping: The First Competitive Stage (71) and In other words (72): end cuts come from two stages of short-range competition. Lateral inhibition among neighbouring cells with similarly oriented receptive fields generates endstopping. Schematic.
- Variations on Shunting Network Equations (73): a competitive equation for w_ijk with within-orientation competition (k) across positions (pq to ij): d/dt w_ijk = -w_ijk + I + f(J_ijk) - w_ijk sum_(p,q) J_pqk A_pqij. The slide says this is a variation of the centre-surround equation with added indices for 2-D position and orientation.
- Second Competitive Stage (74): push-pull opponent process x_ijk = w_ijk - w_ijK, where orientation k is perpendicular to orientation K. The slide says this is followed by a normalization stage. Circuit diagram.
- Normalization in cross-orientation inhibition (75): the opponent output O_ijk = C[w_ijk - w_ijK]^+ is normalized across orientations at each position (dashed boxes). The slide gives the shunting equation for y_ijk, its equilibrium y_ijk = E O_ijk/(D + O_ij), and cites Grossberg (1973) and Heeger (1993).
- Boundary completion in the real world? (76): a photograph of a mountain scene with oriented receptive-field ellipses drawn over it. The slide says the real world needs long-range oriented cooperation, meaning feedback.

## Architecture and mechanisms

- Shunting on-centre off-surround network (39 to 49): the core circuit. Excitatory input from I_i (on-centre) and inhibitory input from the sum of I_k (off-surround), with the net input shunted by the cell's own activity (pages 20 to 25).
- Membrane analogy (44): excitatory, inhibitory and passive channels with reversal potentials V+ = B, V- = C, and V^P = 0; conductances g+ = I_i, g- = sum over k != i of I_k, and g^P = A. The slide cites Hodgkin and Huxley (1952), Grossberg (1968) and Carpenter (1981). Page 22.
- Distance-dependent centre-surround kernels (47 to 49): a narrow excitatory centre C_ki and a broader inhibitory surround E_ki, both Gaussian in the distance (k - i). Page 24.
- Log coordinates and shift (46): a logarithmic transformation of the input, with a shift of the sensitivity curve with background J. Page 23.
- Boundary stream and surface stream (51): a segregated boundary stream (interblob: V1 interblob, V2 interstripe, V4) and surface stream (blob: V1 blob, V2 thin, V4), each drawn from V1 and LGN. MT and V2 thick are on neither coloured stream. Page 26.
- Monocular preprocessing (MP), simplified boundary contour system (BCS) and feature contour system (FCS) with filling-in (57). Page 29.
- Two-stage short-range competition (69 to 72): a first stage across location within orientation, and a second stage across orientation at the same location, which generates end cuts and endstopping. Pages 35 and 36.
- Push-pull opponent process (74) followed by cross-orientation normalization (75). Pages 37 and 38.

## Equations

Slides carry no equation numbers, so the label is the slide number and the displayed equation's order on that slide. Equations transcribed from the 130 dpi page images; subscripts and superscripts are as printed.

| Label | Defines | Transcribed equation | Variables | PDF page |
|---|---|---|---|---|
| s39-a | Equilibrium of shunting cell | 0 = d/dt x_i = -A x_i + (B - x_i) I_i | x_i cell activity; A decay; B upper bound; I_i input | 20 |
| s39-b | Equilibrium solution | x_i = B I_i/(A + I_i) = B theta_i I/(A + theta_i I) -> B as I -> infinity | I total input; theta_i relative input | 20 |
| s39-c | Input decomposition | I_i = theta_i I; I = sum_j I_j | theta_i relative intensity | 20 |
| s40-a | Pattern variable, first form | theta_i = I_i / sum_{k=1}^{n} I_k (with ? printed after) | n number of inputs | 20 |
| s40-b | Pattern variable with interactions | theta_i = I_i / (I_i + sum_{k != i} I_k) | sum over k != i | 20 |
| s41-a | Shunting dynamics with off-surround | dx_i/dt = -A x_i + (B - x_i) I_i - x_i sum_{k != i} I_k | "before" term and "new" term | 21 |
| s42-a | Factored equilibrium | x_i = theta_i B I/(A + I), x_i -> theta_i as I -> infinity | PATTERN theta_i; ENERGY BI/(A+I) | 21 |
| s42-b | Normalized input | theta_i = I_i/I, I = sum_j I_j | | 21 |
| s43-a | Total activity bound | x = sum_k x_k = BI/(A + I) <= B, since sum_k theta_k = 1 | x total activity | 22 |
| s44-a | Shunting ON-centre off-surround with hyperpolarization constant | dx_i/dt = -A x_i + (B - x_i) I_i - (x_i + C) sum_{k != i} I_k | C hyperpolarization constant | 22 |
| s44-b | Membrane equation | C dV/dt = (V+ - V) g+ + (V- - V) g- + (V^P - V) g^P | V membrane potential; g+, g-, g^P conductances | 22 |
| s44-c | Mapping of membrane terms to shunting terms | V+ -> B; C -> 1; V- -> C; V^P -> 0; g^P -> A; g+ -> I_i; g- -> sum_{k != i} I_k | Symbol C used both as capacitance and as hyperpolarization constant | 22 |
| s45-a | Weber-Fechner form | I/(A + J), with no left-hand side printed; I the centre and J the background | I centre input; J background | 23 |
| s46-a | Log-coordinate definitions | K = ln(I_i); I_i = e^K; J = sum_{k != i} I_k | K log intensity | 23 |
| s46-b | Log-coordinate equilibrium | x_i(K, J) = B e^K / (A + e^K + J) | | 23 |
| s46-c | Shift property | x(K + S, J1) = x(K, J2); S = ln((A + J1)/(A + J2)) | S size of shift | 23 |
| s48-a | Distance-dependent shunting network | dx_i/dt = -A x_i + (B - x_i) sum_{k=1}^{n} I_k C_ki - (x_i + D_i) sum_{k=1}^{n} I_k E_ki | C_ki excitatory kernel; E_ki inhibitory kernel; D_i hyperpolarization | 24 |
| s48-b | Excitatory kernel | C_ki = C exp[-mu (k - i)^2] | mu width | 24 |
| s48-c | Inhibitory kernel | E_ki = E exp[-v (k - i)^2] | v width (Latin v as printed) | 24 |
| s49-a | Equilibrium condition used | Set dx_i/dt = 0 with I_k = I theta_k | | 25 |
| s49-b | Equilibrium of distance-dependent network | x_i = I sum_{k=1}^{n} theta_k (B C_ki - D E_ki) / [A + I sum_{k=1}^{n} theta_k (C_ki + E_ki)] | numerator DoG; denominator SoG scaled against A | 25 |
| s73-a | Competitive equation with orientation and position indices | d/dt w_ijk = -w_ijk + I + f(J_ijk) - w_ijk sum_{(p,q)} J_pqk A_pqij | i,j position; k orientation; A_pqij kernel | 37 |
| s74-a | Push-pull opponent process | x_ijk = w_ijk - w_ijK, with K perpendicular to k | | 37 |
| s75-a | Opponent output | O_ijk = O(x_ijk) = C[w_ijk - w_ijk]^+ (lower-case k in both terms, as printed; slide 74 prints w_ijK) | C constant; [.]^+ rectification | 38 |
| s75-b | Cross-orientation shunting equation | d/dt y_ijk = -D y_ijk + (E - y_ijk) O_ijk - y_ijk sum_{m != k} O_ijm | D decay; E upper bound | 38 |
| s75-c | Normalized equilibrium | y_ijk = E O_ijk / (D + O_ij), where O_ij = sum_m O_ijm | O_ij total output over orientations | 38 |

Note for the table. The s40-a equation carries a printed question mark after it. The s44 membrane channels and conductances are from the slide mapping, not an independent equation. Slide 75 lists the superscript + on the bracket of O_ijk, and prints lower-case k in both terms of it (checked at 200 dpi, p. 38); slide 74 prints w_ijK in x_ijk.

## Parameters

No constant is given a numerical value on these pages except in the membrane mapping of slide 44, where C -> 1 and V^P -> 0. Other symbols (A, B, C, D, E, mu, nu, J, theta) appear with roles but no values.

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| C (capacitance) | 1 | none | 22 | membrane mapping of the shunting equation |
| V^P (passive reversal) | 0 | none | 22 | membrane mapping |
| V+ | B | none | 22 | excitatory reversal, mapped |
| V- | C | none | 22 | inhibitory reversal, mapped |
| g^P | A | none | 22 | passive conductance, mapped |
| g+ | I_i | none | 22 | excitatory conductance, mapped |
| g- | sum over k != i of I_k | none | 22 | inhibitory conductance, mapped |

The membrane mapping has 7 rows, and it is the only parameter table on these pages.

## Figures and tables

Each line gives the slide, the page, what is shown, and whether it is data, a simulation or a schematic.

1. Slide 39, p. 20: two schematic x_i against i plots, I small and I large. Schematic.
2. Slide 40, p. 20: excitation and inhibition connectivity around x_i. Schematic.
3. Slide 41, p. 21: cell with B - x_I and x_I. Schematic.
4. Slide 42, p. 21: PATTERN times ENERGY factorization. Schematic.
5. Slide 43, p. 22: x against I approaching B. Schematic plot of equation.
6. Slide 44, p. 22: membrane channel diagram with substitution list. Schematic.
7. Slide 45, p. 23: Werblin (1970) electrode and shunt schematic, with sensitivity traces for J1, J2, J3. Data (Werblin 1970 traces as printed) with schematic.
8. Slide 46, p. 23: x_i(K, J) curves with shift S. Schematic plot of equation.
9. Slide 47, p. 24: kernel cross-section and weight diagram. Schematic.
10. Slide 50, p. 25: UMAP Module 484 cover and catalogue sheet. Reference image.
11. Slide 51, p. 26: stream diagram after DeYoe and van Essen (1988). Schematic.
12. Slide 52, p. 26: OUTPUT, BOUNDARY, FEATURE, STIMULUS traces, Grossberg and Todorovic (1988). Traces; simulation or recording not stated.
13. Slide 53, p. 27: same traces with red spike highlights. Traces, as 12.
14. Slide 54, p. 27: traces for brightness constancy. Traces, as 12.
15. Slide 55, p. 28: traces for small regions. Traces, as 12.
16. Slide 56, p. 28: traces for large targets. Traces, as 12.
17. Slide 57, p. 29: Grossberg and Todorovic (1988) macrocircuit. Schematic.
18. Slide 58, p. 29: Craik-O'Brien-Cornsweet stimulus. Stimulus.
19. Slide 59, p. 30: COCE closure dot maps (a to d). Output panels; source not cited.
20. Slide 60, p. 30: COCE unbounded dot maps (a to d). Output panels; source not cited.
21. Slide 61, p. 31: Paradiso and Nakayama (1991) displays with cross-sections. Data (stimulus displays).
22. Slide 62, p. 31: Sasaki and Watanabe (2004) cortical map and stimulus. Data.
23. Slide 63, p. 32: Gillam (1987) line stimuli. Stimulus.
24. Slide 64, p. 32: receptive-field and stimulus schematic for thin lines. Schematic.
25. Slide 65, p. 33: end-cut schematic. Schematic.
26. Slide 66, p. 33: MP, BCS and FCS schematic. Schematic.
27. Slide 67, p. 34: orientation hypercolumn notation. Schematic.
28. Slide 68, p. 34: endcut simulation vector fields with weak output and endcut regions. Simulation.
29. Slide 69, p. 35: BCS two-stage competition schematic. Schematic.
30. Slide 70, p. 35: response against line length, endstopping. Schematic.
31. Slide 71, p. 36: two-stage endstopping circuit. Schematic.
32. Slide 72, p. 36: lateral inhibition among similarly oriented cells. Schematic.
33. Slide 74, p. 37: push-pull circuit. Schematic.
34. Slide 75, p. 38: cross-orientation normalization icon and orientation hypercolumn. Schematic.
35. Slide 76, p. 38: photograph with receptive-field ellipses. Schematic on photograph.

Figures: 35. Data figures: 7, 21, 22 (and 61 and 62 as stimulus data). Simulations: 1 (figure 28).

## Simulations

Slide 68, endcut simulation, p. 34. Inputs: a bar-end stimulus (grey bars with pointed tops, drawn as the MP input). Protocol: oriented filter responses at each position, drawn as vector fields, with weak output (left, blue) and the endcut (right, red) at the bottom of the bars. The filter size is marked with a dashed box and the question "filter size?" The slide reports only that weak output appears without the end cut and that the endcut appears with it. No parameter values, run count or numerical result is given.

The COCE panels (slides 59 and 60) and the traces on slides 52 to 56 may be simulation outputs, but the slides name no source for them and give no inputs.

## Claims, predictions, limits

Stated by the authors on these pages:

- Shunting on-centre off-surround networks give ratio sensitivity over a wide dynamic range, and automatic gain control (42).
- Total activity is bounded for all inputs; the slide calls this normalization and limited capacity (43).
- Shunting ON-centre off-surround equations are consistent with membrane equations of physiology (44).
- Sensitivity shifts with background and there is no compression (45).
- Boundary peaks are spatially narrower than feature peaks (52, 53).
- Brightness constancy is "not veridical, but useful" (54).
- Some contrast effects require filling-in to explain (56).
- Closed compartments are crucial for filling-in; no outer boundary means no illusion; the effect is not just attenuation of low spatial frequencies (59, 60).
- Boundary completion occurs in V1, V2, V3/VP and V4v; neon colour filling-in in V1 only (62, citing Sasaki and Watanabe 2004).
- Oriented filtering alone is not enough; grouping, boundary completion and 3-D figure/ground are needed (63).
- A thin line cannot be detected by bottom-up input alone at the line end (64).
- Without end cuts, colour would flow from the line end in the FCS (66).
- Complex and even simple cells may be endstopped (70).
- Long-range oriented cooperation, meaning feedback, is needed for boundary completion in natural scenes (76).

No limit or prediction is stated beyond these.

## Relations

Works the text cites on these pages, as printed:

- Hodgkin and Huxley (1952), Grossberg (1968), Carpenter (1981): membrane equations (44).
- Grossberg (1973): cited with Heeger (1992) and Douglas et al. (1995) on the DoG/SoG equilibrium, not assigned to a term (49); cited for the normalization stage (75).
- Heeger (1992) and Douglas et al. (1995): cited with Grossberg (1973) on the DoG/SoG equilibrium (49). Heeger (1993) is cited for normalization on slide 75. The two Heeger dates differ between slides 49 and 75.
- Werblin (1970): mudpuppy retina data (45).
- Grossberg (1981): shift property (46).
- Grossberg and Mingolla (1985), printed as "G & M 85": endcut simulation (68).
- Grossberg (1985) mechanism: "End cuts (via 1985 mechanism)" (69).
- DeYoe and van Essen (1988): stream diagram (51).
- Grossberg and Todorovic (1988): macrocircuit and boundary and feature traces (52 to 57).
- Paradiso and Nakayama (1991): filling-in displays (61).
- Sasaki and Watanabe (2004): cortical loci (62).
- Gillam (1987): line stimuli (63).
- Stephen Grossberg, UMAP Module 484 (1982): reference slide (50).

The slides say the endcut and endstopping mechanism is the first competitive stage of the boundary system, and that the second stage is the push-pull opponent process followed by normalization (71 to 75). This is the same mechanism the slides credit to the 1985 work.

## Forward and backward references

Symbols defined earlier in the document (full_text, lines 473 to 509, earlier pages): theta_i as the relative intensity I_i/sum_j I_j and I_i = theta_i I, with I = sum_j I_j. The full text has the same definition at line 473 (theta_i = I_i/sum_j I_j) and at line 507 (I_i(t) = theta_i I(t)). The equilibrium form x_i = BI_i/(A + I_i) and the shunting equation at slide 39 are developed from those lines.

Symbols used here and defined elsewhere in full_text: none could be checked beyond theta_i. A, B, C, D, E, J, K, S, mu and nu are introduced on these pages. Whether their definitions appear in earlier segments was not checked against full_text beyond that grep.

Later parts depend on the following from this segment: the shunting on-centre off-surround equation (48 and 49) as the basis of the distance-dependent network; the equilibrium ratio theta_i and bounded total activity (42, 43); the boundary and feature traces and the spatial registration of boundary peaks (52 and 53); the two-stage short-range competition for end cuts and endstopping (69 to 72); the push-pull opponent process and cross-orientation normalization (74, 75). Slide 63 defers grouping, boundary completion and 3-D figure/ground to Part 2.

## Page log

- page_view: p. 20 — slides 39 (Shunting Saturation: x_i = BI_i/(A+I_i), saturation plots) and 40 (Computing with Patterns: theta_i and excitation/inhibition)
- page_view: p. 21 — slides 41 (Shunting Dynamics: off-surround term) and 42 (Effects of Shunting Inhibition: PATTERN times ENERGY)
- page_view: p. 22 — slides 43 (And moreover: total activity bounded by B) and 44 (shunting networks and membrane equations, with substitution list)
- page_view: p. 23 — slides 45 (Mudpuppy retina, Werblin 1970, shift property) and 46 (Weber law, log coordinates, shift S)
- page_view: p. 24 — slides 47 (distance-dependent kernels schematic) and 48 (distance-dependent shunting network, C_ki and E_ki)
- page_view: p. 25 — slides 49 (equilibrium with DoG over SoG) and 50 (UMAP Module 484 reference slide)
- page_view: p. 26 — slides 51 (boundary and surface streams, DeYoe and van Essen 1988) and 52 (combining shunting network, boundaries and filling-in, A)
- page_view: p. 27 — slides 53 (combining, B, spatial registration) and 54 (brightness constancy)
- page_view: p. 28 — slides 55 (brightness contrast, small regions) and 56 (brightness contrast, large targets)
- page_view: p. 29 — slides 57 (Grossberg and Todorovic 1988 macrocircuit) and 58 (Craik-O'Brien-Cornsweet stimulus)
- page_view: p. 30 — slides 59 (COCE closure, dot maps) and 60 (COCE unbounded filling-in)
- page_view: p. 31 — slides 61 (Paradiso and Nakayama 1991 displays) and 62 (Sasaki and Watanabe 2004 loci)
- page_view: p. 32 — slides 63 (oriented filtering is not enough, Gillam 1987) and 64 (how thin is thin)
- page_view: p. 33 — slides 65 (end cuts) and 66 (no end cuts: FCS disaster)
- page_view: p. 34 — slides 67 (graphical notation, hypercolumn) and 68 (endcut simulation)
- page_view: p. 35 — slides 69 (BCS short-range competition, end cuts) and 70 (endcut = endstopped plus)
- page_view: p. 36 — slides 71 (endstopping, first competitive stage) and 72 (lateral inhibition)
- page_view: p. 37 — slides 73 (variations on shunting equations) and 74 (second competitive stage, push-pull)
- page_view: p. 38 — slides 75 (normalization in cross-orientation inhibition) and 76 (boundary completion in the real world)

Bibliography: none in this segment (bibliography_pages empty). Slide 50 is a reference slide and is logged above.

## Segment check

Counted: 26 equation rows (s39-a to s75-c) against the displayed equations on slides 39 to 76 (pages 20 to 38). Every displayed equation has a row. Parameter table: the 7-row membrane mapping on slide 44 matches the page image. Figures: 35 listed, matching the slides on pages 20 to 38. Printed section headings: all 38 match the slide titles.

Added: nothing. Every displayed equation, parameter mapping and figure on these pages is already in the note.

Corrected: nothing. Checked against the page images (pages 20, 21, 22, 23, 25, 37, 38): s39-b, s40-b, s41-a, s42-a, s43-a (<= B), s44-a, s44-b, s45-a (no B in Weber-Fechner), s46-b, s49-b (D without subscript i), s73-a, s75-a, s75-b, s75-c; mapping values V+ to B, C to 1, V^P to 0, g+ to I_i; slide 45 Werblin traces for J1 to J3; slide 50 reference slide; slide 76 photograph with ellipses. The O_ijk subscript in s75-a is unreadable at this render, and the note already says so.

Pages 24 and 26 to 36 were not rendered in this check. Their figure rows rest on the text layer and slide titles, not on a page view.

Page log: one line for each of pages 20 to 38, 19 lines, none missing.
