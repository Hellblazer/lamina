// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr101Spectrum.Config;
import com.hellblazer.lamina.cortical.laminart.Rdr101Spectrum.Estimate;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-101 Step 7 (lamina-82r.22): the linearized power iteration of {@link Rdr101Spectrum} on linear systems with known spectra (FP64 and
 * the kit's FP32 arithmetic), its failure verdicts, and {@link KitRateField} over the production {@link LaminartCircuit}.
 *
 * <p>Euler at h 0.1 contracts a mode lambda by 1 + h lambda a step, so the rate the iteration reads is ln|1 + h lambda| / h, within 0.15% of
 * lambda for the slow modes and 1.4 times it for lambda = -5; the tests compare with lambda where the two agree to the tolerance and with
 * the Euler rate where they do not.
 */
class Rdr101SpectrumTest {

    static final int N = 200;
    static final long SEED = 101001;
    static final double DT = Rdr098Stability.RUN_DT;
    /** The settled level the FP32 systems sit at: the kit's m, z and s are near it, where a float step is about 3e-8. */
    static final double LEVEL = 0.4;

    // ---------------------------------------------------------------- the linear systems

    /**
     * x' = A (x - x*) with x* = 0.4 everywhere and A sparse: {@code pairs} 2 x 2 blocks [[re, -im], [im, re]] on the first 2 pairs variables,
     * then a diagonal. In FP32 the state is a float array and a rate is what the kit's is: one float Euler step of {@code PROBE} from the
     * state, {@code (after - before) / PROBE}, so it carries the float state's rounding as the kit's does.
     */
    static final class Modes implements RateField {
        static final float PROBE = 1f;
        private final boolean fp32;
        private final int pairs;
        private final double re;
        private final double[] im, diag;
        private final int n;
        private double[] applied;

        private Modes(boolean fp32, int pairs, double re, double[] im, double[] diag) {
            this.fp32 = fp32;
            this.pairs = pairs;
            this.re = re;
            this.im = im;
            this.diag = diag;
            this.n = 2 * pairs + diag.length;
        }

        /** The slowest mode lambda at variable 0 and the rest drawn (seeded) from [lo, hi], every one below lambda. */
        static Modes real(double lambda, double lo, double hi, boolean fp32) {
            var rng = new Random(SEED + 7);
            double[] d = new double[N];
            d[0] = lambda;
            for (int i = 1; i < N; i++) d[i] = lo + (hi - lo) * rng.nextDouble();
            return new Modes(fp32, 0, 0, new double[0], d);
        }

        /**
         * 70 blocks with the eigenvalues re plus or minus i w, w drawn (seeded) from [0.8 im, 1.2 im], and 60 real modes drawn from [-3, -0.5].
         * One rotation rate for every block would turn the whole start the same way, and the largest entry of a box-shaped start swings by up
         * to sqrt 2 with the angle; the spread of rates scrambles the angles, so the largest entry follows e^(re t) as it does in a system
         * where many variables carry the pair.
         */
        static Modes pair(double re, double im, boolean fp32) {
            var rng = new Random(SEED + 11);
            double[] w = new double[70];
            for (int i = 0; i < w.length; i++) w[i] = im * (0.8 + 0.4 * rng.nextDouble());
            double[] d = new double[N - 140];
            for (int i = 0; i < d.length; i++) d[i] = -3 + 2.5 * rng.nextDouble();
            return new Modes(fp32, 70, re, w, d);
        }

        /** 70 blocks with the eigenvalues re plus or minus i w, one w for all of them, and 60 real modes as in {@link #pair}. */
        static Modes uniformPair(double re, double w, boolean fp32) {
            var rng = new Random(SEED + 11);
            double[] ws = new double[70];
            Arrays.fill(ws, w);
            double[] d = new double[N - 140];
            for (int i = 0; i < d.length; i++) d[i] = -3 + 2.5 * rng.nextDouble();
            return new Modes(fp32, 70, re, ws, d);
        }

        /** Every mode lambda. */
        static Modes all(double lambda, boolean fp32) {
            double[] d = new double[N];
            Arrays.fill(d, lambda);
            return new Modes(fp32, 0, 0, new double[0], d);
        }

        @Override public int size() { return n; }

        @Override public double[] base() {
            double[] x = new double[n];
            Arrays.fill(x, fp32 ? (double) (float) LEVEL : LEVEL);
            return x;
        }

        @Override public double[] applied() { return applied.clone(); }

        private double[] f(double[] x) {
            double[] f = new double[n];
            double star = fp32 ? (float) LEVEL : LEVEL;
            for (int p = 0; p < pairs; p++) {
                double u = x[2 * p] - star, v = x[2 * p + 1] - star;
                f[2 * p] = re * u - im[p] * v;
                f[2 * p + 1] = im[p] * u + re * v;
            }
            for (int i = 2 * pairs; i < n; i++) f[i] = diag[i - 2 * pairs] * (x[i] - star);
            return f;
        }

        @Override public double[] rate(double[] x) {
            double[] r = new double[n];
            if (!fp32) {
                applied = x.clone();
                return f(x);
            }
            float[] before = new float[n];
            applied = new double[n];
            double[] xs = new double[n];
            for (int i = 0; i < n; i++) {
                before[i] = (float) x[i];
                xs[i] = before[i];
                applied[i] = before[i];
            }
            double[] f = f(xs);
            for (int i = 0; i < n; i++) {
                float after = before[i] + PROBE * (float) f[i]; // the kit's step: x + dt rate in float
                r[i] = (after - before[i]) / PROBE;
            }
            return r;
        }
    }

    /** A dense A (x - xStar), FP64, for a system with a known spectrum. */
    static final class Dense implements RateField {
        private final double[][] a;
        private final double[] star;
        private double[] applied;

        Dense(double[][] a, double[] star) {
            this.a = a;
            this.star = star;
        }

        @Override public int size() { return star.length; }

        @Override public double[] base() { return star.clone(); }

        @Override public double[] applied() { return applied.clone(); }

        @Override public double[] rate(double[] x) {
            applied = x.clone();
            double[] r = new double[x.length];
            for (int i = 0; i < r.length; i++) {
                for (int j = 0; j < r.length; j++) r[i] += a[i][j] * (x[j] - star[j]);
            }
            return r;
        }
    }

    static double euler(double lambda) { return Math.log(Math.abs(1 + DT * lambda)) / DT; }

    /**
     * The estimate's rule recomputed from its own record: the log of the largest entry is the running sum of rate x length, the line is fitted
     * by least squares over the window's start and the end of each of the last 10 rounds, and the verdict is the standard error against 10% of
     * |slope| (or the floor). Returns {slope, standard error}.
     */
    static double[] refit(Estimate e) {
        double[] rate = e.history(), len = e.roundT();
        int rounds = Math.min(10, rate.length), first = rate.length - rounds;
        double[] x = new double[rounds + 1], y = new double[rounds + 1];
        double t = 0, log = 0;
        for (int i = 0; i < first; i++) {
            t += len[i];
            log += rate[i] * len[i];
        }
        x[0] = t;
        y[0] = log;
        for (int i = first; i < rate.length; i++) {
            t += len[i];
            log += rate[i] * len[i];
            x[i - first + 1] = t;
            y[i - first + 1] = log;
        }
        int n = x.length;
        double mx = Arrays.stream(x).average().getAsDouble(), my = Arrays.stream(y).average().getAsDouble(), sxx = 0, sxy = 0;
        for (int i = 0; i < n; i++) {
            sxx += (x[i] - mx) * (x[i] - mx);
            sxy += (x[i] - mx) * (y[i] - my);
        }
        double slope = sxy / sxx, ssr = 0;
        for (int i = 0; i < n; i++) ssr += Math.pow(y[i] - my - slope * (x[i] - mx), 2);
        return new double[] {slope, Math.sqrt(ssr / (n - 2) / sxx)};
    }

    /** Re mu is the fitted slope and the verdict is the rule on its standard error. */
    static void assertIsTheFit(Estimate e) {
        double[] f = refit(e);
        assertEquals(f[0], e.reMu(), 1e-9 * Math.max(1e-3, Math.abs(f[0])), "Re mu is the fitted slope");
        if (e.reason().isEmpty() || e.reason().contains("standard error")) {
            assertEquals(f[1] < 0.1 * Math.abs(f[0]) || f[1] < Rdr101Spectrum.SE_FLOOR, e.decided(), "the verdict: slope " + f[0] + " se " + f[1]);
        }
    }

    static void assertWithin(double expected, Estimate e, double relative, String what) {
        assertIsTheFit(e);
        assertTrue(e.decided(), what + " is decided: " + e.reason() + " " + Arrays.toString(e.history()));
        assertEquals(expected, e.reMu(), relative * Math.abs(expected), what + ": " + e.reMu());
    }

    // ---------------------------------------------------------------- FP64

    @Test
    void fp64SlowStableMode() {
        var e = Rdr101Spectrum.leading(Modes.real(-0.01, -3, -0.5, false), 100, 40, SEED);
        assertWithin(euler(-0.01), e, 0.005, "-0.01");
        assertEquals(40, e.history().length);
        assertEquals(40, e.roundT().length);
    }

    @Test
    void fp64UnstableModeKeepsItsSign() {
        var e = Rdr101Spectrum.leading(Modes.real(0.002, -3, -0.5, false), 100, 40, SEED);
        assertWithin(euler(0.002), e, 0.005, "+0.002");
        assertTrue(e.reMu() > 0);
    }

    /** A complex pair's Re mu is the Euler rate of the slowest block, read as the slope over the last 10 rounds. */
    @Test
    void fp64ComplexPairIsRecoveredAsItsEulerRate() {
        var e = Rdr101Spectrum.leading(Modes.pair(-0.005, 0.05, false), 100, 40, SEED);
        assertIsTheFit(e);
        assertTrue(e.decided(), e.reason());
        // Euler at dt 0.1 decays the slowest block (w = 1.2 x 0.05) at ln|1 + dt (-0.005 + 0.06i)| / dt = -0.00482
        assertEquals(-0.00482, e.reMu(), 0.05 * 0.00482, "fitted rate " + Arrays.toString(e.history()));
    }

    /**
     * Growth that does not settle stays undecided: one rotation rate for every block (the whole start turns together), so the largest entry
     * swings by ln sqrt 2 about a decay of 2e-4 a time unit, and the standard error of the fitted slope is as large as the slope.
     */
    @Test
    void growthThatDoesNotSettleStaysUndecided() {
        // Euler at dt 0.1 grows a pure rotation (|1 + i dt w| > 1), so re is set to leave the integrator's own rate at -2e-4
        double w = 0.3, re = (Math.sqrt(Math.exp(2 * DT * -2e-4) - DT * DT * w * w) - 1) / DT;
        var e = Rdr101Spectrum.leading(Modes.uniformPair(re, w, false), 100, 40, SEED);
        assertIsTheFit(e);
        assertFalse(e.decided(), "undecided: " + e);
        assertTrue(e.reason().contains("standard error"), e.reason());
        assertEquals(40, e.history().length);
    }

    /** The dense system at 30 variables: A = Q diag(lambda) Q^T, Q orthogonal and seeded; the slowest mode -0.05. */
    @Test
    void denseLinearSystemIsRecovered() {
        int n = 30;
        var rng = new Random(SEED);
        double[][] q = new double[n][n];
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) q[i][j] = rng.nextGaussian();
            for (int k = 0; k < j; k++) { // Gram-Schmidt against the columns before j
                double dot = 0;
                for (int i = 0; i < n; i++) dot += q[i][j] * q[i][k];
                for (int i = 0; i < n; i++) q[i][j] -= dot * q[i][k];
            }
            double norm = 0;
            for (int i = 0; i < n; i++) norm += q[i][j] * q[i][j];
            norm = Math.sqrt(norm);
            for (int i = 0; i < n; i++) q[i][j] /= norm;
        }
        double[] lambda = new double[n];
        lambda[0] = -0.05;
        for (int i = 1; i < n; i++) lambda[i] = -3 + 2.5 * rng.nextDouble();
        double[][] a = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double s = 0;
                for (int k = 0; k < n; k++) s += q[i][k] * lambda[k] * q[j][k];
                a[i][j] = s;
            }
        }
        double[] star = new double[n];
        Arrays.fill(star, LEVEL);
        var e = Rdr101Spectrum.leading(new Dense(a, star), 100, 40, SEED);
        assertWithin(euler(-0.05), e, 0.01, "-0.05 on the dense system");
    }

    // ---------------------------------------------------------------- FP32

    /** The slow modes the K = 2 line state has (-0.0029) and the K = 12's (about -0.002): read to 1% from FP32 rates, at either eps. */
    @Test
    void fp32SlowStableModeIsReadWhateverTheEps() {
        for (double lambda : new double[] {-0.0029, -0.01}) {
            var a = Rdr101Spectrum.leading(Modes.real(lambda, -3, -0.5, true), 100, 40, SEED, Config.DEFAULT.withEps(1e-3));
            var b = Rdr101Spectrum.leading(Modes.real(lambda, -3, -0.5, true), 100, 40, SEED, Config.DEFAULT.withEps(1e-2));
            assertWithin(euler(lambda), a, 0.01, lambda + " at eps 1e-3");
            assertWithin(euler(lambda), b, 0.01, lambda + " at eps 1e-2");
            assertEquals(a.reMu(), b.reMu(), 0.01 * Math.abs(b.reMu()), "agree across eps to 1%");
        }
    }

    @Test
    void fp32SlowUnstableModeIsPositiveAndDecided() {
        var e = Rdr101Spectrum.leading(Modes.real(0.002, -3, -0.5, true), 100, 40, SEED);
        assertWithin(euler(0.002), e, 0.01, "+0.002");
        assertTrue(e.reMu() > 0);
    }

    @Test
    void fp32ComplexPairIsRecoveredAsItsEulerRate() {
        var e = Rdr101Spectrum.leading(Modes.pair(-0.005, 0.05, true), 100, 40, SEED);
        assertIsTheFit(e);
        assertTrue(e.decided(), e.reason());
        assertEquals(-0.00482, e.reMu(), 0.05 * 0.00482, "fitted rate " + Arrays.toString(e.history()));
    }

    /**
     * A trajectory of float Euler steps cannot see this mode: at lambda -0.0029 and dt 0.1 a state 2e-5 off its equilibrium moves by 5.8e-9 a
     * step, under half a rounding step at 0.4 (1.5e-8), so it never moves and a power iteration over such trajectories reads 0 (and a
     * larger offset reads a lower magnitude than the mode has). The linearized iteration reads the mode.
     */
    @Test
    void aPerturbationAFloatTrajectoryFreezesIsStillReadAtItsEigenvalue() {
        double lambda = -0.0029;
        float star = (float) LEVEL, x = star + 2e-5f;
        float start = x;
        for (int s = 0; s < 100_000; s++) x += (float) DT * (float) (lambda * (x - star)); // the kit's step: x + dt rate, in float
        assertEquals(start, x, 0f, "the float trajectory did not move in 10,000 time units");
        var e = Rdr101Spectrum.leading(Modes.real(lambda, -3, -0.5, true), 100, 40, SEED);
        assertWithin(euler(lambda), e, 0.01, "the same mode through the linearized iteration");
    }

    /**
     * A field that does not respond is a failure of the measurement, not a marginal eigenvalue: a rate of 5e-6 x (1e-4 perturbation) is
     * 5e-10, far below half a float rounding step over a probe step of 1, so every difference rounds to 0.
     */
    @Test
    void aFrozenPerturbationIsAMeasurementFailureNotAnEigenvalue() {
        for (double lambda : new double[] {5e-6, -5e-6}) {
            var e = Rdr101Spectrum.leading(Modes.all(lambda, true), 100, 40, SEED, Config.DEFAULT.withEps(1e-4));
            assertFalse(e.decided(), "lambda " + lambda + ": " + e);
            assertTrue(e.reason().contains("did not respond"), e.reason());
            assertEquals(0, e.history().length, "no round was counted");
        }
    }

    @Test
    void anUndecidedEstimateOnEitherSideOfTheTargetIsAMiss() {
        var neg = new Estimate(-0.01, true, new double[0], new double[0], "");
        var undecided = new Estimate(Double.NaN, false, new double[0], new double[0], "x");
        var fast = new Estimate(-0.02, true, new double[0], new double[0], "");
        assertTrue(Rdr101Spectrum.meetsPart1(fast, neg), "-0.02 <= -0.01 / 2");
        assertFalse(Rdr101Spectrum.meetsPart1(new Estimate(-0.004, true, new double[0], new double[0], ""), neg));
        assertFalse(Rdr101Spectrum.meetsPart1(undecided, neg));
        assertFalse(Rdr101Spectrum.meetsPart1(fast, undecided));
        var pos = new Estimate(0.002, true, new double[0], new double[0], "");
        assertTrue(Rdr101Spectrum.meetsPart1(new Estimate(0.002, true, new double[0], new double[0], ""), pos), "mu2 >= 0: mu12 <= mu2");
        assertFalse(Rdr101Spectrum.meetsPart1(new Estimate(0.0021, true, new double[0], new double[0], ""), pos));
    }

    @Test
    void theStartIsSeededAndTheBaseIsNeverWritten() {
        var field = Modes.real(-0.01, -3, -0.5, false);
        double[] before = field.base();
        var a = Rdr101Spectrum.leading(field, 100, 12, SEED);
        var b = Rdr101Spectrum.leading(field, 100, 12, SEED);
        assertArrayEquals(before, field.base(), 0, "the base is only read");
        assertArrayEquals(a.history(), b.history(), 0, "same seed, same rates");
        var pair = Modes.pair(-0.005, 0.05, false);
        assertFalse(Arrays.equals(Rdr101Spectrum.leading(pair, 100, 12, SEED).history(), Rdr101Spectrum.leading(pair, 100, 12, SEED + 1).history()), "another seed draws another start");
    }

    // ---------------------------------------------------------------- KitRateField over the production circuit

    static final int ROWS = 6, COLS = 10, BATCH = 2, MEMBER = 1;

    static LaminartCircuit kitCircuit() {
        var c = new LaminartCircuit(new LaminartLattice(ROWS, COLS, 2), BATCH, LaminartCircuitOptionsTest.kernels(),
                                    LaminartCircuitOptionsTest.kernels());
        float[] line = new float[ROWS * COLS], other = new float[ROWS * COLS];
        for (int col = 2; col < 8; col++) {
            line[2 * COLS + col] = .5f;
            line[3 * COLS + col] = .5f;
        }
        for (int col = 1; col < 9; col++) other[4 * COLS + col] = .3f;
        c.stimulus(line, MEMBER, 0f, 0f, 0f);
        c.stimulus(other, 0, 0f, 0f, 0f);
        return c;
    }

    static LaminartCircuit stepped(int steps) {
        var c = kitCircuit();
        for (int s = 0; s < steps; s++) c.step(.1f);
        return c;
    }

    static float[] member(LaminartCircuit c, boolean v2) {
        var m = v2 ? c.v2() : c.v1();
        float[] out = new float[m.stateSize()];
        m.read(MEMBER, out, 0);
        return out;
    }

    static float[] otherMember(LaminartCircuit c) {
        float[] out = new float[c.v1().stateSize() + c.v2().stateSize()];
        c.v1().read(0, out, 0);
        c.v2().read(0, out, c.v1().stateSize());
        return out;
    }

    /** Writes the member's m, z and s of V1 then V2 (the old stepper's layout) and rebuilds x, y and C. */
    static void push(LaminartCircuit c, double[] v) {
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets();
        int nk = o1[3] - o1[2];
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < nk; i++) {
                c.v1().state()[(o1[2 + j] + i) * BATCH + MEMBER] = (float) v[j * nk + i];
                c.v2().state()[(o2[j] + i) * BATCH + MEMBER] = (float) v[(3 + j) * nk + i];
            }
        }
        c.solve();
    }

    static double[] mzs(LaminartCircuit c) {
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets();
        int nk = o1[3] - o1[2];
        double[] v = new double[6 * nk];
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < nk; i++) {
                v[j * nk + i] = c.v1().state()[(o1[2 + j] + i) * BATCH + MEMBER];
                v[(3 + j) * nk + i] = c.v2().state()[(o2[j] + i) * BATCH + MEMBER];
            }
        }
        return v;
    }

    @Test
    void theRateFieldHoldsV1sLgnMZSAndV2sMZSAndNeverWritesTheCircuitItReads() {
        var c = stepped(300);
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets();
        int nk = o1[3] - o1[2];
        var field = new KitRateField(c, Rdr101SpectrumTest::kitCircuit, MEMBER, false);
        assertEquals((o1[5] - o1[0]) + (o2[3] - o2[0]), field.size(), "v+, v-, m, z, s of V1 and m, z, s of V2");
        assertEquals(3 * nk + (o1[2] - o1[0]) + 3 * nk, field.size());
        float[] v1 = member(c, false), v2 = member(c, true), other = otherMember(c);
        double[] x = field.base();
        for (int i = 0; i < x.length; i++) x[i] += 1e-2 * (1 + i % 5);
        field.rate(x);
        field.rate(field.base());
        assertArrayEquals(v1, member(c, false), 0f, "member 1 of V1");
        assertArrayEquals(v2, member(c, true), 0f, "member 1 of V2");
        assertArrayEquals(other, otherMember(c), 0f, "member 0");
    }

    /**
     * The rate is the circuit's own: write the state into a fresh circuit, solve, take one Euler step of the probe dt, and (after - before) / dt
     * is it, bit for bit, at the base and at a perturbed state (whose x, y and C are rebuilt from the new m and z).
     */
    @Test
    void theRateIsOneEulerStepOfTheCircuitFromTheStateWritten() {
        var c = stepped(300);
        var field = new KitRateField(c, Rdr101SpectrumTest::kitCircuit, MEMBER, false);
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets();
        double[] x = field.base();
        for (int i = 0; i < x.length; i++) x[i] += 1e-2 * (1 + i % 5);
        for (double[] at : new double[][] {field.base(), x}) {
            double[] got = field.rate(at);
            float dt = (float) field.probeDt();
            var ref = kitCircuit();
            ref.v1().load(MEMBER, member(c, false), 0);
            ref.v2().load(MEMBER, member(c, true), 0);
            int p = 0;
            int[][] groups = {{0, o1[0], o1[1] - o1[0]}, {0, o1[1], o1[2] - o1[1]}, {0, o1[2], o1[3] - o1[2]}, {0, o1[3], o1[4] - o1[3]}, {0, o1[4], o1[5] - o1[4]},
                              {1, o2[0], o2[1] - o2[0]}, {1, o2[1], o2[2] - o2[1]}, {1, o2[2], o2[3] - o2[2]}};
            for (int[] g : groups) {
                float[] st = g[0] == 0 ? ref.v1().state() : ref.v2().state();
                for (int i = 0; i < g[2]; i++) st[(g[1] + i) * BATCH + MEMBER] = (float) at[p++];
            }
            ref.solve();
            float[] before = new float[field.size()], after = new float[field.size()];
            p = 0;
            for (int[] g : groups) {
                float[] st = g[0] == 0 ? ref.v1().state() : ref.v2().state();
                for (int i = 0; i < g[2]; i++) before[p++] = st[(g[1] + i) * BATCH + MEMBER];
            }
            ref.step(dt);
            p = 0;
            for (int[] g : groups) {
                float[] st = g[0] == 0 ? ref.v1().state() : ref.v2().state();
                for (int i = 0; i < g[2]; i++) after[p++] = st[(g[1] + i) * BATCH + MEMBER];
            }
            double moved = 0;
            for (int i = 0; i < got.length; i++) {
                assertEquals(((double) after[i] - (double) before[i]) / dt, got[i], 0, "variable " + i);
                moved = Math.max(moved, Math.abs(got[i]));
            }
            assertTrue(moved > 1e-6, "the state moves, so the check is not vacuous: " + moved);
        }
    }

    @Test
    void v2AloneIsTheWholeFieldsV2RatesWithV1HeldAtTheBase() {
        var c = stepped(300);
        int nk = c.stateOffsets()[3] - c.stateOffsets()[2];
        var whole = new KitRateField(c, Rdr101SpectrumTest::kitCircuit, MEMBER, false);
        var only = new KitRateField(c, Rdr101SpectrumTest::kitCircuit, MEMBER, true, whole.probeDt());
        assertEquals(3 * nk, only.size(), "m, z and s of V2 only");
        double[] rw = whole.rate(whole.base()), ro = only.rate(only.base());
        for (int i = 0; i < 3 * nk; i++) assertEquals(rw[rw.length - 3 * nk + i], ro[i], 0, "V2 rate " + i + " at the base, V1 where it is");
        // the same push of V2's variables gives the same V2 rates in both, V1 being at the base in each
        double[] x = only.base();
        for (int i = 0; i < x.length; i++) x[i] += 1e-2;
        double[] moved = only.rate(x);
        double[] xw = whole.base();
        for (int i = xw.length - 3 * nk; i < xw.length; i++) xw[i] += 1e-2;
        double[] rw2 = whole.rate(xw);
        for (int i = 0; i < 3 * nk; i++) assertEquals(rw2[rw2.length - 3 * nk + i], moved[i], 0, "the same V2 rate with V1 at the base in both");
    }

    /**
     * RDR-101 and CLAUDE.md "ODE fidelity": the rate field steps the production circuit, and one Euler step of m, z and s
     * is the printed term-by-term update, evaluated here from the circuit's own reductions: eq 19 (m, additive), eq 20
     * (z, shunting with floor psi) and eq 21 (s, additive), each in both areas, on a perturbed state. Attention is off.
     */
    @Test
    void theCircuitsStepIsEquations19To21TermByTerm() {
        var c = stepped(300);
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets(), s1 = c.scratchOffsets(), s2 = c.v2ScratchOffsets();
        int nk = o1[3] - o1[2];
        double[] v = mzs(c);
        for (int i = 0; i < v.length; i++) v[i] += 1e-3 * (1 + i % 7);
        push(c, v);
        float dt = .1f;
        double[][] want = new double[2][3 * nk];
        // V1: scratch is [A, B, sum W- m, sum W+ m, sum H F(z), T+ s, T- s]; V2: [sum W- m, sum W+ m, sum H F(z), T+ s, T- s]
        want[0] = predicted(c, c.v1().state(), c.v1().scratch(), o1[2], o1[3], o1[4], o1[5], o1[6], s1[2], s1[4], s1[5], s1[6], nk, dt);
        want[1] = predicted(c, c.v2().state(), c.v2().scratch(), o2[0], o2[1], o2[2], o2[3], o2[4], s2[0], s2[2], s2[3], s2[4], nk, dt);
        c.step(dt);
        double worst = 0;
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < nk; i++) {
                float g1 = c.v1().state()[(o1[2 + j] + i) * BATCH + MEMBER], g2 = c.v2().state()[(o2[j] + i) * BATCH + MEMBER];
                worst = Math.max(worst, Math.max(Math.abs(g1 - want[0][j * nk + i]), Math.abs(g2 - want[1][j * nk + i])));
            }
        }
        assertTrue(worst < 2e-6, "one Euler step of eqs 19, 20, 21 in both areas: largest difference " + worst);
    }

    /** m' = delta_m (-m + eta- x - m f(sum W- m)); z' = delta_z (-z + (1 - z)(lambda [y]+ + sum H F(z)) - (z + psi) T+ s); s' = delta_s (-s + sum H F(z) - s T- s). */
    static double[] predicted(LaminartCircuit c, float[] st, float[] sc, int mo, int zo, int so, int xo, int yo, int wm, int hf,
                              int tp, int tm, int nk, float dt) {
        double[] out = new double[3 * nk];
        var o = LaminartCircuit.Options.PRINT;
        double n6 = Math.pow(LaminartCircuit.NU, LaminartCircuit.NEXP);
        for (int i = 0; i < nk; i++) {
            int b = MEMBER, k = i * BATCH + b;
            double m = st[mo * BATCH + k], z = st[zo * BATCH + k], s = st[so * BATCH + k], x = st[xo * BATCH + k], y = st[yo * BATCH + k];
            double w = sc[wm * BATCH + k], hF = sc[hf * BATCH + k], tPlus = sc[tp * BATCH + k], tMinus = sc[tm * BATCH + k];
            double f = LaminartCircuit.MU * Math.pow(w, LaminartCircuit.NEXP) / (n6 + Math.pow(w, LaminartCircuit.NEXP)); // eq 16
            out[i] = m + dt * LaminartCircuit.DELTA_M * (-m + LaminartCircuit.ETA_MINUS * x - m * f); // eq 19
            out[nk + i] = z + dt * LaminartCircuit.DELTA_Z
                          * (-z + (1 - z) * (o.lambda() * Math.max(y, 0) + hF) - (z + o.psi()) * tPlus); // eq 20
            out[2 * nk + i] = s + dt * LaminartCircuit.DELTA_S * (-s + hF - s * tMinus); // eq 21
        }
        return out;
    }

    /** The estimator on the production circuit, small and short: it runs, reads the base, and stays inside its own rules. */
    @Test
    void leadingRunsOnTheKit() {
        var c = stepped(600);
        var field = new KitRateField(c, Rdr101SpectrumTest::kitCircuit, MEMBER, false);
        var e = Rdr101Spectrum.leading(field, 20, 12, SEED);
        System.out.println("kit leading: " + e);
        assertEquals(12, e.history().length);
        for (double t : e.roundT()) assertEquals(20, t, 1e-6, "round T");
        assertFalse(Double.isNaN(e.reMu()));
        assertNotEquals(0, e.history().length);
    }

    /**
     * The eigenvalue of the production circuit does not depend on the perturbation over the range the run uses: eps 1e-2 and 2e-2 agree to 1%
     * on a settled small kit circuit, the guard on (the probe dt is then below 1 and the difference's rounding is ulp / D). At 1e-3 the same
     * rounding is a few per cent of a slow mode, which is why the run's main eps is 2e-2 and 1e-3 is not its check (Calibration).
     */
    @Test
    void theKitEigenvalueAgreesAcrossTheEpsOfTheRun() {
        var c = stepped(3000);
        var field = new KitRateField(c, Rdr101SpectrumTest::kitCircuit, MEMBER, false);
        var lo = Rdr101Spectrum.leading(field, 50, 14, SEED, Rdr101Spectrum.Config.DEFAULT.withEps(1e-2));
        var hi = Rdr101Spectrum.leading(field, 50, 14, SEED, Rdr101Spectrum.Config.DEFAULT.withEps(2e-2));
        System.out.printf("kit eigenvalue: eps 1e-2 %.7g, eps 2e-2 %.7g, probe dt %.4f%n", lo.reMu(), hi.reMu(), field.probeDt());
        assertTrue(lo.decided() && hi.decided(), lo.reason() + " / " + hi.reason());
        assertEquals(lo.reMu(), hi.reMu(), 0.01 * Math.abs(hi.reMu()), "to 1% of the larger-eps value");
    }
}
