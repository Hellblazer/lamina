---
title: "ARTPHONE on the kit"
id: RDR-108
type: Feature
status: closed
closed_date: 2026-12-24
accepted_date: 2026-12-24
priority: high
author: Constantine
reviewed-by: self
created: 2026-12-23
related_issues: []
---

# RDR-108: ARTPHONE on the kit

ARTPHONE is the model of Grossberg, Boardman and Cohen, "Neural dynamics of variable-rate speech categorization",
Journal of Experimental Psychology: Human Perception and Performance 23 (1997) 481-503. It is item 6 of the build
order in `docs/research/corpus/build-order.md`. This RDR builds it as an assembly of existing kit parts and tests it
against the paper's figures.

## Problem Statement

The kit has working memories (KG14, STORE, LIST PARSE) and a chunk field (KG14), but no circuit in which an item and
its chunk resonate through gated feedback, collapse when the gates run down, and change their speed with the rate of
the input. ARTPHONE is the smallest published circuit that does all three, and its paper prints every equation and
almost every constant. The catalog survey assumed it needs two kit changes and that its time unit is the millisecond.
Both assumptions were checked for this RDR and both are wrong (Research Findings 3 and 4).

### Enumerated gaps to close

#### Gap 1: No item-and-chunk resonance with habituative collapse on the kit

No kit circuit runs eqs 1 and 3 to 6 of the paper: an item cell and a chunk cell that excite each other through two
transmitter gates, so that a brief input produces a long response that ends by itself.

#### Gap 2: No gain that follows the input rate

No kit circuit multiplies the rate of a population by a function of a running estimate of the input (eqs 2, 9 and 10).

#### Gap 3: No figure targets for a resonance time course

The repository has no test that checks a resonance against a printed time course. The paper's Figs. 10, 12 and 13
print one (Fig. 10 with its parameters), and Fig. 7 prints the psychometric functions the full model produces.

## Relationship to Prior RDRs

RDR-093 defines the kit. RDR-107 (STORE) is the pattern this RDR follows: an assembly in its own package, no kit
change, a build test of one step against the printed right-hand side, then fidelity tests on the production circuit.
The parts used here carry kit records from earlier RDRs: the rate gate (K5), the drive's saturation weight (K51), the
product term (K56) and sparse weights (K50). This RDR adds no K record.

## Context

### Background

A listener hears one stop or two in a pair of syllables depending on the silence between them. Two unlike stops (a
cluster, /b/ then /g/) are heard as two from about 70 ms of silence; two like stops (a geminate) need about 200 ms.
Repp (1980) showed that both boundaries move with the mean silence of the series a listener hears. ARTPHONE explains
the cluster boundary by reset (the second item's input inhibits the first item before its chunk reaches threshold),
the geminate boundary by collapse (the first response must end before a second one can be heard), and the shift by a
gain that tracks the input rate.

Terms used below. An item is a cell w_j of the working memory. A chunk is a cell u_j that the item excites and that
feeds back to it. A gate, or transmitter, is a value z between 0 and 1 that multiplies a signal and runs down while
the signal is strong. A silent interval is the time between the end of the first input and the start of the second.

### Technical Environment

Java 25, the kit of `com.hellblazer.lamina.cortical` as it stands at commit 7e64aa3. State is FP32, integration is
the kit's explicit Euler step. Source rules are enforced by `CorticalStructureTest`.

## Research Findings

### Investigation

Journal pages 485, 488 to 497 of the paper were viewed on 2026-12-23 (the PDF's pages 5, 8 to 17). The kit classes
named in finding 3 were read at commit 7e64aa3. Three numerical spikes were run in float64 with a fourth-order
Runge-Kutta step of 0.01 time units; the scripts are session scratch and the numbers are in findings 4, 5, 7 and 8.

#### Dependency Source Verification

| Kit part | Read in | What was checked |
| --- | --- | --- |
| `Kernels.shuntRate`, `Shunt` | `kernel/Kernels.java`, `layer/Shunt.java` | rate is -A x + (B - e x) P - (x + C) Q; e is 0 or 1 |
| `RateGate` | `pathway/RateGate.java` | whole rate times bias + slope times a per-member scalar, after the time scale |
| `Habituated`, `GateSet` | `pathway/Habituated.java`, `pathway/GateSet.java` | dZ/dt = eps (1 - Z) - Z (lambda s + mu s^2); s is the source or its threshold-linear signal; the source may be in any buffer |
| `Gated`, `Product`, `Rectified`, `Linear` | `pathway/`, `pathway/TermSet.java` | Gated is coef times source times the gate at the same cell, source from any buffer; Product is coef times two sources |
| `Total`, `WeightedSum` | `pathway/TotalPass.java`, `module/CorticalModule.java` | totals run in declared order, then sums; each writes scratch, so a later total reads an earlier one |
| `OffSurround` | `pathway/OffSurround.java` | coef times (total minus the cell's own terms) |
| `Layer4`, `Layer6` | `layer/` | constructors take the shunt, drives, surround, gates and a rate gate |

### Key Discoveries

1. Verified (page view). The network equations are eqs 1 to 6 and 9 to 10 as the corpus note 1.12.311 transcribes
   them: `dw_j/dt = g(r)[(beta - w_j)(I_j + u_j z_ju) - w_j (alpha + kappa sum_{k != j} I_k)]` (eq 1),
   `g(r) = chi + phi r^eta` (eq 2), `du_j/dt = g(r)[(beta - u_j) w_j^+ z_jw - delta u_j]` with
   `w_j^+ = max(w_j - gamma, 0)` (eq 3), `dz_jw/dt = zeta (1 - z_jw) - h(w_j^+) z_jw` (eq 4),
   `dz_ju/dt = zeta (1 - z_ju) - h(u_j) z_ju` (eq 5), `h(x) = lambda x + mu x^2` (eq 6),
   `dr/dt = w(t)(-nu r + I)` with I the total input (eq 9), and w(t) = 1 while I >= epsilon or within tau of the last
   such time, else 0 (eq 10). page_view: Grossberg, Boardman and Cohen 1997 p. 490 and p. 491
2. Verified (page view). The parameters of Fig. 10 are alpha 0.5, beta 1, gamma 0.1, delta 0.28, zeta 0.1,
   lambda 0.1, mu 2, with the gain fixed at 1.1. Those of Fig. 7 are alpha 0.5, beta 1, gamma 0.097, delta 0.28,
   kappa 100, chi 1, phi 5e-4, eta 6, tau 350, nu 0.005, zeta 0.11, lambda 0.1, mu 2.2, sigma 0.06, theta 0.22. Fig. 12's
   caption prints only theta = 0.2 and Fig. 13's prints no constant. No page prints the input amplitude or epsilon; the pulse drawn
   in Figs. 10, 12 and 13 reaches 0.1 on the activation axis. Every input lasts 30 ms.
   page_view: Grossberg, Boardman and Cohen 1997 p. 488, p. 492, p. 493, p. 494 and p. 495
3. Verified (source). Every term of finding 1 is an existing kit part, so the build needs no kit change. The item
   layer is a shunting `Layer4` with drives `Linear` (the input) and `Gated` (the chunk through z_ju) and an
   `OffSurround` of the inputs. The chunk layer is a shunting `Layer6` whose drive is `Gated` (the rectified item
   signal through z_jw). The two gates are `Habituated` records. The rate estimate is a one-cell additive layer under a
   `RateGate` on the window signal. The gain is a `RateGate` with bias chi and slope phi on a scratch value that holds
   r^6, which three chained `Total`s of `Product` terms compute as r^2, r^4 and r^6. The survey's two kit changes (a
   gain term and a gated rate estimator) are these compositions. page_view: Grossberg, Boardman and Cohen 1997 p. 490
4. Verified (spike). One model time unit is 10 ms. The paper says only that the Runge-Kutta step was 0.1, with no
   unit, while its figures and tau are in milliseconds. With the Fig. 10 parameters, a 30 ms pulse of 0.1 and one unit
   taken as 10 ms, the integration gives the figure. The table has the integration beside the figure as measured from
   a 220 dpi render of the page. With one unit taken as 1 ms nothing matches: w is 0.286 when the input ends and u peaks at 0.367 after
   9 ms, inside the pulse. At 10 ms per unit the paper's step of 0.1 is 1 ms, and nu = 0.005 is a time constant of 2 s, which agrees
   with the estimate's rise over the first seconds of Fig. 16A. The response is sensitive to the pulse's length (one
   extra step of 0.1 ms moves the times by about 2 ms), so pulse edges are whole step counts. An earlier
   reproduction (T2 `dyad/resonance-inv2-artphone-repro-2`, 2026-12-21) also found no match at the millisecond
   reading and had 10 ms with amplitude 0.1 among its reproducing readings.
   page_view: Grossberg, Boardman and Cohen 1997 p. 492 and p. 497

   | Fig. 10 landmark | Integration | Figure |
   | --- | --- | --- |
   | w when the input ends | 0.162 | 0.162 |
   | w dip | 0.138 at 45 ms | 0.137 at 44 ms |
   | w peak | 0.242 at 134 ms | 0.242 at 133 ms |
   | u peak | 0.276 at 150 ms | 0.276 at 147 ms |
   | u rises through 0.2 | 106 ms | 104 ms |
   | u falls through 0.2 | 211 ms | 208 ms |
   | z_jw minimum | 0.767 at 178 ms | 0.766 at 177 ms |
   | z_ju minimum | 0.433 at 191 ms | 0.434 at 189 ms |

5. Verified (spike). At the same unit and the Fig. 10 parameters with kappa 100, the two-input figures come out. In
   Fig. 12 the second pulse to the same item runs from 230 to 260 ms; the integration gives u peaks of 0.276 at
   150 ms and 0.262 at 270 ms with a trough of 0.166 at 233 ms: two responses above theta = 0.2 separated by one below
   it. In Fig. 13 the pulse to item 2 runs from 90 to 120 ms; the first chunk peaks at 0.156 at 90 ms, below 0.2, and
   the second at 0.276 at 240 ms; the figure shows about 0.157 at 90 ms and about 0.277 at 240 ms. With the Fig. 10
   set the response exists only above a gain between 1.055 and 1.06: u peaks at 0.070 at g 1.05 and at 0.255 at g
   1.06. With the set of Fig. 15 (gamma 0.097, theta 0.22, the rest as Fig. 10) u crosses 0.22 at 142 and 232 ms at
   g 1.02, 113 and 203 ms at 1.05, 90 and 180 ms at 1.1, 77 and 166 ms at 1.15, 68 and 155 ms at 1.2, and peaks at
   0.071 at g 1.0. The printed curves of Fig. 15 for mu = 2 read about 20 to 30 ms earlier than these crossings at
   the same gains (the fix-check critics' reads of the page, record `dyad_rdr/108-research-5`). The difference is
   close to the pulse length and is not explained. page_view: Grossberg, Boardman and Cohen 1997 p. 494, p. 495 and p. 496
6. Verified (page view). The Repp simulations run eight series of 100 trials for each of six distributions, after 10
   warm-up trials that alternate the shortest and longest silence. A cluster is a pulse to item 1 and then to item 2;
   a geminate is two pulses to item 1. Cluster silences are 15 to 115 ms in steps of 10 and geminate silences 115 to
   315 ms in steps of 20 (Fig. 3). Activities start each trial at 0 and gates at 1; r starts each series at 0 and
   carries across trials. A response is detected when the chunk's peak plus Gaussian noise of variance sigma^2 exceeds
   theta, and a second response of the same chunk only after a trough plus noise falls below theta. The paper reports
   a gap of about 150 ms between the no-anchor cluster and geminate boundaries and a root mean square error of 14
   percent against Repp's averages, which are printed only as curves (Figs. 7 and 8).
   page_view: Grossberg, Boardman and Cohen 1997 p. 485, p. 488, p. 493, p. 494 and p. 495
7. Documented (arithmetic and one spike run). The amplitude 0.1 agrees with the paper's own fit of the rate estimate,
   `r(s) = 1.9 exp(-s / 256) + 1.25` (eq 11, p. 491). The mean input over an open window divided by nu is
   0.1 x 60 / (60 + s + 350) / 0.005, which is 2.53 at s = 65 ms and 1.92 at s = 215 ms; the fit gives 2.72 and 2.07.
   Through eq 2 the mean-input values are gains of about 1.13 and 1.03, and the fit's values about 1.20 and 1.04. The
   Fig. 7 set responds to a single pulse at gain 1.005 and not at 1.0 (u peaks at 0.253 and 0.071), so the geminate
   series run 0.03 to 0.04 above the gain below which there is no response, and the amplitude of OR-3 can change
   their results.
8. Verified (spike). The detection rule as read in OR-8, with the amplitude 0.1 of OR-3, does not reach the levels of the paper's
   simulated curves. With
   the Fig. 7 parameters and no noise, a geminate at the longest silence (315 ms) has peaks of 0.266 and 0.264 and a
   trough of 0.081 at g 1.03; the product of the three normal probabilities at sigma 0.06 and theta 0.22 is 0.59, and
   0.62 at g 1.1. A cluster at its longest silence (115 ms) has two peaks of 0.281 at g 1.1 and 0.296 at g 1.2, which
   give 0.72 and 0.81. Those products bound the two-stop proportion under OR-8 at those gains and that amplitude. The gate critique reads
   the simulated curves of Fig. 8 as ending near 73 to 78 percent for geminates and 88 to 95 percent for clusters.
   The cause of the shortfall is not identified: it may be the amplitude, sigma or another constant, or a run that
   differed from the prose. One consequence follows. The geminate curves are nearly flat where they cross 50 percent,
   so the geminate boundary is late and moves with the noise draw. Simulations outside the kit by the three
   fix-check critics (record `dyad_rdr/108-research-5`) put the expected no-anchor geminate boundary near 242 ms and
   its distance from the cluster boundary near 181 ms; over redraws of the noise each falls inside the band first
   declared for it (190 to 240 ms, 120 to 180 ms) a little over half the time. The same simulations put the cluster
   boundaries near 51, 62 and 70 ms.
   page_view: Grossberg, Boardman and Cohen 1997 p. 488 and p. 489

### Critical Assumptions

- [waived: an open reading (OR-4); `ArtphoneFigureTest` reproduces the direction of both figures under it] The Fig. 12 and Fig. 13 runs used the Fig. 10 parameters and kappa = 100. The captions do not say. Finding 5
  supports it; it stays an open reading (OR-4).
- [x] The explicit Euler step at dt = 0.005 units reproduces the Runge-Kutta reference. Checked in Phase 2 by a
  reference integrator in the test and by halving the step.
- [waived: an open reading (OR-8); the levels and the missed cluster-order row are on `docs/artphone/README.md` and bead lamina-k52] The detection rule as read in OR-8 is one the paper's prose allows. It follows p. 494: noise is
  added to the peak, and to the trough, and the sum is compared with theta. Finding 8 shows that with amplitude 0.1 it
  does not reach the levels of Fig. 7, and the cause is not identified. Phase 3 scores the rate estimate and the
  cluster boundaries and reports the levels and the geminate boundaries; a miss is reported, not tuned away.

## Proposed Solution

### Approach

Add `com.hellblazer.lamina.cortical.artphone` as an assembly: role kernels given sets of terms, in one module, stepped
through `AreaPair` as STORE is. No kernel, term or layer changes. The work goes in three phases, each with targets
declared here: the wiring against the printed right-hand side, the three deterministic figures at fixed gain, then
the rate estimator and the psychometric functions. The orienting subsystem (eqs 12 to 14, Fig. 18) is an alternative
reset the paper adds afterwards and is not built.

### Technical Design

State, one slab, batch innermost: w (n cells), u (n), z_jw (n), z_ju (n), r (1). The input buffer holds the n item
inputs and one window channel that carries w(t) of eq 10.

| Printed term | Kit part |
| --- | --- |
| eq 1 bracket | `Layer4`, `Shunt(alpha, beta, 0, 1)`; drives `Linear(1, input)` and `Gated(1, u, z_ju)`; `OffSurround(kappa, total input, {Linear(1, input)})` |
| eq 3 bracket | `Layer6`, `Shunt(delta, beta, 0, 1)`; drive `Gated(1, w^+, z_jw)`, where w^+ is a per-cell scratch value written by a `WeightedSum` of `Rectified(1, w, gamma)` with identity weights |
| eqs 4 and 6 | `Habituated(zeta, lambda, mu, z_jw, w, thresholdLinear(gamma))` |
| eqs 5 and 6 | `Habituated(zeta, lambda, mu, z_ju, u, identity)` |
| eq 9 | one-cell `Layer6`, `Shunt(nu, 1, 0, 1, e = 0)`, drive `Linear(1, total input)`, `RateGate(window, 0, 1)` |
| eq 2 | `RateGate(r^6, chi, phi)` on the item and chunk layers; r^6 from three `Total`s of `Product` terms |
| fixed gain (Figs. 10 to 13 and Step 6) | the same `RateGate` with bias g and slope 0 |

`ArtphoneParams` is a record of the printed constants with factories for the Fig. 10, Fig. 15 and Fig. 7 sets. `ArtphoneCircuit`
builds the module and exposes the state. The item layer lists the z_jw gate and the chunk layer the z_ju gate. The
three totals for r^2, r^4 and r^6 are declared in that order, after the input total. A trial reset sets w and u to 0
and both gates to 1 and leaves r as it is; a series reset also sets r to 0. `ArtphoneProtocol` holds what is not an equation of the network: the pulse
schedule, the window of eq 10, the trial series of Fig. 3, and the detection rule. The exponent eta is built for the
printed value 6 only; another value is refused.

#### Open readings

- OR-1. Time unit. One model time unit is 10 ms (finding 4). Chosen by the match to Fig. 10, so Fig. 10's times do
  not test it independently; Figs. 12 and 13 and the rise of Fig. 16A do.
- OR-2. Integration. The paper used fourth-order Runge-Kutta at a step of 0.1. The build uses the kit's explicit
  Euler step at dt = 0.005 units, checked against a Runge-Kutta reference and by halving.
- OR-3. Input amplitude 0.1, read off the pulse drawn in Figs. 10, 12 and 13 and consistent with eq 11 (finding 7).
  Epsilon is any value above 0 and at most the amplitude; with rectangular pulses only the comparison matters.
  Pulse edges and silences are whole numbers of steps.
- OR-4. Figs. 12 and 13 use the Fig. 10 parameters with kappa = 100 and gain 1.1. Pulse onsets are read off the
  figures: 230 ms in Fig. 12 and 90 ms in Fig. 13.
- OR-5. Names. The prose of p. 491 calls z_ju the bottom-up transmitter once; eqs 3 to 5 make z_jw the gate on the
  item's signal and z_ju the gate on the chunk's. The equations are followed. The prose of p. 490 says an item
  excites its chunk above "threshold alpha"; the formula has gamma, and gamma is used.
- OR-6. Trial series. Fig. 3 draws about 9 presentations of each of 11 silences for no anchor, and 30 of the anchor
  value with 10 of each of the other seven for the anchored series, which use the 8 shortest (low anchor) or the 8
  longest (high anchor) silences. Trials are drawn at random with those weights.
  Warm-up trials alternate the shortest and longest silence of the series being run.
- OR-7. Trial length. The paper stops a trial when the response has fallen below threshold and sets r to the value it
  would have at the window's close. The build runs each trial to the window's close, which the paper states is the
  same thing.
- OR-8. Detection. Each local maximum of a chunk's activity is one decision: the maximum plus a Gaussian draw of
  standard deviation sigma is compared with theta. After a detected maximum of a chunk, its next local minimum is a
  decision too, and a later maximum of that chunk can be detected only if the minimum plus its draw was below theta.
  A trial is a two-stop trial when two responses are detected. Noise comes from `java.util.Random` with fixed seeds.
  Under this reading the two-stop proportion is bounded as finding 8 gives (about 0.6 for a geminate and 0.7 to 0.8
  for a cluster at the longest silences), below the paper's curves. That holds at amplitude 0.1. Why the paper's levels are
  higher is not identified, and no other reading is tried here.
- OR-9. Boundary. The boundary of a curve is the silence at which the two-stop proportion, linearly interpolated
  between tested silences, first reaches 50 percent. A curve that never reaches 50 percent has no boundary.

### Existing Infrastructure Audit

`cortical.store.StoreCircuit` is the model for the assembly and its stepping. `cortical.kg14` shows habituative gates
and gated terms in use. `CorticalStructureTest` will scan the new package. `JunctionStructureTest.CIRCUITS` listed
neither `store` nor `artphone` when this was written; this RDR left that list as it was, and a later commit (0d6e928)
added both.

### Decision Rationale

Composition was chosen over two new kit terms because the parts exist and a kit change costs a K record, a
bit-identity check of every circuit and a benchmark. The price is a wiring that is less direct to read: r^6 is three
totals and the rectified item signal is a sum with identity weights. Both are exact, not approximations.

## Alternatives Considered

### Alternative 1: Kit changes for the gain and the estimator

Add a power signal and a window-gated estimator as kit terms, as the survey proposed.

Pros: the description of the circuit reads like the paper.

Cons: two K records, bit-identity runs and benchmarks for terms one circuit uses.

Rejected because finding 3 shows the existing parts compose into both.

### Alternative 2: A plain solver class outside the kit

Integrate the nine equations in a small class with Runge-Kutta, as the spike does.

Pros: the paper's own integrator; less wiring.

Cons: it shows nothing about the kit, and the project's direction is one kit for every circuit.

Rejected for that reason. The reference integrator lives in the test only.

### Briefly Rejected

Building the orienting subsystem of eqs 12 to 14: the paper's Repp simulations do not use it. Digitizing Repp's data
from Fig. 7 to score the 14 percent error: the data are printed only as curves.

## Trade-offs

### Consequences

The repository gains a resonance circuit with printed time courses to test against, and a first circuit whose speed
depends on its input history. The time unit becomes a recorded reading that the survey had wrong.

### Risks and Mitigations

The psychometric functions depend on a detection rule the paper gives in prose. A miss in Phase 3 is possible and
would be reported with the measured curves; Phases 1 and 2 stand without it. The largest rate is about
g (alpha + kappa x 0.1), near 16 per unit, so dt = 0.005 keeps rate times dt under 0.1. The build's test runs
have `RateCheck` on (`pom.xml` sets `lamina.cortical.rateCheck`), so each test below runs under that guard.

### Failure Modes

A wrong gate assignment (OR-5) would still pass a test of one layer alone, so the build test checks all five state
kinds in one step from random states. A dead circuit would pass a test that only counts responses as absent, so every
target below that expects no response is paired with one that expects a response.

## Implementation Plan

### Prerequisites

None. No kit change, no new dependency.

### Minimum Viable Validation

The single-phone run of Fig. 10 on the production circuit: one item, gain 1.1, one 30 ms pulse of 0.1.

### Phase 1: Code Implementation

#### Step 1: Parameters, circuit and protocol

`ArtphoneParams`, `ArtphoneCircuit`, `ArtphoneProtocol` in `cortical.artphone`, every literal tagged with its
equation, figure or open reading.

#### Step 2: Build test

`ArtphoneCircuitBuildTest`: one Euler step of the production circuit equals the printed right-hand sides of eqs 1, 3,
4, 5 and 9, computed in the test in float, from 200 random states with two items, at the Fig. 7 parameters, with
inputs on, off and mixed and the window open and closed. Activities and gates are drawn in [0, 1] and r in
[1.5, 3.5], so the gain runs from about 1.01 to 1.9. An input that is on is 0.1. The step is dt = 0.04: at 0.05 the largest of these states would pass the limit of
`RateCheck` (dt times the item layer's rate bound reaches 2.07 against a limit of 2; at 0.04 it is 1.66). The new state x' is compared with
x + dt f: the difference is at most 1e-6 of |x| + dt times the sum of the absolute terms of f. Batch members with
different inputs equal single runs exactly. The test must fail when the two gates are swapped, when the surround
includes the cell's own input, when the gain is left out of either layer, and when r^4 or r^2 stands in for r^6;
each is checked once by hand and recorded on the bead.

#### Step 2b: Protocol window test

`ArtphoneProtocolTest`: for a schedule of two pulses 500 ms apart with tau = 350 ms, the window channel is 1 while a
pulse is on and for 350 ms after it ends, 0 from then until the next pulse starts, and 1 again from there. No Repp
trial closes the window between its two pulses (the longest silence is 315 ms), so this is the only test of eq 10 in the protocol.

### Phase 2: Deterministic figures at fixed gain

`ArtphoneFigureTest`, on the production circuit at dt = 0.005 units. The spike's numbers are known (findings 4 and
5), so the rows against the figures are confirmations of the production circuit and not blind tests.

#### Step 3: Reference and step

The test holds a float64 Runge-Kutta integrator of the printed equations. For the Fig. 10 run, each landmark of
finding 4 from the production circuit is within 0.005 in value and 2 ms in time of the reference, and within the same
bounds of the production run at dt = 0.0025.

#### Step 4: Fig. 10

Each row of the table in finding 4 from the production circuit is within 0.008 in value and 5 ms in time of the
figure column. The value when the input ends is scored at 30 ms and has no time of its own.

#### Step 5: Fig. 12 and Fig. 13

Fig. 12, second pulse from 230 to 260 ms (OR-4): the chunk has exactly two local maxima above 0.2 and the minimum
between them is below 0.2. Fig. 13, pulse to item 2 from 90 to 120 ms: the first chunk's maximum is below 0.2 and
within 0.008 of 0.157; the second chunk's is within 0.008 of 0.277 and 5 ms of 240 ms.

#### Step 6: Gain

With the set of Fig. 15 (gamma 0.097, theta 0.22, the rest as Fig. 10) and the single phone at g = 1.05, 1.1, 1.15
and 1.2, the time u first exceeds 0.22 and the time it falls back both decrease as g rises. At g = 1.0 u stays below
0.22. The curves of Fig. 15 themselves are not a target.

### Phase 3: Rate estimator and psychometric functions

`ArtphoneReppTest`, Fig. 7 parameters, six distributions, eight series of 100 scored trials each after 10 warm-up
trials, fixed seeds. The targets were declared before any such run existed. Simulations outside the kit now exist
(finding 8): they meet Step 7 and the cluster targets of Step 8, so those rows are confirmations of the production
circuit and not blind tests. The geminate boundaries and the gap were moved from scored to reported on 2026-12-23
with those simulations in hand, so that change is not blind either.

#### Step 7: Rate estimate against eq 11

For each of the six distributions, the time average of r over the open-window time of the scored trials is within 15
percent of `1.9 exp(-s / 256) + 1.25`, with s the mean silence of the trials run.

#### Step 8: Boundaries

The boundary is that of OR-9 on the proportions pooled over the eight series.

Scored: the cluster boundaries are ordered low anchor, no anchor, high anchor; the no-anchor cluster boundary is
between 30 and 80 ms (the paper's is about 70 ms); each of the six curves has a proportion at its longest silence
above its proportion at its shortest. A cluster curve with no boundary (OR-9) makes each target that needs it a
recorded miss.

Reported and not scored: the three geminate boundaries and their order, the no-anchor geminate boundary minus the
no-anchor cluster boundary, and the levels of the six curves. Finding 8 gives the reason and the values expected:
a no-anchor geminate boundary near 242 ms and a difference near 181 ms, against about 200 ms and about 150 ms in the
paper. A geminate curve with no boundary is reported as such. The error against Repp's data is not scored.

A miss in Step 7 or 8 is recorded on the docs page with the measured values. No constant is changed to remove it.

### Phase 4: Documentation

#### Step 9: Docs page and README row

`docs/artphone/README.md` with the equations, the kit mapping, the open readings and the measured results; a row in
the README package table; an entry in `docs/README.md`; a line in the site nav.

### Day 2 Operations

None. The tests run in the default build. If Phase 3 takes more than a few seconds it is tagged slow, and the run
that protects it is `./mvnw test -Dtest=ArtphoneReppTest -Dsurefire.excludedGroups=none` through `lab-remote`, made
before the docs page is written and at any later change to `cortical.artphone`.

### New Dependencies

None.

## Test Plan

- Scenario: one step from random states. Verify: equal to the printed right-hand sides (Step 2).
- Scenario: single phone at gain 1.1. Verify: Fig. 10 landmarks, reference agreement, step halving (Steps 3, 4).
- Scenario: two pulses to one item. Verify: two responses above threshold with a gap below it (Step 5).
- Scenario: pulses to two items. Verify: first chunk never reaches threshold, second does (Step 5).
- Scenario: gain sweep at the Fig. 15 set. Verify: onset and offset fall as gain rises; no response at gain 1 (Step 6).
- Scenario: two pulses 500 ms apart. Verify: the window closes 350 ms after the first and reopens (Step 2b).
- Scenario: six Repp series. Verify: rate estimate against eq 11; cluster boundary order and position; geminate boundaries, gap and levels reported (Steps 7, 8).

## Validation

### Testing Strategy

Each test drives the production circuit and names the equation or figure it checks. The existing circuits are
untouched, so the default build's cARTWORD and KG14 tests are the check that nothing else moved; one full default
build through `lab-remote` is run before the push.

### Performance Expectations

Nine state values for two items. A trial is at most about 15,000 steps and the Repp runs about 5,300 trials, which
the batch dimension can share. No benchmark is needed: no kit step changes.

## Finalization Gate

### Contradiction Check

The findings, the design table and the plan name the same parts and the same readings. The time unit is 10 ms in
every place it appears.

### Assumption Verification

The first two critical assumptions are each tied to a step that tests them (Steps 5 and 3). The third rests on p. 494 as finding 6 reads it. No step tests it, and finding 8 records where it falls short.

#### API Verification

| Call | Checked in |
| --- | --- |
| `Shunt(decay, ceiling, floor, timeScale[, e])` | `layer/Shunt.java` |
| `RateGate(total, bias, slope)` | `pathway/RateGate.java` |
| `Habituated(eps, lambda, mu, gate, source, signal)` | `pathway/Habituated.java` |
| `Gated(coef, source, gate)`, `Product(coef, source, factor)` | `pathway/TermSet.java` |
| `Total(terms, cells, out)`, `WeightedSum(term, rows, out)` | `pathway/Total.java`, `pathway/WeightedSum.java` |

### Scope Verification

In scope: eqs 1 to 6, 9 and 10, Figs. 10, 12, 13 and 7, and the parameter set of Fig. 15. Out of scope: the orienting
subsystem, Figs. 11, 14 and 18 and the curves of Fig. 15 as targets, the levels of the Fig. 7 curves, the geminate boundaries and the gap as targets, the error against Repp's data, list chunks longer than one item.

### Cross-Cutting Concerns

Source rules: every literal carries a tag the structure test accepts. Determinism: fixed seeds. Batch members are
separate networks. No allocation in the step. Documentation is Step 9.

### Proportionality

Three small classes and four test classes for one published circuit, with no kit change. The stochastic phase is the
largest part and is the paper's main result.

## References

- Grossberg, S., Boardman, I., and Cohen, M. (1997). Neural dynamics of variable-rate speech categorization. Journal
  of Experimental Psychology: Human Perception and Performance, 23(2), 481-503. Catalog 1.12.311.
- Repp (1980), the experiment the paper simulates, as the paper cites it. Not in the catalog.
- `docs/research/corpus/build-order.md`, item 6.

## Revision History

- 2026-12-23: Draft.
- 2026-12-23: Gate round 1 — BLOCKED (3 Critical, 2 Significant, 3 ship-blocker(s)); blob `ea8a2b8c7d65`; critique `dyad_rdr/108-gate-critique-2026-12-23-r1`.
- 2026-12-23: After the first fix check (`dyad_rdr/108-fix-check-40024f9b16a7`, passed): geminate boundaries, their order and the gap moved from scored to reported, with outside-kit estimates of them in hand; Step 2's step set to 0.04.
- 2026-12-24: Gate round 2 — PASSED (0 Critical, 1 Significant, 0 ship-blocker(s)); blob `11d4aeaede34`; critique `dyad_rdr/108-gate-critique-2026-12-24-r2`.
- 2026-12-24: Implemented in four phases (`cortical.artphone`, its figure and Repp-series tests, `docs/artphone/README.md`). Scored rows: rate estimate, no-anchor cluster boundary and curve direction met; the cluster-order row missed by a tie at 65 ms and is carried as lamina-k52. The docs page gained the printed equations and the per-silence curves after the close critique.
