# Segment 1 of 3, PDF pages 1 to 16: Ames and Grossberg, speaker normalization with cortical strip maps (tumbler 1.12.372)

## Scope

PDF pages 1 to 16 (printed folios 0 to 15; PDF page is printed folio plus one, and the page log below gives both). The segment covers the title page, abstract, the introduction (Section I), the tonotopic and strip-map background (Section II), the framing of NormNet within ARTSPEECH (Section III), the model description (Section IV), and the start of Methods (V.A stimuli, V.B procedure). No bibliography page is in this segment.

Section headings as printed, with PDF page:
Abstract, p. 2 (printed 1)
I. Introduction: speech learning, normalization, and imitation, p. 3 (printed 2)
II. Tonotopic organization and multiple strip maps, p. 5 (printed 4)
III. An emerging audition, speech, and language model, p. 7 (printed 6)
IV. Model description, p. 10 (printed 9)
V. Methods, p. 15 (printed 14); A. Stimuli, p. 15; B. Procedure, p. 16 (printed 15)

This part of the paper sets up the problem and the model. Speaker-dependent formant frequencies are to be turned into a speaker-independent representation by two intersecting tonotopic strip maps. An asymmetric competition in one map picks the lowest active frequency as an anchor, and a diagonal sum over the crossed maps then reads out the normalized spectrum. Section III places the model inside the ARTSPEECH architecture, with SPINET and ARTSTREAM as the front end. Section IV gives the filterbank, the two maps and the fuzzy ARTMAP classifier. The Methods start with the Peterson and Barney stimuli and the synthesis procedure. The simulation results begin on PDF page 17 and belong to a later segment.

## Content by section

Abstract (p. 2). Speech is speaker-dependent, and the proposed model (NormNet) produces a pitch-independent speaker-invariant form while keeping speaker identity. The normalized items are categorized by ART and chunked into syllable and word representations. The streaming and normalization circuits are said to use strip maps and asymmetric competition, and so may share a neural design. Simulations use the Peterson and Barney steady-state vowels, with accuracy said to be similar to human listeners.

I. Introduction (pp. 3 to 5). Inter-speaker variability is large relative to intra-speaker variability (citing Nearey, 1989). The paper argues that normalization lets a baby imitate adult sounds, learned through a babbling circular reaction (Piaget 1963; Grossberg 1978; Cohen et al. 1988; Bullock et al. 1993; Guenther 1995; Guenther et al. 2006). It also argues that the brain avoids combinatorial explosion by building invariance in stages (Bradski and Grossberg 1995; Ito et al. 1995; Boardman et al. 1999; Grossberg et al. 1997). Speaker-normalized and speaker-specific pathways are called complementary streams (Ungerleider and Mishkin 1982; Goodale and Milner 1992; Hickok and Poeppel 2007; Fazl, Grossberg and Mingolla 2008; Grossberg 2000). On p. 4 the paper states the Formant Ratio Theory (Lloyd 1890 to 1892; Peterson 1961; Syrdal and Gopal 1986; others) and gives two objections: no mechanism is proposed, and the method needs many utterances from one speaker. On p. 5 the paper proposes strip maps as the substrate, relates them to hypercolumns (Hubel and Wiesel 1962), and says earlier streaming work (Grossberg et al. 2004) used the same design. It predicts that exclusive allocation (Bregman 1990) also operates in normalization. Strip maps are also cited for place-value number learning (Grossberg and Repin 2003). The section ends with a summary of the Results and a note that they were briefly reported in Ames and Grossberg (2006, 2007).

II. Tonotopic organization (pp. 5 to 6). Tonotopy is cited from the cochlea to cortex in several mammals (Tunturi 1952; Merzenich and Brugge 1973; Imig et al. 1977; many others). Missing-fundamental activations are cited from marmoset, macaque, gerbil and cat studies (Bendor and Wang 2005; Fishman et al. 1998; Schulze et al. 2002; Whitfield 1980; Qin et al. 2005). Human F0 maps are cited from fMRI and imaging studies (Patterson et al. 2002; Penagos et al. 2004; Langner et al. 1997). The paper assumes the F0-sensitive map may lie near or within the spectral maps. It says simulations manipulate the energy at the F0 filters to test F0 in normalization, but the amount is not given. The core assumption is at least two tonotopic strip maps that are orthogonal or non-parallel (Talavage et al. 2004 for six maps). Their overlap yields a diagonal map, which the paper says underlies the shift to a speaker-independent form.

III. Emerging model (pp. 7 to 10). NormNet is said to belong to the speech architecture of Cohen et al. (1995), Grossberg et al. (1997), Boardman et al. (1999), Grossberg and Myers (2000), Grossberg (2003b) and Grossberg et al. (2004). Figure 1 puts speaker normalization on the spectral-stream branch of ARTSTREAM, with speech item category learning and speaker-independent working memory above it. SPINET (Cohen et al. 1995) provides pitch and harmonic activations (Figure 2). ARTSTREAM (Grossberg et al. 2004; Grossberg 2003) groups harmonics through a learned pitch category and ART matching, giving exclusive allocation across streams (Figure 3). The paper names the ART basis of ARTSTREAM (Grossberg 1976a, 1976b, 1978, 1980 and many others). It says isolated vowels are the input, so stream separation is neither needed nor simulated (p. 10). The speaker-independent categories are said to feed ARTWORD (Grossberg and Myers 2000).

IV. Model description (pp. 10 to 15). The periphery is a fourth-order gammatone filterbank spaced in ERB units (Holdsworth et al. 1988; Patterson et al. 1988; Cohen et al. 1995), with log mapping, half-wave rectification and low-pass filtering. The Anchor Log Frequency Map and Stream Log Frequency Map are orthogonal strip maps (Figure 4). The Anchor Map runs shunting on-center off-surround competition (Grossberg 1973, 1980) that picks the lowest active frequency (Eq. 4). That anchor cell gates a coincidence detector along its own strip (Eqs. 5 and 6), which moves the Stream Map activity into the anchor strip, giving the Anchored Stream. Diagonal sums over the crossed strips give the speaker-independent field S (Eq. 8, Figure 5). The sampled S field is categorized by fuzzy ARTMAP (Carpenter et al. 1992) (Figure 6), with ART_a for the complement-coded vowel spectrum, ART_b for vowel names, and a map field F^ab for match tracking. Eq. 9 is the vigilance test at the orienting system (Carpenter and Grossberg 1993; Grossberg and Versace 2008). The text says a higher vigilance gives finer categories and a lower one gives abstract categories. The Appendix (Eqs. A1 to A9) holds the fuzzy ART equations and is outside this segment.

V.A Stimuli (p. 15). Peterson and Barney (1952) is the database (with Watrous 1991). It has 76 speakers (33 male, 28 female, 15 children), each saying 10 vowels twice in /hVd/, for 1,520 tokens. Steady-state F0, F1, F2 and F3 were kept. Listeners in that study reached 94 percent in /hVd/. Table I (p. 16) lists the ten vowels, ARPAbet, IPA and /hVd/ word. The text also cites Hillenbrand and Gayvert (1993), who synthesized the steady-state values; 17 listeners reached 72.7 percent with flat F0 and 74.8 percent with F0 movement. The paper says it adheres to that study's methods.

V.B Procedure (p. 16). A vowel synthesizer (Slaney 1998) makes steady-state versions of all 1,520 tokens, with F0 and formants held constant. The sampling frequency is 16 kHz and the formant bandwidth 50 Hz. Figure 7 (PDF p. 17) shows IY waveforms. The text lists the simulation factors: vowel length, dynamic range, filter count, training set size, and inputs with or without F0. It says the dynamic range and filter count are varied to mimic listener variability, and inputs are presented in random order. The software is Matlab 7.1 with the Slaney auditory toolbox, on a dual-core Opteron (1.99 GHz, 3.18 GB), with statistics from Kirkman (1996) and Wessa (2007). No simulation result is on these pages.

## Architecture and mechanisms

Gammatone filterbank, PDF p. 10, Eq. 1; center frequencies 10 to 8000 Hz, ERB spacing (Eqs. 2 and 3, p. 11).
Anchor Map (asymmetric on-center off-surround shunting competition, f(x) = x^2), PDF p. 11, Eq. 4.
Coincidence detection along the anchor strip, Stream Map input gated by g(x_i0), PDF p. 11 (Eq. 5) and p. 12 (Eq. 6; Figure 4).
Anchored Stream and diagonal summation to the speaker-independent field S, PDF p. 13 (Eq. 8; Figure 5).
Fuzzy ARTMAP with ART_a, ART_b, map field F^ab and match tracking, PDF p. 14 (Figure 6), p. 15 (Eq. 9).
Front-end sources: SPINET (PDF p. 8, Figure 2), ARTSTREAM (PDF p. 9, Figure 3), and the ARTSPEECH architecture (PDF p. 7, Figure 1).

## Equations

Eight numbered equations are printed on these pages. Equation (7) is not printed: PDF p. 12 ends with Eq. (6) and Figure 4, and p. 13 opens with text and then Eq. (8). The Appendix equations are outside this segment.

| Label as printed | What it defines | Equation as printed (transcribed from image) | Variables | PDF page |
|---|---|---|---|---|
| (1) | Fourth-order gammatone transfer function | GT(f) = [1 + j(f - f_i)/b(f_i)]^-4 | GT(f); f, frequency; f_i, filter center; b(f_i), bandwidth | 10 |
| (2) | ERB as a function of center frequency | ERB(f_i) = 24.7 + 0.108 * f_i | ERB(f_i); f_i (Hz) | 11 |
| (3) | Filter bandwidth from ERB | b(f_i) = ERB(f_i) / 0.982 | b(f_i); ERB(f_i) | 11 |
| (4) | Anchor Map on-center off-surround shunting competition | dx_i0/dt = -A x_i0 + (B - x_i0)[I_i0 + f(x_i0)] - x_i0 sum over i<k of f(x_k0) | x_i0, anchor-map cell activity; I_i0, input; A = 0.1; B = 1; f(x) = x^2 | 11 |
| (5) | Coincidence cell activity at the intersection of anchor row i and stream column j | dx_ij/dt = -A x_ij + g(x_i0) I_j | x_ij; g(x_i0); I_j, Stream Map input at strip j; A = 0.1 | 11 |
| (6) | Anchor Map sigmoid gate | g(x_i0) = x_i0^b / (c^b + x_i0^b) | b = 100; c = 0.5 | 12 |
| (8) | Diagonal sum giving the speaker-independent S-field cell m | s_m = sum over j = 1 to n of x_{j-m, j} | s_m; n, filter count; m, S-field index | 13 |
| (9) | Vigilance test at the orienting system | rho_a \|A\| < \|A and w_J\| | rho_a, ART_a vigilance; A, complement-coded input; w_J, expectation of category J | 15 |

## Parameters

Constants given a value on these pages:
A = 0.1, decay rate in Eqs. 4 and 5 (p. 11). Eq. 5 uses the same symbol; the text does not say whether it is the same constant.
B = 1, upper bound in Eq. 4 (p. 11).
f(x) = x^2, signal function in Eq. 4 (p. 11).
b = 100, exponent in Eq. 6 (p. 12).
c = 0.5, half-activation constant in Eq. 6 (p. 12).
24.7 and 0.108, ERB constants in Eq. 2 (p. 11), cited to Glasberg and Moore (1990).
0.982, divisor in Eq. 3 (p. 11), no source cited.
10 Hz and 8000 Hz, lowest and highest filter center frequencies (p. 10).
16 kHz, sampling frequency of the synthesizer (p. 16), used in the procedure.
50 Hz, formant bandwidth of the synthesizer (p. 16).
1,520 tokens, 76 speakers (33 male, 28 female, 15 children), 10 vowels each said twice (p. 15). These are data counts, not model parameters.

Not printed on these pages: the fuzzy ARTMAP values (rho_a, alpha, beta, rho_ab), the time step or integration method for Eqs. 4 and 5, the F0 injection amount, the cells per strip, and the grid size. The text names beta only in the Appendix, and the simulation settings start on PDF p. 17.

Table I (p. 16) is transcribed in full: Number, ARPAbet, IPA and /hVd/ word for the ten vowels, 1 IY (Heed), 2 IH (Hid), 3 EH (Head), 4 AE (Had), 5 AH (Hud), 6 AA (Hod), 7 AO (Hawed), 8 UH (Hood), 9 UW (Who'd), 10 ER (Heard). IPA column, read from the page image (small glyphs at 200 dpi): 1 i, 2 ɪ, 3 ɛ, 4 æ, 5 ʌ, 6 ɑ, 7 ɔ, 8 ʊ, 9 u, 10 ɝ (the last glyph is a rhotic vowel, read as ɝ).

## Figures and tables

Figure 1, ARTSPEECH box diagram, PDF p. 7. Schematic.
Figure 2, SPINET stages 1 to 7, PDF p. 8. Schematic (reprinted from Cohen, Grossberg and Wyse 1995).
Figure 3, ARTSTREAM layers (pitch stream, pitch category map, pitch summation, spectral stream, log frequency map), PDF p. 9. Schematic (reprinted from Grossberg 2003).
Figure 4, Anchor Map and Stream Map as orthogonal grids (a) and coincidence detection (b), PDF p. 12. Schematic.
Figure 5, creation of speaker-independent item information by diagonal sampling, PDF p. 13. Schematic.
Figure 6, fuzzy ARTMAP architecture, PDF p. 14. Schematic (reprinted from Carpenter et al. 1992).
Table I, the ten vowels of the Peterson and Barney database, PDF p. 16. Reference table, not data.

No data figure or simulation figure is on these pages. Figures 7 to 12 fall in later segments.

## Simulations

None with results in these pages. The procedure on p. 16 lists the variables to be swept (vowel length, dynamic range, filter count, training set size, F0 inclusion) and the run environment. The protocol for each sweep is in the later segments.

## Claims, predictions, limits

The paper claims that exclusive allocation from streaming plays a role in speaker normalization (p. 5). It states that strip maps and asymmetric competition may explain how one speaker's normalized vowel is formed. It also says the two circuits may arise from similar designs (p. 2, p. 5). The authors name four limits in these pages: the Formant Ratio Theory needs many utterances per speaker and has no mechanism (p. 4); the streaming parts are not simulated, since isolated vowels are input (p. 10); the model uses SPINET preprocessing in place of the streamed input (p. 11); and the ART default parameters are taken from Carpenter et al. (1992) (p. 13).

## Relations

Built on, as cited: SPINET (Cohen, Grossberg and Wyse 1995); ARTSTREAM (Grossberg et al. 2004; Grossberg 2003); fuzzy ARTMAP (Carpenter et al. 1992); shunting competition (Grossberg 1973, 1980); the gammatone filterbank (Holdsworth et al. 1988; Patterson et al. 1988; Cohen et al. 1995); ERB (Glasberg and Moore 1990; Patterson and Rice 1987). Earlier speech models with the properties NormNet is meant to fit: Boardman et al. (1999), Grossberg et al. (1997), Grossberg and Myers (2000) (ARTWORD).
Contrasted, as cited: Formant Ratio Theory (Lloyd 1890 to 1892; Peterson 1961; Syrdal and Gopal 1986). Exclusive allocation is cited to Bregman (1990) as the source of the concept. Strip maps are cited to Grossberg and Repin (2003) for place-value number learning.

## Forward and backward references

Symbols used here and defined later: the fuzzy ART choice and match equations (A3, A7) and the update rule (A8) are in the Appendix, PDF pp. 33 to 35, as the text on p. 13 says. The fuzzy ART parameters alpha and beta are named in the Appendix (outside this segment), not on these pages. The F0 inputs to the Anchor Map are described on p. 6 and tested in the Simulations on PDF pp. 18 to 22 (later segments).

Later parts are said to depend on this segment for: the anchor cell and its gate (Eqs. 4 to 6), the diagonal sum (Eq. 8), and the vigilance criterion (Eq. 9). The Simulations depend on the 16 kHz and 50 Hz synthesis settings, and the 10 to 8000 Hz filter range.

I checked the full extraction only for the Appendix pointer. I did not search full_text for alpha, beta, or the Eq. 7 label beyond the pages in this segment.

## Page log

page_view: p. 1 (printed none) — Title page: title, Ames and Grossberg, Boston University, JASA in press, TR CNS/CAS-TR-08-005, submitted November 24, 2007, accepted September 12, 2008. No equations or numbers used by the model.
page_view: p. 2 (printed 1) — Abstract and PACS numbers. No new constants.
page_view: p. 3 (printed 2) — Section I opening: speaker variability, circular reaction and imitation, combinatorial explosion, what/where streams. No equations or parameters.
page_view: p. 4 (printed 3) — Section I continued: complementary properties, specificity of categories, ASR, Formant Ratio Theory and its two objections. No equations or parameters.
page_view: p. 5 (printed 4) — Section I end: strip maps, hypercolumns, streaming work and predictions; Section II opening, tonotopy and missing-fundamental data. No equations or parameters.
page_view: p. 6 (printed 5) — Section II: F0 maps, the F0 manipulation (no amount given), multiple strip maps, the diagonal map. No equations or parameters.
page_view: p. 7 (printed 6) — Figure 1, ARTSPEECH box diagram; Section III opening. Schematic, no numbers.
page_view: p. 8 (printed 7) — Figure 2, SPINET stages 1 to 7. Schematic, no numbers.
page_view: p. 9 (printed 8) — Figure 3, ARTSTREAM layers; text on ART and streaming. Schematic, no numbers.
page_view: p. 10 (printed 9) — Section IV opening and Eq. (1), gammatone transfer function; centers 10 to 8000 Hz.
page_view: p. 11 (printed 10) — Eqs. (2) to (5) as printed; A = 0.1, B = 1, f(x) = x^2 in the text; Eq. (3) is b(f_i) = ERB(f_i)/0.982.
page_view: p. 12 (printed 11) — Eq. (6), g(x_i0) = x_i0^b / (c^b + x_i0^b), with b = 100 and c = 0.5; Figure 4 (a) and (b), schematic. No Eq. (7).
page_view: p. 13 (printed 12) — Eq. (8), s_m = sum over j = 1 to n of x_{j-m, j}; Figure 5, schematic. Text opens with the diagonal, with no Eq. (7) label.
page_view: p. 14 (printed 13) — Figure 6, fuzzy ARTMAP with ART_a, ART_b and F^ab; rho_a, rho_b and rho_ab drawn, no values.
page_view: p. 15 (printed 14) — Eq. (9), rho_a \|A\| < \|A and w_J\|; V and V.A opening: Peterson and Barney, 76 speakers, 1,520 tokens.
page_view: p. 16 (printed 15) — Table I, ten vowels with ARPAbet, IPA and /hVd/ words; V.B Procedure: 1,520 tokens synthesized, 16 kHz, 50 Hz bandwidth, simulation factors, software.

Bibliography pages in this segment: none.

## Segment check

Counted on the page images (PDF pp. 10 to 16, rendered at 200 dpi; the text layer read for pp. 1 to 9 and checked against the Section headings on pp. 2, 3, 5, 7, 9, 10, 14, 15). Eight numbered equations: (1), (2), (3), (4), (5), (6), (8), (9); (7) is absent, as the note says. Parameter table: Table I. Figures: 1 to 6 (schematics); no data figure. Section headings: all eight present.

Added: nothing missing from the equation, figure, table or heading lists.

Corrected:
- Table I IPA column: "not reproduced" to the ten IPA symbols, transcribed from the page (see the Table I line above).
- Page log p. 14: "rho_a and rho_ab drawn" to "rho_a, rho_b and rho_ab drawn" (Figure 6 also draws rho_b).

Checked against the page image, no change needed (15 items): Eq. (1) gammatone, Eq. (2) ERB, Eq. (3) bandwidth divisor 0.982, Eq. (4) anchor competition with sum over i<k and f(x_k0), Eq. (5) coincidence term, Eq. (6) sigmoid gate, Eq. (8) diagonal sum over j=1 to n of x_{j-m,j}, Eq. (9) vigilance inequality; parameters A = 0.1, B = 1, b = 100, c = 0.5; Figure 4 (a) and (b) on PDF p. 12, Figure 5 on PDF p. 13 with its three labelled regions, Figure 6 on PDF p. 14. Page log: all 16 pages (1 to 16) have a line; no page was missing.
