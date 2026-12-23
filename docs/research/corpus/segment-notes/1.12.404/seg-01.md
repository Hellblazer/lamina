# 1.12.404, segment 1 of 4: PDF pages 1 to 16

## Scope

PDF pages 1 to 16. Page 1 is the title page with author affiliations, dates and the corresponding-author block. Page 2 is the abstract and keywords. Pages 3 to 16 are the body: 1. Introduction (p. 3), 2. Methods (p. 6) with subsections 2.1 to 2.7, 3. Results (p. 15) and 3.1 (p. 15). The segment ends in the middle of the Results, before Figures 6 to 9. No page of this segment is bibliography; the references follow the body (full_text line 800 is one of them).

This part sets up the model. It argues that a localist Item-and-Order working memory cannot hold one item at two list positions, and that a conjunction of spatial position and ordinal rank fixes this. It then lays out the lisTELOS circuit stage by stage (parietal 7a and counting cells, prefrontal working memory, supplementary eye field selection, frontal eye field plan and output layers, three basal ganglia gates, superior colliculus), states the coordinate frames, and reports benchmark simulations of four oculomotor tasks. The mathematics is deferred to Section 4 (full_text line 331 on).

## Content by section

Title and abstract (pp. 1 to 2). The authors are Silver, Grossberg, Bullock, Histed and Miller; submitted December 30, 2010, revised September 4, 2011, for Neural Networks, in press. The abstract states the claim: an Item-Order-Rank model where rank-selective representations let items repeat at arbitrary list positions. It names the PPC rank source, PFC rank-sensitive working memory, SEF saccade selection, FEF and basal ganglia (BG) control, and claims reproduction of behavioral, anatomical and electrophysiological data, plus a reconciliation of two SEF microstimulation studies on saccade latency.

1. Introduction (pp. 3 to 4). Defines working memory and immediate serial recall (ISR). Describes Item-and-Order working memory (Grossberg 1978a, 1978b), the primacy gradient, read-out by a rehearsal wave, and self-inhibition as inhibition of return. Calls the same scheme competitive queuing (Houghton 1990) and lists models built on it. Cites PFC recordings (Averbeck et al. 2002) for the same prediction. Argues that localist item nodes cannot represent repeated items, while PFC activity and error data show rank effects (Averbeck et al. 2003; Barone and Joseph 1989; Mushiake et al. 2006; Bowman and Wyble 2007; Conrad 1960; Henson 2001). Notes that Farrell and Lewandowsky (2004) found error-trial latencies better explained by primacy-gradient and self-inhibition models than by rank-alone models. Presents LIST PARSE (Grossberg and Pearson 2008) as the rank proposal this paper builds on. Names SEF as the selector of saccade plans from working memory, with the BG gating release of a saccade when a frontal-parietal resonance forms, as in TELOS (Brown, Bullock and Grossberg 2004). Says the model is tested on visually and memory-guided saccades, sequential saccades and ISR, and on SEF microstimulation (Histed and Miller 2006; Yang, Heinen and Missal 2008).

2. Methods (p. 6). States that the model has many cell populations with continuous firing rates, local inhibition for competition, and that the equations are in Section 4.

2.1 Posterior parietal cortex: cue onset and rank activity (pp. 6 to 7). Cue inputs excite area 7a cells P^X, which track the cue while it is present. Interneurons P^I track the input. A third population of transient onset cells P^Y responds strongly right after cue onset and then settles lower, because of the balance of P^X excitation and P^I inhibition. P^Y drives PFC working memory. LIP cells P^L hold cue representations and compete with FEF plan cells. The counting cells P^C carry a preferred rank r and are set by Table 1: the first cue activates rank 1, the second rank 2, and so on, with one counting cell active at a time. The text cites the numerosity and temporal counting data in PPC: Nieder and Miller (2004b), Roitman, Brannon and Platt (2007), Sawamura, Shima and Tanji (2002) and Nieder et al. (2006). It says that numerosity information appears earlier in PPC than in PFC (Nieder and Miller 2004b), and that this supports PPC as the rank source.

2.2 Prefrontal cortex: Item-Order-Rank spatial working memory (pp. 7 to 9). PFC cells M_ir combine P^Y position input with P^C rank input, so one stored cell is a position-rank conjunction within a hypercolumn for each position (Figure 2). Each stored item inhibits the others through interneurons M^Q, so later items are weaker. This gives a finite-capacity store with a primacy gradient (Bradski et al. 1994). The gate mu switches the PPC input to PFC off for tasks that do not need visual storage, which the text ties to PFC data (Fuster 1973; Kojima and Goldman-Rakic 1984) and to the blacklisting account of Awh and Vogel (2008), Tsushima, Seitz and Watanabe (2008) and Warden and Miller (2010).

2.3 Supplementary eye field: selection of saccade plan (pp. 9 to 10). SEF is a winner-take-all network over M_ir. It has two excitatory layers S^X and S^Y, an inhibitory layer S^I, and habituative gates Z^A and Z^D on the reciprocal excitation. The gates prevent perseveration on one plan after it has won (habituation weakens the winner). The winner's WM representation is deleted through S^Y to M_ir, and its rank is removed in the rank-insensitive output S^O, which goes to FEF. The text cites medial frontal conflict and action-selection work (Nachev et al. 2005; Parton et al. 2007; So and Stuphorn 2010; Taylor, Nobre and Rushworth 2007). Microstimulation adds a shunted term, a Gaussian over the stimulation site (Equation 26), excites SEF cells, and habituates synapses in a Gaussian gradient after stimulation (Histed, Bonin and Reid 2009 on the spread of stimulation).

2.4 Frontal eye field: planning of volitional saccades (pp. 10 to 11). FEF has a plan layer F^P, an output layer F^O, interneurons F^I and postsaccadic cells F^X. The plan layer holds the SEF-selected plan until the task allows the saccade. The output layer can respond to the plan only when a BG gate opens. Gate opening needs FEF plan and LIP activity to agree (Brown, Bullock and Grossberg 2004; Buschman and Miller 2007). Output cells drive SC (Equation 32) through a second gate (Hikosaka and Wurtz 1983; term G^N). Postsaccadic cells F^X are driven by SC after a saccade and clear the plan layers. Figure 3 shows the two layers and the gates in three panels.

2.5 Basal ganglia: coherence detection and gating (pp. 11 to 13). Three BG loops (Middleton and Strick 2000) are each based on the TELOS BG implementation (Brown et al. 2004). Each loop has direct-pathway MSPNs, indirect-pathway MSPNs, GPe and SNr. The direct pathway disinhibits its target, and the indirect pathway inhibits it. The three loops are the WM loop (Figure 4A), which gates flow from M_ir to SEF selection cells S^X through the thalamic rehearsal gate R (Equation 38); the FEF loop (Figure 4B), which gates flow from F^P to F^O through thalamic gate T (Equation 43); and the collicular loop (Figure 4C), which gates SC cells C from FEF output F^O and LIP P^L. A fixation cue keeps the WM and collicular gates shut. In the WM loop the fixation-driven input runs through a hard-coded weight W^F from LIP to the indirect pathway (Equation 35); Figure 4C draws the same W^F link into the collicular loop, but the text gives no separate equation for it there. The collicular indirect activity is defined by Equation 46. The text cites Frank (2005), Frank, Loughry and O'Reilly (2001) and Mink (1996) for the direct and indirect pathway account, and Alexander and Crutcher (1990), Bullock and Grossberg (1988, 1991), Hikosaka and Wurtz (1983) and Gancarz and Grossberg (1999) for gating. The stated purpose is to stop reactive saccades when a planned one is right, and to stop saccade averaging (Lee, Rohrer and Sparks 1988; Ottes, Van Gisbergen and Eggermont 1984).

2.6 Superior colliculus: saccade execution (p. 14). SC is a single population C driven by FEF output F^O and LIP P^L. A saccade is executed when C passes threshold theta = 0.3 (Equation 30). The model then updates eye position epsilon, which sends FEF postsaccadic cells F^X to clear the plan layers.

2.7 Retinotopic and craniotopic coordinate frames (pp. 14 to 15). FEF and SC are retinotopic (Bruce et al. 1985; Robinson and Fuchs 1969; Wurtz and Goldberg 1972; Sparks, Holland and Guthrie 1976). SEF and PFC are craniotopic (Bon and Lucchetti 1990; Lee and Tehovnik 1995; Schall 1991; Sommer and Tehovnik 1999). Gain fields transform retinotopic input to craniotopic in PPC (Andersen, Essick and Siegel 1987; Zipser and Andersen 1988) and the ARTSCAN model (Fazl, Grossberg and Mingolla 2009) is cited for the craniotopic mapping W^C (Equation 4). The authors admit that SEF's frame is contested (Park, Schlag-Rey and Schlag 2006; Olson and Gettner 1999; Olson and Tremblay 2000; Tremblay, Gettner and Olson 2002; Chen and Wise 1995a, 1995b, 1996; Mann, Thau and Schiller 1988), and say the bulk of the data favors craniotopy. The FEF map back from SEF uses a gain field W^R (Equation 3). The authors note that craniotopic coding suits a sequence of saccades because it stays stable as the eyes move (Grossberg and Kuperstein 1989; Droulez and Berthoz 1991; Mitchell and Zipser 2003).

3. Results (p. 15). Simulations are reported as a sequence of oculomotor tasks that the model "builds upon" TELOS (Brown et al. 2004) and LIST PARSE (Grossberg and Pearson 2008).

3.1 Model simulations of basic oculomotor tasks (pp. 15 to 16). The four benchmark tasks follow Hikosaka, Sakamoto and Usui (1989): saccade (gap 0), gap 500, overlap and delayed saccade. The authors say the model saccades reactively to cues (Figure 6), holds saccades while the fixation point is still on (overlap, Figure 7), and stores a single plan over a delay (delayed saccade, Figure 8). The fixation point drives LIP and 7a, which excites the direct pathway of the collicular loop. The gap effect (Jin and Reeves 2009; Pratt et al. 1999; Saslow 1967) is explained by the fixation-related indirect pathway subsiding before the target appears. Memory-guided saccades are slower because more BG gates must open (Gaymard et al. 1999; Ozyurt, Rutschmann and Greenlee 2006), and fMRI shows FEF, PPC and PFC more active in memory-guided tasks (Ozyurt et al. 2006).

## Architecture and mechanisms

Stage order for a cue: input I_i (Equation 2) to 7a cells P^X and interneurons P^I, to transient onset cells P^Y (pp. 6 to 7); P^Y and counting cells P^C (Table 1, p. 7) to PFC item-rank cells M_ir (pp. 7 to 8), with interneurons M^Q (p. 8) and the mu gate (p. 8); M_ir to SEF cells S^X and S^Y with interneurons S^I and habituative gates Z^A and Z^D (p. 9), output S^O (p. 9); S^O to FEF plan layer F^P (p. 10), with F^I, F^X and the output layer F^O (pp. 10 to 11); F^O and P^L to SC C (p. 14).

Mechanisms: transient onset from a feedforward inhibitory interneuron (p. 6); rank from counting cells that are set one at a time (p. 7, Table 1); item-rank conjunction in hypercolumns (p. 8, Figure 2); self-inhibition and WM inhibition by interneurons (p. 8); recurrent and feedforward winner-take-all with habituative gates (p. 9); deletion of the winner from WM and rank-free output (p. 9); microstimulation as a Gaussian shunted term with a habituation gradient (p. 10); three BG gates with direct and indirect pathways (pp. 11 to 13); a thalamic rehearsal gate R, a thalamic gate T, and a collicular gate (pp. 12 to 13).

Cell types named in this part: 7a transient onset cells, LIP cells, SPL counting cells, PFC item-rank cells and PFC interneurons, SEF selection and output cells, FEF plan, output, interneuron and postsaccadic cells, SC cells, and the MSPNs, GPe and SNr cells of each BG loop.

## Equations

No numbered or displayed equation is printed on pp. 1 to 16. The text cites the following equation numbers on these pages, and the printed definitions are in Section 4 (full_text line 331 on). The table has no rows because no equation is transcribed from the images on these pages.

| Label as printed | Defines (per text) | Equation transcribed | Variables | PDF page |
|---|---|---|---|---|
| none printed | (no displayed equations on pp. 1 to 16) | none | none | 1 to 16 |

Equation numbers cited in text on these pages, with the page and what the text says they define: Eq 2 (cue input I_i, p. 6); Eq 3 (retinotopic gain field W^R, p. 15); Eq 4 (craniotopic map W^C, p. 14); Eq 5, 6, 8 (7a cells P^X, P^I, P^Y, p. 6); Eq 9 (LIP P^L, p. 6); Eq 12, 13, 16 (PFC M_ir, mu gate, interneuron M^Q, pp. 7 to 8); Eq 18, 19, 20, 22, 23 (SEF S^X, S^Y, S^I, gates Z^A and Z^D, p. 9); Eq 24 (SEF output S^O, p. 9, and again p. 10); Eq 18, 20 and 22 also on p. 10 (microstimulation); Eq 26 (microstimulation Gaussian, p. 10); Eq 27, 28, 29 (FEF plan F^P, interneurons F^I, postsaccadic F^X, pp. 10 to 11); Eq 30 (saccade threshold, p. 14); Eq 31 (FEF output gating, p. 10); Eq 32 (SC C and gate G^N, pp. 10 and 13); Eq 33 to 37 (WM loop MSPNs M^D and M^I, GPe M^G, SNr M^N, weights W^F, pp. 12 to 13); Eq 38 (rehearsal gate R, p. 12); Eq 39 to 42 (FEF loop B^D, B^I, B^G, B^N, p. 12); Eq 43 (thalamic gate T, p. 12); Eq 44 (collicular direct MSPN G^D, p. 13); Eq 46 to 48 (collicular indirect MSPN G^I, GPe G^G, SNr G^N, p. 13).

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| theta (saccade threshold) | 0.3 | activity (dimensionless) | 14 (Eq 30) | SC cells C; a saccade is executed when C passes it |
| Counting cells per rank code (Table 1) | 3 cells, one active at a time | count | 7 | SPL counting cells P^C for ranks 1 to 3 |
| Benchmark cue timing, saccade (gap 0) | fixation on 0 to 500 ms, target on at 500 ms, target off at 1000 ms | ms (read from Figure 5 axis) | 16 | Figure 5 task protocol |
| Benchmark cue timing, gap 500 | fixation off at 500 ms, target on at 1000 ms, target off at 1500 ms | ms (read from axis) | 16 | Figure 5 task protocol |
| Benchmark cue timing, overlap | fixation on at 0 to 1000 ms, target on at 500 ms, target off at 1500 ms | ms (read from axis) | 16 | Figure 5 task protocol |
| Benchmark cue timing, delayed saccade | fixation on 0 to 1500 ms, target on 500 to 1000 ms | ms (read from axis) | 16 | Figure 5 task protocol |

The timings in the last four rows are read off the Figure 5 axis (ticks at 500 ms spacing), so they are accurate to about 20 ms. They are not printed as numbers in the text.

## Figures and tables

Figure 1 (p. 5): schematic of the whole lisTELOS model, with boxes for PPC, PFC, SEF, FEF, the BG loops, SC and thalamus, and connection types (excitatory, inhibitory, habituative gate, multiplicative). Schematic.

Figure 2 (p. 8): schematic of the position-rank conjunction in PPC and PFC hypercolumns, with panels A (first cue, SPL counting cell active) and B (sequence with one position cued twice). Schematic.

Table 1 (p. 7): counting cell activity vectors for ranks 1 to 3. Specification, not data.

Figure 3 (p. 11): schematic of FEF plan layer and output layer interaction with BG gates, panels A to C. Schematic.

Figure 4 (p. 13): schematic of the three BG loops (A working memory loop, B FEF loop, C collicular loop). Schematic.

Figure 5 (p. 16): simulation output, the four benchmark tasks (overlap, saccade gap 0, gap 500, delayed saccade) as traces of F (fixation), T (target) and E (eye movement) over 0 to 2000 ms. Reported latencies: gap 500 64 ms, saccade gap 0 137 ms, overlap 137 ms, memory-guided 256 ms. Inputs are the timings above; the reported values are SC burst timings as the caption states.

## Simulations

Protocol for all four benchmark tasks (Figure 5, p. 16): fixation point and target timed as in the table above; the model runs with the stated circuit (Figures 1 to 4 and Section 2). Latency is the time of the SC burst.

Results as printed: saccade (gap 0), 137 ms; gap 500, 64 ms; overlap, 137 ms; delayed (memory-guided) saccade, 256 ms. The text states the gap effect (shorter latency with fixation removed before the target) and that memory-guided saccades are slower. Parameter changes between tasks are not described on these pages; only task timing differs. The text's claim that the model "solves" the tasks rests on this single figure; trace-level comparison with data is left to Figures 6 to 9, which are outside this segment.

The microstimulation simulations (Histed and Miller 2006; Yang, Heinen and Missal 2008) are announced at p. 10 and in the abstract but are not run on these pages.

## Claims, predictions, limits

Stated by the authors on these pages:
- The model is the first to use rank information quantitatively to simulate rank-order coding in spatial WM (p. 4).
- SEF selects saccade plans from spatial WM, and the BG release a saccade only when a frontal-parietal resonance develops (p. 4).
- The model reproduces the four benchmark tasks with latencies consistent with the literature, including the gap effect and slower memory-guided saccades (pp. 15 to 16).
- The gap effect follows from fixation-related indirect-pathway activity subsiding before the target appears (p. 16).
- Craniotopic SEF is "sufficient to support the model's operation and data simulations" despite conflicting findings on its frame (p. 15).
- The mu gate is a "learned competency" that switches off WM input in non-WM tasks (p. 9). This is a proposal, not a tested result on these pages.
- Blacklisting of distractors is put forward as one possibility, with the other possibility left open (p. 9).

Limits stated by the authors: the SEF coordinate frame is contested (pp. 14 to 15); the thalamic stage of SC-to-FEF feedback is omitted for simplicity (p. 11); PFC craniotopy is adopted because it fits SEF, not because it is established (p. 14). 
## Relations

Builds on: Item-and-Order working memory (Grossberg 1978a, 1978b); competitive queuing (Houghton 1990); LIST PARSE (Grossberg and Pearson 2008), which this article builds upon (p. 3); TELOS BG gating (Brown, Bullock and Grossberg 2004); the Item-Order-Rank proposal of LIST PARSE for rank coding in PPC.

Contrasts with: rank-alone models (Farrell and Lewandowsky 2004 found item-and-order models fit error-trial latencies better, p. 3); localist competitive queuing, which cannot store repeated items (p. 3).

Other rank-incorporating models named without detailed comparison: Bohland et al. 2010; Bradski et al. 1994; Brown, Preece and Hulme 2000; Burgess and Hitch 1999; Henson 1998 (p. 3).

Uses: the BG implementation of each of the three loops is "based on" TELOS (p. 11). The rank coding from PPC follows the LIST PARSE proposal (p. 3).

## Forward and backward references

Symbols defined in Section 4 (full_text lines 331 to 676): equations on these pages are defined there. Equation 2 and 5, 6, 8 (7a cells) at full_text 358 to 383 (Sections 4.2 and 4.3). Equation 9 (LIP) at full_text 383 (Section 4.4). Counting cells P^C (Section 4.5) at full_text 404 to 406. Equations 12, 13, 16 (PFC WM) at full_text 418 to 422 (Section 4.6). Equations 18 to 24 (SEF) at full_text 454 to 495 (Section 4.7). Equation 26 (microstimulation) at full_text 512 (Section 4.8). Equations 27 to 31 (FEF) at full_text 521 to 552 (Section 4.9). Equation 32 (SC) at full_text 567 to 573 (Section 4.10). Equations 33 to 48 (BG loops) at full_text 575 to 676 (Sections 4.12 to 4.15). Equations 3 and 4 (gain fields) are used in Section 4.11 at full_text 573.

Symbols introduced here and used later: theta = 0.3 (Equation 30) is referred to in the text here as the saccade threshold. The text says the benchmark traces of Figures 6 to 9 (outside this segment) depend on the fixation-driven gating of the collicular loop and the WM rehearsal gate described here (p. 15). The microstimulation simulations are said to depend on the SEF equations of Section 4.8 (full_text line 512).

## Page log

page_view: p. 1 — title page, authors, affiliations, dates, corresponding author
page_view: p. 2 — abstract and keywords
page_view: p. 3 — Introduction, Item-and-Order and competitive queuing, rank models
page_view: p. 4 — Introduction continued, SEF and BG, lisTELOS aim
page_view: p. 5 — Figure 1, whole-model schematic
page_view: p. 6 — Methods intro and 2.1 (PPC onset and counting cells), start
page_view: p. 7 — 2.1 continued, Table 1 (counting cell vectors), 2.2 start
page_view: p. 8 — 2.2 PFC WM, Figure 2 (position-rank schematic), mu gate
page_view: p. 9 — 2.2 end, 2.3 SEF winner-take-all, habituative gates
page_view: p. 10 — 2.3 end, microstimulation, 2.4 FEF start
page_view: p. 11 — Figure 3 (FEF schematic), 2.4 end, 2.5 BG start
page_view: p. 12 — 2.5 BG direct and indirect pathways, WM and FEF loops
page_view: p. 13 — Figure 4 (three BG loops), collicular loop text
page_view: p. 14 — 2.6 SC, 2.7 coordinate frames
page_view: p. 15 — 2.7 end, 3 Results, 3.1 start
page_view: p. 16 — Figure 5 (benchmark tasks), 3.1 end

Each page of the segment has a line here (pp. 1 to 16). Pages 1 to 4 were read from the text layer only. No bibliography pages in this segment.

## Segment check

Counted: no numbered or displayed equations on pp. 1 to 16. Page images were checked for pp. 5, 7, 8, 10, 11, 13, 14 and 16; the other pages were read from the text layer, which carries no math. Parameter tables: Table 1 (p. 7), which has three rows and is in the note. Figures: 1 (p. 5), 2 (p. 8), 3 (p. 11), 4 (p. 13), 5 (p. 16), all five in the note. Printed headings 1, 2, 2.1 to 2.7, 3 and 3.1 are all in the note.

Added: Eq 18 and 22 cited again on p. 10, and Eq 24 on p. 10, to the equation list.

Corrected: Section 2.5, "are each a copy of the TELOS BG implementation" to "are each based on the TELOS BG implementation" (p. 11 says "based on"). Parameters, saccade (gap 0) row: "fixation off at 0 to 500 ms" to "fixation on 0 to 500 ms" (Figure 5, p. 16: fixation on 0 to 500, off at 500).

Checked against the page image: Eq 9, 12, 24, 26, 27, 28, 31 and 32 as cited on pp. 7 and 10; theta = 0.3 with Eq 30 (p. 14); Table 1 vectors (p. 7); Figure 5 latencies 64, 137, 137 and 256 ms (caption, p. 16); the timing rows for gap 500, overlap and delayed saccade (traces, p. 16); the trace axis 0 to 2000 ms; Figure 1 boxes and connection types (p. 5); Figure 2 panels (p. 8); Figure 3 panels A to C (p. 11); Figure 4 loops A to C (p. 13). Page log has a line for each of pp. 1 to 16.
