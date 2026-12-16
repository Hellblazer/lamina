---
title: "Additive inhibition on a shunted cell"
id: RDR-105
type: Feature
status: draft
priority: high
author: lamina
reviewed-by: self
created: 2026-12-15
related_issues: [lamina-vk5]
---

# RDR-105: Additive inhibition on a shunted cell

## Problem Statement

The kit's one shunting equation, `Kernels.shuntRate`, is `-A x + (B - e x) P - (x + C) Q`. A shunting cell has
its excitation scaled by the room left below the ceiling B and its inhibition scaled by its distance above the floor
-C. The excitatory side already has a switch: kit record K51 added `e`, so `e = 0` makes the drive additive
(`B P`, no dependence on x). The inhibitory side has no switch. Its x coefficient is fixed at 1, and it takes one
inhibitory input Q with one floor C. Several printed laws cannot be written on it, and the stack specification
lists them as kit gaps G3 and G4 (`docs/research/stack-spec/spec-parts/P5-kit-coverage-and-build-order.md`, rows
G3 and G4; ranked second and third in `specification.md` section 6).

Two terms used below. "Additive inhibition" is a subtracted term `-k Q` whose size does not depend on the cell's
own activity x. "Shunted inhibition" is `-(x + C) Q`, whose size does.

### Enumerated gaps to close

#### Gap 1: No inhibition that is additive on a shunted cell

These printed laws shunt their excitation and subtract inhibition additively, as read in S05 sections 4 and 8
(`docs/research/stack-spec/subsystems/S05-motion.md`, lines 130 to 142 and 309 to 313):

- Berzhanskaya, Grossberg and Mingolla 2007 (1.12.382) eq A16: `dn/dt = -n + (1 - n) M - 5 sum over D not d of [n^D]+`.
- Same paper, eq A17: an additive 0.01-weighted opponent term on a shunted MST cell (S05 line 313; not re-read
  here).
- 1.12.384 eq A21 (S05 line 142):
  `dT/dt = A9(-T + (1 - T) M (1 + O) - D9 sum w [T]+ P - C9 sum over s < S of T)`, with A9 = 400, D9 = 10, C9 = 1
  and no floor.
- The binocular boundary of 1.12.527 eq 33, which its extract calls "shunting excitation with additive
  inhibition".

With `shuntRate` as it is, the inhibitory term is always multiplied by `(x + C)`. The nearest the kit comes is to
compute the subtracted term in a separate leaky population (`ListParseMotorCircuit`, lines 100 and 109), which is
a different circuit, not the printed cell.

#### Gap 2: No second inhibitory floor in one stage

1.12.382 eq A10 is `dh/dt = 20[-h + (1 - h) sum F J - 10(h + 0.1) sum F K - 50 h F^DO]` (S05 line 109). It has two
inhibitory pools: one with floor 0.1 and one with floor 0. One `shuntRate` call takes one Q with one floor. 1.12.384
eq A21 above also has two inhibitory pools, both additive, with different gains D9 and C9; those two can be summed
into one Q before the call, so A10 is the case that cannot.

#### Gap 3: The specification's free inhibitory coefficient may not be a gap

P5 row G3 states the gap as "the inhibitory x coefficient is fixed at 1" and cites ART 2 eq 1 (1.89.25,
`-(C + D V) J^-`, with D free) and KG14 eq 6 (1.12.330, `-E(c_j + F)[...]`). For any coefficient d other than 0,
`-(d x + C) Q` equals `-(x + C/d)(d Q)`: the coefficient folds into Q and the floor, and the existing kernel carries
it. Only d = 0 cannot be folded, and d = 0 is Gap 1. [inferred, by algebra; no circuit run] The RDR must say which
reading it builds and correct P5 row G3 if the general coefficient is not needed.

## Relationship to Prior RDRs

RDR-093 built `Kernels.shuntRate` as the one owner of the shunting equation, after the survey found the floor sign
drifting across hand-written copies (its failure 9). RDR-095 added K51, the drive's saturation weight `e`, the
precedent for a 0-or-1 coefficient that is a number in the kernel, not a branch. RDR-104 (K61) is the previous kit
gap of epic lamina-vk5 and set the pattern this RDR follows: an overload or a new argument, existing circuits
bit-identical, the cost measured with JMH.

## Context

### Background

The stack specification (`docs/research/stack-spec/`) read 116 papers for the cortical stack and listed 27 kit
gaps. The ranking puts first the smallest change that opens the most printed laws. G1 (the linear learning gate)
closed in RDR-104. G3 and G4 come next. The motion stream (S05) needs both before its MT, MST or 1.12.382
competition stage can be built, and S05 section 10 item 10 says a kit decision is needed first.

### Technical Environment

`Kernels.shuntRate(x, decay, ceiling, floor, e, p, q)` has 17 call sites in `src/main` outside `Kernels.java`, in
12 classes: the role kernels `Layer4`, `Layer6`, `Layer23`, `EquilibriumLayer`, the gate `RateGate`, the LIST PARSE
fields (`PresentPosition`, `MotorPlanField`, `PlanSelectionField`, `RankMap`) and the lightness front end
(`PhotoreceptorAdaptation`, `BhlawAnchoring`, `CenterSurroundContrast`). `Kernels.shuntEquilibrium` is its zero and
must change with it. The `Shunt` record holds a population's decay, ceiling, floor, time scale and `e`.
`CorticalStructureTest` fails the build on `(a + b) *` or `(a - b) *` outside `Kernels.shuntRate`.

## Research Findings

### Investigation

Read for this draft: `Kernels.java` lines 47 to 72, `Shunt.java`, the S05 sections cited above, the P5 rows G3 and
G4, the 1.89.25 and 1.12.330 extracts' equation rows, and the call sites by grep. Not yet read: 1.12.382 A17 and
1.12.527 eq 33 against their rendered pages; how each role kernel builds Q from its terms.

### Key Discoveries

- The inhibitory side can be written as `-x Q_s - Q_a`, with `Q_s = sum d_k Q_k` (the part that scales with x) and
  `Q_a = sum C_k Q_k` (the part that does not). Additive inhibition is a pool with d = 0; 1.12.382 A10 is
  `Q_s = 10 sum F K + 50 F^DO`, `Q_a = 0.1 * 10 sum F K`. One form covers Gaps 1 and 2. [inferred, by algebra]
- In float arithmetic `(x + C) * Q` and `x * Q + C * Q` round differently, so the existing form must keep its
  expression for existing circuits to stay bit-identical. A new form is a new function or overload, not a rewrite
  of the old one.
- The equilibrium of the decomposed form is `(B P - Q_a) / (A + e P + Q_s)`.

### Critical Assumptions

- That no circuit on the build path needs a state-dependent floor beyond the sum above. To check: read the S01,
  S09 and S10 laws P5 lists under G3.
- That the role kernels can carry two inhibitory sums per cell without a per-term branch in the step. To check:
  read how `Layer4` and `Layer23` reduce their terms into q.

## Proposed Solution

### Approach

Add a decomposed shunting rate beside the existing one and leave the existing one untouched. A term gets a way to
say which inhibitory sum it feeds, as data in its description.

### Technical Design

Kit record K62 (draft): `Kernels.shuntRate(x, decay, ceiling, e, p, qs, qa)` returns
`-decay x + (ceiling - e x) p - x qs - qa`, and `Kernels.shuntEquilibrium` gains its matching zero. The seven
argument form with a floor stays as it is, so every existing call site and digest is unchanged. How a role kernel
routes a term to `qs` or `qa` is open; see Critical Assumptions.

### Existing Infrastructure Audit

`Kernels.shuntRate`, `shuntEquilibrium`, `Shunt`, `CorticalStructureTest`, the cARTWORD, LIST PARSE, KG14 and
LAMINART bit-identity tests.

### Decision Rationale

Draft; no decision yet.

## Alternatives Considered

### Alternative 1: An inhibitory x coefficient d, as P5 row G3 proposes

`-(d x + C) Q` with d a parameter. It covers Gap 1 at d = 0 but not Gap 2, and by Gap 3 any d other than 0 is
already expressible. Pros: smallest change. Cons: leaves A10 unbuildable.

### Alternative 2: Subtract in a separate population

Compute the additive term in a leaky population and feed it in. Cons: a different circuit from the printed cell,
against the ODE fidelity rule.

### Briefly Rejected

A list of (coefficient, floor) pairs per cell: allocation and a loop per cell in the step.

## Trade-offs

### Consequences

Two shunting forms in `Kernels` instead of one. The source scan must allow the new form.

### Risks and Mitigations

A second form reopens RDR-093 failure 9 (copies drifting). Mitigation: both forms in `Kernels`, a test that the
decomposed form with `qs = Q`, `qa = C Q` agrees with the old form to rounding.

## Implementation Plan

### Step 1: Tests first

Analytical equilibria of the decomposed form; agreement with the old form at `qs = Q`, `qa = C Q`; a fidelity test
of 1.12.382 A16 on a small direction field against its printed equilibrium.

### Step 2: The change

K62 in `Kernels`, then term routing in the role kernels.

### Step 3: Bit-identity and the default build

Every digest test unchanged; default build on `lab-remote`.

### Step 4: Cost

JMH on the step of one existing circuit before and after.

## Success Criteria

- [ ] 1.12.382 A16 and A10 can be written on the kit, each with a fidelity test.
- [ ] Every existing circuit bit-identical.
- [ ] P5 row G3 corrected or confirmed by Gap 3's finding.
- [ ] Step cost measured and recorded.

## Revision History

- 2026-12-15: Draft created.
