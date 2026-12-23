## Scope

Pages 1 to 23 of 45 (PDF pages), Binder et al., "Toward a brain-based componential semantic representation", Cognitive Neuropsychology 2016, 33(3-4), 130-174. Segment 1 of 2. Page 23 ends mid-page with Table 7; Table 8 and the references fall in segment 2. No bibliography pages are in this segment.

This part introduces a componential model of word meaning whose components are 65 experiential attributes, each tied to a neural processing system (sensory, motor, spatial, temporal, causal, social, emotional, drive, attention, cognition). It then reports a crowdsourced rating study of 535 English nouns, verbs and adjectives on those attributes (Amazon Mechanical Turk, 16,373 sessions), and analyses the ratings: attribute redundancy (mutual information), a 16-factor principal axis solution, category differences by one-way t-tests, cosine similarity compared with latent semantic analysis, and k-means clustering.

## Content by section

Introduction (pp. 131-133). Argues that feature-based and category theories (Aristotle; Rosch et al. 1976; Cree and McRae 2003; Garrard et al. 2001; McRae et al. 1997; Vinson et al. 2003) do not locate primitive features and say nothing about neural organisation. Proposes that concepts be decomposed into neurobiologically defined "experiential attributes". Prior work cited: Jackendoff 1990 (Conceptual Semantics), Warrington and Shallice 1984 (sensory-functional theory), Warrington and McCarthy 1987, Lynott and Connell 2009, 2013, Gainotti et al. 2009, 2013, Hoffman and Lambon Ralph 2013, Crutch et al. 2012, Crutch, Troche, Reilly and Ridgway 2013, Troche et al. 2014. Gives the aim: a representation that covers event as well as object, abstract as well as concrete concepts.

Neural components of experience (pp. 133-142). Introduces Tables 1 and 2 and states two selection principles: all mental experience can contribute to concept acquisition, and each component must have a candidate macroscopic neural processor identifiable in vivo. Each component is then justified by the neural literature: visual (luminance, size, colour, texture, shape, motion, biological motion, faces, bodies, 3D space, pp. 134-137); somatosensory (temperature, texture, pain, weight, object shape, pp. 136-137); auditory (pitch, loudness, sound, speech, music, p. 136-138); gustatory and olfactory (single attributes each, p. 137); motor (head, upper and lower limb, practice, pp. 137-138, following Carota et al. 2012, Hauk et al. 2004, Tettamanti et al. 2005); spatial (landmark, path, scene, near, toward, away, number, pp. 138-139); temporal and causal (time, duration, long, short, caused, consequential, pp. 139-140); social (TOM, self, communication, human, social, pp. 140-141); cognition (p. 141); emotion (Ekman's six basic emotions plus valence and arousal, pp. 141-142); drive (benefit, needs, drive, after Maslow, p. 142); attention (p. 142).

Attribute salience ratings for 535 English words (pp. 143-146). Method section. Words, queries, Mechanical Turk procedure, rejection criterion, and general results. Detailed under Parameters, Simulations and Claims.

Attribute covariance and similarity (pp. 146-152). Mutual information between attributes (mean .049, largest Pleasant-Happy .643), a principal axis factor analysis with promax rotation on 496 nouns and verbs (16 factors, 81.0 percent of variance), attribute composition of categories (Figures 1-3), category comparisons by unpaired t-tests at p < .0001 (Figures 4-6), brain-based versus LSA cosine similarity (Figure 7), and k-means clustering at 20 to 30 clusters, with a 28-cluster solution reported in Table 8 (segment 2).

## Architecture and mechanisms

The model has 65 attribute components, each a salience rating, not a binary feature. Table 1 lists 33 sensory and motor components by domain (Vision, Somatic, Audition, Gustation, Olfaction, Motor; p. 133). Table 2 lists 32 spatial, temporal, causal, social, cognition, emotion, drive and attention components (p. 133). Together they make the 65 attributes. Each component is assigned a single neural processor. The text says these are macroscopic systems, not self-contained modules (p. 134). Named processors cited: retinotopic and ventral stream medial-lateral organisation for size (p. 134); colour-sensitive "globs" (p. 134); MT/V5 for motion (p. 135); STS for biological motion (p. 135); lateral occipital complex and VOT for shape (p. 135); posterior parahippocampal region for 3D space (pp. 135-136, 138); the intraparietal sulcus for spatial motion (p. 139); hippocampal, parahippocampal and posterior cingulate navigation systems for landmarks (p. 139); a numerosity processor (p. 139); peripersonal space (p. 139); TOM network of medial prefrontal cortex, posterior cingulate/precuneus and TPJ (p. 140); self-reference midline structures (pp. 140-141); a domain-general cognitive control network (p. 141); affective networks (orbitofrontal, amygdala, anterior insula; p. 141); a ventral striatum and orbitofrontal reward system (p. 142). Composition is stated as a hypothesis: concepts activate processors by degree (for example, scene evocation, p. 138; face activation for human concepts, p. 135). The paper states no mechanism for how activation is computed.

## Equations

No numbered or displayed equations appear on pp. 1-23. The equation table has 0 rows. Inline formula-like expressions, transcribed from the images:
- Bartlett's test of sphericity: chi-squared(2016) = 41,129.17, p < .001 (p. 146-147).
- Kaiser-Meyer-Olkin measure = .874 (p. 146-147).
- Mutual information MI, defined in prose as a measure "from 0, indicating complete independence, to 1 in the case of identical variables" (p. 146). No formula is printed.
- Cosine similarity and Cohen's d, named in prose (p. 151). No formula is printed.
- Fisher z transformation of individual-to-group correlations, named in prose (p. 145-146).
- Correlation of each rater's vector with the group mean vector, defined in prose (p. 145). The rejection threshold is r = .5 (p. 146).

## Parameters

Every constant on these pages with its value, where it is used:

1. Rating scale: 0 to 6, with labels Not At All, Somewhat, Very Much, plus a Not Applicable button scored as 0 (p. 145). Used for all ratings.
2. Words rated: 535 (434 nouns, 62 verbs, 39 adjectives) (p. 143). Table 3 summary.
3. Pre-selected KRNS words: all verbs and adjectives and 141 nouns; 293 added nouns (p. 143).
4. Mechanical Turk eligibility: at least 10,000 previous jobs, 99 percent acceptance rate, US accounts (p. 145).
5. Sessions collected: 16,373 from 1743 participants, average 9.4 sessions per participant (p. 145).
6. Participant demographics: 43 percent female, 55 percent male, 2 percent not given; mean age 34.0 (SD 10.4); mean education 14.8 years (SD 2.1) (p. 145).
7. Acceptance threshold: r = .5 on the Fisher z-transformed individual-to-group correlation (p. 146). Rejected 1097 sessions, 6.69 percent.
8. Final data: 15,268 rating vectors; mean intra-word correlation .785 (median .803); 28.6 sessions per word (SD 2.0, range 17 to 33) (p. 146).
9. Mutual information: mean .049; Pleasant-Happy .643; Small-Weight .344; Caused-Consequential .312; Practice-Near .269; Taste-Smell .264; Social-Communication .242 (pp. 146-147).
10. Group MI means: human group .320; attention-arousal .304; auditory .296; visual-somatosensory .279; negative affect .263; motion .240; time .193 (p. 146).
11. Factor analysis: principal axis factoring with promax rotation; 496 nouns and verbs; 1000 random permutations for parallel analysis; retention at the 95th percentile of random eigenvalues (p. 146).
12. Factors retained: 16, accounting for 81.0 percent of variance; about 20 percent unexplained (pp. 147). Factor loading cutoff in Table 6: > .35.
13. Factor eigenvalues (Table 6): F1 12.81 through F16 1.16 (p. 147).
14. Category sizes for the superordinate comparison: Artefacts n = 132, Living Things N = 128, Abstract Entities N = 99 (p. 147). Table 4 category counts are in the Table list below.
15. Significance threshold for category comparisons: p < .0001 (p. 147).
16. Category attribute differences: 57 of 65 attributes distinguish abstract from concrete entities; 21 of 65 distinguish Living Things from Artefacts (p. 149).
17. Pairwise attribute differences: Animals vs Plants 29; Animals vs Tools 22; Plants vs Tools 20; Musical Instruments vs Tools 22; Musical Instruments vs Vehicles 21; Tools vs Vehicles 14 (pp. 150-151).
18. LSA comparison: 65 dimensions (very similar results with 300 dimensions); matrices correlated r = .31, p < .00001 (p. 151).
19. Cosine similarity means: brain-based .55 (SD .18), LSA .19 (SD .17), p < .00001 (p. 151).
20. Within- versus between-category Cohen's d: brain-based 2.64 (SD 1.09), LSA 1.09 (SD 0.85), p < .00001 (p. 151).
21. k-means cluster parameter: 20 to 30 tried; 25 to 28 reported as most interpretable; 28-cluster solution in Table 8 (pp. 152).
22. Temperature rating = max(Hot, Cold); Texture = max(Rough, Smooth); Weight = max(Heavy, Light) (p. 143).
23. Table 3 word characteristics: length 5.95 letters (SD 1.95, range 3 to 11); log10 orthographic frequency 1.08 (SD 0.80); orthographic neighbours 4.19 (SD 5.33); imageability 5.17 (1 to 7 scale; SD 1.16) (p. 143).
Table 1 and Table 2 list component definitions rather than numeric parameters, and are recorded under Figures and tables. The paper has no dynamical model and no time-step or gain constants.

## Figures and tables

Table 1 (p. 133): 33 sensory and motor components, schematic definitions.
Table 2 (p. 133): 32 spatial, temporal, causal, social, cognition, emotion, drive and attention components, schematic definitions.
Table 3 (p. 143): summary characteristics of the 535 rated words, data.
Table 4 (p. 144): cell counts for grammatical classes and categories (Nouns 434, Verbs 62, Adjectives 39; sub-categories as printed), data.
Table 5 (p. 144): example queries for six attributes (Colour, Taste, Lower limb, Landmark, Human, Fearful) by grammatical class, schematic.
Table 6 (p. 147): summary of the 16-factor analysis with highest loadings, data.
Table 7 (p. 152): representational similarity neighbourhoods for 14 example words, data.
Figure 1 (p. 148): circular plots of mean attribute vectors for six concrete object noun categories, data.
Figure 2 (p. 148): circular plots for three event and three abstract noun categories, data.
Figure 3 (p. 149): mean attribute vectors for three verb categories (body action, locative action, social action), data.
Figure 4 (p. 149): line plot of mean ratings for Artefacts, Living Things and Abstract Entities across attributes, data with pairwise significance markers.
Figure 5 (p. 150): mean ratings for Animals, Plants and Tools, data.
Figure 6 (p. 151): mean ratings for Tools, Music Instruments and Vehicles, data.
Figure 7 (p. 152): (a) cosine similarity heat maps of 434 nouns, brain-based vs LSA, data; (b) within versus between category effect sizes with 99 percent CIs, data.

No simulations other than the parallel analysis (Simulations). No schematic-only figures.

## Simulations

One Monte Carlo procedure. Parallel analysis by eigenvalue simulation: principal axis factoring on 1000 random permutations of the raw data, with factors retained above the 95th percentile of the random eigenvalue distribution (p. 146). Reported result: 16 factors retained. The study runs no simulations of circuit dynamics.

## Claims, predictions, limits

Stated by the authors in these pages:
- Ratings are subjective and may vary with experience, background, idiosyncratic associations, motivation and comprehension (p. 143).
- Crowdsourced data include non-compliant participants; a quality threshold removed 6.69 percent (p. 145-146).
- Per-word agreement is the correlation of each session with the group mean; mean .785 (p. 146).
- Attribute redundancy is modest (mean MI .049), but Pleasant and Happy are highly redundant, and the authors suggest removing one (p. 147).
- Sixteen factors leave about 20 percent of variance unexplained, attributed to the complexity of conceptual knowledge (p. 147).
- Category effects are specific to the words chosen and may not generalise (p. 147).
- The brain-based vectors show larger within-category separation than LSA, but direct comparisons with similarity judgments and priming data are needed (p. 152).
- The clustering is not a claim about the "true" number of clusters (p. 152).
- The authors state that the attribute "Low in amplitude" was omitted, and that silence concepts are probably encoded as a null value on the loudness attribute (p. 137).
- Temperature, texture and weight are kept as single scalar components; no evidence yet separates hot from cold, or smooth from rough, representations (p. 136).
- The authors say no studies have examined conceptual representation of temperature, tactile texture or weight (p. 136).
- Spatial localisation of sounds is excluded because no word has a fixed left-right sound component (p. 137).
- Motion is one component for all visually observable movement, because no large-scale cortical organisation by manner of motion is known (p. 135).

## Relations

Builds on: Jackendoff 1990 (Conceptual Semantics; p. 131); Warrington and Shallice 1984 (sensory-functional theory; p. 132); Lynott and Connell 2009, 2013; Gainotti et al. 2009, 2013; Hoffman and Lambon Ralph 2013 (p. 132); Crutch et al. 2012; Crutch, Troche, Reilly and Ridgway 2013; Troche et al. 2014 (p. 132). Ekman 1992 for basic emotions and Russell 1980 for the valence-arousal circumplex (pp. 141-142). Mazlow 1943 (spelled "Mazlow" in the text) for needs (p. 142).

Contrasts with: verbal feature theories (Cree and McRae 2003; McRae et al. 1997; Garrard et al. 2001; Vinson et al. 2003; pp. 131) and with latent semantic analysis (Landauer and Dumais 1997; p. 151). The paper states its representation "systematically relates semantic content to large-scale brain networks" (abstract).

Replaces or extends: extends the Hoffman and Lambon Ralph (2013) and Gainotti et al. (2009, 2013) rating sets to 65 attributes and to abstract words (p. 132-133).

## Forward and backward references

Backward references within the segment: the component definitions in Tables 1 and 2 are used throughout. Table 4 category labels are used in the comparisons on pp. 147-152. The 65 attributes are used as the vector dimension in every analysis, with the 16 factors used as a reduced option (p. 147).

Forward references in the segment: the 28-cluster solution is in Table 8 (segment 2). The complete word list and the full mean ratings are said to be available for download (pp. 143, 146, 152).

Earlier definitions outside this segment: I did not search full_text, so I could not confirm where the component queries or the KRNS project are defined beyond this segment. Later parts are said to depend on the attribute set and the factor structure.

## Page log

page_view: p. 1 — title, author block, abstract, introduction opening
page_view: p. 2 — introduction: critique of feature theories, grandmother cells, embodiment
page_view: p. 3 — related prior work (Jackendoff, Warrington, Lynott and Connell, Gainotti, Hoffman)
page_view: p. 4 — section start, Table 1 and Table 2 (sensory, motor, spatial, temporal, social, emotion, drive, attention components), visual components start
page_view: p. 5 — visual components (luminance, size, colour, MT, biological motion, shape)
page_view: p. 6 — visual shape and face/body processors; start of 3D spaces
page_view: p. 7 — 3D spaces; somatosensory components; temperature, texture, weight, pain, object shape
page_view: p. 8 — auditory components; gustatory and olfactory; motor components
page_view: p. 9 — motor components (three-way partition); spatial components (prepositions, 3D space, scene)
page_view: p. 10 — spatial components (landmarks, path, number); temporal and causal start
page_view: p. 11 — temporal and causal components; social components (TOM)
page_view: p. 12 — social components (self, communication); cognition; emotion start
page_view: p. 13 — emotion and evaluation (circumplex, Ekman); drive; attention
page_view: p. 14 — rating study methods start: word set and query design; Table 3 (word characteristics)
page_view: p. 15 — Table 4 (category counts), Table 5 (example queries)
page_view: p. 16 — survey methods on Mechanical Turk, rating procedure, general results
page_view: p. 17 — rejection criterion, mutual information, factor analysis start
page_view: p. 18 — factor analysis results, Table 6, category composition, t-test comparisons start
page_view: p. 19 — Figure 1 (six noun categories) and Figure 2 (event and abstract noun categories)
page_view: p. 20 — Figure 3 (verb categories), Figure 4 (Artefacts, Living Things, Abstract Entities)
page_view: p. 21 — Figure 5 (Animals, Plants, Tools)
page_view: p. 22 — Figure 6 (Musical Instruments, Tools, Vehicles); LSA comparison start
page_view: p. 23 — Figure 7 (cosine similarity heat maps and effect sizes); k-means start; Table 7 (neighbourhoods). Bibliography not in segment.

## Segment check

Counted on pp. 1-23: 0 numbered or displayed equations (the page text has none); 7 printed tables (Tables 1-7; Table 8 is in segment 2); 7 figures (Figures 1-7). Printed section headings were not counted separately; the note's Content section covers the headings I checked. The note's equation table had 0 rows, which matches. Added nothing: every table and figure already had a row.

Corrections:
- Figures and tables, Table 1: "37 sensory and motor components" to "33" (Table 1 lists 15 Vision, 5 Somatic, 7 Audition, 1 Gustation, 1 Olfaction, 4 Motor).
- Figures and tables, Table 2: "28 spatial ... components" to "32" (7 spatial, 4 temporal, 2 causal, 4 social, 1 cognition, 10 emotion, 2 drive, 2 attention). 33 + 32 = 65, matching the model's 65 attributes.
- Figures and tables, Table 7: "12 example words" to "14" (actor, advice, airport, apricot, arm, army, ate, avalanche, banjo, bee, beer, belch, blue, book).

Checked against the page image of p. 23 (rendered at 200 dpi and read): Table 7 has 14 rows and ends on p. 23; Figure 7 matches the note (434 nouns, colour bar 1.0 to -.25, BBR and LSA effect-size bars near 2.6 and 1.0, 99 percent CIs). Parameters 7, 8, 9, 13, 16, 17, 19, 20 and 23 were checked against the p. 145-152 text layer, not the images. The p. 4 render (Tables 1 and 2) was made but not read; the component counts come from the text layer.

Page log: entries for pp. 1-23 are all present, in order. No page was missing.
