# Does opening the input contour change surface filling?

In both displays, opening a gap in the image let more than half the
activity escape the square. With a closed outline less than 0.03% escaped.
The central surface drive was identical in every condition.

## Measurement

`ContourFillJoinTest` uses the batch-one path already in the model.
At side length n the square spans [n/4, 3n/4) on both axes. Its two-pixel
wall has drive 0.12 on zero. For the gap, remove columns [3n/8, 5n/8)
from the top two wall rows **before** computing the boundary. Run
`LaminartBoundary.core5Cg4` from rest on each image. This placement lets
grouping act on the altered input. We did not measure boundary activity
inside the gap, so the extent of contour completion is unknown. The earlier
`FillingInLaminartCapability` experiment cut the computed boundary.

Pass the corner values through `BoundaryGate` with the printed parameters.
Drive the central 2×2 cells of `SurfaceFillIn` at one and solve to equilibrium.
The zero-wall control feeds zero corners. The bypass keeps the closed
corners and sets ν to zero.

Leakage E is the activity outside the outer square divided by all activity,
including the wall. Filling F divides the mean on undriven interior cells by
4/A, where A is the area inside the wall including the four driven cells.
The interior excludes the wall strip even under the gap.

## Results

Lab run on hellmini, 2026-12-16, base `5d7de12`, lamina-vk5.10.
Peak Y is the maximum corner value. Time is the boundary settling time.
The bypass reuses the closed corners. Iterations count the surface solve.

| Side | Condition | E | F | Peak Y | Time | Iterations |
|---:|---|---:|---:|---:|---:|---:|
| 32 | Closed | 0.00023802 | 0.95867533 | 0.85839128 | 1135.90 | 71 |
| 32 | Gap | 0.64594937 | 0.30827886 | 0.85480428 | 1140.70 | 631 |
| 32 | Zero wall | 0.72978122 | 0.15672050 | 0 | — | 81 |
| 32 | Bypass | 0.72978122 | 0.15672050 | 0.85839128 | — | 81 |
| 48 | Closed | 0.00012137 | 0.97750542 | 0.93826640 | 952.80 | 91 |
| 48 | Gap | 0.50627119 | 0.46104435 | 0.93531364 | 1197.00 | 806 |
| 48 | Zero wall | 0.70577378 | 0.21289525 | 0 | — | 667 |
| 48 | Bypass | 0.70577378 | 0.21289525 | 0.93826640 | — | 667 |

Both sizes met the thresholds fixed before the run in T2
`lamina/g26-contour-fill-join-design` [59346]. The gap must raise E by
at least 0.05 over closed and stay within 0.01 above the zero-wall E or
lower. Closing the wall must lower E by at least 0.20 from zero wall
and raise F by at least 0.20 to at least 0.50. Both boundary solves
per size converged, every surface solve finished below the cap, total
activity stayed within 0.1% of four and bypass matched zero wall exactly.

The change in the input contour affects filling with a fixed source.
These two displays cannot distinguish local edge detection from recurrent
grouping. Batched execution remains outside this test.

## Reproduction

Run from the repository root. Check that both sizes print `PASS`.
The suite includes the one-dimensional equilibrium and two-dimensional
gate checks.

```sh
lab-remote -c lab-m -- ./mvnw -B test -Dsurefire.excludedGroups=none \
  -Dtest=ContourFillJoinTest,BoundaryGateTest,SurfaceFillInTest,LaminartBoundaryTest,DefaultBoundaryTest
```
