// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates.Interval;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.stats.SeedStreams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

/**
 * lamina-fs7.22, the learning test re-posed (owner approved 2026-12-09, declared before any run): start from random weights
 * with no built-in selectivity and ask whether the learned field recognizes the lists.
 *
 * <p>The field: the printed field's chunks and list inventory (sets and orders of {@code Kg14Fixture.field(seed, 5)}), with
 * every weight redrawn iid uniform on {@code [0, 2 m_j]}, m_j the mean of chunk j's printed W(0) (1/s for an s-item chunk, 1 for
 * a singleton). The size-dependent total input stays as printed; the selectivity r is removed. The input stays the printed size.
 * Selection is {@link Kg14Selection#sizeNormalized()} (option A); at 205 chunks it is the printed rule bit for bit, so the
 * {@link Kg14LearningProtocol.Learner}, which builds the printed circuit, learns under the same equations.
 *
 * <p>Scoring is by a learned assignment, not by the chunk's index. The assignment of a list is the winner of its clean
 * presentation from rest. A list is <b>recognized</b> when its winner is unique to it (injective: no other list has the same
 * winner) and the same on every presentation: the clean one and {@link #STABILITY_DRAWS} presentations with per-pulse amplitude
 * noise at {@link #STABILITY_LEVEL}. (Presentations of a frozen field are otherwise identical; the noise is what varies.)
 * Order, per pair (list L, another order P of its items): the assigned chunk of L beats the assigned chunk of P in c at L's
 * crossing readout, a tie (same chunk) being a loss. Noise, at 10, 20 and 30 percent: the fraction of presentations whose
 * winner is the list's assigned chunk. Intervals are Wilson, 95 percent; the order pairs and noise presentations are the
 * sampling plan of {@link Kg14CapabilityStates}, paired across fields.
 *
 * <p>R0: at the random W(0), recognized must be clearly below the structured field's; the test is vacuous unless the upper
 * end of the Wilson interval of recognized/lists is below {@link #BAR_RECOGNIZED_LOWER}.
 *
 * <p>Bar after learning: recognized at least 99 percent with a Wilson lower bound of at least 95 percent; order at least 99 percent on
 * 500 sampled pairs; noise at 20 percent no more than 3 points below the structured W(0) field's and at 30 percent no more than 5.
 * Credit assignment is reported, not scored: per learning trial, whether its winner was the chunk finally assigned to that list,
 * and whether any chunk captured more than one list.
 */
public final class Kg14CapabilityLearned {

    static final double DT = Kg14Capability.DT;
    static final int STABILITY_DRAWS = 10;
    static final double STABILITY_LEVEL = 0.10;
    static final double BAR_RECOGNIZED = 0.99;
    static final double BAR_RECOGNIZED_LOWER = 0.95;
    static final double BAR_ORDER = 0.99;
    static final double BAR_NOISE20 = 0.03;
    static final double BAR_NOISE30 = 0.05;
    static final int STABILITY_STREAM = 100; // level-index offset of the stability draws, apart from the noise levels' streams

    private Kg14CapabilityLearned() {}

    // ------------------------------------------------------------------------------------------ the field

    /**
     * The structured field's chunks and lists with weights redrawn iid uniform on {@code [0, 2 m_j]}, m_j the mean of chunk j's
     * W(0). The draw depends on the seed and the chunk only.
     */
    static Kg14Description randomField(Kg14Description structured, long seed) {
        int chunks = structured.chunkCount(), items = structured.items();
        float[] w0 = structured.w(), w = new float[w0.length];
        for (int j = 0; j < chunks; j++) {
            double sum = 0;
            int[] set = structured.sets()[j];
            for (int i : set) {
                sum += w0[i * chunks + j];
            }
            double mean = sum / set.length;
            SplittableRandom rng = SeedStreams.kg14NaiveChunkRng(seed, j);
            for (int i : set) {
                w[i * chunks + j] = (float) (2 * mean * rng.nextDouble());
            }
        }
        return new Kg14Description(items, structured.sets(), structured.orders(), w, structured.params());
    }

    /**
     * KG14's printed noisy start (eq 8, section 6.2.3, T3 70196649; the supervised paragraph 99df0a53 adds this noise to the initial weights
     * and takes its remaining parameters from unsupervised learning; the unsupervised weaker condition, 80a8f30b, in which not every sequence
     * need be learned by a distinct chunk, draws "a random value r_ij ... for each item x_i and list chunk c_j, rather than for each list size
     * |J|", and that per-item, per-chunk draw is the one used here): for chunk j with s = |J| items,
     * {@code W_ij = (1/s)(1 - p_s) + r_ij p_s}, {@code p_s = p sqrt((s+1)/(s-1))}, {@code p = 3/(10 sqrt 3)}, r_ij iid uniform on
     * [0, 1] over the chunk's items and then divided by their sum, so the chunk's weights sum to 1 and average 1/s. A singleton has
     * W = 1 (its r is 1; p_1 is undefined and drops out). Each chunk draws its own r; the draw depends on the seed and the chunk only,
     * on a stream apart from {@link #randomField}'s. The chunks and lists are the structured field's. Which condition the supervised run used
     * is not printed; the reading here is an assumption. The length property of the deterministic part, which keeps a chunk from being too
     * active for shorter sequences, is stated in 70196649.
     */
    static Kg14Description calibratedField(Kg14Description structured, long seed) {
        int chunks = structured.chunkCount(), items = structured.items();
        float[] w = new float[structured.w().length];
        for (int j = 0; j < chunks; j++) {
            int[] set = structured.sets()[j];
            int s = set.length;
            if (s == 1) {
                w[set[0] * chunks + j] = 1f;
                continue;
            }
            SplittableRandom rng = SeedStreams.kg14CalibratedChunkRng(seed, j);
            double[] r = new double[s];
            double sum = 0;
            for (int q = 0; q < s; q++) {
                r[q] = rng.nextDouble();
                sum += r[q];
            }
            double p = Kg14Params.P * Math.sqrt((s + 1.0) / (s - 1.0));
            for (int q = 0; q < s; q++) {
                w[set[q] * chunks + j] = (float) ((1.0 / s) * (1 - p) + r[q] / sum * p);
            }
        }
        return new Kg14Description(items, structured.sets(), structured.orders(), w, structured.params());
    }

    // ------------------------------------------------------------------------------------------ assignment arithmetic

    /** Lists whose winner exists and no other list shares. */
    static int unique(int[] assigned) {
        int[] count = new int[Arrays.stream(assigned).max().orElse(-1) + 1];
        for (int a : assigned) {
            if (a >= 0) {
                count[a]++;
            }
        }
        int n = 0;
        for (int a : assigned) {
            if (a >= 0 && count[a] == 1) {
                n++;
            }
        }
        return n;
    }

    static int distinct(int[] assigned) {
        return (int) Arrays.stream(assigned).filter(a -> a >= 0).distinct().count();
    }

    static int noWinner(int[] assigned) {
        return (int) Arrays.stream(assigned).filter(a -> a < 0).count();
    }

    /** Lists whose assigned chunk differs between two assignments. */
    static int churn(int[] before, int[] after) {
        int n = 0;
        for (int j = 0; j < after.length; j++) {
            if (before[j] != after[j]) {
                n++;
            }
        }
        return n;
    }

    /** The most lists assigned to one chunk. */
    static int maxCapture(int[] assigned) {
        int[] count = new int[Arrays.stream(assigned).max().orElse(-1) + 1];
        int max = 0;
        for (int a : assigned) {
            if (a >= 0) {
                max = Math.max(max, ++count[a]);
            }
        }
        return max;
    }

    /** Chunks assigned more than one list. */
    static int capturingChunks(int[] assigned) {
        int[] count = new int[Arrays.stream(assigned).max().orElse(-1) + 1];
        for (int a : assigned) {
            if (a >= 0) {
                count[a]++;
            }
        }
        return (int) Arrays.stream(count).filter(c -> c > 1).count();
    }

    /** Fraction of learning trials (one per list) whose winner is the chunk finally assigned to that list. */
    static double credit(int[] trialWinner, int[] finalAssigned) {
        int n = 0;
        for (int j = 0; j < finalAssigned.length; j++) {
            if (trialWinner[j] == finalAssigned[j] && finalAssigned[j] >= 0) {
                n++;
            }
        }
        return (double) n / finalAssigned.length;
    }

    // ------------------------------------------------------------------------------------------ the score

    /**
     * One field's score by learned assignment.
     *
     * @param assigned   per list, the clean presentation's winner or -1
     * @param recognized lists with a unique winner that is the same on every presentation
     * @param injective  lists with a winner no other list has
     * @param stable     lists whose winner is the same on every presentation (unique or not)
     */
    record Score(int lists, int[] assigned, int recognized, int injective, int stable, int distinct, int noWinner, Interval recognizedCi,
                 Interval order, Interval[] noise) {}

    static Score score(Kg14Description field, long seed, double dt) {
        int chunks = field.chunkCount();
        int[][] lists = field.orders();
        Kg14Selection selection = Kg14Selection.sizeNormalized();
        Kg14Circuit full = new Kg14Circuit(field, chunks, selection);
        long noiseSeed = Kg14Capability.noiseSeed((int) seed);

        Kg14Capability.Readout clean = Kg14Capability.read(full, lists, dt, null);
        int[] assigned = new int[chunks];
        boolean[] same = new boolean[chunks];
        for (int j = 0; j < chunks; j++) {
            assigned[j] = clean.picks()[j].winner();
            same[j] = assigned[j] >= 0;
        }
        for (int d = 0; d < STABILITY_DRAWS; d++) {
            float[][] amp = Kg14Capability.amplitudes(lists, STABILITY_LEVEL, noiseSeed, STABILITY_STREAM, d);
            Kg14Capability.Readout r = Kg14Capability.read(full, lists, dt, amp);
            for (int j = 0; j < chunks; j++) {
                same[j] &= r.picks()[j].winner() == assigned[j];
            }
        }
        int[] count = new int[chunks];
        for (int a : assigned) {
            if (a >= 0) {
                count[a]++;
            }
        }
        int recognized = 0, injective = 0, stable = 0;
        for (int j = 0; j < chunks; j++) {
            boolean inj = assigned[j] >= 0 && count[assigned[j]] == 1;
            injective += inj ? 1 : 0;
            stable += same[j] ? 1 : 0;
            recognized += inj && same[j] ? 1 : 0;
        }

        int[][] pairs = Kg14CapabilityStates.orderPairs(field);
        int wins = 0;
        for (int i : Kg14CapabilityStates.sampleIndices(pairs.length, Kg14CapabilityStates.ORDER_SAMPLE, noiseSeed ^ 0x0d)) {
            int l = pairs[i][0], p = pairs[i][1];
            if (assigned[l] >= 0 && assigned[p] >= 0 && assigned[l] != assigned[p] && clean.c()[l][assigned[l]] > clean.c()[l][assigned[p]]) {
                wins++;
            }
        }

        int batch = Kg14CapabilityStates.NOISE_BATCH;
        Kg14Circuit circuit = new Kg14Circuit(field, batch, selection);
        Interval[] noise = new Interval[Kg14Capability.LEVELS.length];
        for (int l = 0; l < noise.length; l++) {
            int correct = 0;
            for (int bt = 0; bt < Kg14CapabilityStates.NOISE_BATCHES; bt++) {
                Kg14CapabilityStates.NoiseBatch draw = noiseBatch(noiseSeed, l, bt, chunks, lists);
                Kg14Capability.Readout r = Kg14Capability.read(circuit, draw.subset(), dt, draw.amp());
                for (int b = 0; b < batch; b++) {
                    if (assigned[draw.pick()[b]] >= 0 && r.picks()[b].winner() == assigned[draw.pick()[b]]) {
                        correct++;
                    }
                }
            }
            noise[l] = Kg14CapabilityStates.wilson(correct, batch * Kg14CapabilityStates.NOISE_BATCHES);
        }
        return new Score(chunks, assigned, recognized, injective, stable, distinct(assigned), noWinner(assigned),
                         Kg14CapabilityStates.wilson(recognized, chunks), Kg14CapabilityStates.wilson(wins, Kg14CapabilityStates.ORDER_SAMPLE), noise);
    }

    static Kg14CapabilityStates.NoiseBatch noiseBatch(long noiseSeed, int level, int batch, int chunks, int[][] lists) {
        SplittableRandom rng = SeedStreams.kg14NoiseRng(noiseSeed, level, batch);
        int members = Kg14CapabilityStates.NOISE_BATCH;
        int[] pick = new int[members];
        int[][] subset = new int[members][];
        float[][] amp = new float[members][];
        for (int b = 0; b < members; b++) {
            pick[b] = rng.nextInt(chunks);
            subset[b] = lists[pick[b]];
            amp[b] = new float[subset[b].length];
            for (int q = 0; q < amp[b].length; q++) {
                amp[b][q] = (float) (1 + Kg14Capability.LEVELS[level] * (2 * rng.nextDouble() - 1));
            }
        }
        return new Kg14CapabilityStates.NoiseBatch(pick, subset, amp);
    }

    /** R0 is informative only if the whole interval of recognized/lists is below the bar's lower bound. */
    static boolean r0Informative(Score r0) {
        return r0.recognizedCi().hi() < BAR_RECOGNIZED_LOWER;
    }

    /** The bar after learning, against the structured W(0) field's score. */
    record Bar(boolean recognized, boolean order, boolean noise20, boolean noise30) {
        boolean met() { return recognized && order && noise20 && noise30; }
    }

    static Bar bar(Score learned, Score structured) {
        Interval r = learned.recognizedCi();
        boolean recognized = r.p() >= BAR_RECOGNIZED && r.lo() >= BAR_RECOGNIZED_LOWER;
        boolean order = learned.order().p() >= BAR_ORDER;
        boolean n20 = learned.noise()[1].p() >= structured.noise()[1].p() - BAR_NOISE20;
        boolean n30 = learned.noise()[2].p() >= structured.noise()[2].p() - BAR_NOISE30;
        return new Bar(recognized, order, n20, n30);
    }

    static String describe(String label, Score s) {
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "%s%n", label));
        b.append(String.format(Locale.ROOT, "  recognized %d of %d = %.4f [%.4f, %.4f]; injective %d, stable %d, distinct winners %d, no winner %d%n", s.recognized(), s.lists(),
                               s.recognizedCi().p(), s.recognizedCi().lo(), s.recognizedCi().hi(), s.injective(), s.stable(), s.distinct(), s.noWinner()));
        b.append(String.format(Locale.ROOT, "  order %.4f [%.4f, %.4f] (%d of %d sampled pairs)%n", s.order().p(), s.order().lo(), s.order().hi(), s.order().k(), s.order().n()));
        for (int l = 0; l < s.noise().length; l++) {
            Interval i = s.noise()[l];
            b.append(String.format(Locale.ROOT, "  noise %.0f%% %.4f [%.4f, %.4f] (%d of %d)%n", 100 * Kg14Capability.LEVELS[l], i.p(), i.lo(), i.hi(), i.k(), i.n()));
        }
        return b.toString();
    }

    // ------------------------------------------------------------------------------------------ the learning run

    /** One checkpoint row of a learning run. */
    record Row(int passes, int unique, int distinct, int noWinner, int churn, double creditNow, int noWinnerTrials) {}

    /** What a learning run leaves. */
    record Run(float alpha, int passes, boolean settled, List<Row> rows, int[][] trialWinner, int[] assigned, Score score, Score structured, Score start) {}

    /**
     * Real learning from the random field: passes of every list in the learner's cyclic order, an assignment (clean winners from the frozen
     * weights) at every {@code every} passes, stopping when the assignment has not changed at {@code quiet} consecutive checkpoints or at
     * {@code maxPasses}. The score is taken on the frozen weights at the end.
     */
    static Run learn(Kg14Description start, long seed, float alpha, int maxPasses, int every, int quiet, boolean finalScore, Score structured, Score r0) {
        int chunks = start.chunkCount();
        var learner = new Kg14LearningProtocol.Learner(start, Precision.COMPENSATED, DT, alpha);
        int[][] trials = new int[maxPasses][chunks];
        List<Row> rows = new ArrayList<>();
        int[] prev = learner.checkpoint(0).winner();
        rows.add(new Row(0, unique(prev), distinct(prev), noWinner(prev), 0, Double.NaN, 0));
        int still = 0, done = 0;
        boolean settled = false;
        for (int p = 1; p <= maxPasses && !settled; p++) {
            for (int t = 0; t < chunks; t++) {
                trials[p - 1][t] = learner.present((p - 1) * chunks + t + 1).winner();
            }
            done = p;
            if (p % every == 0 || p == maxPasses) {
                int[] now = learner.checkpoint(p).winner();
                int c = churn(prev, now);
                rows.add(new Row(p, unique(now), distinct(now), noWinner(now), c, credit(trials[p - 1], now), (int) Arrays.stream(trials[p - 1]).filter(w -> w < 0).count()));
                still = c == 0 ? still + 1 : 0;
                settled = still >= quiet;
                prev = now;
            }
        }
        int[][] used = Arrays.copyOf(trials, done);
        Score score = finalScore ? score(learner.frozenDescription(), seed, DT) : null;
        return new Run(alpha, done, settled, rows, used, prev, score, structured, r0);
    }

    /** Credit assignment over all learning trials against the final assignment: overall and by pass. */
    static String creditReport(Run run) {
        int chunks = run.assigned().length;
        long hit = 0, total = 0;
        StringBuilder byPass = new StringBuilder();
        for (int p = 0; p < run.passes(); p++) {
            double c = credit(run.trialWinner()[p], run.assigned());
            hit += Math.round(c * chunks);
            total += chunks;
            if (p == 0 || (p + 1) % 10 == 0 || p == run.passes() - 1) {
                byPass.append(String.format(Locale.ROOT, "%d:%.3f ", p + 1, c));
            }
        }
        int[] lastPass = run.trialWinner()[run.passes() - 1];
        return String.format(Locale.ROOT, "credit: %.4f of all %d learning trials were won by the chunk finally assigned to the list (final assignment: %d lists, %d distinct chunks, %d chunks hold more than one list, at most %d on one chunk); last pass: %d chunks won more than one list, no winner on %d trials%n"
                             + "credit by pass (pass:fraction): %s%n", (double) hit / total, total, chunks - noWinner(run.assigned()), distinct(run.assigned()),
                             capturingChunks(run.assigned()), maxCapture(run.assigned()), capturingChunks(lastPass), Arrays.stream(lastPass).filter(w -> w < 0).count(), byPass);
    }

    static String trajectory(Run run) {
        StringBuilder b = new StringBuilder("passes\tunique\tdistinct\tno winner\tchurn\tcredit(this pass vs this assignment)\tno-winner trials\n");
        for (Row r : run.rows()) {
            b.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%s\t%d%n", r.passes(), r.unique(), r.distinct(), r.noWinner(), r.churn(),
                                   Double.isNaN(r.creditNow()) ? "-" : String.format(Locale.ROOT, "%.3f", r.creditNow()), r.noWinnerTrials()));
        }
        return b.toString();
    }

    // ------------------------------------------------------------------------------------------ the runs

    static Kg14Description structured(int seed) { return Kg14Fixture.field(seed, Kg14Capability.ITEMS); }

    /** R0 for each seed: the random W(0) and the structured W(0), scored the same way. */
    static void r0(Path out, int[] seeds) throws IOException {
        Files.createDirectories(out);
        for (int seed : seeds) {
            Kg14Description st = structured(seed);
            Score structured = score(st, seed, DT);
            Score random = score(randomField(st, seed), seed, DT);
            StringBuilder b = new StringBuilder();
            b.append(describe("seed " + seed + " structured W(0) (the printed field)", structured));
            b.append(describe("seed " + seed + " R0: random W(0), uniform on [0, 2 m_j]", random));
            b.append(String.format(Locale.ROOT, "R0 %s: recognized %.4f [%.4f, %.4f] against the line of %.2f%n", r0Informative(random) ? "informative (interval wholly below the bar's lower bound)" : "VACUOUS",
                                   random.recognizedCi().p(), random.recognizedCi().lo(), random.recognizedCi().hi(), BAR_RECOGNIZED_LOWER));
            Files.writeString(out.resolve("r0-seed" + seed + ".txt"), b.toString());
            System.out.print(b);
        }
    }

    /** The rate pilot: each rate for {@code passes} passes on the random field, a trajectory every {@code every} passes, no stopping rule and no final score. */
    static void pilot(Path out, int seed, int passes, int every, float[] alphas) throws IOException {
        Files.createDirectories(out);
        Kg14Description start = randomField(structured(seed), seed);
        StringBuilder b = new StringBuilder();
        for (float alpha : alphas) {
            long t0 = System.nanoTime();
            Run run = learn(start, seed, alpha, passes, every, Integer.MAX_VALUE, false, null, null);
            b.append(String.format(Locale.ROOT, "seed %d pilot, alpha %s (%.3g x the printed), %d passes (%.0f s)%n", seed, alpha, alpha / Kg14Params.LEARNING_RATE, run.passes(), (System.nanoTime() - t0) / 1e9));
            b.append(trajectory(run)).append(creditReport(run)).append('\n');
            System.out.print(b.substring(b.lastIndexOf("seed " + seed + " pilot")));
        }
        Files.writeString(out.resolve("pilot-seed" + seed + ".txt"), b.toString());
    }

    /** The real run: learn to settling or {@code maxPasses}, score the frozen weights against the bar and the structured field. */
    static Bar learned(Path out, int seed, float alpha, int maxPasses, int every, int quiet) throws IOException {
        Files.createDirectories(out);
        Kg14Description st = structured(seed);
        Kg14Description start = randomField(st, seed);
        Score structured = score(st, seed, DT), r0 = score(start, seed, DT);
        long t0 = System.nanoTime();
        Run run = learn(start, seed, alpha, maxPasses, every, quiet, true, structured, r0);
        Bar bar = bar(run.score(), structured);
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "seed %d, random start, alpha %s (%.3g x the printed rate: a departure from RDR-100), %d passes, %s (%.0f s)%n", seed, alpha, alpha / Kg14Params.LEARNING_RATE, run.passes(),
                               run.settled() ? "assignment unchanged at " + quiet + " consecutive checkpoints" : "ran to the pass limit", (System.nanoTime() - t0) / 1e9));
        b.append(describe("structured W(0), reference", structured)).append(describe("R0 random W(0)", r0)).append(describe("learned, frozen float(hi - lo)", run.score()));
        b.append("trajectory\n").append(trajectory(run)).append(creditReport(run));
        b.append(String.format(Locale.ROOT, "bar: recognized >= 99%% with lower bound >= 95%%: %s; order >= 99%%: %s; noise 20%% within 3 points (%.4f against %.4f): %s; noise 30%% within 5 points (%.4f against %.4f): %s -> %s%n",
                               bar.recognized(), bar.order(), run.score().noise()[1].p(), structured.noise()[1].p(), bar.noise20(), run.score().noise()[2].p(), structured.noise()[2].p(), bar.noise30(),
                               bar.met() ? "MET" : "NOT MET"));
        Files.writeString(out.resolve(String.format(Locale.ROOT, "learned-seed%d-alpha%s.txt", seed, alpha)), b.toString());
        StringBuilder w = new StringBuilder("pass\ttrial winner per list (chunk index, -1 none), lists in chunk order\n");
        for (int p = 0; p < run.passes(); p++) {
            w.append(p + 1);
            for (int x : run.trialWinner()[p]) {
                w.append('\t').append(x);
            }
            w.append('\n');
        }
        Files.writeString(out.resolve(String.format(Locale.ROOT, "trial-winners-seed%d-alpha%s.tsv", seed, alpha)), w.toString());
        StringBuilder a = new StringBuilder("list\tassigned chunk\tr0 assigned\tstructured chunk\n");
        for (int j = 0; j < run.assigned().length; j++) {
            a.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d%n", j, run.score().assigned()[j], r0.assigned()[j], structured.assigned()[j]));
        }
        Files.writeString(out.resolve(String.format(Locale.ROOT, "assignment-seed%d-alpha%s.tsv", seed, alpha)), a.toString());
        System.out.print(b);
        return bar;
    }

    /** {@code r0 <out> <seed>...} | {@code pilot <out> <seed> <passes> <every> <alpha>...} | {@code learned <out> <seed> <alpha> <maxPasses> <every> <quiet>}. */
    public static void main(String[] args) throws IOException {
        if (args.length >= 3 && args[0].equals("r0")) {
            r0(Path.of(args[1]), Arrays.stream(args, 2, args.length).mapToInt(Integer::parseInt).toArray());
        } else if (args.length >= 6 && args[0].equals("pilot")) {
            float[] alphas = new float[args.length - 5];
            for (int i = 5; i < args.length; i++) {
                alphas[i - 5] = Float.parseFloat(args[i]);
            }
            pilot(Path.of(args[1]), Integer.parseInt(args[2]), Integer.parseInt(args[3]), Integer.parseInt(args[4]), alphas);
        } else if (args.length == 7 && args[0].equals("learned")) {
            learned(Path.of(args[1]), Integer.parseInt(args[2]), Float.parseFloat(args[3]), Integer.parseInt(args[4]), Integer.parseInt(args[5]), Integer.parseInt(args[6]));
        } else {
            System.err.println("usage: r0 <out> <seed>... | pilot <out> <seed> <passes> <every> <alpha>... | learned <out> <seed> <alpha> <maxPasses> <every> <quiet>");
            System.exit(2);
        }
    }
}
