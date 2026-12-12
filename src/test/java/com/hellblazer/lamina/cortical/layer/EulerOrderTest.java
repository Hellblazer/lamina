// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import org.junit.jupiter.api.Test;

import java.util.function.DoubleUnaryOperator;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Observed order of the kit's step (lamina-5pd). The kit integrates by simultaneous explicit Euler (RDR-093 OR-4), which is first
 * order: the error at a fixed time falls in proportion to dt. A dt against dt/2 comparison shows a readout is stable; this test fits
 * the slope of log error on log dt over five step sizes, through the production {@link Layer23} step and {@code Kernels.shuntRate}.
 *
 * <p>Two problems with different time scales, since one problem can show the right slope by cancellation:
 * <ul>
 *   <li>A, a manufactured solution: x(t) = 0.4 + 0.15 sin t with inhibition Q(t) = 0.3 + 0.2 cos 3t, and the drive P(t) solved from
 *   the shunting form so that x(t) is its exact solution. The test compares against x(T) itself.</li>
 *   <li>B, a fast population under a slow drive: time scale 0.05, P(t) = 2 + sin 5t, Q = 0.5, x(0) = 0. The reference is an FP64
 *   classical Runge-Kutta run at 2^16 steps, whose error is far below the FP32 runs'.</li>
 * </ul>
 * Inputs are written at the start of each step, as the circuits' protocols do, so the input sampling is part of the first-order
 * error. Every step size keeps dt (decay + e P + Q) / timeScale under 1, the bound under which an Euler step stays inside
 * [-floor, ceiling].
 *
 * <p>Measured 2026-12-12. A: 8.49e-4, 4.15e-4, 2.05e-4, 1.02e-4, 5.08e-5 at N = 64 to 1,024. B: 4.49e-4, 2.24e-4, 1.12e-4,
 * 5.59e-5, 2.79e-5 at N = 128 to 2,048 (the reference agrees with a 2^17-step run to 3e-16). Past the floor, A's error is smallest
 * near N = 65,536 (2.7e-7) and grows to 1.2e-5 at N = 2^20: in FP32 a finer step than that makes an Euler run worse.
 *
 * <p>Limit for refinement checks: on this run FP32 Euler's error is least near dt = 4/65,536 (about 6.1e-5 model units). The
 * production steps (2^-8 to .0025) sit well above it. A dt/2 refinement check that goes below that floor measures round-off, not
 * convergence. The floor moves with the run's length and its rates, so a check that refines far below the production step should
 * measure its own floor first.
 */
class EulerOrderTest {

    // Problem A constants: engineering: a smooth test problem, not a circuit
    static final float A_DECAY = 1f, A_CEILING = 1f, A_FLOOR = 0.5f, A_SCALE = 1f, A_E = 1f;
    static final double A_T = 4.0;

    static double xA(double t) { return 0.4 + 0.15 * Math.sin(t); }

    static double dxA(double t) { return 0.15 * Math.cos(t); }

    static double qA(double t) { return 0.3 + 0.2 * Math.cos(3 * t); }

    /** The drive that makes x(t) exact: solve timeScale x' = -A x + (B - e x) P - (x + C) Q for P. */
    static double pA(double t) {
        double x = xA(t);
        return (A_SCALE * dxA(t) + A_DECAY * x + (x + A_FLOOR) * qA(t)) / (A_CEILING - A_E * x);
    }

    // Problem B constants: engineering: a smooth test problem, not a circuit
    static final float B_DECAY = 1f, B_CEILING = 1f, B_FLOOR = 0f, B_SCALE = 0.05f, B_E = 1f;
    static final double B_T = 1.0;

    static double pB(double t) { return 2 + Math.sin(5 * t); }

    static double qB(double t) { return 0.5; }

    /** Steps the production layer N times over [0, T] in FP32 and returns x(T). */
    static double runLayer(Shunt shunt, DoubleUnaryOperator p, DoubleUnaryOperator q, double x0, double t, int n) {
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[1];
        table[Source.INPUT] = new float[2];
        table[Source.SCRATCH] = new float[1];
        table[Source.OTHER_CUR] = new float[1];
        table[Source.OTHER_SCRATCH] = new float[1];
        float[] next = new float[1];
        Layer layer = new Layer23(0, 1, shunt, new Term[] {new Linear(1f, Source.input(0))},
                                  new Term[] {new Linear(1f, Source.input(1))}, new Habituated[0], RateGate.none(Source.cur(0)));
        float dt = (float) (t / n);
        table[Source.CUR][0] = (float) x0;
        for (int s = 0; s < n; s++) {
            double ts = s * (t / n);
            table[Source.INPUT][0] = (float) p.applyAsDouble(ts);
            table[Source.INPUT][1] = (float) q.applyAsDouble(ts);
            layer.step(table, next, 1, dt);
            float[] swap = table[Source.CUR];
            table[Source.CUR] = next;
            next = swap;
        }
        return table[Source.CUR][0];
    }

    /** The same equation in FP64 by classical Runge-Kutta, for the reference. */
    static double rk4(Shunt sh, DoubleUnaryOperator p, DoubleUnaryOperator q, double x0, double t, int n) {
        double h = t / n, x = x0;
        for (int s = 0; s < n; s++) {
            double ts = s * h;
            double k1 = f(sh, x, p, q, ts);
            double k2 = f(sh, x + h / 2 * k1, p, q, ts + h / 2);
            double k3 = f(sh, x + h / 2 * k2, p, q, ts + h / 2);
            double k4 = f(sh, x + h * k3, p, q, ts + h);
            x += h / 6 * (k1 + 2 * k2 + 2 * k3 + k4);
        }
        return x;
    }

    static double f(Shunt sh, double x, DoubleUnaryOperator p, DoubleUnaryOperator q, double t) {
        double pp = p.applyAsDouble(t), qq = q.applyAsDouble(t);
        return (-sh.decay() * x + (sh.ceiling() - sh.e() * x) * pp - (x + sh.floor()) * qq) / sh.timeScale();
    }

    /** Least-squares slope of log error on log dt. */
    static double slope(double[] dts, double[] errs) {
        int m = dts.length;
        double sx = 0, sy = 0, sxx = 0, sxy = 0;
        for (int i = 0; i < m; i++) {
            double lx = Math.log(dts[i]), ly = Math.log(errs[i]);
            sx += lx;
            sy += ly;
            sxx += lx * lx;
            sxy += lx * ly;
        }
        return (m * sxy - sx * sy) / (m * sxx - sx * sx);
    }

    static String table(int[] ns, double[] errs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ns.length; i++) sb.append(String.format(" N=%d err=%.3e", ns[i], errs[i]));
        return sb.toString();
    }

    @Test
    void manufacturedSolutionConvergesAtFirstOrder() {
        Shunt sh = new Shunt(A_DECAY, A_CEILING, A_FLOOR, A_SCALE, A_E);
        int[] ns = {64, 128, 256, 512, 1024};
        double[] dts = new double[ns.length], errs = new double[ns.length];
        double exact = xA(A_T);
        for (int i = 0; i < ns.length; i++) {
            dts[i] = A_T / ns[i];
            errs[i] = Math.abs(runLayer(sh, EulerOrderTest::pA, EulerOrderTest::qA, xA(0), A_T, ns[i]) - exact);
        }
        double s = slope(dts, errs);
        assertTrue(Math.abs(s - 1) < 0.1, "problem A observed order " + s + table(ns, errs));
    }

    @Test
    void fastPopulationConvergesAtFirstOrderAgainstAnFp64Reference() {
        Shunt sh = new Shunt(B_DECAY, B_CEILING, B_FLOOR, B_SCALE, B_E);
        double ref = rk4(sh, EulerOrderTest::pB, EulerOrderTest::qB, 0, B_T, 1 << 16);
        int[] ns = {128, 256, 512, 1024, 2048};
        double[] dts = new double[ns.length], errs = new double[ns.length];
        for (int i = 0; i < ns.length; i++) {
            dts[i] = B_T / ns[i];
            errs[i] = Math.abs(runLayer(sh, EulerOrderTest::pB, EulerOrderTest::qB, 0, B_T, ns[i]) - ref);
        }
        double s = slope(dts, errs);
        assertTrue(Math.abs(s - 1) < 0.1, "problem B observed order " + s + table(ns, errs));
    }

    /**
     * The FP32 round-off floor. Euler's truncation error keeps falling with dt, but FP32 rounding adds about one unit in the last
     * place per step, so at very fine steps the error stops following the first-order line. Far enough down, the measured error is
     * well above what the coarse slope predicts, so a plateau at fine steps is round-off, not a convergence failure.
     */
    @Test
    void fp32HasARoundOffFloorBelowTheFirstOrderLine() {
        Shunt sh = new Shunt(A_DECAY, A_CEILING, A_FLOOR, A_SCALE, A_E);
        double exact = xA(A_T);
        int coarse = 256, fine = 1 << 20;
        double eCoarse = Math.abs(runLayer(sh, EulerOrderTest::pA, EulerOrderTest::qA, xA(0), A_T, coarse) - exact);
        double eFine = Math.abs(runLayer(sh, EulerOrderTest::pA, EulerOrderTest::qA, xA(0), A_T, fine) - exact);
        double predicted = eCoarse * coarse / fine;
        assertTrue(eFine > 10 * predicted, "at N=" + fine + " the error " + eFine + " should sit well above the first-order prediction "
                                           + predicted + " (coarse N=" + coarse + " error " + eCoarse + ")");
    }
}
