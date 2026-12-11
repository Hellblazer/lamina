// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * The Euler step schedule of a kit settle (RDR-101, lamina-82r.10). At K = 2 every step is {@link LaminartGateRuns#DT}, 0.1. At
 * K = 12 a settle takes its first {@link #WARM_STEPS} steps at {@link #WARM_DT} (half a time unit in all) and then continues at 0.1.
 *
 * <p>Why. After the H rescale per target plane (d991bf8) the K = 12 circuit's first Euler step at dt 0.1 moves V1's s (eq 21,
 * delta_s 2.5) past {@code RateCheck.BOUND} 1.5, which every surefire run turns on, from the uniform starts u0.4, u0.67 and u0.9
 * and from some speckle starts. The largest dt at which the first step stays within the bound is 0.0771 (u0.4), 0.0260 (u0.67)
 * and 0.0166 (u0.9); dt 0.025 is not enough for u0.9, 0.0125 is. The equations, the parameters and the guard are as before: this is
 * an engineered departure in the integration schedule only, and the guard stays on for every step.
 *
 * <p>A settle is a run from a set state: the start family, a scene from rest, a scene after its stimulus changed ({@link
 * LaminartCapabilityKit#drive}). Runs that step small perturbations around a settled state ({@link KitStepper}, the power iteration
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
    static final double WARM_DT = 0.0125; // engineering: under 0.0166, the largest dt at which u0.9's first step is within RateCheck.BOUND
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
