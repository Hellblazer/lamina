// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.lang.reflect.Field;
import java.util.Locale;

/**
 * R4 (i180's queue, check 4 of the donor note): prefix 1-2 against superset 1-2-3 in the cARTWORD port over a fine delay grid. Chunk 7
 * (1-4-5) is replaced by 1-2 through reflection on ChunkCode's member array before any circuit is built; src/main is unchanged.
 * Deterministic input (no noise). Diagnostic only. With the system property {@code prefix.conserve=true} the prefix's bottom-up row is rescaled on each
 * built circuit so that (70/|J|) sum W equals the printed chunks' 7, i.e. sum W = .20 (.12, .08), keeping its primacy gradient, as eq 17's text
 * requires: "normalized such that each chunk receives the same total bottom-up weight" (Grossberg and Kazerounian 2011). The row is shared with the step (K60), so the write reaches it.
 */
final class CartwordPrefixSuperset {
    static final int SUPERSET = 5, PREFIX = 6; // chunk 6 = 1-2-3, chunk 7 = 1-2 (0-based)
    static final float HORIZON = 600f; // engineering: as CartwordTransferControl

    static void swapInPrefix() throws ReflectiveOperationException {
        Field f = ChunkCode.class.getDeclaredField("MEMBERS");
        f.setAccessible(true);
        int[][] m = (int[][]) f.get(null);
        m[PREFIX] = new int[] {0, 1};
    }

    static final boolean CONSERVE = Boolean.getBoolean("prefix.conserve");
    // eq 17 p. 455: the conserved quantity is (70/|J|) sum W = 7 (items .1 at |J| 1, list chunks .30 at |J| 3), so a 2-item chunk sums to .20;
    // prefix.total overrides it (r4c first ran at .30, a misreading that ignored the item chunks)
    static final float LIST_TOTAL = Float.parseFloat(System.getProperty("prefix.total", "0.2"));

    /** Rescale chunk PREFIX's bottom-up row (eq 17 b_J, the upper module's second weighted sum) to LIST_TOTAL; returns the row's sum before and after. */
    static float[] conserve(CartwordCircuit c) throws ReflectiveOperationException {
        Field f = com.hellblazer.lamina.cortical.module.CorticalModule.class.getDeclaredField("sumDefs");
        f.setAccessible(true);
        var sums = (com.hellblazer.lamina.cortical.pathway.WeightedSum[]) f.get(c.upper());
        var rows = sums[1].byTarget();
        float before = 0f;
        for (int p = rows.start()[PREFIX]; p < rows.start()[PREFIX + 1]; p++) before += rows.value()[p];
        float after = 0f;
        for (int p = rows.start()[PREFIX]; p < rows.start()[PREFIX + 1]; p++) after += rows.value()[p] *= LIST_TOTAL / before;
        return new float[] {before, after};
    }

    static int argmax(float[] c) {
        int a = 0;
        for (int j = 1; j < c.length; j++) if (c[j] > c[a]) a = j;
        return a;
    }

    public static void main(String[] a) throws Exception {
        swapInPrefix();
        if (ChunkCode.members(PREFIX).length != 2) throw new IllegalStateException("swap failed");
        int C = ChunkCode.CHUNKS;
        String[] readings = a.length > 0 ? a[0].split(",") : new String[] {"D", "A", "P"};
        System.out.println("# prefix 1-2 = chunk 7, superset 1-2-3 = chunk 6; items 1 [0,50) 2 [50,100) silence d then 3 for 50 ms; horizon " + HORIZON);
        System.out.println("reading\tdelay_ms\tlead_at_onset\tprefix_at_onset\tsuperset_at_onset\tlead_at_horizon\tprefix_end\tsuperset_end\tsuperset_peak\tlead_changes_after_onset\tlast_change_ms");
        for (String rd : readings) {
            var s = CartwordCapability.named(rd);
            for (int k = 0; k <= 80; k++) {
                float d = 2.5f * k;
                var t = new CartwordCapability.Trial();
                t.segments.add(new CartwordProtocol.Segment(0, 50, 0));
                t.segments.add(new CartwordProtocol.Segment(50, 100, 1));
                t.segments.add(new CartwordProtocol.Segment(100 + d, 150 + d, 2));
                t.finalOnset = 100 + d;
                CartwordCircuit c = s.circuit().apply(1);
                if (CONSERVE) {
                    float[] ba = conserve(c);
                    if (k == 0) System.out.printf(Locale.ROOT, "# %s: prefix row sum %.3f -> %.3f%n", rd, ba[0], ba[1]);
                }
                t.begin();
                int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
                long steps = (long) (HORIZON * spm);
                float[] cl = new float[C];
                int leadOnset = -1, prev = -1, changes = 0;
                float pOn = 0, sOn = 0, peak = -9, lastChange = -1;
                boolean seen = false;
                for (long st = 0; st < steps; st++) {
                    float ms = (float) ((double) st / spm);
                    if (!seen && ms >= 100 + d) {
                        seen = true;
                        for (int j = 0; j < C; j++) cl[j] = c.upperAt(CartwordCircuit.CL + j, 0);
                        leadOnset = argmax(cl);
                        prev = leadOnset;
                        pOn = cl[PREFIX];
                        sOn = cl[SUPERSET];
                    }
                    t.write(ms, s.amplitude(), c.input(), 0, 1);
                    c.step(CartwordProtocol.DT);
                    if (seen) {
                        for (int j = 0; j < C; j++) cl[j] = c.upperAt(CartwordCircuit.CL + j, 0);
                        peak = Math.max(peak, cl[SUPERSET]);
                        int l = argmax(cl);
                        if (l != prev) { changes++; lastChange = ms; prev = l; }
                    }
                }
                for (int j = 0; j < C; j++) cl[j] = c.upperAt(CartwordCircuit.CL + j, 0);
                System.out.printf(Locale.ROOT, "%s\t%.1f\t%d\t%.3f\t%.3f\t%d\t%.3f\t%.3f\t%.3f\t%d\t%.1f%n", rd, d, leadOnset + 1, pOn, sOn, argmax(cl) + 1,
                                  cl[PREFIX], cl[SUPERSET], peak, changes, lastChange);
            }
        }
    }
}
