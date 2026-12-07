// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 power control (Phase 1 Step 0): the kernel-draw reading. Seeds 1 to 8 draw each digitized kernel entry
 * uniformly between its FLOOR and CEILING readings; a zero entry reads 0. Also pins that the refactored loader reads
 * every kernel at every {@link Bin} exactly as before.
 */
class LaminartKernelDrawTest {

    static final String[] NAMES = {"h-v1-r1-k1", "h-v1-r2-k2", "h-v2-r1-k1", "h-v2-r2-k2", "w-minus-r1-k1", "w-minus-r2-k1",
                                   "w-plus-r1-k1", "w-plus-r2-k1"};

    /** SHA-256 over every file's weights at CENTRE, FLOOR, CEILING, ZERO_AT_HALF, from the loader before the refactor. */
    static final String ALL_KERNELS_ALL_BINS = "57c4868124050e56e813a7444777a9cb203cbfbc5fdbf0b03a948f72f13817ef";

    @Test
    void theLoaderReadsEveryKernelAtEveryBinAsBefore() {
        var all = new ArrayList<double[]>();
        for (String n : NAMES) for (Bin b : Bin.values()) all.add(LaminartData.kernel(n, b).w());
        assertEquals(ALL_KERNELS_ALL_BINS, LaminartParamsTest.sha(all.toArray(new double[0][])));
    }

    @Test
    void oneSeedGivesIdenticalKernelsOnTwoCalls() {
        for (int seed = 1; seed <= 8; seed++) for (String n : NAMES) {
            assertArrayEquals(LaminartData.kernelDraw(n, seed).w(), LaminartData.kernelDraw(n, seed).w(), n + " seed " + seed);
        }
    }

    @Test
    void everyEntryLiesBetweenItsFloorAndCeilingReadingsAndEveryZeroEntryIsZero() {
        int zeros = 0, drawn = 0;
        for (String n : NAMES) {
            double[] floor = LaminartData.kernel(n, Bin.FLOOR).w(), ceil = LaminartData.kernel(n, Bin.CEILING).w();
            for (int seed = 1; seed <= 8; seed++) {
                var k = LaminartData.kernelDraw(n, seed);
                assertEquals(LaminartData.kernel(n, Bin.CENTRE).n(), k.n(), n);
                for (int i = 0; i < k.w().length; i++) {
                    boolean zeroEntry = floor[i] == 0 && ceil[i] == 0; // an entry of index > 0 has ceil >= d > 0
                    if (zeroEntry) {
                        assertEquals(0, k.w()[i], 0, n + " seed " + seed + " entry " + i);
                        zeros++;
                    } else {
                        assertTrue(floor[i] <= k.w()[i] && k.w()[i] <= ceil[i],
                                   n + " seed " + seed + " entry " + i + ": " + floor[i] + " <= " + k.w()[i] + " <= " + ceil[i]);
                        drawn++;
                    }
                }
            }
        }
        assertTrue(zeros > 0, "the kernels have zero entries: " + zeros);
        assertTrue(drawn > 1000, "and drawn entries: " + drawn);
    }

    @Test
    void theDrawIsUniformOverTheBinNotPinnedToAnEdgeOrTheCentre() {
        double sum = 0;
        int n = 0, low = 0, high = 0, cells = 0;
        for (String name : NAMES) {
            double[] floor = LaminartData.kernel(name, Bin.FLOOR).w(), ceil = LaminartData.kernel(name, Bin.CEILING).w();
            for (int seed = 1; seed <= 8; seed++) {
                double[] w = LaminartData.kernelDraw(name, seed).w();
                for (int i = 0; i < w.length; i++) {
                    if (floor[i] == 0 && ceil[i] == 0) continue;
                    double u = (w[i] - floor[i]) / (ceil[i] - floor[i]);
                    sum += u;
                    n++;
                    if (u < .1) low++;
                    if (u > .9) high++;
                }
                cells++;
            }
        }
        assertEquals(.5, sum / n, .02, "mean position in the bin over " + n + " entries");
        assertEquals(.1, low / (double) n, .02, "share in the lowest tenth");
        assertEquals(.1, high / (double) n, .02, "share in the highest tenth");
        assertEquals(64, cells);
    }

    @Test
    void twoSeedsGiveDifferentKernels() {
        for (String n : NAMES) for (int a = 1; a <= 8; a++) for (int b = a + 1; b <= 8; b++) {
            assertFalse(java.util.Arrays.equals(LaminartData.kernelDraw(n, a).w(), LaminartData.kernelDraw(n, b).w()),
                        n + " seeds " + a + " and " + b);
        }
    }

    @Test
    void theFilesOfOneSeedAreDrawnFromDifferentStreams() {
        // w-minus-r1-k1 and w-plus-r1-k1 have the same size; the same u per entry would show as the same position in the bin
        double[] fa = LaminartData.kernel("w-minus-r1-k1", Bin.FLOOR).w(), ca = LaminartData.kernel("w-minus-r1-k1", Bin.CEILING).w();
        double[] fb = LaminartData.kernel("w-plus-r1-k1", Bin.FLOOR).w(), cb = LaminartData.kernel("w-plus-r1-k1", Bin.CEILING).w();
        double[] a = LaminartData.kernelDraw("w-minus-r1-k1", 1).w(), b = LaminartData.kernelDraw("w-plus-r1-k1", 1).w();
        assertEquals(a.length, b.length);
        int same = 0, both = 0;
        for (int i = 0; i < a.length; i++) {
            if ((fa[i] == 0 && ca[i] == 0) || (fb[i] == 0 && cb[i] == 0)) continue;
            both++;
            if (Math.abs((a[i] - fa[i]) / (ca[i] - fa[i]) - (b[i] - fb[i]) / (cb[i] - fb[i])) < 1e-12) same++;
        }
        assertTrue(both > 20);
        assertTrue(same < both / 10, "same position in the bin on " + same + " of " + both);
    }

    @Test
    void theDrawDoesNotDependOnCallOrderOrThread() {
        var forward = new HashMap<String, double[]>();
        for (int seed = 1; seed <= 8; seed++) for (String n : NAMES) forward.put(n + seed, LaminartData.kernelDraw(n, seed).w());
        var reverse = new HashMap<String, double[]>();
        for (int seed = 8; seed >= 1; seed--) for (int i = NAMES.length - 1; i >= 0; i--) {
            reverse.put(NAMES[i] + seed, LaminartData.kernelDraw(NAMES[i], seed).w());
        }
        var parallel = new java.util.concurrent.ConcurrentHashMap<String, double[]>();
        IntStream.range(0, 64).parallel().forEach(j -> {
            int seed = 1 + j % 8;
            String n = NAMES[j / 8];
            parallel.put(n + seed, LaminartData.kernelDraw(n, seed).w());
        });
        for (var e : forward.entrySet()) {
            assertArrayEquals(e.getValue(), reverse.get(e.getKey()), e.getKey());
            assertArrayEquals(e.getValue(), parallel.get(e.getKey()), e.getKey());
        }
        assertEquals(64, parallel.size());
    }

    /** Pins the draw itself (SplittableRandom and the stream seed are fixed): a change of the draw is a change of every power-control run. */
    @Test
    void theDrawsOfSeedsOneAndEightArePinned() {
        // first run of the implementation (2026-12-07); the entries' uniform position is tested above, not by these
        String[] pins = {"d24916c2b87e8559babfcbd3d1f09e1d02d470673531cc6307a71d0b621c6920",
                         "264d01a789e210d6b52b44f4242a8d88ed76c104afc9d1d4a6e73f56c348af0c"};
        int[] seeds = {1, 8};
        for (int j = 0; j < seeds.length; j++) {
            var all = new ArrayList<double[]>();
            for (String n : NAMES) all.add(LaminartData.kernelDraw(n, seeds[j]).w());
            assertEquals(pins[j], LaminartParamsTest.sha(all.toArray(new double[0][])), "seed " + seeds[j]);
        }
    }

    @Test
    void aSeedBelowOneIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> LaminartData.kernelDraw(NAMES[0], 0));
        assertThrows(IllegalArgumentException.class, () -> LaminartData.kernelDraw(NAMES[0], -3));
    }

    // --- the circuit built with a seed reads the drawn kernels, drawn once per file before rotation ---

    /** (da, db) -> w of a kernel's nonzero entries, as the copy's tap list reads them. */
    static HashMap<Long, Double> tapsOf(Kernel k) {
        var out = new HashMap<Long, Double>();
        int c = k.n() / 2;
        for (int a = 0; a < k.n(); a++) for (int b = 0; b < k.n(); b++) {
            double w = k.w()[a * k.n() + b];
            if (w != 0) out.put(key(a - c, b - c), w);
        }
        return out;
    }

    static long key(int da, int db) { return ((long) da << 32) ^ (db & 0xffffffffL); }

    static HashMap<Long, Double> tapsOf(LaminartEquations.Tap[] taps) {
        var out = new HashMap<Long, Double>();
        for (var t : taps) out.put(key(t.da(), t.db()), t.w());
        return out;
    }

    static LaminartEquations circuit(Params p) {
        return new LaminartEquations(5, 7, LaminartEquationsStepTest.raster(), 0, 0, 0, Bin.CENTRE, false, true, p);
    }

    @Test
    void aCircuitWithASeedReadsTheDrawnKernelsAndRotatesTheDrawnFiles() {
        int seed = 5;
        var eq = circuit(Params.PRINTED.withKernelSeed(seed));
        for (var a : List.of(eq.v1, eq.v2)) {
            var r1k1 = LaminartData.kernelDraw("w-plus-r1-k1", seed);
            var r2k1 = LaminartData.kernelDraw("w-plus-r2-k1", seed);
            assertEquals(tapsOf(r1k1), tapsOf(a.wPlus[0][0]));
            assertEquals(tapsOf(r2k1), tapsOf(a.wPlus[1][0]));
            assertEquals(tapsOf(r1k1.rot90()), tapsOf(a.wPlus[1][1]), "k = 2 from r = 2 is the drawn r1-k1 rotated");
            assertEquals(tapsOf(r2k1.rot90()), tapsOf(a.wPlus[0][1]));
            var m1 = LaminartData.kernelDraw("w-minus-r1-k1", seed);
            var m2 = LaminartData.kernelDraw("w-minus-r2-k1", seed);
            assertEquals(tapsOf(m1), tapsOf(a.wMinus[0][0]));
            assertEquals(tapsOf(m2), tapsOf(a.wMinus[1][0]));
            assertEquals(tapsOf(m1.rot90()), tapsOf(a.wMinus[1][1]));
            assertEquals(tapsOf(m2.rot90()), tapsOf(a.wMinus[0][1]));
        }
        assertEquals(tapsOf(LaminartData.kernelDraw("h-v1-r1-k1", seed)), tapsOf(eq.v1.h[0]));
        assertEquals(tapsOf(LaminartData.kernelDraw("h-v1-r2-k2", seed)), tapsOf(eq.v1.h[1]));
        assertEquals(tapsOf(LaminartData.kernelDraw("h-v2-r1-k1", seed)), tapsOf(eq.v2.h[0]));
        assertEquals(tapsOf(LaminartData.kernelDraw("h-v2-r2-k2", seed)), tapsOf(eq.v2.h[1]));
    }

    @Test
    void aCircuitWithoutASeedReadsTheBinAndTheSeedLeavesTheRestAlone() {
        var plain = circuit(Params.PRINTED);
        var seeded = circuit(Params.PRINTED.withKernelSeed(2));
        assertEquals(tapsOf(LaminartData.kernel("w-plus-r1-k1", Bin.CENTRE)), tapsOf(plain.v1.wPlus[0][0]));
        assertFalse(tapsOf(plain.v1.wPlus[0][0]).equals(tapsOf(seeded.v1.wPlus[0][0])));
        for (int r = 0; r < LaminartEquations.K; r++) for (int k = 0; k < LaminartEquations.K; k++) {
            assertEquals(plain.v2.tPlus[r][k], seeded.v2.tPlus[r][k], 0, "the T+ scale is not touched by the draw");
        }
        assertArrayEquals(plain.uPlus, seeded.uPlus, "nor the retina");
        assertArrayEquals(plain.att, seeded.att, "nor attention");
    }

    @Test
    void aSeededCircuitIsDeterministicAndSeedsDiffer() {
        double[][] runs = new double[3][];
        int[] seeds = {3, 3, 4};
        for (int j = 0; j < 3; j++) {
            var eq = circuit(Params.PRINTED.withKernelSeed(seeds[j]));
            for (int i = 0; i < 40; i++) eq.step(.1);
            runs[j] = eq.state();
        }
        assertArrayEquals(runs[0], runs[1]);
        assertFalse(java.util.Arrays.equals(runs[0], runs[2]));
    }
}
