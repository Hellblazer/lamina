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
memory alone. The printed model (Grossberg and Pearson 2008, "G08") describes the path: chunk cells name a list, an outstar from the chunk into
layer 6 stores the list's item gradient, and cueing the chunk reads the gradient back so the motor side can perform it. G08 never simulates it; its
simulations use novel sequences and omit the read-back term.

### Enumerated gaps to close

#### Gap 1: the printed read-back cannot learn

The outstar (eq 9) is gated by `f2(C_j)`, and while a list is shown the chunk field holds `C` near 1e-7, so the gate is about 1e-6. At a2 = 1 the
weights need 1e6 to 3.5e6 presentations; after 100 nothing replays. a2 is not printed. Separately, G08's own chunk field mixes overlapping lists: with
eleven overlapping lists the list's own chunk wins eight times, and the outstar is not competitive, so a chunk's row collects other lists' items.

#### Gap 2: nothing names one chunk per list among overlapping lists

KG14's field with RDR-099's learner commits a chunk to a list, but it was built and scored for lists of 1 to 4 items and has never been the gate of
a read-back. The bar asks for lists of 2 to 5.

#### Gap 3: no test of replay from a cue

No test cues a chunk with working memory empty and scores the performed order, with controls that show the replay comes from the learned weights.

## Relationship to Prior RDRs

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-094 | Origin | Ported LIST PARSE with learning frozen; its performance side is reused unchanged. |
| RDR-099 | Precedent | The learner that commits chunks to lists. Its commitment fix (lamina-nao) is what makes one identity per list stable. |
| RDR-100 | Precedent | Printed equations as the spec; departures are named and derived here in the same way. |

## Context

### Background

Review of the design (T2 `lamina/design-list-store-recall`, draft 3) measured the printed read-back with a probe: with M set to its eq 9 fixed point
and the chunk cued, lists of 3 to 5 items replay in exact order, and with M zeroed or an unlearned chunk cued nothing is performed. The blocker is
only that M cannot be learned at the printed gate and that G08's chunk field is not selective among overlapping lists. The design therefore takes
the chunk and its commitment from KG14 and the read-back and motor side from LIST PARSE.

## Research Findings

### Investigation

Code: `ListStore` and `ListRecall` (`cortical.listparse`), `ListRecallStudy` (kg14 test package), protocol and levers in `docs/list-store-recall/README.md`.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `SearchLearner`, `IdentityTags`, `WmEligibility` | Yes | A chunk carrying the presented identity is the list's chunk; eligibility from working memory forces the chunk's item set to equal the list's set. |
| `CorticalModule.state()` | Yes | The module ping-pongs two arrays; a reference held across steps goes stale. The review's probe held one, so its cue acted on alternate steps, about half the amplitude it nominally had. The cue here is written to the live array each step. |
| `ListParsePerformanceCircuit` | Yes | Unchanged. Y goes one way into the motor input; built over one inert chunk cell in recall. |

### Key Discoveries

- Verified. The learner commits one or more chunks of the right item set to each list. Training settles in 6 to 19 passes at 6 items (1,236 chunks); a list has 1 to 4 committed chunks because an untagged sibling of the same item set can win a later trial and take the same identity.
- Verified. The frozen field, with no teacher, picks a chunk carrying the list's identity for 7 to 10 of 10 lists. The misses (15 of 100 to 31 of 300 at the study scale) are an untagged same-set sibling winning the plain readout. This is a property of the learner on a partly trained field, outside this RDR's path (bead lamina-kz3).
- Verified. In the first design the cue had a plateau of .75 to 4 times 2 m_J of LIST PARSE's cell (.5 replayed 44 of 80, .25 replayed 18); the gate window, the noise (none, .015 after the cue, .015 held, .03) and dt (1/1000 to 1/4000) did not matter. The revised design's plateau is below.
- Verified. b = .7 against Table 3's .2: with .2 the read-back replays 44 of 80. b = .7 also matches Fig 12b at t = 35 to .018 (`listparse-2008-port.md`). b = .7 stays.
- Verified. The bar, first design (the read-back cell was LIST PARSE's eq 5 cell over the committed chunk's item set): 300 of 300 lists, Wilson [.959, 1.000], stopped at block 3 (`docs/list-store-recall/run1/`).
- Verified. The bar, revised design (KG14's committed chunk cell drives the read-back; the design below), same draws and protocol: n = 6 items, 10 lists per draw (2 to 5 items, overlapping, no repeats, no twins), the learner settled in every draw. 300 of 300 lists replayed in exact order, Wilson [.959, 1.000] at the sequential z of 3.582, stopping at block 3 of at most 10 (`docs/list-store-recall/run2/`). The M = 0 control performed nothing; the cued unlearned chunk performed nothing in all 30 draws. Held-noise reading 300 of 300. Frozen-field recognition 269 of 300.
- Verified. The cue plateau of the revised design (calibration on seeds 11 to 18, `sweep3/sweep.out`): a cue input from 1e-5 to 100, held 2 to 40 units, replays all 80 lists; 1e-9 replays none. KG14's chunk cell is bistable, so a cued cell goes to .958 and holds; f1 of eq 4 is half at 1e-6, a step for any c the field produces. b = .2 replays 44 of 80.

### Critical Assumptions

- [x] The row is the fixed point of eq 9 under the gate — **Status**: Verified — **Method**: Spike (`ListStoreTest.theRowIsTheFixedPointOfEq9`: eq 9 integrated at two small a2 over many presentations reaches it to 4e-3).
- [x] Extending KG14's field to lists of 5 changes nothing for lists of 1 to 4 — **Status**: Verified — **Method**: Source Search (`Kg14ListCapTest`, `Kg14BitIdentityTest`; the change is a validation limit and an overload).

## Proposed Solution

### Approach

Three parts, each a class or an existing circuit.

1. Chunking. KG14's field over every ordered list of 1 to 5 of n items with RDR-099's learner. A chunk that carries a list's committed identity is that list's chunk.
2. Read-back. `ListStore`: an outstar row M per committed KG14 chunk, indexed by the chunk's id. The row is learned by eq 9 with the gate equal to the chunk's commitment to the presented list, set to eq 9's fixed point over a presentation of the list (eqs 2 and 3, the top-down term omitted as in G08's novel-sequence simulations). A chunk that does not carry the presented identity is not touched.
3. Recall. `ListRecall` runs KG14's field with no item input and cues one chunk cell with an external input I = 1 to its eq 6, held 15 units. The cell's own activity c_j, through f1 (eq 4), drives eq 3's term `Σ_j f1(c_j) M_ji` into layer 6 with the rows of `ListStore`, indexed by KG14 chunk id; no item set is mapped to a cell. V_m rises at 10 and is held; the performance circuit's motor side, unchanged, performs what layer 6 holds.

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Chunk and commitment | `SearchLearner`, `IdentityTags` | Reuse. |
| Field of lists of 5 | `Kg14Description` | Extend: validation limit `Kg14Params.LIST_CAP` and `of`/`seeded` overloads; the default field is bit for bit unchanged. |
| Outstar row | `OutstarLaw` | Not used: its gate is `f2` of the cell's own C, and a2 is unprinted. `ListStore` computes the law's fixed point. |
| Recall field | `Kg14Circuit` (frozen) | Reuse, no kit change. |
| Replay | `ListParsePerformanceCircuit` | Reuse, motor side unchanged; eq 3's term added by splitting. |

No kit change, so no K-record and no step-cost measurement: nothing in a pathway, layer or term changed, and `Kg14Description`'s change is outside the integration loop. The FP32 change below stays inside `cortical.listparse` and is no K-record either (see "State in FP32").

### State in FP32 (roadmap item 2 of `docs/research/cortical-stack/README.md`)

Until 2026-12-12 the store and recall kept double arithmetic in their loops: `ListRecall`'s f1 buffer and the `c^3` of eq 4, the accumulator of
`Σ_j f1(c_j) M_ji`, `ListStore`'s time-average sum, and the explicit eq 9 check. CLAUDE.md puts state in float. What changed, all in `cortical.listparse`:

- f1 is `Kernels.hill(c, 3, f1Cube)`, the kit's Hill in float, the same call `ListParseKitCircuit`'s signal makes. No special handling was needed for the
  small half-saturation: `f1Cube` is 1e-18, a normal float (the float range is normal down to 1.2e-38); `c^3` underflows only for `c` below about
  2e-13, where f1 is below 1e-20, and `h2 + c^3` is never zero, so f1 is 0 there and never NaN.
- The read-back drive `Σ_j f1(c_j) M_ji` accumulates in float and enters layer 6 as before, by splitting at the step.
- The outstar fixed point is the vector law over the item axis, `M_i += rate (Y_i - M_i)`, one private method of `ListStore` (`outstar`). The time average
  `∫ g Y dt / ∫ g dt` is that law at the rate `1/k` on the k-th open step, a running mean that needs no sum; the explicit eq 9 check is the same law at
  the rate `dt a2`. A plain float update drifts: its increments are a few ulps of the row at the study's step (dt 5e-5), rounded one way each step, and
  the mean landed 3e-5 of its value from the double average over 200,000 open steps. The update carries a Kahan compensation, as the kit's
  outstar does in COMPENSATED mode (K60), and agrees with the double average to 1e-5 of the largest tap (`ListStoreTest.theFloatRunningMeanIsTheDoubleTimeAverage`).
- Time stays double where it is a time: the window bounds, the cue and run lengths, converted to step counts in double. No state variable integrates time;
  the step index is a long.
- Nothing allocates in a step. `ListStoreTest.theStepsOfStoreAndRecallAllocateNothing` measures the bytes the thread allocates in `fixedPoint` and in
  `ListRecall.run` at two step sizes (more steps, same bytes), and fails on an injected allocation in either loop. `Kg14Circuit.step` and
  `ListParsePerformanceCircuit.step` pass it too. The buffers of a run (the active-chunk lists, f1, the noise, the performance circuits) are allocated once per call, before the loop.

The vector outstar stays in listparse. `OutstarLaw` (K60) binds a law to a circuit's slabs and a Hill gate of the chunk's own activity; this store's gate is
1 over a window and its Y is another circuit's, so the kit class does not fit without a kit change, and no second circuit needs the form yet. A K-record
for it waits for one. The Gaussian of the interface noise is drawn in double (`Math.log`, `Math.cos`) before the loop and stored as float; it is setup, not a state update.

The declared bar, rerun on the float code as run 3 (`docs/list-store-recall/run3/`, rev 639fe00 containing 823144f), gives the run 2 result exactly: 300 of 300, Wilson [.959, 1.000] at z 3.582, stopped at block 3, recognition 269 of 300, controls silent. Its `draws.tsv` matches run 2 in every column of every draw.

### Engineered departures

1. The outstar's gate is KG14's commitment, not `f2(C_j)` (Gap 1).
2. M is the fixed point of eq 9 from one presentation. The fixed point is the gate-weighted time average of Y; it does not depend on a2.
3. The learning presentation omits the top-down term, so earlier rows do not enter a later list's Y. Every presentation starts from rest.
4. The cue is an external input applied by splitting; eq 5 has no input slot.
5. Eq 3's term is added to layer 6 by operator splitting, with the KG14 chunk cell's activity as the argument of f1; LIST PARSE's own chunk layer is not used in recall (the performance circuit's storage side is built over one inert cell and no top-down term). The cell that learned a row is the cell that reads it. Layer 6 does not feed KG14's field back here, so one run of the field serves every readout.
6. KG14's field is extended to lists of 5. The print has none; the chosen gains were calibrated on lists of up to 4.

## Alternatives Considered

### Alternative 1: G08's chunk field and printed gate

Rejected by measurement (Gap 1): no learning at the printed gate, and a mixed chunk field.

### Alternative 2: integrate eq 9 at a large a2

Same fixed point, 1e5 to 1e6 times the steps, and a2 a free number.

### Briefly Rejected

- Cueing the chunk the frozen field picks: not every list is recognized by the frozen field on a partly trained field, which is a different question from replay.

## Trade-offs

### Consequences

- The circuit learns and replays lists from a chunk cue. Recognition (list in, chunk out) is the learner's, and is weaker than replay on a partly trained field.
- A list can have several committed chunks; the score requires every one to replay it.

### Risks and Mitigations

- Lists of 5 lie outside KG14's calibrated range. Mitigation: the study counts a list with no committed chunk as a miss.
- Lists of one draw share a field, so the interval over lists is narrower than the draw-to-draw spread. Mitigation: draws with every list exact are reported beside it.

### Failure Modes

A cue below the knee reads nothing back; a cue released before every item passes the motor threshold replays a prefix.

## Implementation Plan

Done: `ListStore`, `ListRecall`, `Kg14Params.LIST_CAP`, `ListRecallStudy`, tests `ListStoreTest`, `Kg14ListCapTest`, `ListRecallStudyTest`.

### Test Plan

Default suite: reduced bar (3 draws of 6 lists over 5 items) with both controls, the eq 9 fixed-point check, the cue plateau, the float running mean against a double average, and the allocation check of the step loops. Full bar: `ListRecallStudyTest#theBar` (`@Tag("slow")`) or `docs/list-store-recall/run.sh` under `lab-remote`; the full bar is outside CI.

## References

`docs/list-store-recall/README.md`; T2 `lamina/design-list-store-recall`; RDR-094, RDR-099, RDR-100; Grossberg and Pearson 2008 (TR-06-002 in T3).
