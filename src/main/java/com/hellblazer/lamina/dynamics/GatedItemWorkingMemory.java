// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

/**
 * Canonical item working memory — Kazerounian &amp; Grossberg (2014) Eq(2)/(3), the two-layer,
 * input-gated Item-and-Order STORE network (RDR-084, ART-xkpi).
 *
 * <pre>
 *   dx_i/dt = (0.01*I_i + y_i - x_i*x - 0.7*x_i) * I        x = Σ_k x_k over ALL k,  I = Σ_k I_k   (Eq 2)
 *   dy_i/dt = 5*(x_i - y_i) * (1 - I)                                                           (Eq 3)
 * </pre>
 *
 * <p>{@code x_i} is the first-layer activity, {@code y_i} the second (stored) layer. The second
 * layer enters {@code dx/dt} <em>additively</em>, not shunted. The gate {@code I} multiplies the
 * whole first-layer derivative, so with every input off {@code dx/dt} is exactly zero and the
 * stored pattern is frozen while {@code y} relaxes to {@code x}: retention is produced by the
 * gated dynamics, not by the absence of dynamics. Storing a new item changes the shared
 * off-surround {@code x}, which revisits every stored item (the normalization that makes the total
 * saturate once {@code Σ x_k > 1 - 0.7}); ratios between stored items are preserved to within
 * RDR-084's 1% bar (A2: 0.966% at the published pulse timing with {@code dt = 0.005}; this is the
 * bar of RDR-084, not a figure from the paper). That drift is a property of the first-order
 * discretization as much as of the equations: it grows as {@code dt} shrinks (about 1.008% at
 * {@code dt = 0.0005}), so the bar holds at the step sizes the tests use and is not claimed in
 * the continuous limit.
 *
 * <p><b>Convention sheet</b> (RDR-084 §Technical Design):
 * <ul>
 *   <li>Item-WM shunting equation: Eq(2), input coefficient <b>0.01</b>, typeset K&amp;G 2014 §6.1.2
 *       (RF-084-29). The paper's prose sentence naming "0.1 in Equation (1)" is wrong twice:
 *       Eq(1) is the input pulse train ({@code α = β = 0.75}), and the coefficient printed in
 *       Eq(2) and Eq(4) is 0.01.</li>
 *   <li>Second layer: {@code dy_i/dt = 5(x_i - y_i)(1 - I)}, additive into {@code dx/dt} (Eq 3).</li>
 *   <li>Off-surround {@code x = Σ_k x_k} runs over ALL k, self included.</li>
 * </ul>
 *
 * <p><b>Gradient shape is a parameter outcome, not a mode.</b> At the published constants the
 * gradient is pure primacy for every list length 2..12 (the bow arrives at L=22, RF-084-29).
 * Primacy, recency and bowed gradients are all expressible by the constructor parameters
 * (K&amp;G 2014 §6.1.4: shape is set by the relative strengths of bottom-up input, recurrent
 * feedback, off-surround inhibition and decay; the bowing analysis is Bradski et al. 1994). There
 * is no enum and no table.
 *
 * <p><b>Slot identity is per-arrival, never per-item-category.</b> Slot {@code i} is "the i-th
 * item stored in this episode"; the same word arriving twice occupies two slots with
 * independent activities. This keeps the K&amp;G §8.3 Item-Order-Rank extension addable without
 * reopening this base (RDR-084 Critical Assumption 7, bead ART-ii1z). Do not key slots by category.
 * The class offers no category-keyed API, so there is nothing to test against; the contract it
 * does enforce is the slot contract below.
 *
 * <p><b>Slot contract.</b> A slot is driven only after {@link #add()} has claimed it: {@link #step}
 * throws {@link IllegalStateException} if any unclaimed slot has a non-zero input. The check is one
 * scan of the unclaimed tail per step, outside the per-slot update loop.
 *
 * <p><b>NaN policy.</b> {@link #step} does not check inputs for NaN or infinity (no per-element
 * check on the hot path). A non-finite input in a claimed slot is a caller error and is not
 * detected: through the shared gate {@code I} and the shared sum {@code x} it propagates to every
 * slot, claimed or not, and stays until {@link #reset()}. (A NaN in an unclaimed slot is rejected
 * by the slot contract, since {@code NaN != 0}.)
 *
 * <p><b>Overflow is refuse-and-report</b>: {@link #add()} returns {@code false} when full;
 * nothing is erased and nothing is thrown (RF-084-16, RF-084-28).
 *
 * <p><b>Integration.</b> {@link #step} is one explicit Euler step with simultaneous (Jacobi)
 * update; no clamping (the equation, not a clip, bounds the state). The Jacobi buffers are
 * allocated in the constructor and reused (by construction; no test enforces zero allocation).
 * It integrates all {@code capacity} slots; unclaimed slots at {@code x = y = 0} with zero input stay at zero.
 * {@link #x()} and {@link #y()} expose the live arrays (zero-copy, numerical-core convention);
 * callers must not resize or retain them across {@link #reset()}.
 *
 * <p>Solver tests drive this class directly (RDR-031) and the A0 finite-difference checker
 * ({@code com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker}) compares {@link #step} to
 * the analytic right-hand side term by term.
 *
 * @author Hal Hildebrand
 */
public final class GatedItemWorkingMemory {

    /** Bottom-up input coefficient, K&amp;G 2014 Eq(2): 0.01. */
    public static final float PUBLISHED_INPUT_GAIN = 0.01f;
    /** Passive decay inside the shunt, K&amp;G 2014 Eq(2): 0.7. */
    public static final float PUBLISHED_DECAY = 0.7f;
    /** Second-layer relaxation rate, K&amp;G 2014 Eq(3): 5. */
    public static final float PUBLISHED_RELAX = 5.0f;

    private final int capacity;
    private final float inputGain;
    private final float decay;
    private final float relax;

    private final float[] x;
    private final float[] y;
    private final float[] dx;   // Jacobi scratch
    private final float[] dy;
    private int itemCount;

    /** Published constants (0.01, 0.7, 5). */
    public GatedItemWorkingMemory(int capacity) {
        this(capacity, PUBLISHED_INPUT_GAIN, PUBLISHED_DECAY, PUBLISHED_RELAX);
    }

    /**
     * @param capacity  number of arrival slots
     * @param inputGain bottom-up input coefficient (Eq 2: 0.01)
     * @param decay     decay inside the shunt (Eq 2: 0.7)
     * @param relax     second-layer relaxation rate (Eq 3: 5)
     */
    public GatedItemWorkingMemory(int capacity, float inputGain, float decay, float relax) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive: " + capacity);
        this.capacity = capacity;
        this.inputGain = inputGain;
        this.decay = decay;
        this.relax = relax;
        this.x = new float[capacity];
        this.y = new float[capacity];
        this.dx = new float[capacity];
        this.dy = new float[capacity];
    }

    /**
     * Claim the next arrival slot. Slot {@code getItemCount()} (before the call) belongs to this
     * arrival; the caller then drives {@code inputs[slot]} through {@link #step}.
     *
     * @return {@code true} if a slot was claimed; {@code false} if full (nothing erased, nothing thrown)
     */
    public boolean add() {
        if (itemCount >= capacity) return false;
        itemCount++;
        return true;
    }

    /**
     * One explicit-Euler step of Eq(2)/(3).
     *
     * @param inputs per-slot input {@code I_i} (length at least {@code capacity}); the gate is
     *               {@code I = Σ I_k}, used literally (inputs are a {0,1} pulse train, so {@code I>1}
     *               is outside normal use but is integrated as written)
     * @param dt     step size
     * @throws IllegalStateException    if an unclaimed slot (index {@code >= getItemCount()}) has a non-zero input
     * @throws IllegalArgumentException if {@code inputs} is shorter than the capacity
     */
    public void step(float[] inputs, float dt) {
        if (inputs.length < capacity) {
            throw new IllegalArgumentException("inputs length " + inputs.length + " < capacity " + capacity);
        }
        float sumX = 0f;
        float gate = 0f;
        for (int k = 0; k < itemCount; k++) {
            sumX += x[k];
            gate += inputs[k];
        }
        for (int k = itemCount; k < capacity; k++) {
            if (inputs[k] != 0f) {
                throw new IllegalStateException("slot " + k + " is driven but not claimed (claimed " + itemCount
                                                + "); call add() first");
            }
            sumX += x[k];
        }
        float open = gate;                // I
        float closed = 1f - gate;         // (1 - I)
        for (int i = 0; i < capacity; i++) {
            float xi = x[i];
            dx[i] = (inputGain * inputs[i] + y[i] - xi * sumX - decay * xi) * open;
            dy[i] = relax * (xi - y[i]) * closed;
        }
        for (int i = 0; i < capacity; i++) {
            x[i] += dx[i] * dt;
            y[i] += dy[i] * dt;
        }
    }

    /** Live first-layer activities {@code x_i} (zero-copy). */
    public float[] x() { return x; }

    /** Live second-layer (stored) activities {@code y_i} (zero-copy). */
    public float[] y() { return y; }

    /** First-layer activity of slot {@code i}. */
    public float getActivity(int i) { return x[i]; }

    /** Second-layer activity of slot {@code i}. */
    public float getStoredActivity(int i) { return y[i]; }

    /** Number of arrival slots claimed so far. */
    public int getItemCount() { return itemCount; }

    /** Number of arrival slots. */
    public int getCapacity() { return capacity; }

    /** {@code Σ_k x_k}, the shared off-surround. */
    public float totalActivity() {
        float s = 0f;
        for (int k = 0; k < capacity; k++) s += x[k];
        return s;
    }

    /** Clear activities, the second layer, and all slot claims. */
    public void reset() {
        java.util.Arrays.fill(x, 0f);
        java.util.Arrays.fill(y, 0f);
        itemCount = 0;
    }
}
