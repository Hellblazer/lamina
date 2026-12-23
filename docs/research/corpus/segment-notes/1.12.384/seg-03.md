# 1.12.384 segment 3 of 3: Appendix A, motion levels 2 (end) to 6, form system, Tables A1 and A2, references

## Scope

PDF pages 39 to 57 (printed pages 38 to 56). Printed headings on these pages:

- Appendix A: 3D FORMOTION equations, parameters and implementation (begins before this segment, printed p. 36 or earlier)
- I. Motion system, continued: Level 2 (end, printed p. 38), Level 3: Short-range motion filter (p. 38), Level 4: Spatial competition and opponent direction inhibition (p. 39), Level 5: Formotion capture and long-range filter (p. 40), Level 6: Directional grouping and suppression in depth (p. 41), with an attention term (p. 42)
- II. Form system (p. 42): Level 1 Input (p. 42), Level 2 Simple cells (p. 43), Level 3 Complex cells (p. 43), Level 4 Hypercomplex cells (p. 44), orientation competition (p. 45), Level 5 Long-range bipole grouping (p. 45), T-junction criterion (p. 46)
- Table A1 (motion parameters, pp. 48-49) and Table A2 (form parameters, p. 50)
- References (pp. 51-56, continuing to the end of the list on the last PDF page)

This part of the document is the implementation appendix for the 3D FORMOTION model. It gives the equations of the motion stream (transient cells, directional interneurons, short-range and long-range filters, MT and MST competition) and of the form stream (a reduced FACADE: simple cells, complex cells, hypercomplex cells, orientation competition, bipoles), the rule for choosing a depth for a boundary (A43), and two tables that set the 3D FORMOTION constants next to the constants of the earlier models they were taken from. The text says that the form system is a reduced version of FACADE in which filling-in is not simulated.

## Content by section

Level 2 (end, printed p. 38). Directional interneurons c^d_ij (A7) and directional transient cells e^d_ij (A8). Each responds to the non-directional transient input b_ij at its own position and is inhibited by the opponent-direction interneuron one cell away in the direction d. The text says this is why a bar arriving from the null direction is vetoed and why motion is initially ambiguous across several directions, consistent with the aperture problem. Parameters A3=5, B3=2, C3=0.5, K3=20 and A4=30, B4=1, C4=0.5, K4=20 (see Parameters).

Level 3, short-range motion filter (printed pp. 38-39). Motion is accumulated in direction d over an elongated Gaussian receptive field G (A9, A10) at two scales s. The rectified output is thresholded with scale-specific thresholds theta_1=0.04 and theta_2=0.08, so that the larger scale prefers larger speeds. The text says speed did not vary much in the simulations, and that speed-depth correlation could assign depth order in richer scenes. The text refers to Chey et al. (1997, 1998) for speed sensitivity.

Level 4, spatial competition and opponent direction inhibition (printed p. 39). A shunting equation (A11) combines within-direction spatial competition through an anisotropic excitatory kernel J (A12, sigma_x=2.5, sigma_y=0.5) and an isotropic inhibitory kernel K (A13, sigma=4, offset one cell opposite to d) with inhibition from the opponent direction. The text describes supersampling: a 3-pixel motion sequence is scaled to 9 pixels up to Level 4 only to keep simulation times reasonable. Displays were computed piece-wise for memory reasons: four segments of each Lorenceau-Alais shape in 60 x 60 networks, then subsampled by 3 at Level 5 (A14). The text says the four segments do not interact at Level 2-4 scale, which it gives as the reason piecewise processing is acceptable there, and that the same parameters were used for all displays.

Level 5, formotion capture and long-range filter (printed p. 40). MT cells q (A14) take the V1 motion signal H weighted by a feedforward gain K_e and by V2 boundaries z~ weighted by K_z (K_e much smaller than K_z). Boundaries also inhibit unmatched motion signals through an off-surround Gaussian I (A15). The text says that with no boundary input the motion stream still activates MT (K_e term alone, no inhibition), and that the boundary term selects motion at the boundary and at its depth. The boundary input is an idealised one-cell-wide version of V2 output (A38, A43).

Level 6, directional grouping and suppression in depth (printed pp. 41-42). MT layer 2/3 cells m (A16) receive long-range motion N (A17, with the squared-input winner-take-all argument, citing Grossberg 1973, 1988), top-down MST matching feedback through a wide isotropic kernel P (A19, sigma=8), and direction-specific suppression weights w^de (A20: 0 for the same direction, 1 for other directions, 2 for the opposite direction). MST activity T (A21) is a winner-take-all stage with recurrent inhibition, and suppresses the same direction at the far depth if it wins at the near depth. The text says this keeps one direction from being represented in both depths, and that in transparent motion suppressing one direction in a depth lets the other win there (p. 42). Attention enters as a single Gaussian spot O (A22) and was used only in the chopstick simulations with invisible occluders, to break the symmetry between the two chopsticks. The text says the attention spot is placed at the top-left chopstick end.

II. Form system, Level 1 (printed p. 42). Input is a simplified LGN signal as one-cell-wide boundaries in separate ON and OFF channels, motivated by black-and-white images. The text says that no ON-OFF interaction is simulated.

Level 2, simple cells (printed p. 43). Oriented even and odd filters (A25, A26) convolve the ON and OFF inputs. The text gives sigma values for two scales and four orientations, but only the vertical filter's values are stated. No figure is cited in this sub-section.

Level 3, complex cells (printed p. 43). The simple-cell outputs are combined by opposite polarity (A27) into G, and complex cells c (A28) receive MT feedback M^s (A29) as an excitatory gain on G, and a V2 boundary bias. A competition term across scales S not equal to s allows a boundary orientation to be represented at one depth only. The text says that MT feedback reaches layer 2/3 of V1 via apical dendrites in layer 1 (Callaway 1998; Shipp and Zeki 1989), and that the feedback is scale- and depth-specific but neither orientation- nor direction-specific.

Level 4, hypercomplex cells (printed pp. 44-45). End-stopping stage y (A30), with on-centre and off-surround feedforward inputs from complex cells (A31, A32) and feedback from bipoles (A33, A34). The text says the off-surround from bipoles (A34) breaks the stems of T-junctions from their tops during figure-ground separation. The orientation competition stage n (A35) uses Gaussian kernels across the four orientations (A36, A37) so that orthogonal orientations suppress each other most strongly.

Level 5, long-range bipole grouping (printed p. 45). Bipole cells z (A38) pool collinear hypercomplex signals from two opposite flanks, A (A41) and B (A42), with a one-to-one offset h=5 along the orientation and anisotropic widths sigma_x=1, sigma_y=2 for the vertical bipole; other orientations are rotations. The bipole signal H (A39) rectifies a sum of two thresholded branches and a direct input. The text says that both flanks must be active to fire H without direct input, so bipoles complete boundaries across gaps. A40 is the signal function.

T-junction criterion (printed p. 46). Without explicit T-junction detectors, the form system is assumed to resolve depth once one boundary orientation wins: alpha (A43) is the ratio of total bipole activation for orientation r to the competing orientation R in a circular neighbourhood of radius 5 cells, and a boundary is fixed at depth 1 when alpha exceeds a threshold T. The text does not give a numerical value for T on these pages. Winning boundaries are replaced by idealised one-cell-wide boundaries z~, and the V2-to-MT signal Z^s is the sum over orientations of the bipole outputs. The text says the full boundary separation in depth (Kelly and Grossberg 2000; Grossberg and Yazdanbakhsh 2005) was not implemented.

Table A1, motion parameters (printed pp. 48-49). Three columns: 3D FORMOTION value, equation number, and Grossberg et al. (2001) value. Transcribed in full under Parameters.

Table A2, form parameters (printed p. 50). Three columns: 3D FORMOTION value, equation number, and Grossberg and Kelly (2000) value. Transcribed in full under Parameters.

References (printed pp. 51-56). Alphabetical bibliography of about 150 entries. The reference list on these pages includes Chey et al. (1997, 1998), Grossberg (1973, 1988), Grossberg et al. (2001), Grossberg and Rudd (1992), Kelly and Grossberg (2000), Cao and Grossberg (2005), Fang and Grossberg (2004), Grossberg and Swaminathan (2004), Grossberg and Yazdanbakhsh (2005), Lorenceau and Alais (2001), Callaway (1998), Shipp and Zeki (1989), Baloch et al. (1997, 1998), Pack and Born (2001), Pack et al. (2004), Treue and Maunsell (1999), Duncan et al. (2000), Shimojo et al. (1989), Anstis (1990) (chopstick illusion), Weiss et al. (2002), and Zhou et al. (2000).

## Architecture and mechanisms

Motion stream, as used in these pages (stage names as in the appendix):

- Directional interneurons c^d and directional transient cells e^d, inhibited by opponent-direction cells (printed p. 38).
- Short-range anisotropic filter f^ds with two scales and rectified thresholds (p. 39).
- Spatial competition h^ds with anisotropic excitatory kernel J and isotropic inhibitory kernel K, plus opponent direction inhibition F^Ds (p. 39).
- MT motion-boundary stage q^ds with V2 boundary input z~ and inhibitory off-surround I (p. 40).
- MT layer 2/3 cells m^ds with long-range filter N^ds, MST feedback T^es, and direction suppression w^de (p. 41).
- MST cells T^ds with winner-take-all recurrence, a depth suppression from near (s=1) to far (s=2), and an attention term O (p. 42).
- MT-to-V1 feedback M^s through apical dendrites into V1 complex cells (p. 43).

Form stream: simple cells S (p. 43), complex cells c with MT and V2 modulation (p. 43), hypercomplex cells y with complex-cell and bipole feedback (p. 44), orientation competition n (p. 45), and bipoles z with the T-junction ratio alpha for depth separation (pp. 45-46).

Mechanisms with a stated purpose on these pages: squaring in the long-range filter, claimed to favour winner-take-all dynamics (p. 41); depth-specific bias on V1 complex cells from V2 boundaries, to keep a boundary at one depth (p. 43); T-junction stem breaking by bipole-driven off-surround (p. 44).

## Equations

Each row is one numbered display on these pages. Transcribed from the page images (pages 39-47). Brackets [ ]+ are the rectifier as printed. Symbols are as printed; "ds" is direction and scale, "rs" is orientation and scale or depth.

| Label | What it defines | Equation (transcribed) | Variables | PDF page |
|---|---|---|---|---|
| A7 | Directional interneuron c^d_ij | dc^d_ij/dt = A3 ( -B3 c^d_ij + C3 b_ij - K3 [c^D_XY]+ ) | b_ij transient input; c^D_XY opposite-direction interneuron offset one cell in d; D opposite of d | 39 |
| A8 | Directional transient cell e^d_ij | de^d_ij/dt = A4 ( -B4 e^d_ij + C4 b_ij - K4 [c^D_XY]+ ) | as A7. The text's parameter sentence writes K3 here; the equation and Table A1 say K4 | 39 |
| A9 | Short-range filter f^ds_ij | df^ds_ij/dt = A5 ( -f^ds_ij + sum_XY E^d_XY G^ds_ijXY ) | E^d rectified e^d; G Gaussian field, scale s | 39 |
| A10 | Receptive field G^ds_ijXY | G^ds_ijXY = G exp( -0.5 [ ((X-i)/sigma^s_x)^2 + ((Y-i)/sigma^s_y)^2 ] ) | G = 0.15; sigma^s values in Parameters. Printed as (Y-i); the other kernels use (Y-j) | 39 |
| A11 | Spatial competition h^ds_ij | dh^ds_ij/dt = A6 ( -h + (1-h) sum_XY F^ds_XY J^ds_ijXY - (0.1+h) [ C6 sum_XY F^ds_XY K^ds_ijXY + D6 F^Ds_ij ] ) | F rectified f minus threshold; D6 opponent inhibition | 40 |
| A12 | Excitatory kernel J^ds_ijXY | J/(2 pi sigma_x sigma_y) exp( -0.5 [ (X-i)^2/sigma_x^2 + (Y-j)^2/sigma_y^2 ] ) | sigma_x=2.5, sigma_y=0.5; J=2 | 40 |
| A13 | Inhibitory kernel K^ds_ijXY | K/(2 pi sigma^2) exp( -0.5 [ (X-i)^2 + (Y-j)^2 ] / sigma^2 ) | sigma=4; K=2 | 40 |
| A14 | MT motion-boundary cell q^ds_ij | dq^ds_ij/dt = A7 ( -q + (1-q) H^ds_ij (K_e + K_z z~^s_ij) - K_b (1+q) sum_XY z~^s_XY I^s_ijXY ) | H V1 motion output; z~ V2 boundary; I off-surround | 41 |
| A15 | Off-surround kernel I^s_ijXY | I/(2 pi sigma^2) exp( -0.5 [ (X-i)^2 + (Y-j)^2 ] / sigma^2 ) | I=0.1, sigma=6 | 41 |
| A16 | MT layer 2/3 cell m^ds_ij | dm^ds_ij/dt = A8 ( -m + (1-m) N^ds_ij - D8 (1+m) sum_{e,XY} w^de [T^es_XY]+ P^s_ijXY ) | N long-range motion; T MST activity; P wide kernel | 42 |
| A17 | Long-range input N^ds_ij | N^ds_ij = [ sum_XY (Q^ds_XY)^2 L^ds_ijXY - theta_n ]+ | Q = [q]+; squaring for winner-take-all | 42 |
| A18 | Anisotropic kernel L^ds_ijXY | L/(2 pi sigma_x sigma_y) exp( -0.5 [ ((X-i)/sigma_x)^2 + ((Y-i)/sigma_y)^2 ] ) | sigma_x=10, sigma_y=4 in text; Table A1 gives 4 and 10 (see Parameters); L=20; theta_n=0.03 | 42 |
| A19 | Wide kernel P^s_ijXY | (1/(2 pi sigma^2)) exp( -0.5 [ (X-i)^2 + (Y-j)^2 ] / sigma^2 ) | sigma=8 | 42 |
| A20 | Direction weight w^de | w^de = 0 if e=d; 1 if e not equal to d and e not equal to D; 2 if e=D | D opposite of d | 42 |
| A21 | MST cell T^ds_ij | dT^ds_ij/dt = A9 ( -T + (1-T) M^ds_ij (1+O^ds_ij) - D9 sum_{D,XY} w^dD [T^es_XY]+ P^s_ijXY - C9 sum_{s<S} T^ds_ij ) | M = [m]+; O attention; the last sum is across depths | 43 |
| A22 | Attention term O^ds_ij | O^ds_ij = A exp( -0.5 [ (x0-i)^2 + (y0-j)^2 ] / sigma^2 ) | sigma=2, A=0.05; (x0,y0) top-left chopstick end | 43 |
| A23 | Simple cell S^rs,ON/OFF,even | S^rs,ON/OFF,even_ij = [ sum_pq s^rs,even_ijpq X^ON/OFF_pq - sum_pq s^rs,even_ijpq X^OFF/ON_pq ] | X input; s even filter; bracket is the rectifier as printed | 44 |
| A24 | Simple cell S^rs,ON/OFF,odd | S^rs,ON/OFF,odd_ij = [ sum_pq s^rs,odd_ijpq X^ON/OFF_pq - sum_pq s^rs,odd_ijpq X^OFF/ON_pq ] | as A23 with odd filter | 44 |
| A25 | Odd filter s^rs,odd_ijpq | exp( -0.5 [ (i-p)^2/sigma_x^2 + (j-q)^2/sigma_y^2 ] ) - exp( -0.5 [ (i-p-h)^2/sigma_x^2 + (j-q)^2/sigma_y^2 ] ) | sigma_x, sigma_y per scale; h=1 | 44 |
| A26 | Even filter s^rs,even_ijpq | k1 exp( -0.5 [ (i-p)^2/sigma_x^2 + (j-q)^2/sigma_y^2 ] ) - k2 exp( -0.5 [ (i-p-h)^2/sigma_x^2 + (j-q)^2/sigma_y^2 ] ) - k2 exp( -0.5 [ (i-p+h)^2/sigma_x^2 + (j-q)^2/sigma_y^2 ] ) | k1=1.6, k2=0.8, h=1; vertical filter sigma_x=0.75, sigma_y=1 (r1) or 2.5 (r2) | 44 |
| A27 | Complex-cell input G^rs_ij | G^rs_ij = | S^rs,even,ON - S^rs,even,OFF | + | S^rs,odd,ON - S^rs,odd,OFF | | Absolute values as printed | 44 |
| A28 | Complex cell c^rs_ij | dc^rs_ij/dt = A2 ( -c + B2 (1-c) G (1 + kex M^s_ij + kv2 z~^rs_ij) - D2 (1+c) sum_{S not equal s} c^rs_ij ) | M^s MT feedback; z~ V2 boundary; the text gives no value for kv2 | 44 |
| A29 | MT feedback to V1 | M^s_ij = sum_d [ M^ds_ij - theta_MT ]+ | M^ds = [m]+ from A16 | 44 |
| A30 | Hypercomplex cell y^rs_ij | dy^rs_ij/dt = A3 ( -0.1 y + (1-y) [C4 + C7] - (y+1) [E4 + E7] ) | A3 is reused here (also the motion constant A3 in A7); C4, E4 from complex cells, C7, E7 from bipoles | 45 |
| A31 | On-centre C4^rs_ij | C4 = (C / (2 pi sigma_c^2)) sum_pq exp( -0.5 [(i-p)^2 + (j-q)^2] / sigma_c^2 ) C^rs_pq | C=1, sigma_c=0.5; C^rs_pq = [c]+ | 45 |
| A32 | Off-surround E4^rs_ij | E4 = (E / (2 pi sigma_s^2)) sum_pq exp( -0.5 [(i-p)^2 + (j-q)^2] / sigma_s^2 ) C^rs_pq | E=1, sigma_s=1 | 45 |
| A33 | Bipole to hypercomplex on-centre | C7^rs_ij = k_ex Z^rs_ij | k_ex=0.02; Z = [z]+ | 45 |
| A34 | Bipole off-surround | E7^s_ij = k_inh sum_r sum_pq (E / (2 pi sigma_s^2)) exp( -0.5 [(i-p)^2 + (j-q)^2] / sigma_s^2 ) Z^rs_pq | k_inh=0.2; summed over orientations r | 45 |
| A35 | Orientation competition n^rs_ij | dn^rs_ij/dt = A4 ( -n + (1-n) sum_{d in 1..4} C^dr Y^ds_ij - (n+1) sum_{d in 1..4} E^dr Y^ds_ij ) | Y = [y]+ | 46 |
| A36 | Excitatory orientation kernel C^dr | (c / (2 pi sigma_c^2)) exp( -0.5 ((d-r)/sigma_c)^2 ) | c=0.5, sigma_c=0.5 | 46 |
| A37 | Inhibitory orientation kernel E^dr | (s / (2 pi sigma_s^2)) exp( -0.5 ((d-r)/sigma_s)^2 ) | s=0.75, sigma_s=0.75 | 46 |
| A38 | Bipole cell z^rs_ij | dz^rs_ij/dt = A5 ( -z + H^rs_ij - (1+z) H^Rs_ij ), R perpendicular to r | competition with orthogonal orientation | 46 |
| A39 | Bipole input H^rs_ij | H^rs_ij = [ g(A^rs_ij) + g(B^rs_ij) + k_N N^rs_ij - theta_1 ]+ | N = [n]+ | 46 |
| A40 | Signal function g(x) | g(x) = [x - theta_2]+ / ( D2 + [x - theta_2]+ ) | D2 = 0.2, theta_2 = 0.3 | 46 |
| A41 | Bipole branch A^rs_ij | A^rs_ij = sum_pq exp( -0.5 [ (i-p)^2/sigma_x^2 + (j-q-h)^2/sigma_y^2 ] ) N^rs_pq | sigma_x=1, sigma_y=2, h=5 (vertical bipole) | 46 |
| A42 | Bipole branch B^rs_ij | B^rs_ij = sum_pq exp( -0.5 [ (i-p)^2/sigma_x^2 + (j-q+h)^2/sigma_y^2 ] ) N^rs_pq | as A41, opposite flank | 47 |
| A43 | Depth ratio alpha | alpha = ( sum_ij Z^rs_ij ) / ( sum_ij Z^Rs_ij ) >= T | circular neighbourhood radius 5 cells; T not given | 47 |

Note on A22: the text gives (x0,y0) as the top-left chopstick end, and A22 has sigma^2 in the denominator, as printed.

Notes on symbol use. The letters A3, A4, A5 and D2 are used in both streams with different values (motion A3=5, form A3=50; motion A4=30, form A4=100; motion A5=50 and form A5=50 with a different equation; D2 is the complex-cell competition constant 10 in A28 and the bipole signal-function constant 0.2 in A40). The page does not flag these reuses.

## Parameters

Constants with a value on these pages, by equation. Page numbers are printed page numbers (PDF page = printed + 1 here).

Motion stream:
- A3=5, B3=2, C3=0.5, K3=20 (A7; p. 38)
- A4=30, B4=1, C4=0.5, K4=20 (A8; p. 38. The text writes K3=20 for this equation)
- Short-range filter Gaussian: G=0.15; s=1 sigma_x=1.5, sigma_y=0.5; s=2 sigma_x=2.5, sigma_y=0.5 (A10; p. 39)
- Thresholds theta_1=0.04 (s=1), theta_2=0.08 (s=2) (A9 threshold; p. 39)
- A5=50 (A9; p. 39)
- Supersampling factor 3; four 60 x 60 segments per display; Level 5 subsampling by 3 (p. 39-40)
- A6=50, C6=5, D6=100 (A11; p. 39)
- J=2, kernel sigma_x=2.5, sigma_y=0.5 (A12; p. 39)
- K=2, sigma=4 (A13; p. 39)
- A7=100, K_e=1, K_z=10, K_b=0.12, I=0.1, sigma=6 (A14, A15; p. 40)
- A8=200, D8=5 (A16; p. 41)
- Long-range L: text gives sigma_x=10, sigma_y=4, L=20, theta_n=0.03 for horizontal motion (A17, A18; p. 41)
- Wide kernel P: sigma=8 (A19; p. 41)
- Direction weights w^de: 0, 1, 2 (A20; p. 41)
- A9=400, C9=1, D9=10 (A21; p. 42)
- Attention A=0.05, sigma=2 (A22; p. 42)

Form stream:
- Simple cell filter: vertical filter sigma_x=0.75 (both scales), sigma_y=1 (r1) and 2.5 (r2); h=1; k1=1.6, k2=0.8 (A25, A26; p. 43)
- A2=2, B2=1, k_ex=25, theta_MT=0.15, D2=10 (A28, A29; p. 44)
- A3=50, C=E=1, sigma_c=0.5, sigma_s=1, k_ex=0.02, k_inh=0.2 (A30 to A34; p. 45)
- A4=100, sigma_c=0.5, sigma_surr=0.75, c=0.5, s=0.75 (A35 to A37; p. 45)
- A5=50 (A38; p. 46)
- Bipole: sigma_x=1, sigma_y=2, h=5 (A41, A42; p. 46); D=0.2 (text) or D2=0.2 (Table A2), theta_1=0.5, theta_2=0.3, k_N=1.5 (A39, A40; p. 46)
- Depth ratio radius 5 cells (A43; p. 46); threshold T: not given

Table A1, motion parameters (printed p. 48-49). Columns: 3D FORMOTION value; equation number; Grossberg et al. (2001) value.

- Level 2: A1 10 (eq 5; 2001: 10); B1 3 (5; 1); C1 1 (5; 2); A2 0.01 (6; 0.03); K2 20 (6; 100); A3 5 (7; 1); B3 2 (7; 1); C3 0.5 (7; 1); K3 20 (7; 10); A4 30 (8; 10); B4 1 (8; 1); C4 0.5 (8; 1); K4 20 (8; 10)
- Level 3: A5 50 (9; 4); sigma_x s=1 0.5 (10; 0.5); sigma_y s=1 1.5 (10; 1.5); sigma_x s=2 0.5 (10; 0.5); sigma_y s=2 2.5 (10; 2.5); theta s=1 0.04 (9; 0.25); theta s=2 0.08 (9; 0.5)
- Level 4: A6 50 (11; 20); C6 5 (11; 10); D6 100 (11; no equiv); sigma_x J 0.5 (12; 0.5); sigma_y J 2.5 (12; 2.5); sigma_x K 4 (13; 4); sigma_y K 4 (13; 4)
- Level 5: A7 100 (14; no equiv); K_e 1 (14; no equiv); K_z 10 (14; no equiv); K_b 0.12 (14; no equiv); sigma 6 (15; no equiv)
- MT: A8 200 (16; 1); D8 5 (16; 1); sigma_x L 4 (18; 20); sigma_y L 10 (18; 20); theta L 0.03 (17; 0)
- MST: A9 400 (21; 1); C9 1 (21; 0.01); D9 10 (21; 1)

Table A2, form parameters (printed p. 50). Columns: 3D Formotion value; equation number; Grossberg and Kelly (2000) value.

- Simple cells: sigma_x s=1 0.75 (25, 26; 0.75); sigma_y s=1 1 (25, 26; 1); sigma_x s=2 0.75 (25, 26; 1); sigma_y s=2 2.5 (25, 26; 1.25)
- Complex cell: A2 2 (28; 0.01); B2 1 (28; 15); k_ex 25 (28; no equiv); theta_MT 0.15 (29; no equiv); D2 10 (28; 1)
- Hypercomplex cell: A3 50 (30; 0.1); k_ex 0.02 (33; 1); k_inh 0.2 (34; 1); sigma_c 0.5 (31; 1); sigma_surr 1 (32; 2)
- Orientation competition: A4 100 (35; 1); sigma_c 0.5 (36; 0.5); sigma_surr 0.75 (37; 0.75)
- Bipoles: A5 50 (38; 1); D2 0.2 (40; 0.1); k_N 1.5 (39; 0); theta_1 0.5 (39; 0.1); theta_2 0.3 (40; 0)

Table A2 lists sigma_x s=2 as 0.75 in the 3D FORMOTION column, while A25 and A26 give sigma_x for the vertical filter as 0.75 (r1, r2). The text on p. 43 says sigma_x r1 = sigma_x r2 = 0.75. The two agree.

## Figures and tables

- Table A1 (PDF pp. 49-50, printed pp. 48-49). Motion parameter comparison, transcribed above. It is a table of values only.
- Table A2 (PDF p. 51, printed p. 50). Form parameter comparison, transcribed above.
- No figures are on these pages. The text cites Figure 7 (layers 4C-4B) for supersampling on printed p. 39 (PDF 40); the figure itself is outside this segment.

## Simulations

Two protocols appear on these pages.

First, Lorenceau-Alais displays (printed pp. 39-40). Protocol: supersample the motion sequence by 3 up to Level 4; process each of four shape segments in a 60 x 60 network; subsample by 3 and combine into one 60 x 60 display at Level 5. Inputs: the Lorenceau-Alais shape motion (no values given here). Parameters: the same as other displays. Reported results on these pages: none. The text says the procedure was chosen to give enough motion span for the motion mechanisms, given that the shape's corners are invisible.

Second, chopsticks with invisible occluders (printed pp. 42-43). Protocol: a single Gaussian attention spot O (A22) at the top-left chopstick end, in the near depth (s=1) and rightward direction (d=5), with A=0.05 and sigma=2. Parameter change relative to the other displays: O is nonzero only here. Reported results: the text says the bias lets one motion signal win in D1, so that the rightward motion of one chopstick is represented at depth D1. These pages give no numerical result for this display.

The text says the complete dynamics of boundary separation in depth were not implemented (p. 46), and filling-in was not simulated (p. 42).

## Claims, predictions, limits

Claims stated in these pages by the authors:
- Motion from unambiguous feature-tracking signals propagates to ambiguous positions through the large kernel P (A19), so one direction wins per point (p. 41).
- Squaring in the long-range filter leads to winner-take-all dynamics (p. 41).
- MT feedback modulates V1 complex cells in a scale- and depth-specific but orientation- and direction-nonspecific way (p. 43). The text labels this a model prediction ("the model predicts that MT feedback...", p. 43).
- MT-to-V1 feedback may also modulate layer 4 or V1, but this projection "would have no effect" on the targeted data (p. 44).
- Bipole completion of boundaries over gaps (p. 45).

Limits stated by the authors:
- Binocular inputs not considered; filling-in not simulated; full FACADE boundary separation in depth not implemented (p. 42, 46).
- ON and OFF channels not interacting (p. 42).
- Piecewise processing: the four segments are said not to interact at Level 2-4 scale; interactions become essential at Level 5 and later (p. 40).
- The T-junction ratio criterion (A43) is an algorithmic stand-in; the text says it is applied after one boundary wins at depth D1 (p. 46).
- Speed did not vary much in the simulations (p. 38).

## Relations

Works the text says the model builds on, extends, replaces or contrasts with, as printed:
- Grossberg et al. (2001): Table A1 gives its parameter values beside this model's. The transparency bias in A22 is described as similar to the one used in Grossberg et al. (2001).
- Grossberg and Kelly (2000): the source of the values Table A2 compares with this paper's form parameters. The text calls the form system a reduced FACADE and gives no year for it.
- Grossberg and Swaminathan (2004); Grossberg and Yazdanbakhsh (2005); Cao and Grossberg (2005); Fang and Grossberg (2004); Kelly and Grossberg (2000): the depth and figure-ground mechanisms the form system relies on without simulating them.
- Chey et al. (1997, 1998): speed sensitivity from scale-dependent thresholds.
- Baloch et al. (1997, 1998): listed in the reference list only; the body text of these pages does not cite them.
- Callaway (1998); Shipp and Zeki (1989): anatomy for MT-to-V1 apical feedback (p. 43).
- Lorenceau and Alais (2001): the Lorenceau-Alais displays used for the simulations (pp. 39-40).
- Anstis (1990) (chopstick illusion) and Shimojo et al. (1989) (occlusion and aperture): listed in the reference list only; the body text on pp. 42-43 describes the chopstick display without citing them.
- Grossberg (1973, 1988): winner-take-all from squaring (p. 41).

## Forward and backward references

Backward (defined before these pages, or in the earlier segments):
- A1 to A6: the general neuron equation (A5 in the full text, "A_I B_I x_ij^p ... C_I") and the Level 1-2 transient cell definitions. Appendix text before printed p. 38. Full text lines around 425 to 450 of /private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/text/1.12.384.md.
- I_ij (A4): input boundaries. The Level 5 passage on printed p. 40 cites them as "(Equation A4)"; the boundary-replacement passage on p. 46 names I_ij with no equation number. Defined on an earlier page of the appendix.
- b_ij (non-directional transient cell activity, sum of ON and OFF channels): defined at Level 2 in the full text, before printed p. 38.
- H^ds_ij (V1 motion output, Level 4): used in A14 and A16.
- Figure 7 is cited on printed p. 39 (supersampling, layers 4C-4B). Figure 6 and Table 1 are not cited on these pages.

Forward (used later):
- A38 and A43 (bipole z and the T-junction ratio) are described as the source of the boundary input in the motion stream (A14), so the motion stream depends on the form stream here.
- The MST suppression D1 to D2 (A21) is described as important for motion transparency simulations (p. 42). No transparency simulation is reported on these pages.
- No figure number other than Figure 7 is cited on these pages, so where the Lorenceau-Alais and chopstick results are shown is not stated here.

## Page log

- page_view: p. 39 (printed 38), Level 2 end (A7, A8), Level 3 begins (A9, A10); equations and text, no figure.
- page_view: p. 40 (printed 39), Level 4 (A11 to A13), supersampling text; equations and text.
- page_view: p. 41 (printed 40), Level 5 (A14, A15), start of MT layer 2/3 (text); equations and text.
- page_view: p. 42 (printed 41), MT layer 2/3 (A16 to A20), Level 6 begins; equations and text.
- page_view: p. 43 (printed 42), Level 6 MST (A21, A22), form system Level 1 text; equations and text.
- page_view: p. 44 (printed 43), simple cells (A23 to A26), complex cells (A27 to A29); equations and text.
- page_view: p. 45 (printed 44), hypercomplex cells (A30 to A34); equations and text.
- page_view: p. 46 (printed 45), orientation competition (A35 to A37), bipoles (A38 to A41); equations and text.
- page_view: p. 47 (printed 46), bipole branch B (A42), T-junction criterion (A43); equations and text.
- page_view: p. 48 (printed 47), blank page, page number only.
- page_view: p. 49 (printed 48), Table A1 (motion parameters), first part.
- page_view: p. 50 (printed 49), Table A1, continuation (Level 5 to MST).
- page_view: p. 51 (printed 50), Table A2 (form parameters).
- page_view: p. 52 (printed 51), bibliography (References begins), Abbott to Carandini; bibliography.
- page_view: p. 53 (printed 52), bibliography, Carandini to Grossberg 1991; bibliography.
- page_view: p. 54 (printed 53), bibliography, Grossberg 1994 to Hupe et al. 1998; bibliography.
- page_view: p. 55 (printed 54), bibliography, Hupe and Rubin to Pack et al. 2001; bibliography.
- page_view: p. 56 (printed 55), bibliography, Pack and Born 2001 to Sincich and Horton 2002; bibliography.
- page_view: p. 57 (printed 56), bibliography, Sincich and Blasdel 2001 to Zhou et al. 2000; bibliography, last page of the list.

Bibliography pages: PDF 52 to 57 (printed 51 to 56), confirmed as a reference list.

## Segment check

Counted: 37 numbered displays (A7 to A43) on PDF pages 39 to 47; every one has a row. Two parameter tables (Table A1 on PDF 49-50, Table A2 on PDF 51); both read against the page images, every row present. No figures on PDF 39-57. Printed headings: all listed in Scope, none missing. Page log: a line for every page 39 to 57. The page log cites p. 48 (printed 47) as blank; the image agrees.

Added: nothing. No equation, table row, heading or page was missing.

Checked against page images (PDF 39, 40, 44, 46, 47, 49, 50, 51): equations A7 to A13, A23 to A28, A35 to A43 (21 rows); Table A1 and Table A2 values; parameters A4=100, A5=50, A6=50, C6=5, D6=100, k_ex=0.02, Kb=0.12; the Lorenceau-Alais supersampling passage, the Level 3 speed passage and the T-junction criterion passage. The note matched on all of these except the items below.

Corrected (old to new):
- A9 PDF page 40 to 39. A10 PDF page 40 to 39 (both on PDF 39, printed p. 38).
- A41 PDF page 47 to 46 (PDF 46 holds A35 to A41; PDF 47 holds A42 and A43).
- Figures and tables: Table A1 "p. 48" to PDF 49-50 (printed 48-49); Table A2 to PDF 51 (printed 50). Figure 7 is cited on printed p. 39, inside this segment; the old line put it outside.
- Level 2 simple cells: removed "Figure 7 is referred to ... for the layer organisation" (no such citation on these pages).
- Level 4: "so the piecewise processing is exact for those levels" to "which it gives as the reason piecewise processing is acceptable there" (the text does not say exact).
- Scope: removed "the text says the appendix gives the mathematical definitions of the six motion stages (main text, Motion system)"; not on these pages.
- Claims: "Motion signals from feature-tracking signals are amplified ... by spatial competition and opponent inhibition (Level 3-4)" to the statement on p. 41 that unambiguous feature-tracking signals propagate through P (A19). The old wording was not in the text.
- Relations: Baloch et al. (1997, 1998) are in the reference list only; the old "cited in the motion Level 1 text" and "earlier model of ON and OFF boundaries" were not on these pages. Grossberg et al. (2001): old "precursor model, not depth-specific" was not stated; now Table A1 comparison and the transparency-bias comparison in A22.
- Forward refs: "Figures 10 and 12" was not in these pages; replaced with the statement that only Figure 7 is cited here. Simulations: "main-text figure legends (Figure 12)" replaced with "These pages give no numerical result for this display."
- Backward refs: Figure 6 and Table 1 are not cited on these pages; Figure 7 corrected as above.
- Page log: p. 40 A10 to A13 changed to A11 to A13 (A10 is on PDF 39). PDF 46 log now lists A38 to A41 (was A38 only); PDF 47 log lists A42 and A43 (was A39 to A42 plus A43).

Not checked: the backward-reference lines on A1 to A6 and the line about A5 in the full text (outside these pages); the page-view claims for PDF 41, 42, 43, 45 and 52 to 57 were not re-rendered in this check, but their text layer agrees with the log.
