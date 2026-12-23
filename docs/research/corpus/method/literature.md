# What the catalog says about the literature

The catalog covers 318 papers. The pipeline treated 203 of them as model papers and 115 as other papers; the second model read all 318. 209 papers
print model equations and are ranked in the [port ranking](../port-ranking.md). Each record was given one of
four verdicts by the rubric that the [paper index](../papers.md) states:

- not-a-model: the paper prints no model equations to build.
- no: the paper is about a model whose equations are not in this paper.
- partly: the equations are in the paper and at least one constant, kernel, input, initial condition or numerical
  procedure is not.
- yes: the headline simulation is fully specified on the page.

The records now stand at 209 partly, 31 no, 78 not-a-model and no yes.

## What the verdicts show

Most of the papers that print equations are rated partly. The equations are on the page, but a constant, an input or
an integration method is not, so the paper's simulations cannot be rerun from its own pages. No record has a headline
simulation that its own pages fully specify under the records' rule, so no record is rated yes.

The rule for yes was first written for any one reported simulation. Under that rule ten papers qualified from the notes.
A page check left five, each on a small worked example or a closed-form curve, so the rule now asks about the headline
simulation. Two papers that the ranking's page check finds with nothing missing for their headline, Land and McCann
(1971) and Carpenter (1997), are kept at partly under the records' rule, with a note saying why.

The gaps that recur in the records are the ones the ranking counts. The integration method is named or implied but not
stated. Parameters appear in an equation with no value. Initial conditions, input levels, random seeds and stopping
rules are not given.

The lamina crosswalk gives a case from this catalog. The KG14 masking field paper (Kazerounian and Grossberg 2014)
states no integration method or step. The lamina port uses explicit Euler, with a step size chosen by a design record
([crosswalk](../lamina-crosswalk.md)).

## What this means for a port

A constant, equation or integration method from this catalog is a lead with a page number. Read the page before it goes
into code or a design record. The [corpus README](../README.md) says the same of every statement in the catalog.

Where a paper states no integration method, the port has to choose one, and the choice belongs in the record. The
cARTWORD assembly follows that rule. The paper it rests on prints no integration method, and the design record fixes
explicit Euler and marks the earlier step size as superseded ([crosswalk](../lamina-crosswalk.md)).

Where a paper prints an equation and leaves a constant unvalued, the port needs a value from somewhere the project can
name. Lamina marks such a constant as calibrated and records the rule that chose it.

One paper in the collection prints conflicting values for quantities a port would use. 1.12.454 (LIST PARSE) gives two
values for its layer 6 feedback gain and conflicting values for its noise. Read the page for both before using either.

A "not printed" statement is a claim about the pages the readers viewed. The page-view log in each note lists those
pages, and a statement of absence is the one kind the catalog's own review rated weakest.

## Papers closest to buildable

The [port ranking](../port-ranking.md) lists, for each of the 209 papers with printed equations, the headline simulation
and the items it needs that the paper does not print. Papers are ordered by equations complete first, then by the
number of items with no held source, then by the number missing. The table below gives the first ten rows of its
page-checked table.

Only the first 30 rows of the ranking are checked against the page images. The other 179 rows were decided from the notes
alone, and their order is approximate. The page check moved several papers by three or more items.

| Paper | Tumbler | Missing | What is missing |
| --- | --- | --- | --- |
| Land and McCann 1971: Lightness and Retinex theory | 1.12.566 | 0 | nothing |
| Carpenter 1997: Distributed learning, recognition, and prediction by ART and ARTMAP | 1.89.23 | 0 | nothing |
| Bradski et al. 1994: STORE working memory networks | 1.12.271 | 2 | integration method, step, tolerance and stopping rule; input durations and intervals for the seven-input run |
| Grossberg et al. 1997: Neural dynamics of variable-rate speech categorization | 1.12.311 | 2 | input pulse amplitude; random seed for silences and noise |
| Grossberg et al. 1997: Neural control of interlimb oscillations I | 1.12.411 | 2 | pulse input level; solver tolerances and output sampling |
| Ajemian et al. 2001: A model of movement coordinates in the motor cortex | 1.12.273 | 3 | ellipse geometry; speed law of the elliptical traversal; normalized synergy of the sample cell |
| Pack et al. 2000: A neural model of smooth pursuit control | 1.12.340 | 3 | initial state of cells and pursuit speed; sampling of the 200 MT cells; averaging window for Figure 5 |
| Bullock and Grossberg 1988: Neural dynamics of planned arm movements | 1.12.363 | 3 | GO amplitude for the Figure 19 run; integration method and step; run length and stopping rule |
| Pribe et al. 1997: Neural control of interlimb oscillations II | 1.12.410 | 3 | integration method for the ODE system; whether the time increment is the step; display threshold for Figure 8A |
| Mumford and Shah 1989: Optimal approximations by piecewise smooth functions | 1.12.565 | 3 | start state of the Figure 24 trajectory; integration method, step and tolerance; run length and stopping rule |

Carpenter et al. (1992), fuzzy ARTMAP, is also at 3 missing and is the eleventh row. Ties are listed in the order the
ranking gives them. None of the ten has an item supplied by a held paper.
