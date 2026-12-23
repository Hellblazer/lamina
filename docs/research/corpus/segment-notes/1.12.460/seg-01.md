# Grossberg & Myers (1999), The resonant dynamics of speech perception: segment 1 of 4

## Scope

PDF pages 1 to 17 (printed pages 1 to 13, plus unnumbered front matter on PDF 1 to 4). Printed headings on these pages: Abstract (PDF 4); "1. Introduction" (printed 1, PDF 5); "2. Neural Dynamics of Phonemic Integration" (printed 2, PDF 6); "3. ARTWORD: Adaptive resonance in word perception" (printed 11, PDF 15), whose text runs into printed 13. Section 2 has no numbered subsections; its topics are run-in paragraphs on backward effects, phonemic restoration, context and trading relations, working-memory rate invariance, and the masking field. No bibliography falls in this segment.

This part states the problem and the model's approach. The Repp, Liberman, Eccardt and Pesetsky (1978) result shows that a later fricative ("ship") changes the percept of an earlier word ("gray" heard as "great"). The authors argue that a resonance between a phonemic working memory and a multiple-scale list-chunk (masking) field can bind items across a silent gap, and they introduce ARTWORD as the model that does this. Section 2 reviews phonemic restoration, duration-based context effects, the 150 msec geminate-cluster difference (Repp 1980), and speech-rate effects, and then lists the two design problems (rate-invariant item storage, and a chunk network that picks the best grouping). Section 3 introduces ART, the ARTWORD architecture (Fig. 3), and the sequence of recency gradient, chunk competition, resonance and reset.

## Content by section

Abstract (PDF 4). States the claim: ARTWORD simulates Repp et al. (1978) context-sensitive data; list chunks compete while integrating bottom-up input; resonance is slower than working-memory activation, so later input can change the grouping; resonant transfer and competitive learning help determine which groupings win; habituating transmitter causes resonant collapse.

1 Introduction (printed 1 to 2). Reviews the Repp et al. (1978) sentence "Did anyone see the gray ship?" and its two effects: silence between "gray" and "ship" switches the first word between "gray" and "great"; noise duration in "ship" switches the second word between "ship" and "chip". Cites psycholinguistic, neuroscience and statistical pattern-recognition work (Cutler et al. 1997; Lisker 1985; Repp 1982; Repp and Liberman 1987; Margolin 1991; Miller, Delaney and Tallal 1995; Rauschecker 1998; Lippmann 1989; Jelinek 1976, 1995; Nakatani and Hirschberg 1994) as partial answers. States the model's list-chunk claim and cites the earlier work it extends (Boardman, Grossberg, Myers and Cohen 1999; Cohen and Grossberg 1986, 1987; Cohen, Grossberg and Stork 1988; Grossberg 1986; Grossberg and Stone 1986; Grossberg, Boardman and Cohen 1997).

2 Neural Dynamics of Phonemic Integration (printed 2 to 11). Backward effects are said to constrain how perceptual units form, because the time scale of conscious speech differs from that of bottom-up processing. Phonemic restoration examples are cited: Warren (1970), Warren and Obusek (1971), Warren and Sherman (1974, p. 156, delayed context over two or three words), Warren and Warren (1970, p. 32), Samuel (1987, 1991), Bashford, Riener and Warren (1992), Repp (1992), Warren, Hainsworth, Brubaker, Bashford and Healy (1997). Context and trading relations are defined; the authors say the Repp et al. (1978) data show both across syllable boundaries. Figure 1 (printed 3) gives the four-region boundary map. Figure 2 (printed 6) gives the macrocircuit. Section 2 then sets out the bottom-up item working memory (with He et al. 1997 for duration-tuned cortical cells), rate-invariant storage via PHONET (Boardman et al. 1999; durational contrast, Kluender and Walsh 1988), and the masking field's list selectivity and temporal chunking problem (Cohen and Grossberg 1986; Grossberg 1978a, 1984, 1986; Miller 1956). The masking field can naturally explain the magic number seven (Grossberg 1978a, 1986; Miller 1956), and the paper says it anticipated data on the word length effect (Samuel, van Santen and Johnston 1982, 1983), printed 9 to 10. Repp (1980) and Grossberg et al. (1997) are discussed for the geminate and cluster consonant contrast. Speech-rate effects in interrupted speech (Bashford et al. 1988) are said to modulate resonance rate. The section closes on the model's two design issues and the claim that ARTWORD is perhaps the first real-time model of these context effects (printed 11).

3 ARTWORD (printed 11 to 13). ART is introduced with its applications to vision and audition (Carpenter and Grossberg 1991; Chey, Grossberg and Mingolla 1997; Grossberg 1994, 1999b, 1999c; Grossberg and Merrill 1996; Grossberg and Williamson 1998, 1999; Grunewald and Grossberg 1998; Grossberg and Stone 1986; Boardman et al. 1999; Grossberg et al. 1997). The three ART design principles named are temporal pattern storage in working memory, automatic gain control for rate invariance, and top-down matching. Figure 3 (printed 12) is the architecture: input phonetic features, phonemic item working memory, automatic gain control, and masking field of unitized lists, with habituative gates and adaptive filters. Printed 13 gives the processing cycle: bottom-up activation of items (Fig. 4A in the text, not on these pages), recency gradient from competition in working memory (Fig. 4B), list chunks crossing threshold and inhibiting one another in proportion to list length (Fig. 4C), and mismatch reset by an orienting system with a vigilance threshold.

## Architecture and mechanisms

Macrocircuit (printed 6, Fig. 2): iconic sensory features, then phonemic item and order working memory, then list grouping network (masking field), then semantic network, with bidirectional adaptive pathways between adjacent levels. Items are stored in working memory with a recency gradient. Competition in working memory forces earlier items to lower activity. The list chunk level holds unitized context-sensitive representations of item sequences, and chunks with more items have stronger masking. Resonance is the positive feedback loop between the masking field and working memory, transmitted through adaptive filters, and it boosts both chunk and items ("resonant boost", printed 13). Two ART control structures govern reset (printed 13). The first, mismatch reset (orienting system, arousal burst, vigilance threshold), is described on printed 13. The second is habituative collapse (transmitter depletion ending a resonance). Printed 7 uses the term for the self-termination of a resonance; the paper names it as the second reset mechanism after the Fig. 4 caption, outside this segment, and Fig. 4D shows it. Non-specific top-down inhibition of items not represented by active chunks is described on printed 5. A circuit-level note: the authors say the working memory is rate-invariant through transient-to-sustained gain control in PHONET (printed 8).

## Equations

No numbered or displayed equations appear on PDF pages 1 to 17. Pages 5 to 17 are running prose; the only mathematics is inline symbol names (/ba/, /wa/, /tʃ/, /ʃ/). The equation table for this segment is empty.

## Parameters

No constant is given a model value on these pages. The numbers that appear are stimulus and data values quoted from Repp et al. (1978): the original "ship" fricative of about 122 msec (printed 3); noise durations of 160 msec and 180 msec in the boundary figure; silence durations to 100 msec (printed 3 to 4); a silent interval about 150 msec longer for geminate than cluster consonants (printed 7); about 100 msec silence in the "gray great" region (printed 3). Figure 1's axes run noise 60 to 180 msec and silence 0 to 100 msec. The step size of the noise manipulation is not stated on these pages.

## Figures and tables

Figure 1 (printed 3, PDF 7): data. Perceptual boundaries among "gray ship", "gray chip", "great ship" and "great chip" as functions of silence duration and noise duration, redrawn from Repp et al. (1978) Figure 4, p. 630. Four numbered regions.
Figure 2 (printed 6, PDF 10): schematic. Macrocircuit with four stacked levels and bidirectional adaptive pathways.
Figure 3 (printed 12, PDF 16): schematic. ARTWORD architecture: input phonetic features, phonemic item working memory, automatic gain control, masking field of unitized lists; legend for habituative gate and adaptive filter.
No tables on these pages.

## Simulations

No simulation result is shown on PDF pages 1 to 17. The text does describe simulation set-up here: printed 4 says "In the present simulations, parameters were set in the working memory so that a recency gradient emerged" (no values given), and printed 1 says the model is used to simulate the Repp et al. (1978) data. The quantitative simulations of those data come later, and the text refers to Fig. 4 (ARTWORD perception cycle) which is an image not indexed in the text layer. The Fig. 4 caption is in full_text near line 175 (see Forward references).

## Claims, predictions, limits

The authors claim that resonance time scale, not fixed acoustic segmentation, sets the grouping of items, so later input can change the percept of earlier words (printed 1, 7). They claim ARTWORD is perhaps the first real-time model that simulates speech context effects with a chunking network giving retroactive re-segmentation of inputs over silence (printed 11). They state limits: the full realistic quantitative specificity is a goal for later work (printed 11), and the model uses simplified inputs (printed 11). They state that the model's list selectivity requires all item codes of a chunk to be active before resonance can start (printed 9).

## Relations

Builds on and extends: Repp et al. (1978) (the data); Repp (1980); Grossberg et al. (1997) (ARTPHONE; resonant account of cluster and geminate); Boardman et al. (1999) (PHONET); Cohen and Grossberg (1986, 1987) (masking field); Grossberg and Stone (1986) (word recognition); Bradski, Carpenter and Grossberg (1994) (STORE working memory). Cites as background, without building on them: the phonemic restoration work of Warren and colleagues and Samuel (printed 2), and the lexical-identification and segmentation literature (Cutler et al. 1997; Pitt and Samuel 1990, printed 8). No work on these pages is said to be replaced.

## Forward and backward references

Symbols and equations used here but defined elsewhere: "habituative collapse" (printed 13) is explained later, with Fig. 4D and Grossberg et al. (1997), Grossberg (1986); in full_text the Fig. 4 caption is at about line 175 and the habituative collapse description at about line 176. "Resonant transfer" and "competitive teaming" are named in the Abstract and Introduction (printed 1) and are defined later; their Section 3 text is in full_text near line 180 (Fig. 5). The top-down threshold and sigmoidal signal functions cited in the Repp fit are in full_text near lines 337 and 646 (Appendix A, Eqs. A1 to A5, not on these pages). Later parts are said to depend on: the masking field's list selectivity and self-excitation scaled by list length, the habituating transmitter that ends resonance, and the reset mechanisms; these are developed in full_text at about lines 646 and 154 to 176.

## Page log

page_view: p. 1 (PDF) — title page: "The Resonant Dynamics of Speech Perception" (OpenBU repository cover, 1999-01).
page_view: p. 2 (PDF) — technical report cover, authors Grossberg and Myers, January 1999, CAS/CNS-1999-001; copyright and permission notice.
page_view: p. 3 (PDF) — title page with affiliations, dates, reprint address, funding footnotes; acknowledgement footnote.
page_view: p. 4 (PDF) — Abstract and keywords.
page_view: p. 5 (PDF, printed 1) — Section 1 Introduction, Repp et al. (1978) examples, ARTWORD preview.
page_view: p. 6 (PDF, printed 2) — Section 2 begins: backward effects, phonemic restoration, "[noise]eed is on the ..." example, context and trading relations.
page_view: p. 7 (PDF, printed 3) — Figure 1 (perceptual boundary map, redrawn from Repp et al. 1978, Fig. 4, p. 630) and the text on regions 1 to 4.
page_view: p. 8 (PDF, printed 4) — regions 2 to 4 text; questions on the time scale of the percept; the hierarchy of levels, adaptive filters, iconic features and working memory.
page_view: p. 9 (PDF, printed 5) — working memory recency and primacy gradients, list chunks, resonance, time scales.
page_view: p. 10 (PDF, printed 6) — Figure 2 macrocircuit (semantic network, list grouping network / masking field, phonemic item working memory, iconic sensory features).
page_view: p. 11 (PDF, printed 7) — resonance time scale, geminate versus cluster consonants, Grossberg et al. (1997), ART reference, speech-rate effects.
page_view: p. 12 (PDF, printed 8) — durational contrast, /ba/ versus /wa/, PHONET (Boardman et al. 1999).
page_view: p. 13 (PDF, printed 9) — list grouping network, "great" example, masking field and list selectivity, temporal chunking problem.
page_view: p. 14 (PDF, printed 10) — word length effect, masking field simulations, ARTPHONE and PHONET, the coupling of items and chunks.
page_view: p. 15 (PDF, printed 11) — end of Section 2; Section 3 ARTWORD introduction; ART applications list; design principles.
page_view: p. 16 (PDF, printed 12) — Figure 3 ARTWORD model architecture (masking field unitized lists, phonemic item working memory, input phonetic features, automatic gain control; legend).
page_view: p. 17 (PDF, printed 13) — ARTWORD processing cycle: bottom-up activation, recency gradient, list chunk competition and resonance, mismatch reset with orienting system.

## Segment check

Counted: numbered or displayed equations on PDF 1 to 17, 0 (the text layer of PDF 5 to 17 is prose with inline symbols only; no display math found). Parameter tables, 0. Figures, 3: Figure 1 (PDF 7), Figure 2 (PDF 10), Figure 3 (PDF 16); all three have rows in Figures and tables and were viewed as page images. Printed section headings: Abstract (PDF 4), 1 Introduction (PDF 5), 2 Neural Dynamics of Phonemic Integration (PDF 6), 3 ARTWORD (PDF 15); all present in Content by section. Page log: lines for PDF 1 to 17 all present, none missing.

Added: nothing. No equation, table, figure or heading was missing.

Checked against page images or text layer, 18 items: Figure 1 axes (noise 60 to 180, silence 0 to 100) and four regions; Figure 1 caption (redrawn from Repp et al. 1978, Fig. 4, p. 630); Figure 2 box order and connectors; Figure 3 labels and legend; Kluender and Walsh 1988 (PDF 12); Bashford, Riener and Warren 1992 (PDF 6, page image); Warren and Sherman 1974, p. 156; Warren and Warren 1970, p. 32; the 122 msec fricative; the 160 msec noise and 100 msec silence; the 150 msec geminate-cluster difference (Repp 1980); the three ART design principles (printed 11); list selectivity requiring all item codes (printed 9); limits stated on printed 11; non-specific top-down inhibition (printed 5); PHONET rate-invariant storage (printed 8); Pitt and Samuel 1990 (printed 8).

Corrected: nothing. Every checked item matches the page. Equation rows: none exist on this segment, so the eight-equation check does not apply. Parameter values in the segment are quoted data from Repp et al. (1978), not model constants.
