# R5 expectations, written 2026-12-21 before any R5 run

Pairs: the 17 screen-passed probe pairs (calibration seeds 11-18), arm G, delays 0 and 32 units. Interventions start at the final item's onset and
are applied each step as corrections to the state the circuit just wrote, with each term recomputed from the state the step read, as
ResonantListSuppress reproduces eq 6:
- A: the incumbent P's bottom-up increment (its split-phase term (1 - c) R B sum v W) is removed from every P twin.
- B: P's share of the masking on every L twin is added back (q4 h m_P). With "floor", L is also floored at 0, as the review's B specifies.
  B without the floor is an extra cell.
- C: P's chunk gate z is set to 0 after each step.
The A correction is first order: the step's field phase saw the uncorrected c', so the error is O(dt^2) per step. B and C use the state as the
step used it.

Scorer, with no .2 floor: L leads when its best twin beats every chunk outside L by more than 1e-5 (ResonantListLatency.MARGIN). Readouts at +10,
+20, +40 and +60 units, plus the first lead held 5 units. "L leads and is above .2" is a second column for comparison with RDR-103. A factor is
sufficient if its single cell reaches 90% of scored pairs by +20.

Positive controls:
- PC0: five synthetic vectors (transfer, margin tie, L at .19 leading, L leading but negative, P at .19 leading). The no-floor scorer classifies
  all five as constructed.
- PC1: a two-cell shunting ODE whose crossing time is computed. The scorer flips at the first readout after the crossing.
- PC2: at the onset, P's c is set to 0, with A, B with floor, and C continuously. Expected: L leads at +10 in at least 15 of 17 at d = 32.

The 2x2x2 at d = 32, my expectations:
- None: L does not lead at +10 or +20. It leads at +60 in most pairs, because suppress1 at d = 0 has L taking over at 43.7 to 48.1 units.
- B with floor alone: sufficient, with L leading by +10 to +20 in at least 90%. This is the review's prediction too, and R2 showed it in
  cARTWORD. B without the floor: also sufficient, slightly later.
- A alone: not sufficient. P's bottom-up term is small next to its masking, so the takeover is at most a few units earlier.
- C alone: not sufficient, but earlier than None, because P loses its gated self term (z near .05 already) and falls faster.
- At d = 0, the onset leader is often not P (P leads in 8 of 17), so I expect the cells to be noisier, with the same order.

Refutations: C alone passing (the review's falsifier); B alone not passing; PC2 failing, which would mean the scorer or the readout is at fault.
