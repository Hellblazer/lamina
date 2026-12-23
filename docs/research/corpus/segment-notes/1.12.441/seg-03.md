# Segment 3 of 3: PDF pages 35 to 50 (printed pages 34 to 49)

Page numbering: PDF page N carries printed page number N-1. Citations below use PDF pages, with printed numbers in brackets where they differ.

## Scope

PDF pages 35 to 41 (printed 34 to 40) are the reference list, continued from the end of the main text. PDF page 35 opens mid-entry with the end of a reference begun on PDF 34 (journal pages 19:307-318) and runs alphabetically from Crowley to Yoshioka. PDF 36 carries Ghosh and Shatz (1994) through Grossberg and Raizada (2000). PDF 37 carries Grossberg and Williamson (2001) through Kostovic and Rakic (1990), which ends mid-entry. PDF 38 carries the end of that entry and Linsker through Meinecke (1989). PDF 39 carries Miller (1992) through Reid and Alonso (1995). PDF 40 carries Rojer and Schwartz (1990) through Swindale (1992). PDF 41 carries Tootell (1998) through Yoshioka (1996). Bibliography pages: 35 to 41.

PDF pages 42 to 50 (printed 41 to 49) are Appendix A, "Model Equations". The appendix gives the full network equations of the laminar model of visual development used in the paper: retina, lateral geniculate nucleus (LGN), cortical subplate, layers 4, 2/3 and 6, and the interlaminar weights. The appendix states that the equations are chosen to match the FACADE model of 3-D vision and figure-ground perception (Grossberg 1994, 1997; Grossberg and McLoughlin 1997; Grossberg et al. 2002). It points to Grossberg and Williamson (2001) for earlier horizontal-connection development in layer 2/3. The text says the reader can study the Results-section simulations before these equations (PDF 42). Nothing on these pages reports simulation results.

## Content by section

Bibliography (PDF 35 to 41). Alphabetical list of cited works. Works cited elsewhere in this segment and relevant to the model include Grossberg (1968, 1976, 1980) for the outstar and instar laws, Carpenter and Grossberg (1987, cited in text, not in this list segment), Gaudiano and Grossberg (1991), Elliott and Shadbolt (1999), Papaioannou and White (1972), Kaplan, Purpura and Shapley (1987), Galuske and Singer (1996), Welikey and Katz (1999, spelled as printed in the text), Berardi and Maffei (1999, cited in text), Sclar et al. (1985), Skottun et al. (1987), Maunsell et al. (1999), Purves (1988), Callaway (1998b) and Ghosh (1995). Bibliography only; no figures or tables.

Appendix A, PDF 42 (printed 41). Introduction and notation. Superscripts name the areas: (R) retina, (L) LGN, (S) subplate, (3), (4), (6) layers 2/3, 4, 6. Subscripts give cell position i, j and the region l, which takes four values: Contra-ON, Contra-OFF, Ipsi-ON, Ipsi-OFF. The subplate input has no l, and neither does anything in the cortex, because all retinal regions converge on each cortical layer. Implementation: Matlab on a dual 1.4 GHz Athlon running Linux. Retina solved at steady state; other continuous equations with an adaptive step-size Runge-Kutta 4,5 method; weight equations on a slower time scale with Euler's method. Each stage runs 20,000 to 100,000 input iterations until the weights converge.

Retina, PDF 42 to 43 (printed 41 to 42). Retinal inputs are thresholded normal random numbers, giving 5 to 10 percent of cells active, which the text ties to spontaneous LGN activity (Papaioannou and White 1972; Kaplan et al. 1987). Shunting retinal activity (eq. 1) is driven by an on-center/off-surround Gaussian filter (eq. 2). Patterned-vision simulations use random rectangles after eye opening (Grossberg and Williamson 2001): seven rectangles per input, luminance uniform on 0 to 2, side lengths grown one pixel per iteration with stop probability 0.1, wrap-around in x and y.

LGN, PDF 43 to 44 (printed 42 to 43). Retinal outputs are half-wave rectified, then fed through a feedforward on-center/off-surround network (eq. 3). LGN activity is multiplicatively modulated by subplate feedback (eq. 3, eq. 4). The subplate-to-LGN top-down weights are learned by an outstar law (eq. 7). LGN outputs are threshold-linear (eq. 6), which the text ties to linear X cells; cortical outputs are sigmoid signal functions (eq. 5), which the text ties to Sclar et al. (1985), Skottun et al. (1987) and Maunsell et al. (1999).

Subplate, PDF 45 to 46 (printed 44 to 45). Subplate activity (eq. 8) combines feedforward input from LGN, gated by adaptive bottom-up weights (eq. 9, 11), with on-center/off-surround feedback, including additive feedback from layer 4 in simulations where layer 4 is present. The authors cite isotropic subplate connections (Galuske and Singer 1996) and layer-4 feedback to subplate (Callaway 1998b; Ghosh 1995). Habituative transmitters z (eq. 10) stop the earliest-learning cells from dominating. The bottom-up LGN-to-subplate weights are instar-learned with conservation of total weight per subplate cell (eq. 11), following Carpenter and Grossberg (1987), Grossberg (1976, 1980), with the limit attributed to trophic factors (Purves 1988). The authors say conservation plays a role in forming ocular dominance columns: without it, the ipsilateral eye does not take territory in the subplate (Elliott and Shadbolt 1999 cited as a similar model).

Layer 4, PDF 46 to 47 (printed 45 to 46). Layer 4 activity (eq. 12) follows the subplate form, with a modulatory term J(4) for BDNF level, set to 1 unless stated. LGN-to-layer-4 weights are instar-learned, with conservation (eq. 14, 15). The weights start at zero, so subplate input dominates early and instructs the layer 4 pattern. The text says random initial weights also learn the subplate maps.

Layer 2/3 long-range connection development, PDF 47 to 48 (printed 46 to 47). Layer 2/3 activity (eq. 16) receives feedforward input only from the subplate. Horizontal connections within layer 2/3 are adaptive (eq. 18, 19), with habituative gating (eq. 17). The authors say these lateral weights start at zero and that input correlations from the subplate guide their outgrowth; recurrent bursts appear as the connections develop, citing Welikey and Katz (1999) as printed in the text.

Layer 6, PDF 48 to 49 (printed 47 to 48). Layer 6 (eq. 20 to 23) follows the layer 4 form, with LGN-to-layer-6 weights conserving each LGN cell's total output (eq. 23). Layer 6 to LGN top-down weights are outstar-learned (eq. 24).

Development of interlaminar connections, PDF 49 to 50 (printed 48 to 49). Layer 6-to-4 weights (eq. 25) and layer 4-to-2/3 weights (eq. 26) are instar-learned. Two stages: first, interlaminar weights develop while the subplate still drives the network. Substitutions for that stage are given in the text (the combined term in eq. 4, the summed subplate plus layer-6 term in eqs. 12 and 13, and the summed subplate plus layer-3 term in eq. 16). Second, the subplate is removed once the interlaminar connections partly develop, and the text says the network stays stable: the subplate terms are dropped from eq. 4, eq. 12, eq. 13 and eq. 16. Rates A(43) = A(64) = 0.01.

## Architecture and mechanisms

- Retina (PDF 43, eq. 1, 2): shunting on-center/off-surround with Gaussian kernels; steady-state solve.
- LGN (PDF 43, 44, eq. 3 to 7): on-center/off-surround with multiplicative subplate feedback; threshold-linear output; top-down outstar weights to subplate-driven feedback.
- Subplate (PDF 45, 46, eq. 8 to 11): on-center/off-surround with feedforward LGN input through adaptive weights; horizontal positive (F(x^S)) and negative feedback; additive layer-4 feedback when layer 4 exists; habituative transmitter z^S (eq. 10); conserved instar bottom-up weights (eq. 11). Spatial limit on LGN input: u^2 + v^2 <= 16.
- Layer 4 (PDF 46, 47, eq. 12 to 15): as subplate, with habituative transmitter z^(4) (eq. 13), modulatory J(4), and conserved LGN-to-layer-4 instar weights (eq. 14, 15). Spatial limit u^2 + v^2 <= 16.
- Layer 2/3 (PDF 47, 48, eq. 16 to 19): feedforward input only from subplate; on-center/off-surround with habituative transmitter z^(3) gating horizontal lateral connections (eq. 17, 18); adaptive lateral instar weights (eq. 19), spatial limit u^2 + v^2 <= 144.
- Layer 6 (PDF 48, 49, eq. 20 to 24): as layer 4, with its own habituative transmitter (eq. 21), conserved LGN-to-layer-6 weights (eq. 22, 23), outstar top-down weights to LGN (eq. 24). Spatial limit u^2 + v^2 <= 16.
- Interlaminar (PDF 49, 50, eq. 25, 26): layer 6 to layer 4 and layer 4 to layer 2/3 instar weights, first developed with subplate present and then with the subplate removed.
- Learning rules named: outstar (eq. 7, 24; Grossberg 1968, 1980), instar (eq. 11, 15, 19, 23, 25, 26; Carpenter and Grossberg 1987; Grossberg 1976, 1980). Conservation is applied in eq. 11, 15, 23.

## Equations

Each row lists the label as printed, what it defines, the equation as read from the image, the variables, and the PDF page. The shunting and kernel forms follow the image; where the text layer and the image differ, the image is used and noted.

| Label | Defines | Equation | Variables | PDF page |
|---|---|---|---|---|
| (1) | Retinal shunting activity | dx^(R)_ijl/dt = -A^(R) x^(R)_ijl + (B^(R) - x^(R)_ijl) sum_uv G^(R+)_ijuv I^(R)_uvl - (C^(R) + x^(R)_ijl) sum_uv G^(R-)_ijuv I^(R)_uvl | x^(R) retinal activity; I^(R) retinal input; A, B, C leakage and reversal potentials; G^(R+/-) on/off kernels | 43 |
| (2) | Normalized 2-D Gaussian kernel | G^(R+/-)_ijuv = (1 / (2 pi (sigma^(R+/-))^2)) exp(-((u-i)^2 + (v-j)^2) / (2 sigma^(R+/-)^2)) | sigma^(R+/-) kernel widths | 43 |
| (3) | LGN activity with subplate gain | dx^(L)_ijl/dt = -A^(L) x^(L)_ijl + (B^(L) - x^(L)_ijl) sum_uv G^(L+)_ijuv [D^(L) I^(L)_uvl + 1] [x^(R)_uvl]^+ - (C^(L) + x^(L)_ijl) sum_uv G^(L-)_ijuv [E^(L) I^(L)_uvl + 1] [x^(R)_uvl]^+ | x^(L) LGN activity; I^(L) subplate feedback; D, E gains; [.]^+ threshold | 43 |
| (4) | Subplate feedback to LGN | I^(L)_ijl = sum_uv F(x^(S)_uv) w^(SL)_uvijl | F sigmoid signal; w^(SL) top-down weights | 44 |
| (5) | Sigmoid signal function | F(x^(S)) = T(x^(S))^n / (T(x^(S))^n + f^n) | n, f fixed for all layers | 44 |
| (6) | Threshold function | T(x^(S)) = x^(S) if x^(S) >= Gamma^(S), otherwise 0 | Gamma follows the superscript of the input | 44 |
| (7) | Outstar learning, subplate to LGN | dw^(SL)_uvijl/dt = A^(SL) F(x^(S)_uv) [T(x^(L)_ijl) - w^(L)_uvijl] | Image confirms the (L) superscript on the weight. Gated by F(x^(S)); tracks T(x^(L)) | 44 |
| (8) | Subplate activity | dx^(S)_ij/dt = -A^(S) x^(S)_ij + (B^(S) - x^(S)_ij) sum_uv G^(S+)_ijuv z^(S)_uv [I^(S)_uv + D^(S)(F(x^(S)_uv) + F(x^(4)_uv))] - (C^(S) + x^(S)_ij) sum_uv G^(S-)_ijuv [I^(S)_uv + E^(S)(F(x^(S)_uv) + F(x^(4)_uv))] | I^(S) LGN input; z^(S) habituative transmitter; x^(4) layer 4 activity; D, E feedback gains. Text layer shows I_ij in the second sum; image shows I_uv | 45 |
| (9) | LGN input to subplate | I^(S)_ij = sum_uvl T(x^(L)_uvl) w^(LS)_uvlij | w^(LS) bottom-up adaptive weights | 45 |
| (10) | Habituative transmitter, subplate | dz^(S)_ij/dt = A^(Sz)(1 - z^(S)_ij) - B^(Sz) z^(S)_ij [I^(S)_ij + D^(S)(F(x^(S)_ij) + F(x^(4)_ij))]^2 | Habituation rate proportional to the square of the gated input | 45 |
| (11) | Conserved instar law, LGN to subplate | dw^(LS)_uvlij/dt = A^(LS) F(x^(S)_ij) [T(x^(L)_uvl)(B^(LS) - sum_pqr w^(LS)_pqrij) - w^(LS)_uvlij sum_(pqr != uvl) T(x^(L)_pqr)] | B^(LS) total-weight limit; sum over all LGN positions and layers | 46 |
| (12) | Layer 4 activity | dx^(4)_ij/dt = -A^(4) x^(4)_ij + (B^(4) - x^(4)_ij) sum_uv G^(4+)_ijuv z^(4)_uv J^(4) [I^(4)_uv + D^(4)(F(x^(S)_uv) + F(x^(4)_uv))] - (C^(4) + x^(4)_ij) sum_uv G^(4-)_ijuv J^(4) [I^(4)_uv + E^(4)(F(x^(S)_uv) + F(x^(4)_uv))] | J^(4) BDNF modulation (1 unless stated) | 46 |
| (13) | Habituative transmitter, layer 4 | dz^(4)_ij/dt = A^(4z)(1 - z^(4)_ij) - B^(4z) z^(4)_ij [I^(4)_ij + D^(4)(F(x^(S)_ij) + F(x^(4)_ij))]^2 | | 47 |
| (14) | LGN input to layer 4 | I^(4)_ij = sum_uvl T(x^(L)_uvl) w^(L4)_uvlij | | 47 |
| (15) | Conserved instar law, LGN to layer 4 | dw^(L4)_uvlij/dt = A^(L4) F(x^(4)_ij) [T(x^(L)_uvl)(B^(L4) - sum_pqr w^(L4)_pqrij) - w^(L4)_uvlij sum_(pqr != uvl) T(x^(L)_pqr)] | Weights start at zero | 47 |
| (16) | Layer 2/3 activity | dx^(3)_ij/dt = -A^(3) x^(3)_ij + (B^(3) - x^(3)_ij) sum_uv G^(3+)_ijuv [z^(3)_uv I^(3)_uv + D^(3) F(x^(S)_uv)] - (C^(3) + x^(3)_ij) sum_uv G^(3-)_ijuv [I^(3)_uv + E^(3) F(x^(S)_uv)] | Feedforward source is subplate only | 48 |
| (17) | Habituative transmitter, layer 2/3 | dz^(3)_ij/dt = A^(3z)(1 - z^(3)_ij) - B^(3z) z^(3)_ij (I^(3)_ij)^2 | | 48 |
| (18) | Horizontal input, layer 2/3 | I^(3)_ij = sum_uv F(x^(3)_uv) w^(3)_uvij | | 48 |
| (19) | Instar law, horizontal weights | dw^(3)_uvij/dt = A^(3w) F(x^(3)_ij) [F(x^(3)_uv) - w^(3)_uvij] | Limited to u^2 + v^2 <= 144 | 48 |
| (20) | Layer 6 activity | dx^(6)_ij/dt = -A^(6) x^(6)_ij + (B^(6) - x^(6)_ij) sum_uv G^(6+)_ijuv z^(6)_uv [I^(6)_uv + D^(6)(F(x^(S)_uv) + F(x^(6)_uv))] - (C^(6) + x^(6)_ij) sum_uv G^(6-)_ijuv [I^(6)_uv + E^(6)(F(x^(S)_uv) + F(x^(6)_uv))] | | 48 |
| (21) | Habituative transmitter, layer 6 | dz^(6)_ij/dt = A^(6z)(1 - z^(6)_ij) - B^(6z) z^(6)_ij [I^(6)_ij + D^(6)(F(x^(6)_ij) + F(x^(S)_ij))]^2 | | 49 |
| (22) | LGN input to layer 6 | I^(6)_ij = sum_uvl T(x^(L)_uvl) w^(L6)_uvlij | | 49 |
| (23) | Conserved instar law, LGN to layer 6 | dw^(L6)_uvlij/dt = A^(L6) F(x^(6)_ij) [T(x^(L)_uvl)(B^(L6) - sum_pqr w^(L6)_pqrij) - w^(L6)_uvlij sum_(pqr != uvl) T(x^(L)_pqr)] | | 49 |
| (24) | Outstar law, layer 6 to LGN | dw^(6L)_uvijl/dt = A^(6L) F(x^(6)_uv) [T(x^(L)_ijl) - w^(6L)_uvijl] | | 49 |
| (25) | Instar law, layer 6 to layer 4 | dw^(64)_uvij/dt = A^(64) F(x^(4)_ij) [F(x^(6)_uv) - w^(64)_uvij] | Two-stage protocol, see Simulations | 49 |
| (26) | Instar law, layer 4 to layer 2/3 | dw^(43)_uvij/dt = A^(43) F(x^(3)_ij) [F(x^(4)_uv) - w^(43)_uvij] | Two-stage protocol, see Simulations | 50 |

Equations printed without numbers: none. Inline stage-substitution expressions for interlaminar development are on PDF 50 and are not numbered.

## Parameters

Values as printed. Where the text layer and image differ, the image value is given. Each row names the page and where the constant is used.

Retina (PDF 43, eq. 1, 2): A(R) = 1; B(R) = 5; C(R) = 5; sigma(R+) = 1/sqrt(2); sigma(R-) = 3/sqrt(2).

LGN (PDF 44, eq. 3 to 7): A(L) = 1; B(L) = 5; C(L) = 5; D(L) = 10; E(L) = 10; sigma(L+) = 1/sqrt(2); sigma(L-) = 3/sqrt(2); A(SL) = 0.25; Gamma(S) = 0.001 (threshold for subplate signal, eq. 6); n = 3; f = 0.8; Gamma(L) = 0.3 (threshold for LGN, eq. 6).

Subplate (PDF 46, eq. 8 to 11): A(S) = 1; B(S) = 6; C(S) = 6; D(S) = 20; E(S) = 20; sigma(S+) = 3/(4 sqrt(2)); sigma(S-) = 3/sqrt(2); Gamma(4) = 0.001; A(Sz) = 0.5; B(Sz) = 5; A(LS) = 0.25; B(LS) = 5. Spatial limit u^2 + v^2 <= 16 for LGN inputs to each subplate cell (PDF 46).

Layer 4 (PDF 47, eq. 12 to 15): A(4) = 1; B(4) = 6; C(4) = 6; D(4) = 30; E(4) = 30; sigma(4+) = 3/(4 sqrt(2)); sigma(4-) = 3/sqrt(2); A(4z) = 0.5; B(4z) = 5; A(L4) = 0.25; B(L4) = 5; J(4) = 1 unless varied. Spatial limit u^2 + v^2 <= 16 (PDF 47).

Layer 2/3 (PDF 48, eq. 16 to 19): A(3) = 1; B(3) = 10; C(3) = 10; D(3) = 10; E(3) = 10; sigma(3+) = sqrt(2); sigma(3-) = 2 sqrt(2); Gamma(3) = 0.01; A(3z) = 0.05; B(3z) = 0.5; A(3w) = 0.01. Spatial limit u^2 + v^2 <= 144 for horizontal connections (PDF 48).

Layer 6 (PDF 49, eq. 20 to 24): A(6) = 1; B(6) = 6; C(6) = 6; D(6) = 30; E(6) = 30; sigma(6+) = 3/(4 sqrt(2)); sigma(6-) = 3/sqrt(2); Gamma(6) = 0.001; A(6z) = 0.5; B(6z) = 5; A(L6) = 0.25; B(L6) = 5; A(6L) = 0.25. Spatial limit u^2 + v^2 <= 16 (PDF 49).

Interlaminar (PDF 50, eq. 25, 26): A(64) = 0.01; A(43) = 0.01.

Stimulus constants: 5 to 10 percent of retinal cells active (PDF 42); seven rectangles per input, luminance uniform on 0 to 2, growth stop probability 0.1 per iteration (PDF 43). Run length 20,000 to 100,000 iterations per stage (PDF 42).

## Figures and tables

None on PDF 35 to 50. The equation table above is the only tabular content of this segment, and the appendix has no parameter tables beyond the inline lists.

## Simulations

Two protocols are described; no results are reported on these pages.

1. Stage protocol (PDF 42, 43). Matlab; retina at steady state; RK4,5 adaptive step for continuous equations; Euler for weights; 20,000 to 100,000 iterations per stage until weights converge. Inputs: thresholded normal noise (5 to 10 percent active) for the unpatterned stage, and random rectangles after eye opening.
2. Two-stage interlaminar protocol (PDF 49, 50). Interlaminar weights (eq. 25, 26) develop while the subplate remains, with the substitutions given; then the subplate terms are removed from eq. 4, 12, 13 and 16, and the authors say the network remains stable. Parameters A(43) = A(64) = 0.01.

Where the authors describe a parameter change: J(4) varied to model BDNF-driven change in GABA and glutamate release (Berardi and Maffei 1999), default 1 (PDF 47). The text also says that removing conservation from eq. 11 stops the ipsilateral eye from taking territory (PDF 46).

## Claims, predictions, limits

Stated by the authors in these pages:
- The equations are consistent with FACADE and extend earlier horizontal-connection work to subplate-driven interlaminar development (PDF 42).
- The subplate instructs the layer 4 weight pattern early, when LGN-to-layer-4 weights are small; the pattern is later stabilized by layer 4 circuitry (PDF 47).
- Random initial LGN-to-layer-4 weights also learn the subplate maps (PDF 47).
- Weight conservation (eq. 11) plays a role in ocular dominance column formation; without it the ipsilateral eye does not take territory in the subplate (PDF 46).
- Horizontal layer 2/3 connections guided by subplate input correlations produce recurrent bursts, as in vivo (PDF 48).
- The network remains stable after the subplate is removed (PDF 50).
- Spatial limits on connections are for computational efficiency; the authors say that extending the limit gave no qualitative change (PDF 46).

Limits the authors state: the zero initial weight assumption is not necessary (PDF 47). The authors justify the rectangle stimuli by saying visual objects have linear contours at a sufficiently small spatial scale (PDF 43).

## Relations

- Builds on: FACADE model (Grossberg 1994, 1997; Grossberg and McLoughlin 1997; Grossberg et al. 2002) for equation form (PDF 42).
- Extends: Grossberg and Williamson (2001), horizontal-connection development in layer 2/3 (PDF 42, 43).
- Uses learning laws from Grossberg (1968, 1976, 1980) and Carpenter and Grossberg (1987) (PDF 44, 46).
- Cites anatomy for the subplate and layer 4 connections: Galuske and Singer (1996) for isotropic subplate connections; Callaway (1998b) and Ghosh (1995) for layer 4 feedback to subplate (PDF 45).
- Compares with Elliott and Shadbolt (1999) on trophic-factor limits (PDF 46), and with Gaudiano and Grossberg (1991) on habituation (PDF 46).
- Grounds threshold-linear LGN output in the linear properties of LGN X cells (PDF 44), and contrasts it with sigmoid cortical outputs, citing Sclar et al. 1985, Skottun et al. 1987 and Maunsell et al. 1999 (PDF 44).

## Forward and backward references

- Symbols defined in the main text and used here: the spatial coordinates, the cell-position subscripts, and the reference to the Results section for data simulations (PDF 42). The main-text definition of the paper's aims is in the earlier segments (not verified in full_text for this note).
- Symbols defined here and used earlier: none located in this segment's pages.
- Terms referenced as defined elsewhere: "F" and "T" defined in eq. 5 and 6 on PDF 44; the threshold superscript rule is stated next to eq. 6.
- Later parts depend on: the interlaminar development results (eq. 25, 26) and the claim that the network is stable after subplate removal. Whether later sections report those results is in the Results pages outside this segment.
- Full_text check: I did not search the whole-document extraction for earlier definitions of the subplate, habituative transmitter or J(4). Those are defined in this appendix on PDF 45 and 47.

## Page log

text_layer: p. 35 (PDF) — bibliography, Crowley (1999) through Ghosh and Shatz (1993); ends printed 34. Page image not viewed; no equations, parameters or figures.
text_layer: p. 36 (PDF) — bibliography, Ghosh and Shatz (1994) through Grossberg and Raizada (2000); ends printed 35. Page image not viewed.
text_layer: p. 37 (PDF) — bibliography, Grossberg and Williamson (2001) through Kostovic and Rakic (1990), ends mid-entry at printed 36. Page image not viewed.
text_layer: p. 38 (PDF) — bibliography, end of Kostovic and Rakic entry, then Linsker through Meinecke (1989); ends printed 37. Page image not viewed.
text_layer: p. 39 (PDF) — bibliography, Miller (1992) through Reid and Alonso (1995); ends printed 38. Page image not viewed.
text_layer: p. 40 (PDF) — bibliography, Rojer and Schwartz (1990) through Swindale (1992); ends printed 39. Page image not viewed.
text_layer: p. 41 (PDF) — bibliography, Tootell (1998) through Yoshioka (1996); ends printed 40. Page image not viewed.
page_view: p. 42 (PDF) — Appendix A heading and notation; Retina heading; retinal input text; printed 41
page_view: p. 43 (PDF) — retinal stimulus description; eq. 1, 2; retina parameters; LGN start, eq. 3; printed 42
page_view: p. 44 (PDF) — eq. 4 to 7; LGN parameters; printed 43
page_view: p. 45 (PDF) — subplate; eq. 8 to 10; printed 44
page_view: p. 46 (PDF) — eq. 11; subplate parameters; layer 4 heading; eq. 12; printed 45
page_view: p. 47 (PDF) — eq. 13 to 15; layer 4 parameters; layer 2/3 heading; printed 46
page_view: p. 48 (PDF) — eq. 16 to 20; layer 2/3 parameters; layer 6 heading; printed 47
page_view: p. 49 (PDF) — eq. 21 to 25; layer 6 parameters; interlaminar heading; printed 48
page_view: p. 50 (PDF) — eq. 26; two-stage protocol; A(43), A(64); printed 49; lower 60 percent blank

## Segment check

Counted: 26 numbered equations (1) to (26) on PDF 43 to 50, and the unnumbered stage-substitution expressions on PDF 50. Each has a row. Parameter lines: 7 paragraphs (retina, LGN, subplate, layer 4, layer 2/3, layer 6, interlaminar), all in the Parameters section. Figures and tables: none. Printed headings: Appendix A, Retina, Lateral Geniculate Nucleus, Subplate, Layer 4, Layer 2/3 Long-Range Connection Development, Layer 6, Development of Interlaminar Connections; each is covered by the note's sections. Nothing was missing from the equation table.

Checked against the page images (200 dpi, PDF 42 to 50): eqs 1, 3, 4, 7, 8, 10, 11, 12, 13, 14, 15, 16, 21, 25, 26; parameters for retina sigma, LGN sigma, subplate sigma, layer 2/3 sigma, layer 6 sigma and Gamma(4); the stage protocol and the J(4) variation. All match the note except the items below.

Corrected:
- Scope, PDF 36 to 41: the bibliography mapping was off by one page. PDF 36 is Ghosh and Shatz (1994) to Grossberg and Raizada (2000); PDF 37 is Grossberg and Williamson (2001) to Kostovic and Rakic (1990, partial); PDF 38 runs from that entry's end to Meinecke (1989); PDF 39 is Miller (1992) to Reid and Alonso (1995); PDF 40 is Rojer (1990) to Swindale (1992); PDF 41 is Tootell (1998) to Yoshioka (1996).
- Eq. (7) row: the weight superscript is (L) as printed; the image confirms it. The "hard to read" remark is removed.
- Subplate section and claims: "conservation is needed for ocular dominance columns to form" is now "plays a role in" them. The authors say "plays a role".
- Relations: "Contrasts with the claim that LGN X cells are linear" is now "Grounds threshold-linear LGN output in the linear properties of LGN X cells", which is what the text says.
- Page log, PDF 35 to 41: these pages were read from the text layer only. The earlier "page_view ... rendered at 130 dpi" entries were not backed by a viewed image, so they are relabelled text_layer with the corrected page contents. The pages hold no equations, parameters or figures.

Added: nothing from outside the document.
