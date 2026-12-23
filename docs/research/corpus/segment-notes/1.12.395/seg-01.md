# 1.12.395 segment 1 of 4: PDF pages 1-20 (printed pages 1-19 plus title page)

Source: Dranias, Grossberg and Bullock, "Dopaminergic and Non-Dopaminergic Value Systems in Conditioning and Outcome-Specific Revaluation (MOTIVATOR)", Technical Report CAS/CNS TR-2007-020, submitted December 6, 2007. PDF page N is printed page N-1 for N = 2 to 20; PDF page 1 is the title page.

## Scope

PDF pages 1-20: title page, abstract, Introduction (1, 1.1, 1.2), and Results 2 through 2.3.1 up to the end of the satiety devaluation and food-specific satiety (FSS) setup. No bibliography falls in this segment; the reference list is later in the document. The segment introduces the MOTIVATOR model as a whole: its problem (choosing options that satisfy current needs), the brain regions and their connections, the cell types it simulates, the four mechanisms it adds to earlier CogEM and TELOS work, and the training order and first simulations.

## Section headings as printed

- Title page, p. 1 (PDF 1); Abstract, p. 1 (PDF 2)
- 1. Introduction, p. 2 (PDF 3)
- 1.1 Task Selection, p. 5 (PDF 6)
- 1.2 Neurobiological Basis of the Model, p. 6 (PDF 7)
- 2. Results, p. 12 (PDF 13)
- 2.1 Model Mechanisms and Processing Stages, p. 12 (PDF 13)
- 2.1.1 Calculation of Value, p. 13 (PDF 14)
- 2.1.2 Adaptive Timing Mechanisms, p. 16 (PDF 17)
- 2.1.3 Gated Dipole Opponent Drive Processing, p. 17 (PDF 18)
- 2.1.4 Recurrent Dipoles and Rebounds to CS Offsets, p. 18 (PDF 19)
- 2.1.5 Parallel cortical incentive processing channels for US and CS, p. 18 (PDF 19)
- 2.2 Model Parameters and Task Protocols, p. 19 (PDF 20)
- 2.2.1 System Inputs, Outputs, and Equations, p. 19 (PDF 20)
- 2.3 Simulations; 2.3.1 US Learning Task (with Satiety Devaluation of US Task and Food Specific Satiety US Task), p. 19 (PDF 20)

Section 2.3.1 is cut off at the end of this segment (its FSS paragraph ends on PDF 20). Section 2.3.1's CS task and SVD task are in later segments.

## Content by section

Abstract (p. 1). Summarises the model: MOTIVATOR couples higher-order sensory cortex (ITA, RHIN) to an evaluative neuraxis of hypothalamus (LH), amygdala (AMYG) and orbitofrontal cortex (ORB, MORB). Given a CS, AMYG and LH compute the expected current value of the outcome, constrained by deprivation or satiation. Basal ganglia detect errors in CS-specific reward value and timing, with PPTN excitation and timed striosomal inhibition controlling dopamine bursts and dips in SNc/VTA. Simulated tasks: food-specific satiety, Pavlovian conditioning, reinforcer devaluation, simultaneous visual discrimination. Simulations reproduce cell discharge, saccadic reaction time and CS-dependent systolic blood pressure changes.

Introduction (p. 2). Frames the question: how an animal quickly estimates the value of cues against its current needs, why strong needs are ignored when no outcome is available, and why attractive options are ignored after their need is satisfied. Defines the target phenomena: outcome-specific conditioning, automatic revaluation of conditioned stimuli after food-specific satiety, and motivational effects on decision, reaction time, response vigour and blood pressure. Revaluation is cited to Dickinson and Balleine (2001), Corbit and Balleine (2003, 2005), Hall (2001) and Balleine et al. (1995). Argues that first- and second-order conditioned stimuli revalue automatically and outcome-specifically, while higher-order responses need further training in the new state. The abbreviation list is printed as a footnote on this page.

Introduction, p. 3 (PDF 4). Figure 1 is the model overview. It groups the circuit into four regions: object categories (ITA, RHIN), value categories (AMYG, LH), object-value categories (ORB, MORB), and the reward expectation filter (VS, VP, striosomes, PPTN, SNc/VTA). On p. 4 the text says the MOTIVATOR model is a unification and extension of the Cognitive-Emotional-Motor (CogEM) model (Grossberg 1971 to 2000) and the TELOS model (Brown, Bullock and Grossberg 1999, 2004). Preliminary results were reported in Dranias, Bullock and Grossberg (2006, 2007a, 2007b).

Introduction, p. 4 (PDF 5). Describes the signal flow. Visual inputs activate view-invariant ITA representations. Taste inputs reach RHIN and gustatory-responsive LH cells (LH_gus). LH_in cells report homeostatic state (fat, salt, amino acid, sugar). LH_out projects to AMYG, which computes the net subjective outcome of a consummatory act. AMYG relays expected value to ORB (from ITA) and MORB (from RHIN). Basal ganglia: VS striosomes (SD) inhibit SNc/VTA with timed signals; PPTN/LDT excites SNc/VTA on CS or US delivery. Dopamine burst on unexpected reward, dip on omitted expected reward.

Introduction, p. 5 (PDF 6). Task selection. Three tasks are simulated: a free reward (US) task after Nakamura and Ono (1986), a CS-US task after Ono et al. (1986a), and a simultaneous visual discrimination (SVD) task with dual associative learning (CS1-US1, CS2-US2). Variants cover food-specific satiety, devaluation, extinction and reversal. The US task has three simulations: AMYG learning of US-specific representations, devaluation and satiety curves, and specificity of satiation. The SVD task is said to show dopamine-dependent conditioned reversals compared with reversals driven by changed needs.

Section 1.2, pp. 6-7 (PDF 7-8). Reviews lesion evidence for each region in the US, CS and SVD tasks: PIT (SVD; Voytko 1986), RHIN (US and SVD; Parker and Gaffan 1998; Buffalo et al. 1999), insula (US; Dunn and Everitt 1988), ITA (SVD), temporal lobe (US, SVD; Barefoot et al. 2000), AMYG (US, CS, FSS; Gaffan 1994; Kantak et al. 2001; Cardinal et al. 2002; Murray et al. 1996; Malkova et al. 1997), LH (US; Nakamura et al. 1987; Bernardis and Bellinger 1996; Touzani and Sclafani 2002), OFC (US, SVD, FSS; Baylis and Gaffan 1991; Easton and Gaffan 2000; Baxter et al. 2000; Cardinal et al. 2002), and ventral striatum (CS; Cardinal et al. 2002; Schoenbaum et al. 2003). Figure 2a marks these lesion findings on a schematic of the model's feedforward connections. Figure 2b gives monkey latencies of visual responses by region (V2, V4/PIT, ITA, RHIN, AMYG, ORB, MORB, LH); bar extents in the figure are read as roughly 40 to 420 ms across regions (the V2 bar starts near 40 ms, the ORB bar ends near 420 ms), a rough reading from the chart and not a tabulated value.

Table 1, pp. 7-9 (PDF 8-9). Anatomical connections with monkey and rat references. The rows are PIT to ITa; ITa to ORB; ORB to ITa; ORB to FEF; ITa to RHIN; GUS to RHIN; MORB to RHIN; RHIN to BL AMYG; ITa to BL AMYG; BL AMYG to MORB; BL AMYG to ORB; ORB to VS, SD; BL AMYG to VS; GUS to LH; BL AMYG to LH; LH to BL AMYG; VS to VP / VP to PPTN; VS to VTA / VP to VTA; LH to PPTN; PPTN to VTA. Rows with no rat entry are marked with a dash (ORB to ITa; ORB to FEF). The table caption text is placed after the table on p. 8 and reads "Model inputs and outputs". Two model outputs are named: a hypothalamic signal for CS-induced systolic blood pressure and an orbitofrontal signal for saccadic reaction time.

Figure 3, p. 8 (PDF 9). Panel a compares recorded blood pressure (Nakamura et al. 1992, reprinted) with simulated blood pressure, from a 120 mmHg baseline, rising after 1 s and again near 3 s, to a peak near 137 mmHg at about 4 to 5 s; the trace runs past 6 s. Panel b compares observed saccadic reaction time (Roesch and Olson 2003) for big and small rewards, about 250 and 225 ms scale, with a simulated FEF activity trace. The simulated trace labels read large reward 330 ms, small reward 390 ms and no reward 445 ms. The text says large rewards correspond to high hunger drive and small rewards to low hunger drive in the simulation.

Modelled cell types, pp. 9-10 (PDF 10-11). Eleven cell types are simulated. Figure 4 compares ITA (SVD task, after Jagadeesh et al. 2001), ORB (CS task, after Yonemori et al. 2000) and MORB (free reward task, after Tremblay and Schultz 2000a) cells with simulated responses. Figure 5 compares AMYG (CS task, after Muramoto et al. 1993), LH output (after Ono et al. 1986a, Nakamura and Ono 1986) and LH gustatory cells (after Torii et al. 1998). Figure 6 (p. 12, PDF 13) gives Brown et al. (1999) basal ganglia data and simulations for PPTN, ventral striatum, striosome, and two dopamine recordings. Two further cell types are added beyond the 11 (RHIN and LH_in), with the reason given: RHIN from Parker and Gaffan (1998) lesion data, LH_in by computational separation from LH_gus. Section 4 is said to hold the cell dynamics.

Results, 2.1 and p. 12 (PDF 13). Lists seven mechanisms the model resolves in succession: US value, CS value, automatic and outcome-specific revaluation, preferential ordering of several cues, detection of reward and omission, opponent processing, and separate pathways for visual cues and for consummatory value.

2.1.1 Calculation of Value, pp. 13-15 (PDF 14-16). Figure 7 is a stepwise schematic in four panels: (a) drive-weighted sum of taste inputs, computed by taste-drive cells in LH and summed in US-value cells in AMYG; (b) a CS becomes a conditioned reinforcer by learning to excite the AMYG US-value cell; (c) adaptive top-down pathways from AMYG to LH taste-drive cells, multiplied by drive; (d) incentive object-value cells that compete and feed modulatory signals back to CS sensory stages. The text claims the top-down loop gives a sigmoid nonlinearity consistent with Prospect Theory and diminishing returns (Kahneman and Tversky 1979; Grossberg and Gutowski 1987). Figure 8 (p. 15, PDF 16) is the full circuit diagram with equation variables: ORB and MORB object-value cells, bl AMYG (A, W^HA), LH out (H^O), LH gus (H^G), LH in (H^I), VS-VP, PPTN/LDT, SN/VTA, the SD and Z/B/G/Y dopamine-related cells, drive inputs M_si, and non-specific arousal alpha_1. Equation references in the figure legend point to Sections 4 and the equation numbers listed in the text.

2.1.2 Adaptive Timing Mechanisms, pp. 16-17 (PDF 17-18). The model uses adaptive timing (Grossberg 1982; Grossberg and Schmajuk 1989; Grossberg and Merrill 1992; Brown et al. 2004) and cites Cohen et al. (2007) on exploitation versus exploration. Brown et al. (1999) model: an unexpected US or CS produces a DA burst; an omitted expected US produces a DA dip. The burst speeds cue-reward learning (VS, ITA, ORB, AMYG) and cue-response learning (dorsal striatum); the dip speeds extinction. Figure 9 (pp. 16-17, PDF 17-18) shows LH opposite cells: panels a and c from Ono et al. (1986a) and Nakamura and Ono (1986), panels b and d simulated LH_out appetitive and aversive cells across extinction trials 0 to 11. The adaptive-timing circuit (text p. 17) is: VS striosomal delay cells (SD) give a CS-cued, timed inhibition of SNc/VTA; PPTN relays CS and US excitation; dopamine bursts on unexpected reward and dips on omitted expected reward.

2.1.3 Gated Dipole Opponent Drive Processing, pp. 17-18 (PDF 18-19). Gated dipole model embedded in LH (Fig. 8; equations 15-17 and 34). Five constraints: separate ON and OFF channels; input cells summing phasic and tonic inputs; slowly habituating transmitter gates that multiply the phasic-tonic signal; second-stage cells that excite their own channel and inhibit the opposite channel; and an opponent output stage. Rebounds arise from the gap between slow transmitter habituation and fast input changes. The text assumes a DA dip produces a fast arousal increment that rebounds the OFF channel. Cites Amsel (1968), Denny (1970), Solomon (1980) and Dickinson and Balleine (2001).

2.1.4 Recurrent Dipoles and Rebounds to CS Offsets, p. 18 (PDF 19). The LH dipoles are recurrent; recurrence lets habituating transmitter levels adapt to CS-related input and so produces rebounds at CS offset. Without recurrence the dipole rebounds only at arousal increases or US offsets. Cites Grossberg and Schmajuk (1987) for maintained baseline and secondary inhibitory conditioning. Equations 15 and 17 are cited.

2.1.5 Parallel cortical incentive processing channels for US and CS, p. 18 (PDF 19). The visual CS stream (ITA to ORB to AMYG) and the gustatory US stream (RHIN to MORB to AMYG) are separate. Electrophysiology (Tremblay and Schultz 2000b) and RHIN lesions (Parker and Gaffan 1998) motivate the split. Each stream gives feedback that speeds learning of active representations and blocks competitors. Equations cited: 10-12, 36, 38 (CS) and 12, 18, 19, 39, 41 (US).

2.2 Model Parameters and Task Protocols, p. 19 (PDF 20). The training order follows the SVD-FSS regime of Murray and colleagues (Baxter et al. 2000): US task first, then CS task, then SVD, so AMYG forms US-specific representations first. Four inputs can be varied per trial: phasic CS, phasic US, drive and arousal. Outputs are an LH output for blood pressure and an ORB object-value output for saccade reaction time (equations 44 to 46). Saccades are instrumental in the SVD task and not needed for reward in the CS task. Equation classes: short-term memory (equations 1 to 4), medium-term memory (equation 5), long-term memory (equations 6 to 9). Parameters and initial values are said to be in Section 4.

2.2.1 System Inputs, Outputs, and Equations. Covered in the paragraph above on p. 19.

2.3 Simulations; 2.3.1 US Learning Task, p. 19 (PDF 20). The US task follows Ono et al. (1986a), Fig. 10a (figure on a later page). It trains recognition of drive and GUS representations of two foods, US1 and US2. Satiety devaluation: after full training, US1 GUS and hunger inputs are reduced over 20 trials, with LTM fixed, so that only habituation and satiety act. The opponent hunger input starts at 4 and satiety at 0 and both end at 2; the first trial has no GUS habituation. The text says this shows continuous change in US value. Food-specific satiety: US1 GUS habituation is set to 0.4 and US1 drive is satiated from 4 to 2; the response to US1 is devalued and the response to US2 is spared.

## Architecture and mechanisms

- Object categories: ITA (view-invariant visual categories, p. 4), RHIN (gustatory-visual coding of food, p. 4).
- Value categories: LH_in (drive input, homeostatic state, p. 4), LH_gus (gustatory-receptive, p. 4), LH_out (output to AMYG and blood pressure, p. 4), basolateral AMYG (US-value and CS-US learning, pp. 4, 13-14).
- Object-value categories: ORB (lateral, CS incentive value, p. 4, Fig. 8; the saccade reaction time output is named on pp. 8 and 19), MORB (medial, US incentive value, p. 4).
- Reward expectation filter: VS and VP, striosomal delay cells SD (adaptively timed inhibition, pp. 5, 17), PPTN/LDT (CS and US excitation, p. 5), SNc/VTA (dopamine burst and dip, p. 5).
- Mechanisms: taste-drive multiplication (LH), US-value summation (AMYG), top-down AMYG to LH pathway (p. 14), competitive object-value cells with modulatory feedback (p. 14), adaptive timing (p. 16), gated dipole opponent processing (p. 17), recurrence for CS-offset rebound (p. 18), segregated CS and US streams (p. 18).
- Dopamine effect on plasticity: cortical and striatal learning modulated by dopamine; AMYG to LH_out learning not (p. 5).

## Equations

No numbered or displayed equation is printed on PDF pages 1-20. Equations are cited by number only (equations 1 to 46 in the body text, pp. 13, 14, 16, 17, 18, 19). The equation table has no rows for this segment. The numbered equations are in later segments, so the table is left empty here.

## Parameters

- Satiety devaluation, opponent hunger input initial value 4, satiety input initial value 0, both end at 2 after 20 trials; LTM fixed (p. 19).
- FSS, US1-specific taste (GUS) habituation set to 0.4 (p. 19).
- FSS, US1-specific drive satiated from 4 to 2 (p. 19).
- Simulated devaluation sequence length: 20 trials (p. 19).
- Simulated extinction trials in Fig. 9b and 9d: trial 0 and trials 1 to 11 (p. 16 to 17, figure caption).
- Simulated reaction-time traces in Fig. 3b: large reward 330 ms, small reward 390 ms, no reward 445 ms (figure labels, p. 8).
- Simulated blood pressure in Fig. 3a: baseline about 120 mmHg, peak about 137 mmHg (figure axis, p. 8, read from the chart).
- Number of simulated cell types: 11 named, plus 2 added (RHIN and LH_in) (pp. 9-10).
- Number of model inputs: 4 (phasic CS, phasic US, drive, arousal) (p. 19).
- Number of mechanisms resolved in succession: 7 (p. 12).
- No constant of the circuit's differential equations is given a value on these pages. Parameter tables are in Section 4, outside this segment.

## Figures and tables

- Fig. 1, p. 3 (PDF 4): schematic of the four model regions and their connections. Schematic.
- Table 1, p. 7-8 (PDF 8-9): anatomical connections and references. Table, from literature.
- Fig. 2a, p. 6 (PDF 7): feedforward connections with lesion evidence marked by X and task labels. Schematic summarising lesion data.
- Fig. 2b, p. 6 (PDF 7): monkey visual response latencies by region. Data, from literature.
- Fig. 3, p. 8 (PDF 9): blood pressure (a) and saccadic reaction time (b), data versus simulation. Data and simulation.
- Fig. 4, pp. 9-10 (PDF 10-11): ITA, ORB, MORB cell data versus simulation. Data and simulation.
- Fig. 5, p. 11 (PDF 12): AMYG, LH output and LH gustatory cells, data versus simulation. Data and simulation.
- Fig. 6, p. 12 (PDF 13): basal ganglia cell types, data (Brown et al. 1999) versus simulation. Data and simulation.
- Fig. 7, p. 13 (PDF 14): stepwise circuit, panels a to d. Schematic.
- Fig. 8, p. 15 (PDF 16): full model circuit with equation variables. Schematic.
- Fig. 9, p. 16 (PDF 17): LH opposite cells, data (a, c) versus simulated LH_out cells across extinction (b, d). Data and simulation.

## Simulations

- US learning task (p. 19, PDF 20), protocol after Ono et al. (1986a). Inputs: drive and GUS representations of US1 and US2. Reported: AMYG learns US-specific representations and neural cell types match data (p. 5 summary). Full result is in the section that follows, outside this segment.
- Satiety devaluation of US task (p. 19). Inputs: US1 GUS and hunger decreased over 20 trials, LTM fixed; hunger starts 4 and satiety 0, both end at 2. Reported: continuous change in US value.
- Food-specific satiety US task (p. 19). Inputs: US1 taste habituation to 0.4 and US1 drive satiated from 4 to 2. Reported: US1 response devalued, US2 response spared.
- Blood pressure and saccade simulations (Fig. 3, p. 8). Inputs: LH drive signals for blood pressure, drive level (large reward high hunger, small reward low hunger) for reaction time. Reported: simulated BP rise after CS and US, and reaction times ordered large, small, none.
- Cell-type simulations (Figs. 4 to 6, pp. 9-12): Figs. 4 and 5 use the SVD, CS and free-reward task protocols named in Section 1.1 (Fig. 4: SVD for ITA, CS for ORB, free reward for MORB; Fig. 5: CS task). Fig. 6 (Brown et al. 1999 basal ganglia cells) names no task protocol on these pages. Reported: qualitative match to recorded discharge profiles.
- Extinction simulation of LH_out cells (Fig. 9b, 9d, p. 16-17). Protocol: rewarded CS task at trial 0, then extinction trials 1 to 11. Reported: appetitive cells transiently suppressed at omission, aversive cells transiently excited.

The text does not give quantitative fits of the simulations to the data on these pages; agreement is described qualitatively.

## Claims, predictions, limits

- The model "reproduces" discharge dynamics of known cell types, including saccadic reaction times and CS-dependent systolic blood pressure (abstract, p. 1, and p. 5).
- Learning in cortical and striatal regions is strongly modulated by dopamine, but learning between AMYG and LH_out is not (p. 5).
- Dopamine dips speed extinction; bursts speed cue-reward learning (p. 5, p. 16).
- Nonlinearity of value from the top-down loop is consistent with Prospect Theory (p. 14). The authors state the consistency; the paper gives no test here.
- The authors say the model "unifies and further develops" CogEM and TELOS (p. 4).
- Limit stated on p. 18: without recurrence, the dipole cannot rebound to CS offset.
- Limit stated on p. 17 and p. 18: the model assumes a DA dip produces a fast arousal increment that drives the OFF channel; this is an assumption of the model, not an observed fact.
- The authors name the model a real-time dynamical system simulated in Matlab (p. 4).

## Relations

- Builds on: CogEM (Grossberg 1971, 1972a, 1972b, 1975, 1984, 2000a, 2000b; Grossberg and Gutowski 1987; Grossberg and Levine 1987; Grossberg, Levine and Schmajuk 1987; Grossberg and Merrill 1992; Grossberg and Schmajuk 1987), p. 4.
- Builds on: TELOS (Brown, Bullock and Grossberg 1999, 2004), p. 4.
- Builds on: Brown et al. (1999) basal ganglia model for the adaptive-timing and dopamine circuit (p. 16, p. 10).
- Builds on: Grossberg (1972a, 1972b, 1975, 2000a) and Solomon (1980) for gated dipoles (p. 17).
- Builds on: Grossberg and Merrill (1992) for adaptive timing (p. 14, p. 16).
- Combines: the two reward-omission mechanisms of Papini (2003), an allocentric mechanism and an egocentric mechanism, which the model implements as adaptive timing and gated dipoles (p. 14).
- Contrasts with: the law-of-effect account of CS value (p. 2). The text cites Corbit and Balleine (2003, 2005) and Hall (2001) for automatic outcome-specific revaluation, which it sets against that account.
- Related experiments cited as motivation: Dickinson and Balleine (2001), Balleine et al. (1995), Hall (2001), Corbit and Balleine (2003, 2005), p. 2. Also Berridge (2001) and Berridge and Robinson (1998) on evaluative tasks, p. 3.
- Replaces or extends: the segment does not state that the model replaces any earlier model.

## Forward and backward references

- Equation numbers 1 to 46 are cited in this segment for STM (1-4), MTM (5), LTM (6-9), the value and incentive equations (10-19), the dipole and adaptive-timing equations (15-17, 20-33, 34), and output equations (44-46). None of these is printed here; the full set is in Section 4 (text, p. 19 and Section 4 references). Section 4 is outside this segment.
- Section 4.2 is cited for inputs, Section 4.4.2 for gustatory chemistry, Section 4.4.3 for drives, Section 4.4.4 for SNc/VTA arousal. Section 5 is also cited on p. 18.
- Fig. 10a and the CS and SVD task simulations are referred to on p. 19 and are in later pages.
- Later parts are said to depend on this segment for: the training order (US, then CS, then SVD), the US-specific AMYG representation, and the four mechanisms listed on p. 12.
- Symbols used here and defined in Section 4 or later: W^HA, W^AH, W^GH, W^AM, W^RA, W^OV, A_ri, H^I, H^G, H^O, Y_si, V_ri, P_i, S, B_jg, G_jg, Y_jg, M_si, alpha_1. These appear in Fig. 8 (p. 15) with defined labels but no formula on these pages.

## Bibliography

No bibliography page falls in this segment. Table 1 (pp. 7-9) is literature data and the reference list is outside this segment.

## Page log

page_view: p. 1 (PDF 1) — title page, authors, technical report number, date, correspondence address
page_view: p. 1 (PDF 2) — abstract, section label, keywords
page_view: p. 2 (PDF 3) — Introduction opening paragraphs, abbreviations footnote
page_view: p. 3 (PDF 4) — Figure 1 overview of MOTIVATOR regions, and the start of the description
page_view: p. 4 (PDF 5) — signal flow through the model, CogEM and TELOS lineage
page_view: p. 5 (PDF 6) — task selection (US, CS, SVD) and their variants
page_view: p. 6 (PDF 7) — Figure 2a lesion schematic, Figure 2b latencies, Section 1.2 start
page_view: p. 7 (PDF 8) — lesion evidence finish, Table 1 anatomical connections (part)
page_view: p. 8 (PDF 9) — Table 1 remainder, Table 1 caption, Figure 3 blood pressure and saccade reaction time
page_view: p. 9 (PDF 10) — Figure 3 caption end, Figure 4 ITA/ORB/MORB data and simulation
page_view: p. 10 (PDF 11) — Figure 4 caption, LH cell types and opposite cells, RHIN and LH_in
page_view: p. 11 (PDF 12) — Figure 5 AMYG, LH output and LH gustatory data and simulation
page_view: p. 12 (PDF 13) — Figure 6 basal ganglia data and simulation, start of Section 2 Results
page_view: p. 13 (PDF 14) — Figure 7 stepwise circuit, Section 2.1.1 start
page_view: p. 14 (PDF 15) — Section 2.1.1 continued: top-down pathways, Figure 7d, reward-omission opening
page_view: p. 15 (PDF 16) — Figure 8 full circuit with equation variables and legend
page_view: p. 16 (PDF 17) — Section 2.1.2 adaptive timing, Figure 9 caption start
page_view: p. 17 (PDF 18) — Figure 9 caption end; Section 2.1.3 gated dipole start
page_view: p. 18 (PDF 19) — Section 2.1.3 constraints and rebounds, 2.1.4 recurrent dipoles, 2.1.5 start
page_view: p. 19 (PDF 20) — Section 2.1.5 end, 2.2 parameters and protocols, 2.3.1 US task and devaluation / FSS

## Segment check

Counted: no numbered or displayed equations are printed on PDF pages 1 to 20 (text layer, with page images of PDF 7 and 9 viewed). Equation rows: 0 needed, 0 added. Parameter tables: none in this segment. Figures: 9 (Figs. 1 to 9, the Fig. 9 caption spans PDF 17 and 18). Printed section headings: all 14 in the Section headings list are present in the note. Page log: lines for printed pages 1 to 19 (PDF 1 to 20), complete; nothing added.

Checked against page images (PDF 7 and 9): Fig. 3a baseline and peak, Fig. 3b reaction-time labels and axis, Fig. 2a lesion marks (BL AMYG, ORB/MORB, RHIN, ITa, PIT, VS, LH, INS), Table 1 last four rows and caption position. Checked against the text layer: the satiety and FSS parameter values, the seven mechanisms, the 11 plus 2 cell types, the four model inputs. PDF 17, 18 and 20 were rendered but not viewed; their figure and equation claims rest on the text layer.

Corrected:
- Fig. 2b latency range: "roughly 50 to 430 ms" changed to "roughly 40 to 420 ms" (V2 starts near 40 ms, ORB ends near 420 ms).
- Fig. 3a blood pressure timing: "peak near 137 mmHg over about 6 s" changed to a peak at about 4 to 5 s, with the trace running past 6 s and rises after 1 s and near 3 s.
