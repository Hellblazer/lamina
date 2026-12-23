# Segment 4 of 4: PDF pp. 49 to 64 (journal pp. 47 to 62)

tumbler 1.12.389. Grossberg and Myers (1999), "The resonant dynamics of speech perception: Interword integration and duration-dependent backward effects." PDF page N is journal page N minus 2. Every page of the segment was rendered and viewed at 130 dpi, the equation pages (PDF 60 to 63) and the parameter page (PDF 64) at 200 dpi.

## Scope

PDF pp. 49 to 64. Printed headings on these pages: the closing paragraph of Section 9 (PDF 49, journal 47, with no heading printed on this page); AUTHOR NOTE (PDF 50, journal 48); Reference (PDF 51 to 59, journal 49 to 57); APPENDIX (PDF 60, journal 58), with the subheadings "A. ARTWORD Model Equations", "Item Working Memory" (PDF 60), "List Chunking Network" (PDF 61), "Transmitter Dynamics" (PDF 62) and "Input to working memory" (heading at foot of PDF 62, text on PDF 63); "B. Parameters Used in ARTWORD Simulations" (PDF 63), with the parameter paragraphs for Sections 6.1 to 7 (PDF 63 and 64).

This part closes the paper. The last paragraph of Section 9 says the ARTWORD account of resonant events extends to auditory stream formation, geminate and cluster consonants, and other speech phenomena, and names the integration of pitch perception and phoneme networks as future work. The appendix gives the differential equations of the model (A1 to A5), the duration functions that map segment durations to item inputs (A6 to A8), and the parameter values used in the simulations of Sections 6 and 7. The reference list runs over nine pages, and the author note names the funding and the correspondence address.

## Content by section

Section 9, closing paragraph (PDF 49). The authors say that the resonant events in speech are also found in other attentive brain systems, citing Grossberg (1995, 1999d). They list the open fronts: pitch perception (Cohen, Grossberg and Wyse 1995), phoneme processing (Boardman et al. 1999; Cohen and Grossberg 1997), and the link to higher-level speech and streaming networks. No result is reported here.

Author note (PDF 50). Funding by AFOSR, DARPA, ONR and NSF for Grossberg, and by AFOSR, DARPA and ONR for Myers. Correspondence to Grossberg at Boston University, Department of Cognitive and Neural Systems, steve@cns.bu.edu. The printed note has the spelling "shold".

Appendix A, ARTWORD Model Equations (PDF 60 to 62). The appendix says the equations extend Grossberg et al. (1997) to chunks that take several items, using the masking field architecture of Cohen and Grossberg (1986, 1987). The item working memory is a shunting network (Grossberg 1973). Its top-down signal to an item is gated by the Heaviside function of the item's own activity, so expectations cannot activate an item without bottom-up input. The text states the roles of the three inhibitory terms: the automatic gain term beta, the on-center off-surround term kappa, and passive decay alpha. The chunk layer (A2) has self-excitation scaled by list length, passive decay smaller than the item decay, and mutual inhibition whose strength grows with list overlap. The text gives the reason the chunk inhibition is predominantly inhibitory early: g has the smaller constant 0.15 squared against 0.75 squared in f. Transmitters follow the Grossberg (1969) law, with habituation by activity (Gaudiano and Grossberg 1991), and the appendix cites Abbott et al. (1997) and Markram and Tsodyks (1996) for similar laws in cortex.

Appendix A, Input to working memory (PDF 62 to 63). The item input is a fixed acoustic-phonetic pathway, assumed learned earlier, following Boardman et al. (1999). Its duration rule applies to the three items /t/, /tʃ/ and /ʃ/. The other items get fixed pulses of equal amplitude and duration. The text gives the range of the /t/ input as 10 ms to 41 ms and states that the /tʃ/ input rises with silence and falls exponentially with noise, while /ʃ/ is complementary.

Appendix B, Parameters (PDF 63 to 64). Items are indexed 1 to 8 as /g/, /r/, /ei/, /t/, /tʃ/, /ʃ/, /I/, /p/. Chunks are indexed 1 to 4 as GRAY, GREAT, CHIP, SHIP. The fixed values for all simulations are listed under Parameters below. Parameter sets for Sections 6.1, 6.2, 6.3, 6.4 and 7 are given in turn, each with its own thresholds, weights and inhibition coefficients.

Reference (PDF 51 to 59). An alphabetical list from Abbott to Wickelgren. It includes the works the text cites for the model: Boardman et al. (1999), Bradski, Carpenter and Grossberg (1994), Carpenter and Grossberg (1991), Cohen and Grossberg (1986, 1987), Grossberg (1969, 1973, 1976a, 1976b, 1978a, 1980, 1986), Grossberg and Stone (1986), Grossberg, Boardman and Cohen (1997), Gaudiano and Grossberg (1991), Repp et al. (1978), Samuel et al. (1982, 1983), and TRACE (Elman and McClelland 1986; McClelland and Elman 1986), Shortlist (Norris 1994), and Cohort (Marslen-Wilson 1987). The entries are as printed in this reference list, and some carry printed typos.

## Architecture and mechanisms

Item working memory (A1, PDF 60). Shunting units with excitation from bottom-up input I_i and from top-down chunk signals, gated by H(w_i), tau_ij, the chunk transmitter z_ju, and the chunk threshold. Inhibition from alpha decay, beta times the summed chunk activity (automatic gain control), and kappa times the summed other items (on-center off-surround). PDF 60 and 61.

Chunk layer (A2, PDF 61). Masking field with list-length normalization rho over phi_j, list-length-scaled self-excitation phi_j f(u_j) z_ju, passive decay delta, and mutual inhibition psi_kj g(u_k). PDF 61.

Transmitter gates (A4, A5, PDF 62). Item and chunk transmitters with recovery rate epsilon, and habituation by linear and quadratic activity-dependent terms lambda and mu. The gates allow resetting of chunk activation by habituative collapse (PDF 62). The text gives the item gate on the item-to-chunk path (z_wi) and the chunk gate on the top-down path (z_uj).

Acoustic-phonetic input (A6 to A8, PDF 63). Item durations for the three affricate and fricative items as functions of silence SD and noise ND.

Thresholds. Bottom-up item threshold gamma_iw (0.12 for every item, PDF 63). Top-down chunk threshold gamma_ju defined inline (PDF 60) and given per section (PDF 64).

## Equations

Labels as printed, and the PDF page of each. The rows check against the page images at 200 dpi.

| Label | What it defines | Transcription from the image | Variables | PDF page |
|---|---|---|---|---|
| (A1) | Item working memory | dw_i/dt = Gamma [ (1 - w_i)(I_i + eta H(w_i) sum over j<->i of tau_ij u_j^+ z_ju) - w_i (alpha + beta sum_k u_k + kappa sum over k != i of w_k) ] | w_i, I_i, u_j, z_ju, tau_ij, eta, H, alpha, beta, kappa, Gamma | 60 |
| inline, App. A | Top-down chunk signal | u_j^+ = max(u_j - gamma_ju, 0) | u_j, gamma_ju | 60 |
| (A2) | List chunk | du_j/dt = Gamma [ (1 - u_j)( (rho/phi_j) sum over i<->j of tau_ji w_i^+ z_iw + phi_j f(u_j) z_ju ) - u_j (delta + sum over k != j of psi_kj g(u_k)) ] | u_j, w_i^+, z_iw, z_ju, rho, phi_j, tau_ji, delta, psi_kj | 61 |
| inline, App. A | Bottom-up item signal | w_i^+ = max(w_i - gamma_iw, 0) | w_i, gamma_iw | 61 |
| (A3) | Signal functions | f(x) = x^2/(0.75^2 + x^2); g(x) = x^2/(0.15^2 + x^2) | x | 61 |
| (A4) | Item transmitter | dz_wi/dt = (1 - z_wi) epsilon - z_wi [lambda w_i^+ + mu (w_i^+)^2] | z_wi, epsilon, lambda, mu | 62 |
| (A5) | Chunk transmitter | dz_uj/dt = (1 - z_uj) epsilon - z_uj [lambda u_j^+ + mu (u_j^+)^2] | z_uj, epsilon, lambda, mu | 62 |
| (A6) | Duration of /t/ | 10 + 0.025 (ND - 52) sqrt(SD^+) | ND, SD, SD^+ = max(SD - 10, 0) | 63 |
| (A7) | Duration of /tʃ/ | (4.5) 2^(-0.025 ND) min(SD, (ND + 18)/2) | ND, SD | 63 |
| (A8) | Duration of /ʃ/ | ND - Duration of /tʃ/ | ND | 63 |

The psi rule is stated in the text, not as a numbered equation. Appendix A gives psi_kj proportional to |K|(|K ∩ J| + 1) (PDF 62). Appendix B gives psi_kj = |K|(|K ∩ J|) unless otherwise noted, and phi_j = |{tau_ij : tau_ij > 0}| (PDF 63). The two forms are not reconciled on these pages.

## Parameters

Fixed for all simulations (PDF 63): Gamma = 0.7; alpha = 0.03; kappa = 0.1; beta = 1; rho = 70; delta = 0.02; lambda = 0.10; mu = 3.0; gamma_iw = 0.12 for all i; epsilon = 0.01 in Section 6 and 0.05 in Section 7.

Section 6.1 and Figures 9 and 10 (PDF 63 to 64): chunks u_1 = GRAY and u_2 = CHIP as printed; gamma_1u = 0.12; gamma_2u = 0.14; eta = 0; tau_11 = 0.1333; tau_21 = 0.2333; tau_31 = 0.4334; tau_12 = 0.1000; tau_22 = 0.1500; tau_32 = 0.2500; tau_42 = 1.2000; all other tau_ij = 0; psi_12 = psi_21 = 12. The /g/ pulse runs 0 to 62 ms in Figure 9. In Figure 10, /g/, /r/, /ei/ run 62 ms each from t = 0.

Section 6.2 and Figure 11 (PDF 64): as 6.1 except eta = 3. Item /t/ follows /ei/ for 62 ms in panel B.

Section 6.3 and Figures 12 and 13 (PDF 64): /t/ duration 34 ms for Figure 12; silence 60, 65, 70, 75 ms in panels A to D. Figure 13 varies silence 50 to 100 ms in 5 ms steps and /t/ duration 32 to 52 ms in 2 ms steps, on a 1 ms grid, cubic interpolation. Other parameters as above.

Section 6.4 and Figure 14 (PDF 64): psi_21 = 12; psi_23 = 3; psi_32 = 4; gamma_3u = 0.12; tau_42 = 1.6; tau_53 = 0.35; tau_63 = 0.01; tau_73 = 0.20; tau_83 = 0.25.

Section 7 and Figures 15 to 17 (PDF 64): gamma_ju = 0.18 for all j; tau_43 = 0.02; tau_63 = 0.02; tau_54 = 0.02; tau_64 = 0.35; tau_74 = 0.20; tau_84 = 0.25; psi_32 = 1; psi_23 = 15; psi_34 = 9; psi_43 = 9; input amplitudes 0.18 for items 5 to 8, 0.36 for item 4, 0.12 for items 1 to 3.

Constants printed in the equations: 0.75 and 0.15 (A3); 10, 0.025, 52, 4.5, 18 and 2 (A6 to A8).

Count of distinct printed parameter values on these pages: about 57, counted by hand. Not printed on these pages: the eight theta values of Equations (7) and (8), the magnitude of the Section 6 input pulses, and the value of eta for Sections 6.3, 6.4 and 7, which the text sets "as above". Epsilon for Section 6.3 and 6.4 follows Section 6 (0.01) by the text's section grouping.

## Figures and tables

No figure or data table appears on PDF 49 to 64. The parameter lists on PDF 63 and 64 are running text, not tables.

## Simulations

None are reported on these pages. The results of Sections 6 and 7 (their figures) are on earlier pages. This segment gives their parameter values (above) and the protocols: the activation durations for each figure (PDF 63 and 64), and the 1 ms grid and cubic interpolation behind Figure 13 (PDF 64).

## Claims, predictions, limits

The authors state that the model takes the acoustic-phonetic mapping as fixed and learned earlier (PDF 63). Their stated extensions are in Section 9 (PDF 49): pitch perception, phoneme networks, and higher-level streaming. The appendix also gives functional claims: competition among items produces a natural recency gradient of temporal order (PDF 61); list-length normalization keeps a chunk from exceeding its positive feedback threshold before all of its items are active (PDF 61); the early predominance of chunk inhibition keeps chunks out of self-sustaining loops on insufficient input (PDF 62); and the Heaviside gate keeps top-down expectations from activating their own items (PDF 60).

## Relations

The appendix states that its equations extend Grossberg et al. (1997), and follows the masking field principles of Cohen and Grossberg (1986, 1987). It cites Boardman et al. (1999) for the acoustic-phonetic input, Gaudiano and Grossberg (1991) and Grossberg (1969) for the transmitter law, and Abbott et al. (1997) and Markram and Tsodyks (1996) as reporting similar cortical laws.

## Forward and backward references

Symbols used here and defined earlier: I_i (bottom-up input), eta, H, tau_ij, rho, phi_j, psi_kj and the Section 5 learned mapping. Their main-text definitions are in earlier sections, which I did not trace in full_text in this pass. The appendix defines gamma_iw, gamma_ju, epsilon and the others directly on these pages.

Later parts depend on these pages for the equation set and parameters that the Section 6 and 7 simulations use.

## Page log

page_view: p. 49 (journal p. 47): closing paragraph of Section 9; no equation or value.
page_view: p. 50 (journal p. 48): author note; funding and correspondence; no model content.
page_view: p. 51 (journal p. 49): reference heading and entries Abbott to Carpenter and Grossberg, Casseday; bibliography.
page_view: p. 52 (journal p. 50): references Chey to Darwin; bibliography.
page_view: p. 53 (journal p. 51): references Delgutte to Green; bibliography.
page_view: p. 54 (journal p. 52): references Grosjean to Grossberg (1999c); bibliography.
page_view: p. 55 (journal p. 53): references Grossberg (1999d) to Lippmann; bibliography.
page_view: p. 56 (journal p. 54): references Lisker to Miller (1981); bibliography.
page_view: p. 57 (journal p. 55): references Miller, Delaney and Tallal to Repp (1985); bibliography.
page_view: p. 58 (journal p. 56): references Repp (1988) to Warren (1970); bibliography.
page_view: p. 59 (journal p. 57): references Warren et al. (1997) to Wickelgren (1976); bibliography.
page_view: p. 60 (journal p. 58): Appendix A heading; Equation (A1); inline u_j^+ = max(u_j - gamma_ju, 0).
page_view: p. 61 (journal p. 59): Equations (A2) and (A3); inline w_i^+ = max(w_i - gamma_iw, 0); item and chunk list-length normalization.
page_view: p. 62 (journal p. 60): Equations (A4) and (A5); psi rule with |K|(|K ∩ J| + 1); Input to working memory heading.
page_view: p. 63 (journal p. 61): Equations (A6) to (A8); Appendix B; fixed parameters; phi_j and psi_kj definitions; item and chunk indexing.
page_view: p. 64 (journal p. 62): Section 6.1 to Section 7 parameter lists; eta = 0 (6.1), eta = 3 (6.2); Section 7 amplitudes.

Bibliography pages: PDF 51 to 59 (journal 49 to 57). All were viewed as images.

## Segment check

Counted on the page images at 200 dpi (PDF 60 to 64) and the text layer for PDF 49 to 59.
Numbered equations on PDF 49 to 64: A1 to A8, eight rows; all present in the table.
Inline definitions in the appendix: u_j^+ (PDF 60), w_i^+ (PDF 61), psi_kj and phi_j (PDF 62 and 63). All present.
Parameter sets: fixed values, Sections 6.1, 6.2, 6.3, 6.4 and 7; all present.
Printed headings on PDF 60 to 63: Appendix A, Item Working Memory, List Chunking Network, Transmitter Dynamics, Input to working memory, B. Parameters. All present.
Added: nothing. No equation, parameter, figure or heading was missing.
Checked against the page images: eight equation rows (A1 to A8, every term and sign), the fixed parameter set, the Section 6.1 to 7 parameter values, and the figure descriptions for Figures 9 to 14 and 15 to 17 (19 items in all). Every value matched except the two corrections below.
Corrected (old to new):
1. Transmitter gate sentence: "The transmitter gates cut each resonance, which the text calls habituative collapse." to "The gates allow resetting of chunk activation by habituative collapse (PDF 62)." The page says the gating makes resetting possible; it does not say the gates cut each resonance.
2. Heading location in Scope: "Transmitter Dynamics" and "Input to working memory" (PDF 62 and 63 margin) to "Transmitter Dynamics" (PDF 62) and "Input to working memory" (heading at foot of PDF 62, text on PDF 63). The heading sits at the foot of PDF 62, not in a PDF 63 margin.
Page log: every page from 49 to 64 has a line. Pages 60 to 64 were re-viewed in this check. Pages 49 to 59 were not re-viewed as images in this check; their entries are carried from the original pass. The "shold" typo on PDF 50 is not re-checked.
