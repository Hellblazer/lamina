// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.ResonantListStudy.OnsetClass;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy.ReadoutClass;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy.Snap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The strict reading of criterion (c) (lamina-tud; README "Readings fixed after acceptance", the entry of 2026-12-13): the per-pair record of a probe under one
 * condition, its text form, the counts and tables the grid and the scored run report from it, and the rules for d_in, d_late and (c-iv). The strict winner
 * ({@link ResonantListStudy#strictLead}) decides; the legacy tie-counting reading is computed beside it by the code that was there before.
 */
final class ResonantListStrict {

    private ResonantListStrict() {}

    /** The conditions of the grid and of the scored run, in column order: G, C1, C0, then self-only and read-back removed (reported only). */
    static final String[] CONDS = {"G", "C1", "C0", "SELF", "NORB"};

    /**
     * The three controls of lamina-c5b, reported only (README, 2026-12-13 entry on them): G with the final item not presented (NOFINAL), G with the read-back of every
     * learned row delivered in reverse item order over the same item cells (REV), and G with the read-back of every chunk that has no committed row forced to the floor
     * (NOUNL). They are run on the same pairs, at the same delays and the same clock as G, and are read by no outcome rule, no claim and neither d_in nor d_late.
     */
    static final String[] CONTROLS = {"NOFINAL", "REV", "NOUNL"};

    /** Every condition a pair is run under, in record order: the five, then the three controls. */
    static final String[] ALL = {"G", "C1", "C0", "SELF", "NORB", "NOFINAL", "REV", "NOUNL"};

    /** The number of values of one read-back split: committed rows and the rest, before the final item's onset and from it to the readout. */
    static final int PART = 4;

    /**
     * The values of a record's read-back: the {@link #PART} of the current before the shunt and the H factor, then the {@link #PART} of the drive the step applies (after
     * them: what is added to Y). The two are not the same quantity.
     */
    static final int SPLIT = 2 * PART;

    /**
     * What one probe of one pair under one condition read: the two snapshots, the order the motor side performed, and the read-back current into layer 6 integrated over
     * time units by source ({@code split}: committed rows then the rest before the final item's onset, then committed rows then the rest from the onset to the readout,
     * first as the current before the shunt and the H factor, then the same four as the drive applied to Y after them; null when it was not recorded). The split is a
     * reported number: no rule reads it.
     */
    record PairRun(int seed, int pair, String cond, double delay, Snap onset, Snap readout, int[] performed, double[] split) {

        PairRun {
            if (split != null && split.length != SPLIT) {
                throw new IllegalArgumentException("split of " + split.length + " values, not " + SPLIT);
            }
        }

        PairRun(int seed, int pair, String cond, double delay, Snap onset, Snap readout, int[] performed) {
            this(seed, pair, cond, delay, onset, readout, performed, null);
        }

        /** P leads strictly when the final item begins. */
        boolean strictEarlyP() { return onset.pLeads(); }

        /** L leads strictly at readout. */
        boolean strictFinalL() { return readout.lLeads(); }

        /** The strict transfer: P leads strictly at the early snapshot and L at readout. */
        boolean transfer() { return strictEarlyP() && strictFinalL(); }

        /** The text form of the record, with no tab and no semicolon: its fields are comma-separated. */
        String encode() {
            return String.join(",", Integer.toString(seed), Integer.toString(pair), cond, Double.toString(delay), Double.toString(onset.mP()), Double.toString(onset.mL()), Double.toString(onset.mOther()),
                               Double.toString(readout.mP()), Double.toString(readout.mL()), Double.toString(readout.mOther()), motor(performed), splitText(split));
        }

        /** The fields of a record: the eleven of a record made before the split existed, or those and the split. */
        static final int OLD_FIELDS = 11, FIELDS = 12;

        static PairRun decode(String s) {
            String[] f = s.split(",", -1);
            if (f.length != OLD_FIELDS && f.length != FIELDS) {
                throw new IllegalArgumentException("a record of " + f.length + " fields, not " + OLD_FIELDS + " or " + FIELDS + ": " + s);
            }
            return new PairRun(Integer.parseInt(f[0]), Integer.parseInt(f[1]), f[2], Double.parseDouble(f[3]), new Snap(Double.parseDouble(f[4]), Double.parseDouble(f[5]), Double.parseDouble(f[6])),
                               new Snap(Double.parseDouble(f[7]), Double.parseDouble(f[8]), Double.parseDouble(f[9])), parseMotor(f[10]), f.length == FIELDS ? parseSplit(f[11]) : null);
        }

        static final String TSV_HEADER = "seed\tpair\tcond\tdelay\tstrict_early_P\tstrict_final_L\tonset_class\treadout_class\tonset_max_P\tonset_max_L\tonset_max_other\tonset_margin_P\t"
                                         + "readout_max_P\treadout_max_L\treadout_max_other\treadout_margin_L\tmotor_order\t"
                                         + "current_before_shunt_committed_before\tcurrent_before_shunt_rest_before\tcurrent_before_shunt_committed_after\tcurrent_before_shunt_rest_after\t"
                                         + "applied_to_Y_committed_before\tapplied_to_Y_rest_before\tapplied_to_Y_committed_after\tapplied_to_Y_rest_after";

        /** One line of {@code pairs.tsv}: the columns of README "Readings fixed after acceptance" (the per-pair record). */
        String tsv() {
            return String.format(Locale.ROOT, "%d\t%d\t%s\t%s\t%b\t%b\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s", seed, pair, cond, delay, strictEarlyP(), strictFinalL(), onset.onset(), readout.cls(),
                                 onset.mP(), onset.mL(), onset.mOther(), onset.marginP(), readout.mP(), readout.mL(), readout.mOther(), readout.marginL(), motor(performed), splitTsv(split));
        }
    }

    /** The text form of a split inside a record: its {@link #SPLIT} values joined by a vertical bar, or "-" for none. */
    static String splitText(double[] split) {
        if (split == null) {
            return "-";
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < split.length; i++) {
            b.append(i == 0 ? "" : "|").append(split[i]);
        }
        return b.toString();
    }

    static double[] parseSplit(String s) {
        return s.equals("-") ? null : Arrays.stream(s.split("\\|")).mapToDouble(Double::parseDouble).toArray();
    }

    /** The split columns of a line of pairs.tsv, {@link #SPLIT} of them: the values, or NA where the split was not recorded. */
    static String splitTsv(double[] split) {
        String[] cells = new String[SPLIT];
        for (int i = 0; i < SPLIT; i++) {
            cells[i] = split == null ? "NA" : Double.toString(split[i]);
        }
        return String.join("\t", cells);
    }

    static String motor(int[] performed) {
        if (performed == null || performed.length == 0) {
            return "-";
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < performed.length; i++) {
            b.append(i == 0 ? "" : "_").append(performed[i]);
        }
        return b.toString();
    }

    static int[] parseMotor(String s) {
        return s.equals("-") ? new int[0] : Arrays.stream(s.split("_")).mapToInt(Integer::parseInt).toArray();
    }

    static String encodeAll(List<PairRun> runs) {
        if (runs.isEmpty()) {
            return "-";
        }
        StringBuilder b = new StringBuilder();
        for (var r : runs) {
            b.append(b.length() == 0 ? "" : ";").append(r.encode());
        }
        return b.toString();
    }

    static List<PairRun> decodeAll(String detail) {
        List<PairRun> out = new ArrayList<>();
        if (!detail.equals("-") && !detail.isEmpty()) {
            for (String s : detail.split(";")) {
                out.add(PairRun.decode(s));
            }
        }
        return out;
    }

    /** The runs of one condition at one delay. */
    static List<PairRun> at(List<PairRun> runs, String cond, double delay) {
        return runs.stream().filter(r -> r.cond().equals(cond) && r.delay() == delay).toList();
    }

    /** The strict transfers under {@code cond} at {@code delay}. */
    static int transfers(List<PairRun> runs, String cond, double delay) {
        return (int) at(runs, cond, delay).stream().filter(PairRun::transfer).count();
    }

    /** The pairs in which L leads strictly at readout under {@code cond} at {@code delay}: the late measure, and (c-iv) at d_late. */
    static int finalL(List<PairRun> runs, String cond, double delay) {
        return (int) at(runs, cond, delay).stream().filter(PairRun::strictFinalL).count();
    }

    /**
     * d_in and d_late by the strict rules (README, "d_in" and "d_late", strict reading): d_in is the smallest grid delay at which the strict transfers under G are at
     * least 95% of the scored pairs; d_late is the smallest grid delay above d_in at which L leads strictly at readout in at most 5% of the scored pairs. The misses are
     * in the denominator. -1 when none.
     */
    static double[] dInDLate(double[] grid, int[] transfers, int[] finalL, int scored) {
        double in = -1, late = -1;
        for (int q = 0; q < grid.length && in < 0; q++) {
            if (scored > 0 && transfers[q] >= ResonantListModes.GRID_IN * scored) {
                in = grid[q];
            }
        }
        if (in >= 0) {
            for (int q = 0; q < grid.length && late < 0; q++) {
                if (grid[q] > in && scored > 0 && finalL[q] <= ResonantListModes.GRID_LATE * scored) {
                    late = grid[q];
                }
            }
        }
        return new double[] {in, late};
    }

    /**
     * The late window's table: pairs by the class of P at the onset of the final item and the class of the largest chunk at readout, with L tied at the top and L
     * above the floor without leading reported apart (they are within the TIE and OTHER columns, never in L).
     */
    static String lateTable(List<PairRun> runs) {
        int[][] t = new int[OnsetClass.values().length][ReadoutClass.values().length];
        int tied = 0, above = 0;
        for (var r : runs) {
            t[r.onset().onset().ordinal()][r.readout().cls().ordinal()]++;
            tied += r.readout().lTiedAtTop() ? 1 : 0;
            above += r.readout().lAboveNotLeading() ? 1 : 0;
        }
        StringBuilder b = new StringBuilder("onset class \\ readout class");
        for (var c : ReadoutClass.values()) {
            b.append('\t').append(readoutLabel(c));
        }
        b.append('\n');
        for (var o : OnsetClass.values()) {
            b.append(onsetLabel(o));
            for (var c : ReadoutClass.values()) {
                b.append('\t').append(t[o.ordinal()][c.ordinal()]);
            }
            b.append('\n');
        }
        int both = t[OnsetClass.LEADS.ordinal()][ReadoutClass.P.ordinal()];
        int gained = t[OnsetClass.ABOVE_NOT_LEADING.ordinal()][ReadoutClass.P.ordinal()] + t[OnsetClass.AT_OR_BELOW_FLOOR.ordinal()][ReadoutClass.P.ordinal()];
        b.append(String.format(Locale.ROOT, "P leads at both snapshots: %d; P gained the lead between snapshots: %d (two snapshots do not show a trajectory)%n", both, gained));
        return b.append(String.format(Locale.ROOT, "L tied at the top (not leading strictly): %d; L above the floor and not leading: %d%n", tied, above)).toString();
    }

    /** The onset row names of {@link #lateTable}: below the selection threshold proves neither silence nor absence of P. */
    static String onsetLabel(OnsetClass o) {
        return switch (o) {
            case LEADS -> "P strictly leads";
            case ABOVE_NOT_LEADING -> "P above .2, not leading (contested)";
            case AT_OR_BELOW_FLOOR -> "P at or below .2";
        };
    }

    /** The readout column names of {@link #lateTable}. */
    static String readoutLabel(ReadoutClass c) {
        return switch (c) {
            case P -> "final P";
            default -> c.name();
        };
    }

    /** Per pair and delay, the pairs in which a condition's strict transfer differs from G's: gained (the condition transfers, G does not) and lost (G transfers, the condition does not). */
    static int[] switches(List<PairRun> runs, String cond, double delay) {
        var g = at(runs, "G", delay);
        var o = at(runs, cond, delay);
        int gained = 0, lost = 0;
        for (var a : g) {
            for (var b : o) {
                if (a.seed() == b.seed() && a.pair() == b.pair()) {
                    gained += !a.transfer() && b.transfer() ? 1 : 0;
                    lost += a.transfer() && !b.transfer() ? 1 : 0;
                }
            }
        }
        return new int[] {gained, lost};
    }

    /** The cross-tab of a condition's early-P (rows) by final-L (columns) at a delay: {PL, P only, L only, neither}. */
    static int[] capture(List<PairRun> runs, String cond, double delay) {
        int pl = 0, p = 0, l = 0, none = 0;
        for (var r : at(runs, cond, delay)) {
            if (r.strictEarlyP()) {
                if (r.strictFinalL()) {
                    pl++;
                } else {
                    p++;
                }
            } else if (r.strictFinalL()) {
                l++;
            } else {
                none++;
            }
        }
        return new int[] {pl, p, l, none};
    }

    /** The strict early-P, final-L and transfer counts of a condition at a delay, and the pairs run: {early P, final L, transfer, run}. */
    static int[] counts(List<PairRun> runs, String cond, double delay) {
        var at = at(runs, cond, delay);
        return new int[] {(int) at.stream().filter(PairRun::strictEarlyP).count(), (int) at.stream().filter(PairRun::strictFinalL).count(), (int) at.stream().filter(PairRun::transfer).count(), at.size()};
    }

    /**
     * The sums of the read-back split of a condition at a delay over the pairs that carry one, and their number last: {c before, rest before, c after, rest after} of the current
     * before the shunt and H, the same four of the drive applied to Y, then the number of pairs.
     */
    static double[] splitSums(List<PairRun> runs, String cond, double delay) {
        double[] sum = new double[SPLIT + 1];
        for (var r : at(runs, cond, delay)) {
            if (r.split() != null) {
                for (int q = 0; q < SPLIT; q++) {
                    sum[q] += r.split()[q];
                }
                sum[SPLIT]++;
            }
        }
        return sum;
    }

    /**
     * The three controls of lamina-c5b beside G at one delay, for the grid report and the scored run's strict-report.txt: the strict early-P, final-L and transfer counts of G
     * and of each control over the pairs run, the pairs each control gains and loses against G, and the read-back current into layer 6 by source, as the mean over the pairs run.
     * Reported only: no outcome rule, no claim, and neither d_in nor d_late reads any of it. A delay at which no pair was run says so.
     */
    static String controlsText(List<PairRun> runs, double delay) {
        int[] g = counts(runs, "G", delay);
        if (g[3] == 0) {
            return String.format(Locale.ROOT, "controls at delay %s: no pair run%n", delay);
        }
        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "controls at delay %s, reported only, of %d pairs run: G early-P %d, final-L %d, transfer %d", delay, g[3], g[0], g[1], g[2]));
        for (String c : CONTROLS) {
            int[] k = counts(runs, c, delay);
            if (k[3] == 0) {
                b.append("; ").append(c).append(" not run");
                continue;
            }
            int[] sw = switches(runs, c, delay);
            b.append(String.format(Locale.ROOT, "; %s (run %d) early-P %d, final-L %d, transfer %d, against G +%d -%d", c, k[3], k[0], k[1], k[2], sw[0], sw[1]));
        }
        for (int part = 0; part < 2; part++) {
            b.append('\n').append(String.format(Locale.ROOT, part == 0 ? "read-back current before the shunt and the H factor at delay %s" : "read-back drive applied to Y, after the shunt and the H factor, at delay %s", delay))
             .append(", mean per pair (committed rows, rest: before the final item's onset; committed rows, rest: onset to readout)");
            for (String c : new String[] {"G", "NOFINAL", "REV", "NOUNL"}) {
                double[] sum = splitSums(runs, c, delay);
                if (sum[SPLIT] == 0) {
                    b.append(String.format(Locale.ROOT, "; %s not recorded", c));
                } else {
                    int at = part * PART;
                    b.append(String.format(Locale.ROOT, "; %s %.4g, %.4g; %.4g, %.4g (%d pairs)", c, sum[at] / sum[SPLIT], sum[at + 1] / sum[SPLIT], sum[at + 2] / sum[SPLIT], sum[at + 3] / sum[SPLIT], (int) sum[SPLIT]));
                }
            }
        }
        return b.append('\n').toString();
    }
}
