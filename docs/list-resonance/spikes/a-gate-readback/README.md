# Spike A: the per-chunk gate against the recall read-back (RDR-103 critical assumption 7)

Bead lamina-uii. Code: `src/test/java/com/hellblazer/lamina/cortical/listparse/spike/GateRecallSpike.java`. Seeds 11 to 18 (calibration seeds), 80 lists, RDR-102's trained draws, default store, standard cue (I = 1 held 15, V_m at 10, noise .015, dt 5e-4).

## Expectation and falsifier (written before the run)

Expectation. The gate of GM00 eq A5 with KG14's constants (eps .01, lambda .1, mu 3, depleted by [c_J]+) multiplies the cued chunk's read-back. The cued cell sits near c = .958, which drives z toward eps / (eps + lambda c + mu c^2), about .0035, at a rate of about 2.9 per unit, within about 2 units (103-research-22). The read-back would fall under 1% before layer 6's Y crosses .165, so exact replay falls below 80 of 80.

Falsifier. Exact replay 80 of 80 on seeds 11 to 18 with the gate on, at the standard cue form and hold.

Arms, each a separate run of the same trained draws and rows:

- control: z held at 1. Must equal `ListRecall.run` sequence for sequence on every draw and give 80 of 80.
- readback: z integrated alongside the cue by operator splitting and multiplying the read-back, `Y_i += dt (1 - Y_i) sum_J f1(c_J) z_J M_Ji`.
- self: z multiplies KG14's self-excitation only (the read-back ungated), as the Euler term `dt/4 (1 - c)(z - 1) R D |J| f(c)` added after the step from the state the step read.
- both: the RDR's design, the two together.

Recorded per list: exact and held-noise replay, M = 0 cues that performed, and, from the first readout, the time z of the cued chunk crosses .5 and .01, the time the first Y_i crosses .165 and the time every Y_i of the list's items has crossed .165 (the worst over the list's committed chunks; `never` when a chunk did not cross). `zt.tsv` has z of the cued chunk at fixed times, averaged over the learned members of a draw.

## Result

Run on qwent (`lab-m`, `host.txt`; 19 minutes; the rev in `host.txt` is the checkout's HEAD, the spike code was in the working tree and is in the commit that adds this record). Seeds 11 to 18, 8 draws, 80 lists, all draws settled. As in every record on these seeds, adjacent seeds repeat lists (bead lamina-lja): the 80 instances are not 80 independent lists.

| arm | exact | held noise | M = 0 cues performing | unlearned chunk performing |
| --- | --- | --- | --- | --- |
| control (z = 1) | 80 of 80 | 80 of 80 | 0 | 0 of 8 draws |
| readback (z multiplies the read-back) | 0 of 80 | 0 of 80 | 0 | 0 of 8 draws |
| self (z multiplies the self term only) | 80 of 80 | 80 of 80 | 0 | 0 of 8 draws |
| both (the RDR's design) | 0 of 80 | 0 of 80 | 0 | 0 of 8 draws |

The control equals `ListRecall.run` sequence for sequence in 8 of 8 draws, so the copy of the loop is the recall of RDR-102 with the gate off.

The expectation held and the falsifier did not fire: with the gate on the read-back, exact replay is 0 of 80, not 80 of 80. The mechanism differs from the one the expectation named.

- z of the cued chunk (`zt.tsv`, mean over the 8 draws): .944 at .5 units, .325 at 1, .022 at 2, .0046 at 3, .0035 from 4 on. z crosses .5 at .70 to .99 units and .01 at 2.21 to 2.53 units, after the cue starts. That is the depletion Key Discovery 15 estimated ("within about 2 units").
- The first Y_i crosses .165 at .64 to .88 units, about when z crosses .5, so the first item is loaded before the gate shuts. The rest of the list is not: Y at the step V_m rises, for a list of 5, is .217 .165 .115 .069 .027 with the read-back gated and .791 .722 .616 .456 .224 with z held at 1 (the same ratios at every length: first item .21 to .22 against .74 to .79). The time every Y_i of the list has crossed .165 is 19.8 to 48.2 units, after V_m has risen at 10, and only by the X-Y loop.
- The motor side performs one item, the first, in all 80 lists (`performed_first_chunk_readback`, 17 to 26 lists at each length 2 to 5).
- The read-back is cut because the integral of z over the cue is about .7 unit against the cue's 15, and Y_i = 1 - exp(-M_i times that integral) is far below the level the motor threshold and the gradient need.
- The self arm: z of the cued chunk settles at .016 to .04 (it never crosses .01), the chunk's c falls with its self-excitation, and replay is unchanged at 80 of 80, because f1 of eq 4 is saturated for any c above 1e-5 and the read-back is ungated. The gate on the self term alone does not touch recall.

Columns of `gate.tsv`: per arm, exact, held, M = 0 cues performing, layer 6 of the list's items at V_m (list order), the first committed chunk's performed sequence, and (gated arms) tz50, tz01, tY165first, tY165all (worst over the list's committed chunks; `never` when a chunk of the list never reached it).

## What it means for RDR-103

Critical Assumption 7 is false as stated: with the read-back multiplied by the chunk's own transmitter, recall performs the first item and nothing else (0 of 80), and arm a2 of criterion (a) would fail on every list. Recommendation, in order of how little it changes the design:

1. Take the gate off the cue-phase read-back and keep it on the self-excitation (arm self: 80 of 80). Recall then rests on the ungated drive, which is what RDR-102 measured, and the gate does its work through the chunk's own persistence. Key Discovery 1 puts the gate on the top-down output in ARTWORD, so this is a departure and has to be recorded as one; open question 4's reading (A) already makes the cue-phase read-back a volitional drive, and a drive that the gate shuts after .7 unit is not that.
2. If the gated read-back is wanted for the resonance proper (the probe of criterion (c)), apply it only after the cue phase, when layer 6 holds the list, and score recall (a) with the cue-phase read-back ungated. Criterion (a) and (c) then use different read-back forms, which the RDR has to state.
3. Do not retune eps, lambda or mu to make the gated read-back survive: the constants are printed, and the RDR's own rule is that a regression is the finding.

Key Discovery 15's depletion numbers are confirmed (z .5 at about .7 to 1 unit, .01 at about 2.2 to 2.5). Its consequence is not the one drawn: Y of the first item does cross .165 before the gate shuts; it is the later items that never load.
