# Segment 1 of 3, PDF pages 1-19: Grossberg & Hong, A Neural Model of Surface Perception (TR CAS/CNS TR-2003-16)

## Scope

PDF pages 1 to 19. Front matter (p. 1), a blank page (p. 2), Abstract and Section 1 Introduction (pp. 3-11), Section 2 Model Description through the start of Section 2.4 (pp. 12-19). No bibliography pages in this segment (references begin at p. 44).

The part does two jobs. It states the problem (relative contrast models give relative lightness only, so an anchoring rule is needed to map them to an absolute scale), reviews the anchoring hypotheses (average luminance rule, highest-luminance-as-white), and presents the four Gilchrist et al. (1999) anchoring effects as the test cases. Then it gives the macrocircuit (Figure 8) and describes the retinal, contrast, boundary and early filling-in stages in prose. The equations are in the appendix (pp. 33 onward), outside this segment.

## Section headings as printed

- Title block, p. 1. Abstract, p. 3.
- 1. Introduction, p. 3.
  - 1.1 From Luminance to Anchored Lightness, p. 3.
  - 1.2 Discounting the Illuminant by Early Visual Preprocessing, p. 4 (Table 1 on p. 4).
  - 1.3 Some Anchoring Hypotheses, p. 6.
  - Articulation Effect, Configuration Effect, Insulation Effect, Area Effect (unnumbered run-in paragraphs), pp. 9-10.
- 2. Model Description, p. 12.
  - 2.1 Retinal Adaptation, p. 13.
  - 2.2 Multiple-Scale Contrast and Luminance Stage, p. 14.
  - 2.3 Boundary Formation (Simple cells, Complex cells), pp. 16-17.
  - 2.4 Surface Filling-In, p. 17 (text continues to p. 18).
- Section 2.5 (Anchoring) and Section 3 (Results) begin after p. 19 and are not in this segment.

## Content by section

**Abstract and 1.1 (pp. 3-4).** The paper proposes the Anchored Filling-In Lightness Model (aFILM). Its stated aims are to model how the brain anchors relative lightness to an absolute scale, to simulate the Gilchrist anchoring effects and several other lightness phenomena, and to explain light adaptation and spatial contrast adaptation in the retina. It claims the new long-range, boundary-gated filling-in runs 1000 times faster than diffusion-based filling-in. Section 1.1 frames the problem. Illuminant discounting gives only relative lightness, so a mapping to an absolute scale is also needed. The introduction lists the earlier relative-lightness phenomena that prior models simulated (brightness constancy, Craik-O'Brien-Cornsweet, Koffka-Benussi ring, Mach bands, Land Mondrians, and others) and cites Cohen & Grossberg (1984), Grossberg & Todorovic (1988), Gove, Grossberg & Mingolla (1995), Neumann, Pessoa & Mingolla (1998). The authors say they work on achromatic images, that a chromatic variant exists (Hong & Grossberg, 2004), and that the model was reported briefly in Hong & Grossberg (2003).

**1.2 (pp. 4-6).** Two gain-control mechanisms are named: light adaptation and contrast adaptation. Human vision is said to adapt over ten orders of magnitude (Cornsweet 1970; Dahai & Spitzer 1996; Kaufman 1974; Martin 1983; Sakmann & Creutzfeldt 1969). Figure 1 shows the light-adaptation and contrast-adaptation simulations. Four retinal gain-control mechanisms are listed (Ca2+ feedback at photoreceptors and bipolar cells; photopigment bleaching; horizontal-cell surround feedback; cone-to-rod circuitry switch). Table 1 (p. 4) maps model stages to anatomy and cited experiments, with equation references.

**1.3 (pp. 6-9).** The average luminance rule (Helson 1943) is presented and rejected by Figure 2C-D (a white board turns middle gray). The highest-luminance-as-white (HLAW) rule (Wallach 1948, 1976; Land & McCann 1971; Horn 1977) is presented as correct for Figure 2E-F and wrong for Figure 2G-H, where a prominent light source is converted to white. The proposed rule is blurred-highest-contrast-as-white (BHCAW), which blurs the highest-contrast signal, so the spatial area of the highest luminance matters (Figure 3). Figure 2I-L shows model predictions: HLAW-like output for the whiteboard (I-J) and a light source predicted to look self-luminous under BHCAW (K-L). The four Gilchrist et al. (1999) effects are introduced:
- Articulation (p. 9, Figure 4): a black patch under 30:1 illumination looks white (Gelb effect). Adding gray patches makes the less luminant ones look darker, with the highest surface anchored at white. Data in Figure 4F from Gilchrist et al. (1999); the model simulation is Figure 4G.
- Configuration (p. 10, Figure 5): a 2-D Mondrian arrangement widens the perceived range compared with a staircase. Data in 5C-D; model in 5E-F.
- Insulation (p. 9, Figure 6): a white surround widens the perceived range, a black one does not. Data in 6D (from Gilchrist et al. 1999), model in 6E.
- Area effect (pp. 9-10, Figure 7): in a divided Ganzfeld, a highest-luminance region covering more than half the field appears white, and a larger darker region approaches white. Data in 7B (from Gilchrist et al. 1999), model in 7C.

**Section 2 (p. 12).** The macrocircuit (Figure 8) has the stages Retinal Adaptation, Contrast (ON/OFF, multiple scales), Luminance (a parallel unfiltered pathway), the boundary stream (simple and complex cells) and the surface stream (Surface Filling-In), which feed Anchored Lightness through the BHCAW module and the inhibitory unit H with its tonic unit Psi. The text says the boundary and surface streams were earlier modelled as BCS and FCS (Grossberg 1994, 1997 and others).

**2.1 Retinal Adaptation (p. 13-14).** Light adaptation is intracellular temporal adaptation at the photoreceptor outer segment, which shifts the sensitivity curve (Figure 9, gated input; Baylor, Hodgkin & Lamb 1974; Carpenter & Grossberg 1981; Koutalos & Yau 1996). The inner segment receives feedback from a horizontal-cell (HC) syncytium. Gap-junction permeability between horizontal cells falls as the difference of their inputs from coupled photoreceptors rises, so strong contrasts such as a light source are suppressed. Ca2+ influx at the photoreceptor inner segment is the output point (Figure 9, glutamate release). The text notes that connections beyond nearest neighbours are used in simulations. Equations A1-A8 are cited (appendix, outside this segment).

**2.2 Multiple-Scale Contrast and Luminance (pp. 14-15).** ON-center off-surround and OFF-center on-surround shunting networks give local contrast at several surround scales (Figure 10 shows small, medium and large scales). The large scale is said to carry luminance. The text says retinal and LGN mechanisms are lumped together (Barlow 1953; Kuffler 1953; Werblin & Dowling 1969; Hubel & Wiesel 1961; Schiller 1992). It cites electrophysiology for uniform-surface coding in V1, V2 and LGN (pp. 15-16; Bartlett & Doty 1974; Kayama et al. 1979; Komatsu et al. 1996; MacEvoy, Kim & Paradiso 1998; Friedman et al. 2003; Marrocco 1972; Papaioannou & White 1972; Barlow, Snodderly & Swadlow 1978; Rossi et al. 1996; Kahrilas, Doty & Bartlett 1980, which found no such neurons in awake rabbit).

**2.3 Boundary Formation (pp. 16-17).** Simple cells (V1 layer 4) pool ON-cell LGN outputs in an ON subfield and OFF-cell outputs in an OFF subfield. Each is a pair of elongated Gaussian kernels with shifted centres (Grossberg, Mingolla & Williamson 1995; Mingolla, Ross & Grossberg 1999; Pessoa, Mingolla & Neumann 1995), push-pull, and active only with a luminance imbalance of the correct polarity. Complex cells pool a light-dark and a dark-light simple-cell pair of the same orientation, which allows boundaries across polarity reversals (Grossberg 1994; Mechler & Ringach 2002; Alonso & Martinez 1998; Dresp & Grossberg 1997). The text says further feedback exists (Raizada & Grossberg 2003) but is not needed here.

**2.4 Surface Filling-In (pp. 17-18).** Surface cells pool small- and medium-scale contrast and large-scale luminance. These signals spread along long-range horizontal connections, which are a new feature of this model, and filling-in is blocked by boundary signals. Figure 11 is a schematic of the parallel filling-in mechanism: gating signals from complex cells lower the conductance of gated connections (thin lines versus thick). The text assigns the surface stream to blobs and V2 thin strips and then V4, and the boundary stream to V1 interblobs and V2 pale stripes (Grossberg 1994, 2000). It cites filling-in evidence in the blind spot (Komatsu et al. 1996, 2000), fMRI (Sasaki et al. 2001), Hung et al. (2001) on Craik-O'Brien-Cornsweet effects in V1 and V2, and Paradiso & Nakayama (1991) and Arrington (1994) on filling-in dynamics. The text says the aFILM dynamics agree with Arrington's account.

## Architecture and mechanisms (with page)

- Retinal photoreceptor outer segment: automatic gain control, light adaptation (p. 13).
- Photoreceptor inner segment with horizontal-cell negative feedback onto Ca2+ influx and glutamate release (pp. 13-14, Figure 9).
- Horizontal-cell syncytium with input-dependent gap-junction permeability (pp. 13-14).
- ON and OFF shunting centre-surround networks at multiple scales, with the large-scale channel used as luminance (pp. 14-15, Figures 8, 10).
- Simple cells: push-pull, elongated Gaussian sub-fields, four orientations in simulation (pp. 16-17, Figure 8 note p. 12).
- Complex cells: polarity-invariant pooling of simple-cell pairs (p. 17).
- Surface filling-in with boundary-gated long-range horizontal connections (pp. 17-18, Figure 11).
- BHCAW anchoring module with blurred highest-contrast signal, inhibitory unit H, and tonic unit Psi (p. 12 Figure 8; p. 19 Figure 12A text; mechanism detail in Section 2.5, outside this segment).

## Equations

One displayed equation in this segment, with no printed label:

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| unlabelled, Section 2.2 | Local contrast of a probe against its background | Contrast = (L_spot − L_background) / (L_spot + L_background) | L_spot: probe luminance; L_background: background luminance | 14 |

Equation references to A1-A53 appear in the text on pp. 13-18 (for example A1-A3 on p. 13, A4-A8 on p. 14, A9-A22 on p. 14, A25-A32 on p. 17, A33 on p. 17, A38 and A40-A44 on p. 17). Their displays are in the appendix, pp. 33-38 and later, outside this segment.

## Parameters

No constant of the model is given a numeric value in these pages. The numbers that appear are stimulus and experimental settings, taken from the text and figures:

| Symbol / quantity | Value | Units | Page | Where it is used |
|---|---|---|---|---|
| Black patch reflectance (Articulation) | 3 | % | 9 | Stimulus, Figure 4A-B |
| White patch reflectance (Articulation) | 90 | % | 9 | Stimulus, Figure 4C |
| Patch luminance under 30:1 illumination | 1.4 | ftL | 9 | Stimulus, Figure 4B |
| Foreground-to-background illumination ratio | 30:1 | ratio | 9 | Articulation, Configuration, Insulation, Area stimuli |
| Munsell 9.5 luminance (whitest white) | 160 | ftL | 9 | Munsell chart illumination, Figure 4 |
| Munsell chart size | 16 | examples | 9 | Subject matching chart |
| Number of gray target patches (Articulation) | 1, 2, 5, 10 | count | 8-9 | Figure 4 |
| Log input intensity in the Figure 1C caption | -4, -3, -2, 7 | log10 mean luminance | 5 | Shift property, Figure 1C (the curve labels in the image read 1, 10^2, 10^4, 10^6) |
| Log input intensity range in Figure 1C | about -5 to 10 | log units | 5 | Figure 1C axis |

Table 1 (p. 4) is transcribed in full here for its content:

| Anatomy / experiment | Functional interpretation (equations) | Selected references (species) |
|---|---|---|
| Outer segment of retinal photoreceptor | Automatic gain control (A1-A3) | Koutalos & Yau (1996; frog, salamander, cow, human) |
| Inner segment of photoreceptor and HC connection | Shift property by negative feedback (A4-A5) | Verweij et al. (1996; goldfish) |
| HC syncytium | Input dependent gated diffusion (A6-A8) | Kamermans et al. (1996; goldfish) |
| Retinal ganglion cells, LGN cells; ON, OFF channels | Centre-surround property of ON, OFF channels (A9-A24) | Jones et al. (2000; cat); Rosck et al. (2000; tiger salamander); Schiller (1992; frog, mudpuppy, goldfish, rabbit, cat, monkey) |
| V1 simple cells | Polarity-dependent boundary detection (A25-A32) | Alonso et al. (2001; cat); Hubel & Wiesel (1962; cat) |
| V1 complex cells | Polarity-independent boundary detection (A33-A35) | Alonso & Martinez (1998; cat) |
| Filling-in related cortical activities in V1, V2; psychophysics of filling-in | Boundary-gated filling-in (A36-A44) | Hung et al. (2001; cat); Paradiso & Nakayama (1991; human) |
| Lightness perception | Anchoring of lightness (A45-A53) | Gilchrist et al. (1999; human) |

## Figures and tables

- Figure 1 (p. 5): retinal light adaptation. Photo input (A) and model output (B); shift-property curves (C) with the simulated response to log input intensity; high-contrast input (D) and model output (E). Simulation, plus photographs.
- Figure 2 (p. 6): predictions of average-luminance, HLAW and BHCAW rules. Photos and simulated inputs; (J) and (L) are simulations.
- Figure 3 (p. 7): schematic of BHCAW and spatial scale, showing anchored lightness versus cross-section. Schematic.
- Figure 4 (p. 8): Articulation effect. (A-E) stimuli; (F) Gilchrist et al. (1999) data; (G) model simulation.
- Figure 5 (p. 10): Configuration effect. (A-B) stimuli; (C-D) data; (E-F) simulations.
- Figure 6 (p. 11): Insulation effect. (A-C) stimuli; (D) data from Gilchrist et al. (1999); (E) simulation.
- Figure 7 (p. 11): Area effect. (A) stimuli and percepts; (B) data from Gilchrist et al. (1999); (C) simulation.
- Table 1 (p. 4): anatomy and functional mapping (see above).
- Figure 8 (p. 12): macrocircuit schematic.
- Figure 9 (p. 13): retinal adaptation circuit schematic.
- Figure 10 (p. 15): one-dimensional centre-surround responses at three scales. Schematic and simulated profiles.
- Figure 11 (p. 18): parallel filling-in schematic.
- Figure 12 (p. 19): BHCAW circuit (A, schematic), two-field Ganzfeld stimulus (B), BHCAW signal (C) and anchored lightness (D). (B-D) are a two-dimensional simulation.

Figures 13 onward are outside this segment.

## Simulations

Protocols are reported only in part within these pages. Their inputs and parameters are in the appendix or Section 3, which are outside this segment.

- Light adaptation (Figure 1A-C): input is a photograph (Figure 1A); the text does not state its illumination; the model retina's response to varying mean luminance is shown as a family of sigmoids in log input intensity. Reported: operating range shifts with background without compression; saturation at the low end.
- Spatial contrast adaptation (Figure 1D-E): high-contrast photograph input; output shows dark and bright regions both visible.
- BHCAW/HLAW prediction (Figure 2I-L): model outputs on two photographs; reported as a whiteboard rendered light gray in (J) and a light-source profile that rises above the white line in (L).
- Articulation (Figure 4G), Configuration (5E-F), Insulation (6E), Area (7C): model reports ANCHORED LIGHTNESS against log target luminance, for comparison with Gilchrist et al. (1999) data. The text says no error bars were shown because none appeared in the data. Parameter values for these runs are not on these pages.
- Two-field Ganzfeld (Figure 12B-D): two-dimensional simulation, the horizontal midline profile is plotted. Reported: BHCAW signal reaches w at the peak; anchored lightness of the bright patch sits above w.

## Claims, predictions, limits

- The authors claim aFILM quantitatively simulates the Gilchrist anchoring effects, "for the first time" (p. 4).
- The new filling-in mechanism is claimed to run 1000 times faster than diffusion (Abstract, p. 3). The basis for this figure is not given in these pages.
- The model is achromatic in this paper (p. 4).
- The authors say BHCAW may be violated when a bright light source is strong enough (Figure 12 caption, p. 19).
- The authors say no published model had simulated the Gilchrist effects with an anchoring process (p. 10).
- The text states that the surface stream runs through blobs and V2 thin strips, and the boundary stream through V1 interblobs and V2 pale stripes (p. 17). These are predictions from earlier work (Grossberg 1994), not tested here.
- Limit stated: no error bars are shown for the simulations because none appeared with the Gilchrist data (p. 9).

## Relations

- Builds on: Helson (1943) average luminance rule; Wallach (1948, 1976) and Land & McCann (1971) HLAW rule; Horn (1977); Gilchrist et al. (1999) intrinsic image and the four anchoring effects; Grossberg & Todorovic (1988) boundary-gated filling-in; Grossberg (1980, 1983) shunting networks; Grossberg (1994) boundary and surface streams; BCS and FCS models (Grossberg & Mingolla 1985a, 1985b; Grossberg & Kelly 1999; Grossberg & Howe 2003; Grossberg & Swaminathan 2004; Kelly & Grossberg 2000).
- Extends: Arrington (1994) fitted filling-in dynamics to Paradiso & Nakayama (1991); the aFILM dynamics are said to agree.
- Contrasts with: average luminance rule and HLAW (both rejected for some cases on pp. 7-8); diffusion filling-in (replaced by long-range gated propagation, p. 17).
- Chromatic variant: Hong & Grossberg (2004), not in this segment.

## Forward and backward references

- Equations A1-A53: defined in the appendix (pp. 33 onward). Text here refers to them at pp. 13-18.
- Section 2.5 (Anchoring, equations A45-A53) and Section 3 (Results) begin after p. 19. The text here names BHCAW and H, which are detailed later.
- Symbols used here before definition: Psi (tonic gain on anchoring units, Figure 8 p. 12), H (inhibitory unit, p. 19), BHCAW, w (white), phi and varpi (named in Section 2.5 per the existing note; not on these pages).
- Later parts depend on this segment for the stage order (retina, contrast, boundary, filling-in, anchoring) and for the boundary-gating idea.

## Page log

- page_view: p. 1 — title block, authors, affiliation, funding footnote
- page_view: p. 2 — blank page with folio only
- page_view: p. 3 — Abstract and start of Section 1.1
- page_view: p. 4 — end of 1.1, 1.2 start, Table 1
- page_view: p. 5 — Figure 1 (retinal adaptation photographs and shift-property curves), text of 1.2
- page_view: p. 6 — Figure 2 (A-L, predictions of average luminance, HLAW, BHCAW), end of 1.2, start of 1.3
- page_view: p. 7 — Figure 3 (BHCAW schematic), text of 1.3 (average luminance and HLAW)
- page_view: p. 8 — Figure 4 (Articulation: A-E stimuli, F data, G simulation)
- page_view: p. 9 — text of Articulation, Configuration, Insulation, Area paragraphs
- page_view: p. 10 — Figure 5 (Configuration: A-B stimuli, C-D data, E-F simulations), end of Section 1.3
- page_view: p. 11 — Figure 6 (Insulation: A-C stimuli, D data, E simulation), Figure 7 (Area: A stimuli, B data, C simulation)
- page_view: p. 12 — Section 2 opening and Figure 8 macrocircuit
- page_view: p. 13 — Section 2.1 text and Figure 9 (retinal adaptation circuit)
- page_view: p. 14 — end of 2.1, Section 2.2 text with the unlabelled contrast equation
- page_view: p. 15 — Figure 10 (multi-scale centre-surround responses), start of 2.2 continuation
- page_view: p. 16 — V1 electrophysiology paragraph, start of Section 2.3 (simple cells)
- page_view: p. 17 — end of simple cells, complex cells, Section 2.4 text
- page_view: p. 18 — Figure 11 (parallel filling-in schematic), end of 2.4 text
- page_view: p. 19 — Figure 12 (BHCAW circuit, two-field Ganzfeld simulation); no bibliography on these pages

## Segment check

Counted on the page images. Displayed equations: one, the unlabelled contrast ratio on p. 14, which matches the note. Parameter tables: Table 1 (p. 4), all eight rows match the page. Figures: 1 to 12 are all listed, and the note has no missing figure. Printed headings: Abstract, 1, 1.1 to 1.3, the four run-in effects, 2, 2.1 to 2.4 are all present. Page log: one line for each of pp. 1 to 19; nothing added.

Items checked against the page image (16): the contrast equation (p. 14); Table 1 equation-reference rows, eight of them (p. 4); the Articulation parameters 3%, 90%, 1.4 ftL, 30:1 and 160 ftL (p. 9); the Figure 8 macrocircuit and the Psi and H units (p. 12); the Figure 12 panels and caption (p. 19). Rendered pages: 4, 9, 12, 14, 19. The other pages were checked against the text layer only.

Corrections:
- Simulations, Light adaptation: "input is a photograph under low illumination" changed to "input is a photograph (Figure 1A); the text does not state its illumination". The low-illumination claim is not in the text or caption.

Added to the record, not changed in the note body:
- Figure 12 caption says panel D "corresponds to the one in Figure 4B"; the area effect is Figure 7 in the text (p. 9-10). The caption cross-reference is the paper's, probably a slip for 7B.
- Equation references A36 on p. 17: the page cites A38 and A40 to A44, and A36 appears only in Table 1 (p. 4). The note's "A36-A44 on p. 17" rests on Table 1.
- Figure 2 (J) and (L) simulation descriptions were not checked; page 6 was not rendered.
