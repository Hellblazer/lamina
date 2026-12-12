# RDR-096 tries ledger

Opened 2026-12-07 at Phase 1 Step 0 (bead ART-7l1h.2), before any candidate was scored. Every variant, pair and control
run is listed here with its result, so the number of tries behind any result is visible. The pass rule is in
`docs/rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md`; the scorer is
`src/test/java/com/hellblazer/lamina/cortical/laminart/Rdr096PassRule.java`.

## Output layout

Decided before ART-7l1h.3 queues its runs. Everything under `docs/laminart/rdr-096/`:

    <phase>/<case>/[<READING>/]<STIM>.<start>.fp64.txt     one run's readout (the format of LaminartGateRuns)
    <phase>/<case>/score.txt                               the scorer's output for that case
    <phase>/summary.md                                     what the phase decided
    ledger.md                                              this file

- phase is one of `step0`, `phase1`, `phase1b`, `phase2`, `heldout`, `phase3`, `phase4`.
- case is `printed` (the printed model), a variant id from the RDR table (`A1b`, `D2`, ...), a pair `A2+B2`, a control
  (`positive-tplus-1.0`), a kernel draw (`draw-1` to `draw-8`), or a held-out figure's stimulus set (`heldout/fig7/...`).
- READING is `CENTRE`, `FLOOR`, `CEILING` or `ZERO_AT_HALF`. A kernel draw is one circuit and has no reading directory:
  `step0/draw-3/FIG4.rest.fp64.txt`.
- STIM is the `LaminartStimuli` name, so the attention-off Fig 4 and Fig 5 stimuli carry the names ART-7l1h.1 gives them.
- start is `rest` (from rest) or `printed` (from the printed model's converged state on the same stimulus).
- A fitted case writes its grid under `<case>/grid/<parameter value>/...` and its fit report to `<case>/fit.txt`.
- RDR-095's own outputs stay where they are, `docs/laminart/gates-results/<BIN>/`. They have no start suffix and
  no layer 6 x or layer 4 y, so they are not Step 0's printed-model runs.

## RDR-095's post-hoc variants

These were run after RDR-095 scored its gates and before this pass rule existed. They are listed as recorded in T2
`dyad_rdr/095-gate-results`, T3 `art-architecture/debug-finding-laminart-v2-runaway-background-z` and RDR-096 Gap 1.
Their exact settings were not all recorded. This ledger lists them and does not claim to reproduce them. None was
run on all nine stimuli or scored by a rule; all are Fig 1 low contrast unless a line says Fig 4 or 5. They are not
results.

| Variant | Recorded outcome | Source |
| --- | --- | --- |
| Lattice padded by 8 rows | runaway stays; whether the padded cells carried surround activity was not recorded | Gap 1, T3 |
| Readout time (pre-registered), Fig 1 low only | no time fits better than convergence; best centre-4 error 0.0072 at t 216, before any grouping | T2 |
| V2 T+ scale 1.0 | no runaway, ends 0; c17 0.390 and 0.357, facilitation +0.034; amounts about 0.13 high under [z]+; centre-4 error 0.085 under [z - Gamma]+ | T2 |
| V2 T+ scale 0.9 | no runaway | T3 |
| V2 T+ scale 0.8 | no runaway, no facilitation | T2, T3 |
| V2 T+ scale 0.7 | runaway in the flankers case only | T2, T3 |
| psi = 1 | no runaway, no facilitation | T2 |
| Gamma = 0.3 | V2 never ignites | T2 |
| H x0.5 | does not restore the figure | T2 |
| H_V2 x0.9 | runaway | T3 |
| H_V2 x0.8 | no runaway; stopped the runaway | T3 |
| V12^4 = 2.5 | still runaway. Whether it ran alone is not recorded: T3 lists it in one phrase with V21 0.5 and the 8-row padding | T3, Gap 1 |
| V21 = 0.5 | still runaway. Whether it ran alone is not recorded (same T3 phrase) | T3, Gap 1, T2 |
| V21 = 0 | V1's background goes; V2 still runs away | T3 |
| T+ and T- swapped | V1 alone also runs away | T3 |
| Grossberg & Williamson's eq 26 form | does not restore the figure | T2 |
| Fig 4 and Fig 5 with V2 T+ unscaled | z beyond the line ends 0.37 (Fig 4) and 0.35 (Fig 5) at base; a 0.12 monotone tail with T+ unscaled | T3 |
| "and others" | not recorded | T2 |

RDR-095 also ran the three sensitivity readings (FLOOR, CEILING, ZERO_AT_HALF) on all nine stimuli. That was
pre-registered, and its readouts are in `docs/laminart/gates-results/`; it is the source of the kernel envelope, not a
variant.

## Step 0 results

### Shape criteria against the digitized paper curves (2026-12-07)

Test: `Rdr096PassRulePaperTest`. Regions come from the stimulus rasters (`Rdr096PassRuleTest`), not from any curve.
Every criterion that reads only the paper's curve holds on the digitized curve, so none is dropped.

| Criterion | Reads | Paper's margin | Result |
| --- | --- | --- | --- |
| G1 Fig 1b, cells 17 and 18 | paper only | +0.01525 (cell 17 0.256343 against 0.241098; cell 18 equal) | holds |
| G2 Fig 1c, cells 17 and 18 | paper only | +0.02046 (cell 18 0.280967 against 0.260512) | holds |
| G3 Fig 3e | paper only | +0.00729 (cross 0.250050 below alone 0.257342); iso below cross by 0.0558 | holds |
| G4(a) Fig 4c | paper only | +0.11469 (first third against last third, cells 6 to 18 and 31 to 43) | holds |
| G4(b) Fig 4c | needs attention off | not in the paper | scored on the model only |
| G5(a) Fig 5c | paper only | +0.14419 (gap cells against cells 42 to 51) | holds |
| G5(b) Fig 5c | paper only | +0.15417 (first segment against the other four) | holds |
| G5(c) Fig 5c | needs attention off | not in the paper | scored on the model only |

Two facts about the digitized files that the scorer handles and that anyone reading the files will meet. Fig 4c has no
sample at cell 18 (cell 17 is followed by cell 19), so the first-third mean reads 12 cells; the mean skips cells that
were not digitized. Fig 5c has none at cells 49 and 50, so the past-end mean reads cells 42 to 48 and 51.

### Cross-check of the scorer on RDR-095's committed FP64 readouts

Test: `Rdr096PassRuleResultsTest`. This is not the Step 0 record of the printed model's fractions, which ART-7l1h.3
makes from the Step 0 runs. It checks that this scorer reads the same sample classes and envelopes as the numbers the
RDR cites. Envelope: the four readings' FP64 readouts. Every digitized sample that is not clipped-end is considered.

| Figure | Uninformative (RDR cites) | Printed model passes, calibration rule, every sample compared |
| --- | --- | --- |
| 1b | 8 of 30 (8 of 30) | 4 of 30 |
| 1c | 4 of 32 | 0 of 32 |
| 3e | 0 of 3 (0 of 3) | 0 of 3 |
| 4c | 5 of 44 (5 of 44) | 1 of 44 |
| 5c | 14 of 49 (14 of 49) | 1 of 49 |

The null control holds on these readouts: every fraction is below 80% (6 of 158 samples in all). Gap 2 measures at
CENTRE: Fig 3e -0.0962, Fig 4c -0.0558, Fig 5c -0.1046 (the RDR states about -0.096, -0.056, -0.105). Fig 1 floor
measure at CENTRE: 0.1786. Shape criteria on the printed model at CENTRE: G1 holds (+0.0757), G2 holds (+0.2061), G3
holds (+0.00367), G4(a) misses (-0.0150), G5(a) misses (-0.0863), G5(b) holds by +0.00015.

The printed model's shape margins at each kernel reading, from the committed FP64 readouts (`Rdr096PassRuleResultsTest.thePrintedModelsShapeMarginsAtEachReadingAreTheOnesTheLedgerQuotes`):

| Criterion | CENTRE | FLOOR | CEILING | ZERO_AT_HALF |
| --- | --- | --- | --- | --- |
| G1 | +0.0757 | +0.1390 | +0.0751 | +0.1154 |
| G2 | +0.2061 | +0.1699 | +0.2368 | +0.2070 |
| G3 (smaller of iso below cross, cross below alone) | +0.00367 | +0.00906 | +0.02638 | +0.03810 |
| G4(a) | -0.0150 | -0.0121 | -0.0207 | -0.0207 |
| G5(a) | -0.0863 | -0.0725 | -0.0959 | -0.0968 |
| G5(b) | +0.00015 | -0.0204 | +0.0060 | -0.0238 |

G5(b) flips with the kernel reading: it holds at CENTRE and CEILING and misses at FLOOR and ZERO_AT_HALF. G3 holds at
every reading, by +0.0037 at the smallest (cross below alone at CENTRE; the fix check's +0.043 for cross below alone at
FLOOR is a different margin from the criterion's smaller one, +0.0091 there). G1, G2 hold at every reading, G4(a) and G5(a)
miss at every reading. The eight kernel draws are not scored here; `Rdr096PassRule.stability(readings, draws)` takes
each criterion's result per reading and per draw, and ART-7l1h.3 supplies the draw results from its Step 0 runs.

### Step 0 runs, controls and decision (2026-12-07, ART-7l1h.3)

Runs: `Rdr096Step0Runs` on chas under `LaminartRun.Spec.RDR096`; scored by `Rdr096Step0Score` into
`step0/score.txt`. Printed group 60 of 60 converged (44 at the default pad, 16 at pad 8), no reruns. Positive group
(V2 T+ 1.0) 88 of 88 converged. Power group (kernel draws, seeds 1 to 8, from rest) 85 of 88 converged, 8 reruns to
t 40000; draw 2 did not converge on FIG5_ATT_OFF and draw 6 on FIG5 and FIG5_ATT_OFF, so draws 2 and 6 fail every
calibration figure (n = 2 for every figure).

Cross-check: the 36 printed runs at the four readings match RDR-095's committed FP64 readouts exactly (readout
difference 0, same t at every run).

Null control: OK. Printed pass fraction with every sample compared: 1b 13.3%, 1c 0%, 3e 0%, 4c 2.3%, 5c 2.0%; under
the criterion in force (every figure underpowered, so floor and below-axis samples only) 0% where any sample is compared.

Positive control: OK. The variant passes its own four-reading envelope on 22 of 22 Fig 1b value samples; the printed
envelope passes 2 of 22. Mean amount shift at CENTRE +0.0917 (the RDR says about 0.13). Second starts: 43 of 44
stimulus and reading pairs are bistable (readouts 0.01 to 0.31 apart). The debugger ran CENTRE FIG4 from both starts
to t 40000 with the production step: each end state is stable (readout drift after the stop below 1e-5; noise sd 0.01
returns to it), and starts between them reach at least two further stable states. The stopping rule and the state
load were ruled out (T3 `debug-finding-laminart-rdr096-step0-positive-control-bistability`). At T+ 1.0 the circuit is
multistable; the RDR's Bistability paragraph catches this case, as its Risks text expects. Reported, not part of the
control's ok (ART-7l1h.3 item 4).

Power control: no calibration figure keeps its value samples.

| Figure | Draws passing | n | e | Cause | Non-converged draws that would pass on amount |
| --- | --- | --- | --- | --- | --- |
| 1b | 0 of 8 | 2 | 6 | ENVELOPE | 0 of 2 |
| 1c | 0 of 8 | 2 | 6 | ENVELOPE | 2 of 2 |
| 3e | 2 of 8 | 2 | 4 | ENVELOPE | 1 of 2 |
| 4c | 1 of 8 | 2 | 5 | ENVELOPE | 1 of 2 |
| 5c | 5 of 8 | 2 | 1 | JOINT | 2 of 2 |

Draws pinned at zero entries may overstate power (fix check a2bbd14e24fc), which would only lower these counts.

Decision: STOP. 0 of 5 calibration figures keep their value samples; at least 2 are needed. The calibration set
cannot gate: a kernel draw within the readings' uncertainty moves the printed model's Fig 1b, 1c, 3e and 4c curves
further than the four readings span, so the envelope is too narrow to tell a candidate's effect from the kernel's
uncertainty. Close wording, per figure: "inconclusive: envelope too narrow" for 1b, 1c, 3e and 4c; for 5c the envelope
failure and the two non-converged draws together, neither alone.

Shape criteria on the eight draws (reported, ledger item 1): G1 holds on 4, G2 on 6, G3 on 5, G5b on 4; G4a, G4b and
G5a on 0; G5c on 1. Held in fewer than half the draws: G4a, G4b, G5a, G5c, each of which the printed model also misses
at CENTRE, so item 1's trigger changes nothing.

FIG1_PAD diagnostic: pad 8 against pad 4 on the 34 plotted cells differs by up to 0.12 (CENTRE) and 0.22 (CEILING,
ZERO_AT_HALF) on Fig 1b with low-contrast flankers, about 0.05 without flankers.

Printed-model multistability probe (2026-12-07, after the Step 0 decision; exploratory, decides nothing in Step 0).
`Rdr096BistabilityProbe` on chas, CENTRE, the 11 calibration stimuli, 4 starts each: start 0 the T+ 1.0 variant's
from-rest end state, starts 1 to 3 seeded random convex mixtures (2 or 3 sources, flat Dirichlet weights, value noise
of 20%, clipped to each variable's range) of the other printed CENTRE end states on the same lattice and the variant's.
The printed model (T+ .625) ran from each start under `LaminartRun.Spec.RDR096`; its end readout was compared with the
committed printed-from-rest readout at the compared cells, bistable when both converged and they differ by more than
0.01. Output `probes/bistability/` and `probes/bistability/summary.txt`. Result: 42 of 44 starts began more than 0.01
from the rest branch; 41 converged (3 on FIG5 and FIG5_ATT_OFF did not by t 40000); 36 of those ended on a state other
than the from-rest one, 0.013 to 0.216 away; every one of the 11 stimuli has more than one end state, most 3 to 5.
The printed model is multistable on every calibration stimulus. Its from-rest readout, which every figure is compared
with, is one attractor among several, and the RDR's bistability rule as written would fail the printed model itself.

Reading the power-control causes after the probe (2026-12-07, at close; changes no computed label). The cause labels
above are as the scorer computed them. For 1b, 4c and 5c the narrow envelope is attractor selection, not
parameter sensitivity: the kernel draws sit about 0.14 from the printed CENTRE readout, with at most a few near it.
FIG1_LOW_ALONE has one draw 0.002 away and seven 0.141 to 0.164 away; FIG1_LOW_FLANKERS has all eight 0.150 to 0.213
away; FIG4 two at 0.002 and six 0.097 to 0.169; FIG5 draws sit 0.006 to 0.019 or 0.14 to 0.16 away. Figs 1c and 3e
are plain narrow envelopes: their draws are 0.002 to 0.038 (1c) and 0.000 to 0.042 (3e) from the printed readout,
with no second group. Figure: `summary.png`, row 3.
The question this leaves, which attractor the papers' curves sit on and whether the start protocol is the
difference, is ART-7l1h.16.

## Rules this ledger fixes where the RDR is silent (2026-12-07, before any candidate is scored)

None of these changes a criterion, a threshold or a sample class the RDR states. Each fills a detail the open items
(`dyad_rdr/096-fix-check-0345c745a85b`, `-1211fa9b4c27`) name. The reading and the minimum count are each one constant
in `Rdr096PassRule` (`VERDICT_READING`, `MIN_COMPARED_HELD_OUT`).

Item 1, the reading the shape criteria are scored at. The verdict on G1 to G5 is taken at the CENTRE reading, the
reading in force, which is also where the fit and the Gap measures are read. The other three readings and the eight
kernel draws are scored for the printed model and for each candidate and reported: a criterion that holds at CENTRE
and fails at another reading or in some draws is marked reading-sensitive, and the verdict stays at CENTRE.
Reading-sensitivity never decides a verdict. If ART-7l1h.3's draw runs show a criterion that the printed model fails in
more draws than it passes, treating that criterion differently would change a pre-declared criterion; that goes to Sam
before any candidate is scored, and nothing here pre-empts it.

Item 1 also fixes how a shape criterion reads a curve. A model curve with a NaN in a region fails the criterion
(margin NaN); only a digitized curve skips cells that were not digitized (Fig 4c cell 18, Fig 5c cells 49 and 50).

Item 2, the controls, the fit objective and the Gap 2 means with underpowered figures.
- Null control: each figure is scored under the amount criterion in force after the power control (value samples
  dropped on an underpowered figure). A figure with no amount criterion has no fraction; it is listed as undefined and is
  not a violation. The assertion covers the figures that have a fraction, and the control is not ok when no figure has
  one (nothing was measured).
- Positive control: it reads Fig 1b's value samples whatever Fig 1b's power. It tests the value comparison; the floor
  rule never reads the paper, so a floor-only control could not show a miss. The variant's reading in force (CENTRE) is
  the "paper"; its own four-reading envelope must pass it, and the printed model's must miss it.
- Fit objective: the mean over the figures that keep their value samples of each figure's mean squared error on its
  value samples. A figure whose value samples are dropped does not enter. No such figure: no fit.
- Gap 2 means: computed and reported for every figure. A move on a figure that has lost its value samples is reported
  and does not count toward a pair or toward "moves a measure". The Fig 1 floor measure reads floor samples, which an
  underpowered figure keeps, so it always counts.

Draw convergence (RDR lines 286 to 287), stated here because the RDR does not. A draw that does not converge or
diverges on any stimulus of a scope fails every figure of that scope, whichever figure the stimulus belongs to. The two
scopes are separate. Calibration scope: the 11 calibration stimuli and the five calibration figures. Held-out scope: the
held-out stimuli and held-out figures. A held-out stimulus failing fails every held-out figure for that draw and never
changes a calibration figure's power, and the reverse. Pinned by `aDrawThatFailsOnAStimulusOfAnotherFigure...` and
`aHeldOutStimulusFailingNeverChangesCalibrationPower...`.

Held-out power sample set (RDR line 336, "as for a calibration figure"). The literal reading is taken: a draw is
scored on all of the figure's value samples, for held-out figures as for calibration ones
(`Rdr096PassRule.POWER_SAMPLES = ALL_VALUE`). The effect: a value sample whose printed-model envelope is wider than
0.05 is uninformative for candidate scoring and skipped there, but it counts toward a draw's 80% in the power control,
where a wide envelope is passed easily; a figure with many such samples is therefore easier to power than to score. The
other reading (`INFORMATIVE_ONLY`) is in the code so ART-7l1h.3 can report both counts. Changing the constant is a
change of this rule and goes to Sam.

Item 3, candidate scoring.
- The printed model's four-reading envelope decides whether a sample is uninformative, for every candidate. It is a
  property of the sample, fixed once, so a candidate cannot widen its own envelope to leave a sample out. The candidate's
  own widths are reported and decide nothing. This matches the RDR's rule that a held-out figure's capped status is
  decided once, under the printed model's envelope, and holds for every candidate.
- Minimum compared samples: a held-out figure needs at least 3 compared samples (after uninformative samples are left
  out) to have an amount criterion. Fewer, and it has none: it is scored on shape alone, and fewer than 3 compared
  is treated as ordering-only for the ladder. That is a recorded fill: the RDR's ladder text is not changed here, and
  whether it should say so goes to Sam. The number is a choice made here, before any held-out figure exists. Three is
  the size of Fig 3e, the smallest figure, and the smallest set the rule is applied to. It does not apply to the
  calibration set or to an underpowered figure's floor and below-axis samples, where the RDR's own rule ("a figure with
  neither has no amount criterion") stands. `Rdr096PassRule.heldOutFigure` carries it, with the cap (more than 20%
  uninformative, a property of the figure whatever its basis) and the clean-figure test (not capped, not ordering-only,
  not underpowered).
- A held-out file is loaded through `Rdr096PassRule.loadHeldOut`, which fails when the file has no seal entry and
  asserts the seal before the parser runs. The seal assert is `LaminartGateScore.assertSealed`, shared with the
  held-out gate test.

Item 4, the RDR's wording (line 273's broken sentence; "Phases 1 and 1b do not run", which is wrong because Step 0 is
inside Phase 1). Not done here. It follows the review of the scorer, under standing grant 3.

## Rule-to-test map

| RDR rule | Test |
| --- | --- |
| Regions from the rasters: Fig 4 line 6 to 43, thirds 6 to 18 and 31 to 43; Fig 5 span 6 to 41, segments, gaps, past-end 42 to 51 | `Rdr096PassRuleTest.fig4RegionsComeFromTheRaster`, `fig5RegionsComeFromTheRaster`, `regionsReadRows5And6OnlyAndAnyOfTheTwo` |
| G1, G2, G3 | `g1WithFlankersAboveWithoutAtCells17And18`, `g2WithFlankersBelowWithoutAtCells17And18`, `g3IsoBelowCrossBelowAlone` |
| G4(a), G4(b) | `g4aFirstThirdAboveLastThird`, `g4bAttentionEnhancementIsPositiveAtTheStartAndDecays` |
| G5(a), G5(b), G5(c) | `g5aGapCellsAbovePastEndCells`, `g5bFirstSegmentAboveTheOtherSegments`, `g5cAttentionEnhancementOverTheFirstSegmentIsAboveZero` |
| Missing digitized cells | `aCriterionWithMissingDataFailsAndIsNotNaNPassing`, `aPaperCurveMeanSkipsCellsThatWereNotDigitized` |
| Shape criteria against the paper's curves (Step 0, first clause) | `Rdr096PassRulePaperTest` |
| Item 1, the reading | `shapeVerdictIsTakenAtCentreAndTheOtherReadingsAreReportedOnly` |
| Envelope, tolerance widened by sigma | `envelopeIsMinAndMaxOverTheReadingsAndWidthIsTheirDifference`, `valueSampleIsInsideTheEnvelopeWidenedBySigma` |
| Sigma from the provenance header | `sigmaIsParsedFromTheProvenanceHeaderNotFixed`, `Rdr096PassRulePaperTest.sigmasAreTheProvenanceRecordsAxisMapResiduals` |
| Sample classes: value, floor, below-axis, clipped-end | `valueSampleIsInsideTheEnvelopeWidenedBySigma`, `floorAndBelowAxisSamplesPassWhenTheEnvelopeReachesWithinSigmaOfZero`, `clippedEndSamplesAreNotCompared`, `basisSelectsWhichSampleClassesAreCompared` |
| Uninformative above 0.05; reported on calibration; skipped and capped held out | `uninformativeIsAnEnvelopeWiderThan005AndItIsReportedOnCalibration`, `onHeldOutUninformativeSamplesAreSkippedByTheProtocolsEnvelopeNotTheCandidates`, `aHeldOutFigureWithMoreThan20PercentUninformativeIsCapped` |
| 80% of compared samples | `aFigurePassesOnAmountAtEightyPercentOfComparedSamples` |
| Item 3, minimum compared | `aHeldOutFigureNeedsAtLeastThreeComparedSamplesForAnAmountCriterion` |
| Seal asserted before parsing (Step 8) | `aSealedFileIsCheckedBeforeItIsParsed` |
| Null control (and item 2) | `nullControlEveryPrintedFractionIsBelowEightyPercent`, `nullControlIsUndefinedForAFigureWithNoAmountCriterion`, `Rdr096PassRuleResultsTest.theNullControlHoldsOnTheCommittedPrintedModelResults` |
| Positive control (and item 2) | `positiveControlPassesTheVariantAgainstItselfAndMissesThePrintedModelOnValueSamples`, `positiveControlFailsWhenThePlumbingCannotTellTheModelsApart` |
| Power control: value samples only, non-converged draw fails, fewer than 6 of 8 | `aDrawPassesOnValueSamplesOnlyAgainstThePrintedEnvelope`, `aFigureIsUnderpoweredWhenFewerThanSixOfEightDrawsPass` |
| Underpowered figure: shape kept, floor and below-axis kept, no amount criterion if neither | `anUnderpoweredFigureKeepsItsShapeCriteriaAndScoresOnFloorAndBelowAxisAlone`, `aFigureWithNeitherValueNorFloorSamplesHasNoAmountCriterion`, `aFigureWithAnAmountCriterionThatFailsFails` |
| Fewer than two figures keep value samples: the set cannot gate | `theCalibrationSetCannotGateWhenFewerThanTwoFiguresKeepValueSamples` |
| Draw convergence scope, calibration and held-out | `aDrawThatFailsOnAStimulusOfAnotherFigureFailsEveryCalibrationFigureOfThatDraw`, `aHeldOutStimulusFailingNeverChangesCalibrationPowerAndFailsEveryHeldOutFigure`, `powerNeedsExactlyEightDraws` |
| Held-out power sample set | `heldOutPowerReadsAllValueSamplesAsCalibrationDoes` |
| Held-out verdict: minimum compared, cap, underpowered basis, clean | `aHeldOutFigureWithTwoComparedSamplesIsOrderingOnly...`, `theHeldOutMinimumDoesNotApplyToAnUnderpoweredFigures...`, `aCappedHeldOutFigureIsNotCleanWhateverItsBasis` |
| Held-out seal fails closed | `aHeldOutLoadFailsClosedWhenTheFileHasNoSealEntry`, `aSealedFileIsCheckedBeforeItIsParsed` |
| Null control with no defined figure; unknown statuses; duplicate cells; the empty calibration set | `aNullControlWithNoDefinedFigureIsNotOk`, `anUnknownSampleStatusIsRejected`, `aPaperCurveRejectsTwoSamplesAtOneCell`, `theCalibrationSetCannotGate...` |
| Model curves fail closed on NaN; paper curves skip undigitized cells; G5(b) is the mean of the others | `aModelCurveWithNaNInARegionFailsClosed`, `aPaperCurveMeanSkipsCellsThatWereNotDigitized`, `g5bComparesTheFirstSegmentWithTheMeanOfTheOthersNotTheirMaxLastOrMinimum` |
| Stability over readings and draws | `shapeVerdictIsTakenAtCentreAndTheOtherReadingsAreReportedOnly`, `stabilityTakesTheEightDrawsToo` |
| Gap measures, a move above 0.01 with the predicted sign | `fig1FloorMeasureIsTheMeanModelValueOverTheFloorClassSamples`, `gap2MeasureIsTheMeanSignedErrorModelMinusPaperOnValueSamples`, `aMoveIsAChangeAbove001WithThePredictedSign`, `Rdr096PassRuleResultsTest.thePrintedModelsGap2MeasuresAtCentreAreNegativeAsTheRdrStates` |
| Item 2, Gap 2 moves and the fit objective with underpowered figures | `aGap2MoveOnAFigureWhoseValueSamplesAreDroppedIsReportedAndDoesNotCount`, `theFitObjectiveIsTheMeanOfTheKeptFiguresMeanSquaredErrors` |

## ART-7l1h.1: harness rules where the RDR is silent (2026-12-07, before ART-7l1h.3 runs)

The run harness is `LaminartRun`; the parameters are `LaminartEquations.Params`; the kernel draw is
`LaminartData.kernelDraw`. None of these changes a threshold the RDR states. Each fills a detail the RDR leaves open;
each is pinned by the test named.

1. Rerun to 40000. The copy is deterministic, so a run not converged at t = 10000 is continued to 40000, which is the run
   started again, bit for bit. `Result.rerun()` says the run went past the cap (converged after it, or not converged at
   40000, or diverged after the cap), and `Tally` counts those. Tests: `aRunNotConvergedAtTheCapIsRerunAndTheRerunIsTheRunContinued`,
   `theTallyCountsOutcomesRerunsAndRestarts`.
2. Diverged is a non-finite max |dx/dt| or any integrated value (v, m, z, s) with |value| above 1e6. The shunting
   populations stay below 1 or below the kernels' mass, a few; 1e6 is growth without limit, and the bound sits well inside
   the largest finite double so that it, and not overflow, decides. Tests: `theDivergenceBoundIsOneMillion` (2e6 diverged, 5e5
   not), `aNaNRateIsDivergedAndWorstReportsIt`, `aRunThatBlowsUpIsDivergedAndWorstNamesTheBlowUp`.
3. Stiffness. The check is the largest lambda dt over the four populations, at most 0.5 (0.5 passes, the next double fails).
   A step that fails it ends the attempt, and the run restarts from the start at half the dt, at most 8 times (dt 0.1 down to
   0.1/256). If the 8th halving still fails, the result is its own outcome `STIFFNESS_UNMET` with the last attempt's copy; it
   is not counted diverged and not bistable, it cannot pass, and it is reported. The RDR names no outcome for it. Tests:
   `theStiffnessBoundIsHalfAndHalfPasses`, `theStiffnessCheckHalvesDtUntilLambdaDtIsAtMostHalf`,
   `aStiffnessCheckThatCannotBeMetIsItsOwnOutcomeAndKeepsTheLastAttemptsRun`.
4. Order within a step: the divergence test, then the stiffness check. The RDR gives no order. Divergence first means a
   genuine blow-up at a dt that passes the check is reported diverged and not halved away; a blow-up that a too large dt
   causes trips the check at its first stiff step first, because lambda dt is measured at the state the step starts from and
   the stiff populations are stiff at rest. Tests: `aNaNRateIsDivergedAndWorstReportsIt` (halvings 0) and the dt 0.4 case.
5. Bistability: strictly "more than 0.01" (RDR: "differ by more than 0.01"), so a difference of exactly 0.01 is not
   bistable. It needs both runs converged, so a run that did not converge is "not converged" or "diverged" by its own outcome.
   The compared samples are the readout samples the caller passes as a mask, all of them by default. The printed model's run
   must have converged, or the second start is refused. Tests: `theBistableDecisionIsStrictlyAboveOneHundredth` (.0099, .01,
   .0101), `aMaskThatExcludesTheDifferingSamplesLeavesTheVariantNotBistable`, `aRunThatDidNotConvergeIsNeverBistableWhateverTheReadoutsSay`.
6. A4. Both starts are stepped to exactly the same t (`LaminartRun.runAtT`, `twoStartAtT`), with no convergence test, outcome
   `READ_AT_T`; nothing is called bistable and the difference at that t is reported (RDR: A4's fitted readout time "is exempt
   from the converged comparison"). The trajectory for the time fit is a sampling run: the probe is read every 100 from t = 100
   to the last sample time, and the run keeps stepping to that time whether or not it converged, so every grid point is a real
   sample. Its outcome and time are those of the convergence; `probeAtConvergence` is the probe at that step; `endT` is where
   stepping stopped and `eq` is the state there. The run record carries the samples as `sample-<i>` lines and the end t. A run
   that diverges stops sampling. Tests: `aSamplingRunKeepsSteppingToTheLastSampleTimeWhetherOrNotItConverged`,
   `twoStartAtTReadsBothStartsAtOneTAndCallsNothingBistable`, `aSamplingRunWritesItsSamplesAndTheEndTime`.
7. Fig 1 pad (A6). `LaminartStimuli.input(pad)` and `build(..., pad, attPeak)` take the pad; a negative pad is refused. The
   readout derives the pad from the lattice width (the raster is 8 wide), reads the bar columns at 3 + pad, and returns a curve
   of 26 + 2 pad cells; `LaminartReadout.fig1Index(cell, pad)` maps a gate curve cell (1-indexed, defined at pad 4) to the same
   raster row at another pad. A scorer reading a pad-p curve at the digitized cells must use it. The RDR does not declare A6's
   pad value or the compared cells for the FIG1_PAD reading; this bead chose neither. Declared 2026-12-07, before any run:
   the FIG1_PAD reading is pad 8 (a 42-cell lattice), compared on the 34 plotted cells (pad-4 cells 1 to 34) through
   `fig1Index`. A pad below 4 would put the plotted curve off the lattice, so the only other reading the figure allows is a
   lattice wider than the plot; 8 doubles the margin and matches the size of RDR-095's unscored padding probe. Tests: `theFig1ReadoutAtAnyPadIsTheDefaultPadsAtMatchingBarCells`, `theFig1BarColumnIsThePadPlusThreeAndTheDefaultIsTheConstant`,
   `aNonFig1WidthAndANegativePadAreRefused`.
8. Kernel reading. `kernelSeed` 0 reads the `Bin`; 1 or more draws each file uniformly between its FLOOR and CEILING readings
   (the draw has no bin). A seed with a `Bin` other than CENTRE is refused by the constructor, a negative seed by `Params`,
   so a seed-3 run cannot be mistaken for another reading. The run record carries `params` (T+ scale, V21, V12^4, lambda,
   seed) and the `bin`. Tests: `aNegativeSeedIsRefusedAndASeedNeedsTheCentreBin`,
   `theRecordCarriesTheParametersAndTheKernelReadingSoASeedRunIsNotMistakenForCentre`.
9. The constant-path check. "At 0.625 the parameter path is the constant path" is pinned two ways. One JVM, bit for bit:
   the default constructor and `Params.PRINTED` are one run. And against the values the code produced before `Params`
   existed (lamina 9f30fe0, macOS aarch64), `src/test/resources/.../pins/constant-path.txt` (state(), the three measurement
   arrays, maxDxDt, t; Fig 1 low flankers 300 steps, and the 5 by 7 attention lattice 200 steps), compared at relative
   1e-9 with an absolute floor of 1e-12. Bit patterns are not pinned: a SHA-256 of them failed on chas (Linux x86) because
   `Math.exp` and `Math.pow`, which build the retina and the DoG kernels, round differently there. The tolerance: each such call
   differs by at most one ulp between platforms (1.1e-16 relative), and 200 to 300 explicit Euler steps of contractive dynamics
   at lambda dt up to 0.5 amplify that measurably little: moving every Math.exp and Math.pow result by one ulp (random sign) in the pre-Params code changed the state by at most 3.2e-13 relative, so 1e-9 is at least 3 orders above platform jitter; and a 1e-6
   relative change of any one parameter moves the state by more than 1e-9, which `theToleranceSeesTheSmallestChangeThatMatters`
   asserts. The kernel loader's hash (pure parsing and IEEE arithmetic) and the seed 1 and 8 draw pins (`SplittableRandom`
   and IEEE arithmetic) stay as SHA-256 pins; they use no `Math` function.
10. The Step 0 runner (ART-7l1h.3) must use `LaminartRun.Spec.RDR096` and `LaminartRun`. `LaminartGateRuns`'s slow test still
    runs RDR-095's rule (`Spec.rdr095`: a cap in steps, no rerun, no stiffness restart) and writes its `fp64-run.txt` records
    in RDR-095's layout; its `Tally` line prints zero reruns by construction.
11. Sampling mode. A run in sampling mode keeps stepping to the last sample time after it converges; a divergence or a
    stiffness failure after convergence replaces CONVERGED as the outcome. Test of the converged branch:
    `aSamplingRunKeepsSteppingToTheLastSampleTimeWhetherOrNotItConverged`; the override is read from `LaminartRun.attempt`,
    not tested.

## D1 to D4: Grossberg & Raizada (2000)'s three values (ART-7l1h.15, 2026-12-07, before any run)

The variants are `Rdr096Variants` (`src/test/java/com/hellblazer/lamina/cortical/laminart/Rdr096Variants.java`), each a
`Params` of the FP64 copy, with the case id used in the output layout above (`phase1/D1/...`). The test is
`Rdr096VariantsTest`: each equals the printed `Params` but for the field it names; D4 is the three together; one step from
`LaminartParamsTest`'s seeded state each changes only what it names; at V1 alone D1 and D2 are the printed model and D3 is
the only one that acts.

| Id | Reading | Changes (one step, seeded state) |
| --- | --- | --- |
| D1 | V21 = 1.5 (printed 1) | x1, y1 |
| D2 | V12^4 = 2 (printed 5) | y2 |
| D3 | lambda = 2.5 in eq 20 (printed 1.5) | z1, z2, then x1, y1, x2, y2 |
| D4 | D1, D2 and D3 together | z1, z2, then x1, y1, x2, y2 |

No fitted parameter; V2's T+ scale stays 0.625 and the kernel reading and start are the runner's. D4 never enters a pair
(`Rdr096Variants.PAIRABLE` is D1 to D3). At V1 alone only D3 can be tested, as the RDR's V1-only column says; D4 at V1 alone
is D3. delta_z (0.125 against 0.0125) is not a candidate.
`Variant.testableAtV1Only` (D3 only) and `Variant.countsOnSource2000` (false for all four) carry the V1-only column and the
rule that a figure whose source is the 2000 paper cannot count for D1 to D4; a scorer reads them, test
`theV1OnlyAndSource2000FlagsAreTheRdrTables`. PAIRABLE is an upper bound: a pair is still admitted only when each member
alone moves a measure with its predicted sign.

## ART-7l1h.3: Step 0 runner and scorer rules where the RDR is silent (2026-12-07, before any Step 0 result is read)

Recorded before any Step 0 result is read. None of these changes a criterion, a threshold or a sample class the RDR
states. The runner is `Rdr096Step0` and `Rdr096Step0Runs`, the scorer `Rdr096Step0Scorer` and `Rdr096Step0Score`
(`src/test/java/com/hellblazer/lamina/cortical/laminart/`).

1. The 11 calibration stimuli are the nine of RDR-095 and two more: Fig 4 and Fig 5 with attention off, named
   `FIG4_ATT_OFF` and `FIG5_ATT_OFF`. They are the `FIG4` and `FIG5` stimuli with the attention peak set to 0 (an all-zero
   attention field); nothing else differs. G4(b) and G5(c) read them. Test: `theElevenStimuliAreTheNinePlusFigs4And5WithAttentionOff`.

2. The printed model also runs at the FIG1_PAD reading (case `printed-pad8`): pad 8, a 42-cell lattice, the four Fig 1
   stimuli at the four readings, 16 runs, from rest. They have two roles. They give A6's second start its pad 8 printed
   state. And the scorer prints, for each, the largest difference between the pad 8 readout and the pad 4 readout on the
   34 plotted cells, read through `LaminartReadout.fig1Index(cell, 8)`. That difference is a diagnostic. Nothing is
   scored against the paper at pad 8 at Step 0. The 16 runs are counted in the 236 and are not among the 44 printed runs
   the four-reading envelopes are built from. Test: `thePad8DiagnosticReadsThePlottedCellsThroughFig1IndexAndSaysSo`.

3. Output files, in the layout above. A run writes `<STIM>.<start>.fp64.txt` (the RDR-095 line) and
   `<STIM>.<start>.fp64-run.txt` (the run record, written last: its presence says the run is complete). A printed run that
   converged also writes `<STIM>.rest.fp64-state.gz`, the full state a second start loads, in binary and exact, tagged with
   the run's identity so another reading's state is refused. A second start whose printed run did not converge writes
   `<STIM>.<start>.fp64-refused.txt` instead of a record (the RDR refuses a second start from a state that is not
   converged). A run writes one of the record and the refusal, and writing either deletes the other, so a stale file of an
   earlier attempt cannot contradict the new one; a printed run that does not converge also deletes its old state file.
   The scorer writes one report for the phase, `step0/score.txt`, not one per case. Tests:
   `aRunWritesARecordOrARefusalAndDeletesTheOtherSoNoStaleFileContradictsIt`, `aSecondStartIsRefusedWhenThePrintedRunDidNotConverge`.

4. Positive control: it is ok only when the scorer says so (the variant passes against its own four-reading envelope, the
   printed model's envelope misses it) and every Fig 1b run it read converged, rest starts at the four readings, both
   curves. A control read from runs that did not converge says nothing. Its bistability (rest start against printed start)
   is reported and is not part of ok. Tests: `aPositiveControlReadFromARunThatDidNotConvergeIsNotOk`,
   `theSecondStartsOfThePositiveControlAreComparedAndABistableOneIsReportedButDoesNotMakeTheControlNotOk`.

5. Shape criteria on a draw (scope rule, the "Draw convergence" rule above applied to G1 to G5). A draw that did not
   converge or diverged on any of the 11 calibration stimuli fails every shape criterion on that draw, as it fails every
   figure's power, whichever stimuli the criterion reads. A criterion holds on a draw when the draw converged on every
   calibration stimulus and its margin is above 0. `drawsPassing` counts accordingly. Test:
   `aDrawThatDidNotConvergeOnOneStimulusFailsEveryCriterionOfTheScopeOnThatDraw` (draws 1 to 4 fail on `FIG5_ATT_OFF`
   alone, which only G5c reads, and G1 holds on 4 draws).

6. Why a figure is underpowered. A draw fails a figure either by not converging on every calibration stimulus (n of the
   eight draws; each fails every figure) or by converging and failing on amount (e); p draws pass, and p + n + e is 8.
   A figure is underpowered when p is below 6. Three failing draws alone leave fewer than 6 passing (8 - 6 + 1 = 3). The
   label of an underpowered figure:
   - ENVELOPE: e is at least 3 and n is below 3. The envelope failures alone underpower it.
   - NON_CONVERGENCE: n is at least 3 and e is below 3. The non-converged draws alone underpower it.
   - BOTH: e and n are each at least 3.
   - JOINT: e and n are each below 3. Neither alone underpowers the figure and together they do.
   For each non-converged draw the scorer also reads the figure's amount from that draw's readout, ignoring convergence,
   and prints how many of those draws would pass on amount. That is evidence and is not used in the label. The report prints
   n, e and the label per figure. The label changes the wording of the close and never the stop, which is the RDR's: fewer
   than two figures keep their value samples. The close is "inconclusive: envelope too narrow" when the envelope alone
   underpowers every underpowered figure. Otherwise the close names the causes per figure ("envelope too narrow" only for
   the ENVELOPE figures; for JOINT it says neither alone underpowers the figure). A PROCEED never says "envelope too
   narrow" without the cause: with n below 3 (the only way to proceed, since n of 3 or more leaves every figure at 5 or
   fewer) a figure's failures are ENVELOPE or JOINT. Tests: `theCauseLabelIs...` (four), `aMixOfCausesNames...`,
   `aProceedNamesTheCause...`, `theCauseLabelOfARunComesFrom...`.

7. A printed run at the default pad that did not converge stays in the printed model's four-reading envelope, the baselines and the shape
   criteria, and its readout is used as it stands. The RDR is silent on it. Its second starts are refused. Until it
   converges, or Sam rules otherwise, the report marks the null control, the power result and the stop decision
   PROVISIONAL. A NaN in a readout at a compared sample stops the scorer (no envelope is built from it); a NaN at a
   clipped-end sample, which is never compared, is read as 0. Tests:
   `aPrintedRunThatDidNotConvergeStaysInTheEnvelopeAndMakesTheNullControlThePowerAndTheStopProvisional`,
   `aNaNAtAComparedSampleOfAPrintedRunIsRefusedAndAtASampleNeverComparedIsNot`. A pad 8 run (`printed-pad8`) that did not
   converge is reported apart: only the pad 8 diagnostic reads it, its second starts are refused, and it makes nothing
   PROVISIONAL. Test: `aPad8RunThatDidNotConvergeIsReportedApartAndMakesNothingProvisional`.

8. Bistability reads the compared samples only. The compared samples of a stimulus are the readout cells at which the
   digitized figure it is read for has a sample that is not clipped-end (a cell between samples, such as Fig 4c cell 18 or
   Fig 1b without flankers cell 4, is not compared). An attention-off stimulus uses its attention-on stimulus' cells. The
   difference is strictly above 0.01 ("ART-7l1h.1: harness rules", item 5). Tests: `bistabilityCountsTheComparedSamplesOnly`,
   `theComparedCellsOfAStimulusAreItsFiguresDigitizedSamples`.

9. The check "held in fewer than half the draws" ("Rules this ledger fixes", item 1) counts a non-converged draw as not holding, for every criterion
   (item 5 of this section, the scope rule). It stays report-only and goes to Sam; the trigger of that item 1 (a criterion the printed model
   fails in more draws than it passes) is unchanged, and the report prints how many draws did not converge beside each
   flagged criterion so the two causes are told apart. Test:
   `aCriterionHeldInFewerThanHalfTheDrawsIsFlaggedForSamAndNothingIsChanged`.

10. The records of the positive and power groups omit the per-cell layer 6 x and layer 4 y by default, and say so in a
    header line; `-Dlaminart.step0.cells=true` keeps them. The printed group always keeps them, because A1a reads them.
    Test: `aControlsRecordOmitsTheCellsByDefaultAndThePrintedRecordNeverDoes`.

11. Final scoring (`Rdr096Step0Score`, the default) requires all three groups on disk and a decision, and fails otherwise.
    `-Dlaminart.step0.partial=true` scores the printed group alone before the other groups exist; such a report is
    provisional and is not a result.

## Tries

Each row is added when a run's result is recorded: the case, the readings and starts run, the output directory, the
result per figure, and the number of fitted parameters.

| Date | Phase | Case | Runs | Result | Output |
| --- | --- | --- | --- | --- | --- |
| 2026-12-07 | Step 0 | printed (printed model, 0 fitted) | 4 readings x 11 stimuli + pad 8 x 4 Fig 1 stimuli, rest; 60 | 60 converged; cross-check exact; null control OK | step0/printed, step0/printed-pad8 |
| 2026-12-07 | Step 0 | positive control T+ 1.0 (0 fitted) | 4 readings x 11 stimuli x 2 starts; 88 | 88 converged; control OK; 43 of 44 bistable | step0/positive-tplus-1.0 |
| 2026-12-07 | Step 0 | power control, kernel draws 1 to 8 (0 fitted) | 8 draws x 11 stimuli, rest; 88 | 85 converged; 0 of 5 figures powered; STOP | step0/draw-1 to draw-8 |
| 2026-12-07 | probe | printed-model multistability (0 fitted) | CENTRE x 11 stimuli: 11 variant + 44 printed starts; 55 | 36 of 41 converged starts off the rest branch; 11 of 11 stimuli multistable | probes/bistability |

## Background z on Fig 1 low: timing and variants (2026-12-12)

Debugger trace on an FP64 copy, CENTRE, dt 0.1, Fig 1 low, along column 7 of plane 0. The probe (BgProbe) is not committed.

- V1 alone converges at t of about 1180 with no lattice-end activity. Its tails beside the bar fall from 0.126 to 0.014 over seven cells and stay below Gamma. The claim that V1's own bipole fails is refuted as stated.
- V1 alone never facilitates: the flankers value is below the alone value (0.339 against 0.353) in every V1-alone variant. Facilitation in the full circuit appears only after V2 engages, from about t = 750.
- V2's layer 2/3 activity starts at the bar ends at about t = 300 and fills the 34-row column by t = 2000 (z2 0.37 to 0.50, x2 0.26 to 0.44). Through V21 (eq 14), eq 18 and lambda[y]+ in eq 20, V2's x lifts V1's z to 0.17 to 0.38 everywhere, most at the lattice ends.
- Without the runaway, eq 20 with psi 0.5 still leaves one-sided subthreshold tails of 0.12 to 0.19 beside the bars. The paper's floors are 0.
- Variants on the same stimulus: gamma 0.1 gives bars at 0 and ends at 0.34, which is pathological. hscale 0.5 has no runaway (0.398 against 0.415 with and without flankers). Swapping T+ and T- runs V1 alone away (ends 0.535, centre 0.669).
- Raizada and Grossberg (2001) p. 26 gives V2's T+ as 0.625 times V1's. Grossberg and Williamson's pyramidal equation (eq 26) is subtractive and rectified, with Gamma 0.1. The text says one-sided cells are not activated enough to exceed Gamma (T3 c414c014, db97e586, cd2a82ef, 72ca1e3f). The Fig 1b caption ties non-zero activity to above-threshold groupings, so the plotted quantity may be F(z, Gamma) rather than [z]+. The readout decision is recorded in dyad_rdr/095-gate-readout.
