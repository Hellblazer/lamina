# Segment 2 of 3: PDF pages 20 to 38

## Scope

Pages: PDF 20 to 38, which print page numbers 19 to 37, of Potjans & Diesmann, "The Cell-Type Specific Cortical Microcircuit: Relating Structure and Activity in a Full-Scale Spiking Network Model". PDF page N prints page N-1. Headings as printed, with their PDF pages:

- Figure 5 (PDF 20). The Figure 5 caption opens this segment; the body text before it is in segment 1.
- External inputs (PDF 21), Spontaneous layer-specific activity (PDF 21 to 24)
- Comparison to in vivo activity (PDF 24), Stability of the network activity (PDF 24)
- Role of i-specific projections for the stability of the AI state (PDF 27)
- Propagation of transient thalamic inputs (PDF 28), Amplitude and timing of cell-type specific responses (PDF 28), Interplay of excitation and inhibition in the propagation of inputs (PDF 28)
- Role of i-specific feedback connections for the propagation of inputs (PDF 30)
- Discussion (PDF 30), Modeling approach (PDF 30), Integrated connectivity map (PDF 31), Model parametrization (PDF 31)
- Cell-type specific activity (PDF 32), Relation of structure and activity (PDF 33), Conclusion (PDF 33)
- Acknowledgements (PDF 34)
- References (PDF 35 to 38). Pages 35 to 38 are the reference list, confirmed on the images: author-year entries and no body text. The list continues on PDF 39, which is in segment 3.

This part is the results and discussion. It shows the spontaneous activity of the layered network built from the integrated connectivity map (Figs. 5 and 6), tests whether the network enters the asynchronous irregular state of balanced random networks and how that depends on the i-specific feedback projections (Figs. 7 to 9), reports the response to a 10 ms thalamic pulse and how it spreads through the layers (Figs. 10 and 11), and then reads the cell-type firing rates off the input structure (Fig. 12).

## Content by section

PDF 20, Figure 5. The connection probability of the integrated map (top panel), the scaling factors between the integrated excitatory-to-excitatory map and the Lefort et al. (2009) map (centre), and the target specificity of each connection (bottom). Within-layer connections have target specificity -0.02 +/- 0.17 and non-specific inter-layer connections 0.33 +/- 0.08. This is a plot of the compiled data, not a simulation.

External inputs (PDF 21). The model has about 217 million excitatory and 82 million inhibitory synapses. The inhibitory count agrees with Beaulieu & Colonnier (1985), 64 +/- 21 million. The excitatory count is lower than their 339 +/- 43 million, which the authors attribute to excitatory synapses that originate outside the network. The ratio of local to all synapses is 0.74, close to Binzegger et al. (2004), though the authors point to Stepanyants et al. (2009). External input per neuron is lowest in L2/3, intermediate in L4 and L5, and highest in L6. White-matter inputs dominate that pattern. Gray-matter long-range inputs land mostly on L2/3 and least on L6. The authors allow that some synapses counted as external may be a local pathway not yet measured.

Spontaneous layer-specific activity (PDF 21 to 24). The spontaneous state is the asynchronous irregular state of mono-layered balanced random networks (Amit & Brunel, 1997; Brunel, 2000a). Figure 7A to D gives per-layer rates. L2/3e and L6e fire at or below about 1 Hz. L4e fires near 4 Hz and L5e above 7 Hz. Inhibitory rates exceed excitatory rates in every layer. Single-unit ISI coefficients of variation average above 0.8. Synchrony, measured as the variance of the spike-count histogram divided by its mean, is highest in L5e and lowest in L6. The authors cite Golomb (2007) and their supplementary Fig. 20 for membrane-potential synchrony. Replacing the Poisson background with a DC current (supplementary Fig. 17), or with layer-independent Poisson input (supplementary Fig. 18), gives similar results. Figure 7E to H shows population rate histograms over 100 random draws of external input. L2/3e and L6e stay low, and L5e has the highest rate and the largest spread. The authors state that in 85% of the simulations L2/3e and L6e fire below L4e while L5e is highest, and that inhibitory rate exceeds excitatory rate in 83% of cases.

Comparison to in vivo activity (PDF 24). Table 5 sets the model against awake recordings. The L2/3e rate agrees with the sub-1 Hz data across species. The L6e rate is similar to data that are sparse. Rat S1 L4e and L5e rates are lower than the model. Rat A1 and the rabbit cortico-tectal cells also show L5 as the most active layer, and the rabbit values are slightly higher. The authors cite Swadlow (1988, 1989, 1991, 1994) and Sakata & Harris (2009) for inhibition being typically more active than excitation. Neighbouring neurons with the same statistics can differ widely in rate, which the authors tie to binomial convergence and cite as experimentally observed with Swadlow (1988), Heimel et al. (2005) and de Kock & Sakmann (2009).

Stability of the network activity (PDF 24). The authors take the balanced random network result as the reference: the asynchronous irregular state is stable when relative inhibitory strength is above 4 and background rate is high enough (Brunel, 2000a). Figure 8 maps the layered network. It also needs enough external input and strong inhibition. Raising the background mainly raises L4e. Raising relative inhibition mainly lowers L5e. The rate order (smallest in L2/3 and L6, largest in L5) holds except at large inhibition combined with large background.

Role of i-specific projections for the stability of the AI state (PDF 27). The authors alter the target specificity of four candidate projections: L2/3e to L4, L2/3e to L6, L5e to L2/3 and L6e to L4 (rows 1 to 4 of Table 4, which is outside this segment). Each parameter set gets a new connectivity map that keeps the experimental data. Figure 9A shows rates and synchrony growing exponentially, then superexponentially, as specificity moves toward random and then toward the other inter-layer level, and saturating above about 0.2. Synchrony rises before rate. Two L6e points at T = 0.2 and 0.25 stay in the low-rate state. To check that the effect is not only an overall rise in excitation, the authors add control networks that raise E to I and lower E to E. Figure 9B shows that a large enough asymmetry of excitatory strengths offsets the excess excitation, but the layer order of rates is partly inverted. Figure 9C shows that a stable low-rate state under relative inhibition only appears above 15, and the order is again partly inverted. The conclusion is that a layered model matched to the balanced network needs the i-specific feedback connections to show asynchronous irregular firing.

Propagation of transient thalamic inputs (PDF 28). A 15 Hz step lasting 10 ms, delivered to the network, produces a stereotyped spread through the layers, consistent across 100 network and input instances (Fig. 10A, B). L2/3e, L4e and L5e each emit a similar extra spike count, and L6e responds sparsely. Only a minority of all neurons are activated, but in L5e a large fraction is (Fig. 10E). The dynamical gain of the input layers L4 and L6 is much lower than that of L5, and especially L2/3 (Fig. 10F). Latency, defined as the maximum of the excitatory spike-count histogram, is shortest in L4, then L6 and L5, and last in L2/3. The early onset of L5, roughly together with L2/3, departs from the classical L4 to L2/3 to L5 loop (Gilbert, 1983) and agrees with Sakata & Harris (2009); the authors also compare Mitzdorf (1985). Deactivation runs in the order L4, then L2/3 and L6, then L5.

Interplay of excitation and inhibition in the propagation of inputs (PDF 28 to 29). Inhibitory populations follow the excitatory response at first, then show two peaks in L2/3, L4 and L6. The authors explain the sequence through the i-specific projections. Activation of L2/3 recruits L4 interneurons, which stop L4 excitation. Activation of L2/3 prolongs L5 excitation. Early L5 activity sharpens L2/3 by driving L2/3 interneurons. L6e to L4i sharpens L4. The weak L2/3 to L6 i-specific connection limits the ramp-up in L6.

Role of i-specific feedback connections for the propagation of inputs (PDF 30). A control network without i-specific feedback (candidate target specificity +0.4 with an excitatory asymmetry of 0.095, Fig. 10C, D) gives a steeper early rise in L2/3e and L4e and a weaker one in L5e. After that the response is much stronger, lasts beyond the input, and oscillates through reciprocal activation of the layers. The same effect appears, smaller, for a control with candidate specificity +0.2.

Discussion, Modeling approach (PDF 30). The model extends balanced random network models (Amit & Brunel, 1997; Brunel, 2000a; van Vreeswijk & Sompolinsky, 1996, 1998) to several layers with realistic connection probabilities. It uses one excitatory and one inhibitory population per layer, which the authors call the minimal laminar extension and the minimal set of cell types seen in experiments. Haeusler et al. (2009) use the same approach; Traub et al. (2005) and Izhikevich & Edelman (2008) use more detailed cell-type classifications. Finer data from Mercer et al. (2005) and West et al. (2006) were combined to match the coarse model resolution.

Integrated connectivity map (PDF 31). The neuron density follows cat area 17 and the synapse density follows Beaulieu & Colonnier (1985). The main difference from data-based maps is the target-specific structure, which the authors say removes the bias from undersampling inhibitory cells in electrophysiology and from Peters' rule in anatomy. The map keeps the recurrence (Douglas & Martin, 1991) and the L4 to L2/3 to L5 to L6 to L4 loop (Gilbert, 1983), and is largely consistent with the C2 barrel excitatory map of Lefort et al. (2009). Feedback projections from L2/3e to L4 and from L5e to L2/3 target mainly interneurons. Thomson et al. (2002) and Thomson & Morris (2002) proposed this without testing it. The L6e to L4 choice rests on McGuire et al. (1984). Ahmed et al. (1994) give an alternative reading in which many of those synapses land on excitatory cells. The authors also raise an untested hypothesis that L6e cortico-thalamic cells target L5 interneurons.

Model parametrization (PDF 31 to 32). Only cell-type specific structural quantities are set by data: neuron numbers, external input numbers and connection probabilities. Neuronal parameters, synaptic strengths and delays are the same for all cell types, following Bremaud et al. (2007) and Lefort et al. (2009). The one exception is a larger L4e to L2/3e synaptic strength, which barely changes spontaneous activity (supplementary Fig. 19) but is needed for L4 to L2/3 transmission. The reason given is a mismatch with Feldmeyer et al. (2006). The authors cite Yoshimura et al. (2005), Sarid et al. (2007) and Fares & Stepanyants (2009) as possible routes to more specificity.

Cell-type specific activity (PDF 32). The integrated map plus balanced-network parametrization gives asynchronous irregular activity with no tuning, and the state holds across external inputs, synaptic strengths and delays. Predicted rates match awake data (Table 5), including the low L2/3 and L6 rates that mono-layer models rarely hold (Sussillo et al., 2007). The authors say the rate ordering depends on the i-specific feedback. They attribute the inconsistency among earlier models to incomplete connectivity maps. Figure 11, a schematic of the propagation, is said to support a temporal code (Thomson & Morris, 2002; compare Miller, 1996).

Relation of structure and activity (PDF 33). Figure 12 gives the first-order (direct) and second-order (indirect) excitatory and inhibitory inputs to each excitatory type. L2/3e integrates excitation from L2/3e and L4e and inhibition from every layer, which explains its low rate. L6e interacts mostly with the recurrent L6 network, and its other inputs pass through L5e. L4e is dominated by within-layer connectivity, and i-specific inputs from L2/3 and L6 shape its timing. L5 has few neurons and few recurrent inputs, the most first-order inputs, and no i-specific projections, so its rate range is wide. Through i-specific feedback, L5 also controls L2/3. Inhibitory cells receive mostly excitatory inter-layer input (supplementary Fig. 15), so their rates are high.

Conclusion (PDF 33 to 34). The authors say the connectivity structure shapes the cell-type activity and defines layer roles, and that the framework can be refined as data arrive. They predict distinct interneuron activity and call for experiments on target specificity. Acknowledgements (PDF 34) list the Helmholtz Alliance on Systems Biology, EU grants 15879 (FACETS) and 269921 (BrainScaleS), DIP F1.2, BMBF grant 01GQ0420 and the MEXT Next-Generation Supercomputer Project.

## Architecture and mechanisms

Eight populations: one excitatory (e) and one inhibitory (i) population in each of L2/3, L4, L5 and L6 (Discussion, PDF 30). The feed-forward loop runs L4 to L2/3 to L5 to L6 and back to L4 (PDF 21, 31). The candidate i-specific feedback projections are L2/3e to L4i, L2/3e to L6i, L5e to L2/3i and L6e to L4i (PDF 27, 31; Fig. 11 on PDF 32, Fig. 12 on PDF 33). Connections carry first-order (direct, thick arrows) and second-order (indirect, thin arrows) excitation and inhibition (Fig. 12). Thalamic input enters the input layers L4 and L6 (PDF 28). Mechanisms, PDF 28 to 30: (a) L2/3 activity recruits L4 interneurons to stop L4 excitation; (b) L2/3 to L5 prolongs L5 activity; (c) early L5 sharpens L2/3 through L2/3 interneurons; (d) L6e to L4i sharpens L4; (e) weak L2/3 to L6 i-specific input limits the L6 ramp-up. Mechanism of instability: removing i-specific feedback, or matching target specificity to random connectivity, raises synchrony and then rate (PDF 27). Stabilising mechanism: an asymmetry of excitatory strengths, E to I stronger than E to E (PDF 27). Background input is Poissonian in the reference model, with DC and layer-independent variants (PDF 24).

## Equations

No numbered equations appear on pages 20 to 38. One unnumbered definition is printed, in the Fig. 9 caption on PDF 27. Each row gives the label as printed, what it defines, the equation as printed, the variables and the PDF page.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| none numbered; Fig. 9 caption, unnumbered | Asymmetry of excitatory synaptic strengths, the control parameter of Fig. 9B and 9C | (w_ie - w_ee) / (w_ie + w_ee), with fixed mean excitatory strength | w_ie: E to I strength; w_ee: E to E strength | 27 |

The text also contains the inline values 0.74, 4, 15, 0.095 and the mean/SD pairs listed under Parameters, but none of them is an equation.

## Parameters

Every constant with a value on these pages. Units are as printed.

| Symbol or name | Value | Units | PDF page | Used in |
|---|---|---|---|---|
| Excitatory synapses, total | about 217 million | count | 21 | external and local synapse count |
| Inhibitory synapses, total | about 82 million | count | 21 | external and local synapse count |
| Beaulieu & Colonnier inhibitory synapses | 64 +/- 21 million | count | 21 | comparison |
| Beaulieu & Colonnier excitatory synapses | 339 +/- 43 million | count | 21 | comparison |
| Local over all synapses | 0.74 | ratio | 21 | comparison with Binzegger et al. |
| Within-layer target specificity | -0.02 +/- 0.17 | dimensionless | 20 (Fig. 5 caption) | Fig. 5 |
| Non-specific inter-layer target specificity | 0.33 +/- 0.08 | dimensionless | 20 (Fig. 5 caption); 27 (Fig. 9 caption) | Fig. 5, Fig. 9 |
| Spike-train duration, firing rate and CV statistics | 60 s (B, C), 5 s (D), 1000 trains per population | s, count | 23 (Fig. 7 caption) | Fig. 7B to D |
| Synchrony bin width | 3 | ms | 23 (Fig. 7 caption) | Fig. 7D |
| Random external input draws | 100 trials | count | 23 (Fig. 7 caption) | Fig. 7E to H |
| Single-unit CV of ISI | greater than 0.8 | dimensionless | 21 (text, mean) | spontaneous activity |
| Reference background rate | 8 | Hz | 26 (Fig. 8 caption) | fixed-background sweep, Fig. 8C |
| Reference relative inhibitory strength | 4 | dimensionless | 26 (Fig. 8 caption) | Fig. 8A |
| AIness criteria | firing rate below 30 Hz; irregularity between 0.7 and 1.2; synchrony below 8; 5 s per simulation | Hz, dimensionless, s | 26 (Fig. 8 caption) | Fig. 8B |
| Relative inhibitory strength needed for stable AI in the control | greater than 15 | dimensionless | 28 (text) | Fig. 9C |
| Control target specificity | +0.4 (Fig. 9B and 10C); +0.2 (text) | dimensionless | 27, 29, 30 | control networks |
| Reference candidate target specificity | -0.4 | dimensionless | 27 (Fig. 9B caption) | Fig. 9B and 9C stars |
| Excitatory asymmetry of the control | 0.095 | dimensionless | 29 (Fig. 10 caption) | Fig. 10C, D |
| Target specificity at which L6e is in the low-rate state | 0.2 and 0.25 (outliers) | dimensionless | 27 (text) | Fig. 9A |
| Thalamic input step | 15 Hz above baseline for 10 ms | Hz, ms | 29 (Fig. 10 caption) | Fig. 10 |
| Mean thalamic delay | 1.5 | ms | 29 (Fig. 10 caption) | arrival of thalamic spikes |
| Spike-count bin width, response | 0.5 | ms | 29 (Fig. 10 caption) | Fig. 10B, D |
| Instantiations of network and input | 100 | count | 28, 29 | Fig. 10B, D |
| Recorded neurons, Fig. 10B | L3e 500, L3i 141, L4e 529, L4i 132, L5e 117, L5i 25, L6e 347, L6i 71 | count | 29 (Fig. 10 caption) | Fig. 10B |

Table 5 (PDF 25), transcribed in full. Firing rates in Hz. Numerical columns are layer-resolved mean rates from awake in vivo recordings and from the model.

| Species | Area | L2/3e | L4e | L5e | L6e | Data source |
|---|---|---|---|---|---|---|
| Mouse | S1 | 0.61 | - | - | - | Crochet & Petersen (2006); Poulet & Petersen (2008) |
| Rat | V1 | 0.44 | - | - | - | Greenberg et al. (2008) |
| Rat | M1 | 0.36 | - | - | - | Lee et al. (2006) |
| Rat | S1 | 0.3 | 1.4 | 2-3 | 0.5 | de Kock & Sakmann (2009) |
| Rat | A1 | <1 | - | 3-4 | - | Sakata & Harris (2009) |
| Rabbit | 4 areas | <1 | - | 4-7 | <1 | Swadlow (1988, 1989, 1991, 1994) |
| Squirrel | V1 | 0.19 | 0.35 | 1.7 | 0.74 | Heimel et al. (2005), medians |
| Model | reference | 0.86 | 4.45 | 7.59 | 1.09 | Fig. 7B |
| Model | random | 1.11 +/- 0.8 | 4.8 +/- 1.1 | 11 +/- 6.1 | 0.56 +/- 0.9 | Fig. 7E-H |

The Table 5 caption says the rabbit areas are V1, S1, S2 and M1, that L5 there means cortico-tectal cells partly located in L4, and that the model row for "random" gives mean +/- SD across varying external inputs.

## Figures and tables

- Figure 5, PDF 20: connection probability, scaling factor to Lefort et al. (2009), and target specificity of the integrated map. Data.
- Figure 6, PDF 22: cell-type specific convergence (A) and divergence (B) by block; grey lines give a balanced random network with the same neuron and synapse totals. Data.
- Figure 7, PDF 23: spontaneous activity. A raster (400 ms, 1862 trains shown), rate boxplots, irregularity, synchrony, and random-input rate histograms. Simulation.
- Table 5, PDF 25: experimental and model firing rates by layer. Data plus simulation.
- Figure 8, PDF 26: rates and AIness as functions of background rate and relative inhibitory strength. Simulation.
- Figure 9, PDF 27: target specificity sweep (A), asymmetry control (B), relative inhibition control (C). Simulation.
- Figure 10, PDF 29: response to a transient thalamic input, raster, spike counts, activated fraction and dynamical gain, for the reference and for a control without i-specific projections. Simulation.
- Figure 11, PDF 32: sketch of the propagation of activity. Schematic.
- Figure 12, PDF 33: first- and second-order input pathways for L2/3e, L4e, L5e and L6e. Schematic.

## Simulations

1. Spontaneous activity with DC input instead of Poisson background, and with layer-independent Poisson input (supplementary Figs. 17 and 18). Reported: the same activity features (PDF 24).
2. Random draws of external input counts, 100 trials (Fig. 7E to H). Reported: L2/3e and L6e fire below L4e, and L5e is highest, in 85% of draws; inhibitory above excitatory in 83% (PDF 24).
3. Background rate and relative inhibitory strength sweep, 5 s per simulation (Fig. 8). Reported: AIness across the plane; rate order preserved except at large inhibition with large background (PDF 26).
4. Target specificity sweep of the four candidate projections, with each map recompiled to keep the data (Fig. 9A). Reported: rate and synchrony rise, saturate above 0.2; L6e outliers at 0.2 and 0.25 (PDF 27).
5. Asymmetry-of-excitation control, with the target specificity at +0.4 and the reference at -0.4 (Fig. 9B). Reported: asymmetry above a threshold offsets excess excitation, rate order partly inverted (PDF 27).
6. Relative inhibition control (Fig. 9C). Reported: stable low-rate state only above 15, rate order partly inverted (PDF 28).
7. Transient thalamic step, 15 Hz for 10 ms, 100 instances, with the reference network (Fig. 10A, B, E, F). Reported: latencies L4, L6, L5, L2/3; L5 has the largest activated fraction; input layers have low gain (PDF 28 to 29).
8. Control without i-specific projections, target specificity +0.4 and asymmetry 0.095 (Fig. 10C, D), and a further control at +0.2 (text, PDF 30). Reported: steeper early rise in L2/3e and L4e, weaker in L5e, then stronger reverberating and oscillatory activity lasting past the input.

## Claims, predictions, limits

The authors claim the layered model reproduces the asynchronous irregular state with no tuning, and the cell-type rates in Table 5 (PDF 24, 32). They claim the i-specific feedback projections are needed for that state (PDF 28), and that the propagation of a thalamic input is set by the interplay of excitation and inhibition rather than by within-layer recurrent inhibition alone (PDF 28 to 30). They predict distinct interneuron activity patterns and call for target-specificity measurements (PDF 34).

Limits stated on these pages: the data mix laboratories, areas and species (PDF 31). The L6e to L4 projection rests on sparse electron microscopy and is contested by Ahmed et al. (1994) (PDF 31). The L4e to L2/3e strength is an exception to the cell-type independent parameters, motivated by a mismatch with Feldmeyer et al. (2006), and the authors say it may need more specificity or experiments (PDF 32). The L4i to L2/3 projection shows large discrepancies between maps (PDF 32). The authors say morphology was not required to reproduce the findings discussed, and that more complex neuronal dynamics may show where spatially extended models are needed (PDF 31 to 32). Some L6e behaviour departs from the others at target specificities 0.2 and 0.25 (PDF 27). Rat S1 and rabbit values disagree with the model in the direction noted (PDF 24).

## Relations

The text builds on the balanced random network models of Amit & Brunel (1997), Brunel (2000a), and van Vreeswijk & Sompolinsky (1996, 1998) (PDF 30). It extends the multi-layer models of Haeusler et al. (2009), and contrasts itself with the detailed cell-type models of Traub et al. (2005) and Izhikevich & Edelman (2008) (PDF 30). It uses the connectivity data of Binzegger et al. (2004), Beaulieu & Colonnier (1985), Thomson et al. (2002), Thomson & Morris (2002), McGuire et al. (1984), Feldmeyer et al. (2006), and Lefort et al. (2009), and it compares its excitatory submap with Lefort et al. (2009) (PDF 31). It adopts the feed-forward loop of Gilbert (1983) and the recurrence of Douglas & Martin (1991) (PDF 31). It contrasts its low L2/3 and L6 rates with mono-layer models, which hardly show stable activity at those levels (Sussillo et al., 2007) (PDF 32). It notes that Ahmed et al. (1994) read the L6e to L4 data differently (PDF 31). It departs from the classical L4 to L2/3 to L5 timing (Gilbert, 1983) and agrees with Sakata & Harris (2009) instead (PDF 28). Data cited for comparison include Crochet & Petersen (2006), Poulet & Petersen (2008), Greenberg et al. (2008), Lee et al. (2006), de Kock & Sakmann (2009), Swadlow (1988 to 1994), Heimel et al. (2005), Golomb (2007), Mitzdorf (1985) and Miller (1996). Other citations on these pages are Bremaud et al. (2007), Yoshimura et al. (2005), Sarid et al. (2007), Fares & Stepanyants (2009), Stepanyants et al. (2009), Douglas et al. (1989), Nelson (2002), Groh et al. (2010), Song et al. (2005), Kampa et al. (2006), Mercer et al. (2005), West et al. (2006), and Thomson (2010).

## Forward and backward references

Table 3 (cited on PDF 21 and in the Fig. 5 caption on PDF 20) gives the external input counts and the cell-type connection probabilities. It is not on these pages. In full_text it is the "Parameter specification" table at line 183, inside the Materials and Methods section that starts at line 34. Table 4, the amendment candidates for target specificity (its upper four rows are the i-specific projections varied in Fig. 9, cited on PDF 27), is not on these pages either. In full_text it is at line 272, in the results before Figure 5. The compiled connectivity algorithm is described in Materials and Methods (cited on PDF 31). Supplementary Figs. 14, 15 and 17 to 20 are cited on PDF 21 to 33 and are not in this segment. Later parts depend on this segment for the i-specific feedback result (Figs. 9 and 10), the L5 onset and propagation pattern, and the cell-type rate ordering (Table 5).

## Uncertain

The segment gate counts six line-end labels in the text layer as equation labels, against one equation row in the Equations table. Those six lines are not equations. They are the data-source citations in the Table 5 rows for Crochet & Petersen (2006), Greenberg et al. (2008), Lee et al. (2006), de Kock & Sakmann (2009), Sakata & Harris (2009) and Heimel et al. (2005), on PDF 25. The pages carry no numbered equations, and the only unnumbered formula is the asymmetry definition in the Fig. 9 caption. Rows were not added to reach the gate's count, because that would mean inventing equations the paper does not print.

Reading the figures, the Fig. 7 raster and the Fig. 10 raster are too small to count individual spikes, so no spike counts are taken from them beyond what the captions and text state. The Fig. 8 contour values are read by eye from the AIness colour bar and are not tabulated.

## Page log

page_view: PDF p. 20 — Figure 5 and its caption; no body text on this page beyond the figure.
page_view: PDF p. 21 — body text: convergence and divergence, External inputs, start of Spontaneous layer-specific activity; no figure.
page_view: PDF p. 22 — Figure 6, convergence and divergence histograms by layer and connection type, with caption.
page_view: PDF p. 23 — Figure 7, raster and statistics of spontaneous activity, with caption.
page_view: PDF p. 24 — body text on Fig. 7 results, Comparison to in vivo activity, and Stability of the network activity; no figure.
page_view: PDF p. 25 — Table 5, rates by species, area and layer, with caption (rotated page).
page_view: PDF p. 26 — Figure 8, background-rate and inhibition sweep with AIness contours, with caption.
page_view: PDF p. 27 — Figure 9 (target specificity, asymmetry and inhibition controls) with caption, and text on the i-specific projections.
page_view: PDF p. 28 — body text: end of i-specific summary, Propagation of transient thalamic inputs, Amplitude and timing, start of Interplay; no figure.
page_view: PDF p. 29 — Figure 10 (thalamic response) with caption and recorded neuron counts.
page_view: PDF p. 30 — body text: Role of i-specific feedback connections, Discussion, Modeling approach; no figure.
page_view: PDF p. 31 — body text: Integrated connectivity map, Model parametrization; no figure.
page_view: PDF p. 32 — Figure 11, schematic of propagating activity, with caption; body text on Cell-type specific activity.
page_view: PDF p. 33 — Figure 12, schematic of input pathways per cell type, with caption; body text on Relation of structure and activity and Conclusion.
page_view: PDF p. 34 — end of Conclusion and Acknowledgements; no figure.
page_view: PDF p. 35 — bibliography, references Ahmed to Briggs.
page_view: PDF p. 36 — bibliography, references Brunel to Eppler.
page_view: PDF p. 37 — bibliography, references Fares to Haeusler.
page_view: PDF p. 38 — bibliography, references Heimel to Lefort; list continues on PDF 39 (segment 3).

## Segment check

Counted on the page images of PDF 25, 26, 27 and 29, and against the text layer for the rest of the segment. Numbered equations on PDF 20 to 38: none. Unnumbered formulas: one, the asymmetry definition in the Fig. 9 caption (PDF 27). Parameter tables: Table 5 (PDF 25). Figures: 5 to 12 on PDF 20, 22, 23, 26, 27, 29, 32 and 33. Printed section headings: all on the list above.

Added: nothing. The equation, Table 5, and figure rows already covered what is printed on these pages.

Corrected: nothing. Checked against the page images (about 25 items): the asymmetry formula (w_ie - w_ee)/(w_ie + w_ee) with its fixed-mean condition; all eight Table 5 rows, including the rabbit "4-7" and "<1" entries, the squirrel medians, and the model reference and random rows; the 0.095 asymmetry, 1.5 ms mean delay, 0.5 ms bin width, 15 Hz step for 10 ms, and the 100 instantiations; the Fig. 8 reference set (8 Hz, relative inhibition 4) and the AIness criteria (below 30 Hz, irregularity 0.7 to 1.2, synchrony below 8, 5 s); the Fig. 9 description (exponential then superexponential rise, saturation above 0.2, stars at -0.4, dashed and shaded range 0.33 +/- 0.08); and the Fig. 10 description and recorded neuron counts.

Not image-checked: PDF 20 to 24, 28, 30 to 38. Their rows rest on the text layer, which the segment text supplies.
