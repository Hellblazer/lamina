# What the checks measured

Each check below was run on the whole catalog or on a sample, and several found errors that the check before had
missed. The figures are from the [plan](../pipeline/PLAN.md), which records every stage and its numbers, and from the
[port ranking](../port-ranking.md) where stated. Where the plan has several figures for one measurement, the later
section is used.

## Sampled verification

The first measurement was a sample of claims checked by an independent reader from the same model family as the
writers. The reader read the paper, then checked twenty claims, five of them on page images. The rate below is the
share of sampled claims the reader marked wrong or unsupported.

| Group | Sampled claims wrong or unsupported |
| --- | --- |
| 131 wave-1 short papers | 4.9% (153 of 3,096) |
| 137 wave-2 notes (126 short papers, 11 long documents) | about 7.1% (203 of 2,851) |
| 61 long-document master notes | 9.1% (185 of 2,033) |
| 237 segment notes, before the verifiers' corrections | 13.9% (1,074 of 7,726) |

A sample of these verdicts was then settled on the page. Adjudication put material errors, the kind that would mislead
a port or a citation, at about 1.7% for wave-1 short papers, 1.8% for wave-2 short papers and 2.3% for long
documents, against a bar of 2%. Any error, material or not, was above the 5% bar in every group except the first. In
the wave-1 adjudication, 31% of the 72 verdicts checked were material, 51% minor, 10% wording only and 7% wrong on the
verifier's side.

## Cross-check by a second model

The second measurement had Codex read every note against the extracted text of its paper and list each disagreement,
each omitted equation, constant, simulation or method, and each row it could not decide. Every item was then settled
on the page image. The figures below cover the 203 model papers and the 115 other papers.

| Papers | Note wrong | Codex wrong | Already fixed | Both wrong | Omissions added |
| --- | --- | --- | --- | --- | --- |
| 203 model papers | 1,077 | 175 | 71 | 6 | 1,382 of 2,703 |
| 115 other papers | 429 | 81 | not reported | not reported | 469 of 1,076 |

Where the page showed one side wrong, it was the note in about 1,500 of the roughly 1,750 disagreements settled. The sampled
verification had put material errors near 2 percent. The cross-check found about three times that. Across both groups
about 1,850 omitted items were added to the notes.

## Corrections introduced errors

The corrected notes were then checked again. Codex compared 200 of the 203 corrected model notes a second time.
Disagreements fell from 1,038 of 17,301 equation rows and parameters (6.0%, or 5.2 per paper) to 436 of 19,258 (2.3%,
or 2.2 per paper). Omissions fell from 2,672 to 2,127. Fourteen notes had more disagreements on the second pass than on
the first.

The plan set two bars before the second pass. An average of 1.5 disagreements per paper would mean the corrections had
held, and 3 would mean they had not. The result of 2.2 is between the two.

The disagreements of the second pass were then settled on the page. The note was wrong in 558 cases and Codex in 189.
Of the 558, 232 were in text that the first round of corrections had written or changed. That is about 42 percent of
the errors confirmed in the second round. The corrections had introduced errors of their own.

## Three passes on a random sample

A third Codex pass ran on 40 model papers drawn at random. Disagreements per paper were 5.7, 3.1 and 1.5 over the three
passes, which are 6.2, 3.2 and 1.5 percent of rows. 21 of the 40 notes had no disagreement on the third pass.

## Settling the third pass

The third pass on the 40 sampled papers was then settled on the page. The agents' counts include rows Codex could not
decide and omissions, as well as the 59 tallied disagreements. The note was wrong in 101 cases and Codex in 36, and one
item was already fixed. Of 484 listed omissions, 91 were added to the notes. 5 unfound items were removed, and the
agents called 67 corrections material.

Of the 101 note errors, 41 were in text that an earlier reconciliation had written. The share of errors in corrected
text has not fallen: it was 42 percent on the second pass and 41 percent here.

## Row check of the long-document masters

Two masters had failed the merge gate on row count and had not been checked independently. For 1.12.565, the 503
segment equation rows were compared with the master. 322 were present in the master, 125 sat inside combined rows and 3
were repeats. 12 were missing and were added, and 40 rows differed from the page and were corrected. A verifier found
60 of 60 sampled verdicts right and 54 of 55 changed rows matching the page. For 1.12.401 nothing was missing.

## Record build and the rubric

All 318 records were rebuilt from the current notes, and the two builds were compared. On the 106 notes that had not
changed, 15 port verdicts, 4 kinds and 50 family lists differed. About one verdict in seven was unstable before any
rubric was applied. The records' brief had named the verdicts without defining them, so a written rubric was applied to
every record:

- not-a-model: the paper prints no model equations to build.
- no: the paper is about a model whose equations are not in this paper.
- partly: the equations are in the paper and at least one constant, kernel, input, initial condition or numerical
  procedure is not.
- yes: the headline simulation is fully specified on the page.

The rubric moved 60 verdicts and 55 kinds on the 288 records the two builds had agreed on. Family lists are the union of
the two builds. Counts in the records now stand at 209 partly, 31 no, 78 not-a-model and no yes.

An earlier form of yes, under which any one reported simulation had to be fully specified, qualified ten papers from
the notes. A page check left five, each on a small worked example or a closed-form curve, so the rule was changed to ask
about the headline simulation alone.

## Guide recheck

The 23 guides and analyses were checked statement by statement against the current notes and records. A recheck of all
8,244 statements found 700 wrong and 136 unsupported, 836 in all, and 847 corrections were made. 389 kind or verdict
words were aligned with the records. 52 of 546 page checks failed.

## Port ranking

For the 209 papers with printed equations, an agent named each paper's headline simulation and listed what it needs that
the paper does not print. Each item was sorted by whether a paper held in the collection supplies it. From the notes,
2,048 items were missing, 139 were supplied by a held paper, 616 had a named source that is not held or does not show
the item, and 1,293 had no source. 98 papers print all the equations of the headline, and 176 print a quantitative
target.

The headline choice for 15 papers came from an earlier example, so the top-ranked papers and some others were redone
against the page images, with the headline chosen from the abstract and first results figure. The page check moved
several papers by three or more items. Fiala and colleagues (1996) went from 1 missing item to 23.

The other 179 rows were then redone against the page images with the same brief, and the check changed the headline
for 53 of those 179 papers. 208 of the 209 rows are now page-checked; 1.12.532 is not. Across all 209 papers, 2,071
items are missing and 136 of them are supplied by a held paper. The [ranking file](../port-ranking.md) gives the
page-checked table and the one row decided from the note.

## Found along the way

Some findings from the process matter for a port. 1.12.454 (LIST PARSE) prints conflicting values
for the layer 6 feedback gain b (0.2 in Table 3, 0.7 beside equation 3) and for the noise (variance 0.015, standard
deviation 0.015, and variance 0.23). 1.12.455 is a 2006 technical report with the same title that prints 22 LIST PARSE
equations, and whether it differs from 1.12.454 is open. 1.89.1 and 1.12.363 are the same paper.

## Open items

These are the parts of the process that the plan records as unverified, incomplete or open. Each is stated as the plan
or the corpus README states it.

- The corrections from the second-pass settlement have not been cross-checked.
- The port ranking's row for 1.12.532 is decided from the note and has not been checked against the page.
- Eight long-document masters still fail the merge gate. The plan attributes this to the gate's row and word counts,
  which do not model combined rows. The row check above covered 1.12.565, where it found and corrected the missing rows,
  and 1.12.401, where nothing was missing.
- The equation 39 of 1.12.370 cannot be read from the page, and it stays hedged.
- 1.12.454 and 1.12.455 are open, as described above.
- The records were reduced from the corrected notes by one reader each and were not separately verified.
- The error rate after the note corrections has been measured only by the second Codex pass and the third-pass sample.
  The corpus README gives its own estimate of the live error rate in model-paper notes, which it describes as an
  estimate and not a measurement.
- Codex reads the extracted text layer only, so its list is a set of leads, not findings.
- One agent cannot transcribe a document of 100 pages or 260 rows a second time. Three such documents were completed by
  sharing the segments among agents.
- The guides and analyses were checked statement by statement against the notes. The corpus README puts them at about
  the reliability of the notes and no better. Statements that a paper does not print were the weakest kind throughout.
