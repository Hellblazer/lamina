---
name: gpu-memory
description: Use when planning or writing GPU dispatch (Metal, OpenCL), Panama FFM native memory (MemorySegment, Arena), or the gpu-support dependency for lamina.
---

# GPU and native memory in lamina

The design of record is RDR-093, "Performance design", subsection GPU and Phasing. GPU is phase P3: its own
bead, triggered by the follow-on's sizes (RDR-094 Gap 3). It needs no new RDR; read that subsection first.
lamina has no GPU code yet.

## What RDR-093 fixes

- The case is the batch: a sweep of many networks, millions of values per step. A single cARTWORD run or a
  single 3,609-chunk field is inside the SIMD range, because a dispatch costs about 0.3 ms.
- Framework: gpu-support (`ComputeService` picks Metal, then OpenCL, then CPU; `ResourceHandle` for RAII;
  `MemoryPool`; `CICompatibleGPUTest` with a non-vacuity assert so the suite cannot skip on a machine
  with a GPU).
- Layout [variable][cell][batch]: elementwise passes run one work item per (cell, member); per-member
  reductions run one work group per member.
- Residency: both ping-pong slabs stay on the device; all steps of a run go in one command buffer; the host
  reads back only results (event times, peaks, recorder samples a test asks for).
- First kernel: the fused batch cell pass for the chunk layer with the factored masking sum.
- Equivalence as for SIMD, per lane, plus the never-driven invariant on every lane. Fast-math stays off
  (Metal `fastMathEnabled` false, no `-cl-fast-relaxed-math`): it changes rounding and can create or erase
  a zero.
- The pom gains the gpu-support dependency and `--enable-native-access=ALL-UNNAMED`.

## Panama FFM habits

| Arena | For | Thread-safe |
| --- | --- | --- |
| `Arena.ofShared()` | long-lived device buffers | yes |
| `Arena.ofConfined()` | dispatch temporaries, try-with-resources | one thread |
| `Arena.global()` | permanent native handles | yes |

- Metal shared-storage buffers: 4096-byte aligned `Arena` segments whose length is a multiple of 4096;
  zero-copy on Apple silicon. Do not use Managed storage there.
- Never hand a heap `MemorySegment.ofArray` to a device: the GC moves heap memory.
- Create downcall `MethodHandle`s once at init and reuse them.
- OpenCL zero-copy over an existing aligned allocation: `CL_MEM_USE_HOST_PTR`.
