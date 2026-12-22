# LAMINART implementation audit (RDR-097 check)

Scope: the FP64 reference copy `LaminartEquations.java` and its stimuli, readout, measures and run driver; the production kit port in `src/main/.../cortical/laminart/`. Checked against Raizada & Grossberg 2001 and Grossberg & Raizada 2000 (T3, art-papers). Per-area notes: `notes-equations.md`, `notes-kernels.md`, `notes-stimuli.md`, `notes-kit.md` in this folder. Probe tests are the new files `LaminartAudit*.java`. Nothing was edited in the copy, the kit, the ledger, the RDR, or the runs and scores; nothing is committed.

## Verdict

The RDR-097 results are statements about the copy's balance of printed terms, not about broken code. No transcription defect was found in the copy or the kit. Three things need the RDR's attention before its results are read as statements about the paper:

1. The 1e-7 convergence rule stops runs on a row-symmetric saddle. Converged near-zero R1 or R2 values do not show a stable symmetric state. The ledger's Phase 2 step 5 conclusion that Fig 4's row asymmetry comes from W is wrong (ledger lines 141 and 169). Confirmed by the kernels and stimuli agents, and by the kit agent in FP32.
2. The printed W- magnitude is doubtful. Read as 0 to 4, it makes eq 19 saturate; the text calls W- "a little stronger" than W+, and the bars make it about 6.7 times stronger. Scaling W- by 0.2 removes the spread and symptoms 2 and 3 in the slow runs. The page images confirm the bar reading: both papers print W- 0 to 4 (see below), so the contradiction with the text is in the papers.
3. Eqs 20 and 21 cannot cancel one-sided horizontal input, so the paper's negative values in Fig 4c are not reachable with the printed balance. Symptom 4 (weak attention) follows from the line sitting on its self-sustained branch, not from a mis-built attention input.

So: the RDR-097 sweeps can tell us how the printed balance responds to a lever, but not that a lever reproduces the paper, until the W magnitude is settled and the convergence rule is replaced by a stability check.

## Per-area findings

### Equations (copy)
Every ODE and algebraic equation matches the paper term by term, including signs, rectifications and parameters. Interpretations: eq 3 index (q-j)^2 for the printed (q-i)^2; eq 7 x_pqk; eq 10 read as (column, row), so k = 1 is vertical; eq 21 summed over r. Mutations (EQ17_SIGN, Y_NO_FACTOR, DROP_*) are negative controls only; none is adopted by any RDR-096 or RDR-097 run.

Measurements: f(ΣW- m) sits at its saturation value on every active cell. The 6 to 4 path drives on 49 to 95% of line cells across states, against the text's "inhibited down into being subthreshold, or modulatory". Under W- ×0.2 the drive remains on 91 to 100% of line cells.

### Kernels
No defect in the kernel builders. W as built is not mirror-symmetric: each W file is off by one colour bin from its up-down, left-right and point mirrors (W+ 0.009375, W- 0.0625). The asymmetry is in the digitised data, not in offset sign, centre shift or boundary handling: all kernels are odd-sized, and the grid, Fig 4 line, attention raster and attention centre are row-symmetric. Both boundary modes are symmetric. Zero cross-orientation H is the caption's reading.

### Stimuli, readout, measures, run driver
Figs 4 and 5 are exactly row-symmetric about row 5.5. Cell n is column n-1 throughout. Attention centre (5.5, 5.5) matches the Fig 4a raster. The readout is [z]+ on the horizontal plane, mean of rows 5 and 6; rectification changes nothing measured so far, but the readout cannot show the paper's negative values. Runs are deterministic and carry no state between runs. Risk D3: a record on disk is reused when its fingerprint matches, and the fingerprint omits the driver, run spec and code version; no instance found.

### Production kit
`LaminartCircuit` (V1 eqs 1-21, V2 eqs 22-23), `LaminartFrontEnd`, `LaminartLattice`, `LaminartKernels` in `src/main`. Every kit term matches the copy on sign, rectification, gain and constant; step order matches. No one-cell shift or transpose (mirror equivariance to 2.7e-6). The kit's kernels come from the copy's `wSet` by construction, so the W reading is shared, not independently checked. Kit tests compare it with the copy; no passing test matches the production circuit to a paper figure. The kit cannot express most RDR-097 levers. Low-severity suspects: `RateGate.none` multiplies rates by `1 + 0·x(cell 0)`, so a NaN in cell 0 spreads when rateCheck is off; NaN handling differs from the copy's `pos`.

## Ranked findings

Confirmed
1. The ledger's Phase 2 step 5 reading (Fig 4 row asymmetry comes from W) is wrong. The symmetrised run p2-symw stopped at t = 3347 with row gap about 2e-11; the control p0-step4-unperturbed ran to t = 40000 with R2 0.119. The same circuit, same start, different stop. Test: `LaminartAuditKernelsTest` (fast) and `LaminartAuditStimuliSaddleTest` (slow). Continuing p2-symw 2000 further time units reproduces R2 growing about tripling per 250 units.
2. The convergence rule (largest rate at most 1e-7; `LaminartRun.java:163`, `LaminartGateRuns.java:41`) cannot tell a stable equilibrium from a slow saddle. Every CONVERGED outcome in RDR-096 and RDR-097 means "small rate", not "stable". Test: continue any converged end state 2000 to 10000 units and check that rate and readout stay small.

Suspected
3. Printed W- magnitude. Read as 0 to 4 it saturates eq 19; scaling by 0.2 changes symptoms 2 and 3. The colour bar is confirmed as printed (see below). Test: sweep W- ×0.1, 0.15, 0.2, 0.5 on Figs 4 and 5 from rest.
4. Eqs 20 and 21 balance: one-sided horizontal input cannot be cancelled (ψΣT+ is 0.42 in V1, 0.26 in V2), so z stays positive on horizontal-only cells. Test: check whether Fig 5c goes negative in the gaps; read vertical-plane z at the line ends under W- ×0.2.
5. Symptom 4 (weak attention) sits on the line's self-sustained branch: bottom-up input alone leaves mid-line z at 0.19 to 0.20, against threshold 0.2; a_excit·att is at most 0.054. Test: V1 alone on Fig 4 with H_V1 = 0, attention 0.02 against 0.
6. W kernel asymmetry (one bin) sets which row wins, not the split itself. Its origin (digitisation or learned asymmetry) is not stated in the papers.
7. NaN and rate-gate handling (kit) and record fingerprint (D3): low severity.

Justified interpretations
- Eq 3 index, eq 7 x_pqk, eq 10 (column, row), eq 21 summed over r, T_rk order, δ as a rate multiplier, f in eqs 17-19 and 23, attention entering layers 6 and 2/3 of both V1 and V2.
- CENTRE reading of colour bins (index 0 to 0). Turning W 180 degrees changes it by one bin; a clockwise turn would likely move Fig 4's high row from 6 to 5 (inferred, not run).
- Zero-padded grid boundary; the printed text does not state a boundary.
- Readout rectified and on the horizontal plane.
- H centre tap: tested, rejected (ΔS1 and ΔS2 at most 0.03).

## Colour-bar check

Done from the page images (the PDFs copied read-only out of DEVONthink, rendered with the PDF tool). R&G 2001 Fig 7 (page 27 of the preprint): both W+ panels carry a colour bar labelled 0 to 0.6 in steps of 0.1, and both W- panels a bar labelled 0 to 4 in steps of 1. G&R 2000 Fig 10 (Vision Research 40, p. 1428) prints the same bars: W+ 0 to 0.6, W- 0 to 4. The copy's cmax values (W+ 0.6, W- 4.0) are the printed ones, so the copy reads the figures correctly. The H kernels were not checked this way: the copy's H_V1 and H_V2 cmax values (0.9005, 0.6503) are fitted from tick positions, not printed, and the T2 note on the 2000 figures gives bars of 0 to 0.8 and 0 to 0.6 (Fig 8 and Fig 11 unchecked).

The contradiction is in the papers: both texts say the W- kernels "have a very similar spatial structure to the W+ kernels, but are a little stronger", while the printed bars make W- up to 6.7 times W+. Under the printed bars eq 19's f(Σ W- m) saturates at μ on every active cell. The W- × 0.2 runs above show what a W- consistent with the text would do. Which of the two the authors simulated is not recoverable from the papers; it is a paper-internal inconsistency, not a defect of the copy.

## Next

- Replace the convergence stop with a stability check before any setting is admitted.
- Correct ledger lines 141 and 169 on the saddle reading. That is for the RDR-097 session, not this audit.
