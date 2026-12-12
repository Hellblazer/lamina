---
title: "LAMINART's shape misses under combined levers, the text's W- and a stability check"
id: RDR-098
type: Architecture
status: closed
closed_date: 2026-12-09
accepted_date: 2026-12-08
priority: medium
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-08
related_issues: [ART-uqjn]
---

# RDR-098: LAMINART's shape misses under combined levers, the text's W- and a stability check

## Problem Statement

LAMINART models the laminar circuits of visual areas V1 and V2 (Raizada & Grossberg 2001, "R&G 2001" below). This
repository ports it onto its laminar kit, with a double-precision reference copy of the equations
(`LaminartEquations`, "the copy" below) that every diagnostic run uses. Two of the paper's calibration figures miss in
shape at the printed parameters (RDR-096; RDR-097 Problem Statement):

- Fig 4c, a continuous horizontal line (cells 6 to 43 of 51) with attention at its left end. The paper's V1 layer 2/3
  profile is highest near the attended end and falls below 0 just past the right end. The copy's profile stays near
  0.2 to the grid's edge.
- Fig 5c, a dashed line with attention at its left end. The paper's profile falls in steps to about 0 by cell 48. The
  copy's repeats at every dash.

RDR-097 screened one lever at a time and closed with outcome O4, not found (`docs/laminart/rdr-097/ledger.md`, section
"Outcome"; post-mortem `docs/rdr/post-mortem/097-laminart-circuit-defects-behind-the-shape-misses.md`). Each lever
moved one defect and left the others. An implementation audit made during RDR-097
(`docs/laminart/audit/laminart-implementation-audit.md`, T2 `dyad_rdr/097-implementation-audit`) found no
transcription defect in the copy or the kit, and raised three leads that RDR-097 could not act on. This RDR takes the
combinations RDR-097 could not run and the audit's leads.

The measures are RDR-097's (RDR-097 Technical Design) with one change, to S1 and S2, the spread past the line's end
in V1 and V2 with attention on. They are met when layer 2/3 z at cells 47 to 51, in every row and both orientation
planes of the end state, is at or below the output threshold 0.2 (R&G 2001's Γ; `LaminartEquations.THETA_F`): past
the line's end, with no colinear support on both sides, layer 2/3 cells stay below threshold (Grossberg and Williamson
2001). RDR-097's bar was the mean of the readout over those cells below 0.02, read from Figs 4c and 5c for S1, with S2
taking S1's value. The new bar is looser and can grant S1 or S2 that RDR-097 did not; "spread closed" now means below
threshold past the line's end, not the Fig 4c shape, which N reports (Technical Design). T2 `dyad_rdr/098-research-8`, which
replaces `098-research-7`'s reading of the bar on the readout. R1 and R2, the largest row 5 minus row 6 difference over the line's cells in V1 and V2 (the
asymmetry), are met below 0.02. G4(a), G5(a) and G5(b) measure attention's effect on
the profile, met at half the paper's value or more. G1 to G3, on Figs 1 and 3, are the guard: a setting must not lose a
criterion the printed model meets.

Terms used below:

- The kit is this repository's laminar cortical module; the copy is the double-precision transcription of the papers'
  equations used for diagnosis. A run integrates the copy from a starting state until it stops changing; its end state
  is the saved state, and its readout is layer 2/3 activity (z) along the line, averaged over the line's two grid rows.
- A run starts from rest (all zero) or from one of three probe starts (seeded mixtures of known end states). A rest-tier
  result uses the run from rest; a robust-tier result also needs at least two of the counting
  probe starts (every counting start where fewer than two count). The start rule is RDR-097's.
- A saddle is a state the circuit can reach and pause at but not hold: a small push grows, by a factor e every e-fold
  time. A stable state pulls a small push back.
- W+ and W- are layer 4's off-surround kernels: W+ spreads the inhibition of layer 4's inhibitory interneurons
  (m) onto layer 4's cells (y, eqs 17 and 18), and W- carries the interneurons' inhibition of one another (eq 19). T+ and H are the kernels of layer
  2/3 (eqs 20 and 21 in V1, with V2's H and T+ in the same form); V21 is the strength of V2's feedback into V1. A scale on one of them multiplies its printed values, except V2's T+.
  V2's T+ is stated as a ratio to V1's T+ (`tPlusV2Scale`): the printed ratio is 0.625, and 1.0 is the text's reading,
  "exactly the same" as V1's. RDR-097's V2 settings (0.7 to 1.0) are values of this ratio, not multiples of a printed V2
  value, and "V2 T+ 0.8" below means the ratio 0.8.
- The modulation check runs a blank stimulus with attention on and requires layer 2/3 z at or below 0.2 everywhere, so
  attention stays a modulator, as the paper describes it.

### Enumerated gaps to close

#### Gap 1: Five V2 settings close the spread from rest but not from the probe starts, and the combinations have not run

RDR-097 Phase 2 (ledger, "Phase 2 results"): raising V2's T+ to 0.8 to 1.0 times V1's T+ (printed 0.625), or lowering V2's layer 2/3 H
kernels (H_V2) to 0.7 or 0.8, stops V2's runaway from rest, but V2's spread past the line end stays (S2 0.037 to 0.070)
and so does V1's own Fig 4 tail (S1 0.023 to 0.024). With V2's feedback removed (V21 = 0), V1's T+ at 1.25 times
printed or V1's H at 0.7 stops V1's tail (Phase 0 step 6). In the coupled circuit with V2 as printed, neither V1 lever
stops anything, because V2's runaway dominates (Phase 2 step 7). RDR-097's step 8, which would have paired a V1 setting
with a V2 setting, was gated on a V2 setting meeting S2 and never ran. So no circuit with both a V2 lever and a V1
lever has been run. Those figures are means read against RDR-097's 0.02 bar. Under this RDR's bar the five V2
settings' rest end states on Figs 4 and 5 meet S1 and S2 (largest z at cells 47 to 51 about 0.063 in V1 and 0.118 in
V2, from RDR-097's records; Phase 0 step 5 re-scores them), and Phase 0 step 2 found them stable. From the probe starts
Fig 4 stays above the bar (largest V1 z about 0.39, in one row of a split pair), so the spread is open at the robust
tier. Those settings still miss R1, R2, G4(a) and G5(b); G5(a)'s value clears its bar at the rest tier for four of the five, as RDR-097 scored it, before each setting's own
modulation check (T2 `dyad_rdr/098-research-9`).

#### Gap 2: The convergence rule cannot tell a stable state from a saddle

Every run so far stops when the largest rate is at or below 1e-7 (cap 10,000, rerun to 40,000; `LaminartRun.java:163`).
The audit showed this stops on slow saddles: RDR-097's symmetrised-W Fig 4 run stopped at t = 3347 with rows equal to
1.7e-9, and continuing it shows the row gap growing with an e-fold time of about 230. That reading was withdrawn from
the RDR-097 ledger. At RDR-097's close none of its other 194 runs had been rechecked, including its five V2 settings (Fig 4 mean S1 0.023
to 0.024); Phase 0 step 2 rechecks the rest end states of those five and of the printed model. A rest-tier result under
that rule is therefore a statement about where a run stopped, not about a state the circuit holds.

#### Gap 3: The line's rows split, and no lever has been tested for whether it makes the symmetric state stable

Figs 4 and 5 are exactly row-symmetric about row 5.5 (audit, "Stimuli"). Under symmetrised W every state array stays
row-symmetric to 1.4e-17, and the row gap still grows from the rounding floor (ledger, "Outcome", P5). So on Fig 4 the
split is not caused by an asymmetric operation: under symmetrised W the symmetric state exists and is unstable, and
rounding picks a side. Under the printed W there is no exactly symmetric state: the digitised W's one-bin asymmetry
forces a gap and picks which row wins, and the coupled V2 loop amplifies it to the recorded split (inferred from
the audit, `notes-kernels.md` and `laminart-implementation-audit.md` ranked finding 6). Fig 5's symmetric state has not been tested; under symmetrised W
Fig 5 kept R1 0.065 and R2 0.125. A lever closes Gap 3 only if the symmetric state becomes stable under it; symmetrising
W cannot do that by itself.

#### Gap 4: The printed W- magnitude contradicts the text, and the text's reading has been run on Fig 4 only

Both papers' colour bars print W+ from 0 to 0.6 and W- from 0 to 4, so W- is up to 6.7 times W+ (audit, "Colour-bar
check"). Both texts say the W- kernels "are a little stronger" than W+. Read as printed, f(Σ W- m) in eq 19 sits at its
saturation value on every active cell. The audit's runs of W- times 0.2 (Fig 4 only, stopped by the 1e-7 rule)
brought S1, S2, R1 and R2 below 0.02 (`notes-equations.md:118`), while V2 still spread past the attended line start and
G4(a) was not met. With attention off the V1 line settled at 0.183 on every line cell, under the 0.2 threshold; with
attention on only the attended cells rose above it (cell 7 0.395, cells 8 to 13 0.13 to 0.15): a subthreshold line, which
may cost the completion criteria of Figs 1 and 3 (the guard). Fig 5 was not run, and the result was not checked for
stability.

#### Gap 5: Attention does not shape the profile, and the modulation check has no control

On the settings that stop V2's runaway from rest, G4(a) is -0.052 to -0.003, never positive (ledger, "Outcome"). RDR-097
tried larger attention peaks, but each failed the modulation check: a blank stimulus with attention on must leave layer
2/3 z at or below 0.2 everywhere, and at peaks 0.05, 0.1 and 0.2 it reached 0.31 to 0.35 in V1 and 0.42 to 0.48 in V2.
The excess is a local patch at the attention centre that barely changes with the peak. A blank grid with no attention
stays at zero, so no one has yet run the control that matters: a blank run at the printed peak 0.02. The audit also
found that bottom-up input alone leaves mid-line z at 0.19 to 0.20, just under the 0.2 threshold, while attention's
direct term is at most 0.054.

## Relationship to Prior RDRs

RDR-095 built the port and the copy. RDR-096 scored shapes and closed inconclusive. RDR-097 screened single levers and
closed O4; its successor bead ART-uqjn is this RDR. Its switches, stimuli, probe starts, records and measures are reused
unchanged except the S1 and S2 bar (`Rdr097*` classes; ledger "Output layout" and "The switches"). Its scorer is not: `Rdr097Scorer` holds
RDR-097's measure, tier and guard scoring but no outcome selection, and this RDR adds a scorer of its own (Technical Design). This RDR's outcomes are
labelled Q1 to Q5 so they are not confused with RDR-097's O1 to O4. Its outcome stands: this RDR does
not reopen it, and Phase 0 step 2's recheck of RDR-097 end states is recorded here as a finding about those runs. The
port of the 2000 paper's values (RDR-097 P7) is not in scope: of its four values only V12^4 = 2 was run, it did not stop
the runaway, and δz is a rate that cannot change a unique fixed point. A change to the kit, if one is found, goes
through its own RDR.

## Context

### Background

The circuit has several stable end states for some stimuli, so runs are made from rest and from three probe starts
(RDR-097 "Start rule"). A rest-tier result uses the run from rest; a robust-tier result also needs at least two of the
counting probe starts. Every probe start so far has stayed in the spread state on Fig 4 (mean S1 near 0.2), whatever the
setting.

The Grossberg ODE fidelity rule (project CLAUDE.md) applies: equations are integrated as printed, term by term, with no
if-statement approximations. A lever here is a scale on a printed term or a reading of an ambiguous print, never a new
term.

### Technical Environment

Java 24, Maven. The copy and its harness live in `src/test/java/com/hellblazer/lamina/cortical/laminart/`. Switches are
fields of `LaminartEquations.Options` and `Params` and compose: `tPlusV2Scale`, `hV2Scale`, `tPlusV1Scale`,
`hV1Scale`, `symmetrisedW` and the others are independent factors on printed terms. End states are saved as exact
doubles (`*.fp64-state.gz`), so a run can be continued from where it stopped. Heavy runs go through `lab-remote`
(`lab-m`), one at a time, in the background.

## Research Findings

### Investigation

Sources: RDR-097's ledger and scores (lamina f5450be and later), the implementation audit and its four notes files, and
the audit's probe tests (`LaminartAudit*Test`). Everything cited below was measured by a run whose record is committed
in lamina, except where marked inferred.

### Key Discoveries

- Each RDR-097 lever acts on one defect (Gap 1 figures above). The levers act on different terms (V2's T+, V1's T+, V1's
  H), so a combination is not redundant with its parts. Whether they interact is unknown (inferred, not run).
- The 1e-7 rule stopped one known run on a saddle (Gap 2). A saddle's unstable mode grows from rounding with an e-fold
  time near 230 time units in the known case, so continuing an end state for 3000 units multiplies an unstable mode of
  that rate by about e^13, which takes a 1e-6 perturbation on that mode to order 1.
- The symmetric state is unstable on Fig 4 under symmetrised W; under the printed W the kernels force a small gap (Gap 3).
- W- as printed saturates eq 19; W- times 0.2 changes the regime on Fig 4, leaving the line subthreshold (Gap 4).
- Attention's printed direct term into layer 2/3 is at most 0.054, and the line sits just below threshold without it
  (Gap 5).

### Critical Assumptions

- A1: the stability check's reach (the slowest unstable mode it detects in 3000 units) covers the saddles that matter
  here. The known saddle's e-fold time is about 230; the reach is about 1300 for a mode that takes
  the whole perturbation and shorter for a mode that takes part of it (Technical Design, Reach). Phase 0 step 1 measures the
  reach on synthetic systems with known modes. A slower unstable mode would pass as stable.
- A2: the text's W- ("a little stronger" than W+, whose bar tops at 0.6) corresponds to a peak W- above 0.6 and up to
  about 1.0, that is W- times 0.2 or 0.25 (peaks 0.8 and 1.0; the audit reads 0 to 0.8 the same way,
  `notes-equations.md:124`). Times 0.15 gives a peak of 0.6, equal to W+, and is a bracket, not the text's reading.
  This is a reading, not a printed value.
- A3: the RDR-097 measures, thresholds and start rule remain the right test, except the S1 and S2 bar. They are reused
  so the two RDRs' results compare directly on every other measure.

## Proposed Solution

### Approach

Fix the method first, then screen. Phase 0 adds a stability check and validates it, rechecks the rest end states of the printed model and of RDR-097's five V2
settings (and the printed model's Fig 1 and Fig 3 end states), runs the attention control and the attention diagnosis, and
re-scores the printed model's and the five V2 settings' end states on Figs 4 and 5 under the new S1 and S2 bar. Phase 1
screens the text's W- and the combined levers on Figs 4 and 5 in stages (Stage A from rest for every setting, then Stage B
or, report only, Stage R), and runs a report-only layer-6-only diagnostic of the W- reading (step 4). Phase 2
confirms any admitted setting on all calibration stimuli and reads the guard. Every threshold and outcome is declared
here, before any run.

### Technical Design

New switch in the copy, off by default: `wMinusScale`, one factor on every tap of V1's and V2's W- kernels (eq 19); 1
leaves them as printed. With it at 1, every readout must equal the committed RDR-097 records exactly.

Second switch, for Phase 1 step 4 only: `layer4NoBottomUp` (`LaminartEquations.Options`), off by default. On, V1's eq 18
(layer 4's drive) loses the bottom-up term c and eq 15 (layer 6) keeps it, so layer 4 is driven only through layer 6;
V2 has no such term and is not affected. Off, it is inert: the copy is the printed one bit for bit and a run's circuit
fingerprint is unchanged. It is used only in Phase 1 step 4, which is report only, and a setting with it on is support
class outside.

Stability check (`Rdr098Stability`). Input: a saved end state, its stimulus, setting and attention peak. A run stops at
the first step whose largest rate is at or below 1e-7 (`LaminartRun.java:163`), so its end state is still moving, by
about the rate times the time constant of its slowest mode. The check is built so that this drift cancels. It makes
three continuations of 3000 time units from the end state, each with the run's integrator and step (explicit Euler, dt
0.1; a converged run that halved its step for stiffness is continued at the run's own final step, the one its record
ends with):

- C0, unperturbed;
- P1 and P2, the end state plus a perturbation.

A perturbation touches only the cortical populations m, z and s of V1 and V2. The LGN arrays, hF, and the algebraic x
and y are not perturbed: the LGN arrays and hF are saved state (`Rdr096Step0.stateArrays`), hF is recomputed from z
at each step, and x and y are not saved but rebuilt from the state when it is loaded. It is drawn uniformly per variable from a seeded generator (seed
98000 for P1, 98001 for P2) and scaled so its largest entry is 1e-6. On Figs 4 and 5, whose 12-row grids are exactly
row-symmetric about row 5.5, P1 is mirrored row-symmetric and P2 row-antisymmetric (row r and row 11 - r equal or
opposite). On every other stimulus P1 and P2 are two unmirrored draws. An entry that would take a variable below its
lower bound, or above its upper bound where the equations have one, is not applied; on Figs 4 and 5 an entry and its
mirror partner are applied or dropped together, so P1 and P2 keep their symmetry exactly. The share of entries dropped
is recorded with the result.

Let d1(t) and d2(t) be the largest absolute difference between P1 or P2 and C0 at the same t, over the perturbed
populations, so the drift both share cancels. Let r(t) be C0's largest rate. The verdict is:

- unstable: d1(3000) or d2(3000) is at least 10 times its value at t = 0, or r(3000) is above 1e-12 and at least 10 times r(0) (C0
  leaving the state by itself, as a run that stopped near a saddle does);
- stable: d1(3000) and d2(3000) are each at most 0.1 times their value at t = 0, and r(3000) is at most r(0);
- undecided: neither.

A measure counts as met at a tier only when every end state it reads is stable. Undecided counts as not met. A run that
does not converge has no end state at the stop rate: its check is recorded as not stable, and S1 and S2 are not met from
it (decision on ART-3kvd.2.10).

Reach. The unstable bar is growth of 10 times in 3000 units. A mode that takes a fraction p of the perturbation's
largest entry is detected up to an e-fold time of 3000 / ln(10 / p): about 1300 when p is 1 and about 650 when p is
0.1 (arithmetic, not measured). On the copy a random draw over many variables puts only a small share on any one mode,
so the copy's reach is the measured one, not these bounds. Phase 0
step 1 measures the reach, and the measured value is the one stated with every result.

Measures, thresholds, start rule, tiers and the modulation check are RDR-097's (Technical Design there), except the
S1 and S2 bar (Background), with two additions for diagnosis only: N, the signed horizontal-plane z and the signed vertical-plane z at cells 44 to 46, row
mean, so the paper's negative values in Fig 4c can be compared with the copy's; and the layer-6-only diagnostic of Phase 1
step 4 (second switch above).

Support classes for a setting, recorded with every result:

- printed: every factor is 1, or a value one of the papers prints (V2 T+ at 0.625 or at 1.0 times V1's T+, both printed
  values of `tPlusV2Scale`, as RDR-097's Phase 1 reading records);
- text reading: W- times 0.2 or 0.25, with every other factor printed;
- outside: anything else, including W- times 0.15 and 0.5, every combination in Phase 1 step 2, every setting with
  symmetrised W, and every setting with the layer-4 bottom-up switch on (step 4's, whatever the W- scale).

Scorer (`Rdr098Scorer`). It reads RDR-097's measures from the records as `Rdr097Scorer` does, except S1 and S2, which
it computes from each saved end state (the largest layer 2/3 z at cells 47 to 51 over every row and both planes, met at
or below 0.2), only from converged end states as RDR-097 does, and reports next to RDR-097's mean; `Rdr097Measures` is unchanged. It adds the stability
verdicts, the support class, the staged admission of Phase 1 and the outcomes Q1 to Q5. The guard baseline is the
printed model's result as RDR-097 recorded it, at both tiers as `Rdr097Scorer.guard` applies it (the rest tier for
every outcome, and the robust tier as well for a robust-tier outcome): a criterion the printed model meets from rest stays in the
guard set whatever the stability check says about the printed model's own end state, so the check never shrinks the
guard. A setting's own guard end states must be stable for it to preserve the guard.

### Decision Rationale

Gap 2 comes first because it can change what every other result means. The text's W- is screened on its own before
the combinations because it is the one lever with support in the papers' own words, and the audit's runs at W- times 0.2 brought all
four spread and asymmetry measures below 0.02 on Fig 4. The combinations are aimed at what Gap 1 leaves open: a
V2 lever alone closes the spread from rest but not from the probe starts, and a V1 lever stopped V1's own tail with V2's
feedback removed, so the pair is tested for its effect on R1 and R2, and each setting that closes the spread from rest
is run from the probe starts (Stage R). V2 T+ 1.0 (the ratio to V1's T+, against the printed 0.625) is used because it is printed (by one of two
conflicting sentences) and has the lowest S2 of RDR-097's V2 settings (0.057 and 0.037, against 0.070 and 0.046 at
0.8). No combination is expected to close Gap 3, since none of its parts brought R1 or R2 below 0.02 in RDR-097; the symmetrised-W variants
run only if a combination meets S1 and S2, and a combination that closes the spread alone is recorded as Q4. A full
factorial over RDR-097's twelve settings would be hundreds of runs with no stated question behind most of them.

## Alternatives Considered

### Alternative 1: Port the 2000 paper's values

Pros: a single named circuit from the literature. Cons: of its four changed values only V12^4 has been run, and it
did not stop the runaway; δz cannot move a unique fixed point. Rejected for this RDR (RDR-097 P7).

### Alternative 2: Fit the free factors to the curves

Pros: would close the shape metrics. Cons: a fit says nothing about which reading of the papers is right, and violates
the fidelity rule's intent. Rejected.

### Alternative 3: Keep the 1e-7 rule and recheck only borderline runs

Pros: cheaper. Cons: a saddle can sit anywhere, not only near a bar; Gap 3 is exactly a saddle on the measure. Rejected.

### Briefly Rejected

- Linearising the circuit and computing eigenvalues: the state has tens of thousands of variables with rectifications;
  the perturbation test answers the same question with the existing integrator.
- Raising attention's direct term: the modulation check already fails at larger peaks; Gap 5 first needs its control.

## Trade-offs

### Consequences

Every scored rest run costs three continuations, roughly doubling compute per setting. Results become statements about
held states.

### Risks and Mitigations

- The check's thresholds are wrong: validated in Phase 0 step 1, before anything is scored, on synthetic systems with
  known modes (including a stable state stopped by the rate rule, the case where the end state still drifts) and on the
  copy's known saddle, its zero state and a tightened copy state.
- A slow unstable mode passes as stable (A1): the measured reach is stated with every result, and each admitted
  setting's Fig 4 and Fig 5 rest end states get a 10000-unit check in Phase 2.

### Failure Modes

- Phase 0 step 1 fails any control: stop, fix the check, re-run step 1. No Phase 1 run is scored until it passes.
- The recheck in Phase 0 step 2 finds RDR-097 rest states unstable: recorded as a finding about RDR-097's runs; RDR-097
  is not reopened.

## Implementation Plan

### Prerequisites

RDR-097 closed (done). The copy and `Rdr097*` harness at lamina develop.

### Minimum Viable Validation

Phase 0 step 1: every control below gives its stated verdict.

### Phase 0: The stability check, the recheck and the attention control

1. Add `wMinusScale` and `Rdr098Stability`. The check is written over a step function, so it runs on the copy and on
   small synthetic linear systems. Tests:
   - `wMinusScale` 1 reproduces RDR-097 records exactly.
   - Synthetic systems: linear, 2000 variables, modes along random orthonormal directions (seed 98100), perturbed by
     the same rule as the copy. Each starts at its fixed point plus the slowest stable mode at the amplitude that makes
     its largest rate 1e-7, the drift case, plus, for a saddle, its unstable mode at 1e-12.
   - Synthetic, drift case: with every mode stable and the slowest of time constant 400, the check reads stable.
   - Synthetic, saddles: with one unstable mode of e-fold time 230 it reads unstable. E-fold times 400, 475, 500, 550, 650,
     1000, 1300 and 2000 are run as well, and the slowest one read unstable is the check's measured reach for a mode that
     takes a random share of the perturbation, as on the copy.
   - Copy: RDR-097's `p2-symw` Fig 4 rest end state reads unstable; the blank, no-attention zero state reads stable.
   - Copy, tightened state: RDR-097's `p0-step1-v21-0` Fig 4 rest end state gets the same verdict as the same state
     continued first until its largest rate is below 1e-12.

   If any control fails, stop here.
   `Rdr098Scorer` is added in this step, with its tests.
2. Recheck, no new runs: the rest end states of the printed model and of RDR-097's V2 T+ 0.8, 0.9 and 1.0 and H_V2 0.7
   and 0.8 on FIG4 and FIG5 with attention on (12 checks), and the printed model's seven Fig 1 and Fig 3 rest end
   states (`docs/laminart/rdr-096/step0/printed/CENTRE`, 7 checks). Report each verdict next to its recorded measures.
   Report only: the verdicts describe RDR-096 and RDR-097's runs and do not change the guard baseline (Technical
   Design).
3. Attention control, printed circuit: the blank stimulus at peak 0.02, from rest, with the modulation check and the
   stability check (1 run). Report only. A failure is recorded as a finding that the printed attention input is not
   modulatory at the printed peak.
4. Attention diagnosis from the audit: Fig 4 with V21 = 0 and H_V1 scale 0, attention 0.02 and attention 0, from rest
   (2 runs). Report mid-line z and the difference. Report only.
5. Re-score under this RDR's S1 and S2 bar, no runs: from the saved end states of the printed model and of RDR-097's
   V2 T+ 0.8, 0.9 and 1.0 and H_V2 0.7 and 0.8, FIG4 and FIG5 with attention on, from rest and starts 1 to 3, report the
   largest z at cells 47 to 51 next to RDR-097's mean, and whether S1 and S2 are met. The five V2 settings' results, with
   step 2's verdicts on their rest end states, are Q4 candidates (Phase 2 outcome).

### Phase 1: Screen on Figs 4 and 5

Runs with attention on use the printed attention peak 0.02. Screening is staged:

- Stage A: each setting runs FIG4 and FIG5 with attention on, from rest (2 runs), and both end states get the
  stability check.
- Stage B, only for a setting that meets S1, S2, R1 and R2 at the rest tier on both figures with both end states
  stable: the other 14 runs (FIG4_ATT_OFF and FIG5_ATT_OFF from rest, and all four stimuli from starts 1 to 3), with
  the stability check on all 14 end states.

- Stage R, robust spread, for a setting that meets S1 and S2 at the rest tier on both figures with both end states
  stable and does not reach Stage B: FIG4 from starts 1 to 3 and FIG5 from start 1 (RDR-097's counting starts for these
  figures; 4 runs), with the stability check on each end state. Its robust-tier S1 and S2 are recorded. A setting that reaches
  Stage B gets no Stage R: Stage B's runs are a superset of these (all four stimuli from starts 1 to 3, so FIG5 from starts
  2 and 3 as well). Report only: no outcome rule reads Stage R.

A setting is admitted to Phase 2 when it meets S1, S2, R1 and R2 at the rest tier on both figures with every read end
state stable.

1. Text's W-: `wMinusScale` 0.2 and 0.25 (text reading), with 0.15 and 0.5 as brackets (Stage A: 8 runs).
2. Combinations, with V2 T+ 1.0: (a) V1 T+ 1.25; (b) H_V1 0.7 (Stage A: 4 runs). For each of (a) and (b) that meets S1
   and S2 at the rest tier, the same with symmetrised W, (c) and (d) (Stage A: up to 4 runs).
3. For each step 1 scale that meets S1 and S2 at the rest tier and misses R1, R2 or both: the same scale with
   symmetrised W (Stage A: up to 8 runs).

4. Layer-6-only diagnostic (G&R 2000 Fig 4b): FIG4_ATT_OFF from rest with V1's bottom-up term kept in layer 6 (eq 15)
   and removed from layer 4 (eq 18, the second switch), so layer 4 is driven only through layer 6, with V21 = 0 (V2's
   feedback into V1 off: G&R 2000's layer-6-only figure is a V1-only model; decision on ART-3kvd.2.11), at `wMinusScale` 1,
   0.25 and 0.2 (3 runs). Report V1 layer 4 y and the largest layer 2/3 z at the line's cells (6 to 43) and at cells 47 to
   51, with the support class (outside). The two halves have different sources. G&R 2000 reports layer 4 "only slightly
   above zero" for layer-6-only drive, a simulation with no numeric bar, and states that layer 6 should modulate, not
   drive, layers 4 and 2/3. The 0.2 for layer 2/3 is R&G 2001's output threshold. Report only: it reads the W- reading
   against those statements.

Stage B adds 14 runs per setting that reaches it, and Stage R 4 runs per setting that reaches it instead. A setting
that meets S1 and S2 but is not admitted is carried to the outcome record as a Q4 candidate, with its Stage R result.

### Phase 2: Confirmation and outcome

Each admitted setting runs on all 11 calibration stimuli from rest and starts 1 to 3 (44 runs; Figs 4 and 5 already
run, so 28 new), with the stability check on every end state, and the modulation check with the setting's own blank run at
peak 0.02. Its Fig 4 and Fig 5 rest end states also get the stability check with 10000 time units in place of 3000; a
verdict other than stable there makes every measure read from that end state count as not met. A setting whose blank
run at 0.02 fails the modulation check does not meet G4(a), G5(a) or G5(b), whatever their values. The RDR closes with
the first outcome that applies:

- Q1, reproduced within a reading of the papers: a setting of support class printed or text reading meets S1, S2, R1,
  R2, G4(a), G5(a) and G5(b) at the robust tier and preserves the guard.
- Q1r: as Q1 at the rest tier only.
- Q2, reproduced outside the papers: as Q1 or Q1r, with a setting of support class outside.
- Q3, spread and symmetry closed, attention not: a setting meets S1, S2, R1 and R2 (tier named) and preserves the
  guard, but not all of G4(a), G5(a) and G5(b).
- Q4, spread closed: no setting reaches Q1 to Q3, and some setting meets S1 and S2 at the rest tier on both figures
  with stable end states. RDR-097's five V2 settings count, as re-scored in Phase 0 step 5 with step 2's verdicts. This includes an admitted setting that breaks the guard or loses a measure in the
  10000-unit check; the record names each such setting and why it did not reach Q1 to Q3.
- Q5, not found: none of the above.

Every outcome record lists the setting, support class, tier, stability verdicts, N, Fig 1c's values, Phase 0 steps 2
to 5, Stage R's robust-tier S1 and S2, the layer-6-only diagnostic, and the modulation-check result at 0.02. Nothing is adopted into the kit here.

### Day 2 Operations

None. The copy and harness are test code.

### New Dependencies

None.

## Test Plan

- `wMinusScale` at 1 equals RDR-097 records exactly (inertness test, as RDR-097's).
- `layer4NoBottomUp` off equals RDR-097 records exactly (its inertness test, run on Figs 4 and 5 from rest), and its
  options text and the default options are unchanged; with it on, V1's layer 4 drive has no c term and layer 6 still has
  it, checked against eqs 18 and 15 written from the state, not from the code under test.
- Phase 1 routing: a setting that reaches Stage B gets no Stage R and a Stage R setting gets no Stage B; Stage R records
  change neither admission nor any outcome Q1 to Q5 (no outcome rule reads them). A probe-start run that does not
  converge is recorded not stable, S1 and S2 are not met from it, and nothing is thrown. A converged run that halved its
  step is checked at its record's own final step, and a record whose step is neither the run's nor a halving of it is
  refused.
- `Rdr098Stability` controls of Phase 0 step 1: the synthetic drift case and saddles, the copy's saddle, zero state and
  tightened state.
- `Rdr098Stability` verdict boundaries: on synthetic cases built to land just inside and just outside 0.1, 10 and the
  rate rule, the verdict is the stated one.
- `Rdr098Scorer`: on synthetic records, each outcome Q1 to Q5 is reached by the case built for it; an unstable or
  undecided end state withholds the measures read from it; a failed modulation check withholds G4(a), G5(a) and G5(b);
  the guard baseline equals RDR-097's printed-model result.
- `Rdr098Scorer` S1 and S2: a cell at exactly 0.2 meets the bar; a cell just above 0.2 in the vertical plane or in a row
  other than 5 and 6, with the readout mean below the old bar, fails it; an unconverged end state does not meet it; the result never comes from RDR-097's mean.
- `Rdr098Stability` is deterministic: two calls on one end state give identical verdicts, d1, d2 and r.
- On Figs 4 and 5, P1 and P2 are exactly row-symmetric and row-antisymmetric on the entries applied, largest entry 1e-6,
  and touch only m, z and s.

## Validation

### Testing Strategy

Unit tests for the switch and the check run in the default suite; figure runs are tagged slow and go through
`lab-remote`.

### Performance Expectations

Phase 0 makes 3 runs and 24 stability checks on the copy (4 for the step 1 controls, 19 in step 2, 1 in step 3). Phase 1 Stage A makes 12 to 24 runs with one check each;
Stage B adds 14 runs and 14 checks per setting that reaches it, and Stage R 4 runs and 4 checks per setting that
reaches it instead (at most 12 settings, so at most 192 Phase 1 screening runs), and the layer-6-only diagnostic 3 runs. Each
check is three 3000-unit continuations. Phase 2 adds 29 runs (28 new stimuli runs and the blank run), 29 checks and two 10000-unit checks per admitted setting; the number admitted is not bounded in
advance. RDR-097's 195 runs took a few hours on `lab-m`.

## Finalization Gate

### Contradiction Check

The measures, thresholds and start rule are RDR-097's except the S1 and S2 bar, which is looser and can grant S1 or S2
where RDR-097's bar did not (its five V2 settings meet it from rest). The other new criteria are the stability verdict and, for the
attention measures, the setting's own modulation check at 0.02; both can only withhold a met measure, never grant one.
The guard baseline is RDR-097's printed-model result at both tiers, unchanged, so the check cannot loosen the guard (Technical Design,
Scorer). The outcome labels are new (Q1 to Q5).

### Assumption Verification

A1's reach is measured in Phase 0 step 1 on synthetic systems; a slower unstable mode is the stated limit. A2 is a reading, recorded as the
support class. A3 is a choice for comparability on every measure but S1 and S2.

### Scope Verification

In scope: Gaps 1 to 5 on Figs 4 and 5, the guard on Figs 1 and 3. Out of scope: Fig 1c's level miss (reported, not
targeted), the 2000 paper's values, kit changes.

### Cross-Cutting Concerns

The stability check applies to any future LAMINART result; if it validates, later RDRs should use it in place of the
rate rule.

### Proportionality

Five gaps, three phases. Phase 1 starts with 12 to 24 Stage A runs, makes the 3 diagnostic runs of step 4 whatever they show, and spends more
only on settings that meet S1 and S2;
Phase 2 runs only for admitted settings. Gap 5 is diagnosed by Phase 0 steps 3 and 4 and closes only through Q1, Q1r
or Q2.

## References

- Raizada, R. D. S. and Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2. Visual
  Cognition 8, 431-466.
- Grossberg, S. and Williamson, J. R. (2001). A neural model of how horizontal and interlaminar connections of visual
  cortex develop into adult circuits that carry out perceptual grouping and learning. Cerebral Cortex 11, 37-58.
- Grossberg, S. and Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in the
  laminar circuits of primary visual cortex. Vision Research 40, 1413-1432.
- RDR-097, its ledger and post-mortem; `docs/laminart/audit/` and T2 `dyad_rdr/097-implementation-audit`.

## Revision History

- 2026-12-08: Draft, from RDR-097's close (ART-uqjn).
- 2026-12-08: Gate round 1 — BLOCKED (1 Critical, 7 Significant); blob `1252580ee11c`; critique `dyad_rdr/098-gate-critique-2026-12-08-r1`.
- 2026-12-08: Gate round 2 — PASSED (0 Critical, 3 Significant, 0 ship-blocker(s)); blob `8463c444c17d`; critique `dyad_rdr/098-gate-critique-2026-12-08-r2`.
- 2026-12-09: S1 and S2 bar changed from a mean below 0.02 to every cell at or below Gamma = 0.2 (decision recorded on ART-uqjn and T2 `dyad_rdr/098-research-7`); RDR-097's outcome stands as recorded.
- 2026-12-09: Fix round on the S1/S2 amendment (fix check `dyad_rdr/098-fix-check-fda3711aa0a6`): bar read per row and plane from the end state; Gap 1 restated as open at the robust tier; Phase 0 step 5 re-scores RDR-097's V2 settings, which count toward Q4 (decision on ART-uqjn, T2 `dyad_rdr/098-research-8`).
- 2026-12-09: Phase 1 Stage R (robust spread) and step 4 (layer-6-only diagnostic, report only) added; corrections from fix check `dyad_rdr/098-fix-check-67592de48025` (decisions on ART-uqjn, T2 `dyad_rdr/098-research-9`).
- 2026-12-09: wording amended to match reviewed code (lamina 4590198), under the standing grant for wording that matches reviewed code; no criterion, threshold, start, run count, gate or outcome changed. V2 T+ stated as a ratio to V1's T+ (printed 0.625, 1.0 the text's reading); the second switch `layer4NoBottomUp`, Stage R routing and the unconverged-run rule added to Technical Design and Test Plan; step 4 runs with V21 = 0 and its attribution split by source; the stability check runs at a halved run's own final step; fix-check observations folded (`dyad_rdr/098-fix-check-2985a461f972`). Decisions on ART-uqjn and ART-3kvd.2.11.
- 2026-12-09 (after close): correction from the cycle critique of RDR-096 to 098 (T2 `ART/critique-c7ff883-none-2026-12-09-r1`): the outcome label Q4 stands as the scorer's, but the S1/S2 bar kept the captions' below-threshold requirement past the line's end without their above-threshold requirements on the line and in Fig 5's gaps (R&G 2001, T3 chunk 569150f5); W- x0.2 fails those, so the result is read as not found. See `docs/laminart/rdr-098/ledger.md`, Outcome.
- 2026-12-12: Gap 3's statement that the digitised W's one-bin asymmetry forces a gap is now measured at K = 2 on a small
  display (lamina-8p5): the left-right gap is linear in the asymmetric part of W, 3e-7 at none and 1.7e-2 at the printed
  amount after 600 steps, with no amplification at that size. The asymmetry is the print's (self-organised kernels, not
  digitization noise; see RDR-095's revision of the same date), so the printed W stays and symmetrised W remains a
  diagnostic switch. The V2-loop amplification to the Fig 4 split is not re-measured by this.
