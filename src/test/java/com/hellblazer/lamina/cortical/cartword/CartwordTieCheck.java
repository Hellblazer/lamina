// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

/** Paired deterministic-noise bias on the declared r093-05 exploration stream (lamina-htl). */
public final class CartwordTieCheck {
    private static final int POSITIONS = 150;
    private static final float[] EXCESSES = {0f, 1e-7f, -1e-7f, 1e-6f};

    private CartwordTieCheck() {}

    /** The diagnostic leader and margin are from the first qualifying LEAD sample, or -1 and NaN if absent. */
    record Result(int position, int word, float eps, boolean pass, int winner, float margin, int endWinner) {}

    static Result[] score(List<Integer> positions, float eps) {
        var setting = CartwordCapability.production();
        var trials = CartwordConfirm.trials(positions);
        for (var trial : trials) trial.eps = eps;
        var observations = CartwordCapability.run(setting, trials, CartwordCapability.HORIZON_MS, false);
        var results = new Result[trials.length];
        for (int i = 0; i < trials.length; i++) {
            var trial = trials[i];
            var obs = observations[i];
            boolean pass = CartwordCapability.restored(obs, trial, setting.gammaL(), CartwordCapability.READOUT)
                           && CartwordCapability.perceivedInOrder(obs, trial);
            results[i] = new Result(positions.get(i), trial.word, eps, pass, obs.firstLeaderWithFinal, obs.firstLeadMargin, obs.winner());
        }
        return results;
    }

    /** Writes tie-check.tsv. Chunk and word IDs are zero-based, with -1/NA for an absent leader. */
    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Usage: CartwordTieCheck OUTDIR");
        if (!CartwordCapability.SALT.isEmpty()) throw new IllegalArgumentException("The tie check requires the declared W2DET stream without cw.salt");
        var out = Path.of(args[0]);
        var positions = IntStream.range(0, POSITIONS).boxed().toList();
        // Assemble all rows before publishing a table that another process may score.
        var tsv = new StringBuilder("position\tword\teps\tpass\twinner\tmargin\n");
        for (float eps : EXCESSES) {
            for (Result r : score(positions, eps)) {
                tsv.append(r.position()).append('\t').append(r.word()).append('\t').append(r.eps()).append('\t')
                   .append(r.pass()).append('\t').append(r.winner()).append('\t')
                   .append(r.winner() < 0 ? "NA" : Float.toString(r.margin())).append('\n');
            }
        }
        Files.createDirectories(out);
        Files.writeString(out.resolve("tie-check.tsv"), tsv);
    }
}
