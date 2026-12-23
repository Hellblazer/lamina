# Catalog of the indexed paper collection

This folder describes the 318 papers indexed in the nexus collection `knowledge__art-papers`: what each paper is, what
its model needs before it can be ported, how the models descend from one another, and what the collection lacks. A
paper is named by first author and year with its tumbler, its address in the nexus catalog, for example Raizada and
Grossberg 2001 (1.12.354).

## Where to start

| Question | Document |
| --- | --- |
| What is in the collection? | `papers.md`: every paper by year, with kind, families and port verdict |
| What does a family of models contain and how did it develop? | `guides/`: one guide for each of 19 families |
| What should be built or rechecked next, and why? | `build-order.md`: an ordered list with gap costs, kit fit and fidelity targets |
| Which published model is closest to buildable from the page? | `port-ranking.md`: each paper's headline simulation and what it still needs |
| Which published model could be ported, and what does the port need? | `port-state.md`, then the family guide |
| Which paper and page defines a mechanism? | `mechanism-papers.md` |
| Which model extends which? | `model-lineage.md` |
| Which papers does a lamina package rest on, and which does it not use? | `lamina-crosswalk.md` |
| What is missing, held twice or thinly covered? | `gaps.md` |
| What did a review of this catalog find weak? | `critic.md` |
| How were the notes made and checked? | `pipeline/PLAN.md` |

`records/` holds one JSON record per paper; the tables are built from the records by script. `metadata-corrections.tsv`
compares the catalog's title, authors and year with what each paper prints.

## Years

Many files are technical reports that print an earlier year than the journal paper later work cites. The records and
`papers.md` give the year printed in the file. A work cited as Raizada and Grossberg 2003 is held as a 2001 report.
Before concluding that a work is absent, check `metadata-corrections.tsv`, which lists both years.

## How far to trust a statement

The catalog has three layers, and each was measured.

The notes are the base. Every paper was read in full with its pages viewed, then audited against the page images for
equations, values and absence claims, transcribed a second time blind, audited for prose, and verified by an
independent reader who sampled 20 to 30 claims. At the last such verification the share of sampled claims found wrong
or unsupported was 4.9% for 131 short papers of the first wave, about 7% for the second wave, and 9.1% for the master
notes of the 61 long documents. Adjudicated samples put errors that would mislead a port or a citation near 2%.

Those figures understate what was wrong. A second model (Codex) then compared every equation row and parameter of
every note with the paper's text, and each disagreement was settled on the page image. The note was wrong in about
1,500 of the roughly 1,750 disagreements settled, and about 1,850 omitted equations, constants, simulations and
methods were added. Verifiers of the same model family as the writers, sampling, had missed about five errors and
seven omissions per paper. The notes were corrected. A second Codex pass on the 203 model-paper notes still disputed 2.3% of rows, and settling those on the page found the note wrong about three times in four, with two fifths of the errors in text the first correction had written; the notes were corrected again. A third pass on a random 40 of them disputed 1.5% of rows, and those have not been settled. Codex was wrong in about a quarter of earlier disputes, so the live error rate in model-paper notes is probably near 1% of rows; that is an estimate, and the 115 other notes have had one round only. `pipeline/PLAN.md` has every figure.

Kind and port verdict in the records follow a written rubric (in `pipeline/PLAN.md`). Before the rubric, two reductions of the same unchanged note disagreed on the verdict for one paper in seven. No paper's headline simulation is fully specified by its own pages under the records' rule; `port-ranking.md` lists what each lacks, checked against the page for 208 of the 209 papers.

The records were reduced from the corrected notes by one reader each and were not separately verified.

The guides and analyses were written from the records and notes. A sampled review found 18.5% of their statements
wrong or unsupported; a full check of every statement against the notes then found and corrected a further 10%.
After that check they should be about as reliable as the notes, and no better. Statements about what is absent from
the collection were the weakest kind throughout.

What this means in use: a statement here is a lead with a page number. Before a constant, an equation or an
integration method from this catalog goes into code or an RDR, read the page. A "not printed" statement means the
readers did not find it on any page they viewed, and the page-view log in the note says which pages those were.

## What is not here

`notes/` holds the note on each paper and `segment-notes/` the notes on each part of a long document. The master note
is the record for a long document; a segment note is fuller, has had one sampled verification, and anything taken
from it alone needs its own page check. The page-check and verification reports are working files outside the
repository. The papers are in a DEVONthink database and are not redistributed. The summaries are in the catalog's own
words.
