// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * The kit circuit of the LAMINART setting {@code core5-cg4} as a library object, for stages that use the circuit as a
 * part (the boundary of the filling-in stage, {@code cortical.fillingin}). The setting is the capability setting
 * {@code core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582} of docs/laminart/capability/README.md: the print with
 * five levers moved (W+ scale, complex-cell gain, lambda, V1 T+ scale, Gamma), two orientations, the kernels of
 * Raizada and Grossberg Figs 7 and 8 read at the centre of their colormap bin (RDR-095 Phase 0). Every moved lever is
 * a departure from print; the setting is engineered, not printed.
 *
 * <p>The kernel data are the eight files under {@code kernels/} of this package's resources. The test source's
 * {@code LaminartKitSetting.circuit(CORE5_CG4, rows, cols)} builds the same circuit through the capability harness; a
 * test pins that the two agree bit for bit.
 */
public final class LaminartCore5Cg4 {

    private LaminartCore5Cg4() {}

    /** The setting's levers over {@link LaminartCircuit.Options#PRINT}. */
    public static final LaminartCircuit.Options OPTIONS = LaminartCircuit.Options.PRINT
            .withWPlusScale(0.5254f) // engineering: core5-cg4, wp
            .withCGain(4f) // engineering: core5-cg4, cg
            .withLambda(0.9897f) // engineering: core5-cg4, lam
            .withTPlusV1Scale(0.7801f) // engineering: core5-cg4, tp1
            .withGamma(0.2582f); // engineering: core5-cg4, gam

    /** The output threshold Gamma of F, the circuit's own. */
    public static final float GAMMA = OPTIONS.gamma();

    /** The time step of the capability runs (RDR-095 Phase 0 Step 3, set by the stiffness rule). */
    public static final float DT = 0.1f; // engineering: the capability runs' dt

    /** The stop rule of the capability runs: largest per-step |dz/dt|. */
    public static final float RATE_TOL = 1e-5f; // engineering: LaminartCapabilityKit.RATE_TOL

    private static final int ORIENTATIONS = LaminartOrientations.PRINT_ORIENTATIONS;

    /** The kit circuit (V1 and V2, batch 1, two orientations) on a {@code rows x cols} lattice. */
    public static LaminartCircuit circuit(int rows, int cols) {
        return new LaminartCircuit(new LaminartLattice(rows, cols, ORIENTATIONS), 1, kernels("h-v1"), kernels("h-v2"), OPTIONS, null);
    }

    /** One area's kernels: W+ and W- from the r1-k1 and r2-k1 files (the other two by 90 degrees), H from the area's two files. */
    static LaminartKernels kernels(String h) {
        Kernel[][] wp = wSet("w-plus"), wm = wSet("w-minus");
        Kernel[] hk = {Kernel.read(h + "-r1-k1"), Kernel.read(h + "-r2-k2")};
        return new LaminartKernels(wp[0][0].n / 2, (r, k, dr, dc) -> wp[r][k].at(dr, dc), // engineering: the radius is half the kernel's side
                                   (r, k, dr, dc) -> wm[r][k].at(dr, dc), hk[0].n / 2, // engineering: the radius is half the kernel's side
                                   (r, k, dr, dc) -> hk[k].at(dr, dc));
    }

    private static Kernel[][] wSet(String base) {
        Kernel r1k1 = Kernel.read(base + "-r1-k1"), r2k1 = Kernel.read(base + "-r2-k1");
        Kernel[][] out = new Kernel[ORIENTATIONS][ORIENTATIONS];
        out[0][0] = r1k1;
        out[1][0] = r2k1;
        out[1][1] = r1k1.rot90();
        out[0][1] = r2k1.rot90();
        return out;
    }

    /** A square kernel, row-major; element (a, b) weights the source at (row + a - n/2, col + b - n/2). */
    private static final class Kernel {
        final int n;
        final double[] w;

        Kernel(int n, double[] w) {
            this.n = n;
            this.w = w;
        }

        double at(int dr, int dc) {
            int c = n / 2, a = dr + c, b = dc + c; // engineering: the kernel's centre cell
            return a < 0 || b < 0 || a >= n || b >= n ? 0 : w[a * n + b];
        }

        /** Rotated 90 degrees counterclockwise (the Fig 7 caption's horizontal kernels). */
        Kernel rot90() {
            double[] out = new double[n * n];
            for (int a = 0; a < n; a++) {
                for (int b = 0; b < n; b++) out[(n - 1 - b) * n + a] = w[a * n + b];
            }
            return new Kernel(n, out);
        }

        /**
         * A kernel file: {@code cmin}, {@code cmax}, {@code size} and one gray(64) index per entry. Entry 0 is 0 (outside
         * the support); entry i is {@code cmin + (i + 0.5) d} with {@code d = (cmax - cmin) / 64}, the bin centre.
         */
        static Kernel read(String name) {
            var in = LaminartCore5Cg4.class.getResourceAsStream("kernels/" + name + ".txt");
            if (in == null) throw new IllegalArgumentException("missing resource kernels/" + name + ".txt");
            double cmin = Double.NaN, cmax = Double.NaN;
            int n = -1;
            var idx = new ArrayList<Integer>();
            try (var r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                for (String line; (line = r.readLine()) != null; ) {
                    if (line.isBlank() || line.startsWith("#")) continue;
                    var f = line.trim().split("\\s+");
                    switch (f[0]) {
                        case "cmin" -> cmin = Double.parseDouble(f[1]);
                        case "cmax" -> cmax = Double.parseDouble(f[1]);
                        case "size" -> n = Integer.parseInt(f[1]);
                        default -> {
                            for (var t : f) idx.add(Integer.parseInt(t));
                        }
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            if (idx.size() != n * n) throw new IllegalStateException(name + ": " + idx.size() + " values for size " + n);
            double d = (cmax - cmin) / 64; // engineering: the gray(64) colormap has 64 bins
            double[] w = new double[n * n];
            for (int k = 0; k < w.length; k++) {
                int i = idx.get(k);
                w[k] = i == 0 ? 0 : cmin + d * (i + .5); // engineering: the bin centre
            }
            return new Kernel(n, w);
        }
    }
}
