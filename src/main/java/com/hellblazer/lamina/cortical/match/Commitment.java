// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Params;

import java.util.Arrays;
import java.util.Objects;

/**
 * ART's uncommitted nodes, as a continuous state on the KG14 chunk field (lamina-63u, RDR-100). Every ART variant guarantees a list a
 * place to go: a fresh category is uncommitted, passes every match, is tried only after the committed categories, and when no committed
 * category resonates takes the input and becomes committed (Carpenter and Grossberg 1987 ART 1, Carpenter, Grossberg and Rosen 1991
 * Fuzzy ART: choice {@code T_j = |I ^ w_j| / (alpha + |w_j|)}, with a small alpha favouring committed nodes; the uncommitted node has
 * all weights 1, so {@code |I ^ w_j| = |I|} and the match is 1). The kit's chunk field has no such state; the three pieces below add it.
 * All three are <b>engineered</b>: the print has the discrete rule, not these equations.
 *
 * <ol>
 *   <li>{@code dk_J/dt = gamma f(c_J) (1 - k_J)}, {@code k_J(0) = 0}. Commitment charges while the chunk is active and learning, gated by
 *       the same signal {@code f} (eq 9 p. 011, {@link Kg14Params#F0}, exponent 2) that gates the weights' learning in eq 12; it never
 *       decays (a committed ART node stays committed). No if-statement: a chunk that is passed over has {@code c} near 0 and learns
 *       nothing. {@code c} is read after the reset's inhibition, so a chunk shut at once commits by almost nothing.</li>
 *   <li>{@code m_eff = (1 - k_J) + k_J m}. The match that excites the orienting node is blended with the match of an uncommitted node, which is
 *       1; at {@code k_J = 0} the node cannot be excited by the chunk, at 1 it is the match of {@link MatchReset}. {@code J} is the winner
 *       the match is read from.</li>
 *   <li>{@code dc_J/dt += (1/4) (1 - c_J) R B beta k_J S_J}, {@code S_J = sum_{i in J} x_i Z_i W_iJ}. Eq 6's bottom-up term is
 *       {@code (1 - c) R B S_J} (printed: {@link Kg14Params#R}, {@link Kg14Params#B}, {@code 4 dc/dt}, {@link Kg14Params#TIME_SCALE});
 *       this adds {@code beta k_J} of it, so a committed chunk's bottom-up gain is {@code R B (1 + beta k_J)}. Applied after each Euler step
 *       of eq 6 (the same Lie splitting as the reset's inhibition), before the match is read.</li>
 * </ol>
 *
 * <p>With no {@code Commitment} the {@link MatchReset} and {@link SearchLearner} run exactly as before (option C: no commitment).
 * No allocation in {@link #bias} and {@link #charge}; the state is made in the constructor.
 */
public final class Commitment {

    private final CommitParams p;
    private final float[] k;
    private final float f2; // F0^2

    public Commitment(int chunks, CommitParams params) {
        Objects.requireNonNull(params, "params");
        if (chunks < 1) {
            throw new IllegalArgumentException("chunks " + chunks);
        }
        this.p = params;
        this.k = new float[chunks];
        this.f2 = Kg14Params.F0 * Kg14Params.F0;
    }

    public CommitParams params() { return p; }

    /** Chunk j's commitment, 0 uncommitted to 1 committed. */
    public float k(int j) { return k[j]; }

    /** Chunks whose commitment is above {@code level}. */
    public int committed(float level) {
        int n = 0;
        for (float v : k) {
            if (v > level) {
                n++;
            }
        }
        return n;
    }

    /** Set a commitment (tests). */
    void set(int j, float v) { k[j] = v; }

    /** Zero every commitment. */
    public void clear() { Arrays.fill(k, 0f); }

    /** The learning signal {@code f(c)}, the Hill of exponent 2 with half-maximum {@link Kg14Params#F0}, of {@code [c]+}. */
    float signal(float c) {
        if (!(c > 0f)) {
            return 0f;
        }
        float sq = c * c;
        return sq / (sq + f2);
    }

    /** {@code m_eff = (1 - k_J) + k_J m}. */
    float blend(int j, float m) {
        float kj = k[j];
        return (1f - kj) + kj * m;
    }

    /**
     * Piece 3: the bias on bottom-up drive, written into {@code c}.
     *
     * @param bu the bottom-up sums {@code S_J}, chunk j at {@code bu[j]}
     */
    public void bias(float[] c, int cAt, float[] bu, float dt) {
        float g = dt / Kg14Params.TIME_SCALE * Kg14Params.R * Kg14Params.B * p.bias();
        for (int j = 0; j < k.length; j++) {
            float cj = c[cAt + j];
            float room = 1f - cj; // eq 6's ceiling, as in the printed bottom-up term
            c[cAt + j] = cj + g * room * k[j] * bu[j];
        }
    }

    /** Piece 1: one explicit Euler step of every commitment from the activities {@code c} now (after the reset's inhibition). */
    public void charge(float[] c, int cAt, float dt) {
        float r = dt * p.rate();
        for (int j = 0; j < k.length; j++) {
            float room = 1f - k[j];
            k[j] += r * signal(c[cAt + j]) * room;
        }
    }
}
