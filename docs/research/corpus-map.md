# Corpus map of knowledge__art-papers by Grossberg subsystem

Date: 2026-12-15. This file assigns each document in the knowledge__art-papers collection (catalog owner tumblers 1.12.*) to a primary subsystem of Grossberg's modelled brain system, with secondary subsystems where a paper bears on more than one. The companion table is docs/research/corpus-map.tsv, one row per document with the same assignments and a note on each.

The catalog lists 301 entries whose physical collection is knowledge__art-papers__voyage-context-3__v1. Three are aliases and are not mapped: 1.12.448 (alias_of points at itself), 1.12.461 (alias of 1.12.500) and 1.12.557 (alias of 1.12.444). That leaves 298 documents, each with one primary.

## How the map was made

The document list came from nx catalog list with --owner 1.12 and a limit of 1000, filtered to the art-papers collection. The paper and prose types were read together in that one listing. The --type listing alone is capped at 50 rows per call, so it would have truncated the collection.

For each of the 16 subsystems, three plain-language queries were run against the collection with 60 chunk hits per query (48 queries in all). They were run with nx search --json rather than the conexus query tool, so that 48 result sets did not pass through the conversation. The collection and the embedding model are the same. Each hit carries its document tumbler and a vector distance. A document's distance for a subsystem is the smallest distance over its chunks in that subsystem's three queries. 262 of the 301 entries appeared in at least one query. 38 mapped entries appeared in none and were assigned from title, from the book or report context, or from the excerpts of their nearest chunks.

The 37 taxonomy topics were read with nx taxonomy list. Each label was mapped to one or more subsystems by its wording (table below). Per-chunk topic tags came back with the search hits, but they describe chunks rather than papers, so they were not used to assign documents.

Primary and secondary assignments were made from the query distances, the title, author and year, and, where the title did not settle the subject, the text of the best-matching retrieved chunk. The first chunk and the abstracts were not read. Where the queries and the title disagreed, the title decided and the note column says so. Each document has a confidence value. High means the title, the author and the query profile agree. Medium means the title is clear but the query profile is diffuse. Low means the title is a file name or chapter label, the retrieved text is a reference list, or the paper is outside the brain-model scope.

The S16 rule needs stating. The S16 definition includes non-Grossberg physiology and anatomy, and rival or related models including contour-integration models and normalization. Papers in those classes take S16 as primary, and their subject subsystem (S02 for contour grouping, S01 for normalization, for example) is recorded as secondary. A reader who wants subject-first counts can read the secondary column. This rule accounts for most of the 80 S16 primaries.

## Subsystems

| ID | Subsystem | Scope |
|---|---|---|
| S01 | front-end | retina, LGN, early contrast normalization |
| S02 | boundary | oriented filtering, BCS, bipole grouping, illusory contours, LAMINART laminar V1/V2 grouping |
| S03 | surface | FCS, filling-in, lightness, brightness, colour |
| S04 | depth | stereo, 3-D surfaces, figure-ground, FACADE, 3-D LAMINART, border ownership |
| S05 | motion | MT/MST, formotion, 3-D FORMOTION, motion capture |
| S06 | object-scene | ART and ARTMAP category learning, invariant object categories, ARTSCAN, attentional shrouds, ARTSCENE, view and position invariance |
| S07 | matching-search | ART matching rule, top-down attention, vigilance, orienting and mismatch reset, memory search |
| S08 | working-memory | item-order-rank working memory, STORE, LIST PARSE, primacy and recency gradients, sequence recall |
| S09 | chunking-language | masking fields, list chunks, speech and word perception (ARTPHONE, ARTWORD, cARTWORD, PHONET), auditory streaming, pitch, ARTSTREAM |
| S10 | cognitive-emotional | CogEM, amygdala, orbitofrontal value, gated dipoles, opponent processing, conditioning, reinforcement, basal ganglia gating, TELOS, MOTIVATOR |
| S11 | timing | adaptive and spectral timing, hippocampus, START, trace conditioning |
| S12 | navigation | grid cells, place cells, path integration, entorhinal cortex |
| S13 | eye-motor | saccades (FEF, SC, LIP), VITE, DIRECT, arm control, posture, cerebellum, sequential movement |
| S14 | laminar-thalamocortical | SMART, laminar cortex generally, thalamocortical oscillations, resonance and consciousness surveys |
| S15 | foundations | shunting dynamics, instar and outstar learning, Cohen-Grossberg and content-addressable memory, stability theorems, general surveys of the theory |
| S16 | physiology-rivals | non-Grossberg physiology and anatomy of cortex, and rival or related models (predictive coding, normalization, deep and recurrent networks, contour-integration models, crowding) |

## Topic labels mapped to subsystems

| Topic label | Taxonomy count | Subsystems | Note |
|---|---|---|---|
| References and citations | 4882 | none | Reference-list chunks; not a topic |
| Equations, notation and tables | 3601 | none | Notation and table chunks; not a topic |
| Bipole oriented cell grouping | 2066 | S02 |  |
| Laminar cortical V1/LGN attention | 1621 | S02, S07, S14 | Attention within laminar V1 circuits |
| Boundary and texture segmentation | 1284 | S02 |  |
| ARTMAP classification training | 1253 | S06 |  |
| Lightness and color perception | 1165 | S03 |  |
| 3D depth surface perception | 1056 | S04 |  |
| Speech perception and silence | 1010 | S09 |  |
| Attentional shrouds and invariant objects | 986 | S06, S07 |  |
| Item-order working memory | 950 | S08 |  |
| Neural models of brains | 857 | S15 | General survey label |
| Laminar thalamocortical oscillations | 850 | S14 |  |
| Color boundary surface perception | 831 | S03, S02 |  |
| Predictive processing and prediction error | 788 | S16 | Rival-model label |
| Masking field list chunks | 774 | S09, S08 |  |
| Fuzzy ARTMAP mathematical formulation | 719 | S06, S15 |  |
| MT motion direction perception | 715 | S05 |  |
| Depth, boundary, and surface perception | 686 | S04, S02, S03 |  |
| FEF saccade planning cells | 601 | S13 |  |
| Data clustering methods | 576 | S06 | Clustering rivals also sit under S16 |
| Amygdala drive and value | 570 | S10 |  |
| ARTMAP recognition learning networks | 531 | S06 |  |
| Movement velocity signal timing | 515 | S13, S11 | VITE-style movement timing |
| Arm movement target positioning | 506 | S13 |  |
| Numerical representation models | 474 | S11, S08 | Uncertain: the label's chunks are mostly timing papers; the two multi-digit papers also fit S08 |
| ART attention and resonance matching | 454 | S07 |  |
| Classical conditioning CS shock | 436 | S10, S11 |  |
| Catastrophic forgetting in ART learning | 429 | S06, S07 |  |
| Vigilance and category prototypes | 421 | S06, S07 |  |
| Timed conditioning and hippocampus | 401 | S11, S12 |  |
| Orienting arousal mismatch reset | 327 | S07 |  |
| Auditory pitch and streaming | 327 | S09 |  |
| Animat reactive motor-visual modules | 305 | S13, S12 |  |
| Posture and movement coordinates | 305 | S13 |  |
| Gated dipole transmitter rebound | 289 | S10 |  |
| Grid and place cells | 289 | S12 |  |

The labels References and citations and Equations, notation and tables map to no subsystem.

## Papers by primary subsystem

### S01 front-end

Scope: retina, LGN, early contrast normalization. Primary papers: 1. Papers listing S01 as secondary: 21.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1995 | Alan Gove | Brightness perception, illusory contours, and corticogeniculate feedback | 1.12.472 | medium |

Secondary for: 1.12.588, 1.12.440, 1.12.456, 1.12.459, 1.12.469, 1.12.306, 1.12.383, 1.12.482, 1.12.397, 1.12.361, 1.12.278, 1.12.329, 1.12.501, 1.12.441, 1.12.556, 1.12.574, 1.12.510, 1.12.506, 1.12.541, 1.12.545, 1.12.552.

### S02 boundary

Scope: oriented filtering, BCS, bipole grouping, illusory contours, LAMINART laminar V1/V2 grouping. Primary papers: 28. Papers listing S02 as secondary: 69.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1985 | Stephen Grossberg | Neural dynamics of perceptual grouping: Textures, boundaries, and emergent segmentations | 1.12.339 | high |
| 1985 | Stephen Grossberg | Neural dynamics of form perception: Boundary completion, illusory figures, and neon color spreading | 1.12.360 | high |
| 1996 | Stephen Grossberg | Visual brain and visual perception: how does the cortex do perceptual grouping? (CAS/CNS-TR-96-018) | 1.12.588 | high |
| 1997 | Stephen Grossberg | Visual brain and visual perception: how does the cortex do perceptual grouping? | 1.12.442 | high |
| 1997 | Stephen Grossberg | Visual brain and visual perception: how does the cortex do perceptual grouping? | 1.12.447 | high |
| 1997 | Birgitta Dresp | Contour integration across polarities and spatial gaps: From local contrast filtering to global grouping | 1.12.474 | medium |
| 1997 | Stephen Grossberg | Cortical synchronization and perceptual framing | 1.12.494 | medium |
| 1997 | Lance R. Williams | Stochastic completion fields: a neural model of illusory contour shape and salience | 1.12.568 | high |
| 1999 | Ennio Mingolla | A neural network for enhancing boundaries and surfaces in synthetic aperture radar images | 1.12.484 | low |
| 2000 | Stephen Grossberg | A Neural Model of how Horizontal and Interlaminar Connections of Visual Cortex Develop into Adult Circuits that Carry Out Perceptual Grouping and Learning | 1.12.304 | medium |
| 2000 | (none in catalog) | Grossberg & Raizada (2000) Contrast-sensitive perceptual grouping and object-based attention in the laminar circuits of primary visual cortex | 1.12.422 | high |
| 2000 | William D. Ross | Visual cortical mechanisms of perceptual grouping: interacting layers, networks, columns, and maps | 1.12.440 | high |
| 2001 | Rajeev D. S. Raizada | Context-Sensitive Binding by the Laminar Circuits of V1 and V2: A Unified Model of Perceptual Grouping, Attention, and Orientation Contrast | 1.12.354 | high |
| 2001 | Stephen Grossberg | Linking the laminar circuits of visual cortex to visual perception: Development, grouping, and attention | 1.12.481 | high |
| 2001 | Stephen Grossberg | A neural model of how horizontal and interlaminar connections of visual cortex develop into adult circuits that carry out perceptual grouping and learning | 1.12.502 | medium |
| 2001 | Wilson S. Geisler | Edge co-occurrence in natural images predicts contour grouping performance | 1.12.569 | medium |
| 2002 | Stephen Grossberg | THALAMOCORTICAL DYNAMICS OF THE McCOLLOUGH EFFECT: BOUNDARY-SURFACE ALIGNMENT THROUGH PERCEPTUAL LEARNING | 1.12.371 | low |
| 2004 | Arash Yazdanbakhsh | Fast Synchronization of Perceptual Grouping in Laminar Visual Cortical Circuits | 1.12.298 | medium |
| 2007 | Gail A. Carpenter | CONFIGR: A vision-based model for long-range figure completion | 1.12.314 | high |
| 2007 | Rushi Bhatt | Texture segregation by visual cortex: Perceptual grouping, attention, and learning | 1.12.359 | high |
| 2010 | Jasmin Leveille | Running as fast as it can: How spiking dynamics form object groupings in the laminar circuits of visual cortex | 1.12.476 | medium |
| n.d. | (none in catalog) | 05_Ch03_How_a_Brain_Sees_Constructing_Reality | 1.12.352 | low |
| n.d. | (none in catalog) | 06_Ch04_How_a_Brain_Sees_Neural_Mechanisms | 1.12.385 | medium |
| n.d. | (none in catalog) | How the Brain Sees: Fundamentals and Recent Progress in Modeling Vision | 1.12.401 | low |
| n.d. | (none in catalog) | RaizadaGrossberg-TR-00-008 | 1.12.456 | low |
| n.d. | (none in catalog) | GrossbergRaizada-TR-1999-008 | 1.12.457 | medium |
| n.d. | (none in catalog) | GrossbergWilliamson-TR-2000 | 1.12.458 | medium |
| n.d. | (none in catalog) | GrossbergWilliamson-TR-1998 | 1.12.459 | medium |

Secondary for: 1.12.472, 1.12.337, 1.12.483, 1.12.485, 1.12.493, 1.12.281, 1.12.406, 1.12.407, 1.12.408, 1.12.364, 1.12.487, 1.12.589, 1.12.491, 1.12.482, 1.12.436, 1.12.477, 1.12.397, 1.12.361, 1.12.486, 1.12.437, 1.12.438, 1.12.524, 1.12.384, 1.12.329, 1.12.253, 1.12.499, 1.12.390, 1.12.439, 1.12.344, 1.12.441, 1.12.500, 1.12.414, 1.12.301, 1.12.287, 1.12.528, 1.12.284, 1.12.289, 1.12.565, 1.12.563, 1.12.445, 1.12.492, 1.12.496, 1.12.446, 1.12.449, 1.12.480, 1.12.443, 1.12.444, 1.12.470, 1.12.473, 1.12.495, 1.12.471, 1.12.475, 1.12.488, 1.12.490, 1.12.479, 1.12.478, 1.12.560, 1.12.576, 1.12.532, 1.12.536, 1.12.522, 1.12.525, 1.12.529, 1.12.508, 1.12.526, 1.12.511, 1.12.538, 1.12.544, 1.12.555.

### S03 surface

Scope: FCS, filling-in, lightness, brightness, colour. Primary papers: 15. Papers listing S03 as secondary: 19.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1971 | Edwin H. Land | Lightness and Retinex theory | 1.12.566 | high |
| 1987 | Stephen Grossberg | Cortical dynamics of three-dimensional form, color, and brightness perception: I. Monocular theory | 1.12.337 | medium |
| 1987 | Stephen Grossberg | Neural dynamics of surface perception: Boundary webs, illuminants, and shape-from-shading | 1.12.483 | medium |
| 1988 | Stephen Grossberg | Neural dynamics of 1-D and 2-D brightness perception: A unified model of classical and recent phenomena | 1.12.469 | high |
| 1999 | Birgitta Dresp | Spatial facilitation by color and luminance edges: Boundary, surface, and attentional factors | 1.12.485 | medium |
| 1999 | Alan Gilchrist | An anchoring theory of lightness perception | 1.12.567 | medium |
| 1999 | Stephen Grossberg | Neural dynamics of binocular brightness perception | 1.12.577 | medium |
| 2003 | Stephen Grossberg | Filling-in the forms: Surface and boundary interactions in visual cortex | 1.12.493 | medium |
| 2004 | Simon Hong | A neuromorphic model for achromatic and chromatic surface representation of natural images | 1.12.306 | high |
| 2005 | Baingio Pinna | The watercolor illusion and neon color spreading: a unified analysis of new case | 1.12.281 | medium |
| 2006 | Stephen Grossberg | A Neural Model of Surface Perception: Lightness, Anchoring, and Filling-In | 1.12.383 | high |
| 2010 | (none in catalog) | Surface construction by a 2-D differentiation–integration process: A neurocomputational model for perceived border ownership, depth, and lightness in Kanizsa figures. | 1.12.537 | low |
| n.d. | (none in catalog) | Grossberg 2019 How we see art and how artists make it | 1.12.406 | medium |
| n.d. | (none in catalog) | Grossberg 2008 The art of seeing and painting | 1.12.407 | medium |
| n.d. | (none in catalog) | Grossberg & Zajac 2017 How humans consciously see paintings | 1.12.408 | medium |

Secondary for: 1.12.472, 1.12.339, 1.12.360, 1.12.484, 1.12.371, 1.12.352, 1.12.385, 1.12.401, 1.12.364, 1.12.487, 1.12.491, 1.12.334, 1.12.353, 1.12.486, 1.12.437, 1.12.438, 1.12.524, 1.12.284, 1.12.323.

### S04 depth

Scope: stereo, 3-D surfaces, figure-ground, FACADE, 3-D LAMINART, border ownership. Primary papers: 20. Papers listing S04 as secondary: 22.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1987 | Stephen Grossberg | Cortical dynamics of three-dimensional form, color, and brightness perception: II. Binocular theory | 1.12.364 | high |
| 1994 | Stephen Grossberg | 3-D vision and figure-ground separation by visual cortex | 1.12.487 | high |
| 1996 | Niall McLoughlin | Cortical computation of stereo disparity (CAS/CNS-TR-96-022) | 1.12.589 | high |
| 1997 | Stephen Grossberg | Cortical dynamics of three-dimensional figure-ground perception of two-dimensional pictures | 1.12.491 | medium |
| 1998 | Stephen Grossberg | Texture segregation, surface representation, and figure-ground separation | 1.12.482 | medium |
| 2000 | Frank Kelly | NEURAL DYNAMICS OF 3-D SURFACE PERCEPTION: FIGURE-GROUND SEPARATION AND LIGHTNESS PERCEPTION | 1.12.334 | high |
| 2002 | Séverine Durand | Depth perception from pairs of overlapping cues in pictorial displays | 1.12.307 | high |
| 2003 | Stephen Grossberg | A laminar cortical model of stereopsis and three-dimensional surface perception | 1.12.436 | high |
| 2003 | Stephen Grossberg | How does the cerebral cortex work? Development, learning, attention, and 3D vision by laminar circuits of visual cortex | 1.12.477 | medium |
| 2004 | Stephen Grossberg | A LAMINAR CORTICAL MODEL FOR 3D PERCEPTION OF SLANTED AND CURVED SURFACES AND OF 2D IMAGES: DEVELOPMENT, ATTENTION, AND BISTABILITY | 1.12.397 | high |
| 2005 | Stephen Grossberg | Laminar Cortical Dynamics of 3D Surface Perception: Stratification, Transparency, and Neon Color Spreading | 1.12.353 | medium |
| 2005 | Yongqiang Cao | A Laminar Cortical Model of Stereopsis and 3D Surface Perception: Closure and da Vinci Stereopsis | 1.12.387 | high |
| 2007 | Stephen Grossberg | A neural model of 3D shape-from-texture: Multiple-scale filtering, boundary grouping, and surface filling-in | 1.12.361 | medium |
| 2008 | Stephen Grossberg | How does binocular rivalry emerge from cortical mechanisms of 3-D vision? | 1.12.486 | high |
| 2009 | Liang Fang | From stereogram to surface: how the brain sees the world in depth | 1.12.437 | high |
| 2012 | Yongqiang Cao | Stereopsis and 3D surface perception by spiking neurons in laminar cortical circuits: A method for converting neural rate models into spiking models | 1.12.438 | high |
| 2015 | Stephen Grossberg | Binocular fusion and invariant category learning due to predictive remapping during scanning of a depthful scene with eye movements | 1.12.527 | medium |
| 2016 | Stephen Grossberg | Cortical Dynamics of Figure-Ground Separation in Response to 2D Pictures and 3D Scenes: How V2 Combines Border Ownership, Stereoscopic Cues, and Gestalt Grouping Rules | 1.12.524 | high |
| n.d. | (none in catalog) | 13_Ch11_How_We_See_the_World_in_Depth | 1.12.345 | high |
| n.d. | (none in catalog) | Breaking and restoring ocular balance: Temporal interactions in binocular rivalry and stereopsis - PMC | 1.12.554 | low |

Secondary for: 1.12.371, 1.12.352, 1.12.401, 1.12.337, 1.12.483, 1.12.469, 1.12.577, 1.12.493, 1.12.281, 1.12.383, 1.12.537, 1.12.407, 1.12.384, 1.12.264, 1.12.392, 1.12.512, 1.12.572, 1.12.571, 1.12.509, 1.12.519, 1.12.511, 1.12.544.

### S05 motion

Scope: MT/MST, formotion, 3-D FORMOTION, motion capture. Primary papers: 7. Papers listing S05 as secondary: 4.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 2001 | Christopher C. Pack | A Neural Model of Smooth Pursuit Control and Motion Perception by Cortical Area MST | 1.12.340 | high |
| 2001 | Stephen Grossberg | NEURAL DYNAMICS OF MOTION INTEGRATION AND SEGMENTATION WITHIN AND ACROSS APERTURES | 1.12.382 | high |
| 2007 | Julia Berzhanskaya | Laminar cortical dynamics of visual form and motion interactions during coherent object motion perception | 1.12.384 | high |
| 2008 | Stephen Grossberg | Temporal dynamics of decision-making during motion perception in the visual cortex | 1.12.332 | high |
| n.d. | (none in catalog) | 09_Ch07_How_Do_We_See_a_Changing_World | 1.12.264 | medium |
| n.d. | (none in catalog) | 11_Ch09_Target_Tracking_Navigation_Decision_Making | 1.12.285 | low |
| n.d. | (none in catalog) | 10_Ch08_How_We_See_and_Recognize_Object_Motion | 1.12.376 | high |

Secondary for: 1.12.347, 1.12.377, 1.12.570, 1.12.547.

### S06 object-scene

Scope: ART and ARTMAP category learning, invariant object categories, ARTSCAN, attentional shrouds, ARTSCENE, view and position invariance. Primary papers: 57. Papers listing S06 as secondary: 20.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1976 | Stephen Grossberg | Adaptive pattern classification and universal recoding: I. Parallel development and coding of neural feature detectors | 1.12.278 | medium |
| 1991 | Gail A. Carpenter | Fuzzy ART: Fast stable learning and categorization of analog patterns by an adaptive resonance system | 1.12.275 | high |
| 1991 | Gail A. Carpenter | ARTMAP: Supervised Real-Time Learning and Classification of Nonstationary Data by a Self-Organizing Neural Network | 1.12.315 | high |
| 1992 | Gail A. Carpenter | Fuzzy ARTMAP: An adaptive resonance architecture for incremental learning of analog maps | 1.12.254 | high |
| 1995 | Ah‐Hwee Tan | Adaptive resonance associative map | 1.12.268 | high |
| 1995 | Gail A. Carpenter | ART-EMAP: A neural network architecture for object recognition by evidence accumulation | 1.12.362 | high |
| 1997 | Gail A. Carpenter | ARTMAP-DS: Pattern discrimination by discounting similarities | 1.12.249 | high |
| 1997 | Jian Wang | Wavelet-based feature-adaptive adaptive resonance theory neural network for texture identification | 1.12.258 | low |
| 2000 | Gail A. Carpenter | Combining distributed and localist computations in real-time neural networks | 1.12.242 | medium |
| 2000 | Éric Granger | Classification of Incomplete Data Using the Fuzzy ARTMAP Neural Network | 1.12.250 | high |
| 2000 | Gail A. Carpenter | ART Neural Networks for Medical Data Analysis and Fast Distributed Learning | 1.12.259 | medium |
| 2001 | Marcos M. Campos | S-TREE: self-organizing trees for data clustering and online vector quantization | 1.12.299 | medium |
| 2001 | Éric Granger | A What-and-Where Fusion Neural Network for Recognition and Tracking of Multiple Radar Emitters | 1.12.347 | medium |
| 2003 | Gail A. Carpenter | Distributed Prediction and Hierarchical Knowledge Discovery by ARTMAP Neural Networks | 1.12.244 | high |
| 2004 | Martin V. Butz | Bidirectional ARTMAP: An Artificial Mirror Neuron System | 1.12.251 | medium |
| 2005 | Gail A. Carpenter | Self-organizing information fusion and hierarchical knowledge discovery: a new framework using ARTMAP neural networks | 1.12.263 | medium |
| 2005 | Stephen Grossberg | Adaptive Resonance Theory | 1.12.309 | low |
| 2005 | Stephen Grossberg | Adaptive Resonance Theory | 1.12.312 | low |
| 2006 | Stephen Grossberg | Brain Categorization: Learning, Attention, and Consciousness | 1.12.247 | medium |
| 2006 | Maryam Mahyabadi | Facial Detection based on PCA and Adaptive Resonance Theory 2A Neural Network | 1.12.255 | low |
| 2007 | Flávio Henrique Vieira Teles | A Neural Architecture Based on the Adaptive Resonant Theory and Recurrent Neural Networks | 1.12.276 | low |
| 2008 | Gail A. Carpenter | Unifying multiple knowledge domains using the ARTMAP information fusion system | 1.12.257 | medium |
| 2008 | J.M. Izquierdo | dFasArt: Dynamic neural processing in FasArt model | 1.12.261 | high |
| 2008 | Arash Fazl | View-Invariant Object Category Learning, Recognition, and Search: How Spatial and Object Attention are Coordinated Using Surface-Based Attentional Shrouds | 1.12.392 | high |
| 2009 | Stephen Grossberg | ARTSCENE: A neural system for natural scene classification | 1.12.329 | high |
| 2009 | Gail A. Carpenter | Biased ART: A neural architecture that shifts attention toward previously disregarded features following an incorrect prediction | 1.12.374 | high |
| 2009 | Gregory P. Amis | Self-Supervised ARTMAP | 1.12.375 | high |
| 2010 | Marko Tscherepanow | TopoART: A Topology Learning Hierarchical ART Network | 1.12.269 | high |
| 2011 | Mario Martínez‐Zarzuela | Fuzzy ARTMAP Based Neural Networks on the GPU for High-Performance Pattern Recognition | 1.12.265 | low |
| 2011 | Yongqiang Cao | How does the brain rapidly learn and reorganize view-invariant and position-invariant object representations in the inferotemporal cortex? | 1.12.501 | high |
| 2012 | Stephen Grossberg | Adaptive Resonance Theory: How a brain learns to consciously attend, learn, and recognize a changing world | 1.12.373 | medium |
| 2013 | Byron M. Shock | A Neural Network Method for Land Use Change Classification, with Application to the Nile River Delta | 1.12.270 | low |
| 2013 | Maizura Mokhtar | Comparing the online learning capabilities of Gaussian ARTMAP and Fuzzy ARTMAP for building energy management systems | 1.12.291 | medium |
| 2016 | Chithra D. Gracia | ART2 Clustering of Multiple Web Objects for Qualitative Web Prefetching | 1.12.296 | low |
| 2017 | Ales Mishchenko | FIART: Adaptive resonance model of feature integration, proto-objects formation and coherence theory of visual attention | 1.12.274 | medium |
| 2018 | Thomas P. Caudell | LATERAL PRIMING ADAPTIVE RESONANCE THEORY (LAPART)-2: INNOVATION IN ART | 1.12.317 | medium |
| 2019 | A V Gavrilov | Time series prediction using the adaptive resonance theory algorithm ART-2 | 1.12.252 | low |
| 2019 | Lei Meng | Salience-aware adaptive resonance theory for large-scale sparse data clustering | 1.12.295 | low |
| 2019 | Leonardo Enzo Brito da Silva | A Survey of Adaptive Resonance Theory Neural Network Models for Engineering Applications | 1.12.391 | high |
| 2020 | Taehyeong Kim | Message Passing Adaptive Resonance Theory for Online Active Semi-supervised Learning | 1.12.293 | low |
| 2020 | Stephen Grossberg | A Path Toward Explainable AI and Autonomous Adaptive Intelligence: Deep Learning, Adaptive Resonance, and Models of Perception, Emotion, and Action | 1.12.327 | medium |
| 2021 | Barbara Łydżba‐Kopczyńska | Data mining with ART | 1.12.290 | low |
| 2022 | Naoki Masuyama | Adaptive Resonance Theory-based Topological Clustering with a Divisive Hierarchical Structure Capable of Continual Learning | 1.12.279 | medium |
| 2023 | Caixia Zhang | Pretrained back propagation based adaptive resonance theory network for adaptive learning | 1.12.277 | low |
| 2023 | Wansen Wu | Self-Organizing Memory Based on Adaptive Resonance Theory for Vision and Language Navigation | 1.12.294 | low |
| 2023 | Marco Eckhoff | Lifelong Machine Learning With Adaptive Resonance Theory | 1.12.402 | high |
| 2024 | Sasha A. Petrenko | Analyzing Biomedical Datasets with Symbolic Tree Adaptive Resonance Theor | 1.12.336 | low |
| 2025 | Niklas Max Melton | Deep ARTMAP: Generalized Hierarchical Learning with Adaptive Resonance Theory | 1.12.246 | high |
| 2025 | Hewa Majeed Zangana | Advances in Adaptive Resonance Theory for Object Identification and Recognition in Image Processing | 1.12.283 | low |
| 2025 | Hewa Majeed Zangana | Adaptive Resonance Theory-Based Approach for Robust and Efficient Face Recognition | 1.12.288 | low |
| 2025 | Hootan Kamran | Explainable one-class feature extraction by adaptive resonance for anomaly detection in quality assurance | 1.12.300 | low |
| n.d. | (none in catalog) | Self-Organizing Hierarchical Knowledge Discovery by an ARTMAPInformation Fusion System | 1.12.245 | medium |
| n.d. | (none in catalog) | iologically Inspired Approaches to Automated Feature Extraction and Target Recognition | 1.12.253 | low |
| n.d. | (none in catalog) | Face Recognition using Gabor features and Adaptive resonance theory (ART) | 1.12.260 | low |
| n.d. | (none in catalog) | iCVI-ARTMAP: Accelerating and improving clustering using adaptive resonance theory predictive mapping and incremental cluster validity indices | 1.12.318 | low |
| n.d. | (none in catalog) | Grossberg-2020-Explainable-AI | 1.12.325 | medium |
| n.d. | (none in catalog) | 08_Ch06_Conscious_Seeing_Invariant_Recognition | 1.12.333 | medium |

Secondary for: 1.12.359, 1.12.408, 1.12.527, 1.12.286, 1.12.380, 1.12.292, 1.12.365, 1.12.266, 1.12.499, 1.12.351, 1.12.390, 1.12.243, 1.12.372, 1.12.358, 1.12.248, 1.12.313, 1.12.341, 1.12.414, 1.12.321, 1.12.575.

### S07 matching-search

Scope: ART matching rule, top-down attention, vigilance, orienting and mismatch reset, memory search. Primary papers: 9. Papers listing S07 as secondary: 49.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1976 | Stephen Grossberg | Adaptive pattern classification and universal recoding: II. Feedback, expectation, olfaction, illusions | 1.12.286 | medium |
| 1988 | Stephen Grossberg | Grossberg-1980-How-does-brain-build-cognitive-code | 1.12.380 | medium |
| 1996 | Michael Georgiopoulos | Order of Search in Fuzzy ART and Fuzzy ARTMAP: Effect of the Choice Parameter | 1.12.292 | high |
| 1999 | Stephen Grossberg | The Link between Brain Learning, Attention, and Consciousness | 1.12.365 | medium |
| 2005 | Stephen Grossberg | Linking Attention to Learning, Expectation, Competition, and Consciousness | 1.12.266 | high |
| 2012 | Nicholas C. Foley | Foley, Grossberg, Mingolla 2012 - Neural dynamics of object-based multifocal visual spatial attention and priming (dARTSCAN) | 1.12.499 | medium |
| 2021 | Stephen Grossberg | Attention: Multiple types, brain resonances, psychological functions, and conscious states | 1.12.351 | medium |
| n.d. | (none in catalog) | 03_Ch01_Overview | 1.12.378 | medium |
| n.d. | (none in catalog) | 07_Ch05_Learning_to_Attend_Recognize_Predict | 1.12.390 | medium |

Secondary for: 1.12.422, 1.12.481, 1.12.359, 1.12.457, 1.12.275, 1.12.315, 1.12.254, 1.12.249, 1.12.309, 1.12.312, 1.12.247, 1.12.392, 1.12.374, 1.12.375, 1.12.501, 1.12.373, 1.12.274, 1.12.317, 1.12.327, 1.12.260, 1.12.325, 1.12.305, 1.12.297, 1.12.324, 1.12.372, 1.12.366, 1.12.369, 1.12.396, 1.12.379, 1.12.370, 1.12.349, 1.12.381, 1.12.357, 1.12.341, 1.12.439, 1.12.320, 1.12.348, 1.12.301, 1.12.530, 1.12.573, 1.12.444, 1.12.510, 1.12.489, 1.12.570, 1.12.514, 1.12.540, 1.12.545, 1.12.546, 1.12.551.

### S08 working-memory

Scope: item-order-rank working memory, STORE, LIST PARSE, primacy and recency gradients, sequence recall. Primary papers: 11. Papers listing S08 as secondary: 17.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1987 | Stephen Grossberg | The adaptive self-organization of serial order in behavior: Speech, language, and motor control | 1.12.399 | high |
| 1992 | Gary R. Bradski | Working memories for storage and recall of arbitrary temporal sequences | 1.12.256 | high |
| 1994 | Gary R. Bradski | STORE working memory networks for storage and recall of arbitrary temporal sequences | 1.12.271 | high |
| 2003 | Stephen Grossberg | A neural model of how the brain represents and compares multi-digit numbers: spatial and categorical processes | 1.12.346 | low |
| 2008 | Stephen Grossberg | Laminar cortical dynamics of cognitive and motor working memory, sequence learning and performance: Toward a unified theory of how the cerebral cortex works | 1.12.398 | high |
| 2014 | Sohrob Kazerounian | Real-time learning of predictive recognition categories that chunk sequences of items stored in working memory | 1.12.330 | medium |
| n.d. | (none in catalog) | 16_Ch14_How_Prefrontal_Cortex_Works | 1.12.305 | low |
| n.d. | (none in catalog) | 14_Ch12_From_Seeing_Reaching_to_Hearing_Speaking | 1.12.394 | low |
| n.d. | (none in catalog) | GrossbergPearson-TR-08-002 | 1.12.454 | high |
| n.d. | (none in catalog) | GrossbergPearson-TR-06-002 | 1.12.455 | medium |
| n.d. | (none in catalog) | GrossbergMyers-TR-1999 | 1.12.460 | medium |

Secondary for: 1.12.294, 1.12.303, 1.12.335, 1.12.322, 1.12.297, 1.12.468, 1.12.302, 1.12.316, 1.12.403, 1.12.313, 1.12.379, 1.12.404, 1.12.321, 1.12.326, 1.12.350, 1.12.497, 1.12.498.

### S09 chunking-language

Scope: masking fields, list chunks, speech and word perception (ARTPHONE, ARTWORD, cARTWORD, PHONET), auditory streaming, pitch, ARTSTREAM. Primary papers: 19. Papers listing S09 as secondary: 8.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1986 | M. Cohen | Neural dynamics of speech and language coding: developmental programs, perceptual grouping, and competition for short-term memory | 1.12.303 | high |
| 1986 | Stephen Grossberg | Neural Dynamics of Word Recognition and Recall: Attentional Priming, Learning, and Resonance | 1.12.335 | medium |
| 1987 | Michael A. Cohen | Masking fields: A massively parallel neural architecture for learning, recognizing, and predicting multiple groupings of patterned data | 1.12.322 | high |
| 1991 | Stephen Grossberg | Unitization, automaticity, temporal order, and word recognition | 1.12.297 | medium |
| 1993 | Gail A. Carpenter | Neural network and nearest neighbor comparison of speaker normalization methods for vowel recognition | 1.12.243 | medium |
| 1994 | Michael P. A. Page | Modelling the Perception of Musical Sequences with Self-organizing Neural Networks | 1.12.468 | medium |
| 1997 | Stephen Grossberg | Neural dynamics of variable-rate speech categorization | 1.12.311 | high |
| 1999 | Ian Boardman | Neural dynamics of perceptual order and context effects for variable-rate speech syllables | 1.12.585 | high |
| 2000 | Stephen Grossberg | THE RESONANT DYNAMICS OF SPEECH PERCEPTION: INTERWORD INTEGRATION AND DURATION-DEPENDENT BACKWARD EFFECTS | 1.12.389 | high |
| 2003 | Stephen Grossberg | ARTSTREAM: a neural network model of auditory scene analysis and source segregation | 1.12.324 | high |
| 2003 | Stephen Grossberg | RESONANT NEURAL DYNAMICS OF SPEECH PERCEPTION | 1.12.356 | high |
| 2008 | Heather Ames | Speaker normalization using cortical strip maps: A neural model for steady state vowel categorization | 1.12.372 | high |
| 2011 | Stephen Grossberg | Laminar cortical dynamics of conscious speech perception: A neural model of phonemic restoration using subsequent context in noise | 1.12.302 | medium |
| 2016 | Stephen Grossberg | Phoneme restoration and empirical coverage of Interactive Activation and Adaptive Resonance models of human speech processing | 1.12.316 | high |
| 2022 | Stephen Grossberg | Grossberg 2022 Brain Dynamics of Music | 1.12.403 | medium |
| 2025 | Peter Dekker | Learning inflection classes using Adaptive Resonance Theory | 1.12.358 | low |
| n.d. | (none in catalog) | Evaluation of speaker normalization methods for vowel recogntion using fuzzy ARTMAP and K NN | 1.12.248 | medium |
| n.d. | (none in catalog) | How children learn to understand language meanings: a neural model of adult–child multimodal interactions in real-ti | 1.12.313 | low |
| n.d. | (none in catalog) | Cohen Grossberg Wyse 1995 SPINET pitch | 1.12.413 | medium |

Secondary for: 1.12.399, 1.12.271, 1.12.346, 1.12.330, 1.12.394, 1.12.460, 1.12.350, 1.12.497.

### S10 cognitive-emotional

Scope: CogEM, amygdala, orbitofrontal value, gated dipoles, opponent processing, conditioning, reinforcement, basal ganglia gating, TELOS, MOTIVATOR. Primary papers: 8. Papers listing S10 as secondary: 9.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1982 | Stephen Grossberg | Processing of expected and unexpected events during conditioning and attention: A psychophysiological theory | 1.12.366 | medium |
| 1988 | Stephen Grossberg | Neural dynamics of attentionally modulated Pavlovian conditioning: Blocking, inter-stimulus interval, and secondary reinforcement | 1.12.369 | high |
| 2006 | Stephen Grossberg | NEURAL DYNAMICS OF AUTISTIC BEHAVIORS: Cognitive, Emotional, and Timing Substrates | 1.12.396 | medium |
| 2018 | Stephen Grossberg | Desirability, availability, credit assignment, category learning, and attention: cognitive-emotional and working memory dynamics of orbitofrontal, ventrolateral, and dorsolateral prefrontal cortices | 1.12.379 | medium |
| n.d. | (none in catalog) | 15_Ch13_From_Knowing_to_Feeling | 1.12.355 | high |
| n.d. | (none in catalog) | Neural dynamic:s of attentionally modulated Pavlovian c()nditioning: Conditioned reinforcement, inhibition, and oppolnent processing | 1.12.370 | high |
| n.d. | (none in catalog) | Cognitive-emotional interactions: MOTIVATOR ‚Äî A neural model of mammalian motivated behavior | 1.12.395 | high |
| n.d. | (none in catalog) | Brown Bullock Grossberg 1999 Basal ganglia unexpected rewarding cues | 1.12.412 | high |

Secondary for: 1.12.327, 1.12.325, 1.12.305, 1.12.455, 1.12.349, 1.12.381, 1.12.400, 1.12.328, 1.12.388.

### S11 timing

Scope: adaptive and spectral timing, hippocampus, START, trace conditioning. Primary papers: 4. Papers listing S11 as secondary: 12.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1992 | Stephen Grossberg | A neural network model of adaptively timed reinforcement learning and hippocampal dynamics | 1.12.349 | high |
| 2016 | Daniel J. Franklin | A neural model of normal and abnormal learning and memory consolidation: Adaptively timed conditioning, hippocampus, amnesia, neurotrophins, and consciousness | 1.12.381 | high |
| n.d. | (none in catalog) | 17_Ch15_Adaptively_Timed_Learning | 1.12.343 | high |
| n.d. | (none in catalog) | Fiala Grossberg Bullock 1996 Cerebellar adaptive timing mGluR | 1.12.409 | high |

Secondary for: 1.12.346, 1.12.468, 1.12.403, 1.12.413, 1.12.366, 1.12.369, 1.12.396, 1.12.370, 1.12.412, 1.12.310, 1.12.357, 1.12.319.

### S12 navigation

Scope: grid cells, place cells, path integration, entorhinal cortex. Primary papers: 7. Papers listing S12 as secondary: 5.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 2007 | Anatoli Gorchetchnikov A | Space, Time, and Learning in the Hippocampus: How Fine Spatial and Temporal Scales Are Expanded into Population Codes for Behavioral Control | 1.12.310 | medium |
| 2007 | William Gnadt | SOVEREIGN: An Autonomous Neural System for Incrementally Learning Planned Action Sequences to Navigate Towards a Rewarded Goal | 1.12.400 | medium |
| 2008 | William Gnadt | SOVEREIGN: An Autonomous Neural System for Incrementally Learning to Navigate Towards a Rewarded Goal | 1.12.328 | medium |
| 2012 | Praveen K. Pilly | How do spatial learning and memory occur in the brain? Coordinated learning of entorhinal grid cells and hippocampal place cells | 1.12.357 | high |
| 2019 | Stephen Grossberg | The Embodied Brain of SOVEREIGN2: From Space-Variant Conscious Percepts During Visual Search and Navigation to Learning Invariant Object Categories and Cognitive-Emotional Plans for Acquiring Valued Goals | 1.12.341 | medium |
| n.d. | (none in catalog) | A neural model of spatial lookahead planning with reactive obstacle avoidance | 1.12.267 | medium |
| n.d. | (none in catalog) | 18_Ch16_Learning_Maps_to_Navigate_Space | 1.12.368 | high |

Secondary for: 1.12.285, 1.12.377, 1.12.405, 1.12.518, 1.12.548.

### S13 eye-motor

Scope: saccades (FEF, SC, LIP), VITE, DIRECT, arm control, posture, cerebellum, sequential movement. Primary papers: 8. Papers listing S13 as secondary: 17.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1988 | Daniel H. Bullock | Neural dynamics of planned arm movements: Emergent invariants and speed-accuracy properties during trajectory formation | 1.12.363 | high |
| 2000 | Robert Ajemian | Kinematic Coordinates in which Motor Cortical Cells Encode Movement Direction | 1.12.331 | high |
| 2001 | Robert Ajemian | A Model of Movement Coordinates in the Motor Cortex: Posture-dependent Changes in the Gain and Direction of Single Cell Tuning Curves | 1.12.273 | high |
| 2003 | Joshua W. Brown | How Laminar Frontal Cortex and Basal Ganglia Circuits Interact to Control Planned and Reactive Saccades | 1.12.388 | high |
| 2004 | Rainer W. Paine | A Quantitative Evaluation of the AVITEWRITE Model of Handwriting Learning | 1.12.319 | medium |
| 2011 | Matthew R. Silver | A neural model of sequential movement planning and control of eye movements: Item-Order-Rank working memory and saccade selection by the supplementary eye fields | 1.12.404 | high |
| n.d. | (none in catalog) | Pribe Grossberg Cohen 1997 Neural control of interlimb oscillations II gaits | 1.12.410 | high |
| n.d. | (none in catalog) | Grossberg Pribe Cohen 1997 Neural control of interlimb oscillations I bimanual | 1.12.411 | high |

Secondary for: 1.12.527, 1.12.340, 1.12.332, 1.12.285, 1.12.399, 1.12.398, 1.12.330, 1.12.394, 1.12.412, 1.12.409, 1.12.400, 1.12.328, 1.12.267, 1.12.308, 1.12.326, 1.12.573, 1.12.543.

### S14 laminar-thalamocortical

Scope: SMART, laminar cortex generally, thalamocortical oscillations, resonance and consciousness surveys. Primary papers: 10. Papers listing S14 as secondary: 48.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1999 | Stephen Grossberg | How does the cerebral cortex work? Learning, attention, and grouping by the laminar circuits of visual cortex | 1.12.439 | high |
| 2002 | R. D. S. Raizada | Towards a theory of the laminar architecture of cerebral cortex: computational clues from the visual system | 1.12.344 | high |
| 2003 | Stephen Grossberg | Laminar Development of Receptive Fields, Maps and Columns in Visual Cortex: The Coordinating Role of the Subplate | 1.12.441 | medium |
| 2003 | Rajeev D. S. Raizada | Towards a theory of the laminar architecture of cerebral cortex: computational clues from the visual system | 1.12.500 | high |
| 2007 | Stephen Grossberg | Consciousness CLEARS the Mind | 1.12.320 | high |
| 2007 | Stephen Grossberg | Towards a unified theory of neocortex: laminar cortical circuits for vision and cognition | 1.12.414 | high |
| 2008 | Stephen Grossberg | Spikes, synchrony, and attentive learning by laminar thalamocortical circuits | 1.12.348 | high |
| 2021 | Stephen Grossberg | A Canonical Laminar Neocortical Circuit Whose Bottom-Up, Horizontal, and Top-Down Pathways Control Attention, Learning, and Prediction | 1.12.301 | high |
| n.d. | (none in catalog) | 12_Ch10_Laminar_Computing_by_Cerebral_Cortex | 1.12.287 | high |
| n.d. | (none in catalog) | Towards a Theory of the Laminar Architecture of Cerebral Cortex: Computational Clues from the Visual System | 1.12.528 | high |

Secondary for: 1.12.494, 1.12.304, 1.12.422, 1.12.440, 1.12.354, 1.12.481, 1.12.502, 1.12.298, 1.12.476, 1.12.385, 1.12.456, 1.12.457, 1.12.458, 1.12.436, 1.12.477, 1.12.309, 1.12.247, 1.12.373, 1.12.333, 1.12.365, 1.12.266, 1.12.351, 1.12.398, 1.12.302, 1.12.323, 1.12.289, 1.12.308, 1.12.405, 1.12.558, 1.12.471, 1.12.503, 1.12.562, 1.12.520, 1.12.515, 1.12.504, 1.12.509, 1.12.518, 1.12.514, 1.12.513, 1.12.531, 1.12.539, 1.12.540, 1.12.542, 1.12.549, 1.12.550, 1.12.551, 1.12.552, 1.12.553.

### S15 foundations

Scope: shunting dynamics, instar and outstar learning, Cohen-Grossberg and content-addressable memory, stability theorems, general surveys of the theory. Primary papers: 14. Papers listing S15 as secondary: 21.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1983 | Michael A. Cohen | Absolute stability of global pattern formation and parallel memory storage by competitive neural networks | 1.12.272 | high |
| 1988 | Stephen Grossberg | Nonlinear Neural Networks: Principles, Mechanisms, and Architectures | 1.12.367 | high |
| 2000 | Stephen Grossberg | LINKING MIND TO BRAIN: THE MATHEMATICS OF BIOLOGICAL INTELLIGENCE | 1.12.284 | medium |
| 2000 | Stephen Grossberg | The complementary brain: Unifying brain dynamics and modularity | 1.12.323 | low |
| 2005 | Anatoli Gorchetchnikov A | A model of STDP based on spatially and temporally local information: Derivation and combination with gated decay | 1.12.262 | medium |
| 2012 | Stephen Grossberg | Persistence and storage of activity patterns in spiking recurrent cortical networks: modulation of sigmoid signals by after-hyperpolarization currents and acetylcholine | 1.12.530 | low |
| 2023 | Birgitta Dresp | The Grossberg Code: Universal Neural Network Signatures of Perceptual Experience | 1.12.289 | low |
| 2025 | Stephen Grossberg | Neural network models of autonomous adaptive intelligence and artificial general intelligence: how our brains learn large language models and their meanings | 1.12.321 | low |
| n.d. | (none in catalog) | 02_Preface | 1.12.282 | low |
| n.d. | (none in catalog) | 19_Ch17_Universal_Developmental_Code | 1.12.308 | low |
| n.d. | (none in catalog) | Grossberg-1978-A-theory-of-human-memory | 1.12.326 | low |
| n.d. | (none in catalog) | 04_Ch02_How_a_Brain_Makes_a_Mind | 1.12.350 | low |
| n.d. | (none in catalog) | 21_References | 1.12.377 | low |
| n.d. | (none in catalog) | Grossberg 2025 Spiking neural networks review Brain Sciences | 1.12.405 | low |

Secondary for: 1.12.304, 1.12.476, 1.12.458, 1.12.459, 1.12.278, 1.12.275, 1.12.315, 1.12.362, 1.12.242, 1.12.263, 1.12.257, 1.12.375, 1.12.274, 1.12.391, 1.12.279, 1.12.277, 1.12.380, 1.12.378, 1.12.455, 1.12.460, 1.12.348.

### S16 physiology-rivals

Scope: non-Grossberg physiology and anatomy of cortex, and rival or related models (predictive coding, normalization, deep and recurrent networks, contour-integration models, crowding). Primary papers: 80. Papers listing S16 as secondary: 12.

| Year | First author | Title | Tumbler | Confidence |
|---|---|---|---|---|
| 1989 | David Mumford | Optimal approximations by piecewise smooth functions and associated variational problems | 1.12.565 | low |
| 1990 | Pietro Perona | Scale-space and edge detection using anisotropic diffusion | 1.12.563 | low |
| 1992 | James J. Knierim | Neuronal responses to static texture patterns in area V1 of the alert macaque monkey | 1.12.445 | medium |
| 1992 | David J. Heeger | Normalization of cell responses in cat striate cortex | 1.12.556 | high |
| 1993 | Field | Contour Integration by the Human Visual System: Evidence for a Local “Association Field” | 1.12.492 | medium |
| 1993 | Polat | Lateral Interactions Between Spatial Channels: Suppression and Facilitation Revealed by Lateral Masking Experiments | 1.12.496 | medium |
| 1995 | Mitesh K. Kapadia | Improvement in visual sensitivity by changes in local context: Parallel studies in human observers and in V1 of alert monkeys | 1.12.446 | medium |
| 1995 | Adam M. Sillito | Visual cortical mechanisms detecting focal orientation discontinuities | 1.12.449 | medium |
| 1995 | Robert Desimone | Neural mechanisms of selective visual attention | 1.12.573 | high |
| 1996 | Hartley | A Linguistically Constrained Model of Short-Term Memory for Nonwords | 1.12.497 | low |
| 1997 | Shih-Cheng Yen | Salient Contour Extraction by Temporal Binding in a Cortically-Based Network | 1.12.480 | medium |
| 1998 | Uri Polat | Collinear stimuli regulate visual responses depending on cell's contrast threshold | 1.12.443 | medium |
| 1998 | Pieter R. Roelfsema | Object-based attention in the primary visual cortex of the macaque monkey | 1.12.444 | medium |
| 1998 | Zhaoping Li | A Neural Model of Contour Integration in the Primary Visual Cortex | 1.12.470 | medium |
| 1998 | Zhaoping Li | Computational Differences between Asymmetrical and Symmetrical Networks | 1.12.473 | low |
| 1998 | Yen | Extraction of Perceptually Salient Contours by Striate Cortical Networks | 1.12.495 | medium |
| 1998 | Henson | Short-Term Memory for Serial Order: The Start-End Model | 1.12.498 | medium |
| 1998 | Edward M. Callaway | Local circuits in primary visual cortex of the macaque monkey | 1.12.558 | high |
| 1999 | Rajesh P. N. Rao | Predictive coding in the visual cortex: a functional interpretation of some extra-classical receptive-field effects | 1.12.574 | high |
| 1999 | Maximilian Riesenhuber | Hierarchical models of object recognition in cortex | 1.12.575 | high |
| 2000 | Zhaoping Li | Pre-attentive segmentation in the primary visual cortex | 1.12.471 | medium |
| 2003 | (none in catalog) | Hierarchical Bayesian inference in the visual cortex | 1.12.512 | medium |
| 2004 | Ohad Ben-Shahar | Geometrical Computations Explain Projection Patterns of Long-Range Horizontal Connections in Visual Cortex | 1.12.475 | medium |
| 2004 | Rodney J. Douglas and Kevan A.C. Martin | Neuronal circuits of the neocortex | 1.12.503 | high |
| 2005 | Mundhenk | Computational modeling and exploration of contour integration for visual saliency | 1.12.488 | medium |
| 2005 | Li Zhaoping | Border ownership from intracortical interactions in visual area V2 | 1.12.572 | medium |
| 2007 | Stefan Haeusler | A statistical analysis of information-processing properties of lamina-specific cortical microcircuit models | 1.12.562 | high |
| 2007 | Edward Craft | A neural model of figure-ground organization | 1.12.571 | medium |
| 2008 | Hansen | A recurrent model of contour integration in primary visual cortex | 1.12.490 | medium |
| 2009 | (none in catalog) | A Normalization Model of Attentional Modulation of Single Unit Responses | 1.12.510 | medium |
| 2009 | (none in catalog) | Towards a Mathematical Theory of Cortical Micro-circuits | 1.12.520 | medium |
| 2010 | basker.t | Neocortical layer 6, a review | 1.12.515 | medium |
| 2011 | Vadas Gintautas | Model Cortical Association Fields Account for the Time Course and Dependence on Target Complexity of Human Contour Perception | 1.12.479 | medium |
| 2012 | Udo A. Ernst | Optimality of Human Contour Integration | 1.12.478 | medium |
| 2012 | Andre M. Bastos | Canonical microcircuits for predictive coding | 1.12.504 | high |
| 2013 | Piëch | Network model of top-down influences on local gain and contextual interactions in visual cortex | 1.12.489 | medium |
| 2014 | Minggui Chen | Incremental integration of global contours through interplay between visual cortical areas | 1.12.560 | medium |
| 2016 | Stewart Shipp | Neural Elements for Predictive Coding | 1.12.509 | high |
| 2016 | Jeff Hawkins | Why Neurons Have Thousands of Synapses, a Theory of Sequence Memory in Neocortex | 1.12.516 | high |
| 2016 | Pieter R. Roelfsema | Early visual cortex as a multiscale cognitive blackboard | 1.12.570 | medium |
| 2017 | Jeff Hawkins | A Theory of How Columns in the Neocortex Enable Learning the Structure of the World | 1.12.518 | medium |
| 2017 | (none in catalog) | Deep Predictive Coding Networks for Video Prediction and Unsupervised Learning | 1.12.533 | high |
| 2017 | (none in catalog) | Dynamic Routing Between Capsules | 1.12.535 | medium |
| 2017 | Gregory Francis | Neural dynamics of grouping and segmentation explain properties of visual crowding | 1.12.576 | medium |
| 2018 | Courtney J. Spoerer | Recurrent Convolutional Neural Networks: A Better Model of Biological Object Recognition | 1.12.519 | high |
| 2019 | Adrien Doerig | Beyond Bouma's window: How to explain global aspects of crowding? | 1.12.507 | high |
| 2019 | Matthew W. Self | Layer-specificity in the effects of attention and working memory on activity in primary visual cortex | 1.12.514 | high |
| 2019 | (none in catalog) | Recurrence is required to capture the representational dynamics of the human visual system | 1.12.517 | high |
| 2019 | (none in catalog) | Brain-Like Object Recognition with High-Performing Shallow Recurrent ANNs | 1.12.521 | high |
| 2019 | (none in catalog) | Evidence that recurrent circuits are critical to the ventral stream’s execution of core object recognition behavior | 1.12.523 | high |
| 2019 | (none in catalog) | Learning long-range spatial dependencies with horizontal gated-recurrent units | 1.12.532 | high |
| 2019 | Alban Bornet | Running Large-Scale Simulations on the Neurorobotics Platform to Understand Vision – The Case of Visual Crowding | 1.12.536 | low |
| 2020 | Andre Bastos | Layer and rhythm specificity for predictive routing | 1.12.513 | high |
| 2020 | (none in catalog) | Recurrent neural circuits for contour detection | 1.12.522 | high |
| 2020 | (none in catalog) | Disentangling neural mechanisms for perceptual grouping | 1.12.525 | medium |
| 2020 | Adrien Doerig | Capsule networks as recurrent models of grouping and segmentation | 1.12.529 | high |
| 2020 | R.S. van Bergen  N. Kriegeskorte | Going in circles is the way forward: the role of recurrence in visual inference | 1.12.534 | high |
| 2021 | Alban Bornet | Shrinking Bouma’s window: How to model crowding in dense displays | 1.12.508 | high |
| 2021 | Victor Boutin | Sparse deep predictive coding captures contour integration capabilities of the early visual system | 1.12.526 | medium |
| 2021 | Tobias C. Potjans | The Cell-Type Specific Cortical Microcircuit: Relating Structure and Activity in a Full-Scale Spiking Network Model | 1.12.531 | high |
| 2026 | (none in catalog) | Texture Segregation Causes Early Figure Enhancement and Later Ground Suppression in Areas V1 and V4 of Visual Cortex | 1.12.511 | medium |
| n.d. | (none in catalog) | Whatever next? Predictive brains,situated agents, and the future ofcognitive science | 1.12.393 | high |
| n.d. | (none in catalog) | Normalization as a canonical neural computation - PMC | 1.12.506 | high |
| n.d. | (none in catalog) | Orientation Selectivity and the Arrangement of Horizontal Connections in Tree Shrew Striate Cortex - PMC | 1.12.538 | high |
| n.d. | (none in catalog) | Translaminar Inhibitory Cells Recruited by Layer 6 Cortico-Thalamic Neurons Suppress Visual Cortex - PMC | 1.12.539 | medium |
| n.d. | (none in catalog) | Top-down influences on visual processing - PMC | 1.12.540 | high |
| n.d. | (none in catalog) | Circuits and Mechanisms for Surround Modulation in Visual Cortex - PMC | 1.12.541 | high |
| n.d. | (none in catalog) | The neocortical circuit: themes and variations - PMC | 1.12.542 | high |
| n.d. | (none in catalog) | A Microcircuit Model of the Frontal Eye Fields - PMC | 1.12.543 | medium |
| n.d. | (none in catalog) | A Century of Gestalt Psychology in Visual Perception I. Perceptual Grouping and Figure-Ground Organization - PMC | 1.12.544 | medium |
| n.d. | (none in catalog) | The Normalization Model of Attention - PMC | 1.12.545 | high |
| n.d. | (none in catalog) | Competitive Mechanisms Subserve Attention in Macaque Areas V2 and V4 - PMC | 1.12.546 | high |
| n.d. | (none in catalog) | A theory of cortical responses - PMC | 1.12.547 | high |
| n.d. | (none in catalog) | Predictive Processing: A Canonical Cortical Computation - PMC | 1.12.548 | high |
| n.d. | (none in catalog) | Different glutamate receptors convey feedforward and recurrent processing in macaque V1 - PMC | 1.12.549 | high |
| n.d. | (none in catalog) | Alpha and gamma oscillations characterize feedback and feedforward processing in monkey visual cortex - PMC | 1.12.550 | high |
| n.d. | (none in catalog) | Laminar organization of attentional modulation in macaque visual area V4 - PMC | 1.12.551 | high |
| n.d. | (none in catalog) | Gain control by layer six in cortical circuits of vision - PMC | 1.12.552 | high |
| n.d. | (none in catalog) | Laminar differences in gamma and alpha coherence in the ventral stream - PMC | 1.12.553 | high |
| n.d. | (none in catalog) | Dynamics of subjective contour formation in the early visual cortex - PMC | 1.12.555 | low |

Secondary for: 1.12.474, 1.12.494, 1.12.568, 1.12.569, 1.12.298, 1.12.456, 1.12.566, 1.12.567, 1.12.537, 1.12.554, 1.12.251, 1.12.530.

## Flagged documents

Aliased and not mapped: 1.12.448 (alias_of is itself; the title repeats 1.12.441), 1.12.461 (alias of 1.12.500), 1.12.557 (catalog title is a journal name; alias of 1.12.444).

Not about the brain: 1.12.270 (land-use change classification with ART), 1.12.290 (data mining with ART), 1.12.296 (ART2 clustering of web objects), 1.12.336 (symbolic tree ART on biomedical datasets), 1.12.535 (dynamic routing between capsules, a deep-learning paper), 1.12.536 (neurorobotics simulation platform), 1.12.563 (anisotropic diffusion, computer vision), 1.12.565 (Mumford and Shah piecewise smooth approximation, computer vision). Each is kept in the map at its nearest subsystem and at low confidence.

Engineering applications of ART or ARTMAP with no brain claim in the title or retrieved text: 1.12.484, 1.12.242, 1.12.259, 1.12.255, 1.12.265, 1.12.291, 1.12.252, 1.12.295, 1.12.391, 1.12.293, 1.12.294, 1.12.402, 1.12.246, 1.12.288, 1.12.300, 1.12.260, 1.12.318, 1.12.243. They stay in S06 (or S09 for speech) because they are ART category-learning papers, and the note column marks them.

Probable duplicates and variants: 1.12.325 and 1.12.327 (the same explainable-AI paper in two versions); 1.12.369 and 1.12.370 (the same Pavlovian conditioning paper, one with a garbled title); 1.12.309 and 1.12.312 (both titled Adaptive Resonance Theory, 2005); 1.12.304 and 1.12.502 (horizontal and interlaminar connections, 2000 and 2001); 1.12.344, 1.12.500 and 1.12.528 (Raizada and Grossberg, laminar architecture; 1.12.500 is the alias target of 1.12.461); 1.12.441 and 1.12.448 (same title; 1.12.448 is self-aliased); 1.12.442, 1.12.447 and 1.12.588 (same perceptual grouping title); 1.12.328 and 1.12.400 (SOVEREIGN, two catalog entries).

Book-chapter files: the entries 1.12.264, 1.12.282, 1.12.285, 1.12.287, 1.12.305, 1.12.308, 1.12.333, 1.12.343, 1.12.345, 1.12.350, 1.12.352, 1.12.355, 1.12.368, 1.12.376, 1.12.378, 1.12.385, 1.12.390, 1.12.394 are chapters or prefaces of Grossberg's Conscious Mind, Resonant Brain, judged from the chapter titles and the retrieved text. The entry 1.12.377 is that book's reference section; its subject could not be identified and it is low.

Titles damaged in the catalog: 1.12.245 and 1.12.248 (missing spaces or misspelling), 1.12.253 (first word truncated), 1.12.370 (inserted punctuation), 1.12.448 (year and tumbler text in the title), 1.12.557 (a journal name).

Year missing: 68 documents have no year in the catalog and are marked n.d. in the tables. The TSV uses the same n.d. marker.

## Subsystems that look thin

S01 front-end has one primary paper, 1.12.472 (Gove, Grossberg and Mingolla on corticogeniculate feedback and brightness). The collection holds no retina or LGN modelling paper as such. Front-end material sits in the boundary and surface papers and the book chapters, and the normalization literature is S16 under the rule above. The probable gap is a set of front-end modelling papers that is not in the collection.

S11 timing has four primary papers (1.12.343, 1.12.349, 1.12.381, 1.12.409). Timing appears as a secondary subsystem on twelve more papers, mostly conditioning and autism papers. The probable gap is the spectral timing and START papers, which are not in the collection.

S05 motion, S10 cognitive-emotional, S12 navigation and S13 eye-motor each have seven or eight primaries, just above the threshold of five.

## Counts per subsystem

| ID | Subsystem | Primary | Secondary |
|---|---|---|---|
| S01 | front-end | 1 | 21 |
| S02 | boundary | 28 | 69 |
| S03 | surface | 15 | 19 |
| S04 | depth | 20 | 22 |
| S05 | motion | 7 | 4 |
| S06 | object-scene | 57 | 20 |
| S07 | matching-search | 9 | 49 |
| S08 | working-memory | 11 | 17 |
| S09 | chunking-language | 19 | 8 |
| S10 | cognitive-emotional | 8 | 9 |
| S11 | timing | 4 | 12 |
| S12 | navigation | 7 | 5 |
| S13 | eye-motor | 8 | 17 |
| S14 | laminar-thalamocortical | 10 | 48 |
| S15 | foundations | 14 | 21 |
| S16 | physiology-rivals | 80 | 12 |

Documents: 298. Confidence: high 136, medium 112, low 50.

