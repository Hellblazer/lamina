# Canonical microcircuits for predictive coding: segment 2 of 3 (PDF pp. 17-32)

## Scope

PDF pages 17 to 32 of the NIH manuscript (Bastos et al. 2012). The pages are body text, figures, Table 2 and the start of the Conclusion. None is bibliography; the reference list falls outside this segment. Section headings as printed:

- Spatial segregation and cortical columns (p. 17)
- Columns, connections and computations (p. 17)
- A canonical microcircuit for predictive coding (p. 18)
- Predictive coding and the free energy principle (p. 19)
- Predictive coding and message passing (p. 23)
- Functional asymmetries in the microcircuit (p. 29)
- The cortical microcircuit and predictive coding (p. 26)
- Conclusion (p. 32)

Note: "The cortical microcircuit and predictive coding" (p. 26) is printed before "Functional asymmetries in the microcircuit" (p. 29) in the manuscript order used here.

This part of the paper argues that the canonical cortical microcircuit can be read as an implementation of predictive coding. It first places the cortical column as the spatial scale at which a microcircuit integrates inputs (pp. 17 to 18). It then derives, from the free energy principle, the form of hierarchical message passing (pp. 18 to 24). It maps the variables of that scheme onto laminar cell populations and checks the mapping against the connectivity of Haeusler and Maass (2007) (pp. 25 to 28). It ends with a prediction about the spectral content of superficial and deep pyramidal cells (pp. 29 to 31) and a short conclusion (p. 32).

## Content by section

**Spatial segregation and cortical columns (pp. 17 to 18).** The canonical microcircuit is taken to fix the spatial scale of integration. The authors name the cortical column as the likely unit and give Mountcastle (1997) minicolumn width as 50 to 60 micrometres, Hubel and Wiesel (1974) orientation column width as 25 to 50 micrometres, Mountcastle (1997) column width as 300 to 400 micrometres, and the Hubel and Wiesel (1974) hypercolumn as 0.5 to 1 mm. The lists of minicolumn origin (Lorente de No, 1949; Horton and Adams, 2005) are cited as printed.

**Columns, connections and computations (pp. 17 to 18).** The text sets out candidate computational units: dendrites (Hausser and Mel, 2003; London and Hausser, 2005), single neurons (Klampfl et al., 2009), cortical columns (Mountcastle, 1997; Hubel and Wiesel, 1972) and neural assemblies (Hebb, 1949; Buzsaki, 2010; Canolty et al., 2010; Singer et al., 1997; Lopes-dos-Santos et al., 2011). Structured connectivity is cited as more efficient than random connectivity (Haeusler and Maass, 2007). The authors say they will ground the microcircuit in predictive coding and claim agreement with the Haeusler and Maass (2007) quantitative characterisation (p. 18). Bayesian processing is attributed to George and Hawkins (2009).

**A canonical microcircuit for predictive coding (p. 18).** Introduces the aim: to show that canonical microcircuit computations follow from hierarchical Bayesian inference, cast as predictive coding (p. 18 to 19).

**Predictive coding and the free energy principle (pp. 19 to 23).** A four-step argument (pp. 19 to 20), after Friston (2010): homeostasis minimises entropy; entropy is average surprise; surprise is the negative log of Bayesian model evidence; maximising evidence is Bayesian filtering, which is predictive coding. Related proposals are listed: analysis by synthesis (Neisser, 1967; Yuille and Kersten, 2006), the minimum redundancy principle (Attneave, 1954; Barlow, 1961; Dan et al., 1996), Infomax (Linsker, 1990; Atick, 1992; Kay and Phillips, 2011) and perception as hypothesis testing (Gregory, 1968; 1980). Predictive coding is credited to Srinivasan et al. (1982), Buchsbaum and Gottschalk (1983) and Rao and Ballard (1999). Generative models, hidden causes and hidden states are introduced (pp. 20 to 22), with Figures 3 and 4 as schematics. The text states the Helmholtz-machine lineage (Hinton and Zemel, 1994; Dayan et al., 1995).

**Predictive coding and message passing (pp. 23 to 25).** Gives the generalised predictive coding scheme as Equation (1). The section reads the scheme as gradient descent on precision-weighted squared prediction errors (p. 23). It notes that nonlinear functions appear only in top-down and lateral predictions, so feedback should be nonlinear or neuromodulatory and feedforward linear (p. 24). Top-down predictions are subtracted, so feedback should be inhibitory (pp. 24 to 25). Table 2 (pp. 25 to 26) lists anatomy and physiology from the cortical hierarchy and its predictive-coding correlates, with sources as printed (Zeki and Shipp 1988; Felleman and Van Essen 1991; Barone et al. 2000; Vezoli 2004; Markov et al. 2011; Douglas et al. 1989; Douglas and Martin 1991; Mignard and Malpeli 1991; Bullier et al. 1996; Sherman and Guillery 1998; Covic and Sherman 2011; De Pasquale and Sherman 2011; Murphy and Sillito 1987; Sillito et al. 1993; Chu et al. 2003; Olsen et al. 2012; Meyer et al. 2011; Wozny and Williams 2011; de Kock et al. 2007; Sakata and Harris 2009; Maier et al. 2010; Bollimunta et al. 2011; Buffalo et al. 2011; Thomson and Bannister 2003; Katzel et al. 2010; Hausser and Mel 2003; London and Hausser 2005; Gentet et al. 2012; Feldman and Friston 2010; Spratling 2008; Desimone 1996; Crick and Koch 1998).

**The cortical microcircuit and predictive coding (pp. 26 to 28).** Maps Equation (1) variables to populations. Excitatory cells are split into principal cells and interneurons, citing Callaway and Wiser (1996) and Briggs and Callaway (2005) for the share of cells that do not leave the column. Superficial pyramidal cells carry prediction errors on causes forward, and deep pyramidal cells carry expectations for feedback predictions. Granular spiny stellate cells receive feedforward prediction errors. Granular inhibitory interneurons encode prediction errors on states. Supragranular interneurons encode expectations (causes and states), which map to deep cells through a nonlinear transformation. The architecture is said to match Mumford (1992). Two connections required by the scheme, both onto granular inhibitory cells, are missing from Haeusler and Maass (2007) and are drawn dotted in Figure 5 (p. 28). Precision of feedforward errors is placed on superficial pyramidal cells as a gain control, linked to attention (Fries et al., 2001; Feldman and Friston, 2010) (p. 28).

**Functional asymmetries in the microcircuit (pp. 29 to 31).** Argues that the circuit has ascending feedforward and descending feedback connections (p. 29). Equation (2) is the Fourier transform of the first equality in Equation (1). It implies that high frequencies in superficial prediction errors are attenuated on the way to deep expectations (p. 29), so superficial cells should show more gamma and deep cells more beta (p. 29 to 30), citing Roopun et al. (2006; 2008) and Maier et al. (2010). The text adds that the frequency choice is not part of predictive coding itself, and cites visual and motor support (Lakatos et al., 2008; Meirovithz et al., 2012; Bosman et al., 2009; Gwin and Ferris, 2012) (p. 30).

**Conclusion (p. 32).** Summarises that predictions are linear accumulations of prediction errors and prediction errors are nonlinear functions of predictions, so high frequencies arise in prediction errors (p. 32; Bosman et al., 2012). Admits variants of the mapping, including feedback arising directly from supragranular cells; the evidence that feedback between proximate levels originates from both deep and superficial layers is cited to Markov et al. (2011) (p. 32). Names dynamic causal modelling as a route to compare microcircuits (David et al., 2006; Moran et al., 2008; 2011) (p. 32). The segment ends mid-paragraph on p. 32, continuing into segment 3.

## Architecture and mechanisms

- Cortical column as the integration scale (p. 17); minicolumn, orientation column and hypercolumn sizes (p. 17).
- Hierarchical generative model with hidden causes linking levels and hidden states giving dynamics (pp. 20 to 22, Figure 3).
- Hierarchical predictive coding: prediction errors pass up, predictions pass down, with extrinsic feedforward and feedback connections (p. 22, Figure 4).
- Laminar assignment (pp. 26 to 28, Figure 5): superficial pyramidal cells carry feedforward prediction errors on causes (xi_v with superscript i+1); deep pyramidal cells carry expectations on causes and states (mu_v, mu_x); granular spiny stellate cells receive feedforward prediction errors on causes; granular inhibitory interneurons carry prediction errors on states; supragranular excitatory and inhibitory interneurons carry expectations on causes and states.
- Nonlinear predictions (g and f functions) in top-down and lateral paths; linear feedforward prediction errors (p. 24).
- Precision weighting as gain on superficial pyramidal cells (p. 28).
- Frequency asymmetry from the accumulation of prediction errors described by Equation (2): superficial cells gamma-weighted, deep cells beta-weighted (pp. 29 to 31, Figure 6).

## Equations

| Label as printed | What it defines | Equation transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Generalised predictive coding: four coupled update and error equations, one per line | Line 1: d/dt mu~_v^(i) = D mu~_v^(i) - d_v~ eps~^(i) . xi^(i) - xi_v^(i+1). Line 2: d/dt mu~_x^(i) = D mu~_x^(i) - d_x~ eps~^(i) . xi^(i). Line 3: xi_v^(i) = Pi_v^(i) eps~_v^(i) = Pi_v^(i) (mu~_v^(i-1) - g^(i)(mu~_x^(i), mu~_v^(i))). Line 4: xi_x^(i) = Pi_x^(i) eps~_x^(i) = Pi_x^(i) (D mu~_x^(i) - f^(i)(mu~_x^(i), mu~_v^(i))) | mu~_v, mu~_x: conditional expectations on hidden causes and states, generalised coordinates; xi: precision-weighted prediction errors; eps~: prediction errors before weighting; Pi: precision (inverse variance); D: derivative operator in generalised coordinates; g, f: nonlinear prediction functions; i: hierarchical level | 23 (the equation is printed on p. 23 after the text "Predictive coding and message passing") |
| (2) | Fourier transform of the first line of (1) | (j omega) mu~_v^(i)(omega) = D mu~_v^(i)(omega) - d_v~ eps~^(i) . xi^(i)(omega) - xi_v^(i+1)(omega) | omega: angular frequency; j: imaginary unit; other symbols as in (1) | 29 |

Equation (1) and (2) are the only numbered equations on pp. 17 to 32. Figure 2 is cited (pp. 28, 29) but its page lies outside this segment.

## Parameters

No constant is given a numerical value in the prose of these pages. Figure 5 (p. 27) prints connection strengths (mean PSP amplitude at soma, mV) and connection probabilities (percent) from Thomson et al. (2002) for the Haeusler and Maass (2007) circuit. Those numbers are small in the render and are listed under Uncertain, not counted here.

## Figures and tables

- Figure 3 (pp. 20 to 21): schematic. A probabilistic graphical model of a generative model, with sensory states, hidden states, hidden causes, and an intuitive bird-song example. Schematic.
- Figure 4 (p. 22): schematic. Hierarchical generative model (left) and hierarchical predictive coding (right), with bottom-up prediction errors and top-down predictions. Schematic.
- Figure 5 (pp. 27 to 28): Left: Haeusler and Maass (2007) canonical microcircuit with connection strengths and probabilities (data, from Thomson et al. 2002). Right: the proposed predictive-coding microcircuit (schematic). Mixed data and schematic.
- Figure 6 (pp. 30 to 31): schematic. Spectral asymmetries in superficial and deep cells. The upper panel shows the superficial spectrum with 1/omega^2 and a prediction-error peak near 20 and 62 Hz. The lower panel shows the deep spectrum with beta and gamma peaks. The curves follow from Equation (2) and are illustrative, not data; the text says the ignored effects are excluded.
- Table 2 (pp. 25 to 26): table. Anatomy and physiology of cortical hierarchies against predictive-coding correlates, with cited sources as printed.

## Simulations

None in these pages. Figure 6 is an analytic illustration derived from Equation (2) and labelled as illustrative.

## Claims, predictions, limits

- Authors claim that canonical microcircuit connectivity matches predictive-coding requirements "remarkably well" (p. 18, citing Haeusler and Maass, 2007), with two connections missing (p. 28).
- Predicted: feedback nonlinear or neuromodulatory, feedforward linear (p. 24); feedback inhibitory (pp. 24 to 25).
- Predicted: superficial cells gamma-weighted, deep cells beta-weighted (pp. 29 to 30); prediction errors higher-frequency than predictions (p. 32).
- Interlaminar projections from supragranular inhibitory and infragranular excitatory cells onto granular inhibitory cells, of a feedback sort (pp. 28 to 29). Feedback from infragranular layers is called an established component of the canonical microcircuit (p. 29).
- Limits stated by the authors: the frequency band is not specific to predictive coding (p. 30); the mapping has many variations (p. 32); the splitting of extrinsic streams is predicted only under intrinsic-connectivity constraints (p. 32).

## Relations

- Builds on: Haeusler and Maass (2007) (microcircuit data and structured connectivity); Mumford (1992) (computational architecture; the text says the scheme "corresponds almost exactly" to it, p. 26); Friston (2008; 2010) (generalised predictive coding, free energy); Rao and Ballard (1999).
- Contrasts with: Douglas and Martin (no page given for their model here, cited p. 18 as "Douglas and Martin suggest"); George and Hawkins (2009) (Bayesian processing, p. 18, the authors say they "pursue similar ideas" but ground them in predictive coding).
- Uses empirical sources for laminar claims (Callaway and Wiser, 1996; Briggs and Callaway, 2005; Markov et al., 2011; Bosman et al., 2012).

## Forward and backward references

- Equation (1) is used on pp. 26 and 29 and later in the document.
- Equation (2) is referred to in the text on p. 31 and in Figure 6.
- Figure 2 is cited on pp. 28, 29 and defines the infragranular feedback connections. Its page is outside this segment; full_text should be checked to locate it.
- Symbols mu, xi, Pi, eps, g, f, D are defined on p. 23 and used throughout; that definition is in this segment.
- Later parts (segment 3) are said to depend on the frequency asymmetry result on p. 31 and on the dynamic causal modelling programme on p. 32.

## Page log

page_view: PDF p. 17 — body text: end of the Spatial segregation section; column, minicolumn and hypercolumn sizes; Columns, connections and computations opens.
page_view: PDF p. 18 — body text: Columns and computations; cited candidate computational units; A canonical microcircuit for predictive coding opens.
page_view: PDF p. 19 — body text: Predictive coding and the free energy principle; four-step argument in bullets.
page_view: PDF p. 20 — body text: predictive coding as Bayesian filtering; related proposals; predictive coding lineage.
page_view: PDF p. 21 — Figure 3 (generative model schematic) and its caption, with body text on hidden causes and states.
page_view: PDF p. 22 — Figure 4 (hierarchical generative model and predictive coding schematic) and its caption.
page_view: PDF p. 23 — body text: Predictive coding and message passing; Equation (1) printed.
page_view: PDF p. 24 — body text: interpretation of Equation (1) (nonlinear top-down, linear feedforward, inhibitory feedback).
page_view: PDF p. 25 — body text and the start of Table 2.
page_view: PDF p. 26 — Table 2 continuation and the section The cortical microcircuit and predictive coding; Mumford (1992) and the first two correspondence steps.
page_view: PDF p. 27 — body text: correspondence steps three to four; Figure 5 (Haeusler and Maass 2007 and proposed microcircuit) with its caption start.
page_view: PDF p. 28 — Figure 5 caption continuation; precision placement; the two missing connections.
page_view: PDF p. 29 — body text: interlaminar projections; Functional asymmetries in the microcircuit; Equation (2).
page_view: PDF p. 30 — body text: spectral predictions with Roopun and Maier citations; Figure 6 heading.
page_view: PDF p. 31 — Figure 6 (spectral asymmetry schematic) and its caption.
page_view: PDF p. 32 — body text: prediction-error frequency summary; Conclusion; dynamic causal modelling; segment ends mid-paragraph.

## Uncertain

- The Figure 5 connection strengths and probabilities (p. 27), read from the 500 dpi crop (strength mV, probability %; approximate, at the limit of legibility): L2/3-E self 1.7 (26); L2/3-E to L2/3-I 1.9 (21); L2/3-I to L2/3-E 0.65 (10); L4-E to L2/3-E 4 (26); L4-E self 1.1 (17); L4-E to L4-I 3.7 (19); L4-I to L4-E 0.85 (10); L5-E self 1.7 (9); L2/3-E to L5-E 1.4 (15); L5-E to L2/3-E 0.3 (3). Also legible: L2/3-E to L4-I 1.6 (8); L4-I to L2/3-E 1.75 (22); L4-I to L2/3-I 1.5 (20); L4-E to L2/3-I 0.15 (10); L2/3-I self 1.35 (25); L4-I self 1.55 (50); L2/3-I to L5-E 3.3 (20). Check against the source figure before quoting.
- The Figure 2 reference is outside these pages; its content is not read here.
- Table 2 and Figure 6 have no equations or parameters of their own.
- The frequency numbers in Figure 6 (peaks near 20 and 62 Hz) are read from the illustration; the text does not state them.

## Segment check

Counted: two numbered equations, (1) on p. 23 and (2) on p. 29, both checked against the page image at 200 dpi. Table 2 (pp. 25 to 26), Figures 3 to 6 and the printed section headings were checked against the text layer; no table, figure or heading was missing from the note's lists. Page images for p. 23, p. 27 and p. 29 were rendered; the other pages were not rendered in this check.

Added: nothing. The equation rows (1) and (2) and the Figure 5 entry were already complete.

Corrected on the Figure 5 readings (p. 27, low-resolution render, so treat as provisional until read at higher resolution):
- L2/3-I to L2/3-E probability: 16% to 10%.
- L4-E to L2/3-E: 6 (20%) to 4 (26%).

Checked and matching: equation (1), all four lines, every term, sign, superscript and subscript; equation (2) against the Fourier transform of line 1; the page placement of both equations; the Figure 5 connection values L2/3-E self 1.7 (26%), L2/3-E to L2/3-I 1.9 (21%), L4-E to L4-I 3.7 (19%), L4-I to L4-E 0.85 (10%).

Not checked: about eight of the fifteen items the brief asks for. The Figure 6 spectral description, the Figure 3 and Figure 4 schematic descriptions, and the Table 2 rows were checked only against the text layer, not the page image. The remaining Figure 5 numbers (L5-E self, L5-E to L4-E, L5-E to L2/3-E, L2/3-E to L4-I, L2/3-E to L5-E) are not confirmed.
