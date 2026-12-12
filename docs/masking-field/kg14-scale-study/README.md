# lamina-8jf: the scale study's hold-out

`PROTOCOL.md` is the protocol, declared before the run. `summary.txt` is the harness's output; the other files are its records.

The hold-out is 80 trials: n = 6 to 9 items (516 to 3,609 chunks), seeds 0 to 4, the lists 0 / 0 1 / 0 1 2 / 0 1 2 3. That is one list per list
length in each draw, so a trial is a draw at a length, and the counts in `summary.txt` (P 71 of 80, 9 misses, CF-N 80 of 80) are counts of
draws, not of lists. The correction of 2026-12-12 (lamina-mi8) does not change them. The structured field is unchanged by relabeling the items, so the lists of one
length in one draw share one outcome, and counting every list of a draw as a trial overstates the evidence; the later studies that scored every list
(`../kg14-at-scale`, `../kg14-scale-learned`) had that defect and were rewritten to report draws. `trials.tsv` has one row per n, seed and list, and no n, seed and length
appears twice (100 rows a run: the 80 trials and the 20 partners at n = 5).

Reading the 9 misses by draw and length: n 6, 7, 8 and 9 at seed 0 lose the 2-item list; n 9 at seed 1 loses the 2-item list; n 9 at seed 2 loses the
3-item list; n 7, 8 and 9 at seed 4 lose the 1-item list. Every miss is a chunk for the list plus one extra item. The `trace` and `trace-cfn`
directories (100 files each, about 30 MB unpacked) are kept as `trace.tar.gz` (8.7 MB) and `trace-cfn.tar.gz` (9.1 MB). Unpack both here with
`tar -xzf trace.tar.gz && tar -xzf trace-cfn.tar.gz`, from this directory; each archive unpacks to its own directory name. `Kg14ScaleStudy` and its
harness test read and write `trace-cfn` as a directory, so unpack before a run that reads it. The unpacked directories are not tracked.
