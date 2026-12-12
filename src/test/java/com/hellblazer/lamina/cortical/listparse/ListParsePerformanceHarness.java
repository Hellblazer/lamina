// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.laminart.KitSequential;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * The capability harness of lamina-eka: can the LIST PARSE circuit store a list and recall it in order. The bead's four
 * capability tests, P1 to P4, were declared before any run; docs/list-parse/performance/README.md states how each is
 * operationalised here, also before the declared run. This class runs sampled lists through the production
 * {@link ListParsePerformanceCircuit} and scores them; the scorers are pure functions of (list, performed sequence), so
 * a test can show each measure fall on a sequence built to fail it.
 *
 * <p>Protocol (A.2, Table 3): items are pulses of .1 for one time unit every five units; V_m is 0 until the recall cue and
 * 1 after; the cue is one IOI after the last onset plus the five-unit delay at which A.2 reads Y, {@code L * 5 + 5}; the
 * run goes {@code 12 L + 40} units past the cue, so a list that is performed has at least 40 quiet units after it
 * during which perseveration would show. Interface noise: zero-mean Gaussian, standard deviation .015 (A.2), drawn once
 * per trial and item. Euler, 500 steps per unit, seeded.
 *
 * <p>Four readings of when the noise acts, selected by the system property {@code eka.noiseReading} (lamina-a5r, lamina-778; the
 * record is docs/list-parse/performance/README.md, "Interface noise: the readings"). The default is {@code aftercue}, the print's own
 * timing: the draw is an offset on each Y_i from five time units after the recall cue ("at five simulation time units after the time of
 * the recall cue", A.2). Under it the printed model recalls every list of 3 to 7 items in exact order (2000 lists per length, noise .015,
 * zero errors), so it does not reproduce the serial-recall errors of Figure 15's study: the P2 error profile is empty, and that is a
 * finding about the model and not a fault of the harness. {@code held}, the reading of every record made before lamina-778 (and kept as the
 * option for error studies): the draw is a fixed offset on each Y_i from t = 0 for the whole run, which is harsher than the print and the
 * only reading that gives errors at L = 5 to 7. {@code continuous}: the print's alternative ("similar results would be expected if the
 * noise were applied continuously during pattern storage"), read as the offset of A.2 drawn afresh every {@code eka.noiseKickUnits}
 * time units (default 1, the print's own unit) for the whole run, so that at every instant it is zero-mean Gaussian with SD .015.
 * {@code continuous-state}: the same draws added to the stored activity Y_i itself, from t = 1 to the cue, none after it, Y held at or
 * above 0; they accumulate in the store. The print gives the rate of continuous noise nowhere, so the rate is this harness's.
 */
final class ListParsePerformanceHarness {

    static final int ITEMS = 10;
    static final int STEPS_PER_UNIT = Integer.getInteger("eka.stepsPerUnit", 500);
    static final int IOI = 5;
    static final int READ_DELAY = 5;
    static final int QUIET_UNITS = 40;
    static final float NOISE_SD = 0.015f;
    static final int MAX_SELECTIONS = 40;
    /** When the interface noise acts: {@code aftercue} (default, the print's timing), {@code held}, {@code continuous} or {@code continuous-state}; see the class comment. */
    static final String NOISE_READING = System.getProperty("eka.noiseReading", "aftercue");
    /** The interval, in time units, between the draws of {@code continuous} noise. */
    static final float NOISE_KICK_UNITS = Float.parseFloat(System.getProperty("eka.noiseKickUnits", "1"));

    private ListParsePerformanceHarness() {}

    // ------------------------------------------------------------------------------------------ conditions

    /**
     * @param cellsPerItem 1 for the plain circuit; above 1 each item is routed to the cell {@code item + pool * rank}
     *                     of its presentation rank (an item-order-rank input, engineered; see the README), decoded back
     */
    record Condition(String name, MotorParams motor, int length, float noiseSd, int lists, int pool, int cellsPerItem,
                     int repeats, boolean volition, float itemAmplitude, int learnedRanks, RankParams rank) {

        Condition(String name, MotorParams motor, int length, float noiseSd, int lists) {
            this(name, motor, length, noiseSd, lists, ITEMS, 1, 0, true, 0.1f, 0, RankParams.engineered());
        }

        Condition withName(String n) {
            return new Condition(n, motor, length, noiseSd, lists, pool, cellsPerItem, repeats, volition, itemAmplitude,
                                 learnedRanks, rank);
        }

        Condition withRepeats(int r) {
            return new Condition(name, motor, length, noiseSd, lists, pool, cellsPerItem, r, volition, itemAmplitude,
                                 learnedRanks, rank);
        }

        Condition rankCoded(int ranks) {
            return new Condition(name, motor, length, noiseSd, lists, pool, ranks, repeats, volition, itemAmplitude,
                                 learnedRanks, rank);
        }

        /** The plain item input through the item-order-rank front end ({@link ListParseRankCircuit}) with this many rank cells per item. */
        Condition learned(int ranks) {
            return new Condition(name, motor, length, noiseSd, lists, pool, cellsPerItem, repeats, volition,
                                 itemAmplitude, ranks, rank);
        }

        Condition withRank(RankParams r) {
            return new Condition(name, motor, length, noiseSd, lists, pool, cellsPerItem, repeats, volition,
                                 itemAmplitude, learnedRanks, r);
        }

        Condition withVolition(boolean v) {
            return new Condition(name, motor, length, noiseSd, lists, pool, cellsPerItem, repeats, v, itemAmplitude,
                                 learnedRanks, rank);
        }

        int cells() { return pool * Math.max(cellsPerItem, learnedRanks); }

        long cueSteps() { return cueSteps(STEPS_PER_UNIT); }

        long cueSteps(int stepsPerUnit) { return (long) (length * IOI + READ_DELAY) * stepsPerUnit; }

        long endSteps() { return endSteps(STEPS_PER_UNIT); }

        long endSteps(int stepsPerUnit) { return cueSteps(stepsPerUnit) + (long) (12 * length + QUIET_UNITS) * stepsPerUnit; }
    }

    /** One sampled list and what the circuit performed: items in selection order, and the unit time of each. */
    record Trial(int[] list, int[] performed, float[] times) {}

    // ------------------------------------------------------------------------------------------ running

    /** A list of {@code length} items from the pool: distinct, or with {@code repeats} items twice, never adjacent. */
    static int[] sampleList(SplittableRandom rng, int length, int pool, int repeats) {
        int distinct = length - repeats;
        int[] order = new int[pool];
        for (int i = 0; i < pool; i++) order[i] = i;
        for (int i = pool - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int t = order[i]; order[i] = order[j]; order[j] = t;
        }
        while (true) {
            int[] list = new int[length];
            int k = 0;
            for (int i = 0; i < distinct; i++) list[k++] = order[i];
            for (int r = 0; r < repeats; r++) list[k++] = order[rng.nextInt(distinct)];
            for (int i = length - 1; i > 0; i--) { // shuffle
                int j = rng.nextInt(i + 1);
                int t = list[i]; list[i] = list[j]; list[j] = t;
            }
            boolean adjacent = false;
            for (int i = 1; i < length; i++) adjacent |= list[i] == list[i - 1];
            if (!adjacent) return list;
        }
    }

    /** Run {@code lists} trials of the condition on one thread's circuit, in one batch; deterministic in {@code seed}. */
    static Trial[] runBatch(Condition c, int count, long seed) {
        return runBatch(c, count, seed, NOISE_READING);
    }

    /** {@link #runBatch(Condition, int, long)} under the named noise reading ({@code aftercue}, {@code held}, {@code continuous}, {@code continuous-state}). */
    static Trial[] runBatch(Condition c, int count, long seed, String reading) {
        SplittableRandom rng = new SplittableRandom(seed);
        SplittableRandom noiseRng = new SplittableRandom(seed ^ NOISE_STREAM); // lists and noise draw from separate streams
        int[][] lists = new int[count][];
        float[][] itemNoise = new float[count][c.pool()]; // the {@code held} and {@code aftercue} draws, one per item per list
        for (int b = 0; b < count; b++) {
            lists[b] = sampleList(rng, c.length(), c.pool(), c.repeats());
            if (reading.equals("held") || reading.equals("aftercue")) {
                for (int i = 0; i < c.pool(); i++) {
                    itemNoise[b][i] = c.noiseSd() == 0f ? 0f : c.noiseSd() * (float) gaussian(noiseRng);
                }
            }
        }
        return runLists(c, lists, itemNoise, reading, STEPS_PER_UNIT, noiseRng);
    }

    /**
     * The given lists as one batch, one member each, at {@code stepsPerUnit} Euler steps per time unit. {@code itemNoise[b][i]} is the
     * draw of item i in member b under {@code held} and {@code aftercue}; {@code noiseRng} supplies the draws of the two continuous
     * readings. A member's trial does not depend on the other members (a test checks it against the same list run alone).
     */
    static Trial[] runLists(Condition c, int[][] lists, float[][] itemNoise, String reading, int stepsPerUnit, SplittableRandom noiseRng) {
        int count = lists.length;
        int cells = c.cells();
        var d = new ListParseDescription(cells, new int[][] {{0}}, new float[cells], new float[cells],
                                         ListParseParams.published());
        var front = c.learnedRanks() > 0 ? new ListParseRankCircuit(c.pool(), c.learnedRanks(), count, c.rank()) : null;
        var pc = new ListParsePerformanceCircuit(d, c.motor(), count, MAX_SELECTIONS, front);
        int rows = front == null ? cells : c.pool(); // the item input has one row per cell, or per item with a front end
        ListParseProtocol[] protocols = new ListParseProtocol[count];
        boolean held = reading.equals("held"), afterCue = reading.equals("aftercue"),
                continuous = reading.equals("continuous"), inState = reading.equals("continuous-state");
        if (!held && !afterCue && !continuous && !inState) throw new IllegalArgumentException("eka.noiseReading " + reading);
        float[] drawn = new float[cells * count]; // the {@code held} and {@code aftercue} draws, [cell][member]
        for (int b = 0; b < count; b++) {
            int[] routed = new int[c.length()];
            for (int k = 0; k < c.length(); k++) routed[k] = lists[b][k] + c.pool() * (c.cellsPerItem() > 1 ? k : 0);
            protocols[b] = new ListParseProtocol(routed, c.itemAmplitude(), 1, IOI, stepsPerUnit);
            if (held || afterCue) { // one draw per item, shared by all its rank cells, so arms with more cells see the plain arm's noise (lamina-gq5 paired)
                for (int i = 0; i < cells; i++) {
                    drawn[i * count + b] = itemNoise[b][i % c.pool()];
                    if (held) pc.setNoise(i, b, drawn[i * count + b]);
                }
            }
        }
        float dt = 1f / stepsPerUnit;
        long cue = c.cueSteps(stepsPerUnit), end = c.endSteps(stepsPerUnit);
        long afterCueStep = cue + (long) READ_DELAY * stepsPerUnit; // A.2: five time units after the cue
        long kick = Math.max(1L, Math.round(NOISE_KICK_UNITS * stepsPerUnit));
        int yOff = cells * count; // Y follows X in the lower slab, [cell][member]
        for (long s = 0; s < end; s++) {
            for (int b = 0; b < count; b++) {
                protocols[b].write(s, pc.input(), rows, b, count);
                pc.setVolition(b, c.volition() && s >= cue ? 1f : 0f);
            }
            if (afterCue && s == afterCueStep) {
                for (int i = 0; i < cells; i++) for (int b = 0; b < count; b++) pc.setNoise(i, b, drawn[i * count + b]);
            }
            if (continuous && c.noiseSd() != 0f && s % kick == 0) {
                for (int i = 0; i < cells; i++) {
                    for (int b = 0; b < count; b++) pc.setNoise(i, b, c.noiseSd() * (float) gaussian(noiseRng));
                }
            }
            if (inState && c.noiseSd() != 0f && s > 0 && s < cue && s % kick == 0) {
                float[] y = pc.storage().lower().state();
                for (int k = 0; k < cells * count; k++) {
                    y[yOff + k] = Math.max(0f, y[yOff + k] + c.noiseSd() * (float) gaussian(noiseRng));
                }
            }
            pc.step(dt);
        }
        Trial[] out = new Trial[count];
        for (int b = 0; b < count; b++) {
            int n = Math.min(pc.selections(b), MAX_SELECTIONS);
            int[] performed = new int[n];
            float[] times = new float[n];
            for (int k = 0; k < n; k++) {
                performed[k] = pc.selectedItem(b, k) % c.pool();
                times[k] = (float) (pc.selectedStep(b, k) - cue) / stepsPerUnit;
            }
            out[b] = new Trial(lists[b], performed, times);
        }
        return out;
    }

    private static final long NOISE_STREAM = 0x5DEECE66DL;

    private static double gaussian(SplittableRandom rng) {
        double u1 = 1.0 - rng.nextDouble(), u2 = rng.nextDouble();
        return Math.sqrt(-2.0 * Math.log(u1)) * Math.cos(2.0 * Math.PI * u2);
    }

    /** All trials of the condition: batches of {@code batch} on a pool of {@code threads}, trial order fixed by the seed. */
    static Trial[] run(Condition c, long baseSeed, int threads, int batch) throws Exception {
        int batches = (c.lists() + batch - 1) / batch;
        return runBatches(c, c.lists(), baseSeed, threads, batch, 0, batches);
    }

    /**
     * Batches {@code first} to {@code first + count - 1} of a condition of {@code total} lists. Batch k always draws its lists and
     * noise from the same seed, so the first n lists of a condition are the same whatever the total, and a sequential study
     * can add blocks without disturbing the lists already scored.
     */
    static Trial[] runBatches(Condition c, int total, long baseSeed, int threads, int batch, int first, int count) throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        try {
            List<Future<Trial[]>> fs = new ArrayList<>();
            for (int k = first; k < first + count; k++) {
                int n = Math.min(batch, total - k * batch);
                if (n <= 0) break;
                long seed = mix(cellSeed(baseSeed, c), k, 0L);
                fs.add(ex.submit(() -> runBatch(c, n, seed)));
            }
            List<Trial> all = new ArrayList<>();
            for (var f : fs) all.addAll(Arrays.asList(f.get()));
            return all.toArray(new Trial[0]);
        } finally {
            ex.shutdown();
        }
    }

    /**
     * The seed of a cell: a function of (base seed, list length, noise, repeats) only. Two motor variants of the same circuit
     * on the same cell see the same lists and the same noise. Circuits with another number of cells do not: the noise is one
     * Gaussian per cell per list, drawn from one stream, so the plain circuit (10 cells), the rank circuits (40 to 50) and
     * the learned circuit (80) see different noise from the same seed. No paired comparison across those arms relies on shared noise.
     */
    static long cellSeed(long baseSeed, Condition c) {
        return mix(baseSeed, c.length() * 1_000_003L + Float.floatToIntBits(c.noiseSd()), c.repeats() + 1L);
    }

    static long mix(long a, long b, long c) {
        long z = a * 0x9E3779B97F4A7C15L + b * 0xBF58476D1CE4E5B9L + c * 0x94D049BB133111EBL;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    // ------------------------------------------------------------------------------------------ scoring (pure)

    /** Interval: estimate with its 95% bounds. */
    record Ci(double estimate, double lo, double hi) {
        @Override public String toString() { return String.format(Locale.ROOT, "%.3f [%.3f, %.3f]", estimate, lo, hi); }
    }

    /** Wilson 95% interval for k successes in n. */
    static Ci wilson(long k, long n) { return wilson(k, n, 1.959964); }

    /** Wilson interval at critical value {@code z}. */
    static Ci wilson(long k, long n, double z) {
        if (n == 0) return new Ci(Double.NaN, Double.NaN, Double.NaN);
        double p = (double) k / n, z2 = z * z;
        double centre = (p + z2 / (2 * n)) / (1 + z2 / n);
        double half = z * Math.sqrt(p * (1 - p) / n + z2 / (4.0 * n * n)) / (1 + z2 / n);
        return new Ci(p, Math.max(0, centre - half), Math.min(1, centre + half));
    }

    static boolean exact(Trial t) { return Arrays.equals(t.list(), t.performed()); }

    /** Some item performed more often than it was presented (an item never presented counts once as an intrusion, twice as a repeat). */
    static boolean perseverated(Trial t) {
        int[] presented = new int[ITEMS * 8], done = new int[ITEMS * 8];
        for (int x : t.list()) presented[x]++;
        for (int x : t.performed()) done[x]++;
        for (int i = 0; i < presented.length; i++) if (done[i] > Math.max(presented[i], 1)) return true; // an intrusion once is not a repeat
        return false;
    }

    /** A selection later than {@code QUIET_UNITS} before the end of the run: the performance did not stop. */
    static boolean didNotStop(Trial t, Condition c) {
        float lastQuietStart = (float) (c.endSteps() - c.cueSteps()) / STEPS_PER_UNIT - QUIET_UNITS;
        for (float x : t.times()) if (x > lastQuietStart) return true;
        return false;
    }

    /** A performed item that was never presented. */
    static boolean intruded(Trial t) {
        for (int x : t.performed()) {
            boolean seen = false;
            for (int y : t.list()) seen |= x == y;
            if (!seen) return true;
        }
        return false;
    }

    /** The first {@code length} selections are the list in order, whatever follows. */
    static boolean firstPassExact(Trial t) {
        return t.performed().length >= t.list().length && Arrays.equals(t.list(), Arrays.copyOf(t.performed(), t.list().length));
    }

    /** More selections than the list has items. */
    static boolean overLength(Trial t) { return t.performed().length > t.list().length; }

    /** Item-level error counts of one trial of distinct items; displaced items carry their displacement in {@code d}. */
    record Items(int omitted, int repeated, int displaced, int adjacent, int near, int correct, int intrusions) {}

    static Items itemErrors(Trial t) {
        int omitted = 0, repeated = 0, displaced = 0, adjacent = 0, near = 0, correct = 0, intrusions = 0;
        int[] list = t.list(), q = t.performed();
        for (int p = 0; p < list.length; p++) {
            int count = 0, at = -1;
            for (int o = 0; o < q.length; o++) if (q[o] == list[p]) { count++; if (at < 0) at = o; }
            if (count == 0) omitted++;
            else if (count > 1) repeated++;
            else if (at == p) correct++;
            else { displaced++; if (Math.abs(at - p) <= 1) adjacent++; if (Math.abs(at - p) <= 2) near++; }
        }
        for (int x : q) {
            boolean seen = false;
            for (int y : list) seen |= x == y;
            if (!seen) intrusions++;
        }
        return new Items(omitted, repeated, displaced, adjacent, near, correct, intrusions);
    }

    /** Strict serial position accuracy: for position p, the performed sequence's p-th item is the presented p-th. */
    static Ci[] positionAccuracy(Trial[] trials, int length) {
        long[] k = new long[length];
        for (Trial t : trials) {
            for (int p = 0; p < length; p++) if (t.performed().length > p && t.performed()[p] == t.list()[p]) k[p]++;
        }
        Ci[] out = new Ci[length];
        for (int p = 0; p < length; p++) out[p] = wilson(k[p], trials.length);
        return out;
    }

    /** Both ends above the lowest interior position, each by non-overlapping 95% intervals. */
    static boolean bowed(Ci[] acc) {
        int mid = 1;
        for (int p = 1; p < acc.length - 1; p++) if (acc[p].estimate() < acc[mid].estimate()) mid = p;
        return acc[0].lo() > acc[mid].hi() && acc[acc.length - 1].lo() > acc[mid].hi();
    }

    /**
     * A ratio of two item counts summed over trials, with a 95% percentile interval from resampling trials (the
     * items of one trial are not independent); when every resample gives the same ratio the interval is Wilson's on the
     * pooled counts, which treats the items as independent and so is the narrower of the two.
     */
    static Ci ratio(Trial[] trials, java.util.function.ToIntFunction<Items> num, java.util.function.ToIntFunction<Items> den,
                    long seed) {
        int n = trials.length;
        int[] a = new int[n], b = new int[n];
        long sa = 0, sb = 0;
        for (int i = 0; i < n; i++) {
            Items it = itemErrors(trials[i]);
            a[i] = num.applyAsInt(it);
            b[i] = den.applyAsInt(it);
            sa += a[i];
            sb += b[i];
        }
        if (sb == 0) return new Ci(Double.NaN, Double.NaN, Double.NaN);
        SplittableRandom rng = new SplittableRandom(seed);
        int reps = 2000;
        double[] r = new double[reps];
        for (int k = 0; k < reps; k++) {
            long x = 0, y = 0;
            for (int i = 0; i < n; i++) {
                int j = rng.nextInt(n);
                x += a[j];
                y += b[j];
            }
            r[k] = y == 0 ? Double.NaN : (double) x / y;
        }
        Arrays.sort(r);
        int valid = reps;
        while (valid > 0 && Double.isNaN(r[valid - 1])) valid--;
        double lo = r[(int) (0.025 * valid)], hi = r[Math.min(valid - 1, (int) (0.975 * valid))];
        if (lo == hi) { // a degenerate resample (every item in every resample the same): Wilson on the pooled counts
            Ci w = wilson(sa, sb);
            return new Ci((double) sa / sb, w.lo(), w.hi());
        }
        return new Ci((double) sa / sb, lo, hi);
    }

    /** Share of displaced items within two places, for a uniformly random permutation of {@code length} items. */
    static double nearNull(int length, long seed) {
        SplittableRandom rng = new SplittableRandom(seed);
        long near = 0, displaced = 0;
        int[] perm = new int[length];
        for (int rep = 0; rep < 200_000; rep++) {
            for (int i = 0; i < length; i++) perm[i] = i;
            for (int i = length - 1; i > 0; i--) {
                int j = rng.nextInt(i + 1);
                int t = perm[i]; perm[i] = perm[j]; perm[j] = t;
            }
            for (int p = 0; p < length; p++) {
                if (perm[p] != p) {
                    displaced++;
                    if (Math.abs(perm[p] - p) <= 2) near++;
                }
            }
        }
        return (double) near / displaced;
    }

    // ------------------------------------------------------------------------------------------ the adjacent-swap null

    /**
     * Synthetic trials whose only errors are adjacent swaps: scan the list left to right and swap each pair with
     * probability {@code q}, skipping the pair after a swap. Positions at the ends have one neighbour, so the null
     * already predicts primacy and recency in strict position accuracy whatever the circuit does.
     */
    static Trial[] adjacentSwapNull(int length, double q, int count, long seed) {
        SplittableRandom rng = new SplittableRandom(seed);
        Trial[] out = new Trial[count];
        for (int n = 0; n < count; n++) {
            int[] list = new int[length], performed = new int[length];
            for (int i = 0; i < length; i++) list[i] = performed[i] = i;
            for (int i = 0; i < length - 1; i++) {
                if (rng.nextDouble() < q) {
                    int t = performed[i]; performed[i] = performed[i + 1]; performed[i + 1] = t;
                    i++;
                }
            }
            out[n] = new Trial(list, performed, new float[length]);
        }
        return out;
    }

    /** The per-pair swap probability at which the null has exact-order rate {@code exactRate}: {@code (1-q)^(L-1)}. */
    static double swapRateFor(double exactRate, int length) { return 1.0 - Math.pow(exactRate, 1.0 / (length - 1)); }

    /** The null at the circuit's exact-order rate: its position curve, whether it is bowed, and how often over replicates. */
    static String nullBowReport(int length, double exactRate, int count, long seed) {
        double q = swapRateFor(exactRate, length);
        Trial[] t = adjacentSwapNull(length, q, count, seed);
        Ci[] acc = positionAccuracy(t, length);
        int bowedReps = 0, reps = 200;
        for (int r = 0; r < reps; r++) {
            if (bowed(positionAccuracy(adjacentSwapNull(length, q, count, seed + 1 + r), length))) bowedReps++;
        }
        return String.format(Locale.ROOT, "  adjacent-swap null at the same exact rate (swap %.4f per pair): bowed=%s, bowed in %d of %d replicates;%s",
                             q, bowed(acc), bowedReps, reps, positionLine(acc).replace("  position accuracy:", " position accuracy:"));
    }

    // ------------------------------------------------------------------------------------------ the stored gradient and Figure 15

    /** Y of the list's items, in presentation order, at the cue, with no noise (storage side only). */
    static float[] storedGradient(int length) {
        var d = new ListParseDescription(ITEMS, new int[][] {{0}}, new float[ITEMS], new float[ITEMS], ListParseParams.published());
        var c = new ListParseKitCircuit(d, 1);
        int[] list = new int[length];
        for (int i = 0; i < length; i++) list[i] = i;
        var proto = new ListParseProtocol(list, 0.1f, 1, IOI, STEPS_PER_UNIT);
        long cue = (long) (length * IOI + READ_DELAY) * STEPS_PER_UNIT;
        float dt = 1f / STEPS_PER_UNIT;
        for (long st = 0; st < cue; st++) {
            proto.write(st, c.input(), ITEMS, 0, 1);
            c.step(dt);
        }
        float[] y = new float[length];
        for (int i = 0; i < length; i++) y[i] = c.y(i, 0);
        return y;
    }

    static String gradientReport() {
        StringBuilder sb = new StringBuilder("# stored Y at the recall cue, no noise, items in presentation order; f5 = [Y - .165]+ is what loads the plan field\n");
        for (int len = 2; len <= 7; len++) {
            float[] y = storedGradient(len);
            sb.append(String.format(Locale.ROOT, "L=%d Y:", len));
            for (float v : y) sb.append(String.format(Locale.ROOT, " %.4f", v));
            sb.append("  f5:");
            for (float v : y) sb.append(String.format(Locale.ROOT, " %.4f", Math.max(v - MotorParams.F5_THRESHOLD, 0f)));
            boolean monotone = true;
            for (int i = 1; i < y.length; i++) monotone &= y[i] < y[i - 1];
            sb.append(monotone ? "  strictly decreasing (primacy)" : "  NOT monotone").append('\n');
        }
        return sb.toString();
    }

    /** Figure 15 selection times after the cue, read at 600 dpi, plus or minus .2 units (T2 ART_seminar/gp08-motor-wm-fig15-check). */
    static final float[] FIG_15_SELECT = {3.05f, 7.16f, 11.25f, 15.52f, 19.94f, 24.07f};
    static final float FIG_15_TOLERANCE = 0.5f; // the legacy test's tolerance on an interval

    /** Selection times and intervals of one noise-free list of six, cue at 35, against Figure 15. */
    static String fig15(MotorParams motor, String label) {
        var c = new Condition(label, motor, 6, 0f, 1);
        Trial t = runBatch(c, 1, 1L)[0];
        StringBuilder sb = new StringBuilder(String.format(Locale.ROOT, "%-22s order %s times", label, Arrays.toString(t.performed())));
        for (float x : t.times()) sb.append(String.format(Locale.ROOT, " %.2f", x));
        boolean within = t.times().length >= 6;
        sb.append(" | intervals");
        for (int i = 1; i < Math.min(6, t.times().length); i++) {
            float model = t.times()[i] - t.times()[i - 1], fig = FIG_15_SELECT[i] - FIG_15_SELECT[i - 1];
            within &= Math.abs(model - fig) <= FIG_15_TOLERANCE;
            sb.append(String.format(Locale.ROOT, " %.2f(%+.2f)", model, model - fig));
        }
        sb.append(" | figure");
        for (int i = 1; i < 6; i++) sb.append(String.format(Locale.ROOT, " %.2f", FIG_15_SELECT[i] - FIG_15_SELECT[i - 1]));
        sb.append(within ? " | all within .5" : " | NOT all within .5");
        return sb.toString();
    }

    /**
     * Plan activity F of the seventh item of a noise-free list of seven, every ten units after the cue, and when (if ever)
     * the last selection happens, for each rate-estimator decay: the weakest plan cell is decayed by the competition before its turn.
     */
    static String lastItemReport() {
        StringBuilder sb = new StringBuilder("# F of the 7th item (noise-free list of seven) at t = 10, 20, ... 60 after the cue, and the performance\n");
        int length = 7, cells = ITEMS;
        for (float lambda : new float[] {0.1f, 0.25f, 0.5f, 1f, 2f}) {
            var d = new ListParseDescription(cells, new int[][] {{0}}, new float[cells], new float[cells], ListParseParams.published());
            var pc = new ListParsePerformanceCircuit(d, MotorParams.engineered().withRateDecay(lambda), 1, MAX_SELECTIONS);
            int[] list = {0, 1, 2, 3, 4, 5, 6};
            var proto = new ListParseProtocol(list, 0.1f, 1, IOI, STEPS_PER_UNIT);
            long cue = (long) (length * IOI + READ_DELAY) * STEPS_PER_UNIT, end = cue + (long) (12 * length + QUIET_UNITS) * STEPS_PER_UNIT;
            sb.append(String.format(Locale.ROOT, "lambda %.2f: F7 at", lambda));
            for (long st = 0; st < end; st++) {
                proto.write(st, pc.input(), cells, 0, 1);
                pc.setVolition(0, st >= cue ? 1f : 0f);
                pc.step(1f / STEPS_PER_UNIT);
                long t = st + 1 - cue;
                if (t > 0 && t % (10L * STEPS_PER_UNIT) == 0 && t <= 60L * STEPS_PER_UNIT) {
                    sb.append(String.format(Locale.ROOT, " %d:%.4f", t / STEPS_PER_UNIT, pc.motor().f(6, 0)));
                }
            }
            int n = pc.selections(0);
            sb.append(" | selections ").append(n).append(", last at t = ")
              .append(n > 0 ? String.format(Locale.ROOT, "%.1f", (double) (pc.selectedStep(0, n - 1) - cue) / STEPS_PER_UNIT) : "none")
              .append(", seventh item ").append(n >= 7 ? "performed" : "omitted").append('\n');
        }
        return sb.toString();
    }

    /**
     * A noise-free list of seven in which the last item's stored Y is moved to sit just above the output threshold:
     * the time of the last selection, for each loading drive f5 = [Y - .165]+ of that item. A trial that stalls in the
     * sampled study is one whose last item landed close to the threshold.
     */
    static String stallReport(MotorParams motor) {
        StringBuilder sb = new StringBuilder("# last selection of a noise-free list of seven when the last item's loading drive f5 is set by noise on that item alone\n");
        int length = 7, cells = ITEMS;
        float yLast = storedGradient(length)[length - 1];
        for (float f5 : new float[] {0.0807f, 0.04f, 0.02f, 0.01f, 0.005f, 0.002f, 0.0005f}) {
            var d = new ListParseDescription(cells, new int[][] {{0}}, new float[cells], new float[cells], ListParseParams.published());
            var pc = new ListParsePerformanceCircuit(d, motor, 1, MAX_SELECTIONS);
            pc.setNoise(length - 1, 0, MotorParams.F5_THRESHOLD + f5 - yLast);
            int[] list = {0, 1, 2, 3, 4, 5, 6};
            var proto = new ListParseProtocol(list, 0.1f, 1, IOI, STEPS_PER_UNIT);
            long cue = (long) (length * IOI + READ_DELAY) * STEPS_PER_UNIT, end = cue + 250L * STEPS_PER_UNIT;
            for (long st = 0; st < end; st++) {
                proto.write(st, pc.input(), cells, 0, 1);
                pc.setVolition(0, st >= cue ? 1f : 0f);
                pc.step(1f / STEPS_PER_UNIT);
            }
            int n = pc.selections(0);
            sb.append(String.format(Locale.ROOT, "f5 of the 7th item %.4f: selections %d, last at t = %s, item %s%n", f5, n,
                                    n > 0 ? String.format(Locale.ROOT, "%.1f", (double) (pc.selectedStep(0, n - 1) - cue) / STEPS_PER_UNIT) : "none",
                                    n > 0 ? Integer.toString(pc.selectedItem(0, n - 1)) : "-"));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------------------------------ the study

    /** Everything one condition reports. A zero count carries the rule-of-three 95% upper bound; a nonzero count stands alone. */
    static String describe(Condition c, Trial[] trials) {
        long n = trials.length;
        long ex = Arrays.stream(trials).filter(ListParsePerformanceHarness::exact).count();
        long pers = Arrays.stream(trials).filter(ListParsePerformanceHarness::perseverated).count();
        long nostop = Arrays.stream(trials).filter(t -> didNotStop(t, c)).count();
        long intr = Arrays.stream(trials).filter(ListParsePerformanceHarness::intruded).count();
        long over = Arrays.stream(trials).filter(ListParsePerformanceHarness::overLength).count();
        long first = Arrays.stream(trials).filter(ListParsePerformanceHarness::firstPassExact).count();
        return String.format(Locale.ROOT, "%-30s L=%d noise=%.4f lists=%d | exact %s | first pass in order %s | perseverated %s | did-not-stop %d | intrusions %d | over-length %d",
                             c.name(), c.length(), c.noiseSd(), n, wilson(ex, n), wilson(first, n), count(pers, n), nostop, intr, over);
    }

    private static String count(long k, long n) {
        return k == 0 ? String.format(Locale.ROOT, "0 (95%% upper bound %.4f)", upperZero((int) n)) : Long.toString(k);
    }

    /** 95% upper bound on a rate seen 0 times in n, the rule of three. */
    static double upperZero(int n) { return 3.0 / n; }

    static String positionLine(Ci[] acc) {
        StringBuilder sb = new StringBuilder("  position accuracy:");
        for (Ci c : acc) sb.append(' ').append(c);
        return sb.toString();
    }

    /** The late selections of the trials that did not stop, up to {@code max} of them, with their item errors. */
    static String stallExamples(Condition c, Trial[] trials, int max) {
        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (Trial t : trials) {
            if (!didNotStop(t, c) || shown >= max) continue;
            Items it = itemErrors(t);
            sb.append("  stall: list ").append(Arrays.toString(t.list())).append(" performed ").append(Arrays.toString(t.performed()))
              .append(" at ").append(Arrays.toString(t.times())).append(" omitted ").append(it.omitted()).append(" repeated ")
              .append(it.repeated()).append('\n');
            shown++;
        }
        return sb.toString();
    }

    private static String header(String kind, String label, long seed, int lists, MotorParams motor) {
        return "# lamina-eka " + kind + " " + label + " seed " + seed + " lists/cell " + lists + " dt 1/" + STEPS_PER_UNIT
               + " rev <SHA> motor " + motor + "\n";
    }

    /**
     * P1 to P3 over lengths 2 to 7 at each noise level, P2 lines for lengths 5 and up with noise: position accuracy and
     * the bow, adjacent and near shares of the displaced items, the omitted, displaced and repeated counts, and the
     * adjacent-swap null at the same exact-order rate.
     */
    static String study(Path out, int lists, long seed, int threads, MotorParams motor, String label, float[] noises)
            throws Exception {
        StringBuilder rec = new StringBuilder(header("study", label, seed, lists, motor));
        for (float noise : noises) {
            for (int len = 2; len <= 7; len++) {
                var c = new Condition(label + "-L" + len + "-n" + noiseLabel(noise), motor, len, noise, lists);
                if (learned(label)) c = c.learned(LEARNED_RANKS);
                Trial[] t = run(c, seed, threads, 64);
                rec.append(describe(c, t)).append('\n');
                rec.append(stallExamples(c, t, 3));
                if (len >= 5 && noise > 0f) {
                    Ci[] acc = positionAccuracy(t, len);
                    long exact = Arrays.stream(t).filter(ListParsePerformanceHarness::exact).count();
                    rec.append(positionLine(acc)).append("  bowed=").append(bowed(acc)).append('\n');
                    Ci adjacent = ratio(t, i -> i.adjacent(), i -> i.displaced(), seed + 1);
                    Ci near = ratio(t, i -> i.near(), i -> i.displaced(), seed + 2);
                    Ci share = ratio(t, i -> i.displaced(), i -> i.displaced() + i.omitted() + i.repeated() + i.intrusions(), seed + 3);
                    rec.append(String.format(Locale.ROOT, "  displaced share of item errors %s ; share of displacements within one place %s, within two %s (random-permutation null for two: %.3f)%n",
                                             share, adjacent, near, nearNull(len, seed + 4)));
                    long om = Arrays.stream(t).mapToInt(x -> itemErrors(x).omitted()).sum();
                    long dp = Arrays.stream(t).mapToInt(x -> itemErrors(x).displaced()).sum();
                    long rp = Arrays.stream(t).mapToInt(x -> itemErrors(x).repeated()).sum();
                    rec.append("  item errors: omitted ").append(om).append(", displaced ").append(dp).append(", repeated ").append(rp).append('\n');
                    if (exact > 0 && exact < t.length) rec.append(nullBowReport(len, (double) exact / t.length, t.length, seed + 5)).append('\n');
                }
            }
        }
        String s = rec.toString();
        if (out != null) Files.writeString(out, s);
        return s;
    }

    /**
     * The plain circuit, the hand-supplied rank code and the learned front end on the same lists and the same noise per item
     * (lamina-gq5): the cell seed does not depend on the arm, lists come from their own stream, and the noise is one draw per item
     * shared by the item's rank cells. Each line is an arm's exact order and its trials lost and gained against the plain arm, so a
     * difference between arms is read on identical trials.
     */
    static String paired(Path out, int lists, long seed, int threads, MotorParams motor, float noise) throws Exception {
        StringBuilder rec = new StringBuilder(header("paired", "plain-hand-learned", seed, lists, motor));
        for (int len = 3; len <= 7; len++) {
            Condition plain = new Condition("plain-L" + len, motor, len, noise, lists);
            Trial[] ref = run(plain, seed, threads, 64);
            for (Condition c : new Condition[] {plain, plain.rankCoded(LEARNED_RANKS).withName("hand-L" + len),
                                                plain.learned(LEARNED_RANKS).withName("learned-L" + len)}) {
                Trial[] t = c == plain ? ref : run(c, seed, threads, 64);
                int k = 0, lost = 0, gained = 0;
                for (int i = 0; i < t.length; i++) {
                    boolean a = exact(ref[i]), b = exact(t[i]);
                    if (b) k++;
                    if (a && !b) lost++;
                    if (!a && b) gained++;
                }
                rec.append(String.format(Locale.ROOT, "%-12s L=%d noise=%.4f lists=%d | exact %s | vs plain: lost %d gained %d%n",
                                         c.name(), len, noise, t.length, wilson(k, t.length), lost, gained));
            }
        }
        String s = rec.toString();
        if (out != null) Files.writeString(out, s);
        return s;
    }

    private static String noiseLabel(float noise) { return noise == 0f ? "0" : String.format(Locale.ROOT, "%.4f", noise); }

    /** Rank cells per item of the learned front end in a study. */
    static final int LEARNED_RANKS = 8;

    /** Whether a variant label names the learned item-order-rank front end ({@code learned-<motor variant>}). */
    static boolean learned(String label) { return label.startsWith("learned-"); }

    static MotorParams variant(String which) {
        if (learned(which)) return variant(which.substring(8));
        if (which.startsWith("printed-lambda-")) return MotorParams.printed().withRateDecay(Float.parseFloat(which.substring(15)));
        if (which.startsWith("lambda-")) return MotorParams.engineered().withRateDecay(Float.parseFloat(which.substring(7)));
        if (which.startsWith("trace-")) return MotorParams.working().withIorTraceGain(Float.parseFloat(which.substring(6))); // lamina-9t6: the trace gain's value
        if (which.startsWith("floor-")) { // floor-<f>-lambda-<l>: engineered() at that lateral threshold and rate decay (lamina-9t6)
            String[] part = which.substring(6).split("-lambda-");
            return MotorParams.engineered().withCompetitionFloor(Float.parseFloat(part[0])).withRateDecay(Float.parseFloat(part[1]));
        }
        MotorParams w = MotorParams.working();
        return switch (which) {
            case "printed" -> MotorParams.printed();
            case "engineered" -> MotorParams.engineered();
            case "working" -> w;
            case "working-no-gate" -> w.withGateExponent(MotorParams.PRINTED_GATE_EXPONENT);
            case "working-no-trace" -> w.withIorTraceGain(0f);
            case "working-no-floor" -> w.withCompetitionFloor(MotorParams.S_THRESHOLD);
            case "working-no-ior" -> w.withIorGain(0f).withIorTraceGain(0f);
            default -> throw new IllegalArgumentException(which);
        };
    }

    /**
     * P4: lists of four and five with one repeated item (A B A C and its shuffles), plain and rank-coded input, with and
     * without noise. The two inputs see the same lists (the cell seed ignores the input).
     */
    static String p4Study(Path out, int lists, long seed, int threads, MotorParams motor, String label) throws Exception {
        StringBuilder rec = new StringBuilder(header("p4", label, seed, lists, motor));
        for (float noise : new float[] {0f, NOISE_SD}) {
            for (int len : new int[] {4, 5}) {
                for (String arm : new String[] {"plain", "rank", "learned"}) {
                    var c = new Condition(label + "-L" + len + "-rep1-" + arm + "-n" + noiseLabel(noise),
                                          motor, len, noise, lists).withRepeats(1);
                    if (arm.equals("rank")) c = c.rankCoded(len);
                    if (arm.equals("learned")) c = c.learned(LEARNED_RANKS);
                    Trial[] t = run(c, seed, threads, 32);
                    rec.append(describe(c, t)).append('\n');
                }
            }
        }
        String s = rec.toString();
        if (out != null) Files.writeString(out, s);
        return s;
    }

    /** Lists added per block of the sequential P4 study: three batches of 32. */
    static final int BLOCK_BATCHES = 3;
    /** The sequential P4 study stops a cell when the half-width of its 95% Wilson interval for the exact-order rate is at most this. */
    static final double STOP_HALF_WIDTH = 0.02;

    /** Lists per block of the sequential P4 study. */
    static final int BLOCK = 32 * BLOCK_BATCHES;

    /**
     * The critical value of each look of the sequential P4 study (lamina-026): looks at the end of each block, up to {@code cap}, spend alpha by
     * {@link KitSequential#zAtLooks}, the Lan-DeMets function of the capability harnesses (lamina-x0u), so that the interval at the look where
     * the study stops misses the true rate in at most .05 of studies. With the fixed 1.96 at every block the miss rate was .069 at a rate
     * of .95. {@code cap} must be a whole number of blocks.
     */
    static double[] lookZ(int cap) {
        if (cap < BLOCK || cap % BLOCK != 0) throw new IllegalArgumentException("the cap is a whole number of blocks of " + BLOCK + ": " + cap);
        return LOOKS.computeIfAbsent(cap, c -> {
            int[] n = new int[c / BLOCK];
            for (int j = 0; j < n.length; j++) n[j] = BLOCK * (j + 1);
            return KitSequential.zAtLooks(n, c);
        });
    }

    private static final java.util.Map<Integer, double[]> LOOKS = new java.util.concurrent.ConcurrentHashMap<>();

    /** The interval of the sequential study after {@code n} lists (a whole number of blocks, at most {@code cap}) with {@code k} exact. */
    static Ci sequentialInterval(long k, int n, int cap) {
        if (n % BLOCK != 0 || n > cap) throw new IllegalArgumentException("n = " + n + " is not a look of a study capped at " + cap);
        return wilson(k, n, lookZ(cap)[n / BLOCK - 1]);
    }

    /** The declared stopping rule (README, "Rules, fixed here"): stop at the end of a block when the sequential interval is narrow enough or the cap is reached. */
    static boolean stops(long k, int n, int cap) {
        Ci w = sequentialInterval(k, n, cap);
        return (w.hi() - w.lo()) / 2 <= STOP_HALF_WIDTH || n >= cap;
    }

    /**
     * P4 with sequential stopping (lamina-gq5), declared in README.md before the run. For each of the four cells (L = 4, 5;
     * noise 0 and .015) the learned arm adds blocks of {@code 32 * BLOCK_BATCHES} lists until the sequential Wilson interval of its
     * exact-order rate ({@link #sequentialInterval}, alpha spent across the blocks) has half-width {@link #STOP_HALF_WIDTH} or less, or the cap is reached; the plain and rank-coded arms
     * are then scored on the same first n lists. The trajectory of the interval is recorded.
     */
    static String p4Sequential(Path out, int cap, long seed, int threads, MotorParams motor, String label) throws Exception {
        StringBuilder rec = new StringBuilder(header("p4seq", label, seed, cap, motor));
        rec.append("# blocks of ").append(BLOCK).append(" lists; a cell stops when the half-width of its learned-arm exact rate's Wilson interval, at the critical value of the look (alpha spent by KitSequential.zAtLooks, lamina-026), is at most ")
           .append(STOP_HALF_WIDTH).append(" or at the cap of ").append(cap).append(" lists\n");
        for (float noise : new float[] {0f, NOISE_SD}) {
            for (int len : new int[] {4, 5}) {
                var learned = new Condition(label + "-L" + len + "-rep1-learned-n" + noiseLabel(noise), motor, len, noise, cap)
                        .withRepeats(1).learned(LEARNED_RANKS);
                List<Trial> all = new ArrayList<>();
                int block = 0;
                while (true) {
                    all.addAll(Arrays.asList(runBatches(learned, cap, seed, threads, 32, block * BLOCK_BATCHES, BLOCK_BATCHES)));
                    block++;
                    long k = all.stream().filter(ListParsePerformanceHarness::exact).count();
                    Ci w = sequentialInterval(k, all.size(), cap);
                    rec.append(String.format(Locale.ROOT, "  L=%d noise=%.4f block %d n=%d exact %d %s at z %.3f half-width %.4f%n", len, noise, block, all.size(), k, w,
                                             lookZ(cap)[block - 1], (w.hi() - w.lo()) / 2));
                    if (stops(k, all.size(), cap)) break;
                }
                int n = all.size();
                rec.append(describe(learned, all.toArray(new Trial[0]))).append('\n');
                for (String arm : new String[] {"plain", "rank"}) {
                    var c = new Condition(label + "-L" + len + "-rep1-" + arm + "-n" + noiseLabel(noise), motor, len, noise, n).withRepeats(1);
                    if (arm.equals("rank")) c = c.rankCoded(len);
                    rec.append(describe(c, runBatches(c, n, seed, threads, 32, 0, n / 32))).append('\n');
                }
            }
        }
        String s = rec.toString();
        if (out != null) Files.writeString(out, s);
        return s;
    }

    /** The held-out interval a noise .015 P4 cell must overlap (README, "Rules, fixed here"), by list length. */
    static final double[][] P4_REFERENCE = {{4, .979, .989}, {5, .882, .909}};

    /**
     * The interval a noise .015 P4 cell must overlap under the {@code aftercue} reading: the distinct-item rate at every length, 1.000 [.998, 1.000]
     * (README, "Default noise reading": 2000 lists per length, no list out of order).
     */
    static final double[] P4_REFERENCE_AFTERCUE = {.998, 1.0};

    /**
     * The P4 verdict of a cell at its stop, README's rule: noise 0 needs a point estimate of at least .95; noise .015 an interval that overlaps the
     * distinct-item interval of the same length under the same noise reading.
     */
    static boolean p4Meets(String reading, int length, float noise, Ci w) {
        if (noise == 0f) return w.estimate() >= .95;
        if (reading.equals("aftercue")) return !(w.hi() < P4_REFERENCE_AFTERCUE[0] || w.lo() > P4_REFERENCE_AFTERCUE[1]);
        for (double[] r : P4_REFERENCE) if ((int) r[0] == length) return !(w.hi() < r[1] || w.lo() > r[2]);
        throw new IllegalArgumentException("no held-out interval for L = " + length);
    }

    /**
     * Re-scores the trajectories of recorded {@code p4seq} files made under {@code reading} ({@code held} or {@code aftercue}; it picks the interval
     * a noise .015 cell must overlap) (lamina-026): for each cell, the rule of the record (fixed 1.96 at every block,
     * stopping when the half-width is at most {@link #STOP_HALF_WIDTH}) and the rule with alpha spent ({@link #stops}) are both applied to the
     * recorded blocks. Where the recorded trajectory ends before the corrected rule would have stopped, the cell is marked {@code not reached}
     * and scored at its last recorded block, which is not a verdict of the corrected rule.
     */
    static String p4Rescore(int cap, String reading, String... records) throws IOException {
        var line = java.util.regex.Pattern.compile("^\\s+L=(\\d+) noise=([0-9.]+) block (\\d+) n=(\\d+) exact (\\d+) ");
        StringBuilder out = new StringBuilder("record\tL\tnoise\told_n\told_exact\told_interval\told_meets\tnew_rule\tnew_n\tnew_exact\tnew_z\tnew_interval\tnew_meets\n");
        for (String rec : records) {
            java.util.Map<String, List<int[]>> cells = new java.util.LinkedHashMap<>();
            for (String l : Files.readAllLines(Path.of(rec))) {
                var m = line.matcher(l);
                if (m.find()) {
                    cells.computeIfAbsent(m.group(1) + " " + m.group(2), x -> new ArrayList<>())
                         .add(new int[] {Integer.parseInt(m.group(4)), Integer.parseInt(m.group(5))});
                }
            }
            for (var cell : cells.entrySet()) {
                String[] key = cell.getKey().split(" ");
                int length = Integer.parseInt(key[0]);
                float noise = Float.parseFloat(key[1]);
                List<int[]> blocks = cell.getValue();
                int[] last = blocks.get(blocks.size() - 1);
                Ci old = wilson(last[1], last[0]);
                String rule = "not reached";
                int[] at = last;
                Ci neu = sequentialInterval(last[1], last[0], cap);
                for (int[] b : blocks) {
                    if (stops(b[1], b[0], cap)) {
                        rule = "stopped";
                        at = b;
                        neu = sequentialInterval(b[1], b[0], cap);
                        break;
                    }
                }
                out.append(String.format(Locale.ROOT, "%s\t%d\t%.3f\t%d\t%d\t%s\t%s\t%s\t%d\t%d\t%.3f\t%s\t%s%n", Path.of(rec).getParent().getFileName() + "/"
                                         + Path.of(rec).getFileName(), length, noise, last[0], last[1], old, p4Meets(reading, length, noise, old), rule, at[0], at[1],
                                         lookZ(cap)[at[0] / BLOCK - 1], neu, p4Meets(reading, length, noise, neu)));
            }
        }
        return out.toString();
    }

    /**
     * {@code study <lists> <seed> <out> <variant> <threads> [noise,noise...]}, {@code paired <lists> <seed> <out> <threads>}, {@code p4 <lists> <seed> <out> <variant> <threads>},
     * {@code p4seq <cap> <seed> <out> <variant> <threads>} (sequential stopping, learned arm), 
     * {@code gradient <out>}, {@code lastitem <out>}, {@code stalls <out> <variant>}, {@code fig15 <out> <variant>...},
     * {@code floorlambda <out>}. A variant {@code floor-<f>-lambda-<l>} is {@code engineered()} at that floor and lambda.
     */
    public static void main(String[] args) throws Exception {
        String mode = args[0];
        switch (mode) {
            case "study" -> {
                String which = args[4];
                float[] noises = new float[] {0f, NOISE_SD};
                if (args.length > 6) {
                    String[] parts = args[6].split(",");
                    noises = new float[parts.length];
                    for (int i = 0; i < parts.length; i++) noises[i] = Float.parseFloat(parts[i]);
                }
                System.out.print(study(Path.of(args[3]), Integer.parseInt(args[1]), Long.parseLong(args[2]),
                                       Integer.parseInt(args[5]), variant(which), which, noises));
            }
            case "paired" -> System.out.print(paired(Path.of(args[3]), Integer.parseInt(args[1]), Long.parseLong(args[2]),
                                                     Integer.parseInt(args[4]), MotorParams.working(), NOISE_SD));
            case "p4" -> System.out.print(p4Study(Path.of(args[3]), Integer.parseInt(args[1]), Long.parseLong(args[2]),
                                                  Integer.parseInt(args[5]), variant(args[4]), args[4]));
            case "p4seq" -> System.out.print(p4Sequential(Path.of(args[3]), Integer.parseInt(args[1]), Long.parseLong(args[2]),
                                                          Integer.parseInt(args[5]), variant(args[4]), args[4]));
            case "p4rescore" -> System.out.print(p4Rescore(Integer.parseInt(args[1]), args[2], Arrays.copyOfRange(args, 3, args.length)));
            case "gradient" -> {
                String g = gradientReport();
                Files.writeString(Path.of(args[1]), g);
                System.out.print(g);
            }
            case "lastitem" -> {
                String g = lastItemReport();
                Files.writeString(Path.of(args[1]), g);
                System.out.print(g);
            }
            case "stalls" -> {
                String g = stallReport(variant(args[2]));
                Files.writeString(Path.of(args[1]), g);
                System.out.print(g);
            }
            case "floorlambda" -> { // lamina-9t6: Figure 15 and the noise-free list of seven at floor .5 (print) and .4, across lambda
                StringBuilder sb = new StringBuilder("# lamina-9t6 Figure 15 intervals and the noise-free list of seven, floor x lambda, cue at 35, dt 1/" + STEPS_PER_UNIT + " rev <SHA>\n");
                for (float floor : new float[] {0.5f, 0.4f}) {
                    for (float lam : new float[] {0.1f, 0.25f, 0.5f, 0.75f, 1f}) {
                        MotorParams m = MotorParams.engineered().withCompetitionFloor(floor).withRateDecay(lam);
                        String line = fig15(m, String.format(Locale.ROOT, "floor %.1f lam %.2f", floor, lam));
                        Trial t = runBatch(new Condition("L7", m, 7, 0f, 1), 1, 1L)[0];
                        sb.append(line).append(" || L7 noise0 performed ").append(Arrays.toString(t.performed())).append('\n');
                    }
                }
                Files.writeString(Path.of(args[1]), sb.toString());
                System.out.print(sb);
            }
            case "fig15" -> {
                StringBuilder sb = new StringBuilder("# lamina-eka Figure 15 intervals, six noise-free items, cue at 35, dt 1/" + STEPS_PER_UNIT + " rev <SHA>\n");
                for (int i = 2; i < args.length; i++) sb.append(fig15(variant(args[i]), args[i])).append('\n');
                Files.writeString(Path.of(args[1]), sb.toString());
                System.out.print(sb);
            }
            default -> throw new IllegalArgumentException(mode);
        }
    }
}
