---
title: "Printed equations as the spec: from figure reproduction to fidelity plus qualitative claims"
id: RDR-100
type: Architecture
status: accepted
priority: high
author: lamina
reviewed-by: self
created: 2026-12-09
accepted_date: 2026-12-09
related_issues: [lamina-iyv]
---

# RDR-100: Printed equations as the spec

## Problem Statement

RDR-093 to RDR-099 judged the kit by whether it reproduced published figures. Where it did not, we searched for
the parameter or method difference that would close the gap. That search has now run out of places to look, and
it has started to bend our code toward the figures.

#### Gap 1: The papers do not specify the models that drew their figures

No original simulation code survives for LIST PARSE, KG14, cARTWORD or LAMINART, and the three relevant theses
are embargoed or not online (T2 `dyad_rdr/unprinted-values-scour-2026-12-09`). Full reads of every chunk of each
paper and its tech reports found:

- G08 (Grossberg & Pearson 2008): at the printed constants the learning gate sits near 1e-6, so Fig 13 cannot
  show learned weights; the paper also contradicts itself (b = .7 in the appendix, .2 in Table 3). T2
  `ledger-g08-2026-12-09`.
- LAMINART (Raizada & Grossberg 2001): our code matches every printed equation and value; the shape misses of
  RDR-096 to 098 lie in method the paper never states (integrator, stopping rule, grid edge, V2 scaling). T2
  `ledger-laminart-2026-12-09`.
- KG14 (Kazerounian & Grossberg 2014): the four masking gains are unprinted. T2 `ledger-kg14-2026-12-09`.

#### Gap 2: Fitting to figures produced a field the figures themselves reject

RDR-094 fitted KG14's gains (CHOSEN) to selection. Fig 6A puts the chunks without item 1 at about -0.2e-4;
CHOSEN puts them 13,600 times deeper. The closing test (`docs/masking-field/kg14-gain-refit/`, result e7d897e,
outcome O4a) found 231 of 1,276 gain points that match Fig 6A and none that also selects at 64 and 205 chunks.
Under the printed model no setting of the four free gains gives both.

## Decision

1. Each paper's printed equations and constants are the spec. The kit implements them faithfully, term by term,
   as CLAUDE.md's ODE-fidelity rule already requires.
2. Where print is silent, the kit's choice is recorded as a reading, as RDR-095's I/T classes already do. Where
   print and a figure disagree, the disagreement is recorded as a finding. Neither is fitted away.
3. Figure values are reported, never used to fit parameters. A study scores the paper's qualitative claims,
   quoted from print and stated in pairs (what must happen and what must not).
4. No further searches for unprinted parameters or method levers are opened to close a figure gap.

## Consequences

- CHOSEN stays the kit's KG14 field, labelled as failing Fig 6A (the O4a consequence in the re-fit protocol).
- RDR-099 continues. Its fidelity outcomes test the printed learning laws, which fits this rule. Both learning
  sums move to the printed all-items reading under lamina-fs7.14. Criteria that score a figure's shape become
  report-only when that amendment is written.
- lamina-1qb (LAMINART leads) is not pursued as figure fitting. It stays parked unless a LAMINART circuit is
  needed for other work.
- Closed RDRs and their post-mortems are not re-scored.

## Alternatives Considered

Continue reproducing figures with unprinted-method levers: rejected, Gap 2 shows where it leads. Ask the authors
for code: excluded. Drop the papers as the spec: rejected, the printed equations are the theory this library
exists to carry.

## Revision History

- 2026-12-09: created, short form by decision; the longer four-phase draft was cut before it was written.
- 2026-12-09: accepted as written, without a formal gate, by owner decision (the nx accept command refuses without a gate record; status set by hand).
