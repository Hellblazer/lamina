# Sources: bibliography, corpus gaps and catalog defects

This file holds the bibliography for the laminar circuits synthesis, the corpus gaps still open, and the catalog defects. It replaces the 2026-12-12 survey (moved here with `git mv` from `docs/research/laminar-circuits-catalog.md`). The survey's summary table is now in the circuit files under `circuits/`, and the corrections made since the survey are listed at the end of this file.

Columns: tumbler is the catalog entry (1.12.xxx). DEVONthink UUID is given where the record holds one; a blank cell means the UUID is not recorded in the files, not that none exists. T3 status: "indexed, equations printed" means the equations were read in T3 text; "indexed, text" means the text is indexed and the equations were not checked. Code status and paywall status are as the records give them.

## Bibliography

| Paper | Venue and identifier | Tumbler | DEVONthink UUID | T3 status | Code | Paywall and access | Circuit file |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Raizada and Grossberg 2001 | Visual Cognition 8:431-466; doi 10.1080/13506280143000070 | 1.12.354 | | Indexed, equations printed (eqs 1 to 23 per RDR-095) | none | Not recorded | `circuits/laminart.md` |
| Raizada and Grossberg 2003 | Cerebral Cortex 13:100-113; doi 10.1093/cercor/13.1.100 | 1.12.500 | B7635C20-6146-42DA-8BD0-7237505DFDAC | Indexed 2026-12-12; the 2001 technical report it duplicates is merged in (see defects) | none | Free (open.bu.edu, through Unpaywall) | `circuits/laminart.md` |
| Raizada and Grossberg 2002 version | catalog entry 1.12.344, text differs (94 chunks) | 1.12.344 | | Indexed | none | Not recorded | `circuits/laminart.md` |
| Grossberg and Raizada 2000 | Vision Research 40:1413-1432; doi 10.1016/s0042-6989(99)00229-1 | 1.12.422 | | Indexed, text | none | Not recorded | `circuits/laminart.md` |
| Grossberg and Williamson 2001 (a second catalog entry for the same paper is 1.12.304, a defect, below) | Cerebral Cortex 11:37-58; doi 10.1093/cercor/11.1.37 | 1.12.502 | | Indexed 2026-12-12 (journal version; a 2000 technical report is separately indexed) | none | Paywalled; a copy is in T3 with its source not recorded | `circuits/laminart.md` |
| Raizada and Grossberg 2001 technical report | catalog 1.12.461, merged into 1.12.500 | 1.12.461 | | Merged | none | | |
| Grossberg and Howe 2003; Cao and Grossberg 2005; Grossberg and Swaminathan 2004; Grossberg and Yazdanbakhsh 2005; Grossberg, Kuhlmann and Mingolla 2007 | 3D LAMINART family | not recorded in the circuit file | | Indexed; equations printed for Swaminathan 2004, Yazdanbakhsh 2005, Cao and Grossberg 2005 appendix, Grossberg-Kuhlmann-Mingolla 2007 appendix; Howe 2003 not checked | none | Not recorded | `circuits/3d-laminart.md` |
| Grossberg and Kazerounian 2011 (cARTWORD) | JASA 130(1):440-460; doi 10.1121/1.3589258 | 1.12.302 | | Indexed, equations printed (eqs 2 to 20 tagged) | `docs/cartword` (lamina record; no authors' code) | Not recorded | `circuits/cartword.md` |
| Grossberg and Kazerounian 2016 | JASA; doi 10.1121/1.4946760; a reply to Magnuson (2015) | 1.12.316 (relabelled) | B951E0BC... (partial; full UUID not recorded) | Indexed | none | Not recorded | `circuits/cartword.md` (companion) |
| Grossberg and Pearson 2008 (LIST PARSE) | Psychological Review; doi 10.1037/a0012618 | 1.12.398 | | Indexed, equations printed (appendix A.1 to A.5 and motor eqs 9 to 21) | none | Not recorded | `circuits/list-parse.md` |
| Grossberg and Pearson 2006 technical report TR-06-002 | Indexed under its T3 title, not a catalog title match | not found by title | | Indexed 2026-12-09 | none | | `circuits/list-parse.md` |
| Kazerounian and Grossberg 2014 (KG14) | Frontiers in Psychology; doi 10.3389/fpsyg.2014.01053 | 1.12.330 | | Indexed, equations printed (eqs 1 to 13); E, F, L and H have no printed values; alpha = .001 is printed in the Sec 7.2 text (chunk 96ff7e23) | `docs/masking-field`, `docs/list-store-recall` (lamina records) | Not recorded | `circuits/kg14.md` |
| Silver et al. 2011 (lisTELOS) | Neural Networks (model paper) | 1.12.404 | | Indexed, equations printed (eqs 1 to 48) | none | Not recorded | `circuits/listelos.md` |
| Grossberg 2018 (lisTELOS model paper, Brain and Neuroscience Advances) | Brain and Neuroscience Advances | not recorded in the circuit file | | Indexed, equations not separately checked | none | Not recorded | `circuits/listelos.md` |
| Brown, Bullock and Grossberg 2004 (TELOS) | Neural Networks 17:471-510 | 1.12.388 | | Indexed, equations printed (eqs 1 to 56); eqs 4, 15, 38 garbled | `telos/` C++ in the local mirror, GPL-3, copyright Joshua W. Brown; not built in this pass | Not recorded | `circuits/telos.md` |
| Grossberg and Versace 2008 (SMART) | Brain Research; doi 10.1016/j.brainres.2008.04.024 | 1.12.348 | | Indexed, equations printed at cell level (eqs 1 to 33) | none | Not recorded | `circuits/smart.md` |
| Bradski, Carpenter and Grossberg 1994 (STORE 1) | Neural Networks | 1.12.271 | | Indexed, equations printed (eqs 1 to 39; eq 21 tag and STORE 3 f definition garbled) | none | Not recorded | `circuits/store.md` |
| Bradski et al. 2003 (STORE, IJCNN) | IJCNN | not found in T3 | | Not in T3 by chunk search or catalog title | none | | `circuits/store.md` |
| Fazl, Grossberg and Mingolla 2009 (ARTSCAN) | 2008 in T3 and the catalog | 1.12.392 | | Indexed, equations printed (eqs 1 to 48; eq 40 missing in extraction) | none | Not recorded | `circuits/artscan-family.md` |
| Foley, Grossberg and Mingolla 2012 (dARTSCAN) | Cognitive Psychology 65:77-117; doi 10.1016/j.cogpsych.2012.02.001 | 1.12.499 | A26E9848-0343-42EE-B3A1-3F34DC01443E | Indexed 2026-12-12, 41 of 41 pages; equations printed (eqs 1 to 42) | none | Free (author site) | `circuits/artscan-family.md` |
| Cao, Grossberg and Markowitz 2011 (pARTSCAN) | Neural Networks 24(10):1050-1061; doi 10.1016/j.neunet.2011.04.004 | 1.12.501 | | Indexed 2026-12-12; equations printed (eqs 1 to 24 and A.1) | none | Paywalled; a copy is in T3 with its source not recorded | `circuits/artscan-family.md` |
| Grossberg 2021 (canonical laminar circuit) | Frontiers in Systems Neuroscience; doi 10.3389/fnsys.2021.650263 | 1.12.301 | | Indexed 2026-10-26, text only; no equations | none | Not recorded | `circuits/canonical-laminar-circuit.md` |
| Grossberg 2021 (attention review) | "Attention: Multiple types, brain resonances, psychological functions, and conscious states" | 1.12.351 | | Indexed, text | none | Not recorded | `circuits/artscan-family.md`, `resonance.md` |
| Berzhanskaya, Grossberg and Mingolla 2007 (3D FORMOTION) | Vision Research | 1.12.384 | | Indexed, equations printed (appendix A1 to A43; A16 missing) | none | Not recorded | `circuits/3d-formotion.md` |
| Grossberg, Mingolla and Viswanathan 2001 (FORMOTION) | Vision Research | 1.12.382 | | Indexed, equations printed (A1 to A20; A10 missing) | none | Not recorded | `circuits/3d-formotion.md` |
| Grossberg and Pilly 2008 | Vision Research | 1.12.332 | | Indexed, equations printed (eqs 1 to 35; 29 missing) | none | Not recorded | `circuits/3d-formotion.md` |
| Ross, Grossberg and Mingolla 2000 | Neural Networks; doi 10.1016/s0893-6080(00)00040-x | 1.12.440 | | Indexed; equations not read in full | none | Not recorded | `circuits/laminar-grouping-facade.md` |
| Grossberg and Mingolla 1985; Grossberg, Mingolla 1987 boundary contour appendix | | 1987 appendix in T3 as chunk ef6ccf2e | | Indexed | none | | `circuits/laminar-grouping-facade.md` |
| Kelly and Grossberg 2000 | | not found in catalog or T3 content search | | Missing | | | `circuits/laminar-grouping-facade.md` |
| Grossberg and Todorovic 1988 | Perception and Psychophysics 43:241-277; doi 10.3758/BF03207869 | 1.12.469 | | Indexed 2026-12-10 (local time) | none | Not recorded | `circuits/lightness-filling-in.md` (the filling-in README checks its equations against it) |
| Hong and Grossberg 2004 (lightness) | Neural Networks | 1.12.306 | | Indexed, appendix A1 to A47 printed (per lamina record) | Windows source in `grossberg-lab-code/hong-grossberg-2004-lightness`, no licence stated; method only | Not recorded | `circuits/lightness-filling-in.md` |
| Grossberg and Hong 2006 | Spatial Vision | 1.12.383 | | Indexed, text | none | Not recorded | `circuits/lightness-filling-in.md` |
| Fang and Grossberg 2009 | Spatial Vision, "From stereogram to surface" | 1.12.437 | | Indexed 2026-12-08, eqs 4 to 7 per the lamina record | none | Not recorded | `circuits/lightness-filling-in.md` |
| Leveille, Versace and Grossberg 2010 (spiking) | Neural Networks | 1.12.476 | | Indexed, equations printed (about 20) | none | Not recorded | `circuits/spiking-laminar.md` |
| Cao and Grossberg 2012 (spiking 3D LAMINART) | Neural Networks; doi 10.1016/j.neunet.2011.10.010 | 1.12.438 | | Indexed, equations printed (about 45) | none | Not recorded | `circuits/spiking-laminar.md` |
| Grossberg 2025 (spiking review) | catalog title "Spiking neural models of neurons and networks for perception, learning, cognition, and navigation: A review" | 1.12.405 | | Indexed, mostly inline equations; full set not confirmed | none | Not recorded | `circuits/spiking-laminar.md` |
| Bastos, Usrey, Adams, Mangun, Fries and Friston 2012 | Neuron 76:695-711; doi 10.1016/j.neuron.2012.10.038 | 1.12.504 | | Indexed 2026-12-12 from the NIH author manuscript (PMC3777738), 47 pages; two numbered equations, equation 1 damaged in extraction | none | Free author manuscript, browser download gate | `circuits/canonical-microcircuit-bastos.md` |
| Douglas and Martin 2004 | Annual Review of Neuroscience 27:419-451; doi 10.1146/annurev.neuro.27.070203.144152 | 1.12.503 | | Indexed 2026-12-12; no equations | none | Paywalled; a copy is in T3 with its source not recorded | `circuits/canonical-microcircuit-bastos.md` |
| Grossberg, Boardman and Cohen 1997 (ARTPHONE) | Journal of Experimental Psychology: Human Perception and Performance 23:481 | 1.12.311 | | Indexed, equations not checked | none | Not recorded | `circuits/auditory-streaming-speech.md`, `resonance.md` |
| Grossberg, Govindarajan, Wyse and Cohen 2003 (ARTSTREAM) | Neural Networks | 1.12.324 | | Indexed, equations printed (21) | none | Not recorded | `circuits/auditory-streaming-speech.md` |
| Grossberg 2003 (resonant speech) | Journal of Phonetics | 1.12.356 | | Indexed, equations not checked | none | Not recorded | `circuits/auditory-streaming-speech.md` |
| Ames and Grossberg 2008 | JASA; doi 10.1121/1.2 (truncated in the record) | 1.12.372 | | Indexed, equations not checked | none | Not recorded | `circuits/auditory-streaming-speech.md` |
| Grossberg 2022 (Brain Dynamics of Music) | Frontiers in Systems Neuroscience 16:766239; doi 10.3389/fnsys.2022.766239 | 1.12.403 | | Indexed; no display equations found | none | Not recorded | `circuits/auditory-streaming-speech.md` |
| Grossberg 2018 (desirability, availability, credit assignment) | orbitofrontal and prefrontal working memory, cited by lisTELOS | 1.12.379 | | Indexed | none | Not recorded | `circuits/listelos.md` |

## Corpus gaps still open

These are not papers missing from the corpus. They are gaps the circuit files record.

1. Kelly and Grossberg 2000 is not in the catalog and not found by content search in T3. The survey did not list it as a gap. It is cited in `circuits/laminar-grouping-facade.md`.
2. Bradski et al. 2003 (STORE, IJCNN) is not in T3. Only the 1994 paper is indexed (`circuits/store.md`).
3. Boardman, Grossberg, Myers and Cohen 1999 (Perception and Psychophysics 61) is cited by `match/MatchParams.java` and `match/MatchReset.java` as "Boardman et al. 1997", eqs 13 and 14. T3 has the 1997 Grossberg, Boardman and Cohen paper but not the 1999 paper as a document. The citation may be wrong. Not checked against equations (bead lamina-cna; `circuits/auditory-streaming-speech.md`).
4. The Raizada 2002 thesis, which RDR-100 names as embargoed, is not in T3.
5. Equations not yet read: Ross, Grossberg and Mingolla 2000 (`laminar-grouping-facade.md`); Howe 2003 among the 3D LAMINART papers (`3d-laminart.md`); the 2006 LIST PARSE technical report's eqs 6 to 9 under its own numbering (`list-parse.md`); the Grossberg 2025 spiking review's full set (`spiking-laminar.md`).
6. Figures are images in T3 and cannot be checked from text: the Figure 5 and 9 wiring diagrams in the 2021 paper, the Fig 4c and 5c of LAMINART, and the Figure 2 layer assignments in the LIST PARSE motor side (`circuits/canonical-laminar-circuit.md`, `laminart.md`, `list-parse.md`).
7. No model source code survives for LIST PARSE, KG14, cARTWORD, LAMINART or the spiking models. The lab software page is not archived on the Wayback Machine (T1 note 7d83c93c). The only authors' code in the local mirror is TELOS and Hong and Grossberg 2004.

## Catalog defects

Items 1 to 3 were reported on 2026-12-12 and are fixed; the entries give the fixed state. Items 4 and 5 are open and are Sam's to settle.

1. Tumbler 1.12.316. Its title was "Phonemic restoration: A subsequence cued resonance model", with no author and no year, and its file is Grossberg and Kazerounian 2016 (JASA, doi 10.1121/1.4946760), a reply to Magnuson. It is now relabelled to the paper its file holds.
2. Tumbler 1.12.500 duplicated 1.12.461. The 2001 technical report (1.12.461) is merged into 1.12.500, which is now titled as the 2003 Cerebral Cortex paper with authors and year. Both had 90 of 90 identical chunks.
3. Tumbler 1.12.344 is a 2002 version of the Raizada and Grossberg paper whose text differs (94 chunks). It is kept as a separate version, not merged.
4. Tumbler 1.12.304. Its metadata reads Grossberg and Williamson 2001 ("A Neural Model of how Horizontal and Interlaminar Connections of Visual Cortex Develop into Adult Circuits that Carry Out Perceptual Grouping and Learning"), and its 136 chunks are that paper's text. Its file_path points to `Files.noindex/pdf/1c/Neural-network models of learning and memory- leading questions and an emerging framework.pdf`, a file that is not in that folder (a file of that name is in `pdf/2a`). Tumbler 1.12.502 is the same paper's journal copy, also 136 chunks, file `doi 10.1093-cercor-11.1.37.pdf`. Recorded here for Sam. Not merged: the two entries have different files and the right file for 1.12.304 is his call.
5. Tumbler 1.12.354 and 1.12.500 carry T3 metadata without an author or year in one copy. The correction to 1.12.500 covers it; 1.12.354 was not listed as fixed.

## Corrections to the survey

The survey's text was checked against the circuit files. These points changed.

1. Fang and Grossberg 2009 was present in T3 as 1.12.437. The survey's query missed it, and the statement "not found in T3" in the corpus-fill note was wrong.
2. Bastos et al. 2012 and Douglas and Martin 2004 are indexed now (1.12.504 and 1.12.503, both 2026-12-12). The survey gave both as missing.
3. Cao, Grossberg and Markowitz 2011 (pARTSCAN) is indexed now (1.12.501). The survey gave it as missing.
4. Grossberg and Williamson 2001 (journal version) is indexed now (1.12.502). The survey gave it as a technical report only.
5. KG14 (Kazerounian and Grossberg 2014) is indexed (1.12.330) and its equations are printed. The survey said its equations were not found.
6. TELOS (Brown, Bullock and Grossberg 2004) has printed equations in T3. The survey said they were not checked. Its year is 2004 (print year, volume 17); the catalog's bib_year is 2003, which is the online year.
7. lisTELOS's 2018 paper (1.12.379) is a model paper, not a review. The survey called it a review.
8. The survey says LAMINART is built at two orientations and meets its capability bar. That is right since c10b7c5 (C2b met on c2b4 at K = 2); the `docs/laminart` READMEs said the bar was not met until they were corrected with this synthesis (`circuits/laminart.md`).
9. The survey says FACADE's 1985 equations are in T3. The equations in T3 are in the 1987 paper (chunk ef6ccf2e).
10. The survey gave the canonical circuit (Grossberg 2021) as predicting that the same circuit covers predictive coding. Section 3.8 of that paper contrasts the ART circuit with predictive coding (`circuits/canonical-laminar-circuit.md`).
11. The survey ranked SMART first for list-chunk resonance (T1 2ac896d0). SMART's text is visual thalamocortical matching with no list content (`circuits/smart.md`).
12. The survey says STORE is the item-order-rank network that LIST PARSE and lisTELOS extend. lamina's rank front end cites SpaN (Grossberg and Repin 2003) and lisTELOS's eq 12 term, not STORE 1994 (`circuits/store.md`, `circuits/listelos.md`).
13. The survey describes KG14's learning as outstar rows and a commitment gate. KG14's learning is the instar of eq 12 with a supervised reset in eq 11; the outstar is LIST PARSE's eq 8 (`circuits/kg14.md`).
