# Post-Mortem: RDR-102 list store and recall

## RDR Summary

RDR-102 asked the circuit to learn a list and later replay it from a cue alone. The KG14 learner commits a chunk to each list, an outstar row from that chunk into layer 6 stores the list's item pattern, and cueing the chunk reads the pattern back so that LIST PARSE's motor side performs it. The bar was declared before any scored run: the lower end of the Wilson interval for exact replay at least .95, on draws of 10 lists of 2 to 5 items over 6 items, with an M = 0 cue and an unlearned chunk as controls.

## Implementation Status

Implemented. The bar was met four times: run 1 (first design), run 2 (KG14's chunk cell drives the read-back), run 3 (FP32) and run 4 (hashed list seeds), each 300 of 300 lists exact, [.959, 1.000], with both controls silent. Records are in `docs/list-store-recall/`; the RDR's Key Discoveries 1 to 18 cite them.

## What Diverged from the Plan

- The lists of runs 1 to 3 repeated. Adjacent seeds gave overlapping list streams, so the 300 lists were 76 distinct ordered lists over 38 item sets, and 290 of the 300 recurred in another draw. It was found after acceptance, by counting `draws.tsv`. Bead lamina-lja hashed the seed (7ab218d) and run 4 met the bar on 221 distinct lists, about what independent draws give. Every record made before 7ab218d needs its own revision to reproduce.
- Eq 3's top-down term had to stay off during the store. The RDR planned to test the omission as a neutral reading; with the term on at full f1 the rows changed by 2.7 to 3.5 times the largest tap and 0 of 80 lists replayed (Key Discovery 13). The omission is now an engineered departure. The print's own gate, f1 near 1e-3, was not run.
- Scope beyond 6 items was refuted in part after acceptance. At 7 items every list replays, but 3 of 8 draws do not settle in 40 passes; at 8 items no draw finished (Key Discovery 17). The claim stays at 6 items. The settling question is lamina-ufx.
- Four critical assumptions were accepted as assumed and verified afterwards by spikes (cue form, splitting, rest between presentations) or refuted in part (scope). None changed a decision.

## What Was Learned

- Count the distinct items in a study's draws before scoring it. The Wilson interval treats instances as independent; with 76 distinct lists in 300 it overstated the evidence, and nothing in the protocol would have caught it. A one-line count of the lists column found it.
- A reading the print leaves open can be the thing that decides the result, and the cheap check is to turn it on. The top-down term took one run to refute, after the design had rested on its omission.
- Settling, not replay, is what fails first as the field grows. Every chunk the learner commits replays its list, but 3 of 8 draws at 7 items do not settle. Whether the settling rule is too strict for the larger field or the learner commits sibling chunks without end is not examined (lamina-ufx).
- The bar is a within-field bar. Its unit is the list, and lists of one draw share a field; taken over draws, 30 of 30 gives a lower bound of .70, not .95. State the unit of a bar's interval when it is declared.
- Recognition is a separate question from replay. The frozen field recognizes 250 to 269 of 300 lists (lamina-kz3), and recall does not depend on it, because the cue names the chunk.

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Unvalidated assumption | 2 | That the list draws were independent; that omitting eq 3's term in the store is neutral | Yes: count distinct lists, and run the term on, before the first scored run |
| Deferred critical constraint | 1 | Scope beyond 6 items left assumed at acceptance | Recorded at acceptance; measured afterwards |

## Follow-ups

- lamina-ufx: the KG14 learner does not settle at 7 items.
- lamina-kz3: the frozen field's recognition gap.
- The print's gate with eq 3's term on during the store, not run.
- Closing layer 6 back to the field is RDR-103 (lamina-uii).
