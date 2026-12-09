// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Saved.Case;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Copy;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Result;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * The flows of RDR-098 Phase 0 steps 2 to 4 (ART-3kvd.1.9, .1.10, .1.11), one method per step, each writing its results into
 * the directory it is given as it finishes. {@link Rdr098Phase0Checks} calls them with the RDR's continuation length and run
 * spec into {@code docs/laminart/rdr-098/phase0/}; the fast test calls them with a short continuation, a 2-unit run cap and a
 * temp directory. All three are report-only: nothing here asserts a verdict.
 */
final class Rdr098Phase0Steps {

    private Rdr098Phase0Steps() {}

    static final double PEAK = Rdr097Phase2.PEAK;

    // ---------------------------------------------------------------- step 2: recheck of a saved state

    static final String N_HEADER = "case\tN horizontal 44\tN horizontal 45\tN horizontal 46\tN vertical 44\tN vertical 45\tN vertical 46";

    /**
     * One saved end state: N (printed Figs 4 and 5 only) is read and written first, then the stability check continues the
     * state for {@code time} units at the dt its record vouches for. Writes {@code <id>.txt} and appends a line to
     * {@code recheck.tsv} when the check is done; on any failure writes {@code <id>.error.txt} and rethrows.
     */
    static Result recheck(Case c, Path dir, double time) {
        try {
            var rec = c.recorded();
            double dt = c.dt();
            var eq = c.loaded();
            double s1 = Double.NaN, s2 = Double.NaN;
            if (Rdr098Saved.isFig45(c)) {
                var cells = Rdr097Measures.cells(eq, Rdr096Step0.stim(c.stim()).st());
                s1 = Rdr097Measures.spread(cells.v1());
                s2 = Rdr097Measures.spread(cells.v2());
            }
            if (c.printedRun() != null && Rdr098Saved.isFig45(c)) {
                var n = Rdr098Saved.readN(eq);
                Rdr098Phase0Report.write(dir, "n-" + c.id() + ".txt", Rdr098Saved.nText(n));
                var sb = new StringBuilder(c.id());
                for (double v : n.horizontal()) sb.append('\t').append(v);
                for (double v : n.vertical()) sb.append('\t').append(v);
                Rdr098Phase0Report.append(dir, "n.tsv", sb.toString(), N_HEADER);
            }
            Supplier<LaminartEquations> blank = c::blank;
            long t0 = System.nanoTime();
            var r = Rdr098Stability.check(new Copy(eq, blank, c.mirrored()), time, dt);
            double seconds = (System.nanoTime() - t0) / 1e9;
            String note = (c.printedRun() != null ? "RDR-096 Step 0 printed rest end state" : "RDR-097 " + c.settingLabel() + " rest end state")
                          + "; record dt " + rec.dt() + ", halvings " + rec.halvings();
            String line = Rdr098Phase0Report.line(c.id(), c.group(), c.stim(), c.settingLabel(), c.peak(), r, seconds, rec.outcome().name(), rec.t(), s1, s2, note);
            Rdr098Phase0Report.write(dir, c.id() + ".txt", Rdr098Phase0Report.caseText(line, r));
            Rdr098Phase0Report.append(dir, "recheck.tsv", line, Rdr098Phase0Report.HEADER);
            System.out.println(line);
            return r;
        } catch (RuntimeException | Error e) {
            Rdr098Phase0Report.write(dir, c.id() + ".error.txt", c.id() + " failed: " + e + "\n");
            throw e;
        }
    }

    // ---------------------------------------------------------------- step 3: the attention control

    static final String ATTENTION_LABEL = "p0-att-printed";

    /** The printed circuit, the grid as it was. */
    static Setting step3Setting() { return Setting.params(ATTENTION_LABEL, Params.PRINTED); }

    record Step3(Rdr097Record record, boolean skipped, boolean modulationMet, Result check) {}

    /**
     * One run of the printed circuit on the blank stimulus at attention peak 0.02 from rest (records under {@code dir/runs}; a
     * record already there is read back), the modulation check on its end state, and, when the run converged, the stability
     * check ({@code time} units, unmirrored per {@link Rdr098Stability#mirrored}). The run's part of the report is written
     * before the check starts, so a failure in the check loses nothing of the run.
     */
    static Step3 step3(Path dir, Spec spec, double time) {
        Path root = dir.resolve("runs");
        var setting = step3Setting();
        var stim = Rdr097Runner.BLANK;
        var done = Rdr097Runner.runOne(setting, stim, Start.REST, PEAK, root, spec);
        var rec = done.record();
        boolean mod = Rdr097Measures.modulationMet(rec.converged(), rec.zMaxV1(), rec.zMaxV2());
        String head = String.format(Locale.ROOT,
                                    "RDR-098 Phase 0 step 3: attention control, printed circuit, blank stimulus, attention peak %s, from rest%n"
                                    + "run: %s at t %.1f, dt %s, halvings %d%s%n"
                                    + "largest layer 2/3 z: V1 %s, V2 %s (bar 0.2, every cell and plane)%n"
                                    + "modulation check (RDR-097's, Rdr097Measures.modulationMet): %s%n",
                                    PEAK, rec.outcome(), rec.t(), rec.dt(), rec.halvings(), done.skipped() ? " (record already on disk)" : "",
                                    rec.zMaxV1(), rec.zMaxV2(), mod ? "MET" : "NOT MET");
        Rdr098Phase0Report.write(dir, "step3-blank.txt", head + "stability check: not made yet\n");
        if (!rec.converged()) {
            Rdr098Phase0Report.write(dir, "step3-blank.txt", head + "stability check: not made, the run did not converge (counts as not meeting any measure)\n");
            return new Step3(rec, done.skipped(), mod, null);
        }
        double dt = Rdr098Stability.continuationDt(rec.dt(), rec.halvings());
        var eq = Rdr098Saved.loadRdr097(setting, stim, PEAK, root);
        Supplier<LaminartEquations> blank = () -> setting.circuit().build(stim, PEAK);
        long t0 = System.nanoTime();
        var r = Rdr098Stability.check(new Copy(eq, blank, Rdr098Stability.mirrored(stim.name())), time, dt);
        double seconds = (System.nanoTime() - t0) / 1e9;
        String line = Rdr098Phase0Report.line("attention-blank-" + PEAK, "attention", stim.name(), ATTENTION_LABEL, PEAK, r, seconds, rec.outcome().name(), rec.t(),
                                              Double.NaN, Double.NaN, "unmirrored; modulation " + (mod ? "met" : "not met"));
        String tail = String.format(Locale.ROOT,
                                    "stability check (%s units, dt %s, unmirrored): %s, %s%n"
                                    + "d1 %.6e to %.6e, d2 %.6e to %.6e, r %.6e to %.6e, dropped %.4f %.4f; measured reach %s%n"
                                    + "the modulation check counts toward scoring only when this verdict is STABLE: %s%n"
                                    + "report only. %s%n",
                                    r.time(), r.dt(), r.verdict(), Rdr098Phase0Report.prong(r), r.d1Start(), r.d1End(), r.d2Start(), r.d2End(), r.rStart(), r.rEnd(),
                                    r.dropped1(), r.dropped2(), Rdr098Saved.MEASURED_REACH,
                                    mod && r.verdict() == Rdr098Stability.Verdict.STABLE ? "yes" : "no",
                                    mod ? "" : "Finding: the printed attention input is not modulatory at the printed peak.");
        Rdr098Phase0Report.write(dir, "step3-blank.txt", head + tail);
        Rdr098Phase0Report.append(dir, "attention.tsv", line, Rdr098Phase0Report.HEADER);
        System.out.println(line);
        return new Step3(rec, done.skipped(), mod, r);
    }

    // ---------------------------------------------------------------- step 4: the attention diagnosis

    static final String DIAGNOSIS_LABEL = "p0-att-v21-0-hv1-0";

    /** Fig 4 with V21 = 0 and the H_V1 scale 0, every other factor printed, the grid as it was. */
    static Setting step4Setting() { return Setting.of(DIAGNOSIS_LABEL, Params.PRINTED.withV21(0), Options.OFF.withHV1Scale(0), 0); }

    record Step4(Rdr097Record on, Rdr097Record off, String table, String summary) {}

    /**
     * Fig 4 at attention 0.02 and with attention off ({@code FIG4_ATT_OFF}, peak 0), from rest, on {@code threads} threads
     * (records under {@code dir/runs}; a record already there is read back). Writes the V1 readout on every line cell (6 to 43)
     * for both and their difference to {@code step4-line-table.tsv}, and {@code step4-summary.txt}. No stability check.
     */
    static Step4 step4(Path dir, Spec spec, int threads) {
        Path root = dir.resolve("runs");
        var done = Rdr097Runner.run(step4Setting(), List.of(Rdr097Phase2.FIG4, Rdr097Phase2.FIG4_OFF), List.of(Start.REST), PEAK, root, spec, threads);
        var on = done.get(0).record();
        var off = done.get(1).record();
        String table = Rdr098Phase0Report.lineTable(Rdr097Measures.FIG4_LINE, on.cells().v1(), off.cells().v1());
        String summary = Rdr098Phase0Report.step4Summary(flag(on), on.t(), flag(off), off.t(), on.cells().v1(), off.cells().v1());
        Rdr098Phase0Report.write(dir, "step4-line-table.tsv", table);
        Rdr098Phase0Report.write(dir, "step4-summary.txt", summary);
        System.out.print(summary);
        return new Step4(on, off, table, summary);
    }

    private static String flag(Rdr097Record r) {
        return r.converged() ? r.outcome().name() : r.outcome() + " (counts as not meeting any measure)";
    }
}
