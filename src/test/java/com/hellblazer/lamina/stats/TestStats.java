// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.stats;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * The statistics the experiment harnesses share: pass-rate intervals, the power of a count gate and the run count it
 * needs, paired bootstrap intervals over seeds, equivalence, and multiple-comparison control. Named Wilson variants
 * preserve the rounding and clamping of existing capability records.
 *
 * <p>Conventions: {@code z} values are two-sided unless a method says one-sided; binomial tails are exact, summed in
 * log space; bootstrap resamples the unit of replication (a seed), never trials within it.
 */
public final class TestStats {

    /** Two-sided 95%: the normal quantile at .975. */
    public static final double Z95 = 1.959963984540054;
    /** One-sided 95%: the normal quantile at .95. */
    public static final double Z95_ONE_SIDED = 1.6448536269514722;

    private TestStats() {}

    /** A proportion with its interval. */
    public record Interval(long k, long n, double lo, double hi) {
        public double p() { return n == 0 ? Double.NaN : (double) k / n; }

        @Override
        public String toString() { return String.format("%d/%d [%.3f, %.3f]", k, n, lo, hi); }
    }

    /** Wilson score interval for k of n at normal quantile z (Brown, Cai and DasGupta 2001 prefer it to Clopper-Pearson). */
    public static Interval wilson(long k, long n, double z) {
        if (n <= 0 || k < 0 || k > n) throw new IllegalArgumentException("k=" + k + " n=" + n);
        double p = (double) k / n, z2 = z * z;
        double d = 1 + z2 / n;
        double centre = (p + z2 / (2.0 * n)) / d;
        double half = wilsonHalfNumerator(p, n, z, z2 / (4.0 * n * n)) / d;
        return wilsonBounds(k, n, centre, half);
    }

    /** Wilson interval as recorded by filling-in, which divides z squared by n before computing the bounds. */
    public static Interval wilsonWithScaledZSquared(int k, int n, double z) {
        double p = (double) k / n, scaledZ2 = z * z / n;
        double d = 1 + scaledZ2;
        double centre = (p + scaledZ2 / 2) / d;
        double half = wilsonHalfNumerator(p, n, z, scaledZ2 / (4.0 * n)) / d;
        return wilsonBounds(k, n, centre, half);
    }

    /** Wilson lower bound as recorded by CapabilityRun, subtracting before division and leaving the bound unclamped. */
    public static double wilsonLowerUnclamped(int k, int n, double z) {
        double p = (double) k / n, z2 = z * z;
        double half = wilsonHalfNumerator(p, n, z, z2 / (4.0 * n * n));
        return (p + z2 / (2 * n) - half) / (1 + z2 / n);
    }

    private static double wilsonHalfNumerator(double p, long n, double z, double correction) {
        return z * Math.sqrt(p * (1 - p) / n + correction);
    }

    private static Interval wilsonBounds(long k, long n, double centre, double half) {
        return new Interval(k, n, Math.max(0, centre - half), Math.min(1, centre + half));
    }

    /** Two-sided 95% Wilson interval. */
    public static Interval wilson(long k, long n) { return wilson(k, n, Z95); }

    /** One-sided 95% Wilson lower bound: the bound a "rate above r" gate should use. */
    public static double wilsonLower95(long k, long n) { return wilson(k, n, Z95_ONE_SIDED).lo(); }

    /** P(X >= k) for X ~ Binomial(n, p), exact. */
    public static double binomialUpperTail(int n, int k, double p) {
        if (k <= 0) return 1;
        if (k > n) return 0;
        if (p <= 0) return 0;
        if (p >= 1) return 1;
        double lp = Math.log(p), lq = Math.log1p(-p), sum = 0;
        for (int j = k; j <= n; j++) sum += Math.exp(logChoose(n, j) + j * lp + (n - j) * lq);
        return Math.min(1, sum);
    }

    /** The chance that a gate "at least kMin of n" passes when the true rate is p. */
    public static double powerOfCountGate(int n, int kMin, double p) { return binomialUpperTail(n, kMin, p); }

    /** A count gate: run n trials, pass when at least kMin succeed. */
    public record CountGate(int n, int kMin, double size, double power) {}

    /**
     * The smallest exact count gate that tells rate {@code p1} from {@code p0 < p1}: false-pass probability at p0 at most
     * {@code alpha} (one-sided) and pass probability at p1 at least {@code power}. For a two-sided test pass alpha / 2.
     * Returns null if no n up to {@code maxN} works.
     */
    public static CountGate requiredRuns(double p0, double p1, double alpha, double power, int maxN) {
        if (!(p0 < p1)) throw new IllegalArgumentException("need p0 < p1");
        for (int n = 1; n <= maxN; n++) {
            int k = 0;
            while (k <= n && binomialUpperTail(n, k, p0) > alpha) k++;
            if (k > n) continue;
            double pw = binomialUpperTail(n, k, p1);
            if (pw >= power) return new CountGate(n, k, binomialUpperTail(n, k, p0), pw);
        }
        return null;
    }

    /** Mean and percentile bootstrap interval. */
    public record MeanCi(double mean, double lo, double hi) {
        public boolean above(double x) { return lo > x; }

        public boolean inside(double lower, double upper) { return lo > lower && hi < upper; }
    }

    /**
     * Percentile bootstrap interval of the mean, resampling the values (each value one seed). Two-sided at {@code level}
     * (for example .95), with {@code resamples} draws from {@code seed}. Percentile intervals undercover at very few
     * seeds; use ten or more (Agarwal et al. 2021).
     */
    public static MeanCi bootstrapMean(double[] perSeed, double level, int resamples, long seed) {
        int n = perSeed.length;
        if (n == 0) throw new IllegalArgumentException("no values");
        double mean = Arrays.stream(perSeed).average().orElseThrow();
        double[] means = new double[resamples];
        SplittableRandom r = new SplittableRandom(seed);
        for (int b = 0; b < resamples; b++) {
            double s = 0;
            for (int i = 0; i < n; i++) s += perSeed[r.nextInt(n)];
            means[b] = s / n;
        }
        Arrays.sort(means);
        double a = (1 - level) / 2;
        return new MeanCi(mean, quantile(means, a), quantile(means, 1 - a));
    }

    /** Paired difference variant minus base, per seed, with its bootstrap interval. Both arrays are indexed by seed. */
    public static MeanCi pairedDifference(double[] variant, double[] base, double level, int resamples, long seed) {
        if (variant.length != base.length) throw new IllegalArgumentException("unpaired lengths");
        double[] d = new double[variant.length];
        for (int i = 0; i < d.length; i++) d[i] = variant[i] - base[i];
        return bootstrapMean(d, level, resamples, seed);
    }

    /**
     * Equivalence within {@code ±margin} by two one-sided tests at alpha .05: the 90% interval of the paired difference
     * lies inside (-margin, margin). The margin is fixed before the run.
     */
    public static boolean equivalent(double[] variant, double[] base, double margin, int resamples, long seed) {
        return pairedDifference(variant, base, 0.90, resamples, seed).inside(-margin, margin);
    }

    /** Holm's step-down: which hypotheses are rejected at family-wise error {@code alpha}. */
    public static boolean[] holm(double[] p, double alpha) {
        int m = p.length;
        Integer[] order = sortedIndex(p);
        boolean[] reject = new boolean[m];
        for (int r = 0; r < m; r++) {
            int i = order[r];
            if (p[i] <= alpha / (m - r)) reject[i] = true;
            else break;
        }
        return reject;
    }

    /** Benjamini-Hochberg step-up: which hypotheses are rejected at false discovery rate {@code q}. */
    public static boolean[] benjaminiHochberg(double[] p, double q) {
        int m = p.length;
        Integer[] order = sortedIndex(p);
        int last = -1;
        for (int r = 0; r < m; r++) if (p[order[r]] <= q * (r + 1) / m) last = r;
        boolean[] reject = new boolean[m];
        for (int r = 0; r <= last; r++) reject[order[r]] = true;
        return reject;
    }

    /** One-sided exact binomial p-value for "rate above p0" given k of n: P(X >= k | p0). */
    public static double binomialPValue(int k, int n, double p0) { return binomialUpperTail(n, k, p0); }

    private static Integer[] sortedIndex(double[] p) {
        Integer[] idx = new Integer[p.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Double.compare(p[a], p[b]));
        return idx;
    }

    private static double quantile(double[] sorted, double q) {
        double pos = q * (sorted.length - 1);
        int lo = (int) Math.floor(pos);
        int hi = Math.min(sorted.length - 1, lo + 1);
        return sorted[lo] + (pos - lo) * (sorted[hi] - sorted[lo]);
    }

    private static double logChoose(int n, int k) { return logFactorial(n) - logFactorial(k) - logFactorial(n - k); }

    private static double logFactorial(int n) {
        double s = 0;
        for (int i = 2; i <= n; i++) s += Math.log(i);
        return s;
    }
}
