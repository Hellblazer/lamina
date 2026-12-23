# Segment 1 of 4: PDF pages 1 to 16 (printed pages 1 to 14)

tumbler: 1.12.389    source: Grossberg & Myers, "The resonant dynamics of speech perception: Interword integration and duration-dependent backward effects", Technical Report CAS/CNS-TR-99-001 (Psychological Review, in press)

## Scope

PDF pages 1 to 16: unnumbered title page (PDF p. 1) and abstract (PDF p. 2); section 1 Introduction (printed p. 1); section 2 Neural Dynamics of Phonemic Integration (heading printed p. 1, text printed pp. 2 to 10); and the opening of section 3 ARTWORD: Adaptive resonance in word perception (printed pp. 10 to 14). Printed page numbers run one behind the PDF page from PDF p. 3 on. The segment ends mid-sentence on printed p. 14, "the resonance shifts from the", which continues in segment 2. No bibliography falls in these pages.

This part sets up the problem and the model. The authors ask how listeners integrate phonemic items that arrive over time into syllables and words when a later sound changes the grouping of an earlier one. The worked case is Repp et al. (1978), where a silent gap and a fricative noise in "gray ship" change the percept among "gray ship", "great ship", "gray chip" and "great chip" (Figure 1). They then lay out a macrocircuit (Figure 2) and the ARTWORD architecture (Figure 3), and walk through a perception cycle (Figure 4): bottom-up activation, chunk competition, item-chunk resonance, and reset by habituative collapse. No equations or simulations appear in these pages.

## Content by section

Title page and abstract. The abstract summarises the model: phonemic items in working memory feed list chunks; chunks compete and feed back; resonance evolves more slowly than working memory, so later input can change the grouping; competitive teaming and resonant transfer decide the winner; habituating transmitter causes a resonant collapse.

Section 1, Introduction (p. 1). Cites Cutler, Dahan & van Donselaar (1997), Lisker (1985), Repp (1982), Repp & Liberman (1987) for psycholinguistics; Margolin (1991), Miller, Delaney & Tallal (1995), Rauschecker (1998) for neuroscience; Lippmann (1989), Jelinek (1976, 1995), Nakatani & Hirschberg (1994) for pattern recognition. Introduces ARTWORD, which "integrates temporally distributed phonemic items into unitized syllabic representations". Gives the Repp, Liberman, Eccardt & Pesetsky (1978) stimulus "Did anyone see the gray ship?". Says the main innovation is list chunks for variable-length words that compete, deliver top-down feedback, and receive bottom-up feedback. Credits Boardman, Grossberg, Myers & Cohen (1999), Cohen & Grossberg (1986, 1987), Cohen, Grossberg & Stork (1988), Grossberg (1986), Grossberg & Stone (1986), Grossberg, Boardman & Cohen (1997).

Section 2 (pp. 1 to 10). Subsection-less. Covers five topics in order. (a) Backward effects: phonemic restoration (Bashford, Riener & Warren 1992; Repp 1992; Samuel 1987, 1991; Warren 1970; Warren & Obusek 1971; Warren & Sherman 1974; Warren & Warren 1970; Warren et al. 1997), including the "legislature" and "bandwagon" cases, and delayed resolution over "[noise]eel is on the ..." (p. 2). (b) Acoustic segment types and trading relations (Anderson & Port 1994; Repp 1982). (c) Figure 1 read as the Repp et al. (1978) boundaries: regions 1 to 4 and the trading relation between silence and noise duration. (d) The hierarchy in Figure 2, with bidirectional adaptive pathways; He et al. (1997) on cat cortex tuning to noise burst duration; working memory with a recency gradient (Bradski, Carpenter & Grossberg 1994; Grossberg 1978a, 1978b). (e) Resonance as the coordinating time scale, with word durations and late recognition (Bard, Shillcock & Altmann 1989; Grosjean 1985). Within (e) the authors state the hypothesis that the rate of conscious speech equals the resonance time scale. They also discuss Repp (1980) on the silence needed to hear two consonants, Grossberg et al. (1997) on cluster versus geminate, Bashford et al. (1988) on speech-rate effects in continuity, durational contrast (Kluender & Walsh 1988), PHONET (Boardman et al. 1999) with transient and sustained working memories, and the masking field's list selectivity using the "great" example (chunks ATE, RAY, GRAY, RATE, GREAT). They end by saying prior models have not covered the full set of context effects.

Section 3, opening (pp. 10 to 14). Summarises the ART background (Grossberg 1976a, 1976b, 1980; Carpenter & Grossberg 1991; Chey, Grossberg & Mingolla 1997; Grossberg 1994, 1999b; Grossberg & Merrill 1996; Grossberg & Williamson 1998, 1999; Grunewald & Grossberg 1998), and the ART models of auditory streaming (Grossberg 1999c), word recall (Grossberg & Stone 1986), consonant manner (Boardman et al. 1999) and VC-CV integration (Grossberg et al. 1997). Describes the perception cycle (Figure 4), the two reset mechanisms (mismatch reset through the orienting system, and habituative collapse of transmitter, citing Grossberg 1986), and the competitive teaming and resonant transfer example that Figure 5 shows (printed p. 14; the figure lies outside this segment).

## Architecture and mechanisms

Macrocircuit (Figure 2, p. 5): auditory processing of acoustic inputs, then iconic sensory features, then phonemic item and order working memory, then list grouping network (masking field), then semantic network. Adjacent levels are joined by bidirectional pathways with adaptive filters.

ARTWORD (Figure 3, p. 11): input phonetic features feed phonemic item working memory through a plus pathway. Working memory and the masking field are joined by adaptive filters; the text says chunk-item feedback runs in both directions through them (p. 12). Habituative-gate symbols sit on these connections and on the masking field's self-loop. The text puts habituation of the transmitter in the working memory to masking field pathway (p. 14). The masking field has a self-excitatory loop (plus) and lateral inhibition (minus). An automatic gain control unit receives a plus from the masking field, marked with a minus beside its input arrowhead; the arrow from the gain control unit to working memory carries no sign. Habituative gate and adaptive filter are the two synaptic types in the legend.

Mechanisms stated in text (pp. 10 to 14): recency gradient in working memory (p. 4, p. 12); masking field with longer chunks inhibiting shorter ones, giving the temporal chunking solution (pp. 8 to 9); list selectivity, so a chunk cannot resonate until all its items arrive (p. 8); overlap-based inhibition between chunks (pp. 9 to 10); top-down non-specific inhibition plus specific confirmation of expected items (pp. 5 to 6); resonance as a positive feedback loop between chunk and items (p. 6, p. 12); resonant boost of activation as the percept (p. 12); mismatch reset via the orienting system with a vigilance threshold (pp. 12 to 14); habituative collapse of transmitter (p. 14).

## Equations

None on PDF pages 1 to 16. The text gives no numbered or displayed equations.

## Parameters

No model parameter values are given on these pages. The only numbers are Repp et al. (1978) stimulus values: about 122 ms of fricative noise in the original "gray ship" (p. 3), and a 160 ms noise duration at which "t" was reliably perceived out to the longest silence tested, 100 ms (p. 3). The text says working-memory parameters were set to produce a recency gradient (p. 4) but gives no numbers.

## Figures and tables

Figure 1 (p. 3, PDF p. 5): perceptual boundaries from Repp et al. (1978), Figure 4 p. 630, redrawn. Data, not simulation. Axes are silence duration (0 to 100 ms) and noise duration (60 to 180 ms), with regions 1 to 4 for gray ship, great ship, gray chip, great chip.

Figure 2 (p. 5, PDF p. 7): macrocircuit schematic.

Figure 3 (p. 11, PDF p. 13): ARTWORD architecture schematic, with legend for habituative gate and adaptive filter.

Figure 4 (p. 13, PDF p. 15): ARTWORD perception cycle in four panels (A) to (D), for the GRAY and GREAT chunks over /g/, /r/, /ei/. Schematic, illustrative of the cycle; no data or simulation output.

No tables in these pages.

## Simulations

None reported in these pages. The authors say the model simulates the Repp et al. (1978) data (p. 1) but the simulations are introduced in later segments. The Figure 1 curve is the experimental data, redrawn.

## Claims, predictions, limits

Stated by the authors: the conscious rate of speech equals the resonance time scale, which the authors say may not be available to introspection (p. 6). Grouping depends on arrival time, so a late sound can change an earlier percept (pp. 1, 4). ARTPHONE, PHONET and ARTWORD each simulate isolated data sets, using simplified inputs, and "a completely realistic level of quantitative specificity remains a goal for future work" (p. 10). ARTWORD is called "perhaps the first real-time model" that handles backward re-segmentation across silence (p. 10). Prosodic interplay is said to need to be part of any larger model (p. 8).

## Relations

Builds on: Grossberg et al. (1997) ARTPHONE (cluster and geminate stops; resonance and habituative collapse, pp. 7, 14); Boardman et al. (1999) PHONET (transient and sustained working memories, p. 8); Cohen & Grossberg (1986, 1987) masking field (pp. 8 to 10); Grossberg & Stone (1986) word recognition; Bradski et al. (1994) STORE working memory (p. 12). Contrasts with: the simpler bottom-up-only masking field simulations (p. 9), and the phonemic restoration literature, which the authors use as data rather than as a model (pp. 2 to 3). Data cited for the model: Repp et al. (1978), Repp (1980), Warren & Sherman (1974), Kluender & Walsh (1988), Bashford et al. (1988), He et al. (1997), Samuel, van Santen & Johnston (1982, 1983) on word length effects.

## Forward and backward references

Symbols introduced here: none beyond the figure labels GRAY, GREAT, CHIP, SHIP, RAY, ATE, RATE, and the chunk names WX, XY, YZ, XYZ (p. 14, Figure 5). Figure 5 is referred to on p. 14 and is on a later PDF page outside this segment. The ARTWORD equations are not in these pages; the text says the model is described "below" (p. 8, p. 9), so the formal model is in later segments. Printed p. 9 mentions "the ARTWORD model developed below". Later parts are said to depend on the list chunk and working memory architecture introduced here, and on the resonance and habituative collapse account (p. 13).

## Page log

page_view: p. 1 — title page: title, authors Grossberg and Myers, Boston University, January 1999, revised October 1999, Psychological Review in press, Technical Report CAS/CNS-TR-99-001.
page_view: p. 2 — abstract and key words.
page_view: p. 3 — printed p. 1, section 1 Introduction, first half.
page_view: p. 4 — printed p. 2, phonemic restoration and acoustic segment types; text only.
page_view: p. 5 — printed p. 3, Figure 1 (Repp et al. 1978 boundaries, redrawn) and its discussion.
page_view: p. 6 — printed p. 4, end of Figure 1 discussion, questions, hierarchy, working memory, list chunks; text only.
page_view: p. 7 — printed p. 5, Figure 2 macrocircuit schematic.
page_view: p. 8 — printed p. 6, feedback, resonance, time scales, Repp (1980) start; text only.
page_view: p. 9 — printed p. 7, Repp (1980) geminate and cluster, Grossberg et al. (1997), speech-rate effects, two issues; text only.
page_view: p. 10 — printed p. 8, PHONET, list grouping network, the "great" example.
page_view: p. 11 — printed p. 9, temporal chunking problem, masking field, word length effect; text only.
page_view: p. 12 — printed p. 10, overlap-based inhibition, ARTPHONE and PHONET comparison, start of section 3; text only.
page_view: p. 13 — printed p. 11, Figure 3 ARTWORD architecture schematic.
page_view: p. 14 — printed p. 12, ARTWORD representations, perception cycle, resonant boost, mismatch reset; text only.
page_view: p. 15 — printed p. 13, Figure 4 perception cycle, four panels.
page_view: p. 16 — printed p. 14, habituative collapse, competitive teaming, start of resonant transfer; text ends mid-sentence.

Bibliography pages in segment: none.

## Segment check

Counted: 0 numbered or displayed equations, 0 parameter tables, 4 figures (Figure 1 p. 3, Figure 2 p. 5, Figure 3 p. 11, Figure 4 p. 13), 0 data tables. Printed section headings: 1 Introduction, 2 Neural Dynamics of Phonemic Integration, 3 ARTWORD (PDF pp. 3, 4, 14). No equations appear on pp. 1 to 16 in the page images checked.

Added: nothing. The note already covered all four figures and the three headings.

Checked against the page images: Figures 1 to 4 (pp. 5, 7, 13, 15 rendered and read), plus the Figure 1 text values 122, 160 and 100 ms (p. 3). Page log has one line for every page from 1 to 16.

Corrected:
- Figure 3 description, "sends a minus back to working memory" (old) changed to a minus beside the arrowhead entering the gain control unit. The gain control unit to working-memory arrow carries no sign in Figure 3.
- Forward references, "(p. 4, p. 9)" changed to "(p. 8, p. 9)". The phrase "developed below" is on printed p. 8 (line 433 of the text layer) and printed p. 9. I found no "below" reference on printed p. 4.
