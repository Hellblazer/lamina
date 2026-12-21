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
    void wilsonMatchesLegacyBitsAtFixedAndSequentialLooks() {
        for (int n : new int[] {1, 25, 50, 100, 400}) {
            for (int k : new int[] {0, n / 2, n - 1, n}) {
                assertWilsonBits(legacyWilson(k, n, 1.96), CartwordCapability.wilson(k, n), k, n, 1.96);
                for (double z : CartwordCapability.looks(25)) {
                    assertWilsonBits(legacyWilson(k, n, z), CartwordCapability.wilson(k, n, z), k, n, z);
                }
            }
        }
        for (double bound : CartwordCapability.wilson(0, 0)) assertTrue(Double.isNaN(bound));
    }

    private static double[] legacyWilson(int k, int n, double z) {
        double p = (double) k / n, z2 = z * z;
        double d = 1 + z2 / n, c = (p + z2 / (2 * n)) / d;
        double h = z * Math.sqrt(p * (1 - p) / n + z2 / (4.0 * n * n)) / d;
        return new double[] {Math.max(0, c - h), Math.min(1, c + h)};
    }

    private static void assertWilsonBits(double[] expected, double[] actual, int k, int n, double z) {
        assertArrayEquals(new long[] {Double.doubleToRawLongBits(expected[0]), Double.doubleToRawLongBits(expected[1])},
                          new long[] {Double.doubleToRawLongBits(actual[0]), Double.doubleToRawLongBits(actual[1])},
                          "Wilson bounds for " + k + "/" + n + ", z=" + z);
    }

    @Test
    void trialSeedsMatchLegacyNameAndSaltMixing() {
        String salt = System.getProperty("cw.salt", "");
        for (String test : List.of("", "W1", "W2RANDOM", "W3DET", "répétition")) {
            for (int index : new int[] {Integer.MIN_VALUE, -1, 0, 7, 399, Integer.MAX_VALUE}) {
                long h = 0xcbf29ce484222325L;
                for (char ch : (test + salt).toCharArray()) h = (h ^ ch) * 0x100000001b3L;
                h = (h ^ index) * 0x100000001b3L;
                long expected = new java.util.SplittableRandom(h).nextLong();
                assertEquals(expected, CartwordCapability.seedFor(test, index), test + " at " + index);
            }
        }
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
            CartwordCircuit c = new CartwordCircuit(1, LowerParams.published(), UpperParams.readingA(), GateParams.published(), d[k]);
            int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
            for (long s = 0; s < 110L * spm; s++) {
                t.write((float) ((double) s / spm), CartwordProtocol.READING_A_AMPLITUDE, c.input(), 0, 1);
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
        CartwordProtocol p = CartwordProtocol.fig3().withAmplitude(CartwordProtocol.READING_A_AMPLITUDE);
        CartwordCircuit c = new CartwordCircuit(1, LowerParams.published(), UpperParams.readingA(), GateParams.published(),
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

    // ------------------------------------------------------------------ lamina-x0u: seeds, readouts and the looks

    /** Two rounds of W3 hold 50 different pairs; members of a pair share their noise draw. */
    @Test
    void w3RoundsHoldDifferentPairs() {
        for (CartwordCapability.Noise noise : new CartwordCapability.Noise[] {CartwordCapability.Noise.DET, CartwordCapability.Noise.RANDOM}) {
            java.util.Set<Long> seeds = new java.util.HashSet<>();
            int pairs = CartwordCapability.ROUND / 2;
            for (int from : new int[] {0, pairs}) {
                CartwordCapability.Trial[] tr = CartwordCapability.w3Trials(noise, from, pairs);
                for (int p = 0; p < pairs; p++) {
                    assertEquals(tr[2 * p].noiseSeed, tr[2 * p + 1].noiseSeed, "a pair shares its noise stream");
                    assertEquals(tr[2 * p].segments.get(0), tr[2 * p + 1].segments.get(0), "and its timings");
                    seeds.add(tr[2 * p].noiseSeed);
                }
            }
            assertEquals(2 * pairs, seeds.size(), "two rounds of " + pairs + " pairs are " + 2 * pairs + " different pairs");
        }
    }

    /**
     * W2c reads the word chunk's lead while the final item resonates, not the largest C^L at 600 ms. First 50 trials of the declared stream:
     * the old reading counted 9, 39 and 19 at A, P and A+D1; the new one counts 9, 39 and 20. W2b's present half (items 1 and 3 perceived)
     * holds in all 50 beside its absent half.
     */
    @Test
    void w2cReadsTheChunkLeadWhileTheFinalItemResonatesAndW2bHasItsPresentHalf() {
        int[][] expected = {{9, 9}, {39, 39}, {19, 20}}; // old reading, new reading
        String[] names = {"A", "P", "A+D1"};
        for (int k = 0; k < names.length; k++) {
            CartwordCapability.Setting s = CartwordCapability.named(names[k]);
            CartwordCapability.Trial[] tr = CartwordCapability.draw("W2S", 0, CartwordCapability.ROUND,
                    (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.NONE, true, 0));
            CartwordCapability.Obs[] o = CartwordCapability.run(s, tr, CartwordCapability.HORIZON_MS, false);
            int oldReading = 0;
            for (int i = 0; i < tr.length; i++) {
                if (CartwordCapability.largestIs(o[i], CartwordCapability.chunkOf(tr[i].word), s.gammaL())) oldReading++;
            }
            assertEquals(expected[k][0], oldReading, names[k] + ": the old reading");
            int[] c = CartwordCapability.w2SilenceChunk().round(s, 0, new StringBuilder());
            assertEquals(expected[k][1], c[0], names[k] + ": the new reading");
            int[] b = CartwordCapability.w2Silence().round(s, 0, new StringBuilder());
            assertEquals(CartwordCapability.ROUND, b[0], names[k] + ": W2b, both halves");
        }
    }

    @Test
    void theLooksSpendAlphaByKitSequentialsFunction() {
        double[] z = CartwordCapability.looks(CartwordCapability.ROUND);
        assertEquals(8, z.length, "rounds of 50 to 400 are eight looks");
        assertEquals(16, CartwordCapability.looks(CartwordCapability.ROUND / 2).length, "rounds of 25 pairs are sixteen");
        assertEquals(5.54, z[0], 0.01);
        assertEquals(2.10, z[7], 0.01);
        for (int k = 1; k < z.length; k++) assertTrue(z[k] < z[k - 1], "the boundary falls with the information");
        // a round of 50 passes does not decide at its first look (the interval at z = 5.5 reaches 0.62); the third look does
        assertEquals("inconclusive", CartwordCapability.decide(50, 50, 50, 1));
        assertEquals("inconclusive", CartwordCapability.decide(100, 100, 50, 2));
        assertEquals("PASS", CartwordCapability.decide(150, 150, 50, 3));
        assertEquals("FAIL", CartwordCapability.decide(17, 50, 50, 1));
        assertEquals("FAIL", CartwordCapability.decide(0, 25, 25, 1));
    }

    private static double[] falseVerdictRates(int size, double[] z, int reps, long seed) {
        java.util.SplittableRandom r = new java.util.SplittableRandom(seed);
        int pass = 0, fail = 0;
        for (int rep = 0; rep < reps; rep++) {
            int k = 0;
            for (int look = 0; look < z.length; look++) {
                for (int i = 0; i < size; i++) if (r.nextDouble() < CartwordCapability.BAR) k++;
                double[] w = CartwordCapability.wilson(k, size * (look + 1), z[look]);
                if (w[0] >= CartwordCapability.BAR) { pass++; break; }
                if (w[1] < CartwordCapability.BAR) { fail++; break; }
            }
        }
        return new double[] {(double) pass / reps, (double) fail / reps};
    }

    /**
     * At a true proportion equal to the bar the chance of a PASS is the rule's type I error, nominally 0.025 at each side. The Wilson 95%
     * interval at every look gave 0.062 (rounds of 50) and 0.075 (25 pairs); with the looks' alpha spent it is 0.019 and 0.020 (200,000
     * seeded replicates, standard error 0.0003). The FAIL side, where the Wilson upper end is the liberal one, was 0.096 and 0.127 and is 0.031 and 0.032.
     */
    @Test
    void spendingKeepsTheChanceOfAFalsePassNearItsNominalRate() {
        int reps = 200_000;
        for (int size : new int[] {50, 25}) {
            int looks = CartwordCapability.MAX / size;
            double[] fixed = new double[looks];
            java.util.Arrays.fill(fixed, CartwordCapability.Z);
            double[] before = falseVerdictRates(size, fixed, reps, 41), after = falseVerdictRates(size, CartwordCapability.looks(size), reps, 42);
            assertTrue(before[0] > 0.055, "the test can fail: a fixed 1.96 at every look gives a PASS rate of " + before[0] + " at rounds of " + size);
            assertTrue(before[1] > 0.08, "and a FAIL rate of " + before[1]);
            assertTrue(after[0] < 0.025 + 0.003 && after[0] > 0.012, "PASS rate with spending, rounds of " + size + ": " + after[0]);
            assertTrue(after[1] < 0.035, "FAIL rate with spending, rounds of " + size + ": " + after[1]);
        }
    }

    /** The corrected record: every row's interval is recomputed at its own z, and its z is the boundary of the look its n ends on. */
    @Test
    void correctedVerdictsFollowFromTheirCountsAtTheirLookZ() throws IOException {
        for (String file : List.of("verdicts-corrected.tsv", "verdicts-d3-corrected.tsv")) {
            Path out = Path.of("docs/cartword/capability/out/" + file);
            assertTrue(Files.exists(out), "the corrected verdicts are recorded in " + out);
            List<String> lines = Files.readAllLines(out);
            assertEquals(CartwordCapability.HEADER, lines.get(0));
            int rows = 0, spent = 0;
            for (String line : lines.subList(1, lines.size())) {
                String[] f = line.split("\t");
                int k = Integer.parseInt(f[2]), n = Integer.parseInt(f[3]);
                double z = Double.parseDouble(f[8]);
                double[] w = CartwordCapability.wilson(k, n, z);
                assertEquals(Double.parseDouble(f[5]), w[0], 0.0006, line);
                assertEquals(Double.parseDouble(f[6]), w[1], 0.0006, line);
                assertEquals(w[0] >= CartwordCapability.BAR ? "PASS" : w[1] < CartwordCapability.BAR ? "FAIL" : "inconclusive", f[7], line);
                if (f[0].startsWith("W4c")) {
                    assertEquals(CartwordCapability.Z, z, 1e-9, "W4c is one deterministic run and keeps its fixed interval");
                } else {
                    int size = f[0].startsWith("W3") ? CartwordCapability.ROUND / 2 : CartwordCapability.ROUND;
                    assertEquals(0, n % size, line);
                    assertEquals(CartwordCapability.looks(size)[n / size - 1], z, 0.0006, line);
                    spent++;
                }
                assertFalse(n > CartwordCapability.MAX, line);
                rows++;
            }
            assertTrue(rows >= (file.equals("verdicts-corrected.tsv") ? 40 : 30), "non-vacuity: " + rows + " verdict rows were checked in " + file);
            assertTrue(spent >= rows - 4, "non-vacuity: " + spent + " rows were checked against a spent z in " + file);
        }
    }

    /** The count rescoring of the first rule's rows: it examines every row, covers each unchanged measure and leaves the changed ones to the corrected run. */
    @Test
    void rescoringTheRecordedCountsExaminesEveryRowAndSkipsOnlyTheChangedMeasures() throws IOException {
        int rows = 0, rescored = 0, rerun = 0, deterministic = 0;
        for (String file : List.of("baseline.tsv", "recheck-ap.tsv", "verdicts.tsv", "verdicts-d3.tsv", "verdicts-d3p.tsv")) {
            Path in = Path.of("docs/cartword/capability/out/" + file);
            int recorded = Files.readAllLines(in).size() - 1;
            List<String> out = CartwordCapabilityRescore.rescore(in);
            assertEquals(recorded, out.size(), file + ": a row for every recorded row");
            for (String r : out) {
                String[] f = r.split("\t");
                rows++;
                if (f[7].equals("rerun")) rerun++;
                else if (f[1].startsWith("W4c")) deterministic++;
                else rescored++;
                // a PASS recorded at 50 of 50 is not decided at the first look any more
                if (f[5].equals("PASS") && f[3].equals(f[4]) && f[4].equals("50") && f[1].startsWith("W1")) assertEquals("inconclusive", f[7], r);
                // a verdict that stands at a single look stands: the FAIL of 17 of 50 at z = 5.54
                if (f[5].equals("FAIL") && f[1].startsWith("W2a restoration, noise random") && f[2].equals("A")) assertEquals("FAIL", f[7], r);
            }
        }
        assertTrue(rows >= 100 && rescored >= 40 && rerun >= 20 && deterministic >= 4, rows + " rows, " + rescored + " rescored, " + rerun + " to rerun, " + deterministic + " deterministic");
    }

    // ------------------------------------------------------------------ lamina-d21: the event readout, the percept order, the new records

    /** A percept order of item 1, then the middle item, then the final item; a missing percept (first crossing -1) or a tie fails. */
    @Test
    void perceivedInOrderNeedsItem1ThenTheMiddleItemThenTheFinalItem() {
        CartwordCapability.Trial t = new CartwordCapability.Trial();
        t.word = CartwordCapability.WORD_A;
        float[][] cases = {{5f, 20f, 40f}, {5f, 40f, 20f}, {20f, 5f, 40f}, {5f, -1f, 40f}, {5f, 20f, -1f}, {-1f, 20f, 40f}, {5f, 20f, 20f}};
        boolean[] expected = {true, false, false, false, false, false, false};
        for (int k = 0; k < cases.length; k++) {
            CartwordCapability.Obs o = new CartwordCapability.Obs();
            o.firstCross[0] = cases[k][0];
            o.firstCross[1] = cases[k][1];
            o.firstCross[2] = cases[k][2];
            assertEquals(expected[k], CartwordCapability.perceivedInOrder(o, t), "first crossings " + java.util.Arrays.toString(cases[k]));
        }
    }

    /** Every restoration of the first 100 trials of the declared streams, both noises, at D, A and P, perceives items in order (the audit found it so; the check is for a future change). */
    @Test
    void everyRestoredTrialPerceivesItem1ThenTheMiddleThenTheFinalItem() {
        int restored = 0;
        for (String name : new String[] {"D", "A", "P"}) {
            CartwordCapability.Setting s = CartwordCapability.named(name);
            for (CartwordCapability.Noise noise : new CartwordCapability.Noise[] {CartwordCapability.Noise.DET, CartwordCapability.Noise.RANDOM}) {
                CartwordCapability.Trial[] tr = CartwordCapability.draw("W2" + noise, 0, 100, (r, i) -> CartwordCapability.word(r, i % 2, noise, false, 0));
                CartwordCapability.Obs[] o = CartwordCapability.run(s, tr, CartwordCapability.HORIZON_MS, false);
                for (int i = 0; i < tr.length; i++) {
                    if (!CartwordCapability.restored(o[i], tr[i], s.gammaL())) continue;
                    restored++;
                    assertTrue(CartwordCapability.perceivedInOrder(o[i], tr[i]), name + " " + noise + " trial " + i);
                }
            }
        }
        assertTrue(restored > 400, "non-vacuity: " + restored + " restorations were checked");
    }

    private static List<String[]> rows(String file) throws IOException {
        Path out = Path.of("docs/cartword/capability/out/" + file);
        assertTrue(Files.exists(out), "recorded in " + out);
        List<String> lines = Files.readAllLines(out);
        return lines.subList(1, lines.size()).stream().map(l -> l.split("\t")).toList();
    }

    /** The readout rescoring: every row follows from its counts at the z of its look, and the end-of-run rows are the earlier records' rows. */
    @Test
    void theReadoutRescoreFollowsFromItsCountsAndItsEndRowsAreTheEarlierRecords() throws IOException {
        java.util.Map<String, String> earlier = new java.util.HashMap<>();
        for (String file : List.of("verdicts-default.tsv", "verdicts-corrected.tsv")) {
            for (String[] f : rows(file)) earlier.put(f[0] + "|" + f[1], f[2] + "/" + f[3]);
        }
        int n = 0, ends = 0, matched = 0;
        java.util.Set<String> readouts = new java.util.HashSet<>();
        for (String[] f : rows("readout-rescore.tsv")) {
            int k = Integer.parseInt(f[3]), m = Integer.parseInt(f[4]);
            double z = Double.parseDouble(f[9]);
            double[] w = CartwordCapability.wilson(k, m, z);
            assertEquals(Double.parseDouble(f[6]), w[0], 0.0006, String.join("\t", f));
            assertEquals(Double.parseDouble(f[7]), w[1], 0.0006, String.join("\t", f));
            assertEquals(w[0] >= CartwordCapability.BAR ? "PASS" : w[1] < CartwordCapability.BAR ? "FAIL" : "inconclusive", f[8], String.join("\t", f));
            int size = f[0].startsWith("W3") ? CartwordCapability.ROUND / 2 : CartwordCapability.ROUND;
            assertEquals(CartwordCapability.looks(size)[m / size - 1], z, 0.0006, String.join("\t", f));
            readouts.add(f[2]);
            n++;
            if (f[2].equals("END")) {
                ends++;
                String old = earlier.get(f[0] + "|" + f[1]);
                if (old != null) {
                    matched++;
                    assertEquals(old, k + "/" + m, "the end-of-run reading reproduces the earlier record: " + f[0] + " " + f[1]);
                }
            }
        }
        assertEquals(java.util.Set.of("END", "LEAD", "LEAD+order"), readouts);
        assertEquals(3 * (5 + 5 + 2), n, "five claims at two readouts, and W2a twice more with the order, at three settings");
        assertEquals(15, ends);
        assertEquals(15, matched, "every end-of-run row is also in an earlier record");
    }

    /** The harness as it is since lamina-d21 (no W2c row): every row follows from its counts at its look's z. */
    @Test
    void verdictsOfTheEventReadoutFollowFromTheirCounts() throws IOException {
        int n = 0, w2c = 0;
        for (String[] f : rows("verdicts-readout.tsv")) {
            int k = Integer.parseInt(f[2]), m = Integer.parseInt(f[3]);
            double z = Double.parseDouble(f[8]);
            double[] w = CartwordCapability.wilson(k, m, z);
            assertEquals(Double.parseDouble(f[5]), w[0], 0.0006, String.join("\t", f));
            assertEquals(Double.parseDouble(f[6]), w[1], 0.0006, String.join("\t", f));
            assertEquals(w[0] >= CartwordCapability.BAR ? "PASS" : w[1] < CartwordCapability.BAR ? "FAIL" : "inconclusive", f[7], String.join("\t", f));
            if (f[0].startsWith("W2c")) w2c++;
            n++;
        }
        assertEquals(27, n, "nine tests at three settings");
        assertEquals(0, w2c, "W2c is scored by its boundary");
    }
}
