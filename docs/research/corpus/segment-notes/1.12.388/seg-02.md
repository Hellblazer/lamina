# 1.12.388 segment 2 of 4: PDF pp. 17-32 (printed pp. 16-31)

Paper: Brown et al., "How Laminar Frontal Cortex and Basal Ganglia Circuits Interact to Control Planned and Reactive Saccades" (running head: Frontal Cortex and Basal Ganglia Saccade Control). PDF page = printed page + 1.

## Scope

PDF pp. 17-32 (printed 16-31). Pages 17-22 finish the Mathematical Model: the FEF plan-layer inhibition (eqs 18-20), FEF output layer (21-25), FEF postsaccadic cells (26), basal ganglia and PNR-THAL cells for SC-projecting and thalamus-projecting channels (27-38), the second-messenger traces and working-memory equations (39-51), and the adaptive weight equations (52-56), on pp. 17-26. Pages 25-26 give the simulation and parameter-fitting method. Pages 26-31 are the Results: seven oculomotor tasks simulated with the TELOS model, the cell-dynamics illustrations, and the comparisons with electrophysiology (Figures 7-11). PDF p. 32 begins the Discussion. No bibliography page falls in this segment.

The segment specifies how a laminar FEF plan layer, an FEF output layer, a postsaccadic inhibitory population, the SC, and BG loops (striatal direct and indirect SPNs, GPe, STN, SNr/GPi) and a thalamic (PNR-THAL) loop interact, and how reinforcement-gated traces and weights let the network learn a Where-Where vs What-Where plan repertoire. The results show that the trained model reproduces reaction times and cell dynamics for the saccade, fixation, overlap, gap and delay tasks, and that it also performs a visual discrimination and a countermanding task it was not trained on.

## Sections (printed heading, printed page)

1. FEF plan-layer inhibition and recurrent competition (continuation of the Mathematical Model; printed 16-17). Eq (18) plan-layer input, with the lateral inhibition forms (19)-(20).
2. Model FEF output cells (printed 17-18). Eqs (21)-(25): movement/presaccadic output cells in layer Vb, the sigmoid output function, the inhibitory signals to saccade- and fixation-related cells.
3. FEF postsaccadic cell activities (printed 18). Eq (26).
4. Model BG and PNR-THAL cells (printed 18-21). Eqs (27)-(38): SC-projecting channel (G terms: SPN direct and indirect, GPe, SNr) and the thalamus-projecting channel (B terms: SPN direct and indirect, GPi, GPe, STN, and thalamic V_k with habituative transmitter V_k^(X), eqs 39-40).
5. Second messenger traces and working memory equations (printed 21-24). Eqs (41)-(51): the BG direct and indirect traces, the FEF plan-layer and output traces, the layer VI trace, the ITa trace, and PFC working memory C_j.
6. Adaptive weight equations (printed 24-25). Eqs (52)-(56): plan-to-indirect, plan-to-direct, ITa-to-direct, PFC-to-layer VI, and ITa-to-FEF-plan weights.
7. Simulations (printed 25). Integration by fourth-order Runge-Kutta in a C++ program; inputs and reward signals are deferred to Results.
8. Parameters (printed 25-26). Equilibrium-fitting method: constraints from target equilibria (GPi at 0.2, 0.5, 0.8), sum of squared time derivatives (STID) then sum of squared equilibrium errors (SEE). Rounding to one or two significant digits made no difference to learning or performance.
9. Results, introduction (printed 26). Seven tasks (five trained, plus visual discrimination and countermanding tests); trial and reinforcement conventions; SC and saccade-initiation rules.
10. Model simulations of oculomotor tasks (printed 26-29). Training order saccade, fixation, overlap, gap, delay; the first-trial walkthroughs for each; the final test with reaction times in Table 3 (table not on these pages).
11. Visual discrimination and countermanding (printed 29-30; text sits under item 10 in print). Discrimination chooses the peripheral fixation-feature stimulus at t = 402 ms (choice RT in Table 3). Countermanding uses a reappearing fixation light as STOP via the indirect pathway. The model learns faster than monkeys, attributed to simulation settings (printed 29).
12. Illustration of model cell dynamics in one task (printed 29). Overlap task, Figure 8 panels A-U (22 cells).
13. Reinforcement learning of plan activations (printed 29). Trace variables in Figure 8L-N; claim that learning brings plan activation under stimulus control (hypothesis 12).
14. Comparisons of model with real cell dynamics (printed 29-31). Figures 9-11: 17 model cells against neurophysiology from Table 4.
15. Discussion, general issues (printed 31-32, begins). Fourteen functional hypotheses named; text continues in the next segment.

Count of sections above: 15 entries, counting the Discussion start as one. The sections count in the result file is 15.

## Architecture and mechanisms

- Plan layer (FEF layers II/III/Va), eq (14)-(18): saccade-related cells receive SC corollary discharge through k_fpr and k_sfp (p. 17). Recurrent on-centre off-surround with lateral inhibition across Where-Where zones (eq 19) and within What-Where (eq 20). The fixation-related plan cells sit at (x,y) = (1,1), one in each zone.
- What-Where ITa input: category representation in ITa (T_j, eq 5 and 49) projects only to What-Where plan cells (eq 15, W^(TP) in eq 56). Thalamic tonic v^(tonic) = 0.1 for What-Where zones biases early learning towards What-Where plans (p. 22).
- SC (Figure 5, not on these pages): motor-error map; S_xy above 0.25 drives plan cells; initiation at 0.6 (p. 26).
- FEF output layer (layer Vb), eqs (21)-(25): product of thalamocortical input (V_k), arousal from layer VI (F_i^(G)), plan input and SC input; output cells inhibit one another through a sigmoid f^(O) (eq 24) that is steep near 0.4. Visually driven transients through the plan layer appear before competition takes hold (p. 17).
- Postsaccadic cells, eq (26): excited by SC activity above 0.6; they delete executed plans by inhibiting plan and output cells.
- SC-projecting BG (G terms, eqs 27-32): direct SPN (G^(SD)), indirect SPN (G^(SI), driven by a dopamine dip N-bar), GPe (G^(GPe)), SNr (G^(SNr)) to SC. Direct pathway SPN excitation pooled only across matching motor vectors; inhibition from feedforward interneurons pooled across all sites (eq 29).
- Thalamus-projecting BG (B terms, eqs 33-37): adaptive direct SPN B^(SD) and indirect B^(SI); GPi (B^(GPi)) is the output to PNR-THAL, from SNr per the text (p. 20); GPe (B^(GPe)); STN (B^(STN)) excited by FEF output layer, inhibited by GPe (p. 20). The GPe-STN link is set weak relative to GPe-GPi (p. 20), on the argument that STN hyperactivity in Parkinson's is not explained by GPe hypoactivity alone.
- PNR-THAL (V_k, eqs 38-40): excited by layer VI category cells, inhibited by GPi; winner-take-all through thalamic recurrent inhibition; habituative GABA-like transmitter V_k^(X) (eq 40) lets a new plan displace a habituated one (p. 21).
- Second messengers and traces (eqs 41-51): B-bar^(SD) direct trace; B-bar^(SIL) indirect trace of thalamic input V_k; F-bar^(P) plan trace (eq 45, threshold Gamma^pt); F-bar^(PA) trace that collapses quickly when postsaccadic inhibition fires (eq 46); F-bar^(G) layer VI trace (eq 47); T-bar_j ITa trace (eq 49); PFC working memory C_j, sustained above 0.6 by self-excitation with motivational input I^(M) (eq 50-51).
- Learning rules (eqs 52-56): reinforcement-gated (N for dopamine burst, N-bar for dip) weight updates. Plan-to-indirect weights (52) learn under negative reinforcement for recently active but unexecuted plans. Plan-to-direct (53) and ITa-to-direct (54) weights gain under positive reinforcement and decay under either a burst or a dip. PFC-to-layer VI (55) and ITa-to-FEF-plan (56) weights.
- Hypothesis 12 (p. 24-25 and 29): dopaminergic signals act on cortical plasticity as on BG plasticity; reinforcement learning sets stimulus control of plans, not responses.

## Equations

Each row covers one numbered equation on these pages. Transcriptions are from the 200 dpi images. The "d/dt" symbol is written as a time derivative. Variables are as printed; "x-bar" stands for an overlined trace or inhibitory term. Unit of time is ms as printed in the Results.

| Label | Defines | Transcription | Variables | PDF p. |
|---|---|---|---|---|
| (18) | Inhibitory input to plan cell F_xyi^(PI) | F^(PI)_xyi = 0.06 + 5 F^(X)_xy + k^fpri(sum_{m≠i} f^(P)(F^(P)_xym)) + k^fpi(f^(W)_j(F^(P)_xyi) - f^(P)(F^(P)_xyi)) + k^fop(sum_k sum_{(p,q)≠(1,1)} [F^(O)_pqk - 0.6]^+ + 5 sum_{m≠i} f^(P)(F^(P)_11m)) | F^(X): postsaccadic input; k: zone index; (p,q): motor error; i: zone; j: 1 Where-Where, 2 What-Where | 17 |
| (19) | Lateral inhibition, Where-Where (j=1) | f^(W)_1(F^(P)_xyi) = sum_{k in Omega} sum_{(p,q)≠(1,1)} f^(P)(F^(P)_pqk) | Omega: Where-Where plan cells, k = 0,1 | 17 |
| (20) | Lateral inhibition, What-Where (j=2) | f^(W)_2(F^(P)_xyi) = sum_{(p,q)≠(1,1)} f^(P)(F^(P)_pqi) | same zone only | 18 |
| (21) | Output cell activity F^(O)_xyi | dF^(O)_xyi/dt = 125[(1 - F^(O)_xyi) F^(OE)_xyi F^(G)_i - (F^(O)_xyi + 0.6) F^(OI)_xyi] | F^(OE): excitation; F^(OI): inhibition; F^(G)_i: arousal from layer VI | 18 |
| (22) | Excitation to output cells F^(OE)_xyi | F^(OE)_xyi = 1.5[V_k - 0.5]^+ + 0.4 q(F^(P)_xyi, 0.2) + k^sfo [S_xy - 0.4]^+ | V_k: thalamic; S_xy: SC; q: signal function (eq 16, not on these pages) | 18 |
| (23) | Inhibition to saccade-related output cells, (x,y)≠(1,1) | F^(OI)_xyi = 0.3 + 6 F^(X)_xy + sum_k sum_{(p,q)≠(1,1)} f^(O)(F^(O)_pqk) - f^(O)(F^(O)_xyi) | k: zone | 18 |
| (24) | Output signal function f^(O) | f^(O)(x) = ([x]^+)^10 / (([x]^+)^10 + 0.4^10) | sigmoid | 18 |
| (25) | Inhibition to fixation-related output cells F^(OI)_11i | F^(OI)_11i = 0.3 + 6 F^(X)_xy + sum_k sum_{(p,q)=(1,1)} f^(O)(F^(O)_pqk) - f^(O)(F^(O)_11i) + 10 sum_k sum_{(p,q)≠(1,1)} [F^(O)_pqk - 0.6]^+ | printed as in the paper | 18 |
| (26) | Postsaccadic cell F^(X)_xy | dF^(X)_xy/dt = 500(1 - F^(X)_xy)[S_xy - 0.6]^+ - 10 F^(X)_xy | S_xy: SC activity | 19 |
| (27) | Direct SPN, SC-projecting G^(SD)_xy | dG^(SD)_xy/dt = 30[(1 - G^(SD)_xy) G^(SDE)_xy - (G^(SD)_xy + 0.58) G^(SDI)_xy] | G^(SDE), G^(SDI): excitation and inhibition | 19 |
| (28) | Excitatory input G^(SDE)_xy | G^(SDE)_xy = N + 75[P_xy - 0.25]^+ + 100 sum_i f^(O)(F^(O)_xyi) | N: dopamine burst; P_xy: parietal | 19 |
| (29) | Inhibitory input G^(SDI)_xy | G^(SDI)_xy = 1 + 20( sum_pq [P_pq - 0.25]^+ + sum_pqi f^(O)(F^(O)_pqi) ) | pooled across all (p,q), i | 19 |
| (30) | Indirect SPN, SC-projecting G^(SI)_xy | dG^(SI)_xy/dt = 30[(1 - G^(SI)_xy) 10 N-bar S_xy - (G^(SI)_xy + 0.58)] | N-bar: dopamine dip | 19 |
| (31) | GPe, SC-projecting G^(GPe)_xy | dG^(GPe)_xy/dt = 30[0.5(1 - G^(GPe)_xy) - (G^(GPe)_xy + 1)(0.2 + 0.8[G^(SI)_xy]^+)] | | 20 |
| (32) | SNr, SC-projecting G^(SNr)_xy | dG^(SNr)_xy/dt = 100(1 - G^(SNr)_xy) - (G^(SNr)_xy + 1)(54[G^(SD)_xy]^+ + 80[G^(GPe)_xy]^+) | | 20 |
| (33) | Direct SPN, thalamus-projecting B^(SD)_k | dB^(SD)_k/dt = 50[(1 - B^(SD)_k)(70 sum_xyi [F^(P)_xyi - 0.33]^+ W^(PSD)_xyik + 8 sum_j T_j W^(TSD)_jk + N + 2[V_k]^+) - (B^(SD)_k + 0.58)(1 + 1.17(sum_xyi F^(P)_xyi + 2 sum_i V_i))] | W^(PSD): eq 53; W^(TSD): eq 54 | 20 |
| (34) | Indirect SPN, thalamus-projecting B^(SI)_k | dB^(SI)_k/dt = 30[(1 - B^(SI)_k)(70 sum_xyi W^(PSI)_xyik [F^(P)_xyi - 0.33]^+ + 10 N-bar [V_k]^+) - (B^(SI)_k + 0.58)(1 + 0.17 sum_xyi [F^(P)_xyi]^+)] | W^(PSI): eq 52 | 20 |
| (35) | GPi/SNr to PNR-THAL, B^(GPi)_k | dB^(GPi)_k/dt = 100[(1 - B^(GPi)_k)(0.77 + 2[B^(STN)]^+) - (B^(GPi)_k + 1)(0.54[B^(SD)_k]^+ + 0.8[B^(GPe)_k]^+)] | | 21 |
| (36) | GPe, B^(GPe)_k | dB^(GPe)_k/dt = 30[(1 - B^(GPe)_k)(0.46 + 0.25 B^(STN)) - (B^(GPe)_k + 1)(0.2 + 0.8[B^(SI)_k]^+)] | | 21 |
| (37) | STN, B^(STN) | dB^(STN)/dt = 25[(1 - B^(STN))(0.016 + 10 sum_i sum_{(p,q)≠(1,1)} [F^(O)_pqi - 0.5]^+) - 0.1 B^(STN) sum_k [B^(GPe)_k]^+] | | 21 |
| (38) | Thalamus V_k | dV_k/dt = 400[(1 - V_k)(0.5[F^(G)_k - 0.47]^+ + f^(V)(V_k) + v^(tonic)) - (V_k + 0.1)(0.2 + 3.4[B^(GPi)_k - 0.2]^+ + sum_{i≠k} f^(V)(V_i) V_i^(X))] | v^(tonic): 0 for k<2, 0.1 for k=2 | 21 |
| (39) | Feedback signal f^(V) | f^(V) = ([x]^+)^2 | | 22 |
| (40) | Habituative transmitter V_k^(X) | dV_k^(X)/dt = 0.25(1 - V_k^(X)) - 12.5 V_k^(X) [V_k - 0.4]^+ | habituates when V_k > 0.4, recovers to 1.0 otherwise | 22 |
| (41) | Direct-pathway second messenger B-bar^(SD)_k | dB-bar^(SD)_k/dt = 750(1 - B-bar^(SD)_k)[B^(SD)_k - 0.4]^+ - B-bar^(SD)_k(0.75 + 75 sum_{k≠i} f^(B)(B^(SD)_i)) | | 22 |
| (42) | Inhibitory feedback f^(B) | f^(B) = ([x]^+)^2 | | 23 |
| (43) | Indirect-pathway trace B-bar^(SIL)_k | dB-bar^(SIL)_k/dt = 750(1 - B-bar^(SIL)_k)[V_k - 0.5]^+ - B-bar^(SIL)_k(0.75 + 75 sum_{i≠k} f^(V)(V_i) V_i^(X)) | | 23 |
| (44) | f^(V) for eq (43) | f^(V) = ([x]^+)^2 | same form as eq 39 | 23 |
| (45) | Plan trace F-bar^(P)_xyi (ITa and direct-path) | dF-bar^(P)_xyi/dt = 15(1 - F-bar^(P)_xyi)[F^(P)_xyi - Gamma^pt]^+ - 0.75 F-bar^(P)_xyi | Gamma^pt = 0.4 (Where-Where), 0.15 (What-Where) | 23 |
| (46) | Plan trace for indirect path, F-bar^(PA)_xyi | dF-bar^(PA)_xyi/dt = 15(1 - F-bar^(PA)_xyi)[F^(P)_xyi - Gamma^pt]^+ - F-bar^(PA)_xyi[0.75 + 75 F^(X)_xy] | | 23 |
| (47) | Layer VI trace F-bar^(G)_i | dF-bar^(G)_i/dt = 750(1 - F-bar^(G)_i)[F^(G)_i - 0.5]^+ - F-bar^(G)_i(0.75 + 75 sum_{k≠i} f^(G)(F^(G)_k)) | | 24 |
| (48) | f^(G) | f^(G) = ([x]^+)^4 | | 24 |
| (49) | ITa trace T-bar_j | dT-bar_j/dt = 750(1 - T-bar_j)[T_j - 0.4]^+ - 0.75 T-bar_j | | 24 |
| (50) | PFC working memory C_j | dC_j/dt = 30[(1 - C_j)(1.5 I^(M) + T_j + 4 f^(C)(C_j)) - (C_j + 0.3)(1 + 0.35 sum_{k≠j} f^(C)(C_k))] | I^(M) in {0,1} | 24 |
| (51) | Sigmoid f^(C) | f^(C)(x) = x^8 / (x^8 + 0.6^8) | | 24 |
| (52) | Plan-to-indirect weight W^(PSI)_xyik | dW^(PSI)_xyik/dt = N-bar[500 q(B-bar^(SIL)_k, 0.35) [q(F-bar^(PA)_xyi, 0.5) - W^(PSI)_xyik]^+ - W^(PSI)_xyik] | N-bar: negative reinforcement; q: eq (16), not on these pages | 25 |
| (53) | Plan-to-direct weight W^(PSD)_xyik | dW^(PSD)_xyik/dt = (N[F-bar^(P)_xyi - W^(PSD)_xyik]^+ - 0.1(N + N-bar) W^(PSD)_xyik) q(B-bar^(SD)_k, 0.5) | | 25 |
| (54) | ITa-to-direct weight W^(TSD)_jk | dW^(TSD)_jk/dt = (N[T-bar_j - W^(TSD)_jk]^+ - 0.1(N + N-bar) W^(TSD)_jk) q(B-bar^(SD)_k, 0.5) | | 25 |
| (55) | PFC-to-layer VI weight W^(CG)_ji | dW^(CG)_ji/dt = (500 N[q(C_j, 0.5) - W^(CG)_ji]^+ - 0.1(N + N-bar) W^(CG)_ji) q(F-bar^(G)_i, 0.5) | printed with a rendering of the bracket on p. 25 | 25 |
| (56) | ITa-to-FEF plan (What-Where) weight W^(TP)_jxyi | dW^(TP)_jxyi/dt = (500 N[F-bar^(P)_xyi - W^(TP)_jxyi]^+ - 0.1(N + N-bar) W^(TP)_jxyi) q(T-bar_j, 0.5) | W^(TP) = 0 for Where-Where cells | 26 |

Equation (16), the signal function q and the note that q(x,a) mimics NMDA magnesium block (p. 17, p. 24), is cited but its definition is not on these pages. Eqs (5), (11), (12), (13), (14), (15) and Table 3-4 are referenced but not printed here. The text in full_text gives their definitions for the earlier segment.

## Parameters

Constants with a value on these pages. "Where" tells the equation.

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| threshold of S_xy signal | 0.25 | activity | 17 | (15), plan input |
| k^fpr (saccade-related) | 0.18 | | 17 | (15) |
| k^fpr (fixation-related) | 0.0 | | 17 | (15) |
| k^sfp (saccade-related) | 8 | | 17 | (15) |
| k^sfp (fixation-related) | 0.0 | | 17 | (15) |
| k^fpri, Where-Where zones (fixation, target) | 0.1 | | 17 | (18) |
| k^fpri, What-Where zone GCZo | 0.0 | | 17 | (18) |
| k^fpi (saccade-related) | 0.1 | | 17 | (18) |
| k^fpi (fixation-related) | 0.0 | | 17 | (18) |
| k^fop (saccade-related) | 0.0 | | 17 | (18) |
| k^fop (fixation-related) | 1.0 | | 17 | (18) |
| constant offset in (18) | 0.06 | | 17 | (18) |
| coefficient F^(X) in (18) | 5 | | 17 | (18) |
| coefficient of f^(P)(F^(P)_11m) in (18) | 5 | | 17 | (18) |
| threshold in [F^(O) - 0.6]^+ in (18) | 0.6 | | 17 | (18) |
| coefficient 1 in eq (18) lateral term | 1 | | 17 | (18) |
| constant offset in (23) | 0.3 | | 18 | (23) |
| coefficient F^(X) in (23) | 6 | | 18 | (23) |
| offset, (25) | 0.3 | | 18 | (25) |
| coefficient F^(X) in (25) | 6 | | 18 | (25) |
| coefficient of [F^(O) - 0.6]^+ in (25) | 10 | | 18 | (25) |
| rate constant in (21) | 125 | 1/time | 18 | (21) |
| offset in (21) | 0.6 | | 18 | (21) |
| thalamic gain in (22) | 1.5 | | 18 | (22) |
| thalamic threshold in (22) | 0.5 | | 18 | (22) |
| coefficient of q in (22) | 0.4 | | 18 | (22) |
| argument of q in (22) | 0.2 | | 18 | (22) |
| k^sfo (saccade-related) | 10 | | 18 | (22) |
| k^sfo (fixation-related) | 0 | | 18 | (22) |
| SC threshold in (22) | 0.4 | | 18 | (22) |
| sigmoid exponent in (24) | 10 | | 18 | (24) |
| sigmoid half-threshold in (24) | 0.4 | | 18 | (24) |
| rate in (26) | 500 | | 19 | (26) |
| saccade-initiation threshold in (26) | 0.6 | activity | 19 | (26) |
| decay in (26) | 10 | | 19 | (26) |
| rate in (27) | 30 | | 19 | (27) |
| tonic inhibition in (27), (30) | 0.58 | | 19 | (27), (30) |
| gain of [P_xy - 0.25] in (28) | 75 | | 19 | (28) |
| gain of f^(O) in (28) | 100 | | 19 | (28) |
| threshold in (28) | 0.25 | | 19 | (28) |
| constant in (29) | 1 | | 19 | (29) |
| gain in (29) | 20 | | 19 | (29) |
| threshold in (29) | 0.25 | | 19 | (29) |
| gain of N-bar S_xy in (30) | 10 | | 19 | (30) |
| constant term in (31) | 0.5 | | 20 | (31) |
| constant offset (31) | 1 | | 20 | (31) |
| constant 0.2 in (31), (36) | 0.2 | | 20 | (31), (36) |
| coefficient 0.8 in (31), (35), (36) | 0.8 | | 20 | (31), (35), (36) |
| rate in (32) | 100 | | 20 | (32) |
| coefficient 54 in (32) | 54 | | 20 | (32) |
| coefficient 80 in (32) | 80 | | 20 | (32) |
| rate in (33) | 50 | | 20 | (33) |
| gain in (33) | 70 | | 20 | (33) |
| threshold in (33) | 0.33 | | 20 | (33) |
| coefficient of T_j W^(TSD) in (33) | 8 | | 20 | (33) |
| coefficient of [V_k] in (33) | 2 | | 20 | (33) |
| coefficient in (33) | 1.17 | | 20 | (33) |
| coefficient of V_i sum in (33) | 2 | | 20 | (33) |
| rate in (34) | 30 | | 20 | (34) |
| gain of N-bar V_k in (34) | 10 | | 20 | (34) |
| coefficient in (34) | 0.17 | | 20 | (34) |
| rate in (35) | 100 | | 21 | (35) |
| constant in (35) | 0.77 | | 21 | (35) |
| coefficient of B^(STN) in (35) | 2 | | 21 | (35) |
| constant 1 in (35) | 1 | | 21 | (35) |
| coefficient of B^(SD) in (35) | 0.54 | | 21 | (35) |
| constant in (36) | 0.46 | | 21 | (36) |
| coefficient of B^(STN) in (36) | 0.25 | | 21 | (36) |
| rate in (37) | 25 | | 21 | (37) |
| constant in (37) | 0.016 | | 21 | (37) |
| gain in (37) | 10 | | 21 | (37) |
| threshold in (37) | 0.5 | | 21 | (37) |
| coefficient of B^(GPe) in (37) | 0.1 | | 21 | (37) |
| rate in (38) | 400 | | 21 | (38) |
| threshold in (38) | 0.47 | | 21 | (38) |
| coefficient of F^(G) in (38) | 0.5 | | 21 | (38) |
| v^(tonic), What-Where | 0.1 | | 22 | (38) |
| v^(tonic), Where-Where | 0.0 | | 22 | (38) |
| constant in (38) | 0.1 | | 21 | (38) |
| coefficient of GPi in (38) | 3.4 | | 21 | (38) |
| threshold in (38) | 0.2 | | 21 | (38) |
| rate in (40) | 0.25 | | 22 | (40) |
| habituation gain in (40) | 12.5 | | 22 | (40) |
| threshold in (40) | 0.4 | | 22 | (40) |
| rate in (41) | 750 | | 22 | (41) |
| threshold in (41) | 0.4 | | 22 | (41) |
| constants in (41) | 0.75, 75 | | 22 | (41) |
| rate in (43) | 750 | | 23 | (43) |
| threshold in (43) | 0.5 | | 23 | (43) |
| rate in (45) | 15 | | 23 | (45) |
| Gamma^pt, Where-Where | 0.4 | | 23 | (45), (46) |
| Gamma^pt, What-Where | 0.15 | | 23 | (45), (46) |
| decay in (45) | 0.75 | | 23 | (45) |
| coefficient in (46) | 75 | | 23 | (46) |
| rate in (47) | 750 | | 24 | (47) |
| exponent in (48) | 4 | | 24 | (48) |
| rate in (49) | 750 | | 24 | (49) |
| threshold in (49) | 0.4 | | 24 | (49) |
| rate in (50) | 30 | | 24 | (50) |
| coefficient of I^(M) in (50) | 1.5 | | 24 | (50) |
| coefficient of f^(C) in (50) | 4 | | 24 | (50) |
| lateral coefficient in (50) | 0.35 | | 24 | (50) |
| offset in (50) | 0.3 | | 24 | (50) |
| exponent in (51) | 8 | | 24 | (51) |
| half-threshold in (51) | 0.6 | | 24 | (51) |
| rate in (52) | 500 | | 25 | (52) |
| q arguments in (52) | 0.35, 0.5 | | 25 | (52) |
| rate in (55), (56) | 500 | | 25-26 | (55), (56) |
| decay coefficient in (53)-(56) | 0.1 | | 25-26 | (53)-(56) |
| q threshold in (53)-(56) | 0.5 | | 25-26 | (53)-(56) |
| dopamine burst N, dip N-bar | 1.0 | | 26 | reward and punishment |
| signal duration, reward and punishment | 100 | ms | 26 | Results |
| saccade-initiation threshold | 0.6 | activity | 26 | Results |
| SC signal threshold | 0.25 | activity | 26 | Results |
| visual input shift after saccade | 30 | ms | 26 | Results |
| featural update delay | 50 | ms | 26 | Results |
| trial spacing | 5 | s | 26 | Results |
| motivational input I^(M) | 1.0 | | 26 | Results |
| external visual input I*_xyj | 1.0 | | 26 | Results |
| internal ITa input I^(IT)_j | 1.0 | | 26 | Results |
| plan-to-output scale (rounded from 0.377) | 0.4 | | 26 | (22) |
| anterior IT to striatal scale (rounded from 7.858) | 8 | | 26 | (33) |
| GPi equilibrium targets (fitting) | 0.2, 0.5, 0.8 | activity | 25 | equilibrium fitting |

Count: about 130 constants on these pages (many repeated across equations). Table reproduces every constant printed with a value; duplicates across equations are listed once per equation.

Parameter table in full: Table 3 (reaction times) and Table 4 (electrophysiological sources) are cited on p. 28-29 and p. 31 but are not on these pages.

## Figures and tables

- Figure 7 (p. 26-27 referenced): activation dynamics for one typical plan-execute episode under hypotheses 1-14. Simulation.
- Figure 8 (p. 29): 22 model cell dynamics during the overlap task, panels A-U with equation numbers in caption; panels L-N show the trace variables F-bar. Simulation.
- Figure 9 (p. 29-31): 17 model cells against FEF recordings. 9A FEF visual cells (Schall et al., 1995a); 9B discriminating visuomovement cells (Schall & Bichot, 1998); 9C transient sensory-movement cells (Schall, 1991); 9D presaccadic cells; 9E postsaccadic cells; 9F sustained sensory-movement cells (Hanes et al., 1998); 9G preparatory set cells (Schall et al., 1995b). Data (reprinted) alongside simulation.
- Figure 10 (p. 31): BG and PNR-THAL cells. 10A GPe and GPi from Turner & Anderson (1997); 10B PNR-THAL (Schlag-Rey & Schlag, 1984); 10C STN (Wichmann et al., 1994). Data and simulation.
- Figure 11 (p. 31): SNr pause (Hikosaka & Wurtz, 1989, Fig. 10b, per the Figure 11 caption on PDF 47), SC burst (Munoz & Wurtz, 1995), PPC (Kalaska & Crammond, 1995), SC fixation cells (Munoz & Wurtz, 1993). Data and simulation.
- Table 3 (reaction times): cited p. 28-29 and p. 26; not on these pages.
- Table 4 (electrophysiological reports): cited p. 29; not on these pages.

## Simulations

1. Training: five tasks (saccade, fixation, overlap, gap, delay) learned in that order; one correct trial required before the next task. Inputs: fixation at (1,1) feature 1; target at (2,1) feature 2 from t = 200 ms; shift of visual field 30 ms after saccade initiation; reward N = 1.0 at 100 ms after initiation; punishment N-bar = 1.0. Reported: first-trial RT of saccade task 79 ms (fixation offset to saccade onset, t = 279 ms); distracter erroneous saccade at 361 ms in fixation task; gap task anticipatory saccade at t = 340 ms; delay task erroneous anticipatory saccade at t = 987 ms and correct saccade at t = 969 ms. Overlap: saccade at t = 559 ms. Final test: all tasks correct; RTs in Table 3. Parameter changes: none reported across training. The authors say the model learns faster than monkeys because of simulation settings (no distractors, no noise, unflagging motivational input, maximal between-task compatibility, high learning rate).
2. Visual discrimination: fixation feature at (0,2) and target feature at (2,2) present at t = 200 ms; response chosen at t = 402 ms toward the peripheral fixation-feature stimulus; choice RT in Table 3.
3. Countermanding: saccade task with a fixation light reappearing after a brief time as STOP; cancellation possible if STOP is not too late; mediated by indirect pathway.
4. Cell dynamics (overlap task) and comparisons with electrophysiology (Figures 8-11): model cell activations compared with published data. No new parameter values beyond the equations.

## Claims, predictions, limits

- The authors claim the model reproduces the activation patterns of 17 FEF, BG, PNR-THAL and SC cell types (p. 29-31) and learns the staged tasks through reinforcement learning of plans rather than responses (hypothesis 12, p. 29).
- Model learning is faster than monkeys; the authors attribute this to simulation choices (p. 29).
- Parameter insensitivity: rounding all parameters to one or two significant digits made no significant difference to learning or performance (p. 26).
- Model is noiseless; memory time is unlimited if recurrent excitation is strong and no other visual input occurs (p. 28).
- The GPe-STN projection is modelled as weak relative to GPe-GPi/SNr, against the view that GPe loss alone explains STN hyperactivity in Parkinson's (p. 20).
- Layer Vb cells in the model show visual and working-memory-like activity that the authors call epiphenomenal but consistent with non-motor SC-projecting layer V responses (Sommer & Wurtz, 2000), p. 30.
- The authors state that the gap-task version used differs from the express-saccade version (Fischer & Weber, 1993); their model learns anticipatory saccades in the gap task, which is not withheld by reward (p. 28).
- Hypothesis 12 and the traces are said to be interpreted as second messenger and cortico-striatal terminal processes (p. 22-23), supported by Berretta et al. (1997) for the indirect-pathway trace (p. 23) and cited for the direct-pathway plan trace (p. 22).

## Relations

- Builds on or cites as printed: Grossberg (1973) on on-centre off-surround normalization (p. 16, outside segment but cited p. 17); Grossberg (1982) habituative transmitter (p. 21); Grossberg (1971, 1982b) on working memory activation (p. 23-24); Sutton & Barto (1981) and Klopf (1982) for traces; Grossberg & Schmajuk (1987), Grossberg & Merrill (1992); Dominey et al. (1995), Houk et al. (1995), Fiala et al. (1996) for reinforcement traces (p. 21).
- Second messenger and trace citations: Hemart et al. (1995), Otani et al. (1999), Sung et al. (2001), Vezina & Kim (1999) (p. 21).
- Basal ganglia: Ljungberg et al. (1992) for dopamine burst and dip; Wickens et al. (1996); Jaeger et al. (1994) on weak SPN feedback inhibition (PDF pp. 19, 23); Kawaguchi et al. (1995), Kawaguchi (1997) on striatal interneuron habituation (p. 23); Berretta et al. (1997) for the plan-to-indirect trace in axon terminals (p. 22-23); Brown et al. (1999) for negative reinforcement signal (p. 25); Wilson et al. (1989) and Koos & Tepper (1999) for feedforward interneurons (p. 19).
- Cortical: Schall et al. (1995a) for ITa-FEF visual topography (p. 25); Lynch et al. (1994) for SC-FEF projection (p. 17); Chafee & Goldman-Rakic (2000) on frontal-parietal reciprocal excitation (p. 25).
- Contrast: Levy et al. (1997) and Wichmann & DeLong (1996) on GPe loss in Parkinson's (p. 20); Hassani et al. (1996) on STN lesions (p. 20).
- Simulation-method citations: Lo and Sherman (1994) for thalamic recurrent inhibition (p. 21); Mayer et al. (1984) for NMDA magnesium block mimicked by q (p. 24).
- Experimental sources: Hanes & Schall (1996), Burman & Bruce (1997), Hanes et al. (1998), Logan & Cowan (1984) (countermanding), Kalaska & Crammond (1995), Munoz & Wurtz (1993, 1995), Sommer & Wurtz (2000), Hikosaka & Wurtz (1983), Turner & Anderson (1997), Schlag-Rey & Schlag (1984), Wichmann et al. (1994), Kemel et al. (1988) (SNr-to-SC projections, p. 20).

## Forward and backward references

- Eqs (5) and (11) (ITa input T_j and SC activity S_xy) are referenced in eq (15) and in this segment; defined in an earlier part (see full_text).
- Eq (13) (layer VI arousal F_i^(G)) is referenced in eq (21); defined earlier (see full_text).
- Eq (14) (plan layer F^(P)_xyi) is referenced in eqs (18), (22), (33); defined earlier (see full_text).
- Eq (15) (the full plan-layer dynamics including the T_j and S_xy terms) is referenced in eqs (18), (22); defined earlier (see full_text).
- Eq (16) (signal function q) is used in eqs (22), (52)-(56); defined earlier (see full_text).
- Eq (12) (input layer F^(I)) is referenced on p. 30; defined earlier.
- Later parts depend on this segment's equations: the Results (Figures 7-11) apply eqs (14)-(56) directly. The Discussion (starting p. 32, next segment) refers to the fourteen hypotheses, which are stated in the earlier part of the paper. Table 3 and Table 4 are later.

## Page log

- page_view: p. 17 (PDF) — printed p. 16: continuation of plan-layer input (T_j, eq 15 terms), eq (18), eq (19), text on lateral inhibition and parameters k^fpr, k^sfp, k^fpri, k^fpi, k^fop.
- page_view: p. 18 — printed p. 17: eq (20), eqs (21)-(25), output cell definitions and sigmoid (24), parameters k^sfo.
- page_view: p. 19 — printed p. 18: eq (26), BG and PNR-THAL introduction, eqs (27)-(30) with SPN, dopamine burst and dip notation.
- page_view: p. 20 — printed p. 19: eqs (31)-(34), SPN and GPe equations, adaptive weight notation.
- page_view: p. 21 — printed p. 20: eqs (35)-(38), GPi, GPe, STN, PNR-THAL equations; GPe-STN weak relative to GPe-GPi argument.
- page_view: p. 22 — printed p. 21: eq (39), v^(tonic) text, thalamic winner-take-all, eq (40), second messenger introduction, eq (41).
- page_view: p. 23 — printed p. 22: eq (42), eq (43), eq (44), eq (45) and Gamma^pt values, eq (46) text.
- page_view: p. 24 — printed p. 23: eqs (47), (48), (49), (50), (51), working memory text.
- page_view: p. 25 — printed p. 24: eqs (52), (53), (54), (55); reinforcement signal descriptions; LTP and LTD text.
- page_view: p. 26 — printed p. 25: eq (56), simulation method, parameter fitting description starts.
- page_view: p. 27 — printed p. 26: Simulations, parameter fitting, rounding; Results start; Figure 7 callout; training description.
- page_view: p. 28 — printed p. 27: saccade, fixation, overlap (start) task walkthroughs.
- page_view: p. 29 — printed p. 28: overlap end, gap, delay, final test, visual discrimination start.
- page_view: p. 30 — printed p. 29: discrimination result, countermanding, adaptive weights note, Table 3-4 and Figure 8 callouts, cell dynamics illustration, reinforcement learning of plan activations, Figures 9-11 start.
- page_view: p. 31 — printed p. 30: Figure 9 cell comparisons, 9A-9G text.
- page_view: p. 32 — printed p. 31: Figure 10 and 11 comparisons, Discussion heading and first lines of "General issues".

Pages 17-26 were read at 200 dpi (equation pages); pages 27-32 at 130 dpi. No bibliography on this segment.

## Segment check

Counted: 39 numbered equations on PDF pp. 17-26 (eqs 18 to 56, one row each in the Equations table; all present, none added). Printed section headings on pp. 16-31 are covered by the Sections list. Page log has a line for every page 17 to 32 (16 lines, none added).

Checked against page images (h-21 = PDF p. 21, h-25 = PDF p. 25): eqs 35, 36, 37, 38, 52, 53, 54, 55 (eight rows, every term, sign and index as printed). No corrections needed. Parameters checked on the same images: rate 100 and constant 0.77 in eq (35), coefficient 10 and threshold 0.5 in eq (37), 0.1 decay in eq (37). All match.

Not checked as images: figure descriptions (Figures 9-11) and the remaining equation pages (PDF pp. 17-20, 22-24, 26). Figure claims were checked against the text layer only, so they carry no image verification here.

Corrections: none.
