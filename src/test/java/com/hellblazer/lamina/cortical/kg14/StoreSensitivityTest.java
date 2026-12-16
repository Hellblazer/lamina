// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreSensitivityTest {
    /** Reduced draw, same clocks and gain across arms. Verify pairing and the fixed b1 screen. */
    @Test
    @Tag("slow")
    void transferKeepsAllFatesAndDoesNotOverwriteB1() {
        var r = ListRecall.standard(MotorParams.working()).withSteps(500);
        var p = ResonantListModes.prepare(13, 5, 2, r, ResonantList.G_X, 500, true);
        var original = p.rows().clone();
        var report = StoreSensitivity.transfer(p, r).report();
        assertArrayEquals(original, p.rows());
        int scored = 0, passed = 0;
        for (int k = 0; k < p.fates().length; k++) {
            if (p.fates()[k] != ResonantListStudy.Fate.SCREENED_OUT) scored++;
            if (p.fates()[k] == ResonantListStudy.Fate.PASSED) passed++;
            for (String arm : new String[] {"mean", "unit", "f2"}) {
                for (int d : new int[] {0, 2, 8}) {
                    String key = "pair\t13\t" + k + "\t" + arm + "\t" + d + "\t" + p.fates()[k] + "\t";
                    assertEquals(1, report.lines().filter(line -> line.startsWith(key)).count(), key);
                }
            }
        }
        assertTrue(passed > 0, "exercise actual transfer probes");
        var summaries = report.lines().filter(line -> line.startsWith("transfer\t")).toList();
        assertEquals(9, summaries.size());
        int baseline = 0;
        for (String row : summaries) {
            String[] cells = row.split("\t");
            assertEquals(scored, Integer.parseInt(cells[4]));
            int hits = Integer.parseInt(cells[7]);
            if (cells[2].equals("mean")) baseline = hits;
            assertEquals(hits - baseline, Integer.parseInt(cells[8]));
            assertTrue(hits <= Integer.parseInt(cells[5]) && hits <= Integer.parseInt(cells[6]));
        }
    }
}
