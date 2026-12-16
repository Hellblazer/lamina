---
title: "Additive inhibition on a shunted cell"
id: RDR-105
type: Feature
status: closed
closed_date: 2026-12-16
accepted_date: 2026-12-16
priority: high
author: lamina
reviewed-by: self
created: 2026-12-15
related_issues: [lamina-vk5]
---

# RDR-105: Additive inhibition on a shunted cell

## Problem Statement

The kit is lamina's set of reusable circuit parts; its one shunting equation, `Kernels.shuntRate`, is
`-A x + (B - e x) P - (x + C) Q`, with decay A, ceiling B, floor C (for nonnegative P and Q the cell is held above
-C), drive P, inhibition
Q and the drive's saturation weight e (kit record K51; `e = 0` makes the drive additive). In a shunting cell the
drive is scaled by the room left below the ceiling, and the inhibition by the cell's distance above the floor.

Two terms used below. Additive inhibition is a subtracted term `-k Q` whose size does not depend on the cell's own
activity x. Shunted inhibition is `-(x + C) Q`, whose size does.

The stack specification (`docs/research/stack-spec/`, built from 127 paper extracts, which lists the parts the kit
lacks as numbered gaps) records two missing kit parts here: G3, a free inhibitory x coefficient, and G4, additive
inhibition with two inhibitory floors (`spec-parts/P5-kit-coverage-and-build-order.md`, rows G3 and G4; ranked
second and third in `specification.md` section 6). P5 line 59 says the motion stream (subsystem S05) needs G3 or G4.
This RDR asks whether the kit must change for them.

### Enumerated gaps to close

#### Gap 1: No way stated to build the printed cell with additive inhibition

Three printed laws shunt their excitation and subtract their inhibition additively (research 4, read from the
extracts, whose appendix pages were rendered):

- 1.12.382 eq A16: `dn/dt = -n + (1 - n) M - 5 sum over D not d of [n^D]+`. The extract notes the inhibition is
  "not multiplied by n" (`docs/research/stack-spec/papers/1.12.382.md`, line 64).
- 1.12.382 eq A17: the two-scale MST cell, with `-0.01 sum Z [n]+ P` and `- sum over S < s of n`, both additive
  (line 66).
- 1.12.384 eq A21: `dT/dt = A9(-T + (1 - T) M (1 + O) - D9 sum w [T]+ P - C9 sum over s < S of T)`, with A9 = 400,
  D9 = 10, C9 = 1 and no floor (`1.12.384.md`, line 82).

`S05-motion.md` lines 309 to 311 offer a separate leaky population that computes the subtracted term, which is a
different circuit from the printed cell (Alternative 3); no document builds the printed cell on the kit.

#### Gap 2: No way stated to build a second inhibitory floor in one cell

1.12.382 eq A10 is `dh/dt = 20[-h + (1 - h) sum F J - 10(h + 0.1) sum F K - 50 h F^DO]` (`1.12.382.md`, line 52).
It has two shunted inhibitory pools, one with floor 0.1 and one with floor 0. One `shuntRate` call takes one Q with
one floor.

#### Gap 3: The specification states both as kit changes

`specification.md` line 362 ranks G3 as "Overload `Kernels.shuntRate` with the inhibitory x coefficient", and line
363 says G4 is "Covered by G3 if the inhibitory term takes a list of floors". P5 row G3 cites ART 2 eq 1 (1.89.25;
its extract prints `-(C + D V) J^-`) and KG14's E for a free inhibitory x coefficient. Every line under
`docs/research/stack-spec` that names G3 or G4 (research 10: `specification.md` 362, 363, 401, 403, 406, 415, 442;
P5 19, 20, 56, 58, 59, 69, 128, 130, 133, 142), the S05 statement of the gap (`S05-motion.md` 309 to 311 and 404),
P6 line 443 and the extract notes at `1.12.382.md` lines 52 and 64 and `1.12.384.md` line 82 state it as a kit
change or a kit limit. A phrase sweep (research 11) finds four more lines that state the same gap without the labels:
`S05-motion.md` line 113, which rejects the 1.12.382 form as a build form because of its two floors, `1.12.382.md`
lines 222 and 228, and `1.12.384.md` line 335. If the kit already expresses these laws, the specification sends the S05 build to a kernel change it does
not need.

## Relationship to Prior RDRs

RDR-093 built `Kernels.shuntRate` as the one owner of the shunting equation after its survey found the floor sign
drifting across hand-written copies (survey failure 9). The project's kit rules (CLAUDE.md, "Kit changes") say a
change to a kernel, term or layer gets a K-numbered record, leaves existing circuits bit-identical and has its cost
measured; RDR-095 added K51 under them, and RDR-104 (K61) closed the previous gap of epic lamina-vk5. This RDR makes
no kit change and no source change, so none of those rules is engaged.

## Context

### Background

The stack specification ranks its gaps to put first the smallest change that opens the most printed laws. G1
closed in RDR-104. S05 section 10 item 10 says the kit gap of its section 8 (additive inhibition and two inhibitory
floors) needs a decision before the MST stage or the 1.12.382 competition is built. Rounds 1 and 2 of this RDR's gate
reviewed a kit record K62 in two forms, first two new inhibitory inputs chosen by a field, then one additive input
subtracted from `Kernels.shuntRate`; round 2 found that the existing equation already carries the printed laws, and
K62 was withdrawn.

### Technical Environment

`Layer23` and `EquilibriumLayer` are role kernels: classes that step one population with `Kernels.shuntRate` or set
it to `Kernels.shuntEquilibrium`, from a drive term set and an array of inhibitory term sets summed into one Q
(`Layer23` lines 61 to 67, `EquilibriumLayer` lines 64 to 69; research 1). Terms carry signed coefficients: the
`Rectified` record is `(coef, source, gamma)` with no sign check, and `ListParseMotorCircuit` line 100 uses
`new Linear(-1f, ...)` in an additive-drive population (research 9). A `WeightedSum` is a reduction over source cells into a scratch buffer, with
sparse per-target weights. `RateCheck`, on in the test run (`pom.xml` line 87), bounds a step by
`gate (decay + e P + 2 Q) / timeScale`; when it is on, `EquilibriumLayer` also checks that its denominator
`decay + e P + Q` is positive (line 70).

## Research Findings

### Investigation

Read: `Kernels.java` lines 29 to 40, `Shunt.java`, `Layer4`, `Layer23`, `EquilibriumLayer`, `RateCheck`,
`Linear.java`, `Rectified.java`, `WeightedSum.java`, `ListParseMotorCircuit` lines 96 to 112, `Kg14Circuit` lines
188 to 223, S05 sections 4 and 8, P5 rows G3 and G4, and the equation rows of the 1.12.382, 1.12.384, 1.12.527,
1.89.25 and 1.12.330 extracts. The laws listed are those S05 and P5 cite; no wider census of the 127 extracts was made.
T2 records `dyad_rdr/105-research-1` to `-12`; research 6 and 7 concern the withdrawn K62.

### Key Discoveries

- ✅ Verified (source search). No role kernel has a second inhibitory sum or an additive one. *Source: research 1.*
- ✅ Verified (source search). KG14 eq 6's E is built by folding it into the term coefficients: `Kg14Circuit` sets
  the floor to F and multiplies E into the inhibitory coefficients (lines 220 to 223). *Source: research 2.*
- ✅ Verified (source search). 1.12.527 eq 33 prints its inhibition inside the `(1 - B)( ... )` bracket, so it is
  expressible as a signed drive with a negative `Linear` coefficient; it is not built. *Source: research 3.*
- ✅ Verified (source search). 1.12.382 A16, A17 and 1.12.384 A21 subtract additive inhibition; 1.12.382 A10 has two
  floors, 0.1 and 0; 1.12.384 A16 (floor 1) fits the kernel as it is. *Source: research 4.*
- ✅ Verified (source search) for the code; the identity is algebra (research 5). An inhibitory x coefficient d
  above 0 folds: `-(d x + C) Q = -(x + C/d)(d Q)`.
  KG14 eq 6 is a built instance: its `-E (c + F)[...]` has d = E and C = E F, and `Kg14Circuit` sets the floor to F
  and multiplies E into the inhibitory coefficients (lines 220 to 223). `Layer4` and `Layer6` can carry it too, through
  `OffSurround.coef` and `Shunt.floor`. KG14's chosen parameters are E = 1 and F = 10; `Kg14KitTest.a0AtOtherGains` (line 99) builds it at E = 2 and E = 0.5, so d other than 1 is exercised in a test. A pool with floor C_k
  and gain k splits into `x (k Q) + k C_k Q`. *Source: research 5, 11.*
- ✅ Verified (spike). For e = 1, ceiling B and floor C with B + C > 0, a term `-a` that does not read the cell's
  own value equals `(B - x)(-a / (B + C)) - (x + C)(a / (B + C))`, since `(B - x)(-a) - (x + C) a = -a (B + C)`. So
  additive inhibition is a negative drive plus an equal shunted inhibition. In float32 (Euler, dt 0.01), A16 with
  M = (1, 0.2) settles at (0.49999925, -1.9166586) as printed and (0.49999925, -1.9166584) folded, and A10's
  equilibrium at P = 0.7, K = 0.3, R = 0.05 is 0.055555552 as printed and 0.05555555 folded. *Source: research 9.*

### Critical Assumptions

- Every law this RDR builds or maps has e = 1 and B + C > 0: A16 and A10 shunt their drive by `(1 - n)` and `(1 - h)` with ceiling 1;
  A17 and A21 by `(1 - n)` and `(1 - T)` (`1.12.382.md` lines 52, 64, 66; `1.12.384.md` line 82). The fold needs
  both; a law without them is not covered by this RDR.
- No cited additive term reads the cell's own value. 1.12.382 A16 sums over D not d (line 64); A17 sums over D not d
  and over smaller scales (line 66); A10's K pool reads F, not h (line 52); 1.12.384 A21's own-direction weight is 0
  [inferred: A20 defines `w^de = 0` for e = d at `1.12.384.md` line 80, and A21 prints `w^dD` at line 82], and its
  C9 sum is over the nearer scale s < S (line 82). The fold's identity holds for any term, but for a term that read
  the cell's own value the `RateCheck` stability bound and the `shuntEquilibrium` formula no longer apply, and
  `StagePlan` refuses an `EquilibriumLayer` that reads itself; such a law is not covered.
- Rules F1 and F2 need an inhibitory term set, which `Layer23` and `EquilibriumLayer` have. `Layer4` and `Layer6`
  take Q from off-surrounds and have one floor (research 1, 11), so they carry Rule F3 but not F1 or F2. A law that
  needs additive inhibition, or two floors, in a `Layer4` or `Layer6` population stays an open kit gap; no law cited
  here is known to need one [inferred; the S05 build has not chosen its role kernels].
- The additive terms are rectified sums, except A17's `- sum over S < s of n` and A21's C9 sum, which read the
  activity unrectified (research 8). The fold takes a term of either sign.

## Proposed Solution

### Approach

No kit change. Additive inhibition, a second floor and an inhibitory x coefficient are written on the existing
equation by three folding rules,
stated here and in the stack specification's account of the shunting cell (S15 section 4.1). Fidelity tests build A16, A10 and a Rule F3 cell at d = 2 on the unchanged kit and check
them against their analytical equilibria. The specification is corrected.

### Technical Design

#### Rule F1: additive inhibition as a signed drive and an equal shunted inhibition

In a `Layer23` or `EquilibriumLayer` population with e = 1, ceiling B and floor C, B + C > 0, a printed term `-k T`, where T does not read the
cell's own value, enters the drive set with coefficient `-k / (B + C)` and the inhibition set with `+k / (B + C)`,
on the same source term T. In `src/main` each of the two kit terms is on its own line and carries its own tag of a
form `CorticalStructureTest` accepts (`eq N p. NN`, `OR-n`, `Fig N p. NN` or `engineering: ...`, checked per line).
An appendix equation such as A16 has no `eq N` form, so its terms carry `// engineering: <equation> folded by RDR-105
F1`.

#### Rule F2: a second floor

A pool with gain k and floor C_k, in a population whose own floor is C, is `-k (x + C) Q - k (C_k - C) Q`. The first
part is an ordinary shunted term; the second is additive and goes through F1. A10 takes its own floor 0 from the
`50 h F^DO` pool, so `-10 (h + 0.1) K = -10 h K - K`, and F1 turns `-K` into drive `-K` and inhibition `+K`.

#### Rule F3: an inhibitory x coefficient d above 0

A printed `-(d x + C) Q` with d > 0 is `-(x + C/d)(d Q)`: every inhibitory coefficient of the population is
multiplied by d and the population's floor is C/d. It holds in every role kernel, through the inhibitory term set
or `OffSurround.coef`, provided every inhibitory pool of the population then shares the floor C/d; pools with
different floors go through F2, which needs `Layer23` or `EquilibriumLayer`. Pools with different coefficients d_k are pools of gain d_k and floor C_k/d_k,
and go through F2 the same way. `RateCheck`'s 1.5 per-step bound
assumes a floor of at most 1 (`RateCheck.java` lines 13 to 15), so a law with C/d above 1 states its step size
against that bound. KG14 eq 6 is built this way (research 11).

#### The mappings

- 1.12.382 A16: `Shunt` with decay 1, ceiling 1, floor 0, e = 1. Drive: M at 1 and the other-direction sum
  `S = sum over D not d of [n^D]+` at -5. Inhibition: S at 5. S is a `WeightedSum` over the population's
  `Rectified` term with weight 1 on every other direction, read by a `Linear` term [inferred from the `WeightedSum`
  javadoc; confirmed at Step 1].
- 1.12.382 A10: floor 0, time scale 1/20. With P = `sum F J`, K = `sum F K` and R = `F^DO`: drive P at 1 and K at -1;
  inhibition K at 11 and R at 50.
- 1.12.382 A17 and 1.12.384 A21 [inferred, not built]: F1 gives each additive term its pair. A17's Gaussian-weighted
  `0.01 sum Z [n]+ P` and A21's D9 sum weight other directions across space; whether a `WeightedSum` carries them is
  left to the S05 build's own RDR.

#### What the fold does to the checks

The fold leaves the cell's x coefficient unchanged in the reals: `e P + Q` gains `-a/(B+C) + a/(B+C) = 0`. In float
the two kit terms are summed separately, so the folded rate differs from the printed one by rounding (research 9),
and fidelity tests compare with the analytical equilibrium at a stated tolerance, not bit for bit. `RateCheck.lambda`
receives `decay + P' + 2 Q'`; for A16 that is `1 + M + 5 S`, above the true diagonal `1 + M`, so the stability bound
stays conservative for a nonnegative folded term. For A10 stepped on `Layer23` it is `20 (1 + P + 21 K + 100 R)`,
260 at P = 0.7, K = 0.3, R = 0.05, which caps the step at dt below 2/260; the printed form gives 254. For an
unrectified folded term (A17, A21) the bound is not conservative when the term is negative; that is the S05 build's
concern. The `EquilibriumLayer` denominator is `1 + P + 10 K + 50 R` for A10, positive. The A16 loser
settles below `-floor`, outside the range `RateCheck`'s 1.5 per-step bound assumes; the bound limits one step's
movement, and at the Step 1 step sizes each increment is below 0.03.

### Existing Infrastructure Audit

`Kernels.shuntRate` and `shuntEquilibrium`, `Shunt`, `Layer23`, `EquilibriumLayer`, `Linear`, `Rectified`,
`WeightedSum`, `RateCheck`, `StagePlan`. None changes.

### Decision Rationale

The printed laws are expressible on the existing equation, exactly in the reals and to rounding in float, the way the
kit already folds KG14's E into term coefficients and already takes signed coefficients (`ListParseMotorCircuit`
line 100). A kit change would add a kernel form, two role-kernel arrays and a `RateCheck` rule for a result the fold
gives with two kit terms per additive printed term.

## Alternatives Considered

### Alternative 1: K62, an additive input to the shunting rate

The form gated in round 2: `shuntRate(...) - qa` with an always-present `additive` term array in `Layer23` and
`EquilibriumLayer` (round 1 gated two new inputs chosen by a field). Pros: an additive printed term is one kit term;
no rounding difference from the printed form. Cons: a kernel overload, two role-kernel changes, a `RateCheck`
overload and a cost on every `Layer23` and `EquilibriumLayer` step, for laws the existing equation already carries.

### Alternative 2: An inhibitory x coefficient d, as P5 row G3 proposes

`-(d x + C) Q` with d a parameter. Every d above 0 already folds by Rule F3 where the pools share one floor, and
d = 0 is Rule F1's case.

### Alternative 3: Subtract in a separate population

Pros: no kit change. Cons: a different circuit from the printed cell, against the ODE fidelity rule.

### Briefly Rejected

Separate role kernels for additive inhibition: duplicated steps for no gain over the fold.

## Trade-offs

### Consequences

The kit does not change. A printed additive term becomes two kit terms, and a reader of a circuit sees the printed
equation only through the provenance comments. G3 closes by Rule F3 for d above 0 in every role kernel whose
inhibitory pools share one floor. G4 closes for
populations on `Layer23` or `EquilibriumLayer`; there the S05 build has no kit prerequisite from G3 or G4. A16 and
A10 are built and tested; A17 and A21 are inferred, not built, and their build (lamina-vk5.7) states its step size,
since `RateCheck`'s bound is conservative only for non-negative inhibitory sums. Whether any S02 or S04 law needs
the case left open in a `Layer4` or `Layer6` population is a census not yet made (lamina-vk5.8).

### Risks and Mitigations

- A later law applies the fold where it does not hold (e not 1, B + C = 0, or a term reading the cell's own value).
  Mitigation: S15 section 4.1 states the conditions, and each law's fidelity test checks its own equilibrium.
- A folded term is edited on one side only. Mitigation: for an appendix equation each term's `engineering:` tag names the fold (a term tagged `eq N p. NN`
  carries no fold name), and the fidelity test fails if the two sides disagree.
- The rounding difference grows when the folded pair is large against the rest of the drive. Mitigation: the
  fidelity tests use the printed magnitudes; a law with a large additive term states its tolerance.

## Implementation Plan

### Step 1: Fidelity tests on the unchanged kit

- 1.12.382 A16: two directions with fixed M = (1, 0.2). The equilibrium is `n_1 = M_1 / (1 + M_1) = 0.5`, since
  `[n_2]+ = 0`, and `n_2 = (0.2 - 5 (0.5)) / 1.2 = -1.9167`. A `Layer23` population built by Rule F1 is stepped from
  rest with `RateCheck` on at dt 0.01 for 4000 steps and matches both values to 2e-5 (the float32 spike stalls
  8.3e-6 from the loser's value at that dt, research 9).
- 1.12.382 A10: fixed pools P = 0.7, K = 0.3, R = 0.05 give `h = (P - K) / (1 + P + 10 K + 50 R) = 0.4 / 7.2`. An
  `EquilibriumLayer` built by Rule F2 matches it to 1e-6, and a stepped `Layer23` built by Rule F2, at dt 0.002 for
  4000 steps with `RateCheck` on, matches it to 1e-6.
- Rule F3 at d other than 1: the cell `-x + (1 - x) P - (2 x + 0.5) Q` with fixed P = 0.6 and Q = 0.4 has equilibrium
  `(P - 0.5 Q) / (1 + P + 2 Q) = 0.4 / 2.4`. An `EquilibriumLayer` with floor 0.25 and inhibitory coefficient 2
  matches it to 1e-6.

### Step 2: The specification

S15 section 4.1 gains Rules F1, F2 and F3 with their conditions, and its lines 103 and 105 point to them. Every site
listed in Gap 3 is corrected: G3 closes by Rule F3 for d above 0; the S02 and S04 rows (`specification.md` 401,
403 and 415, P5 56, 58, 128, 130 and 142) name no value of d, so they read "closed by Rule F3 if d is above 0;
at d = 0 closed by Rule F1 in a `Layer23` or `EquilibriumLayer` population, open only in a `Layer4` or `Layer6`
population". G4 closes by Rules F1 and F2 for `Layer23` and `EquilibriumLayer` populations and is recorded as open
for a `Layer4` or `Layer6` population that needs it. `S05-motion.md` line 113 drops the two floors as a reason
against the 1.12.382 form. Twelve lines state that the kernel's inhibitory x coefficient is 1 (research 12:
`specification.md` 442, P6 443, P3 249, S15 103 and 385, S06 386 and 470, S08 230 and 392, S10 359, S16 389,
`1.89.25.md` 172). That fact stays; where a line calls a free coefficient a kit limit, a missing slot or not
built, the clause gains "a coefficient above 0 folds by Rule F3". The sweep is the G3/G4 grep, the research 11
phrase grep and the research 12 grep over `docs/research/stack-spec`, each hit read by a person; none may still
state G3, G4 or a free coefficient above 0 as an open kit change outside the cases left open above. No line citation into source moves, since no source file changes.

### Step 3: The default build

Default build through `lab-remote` with the new tests; no digest changes, since no main-code file changes.

## Success Criteria

- [x] 1.12.382 A16 and A10, and a Rule F3 cell at d = 2, built on the unchanged kit, each with a fidelity test
  against its analytical equilibrium.
- [x] No file under `src/main` changes.
- [x] Every site listed in Gap 3 and the twelve lines of research 12 handled as Step 2 says, and every hit of the
  three Step 2 greps read, with none left stating G3 or G4 as open outside the cases Step 2 leaves open.
- [x] S15 section 4.1 states Rules F1, F2 and F3 with their conditions.

## Revision History

- 2026-12-15: Draft created.
- 2026-12-15: Research 1 to 6 recorded; 1.12.527 eq 33 removed from Gap 1 (its inhibition is inside the ceiling
  bracket); Gap 3 rewritten from the KG14 code; design set as K62 with a per-population choice of form.
- 2026-12-16: Gate round 1 — BLOCKED (2 Critical, 3 Significant, 1 ship-blocker(s)); blob `ed91850836c3`; critique `dyad_rdr/105-gate-critique-2026-12-16-r1`.
- 2026-12-16: Gate round 2 — BLOCKED (1 Critical, 1 Significant, 1 ship-blocker(s)); blob `db916e9acd08`; critique `dyad_rdr/105-gate-critique-2026-12-16-r2`.
- 2026-12-16: K62 withdrawn after gate round 2; the RDR now closes Gaps 1 and 2 by folding on the existing equation (research 9).
- 2026-12-16: Gate round 3 — PASSED (0 Critical, 3 Significant, 0 ship-blocker(s)); blob `883704986b77`; critique `dyad_rdr/105-gate-critique-2026-12-16-r3`.
- 2026-12-16: Round 3 residuals fixed (Rule F3, phrase sweep, per-line tags); Step 2 scope for the fixed-coefficient lines and the S02 and S04 rows (research 11, 12).
- 2026-12-16: Accept residual dispositions: all three round 3 residuals fixed by `6250bdc` and `492d26d` (fix check `dyad_rdr/105-fix-check-492d26d75bab`).
- 2026-12-16: Wording amended to match the code and fix check `dyad_rdr/105-fix-check-492d26d75bab`: KG14 runs at E = 2 and 0.5 in `Kg14KitTest`; Approach names the F3 test; the `engineering:` tag scope; the S02 and S04 rows at d = 0, with `specification.md` 415 and P5 142 (lamina-vk5.4).
- 2026-12-16: Closed as Implemented. Close critique `dyad/critique-4fd63a6-lamina-vk5-2026-12-16` (0 Critical, 2 Significant): the A17 and A21 hedge was added to the remaining S05 rows and Consequences, and the open residuals were filed as lamina-vk5.7 and lamina-vk5.8.
