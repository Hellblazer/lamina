Status: equations printed in T3 ([Brown, Bullock and Grossberg 2004](https://doi.org/10.1016/j.neunet.2003.08.006), numbered equations 1 to 56, all tags present, several lines garbled or duplicated); authors' C++ read for parameters, method only; lamina: not built.

# TELOS ([Brown, Bullock and Grossberg 2004](https://doi.org/10.1016/j.neunet.2003.08.006))

TELOS is a model of how laminar frontal cortex, mainly the frontal eye fields (FEF), works with the basal ganglia (BG) to choose between a reactive saccade (an eye movement to a visible target) and a planned one (a movement prepared in advance, with the target chosen from memory or from a discrimination cue). The paper states the model as fourteen hypotheses (abstract, printed in T3). The BG are a set of subcortical nuclei that select among competing motor programs by opening a gate, and the gate here releases a saccade only once a plan is strong enough. TELOS is the model whose gate lisTELOS (listelos.md) takes over. Grossberg's 2021 review gives the name as "TElencephalic Laminar Objective Selector" (its Fig. 41 caption); the 2004 paper does not expand the acronym.

## Papers

Brown, J. W., Bullock, D. and Grossberg, S. (2004), "How laminar frontal cortex and basal ganglia circuits interact to control planned and reactive saccades", Neural Networks 17, 471 to 510. The T3 document is in knowledge__art-papers__voyage-context-3__v1, extracted by mineru, 186 chunks, indexed 2026-10-26. Catalog DOI [10.1016/j.neunet.2003.08.006](https://doi.org/10.1016/j.neunet.2003.08.006).

Year. The catalog and the T3 metadata both say 2003 (bib_year 2003). The 2004 year is the issue year. Grossberg 2012 (the ART book, reference list) and [Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004) both cite it as 2004, and the volume 17 pages 471 to 510 are the 2004 issue. The DOI suffix (2003.08) suggests the paper was published online in 2003. I resolve the year as 2004 for citation, and flag the catalog's bib_year 2003 as an online-year value to be annotated, not a different paper. The survey's 2004 is correct.

Related T3 documents. [Brown, Bullock and Grossberg 1999](https://doi.org/10.1523/jneurosci.19-23-10502.1999) (Journal of Neuroscience 19, 10502 to 10511, "How the basal ganglia use parallel excitatory and inhibitory learning pathways to selectively respond to unexpected rewarding cues"), indexed as a T3 document with a parameter table (appendix). It is the learning model that TELOS's striatal weight rules build on, and it is a second source of constants, not checked here. [Grossberg 2021](https://doi.org/10.31083/j.jin.2021.01.406) gives TELOS in a summary figure. [Silver et al. 2011](https://doi.org/10.1016/j.neunet.2011.10.004) cites TELOS for the BG consensus that gates a saccade.

## Capability

The abstract (printed): TELOS explains how laminar circuitry of the frontal cortex interacts with the basal ganglia, thalamus, superior colliculus (SC), inferotemporal (IT) and parietal cortices to learn and perform reactive and planned eye movements. It places strategy priming and action planning in cortical layers III, Va and VI, separates these from movement execution in layer Vb, and has the BG choose among and gate competing plans. A visual stimulus may serve either as a movement target or as a discrimination cue.

Simulated tasks. Table 3 of the paper (printed) lists simulated saccadic reaction times for the task types saccade, overlap, gap, delay and choice, with the values 79, 55, 163, 233 and 210 ms in that column order. The extraction splits the table's row label from its values, so the column mapping is inferred from the header order. Table 4 lists electrophysiological cell types for FEF, STN (subthalamic nucleus), SNr (substantia nigra pars reticulata), PPC and other areas, each paired with the figure that compares it to recorded data. The paper pairs each model cell type with a figure that compares it with recorded data.

What the paper does not claim. It is a model of saccade control. The paper is about the choice of one saccade. The sequence work is in lisTELOS (listelos.md).

## Layer and pathway structure

The paper's terms, from the Methods and Results (printed in T3). The table gives each model cell type with the layer the paper names, where it names one.

| Area or nucleus (paper's name) | Model cells (paper's symbol) | Layer or site named in the paper |
| --- | --- | --- |
| FEF visual input | F^I (eq 12) | Not stated in the lines read |
| FEF layer VI, the category or arousal layer | F^G (eq 13) | Layer VI; sends arousal to a zone of FEF cells above it (Methods) |
| FEF plan layer | F^P (eq 14) | Layer III and Va, the source of the corticostriatal projection (Methods) |
| FEF output layer | F^O (eq 21) | Layer Vb, the presaccadic or movement cells (Methods) |
| FEF postsaccadic cells | F^X (eq 26) | Not stated in the lines read |
| Anterior IT | T_j (eq 5) | Not stated; the paper's "what" trace (eq 49) is at the IT-to-FEF synapse |
| PFC category cells | C_j (eq 50) | Not stated in the lines read; C_j drives layer VI through W^CG (eq 13) |
| PPC (parietal) | P_xy (eq 6) | Not stated in the lines read |
| SC (superior colliculus) | S_xy (eq 11) | Excited by PPC and FEF output, inhibited by SNr |
| Striatal direct and indirect SPNs | G^SD, G^SI (eqs 27, 30) and B^SD, B^SI (eqs 33, 34) | Receive FEF plan and IT input through adaptive weights (eqs 52 to 54) |
| GPe, GPi, STN, SNr | G^GPe (31), G^SNr (32); B^GPe (36), B^GPi (35), B^STN (37) | Standard BG output and relay nuclei |
| Thalamus (PNR-THAL, e.g. VA and VLo) | V_k (eq 38) | Excited by layer VI, inhibited by GPi |

Pathways named in the text. The direct SPN pathway inhibits the GPi and SNr, which disinhibits the thalamus or SC. The indirect SPN pathway inhibits GPe, which in turn inhibits GPi and SNr. The subthalamic nucleus (STN) is excited by FEF output (layer Vb) and inhibited by GPe, and it excites GPi. Thalamus carries a GO signal to FEF output when its activity V_k exceeds 0.5 (text after eq 22), which is the gate the BG control. Thalamic recurrent inhibition gives a winner-take-all competition among the thalamic channels (text near eq 38). The paper has three FEF zones and three BG channels, indexed k = 0 to 2. The text places k = 0 and 1 in the Where-Where zones and k = 2 in the What-Where zone (text near eqs 18 and 38).

## Equations

The paper prints equations 1 to 56 as tagged lines. The list below gives the function of each, taken from the extraction.

Eqs 1 to 4: visual input to the model: a Gaussian-weighted sum over retinotopic positions (eq 1), two time windows that give the FEF input cells their response latencies, 50 to 80 ms for the early input (eq 2) and 100 to 130 ms for the delayed input (eq 3), and a late-input term (eq 4, garbled in the extraction: the subscript of the onset time is lost). Eq 5: anterior IT, dT_j/dt = 150(1 − T_j) I_j − 30 T_j. Eqs 6 to 10: PPC, the dynamics of P_xy (eq 6), its excitatory and inhibitory inputs (eqs 7 and 9) and its recovery variable (eq 10). Eq 11: SC activity S_xy. Eq 12: FEF visual input cells F^I. Eq 13: FEF layer VI, F^G_i. Eqs 14 to 20: FEF plan layer F^P, with its excitatory and inhibitory inputs (eqs 15 and 18), the threshold function q(x, a) (eq 16), the sigmoid f^P (eq 17), and the lateral inhibition terms (eqs 19 and 20). Eqs 21 to 25: FEF output layer F^O, with its excitatory and inhibitory inputs (eqs 22, 23, 25) and the sigmoid f^O (eq 24). Eq 26: postsaccadic inhibition F^X. Eqs 27 to 29: striatal direct SPN G^SD and its inputs (eqs 28 and 29). Eq 30: indirect SPN G^SI. Eq 31: GPe G^GPe. Eq 32: SNr G^SNr. Eqs 33 to 37: the channel-level B^SD, B^SI, B^GPi, B^GPe and B^STN for thalamus-projecting channels. Eq 38: thalamus V_k. Eq 39: f^V, a square. Eq 40: habituating transmitter V^X_k. Eqs 41 to 44: second-messenger traces (B-bar for the direct SPN in eq 41, f^B in eq 42, B-bar for the silent indirect pathway SIL in eq 43, f^V in eq 44). Eqs 45 and 46: FEF plan traces F-bar^P and F-bar^PA. Eqs 47 and 48: FEF category trace F-bar^G and its sigmoid f^G. Eq 49: the IT trace T-bar. Eqs 50 and 51: PFC category cells C_j and their sigmoid f^C. Eqs 52 to 56: adaptive weights W^PSI, W^PSD, W^TSD, W^CG and W^TP. The weight laws are of the same form, a growth term toward the trace and a decay, gated by a threshold function q.

Garbling and gaps. The extraction duplicates many lines, so most equations appear two or three times. Eq 4 loses the onset subscript. Eq 15 and eq 38 are long multi-line expressions, and the extraction repeats them with partial text. Eq 2 writes "50ms" with the time window in a malformed form, but the window is clear from Eq 3. The printed set is complete in numbering (1 to 56 all present). Each equation must still be checked against the PDF for any use beyond reading.

The printed set does not include the model's nonspecific arousal, the PFC "what" or "mode" streams, or the SEF (supplementary eye field) terms. The authors' code has all of these (see Authors' code), so the code is a larger model than the printed one.

## Parameters

The paper has no parameter table. Its four tables are anatomy (Table 1), selected anatomical studies (Table 2), simulated reaction times (Table 3) and cell types (Table 4). The numeric constants are printed inline in the equations, for example 60 and 800 in eq 11, 500 in eq 14, 125 in eq 21, and 0.58 in eqs 27 and 33. The text gives one tonic input explicitly: the tonic term nu(tonic) in eq 38 is 0.0 for a thalamic cell projecting to a Where-Where FEF zone and 0.1 for a cell projecting to a What zone (text after eq 38).

The authors' code (map.params) gives the constants the code uses. For the printed equations, a number of the constants match the code's named parameters. The table lists the ones I checked.

| Printed equation and constant | Code parameter (map.params) | Match |
| --- | --- | --- |
| Eq 33: 70, 8, 2, 1.17 (striatal drive weights) | wt_plan_str_scale 70, wt_it_str_scale 8, wt_thal_str 2, wt_inh_str 1.17 | Yes |
| Eq 33 and 27: 0.58 (striatal hyperpolarization constant) | bg_str_hyp 0.58 | Yes |
| Eq 33: 50 (time scale of the thalamic-channel striatum) | bg_str_tau 50 | Yes; eq 27 uses 30 for the collicular channel, which the code names wt_tau (in BG_STR_DIR_SC, map.cpp:1318) |
| Eq 36: 0.46 and 0.25 (GPe tonic and STN) | wt_gpe_tonic 0.46, wt_stn_gpe 0.25 | Yes |
| Eq 35: 0.77 and 2 (GPi tonic and STN) | bg_gp_tonic 0.77, wt_stn_gpi 2 | Yes |
| Eq 35: 0.54 and 0.8 (GPi inhibition from striatum and GPe) | wt_str_gpi 0.54, wt_gpe_gpi 0.8 | Yes |
| Eq 38: 0.47 threshold and 3.4 (thalamic inhibition from GPi) | cx_grp_vlo_thresh 0.47, wt_gpi_vlo 3.4 | Yes |
| Eq 38 text: nu(tonic) 0.0 (Where) and 0.1 (What) | vlo_tonic 0.0, vlo_tonic_what 0.1 | Yes |
| Eq 15: 0.025 times q(F^G, 0.15) | wt_grp_plan_scale 0.025, cx_grp_sig_thresh 0.15 | Yes |
| Eq 18: 0.06 (FEF plan constant) | cx_Aplan 0.06 | Yes |
| Eq 14: 500 (plan layer rate) | cx_plan_tau 500 | Yes |
| Eq 21: 125 and 0.6 (output layer rate and threshold) | cx_out_tau 125, cx_out_hyp 0.6 | Yes |
| Eq 6: 25 (PPC rate, matched by number) | wt_tau_ppc 25 | Yes, by value |
| Eq 11: 800 and 0.3 (SC inhibition by SNr, threshold 0.3) | wt_snr_sc 80, bg_snr_sc_thresh 0.3 | Yes as a product: the SC equation (map.cpp:1373 to 1380) multiplies wt_tau_sc (10) by wt_snr_sc (80), giving 800. The threshold is bg_snr_sc_thresh. |
| Eq 32: 100 (SNr rate) | wt_tau_gp 100 | Yes for the rate; the code's SNr equation uses this name at map.cpp around line 1365 |

The code's map.params has 298 lines, most of them one name and one value. Many are not in the printed equations at all. They include the nonspecific arousal terms (na_*), the PFC what and mode streams (pfc_*, pfcmode_*), the SEF terms (sef_*, sefp_*, sefo_*), the output timing terms (oc_sac_dur, oc_burst_dur), the input timing terms (inp_*), the reinforcement terms (wt_alpha, wt_beta, wt_gamma and related), and the trace parameters (trace_alpha, cx_trace_*). The printed model has no nonspecific arousal: the words "nonspecific" and "arousal" appear in the printed text only for the layer VI arousal signal F^G.

## Authors' code

Location: the lab code mirror's telos directory, from the [Wayback snapshot dated 2024-04-15](http://ccsrv1.psych.indiana.edu/cclab/images/cclab_files/telos_gpl.tar.gz) (recorded in [docs/research/oss-capability-sweep.md](../../../research/oss-capability-sweep.md)). Files: map.cpp (2,669 lines, the simulation class), map.params (298 lines of named constants, grouped by target cell), map.vars (state layout and the defines mapSize 3, numMaps 3, numGroups 3, numIT 5, featDim 2), makefile, COPYING (GPL-3), and a sim/ tree (libsim sources and XForms interface files). Headers say "Copyright (C) 2004 by Joshua W. Brown" and carry the GPL-3 notice.

What the code is. The file header describes it as the driver for "the basal ganglia multiple-mapping theory simulation". The class mapsim has a derivative function xdot (around map.cpp line 900) that computes every state variable, and a fourth-order Runge-Kutta integrator (the rk4 engine, around line 2504) advances the state. Parameters are read through the parameter object and the generated map.params.ini include at the start of xdot (around line 920). The code's model has three mappings (numMaps 3) with what and where streams. It contains the printed model's FEF, SC and BG terms, and also the nonspecific arousal, PFC and SEF terms listed above.

Build status. I did not build it. The makefile needs a $(HOME)/sim tree with libsim and the XForms library (-lforms) and does not contain them. The survey's note that the code "does not build as is" is consistent with this, but I did not confirm it.

Use. The code is read for method and for the parameter values the paper leaves out. It is not copied into lamina, and the license (GPL-3) would bind any copied code. This is the constraint the survey set and the oss sweep recorded.

## lamina status and records

Not built. No lamina RDR, module, or doc names TELOS (a search of [docs/rdr](../../../rdr), [docs/research](../../../research), [docs/laminart](../../../laminart), [docs/cartword](../../../cartword), [docs/list-parse](../../../list-parse), [docs/masking-field](../../../masking-field) and [docs/lightness](../../../lightness) for "telos" finds only the lisTELOS and oss-sweep references noted in listelos.md and the sweep). The survey ([docs/research/laminar/sources.md](../../../research/laminar/sources.md)) lists TELOS as not built, which is correct.

The kit has the pathway types that TELOS's terms use, by the names in [CLAUDE.md](../../../../CLAUDE.md)'s architecture table: rectified terms ([x]^+ in most equations), Hill-type sigmoids (f^P, f^O, f^C with powers 8 and 10), gated and threshold terms (q(x, a) in eq 16), and habituative transmitters (V^X, B-bar). This match of term type to kit type is inferred from the names, not from a built test. A TELOS build would need the BG gate as a new assembly and the SC and thalamic stages, which are not in the kit.

## Open questions

Two constants reconcile in the [map.cpp](http://ccsrv1.psych.indiana.edu/cclab/images/cclab_files/telos_gpl.tar.gz) code. The SC-to-SNr factor is 800 in print and wt_tau_sc times wt_snr_sc (10 times 80) in code. The striatal time scales are two channels: 30 for the collicular channel (wt_tau, eq 27) and 50 for the thalamic channel (bg_str_tau, eq 33). One constant stays open. The SNr coefficients 54 and 80 (eq 32, and Silver eq 37) are not in map.params under those values: 54 is absent, and 80 appears only as wt_snr_sc. The code's SNr equation was not traced to them.

The learning constants of the 1999 Brown, Bullock and Grossberg model (its parameter table, indexed in T3) are not compared with the 2004 weight laws (eqs 52 to 56). Whether those constants are the source of the code's wt_* learning values is not checked.

The printed model lacks the nonspecific arousal and the what/mode streams, which the code has. Whether the printed model reproduces the paper's figures without them is the paper's claim, not checked here. Equations 4, 15 and 38 need the PDF before any use.
