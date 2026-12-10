// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.util.Locale;

/**
 * Lock-in diagnosis for the random-noise failures of W2a and W3 (lamina-1eg, second pass). For the first 50 W2a
 * random-noise trials it reports, per trial, when the eventual winner among chunks 6 and 7 first crosses gamma_L
 * relative to the final item's onset, the item cells' state at that moment, and when the lead last changed.
 * Run: {@code CartwordCapabilityLockin SETTING [SEEDNAME]}; SEEDNAME other than the default draws a separate stream (calibration).
 */
public final class CartwordCapabilityLockin {

    public static void main(String[] args) {
        CartwordCapability.Setting s = CartwordCapability.named(args[0]);
        int m = CartwordCapability.ROUND;
        CartwordCapability.Trial[] tr = CartwordCapability.draw(args.length > 1 ? args[1] : "W2" + CartwordCapability.Noise.RANDOM, 0, m,
                                                              (r, i) -> CartwordCapability.word(r, i % 2,
                                                                                               CartwordCapability.Noise.RANDOM, false, 0));
        CartwordCircuit c = s.circuit().apply(m);
        for (CartwordCapability.Trial t : tr) t.begin();
        float dt = CartwordProtocol.DT;
        int spm = Math.round(1f / (dt * CartwordProtocol.MS_PER_UNIT));
        int A = CartwordCapability.CHUNK_OF_WORD_A, B = CartwordCapability.CHUNK_OF_WORD_B;
        float[] crossMs = new float[m], leadChangeMs = new float[m];
        int[] crossChunk = new int[m], lastLead = new int[m];
        float[][] xAtCross = new float[m][CartwordCapability.N];
        float[] finalAtCross = new float[m], finalAtOnsetLead = new float[m], marginAtOnset = new float[m];
        float[] clAtCross = new float[m], clOtherAtCross = new float[m];
        float[] finalHalfMs = new float[m]; // when the final item's X first reaches 0.1
        int[] leadAtOnset = new int[m];
        boolean[] atFinal = new boolean[m];
        java.util.Arrays.fill(crossMs, -1f);
        java.util.Arrays.fill(finalHalfMs, -1f);
        for (long step = 0; step < 600L * spm; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < m; b++) {
                CartwordCapability.Trial x = tr[b];
                if (!atFinal[b] && t >= x.finalOnset) {
                    atFinal[b] = true;
                    float c6 = c.upperAt(CartwordCircuit.CL + A, b), c7 = c.upperAt(CartwordCircuit.CL + B, b);
                    leadAtOnset[b] = c6 >= c7 ? A : B;
                    marginAtOnset[b] = Math.abs(c6 - c7);
                }
                x.write(t, s.amplitude(), c.input(), b, m);
            }
            c.step(dt);
            if (step % spm == spm - 1) {
                float ms = (step + 1) / (float) spm;
                for (int b = 0; b < m; b++) {
                    float c6 = c.upperAt(CartwordCircuit.CL + A, b), c7 = c.upperAt(CartwordCircuit.CL + B, b);
                    int lead = c6 >= c7 ? A : B;
                    float top = Math.max(c6, c7);
                    if (crossMs[b] < 0f && top > s.gammaL()) {
                        crossMs[b] = ms;
                        crossChunk[b] = lead;
                        clAtCross[b] = top;
                        clOtherAtCross[b] = Math.min(c6, c7);
                        for (int i = 0; i < CartwordCapability.N; i++) xAtCross[b][i] = c.upperAt(CartwordCircuit.X + i, b);
                        int fin = CartwordCapability.WORDS[tr[b].word][2];
                        finalAtCross[b] = c.upperAt(CartwordCircuit.X + fin, b);
                    }
                    if (top > s.gammaL() && lead != lastLead[b]) {
                        lastLead[b] = lead;
                        leadChangeMs[b] = ms;
                    }
                    int fin = CartwordCapability.WORDS[tr[b].word][2];
                    if (finalHalfMs[b] < 0f && c.upperAt(CartwordCircuit.X + fin, b) > 0.1f) finalHalfMs[b] = ms;
                }
            }
        }
        int won = 0, crossBeforeFinal = 0, leadAtOnsetWon = 0, crossChunkWon = 0, wordWon = 0, firstLeadWon = 0;
        double sumCrossRel = 0, sumFinalAtCross = 0, sumXmid = 0, sumLastChange = 0;
        int nCross = 0;
        StringBuilder rows = new StringBuilder("trial\tword\tfinalOnset\tcrossMs\tcross-final\tcrossChunk\tC^L top/other\tX_final@cross\tX_mid@cross\tleadAtOnset\tmargin\tlastLeadChange-final\tX_final>0.1 at(rel)\twinner@600\n");
        for (int b = 0; b < m; b++) {
            int w = tr[b].word, chunk = CartwordCapability.chunkOf(w);
            int win = CartwordCapability.C - 1 + 0; // placeholder overwritten below
            float c6 = c.upperAt(CartwordCircuit.CL + A, b), c7 = c.upperAt(CartwordCircuit.CL + B, b);
            int winner = c6 >= c7 ? A : B;
            boolean wordsChunkWins = winner == chunk;
            if (wordsChunkWins) wordWon++;
            if (leadAtOnset[b] == winner) leadAtOnsetWon++;
            if (crossMs[b] >= 0f) {
                nCross++;
                float rel = crossMs[b] - tr[b].finalOnset;
                if (rel < 0f) crossBeforeFinal++;
                if (crossChunk[b] == winner) crossChunkWon++;
                sumCrossRel += rel;
                sumFinalAtCross += finalAtCross[b];
                sumXmid += xAtCross[b][CartwordCapability.WORDS[w][1]];
                sumLastChange += leadChangeMs[b] - tr[b].finalOnset;
            }
            rows.append(String.format(Locale.ROOT, "%d\t%d\t%.0f\t%.0f\t%.0f\tc%d\t%.3f/%.3f\t%.4f\t%.4f\tc%d\t%.3f\t%.0f\t%.0f\tc%d%s%n",
                                      b, w, tr[b].finalOnset, crossMs[b], crossMs[b] - tr[b].finalOnset, crossChunk[b] + 1,
                                      clAtCross[b], clOtherAtCross[b], finalAtCross[b],
                                      xAtCross[b][CartwordCapability.WORDS[w][1]], leadAtOnset[b] + 1, marginAtOnset[b],
                                      leadChangeMs[b] - tr[b].finalOnset, finalHalfMs[b] - tr[b].finalOnset, winner + 1,
                                      wordsChunkWins ? " (word)" : " (rival)"));
        }
        System.out.println("setting " + s.name() + ", W2a random noise, trials 0-" + (m - 1));
        System.out.print(rows);
        System.out.printf(Locale.ROOT,
                          "word chunk wins %d/%d; first chunk to cross gamma_L is the winner %d/%d; leader at final onset is the winner %d/%d;%n"
                          + "crossing before the final onset %d/%d; mean crossing minus final onset %.1f ms; mean last lead change minus final onset %.1f ms;%n"
                          + "mean X_final at crossing %.4f; mean X_mid at crossing %.4f%n",
                          wordWon, m, crossChunkWon, nCross, leadAtOnsetWon, m, crossBeforeFinal, nCross,
                          sumCrossRel / nCross, sumLastChange / nCross, sumFinalAtCross / nCross, sumXmid / nCross);
    }
}
