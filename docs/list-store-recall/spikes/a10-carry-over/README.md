# RDR-102 critical assumption 10: rest between presentations

Declared 2026-12-12, before the run. Bead `lamina-qio`. Seeds 11 to 18 (80 lists), the lists of `ListRecallStudy.lists` as they stand at this commit.

Assumption 10: the store needs each presentation to start from rest. The store as shipped builds a fresh circuit per row and resets it (`ListStore.fixedPoint`). Here the store runs with eq 3's term off (as shipped) but without the reset: for each draw, one `ListParseKitCircuit` whose chunk layer has one cell per list, the lists presented in the learner's order (index order), each over its window (0 to 5 L time units, the presentation), and the next starts from the state the previous one ended in, working memory (X and Y) and the chunk layer included. The row of a list is the gate-weighted time average of Y over its own window, as in `ListStore`, and is written to each of the list's committed chunks. Recall is the shipped `ListRecall` with those rows.

The same loop with a reset before each presentation is run as the control: its rows must equal `ListStore`'s (`RecallSpikeTest#theLoopedFromRestRowsAreTheStoresRows`, reported here as the largest difference), so the loop is the store with the reset as the only change.

KG14's learner resets its field at every trial (`SearchLearner.presentList`), and the learner is not changed here; what is carried over is the store's circuit, the only place a learned row meets working memory with the term off. A row only matters to the read-back, so the question is whether carried-over working memory writes items that are not on the list, or a different order, into M.

## Expectation and falsifier

Expectation, from RDR-099 Gap 4: with carry-over, a wrong superset or a phantom item can appear, so the later rows differ from the from-rest rows and some lists no longer replay exactly. The first list of each draw starts from rest either way and must match.

Falsifier for "rest is needed": with carry-over, replay is still 80 of 80 on seeds 11 to 18, and every row matches its from-rest row to 4e-3 (the largest tap difference, absolute). If either fails, rest is shown to matter for this circuit.

Run: with the other spikes of `suite6` (`spikes6`). Records: `carry.tsv` (per list: row difference absolute and relative to the largest tap, exact from rest and with carry-over, what the carried-over rows performed), `carry.out`.

## Result

Run `spikes6b` (qwent, rev 7b0ebd0 plus the spike code of the a8 commit, host in `host.txt`), seeds 11 to 18, 8 draws, 80 lists, 131 committed chunks. A first run, `spikes6`, hit the 7200 s cap of `lab-run` before this spike wrote anything (see `../a7-cue-form/README.md`), so it was rerun alone; it took 219 s.

| | from rest | with carry-over |
| --- | --- | --- |
| exact lists of 80 | 80 | 8 |
| lists whose rows are within 4e-3 of the from-rest rows | 80 | 8 |

The 8 that match are the first list of each draw, which starts from rest either way (row difference 0.000e+00). The other 72 lists all fail. Their rows differ from the from-rest rows by .30 to .49 in the largest tap, 1.03 to 2.17 times the largest tap of the row. Of the 72, 71 perform an item that is not on the list (a phantom item), 54 lose an item that is, and 1 performs the list's items in another order; typically a list of 3 performs 5 items, the residue of the earlier lists, for example `[5, 2, 0]` performs `[2, 5, 3, 0, 4]`. Working memory holds the earlier lists (the X-Y loop at b = .7 holds a stored item), so the time average of Y over a later presentation includes them.

The from-rest loop of this spike, one circuit with a chunk cell per list and a reset before each presentation, gives the rows of `ListStore` exactly (largest difference 0.000e+00), so the carry-over is the only change between the two columns.

The falsifier for "rest is needed" did not fire: replay is 8 of 80, not 80 of 80, and 72 rows are far from the 4e-3. Rest between presentations is needed for the store of this circuit with eq 3's term off, and the failure is the one RDR-099's Gap 4 describes: items that are not on the list in the stored pattern.

Limits. One presentation per list, in the learner's index order, once, so the later lists carry the residue of one to nine earlier ones; the learner's field is not run with carry-over (it resets at each trial and is not changed). What is carried is the item layers and the chunk layer of the store's circuit; with the term off the chunk layer cannot enter Y, so the working memory is what matters, and this spike does not separate the two. The learner with carry-over, and the print's gate with the term on, were not run.

Verdict on assumption 10: verified. Rest is needed.
