# Scoreboard

Where each circuit stands. Every circuit is built from the paper's printed equations and tested against what the paper says it can do, with the tests written down before the runs. Where we had to change the paper's model to make something work, the change is optional and the paper's version stays the default. Each circuit's own page has the full record; the design decisions are in the [RDRs](rdr/README.md).

| Circuit | Verdict | What it does | What it does not do | Next |
| --- | --- | --- | --- | --- |
| [cARTWORD](cartword/README.md) | Partly met | Recognizes a word from its sounds, restores a sound masked by noise, and lets a later sound change how an earlier one is heard. | Restoration only works with the paper's noise if we add a threshold on the item signal. It also loses the word over a long silence, and noise alone can produce a word. | none |
| [LIST PARSE](list-parse/README.md) | Partly met | Holds a list of up to four items and recalls it in order, with no repeats. Its timing between recalled items matches the paper's Figure 15. | Lists that repeat an item fail unless we add a front end that the paper does not have. | none |
| [List-chunk learning](masking-field/rdr-099/capability/README.md) | In sample | Starting from untrained weights, learns one chunk for each of 205 lists, with a teacher naming the list. | It needs the teacher. | lamina-0la |
| [List store and recall](list-store-recall/README.md) | In sample | Stores each learned list under its chunk; cueing the chunk alone replays the list in order (300 of 300). | Working memory does not yet feed back to the chunks, and storing needs the paper's top-down term left out: with it on during store, 0 of 80 lists replayed exactly, against 80 of 80 with it off (check of 2026-12-12, list-store-recall README). The 300 of 300 verdict runs leave it out, as G08 does. | Close that loop ([RDR-103](rdr/RDR-103-laminar-resonance-between-list-chunks-and-working-memory.md)) |
| [LAMINART](laminart/README.md) | Partly met, with five settings changed | Groups dots into lines, completes a line across a gap, lets attention boost a target, and prefers a smooth contour to a sharp one. | It runs at two orientations; the twelve-orientation version is on hold. With the paper's own settings it does not reproduce two of its figures. | none |
| [KG14 masking field](masking-field/README.md) | Partly met | Picks the right list chunk among hundreds; after the commitment fix, learned weights are exact at up to 1,099 chunks. | With unlearned weights a chunk for a longer list wins in some weight draws, 3 to 5 of 100 at 205 chunks and 28 to 52 at 3,609, unless the masking pool is normalized for size, which the paper does not do. | Learned runs at 8 and 9 items (lamina-8t0) |
| [Filling-in](fillingin/README.md) | In sample | Brightness spreads inside a closed boundary and stops at it (24 of 24 shapes), leaks through a gap, and matches the lightness model. | It uses LAMINART's boundary, which is slow on large images (minutes to hours). | none |
| [Lightness](lightness/README.md) | Partly met | Ignores the overall light level, makes the lightest patch white, and shows simultaneous contrast. | It misses four anchoring effects, among them the effect of a black frame. | none |

## Directories

- [`rdr/`](rdr/): [RDR-093](rdr/RDR-093-laminar-cortical-module.md) to [RDR-108](rdr/RDR-108-artphone-on-the-kit.md), each with its status in the index, with [`REGISTER.md`](rdr/REGISTER.md) (how to write one), [`TEMPLATE.md`](rdr/TEMPLATE.md), post-mortems and figures. Index in [`rdr/README.md`](rdr/README.md).
- [`cartword/`](cartword/): cARTWORD reference artifacts (probe, digitized figures, transcription) and the capability record.
- [`masking-field/`](masking-field/): KG14 and CG87 probes, the scale studies, the learned arm at scale, the [RDR-099](rdr/RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md) records. Index in [`masking-field/README.md`](masking-field/README.md).
- [`store/`](store/): STORE 1 and STORE 2 working memory and its fidelity results, in [`store/README.md`](store/README.md).
- [`artphone/`](artphone/): ARTPHONE, the speech-categorization resonance, and its figure and Repp-series results, in [`artphone/README.md`](artphone/README.md).
- [`list-parse/`](list-parse/): the LIST PARSE performance study. Index in [`list-parse/README.md`](list-parse/README.md).
- [`laminart/`](laminart/): LAMINART audit, the [RDR-096](rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md) to [RDR-098](rdr/RDR-098-laminart-combined-levers-w-minus-and-stable-states.md) records, the capability record, benchmarks. Index in [`laminart/README.md`](laminart/README.md).
- [`list-store-recall/`](list-store-recall/): the [RDR-102](rdr/RDR-102-list-store-and-recall.md) study: KG14 chunks, an outstar into LIST PARSE layer 6 and replay of each list from its chunk, with the top-down check, the three runs and [`run.sh`](list-store-recall/run.sh). Index in [`list-store-recall/README.md`](list-store-recall/README.md).
- [`lightness/`](lightness/): the retina-to-lightness front end and its capability results.
- [`fillingin/`](fillingin/): boundary-gated surface filling-in and its capability results.
- [`research/`](research/): audits and sweeps that choose what to port next. Index in [`research/README.md`](research/README.md).
- [`figures/`](figures/): SVG circuit figures used by the [repository README](../README.md) and the RDRs.

## Identifiers in the records

The records name beads (`lamina-xxx`) and T2 memory entries (written T2 `project/title`). Beads live in the Dolt store behind `bd` and T2 entries in Nexus memory; neither is in this repository, and no tracked file under `.beads/` holds the issues. They stay in the text as the trail to the reasoning and the ledgers behind a result. In `docs/`, about 190 tracked files name a bead and 21 cite a T2 key (64 citations); `src/`, [`README.md`](../README.md) and [`CLAUDE.md`](../CLAUDE.md) carry them too.
