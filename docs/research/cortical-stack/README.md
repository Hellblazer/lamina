# Lamina's modular cortical stack

This revision applies three critiques (sources, code, direction) to the draft synthesis. Each change and each rejected point is listed in section 10. The committed map in `docs/research/laminar/` remains the start point; this document extends it.

## 0. Evidence and tags

Every claim carries one tag.

- Printed: the cited paper or printed equation says it.
- Measured: a run, benchmark or post-mortem record says it.
- Inferred: a reading of code or text, including code that was read but not run.

Citations: T3 chunks by 8-hex prefix (full ids not recovered); lamina paths relative to `src/main/java/com/hellblazer/lamina/cortical/` unless stated; RDR numbers; T1 ids; T2 keys; bead ids. Nothing was run for this revision. No file, T2 entry or T3 entry was changed.

Known gaps. The full texts of Bastos et al. 2012 (85dad269, 2e1c8f02, 7d1a78d1) and Douglas and Martin 2004 (ba67d311, 6ae8b182) were not read, so their layer claims are unchecked. Figures are not indexed. No table of constants exists across the 2001 to 2007 LAMINART and 3D papers (`3d-laminart.md:56`). SMART's Table 3 was not recovered (`smart.md:53`). RDR-093 and RDR-101 were read through headings, grep hits and post-mortems. The CogEM drive equations (f764e731, 9d6f4633, 58075004) were not read. The committed synthesis has no rows for VITE/AVITE/DIRECT, CogEM/MOTIVATOR, spectral timing, GridPlaceMap or the ART/ARTMAP family.

## 1. The canonical laminar module as a parameterised unit

![The canonical laminar module with fixed pathways and per-instance parameters](figures/canonical-module.svg)

### 1.1 Fixed across the corpus

Layer 4 is driven by LGN input; the 2021 text says direct LGN input "can, by itself, drive layer 4 cells" (printed; `canonical-laminar-circuit.md` Section 4.4). The chunk that carries this wording was not recovered by search in this pass, so the quote itself is not confirmed (Printed, source text not re-checked). Layer 2/3 is a bipole grouping stage with long-range collinear excitation and short-range disynaptic inhibition (printed; a779c8cb, 98886637, c0c03aca). Top-down attention is modulatory (printed; 2021 Section 3.8, 123dfd28; be6dab74, 2003). Top-down expectation must match bottom-up input for resonance, and the top-down match is an on-centre off-surround modulatory term (printed; 54db660c, 3f2cb1d4). Bottom-up input must match before it fires LGN cells above threshold while top-down is active; top-down alone only primes (printed; 5af065d1, 1999). Shunting cell dynamics appear in every model with a layer role (inferred; checked against `layer-roles.md`, not term by term across papers).

### 1.2 Layers and their printed roles

Layer 4 is the working-memory layer X in LIST PARSE and cARTWORD (`layer-roles.md`).

Layer 6 has four printed inputs: LGN input as a modulator (pathway 2), top-down attention from layer 6 of the higher area (pathway 10), an on-centre off-surround to layer 4 (pathway 8), and a top-down projection to LGN (pathway 12) (printed; `canonical-laminar-circuit.md`). Layer 6 is also working-memory layer Y in LIST PARSE, with the outstar read-back (`circuits/list-parse.md`, eq 3). In SMART, layer 6I contrast-normalises layer 4 and layer 6II carries the top-down match signal (printed; `smart.md:27`; 39709609).

Layer 2/3 feeds layer 6 directly (pathway 6). In cARTWORD and LIST PARSE it is the list-chunk masking field (printed plus lamina use). V2's horizontal reach is longer than V1's (printed; 52cc3961; 2021 Figure 5 caption).

Layer 5 has at least four printed roles across models, and the draft's count of three was short by one:

1. Relays folded feedback from apical dendrites in layer 1 to layer 6 (2021 text, pathway 11; 3e169ee2, 4c8fed08).
2. Carries horizontal signals to layer 6 that close the 3D grouping loop (46883760, 45331aa2).
3. In SMART, layer 5 of V1 drives the PULV and is matched against layer 6II of V2 (39709609); layer 5 cells burst during mismatch (1ba5a6e5).
4. In LIST PARSE, layer 5 interneurons relay from layer 2/3 to layer 6 and are omitted from the simulations (`circuits/list-parse.md`, appendix A.5; printed).

These are probably different cell roles under one name (inferred). They should not be mapped to one kit role. The kit has no layer 5 (Gap 13).

Layer 3B is binocular: layer 4 to 3B to 2/3A (46883760; 2021 Section 5.3). The 3D LAMINART places boundaries in 3B and 2/3A, displaced from the monocular inputs to layers 6 and 4 (printed; a8680919). The loop 2/3A to 6 to 4 to 3B to 2/3A is said to select winning 3D groupings (printed; 46883760).

Layer 1 is the apical landing zone for V2 feedback (printed; 3e169ee2, 4c8fed08). No indexed model gives it a cell model, so it is a route only.

### 1.3 The layer 6 to layer 4 term (contradiction C1)

![The layer 6 to layer 4 term C1: two readings and the sign test](figures/c1-contradiction.svg)

The printed form of the layer 4 equation in Grossberg and Raizada 2000 (9246d85a; bbd51336) is

(1/δ) dy/dt = −y + (1 − y)(C + η⁺x) − (y + 1) Σ W⁺m

Printed. Here x is layer 6 on-centre input and m the top-down layer 6 signal, summed through W⁺. The off-surround enters as (y + 1) times a weighted sum, not as a separate additive term. The draft's form "(1 − y)(C + ηx) with no gate on the target" was wrong and is corrected here.

The readings in the literature disagree. The 2021 text (Sections 4.3 and 4.4) and the LAMINART Figure 4 caption call the 6-to-4 path modulatory. The 2021 text also says the on-centre is cancelled to modulatory level by an off-surround of about the same size (pathway 8). Grossberg and Williamson 2001 is said to say the on-centre is inhibited down into being modulatory (attribution not confirmed: the matching sentence in this pass is in Grossberg and Raizada 2000, b92793cb, not in 7833ad2e). The chapter in 08685a34 and 74ff24c9 asks whether the indirect 6-to-4 pathway can fully activate layer 4 and keep it analog, and answers yes (printed).

The test. Set C = 0 and take the steady-state algebra of the printed form. Solving the equilibrium gives

y(1 + η⁺x + S) = η⁺x − S, where S = Σ W⁺m.

Derived from the printed form. The sign of the net 6-to-4 input is therefore the sign of η⁺x − S, not the sign of either term alone. The modulatory reading (layer 4 stays at zero without LGN drive) holds on states where η⁺x ≤ S. The driving reading holds where η⁺x > S. Because x and m are state variables, the test is a sweep, not a single point. The state set must be stated in advance: the layer 6 and layer 4 states the LAMINART build reaches from random starts, with the start protocol recorded (design rule 8; RDR-096, 36 of 41 converged starts off rest, measured).

Code site. In `laminart/LaminartCircuit.java`, the layer 4 populations are EquilibriumLayer instances (layers(), :276-277). Layer 4y carries a Hill term on its W⁺ sum (`ar.wPlusM()`), which is the off-surround; its on-centre drive is passed in as yDrives. The on-centre construction was not read in this pass (open). Layer6 in the LAMINART build is an EquilibriumLayer with no surround (:276). So the LAMINART build uses EquilibriumLayer, not Layer4 or Layer6 role kernels, for the 6-to-4 pair (read; the code critic's reading holds on this point). The C1 test therefore runs against EquilibriumLayer's equilibrium, not Layer4.java:33. Layer4 itself has no Modulatory slot (`Layer4.java:33`; `Layer6.java:36`, 72), which matters only if the modulatory reading is built into the role kernel.

### 1.4 Layer 2/3 to layer 6 wiring (C2)

The 2021 paper gives a direct route (Section 4.3, pathway 6) and a route through layer 5 (Section 5.2). No reconciliation was found (printed on both sides).

### 1.5 Feedback sign (C3)

Predictive coding (Bastos 2012, 85dad269; Clark, 1ad8373e) sends prediction errors forward to granular and supragranular layers and predictions back. The 2021 paper (123dfd28) says top-down ART circuits fit the data and that predictive coding with explaining-away does not. Rao and Ballard (1999, cited in d507a68a) has top-down matches causing suppression. The sides disagree on the sign of feedback (printed on both sides; the Bastos side not read in full). LAMINART builds the ART side.

### 1.6 Other contradictions

C5, LIST PARSE gain. Appendix A.3 gives b = .7 and Table 3 gives b = .2 for serial recall. Table 3 is flagged suspect (`circuits/list-parse.md:64`). lamina uses .7 (`circuits/list-parse.md:91`). RDR-102 line 76 reports that with .2 the read-back replays 44 of 80 (measured).

C6, cARTWORD noise. The text specifies per-step random noise with no time step (`cartword.md:84`). The figures look like symmetric runs (`cartword.md:103`; 960fc9ad, d98a3bfd) (printed; the paper disagrees with itself). The RDR-093 post-mortem (`docs/rdr/post-mortem/093-laminar-cortical-module.md:50-52`, correction 2026-12-12) records that the deterministic one-fifth-per-feature noise passes only on exact symmetry: a relative bias of 1e-6 takes restoration at reading A from 50 of 50 to 43 of 50 (measured). Under the paper's random noise at reading A, Fig 6 restores the word on 11 of 20 seeds and Fig 7 on 8 of 20 (measured). The failures are the complements, 9 of 20 and 12 of 20. The same record notes that item 3 is perceived in Fig 7 on 12 of 20 seeds although only noise drives it (measured). The winner flip at a 1e-5 to 1e-4 relative excess is in `docs/cartword/capability/README.md:13` (measured).

## 1.7 Parameters that vary by module instance

Layer set. Layer 5 is present in 2021 and SMART and absent in LIST PARSE and the kit. Layer 3B is present only in the binocular 3D LAMINART. Layer 1 is a route only.

6-to-4 term. Driving (LAMINART eq 17 as built) or modulatory (2021 text). The sign of η⁺x − S decides which (C1).

Horizontal reach of layer 2/3. Short in V1, long in V2 (printed; 52cc3961).

Orientation count K. 2 in the LAMINART build, 12 in the deferred RDR-101 build (inferred from RDR-101 status; an engineering choice, not a theory parameter).

Depth planes D and binocular flag. Used only in 3D LAMINART. The number of planes per simulation is not printed (`3d-laminart.md:62`).

Chunk inhibition form. Divisive g with half-saturation .2 (cARTWORD eq 20; KG14 eq 6), or f1 with half-point 1e-6 (LIST PARSE eq 4).

Chunk self-excitation. 30 |J| in KG14 (D = 30); .001 J with f1 in LIST PARSE (eq 5); f2 in cARTWORD (eq 17).

Thresholds and gains. cARTWORD gamma_L .2, gamma_I .5, gamma_Y .5, gamma_F .65 (`cartword.md:77`). LIST PARSE b .7 or .2 (C5). KG14 A = .5, B = 3, D = 30 (`kg14.md:63`).

Learning. Instar W in LIST PARSE (eq 6) and KG14 (eq 12). Outstar M in LIST PARSE (eq 8). cARTWORD weights fixed (W16 = .15, W26 = .10, W36 = .05; `cartword.md:49`).

Reset. None in cARTWORD. Supervised R_j in KG14 learning (eq 11). Nonspecific burst in SMART (spiking).

Habituation. cARTWORD eq 18 and 19 with eps .01, lambda .1, mu 3. The paper states one role for these gates, preventing perseveration (printed; T1 30777f67, claim 13). GK11 runs no case in which a gate reverses a chunk choice (printed, as a reading of GK11's simulations). No lamina measurement shows the role. KG14 Z_i (eq 7).

Time scale. Resonance 100 to 200 ms (printed; GM00 Figure 11A). Chunks are slower than items (printed; GBC97, delta less than alpha).

Cell model. Rate-coded in the kit. Spiking in SMART and in the spiking LAMINART (`spiking-laminar.md`; the kit has no spiking classes).

Noise. Deterministic in the kit. Per-step random in cARTWORD's text (C6). Initial weights random only in KG14.

Gap for this table. No cross-paper constants table exists. The layer-6 to layer-4 weights are not given as one set.

## 2. The stack's architecture

![The kit as layers, with the gaps marked](figures/kit-layers.svg)

### 2.1 Kit layers (read from code; inferred unless noted)

Kernels (`cortical/kernel/Kernels.java`). shuntRate at :29-31 is Grossberg and Kazerounian 2011 eq 3 as the code cites it (printed, per the code's citation). It is used by the integrated layers (`layer/Layer4.java:67`, `Layer6.java:78`, `Layer23.java:67`) and by non-kit loops in listparse and lightness. shuntEquilibrium at :38-40 is the zero of shuntRate (K55). habituativeRate at :46-48 has no caller checked; habituated gates go through `pathway/GateSet`.

Pathway terms (`cortical/pathway/`). Term.java is a sealed interface whose permits are Linear, Gated, Rectified, Hill, GatedHill, HillOfGated, HillTimesGate and Product (K56, unrectified). TermSet.java:25-80 flattens each kind into primitive arrays at construction, so there is no per-cell dispatch (:79-80, :215-309). Source.java reads from a (buffer, offset) pair. Surround.java:14-48 computes inhibition as coef times (total minus own). WeightedSum.java and SparseRows.java (K50) keep zero-tap skipping that is bit-identical to dense sums (SparseRows.java:10-16). Rows.java:15-27 shares the weight array with the description so learning writes reach the kernel (K60). Habituated.java:7 gives the update formula; :12 is the record (cited in section 4). Habituated and GateSet.java:13-41 update gates inside the layer's cell loop. RateGate.java:12-31 scales the whole rate by bias and slope (K5). Modulatory.java:8 is coef times H(x) times source (eq 13, p. 454); only Layer6 takes it (Layer6.java:72). Masking is sealed over Dense, Factored and Softmax variants.

Learning laws. InstarLaw.java:39-135 is dW = alpha[d x (1 − W) − h W (total − x)], gated by a Hill of the target (KG14 eq 12), with a Kahan-compensated add (Precision.java:5-14). OutstarLaw.java:22 is the weight-matrix form. LearningLaw.java:8 is the interface, stepped by AreaPair between phases.

### 2.2 Layer roles (read from code)

Layer4.java:33-75 has drives, one OffSurround term and no Modulatory slot. Layer23.java:31-75 has drives and an inhibition list, no surround. Layer6.java:36-86 has drives, a Modulatory term (:72), surround lists and gates. EquilibriumLayer.java:35-77 is the closed form (K55), with no gates, asserting decay > 0 at :36.

The three integrated step loops (Layer4 from :59, Layer23 from :56, Layer6 from :66) share one body: read x, form p and q, compute rate = g times shuntRate over scale, RateCheck, Euler write, gate update. They differ in how p and q are formed. Layer6's modulatory term reads Kernels.heaviside(x) of the cell's own current state (Layer6.java:72). That is a function of the current buffer only, so it can be computed before the loop in a separate pass over cur. The step loops do not call TermSet.fill (a grep of `layer/*.java` for `.fill(` finds no caller). Each step evaluates drives.eval and surround.eval per cell, inside the loop. A shared body with precomputed p and q therefore needs an added precompute pass with buffers allocated at construction (inferred). Its cost is not measured.

### 2.3 Module interface and joins

CorticalModule.java:24-225 holds a state slab laid out [variable][cell][batch], batch innermost, with ping-pong cur and next (:58-60), a scratch buffer, and a table of five buffers (:31). phaseA() (:121) reads current state only. phaseB(dt) (:138) writes next. phaseAPrime (:183) recomputes for K57. swap() (:201). The javadoc (:21-22) says nothing allocates after construction; the kit reader found none on the step paths (read).

Projection.java:12-28 is a record of Term[] and gates, with no step. AreaPair.java:1-179 holds two modules and takes one simultaneous Euler step by the staged order in StagePlan.java:1-228 (K57). AlgebraicChain.java was not read.

Interareal routes. LAMINART joins V1 and V2 through a Projection (LaminartCircuit.java:251) inside a CorticalModule pair (:237-279). The kit has Projection terms for the printed feedforward and feedback routes; whether all printed routes are present was not checked.

Thalamic loops. The printed circuit has layer 6 to LGN (pathway 12) and the PULV driven by layer 5 in SMART (printed). The kit has no LGN or PULV part (inferred from absence in cortical/). The LAMINART front end stands in for LGN: `LaminartFrontEnd.lgn` is defined at `laminart/LaminartFrontEnd.java:249` and called at `laminart/LaminartCircuit.java:222-223` (read).

Basal ganglia loops. TELOS and lisTELOS use opponent on-off channels and transmitter-gated dipoles (listelos eqs 33-48, printed per the beyond reader's reading of T3 snippets). The kit has no part for these (inferred; grep for dipole in cortical/ is empty). TELOS constants do not reconcile (T1 synthesis item 5).

### 2.4 Learning as parts

Learning runs as LearningLaw instances stepped by AreaPair (K60, RDR-099). AreaPair refuses a law on a staged pair (AreaPair.java:72-74; K57). It refuses a law at batch above 1 (AreaPair.java:76-78), because per-member weights (K4) are not built (K60; measured by refusal). A pair with no law runs at any batch (read; the constructor checks only that lower and upper batch match, :64-65). The Kahan pair is used for precision. Measured cost: +643 ns per 13.4 microsecond step at 205 chunks (+4.8%, RDR-099). RDR-099 also found that Rows cloned SparseRows.value, so a learning write never reached the kernel; this was fixed and is covered by SumPassSharesWeightsTest (measured).

Three learning paths sit outside the laws. ListStore.java:167 holds `double[] m`, and :179 writes m[i] += dt·a2·(y − m[i]) in a hand loop (read; double precision in a hot loop). ListRecall updates the cue and Y states in float (ListRecall.java:120 `c[at] += dt * cue * (1f − c[at])` is float; :151 writes Y in float). Its double arithmetic is the f1 array (`double[][] f1`, :112) and the td accumulator (:147-150), which is cast to float at the Y write (read). Commitment.java:19-45 implements the instar-shaped commitment law with gain A (:30) and exact exponential relaxation at :172, outside InstarLaw (inferred from javadoc).

### 2.5 Search as parts

The match package (cortical/match/) holds Commitment (commitment k_J and the weight law), MatchReset (chunk gate and reset, :246-266), SearchLearner (279 lines, not read in full), IdentityTags and WmEligibility (not read). MatchReset cites Boardman et al. 1997 for eqs 13 and 14; the paper is dated 1999 in the lamina record (open as lamina-cna). ART search is not laminar in the printed ART papers; placing it on the cortical mapping is inferred.

## 3. Composition map

![Composition map of target circuits against kit parts](figures/composition-map.svg)

Built laminar circuits.

cARTWORD (CartwordCircuit.java:102-171): Layer6, Layer4 and Layer23 for F, E, CI and Y, X, CL; two CorticalModules; a Projection; an AreaPair. Full kit use. Lacks nothing structural; the reset is not a kit term; learning is off (weights fixed).

LIST PARSE, kit circuit (ListParseKitCircuit.java:120-177): Layer4 X, Layer6 Y, Layer23 C, a Projection, InstarLaw and OutstarLaw through AreaPair (:168, :172-177). Full kit use. Lacks the layer 5 relay (omitted in the printed model too, `circuits/list-parse.md:26`).

LIST PARSE motor (ListParseMotorCircuit.java:93-125, step :145): Layer6 wrappers in two CorticalModules. The motor field and plan selection (MotorPlanField.java:127, PlanSelectionField.java:75) call Kernels.shuntRate in their own loops, with no Layer or CorticalModule. Lacks a named VITE or DIRECT part.

LIST PARSE rank (ListParseRankCircuit.java:87-104): Layer6 with Shunt e = 0 (additive form), transients via Total. RankMap.java:98 is its own loop.

KG14 masking field (Kg14Circuit.java:154-196): Layer4 X, Layer6 Y, Layer23 C, two CorticalModules, masking from Kg14Selection, InstarLaw for eq 12 (:190-194). Kit use is complete for the circuit. Learning and selection logic sit outside it.

LAMINART (LaminartCircuit.java:237-279): CorticalModule for V1 and V2, a Projection (:251), EquilibriumLayer for the eq 15, 18, 22 and 23 populations (:276-277), and the LGN front end (:222-223). Kit use is complete for the circuit. Five levers are off print in the core5-cg4 build (W+ 0.5254, complex-cell gain 4, lambda 0.9897, V1 T+ 0.7801, Gamma 0.2582), recorded as departures (RDR-095/096).

Built non-laminar or partly kit circuits.

Lightness front end (`docs/lightness/README.md:32`; lightness/*): kernels only, with its own HorizontalCellNetwork.java solver (423 lines, loops at :79-106). No CorticalModule, Layer, Projection or WeightedSum (inferred from reading). Two of the eight scoreboard circuits sit outside the stack (records).

Filling-in (fillingin/SurfaceFillIn.java:47-226): no kit use. The file has no imports; the constructor takes only a BoundaryGate (:47), so there is no batch dimension. Its own matrix-free conjugate gradient runs on a gated Laplacian (:96-107 backward Euler, :110-116 forward Euler, :147-150 stencil). BoundaryGate.java:34-59 is fed by LaminartBoundary and LightnessBoundary.

List store and recall (ListStore.java, ListRecall.java; RDR-102 draft): no kit change claimed. It composes KG14's field, extended to lists of 5, with LIST PARSE's read-back and motor side. Evidence: 300 of 300 on one draw (`docs/list-store-recall/run1`, measured) and frozen-field recognition of 269 of 300 (measured). The draft is not accepted. Hand loops in double precision (section 2.4).

Unbuilt non-laminar circuits, with the parts they need (beyond reader, from T3 snippets; equations not read in full unless noted).

CogEM and MOTIVATOR (drive, emotion, dopamine): needs a gated dipole, an arousal source and a modulatory projection. Printed: dopamine baseline S2 as a time average of dopamine cell activity (89f40636 eq 28); D1 and D2 with (1/3) dD/dt = −D + 20N (6ac74d68 eqs 32 and 33); LTM decay in a dopamine dip (245ae978, section 4.5.2). The CogEM drive equations were not read.

VITE, AVITE and DIRECT (reaching, handwriting, saccade release): needs a difference vector, a GO signal and a target input. Printed: VITE dV/dt = alpha(−V + T − P) (476cd0f0, eq 109); the difference vector D and GO signal G in 4b6b8175 and 43bb2bff; DIRECT TR in 6e1e93dc, a3a672f2, 170dc440. The target input in LIST PARSE is 23716e87 eq 16. Lamina has VITE-shaped trajectory stages in the motor files but no named VITE part (inferred).

Spectral timing: needs a spectral component bank and a habituative transmitter per channel. Printed: g_i = gamma((t − (i−1)dt)²)(B − (t − (i−1)dt)²·⁹), dt = .06 (c1fd30fe eq 2, AVITEWRITE); per-channel habituation at different rates (8b098952; 5ff2ef3d, 35b3f142). Lamina has none.

ART search, match and reset (ART1, ARTMAP, Fuzzy ARTMAP, ART-EMAP, FasArt, ART 3): needs the match and reset term and a vigilance parameter. Printed: Fuzzy ARTMAP reset (1e375b0b, 54a09776 eq 34); ART-EMAP vigilance eq 7 and eq 12 (dafb994f, 86ae7a7c); ART 3 reinforcement reset at rho = .9 (96b875d1); FasArt T_J and RESET with A_T = .5, B_T = 1, A_R = 5, B_R = 1 (374f20fd). Lamina's match package is the cortical counterpart (inferred).

ARTSCAN attention shroud: needs a gated dipole and the attention modulatory term. Printed: (1/2000) dQ/dt = −.01Q + 400[O − .5]⁺ y^o − (.1 + Q)(R_WHAT + R_WHER) (ecd950a8 eq 41).

GridPlaceMap (Pilly and Grossberg 2012, 2013): place output P_k and lateral inhibition beta (acc94494, d8bcb954). The 2013 code in the mirror is MATLAB without a licence, read for method. Not laminar.

TELOS and lisTELOS: needs opponent channels, transmitter-gated dipoles and a gating stage. Already in `circuits/telos.md` and `circuits/listelos.md`. Lamina has no build.

Not checked by any reader: auditory-streaming-speech, 3d-laminart, artscan-family and store, beyond the notes above.

## 4. Non-laminar parts and where they attach

![Non-laminar parts and their attachments to a laminar module](figures/nonlaminar-attachments.svg)

Gated dipole with tonic arousal (highest-ranked non-laminar part by unlocks). Printed: a dipole with tonic arousal I and an off-output O2 = [x6]* (cdec5a3e, Grossberg 1988, eqs 4 to 17); push-pull c' = −eps c + (1 − c)(1 + a) − c(1 − a) (173db195 eq 113, SOVEREIGN 2007); the transmitter form dz/dt = A(B − z) − cs z in the mirror's dipole.c (read for method). Lamina has the habituated gate, dZ/dt = eps(1 − Z) − Z(lambda s + mu s²) (pathway/Habituated.java:12, GateSet.java:41), which is the GK11 eq 18 and 19 form (T1 30777f67). Missing: the opponent pair with tonic arousal as one part. Attachment: as a pathway property on any layer's on and off channels (inferred). It feeds CogEM, MOTIVATOR, reset after arousal, spectral timing and the chunk gates in cARTWORD and LIST PARSE.

VITE and DIRECT attach to a laminar module through the layer 6 target input of LIST PARSE (23716e87). Spectral timing gates the VITE GO or outflow path (inferred). CogEM attaches to layer 6 or 2/3 of an area by a modulatory projection (inferred). The shroud gate attaches at the attention term. Grid and place maps do not attach to the laminar stack; they can take a stripe input as a self-organising map (inferred). TELOS basal ganglia gating attaches at the target layer through opponent channels (inferred).

## 5. The kit against the architecture, gap by gap

Gap 1, no modulatory slot on layer 4 (Layer4.java:33). Blocks the modulatory reading of 6-to-4 (C1). Needed only after C1 is decided (inferred).

Gap 2, no gated dipole or opponent-channel part. grep for "dipole" in cortical/ is empty (read). Needed by CogEM, MOTIVATOR, shroud, TELOS (section 4).

Gap 3, no gate-on-activity term. MatchReset.java:246-266 is a hand-written chunk gate (gate[j] += dt·(kappa·a·h·(1 − R) − lambda·R)) and multiplicative decay (c *= 1 − dt·iota·R), with h from a local signal() rather than Kernels.hill. :250 is the identity-tag path and :265 the ART path. Habituated gates a state, not an activity, and RateGate scales the whole rate (RateGate.java:12-31). smart.md needs the synchronous match with reset gate, which has this shape (printed; `smart.md`). Chunk habituation (GK11 eq 18, 19) and the match gate are different forms; the item 5 decision below fixes which the dipole uses.

Gap 4, lattice filling-in with boundary gating and batch. SurfaceFillIn.java:47-226 has no kit use and no batch dimension. The lattice coupling in LaminartLattice is a precomputed WeightedSum (LaminartLattice.java:84-106, construction only). Needs a gated-Laplacian pathway term, or a batched SurfaceFillIn (inferred).

Gap 5, per-item vector learning law in FP32. ListStore.java:167 and :179 use double precision in a hot loop, and ListRecall.java:112 and :147-150 do likewise for f1 and the td accumulator. This breaks the CLAUDE.md FP32 rule (inferred against the rule; no timing measured). OutstarLaw is SparseRows-shaped, so the vector-per-item form has no kit home (read).

Gap 6, duplicated shunt step body. Layer4 (:59-75), Layer23 (:56-74), Layer6 (:66-85). See section 2.2 for what a shared body needs.

Gap 7, duplicated kernel builders. Gaussian and bipole kernels are built in four places: LaminartOrientations.java, LaminartFrontEnd.java, lightness/BorderNormalizedGaussian.java, and LaminartLattice (files read; line numbers not re-checked in this revision).

Gap 8, Commitment law outside InstarLaw. Commitment.java:19-45, with gain A at :30 and exact relaxation at :172. This is InstarLaw's form plus a commitment factor (inferred from javadoc; not traced further).

Gap 9, per-member weights (K4). Not built (K60; RDR-093 and RDR-094 records). Batch above 1 with a learning law is refused (AreaPair.java:76-78). No circuit in the table above is built to learn at batch above 1, so the gap blocks no current circuit (read from the table; the record names none either).

Gap 10, thalamic and basal ganglia parts. None in cortical/ (inferred from absence; not searched by name).

Gap 11, lightness and filling-in outside the kit. Two of eight scoreboard circuits sit outside the stack (read; `docs/lightness/README.md`).

Gap 12, spiking. No spiking classes in cortical/ (read; `spiking-laminar.md` agrees). Out of kit scope by design (record).

Gap 13, the layer 5 role. Not in the kit. The printed roles differ (section 1.2, four roles). No kit role can be assigned until the layer 5 decision is recorded (section 9, item 13).

Hot-path allocation. ListRecall.java:102 allocates a noise array per call, not per step (read). The kit's step paths were checked for allocation and none found (read).

## 6. Design rules from lamina's record

1. Each kit change is its own numbered record (K-numbered in the RDR), written before either circuit's design, with an owner record and a view from the other circuit's owner. Settled only when both exist (records; kit-codesign-094-095 protocol; RDR-095).
2. Look for an existing kit part before adding a term. Three kit records (K52, K53, K54) were withdrawn or superseded because Projection and Layer23 already covered them (RDR-095 table; measured by record).
3. Measure each kit change's cost with JMH against the step before the change, and set bars from the measurement. The K1 regressions and RDR-093's 3.9x against a 1.2x guess are the evidence (RDR-094 cost record; measured).
4. Refuse configurations the kit does not support, rather than running them silently. K60 refuses a law on a staged pair and a law at batch above 1 (AreaPair).
5. Role kernels branch on nothing. Circuit differences go into description data, Projection and assembly (RDR-093 Gap 3; RDR-095 K56 and K53 decision). RDR-102 composed two circuits without a kit change, one draft, so the evidence is thin.
6. Name each reading, departure and held-out set with its evidence class (measured, printed, inferred) before any selection (RDR-093 takeaway 4; RDR-094; RDR-100).
7. Printed equations are the spec, and figure values are reported, not fitted. RDR-100 decision points 1 to 4 and its Gap 2 (a refit failed Figure 6A).
8. Probe the model from several random starts before any figure comparison, and state the start protocol. RDR-096 found 36 of 41 converged starts off the from-rest state (measured).
9. Run the cheapest isolating test first: the coupled circuit once, the power control, V21 = 0, the fixed-point ceiling. Four records ran their cheap check late (records lesson 2).
10. Each measure of absence needs a partner measure of presence and a null control at the printed value (RDR-098; RDR-097 had no blank run at peak 0.02).
11. Pre-declare criteria and report the outcome under both the old and the new criterion whenever one changes (RDR-097 Q4 against Q5).
12. Check each kernel and readout against an independent reference (symmetric stimulus, reflected kernel, readout over the footprint). The three K=6 defects were found only by audit (RDR-101, lamina-c6e) and the readout defect by lamina-c24.
13. Tolerances come from the measured envelope of the readings (RDR-095's 1e-4 tolerance against a 0.07 envelope).
14. Ablations hold the rate of the term doing the work (RDR-099 alpha confound, lamina-j3c).
15. Match input before comparing (c2b3 against c2b4, RDR-101 revision of 2026-12-12).
16. Every new circuit with a learning law, a batch above 1 or a staged step needs K4 or a refusal (K60).
17. Name the run that protects each slow gate once the work merges (RDR-094 close; lamina-82r; dyad CLAUDE.md).

The record also notes that a 1-to-1 mapping between the printed model and the code is not always right. The RDR-093 eq 17 print disagrees with itself (p. 454 |J| f2(C Z); p. 455 prose writes |J| f2(C) Z), and reading A took the prose form (OR-8). These are printed-model properties, not port defects (records).

## 7. What the mirror offers as method

Use the mirror for method only. Licences: TELOS and the saccade generator are GPL-3, SANNDRA and KInNeSS GPL-2, the lightness code has no licence stated, and lamina is AGPL (mirror README; read). Code is not reused.

Candidate oracles. The 1D shunt equilibrium in CenterSurround1d.m (x = (BC − DE)/(A + C + E)) has the form of lamina's A16, so it can test CenterSurroundContrast (read; printed form). The 2D pairwise gate in FillingIns.cpp:127-135 (conductance 0.1 P(|dS|), flux conserved) can test HorizontalCellNetwork (read). The equilibrium-calibrated tonic input in MODE_lip_RT.m:130 fits the calibrate-don't-defer rule (read).

Method to consider. Missing-feature handling (Ma = M − m) and the staged epoch rule in SelfSupervisedARTMAP.java:274-282 and :75-78 for the match package (read). Declarative channel and rate descriptions (SMART.nml, KInNeSS channels.xml) as description data, with the integrator per circuit, not global (read; SANNDRA formulas.h:137 uses a global step, which lamina avoids).

Do not copy the monoliths (lisTELOS simulateTrial.m, TELOS map.cpp) or the overload pattern (3D FORMOTION Layer.cpp, CLevel6 with six or more update overloads).

Defects found in mirror code (read, not run). Hong and Grossberg's code sets m_dPermeabilityShift = 0.04 (AnalysisView.cpp:133, :1232) and m_dBh = 0.04 (:137) and 0.05 (:1235). Lamina's LightnessParams.java:60 takes beta_p = 0.08 from Table 1 and B_h = 0.05 at :57 (per lamina). The mirror name m_dPermeabilityShift is not shown to be beta_p. Table 1 and the paper's name for the parameter must be checked before any 0.04 versus 0.08 comparison is recorded as a defect. The 1D filling-in MATLAB has edge index errors at lines 30-31 (first and last diagonal use the wrong PL and PR indices). The LAMINART spiking port has range(−1,1) loops at LaminartWithSegmentationPyNN.py:183-184 and LaminartBrainInNRP.py:361-362, which gives a one-sided surround (inferred defect). Biased ARTMAP's bias argument is unused in DEFARTMAP_Activate_Categories.m (dead code). Gated dipole stimulus onset is 0.4 in the comment and 0.1 in code (dipole.c:98, 100); code governs.

Instar in the 1976 code has no competitive term, which lamina's K60 (InstarLaw) includes per KG14 eq 12 and G08 eq 6. The mirror is the textbook base form, not lamina's law.

## 8. Risks and open questions

C1 decides whether layer 4 can have a modulatory term. Until the sweep in section 1.3 is run, the sign of the 6-to-4 net input is unknown over the states the circuit reaches (derived from the printed form).

C3 (feedback sign) is open between predictive coding and top-down ART readings. The LAMINART build uses the ART side (printed on both sides; Bastos not read in full).

C5 (LIST PARSE b) is .7 in lamina; Table 3 gives .2 and is flagged suspect.

C6 (cARTWORD noise) means the reproduction depends on a noise model the paper does not fix. Under the paper's own random noise, restoration holds on 11 of 20 and 8 of 20 seeds, so the failures are 9 of 20 and 12 of 20 (measured).

G08 learning gate near 1e-6 at printed constants (RDR-100 Gap 1; measured).

KG14 gains are printed nowhere. CHOSEN fails Figure 6A; 231 of 1,276 gain points match it and none also select at 64 and 205 chunks (RDR-100; measured). A one-longer superset steals on 9 of 80 hold-out trials at 516 to 3,609 chunks (094 addendum; measured). Scaling the masking normalizer by field size removes the misses, but the cause is not traced (measured).

Engineered departures accumulate: five levers off print in LAMINART core5-cg4; the K=12 build's elongated filter, orientation competition and fallback normalization; the RDR-099 learner's fast commit, item-set eligibility and exponent 8. Each is recorded. A circuit with many departures is a fit as much as a model (records; inferred risk).

Multistability. LAMINART converges to off-rest states from most random starts (RDR-096, measured). RDR-098 found every setting keeps a spread state from probe starts.

LIST PARSE does not reproduce the serial-recall errors of Figure 15 (`docs/README` scoreboard; P2 error profile empty; measured).

Lightness and filling-in sit outside the kit. The lightness records were invalidated once by a harness defect and a solver defect D2, and earlier results were withdrawn and re-measured (`docs/lightness/README.md:32`; measured).

RDR-101 is deferred, but its bead epic lamina-82r is open at P1 with Phase 3 long runs queued (records lesson 8). RDR-100's status was set by hand after nx accept refused (records lesson 10), which the dyad CLAUDE.md forbids. Both are recorded.

Open beads in the lamina tracker (bd list, open and in progress): lamina-jo0 (RecallProbe cue on alternate steps, about half amplitude; RDR-102 reports the same defect), lamina-c24 (in progress, readout defect), lamina-kz3 (learner picks an untagged sibling on a partly trained field), lamina-e73 (learner at n = 4 never crosses selection for one or two chunks at seeds 1, 2, 5, 6, 7), lamina-0la (unchecked assumptions in MatchReset and double-precision exp on the passing path), lamina-8k8 (SIMD) and lamina-r5j (GPU), both deferred, which inherit K60's no-reassociation condition. Lamina-cna: MatchReset's citation year.

Licensing. Reusing any mirror code would breach its licence. The rule is method only.

## 9. Roadmap, ranked

Each item names the capability it delivers, its dependencies and a falsifier. Costs are not estimated; no bar has been measured for any item.

![Roadmap items as a dependency graph, grouped into records, kit parts and circuits, with falsifiers](figures/roadmap-graph.svg)

1. Run the C1 sweep. Over the layer 6 and layer 4 states the LAMINART build reaches from a stated set of random starts, at zero LGN drive, compute the sign of η⁺x − S from the printed form (section 1.3). Capability: decides whether the 6-to-4 pair is balanced (modulatory alone) or driving over the reachable states. Dependencies: none; a state-set record before the run. Falsifier: the sign of η⁺x − S is positive on a substantial fraction of reachable states, so the driving reading holds and item 4 is not needed.

2. List store and recall at FP32, batch 1, on the current kit. Replace the double hand loops (ListStore.java:167, :179; ListRecall.java:112, :147-150) with float arithmetic and a vector outstar form as a K-record. Capability: the first end-to-end assembled circuit on the kit with no batch change, which tests the stack on a working task. Dependencies: a K-record for the vector outstar law. Falsifier: the 300 of 300 replay (docs/list-store-recall/run1) or the 269 of 300 frozen-field recognition drops under FP32 beyond the measured envelope.

3. Laminar resonance between list chunks and working memory (lamina-uii). Give each KG14 chunk habituative gates on its own bottom-up and top-down pathways, the gate-on-state form of cARTWORD eq 18 and 19 that ARTWORD uses for resonant transfer (T1 30777f67), and close the loop through the recall read-back of item 2, so that a chunk resonating with working memory is held while the input fits and is transferred when a later item favours a longer chunk. Capability: the laminar resonance the direction asks for, on the circuit that stores and recalls lists. Dependencies: item 2; a K-record for the per-chunk gate; the transfer probe's negative result as the baseline (T1 84cef179: cARTWORD's print has no transfer route in 36 conditions). Falsifier: with the gates in place, no transfer to the longer chunk under the probe's conditions, or the recall bar of item 2 drops beyond its measured envelope.

![Laminar resonance with per-chunk habituative gates, planned, beside the cARTWORD print as built](figures/resonance-transfer.svg)

4. Add a Modulatory list to Layer4, only if item 1 says the pair is balanced over the reachable states. Capability: the 6-to-4 modulatory term in the role kernel. Dependencies: item 1; a K-record. Falsifier: cARTWORD or LAMINART output changes beyond the bit-identity tests the K rules require, or the zero-drive sweep in item 1 shows a driving sign.

5. Shared shunt step body with a precompute pass. Compute p and q in a pass over cur before the cell loop for all terms that read only cur, including Layer6's Heaviside term (Layer6.java:72), with the buffers allocated at construction. Capability: removes three copies of the step loop. Dependencies: a K-record and a JMH bar set from a measurement before the change. Falsifier: cARTWORD and LIST PARSE step outputs change bit for bit, or the JMH step cost rises above the prior step by more than the bar.

6. Choose the gate form for the match and dipole work. Gap 3 says the dipole and the match need gate-on-activity; chunk habituation (GK11 eq 18, 19) is a gate-on-state. Record which form each uses before item 7. Capability: a settled gate design. Dependencies: none. Falsifier: a gate-on-activity case the Habituated form cannot express, shown by a run.

7. Gated dipole with tonic arousal as one kit pathway composition on Layer23 channels, using the form item 6 chooses. Capability: opponent on and off channels for CogEM, MOTIVATOR, shroud, TELOS gating and reset after arousal. Dependencies: item 5; a K-record. Falsifier: the dipole fails to reproduce the printed transmitter equilibrium or the Grossberg 1988 eqs 4 to 17 onset and offset under printed constants.

8. Gate-on-activity reset term replacing MatchReset's hand loop (MatchReset.java:246-266). Capability: a kit reset term for ART search and the synchronous match (smart.md). Dependencies: items 6 and 7; SearchLearner read in full. Falsifier: the kit term reproduces the gate and decay sequence within a tolerance from the measured envelope, on the existing learner tests (lamina-nao, lamina-kz3).

9. Per-member weights (K4). Capability: batch above 1 with learning. Dependencies: a K-record and a JMH bar. Falsifier: a batch of different inputs does not match the same runs made singly (CLAUDE.md batch rule), or the per-step cost exceeds the bar. Priority is low until a learning circuit needs batch above 1; none is built to do so now.

10. VITE and DIRECT as a kit motor part, driven by the layer 6 target input of LIST PARSE. Capability: reaching and saccade release as reusable parts. Dependencies: item 5 for the step body; printed VITE eq 109 and DIRECT forms; 23716e87 eq 16. Falsifier: the part reproduces the printed trajectory for eq 109 within a tolerance from the measured envelope, or the LIST PARSE motor trace moves beyond it.

11. Spectral timing on the VITE GO path (after item 10). Capability: interval-dependent gains. Dependencies: item 10; printed c1fd30fe eq 2. Falsifier: the timed gain does not reproduce the printed interval curve, or it needs a calibration the printed text does not give.

12. Lattice filling-in as a batched pathway term with boundary gating (Gap 4). Capability: filling-in on the kit, with batch. Dependencies: item 5; the 1D shunt equilibrium and 2D pairwise gate as oracles (method only, section 7). Falsifier: the batched solver fails the closed-form 1D equilibrium A16 or the 2D pairwise gate test.

13. Commitment law as InstarLaw with a commitment gain argument (Commitment.java:30). Low value; do it when item 9 or a circuit needs it. Falsifier: committed chunk sets on the existing 205-list run differ from Commitment's current output.

14. Records decisions, not builds: the layer 5 role and the PULV mapping (section 1.2), and the feedback sign C3 (section 1.5). Falsifier: none can be set until the role is named by a record.

15. Lightness front end as kit layers (Gap 11). Defer until a circuit needs lightness as layers. Resolve the beta_p question first (section 7). Falsifier: lightness output differs from the solver's on the existing docs/lightness run beyond the measured envelope.

16. CogEM and MOTIVATOR. First, read the CogEM drive equations (f764e731, 9d6f4633, 58075004) and write a capability statement. Then build one circuit at a time, after items 6 and 10, each with a falsifier. ARTSCAN shroud and GridPlaceMap come after.

## 10. Revision record

Item numbers in this record refer to the roadmap before laminar resonance (lamina-uii) was inserted as item 3; items 3 to 15 there are items 4 to 16 now.

Sources critic.

1. Accepted. Post-mortem counts are restoration counts (`docs/rdr/post-mortem/093-laminar-cortical-module.md:52`). Failures are 9 of 20 and 12 of 20. Fixed in sections 1.6 and 8.
2. Accepted. Eq 17's printed form is (1/δ)dy/dt = −y + (1 − y)(C + η⁺x) − (y + 1) ΣW⁺m (9246d85a; bbd51336). The zero-drive test was rewritten as the sign of η⁺x − S with a stated state sweep (section 1.3).
3. Accepted. Layer 5 is now four printed roles, including the LIST PARSE relay (section 1.2).
4. Accepted. ListRecall citations corrected: :112 and the td accumulator are double; :120 and the Y write are float (section 2.4).
5. Accepted. AreaPair refuses a law on a staged pair, and a law at batch above 1; a pair without a law runs at any batch (section 2.4, Gap 9).
6a. Accepted as unverified. Chunk 54db660c and 7833ad2e did not match in this pass. The sentence was found in Grossberg and Raizada 2000 (b92793cb); attribution to Grossberg and Williamson is marked unconfirmed (section 1.3).
6b. Accepted as unconfirmed. The LGN sentence did not match in search and is marked as such (section 1.1).

Code critic.

1. Accepted. Same change as sources 4.
2. Accepted. The mirror's 0.04 is m_dPermeabilityShift; the mapping to beta_p is unverified (section 7).
3. Partly accepted. The objection that Layer6's Heaviside term cannot be carried by a precomputed p is rejected: Heaviside(x) reads cur[k], the state at the start of the step, so a pass before the loop can compute it. The critic's other two points are accepted: the step loops do not call TermSet.fill, and a precompute pass with construction-time buffers is an added cost (section 2.2, item 4).
4. Accepted. LaminartFrontEnd.lgn is defined at LaminartFrontEnd.java:249 and called at LaminartCircuit.java:222-223.
5. Partly accepted. The 6-to-4 off-surround is the Hill term on layer4y (LaminartCircuit.java:276-277), not a Layer4 role kernel. The on-centre is passed in as yDrives and was not read. The test runs against EquilibriumLayer's equilibrium (section 1.3).
6. Accepted. Gap 7 now cites files only; line numbers were not re-checked.
7. Accepted. Habituated formula at :7, record at :12.

Direction critic.

1. Accepted. Item 2 is now an end-to-end deliverable on the current kit, not a plumbing item.
2. Accepted. Item 2 no longer depends on item 4. The shared body is item 4.
3. Partly rejected, as in code 3. The state-dependent term is compatible with a precompute pass; the design must add that pass (item 4).
4. Accepted. The C1 test now states the state set and the sign criterion (section 1.3, item 1).
5. Accepted. Item 5 decides the gate form; item 6 depends on it.
6. Accepted. Item 8 no longer depends on batch above 1.
7. Accepted. Item 15 is split: read the CogEM equations first.
8. Accepted. Item 13 is a records decision. Item 14 (lightness) is deferred.
9. Accepted. Item 12 is last and marked low value.
10. Accepted. The habituation role is printed (T1 30777f67 claim 13). The "measured" tag is removed. GK11 runs no reversal case is a reading of the paper.
11. Accepted. K4 is no longer described as unblocking every learning circuit; no current circuit needs it.

Rejected points: none fully. The partial rejections are code 3, code 5 and direction 3, each with the reason above.

## 11. Ranked roadmap in brief

1. C1 sweep (none). 2. List store and recall at FP32, batch 1, with a vector outstar K-record. 3. Laminar resonance through per-chunk habituative gates on KG14 with the recall read-back (lamina-uii). 4. Layer 4 modulatory term, only if item 1 is balanced. 5. Shared step body with precompute pass. 6. Gate-form decision. 7. Gated dipole. 8. Gate-on-activity reset term. 9. K4, when a learning circuit needs batch above 1. 10. VITE and DIRECT. 11. Spectral timing. 12. Batched lattice filling-in. 13. Commitment consolidation. 14. Records: layer 5 role, C3. 15. Lightness as layers, deferred. 16. CogEM read, then one circuit.
