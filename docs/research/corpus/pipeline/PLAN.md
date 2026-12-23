# Corpus catalog pipeline

This is the procedure for turning one indexed paper into a verified catalog note. Wave 1 (181 papers) was run by
adding a pass each time a check found a hole. This plan fixes the stages, the checks and the acceptance numbers
before wave 2 (137 papers) starts. The checks are in `gate.py`; the stage instructions are in `briefs/`; the
order is in `workflow.js`.

## What a note is for

A note is a page-cited map of a paper: what it models, every equation and constant with its PDF page, each
simulation, what it builds on, and whether it prints enough to integrate the model. It does not replace the
page. An equation or constant taken from a note for a port is checked on the page the note cites.

## Stages

| # | Stage | Brief | Done by | Gate |
| --- | --- | --- | --- | --- |
| 0 | Work list: manifests, page counts, segments of about 18 pages for documents of 45 pages or more | none | script | every PDF found, every text present |
| 1 | Read the whole paper and write the note. A long document is read one segment at a time, every page of the segment viewed as an image, and each segment note is checked by a second agent | READER, SEGMENT | agent | `read`, `segment` |
| 2 | Merge the segment notes into the master note (long documents only) | MERGE | agent | `merge` |
| 3 | Page audit: every equation row, numeric value, damage flag and absence claim against the page image | EQAUDIT | agent | `pages` |
| 3b | Second transcription: another agent transcribes every equation and tabulated constant from the page images without seeing the note, then reconciles the two tables on the page | EQDOUBLE | agent | `double` |
| 4 | Prose audit: every sentence of the other sections against the full text | PROSEAUDIT | agent | `prose` |
| 5 | Independent verification: paper first, then twenty claims, five of them on page images | VERIFY2 | agent | `verify` |
| 6 | Cross-model check of equations, values and the port assessment, for papers with a model | codex prompt | Codex | tally line present |
| 7 | Adjudication of a random sample of verdicts from stages 5 and 6 | adjudication prompt | agent | none |
| 8 | Report: the numbers below, per paper and in total | none | script | none |

An agent in stages 1 to 5 runs the stage's gate itself before it returns and fixes what the gate lists. The
workflow then runs the gate again in a separate step and reads the result from the script's output. A paper
that fails a gate goes back through that stage once, with the failure list. A second failure marks the paper
failed at that stage; it is reported and does not advance. A paper marked failed is checked by hand against the gate's
reason before the failure is recorded: a gate can be wrong, and the dry run had one such case.

## What the gates check

All of these read the files. None takes an agent's word.

- `read`: every section of the note format is present; the last twelve words the reader reported equal the last
  twelve words of the text file; the note has at least 90 words per page of source (short papers in wave 1 had
  a median of 162; long documents read by one agent had 40 to 69, which is the hole this floor closes).
- `segment`: every section of the segment format is present; every page of the segment has an image on disk
  and a `page_view` line; the 90-words-per-page floor; equation rows are at least 80% of the equation labels
  found at line ends in the segment's text layer.
- `merge`: the master equation table has at least 85% as many rows as the segment tables together; a Segments
  section lists the segment notes. The master note has at least 60% of the segment notes' words: mergers compress
  unless stopped.
- `pages`: every page that is not bibliography has an image on disk and a `page_view` line; equation rows are
  at least 80% of the distinct equation tags in the extracted text; no equation row carries a damaged, garbled
  or illegible flag without a reading from the page.
- `double`: the `pages` checks; the second transcription file exists and has at least 60% as many table lines as the note has equation rows; the note has its reconciliation section.
- `prose`: the `double` checks, and the prose audit's section with its counts.
- `verify`: the `prose` checks; the verification report and result file exist; at least twenty claims checked
  and at least five page checks.

A bibliography page is recognised by a rule calibrated on 421 pages that wave-1 segment readers viewed and
classified: at least 8 years and 5 page ranges in the page's text. It found 327 of them with 3 false positives.
A page the rule misses only has to be viewed.

Calibration on wave 1: of 181 notes, 148 pass the final gate. The 33 failures were checked by reason: 11
master tables shorter than their segments, 8 notes with pages lacking a view line, 12 with a missing section,
6 with a damage flag left in the table, 1 with no equation rows for 22 tagged equations, 1 with two unviewed
front pages. These are repaired by sending the 33 through the stage that failed.

## Acceptance numbers, set before wave 2

Measured by stage 5 on every paper and corrected by stage 7's adjudication:

- claims wrong in a way that would mislead a port or a citation: at most 2% of sampled claims;
- claims wrong in any way: at most 5%;
- page checks failed: at most 5%;
- every paper passes its final gate or is listed as failed with the reason.

Wave 1 after its last pass, for comparison: 5.6% of sampled claims marked wrong or unsupported; adjudication of
72 of those verdicts found 31% material, 51% minor, 10% wording only, 7% verifier wrong, so about 1.7% material
and 4.6% wrong in any way; 6.5% of page checks failed.

If wave 2 misses a number, the notes are reported with the measured rate. No further pass is added without a
decision.

## Cost

Wave 1 used about 396 million subagent tokens for 181 papers, including two passes this plan does not repeat
(a first sampled verification and a repair pass, about 185 million together). Wave 2 is 126 short papers and
11 long documents in 45 segments, 2,842 pages. Estimate: 150 to 200 million tokens. The dry run gives a
measured figure per paper before the full run.

## Dry run

Five wave-2 papers went through the pipeline on 2026-12-22: four short ones (6, 6, 14 and 36 pages) and one
47-page document in three segments.

All four short papers passed every gate at the first attempt. The long document was stopped at the segment gate
twice for one equation label in a page range that has no equations; the label was a list number. The rule now
applies only from five labels up, and the document then passed every gate on a second run.

The page audit corrected or added 38 of 56 equation rows on the short papers and overturned 15 of 67 absence
claims. Verification then found 8 of 100 sampled claims wrong across the five papers and 6 of 32 page checks
failed. Equation errors were surviving a page audit done by one agent, which is why stage 3b was added after
the dry run; it has not itself been through a dry run.

Cost: 9.4 million tokens for the five, about 1.3 million per short paper and 2.9 million for the long one.
With stage 3b, wave 2 is estimated at 230 to 260 million tokens.

## Second-transcription test and the wave-2 run

The second-transcription stage was tested on the five dry-run papers before wave 2. Of 58 matched equation rows, 3
differed and were settled on the page; fresh verification found 6 of 100 sampled claims wrong or unsupported (8 of 100
before the stage) and 4 of 35 page checks failed (6 of 32 before). The stage stayed in the pipeline.

The first wave-2 run stopped when it reached the Workflow tool's limit of 1,000 agents per run. The gate agent after
every stage doubled the agent count, which the estimate had not allowed for. Nothing was lost: each stage writes its
files before the next starts, so the gates, run by script over the files, showed where every paper stood (91 waiting
on verification, 31 on the prose audit, 8 long documents on second transcription, 2 on merge). `continue.js` runs the
remaining stages from a map of paper to next stage, with no gate agents; the gates are run by script when it ends. A run
of this pipeline over more than about 90 short papers must be split, or use `continue.js` for the tail.

Two long documents (1.12.391, 1.12.531) failed the segment gate twice on a rule that counted reference years and DOI
suffixes at line ends as equation labels. The hand check found the segment notes complete. The rule now counts distinct
labels of at most three digits set off by at least three spaces.

Second transcription across the 122 short papers of wave 2: 1,726 equation rows matched between the note and the blind
second table, 61 differed (3.5%), and the page settled each: 70 note rows corrected, 16 added, and in 52 cases the
second transcriber was the one in error.

## Gaps found by inventory, and the gates after them

An inventory of every stage artifact for all 318 papers found four holes in the gates. The pages gate passed a long
document on its segments' page-view lines, so ten wave-2 long documents had no page audit of the master note. The
segment gate did not require the segment check. The double and prose gates did not require their result files. The
wave-1 figures quoted until then did not describe the 50 merged long documents, because 61 wave-1 notes had been edited
after their last verification.

The gates now require: a "Segment check" section on every segment note (stage `segcheck`); an "Audit A" section and its
result file from the pages stage on; the second-transcription result file from the double stage on; the prose-audit
result file from the prose stage on. The eight unaudited long documents were audited and verified again.

## Long documents: merge check, and what the segment notes are worth

Fresh verification of the 50 wave-1 long-document master notes found 153 of 1,269 sampled claims wrong or unsupported
(12.1%). Adjudication of 142 of those verdicts put about 2.3% of sampled claims as material errors. Of 61 errors that
could be traced, 42 first appeared in the merged note and 19 were already in a segment note: page citations shifted in
the merge and hedges were dropped.

A merge-check stage (`briefs/MERGECHECK.md`) compares each page citation, sharpened statement and equation row of the
master note with its segment note and the page. Across the 61 long documents it corrected 350 of 6,413 citations,
restored 134 of 4,247 statements and corrected 53 of 2,747 equation rows. Verification afterwards, with at least eight
page citations in every sample: 160 of 1,673 for wave 1 (9.6%), 25 of 360 for wave 2 (6.9%).

Twenty-eight of the 50 wave-1 master notes fail the merge gate on length: they were merged before the rule against
compressing, and hold about half the words of their segment notes and sometimes half the equation rows. The proposal
to treat the segment notes as the record was tested before it was adopted and failed: verification of all 237 segment
notes found 1,074 of 7,726 sampled claims wrong or unsupported (13.9%), 410 of them material by the verifiers' count
(5.3%), and 422 of 2,543 page checks failed. The verifiers corrected 1,337 statements. One segment (1.12.378, segment
2) carried six statements from outside the document and was rewritten from the pages.

The master note is the record for a long document. A segment note is a fuller supplement that has had one sampled
verification; anything taken from it and not from the master note needs its own page check.

## Wave 1 brought to the wave-2 standard

Second transcription was run on all 181 wave-1 notes: 3,814 rows matched, 74 differed, 66 note rows were corrected and
17 added. One agent cannot transcribe a document of 100 pages or 260 rows a second time; three such documents were
completed by segment shares. Twelve wave-1 short notes failed a tightened gate and were repaired. Final verification of
the 131 wave-1 short notes: 153 of 3,096 sampled claims wrong or unsupported (4.9%), 59 of 972 page checks failed.

## Last verification of each group

| Notes | Sampled claims wrong or unsupported |
| --- | --- |
| 131 wave-1 short papers | 153 of 3,096 (4.9%) |
| 126 wave-2 short papers | about 7.1% (203 of 2,851 over all 137 wave-2 notes) |
| 61 long-document master notes | 185 of 2,033 (9.1%) |
| 237 segment notes, before the verifiers' corrections | 1,074 of 7,726 (13.9%) |

These are raw verifier counts. Adjudicated samples put material errors near 1.7% for wave-1 short papers, 1.8% for
wave 2 and 2.3% for long documents, against the bar of 2%; the rate of any error is above the 5% bar in every group
but the first.

## Cross-check by a second model

Codex read the extracted text and the note for the 203 model papers: 17,495 rows, 14,814 agree (85%), 1,047 disagree
(6%), 1,634 cannot tell from text, 2,703 omissions listed. It reads the text layer only, so its list is a set of leads;
`briefs/RECONCILE.md` takes each disagreement and each omitted equation, constant, simulation or integration method to
the page image.

## Catalog metadata

Title, authors, year, venue and DOI were read from each paper's own pages (`../metadata-corrections.tsv`). In the nexus
catalog, 89 entries had an empty author, year or DOI filled and 33 had a year or author corrected. Thirty entries keep
a later publication year than the report or preprint in the file prints. Five works are indexed twice; the pairs are
in the table and nothing was merged.

## Codex cross-check, reconciliation and second pass

Codex read every note against its paper. Each disagreement, omission and unresolved row was then settled against the page images by an agent.

Model papers (203): the note was wrong in 1,077 settled disagreements and Codex in 175; 71 were already fixed and 6 had both wrong. 1,382 of 2,703 reported omissions were added, 101 of 328 statements Codex could not find were removed, and 100 of 985 unresolved rows were corrected. Two notes needed no change.

Other papers (115): the note was wrong in 429 and Codex in 81. 469 of 1,076 omissions were added, 16 of 158 unfound statements removed, 47 of 451 unresolved rows corrected.

The earlier sampled verifications, done by the same model that wrote the notes, had put material errors near 2 percent. Codex found about three times that.

Second Codex pass on the 203 corrected model notes, 200 compared (three outputs came back empty and were rerun): disagreements fell from 1,038 of 17,301 rows (6.0 percent, 5.2 per paper) to 436 of 19,258 (2.3 percent, 2.2 per paper); omissions from 2,672 to 2,127. The bar set before the run was 1.5 disagreements per paper for "the corrections held" and 3 for "they did not"; 2.2 is between them. Fourteen notes had more disagreements on the second pass than the first. The second-pass disagreements have not been settled against the page.

## Records, guides and analyses

One record per paper (318) was written from the reconciled note. The 19 family guides and four analyses were written from the records and notes. A sampled review found 186 of 1,006 statements wrong or unsupported (18.5 percent). A full check of all 7,696 statements then found 495 wrong and 277 unsupported and made 1,002 corrections. A further pass checked 773 claims that a work is absent from the collection and corrected 139: most were technical reports held under an earlier year than the cited journal paper. The records themselves have not been verified separately.

## Second-pass disagreements settled against the page

Each second-pass disagreement, omission and unresolved row for the 202 model papers with a second-pass result was settled against the page images. The note was wrong in 558 cases and Codex in 189 (the count includes errors found while checking statements Codex could not find and rows it could not decide). 232 of the 558 were in text the first reconciliation had written or changed. 630 of 2,157 listed omissions were added, 56 of 333 unfound statements removed and 74 of 1,095 unresolved rows corrected. The corrections of this round have not been cross-checked.

## Merge repair of the long-document masters

28 master notes failed the merge gate: the merge had kept about half the segments' words and in some documents fewer equation and parameter rows. For each, agents went through the segment notes two at a time, in order, and restored what the master lacked; the page image settled every conflict; a separate agent then checked the additions against the page images.

Across the 28: 56 equation rows, 56 parameters and 1,878 statements added; masters grew from 225,466 to 293,699 words. In 41 conflicts settled on the page the master was wrong 37 times and the segment 18 (agents' counts). The check found 100 of 1,184 sampled additions wrong or unsupported (8.4 percent), 5 material, and corrected them.

20 of 28 now pass the gate. The eight that do not: 1.12.373, 1.12.381, 1.12.384, 1.12.408 and 1.12.577 fail only on the table-row count, and the agents report that the segments' extra rows are repeats, table rows or "none on these pages" lines; a count of distinct equation tags agrees for 1.12.373, 1.12.408 and 1.12.577. 1.12.398 is 849 words under the length threshold with nothing left to add. For 1.12.401 and 1.12.565 the agents report combined and repeated rows, and that has not been checked independently; 1.12.565 has 311 master rows against 487 in its segments.

The ten adjudicated errors that had been left unfixed were checked on the page: four were already correct in the notes, five were corrected, and one (1.12.370 Eq. 39, second operator on p. 13) cannot be read from the page and stays hedged.


## Row check, third cross-check, record rebuild and rubric (2026-12-23)

Row check of the two masters whose merge-gate failure had not been checked independently. 1.12.565: of 503 segment equation rows, 322 present in the master, 125 inside combined rows, 3 repeats, 12 missing and added; 40 rows differed from the page and were corrected; a verifier found 60 of 60 sampled verdicts right and 54 of 55 changed rows matching the page. 1.12.401: nothing missing. The eight remaining merge-gate failures are the gate's row and word counts, which do not model combined rows.

Third Codex pass on 40 model papers drawn at random (seed 20261223): disagreements per paper 5.7, 3.1 and 1.5 over the three passes (6.2, 3.2 and 1.5 percent of rows); 21 of 40 notes had none on the third pass. The 59 third-pass disagreements were not settled against the page.

All 318 records were rebuilt from the current notes. Comparing the two builds on the 106 notes that had not changed: 15 port verdicts, 4 kinds and 50 family lists differed. The record brief named the verdicts without defining them. A rubric was written and applied to every record:

- not-a-model: the paper prints no model equations to build.
- no: the paper is about a model whose equations are not in this paper.
- partly: the equations are in the paper and at least one constant, kernel, input, initial condition or numerical procedure is not.
- yes: the headline simulation is fully specified on the page.

The rubric moved 60 verdicts and 55 kinds on the 288 records the two builds had agreed on. Family lists are the union of the two builds. Under a first form of "yes" (any one reported simulation fully specified) ten papers qualified from the notes; a page check left five, each on a small worked example or closed-form curve, so the rule was changed to the headline simulation. Counts now: partly 209, no 31, not-a-model 78, yes 0 in the records. The port ranking's page check (below) finds two papers with nothing missing for the headline it chose (Land and McCann 1971, a hand calculation; Carpenter 1997, a worked example the paper's analytic results lead to); the records keep them at partly with that note.

Guides: 71 papers added to the guides of families they were newly assigned to (18 skipped as passing mentions). A recheck of all 8,244 statements in the 23 guides and analyses against the current notes and records found 700 wrong and 136 unsupported and made 847 corrections; 389 kind or verdict words were aligned with the records; 52 of 546 page checks failed.

## Port ranking

For the 209 papers with printed equations, an agent named the headline simulation and listed what it needs that the paper does not print, sorting each item by whether a held paper supplies it. From the notes: 2,048 items missing, 139 supplied by a held paper, 616 with a named source not held or not showing the item, 1,293 with no source; 98 papers print all the headline's equations; 176 print a quantitative target. For 15 papers the agent took an earlier "Port verdict check" example as the headline, so the 22 top-ranked papers and 8 others were redone against the page images with the headline chosen from the abstract and first results figure; several moved by three or more items (Fiala, Grossberg and Bullock 1996 from 1 missing to 23). After the page check the totals are 2,096 missing and 140 supplied by a held paper, the figures port-ranking.md states. port-ranking.md gives both tables; only the first 30 rows are page-checked. Generators: pipeline/build_index.py and pipeline/build_ranking.py.

Found along the way: 1.12.454 (LIST PARSE) prints conflicting values for b (.2 in Table 3, .7 beside eq. 3) and for the noise (variance .015, SD .015, variance .23); 1.12.455 is a 2006 technical report with the same title that prints 22 LIST PARSE equations, and whether it differs from 1.12.454 is open; 1.89.1 and 1.12.363 are the same paper.

## Third-pass disagreements settled, and the LIST PARSE comparison (2026-12-23)

The third Codex pass on the 40 sampled model papers was settled on the page. Agents' counts, which include rows Codex could not decide and omissions as well as the 59 tallied disagreements: note wrong 101, Codex wrong 36, already fixed 1; 91 of 484 listed omissions added; 5 unfound items removed; 67 corrections the agents called material; 41 of the 101 note errors were in text an earlier reconciliation had written. The share of errors that sit in corrected text has not fallen (42% on the second pass, 41% here).

The method pages were checked number by number against this file, the README and port-ranking.md: 95 numbers, one wrong, one unsupported, twelve passages corrected, most of them claims about lamina's ports that no catalog source states.

The printed conflicts in LIST PARSE (1.12.454) were compared, read-only, with lamina's port. The port takes b = 0.7 (eq. 3 and A.3) and keeps Table 3's 0.2 as a tested alternative; it takes the noise as SD .015 (A.2), with a sensitivity row for the variance reading, and has no record of Table 3's variance .23. Choices with no record: explicit Euler where the paper says fourth-order Runge-Kutta (the step itself is not printed), the zero initial state, and volition raised at unit 10 in the standard recall configuration. The recall cue is placed at L*5+5, five units later than either printed reading if the first onset is at 0; the indexing was not checked. Monkey b (2.3 in A.3, 2 in Section 5.11) was not located in the port. The 2006 report (1.12.455) has no Table 3, so b = .2 and variance .23 appear only in 1.12.454. Nothing in the port was changed.

## Port ranking checked against the page for the remaining papers (2026-12-23)

The other 179 ranking rows were redone against the page images with the same brief; 208 of the 209 results are now page-checked (1.12.532 is not). Totals after the check: 2,071 items missing, 136 supplied by a held paper. port-ranking.md is rebuilt and now has one page-checked table and one row decided from the note. The check changed the headline for 53 of the 179 papers. Papers new to the top of the ranking: Grossberg 1976 (1.12.278) and Georgiopoulos et al. 1996 (1.12.292) at 0 and 2 missing, both with a proof as the headline and no simulation; Chelian and Carpenter 2005 (1.89.19) at 2; Tan 1995 (1.12.268), Carpenter 2003 (1.89.24, a specification with no simulation) and the 2006 LIST PARSE report (1.12.455, Figure 6 serial recall) at 3.

## Second Codex pass on the 115 other notes (2026-12-23)

Codex reread the 115 notes outside the model-paper set after their first correction. Disagreements fell from 329 of 5,074 rows (6.5%, 2.9 per paper) to 122 of 5,590 (2.2%, 1.1 per paper); listed omissions from 1,069 to 905. The second-pass disagreements were settled on the page. Agents' counts, which include rows Codex could not decide: note wrong 335, Codex wrong 126, already fixed 8; 207 of 915 listed omissions added; 22 unfound items removed; 202 corrections called material; 119 of the 335 note errors (36%) were in text the first reconciliation had written. Every note has now had two cross-model rounds, and a random 40 of the model-paper notes a third. No Codex pass has been run on these 115 since this correction.

## Records and guides brought up to the corrected notes (2026-12-23)

155 notes had changed since the records were built. Each record was updated in place against its note, field by field, with kind and verdict held unless a corrected fact changed the deciding fact; the records were not re-derived, because a full rebuild had changed the verdict of one unchanged paper in seven. 154 records changed. Four verdicts moved: 1.12.245, 1.12.289 and 1.12.366 from no to partly (the corrected notes show printed equations), and 1.12.492 from not-a-model to no. No kind moved. Counts now: partly 212, no 29, not-a-model 77. The three papers new to partly have no port-ranking entry.

Every statement in the guides and analyses about one of the 155 papers was then rechecked against the current note and record: 3,533 statements, 414 wrong, 139 unsupported, 575 corrections. papers.md, port-state.md and port-ranking.md were regenerated. Open from the agents' flags: the kind of 1.12.492 (its note calls it experimental data, the record says theory without equations), and counts in guide scope paragraphs were corrected only where an agent's papers touched them.

## Closing items and the build order (2026-12-23)

The four papers without a checked ranking entry were page-checked (1.12.532 at 18 missing, 1.12.245 at 19, 1.12.289 at 8, 1.12.366 at 7); the ranking covers all 212 papers with printed equations: 2,105 items missing, 154 supplied by a held paper. The kind of 1.12.492 was settled as experimental data from the paper's text (five psychophysics experiments; the association field is given in words and one diagram). A stray pre-audit copy of one note was removed.

build-order.md orders new builds and rechecks of existing ports. It rests on one read-only assessment per candidate for 16 papers (gap cost, kit fit term by term against the kit source, effort, dependencies) and a survey of the seven circuits already ported. The assessments are single-agent and unreviewed, and no code was run.

A final Codex sample was run on a random 40 of the 318 notes (seed 20261224). Eighteen runs returned a tally: 9 disagreements in 1,101 rows (0.8%), 12 of the 18 notes with none. The other 22 runs returned no tally and were not rerun, and the 9 disagreements were not settled. The catalog work ends here.
