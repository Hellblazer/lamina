// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.stats;

import com.hellblazer.lamina.stats.SeedStreams.Stream;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reference values come from scipy.stats (binom.sf, norm.ppf) and the Wilson formula evaluated in double, computed
 * 2026-12-12 for the lamina numerical practice review.
 */
class TestStatsTest {

    @Test
    void wilsonMatchesReferenceValues() {
        assertEquals(0.738, TestStats.wilsonLower95(18, 20), 5e-4, "one-sided 95% lower bound, 18 of 20");
        assertEquals(0.881, TestStats.wilsonLower95(20, 20), 5e-4, "one-sided 95% lower bound, 20 of 20");
        assertEquals(0.699, TestStats.wilson(18, 20).lo(), 5e-4, "two-sided 95% lower bound, 18 of 20");
        assertTrue(TestStats.wilsonLower95(59, 100) > 0.5, "59 of 100 clears a 0.5 bar one-sided");
        assertTrue(TestStats.wilsonLower95(58, 100) < 0.5, "58 of 100 does not");
        var w = TestStats.wilson(0, 10);
        assertEquals(0.0, w.lo(), 0.0);
        assertTrue(w.hi() > 0.25 && w.hi() < 0.35, "0 of 10 upper bound " + w.hi());
    }

    @Test
    void countGatePowerMatchesExactBinomial() {
        assertEquals(0.206, TestStats.powerOfCountGate(20, 18, 0.80), 5e-4);
        assertEquals(0.405, TestStats.powerOfCountGate(20, 18, 0.85), 5e-4);
        assertEquals(0.677, TestStats.powerOfCountGate(20, 18, 0.90), 5e-4);
        assertEquals(0.925, TestStats.powerOfCountGate(20, 18, 0.95), 5e-4);
        assertEquals(1.0, TestStats.binomialUpperTail(5, 0, 0.3), 0.0);
        assertEquals(0.0, TestStats.binomialUpperTail(5, 6, 0.3), 0.0);
    }

    @Test
    void requiredRunsForPointNineAgainstPointSeven() {
        // Two-sided alpha .05 (each side .025), power .8: 31 runs, pass at 27 or more.
        var g = TestStats.requiredRuns(0.7, 0.9, 0.025, 0.8, 200);
        assertNotNull(g);
        assertEquals(31, g.n());
        assertEquals(27, g.kMin());
        assertTrue(g.size() <= 0.025 && g.power() >= 0.8, g.toString());
    }

    @Test
    void holmAndBenjaminiHochberg() {
        double[] p = {0.01, 0.04, 0.03, 0.005};
        assertArrayEquals(new boolean[] {true, false, false, true}, TestStats.holm(p, 0.05));
        assertArrayEquals(new boolean[] {true, true, true, true}, TestStats.benjaminiHochberg(p, 0.05));
        assertArrayEquals(new boolean[] {false, false}, TestStats.holm(new double[] {0.2, 0.06}, 0.05));
    }

    @Test
    void multiplicityReportsUseOriginalOrderAndIncludeTies() {
        double[] p = {0.034, 0.01, 0.50, 0.01};
        assertArrayEquals(new boolean[] {false, true, false, true}, TestStats.holm(p, 0.05));
        assertArrayEquals(new boolean[] {true, true, false, true}, TestStats.benjaminiHochberg(p, 0.05));
        assertArrayEquals(new double[] {0.034, 0.01, 0.50, 0.01}, p);
    }

    @Test
    void pairedBootstrapAndEquivalence() {
        int n = 30;
        double[] base = new double[n], shifted = new double[n], same = new double[n];
        var r = SeedStreams.rng("stats-selftest", "base", Stream.TEST, 0);
        for (int i = 0; i < n; i++) {
            base[i] = r.nextDouble();
            shifted[i] = base[i] + 0.1 + 0.01 * (r.nextDouble() - 0.5);
            same[i] = base[i] + 0.002 * (r.nextDouble() - 0.5);
        }
        var d = TestStats.pairedDifference(shifted, base, 0.95, 4000, 7);
        assertTrue(d.lo() > 0.09 && d.hi() < 0.11, "paired shift of .1: " + d);
        assertTrue(d.above(0));
        assertTrue(TestStats.equivalent(same, base, 0.01, 4000, 7), "a .002 jitter is within .01");
        assertFalse(TestStats.equivalent(shifted, base, 0.01, 4000, 7), "a .1 shift is not within .01");
        assertEquals(d, TestStats.pairedDifference(shifted, base, 0.95, 4000, 7), "same seed, same interval");
    }

    @Test
    void seedStreamsReproduceCartwordSeeds() {
        // CartwordCapability.seedFor(test + salt, i), evaluated verbatim with an empty salt.
        assertEquals(5363967216913659816L, SeedStreams.seed("W1", 0));
        assertEquals(4268818606817460783L, SeedStreams.seed("W2a", 7));
        assertEquals(3153754960804424453L, SeedStreams.seed("W1cal", 3), "the calibration salt appended to the name");
    }

    @Test
    void consecutiveSeedsPreserveOrderAndWraparound() {
        assertArrayEquals(new long[] {5000L, 5001L, 5002L}, SeedStreams.consecutive(5000L, 3));
        assertArrayEquals(new long[] {Long.MAX_VALUE, Long.MIN_VALUE}, SeedStreams.consecutive(Long.MAX_VALUE, 2));
        assertArrayEquals(new long[0], SeedStreams.consecutive(5000L, 0));
    }

    @Test
    void laminartSeedsMatchTheLegacySceneAndSettingStreams() {
        for (long seed : new long[] {0, 20261212L, Long.MAX_VALUE}) {
            for (int i : new int[] {0, 700, 950}) {
                var expectedScene = new Random(seed * 1_000_003L + i * 7919L + 17);
                var expectedSetting = new Random((seed * 7919 + i) * 0x9E3779B97F4A7C15L);
                var scene = SeedStreams.laminartSceneRng(seed, i);
                var setting = SeedStreams.laminartSettingRng(seed, i);
                for (int draw = 0; draw < 10; draw++) {
                    assertEquals(expectedScene.nextLong(), scene.nextLong());
                    assertEquals(expectedSetting.nextLong(), setting.nextLong());
                }
            }
        }
    }

    @Test
    void kg14FieldSeedsKeepTheirPulseNoiseOffset() {
        assertEquals(0x6b6731340005L, SeedStreams.kg14NoiseSeed(5));
        assertEquals(0x6b673133ffffL, SeedStreams.kg14NoiseSeed(-1));
    }

    @Test
    void seedStreamsAreDisjointAndStable() {
        Set<Long> seen = new HashSet<>();
        for (Stream s : Stream.values())
            for (String c : new String[] {"a", "ab", "b"})
                for (int i = 0; i < 200; i++) assertTrue(seen.add(SeedStreams.seed("exp", c, s, i)), s + " " + c + " " + i);
        assertNotEquals(SeedStreams.seed("e", "ab", Stream.TEST, 0), SeedStreams.seed("ea", "b", Stream.TEST, 0),
                        "separators keep split names apart");
        assertEquals(SeedStreams.seed("exp", "a", Stream.TEST, 5), SeedStreams.seed("exp", "a", Stream.TEST, 5));
    }
}
