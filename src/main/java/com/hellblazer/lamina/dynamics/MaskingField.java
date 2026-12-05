// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Canonical masking field of list chunks — Kazerounian &amp; Grossberg (2014) §6.2, Eq(6)-(10) and (12),
 * ported from ART's RDR-084 convention sheet (ART-gc9h). It reads the item activities {@code x_i} of the
 * item working memory ({@link GatedItemWorkingMemory}, Eq(2)/(3)) and integrates the list-chunk activities
 * {@code c_j} by simultaneous (Jacobi) explicit Euler.
 *
 * <pre>
 *   4 dc_j/dt = -A c_j + (1 - c_j) R_j ( B Σ_{i∈J} x_i Z_i W_ij + D |J| f(c_j) )
 *               - E (c_j + F) ( L Σ_k x_k Z_k W_kj + H Σ_k g(c_k) |K| (1 + |K∩J|) / Σ_k |K| (1 + |K∩J|) )   (6)
 *   dZ_i/dt   = ε (1 - Z_i) - Z_i (λ x_i + μ x_i²)                                                          (7)
 *   W_ij(0)   = (1/|J|)(1 - p_|J|) + r_ij p_|J|,  p_|J| = p sqrt((|J|+1)/(|J|-1)),  p = 3/(10 sqrt 3)       (8)
 *   f(w) = w² / (w² + f0²), f0 = 0.75                                                                       (9)
 *   g(w) = w² / (w² + g0²), g0 = 1.0                                                                       (10)
 *   dW_ij/dt  = α f(c_j) [ (1 - W_ij) x_i - W_ij Σ_{k≠i} x_k ]                                              (12)
 * </pre>
 *
 * <p><b>Convention sheet</b> (RDR-084 §Technical Design, repeated verbatim):
 * <table border="1">
 *   <caption>RDR-084 convention sheet</caption>
 *   <tr><th>Convention</th><th>Value</th><th>Source</th></tr>
 *   <tr><td>Item-WM shunting equation</td><td>Eq(2), input coefficient <b>0.01</b></td><td>typeset K&amp;G 2014 §6.1.2; RF-084-29</td></tr>
 *   <tr><td>Second layer</td><td>{@code dy_i/dt = 5(x_i − y_i)(1 − I)}, additive into {@code dx/dt}</td><td>Eq(3)</td></tr>
 *   <tr><td>Off-surround, recurrent</td><td><b>self-INCLUDED</b>, both sums over all {@code k}</td><td>Eq(6); RF-084-03</td></tr>
 *   <tr><td>Off-surround, feedforward</td><td><b>unrestricted {@code Σ_k}</b> — documented deviation from the printed {@code k≠i}</td><td>RF-084-34</td></tr>
 *   <tr><td>Inhibitory denominator</td><td><b>fixed</b> over the whole field, not the active set</td><td>Eq(6); RF-084-04</td></tr>
 *   <tr><td>Excitatory signal fn</td><td>{@code f(w) = w²/(w² + 0.75²)}</td><td>Eq(9)</td></tr>
 *   <tr><td>Inhibitory signal fn</td><td>{@code g(w) = w²/(w² + 1.0²)} — distinct from {@code f}, and the ordering {@code g₀ > f₀} is load-bearing</td><td>Eq(10); RF-084-05, RF-084-35</td></tr>
 *   <tr><td>Self-excitation</td><td>{@code D·|J|·f(c_j)}, {@code D = 30}, <b>unnormalized</b></td><td>Eq(6); RF-084-01</td></tr>
 *   <tr><td>{@code H}</td><td>plain gain on the normalized kernel, <b>not</b> size-dependent</td><td>RF-084-01</td></tr>
 *   <tr><td>BU weight init</td><td>Eq(8) with {@code p = 3/(10√3)}, {@code p_|J| = p√((|J|+1)/(|J|−1))}, {@code Σw = 1}</td><td>Eq(8); RF-084-02</td></tr>
 *   <tr><td>Win threshold</td><td>{@code c > 0.2}</td><td>§7.3; RF-084-07</td></tr>
 *   <tr><td>Published values</td><td>{@code A=0.5, B=3, D=30, R_j=1, ε=0.01, λ=0.1, μ=3, α=0.001}</td><td>§6.2</td></tr>
 *   <tr><td>Unpublished</td><td>{@code E, F, L, H} — calibrate only after the structural fixes</td><td>RF-084-06</td></tr>
 * </table>
 *
 * <p><b>Readings of the printed text that the convention sheet does not settle</b> (each is a
 * {@link Params} field or a documented constant, so a different reading is a one-line change, and
 * none of them is tuned):
 * <ul>
 *   <li><b>Time scale.</b> Eq(6) prints {@code 4 dc_j/dt}. Read literally: {@code dc_j/dt = RHS/4}
 *       ({@link Params#timeScale()} = 4). It is the only reading that makes a chunk accumulate
 *       evidence over the 1.5-unit item period; the ART reference class reads it the same way.</li>
 *   <li><b>Eq(7) depletion.</b> The typeset source prints {@code Z_i(λ_i + μ x_i²)}; read as
 *       {@code λ x_i + μ x_i²}, the form of G&amp;K 2011 Eq(16) and of {@link HabituativeTransmitter}.
 *       With a constant {@code λ = 0.1} the gate of an item that is never presented would decay.</li>
 *   <li><b>Signals of a negative activity.</b> Eq(6) bounds {@code c_j} below by {@code -F}, so
 *       {@code f} and {@code g} are evaluated at negative {@code c} as printed (an even function).
 *       {@link Params#rectifiedSignals()} switches to {@code f([c]+)}, {@code g([c]+)}.</li>
 *   <li><b>Overlap {@code |K∩J|}</b> is the number of item identities the two chunks share, order
 *       ignored; {@code |J∩J| = |J|}. A chunk over positions {@code [2,6)} is the chunk of items
 *       {@code {2,3,4,5}}, so non-zero start positions are expressible.</li>
 *   <li><b>The noise vector of Eq(8).</b> {@code r_ij} are uniform draws normalized to sum 1; one vector
 *       per chunk size, and the chunks over one item set take its {@code |J|!} permutations (item
 *       {@code s_k} of the ordered chunk gets {@code r[k]}). {@code |J| = 1} gives weight 1 ({@code p_1}
 *       is undefined; any {@code p} gives 1).</li>
 *   <li><b>Item index.</b> {@link #step} takes activities indexed by item <em>identity</em>, which the
 *       caller derives from the per-arrival slots of the working memory (identity = slot only when the
 *       sequence has no repeats, as in the published simulations).</li>
 * </ul>
 *
 * <p><b>Not implemented:</b> the supervised-learning reset events that change {@code R_j} (the array is
 * live and settable, {@link #setR}, but no reset logic exists) and the §7.2/7.3 trial protocols.
 * Learning (Eq 12) is implemented and off by default; the published selectivity simulations use no learning.
 *
 * <p><b>Integration.</b> One explicit Euler step, simultaneous update, no clamping (the equation, not a
 * clip, bounds {@code c_j} in {@code [-F, 1]}). All state is pre-allocated in SoA arrays; {@link #step}
 * allocates nothing. The lateral kernel is evaluated from bitmasks of item sets (at most 64 items), O(n²)
 * per step with no n×n storage; its denominators are fixed at construction.
 *
 * <p>Solver tests drive this class directly (RDR-031) and compare {@link #step} to a double-precision
 * analytic right-hand side (A0).
 *
 * @author Hal Hildebrand
 */
public final class MaskingField {

    /** Win threshold on chunk activity, K&amp;G 2014 §7.3. */
    public static final float WIN_THRESHOLD = 0.2f;

    /** Eq(8) base fluctuation coefficient {@code p = 3/(10√3)}. */
    public static final float P = (float) (3.0 / (10.0 * Math.sqrt(3.0)));

    /**
     * Parameters of Eq(6)-(12). {@code E, F, L, H} are unpublished; the {@link #published()} placeholders
     * are 1 and carry no authority.
     */
    public record Params(float a, float b, float d, float e, float f, float l, float h,
                         float epsilon, float lambda, float mu, float alpha,
                         float f0, float g0, float timeScale, boolean rectifiedSignals) {

        /** A=0.5, B=3, D=30, ε=0.01, λ=0.1, μ=3, α=0.001, f0=0.75, g0=1, time scale 4; E=F=L=H=1 (unpublished). */
        public static Params published() {
            return new Params(0.5f, 3f, 30f, 1f, 1f, 1f, 1f, 0.01f, 0.1f, 3f, 0.001f, 0.75f, 1f, 4f, false);
        }

        public Params withEFLH(float e, float f, float l, float h) {
            return new Params(a, b, d, e, f, l, h, epsilon, lambda, mu, alpha, f0, g0, timeScale, rectifiedSignals);
        }

        public Params withTimeScale(float scale) {
            return new Params(a, b, d, e, f, l, h, epsilon, lambda, mu, alpha, f0, g0, scale, rectifiedSignals);
        }

        public Params withRectifiedSignals(boolean rectified) {
            return new Params(a, b, d, e, f, l, h, epsilon, lambda, mu, alpha, f0, g0, timeScale, rectified);
        }
    }

    private final Params p;
    private final int nItems;
    private final int nChunks;

    // chunk structure (fixed)
    private final int[] size;        // |J|
    private final int[] memberStart; // CSR offsets into members
    private final int[] members;     // item identities of each chunk, in chunk order
    private final long[] mask;       // item set of each chunk as a bitmask
    private final float[] denom;     // Σ_k |K|(1 + |K∩J|), fixed over the whole field

    // state (SoA)
    private final float[] c;
    private final float[] z;
    private final float[] w;         // [chunk * nItems + item]
    private final float[] r;         // R_j

    // scratch
    private final float[] sg;        // g(c_k) |K|
    private final float[] dc;
    private final float[] dz;
    private final float[] dw;

    private boolean learning;

    /**
     * @param nItems       number of item (working-memory) cells, at most 64
     * @param chunkItems   for each chunk the item identities it codes, in sequence order, distinct
     * @param memberWeights for each chunk the initial bottom-up weight of each of its items (same shape as
     *                     {@code chunkItems}); weights to items outside the chunk start at 0
     * @param params       equation parameters
     */
    public MaskingField(int nItems, int[][] chunkItems, float[][] memberWeights, Params params) {
        if (nItems <= 0 || nItems > 64) throw new IllegalArgumentException("nItems must be 1..64: " + nItems);
        if (chunkItems.length == 0) throw new IllegalArgumentException("no chunks");
        if (memberWeights.length != chunkItems.length) {
            throw new IllegalArgumentException("memberWeights has " + memberWeights.length + " rows, chunks "
                                               + chunkItems.length);
        }
        this.p = params;
        this.nItems = nItems;
        this.nChunks = chunkItems.length;
        this.size = new int[nChunks];
        this.memberStart = new int[nChunks + 1];
        this.mask = new long[nChunks];
        int total = 0;
        for (int j = 0; j < nChunks; j++) {
            if (chunkItems[j].length == 0) throw new IllegalArgumentException("chunk " + j + " is empty");
            if (memberWeights[j].length != chunkItems[j].length) {
                throw new IllegalArgumentException("chunk " + j + ": weights/items length mismatch");
            }
            size[j] = chunkItems[j].length;
            memberStart[j] = total;
            total += size[j];
        }
        memberStart[nChunks] = total;
        this.members = new int[total];
        this.w = new float[nChunks * nItems];
        for (int j = 0; j < nChunks; j++) {
            long m = 0L;
            for (int k = 0; k < size[j]; k++) {
                int item = chunkItems[j][k];
                if (item < 0 || item >= nItems) {
                    throw new IllegalArgumentException("chunk " + j + " item " + item + " outside 0.." + (nItems - 1));
                }
                if ((m & (1L << item)) != 0L) {
                    throw new IllegalArgumentException("chunk " + j + " repeats item " + item);
                }
                m |= 1L << item;
                members[memberStart[j] + k] = item;
                w[j * nItems + item] = memberWeights[j][k];
            }
            mask[j] = m;
        }
        this.denom = new float[nChunks];
        for (int j = 0; j < nChunks; j++) {
            double s = 0;
            for (int k = 0; k < nChunks; k++) s += (double) size[k] * (1 + Long.bitCount(mask[j] & mask[k]));
            denom[j] = (float) s;
        }
        this.c = new float[nChunks];
        this.z = new float[nItems];
        this.r = new float[nChunks];
        this.sg = new float[nChunks];
        this.dc = new float[nChunks];
        this.dz = new float[nItems];
        this.dw = new float[nChunks * nItems];
        reset();
    }

    /**
     * The published list-chunk field: one chunk for every ordered sequence of 1..{@code maxLen} distinct
     * items out of {@code nItems} (4 items, length 4: 64 chunks; 5 items, length 4: 205), with Eq(8)
     * weights and the noise-permutation rule of §6.2.3.
     *
     * @param seed seeds the one noise vector per chunk size
     */
    public static MaskingField allSequences(int nItems, int maxLen, Params params, long seed) {
        var chunks = new ArrayList<int[]>();
        for (int len = 1; len <= maxLen; len++) enumerate(nItems, len, new int[len], 0, 0L, chunks);
        var rng = new Random(seed);
        var noise = new float[maxLen + 1][];
        for (int len = 1; len <= maxLen; len++) noise[len] = noiseVector(len, rng);
        var items = chunks.toArray(new int[0][]);
        var weights = new float[items.length][];
        for (int j = 0; j < items.length; j++) {
            // item s_k of the ordered chunk takes noise[k]: the |J|! orderings of one item set take
            // the |J|! permutations of the size's noise vector
            weights[j] = eq8Weights(noise[items[j].length]);
        }
        return new MaskingField(nItems, items, weights, params);
    }

    private static void enumerate(int nItems, int len, int[] cur, int depth, long used, List<int[]> out) {
        if (depth == len) { out.add(cur.clone()); return; }
        for (int i = 0; i < nItems; i++) {
            if ((used & (1L << i)) != 0L) continue;
            cur[depth] = i;
            enumerate(nItems, len, cur, depth + 1, used | (1L << i), out);
        }
    }

    // ------------------------------------------------------------------ Eq(8)

    /** {@code p_|J| = p sqrt((|J|+1)/(|J|-1))}; undefined for {@code |J| = 1}. */
    public static float fluctuationCoefficient(int chunkSize) {
        if (chunkSize < 2) throw new IllegalArgumentException("p_|J| is undefined for |J| < 2: " + chunkSize);
        return (float) (3.0 / (10.0 * Math.sqrt(3.0)) * Math.sqrt((chunkSize + 1.0) / (chunkSize - 1.0)));
    }

    /** {@code |J|} uniform draws normalized to sum 1: the {@code r_ij} of Eq(8). */
    public static float[] noiseVector(int chunkSize, Random rng) {
        var rv = new float[chunkSize];
        double s = 0;
        for (int i = 0; i < chunkSize; i++) { rv[i] = rng.nextFloat(); s += rv[i]; }
        if (s == 0) { java.util.Arrays.fill(rv, 1f / chunkSize); return rv; }
        for (int i = 0; i < chunkSize; i++) rv[i] = (float) (rv[i] / s);
        return rv;
    }

    /**
     * Eq(8): {@code W_ij = (1/|J|)(1 - p_|J|) + r_ij p_|J|} for the items of one chunk.
     * {@code Σ_i W_ij = 1} exactly (conservation of synaptic sites) because {@code Σ r = 1}.
     *
     * @param r the chunk's {@code r_ij}, summing to 1
     */
    public static float[] eq8Weights(float[] r) {
        int n = r.length;
        var out = new float[n];
        if (n == 1) { out[0] = 1f; return out; }   // p_1 undefined; (1-p)+p = 1 for any p
        double pj = fluctuationCoefficient(n);
        for (int i = 0; i < n; i++) out[i] = (float) ((1.0 / n) * (1.0 - pj) + r[i] * pj);
        return out;
    }

    // ------------------------------------------------------------------ dynamics

    /**
     * One explicit-Euler step of Eq(6), Eq(7) (and Eq(12) when {@link #setLearning learning} is on).
     *
     * @param x  item activities {@code x_i} by item identity, length at least {@code getItemCount()}
     * @param dt step size
     */
    public void step(float[] x, float dt) {
        if (x.length < nItems) throw new IllegalArgumentException("x length " + x.length + " < items " + nItems);
        for (int k = 0; k < nChunks; k++) sg[k] = g(c[k]) * size[k];
        for (int j = 0; j < nChunks; j++) {
            int row = j * nItems;
            float bu = 0f;
            for (int m = memberStart[j]; m < memberStart[j + 1]; m++) {
                int i = members[m];
                bu += x[i] * z[i] * w[row + i];
            }
            float ff = 0f;                                   // unrestricted Σ_k (RF-084-34)
            for (int i = 0; i < nItems; i++) ff += x[i] * z[i] * w[row + i];
            float lat = 0f;                                  // self-included, fixed denominator
            long mj = mask[j];
            for (int k = 0; k < nChunks; k++) lat += sg[k] * (1 + Long.bitCount(mj & mask[k]));
            lat /= denom[j];
            float cj = c[j];
            float exc = r[j] * (p.b() * bu + p.d() * size[j] * f(cj));
            float inh = p.e() * (cj + p.f()) * (p.l() * ff + p.h() * lat);
            dc[j] = (-p.a() * cj + (1f - cj) * exc - inh) / p.timeScale();
        }
        for (int i = 0; i < nItems; i++) {
            dz[i] = p.epsilon() * (1f - z[i]) - z[i] * (p.lambda() * x[i] + p.mu() * x[i] * x[i]);
        }
        if (learning) {
            float sumX = 0f;
            for (int i = 0; i < nItems; i++) sumX += x[i];
            for (int j = 0; j < nChunks; j++) {
                int row = j * nItems;
                float gate = p.alpha() * f(c[j]);
                for (int i = 0; i < nItems; i++) {
                    float others = sumX - x[i];               // Σ_{k≠i} x_k
                    dw[row + i] = gate * ((1f - w[row + i]) * x[i] - w[row + i] * others);
                }
            }
            for (int q = 0; q < w.length; q++) w[q] += dw[q] * dt;
        }
        for (int j = 0; j < nChunks; j++) c[j] += dc[j] * dt;
        for (int i = 0; i < nItems; i++) z[i] += dz[i] * dt;
    }

    /** Eq(9). */
    public float f(float v) {
        float u = p.rectifiedSignals() ? Math.max(v, 0f) : v;
        float u2 = u * u;
        return u2 / (u2 + p.f0() * p.f0());
    }

    /** Eq(10). */
    public float g(float v) {
        float u = p.rectifiedSignals() ? Math.max(v, 0f) : v;
        float u2 = u * u;
        return u2 / (u2 + p.g0() * p.g0());
    }

    // ------------------------------------------------------------------ state and structure

    /** Zero the chunk activities, restore the gates {@code Z = 1} and {@code R_j = 1}. Weights are kept. */
    public void reset() {
        java.util.Arrays.fill(c, 0f);
        java.util.Arrays.fill(z, 1f);
        java.util.Arrays.fill(r, 1f);
    }

    /** Eq(12) on/off; off by default (the published selectivity simulations use no learning). */
    public void setLearning(boolean on) { this.learning = on; }

    /** Set {@code R_j} (1 in all unsupervised cases). */
    public void setR(int chunk, float value) { r[chunk] = value; }

    /** Live chunk activities {@code c_j} (zero-copy). */
    public float[] c() { return c; }

    /** Live habituative gates {@code Z_i} (zero-copy). */
    public float[] z() { return z; }

    /** Live bottom-up weights, {@code [chunk * getItemCount() + item]} (zero-copy). */
    public float[] w() { return w; }

    /** Weight {@code W_ij} from item {@code i} to chunk {@code j}. */
    public float weight(int i, int j) { return w[j * nItems + i]; }

    /** {@code |J|} of chunk {@code j}. */
    public int chunkSize(int j) { return size[j]; }

    /** Item identities of chunk {@code j} in sequence order (a copy). */
    public int[] chunkItems(int j) {
        return java.util.Arrays.copyOfRange(members, memberStart[j], memberStart[j + 1]);
    }

    /** {@code |K∩J|}: the number of items chunks {@code k} and {@code j} share. */
    public int overlap(int j, int k) { return Long.bitCount(mask[j] & mask[k]); }

    /** The fixed inhibitory denominator {@code Σ_k |K|(1 + |K∩J|)} of chunk {@code j}. */
    public float denominator(int j) { return denom[j]; }

    public int getChunkCount() { return nChunks; }

    public int getItemCount() { return nItems; }

    public Params params() { return p; }

    /** Index of the most active chunk. */
    public int argmax() {
        int best = 0;
        for (int j = 1; j < nChunks; j++) if (c[j] > c[best]) best = j;
        return best;
    }

    /** The most active chunk if its activity exceeds {@link #WIN_THRESHOLD}, else -1. */
    public int winner() {
        int best = argmax();
        return c[best] > WIN_THRESHOLD ? best : -1;
    }
}
