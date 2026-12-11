// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Mirror;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Stepper;

import java.util.ArrayList;
import java.util.List;

/**
 * RDR-101's leading-eigenvalue measurement (Calibration of the loop, "Measurement"): power iteration over a
 * {@link Stepper}. From a settled state, a seeded perturbation of largest entry {@link Config#amplitude} is added to the
 * stepper's perturbable variables; it and an unperturbed copy run on, the difference gives the round's growth factor
 * g (largest entry after over largest entry before) and rate ln(g) / (n dt), and the difference is rescaled to the
 * amplitude for the next round. The running sum of ln g is the log of the largest entry of the unrescaled difference. Re mu
 * is the slope of the least-squares line through that log against time, over the last 10 counted rounds: the point at the start
 * of the window and the point at the end of each of its rounds.
 *
 * <p>Round length. A round is n = max(1, round(T / dt)) Euler steps. A pilot round of T = 1 comes first and is not
 * counted; after each round T is min(tMax, 2.3 / |rate|), floored at 1, so a decaying difference shrinks by about e^-2.3
 * a round and does not run to the float rounding floor.
 *
 * <p>Guard. A round whose difference ends with largest entry below {@link #FLOOR} (1e-6), or exactly 0, is discarded
 * and repeated from the same direction and the same start with half its T; halving may go below 1, down to one step.
 * Three discards in a row, at any T, end the estimate undecided. A discard run is counted from the last accepted round.
 *
 * <p>Verdict. Decided when the fit's standard error (residual variance over n - 2, over the sum of squared time deviations)
 * is under 10% of |slope| or under {@link #MARGINAL}; otherwise undecided, which counts as a miss. Fewer than 3 points, that
 * is fewer than 2 counted rounds, is undecided. A decided estimate with |slope| at or below
 * {@link #MARGINAL} is marginal and is compared as 0 ({@link Estimate#comparable}, {@link #meetsPart1}).
 *
 * <p>The perturbation is RDR-098's: a seeded uniform draw on the perturbable variables ({@link Rdr098Stability#draw}),
 * scaled to the amplitude, with an entry that would cross a bound dropped. Every later direction is the difference
 * rescaled, with the same bounds rule against the state it is added to. The settled stepper is only copied.
 */
final class Rdr101Spectrum {

    private Rdr101Spectrum() {}

    /** The guard's floor: a difference this small is about 30 float rounding steps at 0.4, and is mostly rounding. */
    static final double FLOOR = 1e-6;
    /** |Re mu| at or below this is marginal; a standard error below it is settled whatever the slope. */
    static final double MARGINAL = 1e-5;
    /** The fit's standard error, as a share of |slope|, below which the estimate is decided. */
    static final double SE_SHARE = 0.1;
    /** ln of the shrink a round aims at (a tenth). */
    static final double AIM = 2.3;
    static final double T_MIN = 1;
    static final int LAST = 10, MAX_DISCARDS = 3;

    /**
     * The method's parameters. {@code pilot} off starts the first round at tMax, {@code adaptive} off keeps every round at
     * tMax; both off is the fixed-length estimator the RDR's test contrasts with. The iteration steps a perturbation of a settled
     * state at dt 0.1 at every K and takes no warm-up: the K = 12 settle's warm-up ({@link KitSchedule}) is for runs from a set start.
     */
    record Config(double amplitude, double dt, boolean pilot, boolean adaptive) {
        static final Config DEFAULT = new Config(1e-4, Rdr098Stability.RUN_DT, true, true);

        Config withAmplitude(double a) { return new Config(a, dt, pilot, adaptive); }

        Config withDt(double d) { return new Config(amplitude, d, pilot, adaptive); }

        Config withPilot(boolean p) { return new Config(amplitude, dt, p, adaptive); }

        Config withAdaptive(boolean a) { return new Config(amplitude, dt, pilot, a); }
    }

    /**
     * @param reMu       the fitted growth rate over the last 10 counted rounds (all of them when fewer); the mean of the
     *                   counted rates when there are fewer than 2, NaN when none was counted
     * @param decided    the verdict above; false whenever the estimate ended on three discards
     * @param history    the rate of each counted round, the pilot excluded
     * @param roundT     the length n dt of each counted round, in time units
     * @param discardedT the length n dt of each discarded round, in order, the pilot's included
     * @param reason     why it is undecided, empty when decided
     */
    record Estimate(double reMu, boolean decided, double[] history, double[] roundT, double[] discardedT, String reason) {
        /** Decided, and |Re mu| at or below {@link #MARGINAL}. */
        boolean marginal() { return decided && Math.abs(reMu) <= MARGINAL; }

        /** What the target check compares: 0 when marginal, else Re mu. */
        double comparable() { return marginal() ? 0 : reMu; }
    }

    /**
     * Target part 1 (Calibration, "Target"): mu12 <= mu2 / 2 when mu2 < 0, else mu12 <= mu2, both compared as 0 when
     * marginal. An undecided estimate on either side is a miss.
     */
    static boolean meetsPart1(Estimate mu12, Estimate mu2) {
        if (!mu12.decided() || !mu2.decided()) return false;
        double a = mu12.comparable(), b = mu2.comparable();
        return b < 0 ? a <= b / 2 : a <= b;
    }

    /** {@link #leading(Stepper, double, int, long, Config)} with {@link Config#DEFAULT}. */
    static Estimate leading(Stepper settled, double tMax, int rounds, long seed) {
        return leading(settled, tMax, rounds, seed, Config.DEFAULT);
    }

    /**
     * @param settled the settled state; never stepped or written
     * @param tMax    the longest round, in time units (100 in the RDR)
     * @param rounds  the number of counted rounds (40 in the RDR)
     * @param seed    the start's seed (101001, and 101002 for the verification)
     */
    static Estimate leading(Stepper settled, double tMax, int rounds, long seed, Config cfg) {
        double dt = cfg.dt();
        if (!(dt > 0) || !(tMax > 0) || rounds < 1 || !(cfg.amplitude() > 0)) throw new IllegalArgumentException("bad parameters: " + cfg);
        Stepper base = settled.copy();
        double[] dir = start(base, seed, cfg.amplitude());
        List<Double> rates = new ArrayList<>(), lengths = new ArrayList<>(), discarded = new ArrayList<>();
        List<Double> times = new ArrayList<>(List.of(0.0)), logs = new ArrayList<>(List.of(0.0)); // the log of the unrescaled difference at each counted round's end
        if (dir == null) return undecided(rates, lengths, discarded, times, logs, "no perturbation applied");
        double t = cfg.pilot() ? T_MIN : tMax;
        boolean pilot = cfg.pilot();
        int run = 0;
        while (rates.size() < rounds) {
            long n = Math.max(1, Math.round(t / dt));
            var r = round(base, dir, n, dt);
            if (r.d0 == 0) return undecided(rates, lengths, discarded, times, logs, "no perturbation applied");
            if (Double.isNaN(r.end)) return undecided(rates, lengths, discarded, times, logs, "not a number in a round");
            if (r.end == 0 || r.end < FLOOR) {
                discarded.add(n * dt);
                if (++run >= MAX_DISCARDS) return undecided(rates, lengths, discarded, times, logs, "three discards in a row");
                t /= 2;
                continue;
            }
            run = 0;
            double rate = Math.log(r.end / r.d0) / (n * dt);
            base = r.baseEnd;
            dir = rescale(base, r.diff, r.end, cfg.amplitude());
            if (dir == null) return undecided(rates, lengths, discarded, times, logs, "no perturbation applied");
            if (pilot) {
                pilot = false;
            } else {
                rates.add(rate);
                lengths.add(n * dt);
                times.add(times.get(times.size() - 1) + n * dt);
                logs.add(logs.get(logs.size() - 1) + Math.log(r.end / r.d0));
            }
            t = cfg.adaptive() ? Math.max(T_MIN, Math.min(tMax, AIM / Math.abs(rate))) : tMax;
        }
        var fit = fit(times, logs);
        if (fit == null) return undecided(rates, lengths, discarded, times, logs, "fewer than 2 counted rounds");
        boolean decided = fit.se < SE_SHARE * Math.abs(fit.slope) || fit.se < MARGINAL;
        return new Estimate(fit.slope, decided, array(rates), array(lengths), array(discarded),
                            decided ? "" : "the fit over the last " + (fit.points - 1) + " rounds has slope " + fit.slope + " and standard error " + fit.se);
    }

    /** A least-squares line: its slope, the slope's standard error, and the number of points. */
    private record Fit(double slope, double se, int points) {}

    /**
     * The line through the last {@link #LAST} rounds' points ((time, log) at the window's start and at the end of each round),
     * or null when fewer than 3 points. The standard error is the residual standard deviation, n - 2 degrees, over the root of
     * the sum of squared time deviations.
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

    private record Round(double d0, double end, double[] diff, Stepper baseEnd) {}

    /** One round: base plus {@code dir} and base itself, each stepped {@code n} times. The base is left as it was. */
    private static Round round(Stepper base, double[] dir, long n, double dt) {
        Stepper b = base.copy(), p = base.copy();
        double[] at = base.get(), v = at.clone();
        for (int i = 0; i < v.length; i++) v[i] += dir[i];
        p.set(v);
        double[] applied = p.get();
        double d0 = 0;
        for (int i = 0; i < at.length; i++) d0 = Math.max(d0, Math.abs(applied[i] - at[i])); // what the float state kept
        for (long s = 0; s < n; s++) {
            b.step(dt);
            p.step(dt);
        }
        double[] pe = p.get(), be = b.get(), diff = new double[pe.length];
        double end = 0;
        for (int i = 0; i < diff.length; i++) {
            diff[i] = pe[i] - be[i];
            end = Math.max(end, Math.abs(diff[i]));
            if (Double.isNaN(diff[i])) {
                end = Double.NaN;
                break;
            }
        }
        return new Round(d0, end, diff, b);
    }

    /** The seeded start: RDR-098's draw, scaled to the amplitude, with the entries that would cross a bound dropped. */
    private static double[] start(Stepper base, long seed, double amplitude) {
        double[] raw = Rdr098Stability.draw(base, seed, Mirror.NONE).delta();
        double mx = 0;
        for (double v : raw) mx = Math.max(mx, Math.abs(v));
        return mx == 0 ? null : bounded(base, raw, amplitude / mx);
    }

    /** The difference scaled so its largest entry is the amplitude, bounds applied against {@code at}. */
    private static double[] rescale(Stepper at, double[] diff, double end, double amplitude) {
        return bounded(at, diff, amplitude / end);
    }

    /** {@code raw * scale} with each entry that would take the state outside the stepper's bounds set to 0; null when all are 0. */
    private static double[] bounded(Stepper at, double[] raw, double scale) {
        double[] cur = at.get(), out = new double[raw.length];
        boolean any = false;
        for (int i = 0; i < out.length; i++) {
            double d = raw[i] * scale, v = cur[i] + d;
            if (d != 0 && v >= at.lower(i) && v <= at.upper(i)) {
                out[i] = d;
                any = true;
            }
        }
        return any ? out : null;
    }

    private static Estimate undecided(List<Double> rates, List<Double> lengths, List<Double> discarded, List<Double> times, List<Double> logs,
                                      String reason) {
        var fit = fit(times, logs);
        int from = Math.max(0, rates.size() - LAST);
        double mean = rates.isEmpty() ? Double.NaN : rates.subList(from, rates.size()).stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
        return new Estimate(fit != null ? fit.slope : mean, false, array(rates), array(lengths), array(discarded), reason);
    }

    private static double[] array(List<Double> v) { return v.stream().mapToDouble(Double::doubleValue).toArray(); }
}
