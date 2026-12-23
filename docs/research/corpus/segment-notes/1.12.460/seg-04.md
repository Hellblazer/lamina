# Segment 4 of 4: Grossberg and Myers (1999), ARTWORD, PDF pages 52 to 67

## Scope

PDF pages 52 to 67 (printed pages 48 to 63). Pages 53 to 58 carry the equations and parameters and were checked against the page image in verification; page 52 is text only; pages 59 to 67 are bibliography (printed "Reference", pp. 55 to 63), confirmed from the text layer.

Headings on these pages, as printed:
- End of Section 9, unheaded text (printed p. 48, PDF 52; discussion of resonant dynamics and speech perception).
- "APPENDIX" (p. 49, PDF 53), then "A. ARTWORD Model Equations" with run-in subheads "Item Working Memory" (p. 49), "List Chunking Network" (p. 50), "Transmitter Dynamics" (p. 51), "Input to working memory" (p. 52).
- "B. Parameters Used in ARTWORD Simulations" (p. 53, PDF 57; continues on p. 54, PDF 58).
- "Reference" (p. 55, PDF 59).

What this part does: it gives the full ARTWORD equations (A1 to A5), the acoustic-phonetic input durations (A6 to A8), and the per-simulation parameter sets for Sections 6 and 7 (Appendix B). The discussion that closes Section 9 on PDF 52 is text only. The references follow.

## Content by section

Section 9 tail (PDF 52, p. 48). The authors say that resonant dynamics extend to other auditory and speech phenomena: auditory stream formation (Govindarajan et al. 1994; Grossberg 1999c), consonantal geminate-cluster distinctions (Grossberg et al. 1997), and other speech qualities (Cohen et al. 1988). They name two open lines: integrating pitch perception (Cohen, Grossberg and Wyse 1995) and phoneme processing networks (Boardman et al. 1999; Cohen and Grossberg 1997) with higher-level speech and streaming networks. The same page cites Mattys (1997) on time as a processing dimension, and Rosen (1992) on envelope information.

Appendix A, Item Working Memory (PDF 53, p. 49). Eq. (A1) is the shunting equation for item activity w_i. The text gives the roles of the terms: the bottom-up input I_i; the top-down term eta H(w_i) times the sum over chunks connected to i of tau_ij u_j^+ z_ju, gated by the Heaviside function H; passive decay alpha; top-down inhibition beta times the sum of all chunk activities; and on-center off-surround competition kappa times the sum over other items. The global rate Gamma is fixed at 0.7 for all simulations, because the paper simulates one speaking rate.

Appendix A, List Chunking Network (PDF 54, p. 50). Eq. (A2) is the chunk equation for u_j. The excitatory input is (rho/phi_j) times the sum over connected items of tau_ji w_i^+ z_iw, plus self-excitation phi_j f(u_j) z_ju. The inhibition is delta plus the sum over other chunks of psi_kj g(u_k). Eq. (A3) defines the signal functions f and g. The text says chunk decay delta is smaller than item decay alpha, so chunk activity lags item activity. The text gives the psi rule as |K|(|K intersect J| + 1) from Cohen and Grossberg (1986), with the +1 as weak long-range inhibition. Appendix B uses psi_kj = |K|(|K intersect J|) without the +1 (see Parameters below).

Appendix A, Transmitter Dynamics (PDF 55 and 56, pp. 51 and 52). Eqs. (A4) and (A5) are the habituative transmitter laws for items and chunks. They are of the same form, after Grossberg (1969), with accumulation rate epsilon, linear depletion lambda and quadratic depletion mu. The text cites Abbott et al. (1997) and Markram and Tsodyks (1996) for similar cortical laws, and Gaudiano and Grossberg (1991) and Grossberg et al. (1997) for the form. On PDF 55 the threshold for item-to-chunk signals is written inline as w_i^+ = max(w_i - gamma_iw, 0), and the normalization is written inline as rho/phi_j.

Appendix A, Input to working memory (PDF 56, p. 52). Fixed acoustic-phonetic pathways, assumed learned earlier, drive the item codes. Items /g/, /r/, /ei/, /I/ and /p/ get fixed pulses of equal amplitude and duration. Items /t/, /tʃ/ and /ʃ/ get durations set by silence (SD) and noise (ND): Eqs. (A6) to (A8). The text says a shorter noise gives more input to /tʃ/ than to /ʃ/, because the affricate is shorter than the fricative (Howell and Rosen 1983). It also says input can rise by amplitude or by duration, and that the simulations use duration.

Appendix B (PDF 57 and 58, pp. 53 and 54). The fixed set and the per-simulation sets are in the Parameters section below. The item codes are indexed i = 1 to 8 as /g/, /r/, /ei/, /t/, /tʃ/, /ʃ/, /I/, /p/. The chunk codes are j = 1 to 4 as GRAY, GREAT, CHIP, SHIP.

References (PDF 59 to 67, pp. 55 to 63). Bibliography only, alphabetical from Abbott to Wickelgren, including the Repp et al. (1978), Boardman et al. (1999), Cohen and Grossberg (1986, 1987, 1997), Grossberg (1969, 1973, 1976a, 1976b, 1978a, 1978b, 1980, 1984, 1986), and Mattys (1997) entries cited in the text. Duplicate entries in the text-layer extraction of this list were not compared against the page images one by one.

## Architecture and mechanisms (pages of this segment)

- Working memory of phonemic items: Eq. (A1), item decay alpha, on-center off-surround kappa, top-down inhibition beta, Heaviside gate H(w_i), threshold gamma_ju on top-down signals (PDF 53).
- List chunk masking field: Eq. (A2), normalization rho/phi_j, self-excitation phi_j f(u_j) z_ju, inhibition psi_kj g(u_k), chunk decay delta (PDF 54).
- Transmitter gates on items (z_wi) and chunks (z_uj): Eqs. (A4) and (A5), PDF 56.
- Fixed acoustic-phonetic input with silence- and noise-dependent durations for /t/, /tʃ/, /ʃ/: Eqs. (A6) to (A8), PDF 56.
- Mechanisms stated in text only on these pages: the Heaviside gating as an ART-style match, non-specific top-down inhibition as automatic gain control, and the recency gradient from on-center off-surround (PDF 53 to 54, printed pp. 49 to 50).

## Equations

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (A1) | Shunting working-memory equation for item i | dw_i/dt = Gamma [ (1 - w_i)( I_i + eta H(w_i) sum_{j<->i} tau_ij u_j^+ z_ju ) - w_i( alpha + beta sum_k u_k + kappa sum_{k≠i} w_k ) ] | w_i item activity; I_i bottom-up input; u_j chunk activity; u_j^+ = max(u_j - gamma_ju, 0); z_ju transmitter; tau_ij weight; eta, Gamma, alpha, beta, kappa; H Heaviside | 53 |
| (A2) | Shunting chunk equation for list node j | du_j/dt = Gamma [ (1 - u_j)( (rho/phi_j) sum_{i<->j} tau_ji w_i^+ z_iw + phi_j f(u_j) z_ju ) - u_j( delta + sum_{k≠j} psi_kj g(u_k) ) ] | u_j chunk; w_i^+ = max(w_i - gamma_iw, 0); z_iw, z_ju transmitters; tau_ji; psi_kj; f, g; rho; phi_j; delta | 54 |
| (A3) | Signal functions | f(x) = x^2 / (0.75^2 + x^2); g(x) = x^2 / (0.15^2 + x^2) | x; constants 0.75, 0.15 | 54 |
| (A4) | Item transmitter law | d z_wi/dt = (1 - z_wi) epsilon - z_wi [ lambda w_i^+ + mu (w_i^+)^2 ] | z_wi; w_i^+; epsilon, lambda, mu | 56 |
| (A5) | Chunk transmitter law | d z_uj/dt = (1 - z_uj) epsilon - z_uj [ lambda u_j^+ + mu (u_j^+)^2 ] | z_uj; u_j^+; epsilon, lambda, mu | 56 |
| (A6) | Duration of /t/ | Duration of /t/ = 10 + 0.025 (ND - 52) sqrt(SD^+), with SD^+ = max(SD - 10, 0) | ND noise duration; SD silence duration | 56 |
| (A7) | Duration of /tʃ/ | Duration of /tʃ/ = (4.5) 2^(-0.025 ND) min( SD, (ND + 18)/2 ) | ND; SD | 56 |
| (A8) | Duration of /ʃ/ | Duration of /ʃ/ = ND - Duration of /tʃ/ (the A7 value) | ND; A7 duration | 56 |
| unnumbered | psi rule in Appendix B | psi_kj = |K| ( |K ∩ J| ) | |K|, |J| list lengths of chunks k and j | 57 |
| unnumbered | phi_j rule in Appendix B | phi_j = | { tau_ij : tau_ij > 0 } | | number of items encoded by chunk j | 57 |

The equations on PDF 52 and 55 are in running text only; none is numbered there.

## Parameters

Fixed for all simulations (Appendix B, PDF 57): Gamma = 0.7; alpha = 0.03; kappa = 0.1; beta = 1; rho = 70; delta = 0.02; lambda = 0.10; mu = 3.0; gamma_iw = 0.12 for all i; epsilon = 0.01 in Section 6 and 0.05 in Section 7. The Section 6 and 7 epsilon values are per-section, so they are counted as one entry.

Signal-function constants (A3, PDF 54): 0.75 and 0.15.

Duration constants (A6 to A8, PDF 56): 10 (lower bound on /t/ and the SD^+ offset), 0.025 (in A6 and A7), 52, 4.5, 18, 2.

Section 6.1 (Figs. 9 and 10, PDF 57): eta = 0; gamma_1u = 0.12 (GRAY); gamma_2u = 0.14 (CHIP; this masking field's two chunks are u1 = GRAY and u2 = CHIP); tau_11 = 0.1333; tau_21 = 0.2333; tau_31 = 0.4334; tau_12 = 0.1000; tau_22 = 0.1500; tau_32 = 0.2500; tau_42 = 1.2000; psi_12 = psi_21 = 12; the input for Fig. 9 is /g/ from 0 to 62 msec, and Fig. 10 has /g/, /r/, /ei/ at 62 msec each.

Section 6.2 (Fig. 11, PDF 57): eta = 3. Fig. 11B adds /t/ at 62 msec after /ei/ offset.

Section 6.3 (Figs. 12 and 13, PDF 57): /t/ duration 34 msec for Fig. 12; silence after /ei/ at 60, 65, 70 and 75 msec for panels A to D; for Fig. 13, silence 50 to 100 msec in 5 msec steps and /t/ duration 32 to 52 msec in 2 msec steps, on a 1 msec grid, interpolated with a cubic polynomial.

Section 6.4 (Fig. 14, PDF 58): psi_21 = 12; psi_23 = 3; psi_32 = 4; gamma_3u = 0.12; tau_42 = 1.6; tau_53 = 0.35; tau_63 = 0.01; tau_73 = 0.20; tau_83 = 0.25. No input timing is given for Fig. 14.

Section 7 (Figs. 15 to 17, PDF 58): gamma_ju = 0.18 for all j; tau_43 = 0.02; tau_63 = 0.02; SHIP weights tau_54 = 0.02, tau_64 = 0.35, tau_74 = 0.20, tau_84 = 0.25; psi_32 = 1; psi_23 = 15; psi_34 = 9; psi_43 = 9; input amplitudes 0.18 for items 5 to 8, 0.36 for item 4, 0.12 for items 1 to 3.

Counted: 58 constant entries on these pages (10 fixed, 2 signal, 8 duration, 12 for Section 6.1, 1 for 6.2, 3 for 6.3, 9 for 6.4, 13 for Section 7).

Not printed on these pages: theta_1 to theta_8 (the response-mapping fit; see the main text), the integration step (only "adaptive", as stated on PDF 33 in an earlier segment).

Index conflict on these pages. Appendix B defines items 4 to 8 as /t/, /tʃ/, /ʃ/, /I/, /p/. Section 7 says items 5, 6 and 7 follow Eqs. (A6) to (A8). Eqs. (A6) to (A8) define /t/, /tʃ/ and /ʃ/, which are items 4 to 6 under Appendix B's indexing. The item-index conflict is not resolved on these pages. The SHIP weights tau_54 to tau_84 are from items 5 to 8, which Appendix B defines as /tʃ/, /ʃ/, /I/, /p/.

## Simulations (protocols on these pages, Appendix B only)

Five simulation protocols are set out here: Sections 6.1, 6.2, 6.3, 6.4 and 7. Each gives the parameter set above, the item input sequence, and the figures it produces (Figs. 9 to 10, 11, 12 to 13, 14, and 15 to 17). No results are reported on these pages. Results are in the main text on earlier pages.

## Figures and tables

No figures on PDF 52 to 67. The Appendix B text refers to Figs. 9 to 17 (on earlier pages, outside this segment).

## Claims, predictions, limits

None stated on these pages beyond what the Section 9 tail says: resonant dynamics are "universal principles of adaptive sensory processing" (PDF 53, printed 49, not PDF 52) and extend to other attentive systems. The paper's limits are in the main text.

## Relations

Built on, as printed on these pages: Grossberg (1973) and Grossberg (1969) for the shunting and transmitter laws; Cohen and Grossberg (1986, 1987) for the masking field and the psi inhibition rule; Grossberg et al. (1997) for the network equations this extends (PDF 53); Boardman et al. (1999) for the acoustic-phonetic front end; Gaudiano and Grossberg (1991) for transmitter gates; Abbott et al. (1997) and Markram and Tsodyks (1996) for similar cortical transmitter laws. The Section 9 tail cites Govindarajan et al. (1994), Grossberg (1999c), Grossberg et al. (1997), Cohen et al. (1988), Cohen, Grossberg and Wyse (1995), Boardman et al. (1999), Cohen and Grossberg (1997), and Mattys (1997).

## Forward and backward references

Backward. Eq. (A1) uses u_j^+, defined as max(u_j - gamma_ju, 0), where gamma_ju is set in Appendix B. Eq. (A2) uses f and g from (A3) on the same page, and the normalization phi_j defined in the Appendix B text on PDF 57. Eqs. (A6) to (A8) are cited by name in the Section 7 parameter text (PDF 58), and they use SD and ND, the silence and noise durations set in the main text of Sections 6 and 7 (earlier pages). The item codes and chunk codes are defined in the Appendix B text (PDF 57). The main-text simulation protocols for Sections 6 and 7 are on earlier pages; I did not search full_text for them in this pass.

Forward. Appendix B's parameter sets are used by Sections 6.1 to 7 and Figs. 9 to 17 (earlier pages). The transmitter laws (A4, A5) carry the habituation that the main text uses for habituative collapse and resonant transfer. The Section 7 response mapping (theta_1 to theta_8) is not on these pages.

## Page log

page_view: p. 52 (PDF) — printed p. 48, end of Section 9 tail; text only, no equations or parameters.
page_view: p. 53 (PDF) — printed p. 49, Appendix A start; Eq. (A1) with the threshold u_j^+ = max(u_j - gamma_ju, 0).
page_view: p. 54 (PDF) — printed p. 50, Eqs. (A2) and (A3); sum index i<->j; f with 0.75, g with 0.15.
page_view: p. 55 (PDF) — printed p. 51, Appendix A text; w_i^+ = max(w_i - gamma_iw, 0); normalization rho/phi_j; psi rule written as |K|(|K ∩ J| + 1) (Cohen and Grossberg 1986); no numbered equations.
page_view: p. 56 (PDF) — printed p. 52, Eqs. (A4), (A5) (transmitter laws), (A6), (A7), (A8); input text for fixed and duration-based items.
page_view: p. 57 (PDF) — printed p. 53, Appendix B; fixed parameters (Gamma 0.7 through epsilon); psi_kj = |K|(|K ∩ J|); Section 6.1 to 6.3 values.
page_view: p. 58 (PDF) — printed p. 54, Section 6.4 and Section 7 parameters; tau_54 = 0.02; amplitudes 0.18, 0.36, 0.12.
page_view: p. 59 (PDF) — printed p. 55, "Reference" heading; bibliography, Abbott to Bregman.
page_view: p. 60 (PDF) — printed p. 56, bibliography, Carpenter to Cohen (1997) area.
page_view: p. 61 (PDF) — printed p. 57, bibliography, Cutler to Gaudiano area.
page_view: p. 62 (PDF) — printed p. 58, bibliography, Gordon to Grossberg (1994).
page_view: p. 63 (PDF) — printed p. 59, bibliography, Grossberg (1995) to Hedrick.
page_view: p. 64 (PDF) — printed p. 60, bibliography, Howell to McClelland and Elman.
page_view: p. 65 (PDF) — printed p. 61, bibliography, McQueen to Press.
page_view: p. 66 (PDF) — printed p. 62, bibliography, Price to Rosen (1992).
page_view: p. 67 (PDF) — printed p. 63, bibliography, Samuel to Wickelgren; last page of the paper.

Bibliography pages: 59 to 67.

## Segment check

Counted: 8 numbered equations on PDF 53 to 58 (A1 to A8), plus the two unnumbered Appendix B rules (psi, phi) and the inline threshold and normalisation on PDF 55. Each has a row. None missing.

Page images checked this pass at 200 dpi: PDF 53 (A1), 54 (A2, A3), 56 (A4 to A8), 57 (Appendix B fixed set, Sections 6.1 to 6.3), 58 (Sections 6.4 and 7). PDF 52 is text only. PDF 59 to 67 are the bibliography and were not re-viewed in this pass; the page log above stands for them.

Added: none. Every equation and parameter on these pages was already in the note.

Corrected in verification (1.12.460-04): the Section 6.1 chunk label, the Section 6.4 input timing, the Relations name and the Scope line. Checked against the page image:
- A1 to A8: all terms, signs, indices and summation ranges match, including u_j^+ = max(u_j - gamma_ju, 0), sum over i<->j in A2, and A8 subtracting the A7 value.
- psi rule on PDF 57 reads |K|(|K ∩ J|), with the +1 form only in the Appendix A text on PDF 55.
- Section 6.4 (PDF 58 image, printed p. 54): tau_63 = 0.01.
- Section 7 (PDF 58 image): psi_32 = 1, psi_23 = 15, psi_34 = 9, psi_43 = 9; tau_54 = 0.02; input amplitudes 0.18, 0.36, 0.12.
- Epsilon 0.01 in Section 6 and 0.05 in Section 7; gamma_iw = 0.12 for all i (PDF 57).
- Section 6.3 Fig. 13 grid: 1 msec steps, silence 50 to 100 msec, /t/ 32 to 52 msec, cubic polynomial interpolation (PDF 53 and 54 text).
