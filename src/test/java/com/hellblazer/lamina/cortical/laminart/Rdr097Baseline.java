// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Phase 0 step 0's importer: the committed RDR-096 records of the printed model (reading CENTRE) as {@link Rdr097Record}s,
 * so {@link Rdr097Scorer} scores the printed baseline without a re-run.
 *
 * <p>From rest ({@code docs/laminart/rdr-096/step0/printed/CENTRE}): outcome, t, dt, rerun, halvings and the largest rates
 * from the run record, V1's readout from its {@code readout} line, and V2's readout, the per-row horizontal-plane z and
 * the layer 2/3 maxima from the saved end state ({@code .rest.fp64-state.gz}), read as RDR-096 reads it
 * ({@link Rdr096Step0#readState}). So S1, S2, R1 and R2 from rest need no run.
 *
 * <p>From probe starts 1 to 3 ({@code docs/laminart/rdr-096/probes/bistability/CENTRE}): outcome, t, dt, rerun, halvings,
 * the seed and the sources and weights from the start record, and V1's readout. The start records hold nothing else, so
 * V2's readout and the per-row z are NaN arrays and {@link Rdr097Record#maxDxDt} and the z maxima are NaN; a measure that
 * reads them is undecided ({@link Rdr097Scorer}) until the run of step 0 for that start is on disk. {@link #combined}
 * reads that run in place of the import for Figs 4 and 5.
 */
final class Rdr097Baseline {

    private Rdr097Baseline() {}

    /** The setting label the imported records carry. */
    static final String SETTING = "rdr096-printed";

    static final String CIRCUIT = "RDR-096 committed records, printed model, reading CENTRE";

    /** The two stimuli whose probe starts step 0 re-runs, attention on. */
    static final java.util.Set<String> RERUN = java.util.Set.of("FIG4", "FIG5");

    /** Largest difference between a re-run start's V1 readout and the committed start record's that is read as equal. */
    static final double SAME_READOUT = 1e-6;

    private static final Pattern PROBE = Pattern.compile("# probe kind=(\\S+) seed=(-?\\d+) sources=(.*)");

    private static String read(Path p) {
        try {
            return Files.readString(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static double[] nans(int n) {
        double[] a = new double[n];
        Arrays.fill(a, Double.NaN);
        return a;
    }

    private static Outcome outcome(Map<String, double[]> m) { return Outcome.values()[(int) m.get("outcome")[0]]; }

    // ---------------------------------------------------------------- from rest

    /** The printed model's rest record of {@code stim} under {@code step0}, or null if there is none; its saved state missing is an error. */
    static Rdr097Record rest(Path step0, Stim stim) {
        var run = Rdr096Step0.printedRun(Bin.CENTRE, stim, Rdr096Step0.DEFAULT_PAD);
        Path file = run.record(step0);
        if (!Files.exists(file)) return null;
        var m = LaminartGateRuns.parseRunRecord(read(file));
        double[] v1 = m.get("readout");
        Cells cells;
        double zMax1 = Double.NaN, zMax2 = Double.NaN;
        if (Files.exists(run.state(step0))) {
            var eq = Model.REAL.build(run);
            Rdr096Step0.readState(run.state(step0), run, eq);
            var s = Rdr097Measures.cells(eq, stim.st());
            // V1's readout is the committed record's own; V2 and the rows come from the state
            cells = new Cells(v1, s.v2(), s.v1Row5(), s.v1Row6(), s.v2Row5(), s.v2Row6());
            zMax1 = Rdr097Measures.zMax(eq.v1.z);
            zMax2 = Rdr097Measures.zMax(eq.v2.z);
        } else {
            throw new IllegalStateException("no saved state " + run.state(step0) + " for the committed rest record of " + stim.name()
                                            + ": V2 and the rows cannot be read, and the baseline would score UNKNOWN there");
        }
        return new Rdr097Record(SETTING, stim.name(), Start.REST, stim.attPeak(), outcome(m), m.get("t")[0], m.get("dt")[0], m.get("end-t")[0],
                                m.get("rerun")[0] == 1, (int) m.get("halvings")[0], m.get("lambda-dt"), Double.NaN, cells, zMax1, zMax2, 0, null,
                                CIRCUIT);
    }

    /** V1's readout and nothing else: V2's readout NaN, the rows NaN on a line stimulus and empty on the others. */
    private static Cells lineless(Stim stim, double[] v1) {
        boolean line = Rdr097Measures.isLine(stim.st());
        int rows = line ? Rdr097Measures.CELLS : 0;
        return new Cells(v1, nans(v1.length), nans(rows), nans(rows), nans(rows), nans(rows));
    }

    // ---------------------------------------------------------------- from a probe start

    /** Probe start {@code index} (1 to 3) of {@code stim} under {@code probes}, or null if there is no record. */
    static Rdr097Record start(Path probes, Stim stim, int index) {
        if (index < 1 || index > 3) throw new IllegalArgumentException("the start rule uses probe starts 1 to 3: " + index);
        var item = new Rdr096BistabilityProbe.Item(Bin.CENTRE, stim, index);
        Path file = item.record(probes);
        if (!Files.exists(file)) return null;
        String text = read(file);
        Matcher h = PROBE.matcher(text.lines().findFirst().orElse(""));
        if (!h.matches()) throw new IllegalStateException(file + " has no probe header");
        var m = LaminartGateRuns.parseRunRecord(text);
        return new Rdr097Record(SETTING, stim.name(), Start.ofIndex(index), stim.attPeak(), outcome(m), m.get("t")[0], m.get("dt")[0], m.get("end-t")[0],
                                m.get("rerun")[0] == 1, (int) m.get("halvings")[0], m.get("lambda-dt"), Double.NaN,
                                lineless(stim, m.get("readout")), Double.NaN, Double.NaN, Long.parseLong(h.group(2)), h.group(3), CIRCUIT);
    }

    // ---------------------------------------------------------------- the records

    /** The imported records alone, read on demand and kept. */
    static Records imported(Path step0, Path probes) {
        var cache = new HashMap<String, java.util.Optional<Rdr097Record>>();
        return (name, start, peak) -> {
            if (Rdr096Step0.CALIBRATION.stream().noneMatch(s -> s.name().equals(name))) return null; // BLANK has no RDR-096 record
            Stim stim = Rdr096Step0.stim(name);
            var rec = cache.computeIfAbsent(name + "/" + start.id(), k -> java.util.Optional.ofNullable(
                start == Start.REST ? rest(step0, stim) : start(probes, stim, start.index())));
            return rec.isPresent() && rec.get().peak() == peak ? rec.get() : null;
        };
    }

    /** {@link #imported} under the default paths. */
    static Records imported() { return imported(Rdr096Step0.ROOT, Rdr096BistabilityProbe.ROOT); }

    /**
     * The printed baseline: the imported records, with the re-run of a probe start of Fig 4 or Fig 5 (attention on) read in
     * its place when its record is on disk under {@code runsRoot/<runsSetting>}.
     */
    static Records combined(Records imported, Path runsRoot, String runsSetting) {
        return (stim, start, peak) -> {
            if (start.probe() && RERUN.contains(stim)) {
                var run = Rdr097Record.find(runsRoot, runsSetting, stim, peak, start);
                if (run != null) return run;
            }
            return imported.get(stim, start, peak);
        };
    }

    // ---------------------------------------------------------------- the determinism check

    /**
     * A re-run start against the committed start record it repeats: the same outcome and stiffness-restart count and V1's
     * readout equal to {@link #SAME_READOUT}. Anything else is reported before the baseline is used.
     */
    record Check(String stim, Start start, boolean sameOutcome, boolean sameHalvings, double maxDiff, double committedT, double runT) {
        boolean same() { return sameOutcome && sameHalvings && maxDiff <= SAME_READOUT; }
    }

    static Check check(Rdr097Record committed, Rdr097Record run) {
        double mx = 0;
        double[] a = committed.cells().v1(), b = run.cells().v1();
        if (a.length != b.length) mx = Double.POSITIVE_INFINITY;
        else for (int i = 0; i < a.length; i++) mx = Math.max(mx, Math.abs(a[i] - b[i]));
        if (Double.isNaN(mx)) mx = Double.POSITIVE_INFINITY;
        return new Check(run.stim(), run.start(), committed.outcome() == run.outcome(), committed.halvings() == run.halvings(), mx, committed.t(), run.t());
    }
}
