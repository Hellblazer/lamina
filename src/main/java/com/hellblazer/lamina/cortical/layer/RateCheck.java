// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

/**
 * Optional explicit-Euler stability guard, off unless {@code -Dlamina.cortical.rateCheck=true}. A static final flag, so the check folds
 * away when off. A step throws when
 * <ul>
 *   <li>its rate or local decay rate is not finite;</li>
 *   <li>the one-sided bound {@code dt * lambda < 2} fails, where lambda is the local decay rate or an upper bound.
 *       Explicit Euler on {@code x' = -lambda x} contracts for {@code 0 < dt * lambda < 2}. The guard checks the
 *       upper limit for additive and shunting populations;</li>
 *   <li>a shunting population exceeds its increment cap. The default 1.5 is an engineering limit.
 *       A caller may widen the cap to the span of its shunting range. Additive populations have no increment cap.</li>
 * </ul>
 */
public final class RateCheck {

    /** Whether to compute the local decay rate and check the Euler step. */
    public static final boolean ON = Boolean.getBoolean("lamina.cortical.rateCheck");
    static final float BOUND = 1.5f; // engineering: default cap on a shunting increment
    static final float EULER_LIMIT = 2f; // engineering: upper limit of scalar explicit Euler contraction
    static final float SELF_COUPLING = 2f; // engineering: Q counts once as decay at fixed inputs and at most once more as its own x-derivative (x T_kk <= sum T_kj x_j)

    private RateCheck() {}

    /**
     * A decay rate bound for populations with non-negative self-inhibition: {@code gate (decay + e P + 2 Q) / timeScale}. At fixed inputs P and Q the shunting form's
     * rate is {@code -(decay + e P + Q) x + ...}. When Q sums the population's own activity (eq 21's s_k T-_kk term, with the cross terms
     * T-_kj s_j beside it), its derivative in x_k adds {@code (x_k + floor) T_kk}, which for a sum of non-negative terms and a floor of 0
     * is at most Q. So the full decay rate is at most {@code decay + e P + 2 Q}; the bound can only be too high, never too low.
     */
    static float lambda(float gate, float decay, float e, float p, float q, float timeScale) {
        return gate * ((decay + e * p + SELF_COUPLING * q) / timeScale);
    }

    /**
     * Checks a step with the default increment cap for shunting populations.
     *
     * @param rate   the rate the step applies, after the time scale and the rate gate
     * @param lambda the local decay rate or an upper bound, per unit time ({@link #lambda})
     * @param e      1 for a shunting population, 0 for an additive one
     */
    public static void check(float rate, float lambda, float dt, float e, int offset, int i, int b) {
        check(rate, lambda, dt, e != 0f, BOUND, offset, i, b);
    }

    /** Checks a shunting step, widening the default increment cap when its activity range has a larger span. */
    public static void checkShunting(float rate, float lambda, float dt, float span, int offset, int i, int b) {
        check(rate, lambda, dt, true, Math.max(BOUND, span), offset, i, b);
    }

    private static void check(float rate, float lambda, float dt, boolean shunting, float incrementLimit, int offset, int i, int b) {
        boolean finite = Float.isFinite(rate) && Float.isFinite(lambda);
        if (!finite || !(dt * lambda < EULER_LIMIT) || (shunting && !(Math.abs(rate * dt) <= incrementLimit))) {
            throw new IllegalStateException("Euler step: rate " + rate + ", decay rate " + lambda + ", dt " + dt + " (dt * decay rate " + dt * lambda
                                            + " must stay under " + EULER_LIMIT + (shunting ? ", increment " + rate * dt + " within " + incrementLimit : "")
                                            + ") at offset " + offset + " cell " + i + " member " + b);
        }
    }
}
