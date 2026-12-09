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

## Phase 1 summary (ART-3kvd.2.5 to 2.7, 2.9, 2.11)

Code: lamina c8f97b8 (runner, report and switch at 4590198). Runs: lamina 8c50528 (W- x0.2, with its Stage B) and 14c3d3b
(the rest of the screen, Stage R and the diagnostic). Run on lab-remote; local logs `lab-out/rdr098-p1-repro.log`
(W- x0.2, chas lab-m) and `lab-out/rdr098-p1-screen.log` (hellmini lab-mac-m), not committed. Outputs: `phase1/runs/<setting>/`
(`screen.txt`, `stage-r.txt`, the run, check and state files) and `phase1/scores/<setting>.txt`. Every run uses the CENTRE
kernel reading and the printed attention peak 0.02 (0 for the attention-off runs of Stage B).

Counts. Twelve settings are declared by steps 1 to 3: nine ran and three were gated out. The nine made 48 screening runs
(18 Stage A, 14 Stage B, 16 Stage R) and 48 stability checks, 3000 units each: 45 STABLE, 2 UNSTABLE, 1 not converged
(recorded not stable). 47 of the 48 runs converged at the stop rate. The layer-6-only diagnostic made 3 more runs, all
converged, with no checks (report only). Two runs used the rerun-to-40000 allowance: W- x0.2 FIG5 start 3 did not
converge (largest rate 1.5e-4, V1 peak z 0.392 at t 40000), and (d) FIG5 rest converged at t 12302.6.

The stability verdicts carry Phase 0's reach: a mode with an e-fold time above about 475 can read stable or undecided, so
STABLE here means no unstable mode faster than that was seen.

### Per-setting results

S1 and S2 are RDR-098's: the largest layer 2/3 z at cells 47 to 51 over every row and both planes, at or below 0.2, from
converged end states with a STABLE check. R1 and R2 are RDR-097's (below 0.02). "Rest" is the rest tier on both figures
(FIG4 and FIG5 with attention on, from rest). Stage A verdicts are the FIG4 / FIG5 rest end states. Combinations (a) to
(d) all use V2 T+ 1.0.

| Setting | Support class | Stage A | S1 / S2 at rest | R1 / R2 at rest | Route | Stages made | Robust tier | Admitted | Q4 candidate |
|---|---|---|---|---|---|---|---|---|---|
| W- x0.2 | text | STABLE / STABLE | met / met | met / met | Stage B | A, B | S1, S2, R1, R2 not met (Stage B) | yes | no (admitted) |
| W- x0.15 | outside | STABLE / STABLE | met / met | missed / missed | Stage R | A, R | S1, S2 not met (Stage R) | no | yes |
| W- x0.25 | text | STABLE / STABLE | missed / missed | missed / missed | none | A | not made | no | no |
| W- x0.5 | outside | STABLE / STABLE | missed / missed | missed / missed | none | A | not made | no | no |
| (a) V1 T+ 1.25 | outside | STABLE / STABLE | met / met | missed / missed | Stage R | A, R | S1, S2 not met (Stage R) | no | yes |
| (b) H_V1 0.7 | outside | STABLE / STABLE | met / met | missed / missed | Stage R | A, R | S1, S2 not met (Stage R) | no | yes |
| (c) (a) + symmetrised W | outside | STABLE / UNSTABLE | missed / missed (unstable FIG5 end state) | missed / missed (same) | none | A | not made | no | no |
| (d) (b) + symmetrised W | outside | STABLE / STABLE | met / met | missed / missed | Stage R | A, R | S1, S2 not met (Stage R) | no | yes |
| W- x0.15 + symmetrised W | outside | STABLE / UNSTABLE | missed / missed (unstable FIG5 end state) | missed / missed (same) | none | A | not made | no | no |
| W- x0.2 + symmetrised W | outside | none | none | none | gated out | none | none | no | no |
| W- x0.25 + symmetrised W | outside | none | none | none | gated out | none | none | no | no |
| W- x0.5 + symmetrised W | outside | none | none | none | gated out | none | none | no | no |

Gated out, nothing made (`lab-out/rdr098-p1-screen.log`): step 3 runs the symmetrised form only for a scale that meets S1
and S2 and misses R1, R2 or both. The x0.2 parent opened Stage B (it meets R1 and R2), and the x0.25 and x0.5 parents
miss S1 and S2.

The rest-tier columns read the stable layer of the scorer: a measure counts only if its end states are STABLE. For (c) and
for symmetrised x0.15 the FIG4 rest end state is stable but the FIG5 rest end state is UNSTABLE (the antisymmetric
perturbation d2 grew from 1e-6 to 0.142 for (c) and to 1.5e-5 for symmetrised x0.15, past the 10-fold bar), so the
measures read from it are not met. Read without the check, the same end states would show S1, S2, R1 and R2 met (R1 and
R2 exactly 0.000000 at FIG5 rest, S1 0.033 and 0.020, S2 0.072 and 0.061): the check is what withholds them.

Peak z at cells 47 to 51 of the rest end states, V1 / V2, FIG4 then FIG5, and R1 / R2 at rest (`phase1/scores/*.txt`):

| Setting | FIG4 S1 / S2 peak | FIG5 S1 / S2 peak | R1 FIG4 / FIG5 | R2 FIG4 / FIG5 |
|---|---|---|---|---|
| W- x0.2 | 0.000 / 0.000 | 0.032 / 0.094 | 0.0025 / 0.0077 | 0.0001 / 0.0157 |
| W- x0.15 | 0.000 / 0.000 | 0.020 / 0.061 | 0.0002 / 0.1403 | 0.0001 / 0.2790 |
| W- x0.25 | 0.385 / 0.506 | 0.385 / 0.505 | 0.1945 / 0.1287 | 0.3008 / 0.2023 |
| W- x0.5 | 0.392 / 0.510 | 0.392 / 0.512 | 0.1772 / 0.0980 | 0.4183 / 0.2407 |
| (a) | 0.030 / 0.077 | 0.032 / 0.076 | 0.1746 / 0.1098 | 0.2120 / 0.1911 |
| (b) | 0.046 / 0.095 | 0.033 / 0.077 | 0.1861 / 0.1347 | 0.2159 / 0.1933 |
| (c) | 0.030 / 0.076 | 0.033 / 0.072 (unstable) | 0.0000 / 0.0000 (unstable) | 0.0000 / 0.0000 (unstable) |
| (d) | 0.046 / 0.095 | 0.034 / 0.073 | 0.0000 / 0.1346 | 0.0000 / 0.1971 |
| W- x0.15 + symmetrised W | 0.000 / 0.000 | 0.020 / 0.061 (unstable) | 0.0000 / 0.0000 (unstable) | 0.0000 / 0.0000 (unstable) |

At W- x0.2 the FIG5 S2 mean that RDR-097 used is 0.0477, so its S2 at FIG5 rest meets the peak bar and misses RDR-097's
below-0.02 mean bar; every other W- x0.2 rest value above meets both. R2 at FIG5 rest, 0.0157, is the closest of its met values
to the bar of 0.02.

### Stage B, W- x0.2 (the one setting that reached it)

All 16 runs on disk, 15 converged and read STABLE; FIG5 start 3 did not converge by t 40000 and counts as not met. The
robust tier is not met on S1, S2, R1 or R2. From the probe starts the line spreads: FIG4 starts 1 to 3 have V1 / V2 peak z
0.374 / 0.496, 0.373 / 0.493 and 0.374 / 0.496 (row 6, cell 51), FIG5 starts 1 and 2 0.372 / 0.493. R1 at FIG4 starts 1 to
3 is 0.184, 0.242, 0.196 and R2 0.377, 0.296, 0.374. G4(a), G5(a) and G5(b) are not met at rest (-0.0015, 0.0646, 0.0147,
against 0.057, 0.072, 0.077) or at any start. The modulation check is not run in Phase 1, so those three read UNKNOWN as a
tier and the per-start values are the reading; Phase 2 runs the blank stimulus.

### Stage R (report only: Stage R enters no outcome rule)

FIG4 starts 1 to 3 and FIG5 start 1 for each setting that met S1 and S2 at rest and did not reach Stage B. All 16 runs
converged and read STABLE. S1 and S2 are not met at the robust tier by any of the four, because every probe start has a
V1 peak z of 0.335 to 0.392 and a V2 peak of 0.434 to 0.468, row 6, cell 51 (`phase1/runs/*/stage-r.txt`).

| Setting | V1 peak z, FIG4 starts 1-3 | V1 peak z, FIG5 start 1 | V2 peak z, FIG4 starts 1-3 | V2 peak z, FIG5 start 1 |
|---|---|---|---|---|
| W- x0.15 | 0.3492 to 0.3495 | 0.3353 | 0.4661 to 0.4676 | 0.4553 |
| (a) | 0.3563 to 0.3568 | 0.3558 | 0.4341 to 0.4343 | 0.4347 |
| (b) | 0.3922 to 0.3924 | 0.3921 | 0.4415 to 0.4419 | 0.4423 |
| (d) | 0.3922 to 0.3924 | 0.3921 | 0.4415 to 0.4419 | 0.4424 |

### Reproduction control

W- x0.2 FIG4 from rest, attention on, reproduces the audit's row "V21 = 1, W- x 0.2, att on" (`docs/laminart/audit/notes-equations.md`,
line 118) to four decimals:

| Measure | Audit | Phase 1 (`scores/p1-wminus-0.2.txt`) |
|---|---|---|
| S1 (RDR-097 mean) | 0 | 0.000000 |
| S2 (RDR-097 mean) | 0 | 0.000000 |
| R1 | 0.0025 | 0.002515 |
| R2 | 0.0001 | 0.000071 |
| G4(a) | -0.0015 | -0.001543 |

The audit stopped its runs by the same 1e-7 rate rule; this run's end state also reads STABLE at 3000 units (FIG4 rest
converged at t 865.5).

### Layer-6-only diagnostic (step 4, report only)

FIG4_ATT_OFF from rest, V21 = 0, `layer4NoBottomUp` on (V1 layer 4 driven only through layer 6), support class outside.
All three runs converged (t 686.9, 684.7, 684.6 for W- x1, x0.25, x0.2) with no halvings
(`phase1/runs/p1-l6only-*/FIG4_ATT_OFF.l6only.report.txt`, per-cell table `FIG4_ATT_OFF.l6only.table.tsv`).

| W- scale | V1 layer 4 largest abs y, line (cells 6-43) | V1 layer 4 largest abs y, cells 47-51 | V1 layer 2/3 largest z, line | V1 layer 2/3 largest z, cells 47-51 |
|---|---|---|---|---|
| 1 | 0.0913 | 2.2e-8 | 0.1204 | 0 |
| 0.25 | 0.0878 | 1.2e-6 | 0.1163 | 0 |
| 0.2 | 0.0856 | 1.6e-6 | 0.1138 | 0 |

Read against the sources, as the RDR states them. G&R 2000 reports layer 4 "only slightly above zero" for layer-6-only
drive and gives no numeric bar, so the layer 4 column has nothing to be met or missed against. The 0.2 bar is R&G 2001's
layer 2/3 output threshold; layer 2/3 z on the line is below it at every scale (0.114 to 0.120) and is 0 at cells 47 to 51.
Lowering W- from 1 to 0.2 changes the largest layer 4 value on the line by about 6% and the layer 2/3 value by about 5.5%.
No outcome reads this diagnostic.

### Admission list

Admitted to Phase 2 (S1, S2, R1 and R2 met at the rest tier on both figures, every read end state stable at 3000 units):

- W- x0.2, support class text reading, `p1-wminus-0.2`.

It is the only admitted setting. Phase 2 therefore runs for it: 28 new stimulus runs, the blank run at 0.02, and the two
10000-unit checks on its FIG4 and FIG5 rest end states. Two facts bear on that run. Its FIG5 start 3 did not converge by
t 40000, and Phase 2's all-stimuli, starts 1 to 3 runs include it. Its rest values read STABLE only to the reach stated
above, and the 10000-unit check is what tests that.

### Q4 candidates (S1 and S2 met at the rest tier on both figures with stable end states, not admitted)

From Phase 1, four settings (`Rdr098Scorer.q4Candidate`; `Q4_COUNTS_10000_UNIT_LOSS` is true, which matters only for an
admitted setting that later loses a measure at 10000 units, so it does not change this list):

| Setting | Support class | Reason not admitted | Stage R robust tier |
|---|---|---|---|
| W- x0.15 | outside | R1 0.1403 and R2 0.2790 at FIG5 rest (FIG4 rest met: 0.0002, 0.0001) | S1, S2 not met |
| (a) V2 T+ 1.0, V1 T+ 1.25 | outside | R1 and R2 missed on both figures (R1 0.1746 / 0.1098, R2 0.2120 / 0.1911) | S1, S2 not met |
| (b) V2 T+ 1.0, H_V1 0.7 | outside | R1 and R2 missed on both figures (R1 0.1861 / 0.1347, R2 0.2159 / 0.1933) | S1, S2 not met |
| (d) (b) with symmetrised W | outside | R1 0.1346 and R2 0.1971 at FIG5 rest (FIG4 rest met: 0) | S1, S2 not met |

Not candidates: W- x0.25 and x0.5 (S1 and S2 missed at rest), (c) and symmetrised W- x0.15 (FIG5 rest end state UNSTABLE, so
S1 and S2 are not met from it), and the three symmetrised variants that were gated out.

Carried from Phase 0 step 5, per the RDR: RDR-097's five V2 settings (V2 T+ 0.8, 0.9, 1.0 and H_V2 0.7, 0.8) are also Q4
candidates. The Q4 list the outcome record starts from is those five plus these four.

### Stated limits

- Every setting is screened at one kernel reading (CENTRE) and one attention peak, as the RDR declares.
- The three Q-outcome measures G4(a), G5(a) and G5(b) are not scored in Phase 1: the modulation check needs the blank run.
- The stability verdicts are bounded by the reach stated under Phase 0 step 1; they say nothing of a mode slower than about
  475 time units to e-fold.
