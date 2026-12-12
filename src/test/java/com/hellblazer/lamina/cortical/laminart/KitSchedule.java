// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * The Euler step schedule of a kit settle (RDR-101, lamina-82r.10). At K = 2 every step is {@link LaminartGateRuns#DT}, 0.1. At
 * K = 12 a settle takes its first {@link #WARM_STEPS} steps at {@link #WARM_DT} (half a time unit in all) and then continues at 0.1.
 *
 * <p>Why. After the H rescale per target plane (d991bf8) the K = 12 circuit's first Euler step at dt 0.1 from V1's start moved s (eq 21,
 * delta_s 2.5) by 3.3 to 5.2 from the uniform starts, past the 1.5 that {@code RateCheck} then took as the largest step. That bound's
 * premise (a step past 1.5 leaves [-1, 1]) is false for the additive populations m and s, which are not bounded by 1 (s reaches about 7),
 * and lamina-82r.22 replaced it with the Euler stability condition of each population: dt times the decay rate under 2. s's decay rate
 * bound is delta_s (1 + 2 sum T- s), and at dt 0.1 it is 0.33 to 0.63 over the first 30 steps of all 14 starts (0.51 to 1.30 before 7f8dc31), with no warm-up
 * ({@link KitScheduleTest#theCorrectedGuardAcceptsTheFirstStepsWithoutTheWarmUp}). The corrected guard does not need the warm-up.
 *
 * <p>The warm-up code stays until it is decided whether to remove it. The first-step overshoot was driven by H's total mass over the source
 * planes (3.4 to 5.6 times the print's, the LAMINART audit, 2026-12-12), and the correction to H's mass and the front end's per-plane drive
 * has landed (7f8dc31): the first step from u0.9 now moves s by 0.945 in V1 and 0.804 in V2 where it moved 4.38 and 5.19, under 1.5 as well as under
 * the Euler condition. The equations, the parameters and the guard are as before: this is an engineered departure in the integration schedule only.
 *
 * <p>A settle is a run from a set state: the start family, a scene from rest, a scene after its stimulus changed ({@link
 * LaminartCapabilityKit#drive}). Runs that step small perturbations around a settled state ({@link KitRateField}, the power iteration
 * of {@link Rdr101Spectrum}, C1's decay run) keep dt 0.1 and take no warm-up: nothing in them starts from a set state.
 *
 * <p>Time. A cap stays in time units. The warm-up covers the first half time unit in 40 steps where 0.1 would take 5, so a K = 12
 * settle takes 35 steps more than at K = 2: a cap of 2500 is 25035 steps. The simulated time after n steps is
 * {@code 40 * 0.0125 + (n - 40) * 0.1} in double (n * 0.0125 while n is under 40), not n * dt. At K = 2 it is {@code n * (double) DT}, the
 * float DT widened, as before, so a K = 2 record is unchanged.
 */
final class KitSchedule {

    private KitSchedule() {}

    /** The orientation count that takes the warm-up. */
    static final int WARM_PLANES = LaminartOrientations.TWELVE_ORIENTATIONS;
    static final int WARM_STEPS = 40; // engineering: 40 steps at 0.0125 are half a time unit, long enough to carry a start off its first-step overshoot
    static final double WARM_DT = 0.0125; // engineering: under 0.0166, the largest dt at which u0.9's first step stayed within the 1.5 that RateCheck used to take as the largest step
    static final double RUN_DT = 0.1; // 095-phase0 Step 3: dt 0.1, set by the stiffness rule (LaminartGateRuns.DT is this as a float)

    /** Whether a settle at this many orientation planes takes the warm-up. */
    static boolean warm(int planes) { return planes == WARM_PLANES; }

    /** The dt of step {@code index} (0 based) of a settle at {@code planes} orientation planes. */
    static double dt(long index, int planes) {
        if (!warm(planes)) return LaminartGateRuns.DT;
        return index < WARM_STEPS ? WARM_DT : RUN_DT;
    }

    /** The simulated time after {@code n} steps of a settle. */
    static double time(long n, int planes) {
        if (!warm(planes)) return n * (double) LaminartGateRuns.DT; // the float DT widened, as the kit's record has always had it: 25000 steps read 2500.0000373
        return Math.min(n, WARM_STEPS) * WARM_DT + Math.max(n - WARM_STEPS, 0) * RUN_DT;
    }

    /** The number of steps that cover {@code capT} time units. */
    static long steps(double capT, int planes) {
        if (!warm(planes)) return Math.round(capT / LaminartGateRuns.DT);
        double warmT = WARM_STEPS * WARM_DT;
        return capT <= warmT ? Math.round(capT / WARM_DT) : WARM_STEPS + Math.round((capT - warmT) / RUN_DT);
    }
}
