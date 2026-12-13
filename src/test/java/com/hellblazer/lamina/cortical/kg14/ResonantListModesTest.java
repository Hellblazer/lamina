// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.ResonantListModes.ControlFailure;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.hellblazer.lamina.cortical.kg14.ListRecallStudy.Decision.CONTINUE;
import static com.hellblazer.lamina.cortical.kg14.ListRecallStudy.Decision.MET;
import static com.hellblazer.lamina.cortical.kg14.ListRecallStudy.Decision.NOT_MET;
import static com.hellblazer.lamina.cortical.kg14.ListRecallStudy.Decision.UNDECIDED_AT_CAP;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-103 Phase 2 Step 3b (lamina-uii.1.4.8): the modes of {@link ResonantListModes}. The default suite checks the refusals (a missing record or calibrated
 * value is T0, the harness never guesses), the rules that are pure, the record's resume, and one tiny run of each mode that runs the field, on a gain chosen
 * here for the test alone: no run here is a calibration or a scored run. The full runs are {@code @Tag("slow")} in {@link ResonantListStudyTest}.
 */
class ResonantListModesTest {

    /** Test-local gain, as ResonantListTest.G_X: not the calibrated g_X, which does not exist before Phase 3. */
    static final float GX = 0.02f;
    static final int SPU = 500;

    private static ListRecall recall() {
        return ListRecall.standard(MotorParams.working()).withSteps(SPU);
    }

    // ------------------------------------------------------------------ the refusals

    @Test
    void aScoredModeWithoutACalibratedValueRefusesAndReadsNothing(@TempDir Path out) {
        assertThrows(ControlFailure.class, () -> ResonantListModes.bar(out.resolve("a"), "a2", 5, 2, 1, 1, 100, 1, recall(), 0f, SPU, false), "no g_X: bar refuses");
        assertThrows(ControlFailure.class, () -> ResonantListModes.probeGrid(out.resolve("g"), 5, new int[] {1}, 2, 1, recall(), 0f, SPU), "no g_X: probe-grid refuses");
        assertThrows(ControlFailure.class, () -> ResonantListModes.probe(out.resolve("p"), 5, 2, 1, 1, 200, 1, recall(), GX, SPU, -1, -1), "no d_in: probe refuses");
        assertThrows(ControlFailure.class, () -> ResonantListModes.probe(out.resolve("q"), 5, 2, 1, 1, 200, 1, recall(), 0f, SPU, 1, -1), "no g_X: probe refuses");
        for (String d : List.of("a", "g", "p", "q")) {
            assertTrue(!Files.exists(out.resolve(d).resolve("draws.tsv")), "nothing was recorded in " + d);
        }
    }

    @Test
    void theCalibratedValuesAreReadFromTheirPropertiesAndRefuseWhenAbsent() {
        String gx = System.clearProperty("resonance.gx"), din = System.clearProperty("resonance.din"), dlate = System.clearProperty("resonance.dlate");
        try {
            assertThrows(ControlFailure.class, ResonantListModes::gxFromProperty);
            assertThrows(ControlFailure.class, () -> ResonantListModes.delayFromProperty("resonance.din", false));
            System.setProperty("resonance.gx", "0.02");
            assertEquals(0.02f, ResonantListModes.gxFromProperty(), 0f);
            System.setProperty("resonance.din", "none");
            assertThrows(ControlFailure.class, () -> ResonantListModes.delayFromProperty("resonance.din", false), "d_in is a grid delay, not none");
            assertEquals(-1.0, ResonantListModes.delayFromProperty("resonance.din", true), 0.0, "d_late may be none");
            System.setProperty("resonance.din", "3");
            assertThrows(ControlFailure.class, () -> ResonantListModes.delayFromProperty("resonance.din", false), "3 is not a delay of the grid");
            System.setProperty("resonance.din", "4");
            assertEquals(4.0, ResonantListModes.delayFromProperty("resonance.din", false), 0.0);
        } finally {
            restore("resonance.gx", gx);
            restore("resonance.din", din);
            restore("resonance.dlate", dlate);
        }
    }

    private static void restore(String key, String v) {
        if (v == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, v);
        }
    }

    @Test
    void aMissingRunRecordIsT0() {
        var e = assertThrows(ControlFailure.class, () -> ResonantListModes.offcheck(Path.of("target/does-not-exist/draws.tsv").resolveSibling("x"), Path.of("target/does-not-exist/draws.tsv"), 5, 2, 1, recall()));
        assertTrue(e.getMessage().contains("missing record"), e.getMessage());
    }

    // ------------------------------------------------------------------ the record of a run

    @Test
    void aRerunKeepsItsRowsAndRefusesOtherParameters(@TempDir Path out) throws Exception {
        var log = new ResonantListModes.DrawLog(out, "config one", "seed\tx");
        log.append(7, "7\ta");
        log.append(8, "8\tb");
        var again = new ResonantListModes.DrawLog(out, "config one", "seed\tx");
        assertTrue(again.has(7) && again.has(8) && !again.has(9), "the rows of a rerun are kept");
        assertEquals(2, again.table().size());
        assertThrows(ControlFailure.class, () -> new ResonantListModes.DrawLog(out, "config two", "seed\tx"), "other parameters in a directory with a record");
        assertThrows(ControlFailure.class, () -> new ResonantListModes.DrawLog(out, "config one", "seed\ty"), "another header");
    }

    // ------------------------------------------------------------------ the rules that are pure

    /** README "d_in" and "d_late": the smallest grid delay with a transfer in at least 95% of the scored pairs, then the smallest delay above it with at most 5%. */
    @Test
    void dInAndDLateAreTheSmallestGridDelaysByTheirRules() {
        // grid {0, .5, 1, 2, 4, 8, 16, 32}; 40 scored pairs: 95% is 38, 5% is 2
        assertArrayEquals(new double[] {2, 16}, ResonantListModes.dInDLate(new int[] {10, 30, 37, 38, 40, 20, 2, 0}, 40));
        assertArrayEquals(new double[] {2, -1}, ResonantListModes.dInDLate(new int[] {10, 30, 37, 38, 40, 39, 38, 38}, 40), "no delay above d_in closes: d_late none");
        assertArrayEquals(new double[] {-1, -1}, ResonantListModes.dInDLate(new int[] {10, 30, 37, 37, 37, 20, 2, 0}, 40), "no d_in: T4, and no d_late");
        assertArrayEquals(new double[] {-1, -1}, ResonantListModes.dInDLate(new int[] {0, 0, 0, 0, 0, 0, 0, 0}, 0), "no scored pair: no d_in");
    }

    /** README "Outcomes of (c)": the first that applies. */
    @Test
    void theOutcomeIsTheFirstOfTheDeclaredOrderThatApplies() {
        assertEquals("T4", ResonantListModes.outcome(NOT_MET, 5, 5, 5, 5, true), "the rule stops NOT MET: T4 before everything else");
        assertEquals("T2", ResonantListModes.outcome(MET, 1, 1, 1, 1, true), "(c-i) nonzero");
        assertEquals("T3", ResonantListModes.outcome(MET, 0, 1, 0, 0, true), "(c-ii)");
        assertEquals("T3", ResonantListModes.outcome(MET, 0, 0, 1, 0, true), "(c-iii)");
        assertEquals("T1w", ResonantListModes.outcome(MET, 0, 0, 0, 0, false), "no d_late in the grid");
        assertEquals("T1w", ResonantListModes.outcome(MET, 0, 0, 0, 1, true), "(c-iv) nonzero");
        assertEquals("T1", ResonantListModes.outcome(MET, 0, 0, 0, 0, true));
        assertEquals("T5", ResonantListModes.outcome(UNDECIDED_AT_CAP, 0, 0, 0, 0, true));
        assertEquals("T2", ResonantListModes.outcome(UNDECIDED_AT_CAP, 1, 0, 0, 0, true), "T2 applies whether or not the rule decided");
        assertEquals("UNCLASSIFIED", ResonantListModes.outcome(UNDECIDED_AT_CAP, 0, 0, 0, 1, true), "undecided with (c-iv) nonzero is in none of the declared outcomes");
        assertTrue(CONTINUE != MET);
    }

    // ------------------------------------------------------------------ tiny runs of the modes that run the field

    /**
     * Criterion (a)'s control against a record: the rows of this run's own first three draws stand in for run 3's (tiny sizes, the real reference needs the real
     * sizes). Equal rows pass and write {@code offcheck.txt}; one changed character is a mismatch, T0.
     */
    @Test
    void offcheckPassesOnEqualRowsAndRefusesAMismatch(@TempDir Path dir) throws Exception {
        var r = recall();
        StringBuilder ref = new StringBuilder("header\n");
        for (int seed : ResonantListModes.HELD_OUT_SEEDS) {
            ref.append(ResonantListModes.barRow(seed, "off", 5, 2, r, 0f, SPU, false)).append('\n');
        }
        Path good = dir.resolve("good.tsv"), bad = dir.resolve("bad.tsv");
        Files.writeString(good, ref.toString());
        ResonantListModes.offcheck(dir.resolve("o1"), good, 5, 2, 1, r);
        assertTrue(Files.readString(dir.resolve("o1/offcheck.txt")).lines().allMatch(l -> l.endsWith("equal")), Files.readString(dir.resolve("o1/offcheck.txt")));
        Files.writeString(bad, ref.toString().replaceFirst("100\t", "100\tX"));
        var e = assertThrows(ControlFailure.class, () -> ResonantListModes.offcheck(dir.resolve("o2"), bad, 5, 2, 1, r));
        assertTrue(e.getMessage().contains("differ from run 3"), e.getMessage());
        assertTrue(Files.readString(dir.resolve("o2/offcheck.txt")).contains("DIFFERENT"));
    }

    /** One draw of arm a2 (the b1 store, loop closed, gates on): the record has a header and the row with the b1 columns, host.txt the first block's time, and a rerun does not recompute. */
    @Test
    void aTinyBarOfArmA2WritesItsRecordAndResumes(@TempDir Path out) throws Exception {
        var r = recall();
        var d = ResonantListModes.bar(out, "a2", 5, 2, 1, 1, 100, 1, r, GX, SPU, false);
        List<String> rows = Files.readAllLines(out.resolve("draws.tsv"));
        assertEquals(2, rows.size());
        assertEquals((ResonantListModes.BAR_HEADER + ResonantListModes.BAR_EXTRA).split("\t").length, rows.get(1).split("\t", -1).length);
        assertTrue(rows.get(1).startsWith("100\t"));
        assertTrue(Files.readString(out.resolve("study.log")).contains("block 1:"));
        assertTrue(Files.readString(out.resolve("host.txt")).contains("first block"));
        assertTrue(d == MET || d == NOT_MET || d == CONTINUE || d == UNDECIDED_AT_CAP);
        ResonantListModes.bar(out, "a2", 5, 2, 1, 1, 100, 1, r, GX, SPU, false); // same parameters: the row is kept
        assertEquals(rows, Files.readAllLines(out.resolve("draws.tsv")));
        assertThrows(ControlFailure.class, () -> ResonantListModes.bar(out, "a2", 5, 2, 1, 1, 100, 1, r, GX * 2, SPU, false), "another gain in this directory");
    }

    /** The scored probe on one draw of 2 pairs: the record has the counts and the motor order, the C1 control is written first and holds. */
    @Test
    void aTinyProbeWritesItsRecordAndItsControl(@TempDir Path out) throws Exception {
        var r = recall();
        ResonantListModes.probe(out, 5, 2, 1, 1, 200, 1, r, GX, SPU, 1, 2);
        List<String> rows = Files.readAllLines(out.resolve("draws.tsv"));
        assertEquals(2, rows.size());
        assertEquals(ResonantListModes.PROBE_HEADER.split("\t").length, rows.get(1).split("\t", -1).length);
        String[] c = rows.get(1).split("\t", -1);
        assertEquals(2, Integer.parseInt(c[1]), "two pairs drawn");
        assertEquals(Integer.parseInt(c[1]), Integer.parseInt(c[2]) + Integer.parseInt(c[3]) + Integer.parseInt(c[4]), "every drawn pair is a miss, screened out or passed");
        assertEquals(Integer.parseInt(c[4]), Integer.parseInt(c[9]) + Integer.parseInt(c[10]), "each pair that passed has a foil run or no eligible foil");
        String controls = Files.exists(out.resolve("controls.txt")) ? Files.readString(out.resolve("controls.txt")) : "";
        assertTrue(Integer.parseInt(c[2]) == 2 || controls.contains("true"), "the C1 control ran and held unless both pairs were misses: " + controls);
        assertTrue(Files.readString(out.resolve("study.log")).contains("block 1:"));
    }

    /** probe-grid on one calibration draw: the grid's record and the d_in rule's report, with the screen's pass count. */
    @Test
    void aTinyProbeGridWritesTheScreenCountAndTheGrid(@TempDir Path out) throws Exception {
        var text = ResonantListModes.probeGrid(out, 5, new int[] {1}, 2, 1, recall(), GX, SPU);
        assertTrue(text.contains("passed the screen"), text);
        assertEquals(2, Files.readAllLines(out.resolve("draws.tsv")).size());
        assertEquals(ResonantListModes.gridHeader().split("\t").length, Files.readAllLines(out.resolve("draws.tsv")).get(1).split("\t", -1).length);
        assertTrue(Files.exists(out.resolve("grid.txt")));
    }

    /** calibrate on one tiny draw: the control (no list recognized at g = 0) holds, the sweep record has a row for the multiple, and calibrate.txt names the check. */
    @Test
    void aTinyCalibrateWritesItsSweepAndTheHeldOutCheck(@TempDir Path out) throws Exception {
        var text = ResonantListModes.calibrate(out, 5, 2, new int[] {1}, new int[] {100}, new double[] {.25, 1}, 1, recall());
        assertTrue(text.contains("held-out seeds"), text);
        assertEquals(3, Files.readAllLines(out.resolve("sweep.tsv")).size(), "a header and a row for each multiple");
        assertTrue(Files.exists(out.resolve("calibrate.txt")));
    }

    // ------------------------------------------------------------------ Sam's readings (lamina-usq, README "Readings fixed after acceptance")

    /** Seeds 11 to 18 draw the unhashed lists of the records the RDR cites: Key Discovery 13's topdown.tsv lists them list for list; the hashed stream draws others. */
    @Test
    void theCalibrationSeedsDrawTheListsOfKeyDiscovery13() throws Exception {
        List<String> rows = Files.readAllLines(Path.of("docs/list-store-recall/topdown/topdown.tsv"));
        int checked = 0;
        for (String row : rows.subList(1, rows.size())) {
            String[] c = row.split("\t");
            int seed = Integer.parseInt(c[0]), list = Integer.parseInt(c[1]);
            assertEquals(c[c.length - 1], java.util.Arrays.toString(ResonantListModes.calibrationLists(6, 10, seed)[list]), "seed " + seed + " list " + list);
            checked++;
        }
        assertEquals(80, checked, "seeds 11 to 18, 10 lists each");
        assertTrue(!java.util.Arrays.deepToString(ResonantListModes.calibrationLists(6, 10, 11)).equals(java.util.Arrays.deepToString(ListRecallStudy.lists(6, 10, 11))), "the hashed stream draws other lists");
    }

    /** Every rate on seeds 11 to 18 is reported beside the count of distinct lists; adjacent seeds repeat lists in this stream, so the count is below 80. */
    @Test
    void theDistinctListCountIsReportedAndBelowTheListCountOnSeeds11To18() {
        assertEquals("3 lists, 2 distinct ordered, 1 distinct item sets", ResonantListModes.distinct(List.of(new int[][] {{0, 1}, {1, 0}}, new int[][] {{0, 1}})));
        List<int[][]> draws = new java.util.ArrayList<>();
        for (int seed : ResonantListModes.CALIBRATION_SEEDS) {
            draws.add(ResonantListModes.calibrationLists(6, 10, seed));
        }
        String d = ResonantListModes.distinct(draws);
        assertTrue(d.startsWith("80 lists, "), d);
        int ordered = Integer.parseInt(d.split(" ")[2]);
        assertTrue(ordered < 80, "adjacent seeds repeat lists: " + d);
    }

    /** The b1 store settles rows at RDR-102's step, and the step is in the record of every run that makes rows. */
    @Test
    void theB1StoreStepIsTheStoreStepAndIsInTheRecord(@TempDir Path out) throws Exception {
        assertEquals(20_000, ResonantListModes.B1_STEPS);
        assertEquals(ListRecallStudy.STORE_STEPS, ResonantListModes.B1_STEPS);
        assertEquals("b1spu 20000", ResonantListModes.b1Config(ResonantListModes.B1_STEPS));
        ResonantListModes.probeGrid(out, 5, new int[] {1}, 2, 1, recall(), GX, SPU);
        assertTrue(Files.readString(out.resolve("config.txt")).contains("b1spu " + SPU), Files.readString(out.resolve("config.txt")));
    }
}
