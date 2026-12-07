// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

/**
 * RDR-095 Phase 0 Step 3 measurement (ART-q1c2.2.3): stiffness per population, dt-halving agreement and the FP32
 * bound, per gated stimulus, by the rules pre-registered in T2 dyad_rdr/095-phase0. Writes one result file per
 * stimulus under target/laminart-phase0/ as it goes. A measurement, not a gate: it asserts nothing about the values.
 *
 * <p>Run: {@code ./mvnw -q test -Dtest=LaminartPhase0Probe -Dsurefire.excludedGroups=none} (through lab-remote).
 * {@code -Dlaminart.dt} fixes the dt to measure at (default: the halving ladder from 0.4); {@code -Dlaminart.only=NAME}
 * runs one stimulus.
 */
@Tag("slow")
class LaminartPhase0Probe {

    static final double CONVERGED = 1e-7, T_CAP = Double.parseDouble(System.getProperty("laminart.cap", "2000")), LAMBDA_DT_PASS = .5, RATE_DT_PASS = 1.5, HALVING_PASS = 1e-4;
    static final Path OUT = Path.of("target", "laminart-phase0");

    record Run(double dt, double t, boolean converged, boolean finite, double residual, double[] lambdaDt, double[] rateDt, double[] state, long ms) {}

    static Run run(LaminartStimuli st, double dt, boolean fp32) { return run(st, dt, fp32, false); }

    static boolean stableSoFar(LaminartEquations eq) {
        for (int p = 0; p < 4; p++) if (eq.maxLambdaDt[p] > LAMBDA_DT_PASS || eq.maxRateDt[p] > RATE_DT_PASS) return false;
        return true;
    }

    static Run run(LaminartStimuli st, double dt, boolean fp32, boolean abortUnstable) {
        long t0 = System.nanoTime();
        var eq = st.build(Bin.CENTRE, fp32);
        boolean converged = false, finite = true;
        boolean trace = Boolean.getBoolean("laminart.trace") && !fp32;
        double nextTrace = 0;
        while (eq.t < T_CAP) {
            eq.step(dt);
            if (trace && eq.t >= nextTrace) {
                write(st, String.format(Locale.ROOT, "trace dt %.4f t %.1f maxDxDt %.3e %s", dt, eq.t, eq.maxDxDt, eq.worst()));
                nextTrace += Double.parseDouble(System.getProperty("laminart.traceEvery", "100"));
            }
            if (Double.isNaN(eq.maxDxDt) || Double.isInfinite(eq.maxDxDt)) { finite = false; break; }
            if (eq.maxDxDt <= CONVERGED) { converged = true; break; }
            if (abortUnstable && !stableSoFar(eq)) break;
        }
        return new Run(dt, eq.t, converged, finite, eq.maxDxDt, eq.maxLambdaDt.clone(), eq.maxRateDt.clone(), eq.state(),
                       (System.nanoTime() - t0) / 1_000_000);
    }

    static boolean stable(Run r) {
        if (!r.finite) return false;
        for (int p = 0; p < 4; p++) if (r.lambdaDt[p] > LAMBDA_DT_PASS || r.rateDt[p] > RATE_DT_PASS) return false;
        return true;
    }

    static double maxDiff(double[] a, double[] b) {
        double m = 0;
        for (int i = 0; i < a.length; i++) m = Math.max(m, Math.abs(a[i] - b[i]));
        return m;
    }

    static void write(LaminartStimuli st, String line) {
        try {
            Files.createDirectories(OUT);
            Files.writeString(OUT.resolve(st.name() + ".txt"), line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    static String fmt(Run r) {
        return String.format(Locale.ROOT, "dt %.5f t %.2f converged %s finite %s residual %.3e lambdaDt[v m z s] %.4g %.4g %.4g %.4g rateDt %.4g %.4g %.4g %.4g ms %d",
                             r.dt, r.t, r.converged, r.finite, r.residual, r.lambdaDt[0], r.lambdaDt[1], r.lambdaDt[2], r.lambdaDt[3],
                             r.rateDt[0], r.rateDt[1], r.rateDt[2], r.rateDt[3], r.ms);
    }

    @ParameterizedTest
    @EnumSource(LaminartStimuli.class)
    void measure(LaminartStimuli st) {
        String only = System.getProperty("laminart.only");
        org.junit.jupiter.api.Assumptions.assumeTrue(only == null || only.equals(st.name()));
        String fixed = System.getProperty("laminart.dt");
        double dt = fixed != null ? Double.parseDouble(fixed) : .4;
        Run r;
        while (true) {
            r = run(st, dt, false, fixed == null);
            write(st, "fp64 " + fmt(r));
            if (stable(r) || fixed != null || dt < 1e-4) break;
            dt /= 2;
        }
        var half = run(st, dt / 2, false);
        write(st, "fp64-half " + fmt(half));
        write(st, String.format(Locale.ROOT, "halving dt %.5f maxdiff %.3g pass %s", dt, maxDiff(r.state, half.state),
                                stable(r) && r.converged && half.converged && maxDiff(r.state, half.state) <= HALVING_PASS));
        var f32 = run(st, dt, true);
        write(st, "fp32 " + fmt(f32));
        write(st, String.format(Locale.ROOT, "fp32 dt %.5f maxdiff %.3g", dt, maxDiff(r.state, f32.state)));
    }
}
