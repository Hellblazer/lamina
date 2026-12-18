# Tie check for r093-05: result

Run 2026-12-18 00:32 UTC on the laptop (arm64, Java 25.0.3) at 5f6f55a, i571's harness (91496ec) brought onto develop, with a clean
source tree. Records: `tie-check.tsv` (one row per position and eps), `read.txt` (the output of `read.py`), `run.txt` (head, host,
times). The expectations were committed before any data, `EXPECT.md` (a64490d, amended 4f7f024 before any data).

The control holds: at eps 0, 150 of 150 pass, the confirmation's pass vector on the same positions (CartwordTieCheckTest).

| eps | pass, of 150 |
| --- | --- |
| 0 | 150 |
| +1e-7 (rival's middle item) | 149 |
| -1e-7 (word's own middle item) | 150 |
| +1e-6 (rival's middle item) | 147 |

E1 holds: one tie trial, position 45 (word 1). Under -1e-7 it passes, chunk 6 leading with a margin of .764 at the first qualifying
sample; under +1e-7 it fails and the final item is never perceived while a chunk leads, so there is no qualifying sample. A bias of one
FP32 rounding step decides this trial.

E2 holds: 149 of 150 pass at +1e-7, against the registered 90 percent (more than 135).

E3 holds: 147 of 150 at +1e-6. The ledger's earlier reading, 43 of 50 at 1e-6, was on another trial set and other timing; on these
150 trials 1e-6 removes 3 passes, not 14 percent.

Where a trial passes, it passes clearly at the first qualifying sample: the word's chunk leads its rival by at least .733 (median .758)
on all 150 trials at eps 0. The near-tie the second reading describes is earlier, at commitment, before the final item is perceived; this
diagnostic does not measure that margin.

By `EXPECT.md`, with E1 and E2 holding, the claim's pass rate is not a rounding artefact at the scale of rounding: 1 trial in 150 is a
tie decided by rounding, and the rate stays above the registered 90 percent under a rounding-sized bias against the word. The claim
remains sensitive to larger asymmetries (3 of 150 removed at 1e-6, and the flip at 1e-5 to 1e-4 recorded in
docs/cartword/capability/README.md). The grade is set by the ledger-grade skill's two graders, with README:320 and this result in both
briefs.

Limits: one step size, the production dt; the bias is on the deterministic noise of one item; FP32 rounds 1 + 1e-7 to 1 + 1.19e-7, so
both signs carry a bias of 1.19e-7.
