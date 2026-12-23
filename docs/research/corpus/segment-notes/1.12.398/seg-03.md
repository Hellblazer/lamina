# Grossberg & Pearson (2008/2006) LIST PARSE, segment 3 of 6: PDF pp. 35 to 51

Tumbler 1.12.398. Printed folios are PDF page minus 1 (PDF 35 = printed 34). Page images were viewed for PDF 39, 42, 46, 47, 48, 49 and 51 on the verification pass (170 dpi); PDF 38 and 45 come from the earlier pass and were not re-checked; the other pages were read through the text layer (segment_text).

## Scope

PDF pp. 35 to 51 (printed 34 to 50). The segment opens inside the discussion of Averbeck et al. (2002) cell populations (Figure 10 caption, the four phases of the copying curves, Mushiake et al. 2006), continues with a list of single-cell selectivity types, and then covers Section 4, the LIST PARSE model: the cognitive working memory (layers 4 and 6, list chunks in layers 2/3, top-down learning, chunks of chunks, the homology argument, the volitional gain prediction), the motor working memory (plan storage, plan selection, rehearsal), the VITE trajectory generator, and the variable-rate volitional controller with acceleration and deceleration estimates. Section 4 states the model's logic in prose and sends the equations to the Appendix. The simulations of Figures 12, 13, 15 and 16 are shown here; Figure 10b's simulation sits on PDF 34, in the previous segment.

Headings as printed (printed folio): continuation of the section that carries the Averbeck discussion, heading not on these pages (35, 34); 4 LIST PARSE model (36); 4.1 Cognitive Working Memory (36); 4.1.1 Unitized Category Inputs to Layers 4 and 6 (36); 4.1.2 Working Memory in Layers 6 and 4: Self-normalizing Competition Causes Primacy and Bowed Gradients (39); 4.1.3 Volitional Control of Working Memory Storage by Basal Ganglia (39); 4.1.4 Learned Bottom-Up Grouping of Item Sequences by List Chunks in Layers 2/3 (40); 4.1.5 Top-Down Learning from List Chunks to Working Memory Items (42); 4.1.6 Higher-Order Cognitive Invariants: Chunks of Chunks (42); 4.1.7 Homologous Laminar Cortical Circuits for Spatial and Temporal Processing? (43); 4.1.8 Homologous Working Memory Storage and Visual Imagery and Fantasy? (43); 4.2 Motor Working Memory (45); 4.2.1 Volitional Gating Between Cognitive and Motor Working Memory (45); 4.2.2 Sequential Rehearsal of Motor Plans (47); 4.3 Trajectory Generator (47); 4.3.1 VITE Model of Motor Trajectory Control (47); 4.3.2 Synergy, Synchrony, and Speed (48); 4.3.3 Neurophysiological Data (48); 4.4 Variable-Rate Volitional Control of Sequential Actions (48); 4.4.1 Coordinating Variable-Rate Rehearsal and Performance (48); 4.4.2 Anticipatory Selection of Actions: Distance and Speed Commands Are Not Enough (49); 4.4.3 Acceleration/Deceleration Estimates Influence Rehearsal Timing (50, continuing onto PDF 52).

## Content by section

Continuation of the Averbeck discussion (PDF 35 to 36; printed 34 to 35). Figure 10a (Averbeck et al. 2002) plots relative strength of representation against time for four produced shapes, in 25 ms bins, with segments normalised in length. The authors read four phases: a primacy gradient set before movement (about -500 to 400 ms); contrast enhancement of the first item before its performance (about 100 to 400 ms); inhibition of the performed item with the next becoming most active (about 400 ms to near completion); and a possible re-establishment of the gradient just prior to task completion. Figure 10b's model panels show the same pattern in the motor plan field F. Mushiake et al. (2006) reproduced the parallel-planning properties in lateral prefrontal cortex, with one exception (over-representation of the final item in the preparatory period). Their dorsolateral activity tracked on-screen cursor movement, not arm movement, and primary motor cortex did not show parallel planning in the preparatory period. The authors then list cell properties the wider architecture (Section 6, not here) is meant to accommodate: rank order (ordinal position), conjunctive coding of item and position, sequence context, pair-dependent ordering, selectivity to repetition and to abstract sequence category, and cells tuned to input, response, goal, reward or error. Most of the cited studies used two- or three-item sequences, where these properties cannot be separated (PDF 36, printed 35). They note that the population-decoding measures used by Averbeck et al. and Mushiake et al. avoid single-cell complexity (PDF 36).

Section 4 and 4.1 (PDF 37; printed 36). LIST PARSE is laid out as a functional account of the phonological loop (BA22/IPL, cognitive working memory in ventrolateral PFC, motor working memory in dorsolateral PFC, premotor cortex and insula) and of the visuospatial sketchpad (principal sulcus in monkey, motor working memory in dorsolateral PFC and SEF, FEF). Volitional executive control of gain and gating is attached to both. Item inputs are unitized categories, delivered as pulses of magnitude .1 and duration one time unit, to both layer 4 and layer 6, with the same fixed duration and magnitude so that order is coded without bias.

Section 4.1.2 (PDF 40; printed 39). The layer 4 to layer 6 loop is a recurrent on-centre off-surround network with shunting dynamics. Layer 4 normalises activity across the network; layer 6 has no competition and so acts as a leaky integrator of layer 4. Early items integrate longest, so a primacy gradient is read from layer 6 for short lists. For longer lists, layer 4 activity falls as more cells share the total activation, layer 6 falls with it, and at about span length a recency gradient starts; the same normalisation then gives an extended recency gradient for long lists. The authors say that this circuit, with three free parameters fitted to one task (Figure 7; Henson et al. 1996 is cited elsewhere in the paper, not on these pages), plus noise and threshold, simulates all serial and free recall data in Figures 6 to 9 with extra assumptions about selection during rehearsal.

Section 4.1.3 (PDF 40 to 41; printed 39 to 40). The strength of competition is set by the inhibitory gain F, which the volitional signal Vc inhibits. Large F makes storage hard. Small Vc gives poor activation; medium Vc lets a few items become active and gives an early onset of recency and a reduced ISR span; strong Vc with weak competition allows many items and a primacy gradient. Basal ganglia are named as one possible source of the gain, with Brown, Bullock and Grossberg (2004) as the detailed gating model.

Section 4.1.4 (PDF 41; printed 40). List chunks in layer 2/3 learn bottom-up from the layer 4 stored items through an adaptive filter (Appendix eq. 6). Chunk cells form a recurrent on-centre off-surround masking field; larger cells mask smaller ones more than the reverse. Cited: Grossberg 1978a; Cohen and Grossberg 1986, 1987; Grossberg and Myers 2000; Nigrin 1993; Page 1994.

Section 4.1.5 (PDF 42 to 43; printed 41 to 42). Figure 13 properties of the masking field: priming (partial activation for a subset of a learned list), sequence selectivity (strong activation for the preferred sequence, which suppresses shorter chunks), and long-list potency (an active chunk is suppressed when a longer chunk is fully activated, giving a resonant transfer from shorter to longer chunks; Grossberg and Myers 2000). The MYSELF example recalls Section 2.4 (PDF 43, printed 42). Top-down learning from chunks to layers 4 and 6 (learned expectation pathways, Appendix eq. 8) stabilises chunk learning in the ART sense (Carpenter and Grossberg 1991; Grossberg 1980, 2003a), lets a chunk read its item pattern back to working memory, and can bias storage toward a longer primacy gradient, which the authors use to explain primacy with increasing delay (Knoedler et al. 1997). They distinguish the transient memory span (TMS, no LTM read-out) from the immediate memory span (IMS, with read-out), as set out in Section 2.6.

Section 4.1.6 (PDF 43; printed 42 to 43). Higher-level chunks, whose items are lower-level chunks (Figure 11b), reset more slowly and code longer temporal contexts. This is presented as a prediction and not simulated.

Section 4.1.7 (PDF 44; printed 43). Predicted roles for the lower and upper layers of ventrolateral PFC and the principal sulcus depths go beyond known neurophysiology, the authors say. The argument is that the temporal working memory is a variant of visual-cortex circuits: granular six-layered cortex with layer IV (Barbas and Pandya 1989; Barbas and Rempel-Clower 1997; Calloway 1998); recurrent layer 4/6 on-centre off-surround in V1 for ocular dominance and orientation maps (Grossberg and Seitz 2003; Grossberg and Williamson 2001; Kayser and Miller 2002; Olson and Grossberg 1998); depth-selective complex cells from layers 6/4 to 2/3 (Hubel and Wiesel 1968 and others); V2 groupings that may be read as higher-order list chunks of V1 (Cao and Grossberg 2005; Grossberg and Raizada 2000; Grossberg and Swamanathan 2004; Grossberg and Yazdanbakhsh 2005; Raizada and Grossberg 2003). The Felleman and Van Essen (1991) feedforward and feedback laminar pattern is invoked.

Section 4.1.8 (PDF 44 to 45; printed 43 to 44). Vc inhibits the inhibitory interneurons of the working memory; when volition is off, inhibition overwhelms excitation and stored activity is reset. The predicted site of this volitional inhibition is the inhibitory interneurons within layer 4, which the authors say is consistent with an earlier prediction for visual cortex. In visual cortex, top-down expectation is a modulatory on-centre off-surround on layer 4 (Grossberg 1999a, 2003a); when gain is raised, the same network drives suprathreshold activity, which the authors propose gives visual imagery and fantasy (Grossberg 2000a). Tonic hyperactivity of the gain source would produce hallucinations with schizophrenic properties. The text says the balance of excitation and inhibition could also be set by other mechanisms, which need experiments, with the gain source anticipated in the basal ganglia.

Section 4.2.1 (PDF 46; printed 45). Each cognitive item Yi is assumed to activate a corresponding motor plan Fi; the learning of that mapping is not modelled. Read-out is gated off by the GO signal G (term 1 - f4(G) in Appendix eq. 9), which also prevents perseveration: performance feedback reaches cognitive working memory without reinstating the performed item. Rehearsal can restart mid-performance without LTM recall, because motor reset does not reset cognitive storage.

Section 4.2.2 (PDF 48; printed 47). A nonspecific rehearsal wave R reads the motor plan gradient into a plan selection layer S, a recurrent on-centre off-surround winner-take-all network (Grossberg 1973, 1980, 1988). The first Si to reach threshold .5 is selected; Si self-inhibits its source Fi (gain 100 on [Si - .5]+). Hanes and Schall (1996) are cited for the same selection rule in FEF.

Section 4.3 (PDF 48 to 49; printed 47 to 48). VITE, a variant of Bullock and Grossberg (1988a, 1991) and Cisek, Grossberg and Bullock (1998). The target position vector Ti (set by Si) is compared with the present position Pi; the difference Di drives Pi through the product [Di]+ G. Because read-out of a new target does not need the GO signal, a target can prime the difference before movement starts. The PPV approaches the TPV for any positive GO. Section 4.3.2 names the Three S's (synergy, synchrony, speed; Bullock and Grossberg 1988a), and the bell-shaped velocity profile that this produces. Section 4.3.3 cites neurophysiology for TPV, PPV and DV in area 4 and parietal area 5 (Bullock, Cisek and Grossberg 1998), GO-like signals in GPi and the ansa lenticularis (Horak and Anderson 1984a,b), and basal ganglia gating models (Brown, Bullock and Grossberg 1999, 2004), with Alexander and Crutcher (1990a,b), Alexander, Crutcher and DeLong (1990), Alexander, DeLong and Strick (1986), Hikosaka and Wurtz (1989), and Redgrave, Prescott and Gurney (1999) as data.

Section 4.4.1 (PDF 49; printed 48 to 49). Volition is nonspecific. The same signal Vm drives the rehearsal wave R and the GO signal G, which makes the rehearsal rate and the performance rate match. The text predicts that a basal ganglia Vm signal projects in parallel as R to dorsolateral PFC and as G to area 4 (Bullock, Cisek and Grossberg 1998). Larger Vm raises G, which speeds integration in motor working memory (term (1 + G)), speeds selection (term [R]+), and speeds performance (term G in the trajectory generator).

Section 4.4.2 (PDF 50; printed 49). Anticipatory selection is needed, because Lashley's (1951) argument against disjointed movements requires it. Distance to target cannot separate movement speed from size. The bell-shaped velocity (DV)(GO) is near zero at the start and end of each movement and so cannot serve as the trigger for the next movement in a smooth sequence.

Section 4.4.3 (PDF 51; printed 50, continuing to PDF 52). Acceleration (positive early, negative late) can be estimated without explicit computation. The (DV)(GO) stage feeds three populations that time-average outflow at different rates; the PPV stage has the smallest decay and acts as the integrator. Fast cells A average quickly (activity A, Appendix eq. 20) and slow cells B average slowly (activity B, text continues on PDF 52). Their difference B - A modulates the rehearsal wave R (Figure 14c caption), so rehearsal timing follows deceleration. Figure 16 is the monkey kinematics (Averbeck et al. 2003a) against the model's B and A - B.

## Architecture and mechanisms

Cognitive working memory (PDF 37 to 41, Figures 11 and 2): item inputs Ii to layer 4 (Xi) and layer 6 (Yi); layer 4 shunting on-centre off-surround feedback from layer 6 and the volitional gain F; layer 6 leaky integrators fed by layer 4 (weight b) and by chunk feedback through learned weights M; positive feedback between 4 and 6 stores the gradient. Layer 2/3 list chunks (Cj) are a masking field with learned adaptive-filter input from layer 4 and learned top-down expectation to layer 6. Chunk cells of larger size have more inputs (J). Higher-order chunks (PDF 43) are a prediction.

Volition (PDF 41, 44 to 45): Vc inhibits the inhibitory interneurons of layer 4 (predicted site); one possible source of F is the basal ganglia.

Motor working memory (PDF 46, 48; Figure 14a): plan storage Fi (self-normalising, gated by G), plan selection Si (WTA, threshold .5), inhibition of return by Si on Fi, rehearsal wave R.

Trajectory generator (PDF 48 to 49; Figure 14b): VITE with target Ti, difference Di, present position Pi, outflow [Di]+ G.

Rate controller (PDF 49 to 52; Figure 14c): fast and slow time averages A and B of outflow; rehearsal R gated by Vm, B and A.

Mechanisms named on these pages: shunting on-centre off-surround; self-normalisation; leaky integration; primacy and recency gradients; masking field with priming, sequence selectivity and long-list potency; learned adaptive filters (layer 4 to 2/3) and learned top-down expectations (2/3 to 4/6); ART top-down expectation; volitional gain control; winner-take-all selection with self-inhibition; rehearsal wave; VITE with GO-gated difference; anticipatory timing from time-averaged velocity; modulatory on-centre; Three S's.

## Equations

No numbered or displayed equation appears on PDF 35 to 51, so the equation table has no rows. The text cites Appendix equations inside sentences: (2), (3), (5), (6), (8), (9), (10), (14), (15) to (18), (19) to (21). The inline fragments as printed, each in running prose:

- (1 - f4(G)), read-out gate in Appendix eq. (9), PDF 46.
- 100[Si - .5]+, self-inhibition in Appendix eq. (9), PDF 48.
- [Di]+ G, outflow in Appendix eq. (17), PDF 49.
- (1 + G), integration term, cited as Appendix eq. (10), PDF 50.
- [R]+, selection term, cited as Appendix eq. (14), PDF 50.
- Ti (eq. 15), Di (eq. 16), Pi (eq. 17) cited as "Pi in Appendix 1 equation (17)" (typo as printed), PDF 48.
- R cited as Appendix eqs. (21) and (14), PDF 48.
- A, eq. (20), PDF 51; B continues on PDF 52.

Note for the appendix pass: the section text puts (1 + G) in eq. (10); the existing note's equation table puts it in eq. (9). The appendix is outside this segment and was not checked here.

## Parameters

Constants with values on these pages:

1. Simulation time unit = 100 ms (PDF 37, Section 4.1.1).
2. Item input magnitude .1 (PDF 37).
3. Item input duration 1 time unit (PDF 37).
4. Inter-onset interval 5 time units (500 ms) for the simulations of Figures 12, 13 and 15 (PDF 40, 42, 47).
5. List length 6 for Figures 12a, 12b, 13 and 15 (PDF 40, 42, 47).
6. List length 20 (super-span) for Figure 12c (PDF 40).
7. Read-out of Y 5 time units after the last IOI for the sub-span 6-item list, Figure 12b (PDF 40).
8. Simulation window 35 to 70 for Figure 15 (PDF 47).
9. Plan selection threshold .5, text and Figure 15a line (PDF 48, 47).
10. Self-inhibition gain 100 on [Si - .5]+ (PDF 48, Appendix eq. 9).
11. Rehearsal signal R active above a zero threshold (PDF 46, Figure 14 caption).
12. Averbeck phase windows: -500 to 400 ms (primacy); about 100 to 400 ms (contrast); about 400 ms to near completion (inhibition of return) (PDF 35).
13. Figure 10a time bin 25 ms (PDF 35, caption).
14. Figure 16 time axes -1000 to 1500 ms (a) and -500 to 1500 ms (b) from the recall cue (PDF 51).

Unvalued on these pages: the VITE rate, the GO rate, and the time-average decay rates are given only qualitatively; the Appendix values are outside this segment.

## Figures and tables

- Figure 10 caption (PDF 35; image PDF 34, previous segment): Averbeck et al. (2002) strength of representation for four shapes, and LIST PARSE motor plan activity for 3, 4 and 5 items. Data and simulation.
- Figure 11 (PDF 38; caption continues to PDF 39): (a) two columns of cognitive working memory with list chunks, layers 4 and 6, and Vc; (b) four item columns converging on one unitized chunk. Schematic.
- Figure 12 (image PDF 39, caption PDF 40): (a) X and Y traces for a 6-item list at IOI 5, primacy gradient; (b) Y 5 units after the last IOI, six bars falling from about .39 to about .27; (c) Y for 20 items, U-shaped, minimum about .15 near items 9 to 11, about .19 at item 20. Simulation.
- Figure 13 (PDF 42): list chunk activity for subsequences of 1 to 6 items (panels a to f), and the input (panel g); panels 1 to 5 carry the 10^-7 scale. Simulation.
- Figure 14 (image PDF 45, caption PDF 46): (a) motor plan storage and selection columns; (b) VITE target, difference and present position with GO; (c) rehearsal control with A, B and Vm. Schematic.
- Figure 15 (PDF 47; caption continues to PDF 48): six-item list at IOI 5, time 35 to 70. (a) S, F, Q and G; (b) T, D and P; (c) R, B - A, B, A and V. Simulation. Selection peaks in S fall near 38, 42, 46, 51, 55 and 59 in the plot.
- Figure 16 (PDF 51): (a) monkey velocity and acceleration for a triangle from Averbeck et al. (2003a), segments 1 to 3; (b) model velocity B and acceleration A - B. Data and simulation, shown side by side without a fit statistic.

## Simulations

1. Figure 12a: 6-item list, IOI 5 units, cognitive working memory, X and Y against time 0 to 70. Reports the primacy gradient (item 1 highest in Y).
2. Figure 12b: same list, Y read 5 units after the last IOI, sub-span list. Reports six decreasing bars.
3. Figure 12c: 20-item super-span list, IOI 5. Reports the bowed gradient with extended recency.
4. Figure 13: layer 2/3 chunks wired to the first 1 to 6 items, 6-item list, IOI 5. Each k-item chunk peaks near the time of the k-th input (chunk a peaks 0 to 5, chunk e 20 to 25, chunk f from 25).
5. Figure 15: motor working memory with a 6-item list, IOI 5, time 35 to 70. Reports six winner-take-all selections, one per rehearsal wave, with G rising from about 35 to 1 near 40 and V at 1 from about 35.
6. Figure 16b: model velocity (B) and acceleration (A - B) from outflow signals, compared with monkey kinematics (Figure 16a). Reported qualitatively as phase-shifted velocity and acceleration peaks at about 300, 700 and 1100 ms.

Figure 10b (IOI and simulation protocol for 3, 4 and 5 items, F_i held at zero until the 25th unit) is on PDF 34, in the previous segment.

## Claims, predictions, limits

Claims on these pages: layer 6 integration with layer 4 normalisation produces primacy for short and recency for long lists (PDF 40); medium volition gives early recency and a reduced span (PDF 41); the masking field is a learned list-chunk code with priming, sequence selectivity and long-list potency (PDF 41 to 42); distinct rehearsal and GO pathways are coordinated by one volitional signal (PDF 49); the authors propose that anticipatory timing from time-averaged velocity covers the cases where velocity or distance alone does not (PDF 51 to 52); no simulated fit is shown on these pages.

Predictions named in the text: the volitional inhibition site in layer 4 interneurons (PDF 44); basal ganglia as the source of gain and of Vm (PDF 41, 49); visual imagery and fantasy, and schizophrenic-like hallucinations with tonic gain hyperactivity (PDF 45); higher-order chunks reset more slowly (PDF 43); the roles of ventrolateral PFC layers and principal sulcus depths (PDF 44, "go beyond known neurophysiological data"); the Figure 13 chunk cells (not a prediction, a simulation). Claims on the Averbeck and Mushiake data (PDF 35) are stated as support for Item and Order working memory.

Limits stated by the authors: learning of the cognitive-to-motor item mapping is not modelled (PDF 46); higher-order chunks are presented conditionally ("if such a higher-level list chunk network is a masking field", PDF 43), with no simulation on these pages; the architecture of Section 6 is "qualitative" and "will be quantitatively described in subsequent articles" (PDF 35); the cell properties (rank order, conjunctive coding and the rest) are said to be accommodated by the Section 6 architecture, which is not simulated here (PDF 36); Figures 15 and 16 are simulation and data panels, and no fit statistic is reported on these pages. The text says movement trajectory generators "do not seem to explicitly compute accelerations and decelerations" (PDF 51), a hedged claim with no measurement cited on these pages.

## Relations

Builds on, as cited: Grossberg 1973, 1980, 1988 (WTA and shunting); Grossberg 1978a and Cohen and Grossberg 1986, 1987 with Grossberg and Myers 2000 and Nigrin 1993 and Page 1994 (masking field); Carpenter and Grossberg 1991, Grossberg 1980, 2003a (ART, top-down expectation); Bullock and Grossberg 1988a, 1991 with Bullock, Cisek and Grossberg 1998 and Cisek, Grossberg and Bullock 1998 (VITE); Brown, Bullock and Grossberg 1999, 2004 (basal ganglia gating); Raizada and Grossberg 2003 (laminar grouping, PDF 44) and Grossberg 2003a; Grossberg 1999a, 2000a (modulatory on-centre, imagery); Averbeck et al. 2002, 2003a, 2003b and Mushiake et al. 2006 (data); Henson et al. 1996 (Figure 7 fit; not named on PDF 35 to 51, so not checked here).

Contrasted or referenced: Felleman and Van Essen 1991 (laminar feedforward and feedback pattern); Hanes and Schall 1996 (FEF selection, same rule); Lashley 1951 (chaining argument); Knoedler et al. 1997 (primacy with delay); Petrides 2005 (DLPFC monitoring); Baddeley 1986 (phonological loop; premotor theory of attention per Rizzolatti et al. 1987); Horak and Anderson 1984a,b and the Alexander, Crutcher and DeLong group of basal ganglia data.

Mechanisms named as borrowed: shunting on-centre off-surround, normalisation, WTA, ART expectation, VITE.

## Forward and backward references

Backward: the phonological loop and visuospatial sketchpad (Baddeley 1986, Figure 1 in Section 2); the item category inputs of Section 2.1 and Figure 1 (PDF 37); the priming example from Section 2.4 (PDF 43); TMS and IMS from Section 2.6 (PDF 42); inhibition of return from Section 2 (PDF 47); Figures 2 and 11a as the circuit diagram (PDF 37); Figure 7 as the fit of the three free parameters (PDF 40); Figures 6 to 9 as the simulations of serial and free recall (PDF 40); Figure 10 on PDF 34 for the Figure 10b simulation.

Forward: Appendix equations for the cognitive circuit (2), (3), (4), (5) to (8), the motor circuit (9) to (14), the VITE (15) to (18) and the rate controller (19) to (21) (cited as in the text; the Appendix pages are PDF 96 to 102, outside this segment, located by the existing note's page views and not checked on this pass). Section 5 simulations for Figures 15 and 16 are called "described in the next section and in the Appendix" (PDF 37). Section 6 is said to outline the wider architecture (PDF 35). Figure 16b is referred to below as the basis for the velocity profile (PDF 49). The text says later parts depend on the trajectory generator (4.3) for the motor simulations of Section 5.11 and 5.12, and on the rehearsal circuit (4.4) for the recall simulations of Section 5.7 to 5.10; those sections are on other segments.

Symbols used here and defined elsewhere: Ii, Xi, Yi, Cj (Appendix eqs. 2 to 5); F, Vc and the gain (Appendix eq. 2); Fi, Si, R, G (Appendix eqs. 9 to 14, 21); Ti, Di, Pi (Appendix eqs. 15 to 17); A and B (Appendix eqs. 19 to 20).

## Page log

text layer: p. 35 - Figure 10 caption and the four Averbeck phases, Mushiake et al. 2006 paragraph, Section 4 lead-in sentence on Section 6. No equations.
text layer: p. 36 - list of ordinal, conjunctive and sequence-context cell properties and the two-item and three-item confound paragraph. No equations.
text layer: p. 37 - Section 4 opening, Baddeley loop and sketchpad account, Section 4.1.1 inputs (magnitude .1, duration 1 unit, 100 ms). Values as printed.
page_view: p. 38 - Figure 11 (a) and (b) schematic, with caption. No numbers.
page_view: p. 39 - Figure 12 image: (a) X, Y and I against time 0 to 70; (b) six Y bars .39 to .27; (c) 20-item U-shape, minimum .15, end .19. Caption on p. 40. The end of the Figure 11 caption. No equations.
text layer: p. 40 - Figure 12 caption, Section 4.1.2, 4.1.3 start (Vc, F, basal ganglia). No equations.
text layer: p. 41 - Section 4.1.3 end and all of Section 4.1.4. No equations.
page_view: p. 42 - Figure 13 image (chunk activity, 10^-7 scale, six panels plus input) and masking field properties list. Caption on this page. No equations.
text layer: p. 43 - priming and long-list potency text (MYSELF example), Section 4.1.5 (outstar, ART, TMS and IMS), 4.1.6 start. No equations.
text layer: p. 44 - Section 4.1.6 end, 4.1.7 (cortical homology argument), 4.1.8 start. No equations.
page_view: p. 45 - Section 4.1.8 end (imagery, hallucinations), Figure 14 schematic (a) to (c). No numbers.
page_view: p. 46 - Figure 14 caption, 4.2 and 4.2.1 (Yi to Fi mapping, gate 1 - f4(G)). No displayed equations.
page_view: p. 47 - Figure 15 image: S with .5 threshold, F, Q, G, T, D, P, R, B - A, B, A, V against time 35 to 70. Caption on PDF 48.
page_view: p. 48 - Figure 15 caption end, 4.2.2 (WTA selection threshold .5, self-inhibition 100), 4.3 and 4.3.1 (VITE TPV, PPV, DV). Equation fragments as in Equations.
page_view: p. 49 - 4.3.1 end ([Di]+ G), 4.3.2 (Three S's), 4.3.3 (neurophysiology), 4.4 and 4.4.1 (Vm to R and G). No numbers.
text layer: p. 50 - 4.4.1 end, 4.4.2 (Lashley argument, velocity cue), no equations.
page_view: p. 51 - Figure 16 image: (a) monkey velocity and acceleration, -1000 to 1500 ms, segments 1 to 3; (b) model B and A - B, -500 to 1500 ms. Caption on the page. 4.4.3 start.

Bibliography pages: none on PDF 35 to 51. The reference list starts at PDF 77.

## Segment check

Counted on PDF 35 to 51: 0 numbered or displayed equations; 8 inline Appendix-equation fragments (all already in Equations); 0 parameter tables; 7 figures (Figure 10 caption on PDF 35, Figures 11 to 16); 21 printed headings (4, 4.1, 4.1.1 to 4.1.8, 4.2, 4.2.1, 4.2.2, 4.3, 4.3.1 to 4.3.3, 4.4, 4.4.1 to 4.4.3). All were already in the note. Nothing was added.

Checked against the page images (16 items): equation rows for the 8 inline fragments (the 100[Si - .5]+ term on the PDF 48 image; the rest against the text layer); 4 parameters (IOI 5 units, list lengths 6 and 20, self-inhibition gain 100 on [Si - .5]+, selection threshold .5); 4 figure descriptions (Figure 12 bars .39 to .27 and the U-shape; Figure 13 panel timing; Figure 15 selection peaks near 38, 42, 46, 51, 55, 59 and G and V onset; Figure 16 axis ranges). All matched.

Page log: a line for every page from 35 to 51 (17 lines). None missing.

Corrected (old to new):
- Section 4.1.5 location: "PDF 42; printed 41 to 42" to "PDF 42 to 43; printed 41 to 42".
- p. 39 log: "Section 4.1.2 text (leaky integration, recency)" to "the end of the Figure 11 caption". The 4.1.2 text starts on p. 40.
- p. 40 log: removed "4.1.4 (instar, masking field)"; 4.1.4 starts on p. 41. "4.1.2 end" to "4.1.2".
- p. 41 log: "4.1.4 end" to "all of Section 4.1.4".
- Figure 11: "caption continues there" to "caption continues to PDF 39".
- Limits: "the authors say the cell properties ... are not explained by the simulated circuit" to the text's claim that the Section 6 architecture accommodates them and is not simulated here.
- Limits: quoted "not explicitly computed" to the text's wording, "do not seem to explicitly compute accelerations and decelerations" (PDF 50).

Not verifiable from these pages, left as written: the Appendix references and the Section 5 cross-references in Forward references (other segments); the Henson et al. 1996 attribution for Figure 7 (named elsewhere in the document, not on PDF 35 to 51); the layer 6 weights b, M and J in Architecture (Appendix). The header's "read at 130 dpi for every page" is not something this pass re-checked: this pass rendered and viewed PDF 38, 39, 42, 45, 47, 48 and 51 as images, and read the other pages through the text layer, which showed no displayed equations.
