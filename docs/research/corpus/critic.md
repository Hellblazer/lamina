# Critic's review of the corpus catalog

This review checks the 318-paper corpus in this folder against the records, the title list, metadata-corrections.tsv and the documents' own statements. It was run on 2026-12-22. The findings come first, in order of importance. Each gives the files and lines concerned and the change that would fix it.

## Findings

1. No reader-facing document says how far to trust a statement. The error rates exist only in pipeline/PLAN.md (lines 171 to 191). They are 4.9% of sampled claims wrong or unsupported for the 131 wave-1 short papers (153 of 3,096), 7.1% for the wave-2 notes (203 of 2,851), 9.1% for the 61 long-document master notes (185 of 2,033), and 13.9% for the segment notes before correction. Adjudicated material errors are about 1.7%, 1.8% and 2.3% against a 2% bar. PLAN says the any-error rate is above the 5% bar in every group but the first. papers.md line 3 says each record "was reduced from its verified note", and no other file says which group a paper belongs to or what its verification covered. In the records, verification_verdict is null for 171 of the 318; the other 147 are free text with no common form. PLAN stage 8 calls for a per-paper report, and no such report is in this folder. Fix: add a short group table with the rates and a link to PLAN to papers.md; add a group column to papers.md; replace verification_verdict with one controlled value per record; and deliver the stage 8 report or name where it is.

2. The guides cite sources the folder does not contain. They rely on "the digest", "the drafts", "Draft 2", "Draft 3", "the family draft" and "the chunk drafts" for counts, years and disputes. Examples are attention-and-search.md lines 139 to 152, speech-and-language.md lines 136 to 144, artmap-supervised.md lines 75, 176 and 194, art-unsupervised.md line 245, machine-learning-application.md lines 187 and 205, and motor-control.md line 129. gaps.md lines 3 and 198 point to families/ and families/drafts/, which are not here. A reader cannot check "Draft 3 refers to it as Fazl et al. 2009" (attention-and-search.md line 141). Fix: either ship the digest and the drafts under pipeline/ with their names and dates, or define each term once with what it is and how far it is a source, and replace each draft reference with the claim, the tumbler and the page.

3. A guide says a defining paper is outside the collection, and the title list holds it. attention-and-search.md line 41 says the original ART definition, Carpenter and Grossberg 1987a, is "outside the family". Line 97 says a title search did not find it. The title list has Carpenter and Grossberg 1987 (1.89.21), titled "A massively parallel architecture for a self-organizing neural pattern recognition machine (ART 1)". Its record gives the venue Computer Vision, Graphics, and Image Processing 37, 54-115, and describes the match, vigilance and reset dynamics that the attention guide attributes to the 1987a paper. art-unsupervised.md line 60 takes the vigilance, match and reset definition from 1.89.21 at pp. 10 and 16. Fix: change attention-and-search.md lines 41 and 97 to point to 1.89.21, and check the other ART references in that guide against the title list.

4. The index does not mark duplicated works or catalog mismatches. PLAN.md line 191 says five works are indexed twice and that their pairs are "in the table", without naming the table. The title list has 12 titles, ignoring case, under two tumblers. gaps.md Part 2 (lines 170 to 191) has 21 rows, some of them marked "different works". papers.md marks none of these. Grossberg 2020 appears as 1.12.325 (papers.md line 264, verdict not-a-model) and as 1.12.327 (line 265, verdict partly), with the same title and year, and the family scope in deep-learning-or-transformer.md treats them as one review. papers.md line 227 prints 1.12.290 as Carpenter and Grossberg 2014. Its catalog entry in metadata-corrections.tsv is "Data mining with ART" by Łydżba-Kopczyńska and Szwabiński, dated 2021. attention-and-search.md line 135 notes the mismatch, and the index does not. Fix: add a same-work column to papers.md from the same_work_as field; give each duplicate pair one verdict or mark both as unsettled; add a catalog-title note to the 1.12.290 row; and correct PLAN.md line 191 to the count the title list shows.

5. The index leaves 13 papers undated that the metadata file dates. papers.md has 16 rows with an empty Year cell: 1.12.248, 249, 251, 257, 270, 282, 331, 334, 377, 383, 390, 396, 437, 438, 480 and 1.89.17. metadata-corrections.tsv gives a year for 13 of them, five printed and eight catalog-only. The five printed years are:

| Tumbler | Paper | Printed year | Catalog year | Year basis |
| --- | --- | --- | --- | --- |
| 1.12.383 | Grossberg and Hong | 2005 | 2006 | preprint |
| 1.12.390 | Grossberg, chapter 5 of Conscious MIND Resonant BRAIN | 2021 | none | book or chapter |
| 1.12.396 | Grossberg and Seidman | 2004 | 2006 | preprint |
| 1.12.437 | Fang and Grossberg | 2007 | 2009 | preprint |
| 1.12.438 | Cao and Grossberg | 2010 | 2012 | preprint |

The eight catalog-only years are 1997, 2004, 2008, 2013, 2000, 2000, 1997 and 2003, for 1.12.249, 251, 257, 270, 331, 334, 480 and 1.89.17. mechanism-papers.md line 5 says a page marked undated "has no year in any source", which is false for these thirteen. The blank is repeated in model-lineage.md (ARTMAP-DS at line 153, iSTART at line 201, aFILM at line 232), in gaps.md lines 162, 163, 190, 232 and 235, and in the timing and learning-laws guides. Only 1.12.248, 1.12.282 and 1.12.377 have no year in any source. Fix: print the year and its basis for each row, using the printed year where there is one and marking catalog years as unprinted, and correct mechanism-papers.md line 5 to match.

6. Guides give different first-definition papers for the same mechanism. mechanism-papers.md line 7 says "naming is not defining", but the guide tables are headed "first defined" and the papers they name often differ from what the records name first.

| Mechanism | Document and line | Paper the document calls first | What the records show |
| --- | --- | --- | --- |
| Complement coding | artmap-supervised.md line 51 | Carpenter et al. 1991 (1.12.315) | art-unsupervised.md line 62 and mechanism-papers.md line 18 give Carpenter et al. 1991, Fuzzy ART (1.12.275). machine-learning-application.md line 37 gives Granger et al. 2000a (1.12.250) and says no entry names a source. The records name it first in 1991 at 1.12.275 and 1.12.315. |
| Bipole grouping | spiking-and-oscillation.md line 166 (Grossberg 1994, 1.12.487); attention-and-search.md line 39 (Grossberg 1998, 1.12.439); boundary-surface-vision.md line 44 (Ross et al. 2000, 1.12.440) | Four different years and papers | mechanism-papers.md gives the earliest naming as Grossberg 1987 (1.12.337). The records name bipole cooperation in 1987 at 1.12.337, 1.12.364 and 1.12.483. |
| Gamma and beta oscillation | attention-and-search.md line 47 (Grossberg and Versace 2008, 1.12.348, "defines them") | Grossberg and Versace 2008 | spiking-and-oscillation.md line 44 gives Grossberg 2007 (1.12.320). Record 1.12.320 is titled "Gamma and beta oscillation with STDP" and is dated 2007. |
| ART vigilance and match | attention-and-search.md line 41 (Grossberg 1998, 1.12.439) | Grossberg 1998 | art-unsupervised.md line 60 gives Carpenter and Grossberg 1987 (1.89.21). mechanism-papers.md gives Grossberg 1987 (1.89.18) as earliest naming. |
| Habituative transmitter gate | mechanism-papers.md line 98 (Grossberg 1987, 1.12.364) | Grossberg 1987 | art-unsupervised.md gives Grossberg 1976 Part II (1.12.286), p. 12. The records name a "depletable transmitter gate" in Grossberg 1980 (1.12.380) and a "transmitter gate" in Cohen and Grossberg 1983 (1.12.272). |

Fix: use "first named" for the earliest name in the collection and "first defined" only where a record says a paper defines the mechanism, then apply the one rule in every guide and in mechanism-papers.md.

7. The mechanism index cannot be reproduced from the delivered files. Its counts and earliest-naming results depend on a name pattern for each mechanism. mechanism-papers.md line 7 calls this "the family's pattern" and never prints it. A plain search for "transmitter gate" finds 1.12.380 (1980) and 1.12.272 (1983), both earlier than the 1987 result for the habituative gate, so the result depends on which pattern was used. The file also mixes PDF pages and printed pages ("PDF p. 39" in the shunting entry and "p. 12" elsewhere) without a stated rule. Fix: print the pattern for each mechanism, and state which page kind each citation uses.

8. Named models marked as in the collection have no defining paper. model-lineage.md marks FCS (line 178), LAMINART (line 180) and GridPlaceMap (line 227) as "in collection: yes" while the defining-paper cell reads "not settled". The file's stated rule is that each named model has a defining paper or is marked outside the collection. The LAMINART entry refers to a later section, which says the records do not settle which paper defines it. Fix: add a value "in collection, defining paper unsettled" and list the candidate tumblers in the cell.

9. Two counts and one verdict word disagree with the records. other.md line 5 says the family has "14 papers ... plus one undated record (1.12.377)". The index has 14 rows in that family, and 1.12.377 is one of them, so there are 13 dated papers. The port verdict for 1.12.525 is "partly" in papers.md line 268 and port-state.md line 207, but "partial" in its record and in boundary-surface-vision.md line 167. Fix: correct the count in other.md and make the verdict word match the record.

10. Retrieval by topic is thin. The index has a family column, and mechanism-papers.md covers 15 mechanisms. The records carry tags, and 1.89.21 has tags such as "2-3-rule", "vigilance", "weber-law" and "search-order". The index shows none of them, so a reader cannot find papers on a topic without opening the JSON. Fix: generate a tag index from the records and link it from papers.md.

11. The port decision is recorded per paper but not ranked. port-state.md gives a verdict, blockers and needs for each model paper, and lamina-crosswalk.md lists the published models not yet ported. No file says which model to port next, or sets the earlier works a port needs against what the collection holds. The sources do not give a ranking, so this is a gap in the documents rather than in the records. Fix: add a short table of model papers with a column for needed works held in the collection, marked as a working judgement.

## Checks that passed

The 318 tumblers in pipeline/titles.tsv all appear in papers.md, which has 318 tumbler rows: 302 with a year and 16 with an empty year. Every tumbler also appears in at least one guide, and every paper in a family's column of the index is named in that family's guide. Every tumbler cited in the other documents exists in the title list.

The kind column of papers.md matches the record for all 318 papers. The port verdict matches for 317; 1.12.525 is the exception in finding 9.

The 82 tumbler citations in the defining-paper table of model-lineage.md were checked against the year and first author in the title list. The apparent mismatches were alternative years in one cell, such as LIST PARSE 2006 or 2008.

The eight 2021 book records in laminar-vision.md are confirmed as chapters or the preface. The title list shows book titles for 1.12.287, 345, 376 and 385, and the records' summaries name Conscious MIND Resonant BRAIN for 1.12.333 and 378.

The corpus files use sentence-case headings, plain prose and tables only for parallel items. They contain no bold lead-in bullets, no first person, no emoji and no attribution of decisions to people, apart from paper titles that begin with "I" or "We".

## Limits

This review used the records, the title list, metadata-corrections.tsv and the documents. It did not open the notes or the page images, so the page citations in the guides were not checked. The first-definition claims rest on what the records and the documents say.

The sources do not settle which Grossberg 2020 copy is the published version. They do not settle whether the 1.12.290 catalog entry is the same paper as the index row either, which is why finding 4 asks for a note rather than a correction.

For the cross-guide check, ten cases were sampled: complement coding, bipole grouping, gamma and beta oscillation, ART 1 membership, the ART match rule, the habituative gate, the Grossberg 2020 pair, the Fuzzy ARTMAP pair, LAMINART and 1.12.290. The Fuzzy ARTMAP pair is the one case where the guides and model-lineage.md agree.
