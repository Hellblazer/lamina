# S10 cognitive-emotional

Built from nine paper extracts read whole (`papers/1.12.366.md`, `1.12.373.md`, `1.12.341.md`, `1.12.351.md`, `1.12.379.md`, `1.12.381.md`, `1.12.388.md`, `1.12.395.md`, `1.12.412.md`), the two round 1 part reports (`spec-r1-S10-cognitive-emotional-2026-12-15`, parts 1 and 2), the cross-subsystem notes, and lamina's code. Locators give the extract file and its printed page or section. [excerpt] marks a claim that rests on a search excerpt, and [inferred] marks a judgement.

## 1. Scope

This subsystem computes how sensory category activity acquires value. An object category excites a value category (amygdala, lateral hypothalamus), the value category excites object-value cells (orbitofrontal cortex), and a dopamine signal from a pedunculopontine and striosomal circuit gates the learning of those pathways. It also covers the basal ganglia gate that releases a planned saccade through the thalamus and the frontal eye field.

The boundary runs as follows. Object categories (ITa, ITp) belong to S06. The orienting and reset signal that the 1982 model raises on mismatch belongs to S07. Working memory of list items and the prefrontal storage the gate holds open belong to S08. Spectral timing of the striosomal and hippocampal delays belongs to S11, and this subsystem takes its outputs as an interface. The saccade generator and the FEF output layers belong to S13, and the laminar thalamocortical loop belongs to S14.

Acetylcholine is listed here as an incoming modulatory signal. S14 assigns the nucleus basalis ACh release to layer 5, which reduces the afterhyperpolarization there and so acts as a vigilance gate (S14 sec 1 and its interface row "Nucleus basalis ACh to layer 5"; 1.12.348 eq 28, sec 2.8). S10 owns the source; no S10 paper prints an ACh equation [inferred from the S10 extracts read].

## 2. Model lineage

| Order | Model (paper, tumbler) | Year | What it adds | Later status |
| --- | --- | --- | --- | --- |
| 1 | CogEM originals: Grossberg 1971, 1972a, 1972b, 1975; Grossberg and Levine 1987 (Applied Optics) | 1971 to 1987 | Conditioned reinforcer, incentive, gated dipole | Not held. Cited by 1.12.366 and 1.12.395 (`1.12.395.md` §8) |
| 1a | Grossberg and Schmajuk 1987, the READ circuit, Psychobiology 15(3):195-240 (1.12.369; 1.12.370 is a second scan) | 1987 | The recurrent gated dipole with constants (eqs 4 to 17: A 1, B .005, C .00125, D, E, F, L 20, G .5, H .005, K .025, M .05), the transmitter law dy/dt = B(1 - y) - C S y with mu = 0 (eq 2), and conditioned reinforcer LTM gated by S_k (eqs 14, 15). No dynamics for the CogEM sensory, incentive or motivational stages; those are prose (`papers/1.12.369.md` §2, §3) | The dipole and transmitter forms restated by 1.12.366 and 1.12.395. The signal g of eqs 6 to 9 and I, J and the S_k amplitude are unprinted, so no figure is reproducible from the print (§9 item 9) |
| 2 | Grossberg 1982, Processing of expected and unexpected events (1.12.366) | 1982 | Gated dipole with transmitter gates, expectation E = S Z, rebound threshold, drive representation, sigmoid signal, polyvalent cell | Mechanisms restated in later papers. Its transmitter gate is stated in words only, so later printed gates replace it |
| 3 | Brown, Bullock, Grossberg 1999, dopamine burst and dip (1.12.412) | 1999 | Striosomal spectral timing, D and D-bar, N+ and N- as the reward signals, PPTN and SNc | Incorporated in words into MOTIVATOR (`1.12.395.md` §2.1.2, p.16). MOTIVATOR's own SNc equations differ (§4 below) |
| 4 | TELOS, Brown, Bullock, Grossberg, basal ganglia saccade gating (1.12.388) | 2003 (title page, final revision 14 August 2003); 2004 in other extracts | Direct and indirect SPN gating of the FEF plan layer and of the thalamus; N and N-bar; learning rules eqs 52 to 56 | Revision of CAS/CNS TR 2000-023, with a short version Brown et al. 2000 (`1.12.388.md` §8). Summarised in 1.12.351 (Fig 41) |
| 5 | MOTIVATOR, Dranias, Grossberg, Bullock, TR CAS/CNS-2007-020 (1.12.395) | 2007 | Full value, drive, incentive and dopamine model: habituative transmitters, D1 and D2 gated LTM, PPTN and SNc, adaptively timed SD cells, Ca2+ state, LH gated dipole, FEF race | No held paper replaces it. pART (1.12.379) cites it and draws its wiring without equations. Companion article (2008) not held |
| 6 | Grossberg 2013 ART review, Neural Networks 37 (1.12.373) | 2013 (catalog 2012) | Review. Prints four general equations | Not a model. The S10 and S15 reports call it a 2012 book (§9) |
| 7 | Franklin and Grossberg, nSTART (1.12.381) | 2016 online, 2017 in print | Trace and delay conditioning, hippocampal spectrum with Now Print, BDNF, habituated OFC and sensory gates | Refines START and adds BDNF (`1.12.381.md` §8). Its spectrum is S11 material |
| 8 | Grossberg 2018, pART (1.12.379) | 2018 | Unified prefrontal macrocircuit with the Reward Expectation Filter | Review with no equations. Builds on MOTIVATOR, BBG and nSTART |
| 9 | Grossberg 2019, SOVEREIGN2 (1.12.341) | 2019 | CogEM macrocircuit as a wiring diagram (Fig 11A) | Review with no equations |
| 10 | Grossberg 2021, attention review (1.12.351) | 2021 | TELOS summary (Fig 41); resonance classes including cognitive-emotional resonance (Table 1) | Review with three general equations |

## 3. Circuit

The stages below follow MOTIVATOR, which is the recommended source (§4). TELOS and BBG add the basal ganglia and striosome detail that MOTIVATOR states only in words.

Object and gustatory input. ITa object categories I_j receive binary visual input C_j (eq 10, p.53). RHIN gustatory categories R_t receive gustatory input G_m and feedback from MORB (eq 18, p.56). Both project to the amygdala through adaptive weights (eqs 38, 39).

Value categories. Lateral hypothalamus has three layers. LH_in (eq 15, p.55) takes the drive input M and the arousal alpha1. LH_gus (eq 16, p.55) is gustatory and gated by the habituative transmitter Y (eq 34). LH_out (eq 17, p.56) is a gated dipole whose opponent outputs drive the blood pressure readout. The amygdala value category A (eq 12, p.54) is recurrent through f (eq 13) and g (eq 14), and it receives LH_out through W^AH, ITa through W^IA and RHIN through W^RA.

Object-value cells. Lateral orbitofrontal cells O^L (eq 11, p.54) combine ITa and amygdala input. Medial orbitofrontal cells O^M (eq 19, p.57) combine RHIN and amygdala input. Both project to the ventral striatum and to FEF.

Ventral striatum, PPTN and SNc. Ventral striatum V (eq 20, p.58) receives O^L through W^OV. PPTN P1 (eq 21, p.58) receives gustatory LH, V and a tonic term, and P2 (eq 22) is its after-hyperpolarization. The SD striosomal cells B, G, Y (eqs 23 to 27, pp.59 to 60) carry an adaptively timed delay with rates beta_g. SNc output S1 (eq 28, p.60) is excited by PPTN and inhibited by the SD cells. S2 (eq 29) is its slow average. The burst N1 and dip N2 (eqs 30, 31, p.61) feed D1 and D2 (eqs 32, 33) into the amygdala, orbitofrontal and MORB learning sites.

Arousal burst. When the dip D2 falls below 0.2, the LH arousal alpha1 is multiplied by 16 (`1.12.395.md` §4, p.53). This is the nonspecific reset of the 1982 model.

Motor output. FEF cells F_j (eq 46, p.65) accumulate O^L and I_j with noise and reach a saccade at 0.3. The blood pressure component B (eq 44, second use) and BPR = 120 + B (eq 45) are an output with no feedback.

Basal ganglia gate (TELOS). Plan cells in FEF layers II/III/Va (eq 14, p.15 of 1.12.388) feed the SPN direct and indirect channels (eqs 27 to 34). GPe, SNr and GPi close the loop (eqs 31, 32, 35, 36). The STN enters the thalamic loop (eqs 35, 36) but has no term in the SC loop (eqs 31, 32). The thalamic cell V_k (eq 38) is disinhibited by GPi and drives FEF layer Vb output (eq 22). Layer VI primes this gate through C_j (eq 50, PFC working memory with I^M 0 or 1). The SC loop runs through the same classes with G symbols (eqs 27 to 32).

Dopamine timing (BBG). Striosomal rates r_j (eq 10, p.15 of 1.12.412) feed a spectrum x_ij (eq 9), then G_ij (eq 11) and Y_ij (eq 12). The gated sum [G Y - Gamma_S]+ inhibits D (eq 5) and trains Z (eq 13). N+ and N- (eqs 7, 8) are rectified deviations of D from D-bar.

Hippocampal and BDNF circuit (nSTART). Sensory cortex S (eq 2) and OFC O (eq 7) are habituated by S_m (eq 6) and O_m (eq 13). Hippocampal R (eqs 16, 17) is a sum of doubly gated spectral outputs h_ij (eq 18). BDNF B_O (eq 12) and B_H (eq 27) gate the OFC weights (eqs 8 to 11). Now Print N (eq 25) is a rectified rise of A not matched by E (eq 26).

Mechanisms of 1982. Gated dipole on and off channels with transmitter Z and gated signal T = S Z (§§12 to 14). Expectation E_i = sum_j S_j Z_ji (eq 10). Polyvalent cells fire only when cue and drive inputs are both active (§31). Orienting subsystem with nonspecific arousal burst (§14, §16). The 1982 paper's eqs 1 to 8 are Pearce-Hall and Rescorla-Wagner learning rules, which are not built here.

## 4. Equations of record

The stack builds from MOTIVATOR (1.12.395) for every stage it prints. The reasons are that it is the only held model that prints the value and drive stages, the D1 and D2 outputs to those stages, and the dopamine-gated LTM laws together, and that it is the reference the later papers cite. [inferred] For the basal ganglia gate the recommended source is TELOS (1.12.388) eqs 27 to 56. For the timing spectrum the recommended source is S11's material.

Shunting membrane (MOTIVATOR, p.51). Eq 2: `(1/tau) dV_i/dt = -V_i + (1 - V_i) E_i - (C + V_i) I_i`, with C = 0, 0.2 or 1 by neuron class. Eq 4 (attentive shunting): `(1/tau) dV_i/dt = -V_i + (1 - V_i)(D_i (1 + M_i)) - (C + V_i)(sum_{k != i} D_k + sum_{k != i} M_k)`. Eq 3 (additive): `(1/tau) dV_i/dt = -V_i + E_i - I_i`.

Habituative transmitter (MOTIVATOR, pp.51, 61). Eq 5: `dG/dt = (1 - G) - G [V]+`. Eq 34: `dY_si/dt = (1 - Y_si) - 1.2 Y_si [H^I_si]+`. Eq 35: `200 dX_m/dt = 0.01 (1 - X_m) - G_m X_m`. The READ dipole of Grossberg and Schmajuk 1987 prints the same mu = 0 law: eq 2, `dy/dt = B(1 - y) - C S y`, with B = .005 and C = .00125 in Figs 13 to 17 (1.12.369 eq 2, p.200; §4).

Outstar and instar, no dopamine (MOTIVATOR, p.52). Eq 6: `eps dW_jk/dt = S_j (T_k - W_jk)`. Eq 7: `eps dW_jk/dt = T_k (S_j - W_jk)`.

Dopamine-gated outstar and instar (MOTIVATOR, p.52). Eq 8: `eps dW_jk/dt = S_k [(A + D1)(T_j - W_jk) - (B + D2) W_jk]`. Eq 9: `eps dW_jk/dt = T_k [(A + D1)(S_j - W_jk) - (B + D2) W_jk]`.

Object categories (MOTIVATOR, p.53). Eq 10: `(1/10) dI_j/dt = -I_j + (1 - I_j)(6 C_j (1 + 2 sum_i O^L_ji)) - (0.2 + I_j)(9 sum_{k != j} C_k + 17 sum_{k != j, i} O^L_ki)`.

Object-value cells (MOTIVATOR, p.54). Eq 11: `(1/50) dO^L_ji/dt = -O^L_ji + (1 - O^L_ji)(0.1 [I_j]+ (1 + 160 sum_r W^AO_jri [A_ri]+)) - (O^L_ji)(2 sum_{k != j} sum_r W^AO_kri [A_ri]+ + 0.2 sum_{k != j} [I_k]+ + 50 sum_{l != i} [O^L_jl]+)`.

Amygdala (MOTIVATOR, pp.54 to 55). Eq 12: `(1/50) dA_ri/dt = -A_ri + (1 - A_ri)(sum_s W^HA_sri [H^O_si]+ + 0.3 + 13 sum_j W^IA_jri [I_j]+ + 13 sum_t W^RA_tri [R_t]+ + 150 f(A_ri)) - (0.2 + A_ri)(0.25 sum_{u != r} sum_s W^HA_usi [H^O_si]+ + 250 sum_{u != r} g(A_ui))`. Eq 13: `f(A) = 0 if A <= 0; A^2 if 0 < A <= 0.025; A^2 exp(-1000 (A - 0.025)) if A > 0.025`. Eq 14: `g(A) = 0 if A <= 0; A^2 if A > 0`.

LH (MOTIVATOR, pp.55 to 56). Eq 15: `(1/50) dH^I_si/dt = -H^I_si + 0.05 M_si + 0.25 alpha1 + 0.35 [H^O_si]+`. Eq 16: `(1/50) dH^G_si/dt = -H^G_si + 5 Y_si [H^I_si]+ (1 + 0.6 W^GH_msi X_m G_m)`. Eq 17: `(1/50) dH^O_si/dt = -H^O_si + (1 - H^O_si)(1.75 [H^G_si]+ (1 + 1.75 sum_r W^AH_sri [A_ri]+)) - (1 + H^O_si)([H^G_si]+ + 0.25 sum_{u != s} [H^G_ui]+ + 0.5 sum_{u != s} sum_r W^AH_rui [A_ri]+)`.

Taste and object-value in RHIN and MORB (MOTIVATOR, pp.56 to 57). Eq 18: `(1/10) dR_t/dt = -R_t + (1 - R_t)((0.4 sum_j W^IR_jt [I_j]+ + 5 sum_m W^GR_mt G_m)(1 + 2 sum_i [O^M_ti]+)) - (0.2 + R_t)(3 sum_{u != t} sum_j W^IR_ju [I_j]+ + 5 sum_{u != t} sum_m W^GR_mu X_m G_m + 6 sum_{u != t} sum_i [O^M_ui]+)`. Eq 19: `(1/50) dO^M_ti/dt = -O^M_ti + (1 - O^M_ti)(0.02 [R_t]+ (1 + 200 sum_r W^AM_tri [A_ri]+)) - (O^M_ti)(6 sum_{u != t} sum_r W^AM_rui [A_ri]+ + 0.2 sum_{u != t} [R_u]+ + 15 sum_{j != i} O^M_tj)`.

Ventral striatum and PPTN (MOTIVATOR, p.58). Eq 20: `(1/50) dV_ri/dt = -V_ri + (1 - V_ri)(20 (sum_j W^OV_rji [O^L_ji]+ + [A_ri - 0.1]+))`. Eq 21: `(1/50) dP1/dt = -P1 + (1 - P1)(2.5 [sum_s (H^G_s1 - H^G_s2)]+ + sum_i sum_r V_ri + 40) - 1500 (1 + P1)[P2]+`. Eq 22: `dP2/dt = -P2 + (1 - P2)[P1]+`.

Striosomal delay cells (MOTIVATOR, pp.59 to 60). Eq 23: `(1/beta_g) dB_jg/dt = -B_jg + (1 - B_jg)(2.5 [O^L_j1 - 0.03]+)`. Eq 24: `beta_g = 10/(30 g - 23)`, g = 1 to 60. Eq 25: `(1/5) dG_jg/dt = -4 G_jg + (5 - G_jg) h(B_jg)`. Eq 26: `h(B) = 1 if B - 0.2 > 0; 0 otherwise`. Eq 27: `dY_jg/dt = (1 - Y_jg) - 40 [G_jg Y_jg - 0.2]+`.

Dopamine (MOTIVATOR, pp.60 to 61). Eq 28: `(1/50) dS1/dt = -S1 + (1 - S1)(10 [P1 - 0.03]+ + alpha2) - (0.1 + S1)(sum_g sum_j Z_gj [G_jg Y_jg - 0.2]+)`. Eq 29: `(1/5) dS2/dt = S1 - S2`. Eq 30: `N1 = [S1 - S2 - 0.02]+`. Eq 31: `N2 = [S2 - S1 - 0.02]+`. Eq 32: `(1/3) dD1/dt = -D1 + 20 N1`. Eq 33: `(1/3) dD2/dt = -D2 + 20 N2`.

LTM from amygdala and object categories (MOTIVATOR, pp.62 to 63). Eq 36: `(1/5) dW^AO_rji/dt = [O^L_ji]+ ((D1 + 0.01)([A_ri]+ - W^AO_rji) - (D2) 2 W^AO_rji)`. Eq 38: `(1/5) dW^IA_jri/dt = [I_j]+ ((D1 + 0.01)([A_ri]+ - W^IA_jri) - (D2) 2 W^IA_jri)`. Eq 39 (RHIN to amygdala) and eq 41 (amygdala to MORB) have the same form. Eq 37: `(8/1) dW^HA_rsi/dt = [A_ri - 0.027]+ ([H^O_si]+ - W^HA_rsi)`. Eq 40: `(8/1) dW^AH_sri/dt = [A_ri - 0.027]+ ([H^O_si]+ - W^AH_sri)`.

LTM from VS (MOTIVATOR, p.64). Eq 42: `(1/10) dW^OV_jri/dt = V_ri [N1 (2.5 O^L_ji - W^OV_jri) - 0.2 N2 W^OV_jri]`.

Adaptive timing weights (MOTIVATOR, p.64). Eq 44 (first use): `(1/300) dZ_jg/dt = [G_jg Y_jg - 0.2]+ (N1 - Z_jg N2)`. The text cites this law as eq 43, and eq 43 is not printed (§9). The number 44 is printed a second time for the blood pressure variable: `dB/dt = -B + 15 sum_i [H^O_si - (1/4) sum_{s=1..4} H^O_si]+`, with `BPR = 120 + B` (eq 45).

FEF race (MOTIVATOR, p.65). Eq 46: `10 dF_j/dt = -F_j + 4 [O^L_j1]+ + [I_j]+ + alpha3 + eps_j`. A saccade is made when F_j exceeds 0.3.

Basal ganglia gate (TELOS, pp.18 to 25; eqs 27 to 56 read from renders). Eq 27: `dG^SD_xy/dt = 30[(1 - G^SD_xy) G^SDE_xy - (G^SD_xy + 0.58) G^SDI_xy]`. Eq 28: `G^SDE_xy = N + 75[P_xy - 0.25]+ + 100 sum_i f^O(F^O_xyi)`. Eq 30: `dG^SI_xy/dt = 30[(1 - G^SI_xy) 10 Nbar S_xy - (G^SI_xy + 0.58)]`. Eq 31: `dG^GPe_xy/dt = 30[0.5(1 - G^GPe_xy) - (G^GPe_xy + 1)(0.2 + 0.8[G^SI_xy]+)]`. Eq 32: `dG^SNr_xy/dt = 100(1 - G^SNr_xy) - (G^SNr_xy + 1)(54[G^SD_xy]+ + 80[G^GPe_xy]+)`. Eq 33: `dB^SD_k/dt = 50[(1 - B^SD_k)(70 sum_xyi [F^P_xyi - 0.33]+ W^PSD_xyik + 8 sum_j T_j W^TSD_jk + N + 2[V_k]+) - (B^SD_k + 0.58)(1 + 1.17(sum_xyi F^P_xyi + 2 sum_i V_i))]`. Eq 34: `dB^SI_k/dt = 30[(1 - B^SI_k)(70 sum_xyi W^PSI_xyik [F^P_xyi - 0.33]+ + 10 Nbar [V_k]+) - (B^SI_k + 0.58)(1 + 0.17 sum_xyi [F^P_xyi]+)]`. Eq 35: `dB^GPi_k/dt = 100[(1 - B^GPi_k)(0.77 + 2[B^STN]+) - (B^GPi_k + 1)(0.54[B^SD_k]+ + 0.8[B^GPe_k]+)]`. Eq 38: `dV_k/dt = 400[(1 - V_k)(0.5[F^G_k - 0.47]+ + f^V(V_k) + v^tonic) - (V_k + 0.1)(0.2 + 3.4[B^GPi_k - 0.2]+ + sum_{i != k} f^V(V_i) V^X_i)]`. Eq 40: `dV^X_k/dt = 0.25(1 - V^X_k) - 12.5 V^X_k [V_k - 0.4]+`. Learning, eq 52: `dW^PSI/dt = Nbar[500 q(Bbar^SIL_k, 0.35)[q(Fbar^PA_xyi, 0.5) - W^PSI]+ - W^PSI]` (outer bracket nesting checked on the render only). Eq 53: `dW^PSD/dt = (N[Fbar^P_xyi - W^PSD]+ - 0.1(N + Nbar) W^PSD) q(Bbar^SD_k, 0.5)`. Eq 55: `dW^CG_ji/dt = (500 N[q(C_j, 0.5) - W^CG_ji]+ - 0.1(N + Nbar) W^CG_ji) q(Fbar^G_i, 0.5)`. The FEF plan and output equations (eqs 1 to 26) belong to S13.

Dopamine burst and dip (BBG, pp.14, 15). Eq 5: `(1/tau_D) dD/dt = -D + (1 - D)[[P - Gamma_P]+ W_PD + I_D] - (D + h_D) sum_ij [G_ij Y_ij - Gamma_S]+ Z_ij`. Eq 6: `(1/tau_Dbar) dDbar/dt = D - Dbar`. Eq 7: `N+ = [D - Dbar - Gamma_N]+`. Eq 8: `N- = [Dbar - D - Gamma_N]+`. Eq 11: `dG_ij/dt = alpha_G (B_G - G_ij) f_G(x_ij - Gamma_G) - beta_G G_ij`, with f_G a step that is 0 for x < 0 and 1 for x > 0. Eq 12: `dY_ij/dt = alpha_Y (1 - Y_ij) - beta_Y [G_ij Y_ij - Gamma_Y]+`. Eq 13: `dZ_ij/dt = alpha_z [G_ij Y_ij - Gamma_S]+ (-Z_ij + gamma_S (N+ - N-))`.

Nowprint and burst in nSTART (pp.67, 68). Eq 25: `N = [A - E - 0.04]+`. Eq 26: `dE/dt = 40(-E + A)`. Eq 24: `dz_ij/dt = 2 g_ij(-z_ij + 2N)`.

Sigmoid and rebound (1982, pp.539, 547). Eq 9: `Off = A B J (dI - A) / ((A + I + J)(A + I))`, printed for linear signals. Eq 12: rebound iff `dI > g(I, J)`. Eq 13: `g(I, J) = [A - I(I + J) + (A + I^2)^(1/2) [A + (I + J)^2]^(1/2)] / (2I + J)`. Sigmoid signal, in the text at p.547: `f(w) = w^2 / (1 + w^2)`.

### Lineage tables for the laws that differ between papers

Habituative transmitter.

| Paper, tumbler, locator | Printed form | Mu term |
| --- | --- | --- |
| 1982, 1.12.366, §13 pp.537 to 538 | No equation. Transmitter production constant, reduced by feedback; gate T = S Z | none |
| 2013 review, 1.12.373, eq 2 p.3 | `dy/dt = H (K - y) - L f(x) y`; mass-action "may be more complex" | none |
| 2019 attention review, 1.12.351, eq 2 p.202 | Same as 1.12.373 eq 2 | none |
| MOTIVATOR, 1.12.395, eqs 5, 34, 35 pp.51, 61 | `dG/dt = (1 - G) - G [V]+`; `dY = (1 - Y) - 1.2 Y [H^I]+` | 0 in all uses |
| TELOS, 1.12.388, eq 40 | `dV^X/dt = 0.25 (1 - V^X) - 12.5 V^X [V - 0.4]+` | 0 |
| nSTART, 1.12.381, eqs 5, 22 p.65, p.67 | `dN/dt = 0.5 (1 - N) - 2.5 f_N(N) N`; `dy/dt = 0.5 (1 - y) - 10 f(x) y` | 0 |
| KG14 eq 7 and ARTPHONE eqs 4 to 6 (r2 notes; 1.12.330, 1.12.311, not re-read here) | `lambda x + mu x^2` | nonzero |
| Kit, `Kernels.habituativeRate` (Kernels.java:46) and `Habituated` (Habituated.java:12) | `eps (1 - z) - z (lambda s + mu s^2)` | present |

Recommended form: MOTIVATOR eq 5 with eps 1 and mu 0, using the eq 34 lambda 1.2 for the LH gate [inferred]. The reason is that the value model prints it, the three later models print the same shape with mu 0, and the kit reproduces it exactly when mu is 0. The mu term does not come from any S10 paper. It enters from the KG14 and ARTPHONE lineage (S07 and S15 material).

Instar and outstar.

| Paper, locator | Printed form |
| --- | --- |
| 1976 I, 1.12.278 eq 6 (r2 notes) | `dz/dt = (-z + Theta_i) x_2j`. Decay scales with the input |
| 2013 review, 1.12.373, eqs 3, 4 p.3 | Outstar `dz_ij/dt = M f_i(x_i) [h_j(x_j) - z_ij]`; instar `dz_ij/dt = M f_j(x_j) [h_i(x_i) - z_ij]`. No competition |
| MOTIVATOR, 1.12.395, eqs 6, 7 p.52 | `eps dW = S_j (T_k - W)` (outstar); `eps dW = T_k (S_j - W)` (instar). No competition |
| KG14 eq 12 (cited by Kit `InstarLaw`, InstarLaw.java:14) | `dW_ij/dt = a g(C_j) [(1 - W_ij) d x_i - h W_ij sum_{k != i} x_k]`. Has a competition term |
| nSTART, 1.12.381, eqs 8 to 11, 15, 24 pp.66, 67 | Outstar with linear sampling gates `f_S + B_O`, `0.1 A + B_O`, `0.5 H + B_O`, `0.5 f_S`, and `2 g (-z + 2N)` |
| Kit `OutstarLaw` (OutstarLaw.java:13, gate at line 99) | `dM = a2 g(C_j) (Y_i - M)`, with g a Hill of a rectified upper gate |

Recommended form: MOTIVATOR eqs 6 and 7 for the non-dopamine sites, with the Kit `OutstarLaw` form for a Hill gate [inferred]. The kit's instar does not match either MOTIVATOR eq 7 or 1.12.373 eq 4, because it has a competition term. Neither MOTIVATOR eq 7 nor the printed instar of 1.12.373 is the instar in the kit, so a build that uses MOTIVATOR's instar needs a new law record.

Dopamine-gated LTM.

| Paper, locator | Printed form | Decay on dip |
| --- | --- | --- |
| MOTIVATOR eqs 8, 9, p.52 | `eps dW = S_k [(A + D1)(T_j - W) - (B + D2) W]` | (B + D2) W |
| MOTIVATOR eqs 36, 38, 39, 41, pp.62 to 63 | `(1/5) dW = [X]+ ((D1 + 0.01)([A]+ - W) - D2 2 W)` | 2 D2 W, no B |
| MOTIVATOR eq 42, p.64 | `(1/10) dW = V [N1 (2.5 O - W) - 0.2 N2 W]` | 0.2 N2 W |
| MOTIVATOR eq 44 (Z), p.64 | `(1/300) dZ = [G Y - 0.2]+ (N1 - Z N2)` | Z N2 |
| BBG eq 2, p.13 | `(1/tau) dW = S [N+ (W_max - W) - beta N- W]` | beta N- W |
| BBG eq 13, p.15 | `dZ = alpha_z [G Y - Gamma_S]+ (-Z + gamma_S (N+ - N-))` | gamma_S N- |
| TELOS eqs 52, 53, 55 (pp.18 to 25) | Eq 53 `(N[...]+ - 0.1 (N + Nbar) W) q(...)`; eq 55 `(500 N[...]+ - 0.1 (N + Nbar) W) q(...)` | 0.1 (N + Nbar) W |
| nSTART eq 24, p.67 | `dz = 2 g (-z + 2N)` | 2 g z |

Recommended form: MOTIVATOR eq 8 with the (B + D2) decay, because MOTIVATOR's own eqs 36 to 41 state 2 D2 W and the text does not resolve the two. The base rate B is not printed in any paper, so the choice needs the companion article or a calibration [inferred].

Dopamine burst and dip, the Now Print signal.

| Paper, locator | Printed form | Threshold | Slow mean |
| --- | --- | --- | --- |
| BBG eqs 5 to 8, pp.14 | D with inhibition from striosomes; Dbar = low-pass of D (tau 4); N+ = [D - Dbar - Gamma_N]+; N- = [Dbar - D - Gamma_N]+ | Gamma_N = 0 | Dbar, tau 4 |
| MOTIVATOR eqs 28 to 31, pp.60 to 61 | S1 with alpha2 tonic and Z G Y inhibition; S2 with tau 5; N1 = [S1 - S2 - 0.02]+; N2 = [S2 - S1 - 0.02]+ | 0.02 (prose 0.0175) | S2, tau 5 |
| TELOS eqs 52 to 56 (p.18 to 25) | Learning signals N (burst) and Nbar (dip) of 1.0 for 100 ms | not stated | not stated |
| nSTART eqs 25, 26, p.68 | N = [A - E - 0.04]+ with E = 40 (-E + A) | 0.04 | E, rate 40 |

Recommended form: MOTIVATOR eqs 28 to 31 for the value build, since it gives both bursts and dips into the D1 and D2 that the value sites read [inferred]. The three papers disagree on what drives the dip. In MOTIVATOR the dip is the slow mean S2 exceeding the fast signal S1. In BBG the dip is Dbar exceeding D, with Dbar a low-pass of the same D. nSTART has one rectified term, N = [A - E - 0.04]+, with no dip output.

Ca2+ spike.

| Paper, locator | Printed form |
| --- | --- |
| BBG eqs 11, 12, pp.15 | `dG = alpha_G (B_G - G) f_G(x - Gamma_G) - beta_G G`, f_G a step at x = 0; `dY = alpha_Y (1 - Y) - beta_Y [G Y - Gamma_Y]+` |
| MOTIVATOR eqs 25 to 27, pp.59 to 60 | `(1/5) dG = -4 G + (5 - G) h(B)`, h a step at B = 0.2; `dY = (1 - Y) - 40 [G Y - 0.2]+` |

Recommended form: MOTIVATOR eqs 25 to 27, which is driven by the delay cell B and is the form that connects to its SD timing [inferred]. BBG drives it from a spectrum variable x.

Shunting membrane.

| Paper, locator | Printed form |
| --- | --- |
| 1982 eq 9, p.539 | Linear rebound; no membrane equation printed |
| 2013 review eq 1, 2019 attention review eq 1 (1.12.373 p.3, 1.12.351 p.201) | `dx/dt = -A x + (B - C x)[I + sum f y D z] - (E + F x)[J + sum g Y G Z]` |
| MOTIVATOR eqs 2, 4 p.51 | `(1/tau) dV = -V + (1 - V) E - (C + V) I`; attentive form with D and M |
| nSTART eq 1 p.64 | `C dV/dt = (V+ - V) g+ + (V- - V) g- + (Vp - V) gp` |
| TELOS eqs 5, 27 to 38 | `a (1 - x) E - b (x + c) I` |

Recommended form: MOTIVATOR eq 2, which has the single membrane form the kit names. The review's general form allows general C and F, and the kit takes only C in {0, 1} (see §8) [inferred].

Sigmoid signal and threshold functions.

| Paper, locator | Signal |
| --- | --- |
| 1982, p.547 | `f(w) = w^2 / (1 + w^2)` |
| MOTIVATOR eq 13 p.55 | Piecewise: `A^2` to 0.025 and `A^2 exp(-1000 (A - 0.025))` beyond |
| MOTIVATOR eq 14 p.55 | `g(A) = A^2` for A > 0 |
| TELOS eqs 17, 24, 51 | Hill n = 8, n = 10, n = 8 |
| TELOS eqs 39, 42, 44, 48 | `[x]+^2`, `[x]+^2`, `[x]+^2`, `[x]+^4` |
| nSTART eq 19 p.67 | `x^8 / (0.01^8 + x^8)` |

Recommended form: the 1982 sigmoid is the reference for the rebound threshold. The MOTIVATOR recurrent amygdala terms use eqs 13 and 14 as printed [inferred].

## 5. Parameters

Printed constants for the recommended models, with locator. Constants inside an equation are listed by equation. Constants printed only in the text are listed separately.

MOTIVATOR (1.12.395), by equation.

| Equation (page) | Printed constants |
| --- | --- |
| 2 (p.51) | C = 0, 0.2 or 1; tau 50 (STM); ITA and RHIN tau 10 (eqs 10, 18) |
| 10 (p.53) | 1/10; 6, 2, 9, 17, 0.2 |
| 11 (p.54) | 1/50; 0.1, 160, 2, 0.2, 50 |
| 12 (p.54) | 1/50; 0.3, 13, 13, 150, 0.25, 250, 0.2 |
| 13 (p.55) | 0.025 threshold; 1000 decay exponent |
| 15 (p.55) | 1/50; 0.05, 0.25, 0.35 |
| 16 (p.55) | 1/50; 5 (prose 4), 0.6 |
| 17 (p.56) | 1/50; 1.75, 1, 1.75, 0.25, 0.5 |
| 18 (p.56) | 1/10; 0.4 (prose 0.5), 5, 2, 0.2, 3, 5, 6 |
| 19 (p.57) | 1/50; 0.02, 200, 6 (prose 4), 0.2, 15 |
| 20 (p.58) | 1/50; 20, 0.1 |
| 21 (p.58) | 1/50; 2.5, 40, 1500 |
| 23 (p.59) | 1/beta_g; 2.5, 0.03 |
| 24 (p.59) | beta_g = 10/(30 g - 23), g = 1 to 60 |
| 25 to 27 (pp.59 to 60) | 1/5 with -4 and 5; h threshold 0.2; 1/1 with 40 and 0.2 |
| 28 (p.60) | 1/50; 10, 0.03, alpha2 = 0.28, 0.1 |
| 29 (p.60) | 1/5 |
| 30, 31 (p.61) | 0.02 (prose 0.0175) |
| 32, 33 (p.61) | 1/3; 20 |
| 34 (p.61) | 1.2 |
| 35 (p.61) | prefix 200; 0.01 |
| 36, 38, 39, 41 (pp.62 to 63) | 1/5; base 0.01; 2 D2 decay |
| 37, 40 (p.62 to 63) | prefix 8/1; threshold 0.027 |
| 42 (p.64) | 1/10; 2.5, 0.2 |
| 44 (p.64) | 1/300; threshold 0.2; 15 (blood pressure) |
| 45 (p.64) | 120 |
| 46 (p.65) | 10; 4, 1, alpha3 (6.5 SVD, 0 CS), eps uniform 0 to 1, threshold 0.3 |

MOTIVATOR constants printed in the text. The dt is 0.00033 (§4.1, p.50), with no time unit. Taste vectors are US1 [1,0,0,1] and US2 [1,1,0,0] (p.52). Arousal alpha1 is 0.5 and multiplied by 16 when D2 is below 0.2 (§4.2.4, p.53). The LTM threshold 0.027 is "selected" (§4.5.2, p.62). Initial LTM AMYG to LH is 0.22 with noise uniform in [-0.05, 0.05] (§4.7, p.66). Initial habituation Y is 0.5 for hunger and 1 for satiety (§4.7, p.65). Satiety endpoints differ by task (pp.19, 21, 41). GUS habituation levels are 0.35, 0.4 and 0.43 (pp.22, 42, 27). Ingestions to satiety are 25 for devaluation and 150 otherwise (§4.2.3, p.53). Blood pressure baseline is 120 (eq 45).

TELOS (1.12.388), by equation (eqs 27 to 56 from renders; eqs 1 to 26 belong to S13).

| Equation | Printed constants |
| --- | --- |
| 27 | 30; 0.58 |
| 28 | 75, 0.25, 100 |
| 29 | 20, 0.25, 1 |
| 30 | 30, 10, 0.58 |
| 31 | 30, 0.5, 1, 0.2, 0.8 (no STN term) |
| 32 | 100, 1, 54, 80 (no STN term) |
| 33 | 50, 70, 0.33, 8, 2, 0.58, 1, 1.17, 2 |
| 34 | 30, 70, 0.33, 10, 0.58, 0.17 |
| 35 | 100, 0.77, 2, 1, 0.54, 0.8 |
| 36 | 30, 0.46, 0.25, 0.2, 0.8, 1 |
| 37 | 25, 0.016, 10, 0.5, 0.1 |
| 38 | 400, 0.5, 0.47, 0.1, 0.2, 3.4, 0.2 |
| 40 | 0.25, 12.5, 0.4 |
| 41, 43, 47, 49 | 750, 0.75, 75; thresholds 0.4 (41, 49), 0.5 (43, 47) |
| 45, 46 | 15, 0.75, 75 |
| 50 | 30, 1.5 (dump reads 5), 4, 0.3, 1, 0.35 |
| 51 | 8, 0.6 |
| 52 | 500, 0.35, 0.5 |
| 53 | 0.1, 0.5 (rate N, unprinted; taken as 1 by the report) |
| 55, 56 | 500, 0.1, 0.5 |

TELOS constants printed in the text (pp.16 to 27, from the S10 part 2 report and the extract's §4). Gamma^pt is 0.4 for Where-Where and 0.15 for What-Where (p.22). k^fpr and k^sfp are 0.18 and 8 for saccade cells, 0 for fixation (p.16). v^tonic is 0 and 0.1 (p.21). Layer VI threshold 0.5 (eq 47). Motivational input I^M is 0 or 1 (p.23). Dopamine burst and dip N and Nbar are 1.0 each, lasting 100 ms (pp.26 to 27). Gaussian width 0.7 (eq 1). Rounding parameters to one or two digits did not change results (p.25). This paper's constants are chosen or fitted, and the text does not label which (p.25).

BBG (1.12.412), Table 2 (p.17), rate model, 30 values: alpha_r 50.0; beta_r 1.0; Gamma_G 0.37; alpha_G 5.0; beta_G 20.0; B_G 5.0; alpha_Y 1.0; beta_Y 80.0; Gamma_Y 0.18; Gamma_S 0.2; gamma_S 10000; alpha_z 0.1; w_RS 1.2; tau_S 30.0; tau_WS 20.0; W_S^max 2.5; beta_WS 0.2; A_S 0.7; Gamma_N 0.0; tau_P 200.0; tau_UP 4.0; tau_D 15.0; W_PD 50.0; W_SP 2.0; W_RP 0.8; W_UP 140.0; Gamma_P 0.135; tau_Dbar 4.0; I_D 0.15; h_D 0.1. Integrate-and-fire, Table 2 (p.18): V_I 0.5; R 1333; C 0.025; sigma_noise 0.4; R_DA 80; R_PPTN 6667; C_PPTN 0.005; sigma_PPTN 0.1. The text prints n = 40 peaks (Fig 5 caption, p.9) but Table 2 does not give n.

nSTART (1.12.381), Table 2 (pp.59 to 60) and constants inside equations: beta_S 25 (eq 2); beta_O 12.5 (eq 7); beta_A 40 (eq 14); beta_H 5 (eq 16); I_1 = 1 (CS); I_0 = 1, 2 or 4 (US); F_0 = 0.5 (US trace); F_1 initial 0.05; w_Mi initial 0.01; N, S, O initial 1. Equation constants: threshold 0.02 (eq 4); 0.03, 0.0625, 0.75, 10, 800, 10 (eqs 7, 13); 0.5, 2.5 (eqs 5, 6, 13); 0.5, 10 (eq 22); 4 and 2 (eqs 8 to 11); 0.1 and 0.5 (eqs 10, 11); 3.125 (eq 12); 0.5, 0.2 (eq 15); 15, 0.625, 0.5 (eq 16); 8 (eq 18, meaning unresolved); 8 and 0.01 (eq 19); 5.125, 0.0125, 15 (eq 21); 0.03 (eq 23); 2 and 2N (eq 24); 0.04 (eq 25); 40 (eq 26); 2 and 25 (eq 27).

1982 (1.12.366): none. The paper prints A and B as positive constants with no values (eq 9, p.539). The transmitter rates, learning rates, the memory length c and the quenching threshold are not printed either (§4).

Unprinted, needed for a build. For MOTIVATOR: C_m, g_leak, E_leak, E_excite and E_inhibit (eq 1); eps for eqs 6 to 9; the base rate B (eqs 8, 9); the fixed weights W^GH, W^IR and W^GR (eqs 16, 18, 19); the time unit of dt; the starting values of W^AO, W^AM and W^OV; the dopamine tonic level. For TELOS: the integration step; the normalising constant n of the parameter sums; the learning rate; initial conditions; the on-line appendix values (cited at pp.43 to 45, not held). For BBG: the time unit; the initial conditions; n in eq 10; the form of the CS input beyond on and off. For nSTART: the step size; the time unit of r_j; the input map sigma; the coefficient 8 in eq 18; the separate decay for eqs 2 and 7. For 1982: all rates and the signal gain.

## 6. Interfaces

| Signal | From, to (subsystem) | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- |
| Object category ITa to amygdala, conditioned reinforcer weights W^IA | S06 to S10 | excitatory, adaptive | driving and learning | per trial | `1.12.395.md` eq 38; `1.12.341.md` §7 |
| Object category to object-value cells, ITa to OFC | S06 to S10 | excitatory | driving | ms | `1.12.379.md` Fig 2a |
| OFC object-value feedback to object categories | S10 to S06 | excitatory | modulatory, attention | persistent | `1.12.341.md` §6.5; `1.12.379.md` §2.8 |
| OFC to FEF (O^L to F_j) | S10 to S13 | excitatory | driving | ms | `1.12.395.md` eq 46 |
| Dopamine burst and dip (N1, N2; D1, D2) to value sites | S10 internal, also S10 to S06 and S08 | modulatory | learning signal | per event | `1.12.395.md` eqs 32, 33, 36 to 41; `1.12.379.md` §7 |
| Arousal burst from mismatch (1982 orienting, MOTIVATOR alpha1 times 16 when D2 is below 0.2) | S07 to S10 | excitatory | reset | fast, per trial | `1.12.366.md` §14, §16, Fig 4; `1.12.395.md` §4.2.4 |
| Limbic motivational input I^M to PFC working memory | S10 to S08 | driving, 0 or 1 | gating | trial-long | `1.12.388.md` eq 50 |
| SNr gate opening lets primed ITa cells fire | S13 (BG) to S06 | disinhibitory | gating | per decision | `1.12.341.md` §7.1 |
| SNr gate holds PFC storage open; closed, it resets | S13 (BG) to S08 | disinhibitory | gating and reset | per decision | `1.12.341.md` §7.2 |
| Thalamic GO V_k to FEF layer Vb output | S10 (BG) to S13, S14 | excitatory after disinhibition | gating | per saccade | `1.12.388.md` eq 38 |
| SC corollary discharge to FEF plan and postsaccadic cells | S13 internal, S10 gate reads it | excitatory, reset | driving and reset | ms | `1.12.388.md` eqs 11, 14, 22, 26 |
| Burst and dip to striatal learning (TELOS N and Nbar) | S10 internal | modulatory | learning | 100 ms pulse | `1.12.388.md` §7 |
| Adaptively timed striosomal inhibition of SNc | S11 to S10 | inhibitory | timing | hundreds of ms to 2 s | `1.12.412.md` eq 5, Fig 5; `1.12.395.md` eq 23 |
| Hippocampal timed output R and Now Print N, z_ij | S11 to S10 (nSTART) | excitatory, learning | timing and learning | ms to s | `1.12.381.md` eqs 16 to 25 |
| Pontine output P = A + O_1 to the cerebellar read-out | S10 to S13 | driving | output | ms | `1.12.381.md` eq 28 |
| Hippocampal and OFC BDNF gating of OFC weights | S10 internal (BDNF), S10 to S11 | modulatory | learning | s | `1.12.381.md` eqs 12, 27 |
| Blood pressure component B to BPR | S10 to outside the stack | excitatory | output | ms | `1.12.395.md` eqs 44, 45 |
| Conditioned reinforcer and incentive learning between S08 and S10 | S08 to S10 and back | learning, modulatory | learning | per trial | `1.12.341.md` Fig 1A |
| Dopamine modulates corticostriatal and corticocortical pathways (green arrows) | S10 to S13 | modulatory | learning | per event | `1.12.351.md` Fig 41 caption |
| Expectation E_i = sum_j S_j Z_ji from F2 to F1 (F1 and F2 mapped to S07 and S08 [inferred]) | S07 and S08 internal to the 1982 model, read by S07 and S08 | excitatory | driving | medium | `1.12.366.md` eq 10, §7 |

## 7. Results the subsystem must reproduce

These are acceptance targets for a build. The papers give shapes, not fit statistics, except where a number is printed. No paper in this set reports an R-squared, error or significance test. MOTIVATOR states this for its own results (§3.1.4, p.45).

1982 (1.12.366). Sustained on-response and antagonistic rebound to cue offset (§13, pp.537 to 539, Figs 1 and 2). Rebound to an arousal increment with size proportional to J (eq 9). Overshadowing, blocking, latent inhibition, overexpectation, Kamin trial-25 ratio (p.564), double-shock result (p.531). All qualitative.

MOTIVATOR (1.12.395). US learning in five phases of one trial (Fig 12). Food-specific satiety: response to the satiated food falls and the other is spared (Fig 13, pp.26 to 27). CS learning: LTM plateau about 20 trials, adaptively timed Z needs a further 20 to 30 (Figs 14, 15, pp.30). US dopamine response suppressed after about 30 trials (p.32). CS extinction: ITA to AMYG weights extinguish fully, AMYG to ORB decays to a non-zero asymptote (Fig 15). Devaluation: ORB, AMYG and LH fall for the satiated CS (Fig 11, pp.33 to 34). SVD: CS1+ discriminated after 5 trials (p.35), or within ten (p.45). Reversal takes 10 to 15 trials to unlearn (§3.3.3, p.49). Alternation: 14 of 15 correct before the switch (p.40). SVD-FSS: preference shifts to CS1 after satiation (Fig 21). Blood pressure response conditioned and tracking reward magnitude (§3.1.1, p.44). Saccade reaction time window of 300 to 450 ms is a design target, not a fit (§4.6.2, p.65).

BBG 1999 (1.12.412). After learning, a burst at the CS and none at the reward (Fig 1B). Phasic depression at omitted reward (Fig 1C). Higher-order conditioning with CS2 one second before CS (Fig 2A). Mexican-hat depression when reward timing jitters by plus or minus 200 ms (Fig 2E). PPTN response to CS and reward, lateral hypothalamus response to reward and not to the CS (Fig 3A, 3D). Qualitative.

TELOS (1.12.388). Simulated reaction times, Table 3 (p.49): saccade 79, overlap 55, gap 163, delay 233, choice 210 ms. The prose timings for the same tasks are 79, 59, 140 and 169 ms (pp.27 to 29). The two sets disagree and the paper does not resolve this (§9). Seventeen cell types matched by shape (Table 4, p.50). GPe rise and GPi pause before movement, SNr pause before saccade (Figs 10, 11). GPi tonic targets of 0.2, 0.5 and 0.8 [excerpt] (p.25 per the round 1 report).

nSTART (1.12.381). Trace ISI peaks near 125, 250, 500 and 1000 ms (Fig 8b, p.43, qualitative). At ISI 1000 ms, R peaks at 0.5616 at 911 ms after 20 trials and 0.5393 at 949 ms after 40 trials (p.47, model outputs with no data fit). Pontine output P peaks at 1.311 at 639 ms (20 trials) and 1.689 at 601 ms (40 trials) (p.47). Partial hippocampal lesion at 80 percent gives a weaker and premature CR (Fig 12). Early hippocampal ablation impairs weight growth after 5 trials (Fig 13a). Initial trace acquisition compares with McEchron and Disterhoft (1997) (Fig 11e, f), "compare well", no statistic.

pART (1.12.379). Lateral hypothalamus and object-value results are explained, not simulated. Silver et al. (2011) latencies reprinted from the cited paper: gap 500 task 64 ms, saccade task 137 ms, overlap task 137 ms, memory-guided 256 ms (Fig 13, p.30). ARTSCENE classification 91.85 percent correct (§3.25, p.34), reported from an earlier paper.

## 8. lamina status

| Term or class (file:line) | Print it implements | Matches the print? | Departure or note |
| --- | --- | --- | --- |
| `Kernels.shuntRate` (Kernels.java:29), `-decay x + (ceiling - e x) p - (x + floor) q` | Shunting membrane: MOTIVATOR eq 2, nSTART eq 1, 1.12.373 eq 1 | Matches MOTIVATOR eq 2 with e = 1, ceiling 1, floor C. Matches 1.12.373 eq 1 with C in {0, 1} | The inhibitory term is (x + floor) q, so the x coefficient is fixed at 1 and the constant is the floor. nSTART ceilings 2 (eq 7) and 10 (eq 14) fit the same term. TELOS membrane equations use ceiling 1 with a separate constant |
| `Kernels.shuntEquilibrium` (Kernels.java:38) | Equilibrium of shuntRate | Consistent with the rate | Record K55 |
| `Kernels.habituativeRate` (Kernels.java:46), `Habituated` (Habituated.java:12) | `eps (1 - Z) - Z (lambda s + mu s^2)` | Matches MOTIVATOR eqs 5, 34, 35 with mu 0; matches 1.12.373 eq 2 with eps = H, lambda = L, K = 1 [read]; matches READ eqs 2, 6, 7 (1.12.369) with eps = B, lambda = C, mu 0 | mu is unused in S10 prints. The gate is a signal function of the source (the record's signal argument) |
| `Kernels.heaviside` (Kernels.java:51) | Step in BBG eq 11 and MOTIVATOR eq 26 | Strict, H(0) = 0 | BBG leaves f_G(0) unprinted |
| `Kernels.rectified` (Kernels.java:60) | [w - gamma]+ throughout | Matches | None |
| `Signal.IDENTITY` (Signal.java:12), `Signal.thresholdLinear` (Signal.java:29), `Signal.hill` (Signal.java:34) | Linear signal of 1982 eq 9; threshold-linear; sigmoid of 1982 p.547 | Hill with gamma 0, n 2, h2 1 gives w^2 / (1 + w^2) | The power-law signals (TELOS eqs 39, 42, 44, 48) and the piecewise MOTIVATOR f(A) of eq 13 are not kit signals [inferred from the record] |
| `Hill` record (Hill.java:16), form at Hill.java:7 | `cellCoef h(source)` with h(w) = u^n / (h2 + u^n) | Matches TELOS eqs 17, 24, 51 and nSTART eq 19 in form | Not checked against each call site |
| `Modulatory` record (Modulatory.java:12) | `coef H(x_i) source` inside the shunt | Covers MOTIVATOR's modulatory terms in eqs 10, 11, 12 [inferred] | The printed AND of 1982 section 27 (polyvalent) is not this term |
| `RateGate` record (RateGate.java:16) | Rate gate, kit record K5 | Covers the item-on gate of list chunks, not any S10 print | Not in S10 papers |
| `OutstarLaw` (OutstarLaw.java:22; form at line 13; gate at line 99) | `dM = a2 g(C_j)(Y_i - M)` | Matches 1.12.373 eq 3 in shape with a Hill gate | Does not match MOTIVATOR eq 6 or nSTART's linear sampling gates; M is unprinted in the review [inferred] |
| `InstarLaw` (InstarLaw.java:39; form at line 14) | KG14 eq 12, `a g(C)[(1 - W) d x_i - h W sum_{k != i} x_k]` | Does not match MOTIVATOR eq 7 or 1.12.373 eq 4 | Has a competition term that neither print has |
| `MatchReset` (MatchReset.java:37, 47) and `MatchParams` (MatchParams.java:6, 10) | ART orienting node, the nonspecific arousal of 1982 section 16 | Rule `rho |I| > |X|` matches 1.12.373 section 14.2 | `MatchReset.java:37` cites Boardman, Grossberg, Myers and Cohen 1997 eq 13 and ART 1 eq 2; `MatchReset.java:47` cites Boardman et al. 1997 eq 14. `MatchParams.java` lines 5 to 6 cite Carpenter and Grossberg 1987 ART 1 eq 3 (rho = P/Q) and Boardman et al. 1997 eq 13; line 10 cites Boardman et al. 1997 eq 13 for psi. That paper is not held. 1.12.585 is Boardman et al. 1999 and 1.12.311 is Grossberg, Boardman, Cohen 1997 (r2 notes). Constants are engineered (RDR-100). The orienting cell of 1982 has no printed constant |
| `listparse/RankMap`, `RankParams`, `ListParseRankCircuit` | Mentions of TELOS and lisTELOS | No match to any S10 print | Comments only, by grep |

Not built: CogEM, MOTIVATOR, TELOS, the basal ganglia loop, BBG's striosomal spectrum, the dopamine-gated LTM laws (MOTIVATOR eqs 8, 9, 36 to 42, 44; TELOS eqs 52 to 56; BBG eqs 2, 13), the Ca2+ spike with threshold and depletion (MOTIVATOR eqs 25 to 27; BBG eqs 11, 12), the PPTN after-hyperpolarization (MOTIVATOR eqs 21, 22), the AMYG recurrent f and g (eqs 13, 14), the race accumulator with noise (eq 46), the polyvalent AND of 1982 section 27, nSTART's hippocampal spectrum and BDNF, the integrate-and-fire readout (BBG eq 14). No lamina class or RDR covers any of these. RDR-101 mentions dipole only in the LAMINART front end (S10 part 2 report §9).

Engineered constants in S10 code: none, other than the MatchParams values (S07 owns those).

## 9. Corrections and inconsistencies

Papers, locators in the extract's printed pages.

1. Identity of 1.12.373. It is Grossberg 2013, Neural Networks 37, 1 to 47, an invited review. It is not a 2012 book. The S10 part 1 report (§2) and the S15 report both call it a book. Catalog year is 2012, the online date (`1.12.373.md` §1, header).
2. Identity of 1.12.351. It is a review in Journal of Integrative Neuroscience 20(1), 2021. The S10 part 1 report (§2) calls it "Attention book". It has three equations, not the report's "general eqs 1 to 3" in a book (`1.12.351.md` header, §3).
3. Catalog title of 1.12.395. The catalog title "Cognitive-emotional interactions: MOTIVATOR" does not match the PDF, which is TR CAS/CNS-2007-020, "Dopaminergic and Non-Dopaminergic Value Systems in Conditioning and Outcome-Specific Revaluation" (`1.12.395.md` header and §9). The r2 notes say the same.
4. MOTIVATOR eq against prose (`1.12.395.md` §9, pp.55 to 61). Eq 16 gain 5 against 4 in the prose (p.55). Eq 18 excitatory ITA gain 0.4 against 0.5 (p.57), and eq 18 excitatory GUS term has no X_m in the render. Eq 19 AMYG off-surround 6 against 4 (p.57). Eqs 30 and 31 threshold 0.02 against 0.0175 (p.61). Eq 29 at 1/5 is faster than eq 28 at 1/50, though the text calls it slower (p.60). Eq 44 is printed twice (p.64). Eq 43 is cited and not printed. Eq 47 is cited in two figure captions and not printed. The S10 part 1 report says the eq 2 bounds are [-0.2, 1]. They are class-dependent: [-0.2, 1] for ITA and AMYG, [0, 1] for ORB, [-1, 1] for LH_out and PPTN, [-0.1, 1] for SNc (eqs 10 to 12, 17, 21, 28, p.58).
5. MOTIVATOR decay in LTM. Eqs 36, 38, 39 and 41 decay as 2 D2 W (pp.62 to 63). Eqs 8 and 9 decay as (B + D2) W (p.52). The base rate B is not printed.
6. MOTIVATOR taste labels. US1 = [1,0,0,1] and US2 = [1,1,0,0] are labelled sugar with protein and sugar with salt (p.52). Under the printed taste order (fatty, salty, sweet, umami) they are fatty with umami and fatty with salty. Sweet is absent. Fig 12 says US1 activates sweet (p.25).
7. MOTIVATOR time constants. Text says all STM tau are 50 except ITA and SD (p.51). Eqs 18 (RHIN) and 46 (FEF) use 10. Eq 25 uses 5. Eq 29 uses 5, and eq 27 uses 1.
8. MOTIVATOR learning speed. SVD learning is "after 5 trials" (p.35) and "within the first ten learning trials" (p.45). Sec 3.1.4 cites Fig 19 for SVD learning; Fig 18 shows it.
9. MOTIVATOR section 4.3.5 (p.55) says LH_gus decays through "-H^C_si". The symbol is H^G.
10. Satiety endpoints in MOTIVATOR differ by task (pp.19, 21, 27, 41). The paper does not state which applies to Figs 11 and 13 together.
11. BBG Table 2 count. The S10 part 2 report counts 29 values. Table 2 (p.17) prints 30 rate-model values and Table 2 (p.18) prints 8 integrate-and-fire values (`1.12.412.md` §4). The Table 2 mapping is resolved from the page image.
12. BBG eq 13 is described as LTP only (p.15). The equation has both N+ and N-, so Z also falls with a dip. The text does not mention the depression.
13. BBG Figure 5. Caption says CS onset 500 ms, and the protocol says CS onset 2 s (p.9 against p.16). The figure was not rendered.
14. BBG catalog. The authors and year are empty (year 0) in the catalog record. Values come from the title page: Brown, Bullock, Grossberg 1999, J Neurosci, TR CAS/CNS-TR-99-011.
15. TELOS date. The catalog gives 2003 and the title page says final revision 14 August 2003. Other extracts (1.12.351, 1.12.379) and the S10 part 1 report cite it as 2004. The journal year is not in any held extract, so the year to cite is open (§10 item 3).
16. TELOS eq 50 coefficient. The dump gives 5 times I^M. The render gives 1.5 (p.23). Eq 35 is labelled GPi, and the text says SNr projects to the thalamus for the oculomotor system (p.20). Eq 30 multiplies by Nbar and S_xy, which the prose does not state (p.18). Eq 55 has no decay when N and Nbar are zero (p.25).
17. TELOS N-bar has three definitions: dopamine dip (p.18), omission of expected reward during training (p.24), punishment for an incorrect saccade (p.26). The equations use the same symbol in all three cases. The dopamine dip is on p.18, not p.19 as the S10 part 2 report says, and the punishment definition is on p.26, not p.27.
18. TELOS Table 3 against prose. Gap 163 printed against 140 from the prose, delay 233 against 169, overlap 55 against 59. Choice 210 ms has no defined trial (pp.28 to 29).
19. Franklin and Grossberg. The catalog year is 2016 (online). The full reference in the extract is 2017, vol 17 (`1.12.381.md` header). 1.12.379 cites it as 2017 for nSTART, and the S10 part 1 report cites 2016.
20. nSTART equations. Eqs 7 and 13 print B_Ci; eq 12 and eqs 8 to 11 use B_Oi, and the text uses B_Oi (`1.12.381.md` §9). Eq 18 coefficient 8 has no definition. Eq 19 reads 0.01 from the image, though the text layer gave 0.018. Eq 4 has S_i on the right side for f_S(S_k). Table 2 cross-references point to the wrong equations in rows 7, 15, 16, 20 and 27.
21. nSTART abstract against Figure 15. The abstract says OFC lesions spare recent learning. Figure 15b and d show trace impairment after pre-training and post-training lesions (p.55).
22. 1982 eq 9. Printed as the general rebound law, but the paper switches to a sigmoid signal at section 22, and eq 9 holds only for linear signals (pp.539, 546 to 547). The S10 part 2 report notes this. The 1982 paper also says its Rescorla-Wagner account contradicts its own eqs 7 and 8.
23. 1982 transmitter polarity. Section 13 (p.538) calls dopamine or noradrenaline the slow inhibitory transmitter. Section 26 (p.549) calls the gated transmitter catecholaminergic without polarity. Section 31 (p.556) calls the gate catecholaminergic in a disinhibition scheme.
24. 1982 eq 14 is the authors' quotation of Pearce and Hall. Its prime is not legible at 110 dpi.
25. 1.12.341 drive representation. Fig 11A caption uses the term for value categories in amygdala and hypothalamus. Section 6.5 (lines 1714 to 1716) uses it for the opponent gated-dipole channels (`1.12.341.md` §9).
26. 1.12.341 Fig 5 and text. Section 6.7 says the pART circuit includes spectrally timed ITa to HIPPO interactions. Fig 5 draws HIPPO to OFC and AMYG, and no ITa to HIPPO link is seen (§9).
27. 1.12.379 errors. Fig 1 caption calls DLPFC "dorsolateral hippocampal cortex" (p.3). Section 2.9 points at "the questions at the end of Section 2.6" (the questions are at the end of §2.5, p.7). Section 3.20 cites Fig 11 for the SNr gates (they are in Fig 12 and Fig 15). The Rudebeck reference reads "Suanders" (p.49). Fig 3 caption writes ITA where the text writes ITa.
28. 1.12.379 claims without support. Section 3.9 says LIST PARSE "quantitatively" simulates Averbeck et al. (2002), with no statistic (p.23). The data paper is held (1.89.4) and prints no fit statistic either; a comparison must be built from its Fig 2 curves, whose strengths are classification shares summing to 1 per 25 ms bin, so the LIST PARSE F_i are normalised across items before the comparison [inferred] (`papers/1.89.4.md` §3, §10). Section 3.28 (p.36) says the contextual-cueing runs count fixations, while the Fig 16 caption presents RT curves.
29. 1.12.351 errors. Table 6 gives 3D ARTSCAN as 2014 and cites [35], which is the 2011 Neural Networks paper. Section 2.13 lists conditions as "(a)" twice (p.211). The 369 ms and 376 ms reaction times are not mapped to bars (the S06 report reads them reversed; the text order gives 369 for inter-object). Eq 1 prints Y_ij Z_ji against the text's Y_ji Z_ji (p.202).
30. The 1.12.373 review cites Kazerounian and Grossberg as "2012, submitted" (p.44). The lamina classes cite the same work as 2014 (`1.12.373.md` §9).
31. Catalog. 1.12.412 author and year empty. 1.12.373 year 2012 against the 2013 journal. 1.12.395 title (item 3). 1.12.388 year (item 15).
32. Lamina comments. `MatchReset.java:37` cites Boardman, Grossberg, Myers and Cohen 1997 eq 13 and ART 1 eq 2; `MatchReset.java:47` cites Boardman et al. 1997 eq 14. `MatchParams.java` lines 5 to 6 cite Carpenter and Grossberg 1987 ART 1 eq 3 and Boardman et al. 1997 eq 13; line 10 cites Boardman et al. 1997 eq 13 for psi. The Boardman paper is not held (§8). MatchReset also cites ART 2 eq 20 for the L2 norm of u, which is eq 6 (r2 notes; S07 owns this).
33. Kit limit. The 1.12.351 extract (§11) reads `Kernels.shuntRate` as having no slot for the review's inhibitory coefficient E_i, since the kit fixes the x coefficient of the inhibitory term at 1 (§8). This is a kit limit, not a defect: a coefficient above 0 folds by Rule F3 (S15 §4.1), and KG14 eq 6 is built that way.

## 10. Open items

1. CogEM originals. Grossberg and Schmajuk 1987 is held (1.12.369, with a second scan 1.12.370; its catalog record carries the title, authors and DOI of Grossberg and Levine 1987). It answers the transmitter question: the dipole transmitter is dy/dt = B(1 - y) - C S y with the gated signal T = S y (eqs 1, 2, p.200), used as eqs 6 and 7 with S = g(x1) and g(x2) (p.203). That is the mu = 0 form, kit `Habituated` with eps = B, lambda = C, mu = 0, the same form recorded here for MOTIVATOR eqs 5, 34 and 35 (`papers/1.12.369.md` §10). The paper attributes the law to Grossberg 1968 and 1972b. Still not held: Grossberg 1968, 1971, 1972a, 1972b, 1975 and Grossberg and Levine 1987 (Applied Optics), so the origin of the habituative law is cited, not read. The paper prints only the READ dipole and the conditioned reinforcer LTM; the CogEM sensory, incentive and motivational dynamics are prose only. Every READ term is a kit term (`Linear`, `Gated`, `Habituated`, `Kernels.shuntRate` with floor F, `Rectified`, `WeightedSum`); G15 lacks the assembly, and g is unprinted. Its LTM law (eqs 14, 15) needs G1 and G12, not G6. Eq 13 prints H (.005) where eqs 12, 30, 42 and 48 use L (20) for the read-out; a build names its choice (`papers/1.12.369.md` §9 item 1).
2. Dranias, Grossberg and Bullock 2008, the companion article on AMYG and ORB lesions (cited in 1.12.395 §8 as "Grossberg, Bullock and Dranias"; in 1.12.379 and 1.12.381 as "Dranias, Grossberg and Bullock"). Not held. It would settle the base rate B and the decay conflict between eqs 8, 9 and 36 to 41 (§9 item 5).
3. TELOS on-line appendix (cited at pp.43 to 45 of 1.12.388). Not held. It would settle the integration step, the normalising constant n, and the learning rate.
4. Gaudiano and Grossberg 1991 and 1992, cited by 1.12.373 for the mass-action transmitter term. Not held. It would settle whether mu s^2 or a more complex mass-action term is printed in the gate.
5. Grossberg and Merrill 1992 (catalog 1.12.349) and Grossberg and Schmajuk 1989. These are S11 material. 1.12.369 cites a Grossberg and Schmajuk manuscript in preparation on anticipatory timing (p.232), probably the 1989 paper [inferred]; it is not held. They are needed to settle whether the striosomal spectrum in BBG and MOTIVATOR is the same mechanism, and which rate law the stack uses (§4 lineage, Now Print row). The spectrum rate forms differ across the three papers.
6. MOTIVATOR's Table 1 pathway tracing (p.7) is garbled and was not rendered. It is not used here, but it would list the connections the circuit has to carry.
7. Silver et al. 2011 (lisTELOS, catalog 1.12.404). Held in the catalog and read by S08 and S13. Its eqs would settle the reaction-time mapping of Table 3 against the prose (§9 item 18).
8. Brown, Bullock and Grossberg 2000 (short version of TELOS) and CAS/CNS TR 2000-023. Not held.
9. The Pearce and Hall and Rescorla-Wagner learning rules in the 1982 paper (eqs 1 to 8) are not built here. Their status for S07 and S08 is not settled in this subsystem.
10. Figure 5 of BBG was not rendered, so the CS onset conflict (§9 item 13) stands. The figures of TELOS and MOTIVATOR were not rendered either, so their trace values are not transcribed.
