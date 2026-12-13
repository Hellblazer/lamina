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
        assertEquals("motor_order", h[h.length - 1]);
        assertEquals("2_1", l[l.length - 1]);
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
