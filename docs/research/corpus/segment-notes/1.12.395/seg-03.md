# Dranias, Grossberg and Bullock (2007), MOTIVATOR. Segment 3 of 4: PDF pages 41 to 60

## Scope

PDF pages 41 to 60 (printed pages 40 to 59). Printed headings covered: 2.6.5 Reversal Trials, 2.6.6 SVD Task: Alternation, 2.6.7 SVD-FSS Task: Cue Preference and Revaluation (all on PDF 41 to 43), Figures 20 and 21, 3 Discussion with 3.1 (3.1.1 to 3.1.5), 3.2 (3.2.1 to 3.2.3), 3.3 (3.3.1 to 3.3.3), 3.4 Predictions and Discussion, and 4 Mathematical Equations and Parameters with 4.1 (4.1.1 to 4.1.3), 4.2 (4.2.1 to 4.2.4), 4.3 (4.3.1 to 4.3.9) through Eq. (26) on PDF 60. No bibliography pages are in this segment.

This part finishes the simulation results of the SVD tasks (reversal, alternation, and SVD-FSS satiety shift), states the paper's comparisons with rival models, and gives the numbered STM, MTM and input equations for the active cells: ITA, ORB, AMYG, LH_in, LH_gus, LH_out, RHIN, MORB, VS, PPTN/LDT, SD. The adaptive timing and dopamine equations begin at the end of the segment (Eqs. 23 to 26); the rest of the dopamine and LTM system is in segment 4.

## Content by section

2.6.5 Reversal Trials (PDF 41, printed 40). Thirty trials are simulated, Fig. 19 (in segment 2). Trials 1 to 10 reinforce CS1+US1; trials 11 to 30 reinforce CS2+US1. LTM weights between AMYG, ITA and ORB plateau within 5 to 10 trials. The text says the dopamine bursts to the US are suppressed over 5 to 10 trials, which it ties to ORB-to-SD learning of the expected reward time. On unrewarded trials 11, 12, 14 and 19, the model picks CS1- and dopamine dips and arousal bursts occur. The dips and bursts lower the ITA-to-AMYG and AMYG-to-ORB LTM weights. From trial 20 the CS2+ choice is reliable, and an ITA differential response to CS2+ over CS1- emerges from ORB top-down input. US1 LTM weights change little.

2.6.6 SVD Task: Alternation (PDF 41 to 42, printed 40 to 41). Thirty trials: 15 of CS1+US1, then 15 of CS2+US2. Fourteen of the first fifteen discriminations are correct. After the change at trial 16, one perseveration error occurs. The text says it comes with a dopamine dip that decays the dopamine-gated LTM weights (cites Eqs. 8, 9, 36, 37). Behavior then alternates. Fig. 20 (PDF 42) shows the traces.

2.6.7 SVD-FSS (PDF 41 to 44, printed 40 to 43). Ten extinction trials, five "before" and five "after" satiety. Before: drive inputs unsated, DRIVE and GUS set to 4 and 1 respectively (p. 44). After: US1-specific satiety, GUS habituation 0.4 and DRIVE 2 (caption, Fig. 21); text gives satiated drives 2.2 with input vector [2.2, 4, 4, 2.2]. LTM is held fixed for all ten trials. The model first prefers CS2 (initial conditions), then prefers CS1 after the satiety step. Fig. 21 (PDF 43) shows the ORB, LH_out, AMYG, ITA and cortical dopamine traces.

3 Discussion (PDF 44, printed 43 to 44). Introductory paragraph. The authors say the model simulates blood pressure, saccadic reaction times, learning, extinction, reversal, choice and cell responses; lesion consequences are in a companion article (Grossberg, Bullock and Dranias, 2008).

3.1.1 Blood Pressure Response (PDF 45, printed 44). The model reproduces dynamic neural antecedents of systolic BPRs in CS and US tasks (Nakamura et al., 1992) and the conditionability of BPRs (Braesicke et al., 2005). Predictions: BPR magnitude tracks reward magnitude; BPR expression (not learning) is DA-independent, via glutamatergic ITA or AMYG to LH to medulla (Fig. 8). The authors propose BPR as a measure of affect after ventral pallidal or 6-OHDA lesions (Smith and Berridge, 2005).

3.1.2 Influence of Satiety on Value (PDF 45, printed 44). Devaluation in CS-FSS and US-FSS replicates behavior and neuron data (Rolls et al., 1986; Scott et al., 1995; Critchley and Rolls, 1996; Rolls et al., 1999). Model AMYG, LH and ORB cells respond less to sated food than to unsated food (Rolls et al., 1986; Nishijo et al., 1988a). Hatfield et al. (1996) is cited for devaluation of a CS. The SVD-FSS shift matches Baxter et al. (2000). Predictions for SVD-FSS (Fig. 21): AMYG cells respond to drive value (Fig. 11d); ITA suppression tracks the chosen stimulus (Fig. 17g, 21e); dopamine burst magnitude tracks drive value (Fig. 21f); ORB shows automatic, cue-selective, outcome-specific reduction (Fig. 21b). The text says the same parameters "allowed the model to fit neural activity" in these tasks.

3.1.3 Saccade Latency (PDF 45 to 46, printed 44 to 45). FEF targeting (Bichot et al., 2001; Schall and Thompson, 1999; Sato et al., 2001); target salience (Lauwereyns et al., 2002; Roesch and Olson, 2004); dorsal striatal role in incentive saccades (Corbit et al., 2001; Brown et al., 2004). Prediction: part of the RT difference for large and small rewards comes from Pavlovian stimulus-outcome associations. Fig. 3b reproduction is an SVD-FSS simulation. Saccades come from ORB activity, a cumulative spike counter and a race to threshold (Sec. 2.3.3, Sec. 4.6.2).

3.1.4 Learning and Memory Results (PDF 46, printed 45). CS task replicates exponential learning and extinction (Fig. 15). The authors say the model matches discrete-time Rescorla-Wagner (Wagner et al., 1980) in diminishing returns with reward size, and goes beyond it for overshadowing and interstimulus-interval effects (Grossberg, 1972b). SVD: the model qualitatively matches Jagadeesh et al. (2001); discrimination is learned faster than reversal; ITA responses separate within 10 trials. Reversal perseveration is explained as past CS-US learning that persists until dopamine-dip-gated decay erodes it (Fig. 19f; cites Rolls et al., 1996 for similar errors). A later response can be reinforced by dopamine bursts. FSS-induced cue shift is replicated (Malkova et al., 1997; Fig. 21), attributed to US devaluation with automatic CS revaluation.

3.1.5 Neurophysiological Results (PDF 46, printed 45). Figs. 3 to 6 show cell temporal profiles. Recordings from the SVD task are sparse, so SVD cell profiles (Figs. 17, 21) are predictions based on the CS and US parameters (Figs. 12, 14). RHIN cells are reported to resemble ITA cells but to be more strongly modulated by reward level (Xiang and Brown, 1999; Mogami and Tanaka, 2006; Parker and Gaffan, 1998). Padoa-Schioppa and Assad (2006) are cited as support for the object-value reading of ORB and MORB.

3.2 Theoretical and Experimental Comparisons (PDF 47, printed 46). 3.2.1 Opponent properties of LH: Ono et al. (1986a) identify "opposite" and "specific" LH neurons. Model LH_out cells match opposite cells. Specific cells are predicted to correspond to LH_gus and LH_in (Figs. 12, 14). 3.2.2 Approach and avoidance: ON and OFF channels in AMYG, ORB and LH link homeostasis to approach and avoidance (Thorpe et al., 1983; Ono et al., 1986a; Muramoto et al., 1993; Paton et al., 2006). 3.2.3 Ventral striatum: the authors argue against Berridge's view that VS-VP is the source of affective valuation (Reynolds and Berridge, 2002; Zahm, 1999; Pecina and Berridge, 1996). Predicted BPR dissociation from hedonic behavior after VS/VP lesions.

3.3 Alternative Models (PDF 47 to 48, printed 46 to 47). Dayan (2001): an augmented TD model with a hard-wired evaluator, a stimulus area and a separate ventral striatum. The authors say the evaluator's areas are unspecified, TD predicts DA bursts spreading to intermediate times (not seen in data), and TD omits AMYG-LH interactions and collapses AMYG-ORB. Brown et al. (1999) realized prediction-error calculation without TD, using spectral timing (Grossberg and Merrill, 1992, 1996; Grossberg and Schmajuk, 1999; Fiala et al., 1996). Niv et al. (2005) called the Fiorillo et al. (2003) uncertainty response an averaging artifact; the authors cite Fiorillo et al. (2005) and Tan and Bullock (2008a, 2008b) against that reading.

3.3.1 LH models (PDF 48 to 49, printed 47 to 48). Conover and Shizgal (1994; Conover et al., 1994): series and convergence models of LH valuation with separate appetitive and aversive channels, close to the paper's Fig. 2a and gated dipole drive circuit (Grossberg, 1972b; Sec. 2.1.3).

3.3.2 Instrumental models (PDF 49, printed 48). Busemeyer, Townsend and Stout (2002): decision model without synaptic learning, limited to non-Pavlovian choice. Frank and Claus (2006): SVD-FSS needs an extra training session after satiety, which the authors say contradicts automatic devaluation (Malkova et al., 1997), and their model has no real-time neural output.

3.3.3 Neurophysiological ORB models (PDF 50, printed 49). Deco and Rolls (2005): five classes of OFC cells (sensory, reward, motivational sensory-intermediate, error, rule). Authors' objections: the model reverses in one trial whereas animals take up to ten (Rolls and Baylis, 1994; Rolls et al., 1996); BG lesions impair reversal (Ferry et al., 1999); and it does not explain how irrelevant learning is blocked. The MOTIVATOR answer is attentional feedback (Fig. 8), adaptive weights (Eqs. 6, 7) and BG error signals (Eqs. 20 to 33). Reversal in MOTIVATOR takes 10 to 15 trials (Fig. 20; Jagadeesh et al., 2001; Critchley and Rolls, 1996).

3.4 Predictions and Discussion (PDF 50 to 51, printed 49 to 50). Predicted cell types for SVD-FSS and CS-FSS, which the authors say have not been run in primates. Predictions: LH opposite-cell rebounds come from a DA dip that disinhibits an arousal burst (Figs. 16, 18); AMYG cells show rebounds too (Fig. 16); SNc/VTA DA matters for cortex and BG learning, not AMYG-LH learning (Fig. 8); BPR magnitude tracks hunger (Fig. 11); US value is a nonlinear sum of taste-drive LH_out cells (Fig. 7); DA dips in extinction release an arousal burst in both LH specific cell types (Fig. 16); ITA enhancement in SVD depends on lateral ORB projections (Fig. 8).

4.1 Modeling framework (PDF 51, printed 50). Three equation types: STM (neurons), MTM (habituative transmitters), LTM (weights). Integrated with MATLAB fourth-order Runge-Kutta; time step 0.00033. 4.1.1: single compartment membrane equation (Eq. 1), rescaled so leak reversal is 0 and excitatory reversal is 1; inhibitory reversal is neuron-specific (Owens and Kriegstein, 2002). Three STM forms: shunting, additive, attentive shunting (Gove et al., 1995; Grossberg, 1973, 1988). 4.1.2: MTM transmitter G (Eq. 5; Grossberg, 1972b, 1980). 4.1.3: LTM by activity-gated outstar (Eq. 6; Grossberg, 1968) and instar (Eq. 7; Grossberg, 1976); DA-gated outstar and instar (Eqs. 8, 9) with bursts D1 and dips D2 (Brown et al., 1999, 2004; Schultz, 2007).

4.2 Inputs (PDF 52 to 54, printed 51 to 53). 4.2.1 VIS: CS1, CS2, CS3 (CS1 default with US1, CS2 with US2, CS3 with either). 4.2.2 GUS: four tastes (fatty, salty, sweet, umami; Scott et al., 1995; Torii et al., 1998). Food vectors US1 = [1, 0, 0, 1] and US2 = [1, 1, 0, 0]; habituates completely after 25 or 150 trials (Eq. 35). 4.2.3 Drive: sugar, protein, salt and fat drives; satiety after 25 ingestions in devaluation trials, 150 otherwise. 4.2.4 Arousal: alpha1 = 0.5 normally; a dopamine dip D2 below 0.2 triggers a sixteen-fold arousal burst. The authors say the path from DA dip to LH arousal is not modeled, but amygdala inactivation (Papini, 2003; Nakamura et al., 1987) and disinhibition (Zahm, 2000) are suggested.

4.3.1 ITA (PDF 54, printed 53). Eq. 10: attentive shunting, bottom-up visual input C_j, top-down ORB input O^L_ji.

4.3.2 ORB (PDF 54 to 55, printed 53 to 54). Eq. 11: object-value cells driven by ITA, modulated by AMYG through LTM W^AO; opponent inhibition between appetitive and aversive channels (Hosokawa et al., 2004; Amaral and Price, 1984).

4.3.3 AMYG (PDF 55 to 56, printed 54 to 55). Eq. 12: US-specific appetitive/aversive categories driven by LH_out drive input W^HA, modulated by ITA (W^IA) and RHIN (W^RA), with recurrent excitation f and recurrent inhibition g (Eqs. 13, 14) giving a winner-take-all choice (Nishijo et al., 1988a, 1988b).

4.3.4 LH_in (PDF 56, printed 55). Eq. 15: additive gated-dipole input cells driven by metabolic M_si, arousal alpha1 and LH_out feedback (Karadi et al., 1992).

4.3.5 LH_gus (PDF 56, printed 55). Eq. 16: taste-driven drive cells multiplying the habituating transmitter Y_si and taste input.

4.3.6 LH_out (PDF 57, printed 56). Eq. 17: opponent output, driven by LH_gus and AMYG top-down LTM W^AH, with off-surround inhibition from AMYG and LH_gus (Ono et al., 1986a; Grossberg 1972b, 1982, 1984; Olson and Grossberg, 1998).

4.3.7 RHIN (PDF 57 to 58, printed 56 to 57). Eq. 18: reward-selective multimodal cells (Parker and Gaffan, 1998) driven by ITA and GUS, with MORB modulation. The learned weights W^IR and W^GR are not treated; the text says they "could be done" with Carpenter and Grossberg (1991).

4.3.8 MORB (PDF 58, printed 57). Eq. 19: consumption-value cells (Tremblay and Schultz, 2000a, 2000b; Small et al., 2007) driven by RHIN and modulated by AMYG via W^AM.

4.3.9 BG (PDF 58 to 60, printed 57 to 59). Brown et al. (1999) VS, SD, PPTN/LDT and SNc/VTA. VS matrix cells (Eq. 20) driven by ORB and AMYG via W^OV. PPTN/LDT P1 and P2 (Eqs. 21, 22) with net LH_gus and VS input and a slow after-hyperpolarization. SD cells (Eqs. 23, 24) with adaptively timed rates beta_g, driven by ORB and gated by Ca2+ (Eqs. 25, 26; Fiala et al., 1996). The text says the SD inhibition suppresses DA bursts at expected reward and produces dips when reward is omitted.

## Architecture and mechanisms

Each mechanism and its page. Shunting on-center off-surround with attentive gain (PDF 52, Eq. 4). Additive STM (PDF 52, Eq. 3). Medium-term habituative transmitter (PDF 52, Eq. 5). Outstar and instar LTM (PDF 53, Eqs. 6, 7). Dopamine-gated outstar and instar with burst D1 and dip D2 (PDF 53, Eqs. 8, 9). Visual categories ITA with ORB feedback (PDF 54). Appetitive and aversive ORB channels (PDF 55). AMYG recurrent winner-take-all (PDF 56, Eqs. 13, 14). LH gated-dipole opponent (PDF 56 to 57, Eqs. 15 to 17). Taste habituation gating (PDF 56, Eq. 16). RHIN and MORB reward channels (PDF 57 to 58). VS, PPTN/LDT, SD and SNc/VTA loop (PDF 59 to 60). Arousal burst triggered by D2 below 0.2 (PDF 54). Race-to-threshold FEF saccades (Eq. 46) are not in this segment.

## Equations

Labels as printed. Transcribed from the text layer and checked against the page images for PDF 52 and 54 to 60; Eq. 1 and Eqs. 6 to 9 (PDF 51 and 53) rest on the text layer.

| Label as printed | What it defines | Equation transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Single-compartment membrane equation | C_m dV/dt = -(V-E_leak) g_leak - (V-E_excite) g_excite - (V-E_inhibit) g_inhibit | V, C_m, g, E | 51 |
| (2) | Shunting STM | (1/tau) dV_i/dt = -V_i + (1-V_i) E_i - (C+V_i) I_i | V_i, E_i, I_i, C, tau | 52 |
| (3) | Additive STM | (1/tau) dV_i/dt = -V_i + E_i - I_i | V_i, E_i, I_i, tau | 52 |
| (4) | Attentive shunting STM | (1/tau) dV_i/dt = -V_i + (1-V_i)(D_i(1+M_i)) - (C+V_i)(sum_{k!=i} D_k + sum_{k!=i} M_k) | D, M, C | 52 |
| (5) | MTM transmitter G | dG/dt = (1-G) - G[V]^+ | G, [V]^+ | 52 |
| (6) | Activity-gated outstar | eps dW_jk/dt = S_j (T_k - W_jk) | W, S_j, T_k, eps | 53 |
| (7) | Activity-gated instar | eps dW_jk/dt = T_k (S_j - W_jk) | W, S_j, T_k, eps | 53 |
| (8) | DA-gated outstar | eps dW_jk/dt = S_k [(A+D1)(T_j - W_jk) - (B+D2) W_jk] | W, S_k, T_j, A, B, D1, D2 | 53 |
| (9) | DA-gated instar | eps dW_jk/dt = T_k [(A+D1)(S_j - W_jk) - (B+D2) W_jk] | W, S_j, T_k, A, B, D1, D2 | 53 |
| (10) | ITA activity | (1/10) dI_j/dt = -I_j + (1-I_j)(6 C_j (1 + 2 sum_i O^L_ji)) - (0.2+I_j)(9 sum_{k!=j} C_k + 17 sum_{k!=j,i} O^L_ki) | I_j, C_j, O^L | 54 |
| (11) | ORB activity | (1/50) dO^L_ji/dt = -O^L_ji + (1-O^L_ji)(0.1[I_j]^+ (1 + 160 sum_r W^AO_jri [A_ri]^+)) - (O^L_ji)(2 sum_{k!=j} sum_r W^AO_kri [A_ri]^+ + 0.2 sum_{k!=j} [I_k]^+ + 50 sum_{l!=i} [O^L_jl]^+) | O^L, I, A, W^AO | 55 |
| (12) | AMYG activity | (1/50) dA_ri/dt = -A_ri + (1-A_ri)(sum_s W^HA_sri [H^O_si]^+ (0.3 + 13 sum_j W^IA_jri [I_j]^+ + 13 sum_t W^RA_tri [R_t]^+) + 150 f(A_ri)) - (0.2+A_ri)(0.25 sum_{u!=r} sum_s W^HA_usi [H^O_si]^+ + 250 sum_{u!=r} g(A_ui)) | A, H^O, I, R, W | 55 |
| (13) | Recurrent excitation f | f(A) = 0 if A<=0; A^2 if 0<A<=0.025; A^2 exp(-1000(A-0.025)) if A>0.025 | A | 56 |
| (14) | Recurrent inhibition g | g(A_ui) = 0 if A_ui<=0; A_ui^2 if A_ui>0 | A_ui | 56 |
| (15) | LH_in activity | (1/50) dH^I_si/dt = -H^I_si + 0.05 M_si + 0.25 alpha1 + 0.35 [H^O_si]^+ | H^I, M, alpha1, H^O | 56 |
| (16) | LH_gus activity | (1/50) dH^G_si/dt = -H^G_si + 5 Y_si [H^I_si]^+ (1 + 0.6 W^GH_msi X_m G_m) | H^G, Y, H^I, W^GH, X, G | 56 |
| (17) | LH_out activity | (1/50) dH^O_si/dt = -H^O_si + (1-H^O_si)(1.75 [H^G_si]^+ (1 + 1.75 sum_r W^AH_sri [A_ri]^+)) - (1+H^O_si)([H^G_S]^+ + 0.25 sum_{u!=s} [H^G_ui]^+ + 0.5 sum_{u!=s} sum_r W^AH_rui [A_ri]^+) | H^O, H^G, A, W^AH | 57 |
| (18) | RHIN activity | (1/10) dR_t/dt = -R_t + (1-R_t)((0.4 sum_j W^IR_jt [I_j]^+ + 5 sum_k W^GR_mt G_m)(1 + 2 sum_i [O^M_ti]^+)) - (0.2+R_t)(3 sum_{u!=t} sum_j W^IR_ju [I_j]^+ + 5 sum_{u!=t} sum_m W^GR_mu X_m G_m + 6 sum_{u!=t} sum_i [O^M_ui]^+) | R, I, G, X, O^M, W | 57 |
| (19) | MORB activity | (1/50) dO^M_ti/dt = -O^M_ti + (1-O^M_ti)(0.02 [R_t]^+ (1 + 200 sum_r W^AM_tri [A_ri]^+)) - (O^M_ti)(6 sum_{u!=t} sum_r W^AM_rui [A_ri]^+ + 0.2 sum_{u!=t} [R_u]^+ + 15 sum_{j!=i} O^M_tj) | O^M, R, A, W^AM | 58 |
| (20) | VS matrix activity | (1/50) dV_ri/dt = -V_ri + (1-V_ri)(20(sum_j W^OV_rji [O^L_ji]^+ + [A_ri - 0.1]^+)) | V, O^L, A, W^OV | 59 |
| (21) | PPTN/LDT first activity | (1/50) dP1/dt = -P1 + (1-P1)(2.5 [sum_s (H^G_s1 - H^G_s2)]^+ + sum_i sum_r V_ri + 40) - 1500 (1+P1) [P2]^+ | P1, P2, H^G, V | 59 |
| (22) | PPTN after-hyperpolarization | dP2/dt = -P2 + (1-P2)[P1]^+ | P2, P1 | 59 |
| (23) | SD activity | (1/beta_g) dB_jg/dt = -B_jg + (1-B_jg)(2.5 [O^L_j1 - 0.03]^+) | B, beta_g, O^L | 60 |
| (24) | SD rate parameter | beta_g = 10/(30g - 23), g = 1 to 60 | beta_g, g | 60 |
| (25) | Ca2+ conductance | (1/5) dG_jg/dt = -4 G_jg + (5 - G_jg) h(B_jg) | G, B | 60 |
| (26) | Step function h | h(B) = 1 if B - 0.2 > 0; 0 if B - 0.2 <= 0 | B | 60 |

Twenty-six rows. Eq. (22) has no printed rate constant on the page.

## Parameters

Each value is on the page shown. "Used in" names the equation.

- dt = 0.00033, MATLAB fourth-order Runge-Kutta. PDF 51. Integration of all equations.
- Excitatory reversal potential scaled to 1, leak to 0. PDF 51. Eq. 1 rescaling.
- tau = 50 for all STM equations except ITA and SD. PDF 52. Eqs. 2 to 4.
- tau = 10 for ITA. PDF 52. Eq. 10.
- C in {0, 0.2, 1}. PDF 52. Eq. 2.
- US1 food vector [1, 0, 0, 1]. PDF 53. GUS input.
- US2 food vector [1, 1, 0, 0]. PDF 53. GUS input.
- GUS habituation complete after 25 or 150 trials. PDF 54. Eq. 35.
- Satiety after 25 ingestions (devaluation) or 150 otherwise. PDF 54. Drive decay.
- alpha1 = 0.5 (normal arousal). PDF 54. Eq. 15.
- Arousal burst multiplies arousal input by 16. PDF 54. Eq. 15.
- Arousal burst threshold D2 = 0.2. PDF 54. Sec. 4.2.4.
- Eq. 10 rate 1/10; coefficients 6, 2, 9, 17, 0.2. PDF 54.
- Eq. 11 rate 1/50; coefficients 0.1, 160, 2, 0.2, 50. PDF 55.
- Eq. 12 rate 1/50; coefficients 0.3, 13, 13, 150, 0.25, 250. PDF 55.
- Eq. 13 threshold 0.025; exponent 1000. PDF 56.
- Eq. 15 rate 1/50; coefficients 0.05, 0.25, 0.35. PDF 56.
- Eq. 16 rate 1/50; coefficients 5 (text p. 56 says 4), 0.6. PDF 56.
- Eq. 17 rate 1/50; coefficients 1.75 (driving), 1.75 (modulatory), 0.25, 0.5. PDF 57.
- Eq. 18 rate 1/10; coefficients 0.4 (text says 0.5), 5, 2, 3, 5, 6, 0.2. PDF 57.
- Eq. 19 rate 1/50; coefficients 0.02, 200, 6 (text p. 58 says 4), 0.2, 15. PDF 58.
- Eq. 20 rate 1/50; coefficients 20, threshold 0.1. PDF 59.
- Eq. 21 rate 1/50; coefficients 2.5, 40 (arousal), 1500. PDF 59.
- Eq. 23 coefficients 2.5, threshold 0.03. PDF 60.
- Eq. 24 beta_g = 10/(30g - 23), g = 1 to 60. PDF 60.
- Eq. 25 rate 1/5; coefficients -4 and 5 (the 5 is the upper bound on G). PDF 60.
- Eq. 26 threshold 0.2. PDF 60.

Not printed on these pages: the learning rate epsilon (Eqs. 6 to 9), the generic A and B of Eqs. 8 and 9, the inhibitory reversal potential E_inhibit (neuron-specific), C_m and g_leak, the fixed weights W^GH (Eq. 16; described as one-to-one). The RHIN learned weights W^IR and W^GR are not given (Sec. 4.3.7). Eq. 22 has no printed rate.

Count of parameter bullets in this section: 27.

## Figures and tables

- Figure 20 (PDF 42): alternation of the SVD task, panels a to g; simulation. Inputs are 30 alternation trials, first 15 CS1+US1 then CS2+US2. Reports saccade target, blood pressure, DA, ORB, AMYG and LH output traces.
- Figure 21 (PDF 43): SVD-FSS satiety shift, panels a to f; simulation. Inputs are drive vectors before and after satiety, five trials each. Reports ORB, LH_out, AMYG, ITA and cortical DA preference traces. Caption says the shift follows selective satiation with no added reinforcement.

Tables: the only table is the equation table above. No parameter table in these pages.

## Simulations

- SVD reversal (Sec. 2.6.5, PDF 41; Fig. 19 on another segment): 30 trials, first 10 CS1+US1, last 20 CS2+US1. Reported: perseveration, dopamine dips and arousal bursts on trials 11, 12, 14, 19; LTM decay from ITA to AMYG and AMYG to ORB; ITA differential response from trial 20.
- SVD alternation (Sec. 2.6.6, PDF 41 to 42; Fig. 20): 30 trials, 15 CS1+US1 then 15 CS2+US2 from trial 16. Reported: 14 of 15 correct in the first phase; one perseveration error after the change; alternation thereafter.
- SVD-FSS (Sec. 2.6.7, PDF 41 to 44; Fig. 21): 10 extinction trials, LTM fixed, five before and five after US1-specific satiety. Reported: CS2 preference before satiety, CS1 preference after; ORB CS1 activity falls to about 0 and CS2 rises to about 0.75; cortical DA falls from about 2 to about 1.2.

## Claims, predictions, limits

Authors' claims on these pages are in Section 3.1 to 3.4 (summarised above). Limits they state: no neural or BPR data for SVD-FSS; MOTIVATOR reverses in 10 to 15 trials, not one; RHIN learning not treated; the DA-dip-to-arousal pathway not modeled in detail (Sec. 4.2.4). The authors say they want more recording of LH specific cells during learning and extinction (Sec. 3.2.1).

## Relations

Builds on or cites: Grossberg (1968, 1972b, 1976, 1980, 1982, 1984); Grossberg and Merrill (1992, 1996); Grossberg and Schmajuk (1999); Brown, Bullock and Grossberg (1999, 2004); Fiala, Grossberg and Bullock (1996); Gove et al. (1995); Carpenter and Grossberg (1991); Amaral and Price (1984); Karadi et al. (1992); Tremblay and Schultz (2000a, 2000b). Contrasts with: Dayan (2001) TD model; Niv et al. (2005); Fiorillo et al. (2003, 2005); Tan and Bullock (2008a, 2008b) (support); Busemeyer, Townsend and Stout (2002); Frank and Claus (2006); Deco and Rolls (2005); Conover and Shizgal (1994); Reynolds and Berridge (2002). Empirical comparisons: Jagadeesh et al. (2001), Malkova et al. (1997), Baxter et al. (2000), Rolls et al. (1986), Critchley and Rolls (1996).

## Forward and backward references

- Eqs. 8 and 9 (this segment) are used in Sec. 2.6.6 (PDF 41), which also cites Eqs. 36, 37 (defined in Eqs. 36 to 42, PDF 63 to 65; these are in segment 4).
- Eqs. 6, 7 are cited in Sec. 3.3.3 (PDF 50) as the adaptive weight rules.
- "Equations (20 to 33)" are cited at PDF 50 for BG learning; Eqs. 20 to 26 are on this segment, Eqs. 27 to 33 are later (PDF 61 to 62).
- Symbols used here and defined later: D1, D2 (Eqs. 32, 33, PDF 62); Y_si (Eq. 34, PDF 62); X_m (Eq. 35, PDF 62); W^AO, W^HA, W^IA, W^RA, W^AH, W^AM, W^OV (Eqs. 36 to 42, PDF 63 to 65); Y_jg, Z_jg (Eqs. 27, 44, PDF 61 and 65); S1, S2 (Eqs. 28, 29, PDF 61); alpha3 (Eq. 46, PDF 66). These locations come from the existing whole-document note; I did not check them in full_text.
- Later parts are said to depend on this segment's STM and gating equations for the dopamine loop (Eqs. 27 to 33) and the LTM rules (Eqs. 36 to 42).
- The Sec. 3.1.2 claim that the same parameters "allowed the model to fit neural activity" refers to parameters in Sec. 4 (this segment and segment 4).

## Page log

page_view: p. 41 — Sec. 2.6.5 reversal (30 trials; CS1+US1 then CS2+US1; unrewarded CS1- on trials 11, 12, 14, 19), 2.6.6 alternation start, 2.6.7 SVD-FSS intro (10 extinction trials, 5 before, 5 after). Printed 40.
page_view: p. 42 — Fig. 20 alternation, panels a to g, with caption. Printed 41.
page_view: p. 43 — Fig. 21 SVD-FSS, panels a to f, with caption opening. Printed 42.
page_view: p. 44 — Fig. 21 caption tail; 2.6.7 method (drives [2.2, 4, 4, 2.2], GUS 0.4, drive 2 for US1 satiety); start of Sec. 3 Discussion. Printed 43.
page_view: p. 45 — Sec. 3.1.1 blood pressure, 3.1.2 satiety and SVD-FSS predictions. Printed 44.
page_view: p. 46 — Sec. 3.1.3 saccade latency end, 3.1.4 learning and memory, 3.1.5 neurophysiology start. Printed 45.
page_view: p. 47 — Sec. 3.1.5 end, 3.2.1 opponent LH, 3.2.2 approach and avoidance, 3.2.3 VS/VP. Printed 46.
page_view: p. 48 — Sec. 3.3 Dayan TD model and Brown et al. (1999) timing; Niv et al. critique. Printed 47.
page_view: p. 49 — Sec. 3.3.1 Conover and Shizgal; 3.3.2 Busemeyer et al. and Frank and Claus. Printed 48.
page_view: p. 50 — Sec. 3.3.3 Deco and Rolls; MOTIVATOR's reversal account; start of 3.4. Printed 49.
page_view: p. 51 — Sec. 3.4 predictions end; Sec. 4 header; 4.1 framework (dt 0.00033, RK4); Eq. 1. Printed 50.
page_view: p. 52 — Eqs. 2 to 5; tau = 50 and ITA tau = 10; C in {0, 0.2, 1}; 4.1.3 start. Printed 51.
page_view: p. 53 — Eqs. 6 to 9 (outstar, instar, DA-gated); 4.2.1 VIS and 4.2.2 GUS start (US1, US2 vectors). Printed 52.
page_view: p. 54 — 4.2.2 end, 4.2.3 drive (25 or 150 ingestions), 4.2.4 arousal (0.5; 16-fold; D2 < 0.2); 4.3.1 ITA with Eq. 10 (rate 1/10; 6, 2, 9, 17, 0.2). Printed 53.
page_view: p. 55 — Eq. 11 (ORB; rate 1/50; 0.1, 160, 2, 0.2, 50), Eq. 12 (AMYG; rate 1/50; 0.3, 13, 13, 150, 0.25, 250). Printed 54.
page_view: p. 56 — Eqs. 13 (f, threshold 0.025, exponent 1000) and 14 (g); 4.3.4 Eq. 15 (0.05, 0.25, 0.35); 4.3.5 Eq. 16 (5 and 0.6; text 4). Printed 55.
page_view: p. 57 — Eq. 17 (LH_out; 1.75, 1.75, 0.25, 0.5); 4.3.7 RHIN Eq. 18 (0.4 driving, text 0.5; 5, 2, 3, 5, 6, 0.2); W^IR and W^GR not treated. Printed 56.
page_view: p. 58 — Eq. 19 (MORB; 0.02, 200, 6 in equation, 4 in text, 0.2, 15); 4.3.9 BG start. Printed 57.
page_view: p. 59 — Eq. 20 (VS; 20, threshold 0.1); Eq. 21 (PPTN P1; 2.5, 40, 1500); Eq. 22 (P2). Printed 58.
page_view: p. 60 — Eq. 23 (SD; 2.5, threshold 0.03); Eq. 24 (beta_g = 10/(30g - 23), g = 1 to 60); Eq. 25 (Ca2+ conductance; rate 1/5, -4, 5); Eq. 26 (step h, threshold 0.2). Text runs on to PDF 61. Printed 59.

Bibliography pages: none in this segment (the reference list begins on PDF 68).

## Uncertain

- Eq. 16 coefficient (5 in the equation, 4 in the text on p. 56).
- Eq. 18 coefficient (0.4 equation, 0.5 text) and the driving term 5 sum W^GR G_m with no X_m (text p. 57 has X_m G_m).
- Eq. 19 AMYG off-surround coefficient (6 equation, 4 text).
- Eq. 22 has no printed rate constant.
- The DA-dip-to-arousal pathway is not modeled in detail (PDF 54, Sec. 4.2.4); the arousal burst is imposed by the D2 threshold.

## Segment check

Counted: 26 numbered equations (Eqs. 1 to 26) on PDF 51 to 60; every one has a row in the table. Parameter tables: none on these pages. Figures: 20 (PDF 42) and 21 (PDF 43). Printed headings: all listed in Scope are present in the segment text. Pages 41 to 60 all have a Page log line (20 lines, no gaps). No pages were missing, so none were added.

Added: nothing to the equation table, parameter list or figure list.

Checked against the page images (pages 43, 56, 57, 58, 60 rendered and read, plus the text layer for the rest): Eqs. 13 to 19 and 23 to 26 transcribed correctly, including the flagged coefficients (Eq. 16 image shows 5 Y_si, text 4; Eq. 18 driving term 5 sum W^GR G_m with no X_m; Eq. 19 inhibitory 6 in the equation, 4 in the text). Eqs. 1 to 12, 20 to 22 were checked against the text layer only. Fig. 21 b(1) ORB CS1 falls to about 0 and CS2 rises to about 0.75; f(1) cortical DA falls from about 2 to about 1.2. Both match the simulation description.

Corrected:
- Sec. 2.6.7 "GUS and DRIVE set to 4 and 1 (p. 44)" changed to "DRIVE and GUS set to 4 and 1 respectively (p. 44)". Old order gave GUS = 4; page text says DRIVE = 4, GUS = 1.
- Parameter "GUS habituation complete after 25 or 150 trials. PDF 53" changed to PDF 54; that sentence is on PDF 54.
