# Grossberg, Learning to Attend, Recognize, and Predict the World (Chapter 5), segment 3 of 4

tumbler: 1.12.390    segment 3 of 4    PDF pages 35 to 51 (printed pages 218 to 234)
Text layer: segment_text, read in full (through PDF page 51, which ends mid-sentence at "the LIST PARSE model"; the sentence continues in segment 4).
Page views: all 17 pages rendered at 130 dpi; pages 36 and 37 (displayed inequalities) and 49 re-rendered at 200 dpi. No bibliography pages in this segment.

## Scope

PDF pages 35 to 51 (printed pp. 218 to 234) of Chapter 5. The section headings as printed, with PDF pages:

- Both concrete and abstract categories emerge from minimax learning (35, 36)
- Mismatch-mediated memory search and resonance together stabilize learned memories (36)
- Novelty, vigilance control, and task-selective learning of concrete and abstract categories (36)
- Vigilance is computed in the orienting system (36, 37)
- Balancing between the remembered past and the anticipated future (37)
- Minimax learning via match tracking: Learning the most general predictive categories (38)
- Multiple applications of ART to large-scale problems in engineering and technology (39, 40)
- Learning resonant hierarchies of grandmother cohorts (40, 41)
- Vigilance control by match tracking during learning of the alphabet (41, 42)
- Catastrophic forgetting without the top-down ART Matching Rule (42, 43)
- Statistical hypothesis testing and decision making in a nonstationary world (43, 44)
- Memory consolidation, amnesia, and lesions of amygdala, hippocampus, and neocortex (44, 45)
- Learning of fuzzy IF-THEN rules by a self-organizing ART production system (45)
- Additional brain data about attentive category learning and orienting search (46)
- Gamma and beta oscillations during attentive resonance and mismatch reset (46, 47)
- Beta oscillations in the deeper layers of visual cortex (47, 48)
- Beta oscillations during spatial attention shifts in the frontal eye fields (50)
- Beta oscillations during the learning of hippocampal place fields in novel environments (50, 51)
- Inverted-U in beta power through time during hippocampal place cell learning (51)
- The gamma-beta dichotomy described in terms of encoding and default states (51)
- Gamma and beta oscillations regulate working memory dynamics (51, continues)

This part sets out the ART account of how a learning system trades generalization against discrimination. Vigilance is a single parameter that decides how close a match must be before a category resonates. Most of the segment is argument and review: the vigilance mechanism, match tracking, benchmark applications, catastrophic forgetting, the link between ART and statistics, memory consolidation, and a run of neural data on gamma and beta oscillations that the author reads as evidence for the ART matching cycle.

## Content by section

**Both concrete and abstract categories emerge from minimax learning (pp. 35-36).** Rule-and-exceptions models (Nosofsky and colleagues) and prototype models are contrasted with ART, which learns prototypes on-line rather than having the experimenter define them. ART learns critical feature patterns X* in both bottom-up and top-down LTM traces. The minimax principle: maximize generalization while minimizing predictive error (Bradski and Grossberg, 1995; Carpenter and Grossberg, 1987a, 1987b; Carpenter, Grossberg and Reynolds, 1991; Carpenter et al., 1992). The argument is that a single world category would compress memory too far, and more than one category is needed to discriminate.

**Mismatch-mediated memory search and resonance (p. 36).** A mismatch too large at F1 resets the active F2 category and starts a memory search. Attentional focusing stops irrelevant features eroding learned prototypes. Resonance maintains and synchronizes matched STM activity so that LTM learning can occur.

**Novelty and vigilance control (p. 36).** Whether resonance occurs depends on the novelty the network tolerates. Carpenter and Grossberg (1987a) defined the acceptance criterion as vigilance control. High vigilance gives concrete, exemplar-like prototypes; low vigilance gives abstract prototypes. Vigilance can vary with task, so one ART system can learn both kinds.

**Vigilance is computed in the orienting system (pp. 36-37).** Vigilance rho multiplies the bottom-up input I to orienting system A (gain). Its net input to A is compared with the inhibition from the attentional focus X*. The author states that rho is always at most 1 when X* equals I, so the orienting system stays quiet before top-down feedback arrives. A small X* (a poor match) makes the net input positive and triggers a burst of arousal and a search. The text gives a rule of thumb: a larger vigilance or a smaller match ratio |X*|/|I| makes resonance harder. Figure 5.29 (p. 37) restates the two criteria.

**Balancing the remembered past and the anticipated future (p. 37).** Recognition of friends over years is the example of prototype refinement. Stability is described as a controlled, dynamic form of stability, which the author names the stability-plasticity dilemma. Vigilance control lets an ART system overcome the combinatorial explosion of classical exemplar models and the inability of classical prototype models to learn individual exemplars.

**Minimax learning via match tracking (p. 38).** After a predictive error, the mismatch raises vigilance just above the match between the input and the current prototype. This is a patented process by Carpenter and Grossberg (1991, 1992). Match tracking realizes a minimax rule: it maximizes generality while minimizing predictive error, locally and on every trial. The initial vigilance baseline is the lowest level that led to predictive success in the past, which the author links to overgeneralization in young children (Chapman et al., 1986; Clark, 1973; Smith et al., 1985; Smith and Kemler, 1978; Ward, 1983). Figure 5.30 (p. 38) shows the prediction-then-disconfirmation sequence. Figure 5.31 (p. 38) shows Fuzzy ARTMAP linking an ART_a and an ART_b through a map field, with match tracking in ART_a.

**Complementary computing (p. 39).** Vigilance control depends on the complementary attentional and orienting systems. The author says a vigilance concept could not easily be realized without them. The author also says the network learns the level of abstractness without the level being programmed or explicitly represented. Two networks, ART_a and ART_b, can each know a predictive error without knowing which category caused it.

**Multiple applications (pp. 39-40).** The author lists benchmark and application domains (airplane parts, sonar and radar, medical and satellite imagery, mobile robots, nuclear plants, cancer diagnosis, sleep apnea, gene expression, and others) and cites several ART algorithms: Default ARTMAP (Amis and Carpenter, 2007; Carpenter, 2003), ART 1, ART 2, fuzzy ART (Carpenter and Grossberg, 1987a, 1987b; Carpenter, Grossberg and Rosen, 1991), ARTMAP and fuzzy ARTMAP (Carpenter et al., 1992; Carpenter, Grossberg and Reynolds, 1991), distributed ARTMAP (Carpenter, 1997; Carpenter, Milenova and Noeske, 1998), ARTMAP Information Fusion (Carpenter, Martens and Ogas, 2005; Carpenter and Ravindran, 2008; Parsons and Carpenter, 2003), Self-supervised ART (Amis and Carpenter, 2010) and Biased ART (Carpenter and Gaddam, 2010). A long reference list of applications follows (Akhbardeh et al., 2007 to Zhang and Kezunovic, 2007). Wunsch's group is named, with the Neural Networks special issue of December 2019 (Wunsch, 2019; da Silva, Elnabarawy and Wunsch, 2019, 2020). No numbers of performance are given here beyond the Figure 5.33 and 5.34 values.

**Grandmother cohorts (pp. 40-41).** Grandmother cells (the Wikipedia definition is quoted) are set against distributed coding. The author asks how distributed a category must be to predict outcomes, and answers "in general, No" by citing distributed ARTMAP. Cited neurophysiology: Desimone et al., 1992 (distributed face coding); Hasselmo et al., 1989 (expression cells in the superior temporal sulcus, identity cells on the inferior temporal gyrus). The author proposes a grandmother cohort: a distributed network of compressed categories that represents an object or event, as part of bound states in resonant hierarchies. He describes this as a research direction, not a result.

**Vigilance control during learning of the alphabet (pp. 41-42).** This is the ART 1 letter-learning simulation from Carpenter and Grossberg (1987a). Input letters are presented directly to the classifier. Figure 5.32 (p. 41) shows two vigilance settings. At 0.5 (column a) the first 20 letters form 4 categories, with category 1 covering A, B, C, D and category 2 covering E, G, H. At 0.8 (column b) the same 20 letters form 9 categories, and C is no longer lumped with A and B. The author notes that this figure uses unsupervised learning without match tracking. He concludes that vigilance alone sets how concrete or abstract the categories are. Arousal bursts during search reset mismatched categories (Figure 5.19c-d, from earlier in the chapter).

**Catastrophic forgetting without the ART Matching Rule (pp. 42-43).** In the 1987 article, infinitely many input sequences are shown to cause catastrophic forgetting when top-down expectations that obey the ART Matching Rule are removed. Figure 5.35 (p. 43) gives the sequence conditions. Four patterns in the order ABCAD suffice, and a subset prototype is recoded as a superset prototype (superset recoding). Figure 5.36 (p. 43) is the simulation: column (a) shows oscillating recoding and forgetting without the rule; column (b) shows stable coding once the rule is restored. Figures 5.33 (p. 42) and 5.34 (p. 42) show early ARTMAP benchmarks with match tracking, against competing methods.

**Statistical hypothesis testing in a nonstationary world (pp. 43-44).** The ART cycle of hypothesis testing and category learning is described in probabilistic language: self-normalization as a probability postulate, reset as conditioning on rejection of a hypothesis, learning as updating priors. The author contrasts ART with statistical learning. Fast learning in ART does not cause catastrophic forgetting, and slow learning in ART does not mix unique events with similar common ones. ART is described as deterministic for mean activities, with cellular noise allowed (mean-field equations, Method of Minimal Anatomies, Grossberg 1964 Theory of Embedding Fields). The author says ART direct access solves the local minimum problem that back propagation and Deep Learning do not solve.

**Memory consolidation and amnesia (pp. 44-45).** Corticohippocampal interactions are the first example of consolidation given by ART. Figure 5.19 may be mapped onto cortex (F1 may represent V4, F2 a higher region such as inferotemporal cortex, A a part of hippocampus). Carpenter and Grossberg (1993) proposed that hippocampal ablation may cause medial temporal amnesia. A second, cognitive-emotional consolidation process is attributed to amygdala, thalamus and orbitofrontal lesions at different times. The nSTART model (Franklin and Grossberg, 2017; Figure 5.37, p. 45) is cited; it is a macrocircuit with thalamus (sensory cortex), prefrontal cortex, amygdala, hippocampus, pontine nuclei and cerebellum, and BDNF in hippocampus. Its data are said to be discussed in Chapters 13 and 14.

**Fuzzy IF-THEN rules and explainability (p. 45).** Fuzzy ARTMAP weights can be translated into fuzzy IF-THEN rules, with the tolerance for variability in each rule. The author uses this to argue that ART is a self-organizing production and rule-discovery system. He cites the DARPA XAI program (quoted at length, with the web address as printed) and says the problem is unsolved in traditional AI.

**Additional brain data (p. 46).** Brincat and Miller (2015) found PFC (category learning) and HPC (mismatch, feedback) spiking, with the quoted claim that PFC supports rapid associative learning and HPC guides neocortical plasticity through oscillatory synchrony. The author ties this to older hippocampal novelty work (Sokolov, 1968; Vinogradova, 1975; Deadwyler, West and Lynch, 1979; Deadwyler, West and Robinson, 1981; Otto and Eichenbaum, 1992).

**SMART: laminar spiking hierarchy (pp. 46-47).** SMART (Grossberg and Versace, 2008; Figure 5.38, p. 47) is a laminar cortical hierarchy of spiking neurons with non-decremental spikes, built on LAMINART models. A good match produces gamma oscillations (20-70 Hz) across attended cells (Figure 5.40). A big mismatch produces slower beta oscillations (4-20 Hz), with STDP disabled at that frequency. The author cites experiments on gamma and attention (Fries, Reynolds, Rorie and Desimone, 2001; Engel, Fries and Singer, 2001; Fries, 2009) and order-preserving limit cycles from Grossberg (1976a, 1976b, 1978a). STDP is maximal when pre- and postsynaptic cells fire within 10-20 ms (Traub et al., 1998; Wespatat et al., 2004; Levy and Steward, 1983; Markram et al., 1997; Bi and Poo, 2001).

**Mismatch reset sequence (pp. 47-48).** Figure 5.39 (p. 48) gives the predicted reset chain. A big mismatch in LGN/V1-V4 activates the nonspecific thalamus, which broadcasts arousal to layer 1. Layer 5 cells respond, layer 6 relays the burst to layer 4, and habituative transmitters gate that signal, so layer 4 is reset. Vigilance is raised by acetylcholine from the nucleus basalis of Meynert. Figure 5.41 (p. 49) summarizes the predicted sequence as panels (a) to (c) and compatible data (d). The author says the reset begins in deeper visual layers.

**Beta in the deeper layers of visual cortex (pp. 48-49).** Buffalo et al. (2011) found more gamma in superficial and more beta/alpha in deep layers of V1, V2 and V4 (Figure 5.42, p. 50; alpha 6-16 Hz, included in the beta range). The author states two open tests, the novelty test on p. 49 and the desynchronization test on p. 50: whether more novelty raises beta; and whether superficial and deep layers synchronize during resonance and desynchronize during reset. The second test relies on Yazdanbakhsh and Grossberg (2004), which predicted interlaminar feedback synchrony, and Grossberg (1999), which proposed intracortical loops.

**Frontal eye fields (p. 50).** Buschman and Miller (2007) found beta during spatial attention shifts in FEF; Miller and Buschman reanalyzed the data aligned to attention shifts. The author treats this as support.

**Hippocampal place fields (pp. 50-51).** Berke, Hetrick, Breck and Greene (2008) recorded beta during place-cell learning in novel environments in rats. The author explains the data with Grossberg (2009a): broadly distributed, large top-down weights initially, pruned by mismatch-driven reset. The result is an inverted-U in beta power over time (Figure 5.42 plots only the Buffalo et al. (2011) V1 recordings. Its label also names Berke et al. (2008, hippocampus) as a source, but no Berke trace is plotted; the Berke result is given in text, pp. 50-51).

**Gamma-beta dichotomy and working memory (p. 51).** Four implications are listed: bursts, inverse timing, gamma bursts encode information, higher gamma spiking rate in resonance. Lundqvist et al. (2016), with Brincat, Buschman and Miller, report these in PFC and FEF working memory recordings; the author reinterprets their "default state" account. He notes that temporal order is needed for working memory and defers to Chapter 12. Later work on gamma in superficial layers and beta in deep layers of frontal circuits (Miller lab) is said to fit LIST PARSE, continued in segment 4.

## Architecture and mechanisms

- F1, F2, orienting system A, and the attentional focus X* (Figure 5.19 from earlier in the chapter; pp. 36-37).
- Top-down LTM traces that focus attention (p. 35); bottom-up LTM traces that select F2 categories (p. 35).
- Vigilance rho as a gain on I into A (pp. 36-37, Fig. 5.29).
- Match tracking, a vigilance increase after predictive error (p. 38, Fig. 5.30).
- Fuzzy ARTMAP map field linking ART_a and ART_b, with match tracking in ART_a (p. 38, Fig. 5.31).
- Superset recoding as the failure mode when the ART Matching Rule is absent (pp. 42-43, Figs 5.35-5.36).
- Gated dipole antagonistic rebound inside ART circuits (p. 49, Figure 1.14 referenced).
- nSTART macrocircuit: thalamus (sensory cortex), prefrontal cortex, amygdala, hippocampus, pontine nuclei, cerebellum; BDNF-bolstered adaptive timing in hippocampus (p. 45, Fig. 5.37).
- SMART spiking laminar hierarchy: layers 1, 2/3, 4, 5, 6, 6', 6'' in higher and first-order cortex; first-order and second-order thalamus (pulvinar), LGN, thalamic reticular nucleus, nonspecific thalamic nucleus (p. 47, Fig. 5.38).
- Mismatch reset chain: nonspecific thalamus, nucleus basalis of Meynert (ACh), layer 1 arousal, layer 5 dendritic spikes, layer 6 to layer 4 via habituative transmitters (pp. 48-49, Figs 5.39, 5.41).
- Gamma (20-70 Hz) for match; beta (4-20 Hz) for mismatch, with STDP disabled at beta (pp. 46-47, Fig. 5.40).

## Equations

No numbered equations appear in this segment. The displayed or inline relations on the pages are listed here.

| Label as printed | What it defines | Equation (from image) | Variables | PDF page |
|---|---|---|---|---|
| none (inline, p. 36) | memory search prevented, resonance allowed | ρI − X* <= 0 | as above | 36 |
| none (Fig. 5.29 callout, "resonate and learn") | resonance criterion | rho\|I\| - \|X*\| <= 0 | rho vigilance; I input; X* F1 attentional focus | 37 |
| none (Fig. 5.29 callout, "reset and search") | reset and memory-search criterion | rho\|I\| - \|X*\| > 0 | as above | 37 |
| none (inline, p. 37) | rewrite of the reset criterion as a threshold on rho | rho > \|X*\| \|I\|^-1 | ratio of matched features in X* to features in I | 37 |
| none (inline, p. 37) | match ratio that makes resonance harder | \|X*\| \|I\|^-1 | as above | 37 |
| none (Fig. 5.35, "CODE INSTABILITY INPUT SEQUENCES") | set conditions for an unstable input sequence | D subset C subset A; B subset A; B intersect C = empty; \|D\| < \|B\| < \|C\| | D, B, C, A feature sets; \|E\| number of features in E | 43 |
| none (Fig. 5.35, same box) | presentation order that causes catastrophic forgetting with the rule off | ABCAD | input patterns A, B, C, D | 43 |

## Parameters

| Symbol or item | Value | Units | Page | Where used |
|---|---|---|---|---|
| rho (vigilance) | 0 to 1 implied; rho <= 1 when X* = I | none | 37 | orienting system A criterion |
| rho, Fig. 5.32 column (a) | 0.5 | none | 41 | letter-learning simulation, 4 categories from 20 letters |
| rho, Fig. 5.32 column (b) | 0.8 | none | 41 | letter-learning simulation, 9 categories from 20 letters |
| letters presented | 20 (first 20 of the alphabet) | count | 41 | Fig. 5.32 |
| learning rate | "high" (stated, no value) | none | 41 | Fig. 5.32 |
| gamma band (match) | 20 to 70 | Hz | 46 | SMART simulation, Fig. 5.40 |
| beta band (mismatch) | 4 to 20 | Hz | 47 | SMART simulation, Fig. 5.40 |
| alpha band (Buffalo et al. 2011) | 6 to 16 | Hz | 49 | sits inside beta range, Fig. 5.42 |
| STDP window | 10 to 20 | ms | 46 | spike-timing relation |
| Database benchmark: ARTMAP on a training set an order of magnitude smaller, against machine learning | ARTMAP 100% correct; machine learning 90-95% correct | % correct | 42 | Fig. 5.33 |
| Medical database, statistical vs ARTMAP | 60% vs 96% | % correct | 42 | Fig. 5.33 |
| Letter recognition, genetic algorithm vs ARTMAP | 82% vs 96% | % correct | 42 | Fig. 5.33 |
| Backpropagation vs ARTMAP training | 10,000 to 20,000 vs 1 to 5 | epochs | 42 | Fig. 5.33 |
| Airplane inventory | 16 million parts, 1 million dimensions | count | 42 | Fig. 5.33 (Boeing CAD) |
| Site labels, AI expert system at 1 year | 80,000 of 250,000 corrected | count | 42 | Fig. 5.34 (AI expert system at 1 year vs ARTMAP at 1 day) |
| Vegetation classes | 17 | count | 42 | Fig. 5.34 |
| Site resolution, Expert vs ARTMAP | 230 m vs 30 m | m | 42 | Fig. 5.34 |

Note: the Fig. 5.33 values are as printed in the figure and are not checked against the original benchmark papers.

## Figures and tables

- Vigilance control callout (p. 37, unnumbered, the two criteria and the gain schematic). Schematic.
- Figure 5.29 (p. 37): vigilance as gain on inputs to the orienting system; schematic.
- Figure 5.30 (p. 38): predictive disconfirmation raises vigilance to trigger search; schematic, with the minimax outcome.
- Figure 5.31 (p. 38): Fuzzy ARTMAP with ART_a and ART_b and map field; schematic.
- Figure 5.32 (p. 41): letter-learning simulation (ART 1, unsupervised, no match tracking) at vigilance 0.5 and 0.8; simulation; reported as category counts and templates.
- Figure 5.33 (p. 42): early ARTMAP benchmark studies (database, medical, letter, backprop vs ARTMAP); reported results from earlier studies, not reproduced here.
- Figure 5.34 (p. 42): ARTMAP vs expert system natural-terrain maps (17 vegetation classes); data from the mapping application, reported as maps and figures of merit.
- Figure 5.35 (p. 43): code-instability input conditions and the ABCAD sequence; formula box.
- Figure 5.36 (p. 43): catastrophic forgetting vs stable coding with and without the ART Matching Rule; simulation.
- Figure 5.37 (p. 45): nSTART macrocircuit; schematic.
- Figure 5.38 (p. 47): SMART laminar spiking hierarchy; schematic.
- Figure 5.39 (p. 48): SMART hypothesis-testing and learning cycle with ACh; schematic.
- Figure 5.40 (p. 49): SMART simulation of gamma (match) and beta/theta (mismatch) with and without feedback; simulation, with Sillito et al. (1994) data panels.
- Figure 5.41 (p. 49): predicted sequence of interlaminar events. Panels (a) to (c) are schematics with their sources printed under them: (a) Larkum and Zhu (2002) and Williams and Stuart (1999); (b) Lund and Boothe (1975) and Gilbert and Wiesel (1979); (c) Grossberg (1972, 1976). Panel (d) is Larkum and Zhu (2002) data and simulation of dendritic stimulation firing layer 5.
- Figure 5.42 (p. 50): Buffalo et al. (2011) coherence in superficial (gamma) and deep (beta) layers; data, with Berke et al. (2008) and Buschman and Miller (2009) noted in the figure.

Figure count for this segment: 14 numbered figures (5.29 to 5.42) plus one unnumbered vigilance callout on p. 36.

## Simulations

1. Letter learning, Figure 5.32 (pp. 41-42). Protocol: ART 1 classifier, letters A to T presented in order, unsupervised, no match tracking, learning rate high. Parameter changes: vigilance 0.5 then 0.8. Reported: 4 categories at 0.5 (A to D, E, G, H); 9 categories at 0.8, with C split from A and B. Prototypes become more abstract over time at 0.5.
2. Catastrophic forgetting, Figure 5.36 (p. 43). Protocol: four input patterns in the order ABCAD, repeated, with the ART Matching Rule off (column a) and on (column b). Reported: oscillatory superset recoding and forgetting with the rule off; stable coding with the rule on.
3. SMART oscillations, Figure 5.40 (p. 49). Protocol: spiking laminar model; (a) Sillito et al. (1994) data and simulated traces for corticothalamic feedback on and off, (b) simulated match, (c) simulated mismatch. The caption names the match and mismatch panels (a) and (c); the panel labels say (b) and (c). Reported: gamma in the match case (b); theta and beta in the mismatch case (c). The text describes SMART simulations (p. 47) but gives no others in these pages.

## Claims, predictions, limits

Claims the author states on these pages:
- ART learns prototypes on-line, and vigilance control lets it learn concrete or abstract categories (pp. 35-37).
- Match tracking realizes a minimax learning rule locally on every trial (p. 38).
- ART direct access solves the local minimum problem that back propagation and Deep Learning do not (p. 44).
- Fast learning in ART does not cause catastrophic forgetting; many statistical learning rules do (p. 44).
- ART is a self-organizing rule-discovery system, and its learned rules explain its predictions (p. 45).
- All biological models in the book are explainable (p. 46, citing Grossberg 2020a).

Predictions the author states, with their status in the text:
- Interlaminar feedback synchronizes layers during match, and layers desynchronize during reset (p. 50). Open test.
- More novelty gives more beta (p. 49). Open test.
- A reset in deep layers produces beta; match produces gamma (pp. 47-49). Reported as supported by Buffalo et al. (2011), Buschman and Miller (2007, 2009), Berke et al. (2008), and Lundqvist et al. (2016).
- Beta power in place-cell learning shows an inverted-U over time (p. 51). Reported as the main finding of Berke et al. (2008) by the author's account.

Limits the author names: grandmother cohorts are an open research direction (p. 41); temporal order in working memory is not handled by the Lundqvist et al. account and is deferred to Chapter 12 (p. 51); the DARPA XAI problem is said to be unsolved in traditional AI (p. 45).

## Relations

Works the text says it builds on, extends, replaces or contrasts with, as printed:
- Rule-and-exceptions models (Nosofsky, 1984, 1987; Nosofsky, Kruschke and McKinley, 1992; Palmeri and Nosofsky, 1995): contrasted (p. 35). The printed name is "Krushke" in the text.
- Prototype and exemplar models: contrasted (p. 35).
- Carpenter and Grossberg (1987a, 1987b), ART 1, ART 2, fuzzy ART: built on (pp. 39-41).
- ARTMAP and fuzzy ARTMAP (Carpenter et al., 1992; Carpenter, Grossberg and Reynolds, 1991): built on (pp. 39, 42).
- Distributed ARTMAP (Carpenter, 1997; Carpenter, Milenova and Noeske, 1998): extends ARTMAP to distributed coding (p. 40).
- LAMINART models (p. 47): SMART is said to unlump LAMINART with spiking neurons.
- Back propagation and Deep Learning: contrasted for local minima (p. 44) and for absence of STM representations (p. 46); back propagation is named as the classic supervised model on p. 43.
- Statistical hypothesis testing, Bayesian decision rules: compared with ART (pp. 43-44).
- Grossberg (1964), Theory of Embedding Fields; Grossberg (1999) intracortical loops; Yazdanbakhsh and Grossberg (2004): built on (pp. 44, 49).
- Brincat and Miller (2015); Berke et al. (2008); Buffalo et al. (2011); Buschman and Miller (2007, 2009); Lundqvist et al. (2016): data that the author reads as supporting ART (pp. 46-51). Lundqvist et al. are contrasted (p. 51).
- Franklin and Grossberg (2017), nSTART: built on (p. 45).
- Hasselmo et al. (1989), Desimone et al. (1992): data used for grandmother-cohort argument (pp. 40-41).

## Forward and backward references

Backward (defined earlier, not in this segment):
- Figure 5.19 (F1, F2, orienting system A, X*, V, I; cited pp. 35-45). Earlier in Chapter 5. full_text lines 319 and 326 refer to "parameter rho in Figure 5.19"; the definition is in the earlier segment.
- Figure 1.14 (gated dipole antagonistic rebound, p. 48) and Figure 1.21 (IT categories, p. 42): Chapter 1, earlier in the book.
- Chapter 2 (the Theory of Embedding Fields monograph, p. 44).
- Figure 5.18 (competitive learning catastrophic forgetting, p. 43, caption): earlier in Chapter 5.
- Figure 2.3 (STDP timing, p. 46): earlier chapter.

Forward (used here, defined or developed later):
- Chapter 10 (laminar cortical circuits, p. 46-47; intracortical loops, p. 49).
- Chapters 13 and 14 (amnesia data, p. 45).
- Chapter 16 (place cell learning, p. 50).
- Chapter 12 (temporal order in working memory, p. 51).
- Figure 7.1 (habituative transmitters, p. 49): later chapter.
- LIST PARSE (p. 51, text continues in segment 4).

What later parts are said to depend on from here: the vigilance and match-tracking mechanism (pp. 36-38), the SMART reset chain (pp. 47-49), and the gamma/beta dichotomy (pp. 46-51). The text says the working-memory account in Chapter 12 extends the Lundqvist et al. discussion (p. 51).

## Page log

- page_view: p. 35 — printed 218, section "Both concrete and abstract categories emerge from minimax learning" (opening, two columns of prose; no figures)
- page_view: p. 36 — printed 219, sections "Mismatch-mediated memory search...", "Novelty, vigilance control..." and the start of "Vigilance is computed in the orienting system"; text only (rendered at 200 dpi)
- page_view: p. 37 — printed 220, "Vigilance callout" box with the two criteria and the Figure 5.29 schematic; "Balancing between the remembered past and the anticipated future" section; inline reset rewrite (rendered at 200 dpi)
- page_view: p. 38 — printed 221, "Minimax learning via match tracking" with Figure 5.30 (a, b) and Figure 5.31 (Fuzzy ARTMAP)
- page_view: p. 39 — printed 222, "Vigilance control depends upon complementary computing" and "Multiple applications of ART" (text only)
- page_view: p. 40 — printed 223, application reference list and "Learning resonant hierarchies of grandmother cohorts" (text only)
- page_view: p. 41 — printed 224, Figure 5.32 (alphabet learning, vigilance 0.5 and 0.8) and text on match tracking and the alphabet
- page_view: p. 42 — printed 225, Figure 5.33 (early ARTMAP benchmarks) and Figure 5.34 (vegetation maps); "Catastrophic forgetting without the top-down ART Matching Rule" text
- page_view: p. 43 — printed 226, Figure 5.35 (code instability formulas and ABCAD sequence) and Figure 5.36 (catastrophic forgetting simulation); "Statistical hypothesis testing" text begins
- page_view: p. 44 — printed 227, "Statistical hypothesis testing" (continued) and "Memory consolidation, amnesia..." start; text only
- page_view: p. 45 — printed 228, Figure 5.37 (nSTART macrocircuit) and "Learning of fuzzy IF-THEN rules" text
- page_view: p. 46 — printed 229, "Additional brain data" and "Gamma and beta oscillations during attentive resonance and mismatch reset" text; no figures
- page_view: p. 47 — printed 230, Figure 5.38 (SMART laminar hierarchy)
- page_view: p. 48 — printed 231, Figure 5.39 (SMART hypothesis-testing cycle with ACh)
- page_view: p. 49 — printed 232, Figure 5.40 (SMART oscillation simulation) and Figure 5.41 (a to d, layer 5 dendritic spikes, data and schematic)
- page_view: p. 50 — printed 233, Figure 5.42 (Buffalo et al. 2011 coherence); "Beta oscillations in the frontal eye fields" and hippocampal place field text
- page_view: p. 51 — printed 234, text only: inverted-U, gamma-beta dichotomy, working memory; segment ends mid-sentence

Bibliography pages in this segment: none. Every page of the segment is body text or figures; no references list begins before page 51.

## Segment check

Counted: no numbered equations in pp. 35 to 51. Displayed or inline relations on pages 36, 37 and 43 (the Figure 5.29 callout, the Figure 5.35 box, the inline inequalities and the ABCAD sequence) were checked against the page images. Parameter values in Figure 5.33 and 5.34 were checked against the images. Figure 5.40 and the Figure 5.42 mapping were checked against the image of p. 49.

Added: the inline inequality on p. 36, rho I - X* <= 0, as the "memory search prevented" row. The equation table had omitted it.

Corrected:
- Hippocampal ablation "causes" medial temporal amnesia changed to "may cause" (text p. 45 says "may cause").
- "Figure 5.19 is mapped onto cortex (F1 = V4 ...)" changed to a "may be mapped" statement (text p. 45 says "F1 may represent").
- Simulation 3 protocol: Figure 5.40 panel (a) is the Sillito et al. (1994) data for feedback on and off, not the match case; (b) is the simulated match (gamma), (c) the simulated mismatch (theta and beta).

Checked, no change: Figure 5.35 set conditions (D subset C subset A; B subset A; B intersect C empty; |D| < |B| < |C|), the two Figure 5.29 callout criteria, the Figure 5.33 values, the Figure 5.34 values and the page log for pp. 35 to 51.
