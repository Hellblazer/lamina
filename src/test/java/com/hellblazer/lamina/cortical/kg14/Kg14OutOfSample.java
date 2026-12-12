// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The out-of-sample check of lamina-8jf: the 205-chunk field over 5 items at the chosen gains on fresh weight
 * draws (seeds 5-9), every ordered list of 1 to 4 items presented to the kit at the step rule's step
 * ({@link Kg14KitTest#STEP}), the pick read by {@link Kg14Readout} (the first step end with some c above 0.2,
 * the largest c then), each pick scored exact when the chunk codes the presented list.
 *
 * <p>The draws are the in-sample draws' own: seeds 0-4 and 5-9 are {@code numpy.random.default_rng(seed)}
 * then {@code dirichlet(ones(s))} for s = 2, 3, 4 in {@code kg14.py Field}; {@code export_fixture.py} writes
 * r for both ranges to {@code r-vectors.txt} and {@link Kg14Fixture#field} builds the field from it by
 * {@link Kg14Description#of}, as it does for seeds 0-4. Nothing here is fitted: the bar and the gains were
 * declared before the run.
 *
 * <p>The bar counts lists (1025 = 5 draws x 205) and that count stays as declared. The unit of evidence is the draw: the field and the
 * working memory are unchanged by relabeling the items, so every list of one length in a draw has one outcome ({@link Kg14DrawOutcomes}).
 * The 1025 lists are 5 draws at each of 4 list lengths, 20 outcomes; {@link #perDraw} scores them so, and {@link #writeSummary} carries
 * that beside the list counts.
 */
final class Kg14OutOfSample {

    static final int ITEMS = 5; // engineering: the design size, 205 chunks
    static final int FIRST_SEED = 5, LAST_SEED = 9; // the bar's fresh draw sets
    static final int LISTS = 205; // 5 + 20 + 60 + 120 ordered lists of 1 to 4 of 5 items
    static final int BAR_TOTAL = 1025; // the bar as declared: 1025 of 1025 over the five draw sets (5 x 205)
    static final double DT = Kg14KitTest.STEP;

    /** One list's trial: chunk is the chunk coding the list; winner -1 is no crossing by the horizon. */
    record Trial(int seed, int chunk, int[] list, int winner, int[] winnerOrder, boolean exact, int step) {
        double t() { return step * DT; }
    }

    record SeedRun(int seed, List<Trial> trials, long nanos) {
        int exact() { return (int) trials.stream().filter(Trial::exact).count(); }

        List<Trial> misses() { return trials.stream().filter(t -> !t.exact()).toList(); }
    }

    private Kg14OutOfSample() {}

    /** Every ordered list of 1 to 4 items at {@code seed}, as one batch (the chunk index is the list's index). */
    static SeedRun runAll(int seed) {
        return run(seed, IntStream.range(0, LISTS).toArray());
    }

    /** The lists coded by {@code chunks} at {@code seed}, as one batch, one member per list, each from rest. */
    static SeedRun run(int seed, int[] chunks) {
        long start = System.nanoTime();
        Kg14Description d = Kg14Fixture.field(seed, ITEMS);
        if (d.chunkCount() != LISTS) throw new IllegalStateException("chunks " + d.chunkCount());
        int[][] lists = new int[chunks.length][];
        for (int b = 0; b < chunks.length; b++) lists[b] = d.order(chunks[b]);
        var picks = Kg14Readout.select(new Kg14Circuit(d, chunks.length), lists, DT);
        List<Trial> trials = new ArrayList<>();
        for (int b = 0; b < chunks.length; b++) {
            int w = picks[b].winner();
            trials.add(new Trial(seed, chunks[b], lists[b], w, w < 0 ? new int[0] : d.order(w),
                                 w >= 0 && d.exact(w, lists[b]), picks[b].step()));
        }
        return new SeedRun(seed, trials, System.nanoTime() - start);
    }

    /** Whether the runs' lists are {@code LISTS} distinct ordered lists, every one of 1 to 4 of the items. */
    static boolean everyOrderedListOnce(SeedRun r) {
        Set<String> seen = new HashSet<>();
        for (Trial t : r.trials()) seen.add(Arrays.toString(t.list()));
        return seen.size() == r.trials().size();
    }

    static String lineOf(Trial t) {
        return String.join("\t", Integer.toString(t.seed()), join(t.list()), Integer.toString(t.winner()),
                           join(t.winnerOrder()), t.exact() ? "1" : "0", Integer.toString(t.step()),
                           Double.toString(t.t()));
    }

    static void writeSeed(Path dir, SeedRun r) {
        List<String> lines = new ArrayList<>();
        lines.add("seed\tlist\twinner\twinner_list\texact\tstep\tt");
        r.trials().forEach(t -> lines.add(lineOf(t)));
        write(dir.resolve("seed-" + r.seed() + ".tsv"), lines);
    }

    /** The trials as rows in the layout of {@link Kg14DrawOutcomes#cells}: n at 1, seed at 2, list length at 5, exact at 11, class at 12. */
    static List<String[]> rows(List<SeedRun> runs) {
        List<String[]> rows = new ArrayList<>();
        for (SeedRun r : runs) {
            for (Trial t : r.trials()) {
                String[] row = new String[13];
                Arrays.fill(row, "");
                row[1] = Integer.toString(ITEMS);
                row[2] = Integer.toString(t.seed());
                row[5] = Integer.toString(t.list().length);
                row[11] = t.exact() ? "1" : "0";
                row[12] = t.exact() ? "exact" : t.winner() < 0 ? "none" : "steal";
                rows.add(row);
            }
        }
        return rows;
    }

    /** The runs scored per draw: draws exact at each list length with Wilson intervals over draws, and every cell's outcome. */
    static String perDraw(List<SeedRun> runs) {
        return Kg14DrawOutcomes.table(rows(runs), "Per draw (n = " + ITEMS + ", " + LISTS + " chunks)");
    }

    /** The runs of {@code seed-<n>.tsv} files in {@code dir}, in seed order; no chunk index and no timing are kept in the files. */
    static List<SeedRun> read(Path dir) {
        List<SeedRun> runs = new ArrayList<>();
        for (int seed = FIRST_SEED; seed <= LAST_SEED; seed++) {
            Path f = dir.resolve("seed-" + seed + ".tsv");
            if (!Files.exists(f)) continue;
            try {
                List<Trial> trials = new ArrayList<>();
                List<String> lines = Files.readAllLines(f);
                for (String line : lines.subList(1, lines.size())) {
                    String[] c = line.split("\t", -1);
                    int[] list = c[1].isEmpty() ? new int[0] : Arrays.stream(c[1].split(" ")).mapToInt(Integer::parseInt).toArray();
                    int[] won = c[3].isEmpty() ? new int[0] : Arrays.stream(c[3].split(" ")).mapToInt(Integer::parseInt).toArray();
                    trials.add(new Trial(Integer.parseInt(c[0]), -1, list, Integer.parseInt(c[2]), won, c[4].equals("1"), Integer.parseInt(c[5])));
                }
                runs.add(new SeedRun(seed, trials, 0L));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return runs;
    }

    /**
     * The summary of the runs so far: exact count per seed against the seed's lists, the total against the bar,
     * the same runs scored per draw, and every miss with its list, winner and crossing time.
     */
    static void writeSummary(Path dir, List<SeedRun> runs) {
        List<String> out = new ArrayList<>();
        out.add("lamina-8jf out-of-sample check, 205 chunks (5 items), chosen gains E=1 F=10 L=17.7828 H=562.341,");
        out.add("off-surround reading, step 2^-8, pick = first step end with some c > 0.2, largest c then.");
        out.add("Bar (declared 2026-12-09 before any run): " + BAR_TOTAL + " of " + BAR_TOTAL + " exact picks over the fresh draw sets,");
        out.add("seeds " + FIRST_SEED + "-" + LAST_SEED + ", every ordered list of 1 to 4 items: " + LISTS
                + " lists per draw set, so " + BAR_TOTAL + " = " + (LAST_SEED - FIRST_SEED + 1) + " x " + LISTS
                + "; per draw set the bar is " + LISTS + " of " + LISTS + ".");
        out.add("");
        int exact = 0, lists = 0;
        List<String> misses = new ArrayList<>();
        for (SeedRun r : runs) {
            exact += r.exact();
            lists += r.trials().size();
            out.add(String.format("seed %d: exact %d of %d lists (bar %d of %d); misses %d; %.1f s", r.seed(), r.exact(),
                                  r.trials().size(), LISTS, LISTS, r.misses().size(), r.nanos() / 1e9));
            for (Trial t : r.misses()) {
                misses.add(String.format("seed %d list [%s] winner %s crossing step %d t %.6f", t.seed(), join(t.list()),
                                         t.winner() < 0 ? "none by the horizon" : "chunk " + t.winner() + " codes ["
                                                                                  + join(t.winnerOrder()) + "]",
                                         t.step(), t.t()));
            }
        }
        out.add(String.format("total: exact %d of %d lists over %d draw sets (bar %d of %d, as declared, counted in lists): %s", exact, lists, runs.size(),
                              BAR_TOTAL, BAR_TOTAL, exact == BAR_TOTAL && lists == BAR_TOTAL ? "MET"
                                      : lists < BAR_TOTAL ? "INCOMPLETE" : "MISSED"));
        out.add("");
        out.add("The lists of one draw and one list length have one outcome (the field and the working memory are unchanged by relabeling the items,");
        out.add("Kg14DrawOutcomes), so the " + lists + " lists are " + runs.size() + " draws at 4 list lengths, " + 4 * runs.size() + " outcomes. A bar of .95 on the Wilson lower bound");
        out.add("over draws needs " + Kg14DrawOutcomes.DRAWS_FOR_BAR + " draws, all exact: " + runs.size() + " draws can show a miss and cannot show a pass.");
        out.add("");
        out.addAll(perDraw(runs).lines().toList());
        out.add("");
        out.add(misses.isEmpty() ? "misses: none" : "misses (" + misses.size() + "):");
        out.addAll(misses);
        write(dir.resolve("summary.txt"), out);
    }

    /** {@code Kg14OutOfSample [dir]}: the recorded seed files of {@code dir} (default the records directory) scored per draw. */
    public static void main(String[] args) {
        Path dir = Path.of(args.length > 0 ? args[0] : "docs/masking-field/kg14-out-of-sample");
        System.out.print(perDraw(read(dir)));
    }

    private static String join(int[] a) {
        return Arrays.stream(a).mapToObj(Integer::toString).collect(Collectors.joining(" "));
    }

    private static void write(Path file, List<String> lines) {
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
