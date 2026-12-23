# Dranias, Bullock and Grossberg (2007), segment 4 of 4: PDF pages 61 to 79

Tumbler 1.12.395. Segment 4 of 4. PDF pages 61 to 79 (printed pages 60 to 78). Each page was read as an image (130 dpi; equation pages 61 to 66 at 200 dpi) and checked against the text layer. Every page of the segment was viewed. Page numbers below are PDF pages unless marked "printed".

## Scope

PDF pages 61 to 79.

Section headings as printed, with PDF pages:
- Continuation of 4.3 (SD cells, Ca2+ spikes), PDF 61, with the run-in heads "SNc/VTA output STM Equations" and "Dopamine reinforcement signals" (PDF 61).
- 4.4 Medium Term Memory Equations, 4.4.1 LH_in to LH_gus Drive Habituation, 4.4.2 GUS to LH_gus Taste Habituation (PDF 62).
- 4.5 Long Term Memory Equations, 4.5.1 AMYG to ORB LTM Weights, 4.5.2 LH_out to AMYG LTM Weights, 4.5.3 ITA to AMYG LTM Weights (PDF 63).
- 4.5.4 RHIN to AMYG LTM Weights, 4.5.5 AMYG to LH_out LTM Equations, 4.5.6 AMYG to MORB LTM Equations (PDF 64).
- 4.5.7 ORB to VS LTM Equations, 4.5.8 Adaptive Timing LTM Equations, 4.6 Outputs, 4.6.1 Blood Pressure Output, 4.6.2 Saccadic Output (start) (PDF 65).
- 4.6.2 Saccadic Output (continued, with Eq 46), 4.7 Initialization of Variables (PDF 66 and 67).
- 5. References (PDF 68 to 78); Acknowledgements (PDF 79).

This part gives the dynamics of the SNc/VTA dopamine cells and their burst and dip signals, the medium-term habituation gates, the eight long-term weight rules, the blood pressure and saccade outputs, and the initial conditions. The reference list follows. No simulation results, figures or tables are on these pages.

## Content by section

Ca2+ store (PDF 61, Eq 27). The available Ca2+ store Y_jg recovers toward 1 and is depleted by a Ca2+ spike. Once depleted it stays low while the SD cell gets tonic input, and later spikes wait for a recovery period. The text says SD cells spike at a spectrum of delays, and that the LTM weights Z_jg let these delayed spikes drive an adaptively timed inhibitory output.

SNc/VTA output (PDF 61, Eq 28). S1 is dopamine cell activity. It is excited by PPTN/LDT drive P1 and by a tonic arousal input alpha2 = 0.28, and inhibited by the summed adaptively timed SD signal. The text says the shunting terms bound activity to [-0.1, 1], and that the SD sum makes dopamine sensitive to learned expectations of reward timing.

Dopamine baseline and phasic signals (PDF 61, Eq 29; PDF 62, Eqs 30 to 33). S2 is a slow time-average of S1. The burst N1 and dip N2 are rectified differences from S2 above a threshold. The text says these striatal signals feed the AMYG and ORB channels D1 and D2, where clearance is slower (Garris and Rebec, 2002), and cites Wickens et al. (1996) for the phasic signals.

Medium-term habituation (PDF 62, Eqs 34 and 35). Y_si is a habituating transmitter that gates LH_in to LH_gus drive; it recovers at rate 1 and is depleted by LH_in activity. The text says these gates are slower than STM and, after an arousal burst or the removal of transient inputs, their imbalance can produce rebound responses in the LH dipole. X_m is the taste habituation gate on GUS inputs. The text calls it a second food-specific satiety mechanism, separate from drive reduction, which explains consumption-based satiety surviving ORB and AMYG lesions (Hatfield et al., 1996; Dunn and Everitt, 1988; PDF 63).

AMYG to ORB weights (PDF 63, Eq 36). W^AO is a dopamine-modulated instar. ORB activity gates learning and decay; the burst D1 raises learning above a base rate of 0.01; the dip D2 decays the weight. The weights give incentive motivation to ORB object-value cells.

LH_out to AMYG weights (PDF 63, Eq 37). W^HA is an activity-gated steepest-descent instar. AMYG activity must exceed 0.027 for learning. The text gives the threshold as a way to make learning depend on cortical input rather than on feedback from the recurrent signal g(A).

ITA to AMYG weights (PDF 63, Eq 38). W^IA is a dopamine-modulated outstar with presynaptic ITA activity as the gate. The weights let object categories acquire conditioned reinforcer properties.

RHIN to AMYG weights (PDF 64, Eq 39). W^RA is a dopamine-modulated outstar gated by presynaptic RHIN activity. Without dopamine the rate is 0.01, and dips decay the weights.

AMYG to LH_out weights (PDF 64, Eq 40). W^AH is an activity-gated steepest-descent outstar with the same 0.027 AMYG threshold as Eq 37. The text says it encodes a prototype of the metabolic activations associated with consuming a US.

AMYG to MORB weights (PDF 64, Eq 41). W^AM is a dopamine-modulated instar gated by postsynaptic MORB activity. The weights give incentive value to food rewards represented in MORB.

ORB to VS weights (PDF 65, Eq 42). W^OV is a dopamine-gated instar: learning is gated by VS activity and doubly by the burst N1, toward 2.5 times ORB activity. Dips N2 decay the weight. The text cites Brown et al. (2004) for the rule and says the weights let conditioned stimuli strongly activate dopaminergic responses.

Adaptive timing weights (PDF 65, Eq 44, first printing). Z_jg grows when bursts are present and decays when dips are present, with learning gated by the peak phase of the Ca2+ spike. The text says the weights track reward history, which suppresses responses to predictable rewards, so that SNc/VTA output reflects reward prediction error.

Blood pressure (PDF 65, Eq 44 second printing, and Eq 45). B is driven by the LH_out signal relative to its mean over four stimulus channels, with gain 15, and BPR = 120 + B. The text says the influence of appetitive and aversive stimuli reaches cardiovascular neurons in the medulla, citing Braesicke et al. (2005), Smith et al. (1990), Nakamura et al. (1992) and Zhang et al. (2005, 2006).

Saccades (PDF 66, Eq 46; text from PDF 65). FEF cells integrate ORB and ITA input with an arousal term alpha3 and a noise term epsilon_j drawn uniformly on [0, 1] each trial. A cell above 0.3 elicits a saccade, and one saccade is allowed per trial. The text gives alpha3 = 6.5 for the SVD task, where a response must come within 400 ms, and 0 for the Pavlovian CS task, where responses may come at any point in 2 s. The noise is said to speed learning of new associations in reversal. Parameters were selected to give SVD reaction times of 300 to 450 ms and no CS-task responses before learning. The text cites Schall and Thompson (1999) for the race-to-threshold rule and Brown et al. (2004) for the fuller FEF model, and says ITA drives saccades when ORB is silent or lesioned, as simulated in Grossberg et al. (2008).

Initialization (PDF 66 and 67, Sec 4.7). STM cells that process drive and arousal, and the PPTN and SNc/VTA cells, start at the equilibrium expected from the previous trial or from their initial inputs; other STM variables start at zero each trial. X_m starts at 1. Y_si starts at 0.5 for hunger gates and 1 for satiety gates. At the start of training all LTM weights are zero, except the AMYG and LH output weights W^HA and W^AH, which start at 0.22 with uniform noise on [-0.05, 0.05]. Weights carry over from one trial and task to the next.

References (PDF 68 to 78) and Acknowledgements (PDF 79). The list runs from Amaral and Price (1984) to Zhang et al. (2006). The text layer repeats or splits some entries, as noted in the existing note. The acknowledgements name DARPA, ONR, NIH and NSF grants for M.D., D.B. and S.G. I read the reference pages as images and confirmed that they are bibliography.

## Architecture and mechanisms

- SNc/VTA dopamine cell S1: driven by PPTN/LDT P1 and tonic arousal alpha2, inhibited by the adaptively timed SD sum (PDF 61, Eq 28).
- SD Ca2+ store Y_jg: depleted by spikes G_jg Y_jg above 0.2, with recovery (PDF 61, Eq 27).
- Dopamine baseline S2 and burst and dip N1, N2 (PDF 61 and 62, Eqs 29 to 31).
- Slower AMYG and ORB dopamine channels D1 and D2 (PDF 62, Eqs 32 and 33).
- Habituating transmitter Y_si on LH_in to LH_gus drive (PDF 62, Eq 34).
- Taste habituation X_m on GUS inputs (PDF 62, Eq 35).
- Dopamine-gated instar and outstar LTM rules for AMYG/ORB, ITA/AMYG, RHIN/AMYG and AMYG/MORB (PDF 63 and 64, Eqs 36, 38, 39, 41).
- Steepest-descent LTM rules gated by AMYG activity above 0.027, for LH_out/AMYG and AMYG/LH_out (PDF 63 and 64, Eqs 37, 40).
- Dopamine-gated instar from ORB to VS (PDF 65, Eq 42).
- Adaptive timing weights Z_jg from SD cells to SNc/VTA (PDF 65, Eq 44).
- Blood pressure output B (PDF 65, Eq 44 second printing, and Eq 45).
- FEF race-to-threshold saccade cells with noise and arousal (PDF 66, Eq 46).

## Equations

Each row is one numbered or displayed equation on PDF pages 61 to 66, transcribed from the page images. Dots mark time derivatives, with rate constants as printed. Eq 43 is not printed on these pages. Two displayed equations carry the label (44), and Eq 45 has its own label.

| Label as printed | What it defines | Equation as transcribed | Variables | PDF page |
|---|---|---|---|---|
| (27) | Available Ca2+ store Y_jg, SD cells | (1/1) Ẏ_jg = (1 − Y_jg) − 40[G_jg Y_jg − 0.2]+ | Y_jg, G_jg | 61 |
| (28) | SNc/VTA dopamine activity S1 | (1/50) Ṡ1 = −S1 + (1 − S1)(10[P1 − 0.03]+ + α2) − (0.1 + S1)(Σ_g Σ_j Z_jg[G_jg Y_jg − 0.2]+) | S1, P1, α2, Z_jg, G_jg, Y_jg | 61 |
| (29) | Baseline dopamine S2 | (1/5) Ṡ2 = S1 − S2 | S1, S2 | 61 |
| (30) | Dopamine burst N1 | N1 = [S1 − S2 − 0.02]+ | N1, S1, S2 | 62 |
| (31) | Dopamine dip N2 | N2 = [S2 − S1 − 0.02]+ | N2, S1, S2 | 62 |
| (32) | AMYG/ORB burst channel D1 | (1/3) Ḋ1 = −D1 + 20 N1 | D1, N1 | 62 |
| (33) | AMYG/ORB dip channel D2 | (1/3) Ḋ2 = −D2 + 20 N2 | D2, N2 | 62 |
| (34) | Habituating transmitter Y_si on LH_in to LH_gus | (1/1) Ẏ_si = (1 − Y_si) − 1.2 Y_si[H^I_si]+ | Y_si, H^I_si | 62 |
| (35) | Taste habituation X_m on GUS | 200 Ẋ_m = 0.01(1 − X_m) − (G_m X_m) | X_m, G_m | 62 |
| (36) | LTM weight W^AO, AMYG to ORB | (1/5) Ẇ^AO_rji = [O^L_ji]+ [(D1 + 0.01)([A_ri]+ − W^AO_rji) − (D2) 2 W^AO_rji] | W^AO_rji, O^L_ji, A_ri, D1, D2 | 63 |
| (37) | LTM weight W^HA, LH_out to AMYG | (8/1) Ẇ^HA_rsi = [A_ri − 0.027]+ ([H^O_si]+ − W^HA_rsi) | W^HA_rsi, A_ri, H^O_si | 63 |
| (38) | LTM weight W^IA, ITA to AMYG | (1/5) Ẇ^IA_jri = [I_j]+ [(D1 + 0.01)([A_ri]+ − W^IA_jri) − (D2) 2 W^IA_jri] | W^IA_jri, I_j, A_ri, D1, D2 | 63 |
| (39) | LTM weight W^RA, RHIN to AMYG | (1/5) Ẇ^RA_tri = [R_t]+ [(D1 + 0.01)([A_ri]+ − W^RA_tri) − (D2) 2 W^RA_tri] | W^RA_tri, R_t, A_ri, D1, D2 | 64 |
| (40) | LTM weight W^AH, AMYG to LH_out | (8/1) Ẇ^AH_sri = [A_ri − 0.027]+ ([H^O_si]+ − W^AH_sri) | W^AH_sri, A_ri, H^O_si | 64 |
| (41) | LTM weight W^AM, AMYG to MORB | (1/5) Ẇ^AM_rti = [O^M_ti]+ [(D1 + 0.01)([A_ri]+ − W^AM_rti) − (D2) 2 W^AM_rti] | W^AM_rti, O^M_ti, A_ri, D1, D2 | 64 |
| (42) | LTM weight W^OV, ORB to VS | (1/10) Ẇ^OV_jri = V_ri[N1(2.5 O^L_ji − W^OV_jri) − 0.2 N2 W^OV_jri] | W^OV_jri, V_ri, O^L_ji, N1, N2 | 65 |
| (44), first printing | Adaptive timing weight Z_jg, SD to SNc/VTA | (1/300) Ż_jg = [G_jg Y_jg − 0.2]+ (N1 − Z_jg N2) | Z_jg, G_jg, Y_jg, N1, N2 | 65 |
| (44), second printing | Blood pressure component B | Ḃ = −B + 15 Σ_i [H^O_si − (1/4) Σ_{s=1..4} H^O_si]+ | B, H^O_si | 65 |
| (45) | Blood pressure response | BPR = 120 + B | BPR, B | 65 |
| (46) | FEF cell activity F_j | 10 Ḟ_j = −F_j + 4[O_j1]+ + [I_j]+ + α3 + ε_j | F_j, O_j1, I_j, α3, ε_j | 66 |

Count: 20 rows (Eqs 27 to 29, 30 to 35, 36 to 42, the two (44) printings, 45, 46).

## Parameters

Each constant with a value on these pages, with page and use.

1. Rate of Eq 27: 1 (1/1). PDF 61. Y_jg.
2. Depletion gain in Eq 27: 40. PDF 61. Y_jg.
3. Ca2+ spike threshold: 0.2, in Eqs 27 and 44. PDF 61, 65. G_jg Y_jg.
4. Rate of Eq 28: 1/50. PDF 61. S1.
5. Excitatory gain on PPTN drive in Eq 28: 10. PDF 61. S1.
6. Threshold on P1 in Eq 28: 0.03. PDF 61. S1.
7. Arousal alpha2 in Eq 28: 0.28, "set equal to". PDF 61. S1.
8. Shunt constants in Eq 28: 1 and 0.1, bounding activity to [-0.1, 1]. PDF 61. S1.
9. Rate of Eq 29: 1/5. PDF 61. S2.
10. Burst and dip threshold: 0.02 in Eqs 30 and 31; 0.0175 in the text. PDF 62. N1, N2. See Uncertain.
11. Rate of Eqs 32 and 33: 1/3. PDF 62. D1, D2.
12. Gain of N1 and N2 in Eqs 32 and 33: 20. PDF 62. D1, D2.
13. Rate of Eq 34: 1. PDF 62. Y_si.
14. Depletion gain in Eq 34: 1.2. PDF 62. Y_si.
15. Initial Y_si: 0.5 for hunger gates, 1 for satiety gates. PDF 66 (Sec 4.7). Y_si.
16. Rate of Eq 35: 200. PDF 62. X_m.
17. Recovery coefficient of Eq 35: 0.01. PDF 62. X_m.
18. Initial X_m: 1. PDF 66 (Sec 4.7). X_m.
19. Base learning rate in Eqs 36, 38, 39, 41: 0.01. PDF 63, 64. D1 terms.
20. Dip decay factor in Eqs 36, 38, 39, 41: 2, multiplying D2. PDF 63, 64.
21. Rate of Eqs 36, 38, 39, 41: 1/5. PDF 63, 64.
22. Rate of Eqs 37 and 40: printed 8/1, read as 8. Gate threshold 0.027 in both. PDF 63, 64. W^HA, W^AH.
23. Eq 42: rate 1/10; gain 2.5 on O^L; decay 0.2 on N2. PDF 65. W^OV.
24. Eq 44 (Z): rate 1/300; threshold 0.2 (item 3). PDF 65. Z_jg.
25. Gain of the blood pressure input in Eq 44 (B): 15. PDF 65. B.
26. Baseline blood pressure: 120 in Eq 45. PDF 65. BPR.
27. Eq 46: rate 10; excitatory gain 4 on ORB; unit gain on ITA; decay rate 1 on F_j. PDF 66. F_j.
28. Arousal alpha3 in Eq 46: 6.5 for the SVD task, 0 for the Pavlovian CS task. PDF 65 (text), 66 (equation). F_j.
29. Noise epsilon_j: uniform on [0, 1], drawn each trial. PDF 66. F_j.
30. FEF saccade threshold: 0.3 (text). PDF 65. F_j.
31. Initial W^HA and W^AH: 0.22, with uniform noise on [-0.05, 0.05]. PDF 67. W^HA, W^AH.

Total: 31 parameter rows.

Unprinted on these pages: the learning rate epsilon of the general rules; the generic A and B of Eqs 8 and 9 (Eqs 36, 38, 39 and 41 print 0.01 and 2 in their place; Eqs 37 and 40 print neither); the rate of Eq 44 (B), which the printed −B term implies as 1. E_inhibit, C_m and g_leak do not appear on these pages. The learned RHIN weights W^IR and W^GR and the fixed taste-drive weights W^GH are not given here.

## Figures and tables

None on PDF pages 61 to 79. Figures 0; tables 0. The reference list and acknowledgements are text.

## Simulations

None reported on these pages. The protocol facts stated here are the 450 ms SVD stimulus, the 400 ms SVD response requirement, the 2 s Pavlovian CS, and the trial-to-trial carryover of LTM weights (PDF 65 to 67). Results are on earlier pages.

## Claims, predictions, limits

The authors state that the adaptively timed weights Z make dopamine signals follow reward prediction error and suppress responses to predictable rewards (PDF 65). They state that FEF saccades use race-to-threshold with noise and arousal, and that the noise speeds learning in reversal (PDF 65, 66). They state that the 0.027 AMYG threshold makes learning depend on cortical input rather than recurrent feedback (PDF 63). They state that taste habituation is a second food-satiety mechanism whose consumption-based form survives ORB and AMYG lesions (PDF 62 to 63). They state that BPR relays LH output through the hypothalamus and medulla (PDF 65). They state that the initial 0.22 weights were chosen so that AMYG cells are sensitive to LH before learning, and that novel LH patterns mismatch trained ones (PDF 67). They state that the Ca2+ gate acts only in the peak phase of the spike (PDF 65).

## Relations

On these pages the text cites: Grossberg (1972b) for the gated dipole rebound (PDF 62); Garris and Rebec (2002) for slower dopamine clearance in AMYG and ORB (PDF 62); Wickens et al. (1996) for phasic dopamine (PDF 61); Hatfield et al. (1996) and Dunn and Everitt (1988) for consumption satiety (PDF 63); Brown et al. (2004) for the ORB to VS instar and the FEF (PDF 65, 66); Braesicke et al. (2005), Smith et al. (1990), Nakamura et al. (1992) and Zhang et al. (2005, 2006) for blood pressure (PDF 65); Schall and Thompson (1999) for race to threshold (PDF 66); Grossberg et al. (2008) for ITA-driven saccades after ORB lesions (PDF 66). Smith et al. (1990) is cited on PDF 65 but is not in the reference list; the list has Smith and Berridge (2005) only, on PDF 76.

## Forward and backward references

Backward. Symbols used here and defined earlier. The earlier locations below come from the existing note's equation table and were not re-checked here. G_jg and Y_jg come from Eqs 25 and 27 (PDF 60, 61). P1 comes from Eq 21 (PDF 59). V_ri comes from Eq 20 (PDF 59). H^O_si comes from Eq 17 (PDF 57). A_ri comes from Eq 12, I_j from Eq 10, O^L_ji from Eq 11. R_t comes from Eq 18. G_m is the GUS input defined before Eq 35; its location was not found on these pages. D1 and D2 are defined here by Eqs 32 and 33 and used in the LTM rules that follow. Eq 44 (Z) is cited in the text on PDF 61 as "Equation (46)", and PDF 65 gives no equation number for the timing weights. Eq 43 is not printed on these pages; whether pages 31 and 33 print it was not checked here.

Forward. Z_jg (Eq 44) feeds the SNc/VTA output of Eq 28 through the SD sum. N1 and N2 drive Eq 42 and Eq 44. The B output (Eq 44 second printing and Eq 45) and the F_j output (Eq 46) are the blood pressure and saccade outputs defined on these pages. None of these pages says which later results read them.

## Page log

page_view: p. 61 — Eqs 27, 28, 29 with the text on SD Ca2+ store and SNc/VTA output; rates 1, 1/50, 1/5 and constants 40, 10, 0.03, 0.2, alpha2 = 0.28 in the text; run-in heads.
page_view: p. 62 — Eqs 30 to 35: N1, N2 with threshold 0.02 in the equations and 0.0175 in the text; D1, D2 with rate 1/3 and gain 20; Y_si with rate 1 and 1.2; X_m with rate 200 and recovery 0.01; headings 4.4, 4.4.1, 4.4.2.
page_view: p. 63 — Eqs 36, 37, 38: W^AO (rate 1/5, base 0.01, decay 2), W^HA (rate 8/1 printed, threshold 0.027), W^IA (rate 1/5); headings 4.5 to 4.5.3; Hatfield and Dunn and Everitt citations.
page_view: p. 64 — Eqs 39, 40, 41: W^RA (rate 1/5), W^AH (rate 8/1 printed, threshold 0.027), W^AM (rate 1/5); headings 4.5.4 to 4.5.6.
page_view: p. 65 — Eq 42 (W^OV, rate 1/10, gain 2.5, decay 0.2); Eq 44 first printing (Z, rate 1/300, threshold 0.2); Eq 44 second printing (B, gain 15); Eq 45 (BPR = 120 + B); headings 4.5.7, 4.5.8, 4.6, 4.6.1, 4.6.2; FEF threshold 0.3 in the text.
page_view: p. 66 — Eq 46 (F_j, rate 10, 4, alpha3 6.5 for SVD and 0 for CS, epsilon uniform on [0, 1]); FEF text; Sec 4.7 start: X_m = 1; Y_si = 0.5 hunger, 1 satiety.
page_view: p. 67 — end of Sec 4.7: W^HA and W^AH at 0.22 with noise on [-0.05, 0.05]; other LTM weights zero at the start of training; carryover to later trials. Printed page 66.
page_view: p. 68 — "5. REFERENCES" heading; references Amaral (1984) to Bichot (2001). Printed page 67. Bibliography.
page_view: p. 69 — references Braesicke (2005) to Corbit and Balleine (2003). Printed page 68. Bibliography.
page_view: p. 70 — references Corbit (2005) to Fiala (1996). Printed page 69. Bibliography.
page_view: p. 71 — references Fiorillo (2003) to Grossberg (1984). Printed page 70. Bibliography.
page_view: p. 72 — references Grossberg (1988) to Hosokawa (2004). Printed page 71. Bibliography.
page_view: p. 73 — references Insausti (1987) to Nakamura and Ono (1986). Printed page 72. Bibliography.
page_view: p. 74 — references Nakamura (1987) to Peyron (1998). Printed page 73. Bibliography.
page_view: p. 75 — references Price (2003) to Sato (2001). Printed page 74. Bibliography.
page_view: p. 76 — references Schall (1999) to Tan and Bullock (2008b). Printed page 75. Bibliography.
page_view: p. 77 — references Thorpe (1983) to Yan and Scott (1996). Printed page 76. Bibliography.
page_view: p. 78 — references Yonemori (2000) to Zhang et al. (2006). Printed page 77. Bibliography.
page_view: p. 79 — Acknowledgements (M.D., D.B., S.G.). Printed page 78. Text, not bibliography.

Bibliography pages: PDF 68 to 78. Acknowledgements: PDF 79. Pages 68 to 79 were viewed as images and their text checked against the text layer.

## Uncertain

Eq 30 and 31 threshold: 0.02 in the equations, 0.0175 in the text (PDF 62). The table keeps the printed 0.02.

Eq 44 label: printed twice, Z and B, both on PDF 65. The text cites "Equation (46)" for Z (PDF 61). PDF 65 gives no equation number for the timing weights. The printed label is (44) on both printings.

Eq 37 and 40: the text calls the gate in Eq 37 "postsynaptic" (PDF 63) and the gate in Eq 40 "presynaptic" (PDF 64). The forms are the same. Printed as is.

Eqs 37 and 40 rate: printed 8/1, read here as rate 8 from the image. The text does not state it.

Cross-reference on PDF 62 reads "see Section 2.3.3 2.1.3" as printed; it is garbled.

Eq 28 writes the adaptive weight as Z_gj in the prose (PDF 61) and Z_jg in the equation; the equation index is used here.

## Segment check

Counted: 20 displayed equations on PDF 61 to 66, read from 200 dpi page images (Eqs 27 to 42, Eq 44 twice, Eqs 45 and 46). Eq 43 is not printed. Parameter tables: none. Figures and tables: none. Printed headings on PDF 61 to 66 (run-in heads on 61, 4.4 to 4.7 and their subsections) all present.

Added: none. Every displayed equation has a row.

Checked against the page images: Eq rows 27, 28, 29, 30, 32, 36, 37, 40, 42, 44 (both printings) and 46, including terms, signs, indices and sums. Parameters: the Eq 30/31 threshold (0.02 in the equations, 0.0175 in the text, PDF 62), the 8/1 rate of Eqs 37 and 40, alpha3 = 6.5 (SVD) and 0 (CS) on PDF 66, and the initial Y_si of 0.5 and 1 on PDF 66. Protocol statements: the 450 ms SVD stimulus, the 2 s Pavlovian CS, and the 400 ms SVD response requirement, all on PDF 65 and 66. Items checked: 11 equation rows, 4 parameters, 3 protocol statements, all matching the note except the corrections below.

Corrected:
- Backward, PDF 65 citation: "the text on PDF 65 cites Eq 43 for the timing weights" to "PDF 65 gives no equation number for the timing weights." The page carries no Eq 43 citation.
- Uncertain, Eq 44 label: "The text cites Eq 43 for the timing weights (PDF 65) and "Equation (46)" for Z (PDF 61). Neither matches the printed label." to "The text cites "Equation (46)" for Z (PDF 61). PDF 65 gives no equation number for the timing weights. The printed label is (44) on both printings."

Not re-rendered in this check: PDF 67 to 79. Their text and page log lines were checked against the text layer. The page log has one line for every page from 61 to 79.
