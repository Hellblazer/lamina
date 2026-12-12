// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * The item-order-rank front end ({@link ListParseRankCircuit}: Grossberg &amp; Repin 2003 SpaN eqs A1 to A4 and A6) as one
 * explicit Euler step in double, for the solver tests. It shares no code with the kit; the constants enter as the
 * {@link RankParams} arguments.
 *
 * <pre>
 *  dx_i/dt = -A x_i + g I_i                                          (A1, no tonic input)
 *  dz_i/dt = B (1 - z_i) - C [x_i]+ z_i                              (A2)
 *  dy/dt   = kappa sum_i h([x_i z_i - Y]+), Y = 0, h(w) = w / (e + w)  (A3, continuous time, saturating onset signal)
 *  s_r     = ([y - T_r]+)^n / (beta^n + ([y - T_r]+)^n)              (A4)
 *  dp_r/dt = -D p_r + (1 - p_r) F s_r - (p_r + E) G s_{r+1}          (A6, one-cell kernels)
 * </pre>
 */
final class RankEquations {

    /** Wrong readings, each a single term, used to show the check is not vacuous. */
    enum Mutation {
        NONE, NO_DEPLETION, COUNT_WITHOUT_GATE, COUNT_NOT_SATURATING, COUNT_DECAYS, NO_OFF_SURROUND, OFF_SURROUND_FROM_SELF, THRESHOLD_NOT_RAISED,
        SIGMOID_UNRECTIFIED, X_WITHOUT_DECAY
    }

    final double[] x, z, p;
    double y;
    final int items, ranks;

    RankEquations(int items, int ranks) {
        this.items = items;
        this.ranks = ranks;
        x = new double[items];
        z = new double[items];
        p = new double[ranks];
    }

    static double plus(double v) { return Math.max(v, 0); }

    /** Eq A4 for node r (zero-based) at count y; T_r = (r - lead) countStep. */
    static double sigmoid(RankParams rp, int r, double y, Mutation mu) {
        double lead = mu == Mutation.THRESHOLD_NOT_RAISED ? 0 : rp.thresholdLead();
        double t = (r - lead) * rp.countStep();
        double u = mu == Mutation.SIGMOID_UNRECTIFIED ? y - t : plus(y - t);
        if (u == 0) return 0;
        double beta = rp.sigmoidHalf() * rp.countStep();
        double un = Math.pow(u, rp.sigmoidN()), bn = Math.pow(beta, rp.sigmoidN());
        return un / (bn + un);
    }

    /** One Euler step of size dt from the current state, with item input i (length items); updates in place. */
    void step(double[] input, double dt, RankParams rp, Mutation mu) {
        double[] nx = new double[items], nz = new double[items], np = new double[ranks];
        double sum = 0;
        for (int i = 0; i < items; i++) {
            nx[i] = x[i] + dt * ((mu == Mutation.X_WITHOUT_DECAY ? 0 : -rp.onsetDecay() * x[i]) + rp.onsetGain() * input[i]);
            double deplete = mu == Mutation.NO_DEPLETION ? 0 : rp.depletion() * plus(x[i]) * z[i];
            nz[i] = z[i] + dt * (rp.recovery() * (1 - z[i]) - deplete);
            double w = mu == Mutation.COUNT_WITHOUT_GATE ? plus(x[i]) : plus(x[i] * z[i]);
            sum += mu == Mutation.COUNT_NOT_SATURATING ? rp.countGain() * w / rp.onsetHalf() : rp.countGain() * w / (rp.onsetHalf() + w);
        }
        double ny = y + dt * (sum - (mu == Mutation.COUNT_DECAYS ? .1 * y : 0));
        for (int r = 0; r < ranks; r++) {
            double on = sigmoid(rp, r, y, mu);
            double off = r + 1 < ranks ? sigmoid(rp, r + 1, y, mu) : 0;
            if (mu == Mutation.OFF_SURROUND_FROM_SELF) off = on;
            if (mu == Mutation.NO_OFF_SURROUND) off = 0;
            np[r] = p[r] + dt * (-rp.mapDecay() * p[r] + (1 - p[r]) * rp.mapOnCenter() * on
                                 - (p[r] + rp.mapFloor()) * rp.mapOffSurround() * off);
        }
        System.arraycopy(nx, 0, x, 0, items);
        System.arraycopy(nz, 0, z, 0, items);
        System.arraycopy(np, 0, p, 0, ranks);
        y = ny;
    }
}
