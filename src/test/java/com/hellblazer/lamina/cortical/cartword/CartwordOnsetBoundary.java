// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * W2c as a deterministic boundary (lamina-d21). Silence replaces the middle item, "1-_-3" or "1-_-5": item 1 is on for a fixed time, the final item
 * for 50 ms, and the onset of the final item is scanned in whole ms. A trial wins when at some whole ms the word's chunk is the largest C^L and above
 * gamma_L while C^I of the final item is above the percept threshold, and the middle item is never perceived (the reading of
 * {@link CartwordCapability#w2SilenceChunk}). The boundary is the last onset up to which every onset from {@link #FROM} wins.
 *
 * <p>The paper claims it at one onset: Fig 5 (Sec. IV C, p. 450) has item 1 at 0 to 50 ms, silence to 100 ms and the final item from 100 ms,
 * so the claim holds when the boundary is past {@link #CLAIM_MS}. The jittered pass proportion this replaces was the distribution function of the
 * harness's own timing (final onset d1 + g1 + d2 + g2) at the model's boundary: at D the 366 of 400 passes are P(onset at most 123 ms) = 0.914.
 *
 * <p>Run: {@code CartwordOnsetBoundary OUTFILE}. Written to docs/cartword/capability/out/w2c-boundary.tsv.
 */
public final class CartwordOnsetBoundary {

    private CartwordOnsetBoundary() {}

    /** The onset of the final item in Fig 5, and so the paper's claim: the word chunk drives the resonance at this onset. */
    static final int CLAIM_MS = 100;
    /** First and last onset scanned, ms. */
    static final int FROM = 60, TO = 160;
    static final float FINAL_MS = 50f;
    static final float[] ITEM1_MS = {40f, 50f, 60f};
    static final float[] DT_SCALE = {1f, 0.5f};
    /** The three readings and the five settings with a departure that earlier records scored W2c at. */
    static final List<String> SETTINGS = List.of("D", "A", "P", "A+D1", "P+D1", "A+D3:0.03", "P+D3:0.03", "P+D3:0.04:h0.005");
    static final String HEADER = "setting\tword\titem1_ms\tdt_scale\tboundary_ms\tfirst_loss_ms\twins_after_first_loss\tmargin_over_claim_ms\tclaim";

    /** One scan: its boundary, the first onset that loses, and how many onsets after that one win again. */
    record Result(String setting, int word, float item1Ms, float dtScale, int boundary, int firstLoss, int winsAfterLoss) {
        String line() {
            return String.format(Locale.ROOT, "%s\t%s\t%.0f\t%.2f\t%d\t%d\t%d\t%d\t%s", setting, word == CartwordCapability.WORD_A ? "1-_-3" : "1-_-5",
                                 item1Ms, dtScale, boundary, firstLoss, winsAfterLoss, boundary - CLAIM_MS, boundary > CLAIM_MS ? "holds" : "fails");
        }
    }

    /**
     * Which onsets from {@code FROM} to {@code TO} win, for one word, at the step {@code dtScale} times the production step. Fixed 50 ms final
     * item; item 1 on for {@code item1Ms}.
     */
    static boolean[] scan(CartwordCapability.Setting s, int word, float item1Ms, float dtScale) {
        int m = TO - FROM + 1;
        int finalItem = CartwordCapability.WORDS[word][2], mid = CartwordCapability.WORDS[word][1], chunk = CartwordCapability.chunkOf(word);
        CartwordCircuit c = s.circuit().apply(m);
        float dt = CartwordProtocol.DT * dtScale;
        int spm = Math.round(1f / (dt * CartwordProtocol.MS_PER_UNIT));
        float[] in = c.input();
        boolean[] win = new boolean[m], midSeen = new boolean[m];
        for (long step = 0; step < (long) CartwordCapability.HORIZON_MS * spm; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < m; b++) {
                for (int i = 0; i < CartwordCapability.N; i++) in[i * m + b] = 0f;
                if (t < item1Ms) in[CartwordCapability.WORDS[word][0] * m + b] = s.amplitude();
                int on = FROM + b;
                if (t >= on && t < on + FINAL_MS) in[finalItem * m + b] = s.amplitude();
            }
            c.step(dt);
            if (step % spm == spm - 1) { // each whole ms
                for (int b = 0; b < m; b++) {
                    if (c.lowerAt(CartwordCircuit.CI + mid, b) > CartwordCapability.PERCEPT) midSeen[b] = true;
                    if (!win[b] && c.lowerAt(CartwordCircuit.CI + finalItem, b) > CartwordCapability.PERCEPT) {
                        int arg = 0;
                        for (int j = 1; j < CartwordCapability.C; j++) {
                            if (c.upperAt(CartwordCircuit.CL + j, b) > c.upperAt(CartwordCircuit.CL + arg, b)) arg = j;
                        }
                        win[b] = arg == chunk && c.upperAt(CartwordCircuit.CL + chunk, b) > s.gammaL();
                    }
                }
            }
        }
        for (int b = 0; b < m; b++) win[b] &= !midSeen[b];
        return win;
    }

    static Result result(CartwordCapability.Setting s, int word, float item1Ms, float dtScale) {
        boolean[] w = scan(s, word, item1Ms, dtScale);
        int firstLoss = -1, after = 0;
        for (int b = 0; b < w.length; b++) {
            if (!w[b] && firstLoss < 0) firstLoss = FROM + b;
            else if (w[b] && firstLoss >= 0) after++;
        }
        int boundary = firstLoss < 0 ? TO : firstLoss - 1;
        return new Result(s.name(), word, item1Ms, dtScale, boundary, firstLoss, after);
    }

    static List<String> table(List<String> settings) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (String name : settings) {
            CartwordCapability.Setting s = CartwordCapability.named(name);
            for (float d1 : ITEM1_MS) {
                for (float scale : DT_SCALE) {
                    for (int word : new int[] {CartwordCapability.WORD_A, CartwordCapability.WORD_B}) {
                        lines.add(result(s, word, d1, scale).line());
                    }
                }
            }
        }
        return lines;
    }

    public static void main(String[] args) throws IOException {
        List<String> lines = table(SETTINGS);
        lines.forEach(System.out::println);
        Path file = Path.of(args[0]);
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        Files.write(file, lines);
    }
}
