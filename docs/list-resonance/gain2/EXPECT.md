# Gain test, revised: does any loop gain give both recognition and a held winner?

Outside the verdict, descriptive (lamina-uii.1.5.7). It replaces gain1 (`gain1/WITHDRAWN.md`) and was written after one look at data: the
seed-11 timing run at the calibrated gain, read at +10 and +40 under LOOP, NORB and G (numbers in `gain1/WITHDRAWN.md`). That look chose the
change. The reading times and the scoring below were set so that a winner that forms late can still count, and they were not tuned to those
numbers further.

## Question

After a chunk is selected, its read-back is a small term against eq 6's self-excitation at the calibrated loop gain g_X = .021. The Phase 3
sweep found recognition falling above that gain (56 of 80 lists at .021, 23 at .042, 4 at .0845). That sweep ran with the loop closed, the gates
and H off, and no read-back. This test asks whether, with the read-back on, any gain gives recognition and a winner that the read-back holds.

## Design

The harness is `ResonantListGain`, mode `gain` of `run.sh`. The lists and the training are the sweep's: seeds 11 to 18,
`calibrationLists(6, 10, seed)`, 80 lists. The rows are learned once per seed by the b1 store at the calibrated g_X and held fixed, so only the
probe's gain changes. The gains are .0845 × {1/8, 1/4, 1/2, 1, 2, 4, 8}. Each list is presented alone, with no final item, and read every
5 units from the end of the presentation to +70 (15 readings).

The arms:
- LOOP: the sweep's circuit (loop closed, gates and H off) with zero rows.
- NORB: G with the read-back gate forced to 0.
- G: RDR-103's condition, with the read-back on.

For each list:
- rec10: the reading at +10 carries the list's identity. This is the sweep's settled recognition, used for the control.
- tRec: the first reading that carries the list's identity.
- recBy: tRec is at or before +40, which leaves at least 30 units to watch the winner.
- held: recBy, and the chunk first recognized is the largest above .2 at every later reading through +70.

A recognition is the largest chunk above .2 carrying the list's tag, as in the sweep. A change of winner between two readings 5 units apart is
not seen. The read-back's contribution at a gain is G against NORB.

## Control

At every gain, LOOP's rec10 must equal the sweep's per-list settled recognition (`calibrate/sweep-lists.tsv`, column X_settled) on all 560
list-gain cells. If it does not, the harness is wrong and nothing else is read.

## Expectations

- H1. At the calibrated gain (1/4), G's recBy is within 8 lists of NORB's, and G holds at most 4 more lists than NORB.
- H2. No gain gives both. "Both" means G's recBy is at least 40 of 80 and G holds at least 8 more lists than NORB at the same gain.

The reader reports which clause limits H2. If no gain has G's recBy at 40 or more, the limit is recognition: the gated circuit does not
recognize half the lists at any gain, whatever the read-back does. If some gains do but none has the hold advantage, the limit is the hold.
If a gain has both, H2 fails, and the limit found at the calibrated gain is a choice of calibration rather than a property of the circuit.

The hold advantage is a count over all 80 lists, and held is a subset of recBy, so a read-back that raises recognition alone also raises
it. The reader therefore also prints the advantage on the lists both G and NORB recognize by +40; H2 is scored on the count as declared.

The thresholds 40 (half the lists), 8 and 4 (a tenth and a twentieth) are set by convention, not from a noise estimate. The reader also
prints recBy and held for every arm at every gain, and held as a share of recBy, so the result can be read without them.

## Limits

The rows are learned at .021 and do not adapt to the probe's gain. The test reads 80 calibration lists, so it describes and decides nothing.
