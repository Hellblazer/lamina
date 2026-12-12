---
name: simd-patterns
description: Use when adding Vector API (FloatVector) code to lamina, vectorizing a kernel or a layer loop, writing a hand-fused oracle step, or changing the state slab layout.
---

# SIMD in lamina

The design of record is RDR-093, "Performance design" (Buffers, Reductions, Equivalence, Phasing). SIMD is
phase P2: its own bead (ART-q1c2.3), triggered by the follow-on's sizes (RDR-094 Gap 3, `lamina-8jf`). Read
that section before starting; this skill is a checklist over it.

## The layout, and what SIMD changes

- Each area's state is one `float[]` laid out [variable][cell][batch], batch innermost, with a fixed
  offset per variable. Kernels take (array, offset, cells, batch). Offsets, the slab, and the module and
  pathway records carry over to SIMD.
- As built, the layer loops evaluate terms per cell and per batch member (`TermSet.eval` inside
  `for cell { for member { ... } }`), and only `TermSet.fill` runs over a whole run. SIMD over cells or the
  batch turns those loops over, so it rewrites layer loops as well as kernel bodies.

## Rules from RDR-093

- A horizontal reduction (`reduceLanes`) is legal only when the lanes are cells of one network. When lanes
  are batch members, per-member sums (G, off-surround totals) are vertical adds; `reduceLanes` never crosses
  a batch.
- Never-driven lanes: masked blends and FMA on zero inputs must return exactly 0.0f. The never-driven
  invariant runs in the SIMD suite at every vector width.
- Equivalence: elementwise kernels are bit-identical to a test-side scalar reference that calls `Math.fma`
  in the same places as the vector code. The production scalar path is unchanged and stays the oracle; kit
  changes must leave it bit-identical (`CartwordBitIdentityTest` pins digests). Reductions reorder sums and
  are held to |delta| <= n * 2^-24 * sum|terms|. Full runs use the three measures (event times within one
  step, peaks and pointwise within 1e-5) at every width from 64 to 512 bits and at sizes 1, lanes - 1,
  lanes, lanes + 1 and 3,609.
- P2 lands only with that equivalence test and a JMH number against a hand-fused scalar step, with its
  target ratio stated before it starts. It may not change a fidelity or figure gate's tolerance.

## Vector API habits

- `FloatVector.SPECIES_PREFERRED` in a `static final` field only.
- `SPECIES.loopBound(n)` plus a scalar tail, or pad so there is none; the size list above covers tails.
  Measure masked tails against scalar tails before choosing: a hotspot-dev fix (January 2026) replaced
  masked stores with scalar tails after they stalled.
- Broadcast constants once, outside the loop; keep values in registers across all terms of the rate.
- Crossover figures (scalar below about 64 elements, SIMD to about 65,000) are ART measurements;
  re-measure with JMH.
- The API is still incubating: JEP 508 is its tenth incubator in JDK 25, and JEP 529 re-incubates it for
  JDK 26. Expect it to move.
- Speed is all or nothing. Intrinsified code is fast; a shape the JIT does not intrinsify runs as ordinary
  Java, slower than scalar. Every vectorized kernel therefore gets a JMH number against the scalar step on
  the target machine and a `-prof gc` run (a vector that escapes is boxed and allocates).
- JMH hygiene: return the result or consume it in a `Blackhole`, read inputs from `@State` fields rather
  than literals, use five or more warmup iterations and several forks, and confirm a surprising number with
  `-prof perfasm`.

## Property tests

Equivalence is checked on generated inputs as well as on the fixed size list. A jqwik suite (not yet a
dependency) generates sizes 0 to 2 times lanes, zero and extreme drives and never-driven lanes, and asserts
bit identity with the scalar oracle for each. jqwik leaves NaN, infinity and subnormals out of float
generators unless they are added (`withStandardSpecialValues`), and its fixed-seed setting should fail the
build (`whenFixedSeed = FAIL`) so no seed is committed by accident.

## Build

P2 adds `--add-modules jdk.incubator.vector` to the compiler arguments and the surefire `argLine`
(RDR-093 Phasing). The pom does not have it yet.
