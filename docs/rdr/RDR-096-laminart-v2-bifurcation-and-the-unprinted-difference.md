---
title: "LAMINART's figures at the printed parameters: finding the printed or unprinted difference"
id: RDR-096
type: Architecture
status: closed
closed_date: 2026-12-07
priority: medium
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-07
accepted_date: 2026-12-07
related_issues: [ART-7l1h, ART-q1c2.2.11]
---

# RDR-096: LAMINART's figures at the printed parameters: finding the printed or unprinted difference

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template. Write for a smart reader who
> may not know the jargon; define terms on first use; simplified, never
> simplistic.

## Problem Statement

RDR-095 ported LAMINART, the laminar model of visual areas V1 and V2 in Raizada & Grossberg (2001), onto the laminar
kit (lamina's library of cortical layer populations and pathways), and scored it against the paper's figures. Each
area has layers 6, 4 and 2/3; layer 2/3 cells (z) group collinear edges, and the figures plot their activity along
cross-sections. The kit expresses RDR-095's reading of the printed equations: the Phase 1 to 3 expression and
mutation tests pass, and at every readout the FP32 kit agrees with an FP64 copy of that reading to 2.4e-5.

The figures do not reproduce. Against the paper's curves (digitized to a tolerance of 1e-4), Figs 1b and 3e match on
ordering (flankers raise the target; a target among iso-oriented bars is weaker than among cross-oriented bars, which
is weaker than alone) and miss every amount by 0.03 to 0.10 at the CENTRE reading (Fig 3e by 0.077 to 0.124 across the
four readings). The held-out Figs 4c and 5c miss at all 93 compared
samples. RDR-095 ran four readings of the digitized kernels (CENTRE, the bin's centre; FLOOR and CEILING, its edges, with a zero entry
read as 0 in all three; ZERO_AT_HALF, a zero entry read as half a bin): no verdict changes between them (T2 `dyad_rdr/095-gate-results`,
files in `docs/laminart/gates-results/`).

A diagnosis after scoring, on Fig 1 low contrast, explains the background floors of Fig 1b. V1 alone holds the
background at exactly 0. With V2, V2's layer 2/3 completes outward along the bar axis to the lattice ends and drives
V1 through the V2-to-V1 term (V21, eqs 14 and 15) into layer 4 (eq 18), lifting V1's background to about 0.2.
Without V21, V2 still completes and V1 stays exactly 0 (`LaminartV2RunawayTest`, lamina a2f968e). Of the V2 T+ scales
tried (printed 0.625, then 0.7, 0.8, 0.9, 1.0), the converged state changes between 0.7 and 0.8; at 0.7 it runs away
in the flankers case only. These sweeps were run on the FP64 copy during diagnosis and their outputs are recorded
only in T2 and T3; they are not reproducible from the repo.

The floors are not the whole failure. The amount and shape misses on Figs 3, 4 and 5 run partly the other way and
nothing explains them yet (Gap 2). This RDR is the search for the difference, printed or unprinted, run so that a
positive result means something.

### Enumerated gaps to close

#### Gap 1: The difference is unknown, and the cheap diagnostics have not been run

The candidates, ordered in the Approach, include RDR-095's own readings of the equations, parameters and kernels that
the paper prints only as figures, a source discrepancy in the interneuron drive, a mirror asymmetry in the digitized
kernels, the lattice boundary, the readout and its time, and the authors' code. Several can be separated on the FP64
copy without a new source. Some were touched after RDR-095 scored its gates: padding the lattice by 8 rows (the
runaway stays); the readout time, pre-registered but run on Fig 1 low only (no time fits better than convergence); and
post-hoc parameter variants, not results: T+ 0.7 to 1.0, ψ = 1, Γ = 0.3, H x0.5, H_V2 x0.8 and x0.9, V12^4 2.5, T+ and
T- swapped, Grossberg & Williamson's eq 26 form, V21 0.5, a Fig 4 and 5 run with V2 T+ unscaled, and others not
recorded (`dyad_rdr/095-gate-results`; T3 `debug-finding-laminart-v2-runaway-background-z`). None of the recorded ones was run on all nine
stimuli or scored by a rule.

#### Gap 2: The amount and shape misses on Figs 3, 4 and 5 are unexplained

Fig 3e: all three bars are low at every kernel reading, by 0.077 to 0.124. Fig 4c: inside the line the model is flat at
about 0.15 to 0.16 over cells 14 to 36, where the paper decays from 0.27 to 0.17 (0.131 at cell 38, 0.114 at cell 39), and it is high over cells 37 to 44,
where the paper falls to 0.03. Fig 5c: the model keeps the segment and gap period, at about 60% of the paper's
amplitude, with segments 0.28 to 0.32 against 0.42 to 0.57 and gaps low as well. A raised background (Gap 1's runaway)
explains none of this. Any explanation must account for the shapes as well as the floors.

Attention is part of this gap. In RDR-095's close (`LaminartAttentionEffectTest`, FP64 copy, the printed peak 0.02
against 0), attention produces no net or decaying enhancement: on Fig 5 its whole effect is a suppression of at most
0.047 near the attended end, and on Fig 4 it reorganizes the converged state along the whole line, from -0.133 to
+0.096. The paper's text calls attention's enhancement "purely subthreshold", which needs the layer 6 to 4 balance of
candidate A1. Under RDR-095's pre-declared G5 criterion (`dyad_rdr/095-research-3`) the criterion states no threshold; read against the model's own
background, the gaps (0.055 to 0.077) sit below the cells past the line end (0.09 to 0.21, cells 42 to 51), so the
gaps are not filled (RDR-095's Phase 3 Result).

#### Gap 3: No held-out figures are identified, and none are digitized or sealed

All of RDR-095's figures are read: 1b, 3e, 4c, 5c, and 1c (digitized and printed as an observation). Raizada &
Grossberg (2003), in T3 (catalog 1.12.344, dated 2002 there; version to check against DOI 10.1093/cercor/13.1.100),
reprints simulation figures from Grossberg & Raizada (2000) as time-courses, not equilibrium cross-sections. The 2000
paper itself is not V1-only: its Polat simulation ran the full V1 and V2 network, and its Fig 7 prints equilibrium
cross-sections of V1 and V2, layers 4 and 2/3, for the same experiment as Fig 1, from a model whose equations and three
parameter values differ (Key Discoveries; `096-research-13`, `-14`). Fig 7 is the one held-out candidate found so far;
it qualifies only as a named variant (Held out). Raizada & Grossberg (2001) Fig 2 (De Weerd) has a model curve RDR-095
judged not separable in the caption.

#### Gap 4: A tolerance of 1e-4 cannot be met by any reading of the digitized kernels

The kernels are digitized from 6-bit figure images. Across the four kernel readings, single readout cells move by
0.006 to 0.073 (Fig 1b with-flankers cell 17: 0.224, 0.287, 0.229, 0.297; Fig 3e iso: 0.0995, 0.1175, 0.0920, 0.0820).
A 1e-4 tolerance bounds the reading of the paper's curve, not the model's uncertainty from its kernels; even the true
circuit could not pass it. A pass rule must account for the kernel spread before a candidate can mean anything.

## Relationship to Prior RDRs

RDR-095 built LAMINART on the kit and is the source of every measurement above. Its kit claim stands; its figure
claim is unreproduced, and that is its recorded Phase 3 result. RDR-095 Gap 5 (the layer 6 to 4 path, called
modulatory in the text and driving in eq 17) is carried here as candidate A1, reframed: the paper makes the path
modulatory by balance inside eq 17, not by a gate. Any kit change found necessary goes through the K-record process
with a view from RDR-094's owner, as RDR-095's did. RDR-093 and RDR-094 are not affected unless that happens.

## Context

### Background

See RDR-095 for the circuit, the stimuli and the readout rule (T2 `dyad_rdr/095-gate-readout`: V1 layer 2/3 z
rectified at 0, [z]+, over the bar cross-section). The diagnosis is in T3
`art-architecture/debug-finding-laminart-v2-runaway-background-z`; the post-hoc sweeps are in T2
`dyad_rdr/095-gate-results` and that T3 note.

Terms used here. The kit is lamina's laminar cortical library (role kernels for layers 6, 4 and 2/3). The FP64 copy is
a double-precision transcription of the equations, written apart from the kit, used to check it; it shares the kernel
assembly with the kit (Critical Assumptions). V1 and V2 are the two visual
areas; V21 is the V2 to V1 feedback weight. x, y, z, m, s are the paper's cell activities (layer 6, layer 4, layer 2/3,
layer 4 interneuron, layer 2/3 interneuron); T+ weights the inhibition of layer 2/3 cells z by the interneurons s (eq
20), and T- the inhibition among interneurons (eq 21); ψ is the shunt offset in eq 20's (z + ψ) factor; λ is eq 20's gain on layer 4 input, λ[y]+; Γ is the
threshold of the signal function F in eq 13, printed 0.2; W+ and W- are the layer 4 interneuron kernels acting on m;
H and H_V2 are the bipole kernels of layer 2/3 in V1 and V2. G1 to G5 name RDR-095's figure criteria for Figs 1b,
1c, 3e, 4c and 5c; G2 (Fig 1c) was an observation there, not a gate. A class I reading is a choice the paper's text leaves open, made by this project; a class T reading is RDR-095's term for a
reading taken from the paper's text (`095-research-3`). The printed model is the FP64 copy at RDR-095's readings
with no candidate applied. The tries ledger lists every variant and pair run, with its result, so the number of
tries behind any result is visible. FP32 and FP64 are single and double precision.
The calibration set is the figures already read; held-out figures are read once, after predictions are recorded.

### Technical Environment

lamina (this repo), develop. `LaminartEquations` is the FP64 copy; it takes named mutations (five today) and is where
every candidate is first tested. `LaminartGateRuns` and `LaminartGateScore` run and score the FP32 kit on lab-remote.

## Research Findings

### Investigation

Read for this draft (via T3, critique `ART/critique-c5ef6b9-ART-7l1h-2026-12-07`): the 2001 paper's eqs 17 to 23,
parameter text and the layer 6 to 4 passages; Grossberg & Williamson (2001) eq 25 and its outstar account of T+;
Grossberg (2021) on balanced excitation and inhibition; the 2003 paper's figure captions.

### Key Discoveries

- Raizada & Grossberg (2001) describe the layer 6 to 4 on-centre as "inhibited down into being modulatory by the
  overlapping and broader off-surround" (T3 chunk 1a91873c), and attention's enhancement as "purely subthreshold"
  for the same reason (chunk 60168e1d). Modulation is a property of the balance in eq 17, not a separate gate.
  Grossberg (2021) states the excitatory and inhibitory signals are "approximately the same size" (chunk a79f38ea).
- In RDR-095's run, V2 layer 4 y is 0.63 at the lattice ends against 0.09 in the interior (T3 debug finding): the
  off-surround is truncated at the edge, so the balance may fail there. Padding the lattice by 8 rows did not remove
  the runaway (`dyad_rdr/095-gate-results`); padding moves the truncation to the new edge rather than removing it
  (inferred, not read), and whether the padded cells carried surround activity was not recorded. A2's reflecting
  boundary is the test.
- Grossberg & Williamson (2001) drive the layer 4 interneuron m with a quadratic term in x (eq 25, chunk cd8c2bb4),
  where Raizada & Grossberg (2001) eq 19 prints a linear η⁻x. Grossberg & Williamson state the excitation dominates
  when layer 6 activity is low, which is the lattice-end case. Inferred, not yet run.
- Grossberg & Williamson derive T+ from the apical excitation sum by outstar learning, which gives a way to compute
  V2's T+ from H_V2 instead of treating 0.625 as a free scale (critique observation; not checked).
- RDR-095's Fig 1 readouts are mirror-asymmetric on a mirror-symmetric stimulus (with flankers, cell 11 is 0.345 and
  its mirror cell 24 is 0.190), and the asymmetry changes between kernel readings. 22 of 169 W+ kernel cells differ
  under reflection (T2 `dyad_rdr/095-gate-results`). Under FLOOR and ZERO_AT_HALF the centre cells read symmetric
  (0.287 and 0.287; 0.297 and 0.297), so the asymmetry follows the kernel reading. RDR-095's FP64 copy shares the
  kernel assembly (rot90, the r to k assignment) with the kit, so a convention error there is invisible to its
  equivalence tests; one found here reopens RDR-095's kit claim.
- Grossberg & Williamson (2001) is in T3 as catalog 1.12.304 under wrong metadata (title, author, DOI of a Carpenter
  TiCS paper); Raizada & Grossberg (2003) is 1.12.344. Grossberg & Raizada (2000) is in T3 as 1.12.422 since
  2026-12-07.
- Grossberg & Raizada (2000) prints three values that differ from the 2001 paper without the 2001 paper naming the
  change: V21 1.5 against 1, V12^4 2 against 5, λ 2.5 against 1.5 (and δz 0.125 against 0.0125, a rate, not run as a candidate: a rate does not move a fixed point, but near the
  bifurcation it could change which state a run from rest reaches; inferred, not run). The 2001 paper names its other changes from the 2000 model: the sigmoid f on layer 4
  inhibition (eqs 16 to 19 and 23) and direct attention into layer 2/3. These three values are candidates D1 to D4. Both
  papers print eq 21's T- term without a sum over r. Page images read; T2 `dyad_rdr/096-research-13`.

### Critical Assumptions

- The kit is not the problem: it expresses RDR-095's reading (Phase 1 to 3 tests, FP64 agreement). Status: verified
  for the kit against the reading (T2 `dyad_rdr/096-research-1`, `-4`). The reading itself is not verified; that is
  candidate family A, not an assumption. The FP64 copy shares the kernel assembly with the kit, so a convention error
  found by A3 or A6 reopens this assumption and RDR-095's kit claim.
- A qualifying held-out figure (a model figure whose source states its parameters) exists. Status: unverified; Phase 2 decides it, and the plan has a
  branch for its absence (`dyad_rdr/096-research-5`).

## Proposed Solution

### Approach

Test cheap things first and decide the pass rule before any candidate is scored. RDR-095's post-hoc variants (Gap 1)
were looked at before this rule existed; they open the tries ledger, and the rule does not claim to predate them.

Candidates. Phase 1 runs the discrete ones (A1b to A6, D1 to D4); Phase 1b fits A4's time, A7 and B, and runs C in
pairs. Each names its free parameters ("none" means a discrete reading) and its
predicted direction, as the sign of the change in model values (raise or lower) against the printed model. A7V's, B1's
and B2's Fig 1 directions come from the post-hoc runs in Gap 1; the others are written before they are run. The column "V1-only" says whether a V1-only figure can test the candidate (see Held out).

| Id | Candidate | Free parameters | Predicted: Fig 1 floors (Gap 1) | Predicted: Figs 3-5 amounts and shapes (Gap 2) | V1-only |
| --- | --- | --- | --- | --- | --- |
| A1a | Layer 6 to 4 balance as printed (linear m, eq 19): layer 4 y against layer 6 x, interior against lattice edge, read from the printed model's runs (a measurement, not a variant) | none | diagnostic: reports the ratio of y at the lattice ends to y in the interior; no decision depends on it | diagnostic, no prediction | at V1 |
| A1b | Grossberg & Williamson's quadratic m drive (eq 25) | none | raises them (excitation dominates at low x) | raises amounts | at V1 |
| A2 | Reflecting lattice boundary: kernel sums mirror at the edge, so no off-surround is truncated (plain padding was tried and kept the runaway) | none | lowers them | lowers past-end values | at V1 |
| A3 | W+ and W- symmetrized under reflection; kernels read as correlation instead of convolution | none | removes the Fig 1 mirror asymmetry | no direction stated; scored on amount | yes |
| A4 | Readout: time on all nine stimuli (fitted); orientation plane, cell set and pooling (max against mean), each a discrete reading | one (time) | none | raises the Fig 3e bars, closing the near-constant deficit (the model is about 0.095 low on all three) | yes |
| A5 | Eq 21's interneuron sum over r dropped (RDR-095 summed over orientations on the text's reading, class T) | none | lowers them | lowers layer 2/3 amounts: dropping the cross-orientation T- terms raises s, and s inhibits z through eq 20 (inferred, not run) | yes |
| A6 | The other class I readings, each alone: eq 3's index correction, eq 7's indexing, a kernel entry of 0 as outside the support, the kernel r to k assignment, the Gaussian normalisation, and FIG1_PAD (the 4-cell crop pad of the Fig 1 stimulus; the alternative reading is pad 8, a 42-cell lattice, compared on the same 34 plotted cells) | none | no direction stated; scored on amount | no direction stated; scored on amount | yes |
| A7W | W+ and W- scale (R1, read from the colour bars) | one | none stated | W+ scale up raises amounts | yes |
| A7H | H scale (scale of the R2 kernels) | one | none stated | none stated | yes |
| A7V | H_V2 scale (scale of the R2 kernels) | one | down lowers them (x0.8 stopped the runaway) | none stated | no |
| B1 | V2's T+ scale; T+ computed from H_V2 by Grossberg & Williamson's outstar account only if Phase 2 reads a formula from that paper | one | T+ up lowers them (0.8 and above stopped the runaway; at 1.0 Fig 1 amounts are about 0.13 high) | none stated | no |
| B2 | ψ in eq 20 (the shunt offset; the tail beside each bar) | one | ψ up lowers them | ψ up lowers the tail beside each bar | yes |
| C | Readout [z - Γ]+ in place of [z]+, at the printed Γ = 0.2 | none | lowers them | lowers all values; run only in pairs | yes |
| D1 | V21 = 1.5, Grossberg & Raizada (2000)'s value, in place of 1 (`096-research-13`) | none | raises them (V21 carries V2's completion into V1; inferred, not run) | raises amounts | no |
| D2 | V12^4 = 2, Grossberg & Raizada (2000)'s value, in place of 5 | none | lowers them (a weaker drive into V2 layer 4 leaves less completion to feed back; inferred, not run; the post-hoc V12^4 2.5 kept the runaway, Gap 1) | lowers amounts | no |
| D3 | λ = 2.5 in eq 20, Grossberg & Raizada (2000)'s value, in place of 1.5 | none | raises them (inferred, not run) | raises amounts | yes |
| D4 | D1, D2 and D3 together, Grossberg & Raizada (2000)'s three values | none | no direction stated; scored on amount | no direction stated; scored on amount | no |
| S | Sources: the authors' code, if it exists; Grossberg & Raizada (2000) for printed differences (read; they are D1 to D4) | n/a | n/a | n/a | n/a |

Gap measures, each read against the printed model at the CENTRE reading from rest: the Fig 1 floor measure is the
model's mean [z]+ over Fig 1b's floor-class samples (eight, both curves, in `gates/fig1b.txt`); the Gap 2 measure is,
per figure (3e, 4c, 5c), the mean signed error, model minus paper, on its value samples. The printed model's Gap 2
measures are negative on all three figures (model low: about -0.096, -0.056 and -0.105 at
CENTRE). A move counts when the measure changes by more than 0.01 with
the sign the candidate predicts. Predicted to raise model values on Gap 2: A1b, A4 (Fig 3e), A7W, D1, D3; to lower them: A2
(past-end cells of Figs 4c and 5c), A5, B2, C, D2. Lowering is predicted to help the floors and the Fig 4c tail sample by sample
and to worsen the three Gap 2 means; such a candidate is still run and scored alone, and is expected to help only in a
pair. Pairs are in scope when each member alone moves at
least one measure with its predicted sign on the calibration set; a candidate with no stated direction (A3, A6, A7H)
enters a pair only if it alone moves a measure by more than 0.01, either sign. A1a is a measurement and never enters a
pair; D4 already combines three readings and never enters a pair; it is one printed reading, not a search over
combinations, so the limit on larger combinations below does not apply to it. C enters only in a pair whose other member leaves calibration amounts high, that is, a Gap 2 measure above
+0.01 on some calibration figure. A pair is fitted on a joint grid of its members' grids (Phase 1b) and counts its free
parameters together, at most two. At most ten pairs are run; if more are admitted, the ten with the largest
score are run, where a pair's score is the sum over its two members of the member's largest move on any measure,
divided by the printed model's absolute value of that measure, and the rest are listed in the ledger, and running more needs the owner's go. Larger
combinations are out of scope; if only a larger combination could work, the result is reported as inconclusive, not
negative.

Correction (2026-12-12): the Fig 1 floor measure above is written as the model's mean [z]+. The ledger's section on Fig 1 low ([Background z on Fig 1 low: timing and variants (2026-12-12)](../laminart/rdr-096/ledger.md#background-z-on-fig-1-low-timing-and-variants-2026-12-12), commit a8293b6) records that the Fig 1b caption ties non-zero activity to above-threshold groupings, so the plotted quantity may be F(z, Gamma) rather than [z]+. The ledger states this as a possibility and does not settle it.

### Pass rule (decided before any candidate is scored)

Figures are scored one at a time and never pooled. A figure passes when every shape criterion for it passes and its
amount criterion passes. The calibration set (every figure RDR-095 read: 1b, 1c, 3e, 4c, 5c) passes when every figure
in it passes, an underpowered figure being scored without its value samples, and cannot pass when fewer than two
figures keep their value samples (power control, below).

Shape criteria, restated from RDR-095's pre-declared gate criteria (`dyad_rdr/095-research-3`: sign and ordering
before any amount) and made operational. Regions of Figs 4 and 5 are taken from the stimulus rasters, not from any
curve: the line is the span of columns from the first to the last column with input in rows 5 and 6 (cells 6 to 43 of Fig 4
and 6 to 41 of Fig 5, 1-based); the first and last thirds are the first and last 13 cells of the 38-cell Fig 4 span; segment cells are the columns with
input and gap cells the columns without input inside the span; past-end cells are the columns beyond the span (cells
42 to 51 of Fig 5, 1-based; the digitized files are 1-based and the rasters 0-based).
- G1 (Fig 1b): with flankers above without, at cells 17 and 18.
- G2 (Fig 1c, calibration only): with flankers below without, at cells 17 and 18.
- G3 (Fig 3e): iso below cross below alone.
- G4 (Fig 4c, "attention enhancement decays along the line"): (a) the mean over the first third exceeds the mean over
  the last third; (b) attention on minus off, averaged over the first third, is above 0 and above its average over the
  last third.
- G5 (Fig 5c, "above-threshold activity fills the gaps"): (a) the mean over gap cells exceeds the mean over past-end
  cells; (b) the first segment's mean exceeds the mean of the other segments; (c) attention on minus off over the
  first segment is above 0.
Phase 1 Step 0 checks every criterion that reads only the paper's curve against the digitized curve. A criterion the
paper's own curve fails is dropped and reported before any candidate is scored. Criteria (b) of G4 and (c) of G5
need an attention-off curve, which the paper does not print; they are scored on the model only.

Amount criterion:
- Tolerance per sample: the digitized value lies inside the candidate's kernel envelope (minimum to maximum over the
  four kernel readings, FP64 runs) widened by the figure's digitizing sigma. The sigma comes from the figure's
  provenance record (the axis-map residual for a vector-path figure; half a pixel in data units for a raster figure),
  not a fixed 1e-4.
- Sample classes: value samples are compared; a below-axis or floor sample passes when the candidate's envelope reaches
  down to within the tolerance of 0; clipped-end samples are not compared.
- A sample whose envelope is wider than 0.05 is uninformative. On the calibration set every value and floor sample is
  compared and the
  uninformative fraction is reported per figure: at RDR-095's readings it is 8 of 30 on Fig 1b and 14 of 49 on Fig 5c
  (`096-research-7`), so a cap there would fail the printed model's own figures before any candidate runs. On a
  held-out figure, uninformative samples are not compared, and a figure with more than 20% of its samples
  uninformative is capped. Whether a held-out figure is capped is decided once, in Phase 4 after digitizing, from its
  digitized samples under the printed model's four-reading envelope, and holds for every candidate.
- A figure passes on amount when at least 80% of its compared samples pass. 80% is a choice made here and is not
  changed after scoring; the fraction is reported for every candidate and figure.
- Null control: the scorer measures RDR-095's printed model at Step 0 and records each figure's pass fraction; the test
  asserts each is below 80%. The round-1 estimates (about 1 to 3 of 100, `096-research-6` and `-7`) depend on the parse
  and are not the asserted number.
- Positive control (plumbing): the scorer, given a known variant's own output as the "paper" (V2 T+ 1.0, with its
  four-reading envelope), passes it on amount; given the printed model's output against that variant, it reports a
  miss (below 80%) on Fig 1b, whose amounts T+ 1.0 moves by about 0.13.
- Power control: eight kernel draws (seeds 1 to 8), each digitized kernel entry drawn uniformly between its FLOOR and
  CEILING readings, give circuits that differ from the printed model only in kernel digitizing. A zero entry reads 0 in
  both, so it stays 0; reading a zero as half a bin is the ZERO_AT_HALF reading, already in the envelope and tested as
  A6 (`096-research-11`). Each draw is run from rest on the 11 stimuli at Step 0, under the variants' convergence rule;
  a draw that does not converge or diverges on any stimulus counts as not passing on every figure, and is reported. and its output at the digitized figure's sample positions
  is taken as the "paper". It is scored against the printed model's four-reading envelope, widened by the figure's
  digitizing sigma, on the figure's value samples (floor samples are not used: the floor rule does not read the paper's
  value). A figure's power is the number of draws that pass at 80%. Leaving one of the four readings out is not used:
  each sample has exactly two readings outside the other three's range, so the four fractions sum to about 2 and one is
  always at or below 50%, whatever the circuit does (`096-research-10`). A calibration figure with fewer than 6 of 8
  draws passing is underpowered: it is reported, and its value samples are not compared (their results are labelled
  "envelope too narrow"). Its shape criteria stay in the calibration conjunction, because they are sign and ordering
  tests that the envelope's width does not decide; its amount criterion is scored on its floor and below-axis samples
  alone, at the same 80%, because the floor rule does not read the paper's value; a figure with neither has no amount
  criterion (`096-research-12`). If fewer than two calibration figures keep their value samples, the calibration set
  cannot gate: no candidate can pass calibration, the candidate search stops at Step 0 (Phases 1 and 1b and the pairs
  do not run), and the RDR closes "inconclusive: envelope too narrow", not negative for the candidates. If Fig 1b is underpowered, the RDR says
  so; its floor samples still gate, because the floors are the problem this RDR is about.

Fitting: a free parameter is fitted on the calibration set only, at the CENTRE kernel reading, by grid search over the
grid named for it in Phase 1b, over the grid points that converged (non-converged and diverged points are reported and excluded),
minimizing the mean over calibration figures of each figure's mean squared error on
its value samples. It is fitted once; the other three readings are then run with it fixed, to give the envelope. The
count of fitted parameters is reported with every result.

Bistability: every variant runs from rest and from the printed model's converged state on the same stimulus (for a
held-out stimulus or the FIG1_PAD reading, the printed model is run on that stimulus first). If the two converged
readouts differ by more than 0.01 at any compared sample, the variant is reported bistable and cannot pass.
Convergence: a run converges when max |dx/dt| is at most 1e-7, with a cap of t = 10000 (`LaminartGateRuns`). A run not
converged at the cap is rerun once to t = 40000; if still not converged it is reported "not converged", a separate
outcome from bistable, and cannot pass. A run that produces NaN or grows without bound is reported "diverged".
A4's fitted readout time reads both starts at the same t and is exempt from the converged comparison. Every variant also
repeats the stiffness check (the largest decay rate times dt at most 0.5 at dt 0.1; dt is halved if it fails).

Held out:
- A qualifying figure is a model simulation figure whose source states its parameters, or states that they are those of
  Raizada & Grossberg (2001), and whose model's equations are those of the FP64 copy up to those parameters. A model
  with different equations (Grossberg & Raizada 2000's does: Key Discoveries) qualifies only if Phase 2
  lists every difference and builds the figure's model as a named variant of the FP64 copy, test first; otherwise it does not qualify.
  The FP64 copy is run at the figure's stated parameters with the candidate's change and fitted value applied
  unchanged. A figure whose parameters are not stated does not qualify and is not scored.
- Grossberg & Raizada (2000) Fig 7 is built in Phase 2 as the named variant G2000: the FP64 copy with f replaced by the
  identity in eqs 17 to 19 and 23, V21 1.5, V12^4 2, λ 2.5, δz 0.125, and no attention terms. Its kernels are the 2001
  kernels RDR-095 digitized, and Fig 7 qualifies only if Phase 2 finds the 2000 kernel images (its Figs 10 and 11) the
  same as the 2001 ones. G2000 with no candidate is Fig 7's printed model (Baseline); a candidate's change and fitted
  value are applied to G2000 unchanged. A figure whose source is Grossberg & Raizada (2000) cannot count for D1 to D4:
  its model already holds their values, so D is a no-op on it.
- Baseline: the printed model is run on every held-out stimulus in Phase 3, with the figure's stated parameters and
  no paper data. In Phase 4, after the figure is digitized and sealed and before any candidate is scored, the printed
  model is scored on it. A held-out figure the printed model passes cannot separate a candidate from the printed
  model; it is reported and does not count on the ladder. This is not a scoring of any candidate.
- Power: the power control's eight kernel draws (the same seeds and rules) are run on every held-out stimulus in Phase
  3, with no paper data. In Phase 4, after sealing and before any candidate is scored, each held-out figure's power is
  computed as for a calibration figure. An underpowered held-out figure's value samples are not compared; its shape
  criteria and floor and below-axis samples still are, so a failure there is still a failure.
- Shape criteria for each held-out figure are written in Phase 2, from the figure's caption and text, before any run
  on its stimulus, and are fixed at Phase 3. In Phase 4, before any scoring, each is checked against the digitized
  paper curve; a criterion the paper's own curve fails is dropped and recorded in the ledger, as at Step 0.
- A figure can test a candidate only if its model has the part the candidate changes. The candidate table's last column
  says which candidates a V1-only figure can test: A1b and A2 at V1 only, A3, A4, A5, A6, A7W, A7H, B2, C and D3. It
  never tests B1, A7V, D1, D2, D4, or A1 and A2 at V2.
- Independent figures have different stimulus geometry and come from different experiments. Reprints of one simulation
  count once (a 2003 reprint of a 2000 figure counts with that figure). Fig 7 is the same experiment as calibration
  Fig 1, so it is never one of the two independent clean figures "found" needs: a pass on it counts toward
  "consistent", and a failure on it is a miss.
- Time-course figures: one model time unit is the figure's printed time unit (inferred, not read; no mapping was found in
  the 2001 paper). If the figure prints no time unit, only the orderings of onset and peak are scored, with no amounts,
  and the figure can count only toward "consistent".
- Outcome ladder. A counting figure is a qualifying held-out figure that can test the candidate and that the printed
  model fails; a clean figure is a counting figure that is not capped, ordering-only or underpowered. Two or more independent
  clean figures passed and no counting figure failed: found. Otherwise at least one counting figure passed and none
  failed: consistent. No counting figure: calibration fit only. Any counting figure failed: miss. For A1 and A2, a V1-only
  figure tests only their V1 half, and a result on it says nothing about the V2 floors.
- If more than one candidate is found, all are reported as found and not distinguished; no kit change is made until a
  further figure separates them, or they are the same change in kit terms.

Every candidate and pair run is in the tries ledger with its result, starting with RDR-095's post-hoc variants.

### Technical Design

Each candidate is a named variant of the FP64 copy, test first, with a test that it changes only what it names. A
candidate that passes on the FP64 copy is then built in the kit; a kit change goes through the K-record process.
Held-out figures get RDR-095's treatment: geometry checked on the page image, stimuli built test first, values
digitized with a provenance record, files sealed by hash before any run reads them.

### Decision Rationale

The FP64 diagnostics separate several candidates at once without a new source; sources and digitizing cost days. Deciding
the pass rule first, from the kernel spread already measured, is what stops a near miss being called a match.

## Alternatives Considered

### Alternative 1: Adopt V2 T+ = 1.0 and rerun RDR-095's gates

Pros: one run. Cons: fitted on spent figures; Fig 1 amounts are then about 0.13 high; does nothing for Gap 2.
Rejected.

### Alternative 2: A modulatory gate on layer 4 (RDR-095 Gap 5 as first framed)

Pros: would stop V2 creating V1 activity without bottom-up input. Cons: the paper makes the path modulatory by
balance, not by a gate (Key Discoveries), so a gate is a different model; it needs a kit change shared with RDR-094.
Rejected unless A1 shows the balance cannot hold at any reading the paper supports.

### Briefly Rejected

- Tuning until the figures match: replication engineering, and the calibration set is the only data.

## Trade-offs

### Consequences

LAMINART stays at RDR-095's reading in the kit until a candidate is found by the pass rule.

### Risks and Mitigations

- Fewer than two qualifying held-out figures exist for a candidate. Then the outcome ladder applies: one figure gives
  "consistent", none gives "calibration fit only", and the RDR closes without a "found" claim for that candidate. If
  only V1-only figures exist, no V2 candidate (B1, A7V, D1, D2, D4, A1 and A2 at V2) can be found. Fig 7 is the one V2
  figure found so far, and alone it gives at most "consistent".
- Every qualifying held-out figure is capped (more than 20% uninformative samples), or ordering-only, or passed by the
  printed model. Then no candidate can be found: capped and ordering-only figures give "consistent" at best, and
  figures the printed model passes give "calibration fit only". Ordering-only status is known in Phase 2; capped and
  printed-passed status in Phase 4, before any candidate is scored.
- The power control shows the envelope too narrow on a figure. Then a negative result on that figure's value samples is
  reported as "envelope too narrow", not as evidence against the candidate; its shape criteria and floor samples still
  count.
- No source or diagnostic settles it. Then the result is negative for the candidates tried, recorded as RDR-092's was,
  unless the power control stopped the search at Step 0, when it is inconclusive.

### Failure Modes

A candidate passes calibration and misses held out: recorded as a miss, not retuned. A variant near the bifurcation
converges to different states from different starts: caught by the bistability rule. A variant changes the stiffness
bound: caught by the per-variant stiffness check. A variant near the bifurcation slows down and does not converge by
the cap: reported "not converged", not bistable.

## Implementation Plan

### Prerequisites

RDR-095's Phase 3 result recorded (done, lamina 0ff24c0 and b076ba5); RDR-095 closed.

### Minimum Viable Validation

Candidates A1b to A6 and D1 to D4 run on the FP64 copy, each scored on the calibration set by the pass rule, with A1a measured.

### Phase 1: Diagnostics (FP64 copy)

Step 0, before any candidate is scored: check the shape criteria against the digitized paper curves and drop any the
paper fails; open the tries ledger (`docs/laminart/rdr-096/ledger.md`) with RDR-095's post-hoc variants as recorded in
`dyad_rdr/095-gate-results` (their exact settings were not all recorded, so the ledger lists them and does not claim
to reproduce them); build the scorer for the pass rule test first, with its null, positive and power controls, and record the
printed model's per-figure fractions. Build the kernel-draw reading test first: deterministic per seed, every entry
between its FLOOR and CEILING readings, zero entries 0. Add V2's T+ scale to `LaminartEquations` as a parameter (today the constant
`T_PLUS_V2_SCALE`, 0.625), test first, with a test that 0.625 reproduces the printed model exactly; the positive
control runs it at 1.0 (4 readings x 11 stimuli x 2 starts, 88 runs). The printed model's own runs from rest (44,
plus 16 for the FIG1_PAD reading's Fig 1 stimuli) give the second starts, and write layer 6 x
and layer 4 y per cell for A1a (the gate runs today write the readout, t and the stiffness values only). The power
control's eight kernel draws run on the 11 stimuli (88 runs). If fewer than two calibration figures keep their value samples after the power
control, the candidate search stops here (pass rule, power control); Phase 2's source steps still run.

Then measure A1a on the printed model's runs, and run A1b to A6 and D1 to D4 as named variants of `LaminartEquations`, test first,
each with a test that it changes only what it names. A4's three discrete readings and A6's six readings are separate
variants. Each variant runs at the four kernel readings, on all nine stimuli plus Figs 4 and 5 with attention off,
from two starts: 17 variants x 4 readings x 11 stimuli x 2 starts, 1,496 FP64 runs. The first variant measures the per-run time before the rest are queued.
Runs are batched per variant in one JVM and go through `lab-remote -c lab-m`. Outputs are committed under
`docs/laminart/rdr-096/`, so every number is reproducible; the same holds for Phases 1b and 3.

### Phase 1b: Fitted candidates and pairs

Fit on the calibration set, whatever Phase 1 showed: A4's readout time (t from 100 to 10000 in steps of 100, read
from one trajectory per stimulus, under the discrete A4 reading with the lowest mean of the calibration figures' mean squared errors in Phase 1, or the printed readout if
none improved), A7W, A7H and A7V (each scale from 0.5 to 1.5 in steps of 0.05), B1 (T+ from 0.5 to 1.5 in steps of
0.025, which contains the printed 0.625) and B2 (ψ from 0 to 1 in steps of 0.05). B1's computed T+ is not run here; see
Phase 2. Each fit is 11
runs per grid point at CENTRE from rest (126 grid points, about 1,400 runs; A4 needs 11), then 77 runs at its fitted
value for the other three readings and the second start (about 460 for six fitted candidates).

Then the pairs the Approach admits (at most ten), and C in its pairs. A pair's joint grid is searched coarse to fine:
coarse steps of 0.1 for a scale, T+ or ψ, and 1000 for A4's time; then each member's own step within one coarse step of
the best coarse point. A pair of two fitted members is about 1,600 runs, about 1,800 with B1; a pair with a discrete member is the
other member's grid. The admitted pairs, their run count and the estimated lab time are reported before they are
queued; if the estimate exceeds 24 hours of lab-m time, the pairs run only on the owner's go.

Decision after Phase 1b: if no candidate or pair passes the calibration set, the candidate search stops and Phases 3
to 5 do not run. Phase 2's source steps (S) and its reading of Grossberg & Williamson still run, with the owner's approval for the message, to
look for candidates not on this list; a new candidate enters Phase 1 first. With no new candidate, the RDR closes
negative for the candidates tried. After the Step 0 power-control stop no candidate can be scored on this calibration
set, so a new one is not run and the RDR closes "inconclusive: envelope too narrow".

### Phase 2: Sources and held-out stimuli

Fix catalog 1.12.304's metadata; check 1.12.344's version against its DOI. Grossberg & Raizada (2000) was
acquired on the owner's request (T3 1.12.422) and read for D1 to D4; build G2000 for its Fig 7 (Held out). Ask the owner whether to contact the authors for code, a message outside the
team. For each candidate figure, record whether it qualifies (stated parameters), which candidates it can test, and
which figures it is independent of; check geometry on the page image. For each candidate figure, record whether its
model's equations are the FP64 copy's, and list any differences (Held out). For each qualifying figure, build its
stimulus from the page geometry, test first, take its regions from that stimulus raster, and write its shape criteria
from the caption and text. A figure whose model has different equations is built here as a named variant of the FP64
copy, test first, or it does not qualify. Read Grossberg & Williamson's T+ derivation (T3 catalog 1.12.304); if it
gives a formula for T+ from H_V2, run the computed T+ as a discrete variant under the Phase 1 protocol on the
calibration set, and redo the decision after Phase 1b with it included. Nothing is digitized in this phase.

### Phase 3: Pre-registration

Run the printed model on every held-out stimulus (four readings, from rest, at the figure's stated parameters), and the
power control's eight kernel draws on the same stimuli (8 runs per stimulus), and store the runs; nothing is scored, because no paper values exist yet. Then run each candidate or pair that passed calibration on the held-out stimuli (FP64 copy, its fitted
parameters, the figure's stated parameters, the four kernel readings, two starts). Write T2 `dyad_rdr/096-preregistration` before any held-out figure is digitized: each
candidate, its fitted parameters, the qualifying figures that can test it, and its predicted shape and ordering on
each, read from those runs, and the held-out shape criteria written in Phase 2, now fixed. A substantive-critic
review of the record, and the record's T2 timestamp before the seal commit of every held-out file, precede Phase 4.

### Phase 4: Held-out test

Digitize each qualifying figure with a provenance record and seal it by hash. Then, before any candidate: check each
held-out shape criterion against the digitized curve (Held out), decide each figure's capped status, compute each figure's power
from the Phase 3 draw runs, and score the printed model from its Phase 3 runs to mark the figures it passes. Then score each pre-registered candidate
once, on the FP64 copy, from the Phase 3 runs; that scoring is the verdict. If a found candidate needs no kit change
(a parameter value only), the kit is run on it here as a fidelity check against the FP64 copy, not as a second
scoring.

### Phase 5: Kit change (only for a found candidate)

If the found candidate needs a kit change, write its K-record, get RDR-094's view, build it test first, and rerun
the cARTWORD, LIST PARSE and KG14 bit-identity tests. Then run the kit on the candidate as the fidelity check against
the FP64 copy.

### Day 2 Operations

None.

### New Dependencies

None.

## Test Plan

Each variant: a test that it changes only what it names (the other mutations' outputs unchanged), and a solver test
for any equation change that drives the production class against the FP64 copy. The scorer: a test per sample class
and per shape criterion, the null control (each of the printed model's per-figure fractions below 80%), the positive control (a known
variant scored against its own output passes; the printed model against it misses) and the power control (eight kernel
draws, each scored against the printed model's envelope; the passing-draw count per figure recorded; a non-converged
or diverged draw counts as not passing; an underpowered figure keeps its shape criteria and floor samples and drops
its value samples, on calibration and held-out figures; a set with fewer than two figures keeping their value samples
cannot pass), and the kernel-draw
reading (deterministic per seed, entries between FLOOR and CEILING, zero entries 0). The T+ scale parameter at 0.625 reproduces the
printed model exactly. Each variant: the two-start bistability check, the convergence outcomes (converged, not
converged at the cap, diverged) and the stiffness check. Held-out files: seal hashes asserted
before parsing, as in `LaminartGateScore`.

## Validation

### Testing Strategy

Diagnostics on the FP64 copy, calibration scored by the pass rule, held out scored once on the FP64 copy.

### Performance Expectations

About 240 FP64 runs at Step 0, 1,496 in Phase 1 and about 1,900 for the single-parameter fits of Phase 1b, about
3,600 in all; the admitted pairs (at most ten, about 1,600 to 1,800 runs each) are counted and estimated before they run.
The per-run time is measured on the first variant before the rest are queued, and the runs go through lab-remote.

## Finalization Gate

### Contradiction Check

RDR-095's text and this RDR agree on the measurements: both cite `dyad_rdr/095-gate-results`, the attention probe and
the runaway test, and the numbers here are copied from those files. The one tension is the calibration set: Figs 4c
and 5c were RDR-095's held-out figures and are calibration here, because they have been read. The pass rule says so,
and nothing here treats them as held out. Numbers differ in one place: RDR-095 gives the Fig 5c past-end
values as 0.16 to 0.21, with no cell range (cells 46 to 51 read 0.161 to 0.206); this RDR reads all past-end cells,
42 to 51, 0.09 to 0.21, from the same file.

### Assumption Verification

Fourteen research records (`dyad_rdr/096-research-1` to `-14`); records 6 to 14 are pre-edit captures from files,
code and the papers. Two are verified by spike (the runaway mechanism; RDR-095's measured misses, spreads, mirror asymmetry and
attention result). One is documented from the papers (the layer 6 to 4 balance). Two are assumed: that the Grossberg &
Williamson m drive and T+ derivation matter here (research 3; Phase 1 candidate A1b tests the m drive, and Phase 2's computed T+, if a formula exists, the T+
derivation), and
that qualifying held-out figures exist (research 5; Phase 2 decides it, with the Risks branch if not). Both were
acknowledged by the owner. Research 5 states the narrower form (figures made with the 2001 parameters); this RDR's
qualifying rule also admits figures whose source states other parameters with the same equations, which accept
covers. The shape criteria restate RDR-095's pre-declared gate criteria, which `095-research-3` says needs the owner;
accepting this RDR is that approval.

### Scope Verification

In scope: the FP64 diagnostics A1 to A6 and D1 to D4, the fitted candidates (A4's time, A7W, A7H, A7V, B1, B2), pairs, and C in
pairs; the sources and held-out figures; one
pre-registered held-out test; a kit change only for a found candidate. Out of scope: larger combinations (reported as
inconclusive) and G2 as a held-out gate (Fig 1c is calibration). RDR-095's recorded result is not rewritten: a
convention error found here (A3, A6) is recorded as an erratum appended to RDR-095's post-mortem and a bead against its
kit claim, and any edit to RDR-095's text needs the owner's approval.

### Cross-Cutting Concerns

A found candidate that needs a kit change goes through the K-record process with RDR-094's view and reruns the
cARTWORD, LIST PARSE and KG14 bit-identity tests (Phase 5). Phase 1 outputs are committed under
`docs/laminart/rdr-096/` so every number is reproducible. A message to the authors needs the RDR owner's approval.

### Proportionality

Phase 1 and 1b are about 3,600 FP64 runs plus at most ten admitted pairs, on lab-remote, and end in a stated decision: with
no candidate passing calibration the candidate search stops there, and only Phase 2's source steps run, to look for
new candidates; if fewer than two calibration figures keep their value samples after the power control, the search stops at Step 0, after
about 240 runs. Phases 3 to 5 run only for candidates that pass. Later vision work is planned on
LAMINART on the kit, which needs the figures reproduced; no RDR yet names that dependent.

## References

- Raizada, R. D. S., & Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2.
  Visual Cognition, 8, 431-466.
- Grossberg, S., & Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in
  the laminar circuits of primary visual cortex. Vision Research, 40, 1413-1432. (T3 catalog 1.12.422.)
- Raizada, R. D. S., & Grossberg, S. (2003). Towards a theory of the laminar architecture of cerebral cortex:
  computational clues from the visual system. Cerebral Cortex, 13, 100-113. (T3 catalog 1.12.344.)
- Grossberg, S., & Williamson, J. R. (2001). A neural model of how horizontal and interlaminar connections of
  visual cortex develop into adult circuits that carry out perceptual grouping and learning. Cerebral Cortex, 11,
  37-58. (T3 catalog 1.12.304, under wrong metadata.)
- Grossberg, S. (2021). Conscious Mind, Resonant Brain. Oxford University Press.

## Revision History

- 2026-12-07: Draft, opened from RDR-095's Phase 3 result.
- 2026-12-07: Revised after the .11 critique: the layer 6 to 4 reading and RDR-095's own readings added as
  candidates; the amount misses made their own gap.
- 2026-12-07: Revised after its own critique (`ART/critique-c5ef6b9-ART-7l1h-2026-12-07`): held-out figures
  re-sourced, with a digitize-and-seal phase and a branch for their absence; a pass rule from the kernel spread, with
  shape criteria, fitted-parameter counts and two held-out figures; candidate 1 reframed as the layer 6 to 4 balance;
  m drive, mirror asymmetry and eq 21 readings added; candidates ordered, FP64 diagnostics first; the ψ tail merged
  into the candidates; Gap 2 restated from the files.
- 2026-12-07: Gate round 1 — BLOCKED (3 Critical, 8 Significant, 3 ship-blocker(s)); blob `d416d279f018`; critique `dyad_rdr/096-gate-critique-2026-12-07-r1`.
- 2026-12-07: Revised after gate round 1 (pre-edit capture `dyad_rdr/096-research-6`). Pass rule made decidable:
  shape criteria restated from RDR-095's pre-declared G1 to G5 criteria (`dyad_rdr/095-research-3`), with regions
  taken from the stimulus rasters; this drops this RDR's own earlier Fig 4c "peak within two cells and monotone decay"
  wording (the paper's curve fails it) and adds attention on-off measures; amount rule with sample classes, an
  uninformative-sample cap, an 80% per-figure quantifier, per-figure sigma and a null control; fit objective; two-start
  bistability and per-variant stiffness; qualifying, independent and testable held-out figures with an outcome ladder.
  Candidates: A2 becomes a reflecting boundary, A4 adds pooling, A7 (R1 and R2 readings) added, predicted directions
  stated, tries ledger seeded with RDR-095's post-hoc variants. Plan: Phase 1b for fitted candidates and pairs, a stop
  after it, pre-registration before digitizing, one verdict scoring on the FP64 copy, run count and lab-remote.
- 2026-12-07: Fix check on `961366f34446` failed (`dyad_rdr/096-fix-check-961366f34446`: Phase 3 pre-registered
  predictions on stimuli built only in Phase 4). Revised (pre-edit capture `dyad_rdr/096-research-7`): held-out
  stimuli built in Phase 2 and run in Phase 3 before digitizing; kit fidelity check after the kit change; the stop
  after Phase 1b still runs the source steps; FP32 term dropped from FP64 scoring; uninformative cap on held-out only;
  null control measured, positive control added; gap measures and pair rule defined; A4 time grid, T+ grid step 0.025;
  A5 direction corrected; A6 adds FIG1_PAD; A7 split into A7W, A7H, A7V and moved to Phase 1b; a V1-only column; Terms
  corrected against the code.
- 2026-12-07: Gate round 2 — PASSED (0 Critical, 8 Significant, 0 ship-blocker(s)); blob `ed9f88fd4101`; critique `dyad_rdr/096-gate-critique-2026-12-07-r2`.
- 2026-12-07: Post-gate fixes of the round-2 Significants S1 to S8, at the owner's choice (pre-edit capture
  `dyad_rdr/096-research-8`): printed-model baseline on held-out figures and a ladder over figures it fails; power
  control (leave-one-reading-out) and T+ scale built at Step 0; equation identity, held-out shape criteria and second
  start defined; capped and ordering-only figures count only toward "consistent"; gap measures signed model minus
  paper against the printed model, A4 raises, A2 lowers, A1a a measurement; pair ceiling of ten with per-member coarse
  steps and an owner go above 24 lab hours; convergence outcomes separate from bistable; B1's computed T+ conditional
  on a formula; run counts restated; Terms, regions and Problem Statement numbers corrected.
- 2026-12-07: Fix check on `aa68e7fbf107` failed (`dyad_rdr/096-fix-check-aa68e7fbf107`: the printed-model baseline
  needed digitized values in Phase 3). Revised (pre-edit capture `dyad_rdr/096-research-9`): printed model run in Phase
  3, scored in Phase 4 after sealing and before any candidate; capped status and held-out shape-criterion checks in
  Phase 4; ladder over counting and clean figures; power control compares every sample as a value and excludes an
  underpowered figure from the calibration conjunction; positive-control miss on Fig 1b; pair ranking defined, A2-first
  removed; computed T+ read and run in Phase 2; Phase 2 builds different-equation models; fits exclude non-converged
  points; A1a writes x and y; counts and wording corrected.
- 2026-12-07: Gate round 3 — BLOCKED (1 Critical, 1 Significant, 1 ship-blocker(s)); blob `1211fa9b4c27`; critique `dyad_rdr/096-gate-critique-2026-12-07-r3`.
- 2026-12-07: Round 3 ship-blocker fixed (pre-edit capture `dyad_rdr/096-research-10`): the power control uses eight
  seeded within-bin kernel draws scored on value samples in place of leaving one reading out, which fails every figure
  by arithmetic; a calibration set with fewer than two figures left cannot pass, and the Phase 1b stop is then taken.
- 2026-12-07: Fix-check defects of `d1efbc4fee92` fixed before round 4 (pre-edit capture `dyad_rdr/096-research-11`):
  kernel draws between each entry's FLOOR and CEILING readings, zero entries 0, seeds 1 to 8, generator built at Step 0;
  a non-converged or diverged draw counts as not passing; the power-control stop is taken at Step 0 and closes
  inconclusive, not negative.
- 2026-12-07: Gate round 4 — PASSED (0 Critical, 2 Significant, 0 ship-blocker(s)); blob `a2bbd14e24fc`; critique `dyad_rdr/096-gate-critique-2026-12-07-r4`.
- 2026-12-07: Round 4 residuals fixed before accept (pre-edit capture `dyad_rdr/096-research-12`): an underpowered figure
  loses only its value samples, keeping its shape criteria and floor samples; the kernel draws also run on held-out
  stimuli in Phase 3, and held-out power is computed in Phase 4 before any candidate; an underpowered held-out figure
  is not clean.
- 2026-12-07: Accept dispositions for the round-4 residuals (`dyad_rdr/096-gate-latest`): all three by sha 7b964d8, fix check `dyad_rdr/096-fix-check-0345c745a85b`.
- 2026-12-07: Candidates D1 to D4 added on the owner's go (pre-edit capture `dyad_rdr/096-research-13`): Grossberg &
  Raizada (2000)'s V21, V12^4 and λ, each alone and together, as discrete Phase 1 variants; Phase 1 runs 1,496.
- 2026-12-07: Fix check `dyad_rdr/096-fix-check-82dca58c4fbf` items fixed on the owner's choice of option 1 (pre-edit
  capture `dyad_rdr/096-research-14`): Gap 3 corrected; Grossberg & Raizada (2000) Fig 7 qualifies as named variant
  G2000, not independent of Fig 1; a 2000-paper figure cannot count for D1 to D4; V1-only lists, Risks, Scope, the
  acquire steps, δz, λ and the sources row id swept.
- 2026-12-07: A6's FIG1_PAD reading declared before any run, on the owner's go: pad 8 (a 42-cell lattice, the only
  alternative the plotted 34 cells allow is a lattice wider than the plot), compared on the 34 plotted cells through
  `LaminartReadout.fig1Index`. Ledger entry 7.
- 2026-12-07: Closed after Step 0 (ART-7l1h.3): the power control stopped the search (fewer than two figures keep
  value samples), so Phases 1 to 5 did not run. The printed model is multistable on all 11 calibration stimuli
  (ledger, Step 0 section), and the power draws show attractor selection behind the narrow envelopes of 1b,
  4c and 5c; 1c and 3e are plain narrow envelopes. Erratum: the mechanism statements in Context and Research Findings were drawn from single from-rest
  runs and describe one attractor among several. Successor question: ART-7l1h.16. Post-mortem
  `post-mortem/096-laminart-v2-bifurcation-and-the-unprinted-difference.md`.
- 2026-12-12: correction note on the Fig 1 floor measure ([z]+ or F(z, Gamma)), linked to the ledger section (lamina-uii); no original text changed.
