# Segment 2 of 3, PDF pp. 17 to 32: Grossberg, Hwang and Mingolla (2002), thalamocortical dynamics of the McCollough effect

## Scope

PDF pages 17 to 32, printed pages 17 to 32. No bibliography falls in this segment: p. 32 ends the Discussion text, and the references begin on p. 42 (per the whole-document note and the text layer).

Section headings as printed on these pages:

- 3.2 continues on p. 17 (the Figure 7 caption and the closing paragraph of the Standard Monocular Case).
- 3.3 Monocular Same Case, p. 17.
- 3.4 Monocular Opposite Case, p. 18.
- 3.5 Binocular and Monocular Opposite Case, p. 19.
- 3.6 Anomalous ME Case, p. 21.
- 3.7 Monocular Adaptation with White Field Occlusion, p. 25.
- 3.8 Like Color Case, p. 27.
- 3.9 Different Color Case, p. 27.
- 3.10 Isoluminant Adaptation Case, p. 28.
- 3.11 Binocular Rivalry Case, p. 29.
- 4 Discussion, p. 30, running to p. 32.

This part runs the model through the cases that follow the standard monocular case. Each case gives an adapting stimulus schedule (magenta or green gratings at 45 or 135 degrees, or uniform colour fields), three readouts (binocular test, right monocular test, left monocular test), and a comparison with McLoughlin (1995) data and with the McLoughlin model and FACADE. The Discussion argues that three learning sites explain why the effect does not transfer between the eyes under monocular adaptation, while partial and anomalous transfer does occur. It sets the model against McLoughlin (1995), Savoy (1984), and the fatigue, synaptic, error-correction and chromatic-aberration accounts.

## Content by section

3.2, end (p. 17). Figure 7 is a schematic of corticogeniculate learning for right-eye adaptation to a 45-degree magenta and black grating. The right monocular cell is strongly active, the binocular cell weakly, and the left monocular cell not at all. The right-LGN feedback pathway therefore learns most, the binocular feedback pathway less, and the left-LGN pathway not at all. The binocular test gives a weaker aftereffect than the right monocular test (p. 17).

3.3 Monocular Same Case (p. 17). Both eyes adapt to monocular gratings of opposite colour and orientation, alternated. Monocular test scores match the Standard Monocular Case, but the binocular test is larger. The text gives the reason: feedback to both LGNs learns here, so a binocular test draws colour signals from both eyes. Figure 8 (p. 18) plots this.

3.4 Monocular Opposite Case (p. 18). Each eye adapts to an opposite monocular grating. Each eye's feedback learns the habituated colour of that eye, so the monocular aftereffects are opposite and the binocular test is near zero. The text gives the 45-degree example: C1 teaches the right-LGN feedback magenta, and C3 teaches the left-LGN feedback green (p. 18). Figure 9 (p. 19).

3.5 Binocular and Monocular Opposite Case (pp. 19 to 21). This replicates Vidyasagar (1976) with six adapting stimuli (C1 to C6, Figure 10, p. 19). Binocular and monocular aftereffects are both small. The text gives two reasons: BCS cells learn both colours and their opposed learned effects cancel under opponent processing (p. 19); and binocular cells learn more from binocular colour while monocular cells learn more from monocular colour (p. 20). It then says the sign of the aftereffects depends on parameter values, and it states the constraints B_B > B_M and M_M > M_B (p. 20). The small mismatch in Figure 10 is put down to a parameter choice, in which monocular adaptation outweighs binocular adaptation (p. 20). Figure 11 (p. 21) doubles the binocular adaptation. The monocular aftereffect then reverses sign, and the authors read the sign reversal as strong evidence for opponent color processing and for monocular inputs activating binocular cells, and say binocular cells should act like OR gates (p. 21).

3.6 Anomalous ME Case (pp. 21 to 24). This replicates MacKay and MacKay (1973). The left eye sees alternating uniform magenta and green fields (C1 and C2). The right eye sees alternating achromatic gratings (pp. 21 to 22). The right monocular test gives an anomalous aftereffect, of the same hue as the adapting field, and the left gives a standard one. The text explains orientation transfer through the binocular BCS OR gate. The achromatic grating activates the binocular BCS cell weakly and the right monocular cell strongly, so the feedback to the left magenta LGN learns from the left eye's habituation (p. 22). The left test is weak for two reasons: recruitment of the left monocular BCS cell, whose feedback did not learn, and the smaller binocular activity under monocular stimulation (p. 22). Colour transfer runs through the binocular FCS stage (Stage V), with learning in Pathway 5 (monocular FCS to binocular FCS) and Pathway 4 (BCS to binocular FCS) (p. 23). Both pathways use the same learning law. The corticogeniculate weights weaken while the Pathway 4 weights strengthen. The authors attribute the difference to the ongoing learning and decay that each pathway is taken to undergo (p. 24). The simulations implement it simply: corticogeniculate learning runs to equilibrium in the weight-initialization phase, and binocular boundary learning is stopped at the 50th iteration of numerical integration (p. 24). Figure 13 (p. 23) is the schematic.

3.7 Monocular Adaptation with White Field Occlusion (pp. 25 to 27). McLoughlin (1995) occluded the unadapted eye with a white luminous field, following the suggestion of Lehmkuhle and Fox (1976). The left test is near zero, as in the standard case, because white gives equal and opposite habituation in the magenta and green LGN cells, and the equal feedback learning cancels (p. 25). Without further assumptions the model gives a small anomalous left aftereffect (p. 26). The authors speculate that this tendency may be an artifact (p. 26) and add two assumptions. The first: association between monocular and binocular FCS cells that code different colours is weak (p. 26). The second: achromatic channels adapt less than chromatic channels, implemented as a smaller transmitter inactivation rate for achromatic LGN cells (p. 26 to 27). The second is presented as a prediction. The authors cite Cohn and Lasley (1986) on rods and cones as compatible, and they say it has not been directly tested.

3.8 Like Color Case (p. 27). The left eye sees uniform colour fields. The right eye sees gratings of the same colours (C1 magenta, C2 green, Figure 15, p. 27). The left eye still gives a small aftereffect, which the authors attribute to interocular transfer of orientation at the binocular BCS (p. 27).

3.9 Different Color Case (pp. 27 to 28). The design of 3.8 with different colours in the two eyes (Figure 16, p. 28). The left monocular test is zero. The text says feedback from binocular boundary cells would give a small magenta aftereffect in the left eye. Bottom-up FCS learning cancels it, because monocular magenta and green cells become cross-associated with the opposite binocular colours (p. 28). The text says the two learning routes compete.

3.10 Isoluminant Adaptation Case (p. 28). This replicates Stromeyer and Dawson (1978). BCS cells are taken as inactive for isoluminant stimuli, a choice the text links to Savoy (1987). Feedback learning does not occur, and no aftereffect is produced (Figure 17, p. 29).

3.11 Binocular Rivalry Case (pp. 29 to 30). This replicates the different colour and orientation experiment of White et al. (1978). The two eyes see opposite orientation and colour pairs (C1: 135-degree green on the left, 45-degree magenta on the right; C2 reversed) (p. 29). Across C1 and C2 each eye sees each colour at each orientation, so feedback learns the standard correlations and standard aftereffects result (p. 29). The rivalry mechanism itself is not implemented. Binocular BCS activity is set to 75 percent of normal, and monocular BCS activity is left alone, following Sengpiel et al. (1995) (p. 30). Figure 18, p. 30.

4 Discussion (pp. 30 to 32). The Discussion restates the central claim: the ME emerges when learning that aligns boundary and surface representations interacts with habituative transmitter gates in chromatic opponent circuits (p. 30). It names three learning sites: (1) binocular BCS to monocular FCS, (2) monocular FCS to binocular FCS, and (3) binocular BCS to binocular FCS (p. 30). The corticogeniculate feedback pathway is the suggested site for (1), with the monocular FIDO in V2 thin stripes as an alternative (p. 31). Interocular claims: orientation transfers through binocular BCS, colour through binocular FCS, and partial information is needed for either (p. 31). The Discussion then sets out the fatigue accounts (McCollough 1965; Michael 1978; Jones and Holding 1975; MacKay and MacKay 1975), the synaptic accounts (McLoughlin 1995; Murch and Hirsch 1972; Savoy 1984), and four differences from McLoughlin (1995) (pp. 31 to 32). The text lists the functional accounts after that: error correction (Shute 1979; Dodwell and Humphrey 1990; Warren 1985; Bedford 1993, 1995, 1997) and chromatic aberration (Broerse et al. 1999; Held 1980; Hohmann and von der Malsburg 1978) (p. 32). Bedford's unit of learning is two patterns, where this model learns from single patterns (p. 32).

## Architecture and mechanisms

- Stage III, monocular FCS colour cells: achromatic (A), magenta (M) and green (G) cells per eye. The right achromatic cell "A" in Figure 13 is the one that is strongly driven in the anomalous case (p. 23, p. 24).
- Stage IV, BCS cells: a binocular cell (B) and monocular cells (R for the right eye). Binocular cells act as OR gates (pp. 21 to 23).
- Pathway 2, corticogeniculate feedback from BCS to monocular LGN: learning weakens the weights (pp. 22, 23, 24, 26).
- Pathway 4, binocular boundary, BCS to binocular FCS: learning strengthens the weights (pp. 23, 24).
- Pathway 5, cortical bottom-up FCS, monocular FCS to binocular FCS: learning associates achromatic monocular cells with chromatic binocular cells (pp. 23, 24, 26).
- Stage V, binocular FCS (A, M, G): monocular colour signals from the two eyes are combined here (p. 23).
- Opponent processing between magenta and green, citing Figure 2 Pathway 6 (p. 18).
- Transmitter habituation, with a smaller inactivation rate for achromatic than for chromatic LGN cells (pp. 26 to 27).
- Weak association between FCS cells that code different colours (p. 26).
- Binocular BCS activity reduced to 75 percent to stand in for rivalry (p. 30).
- BCS cells inactive for isoluminant stimuli (p. 28).
- Monocular FIDO, given as an alternative site for the Pathway 2 role in the V2 thin stripes (p. 31). The Discussion says the FIDO stage was simplified to Stage III in Figure 2 (p. 31).

## Equations

No numbered or displayed equation falls on pp. 17 to 32. The 33 numbered equations are in the Appendix, pp. 35 to 40, and the whole-document note covers them. The table for this segment has zero rows.

Equation references on these pages: p. 27 cites "Equation (13) in the Appendix" for the transmitter inactivation rate mu_1. Equation (13) is the transmitter habituation equation of the Appendix. Inline constraints on p. 20: B_B > B_M (binocular cells are more active under binocular than monocular stimulation) and M_M > M_B (monocular cells are more active under monocular stimulation). These are stated in words and symbols, not as numbered equations.

## Parameters

Values given on pp. 17 to 32:

- Binocular BCS activity under rivalry, 75 percent of normal (p. 30). Used in 3.11 only. Monocular BCS activity is unchanged.
- Binocular boundary learning stopped at the 50th iteration of numerical integration (p. 24). Used in the Pathway 4 learning of the weight-initialization phase, as opposed to the corticogeniculate weights, which learn to equilibrium.

Values that are stimulus settings, not model constants: grating orientations of 45 and 135 degrees (pp. 17, 18, 20, 23, 29, 30), and the 90-degree rotation in Bedford's argument (p. 32).

Qualitative only: the achromatic transmitter inactivation rate is smaller than the chromatic one (p. 27). Its numerical value is in the Appendix (whole-document note: mu_1 = 0.05 achromatic, 1.0 chromatic).

Count of constants with a value on these pages: 2.

## Figures and tables

- Figure 7, p. 17: schematic of corticogeniculate learning under right-eye adaptation to a 45-degree magenta and black grating. Schematic.
- Figure 8, p. 18: Monocular Same Case, stimuli C1 to C4, with R.S., M.B., FACADE and McLoughlin series. Simulation with data.
- Figure 9, p. 19: Monocular Opposite Case, stimuli C1 to C4, same series. Simulation with data.
- Figure 10, p. 19: Binocular and Monocular Opposite Case, stimuli C1 to C6, same series. Simulation with data.
- Figure 11, p. 21: as Figure 10, with binocular adaptation doubled. Simulation with data.
- Figure 12, p. 22: Anomalous ME Case, C1 (uniform magenta left, achromatic grating right) and C2 (uniform green left). FACADE only, with R.S. and M.B. data. Simulation with data.
- Figure 13, p. 23: schematic of the anomalous ME case, showing Stages III, IV and V and Pathways 2, 4 and 5. Schematic.
- Figure 14, p. 25: white field occlusion, C1 magenta and C2 green on the right eye. McLoughlin and FACADE. Simulation with data.
- Figure 15, p. 27: Like Color Case, C1 magenta in both eyes and C2 green in both eyes. Simulation with data.
- Figure 16, p. 28: Different Color Case, C1 green left and magenta right, C2 the reverse. Simulation with data.
- Figure 17, p. 29: Isoluminant Adaptation Case. Simulation with data.
- Figure 18, p. 30: Binocular Rivalry Case, C1 and C2 as described in 3.11. Simulation with data.

Totals on these pages: 12 figures, of which 2 are schematics (Figures 7 and 13) and 10 are simulations.

## Simulations

Protocol: the three-phase protocol (weight initialization, adaptation, test) is stated on p. 13, outside this segment. Each figure reports three readouts: Bino, Right Mono and Left Mono. The values below are read from the charts to about 5 units. They are not table values.

- Figure 8: FACADE about 85 in all three tests. Data about 90 to 95 binocular, about 88 to 122 right monocular, about 97 left monocular. McLoughlin about 85 binocular, about 100 in both monocular tests.
- Figure 9: binocular near 0 for data and models. Right monocular data about 88 to 100, FACADE about 85, McLoughlin about 90. Left monocular data about minus 85 to minus 88, FACADE about minus 85.
- Figure 10: binocular data about 20, FACADE about minus 3, McLoughlin about 16. Right monocular data about minus 28 to minus 40, FACADE and McLoughlin about minus 27 to minus 28. Left monocular data about minus 20, FACADE and McLoughlin about minus 27 to minus 28.
- Figure 11: binocular data about 60, FACADE about 50, McLoughlin about 68. Monocular data near 0 (about minus 5 to 3), FACADE about 12 and McLoughlin about 8 to 10 in both.
- Figure 12: binocular data about 0 to 3, FACADE about minus 25. Right monocular data about minus 33 (R.S.) and minus 47 (M.B.), FACADE about minus 37. Left monocular data about 8 to 12, FACADE about 8.
- Figure 14: binocular data about 32 to 50, FACADE about 46, McLoughlin about 43. Right monocular data about 100 to 115, FACADE about 85, McLoughlin about 97. Left monocular data about 0 to 3, FACADE about 0, McLoughlin about 4.
- Figure 15: binocular data about 48, FACADE about 70, McLoughlin about 58. Right monocular data about 68 to 70, FACADE about 97, McLoughlin about 105. Left monocular data about 8 to 18, FACADE about 10, McLoughlin about 11.
- Figure 16: binocular data about 35 to 50, FACADE about 47, McLoughlin about 27. Right monocular data about 90 to 115, FACADE about 87, McLoughlin about 88. Left monocular about 0 for all series.
- Figure 17: all series within about 10 of zero in the three tests; the R.S. error bar in Left Mono reaches about 20.
- Figure 18: binocular data about 52 (R.S.) and 86 (M.B.), FACADE about 37, McLoughlin about 57. Right monocular data about 80 and 103, FACADE about 70, McLoughlin about 78. Left monocular data about 78 and 100, FACADE about 70, McLoughlin about 78.

## Claims, predictions, limits

Claims stated in these pages: the interocular pattern of the ME follows from the three learning sites and the OR-gate binocular cells (pp. 22 to 24, 30 to 31). Orientation transfers through binocular BCS, and colour transfers through binocular FCS (p. 31). Under monocular adaptation the unadapted eye gets no learning, so no transfer occurs (p. 25, p. 31).

Predictions stated by the authors: achromatic channels adapt less than chromatic channels (pp. 26 to 27). Any early boundary-to-monocular-surface pathway could carry the same learning, so the corticogeniculate route is not required (p. 31).

Limits stated by the authors on these pages:

- The Binocular and Monocular Opposite fit depends on the parameter set (p. 20). The mismatch is attributed to parameter choice, and Figure 11 is offered as the evidence.
- The white-field case needs two added assumptions. The authors speculate that the small anomalous tendency may be an artifact (p. 26).
- The McLoughlin model cannot explain the anomalous ME because its colour system is monocular (p. 22), and the model is not simulated for that case (p. 22).
- The rivalry mechanism is not implemented. Binocular BCS activity is reduced instead (p. 30).
- Section 3.6 says (p. 22) that extra degrees of freedom needed to fuse monocular colour into a binocular percept make it harder to fit all cases with one parameter set (p. 22).

## Relations

Built on, as cited on these pages: Grossberg (1987) on FACADE rivalry (p. 29); Grossberg (1994, 1997) and Grossberg and McLoughlin (1997) on monocular FIDO and figure-ground (p. 30); McLoughlin (1995) as the source of the data and the comparison model (pp. 18 to 25, p. 32); Sengpiel et al. (1995) for suppression of binocular neurons in rivalry (p. 30).

Data cited: Vidyasagar (1976) (p. 19); MacKay and MacKay (1973) (pp. 21 to 22); White et al. (1978) (pp. 27 to 29); Lehmkuhle and Fox (1976) (p. 25); Stromeyer and Dawson (1978) (p. 28); Cohn and Lasley (1986) (p. 27).

Contrasted with, as printed: Savoy (1984) and McLoughlin (1995), for monocular colour systems and the orientation effect (pp. 31 to 32). Savoy (1987), cited as consistent with BCS inactivity for isoluminant stimuli (p. 28). McCollough (1965), Michael (1978), Jones and Holding (1975), MacKay and MacKay (1975) on fatigue (p. 31). Murch and Hirsch (1972) on synaptic change (p. 31). Shute (1979), Dodwell and Humphrey (1990), Warren (1985), Bedford (1993, 1995, 1997) on error correction and criterion shift (p. 32). Allan and Siegel (1997) discuss whether the Bedford model can fit aftereffects from a single pattern, which Stromeyer (1969) reports (p. 32). Broerse et al. (1999), Held (1980), Hohmann and von der Malsburg (1978), Hay et al. (1963), Harris (1980), Kohler (1962) on chromatic aberration (p. 32).

## Forward and backward references

Equation (13), the transmitter habituation equation, is defined in the Appendix. It is used here at p. 27 for mu_1. Equation (15), the BCS activity assignment, is referenced in Section 2.2 (p. 8, outside this segment) and is not used on these pages.

Figure 2 (p. 7) gives the Stage I to VI layout and Pathway 6, which is cited at p. 18. Figure 3 (p. 10) is cited at p. 23 for the learning schematic. Figure 6 (p. 16) is cited at p. 25 for the monocular case with no interocular transfer. Pathway 2 and Pathway 4 are defined in Section 2.2 (pp. 8 to 11). The three-phase protocol and the weight-initialization phase are in Section 3 (pp. 12 to 14), and the weight-initialization phase is used at p. 24.

Later parts: the Discussion continues on pp. 33 and 34, in segment 3, and it carries forward the interocular claims of 3.6 to 3.10 and the Stage labels of Figure 2. The claims of 4 depend on the Pathway 4 and Pathway 5 learning described at pp. 23 to 24.

## Page log

page_view: p. 17 — Figure 7 schematic (corticogeniculate learning, right eye, 45-degree grating); end of 3.2 and start of 3.3. No edits.
page_view: p. 18 — Figure 8 (Monocular Same Case, C1 to C4) and the start of 3.4 with the 45-degree example; FACADE about 85 in all three tests. No edits.
page_view: p. 19 — Figure 9 (Monocular Opposite Case) and Figure 10 (Binocular and Monocular Opposite, C1 to C6); start of 3.5. No edits.
page_view: p. 20 — Section 3.5 text: BCS learning of opposed colours, parameter dependence, constraints B_B > B_M and M_M > M_B. No edits.
page_view: p. 21 — Figure 11 (longer binocular adaptation) and the start of 3.6. No edits.
page_view: p. 22 — Figure 12 (Anomalous ME, FACADE only) and the OR-gate explanation of orientation transfer. No edits.
page_view: p. 23 — Figure 13 schematic (Stages III, IV, V, Pathways 2, 4, 5) and the colour-transfer account. No edits.
page_view: p. 24 — Section 3.6 text: same learning law, corticogeniculate weights to equilibrium, Pathway 4 stopped at the 50th iteration. No edits.
page_view: p. 25 — Figure 14 (white field occlusion) and the start of 3.7; Figure 6 cross-reference. No edits.
page_view: p. 26 — Section 3.7 text: the two assumptions, the artifact statement, weak association between different-colour cells. No edits.
page_view: p. 27 — Section 3.7 end (achromatic channels adapt less; Equation (13) cross-reference), Figure 15 (Like Color), and 3.9 start. No edits.
page_view: p. 28 — Figure 16 (Different Color Case) and the cancellation account; start of 3.10 with Savoy (1987). No edits.
page_view: p. 29 — Figure 17 (Isoluminant) and 3.11 start (Grossberg 1987 rivalry). No edits.
page_view: p. 30 — Figure 18 (Binocular Rivalry), the 75 percent BCS reduction, and the start of Section 4. No edits.
page_view: p. 31 — Discussion: three learning sites, monocular FIDO alternative, fatigue and synaptic accounts. No edits.
page_view: p. 32 — Discussion: McLoughlin's four differences, error-correction accounts, chromatic-aberration accounts. Ends the Discussion text on this page. No edits.

## Segment check

Counted: 0 numbered or displayed equations on pp. 17 to 32 (text layer and page images of pp. 20 and 27 agree). The two constraints on p. 20 (B_B > B_M, M_M > M_B) are inline in running text. Parameter tables: 0. Figures: 12 (Figures 7 to 18), matching the note. Printed section headings: 3.2 (end), 3.3 to 3.11, and 4, all present. Page log: a line for each of pp. 17 to 32, complete.

Added: nothing. No equation rows exist on these pages, so none were added.

Checked against page images (11 items): Equation (13) reference and mu_1 (p. 27); B_B > B_M and M_M > M_B (p. 20); the "50th" iteration of numerical integration (p. 24); the 75 percent binocular BCS reduction (p. 30); 135-degree green and 45-degree magenta for C1 (p. 29); Figure 12 (six readouts); Figure 15 (nine readouts, within a few units); Figure 17 (within about 10 of zero); Figure 18 (twelve readouts, within a few units). All agreed with the note.

Corrected: nothing. Pages 17, 19, 21, 23, 25, 26, 28, 31 and 32 were not rendered in this check; their figure values (Figures 8 to 11, 14 and 16) were not checked against the image.
