# Roadmap for the cortical stack

This file holds the seventeen roadmap items of the [cortical stack README](README.md), section 9. The items are ranked, and their numbers are used by other documents. Keep the numbers stable.

## How to read this file

An item is one planned unit of work on the kit or on a circuit.

The capability of an item is what the stack can do after the item is done.

The dependencies of an item are the items or records that must exist first.

"None" means nothing is required first.

The falsifier of an item is the result that would show the item wrong. If a run gives the falsifier result, the item's claim fails.

The bead of an item is its id in the bd issue tracker. If the item has no bead, the entry says "No bead". That means no bead was found for the item.

The status line gives the state of the item from its bead, or from the commits named in the item.

A threshold is a pass or fail value that is set before a test. Costs are not estimated. No threshold has been measured for any item.

![Roadmap items as a dependency graph, grouped into records, kit parts and circuits, with falsifiers](figures/roadmap-graph.svg)

## Items

### Item 1

Run the C1 sweep. Take the layer 6 and layer 4 states that the LAMINART build reaches from a stated set of random starts. Set the LGN drive to zero. Compute the sign of η⁺x − f(S), with S = Σ W⁺m. The form is eq 18 ([:231](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L231)). Section 1.3 of the README gives the test.

Capability: decides whether the 6-to-4 pair is balanced (modulatory alone) or driving over the reachable states.

See [art-matching.md section 5](art-matching.md#5-what-a-two-area-stack-does-not-have-yet) for the missing inter-area reset and laminar vigilance.

Dependencies: none. A state-set record must exist before the run.

Falsifier: the sign of η⁺x − f(S) is positive on a substantial fraction of reachable states. Then the driving reading is valid, and [item 4](#item-4) is not needed.

Bead: lamina-ehg (P3, open).

Status: open, not started.

### Item 2

List store and recall at FP32, batch 1, on the current kit. The FP32 change landed in [823144f](https://github.com/Hellblazer/lamina/commit/823144fba75fa09c40b3c8c3d43a8d8e6b5fac17). It is recorded in [RDR-102](../../rdr/RDR-102-list-store-and-recall.md) with no K-record ([2f7457b](https://github.com/Hellblazer/lamina/commit/2f7457b293c113109bf180e8cd4b8221011f3da7)).

Capability: the first end-to-end assembled circuit on the kit with no batch change. It tests the stack on a working task.

Dependencies: none open.

Falsifier: the replay falls below 300 of 300 ([`docs/list-store-recall/run1`](../../list-store-recall/run1)). A drop of the 269 of 300 frozen-field recognition under FP32, beyond the measured envelope, is also a falsifier.

Bead: lamina-qio (P1, closed).

Status: done. The FP32 change is in commit 823144f. Run 3 is in commit cb3b372. Run 3 is identical to run 2, draw for draw.

### Item 3

Laminar resonance between list chunks and working memory (lamina-uii). Give each KG14 chunk habituative gates on its own bottom-up and top-down pathways. These are the gate-on-state form of cARTWORD eq 18 and 19, which ARTWORD uses for resonant transfer ([resonance note](../laminar/resonance.md#what-holds-list-chunk-competition-open)). Close the loop through the recall read-back of [item 2](#item-2). A chunk that resonates with working memory then stays active while the input fits. It is transferred when a later item favours a longer chunk.

Ownership: this item owns learning-time top-down in the modulatory ART-matching form ([art-matching.md](art-matching.md)), and the loop from layer 6 back to the chunk cells. RDR-102 (Key Discovery 13, critical assumption 9) refuted eq 3's non-modulatory term at full f1 during the store: the learned rows differ from the default rows by 2.7 to 3.5 times the largest tap and replay falls from 80 of 80 to 0 of 80 (seeds 11 to 18; the print's gate and replay from first-pass rows were not run). `ListStoreTest.theFieldDoesNotDependOnLayer6` fails when layer 6 reaches the field, and closing the loop reruns the bar. The bead's notes record the same ownership.

Capability: the laminar resonance that the direction asks for, on the circuit that stores and recalls lists.

Dependencies: [item 2](#item-2). A K-record for the per-chunk gate. The transfer probe's negative result is the baseline ([transfer probe](../../cartword/capability/README.md#transfer-probe-no-resonant-transfer-in-36-conditions): cARTWORD's print has no transfer route in 36 conditions).

Falsifier: with the gates in place, there is no transfer to the longer chunk under the probe's conditions. Or the recall threshold of [item 2](#item-2) drops beyond its measured envelope.

Bead: lamina-uii (P1, open).

Status: next, after the gate of RDR-102.

![Laminar resonance with per-chunk habituative gates, planned, beside the cARTWORD print as built](figures/resonance-transfer.svg)

### Item 4

Add a Modulatory list to Layer4, only if [item 1](#item-1) says the pair is balanced over the reachable states.

Capability: the 6-to-4 modulatory term in the role kernel.

See [art-matching.md section 5](art-matching.md#5-what-a-two-area-stack-does-not-have-yet) for the missing inter-area reset and laminar vigilance.

Dependencies: [item 1](#item-1). A K-record.

Falsifier: cARTWORD or LAMINART output changes beyond the bit-identity tests that the K rules require. Or the zero-drive sweep in [item 1](#item-1) shows a driving sign.

Bead: No bead.

Status: not tracked in bd.

### Item 5

Shared shunt step body with a precompute pass. Compute p and q in a pass over cur before the cell loop, for all terms that read only cur. That includes Layer6's Heaviside term ([Layer6.java:72](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L72)). The buffers are allocated at construction.

Capability: removes three copies of the step loop.

Dependencies: a K-record. A JMH threshold set from a measurement before the change.

Falsifier: cARTWORD and LIST PARSE step outputs change bit for bit. Or the JMH step cost rises above the prior step by more than the threshold.

Bead: No bead.

Status: not tracked in bd.

### Item 6

Choose the gate form for the match and dipole work. Gap 3 says that the dipole and the match need gate-on-activity. Chunk habituation ([GK11](https://doi.org/10.1121/1.3589258) eq 18, 19) is a gate-on-state. Record which form each one uses before [item 7](#item-7).

Capability: a decided gate design.

See [art-matching.md section 5](art-matching.md#5-what-a-two-area-stack-does-not-have-yet) for the missing inter-area reset and laminar vigilance.

Dependencies: none.

Falsifier: a gate-on-activity case that the Habituated form cannot express, shown by a run.

Bead: No bead.

Status: not tracked in bd.

### Item 7

Gated dipole with tonic arousal, as one kit pathway composition on Layer23 channels. Use the form that [item 6](#item-6) chooses.

Capability: opponent on and off channels for CogEM, MOTIVATOR, the shroud, TELOS gating and reset after arousal.

See [art-matching.md section 5](art-matching.md#5-what-a-two-area-stack-does-not-have-yet) for the missing inter-area reset and laminar vigilance.

Dependencies: [item 5](#item-5). A K-record.

Falsifier: the dipole does not reproduce the printed transmitter equilibrium. Or it does not reproduce the onset and offset of [Grossberg and Levine 1988](https://doi.org/10.7551/mitpress/4934.003.0011) eqs 4 to 17. The check uses printed constants.

Bead: No bead.

Status: not tracked in bd.

### Item 8

Gate-on-activity reset term that replaces MatchReset's hand loop ([MatchReset.java:246-266](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L246-L266)).

Capability: a kit reset term for ART search and the synchronous match ([`smart.md`](../laminar/circuits/smart.md)).

See [art-matching.md section 5](art-matching.md#5-what-a-two-area-stack-does-not-have-yet) for the missing inter-area reset and laminar vigilance.

Dependencies: [items 6](#item-6) and [7](#item-7). SearchLearner read in full.

Falsifier: the kit term does not reproduce the gate and decay sequence within a tolerance from the measured envelope. The test uses the existing learner tests (lamina-nao, lamina-kz3).

Bead: No bead.

Status: not tracked in bd.

### Item 9

Per-member weights (K4).

Capability: batch above 1 with learning.

Dependencies: a K-record and a JMH threshold.

Falsifier: a batch of different inputs does not match the same runs made singly (the batch rule in [CLAUDE.md](../../../CLAUDE.md)). Or the per-step cost exceeds the threshold.

Priority is low until a learning circuit needs batch above 1. No circuit is built to do so now.

Bead: No bead.

Status: not tracked in bd.

### Item 10

VITE and DIRECT as a kit motor part, driven by the layer 6 target input of LIST PARSE.

Capability: reaching and saccade release as reusable parts.

Dependencies: [item 5](#item-5) for the step body. The VITE equations of record (Bullock and Grossberg 1988, held as 1.12.363, eqs 2 to 9; [Grossberg 1988](https://doi.org/10.1016/0893-6080(88)90021-4) gives VITE only in prose, at its eqs 109 and 110) and the DIRECT forms (Bullock, Grossberg and Guenther; the held technical report 1.89.2 has a 1992 header, and the [1993 article](https://doi.org/10.1162/jocn.1993.5.4.408) year is not checked). [Grossberg and Pearson 2008](https://doi.org/10.1037/a0012618) eq 16.

Falsifier: the part does not reproduce the trajectory of the VITE equations of record (1.12.363, eqs 2 to 9) within a tolerance from the measured envelope. Or the LIST PARSE motor trace moves beyond that envelope.

Bead: No bead.

Status: not tracked in bd.

### Item 11

Spectral timing on the VITE GO path, after [item 10](#item-10).

Capability: interval-dependent gains.

Dependencies: [item 10](#item-10). The printed [Paine, Grossberg and Van Gemmert 2004](https://doi.org/10.1016/j.humov.2004.08.024) eq 2.

Falsifier: the timed gain does not reproduce the printed interval curve. Or it needs a calibration that the printed text does not give.

Bead: No bead.

Status: not tracked in bd.

### Item 12

Lattice filling-in as a batched pathway term with boundary gating (Gap 4 of the README).

Capability: filling-in on the kit, with batch.

Dependencies: [item 5](#item-5). The 1D shunt equilibrium and the 2D pairwise gate as oracles (method only, section 7 of the README).

Falsifier: the batched solver fails the closed-form 1D equilibrium A16. Or it fails the 2D pairwise gate test.

Bead: No bead.

Status: not tracked in bd.

### Item 13

Commitment law as InstarLaw with a commitment gain argument ([Commitment.java:149-179](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L149-L179)). Low value. Do it when [item 9](#item-9) or a circuit needs it.

Capability: the commitment law written as InstarLaw, with a commitment gain argument.

Dependencies: not stated in the original item.

Falsifier: the committed chunk sets on the existing 205-list run differ from the current output of Commitment.

Bead: No bead.

Status: not tracked in bd.

### Item 14

Records decisions, not builds. The decisions are the layer 5 role and the PULV mapping (section 1.2 of the README). The record also covers the feedback sign C3 (section 1.5 of the README).

Capability: not stated in the original item. The item makes decisions, not builds.

Dependencies: not stated in the original item.

Falsifier: none can be set until the role is named by a record.

Bead: No bead.

Status: not tracked in bd.

### Item 15

Lightness front end as kit layers (Gap 11 of the README). Defer this until a circuit needs lightness as layers. Resolve the beta_p question first (section 7 of the README).

Capability: not stated in the original item. The item is the move of lightness into kit layers.

Dependencies: the beta_p question.

Falsifier: the lightness output differs from the solver's output on the existing [docs/lightness](../../lightness/README.md) run, beyond the measured envelope.

Bead: No bead.

Status: deferred.

### Item 16

CogEM and MOTIVATOR. First, read the CogEM drive equations ([SOVEREIGN2](https://doi.org/10.3389/fncom.2019.00036); [Franklin and Grossberg 2016](https://doi.org/10.3758/s13415-016-0463-y)) and write a capability statement. Then build one circuit at a time, after [items 6](#item-6) and [10](#item-10). Each circuit has its own falsifier. GridPlaceMap comes after these; the ARTSCAN shroud is [item 17](#item-17).

Capability: not stated in the original item. The item covers CogEM and MOTIVATOR, one circuit at a time.

Dependencies: [items 6](#item-6) and [10](#item-10).

Falsifier: each circuit has its own falsifier.

Bead: No bead.

Status: not tracked in bd.

### Item 17

Attentional shroud on the filled-in surface, from the ARTSCAN family ([Fazl, Grossberg and Mingolla](https://doi.org/10.1016/j.cogpsych.2008.05.001); [dARTSCAN, Foley, Grossberg and Mingolla 2012](https://doi.org/10.1016/j.cogpsych.2012.02.001)). A shroud is spatial attention that takes the shape of one object's surface. It forms by resonance between the surface and a spatial attention map, holds while the eyes move over that object, and gates which view categories are learned. Build the surface-to-attention map and the shroud from the printed equations, on the surface that [docs/fillingin](../../fillingin/README.md) already produces. Leave the reset that moves the shroud to the next object for after [item 7](#item-7). The equations and stages are collected in [artscan-family.md](../laminar/circuits/artscan-family.md).

Capability: attention that covers one whole object and stops at its boundary, ready to gate object learning.

Dependencies: the filling-in surface (built). [Item 7](#item-7) for the reset.

Falsifier: on a display of two separate surfaces, the printed equations do not give one shroud that fills one surface and leaves the other unattended. Or the shroud spreads past the attended surface's boundary.

Bead: No bead.

Status: not started. The papers are indexed in T3; nothing is built.

## Renumbering note

Item numbers in the revision record of the README refer to the roadmap before laminar resonance was inserted. That insertion is lamina-uii, item 3. Items 3 to 15 of that roadmap are items 4 to 16 now. The record's own references are linked to the items that they describe.

## Ranked list in brief

1. C1 sweep (none).
2. List store and recall at FP32, batch 1, with a vector outstar K-record.
3. Laminar resonance through per-chunk habituative gates on KG14 with the recall read-back (lamina-uii).
4. Layer 4 modulatory term, only if item 1 is balanced.
5. Shared step body with precompute pass.
6. Gate-form decision.
7. Gated dipole.
8. Gate-on-activity reset term.
9. K4, when a learning circuit needs batch above 1.
10. VITE and DIRECT.
11. Spectral timing.
12. Batched lattice filling-in.
13. Commitment consolidation.
14. Records: layer 5 role, C3.
15. Lightness as layers, deferred.
16. CogEM read, then one circuit.
17. Attentional shroud on the filled-in surface.
