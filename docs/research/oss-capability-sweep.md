# OSS capability sweep, 2026-12-09

## Method and limits

Read first: T2 dyad_rdr records hbp-laminart-params-2026-12-09, unprinted-values-scour-2026-12-09, 094-research-3b-masking-field-descendants, 094-measure-5-kg14-calibration-result, fs7-research-1-list-chunk-learning, laminart-reproduction-status. T3 searches on masking-field selection, LIST PARSE and KG14 selectivity.

GitHub metadata came from the REST API for named repositories. The keyword repository search hit the API rate limit partway through, so empty keyword results for competitive queuing, TRACX, Botvinick-Plaut, contour integration and serial recall are not evidence that no code exists. ModelDB timed out twice and was not read.

Nothing was run, built, installed or downloaded. "Runs today" is untested for every item. Labels: [API] read from GitHub API metadata; [page] README or repository page read through WebFetch; [T2] or [T3] read from our records; [web] search snippet only; [unread] named but not opened.

## Headline

Public code for the cognitive models in the brief is thin. The Grossberg-lineage code with a public home is the HBP reimplementation already recorded in T2, which is Python 2 and uncited. No public code turned up for TRACX2, Botvinick-Plaut, Burgess-Hitch, competitive queuing, Li 1998, Heeger normalization, Douglas-Martin, Bastos, PGLISSOM or SIMPLE/OSCAR. Their papers are usable, but the code would have to be rebuilt or requested from the authors.

The most useful external code is for three things: a retrieval rule that scales with candidate count (capability 2), an association-field test set (capability 3), and the Spaun serial working-memory task as a benchmark (capability 4).

I found no paper that fixes the masking-field scaling failure. The closest is the modern Hopfield normalization idea, which changes the mechanism and must be recorded as a departure. KG14 itself states that the asymmetric inhibition is assumed and not derived (T2 094-research-3b, fs7-research-1). No attention-failure fix was found in the laminar literature beyond the LAMINART family.

## Capability 1: list chunks from naive weights, order-sensitive recognition

1. Grossberg 2008 (LIST PARSE and laminar cortical dynamics), Fig 12. This is the closest published naive-start test: all weights start at .001 with fixed per-chunk wiring to the first 1 to 4 items. The result was not read. Reading it is the next step already listed in fs7-research-1. Payoff high. [T2]
2. AdaptiveResonance.jl (AP6YC, Julia, MIT, pushed 2026-10-15, ART variants FuzzyART, DDVFA, SFAM, FAM). Categories are recruited by vigilance, which is a naive-start mechanism with no fitted size gain. Use as a baseline for recruitment, not as a sequence model. Runs: untested. [API, page]
3. PARSER (Perruchet and Vinter 1998, JML 39). A Julia reimplementation sits in an OSF repository, osf.io/fhrxg (src/PARSER, tests/PARSER). It comes from a PUDDLE/CIPAL supplement that says the defaults are an initial chunk weight of 1.0 and a shaping threshold of 1.0. Licence not checked. Payoff medium, as a second order-sensitive chunker to compare against. [web]
4. htm.core (community fork of NuPIC, C++, AGPL-3.0, pushed 2026-12-01, 177 stars). Its sequence memory learns order from context on naive connections. numenta/nupic is MIT but last pushed 2024-12-03. Use the sequence task as a benchmark. Payoff medium. [API]
5. TRACX2 (French and Cottrell 2014; Mareschal and French 2017). The authors say code is available on request from Robert French. Nothing public. [web]

Papers with no code found: Botvinick and Plaut 2006 (PDF on Plaut's CMU page), Burgess and Hitch 1999. Both are usable as equation sources.

Borrowable: the KG14 exact-size selection criterion, the balanced initial weight formula (KG14 eq 8, already in T2), the G08 Fig 12 protocol, and PARSER's default thresholds as a starting point. No source tests superset selection under uniform weights. That gap is ours to fill, and the closest prior evidence is our own measure 5 (T2 094-measure-5 result).

## Capability 2: chunk selection at 1,000 or more candidates

1. ml-jku/hopfield-layers (Ramsauer et al., ICLR 2021, "Hopfield Networks is All You Need"). PyTorch, BSD-style licence, about 2.0k stars, install with pip from git. The README demos are a bit-pattern multiple-instance task, a latch sequence task and attention-based MIL on MNIST bags. The paper claims exponentially many stored patterns in the associative dimension and one-update retrieval. Borrow the retrieval rule: a softmax with an inverse-temperature parameter that is set from the candidate count, in place of a per-size fitted gain. This changes the mechanism and must be recorded as a departure. Payoff high. [page; paper claim read about]
2. Carandini and Heeger 2011, "Normalization as a canonical neural computation" (PMC3273486, open access). Divisive normalization over a pooled denominator. Our masking field already has the form sum K(1+|K∩J|) in the denominator. The open question is the pool size as a scaling variable. Read about. Pal, Rawat, Heeger and Martiniani 2025 (PMC12338607) build a hierarchical normalization circuit; no code found. [web]
3. Krotov and Hopfield 2016, dense associative memory. No code found. The capacity result depends on the interaction function, which the web summary gives as F(x) = x^n. Read about. [web]
4. The masking-field patent (US 5040214, 1991) gives design principles, not code. [web]

Our own evidence: the calibrated KG14-shaped field gets 71 of 80 right on 6 to 9 items, and 9 of the 80 draws and lengths at 516 to 3,609 chunks pick a superset (at 3,609 chunks, 4 of 20; `docs/masking-field/kg14-scale-study/README.md`). Each draw at one length is one trial, so 80 is not a count of lists. Fitting the gain does not hold at scale. That supports looking for a scale-free normalization rule, but it does not prove the Hopfield rule works here.

## Capability 3: laminar grouping, illusory contours, attention, stable rest

1. Boutin, Franciosini, Chavane, Ruffier and Perrinet 2021, "Sparse deep predictive coding captures contour integration capabilities of the early visual system" (PLOS Comput Biol, doi 10.1371/journal.pcbi.1008629). Code at github.com/VictorBoutin/InteractionMap: Python with Jupyter notebooks, 30 commits, 4 stars. The README says it reproduces all the paper's results. Notebooks cover receptive fields (Fig 2), sparsity against feedback (Fig 3), association fields (Figs 5 to 9), and denoising (Figs 10 to 13). Licence, last commit and install steps are not shown on the page. Borrow the association-field stimuli and curves (Figs 5 to 9) as a contour-completion benchmark. Feedback-driven contour completion is an alternative to LAMINART's bipole. Payoff high for the test set. [page]
2. Li 1998, "A neural model of contour integration in the primary visual cortex" (Neural Computation 10, 903 to 940). No code found. A 2001 Li paper reports a corrected parameter condition, d/cos(beta/4) >= 10 in place of d >= 10. Read about; check against the paper before using. If our bipole tables come from Li, they need the fix. Payoff medium. [web]
3. Choe and Miikkulainen 2004, PGLISSOM (Biol Cybern 90, 75 to 88). Self-organized lateral connections come to match edge co-occurrence statistics. A demo page is at people.engr.tamu.edu/choe. A search snippet says the LISSOM package contains the source; not verified. Payoff medium, as a self-organized alternative to hand-set kernels. [web]
4. Raizada and Grossberg 2003 (Cerebral Cortex) argue that top-down attention must not produce above-threshold activity in an unstimulated region. That gives a direct test: attentional enhancement with no stimulus should be zero. The PDF is hosted at rajeevraizada.github.io. [web; unread]
5. Grossberg lab software page (sites.bu.edu/steveg). Two archives are linked and were not downloaded: a TELOS simulation archive (GPL v3, Indiana University; the page says it will most likely not compile without rework) and a VisionModel zip credited to Hong and Grossberg 2004. The 2004 Hong and Grossberg paper (Neural Networks 17, 787 to 808) is a lightness and surface model, not a contour model, so the contents of the zip are unknown. Downloading either needs your permission. [page]
6. Cao and Grossberg 2012, spiking 3D LAMINART. No code found. [web, from a 2014 review snippet]
7. HBP LaminartSegmentationNRP (Python 2, 2017, one star). Already recorded in T2 hbp-laminart-params-2026-12-09. No license file in the repository, so the code is reference reading only. [API, T2]
8. For stable rest in a spiking setting, the Potjans-Diesmann model is a canonical stable asynchronous network. The INM-6 PyNEST version has mixed licences (GPL-2.0-or-later for PyNEST, CC BY-NC-SA 4.0 elsewhere; no root LICENSE file shown), and 2,877 commits. Its use as a runaway check is my suggestion, not verified. [API, page]

## Capability 4: working memory, ordered recall, rehearsal

1. Spaun (Eliasmith et al. 2012). The serial working-memory task is A3: a list is given and must be reproduced in order. Use it as the benchmark. Code is linked from models.nengo.ca/spaun (found in a patent document, not opened). A third-party Nengo 2 port is at github.com/xchoo/spaun2.0, with a run_spaun.py entry point; activity not checked. Payoff medium-high as a benchmark. The model itself is too large to borrow. [web; unread]
2. nengo/nengo (Python, pushed 2026-08-02, 962 stars, licence reported as NOASSERTION by the API). A platform for building a LIST PARSE-style spiking port. Payoff medium. [API]
3. Item-Order-Rank working memory (Grossberg 2019, SOVEREIGN2; Grossberg 2016 chunk-and-pass chapter). Repeated items such as ABACAD get distinct rank-coded activities, which LIST PARSE 2008 does not do. Read in T3 snippets only. Payoff high for our repeated-item case, medium for implementation. [T3]
4. Competitive queuing (Houghton; Kornysheva et al. 2019, Neuron, human MEG). A planning layer is read out serially by activity rank, which gives order without a rehearsal loop. Paper only. [web]
5. Botvinick and Plaut 2006, Burgess and Hitch 1999, Page and Norris primacy model, and SIMPLE/OSCAR. Papers only; no code found. [web]
6. NEST (nest/nest-simulator, C++, GPL-2.0, pushed 2026-12-09, 679 stars) and Brian2 (Python, pushed 2026-12-04, 1,270 stars). Either can express spiking variants of LIST PARSE. [API]

## Ranking by expected payoff

Capability 1: (1) read G08 Fig 12, (2) ART recruitment baseline, (3) PARSER defaults and comparison, (4) htm.core sequence benchmark.

Capability 2: (1) Hopfield-layers retrieval rule, which is a departure, (2) divisive-normalization pool size as the scaling variable, (3) Krotov-Hopfield capacity analysis.

Capability 3: (1) InteractionMap association-field stimuli and curves as a benchmark, (2) Raizada-Grossberg attention constraint as a zero-stimulus test, (3) Li 1998 parameter fix, (4) PGLISSOM self-organized kernels.

Capability 4: (1) Spaun A3 as a benchmark, (2) Item-Order-Rank for repeats, (3) competitive queuing as the rehearsal-free readout.

## Licence check before any copy

lamina is AGPL-3.0 (API). MIT and BSD-style code (AdaptiveResonance.jl, hopfield-layers) is compatible on the face of it. GPL-2.0 (NEST) needs review. The PD14 non-PyNEST part is CC BY-NC-SA, which is not compatible with AGPL reuse. InteractionMap, Spaun and PARSER licences are unknown. Equations and parameters from papers are not copied code, but record the source for each one.

## Departures to record

None executed yet. Any use of the Hopfield retrieval rule replaces the masking-field competition and must be recorded as a departure from KG14.

## Next steps

1. Read G08 Fig 12 and eq 6 in T3 (fs7-research-1 next step).
2. Ask whether to download the TELOS and VisionModel archives (names and sizes unknown; TELOS is telos_gpl.tar.gz, VisionModel.zip).
3. Check InteractionMap licence and last commit with the API once the rate limit resets.
4. Read Kazerounian 2012 dissertation: not found in T3 or in web search (open.bu.edu not reached).

## Sources

- https://github.com/VictorBoutin/InteractionMap
- https://github.com/ml-jku/hopfield-layers
- https://github.com/INM-6/microcircuit-PD14-model
- https://github.com/AP6YC/AdaptiveResonance.jl
- https://github.com/xchoo/spaun2.0
- https://github.com/htm-community/htm.core
- https://github.com/brian-team/brian2
- https://github.com/nest/nest-simulator
- https://github.com/nengo/nengo
- https://github.com/AllenInstitute/bmtk
- https://sites.bu.edu/steveg/
- https://pmc.ncbi.nlm.nih.gov/articles/PMC4186345
- https://pmc.ncbi.nlm.nih.gov/articles/PMC3273486
- https://pmc.ncbi.nlm.nih.gov/articles/PMC12338607
- https://people.engr.tamu.edu/choe/choe/demo/pglissom.html
- https://rajeevraizada.github.io/papers/RaizadaGrossbergCerCor2003.pdf
- https://www.biorxiv.org/content/10.1101/383364.full.pdf
- https://lead.ube.fr/wp-content/uploads/2023/09/000029-parser-a-model-for-word-segmentation.pdf (PARSER reimplementation pointer: osf.io/fhrxg)
- https://www.cnbc.cmu.edu/~plaut/papers/pdf/BotvinickPlaut06PR.serialOrder.pdf
- https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6436939/

## Addendum 2026-12-09: the two Grossberg lab archives, downloaded and read

Both links on sites.bu.edu/steveg/software are dead. TELOS came from the Wayback Machine (snapshot 2024-04-15, 1.7 MB); VisionModel.zip came from the Wayback Machine (3.5 MB). Neither was built or run, and neither is copied into this repo.

- TELOS (`telos_gpl.tar.gz`, GPL-3, Joshua W. Brown 2004): the C++ driver (`map.cpp`, 2,669 lines, `map.params`) for the basal ganglia multiple-mapping saccade model, Brown, Bullock and Grossberg 2004, on an RK4 simulation library with an XForms GUI and an ARTMAP instance. It is a complete lab simulation with every parameter in a file, so it shows how the lab wrote these models, but it covers none of our four capabilities. Pre-standard C++ (`iostream.h`); it will not compile without rework, as the page warns.
- VisionModel (`VisionModel.zip`, no licence stated): an MFC Windows application with the Hong and Grossberg 2004 lightness model (paper included), feature contour and filling-in code (`FCS.cpp`, `FillingIns.cpp`, `DiffusionNn.cpp`) and a BCS modulation switch. It is a surface and lightness model, not LAMINART grouping or attention. With no licence it cannot be reused in AGPL code; it can be read for method.

Neither changes the ranked findings above.

Where they are kept: the original archives are in DEVONthink (Inbox database, group "ART Corpus — Grossberg Papers/Lab Code", tag grossberg-lab-code). Sources only (no binaries) are mirrored in a local, never-pushed repo, ~/git/grossberg-lab-code, indexed into T3 code (catalog owner 1.123). The Hong and Grossberg 2004 paper from the zip is in DEVONthink and indexed into knowledge__art-papers (catalog 1.12.462). Catalog links: telos/map.cpp implements Brown, Bullock and Grossberg (1.12.388); FillingIns.cpp implements Hong and Grossberg (1.12.462).
