# Post-Mortem: RDR-105 additive inhibition on a shunted cell

## RDR Summary

The stack specification listed two kit gaps for laws that put inhibition on a shunted cell in a form the kit's rate
`-decay x + (ceiling - e x) P - (x + floor) Q` seemed not to carry. Gap G3 is an inhibitory x coefficient other than 1,
as in `-(d x + C) Q`. Gap G4 is a second inhibitory floor in one stage, or an additive (unshunted) inhibition, as in
1.12.382 eqs A16 and A10. The RDR first proposed a kit change (K62) adding an inhibitory coefficient to
`Kernels.shuntRate`. Gate round 2 found that the kernel already expresses these laws by rewriting the printed term, so
K62 was withdrawn. The decision became three folding rules with no kit change:

- F1: on a `Layer23` or `EquilibriumLayer` population with e = 1 and B + C > 0, a printed `-k T`, where T does not read
  the cell's own value, is a drive `-k/(B+C) T` plus an inhibition `+k/(B+C) T` on the same T.
- F2: a pool with gain k and floor C_k, in a population with floor C, is `-k (x + C) Q - k (C_k - C) Q`. The
  remainder goes through F1.
- F3: for d > 0, `-(d x + C) Q` is `-(x + C/d)(d Q)`. Every inhibitory coefficient is multiplied by d and the floor
  set to C/d. This works in every role kernel when the pools share one floor.

## Implementation Status

Implemented, with no file under `src/main` changed.

- `FoldedInhibitionTest` (a11eaa5, extended in 872e9ab after review) holds nine tests:
  - A16 by F1 on a stepped `Layer23`;
  - A10 by F2, by both the closed form and stepping;
  - F3 at d = 2, by both the closed form and stepping through the nonzero-floor rate;
  - F1 at B + C = 2.5;
  - three controls that must miss.
- The stack specification was corrected in 9543991, 2893092 and 4fd63a6:
  - S15 section 4.1 states F1 to F3;
  - G3, G4 and the S02 and S04 rows read as closed except at d = 0, or with unequal floors, in `Layer4` or `Layer6`;
  - the 21 lines that state the coefficient is fixed at 1 were each edited or recorded as fact only.
- The RDR wording was amended in 207e731.
- The default build of 4fd63a6 on chas (`lab-l`) ran 2,346 tests with 0 failures and 10 skipped.

## What Diverged from the Plan

- The design changed after drafting. The RDR was opened to add K62, a kit change. The gate showed the existing kernel
  folds the term. K62 was withdrawn and the RDR rewritten around F1 and F2, with no kit change. Rule F3, for d > 0,
  was added after gate round 3, when a residual showed the S02 and S04 rows lay outside the fold's stated scope.
- Step 1 named A16, A10 and an F3 cell at d = 2. The code review found two gaps that would let a wrong fold pass:
  - every F1 case had B + C = 1, so a rule that dropped the 1/(B+C) factor passed;
  - F3 ran only through the closed form `shuntEquilibrium`, and every stepped case had floor 0.

  The close added an F1 cell at ceiling 2 and floor 0.5, with a control that leaves out the factor, and a stepped F3
  cell at floor 0.25.
- Step 2 named the Gap 3 sites and twelve fixed-coefficient lines. The last fix check before accept found nine more
  lines. The implementing agent also edited four G3/G4 rows the Step 2 text did not name (P5 59, 69 and 133;
  `specification.md` 406), which would otherwise still read as open kit changes.
- The review of the spec edits found two errors the edits had introduced or carried forward:
  - `1.89.25.md:172` said D above 0 folds by F3, then said eq 3 matches `shuntEquilibrium` only for D = 1;
  - the S08 rows named E as the missing x coefficient of 1.12.373 eq 1. That equation prints `(E + F x_i)`, so E is
    the floor and F is the coefficient.

  It also found three overstatements:
  - closures that dropped F3's shared-floor proviso;
  - A17 and A21 stated as built when the RDR marks them inferred;
  - a ROADMAP line that stated F3 without its conditions.

  All were fixed, and a confirmation pass found both errors closed.
- The default build ran twice. The first copy predated the review's three added tests. Both copies held another
  session's uncommitted `ResonantList.java` edit and untracked tests. Neither build failed in them.

- The close critique found A17 and A21 stated as closed without a hedge in three S05 rows (P5 59 and 133,
  `specification.md` 406), and the residuals the RDR leaves open with no bead. The hedge was added and the residuals
  filed as lamina-vk5.7 and lamina-vk5.8 before the close.

## What Was Learned

- A kit gap read off a printed equation's surface form can be an algebraic rewrite of the existing kernel. Before
  proposing a kit change, write the printed term against the kernel's rate and try to match coefficients. Here that
  removed a kit change, its digest checks and its cost measurement.
- A fold is a rewrite of the parameters, so a test at the identity setting (B + C = 1, d = 1, floor 0) cannot tell a
  correct fold from one missing its scale factor. Each fold needs one case where the factor is not 1, run through
  every path that implements it: here both `shuntEquilibrium` and the stepped `shuntRate`.
- A sweep that adds a new rule beside an old claim leaves contradictions in the same sentence. The grep census found
  the lines. The contradiction inside 1.89.25:172 and the wrong letter in S08 were found only by reading the cited
  source equation. A census line needs its source re-read, not only its wording changed.
- A symbol name from one paper is not the same quantity in another. E is the x coefficient in 1.12.351 eq 1 and the
  floor in 1.12.373 eq 1.

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Unvalidated assumption | 1 | The kernel was assumed unable to carry the term; K62 was drafted before the fold was tried | Yes: match coefficients against the kernel before proposing a kit change |
| Scope underestimation | 2 | Twelve fixed-coefficient lines named where 21 needed handling; four G3/G4 rows outside Step 2's list | Partly: phrase greps miss lines that state the claim in other words |
| Missing failure mode | 1 | Fold tests only at B + C = 1 and stepped only at floor 0 | Yes: test each fold where its factor is not 1, on every code path |
| Internal contradiction | 2 | 1.89.25:172's D = 1 sentence beside its F3 clause; S08 naming E for the x coefficient | Yes: re-read the source equation for every edited claim |

## Follow-ups

- No test exercises F3 through `Layer4` or `Layer6` (`OffSurround.coef` with a nonzero floor at d other than 1). The
  first circuit that needs it should carry its own fidelity test.
- A17 and A21 of 1.12.384 are marked inferred, not built (lamina-vk5.7). The S05 build's RDR decides whether a `WeightedSum` carries
  their sums and states the step size, since `RateCheck`'s bound is not conservative for their unrectified negative
  sums.
- At d = 0 in a `Layer4` or `Layer6` population, and for pools with unequal floors there, the gap stays open. A
  circuit that needs either case needs a kit change and its own RDR. The census of the S02 and S04 laws for these cases
  is lamina-vk5.8.
