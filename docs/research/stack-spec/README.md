# Modular cortical stack: specification sources

This directory holds the evidence for the specification of lamina's modular cortical stack. The specification covers the whole modelled system: vision, audition and speech, working memory and chunking, cognitive-emotional circuits, timing, navigation and motor control. The design of record is `../cortical-stack/README.md`. The specification builds on it.

The documents form a hierarchy. Each level is built from the level below it and cites it.

| Level | Directory | One document per | Built from |
| --- | --- | --- | --- |
| 3 | `specification.md`, with its companion directory `spec-parts/` (parts P1 to P6) | the stack | the subsystem documents |
| 2 | `subsystems/` | subsystem (S01 to S16) | the paper extracts, the round 1 reader reports, lamina's code and RDRs |
| 1 | `papers/` | paper, read whole | the paper's full text in DEVONthink |
| 0 | `../corpus-map.md`, `../corpus-map.tsv` | the corpus | catalog, topic taxonomy, document-level search |

A claim at any level carries a locator to the level below. A paper extract cites equation, table, figure, section or page. A subsystem document cites a paper extract (`papers/<tumbler>.md`, then the locator inside it). The specification cites the subsystem documents. A claim that rests on a search excerpt, not on a whole reading, is marked [excerpt]. An inference is marked [inferred].

## Subsystems

| Id | Name | Scope |
| --- | --- | --- |
| S01 | front-end | retina, LGN, contrast normalization, discounting the illuminant |
| S02 | boundary | oriented filtering, BCS, bipole grouping, illusory contours, laminar V1 and V2 grouping |
| S03 | surface | FCS, filling-in, lightness, brightness, anchoring, colour |
| S04 | depth | stereopsis, 3-D surfaces, figure-ground, border ownership, FACADE, 3D LAMINART |
| S05 | motion | MT and MST, aperture problem, formotion, 3D FORMOTION, heading |
| S06 | object-scene | ART and ARTMAP category learning, invariant object learning, shrouds, ARTSCAN, ARTSCENE |
| S07 | matching-search | ART matching rule, resonance, vigilance, orienting and reset, memory search |
| S08 | working-memory | item-order-rank working memory, STORE, LIST PARSE, lisTELOS, recall |
| S09 | chunking-language | masking fields, list chunks, speech and word perception, auditory streaming, pitch |
| S10 | cognitive-emotional | CogEM, gated dipoles, conditioning, amygdala and orbitofrontal value, basal ganglia, TELOS |
| S11 | timing | adaptive and spectral timing, START, hippocampus and cerebellum in timing |
| S12 | navigation | stripe, grid and place cells, path integration |
| S13 | eye-motor | saccades, FEF microcircuit, VITE, DIRECT, reaching, cerebellar learning, motor sequences |
| S14 | laminar-thalamocortical | the laminar design across areas, SMART, thalamocortical loops, layers 1 and 5, oscillations |
| S15 | foundations | shunting networks, signal functions, instar and outstar laws, habituative gates, Cohen-Grossberg, stability |
| S16 | physiology-rivals | laminar anatomy and physiology, canonical microcircuits, predictive coding, normalization, rival models |

## How each level was made

Level 0 sorts the art-papers collection into subsystems from catalog metadata, the collection's topic taxonomy and document-level queries, checked against titles.

Round 1 put one reader agent on each subsystem. Each reader read at most two central papers whole and wrote a report to T3 (collection art-architecture, titles `spec-r1-<id>-<name>-2026-12-15`). Each report has a section 12 that lists the other core papers and the questions an extractor must answer about each.

Level 1 put one extractor agent on each paper in those lists. The extractor reads the paper whole and writes `papers/<tumbler>.md` from the template in `papers/TEMPLATE.md`. A paper needed by several subsystems is extracted once, and the extractor answers all of their questions.

Level 2 folds the extracts into the round 1 reports, one subsystem document per subsystem.

Level 3 is written from the subsystem documents. Its parts are the canonical module and the variations each area allows; the projection catalogue (every signal between subsystems, with its type, sign and time scale); learning and search; timing and stability; traceability from papers to equations to code; and the build order.
