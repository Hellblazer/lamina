// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hellblazer.lamina.cortical.laminart.Rdr098Modal.Modal;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Linear;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import org.junit.jupiter.api.Test;

/**
 * Fast tests of {@link Rdr098Modal}, the modal stepper behind RDR-098's synthetic stability controls: the seeded basis is
 * orthonormal and is the one the small-system tests draw, the modal step agrees with the dense {@link Linear} step (state
 * and rate, step by step), the check gives the same result on both, and the controls' systems start where the RDR says
 * (slowest stable mode at largest rate 1e-7, unstable mode at 1e-12). The 2000-variable controls are
 * {@link Rdr098StabilityControlsTest}'s.
 */
class Rdr098ModalTest {

    static final double DT = .1;
    static final int N = 20;

    @Test
    void theBasisFromSeed98100IsOrthonormalAndRepeatable() {
        double[][] q = Rdr098Modal.orthonormal(N, 98100);
        assertTrue(Rdr098Modal.orthonormalityError(q) < 1e-13, "Q^T Q = I");
        double[][] again = Rdr098Modal.orthonormal(N, 98100);
        for (int i = 0; i < N; i++) assertArrayEquals(q[i], again[i], 0, "same seed, same basis, to the bit");
        double[][] other = Rdr098Modal.orthonormal(N, 98101);
        assertTrue(Math.abs(q[0][0] - other[0][0]) > 1e-3, "another seed, another basis");
        // the same directions as the small-system tests draw (they run Gram-Schmidt once; this runs it twice)
        double[][] small = Rdr098StabilityTest.orthonormal(N, 98100);
        for (int i = 0; i < N; i++) assertArrayEquals(small[i], q[i], 1e-10);
    }

    @Test
    void theBasisStaysOrthonormalAtAMediumSize() {
        assertTrue(Rdr098Modal.orthonormalityError(Rdr098Modal.orthonormal(200, 98100)) < 1e-12);
    }

    @Test
    void theControlsSystemsStartWhereTheRdrSays() {
        double[][] q = Rdr098Modal.orthonormal(N, 98100);
        for (double e : new double[] {0, 230}) {
            double[] lambda = Rdr098Modal.rates(N, e);
            assertEquals(-1. / 400, lambda[0], 0, "the slowest stable mode, time constant 400");
            int unstable = 0;
            for (int k = 1; k < N; k++) {
                if (lambda[k] > 0) {
                    unstable++;
                    assertEquals(1 / e, lambda[k], 0, "the unstable mode, e-fold time " + e);
                } else {
                    assertTrue(lambda[k] < -1. / 300 * (1 - 1e-12) && lambda[k] > -1. / 2 * (1 + 1e-12), "stable and faster than 400: " + lambda[k]);
                }
            }
            assertEquals(e > 0 ? 1 : 0, unstable);
            var sys = Rdr098Modal.system(q, e, true);
            // the saddle's unstable mode adds up to 1e-12 / e-fold to a rate of 1e-7
            assertEquals(1e-7, sys.exactRate(), 1e-7 * (e > 0 ? 1e-6 : 1e-9), "the drift case: largest rate 1e-7");
            double[] c = sys.coefficients();
            double largest = 0;
            for (int i = 0; i < N; i++) largest = Math.max(largest, Math.abs(q[i][1] * c[1]));
            assertEquals(e > 0 ? 1e-12 : 0, largest, 1e-12 * 1e-9, "the unstable mode's largest entry");
            for (int k = 2; k < N; k++) assertEquals(0, c[k], 0, "no other mode is excited");
        }
    }

    @Test
    void theModalStepIsTheDenseEulerStepToRounding() {
        double[][] q = Rdr098Modal.orthonormal(N, 98100);
        double[] lambda = Rdr098Modal.rates(N, 230);
        var modal = new Modal(q, lambda, mixed(), true, true);
        var dense = Linear.of(Rdr098Modal.dense(q, lambda), new double[N], modal.get());
        for (int step = 0; step < 400; step++) {
            double rm = modal.step(DT), rd = dense.step(DT);
            assertEquals(rd, rm, Math.abs(rd) * 1e-9 + 1e-18, "the rate before step " + step);
        }
        assertArrayEquals(dense.get(), modal.get(), 1e-13, "the state after 400 steps");
        // set then get returns what was set, to rounding
        double[] v = new double[N];
        for (int i = 0; i < N; i++) v[i] = Math.sin(i + 1) * 1e-4;
        modal.set(v);
        assertArrayEquals(v, modal.get(), 1e-18);
    }

    @Test
    void theRateIsExactOnTheFirstStepAfterACopyOrAWriteAndNaNAfterwardsUnlessAskedForEveryStep() {
        double[][] q = Rdr098Modal.orthonormal(N, 98100);
        double[] lambda = Rdr098Modal.rates(N, 0);
        var lazy = new Modal(q, lambda, mixed(), false, true);
        double exact = lazy.exactRate();
        assertTrue(exact > 0);
        assertEquals(exact, lazy.step(DT), 0, "fresh: exact");
        assertTrue(Double.isNaN(lazy.step(DT)), "a rate nobody computed is NaN, never a stale or guessed number");
        var cp = lazy.copy();
        assertEquals(cp.get().length, N);
        assertEquals(((Modal) cp).exactRate(), cp.step(DT), 0, "a copy's first step is exact again");
        assertTrue(Double.isNaN(cp.step(DT)));
        cp.set(cp.get());
        assertFalse(Double.isNaN(cp.step(DT)), "a write makes the next step exact");
        var every = new Modal(q, lambda, mixed(), true, true);
        for (int i = 0; i < 5; i++) assertFalse(Double.isNaN(every.step(DT)));
        // a copy never shares state with its original
        double[] before = lazy.get();
        var other = lazy.copy();
        for (int i = 0; i < 50; i++) other.step(DT);
        assertArrayEquals(before, lazy.get(), 0);
    }

    @Test
    void theCheckGivesTheSameResultOnTheModalAndTheDenseSystem() {
        double[][] q = Rdr098Modal.orthonormal(N, 98100);
        for (double e : new double[] {0, 230, 60}) {
            double[] lambda = Rdr098Modal.rates(N, e);
            var modal = Rdr098Modal.system(q, e, false);
            var dense = Linear.of(Rdr098Modal.dense(q, lambda), new double[N], modal.get());
            var a = Rdr098Stability.check(modal, 300, DT);
            var b = Rdr098Stability.check(dense, 300, DT);
            String what = "e-fold " + e + "\n" + a + "\n" + b;
            assertEquals(b.verdict(), a.verdict(), what);
            assertEquals(b.reason(), a.reason(), what);
            assertEquals(b.d1Start(), a.d1Start(), 0, "the same draw: " + what);
            assertEquals(b.d2Start(), a.d2Start(), 0, what);
            assertEquals(b.d1End(), a.d1End(), b.d1End() * 1e-8, what);
            assertEquals(b.d2End(), a.d2End(), b.d2End() * 1e-8, what);
            assertEquals(b.rStart(), a.rStart(), b.rStart() * 1e-8, what);
            assertEquals(b.rEnd(), a.rEnd(), b.rEnd() * 1e-8 + 1e-18, what);
            assertEquals(b.dropped1(), a.dropped1(), 0);
        }
    }

    @Test
    void aSmallDriftCaseReadsStableAndASmallSaddleUnstableOnTheModalSystem() {
        double[][] q = Rdr098Modal.orthonormal(N, 98100);
        var drift = Rdr098Stability.check(Rdr098Modal.system(q, 0, false), 3000, DT);
        assertEquals(Verdict.STABLE, drift.verdict(), drift.toString());
        assertEquals(1e-7, drift.rStart(), 1e-7 * 1e-9);
        var saddle = Rdr098Stability.check(Rdr098Modal.system(q, 230, false), 3000, DT);
        assertEquals(Verdict.UNSTABLE, saddle.verdict(), saddle.toString());
    }

    /** A state with weight on every mode, signs mixed. */
    private static double[] mixed() {
        double[] c = new double[N];
        for (int k = 0; k < N; k++) c[k] = (k % 2 == 0 ? 1 : -1) * 1e-5 / (1 + k);
        return c;
    }
}
