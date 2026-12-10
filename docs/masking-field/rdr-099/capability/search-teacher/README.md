# lamina-63u, fifth round: KG14's supervised reset (committed-identity tags, a teacher in learning)

Seed 5, random W(0) uniform on [0, 2 m_j], alpha 1.0, `Kg14Selection.sizeNormalized()`, the fs7.22 bar unchanged. Code: `match/IdentityTags`, `MatchKind.IDENTITY`,
`MatchReset` (identity branch), `SearchLearner` (teacher constructor, tag at the trial's end), harness `Kg14CapabilityTeacher`, diagnosis `Kg14TeacherDiagnosis`, run
through `run-search.sh` with `MATCH_KIND=teacher`. Tests: `IdentityTagsTest` (10). With no teacher the search is the earlier rounds' bit for bit
(`CommitmentTest` and `FastCommitTest` digests of 3c3580f and 6dea6d7, unchanged and green).

Result: bar not met. Recognized 10 of 205 (.049, Wilson [.027, .088]) with the print's rate and with fast commit, against .99. The supervised reset runs as KG14
describes it, and the field cannot place the lists: 49 of the 120 four-item lists find no chunk in every pass.

## The printed rule

KG14 supervised learning (T3 e085cae0, e63b108c, and the section 6.2.6 text): "If a sequence is presented, and a list chunk wins the competition (exceeds the threshold
activity of 0.2), if the list has not previously been selected in response to any other sequence, the chunk is allowed to learn for five simulation time units, at which point
the trial ends. If, however, the selected list chunk has previously been associated with a different sequence, the activity the cell is reset, and the resulting disinhibition of
other cells enables another list chunk to win. This reset, or search, process continues until a list chunk is selected which has not previously been committed to an alternate
sequence than the one currently being presented." Print also gives, for 4-3-2-1, resets of 7, 3, 1, 1, 1 and none from the 6th presentation. The print says nothing of a
committed chunk that wins the list it holds; it learns (the later presentations of 4-3-2-1 need no reset), so it is not reset here.

## Equations

1. Tag `tag_J`: the identity of the list chunk J first learned, or none. Printed as a fact ("previously been selected in response to any other sequence"); engineered as an integer
   register, set when a trial ends with an untagged chunk as its winner (the learning is the trial's last five time units). Never re-set.
2. Mismatch input `mu_J = [tag_J set and tag_J != presented]`, the teacher's comparison, filled once at the trial's start. Printed as the test "previously associated with a different
   sequence"; engineered as a 0/1 input held for the trial. No if-statement in the dynamics; the comparison is the input.
3. Match `m = 1 - h(c_J*) mu_J*`, `J* = argmax c`. Engineered; replaces the overlap or shape match. With vigilance 1 the orienting drive `psi s [1 - m]+ = psi s h(c_J*) mu_J*`.
4. Orienting node, reset gate `dR_J/dt = kappa a h(c_J) (1 - R_J)`, shunting inhibition `dc_J/dt = (eq 6) - iota R_J c_J`, unchanged from `MatchReset` (engineered form of the printed reset;
   constants as in the earlier rounds).
5. Signal `h(c) = c^8 / (c^8 + 0.2^8)` for the winner's gain and the gate's charging, in place of the half-maximum .1, exponent 2 Hill of the pattern matches. Half-maximum is the selection
   level of eq 11 (printed: the reset acts on a chunk that has won); the exponent 8 is engineered. Reason, measured: with the exponent-2 signal the drive and the charge grow as `c^2` on a chunk
   still rising, a partial gate (R = .003) holds it at c = .005 for the 12 time units run, and it neither crosses nor is shut.
6. Reset count: a gate above .01 at the trial's end (engineered, count only). A gate that stops a chunk charges to about .054 and no further, because the chunk's activity, and with it the
   charging signal, is gone; every other gate stays below 1e-16. The earlier count level .05 sits on .054.
7. Trial horizon 300 time units (engineered; the learner's is 40 and the earlier rounds' 60). Each reset costs about 20 time units, because the next chunk climbs from the activity the
   winner's inhibition left it.
8. Fast commit (option): the fourth round's `Commitment` law, A = 1000, gamma 1, beta 0. Off in the first configuration.

## Horizon pilot (`pilot/`, 2 passes, A = 0)

| horizon | no-winner trials per pass | committed chunks |
|---|---|---|
| 150 | 80 | 125 |
| 300 | 49 | 156 |
| 600 | 49 | 156 |

300 and 600 give the same counts, so 49 lists find no chunk whatever the horizon; 300 was used.

## Resets per pass (`plateau/resets-*.tsv`)

KG14 reports resets on one list, 4-3-2-1 (7, 3, 1, 1, 1, 0). Ours is the same list (list 107, items 3, 2, 1, 0) and the pass total.

| pass | A = 0: total resets | A = 0: trials with a reset | A = 1000: total resets | A = 1000: trials with a reset | resets on 4-3-2-1, both |
|---|---|---|---|---|---|
| 1 | 2625 | 184 | 2154 | 141 | 24 |
| 2 | 2616 | 183 | 1784 | 181 | 24 |
| 3 | 2621 | 185 | 1543 | 174 | 24 |
| 4 | 2597 | 183 | 1532 | 172 | 24 |
| 5 | 2557 | 184 | 1530 | 172 | 24 |
| 7 | 2514 | 184 | 1524 | 172 | 24 |
| 10 | 2472 | 182 | | | 24 |
| 20 | 2334 | 180 | | | 24 |

The pattern is not KG14's. Per trial, 12.8 resets falling to 11.4 (A = 0), 10.5 falling to 7.4 (A = 1000), where KG14 reports one by the third presentation. The trials that find a winner
average 9.3 resets in pass 1 (`diagnosis-seed5.txt`). List 4-3-2-1 gets no winner: its 24 chunks (every order of its four items) are all committed to other lists, and all 24 are reset,
in every pass.

## Why lists find no chunk (`diagnosis-seed5.txt`, one pass, horizon 300)

| list size | lists | no winner | chunks tagged | tag is a list of the same item set | chunks untagged | mean W(0) total, tagged | untagged |
|---|---|---|---|---|---|---|---|
| 1 | 5 | 0 | 1 | 1 | 4 | 1.99 | .48 |
| 2 | 20 | 0 | 8 | 4 | 12 | 1.50 | .71 |
| 3 | 60 | 0 | 27 | 16 | 33 | 1.39 | .78 |
| 4 | 120 | 49 | 120 | 71 | 0 | .98 | |

From the random start a four-item chunk wins smaller lists: 49 of the 120 four-chunks carry the tag of a one-, two- or three-item list (the pass presents the small lists first). Those 49
chunks are then committed to another list when the four-item lists come, and the chunks left over are all of size 1 to 3, with random weight totals of .5 to .8 against 1.4 to 2.0 for the
chunks that win: none of them crosses the .2 level for a list, so the 49 four-item lists end with no winner. No list is held by two chunks in pass 1; the tagged chunks keep the list they took.
The count is 49 in every pass of both runs, so recognized is capped at 156 of 205 (.76) with the print's rate and 172 (.84) with fast commit, before any readout error.

## Results (`plateau/`, Wilson 95 percent, structured field: recognized 205/205, noise 20 .972, noise 30 .830)

| run | passes | recognized | order | noise 20 / 30 | distinct chunks | chunks holding >1 list (most) | committed | bar |
|---|---|---|---|---|---|---|---|---|
| A = 0 | 20, not settled (churn 2 to 10) | 10/205 = .049 [.027, .088] | .840 [.805, .870] | .908 / .865 | 61 | 45 (12) | 164 | not met |
| A = 1000 | 7, settled (churn 0 at 5, 6, 7) | 10/205 = .049 [.027, .088] | .874 [.842, .900] | .905 / .858 | 65 | 54 (10) | 172 | not met |

A = 0 stopped at 20 of the 100 passes allowed: the no-winner count (49) and the committed count (156 to 164) do not move, so the cap above holds at any later pass. Seeds 6 and a third
seed were not run, as the brief says. Only the noise-30 line of the bar passes.

## What this shows

The tag and the reset work: no list is held by two chunks in pass 1, a committed chunk is shut and the search moves on, and the first pass tags 156 chunks. What fails is the supply of
chunks that can win. KG14 draws the initial weights from a narrow noise (p about .17 to .3 of the mean); U[0, 2 m_j] lets chunk totals range from 0 to 2 times the mean, and the chunks with
small totals never win, so they never learn and never take a list. The larger chunks win the smaller lists first and hold them. The resets per presentation do not fall (7 to 12 per trial). Inference, not tested: the instar fixed point sums to 1, so a learned chunk's total is 1 while a chunk that has only been reset keeps its random total, which is above 1 for about half of them, and those win first on the next presentation.
