// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import java.util.Arrays;

/**
 * LIST PARSE list-chunk masking field (layer 2/3), Grossberg &amp; Pearson (2008), Appendix A.4-A.5,
 * Eqs (4)-(8). It reads the layer 4 activities {@code X_i} of {@link ListParseWorkingMemory} and the
 * layer 6 activities {@code Y_i} (for the top-down learning only), and integrates the chunk activities
 * {@code C_j}, the bottom-up weights {@code W_ij} and the top-down weights {@code M_ji} by simultaneous
 * (Jacobi) explicit Euler.
 *
 * <pre>
 *   dC_j/dt = -.1 C_j + (1 - C_j) [ 20/(10+J) Σ_i [X_i]+ W_ij + .001 J f1(C_j) ]
 *             - 2 [1 + C_j] Σ_k f1(C_k) K (1 + K∧J) / Σ_k K (1 + K∧J)                    (5)
 *   f1(C) = C³ / (1e-6³ + C³)                                                              (4)
 *   dW_ij/dt = a1 f2(C_j) [ (1 - W_ij) d1 X_i - h1 W_ij Σ_{k≠i} X_k ]                      (6)
 *   f2(Z) = Z³ / (1e-5³ + Z³)                                                              (7)
 *   dM_ji/dt = a2 f2(C_j) [ Y_i - M_ji ]                                                   (8)
 * </pre>
 *
 * <p>{@code J} is the number of items chunk {@code j} receives, {@code K} that of chunk {@code k},
 * {@code K∧J} the number they share. Chunks are arbitrary item subsets; {@link #prefixes} builds the
 * Figure 13 field (chunk {@code k} connected to items {@code 0..k}).
 *
 * <p><b>Constants as printed</b> (Appendix A.4-A.5): decay .1, excitatory gain 20, normalizer 10,
 * self-excitation .001, inhibitory gain 2, {@code f1} half-point 1e-6, {@code f2} half-point 1e-5,
 * {@code a1 = d1 = 1, h1 = 2, a2 = 1}, initial {@code W = M = .001}. Nothing is tuned.
 *
 * <p><b>Readings of the printed text that the text does not settle</b>, each a {@link Params} option
 * with the default the evidence selects (GP08 Figure 13 replication, 2026-12-05):
 * <ol>
 *   <li><b>{@code f1} acts on {@code [C]+}</b> ({@link Params#rectifyF1()}, default {@code true}).
 *       Eq (4) as printed is singular at {@code C³ = -1e-18} (C = -1e-6): the denominator vanishes
 *       and {@code f1} diverges, and the field blows up on the first negative excursion. Forced, not
 *       chosen. {@code f2} is rectified for the same reason ({@link Params#rectifyF2()}, singular at
 *       {@code C = -1e-5}); without it a negative chunk would open the learning gate.</li>
 *   <li><b>Inhibition includes {@code k = j}</b> ({@link Params#selfInhibition()}, default {@code true}),
 *       as the sum is printed ("the strength of competition depends upon how many items K∧J are
 *       shared"; K = J shares all J items). {@code false} drops the term from the numerator and from
 *       the normalizing denominator (the printed normalization "to equal 1" is kept over the
 *       remaining chunks); with no other chunk the inhibition is 0.</li>
 *   <li><b>Top-down feedback {@code Σ_j f1(C_j) M_ji}</b> into layer 6 is omitted in the paper's
 *       simulations (novel sequences); {@link ListParseCircuit} carries that option. This class only
 *       exposes {@link #feedback} and learns {@code M}.</li>
 *   <li><b>Learning surround.</b> Eq (6) prints {@code Σ_{k≠i} X_k}. Default: over the items chunk
 *       {@code j} is connected to, since weights exist only there and the A.5 prose says the learned
 *       weights are "competitively distributed among all the items that succeed in activating C_j";
 *       {@link Params#surroundAllItems()} sums over all items. The excitatory {@code Σ_i [X_i]+ W_ij} is
 *       over connected items. Eq (6) uses {@code X_i} as printed (layer 4 never goes negative:
 *       {@code dX >= 0} at {@code X = 0}).</li>
 *   <li><b>Chunk input from layer 4 or layer 6</b> ({@link Params#inputFromLayer6()}, default
 *       {@code false}: {@code X}, as Eqs 5 and 6 print). The A.5 heading is "Layer 6-to-2/3 Adaptive
 *       Filter", which suggests the chunks read {@code Y}; with the option the excitatory sum and the
 *       Eq (6) targets use {@code Y}. Eq (8) reads {@code Y} either way. Under it the Figure 13 winners
 *       reach 0.87..1.06e-7 at b=.2 and 1.12..1.55e-7 at b=.7 (dt 1e-5), against 1.16..1.38e-7 in the
 *       figure, but the ramp still falls at window 6 and chunk 6 is still negative while primed
 *       (ListParseFigure13Test, yReading_*).</li>
 *   <li><b>Learning is on</b> ({@link Params#learning()}). In the Figure 13 regime the chunk
 *       activities are about 1e-7, so {@code f2(C) ~ 1e-6}; over the 30 time units of the figure
 *       {@code W} would drift by about 7e-7 and {@code M} by about 3e-6 (computed in double; the FP32
 *       increments are below half an ulp of .001 and vanish). The equations are kept anyway.</li>
 * </ol>
 *
 * <p><b>Known mismatch with Figure 13 (unresolved, nothing tuned).</b> With the printed constants the
 * chunk order, transfer timing for chunks 1..5 and the winner/primed ordering match the figure, but the
 * winner amplitude is 25-35% low (0.80..0.99e-7 against 1.16..1.38e-7), the winner ramp falls after
 * window 4 where the figure rises, primed chunks are 5-25% low, and chunk 6 (all six items) goes negative
 * while primed (the figure shows +0.6..0.9e-7). The amplitude gap is a drive imbalance rather than a
 * small discrepancy: inserting the figure's own window-1 state ({@code C = 1.16, .72, .62, .58, .40, .62}
 * e-7) into the printed Eq (5) gives inhibition/excitation of 3.15, 3.18, 3.24, 3.34, 3.49, 3.71 for the
 * six chunks, and {@code C} goes as drive^(1/3), so the figure behaves as if inhibition were about 3.5
 * times weaker relative to excitation. Ruled out: the working-memory amplitude (X about .09, Y matching
 * Figure 12b), the input protocol, the J count, the time scale, W growth, field size, top-down feedback,
 * self-exclusion, and the layer 6 input reading above. See {@code ListParseFigure13Test}.
 *
 * <p><b>Integration.</b> Forward Euler, no clamping. The field is stiff near the {@code f1} threshold:
 * the self derivative of Eq (5) is {@code f1'(C_j) [2(1+C_j) K(1+K)/Σ_k K(1+K∧J) - (1-C_j) .001 J]}
 * with {@code f1' = 3 f1 (1-f1)/C}; for chunk 6 of the prefix field the bracket is {@code .75}, giving a
 * rate of {@code 1.8e4} per time unit at {@code C = .9e-7} and {@code 4.3e4} at {@code C = 1.38e-7}.
 * Euler is stable only for {@code rate·dt < 2}: {@code dt = 5e-5} holds at the model's amplitude (peak
 * {@code rate·dt = .91}) and would not at the figure's (2.1). The Layer 6 reading, with larger amplitudes,
 * needs {@code dt = 1e-5}. {@code ListParseFigure13Test} checks {@code max rate·dt < 1.5} over each run.
 * All state is in pre-allocated SoA arrays; {@link #step} allocates nothing and evaluates overlaps from
 * bitmasks (at most 64 items).
 *
 * <p>Solver tests drive this class directly (RDR-031) against a double-precision reference.
 *
 * @author Hal Hildebrand
 */
public final class ListParseMaskingField {

    /** Parameters of Eqs (4)-(8). Defaults are the printed constants and the evidence-selected readings. */
    public record Params(float decay, float excitationGain, float normalizer, float selfExcitation,
                         float inhibitionGain, float f1Half, float f2Half,
                         float a1, float d1, float h1, float a2, float wInit, float mInit,
                         boolean rectifyF1, boolean rectifyF2, boolean selfInhibition,
                         boolean surroundAllItems, boolean learning, boolean inputFromLayer6) {

        /** Appendix A.4-A.5 constants; f1/f2 rectified, self-inclusive inhibition, learning on. */
        public static Params published() {
            return new Params(0.1f, 20f, 10f, 0.001f, 2f, 1e-6f, 1e-5f,
                              1f, 1f, 2f, 1f, 0.001f, 0.001f,
                              true, true, true, false, true, false);
        }

        public Params withSelfInhibition(boolean v) {
            return new Params(decay, excitationGain, normalizer, selfExcitation, inhibitionGain, f1Half, f2Half,
                              a1, d1, h1, a2, wInit, mInit, rectifyF1, rectifyF2, v, surroundAllItems, learning, inputFromLayer6);
        }

        public Params withRectification(boolean f1, boolean f2) {
            return new Params(decay, excitationGain, normalizer, selfExcitation, inhibitionGain, f1Half, f2Half,
                              a1, d1, h1, a2, wInit, mInit, f1, f2, selfInhibition, surroundAllItems, learning, inputFromLayer6);
        }

        public Params withLearning(boolean v) {
            return new Params(decay, excitationGain, normalizer, selfExcitation, inhibitionGain, f1Half, f2Half,
                              a1, d1, h1, a2, wInit, mInit, rectifyF1, rectifyF2, selfInhibition,
                              surroundAllItems, v, inputFromLayer6);
        }

        public Params withSurroundAllItems(boolean v) {
            return new Params(decay, excitationGain, normalizer, selfExcitation, inhibitionGain, f1Half, f2Half,
                              a1, d1, h1, a2, wInit, mInit, rectifyF1, rectifyF2, selfInhibition, v, learning, inputFromLayer6);
        }

        public Params withInitialWeights(float w, float m) {
            return new Params(decay, excitationGain, normalizer, selfExcitation, inhibitionGain, f1Half, f2Half,
                              a1, d1, h1, a2, w, m, rectifyF1, rectifyF2, selfInhibition,
                              surroundAllItems, learning, inputFromLayer6);
        }

        /** Chunk input and the Eq (6) surround read from layer 6 {@code Y} instead of layer 4 {@code X}. */
        public Params withInputFromLayer6(boolean v) {
            return new Params(decay, excitationGain, normalizer, selfExcitation, inhibitionGain, f1Half, f2Half,
                              a1, d1, h1, a2, wInit, mInit, rectifyF1, rectifyF2, selfInhibition,
                              surroundAllItems, learning, v);
        }
    }

    private final Params p;
    private final int nItems;
    private final int nChunks;
    private final float f1Cube;
    private final float f2Cube;

    // chunk structure (fixed)
    private final int[] size;        // J
    private final int[] memberStart; // CSR offsets into members
    private final int[] members;
    private final long[] mask;
    private final float[] denom;     // Σ_k K(1 + K∧J), over k = j or not per Params.selfInhibition

    // state (SoA)
    private final float[] c;
    private final float[] w;         // [chunk * nItems + item], zero for unconnected items
    private final float[] m;         // [chunk * nItems + item], M_ji

    // scratch
    private final float[] s1;        // f1(C_k)
    private final float[] dc;
    private final float[] dw;
    private final float[] dm;

    /**
     * @param nItems     number of item cells (layer 4/6), at most 64
     * @param chunkItems for each chunk the item identities it is connected to, distinct
     * @param params     equation parameters
     */
    public ListParseMaskingField(int nItems, int[][] chunkItems, Params params) {
        if (nItems <= 0 || nItems > 64) throw new IllegalArgumentException("nItems must be 1..64: " + nItems);
        if (chunkItems.length == 0) throw new IllegalArgumentException("no chunks");
        this.p = params;
        this.nItems = nItems;
        this.nChunks = chunkItems.length;
        this.f1Cube = params.f1Half() * params.f1Half() * params.f1Half();
        this.f2Cube = params.f2Half() * params.f2Half() * params.f2Half();
        this.size = new int[nChunks];
        this.memberStart = new int[nChunks + 1];
        this.mask = new long[nChunks];
        int total = 0;
        for (int j = 0; j < nChunks; j++) {
            if (chunkItems[j].length == 0) throw new IllegalArgumentException("chunk " + j + " is empty");
            size[j] = chunkItems[j].length;
            memberStart[j] = total;
            total += size[j];
        }
        memberStart[nChunks] = total;
        this.members = new int[total];
        this.w = new float[nChunks * nItems];
        this.m = new float[nChunks * nItems];
        for (int j = 0; j < nChunks; j++) {
            long bits = 0L;
            for (int k = 0; k < size[j]; k++) {
                int item = chunkItems[j][k];
                if (item < 0 || item >= nItems) {
                    throw new IllegalArgumentException("chunk " + j + " item " + item + " outside 0.." + (nItems - 1));
                }
                if ((bits & (1L << item)) != 0L) {
                    throw new IllegalArgumentException("chunk " + j + " repeats item " + item);
                }
                bits |= 1L << item;
                members[memberStart[j] + k] = item;
                w[j * nItems + item] = params.wInit();
            }
            mask[j] = bits;
            Arrays.fill(m, j * nItems, (j + 1) * nItems, params.mInit());
        }
        this.denom = new float[nChunks];
        for (int j = 0; j < nChunks; j++) {
            double sum = 0;
            for (int k = 0; k < nChunks; k++) {
                if (k == j && !params.selfInhibition()) continue;
                sum += (double) size[k] * (1 + Long.bitCount(mask[j] & mask[k]));
            }
            denom[j] = (float) sum;
        }
        this.c = new float[nChunks];
        this.s1 = new float[nChunks];
        this.dc = new float[nChunks];
        this.dw = new float[nChunks * nItems];
        this.dm = new float[nChunks * nItems];
    }

    /**
     * The Figure 13 field: {@code nItems} chunks, chunk {@code k} (0-based) connected to items
     * {@code 0..k} ("connected only to the first k+1 items").
     */
    public static ListParseMaskingField prefixes(int nItems, Params params) {
        var chunks = new int[nItems][];
        for (int k = 0; k < nItems; k++) {
            chunks[k] = new int[k + 1];
            for (int i = 0; i <= k; i++) chunks[k][i] = i;
        }
        return new ListParseMaskingField(nItems, chunks, params);
    }

    // ------------------------------------------------------------------ dynamics

    /**
     * One explicit-Euler step of Eqs (5), (6) and (8) (the last two when {@link Params#learning()}).
     *
     * @param x layer 4 activities {@code X_i}, length at least {@link #getItemCount()}
     * @param y layer 6 activities {@code Y_i}, length at least {@link #getItemCount()} (read only by Eq 8)
     * @param dt step size
     */
    public void step(float[] x, float[] y, float dt) {
        if (x.length < nItems) throw new IllegalArgumentException("x length " + x.length + " < items " + nItems);
        if (y.length < nItems) throw new IllegalArgumentException("y length " + y.length + " < items " + nItems);
        float[] in = p.inputFromLayer6() ? y : x;             // the chunk input: X as printed, or Y
        for (int k = 0; k < nChunks; k++) s1[k] = f1(c[k]);
        for (int j = 0; j < nChunks; j++) {
            int row = j * nItems;
            float bu = 0f;                                    // Σ_i [in_i]+ W_ij
            for (int q = memberStart[j]; q < memberStart[j + 1]; q++) {
                int i = members[q];
                bu += Math.max(in[i], 0f) * w[row + i];
            }
            float num = 0f;                                   // Σ_k f1(C_k) K (1 + K∧J)
            long mj = mask[j];
            for (int k = 0; k < nChunks; k++) {
                if (k == j && !p.selfInhibition()) continue;
                num += s1[k] * size[k] * (1 + Long.bitCount(mj & mask[k]));
            }
            float inh = denom[j] > 0f ? p.inhibitionGain() * (1f + c[j]) * num / denom[j] : 0f;
            float exc = p.excitationGain() / (p.normalizer() + size[j]) * bu
                        + p.selfExcitation() * size[j] * s1[j];
            dc[j] = -p.decay() * c[j] + (1f - c[j]) * exc - inh;
        }
        if (p.learning()) {
            float sumAll = 0f;
            for (int i = 0; i < nItems; i++) sumAll += in[i];
            for (int j = 0; j < nChunks; j++) {
                int row = j * nItems;
                float gate = f2(c[j]);
                float sumConnected = 0f;
                for (int q = memberStart[j]; q < memberStart[j + 1]; q++) sumConnected += in[members[q]];
                float total = p.surroundAllItems() ? sumAll : sumConnected;
                for (int q = memberStart[j]; q < memberStart[j + 1]; q++) {
                    int i = members[q];
                    float others = total - in[i];             // Σ_{k≠i} X_k
                    dw[row + i] = p.a1() * gate * ((1f - w[row + i]) * p.d1() * in[i] - p.h1() * w[row + i] * others);
                }
                for (int i = 0; i < nItems; i++) dm[row + i] = p.a2() * gate * (y[i] - m[row + i]);
            }
            for (int j = 0; j < nChunks; j++) {
                int row = j * nItems;
                for (int q = memberStart[j]; q < memberStart[j + 1]; q++) w[row + members[q]] += dw[row + members[q]] * dt;
                for (int i = 0; i < nItems; i++) m[row + i] += dm[row + i] * dt;
            }
        }
        for (int j = 0; j < nChunks; j++) c[j] += dc[j] * dt;
    }

    /** Eq (4), on {@code [C]+} when {@link Params#rectifyF1()}. */
    public float f1(float v) {
        float u = p.rectifyF1() ? Math.max(v, 0f) : v;
        float u3 = u * u * u;
        return u3 / (f1Cube + u3);
    }

    /** Eq (7), on {@code [C]+} when {@link Params#rectifyF2()}. */
    public float f2(float v) {
        float u = p.rectifyF2() ? Math.max(v, 0f) : v;
        float u3 = u * u * u;
        return u3 / (f2Cube + u3);
    }

    /**
     * The layer 2/3 to layer 6 feedback of Eq (3): {@code out_i = Σ_j f1(C_j) M_ji}.
     *
     * @param out length at least {@link #getItemCount()}
     */
    public void feedback(float[] out) {
        if (out.length < nItems) throw new IllegalArgumentException("out length " + out.length + " < items " + nItems);
        for (int i = 0; i < nItems; i++) out[i] = 0f;
        for (int j = 0; j < nChunks; j++) {
            float s = f1(c[j]);
            int row = j * nItems;
            for (int i = 0; i < nItems; i++) out[i] += s * m[row + i];
        }
    }

    // ------------------------------------------------------------------ state and structure

    /** Zero the chunk activities. Learned weights {@code W}, {@code M} are kept. */
    public void reset() { Arrays.fill(c, 0f); }

    /** Live chunk activities {@code C_j} (zero-copy). */
    public float[] c() { return c; }

    /** Live bottom-up weights, {@code [chunk * getItemCount() + item]} (zero-copy). */
    public float[] w() { return w; }

    /** Live top-down weights {@code M_ji}, {@code [chunk * getItemCount() + item]} (zero-copy). */
    public float[] m() { return m; }

    /** Weight {@code W_ij} from item {@code i} to chunk {@code j}. */
    public float weight(int i, int j) { return w[j * nItems + i]; }

    /** Top-down weight {@code M_ji} from chunk {@code j} to item {@code i}. */
    public float memory(int j, int i) { return m[j * nItems + i]; }

    /** {@code J} of chunk {@code j}. */
    public int chunkSize(int j) { return size[j]; }

    /** Item identities chunk {@code j} is connected to (a copy). */
    public int[] chunkItems(int j) { return Arrays.copyOfRange(members, memberStart[j], memberStart[j + 1]); }

    /** {@code K∧J}: the number of items chunks {@code k} and {@code j} share. */
    public int overlap(int j, int k) { return Long.bitCount(mask[j] & mask[k]); }

    /** The inhibitory denominator {@code Σ_k K(1 + K∧J)} of chunk {@code j} (without {@code k = j} when excluded). */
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
}
