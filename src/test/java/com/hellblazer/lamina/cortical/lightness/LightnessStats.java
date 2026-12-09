// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

/** Mean, standard deviation and a two-sided 95% confidence interval of a sample (Student t for n &lt; 31). */
record LightnessStats(int n, double mean, double sd, double half) {

    private static final double[] T95 = {0, 12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365, 2.306, 2.262, 2.228, 2.201,
        2.179, 2.160, 2.145, 2.131, 2.120, 2.110, 2.101, 2.093, 2.086, 2.080, 2.074, 2.069, 2.064, 2.060, 2.056, 2.052,
        2.048, 2.045, 2.042};

    static LightnessStats of(double[] x) {
        int n = x.length;
        double m = 0;
        for (double v : x) m += v;
        m /= n;
        double ss = 0;
        for (double v : x) ss += (v - m) * (v - m);
        double sd = n > 1 ? Math.sqrt(ss / (n - 1)) : 0;
        double t = n < 2 ? Double.POSITIVE_INFINITY : (n - 1 < T95.length ? T95[n - 1] : 1.96);
        return new LightnessStats(n, m, sd, t * sd / Math.sqrt(n));
    }

    double lo() { return mean - half; }

    double hi() { return mean + half; }

    @Override
    public String toString() {
        return String.format("%.4f [%.4f, %.4f] (n=%d)", mean, lo(), hi(), n);
    }
}
