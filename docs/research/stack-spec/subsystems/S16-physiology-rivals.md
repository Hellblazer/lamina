# S16 physiology-rivals

Level 2 document for subsystem S16. Built from the extracts in `papers/`, the round 1 reader report for S16 (T3, collection art-architecture, `spec-r1-S16-physiology-rivals-2026-12-15`, parts 1 to 3), lamina's code under `src/main/java/com/hellblazer/lamina/cortical/`, and the round 2 cross-subsystem notes.

Locators. `[t §n, eq or p.]` is `papers/t.md`, section n of the extract, then the paper's equation or page as the extract gives it. `[report p1 §n]` is part n of the S16 round 1 report. `[note]` is a line of the round 2 cross-subsystem notes that cites a paper whose extract is not in `papers/`. `[excerpt]` is a claim from a search snippet, not a whole reading. `[inferred]` is a judgement of the writer.

Papers whose extracts were read for this document: 1.12.503, 1.12.504, 1.12.509, 1.12.513, 1.12.516, 1.12.518, 1.12.531, 1.12.532, 1.12.542, 1.12.556, 1.12.574. For the comparison with S14 the LAMINART extract 1.12.354 and the cARTWORD extract 1.12.302 were read in part. S14 is not written yet (`subsystems/` was empty when this was written), so the S14 side of each comparison is the LAMINART extract and the S14 round 1 report as S16 quotes it.

## 1. Scope

S16 holds the rival accounts of laminar cortex that the Grossberg laminar circuit (S14) has to be checked against: the canonical microcircuit and its connection statistics, the predictive coding accounts that assign layers to error and expectation populations, the normalization law that the shunting kernel stands in for, and the learned recurrent and column models. It has no circuit of its own. Its outputs are the physiological measures a build should reproduce (section 7) and the printed forms that a build could test against (section 4).

The boundary with S14 is the laminar placement and the layer 6 to layer 4 term. The boundary with S15 is the normalization and shunting law. The boundary with S07 is the predictive error and resonance accounts, which name the same deep and superficial populations.

## 2. Model lineage and laminar placement

### 2.1 Lineage, in order of publication

| Year | Paper, catalog tumbler | What it adds | Replaced or absorbed by |
| --- | --- | --- | --- |
| 1992 | Heeger, Visual Neuroscience, 1.12.556 | Divisive normalization of the energy model: each energy output divided by sigma squared plus the pooled energy [1.12.556 §3, eq 4, p. 183] | Within the paper, eq 4 is replaced by a feedback network (eqs A1 to A3, p. 193) [1.12.556 §3]. Carandini and Heeger 2012 [excerpt, no extract] restates the law in review form |
| 1999 | Rao and Ballard, Nature Neuroscience, 1.12.574 | Hierarchical predictive estimators; feedback as a subtractive top-down prediction; error units with endstopping [1.12.574 §1, §3] | Bastos et al. 2012 and Shipp 2016 map predictive coding units onto cortical layers [1.12.504 §8; 1.12.509 §8]. The generative account it implements is Friston 2005 (no tumbler) |
| 2004 | Douglas and Martin, Annual Review, 1.12.503 | The canonical layer loop (4 to 2/3 to 5 to 6 to 4), the driver and modulator classes of corticothalamic axons, and the feedback distance rule [1.12.503 §2, §3, §7] | Cited by Bastos et al. 2012 [1.12.504 §8] and by Hawkins et al. 2017 [1.12.518 §8]. The review has no equations |
| 2012 | Bastos et al., Neuron, 1.12.504 | Predictive coding mapped onto laminae: errors in superficial pyramids, predictions in deep pyramids, a generic scheme eq (1) [1.12.504 §3] | Bastos et al. 2020 replaces separate error circuits with a single predictive routing account [1.12.513 §8] |
| 2014 (catalog) | Potjans and Diesmann, Cerebral Cortex, 1.12.531 | A layered spiking microcircuit of eight populations with integrated connectivity, the target-specificity correction, and the layer-wise latency [1.12.531 §1, §6] | No successor recorded. The file on disk is the 2011 arXiv v1 preprint, so the 2014 text is not in hand [1.12.531 §1] |
| 2015 | Harris and Shepherd, Nature Neuroscience, 1.12.542 | A review that names IT, PT and CT classes by hodology rather than lamination [1.12.542 §1, §2] | No successor in T3 |
| 2016 | Hawkins and Ahmad, Frontiers in Neural Circuits, 1.12.516 | The HTM neuron: basal, proximal and apical dendrite segments with thresholded coincidence detection, and the sequence model [1.12.516 §2, §3] | Hawkins, Ahmad and Cui 2017 adds a location input and a second output layer [1.12.518 §8] |
| 2016 | Shipp, Frontiers in Psychology, 1.12.509 | A schematic generalized predictive coding template with expectation, error and precision units per layer [1.12.509 §2] | Shipp 2013 is the earlier statement of the same template [1.12.509 §8] |
| 2017 | Hawkins, Ahmad and Cui, Frontiers in Neural Circuits, 1.12.518 | Object learning in each column with an input layer and an output layer joined by feedforward, feedback and lateral connections [1.12.518 §1, §2] | No successor in T3 |
| 2018 | Linsley et al., NeurIPS, 1.12.532 | The hGRU: a horizontal recurrent layer with learned gates and a symmetric kernel, trained on Pathfinder and contour data [1.12.532 §1, §3] | Linsley et al. 2020, a later recurrent contour circuit (no tumbler) [excerpt; not read] |
| 2020 | Bastos et al., PNAS (bioRxiv preprint text), 1.12.513 | Alpha and beta feedback through deep layers, gamma and spiking feedforward through superficial layers, with the predictive routing claim [1.12.513 §1, §6] | No successor in T3 |

### 2.2 Comparison with the laminar circuit (S14)

The S14 column gives what the Grossberg laminar circuit prints for that population, from the LAMINART extract [1.12.354 §2, §3]. The rival cells give what each paper prints. Agreement and conflict are stated for the layer as placed, and the rows that bear on the layer 6 to layer 4 term are the ones a build has to settle.

| Paper | Layer 2/3 | Layer 4 | Layer 5 | Layer 6 | Layer 1 and thalamus | Agreement or conflict with S14 |
| --- | --- | --- | --- | --- | --- | --- |
| Douglas and Martin 2004 [1.12.503 §2, §7] | Superficial pyramids; feedforward output to other areas; the main source of feedforward input [p. 422, p. 433] | Thalamic input; spiny stellates; output to layer 3 [p. 422, p. 441] | Output decision, subcortical targets, feedback to layer 6 [p. 442 to 443] | Wide arbors into layer 4 that combine with thalamic afferents [p. 441]; corticothalamic modulator class [p. 426 to 427] | Feedback target, outside layer 4 [p. 420 to 421, p. 433] | Agrees on the layer loop. The review gives the layer 6 to layer 4 path a wide arbor and no drive or modulation label, so it does not settle the LAMINART term. |
| Potjans and Diesmann [1.12.531 §2, §3, §4] | Two populations (e and i); L2/3e to L5e 0.100 in the integrated map | Two populations; L6e to L4e 0.045 and L6e to L4i 0.106 in the integrated map | Two populations; L5e highest spontaneous rate [1.12.531 §6] | Two populations; L6e to L4 target specificity T = -0.4 [1.12.531 §4, Table 4] | Thalamic input to L4 and L6 (Table 3) | Agrees on layer 4 as thalamic target. Conflicts with LAMINART on the layer 6 to layer 4 term: at T = -0.4 the model sends about 37 percent of L6e to L4 synapses to interneurons and keeps about 63 percent excitatory (Delta = (1 + T) N_e / ((1 - T) N_i + (1 + T) N_e) = 0.6 x 21915 / (1.4 x 5479 + 0.6 x 21915) = 13149 / 20820 = 0.63, with the layer 4 counts N_e = 21915 and N_i = 5479 [inferred; formula 1.12.531 §3, p. 8]). |
| Bastos et al. 2012 [1.12.504 §2, §3] | Prediction errors on causes, sent forward; intralaminar strong and reciprocal [p. 27, p. 29] | Spiny stellates receive errors from the level below; granular inhibitory cells receive errors on states, assigned "for symmetry" [p. 27] | Not given a role in the scheme beyond the infragranular expectation population [p. 27] | Deep expectations generate predictions, sent back to lower levels [p. 27, p. 29] | Layer 1 inhibition routes feedback inhibition [p. 12] | Conflicts with LAMINART on the role of layer 6: here layer 6 carries predictions, in LAMINART it carries attention and the folded feedback. Agrees with LAMINART that layer 4 receives the feedforward drive. |
| Bastos et al. 2020 [1.12.513 §2, §6] | Superficial channels (0 to 1.2 mm, mapped to layers 1 to 4) carry unpredicted gamma and spiking [Methods, Lowering procedure] | Not separated from layer 2/3 in the paper; layer 4 is inside the superficial band | Deep channels (1.2 to 2.4 mm, mapped to layers 5 and 6) carry predicted alpha and beta | Deep band, feedback Granger causality | Not assessed | Conflicts with LAMINART on frequency: the LAMINART extract prints no oscillatory frequency [laminart-analysis s.11; report p1 §6]. SMART prints gamma at 20 to 70 Hz [1.12.348 §1.1, p. 2], so the Grossberg family does print frequencies. |
| Shipp 2016 [1.12.509 §2, §9] | Superficial expectation units in layer 3B and error units; precision units in layers 2 and 3A | Layer 4B error units (described two ways, §9 item 2) and layer 4Ca and 4Cb as expectation and error stages | Deep expectation units in layers 5B and 6 | Deep expectation units; a second deep error class is excluded from the template | Layer 1 is not a unit class | Conflicts with LAMINART on the position of error units: LAMINART has no error population, and its layer 2/3 pyramids carry the grouping output. Agrees that layer 3B is the superficial output. |
| Rao and Ballard 1999 [1.12.574 §2] | Error-detecting neurons are placed in layer 2/3 as a posit [p. 80, p. 84] | Not assigned | Not assigned; layer 6 is named only in the cortical comparison [Fig 5a legend] | Not assigned; the feedback neurons are not given a layer | Not assigned | Conflicts with LAMINART in the function of layer 2/3: the rival puts the error population there, LAMINART puts the grouping output there. |
| Hawkins, Ahmad and Cui 2017 [1.12.518 §2, §7] | Output cells in instance 1 | Input cells in instance 1; thalamic input | Output cells in instance 2 | Input cells in instance 2 (layer 6a), with location signal | Not assigned | Conflicts with LAMINART on layer 6 as an input layer. Agrees that layer 4 is the thalamic input in the first instance. |
| Hawkins and Ahmad 2016 [1.12.516 §2] | Not laminar; one generic layer | Not laminar | Not laminar | Not laminar | Apical segments terminate in layer 1 (Fig 4 caption) | No layer assignment. Not comparable to S14 except as a segment model. |
| Keller and Mrsic-Flogel 2018 [1.12.548 §1, §2, §6] | Negative prediction error neurons in mouse V1, placed in layer 2/3 (L70, L76); mismatch signals "likely more prevalent in layer 2/3" than layer 5 (L70) | Not assigned; the review makes no layer 4 claim | Mismatch responses also occur (L70, citing Saleem et al. 2013), with no count | No layer 6 data; "layer 6" does not appear in the review | Internal representation neurons "enriched in deep layers" (L108, citing Bastos 2012; the review says no clear demonstration exists, L108) | Agrees with S16 that layer 2/3 is where mismatch signals are recorded in mouse V1. It gives no layer 6 or layer 4 data, so it does not bear on the layer 6 to layer 4 term. |
| Harris and Shepherd 2015 [1.12.542 §2, §10] | L2/3 IT cells; sparse firing; oscillation in L2/3 and L5A/B on optogenetic drive [§6] | L4 IT receives core-type thalamic input; L4 is area-specific and the greatest species difference | L5A/B IT and L5B PT; PT cells have the highest in vivo rates | CT neurons, mostly silent in vivo; excitatory L6 to L4 "weak" and "modulatory or inhibitory" [§10(c)] | Matrix thalamus to L1 and L5A | Agrees with LAMINART that L4 receives core input. Conflicts with the S14 statement, which the round 1 report quotes, that layer 4 is absent from rodent V1: the review supports only the claim that spiny stellate cells are absent there [§9 item 1]. |
| Heeger 1992 [1.12.556 §2] | No layers | No layers | No layers | No layers | No layers | Not laminar. Its divisive law is the one S15 covers; no layer comparison with S14 applies. |
| Linsley et al. 2018 [1.12.532 §2] | No layers; one convolutional state with two halves | No layers | No layers | No layers | No layers | Not laminar. The hGRU's gated horizontal state has no counterpart in LAMINART's layer structure. |

### 2.3 The layer 6 to layer 4 term across the lineage

The layer 6 to layer 4 term is the place where the rivals and the Grossberg circuit disagree on the operating regime. The table gives the printed form of each source. The form is what the paper prints. The regime is what the paper says it does.

| Source | Printed form | Regime the source states | Locator |
| --- | --- | --- | --- |
| LAMINART, Raizada and Grossberg 2001 | Eq 17: (1/delta_C) dy/dt = -y + (1 - y)(C + eta+ x) - (y + 1) f(sum W+ m); eq 18 equilibrium y = (C + eta+ x - f)/(1 + C + eta+ x + f); eta+ 2.1 | Driving in form; "modulatory" by the authors' wording, with the balance set by the off-surround, which is not printed numerically | [1.12.354 §3, eq 17, eq 18; §4 eta+ 2.1, p. 24; §9 item on 6 to 4] |
| cARTWORD, 1.12.302 | Eq 8 6-to-4 term e F Z inside the excitatory bracket of the layer 4 shunt | Driving form; the paper does not discuss modulatory reading | [1.12.302 extract, 6-to-4 note] |
| Grossberg 2013 review, 1.12.373 | Verbal. Eqs 1 to 4 are generic short-term, medium-term and long-term memory equations and do not carry the 6-to-4 path. The path is called modulatory in the text at sec. 21 (p. 15), sec. 28 (p. 17 to 18) and the Fig 6 caption | Modulatory by statement | [1.12.373 sec. 21, sec. 28, Fig 6 caption] |
| Yazdanbakhsh and Grossberg 2004 (1.12.298) | Eq 4: eta+ 0.15 times the layer 6 term sits inside the layer 4 shunt bracket with the LGN input L. Eq 2: gamma 0.6 times the layer 6 term is a drive onto the layer 4 interneurons, which inhibit layer 4 | Modulatory by statement (p. 4, p. 6, p. 14). The net effect depends on the interneuron inhibition and the off-surround, and is shown by simulation at this operating point (Fig 4, p. 10) | [1.12.298 eq 2 and eq 4, p. 14 to 15; §10] |
| LIST PARSE (1.12.398) | Eq 2: dX/dt = -0.1 X + (1 - X)(I + e[Y]+) - F X sum_{k != i}(I_k + e[Y_k]+), with e 0.05 for human and 0.2 for monkey | Not stated in the extract; e and F were fitted to human serial recall (§5.1) | [1.12.398 eq 2, p. 96; A.3, Table 3] |
| Douglas and Martin 2004 | Layer 6 wide arbors into layer 4 combined with thalamic input; the modulator class is thin-axoned | Not decided by the review; the modulator reading is a proposal with no functional test | [1.12.503 §3, §7; p. 426 to 427, p. 441] |
| Potjans and Diesmann 2014/2011 | Anatomical L6e to L4e C-tilde 0.12, K_a 37.2 (Table 7, supplement); integrated map 0.045 to L4e and 0.106 to L4i (Table 3); target specificity T = -0.4 (Table 4) | About 37 percent interneuron targeting by the Delta arithmetic in section 2.2 [inferred]; the paper follows McGuire et al. 1984 for an interneuron bias; Ahmed et al. 1994 read the same EM data as mostly excitatory targets | [1.12.531 §3, Table 3, Table 4, p. 16, supplement p. 46 to 47; §10] |
| Thomson 2010 (1.12.515) | EPSP about 0.2 mV, the mean of seven CT or spiny-cell pairs in cat visual cortex (Tarczy-Hornoch et al. 1999), facilitating; against 0.9 mV for layer 4 spiny-to-spiny. The review does not measure the target class | Not stated as driving or modulatory. The text says the input "may mediate, or modulate" later layer 4 responses | [1.12.515 §6, lines 679 to 686, 723 to 725; §10] |
| Olsen 2012 (through LAMINART section 12) | Layer 6 drive suppresses layer 2/3 to 5 responses by 81 to 84 percent | Gain-setting | [excerpt; Bastos 2012 quotes 76 percent for LGN and about 80 to 84 percent for V1, 1.12.504 §6] |

The printed forms agree on the sign of the on-centre: all of the excitatory forms enter layer 4 through a positive term. They disagree on whether the term is an independent drive, a gain, or an interneuron-mediated inhibition. A build has to choose one term. The rival sources read here do not settle which one matches the physiology, because none of them measures the excitatory on-centre directly [report p2 §7.1, §7.8; 1.12.531 §10].

## 3. Circuit

This section gives the stages each rival model prints, with what drives each and what it outputs. Layers are given where the paper gives them.

Douglas and Martin's canonical loop is the baseline the others use. Thalamic input arrives in layer 4 and interneurons. Layer 4 spiny cells project to layer 3 pyramids. Layer 2/3 pyramids project to layer 5 and to other areas. Layer 5 pyramids give the output decision and project to layer 6. Layer 6 projects back to layer 4 and to the thalamus through the modulator class [1.12.503 §2, Figure 1, p. 423]. The review gives no equations and no parameters [1.12.503 §3, §4].

Potjans and Diesmann's microcircuit has eight populations: excitatory and inhibitory in layers 2/3, 4, 5 and 6, with a thalamic relay population of 902 cells [1.12.531 §2, Table 3]. Each population is a current-based leaky integrate-and-fire population. Neurons follow dV/dt = -V/tau_m + I/C_m with an exponential synaptic current [1.12.531 §3, Table 2 section D]. The network has 77,169 neurons in the integrated map [1.12.531 §6]. Each population receives Poisson background at 8 Hz [1.12.531 §4, Table 3]. The thalamic relay drives L4e, L4i, L6e and L6i [1.12.531 §7].

The Bastos 2012 template maps prediction errors and expectations onto layers. Superficial pyramids carry prediction errors on causes and send them forward. Deep pyramids carry conditional expectations and send predictions down [1.12.504 §2, §3, Figure 5 right panel]. Granular layer 4 receives feedforward prediction errors from the level below. The scheme's generalized equation is eq (1) [1.12.504 §3]. The paper gives no parameter values.

Shipp's template is one circuit with three unit types per level: expectation units (rectangles), error units (circles) and precision units (triangles) [1.12.509 §2, Figure 1 and Figure 3]. Superficial expectation units are a chain in layer 3B. Superficial error units are in layer 3B. Precision units are in layers 2 and 3A. Deep expectation units are in layers 5B and 6 [1.12.509 §2]. The template has no equations and no numbers [1.12.509 §3, §4].

Bastos et al. 2020 has no circuit model. It records from laminar probes and maps depth to layers: 0 to 1.2 mm superficial, 1.2 to 2.4 mm deep [1.12.513 §2, Methods]. Its Granger identity is the only printed equation, and it is an analysis identity, not a dynamical term [1.12.513 §3].

Rao and Ballard's network has four populations per module at level 1: 32 feedforward neurons carrying the rows of U transpose, 32 estimate neurons, 32 error-detecting neurons that pass the residual up, and 256 feedback neurons that carry the prediction down [1.12.574 §2, p. 87]. The estimate dynamics are eq 7 [1.12.574 §3].

The hGRU is one convolutional layer with two stages. H(1) is the inhibition stage and H(2) the excitation stage and output. Two learned gates G(1) and G(2) scale the horizontal inputs, and W is the one horizontal kernel shared by both stages [1.12.532 §2, eqs 3 to 9]. The state is updated per timestep with eta_t as a learned gain [1.12.532 §3, eq 9].

The Hawkins column has an input layer and an output layer, each made of HTM cells in mini-columns. The input layer combines feedforward sensory input with a location signal on basal segments. The output layer combines feedforward support from the input layer with lateral basal segments [1.12.518 §2, §3]. The layer mapping is by instance: layer 4 and layer 2/3 in one instance, layer 6a and layer 5 in the other [1.12.518 §2, p. 9, Figure 7].

## 4. Equations of record

Each subsection gives the printed forms for one law. Where two or more models print different forms of one law, the table gives each form. The recommended form, if there is one, is marked [inferred].

### 4.1 Normalization (Heeger 1992)

Heeger's normalization is printed in several forms [1.12.556 §3].

| Eq | Printed form (plain text) | Locator | Kit term type |
| --- | --- | --- | --- |
| 3 | E(t) = (1/4)[A^0 + A^90 + A^180 + A^270] | p. 183 | weighted sum |
| 4 | Ē_i(t) = E_i(t) / (sigma^2 + sum over i of E_i(t)) | p. 183 | shunting equilibrium, e = 0 |
| 5 | S_i^phi(t) = k A_i^phi(t) / (sigma^2 + (1/4) sum over i and phi of A_i^phi(t)) | p. 183 | shunting divisive |
| 6 | C_i(t) = k E_i(t) / (sigma^2 + sum over i of E_i(t)) | p. 184 | shunting equilibrium, e = 0 |
| 7 | R = R_max c^n / (sigma^n + c^n) + M | p. 184 | hyperbolic ratio, not a kit term as printed |
| 8 | R = R_max [c - T]^n / (sigma^n + [c - T]^n) + M | p. 184 | threshold form; the bracket is read from text, not from the image [1.12.556 §3, eq 8] |
| A1 to A3 | Feedback network: B(t) = alpha R(t) + (1 - alpha) B(t - delta); R(t + delta) = (I/sigma)(R_max - B(t)) | p. 193 | Low-pass feedback with delay |

The paper says it fits no parameters: "No attempt was made to fit model parameters to the physiological data" [1.12.556 §4, p. 184]. Eq 4 is printed as a feedforward expression, and the paper replaces it with the feedback network [1.12.556 §3, eq 4].

The recommended form is the steady state of eq 4 and eq 6, with e = 0 and k = 1 [inferred]. Lamina's shunt equilibrium at `kernel/Kernels.java:38` reduces to the same expression when decay is sigma squared, ceiling 1, floor 0 and e 0 (see section 8). The feedback network of A1 to A3 is not the kit's dynamics and is not recommended for the first build [inferred].

### 4.2 Feedback as subtraction (predictive coding family)

The predictive coding models subtract a prediction from an input. Their printed forms differ in how the subtraction enters the dynamics.

| Source | Printed form | Locator | Kit term type |
| --- | --- | --- | --- |
| Rao and Ballard 1999 | Eq 7: dr/dt = (k1/sigma^2) U^T (df/dx)^T (I - f(Ur)) + (k1/sigma_td^2)(r_td - r) - (k1/2) g'(r) | [1.12.574 §3, eq 7, p. 86] | bottom-up linear pathway on a residual; linear difference; decay |
| Rao and Ballard 1999 | Eq 8: linear case, with the lateral term -(k1/sigma^2) W r, W = U^T U | [1.12.574 §3, eq 8, p. 86] | linear with recurrent subtractive inhibition |
| Rao and Ballard 1999 | Eq 9: dU/dt = (k2/sigma^2)(df/dx)(I - f(Ur)) r^T - k2 lambda U | [1.12.574 §3, eq 9, p. 87] | Hebbian product with decay; not the instar or outstar law as written |
| Bastos et al. 2012 | Eq (1): mu_v-dot = D mu_v - d_v eps~ . xi - xi_v^(i+1); mu_x-dot = D mu_x - d_x eps~ . xi; xi_v = Pi_v (mu_v^(i-1) - g(mu_x, mu_v)); xi_x = Pi_x (D mu_x - f(mu_x, mu_v)) | [1.12.504 §3, eq (1), PDF p. 23] | driving through subtraction; precision as gain; nonlinear g and f with no printed form |
| Shipp 2016 | No equation; subtraction is stated, and the form is "left unspecified" | [1.12.509 §3, §9 item 6] | not assignable from the paper |
| Keller and Mrsic-Flogel 2018 | Eq 1: R = V(bottom-up) for internal representation neurons. Eq 2: R = plus or minus (V(bottom-up) minus P(top-down)), the sign selecting positive or negative error. No gains are printed | [1.12.548 §3, eq 1 and eq 2, L48 and L53] | signed difference of two driving terms; no kit term covers it, and it is two driving terms with opposite sign into one population |
| Hawkins and Ahmad 2016 | Eq 3: pi = 1 if any segment has more than theta connected synapses on active cells | [1.12.516 §3, eq 3, p. 11] | count threshold |

The recommended form for an inter-area prediction term is Rao eq 7's subtractive term, with the coefficient k1 over sigma_td squared [inferred]. Its sign and its layer are both open, as section 9 records. The Bastos eq (1) form is the one the Bastos paper prints, and it carries its own gain Pi, which Rao's form does not.

### 4.3 Recurrent gated horizontal state (hGRU)

The hGRU prints the following discrete-time stages [1.12.532 §3]. The text layer garbles eqs 1, 2, 8 and 9, and they were checked on the rendered pages.

Eq 1 (p. 3), the source model after Mély et al.: eta H(1)-dot + eps^2 H(1) = [xi X - (alpha H(1) + mu) C(1)]+; tau H(2)-dot + sigma^2 H(2) = [gamma C(2)]+; C(1) = W^I * H(2); C(2) = W^E * H(1).

Eq 2 (p. 3): H(1)[t] = eps^-2 [xi X - (alpha H(1)[t-1] + mu) C(1)[t]]+; H(2)[t] = eps^-2 [gamma C(2)[t]]+.

Eq 3 (p. 4): G(1)[t] = sigma(U(1) * H(2)[t-1] + b(1)). Learned gate.

Eq 4 (p. 4): C(1)[t] = W * (G(1)[t] . H(2)[t-1]). Gated horizontal inhibition.

Eq 5 (p. 4, tanh at p. 5): H(1)[t] = zeta(X - C(1)[t] (alpha_k H(2)[t-1] + mu_k)), zeta = tanh.

Eq 6 (p. 5): G(2)[t] = sigma(U(2) * H(1)[t] + b(2)). Learned gate.

Eq 7 (p. 5): C(2)[t] = W * H(1)[t].

Eq 8 (p. 5): H~(2)[t] = zeta(kappa_k H(1)[t] + beta_k C(2)[t] + omega_k H(1)[t] C(2)[t]).

Eq 9 (p. 5): H(2)[t] = eta_t (H(2)[t-1](1 - G(2)[t]) + H~(2)[t] G(2)[t]). eta_t is a learned time gain, one per timestep.

The hGRU eq 5 takes H(2)[t-1] in the inhibition term, not H(1)[t-1] as eq 2 does; the paper says this improved learning [1.12.532 §3, eq 5, p. 5]. The supplementary eqs 12 and 13 disagree with eqs 5 and 9 [1.12.532 §9 items 1 and 2].

Recommended form: none for the first build. The eq 3 and eq 6 gates are learned squashing functions (logistic implied, not printed) of a convolution of the layer's own state, and the kit has no term that reads a weight matrix into a gate [1.12.532 §11, inferred]. If the hGRU is built, eq 5 is the form to test, because it is the one the paper's text relies on. [inferred]

### 4.4 Connectivity and target specificity (Potjans and Diesmann)

The connection probability from K synapses is printed in two forms, and the target specificity in two.

| Eq | Printed form | Locator |
| --- | --- | --- |
| 1 | C_a = 1 - (1 - 1/(N_pre N_post))^K | [1.12.531 §3, eq 1, p. 3] |
| 2 | C_a = K / (N_pre N_post), first-order Taylor form of eq 1 | [1.12.531 §3, eq 2, p. 3; supplement p. 42] |
| 3 | C_p = sum R_i Q_i / sum Q_j | [1.12.531 §3, eq 3, p. 3] |
| 9 | T = (C^post=e - C^post=i) / (C^post=e + C^post=i) | [1.12.531 §3, eq 9, p. 7] |
| unnumbered | Delta = (1 + T) N^post=e / ((1 - T) N^post=i + (1 + T) N^post=e) | [1.12.531 §3, p. 8] |
| unnumbered | C^post=i(e) = ((1 - T)/(1 + T))^(+/-1) C^post=e(i) | [1.12.531 §3, p. 8] |
| 12 | 2T = [1 - 1/(N^post=i N^pre)]^((1 - Delta) K)(1 + T) - [1 - 1/(N^post=e N^pre)]^(Delta K)(1 - T) | [1.12.531 §3, eq 12, supplement p. 44] |

Eq 12 reduces to eq 9 rearranged [1.12.531 §3, inferred from the algebra by the extract writer]. The paper prints no dynamic law for the synapses. Its neuron model is the leaky integrate-and-fire of Table 2 section D [1.12.531 §3].

Recommended form: eq 9 with the Table 4 target values, since it is the form the integrated map is built from [1.12.531 §3, inferred]. None of these equations is a kit term; they are structural and set the connection matrix.

### 4.5 Learning laws in the rival models

| Source | Printed form | Locator |
| --- | --- | --- |
| Hawkins and Ahmad 2016, eq 6 | Delta D = p+ (D . A(t-1)) - p- D | [1.12.516 §3, eq 6, p. 11] |
| Hawkins and Ahmad 2016, eq 7 | Delta D = p-- D where a = 0 and the segment matched by chance | [1.12.516 §3, eq 7, p. 11; p-- defined nowhere, §9 item 6] |
| Hawkins, Ahmad and Cui 2017, eq 6 (input basal) | Delta D = p+ (D . L) - p- (D . (1 - L)) | [1.12.518 §3, eq 6, p. 16] |
| Hawkins, Ahmad and Cui 2017, eq 7 (proximal) | Delta f = [p+ a - p- (1 - a)] I[f > 0] | [1.12.518 §3, eq 7, p. 16] |
| Hawkins, Ahmad and Cui 2017, eq 8 (output basal) | Delta D = p+ (D . A(t-1)) - p- (D . (1 - A(t-1))) | [1.12.518 §3, eq 8, p. 16] |
| Rao and Ballard 1999, eq 9 | Hebbian product of residual and estimate, with decay; see §4.2 | [1.12.574 §3, eq 9] |
| Bastos et al. 2012 | No learning law printed | [1.12.504 §3] |

The Hawkins permanence laws are thresholded: a permanence is connected when it passes a threshold and the synapse weight is 1 or 0 [1.12.516 §1, §3]. Neither Hawkins paper prints its p+ or p- values [1.12.516 §4; 1.12.518 §4]. The kit's instar and outstar forms are not the same law as Hawkins eq 6 or eq 7 [inferred from the extracts' own statements]. The instar family is a lineage question in S15, and this document does not settle it.

### 4.6 Predictive-coding frequencies and the Granger identity

Bastos et al. 2012 derives an asymmetry of gamma and beta from its eq (2), the Fourier form of its first equality. The printed statement is "high frequencies should be attenuated when passing from superficial to deep pyramidal cells" [1.12.504 §3, eq (2), PDF p. 30]. The extract writer transcribed eq (2) from the text layer and did not check it on the rendered page [1.12.504 §3].

Bastos et al. 2020 prints one identity, H(omega) Sigma H(omega)* = S(omega), used for spectral matrix factorization [1.12.513 §3]. It is an analysis identity and gives no dynamics.

## 5. Parameters

### 5.1 Printed constants for the recommended forms

| Model | Symbol | Printed value | Locator | Status in the paper |
| --- | --- | --- | --- | --- |
| Heeger 1992 | k | 1 | [1.12.556 §4, p. 184] | chosen |
| Heeger 1992 | n | 2 | [1.12.556 §4, p. 184] | chosen |
| Heeger 1992 | M, T | 0 | [1.12.556 §4, p. 184] | chosen |
| Heeger 1992 | sigma | per figure: 0.031, 0.0625, 0.125, 0.25, 0.5 (Fig 2B); 0.03 (Fig 5D, Fig 7D, Fig 8B); 0.17 (Fig 6B) | [1.12.556 §4] | chosen per simulation, not fitted |
| Rao and Ballard 1999 | k1 | 0.5 | [1.12.574 §4, p. 87] | chosen, linear endstopping runs |
| Rao and Ballard 1999 | sigma^2 | 1 | [1.12.574 §4, p. 87] | chosen |
| Rao and Ballard 1999 | sigma_td^2 | 10 | [1.12.574 §4, p. 87] | chosen |
| Rao and Ballard 1999 | alpha | 1 at level 1; 0.05 at level 2 | [1.12.574 §4, p. 87] | chosen |
| Rao and Ballard 1999 | lambda | 0.02 | [1.12.574 §4, p. 87] | chosen |
| Rao and Ballard 1999 | k2 | 1, divided by 1.015 after every 40 training inputs | [1.12.574 §4, p. 87] | chosen |
| hGRU | W | 15 by 15 by 25 by 25, symmetric across channels | [1.12.532 §2, p. 4, p. 6] | learned |
| hGRU | T | 8 for the main model; minimum 4, 6, 8 for lengths 6, 9, 14 | [1.12.532 §4, p. 6] | chosen; read from a sweep |
| hGRU | feedforward kernels | 10, 15, 20 with 36, 16, 9 kernels | [1.12.532 §4, p. 6] | chosen to match parameter count |
| hGRU | optimizer | Adam, base learning rate 1e-3, batch 32 | [1.12.532 §4, supp p. 5] | chosen |
| hGRU | runs | 5 training runs, best kept on the test split | [1.12.532 §4, §9 item 7] | chosen |
| Potjans and Diesmann | w | 87.8 pA, sd 8.8, sign fixed | [1.12.531 §4, Table 3 C, p. 11] | chosen |
| Potjans and Diesmann | g | -4 | [1.12.531 §4, Table 3 C, p. 11] | chosen; scanned in Fig 8 |
| Potjans and Diesmann | d_e, d_i | 1.5 (sd 0.75) ms; 0.8 (sd 0.4) ms | [1.12.531 §4, Table 3 C, p. 11] | chosen |
| Potjans and Diesmann | tau_m, tau_ref, tau_syn | 10 ms, 2 ms, 0.5 ms | [1.12.531 §4, Table 3 D, p. 11] | chosen |
| Potjans and Diesmann | C_m, V_reset, theta | 250 pF, -65 mV, -50 mV | [1.12.531 §4, Table 3 D, p. 11] | chosen |
| Potjans and Diesmann | nu_bg, nu_th | 8 Hz; 15 Hz for 10 ms | [1.12.531 §4, Table 3 B+E, D; Fig 10 caption p. 28] | chosen |
| Potjans and Diesmann | h | 0.1 ms | [1.12.531 §4, p. 10] | chosen |
| Potjans and Diesmann | mean EPSP | 0.15 mV, rise 1.6 ms, width 8.8 ms | [1.12.531 §4, p. 9] | design target, after Fetz et al. 1991 |
| Potjans and Diesmann | N (populations) | 20683, 5834, 21915, 5479, 4850, 1065, 14395, 2948; thalamus 902 | [1.12.531 §4, Table 3 B+E, p. 11] | derived from Binzegger et al. 2004 |
| Potjans and Diesmann | k_ext | 1600, 1500, 2100, 1900, 2000, 1900, 2900, 2100 | [1.12.531 §4, Table 3 B+E, p. 11] | derived |
| Potjans and Diesmann | T (target specificity) | -0.8 for L2/3e to L4; -0.4 for L5e to L2/3, L2/3e to L6 and L6e to L4 | [1.12.531 §4, Table 4, p. 16; supplement p. 46] | chosen from literature |
| Bastos et al. 2020 | bands | theta 2 to 6 Hz; alpha/beta 8 to 30 Hz; gamma 40 to 90 Hz (Results); gamma 40 to 100 Hz (Introduction) | [1.12.513 §4] | chosen |
| Bastos et al. 2020 | high beta | about 20 to 27 Hz (Results) or 22 to 28 Hz (Summary) | [1.12.513 §4, §9] | two values printed |
| Bastos et al. 2020 | depth split | superficial 0 to 1.2 mm; deep 1.2 to 2.4 mm; mean thickness 2.4 mm | [1.12.513 §4, Methods] | chosen; thickness by MRI |
| Bastos et al. 2020 | spectrum | 0 to 250 Hz, 5 Hz smoothing, 9 tapers, 1 s windows | [1.12.513 §4, Methods] | chosen |
| Bastos et al. 2020 | block length | 50 trials; violations are the first 10 trials of an unpredictable block | [1.12.513 §4] | chosen |
| Hawkins and Ahmad 2016 | n, a, s, theta | 2,000 active of 200,000 (example); 40 of 2,048 columns in simulation; 20 to 40 synapses per segment; theta 10 to 15 | [1.12.516 §4] | chosen; values differ by section |
| Hawkins, Ahmad and Cui 2017 | N_in, M, N_out | 150 mini-columns (range 150 to 250 in capacity), 16 cells per mini-column, 4,096 output cells | [1.12.518 §4, p. 15] | chosen |
| Hawkins, Ahmad and Cui 2017 | theta_b^in, theta_c^out, theta_b^out | 6; 3; 18 | [1.12.518 §4, p. 15] | chosen; mapping of theta_c^out to the symbol is [inferred] |
| Hawkins, Ahmad and Cui 2017 | s (minimum active output cells) | 40 | [1.12.518 §4, p. 15] | chosen |
| Hawkins, Ahmad and Cui 2017 | location vector | 2,400 bits, 10 active; feature vector 10 active | [1.12.518 §4, p. 15] | chosen |

The Bastos 2012 and Shipp 2016 papers print no parameter values [1.12.504 §4; 1.12.509 §4]. Harris and Shepherd print none [1.12.542 §4]. The Bastos 2012 Figure 5 strengths read from the raster are these, with the caveat that the extract writer read them at 300 dpi and flagged the small labels as unread: L2/3-E to L5-E 1.4 mV (55 percent), L5-E to L2/3-E 0.3 mV (3 percent), L4-E to L2/3-E 4 mV (26 percent), L2/3-E to L2/3-I 1.9 mV (21 percent), L4-I self 1.55 mV (50 percent) [1.12.504 §2, Figure 5 left].

### 5.2 Unprinted quantities a build would need

| Model | Unprinted | Locator |
| --- | --- | --- |
| Heeger 1992 | R_max, alpha, delta, the averaging constant of the feedback, the spatial extent of the pool, the time step, the stimulus duration | [1.12.556 §4, §5] |
| Rao and Ballard 1999 | k1, sigma^2, sigma_td^2 and lambda for the Fig 6 network; integration step; iterations per input | [1.12.574 §4, §5] |
| hGRU | values of eps, xi, gamma, eta, sigma (the function is not printed), alpha, mu, kappa, beta, omega, eta_t; paddle parameters; input-stage training status | [1.12.532 §4, §9 item 15] |
| Potjans and Diesmann | sigma and C_0 as numbers; the mapping between w (87.8 pA) and the 0.15 mV EPSP; initial conditions; the synaptic time constant behind the 8.8 ms width | [1.12.531 §4, §9 item 8] |
| Bastos 2012 | D, Pi, g, f; every time constant; the two dotted connections; the red inhibitory strengths in Figure 5 | [1.12.504 §4] |
| Shipp 2016 | every numerical constant; the form of the nonlinear backward transformation; the time scale of precision; the sign and strength of pathway 14 | [1.12.509 §4, §9 item 6] |
| Bastos 2020 | the percent-change and z-score formulas; per-layer N for coherence and GC; per-monkey results; violation trials beyond the first 10 | [1.12.513 §4, §9] |
| Hawkins and Ahmad 2016 | p+ and p-; the decay in eq 7; initial permanences | [1.12.516 §4] |
| Hawkins, Ahmad and Cui 2017 | p+ and p- for all six groups; theta_p^out; the lower apical threshold; the connection threshold; the value of s in eq (2); the noise step | [1.12.518 §4] |

## 6. Interfaces

S16 has no interfaces of its own. The signals below are the ones the rival models imply for the subsystems they bear on. The S-id is the round 1 mapping and is [inferred] where the paper names no subsystem.

| Source (model) | Target | Signal | Sign | Type | Time scale | Locator | S-ids |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Thalamus | Layer 4 and interneurons | Thalamic afferent | excitatory | driving | Latency not stated in the review; Potjans uses a 15 Hz, 10 ms step | [1.12.503 §7]; [1.12.531 §6, Fig 10] | S01, S14 |
| Layer 6 | Layer 4 | Wide arbor; the on-centre term | excitatory | driving or modulatory, not decided | not stated | [1.12.503 §7]; [1.12.354 §3, eq 17] | S14 |
| Layer 6 (modulator class) | Thalamus | Thin axon, small bouton | excitatory | modulatory (proposed) | not stated | [1.12.503 §3, pp. 426 to 427] | S14, S16 |
| Layer 5 (driver class) | Thalamus | Thick axon, large bouton | excitatory | driving (proposed) | not stated | [1.12.503 §3, pp. 426 to 427] | S14 |
| Layer 2/3 pyramids | Other areas, middle layers | Feedforward prediction error or output | excitatory | driving | gamma, 40 to 90 Hz (Bastos 2020) | [1.12.503 §7]; [1.12.513 §7] | S02, S03 |
| Layers 5 and 6 of higher areas | Superficial layers of lower areas | Prediction, subtractive | inhibitory | driving through subtraction | alpha and beta, 8 to 30 Hz (Bastos 2020) | [1.12.504 §7]; [1.12.513 §7] | S07, S08 |
| Layer 1 inhibitory cells | Superficial pyramids | Feedback inhibition | inhibitory | modulatory | not given | [1.12.504 §7] | S03, S07 |
| Precision units (layers 2 and 3A) | Error units (layer 3B) | Gain | multiplicative | gating | not given | [1.12.509 §7] | S07 |
| Level 2 feedback neurons (Rao) | Estimate units of the level below | Top-down prediction, subtractive | sign-mixed | driving | iterations | [1.12.574 §7] | S05, S06 |
| Preceding convolutional layer | hGRU | Feedforward drive X | excitatory | driving | constant in t | [1.12.532 §7] | S02 |
| Output of the hGRU | Readout | H(2) | excitatory | driving | per timestep | [1.12.532 §7] | S02, S04 |
| Layer 2/3 output | Adjacent columns and next region | Object representation | excitatory | driving and modulatory | one step | [1.12.518 §7] | S06 |
| Location signal (layer 6a) | Layer 4 input cells, basal | Allocentric location | excitatory | modulatory | must precede sensory input | [1.12.518 §7] | S12 |

## 7. Results the subsystem must reproduce

These are the measures a build of the rival accounts should reproduce, each with its printed number. Measures marked qualitative are listed so that a build does not claim a match where the paper gives none.

### 7.1 Potjans and Diesmann (spontaneous rates, layer order, specificity)

| Measure | Printed value | Locator |
| --- | --- | --- |
| Spontaneous rate, reference parameters | L2/3e 0.86 Hz, L4e 4.45 Hz, L5e 7.59 Hz, L6e 1.09 Hz | [1.12.531 §6, Table 5, p. 24, Fig 7B] |
| Spontaneous rate, varied external input | L2/3e 1.11 ± 0.8, L4e 4.8 ± 1.1, L5e 11 ± 6.1, L6e 0.56 ± 0.9 Hz | [1.12.531 §6, Fig 7E to H, p. 22] |
| In vivo comparator, rat S1 (de Kock and Sakmann 2009) | 0.3, 1.4, 2 to 3, 0.5 Hz | [1.12.531 §6, Table 5] |
| In vivo comparator, squirrel V1 (Heimel et al. 2005) | 0.19, 0.35, 1.7, 0.74 Hz | [1.12.531 §6, Table 5] |
| Layer ordering of rates | L2/3e and L6e below L4e in 85 percent of simulations; L5e highest | [1.12.531 §6, p. 20] |
| AI state criteria | population rate below 30 Hz, irregularity between 0.7 and 1.2, synchrony below 8 | [1.12.531 §5, Fig 8 caption, p. 25] |
| Need for i-specific feedback | Without it, rates and synchrony rise steeply as the target specificity moves toward random | [1.12.531 §6, Fig 9A, p. 26] |
| Thalamic step response (15 Hz, 10 ms) | Activation starts in L4, then L6 and L5, then L2/3; L6e fewer spikes | [1.12.531 §6, Fig 10, p. 27 to 28] |
| Target specificity, within layer | -0.02 ± 0.17 | [1.12.531 §6, Fig 5, p. 19] |
| Target specificity, non-specific inter-layer | 0.33 ± 0.08 | [1.12.531 §6, Fig 5, p. 19] |
| Mean EPSP | 0.15 mV, rise 1.6 ms, width 8.8 ms | [1.12.531 §4, p. 9] |
| Layer 6 nearly silent with layer-independent input | Stated in the paper; the number is not printed in the extract | [1.12.531 §10, supplement p. 52] |

The rate targets the paper claims to match are the layer 2/3 and layer 6 values; the round 1 report says the layer 4 and layer 5 rates of rat S1 are lower than the model's [report p2 §8]. That sentence is not in the 1.12.531 extract, so it is not checked against the paper. A build that reproduces the reference column above should report the comparator gap in the same way.

### 7.2 Bastos et al. 2020 (layer-band effects)

| Measure | Printed value | Locator |
| --- | --- | --- |
| Accuracy, predictable and unpredictable blocks | 80.6 percent and 74.2 percent, P < 1e-8 | [1.12.513 §6, Figure 1B] |
| MUA to unpredictable samples | Greater in all five areas (cluster test, p < 0.05) | [1.12.513 §6, Figure 2A to E] |
| Gamma LFP to unpredictable samples | Higher in all areas; superficial increase exceeds deep in V4, 7A and PFC (Wilcoxon, P < 0.05) | [1.12.513 §6, Figure 3A to F] |
| PFC superficial alpha and beta, predictable samples | Exceeds deep, P < 1e-4 | [1.12.513 §6, Figure 3G] |
| Area 7A superficial beta, unpredictable samples | Exceeds deep, P < 1e-4 | [1.12.513 §6, Figure 3G] |
| V4 feedforward GC, superficial over deep | Theta P < 1e-4; alpha/beta P < 1e-8; gamma P < 1e-4 | [1.12.513 §6, Figure 7B] |
| PFC feedback GC, predictable samples, alpha/beta | Superficial over deep, P < 1e-12 | [1.12.513 §6, Figure 7E] |
| Pre-sample PFC feedback, unpredictable (superficial) and predictable (deep) | Theta P < 0.001; alpha/beta P < 1e-10 | [1.12.513 §6, Figure 7F] |
| Proportion of modulated connections, feedforward gamma | 0.57 (unpredictable greater than predictable) | [1.12.513 §6, Figure 7A, chi-squared P < 1e-13] |
| Proportion of modulated connections, feedback gamma | 0.33 | [1.12.513 §6, Figure 7A] |
| Proportion, feedback alpha/beta | 0.30 (predictable greater); feedforward 0.07; P < 1e-9 | [1.12.513 §6, Figure 7A] |
| Proportion, feedback theta | 0.1; feedforward 0.00; P < 0.05 | [1.12.513 §6, Figure 7A] |
| Pre-sample coherence, area 7A superficial over deep alpha/beta | P = 1e-9 | [1.12.513 §6, Figure 6C] |
| Superficial alpha/beta coherence to the network, unpredictable samples | Rises more than deep in V4 and 7A; PFC for predictable samples; P < 0.05 | [1.12.513 §6, Figure 5H] |

Two cautions apply to these. The layer contrasts are reported as P values with no effect sizes, except where the figure gives a bar value, and the figure values were read by the extract writer for direction only [1.12.513 §6, §10]. The paper pools both monkeys and prints no per-monkey result [1.12.513 §6, §10].

Bastos et al. 2012 makes its frequency claim as a theoretical prediction. Superficial cells should show more gamma than beta and deep cells the reverse [1.12.504 §1, §6]. It cites measured support for the layer asymmetry to Buffalo et al. 2011, Maier et al. 2010 and Roopun et al. 2006, 2008 [1.12.504 §6]. It states that the characteristic frequencies are not derived from predictive coding itself [1.12.504 §1, PDF p. 30]. A build should therefore test the layer asymmetry in the Bastos 2020 numbers above, not the frequency values of the 2012 review.

### 7.3 Rao and Ballard 1999 (endstopping and feedback)

| Measure | Printed value | Locator |
| --- | --- | --- |
| Error neurons endstopped with feedback | 28 of 32 | [1.12.574 §6, p. 83, Fig 5b legend] |
| Endstopping lost without feedback | All but 5 of the 28; 23 of 28, an 82 percent reduction | [1.12.574 §6, p. 83, Fig 5b legend] |
| Length tuning, model peak | About 4.5 pixels on average; absolute receptive field about 5 by 10 pixels | [1.12.574 §6, p. 82] |
| Fig 3a, Fig 4b, Fig 2b and c | Qualitative | [1.12.574 §6] |
| Orientation contrast suppression, Fig 6a | 85.3 percent suppression with a same-orientation surround grating; orientation contrast raises the response by 19.1 percent over the classical receptive field response | [1.12.574 §6, p. 83] |
| Texture response, Fig 6c | 93.5 percent difference, single neuron | [1.12.574 §6, p. 84] |

The count of endstopped units is not settled. The Fig 5b histogram bars, read by eye, show about nine neurons at or above 50 percent without feedback, against the five the text gives [1.12.574 §9]. The paper's "27 of 28" does not appear in the extract; section 9 records the correction. The paper's claim that the length-tuning match is "a parameter-free prediction" is qualitative as a fit, since no test statistic is given [1.12.574 §6, p. 82].

### 7.4 Heeger 1992 (contrast and suppression)

No fit is printed. The paper says its simulations "merely point out the qualitative similarities" [1.12.556 §6, p. 184]. The measures a build can check against the printed curves are these: contrast-response saturates with a sigmoid on log contrast (Fig 2, p. 185); for a real cell (Bonds 1989), the base response alone is about 14 spikes per second and the response with a 10 percent mask at 80 degrees reaches about 29 (values read from the plot, Fig 5); and the model complex cell reads 0.18 at base, 0.28 at its peak near 90 degrees and 0.15 at the ends (Fig 6B) [1.12.556 §6]. These are targets for shape, not for a fit.

### 7.5 hGRU (Pathfinder, parameter counts, contour correlation)

| Measure | Printed value | Locator |
| --- | --- | --- |
| Minimum timesteps to solve | 4, 6, 8 for path lengths 6, 9, 14 | [1.12.532 §6, p. 6] |
| Pathfinder accuracy and ALC | Plotted only (Fig 3a, 3b); no numbers in the text | [1.12.532 §6, p. 7] |
| Parameter ratio to hGRU, closest competitors | At least 200 times (FCN); U-Net over 350 times; SegNet 400 times; ResNet-152 nearly 1000 times | [1.12.532 §6, Fig 3c, p. 7 to 8] |
| Human contour correlation | 0.947, averaged over N = 2 observers; number of points not printed | [1.12.532 §6, Fig S6, supp p. 9] |

The best of five runs is chosen on the test split, and no validation split is described [1.12.532 §9 items 6 and 7]. A build that compares to these numbers has to say the same.

### 7.6 Hawkins and Ahmad 2016, and Hawkins, Ahmad and Cui 2017

| Measure | Printed value | Locator |
| --- | --- | --- |
| False-match probability, s = 10, theta = 10, n = 200,000, a = 2,000 | 9.8 × 10^-21; recomputed from eq 1 as 9.78 × 10^-21 (reproduced) | [1.12.516 §3, §6, p. 3] |
| False-match probability, s = 20, theta = 10 | Printed 1.6 × 10^-18; recomputed 1.65 × 10^-15 (not reproduced) | [1.12.516 §6, §9 item 1] |
| Sequence prediction, HTM network | Reaches the 50 percent maximum after about 2,500 elements; first-order network about 33 percent | [1.12.516 §6, Fig 6A] |
| Cell death tolerance | No loss up to about 40 percent of cells | [1.12.516 §6, Fig 6B] |
| Single-column convergence | 11 sensations (one example) | [1.12.518 §6, Fig 3B] |
| Three-column convergence | 4 sensations (one example) | [1.12.518 §6, Fig 3C] |
| Capacity, single column | Perfect recognition up to 400 objects | [1.12.518 §6, Fig 5A] |
| Noise robustness | No effect up to 20 percent sensory and 40 percent location noise | [1.12.518 §6, Fig 6A; §9 item 2 on the sensation count] |

### 7.7 Harris and Shepherd 2015 (qualitative)

The review prints no numbers. The qualitative claims a build can check are these: PT cells have the highest in vivo rates of the excitatory classes; L2/3 IT cells fire sparsely, with L2 sparser than L3; most CT neurons are silent in vivo; optogenetic drive of L2/3 IT cells produces oscillation in L2/3 and L5A/B and not in L4 or L6; CT projections can be slow, up to 30 ms in rabbit S1 [1.12.542 §6].

### 7.8 Measures that rest on excerpts

Thomson 2010 now has an extract (`papers/1.12.515.md`), and its layer 6 to layer 4 numbers in section 2.3 are read from it: an EPSP of about 0.2 mV in seven cat pairs against 0.9 mV for layer 4 to layer 4, facilitating [1.12.515 §6, lines 679 to 686]. Olsen 2012 (81 to 84 percent suppression by layer 6 drive) and Lee and Maunsell 2009 (rho 0.76 for attention through normalization weights) are still carried in the round 1 report as [excerpt], with no extract in `papers/` [report p1 §3, p2 §8]. They are listed as targets with that status. Keller and Mrsic-Flogel 2018 prints no number (1.12.548 §6); its results are qualitative, as section 2.2 records.

## 8. lamina status

The table lists the code that implements or approximates a rival law, what it cites, and whether its constants match the print. Line numbers are from the current tree.

| Mechanism | Code (class, file:line) | Cited paper | Matches the print? | Departures and gaps |
| --- | --- | --- | --- | --- |
| Shunt equilibrium, e = 0 | `kernel/Kernels.java:38` `shuntEquilibrium` (ceiling p - floor q over decay + e p + q) | Raizada and Grossberg eqs 15, 18 (in the Javadoc) | With decay sigma^2, ceiling 1, floor 0, e 0, it gives E/(sigma^2 + sum E), which is Heeger eq 4 at steady state [inferred from the formula; no test pins this] | Heeger's eq 4 is feedforward in the paper, with the feedback network replacing it; the kit does not implement A1 to A3 |
| LAMINART layer 6 (eq 14 and eq 15) | `laminart/LaminartCircuit.java:276`, `EquilibriumLayer` with `Shunt(1, 1, 0, 1)` | LAMINART eq 15, layer 6 equilibrium [1.12.354 §3] | Matches eq 15 form [1.12.354 §3, §11 excerpt check] | V2 layer 6 eq 22 is printed without the alpha C term; the code follows the printed eq 22, not the text's "identical" claim [1.12.354 §9] |
| LAMINART layer 4 (eq 17 and eq 18) | `laminart/LaminartCircuit.java:277`, `EquilibriumLayer` with `Shunt(1, 1, 1, 1)` and a Hill term on `wPlusM`; drive `ETA_PLUS` at line 232 | LAMINART eq 17, 18 | Matches [1.12.354 §11]. eta+ 2.1 is printed at p. 24 and the code uses that value (line 51) | The paper does not print W+ or W-. The code's values for them are not checked in this document |
| LAMINART layer 4 interneurons (eq 19) | `laminart/LaminartCircuit.java:264`, integrated `Shunt(1, 1, 0, 1/DELTA_M)` with `ETA_MINUS` 1.5 (line 52) and `DELTA_M` 0.01875 (line 53) | LAMINART eq 19 | Matches the print [1.12.354 §11] | The m equilibrium is not closed-form in the print [1.12.354 §3, eq 19] |
| LAMINART layer 2/3 pyramids (eq 20) | `laminart/LaminartCircuit.java:268`, integrated `Shunt(1, 1, PSI, 1/DELTA_Z)` with `Rectified(LAMBDA, y)` and `A_EXCIT` 3 (line 59) | LAMINART eq 20 | Matches [1.12.354 §11] | Constants `LAMBDA` 1.5 (line 57), `PSI` 0.5 (line 58), `DELTA_Z` 0.0125 (line 55) |
| Role kernel layer 6 | `layer/Layer6.java` | Used in `listparse/ListParseKitCircuit.java:127` (empty modulatory list) and `kg14/Kg14Circuit.java:194` | Not used by LAMINART | The S14 round 1 report's claim that LAMINART uses the Layer6 and Layer4 kernels is not right: the grep finds neither in the laminart package [1.12.542 §11; 1.12.503 §11] |
| Role kernel layer 4 | `layer/Layer4.java` | Used in `listparse/ListParseKitCircuit.java:120` and `kg14/Kg14Circuit.java:188` | Not used by LAMINART | Same as above |
| Layer 5 | None | Douglas and Martin's output layer, Hawkins' output layer | Not built | Gap 13 in the S14 report |
| Layer 6 role with modulatory terms | `layer/Layer6.java`, `ModulatorySet`, `OffSurround` | Bastos 2012 deep expectations; corticothalamic modulator | Generic role; no assignment of expectation or error populations | [1.12.504 §11] |
| Spiking microcircuit, connectivity map, leaky integrate-and-fire | None | Potjans and Diesmann | Not built. The `spiking` hits in listparse and fillingin are not neuron models | [1.12.531 §11] |
| Predictive coding error and expectation units, precision gain | None (`pathway/Precision.java` is a compensated summation for slow weights, not expected precision) | Shipp 2016; Bastos 2012; Rao and Ballard 1999 | Not built | [1.12.509 §11] |
| Rao and Ballard estimate and error network | None; no hits for predictive coding, endstop or residual error terms in `src/` | Rao and Ballard 1999 | Not built | [1.12.574 §11] |
| hGRU gated horizontal state | None; no `GRU`, `hGRU` or learned-gate-from-weights term | Linsley et al. 2018 | Not built; needs a learned-gate term the kit does not have | [1.12.532 §11] |
| HTM neuron, permanences, minicolumn sequence memory | None; `withTMinusScale` in `LaminartCircuit` is a substring match only | Hawkins and Ahmad 2016; Hawkins, Ahmad and Cui 2017 | Not built | [1.12.516 §11; 1.12.518 §11] |
| Oscillation, coherence, spectral Granger causality | None | Bastos et al. 2012, 2020 | Not built; the laminar rate kernels have no oscillatory state | [1.12.513 §11] |
| Print-setting constants | `LaminartCircuit.Options.PRINT` (line 90) carries the print settings: T_PLUS_V2_SCALE 0.625, V12 gains 1 and 5, attention SD 1.5 | LAMINART | Matches the constants the extract checked [1.12.354 §11] | The T matrices are stored source by target; the text does not fix that reading [1.12.354 §11]. No engineered constant in S16's rival models is in code; the two-ratio layer 6 build in report p2 §9 is a proposal |

The round 2 notes record that `Kernels.shuntRate` has no slot for the inhibitory coefficient E_i in the review in 1.12.351 eq 1, which is fixed at 1 in the kit [note: r2-notes, 1.12.351]. This is a kit limit, not a defect: an E_i above 0 folds by Rule F3 (S15 §4.1), and KG14 eq 6 is built that way.

## 9. Corrections and inconsistencies

Each line gives what the source or the round 1 report says, what the print says, and where. The round 1 report's parts are cited as `report p1`, `p2`, `p3`.

| # | Source said | The print says | Locator |
| --- | --- | --- | --- |
| 1 | Removing feedback removes endstopping in 27 of 28 units (report p2 §8) | 28 of 32 endstopped with feedback; all but 5 of the 28 lose endstopping without it, 23 of 28 or 82 percent | [1.12.574 §6, §10 Q2; p. 83, Fig 5b legend] |
| 2 | Rao and Ballard gives no layer to the error units (report p1 §4) | The error-detecting neurons are placed in layer 2/3, as a posit | [1.12.574 §2, §10 Q3; p. 80, p. 84] |
| 3 | Heeger eq 4 at p. 184 (report p2 §8) | Eq 4 is at p. 183; p. 184 has eqs 6 to 8 | [1.12.556 §3] |
| 4 | Olsen 2012 suppression is 81 to 84 percent (report p2 §8; LAMINART section 12) | Bastos 2012 quotes 76 percent for LGN and about 80 to 84 percent for V1, through Olsen; the 81 to 84 figure is not checked against Olsen itself | [1.12.504 §6, PDF p. 11] |
| 5 | Bastos 2020 gives superficial versus deep alpha and beta coherence at P < 1e-9 (report p1 §6) | P = 1e-9 is the pre-sample difference in area 7A, superficial over deep (Figure 6C). No general superficial-deep P value of 1e-9 is printed | [1.12.513 §6, Figure 6C] |
| 6 | L2/3 to L4 targets only interneurons (report p1 §3, citing p. 16 and supplement p. 46) | Table 4 gives T = -0.8 for L2/3e to L4, a strong interneuron bias, not an exclusive one | [1.12.531 §4, Table 4, p. 16; supplement p. 46] |
| 7 | Potjans and Diesmann is the 2014 article (report p1 §2, p2 §7.7) | The file is the 2011 arXiv v1 preprint (arXiv:1106.5678v1). Values and page numbers are from the preprint. Pages cited from the 2014 text, such as p. 30 and pp. 46 to 47, have to be checked against the 2014 text | [1.12.531 §1, version note] |
| 8 | Potjans and Diesmann catalogued as 2021, author from the catalog (report p2 §7.7) | Catalog year and author come from the PDF's metadata; the paper is 2014 (catalog DOI) and the author line is from the metadata | [1.12.531 header; round 2 notes, catalog batch] |
| 9 | Hawkins 2017 gives layer 6 a feedforward input and layer 5 an output (report p1 §3) | There are two instances. Instance 1 has layer 4 input and layer 2/3 output; instance 2 has layer 6a input and layer 5 output | [1.12.518 §2, §3, p. 9] |
| 10 | Harris and Shepherd's authorship is inferred from the title (report p1 §2) | The extract's reference line gives Harris KD and Shepherd GMG. Volume, pages and DOI are from memory in the extract and are not checked against PMC4889215 | [1.12.542 header] |
| 11 | Linsley et al. gamma-net BSDS500 ODS F1 of 0.802 against 0.806 for BDCN and 0.803 for humans, attributed to LAMINART section 13 (report p2 §8) | Not a number in 1.12.532. The hGRU paper prints a human contour correlation of 0.947 (Fig S6). The ODS figure belongs to the gamma-net paper, which was not read for this document | [1.12.532 §6; report p2 §8] |
| 12 | Normalization as "R = E/(S + sigma)" (report p1 §6, citing Reynolds and Heeger 2009) | Heeger 1992 eq 4 is E/(sigma^2 + sum E), with the squared semisaturation and the pooled energy. The report's form is a different notation and is not Heeger's printed law | [1.12.556 §3, eq 4] |
| 13 | LAMINART layer 6 to layer 4 is an excitatory on-centre with no measurement (report p2 §7.1) | The claim that no source measures the on-centre directly is correct. The Potjans anatomical column for L6e to L4e is 0.12, and its target specificity T = -0.4 sends about 37 percent of those synapses to interneurons [inferred from the Delta formula, 1.12.531 §3 p. 8], so the claim needs the target-type qualifier | [1.12.531 §10; §3 Table 4] |
| 14 | S14 round 1 report says LAMINART uses Layer4 and Layer6 role kernels (lines 262 to 279) | `LaminartCircuit.java:276` and `:277` build `EquilibriumLayer` objects. The role kernels are in `listparse/ListParseKitCircuit.java:120,127` and `kg14/Kg14Circuit.java:188,194` | [code grep; 1.12.503 §11; 1.12.542 §11] |
| 15 | Hawkins and Ahmad 2016 is not in S16's section 12 list (report p3 §12) | It was routed to S16 without a question. Its s = 20 example does not reproduce (1.6 × 10^-18 printed, 1.65 × 10^-15 recomputed) | [1.12.516 §9 item 1, §10] |
| 16 | Carandini and Heeger cited as 2012 (report p1 §6) | Lamina's code cites it as "Carandini and Heeger 2011, Nat Rev Neurosci 13:51" (`kg14/Kg14Selection.java:31`, `pathway/SoftmaxMasking.java:11`). The volume matches the January 2012 issue [from memory, not checked] | [code grep] |

Inconsistencies inside the papers that a build would meet:

Potjans and Diesmann's Table 7 modified physiological values cannot be reproduced from Table 1 alone by eq 3 [1.12.531 §9 item 2]. Its supplementary cross-references point to Tables 2, 3, 4 and 5 in the wrong places [1.12.531 §9 item 3]. Its synapse counts in Table 7 are in billions in the caption and in millions in the text [1.12.531 §9 item 4].

Bastos 2020 gives the gamma band as 40 to 90 Hz in Results and 40 to 100 Hz in the Introduction, and it gives the high-beta band as 20 to 27 Hz and 22 to 28 Hz [1.12.513 §9]. Its Discussion says superficial layer effects hold for spiking, where the Results give the effect for MUA in V4 only [1.12.513 §9].

Hawkins and Ahmad 2016 gives three thresholds: a permanence connection threshold of 0.3 in one section and 0.5 in Methods, and an NMDA threshold of 10, 12 and 15 in three places [1.12.516 §9 items 3 and 4].

hGRU eqs 1 and 2 are rectified, while the hGRU itself uses tanh in eqs 5 and 8 [1.12.532 §9 item 4]. The hGRU training length is two epochs on p. 6 and four on p. 8 for the per-pixel models [1.12.532 §9 item 5].

Douglas and Martin's reference list prints "Witteridge" for Whitteridge [1.12.503 §9]. Shipp's reference list gives Shipp and Zeki 1989a and 1989b the same DOI [1.12.509 §9 item 4]. Shipp's layer 4B error units are "large pyramidal cells" on p. 7 and "large spiny stellate neurons" on p. 16 [1.12.509 §9 item 2]. Heeger's eq 10 and eq 12 print V_e and V_c for the same tuning function [1.12.556 §9]. Its A3 is said to have "the same form as eqn. (4)", and it does not, since A3 has an R_max term [1.12.556 §9].

## 10. Open items

Each item names what could not be settled from the held papers and the paper that would settle it.

1. Layer 6 to layer 4 target type and the sign of the on-centre. The 1984 EM source (McGuire et al. 1984, J Neurosci 4) and Ahmed et al. 1994 (J Comp Neurol 341) are the two readings Potjans and Diesmann set against each other [1.12.531 §10]. Neither is in T3 [report p2 §11]. Either would settle the target type. Thomson 2010 (1.12.515) gives the amplitude and facilitation numbers and leaves the target class unmeasured (section 7.8).
2. Potjans and Diesmann 2014 text. The integrated map, Table 3 and Table 4 may differ from the 2011 preprint [1.12.531 §1]. The 2014 article is the one the catalog names. It would settle the page-level claims listed in section 9 item 7.
3. Binzegger, Douglas and Martin 2004, J Neurosci 24. It supplies the anatomical counts behind Potjans and Diesmann's N and C_a [1.12.531 §4]. Not in T3 (docs/research/missing-papers.md line 69, as cited in report p2 §11).
4. Douglas, Martin and Whitteridge 1989 (Neural Computation 1). Cited in Douglas and Martin's references and in Bastos 2012; not in T3 [1.12.503 §9; 1.12.504 §8].
5. Rao and Ballard's Fig 5b bar counts. The histogram count of endstopped units (about nine by eye, against five in the text) needs a higher-resolution render of Fig 5b or the source data. Ref 26 is the source for the Fig 6 parameters, and it is not in the extract [1.12.574 §4, §9].
6. Heeger's eq 8 rectifier bracket. The extract writer read the bracket from the text, not from the image. A render at higher resolution would settle it [1.12.556 §3, eq 8].
7. Harris and Shepherd volume, pages and DOI (section 9 item 10). Checking PMC4889215 would settle them.
8. Closed. Keller and Mrsic-Flogel 2018 (1.12.548) and Thomson 2010 (1.12.515) were read whole for this revision. Keller supplies the signed error form (section 4.2) and the layer 2/3 mismatch placement (section 2.2); it has no layer 6 data. Thomson supplies the layer 6 to layer 4 numbers (sections 2.3, 7.8); its target class stays open.
9. Carandini and Heeger 2012 and Reynolds and Heeger 2009. Only excerpts are in T3. The normalization form each prints would settle the Heeger eq 4 lineage [report p1 §1].
10. Kanai et al. 2015, eq A3, which Shipp's Figure 1 cites for the template's dynamics [1.12.509 §3]. Not in T3. It is the only equation the template could be built from.
11. Per-monkey and per-layer sample sizes for Bastos 2020. The paper pools both monkeys and gives no per-layer N for coherence and GC [1.12.513 §9, §10]. Only the authors' data would settle them; the printed text and STAR Methods do not.
12. Mély, Linsley and Serre 2018 (the hGRU parent circuit, Psychological Review 125(5)). Its tumbler was not looked up [1.12.532 header]. Its equations would settle the continuous-model constants in hGRU eq 1.
13. Felleman and Van Essen 1991, cited for the hierarchy order that Bastos 2020 uses to label feedforward and feedback [1.12.513 §2]. Not in T3 as a whole reading; the order is not tested by the paper.
14. Hawkins and Ahmad 2016 S1 Text (Tables A to C), which hold the error rates behind the thresholds. Not in the PDF [1.12.516 §9 item 9].
