// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-097 Prerequisites: with every new switch off, readouts equal the committed RDR-096 records as text. Figs 4 and 5,
 * attention on and off, from rest under {@code Spec.RDR096}, are run through the new construction path (no column pad,
 * {@link Options#OFF}) and compared with {@code docs/laminart/rdr-096/step0/printed/CENTRE}: the readout file and the
 * run record as text (nine significant digits, every line: outcome, t, x and y of both areas), equal, and the saved end
 * state (every double of the LGN and of m, z, s, hF of both areas) to a relative 1e-9, the resolution of the record. The
 * states were written on the lab host; {@code Math.exp} and {@code Math.pow} are not bit-exact across platforms, and the
 * copy as it was before the switches differs from the saved state in the last bits of some values on a laptop. This test
 * enforces the readout and run-record text at nine digits and the saved states at a relative 1e-9; it does not enforce bit
 * identity. That the copy at fe88c6b and this copy give the same hash of the full state at the end of all four runs was
 * a manual check on one host, recorded in docs/laminart/rdr-097/ledger.md. A change to {@code conv}, to a kernel, or to
 * anything the switches touch moves the 9-digit record and shows here.
 */
class LaminartRdr097InertnessTest {

    /** The saved states were written on the lab host; the JVM's exp and pow can differ from this host's in the last bit. */
    static final double STATE_REL = 1e-9;

    static final Path CENTRE = Rdr096Step0.ROOT.resolve("printed").resolve("CENTRE");

    /** The four stimuli of the committed records: name, stimulus, attention peak (0 for the attention-off variants). */
    record Case(String name, LaminartStimuli st, double peak) {}

    static final List<Case> CASES = List.of(new Case("FIG4", LaminartStimuli.FIG4, LaminartStimuli.FIG4.attPeak),
                                            new Case("FIG5", LaminartStimuli.FIG5, LaminartStimuli.FIG5.attPeak),
                                            new Case("FIG4_ATT_OFF", LaminartStimuli.FIG4, 0),
                                            new Case("FIG5_ATT_OFF", LaminartStimuli.FIG5, 0));

    static String read(Path p) {
        try {
            return Files.readString(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The doubles of the saved state, in the order {@link Rdr096Step0#stateArrays} writes them. */
    static double[][] readState(Path file) {
        try (var in = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(Files.readAllBytes(file))))) {
            in.readUTF(); // magic
            in.readUTF(); // key
            in.readInt(); // rows
            in.readInt(); // cols
            double[][] out = new double[in.readInt()][];
            for (int a = 0; a < out.length; a++) {
                out[a] = new double[in.readInt()];
                for (int i = 0; i < out[a].length; i++) out[a][i] = in.readDouble();
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void explicitOffOptionsBuildTheSameCopyAsTheConstructorsThatNameNone() {
        for (double peak : new double[] {0, .05}) {
            var in = new double[5 * 7];
            for (int i = 0; i < 5; i++) in[i * 7 + 3] = .6;
            var a = new LaminartEquations(5, 7, in, peak, 2, 3, Bin.CENTRE, false, true, Params.PRINTED);
            var b = new LaminartEquations(5, 7, in, peak, 2, 3, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF);
            var c = new LaminartEquations(5, 7, in, peak, 2, 3, Bin.CENTRE, false);
            for (int s = 0; s < 300; s++) {
                a.step(.1);
                b.step(.1);
                c.step(.1);
            }
            assertArrayEquals(a.state(), b.state(), "peak " + peak);
            assertArrayEquals(a.state(), c.state(), "peak " + peak);
            assertEquals(a.maxDxDt, b.maxDxDt, 0);
        }
    }

    @Test
    void figs4And5FromRestEqualTheCommittedRdr096RecordsExactly() {
        // one thread each: the runs are independent and a run is about 30000 to 40000 steps
        var results = CASES.parallelStream().map(c -> {
            var run = LaminartRun.run(() -> c.st().build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, c.peak(), 0,
                                                         Options.OFF), LaminartRun.Spec.RDR096);
            return run;
        }).toList();
        int examined = 0, identical = 0;
        double maxRel = 0;
        for (int i = 0; i < CASES.size(); i++) {
            var c = CASES.get(i);
            var run = results.get(i);
            assertEquals(LaminartRun.Outcome.CONVERGED, run.outcome(), c.name());
            // the readout file
            double[] line = LaminartGateRuns.copyLine(c.st(), run);
            assertEquals("# readout..., t, converged, max lambda dt v m z s\n" + LaminartGateRuns.line("fp64", line),
                         read(CENTRE.resolve(c.name() + ".rest.fp64.txt")), c.name() + " readout file");
            // the run record: every line, to nine significant digits
            String record = LaminartGateRuns.runRecord(LaminartRun.readout(c.st(), run.eq()), run);
            assertEquals(read(CENTRE.resolve(c.name() + ".rest.fp64-run.txt")), record, c.name() + " run record");
            // the end state: the saved doubles against this run's, to a relative 1e-9, the record's own resolution (see the class comment)
            double[][] saved = readState(CENTRE.resolve(c.name() + ".rest.fp64-state.gz"));
            double[][] mine = Rdr096Step0.stateArrays(run.eq());
            assertEquals(saved.length, mine.length, c.name());
            for (int a = 0; a < saved.length; a++) {
                assertEquals(saved[a].length, mine[a].length, c.name() + " state array " + a);
                for (int k = 0; k < saved[a].length; k++) {
                    double x = saved[a][k], y = mine[a][k];
                    if (Double.doubleToLongBits(x) == Double.doubleToLongBits(y)) identical++;
                    else maxRel = Math.max(maxRel, Math.abs(x - y) / Math.max(Math.abs(x), Math.abs(y)));
                    assertTrue(x == y || Math.abs(x - y) <= STATE_REL * Math.max(Math.abs(x), Math.abs(y)),
                               c.name() + " state array " + a + " index " + k + ": " + x + " against " + y);
                }
                examined += saved[a].length;
            }
        }
        // non-vacuity: the four were run, converged and compared over the whole saved state
        assertTrue(examined > 4 * 10 * 1000, "state values compared: " + examined);
        System.out.println(String.format(Locale.ROOT,
                           "RDR-097 inertness: %d runs converged; outcome, t and the 9-digit run record equal; %d state values compared,"
                           + " %d bit-identical, largest relative difference of the rest %.2e",
                           CASES.size(), examined, identical, maxRel));
    }
}
