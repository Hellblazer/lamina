// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import java.util.Arrays;

/**
 * LIST PARSE cognitive working memory, Grossberg &amp; Pearson (2008), Appendix A.3, Eqs (2)–(3):
 * the layer 4 / layer 6 recurrent shunting pair that stores an item sequence as an activity
 * gradient.
 *
 * <pre>
 *   dX_i/dt = -.1 X_i + (1 - X_i)(I_i + e[Y_i]+) - F X_i Σ_{k≠i}(I_k + e[Y_k]+)      (Eq 2, layer 4)
 *   dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b[X_i]+ + Σ_j f1(C_j) M_ji)                  (Eq 3, layer 6)
 * </pre>
 *
 * <p>The list-chunk feedback term {@code Σ_j f1(C_j) M_ji} is omitted by default (the two-argument
 * {@link #step(float[], float)}); {@link #step(float[], float[], float)} supplies it. GP08 omits it in every
 * simulated task (Figures 6–9) because the sequences are novel: "The feedback from layer 2/3
 * chunk cells is therefore assumed to be negligible in the simulations, and the term is
 * omitted" (Appendix A.3).
 *
 * <p>Published human parameters (Appendix A.3): {@code e = .05}, {@code F = 1.25},
 * {@code b = .7}. GP08's Table 3 prints {@code b = .2}; at {@code b = .2} the stored gradient is
 * recency and every item sits below the .165 output threshold, so no list is recalled and
 * Figure 8a cannot be produced. The Appendix value is the one that reproduces the paper's
 * figures (see {@link ListParseSerialRecall}).
 *
 * <p>Integration is forward Euler. {@link #x()} and {@link #y()} return the live arrays
 * (zero-copy); callers must not retain them across {@link #reset()}.
 *
 * @author Hal Hildebrand
 */
public final class ListParseWorkingMemory implements ListParseSerialRecall.Memory {

    /** Passive decay, Eqs (2) and (3): .1. */
    public static final float DECAY = 0.1f;
    /** Layer 6 → layer 4 feedback gain e, human data (Appendix A.3). */
    public static final float PUBLISHED_E = 0.05f;
    /** Off-surround gain F (volitional gain control), human data (Appendix A.3). */
    public static final float PUBLISHED_F = 1.25f;
    /** Layer 4 → layer 6 feedback gain b, human data (Appendix A.3). */
    public static final float PUBLISHED_B = 0.7f;

    private final int   capacity;
    private final float e;
    private final float f;
    private final float b;
    private final float[] x;
    private final float[] y;
    private final float[] excite;

    /** Published human parameters. */
    public ListParseWorkingMemory(int capacity) {
        this(capacity, PUBLISHED_E, PUBLISHED_F, PUBLISHED_B);
    }

    public ListParseWorkingMemory(int capacity, float e, float f, float b) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be >= 1: " + capacity);
        this.capacity = capacity;
        this.e = e;
        this.f = f;
        this.b = b;
        this.x = new float[capacity];
        this.y = new float[capacity];
        this.excite = new float[capacity];
    }

    /**
     * One Euler step of Eqs (2)–(3). {@code input[i]} is {@code I_i}, delivered to both layers.
     */
    @Override
    public void step(float[] input, float dt) {
        step(input, null, dt);
    }

    /**
     * One Euler step of Eqs (2)–(3) with the layer 2/3 → layer 6 feedback term of Eq (3):
     * {@code dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b[X_i]+ + feedback_i)} where
     * {@code feedback_i = Σ_j f1(C_j) M_ji} (see {@link ListParseMaskingField#feedback}). GP08
     * omit the term in every simulation (novel sequences); {@code feedback == null} is that case and
     * is identical to {@link #step(float[], float)}.
     *
     * @param feedback {@code Σ_j f1(C_j) M_ji} per item, or {@code null} to omit the term
     */
    public void step(float[] input, float[] feedback, float dt) {
        if (feedback != null && feedback.length != capacity) {
            throw new IllegalArgumentException("feedback length " + feedback.length + " != capacity " + capacity);
        }
        if (input.length != capacity) {
            throw new IllegalArgumentException("input length " + input.length + " != capacity " + capacity);
        }
        float total = 0f;
        for (int i = 0; i < capacity; i++) {
            float ex = input[i] + e * Math.max(y[i], 0f);
            excite[i] = ex;
            total += ex;
        }
        for (int i = 0; i < capacity; i++) {
            float xi = x[i];
            float yi = y[i];
            float dx = -DECAY * xi + (1f - xi) * excite[i] - f * xi * (total - excite[i]);
            float fb = feedback == null ? 0f : feedback[i];
            float dy = -DECAY * yi + (1f - yi) * (input[i] + b * Math.max(xi, 0f) + fb);
            x[i] = xi + dt * dx;
            y[i] = yi + dt * dy;
        }
    }

    @Override
    public void reset() {
        Arrays.fill(x, 0f);
        Arrays.fill(y, 0f);
    }

    /** Layer 4 activities X (live array). */
    public float[] x() {
        return x;
    }

    /** Layer 6 activities Y (live array); the stored gradient read at recall. */
    @Override
    public float[] y() {
        return y;
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    public float getE() {
        return e;
    }

    public float getF() {
        return f;
    }

    public float getB() {
        return b;
    }
}
