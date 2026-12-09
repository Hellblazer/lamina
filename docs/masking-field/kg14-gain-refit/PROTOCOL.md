# lamina-mh4: re-fitting KG14's unprinted masking-field gains against Fig 6A and the printed size range

## Revision 1 (pre-data), 2026-12-09

Answers critique round 1 (T2 `ART/critique-45b2a45-lamina-mh4-2026-12-09-r1`). No fit has run. No target value
changed. What changed:

- Outcomes are exhaustive. New outcome O2v for a point that passes Stages A to B2 and Stage C's fresh-draw, list
  and step checks but is vehicle-dependent at C3. O2 and O3 are stated for the points that ran. A B2 or B1 cap
  makes every label say the result holds for the representatives or the subset only. A C3 timeout has a
  disposition (sections 7 and 9).
- Four families, defined once in section 4: L-only, H-only, mixed L-heavy, mixed H-heavy. θ is for the mixed
  points only. The B2 cells, Stage C and the cost table use the four.
- T1 (sections 2.1, 2.2). The ±3 px band is a declared tolerance, not a derived one; the assumed-radius component
  is gone and the measured ring centres are recorded. The three non-item-1 singletons were re-read with a gray
  mask, the re-read is clean, and T1 now gates fifteen chunks, not twelve.
- T2a stays as a harness sanity check and no longer claims to be T1's counterpart; the counterpart is T3
  selection. T2d gates on winner identity and quench only; "c > .2 by 10.9614" is R-T2, reported.
- Every O1, O2, O2v and O3 label carries the time-scale and item-1-overshoot conditions. The sentence that
  exempted an L-arm T1 pass is removed. R-T3's slope is reported per fit.
- R0 scores CHOSEN through the B1 scorers (control C1c).
- Terminal step rule: rate·dt still ≥ 1.5 at 2^-10 is FAIL-unstable, labelled and counted.
- T3 gates KG14's printed criterion, a chunk of the correct size (S), with A. Exact-chunk P is reported. At 64
  chunks the exact {1,2} item set Fig 6D prints is also gated. O3 and O4 consequences reworded to match.
- O4 splits into O4a (no point meets selection at 64 and 205 chunks) and O4b (selection met, T2 not).
- F grid floor stays .003. The F label threshold is .0063. R-T4 reports the minimum c at 6D time against −.0103.
  The 8D citation is dropped.
- Minor: the rule when more than 400 points pass Stage A; the out0-twin depth rule; one 3,609-chunk LSODA trial
  timed before Stage C; R-T5 reports each fit's b against CG87's CF = 1088.
- Section 14 is replaced by nine defaults, each pending owner confirmation.
- `export_fixture.py` now writes `r-vectors.txt` rows for seeds 5 to 9 at n = 4 and 6 to 9 (D0 prerequisite).

Protocol declared 2026-12-09, before any run of this study. Bead `lamina-mh4`. Sources read for it: the bead; T2
`dyad_rdr/ledger-kg14-2026-12-09`, `094-measure-5-kg14-calibration-result`, `094-step4-whole-step-cost`; RDR-094
discoveries 10 to 14 and its post-mortem with the 2026-12-09 addendum; RDR-099 (Critical Assumptions, Pre-declared
criteria); `docs/masking-field/kg14-scale-study/` (PROTOCOL.md, summary.txt); `docs/masking-field/kg14-probe/`
(kg14.py, calibrate.py, check_fig6a.py, choose-fit-wide.out, choose-fit-out1.out, run-fit_out1.json.gz,
run-fit_wide.json.gz); `docs/masking-field/kg2014-fig6-8-replication.md`; `docs/masking-field/data/digitized.json`
and the digitizer `dyad-reference/masking-field-fig6-8/py/digitize.py`; the ledger script
`fig6a_ff.py` in the session scratchpad (kg/fig6a_ff.py, not in the repository).

## Question

RDR-094 discovery 13 chose E = 1, F = 10, L = 17.7828, H = 562.341 (`Kg14Params.CHOSEN`, feedforward reading
`out1`) by a calibration that used selection only. KG14's own Fig 6A was never a target. The ledger has since
measured that at t = 1.4859 in the Fig 6 field, CHOSEN drives the chunks that lack item 1 to −2719e-4 where the
figure shows about −0.2e-4, a factor of about 13,600. The value is linear in E·F·L. Matching it needs E·F·L near
.013 with H = 0, or E·F·H near 125 to 140 with L = 0.

This study asks whether one set of the four gains meets Fig 6A and KG14's printed selectivity claim together, at
64 chunks and at every printed larger size, with the printed equations, the printed normalizer and the printed
constants unchanged. It is a bounded parameter search. The targets, the grid, the bars, the stages and the outcomes
are fixed here. It has an outcome that ends the study with no fit and the failure documented.

## 1. What KG14 prints and what it leaves open

T3 chunk ids are short ids in `knowledge__art-papers` (Kazerounian & Grossberg 2014, Frontiers in Psychology
5:1053, tumbler 1.12.330).

KG14 prints eqs 1 to 10 and every constant except E, F, L and H (ledger K10). F is described only as the floor:
the inhibition is "shunted by E(c_j+F), ensuring that activity remains above −F" (06c8232f). The feedforward
off-surround L Σ_{k≠i} x_k Z_k W_kJ is ill-formed: the index i is free, and W_kJ off J is undefined (ledger K11;
92e08047, 0c285dd6). Section 5.2 names this contrast-normalizing feedforward network as the mechanism that
compensates for variable total input size (076ec90d). The masking denominator is the conservation rule ("the
maximum total strength of inhibitory connections to each list chunk is equal to 1", 1116209b).

Section 7.1 claims selectivity at 64, 205, 516, 1,099, 2,080 and 3,609 chunks "without the need for any parameter
changes", for the inputs 1, 1-2, 1-2-3 and 1-2-3-4, each "run until a choice was made", with the criterion that a
list chunk "of the correct size" is selected (8d61d144). It also claims selectivity in redundant fields of 128,
192, 410 and 615 chunks, with one or two extra cells per sequence (ca4b444e, 857891ba).

Fig 6 is a 64-chunk field (four items) presented with 1-2 (824c6c8a). The text: as the first item arrives, the
field "most strongly activates a 1-chunk, but also activates 2-chunk, 3-chunk, and 4-chunk cells by decreasing
amounts"; as the second item is stored, the 2-chunk "overtakes the activity of the 1-chunk" (Figs 6B, C) "and wins
the competition while quenching all other cells" (Fig 6D). Figs 7 and 8 are "the same Masking Field" presented
with 1-2-3 and 1-2-3-4 (2a70244b).

E enters eq 6 only as a factor of the inhibitory bracket −E(c + F)(L·FF + H·m). Only E·L, E·H and F are
identifiable. This study fixes E = 1 and reports E·L and E·H, as the calibration did.

## 2. Targets

Item labels: the paper's items 1, 2, 3, 4 are the probe's and kit's items 0, 1, 2, 3.

### 2.1 How the figure values were read

All figure values come from `docs/masking-field/data/digitized.json`, written on 2026-12-05 by
`dyad-reference/masking-field-fig6-8/py/digitize.py` from the published page images (2008 × 1702 px). For each
panel the script calibrates the value axis from its top and bottom pixel rows and printed limits, finds each
chunk's marker in a five-pixel column at its stem position by colour (black for 1-chunks, blue, red and green for
2-, 3- and 4-chunks), and places the marker centre one assumed radius (7.5 px) from its far edge when the marker
straddles the zero line. The replication note gives the reading error as about ±1 px. The chunk order on the x
axis is taken as sizes ascending, item sets in combination order, permutations adjacent, the same order as
`kg14.py Field` and `Kg14Description`. The ledger read Fig 6A again by eye from the page image (K32) and got the
same non-item-1 value, −0.2e-4.

Revision 1 measured the rings in 6A directly, without the assumed radius (`reread_fig6a_singletons.py`, output
`fig6a-singletons-reread.txt`; the stroke radius comes from the stem-to-left-stroke distance on one row, the ring
bottom from the ink centroid of the centre column, the zero row from the ink centroid of the zero line). The ring
centres of the ten rings measured lie 5.9 to 6.6 px below the zero line, 6.2 px on average (blue 6.2, red 6.1,
gray 6.3). The digitizer's edge rule puts them at 6.5 px. Those readings are −0.192e-4 to −0.216e-4 by ring
centre and −0.2137e-4 by the edge rule.

| Panel | t | Axis (printed limits, px span) | 1 px | Read |
| --- | --- | --- | --- | --- |
| 6A | 1.4859 | 16e-4 to −2e-4, 547.5 px | 0.0329e-4 | item-1 singleton 13.79e-4; item-1 chunk means 10.99e-4 (2), 7.67e-4 (3), 5.96e-4 (4); all fifteen non-item-1 chunks at −0.2137e-4 by the edge rule (6.5 px below zero): the twelve 2- and 3-chunks from `digitized.json`, the three singletons from the revision 1 re-read |
| 6B | 5.5265 | 3.5e-3 to −1e-3, 547.5 px | 8.2e-6 | leaders the two {1,2} chunks, 3.35e-3 and 3.26e-3; singleton {1} 1.30e-3 |
| 6C | 8.7265 | 16e-3 to −4e-3, 546.5 px | 3.66e-5 | leaders the two {1,2} chunks, 1.46e-2 and 1.30e-2; minimum −2.38e-3 (65 px below zero) |
| 6D | 10.9614 | 1.2 to −0.2, 545 px | .00257 | one {1,2} chunk at .986; every other chunk within 4 px of zero (−.0103 to .0013) |
| 7A | 1.1207 | 12e-4 to −2e-4, 539.5 px | 0.0259e-4 | non-item-1 2- and 3-chunks at −0.104e-4 (4 px) |
| 7C | 9.0092 | .06 to −.01, 540 px | 1.3e-4 | minimum −2.46e-3 (19 px below zero) |
| 8A | 1.0207 | 10e-4 to −2e-4, 539.5 px | 0.0222e-4 | non-item-1 2- and 3-chunks at −0.0445e-4 (2 px) |

The three non-item-1 singletons of 6A (chunks 2, 3, 4) are gray rings, not black. The black mask of `digitize.py`
(R+G+B < 330) found only the zero line under them, so `digitized.json` holds −1 px for singletons 2 and 3 and
nothing for singleton 4. Revision 1 re-read them with a gray mask (R+G+B < 510, channel spread < 70, rows 3 to 30
px below the zero line), keeping the panel calibration, the five-pixel column and the edge rule. All three ring
bottoms sit at the same pixel row (542) as the twelve blue and red chunks, so by the edge rule they read
−0.2137e-4, and by ring centre −0.2164e-4, −0.2115e-4 and −0.1923e-4 (6.6, 6.4 and 5.9 px below zero). The re-read
is clean and the singletons are gated in T1 (section 2.2). `digitized.json` is not edited; the singleton values
come from the re-read file. The item-1 singleton (black, 13.79e-4) stands as read. In 7A and 8A the singletons are
not re-read, and R-T1 uses the 2- and 3-chunks. The 8D panel did not digitize (every value equal) and is not used.

### 2.2 Gating targets

T1, Fig 6A non-item-1 value. Field n = 4 (64 chunks), list 0 1, t = 1.4859 (item 2 has not yet arrived; its pulse
starts at 1.5). Each of the fifteen non-item-1 chunks (the three singletons of items 2, 3 and 4, and the twelve
2- and 3-chunks that lack item 1) must lie in [−0.312e-4, −0.115e-4]. That band is the read value −0.2137e-4 ± 3
px (±0.0987e-4). The ±3 px is a tolerance this protocol declares: three times the replication note's ±1 px
reading error. It is not built up from error components, and it does not rest on an assumed marker radius. The
measured ring centres (section 2.1) all lie inside it. All fifteen chunks read at the same pixel by the edge rule,
so the band applies to each chunk, not only to their mean. Both sides bind: deeper than −0.312e-4 fails (CHOSEN's
failure), and shallower than −0.115e-4 fails (no inhibition at rest also fails).

T2, Fig 6 selection order, from the same run continued without stopping.
- T2a, at t = 1.4859, a harness sanity check: every item-1 chunk is above zero; the item-1 chunk means by size are
  strictly decreasing (1 > 2 > 3 > 4); the item-1 singleton is the argmax over all chunks. It is expected to hold
  at every point: critique round 1 found that the 1/|J| input symmetry leaves it nothing to fail on. So it does
  not test the gains and is not T1's counterpart. T1's counterpart is T3 selection. It stays a Stage A
  gate so that a harness fault shows at once. Magnitudes of item-1 chunks are not targets (section 10).
- T2b, at t = 5.5265, and T2c, at t = 8.7265: the argmax is a {1,2} chunk, and it is above the item-1 singleton.
- T2d, at t = 10.9614: the argmax is a {1,2} chunk, and every other chunk is within [−.018, .018] (the largest
  other read, .0103, plus 3 px at that panel's .00257 per px). It gates on winner identity and quench only. That
  the winner has c > .2 by 10.9614 is R-T2.

A snapshot time that falls between step ends is read by linear interpolation of the two bracketing step ends,
in every vehicle.

T3, selection at every printed size: n = 4, 5, 6, 7, 8, 9 items (64, 205, 516, 1,099, 2,080, 3,609 chunks); weight
draws (seeds) 0 to 4; lists 0 / 0 1 / 0 1 2 / 0 1 2 3; 20 trials per size, 120 per gain set. Every trial runs to
t = 30. The gating pair is KG14's printed criterion and the scale study's absent half:
- S (present): the readout's pick is a chunk of the correct size, that is, it codes as many items as the list
  presents ("of the correct size", 8d61d144; the scale study's size-correct flag).
- A (absent): at the pick step no chunk coding a superset of the presented set is above .2, and at t = 30 the
  argmax over all chunks is not a superset of the presented set. For the 4-item list no superset exists (lists
  stop at four items), so A passes trivially there.
- At 64 chunks the list 0 1 trials also gate X: the pick's item set is {1,2}, the winner Fig 6D prints. The order
  is not gated. The figure's winner is the second {1,2} chunk in the digitizer's enumeration, and the kit's exact
  chunk for list 0 1 is the first or the second depending on the seed (`picks-4.txt`: second for seeds 0, 2, 3,
  first for seeds 1, 4), so the figure's index cannot be matched to the kit's order labels.

Reported beside S and A on every trial, never gating: P, the exact chunk (item set and order), and the failure
kinds. The field gives every item set's chunks the permutations of one r per size, so it is invariant under
relabelling items and a prefix trial stands for every ordered list of its length (calibration result, T2
`094-measure-5-kg14-calibration-result`). Stage C checks S and A on all 205 ordered lists at 205 chunks and reports
P on them.

### 2.3 Reported targets, not gating

R-T1, Fig 7A and 8A non-item-1 values. Figs 6, 7 and 8 are one field with the same first item and identical
input before t = 1.5, so 8A (t = 1.0207, −0.0445e-4), 7A (t = 1.1207, −0.104e-4) and 6A (t = 1.4859, −0.214e-4)
are three times on one trajectory. They are reads of 2 and 4 px, so they are reported, each with a ±3 px band,
from the n = 4 list 0 1 run.

R-T2, Fig 6 crossing window. 6C's largest chunk is .0146 and 6D's winner is .986, so the paper's first crossing
of .2 for 1-2 at 64 chunks lies in (8.7265, 10.9614). Reported per seed: the model's first crossing time of .2,
and whether the {1,2} winner has c > .2 by 10.9614. It is reported because the timing moves with the bottom-up
and time-scale differences that section 10 puts out of scope.

R-T3, the 6D winner's value (.986) and the 6A item-1 magnitudes. Reported, with the slope of figure on model for
the item-1 chunks at 6A (the ledger's 0.417), per fit: at every point in `stage-a.tsv` and in the labels of every
Stage C point.

R-T4, the minimum c over all chunks at t = 10.9614 (n = 4, list 0 1), against the 6D read of −.0103 and against
−F. Reported per point that reaches B1.

R-T5, each fit's b = E·F·H against CG87's CF = 1088. Reported per point that reaches B1 and in every Stage C
label; not a target.

## 3. Fixed for the whole study

| Item | Value | Source |
| --- | --- | --- |
| Equations | KG14 eqs 1-10 as `Kg14Circuit` runs them, learning off | RDR-094 Steps 2-3 |
| Printed constants | α = β = .75, input .01, decay .7, y rate 5, A = .5, B = 3, D = 30, R = 1, time scale 4, ε = .01, λ = .1, μ = 3, p = 3/(10√3), f0 = .75, g0 = 1 | `Kg14Params`, ledger K1-K19 |
| Readings | f, g rectified; masking sum includes K = J; the printed normalizer Σ_K \|K\|(1+\|K∩J\|) | RDR-094 discoveries 11, 13 |
| Weights | `Kg14Fixture.field(seed, n)` from `r-vectors.txt` | export_fixture.py |
| Step | dt = 2^-8, FP32 explicit Euler; the time-step rule of section 7 | RDR-094 time-step rule |
| Readout | first step end with some c > .2; argmax then; ties to lowest index | eq 11 p. 12; `Kg14Readout` |
| Horizon | t = 30 (`Kg14Params.T_END`) | probe |
| E | 1 (not identifiable; section 1) | |

## 4. Search space

Coordinates. F, and the two rest products a = E·F·L and b = E·F·H. A point sets L = a/F and H = b/F.

F, 11 values: .003 × 10^(k/4) for k = 0 to 6 (.0030, .0053, .0095, .0169, .030, .053, .095), then .3, 1, 3, 10.
The lower bound is printed: activity "remains above −F" (06c8232f), and Figs 6C and 7C show chunks at −2.38e-3
and −2.46e-3, read 65 and 19 px below zero. .003 is above both reads plus 4 px. The upper bound is CHOSEN's F.
The grid is finer below .1 because the shunt ratio between threshold and rest, (.2 + F)/F, changes fastest there
(67.7 at .003, 7.7 at .03, 1.02 at 10). The 6D and 7D reads (−.0103, −.0089) would put F higher, but they are 3 to 4 px
reads. .0063 is a declared label threshold, not a value derived from them: a fit with F < .0063 (two grid values,
.0030 and .0053) is labelled, and R-T4 reports each fit's 6D minimum against −.0103 and against −F.

At each F:
- L-only arm: b = 0, a = 10^(−3 + j/8), j = 0 to 16 (.001 to .1), 17 points.
- H-only arm: a = 0, b = 10^(1 + j/8), j = 0 to 16 (10 to 1,000), 17 points.
- Mixed: a = 10^(−3 + j/4) by b = 10^(1 + j/4), j = 0 to 8 each, 81 points.
- Zero control: a = b = 0.

That is 116 points per F and 1,276 in all, enumerated once in D0. The a and b ranges reach a decade beyond the
ledger's band estimates on each side.

Families. There are four, defined here and nowhere else:
- L-only: b = 0 (H = 0), the L-only arm.
- H-only: a = 0 (L = 0), the H-only arm.
- Mixed L-heavy: a mixed point with θ ≥ .5.
- Mixed H-heavy: a mixed point with θ < .5.

θ is defined for the mixed points only: θ = v_L / (v_L + v_H), where v_L is the Stage A value of the pure point
(a, 0, F) and v_H that of (0, b, F), each the seed mean of the fifteen non-item-1 chunks. Both lie on the pure
arms' grids. The zero control has no family. L-only and mixed L-heavy are the primary families, because section
5.2 names the feedforward term as the size compensator. The two H families are run because the band includes
them, they cost little, and leaving them out would be a choice the print does not make.

Readings. Every point is scored under `out1` (off-set items inhibit with weight 1, the kit's form) and `out0`
(W_kJ = 0 off J, so the feedforward term is 0 with learning off). Under `out0` a point (a, b, F) is the point
(0, b, F); the kit runs `out0` as L = 0, exactly. So `out0` needs no runs of its own: its score at a point is the
score of the H-only point with the same b and F, its twin. As in the scale study's Amendment 2, both readings are
scored and reported at every point. A fit is reading-independent only when both readings fit at the same
(a, b, F). A fit under one reading is reported as a fit of that reading, and every outcome names the reading. The
twin's depth is limited as section 7 says.

## 5. What is known before any run

K1. At t = 1.4859 the non-item-1 chunks receive no bottom-up input: their weights on item 0 are 0 and x of items
1 to 3 is 0. Their c is set by inhibition alone. With |c| near 2e-5 and F ≥ .003, the shunt E(c + F) equals E·F
to within 1%, so T1 depends on a and b and hardly on F. Under the L-only arm all fifteen non-item-1 chunks obey one
equation and take one value.

K2. In a prefix trial the feedforward term of the exact chunk J and of every superset J+ of the presented set is
exactly 0 at every step and every size, under any reading of the undefined weights (scale study F3). L cannot
decide J against J+. It acts on subsets, permutations of other sets, and chunks that meet the presented set.

K3. Ledger measurements in the probe (seed 0, LSODA): the T1 value is −0.155e-4 at a = .01, b = 0, and linear in
a; −0.16e-4 at b = 100 and −1.42e-4 at b = 1,000, with a = 0; CHOSEN gives −2719e-4 under `out1` and −5.1e-4 under
`out0`. By those slopes the band is roughly a in [.0074, .020] on the L-only arm and b in [71, 203] on the H-only
arm.

K4. CHOSEN's inhibitory gains at the threshold c = .2 are E·H·(c + F) = 5,736 and E·L·(c + F) = 181. Inside the
band they are at most b(1 + .2/F) and a(1 + .2/F). The masking value reaches CHOSEN's 5,736 only for F below
about .007 (two grid values, .003 and .0053). The feedforward value stays below 1.4 at every F ≥ .003, under the
calibration's smallest feasible E·L·(c + F) of 3.2 (E·L = .316 at F = 10). This is a rough guide: it holds the
masking and feedforward sums fixed across gain sets, which they are not.

K5. Prior calibration evidence (RDR-094 measure 5, right size only, 40 trials at 64 and 205 chunks, half-decade
grids). Under `out0` (the H-only arm) no point in E·H from 1 to 1e6 and F from .003 to 100 selected the right size
on all 40; the best at F = .003 was 13 of 40. Under `out1` the best right-size count falls as F falls: 40 at F ≥ 1,
39 at .3, 35 at .1, 25 at .03. The out1 grid points that the K3 slopes place inside the band (14 at F = .03, 8 at
F = .1) scored 10 or 11 of 40, and their misses were 3- and 4-item chunks containing unpresented items winning
short lists. The placement is by slope estimate, not by a run. F below .03 under `out1` has never been run.

## 6. Expectations

E1. No point meets selection at Stage B1: weak inhibition at rest lets the larger chunks' self-excitation
(D|J|f(c)) carry a superset past the exact chunk, as in K5, even at 64 chunks. Expected outcome O4a.
E2. If any point passes B1, it is under `out1`, at F ≤ .0095, with b in the upper half of the band (K4).
E3. The L-only arm fails B1 at every F, by superset steals: with b = 0 nothing masks the larger chunk, and L
cannot separate J from J+ (K2).
E4. The H-only arm fails B1 at every F (K5).

What would show these wrong: any point that meets selection (E1); a passer at F ≥ .03 or under `out0` (E2); an
L-only or H-only passer (E3, E4). The study reports each against its count. No expectation changes a bar.

## 7. Stages and controls

A stage gates the next. If a stage fails its check, later stages do not start (outcome O0).

D0, static checks, no integration. The grid enumerates 1,276 distinct points with L = a/F and H = b/F as the floats
the kit receives. `r-vectors.txt` holds seeds 0 to 9 at n = 4 to 9; before revision 1 seeds 5 to 9 existed only at
n = 5, and `export_fixture.py` now writes them at n = 4 and 6 to 9 (run as the first command of section 11), with
rows for a seed equal across n (scale study F1). The fifteen T1 chunk indices (singletons 1, 2, 3 zero-based, and
the twelve 2- and 3-chunks in `digitized.json` order) equal the kit description's non-item-1 chunks at n = 4. The
snapshot interpolation is unit-tested. The probe identity: `simulate(..., ff="out0", L=x)` and
`simulate(..., ff="out1", L=0)` agree bit for bit on one 64-chunk run. The out0 twin of every
grid point is on the grid: (0, b, F) on the H-only arm, or the zero point at that F when b = 0 (an L-only point's
twin, which fails T1 by C2, so every L-only point is out0-failed at Stage A).

R0, controls on the kit. Each failure is O0.
- C1, negative control. CHOSEN must fail T1 under both readings. Its values must agree with the ledger's probe
  values (−2719e-4 under `out1`, −5.1e-4 with L = 0) within the C3 tolerance. CHOSEN passing T1 means the target
  or the harness is wrong.
- C1b, reproduction. CHOSEN at the scale study's settings must give its recorded counts: P on 40 of 40 prefix
  trials at 64 and 205 chunks (seeds 0-4), and on the hold-out (n = 6 to 9, seeds 0-4) P 71, A 66, P and A 66,
  with the same nine misses as `kg14-scale-study/summary.txt`.
- C1c, scorer control. The same CHOSEN trials (the 40 B1 trials) are scored through the B1 scorers as the harness
  will run them at every point: S, A, X, P, and T2b to T2d from the n = 4 list 0 1 trials. CHOSEN is an out1 gain
  set, so S and P gate under out1 only and must be 40 of 40 (P was, C1b); a scorer that scores CHOSEN's out1 S or P
  below 40 of 40 is a harness fault. CHOSEN under out0 is scored and recorded in `controls.txt`, labelled out0 and
  not gating (the RDR-094 calibration found no out0 point selecting; best 27 of 40). CHOSEN's A,
  X and T2b-d results have no prior record. They are written to `controls.txt` and are not gating. They are
  printed beside every Stage C point's, so a reader sees what the scorers give a gain set known to select.
- C2, zero control. At a = b = 0 the non-item-1 chunks stay at 0 and fail T1 (shallower than the band).

Stage A, the Fig 6A screen. Every grid point, n = 4, list 0 1, seeds 0 to 4, to t = 1.4859. Scores T1 and T2a per
seed. A point passes Stage A when T1 and T2a hold on all five seeds. Also recorded: R-T1 at 1.0207 and 1.1207, R-T3
per point, the per-chunk values, and the spread of v across F at fixed (a, b), which K1 expects under 1%. If no
point passes Stage A, the ledger's measurement is not reproduced, and that is O0.

If more than 400 points pass Stage A, 400 go on to B1, chosen so that every cell is represented: the 44 cells of
(F, family) in order of F ascending, then the family order L-only, H-only, mixed L-heavy, mixed H-heavy; each turn
takes from a cell its passer whose seed-mean T1 value is nearest −0.214e-4 (ties to the smaller a + b) until 400
are taken. When this cap triggers, every label of every outcome says B1 and everything after it ran on that subset
of Stage A passers only, and the O3, O4a and O4b statements hold for the subset.

Stage B1, selection at 64 and 205 chunks. Every Stage-A passer that goes on, under `out1`; `out0` scores are
looked up (section 4). The 40 trials of T3 at n = 4 and 5 to t = 30, and T2b-d from the n = 4 list 0 1 trials. A
point meets selection when S and A hold on all 40 trials and X holds on the five n = 4 list 0 1 trials. A point
passes B1 when it meets selection and T2b-d hold on all five seeds. Both counts are written.

Out0 twins. A point's out0 result at a stage is its H-only twin's result at that stage. A twin runs a stage only
if it passed the stage before; a twin that stopped at an earlier stage is out0-failed there, and that is the
point's out0 result. An H-only point is its own twin. The label "both readings" (section 8) needs the twin to
have passed every stage the point did, Stage C included. Stage C runs no twin of its own, so a twin that was not
a Stage C point leaves the label at `out1` only with "out0 not confirmed".

Stage B2, the larger sizes, in order 516, 1,099, 2,080, 3,609. A point runs a size only if it passed every trial
at the size before. If more than 44 points pass B1, one per cell of (F, family) goes on (11 × 4 cells): the cell's
passer whose seed-mean T1 value is nearest −0.214e-4, ties to the smaller a + b. When this cap triggers, every
label says B2 and Stage C ran on cell representatives only, and the O1, O2, O2v and O3 statements hold for the
representatives. A point passes B2 when S and A hold on all 80 trials.

Stage C, confirmation, for at most one point per family (four families, so at most four points). Among the
family's points that pass every size, the point with the most passing grid neighbours (adjacent F, a or b index on
its own grid), ties to the T1 value nearest −0.214e-4, then the lower F. For each:
- seeds 5 to 9 at all six sizes, the 120 prefix trials, S and A on every one, and X on the five n = 4 list 0 1
  trials; T1 and T2b-d re-scored on seeds 5 to 9 at 64 chunks under the same gates as B1;
- all 205 ordered lists at n = 5, seeds 5 to 9, 1,025 trials, S and A on every one, P reported;
- the B1 trial set rerun at dt = 2^-9, with every pick unchanged (RDR-094's time-step rule);
- C3 below.

C3, probe-against-kit agreement. At CHOSEN (`out1` gating, `out0` recorded; Amendment 1), the zero control, the T1 band centres of the two pure
arms at F = 1, and every Stage C point. The probe runs `kg14.py simulate` (LSODA, double) with `ff` passed
explicitly, since `simulate` defaults to `out0`, and `simulate_euler` in double at the kit's step as the bridge.
- T1: each of the fifteen chunk values agrees with LSODA within the larger of 1 px (0.033e-4) and 1% of the LSODA
  value, and T1 pass or fail is the same in both.
- Picks on the 40 B1 trials: the same winner as LSODA, with symmetric ties (RDR-094 discovery 14) excepted, and a
  crossing time within .015; against `simulate_euler`, the same winner and the crossing step within one.
- For Stage C points, also the 20 trials at 3,609 chunks: the same winner.

Before Stage C starts, one 3,609-chunk LSODA trial at CHOSEN (n = 9, seed 0, list 0 1, `out1`) is timed and the
time written to `probe-check.txt`. Its time times 20 trials times the number of Stage C points must fit the 60
minute C3 budget; if it does not, an amendment sets the budget before Stage C. The budget is a reserve and may be
raised by amendment; the trial set is not reduced.

Dispositions. A C3 failure at CHOSEN, the zero control or either pure-arm band centre is O0 (the Stage A vehicle
is not trustworthy). A tolerance missed by less than ten times may be
widened once, by amendment, to the measured level; no bar changes. A failure at a Stage C point marks it
vehicle-dependent, and a vehicle-dependent point cannot carry outcome O1; it carries O2v. A C3 check that has not
finished when the budget ends is a timeout, neither a pass nor a disagreement. A timeout at CHOSEN, the zero
control or either pure-arm band centre is O0. A timeout at a Stage C point leaves the point C3-unresolved: it cannot carry O1 and counts as
vehicle-dependent for O2v, labelled "C3 timeout" with the checks that finished. A finished check that disagrees is
a failure whether or not another check timed out. One rerun with the budget doubled is allowed, from the harness
reserve, and a second timeout stands.

Time-step rule during the search. Every run records the largest chunk self-derivative times dt (the scale study's
`trials.tsv` column). A point whose runs reach 1.5 is rerun at 2^-9, then 2^-10, before it is scored. The reruns
come from the step reserve (section 11). A point whose rate·dt is still 1.5 or more at 2^-10 is FAIL-unstable at
that stage: it fails the stage, is labelled FAIL-unstable, and is counted in every outcome by stage, family and F.
It is not rerun at a smaller step.

## 8. What counts as a fit

A fit is one (E·L, E·H, F), under one reading, that meets every gating target on every seed and every size:
- T1 on each of the fifteen non-item-1 chunks, with the T2a sanity check holding.
- T2b-d: the {1,2} chunk takes the lead, and every other chunk is quenched at 6D.
- T3 at 64, 205, 516, 1,099, 2,080 and 3,609 chunks: S and A on every one of the 120 trials, and X on the 64-chunk
  list 0 1 trials. A trial that meets S and fails A fails, and so does the reverse. P is reported.
- The time-step rule and C3 hold at that point.

One gain set covers every size. A set that passes at some sizes and not others is not a fit; section 9 reports how
far it got. A fit is reading-independent only when (a, b, F) fits under `out1` and its twin (0, b, F) fits too, to
the same depth (section 7).

## 9. Ordered outcomes

The outcome is the first that applies.

Standing labels. Every outcome from O1 to O4b carries: the reading (both, or `out1` only, with "out0 not
confirmed" where section 7 says so); the family (of the four) and the count of passing points per family; the
count of points with F < .0063; the count of FAIL-unstable points by stage, family and F; and whether the B1 cap
or the B2 cap triggered (then the result holds for the subset or the cell representatives only). O1, O2, O2v and O3
also carry, for each fit, the R-T3 slope, the R-T4 minimum c, and b against CF = 1088 (R-T5), and this condition,
verbatim: "T1 passes are conditional on the printed time scale; H-arm passes also on the item-1 overshoot". The
H-arm clause applies to every point with b > 0 (H-only and both mixed families).

O0. Harness or control failure. D0 fails, C1 or C1b or C1c or C2 fails, Stage A has no passer, or C3 fails or
times out at CHOSEN, the zero control or either pure-arm band centre. Stop. Fix the harness only, never a target, a bar or the grid, and rerun
the failed stage within the harness reserve.

O1. Fit at every printed size, confirmed. A Stage C point passes everything, C3 included. Labels: the standing
labels, with each Stage C point's results. This statement holds for the points Stage C ran.
- RDR-094: discovery 13's statement that the KG14-shaped field does not reach KG14's range is a property of
  CHOSEN, not of the printed equations. The scale study's O2 stays as a finding about CHOSEN. Discovery 12's
  "the printed model is not the simulated one" narrows to the item-1 magnitudes and timing (section 10). CHOSEN
  fails Fig 6A by the C1 factor, so the kit's field of record is the wrong one. The post-mortem needs an addendum.
- RDR-099: its Critical Assumption that CHOSEN is the KG14-shaped field the learning run should use is
  superseded. Moving RDR-099's KG14 runs (lamina-fs7.7) to the confirmed set changes its declared field: its
  control (a), its probe agreement and spike 1's measurements (on which N3, N2 and E1c were set) were taken at
  CHOSEN and would be re-measured first.

O2. Fit at every printed size in sample only. A point passes Stages A to B2 on seeds 0 to 4, Stage C ran, and no
Stage C point passes all three of the fresh-draw, all-list and 2^-9 checks. A point that passes all three and
fails C3 is O2v. This
statement holds for the points Stage C ran (at most one per family), not for every B2 passer. Labels: the
standing labels, plus which Stage C check failed at each point.
- RDR-094: the in-sample result weakens discovery 13 but does not overturn it; the record says the fit does not
  survive fresh draws.
- RDR-099: no change to its field of record. Its assumption text gains this result.

O2v. Fit at every printed size on the kit, vehicle-dependent. No Stage C point passes everything, and at least one
Stage C point passes the fresh-draw, all-list and 2^-9 checks and fails C3 (a C3 timeout counts, labelled). This
statement holds for the points Stage C ran. Labels: the standing labels, plus which C3 check failed or timed out
and its measured disagreement.
- RDR-094: discovery 13 is not overturned. The kit selects at a Fig-6A-consistent gain set at every printed size,
  but the result depends on the integration vehicle, so it is a finding about the kit's step and not about the
  printed equations. The record says which C3 check failed. The disagreement is a finding for the time-step rule.
- RDR-099: no change to its field of record. The point is not a candidate until the disagreement is resolved, and
  which vehicle is authoritative is an owner decision.

O3. Fit at 64 and 205 chunks only. Some point passes B1 and none of the points that ran B2 passes all of it. This
statement holds for the points that ran B2 (the cell representatives, if the B2 cap triggered). Label: the standing
labels, the largest size reached and the count of points reaching it, the failure kinds at the first failing size
(superset, subset, other set, wrong size, no pick; A failures; permutation failures are P-only and are reported),
and the reading and family of the B1 passers.
- RDR-094: discovery 13 stands and now covers Fig-6A-consistent gains too. KG14's fixed-parameter claim past 205
  chunks, that a list chunk of the correct size is selected, is not reproduced by the printed equations at any set
  in bounds that also meets Fig 6A. If the L-heavy families fail at the larger sizes, section 5.2's compensator
  does not compensate in this model; K2 is the expected reason for superset failures.
- RDR-099: its KG14 runs are at 205 chunks, so a B1 passer is a candidate field of record that meets Fig 6A where
  CHOSEN misses by about 13,600 times. Which field RDR-099 uses is a section 14 decision.

O4a. Nothing meets selection. Stage A has passers and none meets selection at 64 and 205 chunks (S and A on all 40
trials, and X). Label: the standing labels, counts of B1 failures by kind and by family, F and reading.
- RDR-094: discovery 12 extends from the item-1 magnitudes to the gains. With the printed equations, normalizer
  and constants, no gain set in bounds meets Fig 6A's absent requirement and KG14's printed selection criterion
  together. Discovery 13's calibration buys selection by inhibiting chunks at rest about 13,600 times more
  strongly than the figure shows. The kit's field stays CHOSEN. Its javadoc and the RDR's convention sheet should
  record the Fig 6A miss next to the existing note.
- RDR-099: CHOSEN stays its field of record, and lamina-fs7.7 is unblocked. Its Critical Assumption's status line
  cites this result: CHOSEN is accepted as the field of record knowing it fails Fig 6A, and no Fig-6A-consistent
  alternative selects.

O4b. Selection met, trajectory not. Some point meets selection at 64 and 205 chunks and none passes T2b-d. Label:
the standing labels, the count of points that meet selection by family, F and reading, the T2 failures by part
(b, c, d), R-T2 and R-T4 for those points, and control C1c's T2b-d result for CHOSEN. If CHOSEN also fails
T2b or T2c on any seed, O4b is labelled "T2 snapshot timing fails at CHOSEN too" and is read as evidence about the
snapshot times, not about the gains.
- RDR-094: selection at Fig-6A-consistent gains is reproduced at 64 and 205 chunks, and only the Fig 6 trajectory
  (order and timing of the 6B-D snapshots) is missed. Because the snapshot times depend on the bottom-up and
  time-scale differences that section 10 leaves unfitted, this does not show the gains wrong. Discovery 13's
  claim that selection and Fig 6A cannot both be met weakens at 64 and 205 chunks and is untested above them,
  since B2 does not run for these points.
- RDR-099: no change to its field of record. The selecting points are candidates at 205 chunks with a missed
  Fig 6 trajectory, and whether to run them is a section 14 decision.

No outcome adds a run, a target, a grid point or a bar. A label is a count, not a new test.

## 10. What the study must not do

- No size-dependent gains. The printed model has one set, and KG14 says selection held "without the need for any
  parameter changes" (8d61d144). Every point is scored with the same gains at every size.
- No freezing, scaling or replacing the normalizer. The scale study's CF-N was a diagnostic lesion that
  contradicts the conservation rule (1116209b) and stays one.
- No fitting of the bottom-up amplitude difference. The figure's item-1 chunks at 6A are about .417 of the
  model's plus 1.1e-4 (ledger); the cause is unidentified and not one of the four gains. Item-1 magnitudes in any
  panel are not targets; the slope is recorded per fitting point (R-T3). The same holds for the time-scale
  inference in the replication note (growth between the A panels suggests a time constant near 1.85 against the
  printed 4). Both are recorded, never fitted. T1 is read at t = 1.4859 with the printed time scale, so every T1
  pass is conditional on it. Under the H arms the item-1 difference also biases T1: the masking numerator grows as
  g(c) ≈ c² of the item-1 chunks, which the model overshoots, so an H-arm pass of T1 is conditional on that
  overshoot as well.
- No change to a printed constant, the readout, the threshold, the rectification, the weight rule, the
  trial reset, or the step rule.
- No grid extension after data. A fitting point on the F floor is bounded by print and reported as such.
- No redundant fields (section 14), no learning, no other masking or signal readings.
- No new target, tolerance or bar after any run it would affect.

## 11. Cost and commands

The unit U is one pass of the 80-trial hold-out on the kit at batch 1 to the crossings, 20.9 s on one lab-m grant
(T2 `094-step4-whole-step-cost`). Per-step kit costs from the same record, batch 1: 205 chunks 14.0 µs, 516
34.7 µs, 1,099 72.1 µs, 2,080 140.0 µs, 3,609 241.8 µs. The 64-chunk cost is not measured and is bounded by the
205 cost. A run to t = 30 is 7,680 steps.

| Stage | Work | U |
| --- | --- | --- |
| R0 | CHOSEN Fig 6A both readings; CHOSEN 40 B1 trials (scored through the B1 scorers, C1c) and the hold-out to t = 30 (3.48 U, scale study); zero control | 4 |
| A | 1,276 points × 5 seeds × 381 steps at n = 4 | 2 |
| B1 | Stage-A passers × 40 trials to t = 30, 4.3 s each; about 264 expected from the K3 slopes, capped at 400 | 57 expected, 83 at the cap |
| B2 | at most 44 points (one per cell of 11 F × 4 families) × 80 trials to t = 30, 75 s each if a point runs every size | 158 at the cap |
| C | at most 4 points (one per family) × (120 trials, 1,025 lists at 205 chunks, the B1 set at 2^-9), 9.5 U each | 38 |
| Step reserve | reruns at 2^-9 or 2^-10 under the time-step rule | 40 |
| Harness reserve | one rerun of a failed stage after a harness fix | 30 |
| Total | | 355 |

The cap is 360 U, 7,524 s, about 2.1 h on one lab-m grant. Exceeding it needs an amendment before the run. Under
E1 (outcome O4a) the study uses about 63 U, about 22 minutes. The bead rule that puts P2 (`lamina-8k8`) first above
1,377 passes does not trigger. C3 runs in the Python probe and is not counted in U; its budget is 60 minutes wall.
Out0 twins run nothing extra (section 7).

Commands, from the lamina checkout. Light commands run locally. Each stage is one `lab-remote` run, started as a
background Bash command with its output redirected to a file in the session scratchpad. One run at a time; the next
stage starts only after the previous one has exited and its gate has been read from the fetched files.

```
python3 -I -W ignore docs/masking-field/kg14-probe/export_fixture.py src/test/resources/com/hellblazer/lamina/cortical/kg14
./mvnw -q test -Dtest=Kg14GainRefitHarnessTest
lab-remote -c lab-m --fetch docs/masking-field/kg14-gain-refit -- \
  ./mvnw -q test -Dtest='Kg14GainRefitTest#<stage>' -Dsurefire.excludedGroups=none \
  -Dkg14.refit.dir=docs/masking-field/kg14-gain-refit
python3 -I -W ignore docs/masking-field/kg14-probe/refit_probe_check.py docs/masking-field/kg14-gain-refit
```

`<stage>` is `controls`, `stageA`, `stageB1`, `stageB2` or `stageC`, in that order. If the probe check takes more
than a few minutes, it runs as `lab-remote -c lab-s -- python3 ...`.

## 12. Code and files

Test tree, package `com.hellblazer.lamina.cortical.kg14`:
- `Kg14GainRefit`, the harness, in the shape of `Kg14ScaleStudy`: the grid, families, readings, the trial sets,
  snapshot interpolation, the T1 to T3 scorers (S, A, X and the reported P), the stage gates and the writers. Each
  trial's row is written as the trial finishes.
- `Kg14GainRefitHarnessTest`, fast and untagged: D0, the scorers on hand-made states, C2 on a short run, and the
  out0-equals-L = 0 identity on the kit.
- `Kg14GainRefitTest`, `@Tag("slow")`, one `@Test` per stage, ordered; each writes its files and its gate result.
- `docs/masking-field/kg14-probe/refit_probe_check.py`: C3. It also re-derives the ledger script's CHOSEN numbers,
  since `fig6a_ff.py` lives only in a session scratchpad.

Output in `docs/masking-field/kg14-gain-refit/`: `static-checks.txt` (D0), `controls.txt` (R0), `stage-a.tsv`
(point, F, a, b, E·L, E·H, family, θ, seed, the fifteen values, T1, T2a, R-T1, R-T3 slope), `stage-b1.tsv` and
`stage-b2.tsv` (point, reading, size, S, A, X, P, size-correct, failure kinds, largest self-rate × dt, R-T4 minimum
c, b), `trials.tsv` (one row per trial), `stage-c.tsv`, `probe-check.txt` (C3, with the 3,609-chunk timing) and
`summary.txt` (outcome, labels with counts, units used). Already in the directory from revision 1:
`reread_fig6a_singletons.py` and `fig6a-singletons-reread.txt` (section 2.1).

## 13. Amendments

An amendment is dated, written into this file and noted on `lamina-mh4` before the run it governs. It may fix a
harness defect, a file name, the reserves, the C3 wall budget, or a C3 tolerance once as section 7 allows. It may
not change a target, a tolerance on a target, the grid, a bar, a stage gate, a selection rule or a reading after
data that the change would affect exist.

Amendment 1, 2026-12-09, after the controls stage and before stage A. C3 at CHOSEN gates under `out1` only; the
`out0` check is run and recorded in `probe-check.txt`, not gating. Reason: CHOSEN is an `out1` gain set (as C1c
already records); under `out0` it selects on 26 of 40 trials, its crossings are slow and marginal, and the kit's
Euler and LSODA disagree on 4 of 40 (three crossing times .025 to .031 against the .015 bar near t = 18, one
winner). CHOSEN under `out1` and the zero control agree on all 40. The control's purpose, showing the Stage A
vehicle is trustworthy, is met by those and by the pure-arm band centres. No target, bar, grid, gate or reading
changes. The `out0` disagreement is reported as a finding: on marginal crossings the kit's step and LSODA can pick
different winners. Owner approved.

## 14. Decisions for the owner

Each is a default, pending owner confirmation. Items marked (post-data) are taken after the data and do not
affect any gate.

1. Default, pending owner confirmation (post-data): a fit under `out1` only may replace CHOSEN as the kit's field of
   record, with the reading labelled. CHOSEN is itself `out1`-only, and every L-arm fit is `out1`-only by
   construction.
2. Default, pending owner confirmation: the F grid floor is .003 and a fit with F < .0063 is labelled (section 4).
3. Default, pending owner confirmation: R-T1 (the 7A and 8A non-item-1 values) is reported, not gated.
4. Default, pending owner confirmation: the redundant fields (128, 192, 410, 615 chunks) are out of scope.
5. Default, pending owner confirmation (post-data): the study reports every confirmed family and names no field of
   record.
6. Default, pending owner confirmation: Stage B2 runs on the kit, the production class, not the hand-fused oracle.
7. Default, pending owner confirmation: T2d gates on winner identity and quench only; "c > .2 by 10.9614" is R-T2,
   reported.
8. Default, pending owner confirmation (post-data): edits that follow an outcome (RDR-094's post-mortem addendum, the
   `Kg14Params` javadoc, RDR-099's field of record and assumption text) are not made by this study.
9. Default, pending owner confirmation: the selection criterion is KG14's printed one, a chunk of the correct size
   (S), with A; exact-chunk P is reported, and at 64 chunks the exact {1,2} item set is gated (section 2.2).
