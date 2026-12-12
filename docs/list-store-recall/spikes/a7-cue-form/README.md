# RDR-102 critical assumption 7: the form of the cue's input

Declared 2026-12-12, before the run. Bead `lamina-qio`. Seeds 11 to 18 (80 lists), the lists of `ListRecallStudy.lists` as they stand at this commit, the cue held 15 units, everything else as `ListRecall.standard`.

Assumption 7: the cue enters KG14's eq 6 as `4 dc/dt += (1 - c) I`. The print has no input slot. Three forms:

- SHUNT: the shipped form, `4 dc_J/dt += (1 - c_J) I`.
- ADDITIVE: `4 dc_J/dt += I`, no `(1 - c)` factor.
- SURROUND: the cue reaches eq 6 the way an item's drive does. On-centre to the cued chunk, `(1 - c_J) I`, and through the feedforward off-surround to every other chunk, `4 dc_K/dt -= E (c_K + F) L I` for K other than J, with E, F, L the field's `Kg14Params.CHOSEN` (1, 10, 17.78). This is my reading of "a form gated by the off-surround" in the brief: eq 6's off-surround term is `E (c + F)(L Σ_{k∉J} x_k Z_k + H m_J)`, and the cue stands in for `x Z` of the cued chunk's own input. The masking term's `H m_J` is not touched.

Per form, the cue input I is swept over 1e-9, 1e-8, 1e-7, 3e-7, 1e-6, 3e-6, 1e-5, 1e-3, 1 (the standard cue) and 100, held 15 units. The weak-cue edge of a form is the smallest I in the list at which all 80 lists replay; the shipped form's edge is the reference (the sweep in the README had 1e-9: 0 and 1e-5: 80). The M = 0 readout and the unlearned-chunk control are scored at every point.

## Expectation and falsifier

Expectation: at the standard cue (I = 1) both other forms replay 80 of 80, and the weak-cue edge of each equals the shipped form's, because only the cell reaching c of about 1e-6 (f1's half-point) and then c of about 1e-3 (the cell's bistability) matters, and the three forms are the same to first order for small c.

Falsifier: replay below 80 of 80 at the standard cue for either form, or a weak-cue edge that differs from the shipped form's. The M = 0 cues and the unlearned chunk must still perform nothing; one that performs fails the form.

Run: with the other two spikes of `suite6` (`spikes6`). Records: `cue.tsv` (per draw, form and I), `cue.out`.

## Result

Seeds 11 to 18, 8 draws, all settled; 131 committed chunks and 8 unlearned controls cued per point.

The sweep (`cue.out`, `cue.tsv`; `spikes6`, hellmini, rev 079c872 plus the spike code of the a8 commit, host in `host-cue-sweep.txt`). Exact lists of 80, and with noise held from step 0 in brackets:

| I | SHUNT | ADDITIVE | SURROUND |
| --- | --- | --- | --- |
| 1e-9, 1e-8, 1e-7, 3e-7 | 0 (0) | 0 (0) | 0 (0) |
| 1e-6 | 44 (30) | 44 (30) | 44 (30) |
| 3e-6 | 80 (79) | 80 (79) | 80 (79) |
| 1e-5, 1e-3, 1 (standard), 100 | 80 (80) | 80 (80) | 80 (80) |

The M = 0 cues performing and the unlearned chunk performing are 0 at every point of every form. The three forms agree in every cell of the sweep draw by draw, not only in the totals (80 draw and I cells, none differing between forms). The weak-cue edge is the same for all three: the first I with 80 of 80 is 3e-6, and 1e-6 sits on the edge (44 of 80); the first sweep's 1e-9: 0 and 1e-5: 80 are bracketed to between 3e-7 and 3e-6.

The falsifier did not fire: replay is 80 of 80 at the standard cue for both other forms, and the edge is not shifted.

Counts that agree could also come from a form that did nothing, so `cue-trace.out` (`spikes6b`, qwent, rev 7b0ebd0 plus the same spike code with `cueCheck`, `host-cue-trace.txt`) records c: the largest c of the cued cell and the smallest c of any other cell over the run, mean over the committed chunks cued.

| form | I | max c, cued | min c, others | exact of 80 |
| --- | --- | --- | --- | --- |
| SHUNT | 1e-6 | 1.69449e-06 | -1.46864e-11 | 44 |
| SHUNT | 1 | 0.956910 | -2.80927 | 80 |
| ADDITIVE | 1e-6 | 1.69449e-06 | -1.46864e-11 | 44 |
| ADDITIVE | 1 | 0.973322 | -2.80927 | 80 |
| SURROUND | 1e-6 | 1.69449e-06 | -0.000301170 | 44 |
| SURROUND | 1 | 0.956910 | -9.72995 | 80 |

The forms act on c where they should: the additive cue lifts the cued cell to .973 against .957 (it does not saturate at the (1 - c) ceiling), and the off-surround form drives the other chunks to -9.7 against -2.8. At the weak cue the additive and shunting forms are the same to six digits, which is the first-order equivalence the expectation rests on. Replay does not see any of it, because f1 of eq 4 is saturated for any c above 1e-5 and the cell holds after release.

Limits. "Gated by the off-surround" is my reading (above); a form that gates the cue's own drive, for instance by dividing it by the cell's off-surround, was not run. The first run, `spikes6`, hit the 7200 s wall-clock cap of `lab-run` during assumption 10 (the cue sweep took 5398 s) and was stopped; its `host-cue-sweep.txt` has no end line. Assumption 10 and the trace check were rerun as `spikes6b`.

Verdict on assumption 7: verified for the declared recall. The replay and the weak-cue edge do not depend on which of the three input forms is used. What the print leaves open, the form of an external input to eq 6, is not the thing the result rests on; the thing it rests on is the cued cell reaching c of about 3e-6 in the hold.
