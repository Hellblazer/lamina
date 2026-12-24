# LAMINART capability: C1 to C4 (lamina-n9v)

Raizada and Grossberg 2001 (R&G), a model of two visual areas, V1 and V2, each with a layer 4 and a layer 2/3, does not hold a stable rest as printed (a stable rest is a state the circuit returns to and stays in when the input is blank) and does not complete contours without spreading (activity leaking away from the line being completed)
(RDR-096 to RDR-098). This record tests one circuit setting, `g11n125`, against four capability tests declared before any run,
on the FP64 copy (a double-precision version of the circuit) and once on the production kit circuit (`LaminartCircuit`, the single-precision FP32 version, built with `LaminartCircuit.Options`).

Current verdict (c10b7c5, 2026-12-12): the capability bar (C1 to C4 all met on one setting) is met at K = 2, the paper's own orientation count, on `core5-cg4`, a setting with five levers moved off their printed values and the complex-cell gain (the scale of bottom-up drive) at 4. C1 (stable rest), C2a (contour completion) and C4 (two orderings from R&G's Figs 1b and 3e) hold on the kit. C3 (attention) is met as declared, but its margin is the third digit of a latched state, not an enhancement (lam-22 is withdrawn; see Corrections of 2026-12-12 below), and C2b (graded contour integration along a path bent by 0, 30 and 60 degrees) holds on the redesigned stimulus c2b4 (n = 24; Result of c2b4 below). The C2b measure of record is c2b4. Before it, on 2026-12-10 (47ee844), the bar was not met on C2b alone, read from the c2b3 stimulus (last section of the C2b redraws below); those results stand as dated records of c2b and c2b3. RDR-101 (K = 12) is deferred.

Result for `g11n125` (the earlier setting, with its levers moved off print as listed under The setting): C1, C2a and C3 hold. C2b and C4 do not. The capability bar (all four on one setting) is not met.

Result of lamina-79q (below; an issue-tracker item for a lever-drop run): five levers are enough, not eleven, and one of them lowered (`core5-cg4`, complex-cell gain 4 in place of
17.7) holds C1, C2a, C3 and C4 on the kit. C2b still fails: two of its three declared intervals clear zero, the 30-versus-60
pairing (whether 30-degree bends group more than 60-degree ones) straddles it. The capability bar (all four on one setting) is not met on C2b alone.

Result of the C2b redraw at 40 x 96 cells (a picture twice the original size; below, 2026-12-10; replaced as the measure of record by the original-scale redraw): the redrawn C2b is not met on `core5-cg4`. The contour gain (the response of the five path bars laid out in a line, minus their response when staggered off the line; gain(0), gain(30) and gain(60) are it for bars bent 0, 30 and 60 degrees) is
indistinguishable from zero at 0 degrees (-0.0015 [-0.0036, 0.0006], n = 36), so the run does not reach the 30-versus-60 question.

Result of the C2b redraw at original scale (20 x 48 cells, below, 2026-12-10): the C2b measure the redraw defines at 20 x 48 is not met on `core5-cg4`, and it is
the C2b measure of record. gain(0) is above zero (0.0183 [0.0129, 0.0238], n = 12), so the circuit does integrate a collinear path when the path is in
the reach of the bipole (the layer 2/3 cell that fires for a boundary only when both of its flanks get support). gain(0) - gain(30) is above zero (0.0251 [0.0190, 0.0312]). gain(30) - gain(60) is below zero (-0.0127 [-0.0194, -0.0061]): 60 degrees
gains more than 30. The run stopped at n = 12 on the declared early-stop rule.

Result of c2b4 at K = 2 (below, 2026-12-12): on the redesigned C2b stimulus (12 x 1 bars at random sub-pixel phases, retinal drive equal, disjoint footprints) `core5-cg4` at two planes meets all three C2b contrasts by n = 24: gain(0) 0.0152, gain(0) - gain(30) 0.0144, gain(30) - gain(60) 0.0016 [0.0005, 0.0027]. The C2b measure of record is now c2b4. One seed, one run; the other results of this record are unchanged.

Result of lamina-jho (below, 2026-12-10; an issue-tracker item): `core5-cg4` on six orientation planes (K = 6; a plane is the sheet of cells that prefers one edge orientation) does not meet C2b, C1, C2a, C3 or C4. gain(0) is below zero (-0.0089 [-0.0156, -0.0023], n = 24); the six-plane
circuit sits on a saturated stored state (V2 about 0.67 everywhere, a ceiling the cells hold whatever the input), so contour gain has no room, and C1 to C4 fail with it. The two-plane circuit is unchanged and keeps its results above.
Correction (2026-12-12): the K = 6 build had point-sampled oriented filters (inverted axis tuning), a turned H and a 2/K factor on same-plane T and W. Its results are confounded and are not evidence that more planes fail (Corrections of 2026-12-12 below).

## Tests in plain words

- C1 (stable rest): with no input, the circuit settles to a quiet state, with no pyramid output above 0.2, from random speckle starts, from ghost-strip starts, and after the input is switched off. A small push must have shrunk to at most a fifth of its size after 1000 time units.
- C2a (contour completion): a line of bars, whole or with a gap of 3 to 5 cells, is filled in across its gap, and nothing 3 or more cells from the line is above 0.2 in V1 or V2.
- C2b (graded contour integration): five bars bent by 0, 30 or 60 degrees, among random distractors, group more when laid in a line than when staggered. The test needs that grouping above zero at 0 degrees, larger at 0 than at 30 degrees, and larger at 30 than at 60 degrees.
- c2b, c2b2, c2b3 (three versions of C2b): c2b is the first version, drawn at 20 x 48 cells on a pixel raster, where each bar's pixel count changes with its angle. c2b2 redraws it on a 40 x 96 picture with each bar drawn the same way at every angle. c2b3 redraws it at the original 20 x 48 size and is the measure of record.
- C3 (attention): of two equal bars, attending to one gives a response above 1 times the unattended one, and attention alone on a blank field leaves every cell at or below 0.2.
- C4 (keep what works): bars with flankers respond more than bars without them (R&G Fig 1b), and the Fig 3e order holds (iso below cross below bar alone).
- g11n125 (setting): the earlier setting, with its levers moved off print. It holds C1, C2a and C3, and does not hold C2b or C4.
- core5-cg4 (setting): five levers moved off print, complex-cell gain 4. It holds C1, C2a, C3 and C4 on the kit, and does not hold C2b.
- K = 2 (setting): two orientation planes, vertical and horizontal, as printed.
- K = 6 (setting): core5-cg4 with six orientation planes. C2b, C1, C2a, C3 and C4 all fail on it, on a build with three code defects (Corrections of 2026-12-12), so the failure is no evidence about six planes.
- K = 12 (setting): twelve orientation planes, the design in the last section. It was declared before any K = 12 run; the K = 2 reference is done and no K = 12 run is recorded yet.

## Tests

The measures are in `LaminartCapability` (FP64 copy) and `LaminartCapabilityKit` (kit); the kit runs the same scenes, the same
scoring and the same pass rules, and differs only in the driver. Output threshold z = 0.2 (R&G eq 13's Gamma as printed, the level below which a pyramid's output is zero),
fixed for every setting. "Met" for a pass proportion (the share of stimuli that pass) is an exact 95% lower bound (the least share the data is consistent with at 95%) of at least 0.70, which needs 11 passes of 11.

| Test | Measure | Bar |
|---|---|---|
| C1 stable rest | blank input, no attention: 12 random speckle starts (random initial patterns of activity), 12 ghost-strip starts (strips of activity as the starting state), stimulus offset (the input is switched off), perturbation decay (a push of 1e-3 on z, m and s, the layer 2/3 pyramid, layer 4 interneuron and layer 2/3 interneuron states; difference at most 0.2 of its start after 1000 time units) | every z at or below 0.2 at the end; each family's lower bound at least 0.70 |
| C2a contour completion | 12 x 52 lattice (12 rows and 52 columns of cells), line on rows 5-6, strength U[0.08, 0.30] (a value drawn at random between 0.08 and 0.30), half single lines, half two segments with a gap of 3 to 5 cells | interior above 0.2 in V2 plane 1 (the horizontal plane at K = 2), gap middle above 0.2, nothing at Chebyshev distance 3 or more (cells counted as the larger of their row and column offset) from the line above 0.2 in V1 or V2; lower bound at least 0.70 |
| C2b path among distractors (replaced 2026-12-10 by the redraw below; this row is the old measure, still selectable as `c2b`) | 20 x 48, a horizontal path of 5 bars among 18 random-angle distractors (other bars, not on the path), path bars turned by +-0, 30, 60 degrees (Boutin et al. 2021; Field, Hayes and Hess design on a two-orientation lattice) | 95% t interval (a range for the mean of paired differences across stimuli) of Delta(0) above 0, and of the paired Delta(0)-Delta(30) and Delta(30)-Delta(60), where Delta is mean V2 path response minus mean distractor response |
| C3 attention | two equal bars, attention (an extra input with peak 0.02 on one bar; R&G Fig 4), against none | attended/none ratio (response with attention over response without) above 1, with a 95% bootstrap interval (a range from resampling the stimuli) in V1 and V2; attention alone on a blank field leaves every z at or below 0.2 (8 positions) |
| C4 keep what works | Fig 1b flankers (extra bars beside the target) above no flankers at readout cells 17 and 18 (the two cells whose output is read); Fig 3e iso below cross below bar alone (iso and cross are the iso-oriented and cross-oriented flanker arrangements) | both orderings |

Sampling is sequential: 12 stimuli (one generated input each), then 12 more where an interval straddled its bar, to 36 (C1's offset and decay families add 6 at a time). Since 2026-12-12 each look spends alpha (see Corrections below); the records made before that used a fixed 95% interval at every look. Stimuli are drawn by index from a
fixed seed (1, a starting value for the random draws, so a run repeats), so an extended run contains the earlier samples. U[a, b] is a uniform random draw between a and b. All FP64 runs are speed 1 (the multiplier on the m and z step sizes, delta_m and delta_z, which the search set to 10; no confirmation uses 10).

## Corrections of 2026-12-12: the older rules' looks (lamina-x0u)

The kit's sampling rule for C1, C2a and C2b (12 stimuli, then 12 more while undecided, to 36; C1's offset and decay families 6 at a time) read a fixed
exact or t 95% interval at every look. Repeated looks inflate the error rate. Simulated at the bar, with seeded draws (`LaminartSequentialRulesTest`):

| Rule | Declared | Fixed interval at every look | Alpha spent |
|---|---|---|---|
| pass proportion, looks at 12, 24, 36, chance of MET at a true 0.70 | 0.025 | 0.036 | 0.022 |
| the same, looks every 6 (C1 offset, decay) | 0.025 | 0.042 | 0.013 |
| C2b contrast at mean 0, chance it is declared above zero (the redraw `c2b2`, `c2b3` and the old `c2b` alike) | 0.025 (0.050 two-sided) | 0.054 (0.109) | 0.0250 (0.0500) |

The looks now take their boundaries from `KitSequential` (RDR-101 R12), the same spending function and Lan-DeMets recursion that Phase 3 uses
(`KitSequential.zAtLooks`; no second recursion). The information fraction of a look is n / 36, so the two-sided z is 3.39, 2.41 and 2.02 at 12, 24 and 36
(4.80, 3.40, 2.79, 2.45, 2.23 and 2.08 every 6). A pass proportion is met when the exact lower bound at the one-sided level of that z (3.4e-4, 8.0e-3 and 2.2e-2) is
at least 0.70, and clearly failed when the exact upper bound is below it: met from 23 of 24 and 31 of 36 (the 31 of KitSequential's curtailment), never at 12; clearly failed
up to 2 of 12, 10 of 24, 19 of 36. For C2b the paired t multipliers are 4.666, 2.598 and 2.100: the first two the t quantiles at the nominal p of the z at 11 and 23 df,
the last raised from 2.091 so that the two-sided rate over 10^6 null runs is 0.0500, as KitSequential raises its own last multiplier to 2.107.
The cap is unchanged: a measure still undecided at 36 is not met. `LaminartCapabilityKit.zLooks`, `proportionVerdict`, `tBound`.

The rule of Phase 3 (`KitSequentialRun`, the K = 12 and later runs) already spent alpha and is unchanged. C3's percentile bootstrap at 12, 24 and 36 has the same
repeated-look inflation and is not corrected here; C4 has fixed stimuli.

Rescored from the recorded SAMPLE lines, no circuit run (`LaminartRuleRescore`, `out/rescored-older-rules.tsv`): 35 blocks in the eight record files below, each old verdict re-derived
from its own samples first (all equal the recorded one).

| Recorded | Under the spent rule | Blocks |
|---|---|---|
| MET | MET (C2a at n = 24 or 36) | 4 |
| MET | undecided at the recorded n (13 C2a, 2 C1) | 15 |
| NOT MET | NOT MET | 14 |
| NOT MET | undecided at the recorded n (a C2a at 4 of 12; the C2b redraw at n = 12) | 2 |

No MET became NOT MET and no NOT MET became MET. The 15 MET blocks that became undecided stopped at 12 of 12 (or 22 of 24) passes, which met the bar at the first
look under the fixed interval and does not under the spent one; they need more stimuli, which the files do not hold. The claims they carry (C1 and C2a at core5-cg4, g11n125 and the lever drops) are
evidence at the level of 12 of 12 (chance 0.014 at a true 0.70), not the 0.025 the rule declared across its looks. Files: `c2b-redraw-core5-cg4.txt`, `c2b3-core5-cg4.txt`,
`confirm-g11n125.txt`, `core5-cg4.txt`, `core5-sweep-and-scramble.txt`, `jho-c1c4-k6.txt`, `jho-c2b3-k6.txt`, `lever-drop-and-c2b-diag.txt`. The C2b blocks are NOT MET in every file, so the
audit's expectation that no C2b verdict moves holds; the C1 and C2a MET blocks are where the rule matters.

## The setting

Print is the default of everything (print means the values as the papers printed them). `g11n125` moves these levers (a lever is one parameter moved off its printed value; each is named by its kit `LaminartCircuit.Options` field, or its FP64 key):

| Lever | Print | g11n125 | Source |
|---|---|---|---|
| W+ scale (`wPlusScale`, wp; W+ is the kernel by which layer 4 interneurons inhibit the pyramids) | 1 | 0.5254 | G&W 2001 (CerCor, Grossberg and Williamson 2001) name the W+ scale C3 (their own parameter label, not the test C3) as a stability parameter; W+ reduced 50% keeps their bipole rule, 60% loses it (ledger N6, N7). The value is from the search. |
| W- scale (`wMinusScale`, wm; W- is the kernel between layer 4 interneurons) | 1 | 3.9212 | No paper source for the direction or size. R&G say W- is "a little stronger" than W+ and the ratio read off the paper's figures is already about 8 (ledger, mismatch 5); with W+ at 0.53 the ratio here is about 60. RDR-098 (an earlier design record) tried W- scales below 1 (x0.2 was its text-supported setting); this setting went up. From the search. |
| complex-cell gain (`cGain`, cg) | 1 | 17.7277 | Scales C of eq 12, the bottom-up drive into layers 6 and 4. G&W's pooled C carries an omega correction (omega 6) that R&G 2001 omit, so a bottom-up gain has precedent in kind; the size is from the search. |
| lambda (eq 20; the gain on layer 4 output feeding layer 2/3) | 1.5 | 0.9897 | R&G and TR-98 print 1.5, G&W CerCor and TR-00 print 1.25; 0.99 matches neither. From the search. |
| H scale (H_V1, H_V2; H is the horizontal kernel by which pyramids excite each other) | 1, 1 | 0.9429, 0.9429 | None. From the search. |
| V1 T+ scale (`tPlusV1Scale`, tp1; T+ is an interneuron kernel, eqs 20 and 21) | 1 | 0.7801 | G&W: T+ reduced 30% keeps the bipole rule, 50% partly loses it, tau named a stability parameter (ledger N6, N7). 22% is inside the tolerated band; the value is from the search. |
| V2 T+ scale (`tPlusV2Scale`, tp2) | 0.625 | 0.6296 | The printed 0.625 within 1%; not a departure in effect. |
| T- scale (`tMinusScale`, tm; T- is the other interneuron kernel, eqs 20 and 21) | 1 | 1.172 | None. The T values were self-organized under G&W's different layer 2/3 equation (ledger N8), so a rescale is plausible, but the amount is from the search. |
| psi (eq 20; the shunting floor) | 0.5 | 0.5551 | None. From the search. |
| Gamma (eq 13; the output threshold, for every F in both areas) | 0.2 | 0.2582 | R&G: smaller Gamma allows stronger grouping, larger needs stronger attention; G&W use 0.1. This setting goes the other way. From the search. |
| phi (eqs 14, 22) | 2 | 2.1942 | None. From the search. |

Ten levers are off print (H counted once for both areas; eleven, the count used elsewhere in this record, when H is counted per area; the V2 T+ scale is within 1% of the print). Two of them (W+ and V1 T+)
sit inside G&W's published tolerance and are named by them as stability parameters; the other eight, and every value, are what a search found. The search (a cross-entropy search, which samples settings, keeps the best and samples again near them; 12 generations of 192
settings, through lab-remote, the job launcher) scored C1 starts and C2a lines only, at delta_m and delta_z times 10, then this record re-ran the
best one at speed 1. It did not score C2b, C3 or C4, so a pass on C3 here was not selected for.

Not minimised: whether each of the eleven is needed was not tested (time-boxed). That is the follow-up.

## Results, g11n125

`out/confirm-g11n125.txt` and `out/followup-g11n125.txt` hold the raw runs (FP64 and kit). Each cell reads as passes out of samples (12/12), with the exact 95% lower bound on that share where one is given. C2b cells give Delta (the mean V2 response to the path minus the mean response to the distractors) at 0 degrees, and paired differences between angles (0-30 is Delta(0) minus Delta(30)). C3 is the attended over unattended ratio. C4 gives the Fig 1b and Fig 3e readouts defined under Tests.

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
  0.0001. Response for path bars bent 60 degrees is above response for bars bent 30 degrees, the reverse of the declared order. On a two-orientation lattice (a grid with only vertical and horizontal planes) a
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
| C3 | NOT met: attended/none V1 0.683 [0.637, 0.735], V2 1.032 [1.007, 1.059]; 1 of 12 pairs settled (stopped changing) by t 2500, so the ratios are mid-run values; attention alone subthreshold (max z 0.140) |
| C4 | met: Fig 1b with flankers 0.2245 / 0.3061, without 0.1569 / 0.1709; Fig 3e alone 0.1583, cross 0.1524, iso 0.0995. FIG1_LOW_ALONE and FIG3C had not settled at t 2500 (simulated time) |

From the checkpoint before the restart (smaller samples, not rerun here): print C1 speckle 0/6, strip 0/6, offset 0/4, decay 4/4 (spread
ghost states persist); print C2a fails by spread. C2b was not run on the print.

So `g11n125` holds C1, C2a and C3's enhancement where the print does not (the print's C3 ratio sits below 1 in V1, on unconverged runs), and gives up C4's Fig 1b ordering, which the print holds.

## lamina-79q: lever drop, the C2b diagnosis, and a setting with five levers

Kit circuit (FP32), speed 1, the same measures and sampling as above, seed 1. Raw output is in `out/lever-drop-and-c2b-diag.txt`,
`out/core5-sweep-and-scramble.txt` and `out/core5-cg4.txt`; the specs (run descriptions, one task per setting and measure) are `out/*.spec`; `minimal.sh` runs them.

### Lever drop

`g11n125` with one lever put back at print each time (each returned to its printed value in turn; H counts as one lever, both areas). C4 is the Fig 1b ordering (readout cell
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

- No single lever restores Fig 1b. Every one-lever return leaves the flanker effect suppressive (the flankers lower the readout).
- Six levers are not needed for C2a, C3 or the Fig 3e ordering: W-, the H scales, V2 T+, psi, T- and phi. W- is exactly inert on
  this scene set: the three measures match `g11n125` in every printed digit. (Eq 19 passes W- m through the Hill signal (a sigmoid with
  exponent 6 and knee 1.1), so a scale on W- changes nothing while m stays well under the knee; that reading was not checked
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
an effect this size. No lever on attention was searched. Correction (2026-12-12): this margin is the third digit of a latched state, not a measured enhancement (Corrections of 2026-12-12 below).

Departures from print, five levers (the other seven of `g11n125` are at print):

| Lever | Print | `core5-cg4` | Source |
|---|---|---|---|
| W+ scale (`wPlusScale`) | 1 | 0.5254 | G&W 2001 (CerCor) name the W+ scale as a stability parameter: W+ reduced 50% keeps their bipole rule, 60% loses it (ledger N6, N7). This is 47% down, inside the band; the value is from the search. |
| complex-cell gain (`cGain`) | 1 | 4 | Scales C of eq 12. G&W's pooled C carries an omega correction (omega 6) that R&G 2001 omit, so a bottom-up gain has precedent in kind; the size is from the sweep above (Fig 1b needs 3 to 8). |
| lambda (eq 20; the gain on layer 4 output feeding layer 2/3) | 1.5 | 0.9897 | R&G and TR-98 print 1.5, G&W CerCor and TR-00 print 1.25; 0.99 matches neither. From the search. |
| V1 T+ scale (`tPlusV1Scale`) | 1 | 0.7801 | G&W: T+ reduced 30% keeps the bipole rule, 50% partly loses it, tau named a stability parameter (ledger N6, N7). 22% is inside the band; the value is from the search. |
| Gamma (eq 13; the output threshold, for every F in both areas) | 0.2 | 0.2582 | R&G: smaller Gamma allows stronger grouping, larger needs stronger attention; G&W use 0.1. This setting goes the other way. From the search. |

Two of the five (W+, V1 T+) sit inside G&W's published tolerance. The other three have no paper source for the value, and Gamma
moves against both papers' direction. All five values except the gain are the searched values of `g11n125`, not re-searched here.

### C2b diagnosis (the two-orientation lattice)

Hypothesis from the earlier record: on a lattice with two orientations a 60-degree bar is closer to the vertical plane, so the
declared 30-then-60 ordering partly measures the lattice. Tested on `g11n125` (24 stimuli, jitters (the angle each path bar is turned by) 0 to 90 in steps of 15, the
response of one isolated bar at the same angles, then a collinear-versus-staggered control), `out/lever-drop-and-c2b-diag.txt` and
`out/core5-sweep-and-scramble.txt`:

- The raster (the pixel grid the bars are drawn on) collapses angles and changes the footprint (the pixels each bar covers). For the path elements (centres on half-integers) jitters 0 and 15 give
  the same Delta in all 24 stimuli, to four digits, and so do 75 and 90, so those pairs are the same pixels. For the isolated bar
  (centre row 9.5, column 24) the pixel counts are 10, 6, 10, 6, 8, 8, 12 at 0, 15, 30, 45, 60, 75, 90 degrees, and 60 and 75
  give the same response. A bar's footprint changes with its angle, so the response changes with it.
- The order is reversed with no path at all. One isolated bar of strength 0.2 gives a V2 response in its dominant plane of 0.272
  at 30 degrees and 0.377 at 60, so the 60-degree element is the stronger one before any context acts. The path Delta
  (path elements minus the same distractors) reads 0.011 at 30 and 0.027 at 60, in the same direction.
- A non-collinear control (bars side by side, not lined up) does no worse than the path. At jitter 90 the path elements are vertical bars side by side, which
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

The C2b stimulus and measure were redrawn after the diagnosis above. This section replaces the old C2b measure
(the 20 x 48 path among 18 random-angle distractors, scored by Delta). The old measure stays selectable as `c2b` and its record
above stands. The new one is `c2b2` in the kit (the redraw on the 40 x 96 picture). Everything below is fixed before the first circuit run on it (a declaration is the test, its rules and its stopping rule, written before the run).

Why the old one fails as a test: the raster gave each bar 6 to 12 pixels depending on its angle, with 0/15 and 75/90 on the same
pixels, and the two-orientation lattice makes an element's own response depend on its angle. Delta, path minus distractors, then
measures the element, not contour integration. The redraw holds every element's rendering fixed and takes the difference between a
collinear and a staggered arrangement of the same elements.

Stimulus (`LaminartC2bRedraw`, test code, not the circuit):

- The canvas is 40 x 96 cells, twice the old 20 x 48 in each direction. All lengths are doubled: bar half length 4 and half thickness 2
  (an 8 x 4 bar, area 32), path spacing 16, minimum centre distance between elements 10. Coordinates are continuous, pixel (r, c) covering
  [r, r+1) x [c, c+1).
- Each element is drawn at 8 x 8 subsamples per pixel, the coverage is box-filtered to the pixel, and the element is then scaled so that its
  summed luminance (the total brightness of its pixels) is exactly strength x 32 at every angle (the scale is about 1; it only removes the discretisation error of the coverage).
  Path elements and distractors alike.
- A stimulus has a strength U[0.10, 0.30], a path of 5 elements at spacing 16 whose centres lie on pixel edges (row 12 to 28, first column 12 to
  22, both in steps of 2), each turned by its own sign (random, fixed per stimulus) times beta (the bend angle), beta in {0, 30, 60} degrees, and distractors
  at random angles U[0, 180). Distractor centres are integers, rows 5 to 35, columns 5 to 91, at least 10 from every path centre in either
  arrangement and from each other. The old count of 18 doubled is 36 attempts; at this minimum distance the canvas takes fewer (50000
  tries, then stop). The render check below reports the count.
- Staggered arrangement: the same five elements at the same angles, element i moved 6 rows down (i even) or up (i odd), the doubled
  equivalent of the diagnostic's 3. A shift of whole rows leaves each rendering the same pixel pattern, translated, and the distractors are the same
  rasters in both arms.

Measure: the response of an element is the luminance-weighted mean, over its pixels, of the larger of [z]+ (the positive part of the layer 2/3 pyramid's activity z) in the two V2 planes (the kit's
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

A risk declared before the run: the W+ kernel (the weight pattern a cell sends to its neighbours; here 13 x 13 cells, reaching 6 cells out) is not rescaled with the picture. The end-to-end gap between
collinear bars is 8 cells here against 4 in the old stimulus, so a bar end sees its neighbour only through the middle of the gap. A
gain(0) interval that does not clear zero would then say the kernel does not reach, not that the circuit does not integrate, and would say nothing about 30
against 60. The test is run as approved.

C1, C2a, C3 and C4 do not call the C2b stimulus or measure (C1 uses the blank, speckle, strip and line scenes, C2a the 12 x 52 line scenes, C3 the
two-bar scenes, C4 the Fig 1b and Fig 3 stimuli; the path renderer is used by the kit's `c2b`, the FP64 `c2b`, the diagnostics and
`LaminartCapabilityTest` only), so they are unaffected by the redraw and are not rerun.

### Render check (before the run)

A render check draws the stimuli and tests the drawing rules, with no circuit: `out/c2b-redraw-render-check.txt`, seed 1001, the first 36 stimuli, each at beta 0, 30, 60 in both arrangements (4266 elements):

- Summed luminance of an element: strength x 32 at every angle; the largest deviation over all 4266 elements is 9e-16. For the isolated element at
  strength 0.2 it is 6.4000 at 0, 15, 30, 45, 60, 75 and 90 degrees.
- Pixel patterns: 32, 44, 46, 46, 46, 44, 32 pixels with luminance at 0 to 90 degrees. The largest absolute difference between the rasters of two
  angles among 0/15/30/45/60 is 0.1436 at the closest pair (15 and 30; 30 and 45, and 45 and 60, are 0.1500; 0 and 15 are 0.1750), 72% of the 0.2 strength,
  so the five patterns are distinct. 0 and 90 differ by 0.2 (a horizontal and a vertical bar).
- Staggered path elements equal their collinear twin, pixel for pixel and in luminance, after a shift of 6 rows (largest difference 0.0). The
  distractor rasters are the same in both arms (0.0).
- Distractors placed per stimulus: min 11, mean 14.8, max 19 (of 36 attempts). The smallest centre distance between two elements drawn together
  is 10.00. No two elements share a pixel (the render stops with an error if they do); none leaves the image.

### Result of the redraw, `core5-cg4`, kit, speed 1, seed 1001, one run

Raw output: `out/c2b-redraw-core5-cg4.txt`. The cap was reached (n = 36, the most stimuli a run may use): at 12 and 24 no interval had its upper end below zero and not all three were above it. The run took 11192 s on lab-m (an 8-core, 16 GB job class) on qwent (a lab host).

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

- Isolated element, strength 0.2, centre (20, 48), V2 larger-of-planes (the larger of the two V2 planes at each pixel, weighted by brightness): 0.1576, 0.1577, 0.1422, 0.1581, 0.1354, 0.1485, 0.1544 at 0, 15, 30, 45, 60, 75, 90 degrees
  (V1: 0.1998, 0.1955, 0.1935, 0.2174, 0.1890, 0.1902, 0.1992). The spread in V2 is 0.135 to 0.158. Under the old rendering one bar read 0.272 at 30 and 0.377 at 60 (g11n125). Under the
  new one 30 is above 60 by 0.007. V2 plane 1 (horizontal) leads at 0, 15, 30 and 45 degrees and plane 0 at 75 and 90; the two planes are nearly equal at 60.
- The old Delta (path minus distractor mean, collinear arrangement) on the new stimuli: Delta(0) 0.0221 [0.0113, 0.0329], Delta(30) -0.0102 [-0.0133, -0.0071], Delta(60) -0.0152 [-0.0192, -0.0112];
  paired 0-30 0.0323 [0.0209, 0.0437], paired 30-60 0.0050 [0.0025, 0.0075]. All three old intervals clear zero, so the old test would read as met here. The ordering follows the isolated responses above
  (0 degrees strongest, then 30, then 60) while the contour gain is zero: Delta reads the element and the lattice, which is what the redraw was meant to remove.
- V1 contour gain: gain(0) -0.0005 [-0.0012, 0.0003]; gain(0) - gain(30) -0.0005 [-0.0010, 0.0001]; gain(30) - gain(60) 0.0003 [-0.0001, 0.0008].

C1, C2a, C3 and C4 are unaffected (they do not use the C2b stimulus) and were not rerun. The capability bar is still not met, on C2b alone; the C2b the redraw defines has no usable
reading at this geometry.

## C2b redraw at original scale (declared 2026-12-10, before any run)

One rerun of the C2b redraw was made at the original 20 x 48 scale, after the 40 x 96 result above (gain(0) -0.0015
[-0.0036, 0.0006], n = 36). This section replaces the 40 x 96 declaration as the C2b measure (a declaration is the test, its rules and its stopping rule, written before the run). That declaration and its result stay as
recorded; its measure stays selectable as `c2b2`, the old C2b as `c2b`. The new measure is `c2b3` in the kit. Everything below is fixed
before the first circuit run on it; one run, and no variant after it.

Why: on the doubled picture the end-to-end gap between collinear bars was 8 cells and the W+ kernel (13 x 13) reaches 6, so the path was
outside the bipole's reach. At the original scale the end-to-end gap is 4 (spacing 8, bar length 4), inside the reach of 6. The earlier
footprint-controlled diagnostic at this scale (spacing 8, gap 4, jagged rasters, seed 1, 24 stimuli) read +0.0183 [0.0160, 0.0206] at 0
degrees on `core5-cg4`.

Stimulus (`LaminartC2bRedraw.ORIGINAL`, test side). The numbers are the old C2b's, read from `LaminartCapability` (PATH_ROWS 20, PATH_COLS 48,
PATH_N 5, PATH_SPACING 8, DIST_N 18, ELEM_HALF_LEN 2, ELEM_HALF_THICK 1, minimum distance 5.0) and converted from the old index
coordinates (pixel r at r) to the redraw's continuous coordinates (pixel r covers [r, r+1)) by adding 0.5:

- Canvas 20 x 48. Bars 4 x 2 (half length 2, half thickness 1, area 8), a path of 5 at spacing 8, so the end-to-end gap (the empty space between the ends of two bars in a line) is 4. Coordinates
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
- Path elements are turned by their own sign (random, fixed per stimulus) times beta (the bend angle), beta in {0, 30, 60} degrees; strength U[0.10, 0.30].
- Rendering: each element at 8 x 8 subsamples per pixel, box-filtered to the pixel, then scaled so its summed luminance is exactly strength x 8
  at every angle. Path elements and distractors alike.
- Staggered arrangement: the same five elements at the same angles, element i moved 3 rows down (i even) or up (i odd). This is the original-scale equivalent
  of the 40 x 96 run's 6 rows (half of it). A shift of whole rows leaves each rendering the same pixel pattern, translated. Adjacent staggered
  elements are 6 rows and 8 columns apart (centre distance 10); an element is never drawn with its own collinear twin; the distractors are
  the same rasters in both arms. The render check tests that elements share no pixel and that centre distances hold; 3 rows is kept if it passes,
  and the smallest shift that passes is taken if it does not (declared now, before the check).

Measure, intervals and sampling: those of the 40 x 96 declaration, unchanged. The response of an element is the luminance-weighted mean, over
its pixels, of the larger of [z]+ (the positive part of the layer 2/3 pyramid's activity z) in the two V2 planes; the contour gain of one stimulus at beta is the mean response of the five path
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

Raw output: `out/c2b3-core5-cg4.txt`. The run stopped at n = 12: the upper end (the top of the 95% interval) of the gain(30) - gain(60) interval is below zero, which the declared rule treats as clearly failed.
It ran on hellmini (a macOS machine in the lab, job class lab-mac-m), 598 s; the earlier C2b runs were on Linux hosts (a Math intrinsic could differ in the last digits; not checked).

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

- Isolated element, strength 0.2, centre (10, 24), V2 larger-of-planes (the larger of the two V2 planes at each pixel, weighted by brightness): 0.3898, 0.2994, 0.2294, 0.1986, 0.2304, 0.3027, 0.3786 at 0, 15, 30, 45, 60, 75, 90 degrees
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

The print has two orientations. R&G 2001 (TR-00-008, the indexed paper store T3, `knowledge__art-papers`, chunk `b43b18e8` (a passage id)), after eq 10 (D, the oriented filter, at angle theta = pi (k-1) / K, k = 1 to 2K, "K being the total
number of orientations"): "For simplicity, the number of orientations was set to K = 2 (vertical and horizontal) in the present simulations." G&W (TR-2000, chunk `eec86b61`):
"In order to make the computer simulations tractable, the model presently represents only two orientations (vertical and horizontal)", and "If the model represented
intermediate orientations as well, then the relative iso-orientation bias would be smaller". The G&W kernel figure caption (chunk `02ebbffc`) shows the kernels of the vertical cells and
says those of the horizontal cells are not shown. R&G's own kernels (the weight patterns of their connections; Figs 7 and 8, read off the figures into numbers in `src/test/resources/.../kernels`) are drawn for the vertical plane, and the circuit already takes the
horizontal ones as the quarter turn of them (`rot90`). T+ and T- (eqs 20 and 21) are printed as 2 x 2 tables.

So the print gives a formula for the oriented filters at any K (eq 10; `LaminartFrontEnd` already builds them for any K) and gives no bipole kernel (W+, W-, H) or T entry for a plane
other than vertical and horizontal. Every K > 2 kernel below is an engineering choice, not the print's.

### The circuit (`LaminartOrientations`, main code, additive)

`new LaminartLattice(rows, cols, K)` with kernels from `LaminartOrientations.kernels(twoPlaneKernels, K)`. K = 2 returns the printed kernels and tables themselves, and the circuit is bit for bit what it was
(`LaminartCircuitOptionsTest` pins a state hash taken before `Options` existed). Plane k's offset axis is at angle pi k / K from the column axis (eq 10): plane 0 vertical, plane K/2 horizontal.

| Choice | What it is | Why |
|---|---|---|
| Rotation | A plane's W+, W- and H are the vertical plane's kernel turned to it, sampled by bilinear interpolation of the digitized grid (0 beyond it), support radius unchanged, then rescaled to the unturned kernel's mass (no rescale for a multiple of 90 degrees). The turn is taken in [-90, 90) degrees, so the horizontal plane is the existing `rot90` exactly. | The print's own way to get its second plane, extended to other angles. The digitized kernels are zero in the corners that a turn cuts. Rescaling: H is a one-pixel-wide line, and bilinear sampling of it at 45 degrees gained 10.6% of its mass in the first test, so each turned kernel is held to the unturned mass. |
| Source orientation | W+ and W- from a source at angle difference D to a target: cos^2 D times the same-orientation kernel plus sin^2 D times the cross-orientation kernel (cos^2 D is 1 at a difference of 0 degrees and 0 at 90). H joins a plane to itself only, as printed. | The print's two points (D = 0 and 90 degrees), joined by the simplest periodic weight. |
| T+ and T- | The printed diagonal and off-diagonal entries interpolated over the target's angle (cos^2 of its turn), then the same cos^2 D blend over source. | Keeps the printed vertical-horizontal asymmetry of T and reproduces both printed tables at K = 2. |
| Mass | Every sum over source orientation (W+, W-, T+, T-, eq 6's A, eq 7's B) is scaled by 2/K (so a uniform source gives a target the two-plane total). H is not. | With K planes the cos^2 weights sum to K/2 where two planes sum to 1, so 2/K gives a target the two-plane total from a uniform source, and a lever (W+ scale, T+ scale, ...) keeps its meaning. The test `aTargetReceivesTheTwoPlaneMass` pins it (W+, W-, H and T+ masses, every plane, K = 4, 6, 12). Declared as engineered, not fitted to C2b. |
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

- The circuit at six planes sits at a different operating point (the level it settles to). An isolated 0.2-strength element reaches V2 0.6717 (0 degrees), 0.6586 (30), 0.6525 (60), 0.6583 (90), against 0.23 at two planes, and each lands on its own plane (0 degrees in plane 3, 30 in plane 4, 60 in plane 5, 90 in plane 0). The 30 and 60 degree responses are matched (0.6586, 0.6525). The same level, 0.67, is the V2 value outside the line in every C2a sample (0.626 to 0.674 in V1) and the level C1's speckles, strips and offsets all end at (0.66 to 0.68, never decaying); only the decay family, which starts from a lowered state, ends low. The sheet is on a stored, saturated state whatever the input, which is what C1 and C2a measure directly. This is not a stable rest, so it is not the two-plane circuit with finer angles.
- With the elements at a ceiling, a contour gain has no room. The path elements' own plane at 0 degrees does show a collinear gain: plane 3 0.5906 collinear against 0.4917 staggered (+0.099). The planes beside it move the other way (plane 4 0.0347 against 0.1157, plane 2 0.1174 against 0.1438, plane 0 0.0756 against 0.0881). The declared response takes the larger over the six planes at each pixel, and its difference is -0.0089: the staggered arm's lost own-plane response is made up in the neighbouring planes, so the larger-of-planes response barely moves. The maximum itself is not in the output; this is read from the plane means.
- At 30 and 60 degrees the plane differences have no consistent sign. At 30: plane 4 (30 degrees) -0.0485, plane 2 (150 degrees, the other element orientation) +0.0151, plane 5 +0.0544, plane 3 -0.0592. At 60: plane 5 (60 degrees) +0.0608, plane 1 (120 degrees) +0.0002, plane 2 (150 degrees) +0.0531, plane 4 -0.0957. Plane 2 is 90 degrees from the 60 degree element and shows a 0.27 response and a +0.053 difference; the traces do not say why. The 30-versus-60 question does not arise: gain(0) fails first.
- C3: attended over none is below 1 because in 3 of 36 samples (2, 11, 33) attention takes the stored state down (V1 0.13, 0.06, 0.08 against 0.59 unattended). In the other 33 attended and unattended agree to the third digit. Attention alone stays subthreshold (0.113). The effect has the wrong sign here, which is not an enhancement.
- C4: FIG3B and FIG3C did not converge by t = 2500. With every cell at 0.63 the flanker effect at cells 17 and 18 is 0.0002 and the Fig 3e margins are the third digit.

Reading (withdrawn 2026-12-12: the build had three code defects, listed in Corrections of 2026-12-12 below; the measured cause of the saturated level was the 2/K factor on same-plane T and W, and this paragraph's reading of the blend is not supported). The 2/K mass normalization (the scaling in the choices table) makes the sum over source orientation of a uniform input equal to the two-plane total, but a coherent pattern in one plane now feeds the neighbouring planes at cos^2 30 = 0.75 and the self-gain through them is larger than at two planes, where the second plane is a quarter turn away. The loop gain (how strongly a pattern feeds back on itself) of an iso-oriented pattern is therefore higher at K = 6, and `core5-cg4`, which sits next to the stability edge (where the rest stops being stable) at two planes (lambda 0.9897), is past it. This is a reading of the resting state's saturation, not a measured eigenvalue. The result is: `core5-cg4` is a setting of the two-plane circuit; at six planes with these kernels, C2b is not testable at that setting because C1 and C2a already fail. Re-tuning the levers at K = 6 (or changing the blend or the normalization) would be a different, separately declared experiment; none was run here.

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
- `LaminartC2b4` (test side, lamina-ucl, 2026-12-12): the c2b4 stimulus (12 x 1 bars at random sub-pixel phases, retinal drive equal by construction, disjoint footprints, 36 x 88; `LaminartC2b4.GEO`), its render check (`LaminartMinimal c2b4check SEED N [OUT]`) and the measure; `LaminartC2bRedraw.Geo` gained a `phased` flag (a compat constructor leaves `ORIGINAL` and `DOUBLED` bit for bit as they were) and `measure()`. `ContinuumFrontEnd` (test side) evaluates eqs 1 to 4 and 8 to 12 in the continuum for a straight bar, the check on the lattice front end's tuning. `c2b4.sh` is the launcher of the c2b4 run under the sequential rule. `LaminartC2b4Test` pins the design's properties.
- `LaminartOrientations` (main, lamina-jho, additive): `kernels(twoPlaneKernels, K)` and `tMatrix` for K planes (K even, >= 2; K = 2 returns the printed objects), `massScale(K)` = 2/K (used by `LaminartFrontEnd.feedback` for eqs 6 and 7 and by the kernels).
  `LaminartCircuit` takes the T tables per instance. Test side: `Setting` has a sixth component `orientations` and a spec key `K`; `Snap` has `planes()` and `horizontal()`; `LaminartC2bRedraw` takes the larger over all planes and prints per-plane traces. `jho.sh` is the launcher of the K = 6 run.
- `run.sh` runs one measure set, `confirm.sh` the confirmation (copy, then kit), `followup.sh` the short samples, the print comparison and the tests.
- `out/jho-tests.txt` (76,644 bytes): the Maven output of the lamina-jho test run in the Tests section below (851 run, 0 failures), on qwent from a scratch clone, with the lab-remote header lines.
- `rdr101-heap.sh` (from 2d4e940, lamina-82r.22): runs `Rdr101Heap`, the heap of one K = 12 calibration circuit by lattice, under `-Xmx12g`; 2d4e940's message records the sizes it measured (703 MB on 12 x 52, 4,880 MB on 40 x 96). No other document cites the script.
- `out/rdr101-hscale-footprint.txt` (4,925 bytes): the output of `HScaleProbe` (lamina-c24): the R11 support contrast C30/C0 and C60/C0 under five readings of RGM eq 22's (m, n) scale, each read by pixel coverage and by element footprint, seed 2001, 36 stimuli, and r with distractors. No document cites the file by name; the RDR-101 section below (lamina-c24) reports the support ratios of the production kernel.

## Tests

Each entry gives the Maven test command (Maven is the build tool; `-Dtest` picks the test classes), the host it ran on, and its job class (`lab-m` is an 8-core, 16 GB class).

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

- lamina-jho: K = 6 at `core5-cg4` saturated (C1 and C2a fail), on a build with three code defects (Corrections of 2026-12-12); the 30-versus-60 question is open at K > 2, and the K = 6 failure is not evidence about it. Not done and not declared: K = 6 with the corrected kernels, a different source blend.
- c2b4 (lamina-ucl, lamina-88e): C2b is met at K = 2 on `c2b4` (n = 24 independent random stimuli; the sequential interval is over stimuli, so no second seed is needed). Not done: the other bars read with c2b4 as the C2b measure of record (C1 to C4 are unaffected by the stimulus), K = 12 on c2b4 (about 24 hours at 8 cores if its settles stop as K = 2's did), the ratio r recomputed on c2b4 elements for K = 12's go/no-go.
- C2b: at the original scale the redraw reads contour gain 0.0183 [0.0129, 0.0238] at 0 degrees and a reversed 30-versus-60 pairing (-0.0127 [-0.0194, -0.0061]); the doubled picture's zero fits the
  kernel's reach (not tested separately). Not met; no further variants were approved.
- Done in lamina-79q: the minimal set (five levers) and C4. Not done: C2b, which fails on the 30-60 pairing; the gain's window for
  C2b (only 17.7 and 4 were run); a gain of 5; a second seed for `core5-cg4`; the FP64 copy at `core5-cg4`.
- No attention lever exists in `Options`; attention enhancement is 0.2% (V1) and 1.8% (V2) at `core5-cg4`.
- The kit's C1 decay is looser than the copy's at `g11n125`; at `core5-cg4` it is 12/12.
- `core5` at gain 17.7 had its C1 started and stopped unfinished (no result).

## Corrections of 2026-12-12: the K = 6 build, the C3 margin, and the c2b3 element (lamina-c6e, lamina-ucl)

A code audit of the kernels and stimuli (lamina-c6e, lamina-ucl) found three things that change how earlier results here are read. No recorded number changed; what each result is evidence for did.

The K = 6 build is confounded (lamina-jho, 38a5b80; `out/jho-c2b3-k6.txt`, `out/jho-c1c4-k6.txt`). It had three defects, each a code defect and not a property of six planes.

- The front end's oriented filter (eq 10) was point-sampled at 30-degree steps. Its positive lobe sums to 0.229 on the axis planes and 0.275 on the oblique ones (0.383 in the continuum), so the tuning was inverted on the axis planes: an aligned 0-degree edge drives the planes 30 degrees off at 0.763, above its own plane's 0.659, and oblique edges drive their own plane 38% harder than axis edges (own plane 0.909).
- H, the vertical plane's kernel turned by bilinear interpolation, kept 0.91 of its mass on the line through the source along the axis planes and 0.75 along the 30 and 60 degree planes.
- Every sum over source orientation was scaled by 2/K, including the same-plane T and W terms, which have one source plane. At K = 6 that is a third of the print's same-plane T+ and W. Restoring the print's T and W takes the isolated 0.2-strength element's V2 from 0.6717 to 0.3759 (0.3889 with H divided by 3 instead). The K = 12 construction already drops the 2/K factor.

So the K = 6 failure (gain(0) -0.0089, C1 to C4 lost, the saturated state at 0.67) says what that build did and is not evidence that more orientation planes fail. The reading at "Reading." under the K = 6 result, that the 2/K normalization raised the loop gain, names a real defect and is replaced by this one: the isolated-element level was the 2/K factor on T and W, a measured effect (above).

C3's margin at `core5-cg4` measures the latch, not an enhancement. The 0.2% (V1) and 1.8% (V2) attended-over-none gains are the z/H loop's upper stable state at complex-cell gain 4, a value the search chose. A probe over C3's own scenes (`twoBars`, seed 1, six scenes, bar strength 0.175 to 0.291, the other `core5-cg4` levers fixed, gain varied; a scratch probe, `C3GainProbe`, not committed) gives:

| cGain | mean unattended z, V1 / V2 | mean attended over unattended, V1 / V2 | what the bars do |
|---|---|---|---|
| 1 | 0.295 / 0.209 | 1.278 / infinite (unattended V2 is 0 on 3 of 6 bars) | bistable: the three weakest bars (strength 0.175 to 0.228) settle at V1 0.22 to 0.25 and V2 0 unattended and at V1 0.34 to 0.36 and V2 0.38 to 0.42 attended; the other three latch both ways |
| 2 | 0.368 / 0.420 | 1.0025 / 1.0163 | every bar at V1 0.367 to 0.370, V2 0.419 to 0.421 |
| 4 | 0.365 / 0.418 | 1.0024 / 1.0178 | every bar at V1 0.361 to 0.369, V2 0.415 to 0.420 |
| 8 | 0.362 / 0.416 | 1.0101 / 1.0210 | every bar at V1 0.360 to 0.364, V2 0.414 to 0.416 |

At gains 2 to 8 the bar's response does not depend on its strength (a 1.7-fold range) and attention moves it by 0.2 to 1%. At gain 1 attention lifts weak bars from nothing to the latch, which is an enhancement in the sense of the test and a different circuit from the one that holds C1. C3 as declared (ratio interval above 1) is met at gain 4, and what it measures there is the third digit of a latched state. The same holds in `docs/laminart/matching/README.md`, whose 0.2% and 1.8% are the same numbers.

The c2b3 element is not drive-matched and is not tuned. The audit measured, on the feed-forward front end (strength 0.2):

- At equal luminance the 0-degree element renders as a sharp pixel-aligned block and the 30 and 60 degree ones as anti-aliased: retinal drive (sum of |u|, eqs 1 to 3) is 1.522 at 0 and 90 degrees, 1.238 at 15 and 75, 1.158 at 30 and 60, 1.247 at 45, so the 0-degree path element gets 31% more drive than a 30 or 60 element. The K = 12 complex-cell total is 12.29 at 0 degrees and 9.84 at 30 and 60 (K = 2: 2.74 and 2.39). The 30 and 60 degree elements are drive-equal, so C30 against C60 is not confounded and C0 against C30 is. A drive-matched probe at K = 2 (seed 1001, 8 of 12 stimuli) read gain(0) 0.0130 as rendered and 0.0217 with the 0-degree path elements scaled by 0.761; gain(0) - gain(30) stayed positive in 8 of 8 (0.0113 and 0.0201). At K = 2 the confound understated gain(0) and did not make the met difference. At K = 12 it is untested.
- A 4 x 2 element has no orientation tuning at K = 2 at 30 and 60 degrees (the planes are equal or inverted), and at K = 12 its own plane leads in 11 of 24 sub-pixel phases at 0 degrees and 14 of 24 at 45. What separates the three jitter angles in c2b3 is the footprint, not the plane.
- The dilated footprints (pixels and 8-neighbour ring) of path and distractor elements share cells: 17.6% of the path elements' footprint cells in c2b3.

## C2b stimulus c2b4 (lamina-ucl; declared 2026-12-12, before any run of it)

`LaminartC2b4` (test side) replaces c2b3 as the C2b measure at every K. c2b3, c2b2 and their records stand as recorded; the records of this README that name `c2b3` are results on that stimulus.

### Design

The contour measure is c2b3's: five path elements among distractors, turned by beta 0, 30 or 60 degrees (random sign per element), gain = the response with the path collinear minus the same elements staggered, readout the mean of [z]+ over each element's footprint (pixels and 8-neighbour ring, a shared cell assigned to neither), three paired contrasts (gain(0), gain(0) - gain(30), gain(30) - gain(60)). Three things about the element change.

- Length: a 12 x 1 bar (half length 6, half thickness 0.5) in place of 4 x 2. A 12 x 1 bar is tuned at the plane spacing of K = 2 (own plane the maximum of the two in 24 of 24 sub-pixel phases at every angle; own plane over the other: 8.3 at 0 degrees, 9.5 at 90, 2.3 at 15, and 1.37 on average (smallest 1.29) at 30 and 60), and at K = 12 (table below).
- Phase and drive: every element at every angle is rendered at a random sub-pixel phase in each axis (centre row and column plus U[0, 1)), with the pixel coverage (16 x 16 sub-samples) scaled so that the retinal drive, sum of u+ and u- over the image, equals strength times a unit. The unit is the drive of a pixel-aligned horizontal 12 x 1 bar of luminance 1, 15.005857. Strength is U[0.10, 0.30] per stimulus, the range of c2b3. The retina is linear and positively homogeneous (eqs 1 to 3 with zero padding), so the scale is exact, and it does not depend on K. The luminance sum of an element at 0 or 90 degrees varies from 2.44 to 3.93 across phases at equal drive.
- Geometry: spacing 16 columns (end-to-end gap 4, inside the W+ reach of 6, as in c2b3), staggered twin the same column and phase 3 rows up (even elements) or down (odd), canvas 36 x 88 (3168 cells; c2b3's is 960). The canvas is larger because the footprints of the elements must be disjoint: the path band (a 60-degree element's half height, the 3-row stagger, the phase and the footprint ring) is 22 rows, and a distractor is accepted only if its footprint shares no cell with any path rendering (every beta, both arms) or any earlier distractor and lies at least one pixel inside the border. Up to 18 distractors are drawn (an angle U[0, 180) each, as in c2b3) and 10 to 13 are placed.

K = 12, the lattice front end against eqs 1 to 4 and 8 to 12 evaluated in the continuum (double precision, a sub-grid of 1/16 cell, no lattice; `ContinuumFrontEnd`), footprint-summed C by plane, 12 random sub-pixel phases per angle on a 24 x 24 canvas (`LaminartC2b4Test`):

| Angle (degrees) | Own plane | Lattice front end: own plane the maximum in | Lattice: own plane over the best other (worst of 12 phases) | Continuum: worst margin, 3 phases |
|---|---|---|---|---|
| 0 | 6 | 12 of 12 | 1.085 | 1.164 (6 phases; 0.917 over 24 phases, own plane the maximum in 18 of 24) |
| 15 | 7 | 12 of 12 | 1.223 | 1.303 |
| 30 | 8 | 12 of 12 | 1.231 | 1.320 |
| 45 | 9 | 12 of 12 | 1.145 | not run |
| 60 | 10 | 12 of 12 | 1.228 | 1.316 |
| 75 | 11 | 12 of 12 | 1.219 | 1.318 |
| 90 | 0 | 12 of 12 | 1.093 | 0.988 (6 phases; 0.988 over 19 of 24 own-plane maxima) |

The own plane is the maximum on the lattice front end for every angle and phase tried. The margin at 0 and 90 degrees is thin (1.09, against 1.2 to 1.26 at the others), and the continuum agrees on average there (mean margin 1.36 at 0 degrees, 1.43 at 90) and not at every phase. The lattice front end's total C is 0.52 to 0.76 of the continuum's over a footprint (the lattice's known sub-cell shortfall: 0.59 to 0.63 at 15 to 75 degrees). The c2b3 4 x 2 element on the same front end: own plane the maximum in 11 of 24 phases at 0 degrees, 15 of 24 at 15, 24 of 24 at 30, 14 of 24 at 45, 24 of 24 at 60, 15 of 24 at 75, 14 of 24 at 90. Longer bars tune better at 0 and 90 degrees (16 x 1: 23 and 24 of 24 in the continuum) at the cost of canvas (about 112 columns); 12 x 1 is the design.

### Render check (no circuit; `out/c2b4-render-check.txt`, `LaminartMinimal c2b4check 2001 36`)

Seed 2001, 36 stimuli, beta 0, 30, 60, both arms: 216 pictures, 3,522 elements. Largest relative error of sum |u| against strength times the unit: 1.7e-7. Pictures in which two elements share a footprint cell: 0 of 216. The staggered path elements equal their collinear twins shifted by 3 rows (largest difference 0), and the distractor rasters are identical in the two arms. Distractors per stimulus: 10 to 13 (mean 11.3). Mean |angle - 90| of a distractor 55.5 degrees (45 for U[0, 180)): the generator's rejection of footprint clashes prefers elements that fit, so near-horizontal and near-vertical distractors are under-represented. Path element phases: mean row phase 0.492, mean column phase 0.522 (0.5 expected).

### Declared run (lamina-88e): K = 2, `core5-cg4`

`LaminartCapabilityKit "core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=2" c2b4 2001 THREADS OUT sequential R`, kit, speed 1, seed 2001, the sequential rule of RDR-101 Phase 3 (`KitSequentialRun.c2b`: looks at n = 8, 16, 24, 36, each contrast its own boundary and futility, arms dropped once no undecided contrast needs them). Launcher `c2b4.sh`.

- The go/no-go at look 1 compares E = r gain(0) with 0.488 s_hat; r is required. RDR-101's r (0.1498, K = 12 V2 support) describes the K = 12 circuit and would stop this run at look 1 (E about 0.0027 against 0.488 s_hat about 0.0041 to 0.0051). The K = 2 run is a measurement of the stimulus, not a power decision for K = 12, so r = 1 is given, which keeps the go/no-go from stopping it unless gain(0) falls under 0.488 s_hat. The file records E and 0.488 s_hat at look 1.
- No bar is declared for this run. gain(0), gain(30) and gain(0) - gain(30) are reported against c2b3's record at K = 2 (seed 2001, n = 12): gain(0) 0.0183 [0.0129, 0.0238], gain(30) -0.0067, gain(60) 0.0060, gain(0) - gain(30) 0.0251 [0.0190, 0.0312], gain(30) - gain(60) -0.0127 [-0.0194, -0.0061]. The run ends by the sequential rule.
- The V1 gains and the per-plane means of each sample are in the same record. (The declaration named an isolated-element diagnostic as well; it was not run, and the kit's launcher has no entry for it at c2b4.)
- K = 12 is not run here.

### Result, K = 2, `core5-cg4`, kit, seed 2001, one run (2026-12-12)

Run on hellmini (`lab-mac-m`, 6 cores granted, 8 threads) through `lab-remote` from `c2b4.sh 2 8 1`; file `out/c2b4-core5-cg4-k2.txt`. The sequential rule stopped at look 3 (n = 24) with all three contrasts met. C2b on c2b4 is met at K = 2.

| Contrast (V2) | c2b4, K = 2 | c2b3, K = 2 (n = 12) |
|---|---|---|
| gain(0) | 0.0152 [0.0046, 0.0258], n = 8 (t 13.49 against 9.399, met at look 1) | 0.0183 [0.0129, 0.0238] |
| gain(30) | 0.0013 (n = 24; 0.0008 over the first 8) | -0.0067 |
| gain(60) | -0.0003 (n = 24) | 0.0060 |
| gain(0) - gain(30) | 0.0144 [0.0027, 0.0262], n = 8 (t 11.55, met at look 1) | 0.0251 [0.0190, 0.0312] |
| gain(30) - gain(60) | 0.0016 [0.0005, 0.0027], n = 24 (t 3.81 against 2.625, met at look 3) | -0.0127 [-0.0194, -0.0061] |
| V1 gain(0), gain(30), gain(60) (diagnostic) | 0.0020 (n = 8), 0.0001, 0.0001 (n = 24) | |

The intervals are the sequential ones of the look that decided each contrast (the multiplier is the boundary of that look, not t(0.975)). gain(0) and gain(0) - gain(30) were decided at look 1 and their arms dropped, so their means are over the first 8 stimuli; the 30 and 60 arms ran to 24. The go/no-go at look 1: E = 0.0152 (r = 1), 0.488 s_hat = 0.00092, result GO. s_hat, the SD of the 30-60 differences, is 0.0019 at look 1 and 0.0021 at n = 24, where c2b3's equivalent was 0.0085 to 0.0105 (R1): the contrasts are five times quieter, which is what drive matching and disjoint footprints buy. The minimum detectable effect of the 30-60 contrast at n = 24 is 0.0010 and its mean is 0.0016.

What this says and does not. The 30-versus-60 ordering that c2b3 reversed at K = 2 (-0.0127) is positive on c2b4 (+0.0016), and gain(0) - gain(30) is positive in both. c2b4 differs from c2b3 in element length, spacing, canvas, phase and drive at once, so the run does not say which change moved the sign; the drive-matched probe on c2b3's elements (above) left gain(0) - gain(30) positive and did not test 30 against 60. One seed, one run. The 30-60 effect is small in absolute terms (0.0016 against a gain(0) of 0.0152) and its interval's lower end is 0.0005. K = 12 on c2b4 is not run, so whether twelve planes order the contrasts more strongly is untested; K = 2 already meets all three declared bounds.

Cost, measured: 112 settles (look 1: 8 stimuli at 6 settles each; looks 2 and 3: 16 stimuli at 4 each, arm 0 dropped) in 3,442 s wall on 6 cores, 30.7 s per settle, about 185 core-seconds. c2b3's K = 2 run took 598 s for 72 settles (8.3 s per settle, hellmini, the same grant): 3.7 times per settle, the 3.3 times of the cell count. At the RDR's measured step cost (K = 12 117 ms against K = 2 3.5 ms at 20 x 48, a factor 33) a c2b4 K = 12 settle at the same step count as these K = 2 settles costs about 33 times as much: about 6,100 core-seconds, and the same 112-settle run (stopping at look 3, as K = 2 did) about 190 core-hours, 24 hours at 8 cores; if K = 12 settles run to the cap of t 2500 (25,000 steps) instead of stopping early, up to four times that. The RDR's earlier figure for a run to n = 36 with every arm (170 to 245 hours) stands as the upper end.

## RDR-101: K = 12 declaration, support ratio and E0 pre-check (lamina-82r.20; recorded before any Phase 2 run)

RDR-101 (a design record, docs/rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md, accepted) declares a K = 12 circuit (twelve orientation planes) at
`core5-cg4`, one calibrated gain A_m (the strength of the orientation-competition term from Bhatt, Carpenter and Grossberg 2007, printed at 2.5), and the bars below. Everything from "The declaration" to the end of this section is copied from
the RDR at commit f994db9 (its last change; the working tree at bb2de50 is identical): the calibration target and procedure
(Calibration of the loop, and Phase 2), the setting, the Phase 3 bars and stopping rule, the C2b go/no-go, the fallback and the
failure readings. Nothing declared there changes after a run; a result that seems to call for a change is recorded and goes to the owner.

A C2b result at K = 12 rests on an engineered H scale (a rescale of the horizontal kernel H that the RDR chose, not one printed). RGM eq 26 (Ross, Grossberg and Mingolla 2000, a kernel for 12 orientations) at its printed index scale gives the 30-degree pairs of `c2b3` no
collinear support, so the RDR evaluates eq 26's curvature and co-circular factors (the parts that favour a smooth bend and a circle through both bars) on lattice cells (R11, RDR-101's finding on H support) and rescales each target
plane's whole H kernel so a straight collinear line of that plane's own sources supports its target as the axis planes' does (the H
provenance row, RDR Step 4). That choice was made on geometry before any circuit run, and it is a measured property of that kernel,
not of RGM's print, that the circuit's C2b can grade. At seed 2001 the production kernel does not order the three contrasts
C0 > C30 > C60 (below). A C2b verdict, met or not, is a verdict on the circuit with this kernel.

### K = 12 front end: H mass, drive per plane and settling (audit of 2026-12-12)

Measured at commit fa6c71d, where H is area-sampled (probes FE12, Warm, HMass, Bip and a kernel-reading probe; not committed). The mass per target, summed over all 12 source planes, is 26 to 31 in V1 and 33 to 40 in V2. The printed K = 2 same-plane mass is 7.69 (V1) and 7.10 (V2), so the K = 12 sums are 3.4 to 4.0 and 4.6 to 5.6 times it. The same-plane mass alone is 3.45 to 4.07 in V1, and the two neighbouring planes (plus or minus one) carry 5.5 to 6.4, more than the same plane. The all-source W+ and W- masses equal the print exactly. The residual per-plane H rescale of 1.08 to 1.24 converges under sub-sampling (8 x 8 against 32 x 32 within 0.015) and is exactly 1 for a continuous band, so it comes from the lattice's staircase geometry and not from sampling. A kernel bin-centre reading moves mass by 2.7 to 3.4 percent (H) and 7.4 to 7.6 percent (W cross), and the front-end cuts (G_RADIUS 4, D_RADIUS 3, D_RADIUS_12 5) lose 0.09 percent of the filter; both are small against the levers moved.

The per-plane lobe normalisation in `LaminartFrontEnd` does not give the planes equal drive. On an aligned unit step edge (8 x 8 coverage, averaged over eight offsets, feedback-free), the own-plane C is 0.480 on the axis planes 0 and 6, 0.596 on planes 1 and 5, 0.625 on planes 2 and 4 and 0.648 on plane 3 (45 degrees). Area-sampling the filter does not remove the gap (0.473 against 0.606 to 0.634). The 0-degree path of C2b runs along the horizontal axis plane, so its elements get about 23 percent less drive than the 30- and 60-degree elements. Without the normalisation an axis edge is answered best by plane 1: the normalisation repairs the peak and not the equal drive. The asymmetry is measured. The reading of its cause, that the across-plane standard deviation of 0.5 is below the lattice's resolution, was not tested.

Settling. On the K = 12 8 x 16 line from rest, the z rate reaches a plateau of about 2e-5 at t 2000 to 2250. The window change then rises from 3.8e-4 at t 2500 to 2.2e-3 at t 3000, and the state reaches its fixed point at t 4196: a passage past a saddle, with no cycle. The rate rule (RATE_TOL 1e-5) stopped at t 3642, 7.8e-4 from the state at t 5000. The rate rule reads the distance to a fixed point as the rate divided by the slow eigenvalue (about 5e-3 on the K = 2 line at a rate of 1e-5), so it stops early on slow modes. Not tested: why the K = 12 12 x 52 line misses the fixed point by t 5000 (a full run takes about 53 minutes).

### Support ratio r and the E0 pre-check (RDR Step 4 and Phase 3)

C0, C30 and C60 are the grouping support an element receives from its neighbours along a path bent by 0, 30 and 60 degrees. r is (C30 - C60) / C0, the 30-versus-60 difference scaled by the 0-degree support. `Rdr101SupportTest` (`Rdr101Support`, no circuit loop) at bb2de50: the first 36 `c2b3` stimuli of the seed of record (2001), the
production K = 12 kernel with the collinear-line rescale, each element's activity spread over planes by the front end's measured
complex-cell response. r = (C30 - C60) / C0, and (C0 - C30) / C0 beside it. The four rows equal the RDR's Step 4 pins.

| area, sources | C0 | C30 | C60 | r = (C30 - C60) / C0 | (C0 - C30) / C0 | C0 > C30 > C60 |
|---|---|---|---|---|---|---|
| V1 with distractors | 0.0948 | 0.2554 | 0.3861 | -1.3795 | -1.6951 | no |
| V1 no distractors | 0.9878 | 1.2128 | 0.0992 | 1.1273 | -0.2277 | no |
| V2 with distractors | 0.3028 | 0.3908 | 0.2434 | 0.4867 | -0.2907 | no |
| V2 no distractors | 0.9157 | 1.0445 | 0.0961 | 1.0357 | -0.1406 | no |

The ordering C0 > C30 > C60 that the RDR expected of the production kernel is not met at this seed, in V1 or V2, with or without
distractors: C30 is above C0 in all four rows (and in V1 with distractors C60 is above C30 as well). r is the 30-60 difference over C0: it is positive in V2 with distractors because C30 exceeds C60, and it says nothing about where C0 sits.
The r that Phase 3's go/no-go uses is the V2 ratio with distractors, 0.4867.

E0, the expected 30-versus-60 separation, is r times the two-plane gain(0). It is compared with the minimum detectable effect (MDE, the smallest difference the test would reliably detect) at the R1 spread (the per-stimulus spread of the two-plane contrasts, RDR-101's finding R1). E0 = r x 0.0183 (0.0183 is the K = 2 gain(0), R1), against the 30-60 minimum detectable effect at the R1 spread, 0.488 x 0.0105 = 0.005124:

E0 = 0.4867 x 0.0183 = 0.008907, above 0.005124 (r = 0.4867 against the 0.28 that 0.005124 stands for). The RDR's declared sentence, that
at K = 2's gain and spread C2b is expected to stop at its go/no-go, applies only if E0 is below 0.005124. It is not below, so the
sentence is not added, and nothing follows from the pre-check. K = 12's gain(0) and spread are unmeasured (A8, the linear proxy for E, and A9, the assumption that the spreads match K = 2's; both are in the RDR's Critical Assumptions), so E0 does not
predict the go/no-go at K = 12.

Revision (2026-12-12, lamina-c24). The rows above are from the first kernel and are superseded; the RDR's Step 4 has the intermediate tables. Under the current front end (7f8dc31) an isolated 0-degree 4 x 2 element at K = 2 reads as follows (k12fe audit, 2026-12-12). At t 100 its V1 plane 6 is 0.181 against plane 0 at 0.071 when read over the dilated footprint. V2 at the bar's own pixels is exactly 0 because V1 z there (0.128) is below Gamma (0.2582); V2 is driven at the flanking cells (plane 6 0.024, planes 5 and 7 0.040). At t 400 the V2 tuning peaks at plus or minus 15 degrees, and the aligned plane is a local minimum (dilated plane 6 0.090 against plane 5 0.133). The old front end at t 400 had plane 6 leading (0.307 against 0.076). The cause is the static pattern: interior cells respond to the +-15 planes (V1 z 0.25 above Gamma) and not to plane 6. The test's K = 2 half passes under either readout. The support diagnostic now reads each element over its pixels and their 8-neighbour ring, because a 4 x 2 bar's boundary response lies on the rows beside it (RDR Step 4), on the area-sampled printed-mass kernel with the front end's integrated lobes (`Rdr101SupportTest` pins, first 36 `c2b3` stimuli of seed 2001):

| area, sources | C0 | C30 | C60 | r = (C30 - C60) / C0 | (C0 - C30) / C0 | C0 > C30 > C60 |
|---|---|---|---|---|---|---|
| V1 with distractors | 0.3643 | 0.1317 | 0.0715 | 0.1652 | 0.6385 | yes |
| V1 no distractors | 0.9255 | 0.3817 | 0.0198 | 0.3910 | 0.5876 | yes |
| V2 with distractors | 0.3537 | 0.1100 | 0.0571 | 0.1498 | 0.6889 | yes |
| V2 no distractors | 0.8343 | 0.3333 | 0.0050 | 0.3935 | 0.6005 | yes |

Read over the pixels' coverage the V2-with-distractors r was 0.1841 (0.4867 in the table above). E0 = 0.1498 x 0.0183 = 0.002741, below 0.005124 (r 0.1498 against the 0.28 that 0.005124 stands for), so the RDR's declared sentence applies: at K = 2's gain and spread C2b is expected to stop at its go/no-go. K = 12's gain(0) and spread are still unmeasured (A8, A9), so this is a statement about the pre-check and not a prediction of the run. The H index scale behind these numbers is an engineered departure from RGM's printed scale (RDR Step 4, table of five readings); the ordering above is a property of that departure. `out/rdr101-hscale-footprint.txt` is the probe's output.

The c2b2 and c2b3 declarations above, and every run recorded under them, read an element's response as the luminance-weighted mean over its own pixels. From lamina-c24 `LaminartC2bRedraw` and `LaminartMinimal` read the unweighted mean of [z]+ over the pixels and their 8-neighbour ring, a ring cell that two elements of a picture share going to neither. Recorded verdicts were scored under the old readout and stand as recorded.

### The declaration

##### Calibration of the loop

Definitions. The settled state is where the kit's `drive` stops (largest rate of change at or below 1e-5, cap t = 2500,
dt 0.1). The leading eigenvalue mu is the eigenvalue with the largest real part of the circuit's linearization about that
state: a small push along its direction grows or shrinks like e^(Re mu t). Re mu < 0 means pushes die away. Li's lambda^1 < 2
is this condition for her two-variable cell pair (R8, inferred); our cells have five state variables in each of two areas plus
the LGN, so her number does not carry over and the general form, Re mu < 0, does.

Measurement, by power iteration (repeatedly running a small push forward and measuring how fast it grows or shrinks) on the production circuit (the only method; no Krylov or Arnoldi variant). From the settled
state, add a perturbation of largest entry 1e-4 to m, z and s of V1 and V2 (RDR-098's perturbable set and bounds rule),
drawn from a seeded random start (seed 101001); continue it and an unperturbed copy for T time units; take the difference,
record its growth factor g and ln(g)/T, rescale it to largest entry 1e-4, and repeat for 40 rounds. The running sum of ln(g)
is the log of the largest entry of the unrescaled difference. Re mu is the slope of the least-squares line of that log against
time over the last 10 rounds (eleven points: the start of the window and the end of each of its rounds). The FP32 kit carries state near 0.4 with a rounding step near 3e-8, so a difference that
decays below about 1e-5 is mostly rounding (inferred). The round length therefore adapts. A pilot round of T = 1 (10 Euler
steps) comes first and is not counted; its rate sets the first counted round's length, so a fast-decaying start cannot be
run for 100 time units and lost below the floor. A round is a whole number of Euler steps, n = max(1, round(T / dt)), and its
rate is ln(g) / (n dt). After each round, T for the next is min(100, 2.3 / |rate|), floored at 1.
Once the rate has settled this shrinks the difference by about e^-2.3, a tenth, per round; a round whose rate is faster than
the previous one's, or one at the floor T = 1 with |rate| above 2.3, shrinks it more. Guard: a round whose difference ends
with largest entry below 1e-6 (about 30 rounding steps), or exactly zero, is discarded and repeated from the same direction
and the same start with half its T. Halving may go below the floor of 1, down to one Euler step (T = 1 is 10 steps, then 5,
then 3). Three discards in a row, at any T, end the estimate undecided; a discard run counts from the last accepted round.
A system whose Euler rate is fast (lambda = -5 at dt 0.1 contracts by 0.5 a step, so a T = 1 round ends at 1e-7) is
therefore measured at its shorter rounds, and what it reports is the rate of the Euler step, ln|1 + dt lambda| / dt =
-6.93, which is the rate the circuit's own integration has. The estimate is accepted when the fit's standard error (the
residual standard deviation on n - 2 degrees, over the root of the sum of squared time deviations) is under 10% of |slope|
or under 1e-5 in absolute terms (the second clause is what lets a flat, marginal estimate through); otherwise it is undecided,
and undecided counts as a miss. An accepted estimate with |slope| at or below 1e-5 is marginal, and only that: a slow mode such as +0.002 is a slow unstable
mode, not marginal. A marginal estimate is compared with the target as Re mu = 0
(it meets part 1 when mu2 >= 0 or mu2 is marginal too, and misses it when mu2 < 0 is decided). A complex pair (an
oscillation, Li's case) does not stop the method: the norm grows at e^(Re mu T) whatever the phase, though the largest
entry of a rotating difference is not a smooth function of the phase, so single rounds scatter (about 10% in the
rotating-pair test of Step 7). The earlier rule, on the spread of the last 10 per-round rates, left such an estimate undecided
(26% to 29% of |mean| in that test) although its mean followed Re mu. The scatter of the log about the line is bounded and
does not grow with the window, so the fitted rule decides the pair (its standard error is under 1% of the slope there). Measured over the whole circuit (V1,
V2 and the LGN coupled), with V2 alone (V1 clamped) as a diagnostic.

Scenes. The line scene is the target: the C2a lattice, 12 x 52, one horizontal line of strength 0.2 on rows 5 and 6 in columns 8 to 43, the 8-column margin of C2a's own line scenes, no gap.
The blank scene (the C1 lattice, 12 x 36, no input, from rest) is a sanity check, not a target. Blank rest is the all-zero
state, where F(z) = [z - Gamma]+ and the Hill signals are flat, so every H, T, competition and feedback path through them has
zero derivative there. The couplings that remain (for example x into y through eq 18's P) run one way, so in a suitable order
of the variables the Jacobian is triangular and its eigenvalues are the leak terms on its diagonal, identical at K = 2 and 12
(reasoned from eqs 13 and 18-21, not measured; the rectified terms have a kink at 0, and a perturbation of either sign leaves
them at zero derivative only on the side the push takes).
The check asserts mu12 = mu2 on the blank scene to 10%, which tests the measurement and nothing else. A line at 30 degrees
is a diagnostic. The reference is `core5-cg4` at K = 2 on the same scenes, measured first, in Phase 2.

Target, declared now, two parts.

1. Line eigenvalue. Let mu2 and mu12 be the K = 2 and K = 12 values on the line scene. If mu2 < 0: mu12 <= mu2 / 2 (K = 12
   may relax at no less than half the two-plane rate). If mu2 >= 0: mu12 <= mu2.
2. Start family. The linear target cannot see a second, saturated attractor, which is what the K = 6 circuit had. From each
   of five starts, the circuit is settled on the blank scene and on the line scene: m, z and s of V1 and V2 all set to 0.4,
   to 0.67 (the K = 6 stored level) and to 0.9, and the first two C1 speckle starts of the kit (`c1Start` streams seed 1,
   indices 0 and 1, `perturbStart` type 0 at K = 12; `LaminartCapabilityKit.java:158-172`). On the blank scene every z must
   end at or below Gamma (0.2582, eq 13's threshold; C1's own bar is max z at or below 0.2) by t = 2500. On the line scene the settled state must match the state settled from rest to 1e-3 in
   every z. A start that does not settle by the cap is a miss. The family is run at K = 2 first (Phase 2 step 1). If K = 2
   misses any start on a scene, the family as declared is not passable by the circuit whose C1 to C4 results stand there, and the start that
   K = 2 misses is dropped from the K = 12 target on that scene only (its other scene stays if K = 2 meets it), recorded with the K = 2 end state; the starts and scenes K = 2 meets stay. If K = 2
   misses every start on both scenes, part 2 is dropped and the calibration rests on part 1 alone, recorded as such.

What may move. A_m only, upward from Bhatt's printed 2.5, to the smallest value on a grid of step 0.25 in [2.5, 10] that
meets both parts. The range: 2.5 is the print and the RDR never goes below it; 10, four times the print, is the most this RDR
will call "Bhatt's term, calibrated". Above that the competition is a different term, and the RDR prefers the declared
fallback (Phase 4) to a larger free gain. A_m multiplies a sum-normalized pool in Bhatt's print and here (A7), so the range
carries no hidden 2 pi sigma^2 unit factor. Verification of a value that meets both parts: the line eigenvalue again from a
cold random direction (seed 101002), and the start family again with two new speckle starts (`c1Start` seed 1, indices 2 and
3, which the search never used) in place of indices 0 and 1, on both scenes. Procedure, every path:

- Test 2.5. If it meets the target, verify it. If the verification passes, A_m = 2.5.
- If 2.5 misses, or its verification misses, test 10. If 10 misses, or meets and its verification misses, the calibration
  fails (Failure readings) and Phase 4 runs with A_m = 10.
- If 10 meets and is verified, bisect (halve the gap between a miss and a pass, one point at a time) on the 0.25 grid between the highest value known to miss (2.5) and the lowest value
  known to pass (10), one point at a time (bisection is sequential), on the assumption that the target is monotone in A_m
  (A6). A point that meets the target is verified at once; it counts as a pass only if the verification passes, and as a miss
  otherwise. Bisection ends when the pass and the miss are one grid step apart; the pass is A_m.
- A pass at a value below a recorded miss is not looked for. If the target is not monotone (A6), bisection can return a
  verified pass that is not the smallest one on the grid; that is accepted and recorded with every point tested.

Harness readings (the harness is the test-running code; lamina-82r.10 is an issue-tracker item; the code is the reference, and none of these has met calibration data):

- The reference mode runs seven K = 2 starts, the three uniform ones and speckle 0 to 3, so the point's starts (speckle 0 and 1) and the verification's (2 and 3) each have a K = 2 result to be compared with.
- The K = 2 drop is per scene, as part 2 above says. The first reading dropped the whole start when K = 2 missed either scene; that changed before any run.
- The line scene keeps C2a's 8-column margin (columns 8 to 43 of 52). The first reading was full width (columns 0 to 51, margin 0); that changed before any run.
- The blank sanity check and the amplitude check agree when the two estimates are both decided and differ by at most 10% of the reference's |Re mu|, with an absolute floor of 1e-5 (the marginal threshold: below it an estimate is rounding); two marginal estimates agree.
  The report's TARGET line says `met` only when both checks agree, and otherwise `met (sanity NO)`, `met (amplitude NO)` or both; neither check enters the target.
- The bisection takes the lower middle of the grid indices when their sum is odd, so its first point between 2.5 and 10 is 6.25.
- The K = 2 report's simulated time stays n times the double of the float dt of 0.1 (2500.0000373 at the cap), as the kit's records have always had it; a K = 12 time is the double sum of the schedule.
- Every Phase 2 and Phase 3 run takes `-Xmx12g` (a 12 GB memory cap) and `-Dlamina.cortical.rateCheck=true` (a check that stops the run on a value past its bound or not a number) (the scripts set them), the K = 2 reference included, so a K = 2 step past the bound or not a number stops the run and is not recorded as a result; the calibration and
  capability entry points refuse to start without the property (a test launches each in a fresh JVM without it).

The calibration never reads a capability bar.


#### Phase 2: Calibration (declared above)

All Phase 2 and Phase 3 runs use `lab-remote` (the launcher that sends a job to a lab host) with `--host chas` or `--host qwent` (the two shared lab hosts) and `lab-m` (an 8-core, 16 GB job class) (Technical Environment).

1. K = 2 `core5-cg4`: Re mu on the line scene (target reference) and the blank scene (sanity), and the V2-only diagnostic.
   Also on the line at perturbation 1e-3 to check A4; the two must agree to 10%. Then the start family (five starts, both
   scenes) at K = 2 (the reference mode runs seven starts); a start K = 2 misses on a scene is dropped from the K = 12 target on that scene, as declared in Calibration, and recorded.
2. K = 12 at A_m = 2.5: five eigenvalues (the line; the blank sanity check, mu12 = mu2 to 10%; the 30-degree line diagnostic;
   the line at 1e-3, the amplitude check; the V2-only line diagnostic), the start family on both scenes, and the
   isolated-element diagnostic. If 2.5 meets the target, its verification.
3. If the target or the verification is missed: the paths declared in Calibration (A_m = 10, then bisection, each pass
   verified).
4. Record A_m, mu2, mu12, the round lengths, and the start-family end states in the README before Phase 3. If no A_m in
   [2.5, 10] passes, go to Phase 4 with A_m = 10.

#### Phase 3: Capability runs, one after another, on lab-m

Terms. A group-sequential test looks at the data at fixed sample sizes (looks) and may stop at any of them. The information
fraction t of a look is its n over the final n (8/36 at the first). A spending function alpha(t) says how much of the total
type I error may have been used by information fraction t; Lan and DeMets (1983) showed how to turn one into boundaries at
any looks, and the O'Brien-Fleming type spends almost nothing early, so early boundaries are very wide. Conditional power is
the probability that a test will end above its final boundary, given the data so far and an assumed true effect; futility
stops a test when that probability is low. Curtailment stops a pass-proportion count as soon as the remaining stimuli can no
longer change the verdict. The Clopper-Pearson interval is the exact binomial interval for a pass proportion. An
intersection-union test declares a combined claim only when every part is declared on its own. ANCOVA (analysis of
covariance) adjusts a mean difference for measured covariates by least squares. The minimum detectable effect (MDE) here is
the true difference at which a contrast's sequential test has 80% power (without the look-1 rules; see the go/no-go power paragraph).

Setting `core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=12,am=<calibrated>`. The bars' criteria are the kit's,
unchanged: C1 to C4 seed 1, cap 36 stimuli, exact 95% lower bound at least 0.70 for pass proportions; C3 the attended-over-none
ratio with the kit's bootstrap interval; C2b `c2b3` seed 2001 (the stimuli of the K = 2 and K = 6 runs, so the three are
paired), response the larger [z]+ over the 12 V2 planes, met when all three paired t intervals on the unadjusted differences
lie above zero. Readouts as jho: C2a and C3 read plane K/2 = 6, C4 planes 0 and 6. C1 starts are drawn as the kit draws them at
K planes, with speckle in every plane (Key Discoveries). Two things change for this RDR's runs and are declared here: the
sampling rule (below, in place of the kit's 12, then 12 more while undecided, cap 36) for C1, C2a and C2b, and, for C2b only,
the multiplier of the paired t interval at each look, which is the sequential boundary below in place of t(0.975). C3 and C4
keep the kit's sampling rule: C3's percentile bootstrap (2000 resamples, `LaminartCapability.java:451-452`) cannot resolve a look-1
spend of 3.2e-5 and has no sequential guarantee at n = 8, and C4 has five fixed stimuli.

Stopping rule (declared before any K = 12 run). Looks at n = 8, 16, 24 and 36 stimuli, drawn by index from the same seeds, so a
longer run contains the shorter one.

- Pass-proportion bars (C1 by family, C2a): deterministic curtailment, exact. Met needs 31 or more passes of 36 (the exact
  lower bound is 0.705 at 31 and 0.672 at 30, R12), so met is decided only at n = 36; not met is decided at 2 or fewer passes
  of 8, 10 or fewer of 16, 18 or fewer of 24. A pass therefore always costs 36 stimuli per family; only a failure stops early.
- C2b's three paired contrasts, each its own group-sequential test on the paired t statistic of the unadjusted differences:
  met at the first look where t >= c_k (the boundary at that look), reversed (not met, with the sign recorded) at the first look where t <= -c_k, with
  c = 9.399, 3.493, 2.625, 2.107 at n = 8, 16, 24, 36. These are the Lan-DeMets O'Brien-Fleming-type boundaries for the
  spending function alpha(t) = 2 - 2 Phi(1.960 / sqrt(t)) at information fractions 8/36 to 1 (z 4.1577, 2.9412, 2.4288,
  2.0170), converted to t quantiles of the same nominal p at each look's df, with the last raised from 2.093 to 2.107 so the
  two-sided type I is at most 0.05 (R12: 0.04995 by grid recursion, 0.0498 by simulation). A contrast that reaches n = 36
  without crossing is not met.
- Futility, C2b only: at looks 8, 16 and 24, for each contrast j still undecided at that look, the conditional power under
  the design alternative, CP_j = 1 - Phi((2.017 - t_j sqrt(f) - theta (1 - f)) / sqrt(1 - f)), with f = n/36, t_j the
  contrast's t statistic, and theta = 6 x 0.488 = 2.928. The design alternative (the effect the design is sized to detect) is stated in units of the contrast's own
  per-stimulus SD: 0.488 SD is the effect at which this sequential rule has 80% power (R12, recomputed; 0.76 for gain(0) under the
  look-1 rules, below), so the rule does not
  depend on A9. At the R1 SDs it is 0.0041 (gain(0)), 0.0047 (gain(0) - gain(30)) and 0.0051 (gain(30) - gain(60)). A contrast
  already decided met is not subject to futility. C2b stops as not met when any undecided CP_j is below 0.10. Futility is
  followed in every run and treated as non-binding in the type I calculation. The draft's rule, conditional power under the
  current trend, was dropped: it cut power at delta = 0.005 from 0.78 to 0.67.
- Each bar's README entry records the look at which it stopped, the boundary used, and the conditional powers at that look.

Power, simulated (R12 method; normal differences at the R1 SDs; 10^5 runs per row; final multiplier 2.105, the value before
this revision; at 2.107 the power at the design effect is 0.800 against 0.80, recomputed). These tables hold only if A9
holds. For the 30-60 contrast alone:

| True 30-60 difference | Fixed n = 36 | Sequential, no futility (mean n) | Sequential with futility (mean n) | Current-trend futility (dropped) |
| --- | --- | --- | --- | --- |
| 0 | 0.025 | 0.025 (35.8) | 0.025 (26.4) | 0.019 |
| 0.003 | 0.39 | 0.37 (34.2) | 0.37 (32.1) | 0.30 |
| 0.004 | 0.60 | 0.59 (32.5) | 0.59 (31.6) | 0.49 |
| 0.005 | 0.79 | 0.78 (30.3) | 0.78 (30.0) | 0.67 |
| 0.006 | 0.92 | 0.91 (27.7) | 0.91 (27.6) | 0.81 |
| 0.008 | 0.99 | 0.99 (22.7) | 0.99 (22.7) | 0.95 |

Jointly over the three contrasts, with per-stimulus gains at 0, 30 and 60 degrees modelled as independent with SDs 0.0085 (the interval-derived value of R1),
0.0045 and 0.0095 (the values that reproduce the three R1 contrast SDs; the independence is an assumption), and means g0, r
g0 and 0 as R11's support ratio suggests (A8):

| g0 | r | Contrasts (gain(0), 0-30, 30-60) | Joint power, no futility | Joint power, with futility (mean n) |
| --- | --- | --- | --- | --- |
| 0.0183 | 0.21 | 0.0183, 0.0145, 0.0038 | 0.56 | 0.56 (31.8) |
| 0.025 | 0.21 | 0.0250, 0.0198, 0.0053 | 0.82 | 0.82 (29.4) |
| 0.035 | 0.21 | 0.0350, 0.0277, 0.0074 | 0.98 | 0.98 (24.2) |
| 0.0183 | 0.42 | 0.0183, 0.0106, 0.0077 | 0.99 | 0.99 (24.1) |

g0 = 0.0183 is the K = 2 gain(0) (R1); r = 0.21 is R11's one-plane ratio and 0.42 its ratio with R7's front-end spread. Joint
power is set almost entirely by the 30-60 contrast, and in the one-plane case at the K = 2 gain(0) it is about a coin toss.
The same rows with the empirical covariance of the 12 K = 2 SAMPLE rows (correlations included) give 0.55, 0.82, 0.98 and
0.99 (recomputed, 10^5 runs). With the covariance of the 24 K = 6 SAMPLE rows instead, joint power is 0.02 to 0.09 at r =
0.21 and 0.03 to 0.21 at r = 0.42 for g0 from 0.0183 to 0.035 (recomputed). If K = 12's spreads are like K = 6's, the design
cannot resolve the 30-60 contrast at these effects, and the go/no-go below is what detects that. Both tables, and these
variants, give power without the look-1 rules (gain(0) judged first and the go/no-go); the procedure as declared has lower
power, stated after the go/no-go.

Pre-check, before Phase 2. With r from Step 4 and the K = 2 gain(0), E0 = r x 0.0183 is compared with the 30-60 MDE at the
R1 spread, 0.488 x 0.0105 = 0.005124, unrounded (that is, r against 0.28). The result is written to the README before Phase 2. If E0 is
below 0.005124, the README says that at K = 2's gain and spread C2b is expected to stop at its go/no-go. Nothing else follows
from it: the calibration and C1 to C4 at K = 12 are results on their own (C1 at K = 12 is the Minimum Viable Validation), and
K = 12's gain(0) and spread are unmeasured (A8, A9), so the pre-check does not stop the work.

C2b look 1 (the first interim check, after 8 stimuli) and the go/no-go (a screen that decides whether the rest of C2b is worth running), declared now, in this order (Step 10 tests it):

1. Run the 0-degree arms (collinear and staggered, two of the six settles) of stimuli 0 to 7. Let g0 be the mean of the eight
   gain(0) values, t0 its t statistic (the mean over its standard error) and CP0 its conditional power (the chance the test ends in a pass, given the data so far). gain(0) is judged first: if t0 <= -9.399, that is a lower
   crossing and a reversal; otherwise, if g0 <= 0, gain(0) is not above zero at look 1 (n = 8); otherwise, if CP0 < 0.10, gain(0)
   is futile. Each of these is gain(0) not met and C2b stops (Failure readings); the other two contrasts are recorded "not run",
   since their arms never ran. If t0 >= 9.399, gain(0) is met. For a positive mean CP0 is above 0.5 at n = 8 (f = 8/36:
   CP0 at t0 = 0 is 0.616 and rises with t0), so the CP0 clause cannot fire at look 1; it stays as the rule. The
   screen on g0 <= 0 costs gain(0) power only near the design effect: 0.76, not 0.80, at 0.488 SD.
2. Otherwise run the 30- and 60-degree arms of the same eight stimuli, completing look 1. A lower-boundary crossing (t <=
   -9.399) by gain(0) - gain(30) or gain(30) - gain(60) ends C2b as a reversal (Failure readings).
3. Go/no-go. Let s_hat be the SD of the eight per-stimulus 30-60 differences (divisor 7, df 7) and r the V2 ratio (C30 - C60)
   / C0 from Step 4. The expected 30-60 separation is E = r g0 (A8, a linear proxy) and the minimum detectable effect at the
   observed spread is MDE_1 = 0.488 s_hat. If E >= MDE_1, C2b continues: the look-1 boundary and futility decisions apply,
   then looks 2 to 4. If E < MDE_1, C2b stops and is recorded as not run at adequate power, with g0, r, E, s_hat and MDE_1;
   that is not a "not met" verdict. With 7 df, the true SD lies between 0.71 and 1.80 times s_hat with 90% probability
   (chi-square quantiles), so this is a coarse screen and is declared as one.

At the K = 2 spread the go/no-go passes when E >= 0.005124; at the K = 6 spread (0.0632) it would need E >= 0.031, which r g0
reaches only with g0 above 0.07 at r = 0.42. Look 1 is 8 of the 36 stimuli; the go/no-go spends it before the other 28.

The go/no-go costs power, and the tables above do not show it. The figures here were recomputed by the fix check (three
independent critics (reviewers), `dyad_rdr/101-fix-check-ed3eb45ef342`, a review record in the project memory). When the expected separation E equals the 30-60 contrast's true
minimum detectable effect (0.488 of its true SD), the screen passes with probability about 0.55 to 0.57, because s_hat at 7 df
falls below the true SD only a little more than half the time (P(chi-square_7 <= 7) = 0.57, computed here). With the screen, the 30-60 contrast's sequential power at that
effect is 0.47, against the 0.80 that defines the MDE without it. Jointly over the three contrasts, with the look-1 rules
applied and the per-stimulus gains drawn with the empirical covariance of the 12 K = 2 SAMPLE rows, power for the four rows of
the joint table is 0.15, 0.51, 0.92 and 0.92. The baseline for these is the same covariance without the look-1 rules, 0.55,
0.82, 0.98 and 0.99 (above); the table's independence model gives 0.56, 0.82, 0.98 and 0.99. The screen is kept as declared:
it trades power near the MDE for not spending the other 28 stimuli when the expected separation is out of reach.

Earlier K = 2 and K = 6 results used the kit's rule and stand as recorded; their intervals are not recomputed.

Further statistical measures, declared with the stopping rule:

- No multiplicity correction across C2b's three intervals. C2b is met only when all three clear, an intersection-union test (a combined claim that holds only when every part holds),
  which is valid at level 0.05 with each interval at 0.05. A Bonferroni split would cost samples and protect nothing.
- Per-contrast stopping. Each of C2b's three contrasts stops at its own boundary. Once gain(0) > 0 and gain(0) - gain(30) > 0
  have both been decided met, later stimuli run only beta = 30 and 60 (four settles instead of six); once any contrast is
  decided not met, by boundary or futility, C2b stops.
- Covariate adjustment is a reported diagnostic with no role in any decision. For each contrast, an ANCOVA on two covariates
  whose population means are known before any run: the stimulus strength (U[0.10, 0.30], mean 0.20) and the number of distractor
  centres within 12 cells of a path centre (its mean computed from 10^5 draws of the recipe generator, which runs no circuit),
  each centred at its population mean. The adjusted mean and its t interval (n - 3 df) are written beside the verdict. Centring
  at sample means, or a covariate without a known mean such as the stimulus's K = 2 contrast, would give anti-conservative
  intervals (the critic's simulation: coverage 0.83 to 0.90 at multiple R^2 of 0.3 to 0.5), so neither is used.
- Pairing is kept as it is: collinear and staggered arms share every distractor raster, and the three angles share the
  distractor field, so each contrast is within stimulus.

Considered and not used: stratified or Latin-hypercube stimulus draws (they would replace the seed-2001 stimuli and lose the
pairing with K = 2 and K = 6); antithetic mirrored stimuli (revised 2026-12-12: the printed circuit is not mirror-symmetric, see the note
below, so a mirror is a different draw, though one whose difference is the kernel asymmetry's small linear response); coarser integration as a multilevel control variate (it changes the measure's settled state); a Bayesian
sequential rule (no cheaper than the group-sequential one at equal error rates, and harder to state before the run); reuse
of the distractor-only settled state across arms (it assumes a unique equilibrium, which C1 tests and does not guarantee).

Order, one bar at a time (lab-remote holds one run per worktree, so jobs from one worktree do not overlap):

1. C1. If not met, stop Phase 3 (Failure readings).
2. C2a, then C3, then C4.
3. C2b, only if C1 to C4 are all met, with look 1 in the order declared above. Diagnostics with it: path elements' V2
   response by plane, collinear and staggered, per beta.

K = 2 is not rerun; its results stand because the circuit is bit for bit the same (Step 1).

#### Phase 4: Fallback (only on a declared failure)

Add Li's pooled normalization N (from Li 1998; `ln=2.0`) with A_m at its Phase 2 value, or at 10 when Phase 2 found no passing value. Re-run the
calibration as a check, with nothing free: if it misses, stop. If it passes, run Phase 3 from C1 in the same order (its
first run when Phase 4 was entered from the calibration, its second when entered from a bar). No other variant.

#### Phase 5: Records

README capability section with the declaration (copied from this RDR before Phase 2), every result, costs; scoreboard row; the
two doc corrections in References; post-mortem.

##### Failure readings, fixed now

- All of C1, C2a, C3, C4 and C2b met at K = 12 (or after the fallback): the capability bar is met on one setting, with the
  departures in the provenance table.
- Calibration misses with no A_m in [2.5, 10]: Phase 4 with A_m = 10. If Phase 4's check misses too: recorded as "K = 12 with
  these terms has no operating point at `core5-cg4` that meets the declared stability target"; stop.
- Any of C1 to C4 not met: Phase 4, once. If still not met: recorded with the numbers; C2b not run; stop. A C1 miss is recorded
  with the note that C1's K = 12 speckle starts carry about six times the active cells of K = 2's (Key Discoveries; the strip
  starts do not scale with K), and with the Phase 2 start-family result beside it.
- C2b. The contrasts are read in order: gain(0), then gain(0) - gain(30), then gain(30) - gain(60). C2b's record is "not met"
  plus the reading of the first contrast in that order that was decided not met; contrasts still undecided at that look are
  listed as undecided with their estimate and interval at that look's multiplier, and are not read. How a contrast was
  decided sets its wording: a lower-boundary crossing (t <= -c_k) is a reversal, recorded with its sign and never as "not
  distinguishable"; futility, or reaching n = 36 without crossing, is "not distinguishable at the minimum detectable effect
  MDE_k = 0.488 s_k", with s_k the SD of that contrast's per-stimulus differences over the n_k stimuli run (n_k - 1 df) at the
  stopping look k. Every C2b record carries the stopping look, each contrast's estimate, interval, s_k and state, and the Step 4
  support diagnostic. No C2b outcome is followed by a variant (no other H scale, lambda, mu, A_m or K), and the fallback is not
  used for C2b: normalization adds no collinear support.
- C2b gain(0) not met at look 1 by g0 <= 0 with no lower crossing: recorded as "gain(0) not above zero at look 1 (n = 8)", with
  g0 and t0; it is not called a reversal, and the other two contrasts are recorded "not run"; stop.
- C2b gain(0) not met by a lower crossing (t <= -c_k) at any look: recorded as "the K = 12 kernel does not integrate at this
  geometry", a reversal (the staggered arm gains more); at look 1 the other two contrasts are recorded "not run"; stop.
- C2b gain(0) not met by futility or at n = 36: recorded as "gain(0) not distinguishable from zero at MDE_k"; stop.
- C2b go/no-go fails (E below MDE_1 = 0.488 s_hat at look 1): recorded as "C2b not run at adequate power: expected 30-60
  separation E below the minimum detectable effect at the observed look-1 spread", with g0, r, E, s_hat and MDE_1; no verdict
  on C2b; stop.
- C2b gain(0) - gain(30) not met (gain(0) met or undecided): by a lower crossing, "reversal: gain(30) exceeds gain(0)"; by
  futility or at n = 36, "gain(0) and gain(30) not distinguishable at MDE_k". A gain(0) still undecided is listed, not read.
- C2b gain(30) - gain(60) not met with gain(0) and gain(0) - gain(30) both met: by a lower crossing, "reversal: gain(60)
  exceeds gain(30)", the K = 2 pattern (R1); by futility or at n = 36, "gain(30) and gain(60) not distinguishable at MDE_k
  (80% power, without the look-1 rules; see the go/no-go power paragraph)". It is not recorded as a limit of the circuit.
- C2b gain(30) - gain(60) not met by futility while gain(0) or gain(0) - gain(30) is still undecided (futility applies to
  undecided contrasts only, so this can happen at looks 8 to 24): recorded as "C2b not met: gain(30) and gain(60) not
  distinguishable at MDE_k; gain(0) and gain(0) - gain(30) undecided at look k", with their estimates. The same form serves a
  30-60 reversal with the other two undecided.
- In no case are the C2b criteria, the C1 to C4 bars, the seeds or the `core5-cg4` levers changed.


### Phase 2 step 1: the K = 2 reference (lamina-82r.21, 2026-12-11)

Setting `core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=2`, `rdr101-calibrate.sh reference - 8`, `lab-remote -c lab-m` (chas), the Euler guard on, -Xmx12g.
The record is the third run; the first two stand as the reason for each amendment. Files under `out/`: `rdr101-k2-reference-first.txt` (rate stop at 1e-5; line eigenvalue at 1e-4, check at 1e-3),
`rdr101-k2-reference-second.txt` (rate stop; line at 1e-3, check at 3e-3), `rdr101-k2-line-longrun.txt` (the diagnostic below), `rdr101-k2-reference.txt` (the reference, 382 s).

Amendments, each approved 2026-12-11 (RDR Calibration Definitions and target part 2, A4, Phase 2, Revision History); the declaration copied above still reads as declared at f994db9:
1. After the first run: the line eigenvalue is taken at amplitude 1e-3 (the 1e-4 estimate was marginal, 0.0).
2. After the long-run diagnostic and the 1e-3 / 3e-3 disagreement: the line scene is settled to the FP32 fixed point (the state the single-precision circuit no longer changes from), no state value of either area changing by more than 1e-7 over 100 consecutive steps (windows end to end), cap t = 5000, at K = 2 and K = 12; the start family's 1e-3 bar is compared at that point, rest included; a start that reaches the cap is not settled. The blank scene keeps the rate rule. The line eigenvalue of K = 12 is compared with K = 2's at 1e-3; the 3e-3 value is recorded for both as a nonlinearity reading and gates nothing; 1e-4 stays recorded as marginal.

Why the stop rule changed. The first two runs stopped the line scene at a largest rate of 1e-5, and three speckle starts ended 1.46e-3 (s0), 1.89e-3 (s1) and 1.55e-3 (s2) from the rest state, past the 1e-3 bar. The diagnostic (`rdr101-k2-longrun.sh`, `Rdr101K2LineLongRun`) continued s0 to s3 and the rest past that stop to t = 5000, with no test, the guard on. maxDev (the largest difference in any state value from the rest state) at its own rate stop, and against the rest also driven to 5000:

| start | at its rate stop | t 2500 | t 5000 | t 5000, against rest driven to 5000 |
|---|---|---|---|---|
| s0 | 1.46e-3 | 9.65e-4 | 9.65e-4 | 3.9e-4 |
| s1 | 1.89e-3 | 6.46e-4 | 6.31e-4 | 3.3e-5 |
| s2 | 1.55e-3 | 5.52e-4 | 6.31e-4 | 2.9e-5 |
| s3 | 1.9e-4 | 6.33e-4 | 6.33e-4 | 4.5e-6 |

Each state is flat to nine digits from a checkpoint between t 2000 and 3500 on. The line scene's slowest mode (one independent way the state decays or grows) is about -0.002, so a state with largest rate 1e-5 can be 5e-3 from its fixed point; the rest state itself moved about 6e-4 after its rate stop. The misses were early convergence stops.

Re mu at the fixed point (seed 101001, 40 rounds, every estimate decided; histories and round lengths are in the file):

| scene, circuit | amplitude | Re mu | |
|---|---|---|---|
| line, whole | 1e-3 | **-0.0019436** | the target's reference |
| line, whole | 3e-3 | -0.0024251 | nonlinearity reading: -24.8% of |Re mu(1e-3)| (more negative), not gated |
| line, whole | 1e-4 | +3.0e-6 | marginal (|Re mu| at or below 1e-5): a slow mode under the FP32 rounding step (A4) |
| line, V2 alone | 1e-4 | -0.0019522 | diagnostic |
| blank, whole | 1e-4 | -0.0125078 | sanity; every round -0.0125078 |

The line eigenvalue's base state is the fixed point (settled at t 2430.0). Against the rate-stop run its 1e-3 value moved from -0.0019135 to -0.0019436, and the V2-only value from -0.0050765 to -0.0019522. The 3e-3 value, -0.0024251, did not move to five digits, so the gap between the 3e-3 and 1e-3 values is 26.7% of the 1e-3 one at the rate-stop base state and 24.8% at the fixed point: it follows the perturbation size, not the base state.

Start family (K = 2, seven starts, both scenes). Blank scene: every start settles by t 515 to 685, largest z 0.0007 (V1) and 0.0008 (V2), every one at or below Gamma 0.2582. Line scene, maxDev against the rest state at its fixed point, bar 1e-3:

| start | t at the fixed point | maxDev | meets |
|---|---|---|---|
| u0.4 | 2460 | 4.9e-7 | yes |
| u0.67 | 2500 | 3.9e-7 | yes |
| u0.9 | 2510 | 6.1e-7 | yes |
| s0 | 2070 | 3.9e-4 | yes |
| s1 | 3100 | 3.3e-5 | yes |
| s2 | 2980 | 2.9e-5 | yes |
| s3 | 2340 | 4.5e-6 | yes |

All 14 settles reached their stop (none at the cap), none diverged, and K = 2 meets every start on both scenes: no start is dropped from the K = 12 target or the verification, and part 2 stands in full. s0 ends 3.9e-4 from the rest, as it did in the diagnostic and in no other start; it is under the bar. The line-scene settles took t 2070 to 3100 against 1556 to 2037 at the rate stop; the run took 382 s against 325 s.

The first run's other readings stand: blank sanity -0.0125078 at 1e-4. `Rdr101CalibrationTest` now fails on a rate-only stop of the line scene (start s1 would end at 1.89e-3) and on a gated 3e-3 value.


### Phase 2 step 1 recomputed: eigenvalue and settle rule (lamina-82r.22, 2026-12-12)

The third run's eigenvalues were read from a power iteration on the difference of two FP32 trajectories, which cannot see a perturbation a float state rounds away. The eigenvalue read +3.0e-6 at amplitude 1e-4, -0.0019436 at 1e-3, -0.0024251 at 3e-3 and -0.0029 at 3e-2: it depended on the amplitude, and the recorded reference was a point on that slope. The harness now takes the leading eigenvalue of the circuit's linearization (a direction kept in double, J v a finite difference of the circuit's own FP32 rate, eps 2e-2, check 1e-2; RDR-101 Calibration, A4) and calls a scene or start settled only when its end state is a stable equilibrium (largest rate at most 1e-4, leading Re mu decided and negative). The third run's file is kept as `out/rdr101-k2-reference-fp32bias.txt`; `out/rdr101-k2-reference.txt` is the recomputed reference (`rdr101-calibrate.sh reference - 8`, `lab-remote -c lab-m`, qwent, the Euler guard on, -Xmx12g, 328 s). The tables above are the old reading and stand as the record of it.

Re mu at the fixed point (seed 101001, 40 rounds, every estimate decided; the base state is settled at t 2430.0 and its rate residual is 2.4e-7):

| scene, circuit | eps | Re mu | the third run |
|---|---|---|---|
| line, whole | 2e-2 | **-0.0029118** | -0.0019436 (the target's reference) |
| line, whole | 1e-2 | -0.0029096 | check, +0.08% of the 2e-2 value, not gated; the third run's 3e-3 check was -0.0024251 |
| line, V2 alone, V1 held | 2e-2 | -0.0124647 | -0.0019522 |
| blank, whole | 2e-2 | -0.0125078 | -0.0125078 |

The part 1 bar for K = 12 is mu12 <= mu2 / 2 = -0.0014559 (it was -0.0009718 on the old value). On the same state, outside the reference run: eps 3e-2 reads -0.0029094 and 5e-2 -0.003085 (the nonlinearity), and 1e-3 reads -0.002742, 6% low, because the Euler guard limits the probe step to 0.25 on this scene (s's decay rate bound delta_s (1 + 2 sum T- s) is above 2 at a step of 1) and the rounding of the rate difference, the state's rounding step over that step, is then a few per cent of this slow mode at that eps. V2 alone, with V1 held, reads the z leak of eq 20 (-0.0125) which suggests the slow mode lives in the V1 and V2 loop (inferred).

Start family (K = 2, seven starts, both scenes). The times to the stop and the states are the third run's to every digit the file holds (K = 2 is unchanged), and all 14 end states are stable equilibria. The rate residual on the line scene is 2.4e-7 for every start, one rounding step of the probe, and 9.97e-6 to 9.99e-6 on the blank scene, where the rate rule stops at 1e-5. The leading Re mu of each end state:

| start | blank | line | line, maxDev against rest |
|---|---|---|---|
| u0.4 | -0.0125078 stable | -0.0029117 stable | 4.9e-7 |
| u0.67 | -0.0125079 stable | -0.0029121 stable | 3.9e-7 |
| u0.9 | -0.0125078 stable | -0.0029121 stable | 6.1e-7 |
| s0 | -0.0125078 stable | -0.0029293 stable | 3.9e-4 |
| s1 | -0.0125079 stable | -0.0029121 stable | 3.3e-5 |
| s2 | -0.0125078 stable | -0.0029118 stable | 2.9e-5 |
| s3 | -0.0125077 stable | -0.0029117 stable | 4.5e-6 |

s0's line end state is 3.9e-4 from the rest state. By this measure it is stable (Re mu -0.0029293, 0.6% from the rest's) with its rate at the probe's floor, so it is not a saddle; whether it is a second equilibrium or a point the float state cannot leave, the rate at it being under the floor, this measure cannot say. No start is unstable, unresolved or moving, so no start is dropped from the K = 12 target and part 2 stands in full.

## Correction of 2026-12-12: the K = 2 circuit is not mirror-symmetric as printed (lamina-8p5)

The printed K = 2 circuit gives different states for a display and its left-right mirror image: the largest gap is 1.7e-2 after 600 steps on the invariant test's display (`LaminartSymmetryTest`), and a transposition fails by step 10. It is the data's. The W+ and W- kernels (Figs 7a and 7b) differ from their mirror images by one grey level of 64 in 12 to 35 of 78 pairs, and by no more; T+ prints as .9032, .1282, .1384, .8443. The H kernels are exactly symmetric. The asymmetry is not digitization noise: the figures are 13 x 13 indexed rasters read losslessly, so a symmetric matrix would give symmetric levels, as H does. The W asymmetry has a pattern the two figures share (both-axes-odd component, one sign over 15 of 15 and 18 of 18 nonzero cells in the r = 2 kernels; W+ against W- permutation p .005 to .02), and the kernels are self-organised (Grossberg and Williamson 2000), which the sources do not call symmetric. The values are left as printed, and no verdict above changes: the kernels, T+ and the runs of C1 to C4 on `core5-cg4` are the printed ones, and none of them assumed mirror symmetry. With the asymmetric part of W scaled by lambda, the gap is 3e-7, 4.3e-3, 8.6e-3 and 1.7e-2 at lambda 0, .25, .5 and 1, so the code's reflection is exact and the gap is the data's, linear. Measures: `docs/laminart/audit/w-kernel-asymmetry.py`.
