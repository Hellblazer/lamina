# LAMINART records

Verdict (47ee844, 2026-12-10; C2b revised in c10b7c5, 2026-12-12). The kit holds LAMINART's equations as transcribed (Raizada & Grossberg 2001; the FP64 copy agrees to 2.4e-5) and the audit found no transcription defect. At the
printed parameters the circuit does not reproduce Figs 4c and 5c, and three RDRs searched for the difference without finding it (RDR-096 inconclusive, RDR-097 and RDR-098 not found). RDR-100 closed that
search and set the bar as capability tests. On the setting `core5-cg4` (five levers off print) at K = 2, the paper's own orientation count, the kit holds stable rest (C1), contour completion (C2a), attention (C3), the Fig 1b and 3e orderings (C4), and the
path-among-distractors test C2b on the redesigned stimulus c2b4 (n = 24, all three contrasts above zero), so the capability bar is met. The first C2b stimulus, c2b3, was not met; it was not matched in drive. lamina-jho (six orientation planes) ended not met at K = 6 on a build with three code defects, so it is no evidence about more planes (`capability/README.md`). RDR-101 (twelve planes with cross-orientation controls) is deferred: K = 2 meets the bar and twelve planes are an extension nothing depends on; its records are in `capability/`. The scoreboard row is in `../README.md`.

## Subdirectories

- `capability/`: the capability record (C1 to C4, the `core5-cg4` setting, the C2b redraws) and its run outputs. Start with `README.md`.
- `rdr-096/`: RDR-096's tries ledger, Step 0 runs at the four kernel readings and eight kernel draws, the bistability probes, and a summary figure. Index in `rdr-096/README.md`.
- `rdr-097/`: RDR-097's tries ledger, the Phase 1 reading of three papers, and 455 run records with their scores. Index in `rdr-097/README.md`.
- `rdr-098/`: RDR-098's ledger and outcome, Phase 0 stability controls, Phase 1 and Phase 2 runs and scores. Index in `rdr-098/README.md`.
- `matching/`: lamina-5ji, whether the circuit produces the ART matching rule through the folded V2 to V1 feedback, with the theory seat's answers on its three properties. Start with `README.md`.
- `audit/`: the implementation audit of the FP64 copy and the kit written for RDR-097, with per-area notes (equations, kernels, kit, stimuli). `laminart-implementation-audit.md` has the verdict.
- `readout-rescore/`: re-scores saved Fig 4 and Fig 5 end states under 13 readouts. No readout of layer 2/3 activity brings the printed model's deviation down by about 0.05 or reproduces the paper's negative values (`README.md`, `table.txt`).
- `gates-results/`: RDR-095's figure gate outputs for the FP64 copy and the kit, one directory per kernel reading (`CENTRE`, `CEILING`, `FLOOR`, `ZERO_AT_HALF`), the attention runs, and the FP32 readout error.
- `bench/`: JMH and step-cost records for the RDR-095 kit changes (`kit-costs/`, `kit-pairs/`, `laminart-step/`) with the scripts that made them.

## 2026-12-24: attention with V2 and with V1 alone (build order item 8)

The ground-truth pass on Raizada and Grossberg 2001 found no constant or equation of the port that disagrees with
the page (59 rows: 51 agree, 7 undecided, none wrong in the repository). Two choices that bear on the attention
result are not printed: the grid the attention Gaussian is measured on, and whether the Fig 4 and Fig 5 runs
included V2.

The first has nothing to vary. The model lattice has one cell per raster pixel, so the printed standard deviation
of 1.5 is the same in cells and in pixels. The size of the grid itself is unprinted and was not varied.

The second was run. `LaminartAttentionEffectTest` converges Figs 4 and 5 on the FP64 copy at the printed parameters
with CENTRE kernels, with the attention peak at 0.02 and at 0, once with V2 and once with V1 alone (no V21 term in
eq 14). The table gives the difference, attention on minus off, in the readout of layer 2/3 over the 51 cells.
Attention is centred at column 5.5.

| Run | Largest rise | Largest fall | Sum over cells |
| --- | --- | --- | --- |
| Fig 4, with V2 | +0.096 at cell 45 | -0.133 at cell 11 | -0.206 |
| Fig 4, V1 alone | +0.026 at cell 5 | -0.028 at cell 11 | +0.048 |
| Fig 5, with V2 | +0.002 at cell 17 | -0.047 at cell 3 | -0.136 |
| Fig 5, V1 alone | +0.017 at cell 5 | -0.010 at cell 9 | +0.038 |

With V2 the result of RDR-095 is reproduced: on Fig 5 attention only suppresses. With V1 alone the sign changes.
Cells 1 to 7 rise, most at the attended position, on both figures, and the sum over cells is positive. The rise is
local: on Fig 5 nothing beyond cell 9 moves by more than 0.001, so it does not travel along the contour.

The expectation written down before the runs was that neither choice would turn the suppression into an
enhancement. The V1-alone runs show it wrong at the attended position. What this does and does not say: the
suppression under attention comes through the V2 loop, not from the attention term in V1; and V1 alone gives a
small local enhancement, not the enhancement that flows along the attended line in the paper's Fig 4. The curves
were not compared with the paper's figures, the default still includes V2, and no parameter was changed. The
curves are in `gates-results/attention/`, with `-v1-alone` in the name for the second pair.

The printed layer 6 time constant, delta_C = 0.25 (p. 24), is not in the package: layer 6 is solved at equilibrium,
where it does not enter.
