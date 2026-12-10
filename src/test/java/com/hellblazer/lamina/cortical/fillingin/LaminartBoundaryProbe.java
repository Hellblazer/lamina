// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.fillingin.FillingInStimuli.Display;
import com.hellblazer.lamina.cortical.fillingin.FillingInStimuli.Rect;
import com.hellblazer.lamina.cortical.laminart.LaminartKitSetting;
import com.hellblazer.lamina.cortical.laminart.LaminartLattice;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;

import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

/**
 * Calibration probe of the LAMINART boundary on held-out square displays (seeds outside the scored 5000..5023):
 * {@code LaminartBoundaryProbe INPUT_GAIN THREADS SEED...}. Prints, per display, the V2 output plane F (summed over
 * orientation, before the half-lattice average) across the left and top walls, and its peak. Reads no scored seed.
 */
public final class LaminartBoundaryProbe {
    public static void main(String[] a) throws Exception {
        float gin = Float.parseFloat(a[0]);
        int threads = Integer.parseInt(a[1]);
        long[] seeds = new long[a.length - 2];
        for (int i = 0; i < seeds.length; i++) seeds[i] = Long.parseLong(a[i + 2]);
        int n = FillingInStimuli.SMALL;
        var pool = new ForkJoinPool(threads);
        List<String> out = pool.submit(() -> IntStream.range(0, seeds.length).parallel().mapToObj(k -> run(seeds[k], gin, n)).toList()).get();
        out.forEach(System.out::println);
        pool.shutdown();
    }

    static String run(long seed, float gin, int n) {
        var circ = LaminartKitSetting.circuit(LaminartKitSetting.CORE5_CG4, n, n);
        var lb = new LaminartBoundary(circ, new LaminartLattice(n, n, 2), LaminartKitSetting.gamma(LaminartKitSetting.CORE5_CG4), 1f,
                                      LaminartKitSetting.dt(), LaminartKitSetting.rateTol(), 2500f);
        var fe = new LightnessFrontEnd(FillingInCapability.LP, n, n);
        Display d = FillingInStimuli.square(seed);
        fe.process(d.image(), FillingInCapability.HC_TOL);
        float[] s = fe.retinal().clone();
        for (int i = 0; i < s.length; i++) s[i] *= gin;
        Rect sq = d.regions()[0];
        float[] y = new float[(n - 1) * (n - 1)];
        long t0 = System.nanoTime();
        lb.compute(s, y);
        float[] f = lb.outputPlane();
        StringBuilder sb = new StringBuilder();
        double peak = 0, total = 0;
        for (float v : f) { peak = Math.max(peak, v); total += v; }
        sb.append(String.format("seed %d gin %.1f rho %.3f side %d: settle t=%.1f converged=%b %.0fs; F peak %.4f, sum %.3f%n", seed, gin, d.rho()[0],
                                sq.r1() - sq.r0(), lb.lastT(), lb.lastConverged(), (System.nanoTime() - t0) / 1e9, peak, total));
        int midR = (sq.r0() + sq.r1()) / 2, midC = (sq.c0() + sq.c1()) / 2;
        sb.append("  F across left wall (row ").append(midR).append(", cols ").append(sq.c0() - 4).append("..").append(sq.c0() + 3).append("):");
        for (int c = sq.c0() - 4; c < sq.c0() + 4; c++) sb.append(String.format(" %.4f", f[midR * n + c]));
        sb.append("\n  F across top wall (col ").append(midC).append(", rows ").append(sq.r0() - 4).append("..").append(sq.r0() + 3).append("):");
        for (int r = sq.r0() - 4; r < sq.r0() + 4; r++) sb.append(String.format(" %.4f", f[r * n + midC]));
        sb.append("\n  F across right wall (row ").append(midR).append(", cols ").append(sq.c1() - 4).append("..").append(sq.c1() + 3).append("):");
        for (int c = sq.c1() - 4; c < sq.c1() + 4; c++) sb.append(String.format(" %.4f", f[midR * n + c]));
        sb.append("\n  F across bottom wall (col ").append(midC).append(", rows ").append(sq.r1() - 4).append("..").append(sq.r1() + 3).append("):");
        for (int r = sq.r1() - 4; r < sq.r1() + 4; r++) sb.append(String.format(" %.4f", f[r * n + midC]));
        // corner of the top-left: F at the four corner cells and the weakest wall link sum, gain 1
        double wc = FillingInCapability.wallClosure(y, sq, n);
        sb.append(String.format("\n  weakest crossing link, boundary sum at output gain 1: %.4f; F outside walls (max beyond 6 px of the square) ", wc));
        double stray = 0;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            if (r < sq.r0() - 6 || r >= sq.r1() + 6 || c < sq.c0() - 6 || c >= sq.c1() + 6) stray = Math.max(stray, f[r * n + c]);
            else if (r >= sq.r0() + 6 && r < sq.r1() - 6 && c >= sq.c0() + 6 && c < sq.c1() - 6) stray = Math.max(stray, f[r * n + c]);
        }
        sb.append(String.format("%.4f", stray));
        return sb.toString();
    }
}
