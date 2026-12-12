# Laminar cortical circuits from the Grossberg school: catalog

Surveyed 2026-12-12 for lamina. Sources were the T3 collections knowledge__art-papers (about 25,000 indexed chunks) and knowledge__dt-papers, searched at document level with titled queries. I did not enumerate either collection. Web sources were used for three checks only, and each is marked [web]. No PDF was read directly.

T3 status has three values. "Indexed, equations seen" means the equations or an equation appendix appeared in indexed text. "Indexed, text" means the paper's text is indexed but equations were not checked here. "Missing" means the paper appears in T3 only as a citation inside another paper. Figures in the indexed text are often images that are not indexed, so a figure cannot be checked from T3 alone.

## Summary table

| Circuit | Papers (year) | T3 status | Equations | Laminar structure | lamina |
| --- | --- | --- | --- | --- | --- |
| LAMINART | Grossberg and Williamson 2000 TR (journal 2001); Grossberg and Raizada 2000; Raizada and Grossberg 2001 TR (journal 2003); Raizada and Grossberg 2001 | Indexed, text | Layer equations in text; appendix not checked | Layers 6, 4, 2/3 in V1 and V2; 6-to-4 loop; interareal feedback | Built (`laminart`) |
| 3D LAMINART | Grossberg and Howe 2003; Cao and Grossberg 2005; Grossberg and Swaminathan 2004; Grossberg and Yazdanbakhsh 2005; Grossberg, Kuhlmann and Mingolla 2007 (shape-from-texture) | Indexed, equations seen for 2004 and 2007 | Numbered equations in 2004 and an appendix in 2007 | Binocular and monocular boundaries in layers 2/3; surface feedback to layer 4 and 2/3 | Not built |
| SMART | Grossberg and Versace 2008 | Indexed, text | Not checked | Thalamocortical layers 6, 4, 2/3 with thalamic relay; spiking | Not built |
| cARTWORD | Grossberg and Kazerounian 2011 | Indexed, text | Equations transcribed in lamina `docs/cartword` | Two areas, item and list chunk; layer 6 top-down gate | Built (`cartword`) |
| LIST PARSE | Grossberg and Pearson 2008 (Psych Review) | Indexed, equations seen | Appendix A.1 cell membrane equations | Layers 6 and 4 working memory; layers 2/3 masking field | Built (`listparse`) |
| KG14 field | Kazerounian and Grossberg 2014 | Indexed, text | Not checked | Item working memory with list chunk masking field | Built (`kg14`, `match`) |
| lisTELOS | Silver et al. 2011; Grossberg 2018 review | Indexed, text | Not checked | Item-order-rank working memory in prefrontal and supplementary eye field, with basal ganglia gate | Not built |
| TELOS | Brown, Bullock and Grossberg 2004 (Neural Networks 17) | Indexed, text; authors' source code in a local mirror | Not checked in T3; in the authors' C++ | Laminar frontal cortex with basal ganglia | Not built |
| STORE and item-order-rank | Bradski, Carpenter and Grossberg 1994; Bradski et al. 2003 | Indexed, text | Equations in text; not checked | Recurrent shunting network | Not built as a standalone |
| ARTSCAN family | Fazl, Grossberg and Mingolla 2009; Grossberg 2021 (review) | Indexed, text | Not checked | Mostly area-level, not layer-level | Not built |
| dARTSCAN | Foley, Grossberg and Mingolla 2012 | Indexed 2026-12-12 (catalog 1.12.499) | n/a | n/a | Not built |
| pARTSCAN | Cao, Grossberg and Markowitz 2011 | Missing | n/a | n/a | Not built |
| 3D FORMOTION | Berzhanskaya, Grossberg and Mingolla 2007; Grossberg, Mingolla and Viswanathan 2001; Grossberg and Pilly 2008 | Indexed, text | Not checked | Form and motion streams through V1, V2, MT | Not built |
| Laminar grouping and FACADE | Ross, Grossberg and Mingolla 2000; Kelly and Grossberg 2000; Grossberg and Pessoa 1998; Grossberg and Mingolla 1985; Grossberg 1994 | Indexed, equations seen for 1985, 2000 | Numbered equations (1985 appendix, 2000 text) | Boundary and feature systems; layers 2/3 grouping | Partly: boundary and surface front end in `fillingin` and `lightness` |
| Lightness and filling-in front end | Grossberg and Hong 2006; Hong and Grossberg 2004; Fang and Grossberg 2009 | Indexed (2009 as catalog 1.12.437) | Appendix A equations in 2004 | Retina to lightness; not laminar | Built (`lightness`, `fillingin`) |
| Canonical laminar circuit | Grossberg 2021 | Indexed, text | Not a source of equations | Full 6, 4, 2/3, 5 loop with top-down and horizontal paths | Not built |
| Canonical microcircuit (predictive coding) | Bastos et al. 2012 (Neuron) | Missing | n/a | n/a | n/a |
| Spiking laminar grouping | Leveille, Versace and Grossberg 2010; Cao and Grossberg 2012 | Indexed, text | Not checked | Spiking layers 6, 4, 2/3 | Not built |
| Auditory streaming and speech | Grossberg, Govindarajan, Wyse and Cohen 2003 (ARTSTREAM); Grossberg, Boardman and Cohen 1997; Grossberg 2003; Ames and Grossberg 2008; Grossberg 2022 (music) | Indexed, text | Not checked | Not a laminar model, except the list-chunk material that uses LIST PARSE | Not built |

## Circuits

LAMINART is the base of the family. Raizada and Grossberg's 2001 laminar model of V1 and V2 binds contours through layer 2/3 horizontal connections, with layer 6 to layer 4 feedback that is modulatory and not driving. lamina builds it in `laminart` at the paper's two orientations, where it meets its capability bar; RDR-095 through RDR-100 record that work, and RDR-101 (twelve orientations) is deferred. The 2000 Grossberg and Raizada paper on contrast-sensitive grouping and object-based attention is indexed and covers the attentional gain that LAMINART predicts, and the 2001 Grossberg and Williamson paper on the developmental formation of these circuits is indexed as a 2000 technical report. The journal versions are not separately indexed. The layer 6 to 4 on-center off-surround and the 2/3 to 6 to 4 to 2/3 loop are the reusable parts.

3D LAMINART adds binocular stereo and the monocular and binocular interface to LAMINART. Grossberg and Howe 2003 and Cao and Grossberg 2005 explain depth-ordered surfaces, closure and da Vinci stereopsis. Grossberg and Swaminathan 2004 extends the same layers to slanted and curved surfaces, with numbered equations in the indexed text, including the diffusion of surface signals across depths. Grossberg, Kuhlmann and Mingolla 2007 applies the boundary and filling-in stages to shape-from-texture, with an appendix of equations. The kit already has the layer 2/3 boundary and the surface filling-in, so the new parts are the binocular and depth-indexed stages.

SMART (Grossberg and Versace 2008) links the laminar cortex to thalamus. Spiking thalamocortical layers synchronize with gamma oscillations, and the resonance binds distributed features into one state. The indexed text covers attentive learning, the thalamic relay, and the reset, but this survey did not check whether its equations are printed. SMART's resonance is between bottom-up features and top-down learned category expectations in visual cortex and thalamus, with spiking cells and acetylcholine-modulated vigilance. It is not a list-chunk or working-memory circuit, and its spiking form does not fit lamina's rate kit without a new cell model.

cARTWORD (Grossberg and Kazerounian 2011) is built in lamina. Its two areas, item and list chunk, use the same layer roles, and the list chunk area is a masking field. The indexed text includes a companion article, "Phonemic restoration: A subsequence cued resonance model", whose author is not recorded in T3. It adds the subsequence cue that lamina's list recall work tests.

LIST PARSE (Grossberg and Pearson 2008) is the most complete printed circuit in the set. The indexed text, in both the journal article and the 2006 technical report, contains an appendix of cell membrane equations (A.1) and layer 6 shunting equations with numbered terms. Layers 6 and 4 hold the item and order working memory, and layers 2/3 hold the list chunks. lamina builds it in `listparse`, and RDR-094 and RDR-102 record the work.

KG14 (Kazerounian and Grossberg 2014) is the chunk field lamina uses for list learning. It learns the outstar rows and the commitment gate described in the indexed text. lamina builds it in `kg14` and `match`.

lisTELOS (Silver et al. 2011) models sequential eye movements. Item-order-rank working memory in the prefrontal cortex and supplementary eye field stores the sequence of saccade targets, and a basal ganglia gate releases the chosen saccade. The indexed text of Silver et al. 2011 and the 2018 Grossberg review describe the layers in prose and figures. The equations were not checked here. lisTELOS is the most direct laminar model of recall from item-order-rank memory with a gate, and it would reuse the list-parse front end and the working memory layers that lamina has.

TELOS (Brown, Bullock and Grossberg 2004) describes laminar frontal cortex and basal ganglia interacting to control planned and reactive saccades. It is the basal ganglia gate that lisTELOS uses. The indexed text is complete, but the equations were not checked. The authors' own simulation code exists: the C++ source (GPL-3, copyright Joshua W. Brown) is in the local mirror ~/git/grossberg-lab-code/telos, retrieved from the Wayback Machine because the lab links are dead, with the archive in DEVONthink. It is pre-standard C++ with an XForms interface and does not build as is. It can be read for the equations, parameters and protocol the paper leaves out; it is not copied into lamina.

STORE (Bradski, Carpenter and Grossberg 1994) is the item-order-rank network that LIST PARSE and lisTELOS extend. The indexed text covers arbitrary temporal sequences, repeated items, and the rank code. It is not laminar, but it is the source of the masking and recall equations that the laminar versions build on.

ARTSCAN, dARTSCAN and pARTSCAN model how the brain learns view-invariant object categories with saccades and attention. Fazl, Grossberg and Mingolla 2009 (indexed with the 2008 metadata year) gives ARTSCAN. Grossberg 2021 reviews the distributed version, dARTSCAN, in prose. Foley, Grossberg and Mingolla 2012 (dARTSCAN, Cognitive Psychology) was indexed on 2026-12-12 from the author's site (catalog 1.12.499). Cao, Grossberg and Markowitz 2011 (pARTSCAN, Neural Networks) is still missing: it is paywalled and not on the author's site. ARTSCAN is mostly area-level. Its laminar status is unclear from T3, and it is relevant to seeing only through the surface shroud.

3D FORMOTION (Berzhanskaya, Grossberg and Mingolla 2007) gives a laminar account of form and motion interaction, with motion through V1, V2 and MT. Grossberg, Mingolla and Viswanathan 2001 and Grossberg and Pilly 2008 are the motion integration and decision papers that FORMOTION builds on. The equations were not checked.

Laminar grouping and FACADE is the boundary and surface theory. Ross, Grossberg and Mingolla 2000 gives a laminar version of perceptual grouping in the interacting layers, with equations in the indexed text. Kelly and Grossberg 2000 and Grossberg and Mingolla 1985 give the boundary contour system and feature contour system with equations, and Grossberg 1994 and Grossberg and Pessoa 1998 give the texture and figure-ground extensions. FACADE in its non-laminar form is the source of the 3D LAMINART surface stages. lamina's `fillingin` and `lightness` modules cover the front end, but not the laminar grouping in Ross et al.

The lightness and filling-in front end is built in lamina. Hong and Grossberg 2004 (Neural Networks) and Grossberg and Hong 2006 (Spatial Vision) are indexed, and the 2004 appendix has the equations lamina uses. Fang and Grossberg 2009 ("From stereogram to surface: how the brain sees the world in depth", Spatial Vision), the boundary-gated filling-in that lamina's `fillingin` implements, is indexed as catalog 1.12.437; this survey's queries missed it. The same mirror (~/git/grossberg-lab-code/hong-grossberg-2004-lightness) holds the authors' Windows source for Hong and Grossberg 2004, with no licence stated: it can be read for method, to check the lightness results lamina misses (top patch, area end, black frame), and is not reused.

The canonical laminar circuit (Grossberg 2021, Frontiers in Systems Neuroscience) gives a single circuit of layers 6, 4, 2/3 and 5 with bottom-up, horizontal and top-down paths. It is a synthesis, not a model with new equations. It states the claim that the same circuit covers predictive coding. Bastos et al. 2012 (Neuron), which the 2021 paper cites, is missing from T3 and was confirmed on the web [web]. Douglas and Martin 2004 was not checked in either T3 or the web. The predictive-coding literature in T3 is non-Grossberg, notably Clark's "Whatever next?" and a Friston-based text, and it is not laminar in the Grossberg sense.

The spiking laminar grouping papers are Leveille, Versace and Grossberg 2010 ("Running as fast as it can"), which is a spiking LAMINART for object grouping, and Cao and Grossberg 2012, which is a spiking 3D LAMINART. Both are indexed text. Grossberg 2025 is a spiking neural network review with the same circuits. These are the bridge from the rate models lamina builds to spiking ones.

Auditory streaming and speech are the other domain. ARTSTREAM (Grossberg et al. 2003) is an ART model of auditory streams and is not laminar. Grossberg, Boardman and Cohen 1997 (variable-rate speech categorization) and Grossberg 2003 (resonant speech) share the list-chunk and masking mechanisms with cARTWORD. Ames and Grossberg 2008 uses cortical strip maps for speaker normalization. Grossberg 2022 (Brain Dynamics of Music) applies LIST PARSE to music, and its venue is not recorded in T3. None of these uses laminar layers in the way lamina builds them.

Two adjacent papers are indexed. Grossberg 2018 ("Desirability, availability, credit assignment") gives the orbitofrontal and prefrontal working memory that lisTELOS draws on. Grossberg 2019 (SOVEREIGN2) uses masking fields in an embodied agent, and it is not laminar.

## Equation status, in short

Printed in indexed text, as seen: LIST PARSE (appendix), 3D LAMINART 2004 (numbered equations), 3D LAMINART shape-from-texture 2007 (appendix), FACADE 1985 and 2000 (numbered equations), Grossberg and Seitz 2003 (developmental equations with parameter values), Hong and Grossberg 2004 (appendix). Partly: LAMINART (layer equations in the 2000 and 2001 texts, appendix not checked), Cohen and Grossberg masking fields (equations present, text extraction garbled). Not checked: SMART, KG14, lisTELOS, TELOS, STORE, FORMOTION, ARTSTREAM, the canonical circuit (which gives no equations), and the spiking papers.

## Gaps in the corpus

Filled on 2026-12-12: dARTSCAN (1.12.499) and the journal version of Raizada and Grossberg 2003 (1.12.500, the same text as the 2001 report 1.12.461). Fang and Grossberg 2009 was already present (1.12.437). Still missing, with no legal free copy found: Cao, Grossberg and Markowitz 2011 (pARTSCAN, doi 10.1016/j.neunet.2011.04.004), Douglas and Martin 2004 (doi 10.1146/annurev.neuro.27.070203.144152) and the journal version of Grossberg and Williamson 2001 (doi 10.1093/cercor/11.1.37). Bastos et al. 2012 has a free NIH manuscript (PMC3777738) behind a browser download gate, not yet added. No other model source code was found on the archived lab pages.

Indexed as a technical report only: Grossberg and Williamson 2001 (indexed as a 2000 report); check the journal version before a citation is made.

Metadata: Silver et al. 2011's author list is complete, and Grossberg 2022 (music) now records its venue, Frontiers in Systems Neuroscience 16:766239. Catalog 1.12.316 is titled "Phonemic restoration: A subsequence cued resonance model" but its file is Grossberg and Kazerounian 2016 (JASA, doi 10.1121/1.4946760); the title and file disagree.

Figures: many indexed papers have figures that are images and are not indexed as text, so figure values (for example the Figure 17 LAMINART diagram) cannot be checked from T3.

Noise: dt-papers holds non-Grossberg reservoir-computing and language-model papers that surface in these queries. The searches here excluded them by reading only the Grossberg titles.

## Shortlist

1. lisTELOS (Silver et al. 2011). It adds the basal ganglia gate to item-order-rank recall, which is what sequence recall from a stored list needs in order to choose the next item. It would reuse the list-parse front end and working memory layers, and add the saccade gate from TELOS.
2. 3D LAMINART (Grossberg and Howe 2003, Cao and Grossberg 2005, Grossberg and Swaminathan 2004). It is the seeing circuit with the most printed equations and the clearest reuse of `laminart` and `fillingin`, and it adds depth-indexed boundaries and surfaces.
3. Canonical laminar circuit (Grossberg 2021). It is the spec that shows which layer and path each of the other circuits uses, so it should be checked against the lamina layer roles before a new circuit is built.
4. TELOS (Brown, Bullock and Grossberg 2004). It gives the laminar frontal basal ganglia gate that lisTELOS depends on, and it is needed if the gate is built.

The resonance between list chunks and laminar working memory that lamina is after is not a separate circuit in this list. It is the laminar loop already in cARTWORD and in LIST PARSE's eq 3 read-back, moved onto the KG14 masking field (bead lamina-uii). SMART was considered and left off: its resonance is visual category matching in spiking cells.
