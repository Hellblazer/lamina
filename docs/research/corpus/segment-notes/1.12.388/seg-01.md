# Brown, Bullock & Grossberg: How Laminar Frontal Cortex and Basal Ganglia Circuits Interact to Control Planned and Reactive Saccades (segment 1 of 4, PDF pp. 1-16)

## Scope

PDF pages 1-16 (printed pages 0-15). The printed page is the PDF page minus 1.

Headings as printed, with PDF pages:
- Title, authors, Acknowledgements: PDF 1 (printed 0)
- Abstract: PDF 2 (printed 1)
- Introduction: PDF 3-4 (printed 2-3)
- Methods, with the statement of the fourteen hypotheses: PDF 5 (printed 4)
- Hypotheses 1 to 14, numbered in the text: 1-2 at PDF 5; 2-5 at PDF 6; 6-8 at PDF 7; 8-9 at PDF 8; 9-10 at PDF 9; 10 at PDF 10; 11-12 at PDF 11; 12-14 at PDF 12; 14 ends at PDF 13
- Mathematical model: PDF 13 (printed 12)
- Visual inputs to the cortical cell types: PDF 13 (printed 12), Eqs (1)-(3)
- Reactive and attentive processing: PPC, SC, and SNr gating signal: PDF 14 (printed 13), Eqs (4)-(11)
- Planning in the frontal eye fields: PDF 15-16 (printed 14-15), Eqs (12)-(17)

Bibliography: none in these pages. The segment ends inside the Methods section, and the references start later in the document. Pages 1 and 2 are title and abstract, not bibliography.

The segment states the TELOS model, a laminar account of how frontal cortex and basal ganglia (BG) gate saccades. Its first half (pages 1-12) gives the fourteen verbal computational hypotheses. The second half (pages 13-16) gives the differential equations for the visual inputs, the posterior parietal cortex (PPC), the superior colliculus (SC), the substantia nigra pars reticulata (SNr) gate, and the frontal eye field (FEF) layers. The authors say the model accounts for learning and performing fixation, single saccade, overlap, gap, and memory-guided saccade tasks, and reproduces seventeen cell-dynamics types. Those simulations are not in these pages.

## Content by section

Abstract (PDF 2). The model, TELOS, has fourteen hypotheses. Planning in cortical layers III, Va and VI is dissociated from execution in layer Vb. The direct, indirect and hyperdirect BG pathways gate plans, including deferred execution and switching among sensory-motor mappings. The model learns a What-to-Where transformation. Dopaminergic reward and non-reward signals drive learning. Cell dynamics are said to match seventeen types.

Introduction (PDF 3-4). The problems are: balancing reactive against planned movement, linking object recognition (What stream) to movement (Where stream), and choosing among many learned plans with different discriminative and scheduling constraints. The authors cite BG lesion syndromes (Parkinsonian akinesia, Huntington's chorea, ballism), and the amphibian and mammalian BG-tectum and BG-frontal loops. They say frontal oculomotor areas (PFC, FEF, SEF) add non-motor coordinates, working memory, feature conjunctions and sequencing. Their hierarchy: SC handles reactive saccades by default, and frontal plans take control of the SC when reactive saccades are insufficient. Figure 1 is the task set, and Figure 2 the macrocircuit (both outside these pages).

Methods (PDF 5-13). The text states that fourteen hypotheses "frame" the equations. Table 1 gives abbreviations (not in these pages). The authors say most assumptions are shared with earlier models (Hikosaka & Wurtz; Crosson; Albin, Young & Penney; Bullock & Grossberg; Mink & Thach; Houk & Beiser; Wickens; Graybiel; Schultz; Redgrave et al.), and that the mathematical implementation has predictions that differ from those models. The name TELOS is glossed as "TElencephalic Laminar Objective Selector".

Hypotheses (PDF 5-13):
- H1 (PDF 5): normalising on-centre off-surround networks allow competition among plans and a limited-capacity working memory, where relative activation codes priority (Grossberg 1973, 1978, 1982; Bullock & Rhodes 2003; Averbeck et al. 2002).
- H2 (PDF 5-6): parallel BG channels are normally-closed gates, which cooperate with thalamus, SC and FEF to withhold saccades. Four data sets: tonic GPi/SNr firing, pauses that release targets, lesion syndromes from hypo- to hyperkinetic, and independence of parallel loops.
- H3 (PDF 6): the direct pathway releases plan execution by inhibiting tonic GPi/SNr output.
- H4 (PDF 6): striatal competition. Plans bid in parallel through excitation of SPNs. Other plans are opposed by GABA feedforward interneurons (GABA-SI), at a ratio of about 1:20 to SPNs. The text cites Wilson et al. 1989, Koos & Tepper 1999, Gernert et al. 2000, and Jaeger et al. 1994 on weak recurrent inhibition.
- H5 (PDF 6-7): a high SPN threshold means striatal gating needs convergent cortical input from one plan. Evidence: saccadic averaging (Ottes et al. 1984), postural hybrid responses in PD (Horak et al. 1989), and choreic coactivation in HD.
- H6 (PDF 7): the indirect pathway supplies a STOP signal that defers a primed plan. Its short route (striatum-GPe-GPi/SNr) is treated as more potent than the STN route. Cites Wichmann & DeLong 1996, Hazrati et al. 1990, Hassani et al. 1996, Levy et al. 1997.
- H7 (PDF 7): thalamo-striatal feedback (de las Heras et al. 1998; McFarland & Haber 2000) routes a specific teaching signal to the indirect channel of the direct channel that just fired. The authors say this rests mainly on anatomy and computation.
- H8 (PDF 7-8): laminar maps. Planning cells (layers III, Va, VI) send bids to the BG. Executive cells (layer Vb) fire when their gate opens. The authors cite Iwabuchi & Kubota 1998 for layer III early-onset cells before layer V output. A "plan" needs a bid to telencephalic decision centres.
- H9 (PDF 8-9): small BG channels control large zones. The cortico-striatal "funnel" is cited (Zheng & Wilson 2002; Oorschot 1996; Wickens 1997). Models have a one-to-many GPi/SNr-to-cortex relation. Each frontal zone is topographically matched through PNR-THAL. The model uses three BG channels and three gateable cortical zones (GCZ) in FEF.
- H10 (PDF 8-10): selective gating of premotor zones. SC maps code vector, not modality. FEF zones differ by input: ITp (feature-selective, retinotopic) to FEF zone 45A, ITa (position-invariant objects) to FEF zone 45B. The GCZs are GCZf (fixation feature), GCZt (target feature), and GCZo (object, the What-to-Where zone). Cites Bullier et al. 1996, Tanaka et al. 1991, Bichot et al. 1996.
- H11 (PDF 11): sustained plan activity is a local recurrent property, primed by layer VI. Cites Asaad et al. 2000, Hoshi et al. 1998, Durstewitz et al. 2000 (contrast: a thalamo-cortical loop model).
- H12 (PDF 11-12): phasic dopamine bursts and dips drive reinforcement learning. Burst increments D1 weights on direct-channel SPNs (SP, DYN), dips increment D2 weights on indirect-channel SPNs (ENK). Cites Schultz 1998, Eyny & Horvitz 2003, Berretta et al. 1997 (contrast with Young & Penney 2001), Steiner & Gerfen 1998. The traces are brief second-messenger traces.
- H13 (PDF 12): SC feedback to FEF plan cells is a specific teaching signal (Sommer & Wurtz 1998). Post-saccadic inhibitory reset cells (Bruce et al. 1985) end plans once execution starts.
- H14 (PDF 12-13): cortico-subthalamic hyperdirect excitation (layer Vb collaterals to STN, then GPi/SNr) locks out competing plans during execution. Contrasted with Nambu et al. 2002 (stimulation-based) and Turner & DeLong 2000.

Mathematical model (PDF 13). Each cell obeys a shunting membrane equation with separate excitatory and inhibitory conductances (Hodgkin 1964; Grossberg 1973). Figures 6a and 6b give the cell types (not in these pages). Table 2 gives supporting anatomy (not in these pages).

Visual inputs (PDF 13). External stimuli are convolved with a Gaussian to give I_xyj (Eq 1). FEF input signals: a positional transient at 50-80 ms after threshold crossing (Eq 2), and a feature-discriminating signal at 100-130 ms (Eq 3). The timing is fitted to FEF burst data (Figure 9A, not in these pages). PPC input is sustained after 50 ms (Eq 4). Anterior IT features are space-invariant leaky integrators (Eq 5).

PPC, SC, SNr (PDF 14). PPC activity P_xy in LIP (Eq 6), with excitation from visual input, FEF output, and FEF plan layers (Eq 7), a visual input with a peripheral bias (Eq 8), inhibition with lateral and self-inhibition (Eqs 9, 10). SC activity S_xy is excited by PPC and FEF output and inhibited by SNr output G (Eq 11). The SC has burst cells but no buildup cells, and no FEF-plan-to-SC projection. The authors say a buildup model is in Grossberg et al. 1997.

Planning in FEF (PDF 15-16). FEF input cells F^(I) (Eq 12), layer VI arousal F^(G) (Eq 13), plan layer cells F^(P) (Eq 14), with excitation from input, layer VI through threshold q (Eq 15), threshold q (Eq 16), and a sigmoid f^(P) (Eq 17). The authors say the sigmoid lets recurrent excitation sustain activity once a plan cell exceeds 0.5.

## Architecture and mechanisms

- Cortical layers: layer III/Va planning cells (cortico-striatal source), layer Vb executive cells (cortico-brainstem), layer VI (arousal of FEF plan layer, PFC to FEF modules). PDF 5-12.
- FEF input layer F^(I) (granular or supragranular; V4 and ITp input), with lateral feedforward inhibition. PDF 14.
- FEF plan layer F^(P), four kinds of cells (fixation or saccade, What-Where or Where-Where). Within-zone competition; between-zone competition for the same vector. PDF 15-16.
- FEF output layer F^(O), post-saccadic reset cells F^(X) (referenced, defined later). PDF 14-15.
- BG: striatal SPNs (direct, D1; indirect, D2), GABA-SI feedforward interneurons, GPi/SNr (tonic inhibition), GPe, STN (hyperdirect), PNR-THAL (SNr to thalamus to FEF). PDF 5-13.
- Thalamus: ITa and PNR-THAL relays; thalamo-striatal feedback (H7). PDF 6-7.
- PPC (LIP), with visual input, FEF input, and recurrent self-inhibition. PDF 14.
- SC, burst cells, gated by SNr. PDF 15.
- Dopamine: VTA/SNc phasic bursts and dips acting on cortical and striatal plasticity. PDF 11-12.

## Equations

One row per numbered equation on pages 1-16 (17 rows). Transcriptions are from the page images at 200 dpi (PDF 13-16). The text layer is not used for these.

| Label as printed | What it defines | Equation transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Gaussian-convolved visual signal | I_xyj = sum over (p,q) in Psi of I*_pqj exp(-((p-x)^2 + (q-y)^2)/(0.7)^2) | I, I*: stimulus and convolved signal; (x,y): cell position; j: feature; Psi: eight nearest neighbours | 13 (printed 12) |
| (2) | FEF positional input (transient, 50-80 ms) | I^(p)_xy = sum_j I_xyj if 50 ms <= t - t^(on)_xyj <= 80 ms; 0 otherwise | t^(on)_xyj: time I_xyj first exceeds 0.3 | 13 |
| (3) | FEF feature-discriminating input (100-130 ms) | I^(d)_xyj = I_xyj if 100 ms <= t - t^(on)_xyj <= 130 ms; 0 otherwise | j: feature | 13 |
| (4) | PPC input, sustained after 50 ms | I^(pc)_xy = sum_j I_xyj if t - t^(on)_xyj > 50 ms; 0 otherwise | | 14 (printed 13) |
| (5) | Space-invariant anterior IT feature cells | d/dt T_j = 150 (1 - T_j) I^(IT)_j - 30 T_j | T_j: IT feature activity; I^(IT)_j: input | 14 |
| (6) | PPC (LIP) activity | d/dt P_xy = 25 [ (1 - P_xy) P^(E)_xy - P_xy P^(I)_xy ] | P_xy: PPC cell; P^(E), P^(I): net excitation and inhibition | 14 |
| (7) | PPC excitatory input | P^(E)_xy = 5 (I^(PC)_xy + sum_i f^(O)(F^(O)_xyi)) + 2 ([F^(P)_xyi]^+)^4 | i = 1..3 FEF zones; F^(O): FEF output; F^(P): FEF plan | 14 |
| (8) | PPC visual input with peripheral bias | I^(PC)_xy = I^(pc)_xy + 0.01 (1.1 abs(x-1) + abs(y-1)) | (x,y): grid position, fovea at (1,1) | 14 |
| (9) | PPC inhibitory input | P^(I)_xy = 1 + 10 P^(R)_xy + 200 sum over (p,q) not equal (x,y) of ([P_pq]^+)^4 | P^(R): self-inhibition | 15 (printed 14) |
| (10) | Self-inhibiting interneuron | d/dt P^(R)_xy = 2 [ (1 - P^(R)_xy) P_xy - P^(R)_xy ] | | 15 |
| (11) | SC burst activity | d/dt S_xy = (1 - S_xy)(60 P_xy + 5 sum_i f^(O)(F^(O)_xyi)) - S_xy (800 [G^(SNr)_xy - 0.3]^+ + 10) | S_xy: SC cell; G^(SNr)_xy: SNr inhibition (eq 32) | 15 |
| (12) | FEF input cells | d/dt F^(I)_xyi = 60 (1 - F^(I)_xyi) [I^(d)_xyj + I^(p)_xy] - F^(I)_xyi [100 + 30 sum over (r,s) not equal (x,y) of (I^(p)_rs + I^(d)_rsj)] | i = 1..3 GCZ; feedforward lateral inhibition in the bracket | 15 |
| (13) | FEF layer VI arousal | d/dt F^(G)_i = (1 - F^(G)_i)(80 T_j + 2000 sum_j W^(CG)_ji [C_j - 0.35]^+) - 160 F^(G)_i | W^(CG)_ji: PFC to FEF module weight (learned, eq 55); C_j: PFC working memory | 15 |
| (14) | FEF plan layer activity | d/dt F^(P)_xyi = 500 [ (1 - F^(P)_xyi) F^(PE)_xyi - (F^(P)_xyi + 0.4) F^(PI)_xyi ] | F^(PE), F^(PI): total excitation and inhibition | 16 (printed 15) |
| (15) | Total excitation of plan cells | F^(PE)_xyi = F^(I)_xyi + 0.025 q(F^(G)_i, 0.15) + k^fpr f^(P)(F^(P)_xyi) + 0.1 sum_j W^(TP)_jxyi T_j + k^sfp [S_xy - 0.25]^+ | k^fpr, k^sfp: strengths (symbols; values not on these pages); W^(TP): ITa to plan weight (learned; no learning rule cited on these pages) | 16 |
| (16) | Threshold signal function | q(x, a) = 0 if x < a; x if x >= a | a: threshold | 16 |
| (17) | Steep sigmoid for recurrent excitation | f^(P)(x) = [x]^+^8 / ((0.5)^8 + ([x]^+)^8) | | 16 |

Equations referenced in these pages but defined later (not transcribed): (18) plan-layer lateral and recurrent inhibition (cited on PDF 16); (21) FEF output layer (cited on PDF 14); (32) SNr output G^(SNr) (cited on PDF 15); (55) reinforcement learning of W^(CG) (cited on PDF 16). Eqs (22), (26) and (56) are not cited on these pages.

## Parameters

Symbol and value, with units as printed (ms where stated), the page, and what uses it. Values are on pages 1-16 only.

| Symbol | Value | Units | PDF page | Used in |
|---|---|---|---|---|
| sigma (kernel width) | 0.7 | none | 13 | Eq (1) Gaussian |
| Psi neighbourhood | eight nearest neighbours | none | 13 | Eq (1) |
| t^(on) threshold | 0.3 | none (activation) | 13 | Eqs (2), (3) |
| positional window | 50 to 80 | ms | 13 | Eq (2) |
| feature window | 100 to 130 | ms | 13 | Eq (3) |
| PPC onset delay | 50 | ms | 14 | Eq (4) |
| T_j excitation gain | 150 | none | 14 | Eq (5) |
| T_j decay | 30 | none | 14 | Eq (5) |
| P_xy gain | 25 | none | 14 | Eq (6) |
| P^(E) visual weight | 5 | none | 14 | Eq (7) |
| P^(E) FEF plan weight | 2 | none | 14 | Eq (7) |
| P^(E) exponent | 4 | none | 14 | Eq (7) |
| peripheral bias | 0.01 | none | 14 | Eq (8) |
| magnification factor | 1.1 | none | 14 | Eq (8) |
| P^(I) constant | 1 | none | 15 | Eq (9) |
| P^(I) self-inhibition weight | 10 | none | 15 | Eq (9) |
| P^(I) lateral inhibition weight | 200 | none | 15 | Eq (9) |
| P^(I) exponent | 4 | none | 15 | Eq (9) |
| P^(R) rate | 2 | none | 15 | Eq (10) |
| S excitation from PPC | 60 | none | 15 | Eq (11) |
| S excitation from FEF output | 5 | none | 15 | Eq (11) |
| S SNr inhibition weight | 800 | none | 15 | Eq (11) |
| SNr threshold | 0.3 | none | 15 | Eq (11) |
| S tonic signal | 10 | none | 15 | Eq (11) |
| F^(I) excitation gain | 60 | none | 15 | Eq (12) |
| F^(I) lateral inhibition constant | 100 | none | 15 | Eq (12) |
| F^(I) lateral inhibition weight | 30 | none | 15 | Eq (12) |
| F^(G) excitation gain | 80 | none | 15 | Eq (13) |
| F^(G) learned-input weight | 2000 | none | 15 | Eq (13) |
| C_j threshold | 0.35 | none | 15 | Eq (13) |
| F^(G) decay | 160 | none | 15 | Eq (13) |
| F^(P) rate | 500 | none | 16 | Eq (14) |
| F^(P) inhibition offset | 0.4 | none | 16 | Eq (14) |
| F^(G) threshold a | 0.15 | none | 16 | Eq (15), q(F^(G), 0.15) |
| F^(G) weight | 0.025 | none | 16 | Eq (15) |
| T_j weight | 0.1 | none | 16 | Eq (15) |
| S threshold | 0.25 | none | 16 | Eq (15) |
| f^(P) exponent | 8 | none | 16 | Eq (17) |
| f^(P) half-point | 0.5 | none | 16 | Eq (17) |
| k^fpr, k^sfp | symbolic | none | 15-16 | Eq (15); values not given on these pages |

The 0.5 threshold on PDF 16 is the half-point of the sigmoid in eq (17), not a GO-input threshold. No GO-input threshold appears on these pages.

## Figures and tables

No figure or table is printed in these pages. The text has "about here" markers only: Figure 1 and Figure 2 (PDF 4), Table 1 and Figure 3 (PDF 5), Figure 4 (PDF 7), Figure 5 (PDF 10), Figure 6 (PDF 13), Table 2 (PDF 13). Their content is not in this segment and is not described here.

## Simulations

None in these pages. The text cites Figure 9A for the timing of eqs (2) and (3), Figures 10C and 11C for eqs (4) and (9), and Figures 9E, 9F and 9G in the hypothesis text. No caption or panel content for Figures 9 to 11 is on these pages, so their panels are not described here.

## Claims, predictions, limits

Stated by the authors in these pages:
- The model is a set of fourteen hypotheses with predictions that differ from earlier models. Several hypotheses say where they depart from prior models (H6, H7, H11, H12, H14); H2 does not.
- The authors say the striatum is a "silent structure" and that recurrent SPN inhibition is weak. Their model uses feedforward GABA-SI competition instead (H4).
- Plans that are not in the same GCZ are less likely to compete through intra-cortical inhibition, but striatal competition still lets only one GCZ get a strong GO (H9).
- Phasic DA bursts and dips have opposite learning effects on D1 and D2 pathways (H12). The authors say they do not read Berretta et al. 1997 as meaning sparse direct-pathway cortico-striatal links.
- Limits the authors state: the simplified SC omits buildup cells and FEF-plan-to-SC connections (PDF 15). The lockout protection in H14 is incomplete, since specialised membrane properties and recurrent GABA collaterals are not yet modelled (PDF 12). The planning/execution distinction across layers is claimed to be better implemented in columnar cortex than across areas (PDF 8). H7 rests on anatomy and computation, with little electrophysiology (PDF 7).
- The authors say the thalamo-cortical projection from PNR-THAL may reach layer Vb as well as layer VI, so it cannot serve the priming function other models assign to it (PDF 11).

## Relations

Works the text says the model builds on, extends, replaces or contrasts with (cited as printed):
- Builds on: Hikosaka & Wurtz 1983, 1989; Crosson 1985; Albin, Young & Penney 1989; Bullock & Grossberg 1991; Mink & Thach 1993; Mink 1996; Wichmann & DeLong 1996; Suri et al. 1997; Berns & Sejnowski 1998; Graybiel 1998; Schultz 1998; Brown et al. 1999; Redgrave et al. 1999; Grossberg 1973, 1978, 1982. The model is "a new model" for TELOS (PDF 5).
- Extends: Brown et al. 2000 (briefly reported earlier, PDF 5); Grossberg et al. 1997 (a fuller SC model with buildup cells, PDF 15).
- Contrasts with: Nambu et al. 2002 (H14, hyperdirect pathway, PDF 12); Durstewitz et al. 2000 (H11, thalamo-cortical loop, PDF 11); Young & Penney 2001 (H12, Berretta data, PDF 12); Prior striatal recurrent-inhibition competition models (H4, PDF 6); Models that place planning across areas, not layers (H8, PDF 8); Models that treat striatum as a general pattern recogniser (H12, Graybiel 1998, Amos 2000, PDF 11).
- Uses data from: Gancarz & Grossberg 1999 (developmental registration of FEF with SC and PPC, PDF 14); Zheng & Wilson 2002 (cortico-striatal funnel, PDF 8, 11).

## Forward and backward references

Within these pages:
- Symbol definitions outside these pages: F^(X) (PDF 16 text, post-saccadic cells; its defining equation is not cited on these pages); G^(SNr) (defined by (32), PDF 15, text refers forward); F^(O) (defined by (21), PDF 14); eq (18) (plan-layer inhibition, cited on PDF 16).
- Learning rules: W^(CG) (eq 13) is learned by eq (55), cited on PDF 16. No learning rule for W^(TP) (eq 15) is cited on these pages.
- Figure 9A is cited for the timing of Eqs (2) and (3) (PDF 13). Figure 10C is cited for Eq (4), and Figure 11C for Eqs (4) and (9) (PDF 14-15).

Later pages are not in this segment. Their dependencies on Eqs (1)-(17) are not checked here.

Lookups in full_text: the text layer for eqs (18), (21), (26), (32), (55), (56) is in the full extraction and was checked for the labels only. The equations were not transcribed.

## Page log

page_view: p. 1 (PDF): title page, authors, affiliations, acknowledgements; printed page 0
page_view: p. 2 (PDF): abstract and key words; printed page 1
page_view: p. 3 (PDF): introduction, first half; printed page 2
page_view: p. 4 (PDF): introduction, rest and BG/SC background; printed page 3
page_view: p. 5 (PDF): methods intro, hypotheses 1 and 2 start; printed page 4
page_view: p. 6 (PDF): hypotheses 2-5; printed page 5
page_view: p. 7 (PDF): hypotheses 5-8 start; printed page 6
page_view: p. 8 (PDF): hypothesis 8 and 9 start; printed page 7
page_view: p. 9 (PDF): hypotheses 9 and 10; printed page 8
page_view: p. 10 (PDF): hypothesis 10 (GCZ) and 11, 12 start; printed page 9
page_view: p. 11 (PDF): hypotheses 11-12; printed page 10
page_view: p. 12 (PDF): hypotheses 12-14 (text only, no equations); printed page 11
page_view: p. 13 (PDF): hypothesis 14 end, mathematical model, Eqs (1)-(3); printed page 12
page_view: p. 14 (PDF): Eqs (4)-(8), PPC subsection; printed page 13
page_view: p. 15 (PDF): Eqs (9)-(13); printed page 14
page_view: p. 16 (PDF): Eqs (14)-(17); printed page 15

## Segment check

Counted on PDF 1-16: 17 numbered equations (1)-(17), all on PDF 13-16; none on PDF 1-12. Printed headings present in the note: Acknowledgements, Abstract, Introduction, Methods, Mathematical model, Visual inputs to the cortical cell types, Reactive and attentive processing, Planning in the frontal eye fields. Printed parameter tables: none (Table 1 and Table 2 are "about here" markers only). Printed figures: none (markers for Figures 1-6 only). Nothing was added for these.

Checked against the page images: all 17 equation rows, term by term, sign by sign and sum range by sum range. Parameter values checked for sigma 0.7, eqs (5), (9), (11), (13), (14) and (17). Placements checked for Figures 1-2 (PDF 4), Figure 4 (PDF 7), Figure 5 (PDF 10), Figure 6 and Table 2 (PDF 13). Hypothesis content checked for H2, H4 (ratio about 1:20), H5, H6, H9 (three gates) and H12 (SP and DYN for bursts, ENK for dips).

Corrected, old to new:
- H10: "ITp ... to zones 45A and FEF, ITa ... to 45B" to "ITp to FEF zone 45A, ITa to FEF zone 45B" (text at PDF 10).
- Figure 4 placement: PDF 6 to PDF 7.
- Eq (15) row, W^(TP): "learned, eq 56" to "no learning rule cited on these pages". Eq (56) is not cited on PDF 1-16.
- Parameter row k^fpr, k^sfp: "k^fpri = 0.1 and 0.0 by zone are in eq 18 text" removed. The k^fpri values are not on these pages.
- Threshold 0.5 "for thalamic GO input in eq (22)" to a note that 0.5 on PDF 16 is the sigmoid half-point of eq (17). Eq (22) is not cited on these pages.
- Defined-later list: eq (18) cited on PDF 16, not 15; eq (55) cited on PDF 16; eqs (22), (26), (56) removed as not cited on these pages.
- Simulations: "Figures 9A, 9B, 9C, 9F" and their panel legends (visuomovement, transient sensorymovement, sustained) removed. The pages cite Figure 9A (eqs 2, 3), 10C and 11C (eqs 4, 9), and 9E, 9F, 9G in the hypothesis text, with no captions.
- Forward-reference sentence on dependencies of eqs 55-56 and of the simulations removed; these are on later pages.

Page log: lines for PDF 1 through 16 are all present. No page was missing, so none was added.

Not checked against the image: the "Figure 3 (PDF 5)" placement (checked by text order only), the Relations and Claims items, and the abstract's seventeen-types figure. These rest on the text layer.
