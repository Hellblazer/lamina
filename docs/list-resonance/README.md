# lamina-uii: KG14 chunks resonate with laminar working memory

Declared before any run of this study, except criterion (c)'s scoring, which was revised on 2026-12-13 after one run had been launched and stopped unread, and the three reported-only controls of lamina-c5b, declared on 2026-12-13 after a second grid (tag lamina-tud-2) was launched and before its output was read (see "Readings fixed after acceptance"). Bead `lamina-uii.1` (tracking bead `lamina-uii`). The RDR is
`docs/rdr/RDR-103-laminar-resonance-between-list-chunks-and-working-memory.md`, accepted; the section "Pre-declared criteria" (lines 422 to 520) is
copied below as it stood at acceptance, with the store, gate and clock rows from lines 343 to 420 and the run command and phase rules from lines 888 to 909. Where the RDR leaves a reading open, the reading is listed under "Readings fixed after
acceptance": it is fixed there, in this file only, with its decision bead and date, before the first run that uses it, and stays listed as open until then. A criterion that changes after data are in is reported under both forms and needs a revision of the RDR (lines 424 to 426).

## Question

RDR-102 closed the store and recall of lists with the loop open: layer 6 does not feed KG14's field back. This study closes it. Each KG14 chunk gets a
habituative gate z_J on its self-excitation and on its read-back into LIST PARSE's layer 6. The study asks three things. Does recall of RDR-102's bar
still hold with the loop closed (criterion a)? Does the modulatory top-down keep the stored rows selective (criterion b)? When a list is presented as a
prefix P and then a final item, does the chunk of P give way to the chunk of the longer list L after a delay, and only in the window the gate opens
(criterion c)? The scoring reads two snapshots of the chunk field, at the final item's onset and at readout. They show whether P led at the first and L at the second;
they do not show a trajectory, so a transfer is not by itself a finding that P "gives way after a delay".

## Fixed for the study

The third column cites lines of the RDR. A value that a later phase chooses by a declared rule appears here as the rule, with no value.

| Item | Value | RDR lines |
| --- | --- | --- |
| Criteria declared first | Declared before any run, except the revision of criterion (c) of 2026-12-13 and the three reported-only controls declared the same day after a second grid (tag lamina-tud-2) was launched and before its output was read (see "Readings fixed after acceptance"). A criterion that changes after data are in is reported under both the old and the new form, and the change needs a revision of the RDR. Each criterion states what must be present and what must be absent. | 424-426 |
| Gate | For every chunk J, dz_J/dt = ε (1 − z_J) − z_J (λ [c_J]⁺ + μ [c_J]⁺²), ε = .01, λ = .1, μ = 3, z_J(0) = 1: `Kg14Params.EPS`, `LAMBDA`, `MU` (eq 7 p. 010). No change to ε, λ or μ follows any outcome. | 343-346, 519 |
| Seeds, calibration | 11 to 18 (RDR-102's sweep seeds) and nothing else. Seeds 100 and on are used by the held-out recognition check only for 3 draws, recognition only. | 430, 391-392 |
| Seeds, criterion (a) | 100, 101, and on, RDR-102's bar seeds, so that (a) compares draw for draw with RDR-102's run 3. The list stream is run 3's unhashed form (see "List streams" below). | 430-431 |
| Seeds, criterion (c) | 200, 201, and on, with the list stream seeded by the hashed form of lamina-lja (see "List streams" below), so that adjacent seeds do not repeat lists. | 431-432 |
| Seeds, criterion (b) | 11 to 18, because Key Discovery 13 used them; (b)'s comparison calibrates nothing and runs before Phase 3's calibration. | 432-433 |
| g_X | One gain from LIST PARSE's layer 4 X onto the range KG14's gains were calibrated in, chosen once, before any scored run, by the recognition sweep in the next row. No value is given here. Marked as calibrated in the code with the rule. | 386-394 |
| g_X sweep | Seeds 11 to 18; g = .0845 × {1/64, 1/32, 1/16, 1/8, 1/4, 1/2, 1, 2, 4, 8}; the loop feed with the bottom-up sum and the feedforward off-surround. Recognition is the largest chunk above .2 (`Kg14Params.THRESHOLD`), read 10 time units after the presentation ends (the settled chunk). RDR-102's recognition measure is the first crossing (`Kg14Readout`: the largest chunk at the first step with some c above .2); it is reported beside the settled reading on the same draws. g_X is the gain with the most lists recognized; ties go to the smaller gain. | 388-390 |
| g_X held-out check | The chosen gain is checked on seeds 100 and on, 3 draws, recognition only, no replay scored. It must recognize at least half of the lists that STORE 2's x recognizes on the same draws, read the same way. If it does not, Phase 3 stops and the RDR is revised before any scored run. The half is a declared choice, not a derived threshold. The 61 of 80 for x on seeds 11 to 18 is a spike measurement (spike D), not the bar. | 390-394 |
| Clock | One time unit serves both circuits. LIST PARSE presents an item every 5 units; KG14's chunk dynamics (eq 6's time scale 4) run on that clock. The delay d is the silence added after the last prefix item's interval. Spike C's delays were on KG14's 1.5-unit item clock and are not carried over by value. | 394-398 |
| Store, reading b1 | For each list of a draw, in the draw's list order, the list is presented from rest to LIST PARSE with the loop closed and the gates on; the rows learned so far in the draw are in place; the committed chunk's row is set to the time mean of Y over the window, eq 8's limit as a2 goes to 0 (RDR-102 departures 1 and 2; its erratum records that at the printed a2 = 1 the endpoint of M differs from this mean), and the presentation is repeated with the new row until no tap changes by more than 1e-6, at most 60 times, as `learnTopDown` does. The outstar's gate stays the commitment. This is reading b1. Reading b2 is the comparison with Key Discovery 13: the feed is only the committed chunk's f1, cued and saturated from step 0, exactly as `learnTopDown` with `cuedF1`, with H(Y_i) added and the loop open. b2 changes one thing from KD 13, the H factor. Twin rows settle in chunk-index order; a row still changing after 60 passes is used and its passes and change recorded, not counted as a failure of (b) (lamina-uii.1.4.3, lamina-chd, 2026-12-13). | 415-420 |
| Criterion (a), arms | The protocol is RDR-102's table "Fixed for the study" (`docs/list-store-recall/README.md`), unchanged, on two arms. a1: gates on (self-excitation gated, cue-phase read-back ungated: an engineered bypass) and loop closed, rows from RDR-102's default store. a2: the same, rows from the b1 store. a2 is the RDR's recall claim; a1 separates the recall-side change from the learning-side change. Spike A's gated cue read-back (0 of 80) is not an arm. | 435-438 |
| Criterion (a), present | Every list exact. The stopping rule is RDR-102's: blocks of 10 draws, at most 10 blocks, Wilson at the look's z (`KitSequential.zAtLooks`), MET at a lower bound of at least .95. An arm holds when the rule stops MET at block 3 with 300 of 300 exact. Any miss among the first 300 is the falsifier, even if the rule would later stop MET. | 440-442 |
| Criterion (a), absent | The M = 0 cue performs nothing in any cue, and the unlearned chunk performs nothing in any draw. A nonzero count fails the arm. | 443 |
| Criterion (a), control | With every option off, the first 3 bar draws give a `draws.tsv` equal to the first three draws of RDR-102's `docs/list-store-recall/run3/draws.tsv`, as the top-down off-check did. Run 3 was made at rev 639fe00, with `Kg14Params.LIST_CAP` = 5. | 444-445 |
| Criterion (a), reported only | The held-noise reading and frozen-field recognition, beside the score. | 447 |
| Criterion (b), b2 against Key Discovery 13 | Seeds 11 to 18, 80 lists. Present: exact replay from the b2 rows in 80 of 80 lists (Key Discovery 13: 0 of 80). Absent: no tap of an item not on the list exceeds 1e-2 of the row's largest tap (Key Discovery 13: about .86, against a largest tap of .23 to .32). Either failure is the falsifier. | 451-452 |
| Criterion (b), b1 on the bar | b1's present and absent requirements are criterion (a)'s arm a2, plus the same off-list tap bound on every stored row of the 300 lists. | 453 |
| Criterion (b), on-list gradient | Present, on b2 and on b1: in every list, the on-list taps of the stored row are in the same order as the default row's (the earlier item stored higher). The largest tap of each stored row is reported against the default row's. | 454-456 |
| Criterion (b), reported only | The largest tap difference between the b1 rows and RDR-102's default rows, as a fraction of the largest tap, per list; the passes to settle; held-noise replay beside exact replay. | 457-459 |
| Criterion (c), draw | n = 6 items; 5 prefix pairs per draw. A prefix pair is a list P of 2 to 4 items and the list L that is P followed by one more item, the final item. Item sets differ between pairs. The draw's 10 lists are trained by RDR-099's learner as in RDR-102, and rows are stored for every committed chunk. A pair counts only if both P and L have a committed chunk; a pair without one is a miss, not dropped, and is not screened. The only exclusion is the screen. Drawn pairs are all pairs drawn; screened-out pairs are those that fail the screen; scored pairs are the misses plus the pairs that pass the screen. Every rate, bound and denominator of (c) is over scored pairs, except the screen pass rate and the screened-out count, which are over drawn pairs (lamina-uii.1.4.5). | 463-468 |
| Criterion (c), screen | P alone is presented under condition C1, with no final item, and read 10 time units after the time the final item would have come at d = 0. The pair is scored only if one of P's committed chunks is the largest chunk and above .2 at that reading (ties within 1e-5 count as the largest). A pair with both chunks committed whose prefix alone is led by any other chunk is screened out: counted and reported per draw, neither a transfer nor a miss. The loop-closed pass rate is reported, not assumed equal to spike C's 29 of 40. The screen is applied once per pair, and the same pairs are scored under G, C1, the foil and d_late. The screen pass rate and the screened-out count are over drawn pairs (lamina-uii.1.4.5, lamina-slm, 2026-12-13). The screen uses the tie-counting winner under both readings. | 469-475 |
| Criterion (c), presentation | With working memory at rest, P's items are presented to LIST PARSE at the store's item timing, then silence for a delay d, then the final item for one item duration. Loop closed. No noise. Rows are the b1 store's; the screen, C1, the foil and d_late runs use the same rows. | 476-477 |
| Criterion (c), readout | "P's committed chunk" means any one of P's committed chunks, and likewise for L. Ties within 1e-5 count as the largest chunk. The early winner holds if at the final item's onset one of P's committed chunks is the largest chunk and above .2. The takeover holds if, 10 time units after the final item's onset, one of L's committed chunks is the largest chunk and above .2. A transfer is a pair in which both hold. The order the motor side performs after V_m rises is recorded, not scored. Declared form; the strict form decides, see "Readings fixed after acceptance". | 478-482 |
| Criterion (c), conditions | G: gates on. C1: the per-chunk gates z_J, on the self-excitation and on the read-back, held at 1 (λ = μ = 0 for z_J); the per-item gates Z^X and eq 7's Z stay on as in G, so C1 differs from G in z_J alone, and T1 and T2 credit z_J, on the self term and the read-back together. A condition that holds z_J on the self term alone, on the read-back alone, or Z^X alone is not declared: it needs a new condition and is left; spike A2 and the cARTWORD probe leave open which of the two z_J uses does the work. Two conditions are added on 2026-12-13 (lamina-tud), reported only: self-only and read-back removed (see "Readings fixed after acceptance"). C0: loop open, gates off (the RDR-102 field), reported only. | 484-487 |
| Criterion (c), delay grid | d ∈ {0, .5, 1, 2, 4, 8, 16, 32} time units on the declared clock. | 488-489 |
| d_in | The rule, with no value: on the calibration seeds (5 pairs per seed, 40 drawn pairs), the smallest grid delay at which condition G gives a transfer in at least 95% of the scored pairs. The value is written into this file in Phase 3, before Phase 4. Nothing else is chosen on the calibration seeds. Declared form; the strict form decides, see "Readings fixed after acceptance". | 489-492, 888-892 |
| d_late | The rule, with no value: on the calibration seeds, the smallest grid delay above d_in at which G gives a transfer in at most 5% of the scored pairs. The value is written into this file in Phase 3, before Phase 4. Declared form; the strict form decides, see "Readings fixed after acceptance". | 491-492, 888-892 |
| Criterion (c), present | Scored at d_in on seeds 200 and on: transfer under G among the scored pairs. Blocks of 10 draws (50 drawn pairs), at most 10 blocks (500 drawn pairs), Wilson at `KitSequential.zAtLooks` for 10 looks, taken on the scored pairs of the blocks so far. MET when the lower bound is at least .90, NOT MET when the upper bound is below .90, UNDECIDED at the cap. A miss gets no run under G, C1, the foil or d_late; it counts as a non-transfer under G and as zero in each absent count (lamina-uii.1.4.5, lamina-slm, 2026-12-13). Declared form; the strict form decides, see "Readings fixed after acceptance". | 493-494 |
| (c-i) | Absent: a transfer under C1 at d_in, so the takeover is credited to z_J. The count must be zero over every scored pair. Declared form; the strict form decides, see "Readings fixed after acceptance". | 495-496 |
| (c-ii) | Absent: under G at d_in, at readout (10 time units after the final item's onset), a wrong winner. The largest chunk above .2, with ties within 1e-5 counted as the largest, is a chunk of which neither it nor any chunk tied with it is one of P's or L's committed chunks. No chunk above .2 is no winner and does not count; a tie that includes one of P's or L's committed chunks does not count. Scored with the tie-counting winner under both readings. | 496-499 |
| (c-iii) | Absent: a foil run, under G at d_in, in which the final item is one item, drawn from the draw's seeded stream, that makes no stored list with P (a pair with no such item has no foil run and is not counted). At readout the largest chunk above .2, with the same tie rule, is a chunk whose item set is not a subset of the presented items (P's items and the foil item), no tied chunk being such a subset. Eligible foils: P's items plus f are not the item set of any stored list; f is drawn last in the draw's stream; each draw reports foil runs made, pairs with no eligible foil, and foil readouts with a chunk above .2 (lamina-uii.1.4.6, lamina-8tb, 2026-12-13). Scored with the tie-counting winner under both readings. | 499-501 |
| (c-iv) | Absent: a transfer under G at d_late, the closed window of GM00's 75 ms case. Declared form; the strict form decides, see "Readings fixed after acceptance". | 502 |
| Criterion (c), controls | Before any outcome is read: C1 is bit-identical to the same run with the gate option off. The early-winner rate under G and the number of screened-out pairs per draw are reported, because a low rate empties the test. The early-winner rate is over scored pairs (lamina-uii.1.4.5, lamina-slm, 2026-12-13). Declared form; the strict form decides, see "Readings fixed after acceptance". | 504-505 |
| Outcomes of (c) | In order; the first that applies is the outcome. T0, no outcome: a control fails, or the harness refuses a missing record; fix the harness, never the model, and rerun. T4, not found: no grid delay gives a transfer in at least 95% of scored calibration pairs under G (no d_in exists and the scored run is not made), or the rule stops NOT MET. T2, not credited to z_J: (c-i) is nonzero. T3, wrong winner: (c-ii) or (c-iii) is nonzero. T1w, transfer without a closing window: present MET, (c-i) to (c-iii) zero, and either no d_late exists in the grid or (c-iv) is nonzero. T1, found: present MET and (c-i) to (c-iv) all zero. T5, undecided: the rule reaches the cap undecided with (c-i) to (c-iv) zero. These are the declared forms; the strict form decides, with the outcomes of version 3 (T5w and T5n added, the closure a rate bound), see "Readings fixed after acceptance". | 507-516 |
| After an outcome | T5 is reported as undecided, not as a failure. Every outcome closes the transfer question for this RDR. No change to ε, λ, μ, g_X or the grid follows an outcome; a further lever (a reset, a threshold on the read-back signal) is a new RDR. If no d_in exists, the outcome is T4 and Phase 4 runs criterion (a) only. Declared form; the strict form decides, see "Readings fixed after acceptance". | 518-520, 890-892 |
| Run command | `lab-remote -c lab-m --fetch target/list-resonance/<tag> -- bash docs/list-resonance/run.sh <tag> 8 <mode> > lab-out/list-resonance-<tag>.log 2>&1`. `docs/list-resonance/run.sh` is the declared command (26c3edd); its modes are offcheck, b2, calibrate, bar-a1, bar-a2, probe-grid and probe. | 908-909 |

## Harness protocol and limits

This retrospective description was added on 2026-12-18 in `5c9e4f5`, after the spike C and b2 runs. The criteria and their amendments are recorded separately above and under “Readings fixed after acceptance”.

The harness couples KG14 and LIST PARSE by split updates on LIST PARSE's clock. It writes .1-amplitude item pulses lasting one time unit, with onsets five units apart. In transfer, the final pulse starts after the last prefix item's five-unit interval plus the specified delay. The harness chooses the input timing, the learning window and which gates apply in each phase. See the table above and [`ListParseProtocol`](../../src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseProtocol.java).

During a b1 storage pass, the circuits start from rest. Each step writes the external input for that instant, then samples pre-step layer 6 activity `Y` into the running average for the teacher-assigned row while its commitment window is open. The window runs from time 0 up to five times the list length. The harness then computes `f1` from the current KG14 chunk state, applies read-back from the current matrix into layer 6, applies the loop terms from layer 4 to KG14, steps KG14, and steps LIST PARSE. This order puts the read-back after the sample used for storage. [`ResonantList.java:571–604`](../../src/main/java/com/hellblazer/lamina/cortical/listparse/ResonantList.java#L571-L604), [`ListRecallStudy.window`](../../src/test/java/com/hellblazer/lamina/cortical/kg14/ListRecallStudy.java#L292).

The teacher assigns the row and the commitment window determines when it receives samples, regardless of which chunk leads. In b1 each row is iterated against the rows already in place, in draw order and then chunk-index order for twins. Earlier rows stay as stored while later rows change the feedback matrix. The per-row change at settlement therefore measures convergence against the matrix in place at that write. Convergence against the completed matrix and sensitivity to storage order remain unmeasured here. [`ListStore.learnResonantDraw`](../../src/main/java/com/hellblazer/lamina/cortical/listparse/ListStore.java#L162-L217).

Criterion (a) starts with the committed chunk identity as a cue. During that cue, read-back bypasses the chunk gate while self-excitation stays gated. The result measures motor replay given that identity. Criterion (c) presents item pulses and scores chunk leaders at two instants on frozen rows. Motor order is recorded separately from that score. The screen selects eligible pairs and the five pairs per draw share the same trained field and rows. The Wilson bound on scored pairs treats pairs as independent, although pairs within a draw can be dependent. Together these measurements leave autonomous chunk selection followed by exact motor replay unscored.

### Structure of the public datasets

- In spike C, deduplicate by `(seed, pair)` and compare each prefix `P` with the trained lists one item longer than `P` in its draw of ten lists. The ordered prefix singles out the intended extension `L` in 40 of 40 pairs. Prefix item-set inclusion plus length singles it out in 28 of 40 pairs. These are counts of candidate lists in the public spike-C inputs, independent of chunk activity and criterion (c) scoring. A unique candidate gives a simpler way to identify `L` from the presented prefix and the trained lists, leaving open whether the circuit uses that information. [Spike C `transfer.tsv`](spikes/c-takeover-no-gates/transfer.tsv).
- The b2 table records 131 committed chunk rows from 80 lists. Reindex each row's on-list taps by `list_items`, in presentation order. At the precision printed in the table, each condition has one on-list template per length, with 26 rows of length 2, 55 of length 3, 31 of length 4 and 19 of length 5. This regularity under fixed timing motivates a length-specific positional baseline. It leaves open how the rows behave under different timing or interference. [b2 `modulatory.tsv`](b2/modulatory.tsv).

## List streams

Three list streams occur in the study, and they are not the same.

Criterion (a), seeds 100 and on. The list stream of RDR-102's runs 1 to 3 is `new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17)`
(`docs/list-store-recall/README.md` line 42), the form at `ListRecallStudy.java` line 53 up to commit 7ab218d^. Adjacent seeds give shifted copies of one
stream, so the 300 lists of the bar are 76 distinct ordered lists over 38 item sets (Key Discovery 16, RDR lines 221 to 223). Commit 7ab218d (lamina-lja)
changed `ListRecallStudy.lists` to the hashed form, so a harness that calls it today does not reproduce run 3's lists. Criterion (a) compares draw for draw
with run 3 and needs the unhashed form: the Phase 2 harness carries that stream for (a); the gates and `ResonantList` do not exist at run 3's revision 639fe00, so running there is not an option. Which stream the g_X held-out check on seeds 100 and on draws is not fixed by the RDR; it is run 3's unhashed stream, fixed under "Readings fixed after acceptance" (lamina-usq). The off-check in
criterion (a)'s control compares with `run3/draws.tsv` and holds only on the unhashed form.

Criterion (c), seeds 200 and on. The hashed form, which is what `ListRecallStudy.lists` draws today (`ListRecallStudy.java` lines 51 to 59):
`new SplittableRandom(new SplittableRandom(seed).nextLong())`, the splitmix64 finalizer of the seed. It is not the form of `TransferSpike`
(`kg14/spike/TransferSpike.java` line 42, `seed * 1_000_003L + 12_345L`). This is stated before any seed from 200 is drawn.

Calibration and criterion (b), seeds 11 to 18. The RDR names the seeds and not a stream. The records it cites for these seeds were made before 7ab218d: spikes A, A2, B and D (revs before 7ab218d, each drawing its lists with `ListRecallStudy.lists(6, 10, seed)`), spike C (its prefix pairs come
from `TransferSpike.pairs`, `seed * 1_000_003L + 12_345L`, `TransferSpike.java` line 42, which 7ab218d did not change, so its 29 of 40 reproduce), Key Discovery 13's 0 of 80, and STORE 2's x recognizing 61 of 80. A rerun of those today draws different lists for
seeds 11 to 18 in spikes A, A2, B and D, so the figures 61 of 80, 17 of 80 and 0 of 80 are properties of the older 80 lists and are not expected to carry over to the new ones. The
held-out check and the half-of-x rule are relative to STORE 2's x on the same draws, so they are well posed on either stream. Which stream Phase 3 draws
for 11 to 18 is a harness reading the RDR does not fix; it is the unhashed stream, fixed under "Readings fixed after acceptance" (lamina-usq).

## Spikes

The records the RDR's key discoveries rest on, each with a README and the host and revision it ran at. They ran before this file, on seeds 11 to 18,
with the harness `docs/list-resonance/spikes/run.sh`.

- [a-gate-readback](spikes/a-gate-readback/README.md): the gated cue read-back (0 of 80), the reason the cue read-back is ungated.
- [a2-gate-load-hold](spikes/a2-gate-load-hold/README.md): the gated read-back leaves the gradient under-loaded; exact replay by cut time.
- [b-modulatory-store](spikes/b-modulatory-store/README.md): the modulatory store, reading b2 (Key Discovery 13's comparison).
- [c-takeover-no-gates](spikes/c-takeover-no-gates/README.md): the takeover window with no gates; the 29 of 40 pairs that pass the screen.
- [d-x-amplitude](spikes/d-x-amplitude/README.md): X is about 10 times STORE 2's x; recognition through x, the replace feed and the loop feed.
- [run.sh](spikes/run.sh): the spike runner.

## Step cost (Phase 1 Step 3)

Run on chas (AMD Threadripper PRO 3975WX, OpenJDK 25.0.5.1) under `lab-remote -c lab-m`, 2026-12-13, with `bench/run.sh`: `Kg14StepBenchmark.roleKernel`
at the commit before Phase 1 (487e27c) and after it (c5c13d8), `roleKernelGated` after it, and `GateSetBenchmark.update` alone; JMH 2 forks, items 6,
maxList 4 (516 chunks) and 5 (1,236 chunks). Records: `bench/kg14-before-487e27c.json`, `bench/kg14-after.json`, `bench/gateset.json`, `bench/host.txt`,
`bench/revisions.txt`. Nanoseconds per step, with JMH's error.

| chunks | batch | default before | default after | gates on | gates on over default after | `GateSet.update` alone |
| --- | --- | --- | --- | --- | --- | --- |
| 516 | 1 | 34,088 ± 529 | 33,656 ± 283 | 37,791 ± 280 | +12.3% | 6,128 ± 26 |
| 1,236 | 1 | 77,243 ± 300 | 76,784 ± 1,276 | 89,625 ± 579 | +16.7% | 14,829 ± 352 |
| 516 | 3 | 86,804 ± 2,675 | 88,007 ± 2,559 | 101,035 ± 4,804 | +14.8% | 17,963 ± 542 |
| 1,236 | 3 | 203,185 ± 1,381 | 205,334 ± 5,339 | 238,309 ± 8,254 | +16.1% | 43,082 ± 615 |

The default path before and after the change agrees within the benchmark's error at every size and batch (the largest difference, 2,149 ns at
1,236 chunks and batch 3, is inside the after run's error of 5,339), which is the rule of Phase 1 Step 3. The reference "before" is the run at 487e27c on
the same host in the same session, not the records in `docs/laminart/bench/kit-costs/`, which are of other field sizes. The gates add 12% to 17% to a
step. `GateSet.update` timed alone costs more than the difference between the gated and the default step (6,128 ns against 4,135 ns at 516 chunks,
batch 1); the isolated benchmark does not share the step's warm cache, so it bounds the gate's cost from above rather than splitting the step.

## Readings fixed after acceptance

Each reading is recorded here, with the decision bead that made it, before the first run that uses it.

Fixed on 2026-12-13:

- The b1 store for twin chunks and unsettled rows (lamina-uii.1.4.3, resolving lamina-chd). Twin rows settle one at a time in chunk-index order, each with the rows already learned in the draw in place (RDR line 416). A row still changing by more than 1e-6 after 60 passes is used as it stands, and its pass count and last change are recorded, as `learnTopDown`'s `TopDownRow` does; it is not counted as a failure of (b).
- The scored-pair terms of criterion (c) (lamina-uii.1.4.5, resolving the harness half of lamina-slm). A miss, a pair with no committed chunk, gets no G, C1, foil or d_late run: it counts as a non-transfer under G and as zero in each absent count. The screen pass rate and the screened-out count are taken over drawn pairs. The early-winner rate reported under the controls is taken over scored pairs.
- The foil of (c-iii) (lamina-uii.1.4.6, resolving the harness half of lamina-8tb). A foil f is eligible when P's items plus f are not the item set of any stored list (the item-set test, not the ordered one, because a KG14 chunk answers to an item set, so a reordering of a stored list is not a foil). The foil item is drawn last in the draw's seeded stream, so it shifts no pair or training list. Every draw reports the foil runs made, the pairs with no eligible foil, and the foil readouts with a chunk above .2.
- Foil details (lamina-uii.1.4.6, lamina-8tb), fixed later on 2026-12-13: "any stored list" means all ten lists the draw trained, committed or not; the foil is uniform over the eligible items, index floor(u × count), with exactly one random number taken per pair in pair order whether or not the pair has an eligible foil; a pair that passes the screen with no eligible foil stays among the passed pairs and is reported as such, so foil runs plus pairs with no eligible foil equal the passed pairs.

- List streams and harness settings (lamina-usq, lamina-uii.1.4.8), fixed on 2026-12-13. Seeds 11 to 18 (calibration and criterion (b)) use the unhashed stream of the records the RDR cites, so b2 compares with Key Discovery 13 list for list; lists repeat across adjacent seeds, and every rate on these seeds is reported with its count of distinct lists. The g_X held-out check on seeds 100 to 102 uses run 3's unhashed stream, the stream of criterion (a)'s draws. The g_X sweep runs the loop feed only, with the per-chunk gates and the H form off. The b1 store settles rows at 20,000 steps per time unit (dt 5e-5), the step of RDR-102's store, so that (b)'s tap difference against RDR-102's rows carries no step-size difference.

- The prefix pairs of the d_in and d_late calibration on seeds 11 to 18 (lamina-usq), fixed on 2026-12-13: they are drawn by spike C's stream (`TransferSpike.pairs`, seed × 1,000,003 + 12,345), so the measured window compares with spike C pair for pair. The pairs of criterion (c) on seeds 200 and on keep the hashed stream.

- C1 and C0 over the delay grid (lamina-uii.1.5.7, lamina-5ih), fixed on 2026-12-13: the delay grid runs conditions C1 (z_J held at 1) and C0 (loop open, gates off) over the same delays and the same scored pairs as G, and reports their transfer rates per delay beside G's. They are reported only. d_in and d_late are chosen from G's transfers alone, by the rules above.

- The strict reading of criterion (c) (lamina-tud), fixed on 2026-12-13 and extended before any grid or scored result had been seen. This is not a revision made before any data existed. One probe-grid run was launched under the declared scoring and stopped before it was scored: its local log, which was not committed, was created at 09:11:18 PST, was last written at 11:04:04 PST and ends "interrupted (exit 130)"; the first launch refused (GX was not forwarded) and the second ran. That log and any partial rows on the host are the unread output; neither has been read or fetched. No grid result and no scored (c) result of either reading has been seen at the time of writing. The tests at `8ab1ec7` read seed 11 on spike C's pair stream at the reduced step. They probe one pair under G and C1 and check the screen on all five pairs at n = 5. Pair 1 screened out and pairs 0, 2, 3 and 4 passed. These were test fixtures. The grid uses n = 6 (`probe-grid2/config.txt`, “probe-grid n 6” and “pairs 5 pairs-stream spikeC”). An independent audit found that the declared winner counts ties as leading, so a pair in which P and L are level within 1e-5 can pass as a transfer, and P can count as leading below the threshold only when it is within 1e-5 of a largest chunk that is above .2, that is, when P is below .2 by less than 1e-5; and that the late window counts the transfer of P to L, which is not the closure the paper describes.
  - Strict winner. For a snapshot c and a list T, m_T is the largest c over T's committed chunks (the chunks tagged with the list, twins included, are pooled) and m_other the largest c over every other chunk. T strictly leads when m_T is above .2 and m_T − m_other, subtracted in double from the float values, exceeds 1e-5. A snapshot with a missing or nonfinite value is T0, wherever it is read: the screen, the strict and tie-counting probes, and the foil. The strict transfer is: P strictly leads at the snapshot taken at the final item's onset, and L strictly leads at readout. The cohort is the declared one: pairs that pass the screen, with misses counted as non-transfers in the denominator. The screen, (c-ii) and (c-iii) use the tie-counting winner under both readings. The declared tie-counting reading is computed from the same runs and reported beside the strict one, column for column as before.
  - Which reading decides. The strict reading decides d_in, d_late, criterion (c) and its outcome. The declared reading's d_in and d_late are computed independently on the same grid.
  - The scored run. Both readings run to their own stop. Blocks continue until both have stopped or the cap is reached; each reading's first decision is recorded and frozen, and later blocks report it as frozen. The strict decision is the run's. The delays of both are given explicitly: `DIN`, `DLATE`, `LEGACY_DIN` and `LEGACY_DLATE` are each a grid delay or `none`, and the legacy two may be `same`; an absent value is refused, so a missing evaluation cannot be chosen by omission. A d_late that is not after its d_in is refused under either reading, at the command line and in the probe. A reading with no d_in reports T4 for that reading and the scored run is made for the other; with neither, the run is not made. A refusal raised by the declared reading (the control that G differs from C1 at its delays) is reported beside the strict line, never instead of it. A row whose per-pair records are fewer than its passed pairs times the conditions and delays run is refused on resume and in the grid report, and every count handed to a Wilson interval is checked to nest (transfers within passed within scored, late within run within eligible). The probe and grid records carry a scoring tag, so a record from another build is not resumed.
  - Late window. Closure means that L loses. d_late is the smallest grid delay above d_in at which L strictly leads at readout in at most 5% of the scored pairs. (c-iv) counts the pairs in which L strictly leads at readout at d_late, over the pairs run late; eligible pairs are the pairs that passed the screen, which are the pairs run late. The window is closed when the upper 95% Wilson bound on that rate is below .10; it is violated when the lower bound is above .10; with .10 inside the interval it is undecided. It is not tested when no d_late is in the grid or no pair was run at it. The exact-zero form is computed and reported beside the interval. The .10 bar is an engineering choice that mirrors the .90 transfer bar; it is not derived. What (c-iv) shows is the loss of a decisive L at d_late: it does not separate the gate's closing from the decay of P's working-memory trace, and no rule reads C1's late readout. A count over no run is no evidence and is said so; "no d_late in the grid" is reported apart from an observed zero.
  - Late table. G only, at d_in and at d_late (the grid report gives it at every delay). Rows are the class of P at the final item's onset: "P strictly leads", "P above .2, not leading (contested)", "P at or below .2" (below the selection threshold proves neither silence nor absence of P). Columns are the class of the readout: final P, L, other, tie, none. L tied at the top and L above .2 without leading are counted apart. "P leads at both snapshots" and "P gained the lead between snapshots" are read from the table's cells. Two snapshots do not show a trajectory, so nothing here is called retention through the interval, a return, or "gives way after a delay".
  - Per pair and condition the record carries strict early P, strict final L, the readout class, the largest P and L and the margin at both snapshots, and the order the motor side performs (`pairs.tsv`), with the current harness also reporting the eight values of the read-back split: four of the current before the shunt and the H factor (`current_before_shunt_committed_before`, `_rest_before`, `_committed_after`, `_rest_after`) and four of the drive applied to Y (`applied_to_Y_*`, the same four) (see "The read-back split" under "Three controls beside G"; NA where not recorded). The archived grid predates these eight columns. Its header ends at `motor_order` in `probe-grid2/pairs.tsv` (`probe-grid2/host.txt`, “rev a44e5f5”). The margins are the onset margin of P over the larger of L and every other chunk, and the readout margin of L over the larger of P and every other chunk, in double.
  - Outcomes, version 3. T0 and T4 as declared; then T2 when (c-i) is nonzero and T3 when (c-ii) or (c-iii) is nonzero. With the rule MET: T1 when the closure holds and at least one foil run was made, T1w when the closure is not shown or no foil run was made (with no foil run (c-iii) was not measured, and the line says "no foil run, no evidence" where it would otherwise print a count; the cap outcomes assert no (c-iii) zero and are not changed by the foil count). With the rule undecided at the cap: T5 when the closure holds, T5w when it is violated, T5n when it is not tested or undecided. T5n reads "undecided, closure not tested or not decided"; no outcome line asserts a zero that was not measured: over no foil run (c-iii) is "no foil run, no evidence", with no d_late (c-iv) is "not run, no evidence" under both readings, and a test greps such looks for an unmeasured zero. The declared outcome function is kept and reports the undecided case with a late count as unclassified. The table below gives every combination, and a test walks it against the code.
  - Third revision, 2026-12-13, made after the same stopped and unread run and before any grid or scored result had been seen: T1 requires at least one foil run; the (c-iii) text over no foil run, and the declared (c-iv) text with no declared d_late, say there is no evidence; the foil counts must nest (wrong within above .2 within the runs, and the runs plus the pairs without an eligible foil equal the passed pairs) or the run is T0. The declared outcome function is unchanged.
  - Two conditions beside G, C1 and C0 on the same pairs, descriptive and read by no outcome rule or claim: self-only (z_J gates the self-excitation, the read-back's gate is held at 1) and read-back removed (the read-back's gate is held at 0, the self-excitation gate stays on). T1's claim is a joint dependence on z_J, on the self term and the read-back together. The report gives the pairs that switch between G and each other condition, and for C1 the cross-tab of strict early P by strict final L.
  - Three controls beside G (lamina-c5b), reported only: read by no outcome rule, no claim, no count of the table above, and neither d_in nor d_late. They are declared on 2026-12-13, after the strict grid (tag lamina-tud-2) was launched and before its output was read. That grid does not contain them: they run in the scored probe (scoring tag lamina-tud-3, which a record of lamina-tud-2 does not resume under) and in a later grid pass only if one is made. Each is run on the same pairs, at the same delays and on the same clock as G (in the scored probe, at the strict d_in; not at d_late), from the same frozen field and weights; the rows are G's except where the control changes them (REV and NOUNL). Each pair has one record per control in `pairs.tsv` and in the detail column. The report prints, per delay, G's and each control's strict early-P, final-L and transfer counts over the pairs run, the pairs each control gains and loses against G, and the read-back by source, as the mean per pair, in two forms that are not the same quantity (below, "The read-back split"). A readout in a control that is missing or not finite is T0 like any readout: a control reads nothing into an outcome, but a nonfinite value in one stops the run, as it would in G, and that is the one way a control can end a run.
    - NOFINAL: G with the final item not presented (`finalItem` -1), read at the same two instants. If L leads strictly at readout with no final item, a readout attributed to L is not attributed to its distinguishing item: the prefix, or the loop's own state, was enough. It cannot show which final item is required: a fall in L under omission does not say that the right item is needed rather than any item. It does not separate stimulation from content either; the same-strength foil of (c-iii) is a different comparison, and the screen of C1 at delay 0 is not this counterfactual.
    - REV: G with the read-back of every learned row delivered in reverse item order over the same item cells. The row of a chunk learned from the list (a_1 ... a_L) has its tap at cell a_k replaced by its tap at cell a_(L+1-k), for every chunk the learner tagged with a list, twins included. The support, the multiset of taps, the norm, the cells off the list, the rows that were not learned, the gate laws, the initial state and W are those of G. The reversal is deterministic. It tests whether the stored gradient, not only some top-down drive to the same cells, matters to the outcome. A different Y changes X and so the field's later state, so a change cannot be put down to expectation as against changed loop dynamics, and a null shows only that this reversal did not change this reading.
    - NOUNL: G with the read-back of every chunk that has no committed row forced to the floor of a tap, `ListStore.TAP_FLOOR` = 1e-12 (the value of the zeroed control), against the .001 of an untrained tap (A.5); the learned rows are as stored. An unlearned row starts at .001 and f1 is near 1 for a chunk above about 1e-5 (eq 4), so a large field of weakly active chunks can add to the current. Silencing the unlearned rows also lowers the total current, so a drop alone does not show a unique role for them.
    - The read-back split. The current harness records it for every condition and every control, per pair, in `pairs.tsv` and in the detail column; the report prints it for G and the three controls. It is the read-back into layer 6 summed over the source chunks J and the items i and over time, split into the chunks with a committed row and the rest, and into two phases: before the final item's onset (the prefix and the delay) and from the onset to the readout. It comes in two forms, reported side by side. The first is the current before the shunt and the H factor, `sum over J and i of dt f1(c_J) z_J M_Ji`; its columns in `pairs.tsv` are `current_before_shunt_*`. The second is the drive the step applies, `sum over J and i of dt f1(c_J) z_J (1 - Y_i) H(Y_i) M_Ji`, which is exactly what the read-back adds to Y summed over the items; its columns are `applied_to_Y_*`. The first overstates what reaches Y where Y is near 1 or at or below 0, which is most of the weakly active rest. z_J is the chunk's gate under G, C1 and the controls, the forced read-back gate under SELF (1) and NORB (0), and absent under C0, where the gate is off and the current is `f1 M`. The report line says which form each line is.
    - All three are conditional on the supervised chunk assignment used in training: KG14's learner is given the identity of each list, and the chunk it commits to is the row that is written. A control that goes either way does not show that the reciprocal dynamics chose which association was learned.
  - The b1 control, in bar arm a2 only. A second b1 store is learned with the read-back forced to zero and the same lists, order and steps. For each committed chunk, on the finished b1 rows, the list is presented once with the read-back and once without: the largest change of Y over the window and the items, and the largest change of the tap. Every row is counted once: row changed, else Y delivered with the row unchanged, else no Y delivered. "Changed" is a bitwise comparison with the matched store's row; the largest tap difference between the two rows is reported beside the counts. Rows measured and none changed is not T0: it is a finding for criterion (b), "the read-back does not reach the stored rows", reported in the a2 record and verdict. No per-list threshold decides; the selectivity of the rows is scored as declared. This triples the cost of an a2 bar draw.
  - Calibration record. The sweep record gets a g = 0 row with its measured counts and a `control.txt` with the draws and lists examined; the sweep and held-out records get per-list rows (`sweep-lists.tsv`, `heldout-lists.tsv`: multiple, g, seed, list, X settled, X first crossing, x settled, x first crossing); a failed held-out check exits nonzero after writing its record; a `gx.txt` from an earlier run is removed at the start of the run. The calibration is to be rerun for these records, and the rerun is expected to reproduce 56 of 80 and 19 of 30 with g_X unchanged; a difference stops Phase 3.
  - Text of this README fixed with it: the sweep's recognition measure is the settled chunk, with RDR-102's first crossing beside it; the step-cost table reads 33,656; the sweep and held-out sections say that the two readings choose different gains and what is read before what.

Outcomes of (c), version 3: every combination of the rule's present state, whether a d_late is in the grid, the closure, the counts (c-i) to (c-iii), and whether at least one foil run was made. "(c-ii) or (c-iii) nonzero, (c-i) zero" and "(c-i) nonzero" are given apart because T2 comes before T3; with the rule NOT MET the outcome is T4 whatever the counts.

<!-- outcome-table:begin -->
| Present | d_late in the grid | Closure | (c-i) to (c-iii) | Foil runs | Outcome |
| --- | --- | --- | --- | --- | --- |
| MET | no | not tested | all zero | at least one | T1w |
| MET | no | not tested | all zero | none | T1w |
| MET | no | not tested | (c-i) nonzero | at least one | T2 |
| MET | no | not tested | (c-i) nonzero | none | T2 |
| MET | no | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| MET | no | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| MET | yes | holds | all zero | at least one | T1 |
| MET | yes | holds | all zero | none | T1w |
| MET | yes | holds | (c-i) nonzero | at least one | T2 |
| MET | yes | holds | (c-i) nonzero | none | T2 |
| MET | yes | holds | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| MET | yes | holds | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| MET | yes | violated | all zero | at least one | T1w |
| MET | yes | violated | all zero | none | T1w |
| MET | yes | violated | (c-i) nonzero | at least one | T2 |
| MET | yes | violated | (c-i) nonzero | none | T2 |
| MET | yes | violated | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| MET | yes | violated | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| MET | yes | undecided | all zero | at least one | T1w |
| MET | yes | undecided | all zero | none | T1w |
| MET | yes | undecided | (c-i) nonzero | at least one | T2 |
| MET | yes | undecided | (c-i) nonzero | none | T2 |
| MET | yes | undecided | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| MET | yes | undecided | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| MET | yes | not tested | all zero | at least one | T1w |
| MET | yes | not tested | all zero | none | T1w |
| MET | yes | not tested | (c-i) nonzero | at least one | T2 |
| MET | yes | not tested | (c-i) nonzero | none | T2 |
| MET | yes | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| MET | yes | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| NOT MET | no | not tested | all zero | at least one | T4 |
| NOT MET | no | not tested | all zero | none | T4 |
| NOT MET | no | not tested | (c-i) nonzero | at least one | T4 |
| NOT MET | no | not tested | (c-i) nonzero | none | T4 |
| NOT MET | no | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T4 |
| NOT MET | no | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T4 |
| NOT MET | yes | holds | all zero | at least one | T4 |
| NOT MET | yes | holds | all zero | none | T4 |
| NOT MET | yes | holds | (c-i) nonzero | at least one | T4 |
| NOT MET | yes | holds | (c-i) nonzero | none | T4 |
| NOT MET | yes | holds | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T4 |
| NOT MET | yes | holds | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T4 |
| NOT MET | yes | violated | all zero | at least one | T4 |
| NOT MET | yes | violated | all zero | none | T4 |
| NOT MET | yes | violated | (c-i) nonzero | at least one | T4 |
| NOT MET | yes | violated | (c-i) nonzero | none | T4 |
| NOT MET | yes | violated | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T4 |
| NOT MET | yes | violated | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T4 |
| NOT MET | yes | undecided | all zero | at least one | T4 |
| NOT MET | yes | undecided | all zero | none | T4 |
| NOT MET | yes | undecided | (c-i) nonzero | at least one | T4 |
| NOT MET | yes | undecided | (c-i) nonzero | none | T4 |
| NOT MET | yes | undecided | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T4 |
| NOT MET | yes | undecided | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T4 |
| NOT MET | yes | not tested | all zero | at least one | T4 |
| NOT MET | yes | not tested | all zero | none | T4 |
| NOT MET | yes | not tested | (c-i) nonzero | at least one | T4 |
| NOT MET | yes | not tested | (c-i) nonzero | none | T4 |
| NOT MET | yes | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T4 |
| NOT MET | yes | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T4 |
| undecided at the cap | no | not tested | all zero | at least one | T5n |
| undecided at the cap | no | not tested | all zero | none | T5n |
| undecided at the cap | no | not tested | (c-i) nonzero | at least one | T2 |
| undecided at the cap | no | not tested | (c-i) nonzero | none | T2 |
| undecided at the cap | no | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| undecided at the cap | no | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| undecided at the cap | yes | holds | all zero | at least one | T5 |
| undecided at the cap | yes | holds | all zero | none | T5 |
| undecided at the cap | yes | holds | (c-i) nonzero | at least one | T2 |
| undecided at the cap | yes | holds | (c-i) nonzero | none | T2 |
| undecided at the cap | yes | holds | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| undecided at the cap | yes | holds | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| undecided at the cap | yes | violated | all zero | at least one | T5w |
| undecided at the cap | yes | violated | all zero | none | T5w |
| undecided at the cap | yes | violated | (c-i) nonzero | at least one | T2 |
| undecided at the cap | yes | violated | (c-i) nonzero | none | T2 |
| undecided at the cap | yes | violated | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| undecided at the cap | yes | violated | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| undecided at the cap | yes | undecided | all zero | at least one | T5n |
| undecided at the cap | yes | undecided | all zero | none | T5n |
| undecided at the cap | yes | undecided | (c-i) nonzero | at least one | T2 |
| undecided at the cap | yes | undecided | (c-i) nonzero | none | T2 |
| undecided at the cap | yes | undecided | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| undecided at the cap | yes | undecided | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
| undecided at the cap | yes | not tested | all zero | at least one | T5n |
| undecided at the cap | yes | not tested | all zero | none | T5n |
| undecided at the cap | yes | not tested | (c-i) nonzero | at least one | T2 |
| undecided at the cap | yes | not tested | (c-i) nonzero | none | T2 |
| undecided at the cap | yes | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | at least one | T3 |
| undecided at the cap | yes | not tested | (c-ii) or (c-iii) nonzero, (c-i) zero | none | T3 |
<!-- outcome-table:end -->

Open: none.

## Results

Every run directory cited here is committed beside it. The outcomes, with the section that gives each in full:

| Criterion | Outcome | Counts | Record |
| --- | --- | --- | --- |
| (a), arm a1: replay with the loop closed and the gates on, RDR-102's default rows | Holds | MET at block 3; 300 of 300 lists exact, Wilson [.959, 1.000] at z 3.582; no M = 0 cue and no unlearned chunk performs | [`a1/`](a1/verdict.txt), fca7791 |
| (a), arm a2: the same with the rows of b1 | Holds | MET at block 3; 300 of 300 lists exact, Wilson [.959, 1.000] at z 3.582; no M = 0 cue and no unlearned chunk performs | [`a2/`](a2/verdict.txt), fca7791 |
| (b), b2 on seeds 11 to 18 | Holds | 80 of 80 lists exact (Key Discovery 13: 0 of 80); no off-list tap over the bound; the default order in 80 of 80 | [`b2/`](b2/b2.txt), f7696c7 |
| (b), b1 on the bar | Holds | No off-list tap over the bound in 650 of 650 rows; the default order in 300 of 300 lists | [`a2/`](a2/verdict.txt), fca7791 |
| (c): transfer from a prefix's chunk to its extension's | T4, not found | No grid delay transfers in at least 95% of the 17 scored calibration pairs under G, so there is no d_in, and the scored run on seeds 200 and on was not made | [`probe-grid2/`](probe-grid2/pairs.tsv), a44e5f5; rows recomputed at fca7791 in [`review-p4/`](review-p4/compare.txt) |

The outcomes are the study's own verdicts under its declared rules, not grades of the results ledger (docs/ledger). The ledger grades the Phase 3
results as rows r103-01 to r103-16; arms a1 and a2 of criterion (a) and criterion (b) on b1 have no ledger row or registration and are ungraded.

The gain g_X = .021125 was frozen by its sweep and held-out check before any scored run. The Phase 4 controls passed at the scored revision fca7791, and
the step cost of the gates (12% to 17% of a KG14 step) is under "Step cost" above. Readings fixed after the RDR was accepted are listed under "Readings
fixed after acceptance".

In short, replay survives the closed loop and the per-chunk gates, with the default rows and with rows learned in the loop, but the bar was already full in
RDR-102, so neither arm shows a gain. Top-down that acts during learning in the modulatory form keeps exact replay on seeds 11 to 18 (b2, 80 of 80), where Key Discovery 13's additive
form lost every list. Rows learned with the loop closed (b1) replay the bar exactly, but under held noise they lose 31 lists where the default rows lose
none (269 against 300 of 300, reported only). The circuit does not hand a prefix's
chunk over to its extension's at any delay tried, at its calibrated gains, so the transfer the RDR set out to test was not found; how much of that
comes from the gain is open (see the T4 section). Checked at close, the closed loop makes the cued chunk depend on the row read into layer 6
(Gap 1), slightly through the loop alone and strongly with the gates, but gives its own row no lift; under the gates the cued chunk holds its own list near
.23, the equilibrium of the gate on its self-excitation, where the open loop holds .96 (see the Gap 1 section).

### Criterion (b), b2 against Key Discovery 13 (lamina-uii.1.5.1)

Run 2026-12-13 on chas (`lab-remote -c lab-m`), rev f7696c7, `docs/list-resonance/b2/` (`b2.txt` the verdict, `modulatory.tsv` the per-list table, `modulatory.out` the per-seed lines and controls, `host.txt`).
Seeds 11 to 18 on the unhashed stream of KD 13 and spike B: the 80 lists equal the list column of `docs/list-store-recall/topdown/topdown.tsv` and of spike B's `modulatory.tsv` row for row. The 80 lists are 56 distinct ordered lists and 38 distinct item sets.

| Requirement | Declared | Measured | Result |
| --- | --- | --- | --- |
| Present: exact replay from the b2 rows | 80 of 80 (KD 13: 0 of 80) | 80 of 80 | met |
| Absent: no off-list tap above 1e-2 of the row's largest | 0 lists over | 0 lists over (worst 1.2e-12) | met |
| Present: on-list taps in the default row's order | every list | 80 of 80 | met |

Controls: the H-off copy equals `ListStore.learnTopDown` on every checked chunk; no M = 0 cue performed; no row unsettled at the cap.
Reported, not scored: the largest tap difference between b2 and the default rows as a fraction of the largest tap, 1.77 to 2.60 (KD 13: 2.73 to 3.50; spike B: 1.77 to 2.60); passes to settle 14 to 17 (KD 13: 11 to 15; spike B: 14 to 17); held-noise replay 76 of 80 (spike B: 76 of 80). Each rate is over the 80 lists, 56 of them distinct ordered lists.

### The g_X recognition sweep (lamina-uii.1.5.2)

The files in `docs/list-resonance/calibrate/` come from the rerun on 2026-12-13 (`calibrate/host.txt`, “rev 1b78270” and “Linux chas”). The first run used c43874c on qwent. [The calibration record](calibrate/README.md) lists the added files and the checks against the first run.
Declared before the run: no rows are in place (recognition on the frozen field, no read-back); seeds 11 to 18 on run 3's unhashed stream; the loop feed (bottom-up sum, feedforward off-surround, Z^X on g_X [X]+), gates and H form off; g = .0845 x {1/64 ... 8}; g_X is the gain with the most lists recognized by the settled chunk, ties to the smaller gain (RDR 386 to 394).
The 80 lists are 56 distinct ordered lists and 38 distinct item sets; each count is over the 80.

Lists recognized through X, by gain, in the two readings. The settled chunk (the largest chunk above .2, 10 units after the presentation ends) is this RDR's measure and chose the gain. The first crossing (the largest chunk at the first step above .2) is RDR-102's measure and is reported beside it (lamina-gxc).

| multiple of .0845 | g | settled | first crossing |
| --- | --- | --- | --- |
| 1/64 | .00132 | 0 | 0 |
| 1/32 | .00264 | 0 | 0 |
| 1/16 | .00528 | 0 | 0 |
| 1/8 | .01056 | 36 | 72 |
| **1/4** | **.02113** | **56** | 59 |
| 1/2 | .04225 | 23 | 28 |
| 1 | .0845 | 4 | 5 |
| 2 | .169 | 4 | 4 |
| 4 | .338 | 7 | 0 |
| 8 | .676 | 32 | 0 |

STORE 2's x on the same 80 lists: 61 settled and 71 first crossing, the figures of spike D and RDR-102, reproduced on this stream. The chosen gain, .0845 x 1/4 = .021125, recognizes 56 of 80 settled (x: 61) and 59 of 80 first crossing (x: 71). The run has a control at g = 0 that stops it at T0 if any list is recognized, and it did not stop, so no list was recognized at g = 0 in it. The first record had no g = 0 row and no per-list rows; the harness now writes both (lamina-tud), and the calibration was rerun for them at 1b78270 on 2026-12-13: 56 of 80, 19 of 30 and g_X reproduced, and the g = 0 row reads 0 of 80 under both readings. The committed record is the rerun's.
Rule outcome: the maximum settled count is 56 at 1/4, no tie. Nothing is frozen here: g_X goes into the code and this README under lamina-uii.1.5.4.

The settled reading is this RDR's measure. RDR-102's recognition measure is the first crossing (71 of 80); the RDR's calling the settled reading RDR-102's was the gap lamina-gxc names. The two readings do not agree on the gain: the settled count is largest at 1/4 (.021125, 56 lists) and the first crossing would have chosen 1/8 (.0105625, 72 lists). At the chosen gain they count 56 and 59. They part further at the extremes: at 1/8 the first crossing counts 72 where the settled chunk counts 36, and at 4 and 8 the first crossing counts none while the settled chunk counts 7 and 32.

### The g_X held-out check (lamina-uii.1.5.3)

Same run as the sweep. The order inside the run is: x on the held-out draws is read before the gain is chosen, X after it, and the choice takes no held-out input. The held-out draws are held out by seed, not by list: of their 25 distinct item sets, 18 also occur in the sweep draws (3 of the 30 ordered lists do), so the check answers at the level of item sets, which is the level the field answers to, and not of fresh lists. Its per-list rows are in `heldout-lists.tsv`, from the rerun. The sweep runs the frozen feed only, with no rows in place, so it calibrates recognition and not resonance. The files are in `docs/list-resonance/calibrate/` (`heldout.tsv`, `calibrate.txt`, `calibrate.out`, `gx.txt`).
Chosen gain .021125 on seeds 100, 101 and 102 (run 3's unhashed stream, 3 draws of 10 lists; each draw's 10 lists are distinct), recognition only, no replay scored. Rule: at least half of the lists STORE 2's x recognizes on the same draws, both read at the settled chunk.

| seed | lists | X settled | x settled | X first crossing | x first crossing |
| --- | --- | --- | --- | --- | --- |
| 100 | 10 | 6 | 8 | 6 | 8 |
| 101 | 10 | 9 | 8 | 9 | 10 |
| 102 | 10 | 4 | 6 | 4 | 8 |
| total | 30 | 19 | 22 | 19 | 26 |

Declared: X settled at least 11 (half of 22). Measured: 19 of 30, against x's 22 settled (86% of x). The check passes. Control: x recognizes 22 held-out lists, so the half is not vacuous. `gx.txt` records the chosen gain as written by the run; it is not the frozen constant, which is lamina-uii.1.5.4. No scored run was made.

### g_X frozen (lamina-uii.1.5.4)

g_X = 0.021125 (.0845 x 1/4), the gain chosen by the sweep above and passed by the held-out check. It is `ResonantList.G_X`, a calibrated constant marked with its rule (recognition at the settled chunk, seeds 11 to 18, held-out check seeds 100 to 102); `ResonantList(ListRecall, Options)` uses it and the constructor with a gain stays for tests and the sweep.
Rule: g = .0845 x {1/64 ... 8}, the loop feed with the bottom-up sum and the feedforward off-surround, the largest chunk above .2 at 10 time units after the presentation ends, ties to the smaller gain. Recognition through X at g_X: 56 of 80 settled on seeds 11 to 18 (56 distinct ordered lists, 38 distinct item sets), beside STORE 2's x at 61; 19 of 30 on the held-out seeds 100 to 102, beside x at 22. Records: `docs/list-resonance/calibrate/`.
Harness runs of the bar and the probe take it as `GX=0.021125` (`-Dresonance.gx`); the harness still refuses to run without it.

### The screen and the delay grid (lamina-uii.1.5.6 and .1.5.7)

Mode `probe-grid` at g_X = .021125, rev a44e5f5, chas, 2026-12-13, scoring tag lamina-tud-2. Records: [`probe-grid2/`](probe-grid2/README.md).

The screen. 17 of 40 drawn pairs pass, 23 are screened out and none is a miss, so 17 pairs are scored. Spike C's open-loop screen
passed 29 of 40. By prefix length, with spike C's counts in brackets: |P| = 2 passes 9 of 16 (12), |P| = 3 passes 8 of 13 (8), and |P| = 4
passes 0 of 11 (9).

| Seed | Drawn | Misses | Screened out | Passed | Scored |
| --- | --- | --- | --- | --- | --- |
| 11 | 5 | 0 | 4 | 1 | 1 |
| 12 | 5 | 0 | 2 | 3 | 3 |
| 13 | 5 | 0 | 3 | 2 | 2 |
| 14 | 5 | 0 | 3 | 2 | 2 |
| 15 | 5 | 0 | 2 | 3 | 3 |
| 16 | 5 | 0 | 2 | 3 | 3 |
| 17 | 5 | 0 | 4 | 1 | 1 |
| 18 | 5 | 0 | 3 | 2 | 2 |

The grid, strict reading, over the 17 scored pairs. Each cell is: P strictly leads at the final item's onset / L strictly leads at readout / both,
which is a transfer. The last column counts the pairs with no chunk above .2 at readout under G.

| Delay | G | C1 | C0 | Self-only | Read-back removed | G, no winner |
| --- | --- | --- | --- | --- | --- | --- |
| 0 | 8 / 0 / 0 | 6 / 6 / 0 | 0 / 0 / 0 | 8 / 0 / 0 | 0 / 9 / 0 | 16 |
| 0.5 | 8 / 0 / 0 | 6 / 6 / 0 | 0 / 0 / 0 | 8 / 0 / 0 | 0 / 9 / 0 | 16 |
| 1 | 8 / 0 / 0 | 6 / 6 / 0 | 0 / 0 / 0 | 8 / 0 / 0 | 0 / 9 / 0 | 16 |
| 2 | 8 / 0 / 0 | 6 / 0 / 0 | 0 / 0 / 0 | 8 / 0 / 0 | 0 / 7 / 0 | 17 |
| 4 | 9 / 0 / 0 | 14 / 0 / 0 | 0 / 0 / 0 | 9 / 0 / 0 | 4 / 1 / 0 | 17 |
| 8 | 0 / 0 / 0 | 14 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 0 | 5 / 0 / 0 | 17 |
| 16 | 4 / 0 / 0 | 14 / 0 / 0 | 0 / 0 / 0 | 4 / 0 / 0 | 0 / 0 / 0 | 17 |
| 32 | 17 / 0 / 0 | 14 / 0 / 0 | 0 / 0 / 0 | 16 / 0 / 0 | 7 / 0 / 0 | 17 |

No pair transfers under any condition at any delay. The declared tie-counting reading also gives 0 of 17 for G, C1 and C0 at every delay.

d_in: none, under both readings (95% of 17 needs 17). d_late: none, under both readings, because it is defined only above a d_in.

Under G the missing transfer is not the prefix chunk holding on. At delays 0 to 2, P strictly leads at onset in 8 pairs, and in all 8 no chunk is
above .2 at readout. L never strictly leads at readout under G, while C1 has L leading in 6 pairs at delays 0 to 1. P's lead at onset falls to 0 of 17 at
delay 8 and returns to 17 of 17 at delay 32; the grid does not explain the return.

Beside spike C, on the same 17 pairs (`spikes/c-takeover-no-gates/transfer.tsv`). Spike C has no pair at any delay in which P leads at onset and L
leads 10 units later, so it shows no transfer in this sense either. What it shows is a window in which L wins because P has not yet ignited: L leads at
readout in 16 of 17 pairs at delays 0 to 2, 8 at delay 4 and 0 from delay 8. C1 has the same shape, weaker and shorter: 6 of 17 at delays 0 to 1 and 0
from delay 2. The C0 column carries no information. C0 is the loop open at gain 0, nothing drives KG14, and every chunk value in its 136 rows is 0.

Runs made on the calibration seeds after the grid. They are diagnostics outside the verdict, and none changed g_X, the delays, the readout or a
criterion.

| Run | Date | What it found |
| --- | --- | --- |
| [`latency2/`](latency2/score.txt) | 2026-12-16 | Readouts to +50 at delays 0, 2 and 8: at most 2 of 17 pairs pass at any time |
| [`suppress1/`](suppress1/score.txt) | 2026-12-16 | At delay 0, in the 8 pairs where P leads at onset under G, P's masking buries L. L first leads 43.7 to 48.1 units after onset, and by +60 it has held a lead for 5 units in 2 of the 8 (`takeL` and `takeLsust`, [`prefix1/`](prefix1/score.txt)) |
| [`prefix1/`](prefix1/score.txt) | 2026-12-17 | Those 8 pairs are the ones with a 15-unit prefix; prefix length is confounded with the items |
| [`spike-gt/`](spike-gt/score.txt) | 2026-12-17 | On 5 of the pairs, a .2 threshold on the read-back removes that burial, and also G's earlier L lead on the 10-unit prefixes |
| [`gain1/`](gain1/WITHDRAWN.md) | 2026-12-17 | Withdrawn unscored |
| [`gain2/`](gain2/RESULT.md) | 2026-12-17 | Both expectations fail; at twice the calibrated gain G holds 18 of 80 lists against 6 without read-back |

The readout stays at 10 units after the final item's onset because that is the declared time. `latency2` is weak support for it. Its rule was fixed
before its own data but after the grid, and it needed P leading at onset in all 17 pairs, which the grid had already shown in only 8 at the two
delays it could select (0 and 2). Delay 32, where P does lead in all 17, was not read later than +10.

### Criterion (c): outcome T4, not found (recorded 2026-12-19)

No grid delay gives a transfer in at least 95% of the scored calibration pairs under G, so there is no d_in under either reading and the outcome
is T4 by the declared list. The control the outcome needs holds on the one pair it checks (seed 15, pair 0): C1
equals the same run with the gate option off ([`probe-grid2/controls.txt`](probe-grid2/controls.txt)). The scored run of criterion (c) is not made, and Phase 4 runs criterion (a) only.

T4 is a result about this circuit at its calibrated gains (g_X = .021125), on 17 calibration pairs at n = 6, read 10 units after the final item's
onset. The diagnostics above describe how L is suppressed at delay 0, but no intervention has established the cause of the missing takeover, and `gain2`
leaves open how much of it comes from the calibrated gain. The outcome closes the transfer question for RDR-103; a further lever is a new RDR.

The grid was run at a44e5f5, before the scored revision fca7791; library code changed between the two. In the Phase 4 review (lamina-uii.1.6.5) the G rows
were recomputed at fca7791 for all 17 pairs and 8 delays, with the harness's own calls, on qwent on 2026-12-20. All 136 rows equal `probe-grid2/pairs.tsv` in
all 17 columns, as text ([`review-p4/`](review-p4/compare.txt): `pairs-g.tsv`, `host.txt`, the driver as `GridCheck.java.txt`). This reads no outcome; it
shows that the rows T4 was read from are the same at the scored revision.

### Phase 4 controls at the scored revision (lamina-uii.1.6.1)

The scored revision is fca7791. Every Phase 4 run is launched from a checkout at that commit, and its `host.txt` must name it.

| Control | Result at fca7791 | Record |
| --- | --- | --- |
| Every option off, the first 3 bar draws against RDR-102's run 3 | Equal at seeds 100, 101 and 102 | [`offcheck-p4/`](offcheck-p4/offcheck.txt), hellmini, 2026-12-19 |
| C1 bit-identical to the gate option off, and the circuit with every option off equal to RDR-102's recall (`ResonantListTest`) | 26 tests pass, none skipped | [`review-p4/controls.log`](review-p4/controls.log), qwent, 2026-12-20 |
| KG14 bit identity and the list store (`Kg14BitIdentityTest`, `ListStoreTest`) | 1 and 20 tests pass, none skipped | [`review-p4/controls.log`](review-p4/controls.log), qwent, 2026-12-20 |

The two test rows passed before any Phase 4 outcome was read (bead lamina-uii.1.6.1, closed 2026-12-19), but that run was not filed. The
record cited is a rerun at fca7791 in the Phase 4 review, after the outcomes.

The off check compares each seed's whole row of `draws.tsv` as text with run 3's and writes only the verdict, so there is no separate `draws.tsv`: the
rows are the first three of `docs/list-store-recall/run3/draws.tsv`. Run 3 was made on chas (x86_64) and this check on an arm64 Mac with another JVM, and
the rows are still equal. `Kg14Params.LIST_CAP` is 5 at fca7791 and at run 3's revision 639fe00.

### Criterion (a), arm a1 (lamina-uii.1.6.2)

Arm a1 holds. The rule stops MET at block 3 with 300 of 300 lists exact, and nothing performs in either absent check. Gates on, loop closed, rows from
RDR-102's default store, g_X = .021125, seeds 100 to 129, rev fca7791, chas, 2026-12-19. Arm a2 is the next section.

| Reading | Result |
| --- | --- |
| Stopping look | Block 3 of at most 10, MET |
| Lists exact | 300 of 300, Wilson [.959, 1.000] at z 3.582 |
| M = 0 cues that perform | 0, over the 650 committed chunks cued |
| Unlearned chunks that perform | 0 of 30 draws |
| Held-noise replay, reported only | 300 of 300 |
| Frozen-field recognition, reported only | 269 of 300 |
| Off check, seeds 100 to 102 | Equal to run 3 |

The record is [`a1/`](a1/verdict.txt) (`draws.tsv`, `study.log`, `host.txt`), recounted from `draws.tsv` apart from the harness. The run was interrupted
once, when the launching session restarted, with the draws of seeds 100 to 108 written. It was resumed at the same revision and settings through the
harness's draw log, which computes only missing draws. The first part's 9 rows are unchanged in the final file, and its host and log are
`host-part1.txt` and `lab-remote-part1.log`.

The 300 lists are 76 distinct ordered lists (Key Discovery 16), and the Wilson interval counts repeats as independent.

Every column equals RDR-102's run 3, where the loop is open. The columns before replay (passes, committed chunks, recognition) are read before any
recall, so the arm cannot change them, and exact replay was already 300 of 300. The arm therefore shows that replay survives the closed loop and the gates. It
shows no gain from them, and the bar has no room to show one.

Because the rows cannot show that the loop acted, it was checked after the run on calibration seeds 11 and 12, 35 cued chunks, as a diagnostic outside
the verdict ([`a1/loop-effect/`](a1/loop-effect/seed11-time.txt)). Against the open loop, arm a1's options change the cued chunk's c in all 35 cues, by at most
.80, and layer 6 by at most .34, and all 35 perform the same items. In the two cues of seed 11 followed over time, the cued chunk settles near .25 where the open
loop holds it at .96, and the largest item level in layer 6 ends at .46 against .80, with the item order kept. The loop closed without gates
changes the cued chunk by at most 1.3e-5 and leaves layer 6 unchanged, so nearly all of the effect needs the gates.

### Gap 1: does the cued chunk depend on working memory? (diagnostic at close, 2026-12-21)

RDR-103's Gap 1 says that in RDR-102's recall a chunk cued with working memory full of another list reads back exactly as it would with its own
list. No criterion tested that, so it was checked at close, outside any verdict, on calibration seeds 11 and 12 ([`gap1/`](gap1/seed11.txt)). Each of
the 35 cued chunks was cued twice: once with its own row read into layer 6, and once with the row of another cued chunk whose list differs. This swaps the read-back row; it does not load working memory by presenting another
list. Before the run
the expectation was that the loop alone would move the cued chunk by about 1e-5, the size `a1/loop-effect` gave; that expectation was wrong, because
`a1/loop-effect` compared the closed loop with the open loop on the same row, not two rows.

| Arm | Cued chunk changed | Largest change | Own row ends higher | End level, own row | End level, another list's row |
| --- | --- | --- | --- | --- | --- |
| Loop open, no gates (RDR-102) | 0 of 35 | 0 | 0 of 35 | .956, .957 | .956, .957 |
| Loop closed, no gates | 35 of 35 | .035 | 32 of 35 | .956, .957 | .942, .942 |
| Loop closed, gates on (G) | 35 of 35 | 2.40 | 35 of 35 | .232, .238 | -.987, -1.189 |

End levels are the means over each seed's cues, seed 11 then seed 12. With the loop closed the cued chunk depends on which row is read into layer 6, so
the dependence Gap 1 names is closed; `ResonantListTest.theFieldDependsOnLayer6WhenTheLoopIsClosed` has guarded it bitwise at a fixture gain since Phase 2,
and this check gives its size at g_X. The dependence is small through the loop alone and large with the gates. The loop gives the chunk's own row no
lift (.956 with the loop open and closed without gates; .229 and .232 with them), so a reinforcing match is not shown. Under another list's row the cued chunk ends at the
level of KG14's ordinary losing chunks (about -1.35 in recall, RDR-103 departure 2): the foreign list's own chunk wins.

The gates also hold the cued chunk near .23 on its own list, where the open loop holds .96. A run that removed each gate in turn, on seed 11
([`gap1/drain-seed11.txt`](gap1/drain-seed11.txt)), finds that the gate on the chunk's self-excitation does all of it: with the item gates Z^X held at 1 the
end level is .232, with the read-back gate held at 1 it is .233, with the loop open and the gates on it is .229, and with z_J held at 1 (C1) it is .956.
The level is the design's equilibrium ([`gap1/fixed-point.txt`](gap1/fixed-point.txt)). With z_J at its own equilibrium, eq 6's gated self term alone holds a
chunk of 3 to 6 items at .42 to .56; adding eq 6's inhibitory term, with one constant fitted to the ungated level .956 (an inference, not read from the
code's terms), gives .18 to .26, against .215 to .249 simulated. cARTWORD uses the same gate constants (.01, .1, 3) on its chunk's self-excitation, and
there the gated chunk has no held state at all for 2 to 4 items and holds .08 and .11 at 5 and 6 (by the same calculation; CartwordCircuit was not run).
Draining a self-held chunk is what the gate does in its source model; KG14's stronger self-excitation, about six times cARTWORD's relative to its decay,
holds higher than the source would. The held level under the gates is therefore the gate's equilibrium, not a resonance in which the match reinforces
the chunk.

### Criterion (a), arm a2, and criterion (b)'s b1 bar (lamina-uii.1.6.3)

Arm a2 holds, and so does criterion (b) on b1. The rule stops MET at block 3 with 300 of 300 lists exact, nothing performs in either absent check, and
all 650 stored rows pass the off-list bound and the gradient check. Gates on, loop closed, rows from the b1 store, g_X = .021125, seeds 100 to 129, rev
fca7791, 2026-12-19 and 2026-12-20.

| Reading | Result |
| --- | --- |
| Stopping look | Block 3 of at most 10, MET |
| Lists exact | 300 of 300, Wilson [.959, 1.000] at z 3.582 |
| M = 0 cues that perform | 0, over the 650 committed chunks cued |
| Unlearned chunks that perform | 0 of 30 draws |
| b1 rows with an off-list tap above 1e-2 of the row's largest | 0 of 650 |
| Lists whose on-list gradient differs from the default row's | 0 of 300 |
| Held-noise replay, reported only | 269 of 300 (arm a1: 300 of 300); by draw it differs from the recognition count below in 20 of 30 |
| Frozen-field recognition, reported only | 269 of 300, equal to arm a1's draw by draw |
| Largest b1 tap against the default row's, per list, reported only | 2.44 to 4.27 times, median 3.09 |
| Largest tap difference as a fraction of the default row's largest tap, per list, reported only | 1.44 to 3.27, median 2.09 |
| Passes to settle, reported only | At most 9; no row unsettled at the cap of 60 |
| b1 control: rows that change when the read-back is forced to zero during learning | 650 of 650, largest tap difference .742 |
| Off check, seeds 100 to 102 | Equal to run 3 in every part, on all three machines |

Replay of all 300 lists stays exact with rows learned in the closed loop, whose taps are 2.4 to 4.3 times the default's. The bar was already full in RDR-102 and in
arm a1, so the arm shows no gain in exact replay. Under held noise the b1 rows do worse than the default rows: 31 of 300 lists are no longer exact, against none in arm
a1. Spike B's b2 rows lost 4 of 80. The criterion reports this and does not score it. The cause was not examined.

The b1 control shows that every stored row differs from the row learned with the read-back forced to zero. The comparison is bit for bit, so it does not say
how large each difference is: the largest is .742, and the smallest was not recorded. The largest tap difference from the default row, 1.44 to 3.27 of the
default's largest tap, is set beside Key Discovery 13's 2.73 to 3.50 and spike B's 1.77 to 2.60 in reading b2, as the criterion asks. The off-list bound holds by construction for any form of H (Key Discovery 22), so
replay and the gradient carry criterion (b). The 300 lists are 76 distinct ordered lists (Key Discovery 16), and the Wilson interval counts repeats as independent.

The record is [`a2/`](a2/verdict.txt). The draws were computed in parts, on three machines:

| Seeds in `draws.tsv` | Machine | Parts |
| --- | --- | --- |
| 100 to 109 | chas (x86_64 Linux) | `parts/chas-2` (100 to 102), `parts/chas-3` |
| 110 to 121 | hellmini (arm64 macOS) | `parts/hellmini-s<seed>`, one process per draw |
| 122 to 129 | qwent (x86_64 Linux) | `parts/qwent-s122` |

The run on chas was interrupted twice by restarts of the launching application, at 12:07 with no draw finished and at 19:19 with 3, and resumed through the harness's draw
log. At 03:02 on 2026-12-20, with block 1 judged CONTINUE at 100 of 100, it was stopped and the other draws moved to hellmini and qwent, same revision and settings.
The draws of block 2 started on chas were dropped unread: the harness submits a block's 10 draws to a pool of 8 threads, so seeds 110
to 117 were computing and 118 and 119 were waiting, and none had been written. Before the move it was declared that seed 104 would be repeated on qwent and seed 109 on
hellmini, that each should equal its chas row in every column, and that any difference would be traced before a row of that machine was used (bead lamina-uii.1.6.3,
2026-12-20 02:55). Both are equal, as text. The columns read before recall (passes, committed chunks, recognition) also equal arm a1's, computed on chas, in all 20
draws made on the other machines. chas and qwent ran OpenJDK 25.0.5.1 on x86_64, and hellmini GraalVM 25.0.3 on arm64. The hellmini part was stopped twice more, at 03:31 for another job and at 06:08 by the
host's 2-hour limit, and only its unfinished draws were started again. Splitting the draws means block 3 was computed before block 2 was judged. That order cannot change the verdict: with
no miss the Wilson lower bound is .722 at look 1 and .912 at look 2, so the rule cannot stop MET before block 3, and one miss among the 300 fails the arm
whenever it is computed. The seeds, the looks and the rule are as declared.

[`a2/merge.py`](a2/merge.py) merges the parts in seed order, fails if a repeated seed differs, and recounts the table apart from the harness. The verdict is the
harness's own at fca7791, on the merged file with no draw left to compute (`judge.log`, `bar.out`). Its `study.log` holds the block lines of that later judging;
block 1's line as chas judged it is in `parts/chas-3/study.log`. The verdict lines of the other parts are not kept: they have fewer draws than a block. `scripts/` holds the two scripts that split the draws.
