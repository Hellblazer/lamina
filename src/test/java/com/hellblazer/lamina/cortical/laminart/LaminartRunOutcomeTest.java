// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 Convergence: the run outcomes (converged, not converged, diverged), the rerun from the cap t = 10000 to
 * t = 40000, the per-variant stiffness check with dt halving, the sampled trajectory for A4's time fit, and
 * RDR-095's gate-run rule kept as it was. The fixture is a 5 x 7 lattice, one vertical bar, no attention, which converges to 1e-7 at t = 918.8 (about 1 s), so the caps in the tests are scaled down from 10000 and
 * 40000 to 400 and 2000 for the rerun fixtures; the rule is the same code with the caps as arguments.
 */
class LaminartRunOutcomeTest {

    static final int R = 5, C = 7;

    static double[] image() {
        var in = new double[R * C];
        for (int i = 0; i < R; i++) in[i * C + 3] = .6;
        return in;
    }

    static LaminartEquations fixture(Params p) {
        return new LaminartEquations(R, C, image(), 0, 2, 3, Bin.CENTRE, false, true, p);
    }

    static LaminartEquations fixture() { return fixture(Params.PRINTED); }

    private static LaminartRun.Result printedRun;

    /** The printed model on the fixture under RDR-096's rule, computed once. */
    static synchronized LaminartRun.Result printed() {
        if (printedRun == null) printedRun = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096);
        return printedRun;
    }

    /** The reference loop: the run as RDR-095's gate runs wrote it, stepped until max |dx/dt| <= 1e-7. */
    static LaminartEquations manual(long steps, double dt) {
        var eq = fixture();
        for (long i = 0; i < steps; i++) eq.step(dt);
        return eq;
    }

    @Test
    void aRunThatReachesTheRateIsConvergedAtTheStepItReachedIt() {
        var r = printed();
        assertEquals(Outcome.CONVERGED, r.outcome());
        assertTrue(r.converged());
        assertFalse(r.rerun());
        assertEquals(0, r.halvings());
        assertTrue(r.eq().maxDxDt <= 1e-7, "rate " + r.eq().maxDxDt);
        assertTrue(r.t() > 800 && r.t() < 1000, "t " + r.t());
        assertEquals(r.steps() * (double) LaminartGateRuns.DT, r.t(), 0);
        // the step before was not converged: the run stopped at the first step at or below the rate
        var before = manual(r.steps() - 1, LaminartGateRuns.DT);
        assertTrue(before.maxDxDt > 1e-7, "one step earlier the rate was " + before.maxDxDt);
        var same = manual(r.steps(), LaminartGateRuns.DT);
        assertArrayEquals(same.state(), r.eq().state(), "the harness steps the copy and nothing else");
    }

    @Test
    void aRunNotConvergedAtTheCapIsRerunAndTheRerunIsTheRunContinued() {
        var full = printed();
        // cap at t = 400 (not converged: it takes 918.8), rerun cap 2000
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(400, 2000));
        assertEquals(Outcome.CONVERGED, r.outcome());
        assertTrue(r.rerun(), "went past the cap");
        assertEquals(full.steps(), r.steps());
        assertEquals(full.t(), r.t(), 0);
        assertArrayEquals(full.eq().state(), r.eq().state(), "the rerun is the same run, bit for bit");
    }

    @Test
    void aRunConvergedBeforeTheCapIsNotARerun() {
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(2000, 8000));
        assertEquals(Outcome.CONVERGED, r.outcome());
        assertFalse(r.rerun());
    }

    @Test
    void aRunNotConvergedAtTheRerunCapIsNotConverged() {
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(100, 300));
        assertEquals(Outcome.NOT_CONVERGED, r.outcome());
        assertFalse(r.converged());
        assertTrue(r.rerun());
        assertEquals(Math.round(300 / (double) LaminartGateRuns.DT), r.steps());
        assertTrue(r.eq().maxDxDt > 1e-7);
        // and with no rerun the cap is the end
        var plain = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(100, 100));
        assertEquals(Outcome.NOT_CONVERGED, plain.outcome());
        assertFalse(plain.rerun());
        assertEquals(Math.round(100 / (double) LaminartGateRuns.DT), plain.steps());
    }

    @Test
    void aRunThatBlowsUpIsDivergedAndWorstNamesTheBlowUp() {
        // dt 3 with the stiffness check off: explicit Euler on a stiff LGN leaves every bound
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(3, 1000, 1000, false, 0, 0));
        assertEquals(Outcome.DIVERGED, r.outcome());
        assertFalse(r.converged());
        assertTrue(r.steps() < 100, "stopped at the blow-up, step " + r.steps());
        // worst() names where it blew up: the LGN, whose rate is enormous but finite (measured: V 1.5e6, 11 steps)
        var w = r.eq().worst().split(" ");
        assertEquals("V", w[0]);
        assertTrue(Math.abs(Double.parseDouble(w[1])) > 1e5, r.eq().worst());
        assertEquals(r.steps(), r.endSteps());
    }

    @Test
    void aNaNRateIsDivergedAndWorstReportsIt() {
        var r = LaminartRun.run(() -> fixture(Params.PRINTED.withLambda(Double.NaN)), Spec.RDR096);
        assertEquals(Outcome.DIVERGED, r.outcome());
        assertEquals(1, r.steps());
        assertEquals(0, r.halvings(), "a NaN is divergence, not a stiffness failure to halve away");
        assertTrue(Double.isNaN(r.eq().maxDxDt));
        assertEquals("Z NaN", r.eq().worst(), "the NaN rate is the worst, not skipped by the >= comparison");
    }

    /** A run of one step from rest with the layer 4 interneuron m of one V1 cell set to {@code m0}. */
    static LaminartRun.Result oneStepWithM(double m0) {
        return LaminartRun.run(() -> {
            var eq = fixture();
            eq.v1.m[0] = m0;
            return eq;
        }, new Spec(LaminartGateRuns.DT, .1, .1, false, 0, 0)); // stiffness check off
    }

    @Test
    void theDivergenceBoundIsOneMillion() {
        assertEquals(1e6, LaminartRun.STATE_BOUND, 0);
        // between 1e6 and 1e9, finite: m decays at delta_m (1 + f) <= 0.056 per unit t (f saturates at mu = 2) and nothing else
        // reads it without saturating, so after one step of 0.1 it is still 2e6, past the bound
        var over = oneStepWithM(2e6);
        assertEquals(Outcome.DIVERGED, over.outcome());
        assertEquals(1, over.steps());
        assertTrue(Double.isFinite(over.eq().maxDxDt), "the rate was finite: " + over.eq().maxDxDt);
        assertTrue(over.eq().maxAbsState() > LaminartRun.STATE_BOUND && over.eq().maxAbsState() < 1e9, "max state " + over.eq().maxAbsState());
        // just inside the bound the same run is not diverged: the bound, and not the finiteness test, decides
        var under = oneStepWithM(5e5);
        assertEquals(Outcome.NOT_CONVERGED, under.outcome());
        assertTrue(under.eq().maxAbsState() < LaminartRun.STATE_BOUND, "" + under.eq().maxAbsState());
        assertTrue(under.eq().maxAbsState() > 4e5);
    }

    @Test
    void maxAbsStateIsTheLargestIntegratedValueAndNaNPropagates() {
        var eq = fixture();
        assertEquals(0, eq.maxAbsState(), 0);
        eq.v2.s[5] = -7.5;
        assertEquals(7.5, eq.maxAbsState(), 0);
        eq.vMinus[2] = Double.NaN;
        assertTrue(Double.isNaN(eq.maxAbsState()));
        var v1only = new LaminartEquations(R, C, image(), 0, 2, 3, Bin.CENTRE, false, false);
        v1only.v2.s[5] = 99; // V2 is not stepped when withV2 is false
        assertEquals(0, v1only.maxAbsState(), 0);
    }

    // --- stiffness ---

    @Test
    void theStiffnessCheckHalvesDtUntilLambdaDtIsAtMostHalf() {
        // dt .4: V2's S has lambda dt 1.18 > .5 at .4 and .59 > .5 at .2, so two halvings reach dt .1
        var off = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(.4, 10_000, 10_000, false, 0, 0));
        assertTrue(LaminartRun.maxLambdaDt(off.eq()) > .5, "the unchecked run is past the bound: " + LaminartRun.maxLambdaDt(off.eq()));
        assertFalse(LaminartRun.stiffnessOk(off.eq()));
        var on = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(.4, 10_000, 10_000, true, 0, 0));
        assertEquals(2, on.halvings());
        assertEquals(.1, on.dt(), 0);
        assertTrue(LaminartRun.stiffnessOk(on.eq()));
        assertTrue(LaminartRun.maxLambdaDt(on.eq()) <= .5);
        assertEquals(Outcome.CONVERGED, on.outcome());
        // the checked run is the run at the halved dt, started over, not a continuation of the stiff one
        var direct = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(.1, 10_000, 10_000, false, 0, 0));
        assertEquals(direct.steps(), on.steps());
        assertArrayEquals(direct.eq().state(), on.eq().state());
    }

    @Test
    void theStiffnessCheckLeavesADtThatPassesAlone() {
        var r = printed();
        assertEquals(0, r.halvings());
        assertEquals((double) LaminartGateRuns.DT, r.dt(), 0);
        assertTrue(LaminartRun.maxLambdaDt(r.eq()) <= .5);
    }

    @Test
    void aStiffnessCheckThatCannotBeMetIsItsOwnOutcomeAndKeepsTheLastAttemptsRun() {
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(200, 10_000, 10_000, true, 0, 0));
        assertEquals(Outcome.STIFFNESS_UNMET, r.outcome());
        assertFalse(r.converged());
        assertEquals(LaminartRun.MAX_HALVINGS, r.halvings());
        assertEquals(200. / 256, r.dt(), 0);
        assertTrue(r.steps() >= 1 && r.eq().t > 0, "the eq is the last attempt's, stepped to the failing step: " + r.eq().t);
        assertEquals(r.steps() * r.dt(), r.eq().t, 1e-9);
        assertFalse(LaminartRun.stiffnessOk(r.eq()), "and it is the run that failed the check");
    }

    @Test
    void theStiffnessBoundIsHalfAndHalfPasses() {
        assertEquals(.5, LaminartRun.STIFFNESS_BOUND, 0);
        assertTrue(LaminartRun.stiffnessOk(new double[] {.5, 0, 0, 0}));
        assertTrue(LaminartRun.stiffnessOk(new double[] {0, 0, 0, .5}));
        assertFalse(LaminartRun.stiffnessOk(new double[] {0, 0, Math.nextUp(.5), 0}));
        assertFalse(LaminartRun.stiffnessOk(new double[] {0, Double.NaN, 0, 0}));
        assertTrue(LaminartRun.stiffnessOk(new double[] {.4999999, .3, 0, 0}));
        // through the copy's own measurement array
        var eq = fixture();
        eq.maxLambdaDt[1] = .5;
        assertTrue(LaminartRun.stiffnessOk(eq));
        eq.maxLambdaDt[1] = Math.nextUp(.5);
        assertFalse(LaminartRun.stiffnessOk(eq));
    }

    @Test
    void rdr096sSpecIsTheRdrsNumbers() {
        var s = Spec.RDR096;
        assertEquals((double) .1f, s.dt(), 0, "dt 0.1 as the gate runs have it");
        assertEquals(10_000, s.capT(), 0);
        assertEquals(40_000, s.rerunCapT(), 0);
        assertTrue(s.stiffnessCheck());
        assertEquals(0, s.sampleEveryT(), 0);
        assertEquals(1e-7, LaminartGateRuns.CONVERGED, 0);
        assertEquals(8, LaminartRun.MAX_HALVINGS);
        // RDR-095's gate-run rule is not RDR-096's: no rerun, no stiffness restarts
        var old = Spec.rdr095(100_000);
        assertEquals(old.capT(), old.rerunCapT(), 0);
        assertFalse(old.stiffnessCheck());
        assertEquals(100_000 * (double) .1f, old.capT(), 0);
    }

    // --- sampled trajectory (A4's time fit) ---

    @Test
    void aSamplingRunKeepsSteppingToTheLastSampleTimeWhetherOrNotItConverged() {
        // converges at 918.8; samples every 100 to 2000, so 11 of the 20 are after convergence
        var spec = Spec.RDR096.withSampling(100, 2000);
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, spec, eq -> eq.v1.z.clone());
        var plain = printed();
        assertEquals(Outcome.CONVERGED, r.outcome());
        assertEquals(plain.steps(), r.steps(), "the convergence outcome and time are recorded separately");
        assertEquals(plain.t(), r.t(), 0);
        assertFalse(r.rerun());
        assertEquals(Math.round(2000 / (double) LaminartGateRuns.DT), r.endSteps());
        assertEquals(r.endSteps() * (double) LaminartGateRuns.DT, r.endT(), 0);
        assertEquals(20, r.samples().size());
        assertEquals(20, r.sampleT().size());
        double dt = LaminartGateRuns.DT;
        var eq = fixture();
        long steps = 0;
        for (int i = 0; i < 20; i++) {
            while (steps < 1000L * (i + 1)) {
                eq.step(dt);
                steps++;
            }
            assertEquals(steps * dt, r.sampleT().get(i), 0, "sample " + i);
            assertArrayEquals(eq.v1.z, r.samples().get(i), "sample " + i);
        }
        // the state at the convergence step, read then, is the plain run's final readout
        assertArrayEquals(plain.eq().v1.z, r.probeAtConvergence());
        assertArrayEquals(eq.state(), r.eq().state(), "eq is the state where stepping stopped");
        // a sample after convergence differs from the converged readout only by what the rate allows, but it is a real step
        assertFalse(java.util.Arrays.equals(r.probeAtConvergence(), r.samples().get(19)));
    }

    @Test
    void theProbeStopsAtTheLastSampleTime() {
        var spec = Spec.RDR096.withSampling(100, 350);
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, spec, eq -> new double[] {eq.t});
        assertEquals(3, r.samples().size());
    }

    @Test
    void noSamplingNoSamples() {
        assertTrue(printed().samples().isEmpty());
        assertTrue(printed().sampleT().isEmpty());
    }

    // --- tally ---

    @Test
    void theTallyCountsOutcomesRerunsAndRestarts() {
        var conv = printed();
        var rerun = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(400, 2000));
        var notConv = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(100, 300));
        var div = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(3, 1000, 1000, false, 0, 0));
        var halved = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(.4, 10_000, 10_000, true, 0, 0));
        var unmet = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(200, 10_000, 10_000, true, 0, 0));
        var atT = LaminartRun.runAtT(LaminartRunOutcomeTest::fixture, Spec.RDR096, 50);
        var t = LaminartRun.Tally.of(List.of(conv, rerun, notConv, div, halved, unmet, atT));
        assertEquals(new LaminartRun.Tally(7, 3, 1, 1, 1, 1, 2, 10), t);
        assertEquals("runs 7 converged 3 not-converged 1 diverged 1 stiffness-unmet 1 read-at-t 1 reruns-to-40000 2"
                     + " stiffness-restarts 10", t.toString());
    }

    // --- RDR-095's gate-run rule is unchanged ---

    @Test
    void theGateRunsCopyIsTheOldLoopAtTheCap() {
        var st = LaminartStimuli.FIG1_LOW_FLANKERS;
        int cap = 400;
        double[] got = LaminartGateRuns.copy(st, Bin.CENTRE, cap);
        // the loop copy() was before it went through LaminartRun, copied here
        var eq = st.build(Bin.CENTRE, false);
        var in = st.input();
        int steps = 0;
        boolean converged = false;
        while (steps < cap) {
            eq.step(LaminartGateRuns.DT);
            steps++;
            if (!Double.isFinite(eq.maxDxDt)) break;
            if (eq.maxDxDt <= LaminartGateRuns.CONVERGED) {
                converged = true;
                break;
            }
        }
        int n = in.rows() * in.cols();
        double[] read = LaminartReadout.read(st, in.rows(), in.cols(), (r, c, k) -> eq.v1.z[k * n + r * in.cols() + c]);
        double[] want = new double[read.length + 6];
        System.arraycopy(read, 0, want, 0, read.length);
        double[] tail = {steps * (double) LaminartGateRuns.DT, converged ? 1 : 0, eq.maxLambdaDt[0], eq.maxLambdaDt[1],
                         eq.maxLambdaDt[2], eq.maxLambdaDt[3]};
        System.arraycopy(tail, 0, want, read.length, 6);
        assertArrayEquals(want, got);
        assertEquals(0, got[read.length + 1], "not converged at 400 steps");
    }
}
