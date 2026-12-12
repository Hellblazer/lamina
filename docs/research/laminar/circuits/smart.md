Status: equations printed in T3 (cell-level only, Methods sections 4.2 to 4.8 and 4.10 to 4.11; most numbered equations present, a few garbled or missing); lamina: not built.

# SMART ([Grossberg and Versace 2008](https://doi.org/10.1016/j.brainres.2008.04.024))

SMART is the Synchronous Matching Adaptive Resonance Theory model. It takes the match-and-reset logic of adaptive resonance theory (ART, the theory in which a learned expectation is compared with the input, and a mismatch resets the search) and places it in a laminar thalamocortical circuit: six cortical layers, the thalamic nuclei that feed them, and the thalamic reticular nucleus (TRN, an inhibitory shell around the thalamus). Its cells are spiking neurons with multi-compartment dendrites, not the rate units that lamina's kit computes.

## Papers

Grossberg, S. and Versace, M. (2008), "Spikes, synchrony, and attentive learning by laminar thalamocortical circuits", Brain Research, doi [10.1016/j.brainres.2008.04.024](https://doi.org/10.1016/j.brainres.2008.04.024). The T3 document is in knowledge__art-papers__voyage-context-3__v1, extracted by mineru, 152 chunks, indexed 2026-10-27. The catalog and the document agree on authors, venue and year. The survey's 2008 date is correct.

Two later sources describe SMART without new equations. [Grossberg 2021](https://doi.org/10.31083/j.jin.2021.01.406), "Attention: Multiple types, brain resonances, psychological functions, and conscious states", gives SMART as a figure (its Fig. 36) and a summary paragraph. Grossberg 2025, the spiking neural network review in Brain Sciences, reprints the SMART diagram as Figure 11, which T3 marks as an image not indexed as text. The 2012 ART review (Neural Networks, 2012, "Adaptive Resonance Theory: How a brain learns to consciously attend, learn, and recognize a changing world") discusses the same nonspecific thalamic reset, without the SMART equations.

## Capability

The paper claims that a match between bottom-up thalamic input and top-down cortical expectation, when it synchronizes cells across areas, drives fast learning and stable memory. In the paper's own section list (printed in T3): learning of oriented filters in the specific pathway (2.1), top-down attention and spike-timing-dependent plasticity (STDP, a rule in which the timing of pre- and postsynaptic spikes sets the sign of a weight change) (2.2), attentive matching in the specific thalamus (2.3), attentive priming through corticocortical and corticothalamic feedback (2.4), the nonspecific thalamic nucleus and mismatch negativity (2.5), layer 5 regulation of reset (2.6), predictive search through mismatch-mediated arousal (2.7), acetylcholine (ACh) control of vigilance, learning and generalization (2.8), intramodal attention (2.9), and oscillation frequency as a readout of match and mismatch (2.10). Vigilance is the ART parameter that sets how close a match must be to count. The stimuli are horizontal or vertical bars (4.2), and the readouts are local field potentials and current source densities (LFP and CSD, the extracellular signal and its spatial derivative).

The model is not a list or working-memory model. Nothing in the printed text concerns sequences of items, list chunks or item-order-rank codes.

## Layer and pathway structure

The paper's terms, from the Methods (4.1, 4.2) and the Fig. 1 to 3 captions and Table 2 (printed in T3):

Each simulated loop is a 1.2 mm thick cortical module of six layers with excitatory and inhibitory cells, a thalamic nucleus of core and matrix cells with local interneurons, and a TRN. The primary loop, analogous to LGN and V1, also has a nonspecific thalamic nucleus. The higher-order loop is analogous to the pulvinar (PULV) and V2. Each loop has 732 multi-compartment neurons (2,106 compartments), which the paper says are described by 17,415 differential equations.

The pathways named in the text are of three kinds. Driving (D) connections have large round terminals and excite the target directly. Modulatory (M) connections have small round terminals and act on the target's dendrites. Inhibitory (I) connections come from interneurons. Gap junctions (GJ) join TRN cells. The text tells the reader that the driving and modulatory forms are distinguished by terminal size (Section 1.3 discussion).

The specific pathway runs from LGN core cells to layer 4 and to layer 6I. Layer 6I contrast-normalizes layer 4 activity. Layer 5 of V1 drives the PULV, and the PULV input is matched against layer 6II of V2, which sends top-down signal back. V2 layer 6II reaches V1 layer 4 through layer 1 apical dendrites of layer 5 cells and then layer 6I, as a modulatory path. The TRN forms an off-surround that selects which thalamic cells win the match.

The nonspecific pathway runs from the nonspecific thalamic nucleus, which the paper says produces novelty-sensitive bursts on mismatch that reset the cortex, to layer 1. The nonspecific nucleus may also control cortical ACh release through the nucleus basalis (2.5b). Mismatch-driven arousal is a second route to reset (2.7).

Table 2 lists these pathways with their type and literature source. The extracted table is flagged as possibly misaligned in T3 (one row without label and values that run across cells), so layer-to-layer entries in that table are not used here. The figure captions are the more reliable statement of each path.

The layer roles in this list are the paper's, and they are not the layer roles in lamina's kit, where layers 6, 4 and 2/3 are rate-coded role kernels (`cortical.layer`).

## Equations

The Methods give cell-level equations. Each numbered equation below is the paper's number, taken from the T3 text (the extraction writes the numbers in the form "(ð1Þ"). Located by searching the extracted text of the document titled "Spikes, synchrony, and attentive learning by laminar thalamocortical circuits" (Methods section 4), and by searching the text in the Results (the text cites Eq. 1 to 27 and 29 for the cell properties and Eq. 28 for the simulations of Figs. 12 and 19).

Eq. 1: membrane current balance, C_M dV/dt = sum of the currents I_i. Eq. 2: the channel current I_i = g_Ch (V_EQ − V). Eq. 3 (untagged in the extraction, located by its place in the text): the synaptic time course g(t) as a difference of exponentials with fast and slow time constants, tau_f and tau_r. Eq. 4: the peak normalization of g(t) through the scaling coefficient p (the text cites Eq. 4 for p). Eq. 5: the adaptive weight law dw_jk/dt = lambda f_G(V_k, g_jk)(g_jk f_N(V_k)(w_bar − w_hat) + w_0 − w_jk). Eq. 6: f_G, a piecewise function of the postsynaptic voltage around a spike; the extraction cuts the second and third branches, so the full form is not usable from T3. Eq. 7: a depletion-and-recovery equation for transmitter z, dz/dt = (B − z)/tau − epsilon delta(t) z. Eq. 8: the spike indicator delta(t), set when the voltage crosses threshold from above.

Eq. 9 to 27 are the ionic-current equations. Eq. 9 gives the potassium current in the Hodgkin-Huxley form, with n raised to the fourth power. Eq. 10 is the gating equation for n, with rate functions alpha and beta in Eq. 11 and 12. Eq. 13 is the sodium current, with m cubed times h. Eq. 14 is the m rate function alpha; the extraction shows the beta rate for m (tagged 16) without tag 15, so Eq. 15 is not located. Eq. 17 gives dh/dt, Eq. 18 gives its alpha, and Eq. 19 its beta. Eq. 20 is the leak current. Eq. 21 to 27 are the calcium current (Eq. 21), its activation and inactivation dynamics (22 to 26, with the time constants and asymptotes), and the inactivation asymptote (27). The paper says the potassium and sodium currents follow Traub and Miles (2001) (Methods 4.5); the calcium equations are not attributed in the extraction.

Eq. 28 is cited in the text as used only for Figs. 12 and 19, and it does not appear on any tagged line in the extraction. Its content is not known from T3.

Eq. 29: the Gaussian weight w_ij between cells as a function of distance. Eq. 30 and 31: the extracellular potential from a current source and from a sum of sources. Eq. 32 (untagged in the extraction): the current from a line of compartments. Eq. 33: the current source density as the second difference of the extracellular potential.

Garbling and gaps. The extraction is machine output from a PDF. Eq. 6 is cut mid-expression. Eqs. 3, 15, 18 and 28 do not appear as tagged lines. The text duplicates many lines, so each equation appears two or three times with minor differences. The equations are complete enough to reproduce the cell model, but a reader must check them against the journal PDF before use.

What the printed set does not contain: the rate-coded shunting equations of the LAMINART-style layers. In the Methods, cortical and thalamic populations are spiking compartments, and the only population-level equations are the readouts (Eq. 30 to 33). I checked the list of tagged equations for any form dx/dt = −Ax + (B − x)I^E − x I^I, and found none. This is inferred from the tagged list, not from reading the whole paper.

## Parameters

The paper gives its cell parameters in Table 3 (passive properties of the cell stages, per the text in Methods 4.2). The extraction does not produce the table's values, so no values are recorded here. The equation constants (for example 0.128 and 19.5 in the gating rates, and 10 and 0.1 in the transmitter equations) are printed inline. The Methods also list the Traub and Miles rate functions, which are printed. Appendix A of the paper refers to Supplementary Table 4; its content is not recovered from the extraction.

## Authors' code

The lab code mirror has SMART's network file and the KInNeSS and SANNDRA source that run it, in [smart-versace-grossberg-2008](http://techlab.bu.edu/files/resources/software/Brain_Research_Paper_KINNESS_SMART_network.rar) (the same archive), added on 2026-12-12. Its equations were not read here. The software sweep at [docs/research/oss-capability-sweep.md](../../../research/oss-capability-sweep.md) records the lab page links as dead and lists TELOS and VisionModel as the archives it found; it does not list SMART.

## lamina status and records

Not built. No RDR, module, or doc in lamina mentions SMART or Synchronous Matching ART. A text search of [docs/rdr](../../../rdr), [docs/cartword](../../../cartword), [docs/laminart](../../../laminart), [docs/list-parse](../../../list-parse), [docs/list-store-recall](../../../list-store-recall), [docs/masking-field](../../../masking-field), [docs/lightness](../../../lightness) and [docs/fillingin](../../../fillingin) finds only the word "smart" in prose. Lamina's kit is a rate kit: state is a float array, and the kernels compute shunting rate terms ([CLAUDE.md](../../../../CLAUDE.md), the architecture table). SMART's cells are spiking and multi-compartment, so a faithful build needs a cell model the kit does not have. That reading is inferred from the kit's description and the Methods, not from a test.

A survey summary ([sources.md, corrections item 11](../sources.md#corrections-to-the-survey)) ranked SMART first, described as the list-chunk to working-memory resonance. That description does not match the paper's content. SMART is a visual and thalamocortical match model, and nothing in its text concerns list chunks. The survey file ([docs/research/laminar/sources.md](../../../research/laminar/sources.md)) does not rank SMART: its shortlist puts lisTELOS first, and it says SMART "was considered and left off". The list-chunk resonance the survey wants is in cARTWORD and KG14, not here.

## Open questions

Eq. 28 is missing from the extraction, and its role is known only from the text. Eq. 6 is cut, so the spike-timing branch of the weight law is not usable from T3. Table 3 values are not recovered. Whether the 2025 Grossberg spiking review (Brain Sciences) gives a rate-coded SMART equivalent is not checked. Whether the Grossberg and Versace 2007 and 2006 papers, which the text cites for SMART, contain equations at the layer level is not checked, because they are not in T3 as separate documents.
