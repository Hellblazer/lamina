# Read-back during storage at the paper's strength: expectation, written before the run

2026-12-25, lamina-tj7.13, item 2 of the recheck list. Exploratory: it closes nothing and changes no grade or RDR status.

Question. RDR-102 Key Discovery 13 found that replay falls from 80 of 80 lists to 0 of 80 when eq 3's read-back term is on during storage. The term's gate f1 was at least .999999. Does replay also fail with f1 at the level the G08 circuit itself reaches?

Setup. The same seeds (11 to 18, 80 lists), store, recall and motor as Key Discovery 13. The only change is f1, held constant over the window for the committed chunk. Rows are iterated until no tap moves by more than 1e-6, or 60 presentations.

Levels of f1, from f1 = C^3 / (1e-18 + C^3) at chunk activities measured in this repository (`docs/masking-field/listparse-selectivity.md`):

- .0015: the peak of the smaller field (C = 1.15e-7).
- .0058: the peak of the four-item field (C = 1.8e-7).
- .014: the highest peak seen while it learns (C = 2.42e-7).
- .03, .1 and .3: above the paper's range, to find where replay breaks.
- 1: the control. It must give 0 of 80 again, or the run is not a repeat of Key Discovery 13.

Holding f1 at its peak for the whole window overstates the paper's read-back, so a pass at these levels is conservative.

Expected. In the first pass of Key Discovery 13 a drive of .001 moved the rows by 2 to 4 percent of a largest tap near .3, so a unit of drive moves a tap by about 9. The loop from row to layer 6 and back then has a gain near 9 f1.

1. Row differences near 1.4 percent of the largest tap at .0015, 5 percent at .0058 and 15 percent at .014.
2. Exact replay stays at 80 of 80 at all three, because the added drive is proportional to the row and keeps its order.
3. Replay breaks where the gain passes 1, near f1 = .1: intact at .03, gone at .3.
4. The control gives 0 of 80.

How it will be read. If 2 and 4 hold, the finding "read-back destroys replay" applies to full strength only, and leaving the term out during storage is not needed for replay at the paper's strength. The rows would still differ by more than the 1 percent tolerance declared for Critical Assumption 9, so that assumption stays refuted. If replay falls below 80 of 80 at any of the first three levels, the omission is load-bearing in the paper's regime too.
