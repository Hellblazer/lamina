// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Saved.Case;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Fast tests of the Phase 0 step 2 to 4 runner ({@link Rdr098Phase0Checks} is the slow one): the 19 saved states resolve to
 * files that exist, every record's dt passes {@link Rdr098Stability#continuationDt}, each loaded state sits at the stop rate
 * (one step from it moves nothing like a fresh state would), N reads from the printed Figs 4 and 5, the stop rule and the
 * step 4 table on synthetic input, and the three flows end to end on a short continuation and a 2-unit run cap into a temp
 * directory. No real run, no real verdict.
 */
class Rdr098SavedTest {

    // ---------------------------------------------------------------- the state list

    @Test
    void theStateListIsTheNineteenTheBeadNamesAndEveryFileExists() {
        var cases = Rdr098Saved.cases();
        assertEquals(19, cases.size());
        assertEquals(19, cases.stream().map(Case::id).collect(Collectors.toSet()).size(), "ids are distinct");
        assertEquals(2, cases.stream().filter(c -> c.group().equals("printed-fig45")).count());
        assertEquals(10, cases.stream().filter(c -> c.group().equals("rdr097-v2")).count());
        assertEquals(7, cases.stream().filter(c -> c.group().equals("printed-fig13")).count());
        // the bead's 12 Fig 4 and Fig 5 checks: the printed model and the five V2 settings, on both
        assertEquals(12, cases.stream().filter(Rdr098Saved::isFig45).count());
        assertEquals(List.of("printed-FIG4", "printed-FIG5"), cases.subList(0, 2).stream().map(Case::id).toList());
        assertEquals("p2-tplus-0.8-FIG4", cases.get(2).id());
        assertEquals("p2-hv2-0.8-FIG5", cases.get(11).id());
        assertEquals("printed-FIG1_HIGH_ALONE", cases.get(12).id());
        assertEquals("printed-FIG3C", cases.get(18).id());
        for (Case c : cases) {
            assertTrue(Files.exists(c.stateFile()), c.id() + " state " + c.stateFile());
            assertTrue(Files.exists(c.recordFile()), c.id() + " record " + c.recordFile());
            var r = c.recorded();
            assertEquals(Outcome.CONVERGED, r.outcome(), c.id());
            assertEquals(Rdr098Stability.RUN_DT, c.dt(), 0, c.id() + ": the record's dt is the run's, no halving");
        }
    }

    @Test
    void theRdr097StatesAreAttentionOnAtThePrintedPeak() {
        for (Case c : Rdr098Saved.cases()) {
            if (c.printedRun() != null) continue;
            assertEquals(.02, c.peak(), 0, c.id());
            assertTrue(c.stateFile().toString().contains("/" + c.settingLabel() + "/" + c.stim() + ".p0.02.rest."), c.stateFile().toString());
        }
    }

    @Test
    void everyLoadedStateSitsAtTheStopRateAndTheMirrorIsRightOnFigs4And5() {
        for (Case c : Rdr098Saved.cases()) {
            var end = c.stepper();
            double rate = end.copy().step(c.dt());
            assertTrue(rate >= 0 && rate < 1e-6, c.id() + ": one step from the loaded state has largest rate " + rate + " (a fresh state is far above 1e-6)");
            assertEquals(Rdr098Saved.isFig45(c), end.mirrored(), c.id());
            if (end.mirrored()) {
                for (int i = 0; i < end.size(); i += 997) assertEquals(i, end.mirror(end.mirror(i)), c.id());
            }
        }
    }

    @Test
    void loadingFromARootWithNoRecordFails() throws IOException {
        // an empty root has no record: the load fails, it does not build a fresh state
        var s = Rdr098Phase0Steps.step3Setting();
        assertThrows(RuntimeException.class, () -> Rdr098Saved.loadRdr097(s, Rdr097Runner.BLANK, .02, Files.createTempDirectory("rdr098-empty")));
    }

    // ---------------------------------------------------------------- N

    @Test
    void nOnThePrintedFigs4And5IsTheSignedRowMeanAtCells44To46() {
        for (String stim : List.of("FIG4", "FIG5")) {
            var c = Rdr098Saved.cases().stream().filter(x -> x.id().equals("printed-" + stim)).findFirst().orElseThrow();
            var eq = c.loaded();
            var n = Rdr098Saved.readN(eq);
            assertEquals(3, n.horizontal().length);
            assertEquals(3, n.vertical().length);
            int nn = eq.rows * eq.cols;
            for (int i = 0; i < 3; i++) {
                int col = 43 + i; // cell 44 is column 43 on the unpadded 51-column lattice
                assertEquals((eq.v1.z[1 * nn + 5 * eq.cols + col] + eq.v1.z[1 * nn + 6 * eq.cols + col]) / 2, n.horizontal()[i], 0, stim + " horizontal cell " + (44 + i));
                assertEquals((eq.v1.z[0 * nn + 5 * eq.cols + col] + eq.v1.z[0 * nn + 6 * eq.cols + col]) / 2, n.vertical()[i], 0, stim + " vertical cell " + (44 + i));
                assertTrue(Double.isFinite(n.horizontal()[i]) && Double.isFinite(n.vertical()[i]));
            }
            String text = Rdr098Saved.nText(n);
            assertEquals(4, text.split("\n").length);
            assertTrue(text.contains("44\t") && text.contains("46\t"));
        }
    }

    // ---------------------------------------------------------------- the report

    @Test
    void theMeasuredReachInTheReportIsTheOneStep1Wrote() throws IOException {
        var reach = Files.readString(Path.of("docs/laminart/rdr-098/phase0/controls/reach.txt"));
        assertTrue(reach.contains("measured reach (slowest e-fold read unstable): " + (long) Rdr098Saved.MEASURED_REACH), reach);
    }

    private static List<String> tsv(double time, String... idVerdict) {
        var l = new ArrayList<String>();
        l.add(Rdr098Phase0Report.HEADER);
        for (String iv : idVerdict) {
            String[] p = iv.split("=");
            String[] cols = new String[Rdr098Phase0Report.HEADER.split("\t").length];
            java.util.Arrays.fill(cols, "x");
            cols[Rdr098Phase0Report.ID_COLUMN] = p[0];
            cols[Rdr098Phase0Report.VERDICT_COLUMN] = p[1];
            cols[Rdr098Phase0Report.TIME_COLUMN] = Double.toString(time);
            l.add(String.join("\t", cols));
        }
        return l;
    }

    private static String[] verdicts(int stable, int unstable, int undecided) {
        var l = new ArrayList<String>();
        int k = 0;
        for (int i = 0; i < stable; i++) l.add("c" + k++ + "=STABLE");
        for (int i = 0; i < unstable; i++) l.add("c" + k++ + "=UNSTABLE");
        for (int i = 0; i < undecided; i++) l.add("c" + k++ + "=UNDECIDED");
        return l.toArray(String[]::new);
    }

    @Test
    void theStopRuleSaysYesAtMoreThanHalfAndNoAtHalfOrFewer() {
        var ten = Rdr098Phase0Report.stopRule(tsv(3000, verdicts(5, 4, 10)), 19);
        assertTrue(ten.contains("more than half undecided: YES"), ten);
        assertTrue(ten.contains("board ask for Sam"), ten);
        assertTrue(ten.contains("verdicts counted 19 of 19 expected: STABLE 5, UNSTABLE 4, UNDECIDED 10"), ten);
        var nine = Rdr098Phase0Report.stopRule(tsv(3000, verdicts(5, 5, 9)), 19);
        assertTrue(nine.contains("more than half undecided: NO"), nine);
        assertFalse(nine.contains("board ask"), nine);
        var half = Rdr098Phase0Report.stopRule(tsv(3000, verdicts(1, 1, 2)), 4);
        assertTrue(half.contains("more than half undecided: NO"), "2 of 4 is half, not more than half");
    }

    @Test
    void theStopRuleCountsALastLineAndOnlyThe3000UnitLinesAndSaysWhenIncomplete() {
        var lines = new ArrayList<>(tsv(3000, "a=UNDECIDED", "b=UNDECIDED", "a=STABLE"));
        lines.addAll(tsv(10, "z=UNDECIDED").subList(1, 2));
        var out = Rdr098Phase0Report.stopRule(lines, 19);
        assertTrue(out.contains("verdicts counted 2 of 19 expected: STABLE 1, UNSTABLE 0, UNDECIDED 1"), out);
        assertTrue(out.contains("ignored: 1"), out);
        assertTrue(out.contains("INCOMPLETE: 17 cases"), out);
        assertTrue(Rdr098Phase0Report.stopRule(List.of(Rdr098Phase0Report.HEADER), 19).contains("verdicts counted 0 of 19"));
    }

    @Test
    void theLineTableHasOneRowPerLineCellAndTheDifferenceIsOnMinusOff() {
        double[] on = new double[51], off = new double[51];
        for (int i = 0; i < 51; i++) {
            on[i] = .1 * i;
            off[i] = .05 * i;
        }
        var rows = Rdr098Phase0Report.lineTable(Rdr097Measures.FIG4_LINE, on, off).split("\n");
        assertEquals(1 + 38, rows.length, "header and cells 6 to 43");
        assertTrue(rows[1].startsWith("6\t"));
        assertTrue(rows[38].startsWith("43\t"));
        assertEquals(.1 * 5 - .05 * 5, Double.parseDouble(rows[1].split("\t")[3]), 1e-15, "cell 6 is index 5");
        var summary = Rdr098Phase0Report.step4Summary("CONVERGED", 1, "CONVERGED", 2, on, off);
        assertEquals((on[23] + on[24]) / 2 - (off[23] + off[24]) / 2, Rdr098Phase0Report.mean(on, 24, 25) - Rdr098Phase0Report.mean(off, 24, 25), 1e-15);
        assertTrue(summary.contains("mid-line (mean of cells 24 and 25)"), summary);
        assertTrue(summary.contains("report only, no stability check"), summary);
    }

    // ---------------------------------------------------------------- the flows, short

    private static final double SHORT = 2; // time units of the continuation: 20 steps each, three continuations

    @Test
    void aRecheckOfASavedStateWritesItsFileItsTsvLineAndNOnTheFirstTwo(@TempDir Path dir) throws IOException {
        var printed = Rdr098Saved.cases().get(0);
        var r = Rdr098Phase0Steps.recheck(printed, dir, SHORT);
        assertNotNull(r.verdict());
        assertEquals(SHORT, r.time(), 0);
        assertEquals(Rdr098Stability.RUN_DT, r.dt(), 0);
        assertTrue(Files.exists(dir.resolve("printed-FIG4.txt")));
        assertTrue(Files.exists(dir.resolve("n-printed-FIG4.txt")));
        assertEquals(2, Files.readAllLines(dir.resolve("n.tsv")).size());
        var v2 = Rdr098Saved.cases().get(2);
        Rdr098Phase0Steps.recheck(v2, dir, SHORT);
        assertFalse(Files.exists(dir.resolve("n-" + v2.id() + ".txt")), "N is read on the printed states only");
        var lines = Files.readAllLines(dir.resolve("recheck.tsv"));
        assertEquals(3, lines.size());
        assertEquals(Rdr098Phase0Report.HEADER, lines.get(0));
        for (String l : lines.subList(1, 3)) assertEquals(Rdr098Phase0Report.HEADER.split("\t").length, l.split("\t", -1).length, l);
        assertTrue(lines.get(1).startsWith("printed-FIG4\tprinted-fig45\tFIG4\tprinted\t0.02\t"), lines.get(1));
        assertTrue(lines.get(2).startsWith("p2-tplus-0.8-FIG4\trdr097-v2\tFIG4\tp2-tplus-0.8\t0.02\t"), lines.get(2));
        assertTrue(lines.get(1).contains("\t475\t"), "the measured reach is on every line");
        // a short continuation is not a 3000-unit check: the stop rule ignores it
        assertTrue(Rdr098Phase0Report.stopRule(lines, 19).contains("verdicts counted 0 of 19"));
    }

    @Test
    void aStateThatCannotBeLoadedWritesAnErrorFileAndRethrows(@TempDir Path dir) {
        var bad = new Case("bad", "x", "FIG4", .02, "p2-tplus-0.8", null, Rdr098Phase0Steps.step3Setting());
        assertThrows(RuntimeException.class, () -> Rdr098Phase0Steps.recheck(bad, dir, SHORT));
        assertTrue(Files.exists(dir.resolve("bad.error.txt")));
        assertFalse(Files.exists(dir.resolve("recheck.tsv")));
    }

    private static final Spec CAP2 = Spec.RDR096.withCaps(2, 2);

    @Test
    void step3OnAnUnconvergedRunWritesTheRunAndMakesNoStabilityCheck(@TempDir Path dir) throws IOException {
        var s = Rdr098Phase0Steps.step3(dir, CAP2, SHORT);
        assertFalse(s.skipped());
        assertNull(s.check());
        assertFalse(s.modulationMet(), "a run that did not converge meets no measure");
        var text = Files.readString(dir.resolve("step3-blank.txt"));
        assertTrue(text.contains("did not converge"), text);
        assertTrue(Files.exists(Rdr097Record.record(dir.resolve("runs"), Rdr098Phase0Steps.ATTENTION_LABEL, "BLANK", .02, Start.REST)));
        assertFalse(Files.exists(dir.resolve("attention.tsv")));
    }

    @Test
    void step3OnAConvergedRecordLoadsItsStateChecksItUnmirroredAndWritesTheLine(@TempDir Path dir) throws IOException {
        Rdr098Phase0Steps.step3(dir, CAP2, SHORT); // writes the 2-unit record and state
        Path root = dir.resolve("runs");
        Path rec = Rdr097Record.record(root, Rdr098Phase0Steps.ATTENTION_LABEL, "BLANK", .02, Start.REST);
        // stand in for a converged run: the record says CONVERGED (the state and circuit fingerprint are the run's own)
        Files.writeString(rec, Files.readString(rec).replace("outcome " + Outcome.NOT_CONVERGED, "outcome " + Outcome.CONVERGED));
        var s = Rdr098Phase0Steps.step3(dir, CAP2, SHORT);
        assertTrue(s.skipped(), "the record on disk is read back, not run again");
        assertNotNull(s.check());
        assertEquals(SHORT, s.check().time(), 0);
        var text = Files.readString(dir.resolve("step3-blank.txt"));
        assertTrue(text.contains("unmirrored"), text);
        assertTrue(text.contains("counts toward scoring only when this verdict is STABLE"), text);
        var lines = Files.readAllLines(dir.resolve("attention.tsv"));
        assertEquals(2, lines.size());
        assertTrue(lines.get(1).startsWith("attention-blank-0.02\tattention\tBLANK\t" + Rdr098Phase0Steps.ATTENTION_LABEL + "\t0.02\t"), lines.get(1));
        assertEquals(Rdr098Phase0Report.HEADER.split("\t").length, lines.get(1).split("\t", -1).length);
    }

    @Test
    void step4WritesBothRunsTheLineTableAndTheSummary(@TempDir Path dir) throws IOException {
        var s = Rdr098Phase0Steps.step4(dir, CAP2, 2);
        assertEquals("FIG4", s.on().stim());
        assertEquals(.02, s.on().peak(), 0);
        assertEquals("FIG4_ATT_OFF", s.off().stim());
        assertEquals(0, s.off().peak(), 0);
        assertEquals(Rdr098Phase0Steps.DIAGNOSIS_LABEL, s.on().setting());
        assertEquals(39, Files.readAllLines(dir.resolve("step4-line-table.tsv")).size());
        assertTrue(Files.readString(dir.resolve("step4-summary.txt")).contains("counts as not meeting any measure"));
        assertTrue(s.on().circuit().contains("v21=0.0") || s.on().circuit().contains("v21"), s.on().circuit());
        assertTrue(s.on().circuit().contains("hV1Scale=0.0"), s.on().circuit());
        // a second call reads the records back
        var again = Rdr098Phase0Steps.step4(dir, CAP2, 2);
        assertEquals(s.on().t(), again.on().t(), 0);
    }
}
