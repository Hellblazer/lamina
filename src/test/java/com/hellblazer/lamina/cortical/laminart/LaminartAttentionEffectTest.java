// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Post hoc, after the held-out gates were read (RDR-095 close critique): what attention does in the model. Figs 4 and
 * 5 on the FP64 copy at the printed parameters, CENTRE kernels, run to convergence with the attention peak printed
 * (0.02) and with it at 0, read by the gate readout. Writes both curves and their difference to
 * docs/laminart/gates-results/attention/. Not a gate: nothing here is compared with the paper.
 */
@Tag("slow")
class LaminartAttentionEffectTest {

    static double[] converged(LaminartStimuli st, double attPeak) { return converged(st, attPeak, true); }

    /** @param withV2 false for V1 alone: eq 14's V21 term is absent */
    static double[] converged(LaminartStimuli st, double attPeak, boolean withV2) {
        var in = st.input();
        var eq = new LaminartEquations(in.rows(), in.cols(), in.image(), attPeak, LaminartStimuli.ATT_ROW,
                LaminartStimuli.ATT_COL, Bin.CENTRE, false, withV2);
        int steps = 0;
        do {
            eq.step(LaminartGateRuns.DT);
            steps++;
        } while (eq.maxDxDt > LaminartGateRuns.CONVERGED && steps < LaminartGateRuns.CAP_STEPS);
        assertTrue(eq.maxDxDt <= LaminartGateRuns.CONVERGED, st + " attention " + attPeak + " V2 " + withV2 + " converged");
        int n = in.rows() * in.cols();
        return LaminartReadout.read(st, in.rows(), in.cols(), (r, c, k) -> eq.v1.z[k * n + r * in.cols() + c]);
    }

    @ParameterizedTest
    @EnumSource(value = LaminartStimuli.class, names = {"FIG4", "FIG5"})
    void attentionOnAgainstOff(LaminartStimuli st) {
        double[] on = converged(st, st.attPeak), off = converged(st, 0);
        double[] d = new double[on.length];
        for (int i = 0; i < d.length; i++) d[i] = on[i] - off[i];
        LaminartGateRuns.write(Path.of("docs/laminart/gates-results/attention/" + st + ".txt"),
                LaminartGateRuns.line("on", on) + LaminartGateRuns.line("off", off) + LaminartGateRuns.line("on-off", d));
    }

    /**
     * Build order item 8 (lamina-dcm): the same comparison with V1 alone. Whether the Fig 4 and Fig 5 runs included V2
     * is not printed. Not a gate: nothing here is compared with the paper.
     */
    @ParameterizedTest
    @EnumSource(value = LaminartStimuli.class, names = {"FIG4", "FIG5"})
    void attentionOnAgainstOffV1Alone(LaminartStimuli st) {
        double[] on = converged(st, st.attPeak, false), off = converged(st, 0, false);
        double[] d = new double[on.length];
        for (int i = 0; i < d.length; i++) d[i] = on[i] - off[i];
        LaminartGateRuns.write(Path.of("docs/laminart/gates-results/attention/" + st + "-v1-alone.txt"),
                LaminartGateRuns.line("on", on) + LaminartGateRuns.line("off", off) + LaminartGateRuns.line("on-off", d));
    }
}
