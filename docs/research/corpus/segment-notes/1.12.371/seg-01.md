# Segment 1 of 3: PDF pages 1-16

## Scope

PDF pages 1 to 16 of the Grossberg, Hwang and Mingolla technical report (CAS/CNS TR-01-004, revised February 2002, submitted to Vision Research). Pages 1 and 2 are the title page and the abstract. Section 3.2 continues onto page 17, which belongs to segment 2. No bibliography falls in this range.

Printed headings with pages: Title page (p. 1); Abstract (p. 2); 1 Introduction (p. 2); 2 Theory (p. 5); 2.1 Overview of FACADE theory (p. 5); 2.2 Overview of the present model (p. 6); 2.3 Qualitative Model Explanation of General ME properties (p. 10); 3 Quantitative Model Explanations and Computer Simulations of Multiple ME Cases (p. 12); 3.1 Standard Binocular Case (p. 14); 3.2 Standard Monocular Case (p. 16).

This part sets up the argument. The McCollough effect (ME) is a complementary colour aftereffect that is contingent on orientation and can last for days. The introduction reviews the interocular data (MacKay and MacKay 1973; Vidyasagar 1976; White et al. 1978) and the earlier models (Savoy 1984; McLoughlin 1995). Section 2 states the model: FACADE theory, with a Boundary Contour System (BCS) and a Feature Contour System (FCS), a set of LGN stages with habituative transmitters, a corticogeniculate feedback pathway with adaptive synapses, and a learned boundary-to-surface alignment. Section 2.3 gives the qualitative account of the general ME properties. Section 3 sets up the simulation protocol (thirteen McLoughlin 1995 cases, one parameter set) and reports the first three cases.

## Content by section

Abstract and Introduction (pp. 2 to 5). The abstract claims that a single parameter set fits data from thirteen experiments on achromatic/chromatic and monocular/binocular interactions, and that the model explains the anomalous ME with habituation at monocular and binocular surface sites, including early thalamocortical ones. The introduction sets out the three properties that separate the ME from a normal afterimage: no need for fixation, orientation contingency, and duration of hours to weeks. It lists the monocular result of McCollough (1965) and the interocular exceptions. It then reviews theories: error-correction (Bedford; Dodwell and Humphrey; Shute; Warren), chromatic aberration compensation (Broerse et al.; Held; Hohmann and von der Malsburg), Pavlovian conditioning (Murch; Allan and Siegel), fatigue (McCollough; Michael), and synaptic change (McLoughlin; Murch and Hirsch; Savoy). It criticises Savoy (1984) for a strictly monocular colour system, and McLoughlin (1995) for having no spatial processing and no binocular surface colour, and for an additive orientation-colour interaction that produces spurious aftereffects of about 5% of the binocular strength. The claimed fix is a boundary and surface system in place of an orientation and colour system. The key hypothesis, from Grossberg (1987), is that boundary and surface signals displaced by binocular fusion and allelotropia are aligned by learning in the boundary system but not in the surface system.

Section 2.1 (p. 5). FACADE is described as two subsystems. The BCS forms binocular boundaries that carry no visible signal. The FCS fills in visible surface properties inside those boundaries. Figure 1 illustrates allelotropia with three bars, where the fused middle bar lies midway between its two monocular positions. Figure 1(b) shows the learned mapping from the binocular boundary to the two monocular surface positions.

Section 2.2 (pp. 6 to 10). This is the model description, staged as in Figure 2. Stage I is three sets of retina/LGN cells responsive to achromatic (A), magenta (M) and green (G) stimuli, with shunting on-centre off-surround dynamics. Pathway 1 gates Stage I output by habituative transmitters, with the habituation proportional to input and available transmitter (consistent with Abbott et al. 1997). Stage IV is the BCS V1/V2 layer. Its binocular cells act as OR gates, and its monocular cells are strongly ocular-dominant (Hubel and Wiesel 1962; Pettigrew et al. 1968; Kato et al. 1981). BCS activation is simplified: a fixed value is assigned to BCS cells at the stimulus edges, rather than computed by simple and complex cell stages, with the rule in Equation (15) of the Appendix. Pathway 2 is the top-down corticogeniculate feedback from V1 to LGN. Its adaptive synapses learn only when presynaptic V1 cells and postsynaptic LGN cells are active together. The text cites Grieve and Sillito (1995) and Murphy et al. (1999) for the layer 6 source and the orientation-matched spread. Pathway 3 is magenta-green monocular opponent processing giving monocular featural signals (Stage III). Pathway 5 is the cortical bottom-up FCS pathway, with adaptive synapses that align monocular surface signals to binocular boundaries (Stage V). Stages V and VI are the binocular filling-in domain (FIDO). Pathway 4 is the binocular boundary pathway, which acts as a barrier to filling-in. Pathway 6 opponently processes the filled-in FIDO activities into surface colour.

Section 2.3 (pp. 10 to 12). Three general ME properties are explained. First, complementarity: prolonged adaptation habituates the magenta transmitter in LGN (Figure 3), and the corticogeniculate synapses to magenta LGN cells weaken, so a test achromatic grating gives a net green signal. Second, long duration: the learning is driven by the cumulative transmitter habituation, so the synaptic change is cumulative and not a fast transmitter recovery. The text cites Skowbo and White (1983) for duration rather than number of presentations. Third, orientation contingency: BCS cells respond to one of the two orthogonal orientations, so learning, which requires concurrent V1 and LGN activity, is confined to that orientation (45 and 135 degrees, p. 11; Figure 3 shows only the 45 degree case, p. 10). The FCS and boundary pathways are said to matter only for the anomalous and interocular data (MacKay and MacKay 1973; White et al. 1978), because the binocular and monocular colours agree in the usual ME experiments.

Section 3 (pp. 12 to 14). The thirteen cases are from McLoughlin (1995). Stimuli are one-dimensional luminance profiles of one black and two coloured stripes, where the experiments used 8 degrees of visual angle at 2 cpd. The outputs are the opponent-processed filled-in binocular FIDO colour values at the middle of the white stripe, normalised to the Standard Binocular Case. Each case has three phases: weight initialisation (binocular gratings, no habituation, until a topographic BCS-to-FCS map forms), adaptation (forty integration steps for five minutes; continuous presentation in place of the five-second alternation used in the experiments), and test (transmitter reset, weights frozen). The four BCS activity parameters (B_B, B_M, M_M, M_B) are constrained by B_B > B_M, M_M > M_B, B_B > M_B and M_M > B_M. The authors say the parameter sets are not necessarily optimal.

Section 3.1 (pp. 14 to 15). Standard Binocular Case. The two eyes see 45 degree magenta and 135 degree green gratings, alternated for five minutes (two and a half minutes each). The result is that binocular adaptation gives a stronger aftereffect in the binocular test than in either monocular test. The explanation is that both learned pathways are used in the binocular test, and that binocular brightness summation is nonlinear (Grossberg and Kelly 1999). Figure 5 doubles the adaptation time with the same stimuli. The text says the aftereffects grow because both habituation and synaptic change accumulate with duration.

Section 3.2 (pp. 16 to ...). Standard Monocular Case. Only the right eye is adapted. The aftereffect appears in the adapted eye and not in the unadapted eye. The explanation is that the left LGN and left monocular cell are inactive during right-eye adaptation, so no learning occurs in their pathways. The binocular test gives a weaker aftereffect than the right monocular test, because the binocular cells are less active under monocular stimulation (B smaller than R in Figure 7), so less learning happens in the binocular feedback pathway. The section continues on page 17 (segment 2).

## Architecture and mechanisms

Stage I, retina/LGN cells (p. 6, Figure 2): three cell sets (A, M, G), shunting on-centre off-surround, discounting the illuminant (p. 7).
Pathway 1, habituative transmitter gate on LGN output (p. 7 to 8): transmitter habituation proportional to input and available transmitter.
Pathway 2, corticogeniculate feedback from V1 to LGN with adaptive synapses (p. 8 to 9): learns only when V1 and LGN are concurrently active; multiplicative gain on LGN activity (p. 9).
Pathway 3, magenta-green monocular opponent processing to Stage III (p. 9).
Pathway 4, binocular boundary pathway, barrier to filling-in (p. 9 to 10).
Pathway 5, cortical bottom-up FCS pathway with adaptive synapses (p. 9).
Pathway 6, opponent processing of FIDO outputs (p. 10).
Stage IV, BCS V1/V2 with binocular OR cells and monocular cells, tuned to 45 and 135 degrees (p. 8, p. 11).
Stages V and VI, binocular FIDO (p. 9 to 10).
Reset mechanism: habituative transmitters in opponent circuits (abstract; p. 4, p. 8).

## Equations

The printed pages 1 to 16 carry no numbered or displayed equations. The only equation references are to Equation (15) (p. 8, BCS activation) and to the Appendix as a whole (p. 12). The Appendix in full_text (heading "APPENDIX: Equations and Parameters") gives Equations (13), (15) and (17). Equation (15) fixes the BCS activity, and Equation (13) gives the transmitter inactivation rate mu_1 used in Section 3.7. Equation (17) is the LGN output from the feedback gating signals. Those equations are in segment 2 or 3 and are not transcribed here, because they lie outside this segment's pages. Equation table rows: 0.

## Parameters

B_B (binocular BCS activity under binocular stimulation), B_M (binocular BCS activity under monocular stimulation), M_M (monocular BCS activity under monocular stimulation), M_B (monocular BCS activity under binocular stimulation). Symbols only. No numeric values on pp. 1 to 16. Range 0 to 1, constrained as B_B > B_M, M_M > M_B, B_B > M_B, M_M > B_M (p. 14). Used in the adaptation and test phases of all cases (p. 13 to 14).

Adaptation schedule, five minutes equals forty integration steps (p. 13). Each grating in the standard cases is shown for two and a half minutes (p. 14).

Stimulus, 8 degrees of visual angle at 2 cpd, with one black and two coloured stripes on black (p. 12, p. 13). Presentation: continuous adaptation, in place of five-second alternation (p. 13).

Aftereffect normalisation: the Standard Binocular Case binocular test is set to 100 (p. 13).

Anomalous data, the spurious aftereffect of McLoughlin's model is about 5% of binocular aftereffect strength (p. 4). This is a property of an earlier model, not a parameter of this one.

Thirteen experimental cases, from McLoughlin (1995) (p. 12).

## Figures and tables

Figure 1, p. 6: allelotropia schematic, (a) stimulus geometry and (b) learned boundary-to-surface mapping. Schematic.
Figure 2, p. 7: full FACADE model with Stages I to VI and Pathways 1 to 6, with inset macrocircuit. Schematic.
Figure 3, p. 10: corticogeniculate learning under 45 degree magenta/black binocular gratings. Schematic.
Figure 4, p. 15: Standard Binocular Case, stimuli and data (R.S., M.B.) with McLoughlin and FACADE simulations, for Bino, Right Mono and Left Mono tests. Data and simulation. Read from the plot (approximate): FACADE is near 100 for Bino, near 80 for Right Mono, near 80 for Left Mono; R.S. and M.B. and McLoughlin are close to these values.
Figure 5, p. 15: the same case with doubled adaptation time. Data and simulation. Read from the plot (approximate): FACADE is near 160 for Bino and near 125 for each monocular test.
Figure 6, p. 16: Standard Monocular Case. Data and simulation. Read from the plot (approximate): FACADE is near 52 for Bino, near 85 for Right Mono and near 0 for Left Mono.

## Simulations

Standard Binocular Case (pp. 14 to 15). Protocol: binocular adaptation, 45 degree magenta and 135 degree green gratings alternated for five minutes; binocular, right monocular and left monocular tests. Parameter changes: none described beyond the shared set. Reported: binocular test aftereffect larger than the monocular tests; FACADE close to the McLoughlin and subject data.

Standard Binocular Case, longer adaptation (p. 15). Same stimuli and tests, adaptation twice as long (the text gives no absolute duration; ten minutes is inferred from five). Reported: aftereffects larger than in the five-minute case, in both the model and the data.

Standard Monocular Case (p. 16). Right eye only, magenta and green gratings of opposite orientation (p. 16 gives no angles). Reported: aftereffect in the right eye and close to zero in the left eye, with the binocular test weaker than the right monocular test. The text describing the Figure 6 values continues on p. 17.

## Claims, predictions, limits

The authors state that the model's qualitative properties follow from the learning law with transmitter habituation and that the quantitative fit to Figures 4 to 6 holds for one parameter set. They say the parameter sets are not necessarily optimal (p. 14). They say that duration, not number of presentations, sets habituation (p. 13), and that simulations of other presentation schedules were run but are not reported (p. 11). Stimuli are one-dimensional, and the authors expect more stripes to give similar results (p. 12). Only the LGN feedback path is simulated, while other boundary-to-surface feedback paths are said to possibly contribute in tandem (p. 9). BCS activity is set by hand at stimulus edges, not computed (p. 8). Top-down gains are constants chosen by Equation (15) (Appendix, in segment 2 or 3).

## Relations

Builds on: FACADE theory (Grossberg 1987, 1994, 1997; Grossberg and McLoughlin 1997), with Grossberg and Kelly (1999) for binocular filling-in and brightness summation. Extends: the McLoughlin (1995) model, which the authors say lacks spatial processing and surface colour, and which treats orientation-colour interaction as additive (p. 4). Contrasts with: Savoy (1984), whose colour system is monocular (p. 3). Also cites habituation and transmitter work: Grossberg (1968, 1969), Carpenter and Grossberg (1981), Francis and Grossberg (1996), Francis et al. (1994), Abbott et al. (1997), Baloch et al. (1999). Data sources: McLoughlin (1995) for thirteen cases; Skowbo and White (1983) for duration; MacKay and MacKay (1973); Vidyasagar (1976); White et al. (1978).

## Forward and backward references

Equation (15) (BCS cell activity) is defined in the Appendix at full_text line 488 to 496 and is used at p. 8 of this segment. Equation (13), the achromatic and chromatic transmitter inactivation rate mu_1, is in the Appendix (full_text line 292 refers to it) and is used in Section 3.7, outside this segment. Equation (17), the LGN output from the feedback gate, is at full_text line 504 to 523 (Appendix, Corticogeniculate feedback pathway). The four BCS parameters (B_B, B_M, M_M, M_B) are defined on p. 13 to 14 and are used throughout Sections 3.1 to 3.11. Later parts are said to depend on the learning law and transmitter gating set out here, for all thirteen cases (Section 3, and Sections 3.3 to 3.11 in full_text).

## Page log

page_view: p. 1 — title page, authors, affiliation, submission to Vision Research, technical report number, funding footnotes.
page_view: p. 2 — abstract and start of the Introduction.
page_view: p. 3 — Introduction: interocular ME data (MacKay and MacKay; Vidyasagar; White et al.) and monocular ME reference.
page_view: p. 4 — Introduction: theories of ME (error correction, chromatic aberration, Pavlovian, fatigue, synaptic change), Savoy and McLoughlin critiques, FACADE hypothesis.
page_view: p. 5 — Section 2 and 2.1, FACADE overview and allelotropia.
page_view: p. 6 — Figure 1 (allelotropia schematic) and Section 2.2 opening, Stage I.
page_view: p. 7 — Figure 2 (full model schematic) and Pathway 1 transmitter habituation.
page_view: p. 8 — BCS stage IV, OR and monocular cells, Equation (15) pointer, Pathway 2 and 4 intro.
page_view: p. 9 — corticogeniculate learning, multiplicative gain, Pathway 3 and 5, FIDO.
page_view: p. 10 — Figure 3 (corticogeniculate learning schematic), Pathway 4 and 6, Section 2.3 opening.
page_view: p. 11 — Section 2.3 explanation of complementarity, cumulative learning, orientation contingency.
page_view: p. 12 — Section 2.3 end, Section 3 opening, stimuli and output measure.
page_view: p. 13 — three simulation phases, adaptation schedule.
page_view: p. 14 — parameter constraints, Section 3.1 opening.
page_view: p. 15 — Figure 4 (Standard Binocular Case) and Figure 5 (doubled adaptation).
page_view: p. 16 — Section 3.2, Figure 6 (Standard Monocular Case), start of the explanation that continues on p. 17.

Bibliography pages in this segment: none.

## Segment check

Counted: numbered or displayed equations on pp. 1 to 16: 0. Checked by page image for pp. 10, 13, 14, 15, 16; the text layer of pp. 1 to 9, 11 and 12 shows no displayed equations, and those pages were not rendered. Parameter tables: none. Figures: 6 (Figs 1 to 3 are schematics on pp. 6, 7, 10; Figs 4 to 6 are plots on pp. 15 and 16). Printed headings: 10 (Title page, Abstract, 1, 2, 2.1, 2.2, 2.3, 3, 3.1, 3.2). The note's heading list is complete.

Checked against the page images: Fig. 4 FACADE values (about 100 Bino, 78 Right Mono, 78 Left Mono), Fig. 5 (about 160, 125, 125), Fig. 6 (about 52, 85, 0); parameter constraints B_B > B_M, M_M > B_M, B_B > M_B, M_M > M_B (p. 14); 45 degree adapting gratings in Fig. 3 (p. 10) and Section 3.1 (45 degree magenta, 135 degree green, p. 14); 45 degree training gratings (p. 13); five minutes equals forty integration steps (p. 13); Sections 2.3 and 3 page ranges. Items checked: 17 (equations 0, plus the figure, parameter and heading items above).

Corrected:
- Section 3.2 Simulations entry, p. 16: "45 degree magenta and 135 degree green gratings" changed to "magenta and green gratings of opposite orientation". Page 16 gives no angles.
- Section 3.1 Simulations entry, p. 15: "adaptation doubled to ten minutes" changed to "twice as long", with ten minutes marked as inferred from five. The text states no absolute duration.

Verified in the merge: "8 degrees of visual angle at 2 cpd" (Section 3 and Stimulus under Parameters) reads 8 degrees on the p. 12 page image.

Page log: lines for pp. 1 to 16 are all present. No page was missing, so none was added.
