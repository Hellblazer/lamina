// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.util.Locale;

/**
 * RDR-101 Step 4 probe (lamina-c24): the R11 support contrast under readings of RGM eq 22's index scaling (m, n) -> (sm m, sn n), h(d) unchanged,
 * with the support read over the pixels' coverage and over the footprint. {@code java -cp test-classes:classes:deps ...HScaleProbe} prints one line
 * per area, readout and reading; no circuit loop.
 */
final class HScaleProbe {
    static LaminartLattice.OrientedWeight scaled(boolean v2, double sm, double sn) {
        double[] radial = LaminartBipoleTest.radial(v2);
        int planes = 12;
        return (source, target, dr, dc) -> {
            double phi = Math.PI * target / planes + Math.PI / 2;
            double m = (dc * Math.cos(phi) + dr * Math.sin(phi)) * sm, n = (-dc * Math.sin(phi) + dr * Math.cos(phi)) * sn;
            double delta = Math.PI * (source - target) / planes, h = LaminartOrientations.radialAt(radial, Math.hypot(dr, dc));
            if (h == 0) return 0;
            double c;
            if (Math.abs(m) < 1e-9) c = Math.abs(n) < 1e-9 ? Math.pow(Math.cos(delta), 90) : 0;
            else c = Math.pow(Math.cos(delta - Math.atan(2 * n / m)), 90) * Math.exp(-11 * Math.pow(n / (m * m), 2));
            return h * c;
        };
    }
    public static void main(String[] a) {
        var G = LaminartC2bRedraw.ORIGINAL;
        double[][] sc = {{1, 1}, {0.2, 1}, {2, 10}, {0.2, 0.2}, {0.5, 1}};
        String[] nm = {"lattice cells (production)", "eq 22 long range (m/5, n)", "eq 21 short range (2m, 10n)", "isotropic (m/5, n/5)", "aspect 2 (m/2, n)"};
        for (boolean v2 : new boolean[] {true, false}) {
            for (int i = 0; i < sc.length; i++) {
                var h = scaled(v2, sc[i][0], sc[i][1]);
                var spr = Rdr101Support.measuredSpread(G);
                java.util.List<LaminartC2bRedraw.Recipe> rcs = new java.util.ArrayList<>();
                for (int q = 0; q < 36; q++) rcs.add(LaminartC2bRedraw.recipe(G, LaminartCapability.rng(2001L, q)));
                for (var ro : Rdr101Support.Readout.values()) {
                    var one = Rdr101Support.contrast(G, Rdr101SupportTest.allSigns(), h, Rdr101Support.onePlane(), false, ro);
                    var dis = Rdr101Support.contrast(G, rcs, h, spr, true, ro);
                    var nod = Rdr101Support.contrast(G, rcs, h, spr, false, ro);
                    System.out.printf(Locale.ROOT, "%s %-9s %-30s one plane (R11 signs, no dist, onePlane spread) C30/C0 %.3f C60/C0 %.3f | seed2001 36 stimuli, measured spread: with distractors C0 %.4f C30 %.4f C60 %.4f r %.3f | without r %.3f%n",
                        v2 ? "V2" : "V1", ro, nm[i], one.c30() / one.c0(), one.c60() / one.c0(), dis.c0(), dis.c30(), dis.c60(), dis.r(), nod.r());
                }
            }
        }
    }
}
