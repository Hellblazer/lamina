// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.ListInput;
import com.hellblazer.lamina.cortical.match.MatchKind;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.match.WmEligibility;
import com.hellblazer.lamina.cortical.pathway.Precision;

import com.hellblazer.lamina.cortical.laminart.KitSequential;
import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.TestStats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

/**
 * lamina-qio: the circuit learns a set of lists and replays each from its chunk. One draw is a field (KG14, every ordered list of 1 to 5 of
 * {@code n} items, calibrated start of the draw's seed), a set of lists (random lengths 2 to 5, no repeated item, overlapping, no two with
 * one item set), KG14's learner (RDR-099's {@code resetfastwm}: identity reset, fast commit, eligibility from working memory) trained until
 * every list's chunk is stable, the outstar rows learned by the commitment gate ({@link ListStore}), and then each list's chunk cued with
 * working memory empty ({@link ListRecall}). The unit of the bar is a list, scored exact when the performed sequence is the list.
 */
public final class ListRecallStudy {

    public static final double DT = Kg14Capability.DT;
    static final float ALPHA = Kg14Params.LEARNING_RATE;
    static final float FAST = Kg14CapabilityCalibrated.fastGain(ALPHA);
    static final double HORIZON = 300; // engineering: RDR-099 trial horizon
    static final int QUIET = 3, MAX_PASSES = 40; // engineering: RDR-099's plateau rule (3 quiet checkpoints), a checkpoint every pass; the cap bounds the cost
    public static final int STORE_STEPS = 20_000; // engineering: dt 5e-5 for the presentation, as the performance study's store

    /**
     * One draw after KG14's learner: the lists, the pass count, per list the chunks that carry its committed identity (the cue targets), and, as
     * a diagnostic that is not part of the bar, whether the frozen field with no teacher picks one of them when the list is presented.
     */
    public record Trained(int items, int seed, int[][] lists, int passes, boolean settled, int[][] committed, boolean[] recognized, int[] tagOf, int chunks, int[][] sets, Kg14Description frozen) {}

    /**
     * A seeded draw of k lists over n items. The draw's seed is hashed before it seeds the stream: {@code SplittableRandom(seed).nextLong()} is
     * the splitmix64 finalizer of the seed, so adjacent seeds give unrelated streams. Runs 1 to 3 of the bar, and the sweep and top-down records
     * made before lamina-lja, seeded the stream with {@code seed * 0x9E3779B97F4A7C15L + 17}, the generator's own gamma, which made adjacent seeds
     * shifted copies of one stream (76 distinct ordered lists in the bar's 300); run 4 and everything after draws lists with the hash. Rerunning
     * an earlier record needs the revision it was run at.
     */
    public static int[][] lists(int n, int k, long seed) {
        return lists(n, k, SeedStreams.rngFromFirstDraw(seed));
    }

    /** The draw of {@link #lists(int, int, long)} from a stream the caller seeds: criterion (a) of RDR-103 seeds it as runs 1 to 3 did. */
    static int[][] lists(int n, int k, SplittableRandom rng) {
        while (true) {
            List<int[]> out = new ArrayList<>();
            List<Integer> seen = new ArrayList<>();
            int guard = 0;
            while (out.size() < k && guard++ < 1000) {
                int len = 2 + rng.nextInt(4);
                if (len > n) {
                    continue;
                }
                int[] list = shuffle(n, len, rng);
                int mask = 0;
                for (int i : list) {
                    mask |= 1 << i;
                }
                if (seen.contains(mask)) {
                    continue;
                }
                seen.add(mask);
                out.add(list);
            }
            if (out.size() == k && overlapping(out)) {
                return out.toArray(int[][]::new);
            }
        }
    }

    static int[] shuffle(int n, int len, SplittableRandom rng) {
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        for (int i = n - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int t = all[i];
            all[i] = all[j];
            all[j] = t;
        }
        return Arrays.copyOf(all, len);
    }

    private static boolean overlapping(List<int[]> lists) {
        for (int a = 0; a < lists.size(); a++) {
            boolean any = false;
            for (int b = 0; b < lists.size() && !any; b++) {
                if (a == b) {
                    continue;
                }
                for (int x : lists.get(a)) {
                    for (int y : lists.get(b)) {
                        any |= x == y;
                    }
                }
            }
            if (!any) {
                return false;
            }
        }
        return true;
    }

    public static Kg14Description field(int n, int seed) {
        return Kg14CapabilityLearned.calibratedField(Kg14Description.seeded(n, seed, Kg14Params.CHOSEN, Kg14Params.LIST_CAP), seed);
    }

    public static SearchLearner learner(Kg14Description start) {
        return new SearchLearner(start, Precision.COMPENSATED, DT, ALPHA, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), HORIZON,
                                 new CommitParams(1f, 0f, FAST), true, null, new WmEligibility(start));
    }

    /**
     * Train KG14 on the lists: a pass presents each list once with the teacher naming it (its index). The draw is settled when, for
     * {@link #QUIET} passes in a row, every trial's winner carries the presented list's identity and no chunk gained an identity (RDR-099's
     * plateau rule, on the commitments). The list's chunks are the chunks that carry its identity. The frozen field is then read with no teacher
     * and no search ({@link Kg14Readout}) as a diagnostic of recognition.
     */
    public static Trained train(int n, int seed, int[][] lists) {
        return train(n, seed, lists, lists, null);
    }

    /**
     * {@link #train(int, int, int[][])} with the field shown {@code shown[i]} for list i through an input source, one source per network, in the
     * trials and in the frozen readout. {@code lists} (cells) then only label the draw: the learner never reads them. Null for the paper's pulses.
     */
    static Trained train(int n, int seed, int[][] lists, int[][] shown, java.util.function.Supplier<ListInput> source) {
        ListInput drive = source == null ? null : source.get();
        Kg14Description start = field(n, seed);
        SearchLearner l = learner(start);
        int k = lists.length;
        int still = 0, pass = 0, trial = 0;
        boolean settled = false;
        while (pass < MAX_PASSES && !settled) {
            pass++;
            int before = l.tags().committed();
            boolean ok = true;
            for (int i = 0; i < k; i++) {
                var t = l.presentList(++trial, shown[i], i, drive);
                ok &= t.winner() >= 0 && l.tags().tag(t.winner()) == i;
            }
            still = ok && l.tags().committed() == before ? still + 1 : 0;
            settled = still >= QUIET;
        }
        int nc = start.chunkCount();
        int[] tagOf = new int[nc];
        int[][] committed = new int[k][];
        for (int i = 0; i < k; i++) {
            List<Integer> js = new ArrayList<>();
            for (int j = 0; j < nc; j++) {
                if (l.tags().tag(j) == i) {
                    js.add(j);
                }
            }
            committed[i] = js.stream().mapToInt(Integer::intValue).toArray();
        }
        for (int j = 0; j < nc; j++) {
            tagOf[j] = l.tags().tag(j);
        }
        Kg14Circuit read = new Kg14Circuit(l.frozenDescription(), k, Kg14Selection.PRINTED);
        Kg14Readout.Pick[] picks = Kg14Readout.select(read, shown, DT, source == null ? Kg14Readout.StepObserver.NONE : driven(read, shown, source));
        boolean[] rec = new boolean[k];
        for (int i = 0; i < k; i++) {
            rec[i] = picks[i].winner() >= 0 && tagOf[picks[i].winner()] == i;
        }
        return new Trained(n, seed, lists, pass, settled, committed, rec, tagOf, nc, start.sets(), l.frozenDescription());
    }

    /** Replaces each member's pulses by its own source's, before every step. */
    private static Kg14Readout.StepObserver driven(Kg14Circuit read, int[][] shown, java.util.function.Supplier<ListInput> source) {
        ListInput[] in = new ListInput[shown.length];
        Arrays.setAll(in, b -> source.get());
        float[] one = new float[read.items()];
        return new Kg14Readout.StepObserver() {
            @Override
            public void before(int step) {
                for (int b = 0; b < in.length; b++) {
                    in[b].write(shown[b], step, DT, one);
                    for (int i = 0; i < one.length; i++) {
                        read.input()[i * read.batch() + b] = one[i];
                    }
                }
            }
        };
    }

    /** What recall scored on one draw: per list, what each of its committed chunks performed (and under the held-noise reading), and the controls. */
    public record Scored(int[][][] performed, boolean[] exact, int[][][] held, boolean[] exactHeld, int[][][] zeroM, int[][] unlearned) {}

    /** An untagged chunk whose item set is none of the lists' sets, for the unlearned-chunk control; the first one in index order after a seeded start. */
    public static int controlChunk(Trained t) {
        int nc = t.chunks();
        SplittableRandom rng = SeedStreams.recallControlChunkRng(t.seed());
        int start = rng.nextInt(nc);
        for (int q = 0; q < nc; q++) {
            int j = (start + q) % nc;
            if (t.tagOf()[j] >= 0) {
                continue;
            }
            boolean clash = false;
            for (int[] list : t.lists()) {
                int[] a = list.clone();
                Arrays.sort(a);
                clash |= Arrays.equals(a, t.sets()[j]);
            }
            if (!clash) {
                return j;
            }
        }
        throw new IllegalStateException("no control chunk");
    }

    /**
     * Learn a row for every committed chunk (the gate of chunk j is its commitment to the list presented: tag = identity), then run KG14's field
     * with working memory empty and cue every committed chunk, and one unlearned chunk. A list is exact when it has a committed chunk and each one
     * performs the list, in order and nothing else. One run of the field serves the readout with M, with M = 0, and with the noise held from the start.
     */
    static Scored score(Trained t, ListRecall r, java.util.function.IntFunction<ListStore.Window> win, ListParseParams params) {
        return score(t, r, learnStore(t, win, params, null, null));
    }

    /** What the lever of {@link ListStore#learnTopDown} did to one chunk's row: the chunk, its list, and the result. */
    record TopDownLog(int chunk, int list, ListStore.TopDownRow row) {}

    /**
     * The store of a draw: a row for every committed chunk. With {@code f1ByChunk} null, the default path ({@link ListStore#learn}). Given, the
     * lever of RDR-102 critical assumption 9: eq 3's term on during the presentation, fed by that chunk's f1 trace; each chunk's result is added to {@code log}.
     */
    public static ListStore learnStore(Trained t, java.util.function.IntFunction<ListStore.Window> win, ListParseParams params,
                                java.util.function.IntFunction<java.util.function.DoubleUnaryOperator> f1ByChunk, List<TopDownLog> log) {
        int k = t.lists().length;
        var s = new ListStore(t.items(), params);
        for (int i = 0; i < k; i++) {
            int[] sorted = t.lists()[i].clone();
            Arrays.sort(sorted);
            for (int j : t.committed()[i]) {
                if (!Arrays.equals(t.sets()[j], sorted)) {
                    throw new IllegalStateException("chunk " + j + " " + Arrays.toString(t.sets()[j]) + " carries the identity of " + Arrays.toString(t.lists()[i]));
                }
                if (f1ByChunk == null) {
                    s.learn(j, t.lists()[i], win.apply(t.lists()[i].length), STORE_STEPS);
                } else {
                    log.add(new TopDownLog(j, i, s.learnTopDown(j, t.lists()[i], win.apply(t.lists()[i].length), STORE_STEPS, f1ByChunk.apply(j), TD_PASSES, TD_TOLERANCE)));
                }
            }
        }
        return s;
    }

    public static final int TD_PASSES = 60; // engineering: presentations of the list with the term on, to settle the row; reported when not settled
    public static final float TD_TOLERANCE = 1e-6f; // engineering: a tap's change between presentations, about ten float ulps of a tap near 1
    public static final double TD_UNITS = 25; // engineering: the longest window, 5 time units for each of 5 items

    /** What runs the field against readouts: {@link ListRecall#run}, or {@code ResonantList.recall} in RDR-103's study. */
    @FunctionalInterface
    interface Run {
        int[][][] run(Kg14Description field, int[] chunks, ListRecall.Readout[] readouts, long seed);
    }

    public static Scored score(Trained t, ListRecall r, ListStore s) {
        return score(t, s, r::run);
    }

    /** {@link #score(Trained, ListRecall, ListStore)} with the field run by {@code runner}; the control and the readouts are the same. */
    static Scored score(Trained t, ListStore s, Run runner) {
        int k = t.lists().length;
        int control = controlChunk(t);
        int total = 0;
        for (int[] c : t.committed()) {
            total += c.length;
        }
        int[] members = new int[total + 1];
        for (int i = 0, q = 0; i < k; i++) {
            for (int j : t.committed()[i]) {
                members[q++] = j;
            }
        }
        members[total] = control;
        var out = runner.run(t.frozen(), members, new ListRecall.Readout[] {new ListRecall.Readout(s.rows(t.chunks(), false), false), new ListRecall.Readout(s.rows(t.chunks(), true), false),
                                                                      new ListRecall.Readout(s.rows(t.chunks(), false), true)}, SeedStreams.listRecallTrialSeed(t.seed()));
        int[][][] performed = new int[k][][], zeroM = new int[k][][], held = new int[k][][];
        boolean[] exact = new boolean[k], exactHeld = new boolean[k];
        for (int i = 0, q = 0; i < k; i++) {
            int m = t.committed()[i].length;
            performed[i] = new int[m][];
            zeroM[i] = new int[m][];
            held[i] = new int[m][];
            exact[i] = m > 0;
            exactHeld[i] = m > 0;
            for (int c = 0; c < m; c++, q++) {
                performed[i][c] = out[0][q];
                zeroM[i][c] = out[1][q];
                held[i][c] = out[2][q];
                exact[i] &= Arrays.equals(out[0][q], t.lists()[i]);
                exactHeld[i] &= Arrays.equals(out[2][q], t.lists()[i]);
            }
        }
        return new Scored(performed, exact, held, exactHeld, zeroM, new int[][] {out[0][total]});
    }

    public static ListStore.Window window(int length) { return new ListStore.Window(0, 5.0 * length); }

    /** Train draws {@code seeds} in parallel threads. */
    static List<Trained> trainAll(int n, int k, int[] seeds, int threads) throws Exception {
        var ex = java.util.concurrent.Executors.newFixedThreadPool(threads);
        try {
            List<java.util.concurrent.Future<Trained>> fs = new ArrayList<>();
            for (int seed : seeds) {
                fs.add(ex.submit(() -> train(n, seed, lists(n, k, seed))));
            }
            List<Trained> out = new ArrayList<>();
            for (var f : fs) {
                out.add(f.get());
            }
            return out;
        } finally {
            ex.shutdown();
        }
    }

    /** Lists exact under one configuration, over draws scored in parallel; lists whose committed chunks all replay them. */
    static int[] exactCount(List<Trained> draws, ListRecall r, java.util.function.IntFunction<ListStore.Window> win, ListParseParams p) {
        int[][] per = draws.parallelStream().map(t -> {
            Scored s = score(t, r, win, p);
            int exact = 0, zeroBad = 0;
            for (int i = 0; i < t.lists().length; i++) {
                exact += s.exact()[i] ? 1 : 0;
                for (int[] z : s.zeroM()[i]) {
                    zeroBad += z.length > 0 ? 1 : 0;
                }
            }
            return new int[] {exact, t.lists().length, zeroBad, s.unlearned()[0].length > 0 ? 1 : 0};
        }).toArray(int[][]::new);
        int[] sum = new int[4];
        for (int[] x : per) {
            for (int q = 0; q < 4; q++) {
                sum[q] += x[q];
            }
        }
        return sum;
    }

    // ------------------------------------------------------------------------------------------ the bar

    /** The bar: a Wilson lower bound of the exact rate of at least this. */
    static final double BAR = 0.95;

    enum Decision { MET, NOT_MET, UNDECIDED_AT_CAP, CONTINUE }

    /**
     * README "Criterion (b), on-list gradient": the on-list taps of a stored row are in the order of the default row's. For every two items of the list
     * whose taps differ in the default row, the stored row orders them the same way (the earlier item stored higher, as in the default row).
     */
    public static boolean gradientHolds(float[] stored, float[] def, int[] list) {
        for (int p : list) {
            for (int q : list) {
                if (def[p] > def[q] && !(stored[p] > stored[q])) {
                    return false;
                }
            }
        }
        return true;
    }

    /** The critical value of each look of a study of {@code blocks} blocks of {@code per} lists: alpha spent across the looks by {@link KitSequential#zAtLooks}. */
    static double[] lookZ(int per, int blocks) {
        int[] n = new int[blocks];
        for (int j = 0; j < blocks; j++) {
            n[j] = per * (j + 1);
        }
        return KitSequential.zAtLooks(n, per * blocks);
    }

    /**
     * The declared rule (docs/list-store-recall/README.md): at the end of block {@code block} (1-based) with {@code exact} of {@code block * per}
     * lists exact, the Wilson interval at that look's critical value; MET when its lower bound is at least {@link #BAR}, NOT_MET when its upper
     * bound is below it, and at the last block UNDECIDED_AT_CAP when neither.
     */
    static Decision decide(long exact, int per, int blocks, int block) {
        var w = TestStats.wilson(exact, (long) per * block, lookZ(per, blocks)[block - 1]);
        if (w.lo() >= BAR) {
            return Decision.MET;
        }
        if (w.hi() < BAR) {
            return Decision.NOT_MET;
        }
        return block == blocks ? Decision.UNDECIDED_AT_CAP : Decision.CONTINUE;
    }

    /**
     * The study: blocks of {@code draws} draws of {@code k} lists over {@code n} items (draw seeds {@code seed0 + index}), each block trained and
     * scored in parallel, until {@link #decide} stops it. Per-draw records go to {@code out/draws.tsv}, the block lines and the verdict to
     * {@code out/study.log}. The held-noise reading and the controls are scored on the same draws and reported, not part of the verdict.
     */
    static Decision bar(Path out, int n, int k, int draws, int blocks, int seed0, int threads, ListRecall r) throws IOException {
        Files.createDirectories(out);
        Path tsv = out.resolve("draws.tsv"), log = out.resolve("study.log");
        Files.writeString(tsv, "seed\tlists\tpasses\tsettled\tcommitted_chunks\trecognized\texact\texact_held\tzero_cues_performing\tunlearned_performing\tmisses\n");
        Files.writeString(log, String.format(Locale.ROOT, "n %d items, %d lists per draw, %d draws per block, %d blocks, seeds from %d, cue gain %.2f held %.0f, noise %.3f%n", n, k, draws, blocks, seed0, r.cueGain(),
                                             r.cueUnits(), r.noiseSd()));
        int per = draws * k;
        long exact = 0, exactHeld = 0, lists = 0, recognized = 0, zeroBad = 0, unlearnedBad = 0, unsettled = 0, drawsDone = 0, drawsAllExact = 0;
        Decision verdict = Decision.CONTINUE;
        for (int block = 1; block <= blocks && verdict == Decision.CONTINUE; block++) {
            int[] seeds = new int[draws];
            for (int q = 0; q < draws; q++) {
                seeds[q] = SeedStreams.studyBlockSeed(seed0, block - 1, draws, q);
            }
            var pool = java.util.concurrent.Executors.newFixedThreadPool(threads);
            List<java.util.concurrent.Future<String[]>> fs = new ArrayList<>();
            List<int[]> counts = new ArrayList<>();
            try {
                for (int seed : seeds) {
                    fs.add(pool.submit(() -> {
                        int[][] ls = lists(n, k, seed);
                        Trained t = train(n, seed, ls);
                        Scored s = score(t, r, ListRecallStudy::window, ListParseParams.published());
                        int ex = 0, exh = 0, rec = 0, chunks = 0, zb = 0;
                        StringBuilder miss = new StringBuilder();
                        for (int i = 0; i < k; i++) {
                            ex += s.exact()[i] ? 1 : 0;
                            exh += s.exactHeld()[i] ? 1 : 0;
                            rec += t.recognized()[i] ? 1 : 0;
                            chunks += t.committed()[i].length;
                            for (int[] z : s.zeroM()[i]) {
                                zb += z.length > 0 ? 1 : 0;
                            }
                            if (!s.exact()[i]) {
                                miss.append(Arrays.toString(ls[i])).append("->").append(Arrays.deepToString(s.performed()[i])).append(' ');
                            }
                        }
                        int ub = s.unlearned()[0].length > 0 ? 1 : 0;
                        String line = String.format(Locale.ROOT, "%d\t%s\t%d\t%b\t%d\t%d\t%d\t%d\t%d\t%d\t%s%n", seed, Arrays.deepToString(ls).replace("\t", ""), t.passes(), t.settled(), chunks, rec, ex, exh, zb, ub, miss);
                        return new String[] {line, ex + " " + exh + " " + rec + " " + zb + " " + ub + " " + (t.settled() ? 0 : 1)};
                    }));
                }
                for (var f : fs) {
                    String[] res = f.get();
                    Files.writeString(tsv, res[0], StandardOpenOption.APPEND);
                    String[] c = res[1].split(" ");
                    exact += Integer.parseInt(c[0]);
                    exactHeld += Integer.parseInt(c[1]);
                    recognized += Integer.parseInt(c[2]);
                    zeroBad += Integer.parseInt(c[3]);
                    unlearnedBad += Integer.parseInt(c[4]);
                    unsettled += Integer.parseInt(c[5]);
                    drawsAllExact += Integer.parseInt(c[0]) == k ? 1 : 0;
                    drawsDone++;
                }
            } catch (Exception e) {
                throw new IllegalStateException(e);
            } finally {
                pool.shutdown();
            }
            lists += per;
            var w = TestStats.wilson(exact, lists, lookZ(per, blocks)[block - 1]);
            verdict = decide(exact, per, blocks, block);
            Files.writeString(log, String.format(Locale.ROOT, "block %d: %d of %d lists exact, interval %s at z %.3f -> %s; draws all exact %d of %d; held noise %d of %d; recognized by the frozen field %d of %d; "
                                                              + "cues with M = 0 that performed %d; unlearned-chunk cues that performed %d (one per draw); unsettled draws %d%n", block, exact, lists, w,
                                                 lookZ(per, blocks)[block - 1], verdict, drawsAllExact, drawsDone, exactHeld, lists, recognized, lists, zeroBad, unlearnedBad, unsettled), StandardOpenOption.APPEND);
        }
        return verdict;
    }

    /** {@code sweep <n> <k> <threads> <seed>...}: the recall levers over trained draws; nothing here is a result, it chooses the declared configuration. */
    static void sweep(String[] a) throws Exception {
        int n = Integer.parseInt(a[1]), k = Integer.parseInt(a[2]), threads = Integer.parseInt(a[3]);
        int[] seeds = Arrays.stream(a, 4, a.length).mapToInt(Integer::parseInt).toArray();
        List<Trained> draws = trainAll(n, k, seeds, threads);
        int unsettled = (int) draws.stream().filter(t -> !t.settled()).count();
        System.out.printf(Locale.ROOT, "trained %d draws, %d unsettled%n", draws.size(), unsettled);
        ListRecall base = ListRecall.standard(MotorParams.working());
        java.util.function.IntFunction<ListStore.Window> pres = len -> new ListStore.Window(0, 5.0 * len);
        java.util.function.IntFunction<ListStore.Window> presRest = len -> new ListStore.Window(0, 5.0 * len + 5);
        java.util.function.IntFunction<ListStore.Window> last = len -> new ListStore.Window(5.0 * len, 5.0 * len + 5);
        var pub = ListParseParams.published();
        for (float gain : new float[] {1e-5f, .001f, .01f, .1f, 1f, 10f, 100f}) {
            report("cue input " + gain, exactCount(draws, base.withCue(gain, 15f), pres, pub));
        }
        for (float units : new float[] {2f, 5f, 40f}) {
            report("cue held " + units, exactCount(draws, base.withCue(ListRecall.CUE, units), pres, pub));
        }
        report("window presentation + 5 rest", exactCount(draws, base, presRest, pub));
        report("noise .03", exactCount(draws, base.withNoise(.03f), pres, pub));
        report("b = .2 (Table 3)", exactCount(draws, base.withParams(pub.withB(ListParseParams.TABLE3_B)), pres, pub.withB(ListParseParams.TABLE3_B)));
        report("step 1000 per unit", exactCount(draws, base.withSteps(1000), pres, pub));
    }

    /**
     * {@code topdown <out> <n> <k> <threads> <seed>...}: RDR-102 critical assumption 9. The draws trained once; per draw the rows learned without
     * eq 3's top-down term (the default path) and with it ({@link ListStore#learnTopDown}, fed by the committed chunk cell's f1 from the cued field),
     * both read back by the unchanged recall. Per list: the largest absolute and relative row difference over its committed chunks, exact replay,
     * held noise, and the M = 0 cues that performed; per draw: the unlearned-chunk control. Nothing is tuned: the tolerance is declared in the README.
     */
    static void topDown(String[] a) throws Exception {
        Path out = Path.of(a[1]);
        int n = Integer.parseInt(a[2]), k = Integer.parseInt(a[3]), threads = Integer.parseInt(a[4]);
        int[] seeds = Arrays.stream(a, 5, a.length).mapToInt(Integer::parseInt).toArray();
        Files.createDirectories(out);
        List<Trained> draws = trainAll(n, k, seeds, threads);
        System.out.printf(Locale.ROOT, "trained %d draws, %d unsettled%n", draws.size(), draws.stream().filter(t -> !t.settled()).count());
        ListRecall r = ListRecall.standard(MotorParams.working());
        var pub = ListParseParams.published();
        String[][] lines = draws.parallelStream().map(t -> topDownDraw(t, r, pub)).toArray(String[][]::new);
        StringBuilder tsv = new StringBuilder("seed\tlist\tlength\tchunks\tabs_max\trel_largest_tap\trel_per_tap\trel_largest_first_pass\tpasses\tlast_change\texact_off\texact_on\theld_off\theld_on\tzeroM_cues_performing_on\tlist_items\n");
        for (var d : lines) {
            tsv.append(d[0]);
            System.out.print(d[1]);
        }
        Files.writeString(out.resolve("topdown.tsv"), tsv.toString());
    }

    private static String[] topDownDraw(Trained t, ListRecall r, ListParseParams pub) {
        int k = t.lists().length;
        ListStore off = learnStore(t, ListRecallStudy::window, pub, null, null);
        int total = 0;
        for (int[] c : t.committed()) {
            total += c.length;
        }
        int[] members = new int[total];
        java.util.Map<Integer, Integer> at = new java.util.HashMap<>();
        for (int i = 0, q = 0; i < k; i++) {
            for (int j : t.committed()[i]) {
                at.put(j, q);
                members[q++] = j;
            }
        }
        float[][] trace = r.cuedF1(t.frozen(), members, (float) TD_UNITS);
        float spu = r.stepsPerUnit();
        List<TopDownLog> log = new ArrayList<>();
        ListStore on = learnStore(t, ListRecallStudy::window, pub, j -> {
            float[] f = trace[at.get(j)];
            return time -> f[(int) Math.min(f.length - 1, Math.floor(time * spu))]; // piecewise constant at the field's step; f1 is saturated for a cued cell
        }, log);
        Scored sOff = score(t, r, off), sOn = score(t, r, on);
        StringBuilder tsv = new StringBuilder(), txt = new StringBuilder();
        int exOff = 0, exOn = 0, heldOff = 0, heldOn = 0, zeroOn = 0, unsettledRows = 0;
        double worstRel = 0, worstRelTap = 0, worstAbs = 0, worstFirst = 0, minF1 = 1;
        for (float[] f : trace) {
            for (float v : f) {
                minF1 = Math.min(minF1, v);
            }
        }
        for (int i = 0; i < k; i++) {
            double abs = 0, rel = 0, relTap = 0, first = 0, change = 0;
            int passes = 0;
            for (var e : log) {
                if (e.list() != i) {
                    continue;
                }
                float[] a = off.row(e.chunk()), b = on.row(e.chunk());
                float top = 0;
                for (float v : a) {
                    top = Math.max(top, v);
                }
                double chunkAbs = 0;
                for (int q = 0; q < a.length; q++) {
                    chunkAbs = Math.max(chunkAbs, Math.abs(b[q] - a[q]));
                    relTap = Math.max(relTap, Math.abs(b[q] - a[q]) / a[q]);
                    first = Math.max(first, Math.abs(e.row().first()[q] - a[q]) / top);
                }
                abs = Math.max(abs, chunkAbs);
                rel = Math.max(rel, chunkAbs / top);
                passes = Math.max(passes, e.row().passes());
                change = Math.max(change, e.row().change());
                if (e.row().change() > TD_TOLERANCE) {
                    unsettledRows++;
                }
            }
            int zb = 0;
            for (int[] z : sOn.zeroM()[i]) {
                zb += z.length > 0 ? 1 : 0;
            }
            exOff += sOff.exact()[i] ? 1 : 0;
            exOn += sOn.exact()[i] ? 1 : 0;
            heldOff += sOff.exactHeld()[i] ? 1 : 0;
            heldOn += sOn.exactHeld()[i] ? 1 : 0;
            zeroOn += zb;
            worstRel = Math.max(worstRel, rel);
            worstRelTap = Math.max(worstRelTap, relTap);
            worstAbs = Math.max(worstAbs, abs);
            worstFirst = Math.max(worstFirst, first);
            tsv.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%.3e\t%.3e\t%.3e\t%.3e\t%d\t%.2e\t%b\t%b\t%b\t%b\t%d\t%s%n", t.seed(), i, t.lists()[i].length, t.committed()[i].length, abs, rel,
                                    relTap, first, passes, change, sOff.exact()[i], sOn.exact()[i], sOff.exactHeld()[i], sOn.exactHeld()[i], zb, Arrays.toString(t.lists()[i])));
        }
        txt.append(String.format(Locale.ROOT, "seed %d: exact off %d on %d of %d; held off %d on %d; M = 0 cues performing (on) %d; unlearned chunk performed off %d on %d; rows not settled %d; "
                                              + "row difference worst: abs %.3e, relative to the largest tap %.3e (first presentation %.3e), per tap %.3e; smallest f1 of a cued cell over the window %.6f%n", t.seed(), exOff, exOn, k, heldOff, heldOn, zeroOn,
                                 sOff.unlearned()[0].length, sOn.unlearned()[0].length, unsettledRows, worstAbs, worstRel, worstFirst, worstRelTap, minF1));
        return new String[] {tsv.toString(), txt.toString()};
    }

    private static void report(String label, int[] c) {
        System.out.printf(Locale.ROOT, "%-34s exact %d of %d; M = 0 performed something in %d cues; unlearned chunk performed something in %d draws%n", label, c[0], c[1], c[2], c[3]);
    }

    public static void main(String[] a) throws Exception {
        if (a[0].equals("topdown")) {
            topDown(a);
            return;
        }
        if (a[0].equals("sweep")) {
            sweep(a);
            return;
        }
        if (a[0].equals("bar")) { // bar <out> <n> <k> <draws per block> <blocks> <seed0> <threads>
            Decision d = bar(Path.of(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5]), Integer.parseInt(a[6]), Integer.parseInt(a[7]),
                             ListRecall.standard(MotorParams.working()));
            System.out.println("verdict " + d);
            return;
        }
        int n = Integer.parseInt(a[0]), k = Integer.parseInt(a[1]);
        ListRecall r = ListRecall.standard(MotorParams.working());
        for (int q = 2; q < a.length; q++) {
            int seed = Integer.parseInt(a[q]);
            long t0 = System.nanoTime();
            int[][] lists = lists(n, k, seed);
            Trained t = train(n, seed, lists);
            long t1 = System.nanoTime();
            int rec = 0, chunks = 0;
            for (int i = 0; i < k; i++) {
                rec += t.recognized()[i] ? 1 : 0;
                chunks += t.committed()[i].length;
            }
            System.out.printf(Locale.ROOT, "seed %d %d passes settled %b committed chunks %d recognized by the frozen field %d of %d (%.1f s)%n", seed, t.passes(), t.settled(), chunks, rec, k, (t1 - t0) / 1e9);
            Scored s = score(t, r, ListRecallStudy::window, ListParseParams.published());
            int exact = 0, zeroOk = 0, zeroAll = 0;
            for (int i = 0; i < k; i++) {
                exact += s.exact()[i] ? 1 : 0;
                for (int[] z : s.zeroM()[i]) {
                    zeroAll++;
                    zeroOk += z.length == 0 ? 1 : 0;
                }
                if (!s.exact()[i]) {
                    System.out.printf(Locale.ROOT, "  MISS list %s performed %s%n", Arrays.toString(lists[i]), Arrays.deepToString(s.performed()[i]));
                }
            }
            System.out.printf(Locale.ROOT, "  exact %d of %d; M = 0 performs nothing in %d of %d cues; unlearned chunk performed %s (%.1f s)%n", exact, k, zeroOk, zeroAll, Arrays.toString(s.unlearned()[0]), (System.nanoTime() - t1) / 1e9);
        }
    }
}
