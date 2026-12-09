// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Copy;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Linear;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Mirror;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Stepper;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * RDR-098 Phase 0 step 1, the fast tests of {@link Rdr098Stability}: the verdict rule at its boundaries (pure and on
 * linear systems that land just inside and just outside 0.1, 10 and the 1e-12 rate floor), the d(0) = 0 guard,
 * determinism, a small drift case and a small saddle, and the perturbation on the copy (symmetric and antisymmetric
 * exactly, largest entry, bounds, mirror pairs dropped together, only m, z and s touched). The long controls are the
 * controls bead's.
 */
class Rdr098StabilityTest {

    static final double DT = .1;
    static final double T = 3000;
    static final long N = Math.round(T / DT);

    // ---------------------------------------------------------------- the rule on measured values

    @Test
    void theRuleAtItsBoundaries() {
        // growth: at least 10 times is unstable, just under is not; either of the two perturbations decides
        assertEquals(Verdict.UNSTABLE, v(1, 10, 1, .01, 1e-9, 1e-9), "exactly 10 times");
        assertEquals(Verdict.UNDECIDED, v(1, 9.99, 1, .01, 1e-9, 1e-9), "just under 10 times");
        assertEquals(Verdict.UNSTABLE, v(1, .01, 1, 10.01, 1e-9, 1e-9), "the second perturbation alone");
        // decay: at most 0.1 is stable, just over is not; both must decay
        assertEquals(Verdict.STABLE, v(1, .1, 1, .1, 1e-9, 1e-9), "exactly 0.1");
        assertEquals(Verdict.UNDECIDED, v(1, .1001, 1, .01, 1e-9, 1e-9), "d1 just over 0.1");
        assertEquals(Verdict.UNDECIDED, v(1, .01, 1, .1001, 1e-9, 1e-9), "d2 just over 0.1");
        assertEquals(Verdict.STABLE, v(1, .0999, 1, .0999, 1e-9, 1e-9), "just under 0.1");
        // unstable is checked first: one growing and one decaying is unstable, not undecided
        assertEquals(Verdict.UNSTABLE, v(1, .01, 1, 11, 1e-9, 1e-9));
        // the rate rule: above the floor and at least 10 times the start is unstable
        assertEquals(Verdict.UNSTABLE, v(1, .01, 1, .01, 1e-9, 1.001e-8), "rate just over 10 times");
        assertEquals(Verdict.UNDECIDED, v(1, .01, 1, .01, 1e-9, .999e-8), "rate just under 10 times, and above r(0)");
        assertEquals(Verdict.UNDECIDED, v(1, .01, 1, .01, 1e-14, 9.8e-13), "10 times but under the 1e-12 floor");
        assertEquals(Verdict.UNDECIDED, v(1, .01, 1, .01, 1e-14, 1e-12), "at the floor is not above it");
        assertEquals(Verdict.UNSTABLE, v(1, .01, 1, .01, 1e-14, 1.02e-12), "just over the floor");
        // stable needs the rate no larger than at the start
        assertEquals(Verdict.STABLE, v(1, .01, 1, .01, 1e-9, 1e-9), "rate equal");
        assertEquals(Verdict.UNDECIDED, v(1, .01, 1, .01, 1e-9, 1.001e-9), "rate a little larger");
        assertEquals(Verdict.STABLE, v(1, .01, 1, .01, 0, 0), "a state at rest stays at rest");
        assertEquals(Verdict.UNDECIDED, v(1, .01, 1, .01, 0, 1e-13), "from rest to a rate under the floor");
        assertEquals(Verdict.UNSTABLE, v(1, .01, 1, .01, 0, 2e-12), "from rest to a rate over the floor");
    }

    @Test
    void noPerturbationAppliedAndNotANumberAreUndecided() {
        var j = Rdr098Stability.judge(0, 0, 1, .01, 1e-9, 1e-9);
        assertEquals(Verdict.UNDECIDED, j.verdict());
        assertEquals("no perturbation applied", j.reason());
        assertEquals(Verdict.UNDECIDED, v(1, .01, 0, 0, 1e-9, 1e-9), "d2(0) = 0 as well");
        assertEquals(Verdict.UNDECIDED, v(0, 5, 1, .01, 1e-9, 1e-9), "d(0) = 0 never reads unstable by 0 >= 0");
        assertEquals(Verdict.UNDECIDED, v(1, Double.NaN, 1, .01, 1e-9, 1e-9));
        assertEquals(Verdict.UNDECIDED, v(1, .01, 1, .01, 1e-9, Double.NaN));
        assertEquals(Verdict.UNSTABLE, v(1, Double.POSITIVE_INFINITY, 1, .01, 1e-9, 1e-9), "growth past the range is growth");
    }

    private static Verdict v(double d10, double d1T, double d20, double d2T, double r0, double rT) {
        return Rdr098Stability.judge(d10, d1T, d20, d2T, r0, rT).verdict();
    }

    // ---------------------------------------------------------------- the check on linear systems

    /** x' = lambda x with lambda chosen so that explicit Euler at DT multiplies x by {@code factor} over N steps. */
    static double lambda(double factor) { return (Math.pow(factor, 1.0 / N) - 1) / DT; }

    /** One variable at its fixed point 0, growing or decaying by {@code factor} over the run's 3000 units. */
    static Linear scalar(double factor) {
        return Linear.of(new double[][] {{lambda(factor)}}, new double[] {0}, new double[] {0});
    }

    @Test
    void decayAndGrowthLandJustInsideAndOutside() {
        assertEquals(Verdict.STABLE, check(scalar(.0999)).verdict(), "decays to just under 0.1");
        assertEquals(Verdict.UNDECIDED, check(scalar(.1001)).verdict(), "decays to just over 0.1");
        assertEquals(Verdict.UNDECIDED, check(scalar(9.99)).verdict(), "grows to just under 10");
        assertEquals(Verdict.UNSTABLE, check(scalar(10.01)).verdict(), "grows to just over 10");
        // the measured values are the run's, to the rounding of 30000 Euler steps
        var r = check(scalar(.0999));
        assertEquals(1e-6, r.d1Start(), 0);
        assertEquals(1e-6, r.d2Start(), 0);
        assertEquals(.0999e-6, r.d1End(), 1e-6 * 1e-9);
        assertEquals(.0999e-6, r.d2End(), 1e-6 * 1e-9);
        assertEquals(0, r.rStart(), 0);
        assertEquals(0, r.rEnd(), 0);
        assertEquals(T, r.time(), 0);
        assertEquals(0, r.dropped1(), 0);
        assertEquals(0, r.dropped2(), 0);
    }

    /**
     * Two variables that are mirror partners, A = [[-a, b], [b, -a]]: P1 (symmetric) follows the eigenvalue -a + b and P2
     * (antisymmetric) follows -a - b, so each of d1 and d2 is decided by its own mode.
     */
    static Linear pair(double symmetricFactor, double antisymmetricFactor) {
        double ls = lambda(symmetricFactor), la = lambda(antisymmetricFactor);
        double a = -(ls + la) / 2, b = (ls - la) / 2;
        return new Linear(new double[][] {{-a, b}, {b, -a}}, new double[] {0, 0}, new double[] {0, 0}, 2, null, null, new int[] {1, 0});
    }

    @Test
    void eachPerturbationIsDecidedByItsOwnMode() {
        var both = check(pair(.05, .05));
        assertEquals(Verdict.STABLE, both.verdict());
        assertEquals(.05e-6, both.d1End(), 1e-6 * 1e-9);
        assertEquals(.05e-6, both.d2End(), 1e-6 * 1e-9);
        var p2Grows = check(pair(.05, 20));
        assertEquals(Verdict.UNSTABLE, p2Grows.verdict());
        assertEquals("d2 grew 10 times", p2Grows.reason());
        assertEquals(.05e-6, p2Grows.d1End(), 1e-6 * 1e-9, "P1 does not feel P2's mode");
        assertEquals(20e-6, p2Grows.d2End(), 1e-6 * 1e-8);
        var p1Grows = check(pair(20, .05));
        assertEquals(Verdict.UNSTABLE, p1Grows.verdict());
        assertEquals("d1 grew 10 times", p1Grows.reason());
        assertEquals(20e-6, p1Grows.d1End(), 1e-6 * 1e-8);
        assertEquals(.05e-6, p1Grows.d2End(), 1e-6 * 1e-9);
        assertEquals(Verdict.UNDECIDED, check(pair(.05, .5)).verdict(), "one decays, the other only halves");
    }

    /**
     * Variable 0 is perturbable and decays; variable 1 is not perturbable (as the copy's LGN arrays are not) and
     * leaves its fixed point by {@code factor} over the run, starting at largest rate {@code r0}. Only C0's rate moves.
     */
    static Linear rateCase(double factor, double r0) {
        double l1 = lambda(factor);
        return new Linear(new double[][] {{lambda(.01), 0}, {0, l1}}, new double[] {0, 0}, new double[] {0, r0 / Math.abs(l1)}, 1, null, null, null);
    }

    @Test
    void theRateRuleOnItsOwn() {
        var under = check(rateCase(9.98, 1e-9));
        assertEquals(Verdict.UNDECIDED, under.verdict(), "rate 9.98 times, above the floor");
        assertEquals(1e-9, under.rStart(), 1e-9 * 1e-9);
        assertEquals(9.98e-9, under.rEnd(), 9.98e-9 * 1e-8);
        assertTrue(under.d1End() < .1 * under.d1Start(), "the perturbed variable decays, so only the rate rule speaks");
        var over = check(rateCase(10.02, 1e-9));
        assertEquals(Verdict.UNSTABLE, over.verdict());
        assertEquals("C0 rate grew 10 times", over.reason());
        assertEquals(Verdict.UNDECIDED, check(rateCase(98, 1e-14)).verdict(), "10 times but 9.8e-13, under the floor");
        assertEquals(Verdict.UNSTABLE, check(rateCase(102, 1e-14)).verdict(), "1.02e-12, over the floor");
        assertEquals(Verdict.STABLE, check(rateCase(.999, 1e-9)).verdict(), "C0 slows");
        assertEquals(Verdict.UNDECIDED, check(rateCase(1.001, 1e-9)).verdict(), "C0 speeds up a little");
    }

    @Test
    void noPerturbationAppliedReadsUndecidedNeverStable() {
        // the variable sits on both of its bounds, so any entry of either sign would cross one
        double[] at = {0};
        var pinned = scalar(.001).withBounds(at, at);
        var r = check(pinned);
        assertEquals(Verdict.UNDECIDED, r.verdict());
        assertEquals("no perturbation applied", r.reason());
        assertEquals(0, r.d1Start(), 0);
        assertEquals(0, r.d2Start(), 0);
        assertEquals(1, r.dropped1(), 0);
        assertEquals(1, r.dropped2(), 0);
        assertEquals(Verdict.STABLE, check(scalar(.001)).verdict(), "unbounded, the same system reads stable: the guard is what withholds");
    }

    @Test
    void theContinuationLengthIsAParameter() {
        var s = scalar(.5); // halves over 3000 units
        var r = Rdr098Stability.check(s, 1500, DT);
        assertEquals(1500, r.time(), 0);
        assertEquals(Math.sqrt(.5) * 1e-6, r.d1End(), 1e-6 * 1e-9);
        assertEquals(Verdict.UNDECIDED, r.verdict());
        var longer = Rdr098Stability.check(s, 10000, DT);
        assertEquals(10000, longer.time(), 0);
        assertEquals(Math.pow(.5, 10000 / 3000.0) * 1e-6, longer.d1End(), 1e-6 * 1e-8);
        assertEquals(Verdict.STABLE, longer.verdict(), "0.5^3.33 = 0.099");
        assertThrows(IllegalArgumentException.class, () -> Rdr098Stability.check(s, 0, DT));
        assertThrows(IllegalArgumentException.class, () -> Rdr098Stability.check(s, 10, 0));
        assertEquals(Rdr098Stability.RUN_DT, (double) LaminartGateRuns.DT, 0);
        assertEquals(3000, Rdr098Stability.DEFAULT_TIME, 0);
    }

    @Test
    void aSavedStateIsContinuedAtTheRunsDtOnlyWhenItsRecordSaysItWasMadeAtThatDtWithNoHalving() {
        double dt = LaminartGateRuns.DT;
        assertEquals(dt, Rdr098Stability.continuationDt(dt, 0), 0);
        assertThrows(IllegalStateException.class, () -> Rdr098Stability.continuationDt(dt, 1), "a stiffness halving shortened the run's step");
        assertThrows(IllegalStateException.class, () -> Rdr098Stability.continuationDt(dt / 2, 0), "another dt");
        assertEquals(dt, Rdr098Stability.continuationDt(.100000001, 0), 0, "Step 0 writes the float step to nine digits");
        assertThrows(IllegalStateException.class, () -> Rdr098Stability.continuationDt(.1001, 0), "another dt");
        // the committed records the loading paths read: RDR-097's FIG4 rest runs of the controls, and Step 0's Figs 4 and 5
        for (String setting : new String[] {"p2-symw", "p0-step1-v21-0"}) {
            var rec = Rdr097Record.read(Rdr097Record.record(Rdr097Runner.ROOT, setting, "FIG4", .02, Rdr097Starts.Start.REST));
            assertEquals(dt, Rdr098Stability.continuationDt(rec.dt(), rec.halvings()), 0, setting);
        }
        for (String name : new String[] {"FIG4", "FIG5"}) {
            var run = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim(name), Rdr096Step0.DEFAULT_PAD);
            var sum = Rdr096Step0.readSummary(run.record(Path.of("docs/laminart/rdr-096/step0")));
            assertEquals(dt, Rdr098Stability.continuationDt(sum.dt(), sum.halvings()), 0, name);
        }
    }

    @Test
    void theCheckUsesTheDeclaredSeedsAndAmplitude() {
        assertEquals(98000, Rdr098Stability.SEED_P1);
        assertEquals(98001, Rdr098Stability.SEED_P2);
        var sys = rotated(new double[] {-.01, -.02, -.03, -.04}, 5, new double[4]);
        var r = check(sys);
        var rng1 = new Random(98000);
        double[] raw = new double[4];
        double mx = 0;
        for (int i = 0; i < 4; i++) {
            raw[i] = 2 * rng1.nextDouble() - 1;
            mx = Math.max(mx, Math.abs(raw[i]));
        }
        var p1 = Rdr098Stability.draw(sys, 98000, Mirror.NONE);
        for (int i = 0; i < 4; i++) assertEquals(raw[i] / mx * 1e-6, p1.delta()[i], 0, "uniform, scaled to a largest entry of 1e-6");
        assertEquals(1e-6, r.d1Start(), 0);
        assertEquals(1e-6, r.d2Start(), 0);
        assertNotEquals(p1.delta()[0], Rdr098Stability.draw(sys, 98001, Mirror.NONE).delta()[0], "P2 is another draw");
    }

    // ---------------------------------------------------------------- determinism, drift and a saddle

    /** A = Q diag(lambda) Q^T over a seeded random orthonormal Q; x* = 0 and x0 = start. */
    static Linear rotated(double[] lambda, long seed, double[] start) {
        int n = lambda.length;
        double[][] q = orthonormal(n, seed);
        double[][] a = new double[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            double s = 0;
            for (int k = 0; k < n; k++) s += q[i][k] * lambda[k] * q[j][k];
            a[i][j] = s;
        }
        return Linear.of(a, new double[n], start);
    }

    /** Columns are orthonormal (Gram-Schmidt on seeded Gaussians). */
    static double[][] orthonormal(int n, long seed) {
        var rng = new Random(seed);
        double[][] cols = new double[n][n];
        for (int c = 0; c < n; c++) {
            double[] v = new double[n];
            for (int i = 0; i < n; i++) v[i] = rng.nextGaussian();
            for (int p = 0; p < c; p++) {
                double dot = 0;
                for (int i = 0; i < n; i++) dot += v[i] * cols[p][i];
                for (int i = 0; i < n; i++) v[i] -= dot * cols[p][i];
            }
            double norm = 0;
            for (double x : v) norm += x * x;
            norm = Math.sqrt(norm);
            for (int i = 0; i < n; i++) cols[c][i] = v[i] / norm;
        }
        double[][] q = new double[n][n]; // q[i][c]
        for (int c = 0; c < n; c++) for (int i = 0; i < n; i++) q[i][c] = cols[c][i];
        return q;
    }

    @Test
    void twoCallsOnOneEndStateGiveIdenticalResults() {
        var sys = rotated(new double[] {-1. / 400, -1. / 100, -1. / 30, 1. / 900, -1. / 10}, 11, new double[] {3e-5, -2e-5, 1e-5, 0, 4e-5});
        double[] before = sys.state();
        var a = check(sys);
        var b = check(sys);
        assertEquals(a, b, "verdict, d1, d2, r and the dropped shares, to the bit");
        assertArrayEquals(before, sys.state(), 0, "the end state is never stepped or written");
    }

    @Test
    void aSlowDriftAtTimeConstant400ReadsStable() {
        // every mode stable, the slowest 400; the state is the slowest mode at the amplitude that makes its rate 1e-7
        var q = orthonormal(6, 98100);
        double[] lambda = {-1. / 400, -1. / 90, -1. / 60, -1. / 30, -1. / 15, -1. / 5};
        double peak = 0; // the largest rate is |lambda| times the mode's largest component
        for (int i = 0; i < 6; i++) peak = Math.max(peak, Math.abs(q[i][0]));
        double amp = 1e-7 * 400 / peak;
        double[] start = new double[6];
        for (int i = 0; i < 6; i++) start[i] = amp * q[i][0];
        var r = check(rotated(lambda, 98100, start));
        assertEquals(1e-7, r.rStart(), 1e-7 * 1e-9);
        assertEquals(Verdict.STABLE, r.verdict(), r.toString());
        assertTrue(r.rEnd() < r.rStart());
    }

    @Test
    void aSaddleWithEFoldTime230ReadsUnstable() {
        var q = orthonormal(6, 98100);
        double[] lambda = {-1. / 400, -1. / 90, -1. / 60, -1. / 30, -1. / 15, 1. / 230};
        double[] start = new double[6];
        double peak = 0, peakU = 0;
        for (int i = 0; i < 6; i++) {
            peak = Math.max(peak, Math.abs(q[i][0]));
            peakU = Math.max(peakU, Math.abs(q[i][5]));
        }
        // the slow mode at the amplitude that makes its rate 1e-7, the unstable mode at 1e-12
        for (int i = 0; i < 6; i++) start[i] = 1e-7 * 400 / peak * q[i][0] + 1e-12 / peakU * q[i][5];
        var r = check(rotated(lambda, 98100, start));
        assertEquals(Verdict.UNSTABLE, r.verdict(), r.toString());
        assertTrue(r.d1End() >= 10 * r.d1Start() || r.d2End() >= 10 * r.d2Start());
    }

    private static Rdr098Stability.Result check(Stepper s) { return Rdr098Stability.check(s, T, DT); }

    // ---------------------------------------------------------------- the perturbation on a 12-row lattice of the copy

    static final int ROWS = 12, COLS = 6;

    /** A row-symmetric stimulus: a vertical bar over rows 2 to 9. */
    static LaminartEquations blank() {
        var in = new double[ROWS * COLS];
        for (int i = 2; i <= 9; i++) in[i * COLS + 3] = .6;
        return new LaminartEquations(ROWS, COLS, in, 0, 5.5, 2.5, Bin.CENTRE, false, true, Params.PRINTED);
    }

    /** The lattice stepped 200 times, so that m, z and s are nonzero. */
    static Copy stepped() {
        var eq = blank();
        for (int i = 0; i < 200; i++) eq.step(DT);
        return new Copy(eq, Rdr098StabilityTest::blank, true);
    }

    static Copy atRest() { return new Copy(blank(), Rdr098StabilityTest::blank, true); }

    @Test
    void theMirrorPairingIsRow11MinusRow() {
        var s = atRest();
        int n = ROWS * COLS * LaminartEquations.K;
        assertEquals(6 * n, s.size(), "m, z, s of V1 and V2");
        for (int i = 0; i < s.size(); i++) {
            int j = s.mirror(i);
            assertNotEquals(i, j);
            assertEquals(i, s.mirror(j), "an involution");
            assertEquals(i / n, j / n, "same array");
            assertEquals(i % (ROWS * COLS) / COLS, ROWS - 1 - j % (ROWS * COLS) / COLS, "row r with row 11 - r");
            assertEquals(i % COLS, j % COLS, "same column");
        }
        assertThrows(IllegalArgumentException.class, () -> new Copy(new LaminartEquations(5, 7, new double[35], 0, 2, 3, Bin.CENTRE, false, true, Params.PRINTED),
                                                                    () -> null, true), "an odd number of rows has a row on the axis");
    }

    @Test
    void p1IsRowSymmetricAndP2RowAntisymmetricExactlyOnTheEntriesApplied() {
        for (var s : new Copy[] {stepped(), atRest()}) {
            var p1 = Rdr098Stability.draw(s, Rdr098Stability.SEED_P1, Mirror.SYMMETRIC);
            var p2 = Rdr098Stability.draw(s, Rdr098Stability.SEED_P2, Mirror.ANTISYMMETRIC);
            for (int i = 0; i < s.size(); i++) {
                int j = s.mirror(i);
                assertEquals(p1.delta()[i], p1.delta()[j], 0, "P1 row r equals row 11 - r");
                assertEquals(p2.delta()[i], -p2.delta()[j], 0, "P2 row r is the negative of row 11 - r");
            }
            for (var p : new Rdr098Stability.Perturbation[] {p1, p2}) {
                double largest = 0;
                for (double d : p.delta()) largest = Math.max(largest, Math.abs(d));
                assertTrue(largest <= 1e-6, "no entry above 1e-6");
                assertEquals(largest, p.largest(), 0);
                assertTrue(p.dropped() % 2 == 0, "pairs are dropped together");
                int zeros = 0;
                for (double d : p.delta()) if (d == 0) zeros++;
                assertEquals(p.dropped(), zeros, "dropped entries are the zero ones");
            }
        }
    }

    @Test
    void anEntryAndItsMirrorPartnerAreDroppedTogetherAtTheBounds() {
        // from rest m and s are 0: a negative entry would cross, z has room below to -0.5
        var s = atRest();
        int nk = ROWS * COLS * LaminartEquations.K;
        var p2 = Rdr098Stability.draw(s, Rdr098Stability.SEED_P2, Mirror.ANTISYMMETRIC);
        // every antisymmetric pair has one negative member, so every m and s pair (4 of the 6 arrays) is dropped, no z pair
        for (int a = 0; a < 6; a++) {
            boolean z = a % 3 == 1;
            for (int i = a * nk; i < (a + 1) * nk; i++) {
                if (z) assertNotEquals(0, p2.delta()[i], "z has room below");
                else assertEquals(0, p2.delta()[i], 0, "m and s at 0 take no negative entry, so the pair goes");
            }
        }
        assertEquals(4 * nk, p2.dropped());
        assertEquals(4 / 6.0, p2.droppedShare(), 1e-15);
        var p1 = Rdr098Stability.draw(s, Rdr098Stability.SEED_P1, Mirror.SYMMETRIC);
        for (int i = 0; i < s.size(); i++) {
            if (s.lower(i) == 0 && p1.delta()[i] != 0) assertTrue(p1.delta()[i] > 0);
        }
        assertTrue(p1.dropped() > 0 && p1.dropped() < 4 * nk, "about half of the m and s pairs, by sign");
        // no draw is above a bound or below one
        var cur = s.get();
        for (var p : new Rdr098Stability.Perturbation[] {p1, p2}) {
            for (int i = 0; i < s.size(); i++) {
                double x = cur[i] + p.delta()[i];
                assertTrue(x >= s.lower(i) && x <= s.upper(i));
            }
        }
        assertEquals(-LaminartEquations.PSI, s.lower(nk), 0);
        assertEquals(1, s.upper(nk), 0);
        assertEquals(Double.POSITIVE_INFINITY, s.upper(0), 0);
        assertEquals(Double.POSITIVE_INFINITY, s.upper(2 * nk), 0);
    }

    @Test
    void theLargestEntryAppliedIsAtMostOneMicroAndIsD0() {
        var s = atRest();
        var r = Rdr098Stability.check(s, 1, DT);
        for (var p : new double[] {r.d1Start(), r.d2Start()}) assertTrue(p > 0 && p <= 1e-6);
        // from rest P2 loses every m and s pair, and the largest raw entry is in m or s about two times in three
        assertEquals(Rdr098Stability.draw(s, Rdr098Stability.SEED_P1, Mirror.SYMMETRIC).largest(), r.d1Start(), 0);
        assertEquals(Rdr098Stability.draw(s, Rdr098Stability.SEED_P2, Mirror.ANTISYMMETRIC).largest(), r.d2Start(), 0);
        assertEquals(4 / 6.0, r.dropped2(), 1e-15);
        var st = stepped();
        var r2 = Rdr098Stability.check(st, 1, DT);
        assertTrue(r2.d1Start() <= 1e-6 && r2.d2Start() <= 1e-6);
        assertTrue(r2.dropped1() < 1 && r2.dropped2() < 1);
    }

    @Test
    void thePerturbationTouchesOnlyMZAndSAndRebuildsXYAndC() {
        var end = stepped();
        var eq = end.copy();
        var s = (Copy) eq;
        var p = Rdr098Stability.draw(end, Rdr098Stability.SEED_P1, Mirror.SYMMETRIC);
        var beforeState = ((Copy) end.copy());
        double[] lgnP = snap(s, "vPlus"), lgnM = snap(s, "vMinus");
        var v = s.get();
        for (int i = 0; i < v.length; i++) v[i] += p.delta()[i];
        double[] x1 = snap(s, "x1"), y1 = snap(s, "y1"), c1 = snap(s, "c1"), y2 = snap(s, "y2");
        s.set(v);
        assertArrayEquals(lgnP, snap(s, "vPlus"), 0, "LGN v+ is not perturbed");
        assertArrayEquals(lgnM, snap(s, "vMinus"), 0, "LGN v- is not perturbed");
        assertArrayEquals(snap(beforeState, "hF1"), snap(s, "hF1"), 0, "hF is not perturbed");
        assertArrayEquals(snap(beforeState, "hF2"), snap(s, "hF2"), 0, "hF is not perturbed");
        // m, z and s hold the entries added, exactly
        assertArrayEquals(v, s.get(), 0);
        int changed = 0;
        double[] was = end.get(), now = s.get();
        for (int i = 0; i < was.length; i++) if (was[i] != now[i]) changed++;
        assertTrue(changed > 0);
        // x, y and C were rebuilt from the new state: equal to a copy that loads the same arrays
        var ref = blank();
        ref.loadState(((Copy) end).equations());
        var refCopy = new Copy(ref, Rdr098StabilityTest::blank, true);
        refCopy.set(v);
        assertArrayEquals(snap(refCopy, "x1"), snap(s, "x1"), 0);
        assertArrayEquals(snap(refCopy, "y1"), snap(s, "y1"), 0);
        assertArrayEquals(snap(refCopy, "y2"), snap(s, "y2"), 0);
        assertArrayEquals(snap(refCopy, "c1"), snap(s, "c1"), 0);
        assertTrue(!java.util.Arrays.equals(x1, snap(s, "x1")) || !java.util.Arrays.equals(y1, snap(s, "y1")) || !java.util.Arrays.equals(y2, snap(s, "y2")),
                   "the equilibria followed the new state");
        assertArrayEquals(c1, snap(s, "c1"), 0, "C depends on the LGN alone");
    }

    private static double[] snap(Copy s, String what) {
        var eq = s.equations();
        return switch (what) {
            case "vPlus" -> eq.vPlus.clone();
            case "vMinus" -> eq.vMinus.clone();
            case "x1" -> eq.v1.x.clone();
            case "y1" -> eq.v1.y.clone();
            case "y2" -> eq.v2.y.clone();
            case "c1" -> eq.v1.c.clone();
            case "hF1" -> eq.v1.hF.clone();
            case "hF2" -> eq.v2.hF.clone();
            default -> throw new IllegalArgumentException(what);
        };
    }

    // ---------------------------------------------------------------- the copy as a stepper

    @Test
    void aCopyOfTheCopyStepsExactlyAsTheOriginalDoes() {
        var s = stepped();
        var c = (Copy) s.copy();
        assertArrayEquals(s.equations().state(), c.equations().state(), 0, "the loaded state is the state, x, y and C included");
        double rs = 0, rc = 0;
        for (int i = 0; i < 25; i++) {
            rs = s.step(DT);
            rc = c.step(DT);
        }
        assertEquals(rs, rc, 0);
        assertArrayEquals(s.equations().state(), c.equations().state(), 0);
        assertEquals(s.equations().maxDxDt, rs, 0, "the rate is the copy's largest rate");
    }

    @Test
    void theCheckOnTheCopyIsDeterministicAndLeavesTheEndStateAlone() {
        var end = stepped();
        double[] before = end.equations().state();
        var a = Rdr098Stability.check(end, 5, DT);
        var b = Rdr098Stability.check(end, 5, DT);
        assertEquals(a, b);
        assertArrayEquals(before, end.equations().state(), 0);
        assertEquals(5, a.time(), 0);
        assertTrue(a.rStart() > 0 && a.d1Start() > 0 && a.d2Start() > 0);
        assertEquals(a.rStart(), end.copy().step(DT), 0, "r(0) is the end state's own rate");
        assertTrue(a.verdict() != null && !a.reason().isEmpty() == (a.verdict() != Verdict.STABLE));
    }

    @Test
    void anUnmirroredCopyDrawsTwoIndependentPerturbations() {
        var end = new Copy(blank(), Rdr098StabilityTest::blank, false);
        var p1 = Rdr098Stability.draw(end, Rdr098Stability.SEED_P1, Mirror.NONE);
        var p2 = Rdr098Stability.draw(end, Rdr098Stability.SEED_P2, Mirror.NONE);
        assertTrue(!java.util.Arrays.equals(p1.delta(), p2.delta()));
        assertThrows(IllegalArgumentException.class, () -> Rdr098Stability.draw(end, 1, Mirror.SYMMETRIC));
    }

    @Test
    void mirroredIsKeyedOnTheStimulusNameFigs4And5OnlyAndTheBlankStimulusIsNot() {
        for (String name : new String[] {"FIG4", "FIG5", "FIG4_ATT_OFF", "FIG5_ATT_OFF"}) assertTrue(Rdr098Stability.mirrored(name), name);
        assertFalse(Rdr098Stability.mirrored(Rdr097Runner.BLANK.name()), "BLANK is built on Fig 4's stimulus and is still unmirrored");
        assertEquals("BLANK", Rdr097Runner.BLANK.name());
        // every other stimulus of the calibration set and of the enum
        for (var st : Rdr096Step0.CALIBRATION) {
            boolean fig45 = st.name().startsWith("FIG4") || st.name().startsWith("FIG5");
            assertEquals(fig45, Rdr098Stability.mirrored(st.name()), st.name());
        }
        for (var st : LaminartStimuli.values()) assertEquals(st == LaminartStimuli.FIG4 || st == LaminartStimuli.FIG5, Rdr098Stability.mirrored(st.name()), st.name());
        assertFalse(Rdr098Stability.mirrored("FIG3A"));
        assertFalse(Rdr098Stability.mirrored("fig4"), "the name is exact");
    }

    // ---------------------------------------------------------------- the printed rest states of Figs 4 and 5

    @Test
    void onFigs4And5ThePerturbationsAreExactlySymmetricAndAntisymmetricAndTouchOnlyMZAndS() {
        for (String name : new String[] {"FIG4", "FIG5"}) {
            var run = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim(name), Rdr096Step0.DEFAULT_PAD);
            var eq = Model.REAL.build(run);
            Rdr096Step0.readState(run.state(Path.of("docs/laminart/rdr-096/step0")), run, eq);
            eq.loadState(eq);
            var end = new Copy(eq, () -> Model.REAL.build(run), Rdr098Stability.mirrored(run.stim().name()));
            assertTrue(end.mirrored(), name);
            assertEquals(12, eq.rows, name);
            var p1 = Rdr098Stability.draw(end, Rdr098Stability.SEED_P1, Mirror.SYMMETRIC);
            var p2 = Rdr098Stability.draw(end, Rdr098Stability.SEED_P2, Mirror.ANTISYMMETRIC);
            for (int i = 0; i < end.size(); i++) {
                int j = end.mirror(i);
                assertEquals(p1.delta()[i], p1.delta()[j], 0, name + " P1 symmetric");
                assertEquals(p2.delta()[i], -p2.delta()[j], 0, name + " P2 antisymmetric");
            }
            assertTrue(p1.largest() > 0 && p1.largest() <= 1e-6, name);
            assertTrue(p2.largest() > 0 && p2.largest() <= 1e-6, name);
            assertEquals(end.size(), p1.delta().length);
            assertTrue(p1.droppedShare() >= 0 && p1.droppedShare() < 1 && p2.droppedShare() >= 0 && p2.droppedShare() < 1, name);
            // the perturbable variables are exactly m, z and s of V1 and V2: no other array changes by set()
            var copy = (Copy) end.copy();
            double[] lgn = copy.equations().vPlus.clone(), lgn2 = copy.equations().vMinus.clone(), hf = copy.equations().v1.hF.clone();
            var v = copy.get();
            for (int i = 0; i < v.length; i++) v[i] += p1.delta()[i];
            copy.set(v);
            assertArrayEquals(lgn, copy.equations().vPlus, 0, name);
            assertArrayEquals(lgn2, copy.equations().vMinus, 0, name);
            assertArrayEquals(hf, copy.equations().v1.hF, 0, name);
            assertArrayEquals(v, copy.get(), 0, name);
        }
    }
}
