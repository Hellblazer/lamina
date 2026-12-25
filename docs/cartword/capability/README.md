# cARTWORD capability on the kit (lamina-1eg)

Grossberg & Kazerounian 2011 (G&K, JASA 130(1), 440-460) as ported in RDR-093 reproduces the paper's figures. This record asks a
different question: does the circuit do what the paper says it does, over randomized lists, timings and noise draws, and not
only at the figures' fixed protocol. The tests below were written from the paper's text and RDR-093 before the first scoring
run. Two amendments after that run are listed under Amendments.

Result at the default reading D (the print with OR-8's prose self term; reading A was the default until 2026-12-12, see "The default reading" below), as scored since the audit of 2026-12-12 (lamina-d21,
"Corrections of 2026-12-12, second audit" below). A chunk wins when it leads while the final item resonates (the claim's own reading) and not when it is the largest at 600 ms. Word chunking (W1), restoration under the
paper's deterministic one-fifth noise (W2a-D, with the percept order item 1, the middle item, the final item), no restoration under silence (W2b), the backward effect under deterministic noise (W3-D) and
boundedness (W4a) hold at D and P, and at A with W2a-D at 331 of 350 and W3-D at 194 of 200 pairs (in 19 of 350 trials the final item's percept peaks at 0.495 and never crosses 0.5). W4c (zero input gives no activity) is a regression pin and not a claim about the model: zero
activities with unit gates are a fixed point of every printed term, so a correct circuit passes by construction. Restoration and the backward effect under the paper's own random noise (W2a-R, W3-R; one random feature at a time, each draw held for 0.0025 units since 2026-12-12) do not hold:
31 of 50 and 0 of 25 pairs at D and at P, 29 of 50 and 0 of 25 at A. They are properties of the print: the winner flips when the rival's middle item gets 1e-5 to 1e-4 more of the noise, at every reading and at half the step, and the paper's random noise
differs between those two items by 6e-2 (the finest hold that could be run, 100 times shorter, still leaves 7.5e-3). The circuit commits to a word by 90 to 110 ms, before the final item has risen above noise level; the paper's figures hold the two chunks level to 125 to 135 ms,
which the stated random noise does not do (see "W2a-R and W3-R as properties of the print"). The word chunk's drive of the resonance under silence (W2c) is scored by its deterministic onset boundary: with fixed 50 ms items the word chunk drives the
resonance for a final onset up to 124 ms at D, 102 ms at A and 120 ms at P, against the 100 ms of the paper's Fig 5 (Sec IV C), so the claim holds at all three; the jittered pass proportion this replaces (366 of 400 at D) was the distribution function of the harness's own timing at the model's boundary.
Noise alone makes a chunk and a percept at every reading (W4b), which is outside the paper's claims (it says only that noise gives a small response in the item layer), so it is a measurement and not a miss. One engineered departure (D1, an item signal into the chunks) was tried against the first two;
it did not repair them and it is not the default. Print stays the default of every constructor. Later sections that record counts made before the audit say so; their first-pass counts are kept as they were made, and the W2c rows in them are pass proportions over the harness's jitter, which are not verdicts on the claim. The corrected record of 2026-12-12 ("Corrections of 2026-12-12 (lamina-x0u)" below) gives every verdict again with more trials where the sequential rule asks for them (the 50 of 50 passes stand at 150 of 150).

A second pass (2026-12-10, 915712a) diagnoses the random-noise failures and scores a second departure, D3, a thresholded item signal (item activity counts only above a noise floor). At reading A it meets
the bar under the paper's random noise: restoration 50 of 50 trials and the backward effect 50 of 50 pairs, nothing that passed before failing. At reading P (the parameters exactly as printed) the same D3
fails (restoration 30 of 50 under deterministic noise).

A third pass (2026-12-10, e93615c) gives D3 a sharper signal at reading P (theta 0.04, the threshold, and half-saturation 0.005, chosen on the calibration stream after the whole grid had been seen). At P
it meets the random-noise bar for restoration and the backward effect, both noises, 50 of 50, and reading A is bit-identical. W2c (the word chunk drives the resonance under silence; outside the bar) has a boundary of 114 to 118 ms at P with that D3, past the paper's 100 (the jittered 32 of 50 recorded then is the harness's timing distribution at that boundary), and W4b (noise alone makes no chunk; outside the paper's claims) fails at both
readings. D3 is an option at each reading; print is still the default, and print itself does not meet the random-noise claim.

## Tests in plain words

- W1 (word chunking): a presented word, "1-2-3" or "1-4-5", activates its own chunk over the single-item chunks and over the rival word that shares item 1: the chunk leads while the final item resonates.
- W2a (restoration): the middle item is replaced by noise, and the missing item is perceived, in the order item 1, the middle item, the final item, and the word's chunk leads while the final item resonates. W2a-D uses the paper's deterministic one-fifth noise; W2a-R uses the paper's random per-step noise.
- W2b (no restoration under silence): the middle item is replaced by silence, that item is never perceived, and the items on either side of it are (items 1 and 3; the present half was added 2026-12-12).
- W2c (the word chunk drives the resonance under silence): the middle item is replaced by silence, and the word's chunk is the most active cell while the final item resonates. Scored by the deterministic onset boundary of the final item against the paper's 100 ms (Fig 5), not by a pass proportion over jittered trials (until 2026-12-12 W2c read the largest chunk at 600 ms, and from lamina-x0u to lamina-d21 it was a pass proportion over the harness's own timing).
- W3 (backward effect): two words share a prefix and a noise draw and differ only in the final item, and each restores its own word. W3-D and W3-R are the deterministic and random noise versions.
- W4a (bounded): activity stays within its limits under long random input, including amplified input.
- W4b (noise alone makes no chunk): a 50 ms burst of noise on its own raises no chunk above the chunk threshold. Ours, outside the paper's claims and outside the bar; recorded as a measurement, not a miss.
- W4c (rest): with zero input, every state stays exactly at its start. A regression pin: zero activities with unit gates are a fixed point of every printed term, so it holds by construction and fails only on a term with a constant source.

## What was scored

Three settings (the first two were scored before 2026-12-12, when A was the default and D was not a setting):

| Name | Circuit | Input amplitude |
|---|---|---|
| D | the default since 2026-12-12: `UpperParams.published()` (OR-8 prose self term, Z^L depleted by the raw C^L as eq 19 prints it) | 0.1 (the figures' input axes, as printed) |
| A | reading A, the default before 2026-12-12: `UpperParams.readingA()` (OR-8 prose self term, OR-18 thresholded Z^L drive) | 0.05 (OR-2, fitted at reading A) |
| P | the printed readings: `UpperParams.printed()` | 0.1 (the figures' input axes) |

D is the circuit `new CartwordCircuit(batch)` builds. A is selected explicitly (`CartwordCapability.readingA()`, the setting name "A"; "D" is the default). P is the literal print. Three of the parameters are readings, since the print gives none of them: the time unit (10 ms, fitted, OR-1), the Euler step
(0.0025 units, OR-4) and the gates' start at 1 (OR-3). Everything else is as printed: the five-item, seven-chunk code of G&K (items 1 to 5; singletons plus
"1-2-3" and "1-4-5").

## Declarations

Percept: item i is perceived when C^I_i exceeds 0.5 (eq 4's gamma_I; the "Restored Percept" of each figure). A chunk "wins" (since lamina-d21) when
at some whole ms its C^L is the largest of the seven and above gamma_L = 0.2 while C^I of the final item is above 0.5: it leads while the final item resonates, an event of the first few hundred ms that does not move with the stop time
(`CartwordReadoutHorizonTest`, `CartwordReadoutTimeTest`). Until then W1, W2a and W3 read the largest C^L at 600 ms (the figures' horizon), which measures how long the lead lasts. "The word" is "1-2-3" (chunk 6) or
"1-4-5" (chunk 7).

Trials. Item durations are drawn uniformly from 40 to 60 ms and the gaps between items from 0 to 10 ms (the figures use 50 and 0).
Trial i of a test is drawn from a seed mixed from the test name and i, so a longer run contains the shorter. Words alternate by
trial. Noise is one of two forms, both the paper's: DET, every item at one fifth of the amplitude (the paper's stated equivalent,
OR-5); RANDOM, one randomly chosen feature at full amplitude, which is the paper's own noise (Sec. IV D 1: at each
integration time step one randomly chosen acoustic feature is stimulated). The paper gives no step, and one draw per Euler step
makes the noise intensity a function of dt (the asymmetry it leaves between the chunks has a standard deviation that scales as the
square root of dt). Open reading OR-19: each draw is held for 0.0025 model units, OR-4's step, so at the production dt every step
draws afresh, as the first scoring did, and at a smaller step the integrated variance of the noise is unchanged
(`CartwordCapabilityTest.randomNoiseIntegratedVarianceDoesNotDependOnTheStep`). The first scoring and every record below were made
at dt = 0.0025 and stand. OR-19 is recorded here; the OR list in RDR-093 is not amended.

Statistic. Wilson interval of the pass proportion k/n. Bar: 0.90. PASS when the interval's lower end is at least 0.90, FAIL when
its upper end is below 0.90. Otherwise another round of 50 trials is drawn (25 pairs for W3), up to 400. Looks are at most eight (sixteen
for W3). The first rule used z = 1.96 at every look; that makes the chance of a PASS at a true proportion of 0.90 equal to 0.062 with
rounds of 50 and 0.075 with rounds of 25 pairs, against the 0.025 a 95% interval promises at each side, and the chance of a FAIL 0.096 and 0.127.
Since 2026-12-12 (lamina-x0u) the looks spend alpha by the spending function of `KitSequential` (RDR-101 R12): look k of K takes the
two-sided boundary z_k of the Lan-DeMets recursion at information fraction k/K, which is 5.54 at the first of eight looks, 3.21 at the
third and 2.10 at the last (7.84 at the first of sixteen). The chance of a PASS at 0.90 is then 0.019 and 0.020 and of a FAIL 0.031 and
0.032 (`CartwordCapabilityTest.spendingKeepsTheChanceOfAFalsePassNearItsNominalRate`, 200,000 seeded replicates). A PASS therefore
needs more trials than before: 50 of 50 no longer decides at the first look (the interval at z = 5.54 reaches 0.62), 150 of 150 decides
at the third, and 125 of 125 pairs at the fifth look of W3. W4c is one deterministic run repeated and keeps its fixed interval; the
repeats only show that it held.

| Id | Claim | Citation | Trial and pass rule |
|---|---|---|---|
| W1 | A presented word activates the chunk for that list over its sub-lists (the singletons) and over the rival list that shares item 1. | Sec. IV, Fig 3 p. 448: the singleton chunk for item 1 is most active at first and is masked by the 1-2-3 chunk as items 2 and 3 arrive | "1-2-3" or "1-4-5", jittered. Pass: the word's chunk leads while the final item resonates. |
| W2a | With the middle item replaced by noise, the missing item is restored in working memory and the word chunk wins. | Sec. IV D 1, Fig 6 p. 450: "1-*-3" gives resonant activity 1-2-3, including the excised item 2; Sec. IV D 2, Fig 7 p. 451, the same for "1-*-5" and item 4 | "1-*-3" and "1-*-5", noise DET or RANDOM. Pass: the word's chunk leads while the final item resonates, its middle item is perceived, neither of the rival word's items is perceived (RDR-093's restoration criterion), and item 1, the middle item and the final item are first perceived in that order. |
| W2b | With silence in place of the item, there is no restoration. | Sec. IV C, Fig 5 p. 450: "1-_-3" leaves a break in the resonant activity of items 1 and 3, the silence gap listeners perceive | "1-_-3" and "1-_-5". Pass: the middle item is never perceived and items 1 and 3 (or 5) are. |
| W2c | Under silence the word chunk becomes the most active cell and its feedback drives the resonance of items 1 and 3. | Sec. IV C, Fig 5 p. 450: the 1-2-3 chunk "becomes the most active cell" and, by its larger masking coefficients, still inhibits the singletons despite the missing item; its feedback gives a resonant wave of items 1 and 3 with a break. Fig 5's final item starts at 100 ms. | `CartwordOnsetBoundary`: item 1 for 40, 50 or 60 ms, the final item for 50 ms from an onset scanned from 60 to 160 ms, "1-_-3" and "1-_-5", at dt and dt/2. Pass at an onset: at some whole ms the word's chunk is the largest C^L and above gamma_L while C^I of the final item is above 0.5, and the middle item is never perceived. The claim holds when the boundary (the last onset up to which every onset wins) is past 100 ms. |
| W3 | The final item decides which word is restored for the same prefix and the same noise. | Sec. IV D 2: the correct item is restored entirely by the future context the final item provides; introduction summary: restoration appears only after the final portion of the input has been presented | A pair shares timings and the noise draw and differs in the final item (3 or 5); pair i of the test is drawn from the seed of index i. Pass: both members of the pair restore their own word (the word's chunk leads while the final item resonates, the middle item is perceived, the rival's items are not). Reported: restored item first perceived after the final item's onset. |
| W4a | Activity stays bounded. | Not a printed claim; the shunting form's ceilings, and Sec. IV B (habituation stops perseveration) | 1500 ms of random items, noise segments and amplitude 1, 2, 4 or 10 times the setting's; sometimes all five items at once. Pass: every value finite, activities in [0, 1], C^L in [-1, 1], gates in [0, 1], to 1e-3. |
| W4b | Noise alone makes no chunk. | Ours, not the paper's, and outside its claims. Sec. IV D 1 says only that noise gives a small response in the item layer | A 50 ms noise burst, DET or RANDOM, nothing else. Pass: every C^L stays at or below gamma_L. Reported, not counted as a miss. |
| W4c | No input, no activity. | Ours | 1500 ms of zero input. Pass: every state value is bit-identical to its start. A single deterministic run: the stopping rule repeats it to n = 35 and the interval says nothing beyond "it held". Vacuous as a claim about the model (zero activities with unit gates are a fixed point of every printed term); it pins the code against a constant source. |

Not tested, and why. The list code is G&K's own: five items and two list chunks, so W1 spans two lists, the port's whole lexicon.
The slab layout fixes `ChunkCode.ITEMS` and `CHUNKS` as constants, so a larger lexicon needs a configurable code, which is outside this
record's package-and-docs scope. The paper deliberately leaves out the sub-list chunks "1-2" and "1-4", so "over its sub-lists"
means the singletons here, and the circuit has no super-list. The input amplitude is not jittered: OR-2 was fitted, and its
sensitivity is in RDR-093 (0.0475 and 0.0525 leave 56 of 60 figure quantities).

## Amendments after the first run

`out/baseline.tsv` is the first scoring run. Two things changed after reading it, and both are marked here rather than folded in.
W2b had counted the chunk as a side diagnostic (9 of 50 at A); the paper states it as a claim, so it became W2c. W4b's diagnostics
gained the count of trials with a perceived item. Neither changed a pass or fail already recorded. `out/verdicts.tsv` is the second
run, whose A and P rows reproduce the first run's counts.

## Results

This section is the first rule's record: z = 1.96 at every look, W1, W2a, W2c and W3 reading the largest C^L at 600 ms, W3's pairs seeded from `from / 2 + p`. The corrected record is under "Corrections of 2026-12-12", and the readings of the claims as they are now are under "Corrections of 2026-12-12, second audit". The W2c rows here and in the sections below are pass proportions over the harness's jittered timing: they say how often the draw fell before the model's boundary, and are not verdicts on the paper's claim, which is tested by the onset boundary. The W4b rows are a measurement outside the paper's claims.

`out/verdicts.tsv` holds every row, with the diagnostics. Proportion k/n and Wilson 95% interval.

| Test | A (the default then) | P, printed | A + D1 (D1 added to A) | P + D1 (D1 added to P) |
|---|---|---|---|---|
| W1 word chunk wins | 50/50 [0.93, 1.00] PASS | 50/50 [0.93, 1.00] PASS | 50/50 PASS | 50/50 PASS |
| W2a restoration, noise DET | 50/50 [0.93, 1.00] PASS | 50/50 PASS | 50/50 PASS | 50/50 PASS |
| W2a restoration, noise RANDOM | 17/50 [0.22, 0.48] FAIL | 31/50 [0.48, 0.74] FAIL | 29/50 [0.44, 0.71] FAIL | 26/50 [0.39, 0.65] FAIL |
| W2b silence, no restoration | 50/50 [0.93, 1.00] PASS | 50/50 PASS | 50/50 PASS | 50/50 PASS |
| W2c silence, word chunk wins | 9/50 [0.10, 0.31] FAIL | 39/50 [0.65, 0.87] FAIL | 19/50 [0.26, 0.52] FAIL | 50/50 [0.93, 1.00] PASS |
| W3 backward effect, noise DET | 50/50 pairs [0.93, 1.00] PASS | 50/50 PASS | 50/50 PASS | 50/50 PASS |
| W3 backward effect, noise RANDOM | 0/25 pairs [0.00, 0.13] FAIL | 0/25 [0.00, 0.13] FAIL | 0/25 FAIL | 0/25 FAIL |
| W4a bounded | 50/50 [0.93, 1.00] PASS (worst excursion 0) | 50/50 PASS (worst 7.9e-4) | 50/50 PASS | 50/50 PASS (worst 9.6e-4) |
| W4b noise alone, no chunk | 0/50 [0.00, 0.07] FAIL | 0/50 FAIL | 0/50 FAIL | 0/50 FAIL |
| W4c rest (zero input, no activity) | exact, one run PASS | exact PASS | exact PASS | exact PASS |

Under DET noise all of W2a and W3 hold at every setting, and in W3 no pair shares a winner (0 of 25 in each round): the final item
decides. Restored items are first perceived after the final item's onset in 50 of 50.

### Diagnosis of W2a-R and W3-R

The chunk that leads when the final item starts wins. Among RANDOM-noise W2a trials at A, the leader of chunks 6 and 7 at the final
item's onset is the winner at 600 ms in 38 of 50; at P in 50 of 50. The count of noise draws on items 2 against 4 does not predict
the winner (22 of 50 at A, 30 of 50 at P, the first scoring's diagnostic, which compared the wrong quantity). The lead is a noise bias, but it is the drive the
working memory sends the two chunks that carries it: the sign of 0.1 (X2 - X4) + 0.05 (X3 - X5) at the final item's onset (X the working-memory
activities of items 2 to 5) names the winner in 35 of the 38 trials at A that chunk 6 or 7 wins and in 44 of 50 at P (the harness now reports it;
over the 100 declared trials 0 to 99, 74 of the 80 at A and 88 of 100 at P). Under DET noise the two chunks
are exactly tied at the final onset and the final item breaks the tie. In the trace of one RANDOM trial at A (seed 1) chunk 7 leads
0.184 to 0.142 at 100 ms, the final item "3" starts at 98 ms, and chunk 7 reaches 0.72 at 120 ms while item 3 (X_3) has reached only
0.0095: the chunks lock in within about 20 ms of a small lead, the item cells integrate over about 100 ms, so the final item arrives
too slowly to overturn the lock. W3 pairs share the noise draw, hence the lead, hence the winner: 16 of 25 pairs share a winner at
A, 25 of 25 at P, and no pair restores both words. RDR-093 found the same on the figures' own timing (11 of 20 and 8 of 20 seeds at
reading A). The figures close only under DET noise, where the tie is exact; the claim "restored by the final item alone" holds on a
knife edge of exact symmetry.

### W2c

First-record account, superseded: at A the word chunk won under silence only when the final item started at or before 100 ms (latest win 100 ms, earliest loss 101) and at P near 120 ms, and the draw of final onsets from 80 to 140 ms made most of the A failures silences longer than the figure's. The
pass proportion of that draw is the distribution function of the harness's own timing (the final onset is d1 + g1 + d2 + g2, d in 40 to 60 ms and g in 0 to 10 ms) at the model's boundary: at D 366 of 400 is P(onset at most 123 ms) = 0.914. The claim is tested by the boundary itself (see
"W2c, the onset boundary" below), where it holds at D, A and P.

### W4b

A 50 ms noise burst alone raises chunks 6 and 7 to 0.84 at A and 0.76 at P, and at A some item reaches the percept threshold in 50 of 50
trials (item 1, 0.57 at 340 ms, in a DET trace), because chunks 6 and 7 both contain item 1 and feed it back. Whether a noise burst should
leave the chunks silent is not a claim the paper makes, so this is a measurement of the circuit and not a miss. The zero-input case (W4c) is exact by construction: zero activities with unit gates are a fixed point of every printed term.

### Model properties (audit of 2026-12-12)

W2a-R and W3-R, W2c and W4b were traced to their mechanisms. Each is a property of the printed model and its readings, not of the port:
the kit's eq 17 (the chunk drive, at readings A and P), eq 19 (the habituative gate Z^L) and eq 13 (the item top-down term)
were compared with a hand evaluation of the printed forms in double precision, and the largest difference in dC/dt, dZ^L/dt and dY/dt
is 1.2e-5, 2.4e-5 and 1.2e-5. No scored verdict changes with the account below.

W2a-R and W3-R. Chunks 6 and 7 start from a symmetric state, and the shared item 1 and the competition between them amplify any
asymmetry in what the items send them, down to a relative 1e-6; the first chunk to lead keeps the lead. Under DET noise the two chunks
see bit-identical arithmetic, so the final item breaks an exact tie, which is why DET passes. Give the DET noise a relative bias of
1e-6 toward the rival word's middle item and restoration at A falls to 43 of 50 (P 47 of 50); at 1e-4 it falls to 2 of 50 (P 0 of 50), the rival
winning 48 of 50 (P 50 of 50). The random noise leaves an asymmetry in the chunk drive with a standard deviation of 3.2e-4 at the production step. The chunk largest at 600 ms over the 100 declared
trials at A is the word's chunk in 28, the rival's chunk in 52 and a singleton in 20 (the readout of the first record). All 20 singletons are singletons of the rival word's items (items 4 and 5 for "1-2-3", items 2 and 3 for "1-4-5"), which take over the lead at about 485 ms after the word chunk led from 150 to 400 ms with the middle item restored; they are not the final item's singleton masking its own word, as an earlier version of this paragraph said. Read as the claim reads it (the word's chunk leads while the final item resonates) the counts are 48 word and 52 rival at A, a coin flip like D (51 and 49) and P (51 and 49) (`out/noise-winners.tsv`). Printing eq 17's masking sum over every K (the print, in place of OR-7's K != J) is
worse: 0 of 100 restored at A and at P. The step of the harness's noise was not the cause. With one draw per Euler step the count restored
at A over 100 trials ran 28, 35, 33, 38 and 37 across dt from 0.0025 down to dt/16, as the asymmetry's standard deviation fell from
3.22e-4 to 0.96e-4; with each draw held for OR-19's 0.0025 units it is 28, 27 and 28 at dt, dt/2 and dt/4 (P 51, 50, 50), and W3-R is 0 of 25 pairs at every step.

W2c. The word chunk drives the resonance under silence only while the final item starts early enough, and the limit is past the paper's 100 ms. Deterministic, at fixed 50 ms items, the word chunk wins
for a final onset up to 102 ms at A (the scan's first loss is 103) and the final item's singleton 1 from 104 ms; at P the word chunk wins up to 120 ms (first loss 121) and singleton 3 from 122; at D it wins up to 124 ms (first loss 125). The boundaries are in `out/w2c-boundary.tsv`. The word chunk takes off near 140 ms. At a C^L_6 of about 0.7 eq 19's mu C^2 term depletes the chunk's gate Z^L_6 from 1 to 0.05 in about 50 ms,
and a second race at 320 to 400 ms decides (chunk 6 with b 0.16 and self term 0.02 against singleton 3 with b 0.46). At A with the onset at 102 ms,
chunk 6 is 0.257 and singleton 3 is 0.143 at 360 ms; with the onset at 104 ms they are 0.143 and 0.327. The singleton then habituates and singleton 1, whose gate has
recovered to 0.33, wins at 600 ms. Holding Z^L of chunks 6 and 7 at 1 makes the word chunk win at every onset from 60 to 150 ms at both
readings; holding Z^L_3 at 1 gives singleton 3 the win, and holding Z^XL at 1 gives singleton 1.

W4b. A burst of noise with no item makes a chunk and a percept. In the deterministic burst at A every item activity X becomes equal, about 0.1 by 300 ms,
through the loop between Y and X and the item input C^I. Chunks 6 and 7 rise to 0.356, because a size-3 chunk gets the same bottom-up sum as a singleton
(7 X) and three times the self term, and their top-down signal through the shared item 1 is three times that of the other items, which opens the percept
there (C^I_1 0.567). With the top-down of chunks 6 and 7 both cut, C^I peaks at 0.182 and the chunks still rise to 0.344: the percept comes from the
feedback, the chunks from the bottom-up. Cutting only chunk 6's top-down splits the chunks 0.69 and 0.39 and no item is perceived. In the random burst
(seed 1, A) one chunk locks in: C^L_6 reaches 0.834 and items 1, 2 and 3 are perceived (0.51), the whole word of the chunk that won; cutting chunk 6's top-down leaves no percept.
So the deterministic burst opens the percept through the shared item 1, and the random burst restores the whole word of the chunk that locked in.

The harness changes of the same audit. The random noise is held for OR-19 (above); the W2a diagnostic compares the weighted drive in place of the draw
counts; and the W4a bounds check reads the current buffer of each module, where it had read the buffer captured before the run, which the integrator
swaps every step. The scores were run again at A and P on the changed harness (`out/recheck-ap.tsv`): every k, n, interval and verdict of `out/verdicts.tsv` at A and P is reproduced,
including W4a's worst excursions (0 at A, 7.85e-4 at P). Only the diagnostic column of the W2a random rows differs, as above.

## Departures (RDR-100)

One departure was tried. It sits behind `Departures` (`CartwordCircuit(batch, lp, up, gp, Departures)`); `Departures.PRINT` is the
default of every other constructor and `CartwordBitIdentityTest` pins it bit for bit.

D1, the item signal. Eq 17 sends X_i to the chunks as the identity. D1 sends 0.4 f(X_i) Z^XL_i with f(w) = w^2 / (0.04 + w^2), the
Hill form of f1, f2 and g. Motivation from the diagnosis: item activity left by noise should count for less than a presented item, so
a small lead formed during the noise carries less into the chunks. The half-saturation 0.2^2 is the item activity scale of Fig 3,
and 0.4 equalizes f(0.2) with the printed drive at X = 0.2. One value was tried, with no sweep.

Outcome: D1 does not repair W2a-R or W3-R (A: 17/50 to 29/50 [0.44, 0.71], P: 31/50 to 26/50, W3 0/25 in both). The leader at the final
onset still decided the winner in 50 of 50 trials, so the lock-in happens before the item signal can matter. It leaves W1, W2a-D, W2b,
W3-D, W4a and W4c as they were. It moves W2c at A from 9/50 to 19/50 (still FAIL) and at P to 50/50 (PASS), an effect nobody designed for
and which this record does not claim. D1 is not adopted: print stays the default, the code stays as the record of the attempt.

No fix was tried for W2c or W4b. W2c's claim holds at the paper's timing and up to the boundary, which is past 100 ms at every reading ("W2c, the onset boundary"); W4b is not the paper's claim, and a
fix would add a noise-against-silence mechanism the paper does not have. A second fix for W2a-R and W3-R would have to act on the
chunk competition's speed or tie handling (the lock-in), which is a change to eq 17's dynamics, and the one attempt allowed here is spent.

## Verdict, first pass

On the kit at the printed setting, cARTWORD chunks words reliably, restores a masked item from later context only when the noise leaves
the competing chunks exactly tied (the paper's one-fifth equivalent), does not restore under silence, and stays bounded. Under the paper's
own random noise the final item does not decide the word. That claim is not met at either setting, with or without D1.

## Corrections of 2026-12-12 (lamina-x0u)

A readout audit found three defects in this harness. Each is corrected in the code. The first record above is kept as it was made; the
corrected record is `out/verdicts-corrected.tsv` (A, P, A+D1, P+D1) and `out/verdicts-d3-corrected.tsv` (A+D3:0.03, P+D3:0.03, P+D3:0.04:h0.005),
the declared stream rerun under the corrected harness (about 20 s per file on the laptop).

W3 pair seeds. Pair p of a round was drawn from `seedFor("W3" + noise, from / 2 + p)`, but a round of 25 pairs advances `from` by 25, so round 2 drew
seeds 12 to 36 and repeated 13 of round 1's 25 pairs. The recorded 50 of 50 W3 PASS rows rested on 37 different pairs (Wilson lower end 0.906, not
0.929). Pairs are now drawn from `from + p`; `CartwordCapabilityTest.w3RoundsHoldDifferentPairs` checks that two rounds hold 50 different pairs. Round 1 is
unchanged, so every W3 row that stopped at 25 pairs stands.

W2c and W2b readouts. The paper (Sec. IV C) has the 1-2-3 chunk become the most active cell, and its feedback drives a resonance of items 1 and 3 with a
break. W2c read the largest C^L at 600 ms instead, which measures how long the chunk's lead lasts and so depends on the stop time. It now passes a trial
when the word's chunk is the largest C^L and above gamma_L at some whole ms at which C^I of the final item is above 0.5, and the middle item is never
perceived. W2b gained its present half beside the absent one: items 1 and 3 (5) are perceived. Counts on the first 50 trials of the declared stream:

| W2c, first 50 trials | A | P | A+D1 | P+D1 | A+D3:0.03 | P+D3:0.03 | P+D3:0.04:h0.005 |
|---|---|---|---|---|---|---|---|
| old reading (largest C^L at 600 ms) | 9 | 39 | 19 | 50 | 50 | 50 | 32 |
| new reading | 9 | 39 | 20 | 50 | 50 | 50 | 32 |

Only A+D1 moves, 19 to 20 of 50, still FAIL. W2b's present half holds in 50 of 50 at every setting. In the trials the chunk loses (A, P, A+D1) it wins and
re-excites item 1, then is spent before the final item resonates, which is what the old count also saw.

Looks that spend alpha. See Statistic above for the rule and its error rates. Rescored from the recorded counts alone (`CartwordCapabilityRescore`, `out/rescored-counts.tsv`,
108 rows): 33 PASS rows recorded at 50 of 50 (W1, W2a, W4a) are not decided at their first look and need the third; the two P+D3:0.03 W3 FAIL rows
at 14 and 15 of 25 pairs are undecided at that look (their intervals at z = 7.84 reach above 0.90); the 29 FAIL rows decided at a single look stand; the 11 W4c rows
are unchanged; 33 rows are left to the corrected run (32 of W2b, W2c and W3, which changed their measure, and one W4a row of 99 of 100 whose per-round counts are not kept). The corrected run then draws the further rounds
the new rule asks for. All 70 verdicts of the first record come out the same, PASS or FAIL; the counts differ because more trials were drawn:

- every PASS row that stopped at 50 of 50 now stops at 150 of 150 (W1, W2a-D, W2b, W4a at A) or 125 of 125 pairs (W3-D) at an interval of [0.936, 1.000] or [0.910, 1.000];
- W2c at P is 257 of 300 [0.803, 0.898] FAIL, decided at the sixth look, where the first rule decided 39 of 50 FAIL at the first;
- W4a is no longer 50 of 50 at the printed readings: 149 of 150 at P, 147 of 150 [0.902, 0.996] at P+D1, 149 of 150 at P+D3:0.03 and 148 of 150 at P+D3:0.04:h0.005 (the excursion bound is 1e-3,
  and the first rule's 50 trials at P+D1 had a worst excursion of 9.6e-4). All PASS, the P+D1 lower end only just above the bar;
- W2a-D under P+D3:0.03 is 30 of 50 FAIL as before; W3 under P+D3:0.03 is 32 and 30 of 50 pairs FAIL (14 and 15 of 25 before).

The kit's older rules in `docs/laminart/capability` had the same defect and are corrected alike; see its README.

## Corrections of 2026-12-12, second audit (lamina-d21)

Two audits of the harness and the readings found four defects in how the claims were read, and one claim that is not the paper's. No circuit or kit code changed; the harness, its tests and these records did.
Every file named below is in `out/` and was produced by `run-d21.sh` (one `lab-remote` run, `lab-m`).

### Readout of W1, W2a and W3

W1, W2a and W3 read the largest C^L at 600 ms. W2c had been moved to the paper's reading in lamina-x0u and these three had not. The claim is that the word's chunk is the most active cell while the final item resonates
(Sec. IV C and D); the largest C^L at the stop time measures how long the lead lasts. They now use the reading W2c has: at some whole ms the word's chunk is the largest C^L and above gamma_L while C^I of the final item is above 0.5. The same trials, the same rule (rounds of 50, 25 pairs for W3, alpha spent
across the looks), counted both ways (`out/readout-rescore.tsv`, `CartwordCapabilityReadout`; the end-of-run rows reproduce the earlier records' counts, which `CartwordCapabilityTest.theReadoutRescoreFollowsFromItsCountsAndItsEndRowsAreTheEarlierRecords` checks):

| Test | D, end of run | D, event | A, end of run | A, event | P, end of run | P, event |
|---|---|---|---|---|---|---|
| W1 | 150/150 PASS | 150/150 PASS | 150/150 PASS | 150/150 PASS | 150/150 PASS | 150/150 PASS |
| W2a-D | 150/150 PASS | 150/150 PASS | 150/150 PASS | 331/350 [0.912, 0.967] PASS | 150/150 PASS | 150/150 PASS |
| W2a-R | 31/50 [0.271, 0.877] FAIL | 31/50 FAIL | 17/50 [0.102, 0.699] FAIL | 29/50 [0.244, 0.856] FAIL | 31/50 FAIL | 31/50 FAIL |
| W3-D | 125/125 [0.910, 1.000] PASS | 125/125 PASS | 125/125 PASS | 194/200 [0.913, 0.990] pairs PASS | 125/125 PASS | 125/125 PASS |
| W3-R | 0/25 [0.000, 0.711] FAIL | 0/25 FAIL | 0/25 FAIL | 0/25 FAIL | 0/25 FAIL | 0/25 FAIL |

No verdict changes. At A, W2a-D and W3-D lose trials: in 19 of 350 W2a-D trials the word's chunk wins but the final item is never perceived (its percept peaks at 0.495, under the 0.5 threshold), so the chunk never leads while the final item resonates; the intervals still clear 0.90. At A the 100 declared W2a-R trials count 48 for the word
under the event reading, against 28 under the end-of-run reading: 20 trials had the word chunk lead from 150 to 400 ms with the middle item restored, and a singleton of the rival word's items take over at about 485 ms (`out/noise-winners.tsv`). With the event reading A is a coin flip (48 word, 52 rival) like D (51, 49) and P (51, 49). The event does not move with the stop time: `CartwordReadoutHorizonTest` counts the same trials at 500, 600 and 700 ms for all five claims at D, A and P,
and shows as a control that the end-of-run reading counts differently at 400 and 600 ms at A.

### Percept order in W2a

A restored trial must perceive item 1, then the middle item, then the final item (`CartwordCapability.perceivedInOrder`, first crossings of 0.5 strictly increasing). It is part of the W2a rule since lamina-d21. It never changes a count in the declared streams: every restored trial of the first 100 of each stream, at D, A and P, is in order
(`CartwordCapabilityTest.everyRestoredTrialPerceivesItem1ThenTheMiddleThenTheFinalItem`, over 400 restorations), and the W2a rows with and without it are the same in `out/readout-rescore.tsv`.

### W2c, the onset boundary

Silence replaces the middle item, "1-_-3" or "1-_-5". Item 1 is on for 40, 50 or 60 ms, the final item for 50 ms, and the final item's onset is scanned from 60 to 160 ms in whole ms, at dt and dt/2 (`CartwordOnsetBoundary`, `out/w2c-boundary.tsv`, 96 rows). An onset wins when the word's chunk is the largest and above gamma_L at some ms while C^I of the final item exceeds 0.5 and the middle item is never perceived. The
boundary is the last onset up to which every onset wins. The paper's Fig 5 has the final item at 100 ms (item 1 at 0 to 50 ms, silence to 100 ms), and the claim holds when the boundary is past 100 ms. Item 1 for 50 ms, both words, dt and dt/2 give the same boundary:

| Setting | Boundary (item 1 for 40, 50, 60 ms) | First loss at 50 ms | Margin over 100 ms | Claim |
|---|---|---|---|---|
| D, the default | 124, 124, 124 ms | 125 | 24 | holds |
| A | 101, 102, 103 | 103 | 2 | holds |
| P | 120, 120, 119 | 121 | 20 | holds |
| A + D1 | 108, 109, 109 | 110 | 9 | holds |
| P + D1 | 151, 150, 149 | 151 | 50 | holds |
| A + D3:0.03 | at least 160 (the end of the scan) | none | 60 or more | holds |
| P + D3:0.03 | at least 160 | none | 60 or more | holds |
| P + D3:0.04:h0.005 | 114, 117, 118 | 118 | 17 | holds |

The jittered W2c this replaces was the harness's own timing at the boundary: at D every declared trial of 400 with a final onset of 122 ms or less passes, every one of 125 ms or more fails, and 123 and 124 ms are mixed; 366 of 400 is 0.915, the jitter's P(onset at most 123 ms) = 0.914. The earlier
record's "latest win and earliest loss 121 to 123 ms" were single rounds' extremes; over 400 trials the latest win is 124 and the earliest loss 123 ms, and the fixed-duration boundary is 124. The record of W2c at D as 366 of 400 undecided is not a verdict on the claim. The margin at A is 2 ms (1 ms with a 40 ms first item): the claim holds there narrowly.

### W2a-R and W3-R as properties of the print

W2a-R and W3-R fail at every reading and every step. The failure is in the printed circuit's response to an asymmetry the paper's own random noise makes and its figures cannot have contained; it is not a harness effect. Measurements (`CartwordNoiseAsymmetry`, tests in `CartwordNoiseAsymmetryTest`):

- Threshold. At the figures' timing with the deterministic one-fifth noise, give the rival word's middle item (item 4) a relative excess eps of the noise input (`out/noise-eps.tsv`). The word's chunk wins below a flip and chunk 7 above it, at every eps of a 20-per-decade grid: the flip is at 3.2e-5 (D), 3.5e-5 (A) and 2.2e-5 (P) at the production step, and at 1.4e-5, 2.2e-5 and 5.6e-5 at dt/2, so
  between 1e-5 and 1e-4 at all six. At eps 1e-4 the chunk difference C6 - C7 at 130 ms is -0.227 at D.
- Precision. The double-precision probe (`docs/cartword/probe/cartword_probe.py` through `noise_eps_fp64.py`, `out/noise-eps-fp64.tsv`, reading D) gives the same response: C6 - C7 at 100 ms -7.6e-4 against the kit's -7.1e-4 at eps 1e-4, at 130 ms -0.243 against -0.227, and -0.643 against -0.641 at 1e-3; the winner flips between 1e-5 and 2e-5 in double precision.
- The noise's own asymmetry. With each random draw held for `hold` units, the relative difference between what items 2 and 4 are sent has a root mean square of sqrt(10 / draws): 6.3e-2 at the production hold of 0.0025, 2.2e-2 at 0.00025 and 7.5e-3 at 0.000025 (`out/noise-hold.tsv`, measured, against the predicted 7.1e-2, 2.2e-2 and 7.1e-3). That is 600 times, 220 times and 75 times the eps of 1e-4 that
  flips every trial. The word chunk is the largest at 600 ms in 47, 57 and 27 of 100, 100 and 50 trials at D (A 49, 54, 29; P 46, 57, 27), and at the median the chunks differ by 0.58 to 0.78 at 120 ms at every hold and reading. Reaching the flip would take a hold of about 5e-10 units, which no step does.
- Growth. The difference C6 - C7 grows about tenfold every 7 to 8 ms from 70 ms: at D, over the 100 declared trials, its median is 4.2e-5 at 70 ms, 1.4e-3 at 80, 2.5e-2 at 90, 0.28 at 100 and 0.67 at 110 ms (A 1.0e-5, 1.2e-4, 2.8e-3, 5.4e-2, 0.53; P within 20% of D; `out/noise-growth.tsv`). The circuit commits by 90 to 110 ms. The final item's working-memory activity
  is at noise level then (median X 2e-3 at 90 ms and 4e-3 at 100 ms, over trials whose final onset is 80 to 140 ms), and the earlier measurement of `CartwordCapabilityLockin` stands: it first passes 0.1 74 to 93 ms after its onset.
- The stimulus is not ambiguous. Both words share item 1, so "1-noise" is the same for both; the final item (3 only in "1-2-3", 5 only in "1-4-5") carries the context, and the paper says the restoration is entirely due to the future context the final item provides (Sec IV D 2, T3 78d0b1ff). The noise is uniform over five features, the weights are position-symmetric, the timings are shared, and the harness delivers the final item at full amplitude. The claim is well
  specified; the circuit commits 10 to 30 ms before the cue reaches the chunks, and the coin flip is a model miss.
- The figures. The digitized Figs 6 and 7 are mirror images (`out/fig67-mirror.tsv`, `docs/cartword/data`): Fig 6's X of items 2, 3 and 4-5 against Fig 7's X of items 4, 5 and 2-3 differ by at most 2.7e-3, 1.4e-3 and 1.3e-3 (1.9%, 1.3% and 1.6% of the pair's peak; the digitizing sigma is 1.2e-3 and 8.8e-4), and C^I of items 2 and 3 against 4 and 5 by at most 8.2e-3 and 5.5e-3 (1.4% and 0.9%). In the kit, two independent runs of the paper's random noise
  (200 pairs, one run of each word) differ by 37% to 83% of the peak at the median (A and D). Restricted to the pairs in which each run's own word won, which is the figures' case (45 of 200 pairs), the gap is 0.9% to 2.9% for X and 2.6% to 5.5% for C^I, and the same noise stream mapped onto the mirror items gives a mirror image to 1e-7. So the X mirror alone does not separate the figures from a lucky pair of random runs, and the C^I mirror
  is two to four times tighter than such a pair. The chunk traces separate them. In the digitized Figs 5, 6 and 7 chunk 6 is hidden under chunk 7 up to 128, 129 and 129 ms and appears at 129 or 130 ms (Fig 6: 0.275 against 0.231 at 130 ms; Fig 7 mirrors it with chunk 7 ahead, 0.250 against 0.206). In the kit under the paper's random noise the median |C6 - C7| at 120 ms is 0.66 (D), 0.78 (A) and 0.60 (P) and its 10th percentile 0.65, 0.77 and 0.60,
  so nine runs in ten have the chunks apart by more than half their range 10 ms before the figures show any gap. The figures were produced with symmetric noise, which one random feature per step cannot give.

The deterministic one-fifth noise is symmetric by construction, which is why W2a-D and W3-D pass: chunks 6 and 7 see bit-identical arithmetic and the final item breaks an exact tie. The paper's "equivalent" holds for the figures and for W2a-D, not for the random noise it is said to stand for.

### W4b and W4c

W4b (noise alone makes no chunk) was in the record as a miss. It is not the paper's claim: Sec IV D 1 says only that noise gives a small response in the item layer. It stays in the harness as a measurement (a burst raises chunks 6 and 7 to 0.76 to 0.84, and at A and P some item reaches the percept threshold in 25 to 50 of 50 trials) and is off the miss list.
W4c is vacuous as a claim about the model, as the second audit found: zero activities with unit gates are a fixed point of every printed term. It is kept as a regression pin against a term with a constant source, and the README no longer counts it with the claims. No meaningful non-vacuous version was found: a return to rest after a stimulus depends on the habituative gates' recovery (time constant 100 units) and on the chunk layer's persistence, which are new claims the paper does not make.

## The default reading (2026-12-12, lamina-50b)

The default moved from reading A to the print with OR-8's prose self term (D). Reading A is `UpperParams.readingA()` with
`CartwordProtocol.READING_A_AMPLITUDE`, selectable and bit-identical to what it was.

Why. Reading A took three readings off the print: OR-2 (pulse amplitude 0.05, where the figures' axes plot 0.1), OR-8 (the prose's self term
|J| f2(C) Z, where the equation on p. 454 prints f2(C Z)) and OR-18 (Z^L depleted by [C - gamma_L]+, where eq 19 prints the raw C). OR-2 and OR-18 were
chosen because the digitized figure quantities want them (163 gated quantities, selected on the same figures they are judged by), and a
reading fitted to digitized figures is not a way to choose a default (RDR-100, decision 3). OR-8 rests on the paper's own prose and stays.
Revised 2026-12-12 (lamina-d21). The reason first given here, that scored against the paper's claims the two fitted readings do worse than the print, does not stand. It cited A's W2a-R 17 of 50 and
W2c 9 of 50 against D's 31 of 50 and 366 of 400. A's 17 of 50 was the end-of-run readout: read as the claim reads it (the word chunk leads while the final item resonates) A is 29 of 50 at 50 trials and 48 of 100 in the declared 100-trial
probe, against D's 31 of 50 and 51 of 100, a coin flip at all three readings and the same property of the print ("W2a-R and W3-R as properties of the print" above). A's 9 of 50 for W2c was the jitter's distribution function at A's boundary: A's boundary is 102 ms against D's 124 and P's 120, and the paper's claim, a boundary past 100 ms, holds at all three
(A by 2 ms). Nothing that passes at A fails at D, and W2a-D at A is 331 of 350 against D's 150 of 150, but the margin is the one the audit found in the readout and the boundary, not a pair of failed claims. D stays the default on RDR-100 decision 3 alone: A's OR-2 and OR-18 were selected on the same digitized figures the readings are judged by, and a reading fitted to digitized figures is not a way to choose a default.

D is `new CartwordCircuit(batch)` at amplitude 0.1: the print's constants and input, OR-6 and OR-7 as before (flipping either to its printed form
gives W1 0 of 50), OR-8's prose self term, and eq 19's raw drive. The digitized-figure tests (`CartwordProbeTest`, `CartwordFig3Test`,
`CartwordFigs567Test`, `CartwordFidelityTest`) still run at reading A, the reading they were fitted to; the oracle and the equations of
`CartwordFidelityTest` check D as well (`defaultReadingMatchesItsEquations`, `oracleMatchesProductionAtTheDefaultReading`), and
`CartwordBitIdentityTest` pins D's trajectory next to A's and the print's.

The table is the record of lamina-x0u, the end-of-run readout for W1, W2a and W3; the event readout's counts are under "Corrections of 2026-12-12, second audit". Scored at the default under the corrected harness, the declared stream (`out/verdicts-default.tsv`; A and P rows are `out/verdicts-corrected.tsv`):

| Test | D, the default | A | P |
|---|---|---|---|
| W1 word chunk wins | 150/150 PASS | 150/150 PASS | 150/150 PASS |
| W2a restoration, noise DET | 150/150 PASS | 150/150 PASS | 150/150 PASS |
| W2a restoration, noise RANDOM | 31/50 FAIL | 17/50 FAIL | 31/50 FAIL |
| W2b silence, no restoration | 150/150 PASS | 150/150 PASS | 150/150 PASS |
| W2c silence, word chunk wins (outside the bar; the jittered pass proportion, not a verdict on the claim: the claim holds at all three, boundaries 124, 102 and 120 ms) | 366/400 [0.881, 0.940] undecided at the cap | 9/50 FAIL | 257/300 FAIL |
| W3 backward effect, noise DET | 125/125 pairs PASS | 125/125 PASS | 125/125 PASS |
| W3 backward effect, noise RANDOM | 0/25 pairs FAIL | 0/25 FAIL | 0/25 FAIL |
| W4a bounded | 149/150 PASS | 150/150 PASS | 149/150 PASS |
| W4b noise alone, no chunk (outside the paper's claims and the bar; a measurement) | 0/50 FAIL | 0/50 FAIL | 0/50 FAIL |
| W4c rest | 35/35 exact PASS | 35/35 PASS | 35/35 PASS |

The default meets the deterministic-noise claims and fails the random-noise ones, as A did. The random-noise failures are the symmetric lock-in of the
second pass's diagnosis and are not a property of the readings: W3-R at 0 of 25 pairs is the same at all three, and W2a-R at D is P's count. W2c at D is a
silence-length effect (the final item's onset decides: the latest win over the 400 trials is at 124 ms and the earliest loss at 123 ms, and the fixed-duration boundary is 124 ms), and the jitter's distribution function at that boundary is the 0.915 the cap of 400 trials ends undecided, its interval
straddling the 0.90 bar; it says nothing against the claim. W4b fails for the same reason it did at A and P: a noise burst on its own makes a chunk and a percept, which the paper does not claim it should not. The D3 and D1 departures were scored at A and P and
are not rerun at D.

## Files and reproduction

- `src/test/java/com/hellblazer/lamina/cortical/cartword/CartwordCapability.java`: the harness (declarations as code, sequential Wilson scoring, one `main`).
- `CartwordCapabilityTrace.java` (same package): per-20-ms traces for the diagnoses above.
- `CartwordCapabilityTest.java` (same package): the instrument, D1 not vacuous, one round of W1/W2a-D/W2b/W4c at the default and at reading A, the recorded verdicts re-derived from their counts, and (lamina-x0u) the W3 seeds, the W2c and W2b readouts, the looks' boundaries, the false-verdict rates by simulation, and the corrected record.
- `CartwordCapabilityRescore.java` (same package): the first rule's rows rescored from their counts, `out/rescored-counts.tsv`.
- `src/main/java/com/hellblazer/lamina/cortical/cartword/Departures.java`, and the departure constructor of `CartwordCircuit`.
- `run.sh` (settings D, A, P, ...), `out/verdicts-default.tsv` (the default reading D under the corrected harness), `out/baseline.tsv` (first run, A and P), `out/verdicts.tsv` (second run: A, P, A+D1, P+D1), `out/verdicts-d3.tsv` (second pass: A+D3:0.03, P+D3:0.03), `out/verdicts-d3p.tsv` (P+D3:0.04:h0.005), and under the corrected harness `out/verdicts-corrected.tsv`, `out/verdicts-d3-corrected.tsv` and `out/rescored-counts.tsv`.
- lamina-d21 (same package): `CartwordOnsetBoundary` (W2c's boundary scan, `out/w2c-boundary.tsv`), `CartwordCapabilityReadout` (W1, W2a and W3 rescored at the end-of-run and the event readouts, `out/readout-rescore.tsv`; the harness run, `out/verdicts-readout.tsv`), `CartwordNoiseAsymmetry` (`out/noise-eps.tsv`, `noise-hold.tsv`, `fig67-mirror.tsv`, `noise-growth.tsv`, `noise-winners.tsv`), and their tests `CartwordOnsetBoundaryTest`, `CartwordNoiseAsymmetryTest` and `CartwordReadoutHorizonTest`. `docs/cartword/capability/noise_eps_fp64.py` runs the double-precision eps probe through `docs/cartword/probe/cartword_probe.py` (its `BIAS` hook is 0 by default and bit-identical to before), `out/noise-eps-fp64.tsv`. `run-d21.sh` runs all of it: `lab-remote -c lab-m --wait 120 --fetch docs/cartword/capability/out -- bash docs/cartword/capability/run-d21.sh`.
- `CartwordCapabilityLockin.java` (same package): the lock-in diagnosis of the second pass; `-Dcw.salt=cal` draws the calibration stream, `-Dcw.only=W1,W2a` restricts the tests run.

```
lab-remote -c lab-m --wait 120 --fetch docs/cartword/capability/out -- \
  bash docs/cartword/capability/run.sh A,P,A+D1,P+D1 docs/cartword/capability/out/verdicts.tsv 8
```

## Second pass, 2026-12-10: the paper's random noise (lamina-1eg)

This section was written before the scoring run it declares. The first pass above stays as it was.

### Diagnosis against the print

The paper's text (T3, knowledge__art-papers, Grossberg & Kazerounian 2011, chunk `b3e809b9`) gives the list-chunk layer as eq 17:
`0.5 dC_J/dt = -0.1 C_J + [1 - C_J]{(70/|J|) X_i W_ij Z_i^(X,L) + |J| f2(C_J Z_J)} - [C_J + 1]{sum_K g(C_K)|K|(1 + |K n J|)}`.
Time constant 0.5, passive decay 0.1, input gain 70/|J|, self-excitation |J| f2, off-surround through g. The item cells (eqs 13 and 15)
have decay 0.1 with time constant 1 and input gains of 0.05 to 0.1, so the print itself makes the chunk layer about 20 times faster than the
item layer (5 ms against 100 ms at OR-1's 10 ms per unit; the ratio does not depend on OR-1). Chunk `7f47bda9` states the intent:
"each cell accumulates evidence from its inputs until enough evidence has been sensed for the cell to fire".

The kit's values against the print: the time constant 0.5, the 70/|J| gain, f2, g, the weights W and the habituative constants are the print's.
The readings that differ are OR-6 (rectified signals), OR-7 (masking sum over K != J, where the print's sum runs over every K), OR-8 and OR-18
(readings A and P are both scored; both fail the same way). Restoring the print's K = J term does not slow the lock-in. It stops any chunk from
rising: in none of the 50 random-noise W2a trials does chunk 6 or 7 pass gamma_L in 600 ms (probe `A+OR7`). OR-7 is what lets a chunk take off, so it is not the cause and not a remedy.

So the 20 ms lock-in is a property of the print's dynamics as the kit implements them, not of a kit setting. The two list chunks "1-2-3" and "1-4-5"
share item 1 and have equal weights by position; item 1 drives both, they take off together, and the symmetric state is unstable. Whichever chunk has
any lead, however small, wins. Under DET noise nothing is unequal and the final item breaks the tie. Under random noise every non-presented item
cell carries a different amount of noise.

Measured on the declared W2a random-noise trials 0-49 (`CartwordCapabilityLockin`, seed stream unchanged from the first pass), reading A:

| Quantity | A | P |
|---|---|---|
| word chunk largest at 600 ms | 29/50 | 31/50 |
| the first of chunks 6 and 7 to pass gamma_L is the winner | 50/50 | 50/50 |
| the leader when the final item starts is the winner | 50/50 | 50/50 |
| that crossing comes before the final item's onset | 45/50 | 47/50 |
| crossing minus final onset (ms) | mean -10.1, range -25 to +10 | mean -14.5, range -31 to +10 |
| X of the final item at the crossing | 0.0027 | 0.0038 |
| X of the middle item at the crossing | 0.0027 | 0.0038 |
| ms after its onset when the final item's X first passes 0.1, where it does (not at all in the trials a rival chunk wins) | 74 to 93 | 79 to 228 |

The winner crosses at 97 to 111 ms in every trial at A (88 to 116 at P), whatever the final item's onset (89 to 130 ms): the commitment happens about 50 ms after the
noise begins, while every item cell except item 1 holds noise-level activity of about 0.003, and the final item's cell needs about 80 ms to reach 0.1.
The lock-in precedes the evidence it should wait for.

A slower chunk layer (a probe, on a separate trial stream, `-Dcw.salt=cal`; code not kept). Chunk time constant times 1, 2, 3, 4, 6, 8 at reading A:
word chunk largest 26, 26, 28, 34, 39, 42 of 50; crossing minus final onset, mean -9, +10, +27, +39, +57, +69 ms. The first chunk to cross was still
the winner in 47 to 50 of 50 at every factor. Slowing delays the commitment and does not remove it: a tiny asymmetry decides the competition at any speed, so
it buys about 10 ms of delay per unit of factor. D1 (previous pass) did not remove the asymmetry
either, it only scaled it. What removes the asymmetry is a signal that is exactly zero for noise-level items.

### Remedy: D3, a thresholded item signal (RDR-100 departure, option, PRINT stays the default)

Eq 17 sends the item activity to the chunks as the identity, `X_i Z^XL_i`. Every other signal between the model's areas is thresholded
(gamma_I = 0.5, gamma_Y = 0.5, gamma_F = 0.65, gamma_L = 0.2); this one is not. D3 is D1's Hill signal with a threshold: the chunks receive
`g_D3 f([X_i - theta]+) Z^XL_i`, `f(u) = u^2 / (0.04 + u^2)`, half-saturation 0.2^2 (the item activity scale of Fig 3) as in D1, and `g_D3` set so that an item at
0.2 sends the printed drive 0.2. Item activity below theta then adds exactly nothing to the chunk competition, so noise-level activity on items 2 to 5 cannot start it, and the competition
waits for an item that has risen above the noise floor (the final item, about 40 to 60 ms after its onset). It is the third form named in the brief: a faster-than-linear
chunk signal with a higher threshold. The slower chunk layer is the first form; the diagnosis does not support it (above). The second, a gate driven by working-memory
settling, needs a derivative term the kit does not have and is not tried.

Theta = 0.03. It was picked on the calibration stream (the harness salted `cal`, trials disjoint from the declared ones), over the grid 0.01, 0.02, 0.03, 0.05 at
reading A, W1/W2a/W3 only, first rounds:

| theta | W2a random | W3 random | W3 DET |
|---|---|---|---|
| 0.01 | 40/50 FAIL | 16/25 FAIL | 50/50 |
| 0.02 | 98/100 PASS (second look) | 50/50 PASS | 50/50 |
| 0.03 | 50/50 PASS | 50/50 PASS | 50/50 |
| 0.05 | 99/100 PASS | 166/175 PASS | 96/100 PASS, lower end 0.902 |

W1 held at 50/50 in all four. Theta 0.03 is the smallest on the grid at which every calibration test passed at its first 50 trials; it was chosen
after the whole grid had been seen. The declared stream below has not been run at any departure.

### Bar

The existing capability tests under the paper's random per-step noise, with the first pass's declarations unchanged: trial draws, rounds of 50 (25
pairs for W3), at most 400 trials, Wilson 95% interval, pass bar 0.90 on the interval's lower end, fail when the upper end is below it.

- W1 word chunk wins, W2b silence leaves the middle item unperceived, W4a bounded, W4c rest: they must pass (the first pass's results at A and P).
- W2a restoration and W3 backward effect under DET noise: they must still pass (the simplified noise).
- W2a restoration and W3 backward effect under random noise: the claims at issue; they must pass.
- W2c and W4b are reported, not part of this bar (both failed in the first pass; W4b is not the paper's claim).
- Print stays the default: `CartwordBitIdentityTest` and `CartwordCapabilityTest.printIsTheDefaultDeparture` stay green.

One run, both readings: `A+D3:0.03` and `P+D3:0.03`, the declared stream, all ten tests, recorded in `out/verdicts-d3.tsv`. No second run.

### Results

`out/verdicts-d3.tsv`, one run, the declared stream. Proportion k/n, Wilson 95% interval; the pre-departure counts are the first pass's.

| Test | A before | A + D3 (D3 added to A) | P before | P + D3 (D3 added to P) |
|---|---|---|---|---|
| W1 word chunk wins | 50/50 PASS | 50/50 [0.93, 1.00] PASS | 50/50 PASS | 50/50 PASS |
| W2a restoration, noise DET | 50/50 PASS | 50/50 [0.93, 1.00] PASS | 50/50 PASS | 30/50 [0.46, 0.72] FAIL |
| W2a restoration, noise random | 17/50 FAIL | 50/50 [0.93, 1.00] PASS | 31/50 FAIL | 32/50 [0.50, 0.76] FAIL |
| W2b silence, no restoration | 50/50 PASS | 50/50 [0.93, 1.00] PASS | 50/50 PASS | 50/50 PASS |
| W2c silence, word chunk wins (outside the bar) | 9/50 FAIL | 50/50 [0.93, 1.00] PASS | 39/50 FAIL | 50/50 PASS |
| W3 backward effect, noise DET | 50/50 pairs PASS | 50/50 [0.93, 1.00] PASS | 50/50 PASS | 14/25 [0.37, 0.73] FAIL |
| W3 backward effect, noise random | 0/25 FAIL | 50/50 pairs [0.93, 1.00] PASS | 0/25 FAIL | 15/25 [0.41, 0.77] FAIL |
| W4a bounded | 50/50 PASS | 50/50 PASS (worst excursion 0) | 50/50 PASS | 50/50 PASS (worst 9.2e-4) |
| W4b noise alone, no chunk (outside the bar) | 0/50 FAIL | 25/50 [0.37, 0.63] FAIL | 0/50 FAIL | 25/50 FAIL |
| W4c rest (zero input, no activity) | exact PASS | exact PASS | exact PASS | exact PASS |

At the production reading A the bar is met: every test in it passes, restoration under random noise at 50 of 50 trials (first look) and the backward effect at 50 of 50
pairs (two rounds of 25; no pair shares a winner, and the restored item is first perceived after the final item's onset in all 100 restored members), and
nothing that passed before has failed. W2c, outside the bar, also passes (the word chunk wins at every final onset up to 132 ms, the longest drawn). W4b
still fails at 25 of 50: with D3 a random-noise burst makes no percept in 1 of 50 trials, and the deterministic one-fifth burst still raises the chunks (maximum 0.834).

At the printed reading P the bar is not met, and it is worse than before on the tests that passed. The chunk side is repaired (the word chunk is largest
in 50 of 50 DET trials and 48 of 50 random-noise trials), but the middle item is perceived in only 30 of 50 (DET) and 32 of 50 (random) trials, and W3
fails under both noises. Theta was calibrated at A only, and P was not examined further; D3 as declared is a reading-A departure.

Where the commitment now falls (`CartwordCapabilityLockin`, the W2a random-noise trials 0-49, run after the scoring, not part of it): at A the winning chunk crosses
gamma_L 65 ms after the final onset on average and in none of the 50 trials before it (as printed: 45 of 50 before, mean 10 ms before); X of the final item at the
crossing is 0.055 against 0.036 for the middle item (as printed: 0.0027 each). The leader at the final onset now matches the winner in 25 of 50, which is chance.

### Departure record (RDR-100)

D3, `Departures.thresholdedItems(0.03f)`: an option on `CartwordCircuit(batch, lp, up, gp, Departures)`, `Departures.PRINT` unchanged and the default of
every other constructor (`CartwordBitIdentityTest`, `CartwordCapabilityTest.printIsTheDefaultDeparture`). One engineered change to eq 17's
item term: `X_i` becomes `g_D3 f([X_i - 0.03]+)`. theta = 0.03 and the half-saturation 0.04 are engineering values (the first chosen on the calibration
stream, the second D1's); the departure is the least change found that removes the lead from item activity the noise leaves behind, and it is not claimed
to be the paper's. It is adopted at reading A only, as an option, not as the default: the default stays print because P fails with it and because the printed
equation has no such threshold. D1 stays in the code as the record of the earlier attempt.

### Verdict, second pass

At reading A with D3 (the thresholded item signal), cARTWORD meets the declared bar under the paper's own random noise: the final item decides the restored word on all 50 trials and
all 50 pairs, in a circuit that otherwise passes what it passed before. As printed, and with the departure at reading P, it does not. The cause of the
printed failure is the chunk layer committing on the lead noise leaves, about 50 ms after the noise starts and before the final item has risen
above noise level; it is the print's competition between two chunks that share item 1, not a kit reading.

## Third pass, 2026-12-10: why D3 fails at reading P (lamina-1eg)

Written before the scoring run it declares. The second pass above stays as it was.

### Diagnosis

Declared W2a DET stream, trials 0-49 (`CartwordCapabilityRestore`, a new diagnostic in the same package). A trial restores when the middle item's percept C^I passes 0.5.

| | A | A + D3 | P | P + D3 |
|---|---|---|---|---|
| restored, of 50 | 50 | 50 | 50 | 30 |
| peak C^I of the middle item, restored | 0.566 | 0.522 | 0.563 | 0.517 |
| peak C^I of the middle item, not restored | | | | 0.492 (n = 20) |
| peak X of item 1 | 0.156 | 0.147 | 0.141 | 0.146 |
| winning chunk crosses gamma_L, ms after the final onset | -0.1 | 65.6 | 32.1 | 54.3 |
| peak Y of the middle item | 0.620 | 0.727 | 0.650 | 0.734 |

- The item scale is the same at P and at A. P's input is twice A's, and the items saturate: X of item 1 peaks at 0.14 to 0.16 in all four columns. Theta 0.03 is not mis-scaled for P.
- The top-down drive to the middle item is not weak or late in a way that separates passing from failing trials: Y of the middle item peaks at 0.73 and F of the middle item at 0.96 in restored and failed trials alike.
- The miss is a margin. The middle item's percept peaks at 0.49 to 0.52 against the threshold 0.5, and D3 takes about 0.045 off the printed 0.56 at both readings. At A the 50 trials sit just above 0.5 (0.522), at P they straddle it. A + D3 passes by 0.02.
- Why D3 takes it off (trial 0 of the stream, P, P + D3, 20 ms samples). After D3 the chunks stay low and tied while they wait, so the winner's transmitter is barely depleted when it commits (Z^L of the word chunk 0.85 at 160 ms, against 0.39 as printed), and it wins at 0.75 where the printed winner reaches 0.60. The stronger winner primes the final item as well: F of item 3 re-ignites at 260 ms (0.40, then 0.96) in the same window in which the middle item rises, and E of item 3 reaches 0.07 to 0.09 (0.014 as printed). E of the middle item then peaks at 0.086 instead of 0.105 and its percept at 0.497 instead of 0.559. At A the same happens with a thinner loss of margin that still clears 0.5.
- Theta does not cure it. At P on the calibration stream (salt `cal`, W1/W2a/W3, first looks): theta 0.005, 0.01, 0.015 gives W2a-DET 50/50 and W3-DET 50/50 but W2a-random 32, 34, 36 of 50 and W3-random 1, 8, 13 of 25 (the random-noise failures return); 0.02 gives 40/50 and 11/25; 0.03 and 0.05 break the middle item (W2a-DET 34/50 and 27/50). There is no theta at which both hold.

Cause, then: D3's signal `f` has its half-saturation at 0.2^2, so just above the threshold it is nearly dead, the chunks commit late and at full strength, and the winner re-ignites the final item over the middle one. The remedy is in the signal's shape, not in theta: a smaller half-saturation lets the chunk see the final item at once when it rises above the threshold, so it commits at about the printed strength.

### Change: D3 at P takes a sharper signal (RDR-100, engineered)

`Departures.thresholdedItems(theta, half2)`, new overload; `thresholdedItems(theta)` is the same call with half2 = 0.04, so D3 at A is unchanged.
At P the departure is theta = 0.04, half2 = 0.005, gain set the same way (an item at 0.2 sends 0.2). Chosen on the calibration stream over theta in {0.02, 0.03, 0.04}
and half2 in {0.02, 0.01, 0.005, 0.0025} (plus 0.04 and 0.0006 at theta 0.03), W1/W2a/W3, P reading. Rule: of the grid points at which every calibration test passed at its first 50 trials
(theta 0.04 with half2 0.005 and with 0.0025), the larger half2, which is the milder change from D3. Chosen after the whole grid had been seen.
On the calibration stream this setting restores 50 of 50 DET trials with the middle item's percept peaking at 0.552, the word chunk
crossing 57 ms after the final onset at a peak of 0.63 (D3 at P: 0.516, 0.75). The declared stream has not been run at it.

A is untouched: `Departures.thresholdedItems(0.03f)` gives the same record as before, and its trajectory is pinned bit for bit by a test (`CartwordCapabilityTest`).

### Bar

The second pass's bar, at reading P: W1, W2b, W4a, W4c, W2a and W3 under DET noise, and W2a and W3 under random noise, all PASS by the same rule (Wilson 95% lower end at least 0.90,
rounds of 50 and 25 pairs, up to 400). W2c and W4b are reported only. One run, `P+D3:0.04:h0.005`, the declared stream, all ten tests, `out/verdicts-d3p.tsv`. No second run.

### Results

`out/verdicts-d3p.tsv`, one run, the declared stream, `P+D3:0.04:h0.005`. Proportion k/n, Wilson 95% interval; "P before" is the first pass, "P + D3 (0.03)" the second.

| Test | P before | P + D3 (threshold 0.03) | P + D3 (threshold 0.04, half-saturation 0.005) |
|---|---|---|---|
| W1 word chunk wins | 50/50 PASS | 50/50 PASS | 50/50 [0.93, 1.00] PASS |
| W2a restoration, noise DET | 50/50 PASS | 30/50 FAIL | 50/50 [0.93, 1.00] PASS |
| W2a restoration, noise random | 31/50 FAIL | 32/50 FAIL | 50/50 [0.93, 1.00] PASS |
| W2b silence, no restoration | 50/50 PASS | 50/50 PASS | 50/50 [0.93, 1.00] PASS |
| W3 backward effect, noise DET | 50/50 pairs PASS | 14/25 FAIL | 50/50 pairs [0.93, 1.00] PASS |
| W3 backward effect, noise random | 0/25 FAIL | 15/25 FAIL | 50/50 pairs [0.93, 1.00] PASS |
| W4a bounded | 50/50 PASS | 50/50 PASS | 99/100 [0.95, 1.00] PASS (one trial 1.7e-3 outside the bounds, tolerance 1e-3) |
| W4c rest (zero input, no activity) | exact PASS | exact PASS | exact PASS |
| W2c silence, word chunk wins (outside the bar) | 39/50 FAIL | 50/50 PASS | 32/50 [0.50, 0.76] FAIL (latest win at final onset 117 ms, earliest loss 116) |
| W4b noise alone, no chunk (outside the bar) | 0/50 FAIL | 25/50 FAIL | 0/50 FAIL |

The bar is met at reading P: every test in it passes, restoration and the backward effect under both noises at 50 of 50 (W3 in two rounds of 25 pairs, no pair sharing a
winner, the restored item first perceived after the final onset in every restored member). Reading A is unchanged. W2c and W4b fail as they did before D3 at P; W2c passed at
P with the milder signal and fails with the sharper one, a trade this record does not claim to resolve. W4a's one excursion of 1.7e-3 is in the 1500 ms stress trials at amplitude up to 10 times; the pass rule tolerates 1e-3 per trial and
99 of 100 trials are inside it.

D3 now has one form per reading: A, `thresholdedItems(0.03f)`; P, `thresholdedItems(0.04f, 0.005f)`. Both are options; print is the default. The theta and half-saturation at P were chosen on the
calibration stream and the signal's shape is the change the diagnosis pointed to; neither is claimed to be the paper's.

## Transfer probe: no resonant transfer in 36 conditions

Note, 2026-12-25 (lamina-tj7.13): the code of this probe was not kept. A rebuild with a declared rule and a positive control in every condition finds no transfer in 34 of the 36, one transfer from a near tie (reading P, constants at 0.5, onset 100 ms), and one condition whose control fails ([rebuilt probe](../transfer/README.md)). The text below is the original record.

Question: can the word chunk overtake a rival that leads at the final onset, by habituation in the chunk's own pathways? The published ARTWORD transfer (GM00 Fig 12) is the reference. The probe is in the cARTWORD scratch area of 2026-12-12 and its measurements are as recorded there (measured, not re-run for this page).

Protocol: item 1 at 0 to 50 ms, random noise from 50 to 100 ms, silence, then the final item at onset for 50 ms. 100 trials per condition, words alternating, horizon 600 ms. Conditions are three readings (D, A, P), four scalings of the Z^L constants (eps, lambda, mu at 0.5, 1, 2, 4), and three final-item onsets (100, 130, 160 ms): 36 in all.

Result: in all 36 the word chunk never overtakes a rival that leads at the final onset, and never becomes largest. The restored count is exactly 100 minus the rival-lead count (D 55, A 54, P 55 to 56). The closest word-minus-rival margin after onset is -0.010 to -0.048 at onset 100 and -0.43 to -0.65 at 130 and 160 ms.

What holds the rival: its self term runs down on schedule (D median 0.86 at 90 ms, 0.57 at 100, 0.07 at 120, 0.012 at 150), yet its chunk value stays near 0.52 to 0.59 to 400 ms. Its bottom-up support comes from items it restored itself by top-down (its middle and final items at 0.12 to 0.13, against 0.06 to 0.07 for the presented final item). The word chunk is negative, so it masks nothing, while the rival masks the word chunk. By 400 ms the word chunk's bottom-up value exceeds the rival's, but the negative word chunk still cannot climb.

Reading: the print has no route for transfer. cARTWORD's only chunk-specific habituation is the self term Z^L (eq 19). The item gate Z^XL (eq 18) is shared by every chunk that reads the same item, and no top-down path from a chunk is gated per chunk. Running Z^L down removes the self term only. This is a property of the print, not of lamina's port. The design that would add the route is laminar resonance in lamina-uii (see [laminar resonance](../../research/laminar/resonance.md#what-holds-list-chunk-competition-open)).

Where the W2c onset race is decided (2026-12-12 readout audit, deterministic input, 50 ms items). The word chunk takes off near 140 ms. Its self term depletes Z^L6 from 1 to 0.05 within about 50 ms, once C6 reaches about 0.7. A second race at 320 to 400 ms decides the onset: with onset 102 the word chunk leads (C6 .257 against C3 .143 at 360 ms), with onset 104 the singleton of item 3 leads (C6 .143 against C3 .327). Then C3 habituates and the singleton of item 1 (Z^L1 recovered to .33) wins by 600 ms. Clamping Z^L6 and Z^L7 to 1 makes the word chunk win at every onset from 60 to 150 ms, at A and P; clamping Z^L3 makes the singleton of item 3 win; clamping Z^XL makes the singleton of item 1 win. So the outcome follows eq 19's self term as printed (OR-18 included); it is a property of the print, not a defect in the port. The W4b burst differs: with the DET burst, all item activities rise together and chunks 6 and 7 rise to .356; the size-3 chunks get the singletons' bottom-up input plus a 3-fold self term, so the split is set by the top-down of item 1 that both chunks share. Zeroing the top-down of chunk 6 alone splits the chunks .69 to .39 and gives no percept. Under random noise one chunk (seed 1 at A: C6 .834, items 1 to 3 perceived at .51) restores its whole word, and zeroing that chunk's top-down removes the percept. These are model properties of eq 19 and eq 17 as printed.
