# Spike B: the modulatory form at learning time (RDR-103 critical assumptions 5 and 6)

Bead lamina-uii. Code: `src/test/java/com/hellblazer/lamina/cortical/listparse/spike/ModulatoryStoreSpike.java`. Seeds 11 to 18, 80 lists, RDR-102's trained draws, reading b2 (the feed is the cued chunk's f1, saturated from step 0, as RDR-102's check of eq 3's term during the store).

## Expectation and falsifier (written before the run)

One change from RDR-102's topdown check (`docs/list-store-recall/topdown/`, T2 RDR-102 Key Discovery 13): the read-back term of `ListStore.learnTopDown` is multiplied by H(Y_i), the Heaviside of the current layer 6 activity, `Y_i += dt (1 - Y_i) f1 M_i H(Y_i)` (GK11 eq 13, GM00 eq A1). `ListStore.fixedPoint` is private; its loop is copied into the spike with the factor added, and with the factor off the copy is checked against `ListStore.learnTopDown` on the first chunks of each draw.

Expectation. An item that is not on the list has Y_i = 0 throughout (eqs 2 and 3 give it no drive, H(0) = 0), so its tap stays at the floor (1e-12), and replay from the b2 rows is 80 of 80, against 0 of 80 with the drive form (KD 13).

Falsifier. Any tap of an item not on the list above 1e-2 of the row's largest tap, or exact replay below 80 of 80.

Columns as `topdown.tsv`: absolute and relative row difference against the term off (the default rows), passes, exact and held replay, the M = 0 cues that performed; added: the largest off-list tap, relative to the row's largest tap and absolute, and the rows themselves (`off=` default row, `on=` the b2 row, per committed chunk) and what the on-rows performed.

## Result

Run on qwent (`lab-m`, `host.txt`, 9 minutes). Seeds 11 to 18, 8 draws, 80 lists, all draws settled, every row settled (14 to 17 passes; KD 13 had 11 to 15). Control: with H off, the copy of the loop equals `ListStore.learnTopDown` (last row and pass count) on 2 chunks in each of the 8 draws.

The falsifier did not fire.

| | default rows (term off) | drive form (KD 13, `topdown.tsv`) | b2, with H(Y_i) |
| --- | --- | --- | --- |
| exact replay | 80 of 80 | 0 of 80 | 80 of 80 |
| held noise | 80 of 80 | 0 of 80 | 76 of 80 |
| M = 0 cues that performed | 0 | 0 | 0 |
| unlearned-chunk cue that performed | 0 of 8 draws | 0 of 8 draws | 0 of 8 draws |
| largest off-list tap, relative to the row's largest | 1e-12 / largest | about .86 / .23 to .32 | 1.2e-12 (absolute 1.0e-12, the floor), 0 lists over 1e-2 |
| row difference against the default rows, relative to the largest default tap | | 2.73 to 3.50 | 1.77 to 2.60 |
| the same, absolute, largest tap | | .80 to .87 | .56 to .59 |
| after the first presentation | | 1.98e-2 to 4.13e-2 | 1.26e-2 to 1.43e-2 |

- Off-list taps: every tap of an item not on the list is exactly the floor (1e-12) in all 80 lists. This is structural: an unpresented item's Y is 0 at every step, H(0) = 0, and the average that sets the row is 0. The check is of the equations and the code, not a measurement that could have gone either way.
- On-list taps: the order gradient is kept in all 80 lists. For [2, 3, 0, 4, 5] the default row reads .316 .223 .145 .0821 .0310 and the b2 row .876 .668 .455 .229 .0431: same order, each tap about 2 to 3 times larger, the last item's tap relatively smaller (.049 of the first against .098). The feedback of presented items on themselves multiplies the taps and does not flatten the gradient. By reading, the window keeps it (an item that arrives later is fed for less of the window); no run here isolates that.
- The row is not the default row: it differs by 1.8 to 2.6 times the largest default tap. Replay from it is exact at the standard cue.
- Held noise (the harsher reading, noise on from step 0) is 76 of 80, four lists in draws 12, 14, 15 and 16 (adjacent seeds repeat lists, so these are fewer distinct lists). The default rows are 80 of 80. What those four performed under held noise was not recorded; the unheld readout performed the list. This is not part of the falsifier.

## What it means for RDR-103

Critical Assumptions 5 and 6 hold in reading b2 (committed chunk's f1 saturated from step 0, loop open): the modulatory form keeps the rows selective and the order gradient replayable, where the drive form gave 0 of 80. Recommendations:

1. Keep the H(Y_i) form in the store (Approach, change 2); the criterion (b) bars are met by it, and Assumption 5's check can be marked Verified on b2.
2. Rewrite criterion (b)'s absent requirement, or add to it. The off-list bound passes by construction, so it cannot fail for any H form; replay and the on-list gradient carry the test. Add an on-list requirement: the b1 and b2 rows keep the default rows' tap order in every list (every list here does), and report the largest tap against the default's, because the b2 taps are 2 to 3 times the default's and a read-back that large changes the cue plateau that RDR-102 measured on default rows.
3. Report held noise beside the replay, as the RDR does, and expect a small loss (76 of 80 here); do not read it as a failure of (b), which scores the standard reading.
4. b1 (the committed chunk's own trajectory, the loop closed) is untested by this spike. The b2 feed is the largest the term can be, so b1 with a smaller f1 early on should be no worse, but that is an inference.
