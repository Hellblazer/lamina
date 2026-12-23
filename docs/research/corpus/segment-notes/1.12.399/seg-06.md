# Segment 6 of 6, PDF pages 91-108 (book pp. 277-294)

Document: Grossberg, "The adaptive self-organization of serial order in behavior: Speech, language, and motor control" (tumbler 1.12.399). This segment is the end of chapter 6 (Section XLV onward), the Appendix on dynamical equations, and the reference list. Printed book page = PDF page + 186 (PDF 91 = p. 277; PDF 99 = p. 285).

## Scope

PDF pp. 91-108. Headings as printed:
- Section XLV, "Gray Chips or Great Ships?" (p. 91, PDF 91; continues to PDF 92)
- Section XLVI, "Sensory Recognition versus Motor Recall: Network Lesions and Amnesias" (PDF 92-93)
- Section XLVII, "Four Types of Rhythm: Their Reaction Times and Arousal Sources" (PDF 93-96)
- Section XLVIII, "Concluding Remarks" (PDF 97)
- "Appendix: Dynamical Equations" (PDF 97-99)
- "References" (begins PDF 99, runs to PDF 108)

The segment is the close of a long chapter on how a small set of network principles (adaptive resonance, STM order information, masking fields) accounts for serial order in speech and motor behavior. The middle sections (XLV-XLVII) apply the resonant feedback account to speech timing (the Repp et al. 1978 gray chip / great ship trading relation) and then set out four kinds of rhythm generation. The appendix restates the LTM and STM equations in the generalized form with inhibitory LTM traces and transmitter gating. The bibliography is PDF 99-108.

## Content by section

**XLV, Gray Chips or Great Ships? (PDF 91-92, pp. 277-278).** The resonant feedback between the item field F(3) and the list field F(4) is said to explain Repp et al. (1978, pp. 621, 625), who found that the percept depends on the trade-off between fricative noise duration and silence duration. Three partial explanations are given: auditory feedback tunes feature detectors (Section XXX); learned template feedback from F(4) completes auditory signals; and a speed-up of speaking rate alters all STM activities across F(3) through the item integration times (Equation 54). Grossberg argues that silence is an active state whose effect depends on a nonspecific gain of F(4) that is higher in rapid speech and varies on a slower time scale than a single cue (Section XXIII gain control; Grossberg 1978e, Section 59). Equation 54 (item integration times T_j, gain A_j) and Equation 56 (Phi_k) are cited; they are not defined on these pages.

**XLVI, Sensory Recognition versus Motor Recall (PDF 92-93, pp. 278-279).** States that the temporal coding designs given are incomplete, because motor temporal order must be chunked too and linked to sensory chunks by associative maps. Claims that lesions of the orienting arousal source (Figure 6.15) give a model of medial temporal amnesia, and that cutting the incentive motivational feedback gives flat affect and impaired transfer from STM to LTM (Grossberg 1971, 1975, 1982b). Both lesions are read as formal analogues of hippocampal structures. Refers to Grossberg (1978e, Section 34) and Figure 6.19, a network joining sensory and motor temporal coding for planned action sequences.

**XLVII, Four Types of Rhythm (PDF 93-96, pp. 279-282).** Four rhythm sources are proposed.
1. Gated dipole rhythms: on-off rebounds in gated dipoles (Carpenter and Grossberg 1983a, 1983b, 1984, 1985). A few evenly spaced on-inputs start an out-of-phase oscillation between on-cells and off-cells. Both cell types can activate a nonspecific arousal node sensitized by an act of will; the period of the rhythm sets the average arousal level, which perpetuates the rhythm until the node is inhibited or further excited (Figure 6.21 caption, PDF 94).
2. On-center off-surround rhythm: source cells with self-excitation and inhibitory interneurons that temporally average their outputs. Ellias and Grossberg (1975) report in-phase oscillation at low arousal and a Hopf bifurcation at a critical arousal level, after which out-of-phase oscillation occurs at increasing frequency. Relates to the velocity-signal account of spinal gait control (Grillner 1975).
3. Preplanned program read-out: a rehearsal wave abetted by self-inhibitory feedback resets the STM pattern. Two predicted properties: reaction time of the first item rises with list length (normalization of total STM activity, Section XVIII), and later items slow down because primacy dominates recency in short lists (Sections VIII, XXXIV). Cites Sternberg et al. (1978, 1980) on rapid speech and typewriting, and Grossberg and Kuperstein (1986) on frontal eye field sequences.
4. Imitative rhythm: a list of familiar items performed at a prescribed aperiodic rhythm after one hearing (DA-DA as DA repeated twice). Each item sends a nonspecific arousal pulse to a rhythm generator, which converts pulse duration into an ordered STM intensity (Grossberg 1985 gives the construction). Figure 6.22 (PDF 96) shows this. The text gives a baby as its example of imitating the rhythm of one to three sounds better than a longer list, which the parallel intensity buffer is said to predict. Cites Gelman and Gallistel (1978) for counting.

**XLVIII, Concluding Remarks (PDF 97, p. 283).** Lists the unifying concepts: adaptive resonance, adaptive context-mediated avalanche, adaptively invariant STM order information in an item field, and an adaptively tuned self-similar masking field. Says the program of classifying the resonances that control planned serial behavior promises to antiquate the homunculi and to end Neisser's (1976) nightmare of processing.

**Appendix, Dynamical Equations (PDF 97-99, pp. 283-285).** Generalizes Equation 6 (defined in an earlier segment) to include inhibitory LTM traces z_ij- beside excitatory traces z_ij+, then gives the four LTM trace types and the transmitter-gated forms. The author notes that choosing parameters is hard work but that these equations are the guiding framework. Full transcription in the equation table below.

## Architecture and mechanisms

- Gated dipole (PDF 94, Figure 6.21): on-cells and off-cells with an arousal source; on-input excites the on-cells. Mechanism is transmitter gating giving on-off rebounds.
- Arousal source / nonspecific arousal node: energizes rhythm and acts as a velocity signal (PDF 94, PDF 95 text).
- Rehearsal wave with self-inhibitory feedback (PDF 94-95).
- Rhythm generator as a parallel buffer that codes durations as ordered STM intensities; read-out reconverts intensities to durations (PDF 95; Figure 6.22 is on PDF 96).
- Sequence chunk in F(4) that samples STM order over item representations and ordered intensities in the rhythm generator at once (PDF 95).
- Transmitter gating equations: slow accumulation versus depletion (A10, A12); autoreceptor generalization of the transmitter equations (PDF 98-99).

## Equations

Unnumbered display equations on PDF 97-98 are transcribed as they print. Numbered ones follow the printed label. The display for x_i+ at the foot of PDF 97 is unlabelled in print; the text on PDF 98 calls it Equation A4, and it is counted as A4 in the table.

| Label as printed | What it defines | Equation (from image) | Variables | PDF page |
|---|---|---|---|---|
| (unnumbered, Appendix eq. for x_i) | STM activity with inhibitory LTM traces | dx_i/dt = -A_i x_i + sum_j B_ji z_ji+ - sum_i C_ji z_ji- + I_i | A decay; B signal; z+ excitatory LTM; C inhibitory signal; z- inhibitory LTM; I input | 97 |
| (unnumbered) | Excitatory LTM trace | dz_ij+/dt = -D_ij+ z_ij+ + E_ij+ [x_j]+ | D decay; E learning rate; [.]+ = max(., 0) | 97 |
| (unnumbered) | Inhibitory LTM trace | dz_ij-/dt = -D_ij- z_ij- + E_ij- [x_j]- | [xi]- = max(-xi, 0) | 97 |
| (A4, unlabelled in print) | Excitatory STM x_i+ with inhibitory interneurons x_i- | dx_i+/dt = -A_i+ x_i+ + sum_j B_ji+ z_ji++ - sum_i C_ji+ z_ji-+ + I_i++ | B_ji+ excitatory signal from v_j+ to v_i+; C_ji+ inhibitory signal from v_j- to v_i+ | 97 |
| (A5) | Inhibitory STM, x_i- | dx_i-/dt = -A_i- x_i- + sum_j B_ji+- z_ji+- - sum_j C_ji-- z_ji-- + I_i-- | Four trace types from the sign pairs | 98 |
| (A6) | LTM trace z_ij+ with excitatory input | dz_ij+/dt = -D_ij+ z_ij+ + E_ij+ [x_j]+ | As the appendix generalization of Eq. 6 | 98 |
| (A7) | LTM trace z_ij- | dz_ij-/dt = -D_ij- z_ij- + E_ij- [x_j]- | Inhibitory counterpart of A6 | 98 |
| (A8) | Shunting generalization of A4 for x_i+ | dx_i+/dt = -A_i+ x_i+ + (F_i+ - G_i+ x_i+)[sum_j B_ji+ z_ji++ + I_i++] - (H_i+ + K_i+ x_i+)[sum_j C_ji+ z_ji-+ + J_i-+] | F,G,H,K shunting constants; J inhibitory input | 98 |
| (A9) | A6 with shunting or additive interaction | dz_ij+/dt = -D_ij+ z_ij+ + (L_ij+ - M_ij+ z_ij+) E_ij+ [x_j]+ | L, M interaction constants | 98 |
| (A10) | Transmitter Z_ij+ when accumulation is slow relative to depletion | dZ_ij+/dt = (N_ij+ z_ij+ - P_ij+ Z_ij+) - Q_ij+ Z_ij+ | N, P, Q; Q_ij+ increases with x_i- | 98 |
| (A11) | A8 with transmitter gating | dx_i+/dt = -A_i+ x_i+ + (F_i+ - G_i+ x_i+)[sum_j B_ji+ Z_ji++ + I_i++] - (H_i+ + K_i+ x_i+)[sum_j C_ji+ Z_ji+ + J_i-+] | Z replaces z in the gated terms | 98 |
| (A12) | A10 with self-regulatory autoreceptor feedback | dZ_ij+/dt = (N_ij+ z_ij+ - P_ij+ Z_ij+) - sum_k R_kj+ Q_kj+ Z_kj+ | R autoreceptor coefficient; sum over k | 98 |

Rows: 3 unnumbered on PDF 97 (x_i, z_ij+, z_ij-), A4 (unlabelled, PDF 97), and A5 through A12 (8, PDF 98). Total 12. The equation in PDF 97 for z_ij- is unnumbered and printed as a separate display; I counted it as its own row.

## Parameters

No constant is given a numeric value on these pages. The only threshold printed on these pages is [xi]- = max(-xi, 0) (PDF 97); [xi]+ = max(xi, 0) is defined earlier in the paper. The sign-pair notation for the four LTM trace types is on PDF 98. Parameter count: 0.

## Figures and tables

- Figure 6.21, PDF 94 (p. 280): schematic of a feedback gated dipole as rhythm generator, with on-cells, off-cells, on-input, arousal source, and a plotted arousal-level-versus-time curve. Schematic, not data.
- Figure 6.22, PDF 96 (p. 282): schematic of the aperiodic rhythm generator with sequence chunk, rehearsal wave, STM order bars and timing-duration bars. Schematic, not data.
- Figure 6.15 (cited on PDF 92 and PDF 95) and Figure 6.19 (cited on PDF 93) are not on these pages.
- No table of parameters or data on these pages.

## Simulations

None on these pages. Section XLV says the trading-relation account "need[s] to be studied further in numerical simulations" (PDF 92). Section XLVII reports Ellias and Grossberg (1975) and Sternberg et al. (1978, 1980) results as cited, not as new simulations here.

## Claims, predictions, limits

- Trading relation in Repp et al. (1978) is offered as a partial explanation: resonant feedback between F(3) and F(4), the LTM invariance principle, and, in the author's belief, a context-sensitive nonspecific gain (PDF 91-92). The author says these properties "need to be studied further" (PDF 92).
- Silence is active and its effect depends on context-sensitive gain (PDF 92).
- Lesions of orienting arousal and incentive feedback give amnesia-like syndromes (medial temporal amnesia; flat affect and impaired STM-to-LTM transfer) (PDF 92-93). The author says this is an interpretation of lesions in formal analogues of hippocampus.
- Reaction time of the first item rises with list length, and later items slow down under primacy (PDF 95).
- The ability to imitate the rhythm of one to three sounds is much better than for a longer list, with a baby as the example (PDF 96). The author presents this as predicted by the parallel intensity buffer.
- Limit stated by the author: the summary of temporal coding is incomplete; motor chunking and the sensory-motor associative link are not yet built (PDF 92). Parameter choice is hard (PDF 97).

## Relations

- Builds on: Repp et al. (1978) gray chip / great ship data; Miller (1981) on speaking rate; Grossberg (1978e) theory of sensory-motor codes (Sections 34, 59); Carpenter and Grossberg (1983a, 1983b, 1984, 1985) gated dipole rhythms; Ellias and Grossberg (1975) oscillations in shunting networks; Grillner (1975) spinal velocity control; Sternberg et al. (1978, 1980) rapid speech; Grossberg and Kuperstein (1986) eye movements; Gelman and Gallistel (1978) counting; Butters and Squire (1983) amnesia; Grossberg (1971, 1975, 1982b) for lesion analogues.
- Contrasts with: Neisser (1976) "processing and still more processing" (PDF 97).
- Reference list (PDF 99-108), including Carpenter and Grossberg (1986a, 1986b, 1986c), Cohen and Grossberg (1983, 1986a, 1986b), Grossberg and Stone (1986a, 1986b), Repp et al. (1978), Repp (1979), Repp and Mann (1981).

## Forward and backward references

- Equation 6 (generalized in the Appendix, PDF 97): the base STM/LTM equation, defined in an earlier segment (see full_text, the section on the STM-LTM equations, near the text "Function A_i in Equation 6").
- Equations 54 and 56 (PDF 92): item integration rate and a transmitter-related term. Not located as definitions in full_text by search; they are defined in an earlier section.
- Sections XVI, XVIII, VIII, XXXIV, IX, V, XXII, XXIII, XXX, XXXV are cited for the rhythm, normalization, primacy, and gain-control claims. Their text is in earlier segments.
- Equation A4 (PDF 97): the unlabelled x_i+ display at the foot of PDF 97; PDF 98 cites it as the base of the shunting generalization and defines B_ji++ and C_ji+.
- Later parts: the sensory-motor associative link for motor chunking (Section XLVI) and the four rhythm types feed the claims about amnesia and rhythm in the later chapters, which are not in this document's segment.

## Bibliography

PDF 99 (p. 285, the start of References) to PDF 108 (p. 294). Bibliography pages: 99, 100, 101, 102, 103, 104, 105, 106, 107, 108. The references are not summarised further.

## Page log

page_view: p. 91 (PDF) — Section XLV start, Repp et al. gray chip/great ship discussion, body text
page_view: p. 92 — end of XLV (silence, nonspecific gain); XLVI start, amnesia lesions
page_view: p. 93 — XLVI end, Figure 6.19 reference; XLVII start, four rhythm types, gated dipole text
page_view: p. 94 — Figure 6.21 (gated dipole rhythm schematic); XLVII text on Grillner and third rhythm type
page_view: p. 95 — rehearsal wave text; fourth rhythm type, imitative rhythm
page_view: p. 96 — Figure 6.22 (aperiodic rhythm generator schematic); imitative rhythm text
page_view: p. 97 — XLVIII Concluding Remarks; Appendix start; unnumbered equations for x_i, z_ij+, z_ij-, x_i+
page_view: p. 98 — numbered equations A5 to A12; text on A4 and shunting generalization
page_view: p. 99 — end of Appendix (autoreceptor generalization); References start
page_view: p. 100 — References, Carpenter to Elman (bibliography)
page_view: p. 101 — References, Erickson to Grossberg 1969d (bibliography)
page_view: p. 102 — References, Grossberg 1969e to 1978f (bibliography)
page_view: p. 103 — References, Grossberg 1980a to Halle (bibliography)
page_view: p. 104 — References, Hary to MacKay (bibliography)
page_view: p. 105 — References, MacLean to Olds (bibliography)
page_view: p. 106 — References, Osgood to Schneider 1976 (bibliography)
page_view: p. 107 — References, Schneider and Shiffrin to Warren 1970 (bibliography)
page_view: p. 108 — References, Warren and Obusek to Willows (bibliography, last page)

## Segment check

Counted: 12 displayed equations (3 unnumbered and A4 on PDF 97, A5 to A12 on PDF 98), 0 parameter tables, 2 printed figures on these pages (6.21 on PDF 94, 6.22 on PDF 96), 0 simulations, and 6 printed headings (XLV to XLVIII, Appendix, References). Checked the page log: a line for each of PDF 91 to 108, none missing. PDF 99 and PDF 106 were rendered and read; PDF 106 has no text layer and was read from the image.

Added: nothing. All 12 equations, both figures and all headings already had rows or entries.

Corrected (old to new):
- Equation A4 was described as not printed on these pages. It is the unlabelled x_i+ display at the foot of PDF 97; the table row now reads "(A4, unlabelled in print)" with page 97 (was "(unnumbered)", "97 (continues 98)").
- Figure 6.21 causality was reversed. Old: "a nonspecific arousal node sensitized by an act of will sets the period." New: both cell types activate the will-sensitized arousal node, and the rhythm's period sets the average arousal level, which perpetuates the rhythm (caption, PDF 94).
- Equation 54 symbol: "lambda_i" was not on the page. New: item integration times T_j and gain A_j, as the text on PDF 92 gives them. Equation 56 is printed as Phi_k.

Checked and found correct: rows A5 to A12 (every term, sign and index, including B and C with their sign-pair superscripts and the sum over j in A5), the four unnumbered rows on PDF 97, the threshold definition [xi]- on PDF 97, the statement that Q increases with x_i-, Figure 6.22's caption and the baby imitation claim, the Ellias and Grossberg in-phase and Hopf account, the Repp et al. (1978) pages 621 and 625, and the Repp and Mann (1981) reference on PDF 106.
