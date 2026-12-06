---
name: gpu-memory
description: Use when planning or writing GPU dispatch (Metal, OpenCL), Panama FFM native memory (MemorySegment, Arena), or a dependency on the gpu-support framework for lamina.
---

# GPU and native memory in lamina

lamina has no GPU code and no dependency on gpu-support. Adding either is an architecture choice and
gets an RDR first. The state layout ([variable][cell][batch], FP32, ping-pong slabs) is the one a GPU
kernel needs, and the batch dimension is the lever: many independent runs of one circuit per dispatch.

## gpu-support

External framework: https://github.com/Hellblazer/gpu-support. `ResourceHandle<T>` (RAII lifecycle with
leak detection), `MemoryPool`, `ComputeService` (Metal, then OpenCL, then CPU), and a test base class that
skips cleanly when no GPU is present. Use it rather than writing a lifecycle by hand.

## Panama FFM

| Arena | For | Thread-safe |
| --- | --- | --- |
| `Arena.ofShared()` | long-lived GPU buffers | yes |
| `Arena.ofConfined()` | dispatch temporaries, try-with-resources | one thread |
| `Arena.global()` | permanent native handles | yes |

- `allocate(size, 64)` for SIMD alignment; `allocate(size, 4096)` with a length that is a multiple of 4K
  for Metal zero-copy buffers.
- Never hand a heap `MemorySegment.ofArray` to a GPU: the GC moves heap memory.
- Prefer an Arena to `ByteBuffer.allocateDirect`.

## Metal (Apple Silicon)

- `MTLResourceStorageModeShared` is zero-copy on unified memory; do not use Managed.
- Create downcall `MethodHandle`s once at init and reuse them.
- Encode many steps into one command buffer: one sync point, not one per step.

## OpenCL

- `CL_MEM_USE_HOST_PTR` for zero-copy over an existing 4096-aligned allocation.

## The integration loop on a GPU

- The whole loop stays on the GPU. A full-state readback per step is slower than the CPU.
- Ping-pong buffer pointers each step; no copies.
- Read back only scalars during the loop (a convergence measure, a readout crossing).
- Crossover on an M4 Max in the ART project: CPU SIMD below about 65K elements, GPU above it or at
  batch 64 and up. Re-measure for lamina's kernels before relying on it.

## Fidelity

A GPU kernel is another implementation of the same step. It is tested against the CPU step on the same
inputs, with the bound stated in ulps, and the CPU path stays the reference.
