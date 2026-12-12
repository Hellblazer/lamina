# Masking field: Grossberg & Pearson 2008 LIST PARSE port

Date: 2026-12-05. Follows `kg2014-fig6-8-replication.md`. The next step was to look for another
published masking field. A survey of the T3 corpus (T2 `ART_seminar /
masking-field-formulations-survey`) found that only LIST PARSE prints every
constant of its working memory and masking field. That is Appendix A.3–A.5,
eqs 2–8, checked against the PDF.

Classes at the time: `ListParseMaskingField` (eqs 4–8), `ListParseCircuit` (working memory plus
field, Euler step) and `ListParseWorkingMemory` (gains the eq 3 term from chunks to layer 6). RDR-099
Phase 4 (749fa6c) deleted them. The circuit is now `cortical.listparse.ListParseKitCircuit` with
`ListParseParams`, checked by `ListParseKitTest` and `dynamics/ListParseChunkFieldSolverTest`.

## Readings

| Reading | Choice | Evidence |
|---|---|---|
| f1, f2 on [C]+ | forced | The printed f1 divides by zero at C = −1e-6; unrectified, a negative chunk would inhibit at full strength |
| Σ_k in eq 5 includes k = j | as printed | Self-exclusion gives runaway winners (1e-2..1e-1) and −0.7 elsewhere |
| b = .7 (A.3) over .2 (Table 3) | .7 | At t = 35, Fig 12b's final Y bars are matched to .018. b = .2 misses by more than .3 at any t |
| Top-down feedback (eq 3), learning (eqs 6, 8) | as in the paper's sims | Inert at Fig 13 amplitudes (C ~ 1e-7) |
| Chunk input from layer 6 (A.5 heading) instead of layer 4 (eqs 5, 6) | option, off | Does not close the gaps below |

## Fig 13 gate

Fig 13 gives 6 items 5 time units apart (IOI 5) to six chunks, where chunk k
codes the first k items.

What passes:
- Winner order 1..6.
- Transfer timing: chunk m overtakes chunk m−1 and chunk m−1 collapses, for
  m = 2..5. The timing tolerances are partly judgment, about 4 px.
- The ratio of winner to primed chunks is at least 1.4.
- The priming sign pattern.
- The time step converges, and max self-rate·dt < 1.5.

Two tests check that a feedforward model with no competition fails the
collapse and ratio checks. Winner order and priming sign alone cannot tell it
from a masking field.

Disabled, each with its measured values:
- Winner height is 25–35% low. Putting the figure's own window-1 state into
  the printed eq 5 gives inhibition/excitation ≈ 3.15–3.7, nearly uniform
  across chunks. So it is a drive imbalance of about 3.5×.
- The winner ramp falls after window 4; the figure's keeps rising.
- Chunk 6 priming is negative. It is a knife edge: excitation 1.143e-4
  against inhibition 1.157e-4. Once negative it stays there, because f1 = 0.
- Chunk 5 stays positive in window 4, where the figure shows 0.
- The m = 6 transfer.
- Priming magnitude is 5–25% low.
- Winner/primed ratios are in the figure's band [1.6, 2.9] for 6 of 9 pairs.

Ruled out as the cause of the amplitude gap:
- working-memory amplitude, which matches Fig 12;
- the input protocol;
- how J is counted;
- the time scale;
- growth of W;
- extra inactive chunks.

Unresolved: whatever the paper's own simulation did that the appendix does not
print. The port is faithful to the printed equations, and nothing is tuned.

Review: code-review-expert, plus substantive-critic over two rounds.
- T2 `ART/review-26d9fb3-none-2026-12-05-r1`.
- T2 `ART/critique-4c858304-none-2026-12-05-r1`.
- T2 `ART/confirm-4c858304-none-2026-12-05-r2`.
