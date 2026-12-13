# The g_X recognition sweep and its held-out check (RDR-103 Phase 3, lamina-uii.1.5.2 and .1.5.3)

Declared before the run. Mode `calibrate` of `docs/list-resonance/run.sh`; the harness is `ResonantListModes.calibrate`.

## Rows in place during the sweep

None. Recognition is scored on the frozen field, with LIST PARSE's layer 4 X feeding the chunk cells through the loop feed
(the bottom-up sum and the feedforward off-surround, with the per-item gate Z^X on g_X [X_i]+). No top-down read-back is in the circuit, so no rows
are in place: neither RDR-102's default rows nor the b1 rows are read (`ResonantList.settleBoth` takes no row matrix). The per-chunk gates z_J and the
H form are off. The reason is that the sweep chooses one gain from recognition alone, before any store is compared; the same holds for STORE 2's x,
which KG14 reads from its own item layer with no read-back.

## List stream

Seeds 11 to 18 and the held-out seeds 100 to 102 draw run 3's unhashed stream, `new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17)`
(`ResonantListStudy.listsOfRun3`), the stream of Key Discovery 13 and of spike D, so the lists are those of the comparisons. Adjacent seeds repeat lists in
this stream; every count below is reported with the number of distinct lists.

## Rule

g = .0845 x {1/64, 1/32, 1/16, 1/8, 1/4, 1/2, 1, 2, 4, 8}. A list is recognized when the largest chunk above .2 (`Kg14Params.THRESHOLD`), ten time
units after the presentation ends, carries the list's identity (the settled chunk: this RDR's measure). g_X is the gain with the most lists
recognized; ties go to the smaller gain (RDR-103 lines 386 to 394).

The first-crossing reading (RDR-102's measure, the first step at which any chunk is above .2) is read from the same runs for X, and for STORE 2's x on the same
draws, and reported beside the settled reading (lamina-gxc). It does not choose the gain.

STORE 2's x is read as `XAmplitudeSpike.settledBaseline` reads it: the largest chunk above .2 at 1.5 L + 10 units on KG14's own clock.

## Held-out check

The chosen gain on seeds 100, 101 and 102 (3 draws, run 3's list stream), recognition only. It passes when the lists recognized through X
(settled) are at least half of the lists STORE 2's x recognizes (settled) on the same draws. If it fails, Phase 3 stops and the RDR is revised.

## Controls

At g = 0 no list is recognized by either reading. STORE 2's x must recognize at least one list of the held-out draws, or the check is vacuous (T0).

## Files

`sweep.tsv` (a row per gain, with a g = 0 row: settled and first-crossing counts, per seed, distinct lists), `sweep-lists.tsv` and `heldout-lists.tsv` (a row per
gain, seed and list: X settled, X first crossing, x settled, x first crossing; the per-list rows that sum to the sweep and held-out counts), `control.txt` (the g = 0 control's measured counts, with the draws and
lists examined), `x.tsv` (STORE 2's x per draw, both readings), `heldout.tsv` (per held-out seed: X and x, both readings), `calibrate.txt` (the verdict), `gx.txt` (only if the held-out check passes; a record, not the
frozen constant, which is lamina-uii.1.5.4), `host.txt`, `calibrate.out`.

## The rerun

The first record (c43874c) predated `sweep-lists.tsv`, `heldout-lists.tsv`, `control.txt` and the g = 0 row, and the calibration was rerun for them at 1b78270 on
2026-12-13. The expectation stated before the rerun was 56 of 80 settled and 59 first crossing at .021125 on seeds 11 to 18, 19 of 30 settled on the held-out
seeds, and g_X unchanged, with a difference in any of these stopping Phase 3. All of them reproduced. `sweep.tsv` differs from the first record only by the added
g = 0 row (0 of 80 under both readings), and `heldout.tsv` and `x.tsv` are identical to it. The files here are the rerun's.
