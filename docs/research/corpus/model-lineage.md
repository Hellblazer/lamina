# Model lineage in the collection

This file traces how the named models in the 318 records descend from one another. The sources are the `named_models`, `builds_on` and `predecessor_needed_for_equations` fields of each record, the opening sentences of the summaries, and the title list. A record counts as defining a model when its summary says it defines, introduces or proposes that model. Where no record says so, the text says that. Nothing is taken from outside the records. Where a record cites a paper that is not in the collection, the citing record's words are reported and the cited paper is marked as not in the collection.

The `named_models` fields hold 1,636 entries, 839 of them distinct as written; a hand-made alias map collapses the distinct strings to 783 names (for example ART 1, ART1, ART-1 and ART I are one name). 158 names are named in two or more records. The remaining 625 are named in one record each. The appendix lists all of them with their tumblers. Each lineage entry gives the paper by first author and year, with its tumbler in brackets. The relation word shows what the citing record says the paper does to its parent.

## Lineages by line of work

The lineages are arranged by line of work. Indented items descend from the item above them. Where an entry says a record "uses" or "extends" another paper, that is the relation word in the citing record's `builds_on` field.

### Unsupervised ART

- Carpenter and Grossberg 1987 (1.89.21) defines ART 1. The record says the paper gives its dimensionless short-term and long-term memory equations and cites Lin and Segal 1974 for them; Lin and Segal is not in the collection.
  - Carpenter and Grossberg 1987 (1.89.25) defines ART 2 for analog as well as binary input. The record says it uses ART 1 and the Hodgkin and Huxley 1952 membrane form, which is cited, not in the collection.
    - Carpenter and Grossberg 1990 (1.89.22) defines ART 3, which moves the search after a mismatch into the synapse. Its record names ART 1 and ART 2 and cites Carpenter and Grossberg 1987 as used.
  - Carpenter, Grossberg and Rosen 1991 (1.12.275) defines Fuzzy ART. The record says it extends the ART 1 computation from binary to analog inputs by replacing set intersection with the componentwise minimum, and that the binary fast-learning computations are identical to ART 1 in Carpenter and Grossberg 1987 (1.89.21).
    - Fuzzy ARTMAP is defined by a 1992 paper. Two records carry it. See the discrepancy list below.
    - Fusion ART is defined by Tan, Carpenter and Grossberg 2007 (1.89.29). The record describes a multi-channel extension in which each channel has its own choice, learning rate and vigilance over one category field.
      - Wang, Subagdja, Tan and Starzyk 2012 (1.89.5) presents EM-ART, an episodic memory model built from two stacked fusion ART networks.
        - Wu, Hu, Xu, Qin and Yin 2023 (1.12.294) builds SMART, a memory for vision-and-language navigation, from EM-ART and SM-ART, which the record runs in sequence. This SMART is not the one in Grossberg and Versace 2008 (1.12.348). See the collisions list.
    - Salience-aware ART (SA-ART) is defined by Meng, Tan and Miao 2019 (1.12.295), built on Fuzzy ART. Message Passing ART (MPART) is defined by Kim et al. 2021 (1.12.293), also built on Fuzzy ART.
    - TopoART is defined by Tscherepanow 2010 (1.12.269). It joins Fuzzy ART categories with SOINN topology edges. Tscherepanow 2011 (1.89.15) extends it to regression as TopoART-R.
    - The CAEA clustering algorithm of Masuyama et al. 2022 (1.12.279) is described as ART-style, with a correntropy-induced metric. The FIART model of Mishchenko 2017 (1.12.274) is a multi-feature extension of ART 1 that the record connects to ARTMAP.
    - Vieira and Lee 2007 (1.12.276) proposes ART2/EKF, an ART 2 network that routes input to recurrent networks trained by an extended Kalman filter. Its record rates the port as partly.
  - Carpenter 1997 (1.89.23) introduces distributed ART (dART) and dARTMAP, in which many coding nodes can be active at once. Its record lists ART 1, fuzzy ART and fuzzy ARTMAP as extended, and names ART-EMAP and ARTMAP-IC. Distributed ARTMAP is named in nine records. The paper that introduces it, Carpenter, Milenova and Noeske 1998, is cited in several records and is not in the collection.
    - Bhatt, Carpenter and Grossberg 2007 (1.12.359) presents dARTEX, a texture model that uses dART and Default ARTMAP together with boundary and surface stages.
  - Carpenter and Gaddam 2009 (1.12.374) defines Biased ART, which adds a featural bias stage to the orienting subsystem of fuzzy ARTMAP. Biased ARTMAP is named in two records.
  - Caudell and Healy 2000 (1.12.317) presents LAPART-2, a change to LAPART-1, which is a pair of ART 1 networks coupled by class-to-class inference connections. The earlier LAPART-1 papers are cited in the record and are not in the collection.
  - Kamran et al. 2025 (1.12.300) uses ART as a one-class learner, OART. Its record gives Grossberg 1976 as the base learner.

### Supervised ARTMAP

- Carpenter, Grossberg and Reynolds 1991 (1.12.315) defines ARTMAP. It is two ART 1 modules joined by a Map Field, with match tracking that raises the ART_a vigilance after a predictive error. The record says the match-tracking circuit is a variation on the VITE circuit of Bullock and Grossberg 1988 (1.89.1; see the motor line).
  - Carpenter and Ross 1993 (1.12.362) defines ART-EMAP, which adds four stages to fuzzy ARTMAP so that several views or noisy samples of one object can be classified. It extends the 1992 fuzzy ARTMAP paper.
  - Fuzzy ARTMAP. Carpenter et al. 1992 defines fuzzy ARTMAP in two records (1.89.35 and 1.12.254; see the discrepancy list). Its record builds on Fuzzy ART and ARTMAP.
    - Carpenter and Wilson (1.12.249) defines ARTMAP-DS, which discounts similarities so that inputs sharing most features can be separated at a lower vigilance. The record gives no year.
    - Asfour, Carpenter, Grossberg and Lesher 1993 (1.89.28) defines Fusion ARTMAP, which gives each sensor channel its own fuzzy ART module and feeds the channel codes to one global ART module (ART_ab). A second Asfour 1993 record (1.89.27) carries the same name with a different title.
    - Williamson 1995 (1.89.11) defines Gaussian ARTMAP, which replaces fuzzy ARTMAP's hyperrectangular categories with Gaussians. Gaussian ART is named in three records, and two of them attribute it to Williamson 1996. That paper is held as 1.89.11, which prints 1995.
      - Yap, Lim and Abidin 2008 (1.89.13) presents GART, an online learner that adapts the Gaussian ART matching and learning rules of Williamson 1996.
    - Vigdor and Lerner (1.89.12) defines Bayesian ARTMAP, which replaces fuzzy ARTMAP's hyperrectangles with Gaussian categories. Sasu and Andonie 2013 (1.89.14) extends it to regression as BAR.
    - Andonie and Sasu 2006 (1.89.7) defines FAMR, a variant of fuzzy ARTMAP in which each training pair carries a relevance factor. The relevance scales that pair's update of the map-field probability estimates, a relevance-weighted running average that replaces fuzzy ARTMAP's Mapfield update.
    - Butz and Ray (1.12.251) proposes Bidirectional ARTMAP, two fuzzy ART modules joined by a second map field, and the record names it BiARTMAP.
    - Brito da Silva et al. 2020 (1.12.318) defines iCVI-ARTMAP, which replaces the ARTb module of fuzzy ARTMAP with an incremental cluster validity index.
    - Melton et al. 2025 (1.12.246) defines Deep ARTMAP, a stack of ART modules joined by inter-ART map fields. It extends ARTMAP and uses fuzzy ART. Its record also names Simplified ARTMAP, which cites Kasuba 1993 and Gotarredona, Barranco and Andreou 1998, neither in the collection.
  - Carpenter 2003 (1.89.24) gives a default setting for ARTMAP-family supervised learning, named Default ARTMAP. Its record lists Carpenter, Milenova and Noeske 1998 as a paper it uses, for the increased-gradient CAM rule; that paper is not in the collection. Default ARTMAP is used by CONFIGR (Carpenter et al. 2007, 1.12.314), by dARTEX (1.12.359), and by ARTSCENE (Grossberg and Huang 2008, 1.12.329, which names it as Default ARTMAP 2).
  - Tan 1995 (1.12.268) introduces ARAM, a supervised heteroassociative memory built from two ART modules sharing one category field. Tan, Carpenter and Grossberg 2007 (1.89.29) names ARAM and cites Tan 1995 as used.

### Reinforcement and TD-FALCON

- FALCON is named in two records (1.89.29 and 1.89.30). Tan 2004 is cited by four records (1.89.26, 1.89.29, 1.89.30 and 1.12.391) and is not in the collection. TD-FALCON, from Tan and Xiao 2005, is also not in the collection.
  - Tan 2007 (1.89.26) extends TD-FALCON with direct code access. The record uses fuzzy ART as the coding network.
  - Tan, Lu and Xiao 2008 (1.89.30) integrates temporal difference methods with the FALCON family and names R-FALCON, Q-FALCON, S-FALCON and BQ-FALCON among its variants.

### Fuzzy ART variants with other roots

- FasArt and FasBack are defined by Cano Izquierdo et al. 2001 (1.89.16). FasArt is a neuro-fuzzy identifier whose unit activation is a product of triangular membership functions. Cano-Izquierdo et al. 2008 (1.12.261) extends FasArt into a dynamic model, dFasArt.
- Campos and Carpenter 2001 (1.12.299) defines the S-TREE tree-growing clustering algorithm. Its record does not place it in the ART lineage.

### Speech and working memory

- Cohen and Grossberg define the masking field. The records disagree on the year: Cohen 1986 (1.12.303) proposes a shunting masking field, and Cohen and Grossberg 1987 (1.12.322) presents the masking field as a named architecture. The 1987 paper is the one with the title that names the model, and its record gives the structurally stabilized form.
  - Cohen and Grossberg 1997 is in the collection as 1.89.31. Boardman et al. 1999 (1.12.585) extends it and defines PHONET, a rate-invariant syllable model.
  - Grossberg, Boardman and Cohen 1997 (1.12.311) defines ARTPHONE for variable-rate speech categorization, using a masking field, STORE and ART.
    - Grossberg and Myers 1999 (1.12.460) defines ARTWORD. The record says it extends the masking field and ARTPHONE, uses STORE, and uses PHONET.
      - Grossberg and Kazerounian 2011 (1.12.302) defines cARTWORD, a two-area model with an Item and Order working memory and a masking field. The record says it extends ARTWORD.
        - Ames and Grossberg 2008 (1.12.372) presents NormNet, a speaker-normalization circuit that uses SPINET, ARTSPEECH, ARTSTREAM and ARTWORD.
  - Bradski, Carpenter and Grossberg 1994 (1.12.271) defines the STORE working-memory models, which hold the order of a sequence as relative activation. The records name STORE 0, 1, 2 and its variants 2A to 2C, and 3 (WTA and PGS). Bradski et al. 1992 (1.12.256) extends STORE to temporal sequences with repeated items.
    - Kazerounian and Grossberg 2014 (1.12.330) adds a learning rule to STORE 2 and a masking field that turns stored sequences into list chunks. Its record calls STORE 2 an Item-and-Order working memory.
  - Grossberg and Pearson 2006 (1.12.455 and 1.12.398) defines LIST PARSE as a laminar model of working memory for event sequences. Grossberg and Pearson 2008 (1.12.454) carries the same title with the year 2008, and is rated partly, as are the other two. Its title page gives the report number TR-08-002; the repository download sheet in the PDF prints 2006-04. Its record names STORE, VITE, SpaN and LAMINART.
    - Silver, Grossberg, Bullock et al. 2011 (1.12.404) presents lisTELOS, a model of sequential eye movement planning. The record defines Item-Order-Rank working memory within it and uses LIST PARSE and TELOS.
  - Grossberg and Merrill 1992 (1.12.349) adds START, a spectral timing circuit, to the reinforcement network of Grossberg and Schmajuk 1989. The 1989 paper is cited and not in the collection.
    - Franklin and Grossberg 2017 (1.12.381) presents nSTART, which joins ART, CogEM and START for adaptively timed eyeblink conditioning.
      - Grossberg and Seidman (1.12.396) presents iSTART, a model of autism built from ART, CogEM, START, LAMINART and the READ circuit. The text prints no year and says "Submitted: August 2004"; the catalog dates the record 2006.
  - Petrenko 2024 (1.12.336) defines symbolic tree ART (START), with DV-START and DDV-START. This START has no link to the spectral timing START in the records. See the collisions list.

### Emotion, motivation and planning

- Grossberg and Schmajuk 1987 (1.12.369 and 1.12.370) present the READ circuit, a recurrent associative gated dipole with habituating transmitters. The records carry the same title and year and differ only in how the author names are written. The gated dipole itself, from Grossberg 1972, is cited and not in the collection.
  - Grossberg 2021 (1.12.355) derives CogEM, the cognitive-emotional-motor circuit, from two learning hypotheses. The record cites Grossberg's CogEM papers from 1971 to 1984, which are not in the collection.
    - Dranias, Grossberg and Bullock 2007 (1.12.395) presents MOTIVATOR, a model of cognitive-emotional interaction that uses CogEM and TELOS.
    - Grossberg 2018 (1.12.379) assembles predictive ART (pART) for prefrontal cortex. Its record names CogEM, nSTART, MOTIVATOR and LIST PARSE among the models it uses. Grossberg 2021 (1.12.305) reassembles the same models into one pART macrocircuit for prefrontal cortex, and its record lists Grossberg 2018 under the builds-on field as a paper it uses. See the discrepancy list.
- Brown, Bullock and Grossberg 1999 (1.12.412) models dopamine responses in the substantia nigra, including the reward expectation filter. Brown, Bullock and Grossberg 2003 (1.12.388) presents TELOS, a laminar model of frontal eye field, basal ganglia and superior colliculus. The record says it extends Grossberg, Roberts, Aguilar and Bullock 1997, which is not in the collection.
  - TELOS is used by MOTIVATOR (1.12.395) and by lisTELOS (1.12.404).

### Motor control

- Bullock and Grossberg 1988 defines VITE, a circuit that turns a target position command and a GO command into an arm trajectory. The paper appears twice in the collection with the same title and year (1.89.1 and 1.12.363). Its record for 1.89.1 describes VITE and its variants VITE+ and PUP; the record for 1.12.363 describes the VITE circuit and its companion PUP circuit.
  - Bullock, Grossberg and Guenther 1992 (1.89.2) presents DIRECT, a self-organizing map from spatial direction to joint rotation learned by motor babbling. The record says it uses VITE, outstar learning and the AVITE and VAM forms of Gaudiano and Grossberg 1991, which are not in the collection.
    - Paine, Grossberg and Van Gemmert 2004 (1.12.319) tests the AVITEWRITE model of Grossberg and Paine 2000, which is cited and not in the collection. The paper is rated partly.
- Guenther (1.89.32; the text prints no year, and the catalog gives 2006) describes DIVA, a cortical model of speech production. The record rates the port as not-a-model. Bohland et al. 2010 (1.89.3) names GODIVA, Gradient Order DIVA, as a variant.

### Vision: boundaries, surfaces and laminar circuits

- Grossberg and Mingolla 1985 (1.12.339) defines the Boundary Contour (BC) system. The same record names the Feature Contour (FC) system. Two collection records dated 1985 name it (this one and 1.12.360); 1.12.334 and 1.12.383 also name it and carry no year. The records do not settle which paper introduces FCS.
  - Grossberg 1987 (1.12.337, monocular, and 1.12.364, binocular) sets out the BC and FC systems for three-dimensional form, colour and brightness. The binocular record is rated not-a-model.
    - Grossberg and Todorovic 1988 (1.12.469) applies the BC and FC systems to one- and two-dimensional brightness.
    - Gove, Mingolla and Grossberg 1995 (1.12.472) adds a corticogeniculate feedback loop to the BCS/FCS model.
  - Grossberg 1994 (1.12.487) defines FACADE theory, a qualitative account of three-dimensional vision and figure-ground separation that uses BCS, FCS, FIDO and ORS.
    - Grossberg and Howe 2002 (1.12.436) presents 3D LAMINART for stereopsis and three-dimensional surface perception. The record says it builds on FACADE. The record cites Grossberg and Howe 2003 in other records; see the discrepancy list.
      - Cao 2004 (1.12.387) extends the 3D LAMINART model of Grossberg and Howe to stereoscopic 3D surface perception. Cao and Grossberg (1.12.438, no year) converts the rate model into a spiking model, 3D sLAMINART.
      - Grossberg, Kuhlmann and Mingolla 2007 (1.12.361) presents LIGHTSHAFT, which uses FACADE and 3D LAMINART for shape-from-texture.
      - Berzhanskaya, Grossberg and Mingolla 2007 (1.12.384) presents 3D FORMOTION, which extends the Formotion boundary model of Grossberg, Mingolla and Viswanathan (1.12.382) and FACADE.
    - Grossberg and Hong (1.12.383, no year) presents aFILM, an achromatic lightness model that adds anchoring to relative-contrast models, using BCS, FCS and FACADE.
  - LAMINART has no single defining record in the collection. Raizada and Grossberg 2000 (1.12.456) gives a laminar model of V1 and V2 with one set of circuits for layers 6, 4 and 2/3. Raizada and Grossberg 2001 (1.12.354) carries the same title with the year 2001. Grossberg and Raizada 1999 (1.12.457) and 2000 (1.12.422) carry a second title that the records describe as a model of contrast-sensitive grouping. Three further records (1.12.461, 1.12.500 and 1.12.528) carry the review title of 2001. The 1.12.461 text is a technical report dated 3 December 2001 that says only "Submitted to Cerebral Cortex"; it does not say whether the paper was published, so the text does not link it to Raizada and Grossberg 2003. Grossberg and Williamson, dated 2001 in 1.12.304, is the paper that the LAMINART records cite for the self-organized kernels. Those records date it 2000 or 2001.
    - Grossberg and Versace 2008 (1.12.348) defines SMART, a spiking, multi-compartment model of two linked thalamocortical loops. The record says it extends LAMINART and uses ART. Léveillé, Versace and Grossberg 2010 (1.12.476) presents sLAMINART, a spiking version of LAMINART.
    - Gnadt and Grossberg 2007 (1.12.400) and 2008 (1.12.328) present SOVEREIGN, an animat controller whose architecture uses LAMINART, FORMOTION, fuzzy ART, STORE working memory, the masking field and CogEM. Grossberg 2019 (1.12.341) adds published models to it as SOVEREIGN2.
    - Francis 2017 (1.12.576) models visual crowding as grouping on the LAMINART circuit. Yazdanbakhsh and Grossberg 2004 (1.12.298) tests whether the same circuit resynchronizes cells desynchronized before grouping.

### Scene and object recognition

- Fazl, Grossberg and Mingolla (1.12.392) presents ARTSCAN, a model in which a Where stream and a What stream interact to learn view-invariant object categories. The record gives the year 2008. At least nine later records cite the same work as 2009; see the discrepancy list. ARTSCAN uses fuzzy ART, fuzzy ARTMAP, BCS, FCS and FACADE.
  - Foley, Grossberg and Mingolla 2012 (1.12.499) presents dARTSCAN for multifocal spatial attention. It extends ARTSCAN and uses FACADE.
  - Cao, Grossberg and Markowitz 2011 (1.12.501) presents pARTSCAN, which extends ARTSCAN from view-invariant to position-invariant learning.
  - ARTSCAN Search, and its 3D variant, are named in seven and six records. The paper that introduces ARTSCAN Search is cited as Chang, Grossberg and Cao 2014. No record in the collection by those authors and year is in the title list, so the defining paper is not in the collection.
- Grossberg and Huang 2008 (1.12.329) presents ARTSCENE, which classifies natural scenes with two Default ARTMAP 2 classifiers. The paper says ARTSCENE generalizes ARTEX and dARTEX, adapts ARTSCAN heuristics and draws on FACADE. ARTSCENE Search is named in seven records. The records do not say which paper introduces it, and the paper is not in the collection.
- Grossberg 2023 (1.12.313) names ChatSOME, a conceptual architecture for children's language learning. Grossberg 2025 (1.12.321) synthesizes ChatSOME from published models. Both are rated no.

### Audition, pitch and sound

- Cohen, Grossberg and Wyse 1995 (1.12.413) presents SPINET, a spectral network model of pitch. Grossberg et al. 2004 (1.12.324) presents ARTSTREAM, which uses SPINET and ART to separate harmonic sources. Ames and Grossberg 2008 (1.12.372) uses both in NormNet, listed above.

### Spatial and grid models

- Gorchetchnikov and Grossberg 2006 (1.12.310) proposes a spectral spacing model in which granule cells sum grid-cell periods. Pilly and Grossberg 2012 (1.12.357) models how hexagonal grid cells and place cells are learned. The record is the earliest in the collection that names GridPlaceMap, which is named in ten records from 2012 to 2025. The records do not say which paper introduces the name.

### Motion

- Grossberg and Pilly 2008 (1.12.332) presents MOTION DECISION (MODE), a network from retina and LGN through V1, MT, MST and LIP, with a basal ganglia gate on LIP, run on random-dot motion stimuli. Grossberg, Mingolla and Viswanathan (1.12.382) presents the Formotion boundary model. The record gives the year 2000, and the citing record 1.12.384 gives 2001.

### Other lines that the records name

- Cohen and Grossberg 1983 (1.12.272) proves a global limit theorem for competitive systems of the form dx_i/dt = a_i(x_i)[b_i(x_i) - sum_k c_ik d_k(x_k)], with C symmetric. The Cohen-Grossberg model is named in two records, from 1988 and 2023. The collection's record of that system is 1.12.272.
- Sabour et al. 2017 (1.12.535), titled "Dynamic Routing Between Capsules", is the record for CapsNet. Other ML architectures in the records, for example AlexNet, VGG16, ResNet and U-Net, have no lineage in the collection. They are listed in the appendix only.

## Defining papers for the core named models

The table gives the paper that the records assign to each core model. Where no record assigns it, the row says so. The verdict is the port verdict of the record that defines the model.

| Model | Defining paper (tumbler) | Year | Port verdict | In collection |
| --- | --- | --- | --- | --- |
| ART 1 | Carpenter and Grossberg 1987 (1.89.21) | 1987 | partly | yes |
| ART 2 | Carpenter and Grossberg 1987 (1.89.25) | 1987 | partly | yes |
| ART 3 | Carpenter and Grossberg 1990 (1.89.22) | 1990 | partly | yes |
| Fuzzy ART | Carpenter, Grossberg and Rosen 1991 (1.12.275) | 1991 | partly | yes |
| ARTMAP | Carpenter, Grossberg and Reynolds 1991 (1.12.315) | 1991 | partly | yes |
| Fuzzy ARTMAP | Carpenter et al. 1992 (1.89.35; also 1.12.254) | 1992 | partly (1.89.35); no (1.12.254) | yes |
| ART-EMAP | Carpenter and Ross 1993 (1.12.362) | 1993 | partly | yes |
| Fusion ARTMAP | Asfour et al. 1993 (1.89.28; also 1.89.27) | 1993 | no (1.89.28); not-a-model (1.89.27) | yes |
| Gaussian ARTMAP | Williamson 1995 (1.89.11) | 1995 | partly | yes |
| ARAM | Tan 1995 (1.12.268) | 1995 | partly | yes |
| dART and dARTMAP | Carpenter 1997 (1.89.23) | 1997 | yes | yes |
| Default ARTMAP | Carpenter 2003 (1.89.24) | 2003 | partly | yes |
| ARTMAP-DS | Carpenter and Wilson (1.12.249) | no year | partly | yes |
| Bidirectional ARTMAP | Butz and Ray (1.12.251) | no year | partly | yes |
| Fusion ART | Tan, Carpenter and Grossberg 2007 (1.89.29) | 2007 | partly | yes |
| EM-ART | Wang et al. 2012 (1.89.5) | 2012 | partly | yes |
| TopoART | Tscherepanow 2010 (1.12.269) | 2010 | partly | yes |
| TopoART-R | Tscherepanow 2011 (1.89.15) | 2011 | partly | yes |
| Biased ART | Carpenter and Gaddam 2009 (1.12.374) | 2009 | yes | yes |
| FasArt, FasBack | Cano Izquierdo et al. 2001 (1.89.16) | 2001 | partly | yes |
| Bayesian ARTMAP | Vigdor and Lerner 2007 (1.89.12) | 2007 | partly | yes |
| FAMR | Andonie and Sasu 2006 (1.89.7) | 2006 | partly | yes |
| iCVI-ARTMAP | Brito da Silva et al. 2020 (1.12.318) | 2020 | partly | yes |
| SA-ART | Meng, Tan and Miao 2019 (1.12.295) | 2019 | partly | yes |
| MPART | Kim et al. 2021 (1.12.293) | 2021 | partly | yes |
| CAEA | Masuyama et al. 2022 (1.12.279) | 2022 | partly | yes |
| FIART | Mishchenko 2017 (1.12.274) | 2017 | partly | yes |
| LAPART-2 | Caudell and Healy 2000 (1.12.317) | 2000 | partly | yes |
| ART2/EKF | Vieira and Lee 2007 (1.12.276) | 2007 | partly | yes |
| PAN, BPART | Zhang et al. 2023 (1.12.277) | 2023 | partly | yes |
| Deep ARTMAP | Melton et al. 2025 (1.12.246) | 2025 | no | yes |
| OART | Kamran et al. 2025 (1.12.300) | 2025 | partly | yes |
| dFasArt | Cano-Izquierdo et al. 2008 (1.12.261) | 2008 | partly | yes |
| TD-FALCON | Tan and Xiao 2005 (cited in 1.89.26; first in-collection use 1.89.26) | 2005 | partly (1.89.26) | no |
| Gaussian ART | Williamson 1996, held as 1.89.11 (cited in 1.89.13) | 1996 (1.89.11 prints 1995) | partly (1.89.11) | yes |
| Distributed ARTMAP | Carpenter, Milenova and Noeske 1998 (cited in 1.89.24) | 1998 | not stated | no |
| BCS | Grossberg and Mingolla 1985 (1.12.339) | 1985 | partly | yes |
| FCS | not settled (named in 1.12.339) | 1985 | not stated | yes |
| FACADE | Grossberg 1994 (1.12.487) | 1994 | not-a-model | yes |
| LAMINART | not settled (see the LAMINART entry) | 2000 to 2001 | partly or not-a-model | yes |
| 3D LAMINART | Grossberg and Howe 2002 (1.12.436) | 2002 | partly | yes |
| 3D FORMOTION | Berzhanskaya et al. 2007 (1.12.384) | 2007 | partly | yes |
| Formotion BCS | Grossberg, Mingolla and Viswanathan (1.12.382) | 2000 | partly | yes |
| LIGHTSHAFT | Grossberg, Kuhlmann and Mingolla 2007 (1.12.361) | 2007 | partly | yes |
| dARTEX | Bhatt, Carpenter and Grossberg 2007 (1.12.359) | 2007 | partly | yes |
| SMART (spiking thalamocortical) | Grossberg and Versace 2008 (1.12.348) | 2008 | partly | yes |
| SMART (vision-and-language memory) | Wu et al. 2023 (1.12.294) | 2023 | no | yes |
| sLAMINART | Léveillé, Versace and Grossberg 2010 (1.12.476) | 2010 | partly | yes |
| Masking field | Cohen and Grossberg 1987 (1.12.322); also Cohen 1986 (1.12.303) | 1986 or 1987 | partly | yes |
| STORE | Bradski, Carpenter and Grossberg 1994 (1.12.271) | 1994 | partly | yes |
| STORE 2 | Bradski et al. 1994 (1.12.271); Kazerounian and Grossberg 2014 (1.12.330) | 1994, 2014 | partly | yes |
| LIST PARSE | Grossberg and Pearson 2006 (1.12.455, 1.12.398); 2008 (1.12.454) | 2006 or 2008 | partly | yes |
| Item-Order-Rank working memory | Silver et al. 2011 (1.12.404) | 2011 | partly | yes |
| lisTELOS | Silver et al. 2011 (1.12.404) | 2011 | partly | yes |
| ARTPHONE | Grossberg, Boardman and Cohen 1997 (1.12.311) | 1997 | partly | yes |
| PHONET | Boardman et al. 1999 (1.12.585) | 1999 | partly | yes |
| ARTWORD | Grossberg and Myers 1999 (1.12.460) | 1999 | partly | yes |
| cARTWORD | Grossberg and Kazerounian 2011 (1.12.302) | 2011 | partly | yes |
| START | Grossberg and Merrill 1992 (1.12.349); Grossberg and Schmajuk 1989 cited, not in collection | 1992 | partly | yes |
| nSTART | Franklin and Grossberg 2017 (1.12.381) | 2017 | partly | yes |
| iSTART | Grossberg and Seidman (1.12.396; no year printed) | 2006 (catalog) | partly | yes |
| CogEM | Grossberg 2021 (1.12.355), a derivation; 1971 to 1984 papers cited | 2021 | partly | yes |
| READ circuit | Grossberg and Schmajuk 1987 (1.12.369, 1.12.370) | 1987 | partly | yes |
| gated dipole | Grossberg 1972, cited, not in collection | 1972 | not stated | no |
| VITE | Bullock and Grossberg 1988 (1.89.1; also 1.12.363) | 1988 | partly | yes |
| DIRECT | Bullock, Grossberg and Guenther 1992 (1.89.2) | 1992 | partly | yes |
| AVITE, VAM | Gaudiano and Grossberg 1991, cited, not in collection | 1991 | not stated | no |
| AVITEWRITE | Grossberg and Paine 2000, cited, not in collection; tested in 1.12.319 | 2000 | partly (1.12.319) | no |
| ARTSCAN | Fazl, Grossberg and Mingolla (1.12.392) | 2008 (cited as 2009) | partly | yes |
| dARTSCAN | Foley, Grossberg and Mingolla 2012 (1.12.499) | 2012 | partly | yes |
| pARTSCAN | Cao, Grossberg and Markowitz 2011 (1.12.501) | 2011 | partly | yes |
| ARTSCAN Search | Chang, Grossberg and Cao 2014, cited, not in collection | 2014 | not stated | no |
| ARTSCENE | Grossberg and Huang 2008 (1.12.329) | 2008 | partly | yes |
| ARTSTREAM | Grossberg et al. 2004 (1.12.324) | 2004 | partly | yes |
| SPINET | Cohen, Grossberg and Wyse 1995 (1.12.413) | 1995 | partly | yes |
| NormNet | Ames and Grossberg 2008 (1.12.372) | 2008 | partly | yes |
| SOVEREIGN | Gnadt and Grossberg 2007 (1.12.400); 2008 chapter (1.12.328) | 2007, 2008 | partly; not-a-model | yes |
| SOVEREIGN2 | Grossberg 2019 (1.12.341) | 2019 | not-a-model | yes |
| MOTIVATOR | Dranias, Grossberg and Bullock 2007 (1.12.395) | 2007 | partly | yes |
| pART | Grossberg 2018 (1.12.379) | 2018 | not-a-model | yes |
| ChatSOME | Grossberg 2023 (1.12.313) | 2023 | no | yes |
| TELOS | Brown, Bullock and Grossberg 2003 (1.12.388) | 2003 | partly | yes |
| MODE | Grossberg and Pilly 2008 (1.12.332) | 2008 | partly | yes |
| CONFIGR | Carpenter, Gaddam and Mingolla 2007 (1.12.314) | 2007 | partly | yes |
| DIVA | Guenther (1.89.32) | 2006 (catalog) | not-a-model | yes |
| GODIVA | Bohland et al. 2010 (1.89.3) | 2010 | partly | yes |
| GridPlaceMap | not settled; earliest record Pilly and Grossberg 2012 (1.12.357) | 2012 | partly | yes |
| spectral spacing | Gorchetchnikov and Grossberg 2006 (1.12.310) | 2006 | partly | yes |
| CapsNet | Sabour et al. 2017 (1.12.535) | 2017 | partly | yes |
| Cohen-Grossberg model | Cohen and Grossberg 1983 (1.12.272) | 1983 | partly | yes |
| S-TREE | Campos and Carpenter 2001 (1.12.299) | 2001 | partly | yes |
| aFILM | Grossberg and Hong (1.12.383) | 2005 (catalog 2006) | partly | yes |
| LAPART-2 base (LAPART-1) | cited, not in collection | | | no |

## Where two records disagree about the defining paper

- Fuzzy ARTMAP. Carpenter et al. 1992 appears as 1.12.254, titled "Fuzzy ARTMAP: An adaptive resonance architecture for incremental learning of analog maps" and rated no, and as 1.89.35, titled "Fuzzy ARTMAP: A Neural Network Architecture for Incremental Supervised Learning of Analog Multidimensional Maps" and rated partly. Both have five authors and both say they define fuzzy ARTMAP. Their venues differ: the page 1 image of 1.89.35 is the IEEE Transactions on Neural Networks article of September 1992, and the cover sheet of 1.12.254 gives a conference paper of July 1992 (DOI 10.1109/IJCNN.1992.227156). The two are separate publications, though the venue of 1.12.254 is not printed on its pages.
- Fusion ARTMAP. Asfour 1993 appears as 1.89.27 ("An Adaptive Fuzzy Network for Multi-channel Classification", rated not-a-model) and as 1.89.28 ("A Neural Network Architecture for Multi-Channel Data Fusion and Classification", rated no).
- Masking field. Cohen 1986 (1.12.303) says it proposes a shunting masking field. Cohen and Grossberg 1987 (1.12.322), with the title "Masking fields", says it presents the masking field. The 1986 record has a speech-and-language title. The 1987 record carries the name in its title. Kazerounian and Grossberg 2014 (1.12.330) cites both years.
- LIST PARSE. Grossberg and Pearson 2006 (1.12.398 and 1.12.455) and Grossberg and Pearson 2008 (1.12.454) carry the same title and authors. The records give different years, and all three are rated partly.
- pART. Grossberg 2018 (1.12.379) says the paper assembles pART. Grossberg 2021 (1.12.305) says it reassembles earlier models into pART and lists Grossberg 2018 under the builds-on field as a paper it uses, and among the predecessors its equations need. The 2018 record is taken as the definition here, because the 2021 record names it as a predecessor.
- LAMINART. Three records (1.12.461, 1.12.500 and 1.12.528) carry the 2001 review title "Towards a theory of the laminar architecture of cerebral cortex". The 1.12.461 text is a technical report dated 3 December 2001 that says only "Submitted to Cerebral Cortex"; the text does not link it to Raizada and Grossberg 2003. Two records carry the title "Context-Sensitive Binding by the Laminar Circuits of V1 and V2", dated 2000 (1.12.456) and 2001 (1.12.354). Two Grossberg and Raizada records carry the title "Contrast-sensitive perceptual grouping", dated 1999 (1.12.457) and 2000 (1.12.422). The records name different papers as the source of the model, and the entry above lists them. The records do not settle which one defines LAMINART.
- Dates of the same work. The record for Fazl, Grossberg and Mingolla is dated 2008 (1.12.392), and at least nine records cite it as 2009. Grossberg and Myers is dated 1999 in 1.12.460, and at least eight records cite it as 2000, among them 1.12.302 and 1.12.330. Grossberg, Mingolla and Viswanathan is dated 2000 in 1.12.382, and 1.12.384 cites it as 2001. Grossberg and Howe is dated 2002 in 1.12.436, and 1.12.387 cites it as 2003. Cao and Grossberg is dated 2004 in 1.12.387, and 1.12.438 cites a 2005 rate model. SOVEREIGN is dated 2007 in 1.12.400 and 2008 in 1.12.328, with the same authors. LIST PARSE is listed above.
- Duplicate records. VITE (1.89.1 and 1.12.363) and READ (1.12.369 and 1.12.370) each appear twice with the same title and year. Three LAMINART review records (1.12.461, 1.12.500 and 1.12.528) carry the same title. The 1.12.461 catalog entry has a file name as its title and no year; its title and its 2001 date come from the printed text. Two Grossberg and Raizada records (1.12.422 and 1.12.457) carry the same title with the years 2000 and 1999.
- Cao and Grossberg 1.12.387 gives 3D LAMINART as an enhanced model. 1.12.438 names "3D LAMINART (rate, Cao and Grossberg 2005)". That rate model is Cao and Grossberg 2005, held as 1.12.387, the technical report that prints 2004, so the 2004 and 2005 entries are one model.

## Collisions and reuse of one name

- SMART names two models. Grossberg and Versace 2008 (1.12.348) gives a spiking, multi-compartment thalamocortical model. Wu et al. 2023 (1.12.294) gives a self-organizing memory for vision-and-language navigation. The records that name SMART do not all say which one they mean. Deep ARTMAP (1.12.246) names SMART without a gloss.
- START names two models. Grossberg and Merrill 1992 (1.12.349) gives a spectral timing circuit for adaptively timed learning. Petrenko 2024 (1.12.336) gives symbolic tree ART, with DV-START and DDV-START. These share the name and no record links them.
- ART is both the family name and the name of ART 1 in several records. The alias map does not split these, so the count under ART includes records that mean ART 1 or the family in general.
- Fuzzy ART and fuzzy ARTMAP are written with and without a space (FuzzyART, FuzzyARTMAP). The alias map treats each pair as one name.

## Papers the lineages rely on that are not in the collection

These are cited by a record for a defining or extending step and are not in the title list. The lineage entries above say which record cites them.

- Grossberg 1972, the gated dipole. Cited by 24 records, among them 1.12.355 and 1.12.370.
- Grossberg 1971 to 1984, the CogEM papers. Cited by 1.12.355.
- Grossberg and Schmajuk 1989, the reinforcement network that START extends. Cited by eight records, among them 1.12.349.
- Gaudiano and Grossberg 1991, the VAM and AVITE forms. Cited by 18 records, among them 1.89.2 and 1.12.400.
- Grossberg and Paine 2000, AVITEWRITE. Cited by 1.12.319.
- Carpenter, Milenova and Noeske 1998, distributed ARTMAP. Cited by 13 records, among them 1.89.24 and 1.12.263.
- Tan 2004 and Tan and Xiao 2005, FALCON and TD-FALCON. Tan 2004 is cited by 1.89.26, 1.89.29, 1.89.30 and 1.12.391; Tan and Xiao 2005 by 1.89.26.
- Chang, Grossberg and Cao 2014, ARTSCAN Search. Cited by at least four records: 1.12.290, 1.12.313, 1.12.333 and 1.12.351.
- Lin and Segal 1974, the dimensionless memory equations used by ART 1. Cited by 1.89.21.

## Appendix: every named string

The appendix lists every canonical name in the records, generated from the `named_models` fields. Each name carries the tumblers of the records that name it. A name marked with a count of one appears in one record only. Some names also appear in the core table above; the appendix repeats them with every record that names them and assigns no defining paper.

### Names in two or more records

| Name | Records | Years | Tumblers |
| --- | --- | --- | --- |
| ART | 50 | 1986-2025 | 1.12.242, 1.12.245, 1.12.247, 1.12.251, 1.12.253, 1.12.266, 1.12.279, 1.12.282, 1.12.283, 1.12.284, 1.12.287, 1.12.289, 1.12.290, 1.12.301, 1.12.309, 1.12.313, 1.12.320, 1.12.321, 1.12.323, 1.12.324, 1.12.325, 1.12.327, 1.12.330, 1.12.333, 1.12.335, 1.12.343, 1.12.344, 1.12.348, 1.12.349, 1.12.350, 1.12.351, 1.12.358, 1.12.365, 1.12.369, 1.12.373, 1.12.378, 1.12.381, 1.12.390, 1.12.396, 1.12.399, 1.12.407, 1.12.408, 1.12.439, 1.12.460, 1.12.477, 1.12.528, 1.12.585, 1.89.6, 1.89.18, 1.89.20 |
| Fuzzy ARTMAP | 47 | 1991-2025 | 1.12.243, 1.12.244, 1.12.248, 1.12.249, 1.12.250, 1.12.251, 1.12.254, 1.12.259, 1.12.260, 1.12.261, 1.12.265, 1.12.270, 1.12.275, 1.12.290, 1.12.291, 1.12.292, 1.12.309, 1.12.312, 1.12.313, 1.12.314, 1.12.318, 1.12.321, 1.12.325, 1.12.327, 1.12.341, 1.12.347, 1.12.351, 1.12.362, 1.12.372, 1.12.373, 1.12.374, 1.12.375, 1.12.390, 1.12.391, 1.12.392, 1.12.402, 1.89.7, 1.89.11, 1.89.12, 1.89.14, 1.89.15, 1.89.16, 1.89.23, 1.89.24, 1.89.27, 1.89.28, 1.89.35 |
| FACADE | 46 | 1994-2025 | 1.12.281, 1.12.284, 1.12.287, 1.12.290, 1.12.301, 1.12.305, 1.12.307, 1.12.323, 1.12.325, 1.12.327, 1.12.329, 1.12.333, 1.12.334, 1.12.344, 1.12.345, 1.12.353, 1.12.359, 1.12.361, 1.12.365, 1.12.371, 1.12.373, 1.12.379, 1.12.382, 1.12.383, 1.12.384, 1.12.385, 1.12.392, 1.12.397, 1.12.401, 1.12.405, 1.12.406, 1.12.407, 1.12.408, 1.12.414, 1.12.436, 1.12.438, 1.12.448, 1.12.477, 1.12.486, 1.12.487, 1.12.493, 1.12.499, 1.12.524, 1.12.527, 1.12.577, 1.12.588 |
| Fuzzy ART | 45 | 1991-2025 | 1.12.246, 1.12.249, 1.12.250, 1.12.251, 1.12.254, 1.12.258, 1.12.259, 1.12.261, 1.12.268, 1.12.269, 1.12.275, 1.12.283, 1.12.284, 1.12.290, 1.12.291, 1.12.292, 1.12.293, 1.12.295, 1.12.309, 1.12.312, 1.12.318, 1.12.328, 1.12.336, 1.12.341, 1.12.362, 1.12.374, 1.12.375, 1.12.391, 1.12.392, 1.12.400, 1.12.402, 1.12.501, 1.89.6, 1.89.11, 1.89.12, 1.89.13, 1.89.15, 1.89.16, 1.89.23, 1.89.26, 1.89.27, 1.89.28, 1.89.29, 1.89.30, 1.89.35 |
| LAMINART | 39 | 2000-2025 | 1.12.264, 1.12.266, 1.12.281, 1.12.284, 1.12.287, 1.12.298, 1.12.309, 1.12.312, 1.12.320, 1.12.323, 1.12.328, 1.12.333, 1.12.344, 1.12.348, 1.12.351, 1.12.353, 1.12.373, 1.12.378, 1.12.379, 1.12.385, 1.12.387, 1.12.390, 1.12.396, 1.12.398, 1.12.400, 1.12.401, 1.12.405, 1.12.414, 1.12.436, 1.12.437, 1.12.454, 1.12.461, 1.12.476, 1.12.477, 1.12.481, 1.12.500, 1.12.524, 1.12.528, 1.12.576 |
| ARTMAP | 33 | 1991-2025 | 1.12.244, 1.12.245, 1.12.246, 1.12.251, 1.12.253, 1.12.254, 1.12.259, 1.12.260, 1.12.268, 1.12.270, 1.12.271, 1.12.274, 1.12.275, 1.12.277, 1.12.290, 1.12.309, 1.12.312, 1.12.313, 1.12.314, 1.12.315, 1.12.321, 1.12.325, 1.12.327, 1.12.351, 1.12.362, 1.12.390, 1.12.391, 1.89.11, 1.89.23, 1.89.24, 1.89.27, 1.89.28, 1.89.35 |
| ART 1 | 27 | 1987-2025 | 1.12.254, 1.12.258, 1.12.259, 1.12.260, 1.12.268, 1.12.274, 1.12.275, 1.12.277, 1.12.283, 1.12.296, 1.12.312, 1.12.315, 1.12.317, 1.12.325, 1.12.327, 1.12.336, 1.12.358, 1.12.362, 1.12.367, 1.12.390, 1.12.391, 1.89.21, 1.89.22, 1.89.23, 1.89.25, 1.89.28, 1.89.35 |
| BCS | 27 | 1985-2021 | 1.12.253, 1.12.264, 1.12.281, 1.12.287, 1.12.334, 1.12.337, 1.12.345, 1.12.359, 1.12.360, 1.12.383, 1.12.384, 1.12.385, 1.12.392, 1.12.401, 1.12.439, 1.12.442, 1.12.447, 1.12.471, 1.12.472, 1.12.474, 1.12.482, 1.12.484, 1.12.486, 1.12.487, 1.12.491, 1.12.493, 1.12.588 |
| 3D LAMINART | 26 | 2002-2021 | 1.12.282, 1.12.287, 1.12.301, 1.12.305, 1.12.333, 1.12.344, 1.12.345, 1.12.353, 1.12.378, 1.12.359, 1.12.361, 1.12.385, 1.12.387, 1.12.397, 1.12.401, 1.12.406, 1.12.407, 1.12.408, 1.12.414, 1.12.436, 1.12.437, 1.12.438, 1.12.477, 1.12.486, 1.12.524, 1.12.527 |
| masking field | 21 | 1986-2022 | 1.12.301, 1.12.303, 1.12.305, 1.12.316, 1.12.322, 1.12.330, 1.12.335, 1.12.341, 1.12.364, 1.12.367, 1.12.378, 1.12.379, 1.12.394, 1.12.398, 1.12.399, 1.12.400, 1.12.403, 1.12.455, 1.12.460, 1.12.468, 1.89.18 |
| LIST PARSE | 18 | 2006-2022 | 1.12.282, 1.12.287, 1.12.301, 1.12.305, 1.12.316, 1.12.330, 1.12.344, 1.12.373, 1.12.378, 1.12.379, 1.12.390, 1.12.394, 1.12.398, 1.12.403, 1.12.404, 1.12.414, 1.12.454, 1.12.455 |
| FCS | 18 | 1985-2021 | 1.12.253, 1.12.281, 1.12.334, 1.12.337, 1.12.345, 1.12.360, 1.12.383, 1.12.385, 1.12.392, 1.12.401, 1.12.472, 1.12.474, 1.12.482, 1.12.484, 1.12.486, 1.12.487, 1.12.491, 1.12.493 |
| SMART | 17 | 2006-2025 | 1.12.246, 1.12.264, 1.12.294, 1.12.309, 1.12.312, 1.12.320, 1.12.343, 1.12.344, 1.12.348, 1.12.351, 1.12.368, 1.12.373, 1.12.390, 1.12.391, 1.12.405, 1.12.414, 1.12.476 |
| CogEM | 16 | 2006-2025 | 1.12.305, 1.12.308, 1.12.313, 1.12.321, 1.12.328, 1.12.341, 1.12.343, 1.12.355, 1.12.373, 1.12.378, 1.12.379, 1.12.381, 1.12.395, 1.12.396, 1.12.398, 1.12.400 |
| Default ARTMAP | 15 | 2003-2019 | 1.12.244, 1.12.245, 1.12.253, 1.12.257, 1.12.263, 1.12.309, 1.12.312, 1.12.314, 1.12.359, 1.12.375, 1.12.390, 1.12.391, 1.89.15, 1.89.19, 1.89.24 |
| VITE | 15 | 1988-2022 | 1.12.323, 1.12.325, 1.12.327, 1.12.328, 1.12.341, 1.12.363, 1.12.367, 1.12.394, 1.12.398, 1.12.403, 1.12.454, 1.12.455, 1.89.1, 1.89.2, 1.89.34 |
| ART 2 | 13 | 1987-2025 | 1.12.252, 1.12.259, 1.12.260, 1.12.268, 1.12.275, 1.12.276, 1.12.277, 1.12.283, 1.12.296, 1.12.391, 1.89.6, 1.89.22, 1.89.25 |
| ARTSCAN | 13 | 2006-2021 | 1.12.290, 1.12.325, 1.12.329, 1.12.333, 1.12.344, 1.12.351, 1.12.359, 1.12.373, 1.12.392, 1.12.414, 1.12.499, 1.12.501, 1.12.527 |
| 3D FORMOTION | 12 | 2007-2025 | 1.12.285, 1.12.290, 1.12.301, 1.12.313, 1.12.321, 1.12.332, 1.12.344, 1.12.351, 1.12.373, 1.12.376, 1.12.384, 1.12.406 |
| cARTWORD | 12 | 2011-2022 | 1.12.282, 1.12.287, 1.12.301, 1.12.302, 1.12.316, 1.12.330, 1.12.373, 1.12.378, 1.12.390, 1.12.394, 1.12.403, 1.89.38 |
| TELOS | 12 | 2003-2023 | 1.12.305, 1.12.313, 1.12.316, 1.12.351, 1.12.373, 1.12.379, 1.12.388, 1.12.394, 1.12.395, 1.12.404, 1.12.406, 1.89.3 |
| dARTMAP | 11 | 1997-2019 | 1.12.244, 1.12.247, 1.12.257, 1.12.259, 1.12.309, 1.12.312, 1.12.375, 1.12.390, 1.12.391, 1.89.23, 1.89.24 |
| ARTSTREAM | 10 | 1997-2022 | 1.12.311, 1.12.324, 1.12.325, 1.12.327, 1.12.356, 1.12.365, 1.12.372, 1.12.373, 1.12.394, 1.12.403 |
| GridPlaceMap | 10 | 2012-2025 | 1.12.290, 1.12.321, 1.12.325, 1.12.327, 1.12.341, 1.12.351, 1.12.357, 1.12.368, 1.12.373, 1.12.405 |
| START | 10 | 1992-2024 | 1.12.305, 1.12.336, 1.12.341, 1.12.343, 1.12.349, 1.12.373, 1.12.381, 1.12.396, 1.12.398, 1.12.402 |
| ART-EMAP | 10 | 1993-2019 | 1.12.244, 1.12.259, 1.12.309, 1.12.312, 1.12.347, 1.12.362, 1.12.391, 1.89.12, 1.89.23, 1.89.24 |
| ARTWORD | 9 | 1999-2021 | 1.12.302, 1.12.316, 1.12.330, 1.12.356, 1.12.372, 1.12.373, 1.12.389, 1.12.394, 1.12.460 |
| Gaussian ARTMAP | 9 | 1995-2019 | 1.12.244, 1.12.291, 1.12.309, 1.12.312, 1.12.347, 1.12.391, 1.89.11, 1.89.12, 1.89.24 |
| MOTIVATOR | 9 | 2007-2025 | 1.12.305, 1.12.321, 1.12.325, 1.12.327, 1.12.343, 1.12.355, 1.12.373, 1.12.379, 1.12.395 |
| ARTMAP-IC | 9 | 1997-2019 | 1.12.244, 1.12.259, 1.12.309, 1.12.312, 1.12.347, 1.12.391, 1.89.12, 1.89.23, 1.89.24 |
| ARTSCENE | 8 | 2008-2025 | 1.12.290, 1.12.305, 1.12.321, 1.12.329, 1.12.351, 1.12.379, 1.12.408, 1.12.527 |
| lisTELOS | 8 | 2011-2022 | 1.12.305, 1.12.316, 1.12.373, 1.12.379, 1.12.394, 1.12.403, 1.12.404, 1.12.406 |
| ARTSCAN Search | 7 | 2014-2023 | 1.12.290, 1.12.305, 1.12.313, 1.12.333, 1.12.351, 1.12.379, 1.12.527 |
| ARTSCENE Search | 7 | 2013-2025 | 1.12.305, 1.12.321, 1.12.341, 1.12.373, 1.12.379, 1.12.408, 1.12.527 |
| DIVA | 7 | 2006-2023 | 1.12.313, 1.12.325, 1.12.327, 1.12.394, 1.89.3, 1.89.32, 1.89.37 |
| pART | 7 | 2018-2025 | 1.12.301, 1.12.305, 1.12.313, 1.12.321, 1.12.341, 1.12.351, 1.12.379 |
| SpaN | 7 | 2006-2022 | 1.12.316, 1.12.373, 1.12.379, 1.12.394, 1.12.398, 1.12.403, 1.12.454 |
| VAM | 7 | 1992-2021 | 1.12.325, 1.12.327, 1.12.341, 1.12.373, 1.12.394, 1.12.400, 1.89.2 |
| 3D ARTSCAN Search | 5 | 2017-2021 | 1.12.301, 1.12.327, 1.12.333, 1.12.341, 1.12.408 |
| ART 3 | 6 | 1990-2019 | 1.12.275, 1.12.290, 1.12.309, 1.12.312, 1.12.391, 1.89.22 |
| ARTPHONE | 6 | 1997-2021 | 1.12.311, 1.12.356, 1.12.365, 1.12.389, 1.12.394, 1.12.460 |
| dART | 6 | 1997-2019 | 1.12.242, 1.12.259, 1.12.290, 1.12.359, 1.12.391, 1.89.23 |
| DIRECT | 6 | 1992-2023 | 1.12.313, 1.12.325, 1.12.327, 1.12.341, 1.12.394, 1.89.2 |
| FIDO | 6 | 1994-2021 | 1.12.308, 1.12.334, 1.12.353, 1.12.361, 1.12.408, 1.12.487 |
| fusion ART | 6 | 2007-2025 | 1.12.283, 1.12.294, 1.12.391, 1.89.5, 1.89.6, 1.89.29 |
| gated dipole | 7 | 1982-2021 | 1.12.308, 1.12.355, 1.12.366, 1.12.369, 1.12.378, 1.12.396, 1.12.399 |
| Item-and-Order working memory | 7 | 2011-2023 | 1.12.313, 1.12.316, 1.12.330, 1.12.379, 1.12.394, 1.12.403, 1.12.404 |
| nSTART | 6 | 2017-2021 | 1.12.305, 1.12.341, 1.12.343, 1.12.379, 1.12.381, 1.12.390 |
| SOVEREIGN | 6 | 2007-2021 | 1.12.325, 1.12.327, 1.12.328, 1.12.341, 1.12.368, 1.12.400 |
| SPINET | 6 | 1995-2022 | 1.12.324, 1.12.356, 1.12.372, 1.12.394, 1.12.403, 1.12.413 |
| aFILM | 5 | 2015-2021 | 1.12.352, 1.12.383, 1.12.406, 1.12.408, 1.12.527 |
| CRIB | 5 | 2014-2021 | 1.12.290, 1.12.325, 1.12.327, 1.12.341, 1.12.343 |
| dARTEX | 5 | 2007-2021 | 1.12.329, 1.12.351, 1.12.359, 1.12.373, 1.12.390 |
| Item-Order-Rank working memory | 6 | 2011-2023 | 1.12.313, 1.12.341, 1.12.379, 1.12.394, 1.12.403, 1.12.404 |
| pARTSCAN | 5 | 2011-2021 | 1.12.333, 1.12.351, 1.12.373, 1.12.501, 1.12.527 |
| PHONET | 5 | 1999-2021 | 1.12.356, 1.12.389, 1.12.394, 1.12.460, 1.12.585 |
| READ circuit | 5 | 1987-2021 | 1.12.355, 1.12.370, 1.12.378, 1.12.379, 1.12.396 |
| STORE | 5 | 1992-2008 | 1.12.256, 1.12.389, 1.12.398, 1.12.454, 1.12.455 |
| TRACE | 5 | 1997-2016 | 1.12.302, 1.12.311, 1.12.316, 1.12.330, 1.89.38 |
| AlexNet | 4 | 2019-2019 | 1.12.507, 1.12.517, 1.12.521, 1.12.523 |
| Biased ART | 4 | 2009-2014 | 1.12.290, 1.12.309, 1.12.312, 1.12.390 |
| CC loop | 4 | 1985-1987 | 1.12.337, 1.12.339, 1.12.364, 1.12.483 |
| dARTSCAN | 4 | 2012-2021 | 1.12.333, 1.12.351, 1.12.499, 1.12.527 |
| FLETE | 4 | 1991-2021 | 1.12.328, 1.12.394, 1.89.2, 1.89.34 |
| iSTART | 4 | 2019-2021 | 1.12.341, 1.12.343, 1.12.390, 1.12.396 |
| MLP | 4 | 2006-2021 | 1.12.255, 1.12.276, 1.12.293, 1.89.14 |
| NormNet | 4 | 2008-2022 | 1.12.372, 1.12.373, 1.12.394, 1.12.403 |
| shunting on-center off-surround network | 4 | 1976-2021 | 1.12.278, 1.12.303, 1.12.308, 1.12.380 |
| SOS | 4 | 2003-2021 | 1.12.266, 1.12.351, 1.12.392, 1.12.477 |
| SOVEREIGN2 | 4 | 2019-2021 | 1.12.325, 1.12.327, 1.12.341, 1.12.368 |
| TD-FALCON | 4 | 2007-2019 | 1.12.391, 1.89.26, 1.89.29, 1.89.30 |
| ViSTARS | 4 | 2014-2021 | 1.12.285, 1.12.290, 1.12.351, 1.12.376 |
| ART 2-A | 3 | 1995-2019 | 1.12.255, 1.12.268, 1.12.391 |
| ART matching rule | 6 | 2001-2021 | 1.12.285, 1.12.301, 1.12.316, 1.12.351, 1.12.355, 1.12.481 |
| ARTSPEECH | 3 | 2008-2022 | 1.12.372, 1.12.394, 1.12.403 |
| Bayesian ARTMAP | 3 | 2007-2019 | 1.12.391, 1.89.12, 1.89.14 |
| FACADE theory | 3 | 1996-1997 | 1.12.442, 1.12.482, 1.12.491 |
| FAMR | 3 | 2006-2019 | 1.12.391, 1.89.7, 1.89.14 |
| FasArt | 3 | 2001-2019 | 1.12.261, 1.12.391, 1.89.16 |
| FasBack | 3 | 2001-2019 | 1.12.261, 1.12.391, 1.89.16 |
| Fusion ARTMAP | 3 | 1993-2019 | 1.12.391, 1.89.27, 1.89.28 |
| gated dipole field | 4 | 1985-2021 | 1.12.308, 1.12.337, 1.12.360, 1.12.364 |
| Gaussian ART | 3 | 1995-2019 | 1.12.391, 1.89.11, 1.89.13 |
| hGRU | 3 | 2018-2020 | 1.12.522, 1.12.532, 1.12.534 |
| LIGHTSHAFT | 3 | 2007-2021 | 1.12.345, 1.12.361, 1.12.408 |
| MODE | 3 | 2021-2025 | 1.12.313, 1.12.321, 1.12.376 |
| OC filter | 3 | 1985-1987 | 1.12.337, 1.12.339, 1.12.483 |
| PROBART | 4 | 2001-2019 | 1.12.391, 1.89.7, 1.89.12, 1.89.16 |
| ResNet-50 | 3 | 2018-2020 | 1.12.523, 1.12.525, 1.12.532 |
| SACCART | 3 | 2013-2021 | 1.12.351, 1.12.373, 1.12.406 |
| STORE 2 | 3 | 1994-2014 | 1.12.271, 1.12.330, 1.12.400 |
| STORE working memory | 3 | 1999-2008 | 1.12.323, 1.12.328, 1.12.460 |
| TopoART | 3 | 2010-2019 | 1.12.269, 1.12.391, 1.89.15 |
| U-Net | 3 | 2018-2020 | 1.12.522, 1.12.525, 1.12.532 |
| VGG16 | 3 | 2019-2020 | 1.12.517, 1.12.522, 1.12.536 |
| 3D ARTSCAN | 3 | 2015-2021 | 1.12.333, 1.12.351, 1.12.527 |
| Additive Model | 2 | 2021-2025 | 1.12.350, 1.12.405 |
| ARAM | 2 | 2007-2019 | 1.12.391, 1.89.29 |
| ARTEX | 2 | 2007-2008 | 1.12.329, 1.12.359 |
| ARTMAP-FD | 2 | 2000-2000 | 1.12.250, 1.12.347 |
| association field | 2 | 1993-2004 | 1.12.475, 1.12.492 |
| avalanche | 2 | 1987-2021 | 1.12.355, 1.12.399 |
| back propagation | 2 | 1987-2021 | 1.12.350, 1.89.18 |
| BARTMAP | 2 | 2019-2019 | 1.12.295, 1.12.391 |
| BC System | 2 | 1985-1987 | 1.12.339, 1.12.364 |
| BHLAW | 2 | 2004-2021 | 1.12.306, 1.12.352 |
| Biased ARTMAP | 2 | 2009-2019 | 1.12.374, 1.12.391 |
| CapsNet | 2 | 2017-2020 | 1.12.529, 1.12.535 |
| ChatSOME | 2 | 2023-2025 | 1.12.313, 1.12.321 |
| Cohen-Grossberg model | 2 | 1988-2023 | 1.12.289, 1.12.367 |
| competitive queuing | 2 | 1996-2006 | 1.12.455, 1.12.497 |
| ConvART | 2 | 2023-2025 | 1.12.277, 1.12.283 |
| DDV-START | 2 | 2024-2024 | 1.12.336, 1.12.402 |
| DDVFA | 2 | 2019-2024 | 1.12.391, 1.12.402 |
| DV-START | 2 | 2024-2024 | 1.12.336, 1.12.402 |
| Ellias-Grossberg oscillator | 2 | 1997-1997 | 1.12.410, 1.12.411 |
| EM-ART | 2 | 2012-2023 | 1.12.294, 1.89.5 |
| ESpaN | 2 | 2021-2022 | 1.12.394, 1.12.403 |
| FALCON | 2 | 2007-2008 | 1.89.29, 1.89.30 |
| FC System | 2 | 1985-1987 | 1.12.339, 1.12.364 |
| fGRU | 2 | 2020-2020 | 1.12.522, 1.12.525 |
| FIART | 2 | 2017-2025 | 1.12.274, 1.12.283 |
| FORMOTION | 2 | 2007-2008 | 1.12.328, 1.12.400 |
| GART | 2 | 2008-2019 | 1.12.391, 1.89.13 |
| Gram-ART | 2 | 2024-2024 | 1.12.336, 1.12.402 |
| GRU | 2 | 2018-2020 | 1.12.525, 1.12.532 |
| HMM | 2 | 2012-2015 | 1.89.5, 1.89.6 |
| iCVI-ARTMAP | 2 | 2020-2025 | 1.12.283, 1.12.318 |
| item-order-rank working memory | 2 | 2015-2025 | 1.12.321, 1.89.38 |
| jTRACE | 2 | 2011-2015 | 1.12.302, 1.89.38 |
| k-means | 2 | 2010-2025 | 1.12.269, 1.12.358 |
| Kalman filter | 2 | 2013-2020 | 1.12.393, 1.12.534 |
| LAPART | 2 | 2019-2023 | 1.12.277, 1.12.391 |
| Map Field | 2 | 1991-2023 | 1.12.313, 1.12.315 |
| MERGE | 2 | 2011-2014 | 1.12.302, 1.12.330 |
| Motion BCS | 2 | 2000-2021 | 1.12.376, 1.12.382 |
| one-class SVM | 2 | 2023-2025 | 1.12.277, 1.12.300 |
| ORS | 3 | 1987-1997 | 1.12.337, 1.12.487, 1.12.491 |
| outstar | 2 | 1980-1987 | 1.12.380, 1.12.399 |
| PFAM | 2 | 2006-2019 | 1.12.391, 1.89.7 |
| Primacy Model | 2 | 1998-2018 | 1.12.379, 1.12.498 |
| PUP | 2 | 1988-1988 | 1.12.363, 1.12.367 |
| R-FALCON | 2 | 2008-2019 | 1.12.391, 1.89.30 |
| RBF | 2 | 2000-2013 | 1.12.347, 1.89.14 |
| READ I | 2 | 1987-1987 | 1.12.369, 1.12.370 |
| READ II | 2 | 1987-1987 | 1.12.369, 1.12.370 |
| READ III | 2 | 1987-1987 | 1.12.369, 1.12.370 |
| ResNet-152 | 2 | 2018-2020 | 1.12.525, 1.12.532 |
| ResNet-18 | 2 | 2018-2020 | 1.12.525, 1.12.532 |
| SAC-SPEM | 2 | 2018-2019 | 1.12.341, 1.12.406 |
| Shunting Model | 2 | 2021-2025 | 1.12.350, 1.12.405 |
| Simplified FuzzyARTMAP | 2 | 2024-2024 | 1.12.336, 1.12.402 |
| Spatial Object Search | 2 | 2007-2021 | 1.12.333, 1.12.344 |
| Spectral Spacing | 2 | 2013-2021 | 1.12.368, 1.12.373 |
| spectral timing | 2 | 2008-2021 | 1.12.328, 1.12.343 |
| STARS | 2 | 2014-2021 | 1.12.285, 1.12.290 |
| TopoART-R | 2 | 2011-2019 | 1.12.391, 1.89.15 |
| VITE+ | 2 | 1988-1988 | 1.12.363, 1.89.1 |

### Names in one record

Each line gives the name and the one tumbler that names it. The name is the canonical form after the alias map; the raw spelling is in the record.

- 2D LAMINART (1.12.397)
- 3D LAMINART of Grossberg and Howe (1.12.387)
- 3D LAMNART (1.12.501)
- 3D sLAMINART (1.12.438)
- A-SOINN (1.12.293)
- absolute-to-relative disparity model (1.12.524)
- Action-oriented predictive processing (1.12.393)
- ADALINE (1.12.350)
- Adaptation Level System (1.12.378)
- adaptive filter (1.12.399)
- adaptive resonance associative map (1.12.251)
- Adaptive Resonance Associative Map (1.12.268)
- adaptive resonance network (1.12.286)
- Adaptive Resonance Theory (ART) module embedding (1.12.322)
- adaptive resonance (the locked F(1)-F(2) state in STM) (1.12.380)
- additive expectation model (1.12.286)
- additive model (1.12.367)
- additive threshold alternative (1.12.278)
- Affective Balance Theory (1.12.321)
- amorphous circuit (1.12.562)
- anchoring model (1.12.567)
- Anderson and Movshon channel model (1.12.577)
- anisotropic diffusion (1.12.563)
- AppART (1.89.14)
- Apriori-style association rules (1.12.263)
- ArboART (1.12.391)
- arousal system (1.89.17)
- ART 3 medium-term memory (1.12.374)
- ART expectancy match and reset (1.12.370)
- ART model of hippocampal amnesia (1.12.365)
- ART top-down expectation (1.12.398)
- ART top-down matching (1.12.382)
- ART module (1.12.288)
- ART2/EKF (1.12.276)
- ART_ab (1.89.28)
- Articulatory Loop Model (1.12.498)
- ARTMAP fusion system (1.12.263)
- ARTMAP Information Fusion (1.12.390)
- ARTMAP information fusion system (1.12.257)
- ARTMAP-DS (1.12.249)
- ARTSTORE (1.12.271)
- ARTtree (1.12.391)
- attentional and orienting subsystems (1.12.366)
- attentional normalization model (1.12.510)
- attentional system (1.89.17)
- Attribute Model (1.12.498)
- autoencoder (1.12.300)
- avalanche network (1.12.405)
- AVITE (1.89.2)
- aVITE (1.12.373)
- AVITEWRITE (1.12.319)
- B (1.12.519)
- B-F (1.12.519)
- B-K (1.12.519)
- BAM hybrid network (1.89.20)
- BAR (1.12.391)
- BaseNets (1.12.521)
- Bayesian ART (1.12.391)
- Bayesian ARTMAP for regression (1.89.14)
- Bayesian classifier (1.12.317)
- BC/FC systems (1.12.483)
- BCS/FCS model with a corticogeniculate loop (1.12.472)
- BDCN (1.12.522)
- beat oscillator (1.12.403)
- BHCAW (1.12.408)
- BHCAW rule (1.12.383)
- BHLAW rule (1.12.406)
- BiARTMAP (1.12.251)
- biased competition model (1.12.573)
- bidirectional associative memory (1.12.367)
- Bidirectional associative memory (1.12.268)
- binocular percept (1.12.360)
- binocular shunting network (1.12.577)
- binomial release model (1.12.515)
- biochemically derived variant of the spectral timing model (1.12.409)
- bipole cell network (1.12.494)
- bipole filter of Grossberg and Mingolla (1.12.490)
- bipole grouping model (1.12.298)
- BL (1.12.519)
- blob gradient model of Edwards et al (1995), as adapted in Figure 3 (1.12.558)
- BLT (1.12.519)
- BLT network (1.12.517)
- Boltzmann machine (1.12.367)
- Boosted ARTMAP (1.12.391)
- Bouma model (1.12.508)
- Boundary Contour (BC) System (1.12.469)
- boundary web (1.12.483)
- Bowtie kernel (1.12.479)
- BP learner (1.89.26)
- BP-Q (1.89.30)
- BP-Q learner (1.89.29)
- BPART (1.12.277)
- BQ-FALCON (1.89.30)
- Brain-Score (1.12.521)
- Brain-State-in-a-Box (1.12.350)
- brain-state-in-a-box (1.12.367)
- BS-FALCON (1.89.30)
- BT (1.12.519)
- BU-CNN (1.12.525)
- BYOL (1.12.293)
- CAEA (1.12.279)
- Caianiello model (1.12.350)
- Canny edge detector (1.12.563)
- canonical microcircuit (1.12.504)
- Cao and Grossberg (2005) circuit (1.12.576)
- Capsule Nets with recurrent routing (1.12.534)
- Capsule network (1.12.508)
- Carpenter generalized Hodgkin-Huxley model (1.12.405)
- Cartesian spatial coordinate hypothesis (1.12.331)
- CasCor (1.89.15)
- CIM (1.12.279)
- CINNIC (1.12.488)
- CLASSER (1.12.253)
- CLEARS (1.12.309)
- CLIP (1.12.294)
- Cluster Euclidean (1.12.275)
- Cluster Unidirectional (1.12.275)
- CNN (1.12.274)
- CNN baseline (1.12.288)
- CNN classifier (1.12.508)
- CNN-LSTM encoder-decoder (1.12.533)
- co-circularity (osculating circle) curve model (1.12.475)
- Cogan (1987) two-channel model (1.12.577)
- cognitive gradient climbing (CGC) model (1.12.267)
- Coherent Infomax (1.12.393)
- colinear model (1.12.475)
- competitive group system (1.12.326)
- competitive system (1.12.272)
- Complementary Computing (1.12.282)
- composite model (Appendix C) (1.12.331)
- Computational map (1.12.268)
- Concept Hierarchy Memory Model (1.12.268)
- conductance-based node model with subtractive inhibition (1.12.489)
- CONFIGR (1.12.314)
- CONFIGR 2++ (1.12.314)
- context-modulated avalanche (1.12.399)
- Continuous SDM (1.89.8)
- Contreras-Vidal and Schultz (1997) ART2-based striosome model, compared (1.12.412)
- ConvART II (1.12.277)
- cooperative-competitive network (1.12.272)
- cooperative-competitive (CC) loop (1.12.401)
- CORnet (1.12.523)
- CORnet-S (1.12.521)
- Cortical BCS model (1.12.440)
- cortically-based salient contour network (1.12.480)
- corticogeniculate brightness model (1.12.365)
- cosine tuning model (1.12.273)
- Counterpropagation network (1.12.268)
- current-based node model with divisive inhibition (1.12.489)
- current-based node model with subtractive inhibition (1.12.489)
- Curtis and Rule vector sum (1.12.577)
- data-based laminar circuit (1.12.562)
- Dayan (2001) augmented TD model (1.12.395)
- DD-PPO (1.12.294)
- de Weert and Levelt centroid model (1.12.577)
- Deco and Rolls (2005) serial reversal model (1.12.395)
- Deep ARTMAP (1.12.246)
- Deep Learning (1.12.350)
- Deep Textures (1.12.507)
- DeepART (1.12.402)
- DeepRC (1.89.9)
- degree-controlled circuit (1.12.562)
- Dell spreading-activation model (1.12.497)
- Dense associative memory (1.89.8)
- DenseNet (1.12.534)
- dFasArt (1.12.261)
- DFCCR (1.12.402)
- dipole (1.12.326)
- dipole field (1.12.339)
- direct NDP (1.89.30)
- DISC (1.12.537)
- DISCOV (1.89.19)
- disparity energy model, modified and extended (1.12.436)
- distance-dependent spiking ring (1.12.530)
- DODOG (1.12.400)
- DSC-Nets (1.12.295)
- dual AND gating (1.12.262)
- dual OR gating (1.12.262)
- E-infinity Finsler-type limit functional (1.12.565)
- E0 Plateau-type limit functional (1.12.565)
- EBGM (1.89.20)
- Egner et al. (2010) fusiform face area model (1.12.393)
- Ehrenstein neon-spreading account (1.12.360)
- EI system (1.12.473)
- Eigen-Schuster hypercycle (1.12.272)
- elastic weight consolidation (1.12.277)
- Ellias-Grossberg fast-slow oscillator (1.12.494)
- Ellipsoid ART (1.12.391)
- Ellipsoid ARTMAP (1.12.391)
- EGART (1.12.391)
- EMAP (1.12.362)
- embedding field (1.12.399)
- Embedding Fields (1.89.17)
- Engel autocorrelation model (1.12.577)
- ensemble semi-supervised ART (1.12.283)
- episodic memory model (1.89.6)
- Epitomes (1.12.507)
- ERG (1.12.400)
- E(f,Gamma) segmentation functional (1.12.565)
- ESOINN (1.12.269)
- EWKM (1.12.295)
- exemplar model (1.12.247)
- Exact ART (1.12.391)
- Extended SpaN (1.12.346)
- Extended unified ART (1.12.391)
- FALCON-AE (1.89.26)
- FALCON-DA (1.89.26)
- Fazl-type 2D ARTSCAN (1.12.333)
- FCN (1.12.532)
- Feature Contour (FC) System (1.12.469)
- Feature Model (1.12.498)
- feature-adaptive ART (1.12.258)
- feedforward on-center off-surround network (1.12.326)
- ffCNN (1.12.529)
- FGKM (1.12.295)
- spectral timing mechanism (Fiala et al., 1996; simplified in the paper) (1.12.412)
- FIART1 (1.12.274)
- FIART2 (1.12.274)
- FIART3 (1.12.274)
- sequential product model (1.12.566)
- FIR-MLP (1.12.276)
- FIRE process (1.12.364)
- first-order network (1.12.516)
- FLMP (1.12.311)
- formotion (1.12.323)
- Formotion BCS (1.12.382)
- Formotion model of Grossberg, Mingolla and Viswanathan (1.12.384)
- four-channel quadruped gait oscillator (1.12.410)
- Fourier model (1.12.507)
- FOVEATE (1.12.343)
- Free-energy principle (1.12.393)
- Frey and Sears (1978) cusp model (1.12.366)
- dARTEX (1.12.359)
- Default ARTMAP 2 (1.12.329)
- fuzzy accurate-updating symmetric ART (1.12.283)
- Fuzzy ARAM (1.12.268)
- Fuzzy ART-GL (1.12.391)
- Fuzzy Min-Max (1.12.391)
- G-wave (1.12.321)
- G3 (1.12.410)
- Gab+ARTMAP (1.12.260)
- Gabor filter bank (1.12.260)
- Gabor wavelet extractor (1.12.258)
- gamma-Net (1.12.522)
- gammatone filter bank (1.12.413)
- GAP-RBF (1.89.13)
- gated dipole microcircuit (1.12.264)
- gated multipole (1.12.400)
- Gated Pacemaker (1.12.343)
- Gaussian averaging head (1.89.9)
- Gaussian scale-space (1.12.563)
- generalised predictive coding (1.12.504)
- interneuron and transmitter-gated network (1.12.272)
- generalized predictive coding (1.12.509)
- Gerstner et al. (1999) STDP rule (1.12.262)
- GGAP-RBF (1.89.13)
- GH-EXIN (1.12.279)
- GHF-ART (1.12.391)
- GHNG (1.12.279)
- Gierer-Meinhardt reaction-diffusion model (1.12.308)
- Gilbert (1983) cat laminar circuit, as adapted (1.12.558)
- Gilpin-Ayala model (1.12.272)
- global spiking circuit (1.12.530)
- GNG (1.12.279)
- GO gait generator (1.12.411)
- GO gating (1.12.400)
- GODIVA (1.89.3)
- Gorchetchnikov and Grossberg 2007 one-dimensional grid-to-place SOM (1.12.368)
- Gorchetchnikov and Hasselmo (2005) granule and interneuron cell model (1.12.310 uses it; the paper is not in the collection)
- Gorchetchnikov-Hasselmo local STDP rule (1.12.262)
- Gove, Grossberg and Mingolla 1995 Kanizsa simulations (1.12.352)
- Gove, Grossberg and Mingolla (1995) model, used (1.12.458)
- Gowaty and Hubbell Switch Point Theorem (SPT) and mean lifetime number of mates (MLNM) (1.12.393)
- GPT-3 (1.12.294)
- GramART (1.12.391)
- Gregson recursive model (1.12.577)
- GRIDSmap (1.12.368)
- GRNN (1.89.13)
- GRNNFA (1.89.13)
- Grossberg and McLoughlin stereo model (1.12.436)
- Grossberg and Mingolla 1987 grouping simulations (1.12.352)
- Grossberg and Raizada 2000 model (1.12.481)
- Grossberg and Raizada (2000) model (1.12.354)
- Grossberg and Schmajuk (1989) reinforcement network (1.12.349)
- Grossberg and Somers (1991) synchronization model (1.12.298)
- Grossberg and Swaminathan (2003) slanted-surface model (1.12.477)
- Grossberg and Todorovic 1988 macrocircuit (1.12.401)
- Grossberg and Todorovic (1988) brightness model (1.12.493)
- Grossberg and Williamson 2001 developmental model (1.12.481)
- Grossberg and Williamson (2001) developmental model (1.12.287)
- growing cell structures (1.89.11)
- GRU-2L (1.12.532)
- H-BARTMAP (1.12.391)
- H-CNN (1.12.525)
- Haeusler and Maass (2007) microcircuit (1.12.504)
- HART-J (1.12.391)
- HART-S (1.12.391)
- Hartley and Houghton connectionist short-term memory for nonwords (1.12.497)
- Hartline-Ratliff limulus equation (1.12.272)
- Hartline-Ratliff-Miller model (1.12.367)
- Hartline-Ratliff-Miller recurrent inhibition (1.12.350)
- HCAEA (1.12.279)
- head-muscle interface (1.89.1)
- heading model (1.12.285)
- HeadMoVVes (1.12.368)
- Helmholtz Machine (1.12.393)
- Heuer and Britten (2002) normalization model (1.12.510)
- HFTCA (1.12.279)
- hGRU-BN (1.12.532)
- hierarchical Bayesian inference (1.12.512)
- hierarchical predictive coding model (1.12.574)
- Hierarchical Sparse Selection (1.12.507)
- highway networks (1.12.532)
- HMAX (1.12.501)
- HMI (1.12.367)
- Hodgkin-Huxley model (1.12.405)
- Hopfield layer (1.89.9)
- Hopfield network (1.89.8)
- HopfieldLayer (1.89.9)
- HopfieldPooling (1.89.9)
- Houk, Adams and Barto (1995) direct-indirect pathway model, compared (1.12.412)
- HTM (1.12.520)
- HTM network (1.12.516)
- HTM neuron (1.12.516)
- HTM sensorimotor inference network (1.12.518)
- Hypersphere ART (1.12.391)
- Hypersphere ARTMAP (1.12.391)
- IAM (1.12.311)
- IamNN (1.12.521)
- ideal observer (1.12.478)
- IGART (1.12.391)
- Inception-v3 (1.12.523)
- Inception-v4 (1.12.523)
- information fusion system (1.12.312)
- iNI-ARTMAP (1.12.318)
- injection-site leakage model (1.12.475)
- instar (1.12.399)
- interactive activation model (1.89.18)
- interneuron-mediated spiking circuit (1.12.530)
- intrinsic image models (1.12.567)
- Irtel weighted-eye model (1.12.577)
- item and list model (1.89.18)
- item-order-rank working memory (1.12.321)
- Item-and-Order-Rank working memory (1.12.403)
- Item-Order-Rank (IOR) working memory (1.12.316)
- joint-angle coordinate hypothesis (1.12.331)
- K-nearest neighbor (K-NN) with L1 and L2 metrics (1.12.248)
- K-NN (1.12.243)
- ARAM (Adaptive Resonance Associative Map) (1.12.268)
- kernel density estimation (1.89.12)
- KInNeSS (1.12.348)
- kNN (1.12.347)
- Kohonen self-organizing map (1.12.350)
- Krotov and Hopfield (2016; 2018), compared (1.89.9)
- Ladder Network (1.12.533)
- Laminar Computing models (1.12.282)
- Laminart (1.12.536)
- Laminart model (1.12.508)
- LAMINART variant (1.12.507)
- LAPART-1 (1.12.317)
- LAPART-2 (1.12.317)
- Latent semantic analysis (1.89.36)
- lattice Ising energy E0* (1.12.565)
- Potjans-Diesmann layered cortical microcircuit (1.12.531)
- LBG (1.12.269)
- Legge quadratic summation (1.12.577)
- Lehky neural network (1.12.577)
- Levelt weighted sum (1.12.577)
- Levenshtein distance (1.89.5)
- Lexical decision explanation (Grossberg and Stone 1986) (1.12.394)
- linear/energy model with divisive normalization (1.12.556)
- LPART (1.12.293)
- LSTM (1.12.525)
- LTM (1.89.5)
- LTM invariance principle (1.12.399)
- LUC (1.12.250)
- Mackintosh (1975) model (1.12.366)
- MacLeod preprocessing (1.12.577)
- MADALINE (1.12.350)
- Mandler (1980) familiarity model (1.12.335)
- Markov-chain factorization of areas (1.12.512)
- Markram short-term synapse model (1.12.562)
- masking field module (1.12.297)
- SONNET 1 combined with the masking field (1.12.468)
- match tracking (1.12.290)
- MAVIN (1.12.355)
- May and Leonard three-species voting system (1.12.272)
- McCulloch-Pitts model (1.12.367)
- McCulloch-Pitts threshold system (1.12.350)
- McLoughlin and Grossberg stereo model (1.12.436)
- McLoughlin (1995) model (1.12.371)
- Memory-Prediction Framework (1.12.520)
- memristor-based ART (1.12.283)
- Merge ART (1.12.391)
- Mingolla, Ross and Grossberg 1999 SAR processing (1.12.352)
- minimal developmental tuning model (1.12.278)
- minimal gated unit (1.12.522)
- minimum snap model (1.12.319)
- minimum-distance classifier (1.12.258)
- minimum-jerk model (1.89.1)
- MOC filter and MOCC loop (1.12.487)
- Model A (1.12.513)
- Model B (1.12.513)
- Model C (1.12.513)
- Modern continuous Hopfield network (1.89.8)
- Modern Hopfield network (1.89.9)
- Modified Gaussian ART (1.89.13)
- Modified PROBART (1.12.391)
- modified neupy ART1 implementation (1.12.358)
- monocular and binocular filling-in domains (1.12.493)
- monocular brightness and color (1.12.360)
- monocular preprocessing (1.12.360)
- Motion Boundary Contour System (1.12.332)
- MOTION DECISION (1.12.332)
- Motor Plant (1.12.400)
- MPART (1.12.293)
- MRAN (1.89.13)
- MST navigation and tracking models (1.12.323)
- MT- (1.12.250)
- muARTMAP (1.12.391)
- nearest neighbour (1.89.11)
- Neural Fusion (1.89.19)
- neural STM and LTM model (1.12.326)
- normalized half-squared model (1.12.556)
- NRP combined system (1.12.536)
- nu-SVR (1.89.15)
- OART (1.12.300)
- OART+Sigma (1.12.300)
- ODD kernel model (1.12.479)
- on-cell off-cell dipole field (1.12.380)
- optimal association-field model (1.12.478)
- OR System (1.12.339)
- orientation network (1.12.473)
- OSELM (1.89.13)
- Page's localist learning module (1.12.242)
- PAN (1.12.277)
- Parametric UMAP (1.12.293)
- particle filtering with belief propagation (1.12.512)
- PCA eigenfaces (1.12.255)
- PConvART II (1.12.277)
- Pearce and Hall model (1.12.366)
- Perceptron (1.12.350)
- Perturbation Model (1.12.498)
- physical retinex machine (1.12.566)
- Popart model (1.12.508)
- Popcode model (1.12.508)
- Portilla and Simoncelli single-region texture model (1.12.507)
- position-threshold-slope map (1.12.310)
- postsynaptic gating (1.12.262)
- postsynaptic shunt expectation model (1.12.286)
- predictive estimator module (1.12.574)
- Predictive Routing (1.12.513)
- PredNet (1.12.533)
- PredNet L0 (1.12.533)
- PredNet Lall (1.12.533)
- presynaptic autoreceptor competition (1.12.367)
- presynaptic gating (1.12.262)
- presynaptic shunt expectation model (1.12.286)
- procedural fusion ART network (1.89.6)
- prototype model (1.12.247)
- PUP circuit (1.89.1)
- pursuit model (1.12.285)
- push-pull opponent learning (1.12.367)
- Q-FALCON (1.89.30)
- Quadratic neuron ART (1.12.391)
- quenching threshold competition (1.12.399)
- ramping feedforward B models (1.12.517)
- RAN (1.89.13)
- RANEKF (1.89.13)
- Rao and Ballard predictive coding network (1.12.393)
- Rao and Ballard predictive coding scheme (1.12.509)
- rate-based shunting recurrent network (1.12.530)
- RBF network (1.12.255)
- RCN (1.12.534)
- recurrent CNN (1.12.529)
- recurrent convolutional neural network (1.12.519)
- recurrent on-center off-surround network (1.12.326)
- relaxed functional E_n over Cacciopoli partitions (1.12.565)
- ResART (1.12.277)
- ResConvART II (1.12.277)
- Rescorla-Wagner (1.12.395)
- Rescorla-Wagner model (1.12.366)
- ResNet (1.12.534)
- ResNet-101 (1.12.523)
- retina model (1.12.536)
- retinex (1.12.566)
- Reward Expectation Filter (1.12.379)
- Riesenhuber and Poggio hierarchical model (1.12.575)
- right helicoid texture model (1.12.475)
- rule-plus-exceptions model (1.12.247)
- Roitman and Shadlen (2002) RT model (1.12.332)
- Rumelhart and Zipser competitive learning rule (1.89.18)
- S system (1.12.473)
- S-FALCON (1.89.30)
- S-TREE (1.12.299)
- S-TREE1 (1.12.299)
- S-TREE2 (1.12.299)
- SA-ART (1.12.295)
- saccade-pursuit model (1.12.285)
- saliency model (1.12.536)
- Savoy model (1.12.371)
- Schroedinger form (1.12.577)
- sea urchin pseudopod-adhesion model (1.12.326)
- segmentation model (1.12.536)
- SegNet (1.12.532)
- self-supervised ART (1.12.290)
- Self-Supervised ARTMAP (1.12.375), also named as Self-supervised ARTMAP in 1.12.390
- Self-supervised ARTMAP (1.12.390), also named as Self-Supervised ARTMAP in 1.12.375
- Sensory-Drive Heterarchy (1.12.400)
- sequential product model (1.12.566)
- Shipp et al. template (1.12.509)
- SHORTLIST (1.12.302)
- shoulder-centred coordinate hypothesis (1.12.331)
- shunting cooperative-competitive network (1.12.367)
- shunting neural network (1.12.272)
- Shunting on-center off-surround network (1.12.350), also named in 1.12.278, 1.12.303, 1.12.308 and 1.12.380
- SIFT (1.12.274)
- sign-constrained linear readout (1.12.562)
- simple-cell model of Neumann, Pessoa and Hansen, used in simplified form (1.12.490)
- Simplified ARTMAP (1.12.246)
- Simplified DDV-STARTMAP (1.12.336)
- Simplified DV-STARTMAP (1.12.336)
- Simplified STARTMAP (1.12.336)
- single Gaussian estimation (1.89.12)
- sLAMINART (1.12.476)
- slime mold cell-motion model (1.12.326)
- SM-ART (1.12.294)
- small-world control circuit (1.12.562)
- SOFM (1.12.269)
- SOINN (1.12.269)
- Solomon and Corbit opponent-process model (1.12.369)
- SONNET 1 (1.12.468)
- SOON (1.12.265)
- SOS model (1.12.491)
- Sparse Deep Predictive Coding (1.12.526)
- Sparse distributed memory (1.89.8)
- Spatial Number Network (1.12.346)
- Spatial Object Search model (1.12.414)
- spectral spacing model (1.12.310)
- Spectral Timing model (1.12.396), also named as spectral timing model in 1.12.403
- spectral timing model (1.12.403), also named as Spectral Timing model in 1.12.396
- SPEM (1.12.341)
- Spiking GridPlaceMap (1.12.368)
- Spoerer et al. confidence-threshold RNN (1.12.534)
- spring-to-endpoint model as foil (1.89.1)
- SSARTMAP (1.12.391)
- SSC (1.12.295)
- Stacknet (1.12.317)
- Start-End Model (1.12.498)
- stochastic completion field (1.12.568)
- STORE 0 (1.12.271)
- STORE 1 (1.12.271)
- STORE 2A (1.12.271)
- STORE 2B (1.12.271)
- STORE 2C (1.12.271)
- STORE 3 (1.12.271)
- Sugie neural network (1.12.577)
- sustained-transient auditory filter (1.89.31)
- Sutton and Barto model (1.12.366)
- SVR (1.89.13)
- Symmetric Fusion ARTMAP (1.89.27)
- TD+H-CNN (1.12.525)
- TD-CNN (1.12.525)
- temporal context model (1.89.6)
- temporal restricted Boltzmann machine (1.89.6)
- temporal-difference models, compared (1.12.412)
- Texture model (1.12.508)
- Texture Tiling Model (1.12.507)
- TISK (1.12.330)
- TODAM (1.12.498)
- TopoART a (1.12.269)
- TopoART b (1.12.269)
- TopoART-C (1.12.391)
- transmitter dipole rebound model (1.12.286)
- Tree-CNN (1.12.277)
- TRR (1.12.295)
- two-channel CPG model (1.12.411)
- two-layer softmax C1 variant (1.12.575)
- two-level model of V1 local circuitry (1.12.558)
- two-point system (1.12.473)
- Two-sweep scheme (1.12.534)
- Underwood and Freund model (1.12.335)
- Unified ART (1.12.391)
- Universal Hopfield Network (1.89.8)
- V1/V2 laminar model (1.12.354)
- Usher and McClelland (2001) leaky competing accumulator (comparator) (1.12.332)
- Validity index-based vigilance fuzzy ART (1.12.391)
- variable-rate speech categorization model (1.12.323)
- Vector Associate Map (1.12.290)
- vector associative map (1.12.365), also named as Vector Associative Map in 1.12.320
- Vector Associative Map (1.12.320), also named as vector associative map in 1.12.365
- VGG-S (1.12.523)
- VITE match-tracking circuit (1.12.315)
- VITEWRITE (1.89.2)
- Volterra-Lotka system (1.12.272)
- Volterra-Lotka, Gilpin-Ayala and Eigen-Schuster equations (1.12.367)
- Wagner and Rescorla extension (1.12.366)
- Wagner model (1.12.366)
- What-and-Where system (1.12.347)
- Wilson and Cowan network with end-stopped fields (1.12.507)
- Wimmer et al. 2015 recurrent network (E1, E2, D1, D2) (1.12.570)
- wrapped-Gaussian connection noise model (1.12.475)
- YOLOv10 (1.12.402)
- Yost and Hill lateral-inhibition pitch model (1.12.413)
- Zeiler and Fergus network (1.12.523)
- Zhaoping V1 recurrent model (1.12.507)
