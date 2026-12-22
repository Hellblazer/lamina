# Resonance investigation round 2: results

Diagnostics outside any verdict; none of these runs is a ledger round. Harnesses and modes are in run.sh beside this file. Outputs were under target/inv2/<tag> on the host that ran them and are not kept in the repo. Expectations were written before each run; copies are r5-expectations.md and r3b-expectations.md here.

## 1. G against G.withReadBackGate(0f), presented lists

Seeds 11 and 12, 10 lists each, `store()` at 20000 steps per unit. No expectation was written before the run; the prior from the donor note was that the loop raises nothing.

Layer 6 sum is higher under G in 20 of 20 lists (means 2.16 and 2.09, against .97 and 1.15).

The committed chunk at the end of presentation is higher under G in 11 of 20. The result depends on list length:

- 3 items: G gives .57 to .62. With the read-back removed it stays near .008, so no chunk is chosen.
- 4 and 5 items: G is mostly negative (-.16 to -.40). With the read-back removed the chunk holds at .19 to .93 in 7 of the 9 such lists on seed 12.
- 2 items: about .016 in both arms.

So the loop raises layer 6 everywhere, helps the committed chunk on short lists and hurts it on longer ones. A possible cause, not established: f1 is flat above 1e-5, so every barely positive chunk reads back at full weight. The winner's identity was not recorded.

## 2. GM00 eq forms

The published Psych Rev 107(4):735-767 is paywalled and was not read. The 1999 TR and the in-press preprint (the BU copy GroMye00.pdf is that preprint) both print A2's self term as phi f(u) z_u, with no threshold inside f, and z_u depleted by [u - gamma]+.

Isolated equilibria, section 6, |J| 1 to 4:

| Reading | Equilibrium |
| --- | --- |
| Printed | .33 to .54 (section 7: .61 to .81) |
| Depletion by raw u | .18 to .45 |
| z inside f | .20 to .26 |
| Threshold inside f | bistable: unstable point .15 to .17, stable .30 to .47 |

Simulated with the ARTWORD seat's sim.py plus a switch for the threshold reading: Figs 10, 11A and 12; rho 70, 7, 2 and .7; amplitudes .06 to .36. No combination reproduces the figures:

- Loop on and loop off differ by less than .03 in GRAY in every case.
- Fig 12 shows no window: GREAT wins at every silence when rho is 7 or more, GRAY when rho is 2 or less.
- At rho .7 with the threshold reading, GRAY never passes gamma, so the loop never engages.

## 3. cARTWORD positive control

Expectation, written before the run: with the rival's top-down row cut and the word chunk clamped at 0 or above from the final onset, the word chunk wins. The run refutes it.

- 0 of 28 to 43 list-rival-led trials per cell, across readings D, A and P and onsets 100, 130 and 160, in all four conditions (neither, both, cut only, clamp only).
- With the cut, X4 and X5 still reach about .10 from working memory, and the rival ends at .51 to .58.
- The rival's bottom-up drive (.48 against .42) and the masking on the word chunk (.54 against .09) hold the rival.
- docs/cartword/capability/README.md's account, that items the rival restored itself hold it, is contradicted.
- The harness matches CartwordCapability.run exactly on the same trials.
- Next control: cut the rival's bottom-up feed.

## 4. Not run

ChunkCode is fixed (five singletons, 1-2-3 and 1-4-5) and has no 1-2 chunk. Running this check needs a code change.

## On resonance-donors.md (not edited)

- The "items it restored itself" sentence is refuted by check 3.
- The read-back-removed comparison is now measured; see check 1.
- Grossberg and Kazerounian 2016 is the "Phoneme restoration and empirical coverage..." paper, already in T3. It has not been read for this.

## R2, hand-over positive control in cARTWORD (2026-12-21)

Harness: src/test/.../cartword/CartwordHandoverControl.java, untracked. Output: lab-out/r2/{D,AP}.tsv; expectations, written first:
lab-out/r2/expectations.md. Trials, scoring and rival are CartwordTransferControl's, and its "neither" rows reproduce check 3 exactly (D: 15, 0, 0).

The bottom-up cut zeroes the rival's row of the eq 17 b_J weights at the final onset. The masking removal subtracts the rival's term
g_R |R| (1 + |R and J|) / D_J from the word chunk's m_J, as the exact Euler correction after each step. The formula matches the kernel's m_J
scratch to 1.8e-7.

Onsets 130 and 160, every reading: the word chunk is largest at the horizon in 42 or 43 of 42 or 43 rival-led trials, under the cut alone,
the masking removal alone, and both. The neither condition gives 0. Margins at the horizon are about +1.44 (cut) and +1.0 (masking only),
against -.85 with neither. With masking only, the rival ends near -.34: once the word chunk gets ahead, it masks the rival down.

So the scoring can see a hand-over, and either term alone releases the hold. The expectation that the masking removal alone wins in under
half was wrong. The hold is the masking asymmetry between two chunks at a stable winner-take-all point, which one push in either term
flips; the rival's larger drive does not decide it.

Onset 100 is mixed and is not the case in question: the rival there is often item 1's singleton. D and P win in 47 to 62 of 58 to 65. A
loses wins under the interventions (58 with neither, 2 to 8 at the horizon), because the word chunk's own takeoff depends on that singleton.

## R4, prefix 1-2 against superset 1-2-3 in cARTWORD (2026-12-21)

Harness: src/test/.../cartword/CartwordPrefixSuperset.java, untracked. It swaps ChunkCode's chunk 7 for 1-2 through reflection on the member
array, so src/main is untouched. The 1-2 weights (.15, .1) follow the print's position rule, which is an assumption. Output: lab-out/r4/out.tsv.
Expectations, written first: lab-out/r4/expectations.md. Delays 0 to 200 ms in 2.5 ms steps, no noise, readings D, A and P.

The superset never competes. 1-2 leads at item 3's onset at every delay, already at .55 to .72 when d is 0. 1-2-3 peaks at .046 at most
(reading A, d 0) and is negative from about d 60. Item 3 drives 1-2-3 at weight .05 only.

The lead changes after the onset go to item 3's singleton, never to 1-2-3. Up to d 135 (D), 172.5 (A) or 132.5 (P), the singleton leads
briefly and 1-2 takes the lead back by the horizon (two changes). Past those delays the singleton keeps the lead.

No delay shows a transfer to the superset, which agrees with the null in the capability README. My expectation that 1-2-3 wins at short d
was wrong: two 50 ms items complete the prefix before item 3 can arrive. This arrangement cannot reach GM00's case, where the longer chunk is
primed below a top-down threshold while the shorter one resonates. Reaching it would take larger weights on later items, or a delay inside
the prefix's rise.

## r3b smoke, seed 11 (LoopRaiseArms; expectations in lab-out/r3b/expectations.md, written first)

Ten lists: two of length 2, six of length 3 and two of length 5. Arm G reproduces Engine.readBack exactly (gErr 0 on every step). The table is lab-out/r3b/smoke/arms-11.tsv and the time course is course-11.tsv.

When the committed chunk first crosses .2 (2- and 3-item lists; 5L is at 10 and 15):
- OFF 17.97 to 18.77
- H.1, H.3, H.5: identical to OFF
- OWN 14.81 to 15.44
- LEARNED 12.79 to 14.18
- G 12.65 to 13.82

Values (3-item lists, the six in which the committed chunk wins):
- At 5L: G .57 to .63, LEARNED .61 to .78, OWN .05 to .10, OFF .008.
- At 5L+10: OFF .126 to .150, OWN .091 to .105, G and LEARNED .084 to .096. The order reverses.

On 2-item lists at 5L+10: OFF .533 and .534, OWN .208, G .147 and -.131 (list 3: the committed chunk ranks 3rd).

Findings:
1. The 3-item "gain" is the readout falling inside the ignition window. Read-back moves ignition earlier by 3.3 units (OWN) to 5 units (G), which puts it before 5L. Ten units later, every arm with read-back sits below OFF.
2. The crowd is the learned rows. LEARNED reproduces G's timing and its rest share (rest 1.9 to 3.5 against G's 2.9 to 4.2). The unlearned rows at initial M add little. This refutes the analytic seat's D1 as the source of the flood on this seed.
3. The committed chunk's own row alone (OWN) already moves ignition forward by about 3.3 units.
4. Moving f1's half-maximum to .1, .3 or .5 removes the read-back almost entirely (rest .001 to .003). These arms equal OFF in every number.
5. On the two 5-item lists the committed chunk never crosses .2, in any arm, OFF included. It ends at -.06 to -.19 at 5L+10, where every chunk is negative.
   - Under G and LEARNED, the first chunk to cross holds 4 of the list's items (positions 1235 or 1234) and crosses at 13.0 to 14.3, before item 4's onset at 15. This is the analytic seat's prediction.
   - Under OFF, the same kind of chunk crosses at 18.9 to 20.2.
   - So on seed 11 the 5-item failure is not caused by the read-back. Seed 12 differed in 1b, and R3 will settle the 8-seed picture.
6. List 8 (3 items): a 4-item superset holding all three items (chunk 477) wins in every arm. The committed chunk ranks 412.

Expectations against results:
- Supported: the H arms equal OFF, and the first crosser on 5-item lists under G holds items 1 to 3 and comes before item 4.
- Refuted:
  - OFF's committed chunk is above .2 at +10 (it is .13 to .15).
  - OWN loses the early ignition (it keeps about 3.3 of 5 units).
  - LEARNED looks like OWN (it looks like G).
  - H.1 stays near G.

## R3: seeds 11-18 (GapOne, GateDrain, LoopRaiseSplit), chas lab-m, outputs target/inv2/r3

Not a ledger round. Six-item study field, train(6, seed), as before.

LoopRaiseSplit at 5L, pooled over seeds 11-18 (arm A read-back gate 0, B G, C computeF1(.2) on the test side):

| len | n | A: committed > .2 | B: committed > .2 | B: winner > .2 | A mean c | B mean c |
| --- | --- | --- | --- | --- | --- | --- |
| 2 | 18 | 0 | 0 | 0 | .006 | .016 |
| 3 | 26 | 0 | 21 | 26 | .008 | .318 |
| 4 | 19 | 17 | 0 | 1 | .598 | -.497 |
| 5 | 17 | 7 | 0 | 0 | -.244 | -.302 |

C equals A to four places on every row, as on seeds 11 and 12. The seed 11/12 split holds on every seed: the read-back lifts 3-item lists above .2 and pushes every 4-item list's committed chunk below zero (B rank 1 in 0 of 19; ranks mostly 122-244). 2-item lists stay near zero in both arms at 5L.

GapOne, gated loop (G): own above foreign at end in 131 of 131 cues; own c at end .232-.238 by seed, foreign -.80 to -1.32. Ungated loop: 123 of 131, own .956 against foreign .938-.945. Loop open: 0 of 131 (no change), as designed.

GateDrain: own above foreign at end in all cues for G, G with Z^X held at 1, and G with the read-back gate held at 1, on every seed; z_J held at 1 and the H form give 123 of 131; gates on with the loop open gives 0. Holding Z^X or the read-back gate at 1 moves own c at end by under .002, so the .23 hold is the self-excitation gate z_J, on all eight seeds.

## r3b: seeds 11-18 (LoopRaiseArms), seed 11 from the smoke, 12-18 on hellmini lab-mac-m, outputs target/inv2/r3b

Not a ledger round. gErr is 0 on every row of every seed (arm G matches Engine.readBack). Committed chunk at 5L and at 5L+10, pooled:

| len | n | OFF >.2 at 5L | G | LEARNED | OWN | H.1/.3/.5 | OFF >.2 at +10 | G at +10 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 2 | 18 | 0 | 0 | 0 | 0 | 0 | 14 | 0 |
| 3 | 26 | 0 | 21 | 21 | 0 | 0 | 0 | 0 |
| 4 | 19 | 17 | 0 | 0 | 2 | 17 | 0 | 0 |
| 5 | 17 | 7 | 0 | 0 | 0 | 7 | 6 | 0 |

The seed 11 reading holds across seeds:
- LEARNED reproduces G on every length (3-item: 21 of 26 in both; 4-item: 0 of 19 in both). The rows of the other learned chunks carry the effect, not the unlearned ones.
- H at half-maximum .1, .3 and .5 equals OFF on every row: once f1 has KG14's scale, the read-back is about .002 and does nothing.
- OWN (the committed chunk's own row only) already breaks long lists: 4-item lists drop from 17 of 19 above .2 (OFF) to 2 of 19. On 9 of 19 4-item lists and 10 of 17 5-item lists, a chunk coding the first three items crosses .2 before item 4 starts (firstHolds 123/3, e.g. seed 12 lists 3, 4, 9). So the own row's read-back during the store lifts items 1-3 early, the prefix chunk ignites, and its masking keeps the 4-item chunk from forming. Under G and LEARNED this early crosser appears on 19 of 19 4-item lists.
- 2-item lists: OFF reaches .2 by +10 in 14 of 18; G and LEARNED in 0.
- 3-item lists: G and LEARNED are the only arms that reach .2 at 5L, and every arm is below .2 by +10.

## R5: KG14 hand-over 2x2x2 (ResonantListHandover), qwent lab-4c8g, outputs target/inv2/r5/handover.tsv

Not a ledger round. 17 screen-passed pairs, arm G, delays 0 and 32. Expectations in lab-out/r5/expectations.md, written before any run. PC0 5/5 and PC1 (crossing 25.614, "-, -, L, L") pass. maskErr at most 2.8e-10.

L leads (no .2 floor), count of 17 at +10 / +20 / +40 / +60, and mean first lead held 5 units:

| cell | d = 32 | first lead | d = 0 | first lead |
| --- | --- | --- | --- | --- |
| none | 0 / 0 / 11 / 11 | 24.6 | 6 / 6 / 12 / 10 | 17.9 |
| A | 0 / 0 / 11 / 11 | 24.5 | 6 / 6 / 12 / 10 | 17.9 |
| C | 0 / 0 / 10 / 10 | 24.7 | 6 / 6 / 12 / 10 | 17.3 |
| AC | 0 / 0 / 10 / 10 | 24.7 | 6 / 6 / 12 / 10 | 17.2 |
| B (floor) | 17 / 17 / 17 / 17 | 3.2 | 14 / 14 / 14 / 14 | 2.6 |
| B, no floor | 8 / 17 / 17 / 17 | 10.0 | 6 / 14 / 14 / 14 | 6.7 |
| AB, BC, ABC | 17 / 17 / 17 / 17 | 2.3-3.1 | 14 / 14 / 14 / 14 | 2.5-2.6 |
| PC2 | 17 / 17 / 17 / 17 | 0.2 | 14 / 14 / 14 / 14 | 1.1 |

Against the expectations:
- B alone passes the no-floor rule at d = 32 (17 of 17 by +10), and B without the floor passes it by +20. See the withdrawn reading below: what passes is mostly the floor, in a field where every chunk is negative.
- A alone and C alone are not sufficient (held). A changes nothing measurable; C is not earlier than none, as I predicted it would be, and at +40/+60 it is one pair worse (10 against 11). The C-harmful smoke reading on pair 3 is one pair, not a pattern.
- PC2 passes: 17 of 17 at +10 at d = 32 against the bar of 15.
- At d = 0 no cell passes 90%. The cap is 14 of 17 in every B cell and in PC2: in pairs 13/4, 16/2 and 18/2, L is held at the floor 0 and a third chunk, neither P nor L, holds at .243 (the z_J equilibrium) through +60. The miss at d = 0 is an outsider winning, not P holding.
- Departure from the expectations file: P leads at onset in 16 of 17 at d = 0 here, against the 8 of 17 in the Carpenter review's fact. This scorer has no .2 floor, so the two counts are not the same measure. Not traced further.
- The A correction is first order, as the expectations note; with A changing nothing, the O(dt^2) error does not bear on any reading.

Reading withdrawn (2026-12-21, after the interp seat's rescore). The no-floor lead counts a chunk as leading when it beats the others by 1e-5, so it scores an empty field as a hand-over. In "none" at d = 32, P, L and the top outsider are all below zero at +10 and +20 in 17 of 17 pairs. Medians at +10: P -.253, L -.064, outsider -.045, and the outsider is on top in 17 of 17. B without the floor leaves L at -.050 at +10 and at -.002 at +20 (outsider -.005), and L is above .2 in 0 of 17 at either readout. So removing P's masking moves L by about .014. B's 17 of 17 comes mostly from the floor holding L at zero while every other chunk is negative. B with the floor has L above .2 at +10 in 10 of 17. In the uncut field no chunk is selected for 20 units or more after the final item. The r5c controls below separate the floor from the masking.

## R5 follow-ups (2026-12-21)

The onset count. Rescoring the same R5 rows ("none" cell) with the .2 floor gives P leading at onset in 8 of 17 at d = 0, and 17 of 17 at d = 32. That matches the review's fact exactly, so the floor alone accounts for the 16 against 8. At d = 0, P leads but is below .2 in 8 pairs.

The three d = 0 misses, rerun with item sets printed (seeds 13, 16, 18; cells none, B, PC2; target/inv2/r5o). The values at +60 match the R5 rows to four places. The chunk holding at .243 is in every case a four-item superset of L, made of L's items plus one more:

| pair | P | L | holder at +60 |
| --- | --- | --- | --- |
| 13/4 | 12 {0, 4} | 48 {0, 1, 4} | 188 {0, 1, 2, 4} |
| 16/2 | 22 {1, 5} | 121 {1, 3, 5} | 472 {1, 3, 4, 5} |
| 18/2 | 6 {0, 1} | 51 {0, 1, 4} | 292 {0, 1, 4, 5} |

None of the holders is a prefix of L or P; each contains both, plus an item that is not in L. Sets are item indices, so the run does not show where the extra item would fall in order.

## R4 with conserved weights (r4d at sum .20; r4c at .30 was a misreading, 2026-12-21)

The grossberg theory seat pointed out that R4's 1-2 prefix weights (.15, .10, sum .25) break the print's conservation. Eq 17 p. 455 gives the bottom-up input as (70/|J|) X_i W_iJ Z_i, and the text says the weights "are normalized such that each chunk receives the same total bottom-up weight" (Grossberg and Kazerounian 2011). The printed weights fix the conserved quantity: item chunks have W = .1 at |J| = 1, and the list chunks sum to .30 at |J| = 3, so (70/|J|) sum W = 7 for every printed chunk. A two-item chunk then sums to .20, so R4's .25 gave the prefix 25% more bottom-up input than any printed chunk. My first rerun (r4c) scaled the prefix to .30 because I read the conserved total as sum W alone. That reading contradicts the item chunks, and the r4c run is kept only for comparison. r4d scales the prefix row to .12 and .08 (sum .20, the primacy gradient kept) through the shared weight array (K60). The harness prints the row sum, .250 -> .200, for each reading. Outputs: lab-out/r4d/out.tsv and lab-out/r4c/out.tsv. Expectations for the rescaled run were written before r4c and cover a stronger prefix; r4d was not given expectations of its own.

Delays 0 to 200 ms in 2.5 ms steps, 81 per reading. "First delay 1-2 loses" is the first delay where the leader at the horizon is not 1-2. Every loss is to item 3's singleton.

| reading, prefix sum | 1-2 leads at onset | 1-2 at onset | 1-2 leads at horizon | 1-2-3 leads at onset or horizon | 1-2-3 peak | first delay 1-2 loses |
| --- | --- | --- | --- | --- | --- | --- |
| D, .20 (r4d) | 81 | .463-.617 | 46 | 0 | .019 | 115.0 |
| D, .25 (R4) | 81 | .545-.721 | 55 | 0 | .032 | 137.5 |
| D, .30 (r4c) | 81 | .606-.760 | 65 | 0 | .040 | 162.5 |
| A, .20 | 81 | .471-.675 | 60 | 0 | .028 | 150.0 |
| A, .25 | 81 | .540-.722 | 69 | 0 | .046 | 172.5 |
| A, .30 | 81 | .600-.760 | 76 | 0 | .052 | 190.0 |
| P, .20 | 81 | .460-.603 | 44 | 0 | .016 | 110.0 |
| P, .25 | 81 | .544-.716 | 53 | 0 | .027 | 132.5 |
| P, .30 | 81 | .605-.758 | 63 | 0 | .037 | 157.5 |

R4's null stands at the printed conservation: no delay with a transfer to the superset, and 1-2-3 never above .2. At .20, 1-2 is weaker and gives up the lead to item 3's singleton about 22 ms sooner. 1-2-3's peak moves with the prefix's weight, not against it: it is lowest at .20 (.016 to .028).

## R5 controls (r5c, 2026-12-21)

The same 17 screen-passed pairs as R5, arm G, d = 0 and 32, run at db36bf8 on hellmini. Expectations are in r5c-expectations.md, written before the run. Output: target/inv2/r5c/handover.tsv. "L leads" is R5's no-floor lead (L's best twin beats every chunk outside L by more than 1e-5). "L > .2" counts pairs where L leads and its best twin is above the .2 threshold. "O > .2 top" counts pairs where the top outsider is above .2 and above both L and P. The floor in the floor and foilfloor cells is a clamp at zero used as a control; it is not a term of eq 6.

At d = 32, pairs out of 17 at each readout after onset:

| cell | L > .2 at +5 | +10 | +20 | +40 | +60 | O > .2 top at +10 |
| --- | --- | --- | --- | --- | --- | --- |
| none | 0 | 0 | 0 | 4 | 8 | 0 |
| B | 0 | 10 | 4 | 13 | 13 | 0 |
| B-nofloor | 0 | 0 | 0 | 0 | 12 | 0 |
| floor | 0 | 17 | 0 | 10 | 15 | 0 |
| Bdelay | 5 | 8 | 9 | 15 | 16 | 0 |
| foilfloor | 0 | 0 | 0 | 1 | 3 | 13 |

Medians of L, P and the top outsider O at d = 32:

| cell | onset L / P / O | +5 | +10 | +20 |
| --- | --- | --- | --- | --- |
| none | -.212 / .229 / -.147 | -.136 / -.083 / -.095 | -.064 / -.253 / -.045 | -.006 / -.436 / -.005 |
| floor | same as none | .004 / -.082 / -.095 | .657 / -1.267 / -.754 | .098 / -1.269 / -.538 |
| Bdelay | .005 / .208 / -.260 | -.020 / -.083 / -.202 | -.004 / -.253 / -.101 | .230 / -.864 / -.249 |
| foilfloor | same as none | -.136 / -.083 / .003 | -.701 / -.818 / .623 | -.683 / -1.027 / .223 |

At d = 0, Bdelay equals none in every column of all 17 pairs, as it must. L leads in at most 14 of 17 in every cell there (R5's cap, set by the 4-item holders). L > .2 at +10 is 0 under none, 5 under B and 8 under floor. The floored foil is top and above .2 at +10 in 6 of 17.

P's terms of eq 6 (dc/dt, medians over 17 pairs), with the loop split:

| delay, readout | P's c | decay | self | masking | loop bottom-up | loop off-surround | largest negative |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 32, +2 | .102 | -.013 | .020 | -.010 | .002 | -.075 | off-surround 17/17 |
| 32, +5 | -.083 | .010 | 0 | 0 | .003 | -.061 | off-surround 17/17 |
| 0, +2 | -.111 | .014 | 0 | -.004 | .003 | -.099 | off-surround 10, masking 7 |
| 0, +5 | -1.040 | .130 | 0 | -.263 | .006 | -.102 | masking 9, off-surround 8 |

KG14's own bottom-up and feedforward sums are 0 for P at both readouts.

Against the expectations:
- The floor reproduces B and goes past it: L > .2 at +10 in 17 of 17, against B's 10. B's effect at +10 is the floor, and removing P's masking adds nothing there. The floored L does not hold: it peaks at +10 (median .657) and is under .2 in every pair by +20.
- Bdelay was expected to fade by +10 to +20. It does not. Removing P's masking on L during the delay only brings L to onset at .005 against -.212, and the effect lasts: L > .2 in 9 of 17 at +20 and 15 to 16 of 17 at +40 to +60, against 0, 4 and 8 under none. No cell without a floor gives a later hand-over more often. That expectation is refuted.
- The floor selects whichever chunk gets it. Under foilfloor at d = 32 the foil is top above .2 in 13 of 17 at +10 and +20, and L never leads before +40. L's lead under floor and B comes from the clamp, not from anything particular to L. At d = 0 the floored foil mostly stays at 0 (median .000) and is top in only 6 of 17.
- At d = 32, the loop off-surround drives P below zero, as expected. It is P's largest negative term in 17 of 17 at +2 and +5, and P's self-excitation is .020 at +2 and 0 by +5. At d = 0 the expectation fails in part: P is already below zero at +2 in 9 of 17, and masking from other chunks is P's largest negative term in 7 of 17 at +2 and 9 of 17 at +5 (median -.263 at +5).

The finding: after onset, P falls through the loop off-surround, and no chunk rises above zero until about +40. During that window a clamp at zero decides the leader by itself. P's masking acts mostly before onset: it sets the depth L starts the final item from, and that starting depth sets how often L takes over later. Removing the masking from onset on, with no floor (B-nofloor), gives no earlier hand-over than none: 0 of 17 above .2 at +40 against 4, then 12 against 8 at +60.

## R5 on KG14's clock (r5k, 2026-12-21)

The R5 "none" cell, arm G, the same 17 screen-passed pairs, with the prefix presented at KG14's pace (an item every 1.5 units) against lamina's 5. The production probe fixes the interval at 5, so the runs use a test-side copy of its loop, ProbeClock, with two added settings: the item interval, and the read-back into layer 6 held closed for part of the presentation. Training and the b1 rows are unchanged (made at the 5-unit pace). Expectations are in r5k-expectations.md, written before any run. Arms: (a) 1.5-unit pace, read-back closed from the first item to the end of the last prefix pulse, d = 0 and 32 (chas lab-m); (b) 1.5-unit pace, read-back closed until the final item's onset, d = 32 (chas); (c) reference at the 5-unit pace, read-back closed as in (a), d = 0 and 32 (qwent lab-4c8g). Outputs: target/inv2/r5k/{a,b}/handover.tsv (rows recovered from the chas run's log, since that job was stopped before its fetch), target/inv2/r5k-qw/c (qwent). "L > .2" counts pairs where L leads and its best twin is above .2, as in r5c.

Control. On the one-pair smoke (seed 11, pair 3), ProbeClock at the 5-unit pace with the read-back open equals the production probe in 3 of 3 runs (the screen, and G at d = 0 and 32). The per-seed check over all pairs was not collected: the chas job holding arm (a)'s handover.tsv was stopped after round 2 stopped, and its rows came back only through the log.

L > .2, pairs of 17, by units after the final item's onset:

| run | d | P < .2 at onset | median P at onset | +1.5 | +5 | +10 | +20 | +40 | +60 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| (a) 1.5, closed during prefix | 0 | 17 | .002 | 0 | 0 | 0 | 0 | 11 | 12 |
| (c) 5, closed during prefix | 0 | 17 | .008 | 0 | 6 | 4 | 6 | 13 | 13 |
| r5c none (5, open) | 0 | 9 | .018 | | 6 | 0 | 2 | 6 | 7 |
| (a) 1.5, closed during prefix | 32 | 9 | .143 | 0 | 0 | 0 | 0 | 3 | 10 |
| (b) 1.5, closed to onset | 32 | 13 | .098 | 0 | 0 | 0 | 0 | 2 | 10 |
| (c) 5, closed during prefix | 32 | 0 | .213 | 0 | 0 | 0 | 0 | 3 | 6 |
| r5c none (5, open) | 32 | 0 | .229 | | 0 | 0 | 0 | 4 | 8 |

Median L at d = 0, run (a): .003, .006, .061, .099, .227 at +1.5, +5, +10, +20, +40. L leads with no floor from +1.5 in 14 of 17, over a field near zero.

Winners coding an item that was never presented: none above .2 at d = 0 in (a) or (c). At d = 32 one pair (seed 18, pair 3) has such a winner above .2 in (a) and (c), none in (b). At d = 32 the top chunk codes an unpresented item at some readout in all 17 pairs in every arm, while every chunk is below zero.

The screen rerun at the new pace passes 15 of 17 in (a), 14 of 17 in (b) and 17 of 17 in (c).

Expectations checked:
- d = 0, P below .2 at onset in at least 12 of 17: held, 17 of 17.
- d = 0, L > .2 at +5 in at least 9 of 17: refuted, 0 of 17. L first passes .2 at +40 (11 of 17). This is the written refutation of the arm.
- d = 0, L > .2 at +1.5 in fewer than 5: held, 0.
- d = 0, 1 to 4 pairs with an above-.2 winner coding an unpresented item: refuted, 0.
- d = 32, P about .23 at onset: refuted in part, median .143 at the 1.5-unit pace (.213 at the 5-unit pace).
- d = 32, L > .2 at +10 in at most 4: held, 0.
- Closed to onset changes P at onset by under .01: refuted, .098 against .143.
- The screen keeps at least 14 of 17: held.
- Reference within a few pairs of R5's none: held at d = 32 (3 and 6 against 4 and 8 at +40 and +60); at d = 0 the closed read-back gives more late hand-overs than the open one (13 against 6 at +40).

The finding: KG14's faster pace takes away P's head start but does not speed the hand-over. With no delay, P is near zero when the final item arrives at either pace, and L still needs about 40 units to rise above .2. The faster pace removes the early hand-over at +5 that the 5-unit pace gives in 6 pairs. The hand-over time is set after onset, not by how far P has committed before it. Closing the read-back during the prefix gives more hand-overs by +40 at the 5-unit pace (13 against 6).

## Round 2 stopped (2026-12-22)

No further arms. The circuit under test includes the read-back loop of the ResonantList assembly (RDR-103), whose gain G_X is calibrated, not printed. Round 2 shows that the loop's off-surround drives P down after onset. It did not isolate what keeps L from rising for about 40 units. Either way, the failure belongs to this assembly, and more arms would describe it further without testing a published circuit. KG14's Figs 6 to 8 choose the winner 5 to 9.5 units after the last item's onset (10.96, 9.27 and 9.53, with last items near 1.5, 3 and 4.5). docs/masking-field/kg2014-fig6-8-replication.md records that those figures do not follow from the printed equations: the gains are unprinted, the fitted time constant is near 2 against the printed 4, and a gain re-fit met nothing. A printed-KG14 comparison would therefore measure against figures the printed model does not reproduce. It is not run.

## Corrections after review (2026-12-22)

A review of the r5k reading against the rows and the repo's older records found four things to correct in the sections above.

- "About 40 units" is a readout time. At the 1.5-unit pace no pair has L above .2 at +20 and 11 have it at +40, so L crosses somewhere between 20 and 40 units. At the 5-unit pace with the read-back closed during the prefix, 9 of 17 pairs are above .2 at some readout by +20, and not all hold.
- "The hand-over time is set after onset, not by how far P has committed before it" goes beyond the runs. What they show is that a chosen prefix is not needed for the slow rise. Where P is stronger, at d = 32, L is later, and delay and choice change together there.
- Pairs that fail the screen at the new pace were to be scored apart. Two fail in (a) (15/0, 13/0) and three in (b) (also 13/4). Without them: (a) d = 0, 10 of 15 at +40 and 11 of 15 at +60; (a) d = 32, 3 and 10 of 15; (b), 2 and 9 of 14.
- The KG14 field has been timed outside the stack. docs/masking-field/kg14-scale-learned/results/trials-base-n6.tsv (calibrated gains, KG14's timing, pick at the first chunk above .2, self-gate off) gives a median 7.6, 6.1 and 3.7 units after the last onset for lists of two, three and four items. Two and three items fall inside the figures' 5 to 9.5; four items is picked sooner than Fig 8's 5. None is later than the figures. So the extra time in the stack does not come from the field's gains; it comes from the gate or the stack around the field. The gated field has not been timed alone. The replication record also tried a time constant near 2, which matched the four-item figures' choice times and did not hold across seeds or list lengths.

The read-back in arms (a) and (c) reopens at the end of the last prefix pulse, so before the final onset it is open for 0.5 units plus the delay at the 1.5-unit pace and for 4 plus the delay at the 5-unit pace.
