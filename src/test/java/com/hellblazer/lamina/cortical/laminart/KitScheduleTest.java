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
        assertEquals(4321 * (double) LaminartGateRuns.DT, KitSchedule.time(4321, 2), 0, "K = 2's time is n times the double of the float DT, as the old drive had it");
        assertEquals(2500.0000372529, KitSchedule.time(25000, 2), 1e-9, "the old drive's value at the cap: 25000 steps of 0.10000000149");
        assertNotEquals(2500.0, KitSchedule.time(25000, 2), 0, "not the float product, which reads 2500.0");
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
     * The rate {@code drive} hands its stop predicate is the largest |dz| over both areas divided by the dt of that step: at K = 12's
     * step 20 that is 0.0125, not 0.1 (a division by the run dt would read it eight times too small). Computed by hand on a second kit.
     */
    @Test
    void theRateDriveReportsIsPerUnitTimeOverTheDtOfTheStep() {
        var line = Rdr101Calibration.lineScene(Rdr101CalibrationTest.SMALL);
        var seen = new double[1];
        var driven = new Kit(LaminartCapability.parse(K12), line, 0, 0, 0);
        LaminartCapabilityKit.drive(driven, 5.0, -1, (kit, rate) -> {
            seen[0] = rate;
            return true; // asked at step 20, in the warm-up
        });
        var hand = new Kit(LaminartCapability.parse(K12), line, 0, 0, 0);
        float[] prev = new float[2 * hand.nk];
        for (int step = 0; step < 20; step++) {
            for (int i = 0; i < hand.nk; i++) {
                prev[i] = hand.s1()[hand.z1 + i];
                prev[hand.nk + i] = hand.s2()[hand.z2 + i];
            }
            hand.circ.step((float) KitSchedule.WARM_DT);
        }
        double dz = 0;
        for (int i = 0; i < hand.nk; i++) {
            dz = Math.max(dz, Math.max(Math.abs((double) hand.s1()[hand.z1 + i] - prev[i]), Math.abs((double) hand.s2()[hand.z2 + i] - prev[hand.nk + i])));
        }
        assertTrue(dz > 0, "the circuit moves at step 20");
        assertEquals(dz / (float) KitSchedule.WARM_DT, seen[0], 0, "per unit time over the step's own dt");
        assertNotEquals(dz / LaminartGateRuns.DT, seen[0], 1e-9 * dz, "not over the run dt");
    }

    /**
     * The Euler margin of the s equation (eq 21, delta_s 2.5) at dt 0.1 right after the warm-up from u0.9, the start whose first step is the
     * tightest, on the 12 x 52 line scene: the step bound dt delta_s (1 + 2 sum T- s), the sum read from the circuit's scratch, must stay under
     * 2 (a bound above 2 is a period-2 Euler cycle, which RateCheck's 1.5 does not see as a growing step). Measured 1.62 in V1 and 1.66 in V2;
     * the test asks for under 1.8 and prints the values.
     */
    @Test
    void theSEquationsEulerBoundStaysUnderTwoRightAfterTheWarmUp() {
        var cfg = Rdr101Calibration.Config.DEFAULT;
        Kit k = Rdr101Calibration.startKit(LaminartCapability.parse(K12), Rdr101Calibration.lineScene(cfg), Rdr101Calibration.uniform(.9));
        int o1 = k.circ.scratchOffsets()[6], o2 = k.circ.v2ScratchOffsets()[4]; // sum T- s of V1 and of V2
        for (int n = 0; n <= KitSchedule.WARM_STEPS; n++) k.circ.step((float) KitSchedule.dt(n, P12)); // the 40 steps of the warm-up and the first at 0.1
        double v1 = 0, v2 = 0;
        for (int i = 0; i < k.nk; i++) {
            v1 = Math.max(v1, KitSchedule.RUN_DT * LaminartCircuit.DELTA_S * (1 + 2 * k.circ.v1().scratch()[o1 + i]));
            v2 = Math.max(v2, KitSchedule.RUN_DT * LaminartCircuit.DELTA_S * (1 + 2 * k.circ.v2().scratch()[o2 + i]));
        }
        System.out.printf("s equation Euler bound dt delta_s (1 + 2 T- s) after the warm-up from u0.9, 12 x 52 line: V1 %.3f V2 %.3f (limit 2)%n", v1, v2);
        assertTrue(v1 > 0.5 && v2 > 0.5, "the bound is read from a live circuit");
        assertTrue(v1 < 1.8 && v2 < 1.8, "V1 " + v1 + " V2 " + v2);
    }

    /**
     * lamina-82r.22: the guard's premise is the Euler stability condition of each population, dt times its decay rate under 2, and not that a
     * step stays within 1.5 (false for the additive s, which reaches about 7). K = 12, 12 x 52 line, the uniform starts and speckle 0, the
     * first 40 steps at dt 0.1 from step 0, no warm-up, the guard on: none throws. s's bound dt delta_s (1 + 2 sum T- s) is read from the
     * circuit and printed with the first step's largest move of s. Before the H mass and front-end drive corrections (7f8dc31) the first step
     * from u0.9 moved s by 4.4 to 5.2, past the old premise's 1.5 and well inside the Euler condition; it now moves it by 0.945 (V1).
     */
    @Test
    void theCorrectedGuardAcceptsTheFirstStepsWithoutTheWarmUp() {
        assertTrue(Boolean.getBoolean("lamina.cortical.rateCheck"), "-Dlamina.cortical.rateCheck=true (pom surefire)");
        var cfg = Rdr101Calibration.Config.DEFAULT;
        var line = Rdr101Calibration.lineScene(cfg);
        var starts = new java.util.ArrayList<Rdr101Calibration.Start>();
        for (double level : Rdr101Calibration.LEVELS) starts.add(Rdr101Calibration.uniform(level));
        starts.add(Rdr101Calibration.speckle(0));
        double widest = 0, firstStep = 0, bound = 0;
        for (var s : starts) {
            Kit k = Rdr101Calibration.startKit(LaminartCapability.parse(K12), line, s);
            int os = k.circ.stateOffsets()[4], t1 = k.circ.scratchOffsets()[6], t2 = k.circ.v2ScratchOffsets()[4];
            float[] before = java.util.Arrays.copyOfRange(k.s1(), os, os + k.nk);
            for (int n = 0; n < 40; n++) {
                k.circ.step((float) KitSchedule.RUN_DT);
                if (n == 0) {
                    double moved = 0;
                    for (int i = 0; i < k.nk; i++) moved = Math.max(moved, Math.abs(k.s1()[os + i] - before[i]));
                    System.out.printf("%s: first step moves s by %.3f%n", s.id(), moved);
                    widest = Math.max(widest, moved);
                    if (s.id().equals("u0.9")) firstStep = moved;
                }
                for (int i = 0; i < k.nk; i++) {
                    bound = Math.max(bound, KitSchedule.RUN_DT * LaminartCircuit.DELTA_S * (1 + 2 * Math.max(k.circ.v1().scratch()[t1 + i], k.circ.v2().scratch()[t2 + i])));
                }
            }
        }
        System.out.printf("no warm-up, 40 steps at dt 0.1, guard on: no trip; s's dt delta_s (1 + 2 sum T- s) at most %.3f (limit 2)%n", bound);
        assertTrue(firstStep > 0, "the first step moves s: " + firstStep);
        assertTrue(bound > 0.5 && bound < 2, "s is Euler-stable with margin: " + bound);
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
        var runs = new java.util.ArrayList<Runnable>(); // 14 independent circuits, run three at a time: each retains 0.5 to 0.7 GB and allocates several GB while it is built, and eight at once overran a 4 GB heap on chas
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
        var pool = java.util.concurrent.Executors.newFixedThreadPool(3);
        try {
            var done = new java.util.ArrayList<java.util.concurrent.Future<?>>();
            for (var r : runs) done.add(pool.submit(r));
            for (var f : done) {
                try {
                    f.get(); // a trip or a failed assertion in any run is rethrown here
                } catch (java.util.concurrent.ExecutionException e) {
                    if (e.getCause() instanceof Error err) throw err;
                    throw new IllegalStateException(e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(e);
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
