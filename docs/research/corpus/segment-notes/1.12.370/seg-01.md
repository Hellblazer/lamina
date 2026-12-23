# Grossberg & Schmajuk (1987), segment 1 of 3: PDF pages 1-16 (journal pp. 195-210)

## Scope

PDF pages 1-16 cover the abstract, Section 1 (Introduction), and Part I up to Section 17 (journal pp. 195-210). Headings as printed:

- Abstract (p. 195)
- 1. Introduction: The Analysis of Distributed Neural Architectures (pp. 195-199)
- PART I
- 2. Simulating the Mechanism of Conditioned Reinforcement (p. 199)
- 3. The READ Circuit: A Synthesis of Opponent Processing and Associative Learning Mechanisms (p. 199)
- 4. Qualitative Properties of a Gated Dipole (pp. 200-201)
- 5. Comparison With the Solomon and Corbit Opponent-Process Model (p. 202)
- 6. Laws for a READ Circuit (p. 202)
- 7. Tonic Arousal, Phasic US Input, and Feedback Signaling (p. 203)
- 8. Gating Fast Signals with Slowly Habituating Transmitters (p. 203)
- 9. Normalized Opponent Interactions (p. 203)
- 10. Positive and Negative Conditioned Reinforcer Inputs: Total Context Versus Individual Cue (p. 204)
- 11. Context-Dependent Adaptation Level and Associative Averaging (p. 205)
- 12. Associative Learning: Learned LTM Increases or Decreases Gated by CS Read-Out (p. 206)
- 13. Dissociation of LTM Read-In and Read-Out: A Possible Role for Dendritic Spines (pp. 206-207)
- 14. Decoupling the Normalization and Opponent-Processing Stages (p. 207)
- 15. Comparison With Alternative Conditioning Models (p. 208)
- 16. Presynaptic Gating Versus Postsynaptic-to-Presynaptic Feedback (p. 208)
- 17. Computer Simulations With the Read I Circuit: No Passive Extinction (p. 209, opens on this segment; text continues past PDF page 16)

No bibliography falls in these pages. The segment's text stops mid-Section 17, where Figure 12's protocols are described.

This part of the paper introduces the real-time model: a READ (recurrent associative gated dipole) circuit that joins a gated-dipole opponent process to associative learning of conditioned reinforcers. Part I derives the READ I, II and III equation sets and says what a gated dipole does. Section 17 opens the simulation series, which is reported past this segment.

## Content by section

**Abstract and Section 1 (pp. 195-199).** The authors argue for a real-time theory of conditioning, against Rescorla and Wagner (1972), whose difference equations they say cannot be embedded in a real-time model (Grossberg 1982a). Two macrocircuits are needed: an ART sensory-cognitive circuit (Carpenter & Grossberg 1985, 1987; Grossberg 1976b, 1987a) for stable learning of CS and US codes, and a cognitive-reinforcement circuit for conditioned reinforcer learning. Figure 1 shows the ART anatomy and Figure 2 the cognitive-reinforcement circuit. Gated dipoles (Grossberg 1972a, 1972b) supply the opponent processing. Secondary inhibitory conditioning is the case that forces recurrence. The section also names the data the theory is meant to cover, citing Lysle & Fowler (1985) and Miller & Schachtman (1985). The abstract (p. 195) lists the phenomena the same mechanisms explain elsewhere: blocking, unblocking, overshadowing, latent inhibition, superconditioning, inverted U in interstimulus interval, PRE, learned helplessness and vicious-circle behavior.

**Section 2 (p. 199).** Explains the four conditioning event types that the simulations test: primary excitatory, secondary excitatory, primary inhibitory and secondary inhibitory (Figure 4). Other circuits (attention, expectation, orienting, chunking, motor learning) are cited to Bullock & Grossberg (in press), Carpenter & Grossberg (1987, in press a, b), Cohen & Grossberg (1986, 1987), Grossberg (1987a), Grossberg & Kuperstein (1986), and Grossberg & Levine (in press).

**Section 3 (p. 199).** Defines the READ circuit as a recurrent gated dipole joined to LTM traces. Figure 3 is the READ I circuit.

**Section 4 (pp. 200-201).** Qualitative account of a gated dipole. Four ingredients: slowly habituating transmitters, on-off opponent channels, phasic inputs, and tonic arousal. Equations 1 and 2 give the transmitter gate and its habituation law. Equation 3 gives the equilibrium of y under constant S. Overshoot and undershoot in T follow from slow transmitter habituation (Figure 6). Figure 5 shows the feedforward dipole's sustained on-response and transient off-rebound.

**Section 5 (p. 202).** Contrasts the gated dipole with Solomon & Corbit (1974) and Solomon (1980, 1982). In those models overshoot and undershoot come from subtracting two processes. Here they come from transmitter habituation inside the on-channel, and the off-channel rebound comes from opponent processing without a delayed trigger (Figure 7).

**Section 6 (p. 202).** Introduces READ I. Variables x_i are potentials, y_i transmitter gates, and Z_k LTM traces. Lists the READ I equations (4)-(17).

**Section 7 (p. 203).** I is tonic arousal, which sets baseline sensitivity and drives rebounds. J is primary US input. f(x7) and f(x8) are feedback signals that make each channel a positive feedback loop. The passive decay term is -A x_i, with one A shared by all potentials.

**Section 8 (p. 203).** Equations 6-9 give transmitter and gated-activation dynamics. Eq. 8 averages D g(x1) y1 on the next on-potential x3 at rate -A. Eq. 9 does the same for the off-channel.

**Section 9 (p. 203).** Normalized opponent interactions (Eqs. 10-11) follow a shunting form (Eq. 18, Grossberg 1982c, 1987a, 1987b; Grossberg & Kuperstein 1986). Eqs. 19-24 solve the shunting equilibrium and give the sign relation sgn(x5) = -sgn(x6) when E = F.

**Section 10 (p. 204).** Eqs. 12-13 give total positive and negative conditioned reinforcer signals, summed over sensory representations. Eqs. 14-15 are the associative laws, Eqs. 16-17 the output signals. Eqs. 25-28 define positive and negative conditioned reinforcers, and reinforcer contexts, from the LTM weights.

**Section 11 (pp. 204-205).** The adaptation level shifts with conditioned reinforcer context. Eqs. 29-33 give the quasi-equilibrium of x7 and x8 and define the adaptation level I-hat. Eq. 34 defines Delta, the net drive that decides between rebound and conditioning. Eqs. 35-36 state the normalization constraint and the associative-averaging form.

**Section 12 (p. 206).** Eq. 14 (LTM learning law) is linked to Grossberg (1969a) and to neurophysiological evidence (Levy 1985; Levy, Brassel & Moore 1983; Levy & Desmond 1985; Rauschecker & Singer 1979; Singer 1983). Eq. 38 is the integrated form of the LTM average.

**Section 13 (pp. 206-207).** The read-in/read-out dissociation. Figure 9 is a dendritic-spine microarchitecture (Grossberg 1975, Section 21). Reads out via Eq. 12 and reads in via [x5]+ in Eq. 14. The authors cite Lynch (1986) for plasticity at hippocampal spines. Cohen & Grossberg (1987) support chunking, and experimental test is said to be lacking.

**Section 14 (pp. 207-208).** READ II separates normalization from opponent processing (Eqs. 39-48 in the READ II/III set). F = 0 is chosen for the normalization stage. Figure 10 is the READ II schematic. Cells with F near zero are cited to Grossberg (1987b) and Werblin (1971).

**Section 15 (p. 208).** Compares READ with Rescorla-Wagner (1972), Sutton & Barto (1981), Pearce & Hall (1980), and Grossberg (1982a). Says the single-equation and multi-equation models lump processes that READ separates.

**Section 16 (p. 208).** READ III (Figure 11) makes LTM learning presynaptic. Simulations of READ I and III are said to be similar. Presynaptic modulation of LTM traces is cited to invertebrate data (Hawkins, Abrams, Carew & Kandel 1983). Postsynaptic influences are cited to Alkon (1979, 1984a, b), Levy (1985), Levy & Desmond (1985), and Rauschecker & Singer (1979).

**Section 17 (pp. 209-210, segment part).** Opens the simulation series. Parameters are held fixed across experiments. Passive extinction is discussed as one possible mechanism, and expectancy-mediated (active) extinction as another. Figure 12 gives the five CS/US protocols (a-e). Protocols are described in text on pp. 209-210. Results are not on these pages.

## Architecture and mechanisms

- ART sensory-cognitive circuit, F1 and F2 with LTM traces, STM reset and orienting subsystem A (Figure 1, p. 196). Vigilance signals from drive representations.
- Cognitive-reinforcement circuit: CS sensory representations S_CS compete for STM. Conditioned reinforcer learning from S_CS to a drive representation D. Incentive motivational learning from D back to S_CS. Response learning (Figure 2, p. 197).
- Gated dipole (Figure 5, p. 200): on-channel (x1, y1, x3, x5) and off-channel (x2, y2, x4, x6). Transmitter gates y1, y2 are multiplicative (T = Sy). Tonic arousal I to both channels. Opponent cross-inhibition between x3/x4 and x5/x6.
- READ I circuit (Figure 3, p. 198): recurrent gated dipole with LTM traces z_k7 (on) and z_k8 (off) reading out S_k. Potentials x7, x8 are the cell-body sums of LTM-gated signals with the feedback G[x5]+ and G[x6]+. Feedback f(x7) enters the on-potential x1 and f(x8) enters the off-potential x2 (Eqs. 4-5, pp. 202-203).
- READ II (Figure 10, p. 207): normalization (x5, x6) separated from opponent stage (x5-x6, x6-x5).
- READ III (Figure 11, p. 208): LTM change is presynaptic. Output O1 modulates the LTM traces of every sensory representation that feeds the on-channel.
- Dendritic-spine dissociation of LTM read-in and read-out (Figure 9, p. 206): read-in is driven by [x5]+, read-out by the sum of S_k z_k7.
- Normalization (shunting, Eq. 18): membrane equation with saturation potentials V+, V-, V^p, conductances g+, g-, g^p.

## Equations

Transcribed from the 200-dpi page images. Variables are as printed. Where the text layer was garbled, the page image is the source.

| Label | Defines | Equation | Variables | PDF page |
|---|---|---|---|---|
| (1) | Gated transmitter output | T = S y | T output, S input, y transmitter gate | 6 |
| (2) | Transmitter habituation and recovery | d/dt y = B(1 - y) - C S y | B recovery rate, C habituation rate, S input | 6 |
| (3) | Equilibrium of y under constant S | y = B / (B + C S) | as (2) | 7 |
| (4) | READ I on-potential | d/dt x1 = -A x1 + I + J + f(x7) | A decay, I arousal, J US input, f feedback | 8 |
| (5) | READ I off-potential | d/dt x2 = -A x2 + I + f(x8) | as (4) | 9 |
| (6) | On-transmitter | d/dt y1 = B(1 - y1) - C g(x1) y1 | g(x1) on-channel signal | 9 |
| (7) | Off-transmitter | d/dt y2 = B(1 - y2) - C g(x2) y2 | g(x2) off-channel signal | 9 |
| (8) | Gated on-activation | d/dt x3 = -A x3 + D g(x1) y1 | D gate scale | 9 |
| (9) | Gated off-activation | d/dt x4 = -A x4 + D g(x2) y2 | as (8) | 9 |
| (10) | Normalized opponent on-activation | d/dt x5 = -A x5 + (E - x5) x3 - (x5 + F) x4 | E excitatory saturation, F inhibitory saturation | 9 |
| (11) | Normalized opponent off-activation | d/dt x6 = -A x6 + (E - x6) x4 - (x6 + F) x3 | as (10) | 9 |
| (12) | On-activation by CS inputs | d/dt x7 = -A x7 + G[x5]+ + L sum_k S_k z_k7 | G feedback gain, L CS gain, S_k sensory signal, z_k7 LTM | 9 |
| (13) | Off-activation by CS inputs | d/dt x8 = -A x8 + G[x6]+ + H sum_k S_k z_k8 | H gain, z_k8 LTM | 9 |
| (14) | On-conditioned reinforcer learning | d/dt z_k7 = S_k(-K z_k7 + L[x5]+) | K LTM decay, L learning gain | 9 |
| (15) | Off-conditioned reinforcer learning | d/dt z_k8 = S_k(-K z_k8 + L[x6]+) | as (14) | 9 |
| (16) | On-output signal | O1 = [x5]+ | | 9 |
| (17) | Off-output signal | O2 = [x6]+ | | 9 |
| (18) | Shunting membrane equation | C dV/dt = (V^p - V) g^p + (V+ - V) g+ + (V- - V) g- | C capacitance, V+, V-, V^p saturation potentials, g^p, g+, g- conductances | 9 |
| (19) | Equilibrium of x5 (general E, F) | x5 = [(E+F)(x3+x4)/(A+x3+x4)] [x3/(x3+x4) - F/(E+F)] | | 10 |
| (20) | Condition for x5 > 0 | x3/(x3+x4) > F/(E+F) | | 10 |
| (21) | Equilibrium of x5 with E = F | x5 = E(x3 - x4)/(A + x3 + x4) | | 10 |
| (22) | Equilibrium of x6 with E = F | x6 = E(x4 - x3)/(A + x3 + x4) | | 10 |
| (23) | Sign relation | sgn(x5) = -sgn(x6) | | 10 |
| (24) | Sign function | sgn(w) = +1 if w > 0; 0 if w = 0; -1 if w < 0 | | 10 |
| (25) | Positive conditioned reinforcer | z_k7 > z_k8 | | 10 |
| (26) | Negative conditioned reinforcer | z_k7 < z_k8 | | 10 |
| (27) | Positive conditioned reinforcer context | sum_k S_k z_k7 > sum_k S_k z_k8 | | 10 |
| (28) | Negative conditioned reinforcer context | sum_k S_k z_k7 < sum_k S_k z_k8 | | 10 |
| (29) | Quasi-equilibrium of x7 | x7 = (G/A)[x5]+ + (L/A) sum_k S_k z_k7 | | 11 |
| (30) | Quasi-equilibrium of x8 | x8 = (G/A)[x6]+ + (L/A) sum_k S_k z_k8 | | 11 |
| (31) | READ I on-potential after substitution | d/dt x1 = -A x1 + I + J + (MG/A)[x5]+ + (ML/A) sum_k S_k z_k7 | M feedback slope f(x) = Mx | 11 |
| (32) | READ I off-potential after substitution | d/dt x2 = -A x1 + I + (MG/A)[x6]+ + (ML/A) sum_k S_k z_k8 (as printed; the page image shows x1 on the right-hand side) | | 11 |
| (33) | Adaptation level | I-hat = min[I + J + (ML/A) sum_k S_k z_k7, I + (ML/A) sum_k S_k z_k8] | | 11 |
| (34) | Net drive | Delta = J + (ML/A) sum_k S_k (z_k7 - z_k8) | | 11 |
| (35) | Normalization constraint | sum_k S_k = S = constant | | 11 |
| (36) | Associative-averaging term | sum_k S_k (z_k7 - z_k8) | | 11 |
| (37) | Not printed as a separate label on these pages | | | 12 |
| (38) | Integrated LTM average | z_k7(t) = z_k7(t0) e^(-K S_k (t - t0)) + L integral from t0 to t of [x5(v)]+ e^(-K S_k (t - v)) dv | integrated over interval where S_k is constant | 12 |
| (39) | READ II normalized on-activation | d/dt x5 = -A x5 + (E - x5) x3 - x5 x4 | F = 0 | 13 |
| (40) | READ II normalized off-activation | d/dt x6 = -A x6 + (E - x6) x4 - x6 x3 | F = 0 | 13 |
| (41) | READ II on-activation by CS | d/dt x7 = -A x7 + G[x5 - x6]+ + L sum_k S_k z_k7 | | 13 |
| (42) | READ II off-activation by CS | d/dt x8 = -A x8 + G[x6 - x5]+ + L sum_k S_k z_k8 | | 14 |
| (43) | READ II on-conditioned reinforcer learning | d/dt z_k7 = S_k(-K z_k7 + L[x5 - x6]+) | | 14 |
| (44) | READ II off-conditioned reinforcer learning | d/dt z_k8 = S_k(-K z_k8 + L[x6 - x5]+) | | 14 |
| (45) | READ II on-output signal | O1 = [x5 - x6]+ | | 14 |
| (46) | READ II off-output signal | O2 = [x6 - x5]+ | | 14 |
| (47) | READ III on-activation by CS | d/dt x7 = -A x7 + G[x5]+ + L sum_k S_k z_k7 | normalized, not opponent, input | 15 |
| (48) | READ III off-activation by CS | d/dt x8 = -A x8 + G[x6]+ + L sum_k S_k z_k8 | | 15 |

Notes on the table. Eq. (37) is not printed as a separate label; the integrated LTM form is printed as (38). The text prints both the READ I (Eq. 12) and the READ II/III (Eqs. 41, 47) CS-activation terms in the same notation, with H in Eq. 13 and L in Eq. 42. The page image of p. 9 shows H in Eq. (13); the page image of p. 13 shows L in Eq. (41). Eq. (13) on p. 9 is printed with H; Eqs. (31)-(32) use M. Eq. (18) is printed with V^p and V-, and Eqs. 10-11 with E and F; the text uses "V+" and "V-" for the saturation potentials.

## Parameters

Values given on these pages. Most symbols are given roles and relations, not numbers.

| Symbol | Value or constraint | Units | Where used | Page |
|---|---|---|---|---|
| A | one shared passive decay for all potentials | none | Eqs. 4-5, 8-13 | 8-9 |
| B | recovery rate, B > 0 | none | Eqs. 2, 6, 7 | 6, 9 |
| C | habituation rate, C > 0 | none | Eqs. 2, 6, 7; Eq. 3 | 6, 7, 9 |
| I | tonic arousal, sets baseline sensitivity | none | Eqs. 4-5 | 8 |
| J | US input (primary) | none | Eq. 4 | 8 |
| D | gated-activation scale | none | Eqs. 8-9 | 9 |
| E | excitatory saturation; E = F chosen for Figure 3 | none | Eqs. 10-11, 39-40 | 9, 10, 13 |
| F | inhibitory saturation; F = 0 for READ II | none | Eqs. 10-11, 39-40 | 9, 10, 13 |
| G | feedback gain on [x5]+ and [x6]+ | none | Eqs. 12-13, 29-30 | 9, 11 |
| H | off-channel CS gain | none | Eq. 13 | 9 |
| L | CS-readout and learning gain | none | Eqs. 12, 14, 29-30 | 9, 11 |
| K | LTM decay in learning | none | Eqs. 14-15, 38 | 9, 12 |
| M | feedback slope, f(x) = Mx in the simulations | none | Eqs. 31-32 | 11 |
| V+, V-, V^p | saturation potentials | none | Eq. 18 | 9 |
| g+, g-, g^p | conductances | none | Eq. 18 | 9 |
| C (capacitance) | scaled to 1 | none | Eq. 18 | 9 |
| n trials | 10 acquisition and 10 extinction (Fig. 12a, b); 10 secondary conditioning (Fig. 12c, d); no secondary-extinction series and no trial count for 12e on these pages | trials | Figure 12 | 15-16 |

No parameter table is printed on these pages. Numeric values for A, B, C, D, E, F, G, H, L, K, M are not given on these pages.

## Figures and tables

- Figure 1, p. 196: ART anatomy. Schematic. Panels (a) attentional and orienting subsystems, (b) trainable pathways to drive representations.
- Figure 2, p. 197: schematic cognitive-reinforcement circuit with S_CS, D, STM competition, conditioned reinforcer and incentive learning. Schematic.
- Figure 3, p. 198: READ I circuit schematic. Schematic.
- Figure 4, p. 199: simulated CS/US timing on individual trials for (a) primary excitatory, (b) secondary excitatory, (c) primary inhibitory, (d) secondary inhibitory conditioning. Input schematic.
- Figure 5, p. 200: feedforward gated dipole, on-response and off-rebound sketch with J and I inputs. Schematic.
- Figure 6, p. 201: reaction of S, y and T to a step in S (FAST, SLOW, FAST-SLOW). Schematic plot, qualitative.
- Figure 7, p. 202: Solomon (1982) opponent-process model, a and b sketches, a+b. Schematic.
- Figure 8, p. 205: (a) and (b) on the adaptation level I-hat and Delta. Schematic.
- Figure 9, p. 206: dendritic-spine microarchitecture for read-in and read-out dissociation. Schematic.
- Figure 10, p. 207: READ II circuit. Schematic.
- Figure 11, p. 208: READ III circuit. Schematic.
- Figure 12, p. 210: input series (a) primary excitatory conditioning and extinction, (b) primary inhibitory conditioning and extinction, (c) secondary excitatory conditioning, (d) secondary inhibitory conditioning, (e) partial reinforcement. Input timing, not data.

No data plots and no simulation results appear in these pages. Figure 6 is a qualitative sketch of the model's response, not a plot of simulation output.

## Simulations

Five CS/US input protocols are defined in Figure 12 and text on pp. 209-210. Results are reported after this segment.

- Primary excitatory conditioning and extinction (Fig. 12a): CS1 precedes US for 10 acquisition trials; CS1 alone for 10 extinction trials.
- Primary inhibitory conditioning and extinction (Fig. 12b): US offset precedes CS1 onset for 10 acquisition trials; CS1 alone for 10 extinction trials.
- Secondary excitatory conditioning (Fig. 12c): CS1 precedes US for 10 acquisition trials; then CS1 and CS2 together for 10 trials. The reason is printed on p. 210: an isolated READ circuit lacks the attentional mechanisms that produce blocking, so CS2 is not blocked when it is presented with CS1, and simultaneous presentation is "reported here for simplicity."
- Secondary inhibitory conditioning (Fig. 12d): CS1 paired with US for 10 acquisition trials; then CS1 offset precedes CS2 onset for 10 trials (text, p. 210). In the Figure 12d trace the CS1 pulse train runs on past the CS2 onset, so trace and text disagree here; the text is what is recorded.
- Partial reinforcement (Fig. 12e): CS1 with US on a subset of trials; described with the figure.

Parameter changes between series: the authors say each parameter was varied in turn and a full series rerun (p. 209). The actual parameter values are not on these pages. Reported results (passive vs. active extinction, Section 17 on) are outside this segment.

## Claims, predictions, limits

- The authors claim the Rescorla-Wagner model cannot be consistently embedded in an explicit real-time model (p. 196, citing Grossberg 1982a).
- Gated-dipole opponent processing, not delayed off-channel triggering, generates antagonistic rebound (p. 202).
- The dendritic-spine mechanism is proposed as the microstructure for read-in and read-out dissociation, citing Lynch (1986) and Grossberg (1975). The authors say direct test is lacking for the chunking prediction (p. 207).
- READ I and READ III are said to give similar simulation results, so the simulations alone do not rule out a purely presynaptic site (p. 209).
- Limit: the simulation sets "demonstrate the formal competence of READ circuits" and are "not presumed to embody the full neural machinery" (p. 209).
- Limit: passive extinction "may occur in some parameter ranges," so extinction is not assumed to be passive (p. 209).
- Limit: the normalization property assumes sum_k S_k = S constant (Eq. 35). The authors say it is the simplest form of the constraint.

## Relations

- Builds on: Grossberg (1969a, 1970, 1972a, 1972b, 1975, 1976b, 1982c, 1983, 1987a); gated dipole (Grossberg 1972a, 1972b, 1984b); ART (Carpenter & Grossberg 1985, 1987; Grossberg 1976b, 1987a).
- Contrasts with: Rescorla & Wagner (1972); Sutton & Barto (1981); Pearce & Hall (1980); Solomon & Corbit (1974); Solomon (1980, 1982).
- Extends: Grossberg (1982a, 1982b, 1984b) on the gated-dipole and conditioning program.
- Cited for data: Lysle & Fowler (1985); Miller & Schachtman (1985); Hawkins, Abrams, Carew & Kandel (1983); Levy (1985); Levy et al. (1983); Levy & Desmond (1985); Rauschecker & Singer (1979); Singer (1983); Lynch (1986); Alkon (1979, 1984a, 1984b); Werblin (1971).
- Related models cited as companion work: Bullock & Grossberg (in press); Carpenter & Grossberg (1987, in press a, b); Cohen & Grossberg (1986, 1987); Grossberg & Kuperstein (1986); Grossberg & Levine (in press); Grossberg & Stone (1986b); Kuperstein (1986).

## Forward and backward references

- Symbols used here and defined elsewhere: none is defined outside this segment's pages. The text says Part II (Sections 19-31) uses the READ results, and that Section 24 covers opponent extinction (pp. 206, 209). Numeric values of A, B, C, E, F, G, H, L, K, M are not given on pp. 1-16 and are not located in full_text by this pass.
- The text refers to Section 27 (excitor extinction) and Section 28 (inhibitor nonextinction) as depending on the opponent-extinction property introduced here (p. 206).
- Figure 12 protocols are used in Part II (p. 209).
- Dependencies from this segment: the adaptation-level result (Eqs. 33-34) underlies the context effects in Part II. The read-in/read-out dissociation (Section 13) underlies opponent extinction (Section 24).
- Backward references: none needed; this segment opens the paper's model, and its only forward-dependent definitions are the parameters above.

## Page log

- page_view: p. 1, title, authors, abstract, start of Section 1 (s-01.png).
- page_view: p. 2, Section 1 continued, Figure 1 ART anatomy (s-02.png).
- page_view: p. 3, Figure 2 cognitive-reinforcement circuit, Sections 1 and 2 (s-03.png).
- page_view: p. 4, Figure 3 READ I circuit, Section 1 continued (s-04.png).
- page_view: p. 5, Figure 4 simulated CS/US inputs, Sections 2-3 (s-05.png).
- page_view: p. 6, Figure 5 feedforward gated dipole, Eqs. 1-2, Section 4 (e-06.png).
- page_view: p. 7, Figure 6 T response, Eq. 3, Section 4 end (s-07.png).
- page_view: p. 8, Figure 7 Solomon model, Section 5, Section 6 start, Eq. 4 (e-08.png).
- page_view: p. 9, Eqs. 5-17 (READ I equations), Eq. 18 (e-09.png).
- page_view: p. 10, Eqs. 19-28 (e-10.png).
- page_view: p. 11, Eqs. 29-36, Figure 8 (e-11.png).
- page_view: p. 12, Eq. 38 integrated LTM form, Figure 9 (e-12.png).
- page_view: p. 13, Figure 10, Eqs. 39-41 (READ II) (e-13.png).
- page_view: p. 14, Eqs. 42-46, Figure 11 (e-14.png).
- page_view: p. 15, Eqs. 47-48 (READ III), Section 17 start (e-15.png).
- page_view: p. 16, Figure 12 input series (a)-(e) (e-16.png).

Bibliography pages in this segment: none. All 16 pages viewed. Text layer read in full (segment_text).

## Segment check

Counted on the segment pages: 47 printed equation labels, (1) to (48) with (37) not printed; 12 figures (Figures 1 to 12); 0 printed parameter tables; section headings Abstract, 1 to 17 and Part I (all present in Scope). Page log has a line for each of pages 1 to 16; no page was missing, so none was added.

Checked against the page images (chk-09, chk-12, chk-13, chk-16, 200 dpi): Eqs (5) to (18) on p. 9, Eq (38) and the absence of a printed (37) on p. 12, Eqs (39) to (41) on p. 13, Figure 10 on p. 13, Figure 12 panels (a) to (e) on p. 16, and the F = 0 choice for READ II on p. 13. That is 18 equation rows, 1 parameter claim, and 3 figure descriptions verified against the image. Pages 6 to 8, 10, 11, 14 and 15 were not re-imaged in this pass; Eqs (1) to (4), (19) to (36), (42) to (48) remain checked against the text layer only.

Corrections:
- Parameter row "n trials": "10 acquisition, 10 extinction, 10 secondary-conditioning, 10 secondary-extinction (per protocol)" changed to "10 acquisition and 10 extinction (Fig. 12a, b); 10 secondary conditioning (Fig. 12c, d); no secondary-extinction series and no trial count for 12e on these pages". Figure 12 shows no secondary-extinction series.
- Table-notes sentence on Eq (13): "the text says "L" for the READ II/III forms" changed to "the page image of p. 9 shows H in Eq. (13); the page image of p. 13 shows L in Eq. (41)". Eq (13) is H on the image; the READ II forms use L.

Nothing added to the equation or figure tables.
