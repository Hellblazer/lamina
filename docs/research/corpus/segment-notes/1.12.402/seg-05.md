# Segment 5 of 10: PDF pages 73-90 (printed pp. 58-75)

## Scope

PDF pages 73-90 (printed pp. 58-75) of "Lifelong Machine Learning With Adaptive Resonance Theory" (tumbler 1.12.402).

Pages 73-77 (printed 58-62) are the end of the book's bibliography. Pages 78-90 (printed 63-75) open the second paper in the volume, "II. Lifelong Context Recognition via Deep Feature Clustering with Adaptive Resonance Theory", by Petrenko, Brna, Aguilar-Simon and Wunsch (Missouri S&T and Teledyne Scientific). The paper's method is a context-recognition component for a lifelong-learning drone agent. It takes features from a middle layer of YOLOv10, averages them over the image, normalises and squashes them, then clusters them with Distributed Dual-Vigilance FuzzyART (DDVFA) plus a Simplified FuzzyARTMAP label map, so that one model can learn online from labelled and unlabelled samples. Pages 78-90 contain the abstract, introduction, background, method and Algorithm 4. The results section is not on these pages.

Section headings as printed:
- Bibliography, printed 58-62 (PDF 73-77), no heading.
- II. Lifelong Context Recognition via Deep Feature Clustering with Adaptive Resonance Theory (title and author block), printed 63 (PDF 78).
- Abstract, printed 63 (PDF 78).
- 1. Introduction, printed 64-67 (PDF 79-82).
- 2. Background, printed 67-68 (PDF 82-83).
- 3. Method, printed 69 (PDF 84).
- 3.1. Experimental Setup, printed 69-70 (PDF 84-85).
- 3.2. Feature Extractor, printed 71-72 (PDF 86-87).
- 3.3. DDVFA, printed 72-74 (PDF 87-89).
- 3.4. Context Recognition Algorithm Design, printed 74 (PDF 89).
- Algorithm 4, printed 75 (PDF 90).

## Content by section

**Bibliography (PDF 73-77, printed 58-62).** Confirmed as bibliography by the page images. It covers the book's references in alphabetical order, from Chen and Liu (2018) through Yelugam et al. (2023). Items relevant to this part include Cohen and Grossberg (1983), Grossberg (1980, 1988, 2013, 2019), Grossberg and Huang (2009, ARTSCENE), Grossberg and Versace (2008), Kasuba (1993, Simplified FuzzyARTMAP), Kudithipudi et al. (2022, biological underpinnings of lifelong learning), Park and Kim (2016, deep ART), Petrenko and Wunsch (2022a,b, adaptiveresonance.jl and clustervalidityindices.jl), Petrenko et al. (2023, lifelong context recognition via online deep feature clustering, with DOI 10.36227/techrxiv.23653737.v1), Subagdja and Tan (2008, 2012, ifalcon), Tan (1995, 1997), Xu and Wunsch (2009, Clustering), and Yelugam et al. (2020, 2023, topobartmap and topological biclustering ARTMAP). Several entries are non-ART domain references (precision medicine, UniProt, OMIM, HPO, Iris, UCI datasets) that belong to other parts of the book. The bibliography is printed on five pages and includes the paper's own cited works, but no number is given for each entry.

**II. Context recognition paper, title and abstract (PDF 78-79, printed 63-64).** The authors, affiliations and email addresses are printed on p. 63. The abstract says that context recognition is an open-ended problem for lifelong learning agents. The paper proposes an algorithm that clusters deep-extracted features with dual-vigilance ART. It claims online incremental learning in supervised, semi-supervised and unsupervised scenarios, shown in a computer-vision setting for an embodied agent. Keywords: lifelong machine learning, context recognition, deep feature clustering.

**1. Introduction (PDF 79-82, printed 64-67).** Context recognition is argued to be an L2 problem in its own right. The paper says a dedicated context component should trigger modulation of other components (context-dependent access and processing of stored knowledge, and changes to learning dynamics). Chen and Liu (2018) are cited for L2 characteristics, and Kudithipudi et al. (2022) for sequential tasks. The stated requirements are continual, online, incremental and unsupervised learning. Three contributions are listed on p. 66-67: (1) a lifelong context-recognition problem and a way to learn new contexts incrementally; (2) a lightweight algorithm for continual, online, incremental and one-shot learning in an embodied agent; (3) multimodal learning through an ART-based supervisory component on top of the unsupervised DDVFA, switching between supervised and unsupervised modes depending on whether a sample has a label. The text says Table 2 summarises the algorithm, and it cites YOLOv10 (Redmon et al. 2016; Redmon and Farhadi 2018; Wang et al. 2024) as the feature extractor.

**2. Background (PDF 82-83, printed 67-68).** Catastrophic forgetting is cited to French (1999), Goodfellow et al. (2015a), Kemker et al. (2018) and Ramasesh et al. (2020). The mitigations cited are elastic weight consolidation, replay and deep neurogenesis (Draelos et al. 2016; Kirkpatrick et al. 2017; van de Ven et al. 2020), and the paper says these do not address the underlying causes. Prior context-use work is cited: Nascimento et al. (2018), Silver and Poirier (2007), Sodhani et al. (2021) and Daram et al. (2019, neuromodulation of common weights). Image-gist work is cited: Friedman (1979), Torralba and Oliva (2001), Grossberg and Huang (2009, ARTSCENE), and Brna et al. (2019). The paper states that its features come from a deep network rather than hand-crafted textures, and that the method needs no pre-defined segmentation.

**3. Method (PDF 84-85, printed 69-70).** Section 3 opens with the experimental setup and no equations.

**3.1 Experimental setup (PDF 84-85).** The L2 agent is a drone performing object recognition in an urban scene. Imagery comes from the Microsoft AirSim simulator (Shah et al. 2018). Each scene has an intersection with civil-asset clusters, captured in a sequence of orbits. Three asset categories are used: DOT (stop signs, street lights), EMA (police vehicles, fire trucks) and PR (people, bicycles, park benches). Each category has a morning and a dusk variant, which gives six contexts: DOTM, DOTD, EMAM, EMAD, PRM and PRD. Figure 1 shows examples. The text states that each task is one continuous orbit at a fixed capture rate. Test blocks are separate intersections with different asset arrangements and counts. Images are 608 x 608 pixels. Table 1 gives the counts.

**3.2 Feature extractor (PDF 86-87).** Features come from the middle layers of YOLOv10 (small variant, YOLO10s), pre-trained on COCO (Lin et al. 2014). The text says the features are taken from the activations of a late convolution layer, and the classification and localisation outputs are ignored. The text cites Wang et al. (2020) for CSPDarknet53 and Wang et al. (2024) and Terven et al. (2023) for the wider YOLO family. The stated reason for choosing YOLO10s is a balance of size and accuracy. Accuracy is not the goal here: the paper wants the features aggregated for context recognition.

**3.3 DDVFA (PDF 87-89).** This subsection describes ART in prose. ART is attributed to Grossberg (1980, 2013). The vigilance parameter is written as rho in (0,1), which is a threshold of agreement between a sample and the expectations for each category. The text names the Field 2 (F2) layer and cites Park and Kim (2016) for multilayer ART. It mentions Incremental Cluster Validity Indices (da Silva et al. 2022a,b; Petrenko and Wunsch 2022b; Yelugam et al. 2020, 2023). It cites Xu and Wunsch (2009) for the binary restriction of ART1, and Carpenter et al. (1991) for the complement-coding requirement of FuzzyART. DDVFA is Distributed Dual-Vigilance FuzzyART (Brito da Silva et al. 2020), an improvement on Dual-Vigilance FuzzyART (Brito da Silva et al. 2019b). Each category is a FuzzyART node. There are two vigilance parameters, one global and one for the F2 node modules. The text says DDVFA is more robust to input order than earlier models. The modification in this paper adds a Simplified ARTMAP (Kasuba 1993) over the global F2 nodes, so that integer labels map to categories. When labels are unavailable, global nodes keep their existing labels. When labels are available, new global categories get a unique label ID from an internal label map (page 74). No DDVFA equation is printed on these pages. The paper defers to Brito da Silva et al. (2020) for the algorithm.

**3.4 Context recognition algorithm design (PDF 89).** The design is multimodal clustering of deep features from YOLOv10, summarised in Table 2. The paper states the intuition that a regularised multi-object classifier reports which object-class features are present, and that the aggregate gives context cues. DDVFA is chosen for online, stable, lifelong clustering with both supervised and unsupervised modes. The text also says DDVFA is limited to O(n log n) time, where n is the number of internal category weights, because of an internal sort.

**Algorithm 4 (PDF 90, printed 75).** The procedure is named "Incremental deep feature clustering context recognition algorithm". Its inputs are RGB images X in R^{3 x w x h x n} and optional supervisory labels Z(X) in N^n. Its output is context labels Y in N^n. Its hyperparameters are w, h, n and c (sigmoid squashing scale). For each image it runs six steps: YOLOv10 features at layer 103; mean over axes [2,3]; Z-score from precomputed statistics; c times sigmoid; complement coding and clustering with DDVFA using z = Z(x) as the supervisory label; output of the label Y.

## Architecture and mechanisms

- Feature extractor: YOLOv10 (small, YOLO10s), layer index 103, activations of a late convolution layer (p. 72, p. 90).
- Feature pooling: mean over the spatial axes, giving a 128-dimensional vector (Table 2, p. 74; Algorithm 4 step 3, p. 90).
- Normalisation: Z-score with precomputed statistics; the source of the statistics is not stated (Table 2, Algorithm 4 step 4).
- Squashing: scaled sigmoid c * sigma(x), with output in [0,1] per dimension (Table 2, Algorithm 4 step 5).
- Clustering: DDVFA (distributed dual-vigilance FuzzyART) with complement coding, one global vigilance and per-F2-module vigilance (p. 73, p. 90).
- Supervised mapping: Simplified FuzzyARTMAP (Kasuba 1993) from category nodes to integer labels, plus an internal label map so global node labels persist when supervised labels return (pp. 73-74, Table 2 last row).
- Mode switch: supervised when the sample has a label, unsupervised otherwise, decided per sample (p. 66-67).

## Equations

Only Algorithm 4 steps and inline mathematical expressions appear on these pages. No equation has a number in the printed text. Algorithm 4 steps are recorded here as displayed assignments, numbered by their line in the algorithm.

| Label as printed | What it defines | Equation as transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| Algorithm 4, header | Inputs and output | Data: X in R^{3 x w x h x n}, optional Z(X) in N^n; Result: Y in N^n | w, h, n: image width, height, sample count | 90 |
| Algorithm 4, line 2 | YOLOv10 feature extraction | x <- YOLOv10(x, layer = 103) | x: RGB image; layer: index 103 | 90 |
| Algorithm 4, line 3 | Spatial average | x <- mean(x, axis = [2, 3]) | axis: image width and height | 90 |
| Algorithm 4, line 4 | Standardisation | x <- Z-Score(x) | precomputed statistics | 90 |
| Algorithm 4, line 5 | Sigmoid squashing | x <- c * sigma(x) | c: sigmoid scale; sigma: sigmoid | 90 |
| Algorithm 4, line 6 | Complement coding and clustering | Y <- DDVFA(x, z = Z(x)), with a "+" superscript over the arrow (complement-coded input) | Y: label; z: supervisory label | 90 |
| p. 73 inline | Vigilance range | rho in (0,1) | rho: vigilance | 88 |
| p. 73 inline | Feature space of the context model | R^{3 x 608 x 608}, R^{128 x 608 x 608}, R^{128}, N(0,1), [0,1]_{128}, N (Table 2, rows 1-7) | input and feature dimensions | 89 |
| p. 74 inline | Complexity bound | O(n log n), n = number of internal category weights | n | 89 |

No displayed or numbered equation is printed for DDVFA, FuzzyART, or Simplified FuzzyARTMAP on these pages. Their update and match rules are cited to Brito da Silva et al. (2019b, 2020) and Kasuba (1993) and are not transcribed here.

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| Image size | 608 x 608 | pixels | 86, 89 | Section 3.1; Table 2 |
| Image channels | 3 | RGB | 89 | Table 2 |
| Feature channels | 128 | features | 89 | Table 2; Algorithm 4 |
| Layer index | 103 | layer number | 90 | Algorithm 4 line 2 |
| Sigmoid scale | c | not given | 90 | Algorithm 4 line 5 |
| Vigilance | rho in (0,1) | range only | 88 | Section 3.3 |
| Sample count, train | 1813 total (337, 349, 296, 270, 280, 281) | samples | 86 | Table 1 |
| Sample count, test | 1816 total (348, 321, 279, 276, 309, 283) | samples | 86 | Table 1 |
| Sample count, all | 3629 total (685, 670, 575, 546, 589, 564) | samples | 86 | Table 1 |

Table 1 (p. 86), as printed: DOTD 337 / 348 / 685; DOTM 349 / 321 / 670; EMAD 296 / 279 / 575; EMAM 270 / 276 / 546; PRD 280 / 309 / 589; PRM 281 / 283 / 564; Sums 1813 / 1816 / 3629. Columns are Train, Test, Total.

Table 2 (p. 89), as printed: AirSim RGB images R^{3x608x608}; Feature extractor R^{128x608x608}; Feature-wise averaging R^{128}; Z-score transform R^{128} ~ N(0,1); Scaled sigmoid R^{128} in [0,1]_{128}; DDVFA N; Supervised cluster-label mapping N.

The text gives no value for the sigmoid scale c, for the DDVFA vigilance values, or for the Z-score statistics. The number of clusters is not given on these pages.

## Figures and tables

- Figure 1 (p. 85): sample AirSim renderings of DOT, EMA and PR assets, morning and dusk. Simulated imagery, a schematic of the data source.
- Table 1 (p. 86): sample counts per task. Data (counts of simulated samples).
- Table 2 (p. 89): algorithm stages and data dimensionality. Schematic.
- Algorithm 4 (p. 90): pseudo-code for the incremental context-recognition procedure. Schematic.

## Simulations

The only data source on these pages is the AirSim simulator (Shah et al. 2018). The protocol is a sequence of orbits over an intersection for each category and lighting variant, with a fixed capture rate and 608 x 608 frames. Train and test blocks are separate intersections. No results are reported on pages 73-90. The results of the simulation runs must be in a later segment.

## Claims, predictions, limits

Stated by the authors on these pages:
- Context recognition is necessary for an effective L2 system (p. 65).
- The algorithm supports continual, online, incremental and one-shot learning in an embodied agent, in supervised, semi-supervised and unsupervised settings (pp. 64, 66-67).
- Features from a pre-trained detection network remove the need for hand-crafted features, and the algorithm is better suited to an embodied L2 agent because it needs no pre-defined segmentation (p. 68).
- DDVFA is fast, O(n log n) (p. 74).
- The paper does not aim to maximise YOLO detection mAP (p. 72).
- Context recognition for L2 aiding remains sparse in the literature (p. 68).

Limits stated by the authors on these pages: the YOLO network was not chosen for maximum detection accuracy. The feature pipeline and the clustering are described without new equations for the DDVFA itself.

## Relations

- Builds on: DDVFA (Brito da Silva et al. 2020) and its predecessor Dual-Vigilance FuzzyART (Brito da Silva et al. 2019b); elementary ART algorithm notation (Brito da Silva et al. 2019a); Simplified FuzzyARTMAP (Kasuba 1993); FuzzyART (Carpenter et al. 1991); ART1 (Xu and Wunsch 2009).
- Feature source: YOLOv10 (Wang et al. 2024; Wang et al. 2020; Redmon et al. 2016; Redmon and Farhadi 2018; Terven et al. 2023).
- Contrasts with: replay, elastic weight consolidation and deep neurogenesis (Draelos et al. 2016; Kirkpatrick et al. 2017; van de Ven et al. 2020) (p. 67).
- Context use in other L2 systems: Nascimento et al. (2018), Silver and Poirier (2007), Sodhani et al. (2021), Daram et al. (2019) (p. 67-68).
- Image gist: ARTSCENE, Grossberg and Huang (2009); Torralba and Oliva (2001); Friedman (1979) (p. 68).
- Related context-recognition work by the same group: Brna et al. (2019) (object recognition from altitude changes), Petrenko et al. (2023), Petrenko and Wunsch (2022a,b).
- Multi-layer ART: Park and Kim (2016) (p. 73).
- Simulator: Shah et al. (2018), AirSim.

## Forward and backward references

- The DDVFA match, reset and update rules are defined in the cited literature, Brito da Silva et al. (2020). They are not printed in this paper's pages 73-90, and the cited work is not in this segment.
- Section 3.3 cites Grossberg (1980, 2013) for the ART vigilance and F2 concepts. The book's own ART chapters, in other segments, cover those concepts; the segment does not check them.
- Table 2 and Algorithm 4 use symbols c, sigma, Z(x) and DDVFA. Their meaning is given in prose on pp. 73-75 and in the Table 2 caption on p. 74.
- Equation numbering: no numbered equations on these pages. Any cross-reference to a numbered equation in later pages must be checked in the next segment.
- The later parts of the paper are said to depend on: the DDVFA clustering of normalised deep features (Table 2), the supervised label map (p. 74), and the dataset of six contexts (Table 1). The later results are said to report context recognition accuracy, which is not on these pages.

## Uncertain

- Section numbers after 3.4 are not printed on pages 73-90, so the paper's later sections are not identified here.
- The sigmoid scale c, the DDVFA vigilance values and the cluster count are not given on these pages, so they are not recorded as parameters.
- Several paragraphs in the printed text have missing spaces at line ends ("Chen and Liu Chen and Liu (2018)"); this is a text-layer artefact of the PDF and is not an editorial fix.

## Page log

page_view: PDF p. 73 — bibliography, printed 58 (Chen and Liu to Grossberg 2019)
page_view: PDF p. 74 — bibliography, printed 59 (Grossberg 2021 to Keller et al. 1992)
page_view: PDF p. 75 — bibliography, printed 60 (Keshava Prasad et al. to Petrenko 2023 Ap6yc/oar)
page_view: PDF p. 76 — bibliography, printed 61 (Petrenko et al. 2023 to Tan 1997)
page_view: PDF p. 77 — bibliography, printed 62 (UniProt 2023 to Yelugam et al. 2023; end of bibliography)
page_view: PDF p. 78 — printed 63, title and author block of paper II, and start of the abstract
page_view: PDF p. 79 — printed 64, abstract end, keywords, 1. Introduction start
page_view: PDF p. 80 — printed 65, Introduction on L2 agents, Chen and Liu, system-level approach
page_view: PDF p. 81 — printed 66, Introduction, contributions 1 and 2
page_view: PDF p. 82 — printed 67, contribution 3, summary, start of 2. Background
page_view: PDF p. 83 — printed 68, Background on catastrophic forgetting and context-use work
page_view: PDF p. 84 — printed 69, 3. Method and 3.1 Experimental Setup
page_view: PDF p. 85 — printed 70, Figure 1 (six-panel AirSim imagery)
page_view: PDF p. 86 — printed 71, Table 1 (sample counts), 3.2 Feature Extractor start
page_view: PDF p. 87 — printed 72, 3.2 end, 3.3 DDVFA start
page_view: PDF p. 88 — printed 73, 3.3 DDVFA, vigilance, DDVFA, FuzzyART
page_view: PDF p. 89 — printed 74, Table 2 (pipeline dimensions), 3.4 design
page_view: PDF p. 90 — printed 75, Algorithm 4 (pseudo-code)

## Segment check

Counted on the segment's pages: 5 numbered assignment lines in Algorithm 4 (lines 2 to 6) and its header (Data and Result signatures). No numbered equations in the text. Displayed parameter tables: Table 1 (p. 86, 6 task rows and Sums) and Table 2 (p. 89, 7 rows). Figures: Figure 1 (p. 85, six panels), Algorithm 4 (p. 90). Inline parameters: rho in (0,1) (p. 73), O(n log n) (p. 74), 608 x 608 (p. 85-86), 128 features, 3 channels. Printed headings: II title, Abstract, 1, 2, 3, 3.1 to 3.4, Algorithm 4, all present.

Added: Algorithm 4 header row (Data and Result signatures, p. 90), which the note had omitted.

Corrected:
- Bibliography: "Carpenter, Kasuba (1993, ...)" to "Kasuba (1993, ...)". Carpenter is not an author of that entry.
- Bibliography: "Wunsch and Xu (2009, Clustering)" to "Xu and Wunsch (2009, Clustering)". The book lists Xu, R. first.
- Algorithm 4 line 6: the "+" superscript over the assignment arrow was missing; added.
- Table 2 scaled sigmoid: "[0,1]^{128}" to "[0,1]_{128}", the printed form (subscript). Changed in both the equations table and the Table 2 transcription.

Checked against the page images (16 items): Algorithm 4 lines 2 to 6 (5 rows, term by term: layer 103, axis [2,3], Z-Score, c times sigma, complement-coded DDVFA with z = Z(x)); Table 1 rows DOTD, PRM and Sums (3 rows of values, totals and column sums verified); Table 2 rows Scaled Sigmoid and Z-Score (2); inline rho in (0,1) on p. 73; Figure 1 six-panel layout and labels (1); O(n log n) on p. 74 (1); the Kasuba (1993) simplified ARTMAP reference on p. 73 (1); the Xu and Wunsch (2009) ART1 citation on p. 73 (1). No further corrections were needed in these items.

Not checked on the image: the full bibliography entries on pp. 73-77 and Sections 1 to 2 prose beyond the spot checks; the text layer matched the images where checked.
