# Segment 3 of 3: PDF pages 37 to 53 (journal pp. 60 to 76)

Tumbler 1.12.381. Franklin & Grossberg (2017), Cogn Affect Behav Neurosci 17:24–76.

## Scope

PDF pages 37 to 53, printed pages 60 to 76. Covered: the second half of Table 2 (system equations 13 to 28, with variables and initial values); the body text on pp. 61 to 68, which gives the equations of the nSTART model, its alternative-consolidation critique and its BDNF section; and the references, pp. 68 to 76. The Table 2 rows for equations 2 to 12 are on p. 59 (PDF 36), in segment 2.

This part of the paper does three things. First, it argues against the unitary-trace and interleaved-learning accounts of consolidation (McClelland, McNaughton & O'Reilly, 1995, and successors) on three grounds: representation, learning rate and real-time learning. Second, it defines the nSTART network equation by equation: sensory cortex and thalamus, orbitofrontal cortex, amygdala and conditioned-reinforcer learning, a hippocampal spectral-timing stage, BDNF, and a pontine final common path. Third, it places BDNF and hippocampal timing in the clinical literature and sets out the paper's claim that hippocampal output supports a consolidation period. No new simulation results are reported on these pages; the results the text refers to (Fig. 8) are outside the segment.

## Content by section

Page 61 (PDF 38) carries Fig. 17 and the end of a discussion of spatial and temporal learning. The Spectral Timing model (Grossberg & Merrill, 1992, 1996; Grossberg & Schmajuk, 1989) is said to explain normal and abnormal delay and trace conditioning. Its spatial counterpart, the Spectral Spacing model (Grossberg & Pilly, 2012, 2014), learns grid-cell scales along the dorsoventral entorhinal axis. The two are described as sharing a computational homology, which the authors call neural relativity. The mGluR mechanism for spanning long intervals is credited to Fiala, Grossberg & Bullock (1996). The text argues that the hippocampus can bridge temporal gaps between associated stimuli, supporting episodic memory (Eichenbaum & Lipton, 2008; Tulving, 1972). Contextual cueing and ARTSCENE Search (Huang & Grossberg, 2010) are invoked for object and spatial sequences. The authors say nSTART does not include spatial representations and so does not explain episodic data.

Page 62 (PDF 39), heading "Alternative models of memory consolidation". The unitary-trace hypothesis (McClelland et al., 1995; Squire & Alverez, 1995) is set against nSTART. Three problems are named: a representation problem (the hippocampus would have to store the perceptual content of a movie, and there is no evidence for that), a learning-rate problem (cortex can learn fast, citing Fahle, Edelman & Poggio, 1995; Kraljic & Samuel, 2006; Sireteanu & Rettenbach, 1995; Stanley & Rubin, 2005; Wagman et al., 2001), and a real-time learning problem (back propagation, after Grossberg, 1988, is slow, supervised and uses non-local weight transport). The text attributes the interleaved-learning fix to McClelland et al. (1995) and quotes them on its limits. Moustafa et al. (2013) is criticised for lacking biophysics, anatomy and a hippocampus-to-motor path. Critiques from McGaugh (2000) and Nadel & Bohbot (2001) are summarised, and nSTART is said to share points of contact with them. Nadel & Moscovitch (1997) is quoted on p. 61 for the multiple-traces view, not here. O'Reilly & Rudy (2000) is quoted on the cortex's capacity to learn alone.

Page 63 (PDF 40), headings "Clinical relevance of BDNF", "Mathematical equations and parameters" and "nSTART model overview". The clinical paragraph links BDNF to Alzheimer's, Parkinson's, Huntington's, epilepsy, Rett's syndrome, depression, bipolar disorder, anxiety, schizophrenia and addiction (Autry & Monteggia, 2012; Hu & Russek, 2008). It cites exercise (Molteni et al., 2004; Cotman & Berchtold, 2002), antidepressants and mood stabilisers (Post, 2007), and warns that excess excitation needs down-regulation (Birnbaum et al., 2004; Koyama & Ikegaya, 2005). The overview says nSTART is a real-time network of shunting on-center off-surround equations, integrated with Runge–Kutta 4 in MatLab 12.1 on Windows 8. It says a single parameter set was used for all simulations. Figure 18 is the circuit diagram. Inputs are I_i (CS_i, i ≥ 1) and I_0 (US); A is an amygdala drive representation.

Page 64 (PDF 41), Fig. 18 and the first equations. Subsections "Sensory cortex and thalamus" and "Sensory cortical dynamics". Equation 1 is the generic membrane equation, cited as Grossberg (1968b) and Hodgkin (1964). Equation 2 gives the sensory-cortex activity. The text describes the recurrent on-center feedback, the orbitofrontal top-down input O_i, the habituative transmitter S_mi, and the lateral off-surround.

Page 65 (PDF 42), subsections "Signal functions in recurrent on-center off-surround shunting network", "Habituative transmitter gates", "Orbitofrontal cortex, category learning, and incentive motivational learning" and "Orbitofrontal cortical dynamics". The signal function is half-wave rectified and linear above 0.02 (Grossberg, 1973). The habituative transmitter equations follow Grossberg (1968b, 1972, 1980). The text says the signal function makes winner-take-all choices (Grossberg, 1973). Equation 7 gives the orbitofrontal activity, a phasic sensory input plus a tonic 0.03, gated by amygdala, hippocampal and BDNF inputs, with a self-excitatory loop and shunting off-surround normalisation.

Page 66 (PDF 43), subsections "Cortical category learning and incentive motivational learning", "Orbitofrontal BDNF", "Habituative transmitter gates in orbitofrontal cortex", "Amygdala and conditioned reinforcer learning" (with "Amygdala drive representation dynamics" and "Conditioned reinforcer learning") and "Hippocampus and adaptively timed learning" (with "Adaptively-timed hippocampal learning"). All learned weights are outstar laws (Grossberg, 1980). Amygdala weights w_Ai and hippocampal weights w_Hi give incentive support to cortical category learning. The conditioned-reinforcer trace F_1 starts at one tenth of the US trace F_0 = 0.50, so the CS cannot drive A before conditioning. Hippocampal output H maintains orbitofrontal activity across the trace interval.

Page 67 (PDF 44), subsections "Adaptively-timed hippocampal activity", "Adaptively-timed population output signal", "Habituative transmitter spectrum", "Activation spectrum", "Gated signal spectrum and time cells" and "Spectral learning law". The population output R sums h_ij over a spectrum of differently timed cells, rates r_j from 0.171 (fast) down to 0.016 (slow). The text says each g_ij peaks at a time T_ij that grows with j, and that M_ij falls with j. The activation spectrum uses mGluR-based Ca++ modulation (Fiala et al., 1996) as a more detailed alternative that is not simulated here.

Page 68 (PDF 45), subsections "Doubly-gated signal spectrum", "Hippocampal BDNF" and "Pontine nuclei" (with "Final common path for conditioned output"), then the unheaded Now Print paragraph. N is a threshold on A − E with E a feedforward inhibitory interneuron that time-averages A. The text says N rises in amplitude, not duration, with larger inputs, so learning is faster for stronger rewards while CR timing stays fixed (Fig. 8, outside this segment). Hippocampal BDNF is 25 times the time-averaged R. Final output is P = A + O_1. Back matter follows: acknowledgments (CELEST, SyNAPSE), a conflict-of-interest statement and an open-access notice. The References heading starts on this page.

Pages 69 to 76 (PDF 46 to 53) are references, alphabetical from Barbas to Zang. Bibliography pages are 45 to 53.

## Architecture and mechanisms

Sensory cortex and thalamus: population S_i, lumped with thalamus T_i (eq. 3), with the recurrent on-center term f_S(S_i) (eq. 4) and the lateral off-surround sum (eq. 2). p. 64 to 65.

Habituative transmitters S_mi (eq. 6) and N_mi (eq. 5), general form accumulating at 0.5 and released at 2.5 by mass action. p. 65 (PDF 42).

Orbitofrontal cortex O_i (eq. 7): tonic 0.03 plus phasic f_S, multiplied by (A w_Ai + 10 H w_Hi + 800 B_Ci), self-excitation 0.75 O_i, gate O_mi, shunting off-surround −10 O_i Σ O_k. p. 65 (PDF 42).

Adaptive weights: sensory w_Si (eq. 9), amygdala w_Ai (eq. 10), hippocampal w_Hi (eq. 11), and the general form (eq. 8), all outstar laws with rate 4 toward 2 O_i. p. 66 (PDF 43).

OFC BDNF B_Oi (eq. 12), a 3.125-gain time-average of H w_Hi. p. 66 (PDF 43).

OFC habituative gate O_mi (eq. 13). p. 66 (PDF 43).

Amygdala drive A (eq. 14), saturating at 10, with conditioned-reinforcer weights F_i (eq. 15), F_0 fixed at 0.50 (US), F_1 learned. p. 66 (PDF 43).

Hippocampal activity H (eq. 16): input R and BDNF B_H. p. 67 (PDF 44).

Adaptively timed spectrum: x_ij (eq. 20) at rates r_j (eq. 21), sigmoid f(x_ij) (eq. 19), habituative transmitter y_ij (eq. 22), gated signal g_ij (eq. 23), product h_ij (eq. 18), population sum R (eq. 17), spectral weights z_ij (eq. 24) learned against the Now Print signal N. p. 67 (PDF 44).

Now Print N (eq. 25) from A − E − 0.04, and feedforward inhibitor E (eq. 26) at rate 40. p. 68 (PDF 45).

Hippocampal BDNF B_H (eq. 27), rate 2, gain 25 on R. p. 68 (PDF 45).

Pontine nuclei P (eq. 28) = A + O_1, the final common path to the CR. p. 68 (PDF 45).

Fig. 17 (p. 61) puts ART category learning and Spectral Timing circuits on the orienting system A: an F1–F2 match inhibits A, and the (S − D) resonance from hippocampal timing also inhibits A until the timed signal is removed. The text reads this as the mechanism for how novelty responses fade and how orienting is blocked in expected disconfirmations.

## Equations

Labels are as printed. Transcriptions are from the page images at 200 dpi; the PDF text layer is garbled for most of these pages. "Printed" marks where the page itself differs from the text.

| Label | Defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (1) | Generic membrane (shunting) equation for cell voltage | C d/dt V = (V+ − V) g+ + (V− − V) g− + (Vp − V) gp | C capacitance; V+, V−, Vp saturation points; g+, g−, gp conductances | 41 |
| (2) | Sensory cortical activity S_i | d/dt S_i = −15 S_i + β_S(1 − S_i)(I_i + f_S(S_i)(1 + O_i)) S_mi − 15 S_i Σ_{k≠i} f_S(S_k)(1 + O_k) | S_i; I_i CS or US input; f_S; O_i; S_mi; β_S | 41 |
| (3) | Thalamus lumped with sensory cortex | T_i ≡ S_i | T_i, S_i | 42 |
| (4) | Recurrent signal function | f_S(S_k) = [S_i − 0.02]^+ ≡ max(S_i − 0.02, 0) | threshold 0.02. Printed: S_k on the left, S_i inside the bracket | 42 |
| (5) | Habituative transmitter N_mi, general form | d/dt N_mi = 0.5(1 − N_mi) − 2.5 f_N(N_i) N_mi | N_mi; f_N(N_i) | 42 |
| (6) | Sensory habituative transmitter S_mi | d/dt S_mi = 0.5(1 − S_mi) − 2.5(I_i + f_S(S_i)(1 + O_i)) S_mi | S_mi; I_i; O_i | 42 |
| (7) | Orbitofrontal activity O_i | d/dt O_i = −10 O_i + β_O(2 − O_i)((f_S(S_i) + 0.03) 0.0625 w_Si (A w_Ai + 10 H w_Hi + 800 B_Ci) + 0.75 O_i) O_mi − 10 O_i Σ_{k≠i} O_k | β_O; w_Si, w_Ai, w_Hi; A; H; B_Ci; O_mi. Printed as B_Ci; text says B_Oi | 42 |
| (8) | Adaptive weight, general form | d/dt w_Mi = 4(f_M(M_i) + B_Oi)(−w_Mi + 2 O_i) | M = S, A or H | 43 |
| (9) | Sensory to OFC weight | d/dt w_Si = 4(f_S(S_i) + B_Oi)(−w_Si + 2 O_i) | | 43 |
| (10) | Amygdala to OFC weight | d/dt w_Ai = 4(0.1A + B_Oi)(−w_Ai + 2 O_i) | | 43 |
| (11) | Hippocampus to OFC weight | d/dt w_Hi = 4(0.5H + B_Oi)(−w_Hi + 2 O_i) | | 43 |
| (12) | OFC BDNF | d/dt B_Oi = −B_Oi + 3.125 H w_Hi | | 43 |
| (13) | OFC habituative gate | d/dt O_mi = 0.5(1 − O_mi) − 2.5((f_S(S_i) + 0.03) 0.0625 w_Si (A w_Ai + 10 H w_Hi + 800 B_Ci) + 0.75 O_i) O_mi | as (7) | 43 |
| (14) | Amygdala drive A | d/dt A = −20A + β_A(10 − A) Σ_i f_S(S_i) F_i | β_A; F_i | 43 |
| (15) | Conditioned-reinforcer trace F_1 | d/dt F_1 = 0.5 f_S(S_i)(−F_1 + 0.2A) | | 43 |
| (16) | Hippocampal activity H | d/dt H = −15H + β_H(2 − H)(0.625R + 0.5 B_H) | β_H; R; B_H | 44 |
| (17) | Population output R | R = Σ_{i,j} h_ij | | 44 |
| (18) | Twice-gated signal h_ij | h_ij = 8 f(x_ij) y_ij z_ij | | 44 |
| (19) | Sigmoid signal | f(x_ij) = x_ij^8 / (0.01^8 + x_ij^8) | denominator 0.01 to the 8th. The extraction had 0.018; the image shows 0.01^8 | 44 |
| (20) | Activation spectrum | d/dt x_ij = r_j(−x_ij + (1 − x_ij) f_S(S_i)) | r_j | 44 |
| (21) | Rate spectrum | r_j = 5.125 / (0.0125 + 15(j + 1)), j = 1 to 20 | j | 44 |
| (22) | Habituative transmitter spectrum y_ij | d/dt y_ij = 0.5(1 − y_ij) − 10 f(x_ij) y_ij | | 44 |
| (23) | Gated signal g_ij | g_ij ≡ [f(x_ij) y_ij − 0.03]^+ ≡ max(f(x_ij) y_ij − 0.03, 0) | | 44 |
| (24) | Spectral learning law z_ij | d/dt z_ij = 2 g_ij(−z_ij + 2N) | g_ij; N | 44 |
| (25) | Now Print signal N | N = [A − E − 0.04]^+ ≡ max(A − E − 0.04, 0) | A; E | 45 |
| (26) | Inhibitory interneuron E | d/dt E = 40(−E + A) | | 45 |
| (27) | Hippocampal BDNF B_H | d/dt B_H = 2(−B_H + 25R) | R | 45 |
| (28) | Pontine nuclei output P | P = A + O_1 | O_1 (eq. 7) | 45 |

The rows total 28, one per numbered equation on these pages.

## Parameters

Values given on these pages. Initial values in Table 2 (p. 60) are listed where they are non-zero; zero initial values are omitted.

Table 2, p. 60: β_A = 40 (eq. 14). β_H = 5 (eq. 16). F_0 = 0.50 constant (eq. 15). F_1 initial = 0.05 (eq. 15). O_mi initial = 1 (eq. 13). y_ij initial = 1 (eq. 22). r_j range 0.016 to 0.171 for j = 1 to 20 (eq. 21). No inter-trial reset for z_ij, B_H, F_i.

Text and equations, pp. 64 to 68: decay 15 in eq. 2 and 16. Signal threshold 0.02 (eq. 4). Transmitter accumulation 0.5 and release 2.5 (eqs. 5, 6, 13). Orbitofrontal decay 10 and saturation 2 (eq. 7). Tonic input 0.03 (eq. 7). Gain 0.0625 (eq. 7). Self-excitation 0.75 (eq. 7). Hippocampal gain 10 on H (eq. 7). BDNF gain 800 on B_Oi (eq. 7). Weight rate 4 (eqs. 8 to 11). Amygdala-weight coefficient 0.1 (eq. 10). Hippocampal-weight coefficient 0.5 (eq. 11). BDNF gain 3.125 (eq. 12). Amygdala decay 20 and saturation 10 (eq. 14). Conditioned-reinforcer coefficients 0.5 and 0.2 (eq. 15). Hippocampal saturation 2, R coefficient 0.625, BDNF coefficient 0.5 (eq. 16). Spectral gain 8 (eq. 18). Sigmoid exponent 8 with half-point 0.01 (eq. 19). Rate-spectrum constants 5.125, 0.0125 and 15 (eq. 21). Habituative coefficients 0.5 and 10 (eq. 22). Gated-signal threshold 0.03 (eq. 23). Learning rate 2 (eq. 24). Now Print threshold 0.04 (eq. 25). Interneuron rate 40 (eq. 26). BDNF production rate 2 and gain 25 (eq. 27).

Not given a value on these pages: β_S (eq. 2) and β_O (eq. 7). Table 2 on p. 59 (PDF 36, outside this segment) gives β_S = 25 and β_O = 12.5; both were checked against the page image.

## Figures and tables

Table 2, continued (p. 60, PDF 37): system equations 13 to 28 with variables and initial values. Table, not a figure.

Fig. 17 (p. 61): schematic of the START framework, ART category learning and Spectral Timing circuits on the orienting system.

Fig. 18 (p. 64): schematic of the composite nSTART circuit (macrocircuit of Fig. 2 with processing detail of Fig. 7), with the three weight panels for cortical-cortical, amygdalar-cortical and hippocampal-cortical weights.

Neither figure reports data or simulation output.

## Simulations

None are reported on these pages. The text says the equations were run in RK4 across a wide range of parameters with one parameter set, and that the reward-size effect on learning speed matches "the data and our simulations thereof (Fig. 8)". Fig. 8 is outside this segment. No protocol or result is given here.

## Claims, predictions, limits

Stated by the authors on these pages.

The unitary-trace account has a representation problem, a learning-rate problem and a real-time learning problem. nSTART avoids all three, because neocortex and hippocampus learn different things, cortex learns as fast as sensory inputs allow, and no interleaving is needed.

nSTART handles fast motivated attention, a timed cortical-hippocampal-cortical loop that also inhibits orienting, and premature responses through cerebellar timing (cited to Figs. 2, 4, 5, 6, 16, outside this segment).

Hippocampal influence on cortical learning is an interaction among several learning types, not a copy of one trace.

Learning is faster for stronger rewards, while CR timing does not change much.

nSTART is consistent with clinical BDNF treatments, and too much excitation needs down-regulation.

The equations show the reported qualitative properties over a wide range of parameter choices. This is the authors' claim; the parameter selection was guided by running all simulations with one set.

Limits the authors state: the nSTART model does not include spatial representations or the prefrontal working-memory and list-chunking networks, so it does not address episodic data. Spatially dependent episodic memories may need hippocampal spatial representations, so a restricted gradient of retrograde amnesia may not be expected after lesions that removed them. The activation-spectrum mGluR model is not used in the simulations.

## Relations

Builds on: Spectral Timing model (Grossberg & Merrill, 1992, 1996; Grossberg & Schmajuk, 1989); START and CogEM (Grossberg & Merrill, 1992, 1996; Grossberg & Schmajuk, 1987, 1989); ART (Carpenter & Grossberg, 1987, 1991, 1993; Grossberg, 2003, 2007, 2013); shunting and transmitter gates (Grossberg, 1968b, 1972, 1973, 1980); mGluR timing (Fiala, Grossberg & Bullock, 1996); Spectral Spacing (Grossberg & Pilly, 2012, 2014); ARTSCENE Search (Huang & Grossberg, 2010); outstar learning (Grossberg, 1980).

Contrasts with: unitary-trace hypothesis and interleaved learning (McClelland, McNaughton & O'Reilly, 1995; Squire & Alverez, 1995); back propagation (Grossberg, 1988, Section 17); Moustafa et al. (2013); O'Reilly & Rudy (2000); Atallah, Frank & O'Reilly (2004).

Heuristic proposals with points of contact: McGaugh (2000); Nadel & Bohbot (2001).

## Forward and backward references

Backward, within this segment: eq. 2 uses O_i (eq. 7), S_mi (eq. 6) and f_S (eq. 4). Eq. 7 uses A (eq. 14), H (eq. 16), B_Oi (eq. 12) and the weights of eqs. 8 to 11. Eq. 14 uses F_i (eq. 15). Eq. 16 uses R (eq. 17) and B_H (eq. 27). Eq. 25 uses E (eq. 26). Eq. 28 uses O_1 (eq. 7).

Backward, outside this segment: the Table 2 rows for eqs. 2 to 12, including β_S and β_O, are on p. 59 (PDF 36, segment 2). The CS and US inputs I_1 and I_0 are introduced on p. 64 with Table 2 values I_0 = 1, 2 or 4 given on p. 59 (checked against the page image). Figs. 2, 4, 5, 6, 7, 16 and 8 are cited on pp. 63 and 68 and are not in this segment; Figs. 11c and 11d are cited on p. 67 and 68.

Forward, from this segment only: the text says hippocampal BDNF (B_H, eq. 27) extends hippocampal activation and so supplies incentive support to cortico-cortical learning during a consolidation period after the CS and US inputs terminate (p. 68). The segment does not say that later parts depend on this term, and it does not say the rest of the paper relies on R (eq. 17).

## Page log

page_view: p. 60 (PDF 37) — Table 2 continued, system equations 13 to 28 with variables and initial values.
page_view: p. 61 (PDF 38) — Fig. 17 schematic (START framework); Spectral Timing and Spectral Spacing discussion; episodic memory argument.
page_view: p. 62 (PDF 39) — Alternative consolidation models: unitary trace, representation, learning-rate and real-time problems; interleaved learning; McGaugh, Nadel, Moustafa critique.
page_view: p. 63 (PDF 40) — Clinical relevance of BDNF; Mathematical equations and parameters; nSTART overview; inputs I_i, I_0, A.
page_view: p. 64 (PDF 41) — Fig. 18 circuit diagram; eq. 1 (membrane equation) and eq. 2 (sensory cortex).
page_view: p. 65 (PDF 42) — eqs. 3 to 7 (thalamus lumping, signal function, transmitter gates, orbitofrontal activity).
page_view: p. 66 (PDF 43) — eqs. 8 to 15 (adaptive weights, BDNF, OFC gate, amygdala, conditioned reinforcer).
page_view: p. 67 (PDF 44) — eqs. 16 to 24 (hippocampal activity, population output, spectrum, gated signal, spectral learning); rate values in eq. 21.
page_view: p. 68 (PDF 45) — eqs. 25 to 28 (Now Print, interneuron, hippocampal BDNF, pontine output); back matter; start of References.
page_view: p. 69 (PDF 46) — references, Barbas to Chun; bibliography.
page_view: p. 70 (PDF 47) — references, Chun to Gaudiano; bibliography.
page_view: p. 71 (PDF 48) — references, Gaudiano to Grossberg; bibliography.
page_view: p. 72 (PDF 49) — references, Grossberg to Kali; bibliography.
page_view: p. 73 (PDF 50) — references, Lehmann to Nowak; bibliography.
page_view: p. 74 (PDF 51) — references, Nowak to Schultz; bibliography.
page_view: p. 75 (PDF 52) — references, Schuman to Van Essen; bibliography.
page_view: p. 76 (PDF 53) — references, van Ooyen to Zang; bibliography.

## Segment check

Counted: 28 numbered equations (1 to 28) on PDF 41 to 45, one row each, so no row was added. Table 2 continued on p. 60 (PDF 37) was counted as rows 13 to 28 and covered by the Parameters section. Figures: Fig. 17 (p. 61) and Fig. 18 (p. 64). Printed section headings on pp. 61 to 68 were all counted and are named in the Content section. Page log: one line for each page from p. 60 to p. 76, none missing.

Checked against the page images (PDF 38, 41 to 45, rendered at 200 dpi): all 28 equation rows (term, sign, index, summation range), parameter values 0.0625 and 800 (eq. 7), 3.125 (eq. 12), 0.01^8 (eq. 19, not 0.018), the rate spectrum 5.125/(0.0125 + 15(j + 1)) (eq. 21), 40 (eq. 26), 25 and 2 (eq. 27), 0.04 (eq. 25), and the descriptions of Fig. 17 and Fig. 18. Not checked against the image: the reference pages (PDF 46 to 53). The Table 2 page (PDF 37) was checked against its image in verification.

Corrected: Content, p. 62 entry: "McGaugh (2000, 2002)" to "McGaugh (2000)". The body text cites McGaugh (2000) only; 2002 appears in the reference list. The Relations line is unchanged.

Found in the image and already in the note: eq. 7 prints B_Ci while the text says B_Oi; eq. 4 prints S_k on the left; eq. 19 denominator is 0.01^8.
