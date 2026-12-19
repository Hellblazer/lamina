---
title: "Linear learning gate for the instar and outstar laws"
id: RDR-104
type: Feature
status: closed
closed_date: 2026-12-16
priority: high
author: lamina
reviewed-by: self
created: 2026-12-15
accepted_date: 2026-12-15
related_issues: [lamina-vk5]
---

# RDR-104: Linear learning gate for the instar and outstar laws

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.

## Problem Statement

A learning law changes a weight only while a gate signal lets it. In the kit's two learning laws, `InstarLaw` and
`OutstarLaw` (kit record K60, RDR-099), that gate is always a Hill signal, `u^n / (h2 + u^n)` of the thresholded
chunk activity `u`, with exponent n of 1 or more. Both constructors refuse anything else
(`InstarLaw.java:79-80`, `OutstarLaw.java:68-69`, at fa78627; K61 removed both guards).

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
gate is threshold-linear. The linear gate is the one kit change all of them share, but it is enough on its own only for
some (104-research-4). `OutstarLaw` reads its target raw from a slab (`OutstarLaw.java:107`), and `InstarLaw`'s
competitive sum runs over every item of its slab (`InstarLaw.java:113-115`). So:

Every law also needs its target, and for an instar its items, in a slab the law reads (`OutstarLaw.java:107`).
Where a target is computed from an activity, the circuit computes it into a slab; whether the kit hosts that
computation as a term is kit gap G12 (104-research-7).

- Navigation eqs 8 and 13 and MOTIVATOR eq 6 have the kit's bracket. MOTIVATOR eq 7 is a printed instar (the
  authors' word, 1.12.395 p. 52: j indexes the source cells carrying `S_j`, k the receiving cells carrying `T_k`)
  whose update `OutstarLaw` can carry, with `T_k` as the gate, `S_j` as the target and `a2 = 1 / eps`; the Java
  mapping is inferred (lamina/astra-reply-k61-rdr104-close-20261215). P3 line 37 rejects eq 7 for the competitive
  `InstarLaw`, before K61. Both eqs 6 and 7 put eps on the derivative, so the rate is its reciprocal. Navigation eq 8 sums over the stripe
  cells of one scale s, so it needs one `InstarLaw` per scale.
- 1976 Part I eq 6 (target `Theta_i = I_i / I`, `papers/1.12.278.md:16`) and DIRECT eqs 14 and 21 (targets `r / delta` and `m / kappa`) need the
  circuit to carry those targets as slabs.
- P5 row G12 files pARTSCAN eq 22 (computed target `f(O_j)`, index roles transposed, "not hosted" in P3) and READ
  eqs 14 and 15 (target `(L/K)[x5]+`) under G12. 1976 Part II eq 11 (target `[x_1i]+`) has the same kind of target;
  P5 row G12 does not list it (inferred, not read).
- Grossberg 1980 eq A2 (1.12.380) and 1978 eq 19 (1.12.326), listed in P5 row G1, have the 1976 eq 6 shape with
  target `S_i` or `theta_i` (P3 sec 1). They need only the gate if the circuit carries that target as a slab
  (inferred, not read).

#### Gap 2: `Kernels.hill` gives a wrong value at n = 0

Lifting the guard alone is not enough. `Kernels.hill(u, 0, h2)` runs the exponent loop zero times and returns
`u / (h2 + u)`. That is a Hill of exponent 1, not the linear gate `u`, and for `h2 = 0` it is 1 for every
positive `u`. The Hill terms refuse n < 1 (P5 row G1), but one direct caller did not: `RankMap` passes
`RankParams.sigmoidN`, which went unvalidated until the close, when `RankParams` refused n below 1 and
`HillTimesGateTest` pinned the n = 0 value. The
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
DIRECT and VITE's outstar (S13), and the pARTSCAN invariant-category law (S06), which also needs G12.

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
  stays bit-identical. `CommitmentTest`, `FastCommitTest` and `IdentityTagsTest` pin KG14 runs with the instar to
  pre-change digests; no test pins an outstar run (104-research-7). Step 1 adds one.
- The `g == 0` skip still holds at n = 0: a threshold-linear gate below threshold is exactly 0, and the chunk's
  weights are left untouched.
- The DIRECT and navigation forms need no new term. DIRECT is an outstar after an exact rescaling of the rate and
  the target; the rescaled target `r / delta` is a slab the circuit computes. Navigation eq 7's divisor folds into the
  rate (P3 sec 1, inferred there), and eq 8 runs as one instar per scale (104-research-4).

### Critical Assumptions

- Every printed law in Gap 1 multiplies the whole bracket by the gate, with no other gate-dependent factor. This
  holds for every row of P3's hosting table cited in Gap 1. A law that gates with the product of a pre- and a
  postsynaptic signal (ARTSCAN eqs 46 to 48) is a different gap and stays out of scope. The target is a separate
  question: Gap 1 says which rows also need G12.
- An unrectified linear gate (`Signal.IDENTITY`) can be negative. Then each Euler step multiplies the distance
  from the target by more than 1, so the weight diverges from the target; it does not learn in reverse
  (104-research-6). The continuous printed law does the same (inferred, not read). The kit transcribes the print
  and does not clamp; a circuit whose gate activity can go negative uses `Signal.thresholdLinear`.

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
printed laws the linear gate serves (Gap 1) and that n = 0 never reaches `Kernels.hill`. It also states the two
hazards of Risks and Mitigations: an unrectified n = 0 gate can be negative, and the weight then diverges from its
target; and the per-step Euler factor of that law, which nothing in the law checks. It states that `h2` is not read
at n = 0, since `Signal` admits an n = 0 gate with `h2 > 0` (`Signal.java:18`; 104-research-8). No numeric literal is
added, so `CorticalStructureTest` needs no new provenance comment.

#### Kit record K61: linear gate for the learning laws

- What: `InstarLaw` and `OutstarLaw` accept a gate `Signal` with n = 0, which applies `[c - gamma]+` (rectified)
  or `c - gamma` (identity) as the gate.
- Bit-identity: for every current circuit (cARTWORD, LAMINART, LIST PARSE, KG14, with and without a law) the
  outputs are bit-identical to the step before the change. The cARTWORD, KG14 and LIST PARSE digest tests construct
  no law (104-research-5), so they check the runs without one. `CommitmentTest`, `FastCommitTest` and
  `IdentityTagsTest` pin KG14 runs with the instar (104-research-7). For a run with both laws, Step 1 pins a new FNV-1a
  digest, taken before the change, of the instar's hi and lo, the outstar's exact value (hi - lo, as a double) and lo, and of both areas' state over one
  presentation of the LIST PARSE learning protocol (`ListParseLearningProtocol.Learner`, `COMPENSATED`).
- Fidelity tests, in `OutstarLawTest` and `InstarLawTest`:
  - Outstar with a constant gate `g = [c - gamma]+` and a constant target Y. Explicit Euler gives
    `M_n = Y + (M_0 - Y)(1 - dt a2 g)^n` exactly. The test asserts this to within n float epsilons, for
    gates above threshold at g = .5 and .25. It also asserts that a gate below threshold leaves M bit-unchanged.
  - Instar with a constant gate and constant items. With `r_i = d x_i + h (T - x_i)`, explicit Euler gives
    `W_n - W* = (W_0 - W*)(1 - dt a g r_i)^n` exactly, with `W* = d x_i / r_i` the eq 13 equilibrium: a rate
    proportional to g, with no Hill saturation. The test asserts this to within n float epsilons at g = .5 and .25,
    with d differing from h so that r_i differs per tap, and that a chunk below threshold leaves its weights
    bit-unchanged.
  - An n = 0 gate gives the same values as a hand-computed linear gate. A deliberately wrong `u / (h2 + u)` value
    fails the test.
- Cost: `Kg14StepBenchmark` (eq 12 attached, 205 chunks, batch 1) before and after the change, on chas under
  `lab-m`, recorded here as measured. The Hill path gains one predictable branch per chunk. No bar is set.
- T2 record `dyad_rdr/kit-K61-linear-learning-gate`, written when the change lands.
- As built (lamina-3sc). The three tests above are seven test methods: the outstar closed form, the instar closed
  form, the n = 0 hand value with `h2 > 0` for each law, an outstar test that an unrectified negative gate moves
  M away from Y, and, added at close, one exact case per law at u = 1.5 that a gate capped at 1 fails (the other
  five sample u at most .5, where a cap is invisible). The wrong-value control misses each closed form by more than ten tolerances. Line numbers cited in
  this RDR are as of fa78627. `ListParseLearningBitIdentityTest` pins `0x43153571738ece38`, taken on fa78627 and
  reproduced on a clean fa78627 extract by the code review. The default build on chas (`lab-l`, one grant for build
  and benchmark, script `docs/laminart/bench/run-k61-cost.sh`) ran 2,334 tests with 0 failures and 10 skipped, every
  digest test unchanged; that count is of the copied working tree, which also held another session's uncommitted `ResonantList` edit and untracked
  test classes, none on a law's path. A default build of a `git archive` of bc94d59 on chas (`lab-l`) ran 2,328
  tests with 0 failures and 10 skipped, every digest test passing; the six fewer are the untracked classes. Both counts predate the two saturation tests and the
  `RankParams` guard, which landed in b377ab2. A default build of a `git archive` of b377ab2 on chas (`lab-l`) ran 2,331 tests with 0 failures and 10 skipped, every digest test passing; the three more are the two saturation tests and the `Kernels.hill` n = 0 test. Cost, two JMH runs of two forks each per side, alternating, on the Threadripper
  PRO 3975WX: `roleKernelEq12` 14,641 and 14,721 ns/op before, 14,736 and 14,726 after; the
  means are 14,681.2 and 14,731.1 (+49.9 ns/op, +0.34%). The two before runs span 80.3 ns/op, the two after runs 9.5,
  and both after scores exceed both before scores; two runs per side neither establish nor rule out a cost of this
  size, and no bar was set. The no-law `roleKernel` 14,149 and 14,109 before, 13,988 and 14,145 after. JSON in
  `docs/laminart/bench/kit-costs/k61-*.json`.

### Existing Infrastructure Audit

`Signal`, `Kernels.rectified`, the law stage and the compensated add exist and are reused unchanged. No new class
is added.

### Decision Rationale

The linear gate is the kit change every row of Gap 1 needs, and the kit already has the signal kind. Widening the two laws costs one branch. A separate `LinearOutstarLaw` class would copy the precision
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

The outstar and instar laws can transcribe MOTIVATOR eqs 6 and 7 (eq 7's update through `OutstarLaw`, by the inferred mapping of Gap 1) and navigation eqs 8 (one law per scale) and 13,
and 1976 Part I eq 6 and DIRECT eqs 14 and 21 once a circuit carries their targets as slabs. pARTSCAN eq 22 and READ
eqs 14 and 15 still wait on G12, and 1976 Part II eq 11 has the same kind of target. G6 (the dopamine-gated law) can start once this lands. No current circuit changes.

### Risks and Mitigations

- An identity gate on an activity that can go negative makes the weight diverge from its target. That is the
  printed law's behaviour. The law javadoc says so, and a circuit that wants a floor uses `Signal.thresholdLinear`.
- A linear gate does not saturate, so a large activity times a large rate can make explicit Euler overshoot. Per
  step the outstar multiplies `M - Y` by `1 - dt a2 g` (`OutstarLaw.java:107`), and the instar multiplies the weight's
  distance to its equilibrium by `1 - dt a g (d x_i + h (total - x_i))` (`InstarLaw.java:127`; 104-research-6). Each
  factor must stay in [0, 1) for a monotone approach; below -1 (for the outstar, `dt a2 g` above 2) the step diverges. The fidelity test's
  closed form shows the outstar case. Nothing in the laws checks the bound: a circuit's description must keep it at
  the largest gate `g_max`, and its own RDR records `g_max` and the bound for its law.

## Implementation Plan

### Step 1: Tests first

Add the three fidelity tests of K61 to `OutstarLawTest` and `InstarLawTest`: the outstar closed form, the instar
rate test, and the n = 0 gate against a hand-computed linear gate. Each test drives the production class, so all
three fail against the current constructors, which refuse n = 0.

Add the with-law digest test of K61, `ListParseLearningBitIdentityTest`, and pin its digest on the tree before the
change. It passes before the change and must pass unchanged after it.

### Step 2: The change

In `InstarLaw` and `OutstarLaw`, remove the `gate.n() < 1` guard, add the final field `linearGate = gate.n() == 0`,
and compute the gate as in Technical Design. Update the constructor javadoc (`@param gate`, now "a threshold-linear,
identity or Hill signal") and the class javadoc (the printed laws of Gap 1; that n = 0 never reaches
`Kernels.hill`; that a negative unrectified gate makes the weight diverge; the law's per-step Euler factor; and that
`h2` is not read at n = 0).

### Step 3: Bit-identity and the default build

Run the default build through `lab-remote`. The digest tests must pass unchanged: `CartwordBitIdentityTest`,
`Kg14BitIdentityTest` and `ListParseBitIdentityTest` without a law, and `ListParseLearningBitIdentityTest` from
Step 1 with both laws, and `CommitmentTest`, `FastCommitTest` and `IdentityTagsTest` with the KG14 instar.
`KitLearningLawSweepTest` and `ListParseLearningProtocolTest` must also pass; they check the
laws against a tolerance and within one run, not against pre-change bits. `CorticalStructureTest` must pass with no new
provenance comment.

### Step 4: Cost

Run `Kg14StepBenchmark` on the step before the change and after it (chas, `lab-m`), and record both numbers and
their ratio in K61. Write the T2 kit record.

## Success Criteria

- The three new fidelity tests pass, and the wrong-value control (a gate computed as `u / (h2 + u)`) fails them.
- Every digest test listed in Step 3, the with-law digest pinned in Step 1 included, passes with no change to its
  expected value.
- The default build passes, including `CorticalStructureTest`.
- K61 records the measured cost before and after the change.
- No circuit class changes. A circuit that uses the linear gate gets its own RDR.

## Revision History

- 2026-12-15: Gate round 1 — PASSED (0 Critical, 3 Significant, 0 ship-blocker(s)); blob `766f225ae7c5`; critique `dyad_rdr/104-gate-critique-2026-12-15-r1`.
- 2026-12-15: Gate round 2 — PASSED (0 Critical, 1 Significant, 0 ship-blocker(s)); blob `eeed25873ec5`; critique `dyad_rdr/104-gate-critique-2026-12-15-r2`.
- 2026-12-15: Gate round 3 — PASSED (0 Critical, 0 Significant, 0 ship-blocker(s)); blob `0c6bbf4b96b6`; critique `dyad_rdr/104-gate-critique-2026-12-15-r3`.
- 2026-12-15: After acceptance, K61's test descriptions amended to the reviewed code (bc94d59): the instar test asserts
  the Euler closed form in place of "halves the time", and both closed-form tolerances are n float epsilons, where
  the accepted text said "the compensated pair's error"; the As built note added. At close, after an independent review by a
  second model (lamina/astra-reply-k61-rdr104-close-20261215): MOTIVATOR eq 7 restated as a printed instar whose
  update `OutstarLaw` carries, the cost and digest descriptions corrected, the saturation tests added, and the
  clean-build count recorded. The n-epsilon tolerance, looser than the accepted "compensated pair's error", was
  accepted as the K61 test criterion at close.
- 2026-12-18: Correction note (lamina-dm9): Technical Design and Risks say nothing in the law checks the linear gate's per-step Euler factor. Since kit record K63 (RDR-099), with `-Dlamina.cortical.rateCheck=true` each law checks dt times its decay rate against 2 for every active tap; between 1 and 2 a step still passes and overshoots. No original text changed.
