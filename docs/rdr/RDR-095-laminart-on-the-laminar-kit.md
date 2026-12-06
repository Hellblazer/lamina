---
title: "LAMINART on the laminar kit: a second paper, two areas, and the kit changes it forces"
id: RDR-095
type: Architecture
status: draft
priority: high
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-06
accepted_date:
related_issues: [ART-q1c2.2, ART-q1c2, ART-q1c2.1]
---

# RDR-095: LAMINART on the laminar kit: a second paper, two areas, and the kit changes it forces

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template. Write for a smart reader who
> may not know the jargon; define terms on first use; simplified, never
> simplistic.

## Problem Statement

RDR-093 built a laminar cortical library (the kit: one role kernel per cortical layer, term records, pathway
records, modules) and proved it on one paper, cARTWORD (Grossberg & Kazerounian 2011). One paper does not show
that the kit is general. cARTWORD has one area, a one-dimensional cell index, no orientation, no spatial
kernel, and no connection between areas. RDR-094 tests the kit on LIST PARSE and on list-chunk selectivity.
This RDR is the second, independent test: it ports a LAMINART circuit, the laminar model of visual cortex
(Grossberg & Raizada 2000; Raizada & Grossberg 2003), onto the same kit.

LAMINART models two visual areas, V1 and V2. Each area has layers 6, 4 and 2/3. A layer is a sheet of cells
at one depth of cortex: layer 6 sends feedback, layer 4 receives input, and layer 2/3 groups what layer 4
delivers. Its cells are indexed by position, orientation and, for the feedback paths, by area. The paper puts
grouping (collinear facilitation), orientation contrast (a bar that differs from its surround) and attention
(a top-down Gaussian that flows along a contour) in one circuit. Those three effects need what cARTWORD
lacks: a two-dimensional spatial kernel, an orientation axis, and a second area.

The paper is chosen for three reasons. It prints its equations 1 to 23 and its parameters for every layer
(research 1, T2 `dyad_rdr/095-research-1`). Its figures are cross-sections and bar charts that can be digitized
as cARTWORD's were. And it uses pathways cARTWORD does not: attention into layer 6 and into layer 2/3, a
second area, and oriented filters at the input.

The question this RDR answers is what the kit must gain to hold LAMINART, and whether the gain is one
mechanism that serves LIST PARSE too. RDR-094 and this RDR were designed together. Every kit change either
RDR needs is recorded in T2 `dyad_rdr/kit-codesign-094-095` as its own record before it enters a design here.
Settled changes are listed in "Kit changes" below.

### Enumerated gaps to close

#### Gap 1: The kit cannot express a population's connections to its neighbours

Eqs 17, 19, 20 and 21 sum a population's signal over a set of neighbouring cells, weighted by a kernel: the
off-surround W+ and W- (layer 4), the bipole H (layer 2/3 excitation) and the orientation mixing T (layer 2/3
inhibition). The kit has one weighted sum over sparse rows, WeightedSum (cARTWORD eqs 13 and 17), and a
total-minus-own surround. It has no gated form of the weighted sum, and it cannot build its rows from a lattice
description. Until it has
one, none of the four equations can be written term by term.

#### Gap 2: The kit has one area and one flat cell index

The kit indexes cells by one number, and it builds one area per module. LAMINART needs cells indexed by
(row, column, orientation), a kernel that depends on that index, and two areas with a connection between them
(eqs 14, 22, 23). Cells are not interchangeable in the paper: the bipole kernel depends on relative position
and orientation.

#### Gap 3: The kit's shunt has one form, and two printed equations need another

The kit's population rate is -decay x + (ceiling - x) P - (x + floor) Q. Eq 19 (layer 4 interneurons) and eq 21
(layer 2/3 interneurons) are additive in their drive: their drive term has no (1 - x) factor. Writing them as
the kit's shunt would change the equation, which the fidelity rule forbids (RDR-031 precedent, adopted by
RDR-093).

#### Gap 4: Nothing beyond cARTWORD has been reproduced on the kit

RDR-093's claim is one paper. The second paper's figures (Figs 1b, 3, 4c, 5c) test grouping, orientation contrast
and attention flow. A port that reproduces cARTWORD but fails LAMINART would show the kit is cARTWORD-shaped.
This gap is closed only by gates on digitized figures.

#### Gap 5: The layer 6 to layer 4 path is called modulatory in the text and driving in the equation

Fig 4's caption calls the path from layer 6 to layer 4 a "modulatory on-center off-surround" path. Eq 17 writes
it as a driving term, (1 - y)(C + eta+ x), with no gate on the target. cARTWORD's top-down path (eq 13) is
modulatory by an explicit H gate. The port follows the equation (the fidelity rule). The modulatory reading is a
labelled alternative, and the figures decide between them (research 3, R3).

## Relationship to Prior RDRs

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-093 (closed; laminar kit, proven on cARTWORD) | Origin | Created the kit this RDR extends. Its rationale (one kernel per role, no branch on circuit, term-by-term fidelity) still holds and is adopted. Its Gap 3 ("role kernels branch on nothing") is a constraint on every kit change here. Its post-mortem asks for readings to be labelled and a held-out set named before selection: done in research 3. |
| RDR-094 (draft; LIST PARSE on the kit) | Adjacent draft | Co-designed. The two RDRs share one kit. Every kit change is recorded in `dyad_rdr/kit-codesign-094-095` with a view from the other session (see Kit changes). Neither RDR may specify a circuit-specific branch in a role kernel. |
| ART RDR-014 (closed; composable LAMINART engine) | Lesson | A general engine built before any paper was reproduced (its own note). Here only the paper ported gets built; area two and the edge list enter as K52 when needed. |
| ART survey (T2 `ART_seminar/art-laminar-code-survey`) | Lesson | Lessons only, applied in research 4: modulation as a term not a multiply, one citation per constant, no layer-4-reads-previous-layer-6 step, gates that drive production code. ART is frozen; nothing is copied. |
| RDR-031 (ART; ODE fidelity) | Precedent | Solver tests drive the production class, the step matches the cited ODE term by term, the gate matches a paper figure. Adopted unchanged. |

Searched: `docs/rdr` (dyad, 093 and 094), ART `docs/rdr` for LAMINART and laminar circuits, T3 for LAMINART and
Raizada & Grossberg (research 1). No prior RDR in dyad covers LAMINART.

## Context

### Background

LAMINART is the laminar circuit of Grossberg's visual model. The paper used here is Raizada & Grossberg
(T3 copy dated 2001; the journal version is Cerebral Cortex, 2003; citation from memory, verify before
acceptance). It extends Grossberg & Raizada (2000), which is not in T3. The kernels the paper uses were grown in
a developmental model (Grossberg & Williamson 2000) and are not printed as formulas. They are shown as images in
Figs 7 and 8.

The paper's simulations do not learn. Its kernels are fixed values and its layer 2/3 inhibitory weights are
printed as equilibrium values (research 1).

### Technical Environment

dyad, package `com.hellblazer.lamina.cortical`, Java 24, FP32 only. Kit: `kernel`, `pathway` (Term sealed
interface, TermSet flattening by kind, Surround, FactoredMasking), `layer` (Layer6, Layer4, Layer23, Shunt),
`module` (CorticalModule, AreaPair, Projection), and `cartword` (CartwordCircuit, the reference for the
parametric assembly). Heavy runs go through `lab-remote`. Figures are read from T3 text and captions; page
images are rendered only into the session scratchpad, for transcription checks.

## Research Findings

### Investigation

Four research rounds are in T2 `dyad_rdr`:
- `095-research-1`: independent transcription of eqs 1 to 23, the parameters, and the text-versus-equation
  finding on layer 6 to 4 (evidence classes M, T, I defined there).
- `095-research-2`: inventory of what the kit already expresses against each equation, and the six gaps.
- `095-research-3`: figures and quantities, the gate list G1 to G5, the held-out set, and the readings.
- `095-research-4`: ART survey lessons applied and rejected.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| Raizada & Grossberg, T3 copy | Yes (text, via T3; not PDF) | Eqs 1-23 printed; parameters printed for LGN, simple cells, layer 6, layer 4, layer 2/3, V2; kernels and H only as figures. |
| Kit (dyad src) | Yes (read-only) | Term kinds, Shunt form, Layer6/4/23 shapes, Projection, FactoredMasking (research 2). |
| ART survey | Yes (T2 record, not re-checked against file:line) | Lessons only. |

### Key Discoveries

Each finding carries its evidence class. Verified means a run confirmed it. Documented means the paper or the
source states it. Assumed means it awaits Phase 0.

- Documented: the paper's equations are term by term expressible in the kit's record forms except for three
  things: a neighbour-sum with a kernel (eqs 17, 19, 20, 21), an additive population form (eqs 19, 21), and a
  second area with a feedback edge (eqs 14, 22, 23). Research 2.
- Documented: eq 3 contains a typo (the T3 text prints (q - i)^2 where the Gaussian needs (q - j)^2). The
  correct form is used; class I.
- Documented: the paper's time constants run from delta_m = 0.01875 and delta_z = 0.0125 (fastest) to
  delta_s = 2.5 (slowest). The fastest rate bound under explicit Euler is estimated at about 0.003 to 0.005 (K2
  view). Assumed until Phase 0 measures it.
- Documented: the layer 6 to 4 path is driving in eq 17 and modulatory in the Fig 4 caption (Gap 5).
- Documented: the paper's W and H kernels are images. Their scale and shape are readings (R1, R2), class I.

### Critical Assumptions

- [ ] The kernel values in Figs 7 and 8 can be recovered by digitizing, to a sigma small enough to test the figures.
  - **Status**: Unverified
  - **Method**: Spike (Phase 0 digitizing and a kernel-sensitivity run)
- [ ] The explicit Euler step bound, with one global dt, stays above the paper's needed step for every population (K2).
  - **Status**: Unverified
  - **Method**: Spike (rate times dt on the paper's populations at the printed parameters)
- [ ] The sparse-row shape (K3) with a kernel generator or explicit rows serves both LIST PARSE and LAMINART.
  - **Status**: Unverified (agreed on paper in K3 revision 2 and the 095 view; not run)
  - **Method**: Docs Only (kit-K3 view written; 094 has not answered)
- [ ] The additive form (K51) at e = 1 reproduces the current cARTWORD gates bit for bit.
  - **Status**: Unverified
  - **Method**: Spike (equivalence test, Phase 1)

## Proposed Solution

### Approach

Phase 0 is measurement, with no production code: check the page images for eq 3, eq 8 (sigma2), the T matrix
layout and the figure parameters; digitize Figs 1b, 3, 4c and 5c with a stated sigma; digitize the kernel
images of Figs 7 and 8 at a stated sigma; and measure rate times dt on the paper's populations.

Phase 1 adds the kit changes that are settled in the co-design record (K50, an extension of WeightedSum built
from a sparse description with a gated variant, with lattice geometry, K51 additive form as a Shunt flag, K52 edge list). Each change ships with an equivalence test against
cARTWORD's gates and against a dense reference.

Phase 2 builds one area (V1) on the kit at a reduced lattice and compares the FP32 production step with an FP64
copy of the same equations.

Phase 3 builds V1 and V2, and gates G1 and G3 (calibration) and G4 and G5 (held out) on the digitized figures.

Phase 4 reports every miss as a finding, with the readings in force. Readings are not tuned after the held-out
gates are read.

### Technical Design

The circuit is two modules. Each module has a layer 6 population, a layer 4 population (with its interneurons
m), and a layer 2/3 population (with its interneurons s), over one lattice of (row, column, orientation).
The stimulus front end (eqs 1 to 12, a 2D filter and a rectifier) writes the input buffer and is not part of the
kit (K53).

Terms, with the kit kind each one uses:
- Layer 6 (eq 14): driving terms C (Linear), phi F(z) (Rectified with Gamma = 0.2), V21 x of V2 (Linear, from
  the other area's buffer), and att (Linear, from the input buffer). Shunt: delta_C = 0.25, decay 1, ceiling 1, floor 0,
  time scale delta_C.
- Layer 4 (eqs 17, 18): drives C (Linear) and eta+ x (Linear, same module, layer 6 slab). Inhibition: f of the neighbour sum
  W+ m (WeightedSum over the W+ rows, K50, then Hill with mu = 2, nu = 1.1, n = 6). Time scale delta_C = 0.25.
- Layer 4 interneurons m (eq 19): additive drive eta- x and the gated neighbour sum m f(W- m) (gated WeightedSum over the W- rows, K50, K51 form, e = 0).
  Time scale delta_m = 0.01875.
- Layer 2/3 pyramids z (eq 20): drive lambda [y]+ (Rectified), bipole sum H F(z) (WeightedSum over the bipole rows, K50), att
  (Linear). Inhibition (z + psi) sum T+ s (gated WeightedSum over the orientation rows, K50, floor psi = 0.5). Time scale delta_z = 0.0125.
- Layer 2/3 interneurons s (eq 21): additive drive (bipole sum H F(z) plus a_inhib att) and s T- s (gated WeightedSum over the orientation rows, K50).
  K51 form, e = 0. Time scale delta_s = 2.5.
- Area 2 (eqs 22, 23): the same, with V12^6 F(z) and V12^4 F(z) from area 1 (K52 edges, V12^6 = 1, V12^4 = 5), and the longer
  bipole rows (H_V2) and T+ scaled by 0.625.

Projection between areas is a list of edges (K52). The cARTWORD projection is a list of its own edges, kept
through a thin wrapper so cARTWORD's gates run unchanged.

**Code guidance**:

- Each constant in the parameter record cites its equation and page, or its class (I, T) when it is a reading.
  No default constant.
- Kernels enter as data (sparse rows, K3), never as formulas typed in code, until a kernel is shown to be a
  formula (Phase 0).
- The hot loop does not branch on the population's role or on the circuit. Gated and ungated forms are separate
  term kinds (K50), the population form is a data flag (K51).

Illustrative only, verify during implementation:

```text
Module(area, lattice, populations, edges, readings)
step(dt): phase A reductions (neighbour sums per kind); phase B cell updates, one per population
```

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Neighbour-sum term (K50) | `pathway.WeightedSum`, `pathway.Rows`, `pathway.FactoredMasking` | Extend: build Rows from a sparse description, and add a gated variant as a second kind. FactoredMasking stays for masking inhibition, which is dense over chunk pairs (K3 revision 2). |
| Lattice geometry | none (1D cell index) | Extend: a parameter record; 1D is the degenerate lattice. |
| Additive population form (K51) | `layer.Shunt` | Extend: a data flag e; e = 1 is today's form, bit for bit. |
| Inter-area edges (K52) | `pathway.Projection` in `module` | Replace the two methods with an edge list; keep the two-method form as a wrapper for cARTWORD. |
| Input front end | none | New, outside the kit (K53). |
| Layers 6, 4, 2/3 | `layer.Layer6`, `Layer4`, `Layer23` | Reuse. |
| Fidelity harness | `OdeFidelityChecker` (ART, copied into dyad) | Reuse the pattern; drive the production step. |

### Decision Rationale

The kit has to grow in one place, so that LIST PARSE and LAMINART extend the same mechanism. A neighbour sum over
sparse rows covers chunk membership (LIST PARSE, cARTWORD) and spatial kernels (LAMINART) with one table
shape. The additive form is one data flag, which keeps role kernels free of branches. Inter-area wiring as an
edge list keeps the kit from growing a method per paper.

## Alternatives Considered

### Alternative 1: A LAMINART-specific class with its own kernels

**Description**: write the LAMINART circuit as its own classes, the way ART did.

**Pros**:

- No change to the kit, so no cARTWORD or LIST PARSE risk.

**Cons**:

- The ART survey shows this pattern produced the duplication the kit was built to remove (survey failures 9 and 15).

**Reason for rejection**: it would make the kit a cARTWORD library, which is the gap this RDR tests.

### Alternative 2: A general graph engine that takes any circuit description

**Description**: one engine reads a description of populations and edges and runs it.

**Pros**:

- Any paper could be expressed without code.

**Cons**:

- RDR-014's own lesson: a general engine built before a paper works costs more than it saves, and it hides the equations.

**Reason for rejection**: the fidelity rule needs the equations in code, term by term. A description layer may come later, after two papers run.

### Briefly Rejected

- **Dropping the layer 6 to 4 gate question**: Gap 5 needs an answer from the figures, not a choice by reading.
- **Porting only the bottom-up half**: the attention figures (4c, 5c) need the feedback path.

## Trade-offs

### Consequences

- The kit gains a neighbour sum, a lattice geometry and an edge list. Every cARTWORD gate must still pass, which is the equivalence test.
- The step bound with one global dt is set by the fastest population. The 200-fold time-scale spread means the slow populations take many more steps than they need. This costs speed, not accuracy.
- Kernels are readings until digitized. Their scale is calibrated on Figs 1b and 3, so a good fit on those is not a prediction.

### Risks and Mitigations

- **Risk**: the kernels cannot be digitized to a useful sigma from the page images.
  **Mitigation**: state the kernel as a reading, calibrate on Figs 1b and 3, and report 4c and 5c as the test. A failure there is a finding.
- **Risk**: the layer 6 to 4 path gives the wrong answer in one of its two readings.
  **Mitigation**: both readings are built; the figures choose; the choice is recorded with the figure data.
- **Risk**: 094 does not accept the sparse-row shape.
  **Mitigation**: K3 is open; neither RDR implements K50 until both views are in.

### Failure Modes

Visible: a figure gate fails with the reading in force printed beside it. Silent: a kernel reading changes the
output without changing a test; the mitigation is that every reading is a named parameter and the gate prints
the parameter set. Diagnosis: the gate report lists readings, sigmas and the step bound.

## Implementation Plan

### Prerequisites

- [ ] Kit changes K50 to K52 settled in `dyad_rdr/kit-codesign-094-095` (owner record and 094 view, neither conflicting)
- [ ] Phase 0 measurements done and recorded in T2 `dyad_rdr/095-phase0`

### Minimum Viable Validation

Figure G1 (Fig 1b, grouping hump heights and inter-bar filling) reproduced by the production circuit at the
calibrated readings, with the digitizing sigma stated and the held-out figures (4c, 5c) reported unchanged by
calibration.

### Phase 0: Measurement (no production code)

#### Step 1: Page-image check

Render Figs 1 to 8 and the equations' page into the session scratchpad. Check eq 3's index, eq 8's sigma2, the
T matrix layout, and the grid size the simulations used (not printed in the extraction).

#### Step 2: Digitize

Digitize Figs 1b, 3, 4c and 5c and the kernel images of Figs 7 and 8, each with a stated sigma. Gate values are
digitized, never read by eye (RDR-093 lesson).

#### Step 3: Stiffness

Measure the rate times dt bound for each population at the printed parameters on an FP64 copy of the equations.
Set the global dt from the measured bound.

### Phase 1: Kit changes, test first

#### Step 1: K51 flag on Shunt

Add the flag e. Test: at e = 1 every cARTWORD gate unchanged (bit for bit). Test: at e = 0 the equation matches eq 19 and eq 21 term by term (fidelity test, production class).

#### Step 2: K50 WeightedSum from a sparse description, and lattice geometry

Build Rows from a sparse description (row start, nonzero source index, weight) and add the gated variant. Test: a dense reference matrix product on a small lattice, equal within the FP32 bound. Test: cARTWORD's eqs 13 and 17 give bit-identical results when Rows is built from the sparse form of the same matrix (same nonzeros, same column order).

#### Step 3: K52 edge list

Replace Projection's methods with an edge list and a wrapper. Test: cARTWORD gates unchanged.

### Phase 2: One area, FP32 against FP64

Build V1 (layers 6, 4, 2/3, interneurons) on the kit at the reduced lattice. Test: production step against an FP64 copy within the bound measured in Phase 0. Fidelity mutations: flip eq 17's sign, drop the (1 - y) factor, and check the test fails.

### Phase 3: Two areas, figure gates

Add V2 and the edges. Gate G1 and G3 (calibration figures). Gate G4 and G5 (held out). Gate report prints readings and sigmas.

### Phase 4: Report

Record every miss as a finding. Record the layer 6 to 4 reading that the figures chose. No tuning after the held-out gates are read.

### Day 2 Operations

Not applicable: no persistent resource is created. Kernels are data files, versioned with the code.

### New Dependencies

None.

## Test Plan

- **Scenario**: a kit term with a literal kernel on a 3-cell lattice — **Verify**: equals the dense product, within the FP32 bound.
- **Scenario**: the additive form (e = 0) on eq 21 with fixed inputs — **Verify**: the equilibrium equals the printed equilibrium form.
- **Scenario**: the cARTWORD gates with the kit changes in place — **Verify**: unchanged results at e = 1 and at the edge-list wrapper.
- **Scenario**: figure G1 at calibrated readings — **Verify**: the hump heights match the digitized values within the stated sigma.
- **Scenario**: figures G4 and G5 with calibrated readings, no retuning — **Verify**: result reported, pass or fail, with the readings printed.
- **Scenario**: the layer 6 to 4 alternative (R3) — **Verify**: both readings run on Figs 4c and 5c; the choice is recorded with the figure data.

## Validation

### Testing Strategy

1. **Scenario**: Phase 1 equivalence tests (above).
   **Expected**: all pass; cARTWORD unchanged.
2. **Scenario**: Phase 2 FP32 against FP64.
   **Expected**: within the Phase 0 bound.
3. **Scenario**: Phase 3 figure gates G1, G3 (calibrated) and G4, G5 (held out).
   **Expected**: each gate has a digitized value and a stated sigma; misses are reported as findings.

### Performance Expectations

Not measured yet. The step bound from Phase 0 sets the number of steps. Speed is reported after Phase 3, at the
paper's lattice, and compared with the kit's cARTWORD step on a per-cell basis. No speed target is set in this
RDR (RDR-093 lesson: the 1.2x bar was set before measurement and was replaced).

## Kit changes

Each change is one T2 record in `dyad_rdr`, named `kit-K<n>-<slug>`, with a view record from the other session.
This RDR owns K50 to K53. RDR-094 owns K1 to K49. The records are the source of truth; this list is a pointer.

| Entry | Owner | What | 095 status | 094 view |
| --- | --- | --- | --- | --- |
| K1 per-cell signal coefficient (revision 2: Hill only) | 094 | per-cell coefficient on the plain Hill kind | 095 view revision 2: neutral | neutral (094 revision 2) |
| K2 per-population time step (revision 2: option a) | 094 | global dt; options b and c deferred | 095 view revision 2: neutral, rate times dt corrected to about 46 | settled, no kit change |
| K3 parametric assembly (revision 2: sparse rows) | 094 | sparse rows, lattice geometry as parameters; masking stays factored | 095 view revision 2: serves | serves (revision 2) |
| K4 synapse state and learning (revision 2: value stride) | 094 | frozen-weight layout, value stride proposed | 095 view revision 2: neutral, stride agreed | neutral (revision 2) |
| K50 WeightedSum from sparse rows, with gated variant | 095 | kernel sums over a lattice | revision 2 (premise corrected); 094 view: serves, with the premise correction and the FactoredMasking condition, both accepted | serves |
| K51 additive population form (Shunt flag e) | 095 | eqs 19 and 21 without (1 - x) | owner record; e = 1 is bit-exact | neutral (LIST PARSE has no additive population) |
| K52 inter-area edge list | 095 | edges replace two methods | owner record; 094 asks that intra-module edges use the same record | neutral, wrapper agreed |
| K53 front end outside the kit | 095 | no kit change; input module | owner record; no change | neutral, agreed |

Settled means both the owner record and the other session's view exist and the view is not "conflicts".
All eight entries that this RDR relies on (K1 to K4 as they bear on LAMINART, and K50 to K53) have an owner
record and a view from the other session, and none of the views is "conflicts". K2 is settled with no kit change.
K1 to K4 are settled on revision 2 of both records. The gate can therefore check that these entries are settled.
K52's view asks that intra-module edges use the same record as inter-module edges; the owner record carries that
as a requirement, and the 094 view is neutral, so it is not a blocking conflict.

## Finalization Gate

> Complete each item with a written response before
> marking this RDR as **Accepted**. Written responses
> prevent rubber-stamping and produce a review record.

### Contradiction Check

The Problem Statement says the port follows the equations (Gap 5). The Fig 4 caption calls the layer 6 to 4 path
modulatory. The design builds the equation form and keeps the modulatory form as a labelled alternative, so no
design choice contradicts the findings. The step-size reading (one global dt) is a claim about the stiffness
measured in Phase 0, not yet measured; it is recorded as Assumed.

### Assumption Verification

Four Critical Assumptions, all Unverified (listed above). They are verified in Phase 0 and Phase 1, before
implementation of the affected phase.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| Term kinds, TermSet flattening, Shunt, Layer6/4/23 | dyad kit (own code) | Source Search (research 2) |
| OdeFidelityChecker | dyad (ART-derived pattern) | Source Search (kit-K1 view notes) |

### Scope Verification

The Minimum Viable Validation (G1 on Fig 1b) is in scope for Phase 3 and cannot be deferred. Its failure would be
a finding, not a deferral.

### Cross-Cutting Concerns

- **Versioning**: the kit changes are versioned with RDR-094's, through the shared record.
- **Build tool compatibility**: Maven, no new plugin.
- **Licensing**: AGPL header on new source files (repo convention). No third-party code.
- **Deployment model**: N/A (library).
- **IDE compatibility**: N/A.
- **Incremental adoption**: the kit changes land once, with cARTWORD's gates as the first test.
- **Secret/credential lifecycle**: N/A.
- **Memory management**: the lattice and sparse rows are allocated at construction; the step allocates nothing (hot-loop contract, RDR-093).

### Proportionality

The RDR is long because it carries a kit change set that both RDRs must agree on. The Relationship and Alternatives
sections can be trimmed at accept if the co-design record carries the detail.

## References

- Raizada, R. D. S., & Grossberg, S. (2003). Context-sensitive binding by the laminar circuits of V1 and V2. Cerebral Cortex. (T3 copy dated 2001, titled the same; verify the journal citation before acceptance.)
- Grossberg, S., & Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in the laminar circuits of primary visual cortex. Vision Research, 40, 1413-1432. (Cited in the T3 text; not in T3.)
- Grossberg, S., & Williamson, J. R. (2000). Developmental model whose kernels are used here. (Cited; not in T3.)
- Grossberg, S., & Kazerounian, S. (2011). cARTWORD. (RDR-093.)
- Grossberg, S. (2021). A canonical laminar neocortical circuit whose bottom-up, horizontal and top-down pathways control attention, learning and prediction (T3 aaf64acf). Source of the "modulatory" wording in Gap 5, not of the equations.
- T2 `dyad_rdr/095-research-1` to `095-research-4`; T2 `dyad_rdr/kit-codesign-094-095` and the kit records K1 to K4, K50 to K53 and their views.
- RDR-093 and its post-mortem; RDR-094.

## Revision History

- 2026-12-06: drafted (create stage).
- 2026-12-06: revised after 094's views on K50 to K53 and revision 2 of K1 to K4. Premise of K50 corrected to an extension of WeightedSum; K3 masking claim corrected; K2 rate times dt corrected in the 095 view. Gate not yet run.
- 2026-12-06: revised after 094's views on K50 to K53 and revision 2 of K1 to K4. Premise of K50 corrected to an extension of WeightedSum; K3 masking claim corrected; K2 rate times dt corrected in the 095 view. Gate not yet run.
