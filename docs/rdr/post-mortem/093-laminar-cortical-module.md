# Post-Mortem: RDR-093 Laminar cortical module, proven on a cARTWORD port (faithful at the printed readings, fitted at reading A)

## RDR Summary

RDR-093 proposed a laminar cortical library: role kernels per layer, pathway records and modules, proven by
porting cARTWORD (Grossberg & Kazerounian 2011, eqs 4-20) term by term. The port was to be held to Figs 3-7.
Quantitative misses were to be recorded as findings, not tuned away. The port is faithful at the printed
readings; reading A, the production default from 2026-12-06 to 2026-12-12, is a fit. Since 970b471 (2026-12-12) the default is
the print with OR-8's prose self term, on RDR-100 decision 3 (a reading fitted to figures is not a ground for a default); reading A stays selectable,
bit-identical, for the figure tests. The first reason, that the print does better than reading A on the capability tests, did not survive the second audit (lamina-d21, 2026-12-12): it rested on an end-of-run readout and on a pass proportion over harness jitter, and read as the claims read them the two readings have the same verdict on every claim.

## Implementation Status

Implemented. Phases 0-4 and P1 are on develop. The cARTWORD default since 2026-12-06 is reading A, and all 163
digitized quantities are gated and pass (60 `expected.tsv` rows and 103 more). The printed readings stay
selectable and tested. Those 163 are a fit statistic: the readings were selected on the same figures. The
paper's restoration of a masked item under random noise is not reproduced (below). The whole-step speed ratio at the follow-on's sizes (ART-tvzs.15) belongs to the
follow-on's first circuit.

---

## Implementation vs. Plan

### What Was Implemented as Planned

- Phase 0 came before any production code: the probe, an independent transcription, the digitized Figs 3-7
  with reading sigma, and the time unit frozen at 10 ms.
- Role kernels serve both areas with no mode flag. The shunting equation has one owner. Every literal cites
  equation and page. Tests drive production classes, and fidelity mutations are caught.
- FP32 production matches the double-precision probe within the Phase 2 bounds on every figure.
- The structural gates pass on Figs 3-7.

### What Diverged from the Plan

- Default readings. The plan froze the printed readings and expected to record the misses (OR-17). Research
  6-8 traced the misses to three readings:
  - the input amplitude: 0.05 fitted from post-pulse dynamics, where the axes read 0.1;
  - eq 17's self term: in the prose form;
  - Z^L's depletion: thresholded at γ_L, an inferred reading (OR-18). It stays inferred; reading E is the
    documented alternative that the published figures cannot separate from A.
  Reading A became the default, and every digitized quantity is now gated instead of recorded.
- Step size. Halved from 0.005 to 0.0025. Under reading A, the late events carried about 2 ms of first-order
  Euler error, which broke the pre-declared dt/2 bar.
- Comparison bounds. Three were amended, each with a decision date:
  - FP32 summation order is 1e-4 outside event windows (it was 1e-5), measured against an FP64 copy;
  - oracle events are two steps;
  - G4 reads the interpolated crossing.
- Speed bar. The 1.2x role-kernel bar was replaced by the measured cost: 3.9x at Phase 2, 4.1-4.2x with the
  seventh term kind.
- One by-eye target was wrong. Y_4 = Y_5 = 0.35 at 300 ms in Fig 6 digitizes to 0.286.
- Random noise. The gates use the deterministic one-fifth-per-feature noise the paper calls equivalent to its per-step random
  noise (OR-5). Correction, 2026-12-12: it is not equivalent in outcome; it passes only on exact symmetry between the two rival chunks, and a relative bias of 1e-6 takes restoration at reading A from 50 of 50 to 43 of 50 (`docs/cartword/capability/README.md`, model properties). Under random noise at reading A, Fig 6 restores the word on 11 of 20 seeds and Fig 7 on 8 of 20;
  19 seeds pick the same word in both figures, so the noise draw decides, not the final item (the stimulus is not ambiguous: the circuit commits by 90 to 110 ms, before the final item has risen, see the 2026-12-12 revision of RDR-093); item 3 is
  perceived in Fig 7 on 12 of 20 seeds although only noise drives it. The paper's headline claim, restoration
  from subsequent context, is not reproduced under its own stated noise protocol. It is an open miss. Revised 2026-12-12 (lamina-d21): it is a property of the printed circuit and of the figures, not of the port: the winner flips at a 1e-5 to 1e-4 relative excess in the rival's noise input at every reading, the paper's random noise differs by 6e-2 between the two middle items, and the figures hold the chunks level to 125 to 135 ms, which only symmetric noise does.
- Eq 17's self term. The page images of the published PDF (checked 2026-12-06) show the equation on p. 454
  printing |J| f2(C Z) and the prose on p. 455 writing |J| f2(C) Z twice, so the paper disagrees with itself.
  The independent transcription had the equation right; the 2026-12-05 T2 page check misread it. Reading A
  takes the prose form (OR-8).
- P1 targets. The factored masking pass (ART-tvzs.14) met one of three pre-declared targets: 200x over dense at
  3,609 chunks. It missed 20x at 205 chunks (measured about 14x to 16x) and 1.2x of a hand-fused loop (measured
  1.28x to 1.39x). Decided 2026-12-06: the misses are accepted as recorded; P2 owns further speed (ART-q1c2.3).

### Existing Infrastructure Reused Instead of New Code

- None. ART stays frozen, and the library is new code.

### What Was Added Beyond the Plan

- `docs/cartword/rootcause/`: the input fit, a forward sweep over 72 structural readings, an inversion of eq 17,
  noise-seed runs and the held-out check.
- The noise-only item curves of Figs 6 and 7, digitized as a held-out check.
- The `HillTimesGate` term kind, and a `reading` parameter on the JMH benchmark.

### What Was Planned but Not Implemented

- The whole-step speed ratio at 205 and 3,609 chunks (ART-tvzs.15). No hand-fused whole step exists at those
  sizes, so the follow-on's first circuit owns it.

---

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| Unvalidated assumption | 4 | input amplitude read off the axes; printed eq 17/19 taken as what was run; FP32 bound 1e-5; eye-read Fig 6 targets | Yes — spike (fit the input from unforced dynamics; FP64 copy; digitize every curve) |
| Framework API detail | 0 | | |
| Missing failure mode | 2 | dt adequacy checked only at the frozen readings; late events at A carried 2 ms of Euler error; the deterministic noise equivalent held where the paper's random noise does not restore the word | Yes — spike (dt/4 convergence; random-noise seeds run beside the deterministic gate) |
| Missing Day 2 operation | 0 | | |
| Deferred critical constraint | 1 | whole-step speed at the follow-on's sizes (ART-tvzs.15) | No — needs the follow-on's circuit |
| Over-specified code | 1 | 1.2x speed bar replaced by the measured cost | Yes — spike (JMH before setting the bar) |
| Under-specified architecture | 0 | | |
| Scope underestimation | 1 | the root-cause research (research 6-8) grew into its own effort | No |
| Internal contradiction | 1 | "misses are not tuned away" against readings selected on the figures they are scored by | Yes — state the hold-out set up front |
| Missing cross-cutting concern | 0 | | |

### Pattern References

Unvalidated assumption, 4: each was a value taken from the page or set by judgment without a measurement that
could falsify it.

---

## RDR Quality Assessment

### What the RDR Got Right

- Phase 0 before production code. The probe, the independent transcription and digitizing with per-quantity
  sigma gave every later argument numbers to stand on.
- Readings as named construction parameters with defaults. Changing three of them meant changing defaults,
  not the architecture, and the printed form stayed testable.
- Tests that drive production, plus fidelity mutations. The port was never the cause of a miss, and that
  could be shown.

### What the RDR Missed

- The fitted readings were never separated from the held-out ones. Every reading was selected on the figures
  it is scored against. Only the noise-item curves were held out, and they test the amplitude alone.
- It did not record each reading's evidence class (measured, text-supported, inferred) when the reading was
  introduced. Labelling them came later, through review.
- Step convergence was checked only at the frozen readings.

### What the RDR Over-specified

- Performance targets left unvalidated: the 1.2x role-kernel bar, set before any measurement.

---

## Key Takeaways for RDR Process Improvement

1. Measure protocol values from the data's own unforced dynamics before freezing them off figure axes. The
   factor of 2 in the input amplitude was visible in Phase 0's digitized traces.
2. Digitize every plotted curve, including ones no gate uses, and never gate on a value read by eye. The unused
   noise-item curves became the only held-out data, and one eye-read target was wrong by 0.06.
3. Re-run a dt/4 convergence check whenever a reading changes. A dt/2 bar that passes at one reading can fail
   at another.
4. Label each reading's evidence class (measured, text-supported, inferred) when it is introduced, and name the
   held-out set before selecting readings.
5. Set FP32 comparison bounds from a measured FP64 copy of the equations, not from a guess.
