// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * R2 of the resonance investigation (i180's queue): positive controls for hand-over in the cARTWORD port, on
 * {@link CartwordTransferControl}'s trials and scoring. From the final onset: (a) the rival's bottom-up feed cut (its row of eq 17's
 * b_J weights zeroed); (b) the rival's share of the word chunk's masking m_J removed; (c) both. (b) is applied after each step as the
 * exact Euler correction {@code + dt (x + floor) dq / scale}, where dq is the rival's term g_R |R| (1 + |R and J|) / D_J at the
 * pre-step state; the formula for m_J is checked against the kernel's scratch at every step. Diagnostic only.
 */
final class CartwordHandoverControl {
    static final int N = ChunkCode.ITEMS, C = ChunkCode.CHUNKS;
    static final int NONE = 0, BU = 1, MASK = 2, BOTH = 3;
    static final String[] CONDITION = {"neither", "rival bottom-up cut", "rival masking on word removed", "both"};
    static final float HORIZON = 600f; // engineering: as CartwordTransferControl
    static final float[] ONSETS = {100f, 130f, 160f}; // engineering: as CartwordTransferControl
    static final int TRIALS = 100; // engineering: as CartwordTransferControl

    record Result(boolean rivalLed, boolean ever, boolean end, float margin, float word, float rival) {}

    static double maxMaskError = 0.0;

    static UpperParams params(String reading) {
        return switch (reading) {
            case "D" -> UpperParams.published();
            case "A" -> UpperParams.readingA();
            case "P" -> UpperParams.printed();
            default -> throw new IllegalArgumentException(reading);
        };
    }

    static int cutBottomUp(CartwordCircuit c, int rival) {
        SparseRows w = c.upper().sums()[1].byTarget(); // eq 17 b_J: rows are chunks, columns items
        if (w.rows() != C || w.cols() != N) throw new IllegalStateException("sums()[1] is not eq 17's bottom-up sum");
        int cut = 0;
        for (int p = w.start()[rival]; p < w.start()[rival + 1]; p++) {
            w.value()[p] = 0f;
            cut++;
        }
        return cut;
    }

    /** g_K |K| (1 + |K and J|) / D_J for every K, at state c; [K][J]. */
    static double[][] maskTerms(UpperParams up, float[] c) {
        int[][] mem = ChunkCode.members();
        double[] g = new double[C];
        for (int k = 0; k < C; k++) {
            float x = up.rectifyChunkSignals() ? Math.max(c[k], 0f) : c[k];
            g[k] = Kernels.hill(x, up.hillExponent(), up.gHalf2());
        }
        double[][] t = new double[C][C];
        for (int j = 0; j < C; j++) {
            double d = 0.0;
            for (int k = 0; k < C; k++) {
                if (k == j && !up.maskingIncludesSelf()) continue;
                d += mem[k].length * (1.0 + overlap(mem[k], mem[j]));
            }
            for (int k = 0; k < C; k++) {
                if (k == j && !up.maskingIncludesSelf()) continue;
                t[k][j] = g[k] * mem[k].length * (1.0 + overlap(mem[k], mem[j])) / d;
            }
        }
        return t;
    }

    static int overlap(int[] a, int[] b) {
        int n = 0;
        for (int x : a) for (int y : b) if (x == y) n++;
        return n;
    }

    static Result run(CartwordCapability.Setting s, UpperParams up, int i, float onset, int cond) {
        CartwordCapability.Trial t = CartwordTransferControl.trial(i, onset);
        CartwordCircuit c = s.circuit().apply(1);
        t.begin();
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        long steps = (long) (HORIZON * spm);
        int word = CartwordCapability.chunkOf(t.word);
        boolean cut = cond == BU || cond == BOTH, unmask = cond == MASK || cond == BOTH;
        int rival = -1;
        boolean seen = false, ever = false;
        float[] pre = new float[C];
        for (long step = 0; step < steps; step++) {
            float ms = (float) ((double) step / spm);
            if (!seen && ms >= onset) {
                seen = true;
                rival = CartwordTransferControl.argmax(c, word);
                if (CartwordTransferControl.argmax(c, -1) == word) return new Result(false, false, false, 0f, 0f, 0f);
                if (cut && cutBottomUp(c, rival) <= 0) throw new IllegalStateException("no bottom-up taps for rival " + rival);
            }
            for (int j = 0; j < C; j++) pre[j] = c.upperAt(CartwordCircuit.CL + j, 0);
            t.write(ms, s.amplitude(), c.input(), 0, 1);
            c.step(CartwordProtocol.DT);
            if (seen) {
                double[][] mt = maskTerms(up, pre);
                double m = 0.0;
                for (int k = 0; k < C; k++) m += mt[k][word];
                float scratchM = c.upper().scratch()[CartwordCircuit.S_M + word]; // batch 1
                maxMaskError = Math.max(maxMaskError, Math.abs(m - scratchM));
                if (unmask) {
                    float[] st = c.upper().state();
                    int slot = CartwordCircuit.CL + word;
                    st[slot] += (float) (CartwordProtocol.DT * (pre[word] + up.chunkFloor()) * mt[rival][word] / up.chunkTimeScale());
                }
                if (CartwordTransferControl.argmax(c, -1) == word) ever = true;
            }
        }
        float w = c.upperAt(CartwordCircuit.CL + word, 0), r = c.upperAt(CartwordCircuit.CL + rival, 0);
        return new Result(true, ever, CartwordTransferControl.argmax(c, -1) == word, w - r, w, r);
    }

    public static void main(String[] a) {
        String[] readings = a.length > 0 ? a[0].split(",") : new String[] {"D", "A", "P"};
        System.out.println("# CartwordHandoverControl: trials " + TRIALS + ", horizon " + HORIZON + " ms");
        System.out.println("reading\tonset\tcondition\trival_led\tword_ever_largest\tword_largest_at_horizon\tmedian_margin\tmedian_word\tmedian_rival");
        for (String rd : readings) {
            var s = CartwordCapability.named(rd);
            var up = params(rd);
            for (float onset : ONSETS) {
                for (int cond = 0; cond < 4; cond++) {
                    int led = 0, ever = 0, end = 0;
                    List<Float> mg = new ArrayList<>(), wv = new ArrayList<>(), rv = new ArrayList<>();
                    for (int i = 0; i < TRIALS; i++) {
                        Result r = run(s, up, i, onset, cond);
                        if (!r.rivalLed()) continue;
                        led++;
                        if (r.ever()) ever++;
                        if (r.end()) end++;
                        mg.add(r.margin());
                        wv.add(r.word());
                        rv.add(r.rival());
                    }
                    System.out.printf(Locale.ROOT, "%s\t%.0f\t%s\t%d\t%d\t%d\t%.3f\t%.3f\t%.3f%n", rd, onset, CONDITION[cond], led, ever, end,
                                      CartwordTransferControl.median(mg), CartwordTransferControl.median(wv), CartwordTransferControl.median(rv));
                }
            }
        }
        System.out.printf(Locale.ROOT, "# max |m_J formula - kernel scratch| over all steps: %.3e%n", maxMaskError);
    }
}
