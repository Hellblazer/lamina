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

P is the excitatory drive and Q the inhibitory one. `floor` is a positive magnitude: the activity is
bounded below by -floor (floor 0 keeps it non-negative). `e` is 1 (shunting) or 0 with ceiling 1 (additive in
its drive, kit record K51). It is a multiplier, never a branch. The rate itself is
`Kernels.shuntRate`; signal functions (rectified, Hill, Heaviside) are in `Kernels` and `Signal`.

## Porting a paper onto the kit

- A circuit is an assembly of role kernels inside `CorticalModule`s joined by `Projection`s. Where each
  piece goes:
  - Drive and inhibition terms are `Term`s, a sealed set: `Linear`, `Gated`, `Rectified`, `Hill`,
    `GatedHill`, `HillOfGated`, `HillTimesGate`. The layer builds its own `TermSet` from them.
  - Each layer constructor takes its other parts as separate arguments: `Layer6(offset, cells, shunt,
    drives, modulatory, surround, gates, rateGate)`, `Layer4(offset, cells, shunt, drives, surround, gates,
    rateGate)`, `Layer23(offset, cells, shunt, drives, inhibition, gates, rateGate)`.
  - Reductions shared across a module (`Total`, `WeightedSum`, `Masking` and `FactoredMasking`) go to the
    `CorticalModule` constructor and are read by terms through the scratch buffer.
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

## Integration order

The kit integrates by simultaneous explicit Euler (RDR-093 OR-4), and the fidelity checks treat a step as
first order. When Euler error matters, halve dt by the rule above. A higher-order method (RK4 with
pre-allocated stage slabs) or a convergence test would be a kit change with its own K record; neither
exists.

## Tests

Long experiment runs are tagged `@Tag("slow")` and skipped by default through the pom property
`surefire.excludedGroups` (default `slow`). To run one: `-Dsurefire.excludedGroups=none`, and check that the
"Tests run" count includes the slow tests you meant to run. `-DexcludedGroups` is ignored here, and `-Dgroups=slow` or `-Dtest` without the override skips the slow
tests silently: an all-slow class such as `Kg14SelectivityTest` runs zero tests, a mixed class such as
`Kg14OracleTest` runs only its default methods, and both report BUILD SUCCESS. Slow gates are outside CI, so say
in the RDR which run protects each one.
