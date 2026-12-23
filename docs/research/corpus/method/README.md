# How the paper catalog was checked

lamina ports published models from the Grossberg school of cortical theory into one Java kit. An earlier round of
ports rested on papers that had been skimmed, and some claims about figures and equations had been made without the
page being viewed. The [repository postmortem](../../../postmortem/2026-12-21-repo-postmortem.md) gives that account.

The catalog in this folder describes the 318 papers in the project's paper collection. It was built so that each
statement about a paper can be checked against a page. This section describes the process. The
[checks and their results](checks.md) page gives what each check measured, and the [literature](literature.md) page
gives what the catalog says about the published models and what that means for a port.

The process was also an experiment. Each check was measured against the others, and several earlier checks turned out
to miss errors that a later check found. The numbers that follow are the measurements, not an assessment of the
final notes.

## Scope

The papers were split into two waves: 181 in the first and 137 in the second. The second wave was 126 short papers
and 11 long documents. A document of 45 pages or more was cut into segments of about 18 pages, and each segment was
read on its own before the segments were merged. The first wave used about 396 million subagent tokens. A dry run on
five papers estimated the second wave at 230 to 260 million ([plan](../pipeline/PLAN.md)).

## The stages

Each paper went through the stages in order. Every stage writes its files before the next starts.

| Stage | What it does | Checked by |
| --- | --- | --- |
| 0. Work list | Finds every PDF, counts pages and cuts long documents into segments. | Every PDF found and every text layer present |
| 1. Reading | Reads the paper and writes a note. Each page of a segment is viewed as an image. | Sections present, a minimum number of words per page, the reader's last words matched to the text |
| 2. Merge | Joins the segment notes of a long document into one master note. | Master equation table and word count against the segment notes |
| 3. Page audit | Checks every equation row, numeric value and absence claim against the page image. | Each page has an image and a view line; equation rows cover the equation tags in the text |
| 3b. Second transcription | A second agent transcribes every equation and tabulated constant without seeing the note, then the two tables are reconciled on the page. | Second table present and of comparable length |
| 4. Prose audit | Checks each sentence of the other sections against the full text. | Audit section and its counts present |
| 5. Verification | An independent reader reads the paper, then checks 20 claims, five of them on page images. | Verification report and counts present |
| 6. Cross-model check | A second model, Codex, reads each note against the extracted text of its paper. Model papers only. | A tally line is present |
| 7. Adjudication | A sample of the verdicts from stages 5 and 6 is settled on the page image. | None |
| 8. Report | The numbers per paper and in total. | None |

The checks are scripts that read the files. An agent's report that its work passed does not count as a pass. A paper
that fails a check goes back through that stage once with the list of failures, and a second failure marks the paper
as failed at that stage. A check can itself be wrong. In the dry run, a rule that counted list numbers as equation
labels stopped a long document twice; the rule was narrowed and the document then passed.

Stage 3b was added after the dry run, because equation errors were surviving a page audit by one agent. Stage 6 was
run only on papers with a model, which is 203 of the 318.

## Reading the numbers

The figures come from three kinds of measurement. A sample of claims was checked by an independent reader, and the
sample's errors were then settled on the page by an adjudicator. Every note was compared with its paper by a second
model. And for the equations and constants, a second transcription was compared row by row with the note and each
difference was settled on the page.

The catalog's own summary of how far to trust a statement is in the [corpus README](../README.md#how-far-to-trust-a-statement).
The short version is that a statement is a lead with a page number, and that statements about what a paper does not
print were the weakest kind throughout.
