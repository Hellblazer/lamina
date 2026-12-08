// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Audit of the RDR-097 stimuli, readout and attention input (docs/laminart/audit/notes-stimuli.md). Fast checks: the
 * Fig 4 and Fig 5 stimuli and the attention field are mirror-symmetric about the line's axis (grid row 5.5), the cell
 * numbering puts the line where the paper's curves put it, the operators other than W keep the rows equal to rounding,
 * and, from a committed end state, how large attention's term is against the other drives of eq 20. Writes its numbers
 * to target/audit/.
 */
class LaminartAuditStimuliTest {

    static final Path OUT = Path.of("target", "audit");

    static void write(String name, String text) {
        try {
            Files.createDirectories(OUT);
            Files.writeString(OUT.resolve(name), text);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    static double mirrorDiff(double[] a, int rows, int cols, int planes) {
        double mx = 0;
        int n = rows * cols;
        for (int k = 0; k < planes; k++) for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            mx = Math.max(mx, Math.abs(a[k * n + r * cols + c] - a[k * n + (rows - 1 - r) * cols + c]));
        }
        return mx;
    }

    @Test
    void fig4AndFig5StimuliAndAttentionAreSymmetricAboutRow5point5() {
        var sb = new StringBuilder();
        for (var st : new LaminartStimuli[] {LaminartStimuli.FIG4, LaminartStimuli.FIG5}) {
            var in = st.input();
            assertEquals(12, in.rows());
            assertEquals(51, in.cols());
            assertEquals(0, mirrorDiff(in.image(), in.rows(), in.cols(), 1), 0, st + " input mirror-symmetric about row 5.5");
            var eq = st.build(Bin.CENTRE, false);
            assertEquals(0, mirrorDiff(eq.att, eq.rows, eq.cols, 1), 0, st + " attention mirror-symmetric");
            // to rounding only: the convolution sums mirrored taps in the opposite order
            assertEquals(0, mirrorDiff(eq.uPlus, eq.rows, eq.cols, 1), 1e-15, st + " retina u+ mirror-symmetric");
            // the line's cells: column c is cell c + 1; rows 5 and 6 only
            StringBuilder cells = new StringBuilder();
            for (int c = 0; c < in.cols(); c++) if (in.image()[5 * in.cols() + c] > 0) cells.append(c + 1).append(' ');
            double attMax = 0;
            int argR = -1, argC = -1;
            for (int i = 0; i < eq.n; i++) if (eq.att[i] > attMax) { attMax = eq.att[i]; argR = i / eq.cols; argC = i % eq.cols; }
            sb.append(String.format(Locale.ROOT, "%s strength %.3f line cells %s%n  attention grid max %.6f at row %d col %d (cell %d); printed peak %.3f%n",
                                    st, st.strength, cells.toString().trim(), attMax, argR, argC, argC + 1, st.attPeak));
            assertEquals(st.attPeak * Math.exp(-.5 / (2 * 1.5 * 1.5)), attMax, 1e-15, "the grid max is the Gaussian 0.5 cell off its centre on both axes");
        }
        // the Fig 4a raster: the attention bump's four brightest cells are rows 5-6, cols 5-6, as the port centres it
        var a = LaminartData.stimulus("fig4a-attention");
        for (int r : new int[] {5, 6}) for (int c : new int[] {5, 6}) assertEquals(255, a.v()[r * a.cols() + c], 0);
        // and its fall-off matches sd 1.5 sampled at half-integer offsets: 165/255 = exp(-(1.5^2 - .5^2) / (2 * 1.5^2))
        sb.append(String.format(Locale.ROOT, "fig4a raster 165/255 %.4f, sd-1.5 prediction %.4f; 64/255 %.4f, prediction %.4f%n",
                                165 / 255.0, Math.exp(-2 / 4.5), 64 / 255.0, Math.exp(-6 / 4.5)));
        write("stimuli-geometry.txt", sb.toString());
    }

    /**
     * Everything but W: with W symmetrised, after {@code steps} steps from rest the largest row-mirror difference over
     * every state array is rounding-sized; with the printed W it is not. Says whether the copy has an asymmetric
     * operation of its own (it does not, beyond rounding order) and how fast the printed W splits the rows.
     */
    @Test
    void onlyTheWKernelsBreakTheRowSymmetryBeyondRounding() {
        var sb = new StringBuilder();
        for (boolean symW : new boolean[] {true, false}) {
            for (var st : new LaminartStimuli[] {LaminartStimuli.FIG4, LaminartStimuli.FIG5}) {
                var eq = st.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, st.attPeak, 0, new Options(1, false, symW));
                sb.append(st).append(symW ? " symmetrised W:" : " printed W:");
                int done = 0;
                for (int target : new int[] {1, 10, 100, 1000, 3000}) {
                    while (done < target) { eq.step(LaminartGateRuns.DT); done++; }
                    double mx = 0;
                    for (var arr : new double[][] {eq.vPlus, eq.v1.c, eq.v1.m, eq.v1.z, eq.v1.s, eq.v2.m, eq.v2.z, eq.v2.s}) {
                        mx = Math.max(mx, mirrorDiff(arr, eq.rows, eq.cols, arr.length / eq.n));
                    }
                    sb.append(String.format(Locale.ROOT, " step %d %.3e;", target, mx));
                    if (symW) assertTrue(mx < 1e-9, st + " symmetrised W at step " + target + ": " + mx);
                }
                sb.append('\n');
            }
        }
        write("row-symmetry.txt", sb.toString());
    }

    /**
     * Attention's share of eq 20's excitatory input on the line, decoded from Phase 0 step 1's committed Fig 4 end state
     * (V21 = 0, attention 0.02): lambda [y]+, sum H F(z), a_excit att, and the inhibitory psi sum T+ s, horizontal plane,
     * rows 5 and 6. Also the bottom-up-only equilibrium lambda[y]+ / (1 + lambda[y]+): above Gamma = 0.2 means the line
     * is suprathreshold without any horizontal or attentional help.
     */
    @Test
    void attentionShareOfLayer23DriveOnTheLine() {
        var opts = Options.OFF;
        var params = Params.PRINTED.withV21(0);
        var eq = LaminartStimuli.FIG4.build(Bin.CENTRE, false, params, LaminartStimuli.FIG1_PAD, .02, 0, opts);
        Rdr097Record.readState(Path.of("docs/laminart/rdr-097/runs/p0-step1-v21-0/FIG4.p0.02.rest.fp64-state.gz"),
                               Rdr097Record.key("p0-step1-v21-0", "FIG4", .02, Start.REST), eq);
        eq.loadState(eq);
        int n = eq.n, cols = eq.cols, k = 1;
        var sb = new StringBuilder("cell row lambda[y]+ HF a_excit*att psi*T+s z z_bottomUpOnly\n");
        double minUp = Double.POSITIVE_INFINITY;
        for (int cell : new int[] {4, 5, 6, 7, 8, 10, 12, 20, 30, 38, 43, 44, 46, 48}) {
            for (int row : new int[] {5, 6}) {
                int i = row * cols + cell - 1, c = k * n + i;
                double ly = LaminartEquations.LAMBDA * LaminartEquations.pos(eq.v1.y[c]);
                double tps = 0;
                for (int r = 0; r < LaminartEquations.K; r++) tps += eq.v1.tPlus[r][k] * eq.v1.s[r * n + i];
                double up = ly / (1 + ly);
                if (cell >= 6 && cell <= 43) minUp = Math.min(minUp, up);
                sb.append(String.format(Locale.ROOT, "%d %d %.4f %.4f %.4f %.4f %.4f %.4f%n", cell, row, ly, eq.v1.hF[c],
                                        LaminartEquations.A_EXCIT * eq.att[i], LaminartEquations.PSI * tps, eq.v1.z[c], up));
            }
        }
        sb.append(String.format(Locale.ROOT, "smallest bottom-up-only equilibrium on the line (cells 6-43, rows 5-6): %.4f (Gamma 0.2)%n", minUp));
        write("attention-share.txt", sb.toString());
    }
}
