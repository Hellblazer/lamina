# Lamina's modular cortical stack

This revision applies three critiques to the draft synthesis. The critiques cover sources, code and direction. Section 10 lists each change and each rejected point. The committed map in [`docs/research/laminar/`](../laminar/) is the starting point. This document extends it.

## 0. Evidence and tags

Every claim carries one tag.

- Printed: the cited paper or printed equation says it.
- Measured: a run, benchmark or post-mortem record says it.
- Inferred: a reading of code or text, including code that was read but not run.

Citations work as follows. Papers link to their DOI or stable URL. Lamina source lines link to the GitHub blob at commit `2f7457b`. The line numbers were checked against that commit, which was HEAD at the time. Repo documents link to their files. RDR numbers link to their files. Bead ids are plain text. A paper id such as 1.12.422 is the catalog tumbler of a paper held as an extract in `stack-spec/papers/`. Nothing was run for this revision. No file, T2 entry or T3 entry was changed.

### 0.1 Glossary

This section defines the terms and abbreviations used in the document. Most of them are also defined at first use. Entries marked "(inferred)" were not confirmed in T3 or in the code.

| Term | Meaning |
| --- | --- |
| ABLATION | A run in which one part is removed, to test what that part does. |
| AGPL | GNU Affero General Public Licence. lamina's licence. |
| ALGEBRAIC CHAIN (AlgebraicChain) | Circuit-level algebraic code run inside the staged step, after the integrated populations and phase A prime and before the equilibrium populations. It computes LAMINART simple and complex cells (AlgebraicChain.java). |
| AREA | A cortical area, such as V1 or V2. |
| ARTMAP, FUZZY ARTMAP, ART-EMAP, FASART, ART 3, ART1 | Named variants of adaptive resonance theory (ART), a family of models that classify patterns with matching and reset. ARTMAP, Fuzzy ARTMAP and ART1 are confirmed in T3; ART-EMAP and FasArt are (inferred). ART 3 is held as 1.89.22 and read ([S06 sec 2 row 3](../stack-spec/subsystems/S06-object-scene.md)). |
| ART MATCHING RULE | The rule that compares an input with a learned template and resets the search when the match is below vigilance. Full treatment in [art-matching.md](art-matching.md). |
| ART | Adaptive resonance theory. |
| ARTSCAN | A model in which an attentional shroud regulates object learning (T3; held as 1.12.392, Fazl, Grossberg and Mingolla 2009). No 2002 laminar architecture paper is held ([P6 sec 3](../stack-spec/spec-parts/P6-lineage-and-traceability.md)). |
| ATTENTION SHROUD | The attentional shroud that persists across a scene and regulates object learning in ARTSCAN (T3). |
| AVITE | (inferred) Adaptive VITE, a version of the VITE model with adaptive weights. |
| BATCH, B | The number of separate networks that run together in one state array. Batch members have separate state. |
| BEAD | A work item in the bd issue tracker. Bead ids have the form lamina-xxx. |
| BEYOND READER | (inferred) The label for the reading pass that drew on T3 snippets for the unbuilt circuits in section 3. The label is not defined elsewhere in the repo. Section 3 rows that name a held extract in `stack-spec/papers/` rest on that extract, not on the snippets. |
| BINOCULAR | Using input from both eyes. |
| BIPOLE | A grouping cell whose body fires only when both of its two oriented branches receive input (BipoleCell.java; T3). |
| BIT-IDENTICAL | Equal bit for bit in every output value. |
| BOUNDARY GATE (BoundaryGate) | The boundary-gated diffusion coefficients of the filling-in stage (Fang and Grossberg 2009, eqs 6 and 7; BoundaryGate.java). |
| BUILD | One version of a circuit as coded in lamina. |
| CIRCUIT | An assembly of layers, terms and modules that models a published network. |
| CARTWORD | A laminar model of speech and word perception (Grossberg and Kazerounian 2011, held as 1.12.302). |
| COGEM | A cognitive-emotional circuit for drive, emotion and dopamine. T3 names a CogEM modulator and a dopamine gate. |
| COMMITMENT | ART's uncommitted-node state as a continuous state on the KG14 chunk field (Commitment.java; RDR-100). The three pieces are engineered: the print has the discrete rule. |
| CONTRAST NORMALISATION | (inferred) Dividing a cell's input by the total input, so that relative differences are kept. |
| CORPUS | The set of papers that this document draws on. |
| CORTICALMODULE | The class that holds the state array of one area, with two buffers. |
| DEPARTURE | A change from the printed model that lamina makes on purpose and records. |
| DIPOLE, GATED DIPOLE | Two opponent channels whose outputs are gated by a transmitter. A gated dipole responds to onsets and offsets of input. |
| DIRECT | A model of arm reaching that learns a mapping to motor commands (Bullock, Grossberg and Guenther; the held technical report, 1.89.2, has a 1992 header. The published year, cited as 1993, is not checked, [P6 sec 3](../stack-spec/spec-parts/P6-lineage-and-traceability.md)). The expansion of the name is inferred. |
| DISYNAPTIC | Passing through two synapses in a row. |
| ENVELOPE, MEASURED ENVELOPE | The range of values seen across a set of readings or runs. |
| EQUILIBRIUMLAYER | A layer class that computes its steady state in closed form, with no time steps. |
| EULER STEP | A first-order time step: the new state equals the old state plus dt times the rate. |
| FALSIFIER | A result that would show a roadmap item wrong. |
| FASART | A variant of ART. Named in section 3. |
| FOLDED FEEDBACK | Feedback from layer 1 apical dendrites to layer 6, relayed through layer 5 (section 1.2; 2021 text). |
| FP32 | 32-bit floating-point numbers. |
| GAP | A part of the architecture that the kit does not have. Gaps are numbered 1 to 13 in section 5. The specification numbers its kit gaps G1 to G27 ([P5 sec 1](../stack-spec/spec-parts/P5-kit-coverage-and-build-order.md); [specification sec 6](../stack-spec/specification.md)); section 5 gives the G-number of each gap here, or the reason it has none. |
| GATE | A factor that multiplies a pathway or a cell's rate and changes over time. |
| GATE-ON-ACTIVITY | A gate whose strength depends on the cell's current rate. |
| GK11 | The chunk gate equations of Grossberg and Kazerounian 2011, held as 1.12.302 (the cARTWORD paper). Its habituative gate is eqs 18 and 19. The KG14 gate (eq 7 of 1.12.330, 2014) is a different form. Which one the design of record means by the chunk gate is open ([spec DR32](../stack-spec/specification.md)). |
| GRIDPLACEMAP | A model of grid and place cells (Pilly and Grossberg 2012, held as 1.12.357). T3 chapter 16 describes a self-organizing map that learns place cells from grid cells. |
| HABITUATIVE GATE | A gate Z with dZ/dt = eps (1 − Z) − Z (lambda s + mu s²). It recovers at rate eps and falls with the signal s (Habituated.java). |
| HEAVISIDE | A step function. It is 1 when its input is above zero, and 0 otherwise (`Kernels.heaviside`, checked in code). |
| HILL TERM | A saturating function of input u with exponent n and half-saturation h2: u^n / (h2 + u^n) (`Kernels.hill`, checked in code). |
| INSTAR | A learning law that updates the weights into one active target cell. |
| JMH | Java Microbenchmark Harness, the tool that times Java code. |
| K (ORIENTATION COUNT) | The number of orientations in a LAMINART build. Not the same as a K-number. |
| K-NUMBER, K-RECORD | A numbered record of one kit change, such as K4 or K60. |
| KAHAN COMPENSATION | A summation method that tracks rounding error. |
| KG14 | The Kazerounian and Grossberg 2014 model of list chunking, as lamina names it. |
| KIT | lamina's shared parts for laminar circuits, in the cortical package. |
| LAMINART | The laminar vision model of Raizada and Grossberg 2001, built in lamina. |
| LAYER 1, 2/3, 3B, 2/3A, 4, 5, 6 | Cortical layers. Layer 2/3 is split into 2/3A and 3B in binocular models. Layer 6 has sublayers 6I and 6II in SMART. |
| ETA PLUS, ETA MINUS (η⁺, η⁻) | LAMINART gains: layer 6 input to layer 4 (η⁺, code eq 17) and to the layer 4 interneuron m (η⁻, code eq 19). |
| INTERNEURON m | The layer 4 inhibitory cell in LAMINART. It is driven by η⁻x. |
| LGN | Lateral geniculate nucleus, the thalamic relay for vision. |
| LIST PARSE | A laminar model of list parsing, serial and free recall (Grossberg and Pearson 2008; T3). |
| LISTELOS | A model that unifies item-order-rank working memories for lists with TELOS. Its name comes from that unification (Silver, Grossberg, Bullock, Histed and Miller 2011, held as 1.12.404). |
| LATTICE | A grid of cells over positions and orientations. |
| MASKING FIELD | A field of cells that compete to represent list chunks. |
| MATCH PACKAGE | The cortical/match package of match and reset parts. |
| MIRROR | The archived copies of the original model code, linked in section 7. |
| MODULATORY TERM | A term inside a target's excitation, coef times H(x_i) times source_i, where H is the Heaviside step (Modulatory.java; printed eq 13). |
| MOTIVATOR | A model of cognitive-emotional resonance between sensory cortices and emotional centres (Dranias, Grossberg and Bullock 2007, held as 1.12.395). |
| OFF-SURROUND, ON-CENTRE OFF-SURROUND | Inhibition from neighbouring cells, paired with excitation from the cell's own location. |
| ORACLE | A reference answer used to check code. |
| OUTSTAR | A learning law that updates the weights out of one active source cell. |
| OVERLOAD PATTERN | A class with many update methods that differ only in their arguments. |
| PAIR | Two modules stepped together by AreaPair. |
| PHASE A, PHASE B | The two steps of a module's update: a read of the current state, and a write of the next state. |
| PRINTED | Stated in the cited paper or printed equation. |
| MEASURED | Shown by a run, benchmark or post-mortem record. |
| INFERRED | Taken from a reading of code or text. |
| READ | The author read the code or text but did not run it. |
| POWER CONTROL | A run that shows the test can detect an effect when that effect is present. |
| PROJECTION | A record of terms and gates that sends signal from one module to another. It has no step. |
| PULV | The pulvinar, a thalamic nucleus. |
| RATE CHECK | An optional explicit-Euler stability guard, off unless `-Dlamina.cortical.rateCheck=true`. It throws when a rate is not finite or when dt times lambda is at least 2 (RateCheck.java). |
| RDR | A numbered research-design-review document, kept in docs/rdr/. |
| RECORD | A dated, numbered decision or measurement entry in lamina's documents. |
| RESET | The reset shuts the current chunk for the rest of the trial, so the list moves on to another chunk (MatchReset.java). |
| RESONANCE | A stable state in which bottom-up and top-down signals agree and reinforce each other. |
| ROLE KERNEL | The code that gives one layer its role. Layer4, Layer6 and Layer23 are role kernels. |
| SEALED | A Java type whose subtypes are fixed at compile time. |
| SHUNTING | A rate form in which excitation is scaled by the room below a ceiling, (ceiling − x), and inhibition by (x + floor) (Shunt.java). |
| SMART | A model of synchronous matching ART (Grossberg and Versace 2008). |
| SPARSE ROWS | A storage form that keeps only nonzero weights. |
| SPECTRAL TIMING | A timing model that uses a bank of spectral channels: START (Grossberg and Merrill 1992, held as 1.12.349) and nSTART (Franklin and Grossberg 2017, held as 1.12.381). Section 2.7. |
| STAGE, STAGED PAIR | A staged step orders the equilibrium populations of two areas by their dependencies (StagePlan.java; K57). |
| STRUCT-OF-ARRAYS | A layout that keeps each field in its own array. |
| STUB | A replacement function that returns a fixed value. |
| SURROUND | The inhibition of a cell by its neighbours. |
| T2 | The project memory store, which holds memory entries. |
| T3 | The knowledge store of indexed papers and text, which the research agents search. |
| TELOS | The Telencephalic Laminar Objective Selector, a laminar model of basal ganglia and cortex interaction (Brown, Bullock and Grossberg 2003, held as 1.12.388 and read in full, [P6 sec 3](../stack-spec/spec-parts/P6-lineage-and-traceability.md)). |
| TERM | One pathway function that adds a signal to a cell's rate. |
| TERMSET | A class that stores the terms of each kind in flat arrays. |
| TOP-DOWN, BOTTOM-UP | Signals that travel from higher areas to lower ones, and from lower areas to higher ones. |
| VIGILANCE | The threshold for how close a match must be in ART. |
| VITE | A model of planned arm-movement trajectory formation (Bullock and Grossberg 1988, held as 1.12.363). Its expansion, Vector Integration To Endpoint, is in VITETrajectoryPlanner.java. |
| WM ELIGIBILITY (WmEligibility) | Eligibility read from the circuit's own working memory, not from a teacher (WmEligibility.java; lamina-63u). |
| SCOREBOARD | The capability table in docs/README.md, headed "Capability scoreboard". |
| SPIKING | Firing discrete action potentials, as opposed to rate coding. |
| Z, S, W, C, Q, D, A, B | Symbols in the equations. Each is defined where its equation appears. |

Known gaps. The full texts of [Bastos et al. 2012](https://doi.org/10.1016/j.neuron.2012.10.038) and [Douglas and Martin 2004](https://doi.org/10.1146/annurev.neuro.27.070203.144152) are both held as extracts: Bastos et al. 2012 as 1.12.504 and Douglas and Martin 2004 as 1.12.503. The physiology subsystem read 1.12.504 and prints its eq (1) ([S16 sec 1 and sec 4.2](../stack-spec/subsystems/S16-physiology-rivals.md)). The layer claims of 1.12.503 are not checked here. Figures are not indexed. No table of constants exists across the 2001 to 2007 LAMINART and 3D papers ([`3d-laminart.md:56`](../laminar/circuits/3d-laminart.md)). SMART's Table 3 was not recovered ([`smart.md:53`](../laminar/circuits/smart.md)). [RDR-093](../../rdr/RDR-093-laminar-cortical-module.md) and [RDR-101](../../rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md) were read through headings, grep hits and post-mortems. The models outside the laminar map are covered from held extracts in the stack specification, and sections 2.7 and 3 cite those extracts: VITE, AVITE and DIRECT in [S13](../stack-spec/subsystems/S13-eye-motor.md) (1.12.363, 1.12.319, 1.89.2); CogEM and MOTIVATOR in [S10](../stack-spec/subsystems/S10-cognitive-emotional.md) (1.12.395, 1.12.381); spectral timing in [S11](../stack-spec/subsystems/S11-timing.md) (1.12.349, 1.12.381); GridPlaceMap in [S12](../stack-spec/subsystems/S12-navigation.md) (1.12.357); and the ART and ARTMAP family in [S06](../stack-spec/subsystems/S06-object-scene.md) and [S07](../stack-spec/subsystems/S07-matching-search.md). For CogEM, [Grossberg 2019, SOVEREIGN2](https://doi.org/10.3389/fncom.2019.00036) is held as 1.12.341 and prints no equations (S10 sec 2 row 9). The drive and amygdala equations that are held are those of MOTIVATOR (1.12.395) and of nSTART ([Franklin and Grossberg 2017](https://doi.org/10.3758/s13415-016-0463-y), 1.12.381). The CogEM originals (Grossberg 1971 to 1975; Grossberg and Schmajuk 1987) are not held (S10 sec 10 item 1).

## 1. The canonical laminar module as a parameterised unit

![The canonical laminar module with fixed pathways and per-instance parameters](figures/canonical-module.svg)

### 1.1 Common to the printed models

Layer 4 in V1 is driven by LGN input. The [2021 text](https://doi.org/10.3389/fnsys.2021.650263) says that direct LGN input "can, by itself, drive layer 4 cells". The source is printed, in [`canonical-laminar-circuit.md`](../laminar/circuits/canonical-laminar-circuit.md) Section 4.4. The chunk that contains this wording was not recovered by search in this pass. The quote itself is therefore not confirmed (Printed, source text not re-checked). In V2, layer 4 is driven by V1 layer 2/3 in RG01 (Raizada and Grossberg 2001, held as 1.12.354, eq 23) and by the pulvinar in SMART ([S14 sec 3.1, sec 3.2](../stack-spec/subsystems/S14-laminar-thalamocortical.md)). Which driver the V2 build uses is decision O8 in [specification sec 8.2](../stack-spec/specification.md), which records whether it is settled, adopted or open.

Layer 2/3 is a bipole grouping stage. It has long-range collinear excitation. Collinear means lying along one line. It also has short-range disynaptic inhibition. The cited sources are these. [Grossberg 2007](https://doi.org/10.1016/s0079-6123(06)65006-1), Fig 11 caption part a. [Grossberg 2008](https://doi.org/10.1163/156856808784532608), Fig 11 caption. [Raizada and Grossberg 2003](https://doi.org/10.1093/cercor/13.1.100), Fig 6 caption, is cited but not held. The catalog files 1.12.344 under that title, but 1.12.344 is the Grossberg 2007 chapter as technical report CAS/CNS-2006-008; its own Fig 6 caption (p. 19) states the bipole rule in words, one-against-one and two-against-one with mutually inhibiting interneurons, reprinted from Grossberg and Raizada 2000 ([extract](../stack-spec/papers/1.12.344.md), sec 10). The 2001 technical report (1.12.500) has Figs 1 to 4 only ([S14 sec 9 item 22](../stack-spec/subsystems/S14-laminar-thalamocortical.md); [S02 sec 9](../stack-spec/subsystems/S02-boundary.md)). The extract records no Fig 11, so the Grossberg 2007 Fig 11 citation and the Grossberg 2008 caption are not checked in this revision.

Top-down attention is modulatory (printed; [2021 Section 3.8](https://doi.org/10.3389/fnsys.2021.650263); [Grossberg 2003](https://doi.org/10.1177/1534582303002001003)).

Top-down expectation must match bottom-up input for resonance. The top-down match is an on-centre off-surround modulatory term. The printed sources are [2021 Figure 6 caption](https://doi.org/10.3389/fnsys.2021.650263) and [Grossberg 2005](https://doi.org/10.1016/b978-012375731-9/50111-7), panel C of the matching-rule figure (printed).

Bottom-up input must match before it fires LGN cells above threshold. This holds while top-down is active. Top-down input alone only primes the cells (printed; [Grossberg 1999](https://doi.org/10.1163/156856899x00102), Design 6).

Not every model with a layer role uses the shunting form. SMART is a conductance Hodgkin-Huxley model ([S14 sec 4.8](../stack-spec/subsystems/S14-laminar-thalamocortical.md)), sLAMINART is spiking ([S14 sec 5.6](../stack-spec/subsystems/S14-laminar-thalamocortical.md)), and Potjans and Diesmann is a leaky integrate-and-fire network ([S16 sec 3](../stack-spec/subsystems/S16-physiology-rivals.md)). Shunting cell dynamics appear in the rate-coded models with a layer role. This is inferred. It was checked against [`layer-roles.md`](../laminar/layer-roles.md), not term by term across papers.

### 1.2 Layers and their printed roles

Layer 4 is the working-memory layer X in LIST PARSE and cARTWORD ([`layer-roles.md`](../laminar/layer-roles.md)).

Layer 6 has four inputs in the 2021 review (printed; [`canonical-laminar-circuit.md`](../laminar/circuits/canonical-laminar-circuit.md)). The review prints no pathway numbers, so the numbers used in this document are reader labels ([S14 sec 9 item 2](../stack-spec/subsystems/S14-laminar-thalamocortical.md)). The held prints do not show LGN input acting on layer 6 as a modulator. SMART's LGN core drives layer 4 and layer 6I (Table 2, p. 8). RG01 gives layer 6 a gain on LGN (eqs 4 to 7; [S02 sec 4.1](../stack-spec/subsystems/S02-boundary.md)). Attention enters RG01 as a Gaussian input (eq 14), not as layer 6 of a higher area, and [S02 sec 3](../stack-spec/subsystems/S02-boundary.md) records the higher-area route as not explicitly implemented. SMART prints V2 layer 6II to V1 layer 1 (Table 2). An on-centre off-surround goes to layer 4. Whether that input is driving or modulatory is open (decision O1 in [specification sec 8.2](../stack-spec/specification.md)).

Layer 6 is also working-memory layer Y in LIST PARSE. It has the outstar read-back. The outstar is eq 8 (M_ji) and eq 3 reads it ([`circuits/list-parse.md`](../laminar/circuits/list-parse.md), [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618), eqs 3 and 8; [S08 sec 4.2](../stack-spec/subsystems/S08-working-memory.md)).

In SMART, layer 6I sends a habituative on-centre to layer 4, which Table 2 labels modulatory, and a driving off-surround to layer 4 interneurons. No contrast normalisation is printed ([`smart.md:27`](../laminar/circuits/smart.md); [S14 sec 3.1](../stack-spec/subsystems/S14-laminar-thalamocortical.md)). Layer 6II sends modulatory input to the relay cells and driving input to the thalamic reticular nucleus (Table 2, p. 8). Table 2 gives layer 6II no match role, and the held text prints no SMART match equation ([S07 sec 2, SMART row](../stack-spec/subsystems/S07-matching-search.md)). The match reading is cited to [Grossberg and Versace 2008](https://doi.org/10.1016/j.brainres.2008.04.024), Fig 2; that figure is not checked here, so the reading is open.

Layer 2/3 feeds layer 6 directly (2021 review, Section 4.3). In cARTWORD and LIST PARSE, layer 2/3 is the list-chunk masking field. This is printed, plus how lamina uses it.

The horizontal connections in V2 reach farther than those in V1. The printed sources are [Grossberg, Adaptive Resonance Theory, Encyclopedia of Cognitive Science](https://doi.org/10.1002/0470018860.s00067) and the [2021 Figure 5 caption](https://doi.org/10.3389/fnsys.2021.650263).

Layer 5 has at least four printed roles across models. The draft listed three roles, one short of the printed count.

1. Relays the folded feedback from apical dendrites in layer 1 to layer 6. The sources are the [2021 text](https://doi.org/10.3389/fnsys.2021.650263), [Grossberg and Raizada 1999, technical report TR-1999-008](https://open.bu.edu/handle/2144/23146), and [Grossberg and Raizada 2000](https://doi.org/10.1016/s0042-6989(99)00229-1) (held as 1.12.422).
2. Sends horizontal signals to layer 6. These signals close the 3D grouping loop. The sources are the [2021 text](https://doi.org/10.3389/fnsys.2021.650263) and [Grossberg 2007](https://doi.org/10.1016/s0079-6123(06)65006-1).
3. In SMART, layer 5 pyramids drive the pulvinar, layer 6I and layer 6II (Table 2, p. 8). Mismatch sends a nonspecific burst that drives layer 5 bursts, which act on layer 6I and layer 4. A burst is a fast group of spikes. The source is the paper's section 2.6 ([Grossberg and Versace 2008](https://doi.org/10.1016/j.brainres.2008.04.024)). The paper prints no match equation, so layer 5 is not shown to be matched against layer 6II.
4. In LIST PARSE, the text names layer 5 interneurons that relay from layer 2/3 to layer 6. The simulations omit them (appendix A.5, p. 98), and the figures label cells "5/6" with no layer 5 population ([`circuits/list-parse.md`](../laminar/circuits/list-parse.md); [S14 sec 9 item 17](../stack-spec/subsystems/S14-laminar-thalamocortical.md)).

These are probably different cell roles under one name (inferred). They should not be mapped to one kit role. The kit has no layer 5 (Gap 13).

Layer 3B is the binocular stage of the 3D LAMINART. Fang and Grossberg 2009 also has a monocular layer 3B stage, and sLAMINART has layer 3B interneurons (eqs 18 and 19; eq 17 is its obligate cell) ([S04 sec 3.1, sec 3.2](../stack-spec/subsystems/S04-depth.md)). The route runs from layer 4 to 3B to 2/3A ([2021 text](https://doi.org/10.3389/fnsys.2021.650263), Section 5.3). The 3D LAMINART places boundaries in 3B and 2/3A. These boundaries are displaced from the monocular inputs to layers 6 and 4 (printed; [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7), Fig 17c).

The printed text says that this loop selects winning 3D groupings. The loop is 2/3A to 6 to 4 to 3B to 2/3A ([2021 text](https://doi.org/10.3389/fnsys.2021.650263)).

Layer 1 is where apical dendrites receive V2 feedback. This is printed. The sources are [Grossberg and Raizada 1999, technical report TR-1999-008](https://open.bu.edu/handle/2144/23146) and [Grossberg and Raizada 2000](https://doi.org/10.1016/s0042-6989(99)00229-1) (held as 1.12.422). No indexed model gives layer 1 a cell model, so it is a route only.

### 1.3 The layer 6 to layer 4 term (contradiction C1)

![The layer 6 to layer 4 term C1: two readings and the sign test](figures/c1-contradiction.svg)

The full treatment of the matching rule across two areas is in [art-matching.md](art-matching.md).

The layer 4 equation is below. The source is [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070). The code cites the η⁺ term to its eq 17 (p. 24) and the equilibrium of y to its eq 18.

(1/δ) dy/dt = −y + (1 − y)(C + η⁺x) − (y + 1) f(Σ W⁺m)

Printed. Here x is the layer 6 on-centre input. The variable m is the layer 4 inhibitory interneuron. It is not the top-down layer 6 signal. In the code, m is driven by η⁻x (eq 19, [:263-266](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L263-L266)). The sum S = Σ W⁺m runs over m through the weights W⁺.

The off-surround enters as (y + 1) times f(S), where S = Σ W⁺m and f is the Hill term of RG01 eq 16 (p. 23). It does not enter as a separate additive term ([S02 sec 4.1](../stack-spec/subsystems/S02-boundary.md)). In the code, the off-surround is a Hill term, Q = f(S). It is not the plain sum S. The code cites eq 18 at [:231](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L231). The layer 4y Hill term is at [:278](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L278).

The readings in the literature disagree. The [2021 text](https://doi.org/10.3389/fnsys.2021.650263) (Sections 4.3 and 4.4) and the LAMINART Figure 4 caption call the 6-to-4 path modulatory. The 2021 text also says that an off-surround of about the same size reduces the on-centre to modulatory level.

[Grossberg and Williamson 2001](https://doi.org/10.1093/cercor/11.1.37), in its discussion, says the on-centre is inhibited down until it is modulatory. The [Laminar Computing chapter (2021)](https://doi.org/10.1093/oso/9780190070557.003.0010) asks whether the indirect 6-to-4 pathway can fully activate layer 4. It also asks whether that pathway keeps layer 4 analog. The chapter answers yes (printed).

The test. Set C = 0. Take the steady state of the code's eq 18. That state is y = (P − Q)/(1 + P + Q), with P = η⁺x and Q = f(S). Solving the equilibrium gives

y(1 + η⁺x + f(S)) = η⁺x − f(S), where S = Σ W⁺m.

This is derived from eq 18 at [:231](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L231). The sign of the net 6-to-4 input is therefore the sign of η⁺x − f(S). Neither term alone sets that sign.

The modulatory reading is valid on states where η⁺x ≤ f(S). On those states, layer 4 stays at zero without LGN drive. The driving reading is valid where η⁺x > f(S).

Because x and m are state variables, the test is a sweep, not a single point. The state set must be stated in advance. It is the set of layer 6 and layer 4 states that the LAMINART build reaches from random starts. The start protocol must be recorded (design rule 8; [RDR-096](../../rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md), 36 of 41 converged starts off rest, measured).

Code site. In [`laminart/LaminartCircuit.java`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L276-L277), the layer 4 populations are EquilibriumLayer instances. The lines are layers(), [:276-277](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L276-L277).

Layer 4y has a Hill term on its W⁺ sum (`ar.wPlusM()`, [:278](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L278)). This Hill term is the off-surround, f(S) in the test above. Its on-centre drive is passed in as yDrives. That drive is built at [`LaminartCircuit.java:232`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L232) as a C term and a `Linear(ETA_PLUS, x)` term, so the on-centre is η⁺x (read; [S14 sec 8.2](../stack-spec/subsystems/S14-laminar-thalamocortical.md)).

Layer6 in the LAMINART build is an EquilibriumLayer with no surround ([:276](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L276)).

So the LAMINART build uses EquilibriumLayer for the 6-to-4 pair. It does not use the Layer4 or Layer6 role kernels (read; the code critic's reading holds on this point).

The C1 test therefore runs against the equilibrium of EquilibriumLayer. It does not run against [Layer4.java:33](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L33).

Layer4 itself has no Modulatory slot ([`Layer4.java:33`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L33); [`Layer6.java:36`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L36), [72](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L72)). That fact matters only if the modulatory reading is built into the role kernel.

### 1.4 Layer 2/3 to layer 6 wiring (C2)

The [2021 paper](https://doi.org/10.3389/fnsys.2021.650263) gives a direct route (Section 4.3). Its route through layer 5 is the horizontal projection from layer 5 to layer 6 (Section 5.3). RG01 has one route from layer 2/3 to layer 6. SMART has two driving routes from layer 2/3, to layer 5 and to layer 6II ([S14 sec 3.1](../stack-spec/subsystems/S14-laminar-thalamocortical.md)). No reconciliation of the 2021 routes was found in the held set. Which route the build takes is decision O5 in [specification sec 8.2](../stack-spec/specification.md), which records whether it is settled, adopted or open.

### 1.5 Feedback sign (C3)

Predictive coding ([Bastos et al. 2012](https://doi.org/10.1016/j.neuron.2012.10.038); [Clark 2013](https://doi.org/10.1017/s0140525x12000477)) sends prediction errors forward to granular and supragranular layers. It sends predictions back.

The [2021 paper](https://doi.org/10.3389/fnsys.2021.650263) says that top-down ART circuits fit the data. It says that predictive coding with explaining-away does not.

Rao's top-down term is subtractive and sign-mixed ([Rao and Ballard 1999](https://doi.org/10.1038/4580), eq 7; [S16 sec 6](../stack-spec/subsystems/S16-physiology-rivals.md)). The contrast with LAMINART's excitatory layer 6 is a difference in model class ([P1, section "Feedback sign"](../stack-spec/spec-parts/P1-canonical-module.md)).

Both are printed. The physiology subsystem reads the Bastos side from held extract 1.12.504 and prints its eq (1) ([S16 sec 1 and sec 4.2](../stack-spec/subsystems/S16-physiology-rivals.md)). P1 records the contrast with LAMINART as one of model class ([P1, section "Feedback sign"](../stack-spec/spec-parts/P1-canonical-module.md)). LAMINART builds the ART side. Which feedback model the build uses is decision O9 in [specification sec 8.2](../stack-spec/specification.md), which records whether it is settled, adopted or open.

### 1.6 Other contradictions

C5, LIST PARSE gain. Appendix A.3 gives b = .7. Table 3 gives b = .2 for serial recall. Table 3 is flagged suspect ([`circuits/list-parse.md:64`](../laminar/circuits/list-parse.md)). lamina uses .7 ([`circuits/list-parse.md:91`](../laminar/circuits/list-parse.md)). [RDR-102](../../rdr/RDR-102-list-store-and-recall.md) line 76 reports that with .2 the read-back replays 44 of 80 (measured).

C6, cARTWORD noise. The text specifies per-step random noise with no time step ([`cartword.md:84`](../laminar/circuits/cartword.md)). The figures look like runs on symmetric input ([`cartword.md:103`](../laminar/circuits/cartword.md); [capability record](../../cartword/capability/README.md)) (printed; the paper disagrees with itself).

The [RDR-093 post-mortem](../../rdr/post-mortem/093-laminar-cortical-module.md) records the following. Its source is `docs/rdr/post-mortem/093-laminar-cortical-module.md:50-52`, correction 2026-12-12.

The deterministic one-fifth-per-feature noise passes only on exact symmetry. A relative bias of 1e-6 lowers restoration at reading A from 50 of 50 to 43 of 50 (measured).

Under the paper's random noise at reading A, Fig 6 restores the word on 11 of 20 seeds. Fig 7 restores it on 8 of 20 seeds. The failures are the complements: 9 of 20 and 12 of 20.

The same record notes that the stimulus item 3 is perceived in Fig 7 on 12 of 20 seeds. Only noise drives that item (measured). In this sentence "item 3" means a stimulus item in cARTWORD, not a roadmap item.

The winner flip at a 1e-5 to 1e-4 relative excess is in [`docs/cartword/capability/README.md:13`](../../cartword/capability/README.md) (measured).

## 1.7 Parameters that vary by module instance

Layer set. Layer 5 is present in the 2021 model and in SMART. It is absent in RG01 V1 and V2, in cARTWORD, sLAMINART, LIST PARSE and the kit ([S14 sec 3.2](../stack-spec/subsystems/S14-laminar-thalamocortical.md)). Layer 3B is present in the binocular 3D LAMINART, in the monocular stage of Fang and Grossberg 2009 (eq 20, held as a 2007 preprint), and in the layer 3B interneurons of sLAMINART (eqs 18 and 19; eq 17 is its obligate cell) ([S04 sec 3.1, sec 3.2](../stack-spec/subsystems/S04-depth.md)). Layer 1 is a route only.

6-to-4 term. The term is either driving (LAMINART eq 17 as built) or modulatory (2021 text). The sign of η⁺x − f(S) decides which (C1).

Horizontal reach of layer 2/3. The reach is short in V1 and long in V2 (printed; [Grossberg, Adaptive Resonance Theory, Encyclopedia of Cognitive Science](https://doi.org/10.1002/0470018860.s00067)).

Orientation count K. K is 2 in the LAMINART build. K is 12 in the deferred [RDR-101](../../rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md) build. This is inferred from RDR-101's status. It is an engineering choice, not a theory parameter.

Depth planes D and binocular flag. Both are used only in 3D LAMINART. The plane count is read per paper from the prints: two in 1.12.353, three in 1.12.437, and five in 1.12.438, 1.12.436 and 1.12.387 ([S04 sec 2.1](../stack-spec/subsystems/S04-depth.md)).

Chunk inhibition form. The form is divisive g. In cARTWORD it has half-saturation .2 ([cARTWORD](https://doi.org/10.1121/1.3589258) eq 20). KG14 eq 6 uses G0 = 1 (1.12.330 eq 10, p. 11; [S09 sec 4.5](../stack-spec/subsystems/S09-chunking-language.md)), and the .2 that KG14 prints is the reset threshold of eq 11 ([KG14](https://doi.org/10.3389/fpsyg.2014.01053), p. 12). Alternatively it is f1 with half-point 1e-6 ([LIST PARSE](https://doi.org/10.1037/a0012618) eq 4).

Chunk self-excitation. In KG14 it is 30 |J| (D = 30). In LIST PARSE it is .001 J with f1 (eq 5). In cARTWORD it is f2 (eq 17).

Thresholds and gains. cARTWORD uses gamma_L .2, gamma_I .5, gamma_Y .5 and gamma_F .65 ([`cartword.md:77`](../laminar/circuits/cartword.md)). LIST PARSE uses b .7 or .2 (C5). KG14 uses A = .5, B = 3 and D = 30 ([`kg14.md:63`](../laminar/circuits/kg14.md)).

Learning. Instar W appears in LIST PARSE (eq 6) and in KG14 (eq 12). Outstar M appears in LIST PARSE (eq 8). The cARTWORD weights are fixed (W16 = .15, W26 = .10, W36 = .05; [`cartword.md:49`](../laminar/circuits/cartword.md)).

Reset. cARTWORD has no reset. KG14 learning has a supervised R_j (eq 11). SMART has a nonspecific burst (spiking).

Habituation. cARTWORD eq 18 and 19 use eps .01, lambda .1 and mu 3. The paper states one role for these gates. The role is to prevent perseveration, which is repeating the same response. The source is printed ([resonance note](../laminar/resonance.md#what-holds-list-chunk-competition-open), claim 13).

[GK11](https://doi.org/10.1121/1.3589258) runs no case in which a gate reverses a chunk choice (printed, as a reading of GK11's simulations). No lamina measurement shows the role. KG14 Z_i appears in eq 7.

Time scale. The resonance timescale is 100 to 200 ms, as cited to [Grossberg and Myers 2000](https://doi.org/10.1037/0033-295X.107.4.735), Figure 11A. The held copy, 1.12.389, is a technical report, and Figure 11A is not checked against it ([S09 sec 10 item 12](../stack-spec/subsystems/S09-chunking-language.md)). Chunks are slower than items (cited to [Grossberg, Boardman and Cohen 1997](https://doi.org/10.1037/0096-1523.23.2.481), delta less than alpha; the held copy is 1.12.311).

Cell model. The kit is rate-coded. SMART and the spiking LAMINART are spiking ([`spiking-laminar.md`](../laminar/circuits/spiking-laminar.md)). The kit has no spiking classes.

Noise. The kit is deterministic. The cARTWORD text specifies per-step random noise (C6). Initial weights are random only in KG14.

Gap for this table. No cross-paper constants table exists. The layer-6 to layer-4 weights are not given as one set.

## 2. The stack's architecture

![The kit as layers, with the gaps marked](figures/kit-layers.svg)

### 2.1 Kit layers (read from code; inferred unless noted)

Kernels are in [`cortical/kernel/Kernels.java`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kernel/Kernels.java).

shuntRate at [:29-31](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kernel/Kernels.java#L29-L31) is the rate form of [Grossberg and Kazerounian 2011](https://doi.org/10.1121/1.3589258), eq 3. The code cites it that way (printed, per the code's citation).

Three integrated layers use shuntRate. They are [`layer/Layer4.java:67`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L67), [`Layer6.java:78`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L78) and [`Layer23.java:67`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer23.java#L67).

Non-kit loops in listparse and lightness also use it.

shuntEquilibrium at [:38-40](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kernel/Kernels.java#L38-L40) is the zero of shuntRate (K55).

habituativeRate at [:46-48](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kernel/Kernels.java#L46-L48) is called from [`pathway/GateSet.java:41`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/GateSet.java#L41) ([S15 sec 4.5](../stack-spec/subsystems/S15-foundations.md)).

Habituated gates go through [`pathway/GateSet`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/GateSet.java).

Pathway terms are in [`cortical/pathway/`](https://github.com/Hellblazer/lamina/tree/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway).

[Term.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Term.java) is a sealed interface. Its permitted kinds are Linear, Gated, Rectified, Hill, GatedHill, HillOfGated, HillTimesGate and Product (K56, unrectified).

[TermSet.java:25-80](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/TermSet.java#L25-L80) flattens each kind into primitive arrays at construction. So there is no per-cell dispatch ([:79-80](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/TermSet.java#L79-L80), [:215-309](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/TermSet.java#L215-L309)).

[Source.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Source.java) reads from a (buffer, offset) pair.

[Surround.java:14-48](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Surround.java#L14-L48) computes inhibition as coef times (total minus own).

[WeightedSum.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/WeightedSum.java) and [SparseRows.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/SparseRows.java) (K50) skip zero taps.

That skipping is bit-identical to dense sums ([SparseRows.java:10-16](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/SparseRows.java#L10-L16)).

[Rows.java:15-27](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Rows.java#L15-L27) shares the weight array with the description. So learning writes reach the kernel (K60).

[Habituated.java:7](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Habituated.java#L7) gives the update formula. [:12](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Habituated.java#L12) is the record (cited in section 4).

Habituated and [GateSet.java:13-41](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/GateSet.java#L13-L41) update gates inside the layer's cell loop.

[RateGate.java:12-31](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/RateGate.java#L12-L31) scales the whole rate by bias and slope (K5).

[Modulatory.java:5-6](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Modulatory.java#L5-L6) is coef times H(x) times source (eq 13, p. 454). Only Layer6 uses it ([`Layer6.java:72`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L72)).

The masking term is sealed over Dense, Factored and Softmax variants.

Learning laws. [InstarLaw.java:39-135](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/InstarLaw.java#L39-L135) implements dW = alpha[d x (1 − W) − h W (total − x)]. The law is gated by a Hill of the target (KG14 eq 12). It uses a Kahan-compensated add ([Precision.java:5-14](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Precision.java#L5-L14)).

[OutstarLaw.java:22](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/OutstarLaw.java#L22) is the weight-matrix form. [LearningLaw.java:8](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/LearningLaw.java#L8) is the interface. AreaPair steps it between phases.

### 2.2 Layer roles (read from code)

[Layer4.java:33-75](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L33-L75) has drives, one OffSurround term and no Modulatory slot.

[Layer23.java:31-75](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer23.java#L31-L75) has drives and an inhibition list. It has no surround.

[Layer6.java:36-86](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L36-L86) has drives, a Modulatory term ([:72](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L72)), surround lists and gates.

[EquilibriumLayer.java:35-77](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/EquilibriumLayer.java#L35-L77) is the closed form (K55). It has no gates. It asserts decay > 0 at [:36](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/EquilibriumLayer.java#L36).

The three integrated step loops share one body. They are [Layer4](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L59) from :59, [Layer23](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer23.java#L56) from :56, and [Layer6](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L66) from :66.

Each loop reads x, forms p and q, and computes rate = g times shuntRate over scale. Then it runs RateCheck, an Euler write, and a gate update. The loops differ only in how they form p and q.

Layer6's modulatory term reads Kernels.heaviside(x) of the cell's own current state ([Layer6.java:72](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L72)).

That value depends only on the current buffer. So it can be computed before the loop, in a separate pass over cur.

The step loops do not call TermSet.fill. A grep of `layer/*.java` for `.fill(` finds no caller.

Each step evaluates drives.eval and surround.eval for each cell, inside the loop. A shared body with precomputed p and q therefore needs an added precompute pass. Its buffers would be allocated at construction (inferred). Its cost is not measured.

### 2.3 Module interface and joins

[CorticalModule.java:24-225](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L24-L225) holds a state slab. The slab is laid out [variable][cell][batch], with batch innermost.

The module has two buffers, cur and next, used in turn ([:58-60](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L58-L60)). It also has a scratch buffer and a table of five buffers ([:31](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L31)).

phaseA() ([:121](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L121)) reads the current state only. phaseB(dt) ([:138](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L138)) writes next.

phaseAPrime ([:183](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L183)) recomputes for K57. swap() ([:201](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L201)) swaps the two buffers.

The javadoc ([:21-22](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/CorticalModule.java#L21-L22)) says that nothing allocates after construction. The kit reader found no allocation on the step paths (read).

[Projection.java:12-28](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/Projection.java#L12-L28) is a record of Term[] and gates. It has no step.

[AreaPair.java:1-179](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/AreaPair.java#L1-L179) holds two modules. It takes one simultaneous Euler step. The order of the stages is set by [StagePlan.java:1-228](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/StagePlan.java#L1-L228) (K57).

[AlgebraicChain.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/AlgebraicChain.java) was not read.

Interareal routes. LAMINART joins V1 and V2 through a Projection ([LaminartCircuit.java:251](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L251)). That Projection sits inside a CorticalModule pair ([:237-279](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L237-L279)).

The kit has Projection terms for the printed feedforward and feedback routes. It was not checked whether all printed routes are present.

Thalamic loops. RG01 prints layer 6 gains A and B on LGN (eqs 4 to 7); the pathway number 12 is a reader label. In SMART, the PULV is driven by layer 5 (printed).

The kit has no LGN or PULV part (inferred from absence in cortical/). The LAMINART front end replaces LGN.

`LaminartFrontEnd.lgn` is defined at [`laminart/LaminartFrontEnd.java:249`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartFrontEnd.java#L249). It is called at [`laminart/LaminartCircuit.java:222-223`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L222-L223) (read).

Basal ganglia loops. TELOS and lisTELOS use opponent on-off channels and transmitter-gated dipoles. The lisTELOS basal ganglia blocks are eqs 33 to 48 of Silver, Grossberg, Bullock, Histed and Miller 2011 (held as 1.12.404). The extract reads them from machine-extracted T3 text, and its eq 33 shows no striatal drive term, which it infers was lost in extraction and has not checked against the PDF ([`papers/1.12.404.md`](../stack-spec/papers/1.12.404.md)).

The kit has no part for these (inferred; a grep for dipole in cortical/ is empty).

TELOS constants mostly reconcile. The printed SC factor 800 is wt_tau_sc times wt_snr_sc, which is 10 times 80, in the code. The striatal 30 and 50 are two channels. The SNr coefficients 54 and 80 are not traced.

The printed values are in [`listelos.md`](../laminar/circuits/listelos.md) and [`telos.md`](../laminar/circuits/telos.md). The paper is [Brown, Bullock and Grossberg](https://doi.org/10.1016/j.neunet.2003.08.006), held as 1.12.388. Its title page gives 14 August 2003 as the final revision. The journal year, cited elsewhere as 2004, is not checked ([P6 sec 3](../stack-spec/spec-parts/P6-lineage-and-traceability.md)). The code is in the [TELOS mirror](http://ccsrv1.psych.indiana.edu/cclab/images/cclab_files/telos_gpl.tar.gz).

### 2.4 Learning as parts

Learning runs as LearningLaw instances, stepped by AreaPair (K60, [RDR-099](../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md)).

AreaPair refuses a law on a staged pair ([AreaPair.java:72-74](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/AreaPair.java#L72-L74); K57). It refuses a law at batch above 1 ([AreaPair.java:76-78](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/AreaPair.java#L76-L78)).

The reason is that per-member weights (K4) are not built (K60; measured by refusal). A pair with no law runs at any batch (read). The constructor checks only that lower and upper batch match ([:64-65](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/AreaPair.java#L64-L65)).

The Kahan pair is used for precision. The measured cost is +643 ns per 13.4 microsecond step at 205 chunks (+4.8%, [RDR-099](../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md)).

RDR-099 also found that Rows cloned SparseRows.value. As a result, a learning write never reached the kernel. This was fixed, and it is covered by SumPassSharesWeightsTest (measured).

Three learning paths are outside the laws. The list store and recall moved to FP32 in [823144f](https://github.com/Hellblazer/lamina/commit/823144fba75fa09c40b3c8c3d43a8d8e6b5fac17).

The outstar update in [ListStore.java:194-200](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListStore.java#L194-L200) is float with Kahan compensation. The store has no double state in its hot loop (read).

In [ListRecall.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java), the cue update ([:121](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java#L121)) and the Y write ([:153](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java#L153)) are float.

So are f1 (`float[][] f1`, [:113](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java#L113)) and the td accumulator ([:147-150](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java#L147-L150)) (read at 2f7457b).

[Commitment.java:149-179](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L149-L179) implements the instar-shaped commitment law. Its exact exponential relaxation is at [:172](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L172), and the blend at [:121-124](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L121-L124). The class javadoc (lines 10 to 54, with gain A at :30) is not the law, so this section does not use it as evidence ([spec DR21](../stack-spec/specification.md)). Whether the law sits outside InstarLaw is inferred from the file layout and not traced further.

### 2.5 Search as parts

The match package (cortical/match/) holds Commitment (commitment k_J and the weight law). It also holds MatchReset (chunk gate and reset, [:246-266](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L246-L266)).

It holds SearchLearner (279 lines, not read in full), IdentityTags and WmEligibility (not read).

MatchReset cites [Boardman et al. 1997](https://doi.org/10.3758/bf03213112) for eqs 13 and 14. Those equations are printed in Grossberg, Boardman and Cohen 1997 (held as 1.12.311, p. 497; DOI 10.1037/0096-1523.23.2.481). The DOI the code cites, 10.3758/BF03213112, belongs to the 1999 paper: the full reference in 1.12.585 is Boardman, Grossberg, Myers and Cohen 1999 (Perception & Psychophysics). That paper has none of the equations, so the citation pairs the 1997 authors and year with the 1999 DOI ([P3 sec 7](../stack-spec/spec-parts/P3-learning-and-search.md); [P6 sec 3](../stack-spec/spec-parts/P6-lineage-and-traceability.md)). lamina-cna records the year as unresolved.

ART search is not laminar in the printed ART papers. Placing it on the cortical mapping is inferred.

### 2.6 Cost of per-kind term dispatch

An RDR-093 Phase 1 alternative was timed. Option b uses typed term kinds, with a TermSet in struct-of-arrays form. The timing used a local harness, not JMH. The machine was an M-series Mac under Oracle GraalVM.

At B = 1, the baseline took 667 ns (3.7x the oracle). Option b took 840 ns (4.7x). At B = 3, the baseline took 1776 ns and option b took 2090 ns.

Phase A was at parity (about 205 and 216 ns). Phase B was about 40% slower in the refactor (430 to 600 ns).

With TermSet.eval stubbed to zero, the step still cost 486 ns (2.7x the oracle). The rest is per-kind loop overhead, about 0.4 to 0.7 ns per loop. There are six loops and 44 evaluations per step. The gates cost about 100 ns.

Option b did not reach the 1.2x threshold. The [RDR-093 post-mortem](../../rdr/post-mortem/093-laminar-cortical-module.md) records that threshold as replaced by the measured cost.

### 2.7 Timing

The printed rates and constants do not share one time axis. The spectral timing models START (Grossberg and Merrill 1992, held as 1.12.349) and nSTART (Franklin and Grossberg 2017, held as 1.12.381) differ in unit: START's spectrum reads in an implied 1000 ms unit, and nSTART's rates are in milliseconds. LIST PARSE uses 100 ms units, and the motion, grid, ARTPHONE and pARTSCAN constants each use their own. A build that puts two of these models on one clock needs a conversion that no paper prints ([specification sec 5.1](../stack-spec/specification.md); [P4 Table 2](../stack-spec/spec-parts/P4-timing-dynamics-stability.md)).

The kit integrates by forward Euler. Its guard against an unstable step, `layer/RateCheck.java`, is off unless it is switched on. The printed methods differ. YG04 (Yazdanbakhsh and Grossberg 2004, held as 1.12.298) uses forward Euler at 0.0002 s, the motion model 332 uses forward Euler at 0.001 s, the grid model uses forward Euler at 2 ms, START uses LSODA (a solver that switches between stiff and non-stiff methods), nSTART and the cerebellar model use fourth-order Runge-Kutta, and Potjans and Diesmann step at 0.1 ms. SMART, BBG (Brown, Bullock and Grossberg 1999, held as 1.12.412), MOTIVATOR and TELOS print no step ([specification sec 5.2](../stack-spec/specification.md); [P4 Table 3](../stack-spec/spec-parts/P4-timing-dynamics-stability.md)).

No lamina circuit has a printed stability result for its parameter set. The timing circuits START, nSTART, MOTIVATOR and BBG have no printed Liapunov function (a Liapunov function is a scalar that decreases along every trajectory of the system, and its existence shows stability). The printed ART 1 condition L > 1 for the instar asymptote is not met by the kit's printed sets, which use L = 1 and 1/2. A build that claims stability states its own argument ([specification sec 5.3](../stack-spec/specification.md)).

Habituative gates take their constants from the printed rule by a fixed mapping. The kit's lambda is the rate times the printed constant, and a rate that multiplies both terms of a printed gate scales eps, lambda and mu together ([P4 "Timing decisions", item 17](../stack-spec/spec-parts/P4-timing-dynamics-stability.md); P4, transmitter gates).

Five of the timing decisions in specification sec 8.2 are these, and their status (settled, adopted or open) is kept there: O31 (the dopamine decay in MOTIVATOR), O32 (the driver of the Now Print), O33 (ART 1 L > 1 and the split of d and h), O37 (the time unit for spectra and rates) and O38 (START's channel count and rate formula). O37 sets the unit that the conversions in the first paragraph depend on. The full set of decisions is in [specification sec 8.2](../stack-spec/specification.md).

## 3. Composition map

![Composition map of target circuits against kit parts](figures/composition-map.svg)

Built laminar circuits.

cARTWORD ([CartwordCircuit.java:102-171](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/cartword/CartwordCircuit.java#L102-L171)): Layer6, Layer4 and Layer23 for F, E, CI and Y, X, CL. It has two CorticalModules, a Projection and an AreaPair. It uses the kit fully. It has no missing structural part. The reset is not a kit term. Learning is off, because the weights are fixed.

LIST PARSE, kit circuit ([ListParseKitCircuit.java:120-177](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseKitCircuit.java#L120-L177)): Layer4 X, Layer6 Y, Layer23 C, a Projection. InstarLaw and OutstarLaw run through AreaPair ([:172-177](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseKitCircuit.java#L172-L177)). It uses the kit fully. It lacks the layer 5 relay. The printed model also omits that relay ([`circuits/list-parse.md:26`](../laminar/circuits/list-parse.md)).

LIST PARSE motor ([ListParseMotorCircuit.java:93-125](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseMotorCircuit.java#L93-L125), step [:146](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseMotorCircuit.java#L146)): Layer6 wrappers in two CorticalModules.

The motor field and plan selection call Kernels.shuntRate in their own loops. These are [MotorPlanField.java:127](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/MotorPlanField.java#L127) and [PlanSelectionField.java:75](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/PlanSelectionField.java#L75).

They have no Layer or CorticalModule. It lacks a named VITE or DIRECT part.

LIST PARSE rank ([ListParseRankCircuit.java:87-104](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseRankCircuit.java#L87-L104)): Layer6 with Shunt e = 0 (additive form). Transients go through Total. [RankMap.java:98](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/RankMap.java#L98) is its own loop.

KG14 masking field ([Kg14Circuit.java:154-196](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Circuit.java#L154-L196)): Layer4 X, Layer6 Y, Layer23 C, two CorticalModules, and masking from Kg14Selection. It has an InstarLaw for eq 12 ([:190-194](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Circuit.java#L190-L194)). Kit use is complete for the circuit. Learning and selection logic are outside it.

LAMINART ([LaminartCircuit.java:237-279](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L237-L279)) has a CorticalModule for V1 and V2. It has a Projection ([:251](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L251)). It has an EquilibriumLayer for the eq 15, 18, 22 and 23 populations ([:276-277](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L276-L277)). It also has the LGN front end ([:222-223](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L222-L223)).

Kit use is complete for the circuit. Five settings differ from print in the core5-cg4 build. W+ is 0.5254. Complex-cell gain is 4. Lambda is 0.9897. V1 T+ is 0.7801. Gamma is 0.2582. They are recorded as departures ([RDR-095](../../rdr/RDR-095-laminart-on-the-laminar-kit.md), [RDR-096](../../rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md)).

Built non-laminar or partly kit circuits.

Lightness front end ([`docs/lightness/README.md`](../../lightness/README.md), [lightness/*](https://github.com/Hellblazer/lamina/tree/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/lightness)): kernels only, with its own [HorizontalCellNetwork.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/lightness/HorizontalCellNetwork.java) solver. The solver has 423 lines, with loops at [:71-107](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/lightness/HorizontalCellNetwork.java#L71-L107).

It has no CorticalModule, Layer, Projection or WeightedSum (inferred from reading). Two of the eight scoreboard circuits are outside the stack. The count is not traced to a line of the [lightness README](../../lightness/README.md).

Filling-in ([fillingin/SurfaceFillIn.java:47-226](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/SurfaceFillIn.java#L47-L226)): no kit use. The file has no imports.

The constructor takes only a BoundaryGate ([:47](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/SurfaceFillIn.java#L47)), so there is no batch dimension.

Its own matrix-free conjugate gradient runs on a gated Laplacian. The backward Euler is at [:96-107](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/SurfaceFillIn.java#L96-L107). The forward Euler is at [:111-117](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/SurfaceFillIn.java#L111-L117). The stencil is at [:147-150](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/SurfaceFillIn.java#L147-L150).

[BoundaryGate.java:34-59](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/BoundaryGate.java#L34-L59) is fed by LaminartBoundary and LightnessBoundary.

List store and recall ([ListStore.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListStore.java), [ListRecall.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java); [RDR-102](../../rdr/RDR-102-list-store-and-recall.md)): no kit change is claimed. It composes KG14's field, extended to lists of 5. It also uses the read-back and motor side of LIST PARSE.

Given the correct chunk cue, run 3 replayed 300 of 300 lists exactly across 30 draws of 10 lists. The frozen-field recognition check on those draws recognized 269 of 300 lists. [Run 3 draw records](../../list-store-recall/run3/draws.tsv).

The hand loops are FP32 since [823144f](https://github.com/Hellblazer/lamina/commit/823144fba75fa09c40b3c8c3d43a8d8e6b5fac17) (section 2.4).

Unbuilt non-laminar circuits, with the parts they need. A row that names a held extract rests on it; the rest come from the beyond reader's T3 snippets.

CogEM and MOTIVATOR (drive, emotion, dopamine) need a gated dipole, an arousal source and a modulatory projection. MOTIVATOR is held as 1.12.395, the technical report of Dranias, Grossberg and Bullock 2007 (CAS/CNS TR-2007-020), which has no DOI. The catalog title of 1.12.395, "Cognitive-emotional interactions: MOTIVATOR", does not match the PDF, whose title is "Dopaminergic and Non-Dopaminergic Value Systems in Conditioning and Outcome-Specific Revaluation" ([`papers/1.12.395.md`](../stack-spec/papers/1.12.395.md), line 3 and sec 9). The 2008 journal version is not held ([specification sec 8.2, O31](../stack-spec/specification.md)). Printed: the phasic dopamine cell S1 is eq 28, and the tonic baseline S2 is its time average, (1/5) dS2/dt = S1 − S2 (eq 29, p. 60).

The same paper gives D1 and D2 with (1/3) dD/dt = −D + 20N (eqs 32 and 33, p. 61). LTM decays during a dopamine dip: eqs 36, 38, 39 and 41 (pp. 62 and 63) decay the weights by 2 D2 W, while eqs 8 and 9 (p. 52) write (B + D2) W with B unprinted (decision O31). The held CogEM sources are listed in the known-gaps paragraph of section 0.1.

VITE, AVITE and DIRECT (reaching, handwriting, saccade release) need a difference vector, a GO signal and a target input. Printed: VITE dV/dt = alpha(−V + T − P) (the equations of record are eqs 2 to 9 of Bullock and Grossberg 1988, held as 1.12.363; [S13 sec 2](../stack-spec/subsystems/S13-eye-motor.md)). The 1988 survey, [Grossberg 1988](https://doi.org/10.1016/0893-6080(88)90021-4), states VITE only in prose at its eqs 109 and 110, and prints neither alpha nor G(t) (1.12.367; [S13 sec 2 row 2](../stack-spec/subsystems/S13-eye-motor.md)).

The difference vector D and the GO signal G appear in Grossberg 2020 (manuscript, no DOI found). They also appear in [Grossberg and Pearson 2006](https://doi.org/10.1037/a0012618) technical report TR-06-002.

The DIRECT technical report is held as 1.89.2, with a 1992 header ([P6 sec 3](../stack-spec/spec-parts/P6-lineage-and-traceability.md)). The published article is cited as [Bullock, Grossberg and Guenther 1993](https://doi.org/10.1162/jocn.1993.5.4.408). That year is not checked.

The target input in LIST PARSE is [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618), eq 16. Lamina has VITE-shaped trajectory stages in the motor files. It has no named VITE part (inferred).

Spectral timing needs a spectral component bank and a habituative transmitter in each channel. Printed: g_i = gamma((t − (i−1)dt)²)(B − (t − (i−1)dt)²·⁹), with dt = .06. The source is [Paine, Grossberg and Van Gemmert 2004](https://doi.org/10.1016/j.humov.2004.08.024), eq 2, AVITEWRITE (held as 1.12.319, whose full reference gives the three authors; the title line abbreviates them to Paine 2004).

In nSTART ([Franklin and Grossberg 2017](https://doi.org/10.3758/s13415-016-0463-y), held as 1.12.381) the channels differ in their activation rate r_j, which runs from 0.171 to 0.016 over 20 channels (eqs 20 and 21, p. 67). The habituative transmitter of eq 22 has the same constants, eps 0.5 and lambda 10, in every channel, and eq 23 is the gated sampling signal ([`papers/1.12.381.md`](../stack-spec/papers/1.12.381.md)). START and nSTART, and the time unit their rates need, are in section 2.7. Lamina has none.

ART search, match and reset need a match and reset term and a vigilance parameter. The models are ART1, ARTMAP, Fuzzy ARTMAP, ART-EMAP, FasArt and ART 3. Printed: the [Fuzzy ARTMAP](https://doi.org/10.1109/72.159059) reset (eqs 5 to 7 and eq 34).

The [ART-EMAP](https://doi.org/10.1109/72.392245) vigilance (eqs 7 and 12). The [ART 3](https://doi.org/10.1016/0893-6080(90)90085-y) reinforcement reset at rho = .9.

FasArt T_J and RESET use A_T = .5, B_T = 1, A_R = 5 and B_R = 1. The source is [dFasArt](https://doi.org/10.1016/j.neunet.2008.09.018), Cano-Izquierdo, Almonacid and Pinzolas 2009. Lamina's match package is the cortical counterpart (inferred).

ARTSCAN attention shroud needs a gated dipole and the attention modulatory term. The source is [Fazl, Grossberg and Mingolla 2009](https://doi.org/10.1016/j.cogpsych.2008.05.001), held as 1.12.392. Printed: the shroud is the spatial attention cell A_ij of eq 29, shunting, with its kernels in eqs 30 and 31 and its habituative gate y^A in eq 32. No opponent pair appears in eqs 29 to 32, so the need for a gated dipole rests on the reset that moves the shroud, which this document has not traced (inferred). Eq 41 is the object integrator that the shroud keeps active, (1/2000) dQ/dt = −.01Q + 400[O − .5]⁺ y^O − (.1 + Q)(R_WHAT + R_WHERE), and eq 35 is the reset R_WHERE that the shroud's collapse releases ([`papers/1.12.392.md`](../stack-spec/papers/1.12.392.md), sec 2 and the equation table).

GridPlaceMap ([Pilly and Grossberg 2012](https://doi.org/10.1162/jocn_a_00200), and 2013) has place output P_k and lateral inhibition beta (eqs 12 and 13). Stripe cells appear in the 2012 model description.

The 2013 code in the mirror is MATLAB without a licence. It was read for method ([mirror origin](https://github.com/ModelDBRepository/148035)). It is not laminar.

TELOS and lisTELOS need opponent channels, transmitter-gated dipoles and a gating stage. They are already described in [`circuits/telos.md`](../laminar/circuits/telos.md) and [`circuits/listelos.md`](../laminar/circuits/listelos.md). Lamina has no build of them.

The circuit notes auditory-streaming-speech, 3d-laminart, artscan-family and store were not checked by the readers of this document. The stack specification reads their models from extracts: 3D LAMINART in [S04](../stack-spec/subsystems/S04-depth.md), the ARTSCAN family in [S06](../stack-spec/subsystems/S06-object-scene.md), ARTSTREAM (1.12.324) in [S09](../stack-spec/subsystems/S09-chunking-language.md) and STORE in [S08](../stack-spec/subsystems/S08-working-memory.md). This section has not been rewritten from those readings.

## 4. Non-laminar parts and where they attach

![Non-laminar parts and their attachments to a laminar module](figures/nonlaminar-attachments.svg)

Gated dipole with tonic arousal. It ranks highest among the non-laminar parts by the number of items it unlocks.

Printed: a dipole with tonic arousal I and an off-output O2 = [x6]+. The source is Grossberg and Schmajuk 1987, Psychobiology 15(3):195-240, eqs 4 to 17 on p. 203, with constants in the Fig 13, 18 and 20 captions (pp. 212, 218, 220), held as 1.12.369 ([extract](../stack-spec/papers/1.12.369.md)); its transmitter law is eq 2, dy/dt = B(1 - y) - C S y, with mu = 0. The catalog record of 1.12.369 carries the title and DOI of Grossberg and Levine's Applied Optics paper, which is not held.

Push-pull c' = −eps c + (1 − c)(1 + a) − c(1 − a). The source is [Gnadt and Grossberg 2008](https://doi.org/10.1016/j.neunet.2007.09.016), eq 113, SOVEREIGN model.

The transmitter form dz/dt = A(B − z) − cs z is in the mirror's [dipole.c](https://web.archive.org/web/19970703174041/http://cns.bu.edu/pub/cn520/dipole/dipole.c) (read for method).

Lamina has the habituated gate, dZ/dt = eps(1 − Z) − Z(lambda s + mu s²) ([`pathway/Habituated.java:12`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Habituated.java#L12), [`GateSet.java:41`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/GateSet.java#L41)).

That is the cARTWORD eq 18 and 19 form ([GK11](https://doi.org/10.1121/1.3589258), held as 1.12.302; [resonance note](../laminar/resonance.md#what-holds-list-chunk-competition-open)).

Missing: the opponent pair with tonic arousal as one part. Attachment: as a pathway property on any layer's on and off channels (inferred).

The dipole feeds CogEM, MOTIVATOR, reset after arousal, spectral timing, and the chunk gates in cARTWORD and LIST PARSE.

VITE and DIRECT attach to a laminar module through the layer 6 target input of LIST PARSE. The source is [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618), eq 16. Spectral timing gates the VITE GO or outflow path (inferred).

CogEM attaches to layer 6 or 2/3 of an area by a modulatory projection (inferred). The shroud gate attaches at the attention term.

Grid and place maps do not attach to the laminar stack. They can take a stripe input as a self-organising map (inferred).

TELOS basal ganglia gating attaches at the target layer through opponent channels (inferred).

## 5. The kit against the architecture, gap by gap

Each gap carries, in parentheses, its number in the specification's gap catalogue, G1 to G27 ([P5 sec 1](../stack-spec/spec-parts/P5-kit-coverage-and-build-order.md); ranked in [specification sec 6](../stack-spec/specification.md)), or the reason it has none. The specification's catalogue is wider: G1 to G7, G9 to G13 and G18 to G24 have no counterpart here, and of those G2 is a parameter note, not a gap (specification sec 6).

Gap 1 (G16), no modulatory slot on layer 4 ([Layer4.java:33](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L33)). It blocks the modulatory reading of 6-to-4 (C1). It is needed only after C1 is decided (inferred).

Gap 2 (G15), no gated dipole or opponent-channel part. A grep for "dipole" in cortical/ is empty (read). CogEM, MOTIVATOR, the shroud and TELOS need this part (section 4).

Gap 3 (G14), no gate-on-activity term. [MatchReset.java:246-266](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L246-L266) is a hand-written chunk gate.

It updates gate[j] += dt·(kappa·a·h·(1 − R) − lambda·R). It applies a multiplicative decay, c *= 1 − dt·iota·R.

Its h comes from a local signal() function, not from Kernels.hill. [:250](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L250) is the identity-tag path. [:265](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L265) is the ART path.

Habituated gates a state, not an activity. RateGate scales the whole rate ([RateGate.java:12-31](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/RateGate.java#L12-L31)).

[smart.md](../laminar/circuits/smart.md) needs the synchronous match with reset gate. That gate has this shape (printed; `smart.md`).

Chunk habituation (cARTWORD eq 18 and 19, [GK11](https://doi.org/10.1121/1.3589258)) and the match gate are different forms. [Roadmap item 6](ROADMAP.md#item-6) decides which form the dipole uses.

Gap 4 (G26), lattice filling-in with boundary gating and batch. [SurfaceFillIn.java:47-226](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/SurfaceFillIn.java#L47-L226) has no kit use and no batch dimension.

The lattice coupling in [LaminartLattice](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartLattice.java#L81-L106) is a precomputed SparseRows. It is set up at construction only.

A gated-Laplacian pathway term is needed, or a batched SurfaceFillIn (inferred).

Gap 5 (no G-number: P5 sec 1 has no row for it; P3 sec 1 records the store's outstar as a departure of the store, a time mean of Y in place of the eq 8 endpoint, and specification sec 7 step 5 cites this gap only for the FP32 change), per-item vector learning law. The list store and recall have been FP32 since [823144f](https://github.com/Hellblazer/lamina/commit/823144fba75fa09c40b3c8c3d43a8d8e6b5fac17). So the earlier double-precision claim no longer holds (section 2.4).

OutstarLaw has a SparseRows shape. The vector-per-item form has no kit home. [ListStore](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListStore.java#L194-L200) runs that form as a Kahan-compensated outstar (read).

[RDR-102](../../rdr/RDR-102-list-store-and-recall.md) records no K-record for it, at [2f7457b](https://github.com/Hellblazer/lamina/commit/2f7457b293c113109bf180e8cd4b8221011f3da7).

Gap 6 (no G-number: engineering debt, not a missing printed law; P5 sec 1 and specification sec 6 list it after the catalogue), duplicated shunt step body. [Layer4](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L59-L75) (:59-75), [Layer23](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer23.java#L56-L74) (:56-74) and [Layer6](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L66-L85) (:66-85). Section 2.2 explains what a shared body needs.

Gap 7 (no G-number, for the same reason as gap 6), duplicated kernel builders. Gaussian and bipole kernels are built in four places. They are [LaminartOrientations.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartOrientations.java), [LaminartFrontEnd.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartFrontEnd.java), [lightness/BorderNormalizedGaussian.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/lightness/BorderNormalizedGaussian.java), and [LaminartLattice](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartLattice.java). The files were read. Line numbers were not re-checked in this revision.

Gap 8 (G27), Commitment law outside InstarLaw. [Commitment.java:149-179](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L149-L179), with the blend at [:121-124](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L121-L124) and exact relaxation at [:172](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L172).

This is InstarLaw's form plus a commitment factor, as read from the law at :149-179 (not traced further). The javadoc is not used for it ([spec DR21](../stack-spec/specification.md)).

Gap 9 (G25), per-member weights (K4). Not built (K60; [RDR-093](../../rdr/RDR-093-laminar-cortical-module.md) and [RDR-094](../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) records). A batch above 1 with a learning law is refused ([AreaPair.java:76-78](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/module/AreaPair.java#L76-L78)).

No circuit in the table above is built to learn at batch above 1. So the gap blocks no current circuit (read from the table). The records name none either.

Gap 10 (G17 for the thalamic populations; the basal ganglia part has no G-number, because the specification carries the basal ganglia gate as handoff H12 of build step 11 and the dipole it needs as G15), thalamic and basal ganglia parts. None in cortical/. S14 searched for the thalamic populations, and the grep returns comments only ([S14 sec 8.3](../stack-spec/subsystems/S14-laminar-thalamocortical.md); P5 G17).

Gap 11 (G26 for filling-in; lightness as kit layers has no G-number, because it is a move of a built solver, deferred as [roadmap item 15](ROADMAP.md#item-15), and specification sec 7 step 1 tests the solver as built), lightness and filling-in outside the kit. Two of eight scoreboard circuits are outside the stack. The count is not traced to a line of the [lightness README](../../lightness/README.md) (read).

Gap 12 (G8), spiking. No spiking classes in cortical/ (read; [`spiking-laminar.md`](../laminar/circuits/spiking-laminar.md) agrees). Spiking is out of kit scope by design (record).

Gap 13 (G17, its layer 5 part), the layer 5 role. It is not in the kit. The printed roles differ (section 1.2 lists four). No kit role can be assigned until a record decides the layer 5 role ([roadmap item 14](ROADMAP.md#item-14), in section 9).

Hot-path allocation. [ListRecall.java:103](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java#L103) allocates a noise array once per call, not once per step (read). The kit's step paths were checked for allocation, and none was found (read).

## 6. Design rules from lamina's record

1. Each kit change is its own numbered record (K-numbered in the RDR). It is written before either circuit's design. It has an owner record and a view from the other circuit's owner. A kit change is decided only when both records exist (records; kit-codesign-094-095 protocol; [RDR-095](../../rdr/RDR-095-laminart-on-the-laminar-kit.md)).
2. Look for an existing kit part before adding a term. Three kit records (K52, K53, K54) were withdrawn or superseded. Projection and Layer23 already covered them ([RDR-095](../../rdr/RDR-095-laminart-on-the-laminar-kit.md) table; measured by record).
3. Measure each kit change's cost with JMH against the step before the change. Set thresholds from the measurement. The K1 regressions and [RDR-093](../../rdr/RDR-093-laminar-cortical-module.md)'s 3.9x, against a 1.2x guess, are the evidence ([RDR-094](../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) cost record; measured).
4. Refuse configurations that the kit does not support. Do not run them silently. K60 refuses a law on a staged pair and a law at batch above 1 (AreaPair).
5. Role kernels branch on nothing. Differences between circuits go into description data, Projection and assembly ([RDR-093](../../rdr/RDR-093-laminar-cortical-module.md) Gap 3; [RDR-095](../../rdr/RDR-095-laminart-on-the-laminar-kit.md) K56 and K53 decision). [RDR-102](../../rdr/RDR-102-list-store-and-recall.md) composed two circuits without a kit change. RDR-102 closed on 2026-12-13. This is one example of composing existing circuits.
6. Name each reading, departure and held-out set with its evidence class (measured, printed or inferred) before any selection. The sources are [RDR-093](../../rdr/RDR-093-laminar-cortical-module.md) takeaway 4, [RDR-094](../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) and [RDR-100](../../rdr/RDR-100-printed-equations-as-the-spec.md).
7. Printed equations are the spec. Figure values are reported, not fitted. See [RDR-100](../../rdr/RDR-100-printed-equations-as-the-spec.md) decision points 1 to 4 and its Gap 2 (a refit failed Figure 6A).
8. Probe the model from several random starts before any figure comparison. State the start protocol. [RDR-096](../../rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md) found 36 of 41 converged starts off the from-rest state (measured).
9. Run the cheapest isolating test first. That means the coupled circuit once, the power control, V21 = 0 and the fixed-point ceiling. Four records ran their cheap check late (records lesson 2).
10. Each measure of absence needs a partner measure of presence. It also needs a null control at the printed value ([RDR-098](../../rdr/RDR-098-laminart-combined-levers-w-minus-and-stable-states.md); [RDR-097](../../rdr/RDR-097-laminart-circuit-defects-behind-the-shape-misses.md) had no blank run at peak 0.02).
11. Pre-declare criteria. Whenever a criterion changes, report the outcome under both the old and the new criterion ([RDR-097](../../rdr/RDR-097-laminart-circuit-defects-behind-the-shape-misses.md) Q4 against Q5).
12. Check each kernel and readout against an independent reference. Use a symmetric stimulus, a reflected kernel, or a readout over the footprint. The three K=6 defects were found only by audit ([RDR-101](../../rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md), lamina-c6e). The readout defect was found by lamina-c24.
13. Tolerances come from the measured envelope of the readings ([RDR-095](../../rdr/RDR-095-laminart-on-the-laminar-kit.md)'s 1e-4 tolerance against a 0.07 envelope).
14. Ablations keep the rate of the term doing the work fixed ([RDR-099](../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md) alpha confound, lamina-j3c).
15. Match the input before comparing (c2b3 against c2b4, [RDR-101](../../rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md) revision of 2026-12-12).
16. A new circuit needs K4 or a refusal (K60). This applies when it has a learning law, a batch above 1, or a staged step.
17. Name the run that protects each slow gate once the work merges ([RDR-094](../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) close; lamina-82r; [dyad CLAUDE.md](../../../CLAUDE.md)).

The record also notes that a 1-to-1 mapping between the printed model and the code is not always right. The [RDR-093](../../rdr/RDR-093-laminar-cortical-module.md) eq 17 print disagrees with itself.

Page 454 gives |J| f2(C Z). Page 455 prose writes |J| f2(C) Z. Reading A used the prose form (OR-8). These are printed-model properties, not port defects (records).

## 7. What the mirror offers as method

Use the mirror for method only. The licences are these. TELOS and the saccade generator are GPL-3. SANNDRA and KInNeSS are GPL-2. The lightness code has no licence stated. lamina is AGPL (mirror README; read). Code is not reused.

Candidate oracles. The 1D shunt equilibrium is in [CenterSurround1d.m](http://techlab.bu.edu/files/resources/software/Fillling-in_07172009.zip). Its formula is x = (BC − DE)/(A + C + E). That formula matches the form of lamina's A16. So it can test CenterSurroundContrast (read; printed form).

The 2D pairwise gate in [FillingIns.cpp:127-135](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip) (conductance 0.1 P(|dS|), flux conserved) can test HorizontalCellNetwork (read). The equilibrium-calibrated tonic input in [MODE_lip_RT.m:130](http://techlab.bu.edu/files/resources/software/MODE_GUI_070109.zip) matches the calibrate-don't-defer rule (read).

Method to consider. Missing-feature handling (Ma = M − m) applies to the match package. So does the staged epoch rule. Both are in [SelfSupervisedARTMAP.java:274-282 and :75-78](http://techlab.bu.edu/files/resources/software/SelfSupervisedARTMAP.zip) (read).

Declarative channel and rate descriptions ([SMART.nml](http://techlab.bu.edu/files/resources/software/Brain_Research_Paper_KINNESS_SMART_network.rar), [KInNeSS channels.xml](http://techlab.bu.edu/files/resources/software/KINNESS.rar)) can serve as description data. The integrator belongs to each circuit, not to the whole system (read). [SANNDRA formulas.h:137](http://techlab.bu.edu/files/resources/software/KINNESS.rar) uses a global step, which lamina avoids.

Do not copy the monoliths ([lisTELOS simulateTrial.m](https://github.com/matthewrsilver/lisTELOS), [TELOS map.cpp](http://ccsrv1.psych.indiana.edu/cclab/images/cclab_files/telos_gpl.tar.gz)). Do not copy the overload pattern either. It appears in [3D FORMOTION Layer.cpp](http://techlab.bu.edu/files/resources/software/3DFormotion.rar), where CLevel6 holds six or more update overloads.

Defects found in mirror code (read, not run). [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007)'s code sets m_dPermeabilityShift = 0.04 ([AnalysisView.cpp:133](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip), [:1232](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip)). It sets m_dBh = 0.04 (:137) and 0.05 (:1235).

Lamina's [LightnessParams.java:60](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/lightness/LightnessParams.java#L60) takes beta_p = 0.08 from Table 1. It takes B_h = 0.05 at [:57](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/lightness/LightnessParams.java#L57) (per lamina).

The mirror name m_dPermeabilityShift is not shown to be beta_p. Table 1 and the paper's name for the parameter must be checked. Only then can a 0.04 versus 0.08 comparison be recorded as a defect.

The 1D filling-in MATLAB has edge index errors at lines 30-31. The first and last diagonal use the wrong PL and PR indices ([techlab zip](http://techlab.bu.edu/files/resources/software/Fillling-in_07172009.zip)).

The LAMINART spiking port has range(−1,1) loops at [LaminartWithSegmentationPyNN.py:183-184](https://github.com/HBPNeurorobotics/LaminartSegmentationNRP) and [LaminartBrainInNRP.py:361-362](https://github.com/HBPNeurorobotics/LaminartSegmentationNRP). That gives a one-sided surround (inferred defect).

Biased ARTMAP's bias argument is unused in [DEFARTMAP_Activate_Categories.m](http://techlab.bu.edu/files/resources/software/bARTMAPcode.zip). It is dead code.

Gated dipole stimulus onset is 0.4 in the comment and 0.1 in code ([dipole.c:98, 100](https://web.archive.org/web/19970703174041/http://cns.bu.edu/pub/cn520/dipole/dipole.c)). The code governs.

The instar in the [1976 code](http://techlab.bu.edu/files/resources/software/Instar_GUI_070109.zip) has no competitive term. lamina's K60 (InstarLaw) includes one. The sources are [KG14](https://doi.org/10.3389/fpsyg.2014.01053) eq 12 and [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618) (G08) eq 6. The mirror is the textbook base form, not lamina's law.

## 8. Risks and open questions

C1 decides whether layer 4 can have a modulatory term. Until the sweep in section 1.3 is run, the sign of the 6-to-4 net input is unknown. This holds over the states the circuit reaches. This is derived from the printed form.

C3 (feedback sign) is open between predictive coding and top-down ART readings. The LAMINART build uses the ART side (printed on both sides; the Bastos extract, 1.12.504, is read by S16, [S16 sec 1](../stack-spec/subsystems/S16-physiology-rivals.md)).

C5 (LIST PARSE b) is .7 in lamina. Table 3 gives .2 and is flagged suspect.

C6 (cARTWORD noise) means the reproduction depends on a noise model that the paper does not fix. Under the paper's own random noise, restoration holds on 11 of 20 and 8 of 20 seeds. So the failures are 9 of 20 and 12 of 20 (measured).

G08 learning gate near 1e-6 at printed constants ([RDR-100](../../rdr/RDR-100-printed-equations-as-the-spec.md) Gap 1; measured).

KG14 gains are printed nowhere. CHOSEN fails Figure 6A. 231 of 1,276 gain points match it, and none of them also selects at 64 and 205 chunks ([RDR-100](../../rdr/RDR-100-printed-equations-as-the-spec.md); measured).

A one-longer superset wins the selection in 9 of 80 hold-out trials at 516 to 3,609 chunks ([RDR-094](../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) addendum; measured). Scaling the masking normalizer by field size removes the misses. The cause is not traced (measured).

Engineered departures accumulate. Five settings differ from print in LAMINART core5-cg4. The K=12 build has an elongated filter, orientation competition and fallback normalization.

The [RDR-099](../../rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md) learner has a fast commit, item-set eligibility and exponent 8. Each departure is recorded.

A circuit with many departures is as much a fit to data as it is a model (records; inferred risk).

Multistability. LAMINART converges to off-rest states from most random starts ([RDR-096](../../rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md), measured). [RDR-098](../../rdr/RDR-098-laminart-combined-levers-w-minus-and-stable-states.md) found that every setting keeps a spread state from probe starts.

LIST PARSE does not reproduce the serial-recall errors of Henson et al. (1996), which the paper plots in its Figure 7 ([`docs/README`](../../../docs/README.md) scoreboard; P2 error profile empty; measured).

Lightness and filling-in are outside the kit. The lightness records were invalidated once, by a harness defect and by a solver defect (D2). Earlier results were withdrawn and measured again ([`docs/lightness/README.md`](../../lightness/README.md); measured).

[RDR-101](../../rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md) is deferred. Its bead epic lamina-82r is open at P1, with Phase 3 long runs queued (records lesson 8).

[RDR-100](../../rdr/RDR-100-printed-equations-as-the-spec.md)'s status was set by hand after nx accept refused (records lesson 10). The dyad CLAUDE.md forbids that. Both are recorded.

Open beads in the lamina tracker (bd list, open and in progress):

- lamina-jo0: RecallProbe cue on alternate steps, about half amplitude. [RDR-102](../../rdr/RDR-102-list-store-and-recall.md) reports the same defect.
- lamina-c24: in progress, readout defect.
- lamina-kz3: learner picks an untagged sibling on a partly trained field.
- lamina-e73: learner at n = 4 never crosses selection for one or two chunks. The seeds are 1, 2, 5, 6 and 7.
- lamina-0la: unchecked assumptions in MatchReset and double-precision exp on the passing path.
- lamina-8k8: SIMD.
- lamina-r5j: GPU.

Both are deferred, and both inherit K60's no-reassociation condition. Lamina-cna: MatchReset's citation year.

Licensing. Reusing any mirror code would breach its licence. The rule is method only.

## 9. Roadmap

The roadmap has 17 items, ranked. Each item names the capability it delivers, its dependencies and a falsifier. A falsifier is the result that would show the item wrong.

Costs are not estimated. No threshold has been measured for any item. Item 2 is done. Item 3 is next, after the gate of RDR-102.

The ranked list in ROADMAP.md governs the order in which work is taken up; [specification sec 7](../stack-spec/specification.md) governs the dependency order of the build, what must exist before what, and each ROADMAP item names the sec 7 prerequisites it still lacks.

Read the full roadmap, with statuses and the figure, in [ROADMAP.md](ROADMAP.md).

## 10. Revision record

Item numbers in this record refer to the roadmap as it stood before laminar resonance was inserted. That insertion is lamina-uii, now item 3. Where a sentence below names an item, the link goes to the same work under the current numbering. See the [renumbering note](ROADMAP.md#renumbering-note) in ROADMAP.md.

Sources critic.

1. Accepted. Post-mortem counts are restoration counts ([`docs/rdr/post-mortem/093-laminar-cortical-module.md:52`](../../rdr/post-mortem/093-laminar-cortical-module.md)). Failures are 9 of 20 and 12 of 20. Fixed in sections 1.6 and 8.
2. Accepted. The y equation is printed as eq 18. Its form is (1/δ)dy/dt = −y + (1 − y)(C + η⁺x) − (y + 1)ΣW⁺m. The source is [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070). The zero-drive test was rewritten as the sign of η⁺x − f(S) with a stated state sweep (section 1.3).
3. Accepted. Layer 5 is now four printed roles, including the LIST PARSE relay (section 1.2).
4. Accepted. The ListRecall citations were corrected at the time. Line :112 and the td accumulator were double. Line :120 and the Y write were float (section 2.4). Superseded: the list store and recall are FP32 since [823144f](https://github.com/Hellblazer/lamina/commit/823144fba75fa09c40b3c8c3d43a8d8e6b5fac17).
5. Accepted. AreaPair refuses a law on a staged pair, and a law at batch above 1. A pair without a law runs at any batch (section 2.4, Gap 9).
6a. Accepted. The on-centre sentence is in [Grossberg and Williamson 2001](https://doi.org/10.1093/cercor/11.1.37) (discussion). The earlier pass missed it, and the attribution is confirmed (section 1.3).
6b. Accepted as unconfirmed. The LGN sentence did not match in search, and it is marked as such (section 1.1).

Code critic.

1. Accepted. Same change as sources 4.
2. Accepted. The mirror's 0.04 is m_dPermeabilityShift. The mapping to beta_p is unverified (section 7).
3. Partly accepted. The objection that Layer6's Heaviside term cannot be carried by a precomputed p is rejected. Heaviside(x) reads cur[k], the state at the start of the step, so a pass before the loop can compute it. The critic's other two points are accepted. The step loops do not call TermSet.fill. A precompute pass with construction-time buffers is an added cost (section 2.2). That cost bears on the shared step body, old item 4, now [item 5](ROADMAP.md#item-5).
4. Accepted. [LaminartFrontEnd.lgn](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartFrontEnd.java#L249) is defined at LaminartFrontEnd.java:249 and called at [LaminartCircuit.java:222-223](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L222-L223).
5. Partly accepted. The 6-to-4 off-surround is the Hill term on layer4y ([LaminartCircuit.java:276-277](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L276-L277)), not a Layer4 role kernel. The on-centre is passed in as yDrives and was not read. The test runs against EquilibriumLayer's equilibrium (section 1.3).
6. Accepted. Gap 7 now cites files only. Line numbers were not re-checked.
7. Accepted. Habituated formula at [:7](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Habituated.java#L7), record at [:12](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/pathway/Habituated.java#L12).

Direction critic.

1. Accepted. [Item 2](ROADMAP.md#item-2) is now an end-to-end deliverable on the current kit, not a plumbing item.
2. Accepted. Item 2 no longer depends on the shared body (old item 4, now [item 5](ROADMAP.md#item-5)).
3. Partly rejected, as in code 3. The state-dependent term is compatible with a precompute pass. The design must add that pass ([item 5](ROADMAP.md#item-5)).
4. Accepted. The C1 test now states the state set and the sign criterion (section 1.3, [item 1](ROADMAP.md#item-1)).
5. Accepted. The gate-form decision (old item 5, now [item 6](ROADMAP.md#item-6)) comes first. The dipole (old item 6, now [item 7](ROADMAP.md#item-7)) depends on it.
6. Accepted. Old item 8, per-member weights (K4, now [item 9](ROADMAP.md#item-9)), no longer depends on batch above 1.
7. Accepted. [Item 16](ROADMAP.md#item-16) is split: read the CogEM equations first.
8. Accepted. The records decision is [item 14](ROADMAP.md#item-14). Lightness, now [item 15](ROADMAP.md#item-15), is deferred.
9. Accepted. Commitment (old item 12, now [item 13](ROADMAP.md#item-13)) is last and marked low value.
10. Accepted. The habituation role is printed (resonance note, claim 13). The "measured" tag is removed. The GK11 no-reversal case is a reading of the paper.
11. Accepted. K4 is no longer described as unblocking every learning circuit, because no current circuit needs it.

Rejected points: none fully. The partial rejections are code 3, code 5 and direction 3, each with the reason above.

2026-12-14, against stack-spec commit 45387e5. Applied the revision rows in stack-spec section 9 for DR1 to DR36, DR38 and DR39. The edits fall in sections 0.1, 1.1 to 1.5, 1.7, 2.1, 2.3, 2.4, 2.5, 2.7 (new), 3, 5 (gap 8) and 8, and in ROADMAP items 10 and 13; section 1.6 has no edit. DR39 added the timing subsection 2.7. Left DR37, the LIST PARSE gain (C5), because the stack-spec marks it unsettled. Where a row left a question open, the text states it open and points to its decision in stack-spec section 8.2, or to its row in the lineage table in spec-part P6, section 3. This entry supersedes two statements in the records above. Sources critic entry 2 gave the layer 4 equation without f; RG01 eq 17 (1.12.354, p. 24) prints f(sum W+ m), with f the Hill term of eq 16 (DR1). Code critic entry 5 said the on-centre was not read; it is read at `LaminartCircuit.java:232` (DR12). The same pass checked each author statement against line 3 (the full reference) of its extract. The title line abbreviates the authors, so the earlier single-author statements were wrong. The README statements for Grossberg and Raizada 2000, Grossberg, Boardman and Cohen 1997, Grossberg and Kazerounian 2011 and Paine, Grossberg and Van Gemmert 2004 now give the full lists (sections 0.1, 1.2, 1.7, 2.5 and 3). In spec section 9, DR25, DR30, DR34 and DR38 already matched the DoR; only their evidence column was corrected, and DR22's co-author claim was corrected.

2026-12-15, after the critique of the 67a1bbc revision. Removed passages that the 2026-12-14 entry left contradicting its own edits. The section 0.1 known-gaps paragraph no longer says the committed synthesis has no rows for VITE, DIRECT, CogEM, MOTIVATOR, spectral timing, GridPlaceMap and ART; it names the subsystem and extracts that cover each, and records that SOVEREIGN2 (1.12.341) prints no equations and that the nSTART paper is Franklin and Grossberg 2017 (1.12.381). In section 3, MOTIVATOR is the 2007 technical report held as 1.12.395, whose catalog title does not match the PDF; S2 is eq 29, not eq 28; and the dip decay is eqs 36, 38, 39 and 41 against eqs 8 and 9 (O31), not section 4.5.2. The nSTART channels differ in activation rate (eqs 20 and 21), not in habituation. ARTSCAN eq 41 is the object integrator, not the shroud, which is eq 29. The lisTELOS and unread-circuit-note sentences now cite the extracts and subsystems that cover them. Gap 10 now cites the S14 search. Glossary rows for ARTSCAN, BEYOND READER, GAP, GRIDPLACEMAP and SPECTRAL TIMING were brought into line. Section 5 gives each gap its G-number from P5 sec 1, or the reason it has none. Sections 1.1, 1.4, 1.5 and 2.7 now point to decisions O5, O8, O9 and O31 to O38 without asserting that they are open, because specification sec 8.2 now carries their status. Section 9 and the top of ROADMAP.md state that the ROADMAP ranks the order of work and specification sec 7 the dependency order of the build, and each ROADMAP item's Dependencies line names the sec 7 prerequisites it lacks. Items 13 and 17 record where they differ from specification sec 6 and sec 7. The extract fixes for Fang and Grossberg 2009 eq 14 and GMV01 A17 needed no edit here, because neither document restates those equations.

2026-12-15, after eleven paper extracts were folded into the stack specification. Two DoR sentences were false. Section 1.1 said article 1.12.344 is absent from the store; it is held, and it is the Grossberg 2007 technical report, not the Raizada and Grossberg 2003 article, which is still not held. Section 3 gave the gated dipole's source as Grossberg and Levine 1988 with a book-chapter DOI; the equations are in Grossberg and Schmajuk 1987 (1.12.369), and the DOI was the catalog's. The off-output's rectifier is now written [x6]+.

## 11. Ranked roadmap in brief

The ranked list of roadmap items is in [ROADMAP.md](ROADMAP.md#ranked-list-in-brief).
