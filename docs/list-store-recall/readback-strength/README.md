# Read-back during storage: replay fails only far above the paper's strength

2026-12-25, lamina-tj7.13. Exploratory. The [expectation](expectation.md) was committed before the run (bf7d4a2). `run.sh` runs `ReadbackStrength`; `summary.txt` and `lists.tsv` are its output.

RDR-102 Key Discovery 13 stored lists with eq 3's read-back term at full strength (f1 of at least .999999), and no list could be replayed. This run repeats it on the same 80 lists (seeds 11 to 18) with f1 held at lower levels.

| f1 | Exact replay | With held noise | Largest row difference, share of the largest tap | Lists whose rows had not settled after 60 presentations |
| --- | --- | --- | --- | --- |
| 0 (term off) | 80 of 80 | 80 of 80 | 0 | 0 |
| .0015 | 80 of 80 | 80 of 80 | .008 | 0 |
| .0058 | 80 of 80 | 80 of 80 | .024 | 0 |
| .014 | 80 of 80 | 80 of 80 | .060 | 0 |
| .03 | 80 of 80 | 80 of 80 | .130 | 0 |
| .1 | 64 of 80 | 62 of 80 | .577 | 37 |
| .3 | 0 of 80 | 0 of 80 | 1.90 | 22 |
| 1 | 0 of 80 | 0 of 80 | 3.50 | 0 |

The levels .0015, .0058 and .014 are the peaks this repository measured in the G08 circuit. The control at 1 reproduces Key Discovery 13: 0 of 80, a row difference of 3.50 and at most 15 presentations. No M = 0 cue and no unlearned chunk performed anything at any level.

At .1 the 16 lists that fail are all the five-item lists; every shorter list replays. Rows were still moving in 37 lists there, so 64 of 80 is the count after 60 presentations and may fall with more.

Against the expectation: 2, 3 and 4 held. Replay is complete at the paper's levels, breaks between .03 and .3, and is gone at full strength. Item 1 was about twice too high (expected .014, .05 and .15; measured .008, .024 and .060).

What this changes. "Read-back during storage destroys replay" is true at full strength and not at the paper's. Leaving the term out during storage is not needed for replay in the paper's regime. Critical Assumption 9 declared a tolerance of .01 for the rows: it holds at .0015 and fails at .0058 and .014, while its other half, replay unchanged, holds at all three.

Limits. f1 is constant over the window, at the peak, so the read-back is stronger than the paper's. The rows are learned with the design's own gate, each presentation starts from rest, and recall uses the working motor, not the printed one. KG14's chunk cell saturates f1 when it is cued, so a store fed by that cell is in the full-strength case, where replay fails.
