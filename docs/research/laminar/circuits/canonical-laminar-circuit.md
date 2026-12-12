# Canonical laminar neocortical circuit (Grossberg 2021)

Status: not a source of equations (the T3 text has no display or numbered equations). lamina: not built as a circuit; three of the layer roles exist and the layer 5 role does not.

## Papers and tumblers

Grossberg, S. (2021). A canonical laminar neocortical circuit whose bottom-up, horizontal, and top-down pathways control attention, learning, and prediction. Frontiers in Systems Neuroscience, doi [10.3389/fnsys.2021.650263](https://doi.org/10.3389/fnsys.2021.650263). 21 pages, 103 chunks, indexed 2026-10-26 in knowledge__art-papers__voyage-context-3__v1. The T3 text is complete for the body and references; figures are images and are not indexed (Figure 5, the macrocircuit, and Figure 6, the top-down on-center off-surround network, cannot be read from T3).

The paper is a review and synthesis. It states no new model. Its circuit is the one that the 3D LAMINART, LIST PARSE and cARTWORD papers instantiate with specializations, and it says so in its Section 1 and Section 4.5.

## Capability

The paper argues that one laminar design, with layers 6, 4, 2/3 and 5 in each cortical area, carries four processes that [Grossberg (1999)](https://doi.org/10.1163/156856899x00102) had listed for all laminar cortex: bottom-up adaptive filtering, horizontal grouping of features into boundaries, top-down matching of learned expectations against inputs (the ART Matching Rule), and developmental and learning processes that stabilize the other three (Section 1). The paper claims that the combination of bottom-up driving input and top-down modulatory input produces a self-stabilizing network that does not catastrophically forget, that fuses preattentive and attentive processing in the layer 6 to layer 4 circuit, and that solves the noise-saturation dilemma (Section 4.5). These are claims in the paper's own framing, supported by reference to earlier published simulations and not by new simulations here.

The paper also argues against a predictive-coding reading of the same anatomy. Section 3.8 says that top-down signals in Bayesian predictive-coding models produce only suppression, while the on-center in the ART circuit is modulatory. It cites [Bastos et al. (2012, p. 698)](https://doi.org/10.1016/j.neuron.2012.10.038) for the predictive-coding position. See [canonical-microcircuit-bastos.md](canonical-microcircuit-bastos.md).

## Layer and pathway structure

The layer names and pathway names below follow the paper's text. Where the paper gives a pathway in two places that disagree, both are listed.

The layers the paper names are layer 1 (which receives apical dendrites), layer 2/3 (written 2/3A in the 3D sections), layer 3B, layer 4 (the input layer), layer 5 and layer 6 (Section 5.2 and Figure 12). Layer 3B lies between layers 4 and 2/3 in V1 and holds binocular cells (Section 5.2).

Layer roles, in the paper's terms:

- Layer 6 receives bottom-up LGN input and top-down attentional input from layer 6 of the next higher area (V2 to V1). It sends a modulatory on-center off-surround network to layer 4 ("folded feedback", Section 4.3). It also sends a top-down on-center off-surround projection to the LGN (Section 4.3, citing [Sillito et al. 1994](https://doi.org/10.1038/369479a0) and [Dubin and Cleland 1977](https://doi.org/10.1152/jn.1977.40.2.410)).
- Layer 5 relays top-down signals. The paper says that a top-down signal from layer 6 of V2 reaches layer 5 of V1 through apical dendrites in layer 1, and that the layer 5 cell then activates layer 6 of V1 (Section 3.1 and Section 4.3). In the 3D circuit (Section 5.1 to 5.3), layer 5 also carries feedback from layer 2/3A upward and sends horizontal axons to layer 6 cells.
- Layer 4 is driven directly by the LGN and is modulated, not driven, by layer 6. Section 4.4 says that the direct LGN input to layer 4 "can, by itself, drive layer 4 cells to fire at suprathreshold values", and that the layer 6 to layer 4 path "can only modulate the activities of cells in layer 4".
- Layer 3B holds binocular disparity-selective cells, fed by layer 4 (Section 5.2).
- Layer 2/3 (2/3A in the 3D sections) holds bipole cells with long-range horizontal connections; those in V2 reach farther than those in V1 (Figure 5 caption and Section 2). Bipole cells receive bottom-up input from layer 4 (Section 2, the three firing conditions).

Pathways, bottom-up:

1. LGN to layer 4, excitatory, drives suprathreshold layer 4 activity (Section 4.4).
2. LGN to layer 6, excitatory, modulates layer 4 through pathway 8 (Section 4.4). The paper gives the reason as keeping the dynamic range of layer 4 analog.
3. Layer 4 to layer 2/3, bottom-up input to the bipole cell body (Section 2). The 2021 text does not give this as a named pathway and does not describe the next area's input in these terms.
4. Layer 4 to layer 3B, inward horizontal, binocular (Section 5.3 summary).
5. Layer 2/3 to layer 2/3, long-range horizontal, bipole grouping, within an area (Figure 5 caption; Section 4.3).

Pathways, horizontal and feedback within an area:

6. Layer 2/3 (2/3A) to layer 6, excitatory topographic signals (Section 4.3, "V1 horizontal groupings form in layer 2/3 and send excitatory topographic signals to layer 6"). Section 5.2 gives the same link through layer 5 in the 3D circuit (layer 2/3A to layer 5, then horizontal axons from layer 5 to layer 6). The paper does not reconcile the two.
7. Layer 5 to layer 6, outward horizontal, which the paper says "close[s] the feedback loops" that select 3D groupings (Section 5.3 summary). Section 5.4 says these contacts are selectively formed during development.
8. Layer 6 to layer 4, modulatory on-center off-surround (Section 4.3, Figures 6 and 7). The on-center excitation is cancelled to the level of modulation by inhibition of about the same size, and the off-surround inhibits nearby layer 4 cells.
9. Layer 4 to layer 3B, then layer 3B to layer 2/3A. Together with 6 and 8, the paper calls this a feedback loop "2/3A-to-6-to-4-to-3B-to-2/3A" (Section 5.3).

Pathways, top-down and to the thalamus:

10. Layer 6 of V2 to layer 6 of V1, where V1 horizontal groupings meet top-down attention (Section 4.3).
11. Layer 6 of V2 to layer 1 of V1 (apical dendrites) to layer 5 of V1, then to layer 6 of V1, then to layer 4 of V1 by pathway 8. The paper calls the whole route "folded feedback" (Section 4.3).
12. Layer 6 to LGN, top-down on-center off-surround (Section 4.3). The paper says top-down priming "by itself, cannot fully activate LGN cells" and that matched bottom-up input is needed.

Mapping to the lamina layer roles (from the record of the code, not from a test): lamina's `Layer6` role is driven bottom-up and top-down with modulatory terms inside excitation and off-surrounds ([`layer/Layer6.java`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java)). [`Layer4`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java) has on-center drives and an off-surround and is documented as having "no modulatory term: layer 4 is driven, not primed". [`Layer23`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer23.java) has drives, self-excitation, inhibition against a floor and a time scale. There is no layer 5 role, no layer 3B role and no pathway class for pathways 10 to 12.

## Equations

The T3 text of this paper has no display equations and no numbered equations (the search for `$$` and tagged equations returned none). The paper describes the circuit in words and refers to figures for the wiring. The equations for these pathways come from the papers that the 2021 paper summarizes: the layer 6 to layer 4 path is written in the LAMINART papers ([Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070); the T3 text of the 2000 and 2001 technical reports is indexed) and in cARTWORD ([Grossberg and Kazerounian 2011](https://doi.org/10.1121/1.3589258)).

The printed form of the layer 6 to layer 4 term is a point of record. [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md), Gap 5 (line 79), says that Fig 4's caption calls this path modulatory, while eq 17 of the LAMINART equations writes it as a driving term, (1 - y)(C + eta+ x), with no gate on the target. lamina builds the printed driving term. The 2021 paper calls the same path modulatory (Section 4.3, citing [Hupé et al. 1998](https://doi.org/10.1038/29537) and [Bullier et al. 1996](https://doi.org/10.1016/s0928-4257(97)81426-x)). Those readings are not reconciled in the records; RDR-095 holds the question open and bead lamina-ehg holds the decision. The [matching study](../../../laminart/matching/README.md) measured the driving circuit and found the prime alone modulatory at the output.

## Parameters

The paper gives no parameter values. Parameter values for the circuit come from the source papers and from lamina's records ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) for LAMINART and [RDR-094](../../../rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) and [RDR-102](../../../rdr/RDR-102-list-store-and-recall.md) for LIST PARSE), not from this paper.

## Authors' code

No code is linked from this paper. The corpus-fill note ([corpus-fill note](../sources.md#corpus-gaps-still-open)) records that the lab software page is not archived and that no model source was found for this circuit. The local mirror holds the TELOS and [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007) code only, per the [survey](../README.md). Not checked further.

## lamina status and records

Not built as a circuit. The layer roles above are partly built: [`Layer6`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java), [`Layer4`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java) and [`Layer23`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer23.java) (src/main/java/com/hellblazer/lamina/cortical/layer/), and the LAMINART circuit uses them in V1 and V2 through `EquilibriumLayer` ([`laminart/LaminartCircuit.java`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L262-L279), method `layers`, lines 262 to 279: layer4m, layer23z, layer23s, layer6, layer4y). The layer 4 drives in LAMINART include the layer 6 feedback as a `WeightedSum` from [`LaminartFrontEnd.feedback`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartFrontEnd.java#L256) (line 256). Whether that sum is modulatory in the paper's sense was not checked against the equations.

[RDR-093](../../../rdr/RDR-093-laminar-cortical-module.md) (line 28) says the layers "sometimes" include layers 5 and 1. The code has no layer 5 role. [RDR-093](../../../rdr/RDR-093-laminar-cortical-module.md) also cites [Grossberg (2021)](https://doi.org/10.3389/fnsys.2021.650263) as naming cARTWORD the language instance of the circuit (line 156). That claim is in the paper: Section 6 and Figure 13 describe cARTWORD as using LIST PARSE.

Corrections to the survey ([sources.md](../sources.md#corrections-to-the-survey)): the survey says the paper "states the claim that the same circuit covers predictive coding". The paper does not claim that. Section 3.8 contrasts the ART circuit with predictive-coding models, and says ART is a predictive-coding model in a different sense. The survey's note that [Bastos et al. (2012)](https://doi.org/10.1016/j.neuron.2012.10.038) and [Douglas and Martin (2004)](https://doi.org/10.1146/annurev.neuro.27.070203.144152) are missing from T3 is out of date: both are now indexed (both indexed 2026-12-12).

## Open questions

Whether pathway 6 (layer 2/3 to layer 6, direct) or pathway 6 as routed through layer 5 is the right wiring. The paper gives both and the lamina record does not settle it.

Whether the layer 6 to layer 4 path is driving (the printed LAMINART equation, [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) Gap 5) or modulatory (the 2021 text). lamina's `Layer4` role has no modulatory slot, which RDR-095 records as a decision not yet taken.

Whether a layer 5 role is needed for the 3D and apical feedback pathways (pathways 7, 10 and 11). The paper uses them for the 3D circuit and the top-down route; lamina does not build them.

The figures (Figure 5, the macrocircuit, and Figure 9, the consensus network) are not indexed as text, so the paper's own wiring diagrams cannot be checked from T3.
