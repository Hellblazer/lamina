// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.ResonantListModes.ControlFailure;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;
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

    /** Test-local gain shared by value with ResonantListTest. Phase 3 froze the study gain separately. */
    static final float GX = 0.02f;
    static final int SPU = 500;

    private static ListRecall recall() {
        return ListRecall.standard(MotorParams.working()).withSteps(SPU);
    }

    // ------------------------------------------------------------------ the tiny runs several tests read, each made once

    /** The directory of the shared tiny runs. No test writes to it: a test that writes, deletes or reruns makes its own run in its own directory. */
    @TempDir
    static Path shared;

    private static String gridText;
    private static Exception gridFailure;
    private static boolean probeRan;
    private static Exception probeFailure;

    /** The probe-grid run on one calibration draw (5 items, seed 1, 2 pairs), made once: its directory. */
    private static Path tinyGrid() throws Exception {
        if (gridText == null && gridFailure == null) {
            try {
                gridText = ResonantListModes.probeGrid(shared.resolve("grid"), 5, new int[] {1}, 2, 1, recall(), GX, SPU);
            } catch (Exception e) {
                gridFailure = e;
            }
        }
        if (gridFailure != null) {
            throw gridFailure;
        }
        return shared.resolve("grid");
    }

    /** What that probe-grid run returned. */
    private static String tinyGridText() throws Exception {
        tinyGrid();
        return gridText;
    }

    /** The scored probe on one draw of 2 pairs (d_in 1, d_late 2), made once: its directory, and what stopped the run or null. */
    private static Path tinyProbe() {
        if (!probeRan) {
            probeRan = true;
            try {
                ResonantListModes.probe(shared.resolve("probe"), 5, 2, 1, 1, 200, 1, recall(), GX, SPU, 1, 2);
            } catch (Exception e) {
                probeFailure = e;
            }
        }
        return shared.resolve("probe");
    }

    // ------------------------------------------------------------------ the refusals

    @Test
    void aScoredModeWithoutACalibratedValueRefusesAndReadsNothing(@TempDir Path out) throws Exception {
        assertThrows(ControlFailure.class, () -> ResonantListModes.bar(out.resolve("a"), "a2", 5, 2, 1, 1, 100, 1, recall(), 0f, SPU, false), "no g_X: bar refuses");
        assertThrows(ControlFailure.class, () -> ResonantListModes.probeGrid(out.resolve("g"), 5, new int[] {1}, 2, 1, recall(), 0f, SPU), "no g_X: probe-grid refuses");
        assertEquals(NOT_MET, ResonantListModes.probe(out.resolve("p"), 5, 2, 1, 1, 200, 1, recall(), GX, SPU, -1, -1), "no d_in under either reading: T4, and no scored run is made");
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
        assertTrue(d.decision() == NOT_MET || d.decision() == UNDECIDED_AT_CAP, "one draw of 2 lists ends the rule at its cap: " + d);
        assertTrue(!d.held() && !d.b1Holds(), "an arm does not hold on 2 lists, whatever the draws: " + d);
        String[] row = rows.get(1).split("\t", -1);
        int cols = ResonantListModes.BAR_HEADER.split("\t").length;
        assertEquals(2, row[cols + 4].split(",").length, "b1_diff_abs has one entry per list: " + row[cols + 4]);
        assertEquals(2, row[cols + 6].split(",").length, "b1_top_ratio has one entry per list: " + row[cols + 6]);
        assertTrue(Integer.parseInt(row[cols + 3]) >= 0 && Integer.parseInt(row[cols + 3]) <= 2, "the gradient-failed count is a number of lists: " + row[cols + 3]);
        assertTrue(Files.readString(out.resolve("verdict.txt")).contains("arm a2 DOES NOT HOLD"), Files.readString(out.resolve("verdict.txt")));
        ResonantListModes.bar(out, "a2", 5, 2, 1, 1, 100, 1, r, GX, SPU, false); // same parameters: the row is kept
        assertEquals(rows, Files.readAllLines(out.resolve("draws.tsv")));
        assertThrows(ControlFailure.class, () -> ResonantListModes.bar(out, "a2", 5, 2, 1, 1, 100, 1, r, GX * 2, SPU, false), "another gain in this directory");
    }

    /** The scored probe on one draw of 2 pairs: the record has the counts and the motor order, the C1 control is written first and holds. */
    @Test
    void aTinyProbeWritesItsRecordAndItsControl() throws Exception {
        Path out = tinyProbe();
        if (probeFailure != null) {
            throw probeFailure;
        }
        List<String> rows = Files.readAllLines(out.resolve("draws.tsv"));
        assertEquals(2, rows.size());
        assertEquals(ResonantListModes.probeHeaderFull().split("\t").length, rows.get(1).split("\t", -1).length);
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
    void aTinyProbeGridWritesTheScreenCountAndTheGrid() throws Exception {
        Path out = tinyGrid();
        var text = tinyGridText();
        assertTrue(text.contains("passed the screen"), text);
        assertEquals(2, Files.readAllLines(out.resolve("draws.tsv")).size());
        assertEquals(ResonantListModes.gridHeaderFull().split("\t").length, Files.readAllLines(out.resolve("draws.tsv")).get(1).split("\t", -1).length);
        assertTrue(Files.exists(out.resolve("grid.txt")));
    }

    /** calibrate on one tiny draw: the control (no list recognized at g = 0) holds, the sweep record has a row for the multiple, and calibrate.txt names the check. */
    @Test
    void aTinyCalibrateWritesItsSweepAndTheHeldOutCheck(@TempDir Path out) throws Exception {
        var text = ResonantListModes.calibrateRecord(out, 5, 2, new int[] {1}, new int[] {100}, new double[] {.25, 1}, 1, recall()).text();
        assertTrue(text.contains("held-out seeds"), text);
        assertEquals(4, Files.readAllLines(out.resolve("sweep.tsv")).size(), "a header, the g = 0 control row and a row for each multiple");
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
    void theB1StoreStepIsTheStoreStepAndIsInTheRecord() throws Exception {
        assertEquals(20_000, ResonantListModes.B1_STEPS);
        assertEquals(ListRecallStudy.STORE_STEPS, ResonantListModes.B1_STEPS);
        assertEquals("b1spu 20000", ResonantListModes.b1Config(ResonantListModes.B1_STEPS));
        Path out = tinyGrid();
        assertTrue(Files.readString(out.resolve("config.txt")).contains("b1spu " + SPU), Files.readString(out.resolve("config.txt")));
    }

    // ------------------------------------------------------------------ review fixes (lamina-uii.1.4.9 and .1.4.10, round 1)

    /** README "Criterion (b), on-list gradient": the on-list taps of a stored row are in the default row's order; off-list taps do not enter. */
    @Test
    void theOnListGradientIsTheDefaultRowsOrderOnTheListItems() {
        int[] list = {2, 3, 0};
        float[] def = {.145f, 1e-12f, .316f, .223f};
        assertTrue(ListRecallStudy.gradientHolds(new float[] {.455f, 1e-12f, .876f, .668f}, def, list), "the same order, taps 2 to 3 times larger");
        assertTrue(!ListRecallStudy.gradientHolds(new float[] {.9f, 1e-12f, .876f, .668f}, def, list), "item 0, the last of the list, stored above the first two");
        assertTrue(!ListRecallStudy.gradientHolds(new float[] {.455f, 1e-12f, .668f, .668f}, def, list), "a tie where the default row separates the items");
        assertTrue(ListRecallStudy.gradientHolds(new float[] {.455f, 5f, .876f, .668f}, def, list), "an off-list tap is not in the order");
    }

    /** b2's verdict reads the gradient: exact replay and no off-list tap are not enough when one list has the gradient reversed. */
    @Test
    void b2IsFalsifiedByAListWhoseGradientDiffersFromTheDefaultRow() {
        String head = "seed\tlist\tlength\tchunks\tabs_max\trel\tfirst\tpasses\tchange\toff\ton\theld_off\theld_on\tzero\toff_rel\toff_abs\titems\trows\tperformed\tgradient";
        String ok = "11\t0\t5\t1\t0\t0\t0\t9\t0\ttrue\ttrue\ttrue\ttrue\t0\t1e-12\t1e-12\t[1]\tr\t[]\ttrue";
        var good = ResonantListModes.readModulatory(List.of(head, ok, ok));
        assertTrue(good.holds(), good.toString());
        var bad = ResonantListModes.readModulatory(List.of(head, ok, ok.replaceFirst("true$", "false")));
        assertEquals(1, bad.gradient(), bad.toString());
        assertTrue(!bad.holds(), "one list with the gradient reversed falsifies b2: " + bad);
        assertTrue(!ResonantListModes.readModulatory(List.of(head, ok, ok.replace("\ttrue\ttrue\ttrue\ttrue\t0", "\ttrue\tfalse\ttrue\ttrue\t0"))).holds(), "one list that does not replay exactly");
        assertTrue(!ResonantListModes.readModulatory(List.of(head, ok, ok.replace("1e-12\t1e-12", "2e-2\t1e-12"))).holds(), "an off-list tap over 1e-2");
        assertTrue(!ResonantListModes.readModulatory(List.of(head)).holds(), "no list is not a pass");
    }

    /** An arm holds only with every list exact: 299 of 300 stops MET by the interval and is still a falsifier (README "Criterion (a), present"). */
    @Test
    void anArmHoldsOnlyWithEveryListExactAndNoMZeroOrUnlearnedCue() {
        var d299 = ListRecallStudy.decide(299, 100, 3, 3);
        assertEquals(MET, d299, "the interval alone would stop MET on 299 of 300");
        assertTrue(!ResonantListModes.armHolds(d299, 299, 300, 0, 0), "one miss: not held");
        assertTrue(ResonantListModes.armHolds(ListRecallStudy.decide(300, 100, 3, 3), 300, 300, 0, 0));
        assertTrue(!ResonantListModes.armHolds(MET, 300, 300, 1, 0), "an M = 0 cue that performed");
        assertTrue(!ResonantListModes.armHolds(MET, 300, 300, 0, 1), "an unlearned chunk that performed");
        assertTrue(!ResonantListModes.armHolds(UNDECIDED_AT_CAP, 300, 300, 0, 0), "the rule did not stop MET");
        assertTrue(!ResonantListModes.armHolds(MET, 0, 0, 0, 0), "no list is not a pass");
    }

    /** A rerun past block 1 judges each block on the rows up to that block, never on the later blocks a record already holds. */
    @Test
    void aLookReadsOnlyTheRowsUpToItsBlock(@TempDir Path out) throws Exception {
        var log = new ResonantListModes.DrawLog(out, "cfg", "seed\tx");
        for (int seed = 100; seed < 120; seed++) { // two blocks of 10 draws are already recorded
            log.append(seed, seed + "\tx");
        }
        List<Integer> seen = new java.util.ArrayList<>();
        ResonantListModes.blocks(out, log, 10, 3, 100, 1, seed -> seed + "\tx", (rows, block) -> {
            seen.add(rows.size());
            return new ResonantListModes.Look(CONTINUE, "block " + block);
        });
        assertEquals(List.of(10, 20, 30), seen, "rows seen at blocks 1, 2 and 3");
    }

    /** The slice holds through a bar's judge: a record of 3 blocks, rerun, gives block 1's look on block 1's rows (an exact count over the rows of 3 blocks would exceed the lists of block 1). */
    @Test
    void aRerunOfABarPastBlockOneLooksAtEachBlockOnItsOwnRows(@TempDir Path out) throws Exception {
        var r = recall();
        ResonantListModes.bar(out, "a1", 5, 2, 1, 3, 100, 1, r, GX, SPU, false);
        ResonantListModes.bar(out, "a1", 5, 2, 1, 3, 100, 1, r, GX, SPU, false);
        List<String> log = Files.readAllLines(out.resolve("study.log"));
        long block1 = log.stream().filter(l -> l.startsWith("block 1:")).count();
        assertEquals(2, block1, "block 1 was looked at in both runs");
        assertTrue(log.stream().filter(l -> l.startsWith("block 1:")).allMatch(l -> l.matches("block 1: \\d+ of 2 lists exact.*")), log.toString());
    }

    /** README "Criterion (c), controls": G's c must differ from C1's on some probe of the run, or (c-i) = 0 reads nothing. */
    @Test
    void aRunWhereGNeverDiffersFromC1IsT0() {
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireGDiffers(7, 0));
        ResonantListModes.requireGDiffers(7, 1);
        ResonantListModes.requireGDiffers(0, 0); // no probe was run: nothing to differ
    }

    /** The probe record carries C0 (loop open, gates off), reported only, and the count of pairs on which G differs from C1. */
    @Test
    void theProbeRecordCarriesConditionC0AndTheGDiffersFromC1Count() throws Exception {
        Path out = tinyProbe();
        if (probeFailure instanceof ControlFailure cf) {
            assertTrue(cf.getMessage().contains("never differs"), "only the C1 non-vacuity control may stop a tiny run: " + cf.getMessage());
        } else if (probeFailure != null) {
            throw probeFailure;
        }
        String header = Files.readAllLines(out.resolve("draws.tsv")).get(0);
        assertTrue(header.startsWith(ResonantListModes.PROBE_HEADER) && header.contains("transfer_c0\tg_differs_c1\t"), header);
        String line = Files.readString(out.resolve("study.log"));
        assertTrue(line.contains("C0 transfers") && line.contains("differs from C1's"), line);
    }

    /** A tie in the sweep goes to the smaller gain, whatever the order the multiples are given in. */
    @Test
    void aTieInTheSweepGoesToTheSmallerGain() {
        assertEquals(.2, ResonantListModes.chooseGain(new double[] {.1, .2, .4}, new int[] {5, 7, 7}), 0.0, "the smaller of the two gains with 7");
        assertEquals(.2, ResonantListModes.chooseGain(new double[] {.4, .2, .1}, new int[] {7, 7, 5}), 0.0, "descending multiples: still the smaller");
        assertEquals(.4, ResonantListModes.chooseGain(new double[] {.1, .2, .4}, new int[] {5, 7, 8}), 0.0, "a strictly larger count wins");
    }

    /** README "g_X held-out check": at least half of what x recognizes; none recognized by x is T0, not a pass. */
    @Test
    void theHeldOutCheckIsAtLeastHalfOfXAndRefusesWhenXRecognizesNone() {
        assertTrue(ResonantListModes.heldOutPasses(5, 10), "exactly half passes");
        assertTrue(!ResonantListModes.heldOutPasses(4, 10), "under half fails");
        assertTrue(ResonantListModes.heldOutPasses(9, 10));
        assertThrows(ControlFailure.class, () -> ResonantListModes.heldOutPasses(0, 0), "x recognizes nothing: vacuous");
    }

    /** Arm a1 makes no b1 rows: its b1 columns say so (NA), they are not zero, and its look does not report them. */
    @Test
    void anA1RowMarksTheB1ColumnsNotApplicable(@TempDir Path out) throws Exception {
        ResonantListModes.bar(out, "a1", 5, 2, 1, 1, 100, 1, recall(), GX, SPU, false);
        String[] row = Files.readAllLines(out.resolve("draws.tsv")).get(1).split("\t", -1);
        int cols = ResonantListModes.BAR_HEADER.split("\t").length;
        for (int q = cols; q < row.length; q++) {
            assertEquals("NA", row[q], "column " + q);
        }
        assertTrue(!Files.readString(out.resolve("study.log")).contains("b1 rows"), Files.readString(out.resolve("study.log")));
    }

    /** The bar's look on synthetic rows (10 draws of 10 lists, all exact, one look): the columns it reads are the ones the record writes, and each count has its effect. */
    @Test
    void theBarLookReadsTheRecordsColumnsAndEachCountHasItsEffect() throws Exception {
        for (String arm : new String[] {"a1", "a2"}) {
            java.util.function.Function<String[], ResonantListModes.BarVerdict> look = over -> {
                var last = new java.util.concurrent.atomic.AtomicReference<ResonantListModes.BarVerdict>();
                var judge = ResonantListModes.barJudge(arm, 10, 100, 1, last);
                java.util.List<String[]> rows = new java.util.ArrayList<>();
                for (int d = 0; d < 10; d++) {
                    String[] c = ("%d\t10\t3\ttrue\t10\t10\t10\t10\t0\t0\t-\t" + (arm.equals("a1") ? ResonantListModes.B1_NA.substring(1) : "9\t0\t0\t0\t[0]\t[0]\t[1]\t0\t0\t0\t0\t0\t0\t0")).formatted(100 + d).split("\t", -1);
                    if (d == 0) {
                        for (int q = 0; q < over.length; q += 2) {
                            c[Integer.parseInt(over[q])] = over[q + 1];
                        }
                    }
                    rows.add(c);
                }
                try {
                    judge.judge(rows, 1);
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
                return last.get();
            };
            var clean = look.apply(new String[0]);
            assertTrue(clean.held(), arm + ": " + clean);
            assertEquals(arm.equals("a2"), clean.b1Holds(), arm + ": b1 holds only on a2: " + clean);
            assertTrue(!look.apply(new String[] {"6", "9"}).held(), arm + ": a miss (exact 9 of 10 in one draw)");
            assertTrue(!look.apply(new String[] {"8", "1"}).held(), arm + ": an M = 0 cue performed");
            assertTrue(!look.apply(new String[] {"9", "1"}).held(), arm + ": an unlearned chunk performed");
            if (arm.equals("a2")) {
                var offList = look.apply(new String[] {"13", "1"});
                assertTrue(offList.held() && !offList.b1Holds(), "an off-list tap over 1e-2 in a stored row: the arm still holds, b (b1) does not: " + offList);
                var gradient = look.apply(new String[] {"14", "1"});
                assertTrue(gradient.held() && !gradient.b1Holds(), "a list whose on-list gradient differs from the default row's: " + gradient);
                assertTrue(gradient.text().contains("lists whose on-list gradient differs from the default row's 1"), gradient.text());
            }
        }
    }

    /** The probe's look on synthetic rows: pairs passed and G never differs from C1 is T0, written to the log first; C0 is reported. */
    @Test
    void theProbeLookRefusesAnRunWhereGNeverDiffersFromC1(@TempDir Path out) throws Exception {
        String row = "%d\t10\t0\t0\t10\t10\t10\t0\t0\t10\t0\t0\t0\t0\t\t3\t%d";
        var judge = ResonantListModes.probeJudge(out, 10, 1, 1, 8);
        java.util.List<String[]> same = java.util.Collections.singletonList(row.formatted(200, 0).split("\t", -1));
        var e = assertThrows(ControlFailure.class, () -> judge.judge(same, 1));
        assertTrue(e.getMessage().contains("never differs"), e.getMessage());
        assertTrue(Files.readString(out.resolve("study.log")).contains("T0"), "the look is logged before the refusal");
        var look = judge.judge(java.util.Collections.singletonList(row.formatted(200, 4).split("\t", -1)), 1);
        assertTrue(look.text().contains("C0 transfers 3 (reported only)") && look.text().contains("differs from C1's 4"), look.text());
    }

    /** A tiny a2 draw's b1 columns are the ones recomputed here from the b1 store and RDR-102's default rows. */
    @Test
    void theB1ColumnsOfAnA2RowAreTheGradientAndTapDifferenceOfItsStoredRows() {
        var r = recall();
        String[] row = ResonantListModes.barRow(100, "a2", 5, 2, r, GX, SPU, true).split("\t", -1);
        int cols = ResonantListModes.BAR_HEADER.split("\t").length;
        var ls = ResonantListStudy.listsOfRun3(5, 2, 100);
        var t = ListRecallStudy.train(5, 100, ls);
        var b1 = ResonantListModes.b1Store(t, r, GX, SPU, new java.util.ArrayList<>());
        var def = ListRecallStudy.learnStore(t, ListRecallStudy::window, com.hellblazer.lamina.cortical.listparse.ListParseParams.published(), null, null);
        int failed = 0;
        double[] ratio = new double[2];
        for (int i = 0; i < 2; i++) {
            boolean ok = true;
            for (int j : t.committed()[i]) {
                ok &= ListRecallStudy.gradientHolds(b1.row(j), def.row(j), ls[i]);
                float tb = 0, td = 0;
                for (int q = 0; q < 5; q++) {
                    tb = Math.max(tb, b1.row(j)[q]);
                    td = Math.max(td, def.row(j)[q]);
                }
                ratio[i] = Math.max(ratio[i], (double) tb / td);
            }
            failed += ok ? 0 : 1;
        }
        assertEquals(failed, Integer.parseInt(row[cols + 3]), "lists whose gradient fails: " + String.join(" ", row));
        String[] ratios = row[cols + 6].replace("[", "").replace("]", "").split(",");
        for (int i = 0; i < 2; i++) {
            if (t.committed()[i].length > 0) {
                assertEquals(ratio[i], Double.parseDouble(ratios[i]), 1e-3 * ratio[i], "list " + i + " top ratio");
            } else {
                assertEquals("-", ratios[i]);
            }
        }
    }

    /** A stored row with the order of the list's taps reversed fails the gradient of its list, and the columns carry the tap difference and the ratio of the largest taps. */
    @Test
    void theB1ColumnsCountAListWhoseStoredRowReversesTheDefaultsOrder() {
        int[][] lists = {{2, 3, 0}, {1, 4}, {0}};
        int[][] committed = {{0}, {1}, {}}; // list 2 has no committed chunk
        float[][] def = {{.145f, 0f, .316f, .223f, 0f}, {0f, .5f, 0f, 0f, .2f}};
        float[][] ok = {{.3f, 0f, .8f, .6f, 0f}, {0f, 1f, 0f, 0f, .4f}};
        float[][] reversed = {{.9f, 0f, .3f, .6f, 0f}, {0f, 1f, 0f, 0f, .4f}};
        String good = ResonantListModes.b1Columns(3, 5, lists, committed, j -> ok[j], j -> def[j]);
        String bad = ResonantListModes.b1Columns(3, 5, lists, committed, j -> reversed[j], j -> def[j]);
        String[] g = good.substring(1).split("\t"), b = bad.substring(1).split("\t");
        assertEquals("0", g[0]);
        assertEquals("1", b[0], "list 0 stores item 0 above items 2 and 3: " + bad);
        assertTrue(g[1].endsWith(",-]") && g[2].endsWith(",-]") && g[3].endsWith(",-]"), "a list with no committed chunk shows -: " + good);
        // list 1: the stored row is twice the default row, so the difference is .5 (the largest tap), which is 1.0 of the default's largest tap, and the ratio of largest taps is 2
        assertEquals(.5, Double.parseDouble(g[1].replace("[", "").replace("]", "").split(",")[1]), 1e-6);
        assertEquals(1.0, Double.parseDouble(g[2].replace("[", "").replace("]", "").split(",")[1]), 1e-6);
        assertEquals(2.0, Double.parseDouble(g[3].replace("[", "").replace("]", "").split(",")[1]), 1e-6);
    }

    // ------------------------------------------------------------------ lamina-usq: the pairs of the d_in and d_late calibration are spike C's

    /**
     * README "Readings fixed after acceptance" (the prefix pairs of the d_in and d_late calibration): the prefix pairs of probe-grid on seeds 11 to 18 are those of {@code TransferSpike.pairs} (seed * 1,000,003 + 12,345),
     * pair for pair; the pairs of criterion (c) on seeds 200 and on keep the hashed stream. The foil is drawn last from the same stream on both, one draw per pair.
     */
    @Test
    void theCalibrationPairsAreSpikeCsAndCriterionCsAreTheHashedOnes() {
        boolean differs = false;
        for (int seed : ResonantListModes.CALIBRATION_SEEDS) {
            var d = ResonantListModes.pairsOf(true, 6, 5, seed);
            assertTrue(java.util.Arrays.deepEquals(com.hellblazer.lamina.cortical.kg14.spike.TransferSpike.pairs(6, seed), d.lists()), "seed " + seed + ": spike C's ten lists");
            differs |= !java.util.Arrays.deepEquals(ResonantListStudy.prefixPairs(6, 5, seed).lists(), d.lists());
            for (int k = 0; k < 5; k++) {
                assertTrue(java.util.Arrays.equals(d.lists()[2 * k], d.prefixes()[k]), "P_k is the list before L_k");
                assertTrue(java.util.Arrays.equals(d.prefixes()[k], java.util.Arrays.copyOf(d.lists()[2 * k + 1], d.prefixes()[k].length)), "L_k is P_k followed by one item");
            }
            // the foil: drawn last on spike C's stream, one nextDouble per pair, over the items eligible by the item-set test
            var rng = new java.util.SplittableRandom(seed * 1_000_003L + 12_345L);
            com.hellblazer.lamina.cortical.kg14.spike.TransferSpike.pairs(6, 5, rng);
            for (int k = 0; k < 5; k++) {
                double u = rng.nextDouble();
                int[] eligible = ResonantListStudy.eligibleFoils(6, d.prefixes()[k], d.lists());
                assertEquals(eligible.length == 0 ? -1 : eligible[(int) (u * eligible.length)], d.foils()[k], "seed " + seed + " foil of pair " + k);
            }
        }
        assertTrue(differs, "the hashed draw gives other lists on some calibration seed");
        for (int seed : new int[] {200, 201}) {
            var d = ResonantListModes.pairsOf(false, 6, 5, seed);
            var h = ResonantListStudy.prefixPairs(6, 5, seed);
            assertTrue(java.util.Arrays.deepEquals(h.lists(), d.lists()) && java.util.Arrays.equals(h.foils(), d.foils()), "seed " + seed + " keeps the hashed pairs and foils");
        }
    }

    /** probe-grid's record names its pair stream, so a record made on the hashed pairs is not resumed. */
    @Test
    void theProbeGridConfigNamesTheSpikeCPairStream() throws Exception {
        Path out = tinyGrid();
        assertTrue(Files.readString(out.resolve("config.txt")).contains("pairs-stream spikeC"), Files.readString(out.resolve("config.txt")));
        String[] row = Files.readAllLines(out.resolve("draws.tsv")).get(1).split("\t", -1);
        assertEquals(java.util.Arrays.deepToString(ResonantListStudy.spikeCPairs(5, 2, 1).lists()), row[java.util.Arrays.asList(Files.readAllLines(out.resolve("draws.tsv")).get(0).split("\t")).indexOf("lists")], "probe-grid draws spike C's pairs on a calibration seed");
    }

    // ------------------------------------------------------------------ lamina-gxc: the settled chunk and the first crossing, side by side

    /** The sweep reports both readings for X and for STORE 2's x, and the held-out check reads x the way X is read: the settled chunk, not the first crossing that train counts. */
    @Test
    void calibrateReadsXAndXSettledAndByFirstCrossingAndChecksTheHeldOutOnTheSettledReading(@TempDir Path out) throws Exception {
        var text = ResonantListModes.calibrateRecord(out, 6, 3, new int[] {1}, new int[] {13}, new double[] {.25, 1}, 1, recall()).text();
        var t = ListRecallStudy.train(6, 13, ResonantListModes.calibrationLists(6, 3, 13));
        int[] x = ResonantListModes.xRecognized(t);
        assertEquals(com.hellblazer.lamina.cortical.listparse.spike.XAmplitudeSpike.settledBaseline(t)[1], x[0], "x settled is spike D's settled baseline");
        assertEquals(java.util.stream.IntStream.range(0, 3).map(i -> t.recognized()[i] ? 1 : 0).sum(), x[1], "x first crossing is what train counts");
        assertEquals(2, x[0], "on this draw (6 items, 3 lists, seed 13) x settles on 2 lists and crosses on 3: the two readings differ");
        assertEquals(3, x[1]);
        assertTrue(text.contains(x[0] + " through x settled (" + x[1] + " first crossing)"), text);
        String[] header = Files.readAllLines(out.resolve("sweep.tsv")).get(0).split("\t");
        assertEquals("recognized_settled", header[2]);
        assertEquals("recognized_first_crossing", header[3]);
        String[] held = Files.readAllLines(out.resolve("heldout.tsv")).get(1).split("\t");
        assertEquals(x[0], Integer.parseInt(held[4]), "heldout.tsv: x settled");
        assertEquals(x[1], Integer.parseInt(held[5]), "heldout.tsv: x first crossing");
        assertTrue(Files.readAllLines(out.resolve("x.tsv")).stream().anyMatch(l -> l.startsWith("sweep\t1\t")), "x.tsv has the sweep draws");
    }

    /** The held-out check reads the settled counts: X at 1 of x's 2 passes by settled (half of 2), and fails against x's 3 first crossings. */
    @Test
    void theHeldOutCheckComparesTheSettledCounts() {
        assertTrue(ResonantListModes.heldPass(new int[] {1, 3}, new int[] {2, 3}));
        assertTrue(!ResonantListModes.heldPass(new int[] {1, 3}, new int[] {4, 1}), "1 of x's 4 settled is under half, whatever the first crossings say");
    }

    /** X, read both ways on one run: the settled count never exceeds the lists, and a list counted settled has crossed. */
    @Test
    void recognizedReadsTheSettledChunkAndTheFirstCrossingOfOneRun() {
        var t = ListRecallStudy.train(5, 1, ResonantListModes.calibrationLists(5, 2, 1));
        int[] strong = ResonantListModes.recognized(t, new com.hellblazer.lamina.cortical.listparse.ResonantList(recall(), 10f, new com.hellblazer.lamina.cortical.listparse.ResonantList.Options(true, com.hellblazer.lamina.cortical.kg14.Kg14Gates.OFF, false)), SPU);
        int[] zero = ResonantListModes.recognized(t, new com.hellblazer.lamina.cortical.listparse.ResonantList(recall(), 0f, new com.hellblazer.lamina.cortical.listparse.ResonantList.Options(true, com.hellblazer.lamina.cortical.kg14.Kg14Gates.OFF, false)), SPU);
        assertArrayEquals(new int[] {0, 0}, zero, "no gain, no recognition by either reading");
        assertTrue(strong[0] >= 0 && strong[0] <= 2 && strong[1] >= 0 && strong[1] <= 2, "counts are of two lists: " + java.util.Arrays.toString(strong));
    }

    // ------------------------------------------------------------------ lamina-uii.1.5.7: C1 and C0 over the grid, reported only (README, lamina-5ih)

    private static String gridRowOf(String seed, int drawn, int misses, int out, int passed, int[] g, int[] c1, int[] c0, String fates) {
        StringBuilder b = new StringBuilder(seed + "\t" + drawn + "\t" + misses + "\t" + out + "\t" + passed);
        for (int[] arm : new int[][] {g, c1, c0}) {
            for (int v : arm) {
                b.append('\t').append(v);
            }
        }
        return b.append("\t[[0]]\t").append(fates).toString();
    }

    /** The grid's header has G's, C1's and C0's transfer columns over the grid, then the lists and the fate of each pair with its prefix length. */
    @Test
    void theGridRecordHasConditionsC1AndC0BesideG() {
        String[] h = ResonantListModes.gridHeader().split("\t");
        int n = ResonantListModes.GRID.length;
        assertEquals(5 + 3 * n + 2, h.length);
        assertEquals("transfer_d0.0", h[5]);
        assertEquals("c1_transfer_d0.0", h[5 + n]);
        assertEquals("c0_transfer_d0.0", h[5 + 2 * n]);
        assertEquals("lists", h[5 + 3 * n]);
        assertEquals("pair_fates", h[5 + 3 * n + 1]);
    }

    /**
     * The report gives each delay's G, C1 and C0 transfers over the scored pairs, and chooses d_in and d_late from G alone: here C1 reaches 95% at delay 0 and
     * G never does, so there is no d_in. The screen is split by prefix length (spike C's 12/16, 8/13, 9/11 for 2, 3, 4).
     */
    @Test
    void theGridReportChoosesDInFromGAloneAndSplitsTheScreenByPrefixLength() {
        int n = ResonantListModes.GRID.length;
        int[] none = new int[n], all = new int[n];
        java.util.Arrays.fill(all, 4);
        int[] some = new int[n];
        java.util.Arrays.fill(some, 2);
        var rows = java.util.Collections.singletonList(gridRowOf("11", 5, 1, 1, 3, none, all, some, "2:P 3:P 4:S 2:M 3:P").split("\t", -1));
        String text = ResonantListModes.gridReport(rows);
        assertTrue(text.contains("delay 0.0: transfer G 0, C1 4, C0 2 of 4 scored"), text);
        assertTrue(text.contains("no d_in"), "d_in is chosen from G alone: " + text);
        assertTrue(text.contains("|P| = 2: 1 of 2 drawn passed") && text.contains("|P| = 3: 2 of 2 drawn passed") && text.contains("|P| = 4: 0 of 1 drawn passed"), text);
        int[] g = new int[n];
        java.util.Arrays.fill(g, 4);
        String withD = ResonantListModes.gridReport(java.util.Collections.singletonList(gridRowOf("11", 5, 1, 1, 3, g, none, none, "2:P 3:P 4:S 2:M 3:P").split("\t", -1)));
        assertTrue(withD.contains("d_in 0.0"), withD);
    }

    /** probe-grid on one tiny draw runs G, C1 and C0 over the grid and says so. */
    @Test
    void aTinyProbeGridReportsC1AndC0BesideG() throws Exception {
        Path out = tinyGrid();
        var text = tinyGridText();
        assertTrue(text.contains("transfer G ") && text.contains(", C1 ") && text.contains(", C0 "), text);
        assertEquals(ResonantListModes.gridHeaderFull().split("\t").length, Files.readAllLines(out.resolve("draws.tsv")).get(1).split("\t", -1).length);
    }

    /** The grid runs G, C1 and C0 in that column order, each on its own options (C0 is the open loop, the RDR-102 field). */
    @Test
    void theGridRunsConditionsGC1AndC0() {
        assertEquals(ResonantListModes.G, ResonantListModes.GRID_ARMS[0]);
        assertEquals(ResonantListModes.C1, ResonantListModes.GRID_ARMS[1]);
        assertEquals(com.hellblazer.lamina.cortical.listparse.ResonantList.Options.OPEN, ResonantListModes.GRID_ARMS[2]);
        assertTrue(!ResonantListModes.G.equals(ResonantListModes.C1) && !ResonantListModes.C1.equals(ResonantListModes.GRID_ARMS[2]));
    }

    // ------------------------------------------------------------------ lamina-tud: the strict reading on the grid

    private static final int[] P0 = {0}, L0 = {1};

    private static float[] vec(float p, float l, float o) { return new float[] {p, l, o}; }

    private static ResonantListStrict.PairRun gRun(int pair, String cond, double delay, boolean earlyP, boolean finalL) {
        var early = ResonantListStudy.Snap.of(earlyP ? vec(.8f, .1f, 0f) : vec(.1f, .1f, 0f), P0, L0);
        var readout = ResonantListStudy.Snap.of(finalL ? vec(.1f, .8f, 0f) : vec(.8f, .1f, 0f), P0, L0);
        return new ResonantListStrict.PairRun(11, pair, cond, delay, early, readout, new int[] {2, 1});
    }

    private static String strictRow(int[] legacyG, java.util.List<ResonantListStrict.PairRun> runs, int misses, int passed) {
        int n = ResonantListModes.GRID.length;
        StringBuilder b = new StringBuilder(gridRowOf("11", 5, misses, 5 - misses - passed, passed, legacyG, new int[n], new int[n], "2:P 3:P 4:P 2:M 3:S"));
        for (int i = 0; i < 6 * n; i++) {
            b.append("\t0");
        }
        var all = new java.util.ArrayList<>(runs);
        while (all.size() < passed * ResonantListStrict.ALL.length * n) {
            all.add(gRun(99, "G", 1000.0, false, false)); // a record at no grid delay: it makes the row complete and is read by no count
        }
        return b.append('\t').append(ResonantListStrict.encodeAll(all)).toString();
    }

    private static java.util.List<ResonantListStrict.PairRun> scenario() {
        java.util.List<ResonantListStrict.PairRun> runs = new java.util.ArrayList<>();
        int[] finalLs = {3, 3, 3, 3, 1, 0, 0, 0};
        for (int q = 0; q < ResonantListModes.GRID.length; q++) {
            double d = ResonantListModes.GRID[q];
            for (int k = 0; k < 3; k++) {
                boolean earlyP = q <= 3, finalL = k < finalLs[q];
                runs.add(gRun(k, "G", d, earlyP, finalL));
                runs.add(gRun(k, "C1", d, true, false));               // C1 keeps P: captured, never released
                runs.add(gRun(k, "C0", d, true, true));
                runs.add(gRun(k, "SELF", d, k == 0, k == 0));
                runs.add(gRun(k, "NORB", d, false, false));
            }
        }
        return runs;
    }

    /** The full header is the legacy header, the strict transfers of five conditions over the grid, G's late measure over the grid, then the detail. */
    @Test
    void theGridRecordHasTheStrictColumnsAfterTheLegacyOnes() {
        int n = ResonantListModes.GRID.length;
        String[] h = ResonantListModes.gridHeaderFull().split("\t"), legacy = ResonantListModes.gridHeader().split("\t");
        assertEquals(legacy.length + 6 * n + 1, h.length);
        assertArrayEquals(legacy, java.util.Arrays.copyOf(h, legacy.length), "the legacy columns come first and unchanged");
        assertEquals("s_G_transfer_d0.0", h[legacy.length]);
        assertEquals("s_C1_transfer_d0.0", h[legacy.length + n]);
        assertEquals("s_NORB_transfer_d0.0", h[legacy.length + 4 * n]);
        assertEquals("s_G_final_L_d0.0", h[legacy.length + 5 * n]);
        assertEquals("detail", h[h.length - 1]);
    }

    /** The strict report reads d_in and d_late from G's strict counts alone, says whether they agree with the legacy ones, and tabulates switches, capture and the late table. */
    @Test
    void theStrictGridReportDecidesFromGAndSaysWhetherTheLegacyDelaysAgree() {
        int n = ResonantListModes.GRID.length;
        var rows = java.util.Collections.singletonList(strictRow(new int[] {3, 3, 3, 3, 3, 3, 0, 0}, scenario(), 0, 3).split("\t", -1));
        String t = ResonantListModes.gridReportStrict(rows);
        assertTrue(t.contains("delay 0.0: strict transfer G 3, C1 0, C0 3, self-only 1, read-back removed 0 of 3 scored; L strictly leads at readout under G in 3 of 3 scored"), t);
        assertTrue(t.contains("delay 4.0: strict transfer G 0, C1 0, C0 3, self-only 1, read-back removed 0 of 3 scored; L strictly leads at readout under G in 1 of 3 scored"), t);
        assertTrue(t.contains("d_in (strict) 0.0, d_late (strict) 8.0"), t);
        assertTrue(t.contains("legacy d_in 0.0, d_late 16.0"), t);
        assertTrue(t.contains("DIFFER"), t);
        assertTrue(t.contains("delay 0.0: pairs switching from G (gained, lost); C1 +0 -3; C0 +0 -0; SELF +0 -2; NORB +0 -3"), t);
        assertTrue(t.contains("C1 early-P by final-L: both 0, P only 3, L only 0, neither 0 (G: 3, 0, 0, 0)"), t);
        assertTrue(t.contains("G only, at delay 8.0, onset class by readout class (3 pairs run)"), t);
        var agree = ResonantListModes.gridReportStrict(java.util.Collections.singletonList(strictRow(new int[] {3, 3, 3, 3, 3, 0, 0, 0}, scenario(), 0, 3).split("\t", -1)));
        assertTrue(agree.contains("the strict and legacy delays agree"), agree);
    }

    /** d_in and d_late are G's: a condition that transfers everywhere does not make a d_in. */
    @Test
    void theStrictDInIgnoresTheOtherConditions() {
        java.util.List<ResonantListStrict.PairRun> runs = new java.util.ArrayList<>();
        for (double d : ResonantListModes.GRID) {
            for (int k = 0; k < 3; k++) {
                runs.add(gRun(k, "G", d, false, false));
                runs.add(gRun(k, "C1", d, true, true));
                runs.add(gRun(k, "C0", d, true, true));
            }
        }
        String t = ResonantListModes.gridReportStrict(java.util.Collections.singletonList(strictRow(new int[8], runs, 0, 3).split("\t", -1)));
        assertTrue(t.contains("no d_in (strict)"), t);
    }

    /** No d_late in the grid is said as that, apart from a zero count at a d_late. */
    @Test
    void aGridWhereLNeverLosesHasNoStrictDLate() {
        java.util.List<ResonantListStrict.PairRun> runs = new java.util.ArrayList<>();
        for (double d : ResonantListModes.GRID) {
            for (int k = 0; k < 3; k++) {
                runs.add(gRun(k, "G", d, true, true));
            }
        }
        String t = ResonantListModes.gridReportStrict(java.util.Collections.singletonList(strictRow(new int[] {3, 3, 3, 3, 3, 3, 3, 3}, runs, 0, 3).split("\t", -1)));
        assertTrue(t.contains("d_in (strict) 0.0, no d_late in the grid (strict)"), t);
    }

    /** The grid's row on a tiny draw: the legacy columns are what the tie-counting probes read, the strict columns are the counts of the per-pair records. */
    @Test
    void aGridRowsLegacyColumnsAreTheTieCountingProbesAndItsStrictColumnsCountItsRecords() {
        var r = recall();
        var p = tinyPairs();
        String[] row = tinyGridRow().split("\t", -1);
        int n = ResonantListModes.GRID.length, legacy = ResonantListModes.gridHeader().split("\t").length;
        assertEquals(ResonantListModes.gridHeaderFull().split("\t").length, row.length);
        var arms = new ResonantList[] {new ResonantList(r, GX, ResonantListModes.G), new ResonantList(r, GX, ResonantListModes.C1), new ResonantList(r, 0f, ResonantList.Options.OPEN)};
        for (int a = 0; a < 3; a++) {
            for (int q = 0; q < n; q++) {
                int t = 0;
                for (int k = 0; k < p.fates().length; k++) {
                    if (p.fates()[k] != ResonantListStudy.Fate.PASSED) {
                        continue;
                    }
                    var pr = arms[a].probe(p.t().frozen(), p.rows(), p.draw().prefixes()[k], p.finalItem(k), ResonantListModes.GRID[q], p.spu());
                    t += ResonantListStudy.leads(pr.atOnset().c(), p.chunksOfP(k)) && ResonantListStudy.leads(pr.atReadout().c(), p.chunksOfL(k)) ? 1 : 0;
                }
                assertEquals(t, Integer.parseInt(row[5 + a * n + q]), "legacy arm " + a + " delay " + ResonantListModes.GRID[q]);
            }
        }
        var runs = ResonantListStrict.decodeAll(row[row.length - 1]);
        int passed = Integer.parseInt(row[4]);
        assertEquals(passed * n * ResonantListStrict.ALL.length, runs.size(), "every passed pair is run under five conditions and three controls at every delay");
        for (int c = 0; c < ResonantListStrict.CONDS.length; c++) {
            for (int q = 0; q < n; q++) {
                assertEquals(ResonantListStrict.transfers(runs, ResonantListStrict.CONDS[c], ResonantListModes.GRID[q]), Integer.parseInt(row[legacy + c * n + q]), "strict " + ResonantListStrict.CONDS[c] + " delay " + q);
            }
        }
        for (int q = 0; q < n; q++) {
            assertEquals(ResonantListStrict.finalL(runs, "G", ResonantListModes.GRID[q]), Integer.parseInt(row[legacy + 5 * n + q]));
        }
        // each record is the named condition's own probe of that pair at that delay: snapshots and motor order
        var g = arms[0];
        var explicit = new ResonantList[] {g, arms[1], arms[2], g.withReadBackGate(1f), g.withReadBackGate(0f)};
        int k = java.util.stream.IntStream.range(0, p.fates().length).filter(i -> p.fates()[i] == ResonantListStudy.Fate.PASSED).findFirst().orElse(-1);
        assertTrue(k >= 0, "the tiny draw (seed 13, 5 lists, 2 pairs) has a pair that passed the screen; with none this test would check nothing");
        for (int a = 0; a < 5; a++) {
            var pp = explicit[a].probePerformed(p.t().frozen(), p.rows(), p.draw().prefixes()[k], p.finalItem(k), 1, p.spu());
            var want = ResonantListModes.pairRun(p, k, ResonantListStrict.CONDS[a], 1, pp);
            var got = ResonantListStrict.at(runs, ResonantListStrict.CONDS[a], 1).stream().filter(x -> x.pair() == want.pair()).findFirst().orElseThrow();
            assertEquals(want.onset(), got.onset(), ResonantListStrict.CONDS[a] + " onset");
            assertEquals(want.readout(), got.readout(), ResonantListStrict.CONDS[a] + " readout");
            assertArrayEquals(want.performed(), got.performed(), ResonantListStrict.CONDS[a] + " motor order");
        }
    }

    /** The five conditions are G, C1, C0 and G with the read-back's gate forced to 1 and to 0: they read differently from G on a tiny draw's probes. */
    @Test
    void theFiveConditionsAreDistinctAndOrdered() {
        var r = recall();
        var c = ResonantListModes.conditions(r, GX);
        assertEquals(5, c.length);
        assertEquals(5, ResonantListStrict.CONDS.length);
        assertEquals("G", ResonantListStrict.CONDS[0]);
        assertEquals("SELF", ResonantListStrict.CONDS[3]);
        assertEquals("NORB", ResonantListStrict.CONDS[4]);
        var p = tinyPairs();
        int k = java.util.stream.IntStream.range(0, p.fates().length).filter(i -> p.fates()[i] == ResonantListStudy.Fate.PASSED).findFirst().orElse(-1);
        assertTrue(k >= 0, "the tiny draw (seed 13, 5 lists, 2 pairs) has a pair that passed the screen; with none this test would check nothing");
        float[][] read = new float[5][];
        for (int a = 0; a < 5; a++) {
            read[a] = c[a].probe(p.t().frozen(), p.rows(), p.draw().prefixes()[k], p.finalItem(k), 1, p.spu()).atReadout().c();
        }
        assertTrue(!java.util.Arrays.equals(read[0], read[4]), "removing the read-back changes the readout under G");
        assertTrue(!java.util.Arrays.equals(read[0], read[2]), "G differs from C0");
        var g = new ResonantList(r, GX, ResonantListModes.G);
        var explicit = new ResonantList[] {g, new ResonantList(r, GX, ResonantListModes.C1), new ResonantList(r, 0f, ResonantList.Options.OPEN), g.withReadBackGate(1f), g.withReadBackGate(0f)};
        for (int a = 0; a < 5; a++) {
            assertArrayEquals(explicit[a].probe(p.t().frozen(), p.rows(), p.draw().prefixes()[k], p.finalItem(k), 1, p.spu()).atReadout().c(), read[a], 0f, "condition " + ResonantListStrict.CONDS[a]);
        }
    }

    /** probe-grid on one tiny draw writes pairs.tsv, one line per pair, condition and delay, and the strict reading beside the legacy one. */
    @Test
    void aTinyProbeGridWritesThePerPairRecordAndTheStrictReading() throws Exception {
        Path out = tinyGrid();
        var text = tinyGridText();
        assertTrue(text.contains("strict reading (decides d_in, d_late and criterion (c)"), text);
        var lines = Files.readAllLines(out.resolve("pairs.tsv"));
        assertEquals(ResonantListStrict.PairRun.TSV_HEADER, lines.get(0));
        String[] draw = Files.readAllLines(out.resolve("draws.tsv")).get(1).split("\t", -1);
        assertEquals(1 + Integer.parseInt(draw[4]) * ResonantListStrict.ALL.length * ResonantListModes.GRID.length, lines.size());
        for (String l : lines.subList(1, lines.size())) {
            assertEquals(ResonantListStrict.PairRun.TSV_HEADER.split("\t").length, l.split("\t", -1).length);
        }
    }

    // ------------------------------------------------------------------ lamina-tud: the scored run under both readings

    private static final int[] PP = {0}, LL = {1};

    /** The per-pair records a row of {@code passed} pairs holds: five conditions and three controls at d_in and, with a late run, G at d_late. */
    private static String detailOf(int passed, boolean late) {
        var snap = ResonantListStudy.Snap.of(new float[] {.1f, .1f, 0f}, PP, LL);
        var runs = new java.util.ArrayList<ResonantListStrict.PairRun>();
        for (int k = 0; k < passed; k++) {
            for (String c : ResonantListStrict.ALL) {
                runs.add(new ResonantListStrict.PairRun(200, k, c, 1.0, snap, snap, new int[] {0}));
            }
            if (late) {
                runs.add(new ResonantListStrict.PairRun(200, k, "G", 8.0, snap, snap, new int[] {0}));
            }
        }
        return passed == 0 ? "-" : ResonantListStrict.encodeAll(runs);
    }

    /** A probe row: the legacy columns (transfer {@code lt} among them), then the strict ones (transfer {@code st}, C1 {@code sc1}, final-L at d_late {@code civ}); every passed pair has a foil run. */
    private static String probeRowOf(int seed, int drawn, int misses, int screened, int passed, int lt, int st, int sc1, int civ, int run, String legacyDelays) {
        return probeRowOf(seed, drawn, misses, screened, passed, lt, st, sc1, civ, run, legacyDelays, passed, 0);
    }

    /** The same with {@code foilRuns} foil runs and {@code noFoil} pairs without an eligible foil (they sum to the passed pairs). */
    private static String probeRowOf(int seed, int drawn, int misses, int screened, int passed, int lt, int st, int sc1, int civ, int run, String legacyDelays, int foilRuns, int noFoil) {
        String legacy = String.join("\t", Integer.toString(seed), Integer.toString(drawn), Integer.toString(misses), Integer.toString(screened), Integer.toString(passed), "0", Integer.toString(lt), "0", "0",
                                    Integer.toString(foilRuns), Integer.toString(noFoil), "0", "0", Integer.toString(Math.max(civ, 0)), "-", "0", Integer.toString(passed));
        String strict = String.join("\t", "0", Integer.toString(st), Integer.toString(sc1), "0", "0", "0", "0", Integer.toString(foilRuns), Integer.toString(noFoil), "0", "0", Integer.toString(passed),
                                    civ < 0 ? "NA" : Integer.toString(civ), Integer.toString(passed), Integer.toString(run), legacyDelays, detailOf(passed, civ >= 0));
        return legacy + "\t" + strict;
    }

    static final int N = 500;

    private static ListRecallStudy.Decision judged(Path out, double sLate, double lIn, int lt, int st, int sc1, int civ, int run, String[] text) throws Exception {
        var judge = ResonantListModes.probeJudgeBoth(out, N, 1, 1, 1.0, sLate, lIn, 8.0);
        var look = judge.judge(java.util.Collections.singletonList(probeRowOf(200, N, 0, 0, N, lt, st, sc1, civ, run, "same").split("\t", -1)), 1);
        text[0] = look.text();
        return look.decision();
    }

    /** The strict transfers decide: the declared reading says MET on its tie-counted transfers and the strict reading, with none, says NOT MET and T4; the declared look is beside it. */
    @Test
    void theStrictTransfersDecideTheScoredRunAndTheLegacyLookIsBesideIt(@TempDir Path out) throws Exception {
        String[] text = new String[1];
        assertEquals(NOT_MET, judged(out.resolve("a"), 8.0, 1.0, N, 0, 0, 0, N, text));
        assertTrue(text[0].contains("strict transfer under G 0") && text[0].contains("outcome T4"), text[0]);
        assertTrue(text[0].contains("declared reading") && text[0].contains("transfer under G " + N) && text[0].contains("-> MET"), text[0]);
        assertEquals(MET, judged(out.resolve("b"), 8.0, 1.0, 0, N, 0, 0, N, text));
        assertTrue(text[0].contains("outcome T1") && text[0].contains("-> NOT_MET"), text[0]);
        assertTrue(Files.exists(out.resolve("b").resolve("strict-report.txt")) && Files.exists(out.resolve("b").resolve("pairs.tsv")));
    }

    /** The outcome line names the late state: 450 of 500 transfers is undecided at the cap; a late count of 2 of 500 holds the closure, 80 of 500 violates it, 40 of 500 leaves it undecided. */
    @Test
    void anUndecidedCapTakesItsOutcomeFromTheClosureNotFromAZeroItDidNotMeasure(@TempDir Path out) throws Exception {
        String[] text = new String[1];
        assertEquals(UNDECIDED_AT_CAP, judged(out.resolve("a"), 8.0, 1.0, 450, 450, 0, 2, N, text));
        assertTrue(text[0].contains("outcome T5;") && text[0].contains("closure HOLDS"), text[0]);
        assertEquals(UNDECIDED_AT_CAP, judged(out.resolve("b"), 8.0, 1.0, 450, 450, 0, 80, N, text));
        assertTrue(text[0].contains("outcome T5w") && text[0].contains("closure VIOLATED"), text[0]);
        assertEquals(UNDECIDED_AT_CAP, judged(out.resolve("c"), 8.0, 1.0, 450, 450, 0, 40, N, text));
        assertTrue(text[0].contains("outcome T5n") && text[0].contains("closure UNDECIDED"), text[0]);
        assertEquals(UNDECIDED_AT_CAP, judged(out.resolve("d"), -1, 1.0, 450, 450, 0, -1, 0, text));
        assertTrue(text[0].contains("outcome T5n") && text[0].contains("closure not tested"), text[0]);
        assertTrue(!text[0].contains("exact-zero form: zero observed"), "an unmeasured zero is never asserted: " + text[0]);
        assertEquals("UNCLASSIFIED", ResonantListModes.outcome(UNDECIDED_AT_CAP, 0, 0, 0, 1, true), "the declared outcome function is as it was");
    }

    /** (c-i) is C1's strict transfers, and an absent d_late with the rule MET is T1w, not T1. */
    @Test
    void theStrictCountsOfC1AndTheAbsenceOfADLateReachTheOutcome(@TempDir Path out) throws Exception {
        String[] text = new String[1];
        assertEquals(MET, judged(out.resolve("a"), 8.0, 1.0, 0, N, 3, 0, N, text));
        assertTrue(text[0].contains("(c-i) C1 strict transfers 3") && text[0].contains("outcome T2"), text[0]);
        assertEquals(MET, judged(out.resolve("b"), -1, 1.0, 0, N, 0, -1, 0, text));
        assertTrue(text[0].contains("outcome T1w"), text[0]);
        assertEquals(MET, judged(out.resolve("c"), 8.0, 1.0, 0, N, 0, 0, N, text));
        assertTrue(text[0].contains("outcome T1;"), text[0]);
        assertEquals(MET, judged(out.resolve("d"), 8.0, 1.0, 0, N, 0, 40, N, text));
        assertTrue(text[0].contains("outcome T1w") && text[0].contains("closure UNDECIDED"), "closure not shown is T1w: " + text[0]);
    }

    /** No d_late in the grid is not an observed zero; a late count over no run is no evidence. */
    @Test
    void theLateCountSaysNoDLateApartFromAnObservedZeroAndFromNoneRun(@TempDir Path out) throws Exception {
        String[] text = new String[1];
        judged(out.resolve("a"), -1, 1.0, N, N, 0, -1, 0, text);
        assertTrue(text[0].contains("(c-iv) not run: no d_late in the grid, closure not tested, no evidence"), text[0]);
        judged(out.resolve("b"), 8.0, 1.0, N, N, 0, 0, N, text);
        assertTrue(text[0].contains("(c-iv) pairs with L strictly leading at readout at d_late 8.0: 0 of " + N + " run (eligible " + N + ")") && !text[0].contains("none run"), text[0]);
        assertTrue(text[0].contains("exact-zero form: zero observed"), text[0]);
        judged(out.resolve("c"), 8.0, 1.0, N, N, 0, 0, 0, text);
        assertTrue(text[0].contains("none run (eligible " + N + "), closure not tested, no evidence"), text[0]);
        var rep = ResonantListModes.probeReportStrict(java.util.Collections.singletonList(probeRowOf(200, N, 0, 0, N, N, N, 0, -1, 0, "same").split("\t", -1)), 1.0, -1);
        assertTrue(rep.contains("no d_late in the grid: (c-iv) was not run; eligible pairs " + N + ", run 0: closure not tested, no evidence about the late window"), rep);
    }

    // ---- third revision: T1 needs a foil run, and no line prints a zero that was not measured

    /** The strict and declared looks of one block of N pairs that all passed, MET under both, with {@code foilRuns} foil runs and the rest without an eligible foil. */
    private static String look(Path out, double sLate, double lLate, int civ, int run, int foilRuns) throws Exception {
        var judge = ResonantListModes.probeJudgeBoth(out, N, 1, 1, 1.0, sLate, 1.0, lLate);
        return judge.judge(java.util.Collections.singletonList(probeRowOf(200, N, 0, 0, N, N, N, 0, civ, run, "same", foilRuns, N - foilRuns).split("\t", -1)), 1).text();
    }

    /** T1 needs at least one foil run: with none, (c-iii) was not measured, the outcome is T1w and the line says "no foil run, no evidence", never "0 of 0". */
    @Test
    void aMetRuleWithAClosedWindowAndNoFoilRunIsT1wAndSaysNoEvidence(@TempDir Path out) throws Exception {
        String none = look(out.resolve("a"), 8.0, 8.0, 0, N, 0);
        assertTrue(none.contains("strict reading, outcomes v3") && none.contains("closure HOLDS"), none);
        assertTrue(none.contains("outcome T1w") && !none.contains("outcome T1;"), "no foil run is T1w: " + none);
        assertTrue(none.contains("(c-iii) no foil run, no evidence (" + N + " pairs without an eligible foil)"), none);
        String some = look(out.resolve("b"), 8.0, 8.0, 0, N, 1);
        assertTrue(some.contains("outcome T1;") && some.contains("(c-iii) foil readouts wrong 0 of 1 runs"), "one foil run measured a zero: " + some);
        assertEquals("T1w", ResonantListModes.outcomeStrict(MET, 0, 0, 0, ResonantListModes.Closure.HOLDS, 0));
        assertEquals("T1", ResonantListModes.outcomeStrict(MET, 0, 0, 0, ResonantListModes.Closure.HOLDS, 1));
        assertEquals("T5", ResonantListModes.outcomeStrict(UNDECIDED_AT_CAP, 0, 0, 0, ResonantListModes.Closure.HOLDS, 0), "the cap outcomes assert no (c-iii) zero and do not read the foil count");
    }

    /** With no declared d_late the declared line says (c-iv) was not run, not "transfers at d_late 0"; the declared outcome function is as it was. */
    @Test
    void theDeclaredLineWithNoDLateSaysNotRunAndItsOutcomeIsUnchanged(@TempDir Path out) throws Exception {
        String t = look(out.resolve("a"), -1, -1, -1, 0, N);
        assertTrue(t.contains("declared reading") && t.contains("(c-iv) not run, no evidence"), t);
        assertTrue(!t.contains("transfers at d_late"), t);
        String late = look(out.resolve("b"), 8.0, 8.0, 0, N, N);
        assertTrue(late.contains("(c-iv) transfers at d_late 0"), "a d_late that was run still reports its count: " + late);
        assertEquals("T1w", ResonantListModes.outcome(MET, 0, 0, 0, 0, false));
        assertEquals("T1", ResonantListModes.outcome(MET, 0, 0, 0, 0, true));
        assertEquals("UNCLASSIFIED", ResonantListModes.outcome(UNDECIDED_AT_CAP, 0, 0, 0, 1, true));
    }

    /** No look prints a zero over nothing: a no-foil look and a no-d_late look, under both readings, carry none of the phrasings of an unmeasured zero (a zero measured over pairs run is still printed). */
    @Test
    void noLookAssertsAZeroThatWasNotMeasured(@TempDir Path out) throws Exception {
        var anyZeroOverNothing = java.util.regex.Pattern.compile("\\b0 of 0\\b");
        String noFoil = look(out.resolve("a"), 8.0, 8.0, 0, N, 0);
        String noLate = look(out.resolve("b"), -1, -1, -1, 0, N);
        String neither = look(out.resolve("c"), -1, -1, -1, 0, 0);
        for (String t : new String[] {noFoil, noLate, neither}) {
            assertTrue(!anyZeroOverNothing.matcher(t).find(), "a zero over nothing is printed: " + t);
        }
        assertTrue(!noFoil.contains("foil readouts wrong") && noFoil.contains("0 of " + N + " run"), "no foil run: no count, while the late zero over run pairs is printed: " + noFoil);
        for (String t : new String[] {noLate, neither}) {
            assertTrue(!t.contains("transfers at d_late") && !t.contains("zero observed") && !t.contains("L strictly leading at readout at d_late"), "no d_late: no late count: " + t);
        }
        assertTrue(!neither.contains("foil readouts wrong"), neither);
        assertTrue(neither.contains("(c-iii) no foil run, no evidence") && neither.contains("(c-iv) not run, no evidence"), neither);
        assertTrue(neither.contains("outcome T1w"), neither);
    }

    /** The foil counts nest and the runs plus the pairs without an eligible foil are the passed pairs, in both readings; a row that breaks it is T0. */
    @Test
    void theFoilCountsMustNestInBothReadings(@TempDir Path out) throws Exception {
        ResonantListModes.requireFoil("t", 10, 6, 4, 3, 2);
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireFoil("t", 10, 6, 3, 3, 2), "runs and no-foil pairs do not make the passed pairs");
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireFoil("t", 10, 6, 4, 3, 4), "wrong above the readouts with a chunk above .2");
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireFoil("t", 10, 6, 4, 7, 2), "readouts above .2 beyond the runs");
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireFoil("t", 10, 12, -2, 0, 0), "a negative count");
        String[] strict = probeRowOf(200, N, 0, 0, N, N, N, 0, 0, N, "same", N - 1, 0).split("\t", -1);
        var judge = ResonantListModes.probeJudgeBoth(out.resolve("a"), N, 1, 1, 1.0, 8.0, 1.0, 8.0);
        assertThrows(ControlFailure.class, () -> judge.judge(java.util.Collections.singletonList(strict), 1), "strict foil runs plus no-foil pairs short of passed");
        String[] declared = probeRowOf(200, N, 0, 0, N, N, N, 0, -1, 0, "same").split("\t", -1);
        declared[11] = "0";
        declared[12] = "1"; // declared columns: wrong 1 above .2 0
        var judge2 = ResonantListModes.probeJudgeBoth(out.resolve("b"), N, 1, 1, -1, -1, 1.0, -1);
        assertThrows(ControlFailure.class, () -> judge2.judge(java.util.Collections.singletonList(declared), 1), "declared foil wrong above the readouts with a chunk above .2");
    }

    // ---- B1: the late delay must be after d_in, and every count handed to a Wilson interval is a count

    /** The same delay for d_in and d_late would run the d_in pairs twice and double the late count: refused in the probe, at either reading. */
    @Test
    void aLateDelayThatIsNotAfterDInIsRefusedUnderEitherReading(@TempDir Path out) {
        var r = recall();
        assertThrows(ControlFailure.class, () -> ResonantListModes.probe(out.resolve("a"), 5, 2, 1, 1, 200, 1, r, GX, SPU, 1, 1), "strict DIN = DLATE = 1");
        assertTrue(!Files.exists(out.resolve("a").resolve("draws.tsv")), "the refusal comes before any record is made");
        assertThrows(ControlFailure.class, () -> ResonantListModes.probe(out.resolve("b"), 5, 2, 1, 1, 200, 1, r, GX, SPU, 2, 4, 4, 1), "declared d_late before d_in");
        assertThrows(ControlFailure.class, () -> ResonantListModes.probe(out.resolve("c"), 5, 2, 1, 1, 200, 1, r, GX, SPU, 2, 4, 1, 1), "declared DIN = DLATE");
        var p = ResonantListModes.prepare(200, 5, 2, r, GX, SPU, false);
        assertThrows(ControlFailure.class, () -> ResonantListModes.probeRowFull(p, r, GX, 1, 1, 1, 1));
    }

    /** A late count beyond the pairs run, a transfer beyond the pairs that passed, or a passed count beyond the scored is T0 before any interval is made. */
    @Test
    void aCountBeyondItsParentIsT0BeforeAnyInterval(@TempDir Path out) throws Exception {
        var judge = ResonantListModes.probeJudgeBoth(out.resolve("a"), N, 1, 1, 1.0, 8.0, 1.0, 8.0);
        String[] over = probeRowOf(200, N, 0, 0, N, 0, N + 1, 0, 0, N, "same").split("\t", -1);
        assertThrows(ControlFailure.class, () -> judge.judge(java.util.Collections.singletonList(over), 1), "transfer above passed");
        var judge2 = ResonantListModes.probeJudgeBoth(out.resolve("b"), N, 1, 1, 1.0, 8.0, 1.0, 8.0);
        String[] lateOver = probeRowOf(200, N, 0, 0, N, 0, N, 0, N + 1, N, "same").split("\t", -1);
        assertThrows(ControlFailure.class, () -> judge2.judge(java.util.Collections.singletonList(lateOver), 1), "late count above the pairs run");
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireCounts("t", 10, 11, new int[0], 0, 0, 0));
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireCounts("t", 10, 5, new int[] {6}, 0, 0, 0));
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireCounts("t", 10, 5, new int[0], 3, 2, 5));
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireCounts("t", 10, 5, new int[0], 1, 6, 5));
        ResonantListModes.requireCounts("t", 10, 5, new int[] {5, 0}, 2, 5, 5);
    }

    // ---- B2: a nonfinite value is T0 wherever it is read

    @Test
    void aNaNFoilReadoutAndANaNScreenEachRefuse() {
        var sets = new int[][] {{0, 1}, {2}};
        assertThrows(ControlFailure.class, () -> ResonantListModes.foilOf(new float[] {Float.NaN, .5f}, sets, new int[] {0, 1}));
        assertThrows(ControlFailure.class, () -> ResonantListModes.foilOf(new float[] {Float.POSITIVE_INFINITY, .5f}, sets, new int[] {0, 1}));
        assertEquals(false, ResonantListModes.foilOf(new float[] {.5f, .1f}, sets, new int[] {0, 1}).wrong());
        assertThrows(ControlFailure.class, () -> ResonantListStudy.fate(new int[] {0}, new int[] {1}, new float[] {Float.NaN, .4f}), "a NaN screen is not read as no winner");
        assertThrows(ControlFailure.class, () -> ResonantListStudy.leads(new float[] {.5f, Float.NaN}, new int[] {0}), "the legacy winner of a NaN vector is not read either");
        assertThrows(ControlFailure.class, () -> ResonantListStudy.largest(new float[] {}));
    }

    // ---- B4: the declared reading runs to its own stop, frozen; the delays are given

    /** A judge over rows where the strict reading decides at block 1 and the declared reading continues: the run continues, and the strict decision is frozen. */
    @Test
    void theDeclaredReadingRunsToItsOwnStopAndEachDecisionIsFrozen(@TempDir Path out) throws Exception {
        int pairs = 1000, draws = 1, blocks = 2;
        var judge = ResonantListModes.probeJudgeBoth(out, pairs, draws, blocks, 1.0, -1, 1.0, -1);
        // block 1: strict 1000 of 1000 (MET), declared 910 of 1000 (its interval holds .90: continues)
        var b1 = java.util.Collections.singletonList(probeRowOf(200, pairs, 0, 0, pairs, 910, pairs, 0, -1, 0, "same").split("\t", -1));
        var look1 = judge.judge(b1, 1);
        assertEquals(CONTINUE, look1.decision(), "the declared reading has not stopped: " + look1.text());
        assertTrue(look1.text().contains("-> MET") && look1.text().contains("outcome T1w"), look1.text());
        // block 2: the strict transfers would now fall (1000 of 2000), but its block 1 decision is frozen; the declared reading is NOT_MET at 910 of 2000
        var b2 = java.util.List.<String[]>of(probeRowOf(200, pairs, 0, 0, pairs, 910, pairs, 0, -1, 0, "same").split("\t", -1), probeRowOf(300, pairs, 0, 0, pairs, 0, 0, 0, -1, 0, "same").split("\t", -1));
        var look2 = judge.judge(b2, 2);
        assertTrue(look2.text().contains("strict reading frozen at block 1"), look2.text());
        assertEquals(MET, look2.decision(), "both have now stopped; the strict decision is the run's");
        assertTrue(look2.text().contains("declared reading frozen at block 2") && look2.text().contains("NOT_MET"), look2.text());
        // a rebuilt judge over the same blocks reaches the same lines
        var again = ResonantListModes.probeJudgeBoth(out, pairs, draws, blocks, 1.0, -1, 1.0, -1);
        assertEquals(look1.text(), again.judge(b1, 1).text());
        assertEquals(look2.text(), again.judge(b2, 2).text());
    }

    /** The declared delays are given: none is a T4 for that reading and the strict reading is still scored; both none is T4 under both with no run; absent is refused. */
    @Test
    void aDeclaredReadingWithNoDInIsT4AndTheStrictRunIsStillMade(@TempDir Path out) throws Exception {
        var judge = ResonantListModes.probeJudgeBoth(out.resolve("a"), N, 1, 1, 1.0, -1, -1, -1);
        var look = judge.judge(java.util.List.<String[]>of(probeRowOf(200, N, 0, 0, N, 0, N, 0, -1, 0, "declared T4 (no d_in)").split("\t", -1)), 1);
        assertEquals(MET, look.decision());
        assertTrue(look.text().contains("declared reading: no d_in (outcome T4)") && look.text().contains("outcome T1w"), look.text());
        var judge2 = ResonantListModes.probeJudgeBoth(out.resolve("b"), N, 1, 1, -1, -1, 1.0, -1);
        var look2 = judge2.judge(java.util.List.<String[]>of(probeRowOf(200, N, 0, 0, N, N, 0, 0, -1, 0, "same").split("\t", -1)), 1);
        assertEquals(MET, look2.decision(), "the declared reading decides when the strict one has no d_in");
        assertTrue(look2.text().contains("strict reading: no d_in (outcome T4)"), look2.text());
        var r = recall();
        assertEquals(NOT_MET, ResonantListModes.probe(out.resolve("c"), 5, 2, 1, 1, 200, 1, r, GX, SPU, -1, -1, -1, -1));
        assertTrue(Files.readString(out.resolve("c").resolve("study.log")).contains("T4 under both"));
        assertThrows(ControlFailure.class, () -> ResonantListModes.probe(out.resolve("d"), 5, 2, 1, 1, 200, 1, r, GX, SPU, 1, -1, Double.NaN, Double.NaN), "an absent declared delay is refused");
    }

    /** The declared reading's delays at the command line: a delay, none or same; absent is refused; a late delay not after d_in is refused by the probe. */
    @Test
    void theDeclaredDelaysAreGivenExplicitlyAtTheCommandLine() {
        String keyIn = "resonance.legacy.din";
        String old = System.getProperty(keyIn);
        try {
            System.clearProperty(keyIn);
            assertThrows(ControlFailure.class, () -> ResonantListModes.declaredDelay(keyIn, 1.0), "absent is refused: a missing evaluation cannot be chosen by omission");
            System.setProperty(keyIn, "same");
            assertEquals(1.0, ResonantListModes.declaredDelay(keyIn, 1.0), 0.0);
            assertEquals(-1.0, ResonantListModes.declaredDelay(keyIn, -1.0), 0.0, "same as a strict none is none");
            System.setProperty(keyIn, "none");
            assertEquals(-1.0, ResonantListModes.declaredDelay(keyIn, 1.0), 0.0);
            System.setProperty(keyIn, "2");
            assertEquals(2.0, ResonantListModes.declaredDelay(keyIn, 1.0), 0.0);
            System.setProperty(keyIn, "3");
            assertThrows(ControlFailure.class, () -> ResonantListModes.declaredDelay(keyIn, 1.0), "3 is not a delay of the grid");
        } finally {
            if (old == null) {
                System.clearProperty(keyIn);
            } else {
                System.setProperty(keyIn, old);
            }
        }
    }

    /** A refusal raised by the declared reading is reported beside the strict line and never in its place. */
    @Test
    void aRefusalByTheDeclaredReadingIsReportedBesideTheStrictLine(@TempDir Path out) throws Exception {
        // the declared columns count a transfer above the pairs that passed: the declared judge refuses, the strict one reads
        var judge = ResonantListModes.probeJudgeBoth(out, N, 1, 1, 1.0, -1, 1.0, -1);
        var look = judge.judge(java.util.List.<String[]>of(probeRowOf(200, N, 0, 0, N, N + 5, N, 0, -1, 0, "same").split("\t", -1)), 1);
        assertTrue(look.text().contains("outcome T1w") && look.text().contains("declared reading") && look.text().contains("refused"), look.text());
        assertEquals(MET, look.decision());
    }

    /** A row whose detail holds fewer records than its passed pairs make is T0 in the judge and in the grid report. */
    @Test
    void aTruncatedDetailIsRefused(@TempDir Path out) {
        String[] row = probeRowOf(200, N, 0, 0, N, 0, N, 0, -1, 0, "same").split("\t", -1);
        row[row.length - 1] = "-";
        var judge = ResonantListModes.probeJudgeBoth(out, N, 1, 1, 1.0, -1, 1.0, -1);
        var e = assertThrows(ControlFailure.class, () -> judge.judge(java.util.Collections.singletonList(row), 1));
        assertTrue(e.getMessage().contains("pair records"), e.getMessage());
        assertThrows(ControlFailure.class, () -> ResonantListModes.requireRecords(row, 5));
    }

    /** The probe config names the scoring, so a record of another build is not resumed. */
    @Test
    void theConfigNamesTheScoringAndARecordOfAnotherScoringIsNotResumed(@TempDir Path out) throws Exception {
        var r = recall();
        ResonantListModes.probe(out, 5, 2, 1, 1, 200, 1, r, GX, SPU, 1, -1);
        String cfg = Files.readString(out.resolve("config.txt"));
        assertTrue(cfg.contains(ResonantListModes.SCORING), cfg);
        Files.writeString(out.resolve("config.txt"), cfg.replace(ResonantListModes.SCORING, "scoring lamina-tud-1"));
        var e = assertThrows(ControlFailure.class, () -> ResonantListModes.probe(out, 5, 2, 1, 1, 200, 1, r, GX, SPU, 1, -1), "the record was made under another scoring");
        assertTrue(e.getMessage().contains("other parameters"), e.getMessage());
    }

    /** The tiny scored run records both readings: the strict columns after the legacy ones, the legacy delays, and pairs.tsv. */
    @Test
    void aTinyScoredRunRecordsBothReadingsAtTheirOwnDelays(@TempDir Path out) throws Exception {
        var r = recall();
        ResonantListModes.probe(out.resolve("a"), 5, 2, 1, 1, 200, 1, r, GX, SPU, 1, 2, 2, 4);
        String[] row = Files.readAllLines(out.resolve("a").resolve("draws.tsv")).get(1).split("\t", -1);
        assertEquals(ResonantListModes.probeHeaderFull().split("\t").length, row.length);
        assertEquals("2.0/4.0", row[ResonantListModes.PS + 15], "the legacy delays are named when they differ");
        var p = ResonantListModes.prepare(200, 5, 2, r, GX, SPU, false);
        assertEquals(ResonantListModes.probeRow(p, r, GX, 2, 4), String.join("\t", java.util.Arrays.copyOf(row, ResonantListModes.PS)), "the legacy columns are the tie-counting probe at the legacy delays");
        var runs = ResonantListStrict.decodeAll(row[row.length - 1]);
        int passed = Integer.parseInt(row[4]);
        assertEquals(passed * ResonantListStrict.ALL.length + passed, runs.size(), "five conditions and three controls at d_in and G at d_late for every pair that passed");
        assertEquals(ResonantListStrict.transfers(runs, "G", 1), Integer.parseInt(row[ResonantListModes.PS + 1]));
        assertEquals(ResonantListStrict.finalL(runs, "G", 4), Integer.parseInt(row[ResonantListModes.PS + 12]));
        assertEquals(passed, Integer.parseInt(row[ResonantListModes.PS + 14]), "late runs");
        assertTrue(Files.exists(out.resolve("a").resolve("study.log")));
    }

    /** A declared reading with no d_in has NA legacy columns and the strict ones are read. */
    @Test
    void aTinyScoredRunWithNoDeclaredDInHasNAInTheLegacyColumns(@TempDir Path out) throws Exception {
        ResonantListModes.probe(out, 5, 2, 1, 1, 200, 1, recall(), GX, SPU, 1, -1, -1, -1);
        String[] row = Files.readAllLines(out.resolve("draws.tsv")).get(1).split("\t", -1);
        assertEquals("200", row[0]);
        assertEquals("NA", row[ResonantListModes.PS - 1]);
        assertEquals("declared T4 (no d_in)", row[ResonantListModes.PS + 15]);
        assertEquals("NA", row[ResonantListModes.PS + 12], "no d_late: no late count");
    }

    // ---- B3: the outcome table of the README, walked against the function

    private static final java.util.List<String[]> TABLE = readOutcomeTable();

    private static java.util.List<String[]> readOutcomeTable() {
        try {
            var lines = Files.readAllLines(Path.of("docs/list-resonance/README.md"));
            int a = lines.indexOf("<!-- outcome-table:begin -->"), b = lines.indexOf("<!-- outcome-table:end -->");
            var rows = new java.util.ArrayList<String[]>();
            for (String l : lines.subList(a + 1, b)) {
                if (l.startsWith("| ") && !l.startsWith("| Present") && !l.startsWith("| ---")) {
                    rows.add(java.util.Arrays.stream(l.substring(1, l.length() - 1).split("\\|")).map(String::trim).toArray(String[]::new));
                }
            }
            return rows;
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static ListRecallStudy.Decision presentOf(String s) {
        return switch (s) {
            case "MET" -> MET;
            case "NOT MET" -> NOT_MET;
            case "undecided at the cap" -> UNDECIDED_AT_CAP;
            default -> throw new IllegalArgumentException(s);
        };
    }

    /** Every combination of present x late state x (c-i) to (c-iii) x foil evidence is in the table once, and each row's outcome is the function's; the closure column is what {@code closure} gives for counts that produce it. */
    @Test
    void theReadmeOutcomeTableHasEveryCombinationAndTheFunctionAgreesWithEveryRow() {
        var seen = new java.util.HashSet<String>();
        for (String[] row : TABLE) {
            assertEquals(6, row.length, java.util.Arrays.toString(row));
            assertTrue(seen.add(row[0] + "|" + row[1] + "|" + row[2] + "|" + row[3] + "|" + row[4]), "a combination appears twice: " + java.util.Arrays.toString(row));
            boolean exists = row[1].equals("yes");
            ResonantListModes.Closure cl = switch (row[2]) {
                case "holds" -> ResonantListModes.closure(true, 0, 100);
                case "violated" -> ResonantListModes.closure(true, 30, 100);
                case "undecided" -> ResonantListModes.closure(true, 10, 100);
                case "not tested" -> exists ? ResonantListModes.closure(true, 0, 0) : ResonantListModes.closure(false, 0, 100);
                default -> throw new IllegalArgumentException(row[2]);
            };
            assertEquals(row[2].equals("holds") ? ResonantListModes.Closure.HOLDS : row[2].equals("violated") ? ResonantListModes.Closure.VIOLATED
                         : row[2].equals("undecided") ? ResonantListModes.Closure.UNDECIDED : ResonantListModes.Closure.NOT_TESTED, cl, java.util.Arrays.toString(row));
            assertTrue(exists || row[2].equals("not tested"), "no d_late means closure was not tested: " + java.util.Arrays.toString(row));
            int ci = row[3].equals("(c-i) nonzero") ? 2 : 0, c2 = row[3].equals("(c-ii) or (c-iii) nonzero, (c-i) zero") ? 1 : 0;
            int foil = switch (row[4]) {
                case "at least one" -> 7;
                case "none" -> 0;
                default -> throw new IllegalArgumentException(row[4]);
            };
            assertEquals(row[5], ResonantListModes.outcomeStrict(presentOf(row[0]), ci, c2, 0, cl, foil), java.util.Arrays.toString(row));
        }
        int expected = 0;
        for (String pr : new String[] {"MET", "NOT MET", "undecided at the cap"}) {
            for (String[] late : new String[][] {{"no", "not tested"}, {"yes", "holds"}, {"yes", "violated"}, {"yes", "undecided"}, {"yes", "not tested"}}) {
                for (String c : new String[] {"all zero", "(c-i) nonzero", "(c-ii) or (c-iii) nonzero, (c-i) zero"}) {
                    for (String f : new String[] {"at least one", "none"}) {
                        expected++;
                        assertTrue(seen.contains(pr + "|" + late[0] + "|" + late[1] + "|" + c + "|" + f), "missing: " + pr + " " + late[0] + " " + late[1] + " " + c + " " + f);
                    }
                }
            }
        }
        assertEquals(expected, TABLE.size(), "no row beyond the combinations");
        assertEquals(90, expected);
    }

    /** The closure rule: the 95% Wilson upper bound below .10 holds it, the lower bound above .10 violates it, and an interval with .10 inside is undecided; no d_late or no pair run is not tested. */
    @Test
    void theClosureStatesFollowTheWilsonBoundsOnTheRateTenPercent() {
        var C = ResonantListModes.Closure.class;
        assertEquals(ResonantListModes.Closure.NOT_TESTED, ResonantListModes.closure(false, 0, 500));
        assertEquals(ResonantListModes.Closure.NOT_TESTED, ResonantListModes.closure(true, 0, 0));
        assertEquals(ResonantListModes.Closure.HOLDS, ResonantListModes.closure(true, 0, 100));
        assertEquals(ResonantListModes.Closure.HOLDS, ResonantListModes.closure(true, 2, 500));
        assertEquals(ResonantListModes.Closure.UNDECIDED, ResonantListModes.closure(true, 0, 20), "0 of 20 has an upper bound near .16");
        assertEquals(ResonantListModes.Closure.UNDECIDED, ResonantListModes.closure(true, 10, 100));
        assertEquals(ResonantListModes.Closure.VIOLATED, ResonantListModes.closure(true, 30, 100));
        assertEquals(4, C.getEnumConstants().length);
    }

    // ------------------------------------------------------------------ lamina-tud: the b1 control

    private static String barRowOf(String ctl) {
        return "100\t10\t3\ttrue\t10\t10\t10\t10\t0\t0\t-\t9\t0\t0\t0\t[0]\t[0]\t[1]" + ctl;
    }

    private static ResonantListModes.BarVerdict barLook(String ctl, int rowsOfControl) throws Exception {
        var last = new java.util.concurrent.atomic.AtomicReference<ResonantListModes.BarVerdict>();
        var judge = ResonantListModes.barJudge(null, "a2", 10, 10, 1, last);
        try {
            judge.judge(java.util.Collections.singletonList(barRowOf(ctl).split("\t", -1)), 1);
        } catch (ControlFailure cf) {
            assertTrue(rowsOfControl > 0);
            throw cf;
        }
        return last.get();
    }

    /** The control's three counts partition the rows; with the read-back on in both loops nothing is delivered and no row changes, with it forced to zero some are. */
    @Test
    void theB1ControlCountsEveryRowOnceAndSeparatesYDeliveredFromTheRowChanging() {
        var r = recall();
        var ls = ResonantListStudy.listsOfRun3(5, 2, 100);
        var t = ListRecallStudy.train(5, 100, ls);
        var b1 = ResonantListModes.b1Store(t, r, GX, SPU, new java.util.ArrayList<>());
        int chunks = java.util.Arrays.stream(t.committed()).mapToInt(c -> c.length).sum();
        var on = new ResonantList(r, GX, ResonantListModes.G);
        var same = ResonantListModes.b1Control(t, on, on, SPU, b1);
        assertEquals(chunks, same.rows());
        assertEquals(chunks, same.noY(), "the same loop twice delivers no difference of Y: " + same);
        assertEquals(0, same.yUnchanged() + same.changed());
        assertEquals(0.0, same.maxDy());
        assertEquals(0.0, same.maxTapChange());
        assertEquals(0.0, same.maxRowDiff());
        var ctl = ResonantListModes.b1Control(t, r, GX, SPU, b1);
        // the forced-zero loop delivers no read-back: its presentation on the finished rows equals the presentation on rows of the tap floor, where the read-back is nil
        float[] floor = new float[t.chunks() * t.items()];
        java.util.Arrays.fill(floor, 1e-12f);
        int j0 = t.committed()[0].length > 0 ? t.committed()[0][0] : t.committed()[1][0];
        int l0 = t.committed()[0].length > 0 ? 0 : 1;
        var win = ListRecallStudy.window(t.lists()[l0].length);
        float[] rows = b1.rows(t.chunks(), false);
        float[] withZero = ResonantListModes.readBackOff(r, GX).store(t.frozen(), j0, t.lists()[l0], rows, win, SPU, null);
        float[] noRows = on.store(t.frozen(), j0, t.lists()[l0], floor, win, SPU, null);
        float[] withRows = on.store(t.frozen(), j0, t.lists()[l0], rows, win, SPU, null);
        double zeroGap = 0, rowsGap = 0;
        for (int q = 0; q < t.items(); q++) {
            zeroGap = Math.max(zeroGap, Math.abs(withZero[q] - noRows[q]));
            rowsGap = Math.max(rowsGap, Math.abs(withRows[q] - noRows[q]));
        }
        assertTrue(zeroGap < 1e-6 && rowsGap > 10 * zeroGap, "forced-zero read-back is the read-back of nil rows (" + zeroGap + "), and the read-back of the b1 rows is not (" + rowsGap + ")");
        assertEquals(chunks, ctl.rows());
        assertEquals(chunks, ctl.noY() + ctl.yUnchanged() + ctl.changed(), "each row is counted once: " + ctl);
        assertTrue(ctl.maxDy() > 0 && ctl.maxTapChange() > 0, "removing the read-back changes Y and the tap: " + ctl);
        assertTrue(ctl.changed() > 0 && ctl.maxRowDiff() > 0, "removing the read-back changes some row of the store: " + ctl);
        var matched = new com.hellblazer.lamina.cortical.listparse.ListStore(t.items(), com.hellblazer.lamina.cortical.listparse.ListParseParams.published());
        matched.learnResonantDraw(on.withReadBackGate(0f), t.frozen(), t.lists(), t.committed(), ListRecallStudy::window, SPU, ListRecallStudy.TD_PASSES, ListRecallStudy.TD_TOLERANCE);
        int differ = 0;
        for (int i = 0; i < t.lists().length; i++) {
            for (int j : t.committed()[i]) {
                differ += java.util.Arrays.equals(b1.row(j), matched.row(j)) ? 0 : 1;
            }
        }
        assertEquals(differ, ctl.changed(), "changed rows are the rows that differ from the matched store's");
        assertTrue(ctl.columns().startsWith("\t" + chunks + "\t"), ctl.columns());
    }

    /** The four cells of the row's class: changed wins over everything; Y delivered with no change; no Y at all. */
    @Test
    void theB1ClassOfARowHasFourCells() {
        assertEquals(ResonantListModes.B1Class.CHANGED, ResonantListModes.classify(true, 0.0));
        assertEquals(ResonantListModes.B1Class.CHANGED, ResonantListModes.classify(true, 1e-3));
        assertEquals(ResonantListModes.B1Class.Y_UNCHANGED, ResonantListModes.classify(false, 1e-30));
        assertEquals(ResonantListModes.B1Class.NO_Y, ResonantListModes.classify(false, 0.0));
    }

    /** The a2 row carries the control after the b1 columns, and the bar's look reports the counts and the largest tap difference; rows measured and none changed is a named finding for (b), not T0. */
    @Test
    void theBarLookReportsTheB1ControlCountsAndAnUnchangedStoreIsAFindingForCriterionB(@TempDir Path out) throws Exception {
        var look = barLook("\t7\t1\t2\t4\t1.5e-03\t2.5e-04\t3.5e-05", 7);
        assertTrue(look.text().contains("rows 7, no Y delivered 1, Y delivered and row unchanged 2, row changed 4"), look.text());
        assertTrue(look.text().contains("largest change of Y 1.500e-03") && look.text().contains("largest paired tap change 2.500e-04") && look.text().contains("stored and the matched rows 3.500e-05"), look.text());
        assertTrue(look.text().contains("bit-identical") && !look.text().contains("FINDING"), "a bitwise comparison is said, and a changed store is no finding: " + look.text());
        var none = barLook("\t7\t3\t4\t0\t0.0e+00\t0.0e+00\t0.0e+00", 7);
        assertTrue(none.text().contains("FINDING for criterion (b): the read-back does not reach the stored rows") && !none.text().contains("T0"), none.text());
        var empty = barLook("\t0\t0\t0\t0\t0.0e+00\t0.0e+00\t0.0e+00", 0);
        assertTrue(!empty.text().contains("FINDING"), "no rows measured is not a finding: " + empty.text());
        String[] row = ResonantListModes.barRow(100, "a2", 5, 2, recall(), GX, SPU, true).split("\t", -1);
        assertEquals((ResonantListModes.BAR_HEADER + ResonantListModes.BAR_EXTRA).split("\t").length, row.length);
        assertTrue(Integer.parseInt(row[ResonantListModes.B1C]) > 0, "the control's row count");
        assertEquals(Integer.parseInt(row[ResonantListModes.B1C]), Integer.parseInt(row[ResonantListModes.B1C + 1]) + Integer.parseInt(row[ResonantListModes.B1C + 2]) + Integer.parseInt(row[ResonantListModes.B1C + 3]));
        assertTrue(Double.parseDouble(row[ResonantListModes.B1C + 6]) >= 0);
    }

    // ------------------------------------------------------------------ lamina-tud: the calibration record

    /** The sweep record carries the g = 0 control with its measured counts, and per-list rows that sum to the sweep's and the held-out record's counts. */
    @Test
    void theCalibrationRecordHasTheGZeroRowAndPerListRowsThatSumToItsCounts(@TempDir Path out) throws Exception {
        var res = ResonantListModes.calibrateRecord(out, 6, 3, new int[] {1}, new int[] {13}, new double[] {.25, 1}, 1, recall());
        var sweep = Files.readAllLines(out.resolve("sweep.tsv"));
        String[] zero = sweep.get(1).split("\t");
        assertEquals("0", zero[0]);
        assertEquals("0", zero[2], "g = 0: no list recognized, settled");
        assertEquals("0", zero[3], "g = 0: no list recognized, first crossing");
        assertEquals("3", zero[6], "the row names the lists it counted");
        assertEquals("g = 0 on seeds [1]: 1 draws and 3 lists examined, 0 lists recognized settled, 0 first crossing", Files.readString(out.resolve("control.txt")).strip(), "the control's own count is written, measured");
        var lists = Files.readAllLines(out.resolve("sweep-lists.tsv"));
        assertEquals(ResonantListModes.LIST_ROWS_HEADER, lists.get(0));
        assertEquals(1 + 2 * 3, lists.size(), "a row per multiple and list");
        var t = ListRecallStudy.train(6, 1, ResonantListModes.calibrationLists(6, 3, 1));
        int[] x = ResonantListModes.xRecognized(t);
        for (int m = 0; m < 2; m++) {
            int sx = 0, sf = 0, xs = 0, xf = 0;
            for (var l : lists.subList(1, lists.size())) {
                String[] c = l.split("\t");
                if (Double.parseDouble(c[0]) == (m == 0 ? .25 : 1.0)) {
                    sx += Integer.parseInt(c[4]);
                    sf += Integer.parseInt(c[5]);
                    xs += Integer.parseInt(c[6]);
                    xf += Integer.parseInt(c[7]);
                }
            }
            String[] row = sweep.get(2 + m).split("\t");
            assertEquals(Integer.parseInt(row[2]), sx, "per-list settled counts sum to the sweep row");
            assertEquals(Integer.parseInt(row[3]), sf, "per-list first-crossing counts sum to the sweep row");
            assertEquals(x[0], xs, "x settled per list sums to x's count");
            assertEquals(x[1], xf, "x first crossing per list sums to x's count");
        }
        var held = Files.readAllLines(out.resolve("heldout.tsv")).get(1).split("\t");
        int hx = 0, hf = 0, hxs = 0, hxf = 0, rows = 0;
        for (var l : Files.readAllLines(out.resolve("heldout-lists.tsv")).subList(1, 4)) {
            String[] c = l.split("\t");
            assertEquals("13", c[2]);
            hx += Integer.parseInt(c[4]);
            hf += Integer.parseInt(c[5]);
            hxs += Integer.parseInt(c[6]);
            hxf += Integer.parseInt(c[7]);
            rows++;
        }
        assertEquals(3, rows);
        assertEquals(Integer.parseInt(held[2]), hx);
        assertEquals(Integer.parseInt(held[3]), hf);
        assertEquals(Integer.parseInt(held[4]), hxs);
        assertEquals(Integer.parseInt(held[5]), hxf);
        assertEquals(res.passed(), Files.exists(out.resolve("gx.txt")), "gx.txt exists exactly when the held-out check passed");
    }

    /** A failed held-out check throws (the process exits nonzero), after writing the record; a gx.txt left by an earlier run is removed, never read as this run's. */
    /** The g = 0 control reads the field: a reading that finds a list recognized at g = 0 stops the run after writing its counts, and the reading is called once per draw. */
    @Test
    void theGZeroControlIsObservedAndAReadingAboveZeroStopsTheRun(@TempDir Path out) throws Exception {
        int[] calls = {0};
        var e = assertThrows(ControlFailure.class, () -> ResonantListModes.calibrateRecord(out, 6, 3, new int[] {1, 2}, new int[] {13}, new double[] {1}, 1, recall(), (t, r) -> {
            calls[0]++;
            return new int[] {calls[0] == 2 ? 1 : 0, 0};
        }));
        assertEquals(2, calls[0], "once per draw");
        assertTrue(e.getMessage().contains("1 lists recognized at g_X = 0"), e.getMessage());
        assertEquals("g = 0 on seeds [1, 2]: 2 draws and 6 lists examined, 1 lists recognized settled, 0 first crossing", Files.readString(out.resolve("control.txt")).strip());
        assertTrue(!Files.exists(out.resolve("gx.txt")));
    }

    /** {@code main} exits nonzero after a failed held-out check or a control failure, with the reason on stderr; the exit code is tested through {@code exitCode}, because {@code System.exit} would end surefire. */
    @Test
    void theExitCodeOfAFailedHeldOutCheckOrAControlFailureIsNonzeroAndZeroOtherwise() throws Exception {
        var err = System.err;
        var buf = new java.io.ByteArrayOutputStream();
        System.setErr(new java.io.PrintStream(buf, true));
        try {
            assertEquals(1, ResonantListStudy.exitCode(() -> { throw new ResonantListModes.HeldOutFailed("held-out 3 of 30"); }));
            assertEquals(1, ResonantListStudy.exitCode(() -> { throw new ControlFailure("no stored rows"); }));
            assertEquals(0, ResonantListStudy.exitCode(() -> { }));
        } finally {
            System.setErr(err);
        }
        String text = buf.toString();
        assertTrue(text.contains("STOP: held-out 3 of 30") && text.contains("T0: no stored rows"), text);
        assertThrows(IllegalStateException.class, () -> ResonantListStudy.exitCode(() -> { throw new IllegalStateException("not a control failure"); }), "other failures are not turned into an exit code");
    }

    @Test
    void aFailedHeldOutCheckStopsPhase3AndNoStaleGainIsLeftBehind(@TempDir Path out) throws Exception {
        Files.writeString(out.resolve("gx.txt"), "0.5\n");
        // This fixture reaches half of x on the sweep (1 of 2) and falls below half on the held-out draw (0 of 2).
        var e = assertThrows(ResonantListModes.HeldOutFailed.class,
                             () -> ResonantListModes.calibrate(out, 5, 2, new int[] {1}, new int[] {3}, new double[] {.5}, 1, recall()));
        assertTrue(e.getMessage().contains("Phase 3 stops"), e.getMessage());
        assertTrue(!Files.exists(out.resolve("gx.txt")), "the stale gx.txt is gone");
        assertTrue(Files.exists(out.resolve("calibrate.txt")) && Files.exists(out.resolve("heldout-lists.tsv")), "the record is written before the stop");
        String text = Files.readString(out.resolve("calibrate.txt"));
        assertTrue(text.contains("with 1 recognized settled") && text.contains("0 of 2 lists recognized through X settled"), text);
        assertTrue(text.contains("NO, Phase 3 stops"));
    }

    // ------------------------------------------------------------------ lamina-c5b: three reported-only controls

    private static ResonantListModes.Pairs tinyPairsOnce;
    private static String tinyGridRowOnce;

    /** The tiny calibration draw (seed 13, 5 lists, 2 pairs), prepared once: no test writes into it, and every array a test changes is a copy. */
    private static ResonantListModes.Pairs tinyPairs() {
        if (tinyPairsOnce == null) {
            tinyPairsOnce = ResonantListModes.prepare(13, 5, 2, recall(), GX, SPU, true);
        }
        return tinyPairsOnce;
    }

    /** The grid's row on the tiny draw, computed once; each test that reads it compares it with probes it runs itself. */
    private static String tinyGridRow() {
        if (tinyGridRowOnce == null) {
            tinyGridRowOnce = ResonantListModes.gridRow(tinyPairs(), recall(), GX);
        }
        return tinyGridRowOnce;
    }

    private static int firstPassed(ResonantListModes.Pairs p) {
        return java.util.stream.IntStream.range(0, p.fates().length).filter(i -> p.fates()[i] == ResonantListStudy.Fate.PASSED).findFirst().orElse(-1);
    }

    /** The scoring tag names this revision, so a record of the strict grid (lamina-tud-2) is not resumed by code that reads three more conditions per pair. */
    @Test
    void theScoringTagNamesTheControlsRevision() {
        assertEquals("scoring lamina-tud-3", ResonantListModes.SCORING);
    }

    /** REV: a learned row's taps on its list's cells are reversed in list order, and the support, the tap multiset, the norm, the off-list cells and the rows not learned are as they were. */
    @Test
    void theReversedRowsReverseTheOnListTapsOfEveryLearnedRowAndNothingElse() {
        var p = tinyPairs();
        float[] rev = p.reversedRows(), rows = p.rows();
        int n = p.t().items(), changed = 0, learnedRows = 0;
        assertEquals(rows.length, rev.length);
        boolean[] done = new boolean[p.t().chunks()];
        for (int i = 0; i < p.t().committed().length; i++) {
            int[] list = p.t().lists()[i];
            for (int c : p.t().committed()[i]) {
                done[c] = true;
                learnedRows++;
                java.util.Set<Integer> onList = new java.util.HashSet<>();
                for (int item : list) {
                    onList.add(item);
                }
                for (int k = 0; k < list.length; k++) {
                    assertEquals(rows[c * n + list[list.length - 1 - k]], rev[c * n + list[k]], 0f, "chunk " + c + " list position " + k);
                }
                for (int item = 0; item < n; item++) {
                    if (!onList.contains(item)) {
                        assertEquals(rows[c * n + item], rev[c * n + item], 0f, "off-list cell " + item + " of chunk " + c);
                    }
                }
                float[] a = java.util.Arrays.copyOfRange(rows, c * n, (c + 1) * n), b = java.util.Arrays.copyOfRange(rev, c * n, (c + 1) * n);
                float sa = 0f, sb = 0f;
                for (int item = 0; item < n; item++) {
                    sa += a[item];
                    sb += b[item];
                }
                java.util.Arrays.sort(a);
                java.util.Arrays.sort(b);
                assertArrayEquals(a, b, 0f, "the multiset of taps of chunk " + c);
                assertEquals(sa, sb, 1e-6f * Math.max(1f, sa), "the norm of chunk " + c);
                changed += !java.util.Arrays.equals(java.util.Arrays.copyOfRange(rows, c * n, (c + 1) * n), java.util.Arrays.copyOfRange(rev, c * n, (c + 1) * n)) ? 1 : 0;
            }
        }
        for (int c = 0; c < done.length; c++) {
            if (!done[c]) {
                assertArrayEquals(java.util.Arrays.copyOfRange(rows, c * n, (c + 1) * n), java.util.Arrays.copyOfRange(rev, c * n, (c + 1) * n), 0f, "unlearned chunk " + c);
            }
        }
        assertTrue(learnedRows > 0 && changed > 0, "the control changes something: " + changed + " of " + learnedRows + " learned rows");
    }

    /** NOUNL: every chunk with no committed row reads the floor, every learned row is as stored. */
    @Test
    void theSilencedRowsFloorTheChunksWithNoCommittedRowAndKeepTheLearnedOnes() {
        var p = tinyPairs();
        float[] sil = p.unlearnedSilenced(), rows = p.rows();
        int n = p.t().items(), unlearned = 0;
        boolean[] learned = p.learned();
        float floor = new ListStore(n).rows(1, true)[0];
        for (int c = 0; c < learned.length; c++) {
            for (int i = 0; i < n; i++) {
                if (learned[c]) {
                    assertEquals(rows[c * n + i], sil[c * n + i], 0f);
                } else {
                    assertEquals(floor, sil[c * n + i], 0f);
                    assertTrue(rows[c * n + i] > 100 * floor, "an unlearned row starts at the initial weight, not at the floor: " + rows[c * n + i]);
                }
            }
            unlearned += learned[c] ? 0 : 1;
        }
        assertTrue(unlearned > 0 && unlearned < learned.length, "some rows are learned and some are not");
        int committed = 0;
        for (int[] cs : p.t().committed()) {
            committed += cs.length;
        }
        int count = 0;
        for (boolean b : learned) {
            count += b ? 1 : 0;
        }
        assertEquals(committed, count, "a chunk is learned if and only if the learner tagged it with a list of the draw");
    }

    /** Each control's record is that control's own probe: NOFINAL with no final item, REV on the reversed rows, NOUNL on the silenced rows, all on G at the same clock; the split is the probe's own. */
    @Test
    void eachControlsRecordIsItsOwnProbeOnG() {
        var r = recall();
        var p = tinyPairs();
        int k = firstPassed(p);
        assertTrue(k >= 0, "the tiny draw (seed 13, 5 lists, 2 pairs) has a pair that passed the screen; with none this test would check nothing");
        var arms = ResonantListModes.conditions(r, GX);
        var g = arms[0];
        var f = p.t().frozen();
        int[] prefix = p.draw().prefixes()[k];
        var want = new java.util.LinkedHashMap<String, ResonantList.PerformedProbe>();
        want.put("NOFINAL", g.probePerformed(f, p.rows(), prefix, -1, 1, p.spu()));
        want.put("REV", g.probePerformed(f, p.reversedRows(), prefix, p.finalItem(k), 1, p.spu()));
        want.put("NOUNL", g.probePerformed(f, p.unlearnedSilenced(), prefix, p.finalItem(k), 1, p.spu()));
        var base = ResonantListModes.probeRun(arms, p, k, "G", 1);
        boolean[] differs = new boolean[1];
        for (var e : want.entrySet()) {
            var got = ResonantListModes.probeRun(arms, p, k, e.getKey(), 1);
            var expect = ResonantListModes.pairRun(p, k, e.getKey(), 1, e.getValue());
            assertEquals(expect.onset(), got.onset(), e.getKey() + " onset");
            assertEquals(expect.readout(), got.readout(), e.getKey() + " readout");
            assertArrayEquals(expect.performed(), got.performed(), e.getKey() + " motor order");
            assertEquals(e.getKey(), got.cond());
            assertEquals(1.0, got.delay(), 0.0);
            assertTrue(got.split() != null && got.split().length == ResonantListStrict.SPLIT, e.getKey() + " carries the read-back split: the current before the shunt and the drive applied to Y");
            differs[0] |= !got.readout().equals(base.readout()) || !got.onset().equals(base.onset()) || !java.util.Arrays.equals(got.split(), base.split());
        }
        assertTrue(differs[0], "at least one control reads differently from G on this pair");
        var noFinal = ResonantListModes.probeRun(arms, p, k, "NOFINAL", 1);
        assertEquals(base.onset(), noFinal.onset(), "the final item has not come at its onset");
        assertEquals(base.split()[0], noFinal.split()[0], 0.0, "nor in the current before it");
        assertEquals(base.split()[1], noFinal.split()[1], 0.0);
        assertEquals(base.split()[4], noFinal.split()[4], 0.0, "nor in the drive applied before it");
        assertEquals(base.split()[5], noFinal.split()[5], 0.0);
        var noUnlearned = ResonantListModes.probeRun(arms, p, k, "NOUNL", 1);
        assertTrue(noUnlearned.split()[1] < 1e-6 * Math.max(1e-300, base.split()[1]) + 1e-12 && noUnlearned.split()[3] < 1e-6 * Math.max(1e-300, base.split()[3]) + 1e-12,
                   "the rest's current is nil under NOUNL: " + java.util.Arrays.toString(noUnlearned.split()) + " against " + java.util.Arrays.toString(base.split()));
        assertTrue(base.split()[1] > 0 || base.split()[3] > 0, "and the rest's current under G is not nil: " + java.util.Arrays.toString(base.split()));
        assertTrue(noUnlearned.split()[5] < 1e-6 * Math.max(1e-300, base.split()[5]) + 1e-12 && noUnlearned.split()[7] < 1e-6 * Math.max(1e-300, base.split()[7]) + 1e-12,
                   "the rest's applied drive is nil under NOUNL too: " + java.util.Arrays.toString(noUnlearned.split()));
        assertTrue(base.split()[4] != base.split()[0] && base.split()[6] != base.split()[2], "the drive applied to Y is not the current before the shunt and H: " + java.util.Arrays.toString(base.split()));
        assertThrows(IllegalArgumentException.class, () -> ResonantListModes.probeCond(arms, p, k, "NOSUCH", 1, null));
    }

    /** The grid's and the probe's rows hold the three controls' records beside the five conditions', each the control's own probe. */
    @Test
    void theGridRowsAndTheProbeRowsHoldTheControlRecords() {
        var r = recall();
        var p = tinyPairs();
        int k = firstPassed(p);
        assertTrue(k >= 0, "the tiny draw (seed 13, 5 lists, 2 pairs) has a pair that passed the screen; with none this test would check nothing");
        var arms = ResonantListModes.conditions(r, GX);
        var grid = ResonantListStrict.decodeAll(tinyGridRow().split("\t", -1)[ResonantListModes.gridHeaderFull().split("\t").length - 1]);
        for (String c : ResonantListStrict.CONTROLS) {
            for (double d : ResonantListModes.GRID) {
                assertEquals(ResonantListStrict.at(grid, "G", d).size(), ResonantListStrict.at(grid, c, d).size(), c + " is run on every pair G is run on, at delay " + d);
            }
            var got = ResonantListStrict.at(grid, c, 2).stream().filter(x -> x.pair() == k).findFirst().orElseThrow();
            var want = ResonantListModes.probeRun(arms, p, k, c, 2);
            assertEquals(want.onset(), got.onset(), c);
            assertEquals(want.readout(), got.readout(), c);
            assertArrayEquals(want.split(), got.split(), 0.0, c + " split");
        }
        String probe = ResonantListModes.probeRowFull(p, r, GX, 1, 4, 1, 4);
        var runs = ResonantListStrict.decodeAll(probe.split("\t", -1)[probe.split("\t", -1).length - 1]);
        int passed = Integer.parseInt(probe.split("\t", -1)[4]);
        assertEquals(passed * ResonantListStrict.ALL.length + passed, runs.size());
        for (String c : ResonantListStrict.CONTROLS) {
            assertEquals(passed, ResonantListStrict.at(runs, c, 1).size(), c + " at d_in");
            assertEquals(0, ResonantListStrict.at(runs, c, 4).size(), c + " is not run at d_late: it is read at d_in only");
        }
        assertEquals(passed, ResonantListStrict.at(runs, "G", 4).size());
    }

    /** A probe row's detail with {@code passed} pairs, with the controls' records transferring everywhere or nowhere and carrying the given split. */
    private static String detailWithControls(int passed, boolean late, boolean controlsTransfer, double split) {
        var none = ResonantListStudy.Snap.of(new float[] {.1f, .1f, 0f}, PP, LL);
        var good = ResonantListStudy.Snap.of(new float[] {.8f, .1f, 0f}, PP, LL);
        var win = ResonantListStudy.Snap.of(new float[] {.1f, .8f, 0f}, PP, LL);
        var runs = new java.util.ArrayList<ResonantListStrict.PairRun>();
        for (int k = 0; k < passed; k++) {
            for (String c : ResonantListStrict.ALL) {
                boolean control = java.util.Arrays.asList(ResonantListStrict.CONTROLS).contains(c);
                runs.add(control ? new ResonantListStrict.PairRun(200, k, c, 1.0, controlsTransfer ? good : none, controlsTransfer ? win : none, new int[] {0}, new double[] {split, split, split, split, 2 * split, 2 * split, 2 * split, 2 * split})
                                 : new ResonantListStrict.PairRun(200, k, c, 1.0, none, none, new int[] {0}));
            }
            if (late) {
                runs.add(new ResonantListStrict.PairRun(200, k, "G", 8.0, none, none, new int[] {0}));
            }
        }
        return passed == 0 ? "-" : ResonantListStrict.encodeAll(runs);
    }

    private static String withDetail(String row, String detail) {
        int at = row.lastIndexOf('\t');
        return row.substring(0, at + 1) + detail;
    }

    /** No outcome, count, interval, closure or decision reads a control: the scored look is the same text whatever the three controls recorded. */
    @Test
    void theOutcomeAndTheLookAreUnchangedByAnyValueOfTheThreeControls(@TempDir Path out) throws Exception {
        String base = probeRowOf(200, N, 0, 0, N, 0, N, 0, 0, N, "same");
        double[][] cases = {{0, 0}, {1, 1}, {1, 1e6}};
        String ref = null;
        for (int c = 0; c < cases.length; c++) {
            String row = withDetail(base, detailWithControls(N, true, cases[c][0] == 1, cases[c][1]));
            var judge = ResonantListModes.probeJudgeBoth(out.resolve("c" + c), N, 1, 1, 1.0, 8.0, 1.0, 8.0);
            var look = judge.judge(java.util.Collections.singletonList(row.split("\t", -1)), 1);
            if (ref == null) {
                ref = look.text() + "|" + look.decision();
            } else {
                assertEquals(ref, look.text() + "|" + look.decision(), "controls case " + c);
            }
        }
        assertTrue(ref.contains("outcome T1"), ref);
        // the strict counts the reports and the numeric columns read are those of the five conditions: a control that transfers everywhere changes none of them
        var rowsA = java.util.Collections.singletonList(withDetail(base, detailWithControls(N, true, false, 0)).split("\t", -1));
        var rowsB = java.util.Collections.singletonList(withDetail(base, detailWithControls(N, true, true, 5)).split("\t", -1));
        String a = ResonantListModes.probeReportStrict(rowsA, 1.0, 8.0), b = ResonantListModes.probeReportStrict(rowsB, 1.0, 8.0);
        String marker = "the three controls of lamina-c5b";
        assertTrue(a.contains(marker) && b.contains(marker), "the report carries the controls");
        String declared = "declared on 2026-12-13 after the grid under tag lamina-tud-2 was launched and before its output was read; that grid does not contain them";
        assertTrue(a.contains(declared) && b.contains(declared), "the probe report says when the controls were declared, as the grid report does");
        assertEquals(a.substring(0, a.indexOf(marker)), b.substring(0, b.indexOf(marker)), "everything before the controls is the five conditions' and is the same");
        assertTrue(!a.equals(b), "the controls text itself differs");
        assertTrue(b.contains("NOFINAL (run " + N + ") early-P " + N + ", final-L " + N + ", transfer " + N), b);
        assertTrue(a.contains("NOFINAL (run " + N + ") early-P 0, final-L 0, transfer 0"), a);
    }

    /** A row with the five conditions' records and none of the controls' is refused, as a truncated row is: the detail holds the records the passed pairs make, controls included. */
    @Test
    void aRowWithoutTheControlRecordsIsRefused(@TempDir Path out) {
        String base = probeRowOf(200, N, 0, 0, N, 0, N, 0, 0, N, "same");
        var snap = ResonantListStudy.Snap.of(new float[] {.1f, .1f, 0f}, PP, LL);
        var runs = new java.util.ArrayList<ResonantListStrict.PairRun>();
        for (int k = 0; k < N; k++) {
            for (String c : ResonantListStrict.CONDS) {
                runs.add(new ResonantListStrict.PairRun(200, k, c, 1.0, snap, snap, new int[] {0}));
            }
            runs.add(new ResonantListStrict.PairRun(200, k, "G", 8.0, snap, snap, new int[] {0}));
        }
        String[] row = withDetail(base, ResonantListStrict.encodeAll(runs)).split("\t", -1);
        var judge = ResonantListModes.probeJudgeBoth(out, N, 1, 1, 1.0, 8.0, 1.0, 8.0);
        var e = assertThrows(ControlFailure.class, () -> judge.judge(java.util.Collections.singletonList(row), 1));
        assertTrue(e.getMessage().contains("pair records"), e.getMessage());
        String[] gridRow = strictRow(new int[8], java.util.List.of(), 0, 1).split("\t", -1);
        gridRow[gridRow.length - 1] = ResonantListStrict.encodeAll(java.util.stream.IntStream.range(0, 5 * ResonantListModes.GRID.length).mapToObj(i -> gRun(0, ResonantListStrict.CONDS[i % 5], 1000.0, false, false)).toList());
        assertThrows(ControlFailure.class, () -> ResonantListModes.gridReportStrict(java.util.Collections.singletonList(gridRow)));
    }

    /** The grid report and the scored run's strict-report.txt print the controls, with what they cannot show, and the grid's decisions are those of G alone. */
    @Test
    void theGridReportAndTheStrictReportPrintTheControls() {
        java.util.List<ResonantListStrict.PairRun> runs = new java.util.ArrayList<>(scenario());
        for (double d : ResonantListModes.GRID) {
            for (int k = 0; k < 3; k++) {
                for (String c : ResonantListStrict.CONTROLS) {
                    runs.add(gRun(k, c, d, true, false));
                }
            }
        }
        String withControls = ResonantListModes.gridReportStrict(java.util.Collections.singletonList(strictRow(new int[] {3, 3, 3, 3, 1, 0, 0, 0}, runs, 0, 3).split("\t", -1)));
        String without = ResonantListModes.gridReportStrict(java.util.Collections.singletonList(strictRow(new int[] {3, 3, 3, 3, 1, 0, 0, 0}, scenario(), 0, 3).split("\t", -1)));
        String marker = "the three controls of lamina-c5b";
        assertTrue(withControls.contains(marker) && withControls.contains("declared on 2026-12-13 after the grid under tag lamina-tud-2 was launched and before its output was read; that grid does not contain them"), withControls);
        assertTrue(!withControls.contains("this grid's draws"), "the sentence names the earlier grid, and is true of any grid that prints it: " + withControls);
        assertEquals(without.substring(0, without.indexOf(marker)), withControls.substring(0, withControls.indexOf(marker)), "d_in, d_late and every other line are the same with or without the controls' records");
        assertTrue(withControls.contains("controls at delay 0.0, reported only, of 3 pairs run") && withControls.contains("NOFINAL (run 3) early-P 3, final-L 0, transfer 0"), withControls);
        assertTrue(without.contains("NOFINAL not run") && without.contains("REV not run") && without.contains("NOUNL not run") && !without.contains("NOFINAL (run 0)"), "no control record is not run, not a zero: " + without);
    }
}
