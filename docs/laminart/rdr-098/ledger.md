# RDR-098 ledger

## Phase 0 step 1: stability check controls (ART-3kvd.1.8)

Code: lamina 57c1482. Run on lab-remote (lab-m) 2026-12-09, `Rdr098StabilityControlsTest` and the slow test in
`LaminartRdr098InertnessTest`. Outputs: `phase0/controls/` (one file per case, `controls.tsv`, `reach.txt`).

| Control | Expected | Verdict | Deciding prong | Dropped shares P1 / P2 |
|---|---|---|---|---|
| Synthetic drift, slowest time constant 400 | stable | STABLE | d1 1e-6 to 1.6e-11 | 0 / 0 |
| Synthetic saddle, e-fold 230 | unstable | UNSTABLE | d1 grew 10 times | 0 / 0 |
| Copy saddle, RDR-097 p2-symw Fig 4 rest | unstable | UNSTABLE | d2 (antisymmetric) grew 10 times | 0.227 / 0.459 |
| Copy zero state, blank, attention 0 | stable | STABLE | | 0.334 / 0.333 |
| Copy tightened, p0-step1-v21-0 Fig 4 rest, as saved | same as after | STABLE | | 0.224 / 0.452 |
| Same state continued 3431.9 units to rate 1e-12 | same as before | STABLE | | 0.224 / 0.452 |

Every control gives its stated verdict, so the check passes step 1. The copy saddle is decided by the antisymmetric
perturbation, the row-split mode.

Measured reach (synthetic, 2000 variables, seed 98100, random share of the perturbation): e-fold 400 and 475 read
unstable, 500 to 2000 read undecided. The reach is 475 (bracket 475 to 500), against the RDR's arithmetic 650 for
p = 0.1; a random draw puts about 2.4% of its largest entry on one mode. Unstable modes slower than about 500 read
undecided, which withholds; the substantive critique of the Phase 0 code estimated that modes at or above an e-fold of
about 2100 read stable at 3000 units (A1's stated blind spot). Every later verdict is stated with this reach.

Inertness: with `wMinusScale` at 1, Figs 4 and 5 from rest with attention on and off reproduce the committed records;
44064 state values compared, all bit-identical.

Choices recorded from the Phase 0 code review and critique:
- The guard baseline is RDR-097's printed-model result built from the RDR-096 import plus `p0-step0-printed`
  (`p2-printed` holds no Fig 1 or Fig 3 runs).
- d(0) = 0 or a NaN reads undecided; both are withheld like unstable.
- The blank stimulus is unmirrored (mirroring is keyed on the stimulus name: FIG4, FIG5 and their attention-off forms).
- The blank run's own verdict must be stable for the modulation check to count.
- The Q4 reading is passed explicitly and recorded in the outcome; the `rdr098-q4-10000` ask is decided 2026-12-09 (option 1,
  recorded on ART-uqjn).
- Perturbation entries that would cross a bound are dropped with their mirror partners; on copy states 22% to 46% are
  dropped (m and s at 0), so directions out of the quiescent region are sampled less. The shares are stated with every
  verdict.

## Phase 0 steps 2-4 (ART-3kvd.1.9, .1.10, .1.11)

Code: lamina 6b6bf13. Run on lab-remote (lab-m, 6 threads) 2026-12-09. Outputs: `phase0/recheck/`, `phase0/attention/`.

Step 2, recheck of saved rest end states (3000 units): all 19 read STABLE (12 Fig 4/5: printed and the five RDR-097 V2
settings; 7 printed Fig 1/3). The stop rule does not fire (0 of 19 undecided). So none of RDR-097's rest-tier results
on these states rests on a saddle the check can see (reach 475). Mean S1/S2 as recorded in `recheck.tsv`: V2 settings
S1 0.023-0.024 (Fig 4) and 0.012-0.013 (Fig 5), S2 0.037-0.070; printed S1 0.21/0.20, S2 0.31/0.29. These are means;
the per-cell reading against the below-threshold bar (amended 2026-12-09) is added when the scorer change lands.

N on the printed states (signed z at cells 44-46, mean of rows 5 and 6): horizontal plane 0.115, 0.211, 0.256 (Fig 4)
and 0.101, 0.106, 0.161 (Fig 5); vertical plane -0.016 to -0.019 on both.

Step 3, blank attention control (printed circuit, attention peak 0.02, from rest): converged at t 681.1; largest layer
2/3 z V1 0.129, V2 0.094; RDR-097's modulation check is MET; the stability check reads STABLE, so the modulation check
counts toward scoring.

Step 4, attention diagnosis (Fig 4, V21 = 0, H_V1 scale 0, from rest): both runs converged (t 3684.8 with attention
0.02, t 5681.4 at 0). At mid-line (cells 24-25) attention raises the V1 readout from 0.129 to 0.332 (difference 0.203);
over the whole line (cells 6-43) the means are 0.241 and 0.240 (difference 0.001). With V2's feedback and V1's H removed,
attention redistributes activity along the line rather than adding to it. Per-cell values: `step4-line-table.tsv`.

## Phase 0 step 5 (ART-3kvd.1.14)

The saved end states of the printed model and of RDR-097's five V2 settings (V2 T+ 0.8, 0.9, 1.0 and H_V2 0.7, 0.8) were
re-scored under the new S1 and S2 bar: Figs 4 and 5 with attention on, from rest and probe starts 1 to 3, 48 end states.
No runs were made; `Rdr098Rescore` reads the `*.fp64-state.gz` files and the records beside them, and the scorer's own
`spreadStart` gives each reading. Outputs: `phase0/rescore/rescore.tsv` (one line per end state, with RDR-097's mean
beside the peak) and `phase0/rescore/summary.txt`. The bar is the largest layer 2/3 z at cells 47 to 51 over every row and
both orientation planes of a converged end state, at or below 0.2; V1 for S1, V2 for S2. The printed model's Fig 5 start 1
did not converge and does not meet.

| Setting | S1 rest | S2 rest | S1 robust | S2 robust | Step 2 Fig 4 / Fig 5 | S1 stable | S2 stable |
|---|---|---|---|---|---|---|---|
| printed | no | no | no | no | stable / stable | no | no |
| p2-tplus-0.8 | yes | yes | no | no | stable / stable | yes | yes |
| p2-tplus-0.9 | yes | yes | no | no | stable / stable | yes | yes |
| p2-tplus-1.0 | yes | yes | no | no | stable / stable | yes | yes |
| p2-hv2-0.7 | yes | yes | no | no | stable / stable | yes | yes |
| p2-hv2-0.8 | yes | yes | no | no | stable / stable | yes | yes |

The stable columns are met only with both rest end states stable, from step 2's verdicts.

Per-setting peaks. At the rest end states of the five V2 settings the V1 peak is 0.043 to 0.063 and the V2 peak 0.078 to
0.118. At Fig 4's probe starts V1 is 0.3915 to 0.3927 in every setting (row 6), well over the bar. At Fig 5 start 3,
three settings drop to a V1 peak of 0.069 to 0.085: T+ 0.9, T+ 1.0 and H_V2 0.7. The printed model's rest states sit at V1
0.39 and V2 0.51. The peak of every one of the 47 converged end states, V1 and V2, lies in the horizontal plane at row 5 or 6 (the 48th is the
printed Fig 5 start 1, which did not converge).

Reading. The five V2 settings meet S1 and S2 at the rest tier on both figures, with step 2's stable verdicts on both rest
end states. None meets them at the robust tier, because the Fig 4 probe starts sit near 0.39. All five miss R1 and R2
(`docs/laminart/rdr-097/scores/p2-*.txt`), so they are not admitted, and under the RDR's Q4 clause they are Q4
candidates: S1 and S2 met at the rest tier on both figures with stable end states, and not admitted. The printed model
does not meet S1 or S2 under either reading.
