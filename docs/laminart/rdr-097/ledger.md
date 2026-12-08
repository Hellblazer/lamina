# RDR-097 tries ledger

Opened 2026-12-08 at the switches bead (ART-paqy.1), before any run. Every run of RDR-097 is listed here with its
result, so the number of tries behind any result is visible. The pass rules, thresholds and start rule are in
`docs/rdr/RDR-097-laminart-circuit-defects-behind-the-shape-misses.md`; the measures are
`src/test/java/com/hellblazer/lamina/cortical/laminart/Rdr097Measures.java`, the runs `Rdr097Runner.java`, the scorer
`Rdr097Scorer.java`. RDR-096's records stay where they are, in `docs/laminart/rdr-096/`; Phase 0 step 0 reads them.

## Output layout

Decided before any run is queued. Everything under `docs/laminart/rdr-097/`:

    runs/<dir>/<STIM>.p<peak>.<start>.fp64-run.txt      one run's record (Rdr097Record)
    runs/<dir>/<STIM>.p<peak>.<start>.fp64-state.gz     its end state, exact doubles; the record is written last
    scores/<dir>.txt                                    the scorer's output for that directory
    phase1-reading.md                                   Phase 1, the reading
    ledger.md                                           this file

- `<dir>` is one directory per Phase 0 step, per Phase 2 setting and per Phase 3 pair, named below.
- STIM is the Rdr096Step0 calibration name (`FIG4`, `FIG4_ATT_OFF`, `FIG5`, `FIG5_ATT_OFF`, `FIG1_LOW_FLANKERS`, ...) or
  `BLANK`, the blank stimulus of the modulation check.
- `<peak>` is the attention peak the run used (`p0.02` for the printed peak, `p0.0` with attention off).
- `<start>` is `rest`, or `start1`, `start2`, `start3`, the probe starts regenerated from their seeds
  (`Rdr097Starts`). Start 0 is not used.

Phase 0, one directory per step (step 4 is two runs that differ only by the perturbation, so two directories; step 6 has one directory per setting and one for its three peak runs):

| Step | Directory | Runs |
| --- | --- | --- |
| 0, printed model from probe starts 1 to 3, attention on | `p0-step0-printed` | 6: Figs 4 and 5, starts 1 to 3 |
| 1, V21 = 0 | `p0-step1-v21-0` | 2: Figs 4 and 5, rest |
| 2, Fig 4 padded by 12 columns | `p0-step2-pad12` | 1: Fig 4, rest |
| 3, time course, readout every 10 time units to t = 10000 | `p0-step3-timecourse` | 1: Fig 4, rest |
| 4, symmetrised W, to t = 40000, unperturbed | `p0-step4-unperturbed` | 1: Fig 4, rest |
| 4, symmetrised W, to t = 40000, row 5 perturbed | `p0-step4-perturbed` | 1: Fig 4, rest |
| 5, V21 = 0 with the reflecting boundary, grid unpadded | `p0-step5-v21-0-reflect` | 1: Fig 4, rest |
| 6, V21 = 0, V1 T+ scale 1.25 alone | `p0-step6-v1tplus-1.25` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, V1 T+ scale 1.5 alone | `p0-step6-v1tplus-1.5` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, V1 T+ scale 2.0 alone | `p0-step6-v1tplus-2.0` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, H_V1 scale 0.9 alone | `p0-step6-hv1-0.9` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, H_V1 scale 0.8 alone | `p0-step6-hv1-0.8` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, H_V1 scale 0.7 alone | `p0-step6-hv1-0.7` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, H_V1 scale 0.6 alone | `p0-step6-hv1-0.6` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, H_V1 scale 0.5 alone | `p0-step6-hv1-0.5` | 2: Figs 4 and 5, rest |
| 6, V21 = 0, printed V1, attention peak 0.05, 0.1 and 0.2 (exempt from the modulation check) | `p0-step6-peak` | 3: Fig 4, rest |

Step 3's sampled readouts and per-cell rate trace go beside its record in the same directory. Steps 0 to 3 read
S1, S2, R1, R2 and the G measures from these records; step 0's other scores come from the RDR-096 records, which are
not copied.

Phase 2, one directory per setting, `p2-<setting>`. A setting that Phase 2 step 6 runs at a larger peak keeps those runs in
its own directory: the peak is in the file name, so `FIG4.p0.02.rest` and `FIG4.p0.1.rest` sit side by side. The
modulation check's runs (`BLANK.p<peak>.rest`) go in the directory of the circuit they check.

| Phase 2 step | Directories |
| --- | --- |
| 1, V2 T+ scale | `p2-tplus-0.7`, `p2-tplus-0.8`, `p2-tplus-0.9`, `p2-tplus-1.0` |
| 2, H_V2 scale | `p2-hv2-0.9`, `p2-hv2-0.8`, `p2-hv2-0.7` |
| 3, reflecting boundary | `p2-reflect` |
| 4, V12^4 = 2 | `p2-v12y-2` |
| 5, symmetrised W (only if Phase 0 step 4 leaves it open) | `p2-symw` |
| 6, attention peak 0.05, 0.1, 0.2 | the directory of the circuit it runs on; `p2-printed` for the printed circuit |
| 7, V1 T+ scale 1.25; H_V1 scale 0.7, each alone (the two Phase 0 step 6 sent on) | `p2-v1tplus-1.25`, `p2-hv1-0.7` |

Step 7's two rows were added after Phase 0 step 6, before any Phase 2 run: the layout above predates the V1 levers.

Each setting runs Figs 4 and 5, attention on and attention off, from rest and starts 1 to 3.

Phase 3, one directory per admitted pair of circuit and peak, `p3-<circuit>-peak<peak>`, for example
`p3-tplus-0.8-peak0.02`. A pair runs all 11 calibration stimuli from rest and starts 1 to 3. A pair whose circuit is
already admitted at 0.02 re-runs only Figs 4 and 5; its directory holds those and nothing else.

## The switches (ART-paqy.1)

Every switch is off by default. `LaminartEquations.Options` carries the five that change the equations; the others are
on the stimulus and the readout. With every one off the copy is the printed model.

| Switch | Where it is set |
| --- | --- |
| H_V2 scale | `Options.hV2Scale`, default 1; scales every tap of V2's layer 2/3 H kernels, V1's are not touched |
| Reflecting boundary | `Options.reflect`; a tap outside the grid reads the mirrored cell, the edge cell not repeated. At the layer 2/3 H, layer 4 W and eqs 8-9 simple-cell convolutions, not at the retina (eqs 1-2) or the LGN (eq 7) |
| Symmetrised W | `Options.symmetrisedW`; each W kernel becomes the mean of itself and its three mirror images, equal to each of them exactly |
| V1 T+ scale (ART-paqy.24) | `Options.tPlusV1Scale`, default 1; one factor on the four entries of V1's T+ matrix. V2's T+ stays `Params.tPlusV2Scale` times the printed matrix, not times the scaled V1 one. Commit: 5e9c963 |
| H_V1 scale (ART-paqy.24) | `Options.hV1Scale`, default 1; one factor on every tap of V1's layer 2/3 H kernels, which also drive V1's interneurons (eq 21), as the H_V2 scale's do for V2; V2's are not touched. Commit: 5e9c963 |
| Padded Fig 4 grid | `LaminartStimuli.FIG4.build(..., colPad, options)` with `colPad` = 12 (`FIG4_COL_PAD`); the attention centre moves to column 5.5 + 12 |
| Blank stimulus | `LaminartStimuli.buildBlank(..., attPeak, colPad, options)`; zero input on the Fig 4 grid |
| Per-cell rate trace | `LaminartEquations.cellDxDt()`; per grid cell, the largest rate of change of the last step over every population of both areas; its largest value is `maxDxDt` |
| Row-5 perturbation | `LaminartReadout.perturbV2Row5(eq, pad)`; +1e-6 on V2's horizontal-plane z, row 5, cells 6 to 43, applied to the copy a `LaminartRun.runAtT` supplier builds |

The pad adds columns only. The grid's row edges remain: rows 0 and 11 still border the outside, so a padded Fig 4 run
removes the column-edge effect and not the row-edge one. Phase 0 step 2 reports this with its result.

The readout of a padded lattice is the same 51 cells: `LaminartReadout.fig45Pad(cols)` gives the pad and cell `n` is at
column `n - 1 + pad`.

`Options.toString()` names the V1 T+ scale and the H_V1 scale only when one is not 1, so with both at 1 it is the
three-switch text and the circuit fingerprint of the committed run records under `runs/` still matches.

Inertness. `LaminartRdr097InertnessTest` runs Figs 4 and 5, attention on and off, from rest under `Spec.RDR096` through the
new construction path with every switch off and compares them with `docs/laminart/rdr-096/step0/printed/CENTRE`: the
readout file and the run record equal as text (nine significant digits, every line), and the saved end state equal to a
relative 1e-9. The saved states were written on the lab host. On a laptop the copy as it was before the switches also
differs from them in the last bits of some values (`Math.exp` and `Math.pow` are not bit-exact across platforms), so the
state is not compared bit for bit against the file. What was compared bit for bit, on one laptop: the copy at the commit
before the switches (`fe88c6b`) and the copy with the switches off, the four runs, the hash of the full state at the
end equal for all four.

## Interpretations

Where the RDR text is silent, the code takes these readings. The outcome record reads them here.

- S1, S2, R1 and R2 are scored per figure, each with that figure's counting starts (Fig 4: starts 1 to 3; Fig 5: start 1), and a setting meets the measure only when it meets it on both figures. The RDR lists counting starts as "Fig 4 measures" and "Fig 5 measures"; a single-criterion reading would leave these measures with no counting-start entry.
- The modulation check reads layer 2/3 z at every cell of every orientation plane, in V1 and V2 ("at every cell", no plane named).
- R1 and R2 use z as it stands, not rectified; the V1 and V2 readouts use [z]+, as RDR-096's readout does.
- "Row 5" and "row 6" are 0-indexed grid rows 5 and 6, the two rows the line occupies.
- The H_V2 scale multiplies V2's layer 2/3 H kernel wherever it is used, so it scales both the excitatory bipole input and the interneuron drive, which share it.
- Phase 0 steps 1 and 2 run with attention on, as Figs 4 and 5 are printed.
- The reflecting boundary folds again for a reach past the opposite edge (period 2(n-1)). On the 12-row Fig 4 and 5 grids no tap reaches that far, so no run depends on it.
- The guard compares each of G1 to G3 with the printed model's result at the rest tier for every outcome that names a setting (O1, O1r, O2), and, for an outcome claimed at the robust tier, also at the robust tier (RDR-097 Technical Design, tightened after gate round 3); it reads UNKNOWN until both are decided.
- Probe starts 1 to 3 for any circuit are the printed model's regenerated states (RDR-096 pool, fixed seeds). A padded lattice cannot take them, so padded runs are from rest only.
- Inertness scope: the test covers Figs 4 and 5 with attention on and off. Figs 1 and 3 use the same convolution and kernel code, which is unchanged when the switches are off, and are not separately compared.

### Phase 0 interpretations (ART-paqy.3 to .7)

- Step 1: a V21 = 0 run that does not converge (or diverges, or fails the stiffness check) counts as not meeting S1, by the Failure Modes rule. It is reported as "not converged", not as a measured S1 at or above 0.02, and the verdict waits on a board ask to Sam before it is used.
- Step 0: each re-run of probe starts 1 to 3 must match its committed RDR-096 start record in outcome, restart count and V1 readout to within 1e-6 (the RDR gives no tolerance). Once on disk, the re-run record replaces the committed start record for every field, not only S2, R1 and R2.
- The scorer reads a converged run whose reading is NaN as UNKNOWN, not NO. This covers the imported start records, which carry no V2 or per-row readout until the re-runs are in. Non-converged runs score NO before this rule applies.
- Step 3: t_L uses the per-cell rate trace, the largest rate over every population of both areas at each grid position. It is read over rows 5 and 6 and over every row, cells 6 to 43. P4 is NOT_EVALUABLE if t_L or t_S never occurs in the window, or the series is not the declared one (10 to 10000, step 10). It is PENDING if the two row readings disagree; then a board ask goes to Sam.
- Step 4: a run counts as read at the fixed time only if it ended at t = 40000. P5 reads the control first: a control R2 at or above 0.02 leaves P5 undecided whatever the perturbed run shows.
- The guard baseline is scores/p0-step0-printed.txt, recomputed from the committed RDR-096 records and the six re-run records. No separate baseline record file is kept.
- The Phase 0 job was launched before its stacked review finished. Neither review found anything that changes what the runs compute.

## Phase 0 results (2026-12-08; runs made with the lamina 2d5ffd4 configuration on the lab host, scored and committed at 0c4f1aa)

Records under runs/p0-*, scores under scores/p0-*.txt. Every run converged (or, for step 4, was read at t = 40000) with 0 stiffness restarts, except Fig 5 start 1 in step 0, which did not converge by t = 40000, as its RDR-096 record shows.

- Step 0, baseline (6 runs). All six re-runs of probe starts 1 to 3 on Figs 4 and 5 repeat their committed records (same outcome, t and restart count; V1 readout within 5e-10). The printed model meets none of S1, S2, R1, R2, G4(a), G5(a), G5(b) at either tier. G1: rest yes, robust no. G2: yes at both. G3: rest yes, robust no. A (diagnosis) is -0.0005. Table: scores/p0-step0-printed.txt; it is the guard baseline.
- Step 1, V21 = 0 (2 runs). Fig 4: S1 0.0382, S2 0.3000 (printed 0.2062, 0.3095). Fig 5: S1 0.0128, S2 0.2633 (printed 0.1982, 0.2862). Fig 5: P0 holds. Fig 4: S1 >= 0.02, so V1 has its own spread. By the RDR's rule this takes Alternative 3: the RDR is revised for V1 levers and re-gated before Phase 2 (ART-paqy.20); no outcome is recorded, and the re-accept of the revised RDR is Sam's. For the revision: with V21 = 0, V1 also reads 0.123 at cell 45 and 0.102 at cell 46, outside the S1 window; and the step 2 pad ran with V21 = 1, so edge and V1-intrinsic spread are not yet separated.
- Step 2, Fig 4 padded by 12 columns (1 run). S1 0.1580, S2 0.2916. P3 does not hold on this test. The pad adds columns only; the row edges remain.
- Step 3, Fig 4 time course (1 run). t_L 3950 on both row readings, t_S 700. P4 does not hold.
- Step 4, symmetrised W (2 runs). Control R2 0.1191 (largest rate 6.7e-4 at t = 40000); perturbed R2 0.1045 (1.98e-4). The control splits the rows, so P5 is undecided. Open limit: no step separates rounding seeding an unstable state from an asymmetric operation of the copy's own. Because P5 is undecided, Phase 2 step 5 (symmetrised W) runs when Phase 2 resumes (RDR Phase 2 step 5 runs it when step 4 finds the state stable or leaves P5 undecided). Later evidence (2026-12-08, implementation audit, docs/laminart/audit/notes-kernels.md): with symmetrised W every state array of the copy stays row-symmetric to rounding (gap 1.4e-17 after one step), and the row gap then grows smoothly from the rounding floor with an e-fold time of about 230, so the control's split is rounding seeding an unstable symmetric state, not an asymmetric operation of the copy. The verdict stays undecided under the step 4 rule; the audit's evidence is reported with the outcome and carried to the successor RDR (ART-uqjn).
- Step 5, Fig 4 with V21 = 0 and the reflecting boundary, unpadded (1 run, 2026-12-08, lamina 771e412 on the lab host). Converged at t = 3110.6. S1 0.038245, equal to step 1's 0.038245 (change +0.000045 against 0.0382, within 0.001), as the edge argument expects. The tail is V1's own; step 6 runs.
- Step 6, V1 settings with V21 = 0 on Figs 4 and 5, attention on at peak 0.02, from rest, each lever alone, plus three Fig 4 peak runs (19 runs, 2026-12-08, lamina 771e412 on the lab host). All converged. S1 (Fig 4 / Fig 5): V1 T+ scale 1.25 0.0138 / 0.0087, 1.5 0.0012 / 0.0057, 2.0 0.0006 / 0.0018, all stop the spread; H_V1 scale 0.9 0.0346 / 0.0116 and 0.8 0.0311 / 0.0105 do not (Fig 4 not below 0.02); 0.7 0.0164 / 0.0093, 0.6 0.0142 / 0.0082, 0.5 0.0121 / 0.0069 stop it. The first passing setting of each lever goes to Phase 2 step 7: V1 T+ scale 1.25 and H_V1 scale 0.7. H_V1 is not uninformative. Cells 44 to 46 on Fig 4 fall from 0.142, 0.123, 0.102 (printed V1) to 0.079, 0.065, 0.050 at T+ 1.25 and 0.093, 0.077, 0.060 at H_V1 0.7, still above the paper's 0.026, -0.002, -0.039; the line-end level falls to 0.275 and 0.307. The peak runs (0.05, 0.1, 0.2) give S1 0.038248, 0.038249, 0.038255 and line-end levels 0.3236, 0.3236, 0.3235, against step 1's 0.038245 and 0.3236: attention strength does not move V1's tail. They decide nothing. The static estimate made before the run (RDR Decision Rationale) gave S1 0.031, 0.024 and 0.011 for V1 T+ 1.25, 1.5 and 2.0, so only 2.0 was expected to pass; measured: 0.0138, 0.0012, 0.0006. For H_V1 0.9, 0.8 and 0.7 it gave 0.035, 0.032 and 0.028, with a pass only near 0.45 (0.5 gave 0.021); measured: 0.0346, 0.0311, 0.0164. The estimate was close for H_V1 at 0.9 and 0.8, and too high from H_V1 0.7 and for every T+ scale. Scores: `scores/p0-step6-*.txt`.

Phase 0 protocol findings for O3: none. P3 does not hold, P4 does not hold, and P5 is undecided, which is not a finding.

## Phase 1: reading

The reading is in [phase1-reading.md](phase1-reading.md) (ART-paqy.9): the 2000 against 2001 parameter comparison, the G&W T+ result, the boundary, V2 T+ and H_V2 text, the per-setting support table that Phase 3 reads, and the P7 paragraph that O4 reads. Reviewed by substantive-critic in two rounds (T2 ART critique-...-ART-paqy.9-2026-12-08-r1 and confirm-...-r2); the round 2 findings were fixed at the cell level as the critic specified.

## Phase 2 results

Each setting's runs (stimulus, start, outcome, t, stiffness restarts) and its measures at both tiers, with every start's value, are in `scores/<setting>.txt`; the records are in `runs/<setting>/`. Values below are from rest, attention on at peak 0.02, Fig 4 / Fig 5.

- Step 1, V2 T+ scale 0.7, 0.8, 0.9, 1.0 (64 runs, 2026-12-08, lamina 503a2c9 on the lab host). All 64 converged, no stiffness restarts. No setting meets S1, S2, R1 or R2 at the rest tier on both figures, so none is an input of step 6 or step 8, and none meets any measure at the robust tier.
  - T+ 0.7: S1 0.206 / 0.202, S2 0.299 / 0.282, R1 0.164 / 0.110, R2 0.271 / 0.152; G4(a) -0.018, G5(a) -0.068, G5(b) -0.030; A -0.001. At 0.7 the circuit still runs away from rest on both figures.
  - T+ 0.8: S1 0.0235 / 0.0125, S2 0.070 / 0.046, R1 0.091 / 0.099, R2 0.098 / 0.171; G4(a) -0.024, G5(a) 0.073 (met at the rest tier), G5(b) 0.014; A -0.025.
  - T+ 0.9: S1 0.0238 / 0.0125, S2 0.064 / 0.042, R1 0.103 / 0.114, R2 0.118 / 0.173; G4(a) -0.005, G5(a) 0.084 (met at the rest tier), G5(b) 0.007; A -0.003.
  - T+ 1.0: S1 0.0242 / 0.0126, S2 0.057 / 0.037, R1 0.121 / 0.119, R2 0.193 / 0.192; G4(a) -0.003, G5(a) 0.088 (met at the rest tier), G5(b) 0.002; A -0.003. Fig 4 S1 0.0242 and Fig 5 S1 0.0126 reproduce the RDR-096 record (0.024, 0.013), the configuration check for this step.
  - Raising V2's T+ from 0.8 to 1.0 stops V2's runaway from rest but leaves Fig 4 S1 at 0.024, which the decode (RDR Research Findings) attributes to V1's own tail (0.038 with V21 = 0, Phase 0 steps 1 and 5) and V2's spread S2 at 0.04 to 0.07; R1 and R2 stay near 0.1 to 0.2 on every setting, so T+ does not touch the row asymmetry. From probe starts every setting stays in the spread state (S1 near 0.2 on Fig 4).
- Step 2, H_V2 scale 0.9, 0.8, 0.7 (48 runs, 2026-12-08, lamina c12ecde on the lab host). All 48 converged, no stiffness restarts. No setting meets S1, S2, R1 or R2 at the rest tier on both figures, so none is an input of step 6 or step 8, and none meets any measure at the robust tier.
  - H_V2 0.9: S1 0.203 / 0.201, S2 0.295 / 0.288, R1 0.180 / 0.111, R2 0.273 / 0.153; G4(a) -0.013, G5(a) -0.070, G5(b) -0.029; A -0.006. The circuit still runs away from rest on both figures.
  - H_V2 0.8: S1 0.0236 / 0.0121, S2 0.070 / 0.046, R1 0.135 / 0.055, R2 0.101 / 0.086; G4(a) -0.052, G5(a) 0.058, G5(b) -0.026; A -0.052.
  - H_V2 0.7: S1 0.0231 / 0.0127, S2 0.063 / 0.042, R1 0.038 / 0.102, R2 0.083 / 0.190; G4(a) -0.004, G5(a) 0.079 (met at the rest tier), G5(b) 0.011; A -0.004.
  - As in step 1, the lever stops V2's runaway from rest from 0.8 on but leaves Fig 4 S1 at V1's own tail (0.023) and S2 at 0.04 to 0.07; R1 and R2 move by setting and figure but stay above 0.02. From probe starts every setting stays in the spread state.
- Steps 3, 4 and 5 (48 runs, 2026-12-08, lamina 2dd0e94 on the lab host, one job). No setting meets S1, S2, R1 or R2 at the rest tier on both figures, so none is an input of step 6 or step 8, and none meets any measure at the robust tier.
  - Step 3, reflecting boundary: 15 of 16 converged, no stiffness restarts; Fig 5 attention on from rest did not converge by t = 40000, so it meets no Fig 5 measure at the rest tier. Fig 4 from rest: S1 0.159, S2 0.287, R1 0.198, R2 0.416; G4(a) -0.012; A -0.020. Fig 5 from start 1: S1 0.163, S2 0.278. The circuit runs away from rest; the reflecting boundary does not stop it (P3 already did not hold in Phase 0).
  - Step 4, V12^4 = 2: 16 of 16 converged, no stiffness restarts. S1 0.202 / 0.198, S2 0.285 / 0.273, R1 0.177 / 0.113, R2 0.401 / 0.265; G4(a) -0.021, G5(a) -0.073, G5(b) -0.019; A -0.009. Weakening V1's drive into V2's eq 23 does not stop the runaway.
  - Step 5, symmetrised W: 16 of 16 converged, no stiffness restarts. S1 0.252 / 0.264, S2 0.401 / 0.409, R1 0.000 / 0.065, R2 0.000 / 0.125; G4(a) -0.030, G5(a) -0.116, G5(b) -0.027; A -0.007. On Fig 4 the converged readout has R1 = R2 = 0.000 and so meets R1 and R2 at the rest tier there; Fig 5 keeps R1 0.065 and R2 0.125, and the spread is larger than printed. Correction (2026-12-08, implementation audit, docs/laminart/audit/notes-kernels.md): the Fig 4 run did not reach a symmetric steady state. It stopped under the 1e-7 rate rule at t = 3347 on a slow unstable symmetric state, with a row gap of 1.7e-9 that grows with an e-fold time of about 230; p0-step4-unperturbed, the same circuit from the same start, has R2 0.119 at t = 40000. So symmetrised W does not remove Fig 4's row split, and the W kernels are not its cause: the symmetric state is unstable and rounding seeds the split. The digitised W's one-bin asymmetry sets only the size and sign of the forced gap (0.0066 in V1 with V21 = 0).
  - Steps 1 to 5 together: no setting meets S2 at the rest tier, so Phase 2 step 8 does not run (RDR Phase 2 step 8). No setting of steps 1 to 5 meets S1, S2, R1 and R2 at the rest tier; step 6's second circuit can only come from step 7.
- Step 7, the V1 settings Phase 0 step 6 sent on, each alone in the coupled circuit (V21 = 1, V2 as printed) (32 runs, 2026-12-08, lamina da463ac on the lab host). All 32 converged, no stiffness restarts. Neither meets S1, S2, R1 or R2 at the rest tier, so neither is an input of step 6.
  - V1 T+ 1.25: S1 0.183 / 0.178, S2 0.307 / 0.284, R1 0.160 / 0.100, R2 0.415 / 0.248; G4(a) -0.005, G5(a) -0.077, G5(b) -0.017; A 0.009.
  - H_V1 0.7: S1 0.193 / 0.194, S2 0.291 / 0.286, R1 0.190 / 0.106, R2 0.422 / 0.239; G4(a) -0.028, G5(a) -0.091, G5(b) 0.000; A -0.014.
  - With V2 as printed and its feedback on, the circuit runs away from rest on both figures whatever V1 does: the V1 levers that stop V1's own tail with V21 = 0 do not stop the runaway that V2 drives.
  - Steps 1 to 5 and 7 together: no setting meets S1, S2, R1 and R2 at the rest tier, so Phase 2 step 6 runs on the printed circuit only (RDR Phase 2 step 6), and step 8 does not run.
- Step 6a, attention peaks 0.05, 0.1 and 0.2 on the printed circuit (3 modulation runs, 2026-12-08, lamina 4ae3ab1 on the lab host). Every peak fails the modulation check, so none of its 24 figure runs is made and step 6a supports no outcome (RDR Technical Design). Each blank run converged with no restarts; the largest layer 2/3 z in V1 / V2 is 0.309 / 0.449 at peak 0.05, 0.354 / 0.482 at 0.1 and 0.305 / 0.424 at 0.2, against the 0.2 limit. Scores: `scores/p2-printed.txt`.
  - The excess sits at the attention centre: in the peak 0.05 record the V1 readout is 0.27 to 0.28 at cells 5 to 8 and falls below 0.01 by cell 15, and V2's is 0.42 to 0.43 there. A blank grid with no attention stays at the zero state, so the excess is attention's. It barely changes as the peak quadruples, which reads as attention entering layer 2/3 directly (a23excit = 3) and switching on a local self-sustained patch whatever its strength: inferred from the records, not tested. A blank run at the printed peak 0.02 is the control that would show whether the printed peak already does this.
  - Step 6 is done: no setting, printed or from steps 1 to 5 and 7, reaches Phase 3 with an attention peak that passes the modulation check.

## Phase 2 summary and Phase 3 admission (ART-paqy.17)

Phase 3 admits no circuit at any peak, so Phase 3 makes no runs. With no admitted setting and P3, P4 and P5 not found in Phase 0, the first outcome that applies is O4 (RDR Phase 3); it is recorded under ART-paqy.19.

- At peak 0.02 (RDR Phase 3): none of the twelve Phase 2 settings meets S1, S2, R1 and R2 at the rest tier. These are the ten settings of steps 1 to 5 (V2 T+ 0.7, 0.8, 0.9, 1.0; H_V2 0.7, 0.8, 0.9; reflecting boundary; symmetrised W; V12Y 2) and the two V1 settings of step 7 (V1 T+ 1.25, H_V1 0.7). Step 8 had no pairs, since no setting of steps 1 to 5 meets S2 at the rest tier. Phase 0 step 6's runs admit nothing.
- At peaks 0.05, 0.1 and 0.2: step 6 ran only the printed circuit, the one circuit it could run, and that circuit failed the modulation check at every peak. No circuit is admitted at a larger peak.

Runs: 195 against the RDR's "up to 278". That is 160 in steps 1 to 5, 32 in step 7, none in step 8, and 3 modulation-check runs in step 6. Step 6 made none of its up to 48 peak runs.

Every record shows 0 stiffness halvings. 194 runs converged and one did not: the reflecting boundary's Fig 5 with attention on, from rest, by t = 40000. Seven runs went past the 10,000 cap and were rerun to t = 40000: two in p2-reflect, three in p2-symw, one in p2-tplus-0.9 and one in p2-v1tplus-1.25.

Per-setting measures at both tiers, A, and the Fig 4 / Fig 5 values side by side are under Phase 2 results and in `scores/p2-*.txt`.

How the admitted circuits would split into V2 settings, V1 settings and pairs does not apply, because none was admitted. The V1 levers therefore have no record on Figs 1 and 3, and no outcome reads the guard.

## Outcome: O4, not found (ART-paqy.19)

The RDR's outcomes are ordered, and O4 is the first that applies. O1, O1r and O2 each need an admitted setting, and Phase 3 admitted none (Phase 2 summary above). O3 needs a Phase 0 protocol finding. P3 and P4 do not hold, and P5 is undecided, so there is none.

- By gap:
  - Gap 1 (spread past the line's end): V2's T+ from 0.8 and H_V2 from 0.8 stop V2's runaway from rest, but S2 stays 0.04 to 0.07 and Fig 4 S1 stays at V1's own tail (0.023 to 0.024). The V1 levers that stop V1's own tail with V21 = 0 (step 6) do not stop the coupled circuit's runaway (step 7). From the probe starts every setting stays spread. Not closed.
  - Gap 2 (attention does not shape the profile): not tested at larger peaks on any circuit whose runaway had stopped. Step 6 could run only the printed circuit, which failed the modulation check at every peak. At peak 0.02, on the settings that stop the runaway from rest, G4(a) is -0.052 to -0.003, never positive. G5(a) is met at the rest tier on V2 T+ 0.8, 0.9 and 1.0 and on H_V2 0.7 (0.073 to 0.088), and missed on H_V2 0.8 (0.058). Not closed; a blank run at the printed peak 0.02 is the missing control for the modulation check (at peak 0 the blank grid is the zero state).
  - Gap 3 (the symmetric line gives an asymmetric field): the audit traced the split to rounding seeding an unstable symmetric state, with the digitised W's one-bin asymmetry setting its size and sign. No lever removed it on both figures: symmetrised W gave R1 = R2 = 0 on Fig 4 only in a run that stopped on a saddle, and that circuit splits by t = 40000. Not closed.
- Setting, tier and attention peak: none, because no circuit was admitted at any peak. No setting met S1 to R2, so none can have done so while breaking the guard. The guard (G1 to G3) is read only in Phase 3, so no Phase 2 setting has it. Every other measure for every setting is under Phase 0 results and Phase 2 results, with scores in `scores/p0-*.txt` and `scores/p2-*.txt`.
- Phase 0 protocol findings: none. P3 does not hold: Fig 4 padded by 12 columns still has S1 0.158; the pad leaves the row edges, but the reflecting boundary of Phase 2 step 3, which removes every edge, also leaves the circuit running away. P4 does not hold: t_L is 3950 and t_S is 700. P5 is undecided, because the step 4 control split the rows (R2 0.119).
  - The implementation audit (`docs/laminart/audit/`, T2 `dyad_rdr/097-implementation-audit`) traced that split to rounding seeding an unstable row-symmetric state, not to an asymmetric operation in the copy. Under symmetrised W, every state array stays row-symmetric to 1.4e-17, and the gap then grows from the rounding floor, with an e-fold time of about 230 from t = 1750 (faster earlier). The digitised W's one-bin asymmetry sets the size and sign of the gap when W is not symmetrised. That evidence came after the step 4 rule was applied. Keeping P5 undecided by the rule as written, rather than taking O3 on this evidence, was decided on ART-paqy.19 and is the judgement that selects O4 over O3; the evidence goes to ART-uqjn.
- Fig 1c, printed model: the high-contrast flanker values at cells 13 to 22 are 0.000 to 0.085, against the paper's 0.146 to 0.261. G2 holds at both tiers: +0.2061 from rest, and 0.138 to 0.204 from the probe starts. Fig 1c is not targeted, and no Phase 3 run changed it. The V1 levers have no record on Figs 1 and 3, so whether they lower Fig 1c's level is not known.
- Phase 0 step 5: S1 0.038245 with V21 = 0 and the reflecting boundary, against 0.0382, a change of +0.000045, below 0.001. The boundary is not the source of V1's tail.
- Phase 0 step 6: with V21 = 0, V1 T+ 1.25, 1.5 and 2.0 stop V1's own spread, and so do H_V1 0.7, 0.6 and 0.5; H_V1 0.9 and 0.8 do not. V1 T+ 1.25 and H_V1 0.7 went to Phase 2 step 7.
  - The H_V1 result is therefore informative. The static estimate made before the run (RDR Decision Rationale) gave S1 0.031, 0.024 and 0.011 for V1 T+ 1.25, 1.5 and 2.0, so only 2.0 was expected to pass; measured: 0.0138, 0.0012, 0.0006. For H_V1 0.9, 0.8 and 0.7 it gave 0.035, 0.032 and 0.028, with a pass only near 0.45 (0.5 gave 0.021); measured: 0.0346, 0.0311, 0.0164. The estimate was close for H_V1 at 0.9 and 0.8, and too high from H_V1 0.7 and for every T+ scale.
  - In the coupled circuit neither V1 setting met S1 to R2: V2's runaway from rest dominates whatever V1 does. Step 8 did not run.
  - Larger attention peaks did not lower S1 (0.038248 to 0.038255) or the line-end level (0.3236), so V1's tail does not follow attention strength.
- Settings outside the printed values: the two V1 settings sit outside V1's printed T+ and H_V1. Of the V2 T+ settings, only 1.0 is printed (by one of two conflicting sentences), and 0.7 to 0.9 are not. H_V2's magnitude is not in the extracted text; its colour bar (0 to 0.6503) carries one. V12^4 = 2 is printed in G&R 2000 only, and the reflecting boundary and symmetrised W are not stated in either paper (Phase 1 reading, per-setting support). Neither kind was admitted, so neither says the simulated V1 or V2 differed from the printed one.
- P7: the Phase 1 reading finds that the 2000 and 2001 papers print four different values: V21, V12^4, λ and δz. The 2001 text names none of them as a change. A port of the 2000 values is therefore a test of whether those four values are the operative ones, not a claim that the 2000 circuit is a better model. Of the four, only V12^4 = 2 was run, alone (Phase 2 step 4), and it did not stop the runaway. V21 = 1.5, λ = 2.5 and δz = 0.125 were not run, alone or together; δz is a rate and leaves a unique fixed point unchanged, but with several stable end states it can change which one a run from rest reaches, and that was not checked. Not choosing a port of the 2000 values as the next RDR is a judgement, not a test result. The successor RDR (ART-uqjn) takes the combined levers instead (V2 T+ 0.8, V1 T+ 1.25 and symmetrised W together), with Fig 5 row symmetry, the probe-start spread attractor and the audit's leads.
- Audit leads carried to ART-uqjn:
  - The paper's W- colour bar (0 to 4) contradicts its text ("a little stronger"). In one Fig 4 run (V21 = 1 and V21 = 0; Fig 5 not run), W- × 0.2 brings S1, S2 and R2 to about 0, a regime change rather than a fit: V2 still spreads past the attended line start to the grid edge, G4(a) is not met, the setting is outside both papers' bars, and those runs were stopped by the same 1e-7 rate rule.
  - With horizontal-only input, eqs 20 and 21 cannot put horizontal z below 0 at the printed ψ and T+; the copy's negative z occurs only on the vertical plane (to -0.034). The paper's Fig 4c has negative values; whether end-cut vertical interneurons produce them is the audit's proposed test.
  - The 1e-7 rate rule can stop a run on a slow saddle.
- Limits:
  - The convergence rule (largest rate at or below 1e-7, cap 10,000, rerun to 40,000) can stop a run on a slow saddle; p2-symw's Fig 4 run from rest is the known instance, and `scores/p2-symw.txt` still prints its Fig 4 rest-tier R1 and R2 as met (withdrawn here and in Phase 2 results). Of the other 194 runs, only the seven that passed the cap ran longer; none of the rest, including the runs nearest a bar (Fig 4 S1 0.023 to 0.024 at V2 T+ 0.8 to 1.0 and H_V2 0.7 and 0.8), was rechecked at a tighter rate or a longer time.
  - Eq 21's readings and V2's T- were not screened. On Fig 5, the vertical-plane interneurons reach about 0.32 at the dash ends.
  - The V21 = 0 filter cannot find a V1 setting that meets S1 only with V2's feedback on.
  - Step 8 did not run, so other pairs are untested.
  - Fig 4 binds the V1 measures more than Fig 5 does.
  - Step 6a's modulation failure is attention's own local patch; no blank run at the printed peak 0.02 was declared, so whether 0.02 already exceeds the limit is unknown.
- Nothing is adopted into the kit.
