# KG14 Figs 6A, 7A, 8A: is the miss one of units? Expectation, written before the fit

2026-12-25, lamina-tj7.13, item 1 of the recheck list. Exploratory: it closes nothing and changes no grade.

page_view: Kazerounian and Grossberg 2014 p. 10 (eqs 2, 6, 7, 8), p. 13 (Fig 6: panel A axis x 10^-4, t = 1.4859).

Question. At the A panels only item 1 has been presented and chunk activity is near 1e-3. Can one time constant tau (printed 4) and one multiplier s on the bottom-up drive (printed B = 3, so s = 1) fit the activity of the item-1 chunks in all three panels?

Data. Marker centres are measured again from the images embedded in the PDF, because the digitized 1-chunk values in `../data/ref.tsv` read 3 to 4 percent below the page. Seen before writing this: by eye, 14.2, 10.2 and 8.9 (x 10^-4).

Model. Eqs 2 and 6 with item 1 only, including the self-excitation. The four unprinted gains enter only through inhibition. That is bounded by the figure itself: chunks without item 1 sit near -0.2, -0.1 and -0.05 (x 10^-4). The fit is made with no inhibition and with the largest masking those silent chunks allow.

Expected.

1. The printed pair (tau 4, s 1) is about 3 times too high in every panel.
2. A free pair fits the three panels within 1 percent, with tau near 2 and s near .15. Three points and two parameters make this a weak test.
3. With tau held at 4 and s free, the largest deviation is near 1.5 percent, against a measurement error to be stated from the axis lines and the spread between chunks.
4. The pair from the A panels predicts the item-1 1-chunk of Figs 7B (t = 2.5265) and 8B (t = 2.6265), not used in the fit, within 5 percent.
5. No pair changes the ratios between chunk sizes, 1 : .80 : .56 : .44 in the figure against 1 : .50 : .33 : .25 in print.

How it will be read. If 2 and 4 hold, the 1-chunk magnitude can be explained by scale alone. If s alone (tau 4) fits within the measurement error, the earlier statement that the figures exclude the printed tau is withdrawn. If 2 or 4 fails, scale does not explain the magnitude. In every case 5 stands as a separate miss unless a weight reading other than eq 8 accounts for it.
