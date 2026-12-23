# 1.12.369 segment 1 of 3: PDF pages 1-16

Grossberg, S. and Schmajuk, N. A. (1987), Psychobiology 15(3), 195-240. PDF page N is printed page N+194. This segment covers PDF pages 1-16 (printed 195-210). Section 16 ends and the text of Section 17 is cut at the foot of PDF page 16 ("In these simulations, CS1 ..."); its continuation is on PDF page 17, in segment 2.

## Scope

PDF pages 1-16. Printed headings with their PDF pages:

- Title, abstract: PDF 1 (printed 195)
- 1. Introduction: The Analysis of Distributed Neural Architectures: PDF 1-5
- PART I, 2. Simulating the Mechanism of Conditioned Reinforcement: PDF 5
- 3. The READ Circuit: A Synthesis of Opponent Processing and Associative Learning Mechanisms: PDF 5
- 4. Qualitative Properties of a Gated Dipole: PDF 6
- 5. Comparison With the Solomon and Corbit Opponent-Process Model: PDF 8
- 6. Laws for a READ Circuit, READ I EQUATIONS: PDF 8
- 7. Tonic Arousal, Phasic US Input, and Feedback Signaling: PDF 9
- 8. Gating Fast Signals with Slowly Habituating Transmitters: PDF 9
- 9. Normalized Opponent Interactions: PDF 9
- 10. Positive and Negative Conditioned Reinforcer Inputs: Total Context Versus Individual Cue: PDF 10
- 11. Context-Dependent Adaptation Level and Associative Averaging: PDF 10-11
- 12. Associative Learning: Learned LTM Increases or Decreases Gated by CS Read-Out: PDF 12
- 13. Dissociation of LTM Read-In and Read-Out: A Possible Role for Dendritic Spines: PDF 12-13
- 14. Decoupling the Normalization and Opponent-Processing Stages (READ II EQUATIONS): PDF 13
- 15. Comparison With Alternative Conditioning Models: PDF 14
- 16. Presynaptic Gating Versus Postsynaptic-to-Presynaptic Feedback (READ III EQUATIONS): PDF 14-15
- 17. Computer Simulations With the Read I Circuit: No Passive Extinction: PDF 15-16 (begins PDF 15)

The segment is Part I of the paper (Sections 2 to 18 per the existing note). It states the READ circuit (a recurrent associative gated dipole): a gated-dipole opponent process joined to an associative learning law and a limited-capacity STM. It derives the circuit's equations in three variants (READ I, II, III), argues that the variants are functionally similar, and sets up the five conditioning protocols that Section 17 simulates. Section 17 results are not on these pages.

## Content by section

Abstract (PDF 1). The model explains acquisition and extinction of conditioned excitors and inhibitors. It uses a READ circuit that joins associative learning to a recurrent gated dipole. Claims: opponent extinction can extinguish conditioning actively even without passive decay. It exploits a dissociation of read-in and read-out, which "may be achieved by locating the associative mechanism at dendritic spines". The abstract says the same mechanisms "have elsewhere been used to explain" blocking, unblocking, overshadowing, latent inhibition, superconditioning, inverted U in conditioning as a function of inter-stimulus interval, anticipatory conditioned responses, the partial reinforcement acquisition effect, learned helplessness and vicious-circle behavior. It also claims conditioning and nonextinction of a conditioned inhibitor, and inhibition as "slave" and "comparator" processes.

1. Introduction (PDF 1-5). Argues for real-time (not only formal) theories of conditioning, against the Rescorla-Wagner model: "the Rescorla-Wagner model cannot be consistently embedded into an explicit real-time model (Grossberg, 1982a)" (PDF 2). Describes the ART circuit (Carpenter & Grossberg 1985, 1987; Grossberg 1976b, 1987a) with its STM and LTM traces, and the cognitive-reinforcement circuit (Figure 2). A gated dipole is "a minimal neural-network opponent process" with a sustained habituative on-response and a transient off-response (antagonistic rebound) (PDF 3-4). Part I analyses READ circuit variants quantitatively; Part II uses those results for qualitative explanation of conditioning experiments, citing Lysle and Fowler (1985) and Miller and Schachtman (1985) (PDF 4-5). Mechanisms of attention, expectation, orienting, sensory and cognitive chunking, motor learning and sensory-motor planning are "no less important" and are reported elsewhere (Bullock & Grossberg, in press; Carpenter & Grossberg 1987, in press a, in press b; Cohen & Grossberg 1986, 1987; Grossberg 1987a; Grossberg & Kuperstein 1986; Grossberg & Levine, in press) (PDF 5).

2. Simulating the Mechanism of Conditioned Reinforcement (PDF 5). Introduces four conditioning event types (primary excitatory, secondary excitatory, primary inhibitory, secondary inhibitory) using CS1, CS2 and US (Figure 4). Secondary conditioning: CS2 precedes a conditioned reinforcer CS1. Inhibitory conditioning: the CS follows the offset of a US or of a conditioned reinforcer. Simultaneous CS presentation is used because the isolated READ circuit has no blocking; the text says this "has much the same effect" as onset of a sustained CS1 before onset of CS2 (PDF 16).

3. READ circuit synthesis (PDF 5). Gated dipole opponent process, contrasted with the Solomon & Corbit (1974) model. Sections 6-16 derive equations; 17 and 18 simulate; 19-31 (Part II) give qualitative explanations.

4. Qualitative properties of a gated dipole (PDF 6-7). Four ingredients: slowly habituating transmitters, opponent on/off channels, phasic CS or US inputs, and a tonic arousal input I that "equally perturbs both channels". Transmitter gating T = Sy (Eq 1); habituation Eq 2; equilibrium Eq 3. The overshoot and undershoot of T come from the slow habituation of y to fast changes of S (Figure 6, PDF 7). Phasic input J is on-channel only; the off-channel receives constant I; the off-channel rebound is the antagonistic rebound after J shuts off (PDF 7). Outputs are rectified at a nonnegative threshold (PDF 8).

5. Comparison with Solomon and Corbit (PDF 8). The overshoot and undershoot in the gated dipole come from habituation of the on-channel transmitter gate. In the Solomon (1982) model (Figure 7) they come from subtraction of two opponent processes with similar time scales, with the b process "aroused via the arousal of a" (Solomon & Corbit 1974, p. 126). The text argues that the Solomon and Corbit model is not defined by a dynamic model and so does not explain why the a and b maxima and delays take the values they do (PDF 8).

6. Laws for a READ circuit (PDF 8). The simplest variant is READ I (Figure 3). Variables: x_i potentials, y_i transmitter gates, Z_kl LTM traces abutting the on- and off-channels (PDF 8). Equations 4-18 are listed on PDF 8-9.

7. Tonic arousal, US input, feedback (PDF 9). I sets baseline sensitivity and drives antagonistic rebounds. J is a primary US, not a conditioned reinforcer. f(x7) and f(x8) convert the channels into positive feedback loops. Passive decay -Ax_i returns potentials to 0, with the same A in all equations.

8. Gating fast signals with slowly habituating transmitters (PDF 9). Eqs 6-7 are the transmitter equations (same as Eq 2), with S = g(x1) and S = g(x2). Eqs 8-9 are gated activations; the gated potentials average the gated signals at rate -A.

9. Normalized opponent interactions (PDF 9-10). Eqs 10-11 are shunting membrane equations (Eq 18 gives the general form, C dV/dt = (V^p - V)g^p + (V^+ - V)g^+ + (V^- - V)g^-; "C ... scaled to equal 1 for convenience"; the additive Eqs 4, 5, 7, 8 are approximations to Eq 18). Equilibrium: x5 is a ratio scale. With E = F, x5 = E(x3-x4)/(A+x3+x4) (Eq 21), so x5 > 0 only when x3 > x4 (PDF 10). Eq 23: sgn(x5) = -sgn(x6). "In summary, if E=F, then x5 and x6 compute a normalized opponent process" (PDF 10).

10. Positive and negative conditioned reinforcer inputs (PDF 10). x7 reads out the normalized opponent signal [x5]+ plus the sum L Σ Sk zk7 (total positive conditioned reinforcer signal). Sk zk7 > Sk zk8 defines a positive conditioned reinforcer (Eqs 25-26); total context inequalities are Eqs 27-28. "A positive conditioned reinforcer context can obtain even if it contains active negative reinforcers, and vice versa" (PDF 10).

11. Context-dependent adaptation level (PDF 10-11). Adaptation level I is the tonic baseline; conditioned reinforcers shift it through f(x7), f(x8). Eqs 29-30 give approximate equilibria; Eqs 31-32 give the circuit's effective equations with the adaptation level I-hat (Eq 33, minimum of two expressions) and the net input Delta (Eq 34). Under normalization (Eq 35, sum of Sk constant), I-hat and Delta are "associative averaging, rather than summation" (Eq 36). Figure 8 (PDF 11): (a) large on-channel total input, small off-channel total input gives small I and large positive Delta; (b) large total inputs to both channels gives large I and small Delta. A potent contextual positive reinforcer "can interfere with conditioning of a discrete CS as a negative reinforcer" (PDF 11). The text says "an important constraint on the terms I and Delta (see Part II for details)" (PDF 11).

12. Associative learning (PDF 12). Eq 14 is the associative learning law. Grossberg (1969a) is cited as its origin. Direct neurophysiological evidence cited: Levy (1985), Levy, Brassel & Moore (1983), Levy & Desmond (1985), Rauschecker & Singer (1979), Singer (1983). When Sk > 0 the LTM trace time-averages [x5]+ at rate proportional to Sk (Eq 38 closed form, PDF 12).

13. Dissociation of read-in and read-out (PDF 12-13). Read-out is the potential x7 (Eq 12); read-in is Eq 14, which uses [x5]+ and not x7. Figure 9 (PDF 12) gives a dendritic-spine microarchitecture after Grossberg (1975, Section 21, p. 320). Quoted there: spines make "it ... much harder for a signal to pass between spines than from a spine to the cell body" (PDF 13; the text quotes Grossberg 1975). Supporting: Lynch (1986) on spine plasticity; Cohen & Grossberg (1987) on chunking; the text says "direct experimental evidence relevant to this prediction seems as yet to be lacking" (PDF 13). Section 24 (opponent extinction) and Sections 27-28 (extinction of excitors and non-extinction of inhibitors) are cited as the uses of this property (PDF 12, 15 forward references).

14. READ II (PDF 13). Figure 10 (PDF 13) is mathematically equivalent to READ I, with normalization and opponent processing split into two stages. The motivation given: the inhibitory saturation point -F is often much smaller than E, so E >> F; "cells are known to exist in which F is approximately zero (e.g., the bipolar cells of the retina; Grossberg 1987b; Werblin 1971)". READ II equations 39-48 are on PDF 13-15.

15. Comparison with alternative models (PDF 14). Rescorla & Wagner (1972), Sutton & Barto (1981): one equation for LTM learning. Pearce & Hall (1980): several equations. Grossberg (1982a) itemised experiments these models cannot explain (PDF 14). The READ II equations "emphasize ... that qualitatively different types of processes, such as gated-dipole opponent processes and CS-gated associative learning processes, interact with one another to generate these properties as an emergent property" (PDF 14). The claim is that these circuits "have stood the test of time and of subsequent data" (PDF 14).

16. Presynaptic gating versus postsynaptic-to-presynaptic feedback (PDF 14-15). READ III (Figure 11, PDF 14) learns by correlation of two presynaptic signals, not by correlation of presynaptic and postsynaptic signals. The authors say it is "both physically and mathematically distinct from" READ I and II but "remarkably similar, both qualitatively and quantitatively" in simulation (PDF 14). Its learning requires a single output signal to presynaptically modulate every LTM trace on its channel. The text says "in the absence of a specialized anatomical organization, their realization in vivo would be inconvenient at best" (PDF 14). Authors say the READ III result "do[es] not, in themselves, rule out a purely presynaptic site for conditioning" (PDF 15). Cited support: Hawkins, Abrams, Carew & Kandel (1983); Alkon (1979, 1984a, 1984b); Levy (1985); Levy & Desmond (1985); Rauschecker & Singer (1979); Singer (1983); Grossberg & Levine (in press).

READ III equations 47-48 (PDF 15).

17. Simulations (PDF 15-16). Parameters are fixed across each series, with several experimental input pairings. "Individual parameters were altered and another complete series of simulations was undertaken" (PDF 15). The simulations test READ I, five input combinations (Figure 12, PDF 16). Section 17 begins with the Figure 12 protocols (PDF 15-16). The text says the simulations are "necessary but not sufficient to explain conditioning in vivo" (PDF 15). Results appear after PDF 16. Passive extinction: "such decay may occur in some parameter ranges, but ... essentially perfect conditioned reinforcer memory obtains in other parameter ranges" (PDF 15). Active extinction: auxiliary circuits match expectations against events; a mismatch causes a novelty arousal burst that can produce an antagonistic rebound (PDF 15).

## Architecture and mechanisms

- Gated dipole (PDF 4, Figure 3, PDF 4; Figure 5, PDF 6): on-channel x1 -> x3 (gated by transmitter y1, Eq 8); off-channel x2 -> x4 (gated by y2, Eq 9); normalized opponent interactions x5 (on) and x6 (off) (Eqs 10-11). Output O1 = [x5]+ (Eq 16), O2 = [x6]+ (Eq 17).
- Transmitter gate: slow habituation and recovery (Eq 2), with the "tonically aroused" gate providing the antagonistic rebound (PDF 7-8).
- Feedback loops: f(x7) into x1 (Eq 4); f(x8) into x2 (Eq 5). Recurrence is the feature that makes the circuit a READ circuit (PDF 4).
- CS-gated LTM: LTM traces Zk7 (on) and Zk8 (off) gate the sensory output Sk (Eqs 12-13), with learning Eqs 14-15 (PDF 8-9).
- Read-in / read-out dissociation: x7 reads out (Eq 12) but does not enter Eq 14; Figure 9 gives dendritic spine realisation (PDF 12).
- READ II: normalization in Eqs 39-40; the opponent stage has no separate equation and is implicit in the [x5 - x6]+ and [x6 - x5]+ inputs of Eqs 41-46 (PDF 13-14). READ III: learning by presynaptic correlation (Figure 11).
- Context and adaptation level: I-hat (Eq 33), Delta (Eq 34), normalization constraint (Eq 35) (PDF 11).
- Limited capacity STM: normalization constraint sum Sk = S (Eq 35) is the STM limit (PDF 11).
- Sensory-cognitive circuit (ART, Figure 1, PDF 2) and cognitive-reinforcement circuit (Figure 2, PDF 3): the READ circuit is one of several model circuits; the drive representation D and incentive motivation are described (PDF 3). The drive level is "assumed to be large and constant" in the simulations (Figure 2 caption, PDF 3).

## Equations

Rows follow the printed numbers. Equations appear in PDF order (equation text transcribed from the 200 dpi page images, PDF 6-15). Units are not given in the text. Equation 37 does not appear on these pages: the printed numbering runs from 36 to 38 (PDF 11 and 12).

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (1) | Gated transmitter output | T = S y | S input, y transmitter gate, T gated output | 6 |
| (2) | Transmitter habituation and recovery | d/dt y = B(1 - y) - C S y | B, C positive constants; S input | 6 |
| (3) | Equilibrium transmitter under constant S | y = B / (B + C S) | as (2) | 7 |
| (4) | On-potential, READ I | d/dt x1 = -A x1 + I + J + f(x7) | I arousal, J primary US input, f(x7) nonnegative feedback, A decay | 8 |
| (5) | Off-potential, READ I | d/dt x2 = -A x2 + I + f(x8) | as (4) | 9 |
| (6) | On-transmitter | d/dt y1 = B(1 - y1) - C g(x1) y1 | S = g(x1) | 9 |
| (7) | Off-transmitter | d/dt y2 = B(1 - y2) - C g(x2) y2 | S = g(x2) | 9 |
| (8) | Gated on-activation | d/dt x3 = -A x3 + D g(x1) y1 | D gain | 9 |
| (9) | Gated off-activation | d/dt x4 = -A x4 + D g(x2) y2 | D gain | 9 |
| (10) | Normalized opponent on-activation (shunting) | d/dt x5 = -A x5 + (E - x5) x3 - (x5 + F) x4 | E, F saturation constants | 9 |
| (11) | Normalized opponent off-activation | d/dt x6 = -A x6 + (E - x6) x4 - (x6 + F) x3 | E, F | 9 |
| (12) | On-activation by CS inputs | d/dt x7 = -A x7 + G[x5]+ + L sum_k S_k z_k7 | G, L gains; [w]+ = max(w,0); S_k sensory output; z_k7 on-LTM | 9 |
| (13) | Off-activation by CS inputs | d/dt x8 = -A x8 + G[x6]+ + H sum_k S_k z_k8 | G; H (printed H, not L) gain; z_k8 off-LTM | 9 |
| (14) | On-conditioned reinforcer learning | d/dt z_k7 = S_k(-K z_k7 + L[x5]+) | K decay; L gain | 9 |
| (15) | Off-conditioned reinforcer learning | d/dt z_k8 = S_k(-K z_k8 + L[x6]+) | as (14) | 9 |
| (16) | On-output signal | O1 = [x5]+ | | 9 |
| (17) | Off-output signal | O2 = [x6]+ | | 9 |
| (18) | General shunting equation | C dV/dt = (V^p - V) g^p + (V^+ - V) g^+ + (V^- - V) g^-  | C capacitance (set to 1); V^p, V^+, V^- saturation potentials; g conductances; V potential | 9 |
| (19) | Equilibrium of x5 under (10) | x5 = (E+F)(x3+x4)/(A+x3+x4) [x3/(x3+x4) - F/(E+F)] | as (10) | 10 |
| (20) | Condition for x5 > 0 | x3/(x3+x4) > F/(E+F) | | 10 |
| (21) | x5 with E = F | x5 = E(x3 - x4)/(A + x3 + x4) | E = F (READ I choice) | 10 |
| (22) | x6 with E = F | x6 = E(x4 - x3)/(A + x3 + x4) | as (21) | 10 |
| (23) | Opponent sign relation | sgn(x5) = -sgn(x6) | | 10 |
| (24) | Signum | sgn(w) = +1 if w > 0; 0 if w = 0; -1 if w < 0 | | 10 |
| (25) | Positive conditioned reinforcer, single sensory event | z_k7 > z_k8 | | 10 |
| (26) | Negative conditioned reinforcer, single sensory event | z_k7 < z_k8 | | 10 |
| (27) | Positive conditioned reinforcer context | sum_k S_k z_k7 > sum_k S_k z_k8 | | 10 |
| (28) | Negative conditioned reinforcer context | sum_k S_k z_k7 < sum_k S_k z_k8 | | 10 |
| (29) | Approximate equilibrium of x7 | x7 ~= (G/A)[x5]+ + (L/A) sum_k S_k z_k7 | | 11 |
| (30) | Approximate equilibrium of x8 | x8 ~= (G/A)[x6]+ + (L/A) sum_k S_k z_k8 | | 11 |
| (31) | Effective equation for x1 | d/dt x1 ~= -A x1 + I + J + (MG/A)[x5]+ + (ML/A) sum_k S_k z_k7 | M in f(x7) = M x7; MG, ML read as products M G and M L (inferred) | 11 |
| (32) | Effective equation for x2 | d/dt x2 ~= -A x1 + I + (MG/A)[x6]+ + (ML/A) sum_k S_k z_k8 | printed "-A x1" in the x2 equation; probably a typo for -A x2 | 11 |
| (33) | Adaptation level, minimum of two terms | I-hat = min[ I + J + (ML/A) sum_k S_k z_k7 , I + (ML/A) sum_k S_k z_k8 ] | I-hat adaptation level | 11 |
| (34) | Net input signal | Delta = J + (ML/A) sum_k S_k (z_k7 - z_k8) | Delta net rebound / conditioning input | 11 |
| (35) | Normalization constraint | sum_k S_k = S = constant | S total STM activation | 11 |
| (36) | Associative averaging term | sum_k S_k (z_k7 - z_k8) | weights are net LTM strengths | 11 |
| (37) | not printed | number absent from the text layer and page images | | 11-12 |
| (38) | Closed-form LTM integral | z_k7(t) = z_k7(t0) e^{-K S_k (t - t0)} + L integral_{t0}^{t} [x5(v)]+ e^{-K S_k (t - v)} dv | time-average of [x5]+ at rate proportional to S_k | 12 |
| (39) | READ II normalized on-activation | d/dt x5 = -A x5 + (E - x5) x3 - x5 x4 | F = 0 in READ II; product term | 13 |
| (40) | READ II normalized off-activation | d/dt x6 = -A x6 + (E - x6) x4 - x6 x3 | as (39) | 13 |
| (41) | READ II on-activation by CS | d/dt x7 = -A x7 + G[x5 - x6]+ + L sum_k S_k z_k7 | | 13 |
| (42) | READ II off-activation by CS | d/dt x8 = -A x8 + G[x6 - x5]+ + L sum_k S_k z_k8 | | 14 |
| (43) | READ II on-LTM learning | d/dt z_k7 = S_k(-K z_k7 + L[x5 - x6]+) | | 14 |
| (44) | READ II off-LTM learning | d/dt z_k8 = S_k(-K z_k8 + L[x6 - x5]+) | | 14 |
| (45) | READ II on-output | O1 = [x5 - x6]+ | | 14 |
| (46) | READ II off-output | O2 = [x6 - x5]+ | | 14 |
| (47) | READ III on-activation by CS | d/dt x7 = -A x7 + G[x5]+ + L sum_k S_k z_k7 | normalized, not opponent, signal x5 | 15 |
| (48) | READ III off-activation by CS | d/dt x8 = -A x8 + G[x6]+ + L sum_k S_k z_k8 | as (47) | 15 |

Notes on the table: Equations 4-9, 39-40 and 43-46 are said to be the same across READ II and III (PDF 15). Equation 13 is printed with H; Equation 48 is printed with L. Equations 41 and 42 carry the G[x5 - x6]+ and G[x6 - x5]+ forms.

## Parameters

Symbols with values or settings given on these pages. No numerical value is given for any of them on PDF 1-16.

- A: passive decay rate. "The same parameter A was chosen in all of these equations" (PDF 9). Used in Eqs 4-5, 8-13, 39-42.
- B, C: positive constants of transmitter habituation and recovery (Eq 2, PDF 6). Eqs 6-7 use the same B and C.
- C in Eq 18: capacitance "scaled to equal 1 for convenience" (PDF 9).
- D: gain on the gated signal (Eqs 8-9, PDF 9).
- E: excitatory saturation constant (Eqs 10-11, PDF 9). E >> F is often the biological case (PDF 13).
- F: inhibitory saturation constant (Eqs 10-11, PDF 9). Set F = E in READ I (PDF 10). Set F = 0 in READ II (PDF 13).
- G: gain on the normalized opponent signal into x7 and x8 (Eqs 12-13, 29-30, PDF 9-11).
- H: gain on the off-channel LTM term in Eq 13 (PDF 9). Printed H; not defined elsewhere on these pages.
- I: tonic arousal. Sets baseline sensitivity and energises antagonistic rebounds (PDF 9). Adaptation level I-hat is defined in terms of I (Eq 33).
- J: primary US input to the on-channel (PDF 9). Not a conditioned reinforcer.
- K: decay of LTM traces (Eqs 14-15, PDF 9).
- L: gain on the associative learning term and on the total CS input (Eqs 12, 14, PDF 9).
- M: feedback gain. f(x7) = M x7 and f(x8) = M x8 "in our computer simulations" (PDF 11). MG and ML appear in Eqs 31-33 (inferred products).
- S: total normalized sensory activation, sum_k S_k = S constant (Eq 35, PDF 11). Value not given.
- Drive level: "assumed to be large and constant" in the simulations (Figure 2 caption, PDF 3).
- Trial protocol (PDF 15-16): 10 acquisition trials, 10 extinction trials (protocols a, b), 10 secondary conditioning trials (protocols c, d), protocol e (partial reinforcement) begun at foot of PDF 16. Time axis of Figure 12 runs from 1 to 20 with no unit given (PDF 16).

Total parameter entries: 14 symbols (A, B, C, D, E, F, G, H, I, J, K, L, M, S) and 3 trial-count settings.

## Figures and tables

- Figure 1 (PDF 2): schematic of an ART circuit (a) attentional and orienting subsystems; (b) drive representations and trainable pathways. Reproduced from Carpenter & Grossberg (in press, Quantitative Analyses of Behavior, vol. 8).
- Figure 2 (PDF 3): schematic cognitive-reinforcement circuit: sensory representations, STM competition, incentive motivational learning, conditioned reinforcer learning, response learning. Schematic.
- Figure 3 (PDF 4): schematic READ I circuit: recurrent gated dipole with LTM traces Zk7, Zk8. Schematic.
- Figure 4 (PDF 5): schematic input combinations (a) primary excitatory; (b) secondary excitatory; (c) primary inhibitory; (d) secondary inhibitory. In (b) the two CS onsets are synchronous, because an isolated READ circuit does not block; staggered CS1-CS2 onsets are needed when blocking is added (Part II).
- Figure 5 (PDF 6): feedforward gated dipole. Sustained on-response and transient off-rebound to a pulse J with arousal I. Schematic of qualitative behaviour.
- Figure 6 (PDF 7): output T, transmitter y, input S (FAST, SLOW). Schematic of overshoot and habituation.
- Figure 7 (PDF 8): Solomon (1982) opponent model with overshoot and undershoot from a and b processes. Schematic.
- Figure 8 (PDF 11): (a) large on-channel and small off-channel total input; (b) large total inputs to both channels. Schematic.
- Figure 9 (PDF 12): dendritic spine microarchitecture for LTM read-in and read-out. Schematic.
- Figure 10 (PDF 13): READ II circuit. Schematic.
- Figure 11 (PDF 14): READ III circuit (presynaptic learning). Schematic.
- Figure 12 (PDF 16): input series in real time, five protocols (a) to (e): primary excitatory, primary inhibitory, secondary excitatory, secondary inhibitory, partial reinforcement. Timing diagram of CS1, CS2 and US pulse trains on a real-time axis (1 to 20, no unit), not a schematic.

No data figures, no tables of data, and no simulation outputs appear on these pages. Figure 12 is the input protocol for the Section 17 simulations.

## Simulations

Five protocols are introduced on PDF 15-16 (Figure 12). No results are reported on these pages.

- (a) Primary excitatory conditioning and extinction. Inputs: CS1 onset precedes US onset for 10 acquisition trials; then CS1 alone for 10 extinction trials. Fixed circuit parameters, READ I (PDF 15).
- (b) Primary inhibitory conditioning and extinction. Inputs: US offset precedes CS1 onset for 10 acquisition trials; then CS1 alone for 10 extinction trials (PDF 15).
- (c) Secondary excitatory conditioning. Inputs: CS1 precedes US for 10 acquisition trials; then CS1 and CS2 together for 10 secondary conditioning trials. Simultaneous presentation is used (PDF 15-16).
- (d) Secondary inhibitory conditioning. Inputs: CS1 paired with US for 10 acquisition trials; then CS1 offset precedes CS2 onset for 10 secondary conditioning trials (PDF 16).
- (e) Partial reinforcement (begun at foot of PDF 16, continues on PDF 17 in segment 2). Inputs: CS1 with US delivered on a subset of trials (Figure 12e).

Parameter changes: fixed within each series; "individual parameters were altered and another complete series of simulations was undertaken" (PDF 15). The reported results (passive extinction in some parameter ranges, not others) are stated as a result to be shown (PDF 15).

## Claims, predictions, limits

Stated by the authors on these pages:

- A READ circuit explains conditioned excitor and inhibitor acquisition and extinction within one circuit (PDF 1-5).
- Gated-dipole overshoot and undershoot come from transmitter habituation, not from subtraction of two processes (PDF 8).
- Learning in READ I and II depends on the net balance of inputs and occurs only when an increment exceeds a baseline (PDF 14).
- Passive extinction "may occur in some parameter ranges", but "essentially perfect" conditioned reinforcer memory obtains elsewhere; the choice is due to "evolutionary selection of a different choice of parameters" (PDF 15).
- Prediction: associative learning is regulated by gated-dipole opponent processing; the spine dissociation is one of the "neurophysiologically testable predictions" (PDF 6, PDF 13). The spine-based prediction is not yet supported: "direct experimental evidence relevant to this prediction seems as yet to be lacking" (PDF 13).
- Limit: the circuit's simulations are "necessary but not sufficient to explain conditioning in vivo" (PDF 15).
- Limit: an isolated READ circuit lacks blocking and overshadowing because it lacks the limited-capacity attention mechanisms (PDF 16). Simultaneous CS presentation is used for this reason.
- Limit: READ III "do[es] not, in themselves, rule out a purely presynaptic site for conditioning" (PDF 15), and a presynaptic mechanism would be "inconvenient at best" in vivo without specialised anatomy (PDF 14).
- Comparison claim: the Rescorla-Wagner model "cannot be consistently embedded" in a real-time model (PDF 2). Grossberg says the Rescorla-Wagner, Sutton & Barto and Pearce & Hall models, taken together, "lump too many processes together" and so cannot explain the experiments itemised in Grossberg (1982a) (PDF 14).

## Relations

Works the text builds on: Grossberg (1968, 1969a, 1969c, 1970, 1972a, 1972b, 1975, 1976b, 1982a, 1982b, 1982c, 1984b, 1987a, 1987b) (PDF 1-14); Carpenter & Grossberg (1981, 1985, 1987; in press a and b; "Quantitative Analyses of Behavior") (PDF 2, 5, 6, 12); Cohen & Grossberg (1986, 1987); Grossberg & Kuperstein (1986); Grossberg & Levine (in press); Grossberg & Stone (1986b) (PDF 12); Bullock & Grossberg (in press) (PDF 5).

Works the text contrasts with: Rescorla & Wagner (1972) (PDF 2, 14); Sutton & Barto (1981) (PDF 14); Pearce & Hall (1980) (PDF 14); Solomon & Corbit (1974) and Solomon (1980, 1982) (PDF 8, Figure 7); Lysle & Fowler (1985) and Miller & Schachtman (1985), whose qualitative explanations the paper refines (PDF 5); Hawkins, Abrams, Carew & Kandel (1983), an invertebrate presynaptic mechanism (PDF 14).

Neurophysiological and anatomical sources cited for mechanisms: McCormick & Thompson (1984) and Berger & Thompson (1978) for the rabbit nictitating membrane circuit (PDF 1); Lynch (1986) and Levy (1985), Levy, Brassel & Moore (1983), Levy & Desmond (1985), Rauschecker & Singer (1979), Singer (1983) for associative learning and dendritic spines (PDF 12-14); Alkon (1979, 1984a, 1984b) (PDF 14); Werblin (1971) for bipolar cells of the retina (PDF 13).

## Forward and backward references

- Part II, Sections 19-31, uses the Part I results for qualitative explanations. Section 24 (opponent extinction) is named as the mechanism for active extinction (PDF 5, 12, 15). Sections 27 (extinction of a conditioned excitor) and 28 (non-extinction of a conditioned inhibitor) are named at PDF 12. Part II also covers attention, blocking and overshadowing, which the isolated READ circuit lacks (PDF 16). Part II is outside this segment.
- Sections 17 and 18 display real-time simulations (PDF 5). Section 17 starts on PDF 15; Section 18 is outside this segment.
- Equation 14 and Equation 12 are backward-linked to Figure 9 and to the dissociation in Section 13 (PDF 12).
- Symbols defined in other sections: none checked in full_text. Every symbol in Eqs 1-48 is defined on PDF 6-15 or is named as a parameter by its use. The existing note gives the Part I section range as 2 to 18; that was not checked against the body.
- The "sensory-cognitive" and "cognitive-reinforcement" circuits (Figures 1-2) are described in other works cited there (Carpenter & Grossberg; Grossberg 1987a). They are not defined on these pages.
- Figure 12e and Section 17 results depend on the parameter choices made in Sections 6-16; those values are not given on these pages.

## Page log

page_view: p. 1 - title, abstract, Introduction opening, authors' affiliation and funding footnote (printed 195)
page_view: p. 2 - Introduction; Figure 1 ART circuit schematic (printed 196)
page_view: p. 3 - Introduction; Figure 2 cognitive-reinforcement circuit schematic (printed 197)
page_view: p. 4 - gated dipole and READ introduction; Figure 3 READ I schematic (printed 198)
page_view: p. 5 - Part I opening, Section 2, Figure 4 protocols, Section 3 (printed 199)
page_view: p. 6 - Section 4 gated dipole, Eq 1, Eq 2, Figure 5 (printed 200)
page_view: p. 7 - Section 4 cont., Eq 3, Figure 6 (printed 201)
page_view: p. 8 - Section 5, Figure 7, Section 6, READ I Eq 4 (printed 202)
page_view: p. 9 - Eqs 5-18, Sections 7-9 (printed 203)
page_view: p. 10 - Eqs 19-24, Section 10 (printed 204)
page_view: p. 11 - Eqs 29-36, Section 11, Figure 8 (printed 205)
page_view: p. 12 - Eq 38, Sections 12-13, Figure 9 (printed 206)
page_view: p. 13 - Figure 10, Sections 13-14, READ II Eqs 39-41 (printed 207)
page_view: p. 14 - Eqs 42-46, Sections 15-16, Figure 11 (printed 208)
page_view: p. 15 - READ III Eqs 47-48, Section 17 opening (printed 209)
page_view: p. 16 - Figure 12 input protocols (a)-(e), Section 17 text cut at foot (printed 210). Bibliography: not on this page.

Bibliography pages in this segment: none. The bibliography is on PDF 44-46, outside this segment.

## Segment check

Checked against the page images of PDF 1-16 (200 dpi), not only the text layer.

Counted: 47 numbered equations (1-36 and 38-48; 37 is not printed), 0 unnumbered displays (the [w]+ = max(w,0) definition sits with Eq 12), 0 parameter tables, 12 figures (1-12), and every printed section heading from 1 to 17, PART I, and the READ I, II and III equation headings. The table has all 47 printed equations and a row for the absent 37. Nothing was missing from the equation table, the figure list or the heading scope.

Checked items: 41 equation rows (every term, sign, index and summation range against the image), 4 parameter statements (A, E and F settings in READ I and II, M), 11 figure or simulation descriptions. Every page from 1 to 16 is in the Page log; each of pages 1 to 16 was viewed.

Corrected:
- Abstract row: the claims list stated the abstract's "elsewhere" phenomena as covered by this architecture, left out unblocking, anticipatory responses, vicious-circle behavior and the conditioned-inhibitor claims, and read "realised at dendritic spines" for the abstract's "may be achieved by locating the associative mechanism at dendritic spines". Rewritten; "supereonditioning" corrected to "superconditioning".
- Parameter A: the same-parameter sentence is on PDF 9, not PDF 8 (printed 203).
- Claims, comparison: the "lumps too many processes" phrase is Grossberg's claim about the Rescorla-Wagner, Sutton & Barto and Pearce & Hall models taken together; it was attributed to Pearce & Hall alone.
- Figure 1: the caption credits Carpenter & Grossberg (in press, Quantitative Analyses of Behavior, vol. 8); "adapted" replaced with "reproduced".
- Figure 4: added that CS onsets in (b) are synchronous because an isolated READ circuit does not block (caption); "Schematic protocol" replaced.
- Figure 12: described as a timing diagram on a real-time axis, not a schematic.

Confirmed without change: Eq 13 printed with H and Eq 48 printed with L; Eq 14 and 15 with L; Eq 32 printed "-A x1" (typo for -A x2); Eq 37 absent on PDF 11 and 12; the Figure 8 (a) and (b) reading; the quoted passages on PDF 2, 3, 5, 10, 13, 14, 15 and 16; the gated-dipole "minimal neural-network opponent process" on PDF 3 and 5.
