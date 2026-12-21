// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.stats;

import com.hellblazer.lamina.cortical.laminart.KitSequential;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** History checks from saved counts and declared rules. Cartword's corrected TSVs are replayed in CartwordCapabilityTest. */
class SavedGateReplayTest {

    private static final Path P4_RECORDS = Path.of("docs/list-parse/performance/records/p4-alpha-spending");
    private static final String P4_RUN = "/p4seq-learned-working-cap2016.txt";
    private static final int P4_BLOCK = 96;
    private static final int P4_CAP = 2016;
    private static final Pattern P4_LOOK = Pattern.compile(
        "\\s+L=(\\d+) noise=(\\S+) block (\\d+) n=(\\d+) exact (\\d+) (.+) at z (\\S+) half-width (\\S+)");

    private record P4Cell(String record, int length, boolean noisy) {}
    private record P4Count(int k, int n) {}

    @Test
    void p4ReplayDistinguishesStopsFromLastRecordedLooks() throws IOException {
        int[] looks = IntStream.rangeClosed(1, P4_CAP / P4_BLOCK).map(look -> look * P4_BLOCK).toArray();
        double[] lookZ = KitSequential.zAtLooks(looks, P4_CAP);
        Map<P4Cell, P4Count> stops = new HashMap<>();
        for (String record : new String[] {"held" + P4_RUN, "aftercue" + P4_RUN}) {
            stops.putAll(replayP4Run(record, lookZ));
        }
        assertEquals(8, stops.size(), "four completed cells under each noise reading");

        int incomplete = 0;
        var rows = Files.readAllLines(P4_RECORDS.resolve("rescored.tsv"));
        for (String row : rows.subList(1, rows.size())) {
            String[] f = row.split("\t");
            var cell = new P4Cell(f[0], Integer.parseInt(f[1]), Double.parseDouble(f[2]) > 0);
            var old = new P4Count(Integer.parseInt(f[4]), Integer.parseInt(f[3]));
            var count = new P4Count(Integer.parseInt(f[9]), Integer.parseInt(f[8]));
            var fixed = TestStats.wilson(old.k(), old.n(), 1.959964);
            double z = lookZ[count.n() / P4_BLOCK - 1];
            var spent = TestStats.wilson(count.k(), count.n(), z);
            assertEquals(f[5], printedP4Interval(fixed), row);
            assertEquals(Boolean.toString(p4Meets(cell, fixed)), f[6], row);
            assertEquals(f[10], String.format(Locale.ROOT, "%.3f", z), row);
            assertEquals(f[11], printedP4Interval(spent), row);
            assertEquals(Boolean.toString(p4Meets(cell, spent)), f[12], row);

            if (f[7].equals("stopped")) {
                assertEquals(count, stops.remove(cell), row);
            } else {
                assertEquals("not reached", f[7], row);
                assertEquals(old, count, row);
                assertFalse(p4Stops(count, spent), row);
                // new_meets describes the last recorded look here. The spent rule never issued a verdict for this row.
                incomplete++;
            }
        }
        assertTrue(stops.isEmpty(), "each completed cell appears in the rescored table");
        assertEquals(16, incomplete, "last-look diagnostics in the rescored table");
    }

    private static Map<P4Cell, P4Count> replayP4Run(String record, double[] lookZ) throws IOException {
        Map<P4Cell, P4Count> last = new HashMap<>();
        for (String line : Files.readAllLines(P4_RECORDS.resolve(record))) {
            var match = P4_LOOK.matcher(line);
            if (!match.matches()) continue;
            var cell = new P4Cell(record, Integer.parseInt(match.group(1)), Double.parseDouble(match.group(2)) > 0);
            int look = Integer.parseInt(match.group(3));
            var count = new P4Count(Integer.parseInt(match.group(5)), Integer.parseInt(match.group(4)));
            assertEquals(look * P4_BLOCK, count.n(), line);
            var previous = last.put(cell, count);
            if (previous == null) {
                assertEquals(1, look, line);
            } else {
                assertEquals(previous.n() + P4_BLOCK, count.n(), line);
                var previousInterval = TestStats.wilson(previous.k(), previous.n(), lookZ[look - 2]);
                assertFalse(p4Stops(previous, previousInterval), "previous look already stopped before " + line);
            }
            double z = lookZ[look - 1];
            var bounds = TestStats.wilson(count.k(), count.n(), z);
            assertEquals(match.group(6), printedP4Interval(bounds), line);
            assertEquals(match.group(7), String.format(Locale.ROOT, "%.3f", z), line);
            assertEquals(match.group(8), String.format(Locale.ROOT, "%.4f", halfWidth(bounds)), line);
        }
        for (var entry : last.entrySet()) {
            var count = entry.getValue();
            var bounds = TestStats.wilson(count.k(), count.n(), lookZ[count.n() / P4_BLOCK - 1]);
            assertTrue(p4Stops(count, bounds), entry.getKey().toString());
        }
        return last;
    }

    private static double halfWidth(TestStats.Interval bounds) {
        return (bounds.hi() - bounds.lo()) / 2;
    }

    private static boolean p4Stops(P4Count count, TestStats.Interval bounds) {
        return halfWidth(bounds) <= 0.02 || count.n() >= P4_CAP;
    }

    private static boolean p4Meets(P4Cell cell, TestStats.Interval bounds) {
        if (!cell.noisy()) return bounds.p() >= 0.95;
        if (cell.record().startsWith("aftercue/")) return overlaps(bounds, 0.998, 1.000);
        return cell.length() == 4 ? overlaps(bounds, 0.979, 0.989) : overlaps(bounds, 0.882, 0.909);
    }

    private static String printedP4Interval(TestStats.Interval bounds) {
        return String.format(Locale.ROOT, "%.3f [%.3f, %.3f]", bounds.p(), bounds.lo(), bounds.hi());
    }

    private static boolean overlaps(TestStats.Interval bounds, double lo, double hi) {
        return bounds.hi() >= lo && bounds.lo() <= hi;
    }

    @Test
    void fillingInReplaysTheDeclaredLowerBoundGate() {
        // docs/fillingin/capability-run.txt, F1 through F3b and the no-gate F1 ablation.
        fillingIn("F1", 21, 24, "[0.690, 0.957]", false);
        fillingIn("F2", 24, 24, "[0.862, 1.000]", true);
        fillingIn("F1 no gate", 0, 24, "[0.000, 0.138]", false);
        fillingIn("F3a", 127, 138, "[0.863, 0.955]", true);
        fillingIn("F3b", 17, 17, "[0.816, 1.000]", true);
        // The no-gate F3 rows report bounds only.
        assertEquals("[0.163, 0.301]", fillingBounds(TestStats.wilsonWithScaledZSquared(31, 138, 1.96)));
        assertEquals("[0.010, 0.270]", fillingBounds(TestStats.wilsonWithScaledZSquared(1, 17, 1.96)));

        // docs/fillingin/laminart-run-score12.txt, the LAMINART F1 and F2 rows.
        fillingIn("LAMINART F1", 24, 24, "[0.862, 1.000]", true);
        fillingIn("LAMINART F2", 24, 24, "[0.862, 1.000]", true);

        // docs/fillingin/laminart-run-score3-cap10000.txt, D1 and both LAMINART checkpoints.
        fillingIn("F3a D1 reference", 122, 138, "[0.820, 0.927]", true);
        fillingIn("F3a cap 2500", 105, 138, "[0.683, 0.824]", false);
        fillingIn("F3a cap 10000", 121, 138, "[0.812, 0.922]", true);
        fillingIn("F3b D1 reference", 16, 17, "[0.730, 0.990]", true);
        fillingIn("F3b cap 2500", 16, 17, "[0.730, 0.990]", true);
        fillingIn("F3b cap 10000", 17, 17, "[0.816, 1.000]", true);
    }

    private static void fillingIn(String row, int k, int n, String printed, boolean holds) {
        var range = TestStats.wilsonWithScaledZSquared(k, n, 1.96);
        assertEquals(printed, fillingBounds(range), row);
        assertEquals(holds, range.lo() >= 0.70f, row);
    }

    private static String fillingBounds(TestStats.Interval interval) {
        return String.format(Locale.ROOT, "[%.3f, %.3f]", interval.lo(), interval.hi());
    }

    private record MaskingState(int exact, int total, double medianLo, double medianHi, double minimum,
                                TestStats.Interval order, List<TestStats.Interval> noise) {}

    @Test
    void maskingStateReplaysTheIntervalBarAgainstTheReference() throws IOException {
        var lines = Files.readAllLines(Path.of("docs/masking-field/rdr-099/capability/states/states-seed5.txt"));
        var reference = maskingState(lines, "W(0)");
        var state = maskingState(lines, "d = 0.03");
        assertEquals(reference.total(), state.total(), "same number of exact-order prompts");
        assertEquals(reference.exact(), state.exact(), "exact same");
        assertTrue(state.medianHi() < reference.medianLo(), "margin(end) median worse");
        assertTrue(state.minimum() < reference.minimum(), "margin minimum down");
        assertTrue(overlaps(state.order(), reference.order().lo(), reference.order().hi()), "order indistinguishable");

        boolean noiseBetter = false;
        boolean noiseWorse = false;
        for (int level = 0; level < reference.noise().size(); level++) {
            var baseline = reference.noise().get(level);
            var measured = state.noise().get(level);
            assertTrue(overlaps(measured, baseline.lo(), baseline.hi()), "noise indistinguishable at index " + level);
            noiseBetter |= measured.lo() > baseline.hi();
            noiseWorse |= measured.hi() < baseline.lo();
        }

        // The archived margin endpoints and minima supply the margin comparison.
        boolean marginBetter = state.medianLo() > reference.medianHi() && state.minimum() >= reference.minimum();
        boolean orderBetter = state.order().lo() > reference.order().hi();
        int improvements = (marginBetter ? 1 : 0) + (orderBetter ? 1 : 0) + (noiseBetter && !noiseWorse ? 1 : 0);
        boolean meetsBar = state.exact() >= reference.exact() && improvements >= 2;
        String barPrefix = "d = 0.03";
        String barMarker = "bar (interval rule): ";
        String barRow = lines.stream().filter(line -> line.startsWith(barPrefix) && line.contains(barMarker)).findFirst().orElseThrow();
        assertEquals(barRow.substring(barRow.indexOf(barMarker) + barMarker.length()), meetsBar ? "MET" : "not met");
    }

    private static MaskingState maskingState(List<String> lines, String label) {
        var heading = Pattern.compile("^" + Pattern.quote(label)
                                      + "\\s+exact (\\d+)/(\\d+) \\| margin\\(end\\) median \\S+ \\[([^,]+), ([^\\]]+)\\] min (\\S+)");
        var interval = Pattern.compile("\\| (?:order|noise \\d+%) (\\S+ \\[[^\\]]+\\]) \\((\\d+)/(\\d+)");
        var row = lines.stream().filter(line -> heading.matcher(line).find()).findFirst().orElseThrow();
        var h = heading.matcher(row);
        assertTrue(h.find(), label);
        var saved = interval.matcher(row);
        var bounds = new ArrayList<TestStats.Interval>();
        while (saved.find()) {
            var measured = TestStats.wilson(Integer.parseInt(saved.group(2)), Integer.parseInt(saved.group(3)), 1.96);
            assertEquals(saved.group(1), String.format(Locale.ROOT, "%.4f [%.4f, %.4f]", measured.p(), measured.lo(), measured.hi()),
                         label + " " + saved.group());
            bounds.add(measured);
        }
        assertEquals(4, bounds.size(), label + " order and three noise intervals");
        return new MaskingState(Integer.parseInt(h.group(1)), Integer.parseInt(h.group(2)), Double.parseDouble(h.group(3)),
                                Double.parseDouble(h.group(4)), Double.parseDouble(h.group(5)), bounds.getFirst(),
                                bounds.subList(1, bounds.size()));
    }
}
