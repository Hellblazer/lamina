# Segment 2 of 2: Grossberg (1988), Nonlinear Neural Networks, PDF pp. 24-45 (printed pp. 40-61)

## Scope

PDF pages 24 to 45, printed journal pages 40 to 61. The printed section headings in this range are the tail of Section 17 (lettered items A to Q, comparing ART 1 with alternative learning models), Section 18 (internally regulated learning in sensory-motor control: adaptive vector encoders and coordinate transformations, printed p. 46), Section 19 (external error signals and push-pull opponent processing, p. 50), Section 20 (match-invariants: a self-regulating target position map, p. 51), Section 21 (presynaptic competition for long-term memory, p. 54), and the reference list (printed pp. 56 to 61, PDF pp. 40 to 45; the heading "REFERENCES" sits in the right column of PDF p. 40).

This part of the paper finishes the comparison of ART with other learning architectures and then moves to sensory-motor control. Its argument is that learning in these control circuits is gated by internal matches and mismatches, the same way ART learning is gated by its top-down expectation, and that external error signals can drive gain changes in a push-pull fashion. Its last substantive section gives a self-regulating target position map that is learned in head coordinates, with presynaptic autoreceptor competition as the mechanism that keeps the map globally consistent. There are no new simulations of the author's own, only reprinted results from Bullock and Grossberg (1987a) and Grossberg and Kuperstein (1986), and the text reports them.

## Content by section

Section 17 (continued, printed pp. 40 to 45). Items A to Q set out the contrasts between ART and back-propagation style learners. A (p. 40): real-time, on-line learning versus lab-time, off-line learning; the NETtalk phoneme-matching scheme (Sejnowski and Rosenberg 1986) is cited as an off-line teacher. B (p. 40): non-stationary unexpected world versus stationary controlled world. C (p. 40): self-organization versus teacher; back propagation is described as steepest descent in the Adaline rule (Widrow 1962; Werbos 1974; Parker 1982, 1985, 1986; Rumelhart, Hinton and Williams 1986). D (p. 40, PDF 24): self-stabilization versus capacity catastrophe; autoassociator capacity is said to be about 0.15n (Anderson 1983; Hopfield 1984; Kohonen 1984; McEliece et al. 1980; Psaltis and Park 1986; Venkatesh 1986). Checked on the PDF 24 text layer ("-.15n"). E (p. 41): plasticity maintained versus plasticity externally switched off. F (p. 41): self-scaling of features, with the critical feature concept; Figure 6 (Carpenter and Grossberg 1987a, p. 61) shows the F2 search cycle. G (p. 41): learned internal expectations versus external costs; Figure 7 (Carpenter and Grossberg 1987a, p. 72) is the alphabet learning simulation. H (p. 42): active attentional focusing and priming versus passive weight change; Figure 8 is a circuit diagram of back propagation with levels F1 to F7. I (p. 43): closing versus opening the fast-slow feedback loop. J (p. 43): expectant priming versus grinding of all memory cycles. K (p. 43): learning in the approximate match phase versus the mismatch phase, which the text ties to the noise catastrophe. L (p. 44): fast or slow learning and the oscillation catastrophe. M (p. 44): self-adjusting parallel memory search versus search trees and local minima, with the contrast to simulated annealing and the Boltzmann machine. N (p. 44): rapid direct access versus search time growing with code complexity. O (p. 45): asynchronous versus synchronous learning, with the monotonicity property of ART 1 traces (Carpenter and Grossberg 1987a). P (p. 45): discriminative tuning by the vigilance parameter. Q (p. 45): a general-purpose machine for cognitive hypothesis testing and classification. The text also states that the interactive activation framework (McClelland 1987; McClelland and Rumelhart 1981; Rumelhart and McClelland 1982) is rejected as inconsistent with cognitive data and with ART postulates (Grossberg 1984, 1986, 1987e).

Section 18 (printed pp. 46 to 50). Internally regulated learning in sensory-motor control. The text states that learning of intermodality associative maps between target position commands is gated on and off by intramodality matches and mismatches (Figure 9a, p. 46). The VITE circuit (Bullock and Grossberg, in press-a) is then introduced through Equations (109) and (110). Figure 9b is its schematic. Figure 10 (p. 47, from Bullock and Grossberg 1987a) shows that movements of 20 and 60 units with equal GO signals have equal durations and superimposable velocity profiles after rescaling. The text separates outflow signals (corollary discharges) from inflow signals (Figure 11, p. 47) and introduces adaptive linearization of the muscle plant by a cerebellar adaptive gain (AG) stage, citing Albus, Brindley, Grossberg, Marr, Fujita, Ito, McCormick and Thompson, Optican and Robinson, and Vilis and Hore. Figure 12 (p. 48, from Grossberg and Kuperstein 1986) is the muscle linearization network MLN with its outflow-inflow interface OIN. The section then argues that inflow must update present position in passive movements, and that the GO signal offset opens a gate so that the PUP circuit (Figure 13, p. 49) can recalibrate the outflow scale. The section ends with the adaptive vector encoder idea and the HMI equations (p. 50).

Section 19 (printed pp. 50 to 51). External error signals for learning adaptive gains. Figure 14 (p. 51, from Grossberg and Kuperstein 1986, p. 38) shows the first light representation feeding an unconditioned pathway and a conditioned pathway, with a second-light error signal. Learning rules are given in discrete time, Equations (118) to (121): a hemifield gradient rule and a fractured somatotopy rule. The push-pull output relations are stated in the text (O_R depends on z_Ri minus z_Li, and O_L on z_Li minus z_Ri). Figure 15 (p. 52, from Grossberg and Kuperstein 1986, p. 89) is a saccadic error-correction simulation with sampling from a non-invariant target map, a slower-than-linear muscle function and a linear learning function. Figure 16 (p. 53, from Grossberg and Kuperstein 1986, p. 70) shows two ways to get agonist-antagonist opponent conditioning.

Section 20 (printed pp. 51 to 54). Match-invariants. The text separates match invariants (learned by matching, as in ART) from passive invariants such as Fourier-Mellin filtering. The target position map problem is set out with Figures 17 (p. 53, many-to-one combinations of retinal and eye position) and 18 (p. 54, invariant map and the many-to-one property). The map must be invariant and self-regulating. Figure 19 (p. 55, from Grossberg and Kuperstein 1986, p. 246) and Figure 20 (p. 56, the same with initial LTM traces set to zero, from p. 239) show the expansion of LTM spatial maps as more light and eye position pairs are correlated, with the learned values agreeing across different random initial conditions.

Section 21 (printed pp. 54 to 56). Presynaptic competition for long-term memory. Autoreceptors in the synaptic endings of the target map cells (Cubeddu et al. 1983; Dubocovich and Weiner 1982; Groves and Tepper 1983; Groves et al. 1981; Niedzwiecki et al. 1984; Siever and Sulser 1984; Tepper et al. 1984) reuptake transmitter from neighbouring active endings and so inhibit each other's LTM traces. The LTM equation is Equation (122), the autoreceptive associator. The text says this realises a new type of self-regulating competitive learning.

## Architecture and mechanisms

Stages and mechanisms introduced or used on these pages:

- Match gate in the ART-style hypothesis test (Figure 6, p. 41): top-down template from F2 matched against bottom-up input at F1; reset via arousal wave; search through F2 codes.
- Critical feature patterns as prototypes (Figure 7, p. 42).
- Fast-slow feedback loop, closed in ART, opened in back propagation (Figure 8, p. 43).
- VITE circuit (p. 46): a difference vector V_i matched between target position T_i and present position P_i, with a GO-signal-gated multiplicative update of P_i. The difference vector is rectified, [V_i]+.
- Outflow and inflow signals, corollary discharges, and the muscle linearization network (Figures 11 and 12, pp. 47 and 48). The cerebellar AG stage has push-pull opponent processing of error signals.
- PUP circuit (p. 49-50): present position command P_i, outflow-inflow match M_i, and adaptive gain z_i, gated by a passive gating (pauser) signal G_p.
- HMI circuit (p. 50): head-muscle match x_i, a match gate G, and sampling signals S_j.
- Adaptive vector encoder (p. 50): the common name the author gives to PUP and HMI schemes.
- Push-pull opponent pairs of LTM traces, R and L (Figures 14 and 16, pp. 51 and 53).
- Target position map (TPM) with many-to-one invariant mapping (Figures 17 and 18, pp. 53 and 54).
- Presynaptic autoreceptor competition among LTM traces that converge on one TPM cell (p. 54-55, Equation 122).

## Equations

The table has one row per numbered equation, plus the two displayed equations on p. 50 that carry no printed number. Equations are transcribed from the 200 dpi images of PDF pp. 30, 34, 35 and 39; the rest are transcribed from the text layer and the 130 dpi render where the layer was broken.

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (109) | VITE difference vector | d/dt V_i = alpha(-V_i + T_i - P_i) | V_i difference vector, T_i target position command, P_i present position command, alpha rate | 30 |
| (110) | VITE present position command | d/dt P_i = G[V_i]+ | P_i present position, G[.]+ rectified GO-gated update, G(t) GO signal | 30 |
| (111) | PUP present position command | d/dt P_i = G[V_i]+ + G_p[M_i]+ | G_p passive gating (pauser) signal, M_i outflow-inflow match | 34 |
| (112) | Outflow-inflow match | d/dt M_i = -beta M_i + gamma I_i - z_i P_i | I_i corollary discharge (muscle position), z_i LTM gain trace, beta, gamma constants | 34 |
| (113) | PUP adaptive gain control | d/dt z_i = delta G_p(-epsilon z_i + [M_i]+) | z_i LTM trace, delta, epsilon constants | 34 |
| (114) | HMI head-muscle match | d/dt x_i = -A x_i + G(sum_j S_j)(-sum_j S_j z_ji + I_i) | x_i match activity, S_j light-activated target, z_ji LTM trace, I_i corollary discharge, A constant | 34 |
| unnumbered | HMI adaptive gain control | d/dt z_ji = P{-B z_ji + S_j[x_i]+} | z_ji LTM trace, P pauser signal, B constant | 34 |
| unnumbered | Vector of rectified match activities | V = ([x_1]+, [x_2]+, ..., [x_n]+) | x_i HMI match activities | 34 |
| (117) | Match gate | G(sum_j S_j) = 1 if sum_j S_j > 0; 0 if sum_j S_j = 0 | S_j target activations | 34 |
| (118) | Hemifield gradient rule, right | z_Ri(n+1) = delta z_Ri(n) + [L(E_n)]+ | E_n light error on trial n, L odd increasing error function, delta decay | 35 |
| (119) | Hemifield gradient rule, left | z_Li(n+1) = delta z_Li(n) + [-L(E_n)]+ | as (118) | 35 |
| (120) | Fractured somatotopy rule, right | z_Ri(n+1) = [delta z_Ri(n) + L(E_n)]+ | as (118) | 35 |
| (121) | Fractured somatotopy rule, left | z_Li(n+1) = [delta z_Li(n) - L(E_n)]+ | as (118) | 35 |
| (122) | Autoreceptive associator | d/dt z_ij = epsilon S_i[-F z_ij + G x_j - H sum_k S_k z_kj] | z_ij LTM trace from cell i to TPM cell j, S_i signal, x_j TPM activity, epsilon, F, G, H constants | 39 |

The text prints the output relations of the push-pull pairs (O_R(n) depends on z_Ri(n) - z_Li(n), O_L(n) on z_Li(n) - z_Ri(n)) in prose on p. 51, not as numbered equations. Equation (115) and (116) are not printed as separate numbers; the HMI equations are numbered (114) and (117) on p. 50, and the two displayed equations between them are the unnumbered rows above.

## Parameters

No constant is given a numerical value on these pages. Symbols that are named as constants, with the page where each appears and its use:

- alpha: rate of the VITE difference vector, Eq. (109), p. 46.
- G(t): GO signal, velocity command, Eq. (110) and Figure 9b, p. 46.
- beta, gamma: decay and gain of the outflow-inflow match, Eq. (112), p. 50.
- delta, epsilon: rate and decay of the PUP adaptive gain, Eq. (113), p. 50.
- A: decay of the HMI match activity, Eq. (114), p. 50.
- B: decay of the HMI LTM trace, unnumbered equation on p. 50.
- epsilon, F, G, H: constants of the autoreceptive associator, Eq. (122), p. 55. The text says "The terms epsilon, F, G, and H are constants." and gives no values.
- delta (in Eqs. 118 to 121): decay of the hemifield and somatotopy LTM traces, p. 51. The text does not name it; the symbol is delta in the printed equation.

No table of parameters is printed in these pages.

## Figures and tables

- Figure 6, p. 41 (PDF 25): search for a correct F2 code, from Carpenter and Grossberg 1987a, p. 61. Schematic.
- Figure 7, p. 42 (PDF 26): alphabet learning, first 20 letters, vigilance rho = .5 and .8, from Carpenter and Grossberg 1987a, p. 72. Simulation; inputs are letter patterns and vigilance; reports the critical feature patterns learned per F2 node (fast learning).
- Figure 8, p. 43 (PDF 27): circuit diagram of back propagation with levels F1 to F7. Schematic.
- Figure 9, p. 46 (PDF 30): (a) learning gate with difference vector between eye-head and hand-arm target position commands; (b) VITE circuit schematic. Schematic, from Bullock and Grossberg 1987a.
- Figure 10, p. 47 (PDF 31): GO signals and velocity profiles for 20 and 60 unit movements lasting 560 ms. Simulation, from Bullock and Grossberg 1987a; reports superimposable velocity profiles after rescaling.
- Figure 11, p. 47 (PDF 32): outflow and inflow signals. Schematic.
- Figure 12, p. 48 (PDF 32): muscle linearization network with outflow-inflow interface. Schematic, from Grossberg and Kuperstein 1986, p. 136.
- Figure 13, p. 49 (PDF 33): PUP circuit. Schematic.
- Figure 14, p. 51 (PDF 35): conditioned and unconditioned pathways from first and second light. Schematic, from Grossberg and Kuperstein 1986, p. 38.
- Figure 15, p. 52 (PDF 36): saccadic error correction with sampling from a non-invariant target map; LTM values after learning, muscle response function, errors in 100 trials before and after learning. Simulation, from Grossberg and Kuperstein 1986, p. 89.
- Figure 16, p. 53 (PDF 37): opponent conditioning, two ways (agonist and antagonist strips). Schematic, from Grossberg and Kuperstein 1986, p. 70.
- Figure 17, p. 53 (PDF 37): many combinations of retinal and eye position encode one target position. Schematic.
- Figure 18, p. 54 (PDF 38): invariant map (a) and many-to-many activation (b). Schematic; the caption text is partly garbled in the layer and reads "Figure 1B" in the extraction.
- Figure 19, p. 55 (PDF 39): LTM spatial maps as light and eye position combinations grow, random initial traces, from Grossberg and Kuperstein 1986, p. 246. Simulation; panels (a) to (f) at growing numbers of correlated positions.
- Figure 20, p. 56 (PDF 40): as Figure 19 with initial LTM traces set to zero, from Grossberg and Kuperstein 1986, p. 239. Simulation.

Figure count is 15 (Figures 6 to 20).

## Simulations

- Alphabet learning (Figure 7, p. 42, from Carpenter and Grossberg 1987a). Protocol: the first 20 letters presented in order to F1; vigilance .5 and .8. Reported result: critical feature patterns that act as prototypes, with the fast learning case shown.
- Velocity profiles for 20 and 60 unit movements (Figure 10, p. 47, from Bullock and Grossberg 1987a). Protocol: equal GO signals, movements lasting 560 ms. Reported result: equal durations and superimposable velocity profiles after axis rescaling.
- Saccadic error correction with sampling (Figure 15, p. 52, from Grossberg and Kuperstein 1986). Protocol: sampling from a non-invariant target map, a slower-than-linear muscle function, a linear learning function; errors recorded over 100 trials before and after learning. Reported result: errors reduced after learning, undershoots and overshoots shown by sign.
- Map expansion and self-regulation (Figures 19 and 20, pp. 55 and 56, from Grossberg and Kuperstein 1986). Protocol: increasing numbers of correlated retinal and eye positions; random versus zero initial LTM traces. Reported result: learned LTM values in corresponding positions agree, so the map reorganises to preserve earlier learning.

Parameter values for these simulations are not printed in these pages.

## Claims, predictions, limits

Claims stated by the author on these pages: ART learns stably in real time because the fast-slow loop is closed and top-down expectations are learned; back propagation is off-line and opens the fast-slow loop; the vigilance parameter tunes discrimination; search over codes avoids local minima; learning of invariant maps in head coordinates is self-regulating; autoreceptor competition gives a new form of self-regulating competitive learning. The author says the push-pull rule instantiates comparisons between increments and baseline terms used in Rescorla and Wagner (1972) and Sutton and Barto (1981).

Limits the author states: the VITE circuit alone is not sufficient for variable-speed variable-load arm movement and needs parallel circuits; the autoassociator capacity is about 0.15n; mismatch-driven learning in the mismatch mode can cause a noise catastrophe; the author says the AG stage model adds features "critical to its success" in correcting movement errors. The text also says the PUP and HMI mechanisms are hypotheses ("it has been suggested", "is hypothesized").

## Relations

Works the text says it builds on, extends, replaces or contrasts with, as printed:

- Builds on: Carpenter and Grossberg 1987a (ART 1, the source of Figures 6 and 7); Grossberg and Kuperstein 1986 (ballistic eye movements, Figures 12, 14, 15, 16, 19, 20); Bullock and Grossberg 1987a (VITE, Figures 9 and 10); Grossberg 1982, 1987b (planned sensory-motor control).
- Contrasts with: back propagation (Widrow 1962; Werbos 1974; Parker 1982, 1985, 1986; Rumelhart, Hinton and Williams 1986); the interactive activation model (McClelland and Rumelhart 1981; Rumelhart and McClelland 1982; McClelland 1987); autoassociators and the Boltzmann machine (Ackley, Hinton and Sejnowski 1985); simulated annealing (Kirkpatrick et al. 1982, 1983); NETtalk (Sejnowski and Rosenberg 1986).
- Compares with: Rescorla and Wagner 1972 and Sutton and Barto 1981 for increment-baseline terms.
- Replaces or abandons: the postulates of the interactive activation model, which the author says have been abandoned in favour of ART postulates.

## Forward and backward references

Symbols used here and defined elsewhere, with the place I could find them in the full text (I did not re-read the full text beyond these pages):

- ART, F1, F2, STM, LTM, vigilance: defined in Sections 1 to 16 of the paper, before PDF page 24 (printed p. 40). Figure 5 (the ART architecture, earlier in the paper) is cited in item Q.
- Adaptive vector encoder and the GO signal are introduced here; the text says GO is "schematized in Figure 9b".
- Equations (115) and (116) are not printed on these pages. The unnumbered equations on p. 50 sit where they would be.

Later parts depend on the material here: the reference list and the bibliography pages (PDF 40 to 45) are the end of the document. The segment does not point forward to later sections.

## Page log

page_view: p. 24 (PDF) — text layer only; items A and B of Section 17 (printed p. 40); no figure. Not viewed as image.
page_view: p. 25 — text layer only; items C to G; Figure 6 (printed p. 41) and Figure 7 are on pp. 25 and 26. Figure 6 and Figure 7 captions read from the layer. Not viewed as image.
page_view: p. 26 — text layer only; items G and H; Figure 7 alphabet grid (printed p. 42). Not viewed as image.
page_view: p. 27 — text layer only; items H to K; Figure 8 back propagation diagram (printed p. 43). Not viewed as image.
page_view: p. 28 — text layer only; items K to M (printed p. 44). Not viewed as image.
page_view: p. 29 — text layer only; items M to Q and the heading "18. INTERNALLY REGULATED LEARNING" at the foot of the page (printed p. 45). Not viewed as image.
page_view: p. 30 — viewed as image at 200 dpi: Figure 9 (a) and (b); Equations (109) and (110); Figure 9 text continues section 18 (printed p. 46). The section 18 heading is on p. 29, not here.
page_view: p. 31 — text layer only; Figure 10 velocity profiles and Figure 9 caption continuation (printed p. 47). Not viewed as image.
page_view: p. 32 — text layer only; Figures 11 and 12 (printed p. 48). Not viewed as image.
page_view: p. 33 — text layer only; Figure 13 PUP circuit schematic (printed p. 49). Not viewed as image.
page_view: p. 34 — viewed as image at 200 dpi: Equations (111) to (117), the adaptive gain equation, the vector V and the match gate; section 19 heading (printed p. 50).
page_view: p. 35 — viewed as image at 200 dpi: Figure 14; Equations (118) to (121); section 20 heading (printed p. 51).
page_view: p. 36 — text layer only; Figure 15 saccadic simulation (printed p. 52). Not viewed as image.
page_view: p. 37 — text layer only; Figure 16 and Figure 17 (printed p. 53). Not viewed as image.
page_view: p. 38 — text layer only; Figure 18 (printed p. 54). Not viewed as image.
page_view: p. 39 — viewed as image at 200 dpi: Figure 19 panels (a) to (f) and Equation (122); section 21 opening (printed p. 55).
page_view: p. 40 — text layer only; Figure 20 and the start of the reference list (printed p. 56). Not viewed as image.
page_view: p. 41 — text layer only; references (printed p. 57), bibliography. Confirmed bibliography.
page_view: p. 42 — text layer only; references (printed p. 58), bibliography. Confirmed bibliography.
page_view: p. 43 — text layer only; references (printed p. 59), bibliography. Confirmed bibliography.
page_view: p. 44 — text layer only; references (printed p. 60), bibliography. Confirmed bibliography.
page_view: p. 45 — text layer only; references (printed p. 61), bibliography. Confirmed bibliography.

Pages with an image view: 30, 34, 35, 39. The other 18 pages were read from the text layer, and their figures were identified from captions. This note does not claim an image view for them.

## Segment check

Counted: numbered equations on PDF pp. 24 to 45 are (109) to (122), with (115) and (116) untagged on p. 34 (confirmed on the page image); plus two unnumbered displays on p. 34 (HMI gain and vector V). That is 12 numbered labels ((109) to (114) and (117) to (122)) and 2 unnumbered displays, 14 equations, all with rows in the table. Parameter tables: none on these pages. Figures: 15 (Figures 6 to 20); the note's count matches. Printed section headings: 17 (tail, p. 40 to 45, text layer), 18 (heading on p. 45, PDF 29), 19 (p. 50, PDF 34), 20 (p. 51, PDF 35), 21 (p. 54, text layer). The reference list runs PDF 40 to 45.

Added: nothing. No equation, parameter or figure was missing.

Corrected, old to new:
1. Page log, p. 29: "items M to Q (printed p. 45)" -> also records the heading "18. INTERNALLY REGULATED LEARNING" at the foot of the page. The heading is not on p. 30.
2. Page log, p. 30: "section 18 opening (printed p. 46)" -> the section 18 heading is on p. 29; p. 30 carries the continuing text and Figure 9.

Checked against page images (pp. 30, 34, 35, 39; the Page log lists these four as the only image views):
- Equations, all terms, signs and indices: (109), (110), (111), (112), (113), (114), the unnumbered HMI gain and vector V (p. 34), (117), (118), (119), (120), (121), (122). All agree with the rows as printed. No change.
- Parameters: the constants epsilon, F, G, H are called constants with no values (p. 39); no numerical values appear on pp. 30, 34, 35, 39. Agrees.
- Figure 9 (p. 30): eye-head and hand-arm TPC, DV, PPC, learning gate; VITE block diagram with GO signal. Agrees.
- Figure 14 (p. 35): source Grossberg and Kuperstein 1986, p. 38. Agrees.
- Figure 19 (p. 39): caption says initial LTM values randomly chosen, source p. 246. Agrees. Panel (f) left end sits just under the 1.00 tick, a little above the note's wording elsewhere; the note gives no endpoint values, so nothing changed.

Not image-checked: Section 17 items A to Q and their figure cites (text layer only, per the page log), Figure 20 (p. 40) and the reference list. The Section 17 and Figure 20 statements stand as read from the text layer.
