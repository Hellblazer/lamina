# Canonical microcircuit for predictive coding (Bastos et al. 2012), with Douglas and Martin (2004)

Status: equations partly printed in T3 (two numbered equations in Bastos et al.; equation 1 is damaged by extraction; Douglas and Martin has none). lamina: not built; no predictive-coding code in `src/main/java`.

## Papers and tumblers

Bastos, A. M., Usrey, W. M., Adams, R. A., Mangun, G. R., Fries, P., and Friston, K. J. (2012). Canonical microcircuits for predictive coding. Neuron 76, 695 to 711, doi [10.1016/j.neuron.2012.10.038](https://doi.org/10.1016/j.neuron.2012.10.038). 98 chunks, indexed 2026-12-12 in knowledge__art-papers__voyage-context-3__v1. The catalog file is the [NIH author manuscript (PMC3777738)](https://pmc.ncbi.nlm.nih.gov/articles/PMC3777738/), 47 pages. The [survey](../README.md) (2026-12-12) recorded this paper as missing; it was added after the survey, and this file records the copy now in T3.

Douglas, R. J., and Martin, K. A. C. (2004). Neuronal circuits of the neocortex. Annual Review of Neuroscience 27, 419 to 451, doi [10.1146/annurev.neuro.27.070203.144152](https://doi.org/10.1146/annurev.neuro.27.070203.144152). 90 chunks, indexed 2026-12-12. The running header in the T3 text matches the journal citation. The catalog entry does not record where this copy came from. The survey and the corpus-fill note said no legal free copy existed; that note predates this copy.

## Capability

Bastos et al. argue for a canonical cortical microcircuit, meaning one circuit of excitatory and inhibitory populations in each cortical column that repeats across areas with minor variations. They derive the computations that such a circuit must perform from hierarchical predictive coding. In their scheme, prediction errors pass forward up the hierarchy and predictions pass back down, so that each level tries to explain its input. They then assign populations to roles: superficial pyramidal cells carry prediction errors, and deep pyramidal cells carry predictions (Section "A canonical microcircuit for predictive coding"; Table 2 is garbled in the T3 extraction, so it was not used). The paper's tested claim is a correspondence between the anatomy of the column and the connectivity that predictive coding implies, plus frequency asymmetries (superficial cells gamma, deep cells alpha and beta). Those frequency claims are derived, not measured here.

Douglas and Martin propose that the same laminar and tangential organization of spiny excitatory neurons, and the same patterns of smooth inhibitory neurons, appear wherever neocortex has been examined. Their functional model (Section "An Anatomical Model of Cortical Function") has superficial pyramidal cells in a patch receive feedforward input, feedback from deep pyramidal cells beneath the patch and from neighboring superficial patches, and cooperate to select one interpretation of their input. It is an anatomical model, not a fitted simulation.

What the [Grossberg 2021 paper](https://doi.org/10.3389/fnsys.2021.650263) says about Bastos et al. is in [canonical-laminar-circuit.md](canonical-laminar-circuit.md). Section 3.8 of that paper cites Bastos et al. (2012, p. 698) for the claim that feedback connections "convey predictions from higher cortical areas to suppress prediction errors in lower areas", and argues that such top-down signals are suppressive only, while the ART on-center is modulatory. The 2021 paper therefore treats Bastos et al. as a contrasting model, not as a special case.

## Layer and pathway structure

Populations, in Bastos's terms: superficial (supragranular) pyramidal cells in layers 2 and 3; deep (infragranular) pyramidal cells in layers 5 and 6; granular layer 4, the main input layer; and inhibitory interneurons (the review's canonical microcircuit section).

Connections, in Bastos's terms:

1. Feedforward connections originate largely from superficial pyramidal cells and target layer 4 (citing [Felleman and van Essen 1991](https://doi.org/10.1093/cercor/1.1.1)). Feedforward connections carry prediction errors.
2. Feedback connections originate largely from deep pyramidal cells and end outside layer 4. Feedback connections carry predictions.
3. Thalamic input enters primarily layer 4 and then passes to superficial layers. The review calls this a disynaptic route between thalamus and secondary areas (citing [Callaway 1998](https://doi.org/10.1146/annurev.neuro.21.1.47)). The review says forward input is split by intrinsic connections into a superficial forward stream and a deep backward stream.
4. Layer 4 to supragranular layer 2/3 inhibition is listed as a general interlaminar motif, as is inhibition from infragranular layers onto layer 4 (the review's summary of intrinsic circuitry, drawn from granular cortex data).
5. Feedback to layer 1 is discussed in its own section (Feedback connections and layer 1). Its details were not read beyond the section heading.

Douglas and Martin, in their terms: the section "Fundamental Intrinsic Circuits" builds on the Gilbert and Wiesel circuit, in which thalamic input arrives in layer 4 and the excitatory cells of layer 4 project to the superficial layers. The authors note that the full dendritic tree, with its apical and basal dendrites, complicates that circuit. A later section treats the matching of thalamic and layer 6 pyramidal arborizations; its content was not read. Superficial pyramidal cells form patches linked by lateral connections, and smooth inhibitory cells come in several morphological types (Sections "Lateral Connections" and "Morphological Types of Smooth Neurons").

## Equations

Bastos et al. have two numbered equations in the T3 text.

Equation (1) is the generalised predictive coding update, in which expectations about hidden states and causes are driven by precision-weighted prediction errors from the same level and the level below, and prediction errors take messages from the same level and the level above (text around the equation, Section "Predictive coding and message passing"). The T3 extraction of equation (1) is an array with its symbols partly corrupted, so this file does not reproduce it. The text states the equation in words, and that statement is the reliable form here.

Equation (2) is the frequency-domain form, (jω) π_v(ω) = D π_v(ω) minus the prediction error term and the higher-level term, with the tag (2). The T3 extraction of equation (2) is legible. It says the contribution of frequency ω in the prediction errors (carried by superficial cells) to the expectations (carried by deep cells) is suppressed in proportion to that frequency, and it is the basis for the review's frequency asymmetry.

The review has no circuit equations of its own. Douglas and Martin have no equations in the T3 text.

## Parameters

None extracted. Bastos et al. fit no model. Douglas and Martin give no parameter values for a model.

## Authors' code

None for either paper. Neither paper links model code, and the survey found no code for this circuit on the archived lab pages. Not checked further.

## lamina status and records

lamina has no predictive-coding code. A search of `src/main/java` for "predictive" and "prediction error" finds no match. The canonical layer roles in lamina (`Layer6`, `Layer4`, `Layer23`) are not labeled as error or prediction units, and the lamina records do not assign them that role. The docs and survey mention Bastos et al. only in the research folder ([docs/research/oss-capability-sweep.md](../../oss-capability-sweep.md) and [docs/research/laminar/sources.md](../sources.md)).

The two accounts put the populations in different places. Bastos et al. put predictions in deep layers and prediction errors in superficial layers. [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263) puts the top-down expectation in layer 6 (the ART Matching Rule), which is in the deep layers, and puts bipole grouping in layer 2/3, which is superficial. The two agree on where top-down expectations sit. They disagree on what layer 2/3 carries: prediction errors for Bastos, boundary groupings for Grossberg, and the 2021 paper does not call them errors. The mapping is an inference from the two texts and is not a checked claim.

## Open questions

Whether lamina's layer 2/3 and layer 6 roles, which the code labels as drives and modulation rather than errors and predictions, should be tested against the frequency asymmetry the review derives. Nothing in lamina tests it.

Whether the modulatory-versus-suppressive dispute in Section 3.8 of the [2021 paper](https://doi.org/10.3389/fnsys.2021.650263) can be decided by a lamina experiment. The 2021 paper proposes one: look for an on-center that becomes driving with matched bottom-up input. lamina's layer 6 to layer 4 path is the driving term printed in the LAMINART equations ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md), Gap 5), so the question is open in the code as well.

Equation (1) of Bastos et al. could not be read in full from T3. A reading from the PDF would need a browser-side copy, which this session did not make.
