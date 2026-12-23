# Grossberg & Pearson (2008), TR-08-002, segment 3 of 6: PDF pp. 37-54 (printed pp. 35-52)

tumbler 1.12.454. Pages were read as images at 130 dpi and checked against the text layer. Printed page = PDF page minus 2. No page is bibliography. The segment ends mid-section 5.2 on PDF p. 54.

## Scope

Headings, with PDF page:
- End of Section 3, cell properties of sequence coding (37)
- 4. LIST PARSE model (38)
- 4.1 Cognitive Working Memory (38); 4.1.1 Unitized Category Inputs to Layers 4 and 6 (38); 4.1.2 Working Memory in Layers 6 and 4: Self-normalizing Competition Causes Primacy and Bowed Gradients (41); 4.1.3 Volitional Control of Working Memory Storage by Basal Ganglia (41); 4.1.4 Learned Bottom-Up Grouping of Item Sequences by List Chunks in Layers 2/3 (42); 4.1.5 Top-Down Learning from List Chunks to Working Memory Items (44); 4.1.6 Higher-Order Cognitive Invariants: Chunks of Chunks (44); 4.1.7 Homologous Laminar Cortical Circuits for Spatial and Temporal Processing? (45); 4.1.8 Homologous Working Memory Storage and Visual Imagery and Fantasy? (45)
- 4.2 Motor Working Memory (47); 4.2.1 Volitional Gating Between Cognitive and Motor Working Memory (47); 4.2.2 Sequential Rehearsal of Motor Plans (49)
- 4.3 Trajectory Generator (49); 4.3.1 VITE Model of Motor Trajectory Control (49); 4.3.2 Synergy, Synchrony, and Speed (50); 4.3.3 Neurophysiological Data (50)
- 4.4 Variable-Rate Volitional Control of Sequential Actions (50); 4.4.1 Coordinating Variable-Rate Rehearsal and Performance (50); 4.4.2 Anticipatory Selection of Actions (51); 4.4.3 Acceleration/Deceleration Estimates Influence Rehearsal Timing (52)
- 5 Data Simulations and Methods (53); 5.1 Serial Recall Simulations (53); 5.2 Modality Effects (54, begins)

The part gives the working-memory and motor-control core of LIST PARSE. Cognitive working memory stores item order as a primacy gradient in layers 6 and 4 through shunting competition. Layer 2/3 masking-field chunks learn those gradients. Volition gates storage. Motor working memory holds the same pattern as motor plans, selects one at a winner-take-all threshold, and performs it through a VITE trajectory generator scaled by a GO signal. A rehearsal signal built from fast and slow velocity cells (B minus A) times the next selection. Section 5 begins the simulation methods.

## Content by section

- 4 (38): The model's processes are mapped to the underlined regions of Figure 1. The Baddeley phonological loop is mapped to BA22/IPL, ventrolateral PFC, dorsolateral PFC and ventrolateral premotor cortex with anterior insula. The visuospatial sketchpad is mapped to dorsal and ventral streams, principal sulcus, dorsolateral PFC, SEF and FEF.
- 4.1.1 (38): Item inputs I_i are unitized category pulses. Each has magnitude .1 and lasts one simulation unit. They reach layers 4 and 6 at the task's inter-onset intervals, which the authors say lets the working memory code order without bias.
- 4.1.2 (41): Layers 6 and 4 form a recurrent on-center off-surround shunting loop (X_i in layer 4, Y_i in layer 6). Layer 6 has no competition and acts as a leaky integrator, so early items integrate longer and a primacy gradient results. For long lists, layer-4 normalization lowers activity and a recency gradient forms, which gives a bowed gradient. The text says three free parameters, fit to one task (Figure 7), plus noise and threshold, reproduce all serial and free recall data in Figures 6 to 9, with an added rehearsal-selection assumption.
- 4.1.3 (41-42): The inhibitory gain F is set by volition V_c. A small V_c leaves few items active. A medium V_c gives early recency and a reduced span. A strong V_c gives many items and a primacy gradient. The possible source is the basal ganglia, citing Brown, Bullock and Grossberg (2004).
- 4.1.4 (42): Layer 4 activities X_i reach list-chunk cells C_k in layers 2/3 through an adaptive filter (List Category Learning, Appendix eq. 6). Chunk cells form a masking field. Larger cells inhibit smaller ones more than the reverse, citing Grossberg (1978a), Cohen and Grossberg (1986, 1987), Grossberg and Myers (2000), Nigrin (1993) and Page (1994).
- 4.1.5 (44): Learned top-down expectations run from layers 2/3 to 4/6 (Sequence Retrieval Learning, Appendix eq. 8). They reactivate stored item order and bias the working memory toward a longer primacy gradient. The text relates this to the transient and immediate memory spans of Section 2.6.
- 4.1.6 (44): In a higher area, list chunks serve as items and form chunks of chunks (Figure 11b). A masking field there covers a longer temporal context.
- 4.1.7 (45): The authors propose a homology between V1 and prefrontal laminar circuits. The cited V1 work is Grossberg and Seitz (2003), Grossberg and Williamson (2001), Kayser and Miller (2002), Olson and Grossberg (1998), Cao and Grossberg (2005), Grossberg and Raizada (2000), Grossberg and Swamanathan (2004, as printed), Grossberg and Yazdanbakhsh (2005) and Raizada and Grossberg (2003). The laminar framework is Felleman and Van Essen (1991) and Barbas and colleagues. The authors call the predictions beyond known neurophysiology.
- 4.1.8 (45): Volition is predicted to act by inhibiting layer-4 inhibitory interneurons. The same volitional mechanism, under tonic hyperactivity, is said to produce hallucination-like states (Grossberg 2000a, 1999a, 2003a). The text says more experiments are needed on the nonspecific gain source.
- 4.2 and 4.2.1 (47): Each cognitive item Y_i is assumed to drive one motor item F_i. The learning of motor plans is not modeled. Read-out from cognitive to motor working memory is gated off by the GO signal G through a term (1 - f4(G)). Recall of a stored list can restart mid-performance, even without LTM recall. The text says this gating also prevents perseveration from sensory feedback.
- 4.2.2 (49): A rehearsal wave R reads the motor gradient into a plan-selection layer S, a shunting winner-take-all network (Grossberg 1973, 1980, 1988). The first S_i to reach threshold .5 is selected. It self-inhibits its input F_i. The FEF choice mechanism is cited to Hanes and Schall (1996).
- 4.3.1 to 4.3.3 (49-50): The VITE generator has a target vector T_i, a present-position vector P_i, and a difference vector D_i = T_i - P_i (Appendix eq. 15 to 17). P_i integrates the product of D_i and the GO signal. The authors claim the three S's (synergy, synchrony, speed) and bell-shaped velocity profiles follow (Bullock and Grossberg 1988a). Neurophysiological correlates are cited in M1, parietal area 5, and GPi (Horak and Anderson 1984a, 1984b; Bullock, Cisek and Grossberg 1998; Brown, Bullock and Grossberg 1999, 2004).
- 4.4.1 (50): One volitional signal V_m drives the rehearsal wave R and the GO signal G together. The authors predict that a basal ganglia source projects to dorsolateral PFC as R and to area 4 as G. Larger V_m increases both the read-out rate and the movement rate.
- 4.4.2 (51): Distance-to-target and velocity cues cannot time anticipatory selection, the authors argue, because velocity is near zero only at the ends of a movement. They cite Lashley (1951) on sequence degeneration.
- 4.4.3 (52): Fast cells A and slow cells B time-average outflow velocity. B excites R and A inhibits it. B minus A is negative at movement onset and positive near completion, so it opens the rehearsal gate before the current movement ends. Figure 16a is monkey kinematic data (Averbeck et al. 2003a). Time-to-contact models (Bullock et al. 1999; Dessing et al. 2004, 2005; Jacobs and Bullock 1998; Lee 1976) are set aside, with LIST PARSE agnostic about them.
- 5 and 5.1 (53-54): Each data set is simulated by the rate-limiting process alone. Serial recall runs with no rehearsal. Noise variance and b, e, F are grid-fit to Henson et al. (1996, Experiment 1, Figure 6); the output threshold (.165) is fit to Tan and Ward (2000, Experiment 1 fast, Figure 8). Those values are then fixed for ISR, delayed serial recall and IFR (Figures 6 to 9). Order errors come from Gaussian noise added once to Y_i, 5 units after the recall cue. Each run chooses the largest item, compares it to the threshold, and zeroes it, over 100,000 trials.
- 5.2 (54, begins): Modality recency is attributed to a transient sensory store (Page and Norris 1998; Crowder and Morton 1968; Watkins and Watkins 1980, who report that such a store may persist beyond four seconds). The suffix effect is Crowder (1978). The section is cut off at the page end.

## Architecture and mechanisms

- Cognitive working memory: X_i (layer 4) and Y_i (layer 6) form a shunting loop with competition in layer 4 and leaky integration in layer 6 (4.1.2). Gain F is inhibited by V_c through layer-4 interneurons (4.1.3, 4.1.8).
- List chunks C_k: a layer 2/3 masking field with contrast enhancement and winner-take-all learning through an adaptive filter from X_i (4.1.4). Top-down expectations run from C to 2/3-to-4/6 (4.1.5). Higher-order chunks sit in a higher area (4.1.6, Figure 11b).
- Motor working memory: F_i (plan storage, self-normalizing), S_i (winner-take-all selection, threshold .5, self-inhibition), R (rehearsal wave), G (GO signal) (4.2).
- Trajectory generator: T_i, P_i, D_i, and G (4.3). Fast (A) and slow (B) velocity cells drive R (4.4.3).

## Equations

No numbered or displayed equations appear on these pages. The Appendix equations are cited only by number: eq. 2 and 3 (cognitive loop), 5 (list chunks), 6 (list-category learning), 8 (sequence retrieval), 9 (motor read-out), 10, 14 (selection), 15 to 17 (VITE), 18 (GO signal G, which V_m drives; cited with 17 at PDF 51), 19 to 21 (rehearsal). The inline model terms, transcribed from the page images, are these:
- F_i read-out gate: (1 - f4(G)), PDF 47
- F_i self-inhibition: 100 [S_i - .5]+, PDF 49
- Integration term (1 + G) in motor working memory, eq. 10, and [R]+ in selection, eq. 14, PDF 51
- Movement term [D_i]+ G, eq. 17, PDF 50

Equation table rows: 0.

## Parameters

1. Item input magnitude 0.1 (PDF 38; I_i, all inputs)
2. Item input duration 1 simulation unit (PDF 38)
3. One simulation unit = 100 ms experimental time (PDF 38)
4. Inter-onset interval 5 units (Figures 12, 13, 15; PDF 40, 43, 48)
5. Gaussian noise variance 0.015, added to Y_i (PDF 53; Figures 6, 7, 8)
6. Noise applied 5 units after the recall cue (PDF 54)
7. Output threshold 0.165, for omissions and item errors (PDF 53)
8. Plan-selection threshold 0.5 on S_i (PDF 49)
9. Self-inhibition gain 100 in F_i (PDF 49)
10. Rehearsal threshold zero, "above a zero threshold level" (Figure 14 caption, PDF 47)
11. Three free parameters fit to one task (Figure 7); not named on these pages (PDF 41)
12. 100,000 noise-addition trials per simulation (PDF 54)

Parameters b, e and F (Appendix eq. 2 and 3) are fit by grid search. Their values are in Table 3, Section 5.7, which is not in this segment. The list lengths used are 6 items (Figures 12a, 13, 15), 20 items (Figure 12c) and a sub-span of 6 (Figure 12b).

## Figures and tables

- Figure 11 (PDF 39): schematic. (a) Two columns of the cognitive working memory circuit. (b) A two-level hierarchy with chunks of chunks.
- Figure 12 (PDF 40; caption PDF 41): simulation. (a) Primacy gradient for six inputs at IOI 5, with X and Y traces. (b) Final Y bars for the sub-span list. (c) Bowed gradient for a 20-item list at IOI 5.
- Figure 13 (PDF 43): simulation. Layer 2/3 list-chunk traces for a six-item list at IOI 5, for chunks connected to the first 1 to 6 items. Panel (g) shows the inputs.
- Figure 14 (PDF 46; caption PDF 47): schematic of motor working memory (a), the trajectory generator (b), and rehearsal control (c).
- Figure 15 (PDF 48; caption PDF 49): simulation of a six-item list at IOI 5. Panel (a) shows motor working memory, (b) the VITE generator, (c) rehearsal control.
- Figure 16 (PDF 52): (a) monkey velocity and acceleration data from a triangle copying task, adapted from Averbeck et al. (2003a). (b) Velocity and acceleration estimates derived from VITE outflow. No inputs or parameters are given for (b).
- Table 1 and Table 2 are not on these pages.

## Simulations

1. Serial recall, Figures 6 to 8 (PDF 53-54): no rehearsal. Noise and threshold as in Parameters 5 to 7 and 12. Results are shown in figures outside this segment.
2. Figure 12: reports a primacy gradient Y1 > Y2 > ... > Y6 for a sub-span list, and a bowed gradient with extended recency for 20 items.
3. Figure 13: reports partial priming of chunks by subsequences, sequence selectivity, and long-list potency. A chunk for the full list suppresses shorter chunks when it becomes active.
4. Figure 15: the motor gradient is read out one item at a time by R. Each item is selected at threshold .5 and self-inhibits. The difference signal D and the A and B velocity estimates show bell-shaped pulses; P rises to each target. B minus A gates the next selection.

Figure 16b is a model-derived estimate and is not counted as a simulation.

## Claims, predictions, limits

Claims by the authors on these pages:
- The list chunks are built on a masking field (4.1.4), and the working memory feeding them stores primacy gradients (4.1.2). Top-down expectations help stabilize the bottom-up learning of chunks (4.1.5).
- The same laminar circuit design is proposed for visual cortex and prefrontal cortex (4.1.7).
- Volition controls storage through layer-4 inhibitory interneurons, a predicted site (4.1.8).
- B minus A can control seamless performance at variable speed without a time-to-contact computation (4.4.3).

Limits stated by the authors:
- Order errors are modeled as noise added once, at one time point, for computational reasons (5.1).
- Item errors are a tiny fraction of span-list errors (5.1).
- Motor plan learning is not modeled (4.2.1).
- Time-to-contact computation is not decided (4.4.3).
- Some predictions go beyond known neurophysiology (4.1.7).

## Relations

Works the text says it builds on or contrasts with, as printed:
- Grossberg (1978a) for the masking field of list chunks (4.1.4).
- VITE: Bullock and Grossberg (1988a) and later developments.
- Masking fields: Grossberg (1978a), Cohen and Grossberg (1986, 1987), Grossberg and Myers (2000).
- Time-to-contact models: Bullock et al. (1999), Dessing et al. (2004, 2005), Jacobs and Bullock (1998), Lee (1976). Contrasted; LIST PARSE stays agnostic.
- Serial recall fits: Henson et al. (1996), Tan and Ward (2000). Protocol constraints: Cowan (1999), Murdock (1961).
- Modality: Page and Norris (1998), Crowder and Morton (1968), Crowder (1978), Watkins and Watkins (1980).

## Forward and backward references

- Appendix equations 2 to 21 are cited throughout. They are not in this segment; the Appendix is later in the full document.
- Figures 1, 2, 3, 4 and 10, and Sections 2.1, 2.4, 2.6 and 3, are earlier. Figure 2 is the circuit diagram that defines X_i, Y_i, C_j and F. Figure 10 appears in Section 3, earlier in full_text.
- Figures 6 to 9 are earlier in full_text, in Section 3.
- Section 5.7 and Table 3 are later. The fixed parameters from 5.1 are said to carry over to ISR, delayed serial recall and IFR simulations (Figures 6 to 9).
- Later parts depend on this segment's rehearsal-selection assumption (4.1.2) and on the VITE rehearsal timing (4.4.3). The text does not say which later results rest on them.

## Page log

- page_view: p. 37 (printed 35): text, cell properties, end of Section 3
- page_view: p. 38 (36): text, Section 4 intro, 4.1 and 4.1.1
- page_view: p. 39 (37): Figure 11, schematic
- page_view: p. 40 (38): Figure 11 caption end; Figure 12 simulation plots
- page_view: p. 41 (39): Figure 12 caption; text 4.1.2, 4.1.3 start
- page_view: p. 42 (40): text 4.1.3 end, 4.1.4
- page_view: p. 43 (41): Figure 13 simulation plots, caption, properties
- page_view: p. 44 (42): text 4.1.5, 4.1.6; Figure 14 schematic appears on p. 46
- page_view: p. 45 (43): text 4.1.7, 4.1.8
- page_view: p. 46 (44): Figure 14 schematic (a)(b)(c)
- page_view: p. 47 (45): Figure 14 caption; 4.2, 4.2.1
- page_view: p. 48 (46): Figure 15 simulation plots and caption
- page_view: p. 49 (47): Figure 15 caption end; 4.2.2, 4.3, 4.3.1 start
- page_view: p. 50 (48): text 4.3.1 end, 4.3.2, 4.3.3, 4.4, 4.4.1
- page_view: p. 51 (49): text 4.4.1 end, 4.4.2
- page_view: p. 52 (50): Figure 16 (a)(b); 4.4.3 start
- page_view: p. 53 (51): text 4.4.3 end, 5, 5.1
- page_view: p. 54 (52): text 5.1 end, 5.2 start

## Segment check

Counted: displayed or numbered equations on PDF 37 to 54, from the text layer and page images of PDF 47, 49, 51 (printed 45, 47, 49). None found; the Appendix equations sit on PDF 97 to 103, outside this segment. Inline model terms checked: (1 - f4(G)) on PDF 47; 100[S_i - .5]+ on PDF 49; (1 + G) and [R]+ on PDF 51; [D_i]+ G on PDF 50 (text layer, p. 47 of print). Figures and tables: Figures 11 to 16 and their captions, Table 1 and 2 absent. Printed headings: all listed in Scope, all at the stated PDF pages. Page log: a line for every page from 37 to 54, so no page was missing.

Checked against the page image or the text layer, about 10 items (short of the 15 asked for; the segment has no equation rows to check): inline terms (4 above); noise variance .015 and output threshold .165 (PDF 53, printed 51); b, e, F grid-fit to Henson et al. (PDF 53); 100,000 noise trials (PDF 53); Figure 14 caption, R above a zero threshold and the B minus A modulation (PDF 47); Figure 16 caption, "A - B" and the Averbeck et al. 2003a attribution (PDF 52); VITE target and difference vectors and the GO multiplier (PDF 49 to 50, text layer); selection threshold .5 (PDF 49); 4.4.3 rehearsal timing, B minus A negative at onset and positive near completion (PDF 53, page image).

Added: nothing. No equation row exists to add, and no heading, parameter or figure was missing.

Corrected, old to new: Architecture, cognitive working memory: "X_i (layer 4) and Y_i (layers 5/6)" to "X_i (layer 4) and Y_i (layer 6), per 4.1.2 (PDF 41); the Figure 12 caption says 5/6". The page image of PDF 41 was not re-rendered in this pass, so this rests on the text layer.

No other change. The Scope, Parameters, Simulations and Claims sections agree with the page images checked.
