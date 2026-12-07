// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 Bistability: the state setter for the second start ({@link LaminartEquations#loadState}) and the two-start
 * run. The bistable fixture is a real one: V21 = 10 on the 5 x 7 fixture converges from rest and from the printed
 * model's converged state to V1 z readouts that differ by 0.2 (both converged); the non-bistable fixtures are V21 = 1
 * (the printed model itself) and lambda = 15 (a different model that falls to the same state).
 */
class LaminartTwoStartTest {

    static double[] readout(LaminartEquations eq) { return eq.v1.z.clone(); }

    static LaminartRun.TwoStart bistable;
    static LaminartRun.TwoStart monostable;

    static synchronized LaminartRun.TwoStart bistable() {
        if (bistable == null) {
            bistable = LaminartRun.twoStart(() -> LaminartRunOutcomeTest.fixture(Params.PRINTED.withV21(10)),
                                            LaminartRunOutcomeTest.printed(), Spec.RDR096, LaminartTwoStartTest::readout, null);
        }
        return bistable;
    }

    static synchronized LaminartRun.TwoStart monostable() {
        if (monostable == null) {
            monostable = LaminartRun.twoStart(() -> LaminartRunOutcomeTest.fixture(Params.PRINTED.withLambda(15)),
                                              LaminartRunOutcomeTest.printed(), Spec.RDR096, LaminartTwoStartTest::readout, null);
        }
        return monostable;
    }

    // --- the state setter ---

    @Test
    void loadStateMakesTheCopyThatCopyAndItThenStepsAsTheSourceDoes() {
        // a source in the middle of a run (not at rest, not converged), stepped alongside the loaded copy
        var src = LaminartRunOutcomeTest.fixture();
        for (int i = 0; i < 300; i++) src.step(LaminartGateRuns.DT);
        var dst = LaminartRunOutcomeTest.fixture();
        assertFalse(java.util.Arrays.equals(src.state(), dst.state()), "the rest state differs from the loaded one");
        dst.loadState(src);
        assertArrayEquals(src.state(), dst.state(), "every state value, x, y and C included, rebuilt from v, m, z, s");
        assertTrue(src.maxDxDt > 1e-3, "the source is mid-run: " + src.maxDxDt);
        for (int i = 0; i < 5; i++) {
            src.step(LaminartGateRuns.DT);
            dst.step(LaminartGateRuns.DT);
            assertArrayEquals(src.state(), dst.state(), "step " + i + " after the load: the source's own next step");
            assertEquals(src.maxDxDt, dst.maxDxDt, 0);
        }
    }

    @Test
    void loadStateKeepsTheLoadingCopysParametersKernelsAndTime() {
        var src = LaminartRunOutcomeTest.printed().eq();
        var dst = LaminartRunOutcomeTest.fixture(Params.PRINTED.withV21(10).withTPlusV2Scale(1));
        double t = dst.t;
        dst.loadState(src);
        assertEquals(t, dst.t, 0);
        assertEquals(0, dst.maxDxDt, 0);
        assertArrayEquals(src.v1.m, dst.v1.m);
        assertArrayEquals(src.v2.z, dst.v2.z);
        assertArrayEquals(src.vPlus, dst.vPlus);
        assertEquals(1 * LaminartEquations.T_PLUS[0][0], dst.v2.tPlus[0][0], 0, "its own T+");
        // x is the equilibrium of eq 15 under ITS V21 from the loaded z and C: it is not the loaded copy's x
        assertFalse(java.util.Arrays.equals(src.v1.x, dst.v1.x));
        // and C, from the loaded v, is the loaded copy's
        assertArrayEquals(src.v1.c, dst.v1.c);
    }

    @Test
    void loadStateRefusesAnotherLattice() {
        var src = new LaminartEquations(4, 7, new double[28], 0, 0, 0, Bin.CENTRE, false);
        assertThrows(IllegalArgumentException.class, () -> LaminartRunOutcomeTest.fixture().loadState(src));
        var v1only = new LaminartEquations(LaminartRunOutcomeTest.R, LaminartRunOutcomeTest.C, LaminartRunOutcomeTest.image(), 0, 2, 3,
                                           Bin.CENTRE, false, false);
        assertThrows(IllegalArgumentException.class, () -> LaminartRunOutcomeTest.fixture().loadState(v1only));
    }

    // --- the two starts ---

    @Test
    void aVariantThatReachesTwoStatesFromTwoStartsIsBistable() {
        var ts = bistable();
        assertEquals(Outcome.CONVERGED, ts.fromRest().outcome());
        assertEquals(Outcome.CONVERGED, ts.fromPrinted().outcome());
        assertTrue(ts.maxDiff() > .01, "readouts differ by " + ts.maxDiff());
        assertTrue(ts.bistable());
        // the two starts were what they say: the second begins at the printed model's converged state, so it did not run from rest
        assertTrue(ts.fromPrinted().steps() < ts.fromRest().steps(), ts.fromPrinted().steps() + " vs " + ts.fromRest().steps());
        assertEquals(ts.maxDiff(), LaminartRun.maxDiff(ts.readoutRest(), ts.readoutPrinted(), null), 0);
    }

    @Test
    void aVariantThatFallsToOneStateIsNotBistable() {
        var ts = monostable();
        assertEquals(Outcome.CONVERGED, ts.fromRest().outcome());
        assertEquals(Outcome.CONVERGED, ts.fromPrinted().outcome());
        assertTrue(ts.maxDiff() <= .01, "readouts differ by " + ts.maxDiff());
        assertFalse(ts.bistable());
        // a different model from the printed one, so the agreement is not "same circuit"
        double d = LaminartRun.maxDiff(ts.readoutRest(), readout(LaminartRunOutcomeTest.printed().eq()), null);
        assertTrue(d > 0, "lambda 15 is not the printed model: " + d);
    }

    @Test
    void thePrintedModelAgainstItselfStartsAndStaysAtItsState() {
        var ts = LaminartRun.twoStart(LaminartRunOutcomeTest::fixture, LaminartRunOutcomeTest.printed(), Spec.RDR096,
                                      LaminartTwoStartTest::readout, null);
        assertFalse(ts.bistable());
        assertTrue(ts.maxDiff() < 1e-6, "" + ts.maxDiff());
        assertEquals(1, ts.fromPrinted().steps(), "already at 1e-7: one step");
    }

    @Test
    void aRunThatDidNotConvergeIsNeverBistableWhateverTheReadoutsSay() {
        var ts = LaminartRun.twoStart(() -> LaminartRunOutcomeTest.fixture(Params.PRINTED.withV21(10)),
                                      LaminartRunOutcomeTest.printed(), Spec.RDR096.withCaps(150, 150), LaminartTwoStartTest::readout, null);
        assertEquals(Outcome.NOT_CONVERGED, ts.fromRest().outcome());
        assertEquals(Outcome.NOT_CONVERGED, ts.fromPrinted().outcome());
        assertTrue(ts.maxDiff() > .01, "the readouts do differ: " + ts.maxDiff());
        assertFalse(ts.bistable(), "and it is reported not converged, a separate outcome");
    }

    @Test
    void theComparedMaskNarrowsTheSamples() {
        var ts = bistable();
        int n = ts.readoutRest().length;
        var none = new boolean[n];
        assertEquals(0, LaminartRun.maxDiff(ts.readoutRest(), ts.readoutPrinted(), none), 0);
        // one compared sample, the worst: the maximum itself
        int worst = 0;
        for (int i = 0; i < n; i++) {
            if (Math.abs(ts.readoutRest()[i] - ts.readoutPrinted()[i]) > Math.abs(ts.readoutRest()[worst] - ts.readoutPrinted()[worst])) worst = i;
        }
        var one = new boolean[n];
        one[worst] = true;
        assertEquals(ts.maxDiff(), LaminartRun.maxDiff(ts.readoutRest(), ts.readoutPrinted(), one), 0);
        assertNotEquals(0, ts.maxDiff());
        assertTrue(Double.isNaN(LaminartRun.maxDiff(new double[] {Double.NaN}, new double[] {1}, null)));
    }

    @Test
    void theSecondStartNeedsAConvergedPrintedRun() {
        var notConverged = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(50, 50));
        assertThrows(IllegalArgumentException.class, () -> LaminartRun.twoStart(LaminartRunOutcomeTest::fixture, notConverged,
                                                                               Spec.RDR096, LaminartTwoStartTest::readout, null));
    }

    // --- RDR Bistability: "more than 0.01" ---

    @Test
    void theBistableDecisionIsStrictlyAboveOneHundredth() {
        assertEquals(.01, LaminartRun.BISTABLE_TOL, 0);
        // the RDR: "differ by more than 0.01 at any compared sample": 0.01 itself is not bistable
        for (var c : new double[][] {{.0099, 0}, {.01, 0}, {.0101, 1}}) {
            double diff = LaminartRun.maxDiff(new double[] {0}, new double[] {c[0]}, null);
            assertEquals(c[0], diff, 0);
            assertEquals(c[1] == 1, LaminartRun.bistable(true, true, diff), "diff " + c[0]);
        }
        assertFalse(LaminartRun.bistable(false, true, 1), "a run that did not converge is not bistable");
        assertFalse(LaminartRun.bistable(true, false, 1));
        assertFalse(LaminartRun.bistable(true, true, Double.NaN));
    }

    @Test
    void aMaskThatExcludesTheDifferingSamplesLeavesTheVariantNotBistable() {
        var full = bistable();
        assertTrue(full.bistable());
        var keep = new boolean[full.readoutRest().length];
        int kept = 0;
        for (int i = 0; i < keep.length; i++) {
            keep[i] = Math.abs(full.readoutRest()[i] - full.readoutPrinted()[i]) <= LaminartRun.BISTABLE_TOL;
            if (keep[i]) kept++;
        }
        assertTrue(kept > 0 && kept < keep.length, "some samples differ and some do not: " + kept + " of " + keep.length);
        var ts = LaminartRun.twoStart(() -> LaminartRunOutcomeTest.fixture(Params.PRINTED.withV21(10)),
                                      LaminartRunOutcomeTest.printed(), Spec.RDR096, LaminartTwoStartTest::readout, keep);
        assertEquals(Outcome.CONVERGED, ts.fromRest().outcome());
        assertEquals(Outcome.CONVERGED, ts.fromPrinted().outcome());
        assertTrue(ts.maxDiff() <= LaminartRun.BISTABLE_TOL, "" + ts.maxDiff());
        assertFalse(ts.bistable());
    }

    // --- A4: both starts read at the same t, exempt from the converged comparison ---

    @Test
    void twoStartAtTReadsBothStartsAtOneTAndCallsNothingBistable() {
        double readT = 1200; // past the 846 at which this variant's rest start converges
        var variant = (java.util.function.Supplier<LaminartEquations>) () -> LaminartRunOutcomeTest.fixture(Params.PRINTED.withV21(10));
        var ts = LaminartRun.twoStartAtT(variant, LaminartRunOutcomeTest.printed(), Spec.RDR096, readT, LaminartTwoStartTest::readout, null);
        long steps = Math.round(readT / (double) LaminartGateRuns.DT);
        assertTrue(ts.fixedT());
        assertEquals(Outcome.READ_AT_T, ts.fromRest().outcome());
        assertEquals(Outcome.READ_AT_T, ts.fromPrinted().outcome());
        assertEquals(steps, ts.fromRest().steps());
        assertEquals(steps, ts.fromPrinted().steps());
        assertFalse(ts.fromRest().rerun());
        assertFalse(ts.bistable(), "exempt");
        // the readouts are the two independent loops' at that step count
        var a = variant.get();
        var b = variant.get();
        b.loadState(LaminartRunOutcomeTest.printed().eq());
        for (long i = 0; i < steps; i++) {
            a.step(LaminartGateRuns.DT);
            b.step(LaminartGateRuns.DT);
        }
        assertArrayEquals(a.v1.z, ts.readoutRest());
        assertArrayEquals(b.v1.z, ts.readoutPrinted());
        assertEquals(LaminartRun.maxDiff(a.v1.z, b.v1.z, null), ts.maxDiff(), 0);
        // the same variant under the converged rule is bistable here (V21 = 10), so the exemption is what changed the verdict
        assertTrue(bistable().bistable());
    }

    @Test
    void aRunAtTThatBlowsUpIsDiverged() {
        var r = LaminartRun.runAtT(LaminartRunOutcomeTest::fixture, new Spec(3, 1000, 1000, false, 0, 0), 600);
        assertEquals(Outcome.DIVERGED, r.outcome());
    }
}
