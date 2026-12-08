// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Criterion;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Line;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The start rule: the counting-start table against the weights committed in
 * docs/laminart/rdr-096/probes/bistability/summary.txt, and the regenerated starts against the seeds, sources, weights
 * and start-distances in the same file. It reads the committed .gz states (no run).
 */
class Rdr097StartsTest {

    static final Path SUMMARY = Rdr096BistabilityProbe.summary(Rdr096BistabilityProbe.ROOT);

    static Map<String, Map<Integer, Line>> summary() { return Rdr097Starts.summary(SUMMARY); }

    // ---------------------------------------------------------------- the counting-start table

    @Test
    void theDeclaredCountingStartsAreRdr097sTable() {
        assertArrayEquals(new int[] {1, 2, 3}, Rdr097Starts.COUNTING.get("FIG4"));
        assertArrayEquals(new int[] {1}, Rdr097Starts.COUNTING.get("FIG5"));
        assertArrayEquals(new int[] {2}, Rdr097Starts.COUNTING.get("G1"));
        assertArrayEquals(new int[] {1, 2, 3}, Rdr097Starts.COUNTING.get("G2"));
        assertArrayEquals(new int[] {1, 2}, Rdr097Starts.COUNTING.get("G3"));
        assertEquals(5, Rdr097Starts.COUNTING.size());
    }

    @Test
    void theTableIsWhatTheCommittedVariantWeightsGiveForEveryCriterion() {
        var summary = summary();
        for (Criterion c : Rdr097Measures.CRITERIA) {
            assertArrayEquals(Rdr097Starts.COUNTING.get(c.group()), Rdr097Starts.counting(summary, c.stims()),
                              c.id() + " reads " + c.stims() + ": the starts whose variant weight is below 0.5 on every one");
        }
    }

    @Test
    void theVariantWeightsAreThoseOfResearch7() {
        var s = summary();
        // stimulus: start 1, 2, 3 (dyad_rdr/097-research-7 (a))
        Map<String, double[]> table = new java.util.LinkedHashMap<>();
        table.put("FIG1_LOW_FLANKERS", new double[] {.867, .021, 0});
        table.put("FIG1_LOW_ALONE", new double[] {0, .133, .796});
        table.put("FIG1_HIGH_FLANKERS", new double[] {.326, .324, .496});
        table.put("FIG1_HIGH_ALONE", new double[] {0, .164, .496});
        table.put("FIG3A", new double[] {.164, .236, .786});
        table.put("FIG3B", new double[] {.405, .057, .034});
        table.put("FIG3C", new double[] {.263, .012, .231});
        table.put("FIG4", new double[] {0, .058, .079});
        table.put("FIG5", new double[] {0, .528, .667});
        table.put("FIG4_ATT_OFF", new double[] {0, .163, 0});
        table.put("FIG5_ATT_OFF", new double[] {0, .006, 0});
        assertEquals(11, s.size());
        for (var e : table.entrySet()) {
            for (int k = 1; k <= 3; k++) {
                assertEquals(e.getValue()[k - 1], s.get(e.getKey()).get(k).variantWeight(), 6e-4, e.getKey() + " start " + k);
            }
        }
    }

    @Test
    void aStartWhoseVariantWeightIsHalfOrMoreDoesNotCount() {
        var summary = Map.of("A", Map.of(1, new Line("A", 1, 0, "variant:A@0.5000,printed:B@0.5000", 0),
                                         2, new Line("A", 2, 0, "variant:A@0.4999,printed:B@0.5001", 0),
                                         3, new Line("A", 3, 0, "printed:B@1.0000", 0)));
        assertArrayEquals(new int[] {2, 3}, Rdr097Starts.counting(summary, List.of("A")), "0.5 does not count, below does");
        assertEquals(.5, Line.variantWeight("variant:A@0.2000,printed:B@0.5,variant:C@0.3000"), 1e-12, "variant weights add; printed ones do not");
        // a criterion over two stimuli: the start must count on both
        var two = Map.of("A", Map.of(1, new Line("A", 1, 0, "variant:A@0.1", 0), 2, new Line("A", 2, 0, "variant:A@0.1", 0), 3, new Line("A", 3, 0, "variant:A@0.1", 0)),
                         "B", Map.of(1, new Line("B", 1, 0, "variant:B@0.9", 0), 2, new Line("B", 2, 0, "variant:B@0.1", 0), 3, new Line("B", 3, 0, "variant:B@0.6", 0)));
        assertArrayEquals(new int[] {2}, Rdr097Starts.counting(two, List.of("A", "B")));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Starts.counting(two, List.of("A", "C")));
    }

    @Test
    void theAttentionOffStartsKeepTheirOwnWeightsAndAreNotInTheTable() {
        var s = summary();
        // no tiered measure reads an attention-off curve (A is from rest only); their weights stay recorded
        assertEquals(0, s.get("FIG4_ATT_OFF").get(1).variantWeight(), 0);
        assertEquals(.163, s.get("FIG4_ATT_OFF").get(2).variantWeight(), 6e-4);
        assertEquals(.006, s.get("FIG5_ATT_OFF").get(2).variantWeight(), 6e-4);
        for (Criterion c : Rdr097Measures.CRITERIA) assertFalse(c.stims().stream().anyMatch(n -> n.endsWith("_ATT_OFF")), c.id());
    }

    // ---------------------------------------------------------------- the starts

    @Test
    void startZeroIsNotUsedAndOnlyRestAndStarts1To3Exist() {
        assertThrows(IllegalArgumentException.class, () -> Rdr097Starts.Start.ofIndex(4));
        assertEquals(4, Rdr097Starts.Start.values().length);
        assertEquals(0, Rdr097Starts.Start.REST.index());
        assertFalse(Rdr097Starts.Start.REST.probe());
        assertTrue(Rdr097Starts.Start.START3.probe());
        assertEquals(Rdr097Starts.Start.START2, Rdr097Starts.Start.parse("start2"));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Starts.regenerate(Rdr096Step0.stim("FIG4"), 0));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Starts.regenerate(Rdr096Step0.stim("FIG4"), 4));
    }

    @Test
    void everyRegeneratedStartMatchesTheCommittedSeedSourcesWeightsAndStartDistance() {
        var summary = summary();
        int checked = 0;
        for (Stim stim : Rdr096Step0.CALIBRATION) {
            for (int k : Rdr097Starts.PROBE_STARTS) {
                Line line = summary.get(stim.name()).get(k);
                var mix = Rdr097Starts.regenerate(stim, k);
                String where = stim.name() + " start " + k;
                assertEquals(line.seed(), mix.seed(), where + " seed");
                assertEquals(line.sources(), Rdr097Starts.sourcesText(mix), where + " sources and weights");
                double d = Rdr097Starts.startDistance(stim, k, mix);
                assertEquals(String.format(Locale.ROOT, "%.4f", line.startDistance()), String.format(Locale.ROOT, "%.4f", d),
                             where + ": the start's distance from printed rest is summary.txt's start-distance");
                assertEquals(line.variantWeight(), Line.variantWeight(Rdr097Starts.sourcesText(mix)), 0, where);
                checked++;
            }
        }
        assertEquals(33, checked, "11 stimuli, starts 1 to 3");
    }

    @Test
    void aRegeneratedStartIsTheSameEveryTime() {
        var stim = Rdr096Step0.stim("FIG5");
        var a = Rdr097Starts.regenerate(stim, 2);
        var b = Rdr097Starts.regenerate(stim, 2);
        for (int i = 0; i < a.state().length; i++) assertArrayEquals(a.state()[i], b.state()[i], "array " + i);
    }
}
