// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Copy;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Result;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Stepper;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * RDR-098 Phase 0 step 1: the controls of the stability check ({@link Rdr098Stability}). Every control must give its
 * stated verdict before any Phase 1 run is scored; if one fails, stop, fix the check and run step 1 again.
 *
 * <p>Slow: tagged {@code slow}, so the default suite skips it; the controls bead runs it through lab-remote with
 * {@code -Dsurefire.excludedGroups=none}. One case per method (the reach grid is one parameterized case per e-fold
 * time), and each case writes its own file under {@code docs/laminart/rdr-098/phase0/controls/} and appends one line to
 * {@code controls.tsv} before it asserts, so one failure or one out-of-memory loses one case.
 *
 * <p><b>Synthetic systems.</b> Linear, 2000 variables: x' = A (x - x*), A = Q diag(lambda) Q^T, x* = 0, Q the
 * orthonormal basis of seed 98100 ({@link Rdr098Modal#orthonormal}), perturbed by the check's own rule (seeds 98000 and
 * 98001, two unmirrored draws, largest entry 1e-6, no bounds). The RDR fixes the slowest stable time constant (400) and
 * the unstable e-fold time; the other modes' time constants are this test's choice and are recorded in the ledger:
 * <ul>
 *   <li>mode 0, the slowest stable mode: time constant 400;</li>
 *   <li>mode 1, a saddle's unstable mode: e-fold time as the case says (in the drift case mode 1 is stable, like the rest);</li>
 *   <li>the other 1999 (drift) or 1998 (saddle) stable modes: time constants spread geometrically from 300 down to 2
 *       (so every one is faster than 400, and the dt 0.1 Euler step keeps |1 + dt lambda| below 1).</li>
 * </ul>
 * Each system starts at its fixed point plus mode 0 at the amplitude that makes its largest rate 1e-7 (the drift case),
 * and, for a saddle, plus mode 1 at the amplitude that makes the largest entry of its displacement 1e-12 (the same
 * convention as the small saddle in {@link Rdr098StabilityTest}; the RDR does not say whether 1e-12 is the coefficient or
 * the largest entry, and the verdict does not turn on it: it moves the starting rate by about 1e-12 / e-fold).
 *
 * <p>Cost. The system is stepped in modal coordinates ({@link Rdr098Modal}): one Euler step is 2000 multiplications,
 * so a verdict (3 x 30000 steps) is about 2e8 multiplications plus a few O(n^2) projections, seconds, against 3.6e11
 * multiply-adds for the dense step. The basis (Gram-Schmidt twice, about 1.6e10 multiply-adds) is built once per JVM.
 * The modal step is the dense Euler step to rounding; {@link Rdr098ModalTest} shows it against {@link
 * Rdr098Stability.Linear}.
 *
 * <p><b>Copy.</b> The check runs on {@link LaminartEquations} (the FP64 copy) through {@link Copy}. The saddle and the
 * tightened state are RDR-097's saved FIG4 rest end states, built and loaded as the audit tests build and load them. The
 * zero state is the blank stimulus (RDR-097's, no input, the Fig 4 grid) with attention peak 0 and no state loaded; it is
 * not FIG4 or FIG5, so it is unmirrored ({@link Rdr098Stability#mirrored}).
 *
 * <p>Local runs for compilation only: {@code -Drdr098.controls.n=} (system size), {@code -Drdr098.controls.time=}
 * (continuation length), {@code -Drdr098.controls.dir=} (where the files go) and {@code -Drdr098.controls.tightenCap=}
 * (steps allowed to tighten a state). The defaults are the RDR's. Every result line carries n, time and dt, so a short run
 * cannot pass for a control, and the share of entries dropped from each perturbation ({@code dropped1}, {@code dropped2}).
 * A state loaded from an RDR-097 record is continued at the dt its record vouches for ({@link Rdr098Stability#continuationDt}).
 */
@Tag("slow")
class Rdr098StabilityControlsTest {

    static final int N = Integer.getInteger("rdr098.controls.n", 2000);
    static final double TIME = Double.parseDouble(System.getProperty("rdr098.controls.time", Double.toString(Rdr098Stability.DEFAULT_TIME)));
    /** The run's step; every check here passes it (or the dt a loaded record vouches for) explicitly. */
    static final double DT = Rdr098Stability.RUN_DT;
    static final Path DIR = Path.of(System.getProperty("rdr098.controls.dir", "docs/laminart/rdr-098/phase0/controls"));
    static final long TIGHTEN_CAP = Long.getLong("rdr098.controls.tightenCap", 400_000L);
    static final long BASIS_SEED = 98100;
    static final double TIGHT = 1e-12;

    static final String HEADER = "case\tverdict\treason\td1(0)\td1(T)\td2(0)\td2(T)\tr(0)\tr(T)\tdropped1\tdropped2\tn\ttime\tdt\tseconds\tnote";

    // ---------------------------------------------------------------- the recording

    private static final List<String> GRID = new ArrayList<>();

    private static synchronized void record(String id, Result r, long nanos, String note) {
        String line = String.format(Locale.ROOT, "%s\t%s\t%s\t%.6e\t%.6e\t%.6e\t%.6e\t%.6e\t%.6e\t%.4f\t%.4f\t%s\t%s\t%s\t%.1f\t%s", id,
                                    r.verdict(), r.reason().isEmpty() ? "-" : r.reason(), r.d1Start(), r.d1End(), r.d2Start(), r.d2End(),
                                    r.rStart(), r.rEnd(), r.dropped1(), r.dropped2(), id.startsWith("synthetic") ? Integer.toString(N) : "copy",
                                    trim(r.time()), trim(r.dt()), nanos / 1e9, note);
        write(id + ".txt", HEADER + "\n" + line + "\n" + String.format(Locale.ROOT,
              "d1 growth %.4g, d2 growth %.4g, r(T)/r(0) %.4g%n", r.d1End() / r.d1Start(), r.d2End() / r.d2Start(), r.rEnd() / r.rStart()));
        append("controls.tsv", line, HEADER);
        System.out.println(line);
    }

    private static String trim(double v) { return v == Math.rint(v) ? Long.toString((long) v) : Double.toString(v); }

    private static void write(String file, String text) {
        try {
            Files.createDirectories(DIR);
            Files.writeString(DIR.resolve(file), text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void append(String file, String line, String header) {
        try {
            Files.createDirectories(DIR);
            Path p = DIR.resolve(file);
            if (!Files.exists(p)) Files.writeString(p, header + "\n", StandardCharsets.UTF_8);
            Files.writeString(p, line + "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---------------------------------------------------------------- synthetic systems

    private static double[][] basis;

    private static synchronized double[][] basis() {
        if (basis == null) basis = Rdr098Modal.orthonormal(N, BASIS_SEED);
        return basis;
    }

    private static Result syntheticCheck(String id, double eFold, String note) {
        long t0 = System.nanoTime();
        var sys = Rdr098Modal.system(basis(), eFold, false);
        var r = Rdr098Stability.check(sys, TIME, DT);
        record(id, r, System.nanoTime() - t0, note);
        return r;
    }

    @Test
    void syntheticDriftCaseAllModesStableSlowestTimeConstant400ReadsStable() {
        var r = syntheticCheck("synthetic-drift-tau400", 0, "every mode stable; mode 0 time constant 400 at largest rate 1e-7");
        assertEquals(1e-7, r.rStart(), 1e-7 * 1e-6, "the system starts at its drift rate");
        assertEquals(Verdict.STABLE, r.verdict(), r.toString());
    }

    @Test
    void syntheticSaddleWithEFoldTime230ReadsUnstable() {
        var r = syntheticCheck("synthetic-saddle-efold230", 230, "one unstable mode, e-fold 230, entry 1e-12");
        assertEquals(Verdict.UNSTABLE, r.verdict(), r.toString());
    }

    /** The e-fold times of the reach grid; 475, 500 and 550 refine the bracket between 400 and 650. */
    static final double[] GRID_E_FOLDS = {400, 475, 500, 550, 650, 1000, 1300, 2000};

    static DoubleStream gridEFolds() { return Arrays.stream(GRID_E_FOLDS); }

    /** The reach grid: only that each verdict is recorded; no assertion on a verdict. The measured reach is the slowest e-fold read unstable. */
    @ParameterizedTest(name = "e-fold {0}")
    @MethodSource("gridEFolds")
    void syntheticReachGridRecordsTheVerdict(double eFold) {
        var r = syntheticCheck("synthetic-reach-efold" + trim(eFold), eFold, "reach grid: recorded, no verdict expected");
        synchronized (GRID) {
            GRID.add(trim(eFold) + "\t" + r.verdict());
        }
        assertNotNull(r.verdict());
    }

    /** The measured reach, from the grid cases that ran in this JVM. */
    @AfterAll
    static void theMeasuredReach() {
        List<String> rows;
        synchronized (GRID) {
            rows = new ArrayList<>(GRID);
        }
        if (rows.isEmpty()) return;
        rows.sort((a, b) -> Double.compare(Double.parseDouble(a.split("\t")[0]), Double.parseDouble(b.split("\t")[0])));
        double reach = Double.NaN, smallestOther = Double.NaN;
        var sb = new StringBuilder("e-fold\tverdict (n=" + N + ", time=" + trim(TIME) + ", dt=" + DT + ")\n");
        for (String row : rows) {
            sb.append(row).append('\n');
            double eFold = Double.parseDouble(row.split("\t")[0]);
            if (row.endsWith("UNSTABLE")) reach = Math.max(Double.isNaN(reach) ? 0 : reach, eFold);
            else smallestOther = Double.isNaN(smallestOther) ? eFold : Math.min(smallestOther, eFold);
        }
        sb.append(Double.isNaN(reach) ? "measured reach: none of the grid read unstable\n"
                                      : "measured reach (slowest e-fold read unstable): " + trim(reach) + "\n");
        sb.append("bracket: largest unstable ").append(Double.isNaN(reach) ? "none" : trim(reach))
          .append(", smallest non-unstable ").append(Double.isNaN(smallestOther) ? "none" : trim(smallestOther));
        if (!Double.isNaN(reach) && !Double.isNaN(smallestOther) && smallestOther < reach) sb.append(" (not monotone: a non-unstable e-fold is below an unstable one)");
        sb.append('\n');
        sb.append("grid cases run in this JVM: ").append(rows.size()).append(" of ").append(GRID_E_FOLDS.length).append('\n');
        write("reach.txt", sb.toString());
        System.out.print(sb);
    }

    // ---------------------------------------------------------------- the copy

    /** RDR-097's p2-symw FIG4 setting and p0-step1-v21-0 FIG4 setting. */
    private static final Options SYMW = new Options(1, false, true);

    private static Supplier<LaminartEquations> fig4(Params params, Options options) {
        return () -> LaminartStimuli.FIG4.build(Bin.CENTRE, false, params, LaminartStimuli.FIG1_PAD, .02, 0, options);
    }

    private static LaminartEquations loadedFig4(String setting, Supplier<LaminartEquations> blank) {
        var eq = blank.get();
        Rdr097Record.readState(Path.of("docs/laminart/rdr-097/runs/" + setting + "/FIG4.p0.02.rest.fp64-state.gz"),
                               Rdr097Record.key(setting, "FIG4", .02, Start.REST), eq);
        eq.loadState(eq);
        return eq;
    }

    /** The dt a loaded RDR-097 FIG4 rest state is continued at: its record's, which must be the run's with no halving. */
    private static double loadedDt(String setting) {
        var rec = Rdr097Record.read(Rdr097Record.record(Rdr097Runner.ROOT, setting, "FIG4", .02, Start.REST));
        return Rdr098Stability.continuationDt(rec.dt(), rec.halvings());
    }

    private static Result copyCheck(String id, Stepper end, double dt, String note) {
        long t0 = System.nanoTime();
        var r = Rdr098Stability.check(end, TIME, dt);
        record(id, r, System.nanoTime() - t0, note);
        return r;
    }

    @Test
    void copySaddleRdr097P2SymwFig4RestStateReadsUnstable() {
        var blank = fig4(Params.PRINTED, SYMW);
        var end = new Copy(loadedFig4("p2-symw", blank), blank, Rdr098Stability.mirrored("FIG4"));
        var r = copyCheck("copy-saddle-p2-symw-fig4", end, loadedDt("p2-symw"), "RDR-097 p2-symw FIG4 p0.02 rest end state, symmetrisedW on");
        assertEquals(Verdict.UNSTABLE, r.verdict(), r.toString());
    }

    @Test
    void copyZeroStateBlankStimulusNoAttentionReadsStable() {
        Supplier<LaminartEquations> blank = () -> LaminartStimuli.buildBlank(Bin.CENTRE, false, Params.PRINTED, 0, 0, Options.OFF);
        var eq = blank.get();
        double[] zero = new Copy(eq, blank, Rdr098Stability.mirrored(Rdr097Runner.BLANK.name())).get();
        for (double v : zero) assertEquals(0, v, 0, "the fresh copy is the all-zero state");
        var r = copyCheck("copy-zero-state-blank-att0", new Copy(eq, blank, Rdr098Stability.mirrored(Rdr097Runner.BLANK.name())), DT,
                          "blank stimulus, attention peak 0, all-zero state, unmirrored");
        assertEquals(Verdict.STABLE, r.verdict(), r.toString());
    }

    @Test
    void copyTightenedStateReadsTheSameBeforeAndAfterContinuingToARateBelow1em12() {
        var params = Params.PRINTED.withV21(0);
        var blank = fig4(params, Options.OFF);
        boolean mirrored = Rdr098Stability.mirrored("FIG4");
        double dt = loadedDt("p0-step1-v21-0");
        // directly, as saved (its largest rate is at or below 1e-7)
        var direct = copyCheck("copy-tightened-direct-p0-step1-v21-0-fig4",
                               new Copy(loadedFig4("p0-step1-v21-0", blank), blank, mirrored), dt,
                               "RDR-097 p0-step1-v21-0 FIG4 p0.02 rest end state as saved, V21 = 0");
        // the same state continued until its largest rate is below 1e-12
        var eq = loadedFig4("p0-step1-v21-0", blank);
        long steps = 0;
        double rate = Double.NaN;
        while (steps < TIGHTEN_CAP) {
            eq.step(dt);
            steps++;
            rate = eq.maxDxDt;
            if (!Double.isFinite(rate) || rate < TIGHT) break;
        }
        boolean tight = Double.isFinite(rate) && rate < TIGHT;
        String note = String.format(Locale.ROOT, "same state continued %d steps (t %.1f) to a largest rate of %.3e%s", steps, steps * dt, rate,
                                    tight ? "" : "; NOT BELOW 1e-12 WITHIN THE CAP");
        long t0 = System.nanoTime();
        var after = Rdr098Stability.check(new Copy(eq, blank, mirrored), TIME, dt);
        // the report line carries both verdicts and both sets of values, so that two UNDECIDED verdicts cannot pass for a decided agreement
        String both = note + "; direct " + describe(direct) + "; after " + describe(after) + "; " + agreement(direct, after);
        record("copy-tightened-after-p0-step1-v21-0-fig4", after, System.nanoTime() - t0, both);
        assertTrue(tight, note);
        assertEquals(direct.verdict(), after.verdict(), "direct " + direct + "\nafter " + after);
    }

    private static String describe(Result r) {
        return String.format(Locale.ROOT, "%s (d1 %.3e to %.3e, d2 %.3e to %.3e, r %.3e to %.3e, dropped %.4f %.4f)", r.verdict(), r.d1Start(), r.d1End(),
                             r.d2Start(), r.d2End(), r.rStart(), r.rEnd(), r.dropped1(), r.dropped2());
    }

    private static String agreement(Result direct, Result after) {
        if (direct.verdict() != after.verdict()) return "the verdicts DISAGREE";
        return direct.verdict() == Verdict.UNDECIDED ? "the verdicts agree, both UNDECIDED (an agreement that decides nothing)"
                                                      : "the verdicts agree, both " + direct.verdict();
    }
}
