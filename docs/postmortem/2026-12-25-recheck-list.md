# Results still to be rechecked, 2026-12-25

The [repository postmortem](2026-12-21-repo-postmortem.md) lists ten groups of results not to be relied on until rechecked. This page says which have been settled since, and what check each of the others needs (bead lamina-tj7.13). It was made by reading the records. The only new checks are one page view and one piece of arithmetic, both named below. No circuit was run for the list and no grade is proposed.

## Settled since the postmortem

| Result | What settled it |
| --- | --- |
| LIST PARSE: the printed model recalls every list (7) | False. The printed motor performs 0 of 300 lists exactly at every length from 2 to 7; the exact recall belongs to the working motor (`docs/list-parse/performance/README.md`, 2026-12-25). |
| Lightness: parameter table paired from garbled text (10) | The constants in `LightnessParams` were compared with Table 1 on the page and all agree. page_view: Hong and Grossberg 2004 p. 800. |
| RDR-103: control C0 (1) | Withdrawn; ledger row r103-13 is graded E. |
| RDR-102: confidence bound computed per list (8) | By arithmetic, the bound does not hold per field. 30 of 30 draws exact gives a Wilson lower bound of .886 at z 1.96 and .700 at the study's z of 3.582, against the bar of .95. All-exact draws would have to number 73 or 244. The 300 of 300 count stands. |
| KG14: chosen gains miss the figure's activity scale (Codex) | Already recorded in RDR-100, Gap 2: 13,600 times deeper than Fig 6A. |

## Partly settled

| Result | Known now | Missing |
| --- | --- | --- |
| RDR-103 criterion (c), no hand-over (1) | A forced hand-over is seen at +10 units in 17 of 17 pairs at delay 32, by a scorer without the .2 floor (`docs/list-resonance/inv2/results.md`). | What keeps the longer chunk from rising for about 40 units. Parked on 2026-12-22 because the loop is this project's assembly, not a published circuit. |
| cARTWORD, no transfer in 36 conditions (2) | A positive control exists and is tracked: with the rival's bottom-up input or its masking cut, the word chunk wins 42 or 43 of 42 or 43 trials at onsets 130 and 160. | The 36 conditions themselves. Their code was never committed. |
| LAMINART, attention gives no enhancement (6) | The blank run is done at the printed peak. With V2, Fig 5 shows almost only suppression; with V1 alone attention raises the attended cells. | A sweep of attention strength. |
| LAMINART, capability bar met at K = 2 (6) | Rescored under the later rules, C1 and C2a are undecided at the recorded sample sizes. | More samples for both, and a graded test for C3. |

## Not rechecked, in the proposed order

| Order | Result | Check |
| --- | --- | --- |
| 1 | KG14 Figs 6 to 8 do not reproduce at any gains; RDR-100's decision rests on it (3) | Early panels done, 2026-12-25: not a matter of units, and there the miss holds at any gains (`docs/masking-field/kg14-units/README.md`). For the later panels and selection the claim is still only "none in the searched grid". |
| 2 | RDR-102, read-back at full strength destroys replay (8) | Done, 2026-12-25: true at full strength only. At the paper's strength (f1 .0015 to .014) all 80 lists replay; replay breaks between .03 and .3 (`docs/list-store-recall/readback-strength/README.md`). |
| 3 | cARTWORD, no transfer (2) | Done, 2026-12-25: rebuilt with a declared rule and a control in every condition. No transfer in 34 of 36; one transfer from a near tie at 100 ms, and one condition where the control fails (`docs/cartword/transfer/README.md`). |
| 4 | RDR-098, "spread closed" (5) | Done, 2026-12-25: with activity on the line required too, none of the ten settings passes on either figure, nor does any of the 174 converged saved states (`docs/laminart/rdr-098/on-line/README.md`). |
| 5 | KG14 fails at 2,080 chunks and above (9) | Done, 2026-12-25. The premise was wrong: the tested fields already had the paper's balanced weights. Over 100 new draws the failure stands and starts at 205 chunks; at 3,609 it takes 28 to 52 draws of 100, depending on how the vector is drawn (`docs/masking-field/kg14-draws/README.md`). |
| 6 | LIST PARSE, why the printed motor perseverates (7) | Done, 2026-12-25. The printed equations do it: same repeat in double at three step sizes and by the paper's Runge-Kutta method, and a floor of 1e-6 does not stop it, because the plan cells never fall that low (`docs/list-parse/performance/perseveration/README.md`). |
| 7 | Lightness, black-frame bound .1007 against .1 (10) | Closed, 2026-12-25, without the finer grid. On 48 displays the change is .0962 [.0936, .0988], so the average is under the bar and 12 displays were too few to show it; the declared 12-display test stays a miss. The run at twice the resolution was stopped before it returned a result (`docs/lightness/black-frame/README.md`). |
| 8 | LAMINART C1, C2a and C3 at K = 2, and the attention sweep (6) | As in the table above. |
| 9 | RDR-099, learns a chunk for each list (4) | Done, 2026-12-26: it needs the teacher. Without the name of the list 44 to 51 of 205 are recognized, against 37 to 42 before learning and 205 with the name, on three seeds (`docs/masking-field/rdr-099/capability/calibrated-start/no-identity/README.md`). |

Three need reading before any run: LIST PARSE's rate constant, fitted at ten times the print (compare the time unit in Bullock and Grossberg 1988); the claim that KG14 and LIST PARSE learn too slowly (LIST PARSE's learning case was never run); and the filling-in boundary scale, which the paper does not print and which may have to stay an engineered choice.

Two Codex findings also remain unchecked: that RDR-093's 163 figure matches followed tolerance changes and regenerated expectations, and that RDR-097 read an unstable state as converged.

## Rules for the runs

A negative that is to close an RDR question needs a registration committed before the run, with a positive control through the same scorer, and the audit role runs it (RDR-106, closing claims amendment). Runs made to find out what is going on are exploratory: their expectation is written first and they close nothing.
