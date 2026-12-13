# RDR-102 critical assumption 11 at n = 8: not completed

Declared 2026-12-12 with `../a11-field-n7/README.md`, which carries the protocol, the expectation and the falsifier; n = 8 (8,800 chunks in the field of 1 to 5 of 8 items) was to run "if time allows".

Run `field8`: `lab-remote -c lab-m --wait 180 --fetch target/list-store-recall/field8 -- bash docs/list-store-recall/spikes/run.sh field8 field 8 8 11 12 13 14 15 16 17 18`, on chas, 8 threads, started 15:42 on 2026-12-12 at rev 7b0ebd0 plus the spike code of the assumption 8 commit and the lists as `ListRecallStudy.lists` drew them before lamina-lja. The harness writes a draw's record when the draw finishes. At 17:56, 2 h 14 min in, with the java process at 800 percent CPU (1,067 CPU minutes), no draw had finished, and I stopped the run (SIGTERM to my own `lab-remote`, which ended the remote java too). Nothing was fetched, so there is no record of any draw.

For scale, at n = 7 the unsettled draws took 231 s to train and 1,535 to 1,971 s to score on the same host (`../a11-field-n7/field.tsv`), 8 draws on 8 threads in 37 minutes; the cost of scoring grows with the chunk count (8,800 against 3,619) and with the committed chunks, which the cap-bound draws multiply.

Verdict: no result at n = 8. Assumption 11 stands on n = 7 as recorded there. A run that fits would take fewer draws per host (2 draws on 8 threads each, or the draws split across hosts) or a longer grant; the per-draw record is written as each draw ends, so a partial run keeps what finished.
