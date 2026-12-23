# Neuroscience data: family guide

## Scope

The family holds 36 papers. All 36 are dated, from Bullock and Grossberg 1988 (1.89.1) to Grossberg's chapter (1.12.390), 2021; the chapter's year is on its page-1 copyright line and not in its indexed text. By kind, 14 are experimental papers (among them Field, Hayes and Hess 1993, 1.12.492), 9 are models, 5 are reviews, and 8 are theory papers with no equations (among them Clark 2013, 1.12.393, and Shipp 2016, 1.12.509). Eleven papers have a port verdict of partly, three of no (Doerig et al. 2020, 1.12.529; Field, Hayes and Hess 1993, 1.12.492; and Grossberg, 1.12.390), and 22 are not-a-model. None is ready to port.

The family covers three topics that meet across its papers. The first is V1 context effects on single units and psychophysics: surround suppression, collinear facilitation, cross-orientation and object-based modulation. The second is attention and grouping as computation: biased competition, normalization, probabilistic inference over contours. The third is recurrence and laminar circuitry in cortex and in deep networks, from 2004 onward. Speech (Guenther and Vladusich 2012, 1.89.37), serial order in prefrontal cortex (Averbeck et al. 2002, 1.89.4) and semantic attributes (Binder et al. 2016, 1.89.36) sit at the edge of this and are included because the family tags them.

## How the models developed

The earliest model is the VITE model of Bullock and Grossberg 1988 (1.89.1). A difference vector integrates toward a target under a GO gate, with opponent agonist and antagonist channels and gated dipole rebound (pp. 42 to 44). Its passive update circuit (PUP) has equations (A45 and A46, p. 75) but no simulation. Its inflow signal and several PUP constants are not printed.

From 1992 to 1998 a set of V1 experiments fixes the phenomena that later models try to explain. Knierim and Van Essen 1992 (1.12.445) reports texture surround suppression of about 34 percent on average (p. 4) and an orientation-contrast advantage in 39 of 122 cells (p. 5). Polat and Sagi 1993 (1.12.496) maps suppression within about two wavelengths and facilitation out to about ten (p. 1). Kapadia et al. 1995 (1.12.446) adds collinear flank facilitation in V1 and postulates long-range horizontal connections as its substrate (PDF p. 11). Sillito et al. 1995 (1.12.449) adds cross-orientation surround effects (p. 1), Polat et al. 1998 (1.12.443) adds a switch that depends on each cell's contrast threshold (PDF p. 3), and Roelfsema et al. 1998 (1.12.444) adds an object-based enhancement in V1 whose population latency is 235 ms (PDF p. 2). Dresp and Grossberg 1997 (1.12.474) tests collinear grouping across contrast polarity with a subthreshold line flashed in the gap between inducers: facilitation appears only where the line half matches the nearest inducer's polarity, and not with alternating-polarity inducers (pp. 6 and 7), and longer inducers help at a 1 deg gap but not at 2.5 deg (p. 8). None of these papers builds a model with fitted constants.

Desimone and Duncan 1995 (1.12.573) states the biased competition account in words, with no equations (the account on PDF p. 1; its seven numbered conclusions on PDF pp. 12 and 13). Carpenter and Milenova 2000 (1.12.259) reviews the ART and ARTMAP family, with match and reset defined at p. 2 and dART claimed without numbers.

Four papers from 2000 to 2004 move to explicit inference or geometry. Geisler et al. 2001 (1.12.569) derives a binding rule from image statistics and reaches r = 0.87 against observed human accuracy for the absolute-statistics rule (p. 8), and r = 0.89 for the Bayesian rule, whose psychophysical predictions the paper does not show (p. 8). Lee and Mumford 2003 (1.12.512) proposes hierarchical Bayesian inference with particle filtering, without a simulation. Ben-Shahar and Zucker 2004 (1.12.475) builds a curvature projection model with numbered equations (eq. 3 on p. 9 defines the tangential and normal curvatures) and reproduces the pooled horizontal connection statistics (p. 13). Douglas and Martin 2004 (1.12.503) ends with a verbal selection model through horizontal smooth cells (pp. 23 to 25).

Lee and Maunsell 2009 (1.12.510) is the first model in the family where attention acts inside the normalization. The attention term beta scales the normalization slope of the attended stimulus (p. 3), and the paper reports a correlation of 0.76 across 25 MT neurons (p. 8). Potjans and Diesmann 2011 (1.12.531) is the first full spiking circuit: 77,169 current-based leaky integrate-and-fire neurons in eight populations (sizes in Table 3, PDF p. 12; the sum is not printed) plus a 902-cell thalamic input population, with a 0.1 ms NEST step (PDF p. 13). Ernst et al. 2012 (1.12.478) fits four parameters of a normative contour model to human data (pp. 9 and 12). Guenther and Vladusich 2012 (1.89.37) describes the DIVA model with no equations and refers its computations to Guenther et al. 2006. Bastos et al. 2012 (1.12.504) is a review that maps the variables of generalised predictive coding onto laminar populations; its two numbered equations (eq. 1 on p. 23, eq. 2 on p. 29) do not give the forms of the nonlinear functions g and f or a value for precision.

The 2013 to 2017 papers are largely data or verbal. Clark 2013 (1.12.393) sets out action-oriented predictive processing with no simulation of its own. Chen et al. 2014 (1.12.560), Poort et al. 2016 (1.12.511), Roelfsema and de Lange 2016 (1.12.570), Binder et al. 2016 (1.89.36) and van Kerkoerle et al. 2017 (1.12.514) add timing and laminar constraints or a verbal componential account. Binder et al. 2016 gives 65 attributes and a multiplicative illustration (p. 36), but no executable model. Shipp 2016 (1.12.509) proposes a provisional laminar template for one mid-tier visual area, with expectation, error and precision units assigned to pyramidal subclasses and Martinotti (SST) cells proposed for the negative feedback loop (Figure 3, p. 6). It prints no equation and no parameter value; its Figure 1 caption defers the dynamics to Equation A3 of Kanai et al. 2015, which the paper does not reprint (p. 4).

From 2019, deep recurrent networks enter the family. Kietzmann et al. 2019 (1.12.517) trains BLT networks with representational distance learning on 141,000 images and reports that they track regional dynamics better than ramping feedforward networks (p. 10). Kubilius et al. 2019 (1.12.521) introduces CORnet-S, a four-area shallow recurrent network, which scores 0.471 on Brain-Score (Table 1, PDF p. 13), and finds recurrence within blocks to be the main predictor among its variants (p. 8). Kar et al. 2019 (1.12.523) supplies the IT timing data against which these networks are read (p. 6).

The last papers, from 2020, use these targets for different claims. Bastos et al. 2020 (1.12.513) proposes Predictive Routing from recordings alone (p. 16). Doerig et al. 2020 (1.12.529) trains capsule networks and reports reproduction of crowding and uncrowding, with a few exceptions (p. 5). van Bergen and Kriegeskorte 2020 (1.12.534) is a review arguing that recurrence should be central to vision models; its speed-accuracy and feedback arguments are on pp. 4 and 5. Grossberg's 2021 chapter (1.12.390) states the ART Matching Rule (PDF pp. 7 to 9) and reviews LAMINART, SMART and LIST PARSE without numbered equations.

## Mechanisms and where each is defined

The table lists mechanisms that more than one paper in the family uses. Each row gives the first definition in the family, with its tumbler and page, and the later papers that use the same mechanism.

| Mechanism | First defined | Recurs in |
| --- | --- | --- |
| Opponent channels and gated dipole rebound | Bullock and Grossberg 1988 (1.89.1), pp. 42 to 44 | Grossberg (1.12.390), gated dipole fields, PDF pp. 26 to 27 |
| Surround suppression | Knierim and Van Essen 1992 (1.12.445), p. 4 | Polat and Sagi 1993 (1.12.496), p. 6; Sillito et al. 1995 (1.12.449), p. 1; Kapadia et al. 1995 (1.12.446), PDF p. 10; Desimone and Duncan 1995 (1.12.573), page not confirmed; Polat et al. 1998 (1.12.443), PDF pp. 2 to 3 |
| Facilitation from a flank outside the centre | Polat and Sagi 1993 (1.12.496), pp. 1 and 5 | Kapadia et al. 1995 (1.12.446), PDF p. 3; Polat et al. 1998 (1.12.443), PDF pp. 2 to 3 |
| Long-range horizontal connections | Knierim and Van Essen 1992 (1.12.445), p. 17, as one candidate route | Kapadia et al. 1995 (1.12.446), PDF p. 11, which names them as the postulated substrate; Roelfsema et al. 1998 (1.12.444), as a conjecture; Chen et al. 2014 (1.12.560), PDF p. 10; Roelfsema and de Lange 2016 (1.12.570), p. 8 |
| Winner-take-all selection | Knierim and Van Essen 1992 (1.12.445), p. 16, a hypothetical attention control mechanism that responds to hot spots of overall activity | Douglas and Martin 2004 (1.12.503), pp. 23 to 25, as soft selection through horizontal smooth cells |
| Divisive normalization with attention | Lee and Maunsell 2009 (1.12.510), p. 3 | Van Bergen and Kriegeskorte 2020 (1.12.534), p. 8, which lists divisive normalization among recurrent mechanisms |
| Biased competition | Desimone and Duncan 1995 (1.12.573), PDF pp. 1, 12 and 13 | Lee and Mumford 2003 (1.12.512), which argues for biased inference instead; Lee and Maunsell 2009 (1.12.510), which says the correlation is one biased competition cannot explain |
| Explaining away and prediction error | Lee and Mumford 2003 (1.12.512), p. 12 | Clark 2013 (1.12.393), p. 7, with a duplex architecture of representation and error units; Bastos et al. 2020 (1.12.513), p. 13, which says no dedicated error circuit is needed |
| Feedback enhancement with ground suppression | Poort et al. 2016 (1.12.511), pp. 10 and 11 | Chen et al. 2014 (1.12.560), PDF p. 10, under other names; Roelfsema and de Lange 2016 (1.12.570), p. 18, as labelling by enhanced activity |
| Recurrent block reuse | Kubilius et al. 2019 (1.12.521), p. 3 | Kar et al. 2019 (1.12.523), as a comparison class |
| Representational distance learning | Kietzmann et al. 2019 (1.12.517), p. 22 | No other paper in the family |
| Granger influence | Kietzmann et al. 2019 (1.12.517), p. 17, on representational dissimilarity | Bastos et al. 2020 (1.12.513), p. 11, a spectral Granger measure on spikes and LFP |
| Routing by agreement | Sabour et al. 2017 (1.12.535), outside the family's own text | Doerig et al. 2020 (1.12.529), p. 4 |
| ART match and memory search | Carpenter and Milenova 2000 (1.12.259), p. 2 | Grossberg (1.12.390), ART Matching Rule at PDF pp. 7 to 9 and vigilance at PDF pp. 36 to 38; the chapter is dated 2021 on its page-1 copyright line |
| Serial position as representation strength | Averbeck et al. 2002 (1.89.4), pp. 3 and 4 | No other paper in the family |
| Attention as gain on error units | Clark 2013 (1.12.393), p. 58 | No other paper in the family |

## Port state

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Bullock and Grossberg 1988 (1.89.1) | partly | Inflow signal I and its scale; PUP constants beta, gamma, delta, epsilon and Gp; antagonist channel equations exist only as prose and a schematic; no integration method | Grossberg and Kuperstein 1986, not in the collection, is said to share the PUP mechanisms (p. 77); Fitts 1954 and Fitts and Peterson 1964 for the Fitts' law form |
| Knierim and Van Essen 1992 (1.12.445) | not-a-model | No surround kernel, weighting or signal form; circuit for the hot spot is verbal | A kernel and stimulus geometry from another model or dataset |
| Polat and Sagi 1993 (1.12.496) | not-a-model | No interaction kernel, weights or gain function; the feedforward weighting function is given only in words (p. 6) | A kernel form, and a map from kernel to threshold |
| Kapadia et al. 1995 (1.12.446) | not-a-model | Only equation is a scoring correction; no circuit, kernel or coupling | A circuit chosen by the modeller |
| Sillito et al. 1995 (1.12.449) | not-a-model | No circuit wiring, connection signs or kernels; the two surround routes are described in words only; figure values not tabulated | Cross-orientation network specification from elsewhere |
| Desimone and Duncan 1995 (1.12.573) | not-a-model | No equations, weights or gating form | Equations written from the qualitative constraints; the gating class is left open |
| Dresp and Grossberg 1997 (1.12.474) | not-a-model | No kernel, weight, magnitude, gain or threshold is printed for any stage; no time step or integration method | Circuit equations and values from Grossberg and Mingolla 1985a,b and Cohen and Grossberg 1984, which the paper cites for them |
| Polat et al. 1998 (1.12.443) | not-a-model | Nonlinearity and inhibitory share have no quantities | Circuit parameters from another source |
| Roelfsema et al. 1998 (1.12.444) | not-a-model | No circuit, constant or step | A horizontal-connection circuit from elsewhere; per-site traces from the figures |
| Carpenter and Milenova 2000 (1.12.259) | not-a-model | No dART equations, vigilance, learning rate or threshold values | Carpenter 1997 (dART), reference [11], which the paper itself points to for the dART equations |
| Geisler et al. 2001 (1.12.569) | partly | Histogram values only as colour; tolerance function behind sigma has no formula; E50 has no number | Co-occurrence histograms from the authors or from recomputation on the 20 images |
| Averbeck et al. 2002 (1.89.4) | not-a-model | No circuit; discriminant functions and per-bin outputs not printed | Figure 2, Figure 3 and Figure 4 curves from the page images |
| Lee and Mumford 2003 (1.12.512) | partly | Potential forms and values must be learned; no particle count, resampling rule or normalizer values | Learned potentials and a particle count from elsewhere; a mapping of messages to cells |
| Ben-Shahar and Zucker 2004 (1.12.475) | partly | Sigma is a variance in the text and an s.d. of 35 degrees in captions; curvature class values for 3, 5 and 7 classes not printed | Parent and Zucker 1989, Zucker et al. 1989, Ben-Shahar and Zucker 2003b and O'Neill 1966, none verified as in the collection |
| Douglas and Martin 2004 (1.12.503) | not-a-model | Dendritic transfer, selection equations, gains, weights and time constants absent | Maass 2000, Riesenhuber and Poggio 1999 (1.12.575, in collection) and Yuille and Geiger 2003 for a selection law |
| Lee and Maunsell 2009 (1.12.510) | partly | Per-cell u, s, alpha and beta not tabulated; constants of the tuning fits not given; optimizer not named | Fitted parameters; Carandini et al. 1997, Britten and Heuer 1999 and Albrecht and Hamilton 1982 for the base equations |
| Thomson 2010 (1.12.515) | not-a-model | No model, simulation or time constants; connection probabilities in words | Facilitation and depression kinetics; Bremaud et al. 2007 fit values; Emri et al. 2003 |
| Potjans and Diesmann 2011 (1.12.531) | partly | sigma and C0 closed forms only; Gaussian truncation thresholds missing; eq. (12) has no root-finder | Binzegger et al. 2004 connection probabilities and Binzegger et al. 2007 cluster counts; Thomson et al. 2002; NEST grid-solver update scheme |
| Ernst et al. 2012 (1.12.478) | partly | Units of sigma_alpha and sigma_beta not printed; read-out formula gives 180 ms at N = 10, not 200 ms; edge sampling grid missing | Units of sigma; edge placement rule; read-out time per SOA |
| Bastos et al. 2012 (1.12.504) | partly | Forms of g and f, precision Pi, the derivative operator D, the weights of the two connections missing from Haeusler and Maass (2007), time constants, the time step and the integration method are not printed | Friston 2008 and 2010 for g, f and precision; Thomson et al. 2002 and Haeusler and Maass 2007 for connection strengths and probabilities |
| Guenther and Vladusich 2012 (1.89.37) | not-a-model | No gains, time constants, learning rates or weight values; synaptic weights are named without values; no integration step | Guenther et al. 2006 for the equations; Guenther et al. 1998 for babbling |
| Clark 2013 (1.12.393) | not-a-model | No equations, gains, layer sizes or learning rule; free-energy formula not printed | Friston 2009, 2010, Friston and Stephan 2007; Rao and Ballard 1999 (1.12.574) |
| Chen et al. 2014 (1.12.560) | not-a-model | No state equations or kernels; feedback pathway not measured | A published V1-V4 model built from its own equations |
| Poort et al. 2016 (1.12.511) | not-a-model | No model or displayed dynamics; fitted latency and sink constants unreported; CSD conversion factor missing | Feedback strength, lateral kernels, MUA-to-rate mapping |
| Roelfsema and de Lange 2016 (1.12.570) | not-a-model | Inhibition and feedback given as signs without magnitudes or forms | Wimmer et al. 2015 network equations; Lorteije et al. 2015 rates |
| Binder et al. 2016 (1.89.36) | not-a-model | No integrator or update rule; context activation and combination rules not given; no rating-to-activation map | Word-level rating means, in supplemental files not in the PDF |
| Shipp 2016 (1.12.509) | not-a-model | No numbered or displayed equation; no kernel, weight, gain, time constant or nonlinearity; the non-linear backward transform and the precision gain have no stated form | Kanai et al. 2015, Equation A3, which the Figure 1 caption cites; a parameterised precision gain and backward transform from a later model paper |
| van Kerkoerle et al. 2017 (1.12.514) | not-a-model | No model equations; the one displayed equation is the three-point CSD second difference, and the paper prints recording constants, not model constants | A V1 layer 4C, 6, 2/3 and 5 circuit with its feedback parameters |
| Kietzmann et al. 2019 (1.12.517) | partly | Batch size, dropout keep probabilities, weight initialisation, normalisation scale, exact time step (about 5 ms per network step, read from figure labels), readout size and jitter magnitudes not printed | Cichy et al. 2014 MEG data set and the RDL61 image set, neither supplied |
| Kubilius et al. 2019 (1.12.521) | partly | Channel widths, skip-connection placement, pooling beyond stride 2, padding, trunk initialisation not printed; discrete-time and nonspiking | Released model code and Brain-Score platform code |
| Kar et al. 2019 (1.12.523) | partly | Decoder regularisation lambda, PLS offset and weights, Levenberg-Marquardt settings absent; CORnet equations not reproduced | Kubilius et al. 2018 (CORnet), held as 1.12.521 (same title, dated 2019 in the title list); refit of the decoder |
| Bastos et al. 2020 (1.12.513) | not-a-model | No unit rate equation, weights, time constants or signed coupling for alpha and beta to gamma inhibition | Numerical values from a source that states them; a circuit implementation |
| Doerig et al. 2020 (1.12.529) | no | Margin constants m+, m- and lambda; capsule dimension; convolution sizes; decoder widths; S1 Appendix Table A missing | Sabour et al. 2017 for the margins; the S1 Appendix and the authors' code |
| van Bergen and Kriegeskorte 2020 (1.12.534) | not-a-model | No new model or data set, and no fitted parameters; recurrent equations only in an inline factorisation (p. 10) | Spoerer et al. 2020 threshold network; Kalman, hGRU and RCN from their own papers |
| Grossberg (1.12.390) | no | Shunting constants, sigmoid parameters, M, eps, quenching threshold, vigilance update rule, arousal constants all unprinted | Carpenter and Grossberg 1987a (1.89.21); Carpenter et al. 1992 (1.12.254); Grossberg and Versace 2008 (1.12.348); Raizada and Grossberg 2001; Bhatt et al. 2007 (1.12.359) |

## What the family leans on

Five earlier works are needed most often for equations or values. Each is listed with what the collection holds about it.

Friston 2009 and 2010, and Friston and Stephan 2007, supply the free-energy and precision formulas that Clark 2013 (1.12.393) omits. None of them is in the collection. Carpenter and Grossberg 1987a (ART 1) supplies the match and reset equations that the Grossberg chapter (1.12.390) and Carpenter and Milenova 2000 (1.12.259) use without printing; the collection holds that paper as 1.89.21, dated 1987 in the title list. Kubilius 2018 (CORnet) gives the layer sizes and weights that Kar et al. 2019 (1.12.523) and Kubilius et al. 2019 (1.12.521) do not print. The title list holds the paper "Brain-Like Object Recognition with High-Performing Shallow Recurrent ANNs" as 1.12.521, dated 2019, with no 2018 entry. Spoerer et al. 2020 supplies the confidence-threshold network on which van Bergen and Kriegeskorte 2020 (1.12.534) rests its figure; it is absent. Guenther 2006 is in the collection as 1.89.32, but that paper prints no equations. It says the DIVA mathematics appear in Guenther, Ghosh and Tourville (2005), which the title index does not list, so the equations that Guenther and Vladusich 2012 (1.89.37) cites are not in the collection.

Other needed works are in the collection. Rao and Ballard 1999 (1.12.574), Sabour et al. 2017 (1.12.535), Riesenhuber and Poggio 1999 (1.12.575), Field, Hayes and Hess 1993 (1.12.492), Heeger 1992 (1.12.556), Spoerer et al. 2017 (1.12.519), Carpenter et al. 1992 (1.12.254), Grossberg and Versace 2008 (1.12.348) and Bhatt et al. 2007 (1.12.359) are all held. Several others are not in the title index: Fitts 1954 and Fitts and Peterson 1964 (Bullock and Grossberg 1988), Grossberg and Kuperstein 1986 (Bullock and Grossberg 1988), Parent and Zucker 1989 (Ben-Shahar and Zucker 2004; Ernst et al. 2012), Binzegger et al. 2004 and Thomson et al. 2002 (Potjans and Diesmann 2011), Carandini et al. 1997 and Heuer and Britten 2002 (Lee and Maunsell 2009), Mumford 1992, 1996 and Pearl 1988 (Lee and Mumford 2003), Mitzdorf 1985 and Logothetis et al. 2007 (van Kerkoerle et al. 2017), and Cichy et al. 2014 (Kietzmann et al. 2019). Geisler and Albrecht 1997 (Geisler et al. 2001) and Gabor 1946 (Polat and Sagi 1993) are also absent from the title index.

Carpenter and Milenova 2000 (1.12.259) cites Carpenter (1997) as reference [11] for the dART equations (p. 3). The collection holds a Carpenter 1997 paper on distributed learning (1.89.23), which may be that reference; the paper does not link the two.

## Corrections and disagreements between papers

The attention papers in the family disagree about the mechanism, not the data. Lee and Mumford 2003 (1.12.512) suggests that attention may be better described as biased inference, and Lee and Maunsell 2009 (1.12.510) calls biased competition descriptive, without a specific mechanism. Desimone and Duncan 1995 (1.12.573) has no quantitative form, so each critique is against a verbal model.

Geisler et al. 2001 (1.12.569) says the human grouping function may be near the optimum that its Bayesian threshold gives, which the paper calls maximum likelihood (p. 5). Ernst et al. 2012 (1.12.478) finds the ideal observer far above the five human observers (Fig. 4B). The two claims concern different levels, so they do not contradict each other directly, but they disagree on how close humans come to optimal inference.

Clark 2013 (1.12.393) treats prediction error as carried by dedicated error units (pp. 7 to 8 and 14). Bastos et al. 2020 (1.12.513) argues that its Predictive Routing needs no dedicated error circuit, unlike Models A to C (p. 13). Kar et al. 2019 (1.12.523) finds that deeper feedforward networks predict late IT better than the regular-deep models, that CORnet does too, and reads recurrence and depth as standing in for each other (Fig. 4B, PDF p. 22). Kubilius et al. 2019 (1.12.521) reads recurrence as the main predictor among its own circuit variants (p. 8).

On the origin of V1 enhancement, Chen et al. 2014 (1.12.560) leaves feedback and intrinsic V1 connections open (PDF pp. 10 to 11). The paper also discusses a rival reading in Piech et al. 2013, a state change in the V1 horizontal network, and notes that the latency argument for a feedback origin has been questioned (Lamme and Roelfsema 2000). Poort et al. 2016 (1.12.511) favours feedback, chiefly from V2 (p. 10).

Ahmed et al. 1994 reads many of the L6e to L4 synapses that Potjans and Diesmann 2011 (1.12.531) uses as potentially landing on excitatory cells. Thomson 2010 (1.12.515) says the weak layer 6 to layer 4 connection may reflect axons cut in slices. Douglas and Martin 2004 (1.12.503) says quantitative estimates of the synapse proportions for each spiny class are missing (p. 8).

Polat et al. 1998 (1.12.443) reports a result that differs from the annulus data of Levitt and Lund 1997, and the paper does not say whether Levitt and Lund's low-contrast range sat near each cell's threshold.

Guenther and Vladusich 2012 (1.89.37) says an earlier DIVA version predicted bilateral primary motor activity, which the experiments did not show. Kar et al. 2019 (1.12.523) argues against Spoerer et al. 2017 and Tang et al. 2017 as single-property explanations of recurrence (p. 16). Douglas and Martin 2004 (1.12.503) gives a hierarchy that differs from Felleman and Van Essen 1991.

## Open points

Several counts are not reconciled within a paper. Knierim and Van Essen 1992 (1.12.445) gives almost 80 percent of 122 cells as suppressed in the summary, while the printed category counts on p. 7 sum to 93 cells (76 percent) outside the no-effect class. That sum is not printed, and the class includes orientation-contrast cells with no suppression by the contrast texture, so it does not count suppressed cells. Its population effect is about 10 percent on p. 9 and 15 percent on p. 16, with different baselines. Bastos et al. 2020 (1.12.513) gives 65 sessions in one caption and 71 elsewhere. Doerig et al. 2020 (1.12.529) gives 43 networks in one caption and 50 in the Methods, and its group sizes differ between text and caption. Kar et al. 2019 (1.12.523) lists 167 ms among the test-image durations in its masking results (p. 12). Its Figure 5 legend lists 134 ms among the same five durations (34 to 267 ms), with the mask itself at 500 ms. Ernst et al. 2012 (1.12.478) predicts 180 ms for the largest SOA from its printed read-out formula, against 200 ms stated. Potjans and Diesmann 2011 (1.12.531) has an equation count of 44 in the note and 45 in the segment notes.

Several parameters are not printed anywhere in the family. The inflow signal and the PUP constants in Bullock and Grossberg 1988 (1.89.1) are absent, and the numerical method is not stated in that paper. The units of sigma in Ernst et al. 2012 and Ben-Shahar and Zucker 2004 (1.12.475) are not settled. The margin constants in Doerig et al. 2020 and the decoder regularisation in Kar et al. 2019 are absent.

Several claims are left unsettled. The signs of the L2/3e to L5e and L5e to L2/3 target specificities in Potjans and Diesmann 2011 (1.12.531) are not settled by the paper: Table 4 gives +0.29 for L2/3e to L5 and -0.4 for L5e to L2/3, and the supplement's anatomical estimate points the other way for L5e to L2/3. Whether Lee and Maunsell 2009 (1.12.510) can be reproduced from the text is open, since per-cell values are not tabulated. Whether the time-consuming recurrent grouping claim of Doerig et al. 2020 (1.12.529) holds is left open: the paper's test of it is the cuboid prediction against the human time course (Experiment 2, p. 8).

Bibliographic points also need settling. Bullock and Grossberg 1988 appears twice in the collection, as 1.89.1 and as 1.12.363. Haeusler and Maass appear as 1.12.562 with a 2006 date in the title list, while Potjans and Diesmann 2011 cites them as 2007. The catalog gives Potjans and Diesmann a 2014 year and a different title from the supplied arXiv:1106.5678v1 from June 2011. The catalog gives van Kerkoerle et al. 2017 a single author and 2019; the record uses the paper's own author list and 2017. The Grossberg chapter (1.12.390) has no year or byline in its indexed text; page 1 prints the byline Stephen Grossberg, the Oxford University Press DOI and a 2021 copyright line.

## Bearing on lamina

The following reads the family against lamina's packages. The family does not map papers to packages, so each line below is a reading from the mechanisms and claims above.

The kernel package holds the shunting rate. Lee and Maunsell 2009 (1.12.510) gives a divisive normalization in which attention scales the slope, with 14 numbered equations (the attention term is Eq. 5 on p. 3), so it is the nearest family paper to a shunting kernel. Its per-cell constants are unprinted. Bullock and Grossberg 1988 (1.89.1) gives opponent channels and gated dipole rebound (pp. 42 to 44), and van Bergen and Kriegeskorte 2020 (1.12.534) lists divisive normalization as a recurrent mechanism (p. 8).

The pathway package holds typed terms, including off-surrounds and gated terms. The surround effects of Knierim and Van Essen 1992 (1.12.445), Polat and Sagi 1993 (1.12.496) and Kapadia et al. 1995 (1.12.446) would need a surround kernel that none of them prints. The gated dipole and learning gate in Bullock and Grossberg 1988 (1.89.1) are the family's closest match to pathway terms.

The layer package defines the Layer6, Layer4 and Layer23 roles. Douglas and Martin 2004 (1.12.503) gives the canonical laminar loop, and Thomson 2010 (1.12.515) gives the layer 6 corticothalamic and corticocortical output classes with their target preferences and facilitation or depression, but no kinetics. Poort et al. 2016 (1.12.511) and van Kerkoerle et al. 2017 (1.12.514) give layer-resolved CSD profiles as constraints. Potjans and Diesmann 2011 (1.12.531) gives eight populations with rates. Bastos et al. 2012 (1.12.504) and Shipp 2016 (1.12.509) assign predictive-coding terms to laminar populations (Bastos pp. 26 to 28; Shipp pp. 6 and 13 to 14). Shipp places about 20 percent of the layer 1 terminations of backward connections on inhibitory neurons and about 80 percent on apical dendrites of pyramidal cells (pp. 13 to 14). None gives per-layer equations.

The Grossberg chapter (1.12.390) names cARTWORD and LIST PARSE and first introduces LIST PARSE at PDF p. 51 in its working-memory discussion. It assigns cARTWORD to speech perception and LIST PARSE to working-memory and list-chunking data, with details deferred to Chapter 12 (PDF p. 62). It gives no equations for the cartword or listparse packages. Averbeck et al. 2002 (1.89.4) gives a serial-position representation strength for parallel segments, which bears on the LIST PARSE question of how serial elements are stored before output. That comparison is this guide's reading, not the paper's claim.

The kg14 package holds the KG14 chunk field. No paper in the family addresses a chunk field, so the family does not bear on it.

The laminart package is the closest match in the family. Kapadia et al. 1995 (1.12.446), Polat et al. 1998 (1.12.443), Sillito et al. 1995 (1.12.449) and Roelfsema et al. 1998 (1.12.444) give V1 contextual data that LAMINART (Raizada and Grossberg 2001) is meant to reproduce. Chen et al. 2014 (1.12.560) adds V4 contextual data, and Poort et al. 2016 (1.12.511) and van Kerkoerle et al. 2017 (1.12.514) add laminar V1 data. Ben-Shahar and Zucker 2004 (1.12.475) explains the orientation pattern of horizontal connections with a curvature model, which bears directly on LAMINART's horizontal connections. The family does not give LAMINART's equations.

The lightness package holds the retina-to-lightness front end. No paper in the family addresses that front end.

The fillingin package holds boundary-gated filling-in. Poort et al. 2016 (1.12.511) names a region filling phase, attributed to hypothesised excitatory feedback without a filling-in mechanism, and Roelfsema and de Lange 2016 (1.12.570) describe region filling by feedback, and Kapadia et al. 1995 (1.12.446) cites Kanizsa (1979) for an illusory-contour remark, and the paper runs no filling-in test. Lee and Mumford 2003 (1.12.512) treats illusory contours as an inference result.

The match package holds ART search, match and reset. The Grossberg chapter (1.12.390) states the ART Matching Rule and vigilance control (PDF pp. 7 to 9, 36 to 38), and Carpenter and Milenova 2000 (1.12.259) defines match and reset at p. 2. Carpenter and Milenova gives no vigilance update rule or constant. The chapter prints vigilance settings of 0.5 and 0.8 for its letter simulation (PDF p. 41), but no update rule for match tracking.

The learning package holds record files and learning laws. The Grossberg chapter (1.12.390) gives instar and outstar learning at PDF pp. 16 to 17 and gated steepest descent at PDF pp. 17 to 18. The gating rate M (p. 17) and the learning rate eps (p. 19) appear in the laws but have no printed values. Carpenter and Milenova 2000 (1.12.259) states learning principles without numbers. Kietzmann et al. 2019 (1.12.517) trains with a representational distance objective, and Kubilius et al. 2019 (1.12.521) trains with stochastic gradient descent and cross-entropy on labelled ImageNet, and names the lack of biologically plausible learning mechanisms as a limit.

## Papers in the family, by year

1988 Bullock and Grossberg (1.89.1)
1992 Knierim and Van Essen (1.12.445)
1993 Polat and Sagi (1.12.496)
1995 Kapadia, Ito, Gilbert and Westheimer (1.12.446)
1995 Sillito, Grieve, Jones, Cudeiro and Davis (1.12.449)
1995 Desimone and Duncan (1.12.573)
1997 Dresp and Grossberg (1.12.474)
1998 Polat, Mizobe, Pettet, Kasamatsu and Norcia (1.12.443)
1998 Roelfsema, Lamme and Spekreijse (1.12.444)
2000 Carpenter and Milenova (1.12.259)
2001 Geisler, Perry, Super and Gallogly (1.12.569)
2002 Averbeck, Chafee, Crowe and Georgopoulos (1.89.4)
2003 Lee and Mumford (1.12.512)
2004 Ben-Shahar and Zucker (1.12.475)
2004 Douglas and Martin (1.12.503)
2009 Lee and Maunsell (1.12.510)
2010 Thomson (1.12.515)
2011 Potjans and Diesmann (1.12.531)
2012 Ernst, Mandon, Schinkel-Bielefeld, Neitzel, Kreiter and Pawelzik (1.12.478)
2012 Guenther and Vladusich (1.89.37)
2012 Bastos, Usrey, Adams, Mangun, Fries and Friston (1.12.504)
2013 Clark (1.12.393)
2014 Chen, Yan, Gong, Gilbert, Liang and Li (1.12.560)
2016 Poort, Self, van Vugt, Malkki and Roelfsema (1.12.511)
2016 Roelfsema and de Lange (1.12.570)
2016 Binder, Conant, Humphries, Fernandino, Simons, Aguilar and Desai (1.89.36)
2016 Shipp (1.12.509)
2017 van Kerkoerle, Self and Roelfsema (1.12.514)
2019 Kietzmann, Spoerer, Sörensen, Cichy, Hauk and Kriegeskorte (1.12.517)
2019 Kubilius, Schrimpf, Kar, Rajalingham, Hong, Majaj, Issa, Bashivan, Prescott-Roy, Schmidt, Nayebi, Bear, Yamins and DiCarlo (1.12.521)
2019 Kar, Kubilius, Schmidt, Issa and DiCarlo (1.12.523)
2020 Bastos, Lundqvist, Waite, Kopell and Miller (1.12.513)
2020 Doerig, Schmittwilken, Sayim, Manassi and Herzog (1.12.529)
2020 van Bergen and Kriegeskorte (1.12.534)
2021 Grossberg (1.12.390)
