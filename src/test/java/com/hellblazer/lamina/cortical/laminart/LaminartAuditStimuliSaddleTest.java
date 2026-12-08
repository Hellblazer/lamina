// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Audit (docs/laminart/audit/notes-stimuli.md): is the row-symmetric end state that Phase 2 step 5 (symmetrised W,
 * Fig 4, rest) recorded as CONVERGED a stable state, or a saddle the 1e-7 rate test stopped on? Loads that committed
 * state into the same circuit and continues it, once as it is and once with V2's horizontal-plane z raised 1e-6 on row 5
 * and lowered 1e-6 on row 6 over the line, and reads R2 (largest |row 5 - row 6| of V2 z over cells 6 to 43) and the
 * largest rate every 250 time units. Growth of R2 in both copies means the symmetric state is unstable and the
 * recorded R1 = R2 = 0.000 is an artefact of where the run stopped.
 */
@Tag("slow")
class LaminartAuditStimuliSaddleTest {

    static double r2(LaminartEquations eq) {
        int n = eq.n, cols = eq.cols;
        double mx = 0;
        for (int cell = 6; cell <= 43; cell++) {
            int c5 = n + 5 * cols + cell - 1, c6 = n + 6 * cols + cell - 1;
            mx = Math.max(mx, Math.abs(eq.v2.z[c5] - eq.v2.z[c6]));
        }
        return mx;
    }

    static LaminartEquations loaded() {
        var eq = LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, .02, 0,
                                            new Options(1, false, true));
        Rdr097Record.readState(Path.of("docs/laminart/rdr-097/runs/p2-symw/FIG4.p0.02.rest.fp64-state.gz"),
                               Rdr097Record.key("p2-symw", "FIG4", .02, Start.REST), eq);
        eq.loadState(eq);
        return eq;
    }

    @Test
    void theSymmetricConvergedStateOfSymmetrisedWIsLeft() {
        var sb = new StringBuilder("t-after-load R2-unperturbed maxrate-unperturbed R2-perturbed maxrate-perturbed\n");
        var a = loaded();
        var b = loaded();
        b.addToV2Z(1, 5, 5, 42, 1e-6);
        b.addToV2Z(1, 6, 5, 42, -1e-6);
        double a0 = r2(a), b0 = r2(b);
        sb.append(String.format(Locale.ROOT, "0 %.3e - %.3e -%n", a0, b0));
        long every = Math.round(250 / (double) LaminartGateRuns.DT);
        double aEnd = a0, bEnd = b0;
        for (int block = 1; block <= 16; block++) {
            for (long s = 0; s < every; s++) {
                a.step(LaminartGateRuns.DT);
                b.step(LaminartGateRuns.DT);
            }
            aEnd = r2(a);
            bEnd = r2(b);
            sb.append(String.format(Locale.ROOT, "%d %.3e %.3e %.3e %.3e%n", block * 250, aEnd, a.maxDxDt, bEnd, b.maxDxDt));
        }
        LaminartAuditStimuliTest.write("symw-saddle.txt", sb.toString());
        // report-only bound: the test records the numbers; it fails only if neither copy moves away from symmetry
        assertTrue(aEnd > 10 * a0 || bEnd > 10 * b0, sb.toString());
    }
}
