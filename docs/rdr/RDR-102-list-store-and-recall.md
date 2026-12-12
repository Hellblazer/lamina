---
title: "List store and recall: KG14 commits a chunk to each list, an outstar reads it back into layer 6, and the motor side replays it"
id: RDR-102
type: Architecture
status: draft
priority: high
author: lamina
reviewed-by: self
created: 2026-12-12
accepted_date:
related_issues: [lamina-qio]
---

# RDR-102: List store and recall

## Problem Statement

The circuit holds a list in working memory while it is shown and performs it after a cue. It has never learned a list and later replayed it from
memory alone. Working memory is the layer that holds the items of the list while they are presented, and a cue is an input that starts the
replay. The printed model (Grossberg and Pearson 2008, "G08" below) describes the path: list chunk cells (cells that each stand for one whole
list) name a list, an outstar (a learning law that trains the weights leaving one cell, here from a chunk into layer 6) stores the list's item
pattern, and cueing the chunk reads the pattern back into layer 6 so that the motor side can perform it. Layer 6 is the layer that holds the
target pattern for the motor side. G08 never simulates the read-back; its simulations use novel sequences and omit the read-back term.

### Enumerated gaps to close

#### Gap 1: the printed read-back cannot learn

The outstar (G08 eq 9) is gated by `f2(C_j)`, a sigmoid of the chunk's own activity C_j, and while a list is shown the chunk field holds C near
1e-7, so the gate is about 1e-6. At a2 = 1 the weights need 1e6 to 3.5e6 presentations; after 100 nothing replays. a2 is the outstar's rate
constant, and it is not printed. Separately, G08's own chunk field mixes overlapping lists: with eleven overlapping lists the list's own chunk
wins eight times, and the outstar is not competitive, so a chunk's row collects other lists' items.

#### Gap 2: nothing names one chunk per list among overlapping lists

KG14 (Kazerounian and Grossberg 2014, a second masking-field model) has a chunk field with a learner (RDR-099) that commits a chunk to a list. The
field was built and scored for lists of 1 to 4 items and has never been the gate of a read-back. The bar asks for lists of 2 to 5.

#### Gap 3: no test of replay from a cue

No test cues a chunk with working memory empty and scores the performed order, with controls that show the replay comes from the learned weights.

## Relationship to Prior RDRs

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-093 | Origin of the kit | Built the laminar kit (reusable layer kernels and pathway terms) that every circuit here is assembled from. Cited through RDR-099, not read here. |
| RDR-094 | Origin | Ported LIST PARSE (the G08 list model) with learning frozen; its performance side is reused unchanged. |
| RDR-095 | Adjacent | Shares the kit. Its LAMINART kit records are its own. This RDR adds no kit record (see Technical Environment). |
| RDR-099 | Precedent | The learner that commits chunks to lists. Its commitment fix (lamina-nao) is what makes one identity per list stable. |
| RDR-100 | Precedent | Printed equations as the spec; departures are named and derived here in the same way. |

Searched `docs/rdr` for list, chunk, outstar, read-back, store and recall. RDR-099 was read in full. RDR-093, RDR-094, RDR-095 and RDR-100 are
cited here as RDR-099 and the design record cite them, and were not read for this revision. No other RDR covers the read-back.

## Context

### Background

Review of the design (T2 `lamina/design-list-store-recall`, draft 3) measured the printed read-back with a probe: with M set to its eq 9 fixed point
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
- The full bar is run on the lab hosts through `lab-remote` (the laptop's heavy-work wrapper, project CLAUDE.md), on the `lab-m` class (8 cores,
  16 GB). The record runs were on chas, a shared CI host, with 8 threads and Java 25.0.5 (`host.txt` in each run directory).

## Research Findings

### Investigation

Code: `ListStore` and `ListRecall` (`cortical.listparse`), `ListRecallStudy` (kg14 test package), the protocol and levers in
`docs/list-store-recall/README.md`, and the records of the three runs and the lever sweep in that directory.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `SearchLearner`, `IdentityTags`, `WmEligibility` | Yes | A chunk carrying the presented identity is the list's chunk; eligibility from working memory forces the chunk's item set to equal the list's set. |
| `CorticalModule.state()` | Yes | The module ping-pongs two arrays; a reference held across steps goes stale. The review's probe held one, so its cue acted on alternate steps, about half the amplitude it nominally had. The cue here is written to the live array each step. |
| `ListParsePerformanceCircuit` | Yes | Unchanged. Y goes one way into the motor input; built over one inert chunk cell in recall. |
| `Kg14Params.LIST_CAP`, `Kg14Description` | Yes | The field accepts lists of up to 5 items; the default field of 1 to 4 is bit for bit what it was (`Kg14ListCapTest`). |
| `Kernels.hill` in float | Yes | f1's half-point is 1e-6, so its cube is 1e-18, a normal float. `c^3` underflows only for c below about 2e-13, where f1 is below 1e-20; the sum never divides by zero. |

### Key Discoveries

The evidence label comes first. Verified means a run or a test in this repository showed it. Documented means a printed source or a repository
record says it. Assumed means no measurement or source settles it yet.

1. Verified (spike, `docs/list-store-recall/run1/`, rev f459fc2). In the first design, the read-back cell was LIST PARSE's eq 5 cell over the
   committed chunk's item set. Over 300 lists in 30 draws of 10, 300 of 300 were replayed in exact order. The Wilson interval (a confidence
   interval for a proportion) is [.959, 1.000] at the sequential z of 3.582, and the rule stopped at block 3 of at most 10. Blocks 1 and 2 had
   not decided. Both controls performed nothing.
2. Verified (spike, `docs/list-store-recall/run2/`, rev 92ee7eb). In the revised design, KG14's committed chunk cell drives the read-back.
   Same draws, same protocol: 300 of 300 exact, the same interval, stopped at block 3, and every draw had all 10 lists exact. The M = 0 control
   performed nothing in every cue. The unlearned chunk performed nothing in all 30 draws. Held noise (noise from step 0, the harsher reading)
   also replayed 300 of 300.
3. Verified (spike, `docs/list-store-recall/run3/`, rev 639fe00, which contains the FP32 change 823144f). The same bar with the store and recall
   in float gives the same result: 300 of 300, the same interval, stopped at block 3, held noise 300 of 300, no control performed. The per-draw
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
6. Verified (spike, `ListStoreTest.theRowIsTheFixedPointOfEq9`). Eq 9 integrated explicitly over many presentations at two small values of a2
   reaches the row that `ListStore` sets directly, to within 4e-3. So the fixed point does not depend on a2, and the direct setting is a valid
   stand-in for the integration.
7. Verified (spike, `ListStoreTest.theFloatRunningMeanIsTheDoubleTimeAverage`, commit 823144f). A plain float running mean of Y drifted: its
   increments were a few ulps of the row (an ulp is the gap between adjacent floats), rounded one way at each step, and the mean landed 3e-5
   of its value from the double average over 200,000 open steps. The Kahan-compensated update agrees with the double average to 1e-5 of the
   largest tap.
8. Verified (spike, `ListStoreTest.theStepsOfStoreAndRecallAllocateNothing`, commit 823144f). The bytes the thread allocates in `ListStore`'s
   fixed-point loop and in `ListRecall.run` are the same at two step sizes, and the test fails on an injected allocation in either loop.
9. Verified (source search, `Kg14ListCapTest`). Extending KG14's field to lists of 5 changes no committed chunk for lists of 1 to 4. The change
   is a validation limit and an overload, and the default field is unchanged.
10. Verified (spike, runs 1 to 3). Recognition is a separate question from replay:
    with no teacher and no search, the frozen field picks a chunk that carries the list's identity for 269 of 300 lists. The misses are an
    untagged same-set sibling winning the plain readout, a property of the learner on a partly trained field (bead lamina-kz3). Recall does
    not depend on this recognition, because the cue names the chunk.
11. Verified (spike, the learner's records in `docs/list-store-recall/README.md` and T2 `lamina/design-list-store-recall`). The learner commits
    one or more chunks of the right item set to each list. Training settles in 6 to 19 passes at 6 items (1,236 chunks). A list has 1 to 4
    committed chunks, because an untagged sibling of the same item set can win a later trial and take the same identity. A list is exact only
    when every one of its committed chunks replays it.
12. Documented (source search, T3 `9841c6e5` as quoted in RDR-099). G08 says, of its simulations, that "in all simulated tasks (Figures 6-9),
    the sequences are novel ... and the term is omitted". A later T3 report (`882a5116`, dated 2026-11-01) reads the printed text as switching
    the readout term off in every simulation. The two readings differ in scope. This RDR uses the narrower one, and states that the difference
    is unsettled (Critical Assumptions).

13. Verified (spike, `docs/list-store-recall/topdown/`, rev 5fa195e plus the study lever of `ListStore.learnTopDown`, seeds 11 to 18, 80 lists).
    With eq 3's top-down term on during the store, fed by the committed chunk cell's f1 and the chunk's current row, the learned rows are
    not those of the default path. The declared tolerance was a difference of at most 1e-2 of the largest tap and replay unchanged. The largest tap
    difference was .80 to .87 against a largest tap of .23 to .32, 2.7 to 3.5 times the largest tap, in all 80 lists; after the first presentation alone it was
    1.98e-2 to 4.13e-2 of the largest tap. Taps of items not on the list rose from the 1e-12 floor to about .86. Exact replay fell from 80 of 80 to
    0 of 80, and held noise from 80 of 80 to 0 of 80. The M = 0 control and the unlearned chunk performed nothing in either reading. The default
    path is unchanged: the bar's first three draws on this revision match `run3/draws.tsv`. The feed was f1 at its saturated value (at least
    .999999) from the first step, so the term was at full strength; KG14's own trajectory during a presentation and the print's gate (f1 near 1e-3)
    were not run.

### Critical Assumptions

Each assumption is one of two kinds. A verified assumption is confirmed by a run, a test or a source reading named in its line. An assumed one is
not measured here. It is stated so that a reader can see the limit of the result.

- [x] The row is the fixed point of eq 9 under the gate, and the direct setting in `ListStore` is that fixed point. **Status**: Verified
  (Key Discovery 6). **Method**: Spike (`ListStoreTest.theRowIsTheFixedPointOfEq9`).
- [x] Extending KG14's field to lists of 5 changes nothing for lists of 1 to 4. **Status**: Verified (Key Discovery 9). **Method**: Source Search
  (`Kg14ListCapTest`, `Kg14BitIdentityTest`).
- [x] The bar's result holds on the field of 6 items, with 10 lists per draw, lists of 2 to 5, and the declared learner. **Status**: Verified
  (Key Discoveries 1 to 3). **Method**: Spike (run 1 to run 3).
- [x] The float store and recall give the double store's result. **Status**: Verified (Key Discoveries 3, 7 and 8). **Method**: Spike (run 3;
  `theFloatRunningMeanIsTheDoubleTimeAverage`; the allocation test).
- [x] The cue's plateau is wide enough to be declared without tuning inside it. **Status**: Verified (Key Discovery 4). **Method**: Spike
  (`sweep3/sweep.out`, seeds 11 to 18, not among the bar's seeds).
- [x] b = .7 is the coupling that holds the read-back. **Status**: Verified (Key Discovery 5). **Method**: Spike (sweep; Fig 12b check in
  `listparse-2008-port.md`).
- [ ] The cue enters KG14's eq 6 as an external input, `4 dc/dt += (1 - c) I`, added by operator splitting. **Status**: Assumed. The print
  has no input slot in eq 5 and none that this design adds to eq 6 (the code comment cites eq 6's `4 dc/dt`). The plateau is measured, the form
  of the input is an engineered reading. **Method**: Docs Only.
- [ ] Eq 3's read-back term enters layer 6's shunting drive as `Y_i += dt (1 - Y_i) Σ_j f1(c_j) M_ji`, by splitting at each step. **Status**:
  Assumed. The print's drive form is documented. The split is not checked against a continuous integration of the same drive. **Method**:
  Docs Only.
- [x] Omitting the top-down term while a list is learned (G08 A.3's reading for novel sequences) leaves the learned rows unchanged for the
  lists here. **Status**: Refuted (Key Discovery 13). With the term on, the rows differ by 2.7 to 3.5 times the largest tap in all 80 lists and replay
  is 0 of 80; the omission changes the rows and is what keeps them selective. The design stands on the omission, as an engineered departure
  (Engineered departures, 3), not as a neutral reading. **Method**: Spike (`docs/list-store-recall/topdown/`).
- [ ] Rest between learning presentations, from rest, is needed for this circuit. **Status**: Assumed. RDR-099 measured the phantom-item failure
  with carry-over on another field (P4), not on this circuit. **Method**: Docs Only.
- [ ] The result holds beyond the field of 6 items and 10 lists per draw, and for lists of 5 on fields larger than n = 6. **Status**: Assumed.
  Only n = 6 was run. **Method**: Docs Only.
- [ ] The field's gains, calibrated on lists of up to 4 items, serve lists of 5 at n = 6. **Status**: Verified at n = 6 (the bar's lists of 5
  are exact in runs 2 and 3), and assumed for any other n. **Method**: Spike.

## Proposed Solution

### Approach

Three parts, each a class or an existing circuit.

1. Chunking. KG14's field over every ordered list of 1 to 5 of n items with RDR-099's learner. A chunk that carries a list's committed identity
   is that list's chunk.
2. Read-back. `ListStore`: an outstar row M per committed KG14 chunk, indexed by the chunk's id. The row is learned by eq 9 with the gate equal to
   the chunk's commitment to the presented list, set to eq 9's fixed point over a presentation of the list. A chunk that does not carry the
   presented identity is not touched.
3. Recall. `ListRecall` runs KG14's field with no item input and cues one chunk cell with an external input. The cell's own activity, through f1
   (eq 4), drives eq 3's term into layer 6 with the rows of `ListStore`, indexed by KG14 chunk id. No item set is mapped to a cell. The motor side,
   unchanged, performs what layer 6 holds.

### Technical Design

The equations below are the ones the code runs. G08 and KG14 are cited by equation number. Where a term is not printed, the text says so.

The chunk field. KG14's field (`Kg14Params.CHOSEN` gains, printed pool) carries one cell per ordered list of 1 to 5 of the n items. Here n = 6, which
gives 1,236 chunks. The learner (`SearchLearner`, resetfastwm variant) gives each chunk a commitment. A chunk is committed to a list when it carries
that list's identity tag, and the tag is what `IdentityTags` records. The learner's trial rules are RDR-099's (OR-1 and OR-2 there).

The read-back store. For a list L presented alone, with the top-down term of G08 eq 3 omitted, the item layers run G08 eqs 2 and 3, and the
outstar of G08 eq 9 is

    dM_ji/dt = a2 · g_j · (Y_i − M_ji)

where j is the committed chunk, i the item, and g_j the gate. G08 prints g_j = f2(C_j), with f2 a Hill-type function of half-point 1e-5 (G08 eq 7). Here
g_j is 1 while the presentation's window W is open and 0 otherwise, and the gate is the chunk's commitment instead of f2 (departure 1). Over the
window, the repeated-presentation limit of eq 9 is the time average

    M*_ji = ∫_W g_j Y_i dt / ∫_W g_j dt

which does not depend on a2 (departure 2 and Key Discovery 6). `ListStore` sets the row to M* from one presentation. The vector form is one
update per item, `M_i += rate (Y_i − M_i)`, with rate 1/k on the k-th open step, which is a running mean. A row is replaced when its chunk is
learned again. Rows are indexed by KG14 chunk id, so an unlearned chunk's row stays at its initial weight, .001 (A.5).

The recall circuit. KG14's field runs with no item input. Its cued chunk cell receives an external excitatory input I, added to eq 6 as
`4 dc_J/dt += (1 − c_J) I` (Critical Assumption 7), held from 0 to 15 time units, with I = 1. Each step, the kit's Hill function gives
f1(c_j) = c_j³ / (h³ + c_j³) with h = 1e-6 (G08 eq 4), and eq 3's read-back term is added to layer 6 by splitting:

    Y_i += dt · (1 − Y_i) · Σ_j f1(c_j) · M_ji

The sum runs over the chunks with c_j > 0, and the rows are the rows of `ListStore` indexed by KG14 chunk. The volition signal V_m rises at time 10
and is held to the end of the run, because releasing it reloads the performance buffer from layer 6 and gives an extra performance (review finding 6). The interface noise
of A.2 is a draw of standard deviation .015 per item. It enters 5 time units after V_m rises. The motor side is `ListParsePerformanceCircuit`,
unchanged, built over one inert chunk cell with no top-down term; the read-back enters only through the splitting above. Layer 6 does not feed
KG14's field back, so one run of the field serves every readout (M, M = 0 and the held-noise reading).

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
| Outstar row | `OutstarLaw` (K60) | Not used. Its gate is f2 of the cell's own activity, and a2 is unprinted. `ListStore` computes the fixed point in its own loop. |
| Recall field | `Kg14Circuit` (frozen) | Reuse, no kit change. |
| Replay | `ListParsePerformanceCircuit` | Reuse, motor side unchanged; eq 3's term is added by splitting. |

No kit change, so no K-record and no step-cost measurement. The FP32 change stays inside `cortical.listparse` and is no K-record either.

### Engineered departures

Each departure is a reading or a choice the printed model does not give. Each is stated so that a reader can check it against the code.

1. The outstar's gate is KG14's commitment, not `f2(C_j)` (Gap 1). At the printed gate, C near 1e-7 and f2 near 1e-6, eq 9 needs 1e6 to 3.5e6
   presentations and learns nothing in 100, and LIST PARSE's own field mixes overlapping lists.
2. M is set to eq 9's fixed point under the gate over the window, from one presentation. a2 is not printed, and the fixed point does not depend on it.
3. The presentation that teaches M omits the top-down term, as G08's simulations of novel sequences do (Key Discovery 12). Every presentation
   starts from rest. This keeps a row learned earlier from entering a later list's Y. The omission is not neutral: with the term on the rows
   differ by 2.7 to 3.5 times the largest tap and replay is 0 of 80 (Key Discovery 13).
4. The cue is an external input applied by splitting, because eq 5 has no input slot. The form of the input is Critical Assumption 7.
5. Eq 3's term is added to layer 6 by operator splitting, with the KG14 chunk cell's activity as the argument of f1. LIST PARSE's own chunk layer
   is not used in recall. The cell that learned a row is the cell that reads it. The first design used the other route and is in Alternatives
   Considered (Alternative 6).
6. KG14's field is extended to lists of 5. The print has none, and the chosen gains were calibrated on lists of up to 4 (Critical Assumption 12).

### Decision Rationale

The G08 field cannot serve as the chunk field: at the printed gate its outstar learns nothing in 100 presentations, and its overlapping lists
collect each other's items (Gap 1). KG14's field learns exact chunks, with its learner's commitment naming one chunk per list. That commitment is the
gate the outstar needs. The read-back and the motor side come from LIST PARSE, because G08 specifies them and they are measured to replay. The
design takes each part from the model that specifies it. The alternatives are in the next section, and the three fixes that let the design run
on the kit (the gate, the fixed point, and the compensated float) are the engineered departures above.

## Alternatives Considered

### Alternative 1: G08's chunk field and printed gate

**Description**: Keep G08's chunk field and eq 9 with the printed gate f2(C_j), and learn the read-back on that field.

**Pros**:

- Follows the printed model exactly; no departure from print.
- The G08 field and its learning law are already on the kit (`ListParseKitCircuit`).

**Cons**:

- At the printed gate the outstar needs 1e6 to 3.5e6 presentations, and after 100 nothing replays (Gap 1).
- G08's field mixes overlapping lists: with eleven overlapping lists, the own chunk wins eight times, and a chunk's row collects other lists' items
  (Gap 1).

**Reason for rejection**: The printed gate does not learn at the activity G08's own circuit reaches, and the field does not select one chunk
per list. Both are measured in the review of the design (T2 `lamina/design-list-store-recall`, findings 2 to 4).

### Alternative 2: integrate eq 9 explicitly at a large a2

**Description**: Keep eq 9 with the printed gate and integrate it over many presentations at a large a2, so that M reaches its limit by
integration instead of by the direct fixed point.

**Pros**:

- No departure from print beyond a2, which is set by the user.
- Needs no fixed-point derivation.

**Cons**:

- The limit is the same fixed point, and the integration needs 1e5 to 1e6 times the steps (review of the design, finding 2).
- a2 is unprinted, so the choice of its value is free, and the result would depend on it through the transient.

**Reason for rejection**: The fixed point does not depend on a2 (Key Discovery 6), so integration buys the same M at a large cost, and the
choice of a2 would be a fitted number. The explicit integration is kept as a check (`ListStore.fixedPointIsEq9sLimit`).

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

- **Cueing the chunk the frozen field picks**: not every list is recognized by the frozen field on a partly trained field (269 of 300, Key
  Discovery 10). That is a question about recognition, not replay, and the bar cues the committed chunk.
- **Prefix completion (cue with a prefix of the list)**: the second test in design decision D3 of the T2 record. It is not built and is not part
  of this bar.

## Trade-offs

### Consequences

- The circuit learns and replays lists from a chunk cue, with working memory empty. Recognition (list in, chunk out) is the learner's, and is weaker
  than replay on a partly trained field.
- A list can have several committed chunks, and the score requires every one to replay it.
- A row is replaced when its chunk is learned again, so one chunk holds one list. Relearning a chunk with another item set is refused.
- The bar is measured on n = 6 items. Other field sizes are not measured (Critical Assumption 11).
- The store and recall run in float with no measured change in result (Key Discovery 3), and the step loops allocate nothing (Key Discovery 8).
- The store's gate is the learner's commitment. Any change to the learner changes which chunk learns a list, and so changes the bar. The bar must be
  rerun after such a change (Day 2 Operations).

### Risks and Mitigations

- **Risk**: Lists of 5 lie outside KG14's calibrated range. **Mitigation**: The study counts a list with no committed chunk as a miss, and the bar's
  lists of 5 are exact (Critical Assumption 12).
- **Risk**: Lists of one draw share a field, so the interval over lists is narrower than the draw-to-draw spread supports. **Mitigation**: The
  draws with every list exact are reported beside the interval (30 of 30 in runs 2 and 3).
- **Risk**: The bar's result depends on the teacher naming each list by its index, and recognition without a teacher is weaker. **Mitigation**: The
  frozen-field recognition (269 of 300) is reported beside the bar, not counted in it, and its gap is tracked as lamina-kz3.
- **Risk**: The bar is outside CI, so a change can break it without a failing build. **Mitigation**: Day 2 Operations names the default-suite tests
  that protect the bar's parts, and the run that protects the full bar.

### Failure Modes

- A cue below the plateau reads nothing back. The sweep shows the replay fails at I = 1e-9, so the run would perform nothing, and the M = 0 and
  unlearned-chunk controls would show the same.
- A cue released before every item passes the motor threshold replays a prefix. The cue is held 15 units, and V_m is held so that layer 6 is not
  reloaded after the cue ends.
- A chunk relearned with another item set is refused by `ListStore.learn` with an exception, not written silently.
- A list with no committed chunk is a miss in the bar, counted as not exact.
- A drift in the store shows as a change in the fixed point against the double average, which `theFloatRunningMeanIsTheDoubleTimeAverage` tests.

## Implementation Plan

### Prerequisites

- [x] The verified Critical Assumptions above are confirmed by the run, test or source reading named in each line.
- [ ] The assumed Critical Assumptions (the cue's form, the splitting, rest between presentations, scope beyond n = 6) remain
  open. The top-down omission is refuted as a neutral reading (Key Discovery 13). They are named and are not required for the bar to stand. Each is a limit on the claim, not a step in the build.

### Minimum Viable Validation

The full bar: the declared protocol of `docs/list-store-recall/README.md` on the 1,000-list cap, with both controls and the held-noise reading,
run on the lab host. It stops at block 3 in runs 1 to 3. This is in scope and has been run three times. The reduced bar in the default suite is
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

### Day 2 Operations

Rerunning the bar. From the repository root, under `lab-remote`, in the background, with the output redirected:

    lab-remote -c lab-m --fetch target/list-store-recall/<tag> -- bash docs/list-store-recall/run.sh <tag> 8 > lab-out/list-store-recall-<tag>.log 2>&1

`run.sh` with the mode `sweep` reruns the lever sweep (`ListRecallStudy sweep`). The mode `bar` is the default and runs the declared protocol. The
rev of the run is written to `host.txt`, and the per-draw records to `draws.tsv`. A new run is a new directory under `docs/list-store-recall/`.

What protects the bar outside CI. The full bar is slow-tagged (`ListRecallStudyTest#theBar`) and is excluded from CI's default suite, so
it runs only by hand. The default suite protects its parts: `ListRecallStudyTest` (a reduced bar of 3 draws of 6 lists over 5 items, with both
controls), `ListStoreTest` (the fixed point, the single-chunk rule, the cue plateau, the float mean, the allocation check) and `Kg14ListCapTest`
(the field of 1 to 4 is unchanged). A change to the learner, the field, the store or the recall reruns `run.sh bar` before it lands, and the new run
is recorded in `docs/list-store-recall/`. The sweep protects the cue and the other levers; a change to any lever reruns the sweep.

### Day 2 Operations table

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| Learned rows (`ListStore`, in memory) | N/A, rebuilt by training | N/A | N/A, lost at exit | `theRowIsTheFixedPointOfEq9`, the reduced bar | N/A, rebuilt from the seed |
| Run and sweep records (`docs/list-store-recall/`) | `git ls-files docs/list-store-recall` | `README.md` in each run's directory | Deferred: a superseded run stays as a record | rerun `run.sh` with the same tag and compare `draws.tsv` | git |

### Test Plan

Default suite (runs in CI): `ListRecallStudyTest` (the reduced bar, with the M = 0 and unlearned-chunk controls, and the bar's draw and stopping
tests), `ListStoreTest` (the eq 9 fixed point, the one-chunk rule, the weak-cue case, the float mean against the double average, the allocation
check on both step loops), and `Kg14ListCapTest` (the field of 1 to 4 unchanged; the field of 5; six items in a chunk refused).

Slow, by hand (outside CI): `ListRecallStudyTest#theBar`, run with `-Dsurefire.excludedGroups=none` on a lab host. The record is the run directory.
The sweep is `run.sh sweep`.

The run that protects the bar outside CI is `docs/list-store-recall/run3` at rev 639fe00, with the commands above.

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
to 9 reading and marks the other as unsettled (Critical Assumption 9). The T2 record's departure list named five departures and the README
names seven. The RDR's six departures fold the README's "presentations start from rest" into departure 3. No other
contradiction is found.

### Assumption Verification

Each verified assumption rests on the run, test or source reading named in its line. The bar's three records are the full-bar evidence. The
assumed readings (the input's form, the splitting, rest between presentations, and scope beyond n = 6) are not measured
here. The top-down omission was measured and refuted as neutral: the design needs the term off during learning (Key Discovery 13). They limit the claim to the declared protocol, and the RDR does not extend the claim past it.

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

### Cross-Cutting Concerns

- **Versioning**: N/A.
- **Build tool compatibility**: N/A beyond the project's Maven wrapper.
- **Licensing**: Every new source file carries the SPDX header (`AGPL-3.0-or-later`).
- **Deployment model**: N/A; the store and recall are library classes with no deployment.
- **IDE compatibility**: N/A.
- **Incremental adoption**: The store and recall are new classes. No existing circuit changed behaviour; `Kg14Description`'s change is a validation
  limit, and the default field is bit for bit the same.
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
- The rows are set to the fixed point of eq 9 over the window, not integrated at an unprinted a2 (departure 2).
- The store and recall run in FP32, with a Kahan-compensated outstar and no kit change (State in FP32).
- The declared cue is I = 1 held 15 units, and b = .7 (Key Discoveries 4 and 5).

## References

`docs/list-store-recall/README.md` and its run and sweep records; `docs/research/cortical-stack/ROADMAP.md`, roadmap item 2; T2
`lamina/design-list-store-recall`; RDR-093, RDR-094, RDR-095, RDR-099 (the learner, Q1 of its Decisions), RDR-100; Grossberg and Pearson 2008
(TR-06-002 in T3, G08); Kazerounian and Grossberg 2014 (KG14, in T3); `docs/masking-field/listparse-2008-port.md`.

## Revision History

- 2026-12-12: Gate round 1 — PASSED (0 Critical, 8 Significant, 0 ship-blocker(s)); blob `f4d8f2e1addc`; critique `dyad_rdr/102-gate-critique-2026-12-12-r1`.
