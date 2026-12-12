# lamina

[![CI](https://github.com/Hellblazer/lamina/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Hellblazer/lamina/actions/workflows/ci.yml)

A Java library for building Stephen Grossberg's laminar cortical circuits and the adaptive resonance
models around them. Every model is a numerical integration of published equations, term by term, and is
tested against the paper's equations and figures rather than tuned to look right.

The library builds the six-layered cortical circuit once, as reusable parts: one class per layer role
(layer 6, layer 4, layers 2/3), typed pathway terms, cortical areas, and the projections between them. A
circuit from a paper is an assembly of those parts with the paper's parameters. The first assembly is
cARTWORD, Grossberg and Kazerounian's model of conscious speech perception and phonemic restoration
([JASA 130(1), 440-460, 2011](https://doi.org/10.1121/1.3589258)); the same layer classes run both of
its cortical areas.

The API is not yet stable.

## The circuit

Each cortical area has three layer roles. One class implements each role, and every layer integrates the
same shunting equation; what differs between layers, and between circuits, is the set of terms a layer
receives.

![One cortical area: layers 6, 4 and 2/3 and the pathways between them](docs/figures/laminar-column.svg)

cARTWORD uses two such areas: an item area driven by the acoustic input, and a list-chunk area whose
layers 2/3 form a masking field. The chunks' total activity G opens the top-down path from the upper
area back to the item area's layer 6.

![cARTWORD assembled from the kit](docs/figures/cartword-circuit.svg)

## Packages

![Package structure and the integration step](docs/figures/library-structure.svg)

| Package | Contents |
| --- | --- |
| `com.hellblazer.lamina.cortical.kernel` | The shunting update and the signal functions, shared by every layer. |
| `com.hellblazer.lamina.cortical.pathway` | Typed pathway terms (linear, gated, rectified, Hill and their combinations), off-surrounds, masking, habituative gates. |
| `com.hellblazer.lamina.cortical.layer` | Layer 6, layer 4 and layers 2/3 as role kernels, configured by data and free of per-circuit branches. |
| `com.hellblazer.lamina.cortical.module` | A cortical area (one state slab, ping-pong buffers) and the projections that join two areas. |
| `com.hellblazer.lamina.cortical.cartword` | The cARTWORD assembly, its published parameters and the stimulus protocols of Figs 3-7. |
| `com.hellblazer.lamina.cortical.kg14` | The Kazerounian and Grossberg (2014) item working memory and masking field assembled from the kit, with its parameters, protocols and the masking pools. |
| `com.hellblazer.lamina.cortical.listparse` | The LIST PARSE circuit of Grossberg and Pearson (2008): the masking field and working memory, the performance circuit and the item-order-rank front end. |
| `com.hellblazer.lamina.cortical.laminart` | LAMINART (Raizada and Grossberg 2001): the front end and V1 and V2 layers 6, 4 and 2/3 on a lattice of positions and orientations. |
| `com.hellblazer.lamina.cortical.lightness` | The retina-to-lightness front end of Hong and Grossberg (2004). |
| `com.hellblazer.lamina.cortical.fillingin` | Boundary-gated surface filling-in (Fang and Grossberg 2009) on the lightness front end. |
| `com.hellblazer.lamina.cortical.match` | ART search for the KG14 chunk field: match and reset, commitment, and the learning trial. |
| `com.hellblazer.lamina.cortical.learning` | The record files of a learning run. |
| `com.hellblazer.lamina.dynamics` | Three earlier hand-written solvers (the habituative transmitter, shunting competition and the LIST PARSE serial recall), kept for their tests; no circuit uses them. |

State is single precision (FP32) and laid out as one slab per area, variable by cell by batch, so a
step allocates nothing and several runs can share one step through the batch dimension.

## Performance, SIMD and GPU

The current kernels are scalar, and the data layout is already the one SIMD and GPU code need. Each area's
state is one `float[]` laid out [variable][cell][batch] with batch innermost, every kernel takes (array,
offset, cells, batch), and each area owns two slabs that it ping-pongs: a step writes
next = cur + dt · f(cur) in the loop that computes f, with no derivative buffer and no allocation. Batch
members are separate networks that step in lockstep; reductions such as off-surround totals are per member
and never sum across the batch. The batch path is tested from the start: a batch of three different inputs
must match three single runs exactly.

What the generality costs is measured. Against a hand-fused scalar step of the same circuit on the same
layout, the role-kernel step takes about 4.0x as long at batch 1 and 3.8x at batch 3 (JMH, logs in
`docs/cartword/bench`). At cARTWORD's size that is about 20 ms for a 600 ms simulation. The hand-fused step
stays in the test suite as the oracle every faster path is checked against.

The speed work is in three steps, each recorded in RDR-093 with its own measured target:

1. Done. The masking-field sum is factored so it costs O(chunks × items per chunk) instead of O(chunks²),
   still scalar: at 3,609 list chunks about 38,000 operations per step instead of 13 million, measured
   about 290x faster than the dense sum (16x at 205 chunks). RDR-093 records the targets and the two it
   missed.
2. SIMD through the JDK Vector API (`jdk.incubator.vector`), over chunks in large fields and over the batch
   dimension in small ones. A single cARTWORD network has no loop long enough to benefit; many networks in
   lockstep do.
3. GPU batches through [gpu-support](https://github.com/Hellblazer/gpu-support) (Metal, then OpenCL, then
   CPU). Both slabs stay on the device for a whole run, and only per-run results come back. A GPU dispatch
   costs about 0.3 ms, so this pays off for sweeps of hundreds to thousands of networks, not single runs.

Each step must match the scalar path within a stated bound, at every vector width and on every batch lane,
and may not loosen any fidelity or figure tolerance. Fast-math stays off, because it changes rounding and
can create or erase an exact zero, and a cell that is never driven must stay exactly zero.

## Using it

Java 25. Releases are published to GitHub Packages:

    <repositories>
        <repository>
            <id>github</id>
            <url>https://maven.pkg.github.com/Hellblazer/lamina</url>
        </repository>
    </repositories>

    <dependency>
        <groupId>com.hellblazer</groupId>
        <artifactId>lamina</artifactId>
        <version>RELEASE_VERSION</version>
    </dependency>

GitHub Packages requires authentication even for public packages: add a `github` server to
`~/.m2/settings.xml` with your GitHub user name and a token that has the `read:packages` scope. To build
from source instead, `./mvnw install` installs the current snapshot into the local repository.

Running cARTWORD on the Fig 3 input:

    CartwordCircuit c = new CartwordCircuit(1, LowerParams.published(), UpperParams.published(),
                                            GateParams.published());
    CartwordProtocol p = CartwordProtocol.fig3();
    float[] state = new float[CartwordCircuit.MEMBER_STATE];
    for (long step = 0; step <= 600L * p.stepsPerMs(); step++) {
        p.write(p.ms(step), c.input(), 0, 1);
        c.step(p.dt());
    }
    c.read(0, state);

`CartwordCircuit` is also the worked example of an assembly: it shows how areas, layers and
projections are put together for a new circuit.

## How the models are checked

`./mvnw test` runs the unit, fidelity and figure tests; CI runs them on every push to `develop`.

`docs/cartword` holds the reference material the cARTWORD assembly is judged against. Nothing in it
comes from the Java code, and the paper itself is not included.

- `transcription.md`: the equations and constants transcribed from the page images.
- `probe/`: an independent double-precision implementation in Python, and its traces.
- `digitize/` and `data/`: the published figures digitized, with a reading uncertainty for each value.
- `probe/expected.tsv`: every target, with the verdict the reference predicts.
- `bench/`: JMH logs for the performance figures quoted in the design record.

The Java tests check the assembly at four levels:

- Each equation term against an independent right-hand side, with deliberate errors that must be caught.
- The full circuit against the reference traces.
- A hand-fused implementation of the same step.
- Source scans: every number in the code cites its source, the shunting equation has one owner, and
  the layer kernels branch on nothing.

The masking-field and LIST PARSE replication reports in `docs/masking-field` record where a published
figure does not follow from the printed equations.

## Design records

`docs/rdr` holds the design records (RDRs). RDR-093 is the design of the cortical library and the
record of how it was built and measured.

## Provenance

This repository was called dyad until it became a library; older records use that name. The code was
first written in a companion repository, ART, which is not public. Design records cite ART commits and
issue ids (`ART-...`), research notes kept outside the repository (cited as T2 or T3 entries), and the lab
machine benchmarks ran on (chas); those references are kept as written for provenance but cannot be
followed from here. Everything needed to build, test and check the models is in this repository.

## License

AGPL-3.0-or-later. See `LICENSE`.
