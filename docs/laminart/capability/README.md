# LAMINART capability: C1 to C4 (lamina-n9v)

Raizada and Grossberg 2001 (R&G) as printed does not hold a stable rest and does not complete contours without spreading
(RDR-096 to RDR-098). This record tests one circuit setting, `g11n125`, against four capability tests declared before any run,
on the FP64 copy and once on the production kit circuit (`LaminartCircuit`, FP32, built with `LaminartCircuit.Options`).

Current verdict (47ee844, 2026-12-10): the capability bar is not met. On `core5-cg4`, five levers off print with the complex-cell gain at 4, C1, C2a, C3 and C4 hold
on the kit and C2b does not. The C2b measure of record is the original-scale redraw (last paragraph below).

Result for `g11n125`: C1, C2a and C3 hold. C2b and C4 do not. The capability bar (all four on one setting) is not met.

Result of lamina-79q (below): five levers are enough, not eleven, and one of them lowered (`core5-cg4`, complex-cell gain 4 in place of
17.7) holds C1, C2a, C3 and C4 on the kit. C2b still fails: two of its three declared intervals clear zero, the 30-versus-60
pairing straddles it. The capability bar (all four on one setting) is not met on C2b alone.

Result of the C2b redraw at 40 x 96 (below, 2026-12-10; replaced as the measure of record by the original-scale redraw): the redrawn C2b is not met on `core5-cg4`. The contour gain, collinear minus staggered, is
indistinguishable from zero at 0 degrees (-0.0015 [-0.0036, 0.0006], n = 36), so the run does not reach the 30-versus-60 question.

Result of the C2b redraw at original scale (below, 2026-12-10): the C2b measure the redraw defines at 20 x 48 is not met on `core5-cg4`, and it is
the C2b measure of record. gain(0) is above zero (0.0183 [0.0129, 0.0238], n = 12), so the circuit does integrate a collinear path when the path is in
the bipole's reach. gain(0) - gain(30) is above zero (0.0251 [0.0190, 0.0312]). gain(30) - gain(60) is below zero (-0.0127 [-0.0194, -0.0061]): 60 degrees
gains more than 30. The run stopped at n = 12 on the declared early-stop rule.

Result of lamina-jho (below, 2026-12-10): `core5-cg4` on six orientation planes (K = 6) does not meet C2b, C1, C2a, C3 or C4. gain(0) is below zero (-0.0089 [-0.0156, -0.0023], n = 24); the six-plane
circuit sits on a saturated stored state (V2 about 0.67 everywhere), so contour gain has no room, and C1 to C4 fail with it. The two-plane circuit is unchanged and keeps its results above.

## Tests

The measures are in `LaminartCapability` (FP64 copy) and `LaminartCapabilityKit` (kit); the kit runs the same scenes, the same
scoring and the same pass rules, and differs only in the driver. Output threshold z = 0.2 (R&G eq 13's Gamma as printed),
fixed for every setting. "Met" for a pass proportion is an exact 95% lower bound of at least 0.70, which needs 11 passes of 11.

| Test | Measure | Bar |
|---|---|---|
| C1 stable rest | blank input, no attention: 12 random speckle starts, 12 ghost-strip starts, stimulus offset, perturbation decay (1e-3 on z, m, s; difference at most 0.2 of its start after 1000 time units) | every z at or below 0.2 at the end; each family's lower bound at least 0.70 |
| C2a contour completion | 12 x 52 lattice, line on rows 5-6, strength U[0.08, 0.30], half single lines, half two segments with a gap of 3 to 5 cells | interior above 0.2 in V2 plane 1, gap middle above 0.2, nothing at Chebyshev distance 3 or more from the line above 0.2 in V1 or V2; lower bound at least 0.70 |
| C2b path among distractors (replaced 2026-12-10 by the redraw below; this row is the old measure, still selectable as `c2b`) | 20 x 48, a horizontal path of 5 bars among 18 random-angle distractors, path bars turned by +-0, 30, 60 degrees (Boutin et al. 2021; Field, Hayes and Hess design on a two-orientation lattice) | 95% t interval of Delta(0) above 0, and of the paired Delta(0)-Delta(30) and Delta(30)-Delta(60), where Delta is mean V2 path response minus mean distractor response |
| C3 attention | two equal bars, attention peak 0.02 on one (Fig 4), against none | attended/none ratio above 1 with a 95% bootstrap interval in V1 and V2; attention alone on a blank field leaves every z at or below 0.2 (8 positions) |
| C4 keep what works | Fig 1b flankers above no flankers at readout cells 17 and 18; Fig 3e iso below cross below bar alone | both orderings |

Sampling is sequential: 12 stimuli, then 12 more where an interval straddled its bar, to 36. Stimuli are drawn by index from a
fixed seed (1), so an extended run contains the earlier samples. All FP64 runs are speed 1 (the delta_m and delta_z multiplier
that the search used at 10 is not in any confirmation).

## The setting

Print is the default of everything. `g11n125` moves these levers (kit `LaminartCircuit.Options` field / FP64 key):

| Lever | Print | g11n125 | Source |
|---|---|---|---|
| W+ scale (`wPlusScale`, wp) | 1 | 0.5254 | G&W 2001 (CerCor) name C3, the W+ scale, as a stability parameter; W+ reduced 50% keeps their bipole rule, 60% loses it (ledger N6, N7). The value is from the search. |
| W- scale (`wMinusScale`, wm) | 1 | 3.9212 | No paper source for the direction or size. R&G say W- is "a little stronger" than W+ and the digitized ratio is already about 8 (ledger, mismatch 5); with W+ at 0.53 the ratio here is about 60. RDR-098 tried W- scales below 1 (x0.2 was its text-supported setting); this setting went up. From the search. |
| complex-cell gain (`cGain`, cg) | 1 | 17.7277 | Scales C of eq 12, the bottom-up drive into layers 6 and 4. G&W's pooled C carries an omega correction (omega 6) that R&G 2001 omit, so a bottom-up gain has precedent in kind; the size is from the search. |
| lambda (eq 20) | 1.5 | 0.9897 | R&G and TR-98 print 1.5, G&W CerCor and TR-00 print 1.25; 0.99 matches neither. From the search. |
| H_V1, H_V2 scale | 1, 1 | 0.9429, 0.9429 | None. From the search. |
| V1 T+ scale (`tPlusV1Scale`, tp1) | 1 | 0.7801 | G&W: T+ reduced 30% keeps the bipole rule, 50% partly loses it, tau named a stability parameter (ledger N6, N7). 22% is inside the tolerated band; the value is from the search. |
| V2 T+ scale (`tPlusV2Scale`, tp2) | 0.625 | 0.6296 | The printed 0.625 within 1%; not a departure in effect. |
| T- scale (`tMinusScale`, tm) | 1 | 1.172 | None. The T values were self-organized under G&W's different layer 2/3 equation (ledger N8), so a rescale is plausible, but the amount is from the search. |
| psi (eq 20) | 0.5 | 0.5551 | None. From the search. |
| Gamma (eq 13, every F, both areas) | 0.2 | 0.2582 | R&G: smaller Gamma allows stronger grouping, larger needs stronger attention; G&W use 0.1. This setting goes the other way. From the search. |
| phi (eqs 14, 22) | 2 | 2.1942 | None. From the search. |

Ten levers are off print (H counted once for both areas; the V2 T+ scale is within 1% of the print). Two of them (W+ and V1 T+)
sit inside G&W's published tolerance and are named by them as stability parameters; the other eight, and every value, are what a search found. The search (cross-entropy, 12 generations of 192
settings, lab-remote) scored C1 starts and C2a lines only, at delta_m and delta_z times 10, then this record re-ran the
best one at speed 1. It did not score C2b, C3 or C4, so a pass on C3 here was not selected for.

Not minimised: whether each of the eleven is needed was not tested (owner direction, time-box). That is the follow-up.

## Results, g11n125

`out/confirm-g11n125.txt` and `out/followup-g11n125.txt` hold the raw runs (FP64 and kit).

| Test | FP64 copy, speed 1 | Kit circuit (FP32) | Verdict |
|---|---|---|---|
| C1 speckle | 12/12, lower bound 0.735 | 12/12, 0.735 | met |
| C1 strip | 12/12, 0.735 | 12/12, 0.735 | met |
| C1 offset | 12/12, 0.735 (a first run at n 6 could not reach 0.70 by construction, so it was rerun at 12) | 12/12, 0.735 | met |
| C1 decay | 12/12, 0.735 | 17/18, 0.727 (one sample decayed to 0.235 of its start, bar 0.2) | met |
| C2a | 22/24, 0.730 (11/12 at n 12, straddled, extended) | 22/24, 0.730 | met |
| C2b | Delta(0) 0.031 [0.004, 0.057]; paired 0-30 0.025 [0.0001, 0.049]; paired 30-60 -0.017 [-0.024, -0.011] | identical to four digits | NOT met |
| C3 | V1 1.013 [1.013, 1.014], V2 1.021 [1.019, 1.024]; attention alone max z 0.112, 8/8 subthreshold | identical | met |
| C4 | Fig 1b with flankers 0.3875 / 0.3874, without 0.4043 / 0.4043: ordering lost. Fig 3e alone 0.3831, cross 0.3488, iso 0.3472: holds | identical to four digits | NOT met |

Readings the table does not carry:

- C2a: both failures (FP64 and kit) are the two weakest single lines (strength 0.12 and 0.14, line interior V2 0.188 and 0.182,
  under 0.2). Gaps of 3 to 5 cells are filled in 12 of 12, but the filled cell sits just above threshold (gap middle V2 mean 0.27,
  the 4- and 5-cell gaps at about 0.23).
- C2b: path response beats distractors at 0 degrees by a margin whose lower bound is 0.004, and the 0-30 pairing clears zero by
  0.0001. Response at 60 degrees of jitter is above response at 30, the reverse of the declared order. On a two-orientation lattice a
  60-degree bar is closer to the vertical plane, so the measure may partly reflect the lattice; that was not tested.
  Whether more samples change it was not needed to decide: the 30-60 interval is below zero.
- C3: attention enhances the attended bar by 1.3% in V1 and 2.1% in V2. The ratio interval is above 1 as declared, and the
  attention-alone control is clean, but the effect is small. The unattended bar changes by 0.0000.
- C4: the Fig 1b flanker effect is suppressive at readout cells 17 and 18 (about 4% below the no-flanker value). The Fig 3
  margin between iso and cross is 0.0016.
- Kit against copy: C2b, C3 and C4 agree to four digits; C1 and C2a agree in verdict and in their sample failures. The one
  difference is C1 decay, where the kit's perturbation ratios (0.01 to 0.24) are larger than the copy's (at most 0.01).

## Print, same measures

FP64 copy, speed 1, run in this session (C3, C4; `out/followup-g11n125.txt`):

| Test | Print |
|---|---|
| C3 | NOT met: attended/none V1 0.683 [0.637, 0.735], V2 1.032 [1.007, 1.059]; 1 of 12 pairs converged by t 2500, so the ratios are mid-run values; attention alone subthreshold (max z 0.140) |
| C4 | met: Fig 1b with flankers 0.2245 / 0.3061, without 0.1569 / 0.1709; Fig 3e alone 0.1583, cross 0.1524, iso 0.0995. FIG1_LOW_ALONE and FIG3C had not converged at t 2500 |

From the checkpoint before the restart (smaller samples, not rerun here): print C1 speckle 0/6, strip 0/6, offset 0/4, decay 4/4 (spread
ghost states persist); print C2a fails by spread. C2b was not run on the print.

So `g11n125` holds C1, C2a and C3's enhancement where the print does not (the print's C3 ratio sits below 1 in V1, on unconverged runs), and gives up C4's Fig 1b ordering, which the print holds.

## lamina-79q: lever drop, the C2b diagnosis, and a setting with five levers

Kit circuit (FP32), speed 1, the same measures and sampling as above, seed 1. Raw output is in `out/lever-drop-and-c2b-diag.txt`,
`out/core5-sweep-and-scramble.txt` and `out/core5-cg4.txt`; the specs are `out/*.spec`; `minimal.sh` runs them.

### Lever drop

`g11n125` with one lever put back at print each time (H counts as one lever, both areas). C4 is the Fig 1b ordering (readout cell
17 with flankers / without) and the Fig 3e ordering; C2a is passes / samples with the exact 95% lower bound; C3 is the
attended/none ratio, V1 and V2.

| Run | Fig 1b with / without | Fig 3e | C2a | C3 V1, V2 |
|---|---|---|---|---|
| `g11n125` | 0.3875 / 0.4043 lost | holds | 22/24, 0.730 | 1.0134, 1.0211 (met) |
| W+ back to 1 | 0.2367 / 0.3520 lost | lost | 4/12, 0.099 | 1.036, 1.155 (met) |
| W- back to 1 | 0.3875 / 0.4043 lost | holds | 22/24, 0.730 | 1.0134, 1.0211 (met); every number as for `g11n125` |
| complex-cell gain back to 1 | 0.1545 / 0.1545 lost | lost | 9/24, 0.188 | 1.164, 1.752 (met) |
| lambda back to 1.5 | 0.4482 / 0.4733 lost | holds | 9/24, 0.188 | 1.0057, 1.0034 (met) |
| H scales back to 1 | 0.3888 / 0.4049 lost | holds | 12/12, 0.735 | 1.0132, 1.0189 (met) |
| V1 T+ back to 1 | 0.3607 / 0.3789 lost | holds | 19/36, 0.355 | 1.008, 1.106 (met) |
| V2 T+ back to 0.625 | 0.3875 / 0.4043 lost | holds | 22/24, 0.730 | 1.0134, 1.0208 (met) |
| psi back to 0.5 | 0.3958 / 0.4133 lost | holds | 12/12, 0.735 | 1.0133, 1.0167 (met) |
| Gamma back to 0.2 | 0.3614 / 0.3741 lost | holds | 0/12, 0.000 | 1.0134, 1.0034 (met) |
| T- back to 1 | 0.3857 / 0.4028 lost | holds | 22/24, 0.730 | 1.0130, 1.0219 (met) |
| phi back to 2 | 0.3892 / 0.4043 lost | holds | 22/24, 0.730 | 1.0132, 1.0224 (met) |
| print (all back) | 0.2245 / 0.1569 holds | holds | 0/12, 0.000 | 0.683, 1.032 (V1 not met) |

Readings:

- No single lever restores Fig 1b. Every one-lever return leaves the flanker effect suppressive.
- Six levers are not needed for C2a, C3 or the Fig 3e ordering: W-, the H scales, V2 T+, psi, T- and phi. W- is exactly inert on
  this scene set: the three measures match `g11n125` in every printed digit. (Eq 19 passes W- m through the Hill function with
  exponent 6 and knee 1.1, so a scale on W- changes nothing while m stays well under the knee; that reading was not checked
  against the m values.) The other five change C2a, C3 and C4 by a sample or in the fourth digit.
- Five levers are needed for C2a: W+ (4/12 without it), the complex-cell gain (9/24), lambda (9/24), V1 T+ (19/36), Gamma (0/12).
- The print's C2a is 0/12 and its Fig 1b is held, so the complex-cell gain, which `g11n125` set to 17.7, is the lever tied to
  both: at that gain a bar sits at a ceiling of about 0.4 in V2 (line interiors read 0.39 to 0.45 for strengths 0.12 to 0.29 at
  gain 17.7, and an isolated bar of strength 0.2 reads 0.40), and the flanker effect cannot show. That is a reading of these
  numbers, not a separate test.

### Complex-cell gain sweep (the other four levers at their `g11n125` values, the six inert ones at print)

| gain | Fig 1b with / without | Fig 3e alone / cross / iso | C2a |
|---|---|---|---|
| 2 | 0.2282 / 0.2283 lost | 0.3801 / 0.3712 / 0.3716 lost | 12/12, 0.735 |
| 3 | 0.3214 / 0.3144 holds | 0.3882 / 0.3743 / 0.3743 holds (iso below cross by under 0.0001) | 12/12, 0.735 |
| 4 | 0.3674 / 0.3558 holds | 0.3921 / 0.3738 / 0.3733 holds | 12/12, 0.735 |
| 6 | 0.3793 / 0.3754 holds | 0.3952 / 0.3691 / 0.3677 holds | 33/36, 0.775 |
| 8 | 0.3853 / 0.3842 holds | 0.3954 / 0.3640 / 0.3619 holds | 32/36, 0.739 |
| 11 | 0.3896 / 0.3942 lost | 0.3940 / 0.3592 / 0.3567 holds | 23/24, 0.789 |
| 14 | 0.3928 / 0.4021 lost | 0.3923 / 0.3559 / 0.3534 holds | 23/24, 0.789 |
| 17.7 | 0.3955 / 0.4104 lost | 0.3884 / 0.3576 / 0.3566 holds | 12/12, 0.735 |

Fig 1b holds from gain 3 to 8 and is lost on both sides. C2a holds across the whole sweep, so C2a and C4 do not conflict once the
gain is lowered. The two C4 margins move against each other: the Fig 1b margin falls with gain (0.0116 at 4, 0.0011 at 8) and
the Fig 3e margin rises (0.0005 at 4, 0.0021 at 8). Gain 4 was taken for the larger Fig 1b margin; 5 was not run. At gain 4 the
four levers were dropped again one at a time (`out/core5-cg4.txt`): W+, lambda, V1 T+ and Gamma are each still needed for C4
(Fig 1b lost in all four) and W+, lambda and Gamma for C2a (0/12 each); V1 T+ is not needed for C2a (12/12).

### The chosen setting, `core5-cg4`, on the kit

| Test | Result | Verdict |
|---|---|---|
| C1 speckle, strip, offset, decay | 12/12 in each family, lower bound 0.735 each | met |
| C2a | 12/12, lower bound 0.735; line interior V2 0.398 [0.369, 0.427], gap middle 0.399 [0.397, 0.401]; nothing at distance 3 or more above 0.2 | met |
| C2b | Delta(0) 0.0485 [0.0324, 0.0647]; paired 0-30 0.0492 [0.0326, 0.0658]; paired 30-60 -0.0019 [-0.0080, 0.0042]; n = 36 (the cap) | NOT met: the 30-60 interval straddles zero |
| C3 | attended/none V1 1.0024 [1.0020, 1.0028], V2 1.0176 [1.0169, 1.0184]; attention alone largest z 0.113, 8/8 subthreshold | met |
| C4 | Fig 1b with 0.3674 / 0.3673, without 0.3558 / 0.3558; Fig 3e alone 0.3921, cross 0.3738, iso 0.3733 | met |

(C2a and C4 are from `out/core5-sweep-and-scramble.txt`, C1, C2b and C3 from `out/core5-cg4.txt`; one spec, one seed, the kit's
own sequential sampling.) The effects are small. The Fig 1b flanker effect is 3% (the print's is 43% at cell 17), the Fig 3e margin
is 0.0005, and attention raises the attended bar by 0.2% in V1 and 1.8% in V2. C3 passes as declared (ratio interval above 1) with
an effect this size. No lever on attention was searched.

Departures from print, five levers (the other seven of `g11n125` are at print):

| Lever | Print | `core5-cg4` | Source |
|---|---|---|---|
| W+ scale (`wPlusScale`) | 1 | 0.5254 | G&W 2001 (CerCor) name the W+ scale as a stability parameter: W+ reduced 50% keeps their bipole rule, 60% loses it (ledger N6, N7). This is 47% down, inside the band; the value is from the search. |
| complex-cell gain (`cGain`) | 1 | 4 | Scales C of eq 12. G&W's pooled C carries an omega correction (omega 6) that R&G 2001 omit, so a bottom-up gain has precedent in kind; the size is from the sweep above (Fig 1b needs 3 to 8). |
| lambda (eq 20) | 1.5 | 0.9897 | R&G and TR-98 print 1.5, G&W CerCor and TR-00 print 1.25; 0.99 matches neither. From the search. |
| V1 T+ scale (`tPlusV1Scale`) | 1 | 0.7801 | G&W: T+ reduced 30% keeps the bipole rule, 50% partly loses it, tau named a stability parameter (ledger N6, N7). 22% is inside the band; the value is from the search. |
| Gamma (eq 13, every F, both areas) | 0.2 | 0.2582 | R&G: smaller Gamma allows stronger grouping, larger needs stronger attention; G&W use 0.1. This setting goes the other way. From the search. |

Two of the five (W+, V1 T+) sit inside G&W's published tolerance. The other three have no paper source for the value, and Gamma
moves against both papers' direction. All five values except the gain are the searched values of `g11n125`, not re-searched here.

### C2b diagnosis (the two-orientation lattice)

Hypothesis from the earlier record: on a lattice with two orientations a 60-degree bar is closer to the vertical plane, so the
declared 30-then-60 ordering partly measures the lattice. Tested on `g11n125` (24 stimuli, jitters 0 to 90 in steps of 15, the
response of one isolated bar at the same angles, then a collinear-versus-staggered control), `out/lever-drop-and-c2b-diag.txt` and
`out/core5-sweep-and-scramble.txt`:

- The raster collapses angles and changes the footprint. For the path elements (centres on half-integers) jitters 0 and 15 give
  the same Delta in all 24 stimuli, to four digits, and so do 75 and 90, so those pairs are the same pixels. For the isolated bar
  (centre row 9.5, column 24) the pixel counts are 10, 6, 10, 6, 8, 8, 12 at 0, 15, 30, 45, 60, 75, 90 degrees, and 60 and 75
  give the same response. A bar's footprint changes with its angle, so the response changes with it.
- The order is reversed with no path at all. One isolated bar of strength 0.2 gives a V2 response in its dominant plane of 0.272
  at 30 degrees and 0.377 at 60, so the 60-degree element is the stronger one before any context acts. The path Delta
  (path elements minus the same distractors) reads 0.011 at 30 and 0.027 at 60, in the same direction.
- A non-collinear control does no worse than the path. At jitter 90 the path elements are vertical bars side by side, which
  gives no collinear support; Delta there is 0.032, above Delta at 0 (0.025). So Delta does not isolate contour integration.
- Control with the footprint fixed: the same elements as a collinear row and as a staggered row (alternate bars 3 rows up and
  down, whole-row shifts, so every footprint is unchanged). The contour gain (collinear minus staggered, mean path-element
  response in V2) at `g11n125` is 0.0034 at 0 degrees, 0.0002 at 30, 0.0075 at 60 and -0.0011 at 90, about 1% of a response of
  0.37 to 0.39. A response that saturated cannot carry a context effect, and 30 versus 60 is still reversed (-0.0072
  [-0.0115, -0.0030]), by 2% of the response.
- At `core5-cg4` the same control gives 0.0183 [0.0160, 0.0206] at 0, 0.0072 [0.0032, 0.0112] at 30, 0.0047 [0.0011, 0.0084] at 60
  and -0.0014 [-0.0026, -0.0002] at 90 (24 stimuli, V2): the declared order 0 > 30 > 60 > 90 in the means, 30 against 60 not
  separated (+0.0024 [-0.0025, 0.0073]) and 0 against 90 clear (0.0197 [0.0175, 0.0220]).

So the lattice and footprint account for the reversal in the declared Delta measure, and part of the declared test's 30-60
pairing is element size, not context. The declared test itself is unchanged and fails at `core5-cg4` (30-60 interval
[-0.0080, 0.0042]); the footprint-controlled measure is a diagnostic, chosen after the failure, and carries no verdict. What
separates 30 from 60 on the controlled measure was not run beyond 24 stimuli.

### Verdict

No setting tried holds C1 to C4 as declared. `core5-cg4` holds C1, C2a, C3 and C4 with five levers, and fails C2b on one of its
three intervals. There is no conflict between C2a and C4 once the gain is lowered (above). C2b's remaining failure is the 30-60
pairing: the declared Delta cannot tell a 60-degree path from a 30-degree one on this raster, and the controlled measure that
can has an interval that includes zero at n = 24. No lever was searched for C2b; its response to the gain (30-60 interval centre
-0.017 at 17.7, -0.002 at 4) is the only dependence seen, at two gains.

## C2b redraw: replaces the old C2b measure (declared 2026-12-10, before any run; replaced in turn by the original-scale redraw below as the C2b measure, result kept)

The owner approved a redraw of the C2b stimulus and measure after the diagnosis above. This section replaces the old C2b measure
(the 20 x 48 path among 18 random-angle distractors, scored by Delta). The old measure stays selectable as `c2b` and its record
above stands. The new one is `c2b2` in the kit. Everything below is fixed before the first circuit run on it.

Why the old one fails as a test: the raster gave each bar 6 to 12 pixels depending on its angle, with 0/15 and 75/90 on the same
pixels, and the two-orientation lattice makes an element's own response depend on its angle. Delta, path minus distractors, then
measures the element, not contour integration. The redraw holds every element's rendering fixed and takes the difference between a
collinear and a staggered arrangement of the same elements.

Stimulus (`LaminartC2bRedraw`, test side):

- The canvas is 40 x 96 cells, twice the old 20 x 48 in each direction. All lengths are doubled: bar half length 4 and half thickness 2
  (an 8 x 4 bar, area 32), path spacing 16, minimum centre distance between elements 10. Coordinates are continuous, pixel (r, c) covering
  [r, r+1) x [c, c+1).
- Each element is drawn at 8 x 8 subsamples per pixel, the coverage is box-filtered to the pixel, and the element is then scaled so that its
  summed luminance is exactly strength x 32 at every angle (the scale is about 1; it only removes the discretisation error of the coverage).
  Path elements and distractors alike.
- A stimulus has a strength U[0.10, 0.30], a path of 5 elements at spacing 16 whose centres lie on pixel edges (row 12 to 28, first column 12 to
  22, both in steps of 2), each turned by its own sign (random, fixed per stimulus) times beta, beta in {0, 30, 60} degrees, and distractors
  at random angles U[0, 180). Distractor centres are integers, rows 5 to 35, columns 5 to 91, at least 10 from every path centre in either
  arrangement and from each other. The old count of 18 doubled is 36 attempts; at this minimum distance the canvas takes fewer (50000
  tries, then stop). The render check below reports the count.
- Staggered arrangement: the same five elements at the same angles, element i moved 6 rows down (i even) or up (i odd), the doubled
  equivalent of the diagnostic's 3. A shift of whole rows leaves each rendering the same pixel pattern, translated, and the distractors are the same
  rasters in both arms.

Measure: the response of an element is the luminance-weighted mean, over its pixels, of the larger of [z]+ in the two V2 planes (the kit's
element response, weighted by the rendered luminance). The contour gain of one stimulus at beta is the mean response of the five path
elements in the collinear arrangement minus the same in the staggered arrangement, both settled to rest on the kit as in the other measures
(dt 0.1, rate tolerance 1e-5, cap t 2500).

Declared intervals, paired 95% t intervals over stimuli: gain(0) above 0; gain(0) minus gain(30) above 0; gain(30) minus gain(60) above 0.
Sampling is the kit's: 12 stimuli, 12 more while an interval straddles zero, cap 36, stopping early when an upper end is below zero.
Stimulus i draws from `rng(1001, i)`. Seed 1001 has not been used for C2b (the old measure and its diagnostics used seed 1). C2b is met when all
three lower ends are above zero. Setting `core5-cg4` (wp .5254, cg 4, lam .9897, tp1 .7801, gam .2582, the rest at print), kit, speed 1, one run,
no lever search. If 30 against 60 does not separate, that is reported as the circuit's limit on a two-orientation lattice, with the numbers.

Diagnostics, no verdict: the response of one isolated element (strength 0.2, centre (20, 48)) at 0, 15, 30, 45, 60, 75, 90 degrees under the
new rendering, V1 and V2, by plane; the old Delta (path minus distractor mean, collinear arrangement) at beta 0, 30, 60 on the new stimuli with
its three old intervals; the contour gain in V1.

A risk declared before the run: the W+ kernel is 13 x 13 cells (reach 6) and is not rescaled with the picture. The end-to-end gap between
collinear bars is 8 cells here against 4 in the old stimulus, so a bar end sees its neighbour only through the middle of the gap. A
gain(0) interval that does not clear zero would then say the kernel does not reach, not that the circuit does not integrate, and would say nothing about 30
against 60. The test is run as the owner approved it.

C1, C2a, C3 and C4 do not call the C2b stimulus or measure (C1 uses the blank, speckle, strip and line scenes, C2a the 12 x 52 line scenes, C3 the
two-bar scenes, C4 the Fig 1b and Fig 3 stimuli; the path renderer is used by the kit's `c2b`, the FP64 `c2b`, the diagnostics and
`LaminartCapabilityTest` only), so they are unaffected by the redraw and are not rerun.

### Render check (before the run)

`out/c2b-redraw-render-check.txt`, no circuit, seed 1001, the first 36 stimuli, each at beta 0, 30, 60 in both arrangements (4266 elements):

- Summed luminance of an element: strength x 32 at every angle; the largest deviation over all 4266 elements is 9e-16. For the isolated element at
  strength 0.2 it is 6.4000 at 0, 15, 30, 45, 60, 75 and 90 degrees.
- Pixel patterns: 32, 44, 46, 46, 46, 44, 32 pixels with luminance at 0 to 90 degrees. The largest absolute difference between the rasters of two
  angles among 0/15/30/45/60 is 0.1436 at the closest pair (15 and 30; 30 and 45, and 45 and 60, are 0.1500; 0 and 15 are 0.1750), 72% of the 0.2 strength,
  so the five patterns are distinct. 0 and 90 differ by 0.2 (a horizontal and a vertical bar).
- Staggered path elements equal their collinear twin, pixel for pixel and in luminance, after a shift of 6 rows (largest difference 0.0). The
  distractor rasters are the same in both arms (0.0).
- Distractors placed per stimulus: min 11, mean 14.8, max 19 (of 36 attempts). The smallest centre distance between two elements drawn together
  is 10.00. No two elements share a pixel (render throws if they do); none leaves the image.

### Result of the redraw, `core5-cg4`, kit, speed 1, seed 1001, one run

Raw output: `out/c2b-redraw-core5-cg4.txt`. The cap was reached (n = 36): at 12 and 24 no interval had its upper end below zero and not all three were above it. The run took 11192 s on lab-m (qwent).

| Contour gain (V2, collinear minus staggered) | Mean [95% t interval], n = 36 |
|---|---|
| gain(0) | -0.0015 [-0.0036, 0.0006] |
| gain(30) | -0.0007 [-0.0019, 0.0006] |
| gain(60) | -0.0010 [-0.0017, -0.0002] |
| gain(0) - gain(30), declared | -0.0008 [-0.0027, 0.0010] |
| gain(30) - gain(60), declared | 0.0003 [-0.0006, 0.0012] |

All three declared intervals straddle zero (the first is gain(0) above): C2b redraw NOT MET. The gain is about 0.1% of a path-element response of
0.14 to 0.16. At 0 degrees it is not above zero, so there is no collinear facilitation in this stimulus to compare across 30 and 60, and the
30-versus-60 interval straddling zero is not evidence about the two-orientation lattice. The old control on the 20 x 48 raster, same setting, same collinear
versus staggered design at the old spacing of 8, read 0.0183 [0.0160, 0.0206] at 0 degrees (24 stimuli, seed 1). The risk declared before the run, that the W+ kernel (13 x 13,
reach 6) does not span the 8-cell end-to-end gap of the doubled picture, fits this and was not tested: the owner's direction was one run and no
lever search, and a test needs a different stimulus (a spacing set in kernel units), which would be a new declaration.

Diagnostics, no verdict:

- Isolated element, strength 0.2, centre (20, 48), V2 larger-of-planes (luminance-weighted): 0.1576, 0.1577, 0.1422, 0.1581, 0.1354, 0.1485, 0.1544 at 0, 15, 30, 45, 60, 75, 90 degrees
  (V1: 0.1998, 0.1955, 0.1935, 0.2174, 0.1890, 0.1902, 0.1992). The spread in V2 is 0.135 to 0.158. Under the old rendering one bar read 0.272 at 30 and 0.377 at 60 (g11n125). Under the
  new one 30 is above 60 by 0.007. V2 plane 1 (horizontal) leads at 0, 15, 30 and 45 degrees and plane 0 at 75 and 90; the two planes are nearly equal at 60.
- The old Delta (path minus distractor mean, collinear arrangement) on the new stimuli: Delta(0) 0.0221 [0.0113, 0.0329], Delta(30) -0.0102 [-0.0133, -0.0071], Delta(60) -0.0152 [-0.0192, -0.0112];
  paired 0-30 0.0323 [0.0209, 0.0437], paired 30-60 0.0050 [0.0025, 0.0075]. All three old intervals clear zero, so the old test would read as met here. The ordering follows the isolated responses above
  (0 degrees strongest, then 30, then 60) while the contour gain is zero: Delta reads the element and the lattice, which is what the redraw was meant to remove.
- V1 contour gain: gain(0) -0.0005 [-0.0012, 0.0003]; gain(0) - gain(30) -0.0005 [-0.0010, 0.0001]; gain(30) - gain(60) 0.0003 [-0.0001, 0.0008].

C1, C2a, C3 and C4 are unaffected (they do not use the C2b stimulus) and were not rerun. The capability bar is still not met, on C2b alone; the C2b the redraw defines has no usable
reading at this geometry.

## C2b redraw at original scale (declared 2026-12-10, before any run)

The owner approved one rerun of the C2b redraw at the original 20 x 48 scale, after the 40 x 96 result above (gain(0) -0.0015
[-0.0036, 0.0006], n = 36). This section replaces the 40 x 96 declaration as the C2b measure. That declaration and its result stay as
recorded; its measure stays selectable as `c2b2`, the old C2b as `c2b`. The new measure is `c2b3` in the kit. Everything below is fixed
before the first circuit run on it; one run, and no variant after it.

Why: on the doubled picture the end-to-end gap between collinear bars was 8 cells and the W+ kernel (13 x 13) reaches 6, so the path was
outside the bipole's reach. At the original scale the end-to-end gap is 4 (spacing 8, bar length 4), inside the reach of 6. The earlier
footprint-controlled diagnostic at this scale (spacing 8, gap 4, jagged rasters, seed 1, 24 stimuli) read +0.0183 [0.0160, 0.0206] at 0
degrees on `core5-cg4`.

Stimulus (`LaminartC2bRedraw.ORIGINAL`, test side). The numbers are the old C2b's, read from `LaminartCapability` (PATH_ROWS 20, PATH_COLS 48,
PATH_N 5, PATH_SPACING 8, DIST_N 18, ELEM_HALF_LEN 2, ELEM_HALF_THICK 1, minimum distance 5.0) and converted from the old index
coordinates (pixel r at r) to the redraw's continuous coordinates (pixel r covers [r, r+1)) by adding 0.5:

- Canvas 20 x 48. Bars 4 x 2 (half length 2, half thickness 1, area 8), a path of 5 at spacing 8, so the end-to-end gap is 4. Coordinates
  are continuous; path centres lie on pixel edges.
- Path first row 6 to 14 and first column 6 to 11, both in steps of 1. The old measure drew rows 5.5 to 14.5 (index), which is 6 to 15 here;
  a bar at row 15 in the staggered arm (row 18) would leave the canvas (18 + 2.24 > 20), so the range stops at 14 (9 values, as the 40 x 96
  declaration had). Columns 5.5 to 10.5 (index) are 6 to 11 here, unchanged.
- Distractors: 18 attempted, centres at integers, rows 3 to 17 and columns 3 to 45. The old range, 2.5 to 17.5 and 2.5 to 45.5 in index
  coordinates, is 3 to 18 and 3 to 46 here; the largest range in which an element (half extent 2.24 at any angle) stays on the canvas is 3 to 17 and 3 to 45.
  Angles U[0, 180). Each centre is at least 5 from every path centre in either arrangement and from every other distractor (the old minimum
  distance, with the staggered centres added as in the 40 x 96 declaration); 50000 tries, then stop. Where fewer than 18 fit, the stimulus
  has fewer, and the render check reports the mean count.
  Amendment, made after the first render check and before any circuit run: at this scale a centre distance of 5 leaves a gap of only 0.53
  between two bars (half extent 2.24 each), and the check found two elements sharing a pixel in 31 of 108 (stimulus, beta) renders of the first
  36 stimuli (4147 of 9000 over 3000). The 40 x 96 picture, at 10 and half extent 4.47, had none. A distractor is therefore also rejected when its rendered
  pixels coincide with a pixel of any path element as rendered at beta 0, 30 or 60 in either arrangement, or of a distractor already placed.
  The minimum centre distance of 5 stays. The rule applies to the original-scale geometry only; the 40 x 96 stimulus is unchanged.
- Path elements are turned by their own sign (random, fixed per stimulus) times beta, beta in {0, 30, 60} degrees; strength U[0.10, 0.30].
- Rendering: each element at 8 x 8 subsamples per pixel, box-filtered to the pixel, then scaled so its summed luminance is exactly strength x 8
  at every angle. Path elements and distractors alike.
- Staggered arrangement: the same five elements at the same angles, element i moved 3 rows down (i even) or up (i odd). This is the original-scale equivalent
  of the 40 x 96 run's 6 rows (half of it). A shift of whole rows leaves each rendering the same pixel pattern, translated. Adjacent staggered
  elements are 6 rows and 8 columns apart (centre distance 10); an element is never drawn with its own collinear twin; the distractors are
  the same rasters in both arms. The render check tests that elements share no pixel and that centre distances hold; 3 rows is kept if it passes,
  and the smallest shift that passes is taken if it does not (declared now, before the check).

Measure, intervals and sampling: those of the 40 x 96 declaration, unchanged. The response of an element is the luminance-weighted mean, over
its pixels, of the larger of [z]+ in the two V2 planes; the contour gain of one stimulus at beta is the mean response of the five path
elements collinear minus staggered, both settled to rest on the kit (dt 0.1, rate tolerance 1e-5, cap t 2500). Three paired 95% t intervals over
stimuli: gain(0) above 0; gain(0) minus gain(30) above 0; gain(30) minus gain(60) above 0. 12 stimuli, 12 more while an interval straddles
zero, cap 36, stopping early when an upper end is below zero. Fresh seed 2001: stimulus i draws from `rng(2001, i)`. C2b is met when all
three lower ends are above zero. Setting `core5-cg4` (wp .5254, cg 4, lam .9897, tp1 .7801, gam .2582, the rest at print), kit, speed 1, one run.

Reading of the result, fixed now:

- gain(0) lower end above 0 but 30 against 60 not separating: reported as the circuit's limit on a two-orientation lattice, with the numbers.
- gain(0) interval including zero or below it: reported as such and the work stops. No further variants.

Diagnostics, no verdict: the response of one isolated element (strength 0.2, centre (10, 24)) at 0, 15, 30, 45, 60, 75, 90 degrees, V1 and
V2, by plane; the V1 contour gain; the old Delta (path minus distractor mean, collinear arrangement) at beta 0, 30, 60 on the new stimuli.

The end-to-end gap (4) is within the W+ reach (6). C1, C2a, C3 and C4 do not call the C2b stimulus or measure and are not rerun.

### Render check at original scale (before the run)

`out/c2b3-render-check.txt` (seed 2001, the first 36 stimuli, each at beta 0, 30, 60 in both arms, 4332 elements) and `out/c2b3-render-check-3000.txt`
(the first 3000 stimuli, 191308 elements; 0 of 9000 renders threw). Both are of the code as amended; the first check, before the amendment above, threw in 31 of 108 renders.

- Summed luminance of an element is strength x 8 at every angle; the largest deviation over all elements is 4.4e-16. The isolated element at strength 0.2
  is 1.6000 at 0, 15, 30, 45, 60, 75 and 90 degrees.
- Pixels with luminance: 8, 14, 16, 18, 16, 14, 8 at 0 to 90 degrees. The largest absolute difference between the rasters of two angles among 0/15/30/45/60 is
  at least 0.0688 (15 and 30; 34% of the 0.2 strength; 0-15 0.0750, 30-45 and 45-60 0.0731), so the five patterns are distinct. 0 and 90 differ by 0.2.
- Staggered path elements equal their collinear twin pixel for pixel and in luminance after a shift of 3 rows (largest difference 0.0); the distractor rasters are the same in both
  arms (0.0). The 3-row shift is kept.
- Spacing kept: the smallest centre distance between two elements drawn together, either arm, is 5.00 (the minimum asked); no two elements share a pixel and none leaves
  the image in any of the 9000 renders. The end-to-end gap between collinear bars is 4 against a kernel reach of 6.
- Distractors placed per stimulus (18 attempted): 36 stimuli min 12, mean 15.1, max 18; 3000 stimuli min 10, mean 15.0, max 18.
- The 40 x 96 render check, rerun on the refactored code (`c2b2check 1001 36`), gives the same numbers as `out/c2b-redraw-render-check.txt`.

### Result of the redraw at original scale, `core5-cg4`, kit, speed 1, seed 2001, one run

Raw output: `out/c2b3-core5-cg4.txt`. The run stopped at n = 12: the upper end of the gain(30) - gain(60) interval is below zero, which the declared rule treats as clearly failed.
It ran on hellmini (lab-mac-m, macOS), 598 s; the earlier C2b runs were on Linux hosts (a Math intrinsic could differ in the last digits; not checked).

| Contour gain (V2, collinear minus staggered) | Mean [95% t interval], n = 12 |
|---|---|
| gain(0) | 0.0183 [0.0129, 0.0238] |
| gain(30) | -0.0067 [-0.0144, 0.0010] |
| gain(60) | 0.0060 [-0.0017, 0.0137] |
| gain(0) - gain(30), declared | 0.0251 [0.0190, 0.0312] |
| gain(30) - gain(60), declared | -0.0127 [-0.0194, -0.0061] |

Verdict by the declared intervals: C2b redraw (original scale) NOT MET. Two of three clear zero; the third is on the wrong side of it.

Reading, as declared. gain(0) is above zero, so the zero of the 40 x 96 run fits the kernel's reach (the risk declared for that run) and is not a failure of the circuit to integrate: with the end-to-end gap at 4, inside the reach of 6,
collinear bars facilitate each other by 0.0183 in V2 (for scale, the isolated element's V2 response at 0 degrees is 0.390). gain(0) - gain(30) is positive, so the facilitation
falls off from 0 to 30 degrees. 30 against 60 does not separate in the expected direction: gain(30) and gain(60) each have an interval that includes zero, and the
paired difference is below zero, 60 degrees above 30. That is reported as the circuit's limit on a two-orientation lattice: the facilitation at 0 degrees is there, and it does not fall off further
from 30 to 60. No further variants are run.

Diagnostics, no verdict:

- Isolated element, strength 0.2, centre (10, 24), V2 larger-of-planes (luminance-weighted): 0.3898, 0.2994, 0.2294, 0.1986, 0.2304, 0.3027, 0.3786 at 0, 15, 30, 45, 60, 75, 90 degrees
  (V1: 0.3927, 0.3498, 0.2778, 0.2646, 0.2776, 0.3476, 0.3847). V2 plane 1 (horizontal) leads at 0, 15 and 30 and plane 0 at 75 and 90; the planes are about equal at 45 and 60. The response is nearly symmetric about
  45 degrees (0 and 90: 0.390, 0.379; 15 and 75: 0.299, 0.303), and 30 and 60 degrees are matched (0.2294 and 0.2304), so the 30-versus-60 comparison here is between context effects of elements with the same own response.
  The spread across angles (0.199 to 0.390) is larger than at 40 x 96 (0.135 to 0.158): the bar is 8 pixels at 0 and 90 degrees and 14 to 18 in between.
- The old Delta on the new stimuli: Delta(0) 0.1469 [0.1108, 0.1829], Delta(30) -0.0481 [-0.0625, -0.0337], Delta(60) -0.0469 [-0.0634, -0.0303]; paired 0-30 0.1950 [0.1533, 0.2367], paired
  30-60 -0.0012 [-0.0091, 0.0067]. The old test would read not met (30-60 straddles zero). Delta(0) is large because it reads the element's own response (0.39 at 0 degrees against about 0.2 at the other angles) and the contour gain does not.
- V1 contour gain: gain(0) -0.0013 [-0.0061, 0.0036]; gain(0) - gain(30) 0.0029 [-0.0004, 0.0062]; gain(30) - gain(60) -0.0046 [-0.0072, -0.0019]. V1 shows no facilitation at 0 degrees; the V2 gain at 0 degrees arises in V2.

C1, C2a, C3 and C4 are unaffected and were not rerun. The capability bar (all four on one setting) is still not met, on C2b alone.

## C2b with more orientation planes (lamina-jho; declared 2026-12-10, before any run of a circuit with more than two planes on C2b)

Follow-up to the original-scale redraw above: `core5-cg4` on the two-orientation lattice gives gain(0) 0.0183 [0.0129, 0.0238] and a reversed 30-versus-60
pairing, -0.0127 [-0.0194, -0.0061], with the two elements' own responses matched (0.2294, 0.2304). That was recorded as the limit of a lattice on which 30 and 60
degrees project onto the same two planes. This section runs the same measure on a circuit with more planes. Everything below is fixed before the first such C2b run.

### What the print uses

The print has two orientations. R&G 2001 (TR-00-008, T3 `knowledge__art-papers`, chunk `b43b18e8`), after eq 10 (D at angle theta = pi (k-1) / K, k = 1 to 2K, "K being the total
number of orientations"): "For simplicity, the number of orientations was set to K = 2 (vertical and horizontal) in the present simulations." G&W (TR-2000, chunk `eec86b61`):
"In order to make the computer simulations tractable, the model presently represents only two orientations (vertical and horizontal)", and "If the model represented
intermediate orientations as well, then the relative iso-orientation bias would be smaller". The G&W kernel figure caption (chunk `02ebbffc`) shows the kernels of the vertical cells and
says those of the horizontal cells are not shown. R&G's own kernels (Figs 7 and 8, digitized in `src/test/resources/.../kernels`) are drawn for the vertical plane, and the circuit already takes the
horizontal ones as the quarter turn of them (`rot90`). T+ and T- (eqs 20 and 21) are printed as 2 x 2 tables.

So the print gives a formula for the oriented filters at any K (eq 10; `LaminartFrontEnd` already builds them for any K) and gives no bipole kernel (W+, W-, H) or T entry for a plane
other than vertical and horizontal. Every K > 2 kernel below is an engineering choice, not the print's.

### The circuit (`LaminartOrientations`, main code, additive)

`new LaminartLattice(rows, cols, K)` with kernels from `LaminartOrientations.kernels(twoPlaneKernels, K)`. K = 2 returns the printed kernels and tables themselves, and the circuit is bit for bit what it was
(`LaminartCircuitOptionsTest` pins a state hash taken before `Options` existed). Plane k's offset axis is at angle pi k / K from the column axis (eq 10): plane 0 vertical, plane K/2 horizontal.

| Choice | What it is | Why |
|---|---|---|
| Rotation | A plane's W+, W- and H are the vertical plane's kernel turned to it, sampled by bilinear interpolation of the digitized grid (0 beyond it), support radius unchanged, then rescaled to the unturned kernel's mass (no rescale for a multiple of 90 degrees). The turn is taken in [-90, 90) degrees, so the horizontal plane is the existing `rot90` exactly. | The print's own way to get its second plane, extended to other angles. The digitized kernels are zero in the corners that a turn cuts. Rescaling: H is a one-pixel-wide line, and bilinear sampling of it at 45 degrees gained 10.6% of its mass in the first test, so each turned kernel is held to the unturned mass. |
| Source orientation | W+ and W- from a source at angle difference D to a target: cos^2 D times the same-orientation kernel plus sin^2 D times the cross-orientation kernel. H joins a plane to itself only, as printed. | The print's two points (D = 0 and 90 degrees), joined by the simplest periodic weight. |
| T+ and T- | The printed diagonal and off-diagonal entries interpolated over the target's angle (cos^2 of its turn), then the same cos^2 D blend over source. | Keeps the printed vertical-horizontal asymmetry of T and reproduces both printed tables at K = 2. |
| Mass | Every sum over source orientation (W+, W-, T+, T-, eq 6's A, eq 7's B) is scaled by 2/K. H is not. | With K planes the cos^2 weights sum to K/2 where two planes sum to 1, so 2/K gives a target the two-plane total from a uniform source, and a lever (W+ scale, T+ scale, ...) keeps its meaning. The test `aTargetReceivesTheTwoPlaneMass` pins it (W+, W-, H and T+ masses, every plane, K = 4, 6, 12). Declared as engineered, not fitted to C2b. |
| Front end | Unchanged. Eq 10 at pi k / K, sigma2 0.5, radius 3; eq 12 pools k and k + K. | The print's own formula at any K. At sigma2 0.5 on a pixel grid the DOOG is a gradient filter over the four neighbours, so its angular tuning is broad (a plane 30 degrees off an edge gets about 0.87 of the aligned drive). Not changed. |

K = 6, angles 0, 30, 60, 90, 120, 150 degrees (planes 3, 4, 5, 0, 1, 2 hold the edge directions 0, 30, 60, 90, 120, 150 degrees of the stimulus). Why 6: the C2b elements are at 0, +-30 and +-60 degrees. K = 4 (45-degree spacing) puts 30 and 60 on opposite sides
of the 45-degree plane, mirror images of each other, so it cannot order them either; K = 6 is the smallest K with a plane at each of 0, 30 and 60. K = 12 is not run. The print's K = 2 is the comparison. The cost is 3 times the cells and about 3 times the kernel taps of K = 2.

### Declared run

- Setting: `core5-cg4` with `K=6` (`core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=6`), kit, speed 1. No lever changed; none re-searched.
- C2b: the measure of 47ee844 (`c2b3`): the stimulus, rendering, staggered arrangement, response (luminance-weighted mean of the larger [z]+ over all planes, V2), three paired 95% t intervals,
  12 stimuli then 12 more while an interval straddles zero to 36, early stop when an upper end is below zero, fresh seed 2001, met when all three lower ends are above zero. Unchanged except that the response takes the larger over six planes in place of two.
- C1, C2a, C3 and C4: the declared bars of the Tests table above, unchanged, on the same kit scenes, seed 1, the kit's own sequential sampling. C1 starts (speckle, strips) draw the two-plane random numbers in the same order on six planes (the strips go in the horizontal plane K/2 and plane 0); C2a, C3 read the horizontal plane K/2; C4's readout (plane 0 vertical, plane 1 horizontal) reads planes 0 and K/2. They must still pass.
- One run. Reading of the result, fixed now:
  - C2b met if all three lower ends are above zero and C1, C2a, C3, C4 each meet their bar: the capability bar is met on one setting.
  - gain(0) above zero but gain(30) - gain(60) not above zero: reported as the circuit's limit with six planes too, and explained from the traces below. No further variants (no K = 12, no other kernel blend, no re-tuning).
  - gain(0) not above zero: reported as such and the work stops.
  - Any of C1, C2a, C3, C4 failing: reported as the K = 6 circuit not holding it at `core5-cg4`; the levers are not re-searched here.
- Traces for the reading: the isolated element (strength 0.2, centre (10, 24)) at 0 to 90 degrees by plane, V1 and V2; and, in the C2b run, the path elements' V2 response by plane, collinear and staggered, at beta 0, 30, 60, averaged over the stimuli.
- Comparison: the two-orientation results above (C2b `out/c2b3-core5-cg4.txt`; C1 to C4 `out/core5-cg4.txt`, `out/core5-sweep-and-scramble.txt`).

### Result, `core5-cg4` with K = 6, kit, one run (2026-12-10)

Run on chas (lab-l, 16 threads) from `jho.sh`: C2b seed 2001, C1 to C4 seed 1. Files `out/jho-c2b3-k6.txt`, `out/jho-c1c4-k6.txt`. Verdict: not met, and the bar is further away than at two planes.

| Test | Two planes (`core5-cg4`) | Six planes | Verdict at six |
|---|---|---|---|
| C2b gain(0) | 0.0183 [0.0129, 0.0238] n = 12 | -0.0089 [-0.0156, -0.0023] n = 24 | NOT met (gain(0) below zero) |
| C2b gain(0) - gain(30) | 0.0251 [0.0190, 0.0312] | -0.0112 [-0.0281, 0.0057] | straddles zero |
| C2b gain(30) - gain(60) | -0.0127 [-0.0194, -0.0061] | -0.0109 [-0.0376, 0.0158] | straddles zero |
| C2b V1 gain(0) (diagnostic) | | -0.0026 [-0.0165, 0.0114] | |
| C1 | speckle, strip, offset, decay 12/12, 12/12, 6/6, 12/12 | speckle 0/12, strip 0/12, offset 0/6, decay 12/12 | NOT met |
| C2a | 12/12; line interior V2 0.398, gap middle 0.399 | 0/12; line interior V2 0.657 [0.652, 0.663], gap middle 0.670 [0.667, 0.672], outside the line V2 0.673 | NOT met |
| C3 attended / none | V1 1.0024 [1.0020, 1.0028], V2 1.0176 [1.0169, 1.0184] | V1 0.9286 [0.8547, 0.9965], V2 0.9265 [0.8445, 0.9995] (n = 36); attention alone 8/8 subthreshold | NOT met |
| C4 | Fig 1b with 0.3674 / 0.3673, without 0.3558 / 0.3558; Fig 3e alone 0.3921, cross 0.3738, iso 0.3733 | Fig 1b with 0.6291 / 0.6291, without 0.6293 / 0.6293; Fig 3e alone 0.6197, cross 0.6128, iso 0.6240 | NOT met (both orderings lost) |

C2b stopped at n = 24, not at the 36 cap: the reading rule fixed above says gain(0) not above zero is reported and the work stops, and the run's own rule stops when an upper end is below zero,
which gain(0) reached at n = 24. No variant was run.

What the traces show.

- The circuit at six planes sits at a different operating point. An isolated 0.2-strength element reaches V2 0.6717 (0 degrees), 0.6586 (30), 0.6525 (60), 0.6583 (90), against 0.23 at two planes, and each lands on its own plane (0 degrees in plane 3, 30 in plane 4, 60 in plane 5, 90 in plane 0). The 30 and 60 degree responses are matched (0.6586, 0.6525). The same level, 0.67, is the V2 value outside the line in every C2a sample (0.626 to 0.674 in V1) and the level C1's speckles, strips and offsets all end at (0.66 to 0.68, never decaying); only the decay family, which starts from a lowered state, ends low. The sheet is on a stored, saturated state whatever the input, which is what C1 and C2a measure directly. This is not a stable rest, so it is not the two-plane circuit with finer angles.
- With the elements at a ceiling, a contour gain has no room. The path elements' own plane at 0 degrees does show a collinear gain: plane 3 0.5906 collinear against 0.4917 staggered (+0.099). The planes beside it move the other way (plane 4 0.0347 against 0.1157, plane 2 0.1174 against 0.1438, plane 0 0.0756 against 0.0881). The declared response takes the larger over the six planes at each pixel, and its difference is -0.0089: the staggered arm's lost own-plane response is made up in the neighbouring planes, so the larger-of-planes response barely moves. The maximum itself is not in the output; this is read from the plane means.
- At 30 and 60 degrees the plane differences have no consistent sign. At 30: plane 4 (30 degrees) -0.0485, plane 2 (150 degrees, the other element orientation) +0.0151, plane 5 +0.0544, plane 3 -0.0592. At 60: plane 5 (60 degrees) +0.0608, plane 1 (120 degrees) +0.0002, plane 2 (150 degrees) +0.0531, plane 4 -0.0957. Plane 2 is 90 degrees from the 60 degree element and shows a 0.27 response and a +0.053 difference; the traces do not say why. The 30-versus-60 question does not arise: gain(0) fails first.
- C3: attended over none is below 1 because in 3 of 36 samples (2, 11, 33) attention takes the stored state down (V1 0.13, 0.06, 0.08 against 0.59 unattended). In the other 33 attended and unattended agree to the third digit. Attention alone stays subthreshold (0.113). The effect has the wrong sign here, which is not an enhancement.
- C4: FIG3B and FIG3C did not converge by t = 2500. With every cell at 0.63 the flanker effect at cells 17 and 18 is 0.0002 and the Fig 3e margins are the third digit.

Reading. The 2/K mass normalization makes the sum over source orientation of a uniform input equal to the two-plane total, but a coherent pattern in one plane now feeds the neighbouring planes at cos^2 30 = 0.75 and the self-gain through them is larger than at two planes, where the second plane is a quarter turn away. The loop gain of an iso-oriented pattern is therefore higher at K = 6, and `core5-cg4`, which sits next to the stability edge at two planes (lambda 0.9897), is past it. This is a reading of the resting state's saturation, not a measured eigenvalue. The result is: `core5-cg4` is a setting of the two-plane circuit; at six planes with these kernels, C2b is not testable at that setting because C1 and C2a already fail. Re-tuning the levers at K = 6 (or changing the blend or the normalization) would be a different, separately declared experiment; none was run here.

Cost: chas, lab-l, 16 threads. isolated-element diagnostic 621 s, C2b measure 17,219 s, C1 2,895 s, C2a 460 s, C3 4,797 s, C4 2,900 s; 28,892 s (8.0 h) in all, with chas loaded by other jobs for most of it. The same measures at two planes took minutes each (C3 145 s, C4 213 s).

## Code

- `LaminartCircuit.Options` (record, `PRINT` is the default; 12 fields as above). A circuit built with `Options.PRINT`, or by
  the constructors that name no options, has the same state bit for bit as the circuit before the options existed; `LaminartCircuitOptionsTest`
  pins a state hash taken from HEAD and shows that each lever moves the state. `LaminartFrontEnd` takes the C gain.
- The FP64 copy has the same levers in `LaminartEquations.Extras` (test side).
- `LaminartMinimal` (test side, lamina-79q): `eval` runs a file of specs (one task per setting and measure, several as threads in
  one JVM, `|m1,m2` after a spec names its own measures), `c2bdiag` the jitter sweep and isolated-bar response, `c2bscr` the
  collinear-versus-staggered control. `minimal.sh` is its launcher. No main code changed in lamina-79q.
- `LaminartC2bRedraw` (test side, 2026-12-10): the redrawn C2b stimulus, measure (`c2b2`, also a measure of `eval` and of the kit's `main`), render check and
  isolated-element diagnostic. `LaminartMinimal c2b2check SEED N [OUT]` is the render check (no circuit), `c2b2run SPEC SEED THREADS [OUT]` the run.
  The class takes a `Geo` (picture scale): `DOUBLED` (40 x 96, `c2b2`) and `ORIGINAL` (20 x 48, `c2b3`; distractors also kept off every path pixel). `c2b3check SEED N [OUT]` and `c2b3run SPEC SEED THREADS [OUT]`
  are the original-scale render check and run; `eval` and the kit's `main` take `c2b3` as a measure. The 40 x 96 stimulus draws the same random numbers as before.
  The old `c2b` of the kit and of the FP64 copy is unchanged.
- `LaminartOrientations` (main, lamina-jho, additive): `kernels(twoPlaneKernels, K)` and `tMatrix` for K planes (K even, >= 2; K = 2 returns the printed objects), `massScale(K)` = 2/K (used by `LaminartFrontEnd.feedback` for eqs 6 and 7 and by the kernels).
  `LaminartCircuit` takes the T tables per instance. Test side: `Setting` has a sixth component `orientations` and a spec key `K`; `Snap` has `planes()` and `horizontal()`; `LaminartC2bRedraw` takes the larger over all planes and prints per-plane traces. `jho.sh` is the launcher of the K = 6 run.
- `run.sh` runs one measure set, `confirm.sh` the confirmation (copy, then kit), `followup.sh` the short samples, the print comparison and the tests.

## Tests

lamina-jho: `-Dtest='com.hellblazer.lamina.cortical.laminart.*Test,CorticalStructureTest,com.hellblazer.lamina.cortical.fillingin.*Test'` on qwent (lab-m, from a scratch clone of 254d774 plus the lamina-jho files): 851 run, 0 failures, 0 errors, 0 skipped
(`LaminartOrientationsTest` 6, `LaminartCircuitOptionsTest` 4 (the pinned state hash passes: K = 2 is bit for bit unchanged), `LaminartCapabilityTest` 12, `LaminartC2bRedrawTest` 8, `CorticalStructureTest` 5 of 5, the fillingin tests 4 (`LaminartBoundaryTest` 2, `SurfaceLightnessTest` 2), the rest of the packages' tests).

C2b redraw at original scale (2026-12-10): the same command on qwent (lab-m, from a scratch clone of ac7ee19 plus the files of this change): 828 run, 0 failures, 0 errors, 0 skipped
(`out/c2b3-tests.txt`; `LaminartC2bRedrawTest` 8, `LaminartCapabilityTest` 12, `LaminartCircuitOptionsTest` 4, `CorticalStructureTest` 5 of 5). No main code changed, `Options.PRINT` untouched.

C2b redraw (2026-12-10): `-Dtest='com.hellblazer.lamina.cortical.laminart.*Test,CorticalStructureTest'` on chas (lab-m, from a scratch clone of d5fc112 plus the redraw files): 827 run, 0 failures, 0
errors, 0 skipped (`out/c2b-redraw-tests.txt`; `LaminartC2bRedrawTest` 7, `LaminartCapabilityTest` 12, `LaminartCircuitOptionsTest` 4, `CorticalStructureTest` 5 of 5). No main code changed.

lamina-79q: the same command on chas (lab-m) from a scratch clone of HEAD plus the lamina-79q files: 820 run, 0 failures, 0 errors, 0 skipped
(`LaminartCircuitOptionsTest` 4, `LaminartCapabilityTest` 12, `CorticalStructureTest` 5 of 5). No main code changed, so `Options.PRINT` is untouched.

lamina-n9v: `-Dtest='com.hellblazer.lamina.cortical.laminart.*Test,CorticalStructureTest'` on chas (lab-m, default groups, `slow` excluded): 820 run, 0 failures, 0
errors, 0 skipped (`LaminartCircuitOptionsTest` 4, `LaminartCapabilityTest` 12). `CorticalStructureTest` alone: 5 of 5.

## Open

- lamina-jho: K = 6 at `core5-cg4` is past the stability edge (saturated stored state, C1 and C2a fail), so the 30-versus-60 question is open at K > 2. Not done and not declared: re-searching the levers at K = 6, a different source blend, K = 12.
- C2b: at the original scale the redraw reads contour gain 0.0183 [0.0129, 0.0238] at 0 degrees and a reversed 30-versus-60 pairing (-0.0127 [-0.0194, -0.0061]); the doubled picture's zero fits the
  kernel's reach (not tested separately). Not met; no further variants were approved.
- Done in lamina-79q: the minimal set (five levers) and C4. Not done: C2b, which fails on the 30-60 pairing; the gain's window for
  C2b (only 17.7 and 4 were run); a gain of 5; a second seed for `core5-cg4`; the FP64 copy at `core5-cg4`.
- No attention lever exists in `Options`; attention enhancement is 0.2% (V1) and 1.8% (V2) at `core5-cg4`.
- The kit's C1 decay is looser than the copy's at `g11n125`; at `core5-cg4` it is 12/12.
- `core5` at gain 17.7 had its C1 started and stopped unfinished (no result).
