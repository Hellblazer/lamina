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
lamina-vk5 and set the pattern followed here: existing circuits stay bit-identical, and the cost is measured with
JMH.

## Context

### Background

The stack specification (`docs/research/stack-spec/`) read 116 papers and listed 27 kit gaps, ranked to put first
the smallest change that opens the most printed laws. G1 closed in RDR-104. S05 section 10 item 10 says a kit
decision on G3 and G4 is needed before the MST stage or the 1.12.382 competition is built.

### Technical Environment

`Kernels.shuntRate(x, decay, ceiling, floor, e, p, q)` and `Kernels.shuntEquilibrium` have 16 call lines in
`src/main` outside `Kernels.java`, in 10 classes (research 7). `Kernels.shuntEquilibrium` is its zero. The `Shunt` record holds a population's decay, ceiling, floor,
time scale and `e`. Two role kernels sum an array of inhibitory term sets into one q: `Layer23` (lines 61 to 67) and
`EquilibriumLayer` (lines 64 to 69). `Layer4` and `Layer6` take q from an off-surround (research 1).
`RateCheck`, off unless `-Dlamina.cortical.rateCheck=true`, bounds the step with
`gate (decay + e P + 2 Q) / timeScale`, the 2 because Q may sum the cell's own activity, and throws when a shunting
population moves by more than 1.5 in one step, on the premise that it stays between `-floor` and `ceiling`.
`CorticalStructureTest` fails the build on a boolean, enum or String field of the four role kernels (lines 42 to
49; population differences are "(possibly empty) pathway arrays", line 52), and on a second line in `src/main`,
`Kernels.java` included, that matches `(a + b) *` or `(a - b) *` (lines 91 to 102; research 7). There are 8 constructions of `Layer23` or
`EquilibriumLayer` in `src/main`.

## Research Findings

### Investigation

Read: `Kernels.java` lines 47 to 72, `Shunt.java`, `Layer4`, `Layer23`, `EquilibriumLayer`, `RateCheck.lambda`,
`Linear.java`, `Kg14Circuit` lines 188 to 223, S05 sections 4 and 8, P5 rows G3 and G4, and the equation rows of the
1.12.382, 1.12.384, 1.12.527, 1.89.25 and 1.12.330 extracts. The laws listed are those S05 and P5 cite; no wider
census of the 116 papers was made. T2 records `dyad_rdr/105-research-1` to `-8`.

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
  changes the next state when x is -0. *Source: research 6.*
- ⚠️ Documented (docs only; IEEE 754, not run). Subtracting +0 alone is exact: `y - 0f` equals y bit for bit for
  every float y, -0 included. So the existing rate minus an additive sum that starts at `0f` and adds no terms is the
  existing rate. A10's second floor folds into the additive sum: `-10(h + 0.1) K - 50 h R = -h (10 K + 50 R) - K`.
  *Source: research 7.*

### Critical Assumptions

- No law on the build path needs additive or second-floor inhibition in a `Layer4` or `Layer6` population. The
  cited laws are single-population competitions that fit `Layer23` or `EquilibriumLayer` [inferred; the S05 build
  has not chosen its role kernels]. If one does, its RDR extends K62 to that kernel.
- The additive terms the cited laws use are nonnegative rectified sums, except 1.12.382 A17's `- sum over S < s of
  n` and 1.12.384 A21's C9 sum of T over s < S, which read the activity unrectified and so excite when it is
  negative. The print is followed as written (research 8).
- No cited additive term reads the cell's own value. 1.12.382 A16 sums over D not d (`1.12.382.md` line 64); A17
  sums over D not d and over smaller scales (line 66); A10's K pool reads F, not h (line 52); 1.12.384 A21 weights
  the own direction by `w^de = 0` for e = d, defined in A20 (`1.12.384.md` line 80), and its C9 sum is over other
  scales (line 82). The kit does not enforce this; a law whose additive term reads the cell's own value states its own
  stability bound (research 8).

## Proposed Solution

### Approach

Add one inhibitory input to the shunting rate, an additive sum `qa`, written as the existing rate minus `qa` so the
shunting products keep one owner. `Layer23` and `EquilibriumLayer` always compute `qa` from a term array that is
empty for every existing population. A second floor folds into the same sum. There is no mode flag, and the role
kernels' cell loops gain a zero-trip term loop and a subtraction, not a branch.

### Technical Design

#### Kit record K62: an additive inhibitory input

- `Kernels.shuntRate(x, decay, ceiling, floor, e, p, q, qa)` returns `shuntRate(x, decay, ceiling, floor, e, p, q)
  - qa`: the existing rate, called, minus the additive sum. It writes no new shunting product, so
  `CorticalStructureTest`'s one-owner scan still finds one line. The seven-argument form is unchanged.
- `Kernels.shuntEquilibrium(decay, ceiling, floor, e, p, q, qa)` returns
  `(ceiling p - floor q - qa) / (decay + e p + q)`, the zero of the eight-argument rate. At `qa = 0f` its numerator is
  the existing one minus +0, which is exact (research 7).
- `Layer23` and `EquilibriumLayer` take one more term array, `additive`, beside `inhibition`, and always sum it into
  `qa` from `0f`; `Layer23`'s step always calls the eight-argument rate and `EquilibriumLayer`'s the seven-argument
  equilibrium. The existing constructors pass an empty array, so
  `qa` is `0f` and the rate and equilibrium are the existing ones bit for bit (research 7). The difference between
  populations is an array that may be empty, as the `CorticalStructureTest` javadoc at line 52 describes; there is
  no new field of boolean, enum or String type. `EquilibriumLayer` adds the `additive` terms to `reads`, so `terms()`
  returns drives, inhibition and additive, and `StagePlan` (line 85), which orders the staged step from `terms()`,
  sees them (research 8).
- A second floor folds into `additive`: a pool with gain k and floor C enters `inhibition` with coefficient k and
  `additive` with coefficient k C (research 5). The population's own floor is then 0. The printed term becomes two
  kit terms, which is the cost of having one new input instead of two.
- `RateCheck`: `lambda` is unchanged. It needs no `qa` term when `qa` does not read the cell's own value, which holds
  for every cited law (Critical Assumptions). `check` gains an overload that takes whether the population has
  additive terms, computed in `Layer23`'s step as `additive.length == 0` inside the existing `if (RateCheck.ON)`;
  it applies the 1.5 bound on one step's movement only to a population without them. With additive inhibition the
  cell is not held above `-floor` (the A16 loser settles at -1.9167), so the bound's premise does not hold for that
  population at any step. The existing seven-argument `check` stays, so `Layer4`, `Layer6`, `RateCheckTest` (17
  calls) and `KitChangesTest` (2) are unchanged; `EquilibriumLayer` does not call `check` (research 8). The
  `RateCheck` javadoc states the new rule. `RateCheck` is a debug check that folds away when off; the branch is
  inside it, not in a role kernel.
- 1.12.382 A16: `Shunt` floor 0 (unused, no shunted inhibition), `additive` = one `Rectified` term of coefficient 5
  per other direction. 1.12.382 A10: `Shunt` floor 0, `inhibition` = the K pool at 10 and the opponent term at 50,
  `additive` = the K pool at 1, time scale 1/20. 1.12.384 A21 [inferred, not built]: its C9 sum is a `Linear` term
  over the nearer scale, but its D9 sum weights other directions across space by a Gaussian `P`, and no kit term type
  is shown to carry it (S05 line 93 notes a related missing source shift). K62 gives A21 its additive input; the D9
  term is that law's own RDR.

### Existing Infrastructure Audit

`Kernels.shuntRate`, `shuntEquilibrium`, `Shunt`, `Layer23`, `EquilibriumLayer` and its `terms()`, `StagePlan`,
`RateCheck`, `TermSet`, `CorticalStructureTest`, and the cARTWORD, LIST PARSE, KG14 and LAMINART bit-identity tests. `Shunt` does not
change.

### Decision Rationale

One additive input covers both gaps: Gap 1 directly, Gap 2 by folding the second floor. Writing it as the existing
rate minus `qa` keeps one owner of the shunting products, and feeding it from an always-present array keeps the
role kernels free of mode flags while every existing step stays bit-identical, since subtracting +0 is exact.

## Alternatives Considered

### Alternative 1: An inhibitory x coefficient d, as P5 row G3 proposes

`-(d x + C) Q` with d a parameter. Pros: smallest change. Cons: covers Gap 1 at d = 0 but not Gap 2, and every
d above 0 is already expressible (Gap 3).

### Alternative 2: Two new inputs, a floor-zero shunted pool and an additive pool, chosen by a field

The round 1 draft. Pros: A10's K pool stays one kit term. Cons: the per-population `boolean` fails
`CorticalStructureTest` lines 42 to 49; the floor-zero pool adds `x * qx`, which is not bit-identical at `qx = 0`
(research 6); and research 5 shows the second input is not needed.

### Alternative 3: Separate role kernels for additive inhibition

New classes beside `Layer23` and `EquilibriumLayer`, as K55 made `EquilibriumLayer` a separate class. Pros: the
existing cell loops are not touched at all. Cons: two more role kernels that duplicate the step of the existing
ones, which the structure tests would have to learn. Rejected because the empty-array route leaves the existing
steps bit-identical anyway; its cost is measured in Step 4, and a measurable cost reopens this alternative.

### Alternative 4: Rewrite the existing kernel as `-x Qx - Qa` for every caller

Pros: one shunting form. Cons: `(x + C) Q` and `x Q + C Q` round differently, so every existing digest changes.

### Alternative 5: Subtract in a separate population

Pros: no kit change. Cons: a different circuit from the printed cell, against the ODE fidelity rule.

### Briefly Rejected

A per-cell list of (coefficient, floor) pairs: allocation and an inner loop in the step, where one sum does.

## Trade-offs

### Consequences

`Kernels` holds an eight-argument rate that calls the seven-argument one, and a seven-argument equilibrium beside
the six-argument one.
`Layer23` and `EquilibriumLayer` evaluate one more term array per cell, empty in every existing circuit. A printed
pool with a nonzero floor next to another pool becomes two kit terms.

### Risks and Mitigations

- The two equilibria drift apart (RDR-093 failure 9). Mitigation: a test that each equilibrium is a zero of its
  rate, and that the new rate and equilibrium at `qa = 0f` equal the existing ones bit for bit over a sweep of x, p
  and q that includes -0.
- A cell with additive inhibition has no lower bound and can run negative without limit. Mitigation: the A16
  fidelity test asserts the printed negative equilibrium of the losing cell, so the unbounded side is exercised.
- The empty additive array costs a loop test and a subtraction per cell in the two layers. Mitigation: JMH on an
  existing step before and after.

## Implementation Plan

### Step 1: Tests first

- Kernel tests: the new rate and equilibrium against hand values; bit equality with the existing rate and
  equilibrium at `qa = 0f`, -0 included; each equilibrium is a zero of its rate.
- `RateCheckTest`: an increment above 1.5 throws for a population without additive terms and does not throw for one
  with them.
- `EquilibriumLayer.terms()` includes the `additive` terms.
- 1.12.382 A16 fidelity: two directions with fixed M = (1, 0.2). The equilibrium is `n_1 = M_1 / (1 + M_1) = 0.5`,
  since `[n_2]+ = 0`, and `n_2 = (0.2 - 5 (0.5)) / 1.2 = -1.9167`. The test drives a `Layer23` population to it from
  rest, with `RateCheck` on.
- 1.12.382 A10 fidelity: fixed pools P, K, R give `h = (P - K) / (1 + P + 10 K + 50 R)`. An `EquilibriumLayer` and a
  stepped `Layer23` both reach it, with the K pool folded as the mapping says.

### Step 2: The change

K62 in `Kernels`; the `additive` array in `Layer23` and `EquilibriumLayer`, and in `EquilibriumLayer.terms()`; the
`RateCheck.check` overload and javadoc; the `EquilibriumLayer` class javadoc, whose "no branch enters its cell loop"
becomes "no branch; one zero-trip term loop". Correct P5
rows G3 and G4: the gap is d = 0 (Gap 3), and the second floor folds into the additive input (Gap 2).

### Step 3: Bit-identity and the default build

Every digest test unchanged; default build through `lab-remote`, and a clean `git archive` build of the commit.

### Step 4: Cost

JMH: `Kg14StepBenchmark` (its chunk field is a `Layer23`) before and after, alternating, in one grant.

## Success Criteria

- [ ] 1.12.382 A16 and A10 run on the kit, each with a fidelity test against its analytical equilibrium.
- [ ] Every existing circuit bit-identical; every digest test unchanged.
- [ ] P5 rows G3 and G4 corrected.
- [ ] Step cost measured and recorded.

## Revision History

- 2026-12-15: Draft created.
- 2026-12-15: Research 1 to 6 recorded; 1.12.527 eq 33 removed from Gap 1 (its inhibition is inside the ceiling
  bracket); Gap 3 rewritten from the KG14 code; design set as K62 with a per-population choice of form.
- 2026-12-16: Gate round 1 — BLOCKED (2 Critical, 3 Significant, 1 ship-blocker(s)); blob `ed91850836c3`; critique `dyad_rdr/105-gate-critique-2026-12-16-r1`.
- 2026-12-16: Gate round 2 — BLOCKED (1 Critical, 1 Significant, 1 ship-blocker(s)); blob `db916e9acd08`; critique `dyad_rdr/105-gate-critique-2026-12-16-r2`.
