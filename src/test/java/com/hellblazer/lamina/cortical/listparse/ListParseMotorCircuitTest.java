// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.listparse.MotorEquations.Mutation;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Solver tests of the motor circuit (Grossberg &amp; Pearson 2008, eqs 9-21): the production classes
 * ({@link MotorPlanField}, {@link PlanSelectionField}, {@link PresentPosition} and the kit layers around them) driven
 * through {@link ListParseMotorCircuit}, against {@link MotorEquations} (double, independent) one step at a time, and
 * against analytic equilibria with the variable's inputs held. Each reference mutation must differ from the circuit.
 */
class ListParseMotorCircuitTest {

    static final int N = 5;
    static final int B = 3;

    /** Write the state of member m into the circuit from a reference, via the documented slab layout. */
    static void load(ListParseMotorCircuit c, int m, MotorEquations e) {
        float[] plan = c.plan().state(), traj = c.trajectory().state();
        for (int i = 0; i < N; i++) {
            plan[(0 * N + i) * B + m] = (float) e.f[i];
            plan[(1 * N + i) * B + m] = (float) e.q[i];
            plan[(2 * N + i) * B + m] = (float) e.s[i];
            plan[(3 * N + i) * B + m] = (float) e.t[i];
            traj[(0 * N + i) * B + m] = (float) e.d[i];
            traj[(1 * N + i) * B + m] = (float) e.p[i];
        }
        traj[(2 * N) * B + m] = (float) e.g;
        traj[(2 * N + 1) * B + m] = (float) e.a;
        traj[(2 * N + 2) * B + m] = (float) e.b;
        traj[(2 * N + 3) * B + m] = (float) e.r;
    }

    static MotorEquations random(Random rng) {
        var e = new MotorEquations(N);
        for (int i = 0; i < N; i++) {
            e.f[i] = rng.nextInt(4) == 0 ? 0 : rng.nextFloat();
            e.q[i] = rng.nextFloat();
            e.s[i] = rng.nextInt(3) == 0 ? .5 + .4 * rng.nextFloat() : .5 * rng.nextFloat();
            e.t[i] = rng.nextFloat();
            e.d[i] = rng.nextFloat() - .3f;
            e.p[i] = rng.nextFloat() * .6f;
        }
        e.g = rng.nextBoolean() ? rng.nextFloat() : .01 * rng.nextFloat();
        e.a = rng.nextFloat() * 3;
        e.b = rng.nextFloat() * 3;
        e.r = rng.nextFloat() * 6 - 3;
        return e;
    }

    static double[] input(Random rng) {
        double[] y = new double[N];
        for (int i = 0; i < N; i++) y[i] = rng.nextInt(5) == 0 ? .1 * rng.nextFloat() : .1 + .5 * rng.nextFloat();
        return y;
    }

    /** Largest scaled difference between the circuit member m and the reference, all variables. */
    static double gap(ListParseMotorCircuit c, int m, MotorEquations e) {
        double worst = 0;
        for (int i = 0; i < N; i++) {
            worst = Math.max(worst, rel(c.f(i, m), e.f[i]));
            worst = Math.max(worst, rel(c.q(i, m), e.q[i]));
            worst = Math.max(worst, rel(c.s(i, m), e.s[i]));
            worst = Math.max(worst, rel(c.t(i, m), e.t[i]));
            worst = Math.max(worst, rel(c.d(i, m), e.d[i]));
            worst = Math.max(worst, rel(c.p(i, m), e.p[i]));
        }
        worst = Math.max(worst, rel(c.g(m), e.g));
        worst = Math.max(worst, rel(c.a(m), e.a));
        worst = Math.max(worst, rel(c.bEstimator(m), e.b));
        worst = Math.max(worst, rel(c.r(m), e.r));
        return worst;
    }

    static double rel(double x, double y) { return Math.abs(x - y) / Math.max(1.0, Math.abs(y)); }

    /** Step the circuit and the reference once from the same random states; return the worst gap over members. */
    static double oneStep(MotorParams mp, Mutation mu, long seed) {
        Random rng = new Random(seed);
        double worst = 0;
        for (int trial = 0; trial < 40; trial++) {
            var c = new ListParseMotorCircuit(N, B, mp);
            MotorEquations[] ref = new MotorEquations[B];
            double[][] y = new double[B][];
            double[] vm = new double[B];
            for (int m = 0; m < B; m++) {
                ref[m] = random(rng);
                load(c, m, ref[m]);
                y[m] = input(rng);
                vm[m] = rng.nextBoolean() ? 1 : 0;
                c.setVolition(m, (float) vm[m]);
                for (int i = 0; i < N; i++) c.input()[i * B + m] = (float) y[m][i];
            }
            double dt = 0.001;
            c.step((float) dt);
            for (int m = 0; m < B; m++) {
                ref[m].step(y[m], vm[m], dt, mp, mu);
                worst = Math.max(worst, gap(c, m, ref[m]));
            }
        }
        return worst;
    }

    @Test
    void stepIsEquations9To21TermByTerm() {
        for (MotorParams mp : new MotorParams[] {MotorParams.printed(), MotorParams.engineered(),
                                                 MotorParams.printed().withIorGain(0f),
                                                 MotorParams.printed().withRateDecay(1f)}) {
            assertTrue(oneStep(mp, Mutation.NONE, 11L) < 2e-6, "gap " + oneStep(mp, Mutation.NONE, 11L) + " at " + mp);
        }
    }

    @Test
    void everyMutatedReferenceIsDistinguished() {
        for (Mutation mu : Mutation.values()) {
            if (mu == Mutation.NONE) continue;
            double gap = oneStep(MotorParams.engineered(), mu, 11L);
            assertTrue(gap > 2e-5, mu + " gap only " + gap);
        }
    }

    // ---- analytic equilibria, one variable at a time, its inputs held by rewriting them each step ----

    @Test
    void goSignalIsTheLeakyIntegratorOfVolition() {
        var c = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        c.setVolition(0, 1f);
        float dt = 0.001f;
        for (int k = 0; k < 2000; k++) c.step(dt);
        assertEquals(1.0 - Math.exp(-2.0), c.g(0), 2e-3, "G(2) of dG/dt = -G + 1"); // eq 18
    }

    @Test
    void targetEquilibriumUnderHeldSelection() {
        var c = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        float dt = 0.001f;
        for (int k = 0; k < 4000; k++) {
            c.plan().state()[2 * N] = 0.6f; // S_0 held at .6: 100 [S-.5]+ = 10
            c.step(dt);
        }
        assertEquals(10.0 / (0.5 + 10.0), c.t(0, 0), 1e-4, "T* = drive / (.5 + drive) of eq 15");
    }

    @Test
    void rateEstimatorsAndRehearsalWaveEquilibria() {
        var c = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        float dt = 0.01f;
        for (int k = 0; k < 20000; k++) {
            float[] traj = c.trajectory().state(); // the slabs swap each step
            traj[0] = .3f; traj[1] = .3f; traj[2] = .3f; // D_0..2 held; sum [D]+ = .9
            traj[2 * N] = 1f; // G held at 1
            c.setVolition(0, 1f);
            c.step(dt);
        }
        assertEquals(.9 / .1, c.a(0), 1e-2, "A* = G sum[D]+ / lambda, eq 19");
        assertEquals(.9 / .1, c.bEstimator(0), 1e-2, "B* = G sum[D]+ / lambda, eq 20");
        for (int k = 0; k < 10000; k++) {
            float[] traj = c.trajectory().state();
            traj[2 * N + 1] = .5f; traj[2 * N + 2] = .2f; // A, B held
            c.setVolition(0, 1f);
            c.step(0.001f);
        }
        assertEquals(1 + 10 * (.2 - .5), c.r(0), 1e-3, "R* = V_m + 10 (B - A), eq 21");
    }

    @Test
    void differenceVectorEquilibriumAndPositionRamp() {
        var c = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        float dt = 0.001f;
        for (int k = 0; k < 12000; k++) {
            float[] plan = c.plan().state(), traj = c.trajectory().state();
            plan[3 * N] = .8f; // T_0 held
            traj[N] = .3f; // P_0 held
            c.step(dt);
        }
        assertEquals(.8 - .3, c.d(0, 0), 1e-4, "D* = [T]+ - P, eq 16");
        var c2 = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        for (int k = 0; k < 1000; k++) {
            float[] t2 = c2.trajectory().state();
            t2[0] = .4f; // D_0 held
            t2[2 * N] = .5f; // G held
            c2.step(dt);
        }
        assertEquals(.4 * .5 * 1.0, c2.p(0, 0), 1e-4, "P grows at [D]+ G, eq 17");
    }

    @Test
    void planCellEquilibriumUnderHeldInput() {
        // one loaded cell, no selection, G = 0 (gate open): 0 = -.1F + (1-F)(f3(F) + f5(Y)) , Y = .4
        double f5 = .4 - .165, lo = 0, hi = 1;
        for (int k = 0; k < 200; k++) { // bisection for the stable root above 0
            double mid = (lo + hi) / 2;
            double rate = -.1 * mid + (1 - mid) * (MotorEquations.f3(mid) + f5);
            if (rate > 0) lo = mid; else hi = mid;
        }
        var c = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        c.input()[0] = .4f;
        for (int k = 0; k < 40000; k++) c.step(0.005f);
        assertEquals(lo, c.f(0, 0), 2e-4, "F* of eq 9 with G = 0");
    }

    @Test
    void selectionCellEquilibriumUnderHeldRehearsalWave() {
        // S above threshold: 0 = -.1S + (1-S)(R F + S - .5)  with R F = .4 held
        double rf = .4, lo = .5, hi = 1;
        for (int k = 0; k < 200; k++) {
            double mid = (lo + hi) / 2;
            double rate = -.1 * mid + (1 - mid) * (rf + mid - .5);
            if (rate > 0) lo = mid; else hi = mid;
        }
        var c = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        float dt = 0.002f;
        for (int k = 0; k < 20000; k++) {
            c.plan().state()[0] = .4f; // F_0 held
            c.trajectory().state()[2 * N + 3] = 1f; // R held at 1
            c.step(dt);
        }
        assertEquals(lo, c.s(0, 0), 2e-3, "S* of eq 14");
    }

    @Test
    void gateClosesAtTheGoSignalsHalfPoint() {
        var printed = new ListParseMotorCircuit(N, 1, MotorParams.printed());
        printed.trajectory().state()[2 * N] = .02f;
        assertEquals(.5, printed.gate(0), 1e-6, "1 - f4(.02) = .5 at the printed half point");
        printed.trajectory().state()[2 * N] = 1f;
        assertEquals(4e-4, printed.gate(0), 1e-5, "the printed gate still leaks 4e-4 at G = 1");
        var closed = new ListParseMotorCircuit(N, 1, MotorParams.engineered());
        closed.trajectory().state()[2 * N] = .02f;
        assertEquals(.5, closed.gate(0), 1e-6, "same half point");
        closed.trajectory().state()[2 * N] = 1f;
        assertTrue(closed.gate(0) < 1e-12, "the engineered gate is closed at G = 1: " + closed.gate(0));
    }

    @Test
    void inhibitionOfReturnEmptiesASelectedPlanCell() {
        for (boolean knockout : new boolean[] {false, true}) {
            var c = new ListParseMotorCircuit(N, 1, MotorParams.printed().withIorGain(knockout ? 0f : 100f));
            float dt = 0.001f;
            for (int k = 0; k < 3000; k++) {
                c.plan().state()[2 * N] = .6f; // S_0 held above threshold
                c.plan().state()[0] = k == 0 ? .5f : c.plan().state()[0];
                c.step(dt);
            }
            if (knockout) {
                assertTrue(c.f(0, 0) > .1, "without inhibition of return the plan cell stays up: " + c.f(0, 0));
            } else {
                assertTrue(c.f(0, 0) < 1e-6, "inhibition of return empties the plan cell: " + c.f(0, 0));
            }
        }
    }

    @Test
    void competitionFloorSuppressesTheSmallerOfTwoNearTiedSelectionCells() {
        // two plan cells within 1% of each other (F_0 .400, F_1 .404 held) and the rehearsal wave on. The printed
        // off-surround (above .5) lets both cross .5 together; at the engineered floor .4 the larger suppresses the
        // other before either crosses: S_1 ends above .5, S_0 below, and the two are never above .5 together.
        // This pins the floor's effect on S. It is not what keeps a tie from being performed twice: a performance is
        // counted from the target trace T, and the loser's S blip leaves T near 0 (lamina-0la, performance README)
        for (boolean engineered : new boolean[] {false, true}) {
            var mp = engineered ? MotorParams.engineered() : MotorParams.printed();
            var c = new ListParseMotorCircuit(N, 1, mp);
            boolean both = false;
            for (int k = 0; k < 20000; k++) {
                c.plan().state()[0] = .40f; // F_0, F_1 held
                c.plan().state()[1] = .404f;
                c.trajectory().state()[2 * N + 3] = 1f; // R held
                c.step(0.002f);
                both |= c.s(0, 0) > .5f && c.s(1, 0) > .5f;
            }
            if (engineered) {
                assertFalse(both, "never both above .5 at the engineered floor");
                assertTrue(c.s(1, 0) > .5f, "the larger plan is selected: S_1 " + c.s(1, 0));
                assertTrue(c.s(0, 0) < .5f, "the smaller is suppressed: S_0 " + c.s(0, 0));
            } else {
                assertTrue(both, "the printed field lets near-tied cells cross .5 together");
            }
        }
    }

    @Test
    void gateIsOneMethodAndHalfOpenAtTheHalfPoint() {
        var mp = MotorParams.printed();
        assertEquals(.5f, MotorParams.gate(MotorParams.F4_HALF, mp.gateExponent(), mp.f4H2()), 1e-6f);
        assertEquals(1f, MotorParams.gate(0f, mp.gateExponent(), mp.f4H2()), 0f);
        assertEquals(1f, MotorParams.gate(-3f, mp.gateExponent(), mp.f4H2()), 0f, "a negative G leaves the gate open");
        var c = new ListParseMotorCircuit(N, 1, mp);
        c.trajectory().state()[2 * N] = .3f;
        assertEquals(MotorParams.gate(.3f, mp.gateExponent(), mp.f4H2()), c.gate(0), 0f);
    }

    @Test
    void gateExponentIsCappedWhereItsHalfPointUnderflows() {
        var ok = MotorParams.engineered().withGateExponent(MotorParams.MAX_GATE_EXPONENT);
        assertTrue(ok.f4H2() > 0f, "the half point's power is a positive float at the cap: " + ok.f4H2());
        assertThrows(IllegalArgumentException.class,
                     () -> MotorParams.engineered().withGateExponent(MotorParams.MAX_GATE_EXPONENT + 1));
        // the uncapped exponent really would underflow: the loop f4H2 uses, run past the cap
        float h = 1f;
        for (int k = 0; k < 40; k++) h *= MotorParams.F4_HALF;
        assertEquals(0f, h, 0f, "F4_HALF^40 underflows a float");
    }

    @Test
    void stepAllocatesNothing() {
        var mx = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        assertTrue(mx.isThreadAllocatedMemorySupported() && mx.isThreadAllocatedMemoryEnabled(), "no per-thread counter");
        long tid = Thread.currentThread().threadId();
        long t0 = mx.getThreadAllocatedBytes(tid);
        sink = new float[1024];
        assertTrue(mx.getThreadAllocatedBytes(tid) - t0 >= 4096, "the counter missed a 4 KB allocation: the zero below would mean nothing");
        for (var mp : new MotorParams[] {MotorParams.printed(), MotorParams.engineered()}) {
            var c = new ListParseMotorCircuit(N, B, mp);
            for (int b = 0; b < B; b++) {
                c.setVolition(b, 1f);
                for (int i = 0; i < N; i++) c.input()[i * B + b] = .2f + .05f * i;
            }
            for (int k = 0; k < 4000; k++) c.step(0.002f); // warm, and past selection so every branch has run
            long before = mx.getThreadAllocatedBytes(tid);
            for (int k = 0; k < 4000; k++) c.step(0.002f);
            assertEquals(0L, mx.getThreadAllocatedBytes(tid) - before, "bytes allocated by 4000 steps, " + mp);
            assertTrue(c.s(0, 0) + c.s(1, 0) + c.s(2, 0) > 0f, "the measured steps ran a live circuit");
        }
    }

    static float[] sink;
}
