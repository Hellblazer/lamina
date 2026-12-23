# Sequence working memory: family guide

## Scope

The family holds 45 records, dated 1984 to 2025, and two records carry 2025. Most are by Stephen Grossberg. The subject is how a network holds an ordered list in short-term memory, groups its items into chunks, and reads them out in order, whether for speech, melody, eye movement, reaching, or episodic recall. Several records are reviews or chapters with no equations, and a few are commentaries that test another model. Port verdicts are 25 partly, 16 not-a-model and 4 no, with none yes; Grossberg and Pearson 2008 (1.12.454) is partly.

Some records are the same work under different tumblers. Grossberg and Myers 1999 is 1.12.389 and 1.12.460, the ARTWORD paper. The LIST PARSE paper is 1.12.398, 1.12.455 and 1.12.454, with 2006 and 2008 dates. Grossberg 2006 and Grossberg 2007 share the chapter "Towards a unified theory of neocortex" (1.12.414 and 1.12.344). Grossberg 2018 (1.12.379) and Grossberg 2021 (1.12.305) describe the same pART architecture in two works with different titles, and the 2021 chapter cites the 2018 article as the author's own earlier work. Counting each same-title set once gives 41 works. The guide does not count same-title sets as independent evidence.

## How the models developed

The sequence line starts with a prose argument. Grossberg 1984 (1.12.297) names the masking field over sublist representations, the LTM Invariance Principle (p. 16) and a Sequence Masking Principle (p. 19), and it has no equations.

Grossberg 2021 (1.12.350), a book chapter, relates the early STM and LTM laws to serial learning data: the bowed serial position curve (Fig. 2.5, p. 10) and forward and backward associations (Fig. 2.4, p. 9). The chapter claims that the STM, MTM and LTM laws, with gated steepest descent, explain those data (p. 15), and it prints no simulated output.

Cohen and Grossberg 1986 (1.12.303) gives the first network. A shunting masking field reads a short-term memory pattern over an item field and selects which sublist groupings to store, with longer sublists receiving stronger prewired masking (p. 3). Developmental rules set the masking parameters: random growth from the item field (p. 8), self-similar growth (p. 8) and conservation of synaptic sites (p. 8). Figures 6 to 16 are fixed-parameter simulations, and they involve no learning.

Grossberg and Stone 1986 (1.12.335) brings adaptive resonance to word recognition and states the simplest LTM learning law (Equation 1). It gives the 2/3 Rule (p. 11) and places a masking field over list representations (p. 15). It stays qualitative for the lexical analyses.

Grossberg 1987 (1.12.399) is the derivation. It has 55 numbered equations and shows that outstar learning, avalanches (pp. 24 to 28), hierarchical chunking and planning nodes (pp. 30 to 33), with instars doing chunking (pp. 50 to 51), shunting competition with a quenching threshold (pp. 43 to 48), the LTM Invariance Principle (pp. 72 to 77) and a self-similar masking field (pp. 80 to 90) store and read out ordered lists. It combines these parts in one derivation.

From 1992 the STORE line supplies the working memory. Bradski, Carpenter and Grossberg 1992 (1.12.256) adds repeated items: a preprocessor gives each repeat its own channel, and a winner-take-all repeat field (Equation 6, p. 8) sends it to a new STORE site. The decay term controls the primacy gradient (pp. 4 to 5). Bradski, Carpenter and Grossberg 1994 (1.12.271) defines STORE 0 to STORE 3, with winner-take-all and positional-gradient-shift variants, and says a STORE model can supply the input level of an ARTMAP categorizer (p. 12). It names the ART and STORE combination ARTSTORE, citing Bradski et al. 1992 (p. 12).

Two records take other routes to the same problem. Page 1994 (1.12.468) learns melody phrases with a two-module masking-field hierarchy, in which a masking-type classifying field commits cells to phrases without supervision. Hartley and Houghton 1996 (1.12.497) uses competitive queuing over syllables for nonword repetition.

The speech line runs in parallel. Grossberg, Boardman and Cohen 1997 (1.12.311) gives a two-level ARTPHONE network with habituative transmitter gates and automatic gain control (PDF p. 10 to 11). Grossberg and Myers 1999 (1.12.389, 1.12.460) adds word-level chunks through the masking field and fits eight response parameters to the Repp et al. (1978) data (p. 42). Grossberg 2003 (1.12.356) reviews this line.

The sequence-motor line runs through Grossberg and Pearson 2006 and 2008 (1.12.398, 1.12.455, 1.12.454). LIST PARSE is a laminar circuit: layer 4 holds the item order, a layer 2/3 masking field learns list chunks by instar learning (Equations 5 and 7 of 1.12.455; Equation 8 is the learning gate), an outstar feeds expectations back to layer 6 (Equation 9), and a motor plan field with a VITE trajectory generator produces output. The circuit is then applied to serial and free recall, to list length, and to the monkey copying data of Averbeck et al. (2002, 1.89.4), which has no model of its own.

Kazerounian and Grossberg 2014 (1.12.330) learns the adaptive filter into the masking field in real time. Its unsupervised condition learns every sequence to its own chunk in the strict case and 59 to 66 percent in the weaker case (p. 16). With supervised ART-style reset the initial weights can be chosen more freely (p. 12), and the authors claim that all possible sequences become learnable under it. With five items and sequences of length up to four it uses 205 chunks (p. 12).

Grossberg and Kazerounian 2011 (1.12.302) builds cARTWORD. It joins a working memory, a list-chunk gate in the basal ganglia and a masking field into a two-area laminar model of phoneme restoration. Its simulations are qualitative and compared with jTRACE (Figs 8 and 9). Magnuson 2015 (1.89.38) disputes this, and Grossberg and Kazerounian 2016 (1.12.316) replies.

Silver et al. 2011 (1.12.404) applies the working memory to eye movement sequences as lisTELOS. Each item is a conjunction of position and ordinal rank, which lets the same position recur at arbitrary ranks (p. 8). Grossberg 2018 (1.12.379) and the 2021 chapter (1.12.305) assemble these parts into pART, which the later reviews repeat. Grossberg 2021 (1.12.301), a verbal review, describes Item-Order-Rank chunks in LIST PARSE and Masking Fields. A nonspecific rehearsal wave makes the most active self-inhibiting chunk fire first (Sec. 6.1), and the LTM Invariance Principle is given as the main postulate behind these memories (Sec. 6.2). The self-similar growth rule is stated only qualitatively (Fig. 14, p. 16).

Gnadt and Grossberg 2008 (1.12.328) puts the same working memory into SOVEREIGN, a navigation controller for a virtual maze. Parallel visual and motor working memories store object and motor categories as list chunks (p. 8), and masking fields group stored sequences into list categories (pp. 9 to 10). In the Motivated Choice Experiment, hungry and thirsty drives read out different stored routes (Figs. 7 and 8, pp. 19 and 20), and the text reports no fit to quantitative data.

Two records bring the family to spiking and to episodic memory. Palma, Grossberg and Versace 2012 (1.12.530) takes the rate-based short-term memory theorem to spiking pyramidal cells with after-hyperpolarization currents, and it holds a partial pattern for 800 ms or longer (the headline is on p. 1; the duration results are on pp. 13 and 14). Wang et al. 2012 (1.89.5) and Subagdja and Tan 2015 (1.89.6) build episodic memories from fusion ART layers, with order carried by decaying activation rather than by transition links.

The latest records are reviews. Grossberg 2022 (1.12.403) factorizes order from rhythm in song. Grossberg 2023 (1.12.313) proposes ChatSOME, a model of how a child learns meanings, and Grossberg 2025 (1.12.321) extends it. Grossberg 2025 (1.12.405) argues that rate-based shunting networks convert to spiking models.

## Mechanisms and where each is defined

The table gives each mechanism's first naming, its first full definition in the family, and a later place where it is used. Pages are as cited in each entry.

| Mechanism | Named first | Defined or developed | Used later |
|---|---|---|---|
| Masking field over list chunks | Grossberg 1984 (1.12.297), p. 4 | Cohen and Grossberg 1986 (1.12.303), p. 15; Equation 2 is the membrane form | Grossberg 1987 (1.12.399), pp. 80 to 90 (self-similar); Kazerounian and Grossberg 2014 (1.12.330), p. 10 (learned) |
| LTM Invariance Principle | Grossberg 1984 (1.12.297), p. 16 | Grossberg 1987 (1.12.399), pp. 72 to 77; Equations 46 and 47 are on p. 74 | Grossberg and Pearson 2008 (1.12.454), p. 17; Grossberg 2021 (1.12.394), PDF p. 35 |
| Sequence Masking Principle | Grossberg 1984 (1.12.297), p. 19 | Cohen and Grossberg 1986 (1.12.303), p. 7 | Grossberg 1987 (1.12.399), PDF pp. 83 and 84 |
| Shunting on-center off-surround with quenching threshold | Grossberg and Stone 1986 (1.12.335), p. 12 | Grossberg 1987 (1.12.399), pp. 43 to 48 | Grossberg 2025 (1.12.405), pp. 11, 20 |
| Habituative transmitter gate | Grossberg 1987 (1.12.399), pp. 61 to 62, 98 (gated dipole) | Law cited from Grossberg 1968, 1969, 1972 (not in the collection) for Grossberg, Boardman and Cohen 1997 (1.12.311), PDF p. 11 | Kazerounian and Grossberg 2011 (1.12.302), p. 13; Grossberg 2025 (1.12.405), p. 12 |
| Rehearsal wave and output gate | Cohen and Grossberg 1986 (1.12.303), p. 6 | Not defined beyond its naming in this family | Grossberg and Pearson 2006 (1.12.455), PDF pp. 42 and 47 (rehearsal run-in headings); Grossberg 2021 (1.12.394), chapter 12 canonical circuit |
| ART matching rule and mismatch reset | Grossberg 1984 (1.12.297), p. 14 | Described in words in Grossberg 1987 (1.12.399); simulated in Grossberg, Boardman and Cohen 1997 (1.12.311), PDF p. 18 | Grossberg 2013 (1.12.373), p. 6; Grossberg 2021 (1.12.378), p. 38 |
| Adaptive filter with competitive learning | Grossberg and Stone 1986 (1.12.335), p. 7 | Bradski et al. 1994 (1.12.271), for F1 to F2 chunk coding | Kazerounian and Grossberg 2014 (1.12.330), p. 9 |
| Competitive queuing | Hartley and Houghton 1996 (1.12.497), p. 10 | Built on Burgess and Hitch 1992 (not in the collection) | Grossberg 2006 (1.12.414) names it as the mechanism LIST PARSE embodies (no page given) |
| STORE temporal order code and decay | Bradski, Carpenter and Grossberg 1992 (1.12.256), pp. 4 to 5 | Bradski et al. 1994 (1.12.271), STORE 0 to 3 | Kazerounian and Grossberg 2014 (1.12.330), p. 9 (STORE 2) |
| Item-Order-Rank coding | Silver et al. 2011 (1.12.404), p. 1 (title and abstract) | Grossberg and Kazerounian 2016 (1.12.316), p. 8 (repeated items without time slices) | Grossberg 2018 (1.12.379), pp. 27, 29 to 30; Grossberg 2022 (1.12.403), Section 3.14, PDF p. 16 |
| Start and end markers | Henson 1998 (1.12.498), p. 10 | Henson 1998 (1.12.498), p. 10 (same record) | Grossberg and Pearson 2006 (1.12.455), PDF p. 60, discusses the start-end model as a contrast; also Grossberg and Pearson 2006 (1.12.398), PDF pp. 70 to 75, and 2008 (1.12.454), PDF p. 75, compare the two codes |
| Folded feedback from layer 6 to layer 4 (LAMINART) | Grossberg 2000 (1.12.323), p. 10 | Grossberg 2006 (1.12.414), p. 29 | Grossberg 2007 (1.12.344), p. 7; Grossberg 2013 (1.12.373), p. 15 |
| Gamma and beta oscillations with STDP (SMART) | Grossberg 2007 (1.12.320), p. 18 | Grossberg 2013 (1.12.373), p. 19 | Grossberg 2025 (1.12.405), pp. 16 to 17 |
| VITE trajectory generator | Grossberg 2000 (1.12.323), p. 11 (volitional gating) | Grossberg and Pearson 2006 (1.12.455), PDF p. 85 (printed p. 83), Equations 17 to 19 | Grossberg and Pearson 2008 (1.12.454), p. 49 |
| Spiking after-hyperpolarization currents | Palma et al. 2012 (1.12.530), p. 8 | Palma et al. 2012 (1.12.530), p. 8 | Grossberg 2025 (1.12.405), p. 20 (sigmoid signal built from AHP currents) |
| Repeated items as time-specific units (TRACE) | McClelland and Elman 1986 (not in the collection); first in the collection at Magnuson 2015 (1.89.38), p. 1 | McClelland and Elman 1986 (not in the collection) | Grossberg and Kazerounian 2016 (1.12.316), argument against it |

## Port state

The table lists 45 of the family's 46 records; 1.12.562 has no row. The verdicts and blockers come from the records (the files in records/), shortened. The last column names where the missing pieces are.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
|---|---|---|---|
| Grossberg 1984 (1.12.297) | not-a-model | No equations, parameter values, kernels or integration step | Masking-field equations from Grossberg 1978a and the 1984 module |
| Cohen and Grossberg 1986 (1.12.303) | partly | Integration method and step; F2 population count J; developmental contact probability p; random seed and realization count; Figs. 14 and 15 panel labels unreconciled | The port chooses an integrator and step, a connection realization and seed, and a population count J |
| Grossberg and Stone 1986 (1.12.335) | no | Stage and learning equations are printed, but no kernel, threshold, step or integrator; alpha, lambda, d and quench threshold unprinted | Grossberg 1969a, 1976a, 1978a; Cohen and Grossberg (in press); Carpenter and Grossberg 1985 for matching |
| Grossberg 1987 (1.12.399) | partly | No general value for the named constants; no closed form for h in Equations 8 and 41; match and reset in words only | Carpenter and Grossberg 1986a, b; Cohen and Grossberg 1986a, b; Grossberg 1978e |
| Bradski, Carpenter and Grossberg 1992 (1.12.256) | partly | Distribution of random strengths delta_j; threshold T in Fig. 4; initial r_j; feedback selector values; integration method and step | Grossberg 1973 for Equation 6 (not in the collection) |
| Bradski, Carpenter and Grossberg 1994 (1.12.271) | partly | No integrator, step, tolerance or WTA threshold T; WTA strength interval printed as (0.1), probably (0, 1); PGS reset rule absent; Equation 26 sign conflicts with Equations 3 and 14 | None for STORE 0 to STORE 2, which are printed; the port chooses the integrator, step and tolerance; Equations 35 and 36 are absent from the paper's pages, between Equations 34 and 37 on p. 10 |
| Page 1994 (1.12.468) | partly | Vigilance rho; learning modulator r_ji undefined; K16; chunking window t_c; initial D_i; q = 2; integration method and step | Nigrin 1990, 1992; Page 1993 (beat tracking) |
| Hartley and Houghton 1996 (1.12.497) | partly | Learning rate alpha; function f in Equations 5 and 10; list duration l; fixed epsilon (only derived optima 0.84 and 0.70 printed) | Burgess and Hitch 1992 and Houghton 1990 are the competitive-queuing models the paper builds on; neither is shown to supply these values |
| Grossberg, Boardman and Cohen 1997 (1.12.311) | partly | Input threshold epsilon and pulse amplitude unvalued; gamma and alpha conflict; Equation 12 norm ratio vs dot product; Equation 15 minimum 1/2 vs 1/sqrt(2); parameters differ by figure | Grossberg 1968, 1969; Gaudiano and Grossberg 1991; Carpenter and Grossberg 1987b. The values must be chosen and checked against Figs. 7 and 8 |
| Henson 1998 (1.12.498) | partly | Item-identity component only verbal; Appendix B stage count; B3 prints a comma where the text says a product; end-marker strengths to be derived | Table B1 values are printed and complete for each demonstration |
| Grossberg and Myers 1999 (1.12.389) | partly | theta_1 to theta_8 unprinted, so Figs. 15 to 17 need refitting; pulse magnitude (about 0.05 from plots); Runge-Kutta step and tolerance; chunk 2 labelled CHIP and GREAT; inhibition rule in two forms | Boardman et al. 1999 (PHONET) for input mapping; Repp et al. (1978) data to refit (not in the collection) |
| Grossberg and Myers 1999 (1.12.460) | partly | Integration step stated only as adaptive; theta_1 to theta_8 unprinted; input magnitudes unprinted; item index conflict in Appendix B and Eqs. A6 to A8 | Gaudiano and Grossberg 1991 for the gate form; Boardman et al. 1999 |
| Grossberg 2000 (1.12.323) | not-a-model | No equations, parameters, appendix, step or simulation protocol | FACADE, LAMINART, VITE, ART, formotion, MST, STORE (ref. 101, p. 20) and speech categorization papers, the cited model papers; each is cited in the paper's text |
| Averbeck et al. 2002 (1.89.4) | not-a-model | No circuit or equations; discriminant functions and classifier output unprinted | Figure 2 curves and the Figure 3 and Figure 4 values, read from page images; Johnson and Wichern 1999 for the analysis; Houghton 1990 if a model is built |
| Grossberg 2003 (1.12.356) | not-a-model | Review with no equations, parameters or protocols; data graphical | Grossberg, Boardman and Cohen 1997; Grossberg and Myers 2000; Boardman et al. 1999; Cohen, Grossberg and Wyse 1995; Cohen and Grossberg 1986, 1987 |
| Grossberg and Pearson 2006 (1.12.398) | partly | Integration step; layer 6 weight b 0.7 or 0.2 (human) and 2.3 or 2 (monkey); noise given three ways; chunk sizes J and K; Figure 12 subsets | Bullock and Grossberg 1988a, 1991 and Cisek et al. 1998 (VITE, Equations 15 to 18); Gaudiano and Grossberg 1991 (cited without equations) |
| Grossberg 2006 (1.12.414) | not-a-model | No equations or numeric parameter for any model; no kernels or weight extents; no habituation or shroud equations | LAMINART, ARTSCAN, SMART and LIST PARSE equations in their own papers; Grossberg and Raizada 2000; Grossberg and Williamson 2001 |
| Grossberg and Pearson 2006 (1.12.455) | partly | C_m and gamma_leak unprinted; integration step; initial conditions; J and K beyond the six Figure 12 sets; b 2.3 or 2; noise; recall cue timing | Phonological stage outside the model (Page and Norris 1998; Henson 1998b); learned cognitive-to-motor association assumed |
| Grossberg 2007 (1.12.320) | not-a-model | No equations, network sizes, kernels or integration protocol; vigilance rho has no value | Raizada and Grossberg 2001, 2003; Grossberg and Versace 2007; Versace and Grossberg 2005, 2006; Carpenter and Grossberg 1987, 1993 |
| Grossberg 2007 (1.12.344) | not-a-model | No equations or parameter values; no kernel, time constant or scale; no layer equations for LIST PARSE or ARTSCAN shroud | Grossberg 1999a; Raizada and Grossberg 2001, 2003; Fazl et al. 2005 to 2007; Grossberg and Pearson 2005, 2006 |
| Gnadt and Grossberg 2007 (1.12.400) | partly | epsilon in Eq. 113; A_2 in Eq. 120; drive and reward magnitudes in Eq. 67; slow LTM rate; burst size Phi in Eq. 98; ODE step; ERG noise amplitude; motor plant heuristic | Grossberg 1973; Schalkoff 1989; Schilling 1990; Zadeh 1965; Carpenter et al. 1991 (1.12.275, in the collection); Gaudiano and Grossberg 1991; Pribe et al. 1997 (1.12.410 is part II; part I, 1.12.411, is by Grossberg, Pribe and Cohen, so the author order differs) |
| Gnadt and Grossberg 2008 (1.12.328) | not-a-model | No equation, parameter value, integration method or time constant on any page; the learning rate is described only as slow; GO and ERG gate forms are unprinted | Equations of the cited circuits (LAMINART and FORMOTION, Fuzzy ART, STORE, masking fields, gated dipoles, CogEM, spectral timing) in their own papers; the chunk-learning rule |
| Grossberg and Pearson 2008 (1.12.454) | partly | Human b (0.7 or 0.2); monkey b (2.3 or 2); three noise values; integration step; unprinted rehearsal values in the first free-recall gate (Table 3) | These values are not printed, so a port has to supply them before it reproduces the figures |
| Bohland, Bullock and Guenther 2010 (1.89.3) | partly | No decay, bound, threshold or timing constant valued; Eq. 14 theta_k and theta_s; inputs, gate alpha and Omega without time courses; motor release loop has no equations; step unprinted | Bradski et al. 1994 (1.12.271); Hartley and Houghton 1996 (1.12.497); Lashley 1951. The paper states no fit |
| Grossberg and Kazerounian 2011 (1.12.302) | partly | Integration method, step and initial state; time unit mapping; input pulse height (about 0.1 from the figure); noise sequence and seed; Eq. 14 printed with Z^(I,X) on the right | Grossberg 1973 (shunting equations); Cohen and Grossberg 1986, 1987 (masking field) |
| Silver et al. 2011 (1.12.404) | partly | Integration step; initial states; trial and noise protocol; index conflicts in Eqs. 5, 12, 24, 27 and 39; Eq. 8 passive term printed +0.2 P^Y where text says decay; threshold direction in Eq. 43 against p. 51; counting-cell reset (p. 53) | Brown, Bullock and Grossberg 2004 (1.12.388 in the collection, dated 2003); Grossberg and Repin 2003 (1.12.346 in the collection) for counting cells |
| Palma, Grossberg and Versace 2012 (1.12.530) | partly | A, B and tau of Eq. 1 unprinted; initial R and g_SD; no fixed time step; Eq. 20 denominator tau_f - tau_f, zero as written | Palma et al. 2011 (not in the collection); Grossberg 1973; Grossberg and Versace 2008 (1.12.348 in the collection) |
| Wang, Subagdja, Tan and Starzyk 2012 (1.89.5) | partly | alpha, beta, gamma, tau unprinted; F2 to F3 fusion ART parameters; no learning rule for an existing episode node (Algorithm 2, step 8); Algorithm 3 lacks step 6; vigilance ambiguous | Tan, Carpenter and Grossberg 2007 (1.89.29 in the collection); Wang et al. 2010 (not in the collection) |
| Grossberg 2013 (1.12.373) | no | No named model has its full equations; constants A, B, D, G, H, K, L, M unvalued; rho has no value beyond the lesion setting of zero; no method or step | Fiala et al. 1996; Bhatt, Carpenter and Grossberg 2007 (1.12.359); Raizada and Grossberg 2001; Grossberg and Versace 2008; Brown et al. 2004; Grossberg and Pearson 2008; Grossberg and Kazerounian 2011 |
| Kazerounian and Grossberg 2014 (1.12.330) | partly | Constants E, F, L and H of Eq. 6 unprinted, so the equation is incomplete; input gain 0.01 in Eq. 2 and 0.1 on p. 10; J = 1 undefined in the p_|J| formula and in Eq. 8; no method or step | Values or a fitting procedure for E, F, L and H; an integrator and step size; a dynamic ART reset, which the paper leaves algorithmic |
| Magnuson 2015 (1.89.38) | not-a-model | TRACE equations unprinted; most TRACE constants and step unprinted; cARTWORD has no printed equations; features given only as a heatmap | McClelland and Elman 1986 (not in the collection); Strauss et al. 2007 (jTRACE); Grossberg and Kazerounian 2011 |
| Subagdja and Tan 2015 (1.89.6) | partly | Maximum activation I in Eq. 7 unprinted; number of decaying-search iterations; procedural reinforcement in prose only; contextualization by merging has no equation; premise-pair count in the Frank et al. design (p. 11) | Carpenter, Grossberg and Rosen 1991 (Fuzzy ART, Eqs. 2 to 5); Tan, Carpenter and Grossberg 2007; Tan 2007 |
| Grossberg and Kazerounian 2016 (1.12.316) | not-a-model | No equations; constants of cARTWORD, LIST PARSE, lisTELOS and TRACE missing; masking-field growth law in words only (p. 13); no integration method or step | Grossberg and Kazerounian 2011; Kazerounian and Grossberg 2014; Grossberg and Pearson 2008; Silver et al. 2011; Grossberg and Myers 2000; McClelland and Elman 1986 or McClelland et al. 2014 |
| Hawkins and Ahmad 2016 (1.12.516) | partly | p+ and p- given only as "typically less than 0.1"; p-- unvalued; initial permanence unprinted; theta "around 15" against 10 and 12; winner selection not written as an equation; false-match value 1.6e-18 does not follow from Eq. 1 (about 1.65e-15, p. 3) | Ahmad and Hawkins 2016 (Eq. 1 and model equations); Major et al. 2008, 2013 (parameters) |
| Grossberg 2018 (1.12.379) | not-a-model | No equation on pp. 1 to 50; no rate constant, weight, threshold, population size or step; learning laws for hemidiscs, masking-field growth, rehearsal wave and SNr gate absent; TELOS and lisTELOS saccade equations absent | CogEM and MOTIVATOR (Grossberg et al. 2008; Dranias et al. 2008 as cited, 1.12.395 dated 2007 in the collection); Brown et al. 1999; Grossberg and Schmajuk 1987 (READ); Cohen and Grossberg 1986, 1987; Cao et al. 2011 (ARTSCAN) |
| Grossberg 2019 (1.12.341) | not-a-model | Three inline relations only; no numerical value for any constant (G, rho, VAM gains); no step; no SOVEREIGN2 results | Bullock and Grossberg 1988 (VITE, 1.12.363 in the collection); Gaudiano and Grossberg 1991, 1992 (VAM); Bullock et al. 1993 (DIRECT); Carpenter et al. 1991, 1992 (1.12.275 and 1.12.254 in the collection); Grossberg and Pilly 2014 |
| Grossberg 2021 (1.12.301) | not-a-model | No numbered or displayed equations on pp. 1 to 17; no kernel weights, time constants, growth-rule constants or integration method | Masking Field growth-rule constants in Cohen and Grossberg 1986 and Grossberg 1987; equations for the layer 6-to-4 and layer 2/3 circuits in the companion articles |
| Grossberg 2021 (1.12.350) | partly | Most constants (A, B, C, D, E, F, H, K, L, M_k, Gamma_j, r, w, mu, nu) appear only as symbols; signal functions f_j, g_j and f_k are unspecified; no integration method, step size or input specification | Values for the constants and the rule that sets them (B = (n-1)C is a design constraint); signal function forms and the LTM target h_i; simulations deferred to later chapters |
| Grossberg 2021 (1.12.305) | not-a-model | No equations or numeric parameters; sign and kernel of most connections missing; time constants, threshold G_P, gains and VPA to FEF learning rule absent; no method | Grossberg 2018 (pART); Franklin and Grossberg 2017 (nSTART, 1.12.381 in the collection); MOTIVATOR; Brown, Bullock and Grossberg 1999; Huang and Grossberg 2010 (not in the collection); Grossberg, Hwang and Mingolla 2002 (1.12.371 in the collection) |
| Grossberg 2021 (1.12.378) | not-a-model | No numbered or displayed model equations; no parameter value; no method or step (no simulation reported); wiring in words and schematics | Grossberg 1967 to 1968 memory equations; Carpenter and Grossberg 1987a (ART results) |
| Grossberg 2021 (1.12.394) | partly | Survey of cited models, so no single equation set is given; w, u_1, u_i, phi, u_inf, M and theta_k unvalued; rehearsal-wave and self-inhibition constants absent | Bullock and Grossberg 1988 (VITE); Gaudiano and Grossberg 1991, 1992 (VAM); Kazerounian and Grossberg 2014; Grossberg and Myers 2000; Boardman et al. 1999 (PHONET); Brown et al. 1999, 2004 (TELOS); Silver et al. 2011 |
| Grossberg 2022 (1.12.403) | not-a-model | Shunting equations cited, not written; learned-weight laws, masking-field growth, strip-map kernels, SpaN signal function and polyvalent gate absent; no step or constants | Grossberg 1973; Grossberg 1978a; Cohen and Grossberg 1986, 1987; Ames and Grossberg 2008 (1.12.372 in the collection); Grossberg and Repin 2003 |
| Grossberg 2023 (1.12.313) | no | No equation for any adaptive weight, learning law or activation dynamic, and no parameter value (only the unnumbered G-wave formulas of Figure 4); weight forms and learning rates unprinted; What and Where, ITp and ITa and Map Field equations absent; no unit counts | Hong and Grossberg 2004; Grossberg and Hong 2006; Grossberg and Pilly 2008 (MODE); Chang, Grossberg and Cao 2014 (ARTSCAN Search); Carpenter et al. 1992 |
| Grossberg 2025 (1.12.321) | no | No numbered equations on pp. 1 to 22; no parameters; no connection signs or kernels for ChatSOME stages; not implemented or tested | Grossberg 2023; Grossberg 2021b; Grossberg and Huang 2009; Huang and Grossberg 2010; Grossberg and Pilly 2012, 2014 |
| Grossberg 2025 (1.12.405) | partly | No circuit of its own; no numeric value for any rate or membrane constant; signal functions and conductances named but not in closed form; meaning of H, K and L unstated | Grossberg 1968, 1973; Cao and Grossberg 2012 (1.12.438, a Neural Networks paper listed as in press, with no year in its record; the catalog gives 2012) |

## What the family leans on

The works below are the ones the family's records most often need for equations or values. Counts are the number of records that name the work in their needs or builds-on lists.

Grossberg 1978a and 1978b (Item-and-Order working memory, the LTM Invariance Principle, the Normalization Rule) is named by 23 records, including 1.12.271, 1.12.313, 1.12.379, 1.12.394 and 1.12.403. The collection holds one 1978 Grossberg record, 1.12.326, "Communication, memory, and development". The record does not show whether it is one of 1978a, b or e, so the match is not settled.

Cohen and Grossberg 1986 and 1987 (the masking field) are named by 23 records. Both are in the collection as 1.12.303 and 1.12.322.

Houghton 1990 is named by several records, including 1.12.330 and 1.12.379, which both compare it. It is not in the collection.

Gaudiano and Grossberg 1991 (the VAM model, DODOG and ERG, and the nonmonotonic habituation term) is named by six or more records, including 1.12.311, 1.12.398, 1.12.400 and 1.12.341. It is not in the collection.

Grossberg 1973 (shunting equations and the winner-take-all equation) is named by 66 records, including 1.12.256, 1.12.302, 1.12.403, 1.12.405 and 1.12.530. It is not in the collection.

Bradski, Carpenter and Grossberg 1994 (STORE) is named by 21 records and is in the collection as 1.12.271.

Brown, Bullock and Grossberg 2004 (TELOS) is named by 10 records. The collection holds it as 1.12.388, which the title list dates 2003.

Grossberg and Repin 2003 (SpaN, the representation of multi-digit numbers) is named by 8 records and is in the collection as 1.12.346.

Grossberg and Pearson 2008 (LIST PARSE, 1.12.454) is in the collection. The 2006 records 1.12.398 and 1.12.455 carry the same circuit.

Grossberg and Myers 2000 (ARTWORD) is named by several records. The collection holds it as 1.12.389 and 1.12.460, which the title list dates 1999.

Henson et al. 1996 and Tan and Ward 2000 are named by three records for their data. Neither is in the collection. Henson 1998 (1.12.498) is in the collection, but it is a different paper.

Repp et al. (1978), the data under the ARTWORD fit, is not in the collection. McClelland and Elman 1986 (TRACE) and Page and Norris 1998 are not in the collection either.

Carpenter and Grossberg 1987 (ART 1) is in the collection as 1.89.21. The 1985 and 1986 matching papers the family cites do not appear in the title list.

Tan, Carpenter and Grossberg 2007 (fusion ART, 1.89.29) is in the collection and is the paper that proposes fusion ART.

Averbeck et al. 2002 (1.89.4), the monkey copying data that 1.12.398 simulates, is in the collection.

## Corrections and disagreements

Grossberg 1984 (1.12.297) criticizes McClelland and Rumelhart 1981, Rumelhart and McClelland 1982, Schneider and Shiffrin 1977, and Shiffrin and Schneider 1977.

Grossberg and Stone 1986 (1.12.335) corrects Mandler 1980 and compares Mandler et al. 1982 with its own account. Section 14 says the Mandler familiarity model violates limit Properties 12 and 13 (PDF p. 24).

Grossberg 1987 (1.12.399) says the learned-inhibitory-chain account of Estes is unstable under real-time learning (PDF pp. 3 to 4).

Grossberg, Boardman and Cohen 1997 (1.12.311) is the variable-rate speech categorization paper, and it builds on the masking-field and working-memory papers named above.

Bradski, Carpenter and Grossberg 1992 (1.12.256) says a larger B gives a more gradual primacy gradient (p. 5). The page gives no proof and no cited reference for this (PDF p. 5). Bradski et al. 1994 (1.12.271) derives the STORE 2 bow position from its steady-state equations (eqs 5 to 23, pp. 5 and 6), and gives the STORE 0 duration dependence only as an argument.

Grossberg and Pearson 2006 (1.12.398) and 2006 (1.12.455) disagree on fitting. 1.12.398 says three free parameters, fitted to one task, simulate the serial and free recall data (PDF p. 40). 1.12.455 says the same circuit quantitatively simulates the list-length and delay data (PDF p. 54). 1.12.455 also fits an output threshold of 0.165 to free recall (PDF pp. 49 and 53) and says the same value was set for serial recall. Neither record reconciles the two readings.

Grossberg and Pearson 2008 (1.12.454) has a partly verdict. Its blocker list names an unsettled human b (0.7 in eq. 3 and A.3, 0.2 in Table 3), an unsettled monkey b (2.3 in A.3, 2 in Section 5.11), three conflicting noise values and an unstated integration step.

Grossberg and Myers 1999 (1.12.389) has its chunk inhibition rule in two forms: |K|(|K intersect J|+1) in Appendix A and |K|(|K intersect J|) in Appendix B. The Appendix A text (PDF p. 62) cites the +1 form, and the parameters for all simulations in Appendix B (PDF p. 63) give the form without +1. 1.12.389 and 1.12.460 both read the simulations as using the Appendix B form, so the two records agree.

Magnuson 2015 (1.89.38) disputes Grossberg and Kazerounian 2011 (1.12.302). It holds that the TRACE failures came from poor analogs of noise and silence, and that with spliced noise or zeros TRACE gives greater early activation to noise-replaced phonemes. Grossberg and Kazerounian 2016 (1.12.316) reports that silence-replaced phonemes can rank above noise-replaced ones in TRACE (p. 18). The two papers use different inputs, so their results do not settle which analog of silence and noise is right.

Grossberg and Kazerounian 2016 (1.12.316) answers Magnuson's claim that cARTWORD cannot represent repeated elements. It points to Item-Order-Rank coding and a three-level hierarchy (p. 14). The hierarchy is shown in a figure and not simulated, so the answer is a proposal.

Two records disagree with themselves. Palma et al. 2012 (1.12.530) states AHP sign rules on p. 5 that conflict with its unit changes on p. 16. Grossberg 2021 (1.12.305) gives a MOTIVATOR prediction on p. 4 that its CogEM attribution on p. 6 does not reconcile.

Grossberg 2021 (1.12.394) has three internal conflicts. The delays in Figure 12.6 differ between the text (300, 100 and 30 ms) and the caption (50 or 100 ms). The printed t = 4 entry of the algebraic table in Figure 12.39 conflicts with the shunt rule on the same panel. The caption of Figure 12.49 cites Figure 12.68, which is a mismatch figure.

Hawkins and Ahmad 2016 (1.12.516) prints a false-match value of 1.6e-18 at s = 20 that does not follow from its Equation 1; a recomputation from that equation gives about 1.65e-15 (p. 3).

## Open points

Grossberg 1984 (1.12.297) has a catalog year of 1991 and a printed year of 1984. The record uses 1984.
Grossberg and Myers 1999 (1.12.389) has a catalog year of 2000, and 1999 in the title list and from the manuscript dates. The text gives January 1999, revised October 1999, and "in press".

The LIST PARSE records differ on year. 1.12.398 is dated 2006 in its record and 2008 in the catalog. 1.12.454 is dated 2008 from report number TR-08-002 and carries a submission date of April 2006. The records do not settle which year to use.

The LIST PARSE fitting conflict between 1.12.398 and 1.12.455 is unreconciled, as described above.

The title list holds 1.12.354 under the "Context-Sensitive Binding" title, dated 2001. The catalog entry for 1.12.456 carries the filename stem as its title and no author or year; the paper's text gives July 2000. The "Towards a theory of the laminar architecture of cerebral cortex" paper by Raizada and Grossberg, submitted to Cerebral Cortex, is held as the December 2001 technical report (CAS/CNS-01-12) under three tumblers: 1.12.461, 1.12.500 and 1.12.528. None of the three records says whether it was published, or whether it is the work the LAMINART references cite as Raizada and Grossberg 2003. The records do not say which of these tumblers the LAMINART references point to.

The 1978 source for the LTM Invariance Principle and Normalization Rule is not in the collection as a matching title. 1.12.326 has a different title.

The wiring of ChatSOME is not settled. The sign and kernel of each connection are not stated in 1.12.313 or 1.12.321, and the Figure 11 caption in 1.12.313 names no inhibitory link.

In 1.12.403, the Figure 2 caption says ARTSTREAM explains and simulates the continuity illusion, but the page prints no simulation output.

In 1.12.405, the index forms of the transmitter gates differ between Figures 7 and 8. Figure 3 is called a schematic in the text and data in its caption.

In 1.12.394, the printed S_i product runs from r = m, where the LTM table and the prose suggest r = m+1. The printed form is used here.

In 1.12.378, the years of Edelman and Tononi differ on p. 48.

The record for Cao and Grossberg (1.12.438) gives no publication year: the text says "in press", with a submission date of December 2010 and a revision date of October 2011. The catalog gives 2012. The spiking review (1.12.405) cites it, and its title and summary give the rate-to-spiking conversion method that the review describes.

The ARTSCENE Search paper, Huang and Grossberg 2010, is not found in the collection. 1.12.321 cites it as a source, and 1.12.305 cites it in its list of models the chapter builds on.

## Bearing on lamina

The family touches lamina's packages as follows. Packages are named as in the lamina CLAUDE.md.

kernel: the shunting on-center off-surround and the sigmoid signal with quenching threshold appear in 1.12.335, 1.12.399, 1.12.373 (p. 3), 1.12.378 (pp. 7 to 9, 12 to 13) and 1.12.405 (pp. 11, 20). 1.12.399 prints the shunting forms with its constants unvalued. 1.12.405 names the signal functions without closed forms.

pathway: the habituative transmitter gate and the gated steepest-descent long-term memory law appear in 1.12.311, 1.12.389, 1.12.460, 1.12.302 (p. 13) and 1.12.405 (p. 12). The spiking review (1.12.405) names the gate and the law on p. 12, but its constants are absent, and the gate's index forms differ between its Figures 7 and 8.

layer: the laminar layer 4, layer 6 and layer 2/3 assignment of LIST PARSE appears in the equations of 1.12.455 (Equations 2, 5, 7 to 10). 1.12.414, which also describes the layer 6 to layer 4 loop, prints no kernel forms or weight extents for the layer 6 to 4 and layer 2/3 interactions.

cartword: 1.12.302 (cARTWORD) prints equations, with an apparent misprint in Eq. 14 (Z^(I,X) on the right where the left side is Z^(I,Y); the page does not say which is meant). 1.12.316 and 1.89.38 print no cARTWORD equations. The membrane constants and the A, B and C of Eq. 3 are missing in 1.12.302.

listparse: LIST PARSE in 1.12.398, 1.12.455 and 1.12.454, with the chunk field in 1.12.330 and the item-order working memory in 1.12.404 and 1.12.316. 1.12.454 has a partly verdict, and its blockers are the values the port has to choose.

kg14: the Item-and-Order working memory and the masking field of list chunks appear in 1.12.399, 1.12.330, 1.12.302 and 1.12.379. No record gives a complete set of numeric masking-field constants. 1.12.303 leaves the developmental contact probability and the population count unvalued, and 1.12.330 leaves E, F, L and H of Eq. 6 unvalued.

laminart: LAMINART's folded feedback and the layer 6 to layer 4 loop appear in 1.12.323, 1.12.414, 1.12.344, 1.12.373 and 1.12.320. None of them prints LAMINART's kernels, so the laminart package cannot be checked against this family alone.

match: the ART matching rule appears in 1.12.399 (pp. 56 to 58), 1.12.311 (PDF p. 17), 1.12.373 (p. 6) and 1.12.378 (p. 38), and mismatch reset appears in those four and in 1.12.297 (p. 14), which describes it in words. 1.12.405 (pp. 16 to 17) mentions match and mismatch only as gamma and beta rhythms. Of these, only 1.12.311 prints a match equation (Eq. 12, with a norm-ratio conflict). The others describe the match in words, and 1.12.399 prints the expectancy that the match compares (p. 56). Mismatch reset is simulated in 1.12.311 (Figure 18), and resets are counted in the supervised run of 1.12.330 (Section 7.3, Figures 13 and 14). Grossberg and Myers 1999 (1.12.460) describes mismatch reset without simulating it.

learning: the habituation law appears in 1.12.311, 1.12.330 and 1.12.405. The instar law for the adaptive filter appears in 1.12.330 (Equation 12) and 1.12.454 (Equation 6), and the outstar law in 1.12.454 (Equation 8). 1.12.405 names outstar sampling in the avalanche (p. 8, Figure 5, conceptual) and prints no outstar law. 1.12.311 includes no adaptive weights. 1.12.330 learns the filter in real time, but 1.12.454 (2008) already has on-line instar learning of the same weights, so 1.12.330 is not the first. Its Equation 6 is printed in full, with leading factor 4; the values of E, F, L and H are not given.

Not touched: lightness. No record in the family uses the lightness front end. Fillingin is named but not used: 1.12.323 names boundary completion and surface filling-in (FACADE), and 1.12.373 names bipole grouping with surface filling-in (p. 14). Both are cited without equations, and the sequence records do not depend on them.

## Papers in the family, by year

1984 Grossberg, 1.12.297
1986 Cohen and Grossberg, 1.12.303
1986 Grossberg and Stone, 1.12.335
1987 Grossberg, 1.12.399
1992 Bradski, Carpenter and Grossberg, 1.12.256
1994 Bradski, Carpenter and Grossberg, 1.12.271
1994 Page, 1.12.468
1996 Hartley and Houghton, 1.12.497
1997 Grossberg, Boardman and Cohen, 1.12.311
1998 Henson, 1.12.498
1999 Grossberg and Myers, 1.12.389
1999 Grossberg and Myers, 1.12.460
2000 Grossberg, 1.12.323
2002 Averbeck, Chafee, Crowe and Georgopoulos, 1.89.4
2003 Grossberg, 1.12.356
2006 Grossberg and Pearson, 1.12.398
2006 Grossberg, 1.12.414
2006 Grossberg and Pearson, 1.12.455
2007 Grossberg, 1.12.320
2007 Grossberg, 1.12.344
2007 Gnadt and Grossberg, 1.12.400
2008 Gnadt and Grossberg, 1.12.328
2008 Grossberg and Pearson, 1.12.454
2010 Bohland, Bullock and Guenther, 1.89.3
2011 Grossberg and Kazerounian, 1.12.302
2011 Silver, Grossberg, Bullock, Histed and Miller, 1.12.404
2012 Palma, Grossberg and Versace, 1.12.530
2012 Wang, Subagdja, Tan and Starzyk, 1.89.5
2013 Grossberg, 1.12.373
2014 Kazerounian and Grossberg, 1.12.330
2015 Magnuson, 1.89.38
2015 Subagdja and Tan, 1.89.6
2016 Grossberg and Kazerounian, 1.12.316
2016 Hawkins and Ahmad, 1.12.516
2018 Grossberg, 1.12.379
2019 Grossberg, 1.12.341
2021 Grossberg, 1.12.301
2021 Grossberg, 1.12.350
2021 Grossberg, 1.12.305
2021 Grossberg, 1.12.378
2021 Grossberg, 1.12.394
2022 Grossberg, 1.12.403
2023 Grossberg, 1.12.313
2025 Grossberg, 1.12.321
2025 Grossberg, 1.12.405
