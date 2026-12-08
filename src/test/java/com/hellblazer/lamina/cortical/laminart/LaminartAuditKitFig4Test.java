// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Audit instrument for RDR-097 Gap 3 on the production kit ({@link LaminartCircuit}, FP32, V1 and V2): which grid row
 * of Fig 4's two-row line wins, and why. The Fig 4 stimulus (line on rows 5 and 6 of 12, attention centred on row 5.5)
 * is exactly symmetric top to bottom, so in exact arithmetic with mirror-symmetric kernels the field is too; the
 * kit is mirror-equivariant to FP32 rounding ({@link LaminartAuditKitTest}). Three circuits, from rest:
 *
 * <ul>
 * <li>printed: the CENTRE kernels, as the copy builds them;
 * <li>flipped: every oriented W kernel mirrored top to bottom (H is already symmetric), so this circuit is the
 * printed one's mirror image, and its field should be the printed field mirrored if the kernels pick the row;
 * <li>symw: W symmetrised (the copy's switch), so only rounding breaks the symmetry.
 * </ul>
 *
 * At each checkpoint: S1, S2, R1, R2, G4(a) as RDR-097 defines them ({@link Rdr097Measures}), the signed mean of
 * row 6 minus row 5 over the line (cells 6 to 43) in each area, and the largest |dz/dt| of the last step (both areas).
 * Written to target/audit-kit/fig4-kit.txt. Asserts only that the runs stay finite and the stimulus is symmetric.
 *
 * <p>Run: {@code ./mvnw -q test -Dtest=LaminartAuditKitFig4Test -Dsurefire.excludedGroups=none} (lab-remote, lab-m).
 */
@Tag("slow")
class LaminartAuditKitFig4Test {

    static final int K = 2;
    static final float DT = .1f; // the gate runs' dt
    static final double[] CHECK_T = {500, 1000, 2000, 4000, 10000, 20000, 40000};
    static final Path OUT = Path.of("target", "audit-kit");

    record Case(String name, LaminartKernels v1, LaminartKernels v2, double endT) {}

    static Kernel[][] flipped(Kernel[][] w) {
        Kernel[][] out = new Kernel[K][K];
        for (int r = 0; r < K; r++) for (int k = 0; k < K; k++) out[r][k] = LaminartAuditKitTest.flipRows(w[r][k]);
        return out;
    }

    static LaminartKernels flippedKernels(boolean v2) {
        var bin = LaminartData.Bin.CENTRE;
        return LaminartAuditKitTest.kit(flipped(LaminartAuditKitTest.wSet("w-plus", bin, k -> k)),
                                        flipped(LaminartAuditKitTest.wSet("w-minus", bin, k -> k)),
                                        LaminartAuditKitTest.hSet(v2));
    }

    static double[] zArray(LaminartCircuit circ, boolean v2, int nk) {
        float[] st = v2 ? circ.v2().state() : circ.v1().state();
        int off = v2 ? circ.v2StateOffsets()[1] : circ.stateOffsets()[3];
        double[] z = new double[nk];
        for (int i = 0; i < nk; i++) z[i] = st[off + i];
        return z;
    }

    static double signedRowDiff(double[] r5, double[] r6) {
        double s = 0;
        for (int cell : Rdr097Measures.FIG4_LINE) s += r6[cell - 1] - r5[cell - 1];
        return s / Rdr097Measures.FIG4_LINE.length;
    }

    static List<String> run(Case c) {
        var st = LaminartStimuli.FIG4;
        var in = st.input();
        int rows = in.rows(), cols = in.cols();
        var lat = new LaminartLattice(rows, cols, K);
        int nk = lat.cells();
        var circ = new LaminartCircuit(lat, 1, c.v1(), c.v2());
        float[] im = new float[in.image().length];
        for (int i = 0; i < im.length; i++) im[i] = (float) in.image()[i];
        circ.stimulus(im, 0, (float) st.attPeak, (float) LaminartStimuli.ATT_ROW, (float) LaminartStimuli.ATT_COL);
        List<String> lines = new ArrayList<>();
        long step = 0;
        double[] prev1 = null, prev2 = null;
        for (double t : CHECK_T) {
            if (t > c.endT()) break;
            long target = Math.round(t / DT);
            while (step < target) {
                if (step == target - 1) {
                    prev1 = zArray(circ, false, nk);
                    prev2 = zArray(circ, true, nk);
                }
                circ.step(DT);
                step++;
            }
            double[] z1 = zArray(circ, false, nk), z2 = zArray(circ, true, nk);
            double rate = 0;
            for (int i = 0; i < nk; i++) {
                rate = Math.max(rate, Math.abs(z1[i] - prev1[i]) / DT);
                rate = Math.max(rate, Math.abs(z2[i] - prev2[i]) / DT);
            }
            double[] ro1 = Rdr097Measures.readout(z1, rows, cols, st), ro2 = Rdr097Measures.readout(z2, rows, cols, st);
            double[] a5 = Rdr097Measures.row(z1, rows, cols, Rdr097Measures.ROW5);
            double[] a6 = Rdr097Measures.row(z1, rows, cols, Rdr097Measures.ROW6);
            double[] b5 = Rdr097Measures.row(z2, rows, cols, Rdr097Measures.ROW5);
            double[] b6 = Rdr097Measures.row(z2, rows, cols, Rdr097Measures.ROW6);
            lines.add(String.format(Locale.ROOT,
                                    "%-8s t %7.0f  S1 %.4f S2 %.4f R1 %.4f R2 %.4f G4a %+.4f  row6-row5 V1 %+.4f V2 %+.4f  rate %.2e",
                                    c.name(), t, Rdr097Measures.spread(ro1), Rdr097Measures.spread(ro2),
                                    Rdr097Measures.asymmetry(a5, a6, Rdr097Measures.FIG4_LINE),
                                    Rdr097Measures.asymmetry(b5, b6, Rdr097Measures.FIG4_LINE), Rdr097Measures.g4a(ro1),
                                    signedRowDiff(a5, a6), signedRowDiff(b5, b6), rate));
            System.out.println(lines.getLast());
            for (double v : z1) assertTrue(Double.isFinite(v), c.name() + " V1 z finite at t " + t);
            for (double v : z2) assertTrue(Double.isFinite(v), c.name() + " V2 z finite at t " + t);
        }
        return lines;
    }

    @Test
    void whichRowWinsOnFig4() throws Exception {
        var in = LaminartStimuli.FIG4.input();
        int rows = in.rows(), cols = in.cols();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            assertEquals(in.image()[r * cols + c], in.image()[(rows - 1 - r) * cols + c], 0, "Fig 4 is symmetric top to bottom");
        }
        assertEquals(rows - 1 - LaminartStimuli.ATT_ROW, LaminartStimuli.ATT_ROW, 0, "attention centred between the rows");
        List<Case> cases = List.of(
        new Case("printed", LaminartAuditKitTest.kernels(false, false), LaminartAuditKitTest.kernels(true, false), 10000),
        new Case("flipped", flippedKernels(false), flippedKernels(true), 10000),
        new Case("symw", LaminartAuditKitTest.kernels(false, true), LaminartAuditKitTest.kernels(true, true), 40000));
        ExecutorService pool = Executors.newFixedThreadPool(cases.size());
        try {
            List<Future<List<String>>> f = new ArrayList<>();
            for (Case c : cases) f.add(pool.submit(() -> run(c)));
            var sb = new StringBuilder("# RDR-097 Gap 3 on the kit (FP32, V1+V2), Fig 4 attention 0.02, from rest, dt 0.1\n"
                                       + "# copy (FP64) printed from rest, docs/laminart/rdr-097/scores/p0-step0-printed.txt:"
                                       + " S1 0.2062 S2 0.3095 R1 0.1799 R2 0.4139 G4a -0.0150\n"
                                       + "# copy symmetrised W at t 40000 (p0-step4-unperturbed): R1 0.143953 R2 0.119109\n");
            for (var x : f) for (String l : x.get()) sb.append(l).append('\n');
            Files.createDirectories(OUT);
            Files.writeString(OUT.resolve("fig4-kit.txt"), sb.toString());
        } finally {
            pool.shutdownNow();
        }
    }
}
