# LAMINART: the model, its family, related work, and lamina's build

This document reads LAMINART (Raizada and Grossberg 2001) against everything the knowledge base holds on it: the
papers it descends from, the papers that descend from it, the models that compete with it, the physiology it claims
to explain, the work that uses it, and lamina's own build in `cortical.laminart`. It builds on
[`laminar/README.md`](laminar/README.md), which covers the Grossberg laminar family as a whole, and on the circuit
notes in [`laminar/circuits/`](laminar/circuits/). Where this document corrects those files, section 15 says so.

Claims are tagged as in the laminar synthesis. Printed means a paper states it, with the passage given. Measured
means a lamina record or run produced it. Inferred means the reasoning is this document's own, with its basis
stated.

## 1. Sources and how they were read

Every paper named here was read whole from T3 (`knowledge__art-papers`) unless the text says otherwise. Locators are
T3 document id prefixes (eight characters) with equation numbers, and line numbers of the saved `store_get` text where
the reader gave them. Line numbers are not printed pages. The readers' full reports are in T3
`knowledge__art-architecture` under the titles `research-laminart-r2-core2d-2026-12-14` (three parts and part C),
`research-laminart-r2-surface3d-2026-12-14` (three parts), `research-laminart-r2-laminar-computing-2026-12-14` (two
parts), `research-laminart-r2-rivals-kb-2026-12-14` (four parts), `research-laminart-related-tech-2026-12-14`,
`research-laminart-r2-physiology-2026-12-14` and `research-laminart-r2-descendants-2026-12-14`.

The corpus was extended for this analysis. Of about 80 papers that were cited and missing on 2026-12-14, the
following were acquired into the DEVONthink group "ART Corpus, Related Work / LAMINART analysis 2026-12" and indexed
into `knowledge__art-papers`. Thirty-one came by DOI: among them Doerig 2019 and 2020, Bornet 2019 and 2021, the real
Raizada and Grossberg 2003, Lee and Mumford 2003, Bastos 2020, Shipp 2016, van Kerkoerle 2017, Poort 2016, Thomson
2010, Kietzmann 2019, Spoerer 2017, CORnet, gamma-net, hGRU, PredNet, capsules, Kim 2020, Boutin 2021, Kar 2019,
Potjans and Diesmann, Palma 2012, Kogo 2010 and Grossberg's 2016 figure-ground paper. Eighteen came as open PMC
copies, among them Bosking 1997, Angelucci 2017, Harris and Shepherd 2015, Reynolds and Heeger 2009, Carandini and
Heeger 2012, Friston 2005, Keller 2018, Self 2012, van Kerkoerle 2014, Nandy 2017, Olsen 2012, Buffalo 2011, Morea
2025 and Lee and Nguyen 2001. Author-hosted copies came for Roelfsema 1998 and 2006, Callaway 1998, Chen 2014, von der
Heydt 1984, Haeusler and Maass, Perona and Malik 1990, Mumford and Shah 1989, Land and McCann 1971, Gilchrist 1999,
Williams and Jacobs, Geisler 2001, Roelfsema and de Lange 2016, Craft 2007, Zhaoping 2005, Desimone and Duncan 1995,
Rao and Ballard 1999, Riesenhuber and Poggio 1999, Francis, Manassi and Herzog 2017, Grossberg, Mingolla and Ross
1997, Grossberg and Kelly 1999, and McLoughlin and Grossberg's stereo disparity report. Section 17 lists what could
not be acquired.

## 2. The model as printed

Raizada and Grossberg 2001, Visual Cognition (f2620cec, read whole), prints eqs 1 to 23 for V1 and V2. The other
copy, 1ca5e982, was not compared. The stages are as follows.

- Retina and LGN: centre-surround retina (eqs 1 to 3; eq 3 prints (q-i)^2 where (q-j) is meant). An LGN shunt with
  corticogeniculate feedback from layer 6 (eqs 4 and 5: A = C1 sum x, C1 = 1.5; B = C2 sum G x, C2 = 0.075). The
  feedback is additive in the LGN equation.
- Oriented filter: rectified DOOG half-kernels R and L (eqs 8 to 10; delta = sigma2/2, sigma2 = 0.5, K = 2 orientations),
  combined as S = gamma[R + L - |R - L|]+ with gamma = 10 (eq 11), and polarity pooled into C (eq 12).
- Layer 6 x (eq 14): delta_C dx/dt = -x + (1 - x)(alpha C + phi F(z) + V21 x_V2 + att), with alpha = 0.5, phi = 2,
  V21 = 1. Solved at equilibrium (eq 15).
- Layer 4 y (eq 17): delta_C dy/dt = -y + (1 - y)(C + eta+ x) - (y + 1) f(sum W+ m), eta+ = 2.1, with f a Hill
  function mu x^n/(nu^n + x^n), mu = 2, nu = 1.1, n = 6 (eq 16). Solved at equilibrium (eq 18).
- Layer 4 interneurons m (eq 19): delta_m dm/dt = -m + eta- x - m f(sum W- m), delta_m = 0.01875, eta- = 1.5.
- Layer 2/3 z (eq 20): delta_z dz/dt = -z + (1 - z)(lambda[y]+ + sum H F(z) + a_excit att) - (z + psi) sum_r T+ s,
  delta_z = 0.0125, lambda = 1.5, psi = 0.5, a_excit = 3, with F(z) = max(z - Gamma, 0), Gamma = 0.2 (eq 13).
- Layer 2/3 interneurons s (eq 21): delta_s ds/dt = -s + sum H F(z) + a_inhib att - s T- s, delta_s = 2.5,
  a_inhib = 0.5. The sum over r in eq 20 is not printed in eq 21.
- V2 (eqs 22 and 23): the same form with V12 gains 1 into layer 6 and 5 into layer 4. The V2 layer 6 equation has no
  V21 term.
- Attention: a Gaussian with SD 1.5, the same in V1 and V2, entering x, z and s (lines 353, 427).

Kernels H, W+ and W- appear only as images (Figs 7 and 8). The text calls W- "a little stronger" and "linearly
scaled", with no factor (lines 367, 390). Single-pixel T values are printed at line 431: T+ 0.9032, 0.1384, 0.1282 and
0.8443; T- 0.2719, 0.0428, 0.0388 and 0.2506. The same line gives V2's T+ as 0.625 times V1's, while lines 419 to 421
say V2 is identical to V1 except kernel length.

No integrator, step, initial state, boundary rule or stopping rule is printed for the 2001 paper. The paper's own
limits (lines 263 to 277): interblob boundaries only; no invisible or amodal groupings, Glass patterns or transient
attention capture; Ito and Gilbert's data not simulated; and "exact quantitative behavior is not identical" to the
2000 model.

## 3. Lineage: what changed, paper by paper

The family's printed forms differ more than its prose suggests. Each item below is printed unless marked.

Grossberg and Mingolla 1985a (54138645) and 1985b (e88fb0cd) give the BCS. 1985a has a shunting competitive stage
(A12, A13), an oriented contrast stage and a rectified feedback h(w) = A max(w - B, 0) (A19). 1985b adds the
cooperative-competitive loop with a tonic input, g(s) = H[s]+/(K + [s]+) (A14), and binary circular kernels (A27,
A28). Neither prints kernel magnitudes or constants; 1985b says its values are "held fixed" and not given (line 366),
sets beta = 0 throughout (line 844), bypasses the mask stage (line 368) and uses 12 orientations (line 375). Both map
boundary completion to area 18, not to a layer.

Grossberg 1987 I and II (5c3dc0ad, 07ea4bc3) print no equations. The bipole is a statistical "and" gate (I, line
293); the second competitive stage is a gated dipole field with tonic on and off cells (I, lines 338 to 348);
attention is priming from the object system only.

Gove, Grossberg and Mingolla 1995 (c3e5d617; OCR, partly garbled) is the first corticogeniculate simulation. Its LGN
relay (eq 8) multiplies bottom-up input by the feedback, T(x)(1 + sum C E), so top-down alone cannot activate LGN
(line 731). The feedback comes from endstopped Competition 1 output (eq 10), not from layer 6. The bipole is
z' = -z + f(A) + f(B) with f = T/(E + T), E = 0.15 (eqs 30 to 34), and has no interneuron. Each stage is solved at
equilibrium, cycling until Competition 1 shows "no significant change", about five cycles (line 1031).

Grossberg and Raizada 2000 (44cba608) is the first LAMINART paper. Its differences from 2001: V21 = 1.5; linear W
sums (no Hill f); no attention term in z or s; delta_z = 0.125; lambda = 2.5; V12 into layer 4 = 2. Its V1-only
simulations replace x_V2 by a Gaussian (line 374), attention starts at t = 0 (line 190), and the input amplitudes are
printed (Roelfsema I = 0.31 with attention 0.4; Reynolds I = 0.36 with attention 0.17; line 457). Method: RK4 to
equilibrium, checked with adaptive solvers (line 285), no stop rule.

Grossberg and Williamson 2001 (dde32d02) develops the circuit by learning. It differs from R&G 2001 term by term: one
delta_C = 0.25 for every population; positive Gaussian half-filters with a polarity split and a sparse-sampling
correction omega = 6 (eqs 10 to 17); F = z if z > Gamma, Gamma = 0.1 (eq 23); interneuron drive eta^2 x^2, quadratic
(eq 25); linear W sums; no psi shunt on z; lambda = 1.25; eta = 2.0; single area, no attention, no V2. Eqs 26 and 28
are printed without H although the prose says H (line 1010). Its eqs 1 and 2 (the input) are cited but not printed.
Method: RK4, stopping when the mean absolute change of z falls below 0.002, about 20 iterations (line 1115), with
wrap-around boundaries. The Fig 13 caption and the text disagree on which W+ and T+ reductions were run (caption 40 and
50 percent W+, 30, 40 and 50 percent T+; text 50 and 60 percent W+, 30, 50 and 60 percent T+).

Grossberg and Seitz 2003 (729c5df3; second extraction 9a102ad1) develops layers 4, 6 and 2/3 under subplate
teaching. Its layer 6 to 4 term is additive, F(x6) w(64) inside the on-centre bracket (eq 12), with on-centre and
off-surround gains equal in every layer (20, 30, 30 and 10). No bipole and no attention. Matlab RK45 for the activities
and Euler for learning, 20,000 to 100,000 iterations per stage with no numeric criterion. Eq 16 drives layer 2/3 from
layer 5, while the text says the subplate is the only feedforward source (line 812).

Yazdanbakhsh and Grossberg 2004 (26f2c4e7) studies fast synchronisation on a ring of 40 cells. The layer 6 to 4 term
is additive, eta X6(t - dsy), eta = 0.15, inside the excitatory bracket, against an off-surround of 0.67 W (eq 4). It
calls the path modulatory because of that balance (Fig 2 caption, line 119; Fig 4 caption, line 160). Bipole kernel: a
half-Gaussian, sigma 6, support |j| <= 9 (eq 5). Integration: forward Euler, dt = 0.2 ms, conduction 2 ms per
hypercolumn (0.5 m/s), fixed duration. Eq 3 applies a 2-D normalised Gaussian to a 1-D ring.

Léveillé, Versace and Grossberg 2010 (ac195913), sLAMINART, is a spiking layer 4 to 2/3 model in KInNeSS. Layer 4 is
clamped by injected current (eq 11). There is no layer 6, no 6 to 4 term and no attention (line 101), although its
Fig 2 draws both. Its kernel (eq 13) lacks the minus sign in the exponent, sigma 4.47 over plus or minus 3 positions.
Conduction is 0.3 m/s at 3 ms per position, against 0.5 m/s in Yazdanbakhsh 2004. Its discussion says a balanced V1
spiking network suffices for long-range modulation (line 261), against Grossberg and Raizada 2000, which needed V2
feedback.

The reviews (Grossberg 2003, 1f48c5ba; Grossberg 2007, d372662c) print no equations. They state the ART matching rule
as a requirement: top-down feedback alone "should be only modulatory" (2003, line 202). The 2003 review adds
habituation and reset, the 3-D route from layer 4 through 3B to 2/3A, and layer 5 to 6 routing for attention. The
2007 chapter states the V2 firing bipole as established (line 232) and drops the 2003 question about V1 bipoles.

Conscious Mind, Resonant Brain (2021) chapter 10 (a511e561) says the 6 to 4 on-centre is modulatory because it is
balanced and that the balance is learned (lines 155 to 162, 183, 241). It also says the 6 to 4 off-surround is
driving (line 243). Chapter 5 uses the same 5 to 6 to 4 path to reset layer 4 with an ACh burst (line 1123), a driving
use, and adds habituative gating of 6 to 4 (line 1489). None of these is reconciled in the book.

## 4. Is the layer 6 to layer 4 path driving or modulatory?

[RDR-095](../rdr/RDR-095-laminart-on-the-laminar-kit.md) Gap 5 and the laminar synthesis hold this open. The
literature now answers the textual part of it.

In every paper that prints the path, it is additive inside the excitatory bracket: R&G 2001 eq 17 (eta+ x),
Grossberg and Seitz 2003 eq 12, Yazdanbakhsh and Grossberg 2004 eq 4. No paper in the family prints a multiplicative
gate on 6 to 4. Gove 1995 prints a gate, but on the LGN feedback (eq 8). The prose calls the path modulatory in the
2003 and 2007 reviews, the 2021 book, Yazdanbakhsh 2004 and Léveillé 2010, and the stated reason is always the same:
the on-centre is balanced by an off-surround through layer 4 interneurons [printed].

So modulation in this family is not a form of term; it is a balance of gains. Whether a printed model is modulatory
is a parameter question: does sum W- driven by x cancel eta+ x at the cell the prime targets, while leaving a
bottom-up driven cell enhanced? Yazdanbakhsh 2004 prints its answer (off-surround 0.67 of the on-centre). Grossberg and
Seitz 2003 prints equal gains. R&G 2001 does not print W+ or W- magnitudes, so for LAMINART the question cannot be
settled from the text [inferred from the printed equations].

lamina's kit drives the path as eq 17 prints it. Its matching study measured the path as modulatory at the layer 2/3
output when the prime acts alone, with partial enhancement of a matched input
([`laminart/matching/README.md`](../laminart/matching/README.md)) [measured]. The same study found layer 4 y of the
attended bar falling 3.4 percent under the prime, so at that setting the folded path is net inhibitory at layer 4
(T2 `lamina/analysis-laminart-2026-12-14`) [measured]. The mechanism is likely eta- x driving m into f(sum W+ m)
[inferred]. The decision lamina-ehg asks for is therefore a choice of W+ and W- scales, not a choice between an additive
and a gated term. The book's own contradictions (chapter 10 lines 155 to 162 against 243; chapter 5 line 1123) give no
better guide than the equations.

## 5. Attention and the ART matching rule

The matching rule says top-down attention alone primes but cannot fire a cell. Every paper in the family asserts that
LAMINART obeys it, and none tests it.

R&G 2001 asserts it at line 203 and in the Fig 4 and Fig 5 captions ("attention on its own would have been able only
to provide a subthreshold prime"). Grossberg and Raizada 2000 reports it as a control result at lines 190 and 191
("produced only subthreshold layer 2/3 excitation ... This control also held for all the other simulations"), with no
figure or numbers. The 2003 and 2007 reviews assert it. No paper shows a run with I = 0 and attention above zero
[printed absence, over every LAMINART-era paper in the KB].

The 2001 equations do not guarantee the rule. Eq 20 adds a_excit att (a_excit = 3) to the excitatory bracket of z
directly, outside F. Attention alone therefore raises z unless the s interneurons, which also receive a_inhib att
(eq 21, a_inhib = 0.5), cancel it. Whether z then stays below Gamma = 0.2 depends on the kernel magnitudes and on
attention amplitude, which are not printed for the 2001 runs [inferred from eqs 13, 20, 21].

lamina measured it. At the printed parameters, attention alone gives maximum z 0.140, below Gamma; at `core5-cg4` it
gives 0.113, 8 of 8 (T2 `lamina/analysis-laminart-2026-12-14`; `laminart/capability/out/core5-cg4.txt`) [measured]. So
the printed set does obey the rule in lamina's build, by a margin of 0.06 in z, at the attention amplitude lamina
used. A sweep of attention amplitude at I = 0 would show where the rule breaks; it has not been run.

Attention timing is a separate gap. Grossberg and Raizada 2000 starts attention at stimulus onset (line 190).
Roelfsema, Lamme and Spekreijse 1998 measure object-based attention in V1 with a modulation latency of 235 ms against a
visual latency of 35 ms (c88aab17) [printed]. An onset-matched additive input does not produce that delay without a
slow stage the model does not have [inferred]. Piech et al. 2013, whose top-down signal acts as a gain on the
recurrence, shows a facilitatory delay of 100 to 150 ms in its figures (3ad86a18).

## 6. Kernel magnitudes and other unprinted quantities

What a reimplementer of R&G 2001 needs and the paper does not print: the H, W+ and W- magnitudes (images only); the
"linearly scaled" W- factor; the grid size and spacing; orientation layout beyond K = 2; initial states; boundary
rules; any time step, integrator or stop rule; attention normalisation; and per-figure input amplitudes [printed
absence]. The R&G ledger in T2 (`dyad_rdr/ledger-laminart-2026-12-09`) records W- at 6.9 and 8.4 times; those numbers
come from resource files, not from the paper. lamina's H is fitted from tick positions on the kernel figures (cmax
0.9005 for V1 and 0.6503 for V2), and a T2 note reads the bars as 0.8 and 0.6. H sets the z to H loop gain behind
both spread and latch, so this fitted value sits under every grouping result.

Inhibitory to excitatory ratios printed elsewhere in the family: Gove 1995 LGN surround to centre 0.1, Competition 2F
1.0, Competition 1F 2.5; Yazdanbakhsh 2004 off-surround 0.67 of on-centre; Grossberg and Seitz 2003 equal gains;
Léveillé 2010 inhibitory gmax 1.8 and 1.0 against excitatory 0.049 and 0.003. None transfers to R&G 2001 because the
kernels differ in shape and the equations differ in form [inferred].

Threshold forms differ across the family: R&G 2001 max(z - Gamma, 0) with Gamma = 0.2; G&W 2001 z if z > Gamma with
Gamma = 0.1, which jumps at threshold; Gove 1995 T/(E + T), smooth; Yazdanbakhsh 2004 plain rectification.

## 7. Numerical methods

The family never prints enough to repeat a run's timing. R&G 2001: nothing beyond solving x and y at equilibrium.
Grossberg and Raizada 2000: RK4 "until equilibrium". G&W 2001: RK4 with a stop at mean |dz| below 0.002, about 20
iterations. Gove 1995: per-stage equilibrium and a cycle until "no significant change". Grossberg and Seitz 2003: RK45
with Euler learning and no criterion. Yazdanbakhsh 2004: forward Euler at 0.2 ms for a fixed duration. Léveillé 2010:
KInNeSS steps of 0.01 to 0.05 ms, 2 s runs, rates over the last 1 s (or 500 ms in Fig 5), no convergence test. LIST
PARSE, TELOS, lisTELOS, cARTWORD, KG14 and SMART print no step size or stop rule either (section 10).

Several printed results are therefore defined at an unprinted stopping point. lamina reads at convergence or at
t = 2,500. The printed set spreads by t = 700 in `LaminartControlsReducedTest` [measured], so a figure taken earlier
could differ, and nothing in the paper says when its figures were taken.

lamina's own stop rule is defect 1 of the T2 analysis: every capability score and the filling-in boundary stop at
max |dz|/dt <= 1e-5 over z only, from one start, with no stability check (`LaminartCapabilityKit.java` lines 40,
153 to 156 and 162 to 164; `LaminartBoundary.java` line 122). The slowest line mode at K = 2 has Re mu = -0.0029, so
that stop can sit about 3e-3 from the fixed point. The recorded misses at this stop are 1.5e-3 to 1.9e-3, and c2b4's 30
to 60 degree contrast is 0.0016 [measured]. The check is a rerun of c2b4 with the tolerance at 1e-7.

## 8. Grouping: LAMINART against its rivals in the KB

The rivals read in full are Li 1998 and 2000, Yen and Finkel 1997 and 1998, Hansen and Neumann 2008, Piech et al.
2013, Ernst et al. 2012, Gintautas et al. 2011, Ben-Shahar and Zucker 2004 and Mundhenk and Itti 2005. The
psychophysical and physiological anchors are Field, Hayes and Hess 1993, Kapadia et al. 1995, Polat and Sagi 1993,
Polat et al. 1998, Knierim and Van Essen 1992 and Roelfsema et al. 1998. Per-paper equations and constants are in the
rivals-kb report, parts 1 to 3.

Bipole with a two-sided requirement. LAMINART's layer 2/3 bipole needs input on both flanks through the T+ and T-
balance. Li's J depends on both flank angles; Piech's kernel is a product of two cosine terms; Ernst's association
field is a function of both angles; Mundhenk requires collinearity of both cells. Hansen and Neumann's opponent
difference with a cross-orientation gate is the closest to R&G's requirement. No paper in the KB tests one-flank
against two-flank sufficiency directly.

Folded feedback. No rival has a 2/3 to 6 to 4 path. Li sends top-down signals to interneurons; Hansen recurs within a
stage; Piech has local recurrence with a top-down gain envelope; Bastos and Shipp put errors and predictions in layers
with corticogeniculate and layer 1 routes.

Illusory contours. LAMINART and G&W 2001 complete contours without input, measured by G&W's ICC with a support-ratio
floor of 0.5. Hansen and Neumann ("no illusory activity can be generated") and Li 1998 (Fig 9B) cannot. Williams and Jacobs
1997 do complete gaps between inducers (Fig 9, p. 853), but as a feedforward product of source and sink fields from a
random-walk prior (pp. 845-847; sigma^2 0.005, tau 20, p. 850), with no dynamics, feedback or attention and no fit to
data. The other rivals do not claim completion. So completion separates LAMINART from the contour-integration models, and the separating data
are illusory-contour clarity (Shipley and Kellman 1992; Lesher and Mingolla 1993, as used by G&W).

Analog sensitivity. Polat et al. 1998 report a switch from facilitation at or below twice threshold to suppression
above nine times threshold, significant only with contrast normalised to threshold. Li's gains can produce such a
switch; Mundhenk's equations, linear in previous output, cannot. LAMINART's Hill function on the layer 4 interneurons
and the threshold F could produce it, but no paper or lamina run has tested it [inferred].

Shared circuit for grouping and attention. R&G claim one circuit does both. Piech's network shares connections between
the two but does not test attention against grouping. Knierim and Van Essen give a timing constraint any shared
account must meet: general suppression about 7 ms after onset and orientation-contrast suppression at 18 to 20 ms. No
paper in the KB tests the shared-circuit claim directly.

Conflicts among the rivals worth knowing before building a test. The sign of parallel-flanking, orthogonally displaced
connections: facilitatory in Yen and Finkel 1998, inhibitory in Li 1998 and 2000 and Piech, absent in Mundhenk.
Kapadia finds a loss of facilitation at 10 arcmin orthogonal offset, not inhibition; Polat 1998 finds orthogonal
suppression at 25.3 percent. Cocircular cross-orientation excitation is excluded by Hansen as unsupported and included
by Piech. Ernst 2012 prints sigma_alpha = 0.25 and sigma_beta = 0.57 with no units; read as radians they are 14.3 and
32.7 degrees, and the round 1 synthesis (`laminart-c2b-synthesis-2026-12-11`) states the radian reading as printed.

Rivals added in round 3 (round 3 comparator reports, T3 art-architecture research-laminart-r3-comparators-surface and -grouping-2026-12-15). Geisler, Perry, Super and Gallogly 2001 measure edge co-occurrence in natural
images (8 px and 10 degree bins) and predict path detection from it with r = 0.87 (absolute model, tolerance 20
degrees) and 0.89 (Bayesian model, lambda 0.38) over 216 conditions and two observers (pp. 712-718). Their model is
pairwise and non-recurrent; it is the nearest thing in the KB to a measured target for a bipole kernel. Zhaoping 2005
and Craft, Schütze, Niebur and von der Heydt 2007 are border-ownership models, not grouping models, and disagree on
timing: Zhaoping argues for intracortical V2 connections at 8 to 10 ms per connection, Craft for feedback from grouping
cells, and Craft's own estimate of 70 to 90 ms over 21 to 27 mm of horizontal travel against about 30 ms observed is
the argument against a horizontal account. Desimone and Duncan 1995 (pp. 214-215) name Grossberg, Mingolla and Ross
1994 as the grouping model of their review.

## 9. The 3-D and surface family

Read in full: Grossberg 1994 (b5aa9f1b), Kelly and Grossberg 2000 (e6bfd466), Grossberg and Howe 2003 (e54950ed),
Grossberg and Swaminathan 2004 (76be4c65), Cao and Grossberg 2005 (4e42168b) and 2012 (195a474f), Grossberg and
Yazdanbakhsh 2005 (8bd11609), Grossberg, Yazdanbakhsh, Cao and Swaminathan 2008 (dd0ca591, a technical report copy),
Fang and Grossberg 2009 (217aea03, a preprint), Hong and Grossberg 2004 (ef5e507e), Grossberg and Hong 2006 (a9da2e61,
a technical report copy), Bhatt, Carpenter and Grossberg 2007 (a381dddf), Berzhanskaya et al. 2007 (572267b7),
Grossberg, Mingolla and Viswanathan 2001 (5fc3fdf0), the ARTSCAN papers (974aea28, 68805b36, 44edf113), Pinna and
Grossberg 2005 and Grossberg, Kuhlmann and Mingolla 2007.

No 3-D paper prints the folded 2/3 to 6 to 4 loop in its equations. Grossberg and Howe 2003 and Cao and Grossberg 2005
and 2012 have no layer 6 equation. Grossberg and Yazdanbakhsh 2005 has layer 6 (eqs 6 to 8) feeding layer 4 through
interneurons, but layer 6 never receives layer 2/3 input; the loop is in the text only (line 401). The 2008 binocular
rivalry model lumps layers 4 and 6 into one cell. Grossberg and Swaminathan 2004 omits layers 6 and 4 and uses direct V2
to V1 feedback (eqs 16 and 25). Attention appears in Grossberg and Yazdanbakhsh 2005 as a Gaussian input to layer 6 with
an unprinted sigma, and nowhere else in equations.

The feedback the 3-D family does print is surface to boundary: Cao and Grossberg 2005 eqs A28, A29 and A46 to A48;
Cao and Grossberg 2012 eq 22 (mu = 5) and surface contours eqs 39 to 42; Grossberg and Yazdanbakhsh 2005 pruning eqs 19
and 20 with p from eq 35 (the text cites eq 38); Fang and Grossberg 2009 F1 from V1 blobs (eq 31, a multiplicative
factor 1 + 0.5 sum F on complex cells, eqs 24 and 25) and F2 from V2 thin stripes into V2 layer 4 (eqs 32 and 50).

The disparity filter moves between papers: V2 layer 3B in Grossberg and Howe 2003 (A14, A15), V2 layer 2/3 from Cao
and Grossberg 2005 on (A35), with the cyclopean inhibition removed. Grossberg and Yazdanbakhsh 2005 applies its
line-of-sight inhibition (eq 27) to vertical bipoles only, near inhibited by far at m = 1.3 and far by near at 2.8.
Its first printed form, McLoughlin and Grossberg 1998, was captured on 2026-12-14 (section 1) and has not been read.

Filling-in uses the same gate constants across papers in different notation: f = 1000 and h = 10000 in Grossberg and
Howe 2003 (A20 to A22, where the gate's Y is never defined), mu = 1000 and nu = 10000 in Fang and Grossberg 2009
(eq 6, line 231). Grossberg and Yazdanbakhsh 2005 uses delta = 10 and epsilon = 1e6, a nearly binary gate (eq 30).
Cao and Grossberg 2012 replaces the steady-state gate with a spike-driven habituating one (eqs 36 to 38).

The family's data are qualitative except in a few places. Grossberg and Howe 2003 fits one log-log slope (the ratio
rule, Fig 10). Grossberg et al. 2008 fits Mueller and Blake 1989 duration slopes with one free scale factor and says
the values give sign and order, not size (line 225). pARTSCAN reproduces the Li and DiCarlo swap reversal after about
600 exposures at a fitted learning rate of 0.0046. Every other comparison is by figure.

What lamina takes from this family: `cortical.fillingin` implements Fang and Grossberg eqs 4 to 7 on the lightness
front end, with the boundary from LAMINART by default. The 3-D papers' surface-to-boundary feedback is printed and
simulated, while the folded loop that lamina's LAMINART carries is not; a depth extension on the kit would follow Cao
and Grossberg 2005 or Fang and Grossberg 2009 for its surface stage [inferred].

## 10. Laminar computing beyond vision

The claim that one laminar circuit serves vision, speech and cognition rests on LIST PARSE, cARTWORD, KG14, SMART,
TELOS and lisTELOS, plus the Bastos 2012 and Douglas and Martin 2004 reviews. Read in full except where noted in the
laminar-computing report.

The folded loop appears in equations only twice outside LAMINART. LIST PARSE (Grossberg and Pearson 2008, TR copy
0000f0e0) prints layer 4 X driving layer 6 Y with gain b (eq 3) and Y driving X with gain e (eq 2), both excitatory,
with no inhibitory term in eq 3. Human and monkey sets differ (b = 0.7 and 2.3; e = 0.05 and 0.2; F = 1.25 and 15)
against the paper's claim of "the same model parameters" in section 2.9. cARTWORD prints a loop with d = 0.7 (eq 13)
and e (eq 15), with learning of W, M and Z not simulated and M set equal to W by argument. KG14's layer 1 and 2 STORE
pair is not a 6 to 4 loop, and its masking field is not laminar by the authors' own statement (section 9). SMART treats
6 to 4 as a connection type with a subthreshold EPSP (section 2.3), not a rate equation. TELOS and lisTELOS print no
layer 6 to 4 term. Bastos 2012 and Douglas and Martin 2004 print no circuit equations.

None of these papers prints a step size beyond "RK4", a stop rule or a seed. The unprinted constants that lamina has
had to choose are KG14's E, F, L and H, cARTWORD's A, B, C, P and Q, and the KG14 masking-field threshold (eq 11 prints
0, prose says 0.2). The laminar synthesis (`laminar/README.md`, "What lamina has built") records how lamina settled
each.

So the laminar-computing claim is a claim of shared anatomy and shared prose. In equations, the shared element is the
shunting cell and the masking field, not a common layer 6 to 4 circuit [inferred from the printed set].

## 11. Related technology

Normalization. Heeger 1992 puts divisive normalization at the centre of V1 responses (eq 4, with sigma squared
in the denominator; no attention content, and no parameter fit, p. 184); Carandini and Heeger 2012 generalize it, and
Reynolds and Heeger 2009 extend it to attention. Grossberg's papers say recurrent shunting networks give divisive normalization and that
the Reynolds and Heeger form was used earlier in Bhatt et al. 2007 (Foley, Grossberg and Mingolla 2012, chunk ddb458e5).
LAMINART's layer 4 equilibrium (eq 18) is a divisive form [printed]. Normalization models fit contrast-response and
attention data with a handful of parameters; LAMINART does not fit those data at all [inferred, from section 12 and
the absence of such fits in the family].

Predictive coding. Friston 2005, Bastos et al. 2012, Keller and Mrsic-Flogel 2018 and Shipp 2016 put prediction error
in superficial layers and predictions in deep layers, with feedback suppressive; that placement is posited, not
measured. Rao and Ballard 1999, the model they start from, assigns no layers: its feedback (eq 7) is additive, drives
the estimate units and subtracts from the error units (k1 0.5, sigma^2 1, sigma_td^2 10, lambda 0.02), and removing
feedback removes end-stopping in 27 of 28 end-stopped units (Fig 5b). Grossberg's
2021 review argues against suppression and for modulation (section 3.8). Bastos 2012 predicts gamma in superficial
and beta in deep layers, with feedforward above feedback in frequency; van Kerkoerle 2014 and Bastos 2020 report data
of that kind. LAMINART makes no frequency prediction; its spiking descendants (Léveillé 2010; SMART) do, and SMART
predicts beta in deep layers at reset and gamma in superficial layers at match.

Deep recurrent networks. hGRU (Linsley 2018) and gamma-net learn horizontal and top-down recurrence and solve
contour tasks such as Pathfinder; Kietzmann 2019, Spoerer 2017, CORnet and Kar 2019 show recurrence helps object
recognition and fits ventral-stream timing. These are trained, not derived, and none cites LAMINART (related-tech
report, web check). PredNet and capsules (Sabour 2017) are the predictive and part-whole counterparts. Doerig et al.
2020 tests capsules on crowding.

Associative memory. Ramsauer et al. 2021 and Millidge et al. 2022 give softmax retrieval as a one-step energy descent.
They are not rivals on grouping, and no laminar content is in either.

Engineering relatives of BCS and FCS. Perona and Malik 1990 (anisotropic diffusion) and Mumford and Shah 1989
(piecewise-smooth approximation) resemble boundary-gated filling-in only by analogy: neither has a separate boundary
stage that gates a diffusion, as FCS does; Perona and Malik's conductance is a function of the diffusing image's own
gradient, and Mumford and Shah's edge set is a free variable of one energy. Land and McCann's Retinex is the lightness
counterpart Hong and Grossberg 2004 compares itself to (Fig 14; not re-read in round 3). Riesenhuber and Poggio 1999
(HMAX) is feedforward with MAX pooling over position and scale in C1 (p. 1021), a second pooling operator beside
divisive normalization; its single units tolerate 30.9 degrees of rotation, 2.1 octaves of scale and 4.6 degrees of
translation on average over 21 units (round 3 comparator reports, T3 art-architecture research-laminart-r3-comparators-surface and -grouping-2026-12-15).

Anchoring. Gilchrist et al. 1999 make the highest-luminance anchoring rule central, with an area rule (eq 2) and the
staircase Gelb compression. lamina's `cortical.lightness.BhlawAnchoring` implements the blurred highest-luminance
anchor of Hong and Grossberg 2004 (eqs A19 to A31); no test compares it with Gilchrist's two-region area rule.

## 12. Physiology

Read in full for this section (physiology report, two parts): Self 2012, van Kerkoerle 2014 and 2017, Poort 2016,
Nandy 2017, Buffalo 2011, Olsen 2012, Bortone 2014, Thomson 2010, Angelucci 2017, Gilbert and Li 2013, Lee and Nguyen
2001, Keller and Mrsic-Flogel 2018, Shipp 2016, Friston 2005, Lee and Mumford 2003, Bastos 2012 and Potjans and
Diesmann. Read in part: Reynolds and Heeger 2009, Carandini and Heeger 2012, Lee and Maunsell 2009 and Bastos 2020.

Feedback to V1 is modulatory in effect. Self 2012 separates drive from modulation pharmacologically: AMPA blockade cut
the response peak 37.5 percent and left figure-ground modulation unchanged, while NMDA blockade cut the modulation
34.2 percent and the peak 8.3 percent. Feedback arrives in superficial and infragranular layers, with current sinks in
layers 1, 2 and 5 and layer 4 weakest in V1 (van Kerkoerle 2014 and 2017; Poort 2016). Nandy 2017 finds the input
layer strongest for attention in V4, so the layer 4 weakness does not carry over to V4 [printed].

Layer 6 acts as a gain on the column. Olsen 2012: driving layer 6 lowers responses in layers 2/3 to 5 by 81 to 84
percent (multiunit) and 91 to 93 percent (single units) with tuning unchanged; silencing it raises them 41 percent;
73 percent of the suppression is intracortical. Thomson 2010 gives layer 6 to layer 4 EPSPs of about 0.2 mV,
facilitating and aimed at interneurons. Potjans and Diesmann give an L6e to L4e connection probability of 0.12 against
0.02 for L2/3e to L4e. Bortone 2014 gives L6 corticothalamic charge onto fast-spiking cells of 248.6 pC against
19.2 pC onto others [printed]. These support a modulatory 6 to 4 path carried by an interneuron off-surround. None
measures an excitatory on-centre onto layer 4 excitatory cells, so that half of LAMINART's eq 17 is not supported by
the data in the KB [inferred]. The point bears on section 4: the data favour a net-suppressive or gain-setting 6 to 4
path, which is what lamina measured at layer 4 (y down 3.4 percent under the prime).

Grouping appears first in superficial layers. Lee and Nguyen 2001 report illusory-contour onset at 70 ms in V2
superficial, 95 ms in V2 deep, 100 ms in V1 superficial and 190 ms in V1 deep. Poort 2016 reports V1 figure
enhancement at 82 ms and ground suppression at 137 ms [printed]. Layer 2/3 grouping fits this; the deep-layer effects
pool layers 5 and 6, so they neither confirm nor refute attention through layer 6. Lee and Nguyen's V1 deep-after-
superficial order also argues against a deep-first predictive account of illusory contours [inferred].

Normalization and LAMINART share the divisive form: Reynolds and Heeger's R = E/(S + sigma) is the steady state of a
shunting on-centre off-surround. They differ in where attention acts (before the division, against LAMINART's layer 6
input). The separating data are the contrast dependence of attention effects and Lee and Maunsell 2009's finding that
attention acts through the normalization weights (rho = 0.76, 95 percent of variance, one monkey, 25 cells).
Carandini and Heeger note that a GABA-A antagonist does not block V1 cross-orientation suppression, which weakens a
purely shunting-inhibition origin for it.

The timing target is ambiguous. Roelfsema 1998's attention modulation at 235 ms and Poort 2016's figure enhancement at
82 ms are both V1 numbers; a LAMINART timing fit has to name which it targets. Roelfsema and de Lange 2016 add a
third kind: boundary detection in superficial layers at 65 ms and region filling through feedback to layers 1 and 5 at
95 ms (Fig 1c), and curve-tracing selection in V1 at 166 ms against 158 ms in FEF (Fig 2d), about 50 ms per receptive
field of propagation (p. 136). Region filling at 95 ms and Poort's figure enhancement at 82 ms are different
processes and are not one number. Their review says higher areas "activate or enhance" features (p. 132), which does
not test the subthreshold claim of section 5 either way. Desimone and Duncan 1995 report, second-hand from Luck et al.
1993, a sustained prestimulus rise in V4 when attention is directed into the field (p. 204), with no threshold given.

The physiology report's test list has 19 items with sources; section 18 takes the main ones. Further quantities for
testing a LAMINART build, from the rivals-kb report (part 4) and the 3-D report:

- Association field extent and angle: Field et al. 1993, detection to 60 degrees at 1.0 s and 45 degrees at 0.25 s;
  Polat and Sagi 1993, suppression within about 2 lambda (peak near 1 lambda), facilitation from about 1.5 to 10 or
  12 lambda with a minimum near 3 lambda, halved at 15 degrees, near zero at 30 degrees, threshold reduction up to two
  times; Kapadia et al. 1995, threshold reduction up to 40 percent, negligible beyond about 2 degrees coaxially, much of
  it gone at 10 arcmin orthogonal offset.
- Contrast dependence: Polat et al. 1998, collinear facilitation 19.3 percent and suppression 14.7 percent of points,
  orthogonal suppression 25.3 percent, facilitation at or below twice threshold and suppression above nine times.
  Kapadia 1995, 42 percent of 291 V1 units facilitated, median peak change 230 percent.
- Timing: Knierim and Van Essen 1992, general suppression at about 7 ms and orientation-contrast suppression at 18 to
  20 ms after response onset, mean latency 58 ms; Roelfsema 1998, attention modulation at 235 ms against 35 ms visual
  latency, median index 0.27.
- Anatomy: Douglas and Martin 2004, superficial patches 200 to 500 micrometres apart about twice their diameter;
  Ben-Shahar and Zucker 2004, horizontal reach of 4 to 5 hypercolumns (6 to 8 mm) from Bosking 1997 and Malach 1993.

## 13. Third-party use: crowding

LAMINART is used outside the Grossberg school mainly in crowding. Francis, Manassi and Herzog 2017 (Psychological
Review 124:483) build a LAMINART-based grouping and segmentation model of crowding and uncrowding; they cite both Raizada
and Grossberg 2001 and Cao and Grossberg 2005 as its base (pp. 487-488). Read in round 3: it keeps the two-flank
bipole with interneuron balance, adds three segmentation layers and a selection stage, and has no 6-to-4 path, no V2
to V1 feedback and no attention gain. It reports no fit statistic and calls a qualitative match the best available;
for equal-length flankers the data show a six-fold threshold elevation and the model three-fold, and the model
predicts long flankers crowd more than short ones, which the data do not show. Doerig et al. 2019 (PLoS
Computational Biology) test twelve models of crowding including LAMINART and find that only models with a grouping
stage reproduce uncrowding. Bornet et al. 2019 and 2021 put LAMINART into the Neurorobotics Platform and test it on
crowding. Morea et al. 2025 (Journal of Vision) continue the line. The only third-party LAMINART code found is the HBP
LaminartSegmentationNRP repository: spiking, Python 2, no licence, V1 to V2 ratio 1:1 against the print's 1:5, no V2
to V1 feedback and no attention (T2 `hbp-laminart-params-2026-12-09`).

As read (descendants report): Doerig 2019, Bornet 2019 and 2021 all use the Francis 2017 segmentation extension of
the Cao and Grossberg 2005 LAMINART, not R&G 2001, and none prints LAMINART's equations. Doerig 2019 copies the
original parameters (line 166), tunes the selection location per condition (line 283), averages 20 runs per stimulus,
and reads out by template matching. It explains circles, Gestalts, lines, octagons, squares and hexagons, and fails on
irregular shapes and stars, which the authors put down to its eight orientations. Bornet 2021 keeps the grouping
fixed, refits the interference stage to sparse data (line 168), and selects dense displays with a genetic algorithm;
LAMINART and capsules pass its four measures and the pooling, texture and CNN models do not. It also says LAMINART
breaks on naturalistic stimuli, where edges make too many illusory contours (line 194). Bornet 2019 runs the model in
NEST with a retina and a saliency front end, with one parameter set across conditions, and matches the rank order of
two crowding data sets with two mismatches and no printed numbers. Doerig 2020's capsule networks do not use LAMINART.
Every comparison in this line is pass or fail or by rank; none fits a number against a rival. Morea 2025 was captured
but the reader did not find it in search.

Raizada and Grossberg 2003, as stored (efe3706d), is the December 2001 technical report submitted to Cerebral Cortex.
It prints no equations and reuses the 2000 and 2001 simulations. What it adds is a source map of 18 anatomical routes
(Table 1) and four predictions (section 8.2): a spatial on-centre off-surround in 6 to 4; subthreshold 6 to 4
excitation onto layer 4 spiny stellates and 2/3 pyramids; attention raising layer 6 above threshold and layer 4 only
below it; and widely spaced inducers giving illusory activity in V2 layer 2/3 and not in V1. The second and third are
what Olsen 2012 and the section 12 data bear on, and they agree in effect.

hGRU and gamma-net (Linsley 2018 and 2020) descend from the Mély circuit, eta dH1/dt + eps^2 H1 = [xi X - (alpha H1 +
mu) C1]+, whose (alpha H1 + mu) C1 is a shunting inhibition of the kit's (x + floor) Q form. They add learned gates,
put excitation after suppression with a quadratic term, and have no excitatory ceiling shunt and no laminar identities.
gamma-net reaches BSDS500 ODS F1 0.802 against 0.806 for BDCN and 0.803 for humans; Kim 2020 explains 0.721 of human
variance on Pathfinder and 0.633 on cABC. No LAMINART form has a learned or scaled benchmark. Hawkins, Ahmad and Cui
2017 cite R&G 2003 for layer 2/3 grouping; George and Hawkins 2009 place contour completion in feedback only.

## 14. lamina's build: status and defects

The status as of 2026-12-14 is in [`laminart/README.md`](../laminart/README.md), its capability record and the T2
analysis `lamina/analysis-laminart-2026-12-14`. Equations 14 to 23 in `LaminartCircuit` match the 2001 text term by
term, including the T index order and the 1/delta time scales; eqs 1 to 12 are covered by the implementation audit.
No transcription defect has been found. At the printed parameters the circuit does not reproduce Figs 4c and 5c, and
RDR-096 to RDR-098 found no explanation in the text. At `core5-cg4` (five levers off print) and K = 2 the capability
bar C1 to C4 and C2b on c2b4 is met.

The analysis ranks ten defects. The four that most limit what the records can claim:

1. The rate-only stop described in section 7.
2. Settings scored on the data that chose them: the `core5-cg4` levers come from a search scored on C1 and C2a, and
   the gain of 4 was picked on Fig 1b's margin.
3. A saturated operating point: at cGain 4 a bar's response is independent of its strength over a factor of 1.7, so
   every context effect is 0.2 to 4 percent of a near-ceiling state.
4. C3 cannot see an off-surround: its bars are at least 15 columns apart, outside every kernel, so "the unattended
   bar changes 0.0000" is geometry.

Several attention tests assert nothing (`LaminartAttentionEffectTest` checks only that a rate stop was reached; four
matching probes have no assertions). The score threshold of 0.2 is fixed while `core5-cg4`'s Gamma is 0.2582, so cells
between the two emit F = 0 and still count as filled (14 of 33 passing C2a samples in one record sit there).

The literature changes three of these readings. The 6 to 4 decision (lamina-ehg) is a choice of W+ and W- scale,
because every printed form is additive (section 4). The attention-alone result at print (0.140 below Gamma) is the only
test of the matching rule in the KB, published or not (section 5). And no paper in the family prints a stop rule that
lamina could copy, so the stop is lamina's to define and defend (section 7).

## 15. Contradictions

Inside R&G 2001: V2 T+ scaled 0.625 against "identical" V2 equations (lines 419 to 421 against 431); the r sum in eq
20 missing from eq 21; eq 3 and eq 7 index typos. The 2000 technical report says one parameter set served all
simulations (TR-2000-008, lines 470 to 473), while inputs and attention peaks vary by simulation.

Inside G&W 2001: eqs 26 and 28 without H against the prose; Fig 13 caption against the text on which reductions were
run; line 345 calls T+ "see equation 26" though T+ is learned under eq 35.

Across the 2-D family: three threshold forms (section 6); additive 6 to 4 in every equation against modulatory in
every caption (section 4); kernel sigma 6 with support 9 (Yazdanbakhsh 2004) against 4.47 with support 3 (Léveillé
2010); conduction 0.5 m/s against 0.3 m/s; Léveillé's claim that V1 alone suffices against G&R 2000's need for V2
feedback; the book's chapter 10 lines 155 to 162 against line 243, and chapter 5 line 1123 against chapter 10.

In the 3-D family: Grossberg et al. 2008 sets eta and delta differently in its two appendices; Fang and Grossberg 2009
gives two large Gabor scales (lines 266 and 315); Grossberg and Yazdanbakhsh 2005 cites the wrong equation for p, Q^Id
and N, and its horizontal opposite-polarity index r = 4 - k maps k = 2 to itself; Cao and Grossberg 2012 conflicts on
its reset rule (eqs 2 and 3) and on alpha (eq 42 against eq 6).

In laminar computing: LIST PARSE's "same parameters" against its monkey set; LIST PARSE Table 3's b = 0.2 against
0.7 in the appendix; its noise stated as variance 0.015 and as var 0.23; KG14 eq 2 0.01 against prose 0.1, eq 7
lambda against lambda x, eq 11 threshold 0 against 0.2; cARTWORD eq 17 70/|J| against text 1/|J|; masking-field g0
0.2 in cARTWORD against 1 in KG14.

## 16. Record faults in the knowledge base

- T3 records b2e0e83c and 62b558d4 are titled as the 2002 laminar-architecture report but contain the 2007 chapter
  text.
- efe3706d, catalogued as Raizada and Grossberg 2003 (Cerebral Cortex 13:100), holds the December 2001 technical
  report text; the print may differ. A second catalog entry for it (1.12.528) does not resolve in `store_get`.
- Bosking 1997 is indexed and returned by search, but `store_get` did not resolve it for the physiology reader.
- Gilbert and Li 2013 does not contain the V2 layer 6 to V1 layer 4 circuit earlier notes attributed to it.
- Roelfsema 1998 (c88aab17) and Polat et al. 1998 (2a9904a7) are contaminated with other text.
- The item cited elsewhere as "Carpenter 2001" is G&W 2001 (dde32d02); the Carpenter 2001 Trends in Cognitive Sciences
  paper is not in the store.
- Grossberg et al. 2008 (dd0ca591), Grossberg and Hong 2006 (a9da2e61) and Fang and Grossberg 2009 (217aea03) are
  report or preprint copies, not the journal prints; Kelly and Grossberg 2000 (e6bfd466) lacks the appendix that
  defines its model.
- Hong and Grossberg 2004 (ef5e507e) carries an appendix filling-in section (A38 to A42) that may be 2006 material,
  and its Appendix B, referred to at line 175, is absent.
- Many titles have two or more copies (R&G 2001, G&R 2000, G&W 2001, Gove 1995, the 2003 review, the 2007 chapter,
  Grossberg 1987 I, Grossberg and Swaminathan 2004, Grossberg and Seitz 2003); not deduplicated.

## 17. Corrections to repo files and to the T2 ledger

T2 `dyad_rdr/ledger-laminart-2026-12-09`:

- The blank-attention control is in G&R 2000 line 191 as well as TR-99.
- R&G 2001 eq 21 has no printed sum over r.
- The W- magnitudes 6.9 and 8.4 come from resource files, not the text.
- The eq 3 and eq 7 typos are not flagged.
- G&W eqs 26 and 28 are printed without H.
- The Fig 13 T+ result is "partially retained", not "partially lost".
- G&W's quadratic eq 25 is a difference from R&G 2001.
- TR-2000-008's "same parameters" claim is not flagged.

[`laminar/README.md`](laminar/README.md), the 6 to 4 paragraph: replace "the kit drives it ... the question is open"
with the finding of section 4 above, that every printed form is additive and the open question is the W+ and W- scale.

`laminar/circuits/3d-laminart.md`:

- Grossberg and Howe 2003 has been read; Appendix A gives the constants.
- Cao and Grossberg 2005 runs A1 to A50; A42 and A43 are thin-stripe filling-in, not the binocular FIDO; A46 to A48
  are feedback through a Gabor on F; V4 is A49 and A50.
- Grossberg and Yazdanbakhsh 2005's p is eq 35, and its eq 27 acts on vertical bipoles only with m = 1.3 and 2.8.
- Surface feedback should cite equations (Cao 2005 A28, A29, A46 to A48; Grossberg and Yazdanbakhsh 2005 eqs 19, 20
  and 35), not a figure caption.
- Grossberg, Kuhlmann and Mingolla 2007 is a monocular model with no disparity filter; check the depth-plane bullet.
- Grossberg and Swaminathan 2004 omits layers 6 and 4 and has the sign and symbol errors listed in the surface3d
  report part 3.
- The folded loop in Grossberg and Yazdanbakhsh 2005 is text-only.
- alpha_bf is not printed.

`laminar/circuits/laminar-grouping-facade.md`: Kelly and Grossberg 2000 is in T3 (e6bfd466), without its appendix.

`laminar/circuits/lightness-filling-in.md`:

- Fang and Grossberg eqs 4 to 7 have been read, with line locators.
- The Grossberg and Hong 2006 conductance is text in the stored copy (A38 to A44), not an image.
- The Hong 2004 appendix numbering needs a check against the print.
- B_h is 0.05 in Hong 2004 and 0.04 in Grossberg and Hong 2006.
- The 2006 and 2009 copies are a report and a preprint.

`laminar/circuits/3d-formotion.md`:

- Berzhanskaya 2007 takes FACADE boundaries as input.
- Its Tables A1 and A2 misalign.
- GMV 2001 encodes depth by scale and has no filling-in.

`laminar/circuits/artscan-family.md`:

- ARTSCENE Search and 3D ARTSCAN are cited only.
- pARTSCAN's X_ij is undefined.
- dARTSCAN's W^C and W values conflict.
- ARTSCAN eq 19 is garbled.

`laminar/circuits/list-parse.md`: add the section 2.9 "same parameters" conflict and the section 8 "only model"
claim.

Round 1 synthesis `laminart-c2b-synthesis-2026-12-11` (T3): Ernst's sigma in radians is the synthesis's reading, not
a printed value.

## 18. Quantitative tests a LAMINART build could take

Each test below has a printed number and a stimulus lamina can build at K = 2 or with more planes. None has been run.

1. Polat and Sagi 1993 flanker curve: target threshold against flank distance from 1 to 12 lambda; expect suppression
   within 2 lambda, facilitation peaking between 3 and 10 lambda, and the effect gone at 30 degrees of flank tilt. Needs
   orientation planes beyond K = 2 for the tilt arm.
2. Polat et al. 1998 contrast switch: facilitation of a near-threshold target, suppression of a target above nine times
   threshold, from the same flanks.
3. Kapadia 1995: up to 40 percent threshold reduction from a collinear flank, much of it gone at a 10 arcmin
   orthogonal offset.
4. Attention alone at I = 0 over a sweep of attention amplitude: the amplitude at which z first exceeds Gamma, at
   print and at `core5-cg4`.
5. Attention timing against Roelfsema 1998: the latency of attentional modulation relative to the response onset.
6. The 6 to 4 balance: at the W+ and W- scales lamina-ehg chooses, layer 4 y of a primed cell with and without
   bottom-up drive, against Yazdanbakhsh's 0.67 off-surround as a reference.
7. Olsen 2012 layer 6 gain: drive or silence V1 layer 6 alone and read layers 2/3 and 4; the data give 81 to 84
   percent suppression and 41 percent facilitation with orientation tuning unchanged.
8. Lee and Nguyen 2001 order of onsets: illusory-contour activity in V2 before V1, and in V1 superficial before deep
   (70, 95, 100 and 190 ms).
9. Poort 2016: figure enhancement about 55 ms before ground suppression in V1.
10. Illusory contour clarity against support ratio (Shipley and Kellman 1992), with G&W's ICC and its 0.5 floor.
11. Path detection against element angle and spacing, predicted from natural-image edge co-occurrence: Geisler et al.
    2001 reach r = 0.87 to 0.89 over 216 conditions; a LAMINART bipole kernel can be scored on the same conditions.
12. Anchoring of a two-region display against Gilchrist et al. 1999's area rule (eq 2), run through
    `BhlawAnchoring`.

## 19. Gaps

Papers still missing, not yet searched, failed in capture or stored badly are listed in
[`missing-papers.md`](missing-papers.md), which is kept current. Of the papers this section first listed as not
acquired, Cohen and Grossberg 1987 was already in the store (1.12.322).

Read in round 3 (2026-12-15) and folded into sections 8, 11, 12 and 13: Heeger 1992 (1.12.556), Perona and Malik
(1.12.563), Mumford and Shah (1.12.565), Land and McCann (1.12.566), Gilchrist 1999 (1.12.567), Williams and Jacobs
(1.12.568), Geisler 2001 (1.12.569), Roelfsema and de Lange 2016 (1.12.570), Craft 2007 (1.12.571), Zhaoping 2005
(1.12.572), Desimone and Duncan 1995 (1.12.573), Rao and Ballard 1999 (1.12.574), Riesenhuber and Poggio 1999
(1.12.575), Francis, Manassi and Herzog 2017 (1.12.576) and Grossberg and Kelly 1999 (1.12.577). Heeger 1992 has no
page gap: printed pages 181 to 197 are present and the gap is one blank PDF page. Grossberg and Kelly 1999 prints no
filling-in diffusion equation and omits the binocular boundary stage (p. 8). Papers 4 to 7 of the grouping set were
read by delegated readers whose locators were not rechecked. Grossberg, Mingolla and Ross 1997 and McLoughlin and
Grossberg's disparity report failed in capture twice.

Read only in part: the 2021 book chapters 4 and 5 beyond their LAMINART passages; LIST PARSE sections 3 and 4.2 to
4.4; SMART Results 2.1 to 2.5; Berzhanskaya et al. 2007 equations by role only; duplicates listed in section 16.
