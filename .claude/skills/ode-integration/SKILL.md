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
- The self-derivative bound, as a number. With its inputs held over a step the shunting form is linear in x:
  dx/dt = -k x + c with k = (decay + e P + Q) / timeScale. The Euler step is then a convex combination of the
  old state and the equilibrium c / k when dt k <= 1, so the activity stays inside [-floor, ceiling]
  exactly; it oscillates for 1 < dt k < 2 and diverges above 2. Check dt k against these, per population,
  at the largest drive a run reaches.

## Integration order

The kit integrates by simultaneous explicit Euler (RDR-093 OR-4), and the fidelity checks treat a step as
first order. When Euler error matters, halve dt by the rule above. A higher-order method (RK4 with
pre-allocated stage slabs) would be a kit change with its own K record.

- Observed order, test side. dt against dt/2 shows a readout is stable, not that the method is first order.
  Run the production step at dt, dt/2, dt/4 and dt/8 on a smooth problem, take the error against an FP64
  run at a much finer step, and fit the slope of log error on log dt: about 1 for Euler. Use two problems
  with different time scales (one can hide an error by cancellation), and assert the FP32 round-off floor
  exists so a plateau is not read as a failure. No such test exists yet.
- Manufactured solution. Pick a smooth x(t) inside the bounds, solve the shunting form for the drive P(t)
  that produces it, feed that drive through a production layer, and compare. It tests `Kernels.shuntRate`
  and the step together against an exact answer.
- Exponential step. The same linearity gives x_next = c/k + (x - c/k) exp(-k dt): exact for inputs held
  over the step and inside the bounds at any dt. It is the candidate for stiff layers, as an option with
  its own K record (existing circuits stay bit-identical), its own order test, and a test that it agrees
  with Euler to first order.
- Events. Event times are scored within one step. Linear interpolation of a crossing between the two
  samples that bracket it moves the error from order dt to order dt squared at no simulation cost (a
  recorder change). Near-step signal functions (high Hill exponents, Heaviside gates) lower the observed
  order near the switch: measure it, record the drop.

## Noise

- The cARTWORD harness holds each random draw for a fixed model time (OR-19), so the integrated noise does
  not depend on dt while the hold is longer than the step.
- Noise added as a Wiener increment scales as sigma times sqrt(dt) per step (Euler-Maruyama: strong order
  1/2, weak order 1; Higham 2001). A dt-halving test with such noise must share the path: draw the finest
  increments once and sum pairs for the coarser run. Weak-error claims need many seeds and an interval.

## Experiments

Stochastic gates are statistics; the helpers are in `com.hellblazer.lamina.stats` (test tree).

- Write the gate before the run, and choose the run count by power: the target rate, the rate it must be
  told from, alpha and power (`TestStats.requiredRuns`). A fixed count such as 18 of 20 passes a true rate
  of 0.90 only 68% of the time; telling 0.9 from 0.7 at two-sided .05 and power .8 takes 31 runs.
- Gate a rate on the one-sided Wilson lower bound (`TestStats.wilsonLower95`), not a raw count.
- Derive every trial seed from names (`SeedStreams.seed`), in a calibration, test or held-out stream.
  Calibrate on one stream, score on another, and report both. Never build seeds by arithmetic on another
  seed; adding a condition must not move any other condition's numbers.
- Compare variants on the same seeds and score per-seed differences (`TestStats.pairedDifference`).
  Resample seeds, never trials within a seed; percentile intervals need about ten seeds or more.
- When one harness scores many configs, control the family: Holm for gates that must all hold,
  Benjamini-Hochberg for exploratory sweeps. Record the number of comparisons with the result.
- A "no difference" claim needs a margin fixed in advance; `TestStats.equivalent` checks that the 90%
  interval of the paired difference lies inside it.
- For calibration over several constants, a Latin hypercube or Sobol design covers the space better than a
  grid at the same budget.
- Existing harnesses keep their own Wilson code and seeds until their owners move them: changing a z value
  or a seed can flip a recorded verdict, so a move re-runs the gate and records the result.

## Tests

Long experiment runs are tagged `@Tag("slow")` and skipped by default through the pom property
`surefire.excludedGroups` (default `slow`). To run one: `-Dsurefire.excludedGroups=none`, and check that the
"Tests run" count includes the slow tests you meant to run. `-DexcludedGroups` is ignored here, and `-Dgroups=slow` or `-Dtest` without the override skips the slow
tests silently: an all-slow class such as `Kg14SelectivityTest` runs zero tests, a mixed class such as
`Kg14OracleTest` runs only its default methods, and both report BUILD SUCCESS. Slow gates are outside CI, so say
in the RDR which run protects each one.
