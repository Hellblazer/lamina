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

The kit's one shunting equation, `Kernels.shuntRate`, is `-A x + (B - e x) P - (x + C) Q`. In a shunting cell the
excitation P is scaled by the room left below the ceiling B, and the inhibition Q by the cell's distance above the
floor -C. The excitatory side already has a switch: kit record K51 added `e`, so `e = 0` makes the drive additive.
The inhibitory side has none. It takes one inhibitory input Q with one floor C, and Q is always multiplied by
`(x + C)`. The stack specification lists this as kit gaps G3 and G4
(`docs/research/stack-spec/spec-parts/P5-kit-coverage-and-build-order.md`, rows G3 and G4; ranked second and third
in `specification.md` section 6). The motion stream (S05) cannot build its competition, MT or MST stages without it.

Two terms used below. Additive inhibition is a subtracted term `-k Q` whose size does not depend on the cell's own
activity x. Shunted inhibition is `-(x + C) Q`, whose size does.

### Enumerated gaps to close

#### Gap 1: No inhibition that is additive on a shunted cell

Three printed laws shunt their excitation and subtract their inhibition additively (research 4, read from the
extracts, whose appendix pages were rendered):

- 1.12.382 eq A16: `dn/dt = -n + (1 - n) M - 5 sum over D not d of [n^D]+`. The extract notes the inhibition is
  "not multiplied by n" (`docs/research/stack-spec/papers/1.12.382.md`, line 64).
- 1.12.382 eq A17: the two-scale MST cell, with `-0.01 sum Z [n]+ P` and `- sum over S < s of n`, both additive
  (line 66).
- 1.12.384 eq A21: `dT/dt = A9(-T + (1 - T) M (1 + O) - D9 sum w [T]+ P - C9 sum over s < S of T)`, with A9 = 400,
  D9 = 10, C9 = 1 and no floor (`1.12.384.md`, line 82).

The nearest the kit comes is to compute the subtracted term in a separate leaky population (`ListParseMotorCircuit`,
lines 100 and 109). That is a different circuit from the printed cell.

#### Gap 2: No second inhibitory floor in one cell

1.12.382 eq A10 is `dh/dt = 20[-h + (1 - h) sum F J - 10(h + 0.1) sum F K - 50 h F^DO]` (`1.12.382.md`, line 52). It
has two shunted inhibitory pools, one with floor 0.1 and one with floor 0. One `shuntRate` call takes one Q with one
floor.

#### Gap 3: The specification overstates G3

P5 row G3 states the gap as "the inhibitory x coefficient is fixed at 1" and cites ART 2 eq 1 (1.89.25,
`-(C + D V) J^-`) and KG14 eq 6 (1.12.330, `-E(c_j + F)[...]`). With Q nonnegative, any coefficient d above 0 folds:
`-(d x + C) Q = -(x + C/d)(d Q)` (research 5, by algebra). KG14's E is already built that way: `Kg14Circuit` sets the
floor to F and multiplies E into the inhibitory term coefficients (lines 220 to 223; research 2). Only d = 0, Gap 1,
is new. The P5 row must be corrected to say so.

## Relationship to Prior RDRs

RDR-093 built `Kernels.shuntRate` as the one owner of the shunting equation after its survey found the floor sign
drifting across hand-written copies (survey failure 9). RDR-095 added K51, the drive's saturation weight `e`: a
coefficient that is a number in the kernel, not a branch. RDR-104 (K61) closed the previous kit gap of epic
lamina-vk5 and set the pattern followed here: the new form is chosen once per population, existing circuits stay
bit-identical, and the cost is measured with JMH.

## Context

### Background

The stack specification (`docs/research/stack-spec/`) read 116 papers and listed 27 kit gaps, ranked to put first
the smallest change that opens the most printed laws. G1 closed in RDR-104. S05 section 10 item 10 says a kit
decision on G3 and G4 is needed before the MST stage or the 1.12.382 competition is built.

### Technical Environment

`Kernels.shuntRate(x, decay, ceiling, floor, e, p, q)` has 17 call sites in `src/main` outside `Kernels.java`, in
12 classes. `Kernels.shuntEquilibrium` is its zero. The `Shunt` record holds a population's decay, ceiling, floor,
time scale and `e`. Two role kernels sum an array of inhibitory term sets into one q: `Layer23` (lines 61 to 67) and
`EquilibriumLayer` (lines 64 to 69). `Layer4` and `Layer6` take q from an off-surround (research 1).
`RateCheck.lambda` bounds the step with `decay + e P + Q` over the time scale. `CorticalStructureTest` fails the
build on `(a + b) *` or `(a - b) *` outside `Kernels.shuntRate`. There are 8 constructions of `Layer23` or
`EquilibriumLayer` in `src/main`.

## Research Findings

### Investigation

Read: `Kernels.java` lines 47 to 72, `Shunt.java`, `Layer4`, `Layer23`, `EquilibriumLayer`, `RateCheck.lambda`,
`Linear.java`, `Kg14Circuit` lines 188 to 223, S05 sections 4 and 8, P5 rows G3 and G4, and the equation rows of the
1.12.382, 1.12.384, 1.12.527, 1.89.25 and 1.12.330 extracts. The laws listed are those S05 and P5 cite; no wider
census of the 116 papers was made. T2 records `dyad_rdr/105-research-1` to `-6`.

### Key Discoveries

- ✅ Verified (source search). No role kernel has a second inhibitory sum or an additive one. `Layer23` and
  `EquilibriumLayer` sum their inhibition terms into one q; `Layer4` and `Layer6` use an off-surround.
  *Source: research 1.*
- ✅ Verified (source search). KG14 eq 6's E is built by folding it into the term coefficients, so it is not a gap.
  *Source: research 2, `Kg14Circuit.java` lines 220 to 223.*
- ✅ Verified (source search). 1.12.527 eq 33, which its extract describes as "shunting excitation with additive
  inhibition", prints the inhibition inside the `(1 - B)( ... )` bracket (p. 28, rendered at 190 dpi). The inhibition
  is scaled by the room below the ceiling, so the kit carries it today as a signed drive with a negative `Linear`
  coefficient. It is not a case for this RDR. *Source: research 3, `1.12.527.md` line 75.*
- ✅ Verified (source search). 1.12.382 A16, A17 and 1.12.384 A21 need additive inhibition; 1.12.382 A10 needs two
  floors, 0.1 and 0; 1.12.384 A16 (floor 1) fits the kernel today. *Source: research 4.*
- ⚠️ Documented (docs only; algebra, not run). A pool with floor C_k and gain k_k splits exactly into
  `x (k_k Q_k) + k_k C_k Q_k`. So `-x Qx - Qa` with `Qx = sum k_k Q_k` and `Qa = sum k_k C_k Q_k` covers any number
  of floors, and a positive x coefficient folds. *Source: research 5.*
- ⚠️ Documented (docs only; IEEE 754, not run). Appending `- x qx - qa` to the existing expression with both zero is
  not bit-identical in every case: `x * 0f` is -0 for negative x, and an old rate of exactly -0 then becomes +0, which
  changes the next state when x is -0. Existing populations must keep the existing call. *Source: research 6.*

### Critical Assumptions

- No law on the build path needs additive or second-floor inhibition in a `Layer4` or `Layer6` population. The
  cited laws are single-population competitions that fit `Layer23` or `EquilibriumLayer` [inferred; the S05 build
  has not chosen its role kernels]. If one does, its RDR extends K62 to that kernel.
- The additive terms the cited laws use are nonnegative rectified sums, except A17's `- sum over S < s of n`, which
  reads n unrectified and so excites when n is negative. The print is followed as written.

## Proposed Solution

### Approach

Add an extended shunting rate beside the existing one, with two more inhibitory inputs: a pool shunted at floor 0
(scaled by x) and an additive pool. A population chooses the extended form once, at construction, when it is given
terms for either pool. Every existing population keeps the existing call.

### Technical Design

#### Kit record K62: additive and floor-zero inhibition

- `Kernels.shuntRate(x, decay, ceiling, floor, e, p, q, qx, qa)` returns
  `-decay x + (ceiling - e x) p - (x + floor) q - x qx - qa`. The seven-argument form is unchanged.
- `Kernels.shuntEquilibrium(decay, ceiling, floor, e, p, q, qx, qa)` returns
  `(ceiling p - floor q - qa) / (decay + e p + q + qx)`.
- `Layer23` and `EquilibriumLayer` get a constructor overload with two more term arrays: `floorZero` (summed into
  qx) and `additive` (summed into qa). The existing constructors delegate with empty arrays. A final field
  `extended`, true when either array is non-empty, selects the nine-argument call in the step. This is a branch on
  description data fixed at construction, as K61's `linearGate` is, not a branch on a circuit.
- `RateCheck.lambda` gains qx on the extended path: `decay + e P + Q + Qx`. Qa does not depend on x and does not
  enter the bound. With additive inhibition the cell has no lower bound, which the javadoc states.
- The printed laws map term by term. 1.12.382 A16: no shunted pool, `additive` = one `Rectified` term of coefficient
  5 per other direction. A10: `Shunt` floor 0.1, `inhibition` = the K pool with coefficient 10, `floorZero` = the
  opponent term with coefficient 50, time scale 1/20. 1.12.384 A21: `additive` = the D9 and C9 sums, time scale
  1/A9.

### Existing Infrastructure Audit

`Kernels.shuntRate`, `shuntEquilibrium`, `Shunt`, `Layer23`, `EquilibriumLayer`, `RateCheck`, `TermSet`,
`CorticalStructureTest`, and the cARTWORD, LIST PARSE, KG14 and LAMINART bit-identity tests. `Shunt` does not
change.

### Decision Rationale

The decomposed form covers both gaps with one kernel and keeps the floor of the existing pool as printed, so each
printed term stays one kit term. Choosing the form at construction keeps every existing step on its existing
expression, which is the only way to guarantee bit-identity given research 6.

## Alternatives Considered

### Alternative 1: An inhibitory x coefficient d, as P5 row G3 proposes

`-(d x + C) Q` with d a parameter. Pros: smallest change. Cons: covers Gap 1 at d = 0 but not Gap 2, and every
d above 0 is already expressible (Gap 3).

### Alternative 2: Rewrite the existing kernel as `-x Qx - Qa` for every caller

Pros: one shunting form. Cons: `(x + C) Q` and `x Q + C Q` round differently, so every existing digest changes.

### Alternative 3: Subtract in a separate population

Pros: no kit change. Cons: a different circuit from the printed cell, against the ODE fidelity rule.

### Briefly Rejected

A per-cell list of (coefficient, floor) pairs: allocation and an inner loop in the step, where two sums do.

## Trade-offs

### Consequences

`Kernels` holds two forms of the shunting equation. Both stay in `Kernels`, so the source scan still finds no
shunting product elsewhere. `Layer23` and `EquilibriumLayer` carry a constructor overload each.

### Risks and Mitigations

- The two forms drift apart (RDR-093 failure 9). Mitigation: a test that the nine-argument form with qx = qa = 0
  agrees with the seven-argument form to rounding over a sweep of x, p and q, and that both equilibria are zeros of
  their rates.
- A cell with additive inhibition has no lower bound and can run negative without limit. Mitigation: the A16
  fidelity test asserts the printed negative equilibrium of the losing cell, so the unbounded side is exercised.
- The extended check costs a branch per cell in the two layers. Mitigation: JMH on an existing step before and after.

## Implementation Plan

### Step 1: Tests first

- Kernel tests: the nine-argument rate and equilibrium against hand values; agreement with the seven-argument form
  at qx = qa = 0; each equilibrium is a zero of its rate.
- 1.12.382 A16 fidelity: two directions with fixed M = (1, 0.2). The equilibrium is `n_1 = M_1 / (1 + M_1) = 0.5`,
  since `[n_2]+ = 0`, and `n_2 = (0.2 - 5 (0.5)) / 1.2 = -1.9167`. The test drives a `Layer23` population to it.
- 1.12.382 A10 fidelity: fixed pools P, Q, R give `h = (P - Q) / (1 + P + 10 Q + 50 R)`. An `EquilibriumLayer` and a
  stepped `Layer23` both reach it.

### Step 2: The change

K62 in `Kernels`, then the constructor overloads, the `extended` field and the `RateCheck` change in `Layer23` and
`EquilibriumLayer`. Correct P5 row G3 to say the gap is d = 0 and the second floor (Gap 3).

### Step 3: Bit-identity and the default build

Every digest test unchanged; default build through `lab-remote`, and a clean `git archive` build of the commit.

### Step 4: Cost

JMH: `Kg14StepBenchmark` (its chunk field is a `Layer23`) before and after, alternating, in one grant.

## Success Criteria

- [ ] 1.12.382 A16 and A10 run on the kit, each with a fidelity test against its analytical equilibrium.
- [ ] Every existing circuit bit-identical; every digest test unchanged.
- [ ] P5 row G3 corrected.
- [ ] Step cost measured and recorded.

## Revision History

- 2026-12-15: Draft created.
- 2026-12-15: Research 1 to 6 recorded; 1.12.527 eq 33 removed from Gap 1 (its inhibition is inside the ceiling
  bracket); Gap 3 rewritten from the KG14 code; design set as K62 with a per-population choice of form.
