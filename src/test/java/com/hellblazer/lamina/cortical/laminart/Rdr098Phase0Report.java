// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Result;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The text and files of RDR-098 Phase 0 steps 2 to 4 ({@link Rdr098Phase0Checks}): the tsv line of a check, the stop rule
 * over the recheck tsv, and the step 4 line table. Pure text and small file writes, so the fast test can run them in a
 * temp directory.
 */
final class Rdr098Phase0Report {

    private Rdr098Phase0Report() {}

    /** Verdict, deciding prong, d1 d2 r at start and end, dropped shares, seconds, and the recorded measures of the state checked. */
    static final String HEADER = "case\tgroup\tstim\tsetting\tpeak\tverdict\tdeciding prong\td1(0)\td1(T)\td2(0)\td2(T)\tr(0)\tr(T)\tdropped1\tdropped2"
                                 + "\ttime\tdt\tseconds\trun outcome\trun t\tS1(V1 spread)\tS2(V2 spread)\treach\tnote";

    static final int VERDICT_COLUMN = 5, TIME_COLUMN = 15, ID_COLUMN = 0;

    /** What the verdict turned on, in words: the prong that fired, or for stable the pair of bounds it met. */
    static String prong(Result r) {
        return switch (r.verdict()) {
            case STABLE -> "d1 and d2 at most 0.1 of start, r at most r(0)";
            case UNSTABLE, UNDECIDED -> r.reason();
        };
    }

    private static String trim(double v) { return v == Math.rint(v) ? Long.toString((long) v) : Double.toString(v); }

    static String line(String id, String group, String stim, String setting, double peak, Result r, double seconds, String runOutcome,
                       double runT, double s1, double s2, String note) {
        return String.format(Locale.ROOT, "%s\t%s\t%s\t%s\t%s\t%s\t%s\t%.6e\t%.6e\t%.6e\t%.6e\t%.6e\t%.6e\t%.4f\t%.4f\t%s\t%s\t%.1f\t%s\t%.1f\t%s\t%s\t%s\t%s",
                             id, group, stim, setting, trim(peak), r.verdict(), prong(r), r.d1Start(), r.d1End(), r.d2Start(), r.d2End(), r.rStart(),
                             r.rEnd(), r.dropped1(), r.dropped2(), trim(r.time()), trim(r.dt()), seconds, runOutcome, runT, num(s1), num(s2),
                             trim(Rdr098Saved.MEASURED_REACH), note);
    }

    private static String num(double v) { return Double.isNaN(v) ? "-" : String.format(Locale.ROOT, "%.6e", v); }

    /** The per-case file: header, the line, and the growth factors. */
    static String caseText(String line, Result r) {
        return HEADER + "\n" + line + "\n" + String.format(Locale.ROOT, "d1 growth %.4g, d2 growth %.4g, r(T)/r(0) %.4g%n", r.d1End() / r.d1Start(),
                                                          r.d2End() / r.d2Start(), r.rEnd() / r.rStart());
    }

    // ---------------------------------------------------------------- files

    static void write(Path dir, String file, String text) {
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(file), text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Appends one line (writing the header first when the file is new); synchronized, so cases running together do not interleave. */
    static synchronized void append(Path dir, String file, String line, String header) {
        try {
            Files.createDirectories(dir);
            Path p = dir.resolve(file);
            if (!Files.exists(p)) Files.writeString(p, header + "\n", StandardCharsets.UTF_8);
            Files.writeString(p, line + "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---------------------------------------------------------------- the stop rule

    /**
     * The stop rule of bead ART-3kvd.1.9 over the lines of the recheck tsv (header first). Only lines whose time column is the
     * RDR's {@link Rdr098Stability#DEFAULT_TIME} count (a shorter local run does not stand for a check); a case that appears
     * twice counts once, as its last line. The rule is "more than half of the verdicts undecided", and the text says so either
     * way; it is only written, never asserted. {@code expected} is the number of cases (19); fewer verdicts is stated as incomplete.
     */
    static String stopRule(List<String> tsvLines, int expected) {
        Map<String, Verdict> byCase = new LinkedHashMap<>();
        int ignored = 0;
        for (int i = 1; i < tsvLines.size(); i++) {
            String[] c = tsvLines.get(i).split("\t", -1);
            if (c.length <= TIME_COLUMN || tsvLines.get(i).isBlank()) continue;
            if (Double.parseDouble(c[TIME_COLUMN]) != Rdr098Stability.DEFAULT_TIME) {
                ignored++;
                continue;
            }
            byCase.put(c[ID_COLUMN], Verdict.valueOf(c[VERDICT_COLUMN]));
        }
        int stable = 0, unstable = 0, undecided = 0;
        for (Verdict v : byCase.values()) {
            switch (v) {
                case STABLE -> stable++;
                case UNSTABLE -> unstable++;
                case UNDECIDED -> undecided++;
            }
        }
        int total = byCase.size();
        boolean more = undecided * 2 > total;
        var sb = new StringBuilder();
        sb.append("stop rule (ART-3kvd.1.9): more than half of the verdicts undecided\n");
        sb.append(String.format(Locale.ROOT, "verdicts counted %d of %d expected: STABLE %d, UNSTABLE %d, UNDECIDED %d (lines at another continuation length ignored: %d)%n",
                                total, expected, stable, unstable, undecided, ignored));
        sb.append("measured reach of the check: ").append(trim(Rdr098Saved.MEASURED_REACH)).append('\n');
        if (total < expected) sb.append("INCOMPLETE: ").append(expected - total).append(" cases have no verdict yet; the rule below is not final\n");
        sb.append("more than half undecided: ").append(more ? "YES" : "NO").append('\n');
        if (more) {
            sb.append("The check, at 3000 units, cannot separate stable from unstable states on the copy, so Phase 1 would admit nothing.\n");
            sb.append("Write a board ask for Sam: a revised check (a declared rule changes, so a revised and re-gated RDR) or Phase 1 as declared with that limit recorded.\n");
            sb.append("The Phase 0 record bead stays open until he answers.\n");
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- step 4

    /** The step 4 table: per line cell, V1's readout with attention on, with it off, and the difference (on minus off). */
    static String lineTable(int[] cells, double[] on, double[] off) {
        var sb = new StringBuilder("cell\tz attention 0.02\tz attention 0\tdifference (on - off)\n");
        for (int cell : cells) {
            double a = Rdr097Measures.at(on, cell), b = Rdr097Measures.at(off, cell);
            sb.append(cell).append('\t').append(a).append('\t').append(b).append('\t').append(a - b).append('\n');
        }
        return sb.toString();
    }

    /** The mean of the readout over {@code cells} (NaN if any is NaN). */
    static double mean(double[] readout, int... cells) {
        double sum = 0;
        for (int cell : cells) sum += Rdr097Measures.at(readout, cell);
        return sum / cells.length;
    }

    /** The two middle cells of the line, cells 6 to 43: 24 and 25. */
    static final int[] MID_CELLS = {24, 25};

    static String step4Summary(String onOutcome, double onT, String offOutcome, double offT, double[] on, double[] off) {
        int[] line = Rdr097Measures.FIG4_LINE;
        double midOn = mean(on, MID_CELLS), midOff = mean(off, MID_CELLS), lineOn = mean(on, line), lineOff = mean(off, line);
        return String.format(Locale.ROOT,
                             "RDR-098 Phase 0 step 4: Fig 4 with V21 = 0 and H_V1 scale 0, from rest. V1 readout (rectified plane-1 z, mean of rows 5 and 6).%n"
                             + "attention 0.02: %s at t %.1f%nattention 0: %s at t %.1f%n"
                             + "mid-line (mean of cells 24 and 25): on %s, off %s, difference %s%n"
                             + "line mean (cells 6 to 43): on %s, off %s, difference %s%n"
                             + "every line cell is in step4-line-table.tsv; report only, no stability check%n",
                             onOutcome, onT, offOutcome, offT, midOn, midOff, midOn - midOff, lineOn, lineOff, lineOn - lineOff);
    }
}
