# Post-Mortem: RDR-098 LAMINART combined levers, the text's W- and a stability check

## RDR Summary

RDR-097 ended with outcome O4: no single lever stopped the spread past the line's end on Figs 4 and 5, closed the row split, and kept Figs 1 and 3. RDR-098 took three leads from it and from the equation audit:

- the papers' text reading of W- (a scale of about 0.2 on the printed colour bar), which the audit had tried in one Fig 4 run;
- combined levers on V1 and V2 (V2 T+ 1.0 with V1 T+ 1.25 or H_V1 0.7, then symmetrised W);
- a stability check on every end state, because RDR-097's convergence rule could stop on a slow saddle.

It screened settings in stages on the double-precision copy of the equations: Stage A from rest, then Stage B (all four stimuli from probe starts) or, for report only, Stage R. Settings admitted on Figs 4 and 5 were then confirmed on every calibration stimulus, with a blank-stimulus run for the modulation check and 10000-unit stability checks. The outcome was the first of Q1, Q1r, Q2, Q3, Q4, Q5 that applied.

## Implementation Status

Correction after the cycle critique (T2 `ART/critique-c7ff883-none-2026-12-09-r1`): the outcome label below is the scorer's, but no setting reproduces the papers. The S1/S2 bar adopted after acceptance kept the captions' "below threshold past the line's end" and dropped their "line cells above threshold" and "above-threshold activity between Fig 5's segments" (R&G 2001, T3 chunk 569150f5). W- x0.2 fails both (Fig 4 line about 0.18; Fig 5 gap cells about 0.10 against the paper's 0.29 to 0.41). Read the result as not found, as RDR-097's was. Across RDR-096 to 098 the reproduction question is answered: the printed equations do not produce Figs 4c and 5c, the audit found no transcription defect, and RDR-097 and RDR-098 searched parameters rather than testing fidelity. The kit claim (RDR-095) does not depend on it.

Implemented, with outcome Q4, spread closed. The close critique read partial, and the close as implemented carries an override recorded in T2 `dyad_rdr/098-close-override-2026-12-09`. The record is `docs/laminart/rdr-098/ledger.md` (sections Phase 0, Phase 1, Phase 2 and outcome) and `docs/laminart/rdr-098/outcome.txt`, at lamina 1d7b12b.

W- at 0.2 of printed was the only admitted setting. From rest it meets S1, S2, R1 and R2 on Figs 4 and 5, and every end state it reaches is stable at 3000 units (Fig 5 from probe start 3 did not converge by t 40000 and counts as not met), with the Fig 4 and Fig 5 rest states also stable at 10000. It breaks the guard on G1: Fig 1b's flanker facilitation reads -0.032, where the printed model reads +0.076. It misses G4(a), G5(a) and G5(b), and the blank run shows attention only modulates. Ten settings meet S1 and S2 at rest with stable end states, and none reaches Q1 to Q3.

By gap:

- Gap 1 (spread): closed from rest for W- x0.2 under RDR-098's below-threshold bar (largest z at cells 47-51 at or below 0.2). Under RDR-097's mean bar no setting meets S2 at rest, and the outcome would have been Q5. From the probe starts every setting holds a stable spread state (V1 peak 0.35 to 0.39), so the circuit is multistable and the closure holds only in the rest basin.
- Gap 2 (attention): not closed. No setting meets G4(a), G5(a) or G5(b).
- Gap 3 (row split): closed from rest for W- x0.2 only; open from the probe starts.

Correction note, 2026-12-24 (lamina-tj7.7): two statements above are too broad. Gap 1 says every setting holds a stable spread state from the probe starts; RDR-097's five V2 settings had only their rest states rechecked and have no stability verdict from the probe starts, as this document says under what was not done. Gap 2 says no setting meets G5(a); `docs/laminart/rdr-098/outcome.txt` records G5(a) as met at rest for four of RDR-097's settings (lines 184, 210, 236, 262), on RDR-097's records and before a modulation check that was not run. Gap 2 remains not closed. No original text changed.
- The shape misses that RDR-096 opened with remain. W- x0.2 flattens the Fig 4 line to about 0.18 against the paper's 0.27 falling to 0.07; its mean deviation from Fig 4c over cells 6-43 is 0.074, no better than RDR-097's V21 = 0 run.

---

## Implementation vs. Plan

### What Was Implemented as Planned

- Phase 0: stability controls on synthetic saddles, a measured reach of 475 time units to e-fold at 3000 units, bit-identical inertness of the new switches, 19 of 19 saved rest states stable, the blank control, the attention diagnosis and the re-score of RDR-097's five V2 settings.
- Phase 1: Stage A for every setting, Stage B for the one that opened the gate, Stage R for four, and the gating of step 3's symmetrised variants by rule. The W- x0.2 reproduction control matched the audit's run to four decimals before any other run.
- Phase 2: 29 runs, 29 checks at 3000 units and two at 10000, then the outcome by the scorer, checked against a hand derivation.

### What Diverged from the Plan

- The S1 and S2 bar changed after acceptance, from a mean below 0.02 to the largest z at cells 47-51 at or below the 0.2 output threshold. The change was approved and fix-checked, and it decides the outcome: Q4 under the new bar, Q5 under the old.
- Stage R (probe starts for settings that close the spread from rest but miss R1 or R2) and the layer-6-only diagnostic were added after acceptance, both report only. The diagnostic ran at V21 = 0 by decision.
- The 10000-unit check was made in addition to the 3000-unit one on the Fig 4 and Fig 5 rest states, where the RDR text said "in place of". Admission already required the 3000-unit verdict, so the two readings score the same.

### What Was Added Beyond the Plan

- A per-setting score report for Phases 1 and 2 and an outcome generator, so every number in the ledger comes from committed records.
- The close critique's record gaps were written into the outcome record: the old-bar table, the Fig 4c and 5c profiles, the quiet-line hole and the x0.2 to x0.25 cliff.

### What Was Planned but Not Implemented

- Nothing planned was skipped. The symmetrised variants of W- x0.2, x0.25 and x0.5 were gated out by the RDR's own rule.
- RDR-097's five V2 settings had only their rest states rechecked (Phase 0 step 2); their probe-start end states have no stability verdict.

---

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Unvalidated assumption | 2 | That S1, S2, R1 and R2 imply a line is still present (a line held under 0.2 meets all four); that the text reading picks out 0.2 (x0.2 and x0.25 differ by a cliff, Fig 4 S1 peak 0 against 0.39) | Yes: a line-presence measure on Figs 4 and 5, and a bisection between the two text-reading scales |
| Missing failure mode | 1 | The outcome could be read from an incomplete Phase 2 directory and returned a decided Q4; caught in review before any run | Yes: refuse to score until every declared record is on disk |
| Scope underestimation | 1 | Stage R and the layer-6-only diagnostic grew in after acceptance | Partly |
| Internal contradiction | 1 | The RDR's reach text (about 650 to 1300) against the measured 475; "in place of" against the count of two added checks | Yes: amend the reach once Phase 0 measures it |

### Drift Category Definitions

See the template.

---

## RDR Quality Assessment

### What the RDR Got Right

- The stability check. Every admitted reading rests on end states that a perturbation test calls stable, and the check reached RDR-097's saddle.
- The reproduction control before any new run. The harness and the switch were shown to reproduce the audit's run before anything was read from them.
- The guard. G1 alone stood between a quiet line and a Q3 label.
- Ordered, pre-declared outcomes. The scorer's label and an independent hand derivation agreed.

### What the RDR Missed

- S1, S2, R1 and R2 read only past the line's end and the row asymmetry. A circuit whose line output is under threshold passes all four. W- x0.2's line sits at about 0.18, 37 of 38 line cells at or below 0.2.
- The bar change was the decisive step, and the outcome record did not say so until the close critique asked.
- The shape of Figs 4c and 5c, the problem RDR-096 opened with, was never scored.

### What the RDR Over-specified

- Stage B's 14 runs and Phase 2's 29 were planned for up to 12 admitted settings. One was admitted.

---

## Key Takeaways for RDR Process Improvement

0. When a replication criterion is taken from a caption, take the whole caption: what must be absent and what must be present, together. A one-sided adoption after the data are in hand turns a negative result into an apparent pass.
1. When a criterion changes after the data that motivated the change is in hand, the outcome record must state the outcome under both criteria.
2. Measures of what must be absent (spread, asymmetry) need a partner measure of what must be present (the line), or a silent circuit passes.
3. When the papers' text bounds a parameter to a band, screen the band densely enough to see a cliff before reading any one value as the text's.
4. Score the figure the problem statement names, even if only as a reported distance, so that the outcome cannot be read as closing it.
5. A circuit that is multistable will keep a spread state from probe starts; a rest-only closure says nothing about the basin structure.
