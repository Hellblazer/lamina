// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.Kit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-82r.10: the warm-up schedule of a K = 12 settle ({@link KitSchedule}), that {@link LaminartCapabilityKit#drive} takes it,
 * that K = 2 never does, and that the start family that tripped RateCheck's bound at the first step now runs past the warm-up with
 * the guard on (surefire sets it).
 */
class KitScheduleTest {

    static final String K2 = Rdr101CalibrationTest.K2, K12 = Rdr101CalibrationTest.K12;
    static final int P12 = LaminartOrientations.TWELVE_ORIENTATIONS;

    @Test
    void theGuardIsOnSoTheRunsBelowAreChecked() {
        assertTrue(Boolean.getBoolean("lamina.cortical.rateCheck"), "-Dlamina.cortical.rateCheck=true (pom surefire)");
    }

    @Test
    void aTwelvePlaneSettleTakesFortyStepsAtAnEighthOfADtThenATenth() {
        for (int i = 0; i < 40; i++) assertEquals(0.0125, KitSchedule.dt(i, P12), 0, "step " + i);
        for (int i : new int[] {40, 41, 100, 25034}) assertEquals(0.1, KitSchedule.dt(i, P12), 0, "step " + i);
        assertEquals((float) 0.1, (float) KitSchedule.dt(40, P12), 0, "the float the kit takes is the K = 2 step");
    }

    @Test
    void aTwoPlaneSettleNeverTakesTheWarmUp() {
        for (int i = 0; i < 200; i++) assertEquals(LaminartGateRuns.DT, (float) KitSchedule.dt(i, 2), 0, "step " + i);
        assertFalse(KitSchedule.warm(2));
        assertTrue(KitSchedule.warm(P12));
        assertEquals(25000, KitSchedule.steps(2500, 2), "a cap of 2500 is 25000 steps at K = 2, as it always was");
        assertEquals(1500, KitSchedule.time(15000, 2) - 0, 1e-3);
        assertEquals((double) (4321 * LaminartGateRuns.DT), KitSchedule.time(4321, 2), 0, "K = 2's time is n * DT in float, unchanged");
    }

    @Test
    void theSimulatedTimeIsADoubleSumNotNTimesDt() {
        assertEquals(0, KitSchedule.time(0, P12), 0);
        assertEquals(7 * 0.0125, KitSchedule.time(7, P12), 0);
        assertEquals(0.5, KitSchedule.time(40, P12), 1e-15);
        for (long n : new long[] {41, 640, 25035}) {
            assertEquals(40 * 0.0125 + (n - 40) * 0.1, KitSchedule.time(n, P12), 0, "n = " + n);
        }
        assertNotEquals(25035 * 0.1, KitSchedule.time(25035, P12), 1, "n * dt would be 2503.5, not 2500");
        assertEquals(2500, KitSchedule.time(25035, P12), 1e-9);
    }

    @Test
    void aCapStaysInTimeUnitsAndTheStepCountGrowsByThirtyFive() {
        assertEquals(25035, KitSchedule.steps(2500, P12));
        assertEquals(20035, KitSchedule.steps(2000, P12));
        assertEquals(15035, KitSchedule.steps(1500, P12));
        assertEquals(45, KitSchedule.steps(1.0, P12));
        assertEquals(20, KitSchedule.steps(0.25, P12), "a cap inside the warm-up is steps of 0.0125");
        for (double cap : new double[] {2, 20, 61, 1500, 2500}) {
            assertEquals(cap, KitSchedule.time(KitSchedule.steps(cap, P12), P12), 1e-9, "cap " + cap);
            assertEquals(35, KitSchedule.steps(cap, P12) - KitSchedule.steps(cap, 2), "cap " + cap);
        }
    }

    /** The kit on the small line scene stepped by hand, {@code n} steps of the dts given. */
    static float[][] stepped(String spec, int n, java.util.function.IntToDoubleFunction dt) {
        var k = new Kit(LaminartCapability.parse(spec), Rdr101Calibration.lineScene(Rdr101CalibrationTest.SMALL), 0, 0, 0);
        for (int i = 0; i < n; i++) k.circ.step((float) dt.applyAsDouble(i));
        return new float[][] {k.s1().clone(), k.s2().clone()};
    }

    static float[][] driven(String spec, double capT) {
        var k = new Kit(LaminartCapability.parse(spec), Rdr101Calibration.lineScene(Rdr101CalibrationTest.SMALL), 0, 0, 0);
        var run = LaminartCapabilityKit.drive(k, capT, -1, null); // a negative tolerance is never met: it runs to the cap
        assertFalse(run.converged() || run.diverged());
        return new float[][] {k.s1().clone(), k.s2().clone(), {(float) run.t()}};
    }

    @Test
    void driveStepsATwelvePlaneKitAtTheScheduleAndReportsItsTime() {
        var got = driven(K12, 1.0); // 45 steps: 40 at 0.0125, 5 at 0.1
        var want = stepped(K12, 45, i -> i < 40 ? 0.0125 : 0.1);
        assertArrayEquals(want[0], got[0], 0f, "V1");
        assertArrayEquals(want[1], got[1], 0f, "V2");
        assertEquals(KitSchedule.time(45, P12), got[2][0], 1e-6);
        var flat = stepped(K12, 45, i -> 0.1);
        assertFalse(java.util.Arrays.equals(flat[0], got[0]), "the schedule is not 45 steps of 0.1");
    }

    @Test
    void driveStepsATwoPlaneKitAtTenthsOnly() {
        var got = driven(K2, 4.5); // 45 steps
        var want = stepped(K2, 45, i -> LaminartGateRuns.DT);
        assertArrayEquals(want[0], got[0], 0f, "V1");
        assertArrayEquals(want[1], got[1], 0f, "V2");
        assertEquals((float) (45 * LaminartGateRuns.DT), got[2][0], 0f);
    }

    /**
     * The probe set that tripped: the uniform starts and C1's speckle starts, on the 12 x 36 blank and 12 x 52 line lattices, at K = 12
     * with the guard on, 640 steps each (the 40 of the warm-up and 600 past it). A trip throws out of the step, so reaching the end is the check.
     */
    @Test
    void theStartsThatTrippedTheGuardRunSixHundredStepsPastTheWarmUpWithItOn() {
        var st = LaminartCapability.parse(K12);
        double capT = KitSchedule.time(640, P12); // 60.5 time units
        assertEquals(640, KitSchedule.steps(capT, P12));
        var cfg = Rdr101Calibration.Config.DEFAULT;
        var scenes = new Scene.Raster[] {Rdr101Calibration.blankScene(cfg), Rdr101Calibration.lineScene(cfg)};
        assertEquals(12 * 36, scenes[0].rows() * scenes[0].cols());
        assertEquals(12 * 52, scenes[1].rows() * scenes[1].cols());
        var starts = new java.util.ArrayList<Rdr101Calibration.Start>();
        for (double level : Rdr101Calibration.LEVELS) starts.add(Rdr101Calibration.uniform(level));
        for (int idx = 0; idx < 4; idx++) starts.add(Rdr101Calibration.speckle(idx));
        var runs = new java.util.ArrayList<Runnable>(); // 14 independent circuits: run them across the cores
        for (var scene : scenes) {
            for (var s : starts) {
                runs.add(() -> {
                    var run = LaminartCapabilityKit.drive(Rdr101Calibration.startKit(st, scene, s), capT, -1, null);
                    String what = s.id() + " on " + scene.rows() + "x" + scene.cols();
                    assertFalse(run.diverged(), what);
                    assertEquals(capT, run.t(), 1e-9, what + ": ran every step");
                });
            }
        }
        runs.parallelStream().forEach(Runnable::run); // a trip or a failed assertion in any run is rethrown here
    }
}
