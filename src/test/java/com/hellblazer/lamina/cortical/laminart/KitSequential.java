// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.P_LOWER;
import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.cpLower;

import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * RDR-101 Step 9 (lamina-82r.14): the sequential stopping rule of Phase 3, as pure functions with no circuit. The kit's 12-then-12 rule
 * stays the default; {@link KitSequentialRun} drives these decisions against the capability measures with a per-look append.
 *
 * <p>Looks are at n = 8, 16, 24 and 36 stimuli (information fractions 8/36 to 1), drawn by index from the same seeds.
 * <ul>
 *   <li>Pass-proportion bars (C1 by family, C2a): curtailment. The verdict at n = 36 is met when the exact lower bound is at least
 *       0.70 (31 passes); a look decides as soon as the remaining stimuli cannot change that ({@link #proportion}).</li>
 *   <li>C2b's three paired contrasts: each is its own group-sequential test on the paired t statistic of its per-stimulus
 *       differences, met at the first look where t reaches the boundary, reversed where t reaches its negative
 *       ({@link #T_BOUND}). The boundaries are the Lan-DeMets O'Brien-Fleming-type z values for the spending function
 *       alpha(t) = 2 - 2 Phi(1.95996 / sqrt(t)) ({@link #zBoundaries}) as t quantiles of the same nominal p at each look's df
 *       ({@link #tMultiplier}), the last raised to 2.107 so the two-sided type I error is at most 0.05 (a stored fixture, RDR R12).</li>
 *   <li>Futility, C2b only, at looks 1 to 3, for contrasts still undecided: conditional power under the design alternative
 *       ({@link #conditionalPower}); C2b stops not met when any undecided contrast's is below 0.10.</li>
 *   <li>C2b's look 1 (Step 10, lamina-82r.15, {@link #lookOne}): gain(0) from the 0-degree arms first, then the 30- and 60-degree
 *       arms, the reversal check, and the go/no-go on E = r g0 against MDE_1 = 0.488 s_hat.</li>
 * </ul>
 */
public final class KitSequential {

    private KitSequential() {}

    static final int[] LOOKS = {8, 16, 24, 36};
    static final int FINAL_N = 36;

    /** The t multipliers of C2b at each look (R12); the first three are 9.3989, 3.4931, 2.6246 to 1e-3, the last is the grid-recursion fixture. */
    static final double[] T_BOUND = {9.399, 3.493, 2.625, 2.107};

    /** The z boundary at the last look (R12), used by the conditional power. */
    static final double Z_FINAL = 2.017;

    /** The design alternative in units of the contrast's own SD: 6 x 0.488 (0.488 SD is the effect at 80% power, R12). */
    static final double THETA = 2.928;

    static final double CP_FLOOR = 0.10;

    /** The minimum detectable effect in units of the contrast's SD at 80% power (R12): 0.488. */
    static final double MDE_FACTOR = 0.488;

    /** The K = 2 gain(0) (R1) and the SD of K = 2's per-stimulus 30-60 differences (R1), for the pre-check. */
    static final double K2_GAIN0 = 0.0183;
    static final double K2_SD_30_60 = 0.0105;

    /** The pre-check's 30-60 minimum detectable effect at the K = 2 spread, 0.488 x 0.0105 = 0.005124, unrounded. */
    static final double PRECHECK_MDE = MDE_FACTOR * K2_SD_30_60;

    /** The reading of a gain(0) whose look-1 mean is at or below zero with no lower crossing (not a reversal). */
    static final String GAIN0_NOT_ABOVE_ZERO = "gain(0) not above zero at look 1 (n = 8)";

    /** The spending function's constant (RDR, Step 9: 1.95996). */
    static final double SPEND_Z = 1.95996;

    /** The ANCOVA diagnostic's population means: stimulus strength U[0.10, 0.30]; the distractor count near the path from 10^5 draws of the c2b3 recipe generator (seed 101001). */
    static final double STRENGTH_MEAN = 0.20;
    static final double DISTRACTOR_COUNT_MEAN_ORIGINAL = 14.82478;

    static final String[] CONTRASTS = {"gain0", "gain0-30", "gain30-60"};

    // ------------------------------------------------------------------ pass proportions

    enum Decision { MET, NOT_MET, CONTINUE }

    /** The fewest passes of {@link #FINAL_N} whose exact two-sided 95% lower bound reaches the bar: 31. */
    static final int MIN_PASS;

    static {
        int k = 0;
        while (k <= FINAL_N && cpLower(k, FINAL_N) < P_LOWER) k++;
        MIN_PASS = k;
    }

    /** Curtailment: met once the passes so far reach {@link #MIN_PASS}; not met once even all the remaining stimuli passing falls short. */
    static Decision proportion(int pass, int n) {
        if (pass >= MIN_PASS) return Decision.MET;
        if (pass + (FINAL_N - n) < MIN_PASS) return Decision.NOT_MET;
        return Decision.CONTINUE;
    }

    // ------------------------------------------------------------------ C2b contrasts

    /**
     * UND: undecided; MET: crossed the upper boundary; REV: crossed the lower one; FUT: futility; NOT_MET: reached n = 36 between the boundaries;
     * NOT_ABOVE_ZERO: gain(0)'s look-1 mean at or below zero with no lower crossing (not met, and not a reversal); NOT_RUN: the contrast's arms never
     * ran because C2b stopped at gain(0), which is not a verdict on the contrast.
     */
    enum State {
        UND, MET, REV, FUT, NOT_MET, NOT_ABOVE_ZERO, NOT_RUN;

        boolean decided() { return this != UND; }
    }

    /** The result of one look: new states, the conditional power of each contrast evaluated for futility (NaN where none was), and whether C2b stops. */
    record Look(State[] states, double[] cp, boolean stop, boolean met) {}

    /**
     * Applies look {@code look} (0 to 3) to the contrasts' t statistics. Only contrasts undecided before the look are evaluated: first
     * the boundaries, then, at looks 0 to 2, futility. A contrast already decided is held as it was. C2b stops when any contrast is
     * reversed, futile or not met, or when all are met; at the last look every contrast is decided.
     */
    static Look look(State[] before, double[] t, int look) {
        int m = before.length;
        State[] after = before.clone();
        double[] cp = new double[m];
        java.util.Arrays.fill(cp, Double.NaN);
        boolean last = look == LOOKS.length - 1;
        for (int j = 0; j < m; j++) {
            if (before[j].decided()) continue;
            if (Double.isNaN(t[j])) throw new IllegalArgumentException("contrast " + CONTRASTS[j] + " has no t statistic at look " + (look + 1) + " (NaN data)");
            if (t[j] >= T_BOUND[look]) after[j] = State.MET;
            else if (t[j] <= -T_BOUND[look]) after[j] = State.REV;
            else if (last) after[j] = State.NOT_MET;
            else {
                cp[j] = conditionalPower(t[j], LOOKS[look]);
                if (cp[j] < CP_FLOOR) after[j] = State.FUT;
            }
        }
        boolean allMet = true, anyBad = false;
        for (State s : after) {
            allMet &= s == State.MET;
            anyBad |= s == State.REV || s == State.FUT || s == State.NOT_MET || s == State.NOT_ABOVE_ZERO;
        }
        return new Look(after, cp, allMet || anyBad, allMet);
    }

    /** The single contrast's state at one look, for the 0-degree arms' partial look (no other contrast involved). */
    static State single(double t, int look) {
        return look(new State[] {State.UND}, new double[] {t}, look).states()[0];
    }

    /**
     * Which beta arms (0, 30, 60 degrees) the next stimuli still need: arm 0 serves contrasts gain(0) and gain(0)-gain(30), arm 30 serves
     * gain(0)-gain(30) and gain(30)-gain(60), arm 60 serves gain(30)-gain(60); an arm is needed while any contrast it serves is undecided.
     */
    static boolean[] armsNeeded(State[] s) {
        return new boolean[] {!s[0].decided() || !s[1].decided(), !s[1].decided() || !s[2].decided(), !s[2].decided()};
    }

    // ------------------------------------------------------------------ look 1 and the go/no-go (Step 10)

    /** The pre-check before Phase 2: E0 = r x 0.0183 against the K = 2 30-60 minimum detectable effect. {@code passes}: E0 reaches it. */
    record Precheck(double e0, double mde, boolean passes) {}

    static Precheck precheck(double r) {
        double e0 = r * K2_GAIN0;
        return new Precheck(e0, PRECHECK_MDE, e0 >= PRECHECK_MDE);
    }

    /** What look 1 ended as. */
    enum Outcome {
        /** gain(0) from the 0-degree arms stopped C2b (not above zero, a lower crossing, or futility); the 30- and 60-degree arms were not run. */
        GAIN0_NOT_MET,
        /** A 0-30 or 30-60 lower crossing, recorded ahead of the go/no-go. */
        REVERSAL,
        /** E = r g0 below MDE_1 = 0.488 s_hat: no verdict on C2b. */
        NOT_RUN_AT_ADEQUATE_POWER,
        /** The go/no-go passed; {@code stop} and {@code met} are the look-1 boundary and futility decisions. */
        CONTINUE
    }

    /** Look 1's first stage: gain(0) from the eight 0-degree gains. */
    record First(double g0, double t0, double cp0, State state) {
        /** gain(0) is decided not met here, so the 30- and 60-degree arms are not run. */
        boolean stops() { return state.decided() && state != State.MET; }
    }

    /**
     * The result of look 1. {@code states}, {@code t} and {@code cp} are in the order of {@link #CONTRASTS} (t NaN where the contrast's arms did
     * not run; cp NaN where futility was not evaluated); {@code e}, {@code sHat} and {@code mde1} are NaN where the go/no-go was not evaluated.
     */
    record LookOne(First first, State[] states, double[] t, double[] cp, double e, double sHat, double mde1, Outcome outcome, boolean stop, boolean met,
                   String reading) {}

    /**
     * Stage one: gain(0). A lower crossing (t0 at or below -9.399) is a reversal; otherwise a mean at or below zero is "not above zero", whatever
     * its t; otherwise futility (CP0 below 0.10), which cannot occur for a positive mean at n = 8 (CP0 exceeds 0.5 for every t0 above zero, f = 8/36)
     * and stays as the rule; otherwise met at t0 at or above 9.399; otherwise undecided.
     */
    static First lookOneFirst(double[] gain0) {
        if (gain0.length != LOOKS[0]) throw new IllegalArgumentException("look 1 takes " + LOOKS[0] + " stimuli, not " + gain0.length);
        requireFinite(gain0, "gain(0)");
        double g0 = Arrays.stream(gain0).average().orElse(Double.NaN);
        double t0 = pairedT(gain0, LOOKS[0]);
        State s = g0 <= 0 && t0 > -T_BOUND[0] ? State.NOT_ABOVE_ZERO : single(t0, 0);
        return new First(g0, t0, conditionalPower(t0, LOOKS[0]), s);
    }

    /** A NaN or infinite sample would end the go/no-go as a pass or a not-met by comparison accident: refuse it instead. */
    private static void requireFinite(double[] x, String what) {
        for (int i = 0; i < x.length; i++) {
            if (!Double.isFinite(x[i])) throw new IllegalArgumentException(what + " of stimulus " + i + " is " + x[i] + ": look 1 refuses non-finite gains");
        }
    }

    /** The sample SD of the first {@code n} values, divisor n - 1. */
    static double sd(double[] x, int n) {
        double sum = 0;
        for (int i = 0; i < n; i++) sum += x[i];
        double mean = sum / n, ss = 0;
        for (int i = 0; i < n; i++) ss += (x[i] - mean) * (x[i] - mean);
        return Math.sqrt(ss / (n - 1));
    }

    /**
     * C2b's look 1, separate from the boundary logic and with no circuit: {@code arm0} returns the eight stimuli's gain(0), {@code afterFirst}
     * is told gain(0)'s first stage (the run writes its PARTIAL line there, stop or not), and {@code rest} (called only when gain(0) is not
     * decided not met) returns the 30- and 60-degree gains of the same stimuli as {@code {gain30, gain60}}. {@code r} is the V2 ratio of Step 4.
     *
     * <p>Order: gain(0) first (its 0-degree arms alone); a stop there leaves the other two contrasts {@link State#NOT_RUN}. Otherwise the three
     * contrasts' t statistics, the boundaries, and a lower crossing of 0-30 or 30-60 is a reversal, ahead of the go/no-go. Then the go/no-go: E = r g0
     * against MDE_1 = 0.488 s_hat, s_hat the SD of the eight 30-60 differences (divisor 7). Below it C2b stops as not run at adequate power;
     * at or above it the look-1 boundary and futility decisions of {@link #look} apply.
     */
    static LookOne lookOne(Supplier<double[]> arm0, Consumer<First> afterFirst, Supplier<double[][]> rest, double r) {
        if (Double.isNaN(r)) throw new IllegalArgumentException("the go/no-go needs r");
        double[] g0 = arm0.get();
        First f = lookOneFirst(g0);
        afterFirst.accept(f);
        int n = LOOKS[0];
        if (f.stops()) {
            String reading = f.state() == State.NOT_ABOVE_ZERO ? GAIN0_NOT_ABOVE_ZERO
                    : f.state() == State.REV ? String.format(java.util.Locale.ROOT, "reversal: gain(0) at look 1 (n = 8), t = %.4f at or below -%s", f.t0(), T_BOUND[0])
                    : String.format(java.util.Locale.ROOT, "gain(0) futile at look 1 (n = 8), conditional power %.4f below %s", f.cp0(), CP_FLOOR);
            return new LookOne(f, new State[] {f.state(), State.NOT_RUN, State.NOT_RUN}, new double[] {f.t0(), Double.NaN, Double.NaN},
                               new double[] {f.cp0(), Double.NaN, Double.NaN}, Double.NaN, Double.NaN, Double.NaN, Outcome.GAIN0_NOT_MET, true, false, reading);
        }
        double[][] gr = rest.get();
        double[] g30 = gr[0], g60 = gr[1];
        if (g30.length != n || g60.length != n) throw new IllegalArgumentException("look 1 takes " + n + " stimuli at each of the 30- and 60-degree arms");
        requireFinite(g30, "gain(30)");
        requireFinite(g60, "gain(60)");
        double[] d01 = new double[n], d12 = new double[n];
        for (int i = 0; i < n; i++) {
            d01[i] = g0[i] - g30[i];
            d12[i] = g30[i] - g60[i];
        }
        double[] t = {f.t0(), pairedT(d01, n), pairedT(d12, n)};
        State[] before = {f.state(), State.UND, State.UND};
        Look l = look(before, t, 0);
        if (l.states()[1] == State.REV || l.states()[2] == State.REV) {
            String which = l.states()[1] == State.REV && l.states()[2] == State.REV ? "gain(0) - gain(30) and gain(30) - gain(60)"
                    : l.states()[1] == State.REV ? "gain(0) - gain(30)" : "gain(30) - gain(60)";
            return new LookOne(f, l.states(), t, l.cp(), Double.NaN, Double.NaN, Double.NaN, Outcome.REVERSAL, true, false, "reversal at look 1 (n = 8): " + which);
        }
        double e = r * f.g0(), sHat = sd(d12, n), mde1 = MDE_FACTOR * sHat;
        if (e < mde1) {
            return new LookOne(f, before, t, nanCp(), e, sHat, mde1, Outcome.NOT_RUN_AT_ADEQUATE_POWER, true, false, "not run at adequate power");
        }
        return new LookOne(f, l.states(), t, l.cp(), e, sHat, mde1, Outcome.CONTINUE, l.stop(), l.met(), l.stop() ? (l.met() ? "met at look 1" : "not met at look 1") : "continue to look 2");
    }

    private static double[] nanCp() {
        double[] cp = new double[CONTRASTS.length];
        Arrays.fill(cp, Double.NaN);
        return cp;
    }

    /** CP_j = 1 - Phi((2.017 - t sqrt(f) - theta (1 - f)) / sqrt(1 - f)), f = n / 36: the chance of ending above the last boundary under the design alternative. */
    static double conditionalPower(double t, int n) {
        double f = (double) n / FINAL_N;
        return normalSf((Z_FINAL - t * Math.sqrt(f) - THETA * (1 - f)) / Math.sqrt(1 - f));
    }

    /** The paired t statistic of the first {@code n} values (divisor n - 1); 0 for a constant zero series, infinite for another constant. */
    static double pairedT(double[] x, int n) {
        double sum = 0;
        for (int i = 0; i < n; i++) sum += x[i];
        double mean = sum / n, ss = 0;
        for (int i = 0; i < n; i++) ss += (x[i] - mean) * (x[i] - mean);
        double se = Math.sqrt(ss / (n - 1) / n);
        if (se == 0) return mean == 0 ? 0 : Math.copySign(Double.POSITIVE_INFINITY, mean);
        return mean / se;
    }

    /** The look (1 to 4) at which {@code x} (at least 36 paired differences) first reaches a boundary in either direction, 0 if none does. */
    static int firstCrossing(double[] x) {
        for (int k = 0; k < LOOKS.length; k++) {
            if (Math.abs(pairedT(x, LOOKS[k])) >= T_BOUND[k]) return k + 1;
        }
        return 0;
    }

    // ------------------------------------------------------------------ covariate adjustment (a diagnostic, no role in any decision)

    /** The adjusted mean (the fit at the covariates' population means) and its t interval on n - 3 df. */
    record Ancova(double adjusted, double lo, double hi, int df, double[] coefficients) {}

    /**
     * Least squares of {@code y} on an intercept and the two covariates centred at their population means {@code muS}, {@code muC}.
     * The intercept is the adjusted mean; its standard error is sqrt(s^2 (X'X)^-1_00) with s^2 = RSS / (n - 3).
     */
    static Ancova ancova(double[] y, double[] s, double[] c, double muS, double muC) {
        int n = y.length;
        double[][] a = new double[3][3];
        double[] b = new double[3];
        for (int i = 0; i < n; i++) {
            double[] x = {1, s[i] - muS, c[i] - muC};
            for (int p = 0; p < 3; p++) {
                b[p] += x[p] * y[i];
                for (int q = 0; q < 3; q++) a[p][q] += x[p] * x[q];
            }
        }
        double[] beta = solve(a, b);
        double[] e0 = solve(a, new double[] {1, 0, 0});
        double rss = 0;
        for (int i = 0; i < n; i++) {
            double r = y[i] - beta[0] - beta[1] * (s[i] - muS) - beta[2] * (c[i] - muC);
            rss += r * r;
        }
        int df = n - 3;
        double h = tQuantile(.975, df) * Math.sqrt(rss / df * e0[0]);
        return new Ancova(beta[0], beta[0] - h, beta[0] + h, df, beta);
    }

    /** Gaussian elimination with partial pivoting on copies of the arguments. */
    static double[] solve(double[][] a0, double[] b0) {
        int n = b0.length;
        double[][] a = new double[n][];
        for (int i = 0; i < n; i++) a[i] = a0[i].clone();
        double[] b = b0.clone();
        for (int col = 0; col < n; col++) {
            int piv = col;
            for (int r = col + 1; r < n; r++) if (Math.abs(a[r][col]) > Math.abs(a[piv][col])) piv = r;
            double[] tr = a[col];
            a[col] = a[piv];
            a[piv] = tr;
            double tb = b[col];
            b[col] = b[piv];
            b[piv] = tb;
            for (int r = col + 1; r < n; r++) {
                double f = a[r][col] / a[col][col];
                for (int k = col; k < n; k++) a[r][k] -= f * a[col][k];
                b[r] -= f * b[col];
            }
        }
        double[] x = new double[n];
        for (int r = n - 1; r >= 0; r--) {
            double s = b[r];
            for (int k = r + 1; k < n; k++) s -= a[r][k] * x[k];
            x[r] = s / a[r][r];
        }
        return x;
    }

    // ------------------------------------------------------------------ boundaries

    /** The spending function: the type I error (two-sided) used by information fraction t. */
    public static double spend(double t) { return 2 * normalSf(SPEND_Z / Math.sqrt(t)); }

    /**
     * Two-sided symmetric z boundaries at the information fractions {@code info} (increasing, the last 1) for the spending function
     * {@link #spend}: the Lan-DeMets recursion. The continuation density of the B-value S_k = Z_k sqrt(t_k) is carried on a Simpson grid
     * of {@code panels} panels over (-b_k, b_k); each look's boundary is the b whose crossing probability, from the previous look's
     * density, equals the spending increment.
     */
    public static double[] zBoundaries(double[] info, int panels) {
        int m = info.length;
        double[] z = new double[m];
        double[] u = null, mass = null; // previous look's nodes and Simpson-weighted density
        double prevT = 0, prevSpend = 0;
        for (int k = 0; k < m; k++) {
            double incr = spend(info[k]) - prevSpend;
            double delta = info[k] - prevT, sd = Math.sqrt(delta);
            double lo = 0, hi = 40 * sd + 10;
            for (int it = 0; it < 70; it++) {
                double b = (lo + hi) / 2;
                double cross;
                if (k == 0) cross = 2 * normalSf(b / sd);
                else {
                    cross = 0;
                    for (int i = 0; i < u.length; i++) cross += mass[i] * (normalSf((b - u[i]) / sd) + normalSf((b + u[i]) / sd));
                }
                if (cross > incr) lo = b;
                else hi = b;
            }
            double b = (lo + hi) / 2;
            z[k] = b / Math.sqrt(info[k]);
            // the continuation density on (-b, b)
            double[] nu = new double[panels + 1], nm = new double[panels + 1];
            double h = 2 * b / panels;
            for (int j = 0; j <= panels; j++) {
                nu[j] = -b + j * h;
                double dens;
                if (k == 0) dens = normalPdf(nu[j] / sd) / sd;
                else {
                    dens = 0;
                    for (int i = 0; i < u.length; i++) dens += mass[i] * normalPdf((nu[j] - u[i]) / sd) / sd;
                }
                double w = (j == 0 || j == panels) ? 1 : (j % 2 == 1 ? 4 : 2);
                nm[j] = dens * w * h / 3;
            }
            u = nu;
            mass = nm;
            prevT = info[k];
            prevSpend = spend(info[k]);
        }
        return z;
    }

    /** The Simpson panels of {@link #zAtLooks}; the boundaries of the older rules are stable to 1e-6 from 500. */
    public static final int PANELS = 1000;

    /**
     * The z boundaries (two-sided, the spending function above) of a rule that looks after {@code n[0] < n[1] < ... = max} samples, the information
     * fraction of a look being n / max. The older capability rules (the cARTWORD Wilson rounds, the kit's 12-24-36 proportion and t rules, the C2b
     * redraw's t rule) take their per-look critical values from these; none of them writes a second spending recursion.
     */
    public static double[] zAtLooks(int[] n, int max) {
        if (n[n.length - 1] != max) throw new IllegalArgumentException("the last look is the cap: " + n[n.length - 1] + " against " + max);
        double[] info = new double[n.length];
        for (int k = 0; k < n.length; k++) {
            info[k] = (double) n[k] / max;
            if (k > 0 && n[k] <= n[k - 1]) throw new IllegalArgumentException("looks must increase");
        }
        return zBoundaries(info, PANELS);
    }

    /** The t quantile at the two-sided nominal p of the z boundary {@code z}, on {@code df} degrees of freedom. */
    public static double tMultiplier(double z, int df) {
        double p = 2 * normalSf(z);
        return tTwoSidedQuantile(p, df);
    }

    // ------------------------------------------------------------------ distributions

    static double normalPdf(double x) { return Math.exp(-.5 * x * x) / Math.sqrt(2 * Math.PI); }

    /** P(Z > x) for a standard normal. */
    public static double normalSf(double x) { return .5 * erfc(x / Math.sqrt(2)); }

    static double normalCdf(double x) { return .5 * erfc(-x / Math.sqrt(2)); }

    /** The complementary error function: the positive series for x below 3, the continued fraction above. Relative error about 1e-11. */
    static double erfc(double x) {
        if (x < 0) return 2 - erfc(-x);
        if (x < 3) {
            double term = x, sum = x;
            for (int n = 1; n < 200; n++) {
                term *= 2 * x * x / (2 * n + 1);
                sum += term;
                if (term < 1e-17 * sum) break;
            }
            return 1 - 2 / Math.sqrt(Math.PI) * Math.exp(-x * x) * sum;
        }
        double f = x;
        for (int k = 120; k >= 1; k--) f = x + (k / 2.0) / f;
        return Math.exp(-x * x) / (Math.sqrt(Math.PI) * f);
    }

    /** P(T > t) for Student's t on {@code df} degrees of freedom, t at least 0. */
    static double tSf(double t, int df) { return .5 * betai(df / 2.0, .5, df / (df + t * t)); }

    /** The t with two-sided tail probability {@code p}. */
    static double tTwoSidedQuantile(double p, int df) {
        double lo = 0, hi = 1;
        while (2 * tSf(hi, df) > p) hi *= 2;
        for (int it = 0; it < 200; it++) {
            double mid = (lo + hi) / 2;
            if (2 * tSf(mid, df) > p) lo = mid;
            else hi = mid;
        }
        return (lo + hi) / 2;
    }

    /** The t quantile with {@code q} of the mass below it, q above one half. */
    static double tQuantile(double q, int df) { return tTwoSidedQuantile(2 * (1 - q), df); }

    /** The regularized incomplete beta function I_x(a, b) (continued fraction, modified Lentz). */
    static double betai(double a, double b, double x) {
        if (x <= 0) return 0;
        if (x >= 1) return 1;
        double bt = Math.exp(lgamma(a + b) - lgamma(a) - lgamma(b) + a * Math.log(x) + b * Math.log1p(-x));
        if (x < (a + 1) / (a + b + 2)) return bt * betacf(a, b, x) / a;
        return 1 - bt * betacf(b, a, 1 - x) / b;
    }

    private static double betacf(double a, double b, double x) {
        final double tiny = 1e-300;
        double qab = a + b, qap = a + 1, qam = a - 1;
        double c = 1, d = 1 - qab * x / qap;
        if (Math.abs(d) < tiny) d = tiny;
        d = 1 / d;
        double h = d;
        for (int m = 1; m <= 500; m++) {
            int m2 = 2 * m;
            double aa = m * (b - m) * x / ((qam + m2) * (a + m2));
            d = 1 + aa * d;
            if (Math.abs(d) < tiny) d = tiny;
            c = 1 + aa / c;
            if (Math.abs(c) < tiny) c = tiny;
            d = 1 / d;
            h *= d * c;
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2));
            d = 1 + aa * d;
            if (Math.abs(d) < tiny) d = tiny;
            c = 1 + aa / c;
            if (Math.abs(c) < tiny) c = tiny;
            d = 1 / d;
            double del = d * c;
            h *= del;
            if (Math.abs(del - 1) < 1e-15) break;
        }
        return h;
    }

    private static final double[] LANCZOS = {0.99999999999980993, 676.5203681218851, -1259.1392167224028, 771.32342877765313, -176.61502916214059,
                                             12.507343278686905, -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7};

    /** ln Gamma(x) for x above 0.5 (Lanczos, g = 7). */
    static double lgamma(double x) {
        x -= 1;
        double a = LANCZOS[0], t = x + 7.5;
        for (int i = 1; i < 9; i++) a += LANCZOS[i] / (x + i);
        return .5 * Math.log(2 * Math.PI) + (x + .5) * Math.log(t) - t + Math.log(a);
    }
}
