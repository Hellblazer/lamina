---
title: "Linear learning gate for the instar and outstar laws"
id: RDR-104
type: Feature
status: draft
priority: high
author: lamina
reviewed-by: self
created: 2026-12-15
accepted_date:
related_issues: [lamina-vk5]
---

# RDR-104: Linear learning gate for the instar and outstar laws

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.

## Problem Statement

A learning law changes a weight only while a gate signal lets it. In the kit's two learning laws, `InstarLaw` and
`OutstarLaw` (kit record K60, RDR-099), that gate is always a Hill signal, `u^n / (h2 + u^n)` of the thresholded
chunk activity `u`, with exponent n of 1 or more. Both constructors refuse anything else
(`InstarLaw.java:79-80`, `OutstarLaw.java:68-69`).

Many printed learning laws gate with the activity itself: a linear gate, or a threshold-linear one `[w - gamma]+`.
The stack specification lists them as kit gap G1 (`docs/research/stack-spec/spec-parts/P5`, row G1; P3 sec 6.2).
The kit can express such a gate already: a `Signal` with n = 0 is threshold-linear or the identity
(`kernel/Signal.java`), and `Kernels.rectified` applies it. The learning laws just do not accept one. G1 ranks
first on the build list because the dopamine-gated law (G6) and the outstar circuits behind it wait on it.

### Enumerated gaps to close

#### Gap 1: The learning laws refuse a linear gate

These printed laws have a linear or threshold-linear gate. Each is hosted by the kit in form only, or not at all
(P3 sec 1, the hosting table):

- Grossberg 1976 Part I eq 6, `dz/dt = (-z + Theta_i) x_2j` (1.12.278 p. 125): an outstar with gate `x_2j`.
- Grossberg 1976 Part II eq 11, `dy_ji/dt = {-y_ji + [x_1i]+} x_2j` (1.12.286 p. 190): the same with a rectified
  target.
- DIRECT eqs 14 and 21 (1.89.2 pp. 33, 36): `dz_ki/dt = gamma c_k (-delta z_ki + r_i)`, gate `c_k`. Dividing
  through by delta is exact algebra, so the law is an outstar with rate `gamma delta` and target `r_i / delta`.
- MOTIVATOR eqs 6 and 7 (1.12.395 p. 52): `eps dW_jk/dt = S_j (T_k - W_jk)` and `T_k (S_j - W_jk)`.
- pARTSCAN eq 22 (1.12.501): `dW_ij/dt = a [U_i]+ (f(O_j) - W_ij)`, gate `[U_i]+`.
- The navigation instar, eqs 8 and 13 (1.12.357): gate `[g - Gamma]+ / (1 - Gamma)`. The constant divisor folds
  into the rate.

Each of these is an outstar (`OutstarLaw`'s bracket, `Y_i - M_ji`) or an instar (`InstarLaw`'s bracket) whose
gate is threshold-linear. The gate is the only part the kit is missing.

#### Gap 2: `Kernels.hill` gives a wrong value at n = 0

Lifting the guard alone is not enough. `Kernels.hill(u, 0, h2)` runs the exponent loop zero times and returns
`u / (h2 + u)`. That is a Hill of exponent 1, not the linear gate `u`, and for `h2 = 0` it is 1 for every
positive `u`. No current path reaches `hill` at n = 0, because every Hill term refuses n < 1 (P5 row G1). The
learning laws must not reach it either.

## Relationship to Prior RDRs

| RDR | Relation | Note |
| --- | --- | --- |
| RDR-099 (list-chunk learning on the kit) | Origin | Built `InstarLaw`, `OutstarLaw` and the law stage (K60). This RDR widens their gate. |
| RDR-093 (laminar cortical module) | Kit rules | Kit changes get a K-numbered record, existing circuits stay bit-identical, and the cost is measured with JMH. |
| RDR-100 (printed equations as the spec) | Method | The gate is transcribed as printed: linear where the paper prints it linear. |

## Context

### Background

The specification (`docs/research/stack-spec/specification.md`, sec 7 and the ROADMAP's ranked list) orders the
kit gaps. G1 is first: it is small, and three later pieces need it. These are the dopamine-gated LTM law (G6),
DIRECT and VITE's outstar (S13), and the pARTSCAN invariant-category law (S06).

### Technical Environment

`cortical.pathway.InstarLaw` and `OutstarLaw` implement `LearningLaw` and run in `AreaPair`'s law stage, between
phase A and phase B, at batch 1 (K60). Each reads the gate activity, forms
`g = Kernels.hill(Kernels.rectified(c, gamma, lowerBound), n, h2)` per chunk, skips the chunk when `g == 0`, and
otherwise adds `dt * a * g * bracket` to each weight, through a Kahan-compensated add in `COMPENSATED` mode. The
gate arrives as a `Signal` record (gamma, n, h2, rectify). `Signal` already admits n = 0 and gives
`Signal.thresholdLinear(gamma)` and `Signal.IDENTITY`.

## Research Findings

### Investigation

The printed laws in Gap 1 come from the stack specification's hosting table (P3 sec 1). Each row cites the
paper extract and page that the specification checked against the print. The code reading is of `InstarLaw`,
`OutstarLaw`, `Signal` and `Kernels` at develop e75fc05.

#### Dependency Source Verification

No external library is involved. The change is to lamina's own classes.

### Key Discoveries

- The gate is computed in one line in each law. A branch on a final field selects `u` or `hill(u)`, and the JIT
  can hoist it out of the chunk loop.
- For n of 1 or more the branch runs the same operations in the same order as today, so every current result
  stays bit-identical.
- The `g == 0` skip still holds at n = 0: a threshold-linear gate below threshold is exactly 0, and the chunk's
  weights are left untouched.
- The DIRECT and navigation forms need no new term. Each is an outstar or instar after an exact rescaling of the
  rate or the target, which belongs to the circuit's description data.

### Critical Assumptions

- Every printed law in Gap 1 multiplies the whole bracket by the gate, with no other gate-dependent factor. This
  holds for every row of P3's hosting table cited in Gap 1. A law that gates with the product of a pre- and a
  postsynaptic signal (ARTSCAN eqs 46 to 48) is a different gap and stays out of scope.
- An unrectified linear gate (`Signal.IDENTITY`) can be negative, and then learning runs backwards. The printed
  laws allow this whenever their gate activity can go negative. The kit transcribes the print and does not clamp.

## Proposed Solution

### Approach

Admit any `Signal` as the gate of `InstarLaw` and `OutstarLaw`. When n = 0, the gate is the rectified or
identity value `Kernels.rectified(c, gamma, lowerBound)`. When n is 1 or more, it is the Hill of that value, as
now. `Kernels.hill` is not called at n = 0.

### Technical Design

In each law the guard `gate.n() < 1` is removed; `Signal`'s own constructor still refuses n < 0. The gate line
becomes:

```java
float u = Kernels.rectified(upperCur[gateAt + j], gamma, lowerBound);
float g = linearGate ? u : Kernels.hill(u, n, h2);
```

Here `linearGate` is a final field set to `n == 0` in the constructor. The javadoc of each law states the
printed laws the linear gate serves (Gap 1) and that n = 0 never reaches `Kernels.hill`. No numeric literal is
added, so `CorticalStructureTest` needs no new provenance comment.

#### Kit record K61: linear gate for the learning laws

- What: `InstarLaw` and `OutstarLaw` accept a gate `Signal` with n = 0, which applies `[c - gamma]+` (rectified)
  or `c - gamma` (identity) as the gate.
- Bit-identity: for every current circuit (cARTWORD, LAMINART, LIST PARSE, KG14, with and without a law) the
  outputs are bit-identical to the step before the change. The cARTWORD tests and the KG14 and LIST PARSE golden
  outputs check this.
- Fidelity tests, in `OutstarLawTest` and `InstarLawTest`:
  - Outstar with a constant gate `g = [c - gamma]+` and a constant target Y. Explicit Euler gives
    `M_n = Y + (M_0 - Y)(1 - dt a2 g)^n` exactly. The test asserts this to within the compensated pair's error, for
    a gate above threshold. It also asserts that a gate below threshold leaves M bit-unchanged.
  - Instar with a constant gate and constant items. The weight approaches the eq 13 equilibrium
    `d x_i / (d x_i + h sum_{k != i} x_k)` at a rate proportional to g, with no Hill saturation. A gate of twice
    the size halves the time to a fixed fraction of the distance.
  - An n = 0 gate gives the same values as a hand-computed linear gate. A deliberately wrong `u / (h2 + u)` value
    fails the test.
- Cost: `Kg14StepBenchmark` (eq 12 attached, 205 chunks, batch 1) before and after the change, on chas under
  `lab-m`, recorded here as measured. The Hill path gains one predictable branch per chunk. No bar is set.
- T2 record `dyad_rdr/kit-K61-linear-learning-gate`, written when the change lands.

### Existing Infrastructure Audit

`Signal`, `Kernels.rectified`, the law stage and the compensated add exist and are reused unchanged. No new class
is added.

### Decision Rationale

The gate is the only missing piece in all six printed families of Gap 1, and the kit already has the signal
kind. Widening the two laws costs one branch. A separate `LinearOutstarLaw` class would copy the precision
handling and the layout options for no gain.

## Alternatives Considered

### Alternative 1: Fix `Kernels.hill` to return u at n = 0

This would make n = 0 mean the identity inside `hill` for every caller. Every Hill term refuses n < 1 today, so no
current caller would see the change, and the loop at n = 0 has no use. The cost is that a hot kernel used by
every circuit gains a branch, to serve two learning laws. Rejected: the branch belongs in the laws.

### Briefly Rejected

- Fold the gate into the rate, as `a * c`. The rate is a constant of the law, and the gate changes every step.
- Model the linear gate as a Hill of exponent 1 with a large `h2`. This is an approximation, and the project's
  ODE-fidelity rule refuses it.

## Trade-offs

### Consequences

The outstar and instar laws can transcribe the linear-gate laws of 1976, DIRECT, MOTIVATOR, pARTSCAN and
navigation. G6 (the dopamine-gated law) can start once this lands. No current circuit changes.

### Risks and Mitigations

- An identity gate on an activity that can go negative reverses learning. That is the printed law's behaviour.
  The law javadoc says so, and a circuit that wants a floor uses `Signal.thresholdLinear`.
- A linear gate does not saturate, so a large activity times a large rate can make explicit Euler overshoot when
  `dt a g` exceeds 1. The fidelity test's closed form shows the bound. A circuit's description must keep
  `dt a g_max < 1`, and its own RDR records `g_max`.

## Implementation Plan

### Step 1: Tests first

Add the three fidelity tests of K61 to `OutstarLawTest` and `InstarLawTest`: the outstar closed form, the instar
rate test, and the n = 0 gate against a hand-computed linear gate. Each test drives the production class, so all
three fail against the current constructors, which refuse n = 0.

### Step 2: The change

In `InstarLaw` and `OutstarLaw`, remove the `gate.n() < 1` guard, add the final field `linearGate = gate.n() == 0`,
and compute the gate as in Technical Design. Update the constructor javadoc (`@param gate`, now "a threshold-linear,
identity or Hill signal") and the class javadoc (the printed laws of Gap 1, and that n = 0 never reaches
`Kernels.hill`).

### Step 3: Bit-identity and the default build

Run the default build through `lab-remote`. The bit-identity tests already in the tree must pass unchanged:
`CartwordBitIdentityTest`, `Kg14BitIdentityTest` and `ListParseBitIdentityTest` without a law, and
`KitLearningLawSweepTest` and `ListParseLearningProtocolTest` with one. `CorticalStructureTest` must pass with no new
provenance comment.

### Step 4: Cost

Run `Kg14StepBenchmark` on the step before the change and after it (chas, `lab-m`), and record both numbers and
their ratio in K61. Write the T2 kit record.

## Success Criteria

- The three new fidelity tests pass, and the wrong-value control (a gate computed as `u / (h2 + u)`) fails them.
- Every bit-identity test listed in Step 3 passes with no change to its expected values.
- The default build passes, including `CorticalStructureTest`.
- K61 records the measured cost before and after the change.
- No circuit class changes. A circuit that uses the linear gate gets its own RDR.

## Revision History

- 2026-12-15: Gate round 1 — PASSED (0 Critical, 3 Significant, 0 ship-blocker(s)); blob `766f225ae7c5`; critique `dyad_rdr/104-gate-critique-2026-12-15-r1`.
