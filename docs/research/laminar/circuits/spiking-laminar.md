# Spiking laminar grouping ([Leveille, Versace and Grossberg 2010](https://doi.org/10.1007/s10827-009-0211-1); [Cao and Grossberg 2012](https://doi.org/10.1016/j.neunet.2011.10.010); Grossberg 2025 review)

Status: equations printed in T3 for [Leveille et al. 2010](https://doi.org/10.1007/s10827-009-0211-1) (about 20 numbered equations) and [Cao and Grossberg 2012](https://doi.org/10.1016/j.neunet.2011.10.010) (about 45); the 2025 review is not checked for a full printed set. lamina: not built. The rate models that lamina builds are the ones these papers convert.

## Papers

Leveille, J., Versace, M., and Grossberg, S. (2010). Running as fast as it can: How spiking dynamics form object groupings in the laminar circuits of visual cortex. Journal of Computational Neuroscience 28:323-346, doi [10.1007/s10827-009-0211-1](https://doi.org/10.1007/s10827-009-0211-1). The indexed copy (110 chunks, indexed 2026-12-11) is a technical report file named LevVerGroJOCN10TR.pdf; its text was not compared with the journal version.

Cao, Y., and Grossberg, S. (2012). Stereopsis and 3D surface perception by spiking neurons in laminar cortical circuits: A method for converting neural rate models into spiking models. Neural Networks, doi [10.1016/j.neunet.2011.10.010](https://doi.org/10.1016/j.neunet.2011.10.010). 97 chunks, indexed 2026-12-08.

Grossberg, S. (2025). Spiking neural models of neurons and networks for perception, learning, cognition, and navigation: A review. The indexed copy (file title "Grossberg 2025 Spiking neural networks review Brain Sciences"), 69 chunks, indexed 2026-10-26. The author line in the catalog is empty; the author and title come from the T3 text.

## Capability

[Leveille et al.](https://doi.org/10.1007/s10827-009-0211-1) build sLAMINART, a spiking version of the LAMINART model of V1 and V2 grouping. Its cells are Hodgkin-Huxley type, with several compartments in layer 2/3 bipole cells. The paper asks how spiking neurons, which fire in binary and irregularly timed spikes, can still produce collinear facilitation and analog sensitivity in perceptual grouping. Its reported results, in the T3 text, include: a single feedforward wave of layer 4 activity activates a layer 2/3 bipole cell for a real contour; phase-locked layer 4 activity transmitted through layer 2/3 bipoles helps synchronize activity along an illusory contour; long-range completion across a 5-hypercolumn gap; and a low-gamma peak in the layer 2/3 local field potential (Figure 12). The figures are images and are not indexed, so these are the captions and text, not the plots.

[Cao and Grossberg (2012)](https://doi.org/10.1016/j.neunet.2011.10.010) extend the spiking treatment to stereopsis and 3D surface perception, in V1 layers 4, 3B and 2/3 and V2 layers 4 and 2/3, with V4 receiving boundary and lightness signals. The title's method is a conversion procedure from rate neural models into spiking models. The T3 abstract says the model "describes how monocular and binocular oriented filtering interact with later stages of 3D boundary formation and surface filling-in", and that it "proposes how interactions between layers 4, 3B, and 2/3 in V1 and V2 contribute to stereopsis".

Grossberg (2025) reviews the history of rate and spiking models of the same circuits. Its abstract claims that all rate-based models whose cells obey the membrane equations of neurophysiology (the "shunting laws") can be converted into spiking models without loss of explanatory power, and often with gains. That is the paper's claim. The review gives no new simulation in the T3 text that was checked.

## Layer and pathway structure

[Leveille et al.](https://doi.org/10.1007/s10827-009-0211-1) (in their terms, from the T3 text and captions):

1. LGN to layer 4, two routes of bottom-up activation (text near the sLAMINART description).
2. Folded feedback from higher cortex, through layer 6, to layer 4 of V1, which the paper names "the modulatory 6 to 4 path" (Figure 2 caption). Layer 6 of the higher area sends its feedback to layer 1 of the lower area, where it is then routed to layer 6 and through the on-center off-surround to layer 4.
3. Layer 6 to LGN, top-down, with an on-center off-surround anatomy "similar to the 6 to 4 path" (Figure 2d caption).
4. Layer 4 to layer 2/3, one layer 4 pyramidal cell projecting to the dendrite of one layer 2/3 pyramidal cell, and layer 4 simple cells with opposite contrast polarities competing before their rectified outputs converge on layer 2/3 complex cells (Figure 2c caption and text).
5. Layer 2/3 bipole cells, with horizontal long-range connections, which the text describes as in layer 2/3 of V1 and V2 with longer range in V2.
6. Layer 4 cells "single somatic compartment governed by Hodgkin-Huxley dynamics"; layer 2/3 pyramidal cells with a dendritic compartment that receives excitatory synapses while inhibition acts on the soma.
7. Layers 4 to 2/3 in one area project to layers 4 to 2/3 in the next area (Figure 2e, from the 2001 LAMINART model).

[Cao and Grossberg (2012)](https://doi.org/10.1016/j.neunet.2011.10.010), in their terms: layer 4 to layer 3B (binocular cells); layer 2/3 bipole boundary grouping in V2; V2 layer 4 receives monocular boundaries along each depth plane's line of sight; V2 layer 4 inputs flow into V2 layer 2/3; and V2 layer 2/3 feeds V4 with boundary signals, while V4 receives lightness signals from the LGN via V1 blobs and V2 thin stripes.

Grossberg (2025) describes the same layer structure in review form. Its layer-level content was not read in full.

## Equations

[Leveille et al. (2010)](https://doi.org/10.1007/s10827-009-0211-1): printed. The T3 text has 26 equation tags, numbered 1 to 20, with some numbers repeated across multi-line displays. Equation 1 is the membrane equation of the Hodgkin-Huxley type, C_m dV/dt = minus the sum of ionic currents I_k. The other equations were not read in this pass, and the T3 text was not checked for garbling in each one.

[Cao and Grossberg (2012)](https://doi.org/10.1016/j.neunet.2011.10.010): printed. The T3 text has tags 1 to 45 (some repeated), with about 50 display lines. The abstract says the model covers monocular and binocular filtering, 3D boundary formation and surface filling-in; the equations for each were not read in this pass.

Grossberg (2025): the review's equations are mostly inline (about 58 inline math markers and 4 display lines in the T3 text). A complete printed set was not confirmed.

## Parameters

[Leveille et al.](https://doi.org/10.1007/s10827-009-0211-1) give Hodgkin-Huxley parameters in a figure caption (Figure 13 in the appendix: the parameters "allow model neurons to lose stability through a supercritical Andronov-Hopf bifurcation with increasing current input strength"). The parameter values are in tables and captions in the T3 text, and they were not extracted for this file.

[Cao and Grossberg (2012)](https://doi.org/10.1016/j.neunet.2011.10.010) and Grossberg (2025) give parameter values in tables and text. Not extracted.

## Authors' code

No code is linked from these papers in the T3 text. The [corpus-gaps note](../sources.md#corpus-gaps-still-open) records that the lab software page is not archived on the Wayback Machine and that no model source was found on it. Not checked further.

## lamina status and records

Not built. `src/main/java` has no spiking classes. The only match for "spik" is a line in [`cortical/fillingin/package-info.java`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/package-info.java#L18) (line 18), which names the spiking form of the depth structure as something the package does not build. [`docs/fillingin/README.md`](../../../fillingin/README.md) (line 227) refers to the 2012 spiking version of the filling-in stage. The lamina rate kit is 32-bit floating point with shunting cell terms (`cortical/kernel`, `cortical/layer`), so a spiking form would need a new cell model.

The RDRs use "Spike" as a name for a kind of experiment (for example [RDR-093](../../../rdr/RDR-093-laminar-cortical-module.md), [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) and [RDR-101](../../../rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md) method labels). None of them builds or tests a spiking neuron. The word in those records is not evidence for or against the spiking papers.

## Open questions

Whether lamina needs a spiking form at all. Its records test rate circuits against printed rate equations. [Cao and Grossberg (2012)](https://doi.org/10.1016/j.neunet.2011.10.010) claim the conversion is lossless, which would make the spiking form a second implementation of the same circuits, not a new result. The claim is the paper's and has not been tested in lamina.

Whether the synchrony result of [Leveille et al.](https://doi.org/10.1007/s10827-009-0211-1) (phase-locked layer 4 activity through layer 2/3 bipoles along an illusory contour) can be measured in a rate model. The paper's result depends on spiking timing, so a rate model cannot reproduce it directly.

The 2025 review's full equation set and its coverage of layer 6 and layer 5 were not checked.
