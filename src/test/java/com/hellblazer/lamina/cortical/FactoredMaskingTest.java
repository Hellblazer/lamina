// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.ChunkCode;
import com.hellblazer.lamina.cortical.pathway.DenseMasking;
import com.hellblazer.lamina.cortical.pathway.FactoredMasking;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.MaskingPass;
import com.hellblazer.lamina.cortical.pathway.Source;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-093 P1 (ART-tvzs.14): the factored masking sum against the dense literal form, per chunk and member,
 * within |factored - dense| <= 2 n 2^-24 Σ|terms| / D_J (n the number of terms either form adds, plus one
 * rounding of each result), at the follow-on's sizes: every ordered list of 1 to 4 distinct items over 5
 * items (205 chunks) and over 9 items (3,609 chunks), and cARTWORD's 7 chunks.
 */
class FactoredMaskingTest {

    static final double EPS = Math.scalb(1.0, -24);

    /** Every ordered list of 1 to maxLen distinct items over an alphabet of the given size. */
    static int[][] orderedLists(int alphabet, int maxLen) {
        List<int[]> out = new ArrayList<>();
        extend(new int[0], alphabet, maxLen, out);
        return out.toArray(new int[0][]);
    }

    private static void extend(int[] prefix, int alphabet, int maxLen, List<int[]> out) {
        if (prefix.length == maxLen) {
            return;
        }
        for (int a = 0; a < alphabet; a++) {
            boolean used = false;
            for (int x : prefix) {
                used |= x == a;
            }
            if (used) {
                continue;
            }
            int[] next = java.util.Arrays.copyOf(prefix, prefix.length + 1);
            next[prefix.length] = a;
            out.add(next);
            extend(next, alphabet, maxLen, out);
        }
    }

    static int overlap(int[] a, int[] b) {
        int n = 0;
        for (int x : a) {
            for (int y : b) {
                n += x == y ? 1 : 0;
            }
        }
        return n;
    }

    /** Dense kernel [J][K] = |K|(1 + |K∩J|) / D_J, as {@link ChunkCode#maskingKernel} builds it. */
    static float[] denseKernel(int[][] ch, boolean includeSelf) {
        int n = ch.length;
        float[] k = new float[n * n];
        float[] row = new float[n];
        for (int j = 0; j < n; j++) {
            float den = 0f;
            for (int c = 0; c < n; c++) {
                row[c] = c == j && !includeSelf ? 0f : ch[c].length * (1f + overlap(ch[c], ch[j]));
                den += row[c];
            }
            for (int c = 0; c < n; c++) {
                k[j * n + c] = row[c] / den;
            }
        }
        return k;
    }

    /** Runs a pass on signals g[k * batch + b] and returns m[j * batch + b]. */
    static float[] run(MaskingPass pass, float[] g, int n, int batch) {
        return run(pass, g, n, batch, 0);
    }

    /** As {@link #run(MaskingPass, float[], int, int)} for a pass writing at scratch offset {@code out}. */
    static float[] run(MaskingPass pass, float[] g, int n, int batch, int out) {
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = g;
        table[Source.SCRATCH] = new float[out + n * batch + 3];
        java.util.Arrays.fill(table[Source.SCRATCH], -7f);
        pass.run(table, new float[pass.tmpSize()]);
        float[] sc = table[Source.SCRATCH];
        for (int k = 0; k < out; k++) {
            assertEquals(-7f, sc[k], "write below the output offset");
        }
        for (int k = out + n * batch; k < sc.length; k++) {
            assertEquals(-7f, sc[k], "write past the output block");
        }
        return java.util.Arrays.copyOfRange(sc, out, out + n * batch);
    }

    static void assertEquivalent(int[][] ch, int items, boolean includeSelf, int batch, long seed) {
        int n = ch.length;
        Linear term = new Linear(1f, Source.cur(0));
        MaskingPass dense = new DenseMasking(term, denseKernel(ch, includeSelf), n, 0).compile(batch);
        MaskingPass factored = new FactoredMasking(term, ch, items, includeSelf, 0).compile(batch);

        float[] zero = new float[n * batch];
        float[] mz = run(factored, zero, n, batch);
        for (float v : mz) {
            assertEquals(0f, v, "all-zero signals must give exactly 0");
        }

        SplittableRandom r = new SplittableRandom(seed);
        float[] g = new float[n * batch];
        for (int k = 0; k < g.length; k++) {
            g[k] = (float) r.nextDouble();
        }
        float[] md = run(dense, g, n, batch), mf = run(factored, g, n, batch);
        double worst = 0;
        for (int j = 0; j < n; j++) {
            double den = 0;
            for (int c = 0; c < n; c++) {
                den += c == j && !includeSelf ? 0 : ch[c].length * (1.0 + overlap(ch[c], ch[j]));
            }
            int terms = n + ch[j].length + 1;
            for (int b = 0; b < batch; b++) {
                double abs = 0;
                for (int c = 0; c < n; c++) {
                    abs += Math.abs(g[c * batch + b]) * ch[c].length * (1.0 + overlap(ch[c], ch[j]));
                }
                double bound = 2 * terms * EPS * abs / den + 2 * EPS * Math.abs(md[j * batch + b]);
                double d = Math.abs(mf[j * batch + b] - md[j * batch + b]);
                assertTrue(d <= bound, String.format("chunk %d member %d: factored %.9g dense %.9g, |diff| %.3g > %.3g",
                                                     j, b, mf[j * batch + b], md[j * batch + b], d, bound));
                worst = Math.max(worst, d / bound);
            }
        }
        assertTrue(worst <= 1.0);
    }

    @ParameterizedTest(name = "{0} items, lists up to 4, includeSelf={1}, batch {2}")
    @CsvSource({"5,false,1", "5,true,1", "5,false,3", "5,true,3", "9,false,1", "9,true,1", "9,false,3"})
    void matchesDenseAtFollowOnSizes(int alphabet, boolean includeSelf, int batch) {
        int[][] ch = orderedLists(alphabet, 4);
        assertEquals(alphabet == 5 ? 205 : 3609, ch.length);
        assertEquivalent(ch, alphabet, includeSelf, batch, 17L * alphabet + batch);
    }

    @ParameterizedTest(name = "cARTWORD chunks, includeSelf={0}")
    @CsvSource({"false", "true"})
    void matchesDenseOnCartwordChunks(boolean includeSelf) {
        assertEquivalent(ChunkCode.members(), ChunkCode.ITEMS, includeSelf, 3, 5L);
    }

    /** Writes exactly its own block of scratch at a nonzero offset, with the same values as at offset 0. */
    @Test
    void writesAtItsOffsetOnly() {
        int[][] ch = orderedLists(5, 3);
        int n = ch.length, batch = 3, out = 11;
        Linear term = new Linear(1f, Source.cur(0));
        float[] g = new float[n * batch];
        SplittableRandom r = new SplittableRandom(3);
        for (int k = 0; k < g.length; k++) {
            g[k] = (float) r.nextDouble();
        }
        float[] at0 = run(new FactoredMasking(term, ch, 5, false, 0).compile(batch), g, n, batch);
        float[] atOut = run(new FactoredMasking(term, ch, 5, false, out).compile(batch), g, n, batch, out);
        for (int k = 0; k < at0.length; k++) {
            assertEquals(at0[k], atOut[k], 0f);
        }
    }

    /**
     * Only chunk J active, K = J excluded: dense m_J is exactly 0; factored m_J is the cancellation residue,
     * bounded by 2 n 2^-24 s_J g_J / D_J; every other chunk matches dense within the general bound.
     */
    @ParameterizedTest(name = "{0} items")
    @CsvSource({"5", "9"})
    void selfExcludedOneHotResidueIsBounded(int alphabet) {
        int[][] ch = orderedLists(alphabet, 4);
        int n = ch.length;
        Linear term = new Linear(1f, Source.cur(0));
        MaskingPass dense = new DenseMasking(term, denseKernel(ch, false), n, 0).compile(1);
        MaskingPass factored = new FactoredMasking(term, ch, alphabet, false, 0).compile(1);
        float x = 0.37f;
        for (int j : new int[] {0, n / 2, n - 1}) {
            float[] g = new float[n];
            g[j] = x;
            float[] md = run(dense, g, n, 1), mf = run(factored, g, n, 1);
            assertEquals(0f, md[j], "dense m_J with only J active");
            double den = 0;
            for (int c = 0; c < n; c++) {
                den += c == j ? 0 : ch[c].length * (1.0 + overlap(ch[c], ch[j]));
            }
            double s = ch[j].length * (1.0 + ch[j].length);
            double floor = 2 * (n + ch[j].length + 1) * EPS * s * x / den;
            assertTrue(Math.abs(mf[j]) <= floor, String.format("chunk %d residue %.3g > %.3g", j, mf[j], floor));
        }
    }

    /** m_J in double precision straight from eq 17's literal sums: an oracle independent of both float forms. */
    static double exact(int[][] ch, boolean includeSelf, double[] g, int j) {
        double num = 0, den = 0;
        for (int c = 0; c < ch.length; c++) {
            if (c == j && !includeSelf) {
                continue;
            }
            double w = ch[c].length * (1.0 + overlap(ch[c], ch[j]));
            num += g[c] * w;
            den += w;
        }
        return num / den;
    }

    /**
     * Integer signals 0..3: every partial sum of the factored form is an integer below 2^24, so exact in float,
     * and the only roundings are 1/D_J and the final product. Each m_J must equal the double-precision literal
     * sum within 2 x 2^-24 relative, at every size. A size-dependent defect cannot hide under an n-scaled bound.
     */
    @ParameterizedTest(name = "{0} items, includeSelf={1}")
    @CsvSource({"5,false", "5,true", "9,false", "9,true"})
    void integerSignalsMatchExactSums(int alphabet, boolean includeSelf) {
        assertExactOnIntegers(orderedLists(alphabet, 4), alphabet, includeSelf);
    }

    @ParameterizedTest(name = "cARTWORD chunks, includeSelf={0}")
    @CsvSource({"false", "true"})
    void integerSignalsMatchExactSumsOnCartwordChunks(boolean includeSelf) {
        assertExactOnIntegers(ChunkCode.members(), ChunkCode.ITEMS, includeSelf);
    }

    private static void assertExactOnIntegers(int[][] ch, int items, boolean includeSelf) {
        int n = ch.length, batch = 2;
        MaskingPass factored = new FactoredMasking(new Linear(1f, Source.cur(0)), ch, items, includeSelf, 0)
            .compile(batch);
        SplittableRandom r = new SplittableRandom(n);
        float[] g = new float[n * batch];
        for (int k = 0; k < g.length; k++) {
            g[k] = r.nextInt(4);
        }
        float[] mf = run(factored, g, n, batch);
        double[] gb = new double[n];
        for (int b = 0; b < batch; b++) {
            for (int c = 0; c < n; c++) {
                gb[c] = g[c * batch + b];
            }
            for (int j = 0; j < n; j++) {
                double e = exact(ch, includeSelf, gb, j);
                double d = Math.abs(mf[j * batch + b] - e);
                assertTrue(d <= 2 * EPS * Math.abs(e), String.format("chunk %d member %d: %.9g vs exact %.12g",
                                                                     j, b, mf[j * batch + b], e));
            }
        }
    }

    /**
     * The regime the circuit runs in: one winner near 1, the rest near 0 (1e-3 down to 1e-9). Against the
     * double-precision literal sums every m_J is within 2 n 2^-24 Σ|terms| / D_J, n = chunks + |J| + 1.
     */
    @ParameterizedTest(name = "{0} items, losers {1}")
    @CsvSource({"5,1e-3", "5,1e-6", "5,1e-9", "9,1e-3", "9,1e-6", "9,1e-9"})
    void winnerAndTinyLosersWithinBound(int alphabet, double loser) {
        int[][] ch = orderedLists(alphabet, 4);
        int n = ch.length;
        MaskingPass factored = new FactoredMasking(new Linear(1f, Source.cur(0)), ch, alphabet, false, 0)
            .compile(1);
        SplittableRandom r = new SplittableRandom(alphabet);
        float[] g = new float[n];
        for (int k = 0; k < n; k++) {
            g[k] = (float) (loser * r.nextDouble());
        }
        int winner = r.nextInt(n);
        g[winner] = 0.97f;
        float[] mf = run(factored, g, n, 1);
        double[] gd = new double[n];
        for (int k = 0; k < n; k++) {
            gd[k] = g[k];
        }
        for (int j = 0; j < n; j++) {
            double den = 0, abs = 0;
            for (int c = 0; c < n; c++) {
                if (c == j) {
                    continue;
                }
                double w = ch[c].length * (1.0 + overlap(ch[c], ch[j]));
                den += w;
                abs += gd[c] * w;
            }
            abs += gd[j] * ch[j].length * (1.0 + ch[j].length); // the cancelled self term rounds too
            double bound = 2 * (n + ch[j].length + 1) * EPS * abs / den;
            double d = Math.abs(mf[j] - exact(ch, false, gd, j));
            assertTrue(d <= bound, String.format("chunk %d (winner %d): |diff| %.3g > %.3g", j, winner, d, bound));
        }
    }

    /** The dense kernel this test builds is the one cARTWORD's reference code builds. */
    @Test
    void denseKernelIsChunkCodes() {
        for (boolean self : new boolean[] {false, true}) {
            float[] a = denseKernel(ChunkCode.members(), self), b = ChunkCode.maskingKernel(self);
            for (int k = 0; k < a.length; k++) {
                assertEquals(b[k], a[k], 0f);
            }
        }
    }

    @Test
    void rejectsRepeatedOrOutOfRangeItems() {
        Linear term = new Linear(1f, Source.cur(0));
        assertThrows(IllegalArgumentException.class,
                     () -> new FactoredMasking(term, new int[][] {{0, 0}}, 2, true, 0));
        assertThrows(IllegalArgumentException.class,
                     () -> new FactoredMasking(term, new int[][] {{0}, {2}}, 2, true, 0));
        assertThrows(IllegalArgumentException.class,
                     () -> new FactoredMasking(term, new int[][] {{0}}, 1, false, 0).compile(1));
    }
}
