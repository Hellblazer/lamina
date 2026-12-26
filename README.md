# lamina

[![CI](https://github.com/Hellblazer/lamina/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Hellblazer/lamina/actions/workflows/ci.yml)

Documentation site: [hellblazer.github.io/lamina](https://hellblazer.github.io/lamina/).

lamina is a modular Java implementation of Stephen Grossberg's laminar cortex. It builds the six-layered
cortical circuit once, as reusable parts (one class per layer role, typed pathway terms, cortical areas and
the projections between them), and assembles published circuits from those parts with each paper's
parameters. The same layer classes run vision, working memory and list learning.

The API is not yet stable.

## What it does

| Capability | Circuit | Verdict | Record |
| --- | --- | --- | --- |
| Groups dots into contours, completes a line across a gap, lets attention enhance a target | LAMINART (Raizada and Grossberg 2001) | Partly met (two orientations, five settings changed from the paper; in sample; the ledger grades the attention result E) | [`docs/laminart`](docs/laminart) |
| Fills brightness in up to a boundary and stops at it | Surface filling-in (Fang and Grossberg 2009) on LAMINART's boundary | In sample | [`docs/fillingin`](docs/fillingin) |
| Discounts the illuminant, anchors white, shows simultaneous contrast | Lightness front end (Hong and Grossberg 2004) | Partly met | [`docs/lightness`](docs/lightness) |
| Holds a list in working memory and recalls it in order | LIST PARSE (Grossberg and Pearson 2008) | Partly met | [`docs/list-parse`](docs/list-parse) |
| Picks the chunk for a list among thousands | KG14 masking field (Kazerounian and Grossberg 2014) | Partly met | [`docs/masking-field`](docs/masking-field) |
| Learns a chunk for each list from untrained weights, with a teacher naming each list | KG14 with ART search | In sample (205 lists) | [`docs/masking-field`](docs/masking-field) |
| Stores a list under its chunk and replays it from the chunk alone | KG14 into LIST PARSE layer 6, motor replay | In sample (300 of 300 lists) | [`docs/list-store-recall`](docs/list-store-recall) |
| Recognizes words and restores a phoneme masked by noise | cARTWORD (Grossberg and Kazerounian 2011) | Partly met | [`docs/cartword`](docs/cartword) |

"Partly met" means some of the circuit's tests pass and some do not; the [scoreboard](docs/README.md) says
which. "In sample" means the result passes on the data it was tuned or chosen on and has not been confirmed
on data held back from that work. "Met" is used only where the [results ledger](docs/ledger/README.md) grades
the claim A, and the build fails otherwise. Current work: resonance between the list chunks and working memory
([RDR-103](docs/rdr/RDR-103-laminar-resonance-between-list-chunks-and-working-memory.md)).

## The circuit

Each cortical area has three layer roles. One class implements each role, and every layer integrates the
same shunting equation. Layers and circuits differ only in the terms each layer receives.

![One cortical area: layers 6, 4 and 2/3 and the pathways between them](docs/figures/laminar-column.svg)

cARTWORD, the first assembly, uses two such areas: an item area driven by the acoustic input, and a list-chunk area whose
layers 2/3 form a masking field. The chunks' total activity G opens the top-down path from the upper
area back to the item area's layer 6.

![cARTWORD assembled from the kit](docs/figures/cartword-circuit.svg)

LIST PARSE uses the same split: a working memory of items (layer 4 X and layer 6 Y) and a list-chunk area
above it. X drives the chunks through weights W, and the chunks read back into layer 6 through weights M;
both are learned on the kit by the instar and outstar laws. With KG14's learned chunks in that upper
area, a stored row lets one cued chunk replay its list in order (RDR-102).

![LIST PARSE assembled from the kit](docs/figures/listparse-circuit.svg)

LAMINART stacks two areas for vision. Each layer is a lattice of positions and orientations; layers 2/3
group contours through a bipole kernel, V1 drives V2 bottom-up, and V2's layer 6 returns to V1's layer 6,
which reaches layer 4 only through its on-centre and off-surround. That is the ART matching rule in laminar
form.

![LAMINART assembled from the kit](docs/figures/laminart-circuit.svg)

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
| `com.hellblazer.lamina.cortical.store` | The Bradski, Carpenter and Grossberg (1994) STORE 1 and STORE 2 working memory assembled from the kit ([record](docs/store/README.md)). |
| `com.hellblazer.lamina.cortical.artphone` | The Grossberg, Boardman and Cohen (1997) ARTPHONE resonance of an item, a chunk and two transmitter gates, with its rate-dependent gain, assembled from the kit ([record](docs/artphone/README.md)). |
| `com.hellblazer.lamina.cortical.listparse` | The LIST PARSE circuit of Grossberg and Pearson (2008): the masking field and working memory, the performance circuit and the item-order-rank front end. |
| `com.hellblazer.lamina.cortical.laminart` | LAMINART (Raizada and Grossberg 2001): the front end and V1 and V2 layers 6, 4 and 2/3 on a lattice of positions and orientations. |
| `com.hellblazer.lamina.cortical.lightness` | The retina-to-lightness front end of Hong and Grossberg (2004). |
| `com.hellblazer.lamina.cortical.fillingin` | Boundary-gated surface filling-in (Fang and Grossberg 2009) on the lightness front end. |
| `com.hellblazer.lamina.cortical.match` | ART search for the KG14 chunk field: match and reset, commitment, and the learning trial. |
| `com.hellblazer.lamina.cortical.learning` | The record files of a learning run. |

State is single precision (FP32) and laid out as one slab per area, variable by cell by batch, so a
step allocates nothing and several runs can share one step through the batch dimension.

## Performance, SIMD and GPU

The kernels are scalar today, but the data is already laid out the way SIMD and GPU code need it. Each area's
state is one `float[]` laid out [variable][cell][batch] with batch innermost, every kernel takes (array,
offset, cells, batch), and each area owns two slabs that it ping-pongs: a step writes
next = cur + dt · f(cur) in the loop that computes f, with no derivative buffer and no allocation. Batch
members are separate networks that step in lockstep; reductions such as off-surround totals are per member
and never sum across the batch. A test checks that a batch of three different inputs
matches three single runs exactly.

The general kernels are slower than hand-written code. Against a hand-fused scalar step of the same circuit
on the same layout, the role-kernel step takes about 4.0x as long at batch 1 and 3.8x at batch 3 (JMH, logs in
`docs/cartword/bench`). At cARTWORD's size that is about 41 ms for a 600 ms simulation: 24,000 steps (40 per ms, from `DT` and `MS_PER_UNIT` in `CartwordProtocol`), at 1,703 ns per role-kernel step against 418 ns for the hand-fused step (batch 1, `docs/cartword/bench/readingA-step.txt`), so about 10 ms for the hand-fused run. The hand-fused step
stays in the test suite, and every faster path is checked against it.

Speeding it up is planned in three steps, each with a measured target in RDR-093:

1. Done. The masking-field sum is factored so it costs O(chunks × items per chunk) instead of O(chunks²),
   still scalar: at 3,609 list chunks about 38,000 operations per step instead of 13 million, measured
   about 240x to 290x faster than the dense sum across the four configurations benchmarked (268x for the
   Hill term the circuit uses; 14x to 16x at 205 chunks), from one benchmark run on a shared host. RDR-093
   records the targets and the two it missed.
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

To build a new circuit, start from `CartwordCircuit`: it shows how areas, layers and projections are put
together.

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

`docs/rdr` holds the design records (RDRs), one per circuit or kit change, with an index in
[`docs/rdr/README.md`](docs/rdr/README.md). RDR-093 is the design of the cortical library and the record of how
it was built and measured.

## Provenance

This repository was called dyad until it became a library, and older records use that name. The code was
first written in a companion repository, ART, which is not public. Older design records cite ART
commits and issues, research notes kept elsewhere, and a lab machine; those references cannot be followed
from here. Everything needed to build, test and check the models is in this repository.

## License

AGPL-3.0-or-later. See `LICENSE`.
