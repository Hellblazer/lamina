// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.pathway.SparseRows;

import java.util.Arrays;
import java.util.Objects;

/**
 * ART's orienting subsystem for the KG14 chunk field (lamina-63u): the chunk that wins reads its learned template down onto the
 * items, the template is matched against the item pattern, a match below vigilance excites a nonspecific orienting node, and the
 * node's activity charges the reset gates of the active chunks, each in proportion to its own signal; a gate shuts its chunk for the rest
 * of the trial and the list goes on to another chunk. Learning needs no gate of its own: the weights learn through eq 12's
 * {@code f(c_j)}, and a shut chunk has {@code f(c_j) = 0}. (The identity match has no orienting node: each chunk's gate is charged by its
 * own mismatch, see below.)
 *
 * <p>Every term is marked <b>printed</b> or <b>engineered</b> (RDR-100). Here {@code x} is the item working memory of KG14 eq 2,
 * {@code c} the chunk activity of eq 6, {@code W_iJ} the weights of eq 12 (the live {@link SparseRows} the instar law writes), all read
 * at a step's start.
 *
 * <ol>
 *   <li>{@code xh_i = x_i / sum_k x_k}. Engineered: the L1 norm, where ART 2 eq 6 (p. 7) uses an L2 norm for {@code u} and ART 1 has
 *       binary patterns. The weights of eq 12 sum to 1 at equilibrium (eq 13: {@code W_i = x_i / sum x}), so the two patterns are on
 *       one scale.</li>
 *   <li>{@code J* = argmax_J c_J}, {@code H = h(c_J*)}, {@code h(c) = c^2 / (c^2 + theta^2)}, {@code theta = .1}. Printed: F2 makes a
 *       choice (ART 2 eqs 12 and 13). Engineered: the Hill signal and its half-maximum,
 *       {@code theta}, a fraction of the selection level of KG14 eq 11 so that the gain is nearly full where a chunk is selected. {@code H} is the top-down gain of the winner.</li>
 *   <li>{@code X_i = min(xh_i, H V_i + (1 - H))}, {@code V_i = W_iJ* / sum_k W_kJ*}, {@code m = sum_i X_i}. Printed: ART 1's matched pattern {@code X = I ^ V} when
 *       F2 is active and {@code X = I} when it is inactive (the 2/3 rule, ART 1 eq 47, section 7), and {@code m = |X| / |I|}
 *       (eq 4), with the fuzzy AND of Fuzzy ART (Carpenter, Grossberg and Rosen 1991) for analog patterns. Engineered: the gain-control
 *       signal {@code 1 - H} makes the transition from {@code X = I} to {@code X = I ^ V} continuous in {@code H}, and the template is
 *       normalized to total 1 as the item pattern is: the fuzzy AND of a template that sums
 *       to more than 1 would pass any pattern it dominates, and the random start has such templates. {@code |I| = 1} here. The top-down
 *       path is {@code M = W^T} of cARTWORD's {@code ChunkCode}, read as {@code H V_i}; it does not re-enter {@code x}.</li>
 *   <li>{@code tau_a da/dt = -a + psi s [rho - m]^+}, {@code s = sum x / (sum x + u0)}. Printed: the drive {@code psi max(0, rho - m)} is
 *       the arousal of ARTPHONE (Grossberg, Boardman and Cohen 1997, eq 13, p. 497) and the rule {@code rho > |X| / |I|}
 *       of ART 1 eq 4 (p. 69), with {@code rho = P / Q} (eq 3). Engineered: the orienting node's own time constant (print gives the drive as an algebraic
 *       function of m), and {@code s}, which keeps the node off until an item is on (ART 1, pp. 69–70, discussion before eq 6).
 *       ARTPHONE uses a Euclidean match ratio (eq 12). This implementation uses the match in term 3.</li>
 *   <li>{@code dR_J/dt = kappa a h(c_J) (1 - R_J) - lambda R_J}. Engineered. The print gives the reset as an event (ART 1, eq 4; Grossberg and
 *       Myers 2000, 1999 preprint pp. 13–14, describes a nonspecific arousal burst that resets the masking field). Here the burst charges the gates
 *       of all active chunks in proportion to their signals {@code h(c_J)}.
 *       A gate saturates at 1 and lasts the trial ({@code lambda = 0}); trial start releases it, as Z returns to 1 (OR-1).
 *       (The identity match charges each gate from its own mismatch instead, below.)</li>
 *   <li>{@code dc_J/dt = (eq 6) - iota R_J c_J}. Printed in form: ARTPHONE eq 14 (p. 497) subtracts the arousal from the node's
 *       activity as an added decay, {@code u (delta + a)}. Engineered: the decay is {@code iota R_J}, the chunk's own gate, so a chunk is
 *       shut by its own gate. Applied after each Euler step of eq 6 (Lie splitting; both are explicit Euler).</li>
 * </ol>
 *
 * <p><b>A departure from ART 1 in term 3</b> (lamina-cov). Because the template is normalized to total 1, the match depends on the
 * template's size. In ART 1 an input that lies wholly inside a larger template has {@code |I ^ V| / |I| = 1} and is never reset (eq
 * 47). Here an input of 4 equal items inside a template of 8 equal taps has {@code xh_i = 1/4} and {@code V_i = 1/8}, so at full gain
 * {@code m = 4 * 1/8 = .5} ({@code Art1MatchRecheckTest} measures .535 at the gain it reaches), and the chunk is reset at any vigilance
 * above that. This is a recorded reading and is kept. It reaches the overlap match and, through the same normalization, the shape
 * match; the identity match reads no template.
 *
 * <p><b>The shape match</b> ({@link MatchKind#SHAPE}) replaces term 3's {@code m}; terms 1, 2 and 4 to 6 are unchanged. Engineered, an
 * RDR-100 departure (lamina-63u). The reason: the item working memory is nearly flat, so the overlap of a list's own template with the
 * list and the overlap of another order of the same items with it are both near 1 (.987 against .976 at four items on the structured
 * field), and no vigilance separates them; the search then shuts the right chunks as often as the wrong ones. What tells two orders
 * apart is the small deviation of {@code x} from the flat pattern, so the match is taken on that deviation: with {@code S} the items
 * where {@code xh_i > 0} or the template has a tap ({@code W_iJ* > 0}), {@code n = |S|},
 * <pre>
 *   mx = mean_S xh,  mv = mean_S V,   r = sum_S (xh_i - mx)(V_i - mv) / sqrt(sum_S (xh_i - mx)^2  sum_S (V_i - mv)^2),
 *   m = max(0, (1 - H) + H r).
 * </pre>
 * {@code S} is the union, so an item the template holds and the list lacks (or the reverse) enters as a zero against a positive and
 * costs correlation, where centering on the list's items alone would not see it. {@code r} is scale free, so {@code H} (which scales
 * the expectation) leaves it and enters only as the gain of term 3: {@code m = 1} with no chunk active, as for the overlap. The
 * degenerate cases are set so the node stays quiet unless there is evidence of a mismatch: {@code n < 2}, no active item, or both
 * deviations zero give {@code r = 1}; exactly one deviation zero (a flat pattern against a shaped template) gives {@code r = 0}. The
 * flatness cut is a variance of {@code 1e-10} of the normalized patterns (their entries are of order {@code 1/n}), engineered.
 * {@code r} lies in [-1, 1]; {@code m} is cut at 0 so that, as for the overlap, vigilance 0 is no search (a reversed order and a null
 * correlation both count as no match at all).
 *
 * <p><b>Uncommitted nodes</b> ({@link Commitment}, lamina-63u's third round, engineered). With a commitment the match of term 3 is blended
 * by the winner's commitment, {@code m_eff = (1 - k_J) + k_J m}, so that a chunk that has not learned anything passes every match, as an
 * uncommitted ART node does; the commitment's bias on the bottom-up drive is applied before the match is read and its charge after the
 * inhibition of term 6. With no commitment (the constructor without one) every term above is as written and the step is bit for bit
 * the step without the option.
 *
 * <p><b>The identity match</b> ({@link MatchKind#IDENTITY}, lamina-63u's fifth round, engineered) replaces term 3's {@code m}; terms 1, 2
 * and 4 to 6 are unchanged. KG14's supervised learning resets a chunk that wins a list when it "has previously been associated with a
 * different sequence" and lets the search go on (printed as a discrete rule, T3 e085cae0; see {@link IdentityTags}). Here the teacher's
 * comparison of the winner's committed identity with the presented one is the input {@code mu_J*} in {0, 1} and the match is
 * {@code m = 1 - H mu_J*}: with vigilance 1 the orienting node's drive {@code psi s [1 - m]^+ = psi s H mu_J*} is the winner's top-down
 * gain when it is committed to another list and 0 otherwise. No overlap or shape is read, and no commitment blend is applied (the tag is
 * the commitment, {@link Commitment#complete}).
 *
 * <p>The identity match has no nonspecific node (lamina-ym2). Each chunk's gate is charged by that chunk's own mismatch,
 * {@code dR_J/dt = kappa psi s mu_J h(c_J) (1 - R_J) - lambda R_J}, {@code s = sum x / (sum x + u0)} the input-on signal of term 4, and the
 * shunting inhibition of term 6 is unchanged. The earlier form charged every chunk's gate through one arousal driven by the winner's mismatch,
 * {@code kappa a h(c_J)}: a winner committed to another list charged the gates of the chunks active beside it, siblings of its item set that
 * hold no tag or hold the list presented (77 gates in pass 1 at the 205-chunk field and exponent 2, every one on an uncommitted chunk of the
 * presented list's own item set), and the exponent 8 below hid it: at exponent 2 that form left 181 of 205 lists with a chunk, and charging
 * the winner only gave 205. With the charge on the chunk's own mismatch a chunk that holds the presented list, or none, is never charged.
 *
 * <p>The charging signal is the selection signal {@code h(c) = c^8 / (c^8 + 0.2^8)} (half-maximum at the selection level of KG14 eq 11,
 * {@link Kg14Params#THRESHOLD}; the exponent is engineered), not the half-maximum-{@code .1}, exponent-2 Hill of the pattern matches. KG14
 * resets a chunk that has won, that is, one that has crossed the level. A charge that grows as {@code c^2} at a chunk still a few hundredths
 * below the level shuts a chunk that is merely rising (a committed sibling): the gates above .01 are then 3,080 a pass at the 205-chunk
 * field when every list has its own chunk and nothing is searched, where at exponents 4 and 8 they are 0. Swept on the 516-chunk field
 * (n = 6, seed 5, pass 1, alpha 1, A = 1000): exponent 2, 4, 8, 16, 32 give 514, 515, 516, 516, 516 of 516 lists picked by the chunk that
 * holds them, and 508, 509, 510, 510, 510 of 510 multi-item chunks ordered like their tag; at 205 chunks all of 2, 4 and 8 reach the same
 * field (205 of 205, order 1.000, noise .968, .827). The exponent is not what made the run work, as the earlier form's exponent was, but it
 * is not free: the limit of a sharper signal is the printed event, a step at the level a chunk exceeds when it wins, and 8 is the smallest
 * exponent at that limit's plateau.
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
    /** The variance of a normalized pattern below which it counts as flat (engineered). */
    static final double FLAT = 1e-10; // engineering: flat-variance cut for the shape match (RDR-100, lamina-63u)
    private final float theta2;
    private float selected = 0f; // the half-maximum of the identity signal, .2 to the power of the exponent
    private int exponent = 8; // engineering: the identity signal's exponent (lamina-ym2)
    private final Commitment commit;
    private final IdentityTags tags;
    private float a;
    private float match = 1f;
    private int winner = -1;
    private float drive;

    /**
     * @param weights the live weights, target chunk j's taps over item columns ({@code weights.cols()} items); read, never written
     */
    public MatchReset(SparseRows weights, MatchParams params) {
        this(weights, params, null);
    }

    /**
     * @param weights the live weights, target chunk j's taps over item columns ({@code weights.cols()} items); read, never written
     * @param commit  ART's uncommitted nodes ({@link Commitment}), or null for none: then every term is as in the class comment, bit for bit
     */
    public MatchReset(SparseRows weights, MatchParams params, Commitment commit) {
        this(weights, params, commit, null);
    }

    /**
     * @param weights the live weights, target chunk j's taps over item columns ({@code weights.cols()} items); read, never written
     * @param commit  ART's uncommitted nodes ({@link Commitment}), or null for none
     * @param tags    the committed identities and the teacher's signal, read; required for {@link MatchKind#IDENTITY}, null otherwise
     */
    public MatchReset(SparseRows weights, MatchParams params, Commitment commit, IdentityTags tags) {
        Objects.requireNonNull(weights, "weights");
        Objects.requireNonNull(params, "params");
        if ((params.kind() == MatchKind.IDENTITY) != (tags != null)) {
            throw new IllegalArgumentException("identity tags go with the identity match: " + params.kind() + ", tags " + (tags != null));
        }
        if (tags != null && tags.keyed() && params.lambda() != 0f) {
            throw new IllegalArgumentException("lambda " + params.lambda() + " with an eligibility key: a start-shut gate needs lambda 0");
        }
        this.commit = commit;
        this.tags = tags;
        this.p = params;
        this.items = weights.cols();
        this.chunks = weights.rows();
        this.start = weights.start();
        this.column = weights.column();
        this.value = weights.value();
        this.gate = new float[chunks];
        this.expect = new float[items];
        this.theta2 = params.readout() * params.readout();
        float t2 = Kg14Params.THRESHOLD * Kg14Params.THRESHOLD, t4 = t2 * t2;
        this.selected = t4 * t4; // engineering: the identity signal's exponent 8 (.2^8), swept at 2, 4, 8, 16 and 32 in lamina-ym2 (RDR-100, lamina-63u)
    }

    /**
     * The exponent of the identity match's selection signal {@code c^e / (c^e + .2^e)}: 8 (the default), 4 or 2. The sweep of lamina-ym2 ran
     * these; a test holds that the learning outcome does not depend on it now that each gate is charged by its own chunk. Set before the first trial.
     */
    public void selectionExponent(int e) {
        if (e != 2 && e != 4 && e != 8) { // engineering: the exponents the sweep of lamina-ym2 ran
            throw new IllegalArgumentException("exponent " + e);
        }
        float t = Kg14Params.THRESHOLD;
        float h = t;
        for (int i = 1; i < e; i++) {
            h *= t; // engineering: the half-maximum is the selection level to the same power
        }
        this.exponent = e;
        this.selected = h;
    }

    public MatchParams params() { return p; }

    /** The commitment state, or null. */
    public Commitment commitment() { return commit; }

    /** Trial start: the orienting node at rest, every gate open. */
    public void reset() {
        a = 0f;
        match = 1f;
        winner = -1;
        drive = 0f;
        Arrays.fill(gate, 0f);
        Arrays.fill(expect, 0f);
        if (tags != null) { // the chunks outside the presented list's family start shut (eligibility; none without a key)
            for (int j = 0; j < chunks; j++) {
                gate[j] = tags.forbidden(j) ? 1f : 0f;
            }
        }
    }

    /** Mid-trial, after {@link IdentityTags#restrict}: the chunks now forbidden are shut, as {@link #reset} shuts them at a trial's start. */
    public void shutForbidden() {
        if (tags != null) {
            for (int j = 0; j < chunks; j++) {
                if (tags.forbidden(j)) {
                    gate[j] = 1f;
                }
            }
        }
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
        step(x, xAt, c, cAt, dt, null);
    }

    /**
     * {@link #step(float[], int, float[], int, float)} with a {@link Commitment}: the commitment's bias on the bottom-up drive is applied
     * first, the match is blended by the winner's commitment, and the commitments charge last, on the activity the inhibition leaves.
     *
     * @param bu the bottom-up sums of eq 6, chunk j at {@code bu[j]}; read only with a commitment
     */
    public void step(float[] x, int xAt, float[] c, int cAt, float dt, float[] bu) {
        if (commit != null) {
            commit.bias(c, cAt, bu, dt);
        }
        float total = 0f;
        for (int i = 0; i < items; i++) {
            total += x[xAt + i];
        }
        float m = matchOf(x, xAt, total, c, cAt);
        float s = total / (total + p.inputHalf());
        if (tags != null) { // the identity match: each chunk's gate is charged by its own mismatch, no nonspecific node
            float g = dt * p.kappa() * p.psi() * s;
            for (int j = 0; j < chunks; j++) {
                float cj = c[cAt + j];
                float rj = gate[j];
                gate[j] = rj + g * tags.mismatch(j) * signal(cj) * (1f - rj) - dt * p.lambda() * rj;
                c[cAt + j] = cj * (1f - dt * p.iota() * rj);
            }
            if (commit != null) {
                commit.charge(c, cAt, dt);
            }
            return;
        }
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
        if (commit != null) {
            commit.charge(c, cAt, dt);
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
        if (tags != null) { // the identity match reads no template
            match = total > 0f ? 1f - h * tags.mismatch(arg) : 1f;
            return match;
        }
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
        if (p.kind() == MatchKind.SHAPE) {
            m = total > 0f && h > 0f && norm > 0f ? Math.max(0f, g + h * correlation(x, xAt, total, h)) : 1f;
        } else if (total > 0f) {
            float sum = 0f;
            for (int i = 0; i < items; i++) {
                sum += Math.min(x[xAt + i] / total, expect[i] + g);
            }
            m = sum;
        }
        if (commit != null && winner >= 0) {
            m = commit.blend(winner, m);
        }
        match = m;
        return m;
    }

    /**
     * Pearson correlation of the normalized item pattern with the winner's normalized template over the items either holds; the
     * degenerate cases are in the class comment. The template is {@code expect / h}, which sums to 1.
     *
     * <p>The sums are in double, a recorded exception to the FP32 rule (lamina-0la F5): the item pattern is nearly flat, so the
     * deviations are small differences of nearly equal numbers. No state is held in double, and only the shape match runs this.
     */
    private float correlation(float[] x, int xAt, float total, float h) {
        int n = 0;
        double sx = 0, sv = 0;
        for (int i = 0; i < items; i++) {
            if (x[xAt + i] > 0f || expect[i] > 0f) {
                n++;
                sx += x[xAt + i] / total;
                sv += expect[i] / h;
            }
        }
        if (n < 2) { // engineering: a correlation needs two points (RDR-100, lamina-63u)
            return 1f;
        }
        double mx = sx / n, mv = sv / n, cxx = 0, cvv = 0, cxv = 0;
        for (int i = 0; i < items; i++) {
            if (x[xAt + i] > 0f || expect[i] > 0f) {
                double dx = x[xAt + i] / total - mx, dv = expect[i] / h - mv;
                cxx += dx * dx;
                cvv += dv * dv;
                cxv += dx * dv;
            }
        }
        boolean flatX = cxx / n < FLAT, flatV = cvv / n < FLAT;
        if (flatX || flatV) {
            return flatX && flatV ? 1f : 0f;
        }
        return (float) (cxv / Math.sqrt(cxx * cvv));
    }

    private float signal(float cj) {
        if (!(cj > 0f)) {
            return 0f;
        }
        if (tags != null) { // the identity match: the selection signal, chosen at construction
            float q = cj * cj, o = q * q, e = exponent == 8 ? o * o : exponent == 4 ? o : q; // engineering: c^8 by three squarings, c^4 or c^2 for the sweep of lamina-ym2, see the class comment
            return e / (e + selected);
        }
        float sq = cj * cj;
        return sq / (sq + theta2);
    }

    /** The match of the last step: {@code 1} when no chunk is active. */
    public float match() { return match; }

    /** The orienting node; 0 with the identity match, which has none. */
    public float arousal() { return a; }

    /** The drive of the orienting node at the last step; 0 with the identity match. */
    public float drive() { return drive; }

    /** The chunk that read out the template at the last step, or -1 before any step. */
    public int winner() { return winner; }

    /** Chunk j's reset gate, 0 open to 1 shut. */
    public float gate(int j) { return gate[j]; }

    /** The top-down expectation of item i at the last step, {@code H V_i}. */
    public float expectation(int i) { return expect[i]; }

    /** Chunks whose gate is above {@code level}, not counting the chunks an eligibility rule started shut. */
    public int shut(float level) {
        int n = 0;
        for (int j = 0; j < chunks; j++) {
            if (gate[j] > level && !(tags != null && tags.forbidden(j))) {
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
