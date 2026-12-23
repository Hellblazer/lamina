# Bullock and Grossberg (1988), VITE, segment 3 of 4: PDF pp. 41-60 (book pp. 333-352)

## Scope

PDF pages 41 to 60, printed pages 333 to 352 (running heads "Arm Movements" and "Bullock and Grossberg"). Sections as printed, with PDF page:

- End of 13.18 (text, p. 333, PDF 41)
- 13.19 Synchrony, Variable Speed Control, and Fast Freeze (p. 333, PDF 41)
- 13.20 Opponent Processing of Movement Commands (pp. 334-336, PDF 42-44)
- 13.21 System Equations (pp. 336-337, PDF 44-45)
- 13.22 Computer Simulation of Movement Synchrony and Duration Invariance (pp. 339-340, PDF 47-48)
- 13.23 Computer Simulation of Changing Velocity Profile Asymmetry at Higher Movement Speeds (pp. 341-344, PDF 49-52)
- 13.24 Why Faster-than-Linear or Sigmoid Onset Functions? (pp. 342-345, PDF 50-53)
- 13.25 Computer Simulation of Velocity Amplification during Target Switching (pp. 345-346, PDF 53-54)
- 13.26 Reconciling Staggered Onset Times with Synchronous Termination Times (pp. 345-348, PDF 53-56)
- 13.27 Computer Simulation of the Inverse Relation between Duration and Peak Velocity (pp. 348-351, PDF 56-59)
- 13.28 Speed-Accuracy Trade-off: Woodworth's Law and Fitts' Law, opening only (p. 352, PDF 60)

This part turns the VITE circuit of 13.18 into equations and then tests it. Section 13.20 argues that an agonist-antagonist opponent organization is needed to turn difference vector (DV) components into present position command (PPC) inputs that can match an arbitrary target position command (TPC). Section 13.21 gives the two differential equations (13.2) and (13.3), the threshold output (13.4), and the GO signal form (13.5) to (13.6). Sections 13.22 to 13.27 simulate that circuit against synchrony, duration invariance, speed-dependent velocity asymmetry, target-switching amplification, staggered onsets, the duration against velocity curve, and the Lestienne (1979) data. Section 13.28 opens the speed-accuracy results that continue on PDF p. 61.

## Content by section

13.19 (p. 333). Describes synergist updating. Each synergist's PPC is updated at a rate proportional to its distance from target and to one GO signal broadcast to the whole synergy. A numerical example (distances 4 and 2, rates in ratio 2:1) gives equal durations of about 2 time units. The GO magnitude sets speed (inversely to duration) and zero GO gives fast freeze. Refers to Figure 13.15 (outside this segment).

13.20 (pp. 334-336). Gated dipole antagonist rebound after a nonspecific arousal burst, cited to Grossberg (1978a, Section 54; reprinted 1982a). The text then gives the opponent argument: a positive target-minus-present difference drives an agonist output, and the opposite sign must relax the antagonist. Figure 13.16 (p. 335, PDF 43) draws agonist and antagonist DV stages, GO-driven SHUNT boxes, and crossed inhibitory links to the PPC stage. No equations for the antagonist are printed.

13.21 (pp. 336-337). States that the trajectory is an emergent property of nonlinear integration and feedback under variable gain. Gives the system (13.2) to (13.4) for a single agonist channel: V is the DV population, P the PPC population, T the TPC, G the GO signal. Figure 13.17 (p. 337, PDF 45) shows the T, V, G and P variables.

13.22 (pp. 339-340). Movement synchrony and duration invariance. All agonist channels get the same GO G(t) at t = 0 with T(0) > P(0). The text argues that the VITE output defines a synergy, and that the result is proved in Appendix 2. Figure 13.18 (p. 340, PDF 48) shows V, G, P and dP/dt for a 1100 msec movement, with T = 0 before t = 0 and 20 after. The text says the bell-shaped velocity profile has a decelerative portion slightly longer than the accelerative portion, as in the data of 13.8, 13.9, 13.12 and 13.13.

13.23 (pp. 341-344). Figure 13.19 (p. 341, PDF 49): 20 and 60 unit movements with the same GO last 560 msec, with superimposable velocity profiles after rescaling. Figure 13.20 (p. 343, PDF 51): raising G0 makes the dP/dt profile more symmetric. Symmetry ratios SR = .40, .45, .49 for slow, medium and fast 20 unit movements. Panel D overlays normalised profiles. The text says that at still larger G0 the asymmetry reverses (symmetry ratio above .5), as in Zelaznik, Schmidt and Gielen (in press). Figure 13.21 (p. 344, PDF 52): a slower-than-linear onset (panels A and B, gamma = 1) gives SR .41 (slow) and .26 (fast); a linear onset (panels C and D, gamma = 0) gives SR .43 and .33.

13.24 (pp. 342-345). The faster-than-linear onset is read as part of a sigmoid whose slower part comes after P is near T. Slower-than-linear g(t) = t(beta + t)^-1 and linear g(t) = t are compared at slow and fast speeds (Figure 13.21, p. 344). A sigmoid GO can come from a chain of shunting equations (13.7) to (13.9) driven by a step. Figure 13.22 (p. 346, PDF 54) shows S-shaped G rising to about 20 for a 350 msec movement, with dP/dt peaking near 128. The text gives SR .44 to .50 for this series and says a best-fitting G(t) awaits direct PPC measurements.

13.25 (pp. 345-346). Velocity amplification when T is switched during a GO that is already growing. Figure 13.23 (p. 347, PDF 55): panel A (synchronous onset) peaks near 102 deg/sec; panel B (T switched after 300 msec of GO growth) peaks near 235. The text prints "235 versus 102". The paper attributes the effect to the prior GO build-up and to the "anomalous velocity multiplication" of Georgopoulos et al. (1981).

13.26 (pp. 345-348). Staggered DV onsets with synchronous termination. Cites Hollerbach, Moore and Atkeson (1986) for the need. Figure 13.24 (p. 349, PDF 57) has four blocks (I to IV, G0 = 10, 20, 40, 80) with DV onsets at 0, 150 and 300 msec. End times read from the figure: block I 1140, 1130, 1120 msec; block II 770, 780, 770; block III 530, 540, 570; block IV 380, 400, 480. The text gives stagger up to 26% of movement time in block I and 39% in block II. It says synchrony breaks down gently in blocks III and IV, where the earliest components run over 50% of their path before later ones start.

13.27 (pp. 348-351). Figure 13.25A (p. 350, PDF 58): simulated duration (sec, 0 to 0.90) against peak velocity (deg/sec, 0 to 930), lower curve 30 degrees, upper curve 60 degrees. Figure 13.25B is Lestienne (1979) data for a 60 degree movement: agonist burst duration (squares) and antagonist burst onset (dots) against peak velocity (rad/sec). The text gives two caveats. First, Equation (13.10), MT = D / mean velocity, makes a duration against mean velocity curve have this shape by definition. Second, the VITE circuit works with other circuits for loads and variable velocity. The authors read the short initial EMG bursts (about one fourth of the movement at medium and high speed) as evidence that the PPC stage is higher in the outflow channel than the spinal motorneurons, conditional on PPC updating taking most of the time. They attribute multiphasic EMG to lag errors (Bullock and Grossberg 1988b; Feldman 1986; Ghez and Martin 1982; Grossberg and Kuperstein 1986).

13.28 opening (p. 352, PDF 60). Table 13.1 (p. 352): title "For fixed duration (MT), error grows in proportion to distance." MT = .56 in all rows; distances 10, 20, 40, 80; errors .084, .170, .349, .700. Text starts the speed-accuracy argument: a finite averaging rate alpha makes V lag P, so P overshoots T more when G0 is large. The section says the model fits Woodworth (1899) and Fitts (1954) laws. Its continuation is on PDF 61, outside this segment.

## Architecture and mechanisms

- DV population V, eq. (13.2): excited by the TPC T, inhibited by the PPC P, rate alpha. Page 44 (PDF 44).
- PPC population P, eq. (13.3): integrates G[V]+. Page 44 (PDF 44).
- Output threshold, eq. (13.4): [V]+ = V if V > 0, 0 if V <= 0. The threshold is the number 0. Page 44 (PDF 44).
- GO signal, eqs. (13.5) and (13.6): G(t) = G0 g(t), with onset g(t) = t^n / (beta^n + gamma t^n) for t >= 0. Page 46 (PDF 46).
- Opponent channels, Section 13.20 and Figure 13.16 (PDF 43): agonist and antagonist DV stages, shunt by GO, crossed inhibitory links to PPC.
- Shunting GO sigmoid, eqs. (13.7) to (13.9) (PDF 50 and 53): step input, then two cascaded stages with decay A and saturation B.
- Fast freeze: GO set to zero stops P (13.19, 13.21).
- Mechanisms named in text: shunting (Grossberg 1970, 1973, 1982a; Sperling and Sondhi 1968), gated dipole rebound (Grossberg 1978a, 1982a), duration invariance (Appendix 2, outside segment).

## Equations

Nine numbered equations on these pages. Each row is transcribed from the page image.

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (13.2) | DV population dynamics | dV/dt = alpha(-V + T - P) | V DV activity; T TPC; P PPC; alpha rate | 44 |
| (13.3) | PPC integration of gated DV | dP/dt = G[V]+ | P PPC activity; G GO; [V]+ rectified DV | 44 |
| (13.4) | Output threshold | [V]+ = V if V > 0; 0 if V <= 0 | threshold 0 | 44 |
| (13.5) | GO signal as amplitude times onset | G(t) = G0 g(t) | G0 GO amplitude; g onset function | 46 |
| (13.6) | Onset function family | g(t) = t^n / (beta^n + gamma t^n) for t >= 0; 0 for t < 0 | n exponent; beta, gamma in {0,1} in text | 46 |
| (13.7) | Step GO input | G0(t) = G0 for t >= 0; 0 for t < 0 | G0 reused as the step amplitude | 50 |
| (13.8) | First shunting stage | dG1/dt = -A G1 + (B - G1) G0 | A decay; B saturation; G1; G0 the step amplitude of (13.7) | 50 |
| (13.9) | Second shunting stage | dG2/dt = -A G2 + (B - G2) G1 | G2 sigmoid GO | 53 |
| (13.10) | Duration against mean velocity | MT = D / mean velocity | MT movement time; D distance | 59 |

Equation (13.1) and (13.11) to (13.12) are not on these pages. The equation (13.8) and (13.9) symbols match the page; the text says the sigmoid GO is "the output of the second neuron population".

## Parameters

Every constant with a value on these pages (symbol, value, units, page, use):

1. alpha = 30, Fig. 13.18 caption (p. 340, PDF 48); used in (13.2)
2. n = 1.4, Fig. 13.18 caption (PDF 48); used in (13.6)
3. beta = 1, Fig. 13.18 caption (PDF 48); (13.6)
4. gamma = 0, Fig. 13.18 caption (PDF 48); (13.6)
5. T = 0 for t < 0 and T = 20 for t >= 0, Fig. 13.18 caption (PDF 48); (13.2)
6. Movement duration 1100 msec, Fig. 13.18 (PDF 48)
7. Movement duration 560 msec, 20 and 60 unit movements, Fig. 13.19 (p. 341, PDF 49); parameters by reference to Fig. 13.18
8. alpha = 30, Fig. 13.21 (p. 344, PDF 52); (13.2)
9. n = 1, Fig. 13.21 (PDF 52); (13.6)
10. beta = 1, Fig. 13.21 (PDF 52); (13.6)
11. gamma = 1, slower-than-linear onset, panels A and B (PDF 52)
12. gamma = 0, linear onset, panels C and D (PDF 52)
13. alpha = 25, Fig. 13.22 (p. 346, PDF 54); (13.2)
14. A = 1, Fig. 13.22 (PDF 54); (13.8), (13.9)
15. B = 25, Fig. 13.22 (PDF 54); (13.8), (13.9)
16. Movement duration 350 msec, Fig. 13.22 (PDF 54)
17. GO-before-T delay of about 300 msec, Fig. 13.23 (p. 347, PDF 55); other parameters as Fig. 13.18
18. G0 = 10, 20, 40, 80, Fig. 13.24 (p. 349, PDF 57); four blocks
19. DV onset delays 0, 150, 300 msec, Fig. 13.24 (PDF 57)
20. Distance parameters for the 30 and 60 degree curves, Fig. 13.25A (p. 350, PDF 58); parameters by reference to Fig. 13.18
21. MT = .56 and distances 10, 20, 40, 80, Table 13.1 (p. 352, PDF 60); the text says the same parameter choices as Fig. 13.18

Not printed on these pages: the numerical method and step size, the antagonist channel constants, the inflow and PUP constants (these come later), and the sigmoid stage parameters beyond Figure 13.22.

## Figures and tables

- Figure 13.16 (p. 335, PDF 43): schematic, opponent agonist and antagonist DV and PPC stages with GO shunts.
- Figure 13.17 (p. 337, PDF 45): schematic, network variables T, V, G, P.
- Figure 13.18 (p. 340, PDF 48): simulation of V, G, P and dP/dt for a 1100 msec movement, faster-than-linear onset.
- Figure 13.19 (p. 341, PDF 49): simulation, 20 and 60 unit movements, G and dP/dt, rescaled superimposition.
- Figure 13.20 (p. 343, PDF 51): simulation, velocity profiles for slow, medium and fast 20 unit movements, SR .40, .45, .49; panel D overlay.
- Figure 13.21 (p. 344, PDF 52): simulation, slower-than-linear and linear onsets, SR .41, .26, .43, .33.
- Figure 13.22 (p. 346, PDF 54): simulation, sigmoid GO, 350 msec movement, V, G, P, dP/dt.
- Figure 13.23 (p. 347, PDF 55): simulation, target switching; peaks about 102 (A) and 235 (B).
- Figure 13.24 (p. 349, PDF 57): simulation, staggered DV onsets, end times per block (see Content).
- Figure 13.25 (p. 350, PDF 58): A is simulation (duration against peak velocity, 30 and 60 degrees); B is Lestienne (1979) data, reprinted with permission.
- Table 13.1 (p. 352, PDF 60): simulation output, MT .56, distance and error values as above.

## Simulations

- 13.18 (PDF 48): protocol above. Reported: V rises then falls; P approaches T monotonically (no bell shape); dP/dt is bell-shaped with decelerative part slightly longer than accelerative.
- 13.19 (PDF 49): GO common; 20 and 60 units; 560 msec; reported superimposable profiles after rescaling.
- 13.20 (PDF 51): G0 increased; T(0)-P(0) fixed. Reported SR .40, .45, .49, with reversal at larger G0 (text, p. 342).
- 13.21 (PDF 52): slow and fast movements; SR .41 and .26 (slower-than-linear, gamma = 1); SR .43 and .33 (linear, gamma = 0).
- 13.22 (PDF 54): sigmoid GO from (13.7) to (13.9), alpha = 25, A = 1, B = 25, 350 msec. Reported S-shaped G to about 20; SR range .44 to .50 (text).
- 13.23 (PDF 55): T switched 300 msec after GO onset. Reported peak 235 against 102 for synchronous onset.
- 13.24 (PDF 57): four G0 values and three DV onset delays. Reported end-time bars as listed in Content.
- 13.25A (PDF 58): duration against peak velocity, 30 and 60 degrees; no numbers printed beyond axes.

The text (p. 343, 13.23) describes the symmetry ratio as the time to move half the distance, .5(T(0)-P(0)), divided by MT.

## Claims, predictions, limits

- The GO signal sets speed and a zero GO freezes the PPC (13.19, 13.21).
- The trajectory is an emergent property of the nonlinear integration and feedback (13.21).
- Velocity asymmetry changes with G0, with reversal at larger G0 (13.23). The text reports a match to Zelaznik et al. (in press) and does not present this as a tested prediction.
- Velocity amplification in target switching follows from prior GO growth (13.25).
- Staggered onsets with synchronous ends follow from the GO-DV interaction (13.26). The authors say the result needs experimental tests of predicted GO-DV correlations.
- Equation (13.10) gives a duration against mean velocity curve this shape by definition (13.27). For peak velocity, the shape of Figure 13.25A comes from the correlation of mean and peak velocity that duration invariance gives in VITE trajectories (13.22, 13.27). The authors state the first point as a caveat.
- The PPC stage lies higher in the outflow channel than the spinal motorneurons, conditional on PPC updating taking most of the movement time (13.27). Stated as a conditional inference.
- Limits the authors give here: the sigmoid onset choice is open (13.24); the GO time course needs direct PPC measurement (13.22, 13.24).

## Relations

- Grossberg (1978a, Section 54; 1982a): gated dipole antagonist rebound, cited at 13.20.
- Grossberg (1970, 1973, 1982a) and Sperling and Sondhi (1968): shunting equations, cited at 13.24.
- Hollerbach, Moore and Atkeson (1986): staggered muscle onsets with synchronous endpoints, cited at 13.26 as the motivating study. The authors say their own result adds a neural mechanism.
- Georgopoulos et al. (1981): target-switching data, cited at 13.25.
- Zelaznik, Schmidt and Gielen (in press): velocity asymmetry reversal, cited at 13.23.
- Lestienne (1979): duration against peak velocity data, cited at 13.27 (Figure 13.25B).
- Bullock and Grossberg (1988b): cooperating circuits for loads and velocity, cited at 13.27.
- Feldman (1986), Ghez and Martin (1982), Grossberg and Kuperstein (1986): lag-error registration, cited at 13.27.
- Carpenter and Grossberg (1987a, 1988a), Grossberg (1987b, 1987c), Grossberg and Stone (1986a): attentional gain control as the cognitive analog of GO, cited at 13.18 (p. 333).
- Georgopoulos, Schwartz and Kettner (1986): withheld-movement cells with DV-like properties, cited at 13.18 (p. 333) as support for GO lying between DV and PPC.

## Forward and backward references

- Symbols defined earlier: T, P, V, G, alpha are introduced in the text of 13.18 and used in 13.21 (equations defined here, PDF 44). Figure 13.15 is referred to from 13.19 (PDF 41); it is on an earlier page, outside this segment.
- Equation (13.1) (Fitts' law) is defined before this segment; its location is in segment 2 or earlier (not checked against full_text).
- Appendix 2 (duration invariance, A31 to A43) is cited at 13.22 and 13.26 (PDF 47, 56); it is in the full text beyond this segment.
- Equation (13.11) and (13.12) (PDF 61-62) continue the 13.28 argument, outside this segment.
- Later parts depend on this segment's (13.2) to (13.9) for the solution in Appendix 1 (A1 to A30), the duration invariance proof in Appendix 2 (A31 to A43), and the PUP circuit in Appendix 3.
- The GO onset g(t) of (13.6) reappears as the beta and gamma of the PUP equations (A45) (full text, PDF 75); the text does not say they are the same quantities.

## Page log

page_view: p. 333 (PDF 41), end of 13.18 and 13.19 opening: synergist update, GO signal, fast freeze example; no equation printed.
page_view: p. 334 (PDF 42), 13.18 end and 13.20 opening: gated dipole rebound and opponent argument; no equation or constant.
page_view: p. 335 (PDF 43), Figure 13.16, opponent interactions, agonist and antagonist DV and PPC stages with GO shunts; schematic.
page_view: p. 336 (PDF 44), 13.21 opening and Eqs. (13.2), (13.3), (13.4) as printed; threshold 0.
page_view: p. 337 (PDF 45), Figure 13.17 network variables T, V, G, P; schematic.
page_view: p. 338 (PDF 46), text and Eqs. (13.5), (13.6) as printed; beta, gamma each 1 or 0 in text.
page_view: p. 339 (PDF 47), 13.22 opening: T(0) - P(0) varied with the same G(t); no numbers.
page_view: p. 340 (PDF 48), Figure 13.18 and caption: alpha 30, n 1.4, beta 1, gamma 0; 1100 msec; T 0 then 20.
page_view: p. 341 (PDF 49), Figure 13.19: 20 and 60 unit movements, 560 msec; parameters by reference.
page_view: p. 342 (PDF 50), 13.23 text and 13.24 opening; Eqs. (13.7) and (13.8) begin on this page, see PDF 50.
page_view: p. 343 (PDF 51), Figure 13.20: SR .40, .45, .49; panel D normalised overlay.
page_view: p. 344 (PDF 52), Figure 13.21: slower-than-linear (gamma 1) and linear (gamma 0) onsets; SR .41, .26, .43, .33.
page_view: p. 345 (PDF 53), Eq. (13.9) and 13.24 text; 13.25 opening; no new constant.
page_view: p. 346 (PDF 54), Figure 13.22: alpha 25, A 1, B 25; 350 msec; S-shaped G to about 20.
page_view: p. 347 (PDF 55), Figure 13.23: peaks about 102 (A) and 235 (B); text "235 versus 102"; 300 msec delay.
page_view: p. 348 (PDF 56), 13.26 text and 13.27 opening; staggers 26% and 39%; blocks III and IV break down.
page_view: p. 349 (PDF 57), Figure 13.24: G0 10, 20, 40, 80; onset delays 0, 150, 300; end-time labels as in Content.
page_view: p. 350 (PDF 58), Figure 13.25: A duration against peak velocity, 30 and 60 degrees; B Lestienne data.
page_view: p. 351 (PDF 59), Eq. (13.10) MT = D / mean velocity; EMG caveats; no new constant.
page_view: p. 352 (PDF 60), Table 13.1 (MT .56; distances 10, 20, 40, 80; errors .084, .170, .349, .700) and 13.28 opening.

## Bibliography

None of pages 41 to 60 is bibliography. All 20 pages are body text, figures, or tables.

## Segment check

Counted: 9 numbered equations on PDF 41-60 ((13.2) to (13.10)); (13.1) and (13.11) to (13.12) are not on these pages. 1 parameter table (Table 13.1), 10 figures (13.16 to 13.25 with 13.25 split into A and B), and the printed section headings 13.19 to 13.28. Page log: all 20 pages (PDF 41-60) have a line.

Added: nothing. No equation, table, figure or printed heading was missing from the note.

Corrected: equation (13.8), equation table row, `G0(t)` to `G0`. The page prints the step amplitude G0 with no argument; (13.7) defines G0(t) as the step, and the row now says so.

Checked against the page image (14 items, one short of the fifteen the check asks for; the rest of the figure items are listed below as unverified): equations (13.2), (13.3), (13.4), (13.5), (13.6), (13.7), (13.8), (13.9); parameters alpha = 30, n = 1.4, beta = 1, gamma = 0 for Fig. 13.18 (PDF 48); Figure 13.25A axes (duration 0 to 0.90 s, peak velocity 0 to 930 deg/s) and its 30 and 60 degree curves (PDF 58); Table 13.1 MT .56, distances 10, 20, 40, 80, errors .084, .170, .349, .700 (PDF 60). Those matched the note apart from (13.8).

Not image-checked in this pass: PDF 49 to 52, 54 to 57 and 59 (Figures 13.19 to 13.24, Eq. (13.10) on PDF 59). The text-layer values for them stand unverified, including SR .40/.45/.49 and .41/.26/.43/.33, end-time bars for Fig. 13.24, peak 128 for Fig. 13.22 dP/dt, and the 102/235 peaks.
