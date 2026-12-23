# Segment 1 of 6, tumbler 1.12.454

Grossberg, S. & Pearson, L. R. (2008 report, submitted April 2006). Laminar cortical dynamics of cognitive and motor working memory, sequence learning and performance: toward a unified theory of how the cerebral cortex works. Technical Report CAS/CNS TR-08-002. The DEVONthink title is GrossbergPearson-TR-08-002.

## Scope

PDF pages 1 to 18, which print as pages 1 to 16 (printed page = PDF page minus 2 from PDF page 3 on). PDF pages 1 and 2 are the OpenBU cover sheet and title page. Everything from the abstract to the start of section 2.6 falls in this segment. The bibliography and the rest of the text are in later segments.

Section headings as printed, with PDF pages:
- Abstract: PDF 3 (printed 1)
- 1. Introduction: PDF 4 to 6 (printed 2 to 4)
- Figure 1 image PDF 4, caption PDF 5 (printed 2, 3)
- Figure 2 image PDF 6, caption PDF 7 (printed 4, 5)
- Tables 1 and 2: PDF 8 (printed 6)
- 2. Modeling Background: PDF 9 (printed 7)
- 2.1 Categorizing Individual Items: Persistence, Priming, and Attention: PDF 9 to 10 (printed 7 to 8)
- 2.2 Motivationally Salient Item Categories and Adaptively Timed Delay Activity: PDF 10 to 12 (printed 8 to 10)
- Figure 3 (CogEM schematic and anatomy; START is in the text only): image PDF 11, caption PDF 12 (printed 9, 10)
- 2.3 Working Memory Stores Temporal Order of Item Category Lists using Spatial Activity Gradients: PDF 12 to 13 (printed 10 to 11)
- Figure 4 (Item and Order framework): PDF 13 (printed 11)
- 2.4 Working Memory Enables Stable List Learning and Memory: PDF 15 to 17 (printed 13 to 15). Run-in subsections: Relative Activity Codes Temporal Order in Working Memory (PDF 15); Working Memory Design Enables Stable Learning of List Chunks (PDF 15); LTM Invariance and Normalization Rule (PDF 16); Learned Top-Down Expectations, List Priming, and Fluent Sequential Recall (PDF 16); Rehearsal (PDF 16); Inhibition of Return (PDF 16); Recurrent Normalization (PDF 16 to 17)
- 2.5 Stable Learning Implies Primacy, Recency, and Bowed Activation Gradients: PDF 17 to 18 (printed 15 to 16). Run-ins: Primacy Gradient, Recency Gradient, Bowed Gradient, From Primacy to Bowed Gradient (all PDF 17)
- 2.6 Stable Learning Implies the Magical Numbers Four and Seven: PDF 18 (printed 16), continues past the segment end

Paragraph on what this part does. It sets up LIST PARSE (Laminar Integrated Storage of Temporal Patterns for Associative Retrieval, Sequencing and Execution) as a single laminar model of working memory for event sequences. The authors argue that prefrontal and motor cortex use one circuit design for storing an ordered sequence of items, chunking the sequence into list categories through learning, and reading the sequence out at a rate under volitional control. The introduction and section 2 set out the motivation and the modeling background: the item categories that feed working memory (ART, CogEM, START), the Item and Order (STORE) working memory and its gradient properties, and the argument that stable chunk learning forces primacy gradients to bow for long lists. Section 2 names the cognitive data the model addresses (Tables 1 and 2) and proposes regional localizations (Figure 1). No model equations or simulation results appear in this segment.

## Content by section

Abstract (PDF 3). States the LIST PARSE claim: one model covers immediate serial recall, free recall and monkey prefrontal sequence data; working memory storage in layers 6 and 4; list chunks in layer 2/3; read-out rate under basal ganglia control; and the claim that these circuits are variants of visual cortex laminar circuits.

1. Introduction (PDF 4 to 6). Frames the problem as how sequences of events are held in working memory, chunked and performed at variable rates. Cites Cooper & Shallice (2000) for the problem. Argues that the model derives predictions about laminar organization from several constraint types: human behavioral and imaging data, monkey sensory-motor data, anatomy, non-laminar models, and laminar visual models. Proposes a "Laminar Computing" view in which layers 6 to 4 filter and store items (with normalization and contrast enhancement), and layers 2/3 group items by sequential order (Grossberg 2003a). Section roadmap on PDF 9 (printed 7) lists sections 2 to 8 and the Appendix.

Figure 1 (PDF 4, 5). Schematic of the proposed regional localization: a trajectory generator (M1/BA5), motor volition (basal ganglia), rehearsal timing (basal ganglia and cerebellum), motor working memory (dorsolateral PFC, pre-SMA/SMA/SEF), orbitofrontal object/reward categories, cognitive working memory in ventrolateral PFC (object categories) and principal sulcus (spatial categories), and ventral (FG/TEO/TE) and dorsal (MT/MST/PPC) category areas over auditory (MGN/A1/A2) and visual (LGN/V1/V2/V3) inputs.

Figure 2 (PDF 6, 7). Circuit diagram: VITE trajectory generator (P_i, D_i, T_i, D_aG, D_bG, G, V_m, A, B, R), motor working memory (S_i, F_i), cognitive working memory in layers 2/3 (C_j), 4 (X_i) and 5/6 (Y_i), with item inputs I_a and I_b and cognitive volition V_c. Fixed excitatory and inhibitory connections and modifiable connections are marked as in the caption. This is a schematic, not data.

Table 1 (PDF 8, printed 6). Behavioral phenomena in both immediate serial recall (ISR) and immediate free recall (IFR) for which LIST PARSE gives a quantitative account: bowing of serial position curves (primacy and recency), error type distributions (order errors as neighbor transpositions at span in ISR), word length and list length effects with span scaling with articulation rate, and temporal limitations on recall (loss of span-length lists after 2 to 3 seconds without rehearsal, citing Baddeley 1986; sub-span lists persist longer, Murdock 1961).

Table 2 (PDF 8, printed 6). Phenomena for which the model gives a qualitative account: effects of attention (enhanced recency under distraction, Cowan et al. 1999); temporal grouping (Henson et al. 1996; Ryan 1969); presentation variability (faster IOIs enhance recency; longer post-list delay promotes primacy, Watkins, Neath & Sechler 1989; Tan & Ward 2000); phonemic similarity (Baddeley 1986); non-word lexicality (Besner & Davelaar 1982); word frequency and list strength (DeLosh & McDaniel 1996; Ratcliff, Clark & Shiffrin 1990); distracter protocols (PDF 9: continuous distracter reinstates recency, Watkins et al. 1989); modality effects and the suffix effect (Baddeley 1986; Crowder 1978).

2. Modeling Background (PDF 9). Says LIST PARSE builds on models of (1) item categorization, (2) motivated attention, and (3) working memory storage, chunking and performance. Only (3) is modeled in the paper.

2.1 Categorizing Individual Items (PDF 9 to 10). Items are categories formed in sensory cortex; ART explains how bottom-up and top-down learning, match, reset and search give item and list category learning (Bradski & Grossberg 1995; Carpenter & Grossberg 1991, 1993; Grossberg 1978a, 1980, 1999a; Grossberg & Merrill 1996; Grossberg & Versace 2006). Bottom-up learning in LIST PARSE is the list category learning X_i to C_j. Top-down learning reads a list category C_j out to working memory Y_i.

2.2 Motivationally Salient Item Categories and Adaptively Timed Delay Activity (PDF 10 to 12). The CogEM model (Grossberg 1971, 1982, 2000; Grossberg & Levine 1987; Grossberg & Seidman 2006) explains how item categories gain salience through amygdala conditioned reinforcer and incentive motivational learning, and how orbitofrontal cells then support working memory storage (Figure 3, with panel b redrawn from Barbas 2005). START (Grossberg & Merrill 1992, 1996; Grossberg & Schmajuk 1989; Grossberg & Seidman 2006) proposes adaptively timed delay activity within dentate-CA3 before projection to orbitofrontal cortex. Many laboratories report delay-period prefrontal activity (Curtis & D'Esposito 2004; Funahashi et al. 1989, 1990, 1991, and others). The authors restrict "working memory" to storage of the temporal order of several events, separate from persistence of single events or LTM read-out (PDF 12).

2.3 Working Memory Stores Temporal Order of Item Category Lists using Spatial Activity Gradients (PDF 12 to 13). Items are stored as a spatial pattern of activity whose relative size codes order, with the largest item rehearsed first (Grossberg 1978a, 1978b). Figure 4 gives the general framework: sequential inputs, item and order storage, a rehearsal wave, winner-take-all competitive selection, and specific inhibitory feedback after each selection. Accumulating evidence is cited for ART, CogEM and Item and Order working memory in temporal and ventromedial (orbitofrontal) cortex for object categories, with the working memory in ventrolateral and dorsolateral prefrontal cortex (Barbas 2000; Bor et al. 2003; Goldman-Rakic 1987; Petrides 1991, 2005; others). The text predicts load effects in lateral PFC (Habeck et al. 2005; Rypma et al. 2002; others) and, on PDF 14 (printed 12), places non-spatial cognitive working memory in ventrolateral PFC, spatial in the principal sulcus, and motor working memory in dorsolateral PFC and medial premotor cortex (Figure 1). Lesion evidence is cited for each localization (Bussey et al. 2001; Mishkin and Manning 1978; Passingham 1975; Broca and transcortical aphasia data, Goodglass & Kaplan 2001).

2.4 Working Memory Enables Stable List Learning and Memory (PDF 15 to 17). The section states the temporal chunking problem: how a novel list chunk (e.g., MYSELF) can be learned from a sequence whose sub-sequences (MY, SELF, ELF) already have chunks. The answer has two parts. A masking field (Section 4.1.4 in full_text) lets longer list chunks mask shorter ones; a laminar version sits at layer C_j (Appendix eq. 5). The LTM Invariance Principle and the Normalization Rule keep superset learning from erasing subset chunks (Section 2.5). Top-down expectations from a list chunk to its items (C_j to Y_i) stabilize learning and read out the stored order during fluent recall (Appendix eq. 3). Rehearsal is a non-specific wave (V_m, Appendix eq. 18) that makes the most active item output first. Inhibition of return is output-contingent self-inhibition (Appendix eqs. 9 and 14). Recurrent normalization keeps total activity roughly constant. The section cites support from Farrell & Lewandowsky (2004), who derived a primacy gradient with suppression of recalled items from response latencies; Jones, Farrand, Stuart & Morris (1995) for spatial serial recall; Agam, Bullock & Sekuler (2005) and Agam, Galperin, Gold & Sekuler (2006) for movement sequences; and Averbeck, Chafee, Crowe & Georgopoulos (2002, 2003a, 2003b) for monkey prefrontal primacy gradients with inhibition of the most active cell.

2.5 Stable Learning Implies Primacy, Recency, and Bowed Activation Gradients (PDF 17 to 18). Two postulates, the LTM Invariance Principle (relative activities are preserved over storage) and the Normalization Rule (total activity is roughly capacity-limited, so storing items redistributes activity), are said to be mathematically sufficient to produce three gradient types: primacy (first item largest), recency (last item largest) and bowed (first and last largest). A theorem attributed to Bradski, Carpenter & Grossberg (1992, 1994) and Grossberg (1978a, 1978b) says a primacy gradient becomes bowed with increasing list length, with the recency part dominating. The authors draw the consequence that bowing limits the number of items recallable in correct order, and that this explains bowed serial and free recall gradients.

2.6 Stable Learning Implies the Magical Numbers Four and Seven (PDF 18, printed 16). Bowing explains Miller's (1956) memory span of 7 plus or minus 2 items. Relative activity also predicts recall probability (Murdock 1962), transposition errors among similar activities, and multi-modal bows or Von Restorff effects when attention differs across items (Grossberg 1978a, 1978b; Hunt & Lamb 2001; Grossberg 1969, 1974). The text distinguishes the immediate memory span (IMS, Miller 1956) from the transient memory span (TMS, Grossberg 1978a), the longest list for which working memory alone stores a primacy gradient. The segment ends mid-paragraph at PDF 18.

Bibliography. No bibliography pages fall in this segment. Citations in the text are not bibliography. The reference list starts after the end of the body text, outside segments 1 to 6 of this page range. Result field bibliography_pages: [].

## Architecture and mechanisms

- Item inputs I_i from sensory or temporal item categories, with a motivational gate (CogEM, START) (PDF 9 to 12).
- Cognitive working memory: layers 5/6 (Y_i) and 4 (X_i), storing relative activities of items as a spatial gradient (PDF 12 to 16). The on-center off-surround shunting form is stated in Sections 2.7 and 4.1.2, outside this segment, not on these pages. Rehearsal wave V_m (PDF 16).
- Layer 2/3 list chunks C_j: masking-field list categories learned by bottom-up X_i to C_j; top-down expectation C_j to Y_i (PDF 10, 15, 16). Figure 2 labels only one-item chunks C and feedback M.
- Inhibition of return: output-contingent self-inhibition of the rehearsed cell (PDF 16).
- Recurrent normalization in the working memory network (PDF 16 to 17).
- Cognitive volition V_c and rehearsal wave V_m appear in Figure 2 (PDF 6, 7); their function is described in Section 4 (full_text, not this segment).
- VITE trajectory generator with P_i, D_i, T_i, D_aG, D_bG, G, A, B, R and motor working memory S_i, F_i, all shown in Figure 2 (PDF 6). Described in Section 4.3 and later sections (not this segment).
- Orbitofrontal object/reward categories and amygdala incentive motivation, from CogEM (Figure 3, PDF 11 to 12).
- Proposed sites: layers 6 and 4 of ventrolateral PFC and the depth of the principal sulcus for working memory; layer 2/3 for list chunks; dorsolateral PFC and medial premotor cortex for motor working memory (PDF 14, Figure 1).

## Equations

No numbered or displayed equations appear on PDF pages 1 to 18. Equation rows for this segment: 0. Within PDF 1 to 18 the text cites Appendix equations (2), (3), (5), (9), (14) and (18) without giving them here. Equations (6), (8), (17) and (21) are cited later, in Section 4 (full_text lines 535, 559, 603, 624). They are in the Appendix, full_text lines 1936 onward (A.4 list chunks and masking fields at line 1980, A.6 motor working memory at line 2021).

## Parameters

No model constant is given a value in these pages. The numbers that do appear are empirical: a memory span of 7 plus or minus 2 items (Miller 1956, PDF 18); retention irrecoverable after two to three seconds for span-length unrehearsed lists (Baddeley 1986, PDF 8, Table 1); and the sample of phenomena in Tables 1 and 2 with no numeric values. Parameter rows: 0.

## Figures and tables

- Figure 1 (PDF 4, caption PDF 5): schematic of proposed regional localizations of LIST PARSE. Schematic.
- Figure 2 (PDF 6, caption PDF 7): circuit diagram of LIST PARSE with fixed and modifiable connections. Schematic.
- Figure 3 (PDF 11, caption PDF 12): CogEM model (a) and anatomical interpretation redrawn from Barbas (2005) (b). Schematic.
- Figure 4 (PDF 13): framework for ordinal theories of serial order and competitive-queuing models, showing STM storage, rehearsal wave and winner-take-all selection with inhibitory feedback. Schematic (adapted from Grossberg 1978b, Figures 20 and 34).
- Table 1 (PDF 8): phenomena with quantitative LIST PARSE accounts (the table lists phenomena and citations; the quantitative results are in Section 5, not this segment). Literature summary, not data.
- Table 2 (PDF 8): phenomena with qualitative accounts. Literature summary.

Figures counted: 4. Tables: 2, not counted in the figures field.

## Simulations

None in these pages. The model is not simulated here. Section 5 (per full_text) holds the simulations. Simulation count: 0.

## Claims, predictions, limits

Stated by the authors in these pages:
- LIST PARSE gives one account of immediate serial recall and free recall, and of monkey sequential performance data (Abstract; Introduction).
- The same working memory circuit design runs in all modalities, and shared laws explain spatial, verbal and motor sequence data (PDF 15, PDF 18).
- Stable list learning forces a primacy gradient to bow as list length grows. The bow limits the recallable list length and explains recency in free recall (PDF 17).
- Working memory has limited capacity, and this explains the magical number 7 plus or minus 2 (PDF 18).
- Predictions: lateral PFC superficial layers group items by sequential order, unlike visual superficial layers, which group by colinearity (PDF 6). Specific regional localizations for non-spatial, spatial and motor working memory (PDF 14). Load effects in lateral PFC even without learning (PDF 13).
- Limit: the model "does not presume to explain all the experimental effects" in the fields it unifies (PDF 9).
- Hedging: the text calls its regional localizations "hypotheses" (PDF 14) and the Item and Order variants "hypotheses" (PDF 17), and describes the supporting neurobiological evidence as accumulating (PDF 13, 17).

## Relations

Builds on, as cited: Grossberg (1978a, 1978b) and the STORE / Item and Order model of Bradski, Carpenter & Grossberg (1992, 1994); Atkinson & Shiffrin (1968, 1971) as the slot model the Item and Order theory replaces (PDF 15); ART (Carpenter & Grossberg 1991, 1993; Grossberg 1978a, 1980, 1999a; Bradski & Grossberg 1995); CogEM (Grossberg 1971, 1982, 2000; Grossberg & Levine 1987; Grossberg & Seidman 2006); START (Grossberg & Merrill 1992, 1996; Grossberg & Schmajuk 1989); the masking field (Cohen & Grossberg 1986, 1987; Grossberg & Myers 2000); the visual laminar circuits of Grossberg (1984), Grossberg & Mingolla (1985) and Grossberg, Mingolla & Ross (1997) (PDF 6), and Grossberg & Versace (2006) on laminar circuits in cortical and thalamic regions that learn item categories (PDF 10).

Contrasted with or extending earlier cognitive models: interactive activation, competitive learning and competitive decision models (McClelland & Rumelhart 1981; Rumelhart & McClelland 1982; Rumelhart & Zipser 1986; Usher & McClelland 2001), which the authors say receive a laminar interpretation here (PDF 15). Variants of the item-and-order hypothesis in ordinal models: Boardman & Bullock (1991), Houghton & Hartley (1996), Page & Norris (1998), Rhodes et al. (2004) (PDF 17).

Related data cited as supporting: Farrell & Lewandowsky (2004), Jones et al. (1995), Agam, Bullock & Sekuler (2005), Agam et al. (2006), Averbeck et al. (2002, 2003a, 2003b).

## Forward and backward references

Within the segment:
- X_i (layer 4), Y_i (layer 5/6), C_j (layer 2/3), I_i (inputs): defined in Section 2.1 and Figure 2; defined formally in Appendix eqs. (2), (3), (5). Full definitions in Section 4.1 (full_text line 494 onward).
- V_m (rehearsal volition, PDF 16): Appendix eq. (18) (full_text Appendix, A.9 at line 2107).
- V_c (cognitive volition, PDF 6 Figure 2): defined in Section 4.1.8 (full_text line 580).
- Inhibition of return (PDF 16): Appendix eqs. (9) and (14).
- The masking field (PDF 15 to 16): Section 4.1.4 (full_text line 535) and Appendix eq. (5); A.4 at full_text line 1980.
- LTM Invariance and Normalization (PDF 15, 16): said to be realized in Section 2.5 (this segment, PDF 17).
- Motor working memory and trajectory generator (Figure 2): Section 4.2 (full_text line 595) and Section 4.3 (line 630), with Appendix A.6 at line 2021.
- Sections 3 to 8 are outlined on PDF 9 (printed 7); Section 6 (conjunctive coding of order and position) is at full_text line 840; Section 7 (comparison) at line 934.

What later parts depend on from here: the masking field and the invariance postulates are used for the simulations of Section 5. The motor and volitional mechanisms of Section 4.2 to 4.4 depend on the working memory described in 2.3 and 2.4. The roadmap on PDF 9 (printed 7) says Section 3 summarizes the cognitive and brain data the model explains, Section 4 explains the model processes, and Section 5 summarizes the simulations.

Caveat on full_text: the extracted text repeats some fragments (for example lines 484 and 486, 496 and 500). Quote from the PDF, not from full_text.

## Page log

page_view: p. 1 (PDF) — OpenBU cover sheet with title, handle and "Downloaded from OpenBU"
page_view: p. 2 (PDF) — title page: authors, affiliations, corresponding author, submission April 2006, report number CAS/CNS TR-08-002, key words, grant footnotes, copyright notice
page_view: p. 3 (PDF, printed 1) — abstract
page_view: p. 4 (PDF, printed 2) — section 1 introduction opening; Figure 1 schematic (image)
page_view: p. 5 (PDF, printed 3) — Figure 1 caption; introduction continues (Laminar Computing, filtering and storage)
page_view: p. 6 (PDF, printed 4) — introduction continues; Figure 2 circuit diagram (image)
page_view: p. 7 (PDF, printed 5) — Figure 2 caption; LIST PARSE overview and cognitive data summary
page_view: p. 8 (PDF, printed 6) — Table 1 (quantitative phenomena) and Table 2 (qualitative phenomena)
page_view: p. 9 (PDF, printed 7) — table continuation (distracter, modality); sensory-motor data; section roadmap; section 2 and 2.1 opening
page_view: p. 10 (PDF, printed 8) — 2.1 continued (ART); 2.2 opening (CogEM)
page_view: p. 11 (PDF, printed 9) — Figure 3 panels (a) CogEM schematic and (b) anatomy, redrawn from Barbas (2005)
page_view: p. 12 (PDF, printed 10) — Figure 3 caption; START; delay activity and the restricted working memory concept; 2.3 opening
page_view: p. 13 (PDF, printed 11) — Figure 4 framework; accumulating neurobiological evidence
page_view: p. 14 (PDF, printed 12) — localization hypotheses; lesion and aphasia evidence
page_view: p. 15 (PDF, printed 13) — 2.4 opening; temporal chunking problem; masking field
page_view: p. 16 (PDF, printed 14) — LTM invariance; top-down expectations; rehearsal; inhibition of return; recurrent normalization opening
page_view: p. 17 (PDF, printed 15) — 2.5 opening; primacy, recency, bowed gradients
page_view: p. 18 (PDF, printed 16) — Farrell & Lewandowsky quotation; 2.6 magical numbers; IMS and TMS; text ends mid-paragraph

Bibliography pages in this segment: none. Every page of the segment was viewed as an image.

## Segment check

Counted: 0 numbered or displayed equations on PDF pages 1 to 18 (checked on the page images of 4 to 8, and on the text layer for the rest). 0 parameter tables. Figures 1 to 4 and Tables 1 and 2 are all present in the note. Printed section headings are all present.

Added: nothing. Every figure, table and heading on the segment pages already had a row.

Corrected:
- Architecture, cognitive working memory: "layers 6 (Y_i) and 4 (X_i)" changed to "layers 5/6 (Y_i) and 4 (X_i)". Figure 2 labels Y_i as 5/6, not 6 alone.
- Forward references, X_i/Y_i/C_j: "Y_i (layer 6)" changed to "Y_i (layer 5/6)", same reason.

Checked against the page images: Figure 1 (PDF 4) regional labels, including trajectory generator M1/BA5, motor volition basal ganglia, rehearsal timing basal ganglia/cerebellum, and the working memory sites; Figure 2 (PDF 6) labels P_i, D_i, T_i, D_aG, D_bG, G, V_m, A, B, R, S_i, F_i, C_j, X_i, Y_i, V_c, I_a, I_b and the 2/3, 4, 5/6 layer labels; Table 1 and Table 2 (PDF 8) entries, including the 2 to 3 second retention figure and the B, D, C, G phonemic example; the Figure 1 and 2 captions (PDF 5, 7).

Not viewed as images in this check: PDF 11, 13 and 16 (rendered but not viewed), so the Figure 3 and Figure 4 rows and the PDF 16 page-log line rest on the earlier page view and the text layer. The "hypotheses" limit in Claims is loosely sourced: the word appears on PDF 13 and PDF 17, not PDF 16.

Items checked against the page: 2 figures (Figures 1 and 2), 2 tables (Tables 1 and 2), and 2 figure captions. Parameter values: none exist in the segment. Page log: 18 lines, one per page from 1 to 18; no page missing.
