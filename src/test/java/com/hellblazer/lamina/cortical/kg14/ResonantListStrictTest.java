// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;

import com.hellblazer.lamina.cortical.kg14.ResonantListStrict.PairRun;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy.OnsetClass;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy.ReadoutClass;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy.Snap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The strict reading of criterion (c) (lamina-tud, README "Readings fixed after acceptance", 2026-12-13): the strict winner on chunk vectors, the snapshot's
 * classes, the per-pair record, and the d_in, d_late and (c-iv) rules, all on vectors and counts, with no field run.
 */
class ResonantListStrictTest {

    static final int[] P = {0}, L = {1};

    private static float[] v(float p, float l, float other) {
        return new float[] {p, l, other};
    }

    /** Legacy: the early and readout readings as {@code ResonantListModes.transfer} reads them. */
    private static boolean legacy(float[] early, float[] readout, int[] p, int[] l) {
        return ResonantListStudy.leads(early, p) && ResonantListStudy.leads(readout, l);
    }

    private static boolean strict(float[] early, float[] readout, int[] p, int[] l) {
        return ResonantListStudy.strictLead(early, p) && ResonantListStudy.strictLead(readout, l);
    }

    // ------------------------------------------------------------------ the strict winner

    /** A constant tie of P and L within 1e-5: the legacy reading counts a transfer at both snapshots; strictly neither leads. */
    @Test
    void aConstantTieIsALegacyTransferAndNotAStrictOne() {
        float[] c = v(.8f, .799995f, .01f);
        assertTrue(legacy(c, c, P, L));
        assertFalse(strict(c, c, P, L));
        assertFalse(ResonantListStudy.strictLead(c, P), "5e-6 is not more than 1e-5");
        assertFalse(ResonantListStudy.strictLead(c, L));
    }

    /** P below the floor at the onset but within 1e-5 of L above it: legacy counts P as leading; strictly P is not above the floor. */
    @Test
    void aPBelowTheFloorWithinTheTieOfAnLAboveItIsLegacyOnly() {
        float[] early = v(.199999f, .200004f, 0f), readout = v(.01f, .9f, 0f);
        assertTrue(legacy(early, readout, P, L));
        assertFalse(strict(early, readout, P, L));
        assertFalse(ResonantListStudy.strictLead(early, P), ".199999 is not above the floor");
        assertTrue(ResonantListStudy.strictLead(readout, L));
    }

    /** A chunk tied with P at the early snapshot: P's twin (same label) pools into P and the transfer is strict; an unrelated chunk is a tie and the transfer is legacy only. */
    @Test
    void aTwinOfPPoolsIntoPAndAnUnrelatedTiedChunkDoesNot() {
        float[] early = v(.8f, .1f, .8f), readout = v(.01f, .9f, 0f);
        assertTrue(legacy(early, readout, P, L));
        assertTrue(strict(early, readout, new int[] {0, 2}, L), "chunk 2 is P's twin: it is one of P's committed chunks");
        assertTrue(legacy(early, readout, new int[] {0, 2}, L));
        assertFalse(strict(early, readout, P, L), "chunk 2 is unrelated: P does not lead strictly");
    }

    /** The pool is the largest value over all of the target's chunks, not its first. */
    @Test
    void theTargetsValueIsTheLargestOfItsPooledChunks() {
        assertTrue(ResonantListStudy.strictLead(v(.3f, .5f, .8f), new int[] {0, 2}), "the twin holds the largest value, above the rival");
        assertFalse(ResonantListStudy.strictLead(v(.3f, .5f, .8f), P), "without the twin P is below the rival");
        assertTrue(ResonantListStudy.strictLead(v(.8f, .79f, .1f), new int[] {2, 0}), "the order of the pooled chunks does not matter");
    }

    /** Nothing above the floor at the onset, then L decisive at readout: neither reading has a transfer, and L is the late leader. */
    @Test
    void noOnsetWinnerIsNoTransferButTheLateLIsDecisive() {
        float[] early = v(.11f, .13f, .1f), readout = v(.01f, .9f, 0f);
        assertFalse(legacy(early, readout, P, L));
        assertFalse(strict(early, readout, P, L));
        assertTrue(ResonantListStudy.strictLead(readout, L), "L leads strictly at readout whatever the onset was");
        assertEquals(ReadoutClass.NONE, Snap.of(early, P, L).cls());
        assertEquals(ReadoutClass.L, Snap.of(readout, P, L).cls());
    }

    /** P leads at the onset and still leads at readout: retained, and not a transfer. */
    @Test
    void aPThatLeadsAtBothSnapshotsIsRetainedAndNotATransfer() {
        float[] early = v(.8f, .01f, .0f), readout = v(.7f, .05f, .0f);
        assertFalse(strict(early, readout, P, L));
        assertFalse(legacy(early, readout, P, L));
        var onset = Snap.of(early, P, L);
        var end = Snap.of(readout, P, L);
        assertTrue(onset.pLeads() && end.pLeads(), "P leads at onset and at readout: reported as retained");
        assertEquals(ReadoutClass.P, end.cls());
    }

    /** The margin is the double difference of the float values; exactly 1e-5 does not lead. */
    @Test
    void theMarginIsReadInDoubleAndMustExceed1e5() {
        float hi = .5f, lo = Math.nextDown(.5f); // one float step apart: about 3e-8
        assertFalse(ResonantListStudy.strictLead(v(hi, lo, 0f), P));
        float big = .5f, far = .5f - 2e-5f;
        assertTrue(ResonantListStudy.strictLead(v(big, far, 0f), P), "2e-5 apart leads strictly");
        assertTrue(ResonantListStudy.strictLead(v(.200001f, 0f, 0f), P), "just above the floor with no rival leads");
        assertFalse(ResonantListStudy.strictLead(v(.2f, 0f, 0f), P), "at the floor is not above it");
    }

    /** A missing, NaN or infinite chunk value is T0, never a quiet false. */
    @Test
    void aNonFiniteOrMissingChunkValueIsT0() {
        assertThrows(ResonantListModes.ControlFailure.class, () -> ResonantListStudy.strictLead(v(Float.NaN, .1f, 0f), P));
        assertThrows(ResonantListModes.ControlFailure.class, () -> ResonantListStudy.strictLead(v(.5f, Float.POSITIVE_INFINITY, 0f), P));
        assertThrows(ResonantListModes.ControlFailure.class, () -> ResonantListStudy.strictLead(null, P));
        assertThrows(ResonantListModes.ControlFailure.class, () -> ResonantListStudy.strictLead(new float[0], P));
        assertThrows(ResonantListModes.ControlFailure.class, () -> Snap.of(v(.5f, Float.NaN, 0f), P, L));
    }

    // ------------------------------------------------------------------ the snapshot's classes

    @Test
    void aSnapshotIsClassifiedByItsLargestChunkStrictly() {
        assertEquals(ReadoutClass.P, Snap.of(v(.8f, .1f, .1f), P, L).cls());
        assertEquals(ReadoutClass.L, Snap.of(v(.1f, .8f, .1f), P, L).cls());
        assertEquals(ReadoutClass.OTHER, Snap.of(v(.1f, .1f, .8f), P, L).cls());
        assertEquals(ReadoutClass.TIE, Snap.of(v(.8f, .8f, .1f), P, L).cls(), "a tie between P and L above the floor");
        assertEquals(ReadoutClass.TIE, Snap.of(v(.8f, .799995f, .1f), P, L).cls(), "within 1e-5 is a tie");
        assertEquals(ReadoutClass.NONE, Snap.of(v(.15f, .1f, .19f), P, L).cls(), "nothing above .2");
        assertEquals(OnsetClass.LEADS, Snap.of(v(.8f, .1f, .1f), P, L).onset());
        assertEquals(OnsetClass.ABOVE_NOT_LEADING, Snap.of(v(.5f, .8f, .1f), P, L).onset());
        assertEquals(OnsetClass.AT_OR_BELOW_FLOOR, Snap.of(v(.2f, .8f, .1f), P, L).onset());
    }

    /** L tied at the top and L above the floor without leading are told apart, and neither is L leading. */
    @Test
    void lTiedAtTheTopAndLAboveTheFloorNotLeadingAreReportedApart() {
        var tied = Snap.of(v(.8f, .799995f, .1f), P, L);
        assertTrue(tied.lTiedAtTop() && !tied.lAboveNotLeading() && !tied.lLeads());
        var above = Snap.of(v(.8f, .5f, .1f), P, L);
        assertTrue(above.lAboveNotLeading() && !above.lTiedAtTop() && !above.lLeads());
        var leads = Snap.of(v(.1f, .8f, .1f), P, L);
        assertTrue(!leads.lTiedAtTop() && !leads.lAboveNotLeading() && leads.lLeads());
        var low = Snap.of(v(.8f, .15f, .1f), P, L);
        assertTrue(!low.lTiedAtTop() && !low.lAboveNotLeading(), "L at or below the floor is neither");
    }

    @Test
    void theMarginsAreDoubleDifferences() {
        // values whose float difference and double difference differ: .7f - .2f is .5 in float and 0.4999999850988388 in double
        float a = .7f, b = .2f;
        assertTrue((double) (a - b) != (double) a - (double) b, "the choice of values separates the float and the double difference");
        var s = Snap.of(v(a, b, .05f), P, L);
        assertEquals((double) a - (double) b, s.marginP(), 0.0);
        assertEquals((double) b - (double) a, s.marginL(), 0.0);
        assertTrue(s.marginP() != (double) (a - b), "the margin is not the float difference");
    }

    /** {@code strictLead} and the {@code Snap} readings are one rule: over a battery of vectors, including ties at, above and below 1e-5 and at the floor, they agree for both targets. */
    @Test
    void strictLeadAndTheSnapAgreeOnABatteryOfVectors() {
        float[][] battery = {v(.8f, .1f, 0f), v(.1f, .8f, 0f), v(.8f, .799995f, 0f), v(.8f, .79998f, 0f), v(.2f, .1f, 0f), v(.200001f, .1f, 0f), v(.199999f, .200004f, 0f), v(.5f, .5f, .5f),
                             v(.3f, .1f, .29999f), v(.3f, .1f, .3f), v(.1f, .1f, .1f), v(.9f, .9f, .1f), v(.30001f, .3f, 0f), v(.3f, .30002f, 0f)};
        for (float[] c : battery) {
            var s = Snap.of(c, P, L);
            assertEquals(ResonantListStudy.strictLead(c, P), s.pLeads(), java.util.Arrays.toString(c));
            assertEquals(ResonantListStudy.strictLead(c, L), s.lLeads(), java.util.Arrays.toString(c));
        }
    }

    // ------------------------------------------------------------------ the per-pair record

    private static PairRun run(int seed, int pair, String cond, double delay, float[] early, float[] readout, int... performed) {
        return new PairRun(seed, pair, cond, delay, Snap.of(early, P, L), Snap.of(readout, P, L), performed);
    }

    @Test
    void aPairRunRoundTripsThroughItsTextAndKeepsEveryReading() {
        var r = run(11, 3, "SELF", 0.5, v(.8f, .1f, .05f), v(.1f, .9f, .3f), 2, 1, 4);
        var back = PairRun.decode(r.encode());
        assertEquals(r.seed(), back.seed());
        assertEquals(r.pair(), back.pair());
        assertEquals(r.cond(), back.cond());
        assertEquals(r.delay(), back.delay(), 0.0);
        assertEquals(r.onset(), back.onset());
        assertEquals(r.readout(), back.readout());
        assertArrayEquals(r.performed(), back.performed());
        assertTrue(back.strictEarlyP() && back.strictFinalL() && back.transfer());
        var none = run(11, 4, "G", 0, v(.1f, .1f, .1f), v(.1f, .1f, .1f));
        assertEquals(0, PairRun.decode(none.encode()).performed().length, "no performance is recorded as none");
        assertEquals(List.of(r, none).size(), ResonantListStrict.decodeAll(ResonantListStrict.encodeAll(List.of(r, none))).size());
        assertEquals(0, ResonantListStrict.decodeAll(ResonantListStrict.encodeAll(List.of())).size());
    }

    @Test
    void theTsvLineCarriesTheColumnsOfThePerPairRecord() {
        var r = run(11, 3, "G", 1.0, v(.8f, .1f, .05f), v(.1f, .9f, .3f), 2, 1);
        String[] h = PairRun.TSV_HEADER.split("\t"), l = r.tsv().split("\t");
        assertEquals(h.length, l.length);
        assertEquals("strict_early_P", h[4]);
        assertEquals("true", l[4]);
        assertEquals("strict_final_L", h[5]);
        assertEquals("true", l[5]);
        assertEquals("readout_class", h[7]);
        assertEquals("L", l[7]);
        assertEquals("motor_order", h[h.length - 9]);
        assertEquals("2_1", l[l.length - 9]);
        assertEquals("current_before_shunt_committed_before", h[h.length - 8]);
        for (int q = 1; q <= 8; q++) {
            assertEquals("NA", l[l.length - q], "a record with no split says NA, not zero, in every one of its eight columns");
        }
        var withSplit = new PairRun(11, 3, "G", 1.0, r.onset(), r.readout(), new int[] {2, 1}, new double[] {1.5, .25, 3.5, .125, 15, 2.5, 35, 1.25}).tsv().split("\t");
        assertEquals(h.length, withSplit.length);
        String[] names = {"current_before_shunt_committed_before", "current_before_shunt_rest_before", "current_before_shunt_committed_after", "current_before_shunt_rest_after",
                          "applied_to_Y_committed_before", "applied_to_Y_rest_before", "applied_to_Y_committed_after", "applied_to_Y_rest_after"};
        String[] values = {"1.5", "0.25", "3.5", "0.125", "15.0", "2.5", "35.0", "1.25"};
        for (int q = 0; q < 8; q++) {
            assertEquals(names[q], h[h.length - 8 + q], "column " + q);
            assertEquals(values[q], withSplit[withSplit.length - 8 + q], names[q]);
        }
    }

    /** lamina-c5b: the read-back split rides in the record's text, an older record without it still reads, and a split of the wrong length is refused. */
    @Test
    void theReadBackSplitRoundTripsAndAnOlderRecordWithoutItStillDecodes() {
        var base = run(11, 3, "REV", 0.5, v(.8f, .1f, .05f), v(.1f, .9f, .3f), 2, 1);
        double[] eight = {1.5, .25, 3.5, .125, 15, 2.5, 35, 1.25};
        var r = new PairRun(11, 3, "REV", 0.5, base.onset(), base.readout(), new int[] {2, 1}, eight);
        assertArrayEquals(eight, PairRun.decode(r.encode()).split(), 0.0);
        assertEquals(null, PairRun.decode(base.encode()).split(), "no split is no split");
        String old = String.join(",", java.util.Arrays.copyOf(base.encode().split(",", -1), 11));
        assertEquals(null, PairRun.decode(old).split());
        assertEquals("REV", PairRun.decode(old).cond());
        assertEquals(1, ResonantListStrict.decodeAll(ResonantListStrict.encodeAll(List.of(r))).size());
        assertEquals(-1, ResonantListStrict.encodeAll(List.of(r)).indexOf(';'), "a split adds no record separator");
        assertThrows(IllegalArgumentException.class, () -> new PairRun(1, 1, "G", 0, base.onset(), base.readout(), new int[0], new double[] {1, 2, 3}));
        assertThrows(IllegalArgumentException.class, () -> new PairRun(1, 1, "G", 0, base.onset(), base.readout(), new int[0], new double[] {1, 2, 3, 4}), "four values are the first design's split, not this one's");
    }

    /** lamina-c5b: a record whose field count is neither the older nor the present one is refused, not read as a shorter or longer record. */
    @Test
    void aRecordOfAnyOtherFieldCountIsRefused() {
        var base = run(11, 3, "REV", 0.5, v(.8f, .1f, .05f), v(.1f, .9f, .3f), 2, 1);
        String[] f = base.encode().split(",", -1);
        assertEquals(12, f.length, "a record carries the eleven fields and the split, which is '-' when none was recorded");
        for (int n : new int[] {1, 5, 10}) {
            String shorter = String.join(",", java.util.Arrays.copyOf(f, n));
            assertThrows(IllegalArgumentException.class, () -> PairRun.decode(shorter), n + " fields");
        }
        assertEquals(11, PairRun.OLD_FIELDS);
        assertEquals(12, PairRun.FIELDS);
        assertEquals("REV", PairRun.decode(String.join(",", java.util.Arrays.copyOf(f, 11))).cond(), "the older length reads");
        assertEquals("REV", PairRun.decode(base.encode()).cond(), "the present length reads");
        assertThrows(IllegalArgumentException.class, () -> PairRun.decode(base.encode() + ",-"), "thirteen fields");
        assertThrows(IllegalArgumentException.class, () -> PairRun.decode(base.encode() + ",-,-"), "fourteen fields");
    }

    /** lamina-c5b: the conditions of the records are the five and then the three controls, which are named and ordered. */
    @Test
    void theControlsFollowTheFiveConditions() {
        assertArrayEquals(new String[] {"NOFINAL", "REV", "NOUNL"}, ResonantListStrict.CONTROLS);
        assertEquals(8, ResonantListStrict.ALL.length);
        for (int q = 0; q < 5; q++) {
            assertEquals(ResonantListStrict.CONDS[q], ResonantListStrict.ALL[q]);
        }
        for (int q = 0; q < 3; q++) {
            assertEquals(ResonantListStrict.CONTROLS[q], ResonantListStrict.ALL[5 + q]);
        }
    }

    /** A record whose current before the shunt is the four values given and whose applied drive is ten times them, so the two cannot be taken for each other. */
    private static PairRun withSplit(int pair, String cond, double delay, boolean earlyP, boolean finalL, double... current) {
        var r = run(1, pair, cond, delay, earlyP ? v(.8f, .1f, 0f) : v(.1f, .1f, 0f), finalL ? v(.1f, .9f, 0f) : v(.9f, .1f, 0f));
        double[] split = null;
        if (current.length > 0) {
            split = new double[2 * current.length];
            for (int q = 0; q < current.length; q++) {
                split[q] = current[q];
                split[current.length + q] = 10 * current[q];
            }
        }
        return new PairRun(1, pair, cond, delay, r.onset(), r.readout(), r.performed(), split);
    }

    /** lamina-c5b: the controls' counts at a delay are over the pairs each control was run on, beside G's, with the pairs each gains and loses against G; the split is the mean per pair. */
    @Test
    void theControlsTextCountsEachControlBesideGAndMeansTheSplit() {
        var runs = List.of(withSplit(0, "G", 1, true, true, 2, 1, 4, 3), withSplit(1, "G", 1, true, false, 4, 3, 8, 5),
                           withSplit(0, "NOFINAL", 1, true, false), withSplit(1, "NOFINAL", 1, true, false),
                           withSplit(0, "REV", 1, true, true, 1, 1, 1, 1), withSplit(1, "REV", 1, true, true, 3, 3, 3, 3),
                           withSplit(0, "NOUNL", 1, false, false, 2, 0, 4, 0), withSplit(1, "NOUNL", 1, true, false, 4, 0, 8, 0));
        assertArrayEquals(new int[] {2, 1, 1, 2}, ResonantListStrict.counts(runs, "G", 1));
        assertArrayEquals(new int[] {2, 0, 0, 2}, ResonantListStrict.counts(runs, "NOFINAL", 1));
        assertArrayEquals(new double[] {6, 4, 12, 8, 60, 40, 120, 80, 2}, ResonantListStrict.splitSums(runs, "G", 1), 0.0);
        assertEquals(0.0, ResonantListStrict.splitSums(runs, "NOFINAL", 1)[8], 0.0, "no split recorded for NOFINAL");
        String t = ResonantListStrict.controlsText(runs, 1);
        assertTrue(t.contains("of 2 pairs run: G early-P 2, final-L 1, transfer 1"), t);
        assertTrue(t.contains("NOFINAL (run 2) early-P 2, final-L 0, transfer 0, against G +0 -1"), t);
        assertTrue(t.contains("REV (run 2) early-P 2, final-L 2, transfer 2, against G +1 -0"), t);
        assertTrue(t.contains("NOUNL (run 2) early-P 1, final-L 0, transfer 0, against G +0 -1"), t);
        String[] lines = t.split("\n");
        assertEquals(3, lines.length, t);
        assertTrue(lines[1].startsWith("read-back current before the shunt and the H factor at delay 1.0"), lines[1]);
        assertTrue(lines[2].startsWith("read-back drive applied to Y, after the shunt and the H factor, at delay 1.0"), lines[2]);
        assertTrue(lines[1].contains("; G 3.000, 2.000; 6.000, 4.000 (2 pairs)") && lines[2].contains("; G 30.00, 20.00; 60.00, 40.00 (2 pairs)"), t);
        assertTrue(lines[1].contains("NOFINAL not recorded") && lines[2].contains("NOFINAL not recorded"), t);
        assertTrue(lines[1].contains("REV 2.000, 2.000; 2.000, 2.000 (2 pairs)") && lines[2].contains("REV 20.00, 20.00; 20.00, 20.00 (2 pairs)"), t);
        assertTrue(lines[1].contains("NOUNL 3.000, 0.000; 6.000, 0.000 (2 pairs)") && lines[2].contains("NOUNL 30.00, 0.000; 60.00, 0.000 (2 pairs)"), t);
        assertTrue(t.contains("reported only"), t);
        assertTrue(ResonantListStrict.controlsText(runs, 8).contains("no pair run"), "a delay with no pair run is said so");
        var onlyG = List.of(withSplit(0, "G", 1, true, true, 1, 1, 1, 1));
        String notRun = ResonantListStrict.controlsText(onlyG, 1);
        assertTrue(notRun.contains("NOFINAL not run; REV not run; NOUNL not run") && !notRun.contains("(run 0)"), "a control with no record was not run, and no zero is printed for it: " + notRun);
        assertEquals(0, ResonantListStrict.switches(runs, "NOFINAL", 8)[0]);
    }

    // ------------------------------------------------------------------ d_in, d_late, (c-iv)

    static final double[] GRID = ResonantListModes.GRID;

    @Test
    void dInIsTheFirstDelayAtNinetyFivePercentStrictTransfersAndDLateTheFirstLaterDelayWithLAtMostFivePercentAtReadout() {
        int[] transfers = {0, 0, 40, 40, 40, 20, 0, 0};
        int[] finalL = {10, 20, 40, 40, 30, 4, 2, 0};
        var d = ResonantListStrict.dInDLate(GRID, transfers, finalL, 40);
        assertEquals(1.0, d[0], "d_in: the first delay with 38 of 40");
        assertEquals(16.0, d[1], "d_late: the first delay above d_in with L strictly leading in at most 2 of 40; 8 has 4");
        int[] none = new int[8];
        var n = ResonantListStrict.dInDLate(GRID, none, finalL, 40);
        assertEquals(-1.0, n[0]);
        assertEquals(-1.0, n[1], "no d_in, so no d_late");
        var open = ResonantListStrict.dInDLate(GRID, transfers, new int[] {10, 20, 40, 40, 30, 20, 10, 10}, 40);
        assertEquals(-1.0, open[1], "L never closes: no d_late in the grid");
    }

    /** Closure is L losing, not P returning: a window in which L still leads strictly is not closed even when no transfer is made. */
    @Test
    void theWindowClosesWhenLLosesNotWhenTheTransferStopsCounting() {
        int[] transfers = {40, 40, 0, 0, 0, 0, 0, 0};
        int[] finalL = {40, 40, 40, 40, 40, 40, 40, 40};
        assertEquals(-1.0, ResonantListStrict.dInDLate(GRID, transfers, finalL, 40)[1]);
        var closes = ResonantListStrict.dInDLate(GRID, transfers, new int[] {40, 40, 40, 40, 1, 0, 0, 0}, 40);
        assertEquals(4.0, closes[1]);
    }

    @Test
    void theMissesAreInTheDenominator() {
        int[] transfers = {19, 19, 19, 19, 19, 19, 19, 19};
        assertEquals(-1.0, ResonantListStrict.dInDLate(GRID, transfers, new int[8], 25)[0], "19 of 25 scored is below 95%");
        assertEquals(0.0, ResonantListStrict.dInDLate(GRID, transfers, new int[8], 20)[0], "19 of 20 is 95%");
    }

    @Test
    void theLateTableCrossesTheOnsetClassWithTheReadoutClassAndSetsLTiedAndLAboveApart() {
        var runs = List.of(run(1, 0, "G", 8, v(.8f, .1f, 0f), v(.1f, .9f, 0f)),          // P leads, then L
                           run(1, 1, "G", 8, v(.8f, .1f, 0f), v(.8f, .799995f, 0f)),     // P leads, then a tie with L at the top
                           run(1, 2, "G", 8, v(.5f, .8f, 0f), v(.8f, .5f, 0f)),          // P above floor not leading, then P ahead of L above floor
                           run(1, 3, "G", 8, v(.1f, .1f, 0f), v(.1f, .1f, 0f)));         // nothing either time
        String t = ResonantListStrict.lateTable(runs);
        String[] lines = t.split("\n");
        assertEquals("onset class \\ readout class\tfinal P\tL\tOTHER\tTIE\tNONE", lines[0]);
        assertEquals("P strictly leads\t0\t1\t0\t1\t0", lines[1]);
        assertEquals("P above .2, not leading (contested)\t1\t0\t0\t0\t0", lines[2]);
        assertEquals("P at or below .2\t0\t0\t0\t0\t1", lines[3]);
        assertEquals("P leads at both snapshots: 0; P gained the lead between snapshots: 1 (two snapshots do not show a trajectory)", lines[4].strip());
        assertEquals("L tied at the top (not leading strictly): 1; L above the floor and not leading: 1", lines[5].strip());
        assertTrue(!t.contains("silent") && !t.contains("absent") && !t.contains("return") && !t.contains("retain"), "below .2 proves neither; two snapshots show no trajectory");
        var kept = ResonantListStrict.lateTable(List.of(run(1, 0, "G", 8, v(.8f, .1f, 0f), v(.9f, .1f, 0f))));
        assertTrue(kept.contains("P leads at both snapshots: 1; P gained the lead between snapshots: 0"), kept);
        var low = ResonantListStrict.lateTable(List.of(run(1, 0, "G", 8, v(.1f, .1f, 0f), v(.9f, .1f, 0f))));
        assertTrue(low.contains("P leads at both snapshots: 0; P gained the lead between snapshots: 1"), "P at or below .2 at onset and final P is a gain: " + low);
    }

    @Test
    void switchesAndTheCapturedCrossTabCountPairsBySeedAndPair() {
        var runs = List.of(run(1, 0, "G", 1, v(.8f, .1f, 0f), v(.1f, .9f, 0f)), run(1, 0, "C1", 1, v(.8f, .1f, 0f), v(.9f, .1f, 0f)),
                           run(1, 1, "G", 1, v(.8f, .1f, 0f), v(.9f, .1f, 0f)), run(1, 1, "C1", 1, v(.8f, .1f, 0f), v(.1f, .9f, 0f)),
                           run(2, 0, "G", 1, v(.1f, .1f, 0f), v(.1f, .1f, 0f)), run(2, 0, "C1", 1, v(.1f, .1f, 0f), v(.1f, .9f, 0f)));
        assertArrayEquals(new int[] {1, 1}, ResonantListStrict.switches(runs, "C1", 1), "seed 1 pair 1 gained, seed 1 pair 0 lost; seed 2 pair 0 is not a transfer in either");
        assertArrayEquals(new int[] {1, 1, 1, 0}, ResonantListStrict.capture(runs, "C1", 1), "C1: early-P and final-L {both 1, P only 1, L only 1, neither 0}");
        assertEquals(1, ResonantListStrict.transfers(runs, "G", 1));
        assertEquals(2, ResonantListStrict.finalL(runs, "C1", 1));
    }
}
