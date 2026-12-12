// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * RDR-101's leading-eigenvalue measurement (Calibration of the loop, "Measurement"): a linearized power iteration over a
 * {@link RateField} (lamina-82r.22).
 *
 * <p>Why not a trajectory. The first version ran the circuit and an unperturbed copy side by side in FP32 and read the growth of their
 * difference. An FP32 state moves only when {@code dt |rate|} reaches half a rounding step, so a perturbation component below about
 * {@code ulp / (2 dt |mu|)} freezes, and what the iteration read depended on its amplitude: on the K = 2 12 x 52 line state +2.98e-6
 * at 1e-4 (whole-ulp quanta), -0.0019436 at 1e-3, -0.0024 at 3e-3, -0.0029 at 3e-2. The estimate here has no amplitude to depend on.
 *
 * <p>Method. The direction v lives in double. {@code J v} is the finite difference of the circuit's own rate, {@code (f(x0 + eps v) -
 * f(x0)) / eps}, where each rate is one Euler step of a probe dt taken from the state ({@link KitRateField}); the rate is exact to the
 * state's rounding step over that dt, not over a run step. The iteration is {@code v <- v + h J v}, renormalised to largest entry 1 each
 * step, with h the run's dt: it is the Euler map of the run, not the continuous system, so the rate it reads is {@code ln|1 + h mu| / h}
 * (within 0.15% of mu for the slow modes compared here; a complex pair reads high by about h b^2 / 2 for b its imaginary part, the same
 * bias the trajectory had). The start is the seeded uniform draw on [-1, 1] of every variable of the field.
 *
 * <p>Rounds. The iteration runs {@code rounds} rounds of {@code tMax} time units. The log of the largest entry's growth is accumulated
 * over the run. Re mu is the slope of the least-squares line through that log against time, over the last 10 rounds: the point at the
 * start of the window and the point at the end of each of its rounds.
 *
 * <p>Verdict. Decided when the fit's standard error (residual variance over n - 2, over the sum of squared time deviations) is under
 * 10% of |slope| or under {@link #SE_FLOOR}; otherwise undecided, which counts as a miss. A field that does not respond (J v is exactly 0:
 * the perturbation was rounded away) or turns to NaN is undecided with its reason. There is no marginal verdict: a frozen perturbation
 * is a failure of the measurement, never an eigenvalue.
 */
final class Rdr101Spectrum {

    private Rdr101Spectrum() {}

    /** A standard error under this per time unit is resolved whatever the slope. */
    static final double SE_FLOOR = 1e-6;
    /** The fit's standard error, as a share of |slope|, below which the estimate is decided. */
    static final double SE_SHARE = 0.1;
    static final int LAST = 10;

    /**
     * The method's parameters: {@code eps} the size of the finite difference's perturbation (largest entry of {@code eps v}), and {@code h}
     * the iteration's step, the run's dt.
     */
    record Config(double eps, double h) {
        static final Config DEFAULT = new Config(2e-2, Rdr098Stability.RUN_DT);

        Config withEps(double e) { return new Config(e, h); }

        Config withH(double d) { return new Config(eps, d); }
    }

    /**
     * @param reMu    the fitted growth rate over the last 10 counted rounds (all of them when fewer); NaN when none was counted
     * @param decided the verdict above
     * @param history the rate of each round
     * @param roundT  the length of each round, in time units
     * @param reason  why it is undecided, empty when decided
     */
    record Estimate(double reMu, boolean decided, double[] history, double[] roundT, String reason) {}

    /**
     * Target part 1 (Calibration, "Target"): mu12 <= mu2 / 2 when mu2 < 0, else mu12 <= mu2. An undecided estimate on either side is a miss.
     */
    static boolean meetsPart1(Estimate mu12, Estimate mu2) {
        if (!mu12.decided() || !mu2.decided()) return false;
        double a = mu12.reMu(), b = mu2.reMu();
        return b < 0 ? a <= b / 2 : a <= b;
    }

    /** {@link #leading(RateField, double, int, long, Config)} with {@link Config#DEFAULT}. */
    static Estimate leading(RateField field, double tMax, int rounds, long seed) {
        return leading(field, tMax, rounds, seed, Config.DEFAULT);
    }

    /**
     * @param field  the settled system; never written
     * @param tMax   the length of a round, in time units (100 in the RDR)
     * @param rounds the number of rounds (40 in the RDR)
     * @param seed   the start's seed (101001, and 101002 for the verification)
     */
    static Estimate leading(RateField field, double tMax, int rounds, long seed, Config cfg) {
        double h = cfg.h();
        if (!(h > 0) || !(tMax > 0) || rounds < 1 || !(cfg.eps() > 0)) throw new IllegalArgumentException("bad parameters: " + cfg);
        int n = field.size();
        double[] x0 = field.base(), r0 = field.rate(x0), v = new double[n], xp = new double[n];
        var rnd = new Random(seed);
        for (int i = 0; i < n; i++) v[i] = 2 * rnd.nextDouble() - 1;
        normalise(v);
        long steps = Math.max(1, Math.round(tMax / h));
        List<Double> rates = new ArrayList<>(), lengths = new ArrayList<>(), times = new ArrayList<>(List.of(0.0)), logs = new ArrayList<>(List.of(0.0));
        for (int round = 0; round < rounds; round++) {
            double log = 0;
            for (long s = 0; s < steps; s++) {
                for (int i = 0; i < n; i++) xp[i] = x0[i] + cfg.eps() * v[i];
                double[] rp = field.rate(xp);
                boolean moved = false;
                for (int i = 0; i < n; i++) {
                    double jv = (rp[i] - r0[i]) / cfg.eps();
                    if (jv != 0) moved = true;
                    v[i] += h * jv;
                }
                if (!moved) return undecided(rates, lengths, times, logs, "the rate did not respond to the perturbation (rounded away): a failure of the measurement");
                double g = normalise(v);
                if (!(g > 0) || Double.isNaN(g)) return undecided(rates, lengths, times, logs, "not a number, or the direction vanished");
                log += Math.log(g);
            }
            rates.add(log / (steps * h));
            lengths.add(steps * h);
            times.add(times.get(times.size() - 1) + steps * h);
            logs.add(logs.get(logs.size() - 1) + log);
        }
        var fit = fit(times, logs);
        if (fit == null) return undecided(rates, lengths, times, logs, "fewer than 2 rounds");
        boolean decided = fit.se < SE_SHARE * Math.abs(fit.slope) || fit.se < SE_FLOOR;
        return new Estimate(fit.slope, decided, array(rates), array(lengths),
                            decided ? "" : "the fit over the last " + (fit.points - 1) + " rounds has slope " + fit.slope + " and standard error " + fit.se);
    }

    /** Scales {@code v} to largest entry 1 and returns the largest entry it had; NaN if any entry is. */
    private static double normalise(double[] v) {
        double m = 0;
        for (double x : v) {
            if (Double.isNaN(x)) return Double.NaN;
            m = Math.max(m, Math.abs(x));
        }
        if (m > 0) for (int i = 0; i < v.length; i++) v[i] /= m;
        return m;
    }

    /** A least-squares line: its slope, the slope's standard error, and the number of points. */
    private record Fit(double slope, double se, int points) {}

    /**
     * The line through the last {@link #LAST} rounds' points ((time, log) at the window's start and at the end of each round), or null when
     * fewer than 3 points. The standard error is the residual standard deviation, n - 2 degrees, over the root of the sum of squared time
     * deviations.
     */
    private static Fit fit(List<Double> times, List<Double> logs) {
        int to = times.size(), from = Math.max(0, to - (LAST + 1)), n = to - from;
        if (n < 3) return null;
        double mx = 0, my = 0;
        for (int i = from; i < to; i++) {
            mx += times.get(i);
            my += logs.get(i);
        }
        mx /= n;
        my /= n;
        double sxx = 0, sxy = 0;
        for (int i = from; i < to; i++) {
            sxx += (times.get(i) - mx) * (times.get(i) - mx);
            sxy += (times.get(i) - mx) * (logs.get(i) - my);
        }
        double slope = sxy / sxx, ssr = 0;
        for (int i = from; i < to; i++) {
            double e = logs.get(i) - my - slope * (times.get(i) - mx);
            ssr += e * e;
        }
        return new Fit(slope, Math.sqrt(ssr / (n - 2) / sxx), n);
    }

    private static Estimate undecided(List<Double> rates, List<Double> lengths, List<Double> times, List<Double> logs, String reason) {
        var fit = fit(times, logs);
        int from = Math.max(0, rates.size() - LAST);
        double mean = rates.isEmpty() ? Double.NaN : rates.subList(from, rates.size()).stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
        return new Estimate(fit != null ? fit.slope : mean, false, array(rates), array(lengths), reason);
    }

    private static double[] array(List<Double> v) { return v.stream().mapToDouble(Double::doubleValue).toArray(); }
}
