// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

/**
 * Competitive queuing via composed shunting competition + habituative transmitter —
 * K&G 2014 Eqs(2,3,7).
 *
 * <p>Shunting competition (Eq 2):
 * dx_i/dt = -A*x_i + (B - x_i)*I_i - (x_i + C) * sum_{j!=i} f(x_j)
 *
 * <p>Transmitter-gated output (Eq 3):
 * y_i = g(x_i) * Z_i, where g(x) = max(0, x)
 *
 * <p>Habituative transmitter (Eq 7):
 * dZ_i/dt = epsilon*(1 - Z_i) - Z_i*(lambda*x_i + mu*x_i^2)
 *
 * <p>The competitive queuing mechanism produces:
 * <ol>
 *   <li>Primacy gradient (x_1 &gt; x_2 &gt; x_3) from shunting competition</li>
 *   <li>Sequential readout: most-active item read first (highest y),
 *       then its transmitter depletes, next item becomes most-active</li>
 * </ol>
 *
 * <p>This class composes {@link ShuntingCompetition} and {@link HabituativeTransmitter}
 * without reimplementing their dynamics.
 *
 * <p>Reference: Grossberg &amp; Kazerounian (2014), Laminar cortical dynamics
 *
 * @author Hal Hildebrand
 */
public class CompetitiveQueuing {

    /** Shunting competition for node activities (Eq 2). */
    public final ShuntingCompetition competition;

    /** Habituative transmitter gates (Eq 7). */
    public final HabituativeTransmitter transmitter;

    /** Number of nodes. */
    private final int n;

    /** Cached gated output from last step(). */
    private float[] lastOutput;

    /**
     * Construct a competitive queuing network.
     *
     * @param dimension number of competing nodes
     */
    public CompetitiveQueuing(int dimension) {
        this.n = dimension;
        this.competition = new ShuntingCompetition(dimension);
        this.transmitter = new HabituativeTransmitter(dimension);
    }

    /**
     * Advance one time step: shunting competition + transmitter dynamics.
     *
     * <p>Order of operations:
     * <ol>
     *   <li>Update shunting competition x from input (Eq 2)</li>
     *   <li>Update transmitter Z using post-step x as depletion drive (Eq 7)</li>
     *   <li>Compute gated output y_i = max(0, x_i) * Z_i (Eq 3)</li>
     * </ol>
     *
     * @param input excitatory input array (length must equal dimension)
     * @param dt    time step size
     * @return gated output y_i = g(x_i) * Z_i
     */
    public float[] step(float[] input, float dt) {
        assert input.length == n : "input length " + input.length + " != dimension " + n;

        // Step 1: Update shunting competition (Eq 2)
        competition.step(input, dt);

        // Step 2: Update transmitter gates driven by post-step activities (Eq 7)
        transmitter.step(competition.x, dt);

        // Step 3: Compute rectified gated output (Eq 3)
        lastOutput = new float[n];
        for (int i = 0; i < n; i++) {
            lastOutput[i] = Math.max(0f, competition.x[i]) * transmitter.z[i];
        }
        return lastOutput;
    }

    /**
     * Index of node with highest gated output y_i = g(x_i) * Z_i.
     *
     * @return winner index, or -1 if all gated outputs are non-positive
     */
    public int getWinner() {
        float maxY = -1f;
        int winner = -1;
        for (int i = 0; i < n; i++) {
            float y = (lastOutput != null) ? lastOutput[i]
                    : Math.max(0f, competition.x[i]) * transmitter.z[i];
            if (y > maxY) {
                maxY = y;
                winner = i;
            }
        }
        return winner;
    }

    /**
     * Reset all node activations and transmitter concentrations.
     */
    public void reset() {
        competition.reset();
        transmitter.reset();
    }

    /**
     * @return number of nodes
     */
    public int getDimension() {
        return n;
    }
}
