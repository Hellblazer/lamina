# Post-Mortem: RDR-096 LAMINART's figures at the printed parameters: finding the printed or unprinted difference

## RDR Summary

RDR-095 ported LAMINART (Raizada & Grossberg 2001) onto the laminar kit and found that its figures do not reproduce at
the printed parameters: orderings match on Figs 1b and 3, every amount misses, the held-out Figs 4c and 5c miss, and
attention produces no enhancement. RDR-096 set out to find the printed or unprinted difference behind those misses.
It listed candidates (A1 to A7, B, C, and D1 to D4 from Grossberg & Raizada 2000), a pass rule built from a
four-reading kernel envelope, and a ladder of phases ending in a sealed held-out test. Before any candidate was scored,
Step 0 had to show that the calibration figures could tell a candidate's effect from the kernel's own uncertainty
(the power control). If fewer than two figures kept their value samples, the search stopped and the RDR closed
"inconclusive: envelope too narrow".

## Implementation Status

Closed inconclusive at the Step 0 power-control stop, as the RDR pre-declared (RDR lines 299, 469-471, 653-654). The
harness, the pass rule, the D1-D4 variants and Step 0 were built, reviewed and run. No candidate was scored. The
sources bead (ART-7l1h.9) stays open; its findings go to a later RDR.

The run results (lamina f6e45cb; ledger `docs/laminart/rdr-096/ledger.md`, "Step 0 runs, controls and decision"):

- The printed model at the four readings reproduces RDR-095's committed FP64 readouts exactly (36 runs, readout
  difference 0).
- The null control holds: the printed model passes no figure's 80% bar (largest 13.3%, Fig 1b).
- The positive control holds: a V2 T+ 1.0 variant passes its own envelope on 22 of 22 Fig 1b value samples and the
  printed envelope passes it on 2 of 22.
- The power control fails on every figure. Eight kernel draws within the readings' uncertainty pass Fig 1b 0 times,
  Fig 1c 0, Fig 3e 2, Fig 4c 1 and Fig 5c 5 (6 of 8 needed). For 1b, 1c, 3e and 4c the envelope alone fails them;
  for 5c one envelope failure and two draws that did not converge on the Fig 5 stimuli fail it together.

The scorer's cause label is "envelope" for 1b, 1c, 3e and 4c, as the pre-declared rule computes it. Underneath, for
1b, 4c and 5c the cause is attractor selection, not smooth kernel sensitivity: most draws end about 0.14 from the
printed CENTRE state, with at most a few near it. On Fig 1 low-contrast alone one draw is 0.002 away and seven are
0.14 to 0.16; with flankers all eight are 0.15 to 0.21; on Fig 4 two draws are 0.002 away and the rest 0.10 to 0.17;
Fig 5 splits 0.006 to 0.019 against 0.14 to 0.16. The four readings themselves span 0.11 to 0.16 on these stimuli.
Figs 1c and 3e (draws 0.002 to 0.038 and 0.000 to 0.042 from CENTRE) are plain narrow envelopes.

The work and result on one page: `docs/laminart/rdr-096/summary.png` (regenerate with
`python3 docs/laminart/rdr-096/render_summary.py`).

| Gap | State at close |
| --- | --- |
| Gap 1: the difference is unknown | Open. No candidate ran. A1a (a measurement on layer 6 x and layer 4 y, already in the printed records) was not run. |
| Gap 2: amount and shape misses on Figs 3 to 5 | Open. G4a and G5a miss at all four readings and in all eight draws, so those misses are robust to the kernel and to the attractor. Fig 1c's amount miss (0.21 in the model against 0.021 in the paper, RDR-095) was never named in this gap. |
| Gap 3: no held-out figures | Open. Nothing was digitized or sealed. |
| Gap 4: 1e-4 tolerance unmeetable | Answered, more strongly: the kernel readings move outputs further than the figures' value samples can resolve, and the model's end state depends on its start. |

---

## Implementation vs. Plan

### What Was Implemented as Planned

- ART-7l1h.1: the FP64 copy extended with the T+ scale, kernel draws, layer 6 and layer 4 output, run outcomes
  (converged, not converged, diverged, stiffness unmet) and a pinned constant path checked across x86 and aarch64.
- ART-7l1h.2: the pass-rule scorer, the shape-criteria check on the digitized paper curves, and the tries ledger.
- ART-7l1h.15: the D1 to D4 variants from Grossberg & Raizada (2000).
- ART-7l1h.3: the 236-run Step 0 matrix, the scorer for the null, positive and power controls, and the stop.
- ART-7l1h.9 steps 1 to 4: the Grossberg & Williamson (2001) catalog record fixed, Grossberg & Raizada (2000)
  acquired and indexed, and the search for the authors' code done (none is obtainable; the only public LAMINART code
  is spiking NEST models with no layer 6).

### What Diverged from the Plan

- Step 0 found the circuit multistable. The positive control's two starts (from rest, and from the printed model's
  converged state) differ by 0.01 to 0.31 on 43 of 44 stimulus and reading pairs. A debugger run to t 40000 showed
  both end states stable and further stable states between them, and ruled out the stopping rule and the state load.
  A probe then started the printed model itself from the variant's end state and from seeded random mixtures of other
  converged states: 36 of 41 converged starts ended off the from-rest state, on all 11 calibration stimuli. The RDR's
  Risks text expected a bistable variant near the bifurcation; it did not expect the printed model to be multistable.
- The scorer needed rules where the RDR was silent: the convergence scope on a draw, the cause labels for an
  underpowered figure, non-converged printed runs in the envelope, bistability on compared samples only. Each was
  written into the ledger before any Step 0 result was read.

### Existing Infrastructure Reused Instead of New Code

- RDR-095's FP64 copy, digitized figures, kernel readings and gate scoring, extended rather than replaced.
- `lab-remote` on the shared lab pool for every heavy run.

### What Was Added Beyond the Plan

- The printed-model multistability probe (`Rdr096BistabilityProbe`), run after the decision; it decides nothing in
  Step 0.
- A pad 8 against pad 4 diagnostic on the Fig 1 stimuli: the Fig 1b low-contrast flanker curve moves by up to 0.22
  with the pad.

### What Was Planned but Not Implemented

- Phases 1 to 5 (ART-7l1h.4 to .8 and .10 to .14), closed "not run: Step 0 power-control stop".
- ART-7l1h.9 steps 5 and 6 (reading Grossberg & Raizada 2000 for printed differences, and Grossberg & Williamson's
  T+ derivation) remain open on that bead. Its step 4 (author contact) was answered: the authors' code is not
  obtainable, so no contact was made.
- The successor question, which attractor the papers' curves sit on and whether the start protocol is the
  difference, is ART-7l1h.16, under ART-7l1h.

---

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| **Unvalidated assumption** | 1 | The design assumed the from-rest converged state is the model's response to a stimulus; the circuit has several stable states per stimulus | Yes, spike: a few random starts on the printed model before the pass rule was designed |
| **Missing failure mode** | 1 | The bistability rule assumes only variants near the fold are multistable; the printed model already is | Yes, same spike |
| **Under-specified architecture** | 1 | Scorer rules the RDR left open (draw convergence scope, cause labels, non-converged printed runs), filled in the ledger before results | No: the gaps surfaced in code review |
| **Framework API detail** | 0 | | |
| **Missing Day 2 operation** | 0 | | |
| **Deferred critical constraint** | 0 | | |
| **Over-specified code** | 0 | | |
| **Scope underestimation** | 0 | | |
| **Internal contradiction** | 1 | RDR lines 298-299 say Phases 1 and 1b do not run after the stop, though Step 0 is inside Phase 1 (ledger item 4) | Yes, gate reading |
| **Missing cross-cutting concern** | 0 | | |

Over-specification is recorded under "What the RDR Over-specified" below rather than counted here: no code was
rewritten.

### Pattern References

No category reaches two instances.

---

## RDR Quality Assessment

### What the RDR Got Right

- The power control as a gate before any candidate. It cost 88 runs and stopped the value-sample search by a
  pre-declared rule. It did not show that every candidate result would be uninterpretable: the positive control
  separates a large effect (22 of 22 against 2 of 22), and shape criteria and floor samples were never scored.
- Pre-declaring the stop and its wording, so the close needed no judgement after the results were seen.
- Null and positive controls on the scorer itself: both held, so the stop is about the figures, not the scoring.
- The cross-check against RDR-095's committed readouts, which pinned the harness to the earlier result exactly.

### What the RDR Missed

- That the comparison object is ill-defined. The paper prints one curve per figure; the circuit at the printed
  parameters reaches several stable states from different starts, and the papers do not say how their simulations
  were started. Any future fit to these figures needs a stated start protocol, and the protocol is itself a candidate
  difference.
- That the printed model is multistable, so its from-rest state is one of several. The power control's "envelope"
  failures on Figs 1b, 4c and 5c are mostly draws landing on other attractors; better-digitized kernels would
  bear on Figs 1c and 3e but would not by themselves remove attractor selection.
- The mechanism claims in the Problem Statement (the V2 runaway, the change between T+ 0.7 and 0.8, no runaway at
  T+ 1.0) came from single from-rest runs. They describe one attractor and need re-reading in that light.

### What the RDR Over-specified

- **Alternative analysis disproportionate**: the candidate ladder (A1 to A7, B, C, D1 to D4, pairs, computed T+,
  held-out sealing) was specified in full before the cheap Step 0 check that ended it. The design of record cost four
  gate rounds; Step 0 alone could have run after one.

---

## Key Takeaways for RDR Process Improvement

1. Run the power control before designing the candidate ladder. A cheap check that can end the whole search belongs
   ahead of the expensive design, not inside it.
2. Before comparing a dynamical model with a published figure, probe the model at the printed parameters from a few
   random starts. If it is multistable, the start protocol is part of the model and has to be stated or searched.
3. Record every scorer rule the RDR leaves open in the ledger before the first result is read; it kept this close
   free of post-hoc choices.
