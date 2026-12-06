---
name: ode-integration
description: Use when implementing or modifying a layer, pathway term, masking field, habituative gate or any Grossberg dynamics in lamina; when porting a paper's equations onto the kit; when choosing a time step; or when writing a fidelity test against a paper's equations or figures.
---

# ODE integration in lamina

## Fidelity

Every model is a numerical integration of the published equations, term by term. No if-statement
approximations of an ODE.

1. The test instantiates the production class, never test-local scaffolding.
2. The production step matches the cited equation term by term, and the test says which equation.
3. The test asserts a quantitative match to a paper figure or an analytical equilibrium. Where the
   printed model does not reproduce its own figure, say so in the class javadoc and the RDR; agreement
   with legacy code is not a figure match.

## The shunting form

`Shunt` holds one population's constants:

```
timeScale * dx/dt = -decay x + (ceiling - e x) P - (x + floor) Q
```

P is the excitatory drive and Q the inhibitory one. `e` is 1 (shunting) or 0 with ceiling 1 (additive in
its drive, kit record K51). It is a multiplier, never a branch. The rate itself is
`Kernels.shuntRate`; signal functions (rectified, Hill, Heaviside) are in `Kernels` and `Signal`.

## Porting a paper onto the kit

- A circuit is an assembly: `Layer6`, `Layer4` and `Layer23` role kernels, each given a `TermSet` of
  pathway terms (`Linear`, `Rectified`, `Gated`, `Hill`, `WeightedSum`, `OffSurround`, `Masking`,
  `FactoredMasking`, `Habituated`, `RateGate`, ...), inside a `CorticalModule`, joined by `Projection`s.
- Write the equation-to-kit table first: one row per term, its kit form, and whether it needs a kit
  change. A kit change gets a K-number record and must leave existing circuits bit-identical.
- Role kernels never branch on a circuit. A paper's reading options are description data.
- `com.hellblazer.lamina.dynamics` holds the earlier hand-written ports (LIST PARSE, the KG14 working
  memory and masking field). They are the legacy subjects the kit ports are tested against.

## The step

- One loop computes the rate and writes `next = cur + dt * f(cur)`: no derivative buffer, no store and
  reload between terms, no allocation in the step.
- Each area owns two slabs and ping-pongs them.
- State is FP32 (`float`). Time is computed as `n * dt` in double.
- Batch members are separate networks stepping in lockstep. Reductions (off-surround totals, masking
  sums) are per member and never sum across the batch. A batch of different inputs must equal the same
  runs made singly, exactly.
- Generality has a measured cost: compare against a hand-fused step on the same layout with JMH, and
  record the ratio.

## Time step

- Pick dt by a stated rule, not by eye: halve until the readout stops changing and a self-derivative
  bound holds. RDR-094 Step 3 is the worked example.
- Use a power of two when pulse edges must fall on step boundaries; a pulse drives every step whose start
  time lies in its half-open interval.
- `RateCheck` (on in tests through `-Dlamina.cortical.rateCheck=true`, bound 1.5) bounds how far one step
  moves an activity. It is not a stability bound; check the self-derivative times dt separately.

## Higher order and convergence

- When Euler is not accurate enough, RK4 with pre-allocated k1..k4 slabs reused across steps.
- Convergence: a max-norm of the per-step change, one reduction per batch member, compared to a stated
  threshold.

## Tests

Long experiment runs are tagged `@Tag("slow")` and skipped by default
(`surefire.excludedGroups=slow`). Run them with `-Dsurefire.excludedGroups=none`; never `-Dgroups`.
Slow gates are outside CI, so say in the RDR which run protects each one.
