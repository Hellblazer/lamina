// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.Kit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * lamina-82r.21 diagnostic, declared after the K = 2 reference showed speckle starts s0, s1 and s2 on the line scene ending at
 * maxDev 0.00146, 0.00189 and 0.00155, past the 1e-3 bar, at the convergence stop (largest |dz|/dt at most 1e-5). Each of these starts
 * and the state settled from rest are driven on past their stop, with no convergence test, to t = 5000, and the largest |z - z_rest|
 * over both areas is written at the original stop and at every multiple of 250 after it, two ways: against the rest state at its own
 * original stop (what the reference records) and against the rest state driven to the same t. Below 1e-3 by 5000 means the misses
 * are early convergence stops. A flat value is FP32 stagnation, not a second end state: s0's flat 3.89e-4 against the rest state driven to the
 * same t is a state whose every true rate points back to rest and whose increments are at most half an ulp. K = 2 only (a K = 12 settle restarts its warm-up on every
 * drive call). Nothing here changes a calibration number; the output is {@code Rdr101K2LineLongRun SETTING OUTFILE}.
 */
final class Rdr101K2LineLongRun {

    private Rdr101K2LineLongRun() {}

    static final double END = 5000, STEP = 250;

    /** A kit that is driven on, with the time it has reached. */
    private static final class Run {
        final Kit kit;
        double t;
        boolean fixed;

        Run(Kit kit, double t) { this.kit = kit; this.t = t; }

        /** Drives on to {@code to} (time units) without a convergence test; an exactly fixed state stays where it is. */
        void to(double to) {
            if (to <= t) return;
            var r = LaminartCapabilityKit.drive(kit, to - t, 0, null);
            if (r.diverged()) throw new IllegalStateException("diverged before t = " + to);
            fixed |= r.converged();
            t = fixed ? to : t + r.t();
        }
    }

    static double maxDev(Snap a, Snap b) {
        double d = 0;
        for (int i = 0; i < a.v1().length; i++) d = Math.max(d, Math.max(Math.abs(a.v1()[i] - b.v1()[i]), Math.abs(a.v2()[i] - b.v2()[i])));
        return d;
    }

    static List<String> run(String spec) {
        var cfg = Rdr101Calibration.Config.DEFAULT;
        var st = LaminartCapability.parse(spec);
        if (st.orientations() != 2) throw new IllegalArgumentException("K = 2 only");
        var scene = Rdr101Calibration.lineScene(cfg);
        var out = new ArrayList<String>();
        out.add(String.format(Locale.ROOT, "# rdr101-k2-line-longrun setting=%s scene=line cfg=%s end=%s step=%s", spec, cfg.text(), END, STEP));
        var rd = LaminartCapabilityKit.drive(new Kit(st, scene, 0, 0, 0), cfg.capT(), LaminartCapabilityKit.RATE_TOL, null);
        var rest = new Run(rd.kit(), rd.t());
        Snap restOrig = rest.kit.snap();
        out.add(String.format(Locale.ROOT, "REST stop t=%.9g converged=%b", rd.t(), rd.converged()));
        // the rest state driven on, kept at every checkpoint
        var restAt = new java.util.TreeMap<Double, Snap>();
        for (double c = STEP; c <= END; c += STEP) {
            if (c <= rest.t) continue;
            rest.to(c);
            restAt.put(c, rest.kit.snap());
        }
        for (var start : List.of(Rdr101Calibration.speckle(0), Rdr101Calibration.speckle(1), Rdr101Calibration.speckle(2), Rdr101Calibration.speckle(3))) {
            var r0 = LaminartCapabilityKit.drive(Rdr101Calibration.startKit(st, scene, start), cfg.capT(), LaminartCapabilityKit.RATE_TOL, null);
            var run = new Run(r0.kit(), r0.t());
            out.add(String.format(Locale.ROOT, "START %s stop t=%.9g converged=%b maxDevRestOrig=%.9g", start.id(), r0.t(), r0.converged(), maxDev(run.kit.snap(), restOrig)));
            for (double c = STEP; c <= END; c += STEP) {
                if (c <= run.t) continue;
                run.to(c);
                var z = run.kit.snap();
                out.add(String.format(Locale.ROOT, "START %s t=%.1f maxDevRestOrig=%.9g maxDevRestSameT=%.9g fixed=%b", start.id(), c, maxDev(z, restOrig),
                                      maxDev(z, restAt.getOrDefault(c, restOrig)), run.fixed));
            }
        }
        out.add("DONE");
        return out;
    }

    public static void main(String[] args) throws IOException {
        Rdr101Calibration.requireRateCheck(Boolean.getBoolean(Rdr101Calibration.RATE_CHECK));
        var lines = run(args[0]);
        Files.write(Path.of(args[1]), lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        lines.forEach(System.out::println);
    }
}
