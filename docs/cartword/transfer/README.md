# cARTWORD transfer probe rebuilt: the negative stands in 34 of 36 conditions

2026-12-25, lamina-tj7.13. Exploratory. The [rule and expectation](expectation.md) were committed before the run (419e456). `run.sh` runs `CartwordTransferProbe`; `conditions.tsv` and `trials.tsv` are its output.

The [capability record](../capability/README.md#transfer-probe-no-resonant-transfer-in-36-conditions) reports that the word chunk never overtakes a rival word's chunk that leads when the final item arrives. Its code and scoring rule were not kept and it had no positive control. This run has both.

| Final onset | Conditions | Transfers, of rival-led trials | Control: transfers with the rival's input cut, or its masking removed | Reading |
| --- | --- | --- | --- | --- |
| 130 and 160 ms | 24 | 0 of 1,012 | all rival-led trials, under either cut, in all 24 | No transfer |
| 100 ms | 10 | 0 of 422 | all rival-led trials, under either cut, in all 10 | No transfer |
| 100 ms, reading P, gate at half speed | 1 | 1 of 43 | 43 and 43 of 43 | A transfer occurs |
| 100 ms, reading A, gate at half speed | 1 | 0 of 42 | 4 and 0 of 42 | The control fails, so it says nothing |

The conditions reuse the same 100 trials, so the totals are not that many independent cases. Each condition has 42 or 43 rival-led trials.

The one transfer is the closest call of the run. The rival led by .0011 at the onset, the smallest lead among all 1,519 rival-led cases, and a singleton led both list chunks. The word chunk ended .88 above the rival. In the next closest cases, with leads of .0024, the rival kept its lead throughout. So an almost tied race at 100 ms can still go to the word chunk. No rival that led all seven chunks was overtaken by the word chunk in any condition.

Against the expectation: 1 and 2 held. Item 3 was wrong: at 100 ms in reading A the control fails only at half speed and passes at the other three. Item 4 held except in reading A at half speed, where the restored count is 0 and not 58: there the trials the word chunk led at the onset end with a singleton on top, of an item that is not in the word. The cause was not traced.

Limits.

- This is a rebuild and not a rerun. The recorded rival-lead counts were 54 to 56 of 100; here they are 42 or 43. The recorded closest margins at 130 and 160 ms were -.43 to -.65; here the closest is -.18.
- The four scalings multiply eps, lambda and mu together. That changes how fast the gate Z^L moves and not where it settles, so they test the gate's speed only.
- Reading P is the printed one, D the default and A the one fitted to the figures.
- The arrangement is two words of equal length that share item 1. It does not test the hand-over from a short chunk to a longer one, which is the published case.

What it changes. "No transfer in 36 conditions" should read: no transfer in 34 conditions, one transfer from a near tie, and one condition without a valid control. The conclusion that a rival with an established lead holds it stands, now with a control that shows the scoring can see a transfer.
