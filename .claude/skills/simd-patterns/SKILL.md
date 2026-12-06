---
name: simd-patterns
description: Use when adding Vector API (FloatVector) code to lamina, vectorizing a kernel or pathway term, writing a hand-fused oracle step, or changing the state slab layout.
---

# SIMD in lamina

lamina's kernels are scalar today. The layout was chosen so SIMD can be added without changing it. Before
vectorizing, read the bit-identity rules below: most of lamina's tests compare exactly.

## Layout (already in place)

- Each area's state is one `float[]` laid out [variable][cell][batch], batch innermost.
- Every kernel takes (array, offset, cells, batch). One variable's cells times batch is one contiguous
  run, so elementwise terms vectorize over that run.
- Reductions are per batch member. With batch > 1 a vector holds several members; never reduce across
  lanes that hold different members.

## Vector API rules

- `FloatVector.SPECIES_PREFERRED` in a `static final` field only, never an instance field.
- `SPECIES.loopBound(n)` for the vector part and a scalar tail, or pad the slab so there is no tail.
- Broadcast constants (dt, decay, ceiling) once, outside the loop.
- Keep values in registers across all terms of the rate; no store and reload between terms.
- Branchless conditionals with masked `blend`.
- Below about 64 elements scalar usually wins; measure with JMH before keeping a vector path.

## Bit identity

- `fma` rounds once; `mul` then `add` rounds twice. A vector path that uses `fma` where the scalar path
  does not will not be bit-identical, and the kit's tests (cARTWORD across kit changes, batch equals
  single runs) compare exactly. Either match the scalar operation order exactly or change the scalar path
  too, in the same commit, and say so.
- Lane-wise reductions sum in a different order from a scalar loop. Any reduction that feeds a compared
  value needs the same order, or the test's bound must be stated in ulps.

## Build

The pom does not enable the incubator module yet. A vector path needs `--add-modules
jdk.incubator.vector` in the compiler arguments and the surefire `argLine`, and in the JMH run.
