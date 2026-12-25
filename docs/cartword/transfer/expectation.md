# cARTWORD transfer probe rebuilt: rule and expectation, written before the run

2026-12-25, lamina-tj7.13, item 3 of the recheck list. Exploratory: it closes nothing and changes no grade.

Question. The capability record says the word chunk never overtakes a rival that leads at the final item's onset, in 36 conditions (`../capability/README.md`, "Transfer probe"). The code was not kept, the scoring rule was not written down and there was no positive control. Does the result come back with a declared rule and a control in every condition?

Conditions. As recorded: item 1 at 0 to 50 ms, random noise from 50 to 100 ms, silence, the final item for 50 ms at 100, 130 or 160 ms; readings D, A and P; eps, lambda and mu of eq 19 (Z^L) multiplied together by .5, 1, 2 or 4; 100 trials, words alternating; horizon 600 ms. The trials are those of `CartwordTransferControl`. The record does not say whether the scaling covered one chunk or all; here it covers all seven, because eq 19's constants are shared.

Rule.

- The rival is the other word's list chunk. It leads when its C^L is above the word chunk's at the first step at or after the final onset.
- An overtake is any later step with the word chunk above the rival.
- A transfer is a rival-led trial in which, at 600 ms, the word chunk is the largest of the seven and above gamma_L = .2.
- Restored counts the trials, rival-led or not, in which the word chunk meets that same end condition.
- Trials in which one of the two list chunks is also the largest of all seven at the onset are counted apart, because at 100 ms a singleton often leads.

Positive control, in every condition on the same trials: from the final onset, (a) the rival's bottom-up weights are zeroed, or (b) the rival's masking of the word chunk is removed. A condition can support "no transfer" only if (a) or (b) gives a transfer in at least 90 percent of its rival-led trials.

Seen before writing this: the control at scale 1, where the rival was the largest chunk other than the word's. At 130 and 160 ms it gave 0 transfers with nothing changed and 42 or 43 of 42 or 43 under either cut. At 100 ms it was mixed.

A limit of the design. Multiplying eps, lambda and mu by one factor changes how fast Z^L moves and leaves its resting value at a given C^L unchanged. The four scalings test the gate's speed, not its depth.

Expected.

1. No transfer in the 24 conditions at 130 and 160 ms, and the control passes in all 24.
2. At 100 ms, no transfer when the rival list chunk leads all seven. When a singleton leads, some transfers are possible.
3. At 100 ms the control fails in reading A, so those four conditions say nothing about transfer.
4. Restored equals 100 minus the rival-led count at 130 and 160 ms.

How it will be read. If 1 holds, the recorded negative stands for those 24 conditions. Any transfer at 130 or 160 ms refutes it. For 100 ms the claim is kept only in conditions where the control passes and no transfer occurs.
