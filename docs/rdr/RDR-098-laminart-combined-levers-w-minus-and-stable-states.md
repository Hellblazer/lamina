---
title: "LAMINART's shape misses under combined levers, the text's W- and a stability check"
id: RDR-098
type: Architecture
status: draft
priority: medium
author: Hal Hildebrand
reviewed-by:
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

The measures are RDR-097's, unchanged (RDR-097 Technical Design): S1 and S2, the mean V1 and V2 readout over cells 47
to 51 with attention on (the spread past the line's end); R1 and R2, the largest row 5 minus row 6 difference over the
line's cells in V1 and V2 (the asymmetry); each met below 0.02. G4(a), G5(a) and G5(b) measure attention's effect on
the profile, met at half the paper's value or more. G1 to G3, on Figs 1 and 3, are the guard: a setting must not lose a
criterion the printed model meets.

### Enumerated gaps to close

#### Gap 1: No single lever closes the spread, and the combinations have not run

RDR-097 Phase 2 (ledger, "Phase 2 results"): raising V2's T+ to 0.8 to 1.0 times printed, or lowering V2's layer 2/3 H
kernels (H_V2) to 0.7 or 0.8, stops V2's runaway from rest, but V2's spread past the line end stays (S2 0.037 to 0.070)
and so does V1's own Fig 4 tail (S1 0.023 to 0.024). With V2's feedback removed (V21 = 0), V1's T+ at 1.25 times
printed or V1's H at 0.7 stops V1's tail (Phase 0 step 6). In the coupled circuit with V2 as printed, neither V1 lever
stops anything, because V2's runaway dominates (Phase 2 step 7). RDR-097's step 8, which would have paired a V1 setting
with a V2 setting, was gated on a V2 setting meeting S2 and never ran. So no circuit with both a V2 lever and a V1
lever has been run.

#### Gap 2: The convergence rule cannot tell a stable state from a saddle

Every run so far stops when the largest rate is at or below 1e-7 (cap 10,000, rerun to 40,000; `LaminartRun.java:163`).
The audit showed this stops on slow saddles: RDR-097's symmetrised-W Fig 4 run stopped at t = 3347 with rows equal to
1.7e-9, and continuing it shows the row gap growing with an e-fold time of about 230. That reading was withdrawn from
the RDR-097 ledger. None of RDR-097's other 194 runs was rechecked, including the runs nearest a bar (Fig 4 S1 0.023 to
0.024). A rest-tier result is therefore a statement about where a run stopped, not about a state the circuit holds.

#### Gap 3: The row-symmetric state is unstable, and no lever has been tested for whether it stabilises it

Figs 4 and 5 are exactly row-symmetric about row 5.5 (audit, "Stimuli"). Under symmetrised W every state array stays
row-symmetric to 1.4e-17, and the row gap still grows from the rounding floor (ledger, "Outcome", P5). So R1 and R2
above 0.02 are not caused by an asymmetric operation: the symmetric state the stimulus calls for is unstable, and
rounding picks a side. The digitised W's one-bin asymmetry sets only the size and sign of the gap. Fig 5 kept R1 0.065
and R2 0.125 under symmetrised W. A lever closes Gap 3 only if the symmetric state becomes stable under it; symmetrising
W cannot do that by itself.

#### Gap 4: The printed W- magnitude contradicts the text, and the text's reading has one run

Both papers' colour bars print W+ from 0 to 0.6 and W- from 0 to 4, so W- is up to 6.7 times W+ (audit, "Colour-bar
check"). Both texts say the W- kernels "are a little stronger" than W+. Read as printed, f(Σ W- m) in eq 19 sits at its
saturation value on every active cell. The audit's one run of W- times 0.2 (Fig 4 only, stopped by the 1e-7 rule)
brought S1, S2 and R2 to about 0, while V2 still spread past the attended line start and G4(a) was not met. Fig 5 was
not run, and the result was not checked for stability.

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
closed O4; its successor bead ART-uqjn is this RDR. Its switches, stimuli, probe starts, records, measures and scorer
are reused unchanged (`Rdr097*` classes; ledger "Output layout" and "The switches"). Its outcome stands: this RDR does
not reopen it, and Phase 0 step 2's recheck of RDR-097 end states is recorded here as a finding about those runs. The
port of the 2000 paper's values (RDR-097 P7) is not in scope: of its four values only V12^4 = 2 was run, it did not stop
the runaway, and δz is a rate that cannot change a unique fixed point. A change to the kit, if one is found, goes
through its own RDR.

## Context

### Background

The circuit has several stable end states for some stimuli, so runs are made from rest and from three probe starts
(RDR-097 "Start rule"). A rest-tier result uses the run from rest; a robust-tier result also needs at least two of the
counting probe starts. Every probe start so far has stayed in the spread state on Fig 4 (S1 near 0.2), whatever the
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
  that rate by about e^13, far above rounding.
- The symmetric state is unstable on Fig 4 under the printed and symmetrised kernels (Gap 3).
- W- as printed saturates eq 19; W- times 0.2 changes the regime on Fig 4 (Gap 4).
- Attention's printed direct term into layer 2/3 is at most 0.054, and the line sits just below threshold without it
  (Gap 5).

### Critical Assumptions

- A1: a perturbation test over 3000 time units separates stable states from saddles with e-fold times up to about 1000.
  A slower unstable mode would pass as stable. Checked in Phase 0 step 1 against the one known saddle.
- A2: the text's W- ("a little stronger" than W+, whose bar tops at 0.6) corresponds to a peak W- of about 0.6 to 1.0,
  that is W- times 0.15 to 0.25. This is a reading, not a printed value.
- A3: the RDR-097 measures, thresholds and start rule remain the right test. They are reused so the two RDRs' results
  compare directly.

## Proposed Solution

### Approach

Fix the method first, then screen. Phase 0 adds a stability check and validates it, rechecks the RDR-097 runs nearest
a bar, and runs the attention control. Phase 1 screens the text's W- and the combined levers on Figs 4 and 5. Phase 2
confirms any admitted setting on all calibration stimuli and reads the guard. Every threshold and outcome is declared
here, before any run.

### Technical Design

New switch in the copy, off by default: `wMinusScale`, one factor on every tap of V1's and V2's W- kernels (eq 19); 1
leaves them as printed. With it at 1, every readout must equal the committed RDR-097 records exactly.

Stability check (`Rdr098Stability`). Input: a saved end state, its stimulus, setting and attention peak. It makes three
continuations of 3000 time units from that state, each with the same integrator and step as the run:

- C0, unperturbed;
- C+, the end state plus a row-symmetric perturbation;
- C-, the end state plus a row-antisymmetric perturbation (row r and row 11 - r get opposite signs).

Each perturbation is seeded (seed 98000 for C+, 98001 for C-), drawn uniformly per state variable, mirrored as stated,
and scaled so its largest entry is 1e-6; a variable bounded below by 0 is not pushed below 0. Let d(t) be the largest
absolute difference between the continuation's state and the end state. The verdict is:

- stable: in C0 the largest rate at the end is at or below 1e-7 and every readout moved by less than 1e-4, and in C+
  and C- d(3000) is at most 0.1 times d(0);
- unstable: in C0 any readout moved by 1e-4 or more, or in C+ or C- d(3000) is at least 10 times d(0);
- undecided: neither.

A measure counts as met at a tier only when every end state it reads is stable. Undecided counts as not met.

Measures, thresholds, start rule, tiers and the modulation check are RDR-097's (Technical Design there), with one
addition for diagnosis only: N, the signed horizontal-plane z and the signed vertical-plane z at cells 44 to 46, row
mean, so the paper's negative values in Fig 4c can be compared with the copy's.

Support classes for a setting, recorded with every result:

- printed: every factor is 1, or a value one of the papers prints (V2 T+ 1.0, as RDR-097's Phase 1 reading records);
- text reading: W- times 0.15, 0.2 or 0.25, with every other factor printed;
- outside: anything else, including every combination in Phase 1 step 2.

### Decision Rationale

Gap 2 comes first because it can change what every other result means. The text's W- is screened on its own before
the combinations because it is the one lever with support in the papers' own words, and the audit's single run shows it
acts on all three spread and asymmetry measures. The combinations are kept to four (two V1 levers, with and without
symmetrised W, each on V2 T+ 0.8) because RDR-097 found these are the levers that move each defect; a full factorial
over its twelve settings would be hundreds of runs with no stated question behind most of them.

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

- The check's thresholds are wrong: validated in Phase 0 step 1 against a known saddle and a known stable state before
  anything is scored.
- A slow unstable mode passes as stable (A1): reported as a limit; any admitted setting is continued a further 10000
  units in Phase 2.

### Failure Modes

- Phase 0 step 1 fails either control: stop, fix the check, re-run step 1. No Phase 1 run is scored until it passes.
- The recheck in Phase 0 step 2 finds RDR-097 rest states unstable: recorded as a finding about RDR-097's runs; RDR-097
  is not reopened.

## Implementation Plan

### Prerequisites

RDR-097 closed (done). The copy and `Rdr097*` harness at lamina develop.

### Minimum Viable Validation

Phase 0 step 1: the check calls the known saddle unstable and the zero state stable.

### Phase 0: The stability check, the recheck and the attention control

1. Add `wMinusScale` and `Rdr098Stability`, with tests: `wMinusScale` 1 reproduces RDR-097 records exactly; the check
   calls RDR-097's `p2-symw` Fig 4 rest end state unstable and the blank, no-attention zero state stable. If either
   control fails, stop here.
2. Recheck the rest end states of the printed model and of RDR-097's V2 T+ 0.8, 0.9 and 1.0 and H_V2 0.7 and 0.8 on
   FIG4 and FIG5 with attention on (12 checks, no new runs). Report each verdict next to its RDR-097 measures.
3. Attention control, printed circuit: the blank stimulus at peak 0.02, from rest, with the modulation check and the
   stability check (1 run).
4. Attention diagnosis from the audit: Fig 4 with V21 = 0 and H_V1 scale 0, attention 0.02 and attention 0, from rest
   (2 runs). Report mid-line z and the difference.

### Phase 1: Screen on Figs 4 and 5

Each setting runs FIG4, FIG4_ATT_OFF, FIG5 and FIG5_ATT_OFF from rest and from starts 1 to 3 (16 runs), at the printed
peak 0.02. Each of the four rest end states gets the stability check. A setting is admitted to Phase 2 when it meets S1,
S2, R1 and R2 at the rest tier on both figures with every read end state stable.

1. Text's W-: `wMinusScale` 0.15, 0.2, 0.25, and 0.5 as a bracket between the text and the print (64 runs).
2. Combinations, all with V2 T+ 0.8: (a) V1 T+ 1.25; (b) H_V1 0.7; (c) V1 T+ 1.25 and symmetrised W; (d) H_V1 0.7 and
   symmetrised W (64 runs).
3. Conditional: each step 1 scale that meets S1 and S2 at the rest tier but not R1 or R2 is run again with symmetrised
   W (up to 64 runs).

### Phase 2: Confirmation and outcome

Each admitted setting runs on all 11 calibration stimuli from rest and starts 1 to 3 (44 runs; Figs 4 and 5 already
run, so 28 new), with the stability check on every end state, the modulation check (blank, peak 0.02), and one extra
10000-unit continuation of its Fig 4 and Fig 5 rest end states. The RDR closes with the first outcome that applies:

- O1, reproduced within a reading of the papers: a setting of support class printed or text reading meets S1, S2, R1,
  R2, G4(a), G5(a) and G5(b) at the robust tier and preserves the guard.
- O1r: as O1 at the rest tier only.
- O2, reproduced outside the papers: as O1 or O1r, with a setting of support class outside.
- O3, spread and symmetry closed, attention not: a setting meets S1, S2, R1 and R2 (tier named) and preserves the
  guard, but not all of G4(a), G5(a) and G5(b).
- O4, not found: none of the above.

Every outcome record lists the setting, support class, tier, stability verdicts, N, Fig 1c's values, Phase 0 steps 2
to 4, and the modulation-check result at 0.02. Nothing is adopted into the kit here.

### Day 2 Operations

None. The copy and harness are test code.

### New Dependencies

None.

## Test Plan

- `wMinusScale` at 1 equals RDR-097 records exactly (inertness test, as RDR-097's).
- `Rdr098Stability` on the known saddle and the zero state (Phase 0 step 1).
- `Rdr098Stability` is deterministic: two calls on one end state give identical verdicts and d(t).
- The perturbations are exactly row-symmetric and row-antisymmetric, largest entry 1e-6.

## Validation

### Testing Strategy

Unit tests for the switch and the check run in the default suite; figure runs are tagged slow and go through
`lab-remote`.

### Performance Expectations

Phase 0 makes 3 runs and 15 stability checks. Phase 1 makes 128 to 192 runs and 32 to 48 stability checks, each of
three 3000-unit continuations. Phase 2 adds 28 runs and 44 checks per admitted setting. RDR-097's 195 runs took a few hours on `lab-m`.

## Finalization Gate

### Contradiction Check

The measures, thresholds and start rule are RDR-097's; the only new criterion is the stability verdict, which can only
withhold a met measure, never grant one.

### Assumption Verification

A1 is tested in Phase 0 step 1 on one saddle only; a slower saddle is the stated limit. A2 is a reading, recorded as the
support class. A3 is a choice for comparability.

### Scope Verification

In scope: Gaps 1 to 5 on Figs 4 and 5, the guard on Figs 1 and 3. Out of scope: Fig 1c's level miss (reported, not
targeted), the 2000 paper's values, kit changes.

### Cross-Cutting Concerns

The stability check applies to any future LAMINART result; if it validates, later RDRs should use it in place of the
rate rule.

### Proportionality

Five gaps, three phases, up to about 250 runs. Phase 1 step 3 is conditional.

## References

- Raizada, R. D. S. and Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2. Visual
  Cognition 8, 431-466.
- Grossberg, S. and Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in the
  laminar circuits of primary visual cortex. Vision Research 40, 1413-1432.
- RDR-097, its ledger and post-mortem; `docs/laminart/audit/` and T2 `dyad_rdr/097-implementation-audit`.

## Revision History

- 2026-12-08: Draft, from RDR-097's close (ART-uqjn).
