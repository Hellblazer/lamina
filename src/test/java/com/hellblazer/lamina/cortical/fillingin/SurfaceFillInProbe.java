// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.cortical.lightness.LightnessParams;

/**
 * How far the conjugate gradient of {@link SurfaceFillIn} has to go (docs/fillingin/README.md, D2): for display after display it solves
 * {@code (I + L) z = M} with the stage's own gate at several relative tolerances, and reports the iterations and the largest difference
 * from a double-precision conjugate gradient solve to 1e-13, in units of the largest activity. At 1e-6, the first tolerance, the float
 * residual never gets there and the solve runs to the cap. Run: {@code java -cp target/classes:target/test-classes
 * com.hellblazer.lamina.cortical.fillingin.SurfaceFillInProbe > docs/fillingin/cg-solver-probe.txt} (the boundary is the lightness
 * contrast; a minute or two).
 */
public final class SurfaceFillInProbe {

    private static final float[] TOLERANCES = {1e-6f, 1e-5f, 3e-5f, 1e-4f, 3e-4f, 1e-3f};

    public static void main(String[] args) {
        LightnessParams lp = LightnessParams.paper();
        System.out.printf("cap %d, production tolerance %.0e; columns: tolerance, iterations, max|z - z*| / max|z*| against a double solve%n",
                          SurfaceFillIn.MAX_ITERATIONS, SurfaceFillIn.TOLERANCE);
        record Shown(String name, FillingInStimuli.Display d) {}
        var shown = new java.util.ArrayList<Shown>();
        for (long seed : new long[] {5000, 5006, 5016}) shown.add(new Shown("square " + seed + " (96 x 96)", FillingInStimuli.square(seed)));
        shown.add(new Shown("fig7 (200 x 200)", FillingInStimuli.fig7()));
        shown.add(new Shown("articulation10 seed 3004 (200 x 200)", FillingInStimuli.articulation10(3004)));
        for (Shown sh : shown) {
            int n = (int) Math.sqrt(sh.d().image().length);
            var fe = new LightnessFrontEnd(lp, n, n);
            fe.process(sh.d().image(), 1e-4f);
            var stage = SurfaceLightness.lightnessContrast(lp, FillingInParams.printed(), n, n);
            stage.process(fe);
            float[] m = fe.pooled();
            double[] ref = SurfaceFillInTest.doubleSolve(stage.gate(), m, n);
            double max = 0;
            for (double v : ref) max = Math.max(max, Math.abs(v));
            System.out.println(sh.name());
            for (float tol : TOLERANCES) {
                var cells = new SurfaceFillIn(stage.gate(), tol);
                cells.load(m);
                cells.reset();
                int it = cells.equilibrium();
                double err = 0;
                for (int k = 0; k < ref.length; k++) err = Math.max(err, Math.abs(cells.activity()[k] - ref[k]));
                System.out.printf("  tolerance %.0e: %4d iterations%s, error %.2e%n", tol, it, it == SurfaceFillIn.MAX_ITERATIONS ? " (the cap)" : "", err / max);
            }
        }
    }

    private SurfaceFillInProbe() {}
}
