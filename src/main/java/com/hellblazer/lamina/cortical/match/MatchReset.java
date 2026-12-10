// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.pathway.SparseRows;

import java.util.Arrays;
import java.util.Objects;

/**
 * ART's orienting subsystem for the KG14 chunk field (lamina-63u): the chunk that wins reads its learned template down onto the
 * items, the template is matched against the item pattern, a match below vigilance excites a nonspecific orienting node, and the
 * node's activity charges a reset gate on the chunk that read out the template; the gate shuts the chunk for the rest of the trial and
 * the list goes on to another chunk. Learning needs no gate of its own: the weights learn through eq 12's {@code f(c_j)}, and a shut
 * chunk has {@code f(c_j) = 0}.
 *
 * <p>Every term is marked <b>printed</b> or <b>engineered</b> (RDR-100). Here {@code x} is the item working memory of KG14 eq 2,
 * {@code c} the chunk activity of eq 6, {@code W_iJ} the weights of eq 12 (the live {@link SparseRows} the instar law writes), all read
 * at a step's start.
 *
 * <ol>
 *   <li>{@code xh_i = x_i / sum_k x_k}. Engineered: the L1 norm, where ART 2 eq 20 normalizes {@code u} by its L2 norm and ART 1 has
 *       binary patterns. The weights of eq 12 sum to 1 at equilibrium (eq 13: {@code W_i = x_i / sum x}), so the two patterns are on
 *       one scale.</li>
 *   <li>{@code J* = argmax_J c_J}, {@code H = h(c_J*)}, {@code h(c) = c^2 / (c^2 + theta^2)}, {@code theta = .1}. Printed: F2 makes a
 *       choice (ART 2, "we will henceforth consider an ART 2 system in which F2 makes a choice"). Engineered: the Hill signal and its half-maximum,
 *       {@code theta}, a fraction of the selection level of KG14 eq 11 so that the gain is nearly full where a chunk is selected. {@code H} is the top-down gain of the winner.</li>
 *   <li>{@code X_i = min(xh_i, H V_i + (1 - H))}, {@code V_i = W_iJ* / sum_k W_kJ*}, {@code m = sum_i X_i}. Printed: ART 1's matched pattern {@code X = I ^ V} when
 *       F2 is active and {@code X = I} when it is not (the 2/3 Rule, eqs 4 to 6: "while F2 is inactive, |X| = |I|"), and {@code m = |X| / |I|}
 *       (eq 4), with the fuzzy AND of Fuzzy ART (Carpenter, Grossberg and Rosen 1991) for analog patterns. Engineered: the gain-control
 *       signal {@code 1 - H} makes the transition from {@code X = I} to {@code X = I ^ V} continuous in {@code H}, and the template is
 *       normalized to total 1 as the item pattern is (ART 2 eq 20 normalizes both by their norms): the fuzzy AND of a template that sums
 *       to more than 1 would pass any pattern it dominates, and the random start has such templates. {@code |I| = 1} here. The top-down
 *       path is {@code M = W^T} of cARTWORD's {@code ChunkCode}, read as {@code H V_i}; it does not re-enter {@code x}.</li>
 *   <li>{@code tau_a da/dt = -a + psi s [rho - m]^+}, {@code s = sum x / (sum x + u0)}. Printed: the drive {@code psi max(0, rho - m)} is
 *       the arousal of Boardman, Grossberg, Myers and Cohen 1997 eq 13 and the rule {@code rho |I| > |X|} of ART 1 eq 2, with
 *       {@code rho = P / Q} (eq 3). Engineered: the orienting node's own time constant (print gives the drive as an algebraic
 *       function of m), and {@code s}, which keeps the node off until an item is on (ART 1 eq 6, "activation of A is always forbidden"
 *       while F2 is inactive and the input is not present).</li>
 *   <li>{@code dR_J/dt = kappa a h(c_J) (1 - R_J) - lambda R_J}. Engineered. The print gives the reset as an event (ART 1: "STM reset
 *       is initiated when rho > |X| / |I|", persisting by F2's habituating gates; Grossberg and Myers 2000, "a nonspecific arousal burst ...
 *       quickly drives chunk activity in the masking field to zero"). The gate charges only on a chunk that is active while the node
 *       fires, saturates at 1, and lasts the trial ({@code lambda = 0}); trial start releases it, as Z returns to 1 (OR-1).</li>
 *   <li>{@code dc_J/dt = (eq 6) - iota R_J c_J}. Printed in form: Boardman et al. 1997 eq 14 subtracts the arousal from the node's
 *       activity as an added decay, {@code u (delta + a)}. Engineered: the decay is {@code iota R_J}, the chunk's own gate, so only the
 *       chunk that read out the failed template is shut. Applied after each Euler step of eq 6 (Lie splitting; both are explicit Euler).</li>
 * </ol>
 *
 * <p>No allocation in {@link #step}; every array is made in the constructor. One member (batch 1), as the instar law allows.
 */
public final class MatchReset {

    private final MatchParams p;
    private final int items;
    private final int chunks;
    private final int[] start;
    private final int[] column;
    private final float[] value;
    private final float[] gate;
    private final float[] expect;
    private final float theta2;
    private float a;
    private float match = 1f;
    private int winner = -1;
    private float drive;

    /**
     * @param weights the live weights, target chunk j's taps over item columns ({@code weights.cols()} items); read, never written
     */
    public MatchReset(SparseRows weights, MatchParams params) {
        Objects.requireNonNull(weights, "weights");
        Objects.requireNonNull(params, "params");
        this.p = params;
        this.items = weights.cols();
        this.chunks = weights.rows();
        this.start = weights.start();
        this.column = weights.column();
        this.value = weights.value();
        this.gate = new float[chunks];
        this.expect = new float[items];
        this.theta2 = params.readout() * params.readout();
    }

    public MatchParams params() { return p; }

    /** Trial start: the orienting node at rest, every gate open. */
    public void reset() {
        a = 0f;
        match = 1f;
        winner = -1;
        drive = 0f;
        Arrays.fill(gate, 0f);
        Arrays.fill(expect, 0f);
    }

    /**
     * One explicit Euler step of the orienting node and the reset gates from the state the circuit's step wrote, then the
     * shunting inhibition of the gated chunks on {@code c}.
     *
     * @param x   item activity, item i at {@code x[xAt + i]}
     * @param c   chunk activity, chunk j at {@code c[cAt + j]}; written (the inhibition)
     * @param dt  time step
     */
    public void step(float[] x, int xAt, float[] c, int cAt, float dt) {
        float total = 0f;
        for (int i = 0; i < items; i++) {
            total += x[xAt + i];
        }
        float m = matchOf(x, xAt, total, c, cAt);
        float s = total / (total + p.inputHalf());
        drive = p.psi() * s * Math.max(0f, p.vigilance() - m);
        float aOld = a;
        a = aOld + dt / p.tauA() * (drive - aOld);
        for (int j = 0; j < chunks; j++) {
            float cj = c[cAt + j];
            float rj = gate[j];
            float h = signal(cj);
            gate[j] = rj + dt * (p.kappa() * aOld * h * (1f - rj) - p.lambda() * rj);
            c[cAt + j] = cj * (1f - dt * p.iota() * rj);
        }
    }

    /** The match m of the state, and the winner and expectation it was read from (package-visible for the tests). */
    float matchOf(float[] x, int xAt, float total, float[] c, int cAt) {
        int arg = 0;
        float max = c[cAt];
        for (int j = 1; j < chunks; j++) {
            if (c[cAt + j] > max) {
                max = c[cAt + j];
                arg = j;
            }
        }
        winner = max > 0f ? arg : -1;
        float h = signal(max);
        Arrays.fill(expect, 0f);
        float norm = 0f;
        for (int q = start[arg]; q < start[arg + 1]; q++) {
            norm += value[q];
        }
        if (norm > 0f) {
            float k = h / norm;
            for (int q = start[arg]; q < start[arg + 1]; q++) {
                expect[column[q]] = k * value[q];
            }
        }
        float g = 1f - h;
        float m = 1f;
        if (total > 0f) {
            float sum = 0f;
            for (int i = 0; i < items; i++) {
                sum += Math.min(x[xAt + i] / total, expect[i] + g);
            }
            m = sum;
        }
        match = m;
        return m;
    }

    private float signal(float cj) {
        if (!(cj > 0f)) {
            return 0f;
        }
        float sq = cj * cj;
        return sq / (sq + theta2);
    }

    /** The match of the last step: {@code 1} when no chunk is active. */
    public float match() { return match; }

    /** The orienting node. */
    public float arousal() { return a; }

    /** The drive of the orienting node at the last step. */
    public float drive() { return drive; }

    /** The chunk that read out the template at the last step, or -1 before any step. */
    public int winner() { return winner; }

    /** Chunk j's reset gate, 0 open to 1 shut. */
    public float gate(int j) { return gate[j]; }

    /** The top-down expectation of item i at the last step, {@code H V_i}. */
    public float expectation(int i) { return expect[i]; }

    /** Chunks whose gate is above {@code level}. */
    public int shut(float level) {
        int n = 0;
        for (int j = 0; j < chunks; j++) {
            if (gate[j] > level) {
                n++;
            }
        }
        return n;
    }

    // ---- test seams: the three parts of a step on their own ----

    /** Set the orienting node (tests). */
    void setArousal(float v) { a = v; }

    /** Set a gate (tests). */
    void setGate(int j, float v) { gate[j] = v; }
}
