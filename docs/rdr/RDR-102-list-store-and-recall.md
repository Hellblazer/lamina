---
title: "List store and recall: KG14 commits a chunk to each list, an outstar reads it back into layer 6, and the motor side replays it"
id: RDR-102
type: Architecture
status: closed
closed_date: 2026-12-13
priority: high
author: lamina
reviewed-by: self
created: 2026-12-12
accepted_date: 2026-12-12
related_issues: [lamina-qio]
---

# RDR-102: List store and recall

## Problem Statement

The circuit holds a list in working memory while it is shown and performs it after a cue. It has never learned a list and later replayed it from
memory alone. Working memory is the layer that holds the items of the list while they are presented, and a cue is an input that starts the
replay. The printed model (Grossberg and Pearson 2008, "G08" below; equation numbers are those of its TR-08-002 manuscript, as in `ListParseParams.java` line 51,
`ListParseKitCircuit.java` lines 63 and 171, and RDR-099; T3 chunks 9841c6e5, 4d683652 and dbdeedd2 give eq 3 as the layer 6 equation with the read-back
term, eq 4 as f1, eq 6 as the instar, eq 7 as f2 and eq 8 as the outstar) describes the path: list chunk cells (cells that each stand for one whole
list) name a list, an outstar (a learning law that trains the weights leaving one cell, here from a chunk into layer 6) stores the list's item
pattern, and cueing the chunk reads the pattern back into layer 6 so that the motor side can perform it. Layer 6 is the layer that holds the
target pattern for the motor side. G08 does not simulate the read-back in its performance simulations (Figs 6 to 9), which use novel sequences
and omit the read-back term; whether the omission reaches its other simulations is unsettled (Key Discovery 12). In this RDR the store is an
offline write: it runs once, after training stops (settled, or the 40-pass cap), and is not an online gate on the learner (Scope Verification). The item pattern is written as the outstar's fixed point under the commitment
gate (Key Discovery 6; see the erratum), with eq 3's term off during the store (Key Discovery 13) and layer 6 not fed back to the field; the outstar integrating at the
print's gate and the closed loop from layer 6 to the field are not built here (lamina-uii).

### Enumerated gaps to close

#### Gap 1: the printed read-back cannot learn

The outstar (G08 eq 8) is gated by `f2(C_j)` (G08 eq 7, a sigmoid of the chunk's own activity C_j), and while a list is shown the chunk field holds C near
1e-7, so the gate is about 1e-6. At a2 = 1 the weights need 1e6 to 3.5e6 presentations; after 100 nothing replays. a2 is the outstar's rate
constant, and it is not printed (wrong, see the erratum). Separately, G08's own chunk field mixes overlapping lists: with eleven overlapping lists the list's own chunk
wins eight times, and the outstar is not competitive, so a chunk's row collects other lists' items. This RDR closes the gap by computing the
outstar's fixed point under the commitment gate instead of integrating eq 8 at the printed gate (Engineered departures 1 to 3).

#### Gap 2: nothing names one chunk per list among overlapping lists

KG14 (Kazerounian and Grossberg 2014, a second masking-field model; a masking field is a layer of cells, each standing for a group of items, that
compete through a shared pool) has a chunk field with a learner (RDR-099) that commits a chunk to a list, which means it gives the chunk the list's
identity tag (a label, here the list's index). The field was built and scored for lists of 1 to 4 items and has never been the gate of a read-back. What this RDR delivers is narrower than one
chunk per list: the learner commits at least one chunk with the list's item set to each list (1.9 to 2.2 per list on average, Key Discoveries 11
and 18), the bar cues every such chunk from the learner's tag table, and each must replay the list. Choosing among a list's chunks without the
teacher (lamina-kz3) and twins, two lists over one item set, which the draw rule excludes, are out of scope.
The bar (the pass criterion this RDR declared before any scored run: the lower end of a Wilson confidence interval for the fraction of lists replayed
exactly is at least .95; the rule is in the table "Fixed for the study" of `docs/list-store-recall/README.md`, rows Score and Stopping) asks for lists of 2 to 5.

#### Gap 3: no test of replay from a cue

No test cues a chunk with working memory empty and scores the performed order, with controls that show the replay comes from the learned weights.

## Relationship to Prior RDRs

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-093 | Origin of the kit | Built the laminar kit (reusable layer kernels and pathway terms) that every circuit here is assembled from. Cited through RDR-099, not read here. |
| RDR-094 | Origin | Ported LIST PARSE (the G08 list model) with learning frozen; its performance side is reused unchanged. |
| RDR-095 | Adjacent | Shares the kit. Its LAMINART kit records are its own. This RDR adds no kit record (see Technical Environment). |
| RDR-099 | Precedent | The learner that commits chunks to lists. Its commitment fix (lamina-nao; a bead, the project's tracked work item) is what makes one identity per list stable. It also records a phantom-item failure from eq 3's term, found only with the loop closed and working memory carried over between presentations (Gap 4); in its reset runs, from rest, "no takeoff occurs" over 50 presentations (discovery 7, lines 254-257; OR-6, lines 334-342). Key Discovery 13 is a different mechanism by the README's reading (rows growing under loop gain at full f1, not isolated by a run), and the print-gate case is unrun here. |
| RDR-100 | Precedent | Printed equations as the spec; departures are named and derived here in the same way. |

Searched `docs/rdr` for list, chunk, outstar, read-back, store and recall. RDR-099 was read in full. RDR-093, RDR-094, RDR-095 and RDR-100 are
cited here as RDR-099 and the design record cite them, and were not read for this revision. No other RDR covers the read-back.

## Context

### Background

Review of the design (T2 `lamina/design-list-store-recall`, draft 3) measured the printed read-back with a probe: with M set to its eq 8 fixed point (see the erratum)
and the chunk cued, lists of 3 to 5 items replay in exact order, and with M zeroed or an unlearned chunk cued nothing is performed. The blocker is
only that M cannot be learned at the printed gate and that G08's chunk field is not selective among overlapping lists. The design therefore takes
the chunk and its commitment from KG14 and the read-back and motor side from LIST PARSE (G08's list model, as ported to the kit).

### Technical Environment

- Java 25 and Maven through the project's wrapper. The kit is `com.hellblazer.lamina.cortical`.
- State is FP32 (32-bit floating point) throughout the kit (project CLAUDE.md, "State is FP32"). Time is kept in double and converted to step
  counts; no state variable integrates time.
- Classes used. `cortical.listparse.ListParseKitCircuit` (G08 eqs 2, 3 and 5, step 5e-5) and `ListParsePerformanceCircuit` (the motor side,
  unchanged). `cortical.kg14.Kg14Circuit` (KG14's field, step 2^-8, gains `Kg14Params.CHOSEN`, time scale `Kg14Params.TIME_SCALE` = 4 for
  eq 6). `cortical.match` supplies the learner (`SearchLearner`, `IdentityTags`). `cortical.kernel.Kernels.hill` is the kit's Hill function, which
  `ListRecall` calls in float for f1. `cortical.pathway.SparseRows` and `WeightedSum` are the weight storage and the sums the kit reads.
- A kit record (K-record) is a numbered record of one change to a kit part, required by the project CLAUDE.md for kit changes. This RDR makes no
  kit change: the store and recall are classes in `cortical.listparse` and `cortical.kg14`, and the field's extension to lists of 5 is a
  validation limit (`Kg14Params.LIST_CAP`). Nothing in a pathway, layer or term changed, so no K-record and no step-cost measurement is owed.
- Terms used below. A draw is one seeded field, one set of lists and one learner run. A block is 10 draws, a look is the stopping rule's check at
  a block's end, and the sequential z is that look's critical value, widened so that repeated looks keep the error rate (`KitSequential.zAtLooks`).
  The teacher is the signal that names the presented list by its index while the learner trains. A chunk is committed to a list when it carries that
  list's identity tag (`IdentityTags`). Held noise is the reading with interface noise on from step 0 (the harsher one). The M = 0 control cues a
  chunk with every tap of M at 1e-12; the unlearned-chunk control cues a chunk that carries no identity and whose item set no list has. The volition
  signal V_m is the signal that lets the motor side perform what layer 6 holds, and releasing it reopens the motor gate (`docs/list-store-recall/README.md`,
  review of the design). Operator splitting adds one term to the state in a separate update at each step, outside the circuit's own step. `resetfastwm`
  is RDR-099's learner variant (identity reset, fast commit, eligibility read from working memory). `f1` and `f2` are G08's signal functions
  (f1 eq 4, f2 eq 7) and `a2` is the outstar's rate (eq 8). A.2, A.3 and A.5 are sections of G08's appendix: the interface noise, the item layers' constants including the
  coupling b, and the initial weights. Fig 12b is G08's figure of the stored pattern Y at t = 35. COMPENSATED is the kit's precision mode that keeps a
  second float per weight for the rounding error, and K60 is the kit record of the outstar law that uses it. A slab is one module's state array. The identifiers `theRowIsTheFixedPointOfEq9` and `fixedPointIsEq9sLimit` keep the number 9 in their names, from before the equation numbers were fixed to the TR-08 edition; they test eq 8.
  "The review" is the probe study of the first design (T2 `lamina/design-list-store-recall`, repeated in `docs/list-store-recall/README.md`); its
  findings are numbered in that T2 record ("Review findings", 1 to 10) and are cited by number.
- The full bar is run on the lab hosts through `lab-remote` (the laptop's heavy-work wrapper, project CLAUDE.md), on the `lab-m` class (8 cores,
  16 GB). The record runs were on chas, a shared CI host, with 8 threads and Java 25.0.5, except the topdown run and run 4, which were on qwent (`topdown/host.txt`, `run4/host.txt`: "Linux Qwentescence ... WSL2"). `host.txt` is in `run1/` to `run4/` and `topdown/`; `sweep3/` has none.

## Research Findings

### Investigation

Code: `ListStore` and `ListRecall` (`cortical.listparse`), `ListRecallStudy` (kg14 test package), the protocol and levers in
`docs/list-store-recall/README.md`, and the records of the three runs and the lever sweep in that directory.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `SearchLearner`, `IdentityTags`, `WmEligibility` | Yes | A chunk carrying the presented identity is the list's chunk; eligibility from working memory forces the chunk's item set to equal the list's set. |
| `CorticalModule.state()` | Yes | The module ping-pongs (alternates between) two arrays; a reference held across steps goes stale. The review's probe held one, so its cue acted on alternate steps, about half the amplitude it nominally had. The cue here is written to the live array each step. |
| `ListParsePerformanceCircuit` | Yes | Unchanged. Y goes one way into the motor input; built over one inert chunk cell in recall. |
| `Kg14Params.LIST_CAP`, `Kg14Description` | Yes | The field accepts lists of up to 5 items; the default field's description (weights, sets, orders) is unchanged (`Kg14ListCapTest`). Not tested: that the learner commits the same chunks for lists of 1 to 4 when the field also holds the chunks of 5 (Key Discovery 9). |
| `Kernels.hill` in float | Yes | f1's half-point is 1e-6, so its cube is 1e-18, a normal float. `c^3` underflows only for c below about 2e-13, where f1 is below 1e-20; the sum never divides by zero. |

### Key Discoveries

The evidence label comes first. Verified means a run or a test in this repository showed it. Documented means a printed source or a repository
record says it. Assumed means no measurement or source settles it yet.

1. Verified (spike, `docs/list-store-recall/run1/`, rev f459fc2). In the first design, the read-back cell was LIST PARSE's eq 5 cell over the
   committed chunk's item set. Over 300 lists in 30 draws of 10, 300 of 300 were replayed in exact order. The 300 are list instances, not 300 distinct
   lists: they are 76 distinct ordered lists over 38 item sets, and 290 of the 300 recur in another draw (counted from `docs/list-store-recall/run3/draws.tsv`,
   whose lists column runs 1 and 2 share; commands in the README, "Fixed for the study"). The cause is the seeding at `ListRecallStudy.java` 52-53,
   `new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17)`, so that adjacent seeds give overlapping list streams (the shift mechanism is inferred, not
   read here). The field and the learner also come from the draw's seed, so each repeat is a new trial on a new field, and the Wilson interval treats list
   instances on distinct fields as independent. Bead lamina-lja reran the bar on hashed list seeds as run 4, which met it on 221 distinct lists (Key Discovery 18). The Wilson interval (a confidence
   interval for a proportion) is [.959, 1.000] at the sequential z of 3.582, and the rule stopped at block 3 of at most 10. Blocks 1 and 2 had
   not decided. Both controls performed nothing.
2. Verified (spike, `docs/list-store-recall/run2/`, rev 92ee7eb). In the revised design, KG14's committed chunk cell drives the read-back.
   Same draws, same protocol: 300 of 300 exact, the same interval, stopped at block 3, and every draw had all 10 lists exact. The lists are the same 76 distinct lists as in Key Discovery 1, with the same independence caveat (lamina-lja). The M = 0 control
   performed nothing in every cue. The unlearned chunk performed nothing in all 30 draws. Held noise (noise from step 0, the harsher reading)
   also replayed 300 of 300.
3. Verified (spike, `docs/list-store-recall/run3/`, rev 639fe00, which contains the FP32 change 823144f). The same bar with the store and recall
   in float gives the same result: 300 of 300, the same interval, stopped at block 3, held noise 300 of 300, no control performed. These are the same 300 instances, 76 distinct lists over 38 item sets (Key Discovery 1; lamina-lja). The per-draw
   record `draws.tsv` of run 3 matches run 2 in every column of every draw, so the move to float changed no committed chunk, no recognition
   and no replay.
4. Verified (spike, `docs/list-store-recall/sweep3/sweep.out`, seeds 11 to 18, run before the scored run). With the cue held 15 units and
   other levers at the declared values, the cue input I from 1e-5 to 100 replays all 80 lists. Holding the cue 2, 5 or 40 units also replays
   all 80. The gate window (presentation 0 to 5L, or presentation and 5 units of rest) and the noise (.015 or .03) replay all 80. The step of
   the recall run (1000 or 2000 per unit) replays all 80. The earlier sweep in `README.md` replays none at I = 1e-9. Every M = 0 cue and every
   unlearned chunk performed nothing in the sweep.
5. Verified (spike, `sweep3/sweep.out`). b, the coupling that holds the read-back in the X-Y loop, at .7 (the A.3 prose) replays 80 of 80 lists. At .2 (Table
   3) it replays 44 of 80. The choice of .7 is also supported by Fig 12b: at t = 35, Y matches the figure to .018 at .7 and misses it by more than
   .3 at .2 (`docs/masking-field/listparse-2008-port.md`).
6. Verified (spike, `ListStoreTest.theRowIsTheFixedPointOfEq9`). Eq 8 integrated explicitly over many presentations at two small values of a2
   reaches the row that `ListStore` sets directly, to within 4e-3. So the fixed point does not depend on a2, and the direct setting is a valid
   stand-in for the integration (wrong, see the erratum). Both runs have eq 3's term off, so Y does not depend on M. With the term on at full f1 the stand-in does not hold (Key
   Discovery 13); at the print's gate (f1 near 1e-3) it was not run.
7. Verified (spike, `ListStoreTest.theFloatRunningMeanIsTheDoubleTimeAverage`, commit 823144f). A plain float running mean of Y drifted: its
   increments were a few ulps of the row (an ulp is the gap between adjacent floats), rounded one way at each step, and the mean landed 3e-5
   of its value from the double average over 200,000 open steps. The Kahan-compensated update agrees with the double average to 1e-5 of the
   largest tap.
8. Verified (spike, `ListStoreTest.theStepsOfStoreAndRecallAllocateNothing`, commit 823144f). The bytes the thread allocates in `ListStore`'s
   fixed-point loop and in `ListRecall.run` are the same at two step sizes, and the test fails on an injected allocation in either loop.
9. Verified for the field's description (`Kg14ListCapTest`, `Kg14BitIdentityTest`). The change that extends KG14's field to lists of 5 is a validation
   limit and an overload, and it leaves the default field as it was. At n = 6, `Kg14Description.seeded(6, 3, CHOSEN)` and the same call with
   `MAX_LIST` give equal weights, sets and orders over 516 chunks; at n = 5 the first 205 chunks of the field of 5 have the sets and weights of
   the field of 1 to 4 (`Kg14ListCapTest`); and the default 5-item field's kit trajectory digest is unchanged (`Kg14BitIdentityTest`, pinned
   before the change). Not tested: that the learner commits the same chunks for lists of 1 to 4 when the field also holds the chunks of 5. Every
   draw of the bar runs on the field of 1 to 5.
10. Verified (spike, runs 1 to 3). Recognition is a separate question from replay:
    with no teacher and no search, the frozen field picks a chunk that carries the list's identity for 269 of 300 lists (run 4, on other lists: 250 of 300). The misses are an
    untagged same-set sibling winning the plain readout, a property of the learner on a partly trained field (bead lamina-kz3). Recall does
    not depend on this recognition, because the cue names the chunk.
11. Verified (census of all 30 rows of `docs/list-store-recall/run3/draws.tsv`; runs 1 and 2 give the same ranges). The learner commits one or
    more chunks of the right item set to each list. Training settled in 5 to 33 passes per draw at 6 items (1,236 chunks), against a cap of 40
    (`ListRecallStudy.MAX_PASSES`); no draw reached the cap, and the count includes the 3 quiet passes the settling rule needs
    (`ListRecallStudy.train`). The draws committed 14 to 40 chunks per draw of 10 lists, 650 in all over the 300 lists, so a list has 2.2 committed
    chunks on average. `draws.tsv` records chunks per draw and not per list, so no record here gives the per-list range or the reason a list has more
    than one (that an untagged sibling of the same item set takes the same identity is inferred, not read). A list is exact only when every one of
    its committed chunks replays it.
12. Documented (source search, T3 `9841c6e5` as quoted in RDR-099). G08 says, of its simulations, that "in all simulated tasks (Figures 6-9),
    the sequences are novel ... and the term is omitted". Figs 6 to 9 are performance simulations, not a store. A later T3 report (`882a5116`,
    dated 2026-11-01) reads the printed text as switching the readout term off in every simulation. The two readings differ in scope. This RDR
    uses the narrower one, and states that the difference is unsettled (Critical Assumption 9, Engineered departure 3). RDR-099 (OR-6, lines 334-342)
    makes the same distinction.
13. Verified (spike, `docs/list-store-recall/topdown/`, rev 5fa195e plus the study lever of `ListStore.learnTopDown`, seeds 11 to 18, 80 lists).
    With eq 3's top-down term on during the store, fed by the committed chunk cell's f1 and the chunk's current row, the learned rows are
    not those of the default path. The declared tolerance was a difference of at most 1e-2 of the largest tap and replay unchanged. The largest tap
    difference was .80 to .87 against a largest tap of .23 to .32, 2.7 to 3.5 times the largest tap, in all 80 lists; after the first presentation alone it was
    1.98e-2 to 4.13e-2 of the largest tap. Taps of items not on the list rose from the 1e-12 floor to about .86. Exact replay fell from 80 of 80 to
    0 of 80, and held noise from 80 of 80 to 0 of 80. The M = 0 control and the unlearned chunk performed nothing in either reading. The default
    path is unchanged: the bar's first three draws on this revision match `run3/draws.tsv`. The feed was f1 at its saturated value (at least
    .999999) from the first step, so the term was at full strength, and the rows were iterated over 11 to 15 presentations until they settled;
    KG14's own trajectory during a presentation and the print's gate (f1 near 1e-3) were not run, and replay from the first-pass rows (which
    differ by 1.98e-2 to 4.13e-2 of the largest tap) was not scored. The optional checks that would cover these were not run. The mechanism is
    not isolated by a separate run (README, "Result of the check"). RDR-099 found a phantom item written into layer 6 by uniform M through eq 3's
    term ([RDR-099](RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md), Gap 4, lines 95-103), but only with working memory carried over
    between presentations. In its reset runs, from rest, "no takeoff occurs" over 50 presentations (discovery 7, lines 254-257), and OR-6 (lines
    334-342) did not expect the term's reading "to decide the outcome" there. Those runs are at the print's own gate (peak C under 2.5e-7,
    `docs/masking-field/listparse-selectivity.md`, "Repeated presentation, naive weights"), the case not run here. So the failure measured here is
    a different mechanism from RDR-099's, and RDR-099's reset result bears on the unrun print-gate case, where it found no takeoff.
    Note, 2026-12-25: the print's gate has since been run, and replay holds there; see "Note, 2026-12-25" below.
14. Verified (spike, `docs/list-store-recall/spikes/a7-cue-form/`, commit 9765792, seeds 11 to 18, 80 lists). The form of the cue's input does
    not decide the result. Three forms were run: the shunted cue of the design, `4 dc/dt += (1 - c) I`; an additive cue, `4 dc/dt += I`; and the
    shunted cue together with eq 6's off-surround term `E (c_K + F) L I` applied to every other chunk. All three give the same exact count in every
    draw at every cue size: 0 of 80 up to I = 3e-7, 44 of 80 at 1e-6, 80 of 80 from 3e-6 to 100 (held noise 30, 79 and 80 of 80 at the last three
    sizes). The forms do change c: at I = 1 the additive cue lifts the cued cell to .973 against .957, and the off-surround form drives the other
    chunks to -9.7 against -2.8. Replay does not see this, because f1 of eq 4 is saturated for any c above 1e-5. A form that divides the cue's own
    drive by the cell's off-surround was not run.
15. Verified (spike, `docs/list-store-recall/spikes/a8-splitting/`, commit 7bb6360, seeds 11 to 18, 139 chunks cued per readout). Adding eq 3's
    read-back term to layer 6 by splitting, as recall does, and adding it inside layer 6's own Euler step give the same performed sequence for
    every chunk, in the M, M = 0 and held-noise readouts, at 2000 and at 4000 steps per unit. Layer 6 differs by at most 3.2e-5 at the declared
    step and 1.6e-5 at half the step, so the difference is first order in dt. The circuit's own step error is larger: 9.5e-4 between dt and dt/2 in
    either variant. A reference integration at a much finer step was not run.
16. Verified (spike, `docs/list-store-recall/spikes/a10-carry-over/`, commit 4fed004, seeds 11 to 18, 80 lists). Each store presentation must
    start from rest. With working memory and the chunk layer carried over from the previous presentation, 8 of 80 lists replay exactly: the first
    list of each draw, which starts from rest either way. The other 72 rows differ from the from-rest rows by 1.03 to 2.17 times the largest tap;
    71 of them perform an item that is not on the list, as when `[5, 2, 0]` performs `[2, 5, 3, 0, 4]`. The X-Y loop at b = .7 keeps earlier items,
    so the time average of Y includes them. This is the failure of RDR-099's Gap 4, here with eq 3's term off. The learner with carry-over and the
    print's gate with the term on were not run.
17. Refuted in part (spike, `docs/list-store-recall/spikes/a11-field-n7/`, commit 9abd46c, seeds 11 to 18, 80 lists). At n = 7 items (3,619 chunks)
    replay holds and the learner's settling does not. All 80 lists replay exactly, with held noise too, and neither control performs. But 3 of 8
    draws reach the cap of 40 passes without settling, against a declared limit of 1; they commit 59 to 79 chunks, against 21 to 35 in the five
    draws that settle in 8 to 16 passes, and every committed chunk replays its list. Why the learner does not settle is not examined: the settling
    rule may be too strict for the larger field, or the learner may commit sibling chunks without end. The declared bar was not run at n = 7. At
    n = 8 (8,800 chunks) no draw finished in 2 h 14 min on 8 threads; the run was stopped and there is no record (`a11-field-n8/`, commit 36cfcb8).
18. Verified (spike, `docs/list-store-recall/run4/`, commits a6d61b3 and 69ffc76, rev d88fdbd). Run 4 repeats the bar after bead lamina-lja hashed
    the list seed (commit 7ab218d, `new SplittableRandom(new SplittableRandom(seed).nextLong())`). The protocol, circuit and seeds 100 to 129 are
    unchanged. 300 of 300 lists replay exactly, [.959, 1.000] at z 3.582, met at block 3; held noise 300 of 300; neither control performs; no draw
    is unsettled, with 5 to 37 passes of 40. The 300 lists are now 221 distinct ordered lists over 55 item sets, about the 223 that independent
    draws give on average (only 30 ordered lists of 2 items exist). This closes the repeated-list caveat of Key Discoveries 1 to 3. Runs 1 to 3,
    the sweep, the top-down record and the spikes of Key Discoveries 14 to 17 were made on the earlier seeding, so reproducing them needs the
    revision each was made at.

### Critical Assumptions

Each assumption is one of three kinds. A verified assumption (`[x]`) is confirmed by a run, a test or a source reading named in its line. An
assumed one (`[ ]`) is not measured here; it is stated so that a reader can see the limit of the result. A refuted one (`[!]`) was measured and
found false. The assumptions are numbered 1 to 12 in the order below, and every other part of this RDR, the README and the code comments cite
them by that number.

- [x] 1. The row is the fixed point of eq 8 under the gate, with eq 3's term off so that Y does not depend on M, and the direct setting in
  `ListStore` is that fixed point (see the erratum: at a2 = 1 it is not). **Status**: Verified (Key Discovery 6). **Method**: Spike (`ListStoreTest.theRowIsTheFixedPointOfEq9`).
- [x] 2. The change that extends KG14's field to lists of 5 leaves the default field's description as it was, and the first 205 chunks of the field
  of 5 at n = 5 have the weights of the field of 1 to 4. **Status**: Verified (Key Discovery 9). That the learner's commitments for lists of 1
  to 4 are unchanged on the extended field is not tested. **Method**: Source Search (`Kg14ListCapTest`, `Kg14BitIdentityTest`).
- [x] 3. The bar's result holds on the field of 6 items, with 10 lists per draw, lists of 2 to 5, and the declared learner. **Status**: Verified
  (Key Discoveries 1 to 3 and 18). **Method**: Spike (runs 1 to 4).
- [x] 4. The float store and recall give the double store's result. **Status**: Verified (Key Discoveries 3, 7 and 8). **Method**: Spike (run 3;
  `theFloatRunningMeanIsTheDoubleTimeAverage`; the allocation test).
- [x] 5. The cue's plateau is wide enough to be declared without tuning inside it. **Status**: Verified (Key Discovery 4). **Method**: Spike
  (`sweep3/sweep.out`, seeds 11 to 18, not among the bar's seeds).
- [x] 6. b = .7 is the coupling that holds the read-back. **Status**: Verified (Key Discovery 5). **Method**: Spike (sweep; Fig 12b check in
  `listparse-2008-port.md`).
- [x] 7. The cue enters KG14's eq 6 as an external input, `4 dc/dt += (1 - c) I`, added by operator splitting. **Status**: Verified (Key
  Discovery 14). The print has no input slot in eq 5 and none that this design adds to eq 6, so the form is an engineered reading; an additive
  cue and an off-surround-gated cue give the same replay and the same weak-cue edge. **Method**: Spike (`spikes/a7-cue-form/`).
- [x] 8. Eq 3's read-back term enters layer 6's shunting drive as `Y_i += dt (1 - Y_i) Σ_j f1(c_j) M_ji`, by splitting at each step. **Status**:
  Verified (Key Discovery 15) against the same drive inside layer 6's Euler step; a finer reference integration was not run. **Method**: Spike
  (`spikes/a8-splitting/`).
- [!] 9. Omitting eq 3's top-down term while a list is learned (the reading of G08's "novel sequences" sentence, Key Discovery 12) leaves the learned
  rows unchanged for the lists here. **Status**: Refuted (Key Discovery 13), in this regime: the feed was f1 of at least .999999 from step 0,
  the rows were iterated over 11 to 15 presentations until they settled, and with the term on the rows differ by 2.7 to 3.5 times the largest tap in
  all 80 lists and replay is 0 of 80. Not run: the print's gate (f1 near 1e-3); KG14's own f1 trajectory during a presentation; replay from the
  first-pass rows, which differ from the default rows by 1.98e-2 to 4.13e-2 of the largest tap. The optional checks for these were not run.
  RDR-099 found no takeoff in reset runs from rest (discovery 7, OR-6) and a phantom-item takeoff only with carry-over (Gap 4); the failure
  measured here is a different mechanism, which the run does not isolate. The design stands on
  the omission as an engineered departure (Engineered departures, 3), not as a neutral reading. **Method**: Spike
  (`docs/list-store-recall/topdown/`).
- [x] 10. Rest between learning presentations, from rest, is needed for this circuit. **Status**: Verified (Key Discovery 16): with carry-over,
  8 of 80 lists replay. **Method**: Spike (`spikes/a10-carry-over/`).
- [!] 11. The result holds beyond the field of 6 items and 10 lists per draw, and for lists of 5 on fields larger than n = 6. **Status**: Refuted
  in part (Key Discovery 17). At n = 7 every list replays, but 3 of 8 draws do not settle within the cap; n = 8 did not finish. The bar's claim
  stays at n = 6. **Method**: Spike (`spikes/a11-field-n7/`, `spikes/a11-field-n8/`).
- [x] 12. The field's gains, calibrated on lists of up to 4 items, serve lists of 5 at n = 6. **Status**: Verified (the bar's lists of 5 are exact in
  runs 2 and 3). Any other n is assumption 11. **Method**: Spike.

## Proposed Solution

### Approach

Three parts, each a class or an existing circuit.

1. Chunking. KG14's field over every ordered list of 1 to 5 of n items with RDR-099's learner. A chunk that carries a list's committed identity
   is that list's chunk.
2. Read-back. `ListStore`: an outstar row M per committed KG14 chunk, indexed by the chunk's id. Rows are written once, after training stops (settled, or the 40-pass cap),
   from its final tag table: for each list, each chunk that carries the list's identity gets a row, set to eq 8's fixed point over a presentation of
   the list with that chunk's gate (its commitment) open (see the erratum). A chunk that does not carry the identity is not touched. The store is not an online
   gate: it does not run while the learner runs, and a row is not updated if the learner later moves a tag (Scope Verification).
3. Recall. `ListRecall` runs KG14's field with no item input and cues one chunk cell with an external input. The cell's own activity, through f1
   (eq 4), drives eq 3's term into layer 6 with the rows of `ListStore`, indexed by KG14 chunk id. No item set is mapped to a cell. The motor side,
   unchanged, performs what layer 6 holds.

### Technical Design

The equations below are the ones the code runs. G08 and KG14 are cited by equation number. Where a term is not printed, the text says so.

The chunk field. KG14's field (`Kg14Params.CHOSEN` gains, printed pool) carries one cell per ordered list of 1 to 5 of the n items. Here n = 6, which
gives 1,236 chunks. The learner (`SearchLearner`, resetfastwm variant) gives each chunk a commitment. A chunk is committed to a list when it carries
that list's identity tag, and the tag is what `IdentityTags` records. The learner's trial rules are RDR-099's (OR-1 and OR-2 there).

The read-back store. For a list L presented alone, with the top-down term of G08 eq 3 omitted, the item layers run G08 eqs 2 and 3, and the
outstar of G08 eq 8 is

    dM_ji/dt = a2 · g_j · (Y_i − M_ji)

where j is the committed chunk, i the item, and g_j the gate. G08 prints g_j = f2(C_j), with f2 a Hill-type function of half-point 1e-5 (G08 eq 7). Here
g_j is 1 while the presentation's window W is open and 0 otherwise, and the gate is the chunk's commitment instead of f2 (departure 1). Over the
window, the repeated-presentation limit of eq 8 is the time average (wrong at a2 = 1, see the erratum)

    M*_ji = ∫_W g_j Y_i dt / ∫_W g_j dt

which does not depend on a2 (departure 2 and Key Discovery 6) (wrong, see the erratum). This holds because Y does not depend on M, which is the case while eq 3's term
is off at store time (departure 3). With the term on, Y depends on M, the time average is no longer the limit of eq 8, and the row has to be
iterated, as `ListStore.learnTopDown` does. At full f1 the iterated rows move by 2.7 to 3.5 times the largest tap (Key Discovery 13); at the print's gate
(f1 near 1e-3) this was not run. `ListStore` sets the row to M* from one presentation. The vector form is one
update per item, `M_i += rate (Y_i − M_i)`, with rate 1/k on the k-th open step, which is a running mean. A row is replaced when its chunk is
learned again: `ListStore.put` (lines 145-159) replaces silently when the item set is the same, whatever the order, and refuses another item set.
Rows are indexed by KG14 chunk id, so an unlearned chunk's row stays at its initial weight, .001 (A.5).

The recall circuit. KG14's field runs with no item input. Its cued chunk cell receives an external excitatory input I, added to eq 6 as
`4 dc_J/dt += (1 − c_J) I` (Critical Assumption 7), held from 0 to 15 time units, with I = 1. KG14's chunk cell is bistable (eq 6's
self-excitation): a cue that takes c past about 1e-3 takes it to .958 within 10 units, and it holds there after the cue is released (the cue held 2,
5, 15 and 40 units all replay 80 of 80; `docs/list-store-recall/README.md`, "Before the study: the levers", the cue-held row and the two paragraphs
after the table). `ListStoreTest.theCuedChunkCellHoldsAfterTheCueIsReleased` exercises the hold on one field (n = 6, seed 3, 1000 steps per unit):
c is .9583 at the release and .9577 95 units later. Each step, the kit's Hill function gives
f1(c_j) = c_j³ / (h³ + c_j³) with h = 1e-6 (G08 eq 4), and eq 3's read-back term is added to layer 6 by splitting:

    Y_i += dt · (1 − Y_i) · Σ_j f1(c_j) · M_ji

The sum runs over the chunks with c_j > 0, and the rows are the rows of `ListStore` indexed by KG14 chunk. The volition signal V_m rises at time 10
and is held to the end of the run, because releasing it reloads the performance buffer from layer 6 and gives an extra performance (review finding 6). The interface noise
of A.2 is a draw of standard deviation .015 per item. It enters 5 time units after V_m rises. The motor side is `ListParsePerformanceCircuit`,
unchanged, built over one inert chunk cell with no top-down term; the read-back enters only through the splitting above. Layer 6 does not feed
KG14's field back, so one run of the field serves every readout (M, M = 0 and the held-noise reading). `ListStoreTest.theFieldDoesNotDependOnLayer6`
guards that premise (Scope Verification).

Scoring. A list is exact when each of its committed chunks, cued alone, performs exactly the list: same items, same order, nothing else. The
unit of the bar is a list. The protocol is in `docs/list-store-recall/README.md`, table "Fixed for the study".

#### State in FP32

The store and recall use FP32 throughout, all in `cortical.listparse`. Before the change the loops used double.

- f1 is `Kernels.hill(c, 3, f1Cube)`, the kit's Hill function in float, the same call the performance signal makes. No special handling was needed
  for the small half-point (Technical Environment).
- The read-back drive `Σ_j f1(c_j) M_ji` accumulates in float and enters layer 6 by splitting at the step.
- The outstar update carries a Kahan compensation: a second float per item holds the rounding error of the first, so the exact value is the
  pair's sum. This is the compensated add the kit's outstar uses in COMPENSATED mode (K60). A plain float update drifts (Key Discovery 7).
- Time stays double where it is time: the window bounds, the cue and run lengths, converted to step counts in double. The step index is a long.
- Nothing allocates in a step. The buffers of a run are allocated once per call, before the loop (Key Discovery 8).

The vector outstar stays in `cortical.listparse`. The kit's `OutstarLaw` binds a law to a circuit's slabs and gates it by the chunk's own
activity, and this store's gate is 1 over a window with a Y from another circuit. The kit class does not fit without a kit change, and no second
circuit needs the form yet, so no K-record is written for it.

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Chunk and commitment | `SearchLearner`, `IdentityTags` | Reuse. |
| Field of lists of 5 | `Kg14Description` | Extend: validation limit `Kg14Params.LIST_CAP` and `of`/`seeded` overloads; the default field is unchanged. |
| Outstar row | `OutstarLaw` (K60) | Not used. Its gate is f2 of the cell's own activity, and a2 is unprinted (wrong, see the erratum). `ListStore` computes the fixed point in its own loop. |
| Recall field | `Kg14Circuit` (frozen) | Reuse, no kit change. |
| Replay | `ListParsePerformanceCircuit` | Reuse, motor side unchanged; eq 3's term is added by splitting. |
| Study lever: eq 3's term on during store | `ListStore.learnTopDown`, `ListRecall.cuedF1` | New, off by default, no kit change. Used by `ListRecallStudy topdown` (`run.sh <tag> 8 topdown`). `ListStoreTest.theTopDownLeverIsTheDefaultPathAtZeroAndChangesTheRowAtOne` is its test. |
| Open-loop guard | `ListRecall.run` (package-private overload with a `FieldTrace`) | New, null in every study. `ListStoreTest.theFieldDoesNotDependOnLayer6`. |

No kit change, so no K-record and no step-cost measurement. The FP32 change stays inside `cortical.listparse` and is no K-record either.

### Engineered departures

Each departure is a reading or a choice the printed model does not give. Each is stated so that a reader can check it against the code.

1. The outstar's gate is KG14's commitment, not `f2(C_j)` (Gap 1). At the printed gate, C near 1e-7 and f2 near 1e-6, eq 8 needs 1e6 to 3.5e6
   presentations and learns nothing in 100, and LIST PARSE's own field mixes overlapping lists.
2. M is set to eq 8's fixed point under the gate over the window, from one presentation. a2 is not printed, and the fixed point does not depend on it (wrong, see the erratum).
   The one-shot setting is eq 8's fixed point while Y does not depend on M (see the erratum), which is the case with eq 3's term off (Technical Design; departure 3). With the
   term on at full f1 it fails (Key Discovery 13); at the print's gate it was not run.
3. The presentation that teaches M omits the top-down term. G08 omits it in Figs 6 to 9, which are performance simulations on novel sequences and
   not a store; whether it omits it elsewhere is unsettled (Key Discovery 12), so G08 is no authority for a store here and the omission is this design's
   choice. Every presentation starts from rest, which keeps working-memory carry-over out of the next presentation (Critical Assumption 10, verified in Key Discovery 16). With the
   term off no learned row can enter Y: `ListStore.fixedPoint` builds a fresh circuit and calls `circuit.reset()` on each call
   (`ListStore.java` lines 177-179), and the route by which a row enters Y, `y[items + i] += dt * (1f - y[items + i]) * f1 * row[i]` (line 201),
   exists only under `learnTopDown`. The omission is not neutral: with the
   term on, fed by f1 of at least .999999 from step 0 and the rows iterated over 11 to 15 presentations, the rows differ by 2.7 to 3.5 times the
   largest tap and replay is 0 of 80 (Key Discovery 13). Not run: the print's gate (f1 near 1e-3), KG14's own f1 trajectory during a presentation, and
   replay from first-pass rows (which differ by 1.98e-2 to 4.13e-2 of the largest tap); the optional checks were not run. RDR-099 found no takeoff
   in reset runs from rest ("no takeoff occurs", discovery 7, OR-6) and a phantom-item takeoff only with carry-over
   ([Gap 4](RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md#gap-4-when-learning-does-move-a-wrong-superset-wins)); the failure
   measured here is a different mechanism, and the print-gate case is unrun. Departures 1 to 3 depend on one another: departure 1 holds the chunk's gate fully open over the window, and departure 2's one-shot fixed
   point holds because Y does not depend on M, which is the case with the term off; with the term on at full f1 it fails (Key Discovery 13), and at the print's
   gate it was not run.
4. The cue is an external input applied by splitting, because eq 5 has no input slot. The form of the input is Critical Assumption 7; three forms give the same replay (Key Discovery 14).
5. Eq 3's term is added to layer 6 by operator splitting, with the KG14 chunk cell's activity as the argument of f1. LIST PARSE's own chunk layer
   is not used in recall. The cell that learned a row is the cell that reads it. The first design used the other route and is in Alternatives
   Considered (Alternative 6).
6. KG14's field is extended to lists of 5. The print has none, and the chosen gains were calibrated on lists of up to 4 (Critical Assumption 12).

### Decision Rationale

The G08 field cannot serve as the chunk field: at the printed gate its outstar learns nothing in 100 presentations, and its overlapping lists
collect each other's items (Gap 1). KG14's field learns exact chunks, with its learner's commitment naming one chunk per list. That commitment is the
gate the outstar needs. The read-back and the motor side come from LIST PARSE, because G08 specifies them and they are measured to replay. The
design takes each part from the model that specifies it. The alternatives are in the next section. The three fixes that let the design run are
departures 1 to 3 above: the gate, the fixed point (see the erratum), and the omission of eq 3's term while a list is stored. The omission is load-bearing at full f1, not a
neutral reading: with the term on, fed by f1 of at least .999999 from step 0 and the rows iterated over 11 to 15 presentations, the rows differ from
the default rows by 2.7 to 3.5 times the largest tap and replay is 0 of 80 (Key Discovery 13). The print's gate was not run.
The compensated float is an implementation choice under "State in FP32", not a departure from the print.

## Alternatives Considered

### Alternative 1: G08's chunk field and printed gate

**Description**: Keep G08's chunk field and eq 8 with the printed gate f2(C_j), and learn the read-back on that field.

**Pros**:

- Follows the printed model exactly; no departure from print.
- The G08 field and its learning law are already on the kit (`ListParseKitCircuit`).

**Cons**:

- At the printed gate the outstar needs 1e6 to 3.5e6 presentations, and after 100 nothing replays (Gap 1).
- G08's field mixes overlapping lists: with eleven overlapping lists, the own chunk wins eight times, and a chunk's row collects other lists' items
  (Gap 1).

**Reason for rejection**: The printed gate does not learn at the activity G08's own circuit reaches, and the field does not select one chunk
per list. Both are measured in the review of the design (T2 `lamina/design-list-store-recall`, findings 2 to 4).

### Alternative 2: integrate eq 8 explicitly at a large a2

**Description**: Keep eq 8 with the printed gate and integrate it over many presentations at a large a2, so that M reaches its limit by
integration instead of by the direct fixed point.

**Pros**:

- No departure from print beyond a2, which is set by the user.
- Needs no fixed-point derivation.

**Cons**:

- The limit is the same fixed point while eq 3's term is off, so that Y does not depend on M (see the erratum: at a2 = 1 it is not the same row) (with the term on at full f1 it is not; Key Discovery 13), and
  the integration needs 1e5 to 1e6 times the steps (review of the design, finding 2).
- a2 is unprinted, so the choice of its value is free, and the result would depend on it through the transient (wrong, see the erratum: a2 = 1 is printed, and the result depends on it through more than the transient).

**Reason for rejection**: With the term off, the fixed point does not depend on a2 (Key Discovery 6) (wrong, see the erratum), so integration buys the same M at a large cost (wrong, see the erratum: at the printed a2 = 1 it buys a different M), and the
choice of a2 would be a fitted number (wrong, see the erratum: a2 = 1 is printed). The explicit integration is kept as a check (`ListStore.fixedPointIsEq9sLimit`).

### Alternative 3: the kit's OutstarLaw for the read-back

**Description**: Use the kit's existing `OutstarLaw` (K60) for the row, instead of a loop in `ListStore`.

**Pros**:

- Reuses a kit class and its compensated add.
- Keeps every learning law on one code path.

**Cons**:

- Its gate is f2 of the cell's own activity, which is the gate that does not learn (Gap 1). A kit change would be needed to take the gate from the
  commitment, with a K-record and a step-cost measurement.
- The read-back's Y comes from another circuit, so the law would need to read across two circuits.

**Reason for rejection**: The gate must come from the commitment, and the kit's law does not take that gate without a kit change. No second circuit
needs the form, so the change is not owed yet. The loop stays in `cortical.listparse` (Existing Infrastructure Audit).

### Alternative 4: a plain float running mean

**Description**: Accumulate the time average in plain float with no compensation.

**Pros**:

- The simplest update: one float per item, no second array.

**Cons**:

- The mean drifts: the increments are rounded one way at each step, and the mean landed 3e-5 of its value from the double average over 200,000
  open steps (Key Discovery 7).

**Reason for rejection**: The drift is larger than the test's tolerance of 1e-5 of the largest tap, and the drift would enter every row. The
compensated add costs one float per item.

### Alternative 5: a double master copy of the weights

**Description**: Keep a double-precision copy of each weight as the master and round to float for the kernel.

**Pros**:

- Holds every increment without a compensation scheme.

**Cons**:

- Departs from the project rule "State is FP32", and needs a 64-bit type on every back end (RDR-099, Decision Rationale, Q1).

**Reason for rejection**: The project rule and portability. The compensated float keeps both (Key Discovery 7).

### Alternative 6: LIST PARSE's eq 5 cell over the committed chunk's item set

**Description**: The first design. Read the row out of LIST PARSE's own chunk cell, the eq 5 cell over the item set of the committed KG14 chunk,
cued at 2 times 2 m_J (a gain set against the cell's m_J, its masking normalizer).

**Pros**:

- Run 1 met the bar: 300 of 300 exact, the same interval as run 2 (Key Discovery 1).
- Uses the printed chunk cell, with no departure in the cue's target.

**Cons**:

- The cue had a narrow plateau. Its lower edge was .75 times 2 m_J, and at .5 the replay fell to 44 of 80 (`docs/list-store-recall/README.md`,
  "Result of the first design").
- The cell that reads a row was not the cell that learned it. The design had to map each committed item set to a cell (LIST PARSE's cell), which is
  a lookup the printed model does not give.

**Reason for rejection**: Replaced by the revised design, which drives KG14's own committed chunk cell. Both designs met the bar. The revised design
has no item-set lookup and a cue plateau from 1e-5 to 100 (Key Discovery 4). Run 1 stays in the record as the superseded design.

### Briefly Rejected

- **Cueing the chunk the frozen field picks**: not every list is recognized by the frozen field on a partly trained field (269 of 300 in runs 1 to 3, 250 of 300 in run 4, Key
  Discovery 10). That is a question about recognition, not replay, and the bar cues the committed chunk.
- **Prefix completion (cue with a prefix of the list)**: the second test in design decision D3 of the T2 record (D3: a direct chunk cue is the bar, prefix completion second). It is not built and is not part
  of this bar.

## Trade-offs

### Consequences

- The circuit learns and replays lists from a chunk cue, with working memory empty. Recognition (list in, chunk out) is the learner's, and is weaker
  than replay on a partly trained field.
- A list can have several committed chunks, and the score requires every one to replay it.
- A row is replaced when its chunk is learned again, so one chunk holds one list. Relearning a chunk with another item set is refused; with the same
  item set in another order it is replaced without notice (`ListStore.put`), which the study cannot reach: a chunk carries one tag, and `learnStore` learns each chunk once (`ListRecallStudy.java` lines 206-229).
- The rows were learned with eq 3's term off. Turning the term on during the store, at full f1, gave rows under which 0 of 80 lists replay exactly (Key
  Discovery 13); at the print's gate it was not run.
- The bar is measured on n = 6 items. At n = 7 replay holds on the calibration seeds, but the learner does not settle in 3 of 8 draws, and n = 8
  did not finish (Critical Assumption 11, Key Discovery 17).
- The store and recall run in float with no measured change in result (Key Discovery 3), and the step loops allocate nothing (Key Discovery 8).
- The store's gate is the learner's commitment. Any change to the learner changes which chunk learns a list, and so changes the bar. The bar must be
  rerun after such a change (Day 2 Operations).

### Risks and Mitigations

- **Risk**: Lists of 5 lie outside KG14's calibrated range. **Mitigation**: The study counts a list with no committed chunk as a miss, and the bar's
  lists of 5 are exact (Critical Assumption 12).
- **Risk**: Lists of one draw share a field, so the interval over lists is narrower than the draw-to-draw spread supports. The 300 scored lists are also
  76 distinct ordered lists over 38 item sets, 290 of them recurring in another draw, from the list seeding at `ListRecallStudy.java` 52-53; the Wilson
  interval treats list instances on distinct fields as independent. **Mitigation**: none that narrows the interval. The bar is declared over lists, so it is a
  within-field bar. The draws with every list exact are reported beside it (30 of 30 in runs 2 to 4); taken as 30 independent trials, 30 of 30 gives
  a Wilson lower bound of .70 at the same z of 3.582, under the .95 the bar asks of lists. The repeated lists were removed by run 4 (Key Discovery 18),
  which met the bar on 221 distinct lists.
- **Risk**: The bar's result depends on the teacher naming each list by its index, and recognition without a teacher is weaker. **Mitigation**: The
  frozen-field recognition (269 of 300 in runs 1 to 3, 250 of 300 in run 4) is reported beside the bar, not counted in it, and its gap is tracked as lamina-kz3.
- **Risk**: The rows were learned with eq 3's term off, and with the term on at full f1 they replay no list exactly (Key Discovery 13). **Mitigation**: The term that matters is the one `learnTopDown` adds to layer 6 at each step, and `learn` never adds it: it
  passes a null feed (`ListStore.java` line 172, `fixedPoint(list, window, stepsPerUnit, null, null)`). `withTopDown(false)` (line 177) only switches off
  the circuit's own chunk term, which is negligible here (C near 1e-7, Gap 1; inferred, not measured for the store circuit). The reduced bar in the default suite (`ListRecallStudyTest.reducedBar`) scores
  replay from `learn`'s rows; that it would fail if the term were turned on is inferred, not mutation-tested. The default path matched `run3/draws.tsv` on the
  bar's first 3 draws at the revision of the top-down run (`topdown/offcheck`). Learning-time top-down in the modulatory ART-matching form is lamina-uii,
  and its rows would need their own bar (Scope Verification).
- **Risk**: The bar is outside CI, so a change can break it without a failing build. **Mitigation**: Day 2 Operations names the default-suite tests
  that protect the bar's parts, and the run that protects the full bar.

### Failure Modes

- A cue too weak to bring the cued cell's c to about 1e-6 (f1's half-point) reads nothing back: a cue of I = 1e-9 held 15 units replays 0 of 80
  lists, and I = 1e-5 replays all 80 (`docs/list-store-recall/README.md`, lever table and the paragraph after it;
  `ListStoreTest.aWeakCueReadsNothingBack`). The edge is c reaching 1e-6 within the hold. Once c is past about 1e-3 the cell holds after release
  (Technical Design), and holding the cue 2 units (I = 1) replays 80 of 80.
- A store written with eq 3's term on at full f1 replays no list exactly (0 of 80 in the top-down run, with or without noise; Key Discovery 13). The bar
  would show it, because it scores replay (inferred: the bar was not run on such rows).
- A draw that does not settle within 40 passes (`ListRecallStudy.MAX_PASSES`, line 42) is trained to the cap and still scored: its lists with a
  committed chunk are cued, a list with none counts as a miss, and the draw is reported (`settled` in `draws.tsv`, "unsettled draws" in `study.log`).
  It is not excluded and not rerun, and the verdict counts every list of every draw (`ListRecallStudy.bar`). Runs 1 to 4 had none in 30 draws each; the
  slowest took 33 passes of 40 in runs 1 to 3 and 37 in run 4, so the headroom is thin, and at n = 7 3 of 8 draws reach the cap (Key Discoveries 11, 17 and 18).
- A chunk relearned with another item set is refused by `ListStore.learn` with an exception, not written silently.
- A list with no committed chunk is a miss in the bar, counted as not exact.
- A drift in the store shows as a change in the fixed point against the double average, which `theFloatRunningMeanIsTheDoubleTimeAverage` tests.

## Implementation Plan

### Prerequisites

- [x] The verified Critical Assumptions (1 to 6 and 12) are confirmed by the run, test or source reading named in each line.
- [x] The assumed Critical Assumptions (7 the cue's form, 8 the splitting, 10 rest between presentations, and 11 scope beyond n = 6) were
  open at acceptance and not required for the bar to stand. Spikes after acceptance verified 7, 8 and 10 and refuted 11 in part (Key Discoveries
  14 to 17; the settling question is lamina-ufx).
- [!] Critical Assumption 9, that omitting eq 3's term during the store leaves the rows unchanged, is refuted (Key Discovery 13). The bar stands on the
  omission as a departure (Engineered departures, 3), with the limits Key Discovery 13 states, and not on its neutrality.

### Minimum Viable Validation

The full bar: the declared protocol of `docs/list-store-recall/README.md` on the 1,000-list cap, with both controls and the held-noise reading,
run on the lab host. It stops at block 3 in runs 1 to 4. This is in scope and has been run four times. The reduced bar in the default suite is
the cheap version of the same check.

### Phase 1: store and recall on the KG14 field (run 1)

The store and recall were built on KG14's field for the chunks. The read-back cell in this phase was LIST PARSE's eq 5 cell over the committed
chunk's item set (Alternative 6).

#### Step 1: the store and the recall

`ListStore` (the outstar and the fixed point, in double precision in this first version), `ListRecall` (the cue and the read-back by LIST PARSE's cell),
`Kg14Params.LIST_CAP` and the `of`/`seeded` overloads of `Kg14Description`. Commit f459fc2 contains the code, the study harness, the reduced default
bar and the tests (`ListStoreTest`, `Kg14ListCapTest`, `ListRecallStudyTest`), and the declared protocol before any scored run.

#### Step 2: run 1

The bar on the first design, run on chas at rev f459fc2. Result in Key Discovery 1. Commit c484ad6 records run 1 in `docs/list-store-recall/run1/`
and this RDR's first draft.

### Phase 2: departure 5, the KG14 chunk cell drives the read-back

#### Step 1: the revised recall

`ListRecall` runs KG14's field and cues the committed chunk cell; its activity through f1 drives eq 3's term, with rows indexed by KG14 chunk.
Departure 5 is closed. Commit 92ee7eb.

#### Step 2: the calibration sweep

Eight draws on seeds 11 to 18, not among the bar's seeds, trained once, with one lever changed at a time (`ListRecallStudy sweep`, output in
`sweep3/sweep.out`). The sweep ran before the scored run and located the plateau that the declared cue sits in. The cue was not tuned within it. Key Discoveries 4 and 5.

#### Step 3: run 2

The bar on the revised design, same draws and protocol. Result in Key Discovery 2. Commit bbbf529 records run 2 and the old and new results side
by side.

### Phase 3: FP32 (roadmap item 2 of `docs/research/cortical-stack/ROADMAP.md`)

#### Step 1: the float store and recall

The store and recall moved to float, with the kit's Hill function for f1, the float drive, the Kahan-compensated vector outstar and the allocation
check. Commit 823144f. The RDR records the change and its reasons in "State in FP32" (commit 2f7457b, no K-record).

#### Step 2: run 3

The same bar on the float code, rev 639fe00 (which contains 823144f). Result in Key Discovery 3. Commit cb3b372 records run 3. The roadmap item
2 in `docs/research/cortical-stack/ROADMAP.md` cites this run as its falsifier test.

### Phase 4: eq 3's term during the store (Critical Assumption 9)

#### Step 1: the lever

`ListStore.learnTopDown` and `ListRecall.cuedF1` keep eq 3's term on during a presentation, fed by the committed chunk cell's f1. `ListRecallStudy topdown` and
`run.sh <tag> 8 topdown` run it. It is off by default and the default path is unchanged. Its test is
`ListStoreTest.theTopDownLeverIsTheDefaultPathAtZeroAndChangesTheRowAtOne`. Commit e8956af.

#### Step 2: the run

Seeds 11 to 18, 80 lists, the term on and off over the same trained draws, then the bar's first 3 draws on the revision against `run3/draws.tsv`
(`docs/list-store-recall/topdown/`). The declared falsifier fired on both counts. Result in Key Discovery 13, which refutes Critical Assumption 9. Commit
4ad27f9.

### Phase 5: the open-loop guard

`ListStoreTest.theFieldDoesNotDependOnLayer6` and `theCuedChunkCellHoldsAfterTheCueIsReleased`, with a package-private overload of `ListRecall.run` that
records the field's trajectory when it is given a trace and does nothing otherwise. Commit b8abbbe. Closing layer 6 to the field is lamina-uii (Scope
Verification).

### Day 2 Operations

Rerunning the bar. From the repository root, under `lab-remote`, in the background, with the output redirected:

    lab-remote -c lab-m --fetch target/list-store-recall/<tag> -- bash docs/list-store-recall/run.sh <tag> 8 > lab-out/list-store-recall-<tag>.log 2>&1

The form is `run.sh <tag> [threads] [mode]`. The mode `sweep` reruns the lever sweep (`ListRecallStudy sweep`). The mode `topdown` reruns the check of Critical Assumption 9: seeds 11
to 18 with eq 3's term on and off during the store (`ListRecallStudy topdown`), then the bar's first 3 draws on the revision, to compare with
`run3/draws.tsv`. The mode `bar` is the default and runs the declared protocol. The
rev of the run is written to `host.txt`, and the per-draw records to `draws.tsv`. A new run is a new directory under `docs/list-store-recall/`.

What protects the bar outside CI. The full bar is slow-tagged (`ListRecallStudyTest#theBar`) and is excluded from CI's default suite, so
it runs only by hand. The default suite protects its parts: `ListRecallStudyTest` (a reduced bar of 3 draws of 6 lists over 5 items, with both
controls), `ListStoreTest` (the fixed point, the single-chunk rule, the cue plateau, the float mean, the allocation check, the top-down lever, the open-loop guard and
the cell's hold after release) and `Kg14ListCapTest` (the default field's description is unchanged). A change to the learner, the field, the store or the
recall, including any change that lets layer 6 reach the field, reruns `run.sh <tag> 8 bar` before it lands, and the new run
is recorded in `docs/list-store-recall/`. The sweep protects the cue and the other levers; a change to any lever reruns the sweep. Run 4 (rev d88fdbd) is the latest run of the bar, made after b8abbbe changed
`ListRecall.run`.

### Day 2 Operations table

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| Learned rows (`ListStore`, in memory) | N/A, rebuilt by training | N/A | N/A, lost at exit | `theRowIsTheFixedPointOfEq9`, the reduced bar | N/A, rebuilt from the seed |
| Run and sweep records (`docs/list-store-recall/`) | `git ls-files docs/list-store-recall` | `host.txt`, `draws.tsv` and `study.log` in `run1/` to `run4/`; `sweep.out` in `sweep3/`; `host.txt`, `topdown.out`, `topdown.tsv` and `offcheck/` in `topdown/`; the one `README.md` is `docs/list-store-recall/README.md` | Deferred: a superseded run stays as a record | rerun `run.sh` with the same tag and compare `draws.tsv` | git |

### Test Plan

Default suite (runs in CI): `ListRecallStudyTest` (the reduced bar, with the M = 0 and unlearned-chunk controls, and the bar's draw and stopping
tests), `ListStoreTest` (the eq 8 fixed point, the one-chunk rule, the weak-cue case, the float mean against the double average, the allocation
check on both step loops, the top-down lever `ListStore.learnTopDown` fed by `ListRecall.cuedF1`, the open-loop guard
`theFieldDoesNotDependOnLayer6`, and the cell's hold after release), and `Kg14ListCapTest` (the default field's description unchanged; the field of 5; six items
in a chunk refused). The default-suite tests do not run the top-down check of Critical Assumption 9, which is `run.sh <tag> 8 topdown`, by hand.

Slow, by hand (outside CI): `ListRecallStudyTest#theBar`, run with `-Dsurefire.excludedGroups=none` on a lab host. The record is the run directory.
The sweep is `run.sh <tag> 8 sweep`.

The run that protects the bar outside CI is `docs/list-store-recall/run4` at rev d88fdbd, with the commands above. It was made after b8abbbe changed
`ListRecall.run` (an overload with a null-checked field trace), and it met the bar, so that change is covered by a measured run.

## Validation

### Testing Strategy

The bar runs on the real field and the real learner, with no mocks: every committed chunk, every cue and every readout is the production code.
The controls are part of each run: an M = 0 cue and an unlearned chunk, both counted over every draw, and a nonzero count fails the study.

### Performance Expectations

The bar's run time is in `host.txt` for each run (run 3 on chas took about 43 minutes, 09:40 to 10:23). The allocation check is the performance
gate on the step loops (Key Discovery 8).

## Finalization Gate

### Contradiction Check

Two sources disagree on whether G08 omits the read-back term in every simulation or only in Figs 6 to 9 (Key Discovery 12). The RDR uses the Figs 6
to 9 reading, which departure 3 rests on, and marks the other as unsettled. The T2 record's departure list named five departures and the README
names seven. The RDR's six departures fold the README's "presentations start from rest" into departure 3.

Critical Assumption 9 said that omitting eq 3's term during the store leaves the rows unchanged, and Key Discovery 13 measured that it does not (rows
differ by 2.7 to 3.5 times the largest tap, replay 0 of 80, in the regime that discovery states). The statements that rested on it are changed to agree:
the Decision Rationale's list of fixes, departure 3's authority, the fixed-point conditions in Technical Design, departure 2 and Alternative 2, the
Risks, the Failure Modes, the Prerequisites and the Assumption Verification. Key Discovery 11 gave a pass range that `run3/draws.tsv` contradicts (the
census of its 30 rows gives 5 to 33), and a count of committed chunks per list that no record shows; both are replaced by the census. No other
contradiction was found among the sites this revision touched; the rest of the document was not re-audited for contradictions.

### Assumption Verification

Each verified assumption rests on the run, test or source reading named in its line. The bar's three records are the full-bar evidence. The
input's form, the splitting and rest between presentations were assumed at acceptance and were verified afterwards by spikes (Key Discoveries 14
to 16). Scope beyond n = 6 was refuted in part (Key Discovery 17), so the claim stays at the declared protocol at n = 6. The top-down omission was measured and refuted as a
neutral reading: the design needs the term off during learning (Key Discovery 13), within the limits that discovery states.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `Kernels.hill(c, 3, h3)` in float | lamina kit | Source Search (`ListRecall.run`; Technical Environment) |
| `Kg14Circuit.step`, `upper().state()` | lamina kit | Source Search (`ListRecall.run`) |
| `ListParsePerformanceCircuit` (`setVolition`, `setNoise`, `selectedItem`) | lamina kit | Source Search (`ListRecall.run`) |
| `Kg14Params.LIST_CAP`, `Kg14Params.TIME_SCALE`, `Kg14Params.CHOSEN` | lamina kit | Source Search (`Kg14Params`) |
| `SearchLearner`, `IdentityTags` | lamina kit | Source Search (Investigation table) |

### Scope Verification

The bar is the Minimum Viable Validation and is in scope. It is measured for n = 6, 10 lists per draw, lists of 2 to 5, with no repeated items and
no twins (lists that share one item set). Repeats, twins and other field sizes are not in this RDR. Prefix completion is not built (Briefly Rejected).
The frozen-field recognition gap is the learner's (lamina-kz3) and is not in this RDR's scope.

Rows are written once, after training stops (settled, or the 40-pass cap), from its final tag table (`ListRecallStudy.java` line 200 and `learnStore`, lines 206-229). There is
no online interleaving of the learner and the store, and no handling of a row made stale if the learner later moves a tag. `ListStore.put` (lines
145-159) replaces a chunk's row without notice when the new list has the same item set in a different order, and refuses another item set; the study
cannot reach the first case, because a chunk carries one tag and `learnStore` learns each chunk once. The store is an offline write from the learner's final state, not a gate on learning. A draw that hit the cap is written from its tags at the cap.

Deferred to lamina-uii ([roadmap item 3](../research/cortical-stack/ROADMAP.md#item-3), lines 57-73 of `ROADMAP.md`, whose "Ownership" paragraph records it,
and the notes of the bead lamina-uii, appended 2026-12-12 with the same statement): learning-time top-down in the
modulatory ART-matching form, a top-down term that primes a cell and does not drive it alone ([art-matching.md](../research/cortical-stack/art-matching.md),
sections 1 and 3), and the loop from layer 6 back to the chunk cells. Refuted here and not deferred: eq 3's non-modulatory term at full f1 during the
store (Key Discovery 13). The recall run treats KG14's field as open loop, so that one run of the field serves every readout.
`ListStoreTest.theFieldDoesNotDependOnLayer6` guards that premise: it fails if layer 6 reaches the field by the routes the test traces (the cued cell's c and the summed c, one field, one list). A change that closes the loop reruns
the bar (Day 2 Operations).

### Cross-Cutting Concerns

- **Versioning**: N/A.
- **Build tool compatibility**: N/A beyond the project's Maven wrapper.
- **Licensing**: Every new source file carries the SPDX header (`AGPL-3.0-or-later`).
- **Deployment model**: N/A; the store and recall are library classes with no deployment.
- **IDE compatibility**: N/A.
- **Incremental adoption**: The store and recall are new classes. No existing circuit changed behaviour; `Kg14Description`'s change is a validation
  limit, and the default field's description is equal array for array (`Kg14ListCapTest`).
- **Secret and credential lifecycle**: N/A.
- **Memory management**: The compensation array is one float per item per row, and the rows are rebuilt each run. The step allocates nothing.
- **Portability**: The float store needs no 64-bit type. The Kahan add needs no reassociation. Java's strict IEEE 754 evaluation is what the add
  relies on; this is inferred, not read here (RDR-099, Precision). Any future back end must keep that property, and the allocation test covers the Java loops only.

### Proportionality

The study is a full bar on the lab host (run 3 took 43 minutes on chas). The design needs no more than that: the bar is the claim, the sweep
checks the one declared lever, and the other levers are recorded as they were measured. The n = 6 scope is the limit of what was run, and the
RDR says so rather than adding fields beyond it.

## Decisions recorded

- The chunks come from KG14's field, with the learner's commitment as the outstar's gate (departure 1).
- The read-back cell is KG14's committed chunk cell, not LIST PARSE's (departure 5; Alternative 6 for the superseded route).
- The rows are set to the fixed point of eq 8 over the window, not integrated at an unprinted a2 (departure 2; see the erratum).
- The store and recall run in FP32, with a Kahan-compensated outstar and no kit change (State in FP32).
- The declared cue is I = 1 held 15 units, and b = .7 (Key Discoveries 4 and 5).
- Eq 3's term is off while a list is stored (departure 3). It is a departure, load-bearing at full f1 (f1 of at least .999999 from step 0, 11 to 15 presentations, the print's gate not run; Key Discovery 13), and not a reading of G08.
- KG14's field is open loop in recall, guarded by `ListStoreTest.theFieldDoesNotDependOnLayer6`. Closing it is lamina-uii.

## References

`docs/list-store-recall/README.md` and its run and sweep records; `docs/research/cortical-stack/ROADMAP.md`, roadmap items 2 and 3, and
`docs/research/cortical-stack/art-matching.md`; T2
`lamina/design-list-store-recall`; RDR-093, RDR-094, RDR-095, RDR-099 (the learner, Q1 of its Decisions), RDR-100; Grossberg and Pearson 2008
(in T3, G08; equation numbers as in the chunks named at the definition of G08); Kazerounian and Grossberg 2014 (KG14, in T3); `docs/masking-field/listparse-2008-port.md`.

## Erratum, 2026-12-13: the printed rate and the stored row

This section corrects statements above. The sentences it corrects are left as they were and each is marked "see the erratum". No decision of the RDR is changed by this section, and no measured result is retracted: what changes is what the stored row is called, and which results rest on it. Wherever the RDR calls the stored row the fixed point of eq 8 or the repeated-presentation limit, read the time mean of Y over the window, which is that limit only as a2 goes to 0.

What was wrong. Gap 1, Key Discovery 6, Critical Assumption 1, the Technical Design, departure 2, Alternative 2 and the Decisions say that a2 is not printed and that the row is the fixed point of eq 8 whatever a2 is. Both halves are wrong. The parts withdrawn are these. Key Discovery 6: the sentence "So the fixed point does not depend on a2, and the direct setting is a valid stand-in for the integration". What it measured stands: eq 8 integrated at two small a2 reaches the mean row to 4e-3, which is a statement about small a2. Critical Assumption 1: the claim that the direct setting is the fixed point of eq 8 under the gate whatever a2 is. What survives of it is that with eq 3's term off Y does not depend on M, so the row at any a2 is a function of Y alone. The statuses of both stay as they were. Appendix A.5 of Grossberg and Pearson 2008 (TR-08-002 manuscript, p. 98) gives eq 8 as dM_ji/dt = a2 f2(C_j) [Y_i − M_ji] and states "In all simulations, a2 = 1"; `ListParseParams.OUTSTAR_RATE` already held 1 (OR-5). And with the gate g = 1 over the presentation, the value that repeated presentations settle at depends on a2.

What is true. Let Y(t) be the same on every presentation, each presentation start from rest, g = 1 on [0, T], and M carried from one presentation to the next. Then M(T) = e^(−aT) M(0) + a ∫ e^(−a(T−t)) Y(t) dt over [0, T], and M settles at

    M* = a ∫ e^(−a(T−t)) Y(t) dt / (1 − e^(−aT))

which weights late Y more than early Y. The time mean (1/T) ∫ Y dt that `ListStore` writes is the limit of M* as a goes to 0, and at every a it is the mean of M over the presentation window at periodic state (the integral of g (Y − M) over a periodic cycle is zero, so the g-weighted mean of M equals that of Y), but it is not M* at a = 1. Two intervals of one time unit with Y = 0 and then Y = 1 give M* = 1 / (1 + e^(−a)), .731 at a = 1, against the mean .5. For the lists stored here T = 5 L, so a T is 10 to 25 at a = 1 and the start M(0) has no effect on M*.

Why the check did not see it. Key Discovery 6 integrated eq 8 at a2 = .005 and .01, where a T is .05 and .1 per presentation, and found the row within 4e-3 of the mean. At those rates M* is within that tolerance of the mean, so the check could not tell the two apart, and the step from "agrees at two small rates" to "does not depend on a2" was not supported.

What the difference is. The rows below are computed from the production Y of `ListParseKitCircuit` (eq 3 without the top-down term, as stored), over the window 0 to 5 L at 2000 steps per time unit, in the order of the list's items, for one fixed list per length (`ListStoreTest.LISTS`: items 0 1; 1 2 3; 3 0 4 1; 5 2 1 4 0). The rows are the mean as `ListStore` writes it at 2000 steps per unit; the studies store at 20,000, and the row differs between the two steps by no more than 2e-3 (`ListStoreTest.aRowDoesNotDependOnTheStep`), well inside the gap between the mean and M*. `ListStoreTest.theMeanAndTheEndpointOfListsOfTwoToFiveItems` asserts them to 5e-4.

| Length | Mean, as stored | M* at a2 = 1 | First to last, mean | First to last, M* |
| --- | --- | --- | --- | --- |
| 2 | .227, .081 | .312, .216 | 2.8 | 1.4 |
| 3 | .268, .147, .053 | .362, .296, .211 | 5.0 | 1.7 |
| 4 | .296, .191, .106, .039 | .389, .335, .280, .206 | 7.5 | 1.9 |
| 5 | .317, .223, .145, .082, .031 | .400, .354, .309, .265, .202 | 10.2 | 2.0 |

The order of the items in a row is the same in both, and the gradient is flatter at a2 = 1: the last item of a list of two stands 2.7 times higher, and of a list of five 6.5 times higher. `ListStoreTest.theEndpointTendsToTheMeanAsA2GoesToZero` shows the distance falling with a2.

Consequence. Every result of this RDR and of RDR-103 so far is on mean rows: the cued replay of runs 3 and 4, the recognition and transfer counts, the b1 rows, the scored probe and grid. What rows at the printed a2 = 1 would do to recall and to resonance has not been measured, and is the subject of a later study. The mean row stays the engineered rule of the store, a departure from the print and now named as one: the printed a2 is 1, the print's gate is f2(C_j), and the store replaces the gate with the commitment and the endpoint with the mean. Rows at the endpoint would also need a reading of what a2 f2 is when f2 is not 1, which the commitment gate does not supply. The b1 rows of RDR-103 are an iteration with the earlier rows held fixed, which is neither the endpoint nor a simultaneous solution for the whole matrix; that is a separate distinction from this one.

## Note, 2026-12-25: read-back during the store at the print's gate

This applies wherever the text above says that the print's gate was not run with eq 3's term on during the store: Key Discovery 13, Critical
Assumption 9, departure 3, and the passages that cite them. Apart from a pointer under Key Discovery 13, no original text changed.

The run repeats Key Discovery 13 on the same 80 lists (seeds 11 to 18), with f1 held constant over the window at lower levels
(`docs/list-store-recall/readback-strength/`, lamina-tj7.13; exploratory, expectation committed before the run). At f1 of .0015, .0058 and .014, the
peaks measured in the G08 circuit, and at .03, 80 of 80 lists replay exactly, with and without held noise. At .1 it is 64 of 80, with the rows of 37
lists still moving after 60 presentations. At .3 and at 1 it is 0 of 80, and the run at 1 repeats the row difference of Key Discovery 13.

So the failure in Key Discovery 13 belongs to strong read-back, and at the print's gate the omission of the term is not needed for replay. The omission
still matters for a store fed by KG14's chunk cell, whose f1 saturates when it is cued. Critical Assumption 9 stays refuted as written: its tolerance
of 1e-2 of the largest tap holds at .0015 (.008) and fails at .0058 (.024) and .014 (.060). Its other half, replay unchanged, holds at all three.
The rows here use this design's gate and start from rest, and recall uses the working motor. The design and the RDR's status do not change.

## Revision History

- 2026-12-12: Gate round 1 — PASSED (0 Critical, 8 Significant, 0 ship-blocker(s)); blob `f4d8f2e1addc`; critique `dyad_rdr/102-gate-critique-2026-12-12-r1`.
- 2026-12-12: Gate round 2 — PASSED (0 Critical, 3 Significant, 0 ship-blocker(s)); blob `e77cd86c259a`; critique `dyad_rdr/102-gate-critique-2026-12-12-r2`.
- 2026-12-12: post-accept wording fixes for gate round 2 Issues 1-3 and fix-check observations (lamina-qio, lamina-lja); no decision changed.
- 2026-12-13: spike results on Critical Assumptions 7, 8, 10 and 11 and run 4 added as Key Discoveries 14 to 18 (T2 `dyad_rdr/102-research-12`, -13, -15, -16, -17; lamina-qio, lamina-lja). Assumptions 7, 8 and 10 verified; assumption 11 refuted in part, since at n = 7 the learner does not settle in 3 of 8 draws. No decision changed.
- 2026-12-13: close critique (partial, 5 Significant, then justified on confirmation) fixed: run 4 named as the run that protects the bar, run 4's host and recognition (250 of 300), Gap 2 narrowed to at least one chunk per list, the draw-level interval stated, and the Problem Statement and Gap 1 say the row is the outstar's fixed point; post-mortem added. No decision changed.
- 2026-12-13: erratum added (lamina-i8p): a2 = 1 is printed (A.5, p. 98) and the stored row is the time mean, not the endpoint of eq 8 at a2 = 1; the corrected sentences are marked in place. No decision changed.
- 2026-12-14: erratum fix round (lamina-i8p): "see the erratum" marks added at the remaining sentences that call the row the fixed point of eq 8; the erratum names the withdrawn parts of Key Discovery 6 and Critical Assumption 1, says that the mean is over the presentation window, and says which lists and step the table was computed at. No decision changed.
