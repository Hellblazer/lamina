# ARTPHONE (Grossberg, Boardman and Cohen 1997)

ARTPHONE of Grossberg, Boardman and Cohen, "Neural dynamics of variable-rate speech categorization", Journal of
Experimental Psychology: Human Perception and Performance 23 (1997) 481-503, built on the kit from the printed
equations ([RDR-108](../rdr/RDR-108-artphone-on-the-kit.md), bead lamina-e84). Package
`com.hellblazer.lamina.cortical.artphone`.

A listener hears one stop consonant or two in a pair of syllables depending on the silence between them. Two unlike
stops (a cluster) are heard as two from about 70 ms of silence; two like stops (a geminate) need about 200 ms. Both
boundaries move with the mean silence of the series the listener hears. ARTPHONE explains the cluster boundary by
reset, the geminate boundary by the collapse of a resonance, and the shift by a gain that follows the input rate.

Terms. An item is a cell w of the working memory. A chunk is a cell u that the item excites and that feeds back to
it. A gate is a value z between 0 and 1 that multiplies a signal and runs down while the signal is strong. A silent
interval is the time from the end of the first input to the start of the second. A resonance is the long response
the item and chunk hold each other in after a brief input; it ends when the gates run down.

The orienting subsystem the paper adds afterwards (eqs 12 to 14, Fig. 18) is not built, and neither are chunks for
lists longer than one item.

## Equations and their kit parts

The equations are eqs 1 to 6, 9 and 10 (pp. 490-491). No kernel, term or layer of the kit changed.

| Eq | Printed form |
| --- | --- |
| 1 | `dw_j/dt = g(r)[(beta - w_j)(I_j + u_j z_ju) - w_j (alpha + kappa sum_{k != j} I_k)]` |
| 2 | `g(r) = chi + phi r^eta` |
| 3 | `du_j/dt = g(r)[(beta - u_j) w_j^+ z_jw - delta u_j]`, with `w_j^+ = max(w_j - gamma, 0)` |
| 4 | `dz_jw/dt = zeta (1 - z_jw) - h(w_j^+) z_jw` |
| 5 | `dz_ju/dt = zeta (1 - z_ju) - h(u_j) z_ju` |
| 6 | `h(x) = lambda x + mu x^2` |
| 9 | `dr/dt = w(t)(-nu r + I)`, with I the total input |
| 10 | `w(t) = 1` while `I >= epsilon` or within tau of the last such time, else 0 |

Here w_j is item j, u_j its chunk, z_jw and z_ju the two transmitter gates, r the rate estimate and g the gain.

| Printed term | Kit part |
| --- | --- |
| eq 1, item w | `Layer4` with a shunt of decay alpha and ceiling beta; drives `Linear` (the input) and `Gated` (the chunk through z_ju); an `OffSurround` of the other inputs with weight kappa |
| eq 3, chunk u | `Layer6` with a shunt of decay delta and ceiling beta; drive `Gated` (the item signal above gamma through z_jw), the signal written to scratch by a `WeightedSum` of a `Rectified` term with identity weights |
| eqs 4 and 6, gate z_jw | `Habituated` on the item's threshold-linear signal |
| eqs 5 and 6, gate z_ju | `Habituated` on the chunk |
| eq 9, rate estimate r | a one-cell `Layer6` driven by the total input, under a `RateGate` on the window channel |
| eq 10, window | an input channel written by `ArtphoneProtocol`: 1 while an input is on and for tau after it ends |
| eq 2, gain | a `RateGate` with bias chi and slope phi on a scratch value holding r^6, which three chained `Total`s of `Product` terms compute as r^2, r^4 and r^6 |

A fixed gain, as in Figs. 10 to 13, is the same `RateGate` with bias g and slope 0.

## Open readings

The paper leaves these unstated; the RDR records each as OR-n.

- OR-1. One model time unit is 10 ms. The paper gives its Runge-Kutta step as 0.1 with no unit. At 1 ms per unit
  nothing in Fig. 10 is reproduced; at 10 ms per unit all of it is.
- OR-2. Integration is the kit's explicit Euler step at dt = 0.005 units (0.05 ms), checked against a float64
  Runge-Kutta reference and a halved step.
- OR-3. The input amplitude is 0.1, read off the pulse drawn in Figs. 10, 12 and 13. Epsilon of eq 10 is 0.05.
  Pulse edges and silences are whole numbers of steps.
- OR-4. Figs. 12 and 13 use the Fig. 10 parameters with kappa = 100 and gain 1.1; the second pulse starts at 230 ms
  in Fig. 12 and at 90 ms in Fig. 13.
- OR-5. z_jw gates the item's signal to the chunk and z_ju the chunk's signal to the item, as eqs 3 to 5 have them.
- OR-6. Trial series follow Fig. 3: equal weights over 11 silences with no anchor; with an anchor, weight 30 on the
  anchor and 10 on each of the other seven, over the 8 shortest silences (low anchor, the anchor is the shortest)
  or the 8 longest (high anchor, the anchor is the longest). Ten warm-up trials alternate the shortest and longest
  silence, starting with the shortest.
- OR-7. Each trial runs until the window closes.
- OR-8. Detection. Each local maximum of a chunk plus a Gaussian draw of standard deviation sigma is compared with
  theta. After a detected maximum, that chunk's next local minimum plus a draw must fall below theta before a later
  maximum of the same chunk can count; no later minimum re-arms it. A flat top is one extremum with one draw, and
  the ends of a trace are not extrema. A trial is a two-stop trial when at least two responses are detected.
- OR-9. The boundary of a curve is the silence at which the two-stop proportion, linearly interpolated between
  tested silences, first reaches 50 percent. A curve that never reaches it has no boundary. A curve already there at
  its shortest silence has only an upper bound, which the code flags.

## Results

Runs of 2026-12-24 at commit 37d6eb0. The results are not graded for the results ledger; no registration was made.
The figure rows are confirmations and not blind tests: a float64 integration outside the kit had given the same
numbers before the circuit was built.

### Fig. 10, single input, gain 1.1

Bound: 0.008 in value and 5 ms in time against the figure, as measured from a render of p. 492.

| Landmark | Figure | Production circuit |
| --- | --- | --- |
| w when the input ends | 0.162 | 0.1624 |
| w dip | 0.137 at 44 ms | 0.1375 at 45.4 ms |
| w peak | 0.242 at 133 ms | 0.2424 at 134.4 ms |
| u peak | 0.276 at 147 ms | 0.2765 at 149.6 ms |
| u rises through 0.2 | 104 ms | 105.6 ms |
| u falls through 0.2 | 208 ms | 210.4 ms |
| z_jw minimum | 0.766 at 177 ms | 0.7672 at 178.1 ms |
| z_ju minimum | 0.434 at 189 ms | 0.4324 at 191.1 ms |

The Runge-Kutta reference and the run at half the step agree with the production column to 0.0002 and 0.05 ms,
against a bound of 0.005 and 2 ms.

### Figs. 12 and 13, two inputs

| Figure | Target | Production circuit |
| --- | --- | --- |
| Fig. 12, same item, second pulse at 230 ms | two maxima of u above 0.2, a minimum below 0.2 between | 0.2765 at 149.6 ms and 0.2620 at 270.4 ms; 0.1662 at 232.6 ms |
| Fig. 13, second item at 90 ms, first chunk | below 0.2, within 0.008 of 0.157 | 0.1559 at 90.2 ms |
| Fig. 13, second chunk | within 0.008 of 0.277 and 5 ms of 240 ms | 0.2765 at 239.6 ms |

### Gain

With the parameters of Fig. 15 (gamma 0.097, theta 0.22) the time u first exceeds 0.22 and the time it falls back
both decrease as the gain rises, and at gain 1.0 there is no response (u peaks at 0.071).

| Gain | Onset | Offset |
| --- | --- | --- |
| 1.05 | 112.5 ms | 202.9 ms |
| 1.1 | 90.3 ms | 180.2 ms |
| 1.15 | 77.3 ms | 166.0 ms |
| 1.2 | 68.2 ms | 155.3 ms |

The printed curves of Fig. 15 for mu = 2 read about 20 to 30 ms earlier than these times at the same gains. The
difference is close to the pulse length and is not explained. The curves are not a target; the direction of change
and the absence of a response at gain 1.0 are.

### Rate estimate and the Repp series

Fig. 7 parameters, six distributions, eight series of 100 scored trials each after 10 warm-up trials, seeds fixed
before the first run. The time average of r over the open-window time of the scored trials is compared with the
paper's fit, r(s) = 1.9 exp(-s / 256) + 1.25 (eq 11), bound 15 percent.

| Distribution | Mean silence | r average | eq 11 | Difference | Boundary | Proportion, shortest and longest silence |
| --- | --- | --- | --- | --- | --- | --- |
| Cluster, low anchor | 42.4 ms | 2.640 | 2.860 | -7.7 percent | 50.5 ms | 0.04, 0.81 |
| Cluster, no anchor | 65.1 ms | 2.515 | 2.724 | -7.7 percent | 65.0 ms | 0.03, 0.73 |
| Cluster, high anchor | 87.6 ms | 2.405 | 2.600 | -7.5 percent | 65.0 ms | 0.17, 0.70 |
| Geminate, low anchor | 172.3 ms | 2.055 | 2.219 | -7.4 percent | 230.2 ms | 0.00, 0.63 |
| Geminate, no anchor | 215.8 ms | 1.915 | 2.068 | -7.4 percent | 228.7 ms | 0.00, 0.61 |
| Geminate, high anchor | 261.3 ms | 1.786 | 1.935 | -7.7 percent | 281.3 ms | 0.16, 0.53 |

Scored rows:

| Target | Result |
| --- | --- |
| Rate estimate within 15 percent of eq 11, all six distributions | met, 7.4 to 7.7 percent under |
| No-anchor cluster boundary between 30 and 80 ms | met, 65.0 ms |
| Each curve higher at its longest silence than at its shortest | met, all six |
| Cluster boundaries ordered low, no, high anchor | missed: 50.5, 65.0, 65.0 ms |

The missed row is a tie. The no-anchor and high-anchor cluster curves are both exactly 0.5 at the tested silence of
65 ms (30 of 60 trials and 34 of 68), so the boundary of OR-9 is 65 ms for both. Whether the tie comes from the noise
draw at 60 to 70 trials per silence or from the model placing the two boundaries closer than the paper's curves do
is not yet understood (bead lamina-k52). No constant, seed or tolerance was changed.

Reported and not scored: the geminate boundaries (230.2, 228.7 and 281.3 ms for low, no and high anchor, so low and
no anchor are out of order by 1.4 ms), the no-anchor geminate boundary minus the cluster boundary (163.7 ms), and
the levels of the curves.

The six measured curves, as two-stop responses over trials at each silence:

| Cluster silence | Low anchor | No anchor | High anchor |
| --- | --- | --- | --- |
| 15 ms | 10 of 246 (0.04) | 2 of 77 (0.03) | not tested |
| 25 ms | 7 of 75 (0.09) | 3 of 64 (0.05) | not tested |
| 35 ms | 19 of 77 (0.25) | 11 of 90 (0.12) | not tested |
| 45 ms | 38 of 91 (0.42) | 9 of 61 (0.15) | 14 of 81 (0.17) |
| 55 ms | 42 of 74 (0.57) | 29 of 72 (0.40) | 17 of 73 (0.23) |
| 65 ms | 67 of 95 (0.71) | 30 of 60 (0.50) | 34 of 68 (0.50) |
| 75 ms | 58 of 74 (0.78) | 43 of 83 (0.52) | 45 of 78 (0.58) |
| 85 ms | 55 of 68 (0.81) | 54 of 72 (0.75) | 67 of 93 (0.72) |
| 95 ms | not tested | 56 of 73 (0.77) | 59 of 91 (0.65) |
| 105 ms | not tested | 58 of 75 (0.77) | 53 of 78 (0.68) |
| 115 ms | not tested | 53 of 73 (0.73) | 167 of 238 (0.70) |

| Geminate silence | Low anchor | No anchor | High anchor |
| --- | --- | --- | --- |
| 115 ms | 0 of 232 (0.00) | 0 of 66 (0.00) | not tested |
| 135 ms | 6 of 68 (0.09) | 0 of 81 (0.00) | not tested |
| 155 ms | 24 of 95 (0.25) | 10 of 73 (0.14) | not tested |
| 175 ms | 21 of 78 (0.27) | 11 of 72 (0.15) | 9 of 57 (0.16) |
| 195 ms | 28 of 77 (0.36) | 21 of 71 (0.30) | 28 of 93 (0.30) |
| 215 ms | 39 of 88 (0.44) | 30 of 64 (0.47) | 32 of 78 (0.41) |
| 235 ms | 43 of 83 (0.52) | 36 of 70 (0.51) | 30 of 74 (0.41) |
| 255 ms | 50 of 79 (0.63) | 44 of 81 (0.54) | 43 of 93 (0.46) |
| 275 ms | not tested | 40 of 71 (0.56) | 33 of 67 (0.49) |
| 295 ms | not tested | 45 of 81 (0.56) | 48 of 93 (0.52) |
| 315 ms | not tested | 43 of 70 (0.61) | 129 of 245 (0.53) |

### The 65 ms tie, checked (lamina-k52)

`ArtphoneTieCheckTest` reruns the three cluster distributions under four conditions. It is a measurement: it asserts
only that the first condition reproduces the scored run. The second seed set adds 1000 to the seed index and was
fixed before its first run.

| Condition | Low anchor | No anchor | High anchor |
| --- | --- | --- | --- |
| Original seeds, 8 series | 50.5 ms | 65.0 ms | 65.0 ms |
| Original seeds, 16 series | 53.3 ms | 65.6 ms | 67.3 ms |
| Second seeds, 8 series | 51.0 ms | 64.0 ms | 70.3 ms |
| Second seeds, 16 series | 51.1 ms | 60.0 ms | 71.1 ms |

The boundaries come out in the paper's order in the three other conditions, by 1.7 to 11 ms between no anchor and
high anchor. So the tie in the scored run is the noise draw at 60 to 70 trials per silence. With 16 series the seed
formula repeats seeds across distributions (series 10 to 15 of one are series 0 to 5 of the next), so those two rows
are not independent draws; the second-seed row at 8 series has no repeats. The scored row of the Repp series is
left as declared and still misses on its own seeds.

What the numbers do and do not show:

- The paper's own simulated no-anchor cluster curve crosses 50 percent near 60 ms (Fig. 8); about 70 ms is the
  listeners' value. The band of 30 to 80 ms holds both, and the measured 65.0 ms lies between them.
- The paper reports a difference of about 150 ms between the no-anchor geminate and cluster boundaries. The measured
  163.7 ms is not scored: the geminate curves top out near 0.6, so they are nearly flat where they cross 50 percent
  and the crossing moves with the noise draw. The geminate rows were moved from scored to reported before this run,
  with estimates from simulations outside the kit in hand, so that change was not blind.
- The levels fall short of the paper's curves, which end near 73 to 78 percent for geminates and 88 to 95 percent
  for clusters. With the detection rule of OR-8 and amplitude 0.1 the two-stop proportion at the longest silences is
  bounded near 0.6 for a geminate and 0.7 to 0.8 for a cluster. The cause is not identified: it may be the
  amplitude, sigma or another constant, or a run that differed from the paper's prose.
- The rate estimate sits a steady 7.5 percent under eq 11 in every distribution, which is what an amplitude slightly
  under the paper's would give. Amplitude 0.1 was not adjusted.
- The cluster order was expected to hold: the simulations outside the kit put the three boundaries near 51, 62 and
  70 ms. The production run's low-anchor boundary agrees; its other two do not separate.
- No chunk in any trial had more than two local maxima, so the choice in OR-8 that only the first minimum re-arms a
  chunk did not affect these results.
- The error against Repp's data is not scored; the data are printed only as curves.

## Running it

```bash
./mvnw test -Dtest='ArtphoneCircuitBuildTest,ArtphoneProtocolTest,ArtphoneFigureTest'
./mvnw test -Dtest=ArtphoneReppTest -Dsurefire.excludedGroups=none
```

`ArtphoneCircuitBuildTest` checks one Euler step of the production circuit against the printed right-hand sides
from random states. `ArtphoneProtocolTest` checks the window, the trial series, the detector on synthetic traces and
the boundary. `ArtphoneFigureTest` holds the figure rows above. `ArtphoneReppTest` is tagged slow (about six
seconds) and is outside the default build; it writes `target/artphone-repp.txt` and fails on the missed row.
