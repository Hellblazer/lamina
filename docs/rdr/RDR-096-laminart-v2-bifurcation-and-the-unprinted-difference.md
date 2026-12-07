---
title: "LAMINART's figures at the printed parameters: finding the printed or unprinted difference"
id: RDR-096
type: Architecture
status: draft
priority: medium
author: Hal Hildebrand
reviewed-by:
created: 2026-12-07
accepted_date:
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
is weaker than alone) and miss every amount by 0.03 to 0.10. The held-out Figs 4c and 5c miss at all 93 compared
samples. RDR-095 ran four readings of the digitized kernels (CENTRE, the bin's centre; FLOOR and CEILING, its edges;
ZERO_AT_HALF, a zero entry read as half a bin): no verdict changes between them (T2 `dyad_rdr/095-gate-results`,
files in `docs/laminart/gates-results/`).

A diagnosis after scoring, on Fig 1 low contrast, explains the background floors of Fig 1b. V1 alone holds the
background at exactly 0. With V2, V2's layer 2/3 completes outward along the bar axis to the lattice ends and drives
V1 through the V2-to-V1 term (V21, eqs 14 and 15) into layer 4 (eq 18), lifting V1's background to about 0.2.
Without V21, V2 still completes and V1 stays exactly 0 (`LaminartV2RunawayTest`, lamina a2f968e). Of the V2 T+ scales
tried (printed 0.625, then 0.7, 0.8, 0.9, 1.0), the converged state changes between 0.7 and 0.8; at 0.7 it runs away
in the flankers case only. These sweeps were run on the FP64 copy during diagnosis and their outputs are recorded
only in T2; they are not reproducible from the repo.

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
recorded (`dyad_rdr/095-gate-results`; T3 `debug-finding-laminart-v2-runaway-background-z`). None was run on all nine
stimuli or scored by a rule.

#### Gap 2: The amount and shape misses on Figs 3, 4 and 5 are unexplained

Fig 3e: all three bars are low at every kernel reading, by 0.077 to 0.124. Fig 4c: inside the line the model is flat at
about 0.15 to 0.16 over cells 14 to 36, where the paper decays from 0.27 to 0.12, and it is high over cells 37 to 44,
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
reprints its simulation figures from Grossberg & Raizada (2000), a V1-only model; those are time-courses, not
equilibrium cross-sections, and one (the Polat contrast crossover) is the same experiment as Fig 1. Raizada &
Grossberg (2001) Fig 2 (De Weerd) has a model curve RDR-095 judged not separable in the caption. Whether any figure
exists whose source states its parameters (the qualifying rule, Pass rule) is unknown.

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
`dyad_rdr/095-gate-results`.

Terms used here. The kit is lamina's laminar cortical library (role kernels for layers 6, 4 and 2/3). The FP64 copy is
a double-precision transcription of the equations, written apart from the kit, used to check it; it shares the kernel
assembly with the kit (Critical Assumptions). V1 and V2 are the two visual
areas; V21 is the V2 to V1 feedback weight. x, y, z, m, s are the paper's cell activities (layer 6, layer 4, layer 2/3,
layer 4 interneuron, layer 2/3 interneuron); T+ weights the inhibition of layer 2/3 cells z by the interneurons s (eq
20), and T- the inhibition among interneurons (eq 21); ψ is the shunt offset in eq 20's (z + ψ) factor; Γ is the
threshold of the signal function F in eq 13, printed 0.2; W+ and W- are the layer 4 interneuron kernels acting on m;
H and H_V2 are the bipole kernels of layer 2/3 in V1 and V2. G1 to G5 name RDR-095's figure criteria for Figs 1b,
1c, 3e, 4c and 5c; G2 (Fig 1c) was an observation there, not a gate. A class I reading is a choice the paper's text leaves open, made by this project.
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
  TiCS paper); Raizada & Grossberg (2003) is 1.12.344. Grossberg & Raizada (2000) is not in T3.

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

Candidates, in the order they are run. Each names its free parameters ("none" means a discrete reading) and its
predicted direction. A7 and B1's directions come from the post-hoc runs in Gap 1; the others are written before they
are run. The column "V1-only" says whether a V1-only figure can test the candidate (see Held out).

| Id | Candidate | Free parameters | Predicted: Fig 1 floors (Gap 1) | Predicted: Figs 3-5 amounts and shapes (Gap 2) | V1-only |
| --- | --- | --- | --- | --- | --- |
| A1a | Layer 6 to 4 balance as printed (linear m, eq 19): y against x with C = 0, interior against lattice edge | none | diagnostic: shows whether the balance fails only at the edge | diagnostic, no prediction | at V1 |
| A1b | Grossberg & Williamson's quadratic m drive (eq 25) | none | raises them (excitation dominates at low x) | raises amounts | at V1 |
| A2 | Reflecting lattice boundary: kernel sums mirror at the edge, so no off-surround is truncated (plain padding was tried and kept the runaway) | none | lowers them | lowers past-end values | at V1 |
| A3 | W+ and W- symmetrized under reflection; kernels read as correlation instead of convolution | none | removes the Fig 1 mirror asymmetry | no direction stated; scored on amount | yes |
| A4 | Readout: time on all nine stimuli (fitted); orientation plane, cell set and pooling (max against mean), each a discrete reading | one (time) | none | lowers the near-constant Fig 3e offset (0.095 on all three bars) | yes |
| A5 | Eq 21's interneuron sum over r dropped (RDR-095 summed over orientations on the text's reading, class T) | none | lowers them | lowers layer 2/3 amounts: dropping the cross-orientation T- terms raises s, and s inhibits z through eq 20 (inferred, not run) | yes |
| A6 | The other class I readings, each alone: eq 3's index correction, eq 7's indexing, a kernel entry of 0 as outside the support, the kernel r to k assignment, the Gaussian normalisation, and FIG1_PAD (the 4-cell crop pad of the Fig 1 stimulus) | none | no direction stated; scored on amount | no direction stated; scored on amount | yes |
| A7W | W+ and W- scale (R1, read from the colour bars) | one | none stated | W+ scale up raises amounts | yes |
| A7H | H scale (R2) | one | none stated | none stated | yes |
| A7V | H_V2 scale (R2) | one | down lowers them (x0.8 stopped the runaway) | none stated | no |
| B1 | V2's T+ scale, or T+ computed from H_V2 by Grossberg & Williamson's outstar account | one, or none if computed | T+ up lowers them (0.8 and above stopped the runaway; at 1.0 Fig 1 amounts are about 0.13 high) | none stated | no |
| B2 | ψ in eq 20 (the shunt offset; the tail beside each bar) | one | ψ up lowers them | ψ up lowers the tail beside each bar | yes |
| C | Readout [z - Γ]+ in place of [z]+, at the printed Γ = 0.2 | none | lowers them | lowers all values; run only in pairs | yes |
| D | Sources: the authors' code, if it exists; Grossberg & Raizada (2000) for printed differences | n/a | n/a | n/a | n/a |

Gap measures: the Fig 1 floor measure is the model's mean [z]+ over Fig 1b's floor-class samples (eight, both curves, in
`gates/fig1b.txt`); the Gap 2 measure is,
per figure, the mean signed error on the value samples of Figs 3e, 4c and 5c. A move counts when it exceeds 0.01 in the
predicted direction. Predicted to raise the Gap 2 amounts: A1b, A7W; to lower them: A4 (Fig 3e), A5, B2, C. Pairs are
in scope when each member alone moves at least one gap measure in its predicted direction on the calibration set; a
candidate with no stated direction (A1a, A3, A6, A7H) enters a pair only if it alone moves a measure by more than 0.01,
in either direction. C enters only in a pair whose other member leaves calibration amounts high. A pair is fitted on a
joint grid of its members' grids and counts its free parameters together, at most two. Larger combinations are out of
scope; if only a larger combination could work, the result is reported as inconclusive, not negative.

### Pass rule (decided before any candidate is scored)

Figures are scored one at a time and never pooled. A figure passes when every shape criterion for it passes and its
amount criterion passes. The calibration set (every figure RDR-095 read: 1b, 1c, 3e, 4c, 5c) passes when every figure
in it passes.

Shape criteria, restated from RDR-095's pre-declared gate criteria (`dyad_rdr/095-research-3`: sign and ordering
before any amount) and made operational. Regions of Figs 4 and 5 are taken from the stimulus rasters, not from any
curve: line cells are the columns with input in rows 5 and 6; the first and last thirds are the first and last thirds of
those columns; segment and gap cells are the input and no-input columns inside the line; past-end cells are the
columns beyond the last input column.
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
- A sample whose envelope is wider than 0.05 is uninformative. On the calibration set every sample is compared and the
  uninformative fraction is reported per figure: at RDR-095's readings it is 8 of 30 on Fig 1b and 14 of 49 on Fig 5c
  (`096-research-7`), so a cap there would fail the printed model's own figures before any candidate runs. On a
  held-out figure, uninformative samples are not compared, and a figure with more than 20% of its samples
  uninformative cannot give "found"; it is reported.
- A figure passes on amount when at least 80% of its compared samples pass. 80% is a choice made here and is not
  changed after scoring; the fraction is reported for every candidate and figure.
- Null control: the scorer measures RDR-095's printed model at Step 0 and records each figure's pass fraction; the test
  asserts each is below 80%. The round-1 estimates (about 1 to 3 of 100, `096-research-6` and `-7`) depend on the parse
  and are not the asserted number.
- Positive control: the scorer, given a known variant's own output as the "paper" (V2 T+ 1.0, with its four-reading
  envelope), passes it on amount; given the printed model's output against that variant, it reports the miss.

Fitting: a free parameter is fitted on the calibration set only, at the CENTRE kernel reading, by grid search over the
grid named for it in Phase 1b, minimizing the mean over calibration figures of each figure's mean squared error on
its value samples. It is fitted once; the other three readings are then run with it fixed, to give the envelope. The
count of fitted parameters is reported with every result.

Bistability: every variant runs from rest and from RDR-095's converged printed state. If the two converged readouts
differ by more than 0.01 at any compared sample, the variant is reported bistable and cannot pass. Every variant also
repeats the stiffness check (λ dt at most 0.5 at dt 0.1; dt is halved if it fails).

Held out:
- A qualifying figure is a model simulation figure whose source states its parameters, or states that they are those of
  Raizada & Grossberg (2001). The FP64 copy is run at the figure's stated parameters with the candidate's change and
  fitted value applied unchanged. A figure whose parameters are not stated does not qualify and is not scored.
- A figure can test a candidate only if its model has the part the candidate changes. The candidate table's last column
  says which candidates a V1-only figure can test: A1a, A1b and A2 at V1 only, A3, A4, A5, A6, A7W, A7H, B2 and C. It
  never tests B1, A7V, or A1 and A2 at V2.
- Independent figures have different stimulus geometry and come from different experiments. Reprints of one simulation
  count once; the Polat contrast crossover counts as one with Fig 1.
- Time-course figures: one model time unit is the figure's printed time unit (inferred, not read; the 2001 paper
  states no mapping). If the figure prints no time unit, only
  the orderings of onset and peak are scored, with no amounts.
- Outcome ladder: two or more independent qualifying figures that can test the candidate, all passed: found. One:
  consistent. None: calibration fit only. Any qualifying held-out figure failed: miss.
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
  only V1-only figures exist, no V2 candidate (B1, A7V, A1 and A2 at V2) can be found.
- No source or diagnostic settles it. Then the result is negative for the candidates tried, recorded as RDR-092's was.

### Failure Modes

A candidate passes calibration and misses held out: recorded as a miss, not retuned. A variant near the bifurcation
converges to different states from different starts: caught by the bistability rule. A variant changes the stiffness
bound: caught by the per-variant stiffness check.

## Implementation Plan

### Prerequisites

RDR-095's Phase 3 result recorded (done, lamina 0ff24c0 and b076ba5); RDR-095 closed.

### Minimum Viable Validation

Candidates A1 to A6 run on the FP64 copy, each scored on the calibration set by the pass rule.

### Phase 1: Diagnostics (FP64 copy)

Step 0, before any candidate is scored: check the shape criteria against the digitized paper curves and drop any the
paper fails; open the tries ledger (`docs/laminart/rdr-096/ledger.md`) with RDR-095's post-hoc variants as recorded in
`dyad_rdr/095-gate-results` (their exact settings were not all recorded, so the ledger lists them and does not claim
to reproduce them); build the scorer for the pass rule test first, with its null and positive controls, and record the
printed model's per-figure fractions.

Then run A1 to A6 as named variants of `LaminartEquations`, test first, each with a test that it changes only what it
names. A4's three discrete readings and A6's six readings are separate variants. Each variant runs at the four kernel
readings, on all nine stimuli plus Figs 4 and 5 with attention off, from two starts: 14 variants x 4 readings x 11
stimuli x 2 starts, about 1,200 FP64 runs. The first variant measures the per-run time before the rest are queued.
Runs are batched per variant in one JVM and go through `lab-remote -c lab-m`. Outputs are committed under
`docs/laminart/rdr-096/`, so every number is reproducible.

### Phase 1b: Fitted candidates and pairs

Fit on the calibration set, whatever Phase 1 showed: A4's readout time (t from 100 to 10000 in steps of 100, read from
one trajectory per stimulus), A7W, A7H and A7V (each scale from 0.5 to 1.5 in steps of 0.05), B1 (T+ from 0.5 to 1.5
in steps of 0.025, which contains the printed 0.625, and the computed T+) and B2 (ψ from 0 to 1 in steps of 0.05).
Then the pairs the Approach admits, and C in its pairs. A pair's joint grid is searched coarse to fine: steps of 0.1
first, then the members' own steps within 0.1 of the best coarse point. The number of admitted pairs and their run
count are reported before they are queued.

Decision after Phase 1b: if no candidate or pair passes the calibration set, the candidate search stops and Phases 3
to 5 do not run. Phase 2's source steps (D) still run, with the owner's approval for the download and the message, to
look for candidates not on this list; a new candidate enters Phase 1 first. With no new candidate, the RDR closes
negative for the candidates tried.

### Phase 2: Sources and held-out stimuli

Fix catalog 1.12.304's metadata; check 1.12.344's version against its DOI. Acquire Grossberg & Raizada (2000), a
download that needs the owner's approval. Ask the owner whether to contact the authors for code, a message outside the
team. For each candidate figure, record whether it qualifies (stated parameters), which candidates it can test, and
which figures it is independent of; check geometry on the page image. For each qualifying figure, build its stimulus
from the page geometry, test first, and take its regions from that stimulus raster. Nothing is digitized in this
phase.

### Phase 3: Pre-registration

Run each candidate or pair that passed calibration on the held-out stimuli (FP64 copy, its fitted parameters, the
figure's stated parameters, the four kernel readings, two starts). Write T2 `dyad_rdr/096-preregistration` before any held-out figure is digitized: each
candidate, its fitted parameters, the qualifying figures that can test it, and its predicted shape and ordering on
each, read from those runs. Review before Phase 4.

### Phase 4: Held-out test

Digitize each qualifying figure with a provenance record and seal it by hash. Score each pre-registered candidate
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
and per shape criterion, the null control (each of the printed model's per-figure fractions below 80%) and the positive control (a known
variant scored against its own output passes). Each variant: the
two-start bistability check and the stiffness check. Held-out files: seal hashes asserted
before parsing, as in `LaminartGateScore`.

## Validation

### Testing Strategy

Diagnostics on the FP64 copy, calibration scored by the pass rule, held out scored once on the FP64 copy.

### Performance Expectations

About 1,200 FP64 runs in Phase 1 (Phase 1 text), plus about 1,400 for the single-parameter fits of Phase 1b and the
admitted pairs, whose count is reported before they run; the per-run time is measured on
the first variant before the rest are queued, and the runs go through lab-remote.

## Finalization Gate

### Contradiction Check

RDR-095's text and this RDR agree on the measurements: both cite `dyad_rdr/095-gate-results`, the attention probe and
the runaway test, and the numbers here are copied from those files. The one tension is the calibration set: Figs 4c
and 5c were RDR-095's held-out figures and are calibration here, because they have been read. The pass rule says so,
and nothing here treats them as held out.

### Assumption Verification

Five research records (`dyad_rdr/096-research-1` to `-5`). Two are verified by spike (the runaway mechanism; RDR-095's
measured misses, spreads, mirror asymmetry and attention result). One is documented from the papers (the layer 6 to 4
balance). Two are assumed: that the Grossberg & Williamson m drive and T+ derivation matter here (research 3; Phase 1
candidate A1b and Phase 1b's B1 test them), and that qualifying held-out figures exist (research 5; Phase 2
decides it, with the Risks branch if not). The assumed records need the author's acknowledgement before accept.

### Scope Verification

In scope: the FP64 diagnostics A1 to A6, the fitted candidates (A4's time, A7W, A7H, A7V, B1, B2), pairs, and C in
pairs; the sources and held-out figures; one
pre-registered held-out test; a kit change only for a found candidate. Out of scope: larger combinations (reported as
inconclusive) and G2 as a held-out gate (Fig 1c is calibration). RDR-095's recorded result is not rewritten: a
convention error found here (A3, A6) is recorded as an erratum appended to RDR-095's post-mortem and a bead against its
kit claim, and any edit to RDR-095's text needs the owner's approval.

### Cross-Cutting Concerns

A found candidate that needs a kit change goes through the K-record process with RDR-094's view and reruns the
cARTWORD, LIST PARSE and KG14 bit-identity tests (Phase 5). Phase 1 outputs are committed under
`docs/laminart/rdr-096/` so every number is reproducible. A download and a message to the authors each need the RDR
owner's approval.

### Proportionality

Phase 1 and 1b are about 2,600 FP64 runs plus the admitted pairs, on lab-remote, and end in a stated decision: with
no candidate passing calibration the candidate search stops there, and only Phase 2's source steps run, to look for
new candidates. Phases 3 to 5 run only for candidates that pass. Later vision work is planned on
LAMINART on the kit, which needs the figures reproduced; no RDR yet names that dependent.

## References

- Raizada, R. D. S., & Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2.
  Visual Cognition, 8, 431-466.
- Grossberg, S., & Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in
  the laminar circuits of primary visual cortex. Vision Research, 40, 1413-1432. (Not in T3.)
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
