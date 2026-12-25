# lamina-qio: the circuit learns lists and replays each from its chunk

Declared 2026-12-12, before any scored run of the bar. Bead `lamina-qio`. Design of record: T2 `lamina/design-list-store-recall` (draft 3).
The RDR is `docs/rdr/RDR-102-list-store-and-recall.md`. Equation numbers of G08 are those of its TR-08-002 manuscript, as in the code (`ListParseParams.java` line 51) and RDR-099: eq 3 the layer 6 equation with the read-back term, eq 4 f1, eq 6 the instar, eq 7 f2, eq 8 the outstar.

## Reproducing the mean and endpoint comparison

[The 14 rows for lists of length 2 to 5](mean-and-endpoint.tsv) were committed in `598b185` for ledger row
`r102-05`. The test samples the production layer 6 activity at 2,000 steps per time unit and compares the stored
weights with the time mean and the periodic endpoint at a2 = 1. To reproduce the table from the repository root,
run the following commands.

```sh
./mvnw test -Dtest=ListStoreTest#theMeanAndTheEndpointOfListsOfTwoToFiveItems -Dliststore.out=target/mean-and-endpoint.tsv
cmp target/mean-and-endpoint.tsv docs/list-store-recall/mean-and-endpoint.tsv
```

## Question

The circuit sees a set of lists. Later, with working memory empty and only a list's chunk cued, does it perform that list, in order, through
its own pathways? Lists have 2 to 5 items, no repeated item, overlap in their items, and no two have the same item set.

## Circuit

Revised 2026-12-12 (the first design is in "Superseded design" below). The chunk that learns a row is the cell that reads it.

- Chunking. KG14's field (`Kg14Params.CHOSEN`, printed pool) over every ordered list of 1 to 5 of 6 items (1,236 chunks), with RDR-099's learner
  `resetfastwm` (`SearchLearner`: identity reset, fast commit at alpha A = 1000 with the printed alpha, eligibility read from working memory, calibrated start
  per chunk, horizon 300). The field of 1 to 5 is an extension: KG14 prints chunks of 1 to 4 items (section 7.1), `Kg14Description` accepted no more
  (`Kg14Params.LIST_CAP`, validation only; the description of the default field is unchanged, `Kg14ListCapTest`; whether the learner commits the same chunks for lists of 1 to 4 on the extended field is not tested).
- Read-back. `ListStore`: the outstar M from KG14 chunk j into LIST PARSE layer 6, row j, learned by eq 8 with the gate taken from KG14's commitment
  (chunk j carries the presented list's identity) in place of `f2(C_j)`, set to the gate-weighted time average of Y over the
  window, not integrated at a2 = 1 (eq 8 prints a2 = 1, A.5 p. 98, and the endpoint of eq 8 at a2 = 1 differs from the mean in its ratios, not its order; see the erratum of RDR-102). Rows are indexed by KG14 chunk id.
- Recall. `ListRecall` runs KG14's field (`Kg14Circuit`, the learner's frozen weights, no item input) and cues one chunk cell. The cell's own activity c_j,
  through f1 (eq 4), drives eq 3's term `Σ_j f1(c_j) M_ji` into layer 6, with the rows of the store. Nothing in recall maps an item set to a cell.
  The motor side is `ListParsePerformanceCircuit`'s, unchanged (`MotorParams.working()`); its storage side is built over one inert chunk cell and no
  top-down term, and eq 3's term is added to Y by operator splitting at the step. Layer 6 does not feed KG14's field back, so one run of the field
  serves every reading (M, M = 0, held noise). `ListStoreTest.theFieldDoesNotDependOnLayer6` fails if layer 6 reaches the field by the routes the test traces (the cued cell's c and the summed c, one field, one list); closing the loop is lamina-uii (ROADMAP item 3) and reruns the bar.
- Cue. An excitatory input I to the chunk cell's eq 6, `4 dc/dt += (1 - c) I`, held for 15 time units.

## Fixed for the study

| Item | Value |
| --- | --- |
| Draw | n = 6 items; 10 lists, length uniform on 2 to 5, items without repeats, each list sharing an item with another, no two lists with one item set (`ListRecallStudy.lists`); the 300 lists of the 30 draws of runs 1 to 3 are 76 distinct ordered lists over 38 item sets (see below the table); from run 4 the list stream is hashed and the 300 are 221 distinct ordered lists over 55 item sets |
| Learner | pass = each list once, in index order, the teacher naming the list by its index; settled when for 3 passes in a row every trial's winner carries the presented identity and no chunk gained an identity; at most 40 passes |
| List's chunks | every chunk that carries its identity at the end of training |
| Rows | for each of the list's chunks (row at its KG14 chunk id), M is the time mean of Y over a presentation of the list, eq 8's limit as a2 goes to 0 (RDR-102 erratum: at the printed a2 = 1 the endpoint of M differs from it) (eqs 2 and 3, top-down omitted, as G08 omits it in Figs 6 to 9, see "Eq 3's top-down term during learning" below), window 0 to 5L time units from the first onset, dt 5e-5, from rest; b = .7 |
| Cue | input I = 1 (eq 6's units) to the committed chunk's cell, held 15 time units from 0; V_m rises at 10 and is held to the end of the run (10 + 100 units); both circuits step at dt 5e-4 |
| Noise | A.2's interface noise, sd .015, one draw per item, entering 5 units after V_m rises (the performance study's `aftercue`) |
| Score | a list is exact when each of its committed chunks, cued alone, performs exactly the list: same items, same order, nothing else |
| Controls | M = 0 (every tap 1e-12): no cue performs anything. One unlearned chunk per draw (an untagged KG14 chunk of an item set none of the lists has, its row at the initial weight), cued the same way: performs nothing. Both counted over every draw; a nonzero count fails the study |
| Stopping | blocks of 10 draws (100 lists), at most 10 blocks (1,000 lists); looks at each block end with the critical value of `KitSequential.zAtLooks` for those looks; Wilson interval at the look's z; stop MET when the lower bound is at least .95, NOT MET when the upper bound is below .95, UNDECIDED at the cap otherwise |
| Seeds | draws 100, 101, ... in block order; the field's weights, the learner's start and the lists all come from the draw's seed; the list stream of runs 1 to 3, the sweep and the top-down record is `new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17)`, and adjacent seeds repeat lists (bead lamina-lja); from run 4 it is `new SplittableRandom(new SplittableRandom(seed).nextLong())`, the splitmix64 finalizer of the seed, so rerunning a record made before run 4 needs the revision it was made at |

The unit of the bar is a list instance. Lists of one draw share one field, so the Wilson interval over lists is narrower than the draw-to-draw spread
supports (the convention of `kg14-scale-learned`); the draws with every list exact are counted beside it.

The 300 list instances of the 30 draws are 76 distinct ordered lists over 38 item sets, and 290 of the 300 recur in another draw ([3, 1] occurs in ten of the draws). The cause is the list seeding at `ListRecallStudy.java` 52-53 (the seed times `0x9E3779B97F4A7C15L`, plus 17); that adjacent
seeds give shifted streams is inferred, not read here. The field and the learner differ per seed, so each repeat is a new trial on a new field, and the
Wilson interval treats list instances on distinct fields as independent, which a repeated list is not. Counted from `run3/draws.tsv` (runs 1 and 2 have the
same lists column, `diff <(cut -f1,2 run1/draws.tsv) <(cut -f1,2 run3/draws.tsv)`):

    awk -F'\t' 'NR>1{s=$2; while(match(s,/\[[0-9][0-9, ]*\]/)){c[substr(s,RSTART,RLENGTH)]++; s=substr(s,RSTART+RLENGTH)}} END{for(l in c){d++; if(c[l]>1)r+=c[l]}; print d, r}' run3/draws.tsv    # 76 290
    tail -n +2 run3/draws.tsv | cut -f2 | grep -o '\[[0-9][0-9, ]*\]' | sed 's/[^0-9]//g' | while read s; do echo $s | fold -w1 | sort | tr -d '\n'; echo; done | sort -u | wc -l    # 38

Bead lamina-lja is the rerun with hashed list seeds, as the new run directory `run4/`; the bar and every result of runs 1 to 3 are unchanged. The hashed seeding gives 221 distinct ordered lists over 55 item sets in the same 300 (127 instances recur, against 290), counted with the commands above on the lists of seeds 100 to 129. 221 is close to what independent draws allow: 75 draws of each length from the 30, 120, 360 and 720 ordered lists of length 2 to 5 give 222.6 distinct on average, because only 30 ordered lists of 2 items exist.

Not part of the verdict, reported beside it: the held-noise reading (noise on from step 0, the harsher one); how many lists the frozen field recognizes
(presented with no teacher and no search, it picks a chunk carrying the list's identity), which is the KG14 learner's question and not recall's.

## Before the study: the levers

Eight draws (seeds 11 to 18, not among the study's), trained once, 80 lists; recall rerun with one lever changed (`ListRecallStudy sweep`, run on chas as
`docs/list-store-recall/run.sh sweep3 8 sweep`, output in `sweep3/sweep.out`). Exact lists of 80:

| lever | values |
| --- | --- |
| cue input I, held 15 | 1e-9: 0 (from a first sweep over the same draws, stopped after this row); 1e-5, .001, .01, .1, 1, 10, 100: 80 each |
| cue held, units (I = 1) | 2: 80, 5: 80, 15: 80, 40: 80 |
| gate window | presentation 0 to 5L: 80; presentation and 5 of rest: 80 |
| noise | .015 aftercue 80; .03 aftercue 80 |
| b | .7: 80; .2 (Table 3): 44 |
| step of the recall run | 1000 and 2000 per unit: 80 each |

The controls held in every row: no M = 0 cue and no unlearned chunk performed anything. The held-noise reading is scored beside every row of the study, not swept.

The plateau is wide because of two things in the print. KG14's chunk cell is bistable (eq 6's self-excitation `30 |J| f(c)`, f half at .75): a cue that gets c past about
1e-3 takes it to .958 within 10 units and it stays there after the cue is released (the other chunks go negative, to about -1.35, and stay out of f1's reach). `ListStoreTest.theCuedChunkCellHoldsAfterTheCueIsReleased` measures the hold on one field (n = 6, seed 3, 1000 steps per unit): c is .9583 at the release and .9577 95 units later.
And f1 of eq 4 is half at 1e-6, a step for any c the field produces: the lower edge of the plateau is c reaching 1e-6 within the hold, which a cue of
1e-9 does not and 1e-5 does. The declared cue, I = 1 held 15, is 5 decades above the lower edge and inside the range tried; it is not tuned within it.
The calibration that moved from the first design: the earlier plateau was in units of 2 m_J of LIST PARSE's cell and had a lower edge at .75 and a failure below it;
this one has no gain edge anywhere a cue can reasonably be.

b = .7 (A.3 prose) is kept over Table 3's .2: at t = 35 Fig 12b's Y bars are matched to .018 at .7 and miss by more than .3 at .2
(`docs/masking-field/listparse-2008-port.md`); Table 3's .2 stores recency below the motor threshold (`ListParseSerialRecallSolverTest`); and with b = .2 the
read-back replays 44 of 80 lists, as in the first design.

## Result

Run 2 (`run2/`, rev 92ee7eb, chas, 2026-12-12), the declared protocol unchanged, the revised circuit (KG14's cued chunk cell drives the read-back). The rule stopped at block 3:
300 of 300 lists exact, Wilson interval [.959, 1.000] at z 3.582 (`KitSequential.zAtLooks` for 10 looks), lower bound at least .95: MET. 30 of 30 draws had every list exact.
Controls over all 30 draws: the M = 0 cue performed nothing in every cue; the cued unlearned KG14 chunk performed nothing in all 30 draws. Unsettled draws: 0. The held-noise reading also
replayed 300 of 300. The frozen field recognized 269 of 300 lists (the learner's gap, lamina-kz3).

Old and new, same 30 draws:

| | first design (run 1) | revised (run 2) |
| --- | --- | --- |
| read-back cell | LIST PARSE eq 5 cell over the committed chunk's item set, cued 2 x 2 m_J | KG14's committed chunk cell, its c_j through f1, cued I = 1 |
| exact lists | 300 of 300 | 300 of 300 |
| interval, z | [.959, 1.000], 3.582 | [.959, 1.000], 3.582 |
| stopped at | block 3 | block 3 |
| draws all exact | 30 of 30 | 30 of 30 |
| held noise | 300 of 300 | 300 of 300 |
| M = 0 cues performing | 0 | 0 |
| unlearned chunk performing | 0 of 30 | 0 of 30 |
| cue plateau | 2 m_J gain .75 to 4 (.5: 44 of 80) | I from 1e-5 to 100 (1e-9: 0) |

The two runs score the same lists on the same trained fields, so the equal counts are expected where the read-back saturates; what differs is the circuit and the plateau.

Run 3 (`run3/`, rev 639fe00, which contains the FP32 change 823144f, chas, 2026-12-12) repeats run 2 on the same seeds and protocol with the store and recall in float (RDR-102, "State in FP32"). The rule stopped at block 3 with the same result: 300 of 300 exact, [.959, 1.000] at z 3.582, MET; held noise 300 of 300; frozen-field recognition 269 of 300; no control performed; no unsettled draw. `run3/draws.tsv` is identical to `run2/draws.tsv` in every column, every draw, so the move from double to float changed no committed chunk, no recognition and no replay.

Run 4 (`run4/`, rev d88fdbd, which contains the hashed list seeding of 7ab218d, qwent, 2026-12-12, 16 minutes) is the rerun of the declared bar on lists drawn with the hashed seed (bead lamina-lja), the protocol, the circuit and the seeds 100 to 129 unchanged. Its 30 draws differ from run 3's by design: all 30 list columns differ, because the list seeding changed, and the 300 lists are 221 distinct ordered lists over 55 item sets, 127 instances recurring (run 3: 76, 38 and 290), counted from `run4/draws.tsv` with the commands above. The rule stopped at block 3: 300 of 300 lists exact, Wilson interval [.959, 1.000] at z 3.582, lower bound at least .95: MET. 30 of 30 draws had every list exact. Held noise 300 of 300; the M = 0 cue performed nothing in every cue; the unlearned chunk performed nothing in all 30 draws; unsettled draws 0, with 5 to 37 passes (run 3: 5 to 33) against the cap of 40, so the headroom is 3 passes. Committed chunks 13 to 37 per draw, 576 in all (run 3: 650), 1.9 per list. The frozen field recognized 250 of 300 lists (run 3: 269 of 300; the recognition gap is lamina-kz3, and its count moves with the lists). Runs 1 to 3 are unchanged. The interval treats list instances on distinct fields as independent, which is nearer true with 221 distinct lists than with 76, and still not exact: lists of one draw share a field, and only 30 ordered lists of 2 items exist, so no draw of 300 lists can be all distinct.

## Result of the first design (superseded; run 1)

The chunk layer was LIST PARSE's eq 5 cell over the item set of the committed KG14 chunk, cued with 2 x 2 m_J (departure 5 of the first design). Run 1 (`run1/`, rev f459fc2, chas, 2026-12-12), the declared protocol unchanged. The rule stopped at block 3: 300 of 300 lists exact, Wilson interval [.959, 1.000] at z 3.582
(`KitSequential.zAtLooks` for 10 looks), lower bound at least .95: MET. 30 of 30 draws had every list exact. Blocks 1 and 2 had not decided (100 of 100, lower bound .722;
200 of 200, .912).

Controls, over all 30 draws: the M = 0 cue performed nothing in every cue; the unlearned chunk performed nothing in all 30 draws. Unsettled draws: 0.
The held-noise reading (harsher) also replayed 300 of 300. The frozen field, with no teacher, recognized 269 of 300 lists (a chunk carrying the list's identity); recall does not depend on
that, and the gap is the learner's (bead lamina-kz3 open on it).

## Eq 3's top-down term during learning (RDR-102 critical assumption 9)

Declared 2026-12-12, before the run. The store omits eq 3's term `Σ_j f1(c_j) M_ji` (as G08 does in Figs 6 to 9, its performance simulations on novel sequences); RDR-102 assumed (critical assumption 9) that leaving it out does not change the learned rows materially. The check
is a study lever, off by default (`ListStore.learnTopDown`, fed by `ListRecall.cuedF1`; no kit code): the term is added to layer 6 by operator splitting at the step, as recall adds it, from the committed chunk's cell
(f1 of its activity c_j in KG14's field, cued as recall cues it, so f1 is at its saturated value from the first step on) and the chunk's current row M_j, held for a presentation and replaced by the time mean of Y over that
presentation (eq 8's limit as a2 goes to 0; RDR-102 erratum), starting from the A.5 initial weight (.001), for presentations until no tap changes by more than 1e-6 (at most 60). Seeds 11 to 18 (the calibration seeds; 80 lists), the lever off and on over the same trained draws.

Declared tolerance: for every list, the largest absolute difference between the rows with the term on and off, over the list's committed chunks, at most 1e-2 of the largest tap of the row with it off, and exact replay on the
80 lists unchanged. The falsifier: any list over the tolerance, or exact replay below 80 of 80. Recorded per list: the absolute and relative differences (also the difference after the first presentation, and per tap), exact replay, held
noise, the M = 0 cues that performed, and per draw the unlearned-chunk control. The lever off must leave the default path bit for bit: the first 3 draws of the bar (seeds 100 to 102) are rerun on the revision and compared with
`run3/draws.tsv`. Run: `docs/list-store-recall/run.sh topdown 8 topdown` under `lab-remote`.

### Result of the check

Run `topdown/` (rev 5fa195e plus the lever, qwent, 2026-12-12, 11 minutes), seeds 11 to 18, 80 lists in 8 draws, all 8 draws settled. The falsifier fired on both counts.

| | term off (default) | term on during store |
| --- | --- | --- |
| exact replay | 80 of 80 | 0 of 80 |
| held noise | 80 of 80 | 0 of 80 |
| M = 0 cues that performed | 0 | 0 |
| unlearned-chunk cue performed | 0 of 8 draws | 0 of 8 draws |

Row difference, on against off, per list over the list's committed chunks (`topdown/topdown.tsv`):

- The largest absolute difference of a tap is .80 to .87 in every list; the largest tap with the term off is .23 to .32. Relative to the largest tap, the difference is 2.73 to 3.50 (declared tolerance .01): all 80 lists are over it, none within.
- After the first presentation only, from the A.5 initial weight, the difference is 1.98e-2 to 4.13e-2 of the largest tap, so the first presentation is already over the tolerance, before the rows are iterated.
- The rows settle (the last presentation changed no tap by more than 5e-7; 11 to 15 presentations, no unsettled row), and they settle somewhere else: a tap that the default path leaves at the 1e-12 floor (an item not on the list) is about .86 afterwards. The per-tap relative difference is 8e11 and carries no more than that.
- f1 of the cued cell was at least .999999 over the whole window, so the term was at full strength throughout; with a gain of 1 and eq 3's passive decay of .1, a nonzero M raises Y, and Y raises the next M, so the rows grow from the initial weight until every item is stored at about the same level. That reading of the mechanism is not isolated by a separate run.

With the term on, the read-back no longer carries the list: the cued chunk does not perform it in any of the 80 lists, with or without noise.

The lever off is the default path: the first 3 draws of the bar (seeds 100 to 102) rerun on this revision give `topdown/offcheck/draws.tsv` identical to the first three draws of `run3/draws.tsv` (30 of 30 exact, held noise 30 of 30, recognized 26 of 30).

Limits. The feed is the cued cell's f1, held at its saturated value from the first step, and the rows were iterated over 11 to 15 presentations; KG14's own trajectory during a presentation (the chunk cell rising as the items load) was not run, so the term is at its largest here. The term at the print's own gate (C near 1e-7, f1 near 1e-3) was not run either. Replay from the first-pass rows (which differ from the default rows by 1.98e-2 to 4.13e-2 of the largest tap) was not scored. The optional checks for these were not run. RDR-099 found a phantom item written into layer 6 by uniform M through eq 3's term (Gap 4) only with working memory carried over between presentations; in its reset runs, from rest, "no takeoff occurs" over 50 presentations (discovery 7; OR-6 did not expect the term's reading "to decide the outcome" there), and those runs are at the print's own gate (peak C under 2.5e-7), the case not run here. The failure measured here is a different mechanism by the reading above, which this run does not isolate. What is established is that this circuit, with the committed chunk cell active, does not learn the same rows with the term on at full f1 (f1 of at least .999999 from the first step, 11 to 15 presentations), and that the default path's omission of the term is what lets the rows stay selective in that regime.

## Engineered departures

1. The gate of the outstar is KG14's commitment, not `f2(C_j)`. At the printed gate (C near 1e-7, f2 near 1e-6) eq 8 needs 1e6 to 3.5e6 presentations at a2 = 1
   and learns nothing in 100 (review of the design, finding 2), and LIST PARSE's own field mixes overlapping lists (findings 3 and 4).
2. M is set to the time mean of Y under the gate over the window, `∫ g Y dt / ∫ g dt`, from one presentation. a2 = 1 is printed, and the time mean is eq 8's limit as a2 goes to 0, not its endpoint at a2 = 1
   (`ListStoreTest.theRowIsTheFixedPointOfEq9` integrated eq 8 at two small a2 and reaches it to 4e-3; RDR-102's erratum and `ListStoreTest.theMeanAndTheEndpointOfListsOfTwoToFiveItems` give the difference).
3. The presentation that teaches M omits the top-down term. G08 omits it in Figs 6 to 9 (A.3), performance simulations on novel sequences; whether it omits it elsewhere is unsettled. Every presentation starts from rest, which keeps working-memory carry-over out of the next presentation (RDR-102 critical assumption 10). With the term off no learned row can enter Y: `ListStore.fixedPoint` builds a fresh circuit and calls `circuit.reset()` on each call (`ListStore.java` 177-179), and the route by which a row enters Y, the `f1 * row[i]` feed (line 201), exists only under `learnTopDown`. Measured (seeds 11 to 18,
   "Eq 3's top-down term during learning"): with the term on during store (f1 at least .999999 from the first step, rows iterated over 11 to 15 presentations) the rows differ by 2.7 to 3.5 times the largest tap and replay falls to 0 of 80, so the omission is load-bearing at full f1; the print's gate and first-pass replay were not run. The print's gate has since been run ([readback-strength](readback-strength/README.md), 2026-12-25): replay stays at 80 of 80 for f1 up to .03.
4. The cue is an external input applied at the step by splitting; eq 5 has no input slot.
5. Eq 3's term is added to layer 6 by operator splitting, with c_j of KG14's chunk cell as the signal's argument; LIST PARSE's own chunk layer is not used in recall. KG14's cell has no
   bottom-up filter from layer 6 here (working memory is empty), so the field does not depend on layer 6.
6. The field of KG14 is extended to lists of 5.
7. Presentations start from rest: the rest between learning presentations the review asks for (finding 10), to keep working-memory carry-over out of the next presentation (RDR-102 critical assumption 10). A learned row enters Y only under `learnTopDown`, not on the default path.

## Reproduce

`lab-remote -c lab-m --fetch target/list-store-recall/<tag> -- bash docs/list-store-recall/run.sh <tag> 8 > lab-out/list-store-recall-<tag>.log 2>&1`, or the
slow test `ListRecallStudyTest#theBar` under `-Dsurefire.excludedGroups=none`. Default suite: `ListRecallStudyTest` (3 draws of 6 lists over 5 items),
`ListStoreTest`, `Kg14ListCapTest`.

## Review of the design (2026-12-12)

A review of the first design (T2 `lamina/design-list-store-recall`) ran probes in `RecallProbe.java` (q1, q1b, q2, q2b, q2perm). The cue was applied by splitting, and dt 5e-4 and 5e-5 agree.

Read-back. With M at eq 8's fixed point (first-design wording, marked 2026-12-13: the row is the time mean of Y, eq 8's limit as a2 goes to 0, and the figures below are for that row; see RDR-102's erratum), a cue held 15 units and V_m at 10 gives Y = .82 .79 .75 .63 for L = 4, compressed from M* = .38 .32 .25 .15 but monotone. The motor performs exactly for L = 3, 4 and 5, 30 of 30 per length under after-cue noise .015. f1 is not a step in practice: self-inclusive masking pins the cued C_j at the knee, and the read-back is graded in the cue up to about 2 m_J, saturating above. A 1-unit cue performs only the first two or three items. The controls M = 0 and an unlearned chunk perform nothing.

Gate. At a2 = 1 the gate f2(C ~ 1e-7) ~ 1e-6 gives 1e6 to 3.5e6 presentations to learn n = 99; after 100 presentations M ~ .001 and no cue performs anything. This is the blocker behind departure 1.

Chunk formation. The G08 field has one prewired chunk per item set. With uniform W, a list's own chunk wins 8 of 11 overlapping lists; the three misses are supersets ([1,2] to {0,1,2}, [3,4], and [2,4,0] to {0..4}). At the eq 6 fixed point of W, own chunks win 4 of 11 and one two-item chunk captures 7. Lists with the same item set are twins: identical gate and M*, and [1,0] reads back as [0,1]. Departure 1 and the D4 rule must therefore exclude same-item-set lists.

Perseveration (first design; in the revised design KG14's chunk cell holds after the cue is released, see "Before the study: the levers"). The cued chunk falls off the knee when the cue ends (self-excitation .001 J is well below 2 m_J), and the read-back list is then held by the X-Y loop, so the order holds to V_m at 60. The motor gate is shut during performance because IOR sits in F (eqs 9 and 14), so nothing is re-instated. Releasing V_m reopens the gate and reloads F from Y, which gives an extra performance whether or not the chunk is on. With W at its fixed point, a prefix chunk resonates after the cue and holds item 0 high. The printed equations say nothing about chunk activity during recall.

Which Y. Eq 8 learns the f2-weighted time average of Y while the gate is open (first-design wording, marked 2026-12-13: that holds as a2 goes to 0; at the printed a2 = 1 the endpoint of M is weighted to late Y, see RDR-102's erratum). The own chunk opens mainly in its own window, so M* is steeper than Y at the end of the window (.38 .32 .25 .15 against .39 .34 .29 .23). All variants perform the same. Eq 8 is not competitive: the own list is only 16 to 81 percent of a chunk's gate integral over the training set, and 3 of 11 chunks' M* read back a wrong order (4 of 13 counting twins).

Open items from the review: f2 is printed (eq 7, half-saturation 1e-5) and not open; a2 needs 1e5 to 1e6 or another remedy; W stays frozen at the printed rate, and W* collapses selection; the cue must be held until Y crosses .165 and scaled to 2 m_J; V_m must be held through scoring; prefix completion cannot work at W = .001; b = .7 (A.3) against Table 3's .2 sets the X-Y loop; rest between learning presentations (finding 10).
