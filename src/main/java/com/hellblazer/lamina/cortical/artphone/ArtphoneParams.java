// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

/**
 * The parameters of one ARTPHONE run (Grossberg, Boardman and Cohen 1997, Journal of Experimental Psychology:
 * Human Perception and Performance 23, 481-503; RDR-108).
 *
 * <p>One model time unit is 10 ms (OR-1). {@code dt} and {@code nu} are in model units; {@code tauMs} is in ms, as
 * printed. A fixed gain g is eq 2 with chi = g and phi = 0, which {@link #withGain} makes.
 *
 * @param alpha     item passive decay, eq 1
 * @param beta      saturation of item and chunk activity, eqs 1 and 3
 * @param gamma     threshold of the item's signal to its chunk, eq 3
 * @param delta     chunk passive decay, eq 3
 * @param zeta      transmitter recovery rate, eqs 4 and 5
 * @param lambda    linear transmitter depletion, eq 6
 * @param mu        quadratic transmitter depletion, eq 6
 * @param kappa     strength of the off-surround of the inputs, eq 1
 * @param chi       baseline gain, eq 2; the whole gain when phi is 0
 * @param phi       strength of the rate in the gain, eq 2
 * @param eta       exponent of the rate in the gain, eq 2; only the printed 6 is built
 * @param tauMs     how long the rate estimator stays open after the last input, eq 10
 * @param nu        rate estimator's decay, eq 9
 * @param sigma     standard deviation of the detection noise (OR-8)
 * @param theta     detection threshold (OR-8)
 * @param amplitude input amplitude (OR-3)
 * @param epsilon   the input above which the estimator is open, eq 10; above 0 and at most the amplitude (OR-3)
 * @param dt        the explicit Euler step (OR-2)
 */
public record ArtphoneParams(float alpha, float beta, float gamma, float delta, float zeta, float lambda, float mu,
                             float kappa, float chi, float phi, int eta, float tauMs, float nu, float sigma,
                             float theta, float amplitude, float epsilon, float dt) {

    /** Milliseconds in one model time unit. */
    public static final int MS_PER_UNIT = 10; // OR-1
    /** The step, in model units: 0.05 ms. */
    public static final float DT = 0.005f; // OR-2
    /** The only exponent of eq 2 that is built. */
    public static final int ETA = 6; // eq 2 p. 490
    /** Slack, in steps, for a float dt when a duration is turned into a step count. */
    private static final double STEP_SLACK = 1e-3; // engineering: float dt rounding in a step count

    public ArtphoneParams {
        float sum = alpha + beta + gamma + delta + zeta + lambda + mu + kappa + chi + phi + tauMs + nu + sigma + theta
                    + amplitude + epsilon + dt;
        if (!Float.isFinite(sum) || !(alpha > 0f) || !(beta > 0f) || !(gamma >= 0f) || !(delta > 0f) || !(zeta > 0f)
            || !(lambda >= 0f) || !(mu >= 0f) || !(kappa >= 0f) || !(chi > 0f) || !(phi >= 0f) || !(tauMs > 0f)
            || !(nu > 0f) || !(sigma >= 0f) || !(theta > 0f) || !(dt > 0f)) {
            throw new IllegalArgumentException("alpha " + alpha + ", beta " + beta + ", gamma " + gamma + ", delta "
                                               + delta + ", zeta " + zeta + ", lambda " + lambda + ", mu " + mu
                                               + ", kappa " + kappa + ", chi " + chi + ", phi " + phi + ", tau " + tauMs
                                               + ", nu " + nu + ", sigma " + sigma + ", theta " + theta + ", dt " + dt);
        }
        if (eta != ETA) {
            throw new IllegalArgumentException("eta " + eta + ": only the printed " + ETA + " is built");
        }
        if (!(epsilon > 0f) || !(epsilon <= amplitude)) {
            throw new IllegalArgumentException("epsilon " + epsilon + " must be above 0 and at most the amplitude "
                                               + amplitude);
        }
    }

    /** The Fig. 10 set, with kappa of OR-4 and the fixed gain 1.1; also the set of Figs. 12 and 13. */
    public static ArtphoneParams fig10() {
        return new ArtphoneParams(
            0.5f, // Fig 10 p. 492: alpha
            1f, // Fig 10 p. 492: beta
            0.1f, // Fig 10 p. 492: gamma
            0.28f, // Fig 10 p. 492: delta
            0.1f, // Fig 10 p. 492: zeta
            0.1f, // Fig 10 p. 492: lambda
            2f, // Fig 10 p. 492: mu
            100f, // OR-4: kappa
            1.1f, // Fig 10 p. 492: fixed gain
            0f, // Fig 10 p. 492: fixed gain, so no rate term
            ETA,
            350f, // Fig 7 p. 488: tau in ms; sets the trial length, no effect on w and u at a fixed gain
            0.005f, // Fig 7 p. 488: nu; no effect at a fixed gain
            0.06f, // Fig 7 p. 488: sigma
            0.2f, // Fig 12 p. 494: theta of Figs 12 and 13
            0.1f, // OR-3: input amplitude
            0.05f, // OR-3: epsilon, any value above 0 and at most the amplitude
            DT);
    }

    /** The Fig. 15 set: Fig. 10 with gamma 0.097 and theta 0.22, at the fixed gain {@code gain}. */
    public static ArtphoneParams fig15(float gain) {
        ArtphoneParams p = fig10();
        float gamma = 0.097f; // Fig 15 p. 496
        float theta = 0.22f; // Fig 15 p. 496
        return new ArtphoneParams(p.alpha, p.beta, gamma, p.delta, p.zeta, p.lambda, p.mu, p.kappa, gain, p.phi, p.eta,
                                  p.tauMs, p.nu, p.sigma, theta, p.amplitude, p.epsilon, p.dt);
    }

    /** The Fig. 7 set of the Repp simulations, with the gain following the rate (eq 2). */
    public static ArtphoneParams fig7() {
        return new ArtphoneParams(
            0.5f, // Fig 7 p. 488: alpha
            1f, // Fig 7 p. 488: beta
            0.097f, // Fig 7 p. 488: gamma
            0.28f, // Fig 7 p. 488: delta
            0.11f, // Fig 7 p. 488: zeta
            0.1f, // Fig 7 p. 488: lambda
            2.2f, // Fig 7 p. 488: mu
            100f, // Fig 7 p. 488: kappa
            1f, // Fig 7 p. 488: chi
            5e-4f, // Fig 7 p. 488: phi
            ETA,
            350f, // Fig 7 p. 488: tau in ms
            0.005f, // Fig 7 p. 488: nu
            0.06f, // Fig 7 p. 488: sigma
            0.22f, // Fig 7 p. 488: theta
            0.1f, // OR-3: input amplitude
            0.05f, // OR-3: epsilon, any value above 0 and at most the amplitude
            DT);
    }

    /** The same set at the fixed gain {@code gain}. */
    public ArtphoneParams withGain(float gain) {
        return new ArtphoneParams(alpha, beta, gamma, delta, zeta, lambda, mu, kappa, gain, 0f, eta, tauMs, nu, sigma,
                                  theta, amplitude, epsilon, dt);
    }

    /** The same set at another step, for the halving check of OR-2. */
    public ArtphoneParams withDt(float step) {
        return new ArtphoneParams(alpha, beta, gamma, delta, zeta, lambda, mu, kappa, chi, phi, eta, tauMs, nu, sigma,
                                  theta, amplitude, epsilon, step);
    }

    /** The number of steps in {@code ms} milliseconds; refused when it is not a whole number of steps (OR-3). */
    public int steps(double ms) {
        double exact = ms / (MS_PER_UNIT * (double) dt);
        long whole = Math.round(exact);
        if (!(ms >= 0) || Math.abs(exact - whole) > STEP_SLACK) {
            throw new IllegalArgumentException(ms + " ms is " + exact + " steps of " + dt);
        }
        return Math.toIntExact(whole);
    }
}
