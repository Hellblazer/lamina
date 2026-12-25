---
title: "LIST PARSE on the laminar kit, and list-chunk selectivity at scale"
id: RDR-094
type: Architecture
status: closed
closed_date: 2026-12-06
priority: high
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-06
accepted_date: 2026-12-06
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
kit's layer 4 and layer 2/3 kernels, so the code exists twice in this repository (RDR-093, Consequences).
ART's RDR-089 generative-loop kernel is a third LIST PARSE implementation, outside this tree. Until LIST PARSE's
population dynamics (eqs 2, 3 and 5) run on the kit, with the `ListParse*` tests that Phase 1 Step 2
moves passing unchanged against it, the claim that one canonical laminar circuit serves both papers is
untested in this code. The learning laws (eqs 6 and 8) and the tests that depend on them belong to the
learning RDR (ART-q1c2.6, kit record K4). As built, Step 2 moved 21 tests and ART-q1c2.7 (lamina-s3h) moved 19 more, 40 in all; 30 run on both circuits and
test the kit's agreement with the legacy classes. They assert: the circuit's simultaneous update, eq 3's feedback
term by hand and the feedback option (3); 16 live Figure 13 and Figure 12 cases, two of them asserting Figure
13's transfer times, none reaching the figure's magnitudes; the root of a lone chunk's eq 5 (1); serial recall
at Figures 8a and 8c, the A0 of eqs 2 and 3, primacy, Table 3's b and local transpositions (6); the motor memory
at Figure 15's intervals, its first-selection latency and the printed decay (3); and, in the slow-tagged probe
(outside the default build), that the working memory's Y3 and X3 over 55 time units agree between the circuits
within the A0 tolerance (1). The other 10 moved tests are Figure 13 cases disabled on both, discovery 17. Three more
tests, on the recall and motor-memory classes, reach no legacy class and need no move. Gap 1 is closed at the
level of the equations, not for every test that learning does not touch. Of the 41 that stay legacy-only, 3
touch no weight and have no kit counterpart (the working memory's feedback argument, the field's constructor
checks, the circuit's size check). The other 38 read, move or integrate W or M: most need the learning laws,
and a few read W only to compute eq 5 by hand and need a wider kit surface.
The legacy classes and a second copy of the constants (`ListParseParams`) stay beside the kit circuit
until ART-q1c2.6.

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
as printed. This RDR closes Gap 2 at 205 chunks in sample only: the gains were fitted at 64 and 205
chunks on the same five weight draws the gates rerun, and the held-out sizes missed their pre-declared bar
(discovery 13). The answer found is that no published field works and the kit carries a calibrated one.
Out-of-sample evidence, fresh weight draws at 205 chunks and the sizes from 516 to 3,609 chunks, is the
study `lamina-8jf`.

#### Gap 3: Whole-step cost at the follow-on's sizes is unmeasured

RDR-093 measured the role-kernel step against a hand-fused oracle only at cARTWORD's size (about 4x) and
the factored masking pass alone at 205 and 3,609 chunks. The whole step at those sizes, which decides
whether the sweeps of the follow-on study `lamina-8jf` are affordable and whether P2 (SIMD) is needed
first, is unmeasured (ART-tvzs.15).

## Relationship to Prior RDRs

Searched dyad `docs/rdr` and ART `docs/rdr` for laminar, cortical kit, masking field, LIST PARSE, STORE and
list chunk.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| dyad RDR-093 (laminar cortical module) | Origin | Built the kit this RDR extends and named the two questions taken here ("Motivation this RDR does not close"). It says replaced code is deleted in the same change (its line 155), and its audit leaves `ListParseWorkingMemory` and `ListParseMaskingField` "in place; the follow-on RDR folds them in". This RDR folds in their learning-free part and keeps the legacy classes until ART-q1c2.6, a departure from the same-change rule, with reason (Consequences). Its hot-loop contract (role kernels, no per-cell dispatch, two-phase Euler) is kept unchanged. |
| dyad RDR-095 (LAMINART on the laminar kit, accepted) | Adjacent | The second circuit on the same kit, designed in parallel. Every kit change either needs is a T2 record (`dyad_rdr/kit-K<n>-*`) reviewed by the other; shared changes are built once, by whichever implementation reaches them first. Scope table below. |
| ART RDR-084 (LIST PARSE consolidation) | Origin | Wrote `GatedItemWorkingMemory` and `MaskingField` (KG14 eqs 2-3, 6-10, 12) with E, F, L, H left at placeholder 1 and the feedforward sum read over a chunk's own items. Measure 5 replaces both choices for the selectivity field; the classes stay as oracles until ART-q1c2.6. |
| ART RDR-089 (generative-loop kernel, accepted) | Adjacent | A third LIST PARSE implementation, in ART. Its chair ruling (its line 334) keeps conserved-site chunk input from X in `KERNEL`, replacing LP08's 20/(10+J) (its lines 263-264, 283, 330-331), pending its Step 3 paired run (its lines 339-340). Measure 1 (discovery 7) tests the same family of normalization at LP08's magnitudes, at uniform W; this RDR ports LP08's printed 20/(10+J) and does not adopt RDR-089's kernel. |
| ART RDR-031 (ODE fidelity) | Precedent | Solver tests drive the production class; the step matches the cited ODE term by term; each test asserts a quantitative match to a paper figure or an analytical equilibrium. The first two clauses are adopted. The figure clause is met in part: two moved LIST PARSE tests assert Figure 13's transfer times, and KG14's working memory matches Fig 6A, but neither printed model reproduces its own figure's chunk magnitudes (discoveries 12 and 17), and no analytical equilibrium is asserted; the other quantitative gates are A0 against a double-precision re-implementation of the printed equations, agreement with the legacy classes, and agreement with the probe. |

| Concern | RDR-094 | RDR-095 |
| --- | --- | --- |
| Per-cell Hill coefficient, rate gate (K1, K5) | owner; builds | reviewed |
| Sparse-row construction, per-member weight stride (K3, K4) | owner of the records; does not build | K50 builds sparse construction; stride 1 waits for ART-q1c2.6 |
| Additive drive form e (K51), lattice sums, equilibrium populations, staged step (K50-K57) | reviewer; uses K51 | owner |
| Learning laws as term kinds | neither: ART-q1c2.6 | neither |

## Context

### Background

RDR-093 closed with the kit proved on cARTWORD and with LIST PARSE still running on its own classes. On
2026-12-05 the selectivity runs showed both LIST PARSE fields steal short lists with longer chunks
(`docs/masking-field/listparse-selectivity.md`). This RDR's research then read the masking-field literature
to its origin (CG87) and its latest form (KG14) and ran five measures (Research Findings). The outcome
narrows what "a selective field" can mean here: no field reproduced from print selects exactly at 205
chunks, and the one field that does, a KG14-shaped field with calibrated gains, holds at 64 and 205 chunks
but not to 3,609. The choice of 205 chunks as the design target, with the larger sizes as a separate
study (bead `lamina-8jf`), was made on 2026-12-06.

### Technical Environment

- Java 25, Maven, FP32, JUnit 5, JMH 1.37 (already in the pom, used by `CartwordStepBenchmark`,
  `MaskingBenchmark`, `BottomUpBenchmark`).
- The kit: `com.hellblazer.lamina.cortical` (`kernel`, `layer`, `pathway`, `module`, `cartword`). Legacy
  classes: `com.hellblazer.lamina.dynamics` (`ListParse*`, `GatedItemWorkingMemory`, `MaskingField`).
  Test-side fidelity checker: `com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker`.
- Probes (Python 3, numpy, scipy, double precision, LSODA): `docs/masking-field/cg87-probe/` and
  `docs/masking-field/kg14-probe/`. They are the references for the FP32 kit runs, not production code.
- Heavy runs go through `lab-remote` (laptop) or `lab-run` (lab hosts).

## Research Findings

### Investigation

Three research rounds read the masking-field literature from its origin to its latest descendant, and the
claims that bear on the design were checked against page images of the published PDFs. T2 records, project
`dyad_rdr`: `094-research-3a-masking-field-origins`, `094-research-3b-masking-field-descendants`,
`094-research-3c-page-verification`, `094-research-3d-cg87-sigmoid-constants`, `094-research-3-synthesis`.
Measurements ran beside them: `094-measure-1-normalization-probe` (`ListParseNormalizationProbeTest`),
`094-measure-2-cg87-full-field-probe`, `094-measure-3-cg87-205-spike`, `094-measure-4-kg14-base-check`,
`094-measure-5-kg14-calibration-protocol`, `094-measure-5-kg14-calibration-primary` and
`094-measure-5-kg14-calibration-result`.

Sources read:

- CG87: Cohen & Grossberg 1987, Applied Optics 26:1866-1891, Appendix A, eqs A11-A25, pp. 1888-1889, and
  Figs 3-7. The original masking field with every constant printed.
- CG86 and G88 (eq 52): the same field restated. Used to settle a printing inconsistency in CG87 (below).
- LP08: Grossberg & Pearson 2008, eq 5 (manuscript p. 97) and Appendix A.5 (p. 98). The field this code ports.
- KG11 (cARTWORD) and KG14: Kazerounian & Grossberg 2014, eqs 6-10 and section 7.1, pp. 10-12.
- GM00, G03, GK07, GK16: descendants; none prints a masking field with constants that differ from the above.
  The Kazerounian 2012 dissertation, which KG14 cites for its unprinted constants, could not be obtained.
  Correction note, 2026-12-25 (lamina-jy3): KG14 cites only "Kazerounian, 2011" (p. 2), and its reference list has no entry for it. It names no
  2012 dissertation and no source for the constants. No original text changed.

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
   The probe's prediction (set-correct rises above 0) was falsified. Measure 1 tests the same family of
   normalization that ART RDR-089's chair ruling keeps for its kernel pending its Step 3 paired run
   (conserved-site input from X in place of 20/(10+J), its lines 330-340); the two coincide at uniform W.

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
    Correction note, 2026-12-25 (lamina-jy3): KG14 does not name this dissertation; see the note under the KG14 entry in the source list above.
13. A KG14-shaped field selects the exact list at 205 chunks but not KG14's claimed range (Verified,
    measure 5). The four gains were calibrated on the printed base model against KG14's own criterion (a
    prefix of length n selects a chunk of size n) at 64 and 205 chunks, five weight draws, with 516 to
    3,609 chunks held out, all pre-declared. Reading the feedforward off-surround as dropping out gives no
    feasible point (best 27 of 40). Reading it as inhibition from the items outside a chunk's set, which is
    the "contrast-normalizing feedforward on-center off-surround" KG14 says solves lists of variable length,
    gives a ridge E·H·F ≈ 5,600 with any E·L ≥ .3. There every list of 1 to 4 items selects its exact chunk,
    item set and order, at 64 and 205 chunks; order comes from each set's chunks holding the permutations of
    one weight vector. On the held-out sizes the chosen point gets 71 of 80 right and no feasible point
    does better than 71, so the pre-declared hold-out bar of 80 of 80 fails at every feasible point (68 to
    71); the misses are a superset with one unpresented item, winning late, and grow with
    field size (4 of 20 at 3,609 chunks). The pre-declared rule (centroid of the largest connected
    feasible region) chose E = 1, F = 10, H = 562.341 and L = 17.7828 (the log10 centroid of that region, as decimals
    the probe ran): the chosen point the design uses.
14. The selective field on the kit picks what the probe picks (Verified, Phase 1 Step 3, ART-q1c2.1.4). In
    FP32 explicit Euler at the chosen gains, the time-step rule chose dt = 2^-8: every pick at 64 and 205
    chunks is unchanged at 2^-9, and the largest chunk self-derivative times dt over every run is .049. At
    64 chunks 320 of 320 lists select their exact chunk, and at 205 chunks 1025 of 1025, each equal to the
    probe's pick, with crossing times within .015 of the probe's. On the hold-out the kit gets the probe's
    71 of 80 right-size picks. Nine picks differ from the probe's; six equal the Euler rerun's pick and
    three are symmetric ties (6 items seed 0 [0, 1]; 8 items seed 0 [0, 1]; 9 items seed 4 [0]) where the
    two chunks' c are identical in FP32. Every difference passes the Step 3 rule and none is a right-size
    pick lost. Tests: `Kg14KitTest`, `Kg14SelectivityTest`; the run's report is
    `target/kg14-selectivity.txt`.
15. The role-kernel step of the selective field costs about three times a hand-fused scalar step (Verified,
    Phase 1 Step 4, ART-tvzs.15). The hand-fused step (`Kg14Oracle`, test tree) inlines eqs 2, 3, 6 and 7
    over the same slabs with the kit's factored masking and sparse bottom-up sum; it has two forms for the
    feedforward sum, the kit's walk over the items outside each chunk and a shortcut the kit does not take
    (the total less the chunk's own items). From the kit's state, one step of the first form lands within
    1 ulp of the kit's, the shortcut within 4.8e-7, and both pass the A0 check against the double reference.
    JMH on one lab-m grant (Threadripper PRO 3975WX, JDK 25), seed 0's field, the list 0, 1, 2, 3 run to
    t = 30 and restarted, ns per step:

    | chunks | B | role kernel | fused | fused, shortcut | kit / fused |
    |---|---|---|---|---|---|
    | 205 | 1 | 13,995 | 4,796 | 4,145 | 2.92 |
    | 205 | 3 | 35,046 | 10,682 | 9,255 | 3.28 |
    | 3,609 | 1 | 242,352 | 95,637 | 72,669 | 2.53 |
    | 3,609 | 3 | 621,353 | 222,321 | 169,935 | 2.79 |

    The shortcut saves a further 1.15 to 1.32. Role-kernel step at the hold-out sizes, timed over the steps
    up to the list's crossing: 34,665, 72,092, 139,994 and 241,791 ns at B = 1 (516, 1,099, 2,080, 3,609
    chunks), and 88,863, 187,377, 355,224 and 617,566 ns at B = 3; over the whole run to t = 30 the costs
    are within 4% of these. One pass of the 80-trial hold-out takes 176,711 steps to the crossings (no trial
    without a winner), 20.9 s at B = 1 and 53.5 s at B = 3, so 1,377 passes fit in 8 hours at B = 1. The
    readout's per-step argmax is outside this unit. `lamina-8jf` carries the unit and the rule. Code:
    `Kg14Oracle`, `Kg14OracleTest`, `Kg14StepBenchmark`, `Kg14PassSteps` (which computes the pass cost from
    the benchmark's JSON).
16. The kit changes cost the cARTWORD step 3.6 to 7.4% (Verified, Phase 1 Step 1, ART-q1c2.1.2). JMH on
    `CartwordStepBenchmark.roleKernel`, base 099a1ca against all of Step 1 (K51, K1, K5), one lab-m grant:
    +7.0, +3.6, +4.6 and +7.4% at B = 1 reading A, B = 1 printed, B = 3 reading A and B = 3 printed. The
    fused oracle, which runs no kit code, moved -3.3 to +5.6% between the same runs, so noise is about 5%.
    Step 1 found and fixed two regressions in the masking pass from K1's per-cell coefficient (ebbf0f1,
    041de99); after them every `MaskingBenchmark` row is within error, except the per-cell path at B > 1
    (about 6%), which cARTWORD does not take. Output is bit-identical at every Step 1 commit. Record:
    T2 `094-s1-kit-costs`.
17. LIST PARSE's printed eq 5 reproduces the order and transfer times of LP08's Fig 13 winners but not
    their magnitudes, shape or sign
    (Verified, Phase 1 Step 2, ART-q1c2.1.3). The `ListParseFigure13Test` cases disabled for this reason
    (all ten are moved tests, disabled on the legacy circuit and the kit alike) cover winner magnitude and
    ramp, chunk 6's transfer and its going negative in windows 1 to 5, chunk 5 in window 4, priming
    magnitude (primed chunks 5 to
    25% low), the winner-to-primed ratio (1.47 to 2.17 against the figure's 1.61 to 2.90), and the same
    gaps under the layer 6 reading at b = .2. The kit
    therefore runs LIST PARSE's printed equations faithfully, and those equations miss the paper's figure;
    each disabled test's reason gives the measured values.

### Critical Assumptions

- [x] CG87's exact selection holds at 205 chunks over 5 items and at lists of 4 items, beyond the 1-3 item
  sets its figures show — **Status**: Falsified (discovery 10) — **Method**: Spike (measure 3,
  `docs/masking-field/cg87-probe/cg87_205.py`)
- [x] The CG87 field runs on the kit's Layer23 kernel with K1 (or one Layer23 per chunk size) and no new
  term kind; K3 and K4 are not built —
  **Status**: Verified, with one layout condition (discovery 11) — **Method**: Source Search (term-by-term
  map of eq A25 onto `Layer23`, `Term`, `WeightedSum`, `FactoredMasking`, `Kernels.shuntRate`)
- [x] The ∩ reading of eq A25's numerator is what CG87 simulated — **Status**: Verified — **Method**:
  Source Search (CG86 eqs 9, 10, 18, 19, page images pp. 15 and 19)

The three above concern the CG87 field, which the design rejects. The chosen design rests on these:

- [x] The KG14-shaped field and STORE 2 map onto the kit with K1, K5 and K51 and no new term kind, with the
  habituative gate Z on x's own layer in the lower module — **Status**: Verified — **Method**: Source Search
  (T2 `094-research-1`: `GateSet.update`, `TermSet` gated read, cARTWORD's Z^XL wiring)
- [x] FP32 explicit Euler at the chosen step reproduces the probe's picks — **Status**: Verified
  (discovery 14) —
  **Method**: Spike; it is the Minimum Viable Validation, Phase 1 Step 3
- [x] The LIST PARSE tests Phase 1 Step 2 moves pass on the kit with their existing tolerances —
  **Status**: Verified (Step 2 and ART-q1c2.7: 30 of 30 live moved tests pass on both, one of them the slow-tagged probe, run with
  `-Dsurefire.excludedGroups=none`; 10 disabled on both) — **Method**: Spike; Phase 1 Step 2

## Proposed Solution

### Approach

Two circuits go onto the kit, on one set of kit changes.

1. **LIST PARSE with learning frozen** (Gap 1). Grossberg & Pearson 2008 eqs 2, 3 and 5 run on `Layer4`,
   `Layer6` and `Layer23`. The learning laws (eqs 6 and 8) are not ported: the weights W and M are fixed
   arrays. The tests that depend on learning stay on the legacy classes until the learning RDR
   (ART-q1c2.6), as agreed in kit record K4.
2. **The selective field** (Gap 2). The KG14-shaped field of discovery 13, at the chosen point stated
   there: KG14's STORE 2 working memory (eqs 1-3), habituative gates (eq 7), and chunk layer (eq 6) with
   the feedforward off-surround read as inhibition from the items outside a chunk's set. The design target
   is 205 chunks (every ordered list of 1 to 4 items over 5). 64 chunks is checked too. The sizes from 516
   to 3,609 chunks are run and reported as a known limit, and their study is bead `lamina-8jf`.
3. **Whole-step cost** (Gap 3) is measured on the selective field at 205 and 3,609 chunks, because it is
   the first circuit on the kit at those sizes (ART-tvzs.15).

The kit changes are K1 (per-cell Hill coefficient), K5 (rate gate) and K51 (additive drive form, owned by
RDR-095). Every weighted sum in both circuits is today's dense `WeightedSum`, whose one weight array is
shared by all batch members and whose rows skip zeros at construction (`Rows`), so K3 (sparse construction)
and K4 (per-member weights) are not built here. K1, K5 and K51 each have a T2 record and a view from the
other RDR. A batch member is one independent run held
in the batch dimension of the state slab, so B members run B lists at once.

### Technical Design

#### Module layout

Both circuits use RDR-093's `AreaPair`: a lower `CorticalModule` holds the item working memory and an upper
one holds the list chunks. A sum runs in the module whose slab holds its gates, because a `Gated` term reads its gate from the
slab of the module running it and a `Habituated` gate is updated by its host layer's cell loop (T2
`094-research-1`). So the KG14 gate Z is a `Habituated` gate of x's own layer in the lower module, as
cARTWORD's Z^XL belongs to X's layer, and both KG14 sums that read Z run in the lower module; the chunk
layer reads their results as `Source.otherScratch`. LIST PARSE's bottom-up sum (eq 5) runs in the lower
module too, and its top-down sum (eq 3), which reads the chunks, runs in the upper module and reaches
layer 6 as `Source.otherScratch`. Phase A of
both modules runs before phase B of either, so every derivative in a step reads one time point (RDR-093's
two-phase simultaneous Euler). Each circuit is built from one description record, circuit-level code: the number of
items, each chunk's ordered member list, the weights, and the constants. Chunk enumeration and weight
construction are circuit code. The kit sees flat offsets only.

#### LIST PARSE on the kit

![LIST PARSE assembled from the laminar kit](../figures/listparse-circuit.svg)

| Equation (LP08 Appendix A) | Kit form | Kit change |
| --- | --- | --- |
| Eq 2, layer 4 X: −.1X + (1−X)(I + e[Y]+) − F X Σ_{k≠i}(I_k + e[Y_k]+) | `Layer4`; drives `Linear(INPUT)`, `Rectified(e, Y, 0)`; `OffSurround(F, Total of the drives, same drives)`; `Shunt` decay .1, ceiling 1, floor 0 | none |
| Eq 3, layer 6 Y: −.1Y + (1−Y)(I + b[X]+ + Σ_j f1(C_j) M_ji) | `Layer6`; drives `Linear(INPUT)`, `Rectified(b, X, 0)`; top-down term `Linear` over the scratch entry of a `WeightedSum` of `Hill(f1, C)` through M (frozen), run in the upper module and read as `otherScratch` | none |
| Eq 5, chunks C: −.1C + (1−C)[20/(10+J) Σ_i [X_i]+ W_ij + .001 J f1(C)] − 2[1+C] Σ_k f1(C_k) K(1+K∧J)/Σ_k K(1+K∧J) | `Layer23`; bottom-up `WeightedSum` of `Rectified(X)` through W (frozen) with per-chunk `outCoef` 20/(10+J), run in the lower module and read as `otherScratch`; self term `Hill` with per-cell coefficient .001·J; inhibition `FactoredMasking` of `Hill(f1, CUR)` (`includeSelf` per the legacy option), read with coefficient 2; `Shunt` decay .1, ceiling 1, floor 1 | K1 |
| f1 = [C]+³/(1e-6³ + [C]+³) | `Signal.hill(0, 3, 1e-18, true)` | none |

The legacy reading options (`selfInhibition`, `inputFromLayer6`, the top-down term on or off) map to
description fields, so each is data and no role kernel branches on it. `ListParseSerialRecall` and
`ListParseMotorMemory` are outside the port but already read the kit: the first through
`ListParseSerialRecall.Memory`, which the legacy working memory and the test subject both implement, the
second through a Y array, so the moved recall and motor-memory tests run on the kit (ART-q1c2.7).
`CompetitiveQueuing` is outside the port: it reads the working memory's state and can read the kit module's
slab the same way when the legacy classes go.

The default time step is the legacy masking field's documented value (5e-5). Each moved `ListParse*` test
runs at the dt it sets today (the tests set values from 1 down to 5e-5/34; which tests move is fixed by the
Step 2 classification), which RDR-093's single module dt allows (K2, option a).

#### The selective field on the kit

![The KG14 selective field assembled from the laminar kit](../figures/kg14-selective-field.svg)

| Equation (KG14) | Kit form | Kit change |
| --- | --- | --- |
| Eq 1, input pulses, α = β = .75 | protocol class writes the INPUT buffer per batch member | none |
| Eq 2, x: (0.01 I_i + y_i − x_i X − 0.7 x_i) · I | `Layer4`, e = 0, ceiling 1, floor 0, decay .7; drives `Linear(.01, INPUT)`, `Linear(1, y)`; `OffSurround(1, Total of x, no terms)`; rate gate (bias 0, slope 1) on a `Total` of the input | K5, K51 |
| Eq 3, y: 5(x_i − y_i)(1 − I) | `Layer6`, e = 0, ceiling 1, decay 5; drive `Linear(5, x)`; rate gate (bias 1, slope −1) on the same `Total` | K5, K51 |
| Eq 7, Z: ε(1−Z) − Z(λx + μx²) | `Habituated(.01, .1, 3, …)` gate of x's `Layer4` in the lower module, source x (not rate-gated: K5 gates the population's rate only) | none |
| Eq 6 bottom-up B Σ_{i∈J} x_i Z_i W_iJ | `WeightedSum` of `Gated(x, Z)` through W (frozen, eq 8), run in the lower module, read as `Linear(B·R)` over `otherScratch` | none |
| Eq 6 self-excitation D·\|J\|·f(c) | `Hill` with per-cell coefficient D·\|J\|, f = `Signal.hill(0, 2, .75², true)` | K1 |
| Eq 6 feedforward L Σ_{k∉J} x_k Z_k | `WeightedSum` of `Gated(x, Z)` through the 0/1 complement of membership, run in the lower module, read as `Linear(E·L)` over `otherScratch` in the inhibition | none |
| Eq 6 masking H Σ_K g(c_K)\|K\|(1+\|K∩J\|)/Σ_K \|K\|(1+\|K∩J\|) | `FactoredMasking` of `Hill(1, CUR, g)`, `includeSelf = true`, g = `Signal.hill(0, 2, 1, true)`, read as `Linear(E·H)` in the inhibition | none |
| Eq 6 shunt, 4 dc/dt | `Layer23`, e = 1, decay A = .5, ceiling 1, floor F, time scale 4 | none |

The signals are rectified (f([c]+), g([c]+)), as in the calibration. The constants are KG14's printed ones
(A = .5, B = 3, D = 30, R = 1, ε = .01, λ = .1, μ = 3, f0 = .75, g0 = 1) and the chosen point of discovery
13 for E, F, L and H, as the decimals the probe ran (562.341 and 17.7828). The class javadoc carries a convention sheet that says which readings are not KG14's
print: the feedforward reading, the calibrated gains, and the measured fact that the printed model does
not reproduce Fig 6A (discovery 12).

Weights (eq 8): one vector r per chunk size, uniform on the simplex, and the |J|! chunks of each item set
take the permutations of r. The description takes the r vectors as input; production draws them from a
seeded generator. For the agreement gates below, the probe writes its r vectors per seed to a test
fixture, so the Java run and the probe use identical weights.

Readout (KG14 section 7.3): a protocol class presents a list per batch member and, after each step, records
the first step at which any chunk exceeds 0.2 and the argmax chunk at that step (the probe takes the argmax
at the exact crossing time, so the two can differ only when the leading chunk changes within the crossing
step); no crossing by t = 30 is
"no winner". Exact means the winner's item set equals the list's set and the order of its weights (largest
first) equals the list's order, the same test as `calibrate.py`'s `trial`.

Time: the step is a power of two, so the pulse edges at multiples of .75 fall on step boundaries, and time
is computed as n·dt in double. An item's pulse is the half-open interval [start, end): it drives every step
whose start time lies in it, which integrates the probe's open interval exactly. The step is chosen in
Phase 1 Step 3 by one rule: start at 2^-8 and halve until (a) every pick at 64 and 205 chunks is unchanged
at the next halving and (b) a test-side bound on the magnitude of the chunk layer's self-derivative (the
diagonal of the Jacobian of eq 6, computed per cell as `ListParseFigure13Test.selfRateStep` does for
eq 5) times dt stays below 1.5 over every run at every size, the hold-out included. `RateCheck` is not the stability bound: it bounds how far one step moves an
activity (|rate·dt|, where under K5 the rate is the one the step applies, g_b times the shunting rate over
the time scale, as kit record K5 revision 3 states), and it is enabled in the slow tests' JVM through the
surefire system property `lamina.cortical.rateCheck`. Each moved `ListParse*` test keeps its own dt,
and the legacy self-derivative bound (max rate·dt < 1.5, `ListParseFigure13Test.selfRateStep`) applies to
the kit subject too.

#### Kit changes (interfaces)

```text
// Illustrative — verify signatures during implementation
record Hill(float[] cellCoef, Source source, Signal signal)   // K1; scalar constructor stores one entry, read at stride 0
record RateGate(Source total, float bias, float slope)        // K5; RateGate.none(Source anyOwnCell)
record Shunt(float decay, float ceiling, float floor, float timeScale, float e)   // K51
```

Every change keeps the existing path bit-identical (K1: same float multiply; K5: factor exactly 1.0f; K51:
e = 1.0f). The equivalence test is every cARTWORD gate unchanged.

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| LIST PARSE circuit on the kit | `dynamics.ListParseWorkingMemory`, `ListParseMaskingField`, `ListParseCircuit` | Replace for learning-off use; legacy kept as the oracle and for learning-on tests until ART-q1c2.6 |
| STORE 2 working memory | `dynamics.GatedItemWorkingMemory` | Replace on the kit; legacy kept as the step-for-step oracle until ART-q1c2.6 (it feeds the legacy learning runs) |
| KG14-shaped chunk layer | `dynamics.MaskingField` | Replace; legacy kept until ART-q1c2.6 (eq 12 learning). Its feedforward reading (own items) and placeholder gains are not the design's |
| Role kernels, reductions, masking pass | `cortical.layer`, `cortical.pathway`, `cortical.module` | Extend (K1, K5, K51) |
| Circuit assembly and protocol | `cortical.cartword.CartwordCircuit`, `CartwordProtocol` | Reuse the pattern; new packages `cortical.listparse` and `cortical.kg14` |
| Fidelity checking | `dynamics.fidelity.OdeFidelityChecker` | Reuse |
| References for selection | `docs/masking-field/kg14-probe` | Reuse; add the r-vector fixture export and the double-precision Euler mode (Phase 1 Step 3) |

### Decision Rationale

The selective field is the only one of the four measured that selects the exact list at 205 chunks
(discoveries 7, 10, 12, 13), and it maps onto the kit with two kit features beyond what LIST PARSE
already needs: K5, owned here, and K51, owned and settled by RDR-095. Freezing learning keeps this RDR to population dynamics, which is what the kit's role
kernels hold; learning laws are a different kind of state (K4) and their theory round is ART-q1c2.6.
Measuring cost on the selective field puts Gap 3's number on the circuit that will actually run the
follow-on sweeps.

## Alternatives Considered

### Alternative 1: CG87's field on the kit

**Description**: Port eq A25 with its printed and corrected constants as the selective field.

**Pros**:
- Every constant printed; reproduces CG87's own figures (discovery 8).

**Cons**:
- Fails at 205 chunks: 1-item lists never select their own set (discovery 10).

**Reason for rejection**: does not meet the design target.

### Alternative 2: LP08's field with a normalization change

**Description**: Keep LIST PARSE's eq 5 and replace its bottom-up coefficient to stop superset steals.

**Pros**:
- No new field; LIST PARSE's own circuit.

**Cons**:
- Measured: the change turns superset steals into subset steals (discovery 7). LP08 claims no full-field
  selection (discovery 1).

**Reason for rejection**: falsified by measure 1.

### Alternative 3: Bring learning into the kit now

**Description**: Port eqs 6 and 8 as learning-law term kinds so every `ListParse*` test moves.

**Pros**:
- Legacy classes could be deleted in this RDR.

**Cons**:
- Learning from naive weights is the open theory question of ART-q1c2.6; its term kinds would be designed
  before that round.

**Reason for rejection**: agreed with RDR-095 in K4.

### Briefly Rejected

- **Printed KG14 with the feedforward term dropped**: no feasible point in two grids (discovery 13).
- **STORE 2 as a hand-written population outside the role kernels**: the code would exist twice again,
  which is Gap 1's complaint; K5 costs one load and one FMA per cell, K51 one multiply.
- **Wait for the Kazerounian 2012 dissertation**: under indefinite embargo (discovery 12).

## Trade-offs

### Consequences

- Positive: the claim that one kit serves two papers is tested on LIST PARSE at the level of the
  equations (A0 and agreement with the legacy classes), not of the paper's figures (discovery 17), and a
  field that selects the exact list at 205 chunks, in sample, exists on the kit, batched.
- Positive: kit changes are bit-identical for existing circuits, so cARTWORD and LAMINART lose no
  correctness. They cost time: the cARTWORD role-kernel step is 3.6 to 7.4% slower after K1, K5 and K51,
  against run-to-run noise of about 5% (discovery 16).
- Negative: the legacy `dynamics` classes stay until ART-q1c2.6, a departure from RDR-093's rule that
  replaced code is deleted in the same change. They are the oracle for the equivalence tests and carry
  the learning-on tests and the tests that stay legacy-only (Phase 1 Step 2). Their deletion is recorded
  on bead ART-q1c2.6.
- Negative: the selective field rests on four calibrated gains and one reading of an undefined term, not
  on KG14's print. It is a KG14-shaped field, and its documentation says so.
- Negative: the design does not select reliably beyond 205 chunks (discovery 13). Larger fields wait on
  `lamina-8jf`.

### Risks and Mitigations

- **Risk**: FP32 explicit Euler picks a different winner than the double-precision probe, most likely on
  the late hold-out steals where the margins are small.
  **Mitigation**: the step-halving rule, and the disposition rule of Phase 1 Step 3. A disagreement is
  reported, never tuned away.
- **Risk**: the 205-chunk agreement over all ordered lists is a symmetry check (every list is a relabelled
  prefix, measure 5), so it tests code, not new selectivity.
  **Mitigation**: stated in the gate and in Gap 2; independent evidence is `lamina-8jf`'s job, which
  carries fresh weight draws at 205 chunks as well as the sizes from 516 to 3,609 chunks.
- **Risk**: K51 is built by RDR-095 at the same time.
  **Mitigation**: the codesign protocol; the first implementation builds it once with both RDRs'
  equivalence tests.

### Failure Modes

- Instability is visible in the tests: the self-derivative bound fails the time-step rule, and `RateCheck`
  (when enabled) throws with the cell and member once a step moves an activity by more than 1.5.
- A wrong feedforward reading or weight layout is silent in a single run. It is pinned by tests: the
  feedforward sum against a direct sum over off-set items, every item set's chunks holding distinct
  permutations of one r, and the A0 fidelity check of eq 6 term by term.
- A kit change that is not bit-identical shows as a failed cARTWORD gate (`CartwordBitIdentityTest` pins
  digests). The kg14 and listparse circuits have no digest. The default suite runs their A0 checks and the
  64-chunk gate; the 205-chunk gate, the hold-out, the time-step rule and the oracle comparisons at 205 and 3,609 chunks are tagged slow, which the
  default build and CI exclude, so a kit change can break them with CI green until someone runs the slow
  tests through `lab-remote`. ART-q1c2.2.13, the regression bead for RDR-095's kit changes, carries that
  run.

## Implementation Plan

### Prerequisites

- [x] All Critical Assumptions resolved: one falsified, five verified; the last two by the gates of Phase 1
  Steps 2 and 3
- [x] K5 settled (kit-K5-view-095: neutral, with one condition carried into the Test Plan)
- [x] The r-vector fixture exported from `kg14-probe` for seeds 0-4 and fields over 4 to 9 items
  (`src/test/resources/com/hellblazer/lamina/cortical/kg14/r-vectors.txt`)

### Minimum Viable Validation

The kit selective field, FP32, at 205 chunks, five weight draws, every ordered list of 1 to 4 items:
every winner identical to the probe's (1025 of 1025 exact). In scope, Phase 1 Step 3.

### Phase 1: Code Implementation

#### Step 1: Kit changes

K1, K5 and K51 (unless RDR-095 has built it), each test first. Gate: every cARTWORD test and gate
unchanged; JMH cost of K1, K5 and K51 on `CartwordStepBenchmark` recorded.

#### Step 2: LIST PARSE on the kit

`cortical.listparse`: description record, circuit, protocol. Gates: the A0 fidelity check of eqs 2, 3
and 5 on the production class against a double-precision reference; the `ListParse*` tests split by one
rule, applied in code. A test stays legacy-only if its code (the test and every helper and variable it
reaches) reads W or M (through any accessor), if it writes state into the legacy arrays, or if it calls
anything outside the kit subject's surface. `ListParseSerialRecall` and `ListParseMotorMemory` are not a rule
(ART-q1c2.7): the first takes a `ListParseSerialRecall.Memory`, which the legacy working memory and the subject
both implement, and the second takes a Y array, so a test that calls them reaches a legacy class only through
what it passes them. Every other test moves, provided a harness run of the same test on the legacy
classes leaves W and M bit-identical; the harness checks that outside the test body. A test that takes no
subject and reaches no legacy class (a recall or motor-memory unit test on arrays) is legacy-free: there is
nothing to move. A moved test runs
against a subject interface with one implementation per circuit, at batch size 1. Its surface is fixed
here: reset, step, member 0 of each population variable (copied out of the slab in the kit
implementation), and the description values chunk size, overlap, masking denominator and parameters (the
values `ListParseFigure13Test.selfRateStep` reads), widened by ART-q1c2.7 with `load` (set X, Y and C from
outside, as a test that wrote the legacy arrays did), `workingMemory` (layers 4 and 6 alone: a circuit whose
one chunk has W = M = 0, so C stays 0 and no weight moves) and `frozen` (the legacy circuit with learning off,
for a test that sets an active chunk, whose learning-on legacy run would move W or M, or whose original ran with
learning off; the kit has no learning). Test code only, apart from the `ListParseSerialRecall.Memory` interface. The classification is recorded in the test classes. Moved tests keep their assertions, with these changes to what they build or read, none to what they
assert. `layer6FeedbackByHand` and `feedbackOption` rebuild the circuit as one self-excluded chunk over both
items (chunk 1 of the Figure 13 field) with C = .5, because the kit's Euler bound refuses the original step of 1
once chunks inhibit each other; `feedbackOption`'s inactive-chunk check keeps the two-chunk field at dt = .5 and
asserts dt times .001, and the size-mismatch assertion it lost lives in `circuitRefusesMismatchedCapacity`.
`singleChunkEquilibrium` sets X before every step instead of passing a constant. The working-memory tests run
on a circuit with an inert chunk instead of the standalone class. `probeWorkingMemorySeed` printed only; it now
also asserts the two circuits' Y3 and X3 agree within the A0 relative tolerance. Main code changed as well:
`ListParseWorkingMemory` implements `ListParseSerialRecall.Memory` (`@Override` on `reset`, `step`, `y` and
`getCapacity`) and `storedGradient` takes a `Memory`. The kit's masking pass sums in a different order from the legacy loop, so a
moved test can fail on the kit by rounding alone (legacy passes and the two runs agree within the A0
tolerance at every step); such a failure is reported, and its tolerance changes only by an RDR revision
that records the measured difference.

The description record's parameters are `ListParseParams`, a copy of the constants and options of
`ListParseMaskingField.Params` and the working memory, not a reuse of that class. `cortical.listparse` then
depends on nothing that ART-q1c2.6 deletes; the cost is two copies of the constants until then, and the
legacy subject converts one into the other. A legacy option `ListParseParams` cannot express (learning
off, the all-items surround, f2 rectification, separate W and M initial values, the record constructor) is
outside the surface; `frozen` is the one place the subject turns learning off, and a test reads it from the
builder, not from an option; the split test lists the three tests that may call it
(`layer6FeedbackByHand`, `feedbackOption`, `singleChunkEquilibrium`), fails any other caller, and fails
if one of the three stops calling it. The harness also checks, after each moved test, that the chunk of every
`workingMemory` subject, on the kit as on the legacy circuit, is exactly 0. The split does not count the legacy accessors for the working memory's capacity, e, F
and b or the field's item and chunk counts against a legacy-only test; a moved test reads e, F and b from
`params()` and the counts from the population arrays' lengths, and the subject exposes nothing else.

The split is `ListParseSplitTest`. It parses and attributes the nine classes with javac and follows each
test's code into the helpers it calls and the variables it reads. Construction is on the surface only for
the circuit: `ListParseCircuit.of`, `ListParseCircuit.prefixes`, and its constructor with the field and
working memory built as its arguments. A field or a working memory built or stepped on its own is outside
the surface. Two tests trip no rule and stay legacy-only. `ListParseFigure13Test.selfExclusion_pinned`
because its legacy run moves W and M (the self-excluded runaway opens the learning gate, LP08 eq 7); the
split test reruns it and checks that the weights move. `ListParseCircuitTest.circuitRefusesMismatchedCapacity`
because the legacy circuit joins a working memory and a field built apart and refuses a size mismatch, which the
kit's one description cannot have; it is listed in the split test with that reason, and the split test fails if
it stops being a test or starts tripping a rule. The split test also requires that a moved test read
its implementation parameter and never name `Impl.LEGACY`, that it call no project code outside the parsed
classes other than the subject, `cortical.listparse` and the recall and motor-memory classes, and that its
class carry the W and M harness. A test that takes no subject, trips no rule and reaches no legacy member,
`Impl.LEGACY` included, is counted legacy-free; one that trips no rule and reaches a legacy member is an error
unless listed above. The harness checks, after each moved
test, every legacy subject that test can read, the shared runs built before the class's tests included, and
fails the class if moved tests ran and nothing was checked. Of the 40 moved tests, 30 run and pass on both
implementations, so none failed on the kit by rounding; 10 are Figure 13 gaps disabled on both, as they were
on the legacy circuit alone. `timeStepConvergedAndStable` is among the 30: the kit's Figure 13 runs are held
to the same convergence and stability bars as the legacy runs. The split test checks these counts against
the classes and fails if the total moved is zero; a change that lowers a class's moved count edits this
table first. A test can trip several rules; counted by the first it trips in the order W or M read, state write, outside the
surface, the 41 legacy-only tests are 35 that read W or M, none that only write legacy state (the 9 that did
have moved), 2 that reach only outside the surface and integrate
learning-on state with W and M in it (`ListParseMaskingFieldSolverTest#a0_odeFidelity` and `#a0_options`, which
wait on ART-q1c2.6), 2 that reach only outside the surface and touch no weight
(`ListParseCircuitTest#feedbackArgumentChecks`, the working memory's feedback-argument contract, which the kit
has no argument for, and `ListParseMaskingFieldSolverTest#validation`, the field constructor's checks, one of
which is the legacy 64-item limit), 1 kept by the harness and 1 kept by nature. Before ART-q1c2.7 the 24
weight-free ones were 11 that called the recall or motor-memory classes, 9 that wrote legacy state and 4 that
reached only outside the surface; that bead moved 19 (`feedbackOption` split in two, its size-mismatch assertion
now the kept `circuitRefusesMismatchedCapacity`), found 3 legacy-free, and kept the 2 above. `ListParseSplitTest`
asserts the per-class counts, not these totals. The three legacy-free tests are
`ListParseSerialRecallSolverTest#readoutOmitsAndSorts` and `ListParseMotorMemorySolverTest#stepMatchesEquations`
and `#gateClosesFast`; they reach no legacy class, so there is no second circuit to run them on.

| Class | Moved | Legacy-free | Legacy-only |
|---|---|---|---|
| ListParseCircuitTest | 3 | 0 | 2 |
| ListParseClosedLoopTest | 1 | 0 | 7 |
| ListParseExperimentSmokeTest | 0 | 0 | 3 |
| ListParseFigure13Test | 26 | 0 | 2 |
| ListParseMaskingFieldSolverTest | 1 | 0 | 18 |
| ListParseMotorMemorySolverTest | 3 | 2 | 0 |
| ListParseNormalizationProbeTest | 0 | 0 | 1 |
| ListParseSelectivityTest | 0 | 0 | 8 |
| ListParseSerialRecallSolverTest | 6 | 1 | 0 |

#### Step 3: The selective field on the kit

`cortical.kg14`: description record (chunk enumeration, eq 8 weights from given r), circuit, protocol and
readout. Gates: A0 fidelity of eqs 2, 3, 6 and 7; STORE 2 against `GatedItemWorkingMemory` step for step;
the time-step rule; the Minimum Viable Validation and 64 chunks 320 of 320 exact, both hard: a pick that
differs from the probe's there fails the gate until explained. The hold-out (fields over 6 to 9 items,
prefixes, seeds 0-4, 80 trials): each pick compared to the probe's as (item set, order). A hold-out pick
that differs is rerun with the probe's equations integrated by explicit Euler in double precision at the
kit's step and with the kit's readout, a mode added to `kg14.py` in this step. If the rerun gives the kit's
pick, the difference is the integration method: the trial passes and is reported. If it gives the probe's
pick or a third chunk, the difference is FP32 or a defect, and the gate fails until it is explained, with
one explained case that passes: a symmetric tie. The list's items are the lowest labels and every item set
carries all |J|! permutations of r, so relabelling the unpresented items maps the field onto itself, chunks
onto chunks, each item's weight kept. Two chunks of one size that hold the same presented items with the same
weight on each differ only in unpresented items, start from the same rest state, and follow the same
trajectory; which of them the argmax takes is decided by rounding, in either integrator. A difference passes
as a symmetric tie when the kit's chunk and the rerun's chunk are such a pair (same size, equal W on every
presented item) and the kit's c of the two agree within 1e-6 at the crossing step. Three of the 80 trials pass this way
(6 items seed 0 [0, 1]; 8 items seed 0 [0, 1]; 9 items seed 4 [0]), each a wrong-size pick in the probe, the
rerun and the kit, with the two c equal in FP32. The right-size count is reported against the probe's 71 of
80, with every passed difference named.

#### Step 4: Whole-step cost (ART-tvzs.15)

A hand-fused scalar step of the selective field (both areas, same slab layout) and a JMH comparison with
the role-kernel step at 205 and 3,609 chunks, B = 1 and B = 3. Recorded as ns per step and the ratio. Rule
for what comes next: Step 4 also measures the role-kernel step at the hold-out sizes (516, 1,099, 2,080
and 3,609 chunks), B = 1 and B = 3, and records the cost of one pass of the 80-trial hold-out: each
trial's steps from Step 3's chosen step and its crossing time (t = 30 for a trial with no winner) times
that size's step cost at B = 1 (each hold-out trial is a separate single-list run; the B = 3 cost is
recorded beside it). That pass cost is the unit of `lamina-8jf`'s sweeps. `lamina-8jf`'s protocol declares how many passes
its sweep takes; if passes times that cost exceeds 8 hours on one `lab-m` grant, P2 (ART-q1c2.3) precedes
it. The rule and the unit are recorded on `lamina-8jf`.

### Day 2 Operations

N/A: no persistent resources. The r-vector fixture is a test resource under version control.

### New Dependencies

None.

## Test Plan

- **Scenario**: cARTWORD run after each kit change — **Verify**: every existing gate passes unchanged.
- **Scenario**: K1 scalar constructor, K5 `RateGate.none`, K51 e = 1 — **Verify**: step output
  bit-identical to the pre-change kernel on a recorded cARTWORD trajectory.
- **Scenario**: a role kernel built with a rate gate other than `RateGate.none` where RDR-095's
  equilibrium solves (K55, K57) would run — **Verify**: refused at construction, or the solve applies the
  same factor; a test pins that no LAMINART population carries a gate (condition of kit-K5-view-095).
  Deferred to ART-q1c2.2.6: the solves are RDR-095's K55 and K57, which this RDR does not build.
- **Scenario**: LP08 eqs 2, 3, 5 on the kit — **Verify**: A0 fidelity against a double reference, term by
  term, production class.
- **Scenario**: moved `ListParse*` tests on the kit subject — **Verify**: same assertions pass; the
  learning precondition holds for each moved test; a rounding-only failure is handled as Phase 1 Step 2
  says.
- **Scenario**: STORE 2 on the kit against `GatedItemWorkingMemory` over the published pulse protocol —
  **Verify**: x and y agree within the A0 checker's tolerance at every step; retention while I = 0.
- **Scenario**: feedforward sum and weight layout — **Verify**: direct-sum equality; distinct permutations
  per item set.
- **Scenario**: gate placement — **Verify**: Z occupies one slot per item in the lower slab, is updated
  only by x's layer, and the A0 check of eq 7 passes on the production class.
- **Scenario**: `RateCheck` under K5 — **Verify**: on a gated population the checked value is g_b times
  the shunting rate over the time scale times dt (a gate of 0 never throws).
- **Scenario**: time-step rule — **Verify**: picks at 64 and 205 chunks unchanged at the next halving; the
  self-derivative bound times dt below 1.5 over every run.
- **Scenario**: selective field at 64 and 205 chunks, all ordered lists, seeds 0-4 — **Verify**: every
  winner exact, 320 of 320 and 1025 of 1025, and equal to the probe's.
- **Scenario**: hold-out at 516 to 3,609 chunks — **Verify**: each pick equal to the probe's as (item set,
  order) or passed by the Step 3 rerun rule or its symmetric-tie case; right-size count reported against
  the probe's 71 of 80;
  misses logged as the known limit. This gates agreement with the probe; the kit's own right-size count is
  reported, not gated.
- **Scenario**: whole-step JMH at 205 and 3,609 chunks against the hand-fused step, and the role-kernel
  step at 516, 1,099, 2,080 and 3,609 chunks, B = 1, 3 — **Verify**: numbers and the cost of one hold-out
  pass recorded, and the P2 rule and its unit written on `lamina-8jf`.

## Validation

### Testing Strategy

The gates above, run through the Maven test suite; the 205-chunk, hold-out and JMH runs are tagged slow
and run through `lab-remote`. Done means every Test Plan scenario passes except the rate-gate scenario deferred to
ART-q1c2.2.6, and the hold-out agreement and JMH results are recorded in T2 and in Research Findings
(discoveries 14 to 16).

### Performance Expectations

None asserted. Gap 3 is a measurement; with `lamina-8jf`'s declared pass count it decides the order of P2
and `lamina-8jf` (Phase 1 Step 4).

## Finalization Gate

### Contradiction Check

Gap 1 asked for every `ListParse*` test passing on the kit; this design moves only the tests Phase 1 Step 2
classifies as movable (no W or M read, no state writes, nothing
outside the subject surface); K4 decides only the first of these. Gap 1's text is narrowed to say so. Gap 2 asked for selectivity from 205 to 3,609
chunks; the design commits to 205, and discovery 13 records why. No other contradictions found between
research findings, design principles, and proposed solution.

### Assumption Verification

Six Critical Assumptions are listed. The three about the CG87 field are resolved (one falsified, which
redirected the design; two verified). Of the three the chosen design rests on, the mapping onto the kit is
verified by source search (T2 `094-research-1`); FP32 agreement with the probe and the moved LIST PARSE
tests are not assumed: they are the gates of Phase 1 Steps 3 and 2, run before Step 4.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `Kernels.shuntRate`, `Shunt`, `Layer4`, `Layer6`, `Layer23` | lamina kit | Source Search |
| `WeightedSum` (per-target `outCoef`), `Total`, `OffSurround`, `Surround` | lamina kit | Source Search |
| `FactoredMasking` (`includeSelf`), `Hill`, `Gated`, `Rectified`, `Signal.hill` | lamina kit | Source Search |
| `Habituated` as a layer's gate (`GateSet.update`), `Source.otherScratch`, `AreaPair` | lamina kit | Source Search |
| `OdeFidelityChecker` | lamina tests | Source Search |

### Scope Verification

The Minimum Viable Validation is Phase 1 Step 3's 205-chunk gate, executed in this RDR's implementation.

### Cross-Cutting Concerns

- **Versioning**: N/A
- **Build tool compatibility**: N/A (no new dependency)
- **Licensing**: N/A (AGPL-3.0 headers as existing)
- **Deployment model**: N/A
- **IDE compatibility**: N/A
- **Incremental adoption**: legacy and kit circuits run side by side until ART-q1c2.6
- **Secret/credential lifecycle**: N/A
- **Memory management**: weights at 3,609 chunks over 9 items are 32,481 floats per dense matrix; the
  feedforward complement is the largest; state is per batch member; no allocation in a step

### Proportionality

Right-sized for two circuit ports and a measurement; the equation tables carry the design.

## References

- Cohen & Grossberg 1987, Applied Optics 26:1866-1891, Appendix A (eqs A11-A25).
- Grossberg & Pearson 2008, Psychological Review 115:677-732, Appendix A (eqs 1-8).
- Kazerounian & Grossberg 2014, Frontiers in Psychology 5:1053, eqs 1-10, section 7.1.
- Kazerounian 2012, PhD dissertation, Boston University (embargoed; not read).
- T2 `dyad_rdr`: `094-research-*` (among them 1, 2, 3, 3a, 3b, 3c, 3d, 3-synthesis and 4), `094-measure-1-normalization-probe`,
  `094-measure-2-cg87-full-field-probe`, `094-measure-3-cg87-205-spike`, `094-measure-4-kg14-base-check`,
  `094-measure-5-kg14-calibration-protocol`, `-primary` and `-result`, `kit-K1` to `kit-K5`, `kit-K51`,
  `kit-codesign-094-095`.
- Probes: `docs/masking-field/cg87-probe/`, `docs/masking-field/kg14-probe/`.
- Source reviewed: `src/main/java/com/hellblazer/lamina/cortical/**`, `src/main/java/com/hellblazer/lamina/dynamics/**`.
- Beads: ART-q1c2, ART-q1c2.1, ART-q1c2.6, ART-tvzs.15, `lamina-8jf`.

## Amendment 2026-12-12 (lamina-778): serial recall under the printed noise

The LIST PARSE performance study (docs/list-parse/performance/README.md) scores the circuit's serial recall against the paper's Figure 15 study. Its interface noise was, until
this amendment, one draw per item held as an offset on the working memory from t = 0, the harness's own choice; the print applies SD .015 once, five time units after the recall cue.
The harness default is now the print's timing, and the held reading stays as a named option for error studies. Under the print's timing the printed model recalls every list of 2 to 7 items
in exact order (2000 lists per length, with and without noise .015: 1.000 [.998, 1.000], no perseveration, intrusion or over-length), and so it does not reproduce the serial-recall errors of Figure 15's study. The
P2 error profile is empty under the default; that is a finding about the model and not a failed test. The study's tables that show errors at L = 5 to 7 (exact order .896, .711, .403 at L = 5, 6, 7) were made under the held reading and stay
labelled as held. Nothing above in this RDR changes: its gates concern the kit port and the selectivity probes, not this study.

Correction note, 2026-12-25 (lamina-tj7.15, lamina-jy3), no original text changed:

- The exact recall in this amendment was made with `MotorParams.working()`, which departs from the print in four motor constants, and not with the printed model. With the printed motor under the same timing no list is performed exactly: 0 of 300 at every length from 2 to 7, with and without noise, and every list is performed again and again (`docs/list-parse/performance/records/aftercue/study-printed-n300.txt`).
- The harness cues five units later than the paper, so its noise is five units late as well (`docs/list-parse/performance/README.md`).
- The serial-recall data are those of Henson et al. (1996) in Figure 7 of Grossberg and Pearson (2008). Figure 15 (page_view: p. 46) is a simulation of the motor working memory for a six-item list.
- The port integrates with explicit Euler, a choice of this repository. Grossberg and Pearson (2008, page_view: p. 95) integrate with a fourth-order Runge-Kutta method, which this RDR does not mention.

## Revision History

[One dated line per gate round, as the gate prints it. The findings themselves are
not copied here: they live in the T2 gate records, which keeps the design sections clean.]

- 2026-12-06: Gate round 1 — PASSED (0 Critical, 8 Significant, 0 ship-blocker(s)); blob `ffce996a7273`; critique `dyad_rdr/094-gate-critique-2026-12-06-r1`.
- 2026-12-06: Gate round 2 — PASSED (0 Critical, 5 Significant, 0 ship-blocker(s)); blob `c68bd9211578`; critique `dyad_rdr/094-gate-critique-2026-12-06-r2`.
- 2026-12-06: Text corrections from gate round 2 Significants 4 and 5 (ART-q1c2.1.1); no gate, constant or step changed: RDR-089 row and Gap 1 scope; discovery 7 tied to RDR-089's ruling; Investigation list and References name every research and measure record; CG87 assumption names K1, not K1-K4; time step per moved test; critique `dyad_rdr/094-gate-critique-2026-12-06-r2`, evidence `dyad_rdr/094-research-4`; reviewed by one substantive-critic pass, its one Significant (incomplete dt list) fixed.
- 2026-12-06: K1 interface line amended to the reviewed S1 code (ART-q1c2.1.2, commits d0b7150, 05d5a02): the scalar Hill constructor stores a one-entry array that TermSet reads at stride 0, and TermSet refuses an array whose length is neither 1 nor the cell count; record `dyad_rdr/kit-K1-per-cell-signal-coefficient` revision 3.
- 2026-12-06: Step 2 amended to the S2 code (ART-q1c2.1.3): "calls" for the recall classes, as the split applies it; the parameter record is a copy, with the reason; how the split reads construction; the one test kept because its legacy run moves the weights; the per-class counts.
- 2026-12-06: Step 2 amended to the reviewed S2 fixes (ART-q1c2.1.3): the rule reads a test's code, not its assertions; legacy-only parameter options are outside the surface and the surface's description extras are named; the classifier's added checks and the harness scope; 12 of the 21 moved tests run, 9 are disabled on both; `timeStepConvergedAndStable` moved, so Figure 13 is 20 moved, 8 legacy-only.
- 2026-12-06: Step 3 hold-out disposition amended (ART-q1c2.1.4): a difference that is a symmetric tie between the kit's chunk and the Euler rerun's chunk (same size, equal weights on every presented item, equal c at the crossing step) passes as explained; three trials pass this way. Decided after the S3 test review (critique `ART/critique-77a189acc9839e29a736882ccad17d8458b87f09-ART-q1c2.1.4-2026-12-06-r1`).
- 2026-12-06: Close critique findings fixed in the text (critique `dyad_rdr/094-close-critique-2026-12-06-r1`): Gap 1 states what the moved tests cover and the 26 weight-free legacy-only tests (ART-q1c2.7); Gap 2 and discovery 13 state that 205 chunks is in sample and the hold-out missed its 80 of 80 bar; discovery 16 records the Step 1 cost; the rate-gate scenario is deferred to ART-q1c2.2.6; the hold-out gates agreement only; checklist boxes ticked.
- 2026-12-06: Close critique round 2 findings fixed in the text (`dyad_rdr/094-close-critique-2026-12-06-r2`): Gap 1 no longer says deletion of the legacy classes stops waiting on the learning RDR; the RDR-031 row states the figure clause is not met; discovery 17 records the Fig 13 gaps; Failure Modes states the slow gates are outside CI and names ART-q1c2.2.13 for the run; the by-reason counts give their order.
- 2026-12-06: Fix-check residuals corrected: 24 weight-free legacy-only tests, not 26 (two integrate learning-on state); the RDR-031 figure clause is met in part; discovery 17 names shape, sign and chunk 5; Failure Modes names which oracle comparisons are slow; rule order matches the split test.
- 2026-12-09: Step 2 table and rule amended to the moved tests (lamina-s3h, ART-q1c2.7): 19 of the 24 weight-free legacy-only tests moved, 3 are legacy-free and 2 stay (their reasons in Step 2), and `feedbackOption`'s size-mismatch assertion is the new kept test `circuitRefusesMismatchedCapacity`; the probe asserts trajectory agreement and stays slow-tagged; `frozen` has an allowlist of three tests and the working-memory chunk is checked at 0 on both circuits; the recall and motor-memory classes are not a rule since `ListParseSerialRecall` takes a `Memory`; the subject gains `load`, `workingMemory` and `frozen`; 40 moved, 30 run on both, 10 disabled on both; 41 legacy-only.
- 2026-12-12: amendment (lamina-778): the LIST PARSE performance study's default interface noise is the print's timing (SD .015, once, five units after the cue); under it the printed model recalls every list of 2 to 7 items perfectly and does not reproduce Figure 15's serial-recall errors; held noise stays a named option and the held tables stay labelled. Earlier text is not rewritten.
- 2026-12-12: revision (lamina-v2l, lamina-yc7, lamina-mi8). The three `dynamics` classes that were left, `HabituativeTransmitter`, `ShuntingCompetition` and `ListParseSerialRecall`, are deleted (ee6193f); no circuit used them, and their eq 2 and eq 7 are checked term by term on the kit in `Kg14KitTest`. Text above that says the legacy `dynamics` classes stay until ART-q1c2.6 (Trade-offs, Problem Statement) or that `ListParseSerialRecall.Memory` is implemented by the subject (Step 2 and the 2026-12-09 line) describes the state before that: the test subject has its own surface and the recall readout of the Figure 8a and 8c tests is a private helper of `ListParseSerialRecallSolverTest`. The counts 320 of 320 and 1025 of 1025 (discovery 14, Step 3) are kit-against-probe agreement over lists and stand as that. They are not selectivity evidence beyond what the draws give: the structured field is unchanged by relabeling the items, so the lists of one length in one draw share one outcome, and each size is 5 draws at 4 lengths, 20 outcomes (all exact, Wilson lower bound .566). The hold-out's 71 of 80 and its 9 misses are counts of draws and lengths and do not change; at 3,609 chunks they are 4 of 20. Earlier text is not rewritten.

Correction (2026-12-12): the report cited above as `target/kg14-selectivity.txt` (discovery 14, Step 3) is now committed at `docs/masking-field/kg14-probe/logs/kg14-selectivity.txt`. The original line is not changed.
