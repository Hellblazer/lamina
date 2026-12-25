// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * RDR-102 Key Discovery 13 at other strengths of eq 3's read-back term: the rows are learned with f1 held at a level over the window
 * ({@link ListStore#learnTopDown}) and read back by the unchanged recall. Expectation and result: {@code docs/list-store-recall/readback-strength/}.
 *
 * <p>{@code <out> <n> <k> <threads> <level,level,...> <seed>...}
 */
public final class ReadbackStrength {

    private ReadbackStrength() {}

    private record Job(ListRecallStudy.Trained draw, double level) {}

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int n = Integer.parseInt(a[1]), k = Integer.parseInt(a[2]), threads = Integer.parseInt(a[3]);
        double[] levels = Arrays.stream(a[4].split(",")).mapToDouble(Double::parseDouble).toArray();
        int[] seeds = Arrays.stream(a, 5, a.length).mapToInt(Integer::parseInt).toArray();
        Files.createDirectories(out);
        var draws = ListRecallStudy.trainAll(n, k, seeds, threads);
        System.out.printf(Locale.ROOT, "trained %d draws, %d unsettled%n", draws.size(), draws.stream().filter(t -> !t.settled()).count());
        var jobs = new ArrayList<Job>();
        for (double level : levels) {
            for (var t : draws) {
                jobs.add(new Job(t, level));
            }
        }
        List<String> rows;
        try (var pool = new java.util.concurrent.ForkJoinPool(threads)) {
            rows = pool.submit(() -> jobs.parallelStream().map(ReadbackStrength::run).toList()).get();
        }
        Files.writeString(out.resolve("lists.tsv"), "f1\tseed\tlist\tlength\trel_diff\trel_diff_first\toff_list_tap\tpasses\tlast_change\texact\theld\tzeroM_performed\tunlearned_performed\n"
                                                    + String.join("", rows));
        System.out.println("f1       exact    held     worst row diff / largest tap (first pass)   worst off-list tap   most passes   unsettled   M=0 performed   unlearned performed");
        for (double level : levels) {
            var at = rows.stream().flatMap(String::lines).map(s -> s.split("\t")).filter(c -> Double.parseDouble(c[0]) == level).toList();
            System.out.printf(Locale.ROOT, "%-8s %d of %d  %d of %d  %.4f (%.4f)  %.3e  %.0f  %d  %.0f  %.0f%n", level, count(at, 9), at.size(), count(at, 10), at.size(), max(at, 4), max(at, 5), max(at, 6),
                              max(at, 7), at.stream().filter(c -> Double.parseDouble(c[8]) > ListRecallStudy.TD_TOLERANCE).count(), max(at, 11), max(at, 12));
        }
    }

    private static long count(List<String[]> rows, int column) { return rows.stream().filter(c -> Boolean.parseBoolean(c[column])).count(); }

    private static double max(List<String[]> rows, int column) { return rows.stream().mapToDouble(c -> Double.parseDouble(c[column])).max().orElseThrow(); }

    /** One draw at one level; level 0 is the default store, eq 3's term off. */
    private static String run(Job job) {
        var t = job.draw();
        var pub = ListParseParams.published();
        var log = new ArrayList<ListRecallStudy.TopDownLog>();
        ListStore off = ListRecallStudy.learnStore(t, ListRecallStudy::window, pub, null, null);
        ListStore on = job.level() == 0 ? off : ListRecallStudy.learnStore(t, ListRecallStudy::window, pub, j -> time -> job.level(), log);
        var s = ListRecallStudy.score(t, ListRecall.standard(MotorParams.working()), on);
        var sb = new StringBuilder();
        for (int i = 0; i < t.lists().length; i++) {
            int list = i;
            double rel = 0, first = 0, offList = 0, change = 0;
            int passes = 0;
            for (var e : log) {
                if (e.list() != list) {
                    continue;
                }
                float[] base = off.row(e.chunk()), row = e.row().last(), one = e.row().first();
                double top = IntStream.range(0, base.length).mapToDouble(q -> base[q]).max().orElseThrow();
                for (int q = 0; q < base.length; q++) {
                    int item = q;
                    rel = Math.max(rel, Math.abs(row[q] - base[q]) / top);
                    first = Math.max(first, Math.abs(one[q] - base[q]) / top);
                    if (Arrays.stream(t.lists()[list]).noneMatch(x -> x == item)) {
                        offList = Math.max(offList, row[q]);
                    }
                }
                passes = Math.max(passes, e.row().passes());
                change = Math.max(change, e.row().change());
            }
            long zero = Arrays.stream(s.zeroM()[i]).filter(z -> z.length > 0).count();
            sb.append(String.format(Locale.ROOT, "%s\t%d\t%d\t%d\t%.4e\t%.4e\t%.3e\t%d\t%.2e\t%b\t%b\t%d\t%d%n", job.level(), t.seed(), i, t.lists()[i].length, rel, first, offList, passes, change,
                                    s.exact()[i], s.exactHeld()[i], zero, s.unlearned()[0].length));
        }
        return sb.toString();
    }
}
