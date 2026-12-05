// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

/**
 * Shunting competitive network — K&G 2014 Eq(2), with the optional recurrent
 * on-center term and power signal of RDR-086 D1.
 *
 * <p>Default ODE (both options off, the behaviour every pre-RDR-086 caller
 * relies on):
 * dx_i/dt = -A*x_i + (B - x_i)*I_i - (x_i + C) * sum_{j!=i} f(x_j)
 *
 * <p>Full ODE (recurrent on-center on, signal exponent p):
 * dx_i/dt = -A*x_i + (B - x_i)*(I_i + f(x_i)) - (x_i + C) * sum_{j!=i} f(x_j),
 * f(x) = max(0, x)^p
 *
 * <p>Where:
 * <ul>
 *   <li>A: passive decay rate (default 0.7)</li>
 *   <li>B: upper saturation bound (default 1.0)</li>
 *   <li>C: lower saturation depth (default 0.0)</li>
 *   <li>I_i: excitatory input to node i</li>
 *   <li>f(x) = max(0, x)^p — half-wave rectification raised to the signal
 *       exponent p ({@link #signalExponent}, default 1: linear)</li>
 *   <li>(B - x_i) f(x_i): recurrent on-center self-excitation, present only
 *       when {@link #recurrentOnCenter} is set</li>
 * </ul>
 *
 * <p>Properties:
 * <ul>
 *   <li>Winner-take-all via off-surround lateral inhibition</li>
 *   <li>Primacy gradient: earlier-activated nodes dominate</li>
 *   <li>Activity bounded in [-C, B]</li>
 * </ul>
 *
 * <h2>RDR-086 and the category read</h2>
 *
 * <p>The on-center term and the power signal were added for RDR-086 D1, which
 * first placed the System One category read on this recurrent field. The A1
 * solver test falsified that placement: with the exponent in the signal the
 * field meets the IG CAM closed form at p = 1 only, and with the exponent in
 * the input map it tracks the closed form only as the input gain vanishes
 * (share error 0.15 at gain 1, 1.7e-3 at 1e-4, where the field is a
 * pass-through), because at A = B and linear signal the equilibrium is
 * x_i = B I_i / (X + I_i), X = sum_j x_j, not proportional to I_i; with
 * A &lt; B the field self-sustains X near B - A whatever the input (Grossberg
 * 1973, the stored pattern). The category read is therefore the feedforward
 * field {@code com.hellblazer.lamina.dynamics.systemone.CategoryField} at its
 * closed form (ART_rdr/086-research-39). The two options stay here, tested
 * at their fixed point, for callers that want recurrent contrast enhancement.
 *
 * <p><b>Dimension.</b> The field is fixed-size at construction. A caller
 * whose category count grows online (FuzzyART recruiting) constructs the
 * field at a declared capacity and feeds zero input on the unrecruited
 * nodes, or reallocates outside the integration loop; nothing here resizes.
 *
 * <p>Reference: Grossberg &amp; Kazerounian (2014), Laminar cortical dynamics;
 * Grossberg (1973), Contour enhancement, short term memory, and constancies
 * in reverberating neural networks.
 *
 * @author Hal Hildebrand
 */
public class ShuntingCompetition {

    /**
     * Passive decay rate (A). Higher values produce faster decay.
     * Typical range: 0.1 - 1.0
     */
    public float A = 0.7f;

    /**
     * Upper saturation bound (B).
     * Typically normalized to 1.0
     */
    public float B = 1.0f;

    /**
     * Lower saturation depth (C).
     * Activity is bounded below by -C. Default 0.0 (non-negative activities).
     */
    public float C = 0.0f;

    /**
     * Signal exponent p in f(x) = max(0, x)^p. Default 1 (half-wave linear,
     * the pre-RDR-086 signal). Must be positive.
     */
    public float signalExponent = 1.0f;

    /**
     * When set, each node receives the recurrent on-center term
     * (B - x_i) f(x_i). Default false (the pre-RDR-086 ODE).
     */
    public boolean recurrentOnCenter = false;

    /**
     * Node activations. Valid range: [-C, B]
     */
    public final float[] x;

    /** Number of competing nodes */
    private final int n;

    /** Pre-allocated derivative buffer for simultaneous (Jacobi) update */
    private final float[] dx;

    /** Pre-allocated signal buffer f(x_i) for the power-signal path */
    private final float[] fx;

    /**
     * Construct a shunting competitive network.
     *
     * @param dimension number of competing nodes
     */
    public ShuntingCompetition(int dimension) {
        this.n = dimension;
        this.x = new float[dimension];
        this.dx = new float[dimension];
        this.fx = new float[dimension];
    }

    /**
     * @return the fixed number of competing nodes
     */
    public int dimension() {
        return n;
    }

    /**
     * Advance the network one time step via Euler integration.
     *
     * <p>Implements: dx_i/dt = -A*x_i + (B - x_i)*(I_i + [f(x_i)]) - (x_i + C) * sum_{j!=i} f(x_j),
     * with the bracketed on-center term present only when {@link #recurrentOnCenter}
     * is set and f(x) = max(0, x)^{@link #signalExponent}.
     *
     * <p>Uses simultaneous (Jacobi) update: all derivatives are computed from
     * the current state before any state is modified. This avoids index-dependent
     * asymmetry that would arise from sequential (Gauss-Seidel) in-place updates.
     *
     * <p>Off-surround is computed in O(n) via precomputed total:
     * sum_{j!=i} f(x_j) = totalF - f(x_i).
     *
     * <p>With both options at their defaults the arithmetic is the pre-RDR-086
     * sequence, operation for operation.
     *
     * @param input excitatory input array (length must equal dimension)
     * @param dt    time step size
     */
    public void step(float[] input, float dt) {
        assert input.length == n : "input length " + input.length + " != dimension " + n;
        assert signalExponent > 0f : "signalExponent must be positive: " + signalExponent;

        if (!recurrentOnCenter && signalExponent == 1.0f) {
            stepDefault(input, dt);
            return;
        }

        // Signal once per node into the preallocated buffer, and its total: O(n)
        float totalF = 0f;
        for (int i = 0; i < n; i++) {
            fx[i] = signal(x[i]);
            totalF += fx[i];
        }

        // Compute all derivatives from current state (Jacobi)
        for (int i = 0; i < n; i++) {
            float offSurround = totalF - fx[i];
            float onCenter = recurrentOnCenter ? fx[i] : 0f;
            // dx_i/dt = -A x_i + (B - x_i)(I_i + f(x_i)) - (x_i + C) sum_{j!=i} f(x_j)
            dx[i] = -A * x[i] + (B - x[i]) * (input[i] + onCenter) - (x[i] + C) * offSurround;
        }

        // Apply all updates simultaneously
        for (int i = 0; i < n; i++) {
            x[i] += dx[i] * dt;
            x[i] = Math.max(-C, Math.min(B, x[i]));
        }
    }

    /** The pre-RDR-086 step, kept operation for operation for existing callers. */
    private void stepDefault(float[] input, float dt) {
        // Precompute total rectified activity: O(n) instead of O(n^2)
        float totalF = 0f;
        for (int i = 0; i < n; i++) {
            totalF += Math.max(0f, x[i]);
        }

        // Compute all derivatives from current state (Jacobi)
        for (int i = 0; i < n; i++) {
            float offSurround = totalF - Math.max(0f, x[i]);
            // dx_i/dt = -A x_i + (B - x_i) I_i - (x_i + C) sum_{j!=i} f(x_j), f(x) = max(0, x)
            dx[i] = -A * x[i] + (B - x[i]) * input[i] - (x[i] + C) * offSurround;
        }

        // Apply all updates simultaneously
        for (int i = 0; i < n; i++) {
            x[i] += dx[i] * dt;
            x[i] = Math.max(-C, Math.min(B, x[i]));
        }
    }

    /**
     * Signal function f(x) = max(0, x)^p. The exponents 1, 2, 4 and 8 are
     * formed by multiplication; every other exponent goes through
     * {@code Math.pow} and is stored in FP32.
     */
    private float signal(float v) {
        float r = Math.max(0f, v);
        float p = signalExponent;
        if (p == 1.0f) {
            return r;
        }
        if (p == 2.0f) {
            return r * r;
        }
        if (p == 4.0f) {
            float r2 = r * r;
            return r2 * r2;
        }
        if (p == 8.0f) {
            float r2 = r * r;
            float r4 = r2 * r2;
            return r4 * r4;
        }
        return (float) Math.pow(r, p);
    }

    /**
     * Activity share y_j = x_j / sum_i x_i over the rectified activities,
     * written into {@code out}. When the field is silent (sum of rectified
     * activity is zero, the state-level abstention of RDR-086 D1) every share
     * is zero; nothing divides by zero. Negative activities (only possible
     * with C &gt; 0) carry no share.
     *
     * @param out caller-supplied array of length dimension
     */
    public void share(float[] out) {
        assert out.length == n : "out length " + out.length + " != dimension " + n;
        float total = 0f;
        for (int i = 0; i < n; i++) {
            total += Math.max(0f, x[i]);
        }
        if (total <= 0f) {
            for (int i = 0; i < n; i++) {
                out[i] = 0f;
            }
            return;
        }
        for (int i = 0; i < n; i++) {
            out[i] = Math.max(0f, x[i]) / total;
        }
    }

    /**
     * Reset all node activations to zero.
     */
    public void reset() {
        for (int i = 0; i < n; i++) {
            x[i] = 0f;
        }
    }

    /**
     * Get activation of a specific node.
     *
     * @param i node index
     * @return current activation of node i
     */
    public float getActivity(int i) {
        return x[i];
    }
}
