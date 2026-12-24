# STORE working memory (Bradski, Carpenter and Grossberg 1994)

STORE 1 and STORE 2 of Bradski, Carpenter and Grossberg, "STORE working memory networks for storage and recall of
arbitrary temporal sequences", Biological Cybernetics 71 (1994) 469-480, built on the kit from the printed equations
([RDR-107](../rdr/RDR-107-store-working-memory-on-the-kit.md), bead lamina-3mq). Package
`com.hellblazer.lamina.cortical.store`.

A STORE network holds a sequence of items as a pattern of activity, one cell per item, in which the relative sizes
of the activities carry the order. The pattern can be largest at the first item (primacy), largest at the last
(recency), or dip in the middle (a bow). STORE 1 has one parameter, the input strength A. STORE 2 is the paper's
name for the same network with a decay B on the first layer; B = 0 is STORE 1. STORE 3 and the ARTSTORE classifier
are not built. STORE 0, a one-layer form, exists only as a module built inside one test. KG14's documents use the
words "STORE 2" for their own item working memory, which is the same construction with other parameters; here the
name is the paper's.

Equation numbers and pages are the paper's. Pages 472 to 474 were viewed on the page for RDR-107.

## Equations and their kit parts

| Eq | Page | Printed form | Kit part |
| --- | --- | --- | --- |
| 1 | 472 | I_i = 1 while input i is on, else 0 | the input buffer; the schedule is `StoreCircuit.present` and `interval` |
| 2 | 472 | dx_i/dt = (A I_i + y_i - x_i x) I | `Layer4` with the additive shunt (e = 0), drives A I_i and y_i, an off-surround with no terms of its own over the total of x, a rate gate I |
| 7 | 473 | dx_i/dt = (A I_i + y_i - x_i x - B x_i) I | the same layer with decay B |
| 3 | 472 | dy_i/dt = (x_i - y_i) I^c, I^c = 1 - I | `Layer6` with the additive shunt, drive x_i, a rate gate 1 - I |
| 4 | 472 | dx_i/dt = (A I_i + x_i - x_i x) I | STORE 0: the eq 2 layer with x_i in place of y_i and no second layer (test only) |

x is the sum of x_k over every cell, the cell itself included, and I is the sum of the inputs. The state starts at
zero. The first layer moves only while an input is on and the second only between inputs. No kernel, term or role
of the kit changed: KG14's lower area already builds these two populations from the same roles.

## Open readings

The page does not settle five things. Each was fixed in RDR-107 before any run.

- OR-1. Eq 1 prints the lower bound as alpha_i - t_i; the prose on the same page gives the interval
  (t_i - alpha_i, t_i), and that is what is used.
- OR-2. No integration method or step is printed. The run is the kit's explicit Euler step at dt = 0.01.
- OR-3. Fig. 4 prints no input durations. The duration and the interval are both 50, chosen by the paper's own
  condition that each layer comes to rest within its phase, and tested at every grid point.
- OR-4. Seven items for the Fig. 4 grid, as the figure shows; 30 items for the asymptote, read over items 20 to 30.
- OR-5. The bow position J of a simulated run is the first j in 1 to 6 with x_j below x_(j+1), both read at the
  end of input j + 1, or none.

## Results

All of these run on the production `StoreCircuit` in `StoreFidelityTest` (43 tests) and were declared, with their
tolerances, in RDR-107 before the run. Values are from the run of 2026-12-23 at commit f212290. They are test
results; none has been graded for the results ledger.

| Check | Declared bound | Result |
| --- | --- | --- |
| Total activity at B = 0 against eq 6, S = 0.5 [1 + (1 + 4A)^(1/2)], at A = 1.1, 0.3, 0.09, 0.01 (inputs 20 to 30) | within 2 percent of 1.6619, 1.2416, 1.0831, 1.0099 | S_30 = 1.661896, 1.241625, 1.083102, 1.009911; worst relative miss 8.7e-6 |
| Ratios of earlier items unchanged as later items arrive (eq 11), A = 1.1 | change below 1 percent | worst change 3.2e-6 |
| Bow position on eleven panels of Fig. 4 | equal to the position the figure marks | equal on all eleven |
| The twelfth panel, A = 0.3 with B = 0.7 | x_1 and x_2 within 1e-4 at the end of input 2 | relative difference 3.9e-6 |
| Each layer at rest at the end of every input and interval, twelve grid points | rate over activity below 1e-3 | worst 1.5e-5 (A = 0.01, B = 0, first input); below float resolution elsewhere |
| Stored profile when dt halves to 0.005 | moves less than 1e-3 | worst 5.0e-6 |
| STORE 0 at A = 0.3 with inputs of 0.75 (Fig. 3a) | J = 4 | J = 4 |

The paper's bow rule (eq 23, p. 474) puts the bow at the first position j with S_j >= 1 - B, for 0 <= B < 1, where S_j is the total activity at position j; with B >= 1 the pattern is recency. The simulated bow (OR-5) is compared with the position Fig. 4 marks.

Bow positions, simulated and as Fig. 4 marks them (p. 474):

| A | B = 0 | B = 0.35 | B = 0.7 |
| --- | --- | --- | --- |
| 1.1 | 1 | 1 | 1 |
| 0.3 | 3 | 2 | tie |
| 0.09 | 5 | 5 | 3 |
| 0.01 | none | none | none |

What the numbers do and do not show:

- The asymptote row at A = 0.01 is weak evidence by its declared bound, since 2 percent around 1.0099 includes 1.
  The measured miss is far inside the bound at every A.
- At A = 0.3 with B = 0.7 the paper's own recursion (eq 16) puts the total exactly on the threshold of its bow rule
  (eq 23), so the first two items are equal. Fig. 4 marks position 2 there; the simulation's J is 1, by a relative
  difference of 3.9e-6. The panel is tested as a tie and its J is not scored.
- The STORE 0 result has a thin margin: x_3 exceeds x_4 by 0.08 percent. The margin does not depend on the step
  (x_3 / x_4 is 1.00079 at dt = 0.01, 1.00080 at 0.005 and 1.00080 at 0.001).
- The step-halving row shows the stored pattern does not depend on the step. It cannot show that a step is small
  enough to be stable; the kit's rate check does that.
- A check that the relaxation test can fail is in the class: at an input of 25 the slowest grid point reads 2.7e-3.
- The heights of the bars in Figs. 3 and 4 are not printed and are not a target.

## Running it

```bash
./mvnw test -Dtest='StoreCircuitBuildTest,StoreFormTest,StoreFidelityTest'
```

`StoreCircuitBuildTest` checks one Euler step of the production circuit against the printed right-hand side, and
that `present` and `interval` are the hand-stepped run. `StoreFormTest` checks that the kit's folded form of eq 2
is the printed bracket in float32. None of the three is tagged slow; the fidelity class takes about three seconds (3.06 s for 43 tests in the surefire report, `target/surefire-reports/TEST-com.hellblazer.lamina.cortical.store.StoreFidelityTest.xml`).
