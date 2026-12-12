# lamina-63u: the learning test from KG14's printed noisy start

Seed 5, `Kg14Selection.sizeNormalized()`, printed instar eq 12, alpha 1.0 (1,000 times the printed rate, an engineering departure from RDR-100, as in every earlier round),
the 205 lists of `Kg14Fixture.field(5, 5)`. The learning test starts from the printed calibrated initial noise instead of U[0, 2 m_j], and learning is scored by what it adds
over that start. Code: `Kg14CapabilityLearned.calibratedField`, harness `Kg14CapabilityCalibrated`, run with `run-calibrated.sh` under `lab-remote`. Results: `seed5/`.

## Result

This README records the first round from the calibrated start, and its two arms. On seed 5 the bar is not met in either: plain instar learning takes recognized from 39 of 205 to 48 of 205,
and the supervised identity reset to 120 of 205 (.585, Wilson [.517, .651]), against .99 with a lower bound of .95. Seeds 6 and 7 were not run for these two arms (the brief runs them only if seed 5 passes).

The later rounds on the same start: reset plus fast commit, 114 of 205, not met (`reset-fast/`); then the item-set rule on top of that arm, 205 of 205 and the bar met on seeds 5, 6 and 7, with the set
given by the teacher's key (`eligibility/`) and read from working memory (`eligibility-wm/`). Seeds 6 and 7 were run for those arms. The rule is an engineered departure from print and the pass is supervised; see the RDR-099 outcome section. The ablation (`ablation/`) put one piece back to print at a time; its alpha finding was a confound and is corrected by `printed-rate/`: at the printed alpha, with fast commit's rate alpha A held, the bar is met on seeds 5, 6 and 7.

## The printed passage

KG14 (Kazerounian and Grossberg 2014, T3 `knowledge__art-papers`, "Real-time learning of predictive recognition categories ..."). Section 6.2.3, eq 8, chunk `70196649`:

    W_ij = [ (1/|J|)(1 - p_|J|) + r_ij p_|J| ]

"The random values r_ij are uniformly distributed between 0 and 1 such that sum_{j in J} r_ij = 1" (`70196649`). The coefficient is chosen so the coefficient of variation is
independent of J: p_|J| = p sqrt((J+1)/(J-1)), p = 3/(10 sqrt 3) (`036e79ed`). The supervised paragraph, chunk `99df0a53`: "noise is added to the initial weights by defining" eq 8, "r is a random
variable chosen from a uniform distribution, and normalized such that sum r_ij = 1. The remaining parameters were chosen as in unsupervised learning". Chunk `80a8f30b` is from the
unsupervised run, under the weaker condition that not every sequence need be learned by a distinct chunk: "a random value r_ij was chosen for each item x_i and list chunk c_j, rather than for each list size |J|", with the same p_|J| and p.
The supervised paragraph does not say which of the two conditions it used, so the per-item, per-chunk draw below is a reading, not a print. The square brackets of eq 8 appear as ceiling
brackets in `99df0a53`; that reads as an extraction artifact (inference: `70196649` prints the same equation with plain brackets; the print itself was not checked). The deterministic part (1/|J|)(1 - p_|J|) "normalizes the maximum total bottom-up input to the cell" (`70196649`), which keeps cells that code lists of a given length from becoming too active in response to shorter sequences.

## What I implemented, and where the print is ambiguous

For chunk j with s items (s = |J|; the print's J in the square root is the same count):

1. Draw r_q iid uniform on [0, 1], one per item of the chunk, and divide by their sum, so sum_q r_q = 1.
2. p_s = p sqrt((s+1)/(s-1)): .300 for 2 items, .245 for 3, .224 for 4.
3. W_q = (1/s)(1 - p_s) + r_q p_s. Every chunk's weights then sum to 1 and average 1/s, which is also m_j of the U[0, 2 m_j] start. W lies in [(1-p_s)/s, (1-p_s)/s + p_s], a narrow band, where U[0, 2 m_j] let a chunk's total range from 0 to twice its mean.
4. A singleton has W = 1: its r is 1 and p_1 is undefined (division by zero) and drops out.

Readings picked, closest to the text:

- Per chunk. The print has two noise conditions. The strict one (one r per list size, permuted over the chunks of that size) is the structured field here (`Kg14Description.of`, the probe's weights), which recognizes 205/205. The supervised paragraph does not say which; the unsupervised weaker condition (`80a8f30b`, distinct chunks not required), one r per item and chunk, is the one chosen here as an assumption. It removes the structured field's built-in selectivity, so each chunk draws its own r. The draw depends on seed and chunk only.
- The normalization sum over "j in J" is over the chunk's items (the subscripts i and j are swapped in the print); r is the uniform draw divided by its sum. This is not the Dirichlet(1) draw the structured field uses for its r (`Kg14Description.seeded`, the probe's `r-vectors.txt`): the print says uniform then normalized, so the literal reading is used.
- The chunks, orders and list inventory are the structured field's; only W changes.

## The bar, declared before any run

After learning: recognized >= .99 with Wilson lower >= .95; order >= .99 (500 sampled pairs); noise 20 and 30 percent within 3 and 5 points of the structured field's (.972, .830 on this harness).
Learning must not lower noise 20 or noise 30 below the calibrated start's by more than the half-width of the start's Wilson interval. Scoring is `Kg14CapabilityLearned.score` on frozen weights, no teacher and no search:
clean winner per list, recognized = a winner no other list has and the same on the clean and ten 10-percent-noise presentations; order on 500 sampled pairs; noise on 600 presentations per level; Wilson 95 percent.
Plateau: assignment unchanged at 3 consecutive checkpoints (a checkpoint every pass), at most 100 passes. The reset arm is `MatchKind.IDENTITY` (a57a28b), horizon 300 time units, no fast commit, as in `search-teacher/`.

## Scores, seed 5

| field | recognized | order | noise 10% | noise 20% | noise 30% | distinct chunks | chunks holding >1 list | no winner |
|---|---|---|---|---|---|---|---|---|
| structured W(0) | 205/205 = 1.000 [.982, 1.000] | 1.000 [.992, 1.000] | 1.000 [.994, 1.000] | .972 [.955, .982] | .830 [.798, .858] | 205 | 0 | 0 |
| calibrated start | 39/205 = .190 [.142, .249] | .850 [.816, .879] | .923 [.899, .942] | .835 [.803, .863] | .763 [.728, .796] | 99 | 54 (most 10) | 0 |
| plain, 22 passes, settled | 48/205 = .234 [.181, .297] | .922 [.895, .942] | .977 [.961, .986] | .912 [.886, .932] | .800 [.766, .830] | 117 | 68 (most 4) | 0 |
| reset, 41 passes, settled | 120/205 = .585 [.517, .651] | .844 [.810, .873] | .997 [.988, .999] | .952 [.931, .966] | .868 [.839, .893] | 130 | 8 (most 17) | 0 |

For comparison, the earlier U[0, 2 m_j] start (`random-start/`): recognized .024 [.011, .056] before learning, 80/205 = .390 [.326, .459] after plain learning. The calibrated start is better before learning (.190) and worse after plain learning (.234).

## Bar, line by line

| line | plain | reset |
|---|---|---|
| recognized >= .99, Wilson lower >= .95 | .234, lower .181: fail | .585, lower .517: fail |
| order >= .99 | .922: fail | .844: fail |
| noise 20 >= .942 (.972 - .03) | .912: fail | .952: pass |
| noise 30 >= .780 (.830 - .05) | .800: pass | .868: pass |
| noise 20 not below start .835 by more than .030 | .912: pass | .952: pass |
| noise 30 not below start .763 by more than .034 | .800: pass | .868: pass |
| bar | NOT MET | NOT MET |

Learning does not make noise worse in either arm; it raises both. What it does not do is separate the lists.

## Why, from the counts

- The start already fails by capture: 99 distinct winners for 205 lists, 54 chunks holding more than one list, one holding 10. The narrow noise does not make the 4-item chunks win their own lists; the 32 four-item and 21 three-item chunks that win several lists hold 158 of the 205 lists.
- Plain learning cannot undo it. A trial's winner learns its list, so the winner keeps winning: the credit measure (trial winner equals the final assigned chunk) rises from .795 in pass 1 to 1.000 by pass 20, and the assignment freezes at 117 distinct chunks, 68 of them holding more than one list (at most 4). Nothing in the law moves a chunk off a list it has taken.
- The supervised reset does what the print describes in training. Resets per trial fall from 2.76 (pass 1) to .95; on 4-3-2-1, KG14's list, 12 resets in pass 1 and 0 by pass 40 (the print: 7, 3, 1, 1, 1, none; the random start gave 24 in every pass). 203 of 205 chunks are committed, 3 lists are held by two chunks, and 5 trials per pass end with no winner.
- Yet the frozen field read with no teacher has 130 distinct winners, and 8 chunks (7 of them 4-item) hold 83 of the 205 lists, one holds 17. The credit measure is .634 over all 8,405 learning trials: in about a third of the trials the chunk that learned the list, after its resets, is not the chunk the unaided competition picks for it. The reset steers learning to an untagged chunk; it does not change which chunk wins unaided, and a committed 4-item chunk keeps winning other 4-item lists when no teacher is there to shut it. Recognition without the teacher is capped by that, at .585 here.
- The same pattern as `search-teacher/` (random start: 10/205), with the cap lifted from dead chunks (49 lists without a chunk there, 5 here) to unaided capture.

## Follow-up run

Reset plus fast commit (A = 1000), seed 5, one run: bar not met, recognized 114/205 = .556 [.488, .623], the same captors as without fast commit. See `reset-fast/`.

## Diagnostic and eligibility

The per-chunk captor diagnostic is in `diagnostic/`: the captors are the chunks that hold a shorter list than their own size. Restricting a list to chunks of its own item set (`eligibility/`) gives 205/205 and the bar MET on seeds 5, 6 and 7.

## Not run

- Option 4 (the overlap or shape search at its best setting). Both arms fail by a wide margin (reset's Wilson upper end .651 against a required lower end of .95), the earlier search rounds ended at 80/205 or lower from the uniform start, and the earlier rounds cost about 20 minutes per setting. Not justified by these counts.
- Seeds 6 and 7 for these two arms, by the brief's condition. They were run for the item-set rule arms (`eligibility/`, `eligibility-wm/`).

## Files

- `seed5/start-seed5.txt`, `plain-seed5.txt`, `reset-seed5.txt` (scores, trajectory, credit, resets per pass, verdict lines), `summary.txt` (table and verdicts), `assignment-{plain,reset}-seed5.tsv` (per list: learned winner, start winner, structured chunk), `host.txt`.
- Run: `run-calibrated.sh seed5 1.0 100 1 3 plain,reset 5` under `lab-remote -c lab-m` (ran on qwent, WSL Ubuntu, OpenJDK 25; both arms in parallel threads, 308 s and 735 s).
- Code: `Kg14CapabilityLearned.calibratedField` (new), `Kg14CapabilityCalibrated` (new), tests `Kg14CapabilityLearnedTest` (+2) and `Kg14CapabilityCalibratedTest` (2). `randomField` and every earlier harness are unchanged; no main source changed, so `CorticalStructureTest` needs no new tags.
- Tests, run from a scratch clone of d5fc112 plus these files, `lab-remote -c lab-m`: 111 pass, 0 fail, across `Kg14CapabilityLearnedTest` 8, `Kg14CapabilityCalibratedTest` 2, `Kg14CapabilityTest` 11, `Kg14CapabilityStatesTest` 7, `Kg14LearningProtocolTest` 14, `Kg14LearningControlsTest` 10, `CorticalStructureTest` 5, and the match digests `CommitmentTest` 9, `FastCommitTest` 8, `IdentityTagsTest` 10, `MatchResetTest` 15, `SearchLearnerTest` 3, `ShapeMatchTest` 9.
