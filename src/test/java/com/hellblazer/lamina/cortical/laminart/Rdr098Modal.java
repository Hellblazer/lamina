// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Stepper;
import java.util.Arrays;
import java.util.Random;

/**
 * The synthetic linear systems of RDR-098's stability controls (Phase 0 step 1), stepped in modal coordinates.
 *
 * <p>The system is x' = A (x - x*) with A = Q diag(lambda) Q^T, Q a seeded random orthonormal matrix, and x* = 0. One
 * explicit Euler step maps (x - x*) to (I + dt A)(x - x*) = Q (I + dt diag(lambda)) Q^T (x - x*), so in the coordinates
 * c = Q^T (x - x*) a step is {@code c[k] *= 1 + dt * lambda[k]}: the same Euler step as {@link Rdr098Stability.Linear}'s,
 * to rounding, at O(n) a step instead of O(n^2). {@link #get()}, {@link #set} and an exact rate each cost O(n^2); the
 * check calls them a handful of times, not once per step.
 *
 * <p>Rate. {@link #step} returns the largest |A (x - x*)| of the state before the step, exact, but only for the first step
 * after the stepper is built, copied or written ({@code exactEveryStep} false): the check reads the rate only there
 * ({@code end.copy().step(dt)} for r(0), {@code c0.copy().step(dt)} for r(T)). A later step returns NaN, which the
 * check's verdict reads as undecided, so a rate nobody computed can never decide a verdict. With {@code exactEveryStep}
 * true (small systems, the fast tests) every step returns the exact rate, as {@link Rdr098Stability.Linear} does.
 */
final class Rdr098Modal {

    private Rdr098Modal() {}

    /** Slowest stable time constant of the controls' systems. */
    static final double SLOWEST_TAU = 400;
    /** The other stable modes' time constants are spread geometrically from {@link #FAST_TAU_HIGH} down to {@link #FAST_TAU_LOW}. */
    static final double FAST_TAU_HIGH = 300, FAST_TAU_LOW = 2;
    /** The drift case's amplitude: the largest rate of the starting state; and the unstable mode's largest entry. */
    static final double DRIFT_RATE = 1e-7, UNSTABLE_ENTRY = 1e-12;

    /** Columns orthonormal, {@code q[i][k]} the i-th entry of direction k: Gram-Schmidt, twice, on seeded Gaussians. */
    static double[][] orthonormal(int n, long seed) {
        var rng = new Random(seed);
        double[][] cols = new double[n][];
        for (int c = 0; c < n; c++) {
            double[] v = new double[n];
            for (int i = 0; i < n; i++) v[i] = rng.nextGaussian();
            for (int pass = 0; pass < 2; pass++) {
                for (int p = 0; p < c; p++) {
                    double[] u = cols[p];
                    double dot = 0;
                    for (int i = 0; i < n; i++) dot += v[i] * u[i];
                    for (int i = 0; i < n; i++) v[i] -= dot * u[i];
                }
            }
            double norm = 0;
            for (double x : v) norm += x * x;
            norm = Math.sqrt(norm);
            for (int i = 0; i < n; i++) v[i] /= norm;
            cols[c] = v;
        }
        double[][] q = new double[n][n];
        for (int c = 0; c < n; c++) for (int i = 0; i < n; i++) q[i][c] = cols[c][i];
        return q;
    }

    /** The largest |(Q^T Q - I)[i][j]|: 0 for an orthonormal Q. */
    static double orthonormalityError(double[][] q) {
        int n = q.length;
        double err = 0;
        for (int a = 0; a < n; a++) {
            for (int b = a; b < n; b++) {
                double dot = 0;
                for (int i = 0; i < n; i++) dot += q[i][a] * q[i][b];
                err = Math.max(err, Math.abs(dot - (a == b ? 1 : 0)));
            }
        }
        return err;
    }

    /**
     * The rates of a system of {@code n} modes. Mode 0 is the slowest stable mode ({@code -1 / SLOWEST_TAU}). With
     * {@code unstableEFold} above 0, mode 1 is the unstable mode ({@code +1 / unstableEFold}); with 0 every mode is
     * stable. The rest are stable with time constants spread geometrically from {@link #FAST_TAU_HIGH} to
     * {@link #FAST_TAU_LOW}, in that order, so all are faster than the slowest.
     */
    static double[] rates(int n, double unstableEFold) {
        if (n < 3) throw new IllegalArgumentException("need at least 3 modes: " + n);
        double[] lambda = new double[n];
        lambda[0] = -1 / SLOWEST_TAU;
        int first = 1;
        if (unstableEFold > 0) {
            lambda[1] = 1 / unstableEFold;
            first = 2;
        }
        int m = n - first;
        for (int j = 0; j < m; j++) {
            double tau = FAST_TAU_HIGH * Math.pow(FAST_TAU_LOW / FAST_TAU_HIGH, m == 1 ? 0 : j / (double) (m - 1));
            lambda[first + j] = -1 / tau;
        }
        return lambda;
    }

    /**
     * The starting coefficients: the slowest stable mode (mode 0) at the amplitude that makes the state's largest rate
     * {@link #DRIFT_RATE} (the drift case), and, when {@code saddle}, the unstable mode (mode 1) at the amplitude that
     * makes the largest entry of its displacement {@link #UNSTABLE_ENTRY}.
     */
    static double[] start(double[][] q, double[] lambda, boolean saddle) {
        int n = q.length;
        double[] c = new double[n];
        c[0] = DRIFT_RATE / (Math.abs(lambda[0]) * largestEntry(q, 0));
        if (saddle) c[1] = UNSTABLE_ENTRY / largestEntry(q, 1);
        return c;
    }

    private static double largestEntry(double[][] q, int k) {
        double mx = 0;
        for (double[] row : q) mx = Math.max(mx, Math.abs(row[k]));
        return mx;
    }

    /** The control's system: modes {@link #rates}, state {@link #start}. */
    static Modal system(double[][] q, double unstableEFold, boolean exactEveryStep) {
        double[] lambda = rates(q.length, unstableEFold);
        return new Modal(q, lambda, start(q, lambda, unstableEFold > 0), exactEveryStep, true);
    }

    /** A dense A = Q diag(lambda) Q^T, for {@link Rdr098Stability.Linear} on small systems. */
    static double[][] dense(double[][] q, double[] lambda) {
        int n = q.length;
        double[][] a = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double s = 0;
                for (int k = 0; k < n; k++) s += q[i][k] * lambda[k] * q[j][k];
                a[i][j] = s;
            }
        }
        return a;
    }

    /** The system in modal coordinates; a {@link Stepper} with every variable perturbable, no bounds, no mirror pairing. */
    static final class Modal implements Stepper {
        private final double[][] q;
        private final double[] lambda;
        private final double[] c;
        private final boolean exactEveryStep;
        private boolean fresh;

        Modal(double[][] q, double[] lambda, double[] c, boolean exactEveryStep, boolean fresh) {
            if (lambda.length != q.length || c.length != q.length) throw new IllegalArgumentException("sizes");
            this.q = q;
            this.lambda = lambda;
            this.c = c.clone();
            this.exactEveryStep = exactEveryStep;
            this.fresh = fresh;
        }

        /** The modal coordinates, a copy. */
        double[] coefficients() { return c.clone(); }

        /** The largest |A (x - x*)|: O(n^2). */
        double exactRate() {
            int n = c.length;
            double[] g = new double[n];
            for (int k = 0; k < n; k++) g[k] = lambda[k] * c[k];
            double rate = 0;
            for (int i = 0; i < n; i++) {
                double s = 0;
                double[] row = q[i];
                for (int k = 0; k < n; k++) s += row[k] * g[k];
                rate = Math.max(rate, Math.abs(s));
            }
            return rate;
        }

        @Override public int size() { return c.length; }

        @Override public double[] get() {
            int n = c.length;
            double[] x = new double[n];
            for (int i = 0; i < n; i++) {
                double s = 0;
                double[] row = q[i];
                for (int k = 0; k < n; k++) s += row[k] * c[k];
                x[i] = s;
            }
            return x;
        }

        @Override public void set(double[] values) {
            int n = c.length;
            if (values.length != n) throw new IllegalArgumentException("expected " + n + " values, got " + values.length);
            Arrays.fill(c, 0);
            for (int i = 0; i < n; i++) {
                double v = values[i];
                double[] row = q[i];
                for (int k = 0; k < n; k++) c[k] += row[k] * v;
            }
            fresh = true;
        }

        @Override public double lower(int i) { return Double.NEGATIVE_INFINITY; }

        @Override public double upper(int i) { return Double.POSITIVE_INFINITY; }

        @Override public boolean mirrored() { return false; }

        @Override public int mirror(int i) { throw new UnsupportedOperationException("no mirror pairing"); }

        @Override public double step(double dt) {
            double rate = fresh || exactEveryStep ? exactRate() : Double.NaN;
            for (int k = 0; k < c.length; k++) c[k] *= 1 + dt * lambda[k];
            fresh = false;
            return rate;
        }

        @Override public Stepper copy() { return new Modal(q, lambda, c, exactEveryStep, true); }
    }
}
