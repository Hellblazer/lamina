// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

/**
 * Optional explicit-Euler stability guard, off unless {@code -Dlamina.cortical.rateCheck=true}. A static final flag, so the check folds
 * away when off. A step throws when
 * <ul>
 *   <li>its rate is not a number or is infinite;</li>
 *   <li>the local Euler stability condition fails: {@code dt * lambda >= 2}, where lambda is the decay rate of the population's own
 *       equation at the state it steps from ({@link #check}). Explicit Euler on {@code x' = -lambda x} contracts only for
 *       {@code dt * lambda < 2}; between 1 and 2 it oscillates down, past 2 it grows. This holds for every population, additive or
 *       shunting;</li>
 *   <li>a shunting population ({@code e = 1}) moves by more than {@link #BOUND}. Its equation keeps it between {@code -floor} and
 *       {@code ceiling}, both at most 1, so an increment past 1.5 has left that range. An additive population ({@code e = 0}) has no
 *       such range (the s of the LAMINART circuit reaches about 7), so it takes the stability condition alone.</li>
 * </ul>
 */
final class RateCheck {

    static final boolean ON = Boolean.getBoolean("lamina.cortical.rateCheck");
    static final float BOUND = 1.5f; // engineering: a shunting population (ceiling and floor at most 1) that steps by > 1.5 has left [-floor, ceiling]
    static final float EULER_LIMIT = 2f; // engineering: explicit Euler on x' = -lambda x is stable for dt lambda < 2
    static final float SELF_COUPLING = 2f; // engineering: Q counts once as decay at fixed inputs and at most once more as its own x-derivative (x T_kk <= sum T_kj x_j)

    private RateCheck() {}

    /**
     * The decay rate bound {@link #check} takes: {@code gate (decay + e P + 2 Q) / timeScale}. At fixed inputs P and Q the shunting form's
     * rate is {@code -(decay + e P + Q) x + ...}. When Q sums the population's own activity (eq 21's s_k T-_kk term, with the cross terms
     * T-_kj s_j beside it), its derivative in x_k adds {@code (x_k + floor) T_kk}, which for a sum of non-negative terms and a floor of 0
     * is at most Q. So the full decay rate is at most {@code decay + e P + 2 Q}; the bound can only be too high, never too low.
     */
    static float lambda(float gate, float decay, float e, float p, float q, float timeScale) {
        return gate * ((decay + e * p + SELF_COUPLING * q) / timeScale);
    }

    /**
     * @param rate   the rate the step applies, after the time scale and the rate gate
     * @param lambda the decay rate bound of this state, per unit time ({@link #lambda})
     * @param e      1 for a shunting population, 0 for an additive one
     */
    static void check(float rate, float lambda, float dt, float e, int offset, int i, int b) {
        boolean finite = Float.isFinite(rate) && Float.isFinite(lambda);
        if (!finite || !(dt * lambda < EULER_LIMIT) || (e != 0f && !(Math.abs(rate * dt) <= BOUND))) { // NaN fails each comparison, so it throws too
            throw new IllegalStateException("Euler step: rate " + rate + ", decay rate " + lambda + ", dt " + dt + " (dt * decay rate " + dt * lambda
                                            + " must stay under " + EULER_LIMIT + (e != 0f ? ", increment " + rate * dt + " within " + BOUND : "") + ") at offset "
                                            + offset + " cell " + i + " member " + b);
        }
    }
}
