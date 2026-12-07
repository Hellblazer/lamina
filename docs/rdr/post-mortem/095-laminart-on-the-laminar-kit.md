# Post-Mortem: RDR-095 LAMINART on the laminar kit

## RDR Summary

RDR-095 tested whether the laminar kit built for cARTWORD (RDR-093) is general, by porting a second, very different
circuit onto it: LAMINART (Raizada & Grossberg 2001), two visual areas with layers 6, 4 and 2/3 on a lattice of
positions and orientations. It proposed five small kit changes (K50, K51, K55, K56, K57), equation-level tests against
an FP64 copy, and figure gates on digitized figures, two of them held out.

## Implementation Status

Partially implemented. The kit changes are built and the kit holds LAMINART's equations as transcribed, verified
against the FP64 copy to 2.4e-5. The figures do not reproduce at the printed parameters: orderings match on Figs 1b
and 3, every amount misses, the held-out Figs 4c and 5c miss, and attention produces no enhancement. The search for
the difference is RDR-096.

---

## Implementation vs. Plan

### What Was Implemented as Planned

- K50 (rows from a sparse lattice description), K51 (additive population form), K55 (equilibrium populations), K56
  (front end in the loop) and K57 (single-time-point step), each test first, with cARTWORD, LIST PARSE and CG87
  gates unchanged (K51 at most 2.2% slower on cARTWORD).
- Phase 0 measured what the plan said it would: page geometry, digitized kernels to 0.78% of range, dt = 0.1 from the
  stiffness rule, a held-out seal written before any gate was scored.
- Phase 2 and 3 expression and mutation tests for both areas and the coupling.

### What Diverged from the Plan

- The figure claim. The plan expected the figures to reproduce "to the extent the printed parameters allow"; none
  did. On Fig 1, V2's layer 2/3 completes outward over the whole lattice and drives V1 through V21 and the layer 6 to 4
  term, which explains the raised floors; the low amounts on Figs 3 to 5 are unexplained.
- The gate readout. The readout record gated G4 and G5 by amounts only and dropped research 3's pre-declared sign
  and shape criteria. The close critique caught it; the criteria were restored and scored (G4 fails, G5 not met
  against the model's own background).
- Gap 4 was narrowed at gate round 1 from "closed only by gates on digitized figures" to two claims, one of which the
  tests decide. The Revision History did not say so until the close.
- The kernel sigma. Bins were recovered to 0.78% of range, but the bin-level readings move outputs by up to 0.07, so a
  1e-4 amount gate does not discriminate inside that envelope.

### Existing Infrastructure Reused Instead of New Code

- Projection and AreaPair carried the two areas (K52 withdrawn). Layer23 carried eq 17 (K54 withdrawn).

### What Was Added Beyond the Plan

- A kernel-sensitivity rescore (FLOOR, CEILING, ZERO_AT_HALF), the V2 runaway test with a DROP_V21 arm, the
  attention on/off probe, a one-step FP64 reference guard (.14) and a step benchmark.

### What Was Planned but Not Implemented

- The Gap 5 decision (layer 6 to 4 modulatory or driving): left open, carried to RDR-096 as candidate A1.
- G2 and Fig 2 stayed out of scope, as planned; Fig 1c is reported as an observation.

---

## Drift Classification

| Category | Count | Examples | Preventable? |
| --- | --- | --- | --- |
| **Unvalidated assumption** | 2 | Printed parameters plus digitized kernels suffice to reproduce the figures; kernel bins at 1% of range give a meaningful amount gate | Yes — spike (one coupled V1-V2 run on Fig 1 before the gates were designed; a kernel-reading sweep before sigma was fixed) |
| **Missing failure mode** | 1 | Same-author FP64 copy cannot catch a shared convention error (kernel orientation, lattice index); the Fig 1 mirror asymmetry is what one would look like | Yes — a symmetry check on a symmetric stimulus |
| **Internal contradiction** | 2 | Readout record dropped pre-declared G4/G5 criteria; Gap 4 narrowed without a Revision History note | Yes — diff each gate-criteria change against the research record |
| **Deferred critical constraint** | 1 | Gap 5 (layer 6 to 4 reading) deferred, and it is the path implicated in the Fig 1 floors | No |

### Pattern References

Unvalidated assumption and internal contradiction each count 2. Both repeat RDR-093's lesson that a figure gate's
tolerance has to be set against the measured spread of the readings, not before it.

---

## RDR Quality Assessment

### What the RDR Got Right

- Separating the kit claim from the figure claim, and testing the kit against an FP64 copy with mutation tests, let a
  figure failure be diagnosed instead of blamed on the kit.
- The held-out seal (hashes asserted before parsing) held, and nothing was tuned after the held-out gates were read.
- Writing every kit change as its own record against both circuits kept the kit free of circuit-specific branches.

### What the RDR Missed

- A cheap coupled-system spike before the gates: one Fig 1 run with V2 would have shown the runaway in Phase 0.
- Symmetry and convention checks that do not share the transcription with the code under test.
- The attention effect had no direct measure; only the close critique asked whether attention does anything.

### What the RDR Over-specified

- **Code samples rewritten**: the illustrative step block.
- **Performance targets unvalidated**: none set, by design.

---

## Key Takeaways for RDR Process Improvement

1. **Run the full coupled circuit once before designing gates**: the V2 runaway would have changed the gate plan in
   Phase 0 instead of surfacing after scoring.
2. **Set an amount tolerance from the measured reading envelope**: a 1e-4 sigma against a 0.07 kernel envelope makes
   amount verdicts meaningless; RDR-096 uses the envelope plus FP32 error.
3. **Diff every readout or criteria record against the research record that declared the gates**: the G4/G5 criteria
   were dropped in a record nobody compared with research 3.
4. **Give each named effect its own measure**: attention was named in the Problem Statement and had no on/off test.
5. **Pair a same-transcription reference with one independent check**: a symmetric stimulus, a reflected kernel, or
   the authors' code.
