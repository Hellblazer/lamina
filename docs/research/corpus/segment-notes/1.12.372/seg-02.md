# Speaker normalization using cortical strip maps: segment 2 of 3 (PDF pp. 17-32)

## Scope

PDF pages 17 to 32 (printed pp. 16 to 31). The page range covers the rest of Section VI (Results, A to E), all of Section VII (Discussion, A to C), Section VIII (Conclusion) and the Acknowledgements. There is no bibliography in this segment; the references begin after the acknowledgements in segment 3.

Section headings as printed, with PDF page: VI. RESULTS (17); A. Number of filters for the filterbank (17); B. Dynamic range of filterbank (18); C. Training set size (20); D. Vowel duration (21); E. With and without adding F0 information (21); VII. DISCUSSION (22); A. Comparison to human listeners (22); B. Comparison to other speaker normalization techniques (28); C. Role of F0 in speaker normalization (29); VIII. CONCLUSION (31); ACKNOWLEDGEMENTS (32).

This part runs the NormNet simulations. A fuzzy ARTMAP classifier is trained on steady-state synthesized vowels from the Peterson and Barney (1952) set, with the front end a speaker normalization circuit that uses a tonotopic spectral map and an anchor map. The results section varies the filterbank (number of filters, low and high frequency endpoints), training set size, vowel duration and the addition of F0 information. The discussion compares the model with Hillenbrand and Gayvert (1993) listeners, with other normalization methods (VTLN, linear discriminant classifiers) and with the role of F0 in normalization. The conclusion claims a proof of principle that tonotopic strip maps and asymmetric competition can normalize speaker differences.

## Content by section

Section VI.A (printed pp. 16 to 17; Figure 8 on printed p. 17). Filterbank size was varied from 100 to 400 filters over 50 to 7500 Hz, with 400 training tokens and three runs per size, with and without F0 added to the anchor map. Adding F0 lowered performance by about 5 percent. ANOVA shows no effect of filterbank size, F[6,14]=0.338, p<0.91. Without F0 the mean sits between about 80.2 and 80.6 percent at every size; with F0 it falls from about 76.5 at 100 filters to about 75.3 at 400 (Figure 8 means, read from the page image).

Section VI.B (printed pp. 17 to 18; Figure 9a and 9b on printed p. 18). The low endpoint was varied from 20 to 180 Hz with the high end fixed at 7500 Hz, using 250 filters, 400 tokens, no F0. Best performance is with the low endpoint below 100 Hz (about 80 percent on average). A linear fit with negative slope gives mean R2 = 0.87 and best R2 = 0.94. The authors attribute the drop at low endpoints to some vowels carrying energy below 100 Hz. The high endpoint was varied from 5 to 8 kHz with the low end at 50 Hz. The slope is nearly zero (mean 0.00036, best 0.00067; R2 0.722 and 0.629). The authors say this is because the vowels contain only F0 to F3 information, and they expect F3 to F5 manipulation to matter less, which they have not tested.

Section VI.C (pp. 19 to 20, Figure 10). Training set size was varied from 100 to 600, five runs each, 250 filters over 50 to 7500 Hz, with and without F0 in the anchor map. At 100 tokens the text gives "near 73 percent". The figure means at 100 tokens are about 71.4 without F0 and 67.7 with F0; the best run without F0 is about 73.3. Without F0 the mean peaks at 400 tokens at about 80.1 percent. The text's 82.23 percent (400 tokens, no F0) is the best run, which the figure marks at about 82.2. The text says performance was better without F0 at every size; the figure shows the without-F0 mean above the with-F0 mean at every training set size.

Section VI.D (p. 20, Table II). Vowel duration of 62.5, 300 and 600 ms, four simulations each, 240 to 260 filters, 400 tokens, no F0. Duration had little effect, F[2,9]=0.2428, p<0.8. The authors say this may reflect the steady-state stimuli and that naturally produced vowels might differ.

Section VI.E (pp. 20 to 21, Table III). Three F0 conditions: none, F0 only in the anchor map, and F0 added to the spectrum and mapped redundantly into anchor and spectral maps. Fourteen runs each, 400 tokens of 62.5 ms vowels, 240 to 260 filters, low endpoint 20 to 100 Hz (see the Table II caption below for the inconsistency), high endpoint 7 to 8 kHz. No F0 gave the best result. The condition effect is significant, F[2,39]=41.58, p<0.001.

Section VII.A (pp. 21 to 27, Tables IV and V, Figure 11). Model and human results are compared with Hillenbrand and Gayvert (1993) flat-F0 identification rates. The model gets 79.96 percent overall against 72.7 percent for humans. Per-talker-group results (men, women, children) are given in Table IV(b). The condition effect across talker groups is significant, F[2,39]=147.1105, p<0.001. The authors say the model's F1 is biased low, which they attribute to the low endpoint being set at 10 to 100 Hz. The text also says the model has the tense-lax confusions IY/IH but not the EH/AE confusion. Figure 11 plots correct and incorrect simulated vowels on F1/F2 with Peterson and Barney ellipses, and the authors say most errors are near misses on category boundaries. Without speaker normalization, fuzzy ARTMAP learns about 30 categories instead of 10, and accuracy falls to 71.95 percent (p. 24 and p. 27).

Section VII.A continued (pp. 26 to 28). The authors set the model against exemplar models (Johnson 1997, 2005, 2006), which they say need teacher signals and large exemplar stores, and against the evidence on speaker-dependent word recognition and gender expectation effects. They claim NormNet learns a single category per sound from local knowledge in real time without a teaching signal.

Section VII.B (pp. 27 to 28). A survey of VTLN methods (Eide and Gish 1996; Wegmann et al. 1996; Zahorian and Jagharghi 1991; Glavitsch 2003) and their reported gains. The authors argue that accuracy figures are not comparable across datasets and classifiers, so they compare each method with human listeners instead, and conclude that the other systems may overfit human data.

Section VII.C (pp. 28 to 30, Figure 12 on p. 29). Role of F0 in normalization. The authors argue that F0 is not needed for typical speech, citing small gains from F0 in Nearey et al. (1979) and Sydral and Gopal (1986). They predict that extreme cases such as singing or infant-directed speech, where F0 can exceed F1, may need F0 and have not been tested. Figure 12 is a schematic of several streams, each with its own anchor map and a pitch category node that selects the anchor by competition.

Section VIII (p. 31). The conclusion restates the 79.96 percent result, the proposal that tonotopic strip maps with asymmetric competition define streams and normalize their spectra, and the stated future work on shared mechanisms between streaming and normalization.

Acknowledgements (p. 32). NSF SBE-0354378 and ONR N00014-01-1-0624.

## Architecture and mechanisms

The segment names these mechanisms and stages, all in the text and in Figure 12 (p. 29):

- Anchor map: receives the input spectrum with an optional F0 contribution and selects the anchor frequency for a stream (p. 17 onward; Figure 12 p. 29).
- Spectral map: receives spectral information only (p. 20). The Figure 12 caption (p. 29) describes asymmetric competition normalizing each selected spectrum within its stream; the pages do not name the anchor as the reference for that normalization.
- Stream map: the mapping that the Table III caption calls "Stream Map" and the text elsewhere calls spectral map (p. 20 and p. 22). The segment uses both names.
- Asymmetric competition: used to select the anchor and to normalize each selected spectrum within its stream (p. 29 to 30, Figure 12 caption p. 29 to 30).
- Pitch category node: wins a competition among streams and uses harmonic top-down expectation to pick compatible frequencies (Figure 12, p. 29 to 30).
- Fuzzy ARTMAP classifier: learns one category per vowel with normalization and about 30 without (pp. 24, 27). The classifier's own parameters are not given on these pages.

## Equations

No numbered or displayed equations appear on PDF pp. 17 to 32. The F-statistics and R2 values are in running text (pp. 17, 18, 19, 20, 21, 23 and 24) and are listed under Simulations, not here. Table of equation rows is empty for this segment.

## Parameters

Constants given a value on these pages. Units are as printed.

- Number of filters tested: 100 to 400 in steps of 50 (p. 17, Fig 8). Fixed at 250 for Fig 9 and Fig 10, 240 to 260 for Tables II, III and V (pp. 18, 19, 20, 23).
- Low frequency endpoint: 50 Hz as fixed value (p. 18, Fig 9b); range 20 to 180 Hz (p. 18, Fig 9a); 10 to 100 Hz in Table II and V captions (pp. 20, 23); 20 to 100 Hz in text on p. 20. The segment gives two different ranges for the same condition, and the Table II caption ("10-100 Hz") disagrees with the body text on p. 20 ("20-100 Hz"). Both are reported as printed.
- High frequency endpoint: 7500 Hz fixed (p. 17, p. 18); range 5 to 8 kHz (p. 18, Fig 9b); 7 to 8 kHz (pp. 20, 23).
- Filter dynamic range for training-set and filter sweeps: 50 to 7500 Hz (p. 17, p. 19).
- Training set size: 100, 200, 300, 400, 500, 600 vowels (p. 19); fixed 400 tokens elsewhere (p. 17, p. 18, p. 20, p. 23).
- Test/train split: training set drawn randomly without replacement, remainder used for test (p. 19).
- Vowel duration: 62.5, 300, 600 ms (p. 20, Table II). Fixed 62.5 ms for Tables III and V (pp. 21, 23).
- Runs per condition: 3 (filterbank sizes, p. 17; dynamic range, p. 18); 5 (training set, p. 19); 4 (vowel duration, p. 20); 14 (F0 conditions and final confusion matrix, pp. 20, 23).
- F0 range in humans: 50 to 800 Hz (p. 28); male F0 about 100 Hz, female about 200 Hz, infant up to about 400 Hz (p. 28).
- F0 stimulus setup: "F0 information was added to the spectrum to increase the energy at the filter corresponding to F0" (p. 20). The amount is not given.
- Model accuracy: 82.23 percent (400 tokens, no F0, p. 19); 81.61 best and 79.96 mean (Table II/III, p. 20 to 21); 71.95 percent without normalization (p. 24, p. 27); 30.29 nodes without normalization (p. 27).
- Human comparison: 72.7 percent (Hillenbrand and Gayvert 1993, p. 21).

Table II (p. 20), transcribed in full:

| Vowel duration (ms) | Best | Mean | SD |
|---|---|---|---|
| 62.5 | 81.61 | 79.96 | 0.81 |
| 300 | 79.91 | 79.28 | 0.49 |
| 600 | 80.80 | 79.96 | 0.87 |

Table III (p. 21), transcribed in full:

| F0 information | Best | Mean | SD |
|---|---|---|---|
| Without F0 | 81.61 | 79.96 | 0.81 |
| Only in the Anchor Map | 77.68 | 76.45 | 1.54 |
| In both the Anchor and Stream Maps | 78.04 | 77.33 | 0.64 |

Table IV(a) (p. 22), per vowel, simulation mean plus or minus SD and Hillenbrand and Gayvert (1993) flat F0: IY 95.53 ± 1.10 / 96.2; IH 86.90 ± 4.91 / 67.0; EH 70.28 ± 3.13 / 65.8; AE 81.98 ± 1.53 / 63.2; AH 83.96 ± 3.81 / 74.7; AA 80.39 ± 1.83 / 55.0; AO 70.99 ± 7.03 / 67.2; UH 81.35 ± 1.97 / 62.0; UW 66.10 ± 3.84 / 89.1; ER 82.03 ± 4.11 / 86.6; total 79.96 ± 0.81 / 72.7.

Table IV(b) (p. 22): men 80.35 ± 1.78 / 74.4; women 82.76 ± 0.54 / 72.2; children 72.71 ± 2.10 / 70.0.

Table V (p. 23 to 24), the confusion matrices for the flat-F0 stimuli. The Hillenbrand and Gayvert (1993) matrix (a) and the model matrix (b) are both on the page image; the model diagonal values are IY 95.53, IH 86.90, EH 70.28, AE 81.98, AH 83.96, AA 80.39, AO 70.99, UH 81.35, UW 66.10, ER 82.03. Rows are the presented vowel and columns the response. Largest model off-diagonal cells: row UW, column UH 29.21; row AO, column AH 14.56; row AA, column AH 13.50; row EH, column IH 16.79. The full 10 by 10 model matrix and the human matrix are on the p. 23 image and were not transcribed cell by cell in this note.

## Figures and tables

- Figure 7 (printed p. 16): waveforms of synthesized steady-state vowel IY for a man, a woman and a child, time axis 0 to about 62 ms. Stimulus data, not simulation output.
- Figure 8 (printed p. 17): filterbank size, 100 to 400 filters, with and without F0. Simulation.
- Figure 9a and 9b (p. 18): low endpoint 20 to 180 Hz and high endpoint 5 to 8 kHz sweeps. Simulation.
- Figure 10 (p. 19): training set size 100 to 600, with and without F0. Simulation.
- Table II (p. 20): vowel duration results. Simulation.
- Table III (p. 21): F0 condition results. Simulation.
- Table IV (a, b) (p. 22): per-vowel and per-talker-group identification, simulation and Hillenbrand and Gayvert (1993) human data.
- Table V (a, b) (p. 23): confusion matrices, Hillenbrand and Gayvert (1993) human data (a) and model simulation (b).
- Figure 11 (a, b) (p. 25): simulated correct (a) and incorrect (b) vowel tokens plotted in F1/F2 over Peterson and Barney (1952) ellipses. Simulation output on data.
- Figure 12 (p. 29): schematic of three streams with anchor maps, pitch category node and asymmetric competition. Schematic, no data.

## Simulations

Filterbank size (Figure 8): filters 100 to 400, 400 tokens, three runs each, with and without F0. Reports mean and best performance per size. Result: no size effect (F[6,14]=0.338), F0 lowers mean by about 5 percent.

Dynamic range (Figure 9a and 9b): 250 filters, 400 tokens, three runs, no F0. Low endpoint 20 to 180 Hz with high at 7500 Hz; high endpoint 5 to 8 kHz with low at 50 Hz. Results as given in VI.B.

Training set size (Figure 10): 100 to 600 tokens, five runs, 250 filters over 50 to 7500 Hz, with and without F0 in the anchor map. Result: the text gives 100 tokens as worst at about 73 percent; the figure means are about 71.4 without F0 and 67.7 with F0. The text's best value, 82.23 percent at 400 tokens without F0, is a best run; the mean there is about 80.1.

Vowel duration (Table II): 62.5, 300, 600 ms, four runs, 400 tokens, 240 to 260 filters, low endpoint 10 to 100 Hz (Table II caption) or 20 to 100 Hz (text), high 7 to 8 kHz, no F0. Result: no significant effect (F[2,9]=0.2428). Post hoc on UH and UW (printed p. 24): UH significant (F[2,9]=4.315, p<0.05), UW near significant (F[2,9]=3.320, p<0.09), best at 300 ms.

F0 conditions (Table III): none, anchor only, both maps; 14 runs; 400 tokens of 62.5 ms; 240 to 260 filters. Result: no-F0 best (81.61 best, 79.96 mean), F[2,39]=41.58, p<0.001.

Final model (Table IV, Table V, Figure 11): 14 runs, 240 to 260 filters with low endpoint 10 to 100 Hz, high 7 to 8 kHz, 400 training tokens of 62.5 ms, no F0, 10 categories learned (one per vowel). Result: 79.96 ± 0.81 percent correct.

No-normalization control (pp. 24, 27): classifier without the speaker normalization front end learns about 30 categories and reaches 71.95 percent. The text gives both "thirty" and "30.29". Protocol details (runs, filters, tokens) are not given on these pages.

## Claims, predictions, limits

Claims by the authors on these pages: the model gets 79.96 percent correct, comparable to human listeners at 72.7 percent (p. 21, p. 30). Normalization is needed to give one category per vowel; without it the classifier makes about 30 categories (p. 24, p. 27). Adding F0 to the anchor map hurts performance, so F0 in the original spectrum is enough for normalization of typical speech (p. 29). The model is said to learn in real time, without a teaching signal and with only local knowledge (p. 27), which the authors contrast with exemplar models. The model's confusions match tense-lax asymmetries only partly (p. 23).

Predictions stated but not tested: F3 to F5 manipulation should have little effect on identification (p. 19); F0 may matter for singing and infant-directed speech with very high F0 (p. 29 to 30); naturally produced vowels with varying duration may change the duration result (p. 20).

Limits stated by the authors: steady-state 3-formant synthesized vowels are harder than natural speech and lack context and durational cues (p. 26); the model learns only the vowel data, whereas humans learn from the whole language (p. 24); comparisons with human listeners are only qualitative (p. 21); the model is biased toward low F1 and may be affected by the low filter endpoint (p. 24); the F0 advantage is small in other work (p. 29).

## Relations

The text says it compares with or builds on these works, cited as printed.

- Hillenbrand and Gayvert (1993): the human benchmark for all confusion and identification comparisons (pp. 21 to 24).
- Peterson and Barney (1952): the vowel database used throughout; the 94 percent accuracy they report is cited (p. 26).
- Nearey (1979) and Nearey et al. (1979): linear discriminant results, 81 to 92 percent (pp. 28 to 29).
- Sydral and Gopal (1986): 81.8 to 85.7 percent with F0 and bark-transformed differences (pp. 28 to 29).
- Turner and Patterson (2003): Mellin transform, 79 to 84 percent (pp. 28 to 29).
- Wegmann et al. (1996), Zahorian and Jagharghi (1991), Eide and Gish (1996), Glavitsch (2003), Lee and Rose (1996, 1998): VTLN methods contrasted in VII.B (pp. 27 to 28).
- Johnson (1997a, 1997b, 2005, 2006): exemplar model, contrasted (pp. 27 to 28).
- Kraljic and Samuel (2007): categorical adjustments not always speaker-related (p. 26).
- Grossberg et al. (1997), Boardman et al. (1999), Grossberg and Myers (2000): ART-based speech categorization models that the NormNet circuit is said to fit within (p. 26).
- Fuzzy ARTMAP classifier and the ART framework: the classifier is a built-in component; no citation is given on these pages.
- Pierrehumbert (2006): the phonological principle quoted at p. 28.

## Forward and backward references

Backward and in-segment references: the text refers to "Section IV and the Appendix" for vigilance (p. 27) and to "Figure 1" for the ART speech network (p. 28). Neither is on these pages. The segment does not define a symbol used here that is defined earlier; I did not check these references against full_text.

Forward dependence: the conclusion relies on Figure 12 and on the claim that strip maps and asymmetric competition drive both streaming and normalization, which the text says is future work (p. 31). The discussion of F0 says the extreme-case tests are still to come (p. 29 to 30).

## Page log

page_view: p. 17 — Figure 7 (synthesized IY waveforms, man, woman, child); Results VI.A text; Figure 8 caption starts on p. 18.
page_view: p. 18 — Figure 8 (filterbank size, with and without F0); VI.B text; Figure 9 caption starts on p. 19.
page_view: p. 19 — Figure 9 (a) low endpoint sweep, (b) high endpoint sweep, with the caption; no body text.
page_view: p. 20 — VI.B high-endpoint text, VI.C training set text, Figure 10 (training set size) graphic and caption start.
page_view: p. 21 — Figure 10 caption end; VI.D vowel duration text; Table II; VI.E F0 text.
page_view: p. 22 — Table III (F0 conditions); VII.A text starts.
page_view: p. 23 — Table IV (a) per-vowel, (b) per-talker group; VII.A text on the confusion matrices.
page_view: p. 24 — Table V (a) Hillenbrand and Gayvert matrix, (b) model matrix; tense-lax text.
page_view: p. 25 — text only: UH/UW duration ANOVA, AA confusions, F1 bias, fuzzy ARTMAP categories.
page_view: p. 26 — Figure 11 (a) correct, (b) incorrect vowel tokens over Peterson and Barney ellipses.
page_view: p. 27 — VII.A text: Peterson and Barney 94 percent, ART framework, speaker-dependent memory, Kraljic and Samuel.
page_view: p. 28 — VII.A exemplar contrast (Johnson); VII.B VTLN text starts.
page_view: p. 29 — VII.B text continues; VII.C F0 text starts.
page_view: p. 30 — VII.C text continues; Figure 12 (schematic of streams and anchor maps) caption starts.
page_view: p. 31 — Figure 12 caption continues; VIII Conclusion text.
page_view: p. 32 — Acknowledgements (not bibliography; the references follow in segment 3).

Bibliography: none on pp. 17 to 32; p. 31 and p. 32 hold conclusion text and acknowledgements only.

## Segment check

Counted. Numbered or displayed equations on PDF pp. 17 to 32: none, from the text layer read in full and the page images of pp. 17 to 21, 23, 24, 26 and 30. The equation check has no rows to compare. Parameter tables: II, III, IV (a, b), V (a, b), all present. Figures: 7, 8, 9 (a, b), 10, 11 (a, b), 12, all present. Printed section headings: all 12 in the Section list plus Acknowledgements, all present.

Added. Nothing was missing from the item lists. The Page log had wrong content for pp. 19 to 31 and was rewritten for those pages; the entries for pp. 17, 18 and 32 were right and kept.

Page numbering. PDF page = printed page + 1 throughout this segment. The Scope, the Section list and the Page log use PDF pages. Body cites to tables and figures use printed pages. Cites that mixed the two were corrected as listed below.

Corrected (old to new):
- Figure 8, without F0: "near 80.5 percent at every size" to "between about 80.2 and 80.5 percent".
- Figure 8, with F0: "near 76 percent" to "about 76.5 at 100 filters, falling to about 75.3 at 400".
- Figure 10, 100 tokens: "near 73 percent" (text) kept as the text's claim; figure means are about 71.4 without F0 and 67.7 with F0, best run about 73.3 without F0.
- Figure 10, 400 tokens: "peaks at 82.23 percent" to "mean peaks at about 80.1; 82.23 is the best run (figure dot about 82.2)". The same fix is in the Simulations entry.
- Figure 7 time axis: "0 to 60 ms" to "0 to about 62 ms".
- Figure 7 page: "p. 17" to "printed p. 16". Figure 8: "p. 18" to "printed p. 17".
- Section VI.A cite: "(p. 17, Figure 8, p. 18)" to "(printed pp. 16 to 17; Figure 8 on printed p. 17)". Section VI.B cite: "(pp. 17 to 18, Figure 9a and 9b, p. 18 to 19)" to "(printed pp. 17 to 18; Figure 9a and 9b on printed p. 18)".
- Post hoc on UH and UW: "p. 24 to 25" to "printed p. 24".
- Section headings, PDF pages: B 17 to 18; C 19 to 20; D 20 to 21; E 20 to 21; VII 21 to 22; VII.A 21 to 22; VII.B 27 to 28; VII.C 28 to 29.
- Page log, pp. 19 to 31: Table II is on p. 21 (not 20), Table III on p. 22 (not 21), Table IV on p. 23 (not 22), Table V on p. 24 (not 23), Figure 11 on p. 26 (not 25), the Figure 12 caption starts on p. 30 (not 29), and p. 19 has only the Figure 9 caption.

Checked against the page image, 15 or more items: Figure 7 time axis; Figure 8 means at 100 and 400 filters, with and without F0; Figure 9 (a) endpoints 20 to 180 Hz and the low-endpoint trend; Figure 9 (b) axis 5000 to 8000 Hz and the flat trend; Figure 10 means at 100, 200 and 400 tokens; Table II, all nine values; Table IV (a) all ten rows and the total, and (b) all three rows; Table V (a) and (b) for the cells IY 96.2 and 95.53, IH to IY 25.1, EH to IH 16.79, AA to AH 13.50, AO to AH 14.56, UW to UH 29.21, and the UW diagonal 66.10; Figure 11 caption; Figure 12 streams and the pitch category node. Table III was checked from the text layer, not the image; the page image of p. 22 was not viewed.

Not in the note and not from the page: no equation, parameter or figure was added from outside the document.
