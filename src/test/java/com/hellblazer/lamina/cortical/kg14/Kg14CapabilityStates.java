// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.TestStats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * lamina-fs7.22, the quick route: the capabilities of analytic learned states, measured by sampling with 95 percent
 * intervals, and one real short run that checks the shortcut.
 *
 * <p>The closed form (RDR-099 control (f), 1 - d_j = 1 - exp(-n gamma_j) to 5e-5, d_j linear in passes to .970 over 440
 * passes at the printed rate): {@code W_j = T_j + (W_j(0) - T_j) d} over chunk j's taps, singletons unchanged (W = T = 1).
 * T_j is the probe's target ({@code probe_printed_trial0_seedN.json.gz}). The state is frozen as {@code float(W)} and read by
 * the same {@link Kg14Capability} readouts as any other field. The shortcut ignores sibling learning (N3, 7.7e-4) and the
 * drift of gamma_j as W moves; {@link #confirm} runs it for real and compares.
 *
 * <p>Sampling, all seeded and paired across states (the same pairs, lists and amplitudes meet every state):
 * <ul>
 *   <li>order: 500 pairs drawn without replacement from the 3,080 (list, other order of its items) pairs, own-order chunk's c
 *       strictly above the permuted-order chunk's at the crossing readout; Wilson interval.</li>
 *   <li>noise: 600 presentations per level (3 batches of 200 draws, each a random list with fresh per-pulse amplitudes
 *       {@code 1 + level u}, u uniform on [-1, 1]), winner is the list's own chunk; Wilson interval.</li>
 *   <li>margin: all 205 lists, at the trial's end (amendment 1: crossing + 1,280 steps), the picked chunk's c minus the best
 *       other c; median with a 95 percent bootstrap interval over lists (2,000 resamples), and the minimum.</li>
 *   <li>exact pick: all 205 lists, a count.</li>
 * </ul>
 * A state is better than another on a capability only if the two intervals do not overlap; the margin minimum has no interval
 * and is reported as a number.
 */
public final class Kg14CapabilityStates {

    static final int ORDER_SAMPLE = 500;
    static final int NOISE_BATCH = 200;
    static final int NOISE_BATCHES = 3; // 600 presentations per level
    static final int BOOTSTRAP = 2000;
    static final double Z = 1.96;

    private Kg14CapabilityStates() {}

    /** A proportion with its 95 percent Wilson interval. */
    record Interval(int k, int n, double lo, double hi) {
        double p() { return (double) k / n; }

        boolean above(Interval o) { return lo > o.hi; }

        boolean below(Interval o) { return hi < o.lo; }
    }

    static Interval wilson(int k, int n) {
        if (n == 0) return new Interval(k, n, Double.NaN, Double.NaN);
        var interval = TestStats.wilson(k, n, Z);
        return new Interval(k, n, interval.lo(), interval.hi());
    }

    /** A median with its bootstrap interval. */
    record MedianCi(double median, double lo, double hi) {
        boolean above(MedianCi o) { return lo > o.hi; }

        boolean below(MedianCi o) { return hi < o.lo; }
    }

    static MedianCi medianCi(double[] v, long seed) {
        SplittableRandom rng = new SplittableRandom(seed);
        double[] meds = new double[BOOTSTRAP], buf = new double[v.length];
        for (int b = 0; b < BOOTSTRAP; b++) {
            for (int i = 0; i < v.length; i++) {
                buf[i] = v[rng.nextInt(v.length)];
            }
            meds[b] = Kg14Capability.median(buf);
        }
        Arrays.sort(meds);
        return new MedianCi(Kg14Capability.median(v), meds[(int) Math.floor(0.025 * BOOTSTRAP)], meds[(int) Math.ceil(0.975 * BOOTSTRAP) - 1]);
    }

    /** One state's sampled measures. */
    record Sampled(int lists, int exact, Interval order, int orderAllWins, int orderAllPairs, Interval[] noise, MedianCi endMargin,
                   double endMarginMin, double crossMarginMedian, double crossMarginMin) {}

    /** The (list, other order) pairs of every multi-item list, in a fixed order. */
    static int[][] orderPairs(Kg14Description f) {
        int[][] sets = f.sets();
        List<int[]> out = new ArrayList<>();
        for (int j = 0; j < sets.length; j++) {
            if (sets[j].length < 2) {
                continue;
            }
            for (int k = 0; k < sets.length; k++) {
                if (k != j && Arrays.equals(sets[k], sets[j])) {
                    out.add(new int[] {j, k});
                }
            }
        }
        return out.toArray(int[][]::new);
    }

    static int[] sampleIndices(int population, int n, long seed) {
        int[] idx = new int[population];
        for (int i = 0; i < population; i++) {
            idx[i] = i;
        }
        SplittableRandom rng = new SplittableRandom(seed);
        for (int i = population - 1; i > 0; i--) { // Fisher-Yates
            int j = rng.nextInt(i + 1);
            int t = idx[i];
            idx[i] = idx[j];
            idx[j] = t;
        }
        return Arrays.copyOf(idx, n);
    }

    /** Measure a frozen field by the sampling plan. The seed fixes every draw and is the same for every state. */
    static Sampled sample(Kg14Description field, long seed, double dt) {
        int chunks = field.chunkCount();
        int[][] lists = field.orders();
        Kg14Circuit full = new Kg14Circuit(field, chunks);
        Kg14Capability.Readout clean = Kg14Capability.read(full, lists, dt, null);
        Kg14Capability.Readout end = Kg14Capability.readEnd(full, lists, dt);
        int exact = 0;
        double[] endMargin = new double[chunks], crossMargin = new double[chunks];
        for (int j = 0; j < chunks; j++) {
            int w = clean.picks()[j].winner();
            if (w == j) {
                exact++;
            }
            if (end.picks()[j].winner() != w) {
                throw new IllegalStateException("list " + j + ": the end-of-trial readout crossed differently");
            }
            float[] e = end.c()[j];
            int pick = w >= 0 ? w : Kg14Capability.argmax(e);
            endMargin[j] = (double) e[pick] - Kg14Capability.bestOther(e, pick);
            crossMargin[j] = Kg14Capability.winnerMargin(clean.c()[j]);
        }

        int[][] pairs = orderPairs(field);
        int allWins = 0;
        for (int[] p : pairs) {
            if (clean.c()[p[0]][p[0]] > clean.c()[p[0]][p[1]]) {
                allWins++;
            }
        }
        int wins = 0;
        for (int i : sampleIndices(pairs.length, ORDER_SAMPLE, seed ^ 0x0d)) {
            int[] p = pairs[i];
            if (clean.c()[p[0]][p[0]] > clean.c()[p[0]][p[1]]) {
                wins++;
            }
        }

        Kg14Circuit batch = new Kg14Circuit(field, NOISE_BATCH);
        Interval[] noise = new Interval[Kg14Capability.LEVELS.length];
        double period = (double) Kg14Params.ALPHA + Kg14Params.BETA;
        for (int l = 0; l < noise.length; l++) {
            int correct = 0;
            for (int bt = 0; bt < NOISE_BATCHES; bt++) {
                NoiseBatch draw = noiseBatch(seed, l, bt, chunks, lists);
                Kg14Capability.Readout r = Kg14Capability.read(batch, draw.subset(), dt, draw.amp());
                for (int b = 0; b < NOISE_BATCH; b++) {
                    if (r.picks()[b].winner() == draw.pick()[b]) {
                        correct++;
                    }
                }
            }
            noise[l] = wilson(correct, NOISE_BATCH * NOISE_BATCHES);
        }
        return new Sampled(chunks, exact, wilson(wins, ORDER_SAMPLE), allWins, pairs.length, noise, medianCi(endMargin, seed ^ 0x5eed),
                           Kg14Capability.min(endMargin), Kg14Capability.median(crossMargin), Kg14Capability.min(crossMargin));
    }

    /** The lists of one noise batch: the chunk drawn for each member, its list, and the amplitude of each of its pulses. */
    record NoiseBatch(int[] pick, int[][] subset, float[][] amp) {}

    static NoiseBatch noiseBatch(long seed, int level, int batch, int chunks, int[][] lists) {
        SplittableRandom rng = SeedStreams.kg14NoiseRng(seed, level, batch);
        int[] pick = new int[NOISE_BATCH];
        int[][] subset = new int[NOISE_BATCH][];
        float[][] amp = new float[NOISE_BATCH][];
        for (int b = 0; b < NOISE_BATCH; b++) {
            pick[b] = rng.nextInt(chunks);
            subset[b] = lists[pick[b]];
            amp[b] = new float[subset[b].length];
            for (int q = 0; q < amp[b].length; q++) {
                amp[b][q] = (float) (1 + Kg14Capability.LEVELS[level] * (2 * rng.nextDouble() - 1));
            }
        }
        return new NoiseBatch(pick, subset, amp);
    }

    // ------------------------------------------------------------------------------------------ states

    /** W_j = T_j + (W_j(0) - T_j) d over the taps of every multi-item chunk, singletons unchanged; frozen as float. */
    static Kg14Description analytic(Kg14Description field, double[][] t, double d) {
        return analytic(field, t, j -> d);
    }

    /** The same with a d per chunk (the per-chunk closed form {@code exp(-n gamma_j alpha / .001)}). */
    static Kg14Description analytic(Kg14Description field, double[][] t, java.util.function.IntToDoubleFunction d) {
        SparseRows rows = Kg14Capability.layout(field);
        double[] w0 = Kg14Capability.startWeights(field);
        double[] w = w0.clone();
        for (int j = 0; j < rows.rows(); j++) {
            if (rows.start()[j + 1] - rows.start()[j] < 2) {
                continue;
            }
            double dj = d.applyAsDouble(j);
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                double tp = t[j][rows.column()[p]];
                w[p] = tp + (w0[p] - tp) * dj;
            }
        }
        return Kg14Capability.frozen(field, w);
    }

    /** Chunk j's gate integral on its own list from W(0), from the probe's record (the prediction's gamma_j at the printed rate). */
    static double[] probeGamma(Path file, int seed, int chunks) throws IOException {
        Map<String, Object> o = ProbeJson.object(ProbeJson.readGz(file));
        if (((Double) o.get("seed")).intValue() != seed) {
            throw new IllegalStateException(file + " is not seed " + seed);
        }
        double[][] g = ProbeJson.matrix(o.get("gamma"));
        double[] own = new double[chunks];
        for (int j = 0; j < chunks; j++) {
            own[j] = g[j][j];
        }
        return own;
    }

    // ------------------------------------------------------------------------------------------ reports

    static String row(String label, Sampled s) {
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "%-26s exact %d/%d | margin(end) median %.4f [%.4f, %.4f] min %.4f | margin(crossing) median %.6f min %.6f | order %.4f [%.4f, %.4f] (%d/%d; all pairs %d/%d)",
                               label, s.exact(), s.lists(), s.endMargin().median(), s.endMargin().lo(), s.endMargin().hi(), s.endMarginMin(),
                               s.crossMarginMedian(), s.crossMarginMin(), s.order().p(), s.order().lo(), s.order().hi(), s.order().k(), s.order().n(),
                               s.orderAllWins(), s.orderAllPairs()));
        for (int l = 0; l < s.noise().length; l++) {
            Interval i = s.noise()[l];
            b.append(String.format(Locale.ROOT, " | noise %.0f%% %.4f [%.4f, %.4f] (%d/%d)", 100 * Kg14Capability.LEVELS[l], i.p(), i.lo(), i.hi(), i.k(), i.n()));
        }
        return b.append('\n').toString();
    }

    /** Against the reference state: better / worse / same, by interval overlap. */
    static String versus(String label, Sampled ref, Sampled s) {
        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "%-26s vs W(0):", label));
        b.append(" exact ").append(s.exact() > ref.exact() ? "more" : s.exact() < ref.exact() ? "fewer" : "same");
        b.append(", margin(end) median ").append(s.endMargin().above(ref.endMargin()) ? "better" : s.endMargin().below(ref.endMargin()) ? "worse" : "indistinguishable");
        b.append(" (min ").append(s.endMarginMin() > ref.endMarginMin() ? "up" : s.endMarginMin() < ref.endMarginMin() ? "down" : "same").append(')');
        b.append(", order ").append(s.order().above(ref.order()) ? "better" : s.order().below(ref.order()) ? "worse" : "indistinguishable");
        for (int l = 0; l < s.noise().length; l++) {
            b.append(String.format(Locale.ROOT, ", noise %.0f%% ", 100 * Kg14Capability.LEVELS[l]));
            b.append(s.noise()[l].above(ref.noise()[l]) ? "better" : s.noise()[l].below(ref.noise()[l]) ? "worse" : "indistinguishable");
        }
        return b.append('\n').toString();
    }

    /** Capability bar on a state against W(0) by the interval rule: exact no worse, two of margin, order, noise better. */
    static boolean bar(Sampled ref, Sampled s) {
        boolean margin = s.endMargin().above(ref.endMargin()) && s.endMarginMin() >= ref.endMarginMin();
        boolean order = s.order().above(ref.order());
        boolean noise = false, noiseWorse = false;
        for (int l = 0; l < s.noise().length; l++) {
            noise |= s.noise()[l].above(ref.noise()[l]);
            noiseWorse |= s.noise()[l].below(ref.noise()[l]);
        }
        noise &= !noiseWorse;
        return s.exact() >= ref.exact() && ((margin ? 1 : 0) + (order ? 1 : 0) + (noise ? 1 : 0)) >= 2;
    }

    // ------------------------------------------------------------------------------------------ the runs

    static final double[] DS = {0.5, 0.2, 0.1, 0.03, 0.01};

    /** Measure W(0) and the analytic states of seed's field at each d. */
    static void states(Path out, int seed, double[] ds) throws IOException {
        Files.createDirectories(out);
        Kg14Description field = Kg14Fixture.field(seed, Kg14Capability.ITEMS);
        double[][] t = Kg14Capability.probeTargets(Path.of("docs/masking-field/rdr-099/probe_printed_trial0_seed" + seed + ".json.gz"), seed, field.chunkCount());
        long sampleSeed = Kg14Capability.noiseSeed(seed);
        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "seed %d, analytic learned states W_j = T_j + (W_j(0) - T_j) d, intervals 95%%; sampling plan in Kg14CapabilityStates%n", seed));
        Sampled ref = sample(Kg14Capability.frozen(field, Kg14Capability.startWeights(field)), sampleSeed, Kg14Capability.DT);
        b.append(row("W(0)", ref));
        System.out.print(row("W(0)", ref));
        List<String> cmp = new ArrayList<>();
        for (double d : ds) {
            String label = String.format(Locale.ROOT, "d = %.2f", d);
            Sampled s = sample(analytic(field, t, d), sampleSeed, Kg14Capability.DT);
            b.append(row(label, s));
            cmp.add(versus(label, ref, s) + String.format(Locale.ROOT, "%-26s bar (interval rule): %s%n", label, bar(ref, s) ? "MET" : "not met"));
            System.out.print(row(label, s));
        }
        b.append('\n');
        cmp.forEach(b::append);
        Files.writeString(out.resolve("states-seed" + seed + ".txt"), b.toString());
        System.out.print(String.join("", cmp));
    }

    /**
     * The confirmation: {@code passes} real passes at rate {@code alpha}, the real d_j, and the capabilities of the real weights
     * beside the analytic states at the same median d (uniform) and at the per-chunk prediction.
     */
    static void confirm(Path out, Path work, int seed, int passes, float alpha) throws IOException {
        Files.createDirectories(out);
        Kg14Description field = Kg14Fixture.field(seed, Kg14Capability.ITEMS);
        int chunks = field.chunkCount();
        Path probe = Path.of("docs/masking-field/rdr-099/probe_printed_trial0_seed" + seed + ".json.gz");
        double[][] t = Kg14Capability.probeTargets(probe, seed, chunks);
        double[] gamma = probeGamma(probe, seed, chunks);
        long sampleSeed = Kg14Capability.noiseSeed(seed);
        SparseRows rows = Kg14Capability.layout(field);
        double[] w0 = Kg14Capability.startWeights(field);

        Path records = work.resolve("records-alpha-" + alpha);
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("seed", Integer.toString(seed));
        meta.put("departure", "learning rate alpha, RDR-100, lamina-fs7.22");
        long t0 = System.nanoTime();
        Kg14LearningProtocol.run(field, meta, Precision.COMPENSATED, Kg14Capability.DT, passes, passes, records, alpha);
        System.out.printf(Locale.ROOT, "(%d passes at alpha %s: %.0f s)%n", passes, alpha, (System.nanoTime() - t0) / 1e9);

        Kg14LearningProtocol.Checkpoint cp = Kg14LearningProtocol.readCheckpoint(records.resolve(Kg14LearningProtocol.checkpointFile(passes)));
        double[] real = Kg14Capability.dj(rows, w0, cp.weights(), t);
        double rate = alpha / Kg14Params.LEARNING_RATE;
        double[] predicted = new double[chunks];
        for (int j = 0; j < chunks; j++) {
            predicted[j] = field.chunkSize(j) < 2 ? Double.NaN : Math.exp(-passes * gamma[j] * rate);
        }
        double[] realMulti = Arrays.stream(real).filter(v -> !Double.isNaN(v)).toArray();
        double[] predMulti = Arrays.stream(predicted).filter(v -> !Double.isNaN(v)).toArray();
        double maxAbs = 0, worst = 0;
        int worstChunk = -1;
        for (int j = 0; j < chunks; j++) {
            if (!Double.isNaN(real[j])) {
                double diff = Math.abs(real[j] - predicted[j]);
                if (diff > maxAbs) {
                    maxAbs = diff;
                    worstChunk = j;
                }
            }
        }
        Kg14Capability.Passes scan = Kg14Capability.scanPasses(records, passes);
        double medianReal = Kg14Capability.median(realMulti);

        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "seed %d, %d real passes at alpha %s (%.3g x the printed rate), %d trials%n", seed, passes, alpha, rate, scan.trials()));
        b.append(String.format(Locale.ROOT, "real d_j: median %.5f, max %.5f, min %.5f; E1c (d_j <= .1) %d of %d%n", medianReal, Arrays.stream(realMulti).max().orElse(Double.NaN),
                               Arrays.stream(realMulti).min().orElse(Double.NaN), Arrays.stream(realMulti).filter(v -> v <= 0.1).count(), realMulti.length));
        b.append(String.format(Locale.ROOT, "predicted d_j = exp(-n gamma_j alpha/.001), gamma_j from the probe: median %.5f, max %.5f, min %.5f; worst |real - predicted| %.3e at chunk %d%n",
                               Kg14Capability.median(predMulti), Arrays.stream(predMulti).max().orElse(Double.NaN), Arrays.stream(predMulti).min().orElse(Double.NaN), maxAbs, worstChunk));
        b.append(String.format(Locale.ROOT, "N3 %.6e (trial %d); trials won by their own chunk %d of %d, no winner %d%n", scan.n3(), scan.n3Trial(), scan.ownWins(), scan.trials(), scan.noWinner()));
        System.out.print(b);

        Sampled ref = sample(Kg14Capability.frozen(field, w0), sampleSeed, Kg14Capability.DT);
        Sampled realS = sample(Kg14Capability.frozen(field, cp.weights()), sampleSeed, Kg14Capability.DT);
        Sampled uniform = sample(analytic(field, t, medianReal), sampleSeed, Kg14Capability.DT);
        Sampled perChunk = sample(analytic(field, t, j -> predicted[j]), sampleSeed, Kg14Capability.DT);
        for (String s : new String[] {row("W(0)", ref), row("real " + passes + " passes", realS), row(String.format(Locale.ROOT, "analytic d = %.5f", medianReal), uniform),
                                     row("analytic per-chunk gamma", perChunk), versus("real", ref, realS), versus("analytic uniform", ref, uniform),
                                     versus("analytic per-chunk", ref, perChunk)}) {
            b.append(s);
            System.out.print(s);
        }
        b.append(String.format(Locale.ROOT, "bar (interval rule) real: %s; analytic uniform: %s; analytic per-chunk: %s%n", bar(ref, realS) ? "MET" : "not met",
                               bar(ref, uniform) ? "MET" : "not met", bar(ref, perChunk) ? "MET" : "not met"));
        b.append(String.format(Locale.ROOT, "real vs analytic (intervals overlap?): exact %d / %d / %d; margin(end) median real [%.4f, %.4f] uniform [%.4f, %.4f] per-chunk [%.4f, %.4f]; order real [%.4f, %.4f] uniform [%.4f, %.4f];",
                               realS.exact(), uniform.exact(), perChunk.exact(), realS.endMargin().lo(), realS.endMargin().hi(), uniform.endMargin().lo(), uniform.endMargin().hi(),
                               perChunk.endMargin().lo(), perChunk.endMargin().hi(), realS.order().lo(), realS.order().hi(), uniform.order().lo(), uniform.order().hi()));
        for (int l = 0; l < realS.noise().length; l++) {
            b.append(String.format(Locale.ROOT, " noise %.0f%% real [%.4f, %.4f] uniform [%.4f, %.4f] per-chunk [%.4f, %.4f];", 100 * Kg14Capability.LEVELS[l], realS.noise()[l].lo(), realS.noise()[l].hi(),
                                   uniform.noise()[l].lo(), uniform.noise()[l].hi(), perChunk.noise()[l].lo(), perChunk.noise()[l].hi()));
        }
        b.append('\n');
        Files.writeString(out.resolve(String.format(Locale.ROOT, "confirm-seed%d-alpha%s-%dpasses.txt", seed, alpha, passes)), b.toString());
        // the kept record: manifest and the checkpoint, not the pass files
        Path kept = Files.createDirectories(out.resolve("records-alpha-" + alpha));
        try (var stream = Files.list(records)) {
            for (Path f : (Iterable<Path>) stream::iterator) {
                if (!f.getFileName().toString().startsWith("pass-")) {
                    Files.copy(f, kept.resolve(f.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    /** {@code states <out> <seed> [d...]} | {@code confirm <out> <work> <seed> <passes> <alpha>}. */
    public static void main(String[] args) throws IOException {
        if (args.length >= 3 && args[0].equals("states")) {
            double[] ds = args.length > 3 ? Arrays.stream(args, 3, args.length).mapToDouble(Double::parseDouble).toArray() : DS;
            states(Path.of(args[1]), Integer.parseInt(args[2]), ds);
        } else if (args.length == 6 && args[0].equals("confirm")) {
            confirm(Path.of(args[1]), Path.of(args[2]), Integer.parseInt(args[3]), Integer.parseInt(args[4]), Float.parseFloat(args[5]));
        } else {
            System.err.println("usage: states <out> <seed> [d...] | confirm <out> <work> <seed> <passes> <alpha>");
            System.exit(2);
        }
    }
}
