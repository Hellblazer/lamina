// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The capability harness (lamina-1eg) and the departure switch (RDR-100). The scored verdicts are in
 * docs/cartword/capability/out; these tests check the instrument, that print is the default, and that the
 * recorded counts agree with their own intervals.
 */
class CartwordCapabilityTest {

    @Test
    void wilsonIntervalMatchesKnownValues() {
        double[] all = CartwordCapability.wilson(50, 50);
        assertEquals(0.929, all[0], 0.001);
        assertEquals(1.0, all[1], 1e-9);
        double[] none = CartwordCapability.wilson(0, 25);
        assertEquals(0.0, none[0], 1e-9);
        assertEquals(0.133, none[1], 0.001);
        double[] half = CartwordCapability.wilson(10, 20);
        assertEquals(0.5, (half[0] + half[1]) / 2, 0.01);
    }

    @Test
    void trialsAreDrawnByIndexSoALongerRunContainsAShorterOne() {
        CartwordCapability.Trial[] a = CartwordCapability.draw("W2RANDOM", 0, 8, (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.RANDOM, false, 0));
        CartwordCapability.Trial[] b = CartwordCapability.draw("W2RANDOM", 4, 8, (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.RANDOM, false, 0));
        for (int i = 4; i < 8; i++) {
            assertEquals(a[i].segments, b[i - 4].segments);
            assertEquals(a[i].noiseSeed, b[i - 4].noiseSeed);
        }
    }

    /** The integral over a 50 ms noise segment of the input to item 0, for one seed, at steps per ms {@code spm}. */
    private static double noiseIntegral(long seed, int spm, boolean perStep) {
        CartwordCapability.Trial t = new CartwordCapability.Trial();
        t.noise = CartwordCapability.Noise.RANDOM;
        t.segments.add(new CartwordProtocol.Segment(0, 50, CartwordProtocol.NOISE));
        t.noiseSeed = seed;
        t.begin();
        java.util.SplittableRandom old = new java.util.SplittableRandom(seed);
        float[] in = new float[ChunkCode.ITEMS];
        double dtUnits = 1.0 / (spm * CartwordProtocol.MS_PER_UNIT), sum = 0;
        for (long step = 0; step < 50L * spm; step++) {
            if (perStep) {
                in[0] = old.nextInt(ChunkCode.ITEMS) == 0 ? 1f : 0f;
            } else {
                t.write((float) ((double) step / spm), 1f, in, 0, 1);
            }
            sum += in[0] * dtUnits;
        }
        return sum;
    }

    private static double variance(int spm, boolean perStep) {
        int n = 400;
        double m = 0, m2 = 0;
        for (int i = 0; i < n; i++) {
            double v = noiseIntegral(1000L + i, spm, perStep);
            m += v;
            m2 += v * v;
        }
        m /= n;
        return m2 / n - m * m;
    }

    /**
     * OR-19: the random noise is held for a fixed time, so the variance of its integrated input is the same at dt and
     * at dt/2 (and, with the same draws held, so is the integral itself). Control: one draw per step, the form the
     * harness had, halves the variance when the step halves.
     */
    @Test
    void randomNoiseIntegratedVarianceDoesNotDependOnTheStep() {
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        for (long seed = 1; seed <= 20; seed++) {
            assertEquals(noiseIntegral(seed, spm, false), noiseIntegral(seed, 2 * spm, false), 1e-6, "seed " + seed);
        }
        double v1 = variance(spm, false), v2 = variance(2 * spm, false);
        assertTrue(v1 > 0, "non-vacuity: the noise integral varies, variance " + v1);
        assertEquals(1.0, v2 / v1, 0.01, "variance at dt/2 over variance at dt");
        double p1 = variance(spm, true), p2 = variance(2 * spm, true);
        assertEquals(0.5, p2 / p1, 0.15, "control: a draw per step halves the variance when the step halves");
    }

    /** At the production dt the held draw is a new draw every step, so every result of the per-step form stands. */
    @Test
    void atTheProductionStepEveryStepDrawsAFreshFeature() {
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        for (long seed = 1; seed <= 5; seed++) {
            assertEquals(noiseIntegral(seed, spm, true), noiseIntegral(seed, spm, false), 1e-12, "seed " + seed);
        }
    }

    /** Print is the default: the four-argument constructor and the departure constructor at PRINT agree to the bit. */
    @Test
    void printIsTheDefaultDeparture() {
        CartwordCircuit a = new CartwordCircuit(2, LowerParams.published(), UpperParams.published(), GateParams.published());
        CartwordCircuit b = new CartwordCircuit(2, LowerParams.published(), UpperParams.published(), GateParams.published(),
                                                Departures.PRINT);
        CartwordProtocol p = CartwordProtocol.fig3();
        for (long s = 0; s < 100L * p.stepsPerMs(); s++) {
            for (int m = 0; m < 2; m++) {
                p.write(p.ms(s), a.input(), m, 2);
                p.write(p.ms(s), b.input(), m, 2);
            }
            a.step(p.dt());
            b.step(p.dt());
        }
        float[] x = new float[CartwordCircuit.MEMBER_STATE], y = new float[CartwordCircuit.MEMBER_STATE];
        a.read(1, x);
        b.read(1, y);
        assertArrayEquals(x, y);
        assertTrue(x[CartwordCircuit.LOWER_STATE + CartwordCircuit.CL + 5] != 0f, "control: chunk 6 has moved");
    }

    /** Non-vacuity: D1 is not PRINT. */
    @Test
    void departureD1ChangesTheTrajectory() {
        CartwordCircuit a = new CartwordCircuit(1);
        CartwordCircuit b = new CartwordCircuit(1, LowerParams.published(), UpperParams.published(), GateParams.published(),
                                                Departures.D1);
        CartwordProtocol p = CartwordProtocol.fig3();
        for (long s = 0; s < 100L * p.stepsPerMs(); s++) {
            p.write(p.ms(s), a.input(), 0, 1);
            p.write(p.ms(s), b.input(), 0, 1);
            a.step(p.dt());
            b.step(p.dt());
        }
        assertNotEquals(a.upperAt(CartwordCircuit.CL + 5, 0), b.upperAt(CartwordCircuit.CL + 5, 0));
    }

    /** Non-vacuity: D3 is not PRINT, and D3 at threshold 0 is D1's signal (the threshold is the only difference). */
    @Test
    void departureD3ChangesTheTrajectoryAndThresholdZeroIsD1() {
        CartwordProtocol p = CartwordProtocol.fig3();
        CartwordCircuit a = new CartwordCircuit(1);
        CartwordCircuit b = new CartwordCircuit(1, LowerParams.published(), UpperParams.published(), GateParams.published(),
                                                Departures.thresholdedItems(0.03f));
        CartwordCircuit d1 = new CartwordCircuit(1, LowerParams.published(), UpperParams.published(), GateParams.published(),
                                                 Departures.D1);
        CartwordCircuit d3zero = new CartwordCircuit(1, LowerParams.published(), UpperParams.published(), GateParams.published(),
                                                     new Departures(true, 0.04f, 0.4f, 0f));
        for (long s = 0; s < 100L * p.stepsPerMs(); s++) {
            for (CartwordCircuit c : new CartwordCircuit[] {a, b, d1, d3zero}) {
                p.write(p.ms(s), c.input(), 0, 1);
                c.step(p.dt());
            }
        }
        assertNotEquals(a.upperAt(CartwordCircuit.CL + 5, 0), b.upperAt(CartwordCircuit.CL + 5, 0));
        assertEquals(d1.upperAt(CartwordCircuit.CL + 5, 0), d3zero.upperAt(CartwordCircuit.CL + 5, 0));
    }

    /**
     * The mechanism, not the score: a random-noise burst after item 1 leaves chunks 6 and 7 exactly equal under D3
     * (the noise-level item activity is below the threshold, so nothing separates them) and unequal as printed.
     */
    @Test
    void thresholdKeepsNoiseLevelActivityOutOfTheChunkCompetition() {
        float[] gap = new float[2];
        Departures[] d = {Departures.PRINT, Departures.thresholdedItems(0.03f)};
        for (int k = 0; k < 2; k++) {
            CartwordCapability.Trial t = new CartwordCapability.Trial();
            t.noise = CartwordCapability.Noise.RANDOM;
            t.segments.add(new CartwordProtocol.Segment(0, 45, 0));
            t.segments.add(new CartwordProtocol.Segment(52, 93, CartwordProtocol.NOISE));
            t.noiseSeed = 1L;
            t.begin();
            CartwordCircuit c = new CartwordCircuit(1, LowerParams.published(), UpperParams.published(), GateParams.published(), d[k]);
            int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
            for (long s = 0; s < 110L * spm; s++) {
                t.write((float) ((double) s / spm), CartwordProtocol.AMPLITUDE, c.input(), 0, 1);
                c.step(CartwordProtocol.DT);
            }
            gap[k] = Math.abs(c.upperAt(CartwordCircuit.CL + 5, 0) - c.upperAt(CartwordCircuit.CL + 6, 0));
        }
        assertTrue(gap[0] > 0.01f, "control: as printed the noise separates the chunks, gap " + gap[0]);
        assertEquals(0f, gap[1], 0f, "under D3 the chunks stay exactly tied");
    }

    /** D3 at A is unchanged by the half-saturation overload: the chunk activities after 150 ms of Fig 3 match the second pass's bits. */
    @Test
    void departureD3AtReadingAIsBitIdenticalToTheSecondPass() {
        CartwordProtocol p = CartwordProtocol.fig3();
        CartwordCircuit c = new CartwordCircuit(1, LowerParams.published(), UpperParams.published(), GateParams.published(),
                                                Departures.thresholdedItems(0.03f));
        for (long s = 0; s < 150L * p.stepsPerMs(); s++) {
            p.write(p.ms(s), c.input(), 0, 1);
            c.step(p.dt());
        }
        assertEquals(1048494136, Float.floatToIntBits(c.upperAt(CartwordCircuit.CL, 0)));
        assertEquals(1060355108, Float.floatToIntBits(c.upperAt(CartwordCircuit.CL + 5, 0)));
        assertEquals(-1101264665, Float.floatToIntBits(c.upperAt(CartwordCircuit.CL + 6, 0)));
        assertEquals(Departures.thresholdedItems(0.03f, 0.04f), Departures.thresholdedItems(0.03f));
    }

    /** One round of W1 at the production setting: both words, jittered timing, the word chunk is the largest. */
    @Test
    void w1HoldsForOneRoundAtThePrintedProtocol() {
        int[] r = CartwordCapability.w1().round(CartwordCapability.production(), 0, new StringBuilder());
        assertEquals(CartwordCapability.ROUND, r[1]);
        assertEquals(r[1], r[0]);
    }

    /** One round of W2a under the deterministic one-fifth noise the paper calls equivalent, and of W4c. */
    @Test
    void restorationHoldsUnderTheDeterministicNoiseForOneRound() {
        int[] r = CartwordCapability.w2(CartwordCapability.Noise.DET).round(CartwordCapability.production(), 0, new StringBuilder());
        assertEquals(r[1], r[0]);
        int[] rest = CartwordCapability.w4Rest().round(CartwordCapability.production(), 0, new StringBuilder());
        assertEquals(1, rest[0]);
    }

    /** The silent control is not vacuous: the same offsets with noise restore the item the silence leaves out. */
    @Test
    void silenceLeavesTheMiddleItemOutWhereNoiseRestoresIt() {
        int[] silence = CartwordCapability.w2Silence().round(CartwordCapability.production(), 0, new StringBuilder());
        assertEquals(silence[1], silence[0]);
        int[] noise = CartwordCapability.w2(CartwordCapability.Noise.DET).round(CartwordCapability.production(), 0, new StringBuilder());
        assertEquals(noise[1], noise[0]);
    }

    /** Every recorded verdict follows from its own counts: the interval is recomputed and the verdict re-derived. */
    @Test
    void recordedVerdictsFollowFromTheirCounts() throws IOException {
        for (String file : List.of("verdicts.tsv", "verdicts-d3.tsv", "verdicts-d3p.tsv")) {
            Path out = Path.of("docs/cartword/capability/out/" + file);
            assertTrue(Files.exists(out), "the scored verdicts are recorded in " + out);
            List<String> lines = Files.readAllLines(out);
            int rows = 0;
            for (String line : lines.subList(1, lines.size())) {
                String[] f = line.split("\t");
                int k = Integer.parseInt(f[2]), n = Integer.parseInt(f[3]);
                double[] w = CartwordCapability.wilson(k, n);
                assertEquals(Double.parseDouble(f[5]), w[0], 0.0006, line);
                assertEquals(Double.parseDouble(f[6]), w[1], 0.0006, line);
                String verdict = w[0] >= CartwordCapability.BAR ? "PASS" : w[1] < CartwordCapability.BAR ? "FAIL" : "inconclusive";
                assertEquals(verdict, f[7], line);
                assertFalse(n > CartwordCapability.MAX, line);
                rows++;
            }
            assertTrue(rows >= (file.equals("verdicts.tsv") ? 18 : file.equals("verdicts-d3.tsv") ? 20 : 10), "non-vacuity: " + rows + " verdict rows were checked in " + file);
        }
    }
}
