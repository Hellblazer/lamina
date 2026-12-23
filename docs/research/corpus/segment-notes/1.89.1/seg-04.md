# Bullock and Grossberg (1988), segment 4 of 4: PDF pp. 61-77

## Scope

PDF pages 61 to 77 (book pp. 353 to 369). Section headings as printed on these pages:

- Table 13.2 and the text after it (p. 353, PDF 61), continuing Section 13.28 (heading on an earlier page, not on these pages).
- 13.29 Computer Simulation of Peak Acceleration Data (p. 355, PDF 63), with Table 13.3 (p. 356, PDF 64).
- 13.30 Updating the PPC using Inflow Signals during Passive Movements (p. 356, PDF 64; continues p. 357, PDF 65), with Figure 13.26 (p. 358, PDF 66).
- 13.31 Concluding Remarks (p. 359, PDF 67).
- Appendix 1: Bell-Shaped Velocity Profile, Fitts' Law, and Staggered Onset Times (pp. 360-364, PDF 68-72).
- Appendix 2: Synchrony and Duration Invariance (pp. 365-366, PDF 73-74).
- Appendix 3: Passive Update of Position (pp. 367-369, PDF 75-77).

The segment has no bibliography. The chapter ends on p. 369 (PDF 77) by naming the mechanism of (A45) and (A46) an Adaptive Vector Encoder. The pages are the close of the Woodworth and Fitts discussion, the peak acceleration comparison, the PUP section, and the three appendices.

This part of the paper gives the closed-form analysis behind the VITE model. Appendix 1 solves the single-channel equations for a step GO and derives Fitts' law for one case (overshoot error E) and a staggered onset. Appendix 2 proves duration invariance for any continuous GO signal. Appendix 3 gives the PUP learning equations for passive position updating.

## Content by section

Table 13.2 and Woodworth/Fitts (p. 353, PDF 61; p. 354, PDF 62). Table 13.2 is a simulation at fixed error level. The distance T(0)-P(0) is doubled from 2 to 64 units, and G0 is lowered to hold the error roughly constant (errors .057 to .059). MT rises from .39 to .91, roughly linearly in log distance. The text says errors are measured to a mathematical point of zero width, and that a physical target can be hit errorlessly by choosing a TPC at the near side of the target. Woodworth's law is said to follow from duration invariance, shown in Appendix 2. Fitts' law is proved in one case only (Appendix 1). Equation (13.12) gives the Fitts form. The text cites Keele (1982), Schmidt (1982), Zelaznik, Hawkins and Kisselburgh (1983), Meyer, Smith and Wright (1982) for the initial-impulse phase and the speed-accuracy trade-off. It also cites Georgopoulos (1986, p. 151) for a range effect, and Carlton (1979) for two-part movements.

13.29 Computer Simulation of Peak Acceleration Data (p. 355, PDF 63). Bizzi et al. (1984) measured peak accelerations of forearm movements in monkeys at 20 and 60 degrees. One time unit is set to 10 msec. Two G0 values give durations near 554 and 692 msec. Because of duration invariance, the same durations hold across a range of T(0)-P(0). The 60 degree distance is constrained to be three times the 20 degree distance, and the authors search for the T(0)-P(0) values that best fit the peak acceleration data. The VITE fit is said to be better than the minimum-jerk model of Hogan (1984).

13.30 (p. 356, PDF 64; p. 357, PDF 65). The authors say the VITE model is incomplete, and that Bullock and Grossberg (1988b) solve other design problems. The section gives a solution for updating the PPC by inflow during passive movement. It cites Gellman, Gibson and Houk (1985), Clark et al. (1985), and Evarts and Fromm (1978). A difference vector DV_p (inflow minus gated outflow) updates the PPC. Outflow is recalibrated by an adaptive LTM trace z. The GO signal inhibits the outflow-inflow match stage and inhibits learning. The attenuation of inflow is said to grow with GO size, and its form (possibly sigmoid) is left as a hypothesis for parametric study.

13.31 (p. 359, PDF 67). Concluding remarks. The VITE and PUP circuits do not cover all arm control. Sequential TPC read-out (Grossberg and Kuperstein 1986, Chapter 9), linearization of a nonlinear muscle plant (ibid., Chapter 5), and adaptation to variable loads (Bullock and Grossberg 1988b) are named as the missing pieces.

Appendix 1 (pp. 360-364, PDF 68-72). Solves (A1) and (A2) for a step GO. For an agonist with T(0) > P(0) and V(0) = 0, V stays nonnegative and P follows an impulse response g(t). Three cases: alpha > 4G (bell-shaped g, A11), alpha = 4G (A13), alpha < 4G (damped sine, A14). Movement time is 2 pi / sqrt(4 alpha G - alpha^2) (A15). Overshoot E (A17, A18) gives Fitts' law (A19) in the case alpha < 4G. For a negative initial V(0) = -P(0), P stays fixed until V crosses zero at t1 (A26), giving a staggered onset (A30). The text says the staggered onset is used in Section 13.26 for the synergy.

Appendix 2 (pp. 365-366, PDF 73-74). Proves duration invariance for an arbitrary nonnegative continuous G(t). Q = P - T0 and v, q are rescaled variables. The result P(t) = P(0) + (T1 - P(0)) q(t) (A42) makes the time course depend only on the distance T1 - P(0). The text states that dq/dt generalizes g(t) of Appendix 1.

Appendix 3 (pp. 367-369, PDF 75-77). The PUP circuit. Equation (A44) adds a passive term Gp[M]+ to the PPC equation. Equation (A45) is the outflow-inflow match, with gain beta and inflow gain gamma. Equation (A46) is the adaptive gain z (learning rate delta, forgetting rate epsilon). Learning is gated by Gp. The match at convergence is gamma I = z P* (A49), with P* the outflow associated with the inflow I. After learning, M is approximately (z/beta)(P* - P) (A50), so P moves toward P*. The text names the Gp gate as a "pauser" cell attenuated by GO (Grossberg and Kuperstein 1986; Luschei and Fuchs 1972; Raybourn and Keller 1977). The last paragraph names the mechanism an Adaptive Vector Encoder, the same as the head-muscle interface of Grossberg and Kuperstein (1986).

## Architecture and mechanisms

- PUP circuit (Figure 13.26, p. 358, PDF 66): nodes are GO, GATE, PPC, DV, DV_P, and the INFLOW signal. The printed signs are GO inhibits GATE, GATE excites DV_P, PPC inhibits DV_P through a shunt-like half-circle, INFLOW excites DV_P, DV_P excites PPC through the passive movement update signal. The figure also shows the VITE match loop as PPC inhibiting DV and DV exciting PPC. The figure is a schematic.
- Pauser cell gate Gp (PDF 75, Appendix 3, p. 367): tonically active, attenuated by f(G(t)) during active movement.
- Outflow-inflow match stage M and adaptive gain z (PDF 75-76): the LTM trace z rescales outflow P to match inflow gamma I.
- Head-muscle interface (Grossberg and Kuperstein 1986), cited as the same formal mechanism (PDF 77).
- Opponent antagonist channel (PDF 67, p. 359): "the DV_p of the opponent muscle can decrease the PPC" is said in prose. No equations.

## Equations

Each row is one numbered equation. "Transcribed" is read from the page image at 200 dpi.

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (13.11) | PPC as a function of time, given any continuous G(t) | P(t) = P(0) + (T(0) - P(0)q(t)) | P, T, q(t) | 61 |
| (13.12) | Movement time with overshoot error E, for 4G0 > alpha | MT = (2/alpha) log((T(0)-P(0))/E) | MT, alpha, E | 62 |
| (A1) | DV population dynamics | dV/dt = alpha(-V + T - P) | V, T, P, alpha | 68 |
| (A2) | PPC integrates gated DV output | dP/dt = G[V]+ | P, G, V | 68 |
| (A3) | Initial DV | V(0) = 0 | V | 68 |
| (A4) | Initial DV slope | dV/dt(0) = alpha(T(0) - P(0)) > 0 | V, T, P | 68 |
| (A5) | PPC rate while V >= 0 | dP/dt = GV | P, G, V | 68 |
| (A6) | Second derivative of V | d2V/dt2 = alpha(-dV/dt - dP/dt) | V, P | 68 |
| (A7) | Second-order equation for V | d2V/dt2 + alpha dV/dt + alpha G V = 0 | V, G, alpha | 68 |
| (A8) | V as a function f(t) of distance | V(t) = (T(0) - P(0)) f(t) | f | 69 |
| (A9) | PPC rate as distance times g | dP/dt = (T(0) - P(0)) g(t), g = G f | g | 69 |
| (A10) | Integrated PPC | P(t) = P(0) + (T(0) - P(0)) integral_0^t g(v) dv | g | 69 |
| (A11) | g(t) for alpha > 4G | g = (alpha G / sqrt(alpha^2 - 4 alpha G)) e^{-(alpha/2) t} [e^{(t/2) sqrt(alpha^2 - 4 alpha G)} - e^{-(t/2) sqrt(alpha^2 - 4 alpha G)}] | g, alpha, G | 69 |
| (A12) | g integrates to 1 | integral_0^inf g(t) dt = 1 | g | 69 |
| (A13) | g(t) for alpha = 4G | g(t) = alpha G t e^{-(alpha/2) t} | g | 69 |
| (A14) | g(t) for alpha < 4G, 0 <= t <= 2 pi / sqrt(4 alpha G - alpha^2) | g = (2 alpha G / sqrt(4 alpha G - alpha^2)) e^{-(alpha/2) t} sin((sqrt(4 alpha G - alpha^2)/2) t) | g | 70 |
| (A15) | Movement time, alpha < 4G | MT = 2 pi / sqrt(4 alpha G - alpha^2) | MT | 70 |
| (A16) | PPC at the end of the movement | P(2 pi / sqrt(4 alpha G - alpha^2)) = P(0) + (T(0) - P(0))(1 + e^{-(alpha pi / sqrt(4 alpha G - alpha^2))}) | P | 70 |
| (A17) | Overshoot error | E = (T(0) - P(0)) e^{-(alpha pi / sqrt(4 alpha G - alpha^2))} | E | 70 |
| (A18) | Overshoot in terms of MT | E = (T(0) - P(0)) e^{-alpha MT / 2} | E, MT | 70 |
| (A19) | Fitts' law, one case | MT = (2/alpha) log((T(0) - P(0))/E) | MT, E | 71 |
| (A20) | Equilibrium with zero TPC | 0 = dV/dt = alpha(-V + 0 - P) | V, P | 71 |
| (A21) | Initial DV at equilibrium | V(0) = -P(0) < 0 | V, P | 71 |
| (A22) | PPC is fixed while V < 0 | dP/dt = G[V]+ = 0 | P, V | 71 |
| (A23) | DV after new TPC | dV/dt + alpha V = alpha(T(0) - P(0)) | V, alpha | 71 |
| (A24) | DV solution before t1 | V(t) = V(0) e^{-alpha t} + (T(0) - P(0))(1 - e^{-alpha t}) | V | 71 |
| (A25) | DV solution before t1, with V(0) = -P(0) | V(t) = -P(0) + T(0)(1 - e^{-alpha t}) | V | 71 |
| (A26) | Onset time t1 | t1 = (1/alpha) ln[1 - P(0)/T(0)]^{-1} | t1 | 72 |
| (A27) | DV at t1 | V(t1) = 0 | V | 72 |
| (A28) | DV slope at t1 | dV/dt(t1) = alpha(T(0) - P(0)) | V | 72 |
| (A29) | DV after t1, shifted by t1 | V(t) = (T(0) - P(0)) f(t - t1), t >= t1 | V, f | 72 |
| (A30) | PPC rate with staggered onset | dP/dt = 0 for 0 <= t < t1; G(T(0) - P(0)) f(t - t1) for t1 <= t | P, G | 72 |
| (A31) | Two-step TPC switch | T1 > T0 = P(0) | T0, T1 | 73 |
| (A32) | Shifted PPC | Q(t) = P(t) - T0 | Q, P | 73 |
| (A33) | Target step | T2 = T1 - T0 | T2 | 73 |
| (A34) | DV in shifted variables | dV/dt = alpha(-V + T2 - Q) | V, T2, Q | 73 |
| (A35) | PPC in shifted variables | dQ/dt = GV | Q, G, V | 73 |
| (A36) | Initial shifted PPC | Q(0) = 0 | Q | 73 |
| (A37) | Scaled DV | v(t) = V(t)/T2 | v, V, T2 | 73 |
| (A38) | Scaled PPC | q(t) = Q(t)/T2 | q, Q, T2 | 74 |
| (A39) | Scaled DV dynamics | dv/dt = alpha(-v + 1 - q) | v, q, alpha | 74 |
| (A40) | Scaled PPC dynamics | dq/dt = G v | q, G, v | 74 |
| (A41) | Initial scaled values | v(0) = q(0) = 0 | v, q | 74 |
| (A42) | Duration invariance | P(t) = P(0) + (T1 - P(0)) q(t) | P, T1, q | 74 |
| (A43) | Its derivative | dP/dt = (T1 - P(0)) dq/dt | P, q | 74 |
| (A44) | PPC with passive gate | dP/dt = G[V]+ + Gp[M]+ | P, G, V, Gp, M | 75 |
| (A45) | Outflow-inflow match | dM/dt = -beta M + gamma I - z P | M, beta, gamma, I, z, P | 75 |
| (A46) | Adaptive gain | dz/dt = delta Gp(-epsilon z + [M]+) | z, delta, Gp, epsilon, M | 75 |
| (A47) | Quasi-steady match | M approximately (1/beta)(gamma I - z P) | M, beta | 75 |
| (A48) | Condition for M > 0 | gamma I > z P | I, z, P | 76 |
| (A49) | Learned match | gamma I = z P* | P*, I, z | 76 |
| (A50) | Match after learning | M approximately (z/beta)(P* - P) | M, z, beta, P, P* | 76 |

Rows total 52: 2 from the body and 50 from the appendices. (A3) and (A4), which the earlier note grouped, are separate rows here.

The equation (13.11) on p. 353 is printed with the bracket P(0)q(t) inside, as the earlier note recorded. Equation (A42) on p. 366 writes (T1 - P(0)) q(t).

## Parameters

Values printed on these pages:

- Table 13.2 (p. 353, PDF 61): simulation with the Figure 13.18 parameters and alpha small enough for modest error. Distance T(0)-P(0) = 2, 4, 8, 16, 32, 64 units. MT = .39, .49, .59, .70, .80, .91. Error = .059, .057, .058, .059, .057, .059. The G0 values are not printed. Alpha is not printed numerically in this table.
- p. 355 (PDF 63), Section 13.29: one time unit = 10 msec. Targets of about 554 and 692 msec for the smaller and larger G0. Distance ratio 3:1 for 60 deg against 20 deg (the text says 60 is three times the 20-deg distance). Values of G0 and T(0)-P(0) themselves are not printed.
- Table 13.3 (p. 356, PDF 64): MT .554 (20 deg) and .692 (60 deg). Peak acceleration in deg/sec^2:
  - Bizzi et al. (1984) experimental data: 397, 1130.
  - Minimum-jerk model (simulation): 376, 722.
  - VITE model (simulation): 394, 854.
  - VITE+ model (simulation): 396, 1127.
- Appendix constants: no numerical values are printed anywhere in Appendices 1 to 3. The symbols alpha, G, beta, gamma, delta, epsilon and Gp are unquantified.

## Figures and tables

- Table 13.2, p. 353 (PDF 61): simulation, fixed-error doubling series (described above).
- Table 13.3, p. 356 (PDF 64): data and simulation comparison of peak acceleration.
- Figure 13.26, p. 358 (PDF 66): schematic of the PUP circuit.
- Pages 62, 63, 65, 67, 69 to 77 have no other figures or tables.

## Simulations

1. Table 13.2 (PDF 61). Protocol: distance doubled from 2 to 64 units with G0 reduced so that the error stays roughly constant. Reported: MT rising from .39 to .91, and errors of .057 to .059. Inputs are the Figure 13.18 parameters with a small alpha (value not printed).
2. Section 13.29 and Table 13.3 (PDF 63 and 64). Protocol: two G0 values chosen to give durations near 554 and 692 msec, with T(0)-P(0) fitted to peak acceleration under the 3:1 constraint. Reported: VITE peak accelerations of 394 and 854 deg/sec^2, VITE+ values of 396 and 1127, against data of 397 and 1130 and minimum-jerk of 376 and 722. The text says a perfect fit is obtained with the VITE+ variant, in which DV readout to the shunting stage is spread over an interval proportional to DV size. The fitted distances and G0 values are not printed.

The PUP circuit (Section 13.30) has equations but no simulation on these pages.

## Claims, predictions, limits

- Woodworth's law follows from duration invariance (Appendix 2). Fitts' law is proved for one case (Appendix 1, alpha < 4G with a step GO) and the authors say simulations show it more generally.
- Undershoot occurs if the GO signal ends early, or if small DV signals are lost in ambient noise, in parameter ranges where the PPC approaches the TPC without error (p. 354).
- Tables 13.1 and 13.2 errors are relative to a mathematical point of zero width. Physical-target errorless movements need a TPC at the near side of the target (p. 353).
- The authors argue that the initial impulse phase must itself carry the speed-accuracy trade-off (p. 354, citing Meyer, Smith and Wright 1982).
- The range effect of Georgopoulos (1986) (small movements overshoot, large undershoot) may come from several factors, including visually underestimated distances and GO amplitude choice (p. 355).
- The VITE model is said to be a better basis than the minimum-jerk model, because of velocity symmetry, target switching, and vector-cell representation (p. 356).
- The PUP inflow attenuation is a prediction: its amount should grow with GO size, and its form (sigmoid or otherwise) needs parametric study (p. 357).
- The learning account implies P approaches P* quickly after learning, so spurious learning is avoided during the onset of a passive movement (p. 368).
- Limits named by the authors: sequential TPC read-out, nonlinear muscle linearization and load adaptation are outside the model (p. 359).

## Relations

The paper names these works as building on or contrasted with its own:

- Grossberg and Kuperstein (1986), for the head-muscle interface (PDF 77), the sequential read-out and muscle linearization, and the saccadic pauser cells.
- Bullock and Grossberg (1988b), for load and velocity adaptation (PDF 67).
- Hogan (1984), minimum-jerk model, compared on peak acceleration (PDF 64).
- Bizzi et al. (1984), peak acceleration data (PDF 63 and 64).
- Gellman, Gibson and Houk (1985); Clark, Burgess, Chapin and Lipscomb (1985); Evarts and Fromm (1978) for inflow and passive-movement data (PDF 65).
- Georgopoulos (1986) for the range effect (PDF 61 and 62). Keele (1982), Schmidt (1982), Zelaznik, Hawkins and Kisselburgh (1983), Meyer, Smith and Wright (1982) for the speed-accuracy evidence (PDF 62).
- Carlton (1979) for two-part movements (PDF 63).
- Luschei and Fuchs (1972); Raybourn and Keller (1977) for pauser cells (PDF 75 and 76).
- Saltzman and Kelso (1983), for task dynamics invariants (PDF 64).

## Forward and backward references

- Symbols T, P, V, G and alpha are defined before these pages: (13.2) on PDF 44 and the GO onset on PDF 46, per the existing whole-document note. I did not check this against full_text.
- The PUP circuit is Section 13.30 (PDF 64 and 65), and is referred to in Appendix 1 (PDF 71) as the source of P(t) changes during passive movement.
- Appendix 1 refers to Section 13.26 for the synergy case and the staggered onset (PDF 72). Appendix 2 is cited on PDF 61 (Section 13.28) for duration invariance, and Section 13.22 is cited for duration invariance on PDF 63.
- The text on PDF 65 says the GO signal inhibits the outflow-inflow match "as in Figure 13.25". Figure 13.26 on PDF 66 is the PUP circuit, and the printed text refers to 13.25. The reference is printed as it appears.
- Later parts depend on from here: the PUP gate Gp (A44 to A46) and the quasi-steady match M (A47 to A50) carry the passive-movement account. The staggered onset (A26 to A30) is used in the synergy account of Section 13.26. The scaled variables (A37 to A43) give the duration invariance used for Sections 13.27 and 13.29.

## Page log

page_view: p. 353 (PDF 61) — Table 13.2 (distance 2 to 64; MT .39 to .91; errors .057 to .059); text on zero-width errors; Eq. (13.11) as printed with P(0)q(t) in the bracket.
page_view: p. 354 (PDF 62) — Eq. (13.12) for 4G0 > alpha; Woodworth/Fitts text; Keele, Schmidt, Meyer et al. citations; undershoot range text.
page_view: p. 355 (PDF 63) — Section 13.29 text: 20 and 60 deg, 10 msec per time unit, durations 554 and 692 msec, 3:1 distance constraint.
page_view: p. 356 (PDF 64) — Table 13.3 (MT .554, .692; Bizzi 397, 1130; minimum-jerk 376, 722; VITE 394, 854; VITE+ 396, 1127); Section 13.30 opening.
page_view: p. 357 (PDF 65) — Section 13.30: DV_p, PUP model, GO inhibits the match stage "as in Figure 13.25"; Evarts and Fromm.
page_view: p. 358 (PDF 66) — Figure 13.26 PUP schematic: GO inhibits GATE; GATE excites DV_P; PPC inhibits DV_P; INFLOW excites DV_P; DV_P gives the passive movement update to PPC.
page_view: p. 359 (PDF 67) — Section 13.30 end; 13.31 Concluding Remarks; opponent DV_p prose.
page_view: p. 360 (PDF 68) — Appendix 1 start: Eqs. (A1) to (A7) as printed.
page_view: p. 361 (PDF 69) — Eqs. (A8) to (A13) as printed; (A11) bell-shaped g.
page_view: p. 362 (PDF 70) — Eqs. (A14) to (A18) as printed.
page_view: p. 363 (PDF 71) — Eqs. (A19) to (A25) as printed.
page_view: p. 364 (PDF 72) — Eqs. (A26) to (A30) as printed; staggered onset text.
page_view: p. 365 (PDF 73) — Appendix 2 start; Eqs. (A3), (A31) to (A37) as printed.
page_view: p. 366 (PDF 74) — Eqs. (A38) to (A43) as printed; (A42) P(t) = P(0) + (T1 - P(0)) q(t).
page_view: p. 367 (PDF 75) — Appendix 3 start; Eqs. (A2), (A44) to (A47) as printed; (A45) dM/dt = -beta M + gamma I - zP; (A46) dz/dt = delta Gp(-epsilon z + [M]+).
page_view: p. 368 (PDF 76) — Eqs. (A48) to (A50) as printed; (A49) gamma I = z P*; (A50) M approximately (z/beta)(P* - P).
page_view: p. 369 (PDF 77) — end of Appendix 3 and chapter; HMI and Adaptive Vector Encoders; no equation or constant. No bibliography on this page.

Bibliography: none. The segment has no bibliography pages; the chapter ends on PDF 77.

## Segment check

Counted: 52 numbered equations on PDF 61 to 77 (13.11, 13.12, A1 to A50 as the body and appendix rows). Counted from the page images for pp. 61, 62, 68, 70, 71, 72, 75, 76, and from the text layer for pp. 69, 73, 74 (A8 to A13, A31 to A43, not viewed as images). Table 13.2 and Table 13.3 are the two tables; figure 13.26 is the one figure. Printed section headings: 13.29, 13.30, 13.31, Appendix 1, 2, 3, all present.

Added: nothing. Every counted equation has a row, and no table, figure or heading is missing.

Corrected: nothing. Checked against page images:
- Equations: (13.11), (13.12), A1 to A7, A14 to A18, A19 to A25, A26, A30, A44 to A47, A48 to A50 (about 33 rows, every term, sign and index as printed).
- Table 13.2: distances 2 to 64, MT .39 to .91, errors .057 to .059 as printed.
- Table 13.3: Bizzi 397 and 1130, minimum-jerk 376 and 722, VITE 394 and 854, VITE+ 396 and 1127, all as printed.

Not verified as images: rows A8 to A13, A31 to A43 (pp. 69, 73, 74), the Figure 13.26 description on p. 66, and the text descriptions on pp. 63, 65, 67, 77. These are in the note as written and were not changed.

Page log: lines for every page from p. 353 (PDF 61) to p. 369 (PDF 77) are present. None missing.
