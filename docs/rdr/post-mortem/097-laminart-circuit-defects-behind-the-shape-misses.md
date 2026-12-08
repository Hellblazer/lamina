# Post-Mortem: RDR-097 LAMINART's shape misses are in the circuit: V2 runaway, weak attention, and broken symmetry

## RDR Summary

RDR-096 left two calibration figures (Figs 4c and 5c) missing in shape, not level. RDR-097 named three gaps:

- Activity spreads past the line's end. V2 runs away from rest, and its feedback lifts V1. On Fig 4, V1 also adds a tail of its own.
- Attention does not shape the profile.
- A line that is symmetric across its two rows gives an asymmetric field.

It screened levers one at a time on a double-precision copy of the equations: V2's T+ and H_V2 scales, the boundary, symmetrised W kernels and V12^4, and later V1's T+ and H_V1. It also planned stronger attention, which the circuit's pre-run check stopped. Each lever had a pre-declared pass rule, and the RDR then took the first of five ordered outcomes that applied.

## Implementation Status

Implemented, with outcome O4, not found. No circuit passed the spread and symmetry measures (S1, S2, R1, R2) at the rest tier, so Phase 3 admitted nothing. The record is in `docs/laminart/rdr-097/ledger.md`, section "Outcome", at lamina f5450be. The successor RDR, ART-uqjn, takes the combined levers and the audit's leads.

By gap, none closed:

- Gap 1: raising V2's T+ or lowering H_V2 stops V2's runaway from rest, but V2's spread (S2 0.04 to 0.07) and V1's own Fig 4 tail stay.
- Gap 2: untested at larger attention peaks on any circuit whose runaway had stopped. At the printed peak, G4(a) is never positive on those circuits, while G5(a) is met on V2 T+ 0.8 to 1.0 and H_V2 0.7.
- Gap 3: diagnosed by the audit as rounding seeding an unstable symmetric state; no lever removed it on both figures.

---

## Implementation vs. Plan

### What Was Implemented as Planned

- Phase 0: the baseline re-runs matched the RDR-096 records within 5e-10. The protocol tests ran: P3 (edges), P4 (time course) and P5 (symmetry).
- Phase 1: the reading of the papers, with a per-setting table of which settings lie inside the printed values.
- Phase 2: steps 1 to 5 (10 V2-side settings, 160 runs), step 7 (2 V1 settings, 32 runs) and step 6 (three blank-stimulus checks at stronger attention on the printed circuit; no figure runs).
- Scoring at the rest and robust tiers, the guard baseline, and the ordered outcome rule. O1 to O3 were excluded mechanically; O4 over O3 rests on keeping P5 undecided by the step 4 rule as written, a judgement recorded on ART-paqy.19.

### What Diverged from the Plan

- **V1 levers added mid-run**: Phase 0 step 1 showed V1 spreads on Fig 4 even with V2's feedback removed (S1 0.038). By the RDR's own Alternative 3, the RDR was revised to add V1 levers (Phase 0 steps 5 and 6, Phase 2 steps 7 and 8), then re-gated and re-accepted before Phase 2.
- **P5 left undecided**: the step 4 control split the rows (R2 0.119), so the rule left P5 undecided. The later implementation audit showed the split is rounding seeding an unstable symmetric state. Because that came after the rule was applied, the verdict was kept undecided and the evidence carried forward.
- **A ledger conclusion was retracted**: the first reading of Phase 2 step 5 said the W kernels cause Fig 4's row asymmetry. In fact the run had stopped on a slow saddle under the 1e-7 rate rule, and the same circuit splits by t = 40000. The ledger was corrected (lamina 3276cab).
- **Step 6a ran no figure runs**: every attention peak failed the pre-run blank-stimulus check (z up to 0.48 in V2, against a 0.2 limit). The excess is a local patch at the attention centre that barely changes with the peak: attention enters layer 2/3 directly and switches it on whatever its strength (inferred from the records). No blank run at the printed peak 0.02 was declared, so whether 0.02 already does this is unknown.
- **Step 8 did not run**: no V2-side setting met S2, so there was no setting to pair with a V1 setting.
- **An implementation audit was added**: it found no transcription defect in the copy or the kit. It confirmed that the colour bars are read as printed, and that the convergence rule can stop a run on a saddle. It also raised leads on W-'s printed magnitude and on Fig 4c's negative values.

### What Was Added Beyond the Plan

- The implementation audit (`docs/laminart/audit/`, T2 `dyad_rdr/097-implementation-audit`), done to check that the circuit was not being fitted to broken code.

### What Was Planned but Not Implemented

- Phase 3 confirmation runs: nothing was admitted.
- Phase 2 step 8, and step 6 on a second circuit: their inputs never existed. Step 6's 24 figure runs on the printed circuit: every peak failed the modulation check.

---

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| **Unvalidated assumption** | 2 | That the spread is V2's alone; the static estimate of V1 lever effects (wrong for T+ at every scale and for H_V1 from 0.7) | Partly — Phase 0 step 1 was that spike and caught the V1 tail; running it before drafting would have saved the re-gate |
| **Missing failure mode** | 2 | The convergence rule stops on slow saddles; the modulation check had no blank run at the printed peak, so it cannot say whether 0.02 already exceeds its limit | Yes — a blank run at peak 0, and a longer-time control |
| **Scope underestimation** | 1 | V1 levers grew into Phase 0 steps 5-6 and Phase 2 steps 7-8 | Yes — spike |
| **Deferred critical constraint** | 1 | Single-lever screening could not test levers in combination; left to ART-uqjn | No — by design |

### Drift Category Definitions

See the template.

---

## RDR Quality Assessment

### What the RDR Got Right

- Pre-declared pass rules, tiers and ordered outcomes. Reviewers could check every verdict mechanically; the one judgement (P5 undecided, so O4 rather than O3) is named in the record.
- Probe starts as well as rest. Every setting that looked better from rest still spread from the probe starts.
- Alternative 3's branch rule. When V1's own tail appeared, the RDR said what to do, and the revision went through the gate instead of being improvised.

### What the RDR Missed

- The convergence rule (max rate 1e-7) was taken as sufficient. The audit showed it can stop on a slow saddle, which produced one wrong ledger reading.
- The modulation check had no peak-0 control.
- The W- colour bar contradicts its text in both papers. The copy reads the bar correctly. The text's reading was tried only by the audit, in one Fig 4 run of W- × 0.2: a regime change, not a fit (V2 still spreads past the attended start, G4(a) not met, Fig 5 not run).

### What the RDR Over-specified

- **Alternative analysis disproportionate**: the run plan for steps 6b and 8 and for Phase 3 (up to 278 runs plus 44 per pair) was detailed for branches that never ran. The cost was small because the branches were conditional.

---

## Key Takeaways for RDR Process Improvement

1. Before drafting a screen, run the cheapest isolating test (here, V21 = 0) so that the lever list is not built on an unverified attribution.
2. Give any gating check a null control at the printed value (here, a blank run at peak 0.02 beside the larger peaks), so that a failure can be attributed.
3. A convergence rule based on rate alone needs a longer-time cross-check on a sample of runs: a saddle and a fixed point look the same to it.
4. When the papers' figure and text disagree, list both readings as levers up front.
