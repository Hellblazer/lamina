# r3b expectations, written 2026-12-21 before reading any r3b output

Harness: LoopRaiseArms. The store loop runs on the RDR-102 default rows with seeds 11-18, and the read-back is computed on the test side.
Arm G must reproduce Engine.readBack, with gErr at or below 1e-6. If it does not, every other arm is void.
Readings are taken at 5L (store's readout) and at 5L+10.

Arms and what I expect:
- OFF: matches 1b's arm A. 3-item lists: the committed chunk is low at 5L (about .008), crosses later, and is above .2 at 5L+10 in most lists.
- G: matches 1b's arm B.
  - 3-item lists: the committed chunk crosses before 5L, in 7 of 9 on seeds 11-12.
  - 4- and 5-item lists: the first crosser holds list positions 1-3 but not position 4, and crosses before item 4's onset (t = 15). This is the analytic seat's prediction; I expect it in most of these lists.
  - The committed chunk does not cross by 5L+10 on 4- and 5-item lists. It is masked, and its recovery time constant is about 8 units.
- OWN: the loop proper, with no crowd.
  - The early ignition goes away (the crowd's read-back is what makes it), so first crossings come later, near OFF's times.
  - The committed chunk is helped modestly, because its own row reads back only once it is above 0.
  - 4- and 5-item lists are restored to about OFF's level.
- LEARNED: between OWN and G. The learned rows are a handful (about 10 per seed), so this should look like OWN, perhaps a little earlier.
- H.1, H.3, H.5: as the half-maximum rises, the crowd's read-back falls, because most chunks sit well below .1 during the prefix.
  - H.1 is still close to G on the early ignition.
  - H.3 and H.5 look like OFF or OWN, and keep part of the 3-item gain only if the committed chunk is above about .3 before 5L.
  - Falsifier for the scale account: H.5 still shows early first crossings (before t = 15) on 4- and 5-item lists.

The settled reading at 5L+10 under OFF: I expect it to close most of the gap between OFF and G on 3-item lists. If so, "G helps 3-item lists" was partly an effect of where the readout falls.
