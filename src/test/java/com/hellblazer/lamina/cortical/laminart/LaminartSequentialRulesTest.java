// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.SplittableRandom;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.P_LOWER;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.cpLower;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-x0u: the kit's older sequential rules (the 12-24-36 proportion rule of C1 and C2a, the t rule of C2b and of the C2b redraw) spend alpha
 * across their looks by the function of {@link KitSequential}. The rates are simulations with seeded draws and enough replicates to tell 0.025
 * from 0.06; each test also runs the rule as it was (a fixed 95% interval at every look) and expects the old rate, so a test that could not fail fails.
 */
class LaminartSequentialRulesTest {

    // ------------------------------------------------------------------ the boundaries

    @Test
    void theBoundariesAreKitSequentialsAtTheInformationFractionsOfTheLooks() {
        assertArrayEquals(new double[] {3.3948, 2.4067, 2.0152}, LaminartCapabilityKit.zLooks(12), 1e-3);
        assertEquals(6, LaminartCapabilityKit.zLooks(6).length);
        assertArrayEquals(KitSequential.zBoundaries(new double[] {1 / 6., 2 / 6., 3 / 6., 4 / 6., 5 / 6., 1}, 1000), LaminartCapabilityKit.zLooks(6), 1e-9);
        // the one-sided levels the exact bounds use: 3.4e-4, 8.0e-3, 2.2e-2
        assertEquals(3.43e-4, LaminartCapabilityKit.alphaAt(12, 12), 1e-5);
        assertEquals(8.05e-3, LaminartCapabilityKit.alphaAt(24, 12), 1e-4);
        assertEquals(2.19e-2, LaminartCapabilityKit.alphaAt(36, 12), 1e-4);
        assertThrows(IllegalArgumentException.class, () -> LaminartCapabilityKit.alphaAt(18, 12));
        assertThrows(IllegalArgumentException.class, () -> KitSequential.zAtLooks(new int[] {12, 24}, 36));
    }

    @Test
    void theTMultipliersAreTheTQuantilesOfTheNominalPAndTheRaisedLastOne() {
        double[] z = LaminartCapabilityKit.zLooks(12);
        assertEquals(KitSequential.tMultiplier(z[0], 11), LaminartCapabilityKit.T_BOUND[0], 1e-3);
        assertEquals(KitSequential.tMultiplier(z[1], 23), LaminartCapabilityKit.T_BOUND[1], 1e-3);
        assertEquals(2.0907, KitSequential.tMultiplier(z[2], 35), 1e-3); // raised to 2.100 below
        assertEquals(2.100, LaminartCapabilityKit.T_BOUND[2]);
        assertEquals(LaminartCapabilityKit.T_BOUND[1], LaminartCapabilityKit.tBound(24));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapabilityKit.tBound(18));
    }

    // ------------------------------------------------------------------ proportions

    @Test
    void aRunOfTwelvePassesIsNoLongerMetAtTwelve() {
        assertEquals(0, LaminartCapabilityKit.proportionVerdict(12, 12, 12), "12 of 12 met the bar at its first look under the fixed interval (cpLower .735)");
        assertEquals(0, LaminartCapabilityKit.proportionVerdict(22, 24, 12));
        assertEquals(1, LaminartCapabilityKit.proportionVerdict(23, 24, 12));
        assertEquals(0, LaminartCapabilityKit.proportionVerdict(30, 36, 12));
        assertEquals(1, LaminartCapabilityKit.proportionVerdict(31, 36, 12), "the last look agrees with KitSequential's 31 of 36");
        assertEquals(KitSequential.MIN_PASS, 31);
        assertEquals(-1, LaminartCapabilityKit.proportionVerdict(0, 12, 12));
        assertEquals(0, LaminartCapabilityKit.proportionVerdict(4, 12, 12), "4 of 12 is not clearly failed at the first look's level");
        assertEquals(1, LaminartCapabilityKit.proportionVerdict(36, 36, 12));
        assertEquals(1, cpLower(12, 12) >= P_LOWER ? 1 : 0, "the old rule's first-look verdict");
        assertEquals(0, LaminartCapabilityKit.proportionVerdict(6, 6, 6));
    }

    /** The old rule: the exact 95% bounds at every look, with the looks of {@code step}. */
    private static int oldProportion(int pass, int n) {
        if (cpLower(pass, n) >= P_LOWER) return 1;
        return 1 - cpLower(n - pass, n) < P_LOWER ? -1 : 0;
    }

    /** {met, notMet} frequencies of the rule at a true proportion of the bar. */
    private static double[] proportionRates(int step, boolean spending, int reps, long seed) {
        SplittableRandom r = new SplittableRandom(seed);
        int[] looks = LaminartCapabilityKit.looks(step);
        int met = 0, notMet = 0;
        // the old rule's bounds do not depend on the look; cache them
        int[][] old = new int[looks.length][LaminartCapabilityKit.MAX + 1];
        for (int k = 0; k < looks.length; k++) for (int p = 0; p <= looks[k]; p++) old[k][p] = oldProportion(p, looks[k]);
        for (int rep = 0; rep < reps; rep++) {
            int pass = 0, prev = 0;
            for (int k = 0; k < looks.length; k++) {
                for (int i = prev; i < looks[k]; i++) if (r.nextDouble() < P_LOWER) pass++;
                prev = looks[k];
                int v = spending ? LaminartCapabilityKit.proportionVerdict(pass, looks[k], step) : old[k][pass];
                if (v == 1) { met++; break; }
                if (v == -1) { notMet++; break; }
            }
        }
        return new double[] {(double) met / reps, (double) notMet / reps};
    }

    /**
     * At a true pass proportion equal to the bar the rule's chance of a MET is its type I error, nominally 0.025. The fixed interval gave 0.036
     * (looks at 12, 24, 36) and 0.042 (every 6, as C1's offset and decay families); spending gives 0.022 and 0.013 (300,000 replicates, standard
     * error 0.0003). The exact bound is discrete, so the spent rate is below the nominal one.
     */
    @Test
    void spendingKeepsTheChanceOfAFalseMetAtOrBelowItsNominalRate() {
        for (int step : new int[] {12, 6}) {
            double[] before = proportionRates(step, false, 300_000, 31 + step), after = proportionRates(step, true, 300_000, 61 + step);
            assertTrue(before[0] > 0.033, "the test can fail: the fixed interval's rate at step " + step + " is " + before[0]);
            assertTrue(after[0] <= 0.025 + 0.002, "MET rate with spending at step " + step + ": " + after[0]);
            assertTrue(after[0] > 0.01, "the rule does cross at the bar: " + after[0]);
            assertTrue(after[1] <= 0.025 + 0.003, "NOT-MET rate with spending at step " + step + ": " + after[1]);
        }
    }

    // ------------------------------------------------------------------ the t rule

    /** Null runs of 36 standard normal differences; the share whose t first crosses a boundary upward and downward over the looks 12, 24, 36. */
    private static double[] tRates(int runs, double[] bounds, long seed) {
        Random rng = new Random(seed);
        int up = 0, down = 0;
        double[] x = new double[36];
        for (int run = 0; run < runs; run++) {
            for (int i = 0; i < 36; i++) x[i] = rng.nextGaussian();
            for (int k = 0; k < 3; k++) {
                double t = KitSequential.pairedT(x, 12 * (k + 1));
                if (t >= bounds[k]) { up++; break; }
                if (t <= -bounds[k]) { down++; break; }
            }
        }
        return new double[] {(double) up / runs, (double) down / runs};
    }

    /**
     * One contrast at mean zero: the share that cross above is the chance of declaring it above zero. The t quantile at each look (2.201, 2.069,
     * 2.030) gave 0.054 (both sides 0.109); the spent multipliers give 0.0250 (10^6 runs, standard error 0.00016), the last raised so that the
     * two-sided rate is 0.0500.
     */
    @Test
    void spendingKeepsTheChanceOfAFalseCrossingAtItsNominalRatePerContrast() {
        double[] before = tRates(1_000_000, new double[] {2.201, 2.069, 2.030}, 5), after = tRates(1_000_000, LaminartCapabilityKit.T_BOUND, 5);
        assertTrue(before[0] > 0.05, "the test can fail: the fixed 95% interval gives " + before[0]);
        assertTrue(before[0] + before[1] > 0.10, "two-sided " + (before[0] + before[1]));
        assertTrue(after[0] <= 0.0255 && after[0] >= 0.0245, "above-zero rate with spending: " + after[0]);
        assertTrue(after[0] + after[1] <= 0.0505, "two-sided rate with spending: " + (after[0] + after[1]));
    }

    @Test
    void theRecordedC2bSamplesSpendTheirMultiplierAtTheirLook() {
        // a contrast with mean 1 and sd 0.1 over 12: t = 34.6, met at the first look; mean 0.1 and sd 1: t = 0.35, undecided until the cap
        List<double[]> strong = new ArrayList<>(), weak = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            double s = i % 2 == 0 ? 1 : -1;
            strong.add(new double[] {2 + .1 * s, 1 + .1 * s, 0 + .1 * s});
            weak.add(new double[] {.1 + s, .1 + s, .1 + s});
        }
        assertEquals(1, LaminartCapabilityKit.c2bVerdict(strong));
        assertEquals(0, LaminartCapabilityKit.c2bVerdict(weak));
        double se = KitSequential.sd(strong.stream().mapToDouble(row -> row[0]).toArray(), 12) / Math.sqrt(12);
        var c = LaminartCapabilityKit.c2bIntervals(strong)[0];
        assertEquals(LaminartCapabilityKit.T_BOUND[0] * se, c.mean() - c.lo(), 1e-9, "the interval is the first look's multiplier times the standard error");
    }

    // ------------------------------------------------------------------ the recorded verdicts

    private static final Path OUT = Path.of("docs/laminart/capability/out");
    static final String[] RECORDS = {"c2b-redraw-core5-cg4.txt", "c2b3-core5-cg4.txt", "confirm-g11n125.txt", "core5-cg4.txt", "core5-sweep-and-scramble.txt",
                                     "jho-c1c4-k6.txt", "jho-c2b3-k6.txt", "lever-drop-and-c2b-diag.txt"};

    /**
     * The recorded blocks of the older rules, rescored from their samples. Each block's old verdict re-derives from its own samples (so the
     * parse is checked against the file) and the rescored record in docs equals a fresh rescoring.
     */
    @Test
    void theRecordedVerdictsRescoreFromTheirSamples() throws IOException {
        List<String> now = new ArrayList<>();
        now.add(LaminartRuleRescore.HEADER);
        int blocks = 0, metToUndecided = 0, metKept = 0, notMetKept = 0, notMetUndecided = 0;
        for (String f : RECORDS) {
            for (var r : LaminartRuleRescore.scan(OUT.resolve(f))) {
                assertEquals(r.recorded(), r.old(), f + ":" + r.line() + " the recorded verdict re-derives from the samples");
                now.add(r.tsv());
                blocks++;
                if (r.old().equals("MET") && r.neu().equals("MET")) metKept++;
                else if (r.old().equals("MET")) { assertEquals("UNDECIDED", r.neu(), r.tsv()); metToUndecided++; }
                else if (r.neu().equals("NOT MET")) notMetKept++;
                else { assertEquals("UNDECIDED", r.neu(), r.tsv()); notMetUndecided++; }
            }
        }
        assertTrue(blocks >= 30, "non-vacuity: " + blocks + " recorded blocks were rescored");
        assertTrue(metToUndecided >= 10 && metKept >= 3 && notMetKept >= 8, "MET to undecided " + metToUndecided + ", MET kept " + metKept + ", NOT MET kept " + notMetKept + ", NOT MET undecided " + notMetUndecided);
        assertEquals(now, Files.readAllLines(OUT.resolve("rescored-older-rules.tsv")), "the rescored record is the current rescoring");
    }
}
