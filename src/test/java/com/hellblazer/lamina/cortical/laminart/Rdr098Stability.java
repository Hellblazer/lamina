// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.util.Random;
import java.util.function.Supplier;

/**
 * RDR-098's stability check (Technical Design, "Stability check"). A run stops at the first step whose largest rate is
 * at or below 1e-7, so its end state still drifts. The check makes three continuations from that end state, each with
 * the run's integrator and step (explicit Euler, dt 0.1): C0 unperturbed, and P1 and P2, the end state plus a
 * perturbation of largest entry 1e-6. The drift both share cancels in {@code d(t)}, the largest absolute difference
 * between P and C0 at the same t over the perturbed variables. {@code r(t)} is C0's largest rate.
 *
 * <p>Verdict (see {@link #judge}), in this order. A perturbation with no entry applied (its {@code d(0)} is 0) gives
 * undecided, since no ratio exists. Any NaN gives undecided. Then:
 * <ul>
 *   <li>unstable: d1(T) at least 10 d1(0), or d2(T) at least 10 d2(0), or r(T) above 1e-12 and at least 10 r(0);</li>
 *   <li>stable: d1(T) and d2(T) each at most 0.1 of their start, and r(T) at most r(0);</li>
 *   <li>undecided: neither.</li>
 * </ul>
 * Undecided counts as not met, so the guards can only withhold.
 *
 * <p>The check is written over a {@link Stepper}: a state it can copy, step and perturb. {@link Copy} is the LAMINART
 * copy ({@link LaminartEquations}); {@link Linear} is the small linear system x' = A (x - x*) the tests use. The check
 * never steps or writes the end state it is given; each continuation is a {@link Stepper#copy()}.
 *
 * <p>The perturbation touches only the stepper's perturbable variables: on the copy, m, z and s of V1 and V2, never the
 * LGN arrays, hF, x or y. After writing them the copy rebuilds C, x and y as {@link LaminartEquations#loadState} does.
 * Bounds: an entry that would take a variable below its lower bound, or above its upper bound, is not applied (on the
 * copy: m and s at 0 and below, z outside [-psi, 1]; m and s have no upper bound). When the stepper is mirrored (Figs 4
 * and 5), P1 is row-symmetric, P2 row-antisymmetric, and an entry and its mirror partner are applied or dropped together.
 */
final class Rdr098Stability {

    private Rdr098Stability() {}

    static final long SEED_P1 = 98000, SEED_P2 = 98001;
    /** The largest entry of a perturbation before any entry is dropped. */
    static final double AMPLITUDE = 1e-6;
    static final double GROWTH = 10, DECAY = 0.1, RATE_FLOOR = 1e-12;
    /** Continuation length of the Phase 1 check, in time units; Phase 2 passes 10000. */
    static final double DEFAULT_TIME = 3000;
    /** The run's step (LaminartGateRuns.DT, a float). There is no default dt in {@link #check}: the caller passes one. */
    static final double RUN_DT = LaminartGateRuns.DT;

    /**
     * The dt a saved end state may be continued at: the run's own. A state saved by a run with another dt, or after a
     * stiffness halving (which shortened its step), is not continued at {@link #RUN_DT}; this throws for it. Every path that
     * loads a saved state reads the record's dt and halvings through here and passes the result to {@link #check}. The
     * dt is compared as the float the runs used, since Step 0's records give it to nine digits and RDR-097's in full.
     */
    static double continuationDt(double recordDt, int halvings) {
        if (halvings != 0 || (float) recordDt != LaminartGateRuns.DT) { // a float: Step 0 writes it to nine digits
            throw new IllegalStateException("the record's dt " + recordDt + " with " + halvings + " halvings is not the run's dt " + RUN_DT + " with none");
        }
        return RUN_DT;
    }

    enum Verdict { STABLE, UNSTABLE, UNDECIDED }

    enum Mirror { NONE, SYMMETRIC, ANTISYMMETRIC }

    /** The step function the check runs over. */
    interface Stepper {
        /** The number of perturbable variables. */
        int size();

        /** The perturbable variables, a copy. */
        double[] get();

        /** Overwrites the perturbable variables and rebuilds whatever depends on them. */
        void set(double[] values);

        double lower(int i);

        double upper(int i);

        /** True when the perturbable variables have a mirror pairing (Figs 4 and 5). */
        boolean mirrored();

        /** The mirror partner of variable {@code i}; only when {@link #mirrored()}. Never {@code i}; an involution. */
        int mirror(int i);

        /** One explicit Euler step of {@code dt}; returns the largest |dx/dt| at the state before the step. */
        double step(double dt);

        /** An independent copy of the whole state, so that stepping it never touches this one. */
        Stepper copy();
    }

    /**
     * A drawn perturbation: {@code delta[i]} is the applied entry (0 where dropped or exactly 0), {@code dropped} the
     * number of entries not applied.
     */
    record Perturbation(double[] delta, int dropped) {
        /** The largest absolute applied entry: the check's d(0). */
        double largest() {
            double mx = 0;
            for (double v : delta) mx = Math.max(mx, Math.abs(v));
            return mx;
        }

        double droppedShare() { return delta.length == 0 ? 0 : dropped / (double) delta.length; }
    }

    /**
     * The perturbation of {@code base} drawn from {@code seed}: a uniform draw on [-1, 1] per variable, scaled so its
     * largest entry is {@link #AMPLITUDE}, mirrored per {@code mirror}, then the entries that would cross a bound
     * dropped (a mirror pair together).
     */
    static Perturbation draw(Stepper base, long seed, Mirror mirror) {
        int n = base.size();
        if (mirror != Mirror.NONE && !base.mirrored()) throw new IllegalArgumentException("this stepper has no mirror pairing");
        var rng = new Random(seed);
        double[] raw = new double[n];
        for (int i = 0; i < n; i++) raw[i] = 2 * rng.nextDouble() - 1;
        if (mirror != Mirror.NONE) {
            for (int i = 0; i < n; i++) {
                int j = base.mirror(i);
                if (j < 0 || j >= n || j == i || base.mirror(j) != i) throw new IllegalStateException("variable " + i + " has no mirror partner");
                if (i < j) raw[j] = mirror == Mirror.SYMMETRIC ? raw[i] : -raw[i];
            }
        }
        double mx = 0;
        for (double v : raw) mx = Math.max(mx, Math.abs(v));
        double[] delta = new double[n];
        if (mx > 0) for (int i = 0; i < n; i++) delta[i] = raw[i] / mx * AMPLITUDE; // the largest is exactly AMPLITUDE
        double[] cur = base.get();
        boolean[] keep = new boolean[n];
        for (int i = 0; i < n; i++) {
            keep[i] = fits(base, cur, delta, i) && (mirror == Mirror.NONE || fits(base, cur, delta, base.mirror(i)));
        }
        int dropped = 0;
        for (int i = 0; i < n; i++) {
            if (!keep[i]) {
                delta[i] = 0;
                dropped++;
            }
        }
        return new Perturbation(delta, dropped);
    }

    private static boolean fits(Stepper s, double[] cur, double[] delta, int i) {
        if (delta[i] == 0) return true;
        double v = cur[i] + delta[i];
        return v >= s.lower(i) && v <= s.upper(i);
    }

    /** What the check measured and decided. {@code time} is the continuation length, {@code reason} says why. */
    record Result(Verdict verdict, String reason, double d1Start, double d1End, double d2Start, double d2End,
                  double rStart, double rEnd, double time, double dt, double dropped1, double dropped2) {}

    /** The check over {@code time} units at {@code dt}, both given: the run's dt is {@link #RUN_DT} ({@link #continuationDt} for a loaded state). */
    static Result check(Stepper end, double time, double dt) {
        if (!(dt > 0) || !(time > 0)) throw new IllegalArgumentException("time and dt must be positive: " + time + ", " + dt);
        long steps = Math.round(time / dt);
        if (steps < 1) throw new IllegalArgumentException("fewer than one step: " + time + " / " + dt);
        boolean mir = end.mirrored();
        var p1 = draw(end, SEED_P1, mir ? Mirror.SYMMETRIC : Mirror.NONE);
        var p2 = draw(end, SEED_P2, mir ? Mirror.ANTISYMMETRIC : Mirror.NONE);
        double r0 = end.copy().step(dt);
        var c0 = end.copy();
        advance(c0, steps, dt);
        double rT = c0.copy().step(dt);
        double[] c0End = c0.get();
        double d1T = continuation(end, p1, steps, dt, c0End);
        double d2T = continuation(end, p2, steps, dt, c0End);
        double d10 = p1.largest(), d20 = p2.largest();
        var j = judge(d10, d1T, d20, d2T, r0, rT);
        return new Result(j.verdict(), j.reason(), d10, d1T, d20, d2T, r0, rT, time, dt, p1.droppedShare(), p2.droppedShare());
    }

    private static void advance(Stepper s, long steps, double dt) {
        for (long i = 0; i < steps; i++) s.step(dt);
    }

    /** Continues the end state plus {@code p}; returns the largest difference from C0's state at the same t. */
    private static double continuation(Stepper end, Perturbation p, long steps, double dt, double[] c0End) {
        var s = end.copy();
        double[] v = s.get();
        for (int i = 0; i < v.length; i++) v[i] += p.delta()[i];
        s.set(v);
        advance(s, steps, dt);
        double[] v1 = s.get();
        double mx = 0;
        for (int i = 0; i < v1.length; i++) mx = Math.max(mx, Math.abs(v1[i] - c0End[i])); // NaN propagates
        return mx;
    }

    record Judgement(Verdict verdict, String reason) {}

    /** The RDR's verdict rule over the measured values, with the d(0) = 0 and NaN guards first. */
    static Judgement judge(double d10, double d1T, double d20, double d2T, double r0, double rT) {
        if (d10 == 0 || d20 == 0) return new Judgement(Verdict.UNDECIDED, "no perturbation applied");
        if (Double.isNaN(d1T) || Double.isNaN(d2T) || Double.isNaN(r0) || Double.isNaN(rT)) {
            return new Judgement(Verdict.UNDECIDED, "not a number in a continuation");
        }
        if (d1T >= GROWTH * d10) return new Judgement(Verdict.UNSTABLE, "d1 grew 10 times");
        if (d2T >= GROWTH * d20) return new Judgement(Verdict.UNSTABLE, "d2 grew 10 times");
        if (rT > RATE_FLOOR && rT >= GROWTH * r0) return new Judgement(Verdict.UNSTABLE, "C0 rate grew 10 times");
        if (d1T <= DECAY * d10 && d2T <= DECAY * d20 && rT <= r0) return new Judgement(Verdict.STABLE, "");
        return new Judgement(Verdict.UNDECIDED, "neither");
    }

    // ---------------------------------------------------------------- the LAMINART copy

    /**
     * Whether a stimulus is mirrored, by its name: true for the stimuli whose 12-row grids are row-symmetric about row 5.5
     * and that the RDR names, Figs 4 and 5 with attention on or off ({@code FIG4}, {@code FIG5}, {@code FIG4_ATT_OFF},
     * {@code FIG5_ATT_OFF}); false for every other, the blank stimulus ({@code BLANK}) included. The blank stimulus is
     * built on Fig 4's {@link LaminartStimuli} and so takes that stimulus's grid, which is why the check is keyed on the
     * name and not on the {@link LaminartStimuli} a stimulus is built from.
     */
    static boolean mirrored(String stimulus) {
        return switch (stimulus) {
            case "FIG4", "FIG5", "FIG4_ATT_OFF", "FIG5_ATT_OFF" -> true;
            default -> false;
        };
    }

    /**
     * The copy as a {@link Stepper}. The perturbable variables are m, z and s of V1, then of V2 (when it is stepped), each
     * of length n K, in the copy's own index (plane k, row, column). {@code blank} builds a fresh copy of the same
     * stimulus, parameters and options; a {@link #copy()} is {@code blank} with the state loaded.
     */
    static final class Copy implements Stepper {
        private final LaminartEquations eq;
        private final Supplier<LaminartEquations> blank;
        private final boolean mirrored;

        /** @param loaded the copy holding the end state; it is never stepped or written by the check */
        Copy(LaminartEquations loaded, Supplier<LaminartEquations> blank, boolean mirrored) {
            if (loaded.fp32) throw new IllegalArgumentException("the check runs on the fp64 copy");
            if (mirrored && loaded.rows % 2 != 0) throw new IllegalArgumentException("mirror pairing needs an even number of rows: " + loaded.rows);
            this.eq = loaded;
            this.blank = blank;
            this.mirrored = mirrored;
        }

        /** The copy this stepper holds; a test reads the arrays the perturbation must not touch. */
        LaminartEquations equations() { return eq; }

        private int nk() { return eq.n * LaminartEquations.K; }

        private double[][] arrays() {
            return eq.withV2 ? new double[][] {eq.v1.m, eq.v1.z, eq.v1.s, eq.v2.m, eq.v2.z, eq.v2.s}
                             : new double[][] {eq.v1.m, eq.v1.z, eq.v1.s};
        }

        @Override public int size() { return arrays().length * nk(); }

        @Override public double[] get() {
            int nk = nk();
            var out = new double[size()];
            int o = 0;
            for (double[] a : arrays()) {
                System.arraycopy(a, 0, out, o, nk);
                o += nk;
            }
            return out;
        }

        @Override public void set(double[] values) {
            if (values.length != size()) throw new IllegalArgumentException("expected " + size() + " values, got " + values.length);
            int nk = nk(), o = 0;
            for (double[] a : arrays()) {
                System.arraycopy(values, o, a, 0, nk);
                o += nk;
            }
            eq.loadState(eq); // C, x and y from the new m and z, as loadState does
        }

        @Override public double lower(int i) { return i / nk() % 3 == 1 ? -LaminartEquations.PSI : 0; }

        @Override public double upper(int i) { return i / nk() % 3 == 1 ? 1 : Double.POSITIVE_INFINITY; }

        @Override public boolean mirrored() { return mirrored; }

        @Override public int mirror(int i) {
            int nk = nk(), n = eq.n;
            int a = i / nk, off = i % nk;
            int plane = off / n, cell = off % n;
            int row = cell / eq.cols, col = cell % eq.cols;
            return a * nk + plane * n + (eq.rows - 1 - row) * eq.cols + col;
        }

        @Override public double step(double dt) {
            eq.step(dt);
            return eq.maxDxDt;
        }

        @Override public Stepper copy() {
            var e = blank.get();
            e.loadState(eq);
            return new Copy(e, blank, mirrored);
        }
    }

    // ---------------------------------------------------------------- a small linear system

    /**
     * x' = A (x - xStar), integrated by explicit Euler. The first {@code perturbable} variables are the check's; the rest
     * (like the copy's LGN arrays) are never perturbed. The rate is the largest |A (x - xStar)| before the step.
     * Bounds default to none; {@code mirror}, when given, pairs the perturbable variables.
     */
    static final class Linear implements Stepper {
        private final double[][] a;
        private final double[] xStar, x;
        private final int perturbable;
        private final double[] lower, upper;
        private final int[] mirror;

        Linear(double[][] a, double[] xStar, double[] x0, int perturbable, double[] lower, double[] upper, int[] mirror) {
            int n = a.length;
            if (xStar.length != n || x0.length != n || perturbable < 0 || perturbable > n) throw new IllegalArgumentException("sizes");
            for (double[] row : a) if (row.length != n) throw new IllegalArgumentException("A is not square");
            this.a = a;
            this.xStar = xStar;
            this.x = x0.clone();
            this.perturbable = perturbable;
            this.lower = lower;
            this.upper = upper;
            this.mirror = mirror;
        }

        /** Every variable perturbable, no bounds, no mirror pairing. */
        static Linear of(double[][] a, double[] xStar, double[] x0) {
            return new Linear(a, xStar, x0, a.length, null, null, null);
        }

        Linear withBounds(double[] lo, double[] hi) { return new Linear(a, xStar, x, perturbable, lo, hi, mirror); }

        Linear withMirror(int[] pairs) { return new Linear(a, xStar, x, perturbable, lower, upper, pairs); }

        Linear withPerturbable(int p) { return new Linear(a, xStar, x, p, lower, upper, mirror); }

        double[] state() { return x.clone(); }

        @Override public int size() { return perturbable; }

        @Override public double[] get() { return java.util.Arrays.copyOf(x, perturbable); }

        @Override public void set(double[] values) { System.arraycopy(values, 0, x, 0, perturbable); }

        @Override public double lower(int i) { return lower == null ? Double.NEGATIVE_INFINITY : lower[i]; }

        @Override public double upper(int i) { return upper == null ? Double.POSITIVE_INFINITY : upper[i]; }

        @Override public boolean mirrored() { return mirror != null; }

        @Override public int mirror(int i) { return mirror[i]; }

        @Override public double step(double dt) {
            int n = x.length;
            double[] f = new double[n];
            double rate = 0;
            for (int i = 0; i < n; i++) {
                double s = 0;
                for (int j = 0; j < n; j++) s += a[i][j] * (x[j] - xStar[j]);
                f[i] = s;
                rate = Math.max(rate, Math.abs(s));
            }
            for (int i = 0; i < n; i++) x[i] += dt * f[i];
            return rate;
        }

        @Override public Stepper copy() { return new Linear(a, xStar, x, perturbable, lower, upper, mirror); }
    }
}
