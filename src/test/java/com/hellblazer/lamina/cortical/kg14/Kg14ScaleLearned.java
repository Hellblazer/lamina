// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates.Interval;
import com.hellblazer.lamina.cortical.match.CommitParams;
import com.hellblazer.lamina.cortical.match.MatchKind;
import com.hellblazer.lamina.cortical.match.MatchParams;
import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.match.WmEligibility;
import com.hellblazer.lamina.cortical.pathway.Precision;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * lamina-8t0, Phase A: the KG14-shaped field and RDR-099's learned setup on a full test set at 516 to 3,609 chunks
 * (docs/masking-field/kg14-scale-learned/README.md declares arms, test set, seeds, pick rule and bar before any scored run).
 *
 * <p>Test set at field size n (n items, one chunk per ordered list of 1 to 4 items), per fresh draw (seed 5 to 9): every list of length 1 to 3,
 * a seeded uniform sample of {@link #SAMPLE4} lists of length 4 (all of them when the field has fewer: 360 at n = 6), and the four prefix lists
 * 0 / 0 1 / 0 1 2 / 0 1 2 3 as the continuity row (added to the scored batch when the sample leaves 0 1 2 3 out). The pick rule is
 * {@link Kg14Readout}'s: the first step end with some c above .2, the largest c then, ties to the lowest chunk index, horizon
 * {@link Kg14Params#T_END}.
 *
 * <p>Exact: for a field that was not trained ({@code base}, {@code start}) the picked chunk is the list's own chunk (the chunk whose order
 * is the list); for a trained field ({@code learn}) the picked chunk carries the list's committed identity ({@link SearchLearner#tags()}),
 * the identity the teacher gave it in training. A miss is classed by the item set of the identity the picked chunk stands for: the list's
 * set plus one item ({@link Miss#SUPER1}), plus two or more, a proper subset, the same items in another order, any other set, or no pick.
 *
 * <p>The trained arm is {@code resetfastwm} of {@link Kg14CapabilityCalibrated} (identity reset, fast commit A = 1000, eligibility read
 * from working memory, instar eq 12 at alpha 1.0, calibrated start per chunk, horizon 300, plateau of 3 unchanged checkpoints, at most 100
 * passes) with one difference declared in the README: the masking pool is the printed one at every field size, where the RDR-099 harness
 * holds {@link Kg14Selection#sizeNormalized()} (the printed rule bit for bit at 205 chunks, the CF-N lesion above it).
 */
public final class Kg14ScaleLearned {

    static final double DT = Kg14Capability.DT;
    static final int[] SIZES = {6, 7, 8, 9};
    static final int[] SEEDS = {5, 6, 7, 8, 9};
    static final int[] CONTINUITY_SEEDS = {0, 1, 2, 3, 4};
    static final int SAMPLE4 = 500;
    static final int BATCH = 512; // engineering: members per batched readout, bounds memory at 3,609 chunks
    static final float ALPHA = 1.0f; // engineering: RDR-099 departure, 1,000 times the printed rate
    static final float FAST = 1000f; // engineering: RDR-099 fast-commit gain A
    static final double HORIZON = 300; // engineering: RDR-099 trial horizon
    static final int QUIET = 3, MAX_PASSES = 100; // RDR-099 plateau rule
    static final double BAR_LOWER = 0.95;
    static final int[][] PREFIXES = {{0}, {0, 1}, {0, 1, 2}, {0, 1, 2, 3}};

    static final Kg14Selection PRINTED = Kg14Selection.PRINTED;
    static final Kg14Selection SN = Kg14Selection.sizeNormalized();

    private Kg14ScaleLearned() {}

    // ------------------------------------------------------------------------------------------ test set

    /** A scored list: its own chunk index in the structured field's enumeration, its length, and whether it is in the test set and/or a prefix. */
    record Member(int chunk, int length, boolean inSet, boolean prefix) {}

    /** The chunk whose order is {@code list}, or -1. */
    static int chunkOf(Kg14Description d, int[] list) {
        for (int j = 0; j < d.chunkCount(); j++) {
            if (Arrays.equals(d.orders()[j], list)) {
                return j;
            }
        }
        return -1;
    }

    /** The chunk index of each prefix list, in {@link #PREFIXES} order. */
    static int[] prefixChunks(Kg14Description st) {
        return Arrays.stream(PREFIXES).mapToInt(p -> chunkOf(st, p)).toArray();
    }

    /** The sample's stream: depends on the field size and the draw only, so every arm meets the same lists. */
    static long sampleSeed(int n, int seed) {
        return 800_000L + 1_000_003L * n + seed; // engineering: any fixed stream; lamina-8t0
    }

    /**
     * The test set of the field {@code st} over {@code n} items at draw {@code seed}. Chunks are enumerated by size, so lists of length 1 to 3
     * are the leading block and length 4 the trailing one. {@code prefixOnly}: the four prefix lists alone (the continuity draws, seeds 0 to 4).
     */
    static List<Member> members(Kg14Description st, int n, int seed, boolean prefixOnly) {
        int nc = st.chunkCount();
        int first4 = 0;
        while (first4 < nc && st.chunkSize(first4) < Kg14Params.MAX_LIST) {
            first4++;
        }
        int[] pre = prefixChunks(st);
        List<Member> out = new ArrayList<>();
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        if (!prefixOnly) {
            for (int j = 0; j < first4; j++) {
                out.add(new Member(j, st.chunkSize(j), true, contains(pre, j)));
                seen.add(j);
            }
            int k = nc - first4, take = Math.min(SAMPLE4, k);
            int[] idx = new int[k];
            for (int q = 0; q < k; q++) {
                idx[q] = first4 + q;
            }
            SplittableRandom rng = new SplittableRandom(sampleSeed(n, seed));
            for (int q = 0; q < take; q++) { // partial Fisher-Yates: a uniform sample without replacement
                int r = q + rng.nextInt(k - q);
                int t = idx[q];
                idx[q] = idx[r];
                idx[r] = t;
                out.add(new Member(idx[q], Kg14Params.MAX_LIST, true, contains(pre, idx[q])));
                seen.add(idx[q]);
            }
        }
        for (int p : pre) {
            if (p >= 0 && seen.add(p)) {
                out.add(new Member(p, st.chunkSize(p), false, true));
            }
        }
        return out;
    }

    private static boolean contains(int[] a, int v) {
        for (int x : a) {
            if (x == v) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------ miss classes

    enum Miss { EXACT, SUPER1, SUPER2PLUS, SUBSET, SAME_SET, OTHER, NO_PICK }

    /** The class of a pick: the item set of the identity the pick stands for against the presented list's set. */
    static Miss classify(int[] list, int[] identity) {
        if (identity == null) {
            return Miss.NO_PICK;
        }
        if (Arrays.equals(list, identity)) {
            return Miss.EXACT;
        }
        int[] a = list.clone(), b = identity.clone();
        Arrays.sort(a);
        Arrays.sort(b);
        if (Arrays.equals(a, b)) {
            return Miss.SAME_SET;
        }
        boolean aInB = contained(a, b), bInA = contained(b, a);
        if (aInB) {
            return b.length == a.length + 1 ? Miss.SUPER1 : Miss.SUPER2PLUS;
        }
        return bInA ? Miss.SUBSET : Miss.OTHER;
    }

    private static boolean contained(int[] small, int[] big) {
        for (int x : small) {
            if (Arrays.binarySearch(big, x) < 0) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------ scoring

    record Trial(String arm, int n, int seed, int chunk, int[] list, boolean inSet, boolean prefix, int winner, int identity, Miss miss, int step) {
        boolean exact() { return miss == Miss.EXACT; }

        static String header() { return "arm\tn\tseed\tchunk\tlist\tlength\tin_set\tprefix\twinner\tidentity\tpick_list\texact\tclass\tstep\tt"; }

        String line(Kg14Description st) {
            int[] pick = identity >= 0 ? st.orders()[identity] : new int[0];
            return String.join("\t", arm, "" + n, "" + seed, "" + chunk, join(list), "" + list.length, inSet ? "1" : "0", prefix ? "1" : "0", "" + winner, "" + identity, join(pick),
                               exact() ? "1" : "0", miss.name(), "" + step, String.format(Locale.ROOT, "%.4f", step * DT));
        }
    }

    static String join(int[] a) {
        return Arrays.stream(a).mapToObj(Integer::toString).collect(Collectors.joining(" "));
    }

    /**
     * Present each member's list to {@code frozen} and read the pick. {@code tag}: the committed identity per chunk of a trained field, or null
     * for a field whose chunk j stands for list j.
     */
    static List<Trial> score(String arm, Kg14Description frozen, Kg14Selection sel, int[] tag, Kg14Description st, int n, int seed, List<Member> ms) {
        int m = ms.size();
        int batch = Math.min(BATCH, m);
        Kg14Circuit circuit = new Kg14Circuit(frozen, batch, sel);
        List<Trial> out = new ArrayList<>(m);
        for (int from = 0; from < m; from += batch) {
            int to = Math.min(m, from + batch);
            int[][] lists = new int[to - from][];
            for (int b = from; b < to; b++) {
                lists[b - from] = st.orders()[ms.get(b).chunk()];
            }
            Kg14Readout.Pick[] picks = Kg14Readout.select(circuit, lists, DT);
            for (int b = from; b < to; b++) {
                Member mb = ms.get(b);
                int w = picks[b - from].winner();
                int id = w < 0 ? -1 : tag == null ? w : tag[w];
                Miss miss = w < 0 ? Miss.NO_PICK : id < 0 ? Miss.OTHER : classify(lists[b - from], st.orders()[id]);
                out.add(new Trial(arm, n, seed, mb.chunk(), lists[b - from], mb.inSet(), mb.prefix(), w, id, miss, picks[b - from].step()));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------ training

    /** One pass's counts. */
    record Pass(int pass, int resets, int trialsReset, int noWinner, int committed, long steps, long millis, int churn) {}

    record Trained(Kg14Description frozen, int[] tag, int passes, boolean settled, List<Pass> log, long millis) {}

    /** The clean winner of every list of {@code d}, in batches. */
    static int[] assignment(Kg14Description d, Kg14Selection sel) {
        int nc = d.chunkCount(), batch = Math.min(BATCH, nc);
        Kg14Circuit circuit = new Kg14Circuit(d, batch, sel);
        int[] w = new int[nc];
        for (int from = 0; from < nc; from += batch) {
            int to = Math.min(nc, from + batch);
            Kg14Readout.Pick[] picks = Kg14Readout.select(circuit, Arrays.copyOfRange(d.orders(), from, to), DT);
            for (int b = from; b < to; b++) {
                w[b] = picks[b - from].winner();
            }
        }
        return w;
    }

    /** {@link SearchLearner} as {@code resetfastwm} builds it, with the masking pool {@code sel}. */
    static SearchLearner learner(Kg14Description start, Kg14Selection sel) {
        return new SearchLearner(start, Precision.COMPENSATED, DT, ALPHA, sel, MatchParams.kg14(1f, MatchKind.IDENTITY), HORIZON, new CommitParams(1f, 0f, FAST), true, null,
                                 new WmEligibility(start));
    }

    interface PassSink {
        void pass(Pass p);

        /** After each pass, the field and tags as they stand: a run that is stopped keeps its last pass. */
        default void snapshot(Kg14Description frozen, int[] tag) {}
    }

    /** Train from the calibrated start of {@code st} at draw {@code seed}, to the plateau rule or {@code maxPasses}. */
    static Trained train(Kg14Description st, int seed, Kg14Selection sel, int maxPasses, PassSink sink) {
        return train(st, seed, sel, maxPasses, sink, () -> false);
    }

    /** As above; {@code stop} is asked at the end of each pass and ends the run there, not settled. */
    static Trained train(Kg14Description st, int seed, Kg14Selection sel, int maxPasses, PassSink sink, java.util.function.BooleanSupplier stop) {
        long t0 = System.nanoTime();
        Kg14Description start = Kg14CapabilityLearned.calibratedField(st, seed);
        int nc = start.chunkCount();
        SearchLearner learner = learner(start, sel);
        int[] prev = assignment(learner.frozenDescription(), sel);
        List<Pass> log = new ArrayList<>();
        int still = 0;
        boolean settled = false;
        for (int p = 1; p <= maxPasses && !settled; p++) {
            long tp = System.nanoTime();
            int resets = 0, trialsReset = 0, none = 0;
            long steps = 0;
            for (int t = 0; t < nc; t++) {
                var tr = learner.present((p - 1) * nc + t + 1);
                resets += tr.shut();
                trialsReset += tr.shut() > 0 ? 1 : 0;
                none += tr.winner() < 0 ? 1 : 0;
                steps += tr.end();
            }
            int[] now = assignment(learner.frozenDescription(), sel);
            int churn = Kg14CapabilityLearned.churn(prev, now);
            Pass row = new Pass(p, resets, trialsReset, none, learner.tags().committed(), steps, (System.nanoTime() - tp) / 1_000_000, churn);
            log.add(row);
            sink.pass(row);
            still = churn == 0 ? still + 1 : 0;
            settled = still >= QUIET;
            prev = now;
            int[] tagNow = new int[nc];
            for (int j = 0; j < nc; j++) {
                tagNow[j] = learner.tags().tag(j);
            }
            sink.snapshot(learner.frozenDescription(), tagNow);
            if (!settled && stop.getAsBoolean()) {
                break;
            }
        }
        int[] tag = new int[nc];
        for (int j = 0; j < nc; j++) {
            tag[j] = learner.tags().tag(j);
        }
        return new Trained(learner.frozenDescription(), tag, log.size(), settled, log, (System.nanoTime() - t0) / 1_000_000);
    }

    static String passLine(int n, int seed, Pass p) {
        return String.format(Locale.ROOT, "n %d seed %d pass %d: resets %d in %d trials, no winner %d, committed %d, steps %d, churn %d, %.1f s", n, seed, p.pass(), p.resets(), p.trialsReset(),
                             p.noWinner(), p.committed(), p.steps(), p.churn(), p.millis() / 1000.0);
    }

    // ------------------------------------------------------------------------------------------ tallies and tables

    record Cell(int exact, int total, int[] byClass) {
        Interval exactCi() { return Kg14CapabilityStates.wilson(exact, total); }

        Interval missCi() { return Kg14CapabilityStates.wilson(total - exact, total); }
    }

    /** PASS at a Wilson lower bound of at least .95 on the exact rate; with no miss and too few lists to reach it, UNDERPOWERED; else FAIL. */
    static String verdict(int exact, int total) {
        if (total == 0) {
            return "none";
        }
        Interval i = Kg14CapabilityStates.wilson(exact, total);
        if (i.lo() >= BAR_LOWER) {
            return "PASS";
        }
        return exact == total ? "no miss, underpowered (all exact gives lower " + String.format(Locale.ROOT, "%.3f", Kg14CapabilityStates.wilson(total, total).lo()) + ")" : "FAIL";
    }

    static Cell tally(List<String[]> rows) {
        int[] by = new int[Miss.values().length];
        int exact = 0;
        for (String[] r : rows) {
            by[Miss.valueOf(r[12]).ordinal()]++;
            exact += r[11].equals("1") ? 1 : 0;
        }
        return new Cell(exact, rows.size(), by);
    }

    static String ci(Interval i) {
        return String.format(Locale.ROOT, "[%.4f, %.4f]", i.lo(), i.hi());
    }

    static String cellRow(String label, Cell c) {
        int miss = c.total() - c.exact();
        int other = miss - c.byClass()[Miss.SUPER1.ordinal()];
        return String.format(Locale.ROOT, "| %s | %d | %d | %d | %.4f %s | %d | %d | %s |", label, c.total(), c.exact(), miss, miss / (double) Math.max(1, c.total()), ci(c.missCi()),
                             c.byClass()[Miss.SUPER1.ordinal()], other, verdict(c.exact(), c.total()));
    }

    static final String TABLE_HEAD = "| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |\n|---|---|---|---|---|---|---|---|\n";

    /** All records of arm {@code arm} in {@code dir} (files {@code trials-<arm>-n<N>.tsv}), as rows. */
    static List<String[]> read(Path dir, String arm) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (var files = Files.list(dir)) {
            for (Path f : files.filter(p -> p.getFileName().toString().startsWith("trials-" + arm + "-n")).sorted().toList()) {
                for (String line : Files.readAllLines(f)) {
                    if (!line.isEmpty() && !line.startsWith("arm\t")) {
                        rows.add(line.split("\t", -1));
                    }
                }
            }
        }
        return rows;
    }

    /** The per-length, per-n tables of one arm, from its trial records; and the continuity row. */
    static String table(Path dir, String arm, String title) throws IOException {
        List<String[]> rows = read(dir, arm);
        StringBuilder b = new StringBuilder("### " + title + "\n\n");
        if (rows.stream().anyMatch(r -> r[6].equals("1"))) {
            b.append(TABLE_HEAD);
        }
        Map<Integer, List<String[]>> byN = rows.stream().filter(r -> r[6].equals("1")).collect(Collectors.groupingBy(r -> Integer.parseInt(r[1]), TreeMap::new, Collectors.toList()));
        for (var e : byN.entrySet()) {
            int n = e.getKey();
            for (int len = 1; len <= Kg14Params.MAX_LIST; len++) {
                final int l = len;
                var sub = e.getValue().stream().filter(r -> Integer.parseInt(r[5]) == l).toList();
                if (!sub.isEmpty()) {
                    b.append(cellRow("n " + n + ", length " + len, tally(sub))).append('\n');
                }
            }
            b.append(cellRow("n " + n + ", all scored lists", tally(e.getValue()))).append('\n');
        }
        Map<Integer, List<String[]>> pre = rows.stream().filter(r -> r[7].equals("1")).collect(Collectors.groupingBy(r -> Integer.parseInt(r[1]), TreeMap::new, Collectors.toList()));
        if (!pre.isEmpty()) {
            b.append("\nPrefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (continuity row), seeds as scored:\n\n").append(TABLE_HEAD);
            List<String[]> all = new ArrayList<>();
            for (var e : pre.entrySet()) {
                b.append(cellRow("n " + e.getKey() + ", prefixes", tally(e.getValue()))).append('\n');
                all.addAll(e.getValue());
            }
            b.append(cellRow("n 6 to 9, all prefixes", tally(all))).append('\n');
        }
        if (rows.stream().anyMatch(r -> r[6].equals("1"))) {
            b.append("\nPer draw, exact over lists by length (misses are not spread evenly over draws):\n\n| n, seed | length 1 | length 2 | length 3 | length 4 |\n|---|---|---|---|---|\n");
            Map<String, List<String[]>> byDraw = rows.stream().filter(r -> r[6].equals("1")).collect(Collectors.groupingBy(r -> r[1] + ", seed " + r[2], TreeMap::new, Collectors.toList()));
            for (var e : byDraw.entrySet()) {
                b.append("| ").append(e.getKey());
                for (int len = 1; len <= Kg14Params.MAX_LIST; len++) {
                    final int l = len;
                    var sub = e.getValue().stream().filter(r -> Integer.parseInt(r[5]) == l).toList();
                    b.append(" | ").append(sub.stream().filter(r -> r[11].equals("1")).count()).append('/').append(sub.size());
                }
                b.append(" |\n");
            }
        }
        b.append("\nMiss classes, all scored lists (count): ");
        Cell all = tally(rows.stream().filter(r -> r[6].equals("1")).toList());
        for (Miss m : Miss.values()) {
            if (m != Miss.EXACT) {
                b.append(m.name().toLowerCase(Locale.ROOT)).append(' ').append(all.byClass()[m.ordinal()]).append("; ");
            }
        }
        return b.append("\n\n").toString();
    }

    // ------------------------------------------------------------------------------------------ drivers

    private static final Object LOCK = new Object();

    static void append(Path file, List<String> lines) {
        synchronized (LOCK) {
            try {
                if (!Files.exists(file)) {
                    Files.writeString(file, Trial.header() + "\n");
                }
                Files.write(file, lines, StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    static void record(Path out, String arm, int n, List<Trial> trials, Kg14Description st) {
        append(out.resolve("trials-" + arm + "-n" + n + ".tsv"), trials.stream().map(t -> t.line(st)).toList());
        long exact = trials.stream().filter(t -> t.inSet() && t.exact()).count(), set = trials.stream().filter(Trial::inSet).count();
        System.out.printf(Locale.ROOT, "%s n %d seed %d: scored lists exact %d of %d; prefixes exact %d of %d%n", arm, n, trials.get(0).seed(), exact, set,
                          trials.stream().filter(t -> t.prefix() && t.exact()).count(), trials.stream().filter(Trial::prefix).count());
        System.out.flush();
    }

    /** The untrained arms: structured field (base, base-sn), the calibrated start (start), then the continuity draws, all four sizes. */
    static void baseline(Path out, int[] sizes, int[] seeds, int threads) throws IOException, InterruptedException, ExecutionException {
        Files.createDirectories(out);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> fs = new ArrayList<>();
            for (int n : sizes) {
                for (int seed : seeds) {
                    fs.add(pool.submit(() -> {
                        Kg14Description st = Kg14Fixture.field(seed, n);
                        List<Member> ms = members(st, n, seed, false);
                        record(out, "base", n, score("base", st, PRINTED, null, st, n, seed, ms), st);
                        record(out, "base-sn", n, score("base-sn", st, SN, null, st, n, seed, ms), st);
                        Kg14Description start = Kg14CapabilityLearned.calibratedField(st, seed);
                        record(out, "start", n, score("start", start, PRINTED, null, st, n, seed, ms), st);
                    }));
                }
                for (int seed : CONTINUITY_SEEDS) {
                    fs.add(pool.submit(() -> {
                        Kg14Description st = Kg14Fixture.field(seed, n);
                        List<Member> ms = members(st, n, seed, true);
                        record(out, "base-c", n, score("base-c", st, PRINTED, null, st, n, seed, ms), st);
                        record(out, "base-sn-c", n, score("base-sn-c", st, SN, null, st, n, seed, ms), st);
                    }));
                }
            }
            for (Future<?> f : fs) {
                f.get();
            }
        } finally {
            pool.shutdownNow();
        }
    }

    static void save(Path file, Trained t) throws IOException {
        try (var o = new DataOutputStream(Files.newOutputStream(file))) {
            o.writeInt(t.frozen().items());
            o.writeInt(t.frozen().chunkCount());
            for (float v : t.frozen().w()) {
                o.writeFloat(v);
            }
            for (int v : t.tag()) {
                o.writeInt(v);
            }
        }
    }

    /** The trained arm at field size {@code n}: each draw in its own thread, trained then scored, files written as each ends. */
    static void learn(Path out, int n, int[] seeds, int maxPasses) throws IOException, InterruptedException, ExecutionException {
        Files.createDirectories(out);
        ExecutorService pool = Executors.newFixedThreadPool(seeds.length);
        try {
            List<Future<?>> fs = new ArrayList<>();
            for (int seed : seeds) {
                fs.add(pool.submit(() -> {
                    Kg14Description st = Kg14Fixture.field(seed, n);
                    Path log = out.resolve("train-n" + n + "-seed" + seed + ".log");
                    Path stopFile = out.resolve("STOP-n" + n);
                    Trained t = train(st, seed, PRINTED, maxPasses, new PassSink() {
                        @Override
                        public void pass(Pass p) {
                            String line = passLine(n, seed, p);
                            System.out.println(line);
                            System.out.flush();
                            try {
                                Files.writeString(log, line + "\n", java.nio.file.StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                            } catch (IOException e) {
                                throw new UncheckedIOException(e);
                            }
                        }

                        @Override
                        public void snapshot(Kg14Description frozen, int[] tag) {
                            try {
                                save(out.resolve("learned-n" + n + "-seed" + seed + ".bin"), new Trained(frozen, tag, 0, false, List.of(), 0));
                            } catch (IOException e) {
                                throw new UncheckedIOException(e);
                            }
                        }
                    }, () -> Files.exists(stopFile));
                    try {
                        save(out.resolve("learned-n" + n + "-seed" + seed + ".bin"), t);
                        Files.writeString(log, String.format(Locale.ROOT, "n %d seed %d: %d passes, %s, %.0f s%n", n, seed, t.passes(), t.settled() ? "settled" : "ran to the pass limit", t.millis() / 1000.0),
                                          StandardOpenOption.APPEND);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                    List<Member> ms = members(st, n, seed, false);
                    record(out, "learn", n, score("learn", t.frozen(), PRINTED, t.tag(), st, n, seed, ms), st);
                    record(out, "learn-sn", n, score("learn-sn", t.frozen(), SN, t.tag(), st, n, seed, ms), st);
                }));
            }
            for (Future<?> f : fs) {
                f.get();
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * The cost pilot: per field size, the learner's time per step and steps per trial over the first {@code trials} trials of pass 1, the time of
     * one batched readout of {@link #BATCH} lists (the checkpoint assignment is chunks/BATCH of them), and one draw's baseline scoring.
     */
    static String pilot(int[] sizes, int trials) {
        StringBuilder b = new StringBuilder();
        for (int n : sizes) {
            Kg14Description st = Kg14Fixture.field(5, n);
            Kg14Description start = Kg14CapabilityLearned.calibratedField(st, 5);
            int nc = start.chunkCount();
            SearchLearner l = learner(start, PRINTED);
            l.present(1); // warm-up, not counted
            long t0 = System.nanoTime(), steps = 0;
            int resets = 0;
            for (int t = 1; t <= trials; t++) {
                var tr = l.present(t + 1);
                steps += tr.end();
                resets += tr.shut();
            }
            double secs = (System.nanoTime() - t0) / 1e9;
            long a0 = System.nanoTime();
            Kg14Circuit c = new Kg14Circuit(start, Math.min(BATCH, nc), PRINTED);
            Kg14Readout.select(c, Arrays.copyOfRange(start.orders(), 0, Math.min(BATCH, nc)), DT);
            double batchSecs = (System.nanoTime() - a0) / 1e9;
            List<Member> ms = members(st, n, 5, false);
            long s0 = System.nanoTime();
            score("pilot", st, PRINTED, null, st, n, 5, ms);
            double scoreSecs = (System.nanoTime() - s0) / 1e9;
            b.append(String.format(Locale.ROOT, "n %d (%d chunks): %d trials of pass 1 in %.1f s = %.2f s/trial, %.0f steps/trial, %.1f us/step, resets %d; one readout batch of %d lists %.1f s "
                                                + "(assignment checkpoint ~ %.0f s); baseline scoring of one draw (%d members) %.1f s%n",
                                   n, nc, trials, secs, secs / trials, steps / (double) trials, secs * 1e6 / steps, resets, Math.min(BATCH, nc), batchSecs, batchSecs * Math.ceil(nc / (double) BATCH),
                                   ms.size(), scoreSecs));
            System.out.print(b.substring(b.lastIndexOf("n " + n + " (")));
            System.out.flush();
        }
        return b.toString();
    }

    /** {@code baseline <out> [threads]}, {@code learn <out> <n> <seed,...>}, {@code report <out>}, {@code pilot <trials> <n,...>}, {@code pilot-train <out> <n> <seed>}. */
    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "baseline" -> baseline(Path.of(args[1]), SIZES, SEEDS, args.length > 2 ? Integer.parseInt(args[2]) : 8);
            case "learn" -> learn(Path.of(args[1]), Integer.parseInt(args[2]), Arrays.stream(args[3].split(",")).mapToInt(Integer::parseInt).toArray(), args.length > 4 ? Integer.parseInt(args[4]) : MAX_PASSES);
            case "pilot" -> pilot(Arrays.stream(args[2].split(",")).mapToInt(Integer::parseInt).toArray(), Integer.parseInt(args[1]));
            case "pilot-train" -> {
                // a full training at a small size, to check the harness against RDR-099 (n = 5 is the printed rule bit for bit) and to count passes
                int n = Integer.parseInt(args[2]), seed = Integer.parseInt(args[3]);
                Path out = Path.of(args[1]);
                Files.createDirectories(out);
                Kg14Description st = Kg14Fixture.field(seed, n);
                Trained t = train(st, seed, PRINTED, MAX_PASSES, p -> System.out.println(passLine(n, seed, p)));
                List<Member> ms = members(st, n, seed, false);
                List<Trial> tr = score("learn", t.frozen(), PRINTED, t.tag(), st, n, seed, ms);
                record(out, "learn", n, tr, st);
                System.out.printf(Locale.ROOT, "n %d seed %d: %d passes, %s, %.0f s%n", n, seed, t.passes(), t.settled() ? "settled" : "pass limit", t.millis() / 1000.0);
            }
            case "report" -> {
                Path dir = Path.of(args[1]);
                StringBuilder b = new StringBuilder();
                Map<String, String> titles = new java.util.LinkedHashMap<>();
                titles.put("base", "base: the structured field (the lamina-8jf field), printed pool, no learning");
                titles.put("start", "start: the calibrated start (KG14 eq 8, per chunk), printed pool, no learning");
                titles.put("learn", "learn: resetfastwm trained at the field size, printed pool, frozen weights");
                titles.put("base-sn", "reference base-sn: the structured field read through the pool held at 205 chunks (CF-N), diagnostic");
                titles.put("learn-sn", "reference learn-sn: the trained weights read through the pool held at 205 chunks, diagnostic");
                titles.put("base-c", "continuity base-c: the lamina-8jf hold-out's own draws (seeds 0 to 4), four prefix lists");
                titles.put("base-sn-c", "continuity base-sn-c: the same under the pool held at 205 chunks");
                for (var e : titles.entrySet()) {
                    if (!read(dir, e.getKey()).isEmpty()) {
                        b.append(table(dir, e.getKey(), e.getValue()));
                    }
                }
                Files.writeString(dir.resolve("tables.md"), b.toString());
                System.out.print(b);
            }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }
}
