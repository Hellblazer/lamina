// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

/**
 * How often a draw of KG14's balanced weights (one vector per chunk size, its permutations over the chunks of a set) picks
 * exactly at 64 to 3,609 chunks, for two ways of drawing the vector (lamina-tj7.13; {@code docs/masking-field/kg14-draws}).
 * One list per length: the lists of one length share one outcome in a draw. Args: out-dir threads first-seed draws.
 */
final class Kg14WeightDraws {

    private Kg14WeightDraws() {}

    static final double DT = 1.0 / 256;
    static final int[][] LISTS = {{0}, {0, 1}, {0, 1, 2}, {0, 1, 2, 3}};

    /** FIXTURE: the recorded studies' vectors. SIMPLEX: normalized exponentials. UNIFORM: normalized uniforms on [0, 1], from the same uniforms. */
    enum Kind { FIXTURE, SIMPLEX, UNIFORM }

    static double[][] vectors(Kind kind, int seed, int n) {
        if (kind == Kind.FIXTURE) return Kg14Fixture.r(seed, n);
        var rng = new SplittableRandom(seed);
        double[][] r = new double[Kg14Params.MAX_LIST + 1][];
        for (int s = 2; s <= Kg14Params.MAX_LIST; s++) {
            r[s] = new double[s];
            for (int q = 0; q < s; q++) {
                double u = rng.nextDouble();
                r[s][q] = kind == Kind.SIMPLEX ? -Math.log(1 - u) : u;
            }
            double sum = Arrays.stream(r[s]).sum();
            for (int q = 0; q < s; q++) r[s][q] /= sum;
        }
        return r;
    }

    static String row(Kind kind, int seed, int n) {
        double[][] r = vectors(kind, seed, n);
        var d = Kg14Description.of(n, r, Kg14Params.CHOSEN);
        var picks = Kg14Readout.select(new Kg14Circuit(d, LISTS.length), LISTS, DT);
        var b = new StringBuilder(kind + "\t" + seed + "\t" + n + "\t" + d.chunkCount());
        for (int i = 0; i < LISTS.length; i++) b.append('\t').append(outcome(d, LISTS[i], picks[i].winner()));
        for (int s = 2; s <= Kg14Params.MAX_LIST; s++) b.append('\t').append(Arrays.stream(r[s]).max().orElseThrow());
        return b.toString();
    }

    /** exact, none, plusK (the list's items and K more), order (its items, another order) or other. */
    static String outcome(Kg14Description d, int[] list, int winner) {
        if (winner < 0) return "none";
        int[] got = d.orders()[winner];
        if (Arrays.equals(got, list)) return "exact";
        boolean all = Arrays.stream(list).allMatch(x -> Arrays.stream(got).anyMatch(y -> y == x));
        return !all ? "other" : got.length == list.length ? "order" : "plus" + (got.length - list.length);
    }

    public static void main(String[] a) throws IOException, InterruptedException {
        int threads = Integer.parseInt(a[1]), first = Integer.parseInt(a[2]), draws = Integer.parseInt(a[3]);
        List<Callable<String>> jobs = new ArrayList<>();
        for (int n = 9; n >= 4; n--) {
            int items = n;
            if (n >= 6) for (int s = 0; s < 10; s++) { int seed = s; jobs.add(() -> row(Kind.FIXTURE, seed, items)); }
            for (int s = first; s < first + draws; s++) {
                int seed = s;
                jobs.add(() -> row(Kind.SIMPLEX, seed, items));
                jobs.add(() -> row(Kind.UNIFORM, seed, items));
            }
        }
        List<String> rows = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(threads)) {
            for (var f : pool.invokeAll(jobs)) rows.add(f.resultNow());
        }
        rows.sort(null);
        rows.addFirst("kind\tseed\tn\tchunks\tlen1\tlen2\tlen3\tlen4\tmaxR2\tmaxR3\tmaxR4");
        Files.write(Path.of(a[0], "draws.tsv"), rows);
    }
}
