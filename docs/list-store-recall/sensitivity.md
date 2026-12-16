# Store sensitivity at fixed input

This diagnostic asks how much replay depends on the time weighting of
the write. Each draw uses a single trained KG14 field, the same lists
and committed chunks, and identical cues and noise seeds. The three
arms differ only in the committed rows read back. See
`kg14/StoreSensitivity.java` and `listparse/StoreEndpoints.java` under
the cortical test sources. The design was fixed in T2
`lamina/store-recall-sensitivity-design` [59347], bead lamina-uii.2.

## Three writes

* **mean** uses `ListRecallStudy.learnStore` and the engineered mean in
  `ListStore.learn` from [run 4](README.md).
* **unit** uses the repeated-presentation endpoint of equation 8 with
  a₂ = 1 and a gate of one.
* **f2** uses the same endpoint with the printed cubic f₂ applied to
  rectified C. The difference from **unit** isolates the gate.

For a list of length L, sample pre-step Y and C from rest for 5L units
at 20,000 steps per unit. Both endpoints use the same single-chunk
`ListParseKitCircuit` trajectory with top-down input off. The assignment
to KG14 chunks is fixed. This leaves coupled learning with evolving
read-back for a separate experiment.

For each sample let b = Δt a₂ g. The tap update is (1 − b) M + b Y.
Starting with numerator S and mass w both zero, update S by b(Y − S)
and w by b(1 − w) in double precision. One pass maps any initial tap m
to (1 − w)m + S, so the periodic endpoint is S/w. Apply the same floor
as the mean when storing it. If w is zero keep the initial weight and
report a shut gate. Small positive w means slow convergence even when
the limiting tap is large.

## Pilot on seed 100

On hellmini on 2026-12-16, base `5d7de12`, training settled with
37 committed chunks across ten lists. A second run with the summary
columns on base `a779ae5` reproduced all 154 original records. Each list contributes once
to the median, regardless of twin count. No arm inverted a pair of
taps or elicited a response on either absent control.

| Write | Ordinary exact | Held exact | Median first/last |
|---|---:|---:|---:|
| mean | 10/10 | 10/10 | 5.030 |
| unit | 10/10 | 7/10 | 1.712 |
| f2 | 10/10 | 10/10 | 3.673 |

With held noise the unit gate missed lists 4, 6 and 9 (zero-based).
For example, on list 4, [4, 3, 0, 1], the mean taps were
[0.2962, 0.1913, 0.1062, 0.0393] and the unit taps were
[0.3891, 0.3351, 0.2804, 0.2063]. The ordering alone did not
ensure exact replay.

The f2 mass ranged from 1.046 × 10⁻⁶ to 4.079 × 10⁻⁶ per pass.
The distance to the fixed point shrinks by a factor of (1 − w)
per identical pass. Halving it would take about 170,000 to 663,000
presentations under the ideal recurrence. This endpoint comparison
leaves learning time in a coupled system unresolved.

The pilot covers one draw. The 300-list guard and the eight-seed
transfer study remain to be measured. The pilot command below
reports the median first/last ratio and inversion count in `tapSummary`
and the two replay counts and controls in `recall`. To extract the
records used for the table, run

```sh
awk -F '\t' '$1 == "tapSummary" || $1 == "recall"' target/store-sensitivity/pilot/rows.tsv
```

## Reproduction

From the repository root, run one mode at a time. The last argument
sets worker count. Each run replaces its own `target/store-sensitivity/<mode>/rows.tsv`.
Capture the log as well so the run status stays with the data.

```sh
lab-remote -c lab-m --fetch target/store-sensitivity/pilot/rows.tsv -- bash docs/list-store-recall/sensitivity.sh pilot 1
lab-remote -c lab-m --fetch target/store-sensitivity/recall/rows.tsv -- bash docs/list-store-recall/sensitivity.sh recall 4
lab-remote -c lab-m --fetch target/store-sensitivity/transfer/rows.tsv -- bash docs/list-store-recall/sensitivity.sh transfer 4
lab-remote -c lab-m -- ./mvnw -B test -Dsurefire.excludedGroups=none -Dtest=ListStoreTest,StoreEndpointsTest,StoreSensitivityTest
```

**Recall** uses six items and ten lists per draw, seeds 100–129.
The pilot repeats only seed 100. An exact list requires every committed
twin to replay it and at least one commitment. Held noise begins at
step zero. The full mean arm must replay 300/300 under both noise
schedules. Every draw must settle. The mean's zero-store and unlearned
controls must stay silent. Failures of those checks give a nonzero exit after
reporting the draws. In the unit and f2 arms, report any control
responses alongside replay failures and keep the draw.

**Transfer** uses five prefix pairs per calibration seed 11–18.
`ResonantListModes.prepare` fixes the b1 store and the C1 screen once
per draw. The transfer mean comes from `ListRecallStudy.learnStore`.
Only the screen uses the b1 rows. Each arm probes G at delays 0, 2 and 8
with the original +10 clock. A hit requires strict prefix leadership at onset and strict
long-list leadership at readout. `strictLead` pools twins. A missing
commitment scores zero. Screened-out pairs stay in the file and leave
the denominator. Only passed pairs receive probes. This diagnostic
does not select a readout or change either registered verdict.

## Reading the output

Tab-separated records begin with a type and seed. Indices start at zero.
Changes are counts relative to the mean on the same draw and delay.

| Type | Remaining fields in order |
|---|---|
| mass | list index, unit mass, f2 mass, f2 gate status |
| taps | list index, chunk, arm, list, ordered taps, first/last, adjacent ratios, inverted position pairs |
| tapSummary | arm, learned list count, median first/last across lists, inverted position pairs across all committed rows |
| list | list index, arm, exact, held exact, target, ordinary replay by twin |
| recall | arm, settled, exact count, held exact count, zero-store cues performing, unlearned cue performing |
| recallDelta | arm, change in exact count, change in held exact count |
| pair | pair index, arm, delay, fate, prefix leads at onset, long list leads at readout |
| transfer | arm, delay, scored pairs, prefix leads, long-list leads, hits, change in hits |
