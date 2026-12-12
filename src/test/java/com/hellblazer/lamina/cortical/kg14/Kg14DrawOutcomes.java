// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates.Interval;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Scoring of a symmetric arm per draw (lamina-mi8).
 *
 * <p>The structured field ({@link Kg14Fixture#field}: eq 8 with one Dirichlet r vector per list size, one chunk for every ordered list of 1 to
 * 4 items over n items) and the working memory are unchanged by relabeling the items. A relabeling maps a list to another list of the same
 * length and the field to itself, so within one draw every list of one length meets the same dynamics up to the label, and has the same
 * outcome: the same class, and the same step. The lists of a draw and a length are replicas of one trial, not independent samples. A
 * Wilson interval over those lists (n 7, length 3: 1,050 of 1,050, lower bound .996) describes five draws, whose own interval has a lower
 * bound of .566.
 *
 * <p>So the unit scored here is the draw at one length (a cell: field size n, seed, list length). A cell is {@link Outcome#EXACT} when every
 * scored list in it is exact, {@link Outcome#MISS} when none is, {@link Outcome#MIXED} when both occur: a MIXED cell contradicts the symmetry
 * and is reported as such, so that the claim is checked against the data each time a table is made. Wilson intervals are taken over draws.
 * A bar of .95 on the lower bound needs at least 73 draws all exact, so five draws can show a miss and cannot show a pass: a cell with no miss is
 * reported as "no miss, underpowered", as the lists-pooled tables already do for length 1.
 *
 * <p>Not for arms with weights of their own per chunk ({@code start}, {@code learn}): there the lists of a draw differ, and
 * {@link Kg14ScaleLearned#table} scores them as lists. The recorded start arm has mixed cells at every length.
 */
final class Kg14DrawOutcomes {

    /** The least number of draws, all exact, whose Wilson 95% lower bound reaches .95. */
    static final int DRAWS_FOR_BAR = 73;

    enum Outcome { EXACT, MISS, MIXED }

    /** One draw at one list length: its lists, how many are exact, and the miss classes of the others. */
    record Cell(int n, int seed, int length, int lists, int exact, Map<String, Integer> misses) {
        Outcome outcome() {
            return exact == lists ? Outcome.EXACT : exact == 0 ? Outcome.MISS : Outcome.MIXED;
        }

        /** {@code exact}, the class every list was read as, {@code mixed a/b}. */
        String label() {
            return switch (outcome()) {
                case EXACT -> "exact";
                case MISS -> misses.size() == 1 ? misses.keySet().iterator().next() : misses.toString();
                case MIXED -> "mixed " + exact + "/" + lists;
            };
        }
    }

    private Kg14DrawOutcomes() {}

    /**
     * The cells of trial rows ({@code Kg14ScaleLearned.Trial} lines split on tabs: n at 1, seed at 2, length at 5, exact at 11, class at 12),
     * lists of one (n, seed, length) taken together, in n, seed, length order.
     */
    static List<Cell> cells(List<String[]> rows) {
        Map<List<Integer>, List<String[]>> by = rows.stream().collect(Collectors.groupingBy(r -> List.of(Integer.parseInt(r[1]), Integer.parseInt(r[2]), Integer.parseInt(r[5])),
                                                                                          () -> new TreeMap<>(Kg14DrawOutcomes::compare), Collectors.toList()));
        List<Cell> out = new ArrayList<>();
        for (var e : by.entrySet()) {
            int exact = 0;
            Map<String, Integer> misses = new TreeMap<>();
            for (String[] r : e.getValue()) {
                if (r[11].equals("1")) {
                    exact++;
                } else {
                    misses.merge(r[12], 1, Integer::sum);
                }
            }
            out.add(new Cell(e.getKey().get(0), e.getKey().get(1), e.getKey().get(2), e.getValue().size(), exact, misses));
        }
        return out;
    }

    private static int compare(List<Integer> a, List<Integer> b) {
        for (int i = 0; i < a.size(); i++) {
            int c = Integer.compare(a.get(i), b.get(i));
            if (c != 0) {
                return c;
            }
        }
        return 0;
    }

    /** PASS at a Wilson lower bound of at least .95 over draws; no miss in too few draws, underpowered; else FAIL with the number of draws that miss. */
    static String verdict(int exactDraws, int draws) {
        if (draws == 0) {
            return "none";
        }
        if (Kg14CapabilityStates.wilson(exactDraws, draws).lo() >= Kg14ScaleLearned.BAR_LOWER) {
            return "PASS";
        }
        if (exactDraws == draws) {
            return "no miss in " + draws + " draws, underpowered (all exact gives lower " + String.format(Locale.ROOT, "%.3f", Kg14CapabilityStates.wilson(draws, draws).lo()) + ")";
        }
        return "FAIL (" + (draws - exactDraws) + " of " + draws + " draws miss)";
    }

    private static String row(String label, int exactDraws, int draws, int mixed, int lists) {
        Interval i = Kg14CapabilityStates.wilson(exactDraws, draws);
        return String.format(Locale.ROOT, "| %s | %d | %d | %d | %d | %.3f [%.3f, %.3f] | %d | %s |", label, draws, exactDraws, draws - exactDraws - mixed, mixed, i.p(), i.lo(), i.hi(), lists,
                             verdict(exactDraws, draws));
    }

    static final String HEAD = "| n, length | draws | draws all exact | draws all missed | draws mixed | exact rate over draws, Wilson 95% | lists in those draws | bar (Wilson lower of exact over draws >= .95) |\n|---|---|---|---|---|---|---|---|\n";

    static final String HEAD_DRAW = "| n | draws | draws with every list exact | draws with a miss | exact rate over draws, Wilson 95% | bar (Wilson lower of exact over draws >= .95) |\n|---|---|---|---|---|---|\n";

    /**
     * The tables of one symmetric arm from its trial rows: per field size and length the draws that are exact, missed or mixed with a Wilson
     * interval over draws; per field size the draws with every length exact; the outcome of every draw at every length.
     *
     * @param rows the arm's trial rows of the scored set (a set with one list per length and draw gives the same cells)
     */
    static String table(List<String[]> rows, String title) {
        List<Cell> cells = cells(rows);
        StringBuilder b = new StringBuilder("### " + title + "\n\nScored per draw: the lists of one draw and one length share one outcome (see `Kg14DrawOutcomes`), so the unit is the draw.\n\n").append(HEAD);
        StringBuilder whole = new StringBuilder("\nPer field size, every length at once:\n\n").append(HEAD_DRAW);
        for (int n : new TreeSet<>(cells.stream().map(Cell::n).toList())) {
            List<Cell> atN = cells.stream().filter(c -> c.n() == n).toList();
            for (int len : new TreeSet<>(atN.stream().map(Cell::length).toList())) {
                List<Cell> at = atN.stream().filter(c -> c.length() == len).toList();
                b.append(row("n " + n + ", length " + len, (int) at.stream().filter(c -> c.outcome() == Outcome.EXACT).count(), at.size(),
                             (int) at.stream().filter(c -> c.outcome() == Outcome.MIXED).count(), at.stream().mapToInt(Cell::lists).sum())).append('\n');
            }
            Map<Integer, List<Cell>> bySeed = atN.stream().collect(Collectors.groupingBy(Cell::seed, TreeMap::new, Collectors.toList()));
            int exactDraws = (int) bySeed.values().stream().filter(l -> l.stream().allMatch(c -> c.outcome() == Outcome.EXACT)).count();
            Interval i = Kg14CapabilityStates.wilson(exactDraws, bySeed.size());
            whole.append(String.format(Locale.ROOT, "| n %d | %d | %d | %d | %.3f [%.3f, %.3f] | %s |%n", n, bySeed.size(), exactDraws, bySeed.size() - exactDraws, i.p(), i.lo(), i.hi(), verdict(exactDraws, bySeed.size())));
        }
        b.append(whole);
        b.append("\nOutcome of each draw at each length (`exact`, or the class every list was read as):\n\n");
        List<Integer> lengths = new ArrayList<>(new TreeSet<>(cells.stream().map(Cell::length).toList()));
        b.append("| n, seed |").append(lengths.stream().map(l -> " length " + l + " |").collect(Collectors.joining())).append("\n|---|").append("---|".repeat(lengths.size())).append('\n');
        Map<List<Integer>, List<Cell>> byDraw = cells.stream().collect(Collectors.groupingBy(c -> List.of(c.n(), c.seed()), () -> new TreeMap<>(Kg14DrawOutcomes::compare), Collectors.toList()));
        for (var e : byDraw.entrySet()) {
            b.append("| ").append(e.getKey().get(0)).append(", seed ").append(e.getKey().get(1)).append(" |");
            for (int len : lengths) {
                b.append(' ').append(e.getValue().stream().filter(c -> c.length() == len).map(c -> c.label() + " (" + c.lists() + ")").findFirst().orElse("-")).append(" |");
            }
            b.append('\n');
        }
        int mixedCells = (int) cells.stream().filter(c -> c.outcome() == Outcome.MIXED).count();
        b.append('\n').append(mixedCells == 0 ? "No cell is mixed: every list of a draw and length has the outcome of the others (" + cells.size() + " cells, " + cells.stream().mapToInt(Cell::lists).sum() + " lists)."
                                              : mixedCells + " of " + cells.size() + " cells are mixed: the symmetry does not hold for this arm.");
        return b.append("\n\n").toString();
    }
}
