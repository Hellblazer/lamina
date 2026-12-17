# Gain test: does any loop gain give both recognition and a held winner?

Outside the verdict, descriptive (lamina-uii.1.5.7). Written before the run.

## Question

The suppression work found a limit. After a chunk is selected, its read-back is a small term against eq 6's self-excitation at the calibrated
loop gain g_X = .021. The Phase 3 sweep found recognition falling above that gain: 56 of 80 lists at .021, 23 at .042, 4 at .0845. The sweep ran
with the loop open and no read-back. This test asks whether, with the read-back on, any gain gives recognition and a winner that the read-back
holds.

## Design

The harness is `ResonantListGain`, mode `gain` of `run.sh`. Seeds 11 to 18 use the sweep's lists and training (`calibrationLists(6, 10, seed)`,
80 lists). The rows are learned once per seed by the b1 store at the calibrated g_X and are held fixed, so only the probe's gain changes. Each list
is presented alone, with no final item, and read 10 units after the presentation ends (the sweep's settled reading) and again at 40 units. The
gains are .0845 × {1/8, 1/4, 1/2, 1, 2, 4, 8}.

The arms:
- LOOP: the sweep's circuit (loop closed, gates and H off) with zero rows.
- NORB: G with the read-back gate forced to 0.
- G: RDR-103's condition, with the read-back on.

At each gain:
- rec10: lists whose settled reading carries the list's identity (the sweep's rule).
- rec40: the same at 40 units.
- hold: rec10, and the same chunk is the largest above .2 at 40 units.

The read-back's contribution at a gain is G against NORB.

## Control

At every gain, LOOP's rec10 must equal the sweep's per-list settled recognition (`calibrate/sweep-lists.tsv`, column X_settled) on every one of
the 80 lists. If it does not, the harness is wrong and nothing else is read.

## Expectations

- G1. At the calibrated gain (1/4), G and NORB differ in rec10 by at most 4 lists, and G holds at most 4 more lists than NORB.
- G2. Above the calibrated gain, rec10 falls under every arm as the sweep's did, and the read-back's hold advantage (G hold minus NORB hold) is
  larger at 1/2 and 1 than at 1/4.
- G3. No gain gives both. "Both" means G's rec10 is at least 40 of 80 and G holds at least 8 more lists than NORB at the same gain.

If G3 fails, some gain gives both, and the limit found at the calibrated gain is a choice of calibration, not a property of the circuit. If G3 holds,
the read-back cannot hold a winner at any gain where the field recognizes lists, on these draws.

## Limits

The rows are learned at .021 and do not adapt to the probe's gain. The test reads 80 calibration lists, so it describes and decides nothing.
