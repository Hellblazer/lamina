---
title: "LAMINART on the laminar kit: a second paper, two areas, and the kit changes it forces"
id: RDR-095
type: Architecture
status: closed
closed_date: 2026-12-07
priority: high
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-06
accepted_date: 2026-12-06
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
that the kit is general. cARTWORD has one area, one dimension of cell index, no orientation and no spatial
kernel. RDR-094 tests the kit on LIST PARSE and list-chunk selectivity. This RDR is the second, independent test:
it ports a LAMINART circuit (Raizada & Grossberg 2001), the laminar model of visual
cortex, onto the same kit.

LAMINART models two visual areas, V1 and V2. Each area has layers 6, 4 and 2/3. A layer is a sheet of cells at
one depth of cortex: layer 6 sends feedback, layer 4 receives input, and layer 2/3 groups what layer 4 delivers.
The paper puts grouping (collinear facilitation), orientation contrast (a bar that differs from its surround) and
attention (a top-down Gaussian that flows along a contour) in one circuit. Those effects need what cARTWORD lacks:
a two-dimensional spatial kernel, an orientation axis, and a second area.

The paper is chosen for three reasons. It prints its equations 1 to 23 and its parameters for every layer
(research 1, T2 `dyad_rdr/095-research-1`). Its figures are cross-sections and bar charts that can be digitized the
way cARTWORD's were. It uses pathways cARTWORD does not: attention into layer 6 and into layer 2/3, a second area,
and oriented filters at the input.

The question is what the kit must gain to hold LAMINART, and whether that gain is one mechanism that LIST PARSE
shares. RDR-094 and this RDR were designed together. Every kit change either needs is recorded in T2
`dyad_rdr/kit-codesign-094-095` as its own record before it enters a design here. The current status of each is
in "Kit changes" below.

### Enumerated gaps to close

#### Gap 1: The kit cannot build a weighted sum over a lattice from a description, and layer 4 cannot take an inhibition sum

The kit has one weighted sum over sparse rows, WeightedSum, used by cARTWORD (eqs 13 and 17). It builds its rows
from a dense matrix only, and nothing ties them to a lattice of positions and orientations. The inhibition in
eqs 17, 19, 20 and 21 is a weighted sum over neighbouring cells, passed through a Hill function where the paper
prints one (eqs 16, 17, 19). Layer 4 takes one off-surround only, so it cannot carry eq 17's inhibition; Layer 2/3
takes a list. The own-state factors in eqs 19 to 21 need no new kind: the kit's shunt already multiplies the
inhibition by (x + floor). Gap 1 is closed by K50 (building rows from a description) and by building the layer 4
pyramids at equilibrium (K55; K54 withdrawn).

#### Gap 2: The kit has one flat cell index

The kit indexes cells by one number. LAMINART's cells are indexed by (row, column, orientation), and the bipole
kernel depends on relative position and orientation. The two areas and their connections are already expressible
(Projection and AreaPair, which CartwordCircuit uses). So Gap 2 is the lattice index only, closed by Phase 1 Step 4.

#### Gap 3: The kit's shunt has one form, and two printed equations need another

The kit's population rate is -decay x + (ceiling - x) P - (x + floor) Q. Eq 19 (layer 4 interneurons) and eq 21
(layer 2/3 interneurons) are additive in their drive, with no (1 - x) factor. Writing them in the kit's shunt
would change the equation, which the fidelity rule forbids (RDR-031, adopted by RDR-093). Closed by K51.

#### Gap 4: Nothing beyond cARTWORD has been shown to run on the kit

RDR-093's claim is one paper. The claim for this RDR is narrower and testable: the kit expresses the equations of
LAMINART term by term, within the closure in Closure of Gap 4, and the production circuit reproduces the paper's figures to the extent its printed
parameters and digitized kernels allow. The first claim is decided by the tests of Phases 1 to 3 that Closure of Gap 4 lists. The second is reported as
evidence, with its readings. Neither is decided by the figure outcome alone (see the Validation section).

#### Gap 5: The layer 6 to layer 4 path is called modulatory in the text and driving in the equation

Fig 4's caption calls the path from layer 6 to layer 4 a "modulatory on-center off-surround" path. Eq 17 writes it
as a driving term, (1 - y)(C + eta+ x), with no gate on the target. This RDR builds the equation as printed (the
fidelity rule). The modulatory reading would need a modulatory slot on the layer 4 role, which the kit does not
have. It is not built here. It is named as an open question with its kit change, to be decided on its own
evidence after this RDR. The figures are not used to choose between the readings (see Held-out set).

## Relationship to Prior RDRs

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-093 (closed; laminar kit, proven on cARTWORD) | Origin | Created the kit. Its rationale (one kernel per role, no branch on circuit, term-by-term fidelity) still holds and is adopted. Its Gap 3 ("role kernels branch on nothing") constrains every kit change here. Its post-mortem asks that readings be labelled and that the held-out set be named before any reading is selected: done in research 3, and applied to Gap 5. |
| RDR-094 (draft; LIST PARSE on the kit) | Adjacent draft | Co-designed. Shared kit changes are recorded in `dyad_rdr/kit-codesign-094-095` with a view from the other session. Neither RDR may write a circuit-specific branch in a role kernel. |
| ART RDR-014 (closed; extensible cortical circuit) | Lesson | Built a general engine before any paper was reproduced. Here no general wiring layer is built: LAMINART uses the existing Projection (K52 withdrawn). |
| ART survey (T2 `ART_seminar/art-laminar-code-survey`) | Lesson | Lessons only (research 4). ART is frozen; nothing from it is copied into dyad by this RDR. |
| RDR-031 (ART; ODE fidelity) | Precedent | Solver tests drive the production class, the step matches the cited ODE term by term, and the gate matches a paper figure. Adopted unchanged. |

Searched: `docs/rdr` (dyad, 093 and 094) and ART `docs/rdr` for LAMINART and laminar circuits, and T3 for
Raizada & Grossberg (research 1). No prior RDR in dyad covers LAMINART.

## Context

### Background

LAMINART is the laminar circuit of Grossberg's visual model. The paper used here is Raizada & Grossberg (T3 copy
is Visual Cognition, 2001, CAS/CNS TR-2000-008; the page-image check is dyad_rdr/095-check-2-page-images-094).
Cerebral Cortex 2003 is a different paper and is not used.
It extends Grossberg & Raizada (2000), which is not in T3. The kernels the paper uses were grown in a developmental
model (Grossberg & Williamson 2001; T3 text, chunk dde32d02) and are not printed as formulas; they are shown as images in Figs 7 and 8.

The paper's simulations do not learn. Its kernels are fixed values and its layer 2/3 inhibitory weights are printed
as equilibrium values (research 1).

### Technical Environment

dyad, package `com.hellblazer.lamina.cortical`, Java 24, FP32 only. Kit: `kernel`, `pathway` (Term sealed
interface, TermSet flattening by kind, WeightedSum over Rows, Surround, FactoredMasking, Projection), `layer`
(Layer6, Layer4, Layer23, Shunt), `module` (CorticalModule, AreaPair), and `cartword` (CartwordCircuit, the
parametric assembly reference). Heavy runs go through `lab-remote`. Figures are read from T3 text and captions;
page images are rendered only into the session scratchpad, for transcription checks.

## Research Findings

### Investigation

Four research rounds are in T2 `dyad_rdr`. Records `095-research-5` to `095-research-8` are pre-edit captures for the gate fix rounds, not findings:
- `095-research-1`: transcription of eqs 1 to 23 and the parameters, and the text-versus-equation finding on
  layer 6 to 4. Classified documented.
- `095-research-2`: inventory of what the kit already expresses against each equation, and its gaps. Classified
  verified in source.
- `095-research-3`: figures and quantities, the gate list, the held-out set and the readings. Classified assumed:
  no figure value is digitized yet.
- `095-research-4`: ART survey lessons applied and rejected. Classified documented.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| Raizada & Grossberg, T3 copy | Yes (text, via T3; no PDF read) | Eqs 1-23 printed; parameters printed for LGN, simple cells, layer 6, layer 4, layer 2/3, V2; kernels and H only as figures. |
| Kit (dyad src) | Yes (read-only) | Term kinds, Shunt form, WeightedSum and Rows, Layer6/4/23 shapes, Projection and AreaPair (research 2). |
| ART survey | Yes (T2 record, file:line not re-checked) | Lessons only. |

### Key Discoveries

- Verified (source): the shunt already multiplies the inhibition sum by (x + floor), so the own-state factors of
  eqs 19 to 21 need no gated kind (kit-K50 revision 3).
- Verified (source): Projection and AreaPair already carry inter-area terms on another module's buffer, so eqs 14,
  22 and 23 need no new record (kit-K52 withdrawn).
- Verified (page image, 095-check-2-page-images-094): every ODE is printed as (1/delta) dx/dt = ..., so delta is a rate
  multiplier. The kit's timeScale multiplies dx/dt, so timeScale = 1/delta. The integrated populations, fastest first,
  are s (delta 2.5, timeScale 0.4) and the LGN v (delta 1.25, timeScale 0.8), then m (delta 0.01875, timeScale 53.3)
  and z (delta 0.0125, timeScale 80). An earlier draft had this inverted.
- Verified (page image): layer 6 (eq 14 to 15, p. 23), the layer 4 pyramids (eq 17 to 18, p. 24) and V2's x and y
  (p. 25, "exactly the same") are "solved at equilibrium". Only v, m, z and s are integrated. This needs the kit form
  in K55.
- Verified (page image): the LGN is in the circuit loop. Eqs 6-7 build A and B from layer 6 x (p. 21). The front end
  reads the circuit every step (K56 reopens K53).
- Documented (paper): eq 3 contains a typo (the page prints (q - i)^2 where the Gaussian needs (q - j)^2). The
  correct form is used; class I. Eq 10's sigma2 = 0.5 is printed (p. 22).
- Documented (paper): eq 7 prints x indexed by the output cell (i, j), which gives B no spatial spread. It is read as
  x_pqk under the same Gaussian G as eq 3, with sigma1 = 1; class I.
- Documented (paper): eq 21 prints no sum over r; eq 20 does. The sum over T- rows in eq 21 is the text's reading
  ("interneurons at the same position but of all orientations"), class T.
- Measured in Phase 0 Step 3 (T2 `dyad_rdr/095-phase0`): one global dt = 0.1, set by the fastest integrated population,
  s (lambda dt 0.332 at dt 0.1; dt 0.2 fails the 0.5 bar). The earlier estimate of 0.003 to 0.005 was computed from the
  inverted reading and is withdrawn.
- Documented (paper): the layer 6 to 4 path is driving in eq 17 and modulatory in the Fig 4 caption (Gap 5).
- Documented (paper): the W and H kernels are images only. Their scale and shape are readings: R1 is the scale of W+ and W- relative to the printed T values (class I, not printed; fixed by the colour bars of Fig 7, not calibrated, per `dyad_rdr/095-phase0` Step 2); R2 is the shape of H and H_V2 (class I, from the Fig 8 graphics).

### Critical Assumptions

- [~] The kernel values in Figs 7 and 8 can be recovered by digitizing to a stated sigma that is small enough for
  figures 1b and 3 to be meaningful. Decision rule: if the digitized kernels cannot be recovered to
  within the sigma set in Phase 0 (a number, stated there before digitizing), the figure results are withdrawn and
  the RDR returns to research. No formula kernel is substituted.
  - **Status**: Verified (`dyad_rdr/095-phase0`, Step 2): the sigma threshold was set at 1% of each bar's range before
    digitizing; all eight kernels pass (the largest bin error, d/2, is 0.78% of its range). Verified for the bins only.
    The purpose clause is not met: the bin-level readings (FLOOR, CEILING, ZERO_AT_HALF) move gate outputs by up to 0.07
    (G1 with flankers, cell 17: 0.224 to 0.297, around the paper's 0.256), so an amount gated at sigma 1e-4 does not
    discriminate inside that envelope (`dyad_rdr/095-gate-results`). Class I readings (kernel orientation, the r to k
    assignment, entry 0 as outside support) were not varied. The W+ and W- asymmetry under reflection (W+ r1-k1, 22 of
    169 cells differ) is carried to RDR-096 as a candidate, not resolved here.
  - **Method**: Spike (Phase 0, digitizing and a kernel-sensitivity run)
- [x] One global dt, set from the fastest population's measured bound, stays stable for every population at the
  printed parameters and at the readings in force (kit-K2).
  - **Status**: Verified (`dyad_rdr/095-phase0` Step 3; `dyad_rdr/095-gate-results`): dt = 0.1 by the lambda dt <= 0.5
    rule, set by s. At dt 0.1 the maxima over the nine stimuli are v 0.233, m 0.0056, z 0.0048, s 0.332, and max
    |rate dt| is 0.041. All nine FP64 runs converge (t 2337 to 5849) at the readings in force. A review estimate of the
    full s diagonal, about 0.4, is not a run; it is still under 0.5.
  - **Method**: Spike (rate times dt on an FP64 copy of the equations, measured at the readings in force)
- [x] The sparse-row shape (K50, K3) serves LAMINART's kernels, and the ungated weighted sum with a Hill over the
  scratch sum covers eqs 17 and 19 (kit-K50 revision 3).
  - **Status**: Verified: `RowsFromDescriptionTest` (literal description and lattice kernel against the dense product;
    the digitized kernel bit for bit against a dense loop) and `LaminartV1ExpressionTest.kernelRowsAreTheDenseLoopBitForBit`
    (commits 54f0c29, 73dd330); the Hill over the scratch sum for eqs 17 and 19 is in the Phase 2 expression test
    (73dd330). The 094 view on K50 revision 3 is recorded as serves, settled (`kit-K50-view-094`). These tests were not
    rerun for this edit.
  - **Method**: Source Search (research 2) and Spike (Phase 1 dense-reference test)
- [x] The additive form (K51) at e = 1 reproduces every cARTWORD and LIST PARSE gate bit for bit.
  - **Status**: Verified for cARTWORD (CartwordBitIdentityTest digest, pinned before K51) and for the kernel
    (KitChangesTest, 100,000 samples bit for bit at e = 1). The LIST PARSE and KG14 kit circuits were built after K51
    (lamina 3519696, 618db31), so no pre-K51 trajectory exists to compare bits against; their kit fidelity gates pass at
    e = 1 (ListParseKitTest, Kg14KitTest, the fast Kg14OracleTest). From K50 on, both are pinned bit for bit: whole-state
    digests of three-member runs taken before K50 (12222d5) are unchanged at HEAD (ListParseBitIdentityTest,
    Kg14BitIdentityTest, ART-q1c2.2.13), so K50, K55, K56 and K57 (test 1) leave them bit for bit. CG87 has no kit circuit
    (RDR-094 rejects that field), so it has no check.
  - **Method**: Spike (equivalence test, Phase 1)

## Proposed Solution

### Approach

Phase 0 is measurement, with no production code: check the page images (eq 3, eq 10's sigma2, the T matrix layout,
the grid size); fix the stimulus geometry (bar length, flanker spacing, dot spacing, lattice size) used by each
figure; digitize Figs 1b, 3, 4c and 5c and the kernel images of Figs 7 and 8 with a stated sigma each; and measure
rate times dt on an FP64 copy of the equations.

Phase 1 adds the kit changes: K51 (the additive flag) and K50 (rows built from a description, ungated), which the
co-design record settles, and K55 (equilibrium populations) and K56 (the front end in the loop), both now built, and K57 (the staged step order), built after K55 and K56 (commits in Kit changes). Each change ships with an equivalence test against
cARTWORD and LIST PARSE gates, and against a dense reference.

Phase 2 is the expression test, one of the tests that close Gap 4's first claim for area 1 (Closure of Gap 4). It builds the LAMINART V1 area on the kit at
a reduced lattice and compares the production step with an FP64 copy of the same equations, within the FP32 bound
measured in Phase 0 (the method of RDR-093). It includes the front end (eqs 1 to 12, see the front end paragraph
below) and mutation tests (flip the sign of eq 17's drive, drop eq 17's (1 - y) factor (eq 18 becomes y = (P - Q)/(1 + Q)), and check that each fails).

Phase 3 builds V2 and the inter-area connections, and runs the figure gates: checks on G1 and G3 (no fitted parameter), held out
on G4 and G5 (see Held-out set).

Phase 4 reports every miss as a finding, with the readings in force and the stiffness check repeated at the final
readings.

### Front end

The front end is inside the circuit loop (K56, which reopens K53). It has two parts. Eqs 4 to 7 (the LGN) are a shunting
population with delta_v = 1.25 (timeScale 0.8), integrated in time. Its input has two parts: the stimulus [u]+ and
the feedback from layer 6 through A = C1 sum x and B = C2 sum_pqk G x_pqk (C1 = 1.5, C2 = 0.075). So the LGN reads layer 6 of
the previous step at each step, and the loop is layer 6 to LGN to simple cells to C to layers 6 and 4. Eqs 8 to 12
(oriented simple cells, with the odd kernel D, sigma2 = 0.5, gamma = 10 and the polarity sum) are algebraic, not
integrated. Eq 8 rectifies the kernel D, not the sum R. S = gamma [R + L - |R - L|]+ equals 2 gamma [min(R, L)]+. The
polarity sum C = S_k + S_(k+K) has no kit form, since WeightedSum assigns to its output rather than accumulating, so
S and C are circuit-level code, run after the A' pass (K57 stage 4, K56). The product [u]+ (1 + A) needs a new kind,
Product(coef, a, b), which the kit does not have; Gated is left untouched (K56). The retina (eqs 1 to 3) depends
only on I, so it is computed once per stimulus, outside the loop. Its Gaussian G (eq 3) is the same kernel that the
LGN feedback B uses (eq 7), so one G is built and shared. Phase 1 Step 5 builds and tests the retina and the rest of
the front end.

### Technical Design

The circuit is two modules. Each module has a layer 6 population, a layer 4 population (the pyramids y), and a
layer 2/3 population (the pyramids z), with two sets of interneurons (m for layer 4, s for layer 2/3). All live on
one lattice of (row, column, orientation). The inter-area connections are the existing Projection terms (no kit
change).

Step sequence (K57, staged). One step runs in five stages. (1) Phase-A reductions from the state at t. (2) The
integrated populations (the LGN v, m, z, s) step with explicit Euler from t values, into the next slab. (3) A phase-A'
pass recomputes, from the t+dt values, every reduction that an equilibrium population reads: the sum of W+ m, in both
areas (R and L are computed inside the chain). Which reductions belong in A' is derived from the term graph at
construction; an A' reduction that reads an equilibrium population or another reduction is refused.
(4) The simple-cell chain (S and C, eqs 10 to 12) is recomputed from v at t+dt, as circuit-level code, into the next
slab. (5) Layer 6 x and layer 4 y, both areas, are evaluated at equilibrium (K55) from the A' values, in the fixed order
x_V2, x_V1, y_V2, y_V1, into the next slab, each an exact algebraic solve. There is one swap, after stage 5. At t = 0,
x and y are solved at equilibrium from the initial state. A circuit with no equilibrium populations (cARTWORD, LIST
PARSE) steps bit for bit as today's AreaPair.step (K57 test 1); CG87 has no kit circuit, so the claim does not reach it. The one-step lag of the earlier draft is
withdrawn: it compounds along the algebraic chain and can oscillate in the layer 2/3 to layer 6 to layer 4 loop.

Terms, with the kit kind each one uses:
- Layer 6 (eq 14, equilibrium per K55): P = alpha C (Linear, alpha = 0.5) + phi F(z) (Rectified, Gamma = 0.2)
  + V21 x of V2 (Linear, on the other module's buffer; V21 = 1) + att (Linear, on the input buffer); Q = 0. The value is
  x = P / (1 + P), decay 1, ceiling 1, floor 0. Eq 15's printed form was checked on the page image in Phase 0 (K55 test 2).
- Layer 4 pyramids (eq 17, equilibrium per K55): P = C (Linear) + eta+ x (Linear, same module, layer 6 slab); Q = a
  Hill (mu = 2, nu = 1.1, n = 6) over an ungated WeightedSum of m over the W+ rows (K50). Decay 1, ceiling 1, floor 1,
  so y = (P - Q) / (1 + P + Q), for the (y + 1) factor.
- Layer 4 interneurons m (eq 19, integrated): additive drive eta- x (K51, e = 0), inhibition Hill(W- m rows), timeScale
  1/delta_m = 53.3 (delta_m = 0.01875). The own-state factor m comes from the shunt's (x + floor) Q with floor 0.
- Layer 2/3 pyramids z (eq 20, integrated): drive lambda [y]+ (Rectified, lambda = 1.5), bipole excitation as an
  ungated WeightedSum of F(z) over the H rows, att (Linear, a_excit = 3). Inhibition: an ungated WeightedSum of s over
  the T+ rows, shunt floor psi = 0.5 for the (z + psi) factor. timeScale 1/delta_z = 80 (delta_z = 0.0125).
- Layer 2/3 interneurons s (eq 21, integrated): additive drive (H-rows sum of F(z), plus a_inhib att = 0.5; K51 e = 0),
  inhibition an ungated WeightedSum of s over the T- rows, floor 0, timeScale 1/delta_s = 0.4 (delta_s = 2.5). Eq 21
  prints no sum over r; the sum over the T- rows is the text's reading (class T).
- Area 2 (eqs 22, 23): V2's x and y are at equilibrium (K55), with V12^6 F(z) and V12^4 F(z) from area 1 (Projection
  terms, V12^6 = 1, V12^4 = 5) and no V21 term; the H_V2 rows are longer and T+ is scaled by 0.625. Its m, z and s are
  integrated, as in area 1.

**Code guidance**:

- Each constant in a parameter record cites its equation and page, or its class (I or T) when it is a reading. No
  default constant.
- Kernels enter as data (sparse rows, K3 and K50), never as formulas typed in code.
- The hot loop does not branch on a population's role or circuit. The population form is a data flag (K51).

Illustrative only, verify during implementation:

```text
Module(area, lattice, populations, readings)
step(dt): (1) phase-A reductions; (2) Euler for v, m, z, s; (3) phase-A' reductions; (4) S and C;
          (5) x and y at equilibrium; one swap
```

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Weighted sum over rows (K50) | `pathway.WeightedSum`, `pathway.Rows` | Extend: build Rows from a sparse description. No gated kind (the shunt's floor supplies the own-state factor). |
| Lattice geometry | none (one flat cell index) | None in the kit. LAMINART owns its lattice index at circuit level (K3 revision 3; Phase 1 Step 4). |
| Additive population form (K51) | `layer.Shunt` | Extend: a data flag e; e = 1 is today's form, bit for bit. |
| Inter-area connections | `pathway.Projection` | Reuse. No change (K52 withdrawn). |
| Staged step order (K57) | `module.AreaPair`, `module.CorticalModule` stepping | Extend: a staged variant with phase A', one swap and the algebraic stage. Circuits without equilibrium populations keep the current order. |
| Input front end (K56, reopens K53) | none | New: the LGN in the loop, with a product term (K56). |
| Equilibrium populations (K55) | `layer.Shunt`, `Kernels.shuntRate` | New: `layer.EquilibriumLayer`, a separate layer class rather than a flag, so the integrated step is untouched; the closed form x = (c P - f Q)/(d + e P + Q) is `Kernels.shuntEquilibrium`, beside `shuntRate`. Layer 6 and layer 4 pyramids. |
| Layers 6, 4, 2/3 | `layer.Layer6`, `layer.Layer23` | Reuse for the integrated interneurons and z. Layer 6 and layer 4 pyramids use K55. |
| Fidelity harness | `OdeFidelityChecker` (dyad tests) | Reuse; drive the production step. |

### Decision Rationale

The kit grows in five small places (rows from a description, an additive flag, the equilibrium form, a product term and a staged step order; see Kit changes),
and LIST PARSE and LAMINART extend the same mechanisms. The own-state factors come from the shunt that already
exists. Inter-area connections are already a kit feature, so nothing new is built there.

## Alternatives Considered

### Alternative 1: A LAMINART-specific class with its own kernels

**Description**: write the LAMINART circuit as its own classes, the way ART did.

**Pros**:

- No change to the kit, so no cARTWORD or LIST PARSE risk.

**Cons**:

- ART's survey shows this pattern produced the duplication the kit was built to remove (survey failures 9 and 15).

**Reason for rejection**: it would make the kit a cARTWORD library, which is the gap this RDR tests.

### Alternative 2: A general graph engine that takes any circuit description

**Description**: one engine reads a description of populations and edges and runs it.

**Pros**:

- Any paper could be expressed without code.

**Cons**:

- RDR-014's own lesson: a general engine built before a paper works costs more than it saves, and it hides the
  equations.

**Reason for rejection**: the fidelity rule needs the equations in code, term by term.

### Alternative 3: The minimal kit change (chosen)

**Description**: the smallest kit change set that makes eqs 14 to 23 expressible: rows from a description (K50, ungated), an additive flag (K51), the equilibrium form (K55), a product term (K56) and a staged step order (K57). Everything
else (Projection, AreaPair, Shunt's floor, Hill, Rectified, Linear, Layer23) is used as it is.

**Pros**:

- Each change is a data change with an equivalence test against existing gates.
- The own-state factors need no new kind, because the shunt already supplies them.
- The layer 4 pyramids are equilibrium populations (K55), not Layer23 integrations.

**Cons**:

- The layer 6 and layer 4 pyramids need the equilibrium form (K55), which the kit did not have when this was written (built in d534050). This is the cost
  of matching the printed equations.
  The role's name describes its shape, which is what the equation needs.

**Reason for choosing**: it is the smallest set that makes eqs 14 to 23 expressible term by term.

### Briefly Rejected

- **A gated weighted sum kind (K50 revision 2)**: redundant. The shunt's (x + floor) factor already multiplies the
  inhibition by the cell's own state. A second factor would square it (critique C1, round 1).
- **Building the modulatory reading of layer 6 to 4 now**: it needs a modulatory slot on the layer 4 role, which the
  kit does not have. It is an open question (Gap 5), not part of this RDR.

## Trade-offs

### Consequences

- The kit gains five changes (K50, K51, K55, K56, K57; all built). Every cARTWORD and LIST PARSE gate must still pass, which is the equivalence test.
- The step bound with one global dt is set by the fastest integrated population, s (timeScale 0.4) or the LGN v (timeScale
  0.8). The slow ones, m and z (timeScale 53 and 80), take many more steps than they need. This costs speed, not accuracy.
- The kernels are digitized readings (Phase 0 Step 2). Their scale (R1) is fixed by the Fig 7 colour bars and not fitted,
  so the G1 and G3 results are checks, not predictions.

### Risks and Mitigations

- **Risk**: the kernels cannot be digitized to a useful sigma from the page images.
  **Mitigation**: the decision rule in Critical Assumptions. The figure results are withdrawn, and the RDR returns to
  research. No formula kernel is substituted.
- **Risk**: LIST PARSE objects to K50 revision 3 or K51.
  **Mitigation**: the kit change is revisited (Alternative 3). Neither RDR implements a shared change until both views
  are in.
- **Risk**: the modulatory reading of layer 6 to 4 is the paper's real mechanism.
  **Mitigation**: the equation form is reported on Figs 4c and 5c. If the held-out figures fail, the failure is a
  finding that points to the modulatory reading as the next question. It is not used to change the default here.

### Failure Modes

Visible: a figure gate fails with the reading in force printed beside it. Silent: a kernel reading changes the output
without changing a test; the mitigation is that every reading is a named parameter, and the gate report prints the
parameter set. Diagnosis: the gate report lists readings, sigmas and the measured step bound.

## Implementation Plan

### Prerequisites

- [x] Kit changes K50 (revision 3) and K51 settled in `dyad_rdr/kit-codesign-094-095`: an owner record and a
  non-conflicting 094 view on each. (Both were settled as of 2026-12-06; K55 to K57 have owner records and 094 views,
  and all five are built as of 2026-12-07, see Kit changes.)
- [x] Phase 0 measurements done and recorded in T2 `dyad_rdr/095-phase0` (2026-12-07).
- [x] Research 3's assumed status acknowledged by the author before accept (recorded in `dyad_rdr/095-research-3`, 2026-12-06).

### Minimum Viable Validation

The expression test of Phase 2: the production LAMINART V1 area reproduces the FP64 copy of eqs 1 to 21 (eq 13 is the rectifier F; eqs 15 and 18 are the closed forms of eqs 14 and 17)
within the Phase 0 bound, at the printed readings, on a reduced lattice, and every mutation test fails. This test is
pass or fail and closes the first claim of Gap 4 for area 1 only; Phases 1 and 3 close the rest (Closure of Gap 4). The figure gates are reported separately (Validation).

### Phase 0: Measurement (no production code)

#### Step 1: Page-image and geometry check

Render Figs 1 to 8 and the equation pages into the session scratchpad. Check eq 3's index, eq 10's sigma2, the T matrix
layout and the grid size. Fix the stimulus geometry for each figure (bar length, flanker spacing, dot spacing,
lattice size) from the captions and the page, and record the values.

#### Step 2: Digitize

Digitize Figs 1b, 3, 4c and 5c and the kernel images of Figs 7 and 8, each with a stated sigma. Set the sigma threshold
for the kernel decision rule (a number) before digitizing. Gate values are digitized, never read by eye. Record the colour bars of Fig 7 (0 to 0.6 for W+, 0 to 4 for W-, read from the page) in the same step, and decide before calibration whether they fix R1. Decided 2026-12-07 (`dyad_rdr/095-phase0`): the bars fix R1, so R1 is not calibrated.

#### Step 3: Stiffness and tolerance

Measure the rate times dt bound for each population at the printed parameters on an FP64 copy of the equations. Measure
the FP32 bound against the FP64 copy (the RDR-093 method). Both numbers are recorded before Phase 1.

### Phase 1: Kit changes, test first

#### Step 1: K51 flag on Shunt

Add the flag e. Test: at e = 1 every cARTWORD and LIST PARSE gate unchanged, bit for bit. Test: at e = 0 eqs 19 and
21 match term by term (production class, fidelity test). Both run on Layer23, which carries a term list; Layer4 takes
a single off-surround. The fidelity test holds the one-step quotient to the A0 tolerance (relative 1e-3, absolute 1e-6
for states below 1), not to the Phase 0 trajectory bound, which measures a different quantity.

#### Step 2: K50 rows from a description

Build WeightedSum's Rows from a sparse description. Test: a dense reference matrix product on a small lattice, equal
within the FP32 bound. Test: cARTWORD eqs 13 and 17 give bit-identical results when Rows is built from the sparse form of
the same matrix.

#### Step 3: Equilibrium populations (K55)

Build layer 6 (eq 14) and the layer 4 pyramids (eq 17) as equilibrium populations, decay 1, ceiling 1, floors 0 and 1.
Test: at a fixed input, the closed form equals the same population integrated to steady state, within tolerance (K55
test 1); the mutation that drops the floor term fails. As built: `layer.EquilibriumLayer` with `Kernels.shuntEquilibrium`;
K55 tests 4 and 5 (cycle refusal, RateCheck skip) are carried by Step 6.

#### Step 4: Lattice index (no kit change)

Map (row, column, orientation) to the flat cell index that the Rows of each lattice population use, with one layout
shared by area 1 and area 2. The kit sees only flat indices. The index belongs to the LAMINART circuit, not to the kit:
K3 revision 3 (owned by RDR-094) puts lattice geometry at circuit level. Layers 6, 4 and 2/3 and the input buffer use
this layout; the LGN has no orientation axis and does not. Test: on a 3 by 4 lattice with two orientations (non-square,
so a row-stride and a column-stride mix-up show), the index gives the offsets of a hand-enumerated table. Test: a
Projection term read from area 2 at a cell of area 1 lands on the cell with the same (row, column, orientation).

#### Step 5: Front end in the loop (K56)

Build the retina (eqs 1 to 3, with the Gaussian G of eq 3 built once and shared with the LGN feedback B), the LGN (eqs 4
to 7; A and B read layer 6 x) and the oriented cells (eqs 8 to 12). Test: the retina against eqs 1 to 3 at a fixed I
(sigma1 = 1); the integrated LGN step against the printed ODE (fidelity) with A nonzero; the oriented cells against the
printed formula at a fixed input; one closed-loop step in the K56(c) order (v from x at t, the chain from v(t+dt),
x at equilibrium) against the FP64 copy's step.

#### Step 6: Staged step order (K57)

Add the five-stage step (Technical Design, Step sequence) as a staged variant of AreaPair and CorticalModule stepping.
Circuits without equilibrium populations keep the current order. Tests: (1) a circuit with no equilibrium populations
(cARTWORD, LIST PARSE) steps bit for bit as AreaPair.step; CG87 has no kit circuit to test. (2) At t+dt, y equals eq 18 evaluated with the W+ m
sum at t+dt, and x equals eq 15 at the t+dt values; the mutation that reuses the phase-A W+ m sum in place of the A'
sum must fail. (3) Iterating the step to a fixed point reproduces the eq 15 and eq 18 closed forms and the integrated
fixed points. (4) Construction refuses an equilibrium cycle. (5) RateCheck does not flag an equilibrium population.
(6) At t = 0 the equilibrium populations hold their solved values, not zero.

### Phase 2: One area, expression test

Build V1 (the front end of Step 5, then layers 6, 4, 2/3 with the interneurons) on the kit at the reduced lattice.
Test: production step against the FP64 copy of eqs 1 to 21 within the Phase 0 bound. Mutation tests: flip eq 17's drive sign, drop eq 17's (1 - y) factor (eq 18 becomes y = (P - Q)/(1 + Q)), and check
that each test fails. This test closes the Gap 4 first-claim tests for area 1, over eqs 1 to 21 as listed in Closure of Gap 4 (eq 14's V21 term
set to zero because no area 2 exists yet). A failure is traced to the kit or to circuit-level code (the retina, R and L, S and C; see Closure of Gap 4) and recorded as that.

### Phase 3: Two areas, figure gates

Add V2 with the existing Projection terms. Test: production area 2 (eqs 22 and 23, with the V12 terms only) against an
FP64 copy within the Phase 0 bound, and mutation tests that drop eq 22's V12^6 term and eq 23's V12^4 term, each of which must fail. Test: area 1 coupled
to area 2, with eq 14's V21 term live, against an FP64 copy within the Phase 0 bound, and a mutation test that drops
V21 and must fail. The area 1 value fed to V12 uses the same input as the area 2 copy. Then run
gate G1 and G3 on figures 1b and 3, where the kernel
scale R1 is read from the colour bars. Nothing is fitted: R2 is read from the Fig 8 rasters (`dyad_rdr/095-phase0`, Step 2). Its rule is ordered: the sign and ordering of G1 and G3 must match before any amount is compared, and each amount must lie within its Phase 0 sigma. The digitized G4 and G5 files were hashed before any gate was scored (`dyad_rdr/095-phase0`, held-out seal), and the G1 and G3 run reads only Figs 1b and 3. Then run G4 and G5 on the held-out figures (4c, 5c) with the readings frozen. The stiffness check is
repeated at the readings in force.

Readout (decided 2026-12-07, before any gate was scored; T2 `dyad_rdr/095-gate-readout`). One exposure came first: while
the gate file headers were surveyed, the first three data lines of each held-out file were printed to the session (the
first two fig4c samples were below the axis). The file hashes held, and every held-out sample misses by more than any
readout choice could move it, so the exposure does not change a verdict. Every gate reads [z]+, V1
layer 2/3 z rectified at 0, in the orientation plane of the stimulus bars (Fig 1 vertical; Figs 3, 4, 5 horizontal). A
curve cell is the mean over the two cells across a 2-wide bar, along its axis; Fig 3e's value is the mean over the target
bar's 14 cells. G1 compares the centre cells 17 and 18 (facilitation, with flankers above without, first); G3 compares
the three bars (iso below cross below alone, first); G4 and G5 compare every value and floor sample, and a below-axis
sample counts as a floor, since a rectified readout cannot be negative. Runs follow readout rule 3, so the FP32 kit runs
to t = 10000 and is read there. The FP32 error at the readout values is measured, and its treatment stated, before any
gate is scored.

Result (2026-12-07; T2 `dyad_rdr/095-gate-results`, files in `docs/laminart/gates-results/CENTRE`). The kit claim rests
on the Phase 1 to 3 expression and mutation tests (Closure of Gap 4); the gate runs add that the FP32 kit agrees with its
FP64 copy to 2.4e-5 at every readout value. Both check the kit against this RDR's reading of the equations, not the
reading itself. The figure claim does not reproduce at the printed parameters, under that reading. G1 and G3 match on
ordering (facilitation margins +0.076 and +0.124; iso 0.0995 < cross 0.1550 < alone 0.1587), and every amount misses
its sigma of 1e-4, by 0.03 to 0.10; the three G3 bars are each about 0.095 low. G4 and G5 miss at all 93 compared
samples (G4 44, G5 49; two clipped-end samples are not compared); the model is low inside the line and on the
segments and high past the line ends. Fig 1c (G2, not gated; an observation) goes the paper's way in sign only: the
paper's suppression at high contrast is 0.021 (0.2605 with flankers, 0.2810 without), the model's about 0.21 (0.085
and 0.079 against 0.291 and 0.290), ten times larger. The stiffness check at these readings repeats Phase
0's. The kernel sensitivity readings (FLOOR, CEILING, ZERO_AT_HALF; files beside CENTRE's) change no verdict: G1
and G3 orderings pass at every reading (smallest margin +0.009, iso < cross at FLOOR), every amount misses, and all 93
held-out samples miss (smallest |d| 6.9e-4). Within the bin-level readings the verdicts do not depend on the kernel
reading; the class I readings were not varied. The kernel envelope is as wide as several amount misses (Critical
Assumption 1), so only the larger misses (Fig 3, the G1 cells without flankers, most of G4 and G5) stand clear of it.
The Fig 1 stimulus is mirror-symmetric, and the CENTRE readout is not: with flankers, cell 12 reads 0.141 against
0.301 at its mirror cell 23, and the gated centre cells 17 and 18 read 0.224 and 0.306; under FLOOR they read 0.287
and 0.287. The likely cause is the digitized W+ and W- asymmetry under reflection; it is untested, and a lattice-index
or kernel-assembly error would look the same. RDR-096 checks it (candidate A3). Revision 2026-12-12 (lamina-8p5): the
printed W kernels and T+ are not mirror-symmetric, and that is the print's (see the revision note below); the kit's own
reflection is exact (6e-7 with W symmetrised, `LaminartSymmetryTest`). Whether the Fig 1 factor of two is that asymmetry
amplified by V2 was not re-measured.

G4 and G5 under research 3's pre-declared criteria (sign and shape before any amount; `dyad_rdr/095-research-3`). The
readout record (`dyad_rdr/095-gate-readout`) dropped these criteria and gated amounts only, a change to pre-declared
criteria that was not put to the RDR's owner; they are restored here and scored on the same files. G4, "attention
enhancement decays along the line": fails. The paper falls from about 0.27 near the attended end to 0.08 at cell 42;
the model reads about 0.11 at cells 4 to 13 and is flat at about 0.16 from cell 14 to 42. G5, "above-threshold activity
fills the gaps": the criterion states no threshold, and "above 0" cannot fail on a rectified readout. Against the
model's own empty background it is not met: the gaps read 0.055 to 0.077, below the 0.16 to 0.21 the model reads past
the line end, where the paper reads 0 to 0.03. It also misses on shape: the paper's first segment is enhanced (0.57
against 0.42 later), and the model's segments read 0.28 to 0.30 (0.32 at cell 40) with no first-segment enhancement.

What attention does in the model (post hoc, after the held-out gates were read; `LaminartAttentionEffectTest`, FP64
copy, CENTRE kernels, the printed attention peak 0.02 against 0, one amplitude only; Fig 2, attention against
contrast, was not run; `docs/laminart/gates-results/attention/`). It produces no net or decaying enhancement.
On Fig 5 its whole effect lies in cells 1 to 15 and is a suppression, at most 0.047 (cell 3); beyond cell 15 it moves
nothing by more than 0.003. On Fig 4 it reorganizes the converged state along the whole line,
from -0.133 (cell 11) to +0.096 (cell 45), with local rises of 0.02 to 0.04 at cells 5 to 8, 14 to 16 and 33 to 37, and lowers the mean over cells 4 to 13 from 0.138 to 0.128. So
the attention effect of the Problem Statement is not shown at the printed parameters under this reading; with
grouping (G1, ordering) and orientation contrast (G3, ordering), it is the third effect, and the one that fails.

Diagnosis after scoring, on Fig 1 low contrast only (`LaminartV2RunawayTest`; T3
`debug-finding-laminart-v2-runaway-background-z`). V1 alone holds the background at 0. With V2, V2's layer 2/3
completes outward along the bar axis and drives V1 through V21 and layer 4, lifting V1's background to about 0.2. This
is the layer 6 to layer 4 path of Gap 5, used as a driving term. Of four V2 T+ scales sampled, the converged state
changes kind between 0.7 and 0.8; the printed 0.625 is on the runaway side. Separately, eq 20 with ψ = 0.5 leaves a tail
of about 0.13 beside each bar. This explains the floors of Fig 1b. It does not explain the amounts, which are low on
Figs 3, 4 and 5 where a raised background would push them up. The amount misses are unexplained. Variants tried after
scoring (V2 T+ 1.0, ψ = 1, Γ = 0.3 and others) stop the runaway but reproduce no figure: at V2 T+ 1.0 the Fig 1 amounts
are about 0.13 high. They are post hoc and are not results. The readout-time check was run on Fig 1 low only. The
search for the difference, printed or unprinted, is RDR-096.

Correction note, 2026-12-24 (lamina-tj7.7): the statement above that the converged state changes kind between V2 T+ 0.7 and 0.8, with the printed 0.625 on the
runaway side, is retracted. The ledger grades it E (row lam-08), and RDR-096's erratum withdraws the mechanism statements drawn
from single from-rest runs. No original text changed.

### Phase 4: Report

Record every miss as a finding, with the readings in force. Report the layer 6 to 4 question (Gap 5) as open, with what
the held-out figures showed under the equation form. No tuning after the held-out gates are read.

Report (2026-12-07, ART-q1c2.2.12; T2 `dyad_rdr/095-report`). Nothing was tuned after the held-out gates were read; the
variants in the diagnosis are post hoc and are not results.

Readings in force: R1, the W+ and W- scale, read from the Fig 7 colour bars; R2, the H and H_V2 shapes, read from the Fig
8 rasters (both `dyad_rdr/095-phase0` Step 2); the kernel cells read at the CENTRE of each raster square, with FLOOR,
CEILING and ZERO_AT_HALF as the sensitivity readings; the readout of `dyad_rdr/095-gate-readout`. Sigma is 1e-4 for
every amount; the FP32 error at the readout values is at most 2.4e-5 and marks no verdict. The step bound is dt = 0.1,
set by s (Phase 0 Step 3), and holds at the readings in force. Speed is in Performance Expectations.

Every miss is in the Phase 3 Result: each G1 and G3 amount, by 0.03 to 0.10, and all 93 compared held-out samples of G4
and G5. G1 and G3 orderings pass at every kernel reading.

Gap 4 closes split. The first claim is met under this RDR's reading of the equations: the Phase 1 to 3 expression,
mutation and equivalence tests (Closure of Gap 4) show the kit holds the equations as transcribed, with the parts named
there as circuit-level code outside the kit claim. Those tests compare the kit with an FP64 copy built from the same
transcription and conventions, so a shared convention error (kernel orientation, the lattice index) is invisible to
them. No miss was traced to a failed mutation or equivalence test, but the amount misses are unexplained, so the
reopen rule has not been tested yet. A convention error found by RDR-096 (candidates A3 and A6) reopens the first claim. The second claim is not met: the figures do not reproduce at the printed
parameters under this reading. The draft that went to gate round 1 closed Gap 4 only by the figure gates; the round 1
revision (3fa8c1b) split it into these two claims, and its Revision History entry did not say so.

Gap 5 stays open. Under the equation form, the held-out figures show the model low inside the line and on the segments
and high past the line ends. On Fig 1 the floors come from V2 driving V1 through V21 into layer 4 by the layer 6 to 4
term as a driving term (Diagnosis). That implicates the path but does not choose between the readings: the paper's
balance inside eq 17 is untested, and the amount misses on Figs 3 to 5 are not explained by it. RDR-096 takes it up as
candidate A1.

Critical Assumptions 2 to 4 are verified; 1 is verified for the kernel bins only (see that section). G2 (the high-contrast crossover; Fig 1c is an
observation only, above) and Fig 2 stay open and out of scope, as planned.

### Day 2 Operations

Not applicable: no persistent resource is created. Kernels are data files, versioned with the code. Their file format
and the provenance record of each digitized value are stated in Phase 0 Step 2 before any value is used.

### New Dependencies

None.

## Test Plan

- **Scenario**: a weighted sum over a 3-cell lattice with literal rows — **Verify**: equals the dense product within the FP32 bound.
- **Scenario**: the additive form (e = 0) on eq 21 with fixed inputs — **Verify**: the integrated step matches the derivative of the same terms within the A0 fidelity tolerance, relative 1e-3 and absolute 1e-6 (no printed equilibrium exists for eq 21).
- **Scenario**: cARTWORD and LIST PARSE gates with the kit changes in place — **Verify**: unchanged results at e = 1.
- **Scenario**: the LGN step (eq 4) against the printed ODE — **Verify**: the integrated step matches within the FP64 bound.
- **Scenario**: mutation: flip eq 17's drive sign, drop eq 17's (1 - y) factor (eq 18 becomes y = (P - Q)/(1 + Q)) — **Verify**: the Phase 2 test fails each time.
- **Scenario**: the staged step (Phase 1 Step 6, K57 tests 1 to 6) — **Verify**: bit for bit with no equilibrium populations; y and x at t+dt match eqs 18 and 15; the phase-A W+ m mutation fails; an equilibrium cycle is refused; the t = 0 values are the solved ones.
- **Scenario**: figure G1 and G3 at the readings in force — **Verify**: the sign and ordering match first; then each amount within one Phase 0 sigma (1e-4).
- **Scenario**: figure G4 and G5 with the readings in force, no retuning — **Verify**: reported as pass or fail, with the readings printed.

## Validation

### Testing Strategy

1. **Scenario**: Phase 1 equivalence and fidelity tests (above).
   **Expected**: all pass; cARTWORD and LIST PARSE unchanged.
2. **Scenario**: Phase 2 expression test and mutation tests.
   **Expected**: within the Phase 0 bound; each mutation fails.
3. **Scenario**: Phase 3 figure gates. G1 and G3 are checks against readings fixed in Phase 0 (R1 from the colour bars). G4 and G5 are held out.
   **Expected**: each gate has a digitized value and a stated sigma. Misses are reported as findings with the readings.

### Held-out set

Named before any reading is selected. Checks: Figs 1b and 3 (G1 and G3), against readings fixed in Phase 0 (R1 from the colour bars). Held out: Figs 4c and 5c
(G4 and G5), which choose no reading. Not gated: G2 (the high-contrast crossover; the caption shows only the low-contrast
curve, so it is not gated; Phase 0 digitized Fig 1c, which is read as an observation only) and Fig 2 (the model's curve is not separable in the caption). Both are out of
scope for this RDR and are listed as open. The layer 6 to 4 reading (Gap 5) is not chosen on Figs 4c and 5c.

### Closure of Gap 4

Gap 4's first claim (the kit expresses the equations of LAMINART's two areas, term by term) is closed by the Phase 2
expression test for area 1 (eqs 4 to 21 with eq 14 without V21: the LGN of eqs 4 to 7 as a Layer23 shunt with a Linear and a Product term and WeightedSum feedback for A and B; eq 13, the rectifier F; eqs 15 and 18 as the equilibria of eqs 14 and 17 on EquilibriumLayer (K55); eqs 14, 16, 17 and 19 to 21 as the term and shunt forms of the layers), by the
Phase 3 coupled test for eq 14's V21 term, and by the Phase 3 area 2 test for eqs 22 and 23 with the V12 terms.
Not all of the front end is kit. Three parts are circuit-level code outside the kit claim: the retina (eqs 1 to 3; `LaminartFrontEnd.retina`, computed once per stimulus outside the loop); the oriented cells' sums R and L (eqs 8 and 9; a loop the circuit runs over the kit's SparseRows, with the kernel rectified when its rows are built); and S and C (eqs 10 to 12; S = gamma [R + L - |R - L|]+ and the polarity sum C have no WeightedSum form, so they are circuit code run after the A' pass, K57 stage 4). The LGN (eqs 4 to 7) and its Product term are kit terms (K56). The lattice index (Phase 1 Step 4, no kit change)
and the kernel assembly from the digitized rasters (rot90 for the second orientation and the r to k assignment, in
the test harness, `LaminartGateRuns.wSet`) are outside the kit too. The kit carries the sparse-row sums and the shunt and equilibrium layers; the spatial and
orientation structure lives in the circuit. Phase 1 Step 5 builds and tests the whole front end, and the Phase 2 FP64 copy checks it in the loop. Its second claim (the production circuit reproduces the figures) is reported as evidence: the held-out
results, with the readings in force. A held-out miss is a finding, and it does not by itself reopen the kit claim.
A miss traced to a kit defect (a failed mutation or equivalence test) does reopen it.

### Performance Expectations

LAMINART's step speed is measured after Phase 3 (ART-q1c2.2.12): JMH, two forks, on one lab-m grant (qwent, AMD Ryzen
AI MAX+ 395, JDK 25), `LaminartStepBenchmark` warmed 1,000 steps at dt = 0.1 before timing, beside
`CartwordStepBenchmark.roleKernel` in the same run (`docs/laminart/bench/laminart-step/`, at a2f968e). One full step
costs 0.86 ms on Fig 1 low with flankers (13,056 state values, 66 ns each), 2.68 ms on Fig 3a (36,504 values, 73 ns)
and 1.08 ms on Fig 4 (14,688 values, 73 ns). A cARTWORD step costs 0.93 us at B = 1 (69 values, 13.5 ns each) and
2.27 us at B = 3 (207 values, 11 ns). Per state value LAMINART costs five to seven times what cARTWORD does; its
populations are lattices whose sums run over kernel neighbourhoods (K50), where cARTWORD's run over short lists. No speed
target is set in this RDR (RDR-093 lesson:
the 1.2x bar was set before measurement and was replaced).

The kit changes' cost on the existing circuits is measured (ART-q1c2.2.13, lamina CLAUDE.md "Kit changes"). First
pass: JMH on one lab-m grant (qwent, AMD Ryzen AI MAX+ 395, JDK 25), each change against the commit before it,
`CartwordStepBenchmark` (all four rows) and `Kg14StepBenchmark` (205 and 3,609 chunks, B = 1 and 3, run to t = 30), two
forks each; script `docs/laminart/bench/run-kit-costs.sh`, JSON beside it. The fused oracles run no kit code and are the
noise control. Role-kernel step, change in ns per step:

| change | commits | cARTWORD | KG14 |
|---|---|---|---|
| K50 | 12222d5 to 54f0c29 | -1.5 to +1.2% | -0.4 to +0.9% (one row +7.9%, error 12%) |
| K55 and K56 | 54f0c29 to 4d2db0a | 0.0 to +1.3% | -4.3 to +2.1% |
| K57 | 4d2db0a to 26f4261 | -2.6 to +0.8% | -2.2 to -0.4% |
| K50, K55, K56, K57 | 12222d5 to f261045 | -3.5 to +4.8% | +0.3 to +2.8% |

That pass is not clean. 54f0c29's KG14 205-chunk B = 1 row (7,816 ns, error 11.6%) is the base of both the +7.9% and the
-4.3% KG14 entries, 4d2db0a's B = 1 cARTWORD oracle was disturbed, and the pair for K56 alone (9b0dd4b to a8b6779) ran
while the host was loaded (oracles -8.6 to +24%), so it was not read. K51 was not in it.

Second pass, for K51 and K56 alone: `docs/laminart/bench/run-kit-pairs.sh` (JSON in `docs/laminart/bench/kit-pairs/`) on one lab-m grant (chas, AMD Threadripper
PRO 3975WX, JDK 25), each pair run A B A B, three forks a run, so each commit has six forks and time drift falls on both
sides. Role-kernel step, mean over six forks, with twice the standard error of the difference:

| change | commits | cARTWORD | KG14 |
|---|---|---|---|
| K51 | 099a1ca to 7150eb0 | -0.1 to +0.8% (each within 1.6%) | (no KG14 before K51) |
| K56 | 9b0dd4b to a8b6779 | +1.6 to +2.3% at B = 1 (2se 0.8 and 1.0%); +0.3 to +0.5% at B = 3 (within 0.6%) | +1.2 and +2.6% at 205 chunks (2se 1.0 and 0.8%); -2.0 and +1.2% at 3,609 (within 2.2%) |

K51's earlier figure of +3.9 to +5.0% (T2 `dyad_rdr/094-s1-kit-costs`, 7150eb0 against 099a1ca on chas, one fork per commit, not paired) does
not reproduce: on the paired run its cost is at most 2.2% (mean plus 2se, largest row). K56 has a small measured cost
on the small cases, at most 3.4% (mean plus 2se, KG14 205 chunks B = 3), and none measurable on the large ones. The
oracles moved -3.6 to +3.5% in the same run, so a difference below about 2% is not read as a cost. K57's own cost on
one circuit (`StagedStepBenchmark`: cARTWORD's modules through the plain AreaPair path and through the staged path with
an empty chain) is +0.9% at B = 1 (938 to 947 ns) and within its error at B = 3. A circuit with equilibrium populations
has no plain form, so the cost of its A' and equilibrium passes is part of the LAMINART step, reported after Phase 3.

The slow gates (`-Dsurefire.excludedGroups=none`, lab-remote) pass at 76a06f3: 139 run, 0 failures, 14 skipped (11
@Disabled, 3 opt-in property probes).

## Kit changes

Each change is one T2 record in `dyad_rdr`, named `kit-K<n>-<slug>`, with a view record from the other session. This RDR
owns K50, K51, K55, K56 and K57 (K52 and K54 are withdrawn; K53 is reopened and superseded by K56). RDR-094 owns K1 to K4 and K49 and below. The records are the source of
truth; this table is a pointer.

| Entry | Owner | What | Status |
| --- | --- | --- | --- |
| K1 per-cell signal coefficient (revision 2, Hill only) | 094 | per-cell coefficient on plain Hill | 095 view revision 2 neutral; 094 owner revision 2 |
| K2 per-population time step (revision 2, option a) | 094 | one global dt | settled, no kit change; 095 view revision 2 neutral |
| K3 parametric assembly (revision 3, sparse rows) | 094 | sparse rows; masking stays factored; no geometry in the kit (circuit level) | serves on revision 2; 095 relies on revision 3, view to be refreshed |
| K4 synapse state (revision 2, value stride) | 094 | frozen-weight layout with a value stride | neutral; 095 view revision 2 |
| K50 weighted sum from a sparse description (revision 3, ungated) | 095 | rows built from a description; no gated kind | built (54f0c29; review fixes 92b3009); 094 view on revision 3 serves, settled (`kit-K50-view-094`) |
| K51 additive population form (flag e) | 095 | eqs 19 and 21 without (1 - x) | built (7150eb0); 094 view serves (revision 2; 094 runs e = 0 on two STORE 2 populations), settled |
| K52 inter-area edge list | 095 | withdrawn for RDR-095 (Projection suffices) | withdrawn; 094 may keep it as its own |
| K53 front end outside the kit | 095 | reopened by the page-image check; superseded by K56 | 094 view neutral, settled (superseded) |
| K55 equilibrium populations (revision 3) | 095 | layer 6 and layer 4 pyramids at equilibrium, both areas; fixed order and cycle refusal (A1); RateCheck skips them (A2) | built (d534050; review fixes d0ad4cc, 3ee4f1b); 094 view accepts, with A1 and A2 adopted |
| K57 staged step order (revision 3) | 095 | phase A, integrated step, phase A' (sum W+ m at t+dt; R and L are in the chain), chain, equilibrium populations in K55 order, one swap; a circuit with no equilibrium populations steps bit for bit as AreaPair.step | built (26f4261; review fixes 8b27978, 249c786); 094 view accepts with B1 to B5, adopted |
| K56 front end in the circuit loop (revision 2) | 095 | LGN reads layer 6 each step; Product(coef, a, b) kind; S and C as circuit-level code; reopens K53 | built (a8b6779; review fixes b4d7573, 3b9a796); 094 view accepts the direction with three revisions, all adopted |
| K54 layer 4 inhibition list | 095 | withdrawn: eq 17 is a Layer23 instance | withdrawn (revision 2) |

Settled means an owner record and a view from the other session, with no conflict. All five owned changes are settled:
K50 revision 3 (094 view: serves), K51 (094 view: serves), K55 (accepted, with A1 and A2 adopted), K56 (the direction
accepted, with three revisions adopted) and K57 (accepted, with B1 to B5 adopted). K52 and K54 are withdrawn, and K53
is superseded by K56. Final status (2026-12-07): all five owned changes are built (commits in the table). The RDR was
gated in four rounds, passed round 4 on 2026-12-06, and was accepted the same day. Research 3's acknowledgement is
recorded (`dyad_rdr/095-research-3`).

## Finalization Gate

> Complete each item with a written response before
> marking this RDR as **Accepted**. Written responses
> prevent rubber-stamping and produce a review record.

### Contradiction Check

The round 3 and round 4 critiques listed bookkeeping contradictions (kit status, counts, the research 3 acknowledgement,
the year in line 28, the sigma2 equation, and the scope of the Gap 4 claim). They are corrected on 2026-12-07 (Revision
History). The equation form governs the layer 6 to 4 path (Gap 5), and the held-out figures choose nothing. The kit
changes are the five named in the table; the own-state factors come from the shunt, as the research 2 inventory shows.

### Assumption Verification

Four Critical Assumptions (listed above). Two are verified on 2026-12-07 (one global dt, sparse rows and K50); kernel
digitization is verified for the bins only, and its purpose clause is not met (the output envelope); the fourth, the additive form (K51), was verified in Phase 1. Each has a method and a decision rule.
Research 3 was classified assumed when it was written, because no figure value was digitized; Phase 0 has since
digitized them (`dyad_rdr/095-phase0`). Its acknowledgement is recorded (2026-12-06).

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| Shunt (decay, ceiling, floor, timeScale), Term kinds, TermSet, WeightedSum, Rows, Layer6/4/23, Projection, AreaPair | dyad kit (own code) | Source Search (research 2) |
| OdeFidelityChecker | dyad tests | Source Search (checked present) |

### Scope Verification

The Minimum Viable Validation (the Phase 2 expression test) is in scope for Phase 2 and cannot be deferred. The figure
gates in Phase 3 are in scope, with G2 and Fig 2 out of scope as stated.

### Cross-Cutting Concerns

- **Versioning**: the kit changes are versioned with RDR-094's through the shared record.
- **Build tool compatibility**: Maven, no new plugin.
- **Licensing**: AGPL header on new source files, per repository convention. No third-party code.
- **Deployment model**: N/A (library).
- **IDE compatibility**: N/A.
- **Incremental adoption**: each kit change lands once, with the existing gates as its first test.
- **Secret/credential lifecycle**: N/A.
- **Memory management**: the rows and the lattice are allocated at construction; the step allocates nothing (hot-loop contract, RDR-093).

### Proportionality

The document is long because the kit changes must be agreed with the other RDR. The Relationship and Alternatives sections
may be trimmed at accept, with the detail kept in the co-design record.

## References

- Raizada, R. D. S., & Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2. Visual
  Cognition (CAS/CNS TR-2000-008; DEVONthink 7D3DC63E). Volume and pages to be checked on a journal copy before acceptance.
- Grossberg, S., & Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in the
  laminar circuits of primary visual cortex. Vision Research, 40, 1413-1432. (Cited in the T3 text; not in T3.)
- Grossberg, S., & Williamson, J. R. (2001). A neural model of how horizontal and interlaminar connections of visual cortex develop into adult circuits that carry out perceptual grouping and learning. Cerebral Cortex, 11, 37-58. (Developmental model whose kernels are used here. In T3 as chunk dde32d02, filed under another document's title; the year follows the volume.)
- Grossberg, S., & Kazerounian, S. (2011). cARTWORD. (RDR-093.)
- Grossberg, S. (2021). A canonical laminar neocortical circuit whose bottom-up, horizontal and top-down pathways control
  attention, learning and prediction (T3 aaf64acf). Source of the "modulatory" wording in Gap 5, not of the equations.
- T2 `dyad_rdr/095-research-1` to `095-research-4`; T2 `dyad_rdr/kit-codesign-094-095` and the kit records K1 to K4,
  K50, K51, K53, K55, K56 and K57 (and withdrawn K52, K54) with their views, and the commits named in Kit changes.
- RDR-093 and its post-mortem; RDR-094.

## Revision History

- 2026-12-06: drafted (create stage).
- 2026-12-06: page-image check by 094 (dyad_rdr/095-check-2-page-images-094, requested by Sam). Applied: time
  constants read as rates (timeScale = 1/delta; the fastest integrated populations are s and v); layer 6 and layer 4
  pyramids and V2's x and y at equilibrium (K55); LGN inside the loop (K56, reopens K53); Visual Cognition 2001 cited,
  not Cerebral Cortex 2003; sigma2 = 0.5 printed; the earlier Euler bound withdrawn. Gate state reset: the fix checks
  on 3d72cef and 6fb3cc7 do not cover this text, and the gate must run again.
- 2026-12-06: revised after 094's views on K50 to K53 and revision 2 of K1 to K4. K50 premise corrected to an extension of
  WeightedSum; K3 masking claim corrected.
- 2026-12-06: revised after the round 1 gate critique (ART critique record `ART/critique-4b41a04-ART-q1c2.2-2026-12-06-r1`):
  K50 gated kind withdrawn (the shunt supplies the own-state factor); K52 withdrawn (Projection suffices); K54 added
  then withdrawn (eq 17 is a Layer23 instance, option b, no kit change); layer 6 to 4 reading decided by equation and held
  out of selection; held-out set, Phase 0 tolerance and front-end phase stated. Gate round 2 pending the author's
  acknowledgement that research 3 is assumed.
- 2026-12-06: Gate round 1 — BLOCKED (1 Critical, 5 Significant, 1 ship-blocker(s)); blob `7bffbd376239`; critique `dyad_rdr/095-gate-critique-2026-12-06-r1`.
- 2026-12-06: Gate round 2 — PASSED (0 Critical, 0 ship-blocker(s); 7 Significant carried as residuals); blob `c8f96ec1bf76`; critique `dyad_rdr/095-gate-critique-2026-12-06-r2`.
- 2026-12-06: Gate round 3 — PASSED (0 Critical, 0 ship-blocker(s); 5 Significant carried as residuals); blob `3bc989aa72db`; critique `dyad_rdr/095-gate-critique-2026-12-06-r3`.
- 2026-12-06: Gate round 4 — PASSED (0 Critical, 0 ship-blocker(s); 2 Significant carried as residuals); blob `21fd1a072604`; critique `dyad_rdr/095-gate-critique-2026-12-06-r4`.
- 2026-12-06: Accepted. Residuals dispositioned by bead: ART-i441 (Phase 2 equation coverage), ART-rx7r (colour-bar branch and calibration rule), ART-7ouq (calibration scope and G2 / Fig 2 narrowing: RDR wording kept, approved by Sam; difference carried into planning), ART-svjm (round-2 test and step items), ART-07bb (bookkeeping), ART-9lth (eq 7 index reading), ART-7w5c (Gap 4 claim scope).
- 2026-12-07: Phase 3 result recorded: kit faithful, figures not reproduced at the printed parameters (V2 bifurcation).
  The search for the difference moves to RDR-096.
- 2026-12-07: Close critique (`ART/critique-2044ad9-none-2026-12-07-r1`, partial, 0 Critical, 6 Significant)
  addressed: Gap 4 closes split, and the round 1 revision's narrowing of Gap 4 (3fa8c1b) is named; Critical
  Assumption 1 verified for the bins only, with the output envelope; G4 and G5 scored under research 3's restored
  criteria; attention measured on and off (it does not enhance); Fig 1c amounts side by side; the Fig 1 mirror
  asymmetry recorded; lattice index and kernel assembly named as outside the kit. Residual wording for lamina-dd6,
  lamina-9jj and lamina-jc5 (eq 7 reading, step order, mutations, Test Plan ordering). The round 1 revision also
  retitled Gap 4 from "has been reproduced" to "has been shown to run". Confirmation critique
  (`ART/confirm-255cc00-none-2026-12-07-r2`, partial, 3 wording Significants) fixed: Assumption 1 summary sites, G5
  threshold, attention wording. A convention error found by RDR-096 (candidates A3 and A6) reopens Gap 4's first claim.
- 2026-12-07: Kit changes built, with their commits: K50 54f0c29, K51 7150eb0, K55 d534050, K56 a8b6779, K57 26f4261
  (review fixes in Kit changes). Bookkeeping corrected (beads lamina-7gj and lamina-sxx): K50 view status; kit counts;
  research 3 acknowledgement; line 28 citation (Raizada & Grossberg 2001); Grossberg & Williamson year (2001, Cerebral
  Cortex 11, 37-58); sigma2 belongs to eq 10; the front end split between kit terms and circuit-level code in Closure
  of Gap 4; R1 read from the Fig 7 colour bars, not fitted; Phase 0 step bound measured (dt = 0.1).
- 2026-12-12: the K = 2 circuit's mirror asymmetry traced (lamina-8p5). The W+ and W- kernels (Figs 7a and 7b) differ from
  their mirror images by one grey level in 12 to 35 of 78 pairs, never more; T+'s off-diagonals print as .1282 and .1384
  and its diagonal as .9032 and .8443. This is the print's, not digitization noise: the figures are 13 x 13 indexed rasters
  read losslessly, a symmetric matrix quantises to symmetric levels (the H kernels, 136 of 136 and 210 of 210 pairs equal,
  show the figures do), and the W asymmetry has a structure (the both-axes-odd component keeps one sign over 15 of 15 and
  18 of 18 nonzero cells in the r = 2 kernels, and the W+ and W- figures agree on it, permutation p .005 to .02). The
  kernels are self-organised in Grossberg and Williamson (2000), and neither paper says they are symmetric. The values are
  left as printed. With the asymmetric part of W scaled by lambda, the left-right gap after 600 steps is 3e-7, 4.3e-3,
  8.6e-3 and 1.7e-2 at lambda 0, .25, .5 and 1: the code reflects exactly, and the gap is the data's, linearly. Removing
  the asymmetry by the mean of the four mirror images would change an entry by at most .75 grey level and the kernel by 1
  to 5% of its 2-norm. `LaminartSymmetryTest` tests the mirror invariant on the symmetrised circuit and the printed
  circuit's gap as linear in the asymmetry; `docs/laminart/audit/w-kernel-asymmetry.py` prints the measures.
