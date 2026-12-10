# LAMINART capability: C1 to C4 (lamina-n9v)

Raizada and Grossberg 2001 (R&G) as printed does not hold a stable rest and does not complete contours without spreading
(RDR-096 to RDR-098). This record tests one circuit setting, `g11n125`, against four capability tests declared before any run,
on the FP64 copy and once on the production kit circuit (`LaminartCircuit`, FP32, built with `LaminartCircuit.Options`).

Result: C1, C2a and C3 hold. C2b and C4 do not. The capability bar (all four on one setting) is not met.

## Tests

The measures are in `LaminartCapability` (FP64 copy) and `LaminartCapabilityKit` (kit); the kit runs the same scenes, the same
scoring and the same pass rules, and differs only in the driver. Output threshold z = 0.2 (R&G eq 13's Gamma as printed),
fixed for every setting. "Met" for a pass proportion is an exact 95% lower bound of at least 0.70, which needs 11 passes of 11.

| Test | Measure | Bar |
|---|---|---|
| C1 stable rest | blank input, no attention: 12 random speckle starts, 12 ghost-strip starts, stimulus offset, perturbation decay (1e-3 on z, m, s; difference at most 0.2 of its start after 1000 time units) | every z at or below 0.2 at the end; each family's lower bound at least 0.70 |
| C2a contour completion | 12 x 52 lattice, line on rows 5-6, strength U[0.08, 0.30], half single lines, half two segments with a gap of 3 to 5 cells | interior above 0.2 in V2 plane 1, gap middle above 0.2, nothing at Chebyshev distance 3 or more from the line above 0.2 in V1 or V2; lower bound at least 0.70 |
| C2b path among distractors | 20 x 48, a horizontal path of 5 bars among 18 random-angle distractors, path bars turned by +-0, 30, 60 degrees (Boutin et al. 2021; Field, Hayes and Hess design on a two-orientation lattice) | 95% t interval of Delta(0) above 0, and of the paired Delta(0)-Delta(30) and Delta(30)-Delta(60), where Delta is mean V2 path response minus mean distractor response |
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

## Code

- `LaminartCircuit.Options` (record, `PRINT` is the default; 12 fields as above). A circuit built with `Options.PRINT`, or by
  the constructors that name no options, has the same state bit for bit as the circuit before the options existed; `LaminartCircuitOptionsTest`
  pins a state hash taken from HEAD and shows that each lever moves the state. `LaminartFrontEnd` takes the C gain.
- The FP64 copy has the same levers in `LaminartEquations.Extras` (test side).
- `run.sh` runs one measure set, `confirm.sh` the confirmation (copy, then kit), `followup.sh` the short samples, the print comparison and the tests.

## Tests

`-Dtest='com.hellblazer.lamina.cortical.laminart.*Test,CorticalStructureTest'` on chas (lab-m, default groups, `slow` excluded): 820 run, 0 failures, 0
errors, 0 skipped (`LaminartCircuitOptionsTest` 4, `LaminartCapabilityTest` 12). `CorticalStructureTest` alone: 5 of 5.

## Open

- Minimal set: ablate `g11n125` toward print in groups and keep the levers each test needs (not done).
- C2b and C4 fail on this setting. No lever was searched for them.
- The kit's C1 decay is looser than the copy's; not investigated.
