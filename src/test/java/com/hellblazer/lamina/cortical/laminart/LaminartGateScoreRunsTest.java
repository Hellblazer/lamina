// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The stationarity check {@link LaminartGateScore} makes of the runs it scores, run fast on the committed readouts at
 * the reading in force (docs/laminart/gates-results/CENTRE): every stimulus's FP64 run converged and its kit run
 * stopped at the cap with a final rate of at most {@link LaminartGateScore#KIT_RATE_MAX}. Reads only the run
 * readouts, never a gate file.
 */
class LaminartGateScoreRunsTest {

    static final Path COMMITTED = Path.of("docs", "laminart", "gates-results", "CENTRE");

    @Test
    void theCommittedRunsAreStationary() throws IOException {
        var all = LaminartStimuli.values();
        assertEquals(9, all.length, "every gated stimulus is checked");
        for (var st : all) {
            var ro = LaminartGateScore.readout(COMMITTED, st);
            assertTrue(ro.problems().isEmpty(), ro.problems().toString());
            assertTrue(ro.converged(), st + " converged");
            assertEquals(LaminartGateRuns.CAP_STEPS, ro.kitSteps(), st + " kit steps");
            assertTrue(ro.fp64T() > 0 && ro.fp64T() < LaminartGateRuns.CAP_STEPS * (double) LaminartGateRuns.DT,
                       st + " fp64 t " + ro.fp64T());
        }
    }

    @Test
    void theCheckFailsARunThatIsNotStationary() {
        var ok = new LaminartGateScore.Readout("X", new double[] {1}, new double[] {1}, 0, 100, true,
                                               LaminartGateRuns.CAP_STEPS, 0);
        assertTrue(ok.problems().isEmpty());
        var bad = new LaminartGateScore.Readout("X", new double[] {1}, new double[] {1}, 0, 10000, false, 5, 1e-3);
        assertEquals(3, bad.problems().size(), bad.problems().toString());
        var nan = new LaminartGateScore.Readout("X", new double[] {1}, new double[] {1}, 0, 100, true,
                                                LaminartGateRuns.CAP_STEPS, Double.NaN);
        assertEquals(1, nan.problems().size(), "a NaN rate is not stationary");
    }
}
