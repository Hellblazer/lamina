# What the catalog says about the literature

The catalog covers 318 papers. The pipeline treated 203 of them as model papers and 115 as other papers; the second model read all 318. 209 papers
print model equations and are ranked in the [port ranking](../port-ranking.md). Each record was given one of
four verdicts by the written rubric in the [pipeline plan](../pipeline/PLAN.md):

- not-a-model: the paper prints no model equations to build.
- no: the paper is about a model whose equations are not in this paper.
- partly: the equations are in the paper and at least one constant, kernel, input, initial condition or numerical
  procedure is not.
- yes: the headline simulation is fully specified on the page.

The records now stand at 209 partly, 31 no, 78 not-a-model and no yes.

## What the verdicts show

Most of the papers that print equations are rated partly. The equations are on the page, but a constant, an input or
an integration method is not, so the headline simulation cannot be fully specified from its own pages. No record has a headline
simulation that its own pages fully specify under the records' rule, so no record is rated yes.

The rule for yes was first written for any one reported simulation. Under that rule ten papers qualified from the notes.
A page check left five, each on a small worked example or a closed-form curve, so the rule now asks about the headline
simulation. Two papers that the ranking's page check finds with nothing missing for their headline, Land and McCann
(1971) and Carpenter (1997), are kept at partly under the records' rule, with a note saying why. A third, Grossberg
(1976), is also rated partly; its record says the paper gives no numerical values for its constants and reports no
numerical simulation.

The gaps that recur in the records are the ones the ranking counts. The integration method is named or implied but not
stated. Parameters appear in an equation with no value. Initial conditions, input levels, random seeds and stopping
rules are not given.

## What this means for a port

A constant, equation or integration method from this catalog is a lead with a page number. Read the page before it goes
into code or a design record. The [corpus README](../README.md) says the same of every statement in the catalog.

Where a paper states no integration method, the port has to choose one, and the choice belongs in the record.
Where a paper prints an equation and leaves a constant unvalued, the port needs a value from somewhere the project can
name.

One paper in the collection prints conflicting values for quantities a port would use. 1.12.454 (LIST PARSE) gives two
values for its layer 6 feedback gain and conflicting values for its noise. Read the page for both before using either.
A read-only comparison with lamina's port found that it takes the gain b as 0.7, keeps 0.2 as a tested alternative,
and takes the noise as a standard deviation of 0.015, with a sensitivity row for the variance reading. Some of the
port's choices have no record, among them explicit Euler where the paper says fourth-order Runge-Kutta, and the timing
of its recall cue has not been checked.

A "not printed" statement is a claim about the pages the readers viewed. The page-view log in each note lists those
pages, and statements that a paper does not print were the weakest kind throughout the checks.

## Papers closest to buildable

The [port ranking](../port-ranking.md) lists, for each of the 209 papers with printed equations, the headline simulation
and the items it needs that the paper does not print. Papers are ordered by equations complete first, then by the
number of items with no held source, then by the number missing. The table below gives the first ten rows of its
page-checked table.

208 of the 209 rows are checked against the page images; 1.12.532 is not, and it is listed apart as decided from the
note. The page check moved several papers by three or more items.

| Paper | Tumbler | Missing | What is missing |
| --- | --- | --- | --- |
| Grossberg 1976: Adaptive pattern classification and universal recoding, I (headline is a theorem; no simulation) | 1.12.278 | 0 | nothing |
| Land and McCann 1971: Lightness and Retinex theory | 1.12.566 | 0 | nothing |
| Carpenter 1997: Distributed learning, recognition, and prediction by ART and ARTMAP | 1.89.23 | 0 | nothing |
| Georgiopoulos et al. 1996: Order of search in fuzzy ART and fuzzy ARTMAP (headline is a proof; no simulation) | 1.12.292 | 2 | choice after a reset; tie between nodes with equal choice values (both supplied by a held paper) |
| Bradski et al. 1994: STORE working memory networks | 1.12.271 | 2 | integration method, step size, tolerance, run length and stopping rule; input durations and intervals for the seven-input run |
| Grossberg et al. 1997: Neural dynamics of variable-rate speech categorization | 1.12.311 | 2 | input pulse amplitude; random seed for silences and noise |
| Grossberg et al. 1997: Neural control of interlimb oscillations I | 1.12.411 | 2 | pulse input level; solver tolerances and output sampling |
| Chelian and Carpenter 2005: DISCOV, a neural model of colour vision | 1.89.19 | 2 | double opponent II gain; the rectification operator |
| Tan 1995: Adaptive Resonance Associative Map | 1.12.268 | 3 | iris data set; mapping of the four features into [0,1]; match-tracking step |
| Ajemian et al. 2001: A model of movement coordinates in the motor cortex | 1.12.273 | 3 | ellipse geometry; speed law of the elliptical traversal; normalized synergy of the sample cell |

Pack et al. (2000), on smooth pursuit control, is also at 3 missing and is the eleventh row. Ties are listed in the
order the ranking gives them. Of the ten, only Georgiopoulos et al. has items supplied by a held paper.
