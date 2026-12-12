# Spike A2: does the list gradient fail to load, or fail to hold? (follow-up to spike A)

Bead lamina-uii. Code: `src/test/java/com/hellblazer/lamina/cortical/listparse/spike/GateLoadHoldSpike.java`. Run: `lab-remote -c lab-m --fetch target/list-resonance/e -- bash docs/list-resonance/spikes/run.sh e 8 e > lab-out/list-resonance-e.log 2>&1`. Seeds 11 to 18 (calibration seeds), RDR-102's trained draws and default rows, standard cue (I = 1 held 15, V_m at 10, noise .015, dt 5e-4), the same loop as spike A.

Question. In spike A the gate z on the cued chunk's read-back closes within about 2 units and recall performs only the first item (0 of 80). The theory's account is that a brief top-down burst loads the list's gradient into LIST PARSE working memory and layers 4 and 6 then hold it through their own loop. Which part fails in this build: (i) the gradient does not finish loading before z closes (timing), or (ii) it loads, and working memory lets it decay once the read-back stops (it does not hold)?

## Arms (written before the run)

Each arm is a separate run of the same draws, rows and noise; only the read-back factor rb(t) in `Y_i += dt (1 - Y_i) sum_J f1(c_J) rb M_Ji` changes. The cue on c and everything else is untouched, so c, and the shadow gate z of the cued chunk, are identical in every arm and the crossing times are the same in all of them.

- control: rb = 1 throughout. Equals `ListRecall.run` (checked per draw).
- gated: rb = z_J per chunk, as spike A's readback arm.
- cut at z01: rb = 1 until the time the shadow z of the member's cued chunk first falls under .01 (about 2.2 to 2.5 units in spike A), 0 after. No gate: an open-loop hold test.
- cut at 1, 5 and 10 units: rb = 1 until that time, 0 after. These vary the length of the burst; the cut at 10 is at V_m's rise.

Recorded for the first committed chunk of each list, as Y and X of every list item in list order: at the time z crosses .5, at the time z crosses .01, when V_m rises (10), at the first performed item, and every .5 unit to 60 (series for seed 11 only, `series.tsv`). Whether Y has the primacy order (Y of item 1 > Y of item 2 > ...) and likewise X is recorded at each of those times. `events.tsv` has every event per list and arm, with whether the list was performed exactly.

## Expectation and falsifier

Expectation. The cut-at-z01 arm performs the list in few or none of the 80 lists, and the gated arm 0 of 80 as in spike A. At the time z crosses .01 the Y gradient is loaded for the first items and not yet complete for the last (Y of the last item well below the level of the control's), because spike A showed Y at V_m for a list of 5 as .217 .165 .115 .069 .027 against .79 .72 .62 .46 .22. After the cut, Y and X decay (the loop holds nothing): case (ii) is not required, the data are consistent with (i) alone. The cut at 10 units, where control's Y has had the full cue, performs 80 of 80 or close to it, and the cut at 5 sits between.

What decides between the cases, stated before the run:

- (i), timing: in the cut arms, performance rises with the cut time (cut at z01 < cut at 1 < cut at 5 < cut at 10), and the Y gradient is complete and ordered at the cut when the list is performed afterwards. Y and X persist after the cut (do not fall below their level at the cut by more than a few percent over the next 8 units) in every list that is performed.
- (ii), hold: even where the gradient is complete and ordered at the cut (the cut at 10 and the control at the same time), Y or X fall after the cut and the list is not performed or is performed out of order; or the cut at 5 and 10 differ from the control only in what is lost after the cut.
- Falsifier of the account that spike A's result is a pure timing failure: any list where the primacy order of Y is intact at z = .01 for all items and the list is still not performed in the cut-at-z01 arm. Falsifier of the account that it is pure decay: the cut-at-z01 arm performing the list with Y and X holding from the cut to the performance.

## Result

Run on qwent (`lab-m`, `host.txt`; about 40 minutes; the rev in `host.txt` is the checkout's HEAD, the spike code was in the working tree and is in the commit that adds this record). Seeds 11 to 18, 80 lists (2 to 5 items: 18, 26, 19 and 17 lists), all draws settled, the control equals `ListRecall.run` sequence for sequence in 8 of 8 draws. Adjacent seeds repeat lists (bead lamina-lja). The z crossings are those of spike A: .5 at .70 to .99, .01 at 2.21 to 2.53 units.

| arm | exact | mean items performed in order (of 3.44) | exact by length 2 / 3 / 4 / 5 |
| --- | --- | --- | --- |
| control | 80 of 80 | 3.44 | 18/18, 26/26, 19/19, 17/17 |
| gated | 0 of 80 | 1.00 | 0 for every length |
| cut at z01 (2.2 to 2.5) | 18 of 80 | 2.45 | 18/18, 0/26, 0/19, 0/17 |
| cut at 1 | 0 of 80 | 1.45 | 0 for every length |
| cut at 5 | 44 of 80 | 2.99 | 18/18, 26/26, 0/19, 0/17 |
| cut at 10 | 80 of 80 | 3.44 | all |

Performance rises with the cut time in every list length: lists of 2 need the burst to last until about 2.5 units, lists of 3 between 2.5 and 5, lists of 4 and 5 between 5 and 10.

What the loaded state looks like (`events.tsv`, first committed chunk of each list):

- The order is right everywhere. The primacy order of Y (item 1 > item 2 > ...) and of X is intact at all four events in all 80 lists in every arm (480 of 480 per event and measure), and in every row of the .5-unit series to 60 units (1160 rows per arm, seed 11), including the gated arm. No arm fails by losing the order.
- The amplitude is what is short. Y of the list's last item at the time z crosses .01 (the cut of the z01 arm), mean over lists: .169 for lists of 2, .109 for 3, .079 for 4, .061 for 5; the first item is .40 to .46. In the control the last item has reached .47, .35, .28 and .22 by V_m. The reading level is Y of about .165 (the threshold spike A used for the first crossing). A list is performed in full if and only if the smallest Y of its items at V_m is at least that: in the z01 arm the 18 exact lists have a smallest Y of .174 and the 62 that are not have .063 to .114; in the cut at 5 arm the exact lists have .199 to .279 and the others .121 to .152; control and cut at 10 are all above .224; the gated and cut at 1 arms are all below .09. The separation is clean in every arm, with no list on the wrong side.
- Working memory holds after the cut. In the z01 arm, from the cut to V_m (7.5 to 7.8 units): Y of the first item is .86 of its value at the cut, Y of the last item 1.04, X of the first item 3.7 times (the loop keeps loading X from Y). Over the 2.5 to 12 units after the cut, the lowest Y(t) over any item of any list in the series is .83 of its value at the cut, and the lowest X is 1.20 times. Nothing decays to the extent of changing the verdict.
- The loop completes the loading, slowly: with the read-back cut at z01, the time after which every Y_i of the list is at least .165 (series, seed 11, to .5 unit) is 3 for the lists of 2, 18 for 3 and 36 units for 5. V_m is at 10. This is spike A's observation of 19.8 to 48.2 for the gated arm.

Expectation against result. The cut-at-z01 arm performed the list in 18 of 80 lists (all of length 2), not "few or none", and the cut at 5 sits between z01 and 10 as expected. The expectation that Y and X decay after the cut was wrong: they hold, Y by 83% or better, X above its value at the cut. Falsifier of the pure timing account as I wrote it ("the order intact at z01 for all items and the list still not performed"): it fires, in 62 of 80 lists, and it did not discriminate, because the order is intact in every list at every time. Falsifier of the pure decay account (the cut-at-z01 arm performing the list with Y and X holding from the cut to the performance): it fires, in the 18 lists of length 2; for those, Y and X hold and the list is performed.

## Which case

Case (i), under-loaded at the time the read-back closes; not case (ii). The gated read-back shuts after an integral of about .7 unit of full read-back (spike A); the Y of each item grows as 1 - exp(-M_i times the integral), and the later items have the smaller taps (the step-down in a row is the order gradient itself), so the last items are at .06 to .17 of 1 when z reaches .01 and need 5 to 10 units of full read-back to reach the level the motor side reads at V_m. Once loaded, working memory keeps the profile and the order (the cut-at-10 arm, and the z01 arm for lists of 2).

## What it means for RDR-103

1. The gate does not need to be dropped to keep the gradient, as spike A's recommendation 1 said, if the read-back is long enough: the gradient needs between 2.5 units (lists of 2) and 10 units (lists of 4 and 5) of full read-back; the time scales with the last item's tap. A gate that holds the read-back open for 10 units meets the cue phase; the printed constants (eps .01, lambda .1, mu 3) close it in 2.2 to 2.5. Recommendation 1 of spike A (take the gate off the cue-phase read-back and keep it on the self term) stands as the way to get 80 of 80 with those constants.
2. Recall can also wait: the loop alone completes the list by 3, 18 and 36 units for lists of 2, 3 and 5 (seed 11, one seed, from the z01 arm). A V_m later than the 10 units of the standard cue, or the performance read at the time the smallest Y crosses .165, would perform the list from a short burst. That is an inference from the series, not a performed run, and it changes what the 10-unit cue means; the RDR would have to say so and test it with the same rows.
3. Assumption 7's claim ("a brief top-down burst loads the gradient and working memory holds it") splits in two: the hold half is true in this build (Y at .83 or more, X rising, the order intact to 60 units), the load half is false for the printed gate. Criterion (a) arm a2 should be run with the cue-phase read-back ungated or read at the loop's completion time, and should record, as this spike does, the smallest Y at V_m: it separates performed from not performed with no overlap.
