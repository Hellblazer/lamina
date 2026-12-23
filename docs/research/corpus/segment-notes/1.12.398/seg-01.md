## Scope

Segment 1 of 6, PDF pages 1 to 17 (printed page numbers are PDF page minus 1; PDF 1 is the title page). Grossberg and Pearson, "Laminar Cortical Dynamics of Cognitive and Motor Working Memory, Sequence Learning and Performance: Toward a Unified Theory of How the Cerebral Cortex Works", Boston University technical report CAS/CNS TR-08-002, submitted April 2006.

Printed headings in this segment, with PDF pages: Abstract (p.2); 1. Introduction (p.3); 2. Modeling Background (p.8); 2.1 Categorizing Individual Items: Persistence, Priming, and Attention (p.8 to p.9); 2.2 Motivationally Salient Item Categories and Adaptively Timed Delay Activity (p.9 to p.11); 2.3 Working Memory Stores Temporal Order of Item Category Lists using Spatial Activity Gradients (p.11 to p.13); 2.4 Working Memory Enables Stable List Learning and Memory (p.14 to p.15); 2.5 Stable Learning Implies Primacy, Recency, and Bowed Activation Gradients (p.16 to p.17); 2.6 Stable Learning Implies the Magical Numbers Four and Seven (p.17). Table 1 is on p.7; Table 2 is on p.7 to p.8. The segment ends partway through 2.6, which continues in segment 2.

This part introduces the LIST PARSE model as a unified account of sequential working memory. The authors argue that one laminar circuit design, varied across areas, stores event sequences in working memory, chunks them into list categories by learning, and reads them out at volitional rates. It reviews the phenomena the model is meant to cover (serial and free recall, sensory-motor imitation in monkeys), the ART, CogEM and START background, and the Item and Order working memory theory that LIST PARSE extends. No simulation result or data fit appears on these pages. The text states that the model simulates those data and points to later sections.

## Content by section

Abstract (p.2). Claims that LIST PARSE unifies cognitive data (immediate serial recall, free recall), monkey prefrontal data (sequential imitation and planned performance), and the anatomy. Proposes that layers 6 and 4 store event sequences, layer 2/3 unitizes them into list chunks, and the basal ganglia control the read-out rate. Says these circuits are variants of the laminar visual circuits used earlier to explain vision.

1. Introduction (p.3 to p.5). Motivates working memory for event sequences. Lists what the article integrates: human cognitive data, monkey sensory-motor data, laminar anatomy, non-laminar models and laminar visual models. Proposes the Laminar Computing idea that layers 6-4 filter and store items and layers 2/3 group them (p.4). Predicts that superficial layers of lateral prefrontal cortex group by sequential order, where visual superficial layers group by colinearity (p.5). The section outline is on p.8.

2. Modeling Background (p.8). LIST PARSE builds on three earlier contributions: categorization of items, motivated attention to items, and storage and sequential performance of item sequences. Only the third is modeled in the article.

2.1 (p.8 to p.9). Items are categories formed at a sensory cortex stage. Sequences are recoded into temporally evolving spatial patterns in prefrontal working memory. Adaptive Resonance Theory (ART) explains item and list category learning through bottom-up learning, top-down expectation, match and reset. In LIST PARSE, bottom-up learning is list-category learning (X_i to C_j) and top-down read-out is C_j to Y_i (p.9).

2.2 (p.9 to p.11). CogEM model (Grossberg 1971, 1982, 2000; Grossberg and Levine 1987; Grossberg and Seidman 2006): temporal cortex item categories activate the amygdala through conditioned reinforcer learning, and the amygdala gives incentive motivation to orbitofrontal cells. Figure 3 is the CogEM schematic (p.10). START (Grossberg and Merrill 1992, 1996; Grossberg and Schmajuk 1989; Grossberg and Seidman 2006) adds adaptively timed delay activity in the dentate-CA3 region (p.11). The text reviews delay-period prefrontal activity (Curtis and D'Esposito 2004 and many others) and narrows "working memory" to the simultaneous storage of event order.

2.3 (p.11 to p.13). Item and Order working memory: sequence order is coded by the relative activity of content-addressable cells, with the largest activity rehearsed first (Grossberg 1978a, 1978b). Figure 4 (p.12) shows the general framework: sequential inputs, item-and-order storage, winner-take-all selection, rehearsal wave, and specific inhibitory feedback. The text assigns localizations (ventrolateral PFC for non-spatial, principal sulcus for spatial, dorsolateral PFC and pre-SMA/SMA for motor) and reviews lesion and aphasia evidence (Goodglass and Kaplan 2001; Petrides 2005; Barbas 2000) on p.13.

2.4 (p.14 to p.15). Stable list learning. The temporal chunking problem is stated with the example MYSELF, MY, SELF, ELF (p.14). A masking field is the proposed remedy; it favours longer lists up to a maximum length (Cohen and Grossberg 1986, 1987; Grossberg 1978a; Grossberg and Myers 2000). The laminar version is layer C_j (p.15, Figure 2). The LTM Invariance Principle and the Normalization Rule stop superset chunks from erasing subset chunks; the text says Section 2.5 explains how they are realized (p.15). Learned top-down expectations give list priming and fluent recall (Grossberg, Boardman and Cohen 1997; Grossberg and Myers 2000). Rehearsal wave, inhibition of return by output-contingent self-inhibition, and recurrent normalization are described on p.15.

2.5 (p.16 to p.17). Stable learning implies three gradients. Primacy: first stored item largest. Recency: last stored item largest. Bowed: first and last items largest. Under constant attention the stored pattern is one of three gradient types (proofs cited to Bradski, Carpenter and Grossberg 1992, 1994; Grossberg 1978a, 1978b). As more items are stored, a primacy gradient becomes a bowed one. The text cites Farrell and Lewandowsky (2004) for a primacy gradient with suppression of recalled items, and cites Jones, Farrand, Stuart and Morris (1995), Agam, Bullock and Sekuler (2005), Agam, Galperin, Gold and Sekuler (2006), and Averbeck, Chafee, Crowe and Georgopoulos (2002, 2003a, 2003b) as experimental support (p.17).

2.6 (p.17). The bow gives a conceptual explanation of the immediate memory span of 7 plus or minus 2 (Miller 1956). Relative activity links to probability of recall (Murdock 1962). Transposition errors follow from similar activity levels under noise. Von Restorff effects follow from attention varying across items (Grossberg 1978a, 1978b; Von Restorff 1933; Hunt and Lamb 2001). The text separates the immediate memory span (IMS, Miller 1956) from the transient memory span (TMS, Grossberg 1978a), the longest list a working memory can store as a primacy gradient without LTM support.

## Architecture and mechanisms

Stages and cell types named on these pages, with pages:

- Item categories in sensory and temporal cortex, and the item inputs I_i (Fig. 2, p.5; text p.8).
- Cognitive working memory X_i and Y_i, the temporal-to-spatial recoding stage (Fig. 2, p.5; text p.9).
- List categories C_j, the laminar masking field in layer 2/3 (Fig. 2, p.5; text p.15). Bottom-up learning X_i to C_j, top-down read-out C_j to Y_i (text p.9).
- Motor working memory S_i and F_i, with the VITE trajectory generator P_i, D_i, T_i (Fig. 2, p.5).
- Rehearsal timing: A, B and R cells, and the rehearsal wave V_m (Fig. 2, p.5; text p.15).
- Variable-rate volitional control: G, D_a G and D_b G cells above the VITE trajectory generator (Fig. 2, p.5). The figure labels these; the text on these pages does not define them. Figure 2 also draws a V_c cell below the cognitive working memory, with dashed (inhibitory) arrows to two small cells at the X_i level, and two item inputs I_a and I_b (Fig. 2, p.5); the text does not define V_c.
- Output-contingent self-inhibition (inhibition of return) and recurrent normalization (p.15).
- CogEM: temporal cortex, amygdala, orbitofrontal cortex, drive input (Fig. 3, p.10).
- START: dentate-CA3 adaptively timed delay learning feeding orbitofrontal cortex (p.11).
- Item and Order (STORE) framework: sequential inputs, item-and-order storage, winner-take-all selection, rehearsal wave (Fig. 4, p.12).
- Anatomical localizations: MGN/A1/A2, LGN/V1/V2/V3, BA22/IPL, FG/TEO/TE, MT/MST/PPC, VLPFC, principal sulcus, DLPFC, pre-SMA/SMA/SEF, PMd/PMv, AI, FEF, M1, BA5, basal ganglia, cerebellum, OFC (Fig. 1, p.3; text p.13).

## Equations

There are no numbered or displayed equations on PDF pages 1 to 17. The text refers to Appendix equations (2) and (3) (p.9), (5) (p.9 and p.15), (9) and (14) (p.15), and (18) (p.15). The Appendix is later in the document. Equation table rows: 0.

## Parameters

No constant is given a value on pages 1 to 17, and no parameter table appears. Count: 0.

## Figures and tables

- Figure 1 (schematic, p.3; caption p.4): LIST PARSE regional localizations. Schematic.
- Figure 2 (circuit diagram, p.5; caption p.6): LIST PARSE circuit with fixed and modifiable connections across layers 2/3, 4 and 5/6. Schematic.
- Figure 3 (a) and (b) (p.10; caption p.11): CogEM schematic and its anatomical interpretation, redrawn from Barbas (2005). Schematic.
- Figure 4 (p.12): Item and Order framework with rehearsal wave and winner-take-all selection, adapted from Grossberg (1978b). Schematic.
- Table 1 (p.7): serial and free recall phenomena LIST PARSE accounts for quantitatively (bowing, error types, word and list length, temporal limits). Literature summary, not data reported by the authors.
- Table 2 (p.7 to p.8): phenomena accounted for qualitatively (attention, grouping, presentation variability, phonemic similarity, non-word lexicality, frequency, distracter protocols, modality). Literature summary.

Figures: 4. Tables: 2 (not data).

## Simulations

None reported on these pages. The text says LIST PARSE "quantitatively simulates" serial and free recall data and monkey data (p.2, p.6, p.8). It cites the figures and tables but gives no protocol, inputs or results here. Simulation count: 0.

## Claims, predictions, limits

- Layers 6 and 4 of lateral prefrontal cortex store event sequences; layers 2/3 chunk them by sequential order (p.2, p.4).
- The authors hypothesize that non-spatial working memory is in ventrolateral PFC, spatial in the principal sulcus, and motor in dorsolateral PFC and pre-SMA/SMA (p.13).
- A bowed gradient in long lists gives a mechanistic reason for the span limit of about 7 items (p.16 to p.17).
- All working memories are proposed to share one circuit design (p.4, p.6, p.14, p.17).
- The authors say the model does not explain all effects in the fields it unifies (p.8).

## Relations

Builds on or extends: ART (Carpenter and Grossberg 1991, 1993; Grossberg 1978a, 1980, 1999a; Bradski and Grossberg 1995; Grossberg and Merrill 1996; Grossberg and Versace 2006); CogEM (Grossberg 1971, 1982, 2000; Grossberg and Levine 1987; Grossberg and Seidman 2006); START (Grossberg and Merrill 1992, 1996; Grossberg and Schmajuk 1989); Item and Order / STORE (Bradski, Carpenter and Grossberg 1992, 1994; Grossberg 1978a, 1978b); masking fields (Cohen and Grossberg 1986, 1987; Grossberg and Myers 2000); laminar visual models (Grossberg 1984; Grossberg and Mingolla 1985; Grossberg, Mingolla and Ross 1997).

Contrasts with: the Atkinson and Shiffrin (1968, 1971) slot model, which the authors call a "radical break" from the Item and Order approach (p.14). Cognitive models of free and serial recall are said to explain only one of the two (p.5).

Compares with other ordinal and working memory models: Boardman and Bullock 1991; Houghton and Hartley 1996; Page and Norris 1998; Rhodes et al. 2004 (p.16). Interactive activation and competitive models (McClelland and Rumelhart 1981; Rumelhart and McClelland 1982; Rumelhart and Zipser 1986; Usher and McClelland 2001) are reinterpreted laminarly (p.14).

## Forward and backward references

- Appendix equations (2), (3), (5), (9), (14) and (18) define the cognitive working memory (X, Y), top-down read-out (C to Y), list categories (C), self-inhibition and the rehearsal wave (V_m). The equations are not in this segment, and the Appendix is later in the document. I did not locate the equation text in full_text while writing this note.
- Section 4 (qualitative model processes), Section 4.1.4 (masking field, cited on p.14) and Section 5 (simulations) are later in the text.
- Section 6 (conjunctive coding of item, order and list position) is cited on p.8 and in the Figure 3 caption (p.11).
- Section 2.5 is said to realize the LTM Invariance Principle and Normalization Rule (p.15). Section 2.1 is cited on p.14 for list categories.
- Supplementary Material, Sections 1 and 2, gives the process localizations (cited on p.9 and p.14).
- Later parts depend, per the text, on this segment's list-category and read-out mechanism (Section 4) and on the Item and Order gradients (Section 2.5 to 2.6, continued in segment 2).

## Page log

page_view: p. 1 — title page, authors, affiliations, technical report number, submission date, keywords, funding footnotes. No figures.
page_view: p. 2 — abstract. Text only.
page_view: p. 3 — section 1 Introduction, first part, and the Figure 1 schematic with regional localizations.
page_view: p. 4 — Figure 1 caption with abbreviation list; Introduction continued (Laminar Computing, layers 6-4 and 2/3).
page_view: p. 5 — Introduction continued; Figure 2 circuit diagram (schematic) with the connection key; prose on LIST PARSE predictions.
page_view: p. 6 — Figure 2 caption; prose on cognitive phenomena and prediction of free and serial recall.
page_view: p. 7 — Tables 1 and 2 (phenomena lists).
page_view: p. 8 — distracter protocols, modality effects, sensory-motor data prose, section outline, section 2 and 2.1 start.
page_view: p. 9 — section 2.1 continued (ART, list categories and read-out); 2.2 CogEM start.
page_view: p. 10 — Figure 3 (a) and (b) schematics; CogEM prose.
page_view: p. 11 — Figure 3 caption; START; delay-period activity; section 2.3 start.
page_view: p. 12 — Figure 4 schematic and caption; item-and-order storage prose.
page_view: p. 13 — section 2.3 continued: prefrontal localizations, lesion and aphasia evidence.
page_view: p. 14 — section 2.4 start; temporal chunking problem; Atkinson and Shiffrin contrast; masking field.
page_view: p. 15 — section 2.4 continued: LTM invariance, normalization rule, priming, rehearsal, inhibition of return, recurrent normalization.
page_view: p. 16 — section 2.5 primacy, recency and bowed gradients; model comparisons (Boardman and Bullock, Houghton and Hartley, Page and Norris, Rhodes et al.).
page_view: p. 17 — section 2.5 continued (Farrell and Lewandowsky quote; Jones et al. 1995; Agam et al. 2005, 2006; Averbeck et al. 2002, 2003a, 2003b) and section 2.6 (immediate memory span, Miller 1956; Von Restorff; IMS and TMS). Text only.

Bibliography: none on PDF pages 1 to 17.

## Segment check

Counted on PDF pages 1 to 17: displayed or numbered equations 0; parameter tables 0; tables 2 (Table 1 p.7, Table 2 p.7 to p.8); figures 4 (Figures 1 to 4, p.3, p.5, p.10, p.12); printed section headings 8 (Abstract, 1, 2, 2.1 to 2.6), all listed in Scope. Page log has one line for each page 1 to 17; no page was missing, so none was added. Pages 5 and 6 were rendered and viewed (pdftoppm -r 200).

Added: V_c and the item inputs I_a and I_b in Figure 2 (p.5), which the Architecture list did not name.

Corrected: the simulation citation in Simulations, "(p.3, p.5, p.7)" to "(p.2, p.6, p.8)". The "quantitatively simulates" sentences are on PDF p.2 (abstract), p.6 (Intro, phenomena) and p.8 (sensory-motor data).

Checked against the page image, Figure 2 (p.5) and caption (p.6): all cell labels P_i, D_i, T_i, D_aG, G, D_bG, V_m, A, B, R, S_i, F_i, C_j, X_i, Y_i, I_a, I_b and the 2/3, 4, 5/6 layer labels match the note except the V_c addition above; the caption wording and the fixed/modifiable/inhibitory key match. Also checked against the text layer: Figure 1, 3 and 4 captions, Table 1 and Table 2 row contents, and the page locations of Section 4.1.4, Section 2.5 and Section 6 references.

Not checkable here: the Equations and Parameters sections are empty because the segment has no equations or parameter values. The eight equation rows and four parameter values in the brief therefore could not be checked, and no rows were added. Checks that were made: 1 figure-label set (about 25 labels), 2 figure captions, 2 table content checks, 3 simulation-claim locations.
