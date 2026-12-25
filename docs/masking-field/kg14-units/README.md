# KG14 Figs 6A, 7A, 8A: the miss is not one of units

2026-12-25, lamina-tj7.13. Exploratory. The [expectation](expectation.md) was committed before the fit (cdec90c); `fit.py` is the script and `fit.txt` its output.

page_view: Kazerounian and Grossberg 2014 pp. 10 and 13 (eqs 2, 6, 7 and 8; Fig 6 with its axes); the first panels of Figs 7 and 8 (pp. 14 and 15) as the images embedded in the PDF.

At these three times only item 1 has been presented. The four unprinted gains then act only through inhibition, and the figure bounds that: chunks without item 1 sit at -0.06, -0.09 and -0.20 (x 10^-4), against 8.9, 10.1 and 14.2 for the 1-chunk.

| Change allowed | Time constant (print 4) | Drive multiplier (print 1) | Largest miss, A panels | Held out: Figs 7B, 8B |
| --- | --- | --- | --- | --- |
| None | 4 | 1 | 3.2 to 3.3 times too high | |
| Drive only | 4 | .31 | 1.5 to 2.0% | 8 to 15% |
| Time constant only | 13 | 1 | 2.4 to 2.9% | 12 to 20% |
| Both | 1.5 to 1.8 | .13 to .15 | under .1% | 1.3 to 5.6% |

Ranges run between the fit with the largest masking the silent chunks allow and the fit with none.

The measurement is good to well under 1 percent: the growth from Fig 8A to Fig 6A is 1.588 with a standard deviation of .006 over the 49 chunks that contain item 1. The printed time constant gives 1.647 once the drive is scaled to match. So one rescaling, of activity or of time, does not explain the figure.

Rescaling both fits the 1-chunk but not the field. Fitted alone with no inhibition, sizes 1 to 4 need nearly the same time constant (1.5 to 1.6) and drive multipliers of .129, .211, .222 and .222. The 1-chunk needs about 40 percent less than the others. The ratios between sizes in the figure are 1 : .77 : .54 : .42, against 1 : .50 : .33 : .25 from eq 8.

Against the expectation: 1, 2, 3 and 5 held, with the time constant a little below the expected 2. Item 4 held with masking (1.3 and 1.5 percent) and narrowly failed without it (4.6 and 5.6 against the bar of 5).

What this supports. The printed equations miss the A panels at any values of the four gains, because the gains can act there only through an inhibition that the figure shows to be small. That part no longer rests on a finite grid. To meet the panels, the time constant, the drive and the relative weight of the 1-chunk would all have to depart from print. It says nothing new about the later panels or about selection, where the record is still the finite search. It assumes eq 2's item trace, which reaches the plotted plateau near .0058, and a mean weight of 1/|J|.

Not planned from this: a change to `Kg14Params`, or a further search for the figure's constants, which RDR-100 rules out.
