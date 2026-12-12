// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.Kit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-82r.22: a K = 12 settle steps at dt 0.1 from its first step (the 40-step warm-up at 0.0125 of lamina-82r.10 is removed), with
 * {@link RateCheck} on (surefire sets it). The corrected guard takes the Euler stability condition of each population (dt times its decay
 * rate under 2), and at dt 0.1 the s equation's bound is 0.33 to 0.63 over the first 30 steps of all 14 starts, so nothing in the start
 * family trips it. These are the proofs that stood in {@code KitScheduleTest}.
 */
class KitStepGuardTest {

    static final String K2 = Rdr101CalibrationTest.K2, K12 = Rdr101CalibrationTest.K12;

    @Test
    void theGuardIsOnSoTheRunsBelowAreChecked() {
        assertTrue(Boolean.getBoolean("lamina.cortical.rateCheck"), "-Dlamina.cortical.rateCheck=true (pom surefire)");
    }

    /** {@code drive} at any K takes n steps of dt 0.1 and reports n times the double of the float DT, the K = 2 record's time. */
    @Test
    void driveStepsEveryKitAtTenthsFromTheFirstStepAndReportsItsTime() {
        for (String spec : new String[] {K2, K12}) {
            var line = Rdr101Calibration.lineScene(Rdr101CalibrationTest.SMALL);
            var driven = new Kit(LaminartCapability.parse(spec), line, 0, 0, 0);
            var run = LaminartCapabilityKit.drive(driven, 4.5, -1, null); // a negative tolerance is never met: it runs to the cap
            assertFalse(run.converged() || run.diverged(), spec);
            var hand = new Kit(LaminartCapability.parse(spec), line, 0, 0, 0);
            for (int i = 0; i < 45; i++) hand.circ.step(LaminartGateRuns.DT);
            assertArrayEquals(hand.s1(), driven.s1(), 0f, spec + " V1");
            assertArrayEquals(hand.s2(), driven.s2(), 0f, spec + " V2");
            assertEquals(45 * (double) LaminartGateRuns.DT, run.t(), 0, spec);
        }
        assertEquals(2500.0000372529, 25000 * (double) LaminartGateRuns.DT, 1e-9, "a cap of 2500 is 25000 steps at every K, and the K = 2 record's time at the cap");
    }

    /**
     * lamina-82r.22: the guard's premise is the Euler stability condition of each population, dt times its decay rate under 2, and not that a
     * step stays within 1.5 (false for the additive s, which reaches about 7). K = 12, 12 x 52 line, the uniform starts and speckle 0, the
     * first 40 steps at dt 0.1 from step 0, the guard on: none throws. s's bound dt delta_s (1 + 2 sum T- s) is read from the
     * circuit and printed with the first step's largest move of s. Before the H mass and front-end drive corrections (7f8dc31) the first step
     * from u0.9 moved s by 4.4 to 5.2, past the old premise's 1.5 and well inside the Euler condition; it now moves it by 0.945 (V1).
     */
    @Test
    void theCorrectedGuardAcceptsTheFirstStepsAtDtPointOne() {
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
                k.circ.step(LaminartGateRuns.DT);
                if (n == 0) {
                    double moved = 0;
                    for (int i = 0; i < k.nk; i++) moved = Math.max(moved, Math.abs(k.s1()[os + i] - before[i]));
                    System.out.printf("%s: first step moves s by %.3f%n", s.id(), moved);
                    widest = Math.max(widest, moved);
                    if (s.id().equals("u0.9")) firstStep = moved;
                }
                for (int i = 0; i < k.nk; i++) {
                    bound = Math.max(bound, LaminartGateRuns.DT * LaminartCircuit.DELTA_S * (1 + 2 * Math.max(k.circ.v1().scratch()[t1 + i], k.circ.v2().scratch()[t2 + i])));
                }
            }
        }
        System.out.printf("no warm-up, 40 steps at dt 0.1, guard on: no trip; s's dt delta_s (1 + 2 sum T- s) at most %.3f (limit 2)%n", bound);
        assertTrue(firstStep > 0, "the first step moves s: " + firstStep);
        assertTrue(bound > 0.5 && bound < 2, "s is Euler-stable with margin: " + bound);
    }

    /**
     * The probe set that tripped: the uniform starts and C1's speckle starts, on the 12 x 36 blank and 12 x 52 line lattices, at K = 12
     * with the guard on, 640 steps each at dt 0.1 from the first. A trip throws out of the step, so reaching the end is the check.
     */
    @Test
    void theStartsThatTrippedTheGuardRunSixHundredAndFortySteps() {
        var st = LaminartCapability.parse(K12);
        double capT = 640 * (double) LaminartGateRuns.DT; // 64 time units
        assertEquals(640, Math.round(capT / LaminartGateRuns.DT));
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
