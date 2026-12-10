// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.util.Locale;

/**
 * Restoration-path diagnosis (lamina-1eg, third pass): for the W2a trials of a noise form it reports, for the middle item,
 * the peaks of its working-memory X, top-down-primed Y, feature F and percept C^I against the percept threshold, the chunk
 * crossing time, and the presented-item scale, separately for the trials that restore and those that do not.
 * Run: {@code CartwordCapabilityRestore SETTING NOISE [SEEDNAME]} with NOISE DET or RANDOM.
 */
public final class CartwordCapabilityRestore {

    /** {@code CartwordCapabilityRestore SETTING NOISE SEEDNAME trace TRIAL}: the middle item's loop every 20 ms for one trial. */
    static void trace(CartwordCapability.Setting s, CartwordCapability.Trial t) {
        CartwordCircuit c = s.circuit().apply(1);
        t.begin();
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        int[] w = CartwordCapability.WORDS[t.word], rv = CartwordCapability.WORDS[1 - t.word];
        System.out.println("finalOnset " + t.finalOnset + " segments " + t.segments);
        System.out.println("ms\tCL word/rival\tZL word\tX mid\tY mid\tF mid\tE mid\tCI mid\tZFE mid\tZEI mid\tCI rivalMid\tX rivalMid\tF1 F3 E1 E3 (word items)");
        for (long step = 0; step < 500L * spm; step++) {
            t.write((float) ((double) step / spm), s.amplitude(), c.input(), 0, 1);
            c.step(CartwordProtocol.DT);
            if ((step + 1) % (20L * spm) == 0) {
                int ch = CartwordCapability.chunkOf(t.word), rc = CartwordCapability.chunkOf(1 - t.word), mid = w[1];
                System.out.printf(Locale.ROOT, "%d\t%.3f/%.3f\t%.3f\t%.4f\t%.3f\t%.3f\t%.4f\t%.3f\t%.3f\t%.3f\t%.3f\t%.4f%n", (step + 1) / spm,
                                  c.upperAt(CartwordCircuit.CL + ch, 0), c.upperAt(CartwordCircuit.CL + rc, 0), c.upperAt(CartwordCircuit.ZL + ch, 0),
                                  c.upperAt(CartwordCircuit.X + mid, 0), c.upperAt(CartwordCircuit.Y + mid, 0), c.lowerAt(CartwordCircuit.F + mid, 0),
                                  c.lowerAt(CartwordCircuit.E + mid, 0), c.lowerAt(CartwordCircuit.CI + mid, 0), c.lowerAt(CartwordCircuit.ZFE + mid, 0),
                                  c.lowerAt(CartwordCircuit.ZEI + mid, 0), c.lowerAt(CartwordCircuit.CI + rv[1], 0), c.upperAt(CartwordCircuit.X + rv[1], 0));
                System.out.printf(Locale.ROOT, "\t\t%.3f %.3f %.4f %.4f%n", c.lowerAt(CartwordCircuit.F + w[0], 0), c.lowerAt(CartwordCircuit.F + w[2], 0),
                                  c.lowerAt(CartwordCircuit.E + w[0], 0), c.lowerAt(CartwordCircuit.E + w[2], 0));
            }
        }
    }

    public static void main(String[] args) {
        CartwordCapability.Setting s = CartwordCapability.named(args[0]);
        CartwordCapability.Noise noise = CartwordCapability.Noise.valueOf(args[1]);
        String name = args.length > 2 ? args[2] : "W2" + noise;
        int m = CartwordCapability.ROUND, N = CartwordCapability.N;
        CartwordCapability.Trial[] tr = CartwordCapability.draw(name, 0, m, (r, i) -> CartwordCapability.word(r, i % 2, noise, false, 0));
        CartwordCircuit c = s.circuit().apply(m);
        if (args.length > 4 && args[3].equals("trace")) {
            trace(s, tr[Integer.parseInt(args[4])]);
            return;
        }
        for (CartwordCapability.Trial t : tr) t.begin();
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        float[] xMid = new float[m], yMid = new float[m], fMid = new float[m], ciMid = new float[m], ciMidAt = new float[m];
        float[] x1 = new float[m], ci1 = new float[m], tdMid = new float[m], cross = new float[m], xFin = new float[m], ciFin = new float[m];
        java.util.Arrays.fill(cross, -1f);
        for (long step = 0; step < 600L * spm; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < m; b++) tr[b].write(t, s.amplitude(), c.input(), b, m);
            c.step(CartwordProtocol.DT);
            if (step % spm == spm - 1) {
                float ms = (step + 1) / (float) spm;
                for (int b = 0; b < m; b++) {
                    int[] w = CartwordCapability.WORDS[tr[b].word];
                    int mid = w[1], fin = w[2], ch = CartwordCapability.chunkOf(tr[b].word);
                    xMid[b] = Math.max(xMid[b], c.upperAt(CartwordCircuit.X + mid, b));
                    yMid[b] = Math.max(yMid[b], c.upperAt(CartwordCircuit.Y + mid, b));
                    fMid[b] = Math.max(fMid[b], c.lowerAt(CartwordCircuit.F + mid, b));
                    float v = c.lowerAt(CartwordCircuit.CI + mid, b);
                    if (v > ciMid[b]) { ciMid[b] = v; ciMidAt[b] = ms; }
                    x1[b] = Math.max(x1[b], c.upperAt(CartwordCircuit.X + w[0], b));
                    ci1[b] = Math.max(ci1[b], c.lowerAt(CartwordCircuit.CI + w[0], b));
                    xFin[b] = Math.max(xFin[b], c.upperAt(CartwordCircuit.X + fin, b));
                    ciFin[b] = Math.max(ciFin[b], c.lowerAt(CartwordCircuit.CI + fin, b));
                    if (cross[b] < 0f && c.upperAt(CartwordCircuit.CL + ch, b) > s.gammaL()) cross[b] = ms;
                }
            }
        }
        System.out.println("setting " + s.name() + " noise " + noise + " stream " + name);
        System.out.println("trial\trestoredByHarness\tcrossWordChunk-finalOnset\tX1pk\tCI1pk\tXmidPk\tYmidPk\tFmidPk\tCImidPk(at ms)\tXfinPk\tCIfinPk");
        // regroup by pass/fail using the harness' own rule
        CartwordCapability.Obs[] o = CartwordCapability.run(s, tr, CartwordCapability.HORIZON_MS, false);
        double[][] sum = new double[2][9];
        int[] cnt = new int[2];
        for (int b = 0; b < m; b++) {
            boolean ok = CartwordCapability.restored(o[b], tr[b], s.gammaL());
            int g = ok ? 1 : 0;
            cnt[g]++;
            double[] v = {cross[b] < 0 ? Double.NaN : cross[b] - tr[b].finalOnset, x1[b], ci1[b], xMid[b], yMid[b], fMid[b], ciMid[b], xFin[b], ciFin[b]};
            for (int k = 0; k < 9; k++) if (!Double.isNaN(v[k])) sum[g][k] += v[k];
            if (b < 12) System.out.printf(Locale.ROOT, "%d\t%s\t%.0f\t%.4f\t%.3f\t%.4f\t%.4f\t%.3f\t%.3f(%.0f)\t%.4f\t%.3f%n", b, ok, v[0], v[1], v[2], v[3], v[4], v[5], v[6], ciMidAt[b], v[7], v[8]);
        }
        String[] lab = {"cross-final(ms)", "X1pk", "CI1pk", "XmidPk", "YmidPk", "FmidPk", "CImidPk", "XfinPk", "CIfinPk"};
        for (int g = 1; g >= 0; g--) {
            StringBuilder sb = new StringBuilder(g == 1 ? "RESTORED n=" : "NOT restored n=").append(cnt[g]).append(':');
            for (int k = 0; k < 9; k++) sb.append(String.format(Locale.ROOT, " %s %.4f;", lab[k], cnt[g] == 0 ? 0 : sum[g][k] / cnt[g]));
            System.out.println(sb);
        }
    }
}
