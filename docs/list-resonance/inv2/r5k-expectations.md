# R5 on KG14's clock (r5k), expectations written 2026-12-21 before any run

The arm i180 asked for from the held list: R5's "none" cell with an item every 1.5 time units (KG14's clock, as the bullock seat reads KG14) against lamina's every 5, and the read-back into layer 6 closed while the prefix's items are presented. Delays 0 and 32, the same 17 pairs.

How it is run. The production probe (`ResonantList.probePerformed`) fixes the interval at `ListParseProtocol.IOI` = 5 and keeps the read-back open throughout, and src/main is not changed for this arm. The run goes through `ProbeClock` (src/test, package listparse), a copy of the probe loop up to its second reading. It has two levers: the interval, as a float, and the read-back current, skipped while it is closed. Each item is a pulse of one unit, as in the print. Prefix item q starts at round(q * 1.5 * spu) steps, and the final item starts `delay` units after the prefix's last item would have ended its slot (onset = len * 1.5 + delay units). "Closed during presentation" is read as closed from the first item until the last prefix item's pulse ends, then open through the delay and after the final item. A second reading, closed until the final item's onset, is run at d = 32 only; at d = 0 the two differ by half a unit. The training and the b1 rows are unchanged: they were made at interval 5, and this arm changes the test presentation only.

Controls, before anything is read:
- CLOCKCHECK: at interval 5 with the read-back open, ProbeClock must equal the production probe bit for bit, on the screen of every non-miss pair (C1, P alone, delay 0, read 10 units after onset) and on G at +20 at d = 0 and 32 for every passed pair. One mismatch and nothing is read.
- The screen is rerun at the new clock and the same read-back closing, and reported per pair as clockScreen. The 17 pairs are R5's set; a pair that fails the screen at the new clock is reported and scored separately.
- A reference run at interval 5 with the read-back closed during presentation, so that the clock and the read-back closing can be told apart.

Recorded: P and L (best twins) and the top outsider at the final item's onset; L leading and above .2 at +1.5, +5, +10, +20, +40 (+60 kept); the winner and its item set at each readout, and whether it codes an item that was not presented.

My expectations:
- Screen at the new clock: at least 14 of the 17 still pass. The screen is P alone, and a faster clock with the read-back closed changes how deep the prefix is in working memory, not which chunk codes it.
- d = 0: P is below .2 at onset in most pairs (at least 12 of 17). The prefix lasts 1.5 units per item, and in R5 a chunk takes several units to rise. L leads and is above .2 at +5 in at least 9 of 17, and in fewer than 5 of 17 at +1.5. This is i180's expectation too, and I agree with it.
- d = 0, unpresented items: in R5 the three d = 0 holders were 4-item supersets with an item that was never presented. On the faster clock I expect 1 to 4 pairs with a winner above .2 that codes an unpresented item, at some readout from +5 to +20.
- d = 32: the prefix commits during the delay, and the field looks like r5c's "none". P is near .23 at onset (z_J's equilibrium, measured in R3), and L is above .2 at +10 in no more than 4 of 17. Closing the read-back until onset changes P at onset by under .01, because the hold is z_J (GateDrain: holding the read-back's gate moves the own chunk by under .002).
- Reference (interval 5, read-back closed during presentation): within a few pairs of R5's "none" at both delays. If it moves more than that, the read-back during presentation, not the clock, carries the effect.

Refutations: P at or above .2 at onset in most pairs at d = 0; L leading above .2 at +5 in fewer than 9 of 17 at d = 0; L above .2 at +10 in more than 4 of 17 at d = 32.
