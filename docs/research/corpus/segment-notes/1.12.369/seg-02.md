# Segment 2 of 3, tumbler 1.12.369: Grossberg and Schmajuk (1987), PDF pp. 17 to 32

## Scope

PDF pages 17 to 32 (printed pp. 211 to 226). Headings printed on these pages:

- Section 18, "Computer Simulations in Other Parameter Ranges: Responses to Stimulus Transients and Passive Extinction" (printed p. 216, PDF 22).
- "PART II" (printed p. 216, PDF 22).
- Section 19, "The Relationship Between Conditioned Inhibition and Blocking Paradigms" (printed p. 216, PDF 22). Its text runs on to PDF p. 32 and stops mid-sentence; the rest is on PDF p. 33, outside this segment.

Section 17 ("Computer Simulations With the READ I Circuit: No Passive Extinction") begins before this segment, as the full text shows at line 572. Its discussion of Figures 13 to 17 continues on PDF p. 17.

This part of the paper shows the READ I circuit's behaviour in simulation. The authors run primary excitation and inhibition, secondary excitation and inhibition, and partial reinforcement with one fixed parameter set (Figures 13 to 17). They then speed the habituation and accumulation rates (Figures 18 to 21), and lower the feedback coefficient so that passive extinction occurs (Figures 22 to 26). Part II starts on PDF p. 22. Section 19 sets up the contrast between blocking and conditioned inhibition, which later sections explain with the ART and attention additions.

## Content by section

Section 17 continued (PDF p. 17, printed p. 211). The off-channel LTM trace CS1-OFF is conditioned by the antagonistic rebound after the US leaves the on-channel. That rebound follows habituation of the transmitter gate y1. The authors compare the maximum sizes of CS1-ON (35.8) and CS1-OFF (55), which they call commensurate, and note that large off-traces covary with memory persistence during extinction. They call it "too soon" to make this a general property. They varied the feedback coefficient M from .01 to .07 and chose M = .05 for Figures 13 to 17. With that value the off-trace decays to about 70% of its maximum over CS-alone trials. The text says a READ circuit alone gives no partial-reward enhancement of the kind found in experiments (Boren 1961; Brogden 1939; Felton and Lyon 1966; Gibbon et al. 1980; Gibbs, Latham and Gormezano 1978; Gonzalez 1973, 1974; Perkins et al. 1975; Schwartz and Williams 1972; Wasserman 1974; Wasserman, Hunter, Gutowski and Bader 1975). The enhancement needs the expectation mechanisms of Part II. The text also explains why positive feedback is needed (Grossberg 1972b, 1975): the LTM traces must reach the gated dipole at a stage that is both before and after the habituative transmitter gates.

Figures 13 to 17 (PDF pp. 18 to 23). Each is a 16-trace plot described under Simulations below. The text reads them as follows. Figure 13 shows excitatory conditioning and extinction, with conditioned responses that grow over trials (Gormezano, Kehoe and Marshall 1983). Memory stays essentially perfect, and forgetting comes from counter-conditioning of CS1-OFF (Adams 1967; Grossberg 1972b). Figure 14 is backward primary inhibition. Figure 15 is secondary excitation, where CS1-ON grows to 37.7 and CS2-ON to 33.3 after ten trials each; the text says secondary conditioning builds less LTM than primary. Figure 16 is secondary inhibition, where CS2-OFF grows in the second ten trials to 52.3 against 42.4 for CS1-ON. Figure 17 is partial reinforcement. Its asymptote approaches the continuous-reward level because memory is essentially perfect during passive extinction trials. The text cites Rescorla and LoLordo (1965) and Siegel and Domjan (1971) for backward pairing giving inhibition, and Zimmer-Hart and Rescorla (1974) for inhibitors that do not extinguish on CS-alone trials. It also says extinction of CS1-ON leaves CS2-ON unchanged, in agreement with Rizley and Rescorla (1972) and Holland and Rescorla (1975).

Section 18 (PDF pp. 22 to 32, printed pp. 216 to 226). Speeding up the transmitter gates (Figures 18 to 21) keeps the qualitative properties. A faster habituation rate makes the overshoot fall more quickly, so transient responses to the CS and US are accentuated. Figures 22 to 26 set M = .01 with the Figure 20 rates. Passive extinction then occurs in every case, inhibitory conditioning is weaker than excitatory conditioning, and partial-reward learning is slower than continuous-reward learning. The authors say the emergent properties hold over "at least four- to fivefold" changes in key parameters. They also cite data on one stimulus's extinction changing another's (Leyland 1977; Lysle and Fowler 1985; Miller and Schachtman 1985; Rashotte, Griffin and Sisk 1977) and append Part II mechanisms to the READ circuit to analyze them.

Section 19 (PDF pp. 22 and 32, printed pp. 216 and 226). A CS1 paired with shock becomes a conditioned excitor (Lysle and Fowler 1985; Miller and Schachtman 1985). A CS2 presented with CS1 in a no-shock interval becomes a conditioned inhibitor, which elicits paradoxical properties of interest to experimenters. In blocking (Kamin 1968, 1969), CS1 is trained first, then CS1 and CS2 are presented together with shock. The key question is why CS2 does not become an excitor. Section 19 says the two paradigms differ mainly in what happens on CS1+CS2 presentations, and that the page ends before that comparison is finished.

## Architecture and mechanisms

The READ I circuit is the one given in the whole-document note (equations 4 to 17). On these pages the text uses only these parts. The two outputs are [x5]+ and [x6]+. The text names M as the feedback coefficient in Equations 31 and 32, which are not printed on these pages (PDF p. 17); the feedback term itself is not written out here. The LTM traces that learn the CS are the CS-to-channel traces CS1-ON and CS1-OFF (PDF p. 17). The z_k7 and z_k8 notation and the wiring of CS input to x7 and x8 are not printed on these pages. The positive feedback pathways from x7 to x1 and from x8 to x2 are the parameter that is made smaller in Figures 22 to 26 (PDF p. 22). Habituating transmitter gates y1 and y2 gate the on- and off-channels. Their habituation and recovery rates are B and C. The text says habituation of y1 causes the antagonistic rebound in the off-channel (PDF p. 17). These pages do not discuss blocking or overshadowing by the circuit alone. They say the simulations omit the attention and expectancy mechanisms of Part II (PDF p. 22).

## Equations

No numbered or displayed equations appear on PDF pp. 17 to 32. The text cites Equations 31 and 32 for the feedback coefficient M (PDF p. 17). The equation table has no rows for this segment.

## Parameters

Each value below is printed on these pages. Units are not given anywhere, so the values are dimensionless as printed.

| Symbol | Value | PDF page | Where it is used |
|---|---|---|---|
| A | 1 | 18 | Role not printed on these pages (value printed for Figures 13 to 26) |
| B | .005 (Figs 13 to 17); .010 (Figs 18, 19); .020 (Figs 20 to 26) | 18, 24, 26 | Transmitter habituation rate (PDF p. 22 wording); Equation 2 is not printed on these pages |
| C | .00125 (Figs 13 to 17); .0025 (Figs 18, 19); .005 (Figs 20 to 26) | 18, 24, 26 | Transmitter accumulation rate |
| D | 20 | 18 | Role not printed on these pages |
| E | 20 | 18 | Role not printed on these pages |
| F | 20 | 18 | Role not printed on these pages |
| G | .5 | 18 | Role not printed on these pages |
| H | .005 | 18 | Role not printed on these pages |
| K | .025 | 18 | Role not printed on these pages |
| L | 20 | 18 | Role not printed on these pages |
| M | .05 (Figs 13 to 21); .01 (Figs 22 to 26) | 17, 18, 28 | Feedback coefficient in Equations 31 and 32 |

The text gives M = .05 for Figures 13 to 17 and says M varied from .01 to .07 (PDF p. 17). The Figure 22 caption on PDF p. 28 gives M = .01. The text on PDF p. 17 gives the Figure 13 value of M as .05. The minimum of x1 and x2 is 10.0000 in every figure from 13 to 26. With A = 1 and no input, that minimum is consistent with a tonic input I = 10 at rest. I is not printed as a value, so I = 10 is an inference from the plots.

The text (PDF p. 22) says the rates in Figures 18 and 19 are twice those of Figures 13 to 17, and those in Figures 20 and 21 four times. That agrees with the printed B and C values.

Values not printed on these pages: J, S (the US input and STM normalization), the S_k magnitudes, the drive level in Figure 2 (not on these pages), the initial state, the integration method, the step size, and the time units.

## Figures and tables

- Figure 13 (PDF p. 18): primary excitation with extinction. Simulation, Figure 13 parameter set. CS1-ON max 35.8476.
- Figure 14 (PDF p. 19): primary inhibition by backward pairing, CS1 after US offset. Simulation. CS1-OFF max 55.0526.
- Figure 15 (PDF p. 20): secondary excitation. Simulation. CS1-ON 37.6792, CS2-ON 33.3175.
- Figure 16 (PDF p. 21): secondary inhibition. Simulation. CS1-ON 42.3896, CS2-OFF 52.3160.
- Figure 17 (PDF p. 23): partial reinforcement, 20 trials, CS1 alternated with US. Simulation. CS1-ON 37.5684.
- Figure 18 (PDF p. 24): secondary excitation at B = .010, C = .0025. Simulation. CS1-ON 27.7931, CS2-ON 24.3153.
- Figure 19 (PDF p. 25): secondary inhibition at the Figure 18 rates. Simulation. CS2-OFF 37.5487.
- Figure 20 (PDF p. 26): secondary excitation at B = .020, C = .005. Simulation. CS1-ON 19.5190, CS2-ON 17.2377.
- Figure 21 (PDF p. 27): secondary inhibition at the Figure 20 rates. Simulation. CS2-OFF 22.2048.
- Figure 22 (PDF p. 28): primary excitation and extinction, Figure 20 rates with M = .01. Simulation. CS1-ON 11.4859.
- Figure 23 (PDF p. 29): primary inhibition by backward pairing, Figure 22 set. Simulation. CS1-OFF 44.2047.
- Figure 24 (PDF p. 30): secondary excitation, Figure 22 set. Simulation. CS1-ON 11.4859, CS2-ON 7.3398.
- Figure 25 (PDF p. 31): secondary inhibition, Figure 22 set. Simulation. CS2-OFF 3.4226.
- Figure 26 (PDF p. 32): partial reinforcement, Figure 22 set, 10 trials. Simulation. CS1-ON 7.4800.

Each simulation figure stacks 16 traces on one time axis: X7, X8, X1, X2, Y1, Y2, X3, X4, X5, X6, (X5)+, (X6)+, CS1-ON, CS1-OFF, CS2-ON, CS2-OFF. Each trace has its maximum and minimum printed above it. The axes have no value scale, and the text says each curve is normalized to a fixed height (PDF p. 17), so the printed numbers are maxima and minima of the unnormalized traces as the text describes them. The figures are simulations, not data.

## Simulations

Protocols follow the captions and text.

- Figure 13: 10 trials with CS1 paired with the US, then 10 trials of CS1 alone. Excitatory primary conditioning and extinction. Reported: the traces above, with CS1-ON growing and staying near its maximum once extinction starts.
- Figure 14: 10 trials with CS1 after US offset, then 10 CS-alone trials. Reported: CS1-OFF grows to 55.0526 and then slowly decays.
- Figures 15, 18 and 20: 10 trials of CS1 with US, then 10 trials of CS1 with CS2 and no US. Secondary excitation. CS2-ON grows only in the second block.
- Figures 16, 19 and 21: the same protocol with CS2 after CS1 offset. Secondary inhibition. CS2-OFF grows only in the second block.
- Figure 17: 20 alternating CS-US and CS-alone trials. Partial reinforcement. Reported: CS1-ON grows nearly as far as in Figure 13.
- Figures 22 to 26: passive extinction parameter set. Figure 22 is primary excitation with CS-alone trials, Figure 23 is primary inhibition, Figures 24 and 25 are secondary excitation and inhibition, and Figure 26 is partial reinforcement in 10 trials. Reported: CS1-ON and CS2-ON both stay small. Inhibitory traces are weaker than excitatory ones, and partial-reward learning is slower.

The figures use fixed simulated parameters (PDF p. 17). Pages 17 to 32 do not say whether a data set was fitted.

## Claims, predictions, limits

Stated by the authors on these pages. The READ circuit gives conditioned responses that grow over trials, secondary conditioning that builds less LTM than primary, and a partial-reward asymptote near the continuous-reward level without passive extinction (Figure 17). The authors say the simulation properties are "supported by experimental data" and are consistent with data in which attention and expectation mechanisms do not limit the rate. The simulations omit those mechanisms. The properties hold across four- to fivefold parameter changes, and passive extinction appears in some parameter ranges and not others. In their simulations, large off-traces covaried with memory persistence; the authors say it is "too soon" to state this as a general property.

Limits stated: the simulations omit Part II's attention and expectancy mechanisms; the enhancement of partial reward needs Part II expectation mechanisms.

## Relations

Built on: Grossberg (1972b, 1975) for the READ circuit and the need for positive feedback, and Grossberg (1975, reprinted 1982c) for partial-reward enhancement. Adams (1967) and Grossberg (1972b) for the interference theory of forgetting. Kamin (1968, 1969) for the blocking paradigm.

Data cited for agreement: Gormezano, Kehoe and Marshall (1983) on CR growth; Rescorla and LoLordo (1965) and Siegel and Domjan (1971) on backward conditioning as inhibition; Zimmer-Hart and Rescorla (1974) on inhibitor nonextinction; Rizley and Rescorla (1972) and Holland and Rescorla (1975) on CS1-ON extinction leaving CS2-ON intact; Boren (1961) and the partial-reward list above.

Data on one stimulus's extinction changing another's, which the text analyzes in Part II after appending READ mechanisms: Leyland (1977), Lysle and Fowler (1985), Miller and Schachtman (1985), Rashotte, Griffin and Sisk (1977).

## Forward and backward references

M (the feedback coefficient) appears in Equations 31 and 32, which the text on PDF p. 17 cites. The whole-document note places them on PDF p. 11. The text extraction does not carry the labels (31) and (32), so I did not confirm them in full_text beyond that reference.

Figure 12 (the five trial schedules, cited on PDF p. 17) is on PDF p. 16, outside this segment.

Forward: Part II, Sections 20 to 33, adds the attention and expectancy mechanisms that these simulations omit. Section 20 starts on PDF p. 33 (full_text line 699). The blocking-versus-inhibition comparison that Section 19 begins is finished there, not on these pages.

## Page log

page_view: p. 17 (printed 211) — text: the off-channel LTM, the M setting (.01 to .07, M = .05 for Figs 13 to 17), the 70% decay, Figures 15 and 16 summarised, and the positive-feedback argument.
page_view: p. 18 (printed 212) — Figure 13 and its caption; parameter line A = 1, B = .005, C = .00125, D = E = F = 20, G = .5, H = .005, K = .025, L = 20, M = .05.
page_view: p. 19 (printed 213) — Figure 14, primary inhibition by backward pairing; CS1-OFF max 55.0526.
page_view: p. 20 (printed 214) — Figure 15, secondary excitation; CS1-ON 37.6792, CS2-ON 33.3175.
page_view: p. 21 (printed 215) — Figure 16, secondary inhibition; CS1-ON 42.3896, CS2-OFF 52.3160.
page_view: p. 22 (printed 216) — text: end of Section 17 (Figure 17 discussion, robustness claim), the Section 18 introduction (rates twice and four times), Figures 22 to 26 (M smaller, passive extinction), start of PART II and Section 19.
page_view: p. 23 (printed 217) — Figure 17, partial reinforcement, 20 trials; CS1-ON 37.5684.
page_view: p. 24 (printed 218) — Figure 18 and caption, B = .010, C = .0025; CS1-ON 27.7931, CS2-ON 24.3153.
page_view: p. 25 (printed 219) — Figure 19, secondary inhibition at Figure 18 rates; CS2-OFF 37.5487.
page_view: p. 26 (printed 220) — Figure 20 and caption, B = .020, C = .005; CS1-ON 19.5190, CS2-ON 17.2377.
page_view: p. 27 (printed 221) — Figure 21, secondary inhibition at Figure 20 rates; CS2-OFF 22.2048.
page_view: p. 28 (printed 222) — Figure 22 and caption, M = .01 on Figure 20 rates; CS1-ON 11.4859. The caption says "slow habituation".
page_view: p. 29 (printed 223) — Figure 23, primary inhibition; CS1-OFF 44.2047.
page_view: p. 30 (printed 224) — Figure 24, secondary excitation; CS1-ON 11.4859, CS2-ON 7.3398.
page_view: p. 31 (printed 225) — Figure 25, secondary inhibition; CS2-OFF 3.4226.
page_view: p. 32 (printed 226) — Figure 26, partial reinforcement in 10 trials; CS1-ON 7.4800; and the start of Section 19 text, continued on PDF p. 33.

Bibliography: none on PDF pp. 17 to 32. All 16 pages were viewed.

## Discrepancies in the printed text

Figures 22 to 26 are captioned "slow habituation", but their caption parameters cite the Figure 20 rates (B = .020, C = .005), which are the fast set. The printed parameters govern. Figure 26's caption gives 10 partial-reinforcement trials; the text gives 20 for the Figure 17 schedule and does not settle the Figure 26 count.

## Segment check

Counted: no numbered or displayed equations on PDF pp. 17 to 32 (text layer of all 16 pages; page images of 18, 21, 28, 30 and 32 show none). No parameter tables. Figures 13 to 26 (14 figures), all listed. Printed section headings: Section 17 continued, Section 18, PART II, Section 19, all listed. Page log has a line for each of pp. 17 to 32.

Added: nothing; no equation, table, figure or heading was missing.

Checked against page images: the Figure 13 parameter line (11 values, p. 18); the M = .01 caption (p. 28); CS1-ON on Figures 13, 22, 24, 26 (35.8476, 11.4859, 11.4859, 7.4800); CS1-ON and CS2-OFF on Figure 16 (42.3896, 52.3160); CS2-ON on Figure 24 (7.3398); the 16-trace layout on Figures 13, 16, 22, 24, 26; the Figure 22, 24 and 26 protocols and the Figure 22 "slow habituation" caption. All matched the note, except the corrections below. The B and C captions on Figures 18 and 20 (pp. 24, 26) were checked on the text layer only.

Equation rows: none exist on these pages, so the eight-row equation check had nothing to test.

Corrected (old to new):
- Architecture: "The feedback term is M times x7 or x8 (PDF p. 17)" to a statement that Equations 31 and 32 are not printed here and the feedback term is not written out. The product form was not on the page.
- Architecture: "the READ circuit does not produce blocking or overshadowing by itself. Those need the Part II attention mechanisms" to "These pages do not discuss blocking or overshadowing by the circuit alone." Nothing on pp. 17 to 32 makes that claim.
- Limits: "the READ circuit does not produce blocking or overshadowing alone" to "the simulations omit Part II's attention and expectancy mechanisms."
- Forward reference: "uses this section's result that the READ circuit alone does not produce blocking" to "adds the attention and expectancy mechanisms that these simulations omit." Same unsupported claim as above.

Not changed, but unverified on pp. 17 to 32: the role glosses for D to L in the Parameters table (for example "Gain of the gated on-activation", "Saturation point of normalized opponent stage") and the citations to Equations 2, 13, 14 and 15. The pages print the values, not these roles. The evolutionary-selection attribution and "necessary but not sufficient" are sourced to PDF p. 46 and to a page outside this segment; they are not on these pages.
