# RDR-102 critical assumption 8: eq 3's term by operator splitting

Declared 2026-12-12, before the run. Bead `lamina-qio`. Seeds 11 to 18 (the calibration seeds; 80 lists), the lists of `ListRecallStudy.lists` as they stand at this commit.

Assumption 8: recall adds eq 3's read-back term to layer 6 by splitting, `Y_i += dt (1 - Y_i) Σ_j f1(c_j) M_ji` before the circuit steps, and this was not checked against the same drive inside the step.

## Variants

Test-scope code only (`SpikeRecall`, `src/test/java/.../cortical/listparse/recallspike/`); the shipped `ListRecall` is untouched, and `RecallSpikeTest#theBaselineIsTheShippedRecall` compares the SPLIT variant's performed sequences with `ListRecall.run`.

- SPLIT: the shipped step. `Y1 = Y + dt (1 - Y) T; Y' = Y1 + dt f(Y1)`, where T is the read-back drive and f the rest of layer 6's right-hand side.
- FUSED: T enters the same explicit Euler step as the rest of the drive. The step runs without it, and `dt (1 - Y) T`, with Y and T at the start of the step, is added to the state the step produces: `Y' = Y + dt f(Y) + dt (1 - Y) T`. The two differ by the cross term, of order dt squared, and the motor circuit reads layer 6 one step later under FUSED.

Both run at 2000 steps per unit (the declared recall step) and at 4000 (dt halved), with the M readout, an M = 0 readout and the held-noise readout, on the same noise draws. Layer 6 is sampled every quarter time unit (before the step's own addition, so both variants are read at the same point of the step); the field is stepped at the same dt in both.

## Expectation and falsifier

Expectation: the performed sequences are identical between SPLIT and FUSED at both steps, and the Y traces differ by under 1e-3.

Falsifier: any performed sequence differs between SPLIT and FUSED on seeds 11 to 18 (80 lists, the M readout; the M = 0 and held-noise readouts are reported beside it). A Y difference of 1e-3 or more is reported but is not the falsifier; the stated bound is the expectation.

Run: `lab-remote -c lab-m --wait 180 --fetch target/list-store-recall/spikes6 -- bash docs/list-store-recall/spikes/run.sh spikes6 suite6 8`. Records: `split.tsv` (per draw and step), `split.out`.

## Result

Run `spikes6` (rev 079c872 plus the uncommitted spike code of this commit, hellmini `lab-mac-m`, 2026-12-12). Seeds 11 to 18, 8 draws, all settled. 139 chunks cued per readout (131 committed chunks of the 80 lists and 8 unlearned controls), three readouts (M, M = 0, held noise).

| | 2000 steps per unit | 4000 steps per unit (dt halved) |
| --- | --- | --- |
| shipped `ListRecall.run` against SPLIT, performed sequences that differ | 0 | 0 |
| SPLIT against FUSED, performed sequences that differ (all three readouts) | 0 | 0 |
| exact lists of 80, SPLIT / FUSED | 80 / 80 | 80 / 80 |
| held noise, SPLIT / FUSED | 80 / 80 | 80 / 80 |
| M = 0 cues performing, SPLIT / FUSED | 0 / 0 | 0 / 0 |
| unlearned chunk performing, SPLIT / FUSED | 0 / 0 | 0 / 0 |
| largest SPLIT against FUSED difference of Y, over every quarter unit, item and member | 3.201e-05 | 1.597e-05 |

The falsifier did not fire: no performed sequence differs. The Y difference is 3.2e-5 at the declared step, 31 times under the 1e-3 the expectation named, and it halves when dt halves (1.6e-5), the first-order behaviour of a splitting whose error is the cross term.

The circuit's own discretisation is larger than the splitting. Layer 6 sampled at the declared step against dt halved differs by 9.56e-4 under SPLIT and 9.51e-4 under FUSED, and SPLIT at 2000 against FUSED at 4000 by 9.51e-4, so the choice of splitting is a small part of the step error of the whole circuit, and the performed sequences do not change with the step (0 of 139 chunks, both variants).

Not run: a reference integration at a much finer dt (the comparison above is the two Euler variants at dt and dt/2), and a variant where the motor reads layer 6 inside the same step as the term. The largest difference is the same to four digits in all 8 draws, and the same in the M and held-noise readouts (noise does not enter layer 6). The record does not say which member attains it. A diagnostic on one 5-item draw (seed 2, not in the record, run on the laptop) gives per member 2.7e-5 to 3.2e-5 for the learned chunks, each at the sample where Y sits on its plateau near .80 (.7975 to .8045), the level every well-read list reaches, and 3.9e-6 for the unlearned control. That is why the maximum repeats across draws; the 3.201e-5 of that diagnostic is the record's maximum to four digits.

Verdict on assumption 8: verified for the declared recall. The splitting is a first-order choice with a difference of 3e-5 in Y from the same drive inside the step, and no performed sequence depends on it. Records: `split.tsv`, `split.out`.
