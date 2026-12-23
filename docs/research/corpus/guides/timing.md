# Timing family guide

## Scope

The timing family has 15 papers in the collection, dated from 1987 to 2022. One of them, Grossberg and Seidman (1.12.396), is the 2004 report that the literature cites as 2006: the text prints "Submitted: August 2004", the catalog gives 2006, and the record gives no year. The papers are ten model papers (nine of kind model, and Paine et al. 2004, 1.12.319, a model application), one review (Grossberg 2013, 1.12.373), and four theory papers whose own model has no printed equations: Gnadt and Grossberg 2008 (1.12.328), Grossberg 2019 (1.12.341), Grossberg and Seidman (1.12.396) and Grossberg 2022 (1.12.403).

The family covers the spectral timing circuit of Grossberg and Merrill 1992 (1.12.349), its use in cerebellar, hippocampal, basal ganglia and autism models, and the LIST PARSE laminar model of ordered list storage, which the records place in the same family. Two more papers on perceptual timing carry the family tag in their records, though neither uses the spectral timing circuit. Grossberg and Grunewald (1996, 1.12.494; the header gives 1996 and the catalog 1997) models temporal order judgments with a ring of fast-slow oscillators and argues that bipole coupling resynchronizes cell activities from one object after different processing speeds have desynchronized them. Boardman, Grossberg, Myers and Cohen (1999, 1.12.585) models how the duration of a following vowel and the rate and extent of a formant transition shift a speech percept, through a transient channel that gain-controls the integration rate of a sustained channel. Grossberg 1987 (1.12.399) supplies the foundations that the later papers reuse: outstar and instar learning, the LTM invariance principle, and the masking field.

The earliest entry is Grossberg 1987 (1.12.399). The latest is Grossberg 2022 (1.12.403). The Grossberg and Seidman entry (1.12.396) is the 2004 report cited as 2006.

## How the models developed

The steps below follow the order in which each paper adds something the family uses.

1. Grossberg 1987 (1.12.399) sets the vocabulary. It defines short-term and long-term memory traces, outstar and instar learning, avalanches and context-modulated avalanches (pp. 24 to 28), chunking by instars (pp. 50 to 51), shunting competition with a quenching threshold (pp. 43 to 48), a gated dipole with a habituating transmitter (pp. 61 to 62, 98), the LTM invariance principle (pp. 72 to 76) and a self-similar masking field (pp. 80 to 90). It reports no simulations of its own, though Figure 6.13 (p. 45) compares storage modes for four signal functions.

2. Grossberg and Merrill 1992 (1.12.349) adds START, a spectral timing circuit, to the reinforcement network of Grossberg and Schmajuk 1989. The new parts are a population of rate-tuned channels, each with a habituating transmitter (p. 9) and a learned spectral weight (p. 10), a transient Now Print signal N that gates the spectral learning law (p. 11), and an output R(t) that peaks near the interstimulus interval (p. 12). This is the timing mechanism the later records use.

3. Fiala, Grossberg and Bullock 1996 (1.12.409) moves the spectral idea into the biochemistry of cerebellar Purkinje cells. The new parts are the mGluR1 second-messenger cascade (p. 4), calcium release and a calcium-dependent potassium conductance (p. 5), a cGMP-driven change in that conductance from climbing-fiber input (p. 7), and a population sum over 60 pathways that gives a learned pause timed to the interval (p. 10). Integration is fourth-order Runge-Kutta with a step of 0.0005 to 0.002 s (p. 8).

4. Paine, Grossberg and Van Gemmert 2004 (1.12.319) applies a cerebellar adaptive timing stage, with a memory-gated readout, inside the AVITEWRITE handwriting model. The model is that of Grossberg and Paine 2000, which is not in the collection. The paper tests it against handwriting from seven adults.

5. Grossberg and Pearson 2006 (1.12.455) builds LIST PARSE. Layers 6 and 4 store the order of items as an activity gradient, layers 2/3 hold learned list chunks, and a motor plan field with a VITE trajectory generator (Equations 17 to 19, p. 85) and a variable-rate rehearsal controller (Equations 20 to 22, p. 86) read the list out. The record has 22 numbered equations.

6. Gnadt and Grossberg 2008 (1.12.328) presents SOVEREIGN, a navigation controller that learns routes to a rewarded goal. It uses visual and motor working memories with list chunking (p. 8), gated multipoles (p. 9), and CogEM reinforcement with spectral timing (p. 9). It has no numbered equations and reports behavior only. Its record tags it as a navigation paper that uses the timing and list machinery, and it is one of four records in the family with no numbered equations, along with Grossberg 2019, Grossberg 2021 and Grossberg 2022.

7. Grossberg and Pearson 2008 (1.12.454) is a later version of LIST PARSE with one parameter set per species. It adds the free-recall rehearsal selection rule (p. 59) and an attention pulse E_k (p. 62), and it simulates immediate free recall and monkey sequential copying (Figure 10b). It also states that the same circuit gives both the human and the monkey data.

8. Grossberg 2013 (1.12.373) is a review of Adaptive Resonance Theory. It restates the four general laws (Equations 1 to 4, p. 3), maps the ART circuits onto modal architectures, and points to the timing, masking-field and item-and-order working memory circuits (pp. 29, 37 and 31). It has four numbered equations.

9. Franklin and Grossberg 2017 (1.12.381) builds nSTART from ART, CogEM and START. The hippocampus bridges the trace gap with spectrally timed signals, and BDNF time-averages that activity so cortico-cortical weights consolidate (PDF pp. 7, 16, 18). The record has 28 numbered equations and a single parameter set except for lesion and US-level changes.

10. Grossberg 2019 (1.12.341) is a roadmap for SOVEREIGN2, an embodied agent that adds published circuits to the SOVEREIGN architecture. It prints no new model, no numerical parameters and no equations beyond three inline relations.

11. Grossberg 2021 (1.12.343) is a synthesis chapter. It applies one population timing circuit, with a habituative transmitter gate and a Gated Steepest Descent learning law (p. 7), to trace conditioning, the hippocampus (p. 17), the cerebellum (p. 13), the basal ganglia (p. 22), a CPG gait generator (p. 26), saccades (p. 27) and the Gated Pacemaker (p. 29). It also gives accounts of repetitive behavior and autism, which it marks as proposals, and its figures numbered 15.3 to 15.38b include simulation output, with schematics among them.

12. Grossberg 2022 (1.12.403) is a conceptual article on learning and performing sung lyrics and melodies. It factorizes order and rhythm, and it uses the list-chunk and rehearsal circuits from Grossberg and Pearson 2008, cerebellar spectral timing, and a beat oscillator (Sec. 3.13). The rehearsal gate is in Sec. 4.8. It reports no new simulations.

13. Grossberg and Seidman (1.12.396) proposes iSTART, a model of autism built from ART, CogEM and START. It has 60 numbered equations, and its appendix B gives the spectral timing equations. It has no iSTART simulation. The text prints 2004 and the catalog gives 2006; the work is held as 1.12.396.

## Mechanisms and where each is defined

| Mechanism | First defined | Later records |
| --- | --- | --- |
| Shunting on-center off-surround | Grossberg 1987 (1.12.399), pp. 43 to 48 | Grossberg and Merrill 1992 (1.12.349), p. 8; Grossberg and Pearson 2006 (1.12.455), Equation 2 (p. 81; text pp. 37 to 38); Grossberg 2013 (1.12.373), Equation 1, p. 3; Franklin and Grossberg 2017 (1.12.381), PDF pp. 41 to 42 |
| Habituative transmitter gate | Grossberg 1987 (1.12.399), gated dipole, pp. 61 to 62 and 98 | Grossberg and Merrill 1992 (1.12.349), p. 9; Franklin and Grossberg 2017 (1.12.381), PDF pp. 42 to 44; Grossberg 2021 (1.12.343), p. 6; Grossberg and Seidman (1.12.396), p. 54 |
| Outstar and instar learning | Grossberg 1987 (1.12.399), outstar pp. 18 to 21, instar pp. 50 to 53 | Grossberg and Pearson 2006 (1.12.455), Equations 7 to 9 (p. 82 to 83); Grossberg and Pearson 2008 (1.12.454), p. 44; Franklin and Grossberg 2017 (1.12.381), PDF pp. 43 to 44 |
| Spectral timing and Now Print gate | Grossberg and Merrill 1992 (1.12.349), pp. 9 to 12; Now Print at p. 11 | Fiala, Grossberg and Bullock 1996 (1.12.409), population sum p. 10; Franklin and Grossberg 2017 (1.12.381), PDF p. 44 and Now Print at PDF p. 45; Grossberg 2021 (1.12.343), p. 7 for the spectral learning law (its Now Print is an SNc burst at pp. 21 to 23); Grossberg and Seidman (1.12.396), p. 66 |
| LTM invariance principle | Grossberg 1987 (1.12.399), pp. 72 to 76, claim p. 74 | Grossberg and Pearson 2008 (1.12.454), claim p. 17; Grossberg 2022 (1.12.403), Sections 3.6 and 3.8 |
| Masking field | Grossberg 1987 (1.12.399), pp. 80 to 90 | Grossberg and Pearson 2006 (1.12.455), Equation 5 (p. 82); Grossberg 2013 (1.12.373), p. 37; Grossberg 2022 (1.12.403), Section 3.10 |
| ART match and reset | Described in words only, Grossberg 1987 (1.12.399) | Grossberg 2013 (1.12.373), matching rule p. 6 and reset p. 9, with no equations; Franklin and Grossberg 2017 (1.12.381), PDF pp. 10 and 38; Grossberg and Seidman (1.12.396), pp. 15 and 20 |
| VITE trajectory generator | Grossberg and Pearson 2006 (1.12.455), Equations 17 to 19 (p. 85) | Grossberg and Pearson 2008 (1.12.454), p. 49; Grossberg 2022 (1.12.403), cited to Bullock and Grossberg 1988 for its equations |
| Variable-rate rehearsal | Grossberg and Pearson 2006 (1.12.455), Equations 20 to 22 (p. 86) | Grossberg and Pearson 2008 (1.12.454), p. 50, with a wave at p. 16 and output-contingent inhibition at pp. 19 to 20 |
| Cerebellar mGluR timing | Fiala, Grossberg and Bullock 1996 (1.12.409), pp. 4 to 7 | Paine et al. 2004 (1.12.319), p. 20, which uses the Purkinje spectrum of its eq. 4 and cites Fiala et al. 1996 without restating the mGluR cascade; Grossberg 2021 (1.12.343), p. 13; Grossberg and Seidman (1.12.396), p. 38. Franklin and Grossberg 2017 (1.12.381) does not simulate the cerebellum; it reprints the cerebellar circuit (PDF p. 35) and cites Fiala et al. 1996 for the model. |

## Mechanisms that recur without new definitions

Some mechanisms appear in the later reviews only as named items, with no new equation. Grossberg 2013 (1.12.373) and Grossberg 2019 (1.12.341) name the masking field and the item-and-order working memory without restating them. Grossberg 2022 (1.12.403) names the rehearsal wave and the polyvalent duration gate. The rehearsal gate has a prose relation (Section 4.8: R regulated by the difference of slow and fast time-averages of outflow velocity) and no constant; the polyvalent gate has neither a form nor a constant.

## Port state

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 1987 (1.12.399) | partly | Most named constants have no value. h has no closed form (Equations 8 and 41). Match and reset are in words. No integrator is printed. | Grossberg 1978e, not in the collection; Carpenter and Grossberg 1986a, b, not in the collection; Cohen and Grossberg 1986a, b (the masking-field papers): the masking-field paper is held as 1.12.322, dated 1987; 1.12.303 is a different 1986 paper; Grossberg 1985, not in the collection |
| Grossberg and Merrill 1992 (1.12.349) | partly | mu in Equation 2 is unprinted. The Figure 9 caption's delta = 0 makes Equation 6 degenerate if it means delta_ij. The rate formula gives about 0.127 at j = 80, not the stated minimum 0.0025. The population count is 80 in the text and 81 in Figure 11. f_A and F_X appear in the caption but not in the equations. No LSODA step or tolerance. | Grossberg and Schmajuk 1989, not in the collection; Carpenter and Grossberg 1987 (ref. 31); Grossberg 1968 and 1969, not in the collection |
| Fiala et al. 1996 (1.12.409) | partly (one worked example fully printed) | The Figure 5B curve (eq. 17) needs nothing beyond printed constants. The time-course runs of Figures 7 to 14 need rate constants k1 to k11 and k16 to k21, which are unprinted; absolute k12 and k14 are missing. I_max, D_max, G_max, C_max, tau1 and tau2 have no numbers. The Equation 5 denominator is printed as 20.0, where a Hill-2 term with K_d 20 micromolar would need 400. | Fagni et al. 1991, De Schutter and Bower 1994a, Bezprozvanny et al. 1991, Thomsen et al. 1993, Meissner et al. 1986 and Nishizuka 1988 are all absent from the title list |
| Grossberg and Grunewald 1996 (1.12.494) | partly | The Delta t used for the TOJ runs is defined in words only (p. 23), and the SOA grid of Figure 4 is not printed (p. 14). The size grid and positions for the spatial-pooling runs are not printed, and the threshold search and the asymptote rule are not stated (p. 23). Figure 11 starts from random values given only as ranges (p. 21). | Realized random initial values and a seed for Figure 11, or a statistical comparison in place of an exact trace |
| Boardman et al. 1999 (1.12.585) | partly | Epsilon in Equation 1 is given only as small (p. 10), so the dynamic transient circuit cannot be rebuilt exactly. No integration method or reset protocol is given, and the closed forms assume zero sustained activity at vowel onset (p. 11). The input map is given only as a range of 16 to 280 units with the Schwab endpoints (p. 24). The sign of Equation 12 (p. 11) and the bracketing of Equation 14 (p. 15) are not settled. | A value for epsilon, a numerical integrator for Equation 1 if the dynamic circuit is wanted, the stimulus-to-unit input map, and a sign convention for Equation 12 with the bracketing of Equation 14 |
| Paine et al. 2004 (1.12.319) | partly | Integration method and step are unprinted. The power-law constant k is missing. Target selection is deferred to Grossberg and Paine 2000. The initial value of DV_vis is unprinted. The attention radius is not printed per subject; Table 4 gives per-letter means. | Grossberg and Paine 2000, not in the collection; Edelman and Flash 1987, not in the collection |
| Grossberg and Pearson 2006 (1.12.455) | partly | C_m and gamma_leak are unprinted. Step size and most initial conditions are missing. J and K beyond the six inputs of Figure 12 are missing. Monkey b is 2.3 in A.3 and 2 in the text. The noise is a standard deviation in A.2 and a variance in the text. | Page and Norris 1998 and Henson 1998b for the phonological stage (Henson 1998 is 1.12.498); Averbeck et al. 2002 (1.89.4) for the monkey data |
| Gnadt and Grossberg 2008 (1.12.328) | not-a-model | No equations on any viewed page. No parameter value, integration method or step. The GO and ERG gate forms and the chunk-learning rule are unprinted. | Raizada and Grossberg 2003 for LAMINART and FORMOTION (the Cerebral Cortex paper is held as the 2001 technical report 1.12.461, 1.12.500 and 1.12.528); Carpenter et al. 1991 and 1992 for Fuzzy ART (1.12.275 is the 1991 Fuzzy ART paper); Bradski et al. 1994 for STORE (1.12.271); Fiala et al. 1996 (1.12.409); Bullock and Grossberg 1988 (1.12.363) |
| Grossberg and Pearson 2008 (1.12.454) | partly | Human b is 0.7 in Equation 3 and A.3 but 0.2 in Table 3. Monkey b is 2.3 in A.3 but 2 in Section 5.11. Three noise values are printed (variance .015, standard deviation .015, variance .23). No integration step. Expected rehearsal values in the first free-recall gate of Table 3 are unprinted. | Original Henson et al. 1996 and Tan and Ward 2000 data, not in the collection; Averbeck et al. 2002 (1.89.4) |
| Grossberg 2013 (1.12.373) | no | No named model has its full equations printed. Constants A, B, D, G, H, K, L and M have no values. Vigilance has no value beyond the lesion setting of zero. The signal functions are general. No numerical method. | Fiala et al. 1996 (1.12.409); Bhatt et al. 2007 (1.12.359, a texture paper; the title list does not confirm it is the cited work); Raizada and Grossberg 2001 (in the collection); Grossberg and Versace 2008 (1.12.348 is a 2008 Grossberg and Versace entry, not linked to this record); Brown et al. 2004 (1.12.388, dated 2003); Grossberg and Pearson 2008 (1.12.454); Grossberg and Kazerounian 2011 (1.12.302) |
| Franklin and Grossberg 2017 (1.12.381) | partly | Cortical BDNF B_Ci appears in Equations 7 and 13 with no defining equation; the text names B_Oi. No integration step; only RK4 is stated. The spectral gate has four forms (see below). The factor 8 in Equation 18 is unexplained. No-stimulus interval durations for Figure 13 are unprinted. | ART (Carpenter and Grossberg 1987, 1991, 1993); CogEM (Grossberg 1971 and later; Grossberg and Schmajuk 1987); START (Grossberg and Merrill 1992, 1996; Grossberg and Schmajuk 1989); Fiala et al. 1996 (1.12.409); MOTIVATOR (Dranias et al. 2008, in the collection as 1.12.395, dated 2007) |
| Grossberg 2019 (1.12.341) | not-a-model | No model equation beyond three inline relations. No numerical method. No quantitative result for SOVEREIGN2. Named quantities (GO signal, vigilance gain, spectral-timing rates, VAM gains) have no values. | Bullock and Grossberg 1988 (1.12.363); Gaudiano and Grossberg 1991, 1992; Bullock et al. 1993; Carpenter et al. 1991b, 1992; Cohen and Grossberg 1986, 1987 (1.12.322); Kazerounian and Grossberg 2014 (1.12.330); Grossberg and Pilly 2014; Pilly and Grossberg 2012 (1.12.357) |
| Grossberg 2021 (1.12.343) | partly | Values of A, B, n, C, D, E and r_i are unprinted, and so is the number of spectral cells in a general spectrum. E is undefined in the learning law. No numerical method. The cerebellar, basal ganglia, FOVEATE and Gated Pacemaker circuits are in words and diagrams only. | Grossberg and Schmajuk 1989 (six-cell settings for Figure 15.12); Fiala et al. 1996 (1.12.409); Brown et al. 1999 (1.12.412); Pribe et al. 1997 (1.12.410); Gancarz and Grossberg 1998, not in the collection; Carpenter and Grossberg 1983, not in the collection; Grossberg and Vladusich 2010 |
| Grossberg 2022 (1.12.403) | not-a-model | Circuit equations are cited, not written. Learned-weight laws, the masking-field growth rule, strip-map kernels, the SpaN signal function and the polyvalent gating rule have no printed form. No step, method or constants. Figures reprint earlier models, and the simulation settings stated are the 400 ms ISI and the Figure 15B gait levels. The text also quotes a walking optimum near 120 BPM and memory spans of about four and seven items, from other sources. | Grossberg 1973 and 1978a (not in the collection under those years); Cohen and Grossberg 1986, 1987 (1.12.322); Grossberg and Pearson 2008 (1.12.454); Ames and Grossberg 2008 (1.12.372); Grossberg and Repin 2003 (1.12.346); Fiala et al. 1996 (1.12.409); Bullock and Grossberg 1988 (1.12.363) |
| Grossberg and Seidman (1.12.396) | partly | The main text has no numbered model equations. Its 60 numbered relations sit in Appendix A (gated dipole) and Appendix B (START), and the iSTART argument itself is qualitative. ART and LAMINART are deferred to Carpenter and Grossberg 1991 and Grossberg 1999b. The CogEM polyvalent constraint and the cerebellar LTD law are in words. The orienting law is absent. No constants, method, input waveforms or initial conditions. | Carpenter and Grossberg 1991 (not in the collection); Grossberg 1999b; Raizada and Grossberg 2003 (held as the 2001 technical report 1.12.461, 1.12.500 and 1.12.528); Fiala et al. 1996 (1.12.409); the transmitter and sigmoid laws of Grossberg 1968, 1969 and later (not in the collection) |

The Franklin and Grossberg 2017 gate forms are Equation 23, g = [f y - 0.03]+; Equation 18, h = 8 f y z; the Figure 11 caption and PDF p. 28, g = f y with h = 8 g z; and PDF p. 22 prose, g = f z. The text does not say which form the simulations used.

## What the family leans on

The table lists the earlier works that two or more records need or cite for equations, parameters or simulation settings. Collection status comes from the title list (papers.md), matched on first author, year and title.

| Work | Records that need or cite it | In the collection |
| --- | --- | --- |
| Grossberg and Merrill 1992 | 1.12.409, 1.12.373, 1.12.381, 1.12.343, 1.12.396, 1.12.319, 1.12.328, 1.12.341 | Yes, 1.12.349 |
| Fiala et al. 1996 | 1.12.319, 1.12.373, 1.12.381, 1.12.343, 1.12.403, 1.12.396, 1.12.328, 1.12.341 | Yes, 1.12.409 |
| Grossberg and Merrill 1996 | 1.12.319, 1.12.373, 1.12.381, 1.12.343, 1.12.403, 1.12.396, 1.12.328 | No |
| Grossberg and Schmajuk 1989 | 1.12.349, 1.12.409, 1.12.381, 1.12.343, 1.12.403 | No. Two 1987 entries carry the same title, 1.12.369 and 1.12.370. The two entries are not marked as duplicates. |
| Carpenter and Grossberg 1987 | 1.12.349 (ref. 31), 1.12.381, 1.12.396, 1.12.341 | Yes, 1.89.21 (ART 1) and 1.89.25 (ART 2), both dated 1987. The records do not say which is cited. |
| Carpenter and Grossberg 1991 | 1.12.373, 1.12.381, 1.12.396, 1.12.341, 1.12.455, 1.12.454 | No |
| Cohen and Grossberg 1986 and 1987 | 1.12.399, 1.12.455, 1.12.328, 1.12.454, 1.12.403, 1.12.341 | The 1987 masking-field paper is 1.12.322. The 1986 entry 1.12.303 is a speech-coding paper, not the masking-field one. |
| Raizada and Grossberg 2003 | 1.12.373, 1.12.396, 1.12.328, 1.12.454, 1.12.455 | Yes, as the 2001 technical-report form of the Cerebral Cortex paper, "Towards a theory of the laminar architecture of cerebral cortex": 1.12.461, 1.12.500 and 1.12.528. No entry is dated 2003. 1.12.354 and 1.12.456 carry a different title, "Context-Sensitive Binding". |
| Bullock and Grossberg 1988 | 1.12.455, 1.12.328, 1.12.454, 1.12.403, 1.12.341 | Yes, 1.12.363 and 1.89.1 (both 1988) |
| Grossberg and Pearson 2008 | 1.12.373, 1.12.403 | Yes, 1.12.454 |
| Averbeck et al. 2002 | 1.12.455, 1.12.454, 1.12.403 | Yes, 1.89.4 |
| Edelman and Flash 1987; Grossberg and Paine 2000 | 1.12.319 | No |
| Henson et al. 1996; Tan and Ward 2000 | 1.12.455, 1.12.454 | No. Henson 1998 is in the collection (1.12.498) but is a different paper. |
| Grossberg 1968 and 1969 (transmitter and gated laws) | 1.12.349, 1.12.396 | No |
| Grossberg 1978e | 1.12.399 | No. Grossberg 1978 at 1.12.326 has a different title, and the two are not linked. |
| Grossberg 1985 (rhythm generator) | 1.12.399 | No. 1.12.339 is Grossberg and Mingolla 1985, on perceptual grouping. |
| Clark and Squire 1998 | 1.12.343, 1.12.381 | No |
| Brown, Bullock and Grossberg 2004 (TELOS) | 1.12.373, 1.12.403 | Yes, 1.12.388, "How Laminar Frontal Cortex and Basal Ganglia Circuits Interact to Control Planned and Reactive Saccades", dated 2003 in the collection; the records cite it as 2004. |
| Franklin and Grossberg 2005, 2008 | 1.12.381 | No |

The works the family needs most are the ones the collection lacks. Grossberg and Schmajuk 1989, Grossberg and Merrill 1996, Carpenter and Grossberg 1991, the 1968 and 1969 transmitter laws and the Fiala et al. 1996 source papers (Fagni 1991, Bezprozvanny 1991 and others) block the most ports. Grossberg 1982 at 1.12.366 (expected and unexpected events during conditioning) has the right year and subject for the conditioning papers Grossberg and Seidman cite as 1982a, but no record links it, so it is a candidate and not a match.

## Corrections and disagreements

Grossberg and Pearson 2006 (1.12.455) and Grossberg and Pearson 2008 (1.12.454) disagree on the monkey copying result. The 2006 record says the motor plan field is run against Averbeck et al. 2002 with hand-chosen monkey parameters and gives no numerical comparison (Figure 9b, data in 9a), and it rates the port partly. The 2008 record simulates the same copying as Figure 10b and also rates the port partly. The two records may describe one report in two states: the 2008 record says the text was submitted in April 2006 with report number TR-08-002, and the 2006 record is dated 2006. Neither record establishes whether they are one document.

The two records also disagree on parameters. Both give monkey b as 2.3 in A.3 and 2 in the text, and both give the noise as a standard deviation of 0.015 in one place and a variance of 0.015 in another. The 2008 record adds a third noise value, a variance of .23 in Table 3, and gives human b as 0.7 in Equation 3 and 0.2 in Table 3.

Within Grossberg 1987 (1.12.399), the untagged display of the sampled weight on p. 21 has no exponent, and the untagged display of the same weight on p. 26 has exponent -1. The chapter does not say which one it uses, so both are listed.

Within Franklin and Grossberg 2017 (1.12.381), the spectral gate has four forms, as set out above. Which one the simulations used is not settled.

Grossberg 2021 (1.12.343) argues against Clark and Squire 1998, who tie normal human trace conditioning to intact episodic memory. The chapter argues against Clark and Squire's claim that normal human trace conditioning rests on intact declarative and episodic memory, and it leaves the episodic question open. Franklin and Grossberg 2017 (1.12.381) says trace conditioning in the model needs the hippocampus. These are different claims, one about the model and one about humans, and neither record shows whether they conflict.

The dates of three records are unsettled. Grossberg and Seidman (1.12.396) is the 2004 report, cited as 2006: its metadata has no year; its text says "Submitted: August 2004" and the catalog gives 2006. Paine et al. 2004 (1.12.319) carries its year from the catalog only, since the text prints "in press". Either year, 2004 from the submission line or 2006 from the catalog, puts 1.12.396 before nSTART (1.12.381, 2017).

## Open points

Several values are not settled by any record in the family. The following are the ones that block a port or change a verdict.

Grossberg 2021 (1.12.343) gives only the ISI for its Figure 15.24 and 15.28 simulations. Whether those runs used the printed settings is not settled.

The monkey b and the noise value in Grossberg and Pearson 2006 (1.12.455), and the recall-cue timing after the last item in the same record, remain open. The record gives two values for each and does not say which the runs used.

In Fiala et al. 1996 (1.12.409), the Equation 5 denominator, the pump affinity (0.2 micromolar in the text, and the printed Equation 12 term [Ca]^2 / ([Ca]^2 + 0.2), whose half-activation is sqrt(0.2)) and the Figure 11 pairing count (36 in the text, 30 in the caption) are unresolved.

No page from 3 to 27 of Grossberg 2019 (1.12.341) prints a kernel function, so kernel shape is not settled by the paper.

For Gnadt and Grossberg 2008 (1.12.328), learning rates, thresholds, the time step and the sign of the Top-down Readout Mismatch input are not printed. Figures 7 and 8 carry the Motivated Choice chunk contents and trajectories, and they are not indexed as text.

The year and venue of Grossberg and Pearson 2006 and 2008 (1.12.455 and 1.12.454), and of Paine et al. 2004 (1.12.319) are open, as set out above. Grossberg and Seidman (1.12.396) is the 2004 report cited as 2006.

## Bearing on lamina

The family touches the lamina packages as follows. No record in the family says which package a spectral timing circuit would live in, and none gives a dedicated timing package. The mapping below is what the records support.

kernel: The shunting on-center off-surround equation appears in several records (Grossberg 1987, 1.12.399, pp. 43 to 48; Grossberg and Pearson 2006, 1.12.455, Equation 2; Grossberg 2013, 1.12.373, Equation 1). The signal functions are the second part: faster-than-linear and sigmoid choices are discussed in Grossberg 1987 (p. 45) and in Franklin and Grossberg 2017 (faster-than-linear at PDF p. 42, sigmoid at PDF p. 44). Grossberg 1987 says the choice of signal function decides whether noise is amplified or quenched (Figure 6.13, p. 45).

pathway: The habituative transmitter gate, the outstar and instar learning laws, the gated steepest descent law (Grossberg 2021, 1.12.343, p. 7) and the Now Print gating of spectral learning (Grossberg and Merrill 1992, 1.12.349, where the Now Print signal N of eq. 9 on p. 11 gates the learning law of eq. 8 on p. 10) are pathway-level terms. The Now Print gate is printed in full; the port assessment of Grossberg and Merrill 1992 lists seven blockers, the first being that mu in eq. 2 is printed nowhere in the paper.

layer: LIST PARSE assigns storage to layers 6 and 4 and list chunks to layers 2/3, with an outstar read-out to layer 6 (Grossberg and Pearson 2008, 1.12.454, Section 4.1, pp. 38 to 45). This is the layer structure that the Layer6, Layer4 and Layer23 role kernels in lamina would take.

listparse: Grossberg and Pearson 2008 (1.12.454) rates its port partly. Its blockers are the unprinted integration step, the b and noise conflicts, and the expected rehearsal values in Table 3. The membrane capacitance and gamma_leak are unprinted in both records, but the 2008 record says the rate equations it uses do not need them. The package is the direct port target for this family, and these values would have to be chosen from the record and not taken from it.

cartword: Grossberg 2013 (1.12.373) names cARTWORD and describes it in Section 55.2 (pp. 35 to 37, Fig. 17 on p. 37) without quantities. Grossberg 2022 (1.12.403) names cARTWORD among its models. The masking field equations for cARTWORD (eq. 17) are in Grossberg and Kazerounian 2011 (1.12.302), which is in the collection. This family does not give the cARTWORD equations.

kg14: The masking field is the list-chunk mechanism in Grossberg 1987, Grossberg and Pearson 2006 and 2008, Grossberg 2013, and Grossberg 2022. Grossberg 1987 (1.12.399) describes the self-similar masking field F(4) (pp. 80 to 90), but gives no parameters or protocol for it, so no bearing on the KG14 chunk field is established here.

laminart: LAMINART is a named model in Gnadt and Grossberg 2008 (1.12.328), Grossberg and Pearson 2008 (1.12.454), Grossberg 2013 (1.12.373) and Grossberg and Seidman (1.12.396). Grossberg 2013 (p. 15) gives the layer 6 to 4 folded feedback as the realization of the ART matching rule. No record in the family gives LAMINART equations. Grossberg 2013 reprints a LAMINART figure from Raizada and Grossberg (2001) (Fig. 5, p. 14). Grossberg and Seidman (1.12.396) defer the LAMINART equations to Grossberg 1999b and cite Raizada and Grossberg 2003 for the model, and print none of its equations.

match: The ART match and reset are described in words in Grossberg 1987 and given as a matching rule and reset with no equations in Grossberg 2013 (pp. 6 and 9). Grossberg and Seidman (1.12.396) print no ART equations and cite Carpenter and Grossberg 1991 and 1993 for the ART model. The 1987 Carpenter and Grossberg papers ART 1 and ART 2 are in the collection (1.89.21 and 1.89.25). No Carpenter and Grossberg 1991 work is in the collection, but the 1991 Fuzzy ART and ARTMAP papers (1.12.275 and 1.12.315) are, with Carpenter and Grossberg among their authors. The match package has no equation source in this family.

learning: The outstar and instar laws, the Gated Steepest Descent law and the LTM invariance principle are learning terms. Grossberg 1987 treats the LTM invariance principle as stable unitization in Section XXXIV (pp. 72 to 76). Grossberg and Pearson 2008 (1.12.454) state the LTM Invariance Principle and Normalization Rule in Section 2.5 (p. 17).

lightness, fillingin: No timing record gives a lightness or filling-in equation. Grossberg 2013 (1.12.373) names bipole grouping and surface filling-in (Sections 20 and 26 to 28) and attentional shrouds (Section 17, pp. 11 to 13) without equations. Grossberg 2021 (1.12.343, p. 33) discusses CRIB in prose only, and names surface-shroud resonance among its mechanisms.

## Papers in the family

1. Grossberg 1987, 1.12.399
2. Grossberg and Merrill 1992, 1.12.349
3. Fiala, Grossberg and Bullock 1996, 1.12.409
4. Grossberg and Grunewald 1996, 1.12.494
5. Boardman, Grossberg, Myers and Cohen 1999, 1.12.585
6. Paine, Grossberg and Van Gemmert 2004, 1.12.319
7. Grossberg and Pearson 2006, 1.12.455
8. Gnadt and Grossberg 2008, 1.12.328
9. Grossberg and Pearson 2008, 1.12.454
10. Grossberg 2013, 1.12.373
11. Franklin and Grossberg 2017, 1.12.381
12. Grossberg 2019, 1.12.341
13. Grossberg 2021, 1.12.343
14. Grossberg 2022, 1.12.403
15. Grossberg and Seidman, 2004 report cited as 2006, 1.12.396
