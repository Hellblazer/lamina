// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.stream.Stream;

/**
 * The scorer of registration {@code docs/ledger/registrations/r093-05-w2a-det.md} (RDR-106 Minimum Viable Validation, lamina-4z4). It runs W2a
 * (the middle item replaced by deterministic noise) at the default reading D on the trial positions the audit role selected, with the pass rule of
 * {@link CartwordCapability#w2}: the word is restored and perceived in order. Trial i is {@code CartwordCapability.word(seedFor("W2DET", i), i % 2, DET)},
 * the trial {@link CartwordCapability#draw} gives at position i. The claim's null is p <= {@link #DELTA}; a round passes when the exact one-sided
 * binomial probability of k or more passes of n at p = DELTA is at most {@link #ALPHA_ROUND}.
 *
 * <p>Usage: {@code CartwordConfirm <positions, comma-separated> <output tsv>}; prints the summary line. The scorer reads no seed and writes none.
 */
public final class CartwordConfirm {

    static final String STREAM = "W2" + CartwordCapability.Noise.DET;
    static final double DELTA = 0.90; // registration r093-05-w2a-det section 1: null p <= 0.90
    static final double ALPHA_ROUND = 0.05 / 2; // registration section 1: alpha 0.05, K = 2

    private CartwordConfirm() {}

    /** The trials at the given positions, as {@link CartwordCapability#draw} makes them. */
    static CartwordCapability.Trial[] trials(List<Integer> positions) {
        var t = new CartwordCapability.Trial[positions.size()];
        for (int k = 0; k < t.length; k++) {
            int i = positions.get(k);
            t[k] = CartwordCapability.word(new SplittableRandom(CartwordCapability.seedFor(STREAM, i)), i % 2, CartwordCapability.Noise.DET, false, 0);
        }
        return t;
    }

    /** Per trial, whether it passes W2a's rule at the default reading. */
    static boolean[] passes(List<Integer> positions) {
        var s = CartwordCapability.production();
        var tr = trials(positions);
        var o = CartwordCapability.run(s, tr, CartwordCapability.HORIZON_MS, false);
        boolean[] out = new boolean[tr.length];
        for (int k = 0; k < tr.length; k++) {
            out[k] = CartwordCapability.restored(o[k], tr[k], s.gammaL(), CartwordCapability.READOUT) && CartwordCapability.perceivedInOrder(o[k], tr[k]);
        }
        return out;
    }

    /** P(X >= k) for X ~ Binomial(n, p), summed exactly in double. */
    static double upperTail(int k, int n, double p) {
        double sum = 0;
        for (int i = Math.max(k, 0); i <= n; i++) {
            double logC = 0;
            for (int j = 1; j <= i; j++) {
                logC += Math.log(n - i + j) - Math.log(j);
            }
            sum += Math.exp(logC + i * Math.log(p) + (n - i) * Math.log1p(-p));
        }
        return Math.min(1, sum);
    }

    static String score(List<Integer> positions, Path out) throws IOException {
        boolean[] pass = passes(positions);
        var rows = new StringBuilder("position\tword\tpass\n");
        int k = 0;
        for (int j = 0; j < pass.length; j++) {
            rows.append(positions.get(j)).append('\t').append(positions.get(j) % 2).append('\t').append(pass[j] ? 1 : 0).append('\n');
            k += pass[j] ? 1 : 0;
        }
        double p = upperTail(k, pass.length, DELTA);
        String summary = String.format(Locale.ROOT, "w2a-det: %d of %d pass; P(X >= %d | n = %d, p = %.2f) = %.4g; %s at alpha/K = %.4f", k, pass.length, k, pass.length, DELTA, p,
                                       p <= ALPHA_ROUND ? "pass" : "fail", ALPHA_ROUND);
        if (out.getParent() != null) {
            Files.createDirectories(out.getParent());
        }
        Files.writeString(out, rows + "# " + summary + "\n");
        return summary;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: CartwordConfirm <positions, comma-separated> <output tsv>");
        }
        var positions = Stream.of(args[0].split("\\s*,\\s*")).map(Integer::valueOf).toList();
        if (positions.stream().distinct().count() != positions.size()) {
            throw new IllegalArgumentException("a position is listed twice");
        }
        System.out.println(score(positions, Path.of(args[1])));
    }
}
