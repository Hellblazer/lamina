# LAMINART implementation audit

The audit of the FP64 reference copy `LaminartEquations` and the production kit port, written for RDR-097 to check that its sweeps were not tuning parameters against broken code. Start with `laminart-implementation-audit.md`, which has the verdict. The tests are in `src/test/java/com/hellblazer/lamina/cortical/laminart/`; the slow ones write their numbers to `target/audit/`, and the copies of their runs are in `logs/`.

- `laminart-implementation-audit.md`: the verdict and the findings by area.
- `notes-equations.md`: the copy against Raizada & Grossberg 2001 and Grossberg & Raizada 2000, term by term. Read by `LaminartAuditEquationsTest`.
- `notes-kernels.md`: every spatial kernel of the copy, its discretisation, normalisation and boundary handling, and the CENTRE colour-bin reading. Read by `LaminartAuditKernelsTest`.
- `notes-kit.md`: the production assembly and the kit classes it uses against the copy. Read by `LaminartAuditKitTest` and, as the slow run, `LaminartAuditKitFig4Test`.
- `notes-stimuli.md`: the RDR-097 stimuli, readout, measures and run driver, and the row-symmetric saddle the 1e-7 convergence rule stops on. Read by `LaminartAuditStimuliTest` and, as the slow run, `LaminartAuditStimuliSaddleTest`.
- `w-kernel-asymmetry.py`: the mirror asymmetry of the digitized W kernels (lamina-8p5), run on the kernel files under `src/main/resources`. RDR-095 and the javadoc of `LaminartSymmetryTest` cite it.
