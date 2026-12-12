// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.fillingin.FillingInStimuli.Display;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;

import static com.hellblazer.lamina.cortical.fillingin.FillingInCapability.HC_TOL;
import static com.hellblazer.lamina.cortical.fillingin.FillingInCapability.LP;
import static com.hellblazer.lamina.cortical.fillingin.FillingInCapability.PRINTED;

/**
 * The cost of one display through each boundary of {@link SurfaceLightness} (lamina-zlz): the default LAMINART boundary and the
 * lightness contrast, on a 96 x 96 square (seed 5000, the size of F1 and F2) and the 200 x 200 Fig 7 display (the F3 size). One
 * thread, the stage's whole {@code process} after the front end, wall clock. Not a JUnit test.
 *
 * <p>Run: {@code lab-remote -c lab-m -- bash docs/fillingin/run-cost.sh}.
 */
final class DefaultBoundaryCost {

    private DefaultBoundaryCost() {}

    public static void main(String[] args) {
        run("96 x 96 square, seed 5000", FillingInStimuli.SMALL, FillingInStimuli.square(5000));
        run("200 x 200 Fig 7", FillingInStimuli.N, FillingInStimuli.fig7());
    }

    static void run(String label, int n, Display d) {
        var fe = new LightnessFrontEnd(LP, n, n);
        long t0 = System.nanoTime();
        fe.process(d.image(), HC_TOL);
        System.out.printf("%s: front end %.2f s%n", label, (System.nanoTime() - t0) / 1e9);

        var contrast = SurfaceLightness.lightnessContrast(LP, PRINTED, n, n);
        contrast.process(fe); // warm
        int reps = 5;
        t0 = System.nanoTime();
        for (int i = 0; i < reps; i++) contrast.process(fe);
        System.out.printf("%s: lightness contrast, process %.3f s (mean of %d, warm)%n", label, (System.nanoTime() - t0) / 1e9 / reps, reps);

        var stage = new SurfaceLightness(LP, PRINTED, n, n);
        var lb = stage.laminartBoundary();
        t0 = System.nanoTime();
        stage.process(fe);
        double s = (System.nanoTime() - t0) / 1e9;
        double steps = lb.lastT() / 0.1; // engineering: dt of the circuit
        System.out.printf("%s: LAMINART default, process %.0f s, settle t %.1f (%.0f steps, %.4f s per step), converged %b, last rate %.2e%n",
                          label, s, lb.lastT(), steps, s / steps, lb.lastConverged(), lb.lastRate());
    }
}
