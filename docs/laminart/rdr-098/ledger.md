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
(the rest of the screen, Stage R and the diagnostic). Run on lab-remote; logs [`logs/rdr098-p1-repro.log`](logs/rdr098-p1-repro.log)
(W- x0.2, chas lab-m) and [`logs/rdr098-p1-screen.log`](logs/rdr098-p1-screen.log) (hellmini lab-mac-m), now committed in `logs/` (2026-12-12). Outputs: `phase1/runs/<setting>/`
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

Gated out, nothing made ([`logs/rdr098-p1-screen.log`](logs/rdr098-p1-screen.log)): step 3 runs the symmetrised form only for a scale that meets S1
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

## Phase 2 and outcome (ART-3kvd.3.2 to 3.5)

Code: `Rdr098Phase2` (configuration, records, `closeFromDisk`), `Rdr098Scorer`, and `Rdr098Outcome` with `Rdr098OutcomeTest`, which reads the
committed records, passes RDR-097's five V2 settings as extra Q4 candidates, and writes `phase2/scores/p1-wminus-0.2.txt` and `outcome.txt`.
Records: `phase2/runs/p1-wminus-0.2/` (the 28 Fig 1 and Fig 3 runs, the blank run at 0.02, the 29 stability checks of 3000 units, the two
checks of 10000 units); the 16 Fig 4 and Fig 5 runs stay in `phase1/runs/p1-wminus-0.2/`. Every run uses the CENTRE kernel reading and the printed
attention peak 0.02.

### Outcome

Q4, spread closed. The label is decided. The admitted setting, W- x0.2 (support class text reading), meets S1, S2, R1 and R2 at the rest tier with
stable end states, and breaks the guard at the rest tier, on G1. No setting reaches Q1, Q1r, Q2 or Q3. Ten settings meet S1 and S2 at the rest tier
on both figures with stable end states: the admitted one, four Phase 1 candidates (W- x0.15, (a), (b), (d)) and RDR-097's five
V2 settings. `outcome.txt` names each with the reasons the scorer gives.

Correction after the cycle critique (T2 `ART/critique-c7ff883-none-2026-12-09-r1`, 2026-12-09). The label Q4 is the scorer's, and it
stands as a computation, but no setting reproduces the papers. The S1/S2 bar adopted after acceptance takes the captions' requirement
that activity past the line's end stays below the output threshold. It does not take the same captions' requirements that the line's
cells fire above threshold and that above-threshold activity forms between Fig 5's segments (R&G 2001, T3 chunk 569150f5). W- x0.2
fails both: its Fig 4 line cells 14 to 42 read 0.178 to 0.195, and its Fig 5 gap cells 9 to 13 read 0.098 to 0.101 where the paper
reads 0.29 to 0.41 (`outcome.txt`, the Fig 4 and Fig 5 tables). Under RDR-097's bar no setting is admitted and the outcome is Q5. The
result is read as not found, and nothing is built on W- x0.2.

How each rule reads, for the one admitted setting (`phase2/scores/p1-wminus-0.2.txt`, confirmed layer):

| Rule | Needs | W- x0.2 | Result |
|---|---|---|---|
| Q1 | S1, S2, R1, R2, G4(a), G5(a), G5(b) at the robust tier, guard | S1 at Fig 4 starts 1 to 3: 0.3738, 0.3728, 0.3738 (bar 0.2); R1 0.184 to 0.242, R2 0.296 to 0.377 (bar 0.02); Fig 5 start 3 did not converge by t 40000 | no |
| Q1r | the seven at the rest tier, guard | G4(a) -0.0015 (bar 0.057), G5(a) 0.0646 (0.072), G5(b) 0.0147 (0.077); the blank run meets the modulation check, so these are read and they miss | no |
| Q2 | as Q1 or Q1r, support class outside | the setting is text reading; no setting outside the papers meets the seven | no |
| Q3 | S1, S2, R1, R2 at a named tier, guard, not all three attention measures | S1, S2, R1, R2 met at rest; G1 -0.0318 against the printed model's +0.0757, so the rest-tier guard is broken | no |
| Q4 | a setting with S1 and S2 at the rest tier on both figures, stable end states, no Q1 to Q3 | all ten settings read | yes |

The RDR's Q4 text names the case of an admitted setting that breaks the guard. The label turns on G1 alone: with G1 met, the same records would read Q3.

Measures of W- x0.2, rest end states (peak z at cells 47 to 51 for S1 and S2, bar 0.2; R1 and R2 bar 0.02):

| Measure | FIG4 rest | FIG5 rest | Robust tier |
|---|---|---|---|
| S1 (V1) | 0.000000 | 0.032378 | not met: Fig 4 starts 0.373827, 0.372811, 0.373752; Fig 5 start 1 0.372069, start 2 0.372073, start 3 not converged |
| S2 (V2) | 0.000000 | 0.093895 | not met: Fig 4 starts 0.496261, 0.493058, 0.496166; Fig 5 start 1 0.493210, start 2 0.493217 |
| R1 | 0.002515 | 0.007734 | not met: Fig 4 starts 0.184447, 0.241874, 0.195854 |
| R2 | 0.000071 | 0.015676 | not met: Fig 4 starts 0.376933, 0.296064, 0.374068 |

Guard, rest tier and starts (margin above 0 is met; printed model from RDR-097 `scores/p0-step0-printed.txt`):

| Criterion | Printed rest / robust | W- x0.2 rest | W- x0.2 starts 1, 2, 3 | W- x0.2 tiers |
|---|---|---|---|---|
| G1, Fig 1b | +0.0757 yes / no | -0.031793 | +0.158292, -0.095170, -0.105683 | no / no |
| G2, Fig 1c | +0.2061 yes / yes | +0.025677 | +0.039548, +0.042456, +0.005208 | yes / yes |
| G3, Fig 3e | +0.0037 yes / no | +0.020367 | -0.035365, -0.045031, +0.022345 | yes / no |

G1 reads the target cells 17 and 18 of Fig 1b. With flankers the readout is 0.331078 and 0.329855, without 0.362488 and 0.361648, so flankers
lower the target by 0.0314 and 0.0318. The printed model's with-flanker values are 0.224162 and 0.305689 against 0.148463 and 0.181330 without. The RDR's Gap 4
raised the possibility that the subthreshold line costs the guard on Figs 1 and 3; the cost shows on G1, and G2 and G3 hold at rest.

Runs and stability. 45 runs (44 calibration runs and the blank), 44 converged and 1 did not (Fig 5 start 3, as in Phase 1). All 44 3000-unit checks
read STABLE; the slowest convergence is t 6118.9 (Fig 3b start 2). The two 10000-unit checks read STABLE: Fig 4 rest d1 1.0e-6 to 3.6e-14, d2 1.0e-6 to 4.3e-14, r
9.97e-8 to 5.5e-16; Fig 5 rest d1 1.0e-6 to 1.6e-15, d2 1.0e-6 to 2.1e-15, r 9.99e-8 to 3.1e-16 (`phase2/runs/p1-wminus-0.2/FIG4.p0.02.rest.fp64-check-10000.txt`,
`FIG5...`). The reach of the 3000-unit check is 475 time units to e-fold, measured (Phase 0 step 1). The bar is growth of 10 times in the check's length, so for
10000 units the reach scales to about 1583 (475 x 10000 / 3000; arithmetic, not measured). A slower unstable mode reads stable or undecided.

Modulation check at 0.02. The blank run converged at t 681.0 with largest z 0.128347 in V1 and 0.093811 in V2 (bar 0.2); RDR-097's condition is met and the blank end state
reads STABLE, so the check counts and G4(a), G5(a), G5(b) are read, not withheld.

The 10000-unit rule. `Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS` is true (ask rdr098-q4-10000, answered 2026-12-09, option 1, recorded on bead ART-uqjn). The reading was not
needed. Both long checks are STABLE, no measure of any tier differs between the stable and the confirmed layer, and the outcome is Q4 under either reading
(`Rdr098OutcomeTest.theTenThousandUnitReadingWasNotNeeded`).

N, V1 layer 2/3 z at cells 44 to 46, signed, mean of rows 5 and 6, rest end states. Fig 4: horizontal plane 0.000000 at all three cells, vertical plane 0.033991, 0.000000, 0.000000.
Fig 5: horizontal plane 0.066724, 0.056919, 0.046682, vertical plane -0.009308, -0.007759, -0.006213. The printed model's are 0.115, 0.211, 0.256 (Fig 4) and 0.101,
0.106, 0.161 (Fig 5) in the horizontal plane (Phase 0 step 2 above). No cell of the horizontal plane is below 0 for this setting.

Fig 1c, high contrast, V1 readout with flankers at cells 13 to 22: 0.070934 to 0.270770 (cells 17 and 18: 0.270770, 0.267814), against the paper's 0.146023 to 0.260512 and
the printed model's 0.000000 to 0.085360. Without flankers at cells 16 to 19 the setting reads 0.291250 to 0.296616 (paper 0.268276 to 0.280967). Fig 1c is not targeted; its level is
nearer the paper at cells 17 and 18 and under it at the shoulders (cells 13 to 16, 19 to 22: 0.070934 to 0.121342 against 0.146023 to 0.236172).

### The Q4 settings

Every setting below meets S1 and S2 at the rest tier on both figures with stable end states, and none reaches Q1 to Q3. Peaks are V1 for S1, V2 for S2, FIG4 then FIG5.

| Setting | Support | S1 rest | S2 rest | R1 rest | R2 rest | Why not Q1 to Q3 |
|---|---|---|---|---|---|---|
| W- x0.2 (admitted) | text | 0.000, 0.032 | 0.000, 0.094 | 0.0025, 0.0077 | 0.0001, 0.0157 | G4(a), G5(a), G5(b) missed; guard broken on G1; robust tier not met |
| W- x0.15 | outside | 0.000, 0.020 | 0.000, 0.061 | 0.0002, 0.1403 | 0.0001, 0.2790 | R1, R2 missed on Fig 5; robust tier not met; not run in Phase 2 |
| (a) V2 T+ 1.0, V1 T+ 1.25 | outside | 0.030, 0.032 | 0.077, 0.076 | 0.1746, 0.1098 | 0.2120, 0.1911 | R1, R2 missed on both figures; robust tier not met; not run in Phase 2 |
| (b) V2 T+ 1.0, H_V1 0.7 | outside | 0.046, 0.033 | 0.095, 0.077 | 0.1861, 0.1347 | 0.2159, 0.1933 | R1, R2 missed on both figures; robust tier not met; not run in Phase 2 |
| (d) (b) with symmetrised W | outside | 0.046, 0.034 | 0.095, 0.073 | 0.0000, 0.1346 | 0.0000, 0.1971 | R1, R2 missed on Fig 5; robust tier not met; not run in Phase 2 |
| V2 T+ 0.8 | outside | 0.060, 0.044 | 0.118, 0.092 | 0.0913, 0.0990 | 0.0982, 0.1709 | R1, R2 missed; robust tier not met; no Fig 1, Fig 3 or blank record |
| V2 T+ 0.9 | outside | 0.061, 0.045 | 0.106, 0.087 | 0.1029, 0.1139 | 0.1179, 0.1728 | as above |
| V2 T+ 1.0 | printed | 0.063, 0.045 | 0.095, 0.078 | 0.1209, 0.1193 | 0.1935, 0.1921 | as above |
| H_V2 0.7 | outside | 0.059, 0.045 | 0.106, 0.083 | 0.0382, 0.1017 | 0.0830, 0.1899 | as above |
| H_V2 0.8 | outside | 0.060, 0.043 | 0.115, 0.092 | 0.1345, 0.0553 | 0.1015, 0.0864 | as above |

The Phase 1 values are in `phase1/scores/`, the Phase 0 step 5 values and the step 2 verdicts for the five V2 settings in `phase0/rescore/summary.txt` and
`phase0/recheck/recheck.tsv` (all STABLE). Of the five, G5(a) is met at rest for four (RDR-097 records, 0.0726 to 0.0882; H_V2 0.8 0.0582) before any modulation check, which was not run for them.
Robust-tier S1 and S2 for the four Phase 1 candidates (Stage R, report only): V1 0.335 to 0.392 and V2 0.434 to 0.468 at every probe start, so none is met (`phase1/runs/<setting>/stage-r.txt`).

Phase 0 steps 2 to 4, for the record. Step 2: 19 of 19 rest end states STABLE. Step 3: the printed circuit's blank run at 0.02 meets the modulation check (V1 0.128979, V2 0.093821) and is STABLE. Step 4: with V21 = 0 and
H_V1 scale 0, attention 0.02 raises mid-line (cells 24 and 25) from 0.129279 to 0.332199 and leaves the line mean (cells 6 to 43) at 0.240765 against 0.239818. Layer-6-only diagnostic (Phase 1 step 4):
see the Phase 1 summary above.

### Record gaps found at the close critique

The close critique (T2 ART/critique-9c0f736-none-2026-12-09-r1) found five gaps in what the record states. None changes the label or any criterion or score. `Rdr098OutcomeGaps` generates the same sections in `outcome.txt` ("Record gaps found at the close critique"), with the full cell tables.

The bar RDR-097 used. The Q4 rests on the S1 and S2 bar this RDR adopted: the largest layer 2/3 z at cells 47 to 51 at or below 0.2. RDR-097's bar was the mean of the rectified two-row readout over those cells, met below 0.02. The values at rest (rdr097 layer of `phase1/scores/*.txt` for the five Phase 1 settings, `phase0/rescore/rescore.tsv` for RDR-097's five V2 settings; * misses 0.02):

| Setting | S1 FIG4 | S1 FIG5 | S2 FIG4 | S2 FIG5 |
|---|---|---|---|---|
| W- x0.15 | 0.0000 | 0.0051 | 0.0000 | 0.0328* |
| W- x0.2 | 0.0000 | 0.0091 | 0.0000 | 0.0477* |
| (a) | 0.0085 | 0.0091 | 0.0372* | 0.0364* |
| (b) | 0.0176 | 0.0093 | 0.0571* | 0.0371* |
| (d) | 0.0177 | 0.0097 | 0.0571* | 0.0372* |
| V2 T+ 0.8 | 0.0235* | 0.0125 | 0.0701* | 0.0464* |
| V2 T+ 0.9 | 0.0238* | 0.0125 | 0.0638* | 0.0417* |
| V2 T+ 1.0 | 0.0242* | 0.0126 | 0.0571* | 0.0370* |
| H_V2 0.7 | 0.0231* | 0.0127 | 0.0631* | 0.0415* |
| H_V2 0.8 | 0.0236* | 0.0121 | 0.0699* | 0.0462* |

Under RDR-097's 0.02 mean bar no setting would be admitted and the outcome would be Q5, as RDR-097's was (its O4, not found); the Q4 rests on the below-threshold bar RDR-098 adopted. All ten miss S2 under it (none of Phase 1's 12 settings meets S2 at the rest tier under it) and five miss S1.

The shape. No criterion scores the shape of Figs 4c and 5c. W- x0.2's V1 line readout from rest (`phase1/runs/p1-wminus-0.2/FIG4.p0.02.rest.fp64-run.txt` and FIG5), against the digitised paper (`src/test/resources/com/hellblazer/lamina/cortical/laminart/gates/fig4c.txt`, `fig5c.txt`), cells 1 to 51 in `outcome.txt`. Mean absolute deviation from the paper over cells 6 to 43 (37 cells with a paper sample on Fig 4, which has none at cell 18; 38 on Fig 5):

| | Fig 4 | Fig 5 |
|---|---|---|
| W- x0.2 | 0.0738 | 0.1214 |
| printed model | 0.0869 | 0.1434 |
| RDR-097 V21 = 0 run (`rdr-097/runs/p0-step1-v21-0`) | 0.0770 | 0.0872 |

On Fig 4 the line is flat: cells 14 to 42 read 0.1784 to 0.1952 (mean 0.1845), 37 of the 38 line cells read at or below 0.2, and cell 7 is the one peak, 0.3946. The paper's line cells run from 0.2701 at cell 7 down to 0.0684 at cell 43. The shape misses remain, on both figures.

The quiet-line hole. S1 and S2 read only the output past the line's end and R1 and R2 only the difference between the two rows, so a line held entirely under the 0.2 output threshold meets all four. W- x0.2's Fig 4 line sits at about 0.18, under the threshold except at cell 7. Only the guard stood against a Q3 here, and it did so on G1 alone (-0.0318 against the printed model's +0.0757).

The cliff. W- x0.2 and x0.25 are both the text's reading (RDR Critical Assumptions A2: a peak above 0.6 and up to about 1.0; a reading, not a printed value). At rest x0.2's Fig 4 S1 and S2 peaks are 0.000 and 0.000 and x0.25's are 0.3853 and 0.5061 (Fig 5: 0.0324 / 0.0939 and 0.3848 / 0.5046). Phase 1 screened x0.15, x0.2, x0.25 and x0.5; nothing between x0.2 and x0.25 was screened. The papers bound the scale to a band, not to 0.2, and the outcome is a statement about x0.2.

The reach and the probe starts. The 10000-unit reach, about 1583, is arithmetic from the measured 475 (475 x 10000 / 3000), not measured. From the probe starts (Fig 4 starts 1 to 3) every setting holds a state with output past the line's end: V1 peak z 0.3492 to 0.3927 and V2 0.4341 to 0.5051 over the ten settings. The 20 probe-start end states of the five Phase 1 settings (Fig 4 starts 1 to 3 and Fig 5 start 1 each) all read STABLE at 3000 units; RDR-097's five V2 settings have no check on their probe-start end states (step 2 rechecked rest end states only). The system is multistable, and S1 and S2 are met at the robust tier by none of the ten, so the closure Q4 names holds from rest only.

### Limits

- The outcome is a statement about the CENTRE reading, the printed peak 0.02 and the settings screened. W- x0.25 and x0.5 missed S1 and S2 at rest in Phase 1 and were not run in Phase 2.
- The stability verdicts hold to the reach stated above: 475 time units to e-fold at 3000 units (measured), about 1583 at 10000 (arithmetic from the 475, not measured).
- The five V2 settings have no Fig 1, Fig 3 or blank record, so their guard and modulation check are not read; they cannot reach Q3 because they miss R1 and R2 at rest.
- Fig 5 start 3 of the admitted setting did not converge by t 40000. No tier reads it (Fig 5's counting start is start 1), and it is recorded not stable.
- Nothing is adopted into the kit.
