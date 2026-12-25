// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.pathway.SparseRows;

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
 *       the same signal {@code f} (eq 9 p. 11, {@link Kg14Params#F0}, exponent 2) that gates the weights' learning in eq 12; it never
 *       decays (a committed ART node stays committed). No if-statement: a chunk that is passed over has {@code c} near 0 and learns
 *       nothing. {@code c} is read after the reset's inhibition, so a chunk shut at once commits by almost nothing.</li>
 *   <li>{@code m_eff = (1 - k_J) + k_J m}. The match that excites the orienting node is blended with the match of an uncommitted node, which is
 *       1; at {@code k_J = 0} the node cannot be excited by the chunk, at 1 it is the match of {@link MatchReset}. {@code J} is the winner
 *       the match is read from.</li>
 *   <li>{@code dc_J/dt += (1/4) (1 - c_J) R B beta k_J S_J}, {@code S_J = sum_{i in J} x_i Z_i W_iJ}. Eq 6's bottom-up term is
 *       {@code (1 - c) R B S_J} (printed: {@link Kg14Params#R}, {@link Kg14Params#B}, {@code 4 dc/dt}, {@link Kg14Params#TIME_SCALE});
 *       this adds {@code beta k_J} of it, so a committed chunk's bottom-up gain is {@code R B (1 + beta k_J)}. Applied after each Euler step
 *       of eq 6 (the same Lie splitting as the reset's inhibition), before the match is read.</li>
 *   <li>{@code dW_iJ/dt += alpha A (1 - k_J) f(c_J) [(1 - W_iJ) x_i - W_iJ sum_{k != i} x_k]}. Fast commit, slow recode (Carpenter, Grossberg
 *       and Rosen 1991 Fuzzy ART, learning rate 1 for an uncommitted node and beta below 1 after): eq 12's rate is
 *       {@code alpha (1 + A (1 - k_J))}, the same law with the rate gated by commitment, so an uncommitted chunk's template is written
 *       toward {@code x / sum x} in one trial and a committed chunk learns at {@code alpha}. <b>Engineered</b>: the print has the discrete
 *       rule. Applied after each Euler step of eq 12 (the same Lie splitting), by {@link #learn}, on the weights the law writes; a
 *       wrapper, so the kit's {@code InstarLaw} is untouched. With constant {@code x} and {@code c} the bracket is
 *       {@code X (x_i / X - W_iJ)}, {@code X = sum x}, so a template relaxes to {@code x / X} as
 *       {@code 1 - exp(-alpha X f [t + A (1 - exp(-gamma f t)) / gamma])} (k from piece 1): the one-trial movement of an uncommitted chunk.
 *       The step is taken as the exact relaxation over {@code dt} at the step's {@code x}, {@code c} and {@code k}
 *       ({@code W <- x/X + (W - x/X) exp(-dt alpha A (1 - k) f X)}), the first-order equal of the Euler step, so it is stable at any A.</li>
 * </ol>
 *
 * <p><b>The tag is the commitment's end.</b> With the supervised identity match, a trial that gives its winner a tag ({@link IdentityTags#commit})
 * completes that chunk's commitment ({@link #complete}, {@code k = 1}): the continuous state and the discrete record are one state, so a chunk
 * that holds an identity does not fast-commit again. Without it the winner's {@code k} is near .92 at the trial's end and the chunk keeps
 * {@code alpha A (1 - k)}, about 80 {@code alpha}, which rewrites it toward any list it is co-active with in a later trial (lamina-nao). A
 * committed ART category learns slowly; the tag is how the supervised rule says a category is committed. The other half is a chunk that
 * holds no tag: ART commits a node only when it resonates, and a chunk a trial reset did not, so {@link #withdraw} returns its {@code k} to 0
 * at the trial's end. Without it a chunk reset in two sibling trials reaches {@code k} near 1 untagged, has no fast commit left in the trial
 * that tags it, and keeps the template a sibling trial wrote (n = 7: 29 of 1,099 tagged chunks held another order than their list; none
 * after the withdrawal).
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

    /**
     * Chunk j is committed: its commitment is complete, {@code k_J = 1}. Piece 1's charge reaches 1 only in the limit, and at the winner's
     * {@code f(c)} near .5 the five time units of a trial leave {@code k} near .92, so a chunk that took a list's identity would keep
     * {@code alpha A (1 - k)}, about 80 {@code alpha}, of fast commit and be rewritten toward any list it is co-active with in a later trial
     * (lamina-nao). The supervised tag ({@link IdentityTags#commit}) is the commitment's end: a chunk that holds an identity is a committed
     * ART category, which learns at {@code alpha} only. Called by {@link SearchLearner} when a trial tags its winner.
     */
    public void complete(int j) { k[j] = 1f; }

    /**
     * Chunk j is not committed: its commitment goes back to 0. A chunk that a trial reset took no list, and ART commits a node only when it
     * resonates; the charge a reset chunk drew in the trial it lost would leave {@code k} near .9 after one lost trial and near 1 after
     * two, and the chunk would then keep no fast commit for the trial that does tag it and keep the template an earlier, sibling trial
     * wrote there (lamina-nao: at n = 7, 29 chunks of 1,099 tagged with a template in another order than the list). Called by
     * {@link SearchLearner} at the end of a trial for every chunk without a tag.
     */
    public void withdraw(int j) { k[j] = 0f; }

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

    /**
     * Piece 4: the extra instar increment of the uncommitted chunks, written into the weights ({@code w.value()}, the float eq 12 reads;
     * the law's compensation is left as it is). A no-op when {@code A} is 0.
     *
     * @param w     the live weights, chunk j's taps over item columns
     * @param x     item activity, item i at {@code x[xAt + i]}
     * @param c     chunk activity, chunk j at {@code c[cAt + j]}
     * @param alpha eq 12's rate of the learner
     */
    public void learn(SparseRows w, float[] x, int xAt, float[] c, int cAt, float dt, float alpha) {
        float fast = p.fast();
        if (fast == 0f) {
            return;
        }
        int items = w.cols();
        float total = 0f;
        for (int i = 0; i < items; i++) {
            total += x[xAt + i];
        }
        if (!(total > 0f)) {
            return;
        }
        int[] start = w.start(), column = w.column();
        float[] value = w.value();
        float drive = dt * alpha * total; // the slow law's relaxation per unit f(c): alpha f X dt
        for (int j = 0; j < k.length; j++) {
            float fj = signal(c[cAt + j]);
            if (fj == 0f) {
                continue;
            }
            float room = 1f - k[j];
            if (room > 0f) {
                // the exponential is in double, a recorded exception to the FP32 rule (lamina-0la F5): Java has no float exp; the state stays float
                float keep = (float) Math.exp(-(double) fast * room * fj * drive); // the step's relaxation, exact: stable at any A
                for (int q = start[j]; q < start[j + 1]; q++) {
                    float target = x[xAt + column[q]] / total;
                    value[q] = target + (value[q] - target) * keep;
                }
            }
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
