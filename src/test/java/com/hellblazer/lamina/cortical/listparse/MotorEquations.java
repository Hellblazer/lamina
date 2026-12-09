// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * LIST PARSE eqs 9-21 (Grossberg &amp; Pearson 2008, Appendix A.6-A.9) as one explicit Euler step in double, for the solver
 * tests of the motor circuit. It reads the constants from its own literals and shares no code with the kit; the
 * departures of {@link MotorParams} enter as arguments.
 *
 * <pre>
 *  2 dF_i/dt = -.1F_i + (1-F_i)[(1+G) f3(F_i) + (1-f4(G)) f5(Y_i)]
 *              - F_i[ior [S_i-.5]+ + trace [T_i]+ + (1+G) sum_{k!=i} f3(Q_k) + (1-f4(G)) sum_{k!=i} f5(Y_k)]  (9)
 *  dQ_i/dt = F_i - Q_i                                                                                    (13)
 *  dS_i/dt = -.1S_i + (1-S_i)([R]+ F_i + [S_i-.5]+) - 20 S_i sum_{k!=i}[S_k-.5]+                          (14)
 *  dT_i/dt = -.5T_i + (1-T_i) 100 [S_i-.5]+                                                               (15)
 *  dD_i/dt = -D_i + [T_i]+ - P_i                                                                          (16)
 *  dP_i/dt = [D_i]+ G                                                                                     (17)
 *  dG/dt = -G + V_m                                                                                       (18)
 *  dA/dt = 3[-lambda A + G sum_i [D_i]+], dB/dt = 1[-lambda B + G sum_i [D_i]+]                          (19, 20)
 *  dR/dt = -R + V_m + 10(B - A)                                                                           (21)
 * </pre>
 */
final class MotorEquations {

    /** Wrong readings, each a single term, used to show the check is not vacuous. */
    enum Mutation {
        NONE, OFF_SURROUND_INCLUDES_SELF, GATE_NOT_APPLIED, NO_SELF_EXCITATION_BOOST, S_SELF_EXCITATION_UNTHRESHOLDED,
        R_UNRECTIFIED, F5_WITHOUT_THRESHOLD, A_DECAY_ONE, P_UNRECTIFIED
    }

    final double[] f, q, s, t, d, p;
    double g, a, b, r;
    final int n;

    MotorEquations(int n) {
        this.n = n;
        f = new double[n]; q = new double[n]; s = new double[n]; t = new double[n]; d = new double[n]; p = new double[n];
    }

    static double f3(double z) {
        if (z <= 0) return 0;
        double zp = Math.pow(z, 1.2);
        return zp / (Math.pow(.8, 1.2) + zp);
    }

    static double f4(double z, int exponent) {
        double zn = Math.pow(z, exponent);
        return zn / (Math.pow(.02, exponent) + zn);
    }

    static double plus(double x) { return Math.max(x, 0); }

    /** One Euler step of size dt from the current state, with input y (length n) and volition vm; updates in place. */
    void step(double[] y, double vm, double dt, MotorParams mp, Mutation mu) {
        double gate = mu == Mutation.GATE_NOT_APPLIED ? 1 : 1 - f4(g, mp.gateExponent());
        double[] f5 = new double[n];
        double sumF5 = 0, sumF3q = 0, sumSup = 0, vel = 0;
        double[] f3q = new double[n];
        for (int i = 0; i < n; i++) {
            f5[i] = plus(y[i] - (mu == Mutation.F5_WITHOUT_THRESHOLD ? 0 : .165));
            f3q[i] = f3(q[i]);
            sumF5 += f5[i];
            sumF3q += f3q[i];
            sumSup += plus(s[i] - mp.competitionFloor());
            vel += mu == Mutation.P_UNRECTIFIED ? d[i] : plus(d[i]);
        }
        double[] nf = new double[n], nq = new double[n], ns = new double[n], nt = new double[n], nd = new double[n],
        np = new double[n];
        for (int i = 0; i < n; i++) {
            double boost = mu == Mutation.NO_SELF_EXCITATION_BOOST ? 1 : 1 + g;
            double ex = boost * f3(f[i]) + gate * f5[i];
            double offs = mu == Mutation.OFF_SURROUND_INCLUDES_SELF ? sumF3q : sumF3q - f3q[i];
            double inh = mp.iorGain() * plus(s[i] - .5) + mp.iorTraceGain() * plus(t[i]) + (1 + g) * offs
                         + gate * (sumF5 - f5[i]);
            nf[i] = f[i] + dt * (-.1 * f[i] + (1 - f[i]) * ex - f[i] * inh) / 2;
            nq[i] = q[i] + dt * (f[i] - q[i]);
            double rr = mu == Mutation.R_UNRECTIFIED ? r : plus(r);
            double self = mu == Mutation.S_SELF_EXCITATION_UNTHRESHOLDED ? s[i] : plus(s[i] - .5);
            ns[i] = s[i] + dt * (-.1 * s[i] + (1 - s[i]) * (rr * f[i] + self) - 20 * s[i] * (sumSup - plus(s[i] - mp.competitionFloor())));
            nt[i] = t[i] + dt * (-.5 * t[i] + (1 - t[i]) * 100 * plus(s[i] - .5));
            nd[i] = d[i] + dt * (-d[i] + plus(t[i]) - p[i]);
            np[i] = p[i] + dt * plus(d[i]) * g;
        }
        double lambda = mu == Mutation.A_DECAY_ONE ? 1 : mp.rateDecay();
        double na = a + dt * 3 * (-lambda * a + g * vel);
        double nb = b + dt * 1 * (-lambda * b + g * vel);
        double ng = g + dt * (-g + vm);
        double nr = r + dt * (-r + vm + 10 * (b - a));
        System.arraycopy(nf, 0, f, 0, n);
        System.arraycopy(nq, 0, q, 0, n);
        System.arraycopy(ns, 0, s, 0, n);
        System.arraycopy(nt, 0, t, 0, n);
        System.arraycopy(nd, 0, d, 0, n);
        System.arraycopy(np, 0, p, 0, n);
        a = na; b = nb; g = ng; r = nr;
    }
}
