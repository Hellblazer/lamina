# Missing papers: inventory

This file lists the papers the lamina research documents cite or need that are not in the knowledge base, or that are there
in a damaged form. It is kept by hand. When a paper is acquired, move its row to the acquired list at the end with its
catalog tumbler and remove it from the section it was in. When a search fails, record where it was searched and when.

The knowledge base is T3 collection `knowledge__art-papers`, fed through DEVONthink (`nx dt capture`, `nx dt index`).
Catalog tumblers below are in owner 1.12. Census on 2026-12-15: 325 documents, about 31,000 chunks.

Status words used below:

| Status | Meaning |
| --- | --- |
| no open copy | The publisher refused the download (no open-access PDF through Unpaywall or the publisher) and a web search found no author or repository copy. Needs a library or interlibrary copy. |
| not searched | Publisher download refused, or never tried; a web search for an open copy has not been run. |
| copy found | An open copy was located and not yet captured. |
| capture failed | An open copy was located and the DEVONthink capture failed. The URL is given so the capture can be rerun. |
| bad record | A record exists but holds the wrong content, a partial text or a duplicate. |

## 1. No open copy found

Searched on 2026-12-14 (publisher, Unpaywall, then a Kagi search through Safari for author and repository copies).

| Paper | DOI | Needed for |
| --- | --- | --- |
| Sillito, Jones, Gerstein and West 1994, Feature-linked synchronization of thalamic relay cell firing induced by feedback from the visual cortex, Nature 369 | 10.1038/369479a0 | LGN feedback stage; Unpaywall finds no open copy (2026-12-15) |
| Stratford, Tarczy-Hornoch, Martin, Bannister and Jack 1996, Excitatory synaptic inputs to spiny stellate cells in cat visual cortex, Nature 382 | 10.1038/382258a0 | layer 4 synaptic physiology; Unpaywall finds no open copy |
| Thomson and Bannister 2003, Interlaminar connections in the neocortex, Cerebral Cortex 13 | 10.1093/cercor/13.1.5 | interlaminar connections; Unpaywall finds no open copy |
| Palma, Grossberg and Versace 2011, After-hyperpolarization currents and acetylcholine control sigmoid transfer functions in a spiking cortical model, J Computational Neuroscience | 10.1007/s10827-011-0354-8 | the companion of Palma, Versace and Grossberg 2012; Unpaywall finds no open copy |
| Hupé, James, Payne, Lomber, Girard and Bullier 1998, Cortical feedback improves discrimination between figure and background by V1, V2 and V3 neurons, Nature 394 | 10.1038/29537 | feedback physiology, laminart-analysis section 12 |
| Lamme and Roelfsema 2000, The distinct modes of vision offered by feedforward and recurrent processing, TINS 23 | 10.1016/S0166-2236(00)01657-X | feedforward and recurrent timing, section 12 |
| Self, van Kerkoerle, Supèr and Roelfsema 2013, Distinct roles of the cortical layers of area V1 in figure-ground segregation, Current Biology 23 | 10.1016/j.cub.2013.09.013 | laminar timing of figure-ground signals, section 12 |
| Neumann and Sepp 1999, Recurrent V1-V2 interaction in early visual boundary processing, Biological Cybernetics 81 | 10.1007/s004220050573 | grouping rivals, section 8 |
| Grossberg 2017, Towards solving the hard problem of consciousness: the varieties of brain resonances, Neural Networks 87 | 10.1016/j.neunet.2016.11.003 | resonance survey |
| Grossberg and McLoughlin 1997, Cortical dynamics of three-dimensional surface perception, Neural Networks 10 | not recorded | 3D family, section 9 |
| Li 1999, two papers (contour enhancement; V1 saliency), Network and PNAS | not recorded | grouping rivals, section 8 |
| Yen, Menschik and Finkel 1999 | not recorded | grouping rivals, section 8 |
| Douglas, Martin and Whitteridge 1989, A canonical microcircuit for neocortex, Neural Computation 1 | not recorded | laminar computing, section 10 |
| Carpenter 2001, Neural-network models of learning and memory: leading questions and an emerging framework, TICS 5 | not recorded | ART background |
| Grossberg, Govindarajan, Wyse and Cohen 2004, ARTSTREAM, Neural Networks 17 | not recorded | auditory streaming relatives |
| Grossberg and Myers 2000, The resonant dynamics of speech perception, Psychological Review 107, as its own record | not recorded | ARTPHONE line |
| ARTPHONE (Grossberg, Boardman and Cohen 1997) | not recorded | ARTPHONE line |

## 2. Open copy needs a download by hand, or no copy yet found

The two Journal of Vision papers are open access but refuse scripted downloads. Roelfsema 2006 and von der Heydt 1984
have no open copy in Unpaywall (2026-12-15), and the author copies tried returned the wrong document.

| Paper | DOI | Needed for |
| --- | --- | --- |
| Dynamic coding of border-ownership in visual cortex, Journal of Vision 2012 (open access; Crossref's PDF link returns 403 to scripted downloads and the paper is not in PMC: download it by hand from jov.arvojournals.org) | 10.1167/12.13.8 | border ownership, section 9 |
| A feedback model of figure-ground assignment, Journal of Vision 2008 (open access; Crossref's PDF link returns 403 to scripted downloads and the paper is not in PMC: download it by hand from jov.arvojournals.org) | 10.1167/8.7.10 | border ownership, section 9 |
| Roelfsema 2006, Cortical algorithms for perceptual grouping, Annual Review of Neuroscience 29 | 10.1146/annurev.neuro.29.051605.112939 | the copy tried (allpsych.uni-giessen.de) returned a 404 page |
| von der Heydt, Peterhans and Baumgartner 1984, Illusory contours and cortical neuron responses, Science 224 | 10.1126/science.6539501 | the copy tried (cns.nyu.edu course page) served a textbook chapter |

## 2a. Open copy found, blocked by a bot check

Each has an open copy, found through Unpaywall on 2026-12-15. DEVONthink's capture of these URLs saved a Cloudflare,
reCAPTCHA or PMC "Preparing to download" page instead of the PDF, so they need a download by hand (open the URL in a
browser, save the PDF, import it into DEVONthink, then `nx dt index --uuid <id> --collection knowledge__art-papers`).
The bot-check records this made are listed in section 4.

| Paper | DOI | Open copy |
| --- | --- | --- |
| Mély, Linsley and Serre 2018, Complementary surrounds explain diverse contextual phenomena across visual modalities, Psychological Review 125 | 10.1037/rev0000109 | https://www.biorxiv.org/content/biorxiv/early/2016/08/22/070821.full.pdf (preprint) |
| Angelucci, Levitt, Walton, Hupé, Bullier and Lund 2002, Circuits for local and global signal integration in primary visual cortex, J Neuroscience 22 | 10.1523/JNEUROSCI.22-19-08633.2002 | https://www.jneurosci.org/content/jneuro/22/19/8633.full.pdf |
| Stettler, Das, Bennett and Gilbert 2002, Lateral connectivity and contextual interactions in macaque primary visual cortex, Neuron 36 | 10.1016/S0896-6273(02)01029-2 | https://www.cell.com/article/S0896627302010292/pdf |
| Li, Piëch and Gilbert 2006, Contour saliency in primary visual cortex, Neuron 50 | 10.1016/j.neuron.2006.04.035 | https://www.cell.com/article/S0896627306004156/pdf |
| Binzegger, Douglas and Martin 2004, A quantitative map of the circuit of cat primary visual cortex, J Neuroscience 24 | 10.1523/JNEUROSCI.1400-04.2004 | https://www.jneurosci.org/content/jneuro/24/39/8441.full.pdf (capture call failed) |
| Markov et al. 2014, Anatomy of hierarchy: feedforward and feedback pathways in macaque visual cortex, J Comparative Neurology 522 | 10.1002/cne.23458 | https://pmc.ncbi.nlm.nih.gov/articles/PMC4255240/ |
| Briggs and Usrey 2009, Parallel processing in the corticogeniculate pathway of the macaque monkey, Neuron 62 | 10.1016/j.neuron.2009.02.024 | https://pmc.ncbi.nlm.nih.gov/articles/PMC2789995/ |
| Lee, Mumford, Romero and Lamme 1998, The role of the primary visual cortex in higher level vision, Vision Research 38 | 10.1016/S0042-6989(97)00464-1 | https://www.sciencedirect.com/science/article/pii/S0042698997004641/pdf |
| De Weerd, Desimone and Ungerleider 1998, Perceptual filling-in: a parametric study, Vision Research 38 | 10.1016/S0042-6989(97)00432-X | https://www.sciencedirect.com/science/article/pii/S004269899700432X/pdf |
| Kok, Bains, van Mourik, Norris and de Lange 2016, Selective activation of the deep layers of the human primary visual cortex by top-down feedback, Current Biology 26 | 10.1016/j.cub.2015.12.038 | https://www.cell.com/article/S0960982215015699/pdf |
| Morea, Herzog and Francis 2025, Dynamics of vision: grouping takes longer than crowding, Journal of Vision 25(12):16 | 10.1167/jov.25.12.16 | https://pmc.ncbi.nlm.nih.gov/articles/PMC12517361/ or the PsyArXiv preprint https://osf.io/wd4yj |

## 3. Capture failed

None open. The two Boston University technical reports that failed twice were captured on 2026-12-15 through the
repository's API content links (https://open.bu.edu/server/api/core/bitstreams/<id>/content), which serve the PDF
where the handle URLs serve a page.

## 4. Bad records

Records captured on 2026-12-14 that need repair. Three were removed on 2026-12-15: 1.12.559 (an error page saved for Roelfsema 2006), 1.12.561 (a textbook chapter saved for von der Heydt 1984) and 1.12.564 (a partial duplicate of Mumford and Shah, whose full record is 1.12.565). Their catalog entries are soft-deleted (`nx catalog restore` undoes it) and their DEVONthink records are in the DEVONthink trash.

| Record | Problem | Repair |
| --- | --- | --- |
| 1.12.578 to 1.12.584, 1.12.586, 1.12.587, 1.12.590 | Bot-check pages (Cloudflare, reCAPTCHA, PMC "Preparing to download") saved by the 2026-12-15 captures listed in section 2a, one chunk each. | Delete; waiting for approval. |
| 1.12.554 Jiang and Meng 2025, Breaking and restoring ocular balance | Acquired by mistake: the round 2 descendants report gave PMC12517368 for the 2025 Journal of Vision crowding paper, and that PMC record is this binocular rivalry paper. The crowding paper is Morea, Herzog and Francis 2025, Dynamics of vision: grouping takes longer than crowding (10.1167/jov.25.12.16, PMC12517361). | Keep as a stray (not cited); Morea 2025 is captured separately. |

Repaired on 2026-12-15: eighteen records stored under file or journal-header titles (1.12.556, 558, 560, 562, 563 and
565 to 577) were given their papers' titles, authors, years and DOIs in the catalog and in DEVONthink; 1.12.557, which
is Roelfsema, Lamme and Spekreijse 1998 behind a page of the preceding Nature letter, is marked as an alias of
1.12.444; Heeger 1992 (1.12.556) has all its printed pages, and the flagged gap is one blank PDF page.

Two DOIs in the acquisition lists were wrong and match nothing wanted: 10.1038/15235 (not found at Crossref) and
10.1016/j.neunet.2004.03.009 (a paper on cellular neural networks). Neither is needed.

## 5. Acquired on 2026-12-14

Records 1.12.506 to 1.12.565 were added for the LAMINART analysis; the bad records among them are in section 4. Most are listed by DOI in
the analysis ([`laminart-analysis.md`](laminart-analysis.md), section 1). Papers acquired later are added here with
their tumbler.

Cohen and Grossberg 1987, Masking fields (Applied Optics 26), is in the store as 1.12.322 (98 chunks), indexed before this round; laminart-analysis section 19 listed it as not acquired, which is wrong.

Acquired 2026-12-15, after a DEVONthink restart:

| Paper | Tumbler |
| --- | --- |
| Land and McCann 1971, Lightness and Retinex theory, JOSA 61 | 1.12.566 |
| Gilchrist et al. 1999, An anchoring theory of lightness perception, Psychological Review 106 | 1.12.567 |
| Williams and Jacobs 1997, Stochastic completion fields, Neural Computation 9 | 1.12.568 |
| Geisler, Perry, Super and Gallogly 2001, Edge co-occurrence in natural images predicts contour grouping performance, Vision Research 41 | 1.12.569 |
| Roelfsema and de Lange 2016, Early visual cortex as a multiscale cognitive blackboard, Annual Review of Vision Science 2 | 1.12.570 |
| Craft, Schütze, Niebur and von der Heydt 2007, A neural model of figure-ground organization, J Neurophysiology 97 | 1.12.571 |
| Zhaoping 2005, Border ownership from intracortical interactions in visual area V2, Neuron 47 | 1.12.572 |
| Desimone and Duncan 1995, Neural mechanisms of selective visual attention, Annual Review of Neuroscience 18 | 1.12.573 |
| Rao and Ballard 1999, Predictive coding in the visual cortex, Nature Neuroscience 2 | 1.12.574 |
| Riesenhuber and Poggio 1999, Hierarchical models of object recognition in cortex, Nature Neuroscience 2 | 1.12.575 |
| Francis, Manassi and Herzog 2017, Neural dynamics of grouping and segmentation explain properties of visual crowding, Psychological Review 124 | 1.12.576 |
| Grossberg and Kelly 1999, Neural dynamics of binocular brightness perception | 1.12.577 |
| Mumford and Shah 1989, Optimal approximations by piecewise smooth functions, CPAM 42 | 1.12.565 |
| Boardman, Grossberg, Myers and Cohen 1999, Neural dynamics of perceptual order and context effects for variable-rate speech syllables, Perception and Psychophysics 61 | 1.12.585 |
| Grossberg, Mingolla and Ross, Visual brain and visual perception, technical report CAS/CNS-TR-96-018 (the report version of the 1997 TINS paper, 1.12.442) | 1.12.588 |
| McLoughlin and Grossberg 1996, Cortical computation of stereo disparity, technical report CAS/CNS-TR-96-022 | 1.12.589 |
