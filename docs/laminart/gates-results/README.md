# RDR-095 figure gate outputs

The readouts behind RDR-095's figure gates (T2 `dyad_rdr/095-gate-results`): for each stimulus, the FP64 copy's readout and the kit's, scored against the digitized figures of Raizada & Grossberg 2001. The result and its reading are in `../../rdr/RDR-095-laminart-on-the-laminar-kit.md` ("Result"); the cross-check of the scorer is `Rdr096PassRuleResultsTest`.

## Layout

- `CENTRE/`, `CEILING/`, `FLOOR/`, `ZERO_AT_HALF/`: one directory for each reading of the digitized kernels. CENTRE reads a digitized value at its bin's centre and is the reading in force; FLOOR and CEILING read the bin's edges, and ZERO_AT_HALF reads a zero entry as half a bin (RDR-096). Each holds 20 files: for each of nine stimuli (`FIG1_LOW_FLANKERS`, `FIG1_LOW_ALONE`, `FIG1_HIGH_FLANKERS`, `FIG1_HIGH_ALONE`, `FIG3A`, `FIG3B`, `FIG3C`, `FIG4`, `FIG5`) a `<stimulus>.fp64.txt` and a `<stimulus>.kit.txt` with the readout values of the two implementations, then `score-calibration.txt` (gates G1 and G3, Figs 1b, 1c and 3e) and `score-heldout.txt` (G4 and G5, Figs 4c and 5c).
- `attention/`: `FIG4.txt` and `FIG5.txt`, the readout with attention on, with it off, and the difference (`LaminartAttentionEffectTest`, which is not a gate).
- `fp32-readout-error.txt`: for each of the nine stimuli, the largest difference between the kit and the FP64 copy at the readout values (at most 2.4e-5, at `FIG4`), the kit's final rate and the FP64 copy's settle time.

## Duplicates

The 36 `*.fp64.txt` files (nine stimuli at four readings) are byte-identical, by md5, to the `<stimulus>.rest.fp64.txt` files of the same name and reading in `../rdr-096/step0/printed/<reading>/`; the printed directories hold two more files for each stimulus (`.rest.fp64-run.txt` and `.rest.fp64-state.gz`) and two more stimuli (`FIG4_ATT_OFF`, `FIG5_ATT_OFF`). The 36 files total 16,430 bytes. Both sets are cited (RDR-095 and RDR-096 name this directory) and read by tests (`LaminartGateScoreRunsTest` reads `CENTRE/`; `Rdr096PassRuleResultsTest` and `Rdr096Step0Scorer` read this directory), so neither copy is removed.
