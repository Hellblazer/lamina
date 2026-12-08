// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * One RDR-097 run's record (the run record of Phase 0 to 3): the stimulus, start, circuit setting and attention peak it
 * was run with, the circuit it was run on ({@link #circuit}), its outcome, t, final dt and stiffness-restart count
 * ({@link LaminartRun.Result#halvings}), the largest rate of the last step ({@code maxDxDt}), the V1 and
 * V2 readouts, the horizontal-plane z of rows 5 and 6 in both areas, the largest layer 2/3 z of each area (the
 * modulation check reads it), and, for a probe start, its seed, the sources and weights it mixed and its variant
 * weight. The end state is saved next to it ({@link #writeState}); the record is written last, so its presence marks
 * the run complete.
 *
 * <p>Not here: t_L and t_S. They come from the per-cell rate trace of ART-paqy.1, not from {@link LaminartRun.Result}.
 *
 * <p>Files, under {@code <root>/<setting>/}: {@code <STIM>.p<peak>.<start>.fp64-run.txt} and
 * {@code .fp64-state.gz}. A line is a tag then numbers (Java's {@code Double.toString}, so a value reads back exactly);
 * the strings are in the {@code #} header lines. Readouts hold cells 1 to 51 (Figs 4 and 5; Fig 1 and Fig 3 keep their
 * own length).
 */
record Rdr097Record(String setting, String stim, Start start, double peak, Outcome outcome, double t, double dt, double endT,
                    boolean rerun, int halvings, double[] lambdaDt, double maxDxDt, Cells cells, double zMaxV1, double zMaxV2,
                    long seed, String sources, String circuit) {

    boolean converged() { return outcome == Outcome.CONVERGED; }

    /**
     * {@code circuit} is the fingerprint of the circuit the run was made on: the setting's Params, Options and column pad
     * and the lattice the copy was built with. The runner refuses a record whose fingerprint is not the setting's.
     */
    static final String CIRCUIT_TAG = "# rdr097 circuit ";

    /** The summed weight of the T+ 1.0 end state in the start (0 for rest). */
    double variantWeight() { return sources == null ? 0 : Rdr097Starts.Line.variantWeight(sources); }

    // ---------------------------------------------------------------- paths

    static final java.util.regex.Pattern LABEL = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._=+-]*");

    static String peakText(double peak) { return Double.toString(peak); }

    static String base(String stim, double peak, Start start) { return stim + ".p" + peakText(peak) + "." + start.id(); }

    static Path dir(Path root, String setting) {
        if (!LABEL.matcher(setting).matches()) throw new IllegalArgumentException("a setting label is letters, digits and . _ = + -: " + setting);
        return root.resolve(setting);
    }

    static Path record(Path root, String setting, String stim, double peak, Start start) {
        return dir(root, setting).resolve(base(stim, peak, start) + ".fp64-run.txt");
    }

    static Path state(Path root, String setting, String stim, double peak, Start start) {
        return dir(root, setting).resolve(base(stim, peak, start) + ".fp64-state.gz");
    }

    /** The identity written into a state file and checked on load. */
    static String key(String setting, String stim, double peak, Start start) {
        return "rdr097/" + setting + "/" + stim + "/" + peakText(peak) + "/" + start.id();
    }

    // ---------------------------------------------------------------- text

    private static String num(double v) { return Double.toString(v); }

    private static String line(String tag, double... v) {
        var sb = new StringBuilder(tag);
        for (double x : v) sb.append(' ').append(num(x));
        return sb.append('\n').toString();
    }

    String text() {
        var sb = new StringBuilder("# rdr097 run record v1: outcome, t, dt, end-t, rerun-to-40000 (1/0), stiffness halvings, max lambda dt v m z s, the largest rate of the last step (max dx/dt),"
                                   + " V1 and V2 readouts (cells 1 to 51 on Figs 4 and 5), horizontal-plane z of rows 5 and 6 in V1 and V2, the largest"
                                   + " layer 2/3 z of V1 and V2 (every cell and plane); the end state is in the .fp64-state.gz beside it\n");
        sb.append("# rdr097 setting=").append(setting).append(" stim=").append(stim).append(" start=").append(start.id())
          .append(" peak=").append(peakText(peak)).append('\n');
        sb.append(CIRCUIT_TAG).append(circuit).append('\n');
        if (start.probe()) sb.append("# probe seed=").append(seed).append(" sources=").append(sources).append('\n');
        sb.append("outcome ").append(outcome).append('\n');
        sb.append(line("peak", peak)).append(line("start-index", start.index()));
        sb.append(line("t", t)).append(line("dt", dt)).append(line("end-t", endT));
        sb.append(line("rerun", rerun ? 1 : 0)).append(line("halvings", halvings));
        sb.append(line("lambda-dt", lambdaDt)).append(line("max-dxdt", maxDxDt));
        sb.append(line("variant-weight", variantWeight()));
        sb.append(line("zmax-v1", zMaxV1)).append(line("zmax-v2", zMaxV2));
        sb.append(line("readout-v1", cells.v1())).append(line("readout-v2", cells.v2()));
        sb.append(line("row5-v1", cells.v1Row5())).append(line("row6-v1", cells.v1Row6()));
        sb.append(line("row5-v2", cells.v2Row5())).append(line("row6-v2", cells.v2Row6()));
        return sb.toString();
    }

    private static final Pattern HEADER = Pattern.compile("# rdr097 setting=(\\S+) stim=(\\S+) start=(\\S+) peak=(\\S+)");
    private static final Pattern PROBE = Pattern.compile("# probe seed=(-?\\d+) sources=(.*)");

    static Rdr097Record parse(String text) {
        String setting = null, stim = null, sources = null, circuit = null;
        Start start = null;
        double peak = Double.NaN;
        long seed = 0;
        Outcome outcome = null;
        Map<String, double[]> v = new HashMap<>();
        for (String l : text.split("\n")) {
            if (l.isBlank()) continue;
            Matcher h = HEADER.matcher(l);
            if (h.matches()) {
                setting = h.group(1);
                stim = h.group(2);
                start = Start.parse(h.group(3));
                peak = Double.parseDouble(h.group(4));
                continue;
            }
            if (l.startsWith(CIRCUIT_TAG)) {
                circuit = l.substring(CIRCUIT_TAG.length());
                continue;
            }
            Matcher p = PROBE.matcher(l);
            if (p.matches()) {
                seed = Long.parseLong(p.group(1));
                sources = p.group(2);
                continue;
            }
            if (l.startsWith("#")) continue;
            String[] t = l.trim().split(" ");
            if (t[0].equals("outcome")) {
                outcome = Outcome.valueOf(t[1]);
                continue;
            }
            double[] a = new double[t.length - 1];
            for (int i = 1; i < t.length; i++) a[i - 1] = Double.parseDouble(t[i]);
            v.put(t[0], a);
        }
        if (setting == null || outcome == null) throw new IllegalArgumentException("not an rdr097 run record");
        if (circuit == null) throw new IllegalArgumentException("the run record has no circuit fingerprint line");
        return new Rdr097Record(setting, stim, start, peak, outcome, one(v, "t"), one(v, "dt"), one(v, "end-t"), one(v, "rerun") == 1,
                                (int) one(v, "halvings"), get(v, "lambda-dt"), one(v, "max-dxdt"),
                                new Cells(get(v, "readout-v1"), get(v, "readout-v2"), get(v, "row5-v1"), get(v, "row6-v1"),
                                          get(v, "row5-v2"), get(v, "row6-v2")),
                                one(v, "zmax-v1"), one(v, "zmax-v2"), seed, sources, circuit);
    }

    private static double[] get(Map<String, double[]> v, String tag) {
        double[] a = v.get(tag);
        if (a == null) throw new IllegalArgumentException("the run record has no " + tag + " line");
        return a;
    }

    private static double one(Map<String, double[]> v, String tag) { return get(v, tag)[0]; }

    // ---------------------------------------------------------------- files

    /** Writes the record under {@code root} (atomically, after the state: its presence marks the run complete). */
    void write(Path root) {
        Rdr096Step0.writeAtomic(record(root, setting, stim, peak, start), text().getBytes(StandardCharsets.UTF_8));
    }

    static Rdr097Record read(Path file) {
        try {
            return parse(Files.readString(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The record of a run on disk, or null. */
    static Rdr097Record find(Path root, String setting, String stim, double peak, Start start) {
        Path p = record(root, setting, stim, peak, start);
        return Files.exists(p) ? read(p) : null;
    }

    // ---------------------------------------------------------------- the end state

    private static final String STATE_MAGIC = "rdr097-state 1";

    /**
     * Saves the end state of a finished run: the arrays of {@link Rdr096Step0#stateArrays}, as
     * {@link Rdr096Step0#writeState} writes them (gzipped big-endian doubles, exact), tagged with this run's identity
     * ({@link #key}) instead of a Step 0 run's, which cannot name a setting or a peak.
     */
    static void writeState(Path file, String key, LaminartEquations eq) {
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(new GZIPOutputStream(bytes))) {
            out.writeUTF(STATE_MAGIC);
            out.writeUTF(key);
            out.writeInt(eq.rows);
            out.writeInt(eq.cols);
            double[][] arrays = Rdr096Step0.stateArrays(eq);
            out.writeInt(arrays.length);
            for (double[] a : arrays) {
                out.writeInt(a.length);
                for (double x : a) out.writeDouble(x);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Rdr096Step0.writeAtomic(file, bytes.toByteArray());
    }

    /** Overwrites the state of {@code target} with the file's, after checking the identity and the sizes. */
    static void readState(Path file, String key, LaminartEquations target) {
        byte[] data;
        try {
            data = Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        try (var in = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(data)))) {
            if (!STATE_MAGIC.equals(in.readUTF())) throw new IllegalStateException(file + " is not an rdr097 state file");
            String got = in.readUTF();
            if (!got.equals(key)) throw new IllegalStateException(file + " holds the state of " + got + ", not of " + key);
            int rows = in.readInt(), cols = in.readInt();
            if (rows != target.rows || cols != target.cols) {
                throw new IllegalStateException(file + " is a " + rows + " x " + cols + " lattice, the run's is " + target.rows + " x " + target.cols);
            }
            double[][] arrays = Rdr096Step0.stateArrays(target);
            if (in.readInt() != arrays.length) throw new IllegalStateException(file + ": wrong number of arrays");
            for (double[] a : arrays) {
                if (in.readInt() != a.length) throw new IllegalStateException(file + ": wrong array length");
                for (int i = 0; i < a.length; i++) a[i] = in.readDouble();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
