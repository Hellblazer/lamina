# cARTWORD capability on the kit (lamina-1eg)

Grossberg & Kazerounian 2011 (G&K, JASA 130(1), 440-460) as ported in RDR-093 reproduces the paper's figures. This record asks a
different question: does the circuit do what the paper says it does, over randomized lists, timings and noise draws, and not
only at the figures' fixed protocol. The tests below were written from the paper's text and RDR-093 before the first scoring
run. Two amendments after that run are listed under Amendments.

Result at the production setting (reading A): word chunking (W1), restoration under the paper's deterministic one-fifth noise
(W2a-D), no restoration under silence (W2b), the backward effect under deterministic noise (W3-D) and boundedness (W4a, W4c)
hold. Restoration and the backward effect under the paper's own random per-step noise (W2a-R, W3-R) do not: 17 of 50
and 0 of 25 pairs. The word chunk does not survive a silence much longer than the figure's (W2c, 9 of 50). Noise alone makes a
chunk and a percept (W4b, 0 of 50). One engineered departure (D1, an item signal into the chunks) was tried against the first two;
it did not repair them and it is not the default. Print stays the default of every constructor.

## What was scored

Two settings, both from print:

| Name | Circuit | Input amplitude |
|---|---|---|
| A | production default, reading A: `UpperParams.published()` (OR-8 prose self term, OR-18 thresholded Z^L drive) | 0.05 (OR-2, fitted at reading A) |
| P | the printed readings: `UpperParams.printed()` | 0.1 (the figures' input axes) |

A is the circuit `new CartwordCircuit(batch)` builds. P is the literal print. Everything else is as printed: time unit 10 ms (OR-1),
Euler step 0.0025 units (OR-4), gates start at 1 (OR-3), the five-item, seven-chunk code of G&K (items 1 to 5; singletons plus
"1-2-3" and "1-4-5").

## Declarations

Percept: item i is perceived when C^I_i exceeds 0.5 (eq 4's gamma_I; the "Restored Percept" of each figure). A chunk "wins" when
its C^L is the largest of the seven at 600 ms (the figures' horizon) and above gamma_L = 0.2. "The word" is "1-2-3" (chunk 6) or
"1-4-5" (chunk 7).

Trials. Item durations are drawn uniformly from 40 to 60 ms and the gaps between items from 0 to 10 ms (the figures use 50 and 0).
Trial i of a test is drawn from a seed mixed from the test name and i, so a longer run contains the shorter. Words alternate by
trial. Noise is one of two forms, both the paper's: DET, every item at one fifth of the amplitude (the paper's stated equivalent,
OR-5); RANDOM, one randomly chosen feature at full amplitude on every integration step, which is the paper's own noise
(Sec. IV D 1: at each integration time step one randomly chosen acoustic feature is stimulated).

Statistic. Wilson 95% interval of the pass proportion k/n. Bar: 0.90. PASS when the interval's lower end is at least 0.90, FAIL when
its upper end is below 0.90. Otherwise another round of 50 trials is drawn (25 pairs for W3), up to 400. Looks are at most eight; every
decision here was made at one or two looks and far from the bar, so the repeated looks do not change a verdict.

| Id | Claim | Citation | Trial and pass rule |
|---|---|---|---|
| W1 | A presented word activates the chunk for that list over its sub-lists (the singletons) and over the rival list that shares item 1. | Sec. IV, Fig 3 p. 448: the singleton chunk for item 1 is most active at first and is masked by the 1-2-3 chunk as items 2 and 3 arrive | "1-2-3" or "1-4-5", jittered. Pass: the word's chunk wins. |
| W2a | With the middle item replaced by noise, the missing item is restored in working memory and the word chunk wins. | Sec. IV D 1, Fig 6 p. 450: "1-*-3" gives resonant activity 1-2-3, including the excised item 2; Sec. IV D 2, Fig 7 p. 451, the same for "1-*-5" and item 4 | "1-*-3" and "1-*-5", noise DET or RANDOM. Pass: the word's chunk wins, its middle item is perceived, and neither of the rival word's items is perceived (RDR-093's restoration criterion). |
| W2b | With silence in place of the item, there is no restoration. | Sec. IV C, Fig 5 p. 450: "1-_-3" leaves a break in the resonant activity, the silence gap listeners perceive | "1-_-3" and "1-_-5". Pass: the middle item is never perceived. |
| W2c | Under silence the word chunk still wins. | Sec. IV C: the 1-2-3 chunk, by its larger masking coefficients, still inhibits the singletons despite the missing item | Same trials as W2b. Pass: the word's chunk wins. |
| W3 | The final item decides which word is restored for the same prefix and the same noise. | Sec. IV D 2: the correct item is restored entirely by the future context the final item provides; introduction summary: restoration appears only after the final portion of the input has been presented | A pair shares timings and the noise draw and differs in the final item (3 or 5). Pass: both members of the pair restore their own word. Reported: restored item first perceived after the final item's onset. |
| W4a | Activity stays bounded. | Not a printed claim; the shunting form's ceilings, and Sec. IV B (habituation stops perseveration) | 1500 ms of random items, noise segments and amplitude 1, 2, 4 or 10 times the setting's; sometimes all five items at once. Pass: every value finite, activities in [0, 1], C^L in [-1, 1], gates in [0, 1], to 1e-3. |
| W4b | Noise alone makes no chunk. | Ours, not the paper's. Sec. IV D 1 says only that noise gives a small response in the item layer | A 50 ms noise burst, DET or RANDOM, nothing else. Pass: every C^L stays at or below gamma_L. |
| W4c | No input, no activity. | Ours | 1500 ms of zero input. Pass: every state value is bit-identical to its start. A single deterministic run: the stopping rule repeats it to n = 35 and the interval says nothing beyond "it held". |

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

`out/verdicts.tsv` holds every row, with the diagnostics. Proportion k/n and Wilson 95% interval.

| Test | A, production | P, printed | A + D1 | P + D1 |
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
| W4c rest | exact, one run PASS | exact PASS | exact PASS | exact PASS |

Under DET noise all of W2a and W3 hold at every setting, and in W3 no pair shares a winner (0 of 25 in each round): the final item
decides. Restored items are first perceived after the final item's onset in 50 of 50.

### Diagnosis of W2a-R and W3-R

The chunk that leads when the final item starts wins. Among RANDOM-noise W2a trials at A, the leader of chunks 6 and 7 at the final
item's onset is the winner at 600 ms in 38 of 50; at P in 50 of 50. The count of noise draws on items 2 against 4 does not predict
the winner (22 of 50 at A, 30 of 50 at P), so the lead is not the visible noise bias on the middle item. Under DET noise the two chunks
are exactly tied at the final onset and the final item breaks the tie. In the trace of one RANDOM trial at A (seed 1) chunk 7 leads
0.184 to 0.142 at 100 ms, the final item "3" starts at 98 ms, and chunk 7 reaches 0.72 at 120 ms while item 3 (X_3) has reached only
0.0095: the chunks lock in within about 20 ms of a small lead, the item cells integrate over about 100 ms, so the final item arrives
too slowly to overturn the lock. W3 pairs share the noise draw, hence the lead, hence the winner: 16 of 25 pairs share a winner at
A, 25 of 25 at P, and no pair restores both words. RDR-093 found the same on the figures' own timing (11 of 20 and 8 of 20 seeds at
reading A). The figures close only under DET noise, where the tie is exact; the claim "restored by the final item alone" holds on a
knife edge of exact symmetry.

### W2c

At A the word chunk wins under silence only when the final item starts at or before 100 ms (latest win 100 ms, earliest loss 101):
Fig 5's own timing sits on the edge. At P the limit is near 120 ms and not sharp. The paper shows one silence; the test draws final
onsets from 80 to 140 ms, so most of the A failures are silences longer than the figure's. This is the circuit's range, found with a
broader draw than the paper's evidence; it is recorded as a failure of the declared test.

### W4b

A 50 ms noise burst alone raises chunks 6 and 7 to 0.84 at A and 0.76 at P, and at A some item reaches the percept threshold in 50 of 50
trials (item 1, 0.57 at 340 ms, in a DET trace), because chunks 6 and 7 both contain item 1 and feed it back. Whether a noise burst should
leave the chunks silent is not a claim the paper makes; the zero-input case (W4c) is exact.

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

No fix was tried for W2c or W4b. W2c's claim holds at the paper's one timing and fails beyond it; W4b is not the paper's claim, and a
fix would add a noise-against-silence mechanism the paper does not have. A second fix for W2a-R and W3-R would have to act on the
chunk competition's speed or tie handling (the lock-in), which is a change to eq 17's dynamics, and the one attempt allowed here is spent.

## Verdict

On the kit at the printed setting, cARTWORD chunks words reliably, restores a masked item from later context only when the noise leaves
the competing chunks exactly tied (the paper's one-fifth equivalent), does not restore under silence, and stays bounded. Under the paper's
own random noise the final item does not decide the word. That claim is not met at either setting, with or without D1.

## Files and reproduction

- `src/test/java/com/hellblazer/lamina/cortical/cartword/CartwordCapability.java`: the harness (declarations as code, sequential Wilson scoring, one `main`).
- `CartwordCapabilityTrace.java` (same package): per-20-ms traces for the diagnoses above.
- `CartwordCapabilityTest.java` (same package): the instrument, print as default, D1 not vacuous, one round of W1/W2a-D/W2b/W4c, and the recorded verdicts re-derived from their counts.
- `src/main/java/com/hellblazer/lamina/cortical/cartword/Departures.java`, and the departure constructor of `CartwordCircuit`.
- `run.sh`, `out/baseline.tsv` (first run, A and P), `out/verdicts.tsv` (second run: A, P, A+D1, P+D1).

```
lab-remote -c lab-m --wait 120 --fetch docs/cartword/capability/out -- \
  bash docs/cartword/capability/run.sh A,P,A+D1,P+D1 docs/cartword/capability/out/verdicts.tsv 8
```
