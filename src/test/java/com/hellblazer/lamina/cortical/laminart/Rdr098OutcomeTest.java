// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Q;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Support;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-098's outcome (ART-3kvd.3.5), read from the committed records: {@link Rdr098Outcome#closing} with RDR-097's five V2 settings as extra
 * Q4 candidates, and the two files it writes under {@code docs/laminart/rdr-098} (or {@code -Drdr098.outcome.dir}). It makes no run, so it is
 * in the default suite.
 *
 * <p>The label asserted below was derived by hand before it was asserted: from the RDR's Phase 2 text (Q1 to Q5) read against
 * {@code phase2/scores/p1-wminus-0.2.txt}. The measures that decide each rule are asserted from the records beside it, not only from the
 * scorer's own tiers: G1's margin is recomputed from the saved Fig 1b readouts, and the two 10000-unit verdicts are read from their files.
 */
class Rdr098OutcomeTest {

    static final Path OUT = Path.of(System.getProperty("rdr098.outcome.dir", Rdr098Outcome.ROOT.toString()));
    static final String X02 = "p1-wminus-0.2";

    static Rdr098Scorer.GuardBaseline baseline;
    static List<Rdr098Scorer.Setting> extra;
    static Rdr098Scorer.Closing closing;
    static List<Rdr098Outcome.Case> cases;

    @BeforeAll
    static void read() {
        baseline = Rdr098Scorer.printedBaseline();
        extra = Rdr098Outcome.extra(Rdr098Outcome.RECHECK);
        closing = Rdr098Outcome.closing();
        cases = Rdr098Outcome.cases(extra);
        Rdr098Outcome.writeScores(OUT.resolve("phase2").resolve("scores"), baseline);
        Rdr098Outcome.writeOutcome(OUT.resolve("outcome.txt"), closing, cases, baseline);
    }

    private static Rdr098Outcome.Case of(String label) {
        return cases.stream().filter(c -> c.label().equals(label)).findFirst().orElseThrow(() -> new AssertionError("no case " + label));
    }

    private static double value(Rdr098Scorer.Score s, Measure m, String stim, Start start) {
        for (var p : s.confirmed().measures().get(m).parts()) if (p.criterion().stims().contains(stim)) return p.starts().get(start).value();
        throw new AssertionError(m + " on " + stim);
    }

    // ---------------------------------------------------------------- the five V2 settings

    @Test
    void theFiveV2SettingsComeWithTheirSupportClassAndStepTwosVerdicts() {
        assertEquals(List.of("p2-tplus-0.8", "p2-tplus-0.9", "p2-tplus-1.0", "p2-hv2-0.7", "p2-hv2-0.8"), extra.stream().map(Rdr098Scorer.Setting::label).toList());
        // V2 T+ 1.0 is a printed reading; the other four are outside the papers
        for (var e : extra) assertEquals(e.label().equals("p2-tplus-1.0") ? Support.PRINTED : Support.OUTSIDE, e.support(), e.label());
        for (var f : Rdr098Outcome.V2_FACTORS) assertEquals(Rdr098Outcome.factors(f.label()).support(), f.support());
        var recheck = Rdr098Outcome.recheck();
        for (var e : extra) {
            for (String fig : List.of("FIG4", "FIG5")) assertEquals(Verdict.STABLE, recheck.get(e.label() + "-" + fig), e.label() + " " + fig);
            // Phase 0 step 5: S1 and S2 met at the rest tier, not at the robust tier
            assertEquals(Tri.YES, e.score().stable().tier(Measure.S1, Tier.REST), e.label());
            assertEquals(Tri.YES, e.score().stable().tier(Measure.S2, Tier.REST), e.label());
            assertEquals(Tri.NO, e.score().stable().tier(Measure.S1, Tier.ROBUST), e.label());
            // each misses R1 and R2 at the rest tier, so none can reach Q3
            assertEquals(Tri.NO, e.score().stable().tier(Measure.R1, Tier.REST), e.label());
            assertEquals(Tri.NO, e.score().stable().tier(Measure.R2, Tier.REST), e.label());
        }
    }

    // ---------------------------------------------------------------- the outcome, derived by hand

    @Test
    void oneSettingIsAdmittedAndItIsTheTextsWMinus() {
        assertEquals(List.of(X02), Rdr098Phase2.admittedFromDisk(Rdr098Phase2.PHASE1_ROOT).stream().map(Rdr098Phase1.P1Setting::label).toList());
        assertEquals(Support.TEXT, of(X02).support());
        assertEquals(Rdr098Phase2.counts(1), Rdr098Phase2.onDisk(Rdr098Phase1.byLabel(X02), Rdr098Phase2.ROOT, Rdr098Phase2.LONG_TIME));
    }

    /**
     * Hand derivation, from phase2/scores/p1-wminus-0.2.txt and the RDR's Phase 2 text:
     * Q1 needs the seven measures at the robust tier: S1 is 0.3738, 0.3728 and 0.3738 at Fig 4's probe starts (bar 0.2), so no.
     * Q1r needs the seven at the rest tier: G4(a) -0.0015 (bar 0.057), G5(a) 0.0646 (0.072) and G5(b) 0.0147 (0.077) miss, and the
     * blank run at 0.02 meets the modulation check (largest z 0.1283 and 0.0938), so they are read and they miss: no.
     * Q2 needs support class outside and the seven: the one setting that meets S1, S2, R1 and R2 is the text's W-, and no other setting meets R1 and R2: no.
     * Q3 needs S1, S2, R1, R2 at the rest tier and the guard. S1 0.000 and 0.032, S2 0.000 and 0.094, R1 0.0025 and 0.0077, R2 0.0001 and
     * 0.0157 are met on stable end states (3000 and 10000 units). The guard is G1, G2 and G3 as the printed model meets them from rest: G1 is
     * +0.0757 there and -0.0318 for this setting, so the rest-tier guard is broken: no.
     * Q4 needs a setting with S1 and S2 at the rest tier on both figures with stable end states and no Q1 to Q3: all ten settings read have it, and the
     * RDR's Q4 text names an admitted setting that breaks the guard. Q4.
     */
    @Test
    void theOutcomeIsQ4AndItIsDecided() {
        assertEquals(Q.Q4, closing.outcome());
        assertTrue(closing.decided());
        assertTrue(closing.q4Counts10000Loss());
        assertEquals(List.of(X02, "p1-wminus-0.15", "p1-a-v1tplus-1.25", "p1-b-hv1-0.7", "p1-d-hv1-0.7-symw", "p2-tplus-0.8", "p2-tplus-0.9", "p2-tplus-1.0", "p2-hv2-0.7", "p2-hv2-0.8").stream().sorted().toList(),
                     closing.q4().stream().map(Rdr098Scorer.Q4Case::setting).sorted().toList(), "every setting read has S1 and S2 at rest and none reaches Q1 to Q3");
        for (var lv : closing.levels().values()) assertEquals(Q.Q4, lv.q());
    }

    @Test
    void theRuleThatMakesQ1ToQ3FailForTheAdmittedSettingIsTheOneTheHandDerivationNames() {
        var s = of(X02).score();
        var c = s.confirmed();
        // the four spread and asymmetry measures are met at the rest tier, with every read end state stable
        for (Measure m : List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2)) assertEquals(Tri.YES, c.tier(m, Tier.REST), m.toString());
        assertEquals(Verdict.STABLE, s.fig4Long());
        assertEquals(Verdict.STABLE, s.fig5Long());
        // Q1: the robust tier is not met
        assertEquals(Tri.NO, c.tier(Measure.S1, Tier.ROBUST));
        for (double v : new double[] {value(s, Measure.S1, "FIG4", Start.START1), value(s, Measure.S1, "FIG4", Start.START2), value(s, Measure.S1, "FIG4", Start.START3)}) assertTrue(v > .37 && v < .38, "" + v);
        // Q1r, Q2: the modulation check is met, so G4(a), G5(a), G5(b) are read, and their values miss their bars
        assertEquals(Tri.YES, c.modulation());
        assertEquals(-0.0015, value(s, Measure.G4A, "FIG4", Start.REST), 5e-5);
        assertEquals(0.0646, value(s, Measure.G5A, "FIG5", Start.REST), 5e-5);
        assertEquals(0.0147, value(s, Measure.G5B, "FIG5", Start.REST), 5e-5);
        assertTrue(value(s, Measure.G4A, "FIG4", Start.REST) < Rdr097Measures.G4A_BAR);
        assertTrue(value(s, Measure.G5A, "FIG5", Start.REST) < Rdr097Measures.G5A_BAR);
        assertTrue(value(s, Measure.G5B, "FIG5", Start.REST) < Rdr097Measures.G5B_BAR);
        // Q3: the guard at the rest tier is broken on G1 alone
        assertEquals(Tri.NO, Rdr098Scorer.guard(s, baseline, Tier.REST));
        assertEquals(Tri.NO, c.tier(Measure.G1, Tier.REST));
        assertEquals(Tri.YES, c.tier(Measure.G2, Tier.REST));
        assertEquals(Tri.YES, c.tier(Measure.G3, Tier.REST));
        assertEquals(Tri.YES, baseline.tier(Measure.G1, Tier.REST));
        var reaches = Rdr098Scorer.reaches(s, Support.TEXT, baseline, true);
        assertEquals(Tri.NO, reaches.get(Q.Q1));
        assertEquals(Tri.NO, reaches.get(Q.Q1R));
        assertEquals(Tri.NO, reaches.get(Q.Q2));
        assertEquals(Tri.NO, reaches.get(Q.Q3));
        assertEquals(Tri.YES, reaches.get(Q.Q4));
        // every setting but this one misses R1 at the rest tier, so none reaches Q3 on its own account
        for (var o : cases) if (!o.label().equals(X02)) assertEquals(Tri.NO, o.score().confirmed().tier(Measure.R1, Tier.REST), o.label());
    }

    @Test
    void g1IsRecomputedFromTheSavedFig1bReadoutsNotFromTheScorer() {
        var rec = Rdr097Scorer.Records.disk(Rdr098Phase2.ROOT, X02);
        var w = rec.get("FIG1_LOW_FLANKERS", Start.REST, 0).cells().v1();
        var a = rec.get("FIG1_LOW_ALONE", Start.REST, 0).cells().v1();
        double margin = Math.min(w[16] - a[16], w[17] - a[17]);
        assertEquals(-0.0318, margin, 5e-5, "the setting: flankers lower the target at cells 17 and 18");
        assertTrue(margin <= 0);
        var pr = Rdr097Baseline.combined(Rdr097Baseline.imported(), Rdr097Runner.ROOT, Rdr097Phase0.STEP0);
        var pw = pr.get("FIG1_LOW_FLANKERS", Start.REST, 0).cells().v1();
        var pa = pr.get("FIG1_LOW_ALONE", Start.REST, 0).cells().v1();
        assertEquals(0.0757, Math.min(pw[16] - pa[16], pw[17] - pa[17]), 5e-5, "the printed model, from rest");
        assertEquals(margin, value(of(X02).score(), Measure.G1, "FIG1_LOW_FLANKERS", Start.REST), 1e-12);
    }

    // ---------------------------------------------------------------- the 10000-unit reading

    @Test
    void theTenThousandUnitReadingWasNotNeeded() {
        var settings = cases.stream().map(c -> new Rdr098Scorer.Setting(c.label(), c.support(), c.score())).toList();
        var with = Rdr098Scorer.close(settings, baseline, true);
        var without = Rdr098Scorer.close(settings, baseline, false);
        assertEquals(with.outcome(), without.outcome());
        assertEquals(with.levels(), without.levels());
        var s = of(X02).score();
        for (Measure m : Measure.values()) {
            for (Tier t : Tier.values()) assertEquals(s.stable().tier(m, t), s.confirmed().tier(m, t), "no measure is lost at 10000 units: " + m + " " + t);
        }
        for (String fig : List.of("FIG4", "FIG5")) {
            var f = Rdr098Phase1.readCheck(Rdr098Phase2.checkFile(Rdr098Phase2.ROOT, X02, new Rdr098Phase1.Job(Rdr096Step0.stim(fig), Start.REST), Rdr098Phase2.LONG_TIME));
            assertEquals(Rdr098Phase1.Reading.STABLE, f.reading(), fig);
            assertEquals(Rdr098Phase2.LONG_TIME, f.time(), fig);
        }
    }

    // ---------------------------------------------------------------- the files

    @Test
    void theScoreFileIsWrittenWithEveryRunTheTwoLongChecksTheGuardAndTheModulationCheck() throws IOException {
        var text = Files.readString(OUT.resolve("phase2").resolve("scores").resolve(X02 + ".txt"));
        assertTrue(text.contains("support class: TEXT"));
        assertTrue(text.contains("44 runs converged, 1 did not; 44 3000-unit checks read STABLE"), "45 runs: 44 calibration and the blank; FIG5 start 3 did not converge");
        assertTrue(text.contains("FIG4/rest: STABLE") && text.contains("FIG5/rest: STABLE"));
        assertTrue(text.contains("about 1583 time units"), "the reach of the 10000-unit check, stated with the verdicts");
        assertTrue(text.contains("Layer confirmed"));
        assertTrue(text.contains("G1    NO") && text.contains("G2    YES") && text.contains("G3    YES"));
        assertTrue(text.contains("guard at the rest tier: NO"));
        assertTrue(text.contains("Modulation check at 0.02") && text.contains("with the verdict YES"));
        assertTrue(text.contains("Fig 1b") && text.contains("Fig 1c"));
        assertTrue(text.contains("N: V1 layer 2/3 z"));
        assertTrue(text.contains("its own outcome: Q4"));
        assertEquals(1, Rdr098Outcome.writeScores(OUT.resolve("phase2").resolve("scores"), baseline).size(), "one admitted setting, one score file");
    }

    @Test
    void theOutcomeFileNamesTheLabelTheRuleAndEverySettingWithItsReasons() throws IOException {
        var text = Files.readString(OUT.resolve("outcome.txt"));
        assertTrue(text.contains("Outcome: Q4, spread closed; decided true."));
        assertTrue(text.contains("The reading was not needed"));
        assertTrue(text.contains("answered 2026-12-09, option 1, recorded on bead ART-uqjn"));
        for (var c : cases) {
            assertTrue(text.contains("Setting " + c.label()), c.label());
            assertTrue(text.contains(c.label()), c.label());
        }
        assertTrue(text.contains("guard broken at the rest tier"));
        assertTrue(text.contains("support class: PRINTED") && text.contains("support class: TEXT"));
        for (String step : List.of("step 2 (", "step 3 (", "step 4 (", "step 5 (")) assertTrue(text.contains(step), step);
        assertTrue(text.contains("Stage R") && text.contains("Layer-6-only diagnostic"));
        assertTrue(text.contains("Fig 1c"));
        assertTrue(text.contains("modulation check at 0.02: blank run CONVERGED"));
        assertFalse(text.contains("no check on disk"));
        assertNotNull(closing);
    }
}
