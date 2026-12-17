# Gain test, revised: result

Descriptive, outside the verdict (lamina-uii.1.5.7). Run at 937f438 on chas (x86_64, OpenJDK 25.0.5.1, 8 threads), 11:17 to 14:56 on
2026-12-17. Records: `lists.tsv` (one row per seed, list, gain and arm, with every reading), `read.txt` (the reader's output),
`host.txt`, `lab-remote.log`. The expectations were committed before the run in `EXPECT.md`.

The control passes: LOOP's recognition at +10 equals the sweep's settled recognition on all 560 list-gain cells.

Both expectations fail.

H1 fails on the hold clause. At the calibrated gain (1/4 of .0845), G recognizes 42 lists by +40 and NORB 50, within the 8 allowed, but G holds
10 and NORB 4, an advantage of 6 against the 4 allowed.

H2 fails at 1/2 (g = .042). G recognizes 47 lists by +40 and holds 18; NORB holds 6, an advantage of 12. On the 44 lists both arms recognize
by +40, G holds 17 and NORB 5, so the advantage is not only recognition carried into the count. At 1/4 the same comparison is 5 against 1
on 34 lists. By `EXPECT.md`'s reading, the limit found at the calibrated gain is in part a choice of calibration: doubling the gain gives the
read-back a hold advantage of 12 lists while G still recognizes more than half.

What the advantage amounts to. G holds 18 of 80 lists at 1/2, 23 percent, and at most 22 at any gain. Held as a share of recognized lists,
G never passes .47. From gain 1 upward the read-back adds nothing (advantage +2, -3, -4, -2), and at 1/8 it costs 11 lists. LOOP, the sweep's
circuit with zero rows, holds 68 of its 70 recognitions at 1/8 and 49 of 57 at 1/4: the circuit without learned rows keeps its winner far
better than either gated arm.

Limits, from `EXPECT.md`: the rows are learned at .021 and do not adapt to the probe's gain; 80 calibration lists; the thresholds are
conventions; a change of winner between readings 5 units apart is not seen. This run decides nothing about RDR-103's verdict.
