# Spiking and oscillation: family guide

## Scope

The family holds 26 papers in the collection, dated 1978 to 2025. Six are reviews: Carpenter and Grossberg 2009 (1.12.312), Bastos et al. 2012 (1.12.504), Grossberg 2013 (1.12.373), Grossberg 2021 (1.12.351), Grossberg 2025 (1.12.405) and Grossberg (1.12.390). Four have the kind theory-no-equations: Grossberg 2007 (1.12.320), Grossberg 2007 (1.12.344), Grossberg 1994 (1.12.487), a theory paper that prints no equations, and Bastos et al. 2020 (1.12.513), an experimental paper with no model. The other sixteen are model papers; Haeusler and Maass 2006 (1.12.562) is recorded as a model application. Grossberg is an author on 17 of the 26 papers.

Two papers print no year. Grossberg (1.12.390) is dated 2021 by the copyright line on its first page; the extracted text has no year. For Cao and Grossberg (1.12.438), the catalog gives 2012, and the text is dated in press after an October 2011 revision. For Yen and Finkel (1.12.480), the catalog gives 1997, and the PDF's subject field names NIPS; no year is printed on any page. Two more years differ between sources. Haeusler and Maass (1.12.562) is 2006 in the catalog, but two citing papers give 2007. Grossberg and Grunewald (1.12.494) is dated 1996 by its latest printed revision, against a catalog year of 1997.

Port verdicts in the records: 17 papers are partly ported, 5 have the verdict no and 4 are not-a-model. The four not-a-model papers are Grossberg 2007 (1.12.320), Grossberg 2007 (1.12.344), Grossberg 1994 (1.12.487) and Bastos et al. 2020 (1.12.513).

## How the models developed

Grossberg 1994 (1.12.487) is a qualitative account of 3-D vision (FACADE). It sets the shunting on-centre off-surround (p. 20), the CC loop and bipole cells (p. 28) and the habituative transmitter gate (p. 31) inside one circuit. Its oscillator simulations are Figures 25 and 26: Figure 25 pairs an uncoupled run (a) with a bipole-coupled run (b) for a single bar, and Figure 26 is a bipole-coupled double-bar run. Its equations are in the works it names, among them Grossberg and Mingolla 1985 (1.12.339, 1.12.360) and Grossberg and Todorović 1988 (1.12.469).

Grossberg 1978 (1.12.326) gives the earliest oscillator content in the family. Its excitatory and inhibitory populations with separate rates form an oscillating network (eqs 13 and 14, PDF p. 11), and a slower inhibitory response, or a broader on-centre relative to the off-surround, produces traveling waves (Section IX, PDF p. 12; Figures 12 and 13, PDF p. 12). The coupled-oscillator line starts with Grossberg and Grunewald 1996 (1.12.494). It couples Ellias-Grossberg fast-slow oscillators through bipole sums in a 64-position ring (p. 19), and it extends Grossberg and Somers 1991, which the title list does not hold. Pribe, Grossberg and Cohen 1997 (1.12.410) moves the two-channel interlimb oscillator to four channels, with arousal-dependent inhibitory couplings h_ij(I) (p. 7). Its companion, Grossberg, Pribe and Cohen 1997 (1.12.411), is in the collection. Li 1998 (1.12.470) and Yen and Finkel 1998 (1.12.495) move the oscillator into V1. Li has an excitatory-inhibitory pair (eqs 3.1 to 3.4, p. 7), colinear excitation and orthogonal inhibition (p. 11), and top-down control on the inhibitory cells (p. 21). Yen and Finkel use phase-coupled oscillators on G2 and H2 steerable filter outputs (p. 22).

Yazdanbakhsh and Grossberg 2004 (1.12.298) places the oscillators in the LAMINART layers 6, 4 and 2/3. Its layer 6 to layer 4 decision circuit is on PDF p. 7, its layer 2/3 bipole cells on PDF p. 16, and its forward Euler step is dt = 0.0002 s (PDF p. 17). The paper claims that a circuit with realistic axonal and synaptic delays resynchronizes without bipole grouping (PDF p. 10).

Spike timing comes next. Gorchetnikov, Versace and Hasselmo 2005 (1.12.262) gives a local STDP rule built from a conductance reduced to an alpha-type form and a piecewise linear action potential (PDF p. 2 to 3), with four gated decay forms (PDF p. 7 to 8). Gorchetnikov and Grossberg 2006 (1.12.310) applies a postsynaptically gated learning law (p. 17) in a spectral spacing model of dentate granule cells (p. 5). Haeusler and Maass 2006 (1.12.562) is not a Grossberg paper. It builds a conductance-based laminar circuit of about 560 neurons (p. 2) and tests linear readouts against controls (p. 8).

The LAMINART and SMART line follows. Grossberg 2007 (1.12.320) reviews ART, LAMINART and SMART. It describes the layer 2/3 to 6 to 4 loop (p. 5), the vigilance and category-generality account (p. 15), and the gamma and beta match and mismatch signatures (p. 18). Grossberg and Versace 2008 (1.12.348) gives SMART as 33 numbered equations, with the gamma-match and beta-mismatch states on pp. 2 and 20, gated STDP on pp. 11 and 29, and a nonspecific-thalamus burst with layer 5 bursting on p. 16. Léveillé, Versace and Grossberg 2010 (1.12.476) builds sLAMINART from Hodgkin-Huxley compartments. Its bipole grouping rests on a two-against-one interneuron balance (p. 13), and its Left and Right interneurons normalize each other by mutual inhibition (p. 31). Palma, Grossberg and Versace 2012 (1.12.530) carries a rate-based storage result to spiking pyramidal cells with three after-hyperpolarization currents (pp. 7 to 8). Acetylcholine is mapped onto those currents on p. 10. Grossberg 2007 (1.12.344) places the SMART thalamocortical account in the same laminar frame: gamma during match and beta during reset, with reset mediated by the deeper layers. It argues that balanced excitation and inhibition synchronize responses to inputs, and that the spike variability that balance explains may reflect mechanisms that stabilize development and learning.

Two papers from outside the Grossberg group concern cortical microcircuits that the family compares with its own. Potjans and Diesmann 2011 (1.12.531) wires an eight-population leaky integrate-and-fire column, with the i-specific feedback that the asynchronous state needs on p. 28. Bastos et al. 2012 (1.12.504) is a review that asks whether the canonical microcircuit's connectivity is what predictive coding requires. Its Equation 1 is on p. 23, Equation 2 on p. 29, and the laminar mapping on pp. 26 to 28.

Grossberg 2013 (1.12.373) restates four general equations (Eqs 1 to 4, p. 3) and the ART Matching Rule (p. 6) across the named architectures. Bastos et al. 2020 (1.12.513) gives the experimental counterpart: predictive routing in recordings from two macaques, with no model. Grossberg 2021 (1.12.351) argues that attention has several types, restates three equations and the Matching Rule (p. 18), and surveys LAMINART, SMART and related models. Grossberg 2021 (1.12.368) uses one learning law in a two-stage self-organizing map to learn grid cells and then place cells. Its Spectral Spacing gradient is on pp. 19 to 21, and its ART attentive matching from CA1 to MEC is on p. 8 and pp. 30 to 31.

Grossberg 2025 (1.12.405) is the last dated review. It argues that rate-based shunting models convert to spiking models without loss (pp. 14 to 15). It presents no new simulation of its own. Its simulation figures are Figure 3, the serial learning errors on p. 5, and Figure 11, the SMART diagram on p. 16, which is reprinted from Grossberg and Versace 2008 (1.12.348).

Cao and Grossberg (1.12.438, catalog 2012) converts the 3D LAMINART rate model of stereopsis to integrate-and-fire neurons (p. 34), with a 0.001 step (p. 15). Yen and Finkel (1.12.480, catalog 1997) is placed here by its catalog year. Neither the text nor the records say whether it is an earlier form of Yen and Finkel 1998 (1.12.495). Grossberg (1.12.390) is dated 2021 by the copyright line on PDF p. 1. It is an expository ART chapter whose matching-rule material is on PDF pp. 7 to 12.

## Mechanisms and where each is defined

The table gives the first definition in the family, by year, and the later papers that restate or use it. Where two sources date a first definition differently, the earlier date is used here.

| Mechanism | First defined | Restated or used |
|---|---|---|
| Shunting on-centre off-surround | Grossberg 1978 (1.12.326), eq. 3, PDF p. 5; Grossberg 1994 (1.12.487), p. 20; equation form in Pribe et al. 1997 (1.12.410), p. 4 | Yazdanbakhsh and Grossberg 2004 (1.12.298), p. 15; Palma et al. 2012 (1.12.530), eq 1; Grossberg 2013 (1.12.373), p. 6 |
| Bipole cells and long-range sums | Grossberg 1994 (1.12.487), p. 28 (CC loop and bipole cells) | Grossberg and Grunewald 1996 (1.12.494), p. 21; Yazdanbakhsh and Grossberg 2004 (1.12.298), p. 16; Léveillé et al. 2010 (1.12.476), p. 13; Cao and Grossberg (1.12.438), p. 39 |
| Habituative transmitter gate | Grossberg 1994 (1.12.487), p. 31 | Grossberg and Versace 2008 (1.12.348), pp. 17, 29; Grossberg 2013 (1.12.373), p. 3; Grossberg 2025 (1.12.405), p. 12; Grossberg (1.12.390), PDF pp. 26 to 27 |
| Gated steepest-descent LTM law | Grossberg 2013 (1.12.373), p. 3 | Grossberg 2021 (1.12.351), p. 5; Grossberg 2025 (1.12.405), p. 12; Grossberg (1.12.390), PDF pp. 17 to 18 |
| Gated STDP | Gorchetnikov et al. 2005 (1.12.262), eqs 22 to 27 (PDF pp. 6 to 8) | Gorchetnikov and Grossberg 2006 (1.12.310), p. 17; Grossberg and Versace 2008 (1.12.348), pp. 11, 29 |
| ART match, reset and search cycle | Grossberg 2007 (1.12.320), p. 11 | Grossberg 2013 (1.12.373), pp. 6, 8 (Matching Rule); Grossberg 2021 (1.12.351), p. 18; Grossberg 2025 (1.12.405), p. 17; Grossberg (1.12.390), PDF pp. 7 to 12 |
| Layer 6 to 4 feedback | Yazdanbakhsh and Grossberg 2004 (1.12.298), p. 6 (PDF p. 7) | Grossberg 2007 (1.12.320), p. 6; Grossberg and Versace 2008 (1.12.348), p. 8; Grossberg 2013 (1.12.373), p. 15; Grossberg (1.12.390), PDF pp. 47 to 49 |
| Gamma and beta as match and mismatch signatures | Grossberg 2007 (1.12.320), p. 18 | Grossberg and Versace 2008 (1.12.348), pp. 2, 20; Grossberg 2013 (1.12.373), p. 19; Grossberg 2021 (1.12.351), p. 26; Grossberg 2025 (1.12.405), p. 16 |
| Mismatch arousal and reset | Grossberg 2013 (1.12.373), p. 9 | Grossberg and Versace 2008 (1.12.348), pp. 6, 14 to 15 (nonspecific thalamic arousal) |
| Sigmoid signal with quenching threshold | Grossberg 1978 (1.12.326), Table I, PDF p. 6; Palma et al. 2012 (1.12.530), p. 6 | Grossberg 2025 (1.12.405), p. 20; Grossberg (1.12.390), PDF pp. 20 to 21 |
| Acetylcholine and AHP currents | Grossberg and Versace 2008 (1.12.348), p. 18 (cholinergic gate on AHP) | Palma et al. 2012 (1.12.530), p. 10 (ACh-to-AHP mapping); Grossberg 2021 (1.12.351), p. 27; Grossberg 2021 (1.12.368), pp. 33 to 35 (cholinergic vigilance control, not AHP currents); Grossberg (1.12.390), PDF pp. 52 to 54 |
| Spectral Spacing | Gorchetnikov and Grossberg 2006 (1.12.310), p. 5 | Grossberg 2021 (1.12.368), pp. 19 to 20; named in Grossberg 2013 (1.12.373) |
| Quadratic and integrate-and-fire spiking | Gorchetnikov and Grossberg 2006 (1.12.310), p. 18 | Cao and Grossberg (1.12.438), p. 34 (conductance-based integrate-and-fire membrane, exponential-decay spike) |
| Hodgkin-Huxley compartments | Grossberg and Versace 2008 (1.12.348), eqs 9 to 19 | Léveillé et al. 2010 (1.12.476), p. 28; Grossberg 2025 (1.12.405), p. 13 |
| Avalanche outstar sampling | Grossberg 2025 (1.12.405), p. 8 | Not used elsewhere in the family |

## Port state

The table gives each paper's verdict, what blocks a port, and where the missing pieces are. Works named in the last column are marked held when an entry in the title list matches the work by author and year, or by author and title where the printed year differs by up to three.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
|---|---|---|---|
| Grossberg 1978 (1.12.326) | partly | No numerical value for any parameter (A, B, C, D, E, epsilon, alpha, beta, D_x, D_y, b_ij, M, the threshold spread); signal functions f and g fixed only by shape and example forms; kernels C_ki and D_ki given only as C falling faster than D; no step size, integrator or grid for any simulation, and no numerical initial values; figure axes unnumbered | Grossberg 1973 (not held) for the signal-function results of Table I; numerical choices for each run, which the chapter does not give |
| Grossberg 1994 (1.12.487) | not-a-model | No equation on any of 74 pages; shunting constants, kernel widths, bipole gate, habituative law, FIDO gains, integration method | Grossberg 1987b, 1987c; Grossberg and Mingolla 1985 (held, 1.12.339, 1.12.360); Grossberg and Marshall 1989 (not held); Grossberg and Somers 1991 (not held); Grossberg and Todorović 1988 (held, 1.12.469) |
| Grossberg and Grunewald 1996 (1.12.494) | partly | Delta t of the TOJ runs given in words only; SOA grid absent; threshold search in words; Figure 11 initial values as ranges | Ellias and Grossberg 1975 (not held); Grossberg and Somers 1991 (not held); Maunsell and Gibson 1992 and Zack 1973 (not found). Integrator is fixed-step Runge-Kutta, H = 0.1 ms (PDF p. 21, printed p. 19) |
| Pribe, Grossberg and Cohen 1997 (1.12.410) | partly | h_ij(I) has no formula, and the product D_ij h_ij(I) has only the four-band schedule of Table 1; integration method and role of Delta t absent; arousal I has no fixed value | Grossberg, Pribe and Cohen 1997 Part I (held, 1.12.411) for the inhibitory coefficient ratio rule |
| Li 1998 (1.12.470) | partly | No integration method, time step, grid spacing or size, boundary handling or noise distribution; set S in A.6 undefined; Figure 5B inputs not given | Source of Figure 5B input strengths is named (edge detection on a photograph) but the values are not given |
| Yen and Finkel 1998 (1.12.495) | partly | No integrator or step; steerable filter scale and aspect ratio absent; index set of the phase sum; inhibition profile; Experiment 5 threshold and normalization | Freeman and Adelson 1991 (not found); values from the authors or a later source |
| Yazdanbakhsh and Grossberg 2004 (1.12.298) | partly | Summation half-width M absent from eqs 2, 4, 6; eq 5 sum printed as -B to +B while the appendix text gives nine cells each side; eta against eta+ | Raizada and Grossberg 2001 (held); Raizada and Grossberg 2003 (held as the technical-report forms 1.12.461, 1.12.500 and 1.12.528, printed 2001); Kandel et al. 1985, Bullier 2001, Schwartz 1977, Horton 1984, Roe et al. 1995 (not found) |
| Gorchetnikov et al. 2005 (1.12.262) | partly | gbar_s (eq 4) and V_theta (eq 14) absent; tau and spike model for Section 8; integrator; gated equivalence to Gerstner et al. 1999 stated but not shown | Gerstner et al. 1999 (not held); Grossberg 1974 and Oja 1982 for Table 1 (not held); Gorchetnikov and Hasselmo 2005 for the cell model (not held) |
| Gorchetnikov and Grossberg 2006 (1.12.310) | partly | Eq 8 time bounds empty when read literally; EC grid input in prose only; Now Print has no equation; 24 of 25 prewired weights absent; integrator | Gorchetnikov and Hasselmo 2005 (not held; 1.12.262 is Gorchetchnikov, Versace and Hasselmo 2005) for the cell model; Ermentrout and Kopell 1986 (not held) for the reduction |
| Haeusler and Maass 2006 (1.12.562) | no | Neuron equations, channel kinetics, reversal potentials, capacitance and threshold absent; background update in words; conductance means calibrated, not printed | Destexhe et al. 2001, Destexhe and Paré 1999, Traub and Miles 1991 (none held) |
| Grossberg 2007 (1.12.320) | not-a-model | No equations or simulations of its own; vigilance rho has no value | LAMINART (Raizada and Grossberg 2001, held); SMART (Grossberg and Versace 2007 and Versace and Grossberg 2005, 2006); ART (Carpenter and Grossberg 1987, held, 1.89.21); Vector Associative Map (Gaudiano and Grossberg 1991) |
| Grossberg 2007 (1.12.344) | not-a-model | No numbered or displayed equations on pages 1 to 25; no parameter values or table; no integration method or step; no kernel, weight, time constant or scale for any connection; the Figure 3 to 5 and LIST PARSE simulations are described only in cited articles | LAMINART equations in Raizada and Grossberg 2001 (held, 1.12.354); the 2003 forms (held as 1.12.461, 1.12.500, 1.12.528) print none; Grossberg and Raizada 2000 for Figures 3 to 5; Fazl et al. 2005 to 2007 for ARTSCAN; Grossberg and Pearson 2005, 2006 for LIST PARSE |
| Grossberg and Versace 2008 (1.12.348) | partly | gbar_jk, connection weights, learning rate, weight bounds, gbar_AHP, leak density, C_M, Gaussian mu and sigma, TRN gap junction absent; f_N(V_k) in eq 5 has no definition; E_L against E_leak; g_Ca 250 in text against 10 in Table 3 | Supplementary Table 4 (online); Hodgkin and Huxley 1952, Traub and Miles 2001, Destexhe 2000 (none held); no integrator named |
| Léveillé et al. 2010 (1.12.476) | partly | g_K, g_Na, E_K, E_Na absent; double-exponential constant p absent; integrator not named; eq 14 gives an axonal delay of 1 + 3|i - m| for hypercolumn offset |i - m|, and the Methods imply about 3 ms per hypercolumn (0.3 m/s over 1 mm); Figure 9 baseline; sign in eq 13 | Paper points to Tables 3 and 4, which do not print E_K or E_Na; Hodgkin and Huxley 1952, Traub and Miles 1991, Köhn and Wörgötter 1998 (not held); Yazdanbakhsh and Grossberg 2004 (held, 1.12.298) |
| Potjans and Diesmann 2011 (1.12.531) | partly | Sigma and C0 given as closed forms only; truncation thresholds absent; root-finder for eq 12 unnamed; linear and exact Delta differ; current-based spiking model, not a rate model | Binzegger et al. 2004 and Thomson et al. 2002 (not held); Haeusler and Maass 2007 (held as 1.12.562, dated 2006) |
| Bastos et al. 2012 (1.12.504) | partly | Forms of g and f absent; precision Pi; derivative operator D; time constants; integrator; weights for the two connections the scheme needs | Friston 2008 and 2010 (not held); Thomson et al. 2002 (not held); Haeusler and Maass 2007 (held, 1.12.562) |
| Palma et al. 2012 (1.12.530) | partly | A, B and tau of eq 1 absent; initial values of R and g_SD; eq 20 has a zero denominator as printed; no fixed step; temporal Gaussian width | Grossberg 1973 (not held); Palma et al. 2011 (not found); Grossberg and Versace 2008 (held, 1.12.348) for pyramidal parameters |
| Grossberg 2013 (1.12.373) | no | Eqs. (1) to (4) give the general model with symbols only; constants A, B, D, G, H, K, L, M and rho absent; signal functions f_k and g_k unspecified; no integrator | Fiala et al. 1996 (held, 1.12.409); Bhatt et al. 2007 (held, 1.12.359); Raizada and Grossberg 2001 (held); Grossberg and Versace 2008 (held, 1.12.348); Grossberg and Kazerounian 2011 (1.12.302 has the title); Brown et al. 2004 (held, 1.12.388, printed 2003); Grossberg and Pearson 2008 (held, 1.12.454) |
| Bastos et al. 2020 (1.12.513) | not-a-model | No circuit equations, unit model, weights, time constants, signed coupling or kernel; no simulation | Numerical values from a source that states them; the family gives none |
| Grossberg 2021 (1.12.351) | partly | Signal functions f_j, g_j, h_i unspecified; constants A_i to G_ji, H, K, L, M_k unvalued; inputs I_i and J_i unvalued; rho unvalued; no integrator | Grossberg 1968, 1969, 1973 (not held); Carpenter and Grossberg 1987 (held, 1.89.21); Carpenter et al. 1992 (held, 1.12.254 and 1.89.35); Grossberg and Versace 2008 (held, 1.12.348); dARTEX eq A5 (Bhatt et al. 2007, held, 1.12.359) |
| Grossberg 2021 (1.12.368) | partly | f and g given as symbols only; A, B, C, gamma, eta_m, lambda, mu_m and habituation rate unvalued; no integrator; stripe-cell ring, head-direction calibration and phase precession in prose only | Pilly and Grossberg 2012 (held, 1.12.357); Pilly and Grossberg 2013, 2014, Grossberg and Pilly 2012, 2014, Mhatre et al. 2012, Fortenberry et al. 2012 (not found); Gnadt and Grossberg 2008 (held, 1.12.328); Fiala et al. 1996 (held, 1.12.409) |
| Grossberg 2025 (1.12.405) | partly | A review with no circuit of its own; no constant values; signal functions and conductances unspecified; no integrator or network size | Cao and Grossberg 2012 for the conversion method (held, 1.12.438, undated in the title list); Grossberg 1968, 1973 (not held); Palma et al. 2012 (held, 1.12.530) |
| Grossberg (1.12.390) | no | Expository; M, eps and the quenching threshold unvalued; vigilance update rule in words; no integrator on 66 pages | Carpenter and Grossberg 1987 (held, 1.89.21); Carpenter et al. 1992 (held, 1.12.254 and 1.89.35); Grossberg and Versace 2008 (held, 1.12.348); Raizada and Grossberg 2001 (held); Bhatt et al. 2007 (held, 1.12.359); Zaki et al. 2003 eq 4 (not found) |
| Cao and Grossberg (1.12.438) | partly | Reversal potentials, membrane capacitance and leak in eq 1 absent; eps given only as much less than one; normalizing constants unvalued; integrator beyond a 0.001 step | Cao and Grossberg 2011, submitted (not found); Hodgkin 1964 and Grossberg 1973 (not held); Grossberg 1980 (held, 1.12.380) |
| Yen and Finkel (1.12.480) | no | Cell activity equation absent; w_ij formula absent; kappa, epsilon, delta, t_max unvalued; psi printed as an argument but used in no case; filter scale and oscillator frequency absent; no step or solver | Freeman and Adelson 1991 (not found) for the steerable basis and scale |

## What the family leans on

The works below are the earlier papers the family most often needs for equations or values. The last column says whether the title list holds the work under a matching author and year.

| Earlier work | Needed by | In the collection |
|---|---|---|
| Grossberg and Somers 1991 | 1.12.494, 1.12.298 | No |
| Grossberg and Marshall 1989 | 1.12.487 | No |
| Grossberg and Mingolla 1985 | 1.12.487, 1.12.298, 1.12.470 | Yes (1.12.339, 1.12.360) |
| Grossberg and Todorović 1988 | 1.12.487 | Yes (1.12.469) |
| Ellias and Grossberg 1975 | 1.12.494, 1.12.410, 1.12.530 | No |
| Hodgkin and Huxley 1952 | 1.12.410, 1.12.348, 1.12.476 | No |
| Traub and Miles 1991 or 2001 | 1.12.348, 1.12.476, 1.12.562 | No |
| Destexhe et al. 2001 | 1.12.562 | No |
| Gerstner et al. 1999 | 1.12.262 | No |
| Thomson et al. 2002 | 1.12.562, 1.12.531, 1.12.504 | No |
| Binzegger et al. 2004 | 1.12.531 | No |
| Friston 2008, 2010 | 1.12.504 | No |
| Ermentrout and Kopell 1986 | 1.12.310 | No |
| Grossberg 1968, 1973 | 1.12.405, 1.12.390, 1.12.351, 1.12.438, 1.12.530 | No |
| Carpenter and Grossberg 1987 | 1.12.320, 1.12.348, 1.12.351, 1.12.390, 1.12.530 | Yes (1.89.21) |
| Carpenter et al. 1992 | 1.12.390, 1.12.351 | Yes (1.12.254, 1.89.35) |
| Raizada and Grossberg 2001 | 1.12.298, 1.12.320, 1.12.476, 1.12.373, 1.12.390 | Yes (1.12.354, 1.12.461, 1.12.500, 1.12.528) |
| Raizada and Grossberg 2003 | 1.12.298, 1.12.348, 1.12.476 | Yes (1.12.461, 1.12.500, 1.12.528; technical-report forms printed 2001) |
| Grossberg and Versace 2008 | 1.12.476, 1.12.530, 1.12.373, 1.12.351, 1.12.390, 1.12.405 | Yes (1.12.348) |
| Gorchetnikov et al. 2005 | 1.12.310, 1.12.348 | Yes (1.12.262) |
| Yazdanbakhsh and Grossberg 2004 | 1.12.476, 1.12.390 | Yes (1.12.298) |
| Grossberg, Pribe and Cohen 1997 Part I | 1.12.410 | Yes (1.12.411) |
| Palma et al. 2012 | 1.12.405 | Yes (1.12.530) |
| Bhatt et al. 2007 | 1.12.373, 1.12.390, 1.12.351 | Yes (1.12.359) |
| Fiala et al. 1996 | 1.12.373, 1.12.368 | Yes (1.12.409) |
| Gnadt and Grossberg 2008 | 1.12.368 | Yes (1.12.328) |
| Pilly and Grossberg 2012 | 1.12.368, 1.12.351 | Yes (1.12.357) |
| Pilly and Grossberg 2013, 2014; Grossberg and Pilly 2012, 2014; Mhatre et al. 2012 | 1.12.368, 1.12.405 | No (Grossberg and Pilly 2012 may be 1.12.357 with the authors in the other order; not confirmed) |
| Cao and Grossberg 2011, 2012 | 1.12.438, 1.12.405 | No, apart from 1.12.438 itself |
| Zaki et al. 2003 | 1.12.390, 1.12.373 | No |
| Freeman and Adelson 1991 | 1.12.480 | No |
| Maunsell and Gibson 1992; Zack 1973 | 1.12.494 | No |

Where a work is held, the title list entry matches it by author and year, or by author and title where the printed year differs by up to three. The search did not cover every alternative spelling.

## Corrections and disagreements between papers

On closure, Yen and Finkel 1998 (1.12.495) simulates pop-out at closure in Experiment 4, while Li 1998 (1.12.470, section 4.3) says the closure effect is much weaker than psychophysics suggests. Within Yen and Finkel 1998 (1.12.495), the text says closed chains synchronize at larger separations (p. 12), but the reported ratios put the closed value below the open value. The Figure 3 caption of Yen and Finkel (1.12.480, p. 5) says the salience of open contours increases monotonically as elements are added, and its plotted points fall from about 83 at seven elements to about 77 at eight.

On the role of oscillation, Grossberg and Grunewald 1996 (1.12.494) reads synchrony as perceptual framing. Li 1998 (1.12.470) says the oscillation may be an epiphenomenon and suggests it could carry feature-linking information. Yen and Finkel 1998 (1.12.495) defines salience as an unweighted linear sum and says that a more realistic mechanism, such as relaxation oscillators, would give a sharper transition (p. 15).

On predicted laminar rhythms, Bastos et al. 2012 (1.12.504, pp. 29 to 31) predicts superficial cells carry more gamma and deep cells more beta. Bastos et al. 2020 (1.12.513, pp. 5, 16) reports superficial gamma with deep alpha and beta, and reads this as support for predictive routing. On beta by layer, Grossberg 2007 (1.12.320, p. 19) predicts that deep layers may express beta more often than superficial ones. Grossberg and Versace 2008 (1.12.348) says the layer difference may reflect temporal averaging.

On the frequency bands, Grossberg and Versace 2008 (1.12.348) gives beta as 4 to 20 Hz in the introduction, 12 to 30 Hz in Section 2.10, and 8 to 20 Hz in the Figure 14 caption. Bastos et al. 2020 (1.12.513) gives high beta as 20 to 27 Hz in Results (p. 5) and 22 to 28 Hz in the violation section (p. 7).

On reduction, Grossberg 2025 (1.12.405, pp. 14 to 15) reports Cao and Grossberg's claim that every shunting model converts to a spiking model with at least the same explanatory range. Cao and Grossberg (1.12.438) reports qualitative agreement with 18 psychophysical experiments, and says the obligate property is hard to implement with spikes.

On predictive coding, Grossberg (1.12.390, PDF p. 12) states that Bayesian predictive coding models have not been supported by experiment. The family's other paper on predictive coding, Bastos et al. 2012 (1.12.504), maps the four lines of generalised predictive coding onto the laminar populations of a canonical microcircuit.
On the SMART prediction, Grossberg 2025 (1.12.405, p. 17) says several labs confirmed the gamma and beta prediction soon after it was made. This guide does not check that claim against the other papers.

On Bonnevie et al. 2013, Grossberg 2021 (1.12.368, p. 31) says that model is incompatible with other data and seems incorrect in its present form. Bonnevie et al. is not found in the title list.

Within Palma et al. 2012 (1.12.530), the threshold rule on p. 5 agrees in sign with the threshold unit change on p. 16, read in reverse. The slope rule on p. 5 does not: the mAHP and sAHP signs are opposite to the slope unit change on p. 16. The sAHP increase from 0.2 to 0.6 pS on p. 16 has the sign of that slope unit change, so it conflicts with p. 5 as well. The text does not settle the source of the conflict.

## Open points

The record rates Grossberg 2013 (1.12.373) as no, and the same record says no named model has its full equations printed. This guide follows that rating and gives that reason.

Whether Versace et al. 2008, named in Léveillé et al. 2010 (1.12.476), is the same paper as Grossberg and Versace 2008 (1.12.348) is not settled.

Grossberg 2025 (1.12.405) cites both Palma, Versace and Grossberg (2012) and Palma, Grossberg and Versace (2012). The reference list of Palma et al. 2012 (1.12.530) gives the authors as Palma, Grossberg and Versace, so the two forms are probably one paper cited with different author order. This is not confirmed.

The catalog gives 2006 for Haeusler and Maass (1.12.562). Potjans and Diesmann (1.12.531) and Bastos et al. (1.12.504) both cite 2007. Which year is correct is not settled here.

Potjans and Diesmann (1.12.531) is recorded under a title and year that do not match the supplied PDF. The PDF is arXiv:1106.5678v1 (June 2011). The catalog gives 2014 and a different title. The journal is not named in the extracted text.

Yen and Finkel (1.12.480) and Yen and Finkel 1998 (1.12.495) cover the same model. Whether 1.12.480 is an earlier version of 1.12.495 is not settled.

The extracted text of Grossberg (1.12.390) has no byline, year or publisher. The page-1 text layer gives Grossberg as author, Oxford University Press as publisher, a DOI and a 2021 copyright line, and the running head is read from the page image.

Cao and Grossberg (1.12.438) is dated 2012 by the catalog. Its text is dated in press after an October 2011 revision. The binocular simple-cell analysis it relies on, Cao and Grossberg 2011, is cited as submitted and is not found in the title list.

Grossberg and Grunewald (1.12.494) has a printed revision date of 1996, and the catalog gives 1997. Watanabe is cited as 2003 in one place and 2001 in another in Grossberg 2007 (1.12.320).

Several papers contain their own internal conflicts, which the text does not settle. These include the hypercolumn delay in Léveillé et al. 2010 (1.12.476), 4 ms in eq 14 and 3 ms in Methods; the Figure 9 baseline of Léveillé et al. 2010 (1.12.476), 0.0408 nA in the caption and 0.048 nA in the text; the session count in Bastos et al. 2020 (1.12.513), 65 in the Figure 1B caption and 71 in Results; and the sign of the Gaussian exponent in eq 13 of Léveillé et al. 2010 (1.12.476), printed positive.

Bipole cells are first defined in Grossberg 1994 (1.12.487, p. 28). Spectral Spacing is first defined in Gorchetnikov and Grossberg 2006 (1.12.310, p. 5). The integrate-and-fire spike model is defined in Gorchetnikov and Grossberg 2006 (1.12.310, p. 18), before Cao and Grossberg (1.12.438, p. 34).

## Bearing on lamina

The table sets each package against the family papers that touch it.

| Package | Family papers that touch it | What they bring and what blocks a port |
|---|---|---|
| kernel | Grossberg 1994 (1.12.487), p. 20; Pribe et al. 1997 (1.12.410), p. 4; Grossberg 2013 (1.12.373), p. 3; Palma et al. 2012 (1.12.530), eq 1; Grossberg 2025 (1.12.405), pp. 10 to 11; Grossberg (1.12.390), shunting STM | Shunting on-centre off-surround and the shunting STM equations. None of the constants is printed in the review papers, and 1.12.530 leaves A, B and tau unvalued. |
| pathway | Habituative gate, Grossberg 1994 (1.12.487), p. 31, and Grossberg and Versace 2008 (1.12.348), pp. 17, 29; gated STDP, Gorchetnikov et al. 2005 (1.12.262), eqs 22 to 27; bipoles, Grossberg and Grunewald 1996 (1.12.494), p. 21, Yazdanbakhsh and Grossberg 2004 (1.12.298), p. 16; AHP modulation, Palma et al. 2012 (1.12.530), p. 8 | Habituative and gated learning forms are the pathway terms most often defined. The gated STDP curves of 1.12.262 are found by simulation only, and the gated equivalence to Gerstner et al. 1999 is not shown. |
| layer | Yazdanbakhsh and Grossberg 2004 (1.12.298), layers 6, 4 and 2/3; Grossberg and Versace 2008 (1.12.348), layer 6I onto layer 4 (p. 6) and layer 5 bursting (p. 16); Léveillé et al. 2010 (1.12.476), layer 2/3 compartments; Cao and Grossberg (1.12.438), layers of the 3D model; Bastos et al. 2012 (1.12.504), canonical microcircuit | Layer roles and the 6 to 4 to 2/3 loop. The laminar ring of 1.12.298 is one-dimensional, and the conductances of 1.12.348 are not printed. |
| cartword | Grossberg 2013 (1.12.373), cARTWORD and ARTWORD, Figure 17; Grossberg (1.12.390), named model | The masking levels for cARTWORD are not printed in 1.12.373, so no port of the masking field is possible from this family. |
| listparse | Grossberg 2013 (1.12.373), LIST PARSE, Figure 13; Grossberg (1.12.390), named model | The Figure 13 caption gives layers 4 and 6, while the page image gives 4 and 5/6. The LIST PARSE constants are not in the family. |
| kg14 | None names KG14. The masking field of Grossberg 2013 (1.12.373), p. 37, is the nearest entry | The masking field has no printed levels in this family, so the family gives no port for kg14. |
| laminart | Yazdanbakhsh and Grossberg 2004 (1.12.298), partly; Léveillé et al. 2010 (1.12.476), partly; Cao and Grossberg (1.12.438), partly, as 3D sLAMINART; Grossberg 2007 (1.12.320), theory paper with no equations | The LAMINART circuit's own equations are in Raizada and Grossberg 2001 (held, 1.12.354). The 2003 paper is held only as the technical-report forms 1.12.461, 1.12.500 and 1.12.528, printed 2001, and those forms print no equations. The family does not print them. |
| lightness | Grossberg 1994 (1.12.487), FCS brightness, no equations; Cao and Grossberg (1.12.438), achromatic lightness only (p. 11), on a 30 by 60 grid except Figures 15 and 19 (p. 15) | The family does not give the lightness front end's own equations. |
| fillingin | Grossberg 1994 (1.12.487), FIDO and double-opponent gains, not printed; Cao and Grossberg (1.12.438), boundary-gated filling-in with a habituating gate, pp. 41 to 42 | The filling-in constant eps is given only as much less than one in 1.12.438 (eqs 31, 32, 44). |
| match | Grossberg 2007 (1.12.320), match, reset and search cycle, p. 11; Grossberg 2013 (1.12.373), Matching Rule, p. 6; Grossberg 2021 (1.12.351), p. 18; Grossberg (1.12.390), PDF pp. 7 to 12 | The ART match, reset and search cycle is described in verbal and schematic form. The vigilance rho has no printed value in 1.12.320, 1.12.373 or 1.12.351. |
| learning | Gorchetnikov et al. 2005 (1.12.262); Gorchetnikov and Grossberg 2006 (1.12.310), gated learning law p. 17; Grossberg 2021 (1.12.368), one learning law, with A, B, C, gamma, eta_m and lambda not printed (p. 22); Grossberg (1.12.390), instar and outstar PDF pp. 16 to 17 | The learning forms are the most portable items in the family, but the window parameters A+, A-, tau+, tau-, s* of 1.12.262 have no printed values, and neither does the learning rate of 1.12.348. Figure 3 of 1.12.262 prints A, C and tau for normalized parameters only. |

## Papers in the family, by year

1978 Grossberg (1.12.326)
1994 Grossberg (1.12.487)
1996 Grossberg and Grunewald (1.12.494)
1997 Pribe, Grossberg and Cohen (1.12.410)
1998 Li (1.12.470)
1998 Yen and Finkel (1.12.495)
2004 Yazdanbakhsh and Grossberg (1.12.298)
2005 Gorchetnikov, Versace and Hasselmo (1.12.262)
2006 Gorchetnikov and Grossberg (1.12.310)
2006 Haeusler and Maass (1.12.562)
2007 Grossberg (1.12.320)
2007 Grossberg (1.12.344)
2008 Grossberg and Versace (1.12.348)
2010 Léveillé, Versace and Grossberg (1.12.476)
2011 Potjans and Diesmann (1.12.531)
2012 Bastos, Usrey, Adams, Mangun, Fries and Friston (1.12.504)
2012 Palma, Grossberg and Versace (1.12.530)
2013 Grossberg (1.12.373)
2020 Bastos, Lundqvist, Waite, Kopell and Miller (1.12.513)
2021 Grossberg (1.12.351)
2021 Grossberg (1.12.368)
2021 Grossberg (1.12.390)
2025 Grossberg (1.12.405)
Catalog 2012, year not printed: Cao and Grossberg (1.12.438)
Catalog 1997, year not printed: Yen and Finkel (1.12.480)
