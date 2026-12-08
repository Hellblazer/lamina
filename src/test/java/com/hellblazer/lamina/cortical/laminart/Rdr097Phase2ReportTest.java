// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase2.P2Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Phase 2 report on hand-built records: the run table, every measure at both tiers with its per-start values, a start that
 * did not converge counting as not meeting, a record not on disk, the attention gain, the guard left to Phase 3, the step
 * observations (who meets S1, S2, R1 and R2; who meets S2) and the score files. A "good" set meets every measure at every start;
 * each test breaks one thing and the report is read against the unbroken one.
 */
class Rdr097Phase2ReportTest {

    static final double PEAK = .02;

    static final P2Setting S = Rdr097Phase2.settings(3).get(0);

    static double[] flat(double v) { return Rdr097MeasuresTest.flat(v); }

    static Cells off4() { return new Cells(Rdr097MeasuresTest.fig4(.04, .02), flat(0), flat(0), flat(0), flat(0), flat(0)); }

    static Cells off5() { return new Cells(flat(0), flat(0), flat(0), flat(0), flat(0), flat(0)); }

    static Cells cellsOf(String stim) {
        return switch (stim) {
            case "FIG4" -> Rdr097ScorerTest.good4();
            case "FIG5" -> Rdr097ScorerTest.good5();
            case "FIG4_ATT_OFF" -> off4();
            default -> off5();
        };
    }

    /** One run of {@code label} that converged at t = 1000 + 10 * index with no restart; probe starts carry a seed and sources. */
    static Rdr097Record rec(String label, Rdr097Phase2.Run run, Cells cells) {
        return new Rdr097Record(label, run.stim().name(), run.start(), run.peak(), Outcome.CONVERGED, 1000 + 10 * run.start().index(), .1, 1000, false, 0,
                                new double[4], 1e-9, cells, .1, .1, run.start().probe() ? 7 : 0, run.start().probe() ? "printed:X@1.0000" : null, "test-circuit");
    }

    static List<Rdr097Record> sixteen(String label, UnaryOperator<Rdr097Record> edit) {
        var out = new java.util.ArrayList<Rdr097Record>();
        for (var run : Rdr097Phase2.runs()) {
            var r = edit.apply(rec(label, run, cellsOf(run.stim().name())));
            if (r != null) out.add(r);
        }
        return out;
    }

    static Records memory(List<Rdr097Record> records) {
        var map = new HashMap<String, Rdr097Record>();
        for (var r : records) map.put(r.stim() + "/" + r.start() + "/" + r.peak(), r);
        return (stim, start, peak) -> map.get(stim + "/" + start + "/" + peak);
    }

    static String report(UnaryOperator<Rdr097Record> edit) { return Rdr097Phase2Report.setting(memory(sixteen(S.label(), edit)), S); }

    static Rdr097Record with(Rdr097Record r, Outcome o, double t, int halvings, Cells c) {
        return new Rdr097Record(r.setting(), r.stim(), r.start(), r.peak(), o, t, r.dt(), r.endT(), r.rerun(), halvings, r.lambdaDt(), r.maxDxDt(), c,
                                r.zMaxV1(), r.zMaxV2(), r.seed(), r.sources(), r.circuit());
    }

    static boolean is(Rdr097Record r, String stim, Start start) { return r.stim().equals(stim) && r.start() == start; }

    /** The report's line of one criterion, e.g. {@code S1@FIG4}. */
    static String criterionLine(String report, String id) {
        for (String l : report.split("\n")) if (l.startsWith("  " + id + ": ")) return l;
        throw new AssertionError("no line for " + id + " in:\n" + report);
    }

    /** The report's header line of a measure: its name, rest verdict and robust verdict. */
    static String measureLine(String report, String measure) {
        for (String l : report.split("\n")) if (l.matches(Pattern.quote(measure) + " +(YES|NO|UNKNOWN) +(YES|NO|UNKNOWN) *")) return l.trim().replaceAll(" +", " ");
        throw new AssertionError("no measure line for " + measure + " in:\n" + report);
    }

    // ---------------------------------------------------------------- the good set

    @Test
    void aSettingThatMeetsEverythingMeetsEverySevenMeasureAtBothTiers() {
        var s = report(r -> r);
        for (String m : List.of("S1", "S2", "R1", "R2", "G4A", "G5A", "G5B")) assertEquals(m + " YES YES", measureLine(s, m), m);
        assertTrue(s.contains("16 of 16 runs on disk"), s);
        assertTrue(s.contains("setting p2-reflect: params=" + LaminartEquations.Params.PRINTED), s);
        assertTrue(s.startsWith("RDR-097 Phase 2 step 3: reflecting boundary"), s);
        // per-start values: S1 on Fig 4 reads 0 from every start, and the start that does not count (none for Fig 4: 1 to 3 count) has no *
        assertEquals("  S1@FIG4: rest 0.000000 YES; start1 0.000000 YES; start2 0.000000 YES; start3 0.000000 YES; rest tier YES, robust tier YES",
                     criterionLine(s, "S1@FIG4"));
        // Fig 5 counts start 1 only: starts 2 and 3 are marked
        assertEquals("  S1@FIG5: rest 0.000000 YES; start1 0.000000 YES; start2* 0.000000 YES; start3* 0.000000 YES; rest tier YES, robust tier YES",
                     criterionLine(s, "S1@FIG5"));
        double g4a = Rdr097Measures.g4a(Rdr097ScorerTest.good4().v1());
        assertTrue(criterionLine(s, "G4A@FIG4").contains(String.format(Locale.ROOT, "rest %.6f YES", g4a)), criterionLine(s, "G4A@FIG4"));
    }

    @Test
    void theRunTableHasEveryRunsStimulusStartOutcomeTAndRestartCount() {
        var s = report(r -> is(r, "FIG5", Start.START2) ? with(r, Outcome.CONVERGED, 1234.5, 3, r.cells()) : r);
        var line = s.lines().filter(l -> l.contains("FIG5") && l.contains("start2") && !l.contains("@")).findFirst().orElseThrow();
        assertEquals("FIG5 start2 CONVERGED 1234.5 3", line.trim().replaceAll(" +", " "), line);
        assertEquals(16, s.lines().filter(l -> l.matches("  (FIG4|FIG5|FIG4_ATT_OFF|FIG5_ATT_OFF) +(rest|start[123]) +[A-Z_]+ +[0-9.]+ +[0-9]+")).count(), s);
        // the attention-off stimuli are in the table
        assertTrue(s.lines().anyMatch(l -> l.trim().replaceAll(" +", " ").startsWith("FIG4_ATT_OFF start3 CONVERGED")), s);
        assertTrue(s.lines().anyMatch(l -> l.trim().replaceAll(" +", " ").startsWith("FIG5_ATT_OFF rest CONVERGED")), s);
    }

    // ---------------------------------------------------------------- a start that does not converge

    @Test
    void aStartThatDidNotConvergeCountsAsNotMeetingAndTheTiersFollow() {
        // Fig 4 start 2 only: robust tier still has rest + starts 1 and 3
        var one = report(r -> is(r, "FIG4", Start.START2) ? with(r, Outcome.NOT_CONVERGED, 40000, 0, r.cells()) : r);
        assertTrue(criterionLine(one, "S1@FIG4").contains("start2 - NO (did not converge)"), criterionLine(one, "S1@FIG4"));
        assertEquals("S1 YES YES", measureLine(one, "S1"));
        assertTrue(one.contains("NOT_CONVERGED"), one);
        // Fig 4 starts 1 and 2: only start 3 of the counting starts is left, two are needed: robust NO, rest YES
        var two = report(r -> is(r, "FIG4", Start.START1) || is(r, "FIG4", Start.START2) ? with(r, Outcome.NOT_CONVERGED, 40000, 0, r.cells()) : r);
        assertEquals("S1 YES NO", measureLine(two, "S1"));
        assertEquals("G4A YES NO", measureLine(two, "G4A"));
        assertEquals("S1 YES NO", measureLine(report(r -> is(r, "FIG4", Start.START1) || is(r, "FIG4", Start.START3) ? with(r, Outcome.DIVERGED, 5, 0, r.cells()) : r), "S1"),
                     "a diverged start is not a meeting one either");
        // Fig 5 start 1 is the only counting start of a Fig 5 measure: the robust tier fails on it alone, the rest tier does not
        var f5 = report(r -> is(r, "FIG5", Start.START1) ? with(r, Outcome.NOT_CONVERGED, 40000, 0, r.cells()) : r);
        assertEquals("S1 YES NO", measureLine(f5, "S1"));
        assertEquals("G5A YES NO", measureLine(f5, "G5A"));
        assertEquals("G5B YES NO", measureLine(f5, "G5B"));
        assertEquals("G4A YES YES", measureLine(f5, "G4A"), "Fig 4 is untouched");
        // a rest run that did not converge fails the rest tier, and with it the robust tier
        var rest = report(r -> is(r, "FIG4", Start.REST) ? with(r, Outcome.NOT_CONVERGED, 40000, 0, r.cells()) : r);
        assertEquals("S1 NO NO", measureLine(rest, "S1"));
        assertEquals("G4A NO NO", measureLine(rest, "G4A"));
        // the unbroken set is not any of these
        assertEquals("S1 YES YES", measureLine(report(r -> r), "S1"));
    }

    @Test
    void aMeasureThatFailsOnOneFigureFailsTheMeasure() {
        // Fig 5's V1 readout spreads past the end: S1 on Fig 5 is NO, S1 on Fig 4 stays YES, the measure is NO at both tiers
        double[] spread = flat(.1);
        var s = report(r -> is(r, "FIG5", Start.REST) || is(r, "FIG5", Start.START1) || is(r, "FIG5", Start.START2) || is(r, "FIG5", Start.START3)
                            ? with(r, Outcome.CONVERGED, r.t(), 0, new Cells(spread, r.cells().v2(), r.cells().v1Row5(), r.cells().v1Row6(), r.cells().v2Row5(), r.cells().v2Row6()))
                            : r);
        assertEquals("S1 NO NO", measureLine(s, "S1"));
        assertTrue(criterionLine(s, "S1@FIG4").endsWith("rest tier YES, robust tier YES"), criterionLine(s, "S1@FIG4"));
        assertTrue(criterionLine(s, "S1@FIG5").endsWith("rest tier NO, robust tier NO"), criterionLine(s, "S1@FIG5"));
        assertEquals("S2 YES YES", measureLine(s, "S2"));
    }

    @Test
    void aRecordThatIsNotOnDiskLeavesTheVerdictUnknownAndSaysNotRunYet() {
        var s = report(r -> is(r, "FIG4", Start.START3) ? null : r);
        assertTrue(s.contains("15 of 16 runs on disk"), s);
        assertTrue(s.lines().anyMatch(l -> l.trim().replaceAll(" +", " ").equals("FIG4 start3 not run yet")), s);
        assertTrue(criterionLine(s, "S1@FIG4").contains("start3 - UNKNOWN"), criterionLine(s, "S1@FIG4"));
        // rest and starts 1 and 2 already give the robust tier its two counting starts
        assertEquals("S1 YES YES", measureLine(s, "S1"));
        // with starts 2 and 3 missing the robust tier waits
        var two = report(r -> is(r, "FIG4", Start.START3) || is(r, "FIG4", Start.START2) ? null : r);
        assertEquals("S1 YES UNKNOWN", measureLine(two, "S1"));
        assertEquals("G4A YES UNKNOWN", measureLine(two, "G4A"));
        // nothing on disk: every verdict unknown, no number
        var none = Rdr097Phase2Report.setting(memory(List.of()), S);
        assertTrue(none.contains("0 of 16 runs on disk"), none);
        assertEquals("S1 UNKNOWN UNKNOWN", measureLine(none, "S1"));
        assertFalse(none.contains("YES"), none);
    }

    // ---------------------------------------------------------------- the attention gain, the guard

    @Test
    void theAttentionGainIsG4aOnMinusOffFromRestAndHasNoVerdict() {
        double want = Rdr097Measures.attentionGain(Rdr097ScorerTest.good4().v1(), off4().v1());
        var s = report(r -> r);
        assertTrue(s.contains("A (G4(a) attention on minus attention off, both from rest; diagnosis only) " + String.format(Locale.ROOT, "%.6f", want)), s);
        assertTrue(want > 0.05 && want < 0.07, "the synthetic gain is .1 - .02 minus .04 - .02 = 0.06: " + want);
        // a missing attention-off rest run leaves A without a value
        var noOff = report(r -> is(r, "FIG4_ATT_OFF", Start.REST) ? null : r);
        assertTrue(noOff.contains("diagnosis only) -\n"), noOff);
        // A does not come from another start of the attention-off stimulus
        var offStart1 = report(r -> is(r, "FIG4_ATT_OFF", Start.START1) ? with(r, r.outcome(), r.t(), 0, Rdr097ScorerTest.good4()) : r);
        assertEquals(s.lines().filter(l -> l.startsWith("A (")).toList(), offStart1.lines().filter(l -> l.startsWith("A (")).toList());
    }

    @Test
    void theGuardIsNotScoredInPhase2() {
        var s = report(r -> r);
        assertTrue(s.contains("guard (G1 to G3): Phase 3"), s);
        for (String g : List.of("G1", "G2", "G3")) {
            assertFalse(s.lines().anyMatch(l -> l.startsWith(g)), g + " has no row");
            assertFalse(s.lines().anyMatch(l -> l.startsWith("  " + g)), g + " has no criterion row");
        }
        assertFalse(s.contains("FIG1") || s.contains("FIG3"), "no Fig 1 or Fig 3 stimulus is named");
        assertFalse(s.contains("modulation"), "the modulation check is step 6's, not scored here");
    }

    // ---------------------------------------------------------------- the step observations

    /** The scores of three settings of a step: A meets S1, S2, R1, R2; B meets S2 but not S1; C has nothing on disk. */
    @Test
    void theObservationsListWhoMeetsS1S2R1R2AndWhoMeetsS2AtTheRestTier() {
        var settings = Rdr097Phase2.settings(1);
        assertEquals(4, settings.size());
        Map<String, Records> by = new HashMap<>();
        by.put(settings.get(0).label(), memory(sixteen(settings.get(0).label(), r -> r)));                                 // meets all four
        by.put(settings.get(1).label(), memory(sixteen(settings.get(1).label(), r -> r.stim().startsWith("FIG4") || r.stim().startsWith("FIG5")
                                                                               ? with(r, r.outcome(), r.t(), 0, Rdr097ScorerTest.spread4()) : r)));
        by.put(settings.get(2).label(), memory(List.of()));                                                                // nothing on disk
        by.put(settings.get(3).label(), memory(sixteen(settings.get(3).label(), r -> is(r, "FIG4", Start.REST) ? with(r, Outcome.NOT_CONVERGED, 40000, 0, r.cells()) : r)));
        var text = Rdr097Phase2Report.observations(1, settings, s -> Rdr097Scorer.score(by.get(s.label()), s.label(), PEAK));
        String l0 = settings.get(0).label(), l1 = settings.get(1).label(), l2 = settings.get(2).label(), l3 = settings.get(3).label();
        // setting 0 meets all four and S2; setting 1 has spread4 on every figure, so S1 fails but S2 (V2's readout, untouched) is met;
        // setting 2 is undecided; setting 3's Fig 4 rest run did not converge, so it meets nothing on Fig 4
        assertTrue(text.contains("meet S1, S2, R1 and R2 (input of step 6): " + l0 + "\n"), text);
        assertTrue(text.contains("meet S2 (input of step 8): " + l0 + ", " + l1 + "\n"), text);
        assertEquals(2, text.lines().filter(x -> x.contains("not yet decided (records missing): " + l2)).count(), "undecided for both questions:\n" + text);
        assertFalse(text.lines().filter(x -> x.contains("meet ")).anyMatch(x -> x.contains(l3)), "a start that did not converge does not meet:\n" + text);
        assertTrue(text.startsWith("Step 1, rest tier, attention on at peak 0.02 (observations; they decide nothing):"), text);
    }

    @Test
    void theObservationsNeedEachOfS1S2R1AndR2AndTheS2ListNeedsOnlyS2() {
        var settings = Rdr097Phase2.settings(1);
        var g = Rdr097ScorerTest.good4();
        double[] spread = Rdr097ScorerTest.spread4().v1();
        // each of the four settings breaks one of S1, S2, R1, R2 on Fig 4 (Fig 5 stays good): none meets all four, three of the four meet S2
        var broken = List.of(new Cells(spread, g.v2(), g.v1Row5(), g.v1Row6(), g.v2Row5(), g.v2Row6()),                  // S1
                             new Cells(g.v1(), spread, g.v1Row5(), g.v1Row6(), g.v2Row5(), g.v2Row6()),                  // S2
                             new Cells(g.v1(), g.v2(), flat(.3), g.v1Row6(), g.v2Row5(), g.v2Row6()),                    // R1
                             new Cells(g.v1(), g.v2(), g.v1Row5(), g.v1Row6(), flat(.3), g.v2Row6()));                   // R2
        Map<String, Records> by = new HashMap<>();
        for (int i = 0; i < 4; i++) {
            var cells = broken.get(i);
            by.put(settings.get(i).label(), memory(sixteen(settings.get(i).label(), r -> r.stim().equals("FIG4") ? with(r, r.outcome(), r.t(), 0, cells) : r)));
        }
        var text = Rdr097Phase2Report.observations(1, settings, s -> Rdr097Scorer.score(by.get(s.label()), s.label(), PEAK));
        assertTrue(text.contains("(input of step 6): none\n"), text);
        assertTrue(text.contains("(input of step 8): " + settings.get(0).label() + ", " + settings.get(2).label() + ", " + settings.get(3).label() + "\n"), text);
        // and a setting with none of the four broken is the one that meets all four
        by.put(settings.get(3).label(), memory(sixteen(settings.get(3).label(), r -> r)));
        var fixed = Rdr097Phase2Report.observations(1, settings, s -> Rdr097Scorer.score(by.get(s.label()), s.label(), PEAK));
        assertTrue(fixed.contains("(input of step 6): " + settings.get(3).label() + "\n"), fixed);
    }

    @Test
    void step7HasNoInputOfStep8BecauseStep8TakesItsV2SettingFromSteps1To5Only(@TempDir Path root) {
        write(root, "p2-v1tplus-1.25", r -> r);
        var text = Rdr097Phase2Report.step7(root);
        assertFalse(text.contains("input of step 8"), text);
        assertTrue(text.contains("(input of step 6): p2-v1tplus-1.25\n"), text);
        for (int step : List.of(1, 2, 3, 4, 5)) assertTrue(Rdr097Phase2Report.step(root, step).contains("(input of step 8)"), "step " + step);
        // the score file of a step 7 setting has none either
        var all = Rdr097Phase2Report.all(root);
        assertFalse(all.get("p2-v1tplus-1.25").contains("input of step 8"));
    }

    @Test
    void whenNoSettingMeetsAnythingTheObservationsSayNone() {
        var settings = Rdr097Phase2.settings(2);
        var broken = memory(sixteen("x", r -> r.stim().equals("FIG4") ? with(r, Outcome.NOT_CONVERGED, 40000, 0, r.cells()) : r));
        var text = Rdr097Phase2Report.observations(2, settings, s -> Rdr097Scorer.score(broken, s.label(), PEAK));
        assertTrue(text.contains("(input of step 6): none\n"), text);
        assertTrue(text.contains("(input of step 8): none\n"), text);
        assertFalse(text.contains("not yet decided"), text);
    }

    // ---------------------------------------------------------------- the files

    private static void write(Path root, String label, UnaryOperator<Rdr097Record> edit) {
        for (var r : sixteen(label, edit)) r.write(root);
    }

    @Test
    void scoreFilesAreWrittenForSettingsWithRecordsAndNotForTheOthers(@TempDir Path root, @TempDir Path scores) throws java.io.IOException {
        assertEquals(List.of(), Rdr097Phase2Report.write(root, scores), "nothing on disk, nothing written");
        write(root, "p2-reflect", r -> r);
        // a partly run setting still has a file; its missing runs read "not run yet"
        write(root, "p2-tplus-0.8", r -> r.start() == Start.REST ? r : null);
        var files = Rdr097Phase2Report.write(root, scores);
        assertEquals(List.of("p2-reflect.txt", "p2-tplus-0.8.txt"), files.stream().map(p -> p.getFileName().toString()).sorted().toList());
        var reflect = Files.readString(scores.resolve("p2-reflect.txt"));
        assertTrue(reflect.startsWith("RDR-097 Phase 2 step 3: reflecting boundary"), reflect);
        assertTrue(reflect.contains("16 of 16 runs on disk"), reflect);
        assertTrue(reflect.contains("Step 3, rest tier"), "the step's observations are in each file:\n" + reflect);
        assertTrue(reflect.contains("(input of step 6): p2-reflect"), reflect);
        var partial = Files.readString(scores.resolve("p2-tplus-0.8.txt"));
        assertTrue(partial.contains("4 of 16 runs on disk") && partial.contains("not run yet"), partial);
        assertTrue(partial.contains("not yet decided (records missing): p2-tplus-0.7"), "step 1's other settings have no records:\n" + partial);
        assertFalse(Files.exists(scores.resolve("p2-v12y-2.txt")), "a setting with no record has no file");
        // every file is named p2-<label>, one per setting at most
        for (var f : files) assertTrue(f.getFileName().toString().startsWith("p2-") && f.getFileName().toString().endsWith(".txt"));
    }

    @Test
    void theStepTextsReadTheDiskAndNameEverySettingOfTheStep(@TempDir Path root) {
        write(root, "p2-hv2-0.9", r -> r);
        var text = Rdr097Phase2Report.step2(root);
        for (var s : Rdr097Phase2.settings(2)) assertTrue(text.contains("setting " + s.label() + ":"), s.label());
        assertTrue(text.contains("0 of 16 runs on disk") && text.contains("16 of 16 runs on disk"), text);
        assertTrue(text.contains("(input of step 6): p2-hv2-0.9\n"), text);
        assertEquals(Rdr097Phase2Report.step2(root), Rdr097Phase2Report.step(root, 2));
    }

    @Test
    void theRestTierVerdictsOfTheObservationsAreTheScorersNotTheReports() {
        // meetsAllFourAtRest is the conjunction of the scorer's four rest-tier verdicts, NO beating UNKNOWN
        var good = Rdr097Scorer.score(memory(sixteen("a", r -> r)), "a", PEAK);
        assertEquals(Tri.YES, Rdr097Phase2Report.meetsAllFourAtRest(good));
        assertEquals(Tri.YES, Rdr097Phase2Report.meetsS2AtRest(good));
        var unknown = Rdr097Scorer.score(memory(List.of()), "a", PEAK);
        assertEquals(Tri.UNKNOWN, Rdr097Phase2Report.meetsAllFourAtRest(unknown));
        var no = Rdr097Scorer.score(memory(sixteen("a", r -> is(r, "FIG4", Start.REST) ? with(r, Outcome.NOT_CONVERGED, 40000, 0, r.cells()) : r)), "a", PEAK);
        assertEquals(Tri.NO, Rdr097Phase2Report.meetsAllFourAtRest(no));
        assertEquals(Tri.NO, Rdr097Phase2Report.meetsS2AtRest(no));
    }
}
