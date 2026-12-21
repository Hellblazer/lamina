// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.ResonantList;
import com.hellblazer.lamina.cortical.listparse.spike.ModulatoryStoreSpike;
import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.TestStats;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;

import static com.hellblazer.lamina.cortical.kg14.ResonantListStudy.Fate;
import static com.hellblazer.lamina.cortical.kg14.ResonantListStudy.Measure;

/**
 * The runs of RDR-103 (lamina-uii.1.4.8): offcheck, b2, calibrate, bar (arms a1 and a2), probe-grid and probe, as {@code docs/list-resonance/run.sh} starts
 * them through {@link ResonantListStudy#main}. Each mode writes its controls before any outcome and refuses to read an outcome when a control fails or a
 * record or a calibrated value is missing: it throws {@link ControlFailure}, which {@code main} turns into a nonzero exit with the outcome T0 (README,
 * "Outcomes of (c)"): the harness is fixed and the run repeated, the model is not changed.
 *
 * <p>The calibrated values are inputs, not defaults: g_X ({@code -Dresonance.gx}), and for the scored probe d_in and d_late ({@code -Dresonance.din},
 * {@code -Dresonance.dlate}, a delay of the grid or {@code none}). Phase 3 chooses them by the declared rules and writes them into the README; no value is
 * carried here.
 *
 * <p>A record is {@code <out>/config.txt} (the parameters of the run), {@code <out>/draws.tsv} (a header and a row per draw, appended in seed order; a
 * rerun with the same directory keeps the rows it has and refuses a directory whose config or header differs) and {@code <out>/study.log}.
 */
final class ResonantListModes {

    private ResonantListModes() {}

    /** A control failed, or a record or a calibrated value the mode needs is missing: outcome T0, nothing is read. */
    static class ControlFailure extends RuntimeException {
        ControlFailure(String m) { super(m); }
    }

    static final float X_RULE = .0845f; // engineering: spike D's amplitude-matching rule (mean sum x over mean sum X), the unit of the g_X sweep (README, "g_X sweep")
    static final double[] SWEEP = {1. / 64, 1. / 32, 1. / 16, 1. / 8, 1. / 4, 1. / 2, 1, 2, 4, 8}; // the declared multiples of X_RULE
    static final double[] GRID = {0, .5, 1, 2, 4, 8, 16, 32}; // README "Criterion (c), delay grid"
    static final int[] CALIBRATION_SEEDS = {11, 12, 13, 14, 15, 16, 17, 18};
    static final int[] HELD_OUT_SEEDS = {100, 101, 102}; // README "g_X held-out check": seeds 100 and on, 3 draws
    static final double PRESENT_BAR = .90; // README "Criterion (c), present"
    /** The scoring a record was made under: a record of another build is not resumed (the config names it). lamina-tud-2: closure by rate bound, outcomes v3. lamina-tud-3: the three reported-only controls of lamina-c5b and the read-back split in the per-pair record. */
    static final String SCORING = "scoring lamina-tud-3";
    static final double GRID_IN = .95, GRID_LATE = .05; // README "d_in", "d_late"
    static final int PAIRS = 5; // prefix pairs per draw
    /** README "List streams" (lamina-usq): the b1 store settles rows at RDR-102's step, dt 5e-5, so (b)'s tap difference carries no step-size difference. */
    static final int B1_STEPS = ListRecallStudy.STORE_STEPS;

    /** Seeds 11 to 18 and the held-out seeds draw run 3's unhashed stream, the stream of the records the RDR cites (README, lamina-usq). */
    static int[][] calibrationLists(int n, int k, int seed) {
        return ResonantListStudy.listsOfRun3(n, k, seed);
    }

    /** "N lists, D distinct ordered, S distinct item sets": every rate on seeds 11 to 18 is reported beside it, because adjacent seeds repeat lists in this stream. */
    static String distinct(List<int[][]> draws) {
        java.util.Set<String> ordered = new java.util.HashSet<>(), sets = new java.util.HashSet<>();
        int total = 0;
        for (int[][] d : draws) {
            for (int[] l : d) {
                total++;
                ordered.add(Arrays.toString(l));
                int[] sorted = l.clone();
                Arrays.sort(sorted);
                sets.add(Arrays.toString(sorted));
            }
        }
        return String.format(Locale.ROOT, "%d lists, %d distinct ordered, %d distinct item sets", total, ordered.size(), sets.size());
    }

    /** The b1 store's step belongs to the record: it is in the config of every run that makes rows. */
    static String b1Config(int b1Spu) {
        return "b1spu " + b1Spu;
    }

    static final ResonantList.Options G = new ResonantList.Options(true, Kg14Gates.ON, true);
    /** C1: z_J held at 1 (lambda = mu = 0 for z_J); Z^X and eq 7's Z stay on (README "Criterion (c), conditions"). */
    static final ResonantList.Options C1 = new ResonantList.Options(true, Kg14Gates.of(Kg14Params.EPS, 0f, 0f), true);
    static final ResonantList.Options C1_GATES_OFF = new ResonantList.Options(true, Kg14Gates.OFF, true);

    // ------------------------------------------------------------------ the record of a run

    /** The rows of a run's draws.tsv by seed, with the config and header that must match on a rerun. */
    static final class DrawLog {
        private final Path tsv;
        private final Map<Integer, String> rows = new TreeMap<>();

        DrawLog(Path out, String config, String header) throws IOException {
            Files.createDirectories(out);
            Path cfg = out.resolve("config.txt");
            tsv = out.resolve("draws.tsv");
            if (Files.exists(cfg) && !Files.readString(cfg).equals(config + "\n")) {
                throw new ControlFailure("the record in " + out + " was made with other parameters: " + Files.readString(cfg).trim() + " against " + config);
            }
            Files.writeString(cfg, config + "\n");
            if (Files.exists(tsv)) {
                List<String> lines = Files.readAllLines(tsv);
                if (lines.isEmpty() || !lines.get(0).equals(header)) {
                    throw new ControlFailure("the header of " + tsv + " differs from this run's");
                }
                for (String line : lines.subList(1, lines.size())) {
                    rows.put(Integer.parseInt(line.substring(0, line.indexOf('\t'))), line);
                }
            } else {
                Files.writeString(tsv, header + "\n");
            }
        }

        boolean has(int seed) { return rows.containsKey(seed); }

        void append(int seed, String row) throws IOException {
            if (row.indexOf('\n') >= 0) {
                throw new IllegalArgumentException("a row is one line");
            }
            rows.put(seed, row);
            Files.writeString(tsv, row + "\n", StandardOpenOption.APPEND);
        }

        /** The rows of seeds below {@code toSeed}, in seed order: a block's look reads the rows up to its own block, never the later blocks of a record a rerun finds. */
        List<String[]> table(int toSeed) {
            List<String[]> out = new ArrayList<>();
            for (var e : rows.entrySet()) {
                if (e.getKey() < toSeed) {
                    out.add(e.getValue().split("\t", -1));
                }
            }
            return out;
        }

        /** Every row so far, in seed order, split into columns. */
        List<String[]> table() {
            List<String[]> out = new ArrayList<>();
            for (String r : rows.values()) {
                out.add(r.split("\t", -1));
            }
            return out;
        }
    }

    static void note(Path out, String text) throws IOException {
        Files.writeString(out.resolve("study.log"), text + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** The first block's wall time, which RDR-103 line 890 asks host.txt to carry. */
    static void firstBlock(Path out, double seconds) throws IOException {
        Files.writeString(out.resolve("host.txt"), String.format(Locale.ROOT, "first block %.1f s%n", seconds), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    static void requireRecord(Path file, String what) {
        if (!Files.isRegularFile(file)) {
            throw new ControlFailure("missing record " + file + " (" + what + "): the harness refuses, it does not guess");
        }
    }

    // ------------------------------------------------------------------ blocks and the stopping rule

    /** What a look at a block says: the decision and the line for study.log. */
    record Look(ListRecallStudy.Decision decision, String text) {}

    interface Judge {
        Look judge(List<String[]> rows, int block) throws Exception;
    }

    /**
     * Blocks of {@code draws} draws (seeds {@code seed0 + index}), each trained and scored in parallel and appended in seed order, until the judge stops
     * the run or {@code blocks} blocks are done. A draw already in the record is not run again.
     */
    static ListRecallStudy.Decision blocks(Path out, DrawLog log, int draws, int blocks, int seed0, int threads, IntFunction<String> draw, Judge judge) throws Exception {
        var verdict = ListRecallStudy.Decision.CONTINUE;
        for (int block = 1; block <= blocks && verdict == ListRecallStudy.Decision.CONTINUE; block++) {
            long t0 = System.nanoTime();
            var pool = Executors.newFixedThreadPool(threads);
            try {
                List<Future<String>> fs = new ArrayList<>();
                int[] seeds = new int[draws];
                for (int q = 0; q < draws; q++) {
                    seeds[q] = SeedStreams.studyBlockSeed(seed0, block - 1, draws, q);
                    int seed = seeds[q];
                    fs.add(log.has(seed) ? null : pool.submit(() -> draw.apply(seed)));
                }
                for (int q = 0; q < draws; q++) {
                    if (fs.get(q) != null) {
                        log.append(seeds[q], fs.get(q).get());
                    }
                }
            } catch (java.util.concurrent.ExecutionException e) {
                if (e.getCause() instanceof ControlFailure cf) {
                    throw cf;
                }
                throw e;
            } finally {
                pool.shutdown();
            }
            if (block == 1) {
                firstBlock(out, (System.nanoTime() - t0) / 1e9);
            }
            Look look = judge.judge(log.table(SeedStreams.studyBlockSeed(seed0, block, draws, 0)), block);
            verdict = look.decision();
            note(out, look.text());
        }
        return verdict;
    }

    // ------------------------------------------------------------------ offcheck

    static final Path RUN3 = Path.of("docs/list-store-recall/run3/draws.tsv");

    /**
     * Criterion (a)'s control: the first 3 bar draws with every option off give rows equal to the first three of RDR-102's run 3 (seeds 100 to 102, run 3's
     * list stream, the default store, the field run by {@code ResonantList} with {@link ResonantList.Options#OPEN}). Throws {@link ControlFailure} on a mismatch
     * or a missing record, and writes {@code offcheck.txt} either way.
     */
    static void offcheck(Path out, Path run3, int n, int k, int threads, ListRecall r) throws Exception {
        requireRecord(run3, "RDR-102 run 3, the reference of criterion (a)'s control");
        Map<Integer, String> ref = new TreeMap<>();
        for (String line : Files.readAllLines(run3).subList(1, Files.readAllLines(run3).size())) {
            ref.put(Integer.parseInt(line.substring(0, line.indexOf('\t'))), line);
        }
        Files.createDirectories(out);
        var pool = Executors.newFixedThreadPool(threads);
        StringBuilder text = new StringBuilder();
        boolean same = true;
        try {
            List<Future<String>> fs = new ArrayList<>();
            for (int seed : HELD_OUT_SEEDS) { // seeds 100 to 102: the bar's first three
                fs.add(pool.submit(() -> barRow(seed, "off", n, k, r, 0f, B1_STEPS, false)));
            }
            for (int q = 0; q < HELD_OUT_SEEDS.length; q++) {
                int seed = HELD_OUT_SEEDS[q];
                String mine = fs.get(q).get(), theirs = ref.get(seed);
                boolean eq = mine.equals(theirs);
                same &= eq;
                text.append(String.format(Locale.ROOT, "seed %d: %s%n", seed, eq ? "equal" : "DIFFERENT\n  mine   " + mine + "\n  run 3  " + theirs));
            }
        } finally {
            pool.shutdown();
        }
        Files.writeString(out.resolve("offcheck.txt"), text.toString());
        if (!same) {
            throw new ControlFailure("offcheck: the first three draws with every option off differ from run 3 (see " + out.resolve("offcheck.txt") + "); a mismatch is a finding to root-cause");
        }
    }

    // ------------------------------------------------------------------ the bar, criterion (a)

    static final String BAR_HEADER = "seed\tlists\tpasses\tsettled\tcommitted_chunks\trecognized\texact\texact_held\tzero_cues_performing\tunlearned_performing\tmisses";
    static final String BAR_EXTRA = "\tb1_passes_max\tb1_rows_unsettled\tb1_offlist_over\tb1_gradient_failed_lists\tb1_diff_abs\tb1_diff_rel\tb1_top_ratio"
                                    + "\tb1c_rows\tb1c_no_y\tb1c_y_unchanged\tb1c_changed\tb1c_max_dy\tb1c_max_tap_change\tb1c_max_row_diff";
    /** The b1 columns of a row of an arm that makes no b1 rows: not applicable, which is not zero. */
    static final String B1_NA = "\tNA\tNA\tNA\tNA\tNA\tNA\tNA\tNA\tNA\tNA\tNA\tNA\tNA\tNA";

    /** The b1 store of a draw (README "Store, reading b1"): the log of its rows, and the store. */
    static ListStore b1Store(ListRecallStudy.Trained t, ListRecall r, float gx, int b1Spu, List<ListStore.ResonantRow> log) {
        var s = new ListStore(t.items(), ListParseParams.published());
        log.addAll(s.learnResonantDraw(new ResonantList(r, gx, G), t.frozen(), t.lists(), t.committed(), ListRecallStudy::window, b1Spu,
                                       ListRecallStudy.TD_PASSES, ListRecallStudy.TD_TOLERANCE));
        return s;
    }

    /**
     * The b1 control of RDR-103 (lamina-tud): what the read-back does to the b1 store. For every committed chunk of every list, on the finished b1 store's rows
     * (every row in place, the chunk's own included), the list is presented once with the read-back on and once with it forced to zero ({@code off}), the same
     * lists, order and steps: the largest change of Y over the window and the items, and of the tap that results. The matched store is learned the same way as b1
     * with the read-back forced to zero throughout; a row is changed when it is not bit-identical to the matched store's. A row is counted once: row changed
     * first, else Y delivered (some change of Y) with the row unchanged, else no Y delivered.
     */
    record B1Control(int rows, int noY, int yUnchanged, int changed, double maxDy, double maxTapChange, double maxRowDiff) {
        String columns() {
            return String.format(Locale.ROOT, "\t%d\t%d\t%d\t%d\t%.6e\t%.6e\t%.6e", rows, noY, yUnchanged, changed, maxDy, maxTapChange, maxRowDiff);
        }
    }

    /** What the removal of the read-back did to a row of the b1 store. */
    enum B1Class { CHANGED, Y_UNCHANGED, NO_Y }

    /**
     * A row is counted once: changed (not bit-identical to the matched store's row, whatever the size of the difference) first; else Y delivered (some change of
     * Y, in double) with the row unchanged; else no Y delivered.
     */
    static B1Class classify(boolean changed, double dy) {
        return changed ? B1Class.CHANGED : dy > 0 ? B1Class.Y_UNCHANGED : B1Class.NO_Y;
    }

    static B1Control b1Control(ListRecallStudy.Trained t, ListRecall r, float gx, int b1Spu, ListStore b1) {
        return b1Control(t, new ResonantList(r, gx, G), readBackOff(r, gx), b1Spu, b1);
    }

    /** The control loop of the b1 control: b1's loop with the read-back forced to zero and the chunk's self-excitation as it is. */
    static ResonantList readBackOff(ListRecall r, float gx) {
        return new ResonantList(r, gx, G).withReadBackGate(0f);
    }

    /** {@link #b1Control(ListRecallStudy.Trained, ListRecall, float, int, ListStore)} with the two loops given: {@code on} made the store {@code b1}, {@code off} is the matched one. */
    static B1Control b1Control(ListRecallStudy.Trained t, ResonantList on, ResonantList off, int b1Spu, ListStore b1) {
        var matched = new ListStore(t.items(), ListParseParams.published());
        matched.learnResonantDraw(off, t.frozen(), t.lists(), t.committed(), ListRecallStudy::window, b1Spu, ListRecallStudy.TD_PASSES, ListRecallStudy.TD_TOLERANCE);
        float[] all = b1.rows(t.chunks(), false);
        int rows = 0, noY = 0, yUnchanged = 0, changed = 0;
        double maxDy = 0, maxTap = 0, maxRow = 0;
        for (int i = 0; i < t.lists().length; i++) {
            for (int j : t.committed()[i]) {
                var win = ListRecallStudy.window(t.lists()[i].length);
                var yOn = new ResonantList.Trace(true);
                var yOff = new ResonantList.Trace(true);
                float[] tapOn = on.store(t.frozen(), j, t.lists()[i], all, win, b1Spu, yOn);
                float[] tapOff = off.store(t.frozen(), j, t.lists()[i], all, win, b1Spu, yOff);
                double dy = 0, dt = 0;
                for (int s = 0; s < yOn.y[0].length; s++) {
                    for (int q = 0; q < t.items(); q++) {
                        dy = Math.max(dy, Math.abs((double) yOn.y[0][s][q] - yOff.y[0][s][q]));
                    }
                }
                for (int q = 0; q < t.items(); q++) {
                    dt = Math.max(dt, Math.abs((double) tapOn[q] - tapOff[q]));
                }
                maxDy = Math.max(maxDy, dy);
                maxTap = Math.max(maxTap, dt);
                rows++;
                float[] mine = b1.row(j), other = matched.row(j);
                for (int q = 0; q < t.items(); q++) {
                    maxRow = Math.max(maxRow, Math.abs((double) mine[q] - other[q]));
                }
                switch (classify(!Arrays.equals(mine, other), dy)) {
                    case CHANGED -> changed++;
                    case Y_UNCHANGED -> yUnchanged++;
                    case NO_Y -> noY++;
                }
            }
        }
        return new B1Control(rows, noY, yUnchanged, changed, maxDy, maxTap, maxRow);
    }

    /**
     * The b1 columns after the bar's own: the lists whose on-list gradient differs from the default row's (every committed chunk of the list), and per list the
     * largest tap difference between the stored and default rows (absolute, and as a fraction of the default row's largest tap) and the ratio of their largest
     * taps (README "Criterion (b), b2 against Key Discovery 13" and "Criterion (b), on-list gradient"); a list with no committed chunk has no row to compare and shows "-".
     */
    static String b1Columns(int k, int n, int[][] lists, int[][] committed, IntFunction<float[]> stored, IntFunction<float[]> def) {
        int gradientFailed = 0;
        StringBuilder diffAbs = new StringBuilder("["), diffRel = new StringBuilder("["), topRatio = new StringBuilder("[");
        for (int i = 0; i < k; i++) {
            boolean gradient = true;
            double abs = 0, rel = 0, ratio = 0;
            for (int j : committed[i]) {
                float[] a = def.apply(j), b = stored.apply(j);
                gradient &= ListRecallStudy.gradientHolds(b, a, lists[i]);
                float topA = 0f, topB = 0f, d = 0f;
                for (int q = 0; q < n; q++) {
                    topA = Math.max(topA, a[q]);
                    topB = Math.max(topB, b[q]);
                    d = Math.max(d, Math.abs(b[q] - a[q]));
                }
                abs = Math.max(abs, d);
                rel = Math.max(rel, d / topA);
                ratio = Math.max(ratio, topB / topA);
            }
            gradientFailed += gradient ? 0 : 1;
            boolean none = committed[i].length == 0;
            String sep = i == 0 ? "" : ",";
            diffAbs.append(sep).append(none ? "-" : String.format(Locale.ROOT, "%.3e", abs));
            diffRel.append(sep).append(none ? "-" : String.format(Locale.ROOT, "%.3e", rel));
            topRatio.append(sep).append(none ? "-" : String.format(Locale.ROOT, "%.3e", ratio));
        }
        return "\t" + gradientFailed + "\t" + diffAbs + "]\t" + diffRel + "]\t" + topRatio + "]";
    }

    /**
     * One draw of the bar on run 3's list stream, as the row of {@code ListRecallStudy.bar} (its eleven columns, byte for byte) and, when {@code extras}, the b1
     * store's three: the most passes of a row, the rows still changing at the cap, and the rows with an off-list tap above 1e-2 of the largest (criterion (b),
     * b1 on the bar). Arm {@code off}: every option off, the default store. {@code a1}: gates and loop, the default store. {@code a2}: gates and loop, the b1 store.
     */
    static String barRow(int seed, String arm, int n, int k, ListRecall r, float gx, int b1Spu, boolean extras) {
        int[][] ls = ResonantListStudy.listsOfRun3(n, k, seed);
        var t = ListRecallStudy.train(n, seed, ls);
        var pub = ListParseParams.published();
        List<ListStore.ResonantRow> log = new ArrayList<>();
        ListStore store = arm.equals("a2") ? b1Store(t, r, gx, b1Spu, log) : ListRecallStudy.learnStore(t, ListRecallStudy::window, pub, null, null);
        var rl = new ResonantList(r, arm.equals("off") ? 0f : gx, arm.equals("off") ? ResonantList.Options.OPEN : G);
        var s = ListRecallStudy.score(t, store, (f, c, ro, sd) -> rl.recall(f, c, ro, sd, null));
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
        String row = String.format(Locale.ROOT, "%d\t%s\t%d\t%b\t%d\t%d\t%d\t%d\t%d\t%d\t%s", seed, Arrays.deepToString(ls).replace("\t", ""), t.passes(), t.settled(), chunks, rec, ex, exh, zb, ub, miss);
        if (!extras) {
            return row;
        }
        if (!arm.equals("a2")) {
            return row + B1_NA;
        }
        var def = ListRecallStudy.learnStore(t, ListRecallStudy::window, pub, null, null); // RDR-102's default rows, the reference of the on-list gradient and of the tap difference
        String vectors = b1Columns(k, n, ls, t.committed(), store::row, def::row);
        int passes = 0, unsettled = 0, over = 0;
        for (var e : log) {
            passes = Math.max(passes, e.row().passes());
            unsettled += e.row().change() > ListRecallStudy.TD_TOLERANCE ? 1 : 0;
            float[] m = store.row(e.chunk());
            float top = 0f;
            for (float v : m) {
                top = Math.max(top, v);
            }
            boolean bad = false;
            for (int i = 0; i < n; i++) {
                final int item = i;
                boolean on = Arrays.stream(t.sets()[e.chunk()]).anyMatch(x -> x == item);
                bad |= !on && m[i] > 1e-2f * top; // criterion (b): no off-list tap above 1e-2 of the row's largest tap
            }
            over += bad ? 1 : 0;
        }
        return row + "\t" + passes + "\t" + unsettled + "\t" + over + vectors + b1Control(t, r, gx, b1Spu, store).columns();
    }

    /**
     * The verdict of an arm of the bar. {@code held}: the rule stopped MET, every list is exact (a miss is the falsifier, whatever the Wilson bound says) and no
     * M = 0 cue and no unlearned chunk performed (README "Criterion (a), present" and "absent"). {@code b1Holds}, for arm a2 only: held, no stored row has an
     * off-list tap over 1e-2 of its largest, and the on-list gradient holds in every list (README "Criterion (b), b2 against Key Discovery 13" and "Criterion (b), on-list gradient").
     */
    record BarVerdict(ListRecallStudy.Decision decision, boolean held, boolean b1Holds, String text) {
        @Override
        public String toString() { return text; }
    }

    /** An arm holds when the rule stopped MET and every list is exact, with no M = 0 cue and no unlearned chunk performing: one miss fails it, whatever the interval says. */
    static boolean armHolds(ListRecallStudy.Decision d, long exact, long lists, long zeroMPerformed, long unlearnedPerformed) {
        return d == ListRecallStudy.Decision.MET && lists > 0 && exact == lists && zeroMPerformed == 0 && unlearnedPerformed == 0;
    }

    /** The look of the bar after a block: the interval, the counts, and whether the arm holds (and, for a2, whether criterion (b) holds on b1); the last look is left in {@code last}. */
    static Judge barJudge(String arm, int k, int per, int blocks, java.util.concurrent.atomic.AtomicReference<BarVerdict> last) {
        return barJudge(null, arm, k, per, blocks, last);
    }

    /** The index of the first b1 control column of a bar row: the bar's columns and the seven b1 columns. */
    static final int B1C = BAR_HEADER.split("\t").length + 7;

    /** {@link #barJudge(String, int, int, int, java.util.concurrent.atomic.AtomicReference)} that logs a T0 look to {@code out} before it refuses. */
    static Judge barJudge(Path out, String arm, int k, int per, int blocks, java.util.concurrent.atomic.AtomicReference<BarVerdict> last) { // out: kept for the callers that name it
        boolean a2 = arm.equals("a2");
        return (rows, block) -> {
            long[] ctl = new long[4];
            double maxDy = 0, maxTap = 0, maxRow = 0;
            long exact = 0, lists = 0, zero = 0, unlearned = 0, unsettledDraws = 0, unsettledRows = 0, offOver = 0, gradientFailed = 0;
            for (String[] c : rows) {
                exact += Long.parseLong(c[6]);
                lists += k;
                zero += Long.parseLong(c[8]);
                unlearned += Long.parseLong(c[9]);
                unsettledDraws += c[3].equals("true") ? 0 : 1;
                if (a2) {
                    unsettledRows += Long.parseLong(c[12]);
                    offOver += Long.parseLong(c[13]);
                    gradientFailed += Long.parseLong(c[14]);
                    ctl[0] += Long.parseLong(c[B1C]);
                    ctl[1] += Long.parseLong(c[B1C + 1]);
                    ctl[2] += Long.parseLong(c[B1C + 2]);
                    ctl[3] += Long.parseLong(c[B1C + 3]);
                    maxDy = Math.max(maxDy, Double.parseDouble(c[B1C + 4]));
                    maxTap = Math.max(maxTap, Double.parseDouble(c[B1C + 5]));
                    maxRow = Math.max(maxRow, Double.parseDouble(c[B1C + 6]));
                }
            }
            var w = TestStats.wilson(exact, lists, ListRecallStudy.lookZ(per, blocks)[block - 1]);
            var d = ListRecallStudy.decide(exact, per, blocks, block);
            boolean held = armHolds(d, exact, lists, zero, unlearned);
            boolean b1 = a2 && held && offOver == 0 && gradientFailed == 0;
            StringBuilder why = new StringBuilder();
            if (d != ListRecallStudy.Decision.MET) {
                why.append("the rule stops ").append(d).append("; ");
            }
            if (exact < lists) {
                why.append(lists - exact).append(" lists not exact (a miss is the falsifier, whatever the interval says); ");
            }
            if (zero > 0) {
                why.append(zero).append(" M = 0 cues performed; ");
            }
            if (unlearned > 0) {
                why.append(unlearned).append(" unlearned-chunk cues performed; ");
            }
            String text = String.format(Locale.ROOT, "block %d: %d of %d lists exact, interval %s at z %.3f -> %s; M = 0 cues that performed %d; unlearned-chunk cues that performed %d; unsettled draws %d; arm %s %s",
                                        block, exact, lists, w, ListRecallStudy.lookZ(per, blocks)[block - 1], d, zero, unlearned, unsettledDraws, arm, held ? "HOLDS" : "DOES NOT HOLD: " + why.toString().trim());
            if (a2) {
                text += String.format(Locale.ROOT, "; b1 rows unsettled at the cap %d; b1 rows with an off-list tap over 1e-2 %d; lists whose on-list gradient differs from the default row's %d -> criterion (b) on b1 %s",
                                      unsettledRows, offOver, gradientFailed, b1 ? "HOLDS" : "DOES NOT HOLD");
            }
            if (a2) {
                text += String.format(Locale.ROOT, "; b1 control (read-back forced to zero, same lists, order and steps; a row is changed when it is not bit-identical to the matched store's): rows %d, no Y delivered %d, "
                                                   + "Y delivered and row unchanged %d, row changed %d (largest change of Y %.3e, largest paired tap change %.3e, largest tap difference between the stored and the matched rows %.3e)",
                                      ctl[0], ctl[1], ctl[2], ctl[3], maxDy, maxTap, maxRow);
                if (ctl[0] > 0 && ctl[3] == 0) {
                    text += "; FINDING for criterion (b): the read-back does not reach the stored rows (rows were measured and none changed); this is a result, not a failure of the control";
                }
            }
            last.set(new BarVerdict(d, held, b1, text));
            return new Look(d, text);
        };
    }

    /** README "Criterion (a), present": every list exact; the arm holds when the rule stops MET with every list exact, 300 of 300 at block 3. */
    static BarVerdict bar(Path out, String arm, int n, int k, int draws, int blocks, int seed0, int threads, ListRecall r, float gx, int b1Spu, boolean control) throws Exception {
        if (!arm.equals("a1") && !arm.equals("a2")) {
            throw new IllegalArgumentException("arm a1 or a2, got " + arm);
        }
        if (!(gx > 0f)) {
            throw new ControlFailure("g_X is not set: the calibrated value is written into the README by Phase 3 and passed as -Dresonance.gx; the harness does not guess");
        }
        Files.createDirectories(out);
        if (control) {
            offcheck(out.resolve("offcheck"), RUN3, n, k, 3, r); // the control before any reading
        }
        String config = String.format(Locale.ROOT, "bar %s n %d k %d draws %d blocks %d seed0 %d gx %s spu %d %s", arm, n, k, draws, blocks, seed0, gx, r.stepsPerUnit(), b1Config(b1Spu));
        var log = new DrawLog(out, config, BAR_HEADER + BAR_EXTRA);
        note(out, config);
        int per = draws * k;
        var last = new java.util.concurrent.atomic.AtomicReference<BarVerdict>();
        blocks(out, log, draws, blocks, seed0, threads, seed -> barRow(seed, arm, n, k, r, gx, b1Spu, true), barJudge(out, arm, k, per, blocks, last));
        var v = last.get();
        Files.writeString(out.resolve("verdict.txt"), v.text() + "\n");
        return v;
    }

    // ------------------------------------------------------------------ b2

    /** What {@code modulatory.tsv} says of criterion (b) on b2, by list. */
    record B2Read(int lists, int exact, int over, int gradient) {
        /** Present: exact replay and the on-list gradient in every list; absent: no off-list tap over 1e-2 of the row's largest (README "Criterion (b), b2 against Key Discovery 13" and "Criterion (b), on-list gradient"). */
        boolean holds() { return lists > 0 && exact == lists && over == 0 && gradient == lists; }
    }

    /** Reads the lines of {@code modulatory.tsv} (header first): columns 10 exact_on, 14 off_list_rel_largest, 19 gradient_on_list. */
    static B2Read readModulatory(List<String> lines) {
        int lists = 0, exact = 0, over = 0, gradient = 0;
        for (String line : lines.subList(1, lines.size())) {
            String[] c = line.split("\t", -1);
            lists++;
            exact += c[10].equals("true") ? 1 : 0;
            over += Double.parseDouble(c[14]) > 1e-2 ? 1 : 0;
            gradient += c[19].equals("true") ? 1 : 0; // README "Criterion (b), on-list gradient": the on-list taps in the order of the default row's
        }
        return new B2Read(lists, exact, over, gradient);
    }

    /**
     * Criterion (b), b2 against Key Discovery 13 on seeds 11 to 18: {@code ModulatoryStoreSpike} (the b2 store, loop open, H(Y_i) added to {@code learnTopDown}'s
     * form) is run on {@code seeds}, and its record is read: present, exact replay in every list; absent, no tap of an item not on the list above 1e-2 of the
     * row's largest tap. Controls, from the same run: the H-off copy equals {@code ListStore.learnTopDown} on the chunks it was checked on, and no M = 0 cue
     * performed. Returns the number of lists exact, and throws when a control fails; the verdict is in {@code b2.txt}.
     */
    static String b2(Path out, int[] seeds, int threads) throws Exception {
        Files.createDirectories(out);
        var bytes = new ByteArrayOutputStream();
        PrintStream old = System.out;
        System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));
        try {
            String[] args = new String[2 + seeds.length];
            args[0] = out.toString();
            args[1] = Integer.toString(threads);
            for (int q = 0; q < seeds.length; q++) {
                args[2 + q] = Integer.toString(seeds[q]);
            }
            ModulatoryStoreSpike.run(args, seed -> calibrationLists(6, 10, seed));
        } finally {
            System.setOut(old);
        }
        String lines = bytes.toString(StandardCharsets.UTF_8);
        Files.writeString(out.resolve("modulatory.out"), lines);
        int copies = 0, copyBad = 0, zero = 0;
        for (String line : lines.split("\n")) {
            if (!line.startsWith("seed ")) {
                continue;
            }
            copies++;
            copyBad += line.endsWith(": true") ? 0 : 1;
            var m = java.util.regex.Pattern.compile("M = 0 cues performing \\(on\\) (\\d+)").matcher(line);
            zero += m.find() ? Integer.parseInt(m.group(1)) : 1000;
        }
        if (copies != seeds.length || copyBad > 0 || zero > 0) {
            throw new ControlFailure("b2 controls: " + copies + " draw lines, " + copyBad + " with the H-off copy unequal to learnTopDown, " + zero + " M = 0 cues that performed; no outcome is read");
        }
        var read = readModulatory(Files.readAllLines(out.resolve("modulatory.tsv")));
        int lists = read.lists(), exact = read.exact(), over = read.over(), gradient = read.gradient();
        List<int[][]> drawn = new ArrayList<>();
        for (int seed : seeds) {
            drawn.add(calibrationLists(6, 10, seed));
        }
        String verdict = String.format(Locale.ROOT, "b2 on seeds %s (%s): exact replay %d of %d lists; lists with an off-list tap over 1e-2 of the row's largest %d; "
                                       + "lists whose on-list taps are in the default row's order %d of %d -> %s", Arrays.toString(seeds), distinct(drawn), exact, lists, over, gradient, lists,
                                       read.holds() ? "present and absent hold" : "FALSIFIED");
        Files.writeString(out.resolve("b2.txt"), verdict + "\n");
        return verdict;
    }

    // ------------------------------------------------------------------ calibrate

    /**
     * Lists recognized for the calibration through the loop feed, read two ways on one run: {@code [0]} the settled chunk, the largest chunk above .2 ten time units after the presentation
     * ends and carrying the list's identity (this RDR's measure, README "g_X sweep"); {@code [1]} the first crossing, the largest chunk at the first step above .2
     * (RDR-102's measure, 71 of 80 for STORE 2's x; lamina-gxc).
     */
    static int[] recognized(ListRecallStudy.Trained t, ResonantList rl, int spu) {
        int settled = 0, first = 0;
        for (int[] l : recognizedLists(t, rl, spu)) {
            settled += l[0];
            first += l[1];
        }
        return new int[] {settled, first};
    }

    /** {@link #recognized} per list: {@code [list][{settled, first crossing}]}, each 0 or 1. */
    static int[][] recognizedLists(ListRecallStudy.Trained t, ResonantList rl, int spu) {
        var both = rl.settleBothForCalibration(t.frozen(), t.lists(), spu);
        int[][] out = new int[t.lists().length][2];
        for (int i = 0; i < t.lists().length; i++) {
            var rd = both.settled()[i];
            out[i][0] = rd.chunk() >= 0 && t.tagOf()[rd.chunk()] == i ? 1 : 0;
            out[i][1] = both.first()[i] >= 0 && t.tagOf()[both.first()[i]] == i ? 1 : 0;
        }
        return out;
    }

    /** {@link #xRecognized} per list: {@code [list][{settled, first crossing}]}. */
    static int[][] xRecognizedLists(ListRecallStudy.Trained t) {
        int[][] hits = com.hellblazer.lamina.cortical.listparse.spike.XAmplitudeSpike.settledHits(t);
        int[][] out = new int[t.lists().length][2];
        for (int i = 0; i < out.length; i++) {
            out[i][0] = hits[i][1];
            out[i][1] = t.recognized()[i] ? 1 : 0;
        }
        return out;
    }

    /** The header of {@code sweep-lists.tsv} and {@code heldout-lists.tsv}: one row per list, X read at a gain, and STORE 2's x on the same list. */
    static final String LIST_ROWS_HEADER = "multiple\tg\tseed\tlist\tX_settled\tX_first_crossing\tx_settled\tx_first_crossing";

    /**
     * STORE 2's x on a draw, read the two ways of {@link #recognized}: {@code [0]} the settled chunk, as {@code XAmplitudeSpike.settledBaseline} reads it (the largest chunk
     * above .2 at 1.5 L + 10 units on KG14's own clock, 61 of 80 on seeds 11 to 18 in spike D), {@code [1]} the first crossing that {@code train} counts as {@code recognized}.
     */
    static int[] xRecognized(ListRecallStudy.Trained t) {
        int first = 0;
        for (boolean b : t.recognized()) {
            first += b ? 1 : 0;
        }
        return new int[] {com.hellblazer.lamina.cortical.listparse.spike.XAmplitudeSpike.settledBaseline(t)[1], first};
    }

    /** The held-out check on the {settled, first crossing} counts of X and of x: it reads the settled chunk of both, the reading the sweep chose the gain on. */
    static boolean heldPass(int[] throughX, int[] throughx) {
        return heldOutPasses(throughX[0], throughx[0]);
    }

    /** The gain with the most lists recognized; a tie goes to the smaller gain (README "g_X sweep"). */
    static double chooseGain(double[] gains, int[] recognized) {
        double best = Double.NaN;
        int most = -1;
        for (int q = 0; q < gains.length; q++) {
            if (recognized[q] > most || recognized[q] == most && gains[q] < best) {
                most = recognized[q];
                best = gains[q];
            }
        }
        return best;
    }

    /**
     * README "g_X held-out check": the chosen gain passes when it recognizes at least half of the lists that STORE 2's x recognizes on the same draws. When x
     * recognizes none the check is vacuous and is T0, not a pass.
     */
    static boolean heldOutPasses(int throughGain, int throughX) {
        return recognizesAtLeastHalf(throughGain, throughX);
    }

    private static void requireComparator(int throughX, String draws) {
        if (throughX <= 0) {
            throw new ControlFailure("calibrate control: STORE 2's x recognizes no list of the " + draws
                                     + " draws, so \"at least half of them\" is vacuous; no outcome is read");
        }
    }

    static boolean recognizesAtLeastHalf(int throughGain, int throughX) {
        requireComparator(throughX, "comparison");
        return 2L * throughGain >= throughX;
    }

    /**
     * The g_X sweep and its held-out check (README rows "g_X sweep" and "g_X held-out check"): seeds 11 to 18 (lists from run 3's unhashed stream, the stream of the records the RDR
     * cites; lamina-usq), g = .0845 x {1/64 ... 8} with the loop feed (bottom-up sum and feedforward off-surround, gates off), the g with
     * the most lists recognized (ties to the smaller). A sweep below half of STORE 2's settled recognition stops Phase 3; otherwise {@code held}
     * draws check the chosen gain against STORE 2's x on the same draws. Control, before the sweep: at
     * g = 0 no list is recognized (the reading is not vacuous). Writes {@code sweep.tsv} and {@code calibrate.txt}; the chosen gain is in {@code gx.txt} only when the
     * check passes, and the run is then the Phase 3 calibration, not this bead's.
     */
    static String calibrate(Path out, int n, int k, int[] seeds, int[] held, double[] multiples, int threads, ListRecall r) throws Exception {
        var result = calibrateRecord(out, n, k, seeds, held, multiples, threads, r);
        if (!result.passed()) {
            throw new HeldOutFailed("the held-out check failed, so Phase 3 stops and the RDR is revised before any scored run; no gx.txt is written (" + result.text() + ")");
        }
        return result.text();
    }

    /** The calibration record and whether the held-out check passed. */
    record Calibration(String text, boolean passed) {}

    /** A valid negative result stops Phase 3 for RDR revision. Both checks write the record first. */
    abstract static class CalibrationStop extends ControlFailure {
        CalibrationStop(String m) { super(m); }
    }

    static final class SweepFailed extends CalibrationStop {
        SweepFailed(String m) { super(m); }
    }

    static final class HeldOutFailed extends CalibrationStop {
        HeldOutFailed(String m) { super(m); }
    }

    static Calibration calibrateRecord(Path out, int n, int k, int[] seeds, int[] held, double[] multiples, int threads, ListRecall r) throws Exception {
        return calibrateRecord(out, n, k, seeds, held, multiples, threads, r,
                               (t, rr) -> recognized(t, new ResonantList(rr, 0f, new ResonantList.Options(true, Kg14Gates.OFF, false)), rr.stepsPerUnit()));
    }

    /** {@link #calibrateRecord} with the control's reading given: {@code zeroReading} is the recognition of one draw at g = 0 ({@code [settled, first crossing]}); its counts are written to {@code control.txt} before they are judged. */
    static Calibration calibrateRecord(Path out, int n, int k, int[] seeds, int[] held, double[] multiples, int threads, ListRecall r,
                                       java.util.function.BiFunction<ListRecallStudy.Trained, ListRecall, int[]> zeroReading) throws Exception {
        Files.createDirectories(out);
        Files.deleteIfExists(out.resolve("gx.txt")); // a gain from an earlier run is never taken for this one's
        var pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<ListRecallStudy.Trained>> train = new ArrayList<>(), heldTrain = new ArrayList<>();
            for (int s : seeds) {
                train.add(pool.submit(() -> ListRecallStudy.train(n, s, calibrationLists(n, k, s))));
            }
            for (int s : held) {
                heldTrain.add(pool.submit(() -> ListRecallStudy.train(n, s, calibrationLists(n, k, s))));
            }
            List<ListRecallStudy.Trained> draws = new ArrayList<>(), heldDraws = new ArrayList<>();
            for (var f : train) {
                draws.add(f.get());
            }
            for (var f : heldTrain) {
                heldDraws.add(f.get());
            }
            var loopOnly = new ResonantList.Options(true, Kg14Gates.OFF, false);
            int zero = 0, zeroSettled = 0, zeroFirst = 0;
            StringBuilder zeroPer = new StringBuilder(), zeroPerFirst = new StringBuilder();
            for (var t : draws) {
                int[] z = zeroReading.apply(t, r);
                zero += z[0] + z[1];
                zeroSettled += z[0];
                zeroFirst += z[1];
                zeroPer.append(z[0]).append(' ');
                zeroPerFirst.append(z[1]).append(' ');
            }
            int examined = draws.stream().mapToInt(t -> t.lists().length).sum();
            Files.writeString(out.resolve("control.txt"), String.format(Locale.ROOT, "g = 0 on seeds %s: %d draws and %d lists examined, %d lists recognized settled, %d first crossing%n", Arrays.toString(seeds), draws.size(), examined,
                                                                         zeroSettled, zeroFirst));
            if (zero != 0) {
                throw new ControlFailure("calibrate control: " + zero + " lists recognized at g_X = 0 (settled plus first crossing); the recognition reading is not read from the field's response to X, no outcome is read");
            }
            int[] xHeld = new int[2];
            int heldLists = 0;
            StringBuilder xrows = new StringBuilder("set\tseed\tlists\tx_settled\tx_first_crossing\n");
            int[] xSweep = new int[2];
            for (var t : draws) {
                int[] x = xRecognized(t);
                xSweep[0] += x[0];
                xSweep[1] += x[1];
                xrows.append(String.format(Locale.ROOT, "sweep\t%d\t%d\t%d\t%d%n", t.seed(), t.lists().length, x[0], x[1]));
            }
            for (var t : heldDraws) {
                int[] x = xRecognized(t);
                xHeld[0] += x[0];
                xHeld[1] += x[1];
                heldLists += t.lists().length;
                xrows.append(String.format(Locale.ROOT, "held-out\t%d\t%d\t%d\t%d%n", t.seed(), t.lists().length, x[0], x[1]));
            }
            Files.writeString(out.resolve("x.tsv"), xrows.toString());
            // Both comparisons need a nonempty reference before any outcome is read.
            requireComparator(xSweep[0], "sweep");
            requireComparator(xHeld[0], "held-out");
            List<int[][]> drawnLists = new ArrayList<>();
            for (var t : draws) {
                drawnLists.add(t.lists());
            }
            String distinctLists = distinct(drawnLists); // every rate on seeds 11 to 18 is reported beside it
            int sweepLists = draws.stream().mapToInt(t -> t.lists().length).sum();
            StringBuilder tsv = new StringBuilder("multiple\tg\trecognized_settled\trecognized_first_crossing\tper_seed_settled\tper_seed_first_crossing\tlists\tdistinct_lists\n");
            // the control's measured counts: g = 0, the gain the reading must not respond to
            tsv.append(String.format(Locale.ROOT, "0\t0\t%d\t%d\t%s\t%s\t%d\t%s%n", zeroSettled, zeroFirst, zeroPer.toString().trim(), zeroPerFirst.toString().trim(), sweepLists, distinctLists));
            StringBuilder listRows = new StringBuilder(LIST_ROWS_HEADER).append('\n');
            List<int[][]> xLists = new ArrayList<>();
            for (var t : draws) {
                xLists.add(xRecognizedLists(t));
            }
            double[] gains = new double[multiples.length];
            int[] totals = new int[multiples.length], firsts = new int[multiples.length];
            int at = 0;
            for (double mult : multiples) {
                float g = (float) (X_RULE * mult);
                List<Future<int[][]>> fs = new ArrayList<>();
                for (var t : draws) {
                    fs.add(pool.submit(() -> recognizedLists(t, new ResonantList(r, g, loopOnly), r.stepsPerUnit())));
                }
                int total = 0, first = 0;
                StringBuilder per = new StringBuilder(), perFirst = new StringBuilder();
                for (int d = 0; d < fs.size(); d++) {
                    int[][] lists = fs.get(d).get();
                    int s0 = 0, s1 = 0;
                    for (int i = 0; i < lists.length; i++) {
                        s0 += lists[i][0];
                        s1 += lists[i][1];
                        listRows.append(String.format(Locale.ROOT, "%s\t%.6g\t%d\t%d\t%d\t%d\t%d\t%d%n", mult, g, draws.get(d).seed(), i, lists[i][0], lists[i][1], xLists.get(d)[i][0], xLists.get(d)[i][1]));
                    }
                    total += s0;
                    first += s1;
                    per.append(s0).append(' ');
                    perFirst.append(s1).append(' ');
                }
                tsv.append(String.format(Locale.ROOT, "%s\t%.6g\t%d\t%d\t%s\t%s\t%d\t%s%n", mult, g, total, first, per.toString().trim(), perFirst.toString().trim(), sweepLists, distinctLists));
                gains[at] = g;
                firsts[at] = first;
                totals[at++] = total; // the gain is chosen on the settled count, this RDR's measure; the first crossing is reported beside it
            }
            double bestG = chooseGain(gains, totals);
            int best = Arrays.stream(totals).max().orElse(-1);
            Files.writeString(out.resolve("sweep.tsv"), tsv.toString());
            Files.writeString(out.resolve("sweep-lists.tsv"), listRows.toString());
            int bestFirst = firsts[java.util.stream.IntStream.range(0, gains.length).filter(q -> gains[q] == bestG).findFirst().getAsInt()];
            String sweepText = String.format(Locale.ROOT, "swept %s (%s); STORE 2's x on the sweep draws recognizes %d of %d settled, %d first crossing; chosen g_X %.6g with %d recognized settled (%d first crossing)",
                                             Arrays.toString(seeds), distinctLists, xSweep[0], sweepLists, xSweep[1], bestG, best, bestFirst);
            if (!recognizesAtLeastHalf(best, xSweep[0])) {
                String stop = sweepText + "; sweep below half of x settled: Phase 3 stops and the RDR is revised";
                Files.deleteIfExists(out.resolve("heldout.tsv"));
                Files.deleteIfExists(out.resolve("heldout-lists.tsv"));
                Files.writeString(out.resolve("calibrate.txt"), stop + "\n");
                throw new SweepFailed(stop);
            }
            int[] heldX = new int[2];
            StringBuilder hrows = new StringBuilder("seed\tlists\tX_settled\tX_first_crossing\tx_settled\tx_first_crossing\tdistinct_lists\n");
            StringBuilder hlists = new StringBuilder(LIST_ROWS_HEADER).append('\n');
            for (var t : heldDraws) {
                int[][] rl = recognizedLists(t, new ResonantList(r, (float) bestG, loopOnly), r.stepsPerUnit()), xl = xRecognizedLists(t);
                int[] rx = new int[2], xx = new int[2];
                for (int i = 0; i < rl.length; i++) {
                    for (int q = 0; q < 2; q++) {
                        rx[q] += rl[i][q];
                        xx[q] += xl[i][q];
                    }
                    hlists.append(String.format(Locale.ROOT, "%.6g\t%.6g\t%d\t%d\t%d\t%d\t%d\t%d%n", bestG / X_RULE, bestG, t.seed(), i, rl[i][0], rl[i][1], xl[i][0], xl[i][1]));
                }
                heldX[0] += rx[0];
                heldX[1] += rx[1];
                hrows.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%d\t%s%n", t.seed(), t.lists().length, rx[0], rx[1], xx[0], xx[1], distinct(java.util.Collections.singletonList(t.lists()))));
            }
            Files.writeString(out.resolve("heldout.tsv"), hrows.toString());
            Files.writeString(out.resolve("heldout-lists.tsv"), hlists.toString());
            boolean pass = heldPass(heldX, xHeld); // "at least half of the lists that STORE 2's x recognizes", read the same way: the settled chunk
            String text = sweepText + String.format(Locale.ROOT, "; held-out seeds %s: %d of %d lists recognized through X settled (%d first crossing), %d through x settled (%d first crossing); at least half of x settled: %s",
                                                   Arrays.toString(held), heldX[0], heldLists, heldX[1], xHeld[0], xHeld[1], pass ? "yes" : "NO, Phase 3 stops and the RDR is revised");
            Files.writeString(out.resolve("calibrate.txt"), text + "\n");
            if (pass) {
                Files.writeString(out.resolve("gx.txt"), String.format(Locale.ROOT, "%.6g%n", bestG));
            }
            return new Calibration(text, pass);
        } finally {
            pool.shutdown();
        }
    }

    // ------------------------------------------------------------------ the pairs of criterion (c)

    /** A trained prefix-pair draw with its b1 rows and the screen of each pair. */
    record Pairs(ResonantListStudy.PrefixDraw draw, ListRecallStudy.Trained t, float[] rows, Fate[] fates, int spu) {
        int[] chunksOfP(int k) { return t.committed()[2 * k]; }

        int[] chunksOfL(int k) { return t.committed()[2 * k + 1]; }

        int finalItem(int k) { return draw.lists()[2 * k + 1][draw.prefixes()[k].length]; }

        /** Which chunks have a committed row: the chunks the learner tagged with some list of the draw, as the b1 store learned one row for each. */
        boolean[] learned() {
            var learned = new boolean[t.chunks()];
            for (int[] chunks : t.committed()) {
                for (int c : chunks) {
                    learned[c] = true;
                }
            }
            return learned;
        }

        /**
         * The rows with the read-back of every learned row delivered in reverse item order over the same item cells (control REV of lamina-c5b): the row of a chunk
         * learned from the list {@code (a_1 ... a_L)} has its tap at cell {@code a_k} replaced by its tap at cell {@code a_(L+1-k)}. The support, the multiset of
         * taps, the norm, the off-list cells and every row that was not learned are as they were. A chunk tagged with two lists takes the later one, as the store does.
         */
        float[] reversedRows() {
            float[] m = rows.clone();
            int n = t.items();
            int[] listOf = new int[t.chunks()];
            Arrays.fill(listOf, -1);
            for (int i = 0; i < t.committed().length; i++) {
                for (int c : t.committed()[i]) {
                    listOf[c] = i;
                }
            }
            for (int c = 0; c < listOf.length; c++) {
                if (listOf[c] >= 0) {
                    int[] list = t.lists()[listOf[c]];
                    for (int k = 0; k < list.length; k++) {
                        m[c * n + list[k]] = rows[c * n + list[list.length - 1 - k]];
                    }
                }
            }
            return m;
        }

        /** The rows with every chunk that has no committed row forced to the floor, the value of the zeroed control (control NOUNL of lamina-c5b); the learned rows are as they were. */
        float[] unlearnedSilenced() {
            float[] m = rows.clone();
            int n = t.items();
            boolean[] learned = learned();
            float floor = new ListStore(n).rows(1, true)[0];
            for (int c = 0; c < learned.length; c++) {
                if (!learned[c]) {
                    Arrays.fill(m, c * n, (c + 1) * n, floor);
                }
            }
            return m;
        }
    }

    /** The prefix pairs of a draw: spike C's stream for the d_in and d_late calibration (seeds 11 to 18), the hashed stream for criterion (c) (seeds 200 and on); README, lamina-usq. */
    static ResonantListStudy.PrefixDraw pairsOf(boolean calibration, int n, int pairs, int seed) {
        return calibration ? ResonantListStudy.spikeCPairs(n, pairs, seed) : ResonantListStudy.prefixPairs(n, pairs, seed);
    }

    /** Draw, train, store the rows by b1 under G and read the screen of every pair that has both chunks (P alone under C1, at delay 0, the second reading). */
    static Pairs prepare(int seed, int n, int pairs, ListRecall r, float gx, int b1Spu, boolean calibration) {
        var draw = pairsOf(calibration, n, pairs, seed);
        var t = ListRecallStudy.train(n, seed, draw.lists());
        var store = b1Store(t, r, gx, b1Spu, new ArrayList<>());
        float[] rows = store.rows(t.chunks(), false);
        var c1 = new ResonantList(r, gx, C1);
        float[][] screens = new float[pairs][];
        for (int k = 0; k < pairs; k++) {
            if (t.committed()[2 * k].length > 0 && t.committed()[2 * k + 1].length > 0) {
                screens[k] = finite(c1.probe(t.frozen(), rows, draw.prefixes()[k], -1, 0, r.stepsPerUnit())).atReadout().c();
            }
        }
        return new Pairs(draw, t, rows, ResonantListStudy.fates(t, screens), r.stepsPerUnit());
    }

    /**
     * README "Criterion (c), controls": C1 is bit-identical to the same run with the gate option off. Run once, on the first pair that has both chunks of a
     * draw, before any outcome of the run is read; a difference is T0.
     */
    static final class C1Control {
        private final Path out;
        private boolean done;

        C1Control(Path out) { this.out = out; }

        void check(Pairs p, ListRecall r, float gx) throws IOException {
            lock.lock();
            try {
                if (done) {
                    return;
                }
                for (int k = 0; k < p.draw().prefixes().length; k++) {
                    if (p.fates()[k] == Fate.MISS) {
                        continue;
                    }
                    var a = new ResonantList(r, gx, C1).probe(p.t().frozen(), p.rows(), p.draw().prefixes()[k], p.finalItem(k), 1, p.spu());
                    var b = new ResonantList(r, gx, C1_GATES_OFF).probe(p.t().frozen(), p.rows(), p.draw().prefixes()[k], p.finalItem(k), 1, p.spu());
                    boolean same = Arrays.equals(a.atOnset().c(), b.atOnset().c()) && Arrays.equals(a.atReadout().c(), b.atReadout().c());
                    Files.writeString(out.resolve("controls.txt"), "C1 equals the same run with the gate option off: " + same + " (seed " + p.draw().seed() + " pair " + k + ")\n",
                                      StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                    done = true;
                    if (!same) {
                        throw new ControlFailure("control: C1 is not bit-identical to the same run with the gate option off; no outcome is read");
                    }
                    return;
                }
            } finally {
                lock.unlock();
            }
        }

        private final java.util.concurrent.locks.ReentrantLock lock = new java.util.concurrent.locks.ReentrantLock();
    }

    // ------------------------------------------------------------------ probe-grid: the screen and G over the grid on the calibration pairs

    static final String GRID_HEADER_HEAD = "seed\tdrawn\tmisses\tscreened_out\tpassed";

    /** The conditions the grid runs, in column order: G, C1 (z_J held at 1) and C0 (loop open, gates off; its gain is 0, as the probe's C0). */
    static final ResonantList.Options[] GRID_ARMS = {G, C1, ResonantList.Options.OPEN};

    /** The legacy columns of a grid row (lamina-uii.1.5.7): the screen counts, the legacy transfers of G, C1 and C0 over the grid, the lists and the fate of each pair. */
    static String gridHeader() {
        StringBuilder h = new StringBuilder(GRID_HEADER_HEAD);
        for (String arm : new String[] {"", "c1_", "c0_"}) {
            for (double d : GRID) {
                h.append('\t').append(arm).append("transfer_d").append(d);
            }
        }
        return h.append("\tlists\tpair_fates").toString(); // the draw's lists (which pair stream was drawn) and the fate of each pair with its prefix length
    }

    /**
     * The header of the record: the legacy columns, then the strict transfers of each of the five conditions at each delay, the pairs in which L leads strictly at
     * readout under G at each delay, and the per-pair records (lamina-tud).
     */
    static String gridHeaderFull() {
        StringBuilder h = new StringBuilder(gridHeader());
        for (String c : ResonantListStrict.CONDS) {
            for (double d : GRID) {
                h.append("\ts_").append(c).append("_transfer_d").append(d);
            }
        }
        for (double d : GRID) {
            h.append("\ts_G_final_L_d").append(d);
        }
        return h.append("\tdetail").toString();
    }

    /** {@code leads} at the onset and the readout of a probe: the legacy transfer of (c). */
    private static boolean transfer(ResonantList.Probed pr, Pairs p, int k) {
        return ResonantListStudy.leads(pr.atOnset().c(), p.chunksOfP(k)) && ResonantListStudy.leads(pr.atReadout().c(), p.chunksOfL(k));
    }

    /**
     * The five conditions of the grid and the scored run (README, 2026-12-13 entry): G, C1, C0, and the two reported only: self-only, G with the read-back's gate forced
     * to 1 (the chunk's own gate stays on its self-excitation), and read-back removed, G with that gate forced to 0.
     */
    static ResonantList[] conditions(ListRecall r, float gx) {
        var g = new ResonantList(r, gx, G);
        return new ResonantList[] {g, new ResonantList(r, gx, C1), new ResonantList(r, 0f, ResonantList.Options.OPEN), g.withReadBackGate(1f), g.withReadBackGate(0f)};
    }

    /** The per-pair record of a probe of pair {@code k} under condition {@code cond}: the strict snapshots of P, L and every other chunk, and the motor order. */
    static ResonantListStrict.PairRun pairRun(Pairs p, int k, String cond, double delay, ResonantList.PerformedProbe pp) {
        return pairRun(p, k, cond, delay, pp, null);
    }

    /** {@link #pairRun} with the read-back split the probe recorded (null for none). */
    static ResonantListStrict.PairRun pairRun(Pairs p, int k, String cond, double delay, ResonantList.PerformedProbe pp, ResonantList.ReadBackSplit split) {
        int[] cp = p.chunksOfP(k), cl = p.chunksOfL(k);
        double[] sp = split == null ? null : new double[] {split.committedBefore(), split.restBefore(), split.committedAfter(), split.restAfter(),
                                                          split.appliedCommittedBefore(), split.appliedRestBefore(), split.appliedCommittedAfter(), split.appliedRestAfter()};
        return new ResonantListStrict.PairRun(Math.toIntExact(p.draw().seed()), k, cond, delay, ResonantListStudy.Snap.of(pp.probed().atOnset().c(), cp, cl),
                                              ResonantListStudy.Snap.of(pp.probed().atReadout().c(), cp, cl), pp.performed(), sp);
    }

    /**
     * The probe of pair {@code k} under condition {@code cond} at {@code delay} on {@code arms} ({@link #conditions}): the five conditions on their own arm, and the three
     * controls of lamina-c5b on G's: NOFINAL presents no final item, REV reads the rows of {@link Pairs#reversedRows}, NOUNL the rows of {@link Pairs#unlearnedSilenced}.
     * Everything else (the prefix, the delay, the clock, the frozen field and weights) is G's.
     */
    static ResonantList.PerformedProbe probeCond(ResonantList[] arms, Pairs p, int k, String cond, double delay, ResonantList.ReadBackSplit split) {
        int a = Arrays.asList(ResonantListStrict.CONDS).indexOf(cond);
        float[] rows = switch (cond) {
            case "REV" -> p.reversedRows();
            case "NOUNL" -> p.unlearnedSilenced();
            default -> p.rows();
        };
        if (a < 0 && !Arrays.asList(ResonantListStrict.CONTROLS).contains(cond)) {
            throw new IllegalArgumentException("condition " + cond);
        }
        int finalItem = cond.equals("NOFINAL") ? -1 : p.finalItem(k);
        return arms[Math.max(a, 0)].probePerformed(p.t().frozen(), rows, p.draw().prefixes()[k], finalItem, delay, p.spu(), split);
    }

    /** The per-pair record of one probe of pair {@code k} under {@code cond}: {@link #probeCond} with the read-back split recorded. */
    static ResonantListStrict.PairRun probeRun(ResonantList[] arms, Pairs p, int k, String cond, double delay) {
        var split = new ResonantList.ReadBackSplit(p.learned());
        return pairRun(p, k, cond, delay, probeCond(arms, p, k, cond, delay, split), split);
    }

    /**
     * One draw's row: the screen counts, then the legacy transfers of the scored pairs that passed at each grid delay under G, C1 and C0 (as before), then the lists and
     * "len:fate" of each pair (P passed, S screened out, M miss), then the strict readings of all five conditions (lamina-tud). The legacy columns are those of the
     * tie-counting reading, from the same probes.
     */
    static String gridRow(Pairs p, ListRecall r, float gx) {
        var arms = conditions(r, gx);
        var tally = new ResonantListStudy.Tally();
        int[][] transfers = new int[3][GRID.length];
        StringBuilder fates = new StringBuilder();
        List<ResonantListStrict.PairRun> runs = new ArrayList<>();
        for (int k = 0; k < p.fates().length; k++) {
            tally.pair(p.fates()[k]);
            fates.append(k == 0 ? "" : " ").append(p.draw().prefixes()[k].length).append(':').append(p.fates()[k] == Fate.PASSED ? 'P' : p.fates()[k] == Fate.SCREENED_OUT ? 'S' : 'M');
            if (p.fates()[k] != Fate.PASSED) {
                continue;
            }
            for (int a = 0; a < ResonantListStrict.ALL.length; a++) {
                for (int q = 0; q < GRID.length; q++) {
                    var split = new ResonantList.ReadBackSplit(p.learned());
                    var pp = probeCond(arms, p, k, ResonantListStrict.ALL[a], GRID[q], split);
                    if (a < 3) {
                        transfers[a][q] += transfer(pp.probed(), p, k) ? 1 : 0;
                    }
                    runs.add(pairRun(p, k, ResonantListStrict.ALL[a], GRID[q], pp, split));
                }
            }
        }
        StringBuilder row = new StringBuilder(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d", p.draw().seed(), tally.drawn(), tally.misses(), tally.screenedOut(), tally.passed()));
        for (int[] arm : transfers) {
            for (int t : arm) {
                row.append('\t').append(t);
            }
        }
        row.append('\t').append(Arrays.deepToString(p.draw().lists())).append('\t').append(fates);
        for (String c : ResonantListStrict.CONDS) {
            for (double d : GRID) {
                row.append('\t').append(ResonantListStrict.transfers(runs, c, d));
            }
        }
        for (double d : GRID) {
            row.append('\t').append(ResonantListStrict.finalL(runs, "G", d));
        }
        return row.append('\t').append(ResonantListStrict.encodeAll(runs)).toString();
    }

    /**
     * The report of the grid from its rows: the screen counts with the split by prefix length, G's transfers per delay with C1's and C0's beside them (reported only), and
     * d_in and d_late from G's alone.
     */
    static String gridReport(List<String[]> rows) {
        int n = GRID.length, drawn = 0, misses = 0, out_ = 0, passed = 0;
        int[][] transfers = new int[3][n];
        int[] byLen = new int[5], passedByLen = new int[5];
        for (String[] c : rows) {
            drawn += Integer.parseInt(c[1]);
            misses += Integer.parseInt(c[2]);
            out_ += Integer.parseInt(c[3]);
            passed += Integer.parseInt(c[4]);
            for (int a = 0; a < 3; a++) {
                for (int q = 0; q < n; q++) {
                    transfers[a][q] += Integer.parseInt(c[5 + a * n + q]);
                }
            }
            for (String f : c[5 + 3 * n + 1].split(" ")) {
                String[] lf = f.split(":");
                byLen[Integer.parseInt(lf[0])]++;
                passedByLen[Integer.parseInt(lf[0])] += lf[1].equals("P") ? 1 : 0;
            }
        }
        int scored = misses + passed;
        double[] d = dInDLate(transfers[0], scored); // d_in and d_late are chosen from G alone
        StringBuilder text = new StringBuilder(String.format(Locale.ROOT, "drawn pairs %d, misses %d, screened out %d, passed the screen %d (pass rate %.3f of drawn), scored %d%n", drawn, misses, out_, passed,
                                                             drawn == 0 ? 0.0 : (double) passed / drawn, scored));
        for (int len = 2; len <= 4; len++) {
            text.append(String.format(Locale.ROOT, "|P| = %d: %d of %d drawn passed the screen%n", len, passedByLen[len], byLen[len]));
        }
        for (int q = 0; q < n; q++) {
            text.append(String.format(Locale.ROOT, "delay %s: transfer G %d, C1 %d, C0 %d of %d scored%n", GRID[q], transfers[0][q], transfers[1][q], transfers[2][q], scored));
        }
        text.append(d[0] < 0 ? "no d_in under the declared reading: a scored run would report T4 for this reading; this report decides nothing\n" : String.format(Locale.ROOT, "d_in %s, d_late %s%n", d[0], d[1] < 0 ? "none" : d[1]));
        return text.toString();
    }

    /** The per-pair records of every row of a record, from the last column (the detail), in row order. */
    static List<ResonantListStrict.PairRun> pairRuns(List<String[]> rows) {
        List<ResonantListStrict.PairRun> runs = new ArrayList<>();
        for (String[] c : rows) {
            runs.addAll(ResonantListStrict.decodeAll(c[c.length - 1]));
        }
        return runs;
    }

    /** {@code pairs.tsv}: one line per pair, condition and delay, the columns of README "Readings fixed after acceptance" (the per-pair record). */
    static void writePairs(Path out, List<String[]> rows) throws IOException {
        StringBuilder b = new StringBuilder(ResonantListStrict.PairRun.TSV_HEADER).append('\n');
        for (var r : pairRuns(rows)) {
            b.append(r.tsv()).append('\n');
        }
        Files.writeString(out.resolve("pairs.tsv"), b.toString());
    }

    /**
     * The strict reading of the grid, beside the legacy report (lamina-tud): per delay the strict transfers of G, C1, C0, self-only and read-back removed over the scored
     * pairs, and the pairs in which L leads strictly at readout under G; d_in and d_late by the strict rules, and the legacy d_in and d_late of the same grid, said to agree
     * or differ; the pairs that switch between G and each other condition; C1's early-P by final-L cross-tab; and G's table of the onset class by the readout class.
     * d_in and d_late are chosen from G alone.
     */
    static String gridReportStrict(List<String[]> rows) {
        for (String[] c : rows) {
            requireRecords(c, ResonantListStrict.ALL.length * GRID.length); // every pair that passed has a record for each condition and control at each delay
        }
        int n = GRID.length, misses = 0, passed = 0;
        int[] legacyG = new int[n];
        for (String[] c : rows) {
            misses += Integer.parseInt(c[2]);
            passed += Integer.parseInt(c[4]);
            for (int q = 0; q < n; q++) {
                legacyG[q] += Integer.parseInt(c[5 + q]);
            }
        }
        int scored = misses + passed;
        var runs = pairRuns(rows);
        int[] tg = new int[n], fl = new int[n];
        for (int q = 0; q < n; q++) {
            tg[q] = ResonantListStrict.transfers(runs, "G", GRID[q]);
            fl[q] = ResonantListStrict.finalL(runs, "G", GRID[q]);
        }
        double[] ds = ResonantListStrict.dInDLate(GRID, tg, fl, scored), dl = dInDLate(legacyG, scored);
        StringBuilder t = new StringBuilder("strict reading (decides d_in, d_late and criterion (c); the legacy tie-counting reading above is beside it)\n");
        for (int q = 0; q < n; q++) {
            double d = GRID[q];
            t.append(String.format(Locale.ROOT, "delay %s: strict transfer G %d, C1 %d, C0 %d, self-only %d, read-back removed %d of %d scored; L strictly leads at readout under G in %d of %d scored%n", d, tg[q],
                                   ResonantListStrict.transfers(runs, "C1", d), ResonantListStrict.transfers(runs, "C0", d), ResonantListStrict.transfers(runs, "SELF", d),
                                   ResonantListStrict.transfers(runs, "NORB", d), scored, fl[q], scored));
        }
        t.append(ds[0] < 0 ? "no d_in (strict): a scored run would report T4 for this reading; this report decides nothing\n"
                           : String.format(Locale.ROOT, "d_in (strict) %s, %s%n", ds[0], ds[1] < 0 ? "no d_late in the grid (strict)" : "d_late (strict) " + ds[1]));
        t.append(dl[0] < 0 ? "legacy: no d_in" : String.format(Locale.ROOT, "legacy d_in %s, %s", dl[0], dl[1] < 0 ? "no d_late in the grid" : "d_late " + dl[1]));
        t.append(dl[0] == ds[0] && dl[1] == ds[1] ? "; the strict and legacy delays agree\n" : "; the strict and legacy delays DIFFER: the scored run is given both explicitly (DIN, DLATE and LEGACY_DIN, LEGACY_DLATE) and run under each at its own delays\n");
        for (int q = 0; q < n; q++) {
            StringBuilder line = new StringBuilder(String.format(Locale.ROOT, "delay %s: pairs switching from G (gained, lost)", GRID[q]));
            for (String c : new String[] {"C1", "C0", "SELF", "NORB"}) {
                int[] sw = ResonantListStrict.switches(runs, c, GRID[q]);
                line.append(String.format(Locale.ROOT, "; %s +%d -%d", c, sw[0], sw[1]));
            }
            int[] cap = ResonantListStrict.capture(runs, "C1", GRID[q]), gcap = ResonantListStrict.capture(runs, "G", GRID[q]);
            line.append(String.format(Locale.ROOT, "; C1 early-P by final-L: both %d, P only %d, L only %d, neither %d (G: %d, %d, %d, %d)%n", cap[0], cap[1], cap[2], cap[3], gcap[0], gcap[1], gcap[2], gcap[3]));
            t.append(line);
        }
        for (int q = 0; q < n; q++) {
            t.append(String.format(Locale.ROOT, "G only, at delay %s, onset class by readout class (%d pairs run):%n%s", GRID[q], ResonantListStrict.at(runs, "G", GRID[q]).size(),
                                   ResonantListStrict.lateTable(ResonantListStrict.at(runs, "G", GRID[q]))));
        }
        t.append("the three controls of lamina-c5b (reported only; no outcome, claim, d_in or d_late reads them; declared on 2026-12-13 after the grid under tag lamina-tud-2 was launched and before its output was read; that grid does not contain them)\n");
        for (int q = 0; q < n; q++) {
            t.append(ResonantListStrict.controlsText(runs, GRID[q]));
        }
        return t.toString();
    }

    /** d_in and d_late by their rules (README "d_in", "d_late") from per-delay transfers over {@code scored} pairs (the misses are non-transfers in the denominator). -1 when none. */
    static double[] dInDLate(int[] transfers, int scored) {
        double in = -1, late = -1;
        for (int q = 0; q < GRID.length && in < 0; q++) {
            if (scored > 0 && transfers[q] >= GRID_IN * scored) {
                in = GRID[q];
            }
        }
        if (in >= 0) {
            for (int q = 0; q < GRID.length && late < 0; q++) {
                if (GRID[q] > in && scored > 0 && transfers[q] <= GRID_LATE * scored) {
                    late = GRID[q];
                }
            }
        }
        return new double[] {in, late};
    }

    /**
     * The screen with its pass count and condition G over the grid on the calibration pairs (seeds 11 to 18, 5 pairs each), then d_in and d_late by their rules;
     * writes {@code grid.txt}. T4 (no d_in) is reported, not an error.
     */
    static String probeGrid(Path out, int n, int[] seeds, int pairs, int threads, ListRecall r, float gx, int b1Spu) throws Exception {
        requireGx(gx);
        Files.createDirectories(out);
        String config = String.format(Locale.ROOT, "probe-grid n %d seeds %s pairs %d pairs-stream spikeC gx %s spu %d %s %s", n, Arrays.toString(seeds), pairs, gx, r.stepsPerUnit(), b1Config(b1Spu), SCORING);
        var log = new DrawLog(out, config, gridHeaderFull());
        var control = new C1Control(out);
        var pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<String>> fs = new ArrayList<>();
            for (int s : seeds) {
                fs.add(log.has(s) ? null : pool.submit(() -> {
                    var p = prepare(s, n, pairs, r, gx, b1Spu, true);
                    control.check(p, r, gx);
                    return gridRow(p, r, gx);
                }));
            }
            for (int q = 0; q < seeds.length; q++) {
                if (fs.get(q) != null) {
                    try {
                        log.append(seeds[q], fs.get(q).get());
                    } catch (java.util.concurrent.ExecutionException e) {
                        if (e.getCause() instanceof ControlFailure cf) {
                            throw cf;
                        }
                        throw e;
                    }
                }
            }
        } finally {
            pool.shutdown();
        }
        String text = gridReport(log.table()) + gridReportStrict(log.table());
        Files.writeString(out.resolve("grid.txt"), text);
        writePairs(out, log.table());
        return text;
    }

    // ------------------------------------------------------------------ probe: the scored run

    static final String PROBE_HEADER = "seed\tdrawn\tmisses\tscreened_out\tpassed\tearly_g\ttransfer_g\ttransfer_c1\twrong_winner_g\tfoil_runs\tno_eligible_foil\tfoil_above\tfoil_wrong\ttransfer_late\tmotor_order_g\ttransfer_c0\tg_differs_c1";

    /** One draw of the scored probe at {@code dIn} (and {@code dLate}, or -1 for none): the counts of (c) and, per pair run, the order the motor side performed under G. */
    static String probeRow(Pairs p, ListRecall r, float gx, double dIn, double dLate) {
        var g = new ResonantList(r, gx, G);
        var c1 = new ResonantList(r, gx, C1);
        var c0 = new ResonantList(r, 0f, ResonantList.Options.OPEN);
        var t = new ResonantListStudy.Tally();
        StringBuilder motor = new StringBuilder();
        for (int k = 0; k < p.fates().length; k++) {
            var fate = p.fates()[k];
            t.pair(fate);
            if (fate != Fate.PASSED) {
                continue;
            }
            int[] prefix = p.draw().prefixes()[k];
            var f = p.t().frozen();
            var main = g.probePerformed(f, p.rows(), prefix, p.finalItem(k), dIn, p.spu());
            var pr = finite(main.probed());
            boolean early = ResonantListStudy.leads(pr.atOnset().c(), p.chunksOfP(k)), takeover = ResonantListStudy.leads(pr.atReadout().c(), p.chunksOfL(k));
            t.hit(Measure.EARLY_WINNER_G, fate, early);
            t.hit(Measure.TRANSFER_G, fate, early && takeover);
            t.hit(Measure.WRONG_WINNER_G, fate, ResonantListStudy.wrongWinner(pr.atReadout().c(), p.chunksOfP(k), p.chunksOfL(k)));
            motor.append(k).append(':').append(Arrays.toString(main.performed())).append(' ');
            var q = finite(c1.probe(f, p.rows(), prefix, p.finalItem(k), dIn, p.spu()));
            t.hit(Measure.TRANSFER_C1, fate, ResonantListStudy.leads(q.atOnset().c(), p.chunksOfP(k)) && ResonantListStudy.leads(q.atReadout().c(), p.chunksOfL(k)));
            // non-vacuity of C1: z_J reaches the readings, so G's c differs from C1's on some probe of the run (README "Criterion (c), controls")
            t.hit(Measure.G_DIFFERS_FROM_C1, fate, !Arrays.equals(pr.atOnset().c(), q.atOnset().c()) || !Arrays.equals(pr.atReadout().c(), q.atReadout().c()));
            var z = finite(c0.probe(f, p.rows(), prefix, p.finalItem(k), dIn, p.spu())); // C0: loop open, gates off (the RDR-102 field), reported only
            t.hit(Measure.TRANSFER_C0, fate, ResonantListStudy.leads(z.atOnset().c(), p.chunksOfP(k)) && ResonantListStudy.leads(z.atReadout().c(), p.chunksOfL(k)));
            int foil = p.draw().foils()[k];
            if (foil < 0) {
                t.foil(fate, -1, null);
            } else {
                var fr = finite(g.probe(f, p.rows(), prefix, foil, dIn, p.spu()));
                int[] presented = Arrays.copyOf(prefix, prefix.length + 1);
                presented[prefix.length] = foil;
                t.foil(fate, foil, foilOf(fr.atReadout().c(), p.t().sets(), presented));
            }
            if (dLate >= 0) {
                var lr = finite(g.probe(f, p.rows(), prefix, p.finalItem(k), dLate, p.spu()));
                t.hit(Measure.TRANSFER_LATE, fate, ResonantListStudy.leads(lr.atOnset().c(), p.chunksOfP(k)) && ResonantListStudy.leads(lr.atReadout().c(), p.chunksOfL(k)));
            }
        }
        return String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%s\t%d\t%d", p.draw().seed(), t.drawn(), t.misses(), t.screenedOut(), t.passed(),
                             t.hits(Measure.EARLY_WINNER_G), t.hits(Measure.TRANSFER_G), t.hits(Measure.TRANSFER_C1), t.hits(Measure.WRONG_WINNER_G), t.foilRuns(), t.noEligibleFoil(), t.foilAbove(),
                             t.hits(Measure.FOIL_WRONG), t.hits(Measure.TRANSFER_LATE), motor.toString().trim().replace("\t", " "), t.hits(Measure.TRANSFER_C0), t.hits(Measure.G_DIFFERS_FROM_C1));
    }

    /** README "Criterion (c), controls": z_J must reach the readings, so G's c differs from C1's on some probe of the run; with none, (c-i) = 0 says nothing and the run is T0. */
    static void requireGDiffers(int probes, int differing) {
        if (probes > 0 && differing == 0) {
            throw new ControlFailure("control: G's c never differs from C1's on any of " + probes + " probes of the run, so (c-i) is not read from z_J; no outcome is read");
        }
    }

    /** README "Outcomes of (c)", in order; T0 is a control failure and never reaches here. */
    static String outcome(ListRecallStudy.Decision d, int ci, int cii, int ciii, int civ, boolean dLateExists) {
        if (d == ListRecallStudy.Decision.NOT_MET) {
            return "T4";
        }
        if (ci > 0) {
            return "T2";
        }
        if (cii > 0 || ciii > 0) {
            return "T3";
        }
        if (d == ListRecallStudy.Decision.MET) {
            return !dLateExists || civ > 0 ? "T1w" : "T1";
        }
        return civ == 0 ? "T5" : "UNCLASSIFIED";
    }

    /** The late test (c-iv) under the strict reading: whether the window is shown closed at d_late (README "Readings fixed after acceptance", outcomes v3). */
    enum Closure {
        /** No d_late in the grid, or a d_late at which no pair was run: closure was not tested. */
        NOT_TESTED,
        /** The upper 95% Wilson bound on the rate of strict L at readout at d_late, over the pairs run late, is below .10. */
        HOLDS,
        /** The lower 95% Wilson bound on that rate is above .10. */
        VIOLATED,
        /** The interval holds .10: neither shown closed nor shown open. */
        UNDECIDED
    }

    /** The closure bar .10 is an engineering choice that mirrors the .90 transfer bar ({@link #PRESENT_BAR}): the window is closed when L leads in under a tenth of the pairs run late. It is not derived. */
    static final double CLOSURE_BAR = .10, Z95 = 1.959964;

    /** The late test from the count of pairs in which L strictly leads at readout at d_late, over the pairs run there. */
    static Closure closure(boolean dLateExists, int civ, int run) {
        if (!dLateExists || run == 0) {
            return Closure.NOT_TESTED;
        }
        var w = TestStats.wilson(civ, run, Z95);
        return w.hi() < CLOSURE_BAR ? Closure.HOLDS : w.lo() > CLOSURE_BAR ? Closure.VIOLATED : Closure.UNDECIDED;
    }

    /**
     * The outcomes of (c), version 3 (README "Readings fixed after acceptance", the table of every combination): the first that applies. T4: the rule stops NOT MET.
     * T2: (c-i) is nonzero. T3: (c-ii) or (c-iii) is nonzero. With present MET: T1 when closure holds, T1w when it is not shown (not tested, violated or
     * undecided). T1 also needs at least one foil run: with none, (c-iii) was not measured and the outcome is T1w. With present undecided at the cap: T5 when
     * closure holds, T5w when it is violated, T5n otherwise (not tested or undecided); the foil count does not change these. T0, a control failure, never
     * reaches here. {@code d} is never CONTINUE.
     */
    static String outcomeStrict(ListRecallStudy.Decision d, int ci, int cii, int ciii, Closure closure, int foilRuns) {
        if (d == ListRecallStudy.Decision.CONTINUE) {
            throw new IllegalArgumentException("no outcome while the rule continues");
        }
        if (d == ListRecallStudy.Decision.NOT_MET) {
            return "T4";
        }
        if (ci > 0) {
            return "T2";
        }
        if (cii > 0 || ciii > 0) {
            return "T3";
        }
        if (d == ListRecallStudy.Decision.MET) {
            return closure == Closure.HOLDS && foilRuns > 0 ? "T1" : "T1w";
        }
        return switch (closure) {
            case HOLDS -> "T5";
            case VIOLATED -> "T5w";
            case NOT_TESTED, UNDECIDED -> "T5n";
        };
    }

    /** The columns the strict reading adds to a probe row, after the legacy ones (README, 2026-12-13 entry). */
    static final String PROBE_STRICT_HEADER = "s_early_p_g\ts_transfer_g\ts_transfer_c1\ts_transfer_c0\ts_transfer_self\ts_transfer_norb\ts_wrong_winner_g\ts_foil_runs\ts_no_eligible_foil\t"
                                              + "s_foil_above\ts_foil_wrong\ts_g_differs_c1\ts_final_l_at_late\tlate_eligible\tlate_run\tdelays\tdetail";

    static String probeHeaderFull() { return PROBE_HEADER + "\t" + PROBE_STRICT_HEADER; }

    /** The index of the first strict column of a probe row: the legacy header's width. */
    static final int PS = PROBE_HEADER.split("\t").length;

    /** The number of numeric strict columns: from s_early_p_g to late_run. */
    static final int PS_NUM = 15;

    /** A delay pair is not a late window unless d_late is after d_in; the same delays under either reading. */
    static void requireLateAfterIn(String reading, double in, double late) {
        if (in >= 0 && late >= 0 && late <= in) {
            throw new ControlFailure("d_late " + late + " is not after d_in " + in + " (" + reading + " reading): the late run would repeat the d_in run and double its counts; no outcome is read");
        }
    }

    /** A reading of a chunk vector that is missing or not finite is T0, whatever delay it was made at. */
    static ResonantList.Probed finite(ResonantList.Probed pr) {
        ResonantListStudy.requireFinite(pr.atOnset().c());
        ResonantListStudy.requireFinite(pr.atReadout().c());
        return pr;
    }

    /** The foil's readout of one chunk vector: finite, or T0. */
    static ResonantListStudy.FoilReadout foilOf(float[] readout, int[][] sets, int[] presented) {
        ResonantListStudy.requireFinite(readout);
        return ResonantListStudy.foilReadout(readout, sets, presented);
    }

    /**
     * One draw of the scored probe under both readings (lamina-tud). The strict reading decides: all five conditions are probed at the strict d_in, and G at the strict
     * d_late when there is one. The declared (tie-counting) reading is {@link #probeRow} at its own delays {@code lIn} and {@code lLate}. A negative {@code sIn} or
     * {@code lIn} is that reading's T4 (no d_in): its columns are NA and nothing is probed for it. The (c-ii) and (c-iii) counts and the G-differs-from-C1 control of the
     * strict reading are read at the strict delays and use the tie-counting winner, as the screen does.
     */
    static String probeRowFull(Pairs p, ListRecall r, float gx, double sIn, double sLate, double lIn, double lLate) {
        requireLateAfterIn("strict", sIn, sLate);
        requireLateAfterIn("declared", lIn, lLate);
        String srow = sIn >= 0 ? probeRow(p, r, gx, sIn, sLate) : null;
        String lrow = lIn < 0 ? null : srow != null && lIn == sIn && lLate == sLate ? srow : probeRow(p, r, gx, lIn, lLate);
        String[] base = (srow != null ? srow : lrow).split("\t", -1);
        String legacy = lrow != null ? lrow : String.join("\t", base[0], base[1], base[2], base[3], base[4]) + "\tNA".repeat(PS - 5); // the screen counts are not a legacy measure
        String legacyDelays = lIn < 0 ? "declared T4 (no d_in)" : lIn == sIn && lLate == sLate ? "same" : lIn + "/" + (lLate < 0 ? "none" : Double.toString(lLate));
        if (srow == null) {
            return legacy + "\tNA".repeat(PS_NUM) + "\t" + legacyDelays + "\t-";
        }
        String[] sc = srow.split("\t", -1);
        var arms = conditions(r, gx);
        List<ResonantListStrict.PairRun> runs = new ArrayList<>();
        for (int k = 0; k < p.fates().length; k++) {
            if (p.fates()[k] != Fate.PASSED) {
                continue;
            }
            for (String cond : ResonantListStrict.ALL) {
                runs.add(probeRun(arms, p, k, cond, sIn));
            }
            if (sLate >= 0) {
                runs.add(probeRun(arms, p, k, "G", sLate));
            }
        }
        int early = (int) ResonantListStrict.at(runs, "G", sIn).stream().filter(ResonantListStrict.PairRun::strictEarlyP).count();
        StringBuilder row = new StringBuilder(legacy).append('\t').append(early);
        for (String c : ResonantListStrict.CONDS) {
            row.append('\t').append(ResonantListStrict.transfers(runs, c, sIn));
        }
        row.append('\t').append(sc[8]).append('\t').append(sc[9]).append('\t').append(sc[10]).append('\t').append(sc[11]).append('\t').append(sc[12]).append('\t').append(sc[16]);
        row.append('\t').append(sLate >= 0 ? Integer.toString(ResonantListStrict.finalL(runs, "G", sLate)) : "NA");
        row.append('\t').append(sc[4]).append('\t').append(sLate >= 0 ? ResonantListStrict.at(runs, "G", sLate).size() : 0);
        return row.append('\t').append(legacyDelays).append('\t').append(ResonantListStrict.encodeAll(runs)).toString();
    }

    /** A row's per-pair records are the ones its counts say: {@code passed} pairs times the conditions and delays run. A truncated or edited row is T0. */
    static void requireRecords(String[] row, int expectedPerPass) {
        int passed = Integer.parseInt(row[4]);
        String detail = row[row.length - 1];
        int have = detail.equals("-") ? 0 : detail.split(";", -1).length;
        if (have != passed * expectedPerPass) {
            throw new ControlFailure("seed " + row[0] + ": its detail holds " + have + " pair records, not the " + passed * expectedPerPass + " that " + passed + " passed pairs make; the row is truncated or edited, no outcome is read");
        }
    }

    /** The (c-iii) count as printed: over no foil run it is no evidence, never "0 of 0". */
    static String foilText(int foilWrong, int foilRuns, int noFoil, int foilAbove) {
        if (foilRuns == 0) {
            return String.format(Locale.ROOT, "(c-iii) no foil run, no evidence (%d pairs without an eligible foil)", noFoil);
        }
        return String.format(Locale.ROOT, "(c-iii) foil readouts wrong %d of %d runs (%d pairs without an eligible foil, %d foil readouts with a chunk above .2)", foilWrong, foilRuns, noFoil, foilAbove);
    }

    /** The foil counts nest: wrong within above within the runs, and the runs plus the pairs with no eligible foil are the passed pairs. Else T0. */
    static void requireFoil(String what, int passed, int foilRuns, int noFoil, int foilAbove, int foilWrong) {
        if (foilWrong < 0 || foilWrong > foilAbove || foilAbove > foilRuns || noFoil < 0 || foilRuns + noFoil != passed) {
            throw new ControlFailure(what + ": foil counts do not nest (wrong " + foilWrong + ", above .2 " + foilAbove + ", runs " + foilRuns + ", no eligible foil " + noFoil + ", passed " + passed + "); no outcome is read");
        }
    }

    /** The counts a Wilson interval is given are counts: each within its parent, else T0 (a doubled run, a hand-edited row). */
    static void requireCounts(String what, int scored, int passed, int[] ofPassed, int late, int run, int eligible) {
        if (passed < 0 || passed > scored) {
            throw new ControlFailure(what + ": passed " + passed + " is not within scored " + scored + "; no outcome is read");
        }
        for (int v : ofPassed) {
            if (v < 0 || v > passed) {
                throw new ControlFailure(what + ": a count of " + v + " is not within the " + passed + " pairs that passed; no outcome is read");
            }
        }
        if (late < 0 || late > run || run > eligible) {
            throw new ControlFailure(what + ": late count " + late + " of " + run + " run of " + eligible + " eligible is not nested; no outcome is read");
        }
    }

    /**
     * Criterion (c), scored: blocks of {@code draws} draws of {@code pairs} pairs, Wilson at the look's z on the strict transfers under G among the scored pairs so far
     * (MET at a lower bound of at least .90), with the declared tie-counting reading run beside it to its own stop at the same delays. Needs g_X and d_in; {@code dLate}
     * is -1 when the grid has none.
     */
    static ListRecallStudy.Decision probe(Path out, int n, int pairs, int draws, int blocks, int seed0, int threads, ListRecall r, float gx, int b1Spu, double dIn, double dLate) throws Exception {
        return probe(out, n, pairs, draws, blocks, seed0, threads, r, gx, b1Spu, dIn, dLate, dIn, dLate);
    }

    /**
     * {@link #probe} with the declared reading's own delays: each is a grid delay or -1 (none). A -1 {@code dIn} or {@code legacyIn} is that reading's T4, reported as such; the
     * scored run is still made for the other. With neither, the run is not made.
     */
    static ListRecallStudy.Decision probe(Path out, int n, int pairs, int draws, int blocks, int seed0, int threads, ListRecall r, float gx, int b1Spu, double dIn, double dLate, double legacyIn,
                                          double legacyLate) throws Exception {
        requireGx(gx);
        if (Double.isNaN(dIn) || Double.isNaN(dLate) || Double.isNaN(legacyIn) || Double.isNaN(legacyLate)) {
            throw new ControlFailure("a delay is not given: the strict and the declared delays are each a grid delay or none; the harness does not guess");
        }
        requireLateAfterIn("strict", dIn, dLate);
        requireLateAfterIn("declared", legacyIn, legacyLate);
        Files.createDirectories(out);
        if (dIn < 0 && legacyIn < 0) {
            note(out, "no d_in under either reading: outcome T4 under both, the scored run is not made");
            return ListRecallStudy.Decision.NOT_MET;
        }
        String config = String.format(Locale.ROOT, "probe n %d pairs %d draws %d blocks %d seed0 %d gx %s din %s dlate %s spu %d %s legacy-din %s legacy-dlate %s %s", n, pairs, draws, blocks, seed0, gx, dIn, dLate,
                                      r.stepsPerUnit(), b1Config(b1Spu), legacyIn, legacyLate, SCORING);
        var log = new DrawLog(out, config, probeHeaderFull());
        note(out, config);
        var control = new C1Control(out);
        return blocks(out, log, draws, blocks, seed0, threads, seed -> {
            try {
                var p = prepare(seed, n, pairs, r, gx, b1Spu, false);
                control.check(p, r, gx);
                return probeRowFull(p, r, gx, dIn, dLate, legacyIn, legacyLate);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }, probeJudgeBoth(out, pairs, draws, blocks, dIn, dLate, legacyIn, legacyLate));
    }

    /**
     * The strict reading of the scored run, from its rows: per condition the strict transfers at d_in over the scored pairs, the switches from G, C1's early-P by
     * final-L cross-tab, G's table of the onset class by the readout class at d_in and at d_late (G only), and (c-iv): the pairs in which L leads strictly at readout at
     * d_late, over the pairs run there. Eligible pairs are the pairs that passed the screen, which are the pairs run late; misses and screened-out pairs are not run. A d_late
     * that is not in the grid is said so, apart from a count of zero; a count of zero over no run is no evidence.
     */
    static String probeReportStrict(List<String[]> rows, double sIn, double sLate) {
        int misses = 0, passed = 0;
        for (String[] c : rows) {
            misses += Integer.parseInt(c[2]);
            passed += Integer.parseInt(c[4]);
        }
        int scored = misses + passed;
        var runs = pairRuns(rows);
        StringBuilder t = new StringBuilder(String.format(Locale.ROOT, "strict reading at d_in %s over %d scored pairs (%d misses, %d passed the screen)%n", sIn, scored, misses, passed));
        for (String c : ResonantListStrict.CONDS) {
            t.append(String.format(Locale.ROOT, "%s: strict transfers %d of %d scored%n", c, ResonantListStrict.transfers(runs, c, sIn), scored));
        }
        for (String c : new String[] {"C1", "C0", "SELF", "NORB"}) {
            int[] sw = ResonantListStrict.switches(runs, c, sIn);
            t.append(String.format(Locale.ROOT, "%s against G: gained %d, lost %d%n", c, sw[0], sw[1]));
        }
        for (String c : new String[] {"G", "C1"}) {
            int[] cap = ResonantListStrict.capture(runs, c, sIn);
            t.append(String.format(Locale.ROOT, "%s early-P by final-L: both %d, P only %d, L only %d, neither %d%n", c, cap[0], cap[1], cap[2], cap[3]));
        }
        t.append("G only, at d_in, onset class by readout class:\n").append(ResonantListStrict.lateTable(ResonantListStrict.at(runs, "G", sIn)));
        t.append("the three controls of lamina-c5b (reported only; no outcome, claim, d_in or d_late reads them; declared on 2026-12-13 after the grid under tag lamina-tud-2 was launched and before its output was read; that grid does not contain them)\n");
        t.append(ResonantListStrict.controlsText(runs, sIn));
        if (sLate < 0) {
            t.append(String.format(Locale.ROOT, "no d_late in the grid: (c-iv) was not run; eligible pairs %d, run 0: closure not tested, no evidence about the late window%n", passed));
        } else {
            var late = ResonantListStrict.at(runs, "G", sLate);
            int lead = ResonantListStrict.finalL(runs, "G", sLate);
            t.append(String.format(Locale.ROOT, "(c-iv) at d_late %s: L leads strictly at readout in %d of %d run pairs (eligible %d, scored %d)%s%n", sLate, lead, late.size(), passed, scored,
                                   late.isEmpty() ? "; none run: no evidence" : "; interval " + TestStats.wilson(lead, late.size(), Z95) + ", closure " + closure(true, lead, late.size())));
            t.append("G only, at d_late, onset class by readout class:\n").append(ResonantListStrict.lateTable(late));
        }
        return t.toString();
    }

    /** One reading's decision, frozen at the first block that decided it: the rule stops a reading at its own first decision. Block 0 is a reading that has no d_in. */
    private record Frozen(ListRecallStudy.Decision decision, String text, int block) {
        String report(String reading) {
            return reading + (block == 0 ? ": " : " frozen at block " + block + ": ") + text;
        }
    }

    /**
     * The look of the scored run under both readings. The strict reading decides the run (Wilson on its transfers under G, the outcome of version 3); the declared
     * tie-counting reading is run to its own stop at its own delays. Blocks continue until both readings have stopped or the cap; each reading's first decision is recorded
     * and frozen, and later blocks report it as such. A reading with no d_in is reported as T4 from the start. A refusal raised by the declared reading is reported beside
     * the strict line, never instead of it; one raised by the strict reading is T0 and propagates. The decision handed back is the strict one, or the declared one when
     * the strict reading has no d_in.
     */
    static Judge probeJudgeBoth(Path out, int pairs, int draws, int blocks, double sIn, double sLate, double legacyIn, double legacyLate) {
        Judge legacy = legacyIn < 0 ? null : probeJudge(out, pairs, draws, blocks, legacyLate);
        Frozen[] fz = new Frozen[2]; // [0] strict, [1] declared; a judge is made for one pass over the blocks, and a resumed run rereads them in order
        return (rows, block) -> {
            if (block == 1) {
                fz[0] = null;
                fz[1] = null;
            }
            String strictText = sIn < 0 ? freeze(fz, 0, ListRecallStudy.Decision.NOT_MET, "no d_in (outcome T4); the scored run is not made for this reading", 0) : strictStep(out, rows, block, pairs, draws, blocks, sIn, sLate, fz);
            String declaredText;
            if (legacyIn < 0) {
                declaredText = freeze(fz, 1, ListRecallStudy.Decision.NOT_MET, "no d_in (outcome T4); the scored run is not made for this reading", 0);
            } else if (fz[1] != null) {
                declaredText = fz[1].report("declared reading");
            } else {
                try {
                    Look l = legacy.judge(rows, block);
                    declaredText = l.decision() == ListRecallStudy.Decision.CONTINUE ? "declared reading: " + l.text() : freeze(fz, 1, l.decision(), l.text(), block);
                } catch (ControlFailure cf) {
                    if (sIn < 0) {
                        throw cf; // nothing beside it to report it beside
                    }
                    declaredText = freeze(fz, 1, ListRecallStudy.Decision.CONTINUE, "refused (T0 for this reading): " + cf.getMessage(), block);
                }
            }
            boolean both = fz[0] != null && fz[1] != null;
            var decision = !both ? ListRecallStudy.Decision.CONTINUE : sIn >= 0 ? fz[0].decision() : fz[1].decision();
            return new Look(decision, strictText + "; " + declaredText);
        };
    }

    private static String freeze(Frozen[] fz, int which, ListRecallStudy.Decision d, String text, int block) {
        fz[which] = new Frozen(d, text, block);
        return fz[which].report(which == 0 ? "strict reading" : "declared reading");
    }

    /** The strict reading's look at a block: its line, and when it decides, its outcome and reports, frozen. */
    private static String strictStep(Path out, List<String[]> rows, int block, int pairs, int draws, int blocks, double sIn, double sLate, Frozen[] fz) throws IOException {
        if (fz[0] != null) {
            return fz[0].report("strict reading");
        }
        for (String[] c : rows) {
            requireRecords(c, ResonantListStrict.ALL.length + (sLate >= 0 ? 1 : 0));
        }
        long[] v = new long[PS + PS_NUM];
        for (String[] c : rows) {
            for (int q = 1; q < 5; q++) {
                v[q] += Integer.parseInt(c[q]);
            }
            for (int q = PS; q < PS + PS_NUM; q++) {
                v[q] += c[q].equals("NA") ? 0 : Integer.parseInt(c[q]);
            }
        }
        int drawn = (int) v[1], misses = (int) v[2], screened = (int) v[3], passed = (int) v[4];
        int early = (int) v[PS], transfer = (int) v[PS + 1], c1 = (int) v[PS + 2], c0 = (int) v[PS + 3], self = (int) v[PS + 4], norb = (int) v[PS + 5], wrong = (int) v[PS + 6],
            foilRuns = (int) v[PS + 7], noFoil = (int) v[PS + 8], foilAbove = (int) v[PS + 9], foilWrong = (int) v[PS + 10], differs = (int) v[PS + 11], civ = (int) v[PS + 12],
            eligible = (int) v[PS + 13], run = (int) v[PS + 14];
        int scored = misses + passed;
        requireCounts("strict reading", scored, passed, new int[] {early, transfer, c1, c0, self, norb, wrong, differs, foilRuns, run}, civ, run, eligible);
        requireFoil("strict reading", passed, foilRuns, noFoil, foilAbove, foilWrong);
        var w = scored == 0 ? null : TestStats.wilson(transfer, scored, ListRecallStudy.lookZ(draws * pairs, blocks)[block - 1]);
        var d = w == null ? (block == blocks ? ListRecallStudy.Decision.UNDECIDED_AT_CAP : ListRecallStudy.Decision.CONTINUE)
                          : w.lo() >= PRESENT_BAR ? ListRecallStudy.Decision.MET
                          : w.hi() < PRESENT_BAR ? ListRecallStudy.Decision.NOT_MET
                          : block == blocks ? ListRecallStudy.Decision.UNDECIDED_AT_CAP : ListRecallStudy.Decision.CONTINUE;
        var cl = closure(sLate >= 0, civ, run);
        String fourth;
        if (sLate < 0) {
            fourth = "(c-iv) not run: no d_late in the grid, closure not tested, no evidence";
        } else if (run == 0) {
            fourth = String.format(Locale.ROOT, "(c-iv) at d_late %s: none run (eligible %d), closure not tested, no evidence", sLate, eligible);
        } else {
            fourth = String.format(Locale.ROOT, "(c-iv) pairs with L strictly leading at readout at d_late %s: %d of %d run (eligible %d), 95%% interval %s, closure %s; exact-zero form: %s", sLate, civ, run, eligible,
                                   TestStats.wilson(civ, run, Z95), cl, civ == 0 ? "zero observed" : "nonzero");
        }
        String line = String.format(Locale.ROOT, "strict reading, outcomes v3: block %d: drawn pairs %d, misses %d, screened out %d (screen pass rate %.3f of drawn), scored %d; strict transfer under G %d (interval %s) -> %s; "
                                                 + "early winner (strict) %d of %d scored; (c-i) C1 strict transfers %d; (c-ii) wrong winners %d; %s; %s; C0 %d, self-only %d, read-back removed %d strict transfers (reported only); pairs on which G's c differs from C1's %d",
                                    block, drawn, misses, screened, drawn == 0 ? 0.0 : (double) passed / drawn, scored, transfer, w, d, early, scored, c1, wrong, foilText(foilWrong, foilRuns, noFoil, foilAbove), fourth, c0, self, norb, differs);
        if (d == ListRecallStudy.Decision.CONTINUE) {
            return line;
        }
        try {
            requireGDiffers(passed, differs);
        } catch (ControlFailure cf) {
            note(out, line + "; T0: " + cf.getMessage());
            throw cf;
        }
        line += "; outcome " + outcomeStrict(d, c1, wrong, foilWrong, cl, foilRuns);
        Files.createDirectories(out);
        Files.writeString(out.resolve("strict-report.txt"), probeReportStrict(rows, sIn, sLate));
        writePairs(out, rows);
        return freeze(fz, 0, d, line, block);
    }

    /** The look of the scored probe after a block (README "Criterion (c), present"): Wilson on the transfers under G among the scored pairs of the blocks so far, the absent counts, C0, and the outcome. */
    static Judge probeJudge(Path out, int pairs, int draws, int blocks, double dLate) {
        int per = draws * pairs;
        return (rows, block) -> {
            int drawn = 0, misses = 0, screened = 0, passed = 0, early = 0, transfer = 0, c1 = 0, wrong = 0, foilRuns = 0, noFoil = 0, foilAbove = 0, foilWrong = 0, late = 0, c0 = 0, differs = 0;
            for (String[] c : rows) {
                int[] v = new int[14];
                for (int q = 1; q < 14; q++) {
                    v[q] = Integer.parseInt(c[q]);
                }
                drawn += v[1];
                misses += v[2];
                screened += v[3];
                passed += v[4];
                early += v[5];
                transfer += v[6];
                c1 += v[7];
                wrong += v[8];
                foilRuns += v[9];
                noFoil += v[10];
                foilAbove += v[11];
                foilWrong += v[12];
                late += v[13];
                c0 += Integer.parseInt(c[15]);
                differs += Integer.parseInt(c[16]);
            }
            int scored = misses + passed;
            requireCounts("declared reading", scored, passed, new int[] {early, transfer, c1, wrong, c0, differs, foilRuns}, late, passed, passed);
            requireFoil("declared reading", passed, foilRuns, noFoil, foilAbove, foilWrong);
            var w = scored == 0 ? null : TestStats.wilson(transfer, scored, ListRecallStudy.lookZ(per, blocks)[block - 1]);
            var d = w == null ? (block == blocks ? ListRecallStudy.Decision.UNDECIDED_AT_CAP : ListRecallStudy.Decision.CONTINUE)
                              : w.lo() >= PRESENT_BAR ? ListRecallStudy.Decision.MET
                              : w.hi() < PRESENT_BAR ? ListRecallStudy.Decision.NOT_MET
                              : block == blocks ? ListRecallStudy.Decision.UNDECIDED_AT_CAP : ListRecallStudy.Decision.CONTINUE;
            String line = String.format(Locale.ROOT, "block %d: drawn pairs %d, misses %d, screened out %d (screen pass rate %.3f of drawn), scored %d; transfer under G %d (interval %s) -> %s; "
                                                     + "early winner %d of %d scored; (c-i) C1 transfers %d; (c-ii) wrong winners %d; %s; %s; C0 transfers %d (reported only); pairs on which G's c differs from C1's %d",
                                        block, drawn, misses, screened, drawn == 0 ? 0.0 : (double) passed / drawn, scored, transfer, w, d, early, scored, c1, wrong, foilText(foilWrong, foilRuns, noFoil, foilAbove),
                                        dLate < 0 ? "(c-iv) not run, no evidence" : passed == 0 ? "(c-iv) none run, no evidence" : "(c-iv) transfers at d_late " + late, c0, differs);
            if (d != ListRecallStudy.Decision.CONTINUE) {
                try {
                    requireGDiffers(passed, differs);
                } catch (ControlFailure cf) {
                    note(out, line + "; T0: " + cf.getMessage());
                    throw cf;
                }
                String oc = outcome(d, c1, wrong, foilWrong, late, dLate >= 0);
                line += "; outcome " + oc + (oc.equals("UNCLASSIFIED") ? " (undecided at the cap with (c-iv) nonzero: in none of the declared outcomes)" : "");
            }
            return new Look(d, line);
        };
    }

    static void requireGx(float gx) {
        if (!(gx > 0f) || Float.isInfinite(gx)) {
            throw new ControlFailure("g_X is not set: the calibrated value is written into the README by Phase 3 and passed as -Dresonance.gx; the harness does not guess");
        }
    }

    static float gxFromProperty() {
        String v = System.getProperty("resonance.gx");
        if (v == null || v.isBlank()) {
            throw new ControlFailure("g_X is not set: the calibrated value is written into the README by Phase 3 and passed as -Dresonance.gx; the harness does not guess");
        }
        return Float.parseFloat(v);
    }

    /** The declared reading's own delay: a grid delay, {@code none}, or {@code same} (the strict reading's). Absent is refused, so a missing evaluation can never be chosen by leaving a value out. */
    static double declaredDelay(String key, double strict) {
        if ("same".equals(System.getProperty(key))) {
            return strict;
        }
        return delayFromProperty(key, true);
    }

    static double delayFromProperty(String key, boolean optionalNone) {
        String v = System.getProperty(key);
        if (v == null || v.isBlank()) {
            throw new ControlFailure(key + " is not set: the rule's value is written into the README by Phase 3; the harness does not guess");
        }
        if (v.equals("none")) {
            if (!optionalNone) {
                throw new ControlFailure(key + " cannot be none");
            }
            return -1;
        }
        double d = Double.parseDouble(v);
        if (Arrays.stream(GRID).noneMatch(x -> x == d)) {
            throw new ControlFailure(key + " " + v + " is not a delay of the grid " + Arrays.toString(GRID));
        }
        return d;
    }

    // ------------------------------------------------------------------ the entry

    static void run(String[] a) throws Exception {
        ListRecall r = ListRecall.standard(com.hellblazer.lamina.cortical.listparse.MotorParams.working());
        String mode = a[0];
        switch (mode) {
            case "offcheck" -> {
                offcheck(Path.of(a[1]), RUN3, 6, 10, Integer.parseInt(a[2]), r);
                System.out.println("offcheck: the first three draws equal run 3's");
            }
            case "b2" -> {
                int[] seeds = a.length > 3 ? Arrays.stream(a, 3, a.length).mapToInt(Integer::parseInt).toArray() : CALIBRATION_SEEDS;
                System.out.println(b2(Path.of(a[1]), seeds, Integer.parseInt(a[2])));
            }
            case "calibrate" -> System.out.println(calibrate(Path.of(a[1]), 6, 10, CALIBRATION_SEEDS, HELD_OUT_SEEDS, SWEEP, Integer.parseInt(a[2]), r));
            case "bar" -> {
                int draws = a.length > 4 ? Integer.parseInt(a[4]) : 10, blocks = a.length > 5 ? Integer.parseInt(a[5]) : 10, seed0 = a.length > 6 ? Integer.parseInt(a[6]) : 100;
                System.out.println("verdict " + bar(Path.of(a[2]), a[1], 6, 10, draws, blocks, seed0, Integer.parseInt(a[3]), r, gxFromProperty(), B1_STEPS, true));
            }
            case "probe-grid" -> System.out.println(probeGrid(Path.of(a[1]), 6, CALIBRATION_SEEDS, PAIRS, Integer.parseInt(a[2]), r, gxFromProperty(), B1_STEPS));
            case "probe" -> {
                int draws = a.length > 3 ? Integer.parseInt(a[3]) : 10, blocks = a.length > 4 ? Integer.parseInt(a[4]) : 10, seed0 = a.length > 5 ? Integer.parseInt(a[5]) : 200;
                float gx = gxFromProperty();
                double dIn = delayFromProperty("resonance.din", true), dLate = delayFromProperty("resonance.dlate", true);
                double lIn = declaredDelay("resonance.legacy.din", dIn), lLate = declaredDelay("resonance.legacy.dlate", dLate);
                System.out.println("verdict " + probe(Path.of(a[1]), 6, PAIRS, draws, blocks, seed0, Integer.parseInt(a[2]), r, gx, B1_STEPS, dIn, dLate, lIn, lLate));
            }
            default -> throw new IllegalArgumentException("unknown mode " + mode + "; offcheck, b2, calibrate, bar <a1|a2>, probe-grid, probe");
        }
    }
}
