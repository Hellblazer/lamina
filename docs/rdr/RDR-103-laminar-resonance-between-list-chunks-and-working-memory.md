---
title: "Laminar resonance between list chunks and working memory"
id: RDR-103
type: Architecture
status: closed
closed_date: 2026-12-21
priority: high
author: lamina
reviewed-by: self
created: 2026-12-12
accepted_date: 2026-12-13
related_issues: [lamina-uii]
---

# RDR-103: Laminar resonance between list chunks and working memory

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template.

## Problem Statement

RDR-102 built a circuit that learns lists and replays each one from its chunk. A list chunk is a cell that stands for one whole list. Working
memory is the pair of item layers that hold the items of a list while it is presented: layer 4 (called X in LIST PARSE) and layer 6 (called Y),
which excite each other. The circuit has three parts. KG14's chunk field (Kazerounian and Grossberg 2014, [KG14](https://doi.org/10.3389/fpsyg.2014.01053))
commits one or more chunks to each list. An outstar row M (the learned weights from one chunk to every item) is stored for each committed chunk.
At recall the chunk is cued, and its activity reads the row back into layer 6 through the term of eq 3 of LIST PARSE (Grossberg and Pearson 2008,
[G08](https://doi.org/10.1037/a0012618); equation numbers are those of its TR-08-002 manuscript, as in RDR-102). The motor side then performs what
layer 6 holds. RDR-102 met its bar (the pass criterion it declared before any scored run): 300 of 300 lists replayed exactly, with both controls silent
([RDR-102](RDR-102-list-store-and-recall.md), Key Discoveries 2 and 3).

That circuit is a one-way read-out. Resonance, in Grossberg's sense, is a state in which a bottom-up pattern and a top-down expectation agree and
reinforce each other, so that the match is held and can be learned ([resonance note](../research/laminar/resonance.md)). The RDR-102 circuit has
no such state. It also has no way to end a resonance, and none to hand control from an early chunk to a longer one that later input supports. This
RDR designs the three missing parts on the RDR-102 circuit and declares, before any run, the tests that would show each part wrong. Criterion (c) was revised on 2026-12-13, after one probe-grid run had been launched and stopped unread; the revision sits beside the declared forms in "Pre-declared criteria".

### Enumerated gaps to close

#### Gap 1: list chunks and working memory do not resonate

The chunk reads its row into layer 6, and nothing flows back. In recall, KG14's field gets no input from layer 4 or layer 6: the code says so
([`ListRecall.java` lines 19 to 27](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java#L19-L27)),
and the test `ListStoreTest.theFieldDoesNotDependOnLayer6`
([lines 159 to 183](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/test/java/com/hellblazer/lamina/cortical/listparse/ListStoreTest.java#L159-L183))
fails if layer 6 reaches the field by the routes it traces. So the chunk's activity cannot depend on whether working memory holds its list. A chunk
cued with working memory full of another list reads back exactly as it would with its own list there. The loop that resonance needs, chunk to layer 6
to layer 4 to chunk, is open.

Close note, 2026-12-21: checked at close outside any verdict, by swapping the cued chunk's read-back row for another chunk's on seeds 11 and 12, the closed loop makes the cued chunk depend on the row: with the loop open 0 of 35 cues change, with it closed 35 of 35 change, by at most .035 without the gates and 2.40 with them. The loop gives the chunk's own row no lift (.956 open and closed without gates; .229 and .232 with them), so the dependence is closed and a reinforcing match is not shown (docs/list-resonance/README.md, Gap 1 section).

#### Gap 2: no top-down at learning time obeys the matching rule

The ART matching rule (Adaptive Resonance Theory) says what a top-down expectation may do to a cell: it may prime the cell, and it may amplify a
cell that bottom-up input has already activated, but it may not fire a cell alone
([art-matching.md](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/research/cortical-stack/art-matching.md#L19-L38),
section 1). A top-down term that obeys the rule is called modulatory. G08's eq 3 term is not modulatory: it adds `Σ_j f1(C_j) M_ji` to layer 6's
excitatory drive, so it can raise an item the list never presented (research record 103-research-1). RDR-102 measured what that does during learning.
With eq 3's term on at full strength while a list is stored, the learned rows differed from the default rows by 2.7 to 3.5 times the largest tap, items
not on the list rose from the floor to about .86, and exact replay fell from 80 of 80 to 0 of 80 (seeds 11 to 18; [RDR-102](RDR-102-list-store-and-recall.md),
Key Discovery 13 and Critical Assumption 9). The store therefore omits the term. No top-down acts during learning, in any form.

#### Gap 3: no mechanism ends a resonance and lets a longer chunk take over

ARTWORD (Grossberg and Myers 2000, [GM00](https://doi.org/10.1037/0033-295X.107.4.735)) shows resonant transfer: a chunk for a short list (GRAY)
wins first, its transmitters deplete, and a chunk for a longer list (GREAT) that later input supports takes the resonance over (GM00 section 6.3, Figs 12
and 13). A transmitter, or habituative gate, is a variable Z that multiplies a signal and is used up by that signal:
`dZ/dt = ε (1 − Z) − Z (λ s + μ s²)`, where s is the signal. It recovers at rate ε when the signal stops. lamina's port of cARTWORD
(Grossberg and Kazerounian 2011, [GK11](https://doi.org/10.1121/1.3589258)) showed no transfer in 36 conditions
([transfer probe](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/cartword/capability/README.md#L580-L592)).
The RDR-102 circuit has no habituative gate on any chunk. Its cued chunk cell is bistable (eq 6's self-excitation holds it near .958 after the cue is
released; RDR-102, Technical Design), so once a chunk wins it stays on.

Inter-area reset and laminar vigilance are not a gap here. [art-matching.md section 5](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/research/cortical-stack/art-matching.md#L119-L125)
lists both as missing from a two-area laminar stack. The only printed transfer, GM00's, ends the first resonance by habituative collapse, and GM00's
equations A1 to A5 contain no orienting term (103-research-7). Reset in the sources acts on chunk cells and is driven by a working-memory mismatch;
no source places a reset between two laminar areas, and neither G08 nor GK11 prints one (103-research-12). KG14's reset, `MatchReset`, already serves the
learner's search. Scope Verification records the exclusion.

## Relationship to Prior RDRs

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-102 | Origin | Built the store and recall this RDR closes into a loop. It deferred learning-time top-down in the modulatory form and the layer 6 to chunk loop to lamina-uii (its Scope Verification). Its bar is criterion (a) here. Its Key Discovery 13 is the baseline for criterion (b). |
| RDR-099 | Precedent | The learner whose commitments are the store's gate. Its Gap 4 records a phantom item written into layer 6 through eq 3's term with working memory carried over (103-research-3). Its declared-criteria form (pairs of must-emerge and must-not, controls before any outcome, ordered outcomes) is the model for this RDR's criteria. |
| RDR-093 | Origin of the kit | Built the kit parts reused here: `Habituated`, `Modulatory`, `Layer23` with gates. Cited through the code, not re-read. |
| RDR-100 | Precedent | Printed equations are the spec; every departure is named. |

Searched `docs/rdr` for resonance, transfer, habituative, top-down and modulatory. RDR-099 and RDR-102 were read in full. No other RDR covers
resonance between list chunks and working memory.

## Context

### Background

The direction for lamina is a working cortical system from one kit that sees and that remembers and recalls sequences, with laminar resonance between
its areas. [Roadmap item 3](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/research/cortical-stack/ROADMAP.md#L57-L73)
is this RDR. Its Ownership paragraph assigns to it the learning-time top-down in the modulatory form and the loop from layer 6 back to the chunk cells.
Its falsifier is no transfer to the longer chunk with the gates in place, or a drop of the recall bar beyond its measured envelope.

The cARTWORD audit of 2026-12-12 found that the printed chunk competition commits on noise before the final item arrives, and the transfer probe found
that nothing in the print undoes the commitment. The rival chunk held itself through bottom-up support from items it had restored by top-down, and
through masking hysteresis: a chunk below zero masks nothing, so the word chunk, pushed negative, could not climb even when its bottom-up input
exceeded the rival's ([transfer probe](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/cartword/capability/README.md#L580-L592)).
The probe scaled only the eq 19 gate, which in GK11 gates the chunk's self-excitation. ARTWORD's transfer rests on a gate on each chunk's top-down output,
which cARTWORD does not have (103-research-8, an inference not yet tested).

### Technical Environment

- Java 25 and Maven through the wrapper. The kit is `com.hellblazer.lamina.cortical`. State is FP32 (32-bit float); time is kept in double and
  converted to step counts.
- `cortical.kg14.Kg14Circuit` is KG14's field on the kit. Its working memory is STORE 2, KG14's item-and-order model: item activity x (eq 2, a `Layer4`), its copy y (eq 3, a `Layer6`), the per-item gate Z_i
  (eq 7, a `Habituated` on the x layer), and the chunk cells c_J (eq 6, a `Layer23`) with self-excitation `R D |J| f(c_J)` and no gate
  ([`Kg14Circuit.java` lines 48 to 55 and 154 to 189](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/kg14/Kg14Circuit.java#L154-L189)).
  The chunk layer is built with an empty gate list (line 185).
- `cortical.listparse.ListStore` and `ListRecall` are RDR-102's store and recall. Recall adds eq 3's term to layer 6 by operator splitting: an update
  applied to the state at each step outside the circuit's own step, `Y_i += dt (1 − Y_i) Σ_j f1(c_j) M_ji`
  ([`ListRecall.java` lines 177 to 184](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/listparse/ListRecall.java#L177-L184)).
  f1 is G08's eq 4, `c³ / (h³ + c³)` with h = 1e-6, so it is close to 1 for any c above about 1e-5.
- `cortical.pathway.Habituated` is the kit's habituative gate record
  ([`Habituated.java`](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/pathway/Habituated.java#L6-L12));
  `GateSet` updates every gate of a layer in its cell loop with the kernel `Kernels.habituativeRate`
  ([`GateSet.java` lines 34 to 43](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/pathway/GateSet.java#L34-L43)).
  `Modulatory` is the kit's term `coef · H(x_i) · source_i` inside a target's excitation, where H is the Heaviside function, 1 for a positive argument and
  0 otherwise ([`Modulatory.java`](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/pathway/Modulatory.java#L4-L12);
  evaluated in [`Layer6.java` line 72](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L72)).
- `cortical.cartword.CartwordCircuit` uses all three for GK11: eq 13's modulatory top-down, eq 18's per-item gate and eq 19's per-chunk self gate
  ([lines 131 to 153](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/cartword/CartwordCircuit.java#L131-L153)).
- A kit record (K-record) is the numbered record of a change to a kernel, a pathway term or a layer role. The project rule requires one for every such
  change, with existing circuits left bit-identical (each float equal, bit for bit) and the step cost measured with JMH (the Java microbenchmark harness)
  against the step before the change.
- Terms of the statistics, as in RDR-102: a draw is one seeded field, one set of lists and one learner run; a block is 10 draws; a look is the stopping
  rule's check at a block's end; the sequential z is that look's critical value, widened so that repeated looks keep the error rate
  (`KitSequential.zAtLooks`); the Wilson interval is a confidence interval for a proportion, taken at the look's z.

## Research Findings

### Investigation

Sources read: ROADMAP item 3; the resonance note, especially "What holds list-chunk competition open"
([lines 96 to 115](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/research/laminar/resonance.md#L96-L115));
the cARTWORD transfer probe; art-matching.md sections 1, 5 and 7; RDR-102 (Key Discovery 13, Critical Assumption 9, the engineered departures and
Scope Verification); `docs/list-store-recall/README.md`, the section on eq 3's term during learning. Code read: `Kg14Circuit`, `Kg14Params`, `ListStore`,
`ListRecall`, `ListStoreTest`, `CartwordCircuit`, `Habituated`, `GateSet`, `Gated`, `TermSet`, `Modulatory`, `Layer6`, `Layer23`, `Kernels`, `MatchReset`
and `SearchLearner`. T3 (the project's indexed paper store) was searched for GM00's appendix, GK11 eqs 13, 18 and 19, KG14 eq 7, G08 eq 3, and the
2013 and 2021 reviews on the matching rule. The research records are T2 `dyad_rdr/103-research-1` onward; this RDR cites them by number.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `Habituated`, `GateSet` | Yes | A layer updates its own gates in its cell loop. The signal must be identity or threshold-linear; a Hill signal is refused. `Layer23` accepts a gate list; KG14's chunk layer passes an empty one. |
| `HillTimesGate` | Yes | `coef_J · hill(c_J) · Z_J` with a per-cell coefficient array; cARTWORD's eq 17 self term uses it. KG14's self term is the ungated `Hill` with the same per-chunk coefficient `R D |J|`. |
| `Gated` in `TermSet` | Yes | Evaluated as `source · Z · coef` with the source from any buffer and the gate from the layer's own state ([`TermSet.java` line 237](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/pathway/TermSet.java#L237)). |
| `Modulatory` | Yes | Only inside a layer's excitation, multiplied by H of the target's own state (`Kernels.heaviside`, strict: H(0) = 0). LIST PARSE's layer 6 in the performance circuit carries no top-down term; RDR-102 adds eq 3's term by splitting. |
| `ListRecall.run` | Yes | Steps `Kg14Circuit` and the performance circuits in one loop; the cue and eq 3's term are split updates. One field run serves every readout because the field is open loop. |
| `MatchReset`, `SearchLearner` | Yes | The orienting node and reset gates act on KG14's field during learning search ([`MatchReset.java` lines 36 to 40](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L36-L40)); not used in recall. |

### Key Discoveries

The evidence label comes first. Verified means a run, a test or a source reading in this repository or in T3 showed it. Documented means a printed
source or a repository record says it and it was not rechecked here. Assumed means nothing settles it yet. Discoveries 1 to 20 were made before any
run. Discoveries 21 to 25 are measurements from five pre-gate spikes (2026-12-12), each on the calibration seeds 11 to 18 and each with a record
directory under `docs/list-resonance/spikes/`. The scored criteria have not been run.

1. Verified (source search, 103-research-6). ARTWORD gates every specific signal by its own transmitter. Its eq A1 gives the item's top-down input as
   `η H(w_i) Σ_j τ_ij u_j⁺ z_ju`, its eq A2 gives the chunk's bottom-up input as `Σ_i τ_ji w_i⁺ z_iw` and its self-excitation as `f(u_j) z_ju`, and
   eqs A4 and A5 give the transmitters, `z_iw` per item and `z_ju` per chunk, with ε .01, λ .10, μ 3.0. The per-chunk transmitter gates the chunk's top-down
   output and its self-excitation. The bottom-up path is gated per item, not per chunk. The top-down term is also multiplied by H(w_i), the
   Heaviside of the item's own activity.
2. Verified (source search, 103-research-5 and 103-research-9). GK11 gates the working-memory-to-chunk path per item (eq 18, Z_i shared by all chunks)
   and each chunk's self-excitation (eq 19, Z_j driven by C_J), with the same law and constants. Its top-down eq 13 has no gate. KG14's eq 7 gate is
   per item, in the path from x_i to every chunk, and its stated role is to prevent perseveration. No Grossberg-school masking field found in T3 has a
   per-chunk gate on the bottom-up path.
3. Verified (source search, 103-research-4). GK11's top-down is `η H(Y_i) f2([C_J − γ_L]⁺) M_ji` with η = 8, and the paper says a list chunk cannot
   activate a working-memory cell without prior bottom-up activation. This is the modulatory form, and the kit already builds it (`Modulatory` in
   `CartwordCircuit`).
4. Verified (source search, 103-research-1). G08's eq 3 adds `Σ_j f1(C_j) M_ji` to layer 6's excitatory drive. It is gated only by M, not by Y_i, so it
   drives cells. 103-research-2 records that G08 omits the term in Figs 6 to 9 only.
5. Verified (source search, 103-research-10). The 2013 ART review ([Grossberg 2013](https://doi.org/10.1016/j.neunet.2012.09.017)) says that a chunk
   reading a learned expectation into working memory turns the modulatory on-centre into a driving one under volitional control from the basal ganglia.
   The 2021 paper ([Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263)) states the rule as a modulatory on-centre off-surround that primes
   without firing cells. So the drive form is the rule's own exception for volitional read-out, and the modulatory form is the rule for everything else.
6. Verified (source search, 103-research-7). ARTWORD's resonance ends by habituative collapse: as transmitters deplete, the signals between levels fall
   below the resonance threshold and the feedback cycle breaks. Its transfer test (section 6.3, Figs 12 and 13) is a pair: 70 ms of silence before the /t/
   gives GREAT, 75 ms gives GRAY. A window of delays allows the transfer and a longer delay closes it.
7. Documented (repository record, the transfer probe). cARTWORD's port showed no transfer in 36 conditions (three readings, four scalings of the eq 19
   constants, three final onsets). The rival held through items it had restored by top-down and through masking hysteresis. The probe's code is not
   in the tree: the record places it in a scratch area, so any rerun is new code (103-research-19).
8. Assumed (103-research-8). The probe found no transfer because it scaled only the self gate, while ARTWORD's transfer rests on the per-chunk gate on
   top-down output. Inferred from the texts, not run; after spike A2 (Key Discovery 25) the read-back gate alone is not expected to end P's resonance.
9. Documented (RDR-102 Key Discovery 13). With eq 3's term on at full f1 during the store, rows differ by 2.7 to 3.5 times the largest tap and replay
   is 0 of 80, on seeds 11 to 18. What the term does at the print's own gate is not settled, and two repository records disagree on the runs that would
   settle it. RDR-099's discovery 7 (lines 254 to 257) says of its reset runs (working memory and chunks zeroed between presentations, loop closed)
   that "peak C and f2 stay constant over 50 presentations, and no takeoff occurs". `docs/masking-field/listparse-selectivity.md` (lines 364 to 367),
   on the P4 field (one of the test fields of LIST PARSE's kit port) with the learning law on and memory reset, says "peak f2 grows from 1.3e-5 to 3.0e-5 over 50 presentations", so that the legacy "reset
   control is constant" does not hold on the kit. The two agree that no takeoff was recorded in 50 reset presentations; they disagree on whether the
   gate is stationary, which decides whether a longer run would take off. Any claim that the term is benign at the print's gate is therefore assumed here
   (103-research-3 cites only discovery 7; the conflict is 103-research-20).
10. Assumed (103-research-13). A loop-gain reading of the printed equations predicts the KD 13 runaway at full f1 and its absence at the print's gate:
    for an item not on the list, the store maps M to `f1 M / (.1 + f1 M)`, which has gain 10 f1 at M = 0. Not measured, and the growing gate in
    `listparse-selectivity.md` (discovery 9) is a reason to doubt the second half. This RDR does not rest on it: the design changes the form of the
    term, not its strength.
11. Verified (source search, 103-research-11). G08's instar and outstar are gated by chunk activity only. Resonance in the later sources is the
    context that stabilizes learning, not a factor in the learning law.
12. Verified (source search, 103-research-12). Reset in the sources: ARTWORD's arousal burst in prose only, KG14's supervised R_j, and a
    predictive-error reset in 2014. None between laminar areas.
13. Verified (source search, this RDR and 103-research-14). The kit expresses a per-chunk gate without a new kernel, term or layer: a `Habituated`
    slot per chunk in KG14's chunk layer (whose gate list is empty at `Kg14Circuit.java` line 185) with the chunk's own activity as its signal,
    `HillTimesGate` for the gated self term, and the split read-back multiplied by the gate. A per-chunk gate on the bottom-up path would also be
    circuit-level (a `Gated` term in place of the `Linear` at line 181), and so would an in-kit top-down sum (an upper `WeightedSum` of
    `Gated(1, cur(c), z_J)`, as cARTWORD's ungated top-down at lines 163 to 164). A per-synapse gate, one per item and chunk pair, is not expressible:
    `Term` is sealed (`Term.java` line 14), so it would be a new term kind and a K-record. Each record the design uses is already used by cARTWORD.
    No K-record is owed, unless Phase 1 finds a case the records do not cover.
14. Documented, narrowed by spike C (KG14 Figs 6 and 7, cited in the T1 theory note of lamina-uii and in the resonance note; 103-research-21; Key Discovery 24).
    In KG14's field a chunk for a shorter list leads and the chunk for the longer list overtakes it once the longer list's evidence is complete, through
    the asymmetric masking coefficients. That takeover needs no gate, but only in the complete-before-capture case: while no chunk has crossed .2 when the
    final item arrives. Once the prefix's chunk has captured (c near .85 to .92), masking alone does not displace it (Key Discovery 24). A transfer test on
    this field must still show the takeover fails without the gates, or it cannot credit the gates; spike C finds that it does fail for a captured prefix.
15. Assumed, and then measured by spike A (Key Discovery 21) and A2 (Key Discovery 25); the text below is the inference as written before the spikes
    (inference from the printed constants, 103-research-22). A chunk cell held at c ≈ .958, as the cued cell is in recall, drives its own gate toward
    `ε / (ε + λ c + μ c²)` ≈ .0035 at a rate of about 2.9 per time unit. The gated read-back and self-excitation would then fall to under 1% of their
    ungated values within about 2 time units. RDR-102's review found the cue had to be held until Y crossed .165, and that a 1-unit cue performs only the
    first two or three items. Whether the read-back loads layer 6 before the gate depletes is the main risk to criterion (a).
16. Documented (`docs/list-store-recall/README.md`, the Draw and Seeds rows, after 0c76797). The 300 lists of RDR-102's bar are 76 distinct ordered lists
    over 38 item sets, because adjacent seeds repeat lists (bead lamina-lja). Criterion (a) here reruns those seeds so that it compares draw for draw with
    run 3, and inherits the caveat.
17. Documented (`docs/masking-field/listparse-selectivity.md`, the closed-loop paragraph after line 355; 103-research-23). On G08's own field, closing the loop with
    uniform W changed the item set of the winner for 15 of 64 P4 lists, and the record's conclusion that "the closed loop gives no order selectivity
    and does not fix superset stealing" stands. Closing a loop does not by itself make a chunk field more selective.
18. Verified (source search, 103-research-16 and 103-research-17). KG14 has no feedback slot: its lower projection and upper sums are empty
    (`Kg14Circuit.java` lines 186 to 187 and 194 to 195), and `AreaPair` and `CorticalModule` bind one shared input array, so an input indexed by
    chunk from another circuit is a change to kit plumbing. RDR-102's cue is such an input and enters by splitting. With the loop closed, one field run
    cannot serve several readouts; at RDR-102's recall length (220,000 steps) that is about 4.1 s per readout at 516 chunks and 9.9 s at 1,236
    (extrapolated from the JMH record `kg14-tree.json`).
19. Assumed (103-research-18). The per-chunk gates' step cost is estimated, not measured: 103-research-18 puts two gate updates and two gated terms per
    chunk at 17% to 39% of the KG14 step. This design has one gate per chunk and one gated term (the self term); the gated read-back is in the split
    code. No record isolates a gate's cost.
20. Verified (source search, 103-research-16). `MatchReset` and `Commitment` write c outside every layer (`MatchReset.java` lines 237, 251, 254, 266
    and 269), so `CorticalStructureTest`'s single-writer check does not see them. A gate that reads c reads whatever they wrote.
21. Verified (spike A, `docs/list-resonance/spikes/a-gate-readback`, commit bca69e0; seeds 11 to 18, 80 lists). With the read-back multiplied by the cued
    chunk's gate z_J during the recall cue, exact replay is 0 of 80; the control (z held at 1) is 80 of 80 and equals `ListRecall.run` in 8 of 8 draws. The
    gate on the self-excitation alone leaves replay at 80 of 80, because f1 is saturated for any c above 1e-5 and the read-back stays whole. z of the cued
    chunk crosses .5 at .70 to .99 time units and .01 at 2.21 to 2.53, which confirms Key Discovery 15's depletion numbers; the consequence is different
    from the one Key Discovery 15 drew: the first item loads (its Y crosses .165 at .64 to .88 units) and the later items do not (Y at V_m for a list of 5
    is .217 .165 .115 .069 .027 gated, against .791 .722 .616 .456 .224 ungated). Critical Assumption 7 is false as first written.
22. Verified (spike B, `docs/list-resonance/spikes/b-modulatory-store`, commit 8011685; seeds 11 to 18, 80 lists). With the read-back multiplied by H(Y_i)
    during the store, in reading b2 (the committed chunk's f1 saturated from step 0, the loop open), exact replay from the learned rows is 80 of 80 (KD 13's
    drive form: 0 of 80) and every tap of an item not on the list is exactly the 1e-12 floor. The floor holds by construction (an unpresented item's Y is
    0 and H(0) = 0), so it is a check of the equations and the code and could not have failed; replay is the test with content. The on-list order gradient is
    kept in all 80 lists, with taps 2 to 3 times the default row's. The rows differ from the default rows by 1.77 to 2.60 times the largest default tap
    (KD 13: 2.73 to 3.50). Held noise from step 0 gives 76 of 80 (the default rows 80 of 80). Reading b1, with the loop closed, is not tested.
23. Verified (spike D, `docs/list-resonance/spikes/d-x-amplitude`, commit a848061; seeds 11 to 18, 80 lists). LIST PARSE's X is about 10 times STORE 2's x (item
    values .066 to .104 against .0058 to .0104). The amplitude-matching rule of this RDR's design gives g_X = .0845, and at that gain the frozen field
    recognizes 5 of 80 lists through the replace feed and 0 of 80 through the loop feed, against 71 of 80 for x by RDR-102's first-crossing rule. The usable
    gains sit at 1/8 to 1/4 of the rule's: first-crossing recognition 72 of 80 (replace) and 47 of 80 (loop) at 1/8, 59 and 21 at 1/4. Read at the settled
    chunk (10 units after the presentation), x gives 61 of 80, the replace feed at most 53 (g = .0211) and the loop feed at most 17 (g = .0211), below half of x.
    At the rule's gain and above the field commits before the last item's onset in 62 to 80 of 80 lists. The replace feed also feeds the field's
    off-surround and per-item gate, and the loop feed tested here did not feed the off-surround; this spike does not isolate which of these makes the difference.
    The design now carries the off-surround in the loop feed (open question 6, decided C), a form this spike did not test.
24. Verified (spike C, `docs/list-resonance/spikes/c-takeover-no-gates`, commit 6d738ef; seeds 11 to 18, 40 pairs, 14 delays, open loop on KG14's own items,
    no gates). No chunk that had crossed .2 at the final item's onset was displaced by L's chunk at any delay (0 of 560 pair-and-delay reads). L's chunk
    leads 10 units later only where nothing had crossed .2 at the onset: 38 of 40 pairs at delays 0 to 1, 27 at 2 to 2.5, 22 at 3, 15 at 3.5 and 4, 0 from 5.
    From delay 6 on the prefix's chunk holds in all 40 pairs; L's chunk sits at c = -2.05 (median) at the onset and -3.23 ten units later, the masking
    hysteresis of the cARTWORD probe. The early winner is capped: with P alone, P's committed chunk leads in 29 of 40 pairs (72.5%) and a superset chunk that
    no list was committed to leads in the other 11. Control C1 of criterion (c) would therefore show no transfer without gates at any delay on the grid.
    Close note, 2026-12-21: corrected in the post-mortem (docs/rdr/post-mortem/103-laminar-resonance-between-list-chunks-and-working-memory.md, correction 1): the delay-6 holds and the C1 prediction are restated there; C1 was measured only on the closed-loop grid.
25. Verified (spike A2, `docs/list-resonance/spikes/a2-gate-load-hold`, commit 66f1b53; seeds 11 to 18, 80 lists). The gated read-back fails because the
    gradient is under-loaded when the gate closes, not because working memory fails to hold it. With the read-back cut to zero (no gate) at the time z
    crosses .01, replay is 18 of 80 (all lists of 2 items); cut at 5 units, 44 of 80 (lists of 2 and 3); cut at 10 units, 80 of 80. The order of Y and X is
    intact at every event in every arm in all 80 lists. A list is performed in full if and only if the smallest Y of its items at V_m is at least .165
    (exact lists .174 to .467, others .027 to .152). After the cut at z = .01, Y of the first item at V_m is .86 of its value at the cut and Y of the last
    1.04, X of the first item is 3.7 times higher, and the lowest Y over the next 9.5 units is .83 of its value at the cut. The loop alone completes the
    loading (every Y_i at least .165 at 3, 18 and 36 units for lists of 2, 3 and 5, seed 11 only), long after V_m at 10.

### Critical Assumptions

A verified assumption (`[x]`) is confirmed by the run, test or source reading named in its line. An assumed one (`[ ]`) is not yet measured; the plan
names the check. Numbered 1 to 12; the rest of the RDR cites them by number.

- [x] 1. The kit's existing records express the per-chunk gate, the gated self term and the gated read-back. **Status**: Verified (Key Discovery 13; 103-research-14).
  **Method**: Source Search.
- [x] 2. With the gate option off, KG14's field and RDR-102's store and recall are bit-identical to the code before the change. With the gates
  present and λ = μ = 0 (each gate held at exactly 1), the trajectory is also bit-identical, because a product with 1f is exact. **Status**: Assumed at acceptance.
  **Method**: Spike (`Kg14BitIdentityTest`, the RDR-102 off-check of 3 draws against `run3/draws.tsv`, Phase 1).
  **Closed 2026-12-20**: verified; `Kg14BitIdentityTest` passed in Phase 1 (lamina-uii.1.3.6) and at fca7791, and the off check equals run 3 at seeds 100 to 102 (docs/list-resonance/offcheck-p4/).
- [x] 3. The printed per-chunk gate sits on the chunk's top-down output and its self-excitation, and the bottom-up path is gated per item. **Status**:
  Verified (Key Discoveries 1 and 2). **Method**: Source Search.
- [refuted: the Phase 3 delay grid ran this check and no delay gave a transfer under G at the printed constants (outcome T4, docs/list-resonance/README.md#results)] 4. KG14's printed gate constants (ε .01, λ .1, μ 3, the values KG14 sets for every habituative gate, which GM00 also uses) give a transfer window
  on this circuit's time scale. **Status**: Assumed at acceptance. The constants are documented; the window is not. **Method**: Spike (Phase 3 delay grid).
- [x] 5. With the modulatory form, the row tap of an item not on the list stays at the floor, because Y_i of an unpresented item stays exactly 0 (eqs 2
  and 3 give it no drive, and H(0) = 0). **Status**: Verified in reading b2 by spike B (Key Discovery 22): every off-list tap is the floor in 80 of 80
  lists. It holds by construction, so the check could not have failed. **Method**: Spike (criterion (b); also 103-research-25).
- [x] 6. With the modulatory form, the on-list taps keep an order gradient that the motor side replays exactly. The form still feeds the presented
  items back on themselves, so it can flatten the primacy gradient (the earlier item stored higher) that encodes order. **Status**: Verified in reading
  b2 by spike B (Key Discovery 22): replay is 80 of 80 and the gradient is kept in every list, with taps 2 to 3 times the default row's. Reading b1 (loop
  closed) is not tested and stays criterion (b)'s second half. **Method**: Spike (criterion (b)).
- [x] 7. In recall, with the cue-phase read-back ungated and the gate on the chunk's self-excitation, the read-back loads layer 6 and the X-Y loop holds the
  list through performance. **Status**: The assumption as first written (the gated read-back loads layer 6 before the gate depletes) is false: spike A gives 0
  of 80 and spike A2 shows the gradient is under-loaded when the gate closes at 2.2 to 2.5 units, not that working memory fails to hold it (Key
  Discoveries 21 and 25). The restated form holds on the calibration seeds (spike A, self-term arm: 80 of 80); criterion (a) tests it on the bar seeds.
  **Method**: Spike (criterion (a)).
  **Closed 2026-12-20**: verified on the bar seeds; criterion (a) arms a1 and a2 replay 300 of 300 lists exactly (docs/list-resonance/a1/, a2/).
- [x] 8. Closing the loop does not make the controls perform: the M = 0 cue and the unlearned chunk (its row at .001) stay silent. With the loop closed,
  a small read-back raises layer 4, which reaches every learned chunk that shares those items. **Status**: Assumed at acceptance. **Method**: Spike (criterion (a)).
  **Closed 2026-12-20**: verified; no M = 0 cue and no unlearned chunk performs in either arm of criterion (a).
- [x] 9. LIST PARSE's layer 4, scaled by one gain g_X, is in the input range in which KG14's calibrated gains select: the frozen field reading X picks
  committed chunks about as often as it does reading its own STORE 2 x (269 of 300 in RDR-102). **Status**: At acceptance, assumed, and false for the amplitude-matching
  rule that the first draft gave: at g_X = .0845 the field recognizes 5 of 80 lists (replace feed) and 0 of 80 (loop feed) against 71 of 80 for x (Key
  Discovery 23). A window exists below it (1/8 to 1/4 of the rule's gain) for the replace feed, and a narrower and lower one for the loop feed without the
  off-surround. The assumption now is that a g_X chosen by the recognition sweep of Phase 3 Step 2, on the loop feed with the off-surround (untested), reaches
  half of x's settled recognition on held-out seeds.
  **Method**: Spike (Phase 3).
  **Closed 2026-12-20**: verified; g_X = .021125 recognizes 56 of 80 settled on seeds 11 to 18 and 19 of 30 on the held-out seeds against x's 22 (docs/list-resonance/calibrate/).
- [refuted at delays 0 to 1: on the calibration grid under C1, L's chunk leads the readout in 6 of 17 pairs at delays 0, .5 and 1, so the shorter chunk does not hold there; from delay 2 it holds; no d_in was chosen, so the control at a chosen delay was not run (docs/list-resonance/probe-grid2/)] 10. With the loop closed and z_J held at 1 (condition C1; Z^X and eq 7's Z stay on), the shorter list's chunk holds against the longer one at the
  probe's chosen delay, so that a takeover under G can be credited to z_J. **Status**: Verified in the open-loop form by spike C (Key Discovery 24): no captured prefix
  chunk is displaced at any of 14 delays, and the longer chunk wins only while nothing has crossed .2 at the final onset (delays up to about 4 on KG14's
  own clock). The assumption holds for the complete-before-capture case only, and the loop-closed form is control C1 of criterion (c).
  **Method**: Spike (control C1 of criterion (c)).
- [x] 11. In recall, the read-back may drive layer 6 rather than modulate it: the matching rule allows driving read-out under volitional control.
  **Status**: Verified as a statement of the sources (Key Discovery 5). Its mapping onto the cue phase is this design's reading (departure 3).
  **Method**: Source Search.
- [waived: not tested; the reading from X was used throughout and the Y alternative stays recorded] 12. Reading the chunk's bottom-up input from LIST PARSE's layer 4 X, as G08's eq 5 reads it, rather than from layer 6 Y, is the right side of
  the loop. G08 prints X and offers Y as an option (`ListParseKitCircuit`, `inputFromLayer6`). **Status**: Assumed. **Method**: Docs Only; the
  alternative is recorded.

## Proposed Solution

### Approach

Three changes to the RDR-102 circuit, each off by default.

1. Per-chunk habituative gates. Each KG14 chunk J gets a transmitter z_J in the GM00 eq A5 form, used up by the chunk's own activity. It multiplies the
   chunk's self-excitation (as GM00 eq A2 and GK11 eq 17 do) and the chunk's top-down read-back (as GM00 eq A1 does), except that the read-back during
   the recall cue is left ungated (an engineered departure from GM00, not a reading of it): spike A shows the gated cue read-back closes within about 2.5 units and replay falls to 0 of 80 (Key Discoveries 21
   and 25). The chunk's bottom-up path keeps a per-item gate in KG14's eq 7 form, as every printed model has it (Key Discoveries 1 and 2).
2. A modulatory top-down at learning time. While a list is stored, the read-back enters layer 6 multiplied by H(Y_i), the GK11 eq 13 and GM00 eq A1
   form, so it can amplify presented items and cannot raise others. In recall, during the cue, the read-back keeps RDR-102's driving form and is ungated, as the
   matching rule's volitional exception (Key Discovery 5) and as spike A requires; this cue-phase bypass is engineered (departure 3), not printed.
3. The closed loop. KG14's chunk cells read LIST PARSE's layer 4 through their learned bottom-up weights and through the feedforward off-surround that
   STORE 2's x gives them in KG14's eq 6, so the chunk that reads its row into layer 6 is excited by the items that row restores and inhibited by the
   items it does not contain. Chunk, layer 6, layer 4 and chunk form one positive loop, which is the resonance. The gates end it.
   Close note, 2026-12-21: in recall the gate on the chunk's self-excitation lowers the cued chunk from .96 to a stationary .23, still above the selection threshold .2; in the probe under G no chunk is above .2 at readout in 16 or 17 of 17 pairs and no handover follows: criterion (c) ended as T4 (README, Results).

The roadmap's wording, gates "on its own bottom-up and top-down pathways", is not followed for the bottom-up side, because no printed model gates the
bottom-up path per chunk (Key Discovery 2; Contradiction Check; open question 1).

### Technical Design

Notation. c_J is KG14 chunk J's activity (eq 6). X_i and Y_i are LIST PARSE's layer 4 and layer 6 (G08 eqs 2 and 3). M_Ji is chunk J's stored row.
W_iJ are KG14's learned bottom-up weights. `[v]⁺` is max(v, 0).

The per-chunk gate. For every chunk J,

    dz_J/dt = ε (1 − z_J) − z_J (λ [c_J]⁺ + μ [c_J]⁺²),   ε = .01, λ = .1, μ = 3,   z_J(0) = 1

the form of GM00 eq A5 and GK11 eq 19, with KG14's printed constants (KG14 sets all its habituative gates to these; `Kg14Params.EPS`, `LAMBDA`,
`MU`, lines 28 to 30). The signal is the rectified chunk activity, as GM00's `u_j⁺`; GK11 eq 19 prints the raw C, and KG14's c goes negative, where
the raw form would make z exceed 1 (departure 2). The rate is unscaled, as KG14's eq 7 is; eq 6's factor 4 does not apply to it. The gate is a
`Habituated` on the chunk layer, with source `cur(c)` and a threshold-linear signal at 0. The chunk layer writes it, and nothing else does.

The gated self term. KG14's eq 6 self-excitation `R D |J| f(c_J)` becomes `R D |J| f(c_J) z_J`, a `HillTimesGate` with the same per-chunk coefficient.
KG14 prints the term ungated, so this is a departure from KG14 (departure 1), taken from GM00 and GK11.

The gated read-back. The term that enters layer 6 from all chunks is

    learning and probe:  Y_i += dt (1 − Y_i) H(Y_i) Σ_J f1(c_J) z_J M_Ji
    recall, cue phase:   Y_i += dt (1 − Y_i)         Σ_J f1(c_J)     M_Ji      (no gate: Decided 2026-12-12, open question 1)

by operator splitting at the step, as RDR-102 adds it. The gate on the cue-phase read-back is left out, for the 15 units of the cue phase, because spike A measured 0 of 80 exact replay with
it; this bypass is engineered, a departure chosen for that measurement and not a reading of GM00 or GK11 (departure 3), and A2 measured why: z closes at 2.2 to 2.5 units, and lists of 4 and 5 items need 5 to 10 units of full read-back to load (Key Discoveries 21 and 25).
The chunk's self-excitation is gated in recall as in every other run (spike A: 80 of 80 with the self-term gate alone). Criteria (a) and (c) therefore use
different read-back forms, which this RDR states and which spike A and A2 explain: (a) scores the volitional read-out of the recall cue, and (c) scores the
resonance of a presented list, where the read-back is modulatory and gated. The signal stays G08's f1 (eq 4); GK11's thresholded `f2([C − γ_L]⁺)` is Alternative 3 and open
question 3. The coefficient stays G08's 1; GK11's η = 8 is not taken. The cue phase is the interval in which the cue is held (RDR-102's declared 15 units);
after it the H(Y_i) form with the gate applies in recall too. H(Y_i) reads the live layer 6 state of the step.

The closed loop. Each step, before KG14's own step, chunk J receives

    c_J += (dt / 4) [ (1 − c_J) R B g_X Σ_{i∈J} [X_i]⁺ Z^X_i W_iJ  −  (c_J + F) E L g_X Σ_{k∉J} [X_k]⁺ Z^X_k ]
    dZ^X_i/dt = ε (1 − Z^X_i) − Z^X_i (λ g_X [X_i]⁺ + μ (g_X [X_i]⁺)²)

by operator splitting, the same placement as RDR-102's cue: the first term inside eq 6's excitatory factor `(1 − c)` and divided by eq 6's time scale 4, the
second inside eq 6's inhibitory factor `(c + F)`. R B is eq 6's bottom-up coefficient; E, F and L are `Kg14Params.CHOSEN` (E 1, F 10, L 17.7828). The
second term is the feedforward off-surround of eq 6. Eq 6 prints it as `L Σ_{k≠i} x_k Z_k W_kj` and glosses it as the term "which arrives from all working memory cells". Its i is the index of the bottom-up
sum, used outside that sum, so the print does not say which item is left out or whether the weight W applies to an item outside J. Two readings are admitted: all
cells, weighted by W_kJ, and RDR-094's reading as inhibition from the items outside a chunk's set (its probe's `out1`), the total minus the inside of J, with unit weights: `−E (c + F) L Σ_{k∉J} x_k Z_k`, which
`Kg14Circuit` builds as a `WeightedSum` of the gated signal `x Z` over every item outside J and enters through the chunk layer's inhibition terms
(`Linear(e·l, otherScratch(sFf))`). That reading is copied here (103-research-31); it is one of the two readings the print admits, not the print. Putting this term in
the feed was decided 2026-12-12 (open question 6); it is untested: spike D tested the loop feed without it (Key Discovery 23). The splitting form of the
off-surround (Euler, dt / 4, the factor `(c + F)` read from the step's state) is inferred, not read. KG14's masking term `E (c + F) H m_J` stays in
KG14's own step. Z^X is a per-item gate in KG14's eq 7 form on the new path, used up by the signal the path carries, g_X [X_i]⁺, the amplitude KG14's own eq 7
gate sees as x_i (X is about 10 times STORE 2's x, Key Discovery 23, so a gate on the raw X would deplete about 4 times deeper and settle much faster than
eq 7's; spike D gated the scaled signal). `// eq 7 p. 010, signal g_X X` is its provenance comment. One Z^X per item serves the bottom-up sum and the
off-surround, as eq 7's Z_i serves both sums. g_X is one gain that maps
LIST PARSE's layer 4 onto the range in which KG14's gains were calibrated (Critical Assumption 9). It is not set by matching amplitudes: spike D found that
rule (mean `Σ_i x_i` over mean `Σ_i X_i`, .0845) recognizes 5 of 80 lists, and the usable gains sit at 1/8 to 1/4 of it (Key Discovery 23). It is set once,
before any scored run, by a recognition sweep declared here: on seeds 11 to 18, over g = .0845 × {1/64, 1/32, 1/16, 1/8, 1/4, 1/2, 1, 2, 4, 8}, with the
loop feed above (bottom-up sum and feedforward off-surround), the field's recognition is scored at the settled chunk (the largest chunk above .2, 10 time units after the presentation ends,
as RDR-102's recognition measure on the same draws; correction note, 2026-12-24 (lamina-tj7.7): the attribution to RDR-102 is not supported, the ledger's second reading grades it E (`docs/ledger/README.md`), and the measure is the one defined in this sentence) and g_X is the gain with the most lists recognized; ties go to the smaller gain. The chosen gain is
then checked on held-out seeds (the bar seeds 100 and on, 3 draws, recognition only, no replay scored, so no outcome of (a) or (c) is seen) and must
recognize at least half of the lists that STORE 2's x recognizes on the same draws, read the same way (61 of 80 on seeds 11 to 18); the half is a declared
choice, not a derived threshold. If it does not, Phase 3
stops and this RDR is revised before any scored run. g_X is a calibrated constant, marked so in the code with this rule. The clock is one: a unit of
time is a unit of both circuits. LIST PARSE presents an item every 5 units and KG14's own field every 1.5 units (spike C and D ran on the second);
the loop, the store, the recall and the probe all use LIST PARSE's item timing, so KG14's chunk dynamics (eq 6's time scale 4) run on LIST PARSE's clock,
and the probe's delay d is the silence added after the last prefix item's interval. Spike C's delays are therefore not carried over by value: its
takeover window (delays up to about 4 after a 1.5-unit item) is re-measured in Phase 3 Step 3 on this clock. The loop runs in the store presentation, in
recall and in the transfer probe. KG14's own item layers receive no input in any of them, so its
own bottom-up and feedforward sums are zero and the loop's two terms replace them; the field's learning (RDR-099's learner) is unchanged and runs open loop.

Where each piece lives. The gate and the gated self term are an option of `Kg14Circuit`, a record `Kg14Gates` (gates on, or off as now), passed to a
new constructor; every existing constructor builds the field as now. With the option on, the upper slab is `[c][z]`. The loop, the gated read-back and
the H form live in one new class in `cortical.listparse`, `ResonantList`, which steps `Kg14Circuit`, LIST PARSE's storage layers and the motor side
together, as `ListRecall.run` does. It offers three runs: `store` (the presentation that sets a row, for criterion (b)), `recall` (the cued replay,
criterion (a)) and `probe` (a presentation with a delayed final item, criterion (c)). `ListStore` gains a method that takes its row from
`ResonantList.store`; `learn` and `learnTopDown` are unchanged. With the loop closed one field run cannot serve several readouts, so `recall` runs the
field once per readout (M, M = 0, held noise), at the cost in Key Discovery 18.

The loop's chunk input enters by splitting, as RDR-102's cue does, because the kit has no slot for an input indexed by chunk from another circuit, and
adding one is a change to `AreaPair` and `CorticalModule` plumbing with a K-record (Key Discovery 18). Keeping LIST PARSE and KG14 as two circuits joined
by split updates is RDR-102's structure (its departures 4 and 5); this RDR adds two split updates to it and no kit plumbing. Alternative 6 records the
in-kit loop on KG14's own layer 6.

Learning with the modulatory top-down (store). For each list of a draw, in the draw's list order, the list is presented from rest to LIST PARSE with the
loop closed and the gates on; the rows learned so far in the draw are in place; the committed chunk's row is set to the time mean of Y over the window
(RDR-102 departures 1 and 2; this is eq 8's limit as a2 goes to 0, not its endpoint at the printed a2 = 1, see the erratum of RDR-102), and the presentation is repeated with the new row until no tap changes by more than 1e-6, at most 60 times, as
`learnTopDown` does. The outstar's gate stays the commitment. This is reading b1. Reading b2 is the comparison with Key Discovery 13: the feed is only
the committed chunk's f1, cued and saturated from step 0, exactly as `learnTopDown` with `cuedF1`, with H(Y_i) added and the loop open. b2 changes one
thing from KD 13, the H factor.

### Pre-declared criteria

Declared before any run, except for the revision of criterion (c) of 2026-12-13 below, which was made after one run had been launched and stopped unread, and the three reported-only controls below, declared on 2026-12-13 after a second grid (tag lamina-tud-2) was launched and before its output was read. A
criterion that changes after data are in is reported under both the old and the new form, and the change needs a revision of this RDR. Each criterion states
what must be present and what must be absent. The passages of criterion (c) that state its scoring (the readout, the delays, the present and absent
counts, the outcomes) are the declared form: the strict form decides, see the revision below. The screen, (c-ii) and (c-iii) use the tie-counting winner
under both readings.

Seeds. Calibration uses seeds 11 to 18 (RDR-102's sweep seeds) and nothing else. Criterion (a) uses RDR-102's bar seeds 100, 101 and on, so that it
compares draw for draw with run 3 (Key Discovery 16 gives the caveat). Criterion (c) uses seeds 200, 201 and on, with the list stream seeded by the
hashed form that lamina-lja adopts, so that adjacent seeds do not repeat lists. Criterion (b)'s comparison with KD 13 uses seeds 11 to 18 because KD 13
did; it calibrates nothing, and it runs before the calibration of Phase 3.

Criterion (a), recall does not regress. The protocol is RDR-102's table "Fixed for the study", unchanged, on two arms. Arm a1: gates on (the self-excitation
gated, the cue-phase read-back ungated, as the Technical Design fixes it) and loop closed, rows from RDR-102's default store. Arm a2: the same, rows from
the b1 store. Arm a2 is the RDR's recall claim; a1 separates the recall-side change from the learning-side change. Spike A's gated cue read-back (0 of
80) is not an arm; its record is the reason the cue read-back is ungated.

- Present: every list exact. The stopping rule is RDR-102's (blocks of 10 draws, at most 10, Wilson at the look's z, MET at a lower bound of at least
  .95). The arm holds when the rule stops MET at block 3 with 300 of 300 exact. Any miss among the first 300 is the falsifier, even if the rule would
  later stop MET.
- Absent: the M = 0 cue performs nothing in any cue, and the unlearned chunk performs nothing in any draw. A nonzero count fails the arm.
- Control before any reading: with every option off, the first 3 bar draws give `draws.tsv` equal to the first three draws of RDR-102's
  `run3/draws.tsv`, as the top-down off-check did.

The held-noise reading and frozen-field recognition are reported beside it, not scored.

Criterion (b), the modulatory top-down keeps the rows selective.

- b2 against KD 13 (seeds 11 to 18, 80 lists). Present: exact replay from the b2 rows in 80 of 80 lists (KD 13: 0 of 80). Absent: no tap of an item not
  on the list exceeds 1e-2 of the row's largest tap (KD 13: about .86, against a largest tap of .23 to .32). Either failure is the falsifier. The off-list bound holds by construction for any H form (Key Discovery 22), so replay and the on-list gradient carry the test.
- b1 on the bar. b1's present and absent requirements are criterion (a)'s arm a2, plus the same off-list tap bound on every stored row of the 300 lists.
- On-list gradient, present, on b2 and on b1: in every list, the on-list taps of the stored row are in the same order as the default row's (the earlier
  item stored higher). Spike B finds this in 80 of 80 lists in b2, with taps 2 to 3 times the default row's, so a read-back that large changes the cue
  plateau RDR-102 measured on default rows; the largest tap of each stored row is reported against the default row's for that reason.
- Reported, not scored: the largest tap difference between the b1 rows and RDR-102's default rows, as a fraction of the largest tap, per list, set beside
  KD 13's 2.7 to 3.5 (spike B, b2: 1.77 to 2.60); the passes to settle; held-noise replay beside exact replay (spike B: 76 of 80 in b2, a small loss that is
  not read as a failure of (b)).

Criterion (c), resonant transfer. The probe follows GM00's Figs 12 and 13 on KG14's field.

- Draw. n = 6 items; 5 prefix pairs per draw. A prefix pair is a list P of 2 to 4 items and the list L that is P followed by one more item, the final
  item. Item sets differ between pairs. The draw's 10 lists (5 P and 5 L) are trained by RDR-099's learner as in RDR-102, and rows are stored for every
  committed chunk. A pair counts only if both P and L have a committed chunk; a pair without one is a miss, not dropped. The only
  exclusion is the screen below. Order: the committed-chunk check comes first and a pair that fails it is a miss and is not screened; a pair with both
  committed is then screened. Terms used throughout criterion (c): drawn pairs are all pairs drawn; screened-out pairs are those that fail the screen;
  scored pairs are the misses plus the pairs that pass the screen. Every rate, bound and denominator of (c) is over scored pairs.
- Screen (Decided 2026-12-12, open question 2). Before a pair is scored, P is presented alone under condition C1 (loop closed, z_J held at 1; Z^X and eq 7's Z on), with no
  final item, and read 10 time units after the time the final item would have come at d = 0. The pair is scored only if one of P's committed chunks is the largest
  chunk and above .2 at that reading (ties within 1e-5 count as the largest, the tolerance of spike C). A pair whose prefix alone is led by any other chunk is screened out: it is counted and reported per draw, and is
  neither a transfer nor a miss. Spike C found 11 such pairs of 40 (an untagged superset chunk leads), so 29 of 40 (72.5%) pass in the open-loop
  field; the loop-closed pass rate is reported, not assumed to equal it (Key Discovery 24). The screen reads the prefix alone, so it does not depend on the
  final item, the delay or the condition under test. It is applied once per pair, and the same pairs are scored under G, C1, the foil and d_late. The
  early winner at the final item's onset (below) is still required of a transfer; the screen only removes pairs for which the prefix cannot win at all.
- Presentation. With working memory at rest, P's items are presented to LIST PARSE at the store's item timing, then silence for a delay d, then the final
  item for one item duration. Loop closed. No noise. Rows: the b1 store's (arm a2's), named here; the screen, C1, the foil and d_late runs use the same rows.
- Readout. KG14 can commit more than one chunk to a list; "P's committed chunk" means any one of P's committed chunks, and likewise for L. Ties within 1e-5
  count as the largest chunk. The early winner holds if at the final item's onset one of P's committed chunks is the largest chunk and above .2 (KG14's
  selection threshold, `Kg14Params.THRESHOLD`). The takeover holds if, 10 time units after the final item's onset, one of L's committed chunks is the largest
  chunk and above .2.
  A transfer is a pair in which both hold. The order the motor side performs after the volition signal V_m rises (the signal that releases performance) is recorded and not scored.
  (Declared form; the strict form decides, see the revision below.)
- Conditions. G: gates on. C1: the per-chunk gates z_J, on the self-excitation and on the read-back, held at 1 (λ = μ = 0 for z_J); the per-item gates Z^X
  and eq 7's Z stay on as in G. C1 differs from G in z_J alone, so T1 and T2 credit z_J, on the self term and the read-back together. A condition that
  holds z_J on the self term alone, on the read-back alone, or Z^X alone is not declared: it needs a new condition and is left; spike A2 and the cARTWORD
  probe leave open which of the two z_J uses does the work (Decision Rationale); the revision of 2026-12-13 below runs two such conditions, reported only. C0: loop open, gates off (the RDR-102 field), reported only.
- Delays. The grid is d ∈ {0, .5, 1, 2, 4, 8, 16, 32} time units on the declared clock (Technical Design: LIST PARSE's 5-unit item timing); spike C's
  delays are on KG14's 1.5-unit clock and are not comparable by value. On the calibration seeds (5 pairs per seed, 40 drawn pairs), d_in is the smallest grid delay at
  which condition G gives a transfer in at least 95% of the scored pairs (in-sample, above the scored bar of .90 because a first delay to reach a rate
  is chosen on a high draw; at the 29 scored pairs of 40 drawn that spike C's screen leaves, 95% allows one non-transfer), and d_late is the smallest grid delay above d_in at which G gives a transfer in at most
  5%. Nothing else is chosen on the calibration seeds. (Declared form; the strict form decides, see the revision below.)
- Present, scored at d_in on seeds 200 and on: transfer under G among the scored pairs. Blocks of 10 draws (50 drawn pairs), at most 10
  blocks (500 drawn pairs), Wilson at `KitSequential.zAtLooks` for 10 looks, taken on the scored pairs of the blocks so far; MET when the lower bound is at least .90, NOT MET when the upper bound is below .90, UNDECIDED at the cap. (Declared form; the strict form decides, see the revision below.)
- Absent, each a count that must be zero over every scored pair: (c-i) a transfer under C1 at d_in, so the takeover is credited to z_J;
  (c-ii) under G at d_in, at readout (10 time units after the final item's onset), a wrong winner: the largest chunk above .2, with ties within 1e-5
  counted as the largest, is a chunk of which neither it nor any chunk tied with it is one of P's or L's committed chunks. No chunk above .2 is no winner and
  does not count; a tie that includes one of P's or L's committed chunks does not count; (c-iii) a foil run, under G at d_in, in which the final item is one
  item, drawn from the draw's seeded stream, that makes no stored list with P (a pair with no such item has no foil run and is not counted), and at readout the
  largest chunk above .2, with the same tie rule, is a chunk whose item set is not a subset of the presented items (P's items and the foil item), no tied chunk
  being such a subset. KG14's chunks are item sets, so the subset test is the one that applies; order is held by the rows, not by the chunk;
  (c-iv) a transfer under G at d_late, the closed window of GM00's 75 ms case. (Declared form; the strict form decides, and its (c-iv) is a rate bound, see the revision below.)

Controls, which must hold before any outcome of (c) is read: C1 is bit-identical to the same run with the gate option off (Critical Assumption 2); the
early-winner rate under G and the number of screened-out pairs per draw are reported, because a low rate empties the test.

Outcomes of (c), ordered; the first that applies is the outcome. This list is the declared form; the strict form decides, with the outcomes of version 3 in the revision below.

- T0, no outcome: a control fails, or the harness refuses a missing record. Fix the harness, never the model, and rerun.
- T4, not found: no grid delay gives a transfer in at least 95% of scored calibration pairs under G (no d_in exists; the scored run is not made), or the
  rule stops NOT MET. This is the roadmap's falsifier.
- T2, not credited to z_J: (c-i) is nonzero. The takeover occurs with z_J held at 1.
- T3, wrong winner: (c-ii) or (c-iii) is nonzero.
- T1w, transfer without a closing window: present MET, (c-i) to (c-iii) zero, and either no d_late exists in the grid or (c-iv) is nonzero.
- T1, found: present MET and (c-i) to (c-iv) all zero.
- T5, undecided: the rule reaches the cap undecided with (c-i) to (c-iv) zero.

A true transfer rate just above .90 is likely to end at T5, because the lower Wilson bound then stays under .90 until the cap; T5 is reported as undecided
and not as a failure. Every outcome closes the transfer question for this RDR. No change to ε, λ, μ, g_X or the grid follows an outcome; a further lever (a reset, a
threshold on the read-back signal) is a new RDR.

Revision of criterion (c), 2026-12-13. An independent audit of the scoring found two things. The declared winner counts a chunk within 1e-5 of the largest
as leading, so a pair in which P and L are level within 1e-5 scores as a transfer, and P can count as leading below the selection threshold only when it is within
1e-5 of a largest chunk that is above .2, that is, when P is below .2 by less than 1e-5. And the late window counts the transfer of P to L, where the paper's
closure is that L loses.

When it was made. One probe-grid run was launched under the declared scoring and stopped before it was scored. The local log
`lab-out/list-resonance-probe-grid.log` was created at 09:11:18 PST on 2026-12-13, was last written at 11:04:04 PST, and ends "interrupted (exit 130)". The first
launch refused (GX was not forwarded); the second ran. Its output is unread and unfetched: that log, and any partial rows on the host it ran on, are the unread
output. This revision is therefore not one made before any data existed. The three reported-only controls (lamina-c5b) are a later addition of the same day: they were declared after a second strict grid (tag lamina-tud-2) was launched and before its output was read, and that grid does not contain them. No grid result and no scored (c) result of either reading had been seen when it was
written. One fixture draw, seed 11 on spike C's pairs with one pair, is read in the harness's tests to check that a pair passes the screen; it is not a grid
or scored result. Under the rule above (a criterion that changes after data are in is reported under both forms) the revision is an addition beside the
declared forms, and both are reported. The strict reading decides; the declared reading is reported beside it. Details and the harness are in
`docs/list-resonance/README.md`, "Readings fixed after acceptance", lamina-tud.

- Strict winner. A list T strictly leads a snapshot when its largest committed chunk (the chunks tagged with it, twins included, pooled) is above .2 and
  exceeds the largest of every other chunk by more than 1e-5, subtracted in double from the float values. A strict transfer is: P strictly leads at the final
  item's onset and L strictly leads at readout. The cohort and the miss denominator are the declared ones. A missing or nonfinite value is T0, wherever it is
  read: the screen, the strict and the tie-counting probes, and the foil. The screen, (c-ii) and (c-iii) use the tie-counting winner under both readings.
- d_in and d_late. d_in is the smallest grid delay at which the strict transfer holds in at least 95% of the scored calibration pairs under G. d_late is the
  smallest grid delay above d_in at which L strictly leads at readout under G in at most 5% of the scored pairs: closure means that L loses. The declared
  d_in and d_late are computed independently on the same grid. A grid with no d_late is reported as no d_late, apart from an observed zero.
- The scored run. Both readings run to their own stop. Blocks continue until both have stopped or the cap is reached; each reading's first decision is recorded
  and frozen. The strict reading's decision is the run's; the declared reading is reported beside it. The delays of both are given explicitly (`DIN`,
  `DLATE`, `LEGACY_DIN`, `LEGACY_DLATE`: a grid delay, `none`, or for the legacy two `same`); an absent value is refused, so a missing evaluation cannot be
  chosen by omission. A d_late that is not after its d_in is refused under either reading. A reading with no d_in is reported as T4 for that reading, and the
  scored run is still made for the other; with none, the run is not made. A refusal raised by the declared reading (the control that G differs from C1) is
  reported beside the strict line, never instead of it.
- (c-iv), closure by a rate bound. (c-iv) holds, and the window is closed, when the upper 95% Wilson bound on the rate at which L strictly leads at readout
  under G at d_late, over the scored pairs run late, is below .10. The exact-zero form is computed and reported beside it. The .10 bar is an engineering choice that mirrors the .90 transfer bar; it is not derived. The window is violated when the lower
  bound is above .10, and undecided when the interval holds .10. Closure is not tested when there is no d_late in the grid or no pair was run at it. What (c-iv)
  shows is the loss of a decisive L at d_late. It does not separate the gate's closing from the decay of P's working-memory trace, and no rule reads C1's late
  readout.
- Outcomes, version 3. The first that applies, with the table of every combination in the README. T0 and T4 as declared; then T2 when (c-i) is nonzero and T3
  when (c-ii) or (c-iii) is nonzero. Present MET: T1 when the closure holds and at least one foil run was made, T1w when the closure is not shown (no d_late, none run, violated or undecided) or no foil run was made, because (c-iii) was then not measured and its line says "no foil run, no evidence". Present
  undecided at the cap: T5 when the closure holds, T5w when it is violated, T5n when it is not tested or undecided. T5n reads "undecided, closure not tested or
  not decided": the outcome line never asserts a zero that was not measured (over no foil run (c-iii) is "no foil run, no evidence"; with no declared d_late the declared (c-iv) is "not run, no evidence"). The declared forms leave these cases unclassified.
- The late table. Pairs by the class of P at the final item's onset (P strictly leads; P above .2, not leading; P at or below .2) and by the class of the
  readout, with L tied at the top and L above .2 without leading counted apart, for G at d_in and d_late. Two snapshots do not show a trajectory: "P leads at both
  snapshots" and "P gained the lead between snapshots" are the only readings made of them.
- Two more conditions, reported only and read by no outcome rule: self-only (z_J gates the self-excitation, the read-back's gate held at 1) and read-back removed
  (the read-back's gate held at 0). With C1 and C0 they give the pairs that switch between conditions and C1's cross-tab of early P by final L. T1's claim is
  that the takeover depends jointly on z_J, on the self term and on the read-back together; self-only and read-back removed are descriptive and are read by no
  rule or claim.
- Three controls beside G (lamina-c5b), reported only and read by no outcome rule, claim, count, d_in or d_late; declared on 2026-12-13, after the grid under tag
  lamina-tud-2 was launched and before its output was read. That grid does not contain them; they run in the scored probe (tag lamina-tud-3) and in a later grid
  pass only if one is made, on the same pairs, at the same delays and clock as G, from the same frozen field and weights; the rows are G's except where the control
  changes them. NOFINAL: G with no final item presented, so a readout attributed to L without its distinguishing item is visible; it cannot show which final item is
  required, nor separate stimulation from content. REV: G with the read-back of every learned row delivered in reverse item order over the same item cells (support,
  tap multiset, norm, off-list cells, unlearned rows, gates, initial state and W as in G); a chunk tagged with two lists is reversed under the later list, as the store
  holds the later list's row. It asks whether the stored gradient matters, through the whole loop, and cannot separate expectation from changed loop dynamics. NOUNL:
  G with the rows of chunks that have no committed row forced to `ListStore.TAP_FLOOR` = 1e-12, against the .001 of an untrained tap. Beside them, for every condition
  and recorded per pair, the read-back into layer 6 split by source (committed rows and the rest) and by phase (before and after the final item's onset), in two forms
  that are not the same quantity: the current before the shunt and the H factor, `sum dt f1 z M`, which overstates what reaches Y, and the drive the step applies,
  `sum dt f1 z (1 - Y) H(Y) M`, which is what the read-back adds to Y. z is the chunk's gate under G, C1 and the controls, the forced read-back gate under SELF and
  NORB, and absent under C0, where the gate is off. The report prints both forms, labelled, for G and the three controls. A drop under NOUNL does not by itself show a
  role for unlearned feedback because the total current also falls. A readout in a control that is missing or not finite is T0 like any readout, which is the one way
  a control can end a run. Each pair has a record per control (`pairs.tsv`, the detail column), and the scoring tag is bumped. The results are conditional on the
  supervised chunk assignment of training. No kernel, term or layer changes, so no K-record: the split is a recorder (`ResonantList.ReadBackSplit`, null by default
  and bit-identical to the default path when null).
- The b1 control. It runs in bar arm a2 only. A matched store with the read-back forced to zero, learned on the same lists in the same order and steps, and per
  row the change of Y and of the tap when the read-back is removed from one presentation on the finished rows. Every row is counted once: row changed, Y
  delivered with the row unchanged, no Y delivered. "Changed" is a bitwise comparison with the matched store's row; the largest tap difference between the
  two rows is reported beside the counts. Rows measured and none changed is not T0: it is a named finding for criterion (b), "the read-back does not reach the
  stored rows", reported in the a2 record and verdict. No per-list threshold decides; selectivity is scored as declared in criterion (b).

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Per-chunk gate z_J | `Habituated`, `GateSet`, `Layer23` | Reuse; add to KG14's chunk layer behind an option. No K-record (Key Discovery 13). |
| Gated self term | `HillTimesGate` | Reuse, with KG14's per-chunk coefficient. |
| Gate option | `Kg14Circuit` constructors | Extend: a new constructor with `Kg14Gates`; existing constructors unchanged. |
| Modulatory read-back | `Modulatory` (kit) | Not used: LIST PARSE's layer 6 in the performance circuit carries no top-down term, and the read-back is a split update in `cortical.listparse` (RDR-102 departure 5). The split multiplies by `Kernels.heaviside(Y_i)`, the kernel `Modulatory` uses. |
| Closed loop, store, recall, probe | `ListRecall.run` | New class `ResonantList`, built on the same stepping pattern; `ListRecall` and `ListStore.learn` are unchanged and stay the default path. The chunk input (the bottom-up sum and the feedforward off-surround of eq 6, over the gated X) enters by splitting; no `AreaPair` or `CorticalModule` plumbing changes. |
| Per-synapse gates | none (`Term` is sealed) | Not built (Alternative 7). |
| Open-loop guard | `ListStoreTest.theFieldDoesNotDependOnLayer6` | Keep for the default path; add its converse for the closed loop. |
| Reset, vigilance | `MatchReset` | Not used outside learning search (Scope Verification). |

No kernel, term or layer changes, so no K-record is written. The default KG14 step must keep its cost: `Kg14StepBenchmark` is run before and after
the change and both numbers are recorded, with the gates-on cost beside them. This is recorded because the roadmap item names a K-record as a
dependency; the measurement is not owed by the rule.

### Engineered departures

1. KG14's self-excitation is gated by z_J. KG14 prints it ungated; GM00 (eq A2) and GK11 (eq 17) gate it. GK11 eq 17 prints the gate inside the signal
   function, `f2(CZ)`, while its prose and GM00 eq A2 put the gate outside it; the kit follows the prose and GM00.
2. z_J is used up by `[c_J]⁺`. GM00 uses the thresholded `u_j⁺`; GK11 eq 19 prints the raw C. KG14's c is negative for most chunks most of the time
   (about −1.35 in recall), where the raw form gives a negative depletion.
3. The read-back is multiplied by H(Y_i) and the gate during learning and the probe, and drives layer 6 ungated during the recall cue (the cue-phase bypass, engineered). G08 prints the drive
   form throughout (Key Discovery 4); the H form is GK11's and GM00's (Key Discoveries 1 and 3); the drive form under the cue is the matching rule's
   volitional exception (Key Discovery 5) applied to the cue phase, a reading of this design. The cue read-back is ungated because the gated form gives 0 of
   80 exact replay (Key Discovery 21); GM00 gates its top-down output, so this is a departure from GM00.
4. The read-back signal stays f1 with gain 1 (G08), not GK11's `η f2([C − γ_L]⁺)`.
5. KG14's chunks read LIST PARSE's layer 4 through a per-item gate, the feedforward off-surround of eq 6 and the calibrated gain g_X. The two circuits come
   from two papers; no print joins them. The splitting form of the off-surround is inferred, not read.
6. RDR-102's departures 1, 2, 4, 5 and 6 carry over unchanged. Its departure 3, the omission of eq 3's term in the store, is replaced in reading b1 by
   the H form; the default store keeps the omission.

### Decision Rationale

The gate goes where the printed transfer puts it, except on the recall cue, where spike A and A2 show it cannot go (Key Discoveries 21 and 25). ARTWORD is the only source that simulates a transfer, and it gates each chunk's top-down output and
self-excitation by the chunk's own transmitter and the bottom-up path per item (Key Discovery 1). cARTWORD's port had the per-item and self gates and no
transfer in 36 conditions; the gate it lacked is the one on top-down output (Key Discoveries 7 and 8). The cARTWORD
probe measured that the rival held through items it had restored by top-down, and a depleted top-down gate withdraws that restoring input. Spike A2 shows
that layer 6 keeps a loaded list after the read-back is cut (Key Discovery 25), so withdrawing the read-back removes the amplifier and not the items it
already loaded. The gate that can end P's resonance by itself is then the one on the chunk's self-excitation, the lever the cARTWORD probe scaled without
transfer (Key Discovery 7). Which of the two gate uses does the work is not known and criterion (c) does not separate them (Conditions); T4 is a plausible
outcome.

Close note, 2026-12-21: no grid delay gave a transfer under G (T4); at delays 0 to 2 the 8 pairs where P leads at onset have no chunk above .2 at readout. In recall, removing one gate at a time puts the whole lowering of the cued chunk on the self-excitation gate (README, Gap 1 section).

The modulatory form is the matching rule's own form, and both models with a printed top-down on a list-chunk working memory, GK11 and GM00, use it
(Key Discoveries 1 and 3). It removes the route by which KD 13's off-list taps rose, since an unpresented item's Y stays at zero. It keeps the route by which
presented items amplify themselves, which is why criterion (b) scores replay as well as the off-list taps.

The loop reads layer 4 because G08's chunks read layer 4 (eq 5), and the loop is then G08's own loop with KG14's chunk field in place of G08's. It feeds the
field's feedforward off-surround as well as its bottom-up sum because STORE 2's x does (spike D's loop feed without it recognized at best 17 of 80 against 61 for x; the
form with it is untested). One
gain is calibrated, by a recognition sweep declared before any scored run and checked on held-out seeds. The first draft's rule matched amplitudes, and spike D
showed that rule recognizes almost nothing (Key Discovery 23).

## Alternatives Considered

### Alternative 1: per-chunk gates on the bottom-up path too (the roadmap's wording)

**Description**: Multiply chunk J's bottom-up sum by z_J as well, so that each chunk's gate covers its bottom-up, top-down and self paths.

**Pros**:

- Follows the roadmap's wording.
- Speeds the collapse of the early winner, since it also loses its bottom-up support.

**Cons**:

- No printed model has it (Key Discovery 2); it would be a departure with no source.
- It would also gate the longer chunk's bottom-up input whenever that chunk is active, which works against the takeover the probe tests.

**Reason for rejection**: Not printed, and not needed by the mechanism that the cARTWORD probe measured. It stays the first lever if (c) is T4, under a
new RDR (open question 1).

### Alternative 2: keep the drive form, gated per chunk

**Description**: Keep G08's eq 3 drive at learning time and rely on z_J to limit it.

**Pros**:

- One change fewer; the read-back keeps its printed form everywhere.

**Cons**:

- The drive form raised off-list taps to about .86 at full f1 (KD 13). A gate that depletes over about 2 time units (Key Discovery 15) still lets the
  drive act at full strength while it is open.
- It violates the matching rule, which is the point of Gap 2.

**Reason for rejection**: KD 13 measured the failure of the drive form at learning time; a gate shortens it and does not remove it.

### Alternative 3: GK11's thresholded read-back signal

**Description**: Replace f1(c_J) in the read-back by `f2([c_J − γ]⁺)` with γ at KG14's selection threshold .2, so that only a chunk past the threshold
reads back, as GK11 eq 13 and GM00's `u_j⁺` do.

**Pros**:

- Printed in GK11 and GM00. With f1's half-point at 1e-6, every chunk with positive c reads back; a threshold limits the read-back to chunks that have
  won.
- GM00 uses a higher threshold for the longer chunk to block a cascade of resonances.

**Cons**:

- It changes the recall read-back that RDR-102 calibrated: the cue plateau (1e-5 to 100) was measured with f1, and a threshold moves its lower edge.
- Two thresholds per length would be new unprinted constants for KG14.

**Reason for rejection**: Kept as a lever. f1 keeps recall comparable with run 3. If (c) is T3 (wrong winner), the threshold is the first remedy, under
a new RDR (open question 3).

### Alternative 4: an orienting reset instead of habituation

**Description**: End the early resonance with a mismatch reset, an arousal burst when the final item contradicts the leader's read-back.

**Pros**:

- Proposed in GM00's prose and in the reviews; `MatchReset` already builds an orienting node on KG14's field.

**Cons**:

- No source simulates it for a list chunk; GM00's equations have no orienting term (Key Discovery 12).
- It needs a vigilance for the laminar form, which no source gives (art-matching.md section 5).

**Reason for rejection**: The printed transfer uses habituative collapse only. A reset is the third lever of the resonance note and belongs to a later
RDR if this one ends in T4.

### Alternative 5: read the loop from layer 6

**Description**: KG14's chunks read Y instead of X, G08's `inputFromLayer6` option.

**Pros**:

- Matches the phrase "the loop from layer 6 back to the chunk cells".

**Cons**:

- G08's primary reading is layer 4. Y is where the read-back lands, so reading Y makes the loop one step shorter and its gain larger, the regime in which
  KD 13 ran away.

**Reason for rejection**: The print's reading is layer 4 (Critical Assumption 12). The loop still runs from layer 6, through layer 4, to the chunks.

### Alternative 6: the loop inside KG14, on its own layer 6

**Description**: Close the loop within `Kg14Circuit`: the chunks' top-down, an upper `WeightedSum` of `Gated(1, cur(c), z_J)` over the rows M, enters
KG14's own layer 6 y as a `Modulatory` term (as cARTWORD's Y has it, 103-research-15), and y feeds the chunks back through an upper `WeightedSum` of
`otherCur(y)` (103-research-16). Every piece is circuit-level, with no K-record.

**Pros**:

- The whole loop is kit records in one `AreaPair`, with no split update.
- The modulatory form is the kit's `Modulatory`, not a split multiplication by H.

**Cons**:

- KG14's y is STORE 2's copy layer: by eq 3 it moves only between items (rate gate `1 − I`), and x reads it only while an item is on (eq 2's rate gate).
  A loop through it is open whenever an item is on.
- The motor side performs what LIST PARSE's layer 6 holds. A resonance in KG14's y does not reach what the bar and the probe score, so recall would
  still need RDR-102's read-back into LIST PARSE, and the circuit would have two loops.

**Reason for rejection**: The working memory that resonates must be the one that is performed (103-research-24). LIST PARSE's layers 4 and 6 are that working memory in
RDR-102's circuit, and they live in another circuit, so the loop crosses circuits by splitting.

### Alternative 7: per-synapse gates

**Description**: One gate per item and chunk pair, used up by the signal that pathway carries, so that each chunk's bottom-up input habituates on its own.

**Pros**:

- The most literal reading of habituation "in the pathways that lead to and from" a chunk (the book's chapter 12, T3 ee571063).

**Cons**:

- ARTWORD's printed gate is one per chunk, `z_ju`, and one per item, `z_iw` (Key Discovery 1); no source prints one per pair.
- Not expressible in the kit: `Term` is sealed, so it is a new term kind and a K-record (Key Discovery 13). The state is items times chunks per member.

**Reason for rejection**: Unprinted, and a kit change for a form no source uses.

### Alternative 8: keep the gate on the cue read-back and hold it open about 10 units

**Description**: Keep the gate on the recall cue's read-back as GM00 has it, and keep the read-back open long enough to load the list, by a gate that
closes later than the printed constants allow.

**Pros**:

- Keeps GM00's gate on the top-down output in every run.
- Spike A2 shows the gradient needs the read-back open 2.5 units for lists of 2, 2.5 to 5 for 3, and 5 to 10 for 4 and 5 (Key Discovery 25).

**Cons**:

- The printed constants (ε .01, λ .1, μ 3) close the gate at 2.2 to 2.5 units; holding it open takes a retuned constant or a second mechanism, neither of
  which a source prints.
- The time to load scales with the list's last tap, so one hold time does not fit every list length.

**Reason for rejection**: Decided 2026-12-12 against; the cue read-back is ungated (open question 1). Spike A2's inference that a later V_m would load the
list from a short burst is not tested and is not part of this design.

### Briefly Rejected

- Porting the per-chunk top-down gate into cARTWORD as part of this RDR: it would test Key Discovery 8 directly, but on equal-length rivals, for which no
  source shows transfer; it is a follow-on bead (open question 5).
- Gating learning by resonance (an outstar gate that opens only in a matched state): the sources make resonance the context that stabilizes learning,
  not a factor in the law (Key Discovery 11).

## Trade-offs

### Consequences

- The circuit gets a resonant loop that ends by itself, and a declared test of the transfer the theory claims.
  Close note, 2026-12-21: the loop and the gate were built and the test was declared and run; in the probe the gate leaves no chunk above .2 at readout instead of handing over, and in recall it lowers the cued chunk to .23 without ending it. The transfer was not found (T4), so Gap 3 is not closed.
- The store learns with a top-down in the matching rule's form, or the RDR records that it cannot.
- Recall with the loop closed costs about three field runs per cue instead of one, because readouts no longer share a field run.
- The cued chunk no longer holds indefinitely after the cue: its self-excitation is gated. Recall then rests on the X-Y loop holding the list
  (Critical Assumption 7; spike A: 80 of 80 with the self-term gate alone, and spike A2 shows layer 6 holds a loaded list).
  Close note, 2026-12-21: in recall under G it settles near .23, the equilibrium of the gated self term with eq 6's inhibition (README, Gap 1 section).
- Criteria (a) and (c) use different read-back forms: ungated during the recall cue (an engineered bypass), gated and modulatory in the probe.
- All three changes are options. The default path stays RDR-102's, and its bar stays valid for it.

### Risks and Mitigations

- **Risk**: The gate on the chunk's self-excitation shortens the cued chunk's activity and recall regresses, which spike A did not find (80 of 80 on
  the calibration seeds). The gated cue read-back, which spike A found fatal, is not in the design. **Mitigation**: Arm a1 isolates the recall-side
  change; the failure shows as misses with the M = 0 control still silent. The gate constants are printed and are not retuned (criterion (c) closes the
  question); a regression is recorded as the finding.
- **Risk**: The closed loop amplifies the unlearned chunk's .001 row into a performance through other chunks (Critical Assumption 8). **Mitigation**:
  The unlearned-chunk control is scored as an absent requirement in every draw.
- **Risk**: The modulatory store flattens the order gradient (Critical Assumption 6). **Mitigation**: (b) scores replay as well as off-list taps, and
  reports the row difference beside KD 13.
- **Risk**: Masking hysteresis keeps L's chunk below zero after P collapses, as in cARTWORD. **Mitigation**: L's c at the final onset is recorded per
  pair, so a T4 can be read against it.
- **Risk**: KG14's masking gives the takeover without any gate (Key Discovery 14). Spike C finds it does so only when nothing has captured by the final
  onset. **Mitigation**: Control C1 and outcome T2; the grid and the final-onset reading keep d_in out of the complete-before-capture range.
- **Risk**: `MatchReset` and `Commitment` write c outside the layers, unseen by the single-writer check (Key Discovery 20). With the gates on during
  learning, the gate would deplete on activity the layer did not write. **Mitigation**: The gates are off during KG14's learning (Scope Verification),
  and `Kg14Gates` refuses a circuit with a learning law attached, with a test.
- **Risk**: The gates make the KG14 step much slower (Key Discovery 19). **Mitigation**: The cost is measured with JMH before a number is written
  (Phase 1 Step 3).
- **Risk**: g_X places X outside the range KG14's gains select in. Spike D finds the loop feed without the off-surround at its best below half of x's
  settled recognition (17 of 80 against 61 of 80); the feed with the off-surround is untested. **Mitigation**: Phase 3 reports recognition through X on the calibration seeds beside recognition through STORE 2 x, at the settled
  chunk; if g_X from the sweep recognizes fewer than half of x's lists on the held-out seeds, Phase 3 stops and the RDR is revised before any scored run.

### Failure Modes

- A default path that is not bit-identical shows in `Kg14BitIdentityTest` and in the off-check of 3 draws; the harness then refuses to run the bar.
- A gate that does not deplete (wrong source buffer) shows as a C1 run equal to a G run; the controls of (c) compare them.
- A loop wired to the wrong layer or with the wrong sign shows in the converse guard test: with the loop closed, the cued chunk's trajectory must differ
  between the learned rows and a matrix of ones.
- A probe whose early winner rarely forms shows as a low early-winner rate, reported before the outcome; transfers are then few and the rule stops NOT
  MET, which is T4, not T0. The record states the rate and the number of screened-out pairs. A screen that screens out most pairs leaves few scored
  pairs and the rule ends UNDECIDED (T5); that is reported as it is.
- A step that allocates shows in the allocation test of `ResonantList`, as in RDR-102.

## Implementation Plan

### Prerequisites

- [x] Critical Assumptions 1, 3 and 11 verified by source search.
- [x] Critical Assumption 2 (bit identity) verified in Phase 1 before any study run.
- [x] The remaining assumed Critical Assumptions are the questions the criteria answer; none is a precondition of building the code.
- [x] The open questions below decided, or this RDR's recommendations accepted, before Phase 0 writes the study record. Questions 1 to 6 are decided.

### Minimum Viable Validation

Criterion (c) on the scored seeds, with criterion (a) arm a2 on RDR-102's bar seeds. Both are in scope and run in Phase 4.

Close note, 2026-12-21: criterion (c) ended at calibration as T4, so its scored run was not made and Phase 4 ran criterion (a) only, as Phase 3 Step 3 provides.

### Phase 0: records before code

Write `docs/list-resonance/README.md` with the table "Fixed for the study": every criterion, seed set, grid, threshold and outcome of this RDR's
"Pre-declared criteria", copied before any run; the 2026-12-13 revision of criterion (c) was added to both after one probe-grid run had been launched and stopped unread. The run directories go under the same path.

### Phase 1: the per-chunk gate on KG14's field

#### Step 1: tests first

`Kg14GatesTest`: with the option off, `Kg14BitIdentityTest`'s digest is unchanged; with the gates present and λ = μ = 0, the trajectory equals the
default bit for bit; `Kg14Gates` with a learning law attached is refused (Key Discovery 20); with the gates on, a chunk held high drives z_J to the eq A5 equilibrium `ε / (ε + λ c + μ c²)` within 1e-4 (an analytical check,
written to the ODE fidelity rule); a chunk at c ≤ 0 leaves z_J at 1. `CorticalStructureTest` passes on the new code.

#### Step 2: the option

`Kg14Gates` and the constructor; the chunk layer gets the `Habituated` and the self term becomes `HillTimesGate`. Every literal carries its provenance
comment (`// eq A5 ...`, `// eq 7 p. 010`).

#### Step 3: cost

`Kg14StepBenchmark` before and after on the default path, and with the gates on, at 516 and 1,236 chunks; and a JMH of `GateSet.update` alone at nc
slots, so that the gate's own cost is isolated (Key Discovery 19). No cost is written into the RDR or the README before these runs. The default path's
number must agree with the record before the change within the benchmark's own error.

### Phase 2: the resonant circuit

#### Step 1: tests first

In `ResonantListTest`: with the loop open, the gates off and the H form off, `ResonantList.recall` equals `ListRecall.run` bit for bit on one field;
`theFieldDependsOnLayer6WhenTheLoopIsClosed` (the converse of the open-loop guard: the cued chunk's trace differs between the learned rows and a
matrix of ones, and the two runs perform differently); an unpresented item's Y stays exactly 0 through a `store` presentation with the H form; the steps
allocate nothing; the cue-phase read-back carries no gate (with z forced to 0 on every chunk the cue-phase Y trajectory equals the one with z at 1);
the g_X sweep scores recognition at the settled chunk on a fixed field.

#### Step 2: the class

`ResonantList` with `store`, `recall` and `probe`, and the `ListStore` method that takes a row from `store`. `ListStore.learn`, `learnTopDown`
and `ListRecall` are not changed, so `theFieldDoesNotDependOnLayer6` keeps guarding the default path.

#### Step 3: the study harness

`ResonantListStudy` (test package, modes `b2`, `calibrate`, `bar` with an arm, and `probe`), and the prefix-pair draw. The reduced versions of (a) and
(c) go into the default suite.

### Phase 3 (CLOSED, 2026-12-19): comparison and calibration (seeds 11 to 18)

#### Step 1: criterion (b), reading b2

Scored against KD 13 as declared. Run before Step 2.

#### Step 2: g_X

Chosen by the recognition sweep of the Technical Design (seeds 11 to 18, the declared grid, the settled chunk), checked on the held-out seeds, frozen,
and written into the README and the code with the rule in its comment. Recognition through X is reported beside recognition through STORE 2 x. The feed is the loop feed with the feedforward
off-surround (open question 6, decided C), which is untested: spike D's loop feed without it recognized at best 17 of 80 against 61 of 80 for x (Key Discovery
23), below the half the check requires. If the sweep on this feed ends below half of x's, Phase 3 stops and this RDR is revised before any scored run.

#### Step 3: the delay grid

The screen on the calibration pairs first, with its pass count. Condition G over the grid on the scored pairs, on the declared clock (the grid is
re-measured, not carried over from spike C); d_in and d_late by their rule, written into the README before Phase 4. If no d_in exists, the outcome
is T4 and Phase 4 runs criterion (a) only. (Declared form; the strict form decides: the five conditions G, C1, C0, self-only and read-back removed run over the
grid, d_in and d_late are G's strict ones, and the delays of both readings are written into the README, see the revision of criterion (c).)

### Phase 4 (CLOSED, 2026-12-20): the scored runs

Criterion (a), arms a1 and a2, on seeds 100 and on, under `lab-remote` on `lab-m`. Criterion (c) on seeds 200 and on, conditions G and C1, the foil runs (under G at d_in)
and the d_late runs. Each run directory records the rev, the host and the per-draw table. (Declared form; the strict form decides: all five conditions run at d_in
and G at d_late for every pair that passes the screen, the two readings each run to their own stop, and the delays of each, `LEGACY_DIN` and `LEGACY_DLATE`
beside `DIN` and `DLATE`, are given explicitly.)

Close note, 2026-12-21: with T4 at calibration only criterion (a), arms a1 and a2, and criterion (b)'s b1 bar were run in Phase 4; the criterion (c) runs, the foil runs and the d_late runs listed here were not made.

### Phase 5: records

The study README's results, the RDR's outcomes and post-mortem, roadmap item 3's status line, and the T2 records of the outcome.

### Day 2 Operations

Every scored run is reproducible from its directory:
`lab-remote -c lab-m --fetch target/list-resonance/<tag> -- bash docs/list-resonance/run.sh <tag> 8 <mode> > lab-out/list-resonance-<tag>.log 2>&1`.
A change to the learner, the field, the gate, the store, the recall or the loop reruns (a) and (c) before it lands. RDR-102's own bar protects the
default path and is rerun when the default path changes.

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| Study records (`docs/list-resonance/`) | `git ls-files docs/list-resonance` | the README in each run directory | Deferred: a superseded run stays as a record | rerun `run.sh` with the same tag and compare the per-draw table | git |
| Learned rows and gate state | N/A, rebuilt by training | N/A | N/A, lost at exit | the default-suite tests | N/A, rebuilt from the seed |

### New Dependencies

None.

## Test Plan

- **Scenario**: the gate option off — **Verify**: `Kg14BitIdentityTest` digest unchanged; RDR-102's default-suite tests unchanged.
- **Scenario**: gates present with λ = μ = 0 — **Verify**: trajectory bit-identical to gates off.
- **Scenario**: a chunk held high — **Verify**: z_J reaches eq A5's equilibrium within 1e-4.
- **Scenario**: `ResonantList` with every option off — **Verify**: equal to `ListRecall.run`, bit for bit.
- **Scenario**: the loop closed — **Verify**: the cued chunk's trace depends on M (converse guard); `theFieldDoesNotDependOnLayer6` still passes on the
  default path.
- **Scenario**: a store presentation with the H form — **Verify**: every unpresented item's Y is exactly 0 at every step.
- **Scenario**: the step loops — **Verify**: no allocation, as RDR-102's allocation test.
- **Scenario**: reduced (a) in the default suite (3 draws of 6 lists over 5 items, arm a2) — **Verify**: every list exact, both controls silent.
- **Scenario**: the cue-phase read-back — **Verify**: with every chunk's z forced to 0, the cue-phase layer 6 trajectory equals the one with z at 1; the
  chunk's self-excitation is the gated term.
- **Scenario**: the screen — **Verify**: on a fixed draw, a pair whose prefix alone is led by a non-committed chunk is excluded and counted, and a pair
  led by P's committed chunk is scored.
- **Scenario**: reduced (c) in the default suite (one draw, one pair, conditions G and C1 at a fixed delay) — **Verify**: the run completes and
  records both conditions; no outcome is asserted, because the outcome is the study's.
- Slow, by hand: the full (a), (b2) and (c) runs, tagged `slow`, run with `-Dsurefire.excludedGroups=none` on a lab host, with the run directory as the record.

## Validation

### Testing Strategy

No mocks: every chunk, gate, row and readout is production code on the real field and learner. The controls are part of each run and are scored.

### Performance Expectations

The first block of each run records its wall time in `host.txt`. RDR-102's bar took about 43 minutes on chas. The closed loop runs the field once
per readout, about 4.1 s per readout at 516 chunks and 9.9 s at 1,236 (Key Discovery 18, extrapolated from the JMH record), so arms a1 and a2 cost
several times run 3. The gate's own cost is Phase 1 Step 3's measurement; 103-research-18's 17% to 39% is an estimate and is not used.

## Finalization Gate

### Contradiction Check

Roadmap item 3 asks for gates on each chunk's "own bottom-up and top-down pathways". The sources put the per-chunk gate on top-down output and
self-excitation and gate the bottom-up path per item (Key Discoveries 1 and 2). This RDR follows the sources and records the roadmap's form as
Alternative 1. The roadmap's wording should be amended to match, or the design changed; open question 1 decides the first (A). The amendment was made in ROADMAP item 3 (dc7b9f9).

The roadmap names a K-record as a dependency. Source search finds none owed (Key Discovery 13). The JMH measurement is kept anyway.

Two repository records disagree on RDR-099's reset runs at the print's gate: RDR-099's discovery 7 says peak C and f2 stay constant over 50 reset
presentations, and `listparse-selectivity.md` says peak f2 grows from 1.3e-5 to 3.0e-5 over the same 50 on the kit with the law on (Key Discovery 9).
103-research-3 and 103-research-13 cite the first only. This RDR claims nothing about the term at the print's gate; that the term would be benign
there is assumed, and the conflict is stated rather than resolved.

RDR-102 departure 3 omits eq 3's term during the store; this RDR's reading b1 puts a modulatory form of it back. The two do not conflict: the default
store keeps the omission, and b1 is an option scored by its own criterion.

No other contradiction found between the research findings and the proposed solution.

### Assumption Verification

Critical Assumptions 1, 3 and 11 are verified by source search. Assumption 2 is verified in Phase 1, before any study run. Assumptions 5 and 6 are verified in reading b2 by spike B (the off-list part by construction); Assumption 7 as first written is false (spikes A and A2) and its
restated form is measured by criterion (a); Assumption 9 is false for its first rule and is restated as the sweep of Phase 3; Assumption 10 holds in the
open-loop, complete-before-capture form (spike C). Assumptions 4, 8 and 12 are what the criteria measure; each is assumed and each has a named run. None is
presented as known.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `Habituated`, `GateSet.update` on `Layer23` | lamina kit | Source Search |
| `HillTimesGate(float[], Source, Signal, int)` | lamina kit | Source Search |
| `Kernels.habituativeRate`, `Kernels.heaviside` | lamina kit | Source Search |
| `Kg14Circuit.upper().state()`, `step` | lamina kit | Source Search (`ListRecall.run`) |
| `ListParsePerformanceCircuit` (`storage()`, `setVolition`, `selectedItem`) | lamina kit | Source Search (`ListRecall.run`) |
| `KitSequential.zAtLooks` | lamina tests | Source Search (`ListRecallStudy`) |

### Scope Verification

The Minimum Viable Validation, criterion (c) with criterion (a) arm a2, is in scope and runs in Phase 4.

Close note, 2026-12-21: criterion (c) was not run on the scored seeds (T4 at calibration); arm a2 was run and held.

Out of scope, each with its reason. Inter-area reset and laminar vigilance: the printed transfer needs neither (Key Discoveries 6 and 12), and no
source places a reset between laminar areas. The equal-length rivals of cARTWORD and a port of the per-chunk top-down gate into cARTWORD: no source
shows transfer between equal-length chunks (open question 5). Gates during KG14's own learning: RDR-099's learner runs as it does, so that the
commitments, and with them the store's gate, stay those of RDR-102 and criterion (a) compares draw for draw. Online interleaving of the learner and the
store, as in RDR-102. Fields other than n = 6.

### Cross-Cutting Concerns

- **Versioning**: N/A.
- **Build tool compatibility**: N/A beyond the Maven wrapper.
- **Licensing**: every new source file carries the SPDX header.
- **Deployment model**: N/A; library classes.
- **IDE compatibility**: N/A.
- **Incremental adoption**: every change is an option, off by default; the default path is guarded bit for bit.
- **Secret/credential lifecycle**: N/A.
- **Memory management**: the gate adds one float per chunk per member (1,236 at n = 6). Buffers are allocated before the loop.

### Proportionality

The RDR decides three coupled changes and declares three criteria with their controls. The criteria are the bulk, and they are what the gate and the
runs need. Five spikes on the calibration seeds 11 to 18 are measured (Key Discoveries 21 to 25); every scored criterion is not.

## Open questions

Each is a choice that the sources do not settle. The recommendation is the design above.

1. Where the per-chunk gate goes. (A) Top-down output and self-excitation, with the bottom-up path gated per item, as printed. (B) The roadmap's form,
   also gating the bottom-up path per chunk. Recommended: A, and amend roadmap item 3's wording. Decided 2026-12-12: A, with the gate on the top-down output
   and the self-excitation as printed, and the read-back during the recall cue ungated (an engineered bypass, not printed). Spike A gives 0 of 80 exact replay with the read-back gated during the
   cue (80 of 80 ungated, with the self-term gate on); spike A2 shows the gated read-back closes at 2.2 to 2.5 units while lists of 4 and 5 items need 5 to 10,
   so the gradient is under-loaded and working memory holds what loads (Key Discoveries 21 and 25). The alternative of keeping the gate on the cue and
   holding it open about 10 units is Alternative 8, not taken.
2. The level of the transfer bar. (A) Wilson lower bound at least .90. (B) .95, as RDR-102's bar. (C) Existence only: one transfer with every absent count
   zero. Recommended: A. Transfer is a mechanism claim on varied pairs, and .95 asks for more pairs than the effect needs to be shown. Decided 2026-12-12: A, the bar
   stays at .90, with a declared pair screen: a pair counts only if the prefix alone is led by its own committed chunk, not by a superset chunk (spike C:
   11 of 40 pairs screened out, the early winner capped at 29 of 40, so an unscreened .90 bar cannot be met by any gate). The screen is in criterion (c). The calibration target for d_in is 95% in sample, above the scored bar, as criterion (c) states.
3. The read-back signal. (A) G08's f1, so recall stays comparable with run 3. (B) GK11's thresholded `f2([c − γ]⁺)`. Recommended: A, with B as the
   first lever if (c) is T3. Decided 2026-12-12: A.
4. The read-back in recall. (A) The drive form during the cue, as the matching rule's volitional exception. (B) The H form throughout, with a separate
   volitional gain. Recommended: A. The cue-phase drive is also ungated (question 1; the bypass is engineered).
5. cARTWORD. (A) Out of scope; a follow-on bead tests Key Discovery 8 on cARTWORD's port. (B) In scope, as a fourth criterion. Recommended: A. Decided 2026-12-12: A.
6. The loop's feed form (new after spike D). (A) The loop feed without the feedforward off-surround, as spike D tested it. (B) The replace feed: X
   overwrites KG14's x, which drives its own off-surround and per-item gate. (C) The loop feed plus the feedforward off-surround that STORE 2's x gives KG14,
   then swept. (D) Sweep both loop and replace. Spike D recognizes at most 17 of 80 lists settled through the loop feed without the off-surround, 53 through
   the replace feed and 61 through x (Key Discovery 23); the spike does not isolate the off-surround. Decided 2026-12-12: C. The Technical Design specifies the
   form (103-research-31); it is untested, and Phase 3's stop check stays.

## References

- Grossberg and Myers 2000, ARTWORD: [doi 10.1037/0033-295X.107.4.735](https://doi.org/10.1037/0033-295X.107.4.735), Appendix eqs A1 to A5, section 6.3, Figs 12 and 13 (T3 12bfba30, f417e2b1, 98969217, 61d1daed).
- Grossberg and Kazerounian 2011, cARTWORD: [doi 10.1121/1.3589258](https://doi.org/10.1121/1.3589258), eqs 13, 17, 18 and 19 (T3 75e7a1a9).
- Kazerounian and Grossberg 2014, KG14: [doi 10.3389/fpsyg.2014.01053](https://doi.org/10.3389/fpsyg.2014.01053), eqs 6 and 7, Figs 6 and 7 (T3 35863485, e33370be).
- Grossberg and Pearson 2008, LIST PARSE: [doi 10.1037/a0012618](https://doi.org/10.1037/a0012618), eqs 2 to 5 and 8 (TR-08-002 numbering).
- Grossberg 2013, Adaptive Resonance Theory: [doi 10.1016/j.neunet.2012.09.017](https://doi.org/10.1016/j.neunet.2012.09.017).
- Grossberg 2021, A canonical laminar neocortical circuit: [doi 10.3389/fnsys.2021.650263](https://doi.org/10.3389/fnsys.2021.650263).
- Grossberg and Kazerounian 2016, reply to Magnuson: [doi 10.1121/1.4946760](https://doi.org/10.1121/1.4946760).
- Repository: [ROADMAP item 3](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/research/cortical-stack/ROADMAP.md#L57-L73);
  [resonance note](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/research/laminar/resonance.md#L96-L115);
  [transfer probe](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/cartword/capability/README.md#L580-L592);
  [art-matching.md sections 5 and 7](https://github.com/Hellblazer/lamina/blob/0c7679708d81e64e49a7abbab07c555d1013a4c9/docs/research/cortical-stack/art-matching.md#L119-L182);
  [RDR-102](RDR-102-list-store-and-recall.md); [list-store-recall README](../list-store-recall/README.md); `docs/research/laminar/sources.md` for the paper links.
- Research records: T2 `dyad_rdr/103-research-1` onward.

## Revision History

- 2026-12-12: Five pre-gate spikes folded in (A, B, C, D, A2; Key Discoveries 21 to 25, record directories under `docs/list-resonance/spikes/`, commits bca69e0,
  8011685, 6d738ef, a848061, 66f1b53). Open question 1 decided A with the cue read-back ungated (Technical Design, Approach, departure 3, criterion (a),
  Critical Assumption 7, Alternative 8, Consequences, Risks). Open question 2 keeps .90 and adds the declared pair screen (criterion (c), Key Discovery
  24, Critical Assumption 10). Critical Assumptions 5 and 6 verified in reading b2, 9 restated, criterion (b) gains the on-list requirement, g_X is set by a
  declared recognition sweep read at the settled chunk and checked on held-out seeds, the clock is declared, and open question 6 added.
- 2026-12-12 (fix round 1): open question 6 decided C and the loop feed specified with the feedforward off-surround (Technical Design, Approach 3, Audit row,
  departure 5, Decision Rationale, Risks, Prerequisites, Phase 3 Step 2, Key Discovery 23, Critical Assumption 9). Per-item gate Z^X given its signal and
  condition C1 defined. Criterion (c) readout stated (tie tolerance, committed chunks, row store, miss and screen order, delay clock). The calibration target
  for d_in raised to .95. The Decision Rationale on the read-back gate corrected against Key Discovery 25. Proportionality rewritten.
- 2026-12-12: Gate round 2 — PASSED (0 Critical, 8 Significant, 0 ship-blocker(s)); blob `5f039df6dd05`; critique `dyad_rdr/103-gate-critique-2026-12-12-r2`.
- 2026-12-13: Gate round 3 — PASSED (0 Critical, 7 Significant, 0 ship-blocker(s)); blob `6c72fdff8903`; critique `dyad_rdr/103-gate-critique-2026-12-12-r3`.
- 2026-12-13: Accepted. Round-3 residuals dispositioned: scored pairs to lamina-slm; foil to lamina-8tb; off-surround test pin to lamina-2gc; recognition measure to lamina-gxc; KD 24 to lamina-4ns; phase order to lamina-5ih; b1 store to lamina-chd.
- 2026-12-13: Criterion (c) revised after an independent audit of its scoring, as an addition beside the declared forms (both reported): strict winner, a d_late of closure by L losing, the self-only and read-back-removed conditions, the b1 control, and the narrowing of T1's claim to a joint dependence; the off-surround of eq 6 quoted as printed with both readings the print admits named, the cue-phase bypass labelled engineered at every site, and the GK11 eq 17 gate placement noted. The revision followed one probe-grid run that was launched under the declared scoring, stopped, and never scored or read (log 09:11:18 to 11:04:04 PST); it is not described as made before data (lamina-tud). Status unchanged.
- 2026-12-13 (second revision, before any grid or scored result had been seen; one probe-grid run had been launched and stopped unread (log 09:11:18 to 11:04:04 PST)): closure by a rate bound (the upper 95% Wilson bound below .10) in place of a zero count, outcomes of version 3 (T5n added, every combination tabulated in the README), both readings run to their own stop with their delays given explicitly, a d_late not after d_in refused, a nonfinite value in any readout T0, and a b1 control that finds without failing (lamina-tud). The declared scoring in the criteria above is marked as the declared form. Status unchanged.
- 2026-12-13 (third revision, before any grid or scored result had been seen; the same stopped and unread probe-grid run, log 09:11:18 to 11:04:04 PST): T1 requires at least one foil run, so with the rule MET, (c-i) to (c-iii) zero, the closure holding and no foil run the outcome is T1w and (c-iii) reads "no foil run, no evidence"; the same no-evidence text wherever a count would be over no run, under both readings; the .10 closure bar marked as an engineering choice mirroring the .90 bar (lamina-tud). The README table gains a foil-evidence column (90 combinations). Status unchanged.
- 2026-12-13: the b1 store text names the stored row as the time mean of Y, eq 8's limit as a2 goes to 0, and not its endpoint at the printed a2 = 1 (lamina-i8p; the erratum of RDR-102 has the figures). No decision and no criterion changed; every result here is on mean rows.
- 2026-12-13: three reported-only controls added beside G (lamina-c5b): final item omitted, read-back in reverse item order, rows with no committed row silenced with the read-back current split by source; declared after the strict grid was launched and before its output was read; the grid under tag lamina-tud-2 does not contain them. No criterion, outcome or count reads them.
- 2026-12-14: controls text revised after review (lamina-c5b): the read-back split is recorded in two forms, the current before the shunt and the H factor and the drive applied to Y; the controls' declaration is placed after the grid under tag lamina-tud-2 and named beside the stopped run as an exception to "declared before any run"; the nonfinite readout, the floor of NOUNL, REV on a chunk with two lists and the z of the split are stated. No criterion, outcome or count reads the controls.
- 2026-12-19: criterion (c) recorded as T4, not found: 0 of 17 scored calibration pairs transfer under G at every grid delay, so no d_in exists under either reading (`docs/list-resonance/probe-grid2`, rev a44e5f5). The +10 readout stays because it is the declared time; a later readout was tried only at delays 0, 2 and 8 (`docs/list-resonance/latency2`). The scored run of (c) is not made and Phase 4 runs criterion (a) only. No criterion changed. Status unchanged.
- 2026-12-21: closed, partly implemented. A Gap 1 check at close (docs/list-resonance/gap1/) shows the closed loop makes the cued chunk depend on the row read into layer 6 but gives its own row no lift; the gated hold near .23 is the self-excitation gate's equilibrium. Gap 2 closed in reading b2; Gap 3 not closed (T4). Close notes added at the sites the outcome changed; post-mortem in docs/rdr/post-mortem/.
