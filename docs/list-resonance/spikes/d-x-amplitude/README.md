# Spike D: the X amplitude range (RDR-103 critical assumption 9)

Bead lamina-uii. Code: `src/test/java/com/hellblazer/lamina/cortical/listparse/spike/XAmplitudeSpike.java`. Seeds 11 to 18, RDR-102's trained draws (80 lists, 8 draws), the frozen fields.

## Expectation and falsifier (written before the run)

Part 1. LIST PARSE's layer 4 X while it stores each list (A.2 pulses of .1, one per 5 units), and KG14's STORE 2 x while its own field stores it (print pulses, one per 1.5 units), both at the end of the presentation, per list: the sum, the largest and smallest presented item, and the peak over time. RDR-103's rule for the gain, `g_X` = (mean over the lists of the sum of x) / (mean of the sum of X).

Part 2. X, scaled by g, fed to the frozen field in place of x, for g at 1/64, 1/32, 1/16, 1/8, 1/4, 1/2, 1, 2, 4 and 8 times the rule's `g_X` (the grid was 1/8 to 8 until a one-seed trial, seed 11 only, whose numbers are not used, had its best value at the edge, 1/8; 1/64 to 1/16 were added before the scored run), in two feeds: replace (x of KG14's item layer overwritten with `g [X]+` every step, so the bottom-up sum, the feedforward off-surround and the eq 7 gate all read it) and loop (RDR-103's form: a split bottom-up update of the chunks with a per-item gate, no feedforward off-surround). Recognition is counted as `ListRecallStudy.train` counts it for x: the list's winner is a chunk carrying the list's identity (`tagOf`), first crossing of .2. Also counted, beside it: the largest chunk above .2 at the end of the list's window (5 L units) and 10 units later.

Expectation. Some g on the grid gives recognition comparable to x (269 of 300 in RDR-102's study; on these 80 lists the open-loop count is printed first in the .out).

Falsifier. No g on the grid, in either feed, comes within half of x's recognition rate on the first-crossing count.

Note on time. LIST PARSE presents an item every 5 units and KG14 every 1.5; the field's chunk dynamics run on their own clock. With the first-crossing rule a chunk of a prefix can cross .2 before the last item arrives, which the per-feed counts at the window's end and 10 units later show apart.

## Result

Run on qwent or chas as `host.txt` says (`lab-m`, 11 minutes). 8 draws, 80 lists, all settled. A first run of the same code, without the last two columns of the table (the premature count) and without the settled baseline, gave the same counts in every other column; the record is the second run. The counts in `gains.tsv` are per draw; adjacent seeds repeat lists (bead lamina-lja).

Amplitudes (part 1, `ranges.tsv`, per list):

| | LIST PARSE X | KG14 STORE 2 x |
| --- | --- | --- |
| presented items, end of presentation | .066 to .104 | .0058 to .0104 |
| peak over time | .104 | .0104 |
| mean over lists of the sum | .293 | .0248 |

X is about 10 times x, from the pulses (A.2's .1 against KG14's .01 in eq 2). The rule of RDR-103 for the gain, mean sum x over mean sum X, gives g = .0845.

Recognition (part 2, 80 lists). x, open loop: 71 of 80 by the first crossing (RDR-102's rule); by the largest chunk above .2 at the end of the presentation, 0 of 80 (no chunk has crossed yet at 1.5 L units), and 61 of 80 10 units later and at 30 units.

| feed | multiple of rule | g | first crossing | at window end | 10 units after | no winner | first crossing before the last item's onset |
| --- | --- | --- | --- | --- | --- | --- | --- |
| replace | 1/64, 1/32, 1/16 | .0013 to .0053 | 0 | 0 | 0 | 80 | 0 |
| replace | 1/8 | .0106 | 72 | 0 | 36 | 0 | 0 |
| replace | 1/4 | .0211 | 59 | 23 | 53 | 0 | 7 |
| replace | 1/2 | .0423 | 28 | 15 | 20 | 0 | 36 |
| replace | 1 (the rule) | .0845 | 5 | 3 | 4 | 0 | 62 |
| replace | 2 | .169 | 4 | 4 | 4 | 0 | 62 |
| replace | 4, 8 | .338, .676 | 0 | 0, 7 | 7, 32 | 0 | 80 |
| loop | 1/64, 1/32, 1/16 | .0013 to .0053 | 0 | 0 | 0 | 80 | 0 |
| loop | 1/8 | .0106 | 47 | 0 | 0 | 4 | 0 |
| loop | 1/4 | .0211 | 21 | 0 | 17 | 0 | 15 |
| loop | 1/2 | .0423 | 9 | 1 | 7 | 0 | 36 |
| loop | 1, 2, 4, 8 | .0845 to .676 | 0 | 0 | 0 | 0 | 62, 62, 80, 80 |

The declared falsifier did not fire: some g comes within half of x's first-crossing rate (71 of 80, half is 35.5): replace at g = .0106 gives 72 and at .0211 gives 59, loop at .0106 gives 47. That reading is weak for three reasons.

- The window is narrow and sits an eighth to a quarter of the way to the amplitude-matching g. At the rule's g, recognition is 5 of 80 (replace) and 0 of 80 (loop): the amplitude rule of RDR-103 would set g_X where the loop recognizes nothing. Below 1/16 of the rule no chunk crosses .2 at all within 10 units after the window.
- At the rule's g and above, the field commits before the list is complete: the first crossing precedes the last item's onset in 62 of 80 lists (the field's chunk dynamics run 5 units per item here against 1.5 in its own presentation), so the winner is a chunk of a prefix. At 1/8 no crossing comes before the last onset, and at 1/4 it does in 7 (replace) and 15 (loop).
- Read when the field has settled, the picture is worse for the loop. x gives 61 of 80 (10 units after the presentation and at 30). Replace reaches 53 (87% of 61, at g = .0211). The loop reaches 17 (28% of 61, below half) at g = .0211 and 0 at 1/8, where its first crossing counts 47: the first crossing at that gain is a chunk that does not hold. Under the settled readings the falsifier would have fired for the loop and not for replace.

## What it means for RDR-103

Critical Assumption 9 is false for the amplitude rule and true only in a narrow band for the replace feed. Recommendations:

1. Do not calibrate g_X by matching amplitudes (the Decision Rationale's "a rule that matches amplitudes, not outcomes"): the rule's g gives 5 of 80 and 0 of 80, and the usable g is a factor of 4 to 8 below it. If g_X stays a single constant, set it by a recognition sweep on seeds 11 to 18 over a grid like this one (the best is near 1/4 of the rule, .0211), declare the sweep and the readout it uses before the run, and check it on a held-out seed set.
2. The loop form of the design (split bottom-up update, per-item gate Z^X, no feedforward off-surround) recognizes 17 of 80 settled at its best against 61 of 80 for x. The replace form, which also feeds the feedforward off-surround and the eq 7 gate, recognizes 53. The missing feedforward off-surround is the likely difference; this spike does not isolate it. The design should either add the off-surround to the loop's feed or record the loss: criterion (a) arm a2 and criterion (c) both rest on the field selecting the list's chunk from X.
3. The clock is the other half of the problem. X presents an item per 5 units, KG14's field commits within about 6 units of an item set; at usable gains the field commits late and settles to a chunk that holds, and at the rule's gain it commits to a prefix before the list is complete. The RDR's statement that the loop runs in "the store presentation, in recall and in the transfer probe" on one clock needs the chunk field's time scale (eq 6's 4) or the item timing declared, and calibrated against recognition, not against amplitude.
4. Read the settled chunk, not the first crossing, when scoring recognition through X (the first crossing counts a chunk that later loses, 47 against 0 for the loop at 1/8).
