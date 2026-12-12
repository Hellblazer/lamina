// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.ReentrantLock;

/**
 * lamina-377: the KG14 field at scale, with the printed pool and the two candidate pools side by side. The bead is the
 * spec, and its bar was declared before any run: a candidate meets the capability when it gets the exact pick on every
 * list at 64, 205, 1,099 (the 1,000 of the bead) and 3,609 chunks on seeds 5 to 9, and keeps the order and 20% noise
 * scores of the learning capability at 205 no worse than CHOSEN.
 *
 * <p>A trial is one list of the field presented from rest, every chunk's own list (its {@code orders[j]}), all of a
 * field's lists as the members of one batch, read by {@link Kg14Readout#select} (eq 11) at the RDR-094 step; the correct
 * pick for list j is chunk j. A wrong winner w of list j is a superset steal when w's item set strictly contains j's, a
 * subset steal when strictly contained, a permutation steal when the sets are equal, otherwise other; no crossing by the
 * horizon is none.
 *
 * <p>Order and noise are the two scores {@code Kg14Capability} measures on a frozen field, with its definitions: order is
 * the fraction of (list, other order of its items) pairs where the own-order chunk's c exceeds the permuted-order chunk's
 * at the readout; noise is the fraction of presentations won by the list's own chunk when every pulse's amplitude is
 * multiplied by {@code 1 + .2 u}, u uniform on [-1, 1], 20 draws a list, the draw stream that of
 * {@code Kg14Capability.amplitudes} at level index 1 and {@code noiseSeed(seed)}. They are re-implemented here, not
 * called, so that this harness does not depend on a file under another agent's edit; {@code Kg14AtScaleTest} pins
 * CHOSEN's seed 5 against the numbers that harness recorded.
 *
 * <p>A candidate is {@code name[:key=value,...]}: {@code chosen} (the printed pool), {@code A} (size-normalized, key
 * {@code ref} = n0, default 5), {@code B} (softmax pool, key {@code kappa}, default {@link Kg14Selection#KAPPA}); any of
 * them takes {@code e}, {@code f}, {@code l}, {@code h} to change a gain from {@link Kg14Params#CHOSEN}.
 */
public final class Kg14AtScale {

    static final double DT = Kg14KitTest.STEP;
    static final double NOISE_LEVEL = 0.20;
    static final int NOISE_LEVEL_INDEX = 1; // Kg14Capability.LEVELS = {.10, .20, .30}
    static final int DRAWS = 20;

    private Kg14AtScale() {}

    // ------------------------------------------------------------------------------------------ candidates

    /** A named pool and its gains. */
    record Candidate(String spec, Kg14Selection selection, Kg14Params params) {

        static Candidate parse(String spec) {
            String[] head = spec.split(":", 2);
            java.util.Map<String, Double> kv = new java.util.HashMap<>();
            if (head.length == 2) {
                for (String pair : head[1].split(",")) {
                    String[] p = pair.split("=");
                    kv.put(p[0].trim(), Double.parseDouble(p[1]));
                }
            }
            Kg14Params c = Kg14Params.CHOSEN;
            Kg14Params params = new Kg14Params(kv.getOrDefault("e", (double) c.e()).floatValue(),
                                               kv.getOrDefault("f", (double) c.f()).floatValue(),
                                               kv.getOrDefault("l", (double) c.l()).floatValue(),
                                               kv.getOrDefault("h", (double) c.h()).floatValue());
            Kg14Selection sel = switch (head[0].toLowerCase(Locale.ROOT)) {
                case "chosen" -> Kg14Selection.PRINTED;
                case "a" -> Kg14Selection.sizeNormalized(kv.getOrDefault("ref", (double) Kg14Selection.REFERENCE_ITEMS).intValue());
                case "b" -> new Kg14Selection.SoftmaxPool(kv.getOrDefault("kappa", Kg14Selection.KAPPA));
                default -> throw new IllegalArgumentException("candidate " + spec);
            };
            return new Candidate(spec, sel, params);
        }

        /** The seed's field over n items with this candidate's gains. */
        Kg14Description field(int seed, int n) {
            return Kg14Description.of(n, Kg14Fixture.r(seed, n), params);
        }

        Kg14Circuit circuit(Kg14Description d, int batch) {
            return new Kg14Circuit(d, batch, selection);
        }
    }

    // ------------------------------------------------------------------------------------------ steals

    static final String[] KINDS = {"exact", "none", "superset", "subset", "permutation", "other"};

    /** The kind of a pick of {@code winner} for the list that chunk {@code own} codes: an index into {@link #KINDS}. */
    static int kind(int[][] sets, int own, int winner) {
        if (winner == own) {
            return 0;
        }
        if (winner < 0) {
            return 1;
        }
        int[] a = sets[own], b = sets[winner];
        int common = Kg14Equations.overlap(a, b);
        if (common == a.length && common == b.length) {
            return 4;
        }
        if (common == a.length) {
            return 2;
        }
        if (common == b.length) {
            return 3;
        }
        return 5;
    }

    /**
     * One field's every list.
     *
     * @param counts per kind of {@link #KINDS}
     * @param misses rows of the lists not picked exactly: {@code list, winner, kind, step}
     * @param steps  the longest readout step over the lists (the run's length)
     */
    record Scale(String candidate, int items, int seed, int chunks, int[] counts, List<int[]> misses, int medianStep, int steps,
                 double seconds) {
        int exact() { return counts[0]; }

        double nsPerStepPerList() { return seconds * 1e9 / steps / chunks; }
    }

    /** Present every list of {@code d} as one batch and classify each pick. */
    static Scale scale(Candidate cand, Kg14Description d, int seed, double dt) {
        int nc = d.chunkCount();
        Kg14Circuit circuit = cand.circuit(d, nc);
        int[][] lists = d.orders();
        int[][] sets = d.sets();
        long t0 = System.nanoTime();
        Kg14Readout.Pick[] picks = Kg14Readout.select(circuit, lists, dt);
        double seconds = (System.nanoTime() - t0) / 1e9;
        int[] counts = new int[KINDS.length];
        List<int[]> misses = new ArrayList<>();
        int[] at = new int[nc];
        int longest = 0;
        for (int j = 0; j < nc; j++) {
            int k = kind(sets, j, picks[j].winner());
            counts[k]++;
            at[j] = picks[j].step();
            longest = Math.max(longest, at[j]);
            if (k != 0) {
                misses.add(new int[] {j, picks[j].winner(), k, at[j]});
            }
        }
        int[] sorted = at.clone();
        Arrays.sort(sorted);
        return new Scale(cand.spec(), d.items(), seed, nc, counts, misses, sorted[nc / 2], longest, seconds);
    }

    // ------------------------------------------------------------------------------------------ a random sample of lists

    /**
     * The 95% Wilson score interval of {@code k} successes in {@code n}: {lower, upper}.
     *
     * <p>Over lists it is only as good as the lists are independent, and in this harness they are not: the field is unchanged by relabeling the
     * items, so every list of one length in one draw has one outcome ({@link Kg14DrawOutcomes}). The sample and strata rows below carry it for
     * the record; read a bound over {@code n} lists as a bound over the draws that hold them (one draw per row and length), and take
     * intervals over draws from {@code summarize.py} (section DRAWS).
     */
    static double[] wilson(int k, int n) {
        double z = 1.959963984540054; // engineering: the 97.5th percentile of the standard normal
        double p = (double) k / n, z2 = z * z;
        double centre = (p + z2 / (2 * n)) / (1 + z2 / n);
        double half = z * Math.sqrt(p * (1 - p) / n + z2 / (4.0 * n * n)) / (1 + z2 / n);
        return new double[] {Math.max(0, centre - half), Math.min(1, centre + half)};
    }

    /**
     * The one-sided 95% (Clopper-Pearson) upper bound of a failure rate with {@code failures} observed in {@code n} (lists of one draw are replicas,
     * see {@link #wilson}): the p
     * at which {@code P(X <= failures) = .05}, found by bisection on the binomial tail. {@code 1 - .05^(1/n)} when none.
     */
    static double failureUpperBound(int failures, int n) {
        double lo = (double) failures / n, hi = 1;
        for (int i = 0; i < 100; i++) {
            double mid = 0.5 * (lo + hi);
            double tail = 0, term = Math.pow(1 - mid, n);
            for (int k = 0; k <= failures; k++) {
                tail += term;
                term *= (double) (n - k) / (k + 1) * mid / (1 - mid);
            }
            if (tail > 0.05) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return hi;
    }

    /** {@code count} distinct chunk indices of {@code chunks}, drawn without replacement from a stream fixed by (seed, items). */
    static int[] sampleOf(int chunks, int count, int seed, int items) {
        if (count > chunks) {
            throw new IllegalArgumentException(count + " lists of " + chunks);
        }
        SplittableRandom rng = new SplittableRandom(0x5a17L * 1_000_003L + seed * 101L + items);
        int[] all = new int[chunks];
        for (int j = 0; j < chunks; j++) {
            all[j] = j;
        }
        for (int j = 0; j < count; j++) {
            int k = j + rng.nextInt(chunks - j);
            int t = all[j];
            all[j] = all[k];
            all[k] = t;
        }
        int[] out = Arrays.copyOf(all, count);
        Arrays.sort(out);
        return out;
    }

    /** {@code lists} random stored lists of the field, presented as one batch; {@link Scale#misses} rows name the chunk index. */
    static Scale sample(Candidate cand, Kg14Description d, int seed, int lists, double dt) {
        int nc = d.chunkCount();
        int[] chosen = sampleOf(nc, lists, seed, d.items());
        int[][] all = d.orders(), sets = d.sets();
        int[][] presented = new int[lists][];
        for (int q = 0; q < lists; q++) {
            presented[q] = all[chosen[q]];
        }
        Kg14Circuit circuit = cand.circuit(d, lists);
        long t0 = System.nanoTime();
        Kg14Readout.Pick[] picks = Kg14Readout.select(circuit, presented, dt);
        double seconds = (System.nanoTime() - t0) / 1e9;
        int[] counts = new int[KINDS.length];
        List<int[]> misses = new ArrayList<>();
        int[] at = new int[lists];
        int longest = 0;
        for (int q = 0; q < lists; q++) {
            int k = kind(sets, chosen[q], picks[q].winner());
            counts[k]++;
            at[q] = picks[q].step();
            longest = Math.max(longest, at[q]);
            if (k != 0) {
                misses.add(new int[] {chosen[q], picks[q].winner(), k, at[q]});
            }
        }
        int[] sorted = at.clone();
        Arrays.sort(sorted);
        return new Scale(cand.spec(), d.items(), seed, lists, counts, misses, sorted[lists / 2], longest, seconds);
    }

    // ------------------------------------------------------------------------------------------ strata by list length

    /**
     * The chunks to present for a stratified run: every chunk of 1 to {@code Kg14Params.MAX_LIST - 1} items, and {@code top}
     * chunks drawn without replacement from the chunks of {@link Kg14Params#MAX_LIST} items.
     */
    static int[] strataIndices(Kg14Description d, int top, int seed) {
        List<Integer> all = new ArrayList<>(), longest = new ArrayList<>();
        for (int j = 0; j < d.chunkCount(); j++) {
            (d.chunkSize(j) < Kg14Params.MAX_LIST ? all : longest).add(j);
        }
        int[] pick = sampleOf(longest.size(), top, seed, d.items() + 1000);
        for (int q : pick) {
            all.add(longest.get(q));
        }
        return all.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Per list length: lists presented, exact picks, and the count of each kind. */
    record Stratum(int size, int lists, int[] counts) {
        int exact() { return counts[0]; }
    }

    /** Present chunks {@code idx}' lists as one batch; one {@link Stratum} per list length and the misses. */
    static List<Stratum> strata(Candidate cand, Kg14Description d, int[] idx, double dt, List<int[]> misses) {
        int[][] orders = d.orders(), sets = d.sets();
        int[][] presented = new int[idx.length][];
        for (int q = 0; q < idx.length; q++) {
            presented[q] = orders[idx[q]];
        }
        Kg14Readout.Pick[] picks = Kg14Readout.select(cand.circuit(d, idx.length), presented, dt);
        int[][] counts = new int[Kg14Params.MAX_LIST + 1][KINDS.length];
        int[] lists = new int[Kg14Params.MAX_LIST + 1];
        for (int q = 0; q < idx.length; q++) {
            int size = d.chunkSize(idx[q]);
            int k = kind(sets, idx[q], picks[q].winner());
            lists[size]++;
            counts[size][k]++;
            if (k != 0) {
                misses.add(new int[] {idx[q], picks[q].winner(), k, picks[q].step()});
            }
        }
        List<Stratum> out = new ArrayList<>();
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) {
            out.add(new Stratum(s, lists[s], counts[s]));
        }
        return out;
    }

    static final String STRATA_HEADER = "candidate\titems\tchunks\tseed\tlistSize\tlists\texact\twilsonLo\twilsonHi\tfailureUpper95\tnone\tsuperset\tsubset\tpermutation\tother";

    /** Every list of up to 3 items and {@code top} random 4-item lists of each (candidate, items, seed), one field per task. */
    static void runStrata(Path out, List<Candidate> cands, int[] items, int[] seeds, int top, int threads, double dt) throws IOException {
        Files.createDirectories(out);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> done = new ArrayList<>();
        for (int n : items) {
            for (Candidate cand : cands) {
                for (int seed : seeds) {
                    done.add(pool.submit(() -> {
                        Kg14Description d = cand.field(seed, n);
                        int[][] orders = d.orders();
                        List<int[]> misses = new ArrayList<>();
                        List<Stratum> strata = strata(cand, d, strataIndices(d, top, seed), dt, misses);
                        try {
                            for (int[] m : misses) {
                                append(out.resolve("misses-strata.tsv"), MISS_HEADER,
                                       String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%s\t%d\t%s\t%s\t%d", cand.spec(), n, seed, m[0],
                                                     Arrays.toString(orders[m[0]]).replace(" ", ""), m[1],
                                                     m[1] < 0 ? "-" : Arrays.toString(orders[m[1]]).replace(" ", ""), KINDS[m[2]], m[3]));
                            }
                            for (Stratum st : strata) {
                                double[] w = wilson(st.exact(), st.lists());
                                String line = String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%d\t%d\t%d\t%.6f\t%.6f\t%.6f\t%d\t%d\t%d\t%d\t%d", cand.spec(), n,
                                                            d.chunkCount(), seed, st.size(), st.lists(), st.exact(), w[0], w[1],
                                                            failureUpperBound(st.lists() - st.exact(), st.lists()), st.counts()[1], st.counts()[2],
                                                            st.counts()[3], st.counts()[4], st.counts()[5]);
                                append(out.resolve("strata.tsv"), STRATA_HEADER, line);
                                System.out.println(line);
                            }
                        } catch (IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                        return null;
                    }));
                }
            }
        }
        await(done, pool);
    }

    // ------------------------------------------------------------------------------------------ order and noise

    /** The two scores of one field at 205 chunks. */
    record OrderNoise(String candidate, int seed, int lists, int orderPairs, int orderWins, int noiseCorrect, int noisePresentations) {
        double order() { return (double) orderWins / orderPairs; }

        double noise() { return (double) noiseCorrect / noisePresentations; }
    }

    static long noiseSeed(int seed) { return 0x6b6731340000L + seed; }

    /** Pulse amplitudes of one draw: {@code 1 + level u} per pulse of every list, the stream of {@code Kg14Capability}. */
    static float[][] amplitudes(int[][] lists, double level, long noiseSeed, int levelIndex, int draw) {
        SplittableRandom rng = new SplittableRandom(noiseSeed * 1_000_003L + levelIndex * 10_007L + draw);
        float[][] amp = new float[lists.length][];
        for (int b = 0; b < lists.length; b++) {
            amp[b] = new float[lists[b].length];
            for (int q = 0; q < lists[b].length; q++) {
                amp[b][q] = (float) (1 + level * (2 * rng.nextDouble() - 1));
            }
        }
        return amp;
    }

    /** A batch of readouts: each list's pick and the c of every chunk at its readout. */
    record Readout(Kg14Readout.Pick[] picks, float[][] c) {}

    /** Present each list through {@link Kg14Readout#select}, pulse q of list b scaled by {@code amp[b][q]} if given. */
    static Readout read(Kg14Circuit circuit, int[][] lists, double dt, float[][] amp) {
        int batch = circuit.batch(), n = circuit.items(), nc = circuit.chunks();
        int steps = Kg14Protocol.steps(dt);
        float[][] c = new float[lists.length][];
        boolean[] done = new boolean[lists.length];
        double period = (double) Kg14Params.ALPHA + Kg14Params.BETA;
        var observer = new Kg14Readout.StepObserver() {
            @Override
            public void before(int step) {
                if (amp == null) {
                    return;
                }
                int q = (int) Math.floor(step * dt / period);
                float[] input = circuit.input();
                for (int b = 0; b < lists.length; b++) {
                    if (!done[b] && q < lists[b].length && amp[b][q] != 1f) {
                        for (int i = 0; i < n; i++) {
                            input[i * batch + b] *= amp[b][q];
                        }
                    }
                }
            }

            @Override
            public void after(int step, int[] winner) {
                float[] state = circuit.upper().state();
                for (int b = 0; b < lists.length; b++) {
                    if (done[b]) {
                        continue;
                    }
                    float max = state[b];
                    for (int j = 1; j < nc; j++) {
                        max = Math.max(max, state[j * batch + b]);
                    }
                    if (max > Kg14Params.THRESHOLD || step == steps - 1) {
                        float[] col = new float[nc];
                        for (int j = 0; j < nc; j++) {
                            col[j] = state[j * batch + b];
                        }
                        c[b] = col;
                        done[b] = true;
                    }
                }
            }
        };
        return new Readout(Kg14Readout.select(circuit, lists, dt, observer), c);
    }

    static OrderNoise orderNoise(Candidate cand, int seed, double dt) {
        Kg14Description field = cand.field(seed, 5);
        int nc = field.chunkCount();
        int[][] lists = field.orders(), sets = field.sets();
        Kg14Circuit circuit = cand.circuit(field, nc);
        Readout clean = read(circuit, lists, dt, null);
        int pairs = 0, wins = 0;
        for (int j = 0; j < nc; j++) {
            if (sets[j].length < 2) {
                continue;
            }
            for (int k = 0; k < nc; k++) {
                if (k != j && Arrays.equals(sets[k], sets[j])) {
                    pairs++;
                    if (clean.c()[j][j] > clean.c()[j][k]) {
                        wins++;
                    }
                }
            }
        }
        int correct = 0;
        for (int d = 0; d < DRAWS; d++) {
            Readout r = read(circuit, lists, dt, amplitudes(lists, NOISE_LEVEL, noiseSeed(seed), NOISE_LEVEL_INDEX, d));
            for (int j = 0; j < nc; j++) {
                if (r.picks()[j].winner() == j) {
                    correct++;
                }
            }
        }
        return new OrderNoise(cand.spec(), seed, nc, pairs, wins, correct, nc * DRAWS);
    }

    // ------------------------------------------------------------------------------------------ step cost

    /** Nanoseconds a step takes, batch 1, the list 0 1 2 3 presented; the mean of {@code steps} after a warm-up. */
    static double stepNanos(Candidate cand, int items, double dt, int warm, int steps) {
        Kg14Description d = cand.field(0, items);
        Kg14Circuit circuit = cand.circuit(d, 1);
        int[] list = {0, 1, 2, 3};
        int s = 0;
        for (; s < warm; s++) {
            Kg14Protocol.write(list, s, dt, circuit.input(), items, 0, 1);
            circuit.step((float) dt);
        }
        long t0 = System.nanoTime();
        for (int k = 0; k < steps; k++, s++) {
            Kg14Protocol.write(list, s, dt, circuit.input(), items, 0, 1);
            circuit.step((float) dt);
        }
        return (System.nanoTime() - t0) / (double) steps;
    }

    // ------------------------------------------------------------------------------------------ trace

    /** The trace header: time, the list's own chunk, the best other chunk, and how sharp a softmax pool is (max beta g). */
    static final String TRACE_HEADER = "step\tt\tcOwn\tcBestOther\tbestOther\tmaxBetaG\tmOwn\tmBestOther";

    /**
     * Present chunk {@code own}'s list alone and record every {@code every}th step to {@code horizon} steps: c of the own
     * chunk and of the largest other chunk, the largest {@code beta g} over the field (0 for a pool without a
     * temperature) and the masking each of the two receives. Shows what the pool sees while the race is decided.
     */
    static void trace(Path file, Candidate cand, Kg14Description d, int own, double dt, int every, int horizon) throws IOException {
        Kg14Circuit circuit = cand.circuit(d, 1);
        double beta = cand.selection() instanceof Kg14Selection.SoftmaxPool p ? p.beta(d.chunkCount()) : 0.0;
        int[] list = d.orders()[own];
        StringBuilder out = new StringBuilder(TRACE_HEADER).append('\n');
        for (int s = 0; s < horizon; s++) {
            Kg14Protocol.write(list, s, dt, circuit.input(), d.items(), 0, 1);
            circuit.step((float) dt);
            if ((s + 1) % every == 0) {
                int best = -1;
                float top = Float.NEGATIVE_INFINITY, maxC = Float.NEGATIVE_INFINITY;
                for (int j = 0; j < circuit.chunks(); j++) {
                    float c = circuit.c(j, 0);
                    maxC = Math.max(maxC, c);
                    if (j != own && c > top) {
                        top = c;
                        best = j;
                    }
                }
                double w = Math.max(maxC, 0);
                double maxBetaG = beta * w * w / (w * w + (double) Kg14Params.G0 * Kg14Params.G0);
                out.append(String.format(Locale.ROOT, "%d\t%.4f\t%.6f\t%.6f\t%d\t%.5f\t%.6e\t%.6e%n", s + 1, (s + 1) * dt, circuit.c(own, 0), top,
                                         best, maxBetaG, circuit.masking(own, 0), circuit.masking(best, 0)));
            }
        }
        Files.writeString(file, out.toString());
    }

    // ------------------------------------------------------------------------------------------ runs and records

    private static final ReentrantLock WRITE = new ReentrantLock();

    static void append(Path file, String header, String line) throws IOException {
        WRITE.lock();
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, header + "\n");
            }
            Files.writeString(file, line + "\n", StandardOpenOption.APPEND);
        } finally {
            WRITE.unlock();
        }
    }

    static final String SCALE_HEADER = "candidate\titems\tchunks\tseed\texact\tnone\tsuperset\tsubset\tpermutation\tother\tmedianStep\tlongestStep\tseconds\tnsPerStepPerList";
    static final String MISS_HEADER = "candidate\titems\tseed\tlist\tlistItems\twinner\twinnerItems\tkind\tstep";
    static final String ORDER_HEADER = "candidate\tseed\tlists\torderPairs\torderWins\torder\tnoiseCorrect\tnoisePresentations\tnoise20";
    static final String COST_HEADER = "candidate\titems\tchunks\tnsPerStepBatch1Min\tnsPerStepBatch1Median";

    static String row(Scale s) {
        return String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%.1f\t%.1f", s.candidate(), s.items(), s.chunks(),
                             s.seed(), s.counts()[0], s.counts()[1], s.counts()[2], s.counts()[3], s.counts()[4], s.counts()[5],
                             s.medianStep(), s.steps(), s.seconds(), s.nsPerStepPerList());
    }

    /** Run every (candidate, items, seed) of the grid, {@code threads} at a time, appending records to {@code out} as each ends. */
    static void runScale(Path out, List<Candidate> cands, int[] items, int[] seeds, int threads, double dt) throws IOException {
        Files.createDirectories(out);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> done = new ArrayList<>();
        for (int n : items) {
            for (Candidate cand : cands) {
                for (int seed : seeds) {
                    done.add(pool.submit(() -> {
                        Kg14Description d = cand.field(seed, n);
                        Scale s = scale(cand, d, seed, dt);
                        int[][] sets = d.sets(), orders = d.orders();
                        try {
                            for (int[] m : s.misses()) {
                                append(out.resolve("misses.tsv"), MISS_HEADER,
                                       String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%s\t%d\t%s\t%s\t%d", cand.spec(), n, seed, m[0],
                                                     Arrays.toString(orders[m[0]]).replace(" ", ""), m[1],
                                                     m[1] < 0 ? "-" : Arrays.toString(orders[m[1]]).replace(" ", ""), KINDS[m[2]], m[3]));
                            }
                            append(out.resolve("scale.tsv"), SCALE_HEADER, row(s));
                        } catch (IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                        System.out.println(row(s));
                        return null;
                    }));
                }
            }
        }
        await(done, pool);
    }

    static final String SAMPLE_HEADER = "candidate\titems\tchunks\tseed\tlists\texact\twilsonLo\twilsonHi\tfailureUpper95\tnone\tsuperset\tsubset\tpermutation\tother\tmedianStep\tlongestStep\tseconds";

    /** Run {@code lists} random lists of every (candidate, items, seed), {@code threads} at a time. */
    static void runSample(Path out, List<Candidate> cands, int[] items, int[] seeds, int lists, int threads, double dt) throws IOException {
        Files.createDirectories(out);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> done = new ArrayList<>();
        for (int n : items) {
            for (Candidate cand : cands) {
                for (int seed : seeds) {
                    done.add(pool.submit(() -> {
                        Kg14Description d = cand.field(seed, n);
                        Scale s = sample(cand, d, seed, lists, dt);
                        int[][] orders = d.orders();
                        double[] w = wilson(s.exact(), lists);
                        String line = String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%d\t%d\t%.6f\t%.6f\t%.6f\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%.1f", cand.spec(), n,
                                                    d.chunkCount(), seed, lists, s.exact(), w[0], w[1], failureUpperBound(lists - s.exact(), lists),
                                                    s.counts()[1], s.counts()[2], s.counts()[3], s.counts()[4], s.counts()[5], s.medianStep(), s.steps(),
                                                    s.seconds());
                        try {
                            for (int[] m : s.misses()) {
                                append(out.resolve("misses-sample.tsv"), MISS_HEADER,
                                       String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%s\t%d\t%s\t%s\t%d", cand.spec(), n, seed, m[0],
                                                     Arrays.toString(orders[m[0]]).replace(" ", ""), m[1],
                                                     m[1] < 0 ? "-" : Arrays.toString(orders[m[1]]).replace(" ", ""), KINDS[m[2]], m[3]));
                            }
                            append(out.resolve("sample.tsv"), SAMPLE_HEADER, line);
                        } catch (IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                        System.out.println(line);
                        return null;
                    }));
                }
            }
        }
        await(done, pool);
    }

    static void runOrderNoise(Path out, List<Candidate> cands, int[] seeds, int threads, double dt) throws IOException {
        Files.createDirectories(out);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> done = new ArrayList<>();
        for (Candidate cand : cands) {
            for (int seed : seeds) {
                done.add(pool.submit(() -> {
                    OrderNoise o = orderNoise(cand, seed, dt);
                    String line = String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%d\t%.6f\t%d\t%d\t%.6f", o.candidate(), o.seed(), o.lists(), o.orderPairs(),
                                                o.orderWins(), o.order(), o.noiseCorrect(), o.noisePresentations(), o.noise());
                    try {
                        append(out.resolve("order-noise.tsv"), ORDER_HEADER, line);
                    } catch (IOException e) {
                        throw new java.io.UncheckedIOException(e);
                    }
                    System.out.println(line);
                    return null;
                }));
            }
        }
        await(done, pool);
    }

    static void runCost(Path out, List<Candidate> cands, int[] items, double dt) throws IOException {
        Files.createDirectories(out);
        for (int n : items) {
            for (Candidate cand : cands) {
                double[] ns = new double[5];
                for (int r = 0; r < ns.length; r++) {
                    ns[r] = stepNanos(cand, n, dt, 400, 3000);
                }
                Arrays.sort(ns);
                String line = String.format(Locale.ROOT, "%s\t%d\t%d\t%.0f\t%.0f", cand.spec(), n, cand.field(0, n).chunkCount(), ns[0], ns[ns.length / 2]);
                append(out.resolve("cost.tsv"), COST_HEADER, line);
                System.out.println(line);
            }
        }
    }

    private static void await(List<Future<?>> done, ExecutorService pool) {
        try {
            for (Future<?> f : done) {
                f.get();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (ExecutionException e) {
            throw new IllegalStateException(e.getCause());
        } finally {
            pool.shutdown();
        }
    }

    static int[] ints(String csv) {
        return Arrays.stream(csv.split(",")).mapToInt(Integer::parseInt).toArray();
    }

    static List<Candidate> candidates(String csv) {
        return Arrays.stream(csv.split(";")).map(Candidate::parse).toList();
    }

    /**
     * {@code scale <out> <candidates ;-separated> <items ,-separated> <seeds> <threads>},
     * {@code ordernoise <out> <candidates> <seeds> <threads>}, {@code cost <out> <candidates> <items>},
     * {@code trace <out> <candidate> <items> <seed> <chunk> <steps>},
     * {@code sample <out> <candidates> <items> <seeds> <lists> <threads>},
     * {@code strata <out> <candidates> <items> <seeds> <four-item lists> <threads>}.
     * System property {@code kg14.dt} overrides the step (a power of two).
     */
    public static void main(String[] args) throws IOException {
        double dt = Double.parseDouble(System.getProperty("kg14.dt", Double.toString(DT)));
        Path out = Path.of(args[1]);
        switch (args[0]) {
            case "scale" -> runScale(out, candidates(args[2]), ints(args[3]), ints(args[4]), Integer.parseInt(args[5]), dt);
            case "ordernoise" -> runOrderNoise(out, candidates(args[2]), ints(args[3]), Integer.parseInt(args[4]), dt);
            case "sample" -> runSample(out, candidates(args[2]), ints(args[3]), ints(args[4]), Integer.parseInt(args[5]), Integer.parseInt(args[6]), dt);
            case "strata" -> runStrata(out, candidates(args[2]), ints(args[3]), ints(args[4]), Integer.parseInt(args[5]), Integer.parseInt(args[6]), dt);
            case "cost" -> runCost(out, candidates(args[2]), ints(args[3]), dt);
            case "trace" -> { // trace <out> <candidate> <items> <seed> <chunk> <horizon steps>
                Candidate cand = Candidate.parse(args[2]);
                int n = Integer.parseInt(args[3]), seed = Integer.parseInt(args[4]), own = Integer.parseInt(args[5]);
                Files.createDirectories(out);
                trace(out.resolve(String.format(Locale.ROOT, "trace-%s-n%d-s%d-c%d.tsv", cand.spec().replaceAll("[^A-Za-z0-9.=-]", "_"), n, seed, own)),
                      cand, cand.field(seed, n), own, dt, 64, Integer.parseInt(args[6]));
            }
            default -> throw new IllegalArgumentException("mode " + args[0]);
        }
    }
}
