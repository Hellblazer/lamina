// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Stepper;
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
 * RDR-101 Step 7: the power iteration of {@link Rdr101Spectrum} on linear systems with known spectra (FP64 and the kit's
 * FP32 arithmetic), its discard guard, and {@link KitStepper} over the production {@link LaminartCircuit}.
 *
 * <p>The linear systems have 2000 variables and a sparse A (a diagonal, or 2 x 2 rotation blocks on the diagonal): the
 * dense {@link Rdr098Stability.Linear} costs 4 million multiplies a step and a 40-round estimate runs up to 80,000 steps,
 * so the 2000-variable cases use {@link Modes}; {@code Linear} itself is used at 30 variables in
 * {@link #denseLinearSystemIsRecovered}. Euler at dt 0.1 contracts a mode lambda by 1 + dt lambda a step, so the rate it
 * can measure is ln|1 + dt lambda| / dt, within 0.1% of lambda for the small modes and 1.4 times it for lambda = -5; the
 * tests compare with lambda where the two agree to the tolerance and with the Euler rate where they do not.
 */
class Rdr101SpectrumTest {

    static final int N = 2000;
    static final long SEED = 101001;
    static final double DT = Rdr098Stability.RUN_DT;
    /** The settled level the FP32 systems sit at: the kit's m, z and s are near it, where a float step is about 3e-8. */
    static final double LEVEL = 0.4;

    // ---------------------------------------------------------------- the linear systems

    /**
     * x' = A (x - x*) with x* = 0.4 everywhere and A sparse: {@code pairs} 2 x 2 blocks [[re, -im], [im, re]] on the first
     * 2 pairs variables, then a diagonal. The perturbable variables are all of them, with no bounds. In FP32 the state is a
     * float array and the step is the kit's: the rate in float, x += dt f in float. It starts at the fixed point.
     */
    static final class Modes implements Stepper {
        private final boolean fp32;
        private final int pairs;
        private final double re;
        private final double[] im; // one rotation rate per block
        private final double[] diag; // variables 2 pairs ..
        private final double[] x64;
        private final float[] x32;

        private Modes(boolean fp32, int pairs, double re, double[] im, double[] diag, double[] x64, float[] x32) {
            this.fp32 = fp32;
            this.pairs = pairs;
            this.re = re;
            this.im = im;
            this.diag = diag;
            this.x64 = x64;
            this.x32 = x32;
        }

        private static Modes at(boolean fp32, int pairs, double re, double[] im, double[] diag) {
            int n = 2 * pairs + diag.length;
            double[] x64 = new double[n];
            float[] x32 = new float[n];
            Arrays.fill(x64, LEVEL);
            Arrays.fill(x32, (float) LEVEL);
            return new Modes(fp32, pairs, re, im, diag, fp32 ? null : x64, fp32 ? x32 : null);
        }

        /** The slowest mode lambda at variable 0 and the rest drawn (seeded) from [lo, hi], every one below lambda. */
        static Modes real(double lambda, double lo, double hi, boolean fp32) {
            var rng = new Random(SEED + 7);
            double[] d = new double[N];
            d[0] = lambda;
            for (int i = 1; i < N; i++) d[i] = lo + (hi - lo) * rng.nextDouble();
            return at(fp32, 0, 0, new double[0], d);
        }

        /**
         * 700 blocks with the eigenvalues re plus or minus i w, w drawn (seeded) from [0.8 im, 1.2 im], and 600 real modes
         * drawn from [-3, -0.5]. One rotation rate for every block would turn the whole start the same way, and the largest
         * entry of a box-shaped start swings by up to sqrt 2 with the angle (the support function of a square); the spread
         * of rates scrambles the angles, so the largest entry follows e^(re t) as it does in a system where many
         * variables carry the pair.
         */
        static Modes pair(double re, double im, boolean fp32) {
            var rng = new Random(SEED + 11);
            double[] w = new double[700];
            for (int i = 0; i < w.length; i++) w[i] = im * (0.8 + 0.4 * rng.nextDouble());
            double[] d = new double[N - 1400];
            for (int i = 0; i < d.length; i++) d[i] = -3 + 2.5 * rng.nextDouble();
            return at(fp32, 700, re, w, d);
        }

        /**
         * 700 blocks with the eigenvalues re plus or minus i w, one w for all of them, and 600 real modes as in {@link #pair}. The whole
         * start turns together, so the largest entry swings by up to sqrt 2 (ln 0.35) about e^(re t) with the phase of the rotation.
         */
        static Modes uniformPair(double re, double w, boolean fp32) {
            var rng = new Random(SEED + 11);
            double[] ws = new double[700];
            Arrays.fill(ws, w);
            double[] d = new double[N - 1400];
            for (int i = 0; i < d.length; i++) d[i] = -3 + 2.5 * rng.nextDouble();
            return at(fp32, 700, re, ws, d);
        }

        /** Every mode lambda. */
        static Modes all(double lambda, boolean fp32) {
            double[] d = new double[N];
            Arrays.fill(d, lambda);
            return at(fp32, 0, 0, new double[0], d);
        }

        @Override public int size() { return fp32 ? x32.length : x64.length; }

        @Override public double[] get() {
            if (!fp32) return x64.clone();
            double[] out = new double[x32.length];
            for (int i = 0; i < out.length; i++) out[i] = x32[i];
            return out;
        }

        @Override public void set(double[] v) {
            for (int i = 0; i < v.length; i++) {
                if (fp32) x32[i] = (float) v[i]; else x64[i] = v[i];
            }
        }

        @Override public double lower(int i) { return Double.NEGATIVE_INFINITY; }

        @Override public double upper(int i) { return Double.POSITIVE_INFINITY; }

        @Override public boolean mirrored() { return false; }

        @Override public int mirror(int i) { throw new UnsupportedOperationException(); }

        @Override public double step(double dt) {
            int n = size();
            double rate = 0;
            if (fp32) {
                float d = (float) dt, star = (float) LEVEL, a = (float) re;
                float[] f = new float[n];
                for (int p = 0; p < pairs; p++) {
                    float b = (float) im[p], u = x32[2 * p] - star, v = x32[2 * p + 1] - star;
                    f[2 * p] = a * u - b * v;
                    f[2 * p + 1] = b * u + a * v;
                }
                for (int i = 2 * pairs; i < n; i++) f[i] = (float) diag[i - 2 * pairs] * (x32[i] - star);
                for (int i = 0; i < n; i++) {
                    rate = Math.max(rate, Math.abs(f[i]));
                    x32[i] += d * f[i];
                }
            } else {
                double[] f = new double[n];
                for (int p = 0; p < pairs; p++) {
                    double u = x64[2 * p] - LEVEL, v = x64[2 * p + 1] - LEVEL;
                    f[2 * p] = re * u - im[p] * v;
                    f[2 * p + 1] = im[p] * u + re * v;
                }
                for (int i = 2 * pairs; i < n; i++) f[i] = diag[i - 2 * pairs] * (x64[i] - LEVEL);
                for (int i = 0; i < n; i++) {
                    rate = Math.max(rate, Math.abs(f[i]));
                    x64[i] += dt * f[i];
                }
            }
            return rate;
        }

        @Override public Stepper copy() {
            return new Modes(fp32, pairs, re, im, diag, fp32 ? null : x64.clone(), fp32 ? x32.clone() : null);
        }
    }

    static double euler(double lambda) { return Math.log(Math.abs(1 + DT * lambda)) / DT; }

    /**
     * The estimate's rule recomputed from its own record: the log of the largest entry is the running sum of rate x length, the line
     * is fitted by least squares over the window's start and the end of each of the last 10 rounds, and the verdict is the standard
     * error against 10% of |slope| (or the marginal floor). Returns {slope, standard error}.
     */
    static double[] refit(Estimate e) {
        double[] rate = e.history(), len = e.roundT();
        int rounds = Math.min(10, rate.length), first = rate.length - rounds;
        double[] x = new double[rounds + 1], y = new double[rounds + 1];
        double t = 0, log = 0;
        for (int i = 0; i < first; i++) { // the window starts where the earlier rounds end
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

    /** Re mu is the fitted slope and the verdict is the rule on its standard error, for every estimate with two or more counted rounds. */
    static void assertIsTheFit(Estimate e) {
        double[] f = refit(e);
        assertEquals(f[0], e.reMu(), 1e-9 * Math.max(1e-3, Math.abs(f[0])), "Re mu is the fitted slope");
        if (e.reason().isEmpty() || e.reason().contains("standard error")) {
            assertEquals(f[1] < 0.1 * Math.abs(f[0]) || f[1] < Rdr101Spectrum.MARGINAL, e.decided(), "the verdict: slope " + f[0] + " se " + f[1]);
        }
    }

    static void assertWithin(double expected, Estimate e, double relative, String what) {
        assertIsTheFit(e);
        assertTrue(e.decided(), what + " is decided: " + e.reason() + " " + Arrays.toString(e.history()) + " T " + Arrays.toString(e.roundT()));
        assertEquals(expected, e.reMu(), relative * Math.abs(expected), what + ": " + e.reMu());
    }

    // ---------------------------------------------------------------- FP64

    @Test
    void fp64SlowStableMode() {
        var e = Rdr101Spectrum.leading(Modes.real(-0.01, -3, -0.5, false), 100, 40, SEED);
        assertWithin(-0.01, e, 0.05, "-0.01");
        assertEquals(40, e.history().length, "the pilot round is not counted");
        assertEquals(40, e.roundT().length);
    }

    @Test
    void fp64ComplexPairIsRecoveredAsItsRealPart() {
        var e = Rdr101Spectrum.leading(Modes.pair(-0.005, 0.05, false), 100, 40, SEED);
        assertPairRecovered(e, 0.05);
    }

    /**
     * The pair's Re mu is the slope fitted to the log of the largest entry over the last 10 rounds, and it is decided, within the
     * tolerance. The largest entry of a rotating difference is not a smooth function of the phase, so single rounds scatter by
     * about 10% (ln g by 0.05 over T = 100) and the spread of the last 10 rates was too wide for a decided verdict; the scatter
     * about the line is bounded and does not grow with the window, so the fit's standard error is a small share of the slope. The
     * growth over all 40 rounds (the rates weighted by their lengths) still follows e^(Re mu t).
     */
    static void assertPairRecovered(Estimate e, double relative) {
        double[] h = e.history();
        double lo = Double.POSITIVE_INFINITY, hi = Double.NEGATIVE_INFINITY, mean = 0;
        for (int i = h.length - 10; i < h.length; i++) {
            lo = Math.min(lo, h[i]);
            hi = Math.max(hi, h[i]);
            mean += h[i] / 10;
        }
        System.out.printf(java.util.Locale.ROOT, "pair: fitted rate %.6f decided %b; the last 10 rates' mean %.6f, spread %.6f (%.0f%% of |mean|; the old rule needed under 10%%)%n",
                          e.reMu(), e.decided(), mean, hi - lo, 100 * (hi - lo) / Math.abs(mean));
        assertIsTheFit(e);
        assertTrue(e.decided(), "the pair is decided: " + e.reason());
        assertEquals(-0.005, e.reMu(), relative * 0.005, "fitted rate over the last 10 rounds " + Arrays.toString(e.history()));
        double growth = 0, time = 0;
        for (int i = 0; i < e.history().length; i++) {
            growth += e.history()[i] * e.roundT()[i];
            time += e.roundT()[i];
        }
        // Euler at dt 0.1 decays the slowest block (w = 1.2 x 0.05) at ln|1 + dt (-0.005 + 0.06i)| / dt = -0.00482
        assertEquals(-0.00482, growth / time, 0.02 * 0.00482, "growth over all 40 rounds");
    }

    /**
     * Growth that does not settle stays undecided: one rotation rate for every block (the whole start turns together), so the largest
     * entry swings by ln sqrt 2 about a decay of 2e-4 a time unit (the integrator's rate), and the standard error of the fitted slope (about 1e-4 over a
     * window of about 1000 time units) is as large as the slope. The fit is not wrong by much, it is not resolved.
     */
    @Test
    void growthThatDoesNotSettleStaysUndecided() {
        for (boolean fp32 : new boolean[] {false, true}) {
            // Euler at dt 0.1 grows a pure rotation (|1 + i dt w| > 1), so re is set to leave the integrator's own rate at -2e-4
            double w = 0.3, re = (Math.sqrt(Math.exp(2 * DT * -2e-4) - DT * DT * w * w) - 1) / DT;
            var e = Rdr101Spectrum.leading(Modes.uniformPair(re, w, fp32), 100, 40, SEED);
            assertIsTheFit(e);
            assertFalse(e.decided(), (fp32 ? "FP32 " : "FP64 ") + "is undecided: " + e);
            assertTrue(e.reason().contains("standard error"), e.reason());
            assertEquals(40, e.history().length);
        }
    }

    @Test
    void fp64UnstableModeKeepsItsSign() {
        var e = Rdr101Spectrum.leading(Modes.real(0.002, -3, -0.5, false), 100, 40, SEED);
        assertWithin(0.002, e, 0.05, "+0.002");
        assertTrue(e.reMu() > 0);
    }

    /** The dense {@link Rdr098Stability.Linear} the RDR names, at 30 variables: A = Q diag(lambda) Q^T, Q orthogonal and seeded. */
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
        var e = Rdr101Spectrum.leading(Rdr098Stability.Linear.of(a, star, star), 100, 40, SEED);
        assertWithin(euler(-0.05), e, 0.05, "-0.05 on the dense Linear");
    }

    // ---------------------------------------------------------------- FP32

    @Test
    void fp32SlowStableMode() {
        assertWithin(-0.01, Rdr101Spectrum.leading(Modes.real(-0.01, -3, -0.5, true), 100, 40, SEED), 0.10, "-0.01");
    }

    @Test
    void fp32ComplexPairIsRecoveredAsItsRealPart() {
        assertPairRecovered(Rdr101Spectrum.leading(Modes.pair(-0.005, 0.05, true), 100, 40, SEED), 0.10);
    }

    /** The slow unstable mode: amplitude 1e-3 (at 1e-4 one float step of 0.002 x 1e-4 x 0.1 is below half a rounding step, and it reads about 30% high). */
    @Test
    void fp32SlowUnstableModeIsPositiveAndDecided() {
        var e = Rdr101Spectrum.leading(Modes.real(0.002, -3, -0.5, true), 100, 40, SEED,
                                       Config.DEFAULT.withAmplitude(1e-3));
        assertWithin(0.002, e, 0.10, "+0.002");
        assertTrue(e.reMu() > 0);
    }

    /** -0.2 decays e^-20 in 100 time units, far below the rounding floor: the pilot and the adaptive length are what resolve it. */
    @Test
    void fp32FastStableModeNeedsThePilotAndTheAdaptiveLength() {
        var e = Rdr101Spectrum.leading(Modes.real(-0.2, -3, -0.5, true), 100, 40, SEED);
        assertWithin(-0.2, e, 0.10, "-0.2");
        assertEquals(40, e.history().length);
        // the pilot reads the start's mixture of modes (the faster ones lead the largest entry), so the first counted round is
        // short; once the slowest mode leads, the rounds settle at 2.3 / 0.2 = 11.5 time units
        assertTrue(e.roundT()[0] < 11, "first counted round " + e.roundT()[0]);
        assertEquals(11.4, e.roundT()[39], 1.0, "last counted round");
        assertEquals(0, e.discardedT().length, "nothing fell below the floor");

        var fixed = Rdr101Spectrum.leading(Modes.real(-0.2, -3, -0.5, true), 100, 40, SEED,
                                           Config.DEFAULT.withPilot(false).withAdaptive(false));
        assertTrue(!fixed.decided() || fixed.reMu() > -0.1,
                   "T fixed at 100 with no pilot reads undecided or above -0.1, not -0.2: " + fixed);
        assertTrue(fixed.discardedT().length > 0, "the 100-unit round ended below the rounding floor");
    }

    /** Euler at dt 0.1 on lambda = -5 contracts 0.5 a step: 10 steps leave 1e-4 x 2^-10 = 1e-7, below the guard's 1e-6. */
    @Test
    void fp32GuardDiscardsAndHalvesBelowTheFloor() {
        var e = Rdr101Spectrum.leading(Modes.real(-5, -9, -6, true), 100, 40, SEED);
        assertWithin(euler(-5), e, 0.10, "-5 as the Euler rate");
        assertEquals(-6.93, e.reMu(), 0.1);
        assertTrue(e.discardedT().length > 0, "a T = 1 round was discarded");
        assertEquals(1.0, e.discardedT()[0], 1e-6, "the pilot at T = 1 is the first discard");
        double min = Arrays.stream(e.roundT()).min().getAsDouble();
        assertTrue(min < 1, "the accepted rounds are shorter than the floor of 1: " + min);
        assertEquals(0.5, min, 1e-6, "one halving: 5 steps");
    }

    /** dt 0.125 and lambda = -8: 1 + dt lambda = 0, so the difference is exactly zero after one float step. */
    @Test
    void fp32ExactFixedPointEndsUndecidedAfterThreeDiscards() {
        var e = Rdr101Spectrum.leading(Modes.all(-8, true), 100, 40, SEED, Config.DEFAULT.withDt(0.125));
        assertFalse(e.decided());
        assertEquals(3, e.discardedT().length, "three discards in a row, at any T");
        assertEquals(0, e.history().length);
        assertTrue(Double.isNaN(e.reMu()));
        assertArrayEquals(new double[] {1.0, 0.5, 0.25}, e.discardedT(), 1e-9, "T = 1, then halved twice (8, 4, 2 steps of 0.125)");
    }

    @Test
    void fp32SpectraNearZeroAreMarginalAndCompareAsZero() {
        // a float step of 5e-6 x 1e-4 x 0.1 is 5e-11, far below 0.4's rounding step 3e-8: the state does not move
        var plus = Rdr101Spectrum.leading(Modes.all(5e-6, true), 100, 40, SEED);
        var minus = Rdr101Spectrum.leading(Modes.all(-5e-6, true), 100, 40, SEED);
        assertTrue(plus.decided() && plus.marginal(), "+5e-6: " + plus);
        assertTrue(minus.decided() && minus.marginal(), "-5e-6: " + minus);
        assertEquals(0, plus.comparable());
        assertEquals(0, minus.comparable());
        // against a hand-set mu2
        var mu2Marginal = new Estimate(-5e-6, true, new double[0], new double[0], new double[0], "");
        var mu2Positive = new Estimate(0.002, true, new double[0], new double[0], new double[0], "");
        var mu2Negative = new Estimate(-0.01, true, new double[0], new double[0], new double[0], "");
        for (var mu12 : new Estimate[] {plus, minus}) {
            assertTrue(Rdr101Spectrum.meetsPart1(mu12, mu2Marginal), "0 <= 0: marginal against marginal meets");
            assertTrue(Rdr101Spectrum.meetsPart1(mu12, mu2Positive), "0 <= mu2 meets when mu2 >= 0");
            assertFalse(Rdr101Spectrum.meetsPart1(mu12, mu2Negative), "0 > mu2 / 2 misses when mu2 < 0 is decided");
        }
        var undecided = new Estimate(Double.NaN, false, new double[0], new double[0], new double[0], "x");
        assertFalse(Rdr101Spectrum.meetsPart1(undecided, mu2Positive), "undecided counts as a miss");
        assertFalse(Rdr101Spectrum.meetsPart1(plus, undecided));
        // outside the marginal band the value is compared as it is
        var decidedNeg = new Estimate(-0.02, true, new double[0], new double[0], new double[0], "");
        assertTrue(Rdr101Spectrum.meetsPart1(decidedNeg, mu2Negative), "-0.02 <= -0.01 / 2");
        assertFalse(Rdr101Spectrum.meetsPart1(new Estimate(-0.004, true, new double[0], new double[0], new double[0], ""), mu2Negative));
    }

    @Test
    void theStartIsSeededAndTheSettledStepperIsNeverStepped() {
        var settled = Modes.real(-0.01, -3, -0.5, false);
        double[] before = settled.get();
        var a = Rdr101Spectrum.leading(settled, 100, 12, SEED);
        var b = Rdr101Spectrum.leading(settled, 100, 12, SEED);
        assertArrayEquals(before, settled.get(), 0, "the settled state is only copied");
        assertArrayEquals(a.history(), b.history(), 0, "same seed, same rates");
        var pair = Modes.pair(-0.005, 0.05, false);
        assertFalse(Arrays.equals(Rdr101Spectrum.leading(pair, 100, 12, SEED).history(),
                                  Rdr101Spectrum.leading(pair, 100, 12, SEED + 1).history()), "another seed draws another start");
    }

    // ---------------------------------------------------------------- KitStepper over the production circuit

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

    static KitStepper kitStepper(int steps) {
        var c = kitCircuit();
        for (int s = 0; s < steps; s++) c.step(.1f);
        return new KitStepper(c, Rdr101SpectrumTest::kitCircuit, MEMBER);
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

    @Test
    void kitStepperPerturbsOnlyMZAndSOfBothAreas() {
        var st = kitStepper(300);
        var c = st.circuit();
        int nk = c.stateOffsets()[3] - c.stateOffsets()[2];
        assertEquals(6 * nk, st.size(), "m, z, s of V1 and V2");
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets();
        float[] v1Before = member(c, false), v2Before = member(c, true), otherBefore = otherMember(c);

        double[] v = st.get();
        for (int i = 0; i < v.length; i++) v[i] += 1e-3 * (1 + i % 5); // positive pushes: m and s stay at or above 0
        st.set(v);

        float[] v1 = member(c, false), v2 = member(c, true);
        // V1's v+ and v- (the LGN) are untouched, bit for bit
        for (int i = o1[0]; i < o1[2]; i++) assertEquals(Float.floatToIntBits(v1Before[i]), Float.floatToIntBits(v1[i]), "LGN " + i);
        // m, z, s are what was written, as floats
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < nk; i++) {
                assertEquals((float) v[j * nk + i], v1[o1[2 + j] + i], 0, "V1 var " + j + " cell " + i);
                assertEquals((float) v[(3 + j) * nk + i], v2[o2[j] + i], 0, "V2 var " + j + " cell " + i);
            }
        }
        // the other member of the batch is untouched
        assertArrayEquals(otherBefore, otherMember(c), 0f, "member 0");
        assertTrue(st.lower(nk + 1) < 0 && st.upper(nk + 1) == 1, "z is bounded by -psi and 1");
        assertEquals(0, st.lower(0));
        assertTrue(Double.isInfinite(st.upper(0)) && Double.isInfinite(st.upper(2 * nk)), "m and s have no upper bound");
        assertFalse(Arrays.equals(v1Before, v1) && Arrays.equals(v2Before, v2), "something was written");
    }

    @Test
    void kitStepperRebuildsTheEquilibriaAfterASet() {
        var st = kitStepper(300);
        var c = st.circuit();
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets();
        int nk = o1[3] - o1[2];
        float[] v1Before = member(c, false), v2Before = member(c, true);

        double[] v = st.get();
        for (int i = 0; i < v.length; i++) v[i] += 1e-2 * (1 + i % 5);
        st.set(v);

        // a reference: the same state with the new m, z, s written straight in, then the equilibria solved
        var ref = kitCircuit();
        ref.v1().load(MEMBER, v1Before, 0);
        ref.v2().load(MEMBER, v2Before, 0);
        float[] r1 = ref.v1().state(), r2 = ref.v2().state();
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < nk; i++) {
                r1[(o1[2 + j] + i) * BATCH + MEMBER] = (float) v[j * nk + i];
                r2[(o2[j] + i) * BATCH + MEMBER] = (float) v[(3 + j) * nk + i];
            }
        }
        ref.solve();
        float[] want1 = member(ref, false), want2 = member(ref, true), got1 = member(c, false), got2 = member(c, true);
        int[] eq1 = {o1[5], o1[6], o1[7]}, eq2 = {o2[3], o2[4]}; // x, y, C of V1; x, y of V2
        double moved = 0;
        for (int e = 0; e < eq1.length; e++) {
            for (int i = 0; i < nk; i++) {
                assertEquals(want1[eq1[e] + i], got1[eq1[e] + i], 0, "V1 equilibrium " + e + " cell " + i + " rebuilt");
                moved = Math.max(moved, Math.abs(got1[eq1[e] + i] - v1Before[eq1[e] + i]));
            }
        }
        for (int e = 0; e < eq2.length; e++) {
            for (int i = 0; i < nk; i++) {
                assertEquals(want2[eq2[e] + i], got2[eq2[e] + i], 0, "V2 equilibrium " + e + " cell " + i + " rebuilt");
                moved = Math.max(moved, Math.abs(got2[eq2[e] + i] - v2Before[eq2[e] + i]));
            }
        }
        assertTrue(moved > 1e-6, "the push moved an equilibrium, so the rebuild is not vacuous: " + moved);
    }

    @Test
    void kitStepperCopiesAreIndependentAndFollowTheSameTrajectory() {
        var st = kitStepper(300);
        double[] start = st.get();
        float[] v1 = member(st.circuit(), false), v2 = member(st.circuit(), true);
        var a = st.copy();
        var b = st.copy();
        assertArrayEquals(start, a.get(), 0, "a copy holds the state");
        for (int s = 0; s < 25; s++) a.step(DT);
        for (int s = 0; s < 25; s++) b.step(DT);
        assertArrayEquals(start, st.get(), 0, "stepping copies never touches the original");
        assertArrayEquals(v1, member(st.circuit(), false), 0f);
        assertArrayEquals(v2, member(st.circuit(), true), 0f);
        assertFalse(Arrays.equals(start, a.get()), "the copy moved");
        assertArrayEquals(a.get(), b.get(), 0, "two copies agree bit for bit");
        for (int s = 0; s < 25; s++) st.step(DT);
        assertArrayEquals(a.get(), st.get(), 0, "a copy steps as the original does");
    }

    /**
     * RDR-101 and CLAUDE.md "ODE fidelity": the stepper drives the production circuit, and one Euler step of m, z and s
     * is the printed term-by-term update, evaluated here from the circuit's own reductions: eq 19 (m, additive), eq 20
     * (z, shunting with floor psi) and eq 21 (s, additive), each in both areas, on a perturbed state. Attention is off.
     */
    @Test
    void kitStepperStepIsEquations19To21TermByTerm() {
        var st = kitStepper(300);
        var c = st.circuit();
        int[] o1 = c.stateOffsets(), o2 = c.v2StateOffsets(), s1 = c.scratchOffsets(), s2 = c.v2ScratchOffsets();
        int nk = o1[3] - o1[2];
        double[] v = st.get();
        for (int i = 0; i < v.length; i++) v[i] += 1e-3 * (1 + i % 7);
        st.set(v);
        float dt = .1f;
        double[][] want = new double[2][3 * nk];
        // V1: scratch is [A, B, sum W- m, sum W+ m, sum H F(z), T+ s, T- s]; V2: [sum W- m, sum W+ m, sum H F(z), T+ s, T- s]
        want[0] = predicted(c, c.v1().state(), c.v1().scratch(), o1[2], o1[3], o1[4], o1[5], o1[6], s1[2], s1[4], s1[5], s1[6], nk, dt);
        want[1] = predicted(c, c.v2().state(), c.v2().scratch(), o2[0], o2[1], o2[2], o2[3], o2[4], s2[0], s2[2], s2[3], s2[4], nk, dt);
        st.step(dt);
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

    /** The estimator on the production circuit, small and short: it runs, copies, and stays inside its own rules. */
    @Test
    void leadingRunsOnTheKit() {
        var st = kitStepper(600);
        var e = Rdr101Spectrum.leading(st, 20, 12, SEED);
        System.out.println("kit leading: " + e);
        assertEquals(12, e.history().length);
        for (double t : e.roundT()) assertTrue(t >= DT - 1e-6 && t <= 20 + 1e-6, "round T " + t);
        assertFalse(Double.isNaN(e.reMu()));
        assertNotEquals(0, e.history().length);
    }
}
