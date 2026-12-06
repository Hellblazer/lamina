---
title: "LIST PARSE on the laminar kit, and list-chunk selectivity at scale"
id: RDR-094
type: Architecture
status: draft
priority: high
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-06
accepted_date:
related_issues: [ART-q1c2, ART-q1c2.1, ART-tvzs.15]
---

# RDR-094: LIST PARSE on the laminar kit, and list-chunk selectivity at scale

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template. Write for a smart reader who
> may not know the jargon; define terms on first use; simplified, never
> simplistic.

## Problem Statement

RDR-093 built a laminar cortical library (role kernels per cortical layer, pathway records, modules) and
proved it on one paper, cARTWORD (Grossberg & Kazerounian 2011). One paper cannot show that the kit is
general, and cARTWORD's masking field has only two list chunks. This RDR takes two of the three questions
RDR-093 left open (its section "Motivation this RDR does not close"): whether a second paper runs on the
same kernels, and whether a masking field built from them picks the right list chunk when there are many
chunks. Learning chunks from naive weights, the third question, is a separate RDR after a theory round.

A list chunk is a layer 2/3 cell that stands for one sequence of items held in working memory. A masking
field is a network of list chunks whose competition is meant to let the chunk for the whole stored list
suppress chunks for its parts and for longer lists. Selectivity is whether the winning chunk is the one
for the stored list: right item set (set selectivity) and right order (order selectivity).

### Enumerated gaps to close

#### Gap 1: LIST PARSE does not run on the laminar kit

`ListParseWorkingMemory`, `ListParseMaskingField` and `ListParseCircuit` (LIST PARSE, Grossberg & Pearson
2008, eqs 1-8) are separate classes with their own integration loops. They compute the same shapes as the
kit's layer 4 and layer 2/3 kernels, so the code exists twice (RDR-093, Consequences). Until LIST PARSE runs
on the kit with every `ListParse*` test passing unchanged, the claim that one canonical laminar circuit
serves both papers is untested in this code.

#### Gap 2: Longer chunks steal short lists, and nothing selects by order

At 15 to 325 chunks, both LIST PARSE open-loop fields give the right item set only when the list has at
least n-1 of the n items; for shorter lists a longer chunk that contains the list wins every time, and the
winning order is chance (`docs/masking-field/listparse-selectivity.md`). The LIST PARSE closed loop does
not fix either, and at the 205-chunk size (every ordered list of 1 to 4 items over 5) the published field
fails the same way (Research Findings, discovery 7). LP08 never claims exact selection over a full field.
The papers that do are CG87, which prints every constant but shows only 1- to 3-item sets over 5 items, and
KG14, which shows correct-size selection up to 3,609 chunks (1 to 4 items over 9) but leaves four constants
unprinted. CG87's field, reproduced at its corrected constants, fails at the 205-chunk size too (discovery
10). A KG14-shaped field with calibrated gains selects the exact list at 205 chunks but steals with
supersets beyond that (discoveries 12, 13). No published field selects exactly from 205 to 3,609 chunks
as printed.

#### Gap 3: Whole-step cost at the follow-on's sizes is unmeasured

RDR-093 measured the role-kernel step against a hand-fused oracle only at cARTWORD's size (about 4x) and
the factored masking pass alone at 205 and 3,609 chunks. The whole step at those sizes, which decides
whether the selectivity sweeps here are affordable and whether P2 (SIMD) is needed first, is unmeasured
(ART-tvzs.15).

## Relationship to Prior RDRs

*Scan the existing-RDR list BEFORE drafting. For each RDR whose title overlaps
this problem, read it and classify it. If the scan finds nothing, write one line
saying what you searched for — an unrecorded dead end is indistinguishable from
not having looked.*

- **Origin** — it created the thing you now want to change. Quote its stated
  rationale and say whether that rationale still holds. An expired rationale is
  the strongest evidence for the change.
- **Precedent** — it reached your diagnosis for a different scope and shipped.
  Cite it; your claim becomes proven rather than asserted, and this RDR argues
  the remedy generalises.
- **Adjacent draft** — unmerged and overlapping. Give an explicit scope-boundary
  table (which concern belongs to which RDR) and say how the two sequence.
- **Superseded** — this RDR replaces it. Say so and follow the supersede
  convention.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-NNN | Origin / Precedent / Adjacent draft / Superseded | [consequence] |

## Context

### Background

[How was this discovered? Current behavior, impact,
constraints.]

### Technical Environment

[Framework versions, dependencies, architecture,
related components.]

## Research Findings

### Investigation

Three research rounds read the masking-field literature from its origin to its latest descendant, and the
claims that bear on the design were checked against page images of the published PDFs. T2 records, project
`dyad_rdr`: `094-research-3a-masking-field-origins`, `094-research-3b-masking-field-descendants`,
`094-research-3c-page-verification`, `094-research-3-synthesis`. One measurement ran beside them:
`094-measure-1-normalization-probe` (`ListParseNormalizationProbeTest`).

Sources read:

- CG87: Cohen & Grossberg 1987, Applied Optics 26:1866-1891, Appendix A, eqs A11-A25, pp. 1888-1889, and
  Figs 3-7. The original masking field with every constant printed.
- CG86 and G88 (eq 52): the same field restated. Used to settle a printing inconsistency in CG87 (below).
- LP08: Grossberg & Pearson 2008, eq 5 (manuscript p. 97) and Appendix A.5 (p. 98). The field this code ports.
- KG11 (cARTWORD) and KG14: Kazerounian & Grossberg 2014, eqs 6-10 and section 7.1, pp. 10-12.
- GM00, G03, GK07, GK16: descendants; none prints a masking field with constants that differ from the above.
  The Kazerounian 2012 dissertation, which KG14 cites for its unprinted constants, could not be obtained.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| LP08 eq 5 | Yes, page image p. 97 | The port (`ListParseMaskingField`) matches term by term: bottom-up 20/(10+J), self .001J f1, inhibition 2[1+C] with f1 in the sum. The prose's "1/(10+J) increases" contradicts the printed equation; the equation is taken. |
| CG87 eq A25 | Yes, page images pp. 1888-1889 | A=1, B=1, D=4, L=10, f0=1, g0=16, CF=1088 (Figs 3-5: C=1, F=1088; Figs 6-7: C=.125, F=8704). Quadratic sigmoids. Bottom-up weights conserved per node (A11). |
| KG14 eq 6 | Yes, page images pp. 10-11 | A=.5, B=3, D=30, f0=.75, g0=1. E, F, L and H are not printed; the L-term weights for items outside J are not defined. |

### Key Discoveries

1. LP08 does not claim exact list selection over a full field (Documented). Its Fig 12 simulation (A.5,
   p. 98) is a small field whose chunks are nested subsets of one presented sequence, with W = .001 and
   learning on. Gap 2's measurements test a configuration no source says should work.
2. CG87 shows exact selection without learning (Documented). With learning off (ε = 0), each input pattern
   selects a node that receives pathways only from the active items, and two orderings of the same item set,
   which are two activity gradients across F1, select different nodes of that set (Figs 4c, 4d, 5a-c). F1
   has 5 items; F2 holds several randomly weighted copies of each 1-, 2- and 3-item set. Lists longer than
   3 items are not shown. In the partial-choice regime (Figs 6-7) supersets stay weakly active (.07, .007).
3. The mechanism CG87 uses has four parts, all printed (Documented): bottom-up weights that sum to 1 at each
   node (A11), so a node's total input measures how much of its own set is active; random weights within that
   budget (A14), so different nodes of one set prefer different orderings; self-excitation that grows with set
   size (D|J|); and normalized asymmetric inhibition |K|(1+|K∩J|) at a gain of CF = 1088.
4. LP08 keeps the shape of eq A25 and none of its magnitudes (Documented). Decay .1 against 1, self-excitation
   .001 against 4, inhibition 2 against 1088, Hill-3 sigmoids at 1e-6 against quadratic sigmoids at 1 and 16,
   and no bottom-up conservation.
5. KG14 shows correct-size selection for prefix inputs at 64 to 3,609 chunks without learning or parameter
   changes (Documented, section 7.1 and p. 12), but four of its constants are unprinted. It cannot be
   reproduced from print without fitting them.
6. CG87 contradicts itself in one place (Documented). Eq A25 prints |K∪J| in the inhibitory numerator and
   |K∩J| in its denominator; A20-A21 define the weight as 1+|K∩J|. CG86 prints ∩ in every place the term
   appears (eqs 9, 10, 18 and 19, page images pp. 15 and 19), so the ∪ is a misprint and ∩ is taken.
7. Conserved sites alone do not give exact selection at LP08's magnitudes (Verified, measure 1). Replacing
   20/(10+J) by g/|J| at two gains turns superset stealing into subset stealing: set-correct is 100% at one
   item and 0 at two to four in every field. The published coefficient on the 205-chunk field P5 gives 0, 0,
   20/60 and 120/120 set-correct at one to four items, with superset misses and order at or below chance.
   The probe's prediction (set-correct rises above 0) was falsified.

8. CG87's printed sigmoid constants are misprints (Verified, research 3d and measure 2). CG87 prints f0 = 1,
   g0 = 16 and CG86, reporting the same simulations, prints f0 = 1, g0 = 0.16; neither reproduces either
   paper's figures. Fig 3's printed values fix f0 = .159 and g0 = .999, CG86's two numbers transposed. A
   double-precision probe of the full field (100 nodes, 50 seeds of the random weights) with f0 = .16, g0 = 1
   then reproduces the held-out Figs 4-7: every value that does not depend on the random weights matches to
   three digits (Fig 4c winner .367 against .366, Fig 5a .339 against .339), and the seed means of the rest
   match (Fig 6a rows .129, .059, .014 against .130, .067, .017). Under CG87's printed constants no input
   ever selects a single node; under CG86's, no 2- or 3-item input selects its own set.
9. Order selectivity for 3-item lists depends on the random draw (Verified, measure 2). With 4 copies per
   set, the three orderings in Fig 5 pick three different {0,1,2} nodes in 19 of 50 draws, and a pair node
   wins outright in about 8 of 50. Two-item order selectivity (Figs 4c, 4d) holds in 50 of 50.
10. CG87's field does not select exactly at 205 chunks (Verified, measure 3). With s! copies of every 1- to
    4-item set over 5 items, one node per ordered list, at f0 = .16, g0 = 1 and the total-choice constants,
    over 20 draws of the random weights: 1-item lists pick their own set 0 of 100 times (a pair containing
    the item wins), 2-item lists 115 of 400 (a triple wins), 3-item lists 1200 of 1200, and 4-item lists 764
    of 2400 (the 3-item prefix wins). The pre-declared bar was 95% at every length. Two causes, each
    isolated by a diagnostic. First, bottom-up conservation gives each node the mean of its items' inputs,
    so on a steep gradient a list's prefix out-earns the list: a 4-item set wins only when each item's input
    is at least .8 of the one before (three draws, a sweep of the ratio); CG87 prints no 4-item gradient,
    and the 1/√2 ratio of its 3-item gradient is below that line. Second, the field's operating point at
    CF = 1088 depends on how many copies each set size has: adding 4-item sets at CG87's 4 copies keeps 1-
    to 3-item selection, while giving each set s! copies, with or without 4-item sets, loses the 1-item
    lists. No single rescaling of F by the A21 normalizer explains the four fields
    (`composition_205.py`), so F was not refit. Order selectivity at 3 items is at chance (3.68 distinct
    copies of 6 against 3.99 for a random assignment).
11. Eq A25 maps onto the kit's existing term kinds (Verified, source search). The shunting form is
    `Kernels.shuntRate(x, A, B, C, p, q)`; the bottom-up Σ_j I_j p_ji is a `WeightedSum` of `Linear(INPUT)`
    over the p matrix; f and g are `Signal.hill(0, 2, f0 or g0, true)`; the inhibition is a
    `FactoredMasking` of `Hill(1, CUR, g)` with `includeSelf = true`, whose normalizer is A21's, read as
    `Linear(F, scratch)`. The self-excitation D|J| f(x) has a per-cell coefficient and `Hill` has a scalar
    one, so the field is either one `Layer23` per chunk size (coefficient D·s each, chunks laid out by
    size) or a per-cell coefficient on `Hill`, which is a kit change. `HillTimesGate` fits only with a
    constant gate, which CG87 does not have (z = 1, no transmitter).
12. KG14's printed equations do not reproduce its own Fig 6A (Verified, measure 4). At t = 1.49 in the
    64-chunk field, with only the first item stored, the working memory matches the figure (x = .0058, which
    also shows eq 2's 0.01 is right and the text's 0.1 a misprint), but the chunks do not: the item's
    singleton is 47.5e-4 against 14.2e-4, size ratios are 1 : .50 : .33 : .25 against 1 : .77 : .54 : .42,
    and the spread within a size is twice the figure's. None of the four unprinted gains can explain this:
    early masking inhibition steepens the ratios instead of flattening them. KG14's account of its own
    selectivity (section 5.2, p. 8) also rests on habituative gates that are inert at the printed scale
    (Z falls only to .993 over ten time units). The printed model is not the simulated one; the dissertation
    behind it (Boston University, 2012) is under indefinite embargo.
13. A KG14-shaped field selects the exact list at 205 chunks but not KG14's claimed range (Verified,
    measure 5). The four gains were calibrated on the printed base model against KG14's own criterion (a
    prefix of length n selects a chunk of size n) at 64 and 205 chunks, five weight draws, with 516 to
    3,609 chunks held out, all pre-declared. Reading the feedforward off-surround as dropping out gives no
    feasible point (best 27 of 40). Reading it as inhibition from the items outside a chunk's set, which is
    the "contrast-normalizing feedforward on-center off-surround" KG14 says solves lists of variable length,
    gives a ridge E·H·F ≈ 5,600 with any E·L ≥ .3. There every list of 1 to 4 items selects its exact chunk,
    item set and order, at 64 and 205 chunks; order comes from each set's chunks holding the permutations of
    one weight vector. On the held-out sizes the chosen point gets 71 of 80 right and no feasible point
    does better than 71; the misses are a superset with one unpresented item, winning late, and grow with
    field size (4 of 20 at 3,609 chunks).

### Critical Assumptions

- [x] CG87's exact selection holds at 205 chunks over 5 items and at lists of 4 items, beyond the 1-3 item
  sets its figures show — **Status**: Falsified (discovery 10) — **Method**: Spike (measure 3,
  `docs/masking-field/cg87-probe/cg87_205.py`)
- [x] The CG87 field runs on the kit's Layer23 kernel with the K1-K4 changes and no new term kind —
  **Status**: Verified, with one layout condition (discovery 11) — **Method**: Source Search (term-by-term
  map of eq A25 onto `Layer23`, `Term`, `WeightedSum`, `FactoredMasking`, `Kernels.shuntRate`)
- [x] The ∩ reading of eq A25's numerator is what CG87 simulated — **Status**: Verified — **Method**:
  Source Search (CG86 eqs 9, 10, 18, 19, page images pp. 15 and 19)

## Proposed Solution

### Approach

[Detailed description of the recommended solution.]

### Technical Design

[Architecture, component relationships, data flow,
extension points.]

**Code guidance**:

- Specify interfaces (function signatures, input/output
  types, error contracts) — not class implementations
- Mark every external API call as Verified (source
  search) or Assumed (needs validation before
  implementation)
- Do NOT include full class implementations,
  config/schema definitions, or code for deferred
  features
- Limit illustrative code to patterns that cannot be
  expressed as prose (e.g., callback signatures,
  serialization formats)
- State each measured value ONCE, in Research Findings,
  and cite it here and in the plan ("the census count")
  rather than restating the number; a fix then has one
  site. Two blocked gates in an earlier RDR were numbers that
  had been fixed in one section and not the others.
- A set the implementation can derive (tables with a
  foreign key into X, call sites of Y) is derived by the
  implementation at run time and pinned by a test; never
  typed into the RDR as the condition. Hand lists miss.

```text
// Illustrative — verify API signatures during implementation
```

### Existing Infrastructure Audit

[List existing modules that overlap with proposed
components. For each, state whether to reuse, extend,
or replace — with justification.]

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| [New component] | [Existing module path] | Reuse / Extend / Replace: [reason] |

### Decision Rationale

[Why this approach over alternatives. Key factors,
how it addresses the problem, why alternatives were
ruled out.]

## Alternatives Considered

[Full analysis for seriously evaluated alternatives.
One-sentence rejection for trivially eliminated options.]

### Alternative 1: [Name]

**Description**: [Brief description]

**Pros**:

- [Advantage 1]

**Cons**:

- [Disadvantage 1]

**Reason for rejection**: [Why this wasn't chosen]

### Briefly Rejected

- **[Alternative N]**: [One-sentence rejection]

## Trade-offs

### Consequences

[Positive and negative consequences of the chosen
approach.]

- [Consequence 1 — positive or negative]
- [Consequence 2 — positive or negative]

### Risks and Mitigations

- **Risk**: [Description]
  **Mitigation**: [How to address]

### Failure Modes

[What breaks visibly? What fails silently? Recovery
path? How does a developer diagnose the problem?]

## Implementation Plan

### Prerequisites

- [ ] All Critical Assumptions verified
- [ ] [Other prerequisites]

### Minimum Viable Validation

[The single end-to-end proof that the approach works.
Must be in scope — not deferred.]

### Phase 1: Code Implementation

#### Step 1: [Title]

[Instructions]

#### Step 2: [Title]

[Instructions]

### Phase 2: Operational Activation

[Deployment, CI/CD, credentials, shared infrastructure.
Omit if not applicable.]

#### Activation Step 1: [Title]

[Instructions]

### Day 2 Operations

[For every persistent resource this RDR creates
(collection, index, data store, config entry),
address management operations:]

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| [Resource] | In scope / Deferred / N/A | ... | ... | ... | ... |

[If any operation is marked "Deferred," justify why
it is not needed for initial usability.]

### New Dependencies

[Dependencies to add/update. For third-party: note
license and whether legal review is required.]

## Test Plan

[How will you verify the design works? List specific test
scenarios that cover the design's edge cases and failure
modes. The gate (Layer 3) will evaluate whether this plan
covers the design adequately.]

- **Scenario**: [Description] — **Verify**: [Expected result]
- **Scenario**: [Description] — **Verify**: [Expected result]

## Validation

### Testing Strategy

[Test scenarios and coverage goals — what to test and
what constitutes "done." For non-functional concerns
(performance, security): state measurement strategy,
not estimates.]

1. **Scenario**: [Description]
   **Expected**: [Result]

### Performance Expectations

[Do not include effort estimates or speculative
throughput targets. Rough performance metrics are
appropriate only when comparing alternatives — note
empirical data or obvious gains that support the
chosen approach over a rejected one.]

## Finalization Gate

> Complete each item with a written response before
> marking this RDR as **Accepted**. Written responses
> prevent rubber-stamping and produce a review record.

### Contradiction Check

[State any conflicts between Research Findings and
the Proposed Solution. If none exist, state
"No contradictions found between research findings,
design principles, and proposed solution."]

### Assumption Verification

[Confirm all Critical Assumptions are verified. List
any that remain unverified with a plan to verify
before implementation begins.]

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| [method/endpoint] | [library name] | Source Search / Spike / Docs Only |

### Scope Verification

[Confirm the Minimum Viable Validation is in scope
and will be executed during implementation, not
deferred. State the specific test or proof.]

### Cross-Cutting Concerns

[For each applicable concern, state how it is
addressed in this RDR. Mark the rest N/A.]

- **Versioning**: [How addressed | N/A]
- **Build tool compatibility**: [How addressed | N/A]
- **Licensing**: [How addressed | N/A]
- **Deployment model**: [How addressed | N/A]
- **IDE compatibility**: [How addressed | N/A]
- **Incremental adoption**: [How addressed | N/A]
- **Secret/credential lifecycle**: [Generation,
  storage, rotation, override | N/A]
- **Memory management**: [Peak memory estimation,
  streaming strategy, cleanup | N/A]

### Proportionality

[Is the document right-sized for the change? Flag
any sections that should be trimmed before locking.]

## References

- [Requirements/standards with section numbers]
- [Dependency docs, source paths reviewed]
- [Dependency repos searched (clone + code search)]
- [Related issues, articles, discussions]

## Revision History

[One dated line per gate round, as the gate prints it. The findings themselves are
not copied here: they live in the T2 gate records, which keeps the design sections clean.]
