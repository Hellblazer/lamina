# Spike C: takeover without gates (RDR-103 critical assumption 10)

Bead lamina-uii. Code: `src/test/java/com/hellblazer/lamina/cortical/kg14/spike/TransferSpike.java`. Seeds 11 to 18; five prefix pairs per draw (P of 2 to 4 items, L = P plus one item; ten lists, all item sets distinct), trained by RDR-099's learner as in RDR-102 (`ListRecallStudy.train`), then the frozen field, learning off.

## Expectation and falsifier (written before the run)

Setting. KG14's own field, open loop, no habituative gate anywhere, KG14's own item working memory driven by the print's pulses (alpha .75, beta .75). P's items at the print's timing; the final item at onset `|P| * 1.5 + d`, so that d is silence added to the normal gap and d = 0 is L presented in the ordinary way. d on RDR-103's grid {0, .5, 1, 2, 4, 8, 16, 32} time units. Read at the final onset (before the final item acts) and 10 units after: the largest chunk and its class (P's committed chunk, L's, another list's, none above .2). A P-alone run read at the time the final item would have come gives the early-winner rate.

Expectation (KG14 Figs 6 and 7, research-21). Once L is complete, L's chunk overtakes P's under masking alone, with no gate.

Falsifier. P's chunk holds at every delay on the grid: no pair at any delay goes from P leading at the final onset to L leading 10 units later.

What it means for criterion (c). If the overtake occurs without gates, control C1 would show transfer, and criterion (c) as written (outcome T2) cannot credit the gates. The delays at which the prefix keeps the lead are the delays at which a gate could be credited. This spike is open loop on KG14's own items; criterion (c)'s C1 has the loop closed, driven by LIST PARSE's X (spike D bears on that amplitude), so a C1 outcome can differ in degree.

Recorded per pair and delay: the leader and its class at the onset and after 10 units, the largest chunk of P and of L at both times, the tag (list index) of the leader, and the time after the onset at which L's chunk first exceeds P's above .2.

Method details fixed after a one-seed trial of the harness and before the scored run (the trial's numbers are not used):

- The delay grid is RDR-103's, with 1.5, 2.5, 3, 3.5, 5 and 6 added, because the prefix chunk was still rising when the final item arrived at d = 2 and had formed by d = 4 in the trial; the RDR's eight delays are marked in the table.
- Chunks of one item set that learned together have equal weights and equal c to float noise, so the largest chunk can be an untagged twin of P's committed chunk. The class by committed chunks is therefore tie-tolerant (P's best within 1e-5 of the largest is P); a second class by the leader's item set (P's set, L's set, a larger set containing P, another set) is reported beside it and does not depend on commitment.
- A pair whose P or L has no committed chunk stays in the count as a miss. A P-alone run, read where the final item would have come, gives the early-winner rate without a final item.

## Result

Run on chas (`lab-m`, 3.5 minutes after the grant; `host.txt`). Seeds 11 to 18, 8 draws, 40 pairs, all draws settled, every pair had a committed chunk for both P and L. Delays: 14 (RDR-103's eight and the six added), 40 pairs each, plus 40 P-alone runs. `transfer.tsv` has every pair, delay and reading; `transfer.out` has the two summary tables. The delays of RDR-103's grid are 0, .5, 1, 2, 4, 8, 16 and 32.

The expectation failed and the falsifier held: no pair at any delay goes from P leading at the final onset to L leading 10 units later.

By committed chunks (tie-tolerant), counts of 40 pairs:

| delay | P leads at onset (>.2) | L leads at onset | P leads +10 | L leads +10 | other or none +10 | P at onset and L at +10 |
| --- | --- | --- | --- | --- | --- | --- |
| 0 | 0 | 0 | 0 | 38 | 2 | 0 |
| .5, 1 | 0 | 0 | 0 | 38 | 2 | 0 |
| 1.5 | 0 | 0 | 2 | 35 | 3 | 0 |
| 2 | 5 | 0 | 9 | 27 | 4 | 0 |
| 2.5 | 8 | 0 | 9 | 27 | 4 | 0 |
| 3 | 8 | 0 | 12 | 22 | 6 | 0 |
| 3.5 | 12 | 0 | 17 | 15 | 8 | 0 |
| 4 | 15 | 0 | 17 | 15 | 8 | 0 |
| 5 | 17 | 0 | 30 | 0 | 10 | 0 |
| 6, 8, 16, 32 | 29 | 0 | 29 | 0 | 11 | 0 |
| P alone | 0 | 0 | 29 | 0 | 11 | 0 |

By the leader's item set the picture is the same (Pset = P's items, Lset = L's, Psup = a larger set containing P that is not L's; the leaders of Psup are untagged chunks): at 6 units and beyond, 29 pairs have Pset leading at onset and 11 have Psup, and every one of the 40 holds its leader through +10. No leader present at the onset (Pset or Psup, any delay) is displaced by L's chunk, in 0 of 560 pair-and-delay reads. L's chunk leads at +10 only where nothing had crossed .2 at the onset, and only at delays up to 4: 38 of 40 at 0 to 1, 27 at 2 to 2.5, 22 at 3, 15 at 3.5 and 4, 0 from 5.

- The race is decided by the time the final item arrives. The median c of the leader at the onset is .018 at d = 2, .045 at 3, .179 at 3.5, .85 at 4 and .92 from 6 on. Once the prefix chunk has captured (c near .85 to .92, the bistable state of eq 6) it holds. L's chunk at that point sits deep below zero and stays there: for the pairs with Pset leading at d = 8, L's best chunk is at c = -2.05 (median; -5.74 to -.87) at the onset and -3.23 (median, at most -2.11) 10 units later. The final item does not lift it, which is the masking hysteresis the cARTWORD probe found.
- d = 0 is L presented in the ordinary way: L's chunk leads at +10 in 38 of 40 pairs (the two others are Psup leaders). That is KG14's own regime of Figs 6 and 7, in which the longer chunk wins by being complete before any chunk has captured. Key Discovery 14 is true there and nowhere else.
- The early-winner rate is capped. P alone, read where the final item would have come, leads with its own set in 29 of 40 pairs (72.5%; 12 of 16 at |P| = 2, 8 of 13 at 3, 9 of 11 at 4) and a superset chunk that no list was committed to leads in the other 11. That is the frozen field's recognition gap (RDR-102: 269 of 300) made worse for a prefix, whose superset is a trained list.
- Time to the first lead of L over P above .2 (264 pair-and-delay reads where it occurs, all in cases that had no leader at the onset), `cross_time` in the tsv: 1.1 to 5.1 units after the onset.

## What it means for RDR-103

Control C1 would not show transfer with no gates on this field, at any delay on the grid, and the transfer cannot appear from a leader that has captured: Critical Assumption 10 is true in the form criterion (c) needs. Criterion (c) can credit the gates (outcome T2 is not expected), and Key Discovery 14 and its mitigation ("KG14's masking gives the takeover without any gate") should be narrowed: masking gives the takeover only while no chunk has crossed .2, which at d = 0 to 4 is not a transfer by the RDR's own definition (P's chunk must be the largest chunk above .2 at the onset). Recommendations:

1. Reword Key Discovery 14 and Critical Assumption 10 as above: the takeover of the longer chunk without gates is the complete-before-capture case, d up to about 4 time units here; from 5 on the prefix holds in all 40 pairs.
2. The 90% transfer bar cannot be met on this draw. The early-winner rate tops out at 72.5% (29 of 40) because the frozen field leads with a superset chunk for 11 prefixes, so even a perfect gate yields at most 72.5% transfers and the d_in rule (at least 90% of calibration pairs) finds no d_in: T4 by construction. Either screen the pairs on the P-alone readout (keep a pair only where P's committed chunk leads when P is presented alone; a pair that fails is a miss in the early-winner rate, reported, not a miss of transfer) or lower the bar and the d_in rule to the rate that the early winner allows. The RDR's own line, that the early-winner rate is reported "because a low rate empties the test", is this case.
3. Expect the gate to have two things to do, not one: collapse the leader (c at .85 to .92, self-excitation holding it) and let L's chunk climb back from c between -.9 and -5.7 at d = 8 (hysteresis). The first is what the gate on the self term does (spike A, `self`: z at .016 to .04). The second is not addressed by any gate; if criterion (c) ends T4 with L's c recorded far below zero, the read is hysteresis, and the RDR's risk bullet for it is the right place. This spike is open loop on KG14's own items; with the loop closed and X driving the chunks (spike D), the amplitudes differ and so can the numbers.
4. d_in on the grid, if the bar is relaxed, is not below 5: the delays 6 and above give a captured leader in 29 of 40 pairs; at 4 and below the prefix has not captured in a large part of the pairs (the leader at onset is none in 16 to 40 of 40 at d = 4 to 0).
