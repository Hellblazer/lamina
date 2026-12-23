# Segment 1 of 3: PDF pages 1 to 19 (printed pages 1 to 18)

## Scope

PDF pages 1 to 19 (printed pages 1 to 18; PDF p. 1 has no printed number). The segment ends mid-sentence on PDF p. 19, in the Integrated connectivity map section, where the text continues on a later page. No bibliography occurs in these pages.

Page references below are PDF pages unless marked "printed".

Section headings as printed, with PDF pages:
- Abstract (p. 1)
- Introduction (p. 2)
- Materials and Methods (p. 4, printed 3)
  - Connectivity data (p. 4)
  - Lateral connectivity model (p. 5)
  - Connectivity data analysis (p. 8)
  - Consistent modifications of target specificity (p. 8)
  - Compilation of the integrated connectivity map (p. 9)
  - Layer-specific external input (p. 9)
  - Network simulations (p. 9)
- Table 1 (pp. 6 to 8): modified physiological connectivity map, a data table
- Table 2 (p. 11): model description after Nordlie et al. (2009)
- Table 3 (p. 12): parameter specification
- Results (p. 13)
  - Comparison of connectivity maps (p. 13; Figure 2 on p. 14)
  - Lateral connectivity (p. 15; Figure 3 on p. 16)
  - Average model connectivity (p. 15)
  - Randomness and specificity (p. 17; Figure 4 on p. 18)
  - Table 4 (p. 19): amendment candidates for target specificity
  - Integrated connectivity map (p. 19, begins)

This part of the paper sets up the model. It compares the anatomical map of Binzegger et al. (2004) with the physiological map of Thomson et al. (2002), fits a Gaussian lateral connectivity profile to both, and compiles an integrated 8-population connection-probability map for a 1 mm2 network of 77,169 neurons. It also states the network simulation protocol (current-based LIF neurons, Poisson background, NEST) and the layer-specific external inputs. The simulation results are not on these pages.

## Content by section

Abstract (p. 1). Claims that the mismatch between simulated and measured spontaneous firing rates comes from incomplete connectivity maps. The authors integrate the two maps, which differ in lateral sampling range and in target-cell selection, and report asynchronous irregular activity with layer-specific rates, including a low rate for L2/3e, and thalamic-evoked patterns that match in vivo data. These are claims in the abstract; the supporting results are beyond this segment.

Introduction (p. 2). Reviews cell-type specific connectivity maps: Thomson et al. (2002) from electrophysiological recordings in L2/3, L4 and L5 of rat and cat slices; Binzegger et al. (2004) from Peters' rule applied to reconstructions of in vivo labelled cells in cat area 17. Cites Thomson & Lamy (2007) for contradictions between the two. Cites layer-specific rate data (Greenberg et al., 2008; de Kock & Sakmann, 2009): L2/3 pyramidal rates below 1 Hz, highest rates in L5. Cites earlier network models (Amit & Brunel, 1997; van Vreeswijk & Sompolinsky, 1996; Hill & Tononi, 2005; Traub et al., 2005; Haeusler & Maass, 2007; Izhikevich & Edelman, 2008; Binzegger et al., 2009) and states that none reproduced cell-type specific rates. The authors add photostimulation (Dantzker & Callaway, 2000; Zarrinpar & Callaway, 2006) and EM (McGuire et al., 1984) evidence on inter-layer target selection.

Connectivity data (p. 4, Eqs. 1 and 2). The anatomical map uses Binzegger et al. (2004) supplementary Table 6 (relative synapse counts times absolute synapse number K per connection). Connection probability from K synapses placed at random with multiple contacts is Eq. (1). Eq. (2) is its first-order Taylor form, valid for small K/(N_pre N_post). The modified anatomical map assigns the unassigned symmetric (inhibitory) synapses to within-layer projections from local interneurons, following Izhikevich & Edelman (2008). Because the probabilities scale as 1/(pi r^2), the authors use the area-corrected probability C~a = lim_{r to inf} C_a pi r^2. The physiological map combines independent hit-rate estimates from Thomson et al. (2002), Table 1, by the weighted sum of Eq. (3). Two probabilities (L2/3i to L5e, L4i to L2/3i) are set to 0.2 following Haeusler & Maass (2007). Table 1 (pp. 6 to 8) lists the hit rate data (existing, tested, publication) for each connection plus additional within-layer data from Thomson et al. (1996), Thomson & Lamy (2007) and Ali et al. (2007), which the text says are distributed uniformly to the reported layers. Table 1 entries are data, not transcribed here in full.

Lateral connectivity model (pp. 5 to 6, Eqs. 4 to 7). A Gaussian lateral profile C(r) = C0 exp(-r^2/(2 sigma^2)) (Eq. 4). C0 and sigma are assumed universal across the two maps. Experiments are modelled as random sampling within cylinders of radius r_a (anatomical) and r_p (physiological), with r_a > r_p, giving the mean probabilities C_a/p. The text gives their closed forms, sigma (Eq. 5) and C0 (Eq. 6), derived from the global means only. The model mean probability at network size r_m is Eq. (7), which the text expresses through C_p, r_p and C~a. The authors apply the lateral model only to compute the average probability for a given network size, not as the network's wiring.

Connectivity data analysis (p. 8). Recurrence strength is the ratio of mean within-layer to mean inter-layer probability. Loop strength is the ratio of the mean probability on the feed-forward loop (L4 to L2/3 to L5 to L6 to L4) to that of all other inter-layer connections. Both use only layers 2/3, 4 and 5: the text keeps only connections with estimates in both data sets, and L6 is left out on that basis. The scaling factor zeta (Eq. 8) compares individual connections where both maps are non-zero. Target specificity T (Eq. 9) is the normalised difference of the connection probabilities of the two connections making up a projection.

Consistent modifications of target specificity (pp. 8 to 9). Changing a projection's T has to keep its synapse count fixed. The fraction of synapses targeting excitatory neurons is Delta (an unnumbered display on p. 9). Physiological modifications use the single measured connection probability and an unnumbered display for the unmeasured one (p. 9). The text states that the anatomical modification is an effective redistribution of synapses that refines Peters' rule (p. 19; supplementary Fig. 13, not in this segment).

Compilation of the integrated connectivity map (p. 9). The procedure fits the Gaussian model, scales both maps to the model size, modifies each map's target specificities as instructed, and averages the two maps. No equation is given beyond those above.

Layer-specific external input (pp. 9 to 10). Three input types: thalamic afferents (from Binzegger et al., 2004, already in the anatomical map); gray-matter inputs estimated from bouton clusters (Binzegger et al., 2007), with a non-local cutoff of about 0.56 mm (a 1 mm2 local area); and white-matter inputs from the difference between Binzegger et al. (2004) and Beaulieu & Colonnier (1985) synapse counts, with subcellular counts from Izhikevich & Edelman (2008, supplementary figure 9). Counts are in supplementary Table 7 (not in segment). Inhibitory external-input target specificities are chosen in the range 0 to 0.1 (L2/3, L4, L5) and 0 to 0.2 (L6). The reference parametrisation uses the cell-type specific inputs; the authors also run randomised input sweeps (supplementary Fig. 18).

Network simulations (pp. 9 to 10). Eight populations of current-based LIF neurons with exponential synaptic currents, plus Poisson background spike trains (Amit & Brunel, 1997; Brunel, 2000a). Synaptic strengths and delays are Gaussian, sign-constrained, and delays are multiples of the step size. Parameters are in Tables 2 and 3, following Nordlie et al. (2009). An optional thalamic population of 902 Poisson relay cells drives L4 and L6 (Peters & Payne, 1993). Simulations use NEST (Gewaltig & Diesmann, 2007) with h = 0.1 ms, on 48 cores (Djurfeldt et al., 2010), for a network of about 80,000 neurons and 0.3 billion synapses. A distributed connection algorithm is described on PDF p. 13 (RandomPopulationConnect in NEST, planned), with the serial step and a parallel step (supplementary Fig. 16).

Results, comparison of connectivity maps (pp. 13 to 14, Fig. 2). The two maps have similar structure. Recurrence strength is above one and not significantly different between maps (z-test, P > 0.1). Loop strength is not significantly different (z-test, P > 0.05). Half of the inter-layer scaling factors are large (L2/3e to L4i, L5e to L2/3e, L4i to L2/3e, L4i to L2/3i) for both raw and modified data.

Results, lateral connectivity (pp. 15 to 16, Fig. 3). Absolute probabilities differ between the maps (supplementary Table 6). The authors attribute this to sampling radius: physiological slices sample somata within about 100 um (Thomson & Morris, 2002), and anatomical reconstructions extend up to 4 mm (Binzegger et al., 2007). The fitted spread (read from Fig. 3C as about 220 um for the raw map and about 300 um for the modified map; not printed in the text) is compared with Hellwig (2000) (150 to 310 um), Stepanyants et al. (2008) (about 200 um) and Braitenberg & Schuz (1998) (connectivity 0.1 at 100 um; the authors give 0.138 for nearby neurons at 100 um). The authors treat these agreements as support for independent sampling from one lateral profile.

Average model connectivity (pp. 15 to 16, Fig. 3D, E). Eq. (7) gives the average connection probability for a network of given size. The connectivity of networks up to about 7,000 neurons follows the physiological map, networks above 100,000 neurons follow the anatomical map, and the Gaussian interpolates between. A network of 80,000 neurons holds more than 85% of local synapses; one of 10,000 neurons holds about 20%. The authors choose 1 mm2 (77,169 neurons). The maximal average synaptic number per neuron is about 5,000, consistent with Binzegger et al. (2004, figure 11A). Fig. 3 plots other published cortical models for comparison.

Results, randomness and specificity (pp. 17 to 18, Fig. 4). Anatomical target specificity values exceed 0.2 (preferential excitatory targets), with some above 0.5, attributed to Peters' rule. Physiological values are smaller and more variable. Several physiological projections target only excitatory cells because inhibitory subtypes are undersampled. The L2/3e to L4 projection targets inhibitory cells only, which the authors say cannot be explained by morphology (Peters' rule, potential connectivity; Stepanyants et al., 2008). Three further candidates are named: L5e to L2/3 (Dantzker & Callaway, 2000; Thomson & Bannister, 1998; Thomson et al., 2002; Lefort et al., 2009), L2/3e to L6 (Zarrinpar & Callaway, 2006), L6e to L4 (McGuire et al., 1984), assigned intermediate values. Thomson & Morris (2002) and Thomson et al. (2002) argue that inhibition-specific feedback prevents reverberant excitation.

Results, integrated connectivity map (p. 19, begins). Table 4 lists the amendment candidates (see Table 4 below). The text is cut at the page end and continues in a later segment: the integrated map is compared with Lefort et al. (2009) mouse C2 data (scaling factors low, except the L4e to L4e outlier).

## Architecture and mechanisms

- Eight cortical populations (L2/3, L4, L5, L6, each excitatory e and inhibitory i) plus one thalamic Poisson population Th (p. 2, Fig. 1; p. 10, Table 2 B).
- Thalamo-cortical input to L4 and L6 (p. 2, Fig. 1; p. 9). Background Poisson input to every population (p. 2, Fig. 1; p. 9).
- Neuron model: current-based leaky integrate-and-fire, fixed threshold, fixed absolute refractory period, exponential-shaped post-synaptic currents (p. 9; p. 10 Table 2 D). Subthreshold dynamics and spike rule are in Table 2 D (p. 10).
- Connectivity: random connections with independently chosen pre- and post-synaptic neurons, binomial in-degree (p. 13, Table 2 C); weights fixed, drawn Gaussian; delays Gaussian, multiples of the step size (p. 10, Table 2 C).
- Synaptic weights: excitatory weight w, inhibitory weight g times w with g = -4 (p. 11, Table 3 C). Excitatory delays about twice inhibitory delays (p. 10).
- Target specificity mechanism: four inter-layer projections (L2/3e to L4, L5e to L2/3, L2/3e to L6, L6e to L4) are candidates for inhibition-specific targeting, set to tentative T values (-0.8 or -0.4, Table 4) (pp. 16 to 19).

## Equations

Numbered equations on pages 3 to 9, plus two unnumbered displays on p. 9. Transcribed from the 200 dpi page images (pp. 4, 5, 6, 9 of the PDF) and the 130 dpi images for p. 8.

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (1) | Connection probability from K random synapses with multiple contacts | C_a = 1 - (1 - 1/(N_pre N_post))^K | C_a connection probability; K synapse count; N_pre, N_post population sizes | 4 |
| (2) | First-order Taylor form of (1), valid for small K/(N_pre N_post) | C_a = K/(N_pre N_post) | as (1) | 4 |
| (3) | Physiological map: weighted combination of hit-rate estimates | C_p = sum_i R_i Q_i / sum_j Q_j | R_i hit rate of experiment i; Q_i tested pairs in experiment i | 4 |
| (4) | Gaussian lateral connection profile | C(r) = C0 exp(-r^2 / (2 sigma^2)) | r lateral distance; C0 peak probability; sigma lateral spread | 5 |
| (5) | Closed form of sigma from the two mean probabilities | sigma = r_p [-2 ln(1 - pi r_p^2 C_p / C~a)]^(-1/2) | r_p physiological sampling radius; C_p physiological global mean; C~a area-corrected anatomical global mean | 5 |
| (6) | Closed form of C0 | C0 = C~a / (2 pi sigma^2) | C~a; sigma | 5 |
| (7) | Mean connection probability for a network of radius r_m | C_m = (1/(pi r_m^2)) integral_0^{r_m} integral_0^{2pi} C(r) r dr dphi = (2/r_m^2) C0 sigma^2 [1 - exp(-r_m^2/(2 sigma^2))] = (C~a / (pi r_m^2)) [1 - (1 - pi r_p^2 C_p-bar / C~a-bar)^(r_m^2/r_p^2)] | C_m model mean; r_m model radius; r_p sampling radius; C_p-bar, C~a-bar global means (the printed bar notation is double on C~a) | 5 |
| (8) | Scaling factor between maps for one connection | zeta = max(C_a/C_a-bar, C_p/C_p-bar) / min(C_a/C_a-bar, C_p/C_p-bar) | C_a, C_p connection probabilities; bars global means | 8 |
| (9) | Target specificity of a projection | T = (C^{post=e} - C^{post=i}) / (C^{post=e} + C^{post=i}) | C^{post=e}, C^{post=i} probabilities onto excitatory and inhibitory targets | 8 |
| unnumbered, p. 9 (display 1) | Fraction of synapses targeting excitatory neurons, from (2) and (9) | Delta = (1 + T) N^{post=e} / ((1 - T) N^{post=i} + (1 + T) N^{post=e}) | Delta fraction of synapses onto e; T target specificity; N^{post=e,i} target population sizes | 9 |
| unnumbered, p. 9 (display 2) | Physiological modification from the measured connection | C^{post=i(e)} = ((1 - T)/(1 + T))^{+(-)1} C^{post=e(i)} | T target specificity; the bracketed exponent sign gives the other target type | 9 |

Note: the text on p. 9 refers to eq. (1) for the exact expression, and p. 5 cites the Supplemental Material for the closed forms of sigma and C0 (not in segment). Equation (8) has its arguments as printed; the page image shows no ambiguity.

## Parameters

Table 3 (p. 12), transcribed in full.

B+E populations and inputs (p. 11):
- Population size N: L2/3e 20683; L2/3i 5834; L4e 21915; L4i 5479; L5e 4850; L5i 1065; L6e 14395; L6i 2948; Th 902. Used in Eqs. (1), (2), (7) and in the simulation (p. 9).
- External inputs k_ext: L2/3e 1600; L2/3i 1500; L4e 2100; L4i 1900; L5e 2000; L5i 1900; L6e 2900; L6i 2100; Th not applicable. Used for background (p. 9).
- Background rate nu_bg: 8 Hz (p. 11).

C connectivity matrix (p. 11), probability from (column) to (row). Rows are target populations, columns are sources:

| to \ from | L2/3e | L2/3i | L4e | L4i | L5e | L5i | L6e | L6i | Th |
|---|---|---|---|---|---|---|---|---|---|
| L2/3e | 0.101 | 0.169 | 0.044 | 0.082 | 0.032 | 0.0 | 0.008 | 0.0 | 0.0 |
| L2/3i | 0.135 | 0.137 | 0.032 | 0.052 | 0.075 | 0.0 | 0.004 | 0.0 | 0.0 |
| L4e | 0.008 | 0.006 | 0.050 | 0.135 | 0.007 | 0.0003 | 0.045 | 0.0 | 0.0983 |
| L4i | 0.069 | 0.003 | 0.079 | 0.160 | 0.003 | 0.0 | 0.106 | 0.0 | 0.0619 |
| L5e | 0.100 | 0.062 | 0.051 | 0.006 | 0.083 | 0.373 | 0.020 | 0.0 | 0.0 |
| L5i | 0.055 | 0.027 | 0.026 | 0.002 | 0.060 | 0.316 | 0.009 | 0.0 | 0.0 |
| L6e | 0.016 | 0.007 | 0.021 | 0.017 | 0.057 | 0.020 | 0.040 | 0.225 | 0.0512 |
| L6i | 0.036 | 0.001 | 0.003 | 0.001 | 0.028 | 0.008 | 0.066 | 0.144 | 0.0196 |

Synapse and delay values (p. 11, Table 3 C):
- w: 87.8 +/- 8.8 pA, excitatory synaptic strength, used for all excitatory connections.
- g: -4, relative inhibitory strength.
- d_e: 1.5 +/- 0.75 ms, excitatory transmission delay.
- d_i: 0.8 +/- 0.4 ms, inhibitory transmission delay.

Neuron model (p. 11, Table 3 D):
- tau_m 10 ms, membrane time constant.
- tau_ref 2 ms, absolute refractory period.
- tau_syn 0.5 ms, post-synaptic current time constant.
- C_m 250 pF, membrane capacitance.
- V_reset -65 mV, reset potential.
- theta -50 mV, fixed firing threshold.
- nu_th 15 Hz, thalamic rate during input period.

Constants in the text (not in Table 3):
- Simulated EPSP amplitude 0.15 mV, rise time 1.6 ms, width 8.8 ms (p. 10).
- Computation step h = 0.1 ms (p. 13).
- Thalamic population 902 neurons (p. 9; Table 3 N_th).
- Physiological sampling radius about 100 um (p. 15). Anatomical axonal extent up to 4 mm (p. 15).
- Non-local cluster cutoff about 0.56 mm, corresponding to a 1 mm2 local network (p. 9).
- Cat area 17 surface 399 mm2 (p. 15).
- Chosen network: 1 mm2, 77,169 neurons (p. 15).
- Probabilities set to 0.2 for L2/3i to L5e and L4i to L2/3i (p. 4).
- Lateral spread and peak values for the raw and modified maps are given only in Fig. 3B and C as bars, not as numbers.

Table 4 (p. 19, PDF p. 19), target specificity T for amendment candidates:
- L2/3e to L4: -0.8 (Thomson et al., 2002)
- L5e to L2/3: -0.4 (Dantzker & Callaway, 2000)
- L2/3e to L6: -0.4 (Zarrinpar & Callaway, 2006)
- L6e to L4: -0.4 (McGuire et al., 1984)
- L2/3e to L5: 0.29 (Binzegger et al., 2004)
- L4e to L5: 0.32 (Binzegger et al., 2004)
- L2/3i to L5: 0.4 (Binzegger et al., 2004)
- L4i to L2/3: 0.23 (Binzegger et al., 2004)

Table 1 (pp. 6 to 8) is a hit-rate data table and is not reproduced in full here; its existing and tested counts are in the source table.

## Figures and tables

- Figure 1 (p. 3): schematic of the model, four layers with e and i populations, thalamic input and background input. Schematic.
- Figure 2 (p. 14): connection probabilities (anatomical, physiological, raw and modified), scaling factors, sampling-radius dependence of probability (panel B), recurrence strength (C), loop strength (D). Data and derived quantities from the two maps; not a simulation.
- Figure 3 (p. 16): lateral connectivity model schematic (A), fitted peak amplitude (B) and spread (C) for raw and modified maps, average connection probability (D) and synaptic convergence (E) against network size, with other published models. Analytic model from Eq. (7) plus literature points. Not a simulation.
- Figure 4 (p. 18): anatomical and physiological target specificity for each projection; three triangles and one highlighted physiological square (L2/3e to L4) mark the candidate i-specific projections. Data-derived.
- Table 1 (pp. 6 to 8): physiological hit-rate data. Data.
- Table 2 (p. 11): model description after Nordlie et al. (2009). Schematic.
- Table 3 (p. 12): parameters. Specification.
- Table 4 (p. 19): target specificity amendment candidates. Data and literature estimates.

Figures 5 and 6 are cited on p. 19 but are not in this segment.

## Simulations

Described on pp. 9 to 10, no results on these pages.
- Protocol: NEST (Gewaltig & Diesmann, 2007), grid-constrained solver, h = 0.1 ms, 48 cores; network of about 80,000 neurons and 0.3 billion synapses, in close to real time (Djurfeldt et al., 2010). Reference parametrisation of external input and connectivity (Table 3).
- Parameter variation: external inputs chosen randomly and uniformly within the bounds given on p. 10 (supplementary Fig. 18).
- Reported results: none on these pages. The abstract (p. 1) claims agreement with in vivo rates; the numbers are beyond this segment.

## Claims, predictions, limits

Stated by the authors in these pages:
- The discrepancies between the two maps are mainly in lateral sampling range and in specific target-cell selection (p. 1; p. 14 to 16). Recurrence and loop strength are not significantly different between maps (p. 13).
- Physiological mean connection probabilities are explained by sampling radius; the lateral model reconciles the two (p. 14).
- Straightforward use of the physiological map produces artifacts due to missing feed-forward inhibition (p. 17).
- Target-cell selection cannot be explained by Peters' rule or potential connectivity (p. 17). The L2/3e to L4 projection is the strongest case (T = -0.8).
- The model's average convergence for 1 mm2 is more than 85% of local synapses at 80,000 neurons and about 20% at 10,000 (p. 15). Limit: the network has no lateral structure; the lateral model enters only through the average probability (p. 15).
- The gray-matter and white-matter input estimates are derived from axonal cluster and synapse counts; the text does not call them approximations (pp. 9 to 10). The L2/3e to L4 and other candidate target selections are not quantified in paired recordings and are tentatively assigned values (p. 17).
- Limit: the lateral model assumes C0 and sigma are universal across both maps (p. 5). Physiological hit-rate statistics for interneuron-to-interneuron connections are poor (p. 12).

## Relations

- Builds on: Thomson et al. (2002) and Binzegger et al. (2004) as the two maps compared (pp. 2, 4).
- Builds on: Izhikevich & Edelman (2008) for the modified anatomical map and the white-matter inputs (pp. 4, 10). Haeusler & Maass (2007) for two probability settings (p. 4).
- Builds on: Nordlie et al. (2009) for the model description format (p. 10). Amit & Brunel (1997) and Brunel (2000a) for Poisson background and LIF network (p. 10).
- Builds on: Gewaltig & Diesmann (2007) (NEST) and Djurfeldt et al. (2010) (p. 13).
- Contrasts with: Peters' rule (Binzegger et al., 2004), potential connectivity (Stepanyants et al., 2008) (p. 17). The authors say the L2/3e to L4 specificity is beyond these approaches.
- Similar to: Hellwig (2000) and Buzas et al. (2006), whose Gaussian lateral models the authors cite as similar to their own (p. 15).
- Compares with: Thomson & Lamy (2007) review (p. 2, Table 1), Lefort et al. (2009) mouse C2 data (p. 18).
- Contrasts with: earlier network models that did not match cell-type specific rates (Haeusler & Maass, 2007; Izhikevich & Edelman, 2008; Binzegger et al., 2009) (p. 2).

## Forward and backward references

- Eq. (1) exact expression is in the Supplemental Material (p. 9, not in segment; p. 4 cites the Supplemental Material for the validity of eq. (2)).
- Eqs. (5) and (6) closed-form derivations are in the Supplemental Material (p. 5, not in segment).
- Supplementary Table 6 (connection probability values, p. 4 and p. 14), Table 7 (external input counts, p. 9), supplementary Figs. 13, 16, 18 (pp. 7, 8, 9, 10): not in segment.
- Figures 5 and 6 and the integrated map results (p. 19 onward): later segments.
- Later parts are said to depend on: the integrated connectivity map (Table 4 candidates applied, p. 18 to 19), the parameters in Table 3 (used in the simulations), and the external input parametrisation (p. 9 to 10). The Results section on activity (abstract claims) builds on these.
- Symbols defined in this segment and used later: C_a, C_p, C~a, C_m, sigma, C0, zeta, T, Delta (pp. 4 to 9).

## Page log

page_view: PDF p. 1 — title page and abstract (arXiv header, authors, affiliations); no printed page number
page_view: PDF p. 2 — Introduction (printed p. 1)
page_view: PDF p. 3 — Figure 1 model schematic and caption (printed p. 2)
page_view: PDF p. 4 — Materials and Methods, connectivity data, Eqs. (1) to (3), at 200 dpi (printed p. 3)
page_view: PDF p. 5 — lateral connectivity model, Eqs. (4) to (7), at 200 dpi (printed p. 4)
page_view: PDF p. 6 — Table 1 start and rows, hit-rate data, at 200 dpi (printed p. 5)
page_view: PDF p. 7 — Table 1 continued, L4 and L2/3 rows (printed p. 6)
page_view: PDF p. 8 — Table 1 end; connectivity data analysis; Eqs. (8) and (9) (printed p. 7)
page_view: PDF p. 9 — target specificity modification; unnumbered displays for Delta and C^{post=i(e)}, at 200 dpi; layer-specific external input (printed p. 8)
page_view: PDF p. 10 — external input continued; network simulation protocol (printed p. 9)
page_view: PDF p. 11 — Table 2 model description after Nordlie et al. (2009), at 200 dpi (printed p. 10)
page_view: PDF p. 12 — Table 3 parameter specification, at 200 dpi (printed p. 11)
page_view: PDF p. 13 — Results, comparison of connectivity maps (printed p. 12)
page_view: PDF p. 14 — Figure 2 properties of connectivity maps (printed p. 13)
page_view: PDF p. 15 — Results, lateral connectivity and average model connectivity text (printed p. 14)
page_view: PDF p. 16 — Figure 3 lateral connectivity model (printed p. 15)
page_view: PDF p. 17 — Randomness and specificity text (printed p. 16)
page_view: PDF p. 18 — Figure 4 target specificity (printed p. 17)
page_view: PDF p. 19 — Table 4 amendment candidates; integrated connectivity map text begins (printed p. 18)

Bibliography pages: none. No page of PDF pp. 1 to 19 is bibliography.

## Uncertain

- The page numbers in the segment text header (printed page numbers) and the PDF page numbers differ by one. Page references in this note use PDF pages unless stated as printed.
- The text of p. 19 (printed p. 18) is cut mid-sentence; the continuation is on a later PDF page outside this segment.
- The gray-matter cutoff value, "approximately 0.56 mm", is printed as such and not derived here.
- Equation (7): the page image shows C~a-bar printed with a double bar. Transcribed as printed; the meaning of the double bar is not defined on these pages.
- Figure 3B and 3C bar heights are read from the figure, not printed numbers. The text says the spread is about 200 um for the main projections (Stepanyants et al.), but the figure bars read about 220 and 300 um; the raw and modified spread values are not printed in the text.
- Table 1 and Figure 2 data are not transcribed in full; the source table on pp. 6 to 8 is the authority.
- Equation-row check: the segment gate counts 45 parenthetical numbers at line ends in the text layer, against 11 equation rows. Of the 45, 35 are citation years at line ends (for example "Thomson et al. (2002)" in Table 1 and the text), 9 are the numbered labels (1) to (9), and one is "eq. (1)" in a sentence. The paper's segment pages print nine numbered equations and two unnumbered displays (p. 9), so the 11 rows are complete. No further rows are invented to meet the ratio.

## Segment check

Counted against the page images (200 dpi, PDF pp. 4, 5, 8, 9, 12, 14, 16, 18, 19). Equations: nine numbered, (1) to (9), and two unnumbered displays on p. 9. That is the 11 rows in the table, so none added. Parameter tables: Table 3 (p. 12) read in full. Table 4 (p. 19) read in full. Printed section headings on pp. 4, 5, 8 and 9 match the note. Figures: Figs. 2, 3 and 4 (pp. 14, 16, 18) read.

Checked, 29 items: equation rows (1) to (9) and both displays, every term, sign, index and summation range, 11 rows; Table 3 population sizes, k_ext, background rate, the full 9x8 C matrix, w, g, d_e, d_i and the neuron-model constants; Table 4 eight target specificity values; Fig. 2 panel layout and the solid, dashed and dotted curves in panel B; Fig. 3 panel B and C bar heights (raw about 220 um, modified about 295 um); Fig. 4 marker shapes and the four triangles.

Added: nothing. Table 1 (pp. 6 to 8, hit-rate data) and Table 2 (p. 11, schematic) were not transcribed. The note says so, and this check did not read them; a later segment check should decide whether Table 1 needs a full transcription.

Corrected: nothing. No row, value or figure description differed from the page image.
