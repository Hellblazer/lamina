# 1.12.390 segment 2 of 4: PDF pp. 18-34 (printed pp. 201-217)

Source: Grossberg, "Learning to Attend, Recognize, and Predict the World", Chapter 5 (book chapter, Grossberg school). Page numbers in the prose are printed pages (printed = PDF + 183). The equation table's "PDF page" column, the figure list and the page log use PDF pages.

## Scope

PDF pp. 18-34 (printed 201-217), all body text. The segment opens mid-argument on outstar learning and the gated steepest descent law, moves through competitive learning, contrast enhancement and normalization, catastrophic forgetting, and ART's hypothesis-testing and reset cycle, covers the symbol-grounding discussion in full (pp. 216-217) and ends partway through the exemplar-versus-prototype discussion (p. 217). No bibliography occurs in these pages; the chapter text runs past p. 34 into segment 3. Within the segment the chapter argues, in prose with schematic figures and no simulations, that competitive learning is stable only under sparse input conditions while match learning gives stable categories for arbitrary event sequences, that top-down learned expectations plus a nonspecific arousal reset let the network search for new categories without catastrophic forgetting, and that resonance between feature level F1 and category level F2 is the bound state that carries conscious recognition.

## Section headings and pages

Major headings (printed page in brackets, PDF page where the heading occurs):
- Competitive decisions: Contrast enhancement and normalization during category learning [202; PDF 19]
- Gated steepest descent combines Hebbian and anti-Hebbian learning [204; PDF 21]
- Competitive learning and self-organizing maps: On the road to adaptive resonance [204; PDF 21]
- How does ART stabilize learning? [205; PDF 22]
- How do we learn anything new? Match learning requires mismatch reset and search [206; PDF 23]
- ART cycle of hypothesis testing and category learning [206; PDF 23]
- Sufficient Reason and novelty-sensitive nonspecific arousal: Novel events are arousing! [208; PDF 25]
- Complementary attentional and orienting systems [208; PDF 25]
- Medium-term memory: Habituative transmitter gates in nonstationary hypothesis testing [209; PDF 26]
- How self-normalizing total activity enables search [210; PDF 27]
- Category networks are gated dipole fields: Probabilistic hypothesis testing and prediction [210; PDF 27]
- Feature-category resonances and complementary PN and N200 event-related potentials [210; PDF 27]
- A thought experiment that leads to ART [212; PDF 29]
- Resonance of distributed features and compressed categories solves symbol grounding [216-217; PDF 33-34]
- How is the generality of knowledge controlled? Exemplars vs. prototypes [217; PDF 34]

Run-in subsections (same pages as their parent, except as noted): Joining competitive choice to instar learning (201); Nice properties of competitive learning in sparse environments (204); Hypothesis testing using top-down learned expectations (205); How do initial expectations match every possible learned pattern (206); Symbols cannot detect errors (212); Why learning of top-down expectations is necessary (213); Complementary information is computed at distributed and symbolic levels (213); Nonspecific arousal as an error-correcting reset event (214); Parallel processing of expected and unexpected events (215); Mismatch in the attentional system activates nonspecific arousal (215); ART links synchronous oscillations to attention and learning (208); Recurrent double-opponent networks help to discover the most predictive categories (216); A self-organizing production system with creative properties (206, added at segment check). Total: 15 major and 13 run-in headings, 28 sections in all.

## Content by section

Joining competitive choice to instar learning (201-202). Competition among category nodes F2 is needed so that each feature pattern activates few category nodes. Feature activity xi produces a signal hi(xi) gated by LTM trace zij. Learning tunes the winning category's weights toward the signal pattern that drove it, so the category wins more easily next time. The instar rule fires only where the sampling signal fj(xj) is positive, so learning touches only LTM traces at winning nodes. Fig. 5.15 (p. 201) shows the outstar as the complementary law: an arbitrary spatial pattern at sampled nodes is learned as a time average of patterns present while the sampling node is active.

Competitive decisions (202-204, the Contrast enhancement section). Figs 5.16-5.17 give the geometry of choice: the category with the largest dot product S · zj wins, because the input equals |zj||S| cos(angle), and learning makes the winner's vector more parallel to the input. Section then raises the start-up problem: initial weights are small, so how does learning start. Answer: recurrent on-center off-surround shunting networks contrast-enhance and normalize activity, so small inputs are amplified enough to drive learning. Heeger (1992), Douglas et al. (1995), Reynolds and Heeger (2009), and Carandini and Heeger (2012) are cited for normalization in cortex. A sigmoid signal function suppresses noise below a quenching threshold while contrast-enhancing suprathreshold activity; linear, faster-than-linear and slower-than-linear signal functions each fail in a named way (Fig. 1.7-1.8, p. 203). Palma, Grossberg and Versace (2012) and Palma, Versace and Grossberg (2012) are cited for how afterhyperpolarization currents set sigmoid shape. Spiking-network sigmoids are emergent (p. 204).

Gated steepest descent (204). Gated steepest descent is presented as Hebbian plus anti-Hebbian learning in one synapse, so LTM traces can track the distributed STM pattern (Fig. 2.11, cited). The learning law itself is Fig. 5.14, which is not on these pages; the text states its gate behaviour: when fi(xi) = 0, dzij/dt = 0.

Competitive learning and self-organizing maps (204). Competitive learning / SOM models are credited to von der Malsburg and Grossberg (1972-1978; Grossberg 1972c, 1976a, 1978a; von der Malsburg 1973; Willshaw and von der Malsburg 1976), and popularised by Kohonen (1984). Sparse-input theorem (Grossberg 1976a): under sparse conditions, with winner-take-all storage in STM, category learning is stable, tracks input statistics, self-normalizes, oscillates a minimum number of times, and approximates a Bayesian classifier. The same segment states the limit: under arbitrary environments (more input patterns than categories, or statistically irregular drift), learning becomes unstable and can catastrophically forget (Grossberg 1976b). The author calls these competitive models "incomplete, not wrong" (p. 205).

How does ART stabilize learning? (205-206). Category nodes that win are treated as hypotheses. The top-down outstar pathways from F2 to F1 read out a prototype V, the learned expectation, which is matched against the bottom-up exemplar by the ART Matching Rule (Fig. 1.25, cited). Feature nodes not confirmed by the expectation are suppressed, and the matched pattern is the "critical feature pattern" to which attention is paid. Expectations start with large top-down weights, which are pruned by learning (LTM traces abutting small activities shrink, large ones grow). Carpenter and Grossberg (1987a, 1991) prove that match learning gives stable categories for arbitrary event sequences (stability-plasticity). Brain location: prestriate, inferotemporal and prefrontal cortex for visual categories (Table 1.1).

How do we learn anything new (206-208). A big mismatch collapses F1 activity, so the question is why processing does not stop and how a new category gets learned. Answer: mismatch resets F2 and starts a memory search (hypothesis testing) through the orienting system, which the text places in nonspecific thalamus and hippocampal system (Carpenter and Grossberg 1993; Grossberg and Versace 2008). Fig. 5.19 (p. 207) is the cycle: a) input I activates X at F1 and the orienting system A stays quiet because bottom-up excitation from I balances inhibition from X; b) F2 category Y generates expectation V, and mismatch at F1 yields X*; c) mismatch decreases inhibition of A, A fires and sends nonspecific arousal to F2, which inhibits Y; d) the search activates Y* while Y stays inhibited. Resonance (Fig. 2.2) binds X* to Y into a stable equilibrium or synchronous oscillation depending on response-rate ratios. The text names this an "order-preserving limit cycle" (Grossberg 1976b) and calls it a synchronous oscillation, while noting that order-reversing cycles (Ellias and Grossberg 1975) are also oscillations. Most mathematical results in the text concern winner-take-all; distributed ART is cited to Carpenter (1997) and Carpenter, Milenova and Noeske (1998).

Sufficient Reason and novelty-sensitive nonspecific arousal (208-209, with Complementary attentional and orienting systems at 208). The attentional system knows which categories are active but not whether they are correct. The orienting system knows whether the categorization is correct but not which category caused an error. The mismatch therefore triggers arousal that reaches all F2 cells equally (the N200 ERP, Fig. 5.20, 5.26). Arousal and inhibition act on fast time scales. Fig. 5.27 (p. 215) argues that every sensory event has a specific cue function and a nonspecific arousal function (Hebb 1955; Moruzzi and Magoun 1949); F1 activity inhibits the arousal pathway, and mismatch disinhibits it (Fig. 5.28).

Medium-term memory (209-210). Enduring inhibition of Y comes from habituative transmitter gates (Grossberg 1968d; the gated dipoles of Grossberg 1972a,b; Figs 1.14-1.15) acting on the pathways that activate categories, which recover more slowly than the search runs. The text names these depressing synapses (Abbott et al. 1997) and cites uses in visual reset and afterimages (Francis and Grossberg 1996; Francis, Grossberg and Mingolla 1994; Gaudiano and Grossberg 1991, 1992), cognitive-emotional interactions, sensory-motor control and mental disorders. Presented as a prediction: habituative gates reset ongoing dynamics and trigger memory search, "worthy of additional experimental study" (p. 209). The chapter's later use of gated dipoles (Chapter 13) is noted.

How self-normalizing total activity enables search (210). Antagonistic rebounds alone cannot explain how a less-favored category Y* gets activated. Its argument: the recurrent shunting on-center off-surround network normalizes total activity, so activity freed by inhibiting Y is reallocated to eligible categories, which "inherit" normalized activity (the probabilistic hypothesis testing role). Argues this is what makes uncommitted populations selectable.

Category networks are gated dipole fields (210). Names the combined structure a gated dipole field (recurrent on-center off-surround over gated dipole ON and OFF cells). Interprets shunting networks as computing real-time probability distributions (Fig. 4.4, 2.18, Chapter 4). Cites Fig. 4.47 for 3D surface choice and Chapter 8 for moving objects.

Feature-category resonances and complementary PN and N200 ERPs (210-212). Top-down expectation: top-down, conditionable, specific, match event. Bottom-up orienting mismatch: unconditionable, nonspecific, mismatch event. Fig. 5.20 tabulates these. PN predicted by Grossberg (1978) and reported by Naatanen (1982). N200: Naatanen, Simpson and Loveless (1982); Sams et al. (1985). P120, N200 and P300 are paired with mismatch, arousal and STM reset (Fig. 5.21, Banquet and Grossberg 1987; oddball EEG).

A thought experiment that leads to ART (212-216). The argument is a gedanken experiment built on Sufficient Reason, not on neurobiology; first published as Grossberg (1980), "How Does a Brain Build a Cognitive Code?" Steps: (i) a compressed code Y at F2 cannot detect errors, since X(1) and X(2) both activate Y (Figs 5.22-5.23); (ii) so the error must be computed at F1, which needs top-down learned expectations so that X(1) can be read out and compared with X(2) (Figs 5.24-5.25); (iii) F1 can detect mismatch but not which F2 symbol caused it, so mismatch yields nonspecific arousal to F2 (Fig. 5.26); (iv) arousal must come from the sensory input itself, since an endogenous arousal would flood F2 when F1 is quiet, so inputs bifurcate into specific and nonspecific pathways and F1 inhibits the arousal pathway (Figs 5.27-5.28); (v) the search needs selective inhibition of active F2 cells that lasts through a search, which the recurrent double-opponent (gated dipole) F2 supplies.

Complementary attentional and orienting systems (208). Restates the complementary informational deficiencies and poses the question of how the orienting system can reset and drive a search within the attentional system.

Recurrent double-opponent networks (216). Each F2 category is an ON cell in an ON/OFF opponent pair. Arousal inhibits active ON cells and disinhibits OFF cells through antagonistic rebound; balanced inactive pairs stay quiet. The shunting normalization reallocates activity to later categories, making the network a "deterministic real-time probabilistic hypothesis testing" machine. The same circuit as Fig. 4.47 (3D surfaces).

Resonance of distributed features and compressed categories solves symbol grounding (216-217). Harnad (1990) cited for the symbol grounding problem, quoted. The author's recasting: features acquire meaning only as part of a distributed pattern; category cells know the meaning of an experience, not its contents (the grandmother-cell point). Resonance binds the two into a bound state, the functional unit of the network, which the author uses to support the prediction that "all conscious states are resonant states" (p. 217).

Exemplars vs. prototypes (217). Exemplar models (Medin, Dewey and Murphy 1983; Medin and Schaffer 1978; Medin and Smith 1981) and prototype models (Posner and Keele 1970; Smith and Minda 1998, 2000; Smith, Murray and Minda 1997) are both set out, each with a stated problem. The segment ends on the question of how the level of abstraction is controlled, which segment 3 takes up (vigilance).

## Architecture and mechanisms

- F1: feature level, activity pattern X (STM), outputs signals hi(xi) gated by LTM traces zij (p. 201; Fig. 5.11 earlier).
- F2: category level, recurrent shunting on-center off-surround network with self-excitation; winner-take-all in the simplest case (pp. 202-204, 208).
- Instar pathway F1 to F2 (bottom-up adaptive filter, zij), gated by sampling signal fj(xj) (p. 201).
- Outstar pathway F2 to F1 (top-down expectation, U gated to V), prototype read-out (p. 205-206, Fig. 5.19b).
- Orienting system A: receives bottom-up excitation from I scaled by vigilance rho, inhibited by F1 activity X; fires on mismatch (p. 207; Figs 5.19, 5.28).
- Nonspecific arousal from A to all F2 cells (p. 208-209).
- Habituative transmitter gates (medium-term memory) on F2 category cells, ON/OFF gated dipoles (p. 209-210).
- Resonance: positive feedback loop F1 X* to F2 Y to X*, binding distributed features with the category (p. 207-208).
- Match detector with Processing Negativity (PN) properties: top-down, conditionable, specific, match (p. 211, Fig. 5.20, 5.25).
- Mismatch detector with N200 properties: bottom-up, unconditionable, nonspecific, mismatch (p. 211-215, Fig. 5.26).

## Equations

Labels are printed-as-displayed or the page's own description, since none of the displayed equations on these pages carries a number. The equation column is transcribed from the page images.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| unnumbered, inline (gated steepest descent) | Rate of change of an outstar/instar LTM trace; zero when the gate is closed | dz_ij/dt, gated by f_i(x_i): when f_i(x_i) = 0, dz_ij/dt = 0 | z_ij LTM trace from node i to j; f_i gate from x_i | 18 |
| unnumbered, p. 201 display | Total input to F2 node j, sum of LTM-gated signals | T_j = sum_k S_k z_kj | S_k signal from F1 node k; z_kj LTM trace; T_j total input | 18 |
| unnumbered, p. 201 text | Net input from one F1 node to one F2 node | S_i . z_ij | S_i signal, z_ij LTM trace | 18 |
| unnumbered, p. 201-202 | Input to node j as dot product (inner product) of signal and weight vectors | T = S . z; I_2j = S . z_j | S signal vector, z_j weight vector of node j, I_2j input | 19 |
| unnumbered, p. 202 text | Component vectors of the dot product: S = (S_1, ..., S_n) over all F1 signals; z_j = (z_1j, ..., z_nj) over all weights into node j | S = (S_1, ..., S_n); z_j = (z_1j, ..., z_nj), n = number of cells in F1 | S_k signal from F1 node k; z_kj weight from F1 node k to F2 node j | 19 |
| unnumbered, p. 212 text | Activity pattern across F1 at time t, built from the cell activities, each driven by its input | X(t) = (x_1(t), x_2(t), ..., x_n(t)); x_j(t) is the activity of cell j, driven by input I_j(t) | X(t) pattern; x_j(t) activity; I_j(t) input from an earlier stage | 29 |
| unnumbered, Fig. 5.16 panel | Winning node has the most parallel weight vector | cos(theta, z_1) > cos(theta, z_k), k = 2, 3; z_1 is the classifying vector of theta | theta input vector; z_k weight vectors | 19 |
| unnumbered, p. 202 prose | Input as vector length times cosine of angle | I_21 = |z_1| |theta| cos(angle between z_1 and theta) | I_21 input to node 1; theta input | 19 |
| Fig. 5.17 display (unnumbered) | Learning law for the winner's weights: a time-average of the input pattern it won with | d/dt z_ij = eps x_2j [ -z_ij + x_1i ] , approx. eps {1,0} [ -z_ij + x_1i ] | z_ij weight; x_2j winner activity; x_1i input activity; eps learning rate; {1,0} binary gate | 19 |
| Fig. 5.28 panel (text, unnumbered) | Reset rule: F2 reset when match falls below vigilance | F2 is reset if degree of match < vigilance; TD mismatch can suppress a part of F1 STM pattern | degree of match; vigilance rho | 32 |

Notes on rows: the gated steepest descent law itself is Fig. 5.14 (not on these pages). The Fig. 5.17 display is transcribed from the figure, which states it is "the simplest" version. No equation numbers occur on pp. 18-34.

## Parameters

No numeric constants are given a value on these pages. The symbols that appear, with where they are used:
- rho (vigilance gain): multiplies bottom-up input to orienting system A; defined as the "vigilance parameter" (p. 207, Fig. 5.19a); reset rule at Fig. 5.28 (p. 215). No value given.
- eps (learning rate): in the Fig. 5.17 display (p. 202). Written as eps {1,0}; the gate takes values 1 or 0. No value given.
- Quenching threshold: sigmoid signal function parameter, set high for winner-take-all and low to store all active features (p. 203-204). No value given.
- n: number of cells in F1 (p. 202, "where n is the number of cells in level F1"). Symbolic.

## Figures and tables

- Fig. 5.15 (p. 18): schematic of outstar spatial pattern learning; not data.
- Fig. 5.16 (p. 19): schematic of geometry of choice, three category nodes with bar plots of I_2j and x_2j; illustrative, not a reported simulation.
- Fig. 5.17 (p. 19): schematic with the learning-law display; not data.
- Fig. 5.18 (p. 22): schematic of catastrophic forgetting with three weight vectors z_1(0), z_2(0), z_3(0) and inputs theta(1), theta(2), theta(r), theta(r+1). Its panel also states the stability condition: "When is learning STABLE? Input patterns cannot be too DENSE relative to the number of categories. Either not too many DISTRIBUTED INPUTS relative to the number of categories, or not too many INPUT CLUSTERS." Not data.
- Fig. 5.19 (p. 24): schematic of ART hypothesis-testing cycle, panels a to d (input and mismatch, reset, arousal, search Y*); not data.
- Fig. 5.20 (p. 28): schematic table of PN (match) and N200 (mismatch) properties; not data.
- Fig. 5.21 (p. 28): schematic of P120, N200 and P300 sequences during oddball EEG, citing Banquet and Grossberg (1987). The page labels it "confirmed in" that study, but the figure itself is a block diagram with the ERP labels, not plotted waveforms.
- Fig. 5.22 (p. 30): schematic, X(1) and X(2) coding symbol Y; not data.
- Fig. 5.23 (p. 30): schematic, past and present compression; not data.
- Fig. 5.24 (p. 31): schematic, learning top-down expectations; not data.
- Fig. 5.25 (p. 31): schematic, match detector with PN properties; not data.
- Fig. 5.26 (p. 31): schematic, mismatch triggers nonspecific arousal with N200 properties; not data.
- Fig. 5.27 (p. 32): schematic, every event has a cue and an arousal function; not data.
- Fig. 5.28 (p. 32): schematic, mismatch to inhibition to arousal to reset, with the ART Matching Rule; not data.

Tables: none in these pages. Table 1.1 and Table 1.4 are cited (earlier chapter).

## Simulations

None. Every result in these pages is stated in prose or shown as a schematic. No protocol, inputs or reported outputs occur.

## Claims, predictions, limits

Claims stated by the author in these pages:
- Competitive learning is stable only under sparse conditions; under arbitrary sequences it can catastrophically forget (p. 204-205).
- Top-down learned expectations, mismatch reset and search, and resonance together solve the stability-plasticity dilemma (p. 205-208). Carpenter and Grossberg (1987a, 1991) are cited as proofs.
- Mismatch triggers nonspecific arousal; "novel events are arousing" (p. 208-209).
- Habituative transmitter gates reset ongoing dynamics and trigger search; this is a prediction "worthy of additional experimental study" (p. 209).
- PN and N200 are complementary; a predicted sequence P120, N200, P300 matches oddball ERPs (p. 210-212, cited to Banquet and Grossberg 1987).
- Resonance overcomes symbol grounding; "all conscious states are resonant states" (p. 216-217).
- ART is "incomplete, not wrong" as a model of competitive learning (p. 205).

Limits the author states: the winner-take-all case is the most analysed (p. 208); distributed ART is an open area (p. 208); the term "synchronous oscillation" is too general (p. 208); the sigmoid mechanism in spiking networks is "quite a technical" topic (p. 204).

## Relations

Builds on and cited as foundations:
- Grossberg 1972c, 1976a, 1978a; von der Malsburg 1973; Willshaw and von der Malsburg 1976 (competitive learning, self-organizing maps); Kohonen 1984 (popularised).
- Grossberg 1976b (catastrophic forgetting; ART, order-preserving limit cycle); Carpenter and Grossberg 1987a, 1987b, 1991, 1993; Grossberg and Versace 2008 (ART, orienting system).
- Grossberg 1968d (habituative transmitter gates), 1972a, 1972b (gated dipoles, cognitive-emotional), 1980 (Psychological Review, cognitive code), 1973 (contrast normalization theorems).
- Hebb 1949, 1955 (Hebbian learning; every event has cue and arousal function); Moruzzi and Magoun 1949 (reticular formation).
- Abbott et al. 1997 (depressing synapses; experimental confirmation of habituative gates in visual cortex).

Contrasted with or extended:
- Anti-Hebbian learning (gated steepest descent, Chapter 2 cross-reference).
- Heeger 1992; Douglas et al. 1995; Reynolds and Heeger 2009; Carandini and Heeger 2012 (normalization; the author says these "illustrate" his results).
- Palma, Grossberg and Versace 2012; Palma, Versace and Grossberg 2012 (sigmoid shape from afterhyperpolarization currents).
- Kohonen 1984 (suggested gradual switching off of plasticity; the author argues this fails for lifelong learning).
- Carpenter 1997; Carpenter, Milenova and Noeske 1998; Da Silva, Elnabarawy and Wunsch 2020 (distributed ART).
- Medin, Dewey and Murphy 1983; Medin and Schaffer 1978; Medin and Smith 1981 (exemplar models); Posner and Keele 1970; Smith and Minda 1998, 2000; Smith, Murray and Minda 1997 (prototype models). Both are said to have serious problems.
- Harnad 1990 (symbol grounding problem, quoted).
- Naatanen 1982; Naatanen, Simpson and Loveless 1982; Sams et al. 1985 (PN and N200 ERPs); Banquet and Grossberg 1987 (P120, N200, P300 sequences).
- Ellias and Grossberg 1975 (order-reversing oscillation); Fries 2009; Fries et al. 2001; Engel, Fries and Singer 2001; Gregorious et al. 2014 (as printed); Grossberg and Grunewald 1997; Yazdanbakhsh and Grossberg 2004 (synchronous oscillation).
- Lubenov and Siapas 2009; Lenck-Santini 2017; Neumann et al. 2017 (hippocampal traveling waves); Pribe, Grossberg and Cohen 1997 (interlimb gaits).
- Francis and Grossberg 1996; Francis, Grossberg and Mingolla 1994; Gaudiano and Grossberg 1991, 1992; Grossberg 1984b, 1984c (habituation in visual, cognitive-emotional and sensory-motor models).
- Grossberg 2013b (Scholarpedia, recurrent neural networks, equations for sigmoid signals).

## Forward and backward references

Backward (defined before p. 18, in segment 1 or earlier chapters; not located on these pages):
- Fig. 5.11 (input registers as STM at F1; defines the x_2j and f_j(x_j) terms used on p. 201). Fig. 5.13 (the ART network, top and bottom panels, p. 205-206). Fig. 5.14 (gated steepest descent law, p. 201). Fig. 2.2 (resonance loop, p. 206-207). Fig. 2.11 (LTM tracking, p. 204). Fig. 1.6-1.9 (on-center off-surround and sigmoid), Fig. 1.11 (orienting system, p. 215), Fig. 1.14-1.15 (gated dipoles), Fig. 1.23-1.25 (ART Matching Rule, p. 205), Table 1.1 and 1.4 (p. 206, 217).
- Fig. 4.4, 2.18 (brightness constancy and contrast; real-time probability, p. 210); Fig. 4.24-4.25 (end gaps and cuts, p. 203); Fig. 4.31 (bipole fuzzy fields, p. 203); Fig. 4.47 (3D surface selection, p. 210 and 216).
- Chapter 1 (quenching threshold, p. 203-204; causality and gambling, p. 212); Chapter 2 (Hebbian limits, p. 204; Fig. 2.18).

Forward (on later pages of the chapter, in full_text):
- The vigilance parameter rho is defined in the text at p. 207 of this segment, and its orienting condition is given in full_text in the section headed "Novelty, vigilance control, and task-selective learning of concrete and abstract categories": rho|I| - |X*| > 0 activates orienting system A.
- The text says the balance between abstract and concrete learning comes from match tracking (Carpenter, Grossberg and Reynolds 1991; Carpenter et al. 1992), also in that later section.
- Chapter 8 (moving objects; gated dipoles, p. 210); Chapter 13 (cognitive-emotional gated dipoles, p. 216).

Dependence from these pages: later parts are said to depend on the resonance and reset cycle (p. 206-208), on habituative gating (p. 209-210), and on the gated dipole field as the general category-search circuit (p. 210, 216).

## Page log

page_view: p. 18 — body: outstar learning, Fig. 5.15 (spatial pattern learning schematic), gated steepest descent gate statement, instar/competition start, dot-product input
page_view: p. 19 — body: Fig. 5.16 (geometry of choice), Fig. 5.17 (learning-law display), start-up problem, Competitive decisions heading
page_view: p. 20 — body: contrast enhancement and normalization, recurrent networks, sigmoid signal functions (printed 203)
page_view: p. 21 — body: sigmoid properties, gated steepest descent heading, Competitive learning and SOM heading, sparse-environment theorem
page_view: p. 22 — body: catastrophic forgetting, Fig. 5.18 (learning from pattern sequences schematic), How does ART stabilize learning, top-down expectation read-out
page_view: p. 23 — body: match learning and mismatch reset, ART cycle heading, Fig. 5.19 cycle begins (text, figure on p. 24)
page_view: p. 24 — body: Fig. 5.19 cycle a to d, vigilance, orienting system A, resonance binding, synchronous oscillation
page_view: p. 25 — body: resonance and synchronous oscillation, Complementary attentional and orienting systems, Sufficient Reason heading
page_view: p. 26 — body: nonspecific arousal, medium-term memory (habituative transmitter gates), gated dipoles
page_view: p. 27 — body: How self-normalizing total activity enables search, Category networks are gated dipole fields, Feature-category resonances heading (printed 210)
page_view: p. 28 — body: Fig. 5.20 (PN and N200 schematic), Fig. 5.21 (P120/N200/P300 ERP schematic), PN and N200 text (printed 211)
page_view: p. 29 — body: A thought experiment that leads to ART, coding error, symbols and compression
page_view: p. 30 — body: Fig. 5.22 (X(1) and X(2) symbol Y schematic), Fig. 5.23 (compression vs error correction schematic), learning top-down expectations
page_view: p. 31 — body: Fig. 5.24 (learning top-down expectations), Fig. 5.25 (match detector), Fig. 5.26 (mismatch triggers arousal), nonspecific arousal as reset
page_view: p. 32 — body: Parallel processing, Fig. 5.27 (cue and arousal functions), Fig. 5.28 (mismatch to arousal to reset, ART Matching Rule), Mismatch in attentional system heading
page_view: p. 33 — body: search requirements, recurrent double-opponent networks, resonance of distributed features and symbol grounding start
page_view: p. 34 — body: symbol grounding (Harnad 1990), How is the generality of knowledge controlled, exemplars vs. prototypes; segment ends mid-argument

## Segment check

Counted: no numbered equations on pp. 18-34. Displayed or inline equation-like expressions: 10 (the 8 rows already in the table plus the two vector definitions on p. 202 and the X(t) definition on p. 212). Figures: 14 (Fig. 5.15 to 5.28), all rendered and read; the figure list covers all 14. Parameter tables: none. Printed headings: 15 major and 13 run-in (the segment check added one run-in).

Added: equation rows for the vector definitions S and z_j (p. 202) and for X(t) and x_j(t), I_j(t) (p. 212); one run-in heading, "A self-organizing production system with creative properties" (p. 206); the stability panel text of Fig. 5.18.

Corrected (old to new):
- Scope: "match learning is stable only under sparse input conditions" to "competitive learning is stable only under sparse input conditions while match learning gives stable categories for arbitrary event sequences". The sparse condition applies to competitive learning (p. 204-205), not to ART match learning (p. 206).
- Heading count: "15 major and 12 run-in headings, 27 sections" to "15 major and 13 run-in headings, 28 sections".
- Forward reference: "Chapter 13 (... p. 209 and 216)" to "(... p. 216)". The chapter 13 reference is on p. 216 only.

Checked against the page image (pp. 18, 19, 22, 24, 28, 31, 32) and the text layer (other pages): equation rows for the gate statement (p. 18), T_j = sum_k S_k z_kj (p. 18), S_i.z_ij (p. 18), T = S.z and I_2j = S.z_j (p. 19), the Fig. 5.16 cosine comparison (p. 19), I_21 = |z_1||theta|cos (p. 19), the Fig. 5.17 law d z_ij/dt = eps x_2j[-z_ij + x_1i] approx eps{1,0}[-z_ij + x_1i] (p. 19), and the Fig. 5.28 reset line "F2 is reset if degree of match < vigilance" (p. 32). Parameters checked: rho (p. 207), eps (p. 202), n (p. 202), quenching threshold (p. 203-204). Figures checked: 5.16, 5.18, 5.19 (panels a to d), 5.21 (the image reads "Confirmed in: Banquet and Grossberg (1987)", so the note's statement stands), 5.24 to 5.26, 5.28. Forward reference rho|I| - |X*| > 0 checked against full text (the vigilance section): correct.

Page log: a line for every page 18 to 34. No page missing. Pages 20, 21, 23, 25, 26, 27, 29, 30, 33 and 34 were checked on the text layer only; their text layers were complete, so no page image was needed for them.
