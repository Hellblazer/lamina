# LAMINART audit: stimuli, readout, measures, run driver

Scope: `LaminartStimuli`, `LaminartReadout`, `LaminartRun`, `Rdr097Measures`, `Rdr097Runner`, `Rdr097Baseline`,
`Rdr097Starts`, `LaminartAttentionEffectTest`, `LaminartTwoStartTest`, `LaminartV2RunawayTest`, all under
`src/test/java/com/hellblazer/lamina/cortical/laminart/`. The question is whether RDR-097 could be tuning parameters
against a defect in these parts. The paper text was read from T3 (R&G 2001, "Context-Sensitive Binding...": the
inputs paragraph, eqs 14-15, 20-23, the Fig 4 and 5 captions). The audit tests are `LaminartAuditStimuliTest` (fast)
and `LaminartAuditStimuliSaddleTest` (slow, about 3 minutes locally). Their numbers go to `target/audit/`; the copies of the 2026-12-11 runs are in [`logs/`](logs/).

Symptoms, as the audit brief numbers them: (1) activity past the line's end, (2) the S1 window at cells 47-51,
(3) row asymmetry, (4) attention has almost no effect at the printed peak.

## Summary

The stimuli, the cell numbering, the readout and the attention input all match the paper, or differ only by a
labelled reading. Nothing in this scope produces symptoms 1, 2 or 4. One finding in the run driver changes a
recorded conclusion about symptom 3. The 1e-7 rate test stops runs on a symmetric state that is a saddle, so Phase 2
step 5's "R1 = R2 = 0.000 on Fig 4, the asymmetry comes from W" is an artefact of where the run stopped. P5 (the
symmetric state is unstable) holds. Two leads fall outside this scope and go to the equations audit. Under the reading
of eqs 20-21, a cell driven only by horizontal input cannot fall below 0 at equilibrium, but the paper's Fig 4c goes
below 0. And the horizontal loop keeps every line cell near or above Γ whatever the attention, which is why
attention has no lever.

## Findings, ranked by how plausibly they produce the symptoms

| # | Finding | Where | Verdict | Symptom | Rank |
|---|---|---|---|---|---|
| D1 | The 1e-7 rate test stops runs on a row-symmetric saddle. Phase 2 step 5's Fig 4 R1 = R2 = 0 is not a stable state | `LaminartRun.java:163`; `LaminartGateRuns.java:41` | mismatch (run driver) | 3 | 1 |
| X1 | Eqs 20-21 as read: s ≤ HF + a_inhib·att, so ψΣT+s ≤ 0.42·HF on the horizontal plane. One-sided H input always nets excitation, the tail past the end is guaranteed, and z < 0 cannot be reached. The paper's curves go below 0 | `LaminartEquations.java:461-469` (outside this scope) | lead for the equations audit | 1, 4 | 1 |
| X2 | The H loop holds the line: on Fig 4 with V21 = 0, HF is 0.49-0.63 on every line cell. Bottom-up alone gives z of 0.19-0.20 mid-line, and a_excit·att is at most 0.054 | decoded `p0-step1-v21-0` state | lead for the equations audit | 4 | 2 |
| A1 | Attention is built as printed (eqs 14-15, 20, 21, 22; a_excit 3, a_inhib 0.5; peak 0.02, sd 1.5; all orientations; V1 and V2) | `LaminartEquations.java:286-291, 462, 467, 556, 562` | match | 4 | 5 |
| A2 | "Peak 0.02" is read as the Gaussian's amplitude at (5.5, 5.5), so the grid maximum is 0.0179 (-10.5%) | `LaminartEquations.java:290` | interpretation | 4 | 6 |
| A3 | Attention's layer 6 off-surround zeroes layer 4 at cell 12 (λ[y]+ = 0, V21 = 0). The paper's dip next to the attended end is slight (0.242 at cell 10 against 0.270) | decoded state | interpretation of a circuit effect | 4 (shape near the attended end) | 4 |
| S1 | Figs 4 and 5 are exactly row-symmetric about row 5.5 (12 rows, the line on rows 5-6), and so is the attention field. The retina u+ is symmetric to 7e-18 (summation order) | `LaminartStimuli.java:59-79`, `stimuli/fig4b.txt`, `fig5b.txt` | match | 3 | 7 |
| S2 | Cell n is column n - 1 everywhere (stimulus, readout, measures, G regions). The paper's Fig 5c dash plateaus centre on 23.5, 31.5 and 39.5, the centres of dashes 22-25, 30-33 and 38-41, so there is no off-by-one | `LaminartReadout.java:54, 93-101`; `Rdr097Measures.java:42, 57-59` | match | 1, 2 | 8 |
| S3 | Only W breaks row symmetry beyond rounding: with W symmetrised the largest row-mirror difference over every state array is ≤ 4e-15 at step 3000; with the printed W it is 3.3e-6 at step 100 and 8.8e-3 at step 3000 | `LaminartAuditStimuliTest.onlyTheWKernelsBreakTheRowSymmetryBeyondRounding` | match (no asymmetric operation of the copy's own) | 3 | 3 |
| R1 | The readout is [z]+ of the horizontal plane, mean of rows 5-6. The paper plots a signed quantity (Fig 4c -0.002 and -0.039 at cells 45-46, below -0.07 past 46.2 and at cell 1). Harmless here: z ≥ 0 in every committed RDR-097 Fig 4/5 record | `LaminartReadout.java:93-101` | interpretation | 1, 2 | 9 |
| M1 | S1's window (47-51) holds no paper sample on Fig 4: the paper's curve leaves the axes at 46.2 below -0.0706. Fig 4 binds because its window lies inside H_V1's 7-cell reach of the line's end (43 to 50), and Fig 5's only partly (41 to 48) | `Rdr097Measures.java:42, 121-125` | interpretation, as the RDR records | 2 | 10 |
| D2 | Starts, pools and seeds are deterministic. The seed is `String.hashCode` × 1000003 + index, the pool is in `CALIBRATION` order, and the mix is built once outside the supplier, so a stiffness restart reuses it. The step 0 re-runs repeat the RDR-096 records within 5e-10 | `Rdr097Starts.java:163-168`; `Rdr096BistabilityProbe.java:124-155, 277-297`; `Rdr097Runner.java:157-167` | match | none | n/a |
| D3 | A record on disk is reused when its fingerprint matches. The fingerprint names params, options, column pad and lattice, but not the driver (converge or read at t), the Spec or the code version | `Rdr097Runner.java:143-153` | risk, no instance found | none | n/a |

## D1: the converged symmetric state of symmetrised W is a saddle

Two committed records hold the same circuit, symmetrised W on Fig 4 from rest with attention 0.02:

- `runs/p2-symw/FIG4.p0.02.rest`: CONVERGED at t = 3347.0, rows equal to 2e-11. The ledger reads it as R1 = R2 = 0.000,
  "met at the rest tier", and concludes "Fig 4's row asymmetry comes from the W kernels".
- `runs/p0-step4-unperturbed/FIG4.p0.02.rest`: read at t = 40000 (`runAtT`), R2 0.1191, largest rate 6.7e-4.

The two runs are one trajectory. The first stopped where the second went on. `LaminartAuditStimuliSaddleTest` loads
the p2-symw end state into the same circuit and continues it. It reads R2 (V2 z, rows 5-6, cells 6-43) every 250
time units:

| t after load | R2, unperturbed | largest rate | R2, ±1e-6 antisymmetric | largest rate |
|---|---|---|---|---|
| 0 | 1.69e-9 | | 2.0e-6 | |
| 500 | 1.54e-8 | 3.1e-8 | 3.4e-5 | 2.4e-7 |
| 1000 | 1.40e-7 | 9.4e-9 | 3.1e-4 | 2.2e-6 |
| 2000 | 1.15e-5 | 8.1e-8 | 2.6e-2 | 1.8e-4 |
| 3000 | 9.47e-4 | 6.7e-6 | 7.1e-2 | 4.1e-4 |
| 4000 | 7.18e-2 | 6.5e-4 | 1.2e-1 | 1.4e-3 |

R2 grows by a factor of 3.01 per 250 time units in both copies, a linear instability with growth rate 0.0044 per time
unit (e-folding about 227). It does not depend on where the asymmetry came from. For the first 2000 time units the
unperturbed copy's largest rate stays at or below 1e-7, so the convergence test is met the whole time the instability
grows. The test cannot tell this saddle from a stable state. An unstable mode of amplitude A passes when σA ≤ 1e-7,
here any A up to 2.3e-5, and rounding seeds it near 1e-16.

Consequences:

- P5 holds: the symmetric state is unstable, and the row split is symmetry breaking. W's grey-level asymmetry only
  seeds it and picks the row; S3 shows the printed W splits the rows to 3e-6 within 100 steps. The ledger's Phase 0
  step 4 "P5 undecided" and its Phase 2 step 5 reading both need revising. The ledger's open limit ("no step separates
  rounding seeding an unstable state from an asymmetric operation of the copy's own") is settled by S3. With W
  symmetrised, the copy's own operations keep the rows equal to ≤ 4e-15.
- No lever acting on W (symmetrising it) can meet R1 and R2 at a converged state that is stable. The R measures pass only
  where a run happens to stop on the saddle.
- Every CONVERGED outcome in RDR-096 and RDR-097, including the bistability probe's count of 3 to 5 "stable states" per
  stimulus, is a state where the rates are small, not a state known to be stable.

Cheap discriminating test for any record: load its end state, continue 2000 time units, and report the largest rate and
the readout change. A stable state keeps both small. `LaminartAuditStimuliSaddleTest` is the template, and each record
costs about 40 s on one core.

## X1 and X2: why the tail and the weak attention sit in eqs 20-21 (outside this scope)

Decoded from `runs/p0-step1-v21-0/FIG4.p0.02.rest` (V21 = 0, attention 0.02), horizontal plane
([`logs/attention-share.txt`](logs/attention-share.txt), from `LaminartAuditStimuliTest.attentionShareOfLayer23DriveOnTheLine`):

| cell | λ[y]+ | Σ H F(z) | a_excit·att | ψ Σ T+ s | z | bottom-up only λy/(1+λy) |
|---|---|---|---|---|---|---|
| 6 | 0.544 | 0.493 | 0.054 | 0.191 | 0.364 | 0.352 |
| 8 | 0.459 | 0.600 | 0.034 | 0.226 | 0.341 | 0.315 |
| 12 | 0.000 | 0.602 | 0.000 | 0.224 | 0.184 | 0.000 |
| 20 | 0.240 | 0.601 | 0 | 0.224 | 0.270 | 0.193 |
| 30 | 0.231 | 0.591 | 0 | 0.221 | 0.266 | 0.188 |
| 43 | 0.521 | 0.486 | 0 | 0.185 | 0.346 | 0.342 |
| 44 | 0 | 0.394 | 0 | 0.152 | 0.142 | 0 |
| 46 | 0 | 0.244 | 0 | 0.097 | 0.102 | 0 |
| 48 | 0 | 0.120 | 0 | 0.049 | 0.058 | 0 |

(Row 5 shown; row 6 agrees to 0.01.)

- At every cell ψΣT+s is about 0.37-0.40 of HF. Eq 21 at equilibrium gives s = HF + a_inhib·att - s·ΣT-s ≤ HF +
  a_inhib·att, and ψ·T+_hh = 0.5 × 0.8443 = 0.42. So where the vertical plane is quiet, the interneuron term is
  bounded by 0.42·HF (plus attention), and z = (HF - ψΣT+s)/(1 + HF + ΣT+s) > 0 for any HF > 0. One-sided horizontal
  input always leaves a positive tail. This is the tail behind S1 under V21 = 0, and it means no state of the copy has
  z < 0 on a cell without layer 4 input. The paper's Fig 4c is -0.039 at cell 46 and below -0.07 past it, and at cell
  1 (Figs 1c and 5c have no below-axis samples). Either the paper read the curve before equilibrium, or its
  inhibition onto z is stronger than this reading of eqs 20-21 allows (a different interneuron kernel, gain or sum).
  Checked across this scope's records: the smallest raw z on rows 5-6, over every committed RDR-097 Fig 4 and Fig 5
  record in both areas, is 0.
- Attention's direct term is at most 0.054, against HF 0.49-0.63 and λ[y]+ up to 0.54: at most 5% of eq 20's
  excitation at the attended cells. Bottom-up alone puts the line's middle at 0.19-0.20, at Γ, which is the regime
  where the paper's attention-flow story works. HF, near uniform along the whole line, lifts it to about 0.27. The
  p0-step6 peak runs (0.05, 0.1, 0.2) leave cells 31-51 equal to three decimals. Attention moves nothing that the H loop
  holds, so its weakness is the H loop's strength and not the attention input.

Cheap tests (for the equations audit): (a) assert over all committed states that ψΣ_r T+ s ≤ λ[y]+ + HF + a_excit·att
at every cell. If it holds, z < 0 is unreachable under this reading. (b) Run V1 alone on Fig 4 with H_V1 set to 0 and
attention 0.02 and 0, and read the line's z. If it sits at about 0.19-0.20 with a gradient at the attended end, attention
works as the paper says once the loop is weaker.

## A1-A3: attention input

Paper (T3, R&G 2001, inputs and eqs 14-15, 20-22): "an additional term, att, is added to the excitatory channel,
implementing a 2-dimensional Gaussian spread of attentional signals, centered on the attended location and exciting all
orientations equally. This attentional term is applied both to V1 and to V2"; a_excit 3 and a_inhib 0.5 (p. 25); Fig 4
"peak value of attentional Gaussian = 0.02", Fig 5 "0.02", sd 1.5.

The copy: `att[i] = attPeak·exp(-d²/(2·1.5²))`, centred at (5.5, 5.5) (`LaminartStimuli.java:16`), added in eq 15
(V1 layer 6, `:562`), eq 22 (V2 layer 6, `:556`), eq 20 (`A_EXCIT·att`, `:462`) and eq 21 (`A_INHIB·att`, `:467`) in
both areas and both planes, with the right signs. The centre matches the Fig 4a raster, whose four brightest cells (255)
are rows 5-6 and columns 5-6. Its fall-off fits sd 1.5 sampled at half-integer offsets (165/255 = 0.647 against 0.641,
64/255 = 0.251 against 0.264). On a padded grid the centre moves with the pad (`LaminartStimuli.java:114, 125`).

A2: the grid maximum is 0.02·exp(-0.5/4.5) = 0.0179. If the paper's "peak value" is the grid maximum, the copy's
attention is 10.5% weak. That cannot explain symptom 4, since the peak runs at 2.5 to 10 times the peak change nothing
past cell 30.

A3: with V21 = 0, layer 4 at cell 12 is zeroed (λ[y]+ = 0.0000) by the off-surround that attention raises through layer
6. The paper names this dip ("off-surround layer 6 → 4 inhibition which attention also induces"), but its Fig 4c dip
is 0.028 deep at cell 10. The p0-step6 peak runs show dips of z just below 0.2 that move with the peak (cells 9-12,
19-20) and one fixed at cell 37.

## S1-S3, R1, M1: stimulus, numbering, readout, measures

- Rasters (`stimuli/fig4b.txt`, `fig5b.txt`): 12 × 51. The line is on rows 5-6, with 5 empty rows above and 5 below, so
  the grid centre 5.5 falls between rows 5 and 6 and the line straddles it exactly. Fig 4: columns 5-42 = cells 6-43.
  Fig 5: cells 6-9, 14-17, 22-25, 30-33, 38-41. Strengths 0.08 and 0.3 as printed. Column margins are 5 on the left
  and 8 on the right (the paper's raster). The right margin is H_V1's reach plus one.
- Numbering: the readout's value i is cell i + 1 (`LaminartReadout.java:54, 96-99`). The digitized curves' x is
  1-indexed and lands on integers within 0.005. On Fig 5c the paper's dash plateaus centre on the stimulus dash centres,
  which pins the mapping without a free offset. The G regions are computed from the same unpadded input
  (`Rdr096PassRule.regions`) and index the same 51-cell readout.
- The S1 window is cells 47-51 = columns 46-50, the last five grid columns, 4 to 8 cells past Fig 4's end and 6 to 10
  past Fig 5's last dash.
- R1 and R2 read raw z of rows 5 and 6, plane 1, over the line or dash cells. The readout used for S and G is the
  rectified two-row mean. Since z ≥ 0 in every record, the rectification changes nothing measured so far.
- Rows symmetry of the operators (S3): [`logs/row-symmetry.txt`](logs/row-symmetry.txt).

| circuit | step 1 | 10 | 100 | 1000 | 3000 |
|---|---|---|---|---|---|
| Fig 4, symmetrised W | 5e-18 | 3e-17 | 7e-17 | 8e-17 | 4e-15 |
| Fig 5, symmetrised W | 3e-17 | 1e-16 | 2e-16 | 3e-16 | 6e-16 |
| Fig 4, printed W | 5e-18 | 3e-15 | 3.3e-6 | 2.5e-4 | 8.8e-3 |
| Fig 5, printed W | 3e-17 | 4e-14 | 2.6e-5 | 5.8e-4 | 1.3e-2 |

(Largest |row r - row 11-r| over the LGN v, V1 C, m, z, s and V2 m, z, s.)

## D2, D3: run driver determinism and reuse

- `LaminartRun.drive` rebuilds the start from the supplier at each stiffness halving. `Rdr097Runner.runOne` computes the
  probe mix once, outside the supplier, so every attempt starts from the same state. `Rdr097Starts.POOLS` is keyed by
  stimulus only, which is correct because `Rdr096BistabilityProbe.pool` does not read the start index. Time is steps ×
  dt with dt = 0.1f (0.10000000149). No state crosses runs: each supplier builds a new `LaminartEquations`, and
  `withState` copies arrays in.
- Reproducibility: the ledger's step 0 check found the re-runs equal to the committed records within 5e-10, not bit for
  bit, because `Math.exp` and `Math.pow` differ across platforms. The ledger's 3-4 digit numbers are reproducible.
- D3: a record is reused on a fingerprint match. A label re-run with another driver or Spec, or after a change to
  `LaminartEquations`, would be read back silently. The labels in the ledger are distinct, and the inertness test pins
  the switches-off copy, so no instance was found.
- `LaminartAttentionEffectTest` and `LaminartV2RunawayTest` use their own loops (cap 100000 steps, rate 1e-7, no rerun)
  and share D1's limit. `LaminartTwoStartTest` tests the loader and the two-start rule on a 5 × 7 fixture and is sound
  for what it claims.

## What RDR-097 should take from this

- Phase 2 step 5's Fig 4 R1/R2 "met" is not evidence that W causes the asymmetry. Re-read P5 as holding, on the
  saddle-test numbers above.
- Before any setting is admitted on a converged state, continue that state for a fixed time (2000 time units is enough
  to see σ = 0.0044 grow a 1e-9 seed a thousandfold), or perturb it antisymmetrically, and require it to stay.
- Before more parameters are tuned on Figs 4c and 5c, check the sign bound X1. If z < 0 is unreachable under the current
  reading of eqs 20-21, no parameter in the Phase 2 list can reproduce the paper's below-0 tail.
