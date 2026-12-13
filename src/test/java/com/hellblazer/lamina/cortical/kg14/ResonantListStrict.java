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

    /** What one probe of one pair under one condition read: the two snapshots and the order the motor side performed. */
    record PairRun(int seed, int pair, String cond, double delay, Snap onset, Snap readout, int[] performed) {

        /** P leads strictly when the final item begins. */
        boolean strictEarlyP() { return onset.pLeads(); }

        /** L leads strictly at readout. */
        boolean strictFinalL() { return readout.lLeads(); }

        /** The strict transfer: P leads strictly at the early snapshot and L at readout. */
        boolean transfer() { return strictEarlyP() && strictFinalL(); }

        /** The text form of the record, with no tab and no semicolon: its fields are comma-separated. */
        String encode() {
            return String.join(",", Integer.toString(seed), Integer.toString(pair), cond, Double.toString(delay), Double.toString(onset.mP()), Double.toString(onset.mL()), Double.toString(onset.mOther()),
                               Double.toString(readout.mP()), Double.toString(readout.mL()), Double.toString(readout.mOther()), motor(performed));
        }

        static PairRun decode(String s) {
            String[] f = s.split(",", -1);
            return new PairRun(Integer.parseInt(f[0]), Integer.parseInt(f[1]), f[2], Double.parseDouble(f[3]), new Snap(Double.parseDouble(f[4]), Double.parseDouble(f[5]), Double.parseDouble(f[6])),
                               new Snap(Double.parseDouble(f[7]), Double.parseDouble(f[8]), Double.parseDouble(f[9])), parseMotor(f[10]));
        }

        static final String TSV_HEADER = "seed\tpair\tcond\tdelay\tstrict_early_P\tstrict_final_L\tonset_class\treadout_class\tonset_max_P\tonset_max_L\tonset_max_other\tonset_margin_P\t"
                                         + "readout_max_P\treadout_max_L\treadout_max_other\treadout_margin_L\tmotor_order";

        /** One line of {@code pairs.tsv}: the columns of README "Readings fixed after acceptance" (the per-pair record). */
        String tsv() {
            return String.format(Locale.ROOT, "%d\t%d\t%s\t%s\t%b\t%b\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s", seed, pair, cond, delay, strictEarlyP(), strictFinalL(), onset.onset(), readout.cls(),
                                 onset.mP(), onset.mL(), onset.mOther(), onset.marginP(), readout.mP(), readout.mL(), readout.mOther(), readout.marginL(), motor(performed));
        }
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
}
