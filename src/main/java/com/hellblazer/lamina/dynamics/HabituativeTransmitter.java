// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

/**
 * Habituative transmitter gate implementing K&G 2014 Eq(7).
 *
 * <p>ODE: dZ_i/dt = epsilon*(1 - Z_i) - Z_i*(lambda*x_i + mu*x_i^2)
 *
 * <p>Where:
 * <ul>
 *   <li>epsilon: recovery rate toward unity</li>
 *   <li>lambda: linear depletion coefficient</li>
 *   <li>mu: quadratic depletion coefficient</li>
 *   <li>Z_i: transmitter gate for node i, range [0, 1]</li>
 *   <li>x_i: input activity for node i</li>
 * </ul>
 *
 * <p>Equilibrium: Z* = epsilon / (epsilon + lambda*x + mu*x^2)
 *
 * <p>This extends the simple mass-action form dz/dt = A(B-z) - Sz
 * with a quadratic depletion term mu*x^2, giving stronger habituation
 * at higher activity levels.
 *
 * <p>Reference: Kelly & Bhatt & Bhatt & Grossberg (2014), Eq(7)
 *
 * @author Hal Hildebrand
 */
public class HabituativeTransmitter {

    /** Recovery rate toward unity. */
    public float epsilon = 0.01f;

    /** Linear depletion coefficient. */
    public float lambda = 0.1f;

    /** Quadratic depletion coefficient. */
    public float mu = 3.0f;

    /** Transmitter concentrations (one per node). Range [0, 1]. */
    public final float[] z;

    /** Number of nodes. */
    private final int n;

    /**
     * Constructor.
     *
     * @param dimension number of nodes
     */
    public HabituativeTransmitter(int dimension) {
        this.n = dimension;
        this.z = new float[n];
        reset();
    }

    /**
     * Advance transmitter dynamics one time step via Euler integration.
     *
     * <p>Implements: dZ_i/dt = epsilon*(1 - Z_i) - Z_i*(lambda*x_i + mu*x_i^2)
     *
     * <p>Sequential update is used (not Jacobi) because each z_i depends only
     * on its own x_i — there is no cross-node coupling in the transmitter ODE.
     * Sequential and Jacobi produce identical results here.
     *
     * @param x input activities (one per node, length must equal n)
     * @param dt time step size
     * @return gated outputs x_i * z_i (computed after the state update)
     */
    public float[] step(float[] x, float dt) {
        assert x.length == n : "input length " + x.length + " != dimension " + n;
        var output = new float[n];
        for (int i = 0; i < n; i++) {
            float dz = epsilon * (1f - z[i]) - z[i] * (lambda * x[i] + mu * x[i] * x[i]);
            z[i] += dz * dt;
            z[i] = Math.max(0f, Math.min(1f, z[i]));
            output[i] = x[i] * z[i];
        }
        return output;
    }

    /**
     * Advance transmitter dynamics for a single node.
     * Same ODE as {@link #step(float[], float)} but for one element only,
     * avoiding a full-array allocation.
     *
     * @param i   node index
     * @param x_i input activity for node i
     * @param dt  time step size
     */
    public void stepSingle(int i, float x_i, float dt) {
        float dz = epsilon * (1f - z[i]) - z[i] * (lambda * x_i + mu * x_i * x_i);
        z[i] += dz * dt;
        z[i] = Math.max(0f, Math.min(1f, z[i]));
    }

    /**
     * Reset all transmitter concentrations to 1.0 (full capacity).
     */
    public void reset() {
        for (int i = 0; i < n; i++) {
            z[i] = 1.0f;
        }
    }

    /**
     * @return number of nodes
     */
    public int getDimension() {
        return n;
    }

    /**
     * Get analytical equilibrium for given input activity.
     *
     * @param x input activity
     * @return equilibrium transmitter level Z* = epsilon / (epsilon + lambda*x + mu*x^2)
     */
    public float getEquilibrium(float x) {
        return epsilon / (epsilon + lambda * x + mu * x * x);
    }
}
