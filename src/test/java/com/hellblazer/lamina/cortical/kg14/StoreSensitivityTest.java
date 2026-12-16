// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreSensitivityTest {
    @Test
    void onlyTheMeanMustReplayEveryListWithSilentControls() {
        assertTrue(StoreSensitivity.passesGuard("mean", 10, 10, 0, 0));
        assertFalse(StoreSensitivity.passesGuard("mean", 9, 10, 0, 0));
        assertFalse(StoreSensitivity.passesGuard("mean", 10, 9, 0, 0));
        assertFalse(StoreSensitivity.passesGuard("mean", 10, 10, 1, 0));
        assertFalse(StoreSensitivity.passesGuard("mean", 10, 10, 0, 1));
        for (String arm : new String[] {"unit", "f2"}) {
            assertTrue(StoreSensitivity.passesGuard(arm, 0, 0, 1, 1));
        }
    }

    @Test
    @Tag("slow")
    void pilotReplaysTheMeanAndSummarizesEachListOnceAcrossTwins() {
        var draw = StoreSensitivity.recall(100);
        assertTrue(draw.guarded());
        var rows = draw.report().lines().toList();
        assertTrue(rows.contains("recall\t100\tmean\ttrue\t10\t10\t0\t0"));
        assertEquals(30, rows.stream().filter(line -> line.startsWith("list\t")).count());
        for (String arm : new String[] {"mean", "unit", "f2"}) {
            var ratios = new java.util.HashMap<String, Double>();
            int reversed = 0;
            for (String row : rows) {
                String[] c = row.split("\t");
                if (!c[0].equals("taps") || !c[4].equals(arm)) continue;
                ratios.putIfAbsent(c[2], Double.valueOf(c[7]));
                reversed += Integer.parseInt(c[9]);
            }
            var sorted = ratios.values().stream().sorted().toList();
            assertEquals(10, sorted.size());
            double median = (sorted.get(4) + sorted.get(5)) / 2;
            assertTrue(rows.contains("tapSummary\t100\t" + arm + "\t10\t" + median + "\t" + reversed));
            if (!arm.equals("mean")) {
                String[] counts = rows.stream().filter(line -> line.startsWith("recall\t100\t" + arm + "\t"))
                                      .findFirst().orElseThrow().split("\t");
                assertTrue(rows.contains("recallDelta\t100\t" + arm + "\t" + (Integer.parseInt(counts[4]) - 10)
                                         + "\t" + (Integer.parseInt(counts[5]) - 10)));
            }
        }
    }

    /** Compare the motor-coupled probes with an independent reading that stops at +10. */
    @Test
    @Tag("slow")
    void transferUsesTheFixedScreenAndEachArmsOwnRows() {
        var r = ListRecall.standard(MotorParams.working()).withSteps(500);
        var p = ResonantListModes.prepare(13, 5, 2, r, ResonantList.G_X, ResonantListModes.B1_STEPS, true);
        // b1 is only for screening. An empty array makes accidental reuse in a probe fail.
        var screened = new ResonantListModes.Pairs(p.draw(), p.t(), new float[0], p.fates().clone(), p.spu());
        var rows = StoreSensitivity.transfer(screened, r).report().lines().toList();
        var g = new ResonantList(r, ResonantList.G_X, ResonantListModes.G);
        var mean = ListRecallStudy.learnStore(p.t(), ListRecallStudy::window, ListParseParams.published(), null, null);
        var arms = StoreSensitivity.stores(p.t(), mean, new StringBuilder());
        assertEquals(9, rows.stream().filter(row -> row.startsWith("transfer\t")).count());
        assertEquals(9L * p.fates().length, rows.stream().filter(row -> row.startsWith("pair\t")).count());
        assertTrue(java.util.Arrays.asList(p.fates()).contains(ResonantListStudy.Fate.PASSED));
        for (int d : new int[] {0, 2, 8}) {
            int baseline = 0;
            for (var arm : arms) {
                int scored = 0, early = 0, late = 0, hits = 0;
                for (int k = 0; k < p.fates().length; k++) {
                    var fate = p.fates()[k];
                    boolean onset = false, readout = false;
                    if (fate != ResonantListStudy.Fate.SCREENED_OUT) scored++;
                    if (fate == ResonantListStudy.Fate.PASSED) {
                        var probe = g.probe(p.t().frozen(), arm.rows(), p.draw().prefixes()[k], p.finalItem(k), d, p.spu());
                        onset = ResonantListStudy.strictLead(probe.atOnset().c(), p.chunksOfP(k));
                        readout = ResonantListStudy.strictLead(probe.atReadout().c(), p.chunksOfL(k));
                        if (onset) early++;
                        if (readout) late++;
                        if (onset && readout) hits++;
                    }
                    String line = "pair\t13\t" + k + "\t" + arm.name() + "\t" + d + "\t" + fate + "\t" + onset + "\t" + readout;
                    assertTrue(rows.contains(line), line);
                }
                if (arm.name().equals("mean")) baseline = hits;
                String line = "transfer\t13\t" + arm.name() + "\t" + d + "\t" + scored + "\t" + early
                              + "\t" + late + "\t" + hits + "\t" + (hits - baseline);
                assertTrue(rows.contains(line), line);
            }
        }
    }
}
