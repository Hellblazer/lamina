# Segment 2 of 3 — tumbler 1.12.381 — PDF pages 19 to 36 (journal pp. 42 to 59)

Paper: Franklin & Grossberg (2017), "A neural model of normal and abnormal learning and memory consolidation: adaptively timed conditioning, hippocampus, amnesia, neurotrophins, and consciousness," Cogn Affect Behav Neurosci 17:24–76. Page numbers below are PDF pages; journal page = PDF page + 23.

## Scope

PDF pages 19 to 36, all viewed. No bibliography pages in this segment (references begin later in the PDF). The segment has the model's processing stages in words, the six simulation measures, the simulation results for normal and abnormal trace and delay conditioning (Figs. 8 to 15), Table 1 (literature map of lesion effects), the Discussion, and Table 2 (the system equations with their initial values and constants).

The paragraphs on PDF 19 to 23 describe the nSTART circuit stage by stage: sensory cortex and thalamus, the on-center off-surround competition, habituative transmitter gates, orbitofrontal cortex, amygdala (drive and conditioned reinforcer learning), and the hippocampal spectral timing circuit with its BDNF. PDF 23 to 28 give the pontine output and the simulation results. PDF 28 to 33 give the lesion simulations and their reading as amnesia and consciousness. PDF 34 to 35 are the Discussion (five learning types; hippocampal functions). PDF 36 is Table 2.

## Section headings as printed

1. Sensory cortex and thalamus (PDF 19, p. 42), with Sensory cortical dynamics
2. Signal functions in the recurrent on-center off-surround network (PDF 20, p. 43)
3. Habituative transmitter gates (PDF 20, p. 43; repeated PDF 21, p. 44)
4. Orbitofrontal cortex, category learning, and incentive motivational learning (PDF 20, p. 43), with Orbitofrontal cortical dynamics
5. Cortical category learning and incentive motivational learning (PDF 21, p. 44)
6. Orbitofrontal BDNF (PDF 21, p. 44)
7. Amygdala and conditioned reinforcer learning (PDF 21, p. 44), with Amygdala drive representation dynamics (PDF 21) and Conditioned reinforcer learning (PDF 22, p. 45)
8. Hippocampus and adaptive timing (PDF 22, p. 45), with Adaptively-timed hippocampal learning, Adaptively-timed hippocampal activity, Adaptively-timed population output signal, Activation spectrum, Habituative transmitter spectrum, Gated signal spectrum and time cells, Spectral learning law (PDF 22 to 23, pp. 45 to 46)
9. Doubly-gated signal spectrum; Hippocampal BDNF (PDF 23, p. 46)
10. The pontine nuclei (PDF 23, p. 46), with Final common path for conditioned output
11. Results (PDF 23, p. 46), with Summary of six key simulation measures and Simulation of normal trace conditioning (PDF 23 to 24)
12. Delay conditioning with and without hippocampus (PDF 24, p. 47)
13. Delay and trace conditioning with and without amygdala (PDF 24 to 25, pp. 47 to 48)
14. Trace conditioning with and without hippocampus (PDF 28 to 30, pp. 51 to 53)
15. Delay and trace conditioning with and without thalamus or sensory cortex (PDF 30 to 31, pp. 53 to 54)
16. Conditioning, consciousness, and amnesia (PDF 31 to 32, pp. 54 to 55)
17. Anterograde and retrograde amnesia (PDF 32 to 33, p. 55)
18. Discussion (PDF 34, p. 57), with Five different types of learning interact during conditioning and memory consolidation
19. Multiple hippocampal functions: Space, time, novelty, consolidation, and episodic learning (PDF 34 to 35, pp. 57 to 58)
20. Results subsections above are part of heading 11; Table 1 (PDF 26 to 27, pp. 49 to 50) and Table 2 (PDF 36, p. 59) are tables, not headings.

Sections: 20 top-level headings (items 1 to 19 above, with item 11 counting its subsections as part of that heading).

## Content by section

**Sensory cortex and thalamus (PDF 19).** Input I_i activates sensory cell i (i = 0 for US, i = 1 for CS) through thalamus T_i, which is set equal to S_i for simplicity. Inputs are switched on and off by CS and US presentation and are passed through a saturating function I = f(σ) = 16σ/(1+3σ) of stimulus intensity σ. Sensory cells S_i compete through shunting on-center off-surround interactions (Eqs. 1 and 2) with the faster-than-linear signal function (Eq. 4). A top-down attentional signal O_i from orbitofrontal object-value categories closes a bottom-up/top-down loop with sensory cortex (Eq. 7).

**Signal function (PDF 20).** The signal f_S(S_i) has a firing threshold above the passive equilibrium and grows linearly above it (Eq. 4). The authors say the recurrent network suppresses noise and contrast-enhances activity, and keeps winning activity in short-term memory after input ends.

**Habituative transmitter gates (PDF 20 and 21).** S_mi accumulates at a constant rate to a maximum of 1 and is inactivated in proportion to the signal it gates (Eq. 6, after Abbott et al., 1997; Grossberg 1968b, 1972b, 1980). The orbitofrontal gate O_mi has the same form (Eq. 13). The authors say the gate can be presynaptic (a chemical transmitter released by axonal signals) or postsynaptic (a membrane current).

**Orbitofrontal cortex and category learning (PDF 20 to 21).** O_i receives excitation from S_i and from the amygdala (A), the hippocampus (H) and orbitofrontal BDNF (B_Oi), each gated by an adaptive weight (w_Si, w_Ai, w_Hi). Before conditioning, CS signals cannot drive other regions strongly. During US presentation, amygdala and hippocampal incentive signals reach orbitofrontal cells broadly, and only cells that get both CS and US signals fire vigorously. Category learning is the outstar-type growth of w_S1 (Eq. 9) when O_1 and S_1 are both active. The authors state that this category learning is what allows conditioned responding after consolidation, when hippocampal support is no longer needed.

**Amygdala (PDF 21 to 22).** The amygdala is simplified to one drive representation A (Eq. 14), driven by the sum of sensory inputs gated by conditioned reinforcer weights F_i (Eq. 15). It is said to model the CogEM and START amygdala (Fig. 6). The Now Print signal N (Eq. 25) is a transient increment in amygdala activity, computed as a direct amygdala output minus an inhibitory signal from interneuron E (Eq. 26). The authors say that larger A raises N in amplitude but not in duration, so learning rate changes without changing learned timing.

**Hippocampus and adaptive timing (PDF 22 to 23).** The hippocampus receives adaptively timed sensory input through a spectrum of 20 cell populations (index j) with rates r_j (Eqs. 19 to 21). Each population gives a sigmoidal signal f(x_ij) (Eq. 19), gated by a habituative transmitter y_ij (Eq. 22) to give a sampling signal g_ij (Eq. 23). Each g_ij peaks at a different time, and later peaks have broader profiles (Weber law; time cells, citing MacDonald et al., 2011). Each g_ij is gated by a long-term memory trace z_ij (Eq. 24), which approaches the Now Print signal N at a rate proportional to g_ij. The output h_ij = 8 f(x_ij) y_ij z_ij (Eq. 18) is summed over i and j to give the population output R (Eq. 17), which the authors say peaks near ISI. Spectral timing is described as an emergent property of the population. R also drives hippocampal BDNF B_H (Eq. 27) which holds hippocampal activity for longer than R.

**Pontine nuclei (PDF 23).** The pons P receives amygdala and orbitofrontal inputs and is the final common path for the CR (Eq. 28; its body is not printed on these pages). The authors say P is reported in all simulations because of its role in CR output (Kalmbach et al., 2009a, b; Siegel et al., 2012; Woodruff-Pak & Disterhoft, 2007).

**Summary of six key simulation measures (PDF 23).** The measures are R (hippocampal adaptive timing), O (orbitofrontal activity, a site of long-term consolidation in the model, Eq. 7), P (pontine output), and the activity of S, A and H for the pontine analysis. A single parameter set is used except that the US intensity varies.

**Simulation of normal trace conditioning (PDF 23 to 24).** Simulations are compared with Smith (1968) rabbit nictitating membrane trace data (Fig. 8a). Results are in Simulations below. The authors note that Smith's averaged responses show a later peak than the mean of individual responses.

**Delay conditioning with and without hippocampus (PDF 24).** Simulated hippocampal lesions before five delay trials leave pontine activity little changed (Fig. 9a), so an intact hippocampus is not required; the amygdala's role appears in the peak amplitudes. Ten trials improve learning, including at orbitofrontal cortex (Fig. 9b). The authors cite Beylin et al. (2001) for deficits at long ISIs in rats and do not simulate them, since the results vary; they suggest sensory cortical habituation at long CS durations could explain them.

**Delay and trace conditioning with and without amygdala (PDF 24 to 25).** Partial and complete amygdala lesions before training slow acquisition in delay conditioning (Fig. 10a, b). Complete lesion before training removes the hippocampal response. Lesion after training does not remove the CR (Fig. 10d), which the authors say agrees with Lee & Kim (2004) and Sosina (1992) but not McGaugh (2002) or Siegel et al. (2015). Büchel et al. (1999) reported decelerated trace conditioning after amygdala lesions. A 50% partial lesion before trace training, with retention after 60 trials, still shows severe impairments compared with 20 training trials (PDF 27).

**Trace conditioning with and without hippocampus (PDF 28 to 30).** Trace conditioning after early ablation of hippocampus shows that cortico-cortical weights must grow before hippocampal ablation (Fig. 11 to 13). Fig. 11 compares the initial-trial hippocampal response with McEchron & Disterhoft (1997) CA1 data. Fig. 12 shows that graded ablation (50% and 80%) yields smaller, then premature, responses. Extended training with 80% ablation gives only minor improvement. Fig. 13 shows that a critical post-training consolidation period exists (early versus late ablation, five and twenty trials). Removing both hippocampal and orbitofrontal BDNF after partial training blocks consolidation.

**Thalamus and sensory cortex (PDF 30 to 31).** Thalamic lesions, modelled as equivalent sensory cortex lesions (Fig. 14), slow acquisition in both paradigms, more so in trace. Extended training helps delay (Fig. 14c) and helps trace only in the no-lesion case (Fig. 14d). The authors predict that thalamic lesions made after conditioning impair retention.

**Conditioning, consciousness, and amnesia (PDF 31 to 32).** The authors link conscious awareness to sustained interaction of sensory cortex, orbitofrontal cortex and hippocampus (after Damasio, 1999, and the START model). They interpret trace conditioning as an adaptively timed cognitive-emotional resonance, mechanized as temporal-amygdala-orbitofrontal resonance supported by hippocampal feedback (Grossberg, 1999, ART claim that all conscious states are resonant states). Delay conditioning does not need the hippocampus (Fig. 9). Orbitofrontal ablation before or after five delay trials leaves the CR intact (Fig. 15a, c). Amnesics learn delay but not trace conditioning (Clark et al., 2001).

**Anterograde and retrograde amnesia (PDF 32 to 33).** The hippocampus is necessary for acquisition and consolidation of trace conditioning; medial prefrontal cortex is needed for retention of a high percentage of trace CRs (Clark et al., 2002; Clark & Squire, 1998; Gabrieli et al., 1995; McGlinchey-Berroth et al., 1997). The authors say that anterograde amnesia results if new memories cannot be consolidated because cortical insult weakens the resonance (Fig. 13c). Hippocampal injury makes new memories perish while old persist; cortical injury removes old memories that depend on cortex.

**Discussion (PDF 34 to 36).** Five learning types occur in parallel: CS category learning via thalamo-cortical and cortico-cortical circuits; conditioned reinforcement learning via thalamo-amygdala and sensory cortical-amygdala circuits; incentive motivational learning via amygdala-orbitofrontal circuits; adaptively timed learning of motivated attention via sensory cortical-hippocampal-orbitofrontal circuits; and adaptively timed learning of motor responses via cerebellum (Fig. 16, not simulated). The authors say consolidation is cortico-cortical learning driven by hippocampal endogenous activity and BDNF, and that the memory trace does not move from hippocampus to orbitofrontal cortex, which they contrast with a view that engrams are quickly learned in hippocampus and slowly transferred (the engram view is on PDF 27; the trace statement on PDF 30 cites Nadel & Moscovitch, 1997; neither is in the Discussion). They say the hippocampus also has spatial and novelty roles (ART novelty and memory search; Carpenter & Grossberg, 1993; Grossberg, 2013; spatial models Mhatre et al., 2012; Grossberg & Pilly, 2012, 2014; Pilly & Grossberg, 2012, 2014).

**Table 2 (PDF 36).** A list of the system equations (2) to (12) with their variables and values. Entries are given below in the equations table.

## Architecture and mechanisms

- Sensory cortex S_i (PDF 19, Fig. 7a): shunting on-center off-surround, with habituative gate S_mi (Eq. 6) and top-down input O_i.
- Thalamus T_i (PDF 19): set equal to S_i for computation (Eq. 3).
- Orbitofrontal cortex O_i (PDF 20, Fig. 7b): gated by w_Si, w_Ai, w_Hi, with habituative gate O_mi (Eq. 13), positive self-feedback, and BDNF B_Oi that slowly averages H (Eq. 12, PDF 21).
- Adaptive weights w_Si (Eq. 9, Fig. 7c), w_Ai (Eq. 10), w_Hi (Eq. 11) and w_Mi (Eq. 8) are outstar-learned and not reset between trials (PDF 21 and 36).
- Amygdala A with conditioned reinforcer weights F_i and inhibitory interneuron E; Now Print signal N (PDF 21 to 22, Fig. 7d).
- Hippocampal spectral timing: x_ij, f(x_ij), y_ij, g_ij, z_ij, h_ij, R (PDF 22 to 23, Fig. 7e). BDNF B_H (Eq. 27) produced by R. Hippocampal activity H (Eq. 16).
- Pontine nuclei P (PDF 23, Fig. 7g) as the common output path from A and O.
- Cortical BDNF B_Oi (Eq. 12, Fig. 7f), produced from H and w_Hi.
- Table 1 is a literature map, not a mechanism. It lists studies for hippocampal, cortical, amygdala and thalamic lesions by phase of conditioning (PDF 26 to 27).

## Equations

Equation bodies for Eqs. 1 to 16 and 19 to 28 are not printed on PDF 19 to 36. The paper prints them earlier, and they appear in full_text at the lines given under Forward and backward references. The rows below cover the expressions that are printed on these pages (inline displays and Table 2).

| Label as printed | What it defines | Equation as printed (transcribed from image) | Variables | PDF page |
|---|---|---|---|---|
| Unnumbered, after Fig. 7 text | Input from stimulus intensity σ | I = f(σ) = 16σ/(1+3σ) | I input, σ external stimulus intensity | 19 |
| Eq. 17 (text p. 45 and Fig. 11 caption) | Population output | R = Σ_{i,j} h_ij | R hippocampal adaptive timing signal, h_ij gated signal | 22; 28 (caption) |
| Eq. 18 (text p. 46; p. 45 cites "see Eq. 17") | Twice-gated signal | h_ij = 8 f(x_ij) y_ij z_ij | f sigmoidal output, y habituative transmitter, z LTM trace; 8 as printed | 22 to 23 |
| Eq. 18 (Fig. 11 text and caption d) | Twice-gated signal from sampling signal | h_ij = 8 g_ij z_ij | g sampling signal, z LTM trace | 28 |
| Eq. 23 (cited p. 45; printed in text as "gated" sampling signal) | Sampling signal | printed on PDF 22 as g_ij = f(x_ij) z_ij; Fig. 11 caption gives g_1j = f(x_1j) y_1j (Eq. 23) | g sampling signal, f, y, z | 22; 28 caption |
| Table 2 row (2) | Sensory cortical dynamics: system equation name | Body not printed on PDF 36; row lists S_i initial 0, β_S 25, I_1 = 1, I_0 = 1, 2 or 4, f_S, O_i, S_mi | S_i, β_S, I_1, I_0, f_S, O_i, S_mi | 36 |
| Table 2 row (3) | Thalamic dynamics | Body not printed; T_i = S_i (T_i ≡ S_i, Eq. 3 as referenced) | T_i, S_i | 36 |
| Table 2 row (4) | Signal function, recurrent network | max(S_i − 0.02) (printed without the ",0" of Eq. 4 in full_text) | f_S, S_i | 36 |
| Table 2 row (5) | Habituative gate, initial value | Initial value 1; S_mi per Eq. 6, O_mi per Eq. 13 | N_mi | 36 |
| Table 2 row (6) | Habituative gate, sensory cortex | Initial value 1; see Eq. 2 | S_mi | 36 |
| Table 2 row (7) | Corticocortical category learning | Initial value 0; β_O = 12.5; see Eqs. 4, 5, 12, 13, 14, 16 | O_i, β_O, f_S, w, A, H, B_Oi, O_mi | 36 |
| Table 2 row (8) | Conditioned weights, M = S, A, H | Initial 0.01, no inter-trial reset; f_M per Eq. 9 (S), Eq. 10 (A), Eq. 11 (H) | w_Mi, f_M, B_Oi, O_i | 36 |
| Table 2 row (9) | Conditioned weights, sensory cortex | Initial 0.01; see Eqs. 4, 12, 7 | w_Si, f_S, B_Oi, O_i | 36 |
| Table 2 row (10) | Conditioned weights, amygdala | Initial 0.01; see Eqs. 14, 12, 7 | w_Ai, A, B_Oi, O_i | 36 |
| Table 2 row (11) | Conditioned weights, hippocampus | Initial 0.01; see Eqs. 16, 12, 7 | w_Hi, H, B_Oi, O_i | 36 |
| Table 2 row (12) | Cortical BDNF | Initial 0; no inter-trial reset; see Eqs. 16, 11 | B_Oi, H, w_Hi | 36 |

Equation count: 5 printed expressions and 11 Table 2 rows, 16 rows in all.

Flag: the printed g_ij on PDF 22 (p. 45) reads f(x_ij) z_ij. The Fig. 11 caption on PDF 28 reads f(x_1j) y_1j, and the full_text definition of Eq. 23 uses y_ij with a threshold of 0.03. The printed text on PDF 22 is therefore a misprint for y_ij. Recorded as printed.

Flag: Eq. 18 is cited as "see Eq. 17" on PDF 22 and as Eq. 18 on PDF 23. The later citation is the consistent one.

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| β_S | 25 | none | 36 | sensory cortex excitation, Eq. 2 |
| I_1 (CS) | 1 | none | 36 | CS input |
| I_0 (US) | 1, 2 or 4 | none | 36; 20 (Fig. 8 caption) | US input; Fig. 8 uses US levels 1, 2, 4 |
| f(σ) constants | 16 and 3 | none | 19 | I = 16σ/(1+3σ) |
| firing threshold in f_S | 0.02 | none | 36 (row 4) | signal f_S, Eq. 4 |
| β_O | 12.5 | none | 36 | orbitofrontal excitation, Eq. 7 |
| initial S_i, O_i, f_S, B_Oi | 0 | none | 36 | initial values |
| initial S_mi, N_mi | 1 | none | 36 | habituative gate initial values (Eqs. 5, 6) |
| initial w_Mi, w_Si, w_Ai, w_Hi | 0.01 | none | 36 | conditioned weights, Eqs. 8 to 11 |
| number of spectral cell populations | 20 (j = 1 to 20) | none | 19 (Fig. 7 caption); 22 | activation spectrum |
| ISIs in Smith simulations | 125, 250, 500, 1,000 | ms | 20 (Fig. 8) | trace intervals |
| time range of Fig. 8 simulation | 1 to 2,000 | ms | 20 | simulated interval |
| training trials per ISI (Fig. 8) | 20 | trials | 20 (Fig. 8 caption) | acquisition |
| Smith (1968) data | 110 trials per day, 10 days | trials | 24 | experimental data |
| delay-trace US onset, duration, offset (Fig. 9 and 10 delay) | 550, 50, 600 | ms | 23 to 25 | US timing |
| delay trial count | 5 (and 10) | trials | 23 to 24 | Figs. 9, 10 |
| trace trial count and US onset (Figs. 10c, 12, 13) | 20 trials, US onset 750, duration 50 | trials; ms | 25, 29, 30 | trace protocol |
| US amplitude | 1 | none | 23, 25, 29, 30 | US level |
| amygdala excitation gain β_A (Eq. 14) | baseline 40; lowered to 30 and 20 | none | 24 | Fig. 10a |
| hippocampal lesion fractions | 50%, 80% (β_H decreased) | % | 23, 29 | Figs. 9, 12 |
| amygdala lesion fractions | 25%, 50%; 100% (Fig. 10d) | % | 25 | Fig. 10 |
| sensory cortex lesion (β_S decrease) | 25%, 50% | % | 31 | Fig. 14 |
| orbitofrontal lesion (β_O decrease) | 5%, 10% | % | 33 | Fig. 15 |
| BDNF removal | hippocampal; orbitofrontal; cortical | none | 20, 24, 30 | Fig. 8c, Fig. 13b, c |
| Fig. 13 NS trials until CS | 0, 5, 20 | trials | 30 | critical period |
| Fig. 13 acquisition trials | 5 (partial) and 20 (full) | trials | 30 | Fig. 13 |
| retention ISI 1,000 after 20 and 40 trials | peak R 0.5616 at 911 ms; 0.5393 at 949 ms; peak P 1.311 at 639 ms; 1.689 at 601 ms | arbitrary; ms | 24 | text, Fig. 8 extension |
| trace extended training | 60 trials (Fig. 12b); 40 trials (Fig. 14d) | trials | 29; 31 | extended training |

Parameter rows: 28.

## Figures and tables

- Fig. 7 (PDF 19, p. 42): schematic a to g of the processing steps for a trial. Schematic.
- Fig. 8 (PDF 20, p. 43): a, Smith (1968) trace data at four ISIs and three US levels (data). b, nSTART R for the same ISIs and US levels 1, 2, 4 (simulation). c, R for normal (solid), with no hippocampal BDNF (dashed), and with no hippocampal and no cortical BDNF (dotted) (simulation). The text on PDF 24 cites this panel for removal of orbitofrontal BDNF after acquisition; the caption does not describe that treatment. d, pontine P for retention test at ISIs 125, 250, 500, 1,000 ms (simulation).
- Fig. 9 (PDF 23, p. 46): delay conditioning with 5 (a) and 10 (b) trials, hippocampal lesions 50% and 80%. Simulation.
- Fig. 10 (PDF 25, p. 48): amygdala lesions in delay (a, b) and trace (c, d). Simulation.
- Fig. 11 (PDF 28, p. 51): a to e, initial-trial hippocampal spectrum, gates, gated signals, sampling signal, population R (simulation); f, McEchron & Disterhoft (1997) eyeblink data (data, reprinted); g, retention after 20 trials (simulation).
- Fig. 12 (PDF 29, p. 52): trace hippocampal lesion 0, 50, 80% (a); 60 trials with 80% lesion (b). Simulation.
- Fig. 13 (PDF 30, p. 53): early versus late hippocampal ablation for 5 and 20 trials, with BDNF cases a to c. Simulation.
- Fig. 14 (PDF 31, p. 54): sensory cortex lesions (a to d). Simulation.
- Fig. 15 (PDF 33, p. 56): orbitofrontal lesions (a to d). Simulation.
- Fig. 16 (PDF 35, p. 58): a, START cerebellar learning circuit (schematic, reprinted from Grossberg & Merrill, 1996); b, pontine circuits for delay and trace (schematic, reprinted from Woodruff-Pak & Disterhoft, 2007).
- Table 1 (PDF 26 to 27, pp. 49 to 50): literature map, lesion type by paradigm and phase.
- Table 2 (PDF 36, p. 59): system equations, variables and values.

## Simulations

Each simulation uses the parameters in the Parameters table unless stated.

1. Smith (1968) trace conditioning (Fig. 8b to d). Protocol: 20 acquisition trials per ISI (125, 250, 500, 1,000 ms), US levels 1, 2, 4; retention test with CS alone; R recorded. Reported: peaks near each ISI, amplitude rises with US level and short ISIs, and more spread at long ISIs. The text reports that removing orbitofrontal BDNF (B_O1) after acquisition weakens long ISIs, citing Fig. 8c. With no hippocampal BDNF (dashed) or with neither hippocampal nor cortical BDNF (dotted), R at long ISI is lower than normal (Fig. 8c). Pontine P for ISI 125 and 250 ms does not match in vivo profiles (Fig. 8d).
2. Delay conditioning with hippocampal lesions (Fig. 9). Protocol: 5 trials (a) or 10 trials (b), US onset 550, duration 50, offset 600, US level 1; β_H decreased to lesion 50% and 80%. Reported: pontine P barely changes; amygdala lesion effects visible in peaks.
3. Amygdala lesions (Fig. 10). Protocol: delay with 5 trials, β_A decreased to 25% and 50% before training (a) (a complete pre-training lesion is described in the text, PDF 25); 10 trials (b); trace with 20 trials, US onset 750 (c, 25%, 50% lesions); lesion of 100% after 20 trials before retention (d). Reported: pre-training lesion slows and reduces CR; complete pre-training lesion gives no CR; post-training lesion leaves the CR; partial trace lesion with 60 trials still impaired.
4. Trace conditioning initial trial (Fig. 11 a to e and g). Protocol: one acquisition trial; retention after 20 trials (g). Reported: R peaks near US onset at about 800 ms in (e), matching McEchron & Disterhoft (1997) (f).
5. Hippocampal lesions in trace conditioning (Fig. 12). Protocol: 20 trials, US onset 750, duration 50, US amplitude 1; β_H decreased to 50% and 80% before training (a); 60 trials with 80% (b). Reported: graded weakening and premature responses; extended training improves R and P only slightly.
6. Early versus late hippocampal ablation (Fig. 13). Protocol: 5 or 20 acquisition trials, NS interval of 0, 5 or 20 trials, ablation early or late, retention test with CS. BDNF cases: normal (a), no hippocampal BDNF (b), no hippocampal and no cortical BDNF (c). Reported: a critical post-training period in which ablation matters for partially trained animals; no effect for fully trained animals; BDNF removal in (c) produces deficits in partial training for both ablation times.
7. Thalamic and sensory cortex lesions (Fig. 14). Protocol: β_S decreased to 25% and 50%; delay 5 trials (a), trace 20 trials (b), delay 10 trials (c), trace 40 trials (d); retention test with CS. Reported: lesions weaken acquisition more in trace; extended training helps the no-lesion trace case only.
8. Orbitofrontal lesions (Fig. 15). Protocol: β_O decreased to 5% (dashed) and 10% (dotted) before delay with 5 trials (a) and trace with 20 trials (b); complete lesions after delay (c) and after trace (d). Reported: delay CR not impaired; trace CR impaired in amplitude and pontine timing. The caption says (d) follows trace conditioning with 20 trials.

## Claims, predictions, limits

- Authors' claims: the model reproduces qualitatively the Smith (1968) data across ISIs and US levels; an intact hippocampus is not needed for delay conditioning; trace conditioning needs the hippocampus during acquisition and early consolidation; orbitofrontal ablation before or after trace training impairs CR performance (Fig. 15d); amygdala is needed for acquisition but not for retention (Fig. 10d); thalamic and sensory cortex lesions affect trace more than delay.
- Predictions stated: thalamic lesions made after conditioning would impair retention (PDF 30). Amygdala and hippocampal lesions together before trace conditioning block CR learning (PDF 27). Lesions made long after trace conditioning leave strong cortico-cortical associations intact (PDF 27).
- Limits stated by authors: simulations are qualitative in places; the model lumps amygdala and hypothalamus, and does not simulate hypothalamic or basal ganglia contributions (MOTIVATOR model, Dranias et al. 2008, which the authors say can be incorporated later); cerebellar motor learning (Fig. 16) is not simulated; the Beylin et al. (2001) long-ISI deficits are not simulated; the model does not propose that memory moves from hippocampus to cortex; the Table 1 data are described as variable across preparations.
- Their explanation of data disagreements: McGaugh (2002) and Siegel et al. (2015) disagree with the post-training amygdala result; Büchel et al. (1999) reported decelerated trace learning with amygdala lesions, and a 50% partial lesion in the model still impairs learning after 60 trials.

## Relations

- Builds on: START (Grossberg & Merrill, 1992, 1996) for spectral timing and the hippocampal role in timing; CogEM for amygdala incentive motivation (Grossberg, 1975, 1984); ART for category learning and the novelty-sensitive memory search (Carpenter & Grossberg, 1993; Grossberg, 1999, 2013); MOTIVATOR (Dranias, Grossberg & Bullock, 2008; Grossberg, Bullock & Dranias, 2008) as a fuller hypothalamic and basal ganglia model not included here.
- Extends: START's cerebellar circuit (Fig. 16a, Grossberg & Merrill, 1996) with the cortical-hippocampal consolidation loop.
- Uses data and models from: Smith (1968); McEchron & Disterhoft (1997); Takehara et al. (2003); Kim et al. (1995); MacDonald et al. (2011) time cells; Woodruff-Pak & Disterhoft (2007) and Kalmbach et al. (2009a, b) for pontine output; Siegel et al. (2012).
- Contrasts with: McGaugh (2002) and Siegel et al. (2015) on amygdala after training; the hippocampal-to-neocortex transfer model of consolidation (cited as "some have proposed" without a citation on these pages; the Discussion contrasts it); Nadel & Moscovitch (1997) on the trace moving from hippocampus to orbitofrontal cortex; Beylin et al. (2001) on long-ISI deficits.
- Takehara et al. (2003) treat the orbitofrontal ablation effect as a failure to retain or retrieve, not a timing failure. The authors say their model's reading, that orbitofrontal cortex reads out the CR through the pons, is consistent with that interpretation (PDF 32).

## Forward and backward references

- Defined earlier, not on PDF 19 to 36: Eqs. 1, 2, 4 to 16 (Eqs. 2 to 16 for sensory cortex, orbitofrontal cortex, weights, amygdala, hippocampus), Eqs. 19 to 28 (hippocampal spectrum, gates, z_ij, N, E, B_H, P). In full_text these are at lines 1132 to 1341 (Eq. 1 at line 1132, Eq. 4 at 1159, Eq. 7 at 1183, Eq. 14 at 1229, Eq. 16 at 1248, Eq. 17 at 1256, Eq. 18 at 1260, Eq. 19 at 1270, Eq. 21 at 1278, Eq. 23 at 1288, Eq. 24 at 1294, Eq. 25 at 1307, Eq. 27 at 1325, Eq. 28 at 1335). These lines are a reference for location, not a summary.
- Constants defined in those earlier equations and used here: 0.01 in f(x), 8 in Eq. 18, 15 and 2 in Eq. 16, 40 in Eq. 26, 25 in Eq. 27. The equation bodies are not transcribed here because they are not on these pages.
- Symbols used here and defined earlier: A, H, E, N, B_H, B_Oi, w_Mi, f_M, R, P, β_A, β_H, β_S, β_O.
- Later parts depend on this segment: the Discussion (PDF 34 to 36) refers forward to Fig. 18 (complete circuit diagram, cited on PDF 19 and 28), to Fig. 17 (novelty potentials) and to Fig. 3 (ART novelty). Fig. 18 is outside this segment.
- Table 2 refers back to Eqs. 2 to 16 for every row.

## Page log

page_view: p. 19 — Fig. 7 schematic a to g, Sensory cortex and thalamus text (p. 42).
page_view: p. 20 — Fig. 8 (a data, b to d simulations), Signal functions, Habituative transmitter gates, Orbitofrontal cortex (p. 43).
page_view: p. 21 — Text: Cortical category learning, Orbitofrontal BDNF, Habituative transmitter gates, Amygdala drive (p. 44).
page_view: p. 22 — Text: Conditioned reinforcer learning, Hippocampus and adaptive timing, Adaptively-timed hippocampal activity; Eq. 17 and 18 inline (p. 45).
page_view: p. 23 — Fig. 9 (delay, hippocampal lesions, a and b); Hippocampal activity, Pontine nuclei, Results (p. 46).
page_view: p. 24 — Text: Summary of six measures, Simulation of normal trace, Delay conditioning with and without hippocampus (p. 47).
page_view: p. 25 — Fig. 10 (amygdala lesions a to d) and caption; Delay and trace with and without amygdala text (p. 48).
page_view: p. 26 — Table 1 (hippocampus and cortex rows) (p. 49).
page_view: p. 27 — Table 1 continued (amygdala, thalamus rows); text on lesion results and discussion (p. 50).
page_view: p. 28 — Text on trace hippocampus; Fig. 11 (a to g) and caption; Eq. 17 caption (p. 51).
page_view: p. 29 — Fig. 12 (a and b) and caption; text on consolidation and BDNF (p. 52).
page_view: p. 30 — Fig. 13 (a to c) with caption; text on thalamus (p. 53).
page_view: p. 31 — Fig. 14 (a to d) and caption; text on consciousness (p. 54).
page_view: p. 32 — Text: consciousness and resonance, Anterograde and retrograde amnesia (p. 55).
page_view: p. 33 — Fig. 15 (a to d) and caption; text on amnesia summary (p. 56).
page_view: p. 34 — Text: Discussion, five types of learning, hippocampal functions (p. 57).
page_view: p. 35 — Fig. 16 (a START cerebellar circuit, b pontine circuits) and caption; text on spatial and temporal representations (p. 58).
page_view: p. 36 — Table 2, system equations (2) to (12) with variables and values (p. 59).

Bibliography pages in this segment: none.

## Segment check

Second reader, checked against the page images sv-19 to sv-36 (200 dpi) and the text layer. Pages 20, 19, 22, 23, 25, 28, 29, 30, 33 and 36 were viewed as images in this check; the rest were checked on the text layer only.

Counted. Eight displayed expressions are printed on these pages: I = f(σ) (PDF 19); R = Σ h_ij (PDF 22); h_ij = 8 f(x_ij) y_ij z_ij (PDF 22 and 23); g_ij = f(x_ij) z_ij (PDF 22); h_ij = 8 g_ij z_ij (PDF 28 text); and three in the Fig. 11 captions, g_1j = f(x_1j) y_1j, h_1j = 8 g_1j z_1j and R = Σ_j h_1j. The five expression rows above cover all eight. Table 2 has 11 system rows (2) to (12); all are present. Equation bodies for Eqs. 1 to 16 and 19 to 28 are not on these pages, as stated above. Parameter rows: 28, all present. Figures 7 to 15 (nine figures) are present; Table 1 is added below; Table 2 is complete. Printed headings: every heading and subheading in the segment text is listed in the section list; none missing. Page log: lines for PDF 19 to 36, all 18 present; nothing added.

Corrected (old to new):
1. Fig. 8c: "R with no hippocampal BDNF and with no cortical BDNF" to three curves: normal (solid), no hippocampal BDNF (dashed), no hippocampal and no cortical BDNF (dotted). The text attributes orbitofrontal BDNF removal to this panel; the caption does not.
2. Sim. 1: "Without hippocampal or cortical BDNF" to the dashed and dotted curves specifically, and the orbitofrontal removal attributed to the text.
3. Sim. 3: "(partial 25%, 50%, complete) ... (a)" to panel (a) shows 25% and 50% only; the complete pre-training lesion is in the text on PDF 25.
4. Pontine paragraph: "P = A + O_1 as in full_text" removed; Eq. 28 is not printed on these pages.
5. Parameter row, firing threshold 0.02: page cell "20" removed; PDF 20 gives the threshold in words, and 0.02 is printed only in Table 2 (PDF 36).
6. Parameter row, BDNF removal: pages "23, 30" to "20, 24, 30"; PDF 23 has no removal text, the orbitofrontal removal text is on PDF 24 and Fig. 8c on PDF 20.

Not checked against these pages: the constants and equation numbers in the "Forward and backward references" section (0.01, 15, 2, 40, 25 and the threshold 0.03 in the Eq. 23 flag) come from full_text, outside PDF 19 to 36. They are left as written and need a check against PDF 9 to 18 or the references.

Table 1 (PDF 26 to 27), transcribed. Each cell lists the studies printed in it.
- Hippocampus, delay. Before: acquisition YES (Berger 1984; Chen et al. 1995; Daum et al. 1996; Ivkovich & Thompson 1997; Lee & Kim 2004; Port et al. 1986; Schmaltz & Theios 1972; Shors et al. 1992; Solomon & Moore 1975; Weizenkratz & Warrington 1979). Early: retention YES (Akase et al. 1989; Orr & Berger 1985; Port et al. 1986); retention NO, long ISI (Beylin et al. 2001). Late: retention YES (Akase et al. 1989).
- Hippocampus, trace. Before: acquisition NO (Anagnostaras et al. 1999; Berry & Thompson 1979; Clark & Squire 1998; Garrud et al. 1984; Gabrieli et al. 1995; Ivkovich & Thompson 1997; James et al. 1987; Kaneko & Thompson 1997; Kim et al. 1995; Little et al. 1984; McGlinchey-Berroth et al. 1997; Orr & Berger 1985; Flores & Disterhoft 2009; Schmajuk et al. 1994; Schmaltz & Theios 1972; Solomon & Moore 1975; Solomon et al. 1990; Weiss & Thompson 1991a,b; Woodruff-Pak 2001). Early: retention NO (Kim et al. 1995; Moyer et al. 1990; Takehara et al. 2003); retention YES, short ISI (Walker & Steinmetz 2008). Late: retention YES (Kim et al. 1995; Takehara et al. 2003).
- Cortex, delay. Before: acquisition YES (Mauk & Thompson 1987; McLaughlin et al. 2002; Oakley & Russell 1972; Takehara et al. 2003; Yeo et al. 1984). Early and late: retention YES (Oakley & Steele Russell 1972; Takehara et al. 2003; Yeo et al. 1984).
- Cortex, trace. Before: acquisition YES (Frankland & Bontempi 2005; McLaughlin et al. 2002, short ISI; Oakley & Steele Russell 1972; Simon et al. 2005; Takehara et al. 2003; Yeo et al. 1984); acquisition impaired (Kronforst & Disterhoft 1998; McLaughlin et al. 2002, long ISI; Weible et al. 2000). Early: retention YES (Frankland & Bontempi 2005; Oakley & Steele Russell 1972; Simon et al. 2005; Takehara et al. 2003; Yeo et al. 1984). Late: retention NO (Frankland & Bontempi 2005; Oakley & Steele Russell 1972; Powell et al. 2001; Simon et al. 2005; Takehara et al. 2003; Yeo et al. 1984).
- Amygdala, delay. Before: acquisition YES but decelerated (Bechara et al. 1995; Blankenship et al. 2005; Lee & Kim 2004). Early: retention YES but impaired (Lee & Kim 2004; McGaugh 2002). Late: retention YES (Lee & Kim 2004).
- Amygdala, trace. Data not found in any phase. Predicted: acquisition YES but decelerated (before); retention YES (early and late), citing Büchel et al. 1999 and Chau & Galvez 2012.
- Thalamus, delay. Before: acquisition YES but decelerated (Buchanan & Thompson 1990; Halverson & Freeman 2006). Early and late: data not found; predicted retention YES but impaired.
- Thalamus, trace. Before: acquisition YES but decelerated (Halverson, Poremba & Freeman 2008; Powell & Churchwell 2002). Early and late: data not found; predicted retention YES but impaired.

Source conflict left as printed: the text (PDF 24) cites Fig. 8c for removal of orbitofrontal BDNF, and the Fig. 8c caption describes hippocampal and cortical BDNF removal only.
