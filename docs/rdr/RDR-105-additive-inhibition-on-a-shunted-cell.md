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

The kit is lamina's set of reusable circuit parts; its one shunting equation, `Kernels.shuntRate`, is
`-A x + (B - e x) P - (x + C) Q`, with decay A, ceiling B, floor C (the cell is held above -C), drive P, inhibition
Q and the drive's saturation weight e (kit record K51; `e = 0` makes the drive additive). In a shunting cell the
drive is scaled by the room left below the ceiling, and the inhibition by the cell's distance above the floor.

Two terms used below. Additive inhibition is a subtracted term `-k Q` whose size does not depend on the cell's own
activity x. Shunted inhibition is `-(x + C) Q`, whose size does.

The stack specification (`docs/research/stack-spec/`, which read 116 papers and listed the parts the kit lacks as
numbered gaps) records additive inhibition and a second inhibitory floor as missing kit parts G3 and G4
(`spec-parts/P5-kit-coverage-and-build-order.md`, rows G3 and G4; ranked second and third in `specification.md`
section 6), and says the motion stream (subsystem S05) cannot build its competition stages without them. This RDR
asks whether the kit must change for them.

### Enumerated gaps to close

#### Gap 1: No stated way to build inhibition that is additive on a shunted cell

Three printed laws shunt their excitation and subtract their inhibition additively (research 4, read from the
extracts, whose appendix pages were rendered):

- 1.12.382 eq A16: `dn/dt = -n + (1 - n) M - 5 sum over D not d of [n^D]+`. The extract notes the inhibition is
  "not multiplied by n" (`docs/research/stack-spec/papers/1.12.382.md`, line 64).
- 1.12.382 eq A17: the two-scale MST cell, with `-0.01 sum Z [n]+ P` and `- sum over S < s of n`, both additive
  (line 66).
- 1.12.384 eq A21: `dT/dt = A9(-T + (1 - T) M (1 + O) - D9 sum w [T]+ P - C9 sum over s < S of T)`, with A9 = 400,
  D9 = 10, C9 = 1 and no floor (`1.12.384.md`, line 82).

No document says how these laws are built on the kit.

#### Gap 2: No stated way to build a second inhibitory floor in one cell

1.12.382 eq A10 is `dh/dt = 20[-h + (1 - h) sum F J - 10(h + 0.1) sum F K - 50 h F^DO]` (`1.12.382.md`, line 52).
It has two shunted inhibitory pools, one with floor 0.1 and one with floor 0. One `shuntRate` call takes one Q with
one floor.

#### Gap 3: The specification states both as kit changes

`specification.md` line 362 ranks G3 as "Overload `Kernels.shuntRate` with the inhibitory x coefficient", and line
363 says G4 is "Covered by G3 if the inhibitory term takes a list of floors". P5 row G3 cites ART 2 eq 1 (1.89.25,
`-(C + D V) J^-`) and KG14 eq 6 (1.12.330, `-E(c_j + F)[...]`) for a free inhibitory x coefficient. Lines 415 and
442 of `specification.md`, P5 line 59 and P6 line 443 repeat the dependency. If the kit already expresses these
laws, the specification sends the S05 build to a kernel change it does not need.

## Relationship to Prior RDRs

RDR-093 built `Kernels.shuntRate` as the one owner of the shunting equation after its survey found the floor sign
drifting across hand-written copies (survey failure 9), and set the kit rules: a change to a kernel, term or layer
gets a K-numbered record, leaves existing circuits bit-identical and has its cost measured. RDR-095 added K51.
RDR-104 (K61) closed the previous gap of epic lamina-vk5. This RDR makes no kit change, so none of those rules is
engaged.

## Context

### Background

The stack specification ranks its gaps to put first the smallest change that opens the most printed laws. G1
closed in RDR-104. S05 section 10 item 10 says a kit decision on G3 and G4 is needed before the MST stage or the
1.12.382 competition is built. Rounds 1 and 2 of this RDR's gate reviewed a kit record K62, an additive input added
to `Kernels.shuntRate`; round 2 found that the existing equation already carries the printed laws, and K62 was
withdrawn.

### Technical Environment

`Layer23` and `EquilibriumLayer` are role kernels: classes that step one population with `Kernels.shuntRate` or set
it to `Kernels.shuntEquilibrium`, from a drive term set and an array of inhibitory term sets summed into one Q
(`Layer23` lines 61 to 67, `EquilibriumLayer` lines 64 to 69; research 1). Terms carry signed coefficients: the
`Rectified` record is `(coef, source, gamma)` with no sign check, and `ListParseMotorCircuit` line 100 uses
`new Linear(-1f, ...)` (research 9). A `WeightedSum` is a reduction over source cells into a scratch buffer, with
sparse per-target weights. `RateCheck`, on in the test run (`pom.xml` line 87), bounds a step by
`gate (decay + e P + 2 Q) / timeScale`; when it is on, `EquilibriumLayer` also checks that its denominator
`decay + e P + Q` is positive (line 70).

## Research Findings

### Investigation

Read: `Kernels.java` lines 29 to 40, `Shunt.java`, `Layer4`, `Layer23`, `EquilibriumLayer`, `RateCheck`,
`Linear.java`, `Rectified.java`, `WeightedSum.java`, `ListParseMotorCircuit` lines 96 to 112, `Kg14Circuit` lines
188 to 223, S05 sections 4 and 8, P5 rows G3 and G4, and the equation rows of the 1.12.382, 1.12.384, 1.12.527,
1.89.25 and 1.12.330 extracts. The laws listed are those S05 and P5 cite; no wider census of the 116 papers was made.
T2 records `dyad_rdr/105-research-1` to `-9`.

### Key Discoveries

- ✅ Verified (source search). No role kernel has a second inhibitory sum or an additive one. *Source: research 1.*
- ✅ Verified (source search). KG14 eq 6's E is built by folding it into the term coefficients: `Kg14Circuit` sets
  the floor to F and multiplies E into the inhibitory coefficients (lines 220 to 223). *Source: research 2.*
- ✅ Verified (source search). 1.12.527 eq 33 prints its inhibition inside the `(1 - B)( ... )` bracket, so the kit
  carries it as a signed drive with a negative `Linear` coefficient. *Source: research 3.*
- ✅ Verified (source search). 1.12.382 A16, A17 and 1.12.384 A21 subtract additive inhibition; 1.12.382 A10 has two
  floors, 0.1 and 0; 1.12.384 A16 (floor 1) fits the kernel as it is. *Source: research 4.*
- ⚠️ Documented (algebra, not run). With Q nonnegative, an inhibitory x coefficient d above 0 folds:
  `-(d x + C) Q = -(x + C/d)(d Q)`. A pool with floor C_k and gain k splits into `x (k Q) + k C_k Q`.
  *Source: research 5.*
- ✅ Verified (spike). For e = 1, ceiling B and floor C with B + C > 0, a term `-a` that does not read the cell's
  own value equals `(B - x)(-a / (B + C)) - (x + C)(a / (B + C))`, since `(B - x)(-a) - (x + C) a = -a (B + C)`. So
  additive inhibition is a negative drive plus an equal shunted inhibition. In float32 (Euler, dt 0.01), A16 with
  M = (1, 0.2) settles at (0.49999925, -1.9166586) as printed and (0.49999925, -1.9166584) folded, and A10's
  equilibrium at P = 0.7, K = 0.3, R = 0.05 is 0.055555552 as printed and 0.05555555 folded. *Source: research 9.*

### Critical Assumptions

- Every cited law has e = 1 and B + C > 0: A16 and A10 shunt their drive by `(1 - n)` and `(1 - h)` with ceiling 1;
  A17 and A21 by `(1 - n)` and `(1 - T)` (`1.12.382.md` lines 52, 64, 66; `1.12.384.md` line 82). The fold needs
  both; a law without them is not covered by this RDR.
- No cited additive term reads the cell's own value. 1.12.382 A16 sums over D not d (line 64); A17 sums over D not d
  and over smaller scales (line 66); A10's K pool reads F, not h (line 52); 1.12.384 A21's own-direction weight is 0
  [inferred: A20 defines `w^de = 0` for e = d at `1.12.384.md` line 80, and A21 prints `w^dD` at line 82]. A term
  that read the cell's own value would add to the fold's x coefficient and is not covered.
- The additive terms are rectified sums, except A17's `- sum over S < s of n` and A21's C9 sum, which read the
  activity unrectified (research 8). The fold takes a term of either sign.

## Proposed Solution

### Approach

No kit change. Additive inhibition and a second floor are written on the existing equation by two folding rules,
stated here and in the `Kernels.shuntRate` javadoc. Fidelity tests build A16 and A10 on the unchanged kit and check
them against their analytical equilibria. The specification is corrected.

### Technical Design

#### Rule F1: additive inhibition as a signed drive and an equal shunted inhibition

In a population with e = 1, ceiling B and floor C, B + C > 0, a printed term `-k T`, where T does not read the
cell's own value, enters the drive set with coefficient `-k / (B + C)` and the inhibition set with `+k / (B + C)`,
on the same source term T. The two kit terms carry the same provenance comment, naming the printed equation and
the fold.

#### Rule F2: a second floor

A pool with gain k and floor C_k, in a population whose own floor is C, is `-k (x + C) Q - k (C_k - C) Q`. The first
part is an ordinary shunted term; the second is additive and goes through F1. A10 takes its own floor 0 from the
`50 h F^DO` pool, so `-10 (h + 0.1) K = -10 h K - K`, and F1 turns `-K` into drive `-K` and inhibition `+K`.

#### The mappings

- 1.12.382 A16: `Shunt` with decay 1, ceiling 1, floor 0, e = 1. Drive: M at 1 and the other-direction sum
  `S = sum over D not d of [n^D]+` at -5. Inhibition: S at 5. S is a `WeightedSum` over the population's
  `Rectified` term with weight 1 on every other direction, read by a `Linear` term [inferred from the `WeightedSum`
  javadoc; confirmed at Step 1].
- 1.12.382 A10: floor 0, time scale 1/20. Drive: `sum F J` at 1 and `sum F K` at -1. Inhibition: `sum F K` at 11 and
  `F^DO` at 50.
- 1.12.382 A17 and 1.12.384 A21 [inferred, not built]: F1 gives each additive term its pair. A17's Gaussian-weighted
  `0.01 sum Z [n]+ P` and A21's D9 sum weight other directions across space; whether a `WeightedSum` carries them is
  left to the S05 build's own RDR.

#### What the fold does to the checks

The fold leaves the cell's x coefficient unchanged in the reals: `e P + Q` gains `-a/(B+C) + a/(B+C) = 0`. In float
the two kit terms are summed separately, so the folded rate differs from the printed one by rounding (research 9),
and fidelity tests compare with the analytical equilibrium at a stated tolerance, not bit for bit. `RateCheck.lambda`
receives `decay + P' + 2 Q'`; for A16 that is `1 + M + 5 S`, above the true diagonal `1 + M`, so the stability bound
stays conservative. The `EquilibriumLayer` denominator is `1 + P + 10 K + 50 R` for A10, positive. The A16 loser
settles below `-floor`, outside the range `RateCheck`'s 1.5 per-step bound assumes; the bound limits one step's
movement, and at the test's step size each increment is far below it.

### Existing Infrastructure Audit

`Kernels.shuntRate` and `shuntEquilibrium`, `Shunt`, `Layer23`, `EquilibriumLayer`, `Linear`, `Rectified`,
`WeightedSum`, `RateCheck`. None changes; the `Kernels.shuntRate` javadoc gains the two rules.

### Decision Rationale

The printed laws are expressible exactly on the existing equation, with the same precedent the kit already uses for
KG14's E and 1.12.527 eq 33. A kit change would add a kernel form, layer arrays and a `RateCheck` rule to every
circuit for a result the fold gives with two kit terms per printed term.

## Alternatives Considered

### Alternative 1: K62, an additive input to the shunting rate

The design gated in rounds 1 and 2: `shuntRate(...) - qa` with an always-present `additive` term array in `Layer23`
and `EquilibriumLayer`. Pros: one printed term is one kit term; no rounding difference from the printed form. Cons:
a kernel overload, two role-kernel changes, a `StagePlan` change, a `RateCheck` overload and a cost on every
existing step, for laws the existing equation already carries.

### Alternative 2: An inhibitory x coefficient d, as P5 row G3 proposes

`-(d x + C) Q` with d a parameter. Every d above 0 already folds (research 5), and d = 0 is Rule F1's case.

### Alternative 3: Subtract in a separate population

Pros: no kit change. Cons: a different circuit from the printed cell, against the ODE fidelity rule.

### Briefly Rejected

Separate role kernels for additive inhibition: duplicated steps for no gain over the fold.

## Trade-offs

### Consequences

The kit does not change. A printed additive term becomes two kit terms, and a reader of a circuit sees the printed
equation only through the provenance comments. The S05 build has no kit prerequisite from G3 or G4.

### Risks and Mitigations

- A later law applies the fold where it does not hold (e not 1, B + C = 0, or a term reading the cell's own value).
  Mitigation: the javadoc states the conditions, and each law's fidelity test checks its own equilibrium.
- A folded term is edited on one side only. Mitigation: both terms carry one provenance comment naming the fold,
  and the fidelity test fails if they disagree.
- The rounding difference grows when the folded pair is large against the rest of the drive. Mitigation: the
  fidelity tests use the printed magnitudes; a law with a large additive term states its tolerance.

## Implementation Plan

### Step 1: Fidelity tests on the unchanged kit

- 1.12.382 A16: two directions with fixed M = (1, 0.2). The equilibrium is `n_1 = M_1 / (1 + M_1) = 0.5`, since
  `[n_2]+ = 0`, and `n_2 = (0.2 - 5 (0.5)) / 1.2 = -1.9167`. A `Layer23` population built by Rule F1 is driven to it
  from rest with `RateCheck` on, and matches to 1e-5.
- 1.12.382 A10: fixed pools P, K, R give `h = (P - K) / (1 + P + 10 K + 50 R)`. An `EquilibriumLayer` and a stepped
  `Layer23` built by Rule F2 both reach it.

### Step 2: Javadoc and specification

The `Kernels.shuntRate` javadoc states Rules F1 and F2 and their conditions, written without the `(a + b) *` or
`(a - b) *` text and the unmarked numeric literals that `CorticalStructureTest` scans for. The specification is corrected at
P5 rows G3 and G4 and line 59, `specification.md` lines 362, 363, 415 and 442, P6 line 443, and the A16 note in
`1.12.382.md` line 64: G3 and G4 close by the fold, and S05 has no kit prerequisite from them.

### Step 3: The default build

Default build through `lab-remote`; no digest changes, since no main-code statement changes.

## Success Criteria

- [ ] 1.12.382 A16 and A10 built on the unchanged kit, each with a fidelity test against its analytical equilibrium.
- [ ] No kernel, term or layer source changes beyond the `Kernels.shuntRate` javadoc.
- [ ] The specification sites in Step 2 corrected.

## Revision History

- 2026-12-15: Draft created.
- 2026-12-15: Research 1 to 6 recorded; 1.12.527 eq 33 removed from Gap 1 (its inhibition is inside the ceiling
  bracket); Gap 3 rewritten from the KG14 code; design set as K62 with a per-population choice of form.
- 2026-12-16: Gate round 1 — BLOCKED (2 Critical, 3 Significant, 1 ship-blocker(s)); blob `ed91850836c3`; critique `dyad_rdr/105-gate-critique-2026-12-16-r1`.
- 2026-12-16: Gate round 2 — BLOCKED (1 Critical, 1 Significant, 1 ship-blocker(s)); blob `db916e9acd08`; critique `dyad_rdr/105-gate-critique-2026-12-16-r2`.
- 2026-12-16: K62 withdrawn after gate round 2; the RDR now closes Gaps 1 and 2 by folding on the existing equation (research 9).
