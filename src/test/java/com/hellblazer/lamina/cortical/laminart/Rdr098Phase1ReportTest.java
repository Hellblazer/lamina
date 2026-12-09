// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Job;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Reading;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1Report.Inputs;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Peak;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Tail;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.records;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.withOutcome;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Rdr098Phase1Report}: the formatting on hand-built records (fast, no circuit), and the report written for every setting
 * that has records on disk under {@code docs/laminart/rdr-098/phase1/runs} (reads files only). A "good" set meets every
 * measure from every start with every end state stable; each test breaks one thing.
 */
class Rdr098Phase1ReportTest {

    static final Rdr098Phase1.P1Setting SETTING = Rdr098Phase1.byLabel("p1-wminus-0.2");

    // ---------------------------------------------------------------- hand-built inputs

    static Job job(String stim, Start start) {
        var s = Rdr097Phase2.STIMS.stream().filter(x -> x.name().equals(stim)).findFirst().orElseThrow();
        return new Job(s, start);
    }

    /** A check record with sample numbers; the reading is the stability reading, NOT_CONVERGED has none. */
    static Check check(String stim, Start start, Reading reading) {
        var j = job(stim, start);
        if (reading == Reading.NOT_CONVERGED) return Check.none(SETTING.label(), j, reading, "the run ended NOT_CONVERGED", 3000);
        return new Check(SETTING.label(), stim, start, j.peak(), reading, "r", 3000, .1, 1e-6, 2e-7, 1e-6, 3e-7, 4e-3, 4e-3, .2, .4);
    }

    /** Every check STABLE except the overrides ("STIM/start" to reading); a run whose record was edited to not converge is read as NOT_CONVERGED. */
    static Inputs inputs(Rdr097Scorer.Records records, Map<String, Reading> overrides, Rdr098Spread.Tails tails, java.util.function.Function<String, LaminartReadout.N> n) {
        java.util.function.Function<Job, Check> checks = j -> {
            var rec = records.get(j.stim().name(), j.start(), j.peak());
            if (rec == null) return null;
            var key = j.stim().name() + "/" + j.start().id();
            var reading = overrides.getOrDefault(key, rec.converged() ? Reading.STABLE : Reading.NOT_CONVERGED);
            return check(j.stim().name(), j.start(), reading);
        };
        Rdr098Scorer.Verdicts verdicts = (stim, start, peak) -> {
            // the guard's Fig 1 and Fig 3 stimuli and the blank run have no check here: stable
            if (Rdr097Phase2.STIMS.stream().noneMatch(x -> x.name().equals(stim))) return Verdict.STABLE;
            var c = checks.apply(job(stim, start));
            return c == null ? null : c.verdict();
        };
        return new Inputs(records, tails, verdicts, checks, n);
    }

    static LaminartReadout.N sampleN() {
        return new LaminartReadout.N(new double[] {.115, .211, .256}, new double[] {-.016, -.0179, -.019});
    }

    static Inputs good() {
        var r = records(x -> x);
        return inputs(r, Map.of(), Rdr098ScorerTest.tailsOf(r), stim -> sampleN());
    }

    /** The text of one layer: from its "Layer name:" line to the next layer or the end of the measures. */
    static String layer(String text, String name) {
        int from = text.indexOf("Layer " + name);
        assertTrue(from >= 0, "no layer " + name + " in\n" + text);
        int to = text.indexOf("\nLayer ", from + 1);
        int peaks = text.indexOf("\nS1 and S2 peaks", from);
        if (to < 0 || (peaks >= 0 && peaks < to)) to = peaks;
        return text.substring(from, to);
    }

    // ---------------------------------------------------------------- formatting

    @Test
    void everyMeasureShowsItsPerStartValuesAndTiersInEveryLayer() {
        var text = Rdr098Phase1Report.setting(SETTING, good());
        assertTrue(text.startsWith("RDR-098 Phase 1 step 1: W- scale 0.2\n"), text);
        assertTrue(text.contains("setting p1-wminus-0.2: "), text);
        assertTrue(text.contains("support class: TEXT"), text);
        for (String name : List.of("rdr097", "spread", "stable")) {
            var l = layer(text, name);
            for (String m : List.of("S1", "S2", "R1", "R2")) {
                assertTrue(l.contains(m + "@FIG4: rest "), name + " " + m + "@FIG4");
                assertTrue(l.contains(m + "@FIG5: rest "), name + " " + m + "@FIG5");
            }
            for (String m : List.of("G4A@FIG4", "G5A@FIG5", "G5B@FIG5")) assertTrue(l.contains(m + ": rest "), name + " " + m);
            assertFalse(l.contains("G1"), "the guard is not scored here");
        }
        // Fig 4 counts starts 1 to 3, Fig 5 counts start 1 only; the rest carry an asterisk
        var stable = layer(text, "stable");
        assertTrue(stable.contains("S1@FIG4: rest 0.000000 YES; start1 0.000000 YES; start2 0.000000 YES; start3 0.000000 YES; rest tier YES, robust tier YES"), stable);
        assertTrue(stable.contains("S1@FIG5: rest 0.000000 YES; start1 0.000000 YES; start2* 0.000000 YES; start3* 0.000000 YES; rest tier YES, robust tier YES"), stable);
        assertTrue(stable.contains("G4A@FIG4: rest 0.080000 YES;"), stable);
        assertTrue(text.contains("Layer confirmed: not applied at Phase 1"), text);
        assertTrue(text.contains("Stage B gate (S1, S2, R1 and R2 met at the rest tier on both figures, both Stage A end states stable): YES"), text);
        assertTrue(text.contains("admitted (3000 units): YES"), text);
        assertTrue(text.contains("Q4 candidate (S1 and S2 met at the rest tier, not admitted): NO"), text);
        assertTrue(text.contains("routed to: STAGE_B"), text);
        assertTrue(text.contains("Stage A check FIG4/rest: STABLE, verdict STABLE, dt 0.1, time 3000.0; d1 1.000e-06 to 2.000e-07"), text);
        assertTrue(text.contains("Stage A check FIG5/rest: STABLE"), text);
    }

    @Test
    void theRunsTableListsSixteenRunsWithOutcomeTAndTheCheckReading() {
        var text = Rdr098Phase1Report.setting(SETTING, good());
        assertTrue(text.contains("stimulus       start   outcome                 t  restarts  stability check (3000 units)"), text);
        assertTrue(text.contains("FIG4           rest    CONVERGED           100.0         0  STABLE"), text);
        // the hand-built set has no FIG5_ATT_OFF
        assertTrue(text.contains("FIG5_ATT_OFF   rest    not run yet"), text);
        assertTrue(text.contains("12 of 16 runs on disk."), text);
    }

    @Test
    void theSpreadLayerReadsThePeakZWhereRdr097ReadsTheMean() {
        var r = records(x -> x);
        double[] tailZ = {.25};
        Rdr098Spread.Tails tails = (stim, start, peak) -> new Tail(new Peak(tailZ[0], 6, LaminartReadout.N_VERTICAL_PLANE, 48), new Peak(.1, 5, LaminartReadout.N_HORIZONTAL_PLANE, 47));
        var text = Rdr098Phase1Report.setting(SETTING, inputs(r, Map.of(), tails, s -> null));
        // RDR-097's mean over cells 47 to 51 of the readout is 0 and meets; the peak of .25 does not meet the bar of .2
        assertTrue(layer(text, "rdr097").contains("S1@FIG4: rest 0.000000 YES;"), layer(text, "rdr097"));
        assertTrue(layer(text, "spread").contains("S1@FIG4: rest 0.250000 NO; start1 0.250000 NO;"), layer(text, "spread"));
        assertTrue(layer(text, "spread").contains("S2@FIG4: rest 0.100000 YES;"), layer(text, "spread"));
        assertTrue(layer(text, "stable").contains("S1@FIG4: rest 0.250000 NO;"), layer(text, "stable"));
        assertTrue(text.contains("FIG4  rest    V1 0.250000 at row 6, vertical plane, cell 48; V2 0.100000 at row 5, horizontal plane, cell 47"), text);
        assertTrue(text.contains("admitted (3000 units): NO"), text);
        assertTrue(text.contains("Q4 candidate (S1 and S2 met at the rest tier, not admitted): NO"), text);
        assertTrue(text.contains("routed to: NONE"), text);
    }

    @Test
    void aRunThatDidNotConvergeIsNamedAndNeverReadAsAMetStart() {
        var r = records(x -> x.stim().equals("FIG5") && x.start() == Start.START3 ? withOutcome(x, Outcome.NOT_CONVERGED) : x);
        var asked = new java.util.ArrayList<String>();
        var base = Rdr098ScorerTest.tailsOf(r);
        Rdr098Spread.Tails tails = (stim, start, peak) -> {
            asked.add(stim + "/" + start.id());
            return base.get(stim, start, peak);
        };
        var text = Rdr098Phase1Report.setting(SETTING, inputs(r, Map.of(), tails, s -> sampleN()));
        assertTrue(text.contains("FIG5           start3  NOT_CONVERGED"), text);
        assertTrue(text.contains("NOT_CONVERGED  "), text);
        assertTrue(text.contains("FIG5  start3  NOT_CONVERGED: no end state at the stop rate, not met"), text);
        assertTrue(layer(text, "stable").contains("start3* - NO (did not converge);"), layer(text, "stable"));
        assertFalse(asked.contains("FIG5/start3"), "the end state of a run that did not converge is not asked for: " + asked);
        // FIG5 counts start 1 only, so start 3 does not take the robust tier from a setting that meets from rest and start 1
        assertTrue(layer(text, "stable").contains("S1@FIG5: rest 0.000000 YES; start1 0.000000 YES; start2* 0.000000 YES; start3* - NO (did not converge); rest tier YES, robust tier YES"),
                   layer(text, "stable"));
        assertTrue(text.contains("admitted (3000 units): YES"), "a start-3 run is not read by any rest-tier measure: " + text);
    }

    @Test
    void aMissingRecordIsNotRunYetAndLeavesItsVerdictsUnknown() {
        var r = records(x -> x.stim().equals("FIG4") && x.start().probe() ? null : x);
        var text = Rdr098Phase1Report.setting(SETTING, inputs(r, Map.of(), Rdr098ScorerTest.tailsOf(r), s -> sampleN()));
        assertTrue(text.contains("FIG4           start1  not run yet"), text);
        assertTrue(text.contains("start1 - UNKNOWN"), text);
        assertTrue(layer(text, "stable").contains("S1@FIG4: rest 0.000000 YES; start1 - UNKNOWN"), layer(text, "stable"));
        assertTrue(text.contains("FIG4  start1  not run yet"), "the peak section names it too: " + text);
    }

    @Test
    void anUnstableStageAEndStateWithholdsAndIsReadFromTheCheckRecord() {
        var r = records(x -> x);
        var text = Rdr098Phase1Report.setting(SETTING, inputs(r, Map.of("FIG4/rest", Reading.UNSTABLE), Rdr098ScorerTest.tailsOf(r), s -> sampleN()));
        assertTrue(text.contains("Stage A check FIG4/rest: UNSTABLE, verdict UNSTABLE"), text);
        // the spread layer still reads the peak as met; the stable layer withholds it
        assertTrue(layer(text, "spread").contains("S1@FIG4: rest 0.000000 YES;"), layer(text, "spread"));
        assertTrue(layer(text, "stable").contains("S1@FIG4: rest 0.000000 NO;"), layer(text, "stable"));
        assertTrue(text.contains("Stage B gate (S1, S2, R1 and R2 met at the rest tier on both figures, both Stage A end states stable): NO"), text);
        assertTrue(text.contains("admitted (3000 units): NO"), text);
    }

    @Test
    void aSettingThatMeetsS1AndS2ButMissesR1IsAQ4CandidateAndRoutesToStageR() {
        var r = records(Rdr098ScorerTest.all(Rdr098ScorerTest.setCells("FIG4", Rdr098ScorerTest.ANY, Rdr098ScorerTest.skew4())));
        var text = Rdr098Phase1Report.setting(SETTING, inputs(r, Map.of(), Rdr098ScorerTest.tailsOf(r), s -> sampleN()));
        assertTrue(layer(text, "stable").contains("R1@FIG4: rest 0.030000 NO;"), layer(text, "stable"));
        assertTrue(text.contains("admitted (3000 units): NO"), text);
        assertTrue(text.contains("Q4 candidate (S1 and S2 met at the rest tier, not admitted): YES"), text);
        assertTrue(text.contains("routed to: STAGE_R"), text);
    }

    @Test
    void theModulationNoteAppearsWhenNoBlankRunIsOnDisk() {
        var r = records(x -> x);
        Rdr097Scorer.Records noBlank = (stim, start, peak) -> stim.equals("BLANK") ? null : r.get(stim, start, peak);
        var text = Rdr098Phase1Report.setting(SETTING, inputs(noBlank, Map.of(), Rdr098ScorerTest.tailsOf(noBlank), s -> sampleN()));
        assertTrue(text.contains("modulation condition on G4(a), G5(a), G5(b): UNKNOWN"), text);
        assertTrue(text.contains("Note: the modulation check reads the blank stimulus"), text);
        assertTrue(layer(text, "stable").contains("G4A   UNKNOWN UNKNOWN"), layer(text, "stable"));
        // with the blank run on disk the note is not there
        assertFalse(Rdr098Phase1Report.setting(SETTING, good()).contains("Note: the modulation check"));
    }

    @Test
    void nIsPrintedForTheFig4AndFig5RestEndStatesAndSaysWhenThereIsNone() {
        var text = Rdr098Phase1Report.setting(SETTING, good());
        assertTrue(text.contains("N: V1 layer 2/3 z at readout cells 44 to 46, signed, mean of grid rows 5 and 6, on the rest end state at peak 0.02"), text);
        for (String stim : List.of("FIG4", "FIG5")) {
            int at = text.indexOf("  " + stim + " rest (CONVERGED at t 100.0)");
            assertTrue(at >= 0, stim + ": " + text);
            var block = text.substring(at, text.indexOf("\n    ", text.indexOf("cell  horizontal-plane z", at) + 30));
            assertTrue(block.contains("cell  horizontal-plane z   vertical-plane z"), block);
        }
        assertTrue(text.contains("    44  0.115               -0.016"), text);
        assertTrue(text.contains("    46  0.256               -0.019"), text);
        var r = records(x -> x.stim().equals("FIG5") && x.start() == Start.REST ? null : x);
        var none = Rdr098Phase1Report.setting(SETTING, inputs(r, Map.of(), Rdr098ScorerTest.tailsOf(r), stim -> stim.equals("FIG4") ? null : sampleN()));
        assertTrue(none.contains("  FIG4 rest: no end state on disk"), none);
        assertTrue(none.contains("  FIG5 rest: not run yet"), none);
    }

    // ---------------------------------------------------------------- the files

    @Test
    void anEmptyRootWritesNothing(@TempDir Path dir) {
        assertEquals(List.of(), Rdr098Phase1Report.write(dir.resolve("runs"), dir.resolve("scores")));
        assertEquals(0, Rdr098Phase1Report.all(dir).size());
    }

    /**
     * Writes {@code scores/<label>.txt} for every setting with records under the committed {@code runs/} and checks what it
     * wrote against the screen the runner wrote beside the records. Files only: no circuit is stepped. The W- x0.2 setting is
     * on disk, so the test names it: with no setting written the check would pass on nothing.
     */
    @Test
    void writesTheReportForEverySettingWithRecordsOnDisk() throws IOException {
        var root = Rdr098Phase1.ROOT;
        var files = Rdr098Phase1Report.write(root, Rdr098Phase1Report.SCORES);
        var names = files.stream().map(p -> p.getFileName().toString()).toList();
        assertTrue(names.contains("p1-wminus-0.2.txt"), "p1-wminus-0.2 has 16 runs on disk: " + names);
        int expected = 0;
        for (var s : Rdr098Phase1.all()) {
            boolean on = Rdr098Phase1Report.onDisk(root, s) > 0;
            if (on) expected++;
            assertEquals(on, names.contains(s.label() + ".txt"), s.label());
        }
        assertEquals(expected, files.size());
        var text = Files.readString(Rdr098Phase1Report.SCORES.resolve("p1-wminus-0.2.txt"));
        assertTrue(text.contains("16 of 16 runs on disk."), text);
        for (String layer : List.of("rdr097", "spread", "stable")) assertTrue(text.contains("Layer " + layer + ":"), layer);
        assertTrue(text.contains("FIG5           start3  NOT_CONVERGED"), "FIG5 start 3 did not converge by t 40000");
        assertTrue(text.contains("  FIG4 rest (CONVERGED at t "), text);
        assertTrue(text.contains("  FIG5 rest (CONVERGED at t "), text);
        // the gate, admission and Q4 lines say what the screen the runner wrote says
        var screen = Files.readString(root.resolve("p1-wminus-0.2").resolve("screen.txt"));
        for (String key : List.of("Stage B gate", "admitted (3000 units)", "Q4 candidate")) {
            assertEquals(verdictOf(screen, key), verdictOf(text, key), key);
        }
        assertNotEquals("", verdictOf(text, "Stage B gate"));
    }

    /** The word after the last ": " of the first line that holds {@code key}. */
    private static String verdictOf(String text, String key) {
        for (String line : text.split("\n")) {
            if (line.contains(key)) return line.substring(line.lastIndexOf(": ") + 2).trim();
        }
        throw new AssertionError("no line holds " + key);
    }
}
