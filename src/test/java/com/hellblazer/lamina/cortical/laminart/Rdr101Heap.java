// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit.Kit;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Locale;

/**
 * The heap of one K = 12 circuit of the calibration harness, by lattice (lamina-82r.22): used heap after a full GC with the kit
 * held minus before it was built (the settled kit's retained size), the thread's allocation over the constructor (transient), the
 * largest used heap seen while it was built, ms per step, and the retained size of the same kit after a settle's steps and with
 * two {@code KitStepper} copies held (an eigenvalue round's circuits). {@code Rdr101CalibrationBudget} takes its per-cell figures from this.
 *
 * <p>Run: {@code java -Xmx12g -cp <test classpath> com.hellblazer.lamina.cortical.laminart.Rdr101Heap [ROWSxCOLS ...]}
 */
final class Rdr101Heap {
    private Rdr101Heap() {}

    static long used() {
        for (int i = 0; i < 3; i++) System.gc();
        var rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    public static void main(String[] args) throws Exception {
        String[] geos = args.length == 0 ? new String[] {"12x52", "40x96"} : args;
        var st = LaminartCapability.parse("core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=12,am=2.5");
        var tmx = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        for (String g : geos) {
            String[] rc = g.split("x");
            int rows = Integer.parseInt(rc[0]), cols = Integer.parseInt(rc[1]);
            var scene = new Scene.Raster(rows, cols, lineImage(rows, cols));
            long before = used();
            long a0 = tmx.getThreadAllocatedBytes(Thread.currentThread().threadId());
            var peak = new long[1];
            var sampler = new Thread(() -> {
                var rt = Runtime.getRuntime();
                while (!Thread.currentThread().isInterrupted()) {
                    peak[0] = Math.max(peak[0], rt.totalMemory() - rt.freeMemory());
                    try { Thread.sleep(20); } catch (InterruptedException e) { return; }
                }
            });
            sampler.setDaemon(true);
            sampler.start();
            long t0 = System.nanoTime();
            Kit kit = new Kit(st, scene, 0, 0, 0);
            double buildS = (System.nanoTime() - t0) / 1e9;
            long alloc = tmx.getThreadAllocatedBytes(Thread.currentThread().threadId()) - a0;
            sampler.interrupt();
            long retained = used() - before;
            float dt = (float) LaminartGateRuns.DT;
            t0 = System.nanoTime();
            int steps = 60;
            for (int i = 0; i < steps; i++) kit.circ.step(dt);
            double ms = (System.nanoTime() - t0) / 1e6 / steps;
            long afterSteps = used() - before;
            System.out.printf(Locale.ROOT, "K=12 %s (%d cells): retained %.0f MB, constructor allocated %.0f MB in %.1f s, used heap peak during build %.0f MB over the start, %.1f ms/step, after %d steps %.0f MB%n",
                              g, rows * cols, retained / 1e6, alloc / 1e6, buildS, (peak[0] - before) / 1e6, ms, steps, afterSteps / 1e6);
            var copies = new ArrayList<Object>();
            try {
                copies.add(Rdr101Calibration.stepper(st, scene, kit, false).copy());
                copies.add(Rdr101Calibration.stepper(st, scene, kit, false).copy());
                System.out.printf(Locale.ROOT, "  kit + 2 copies %.0f MB%n", (used() - before) / 1e6);
            } catch (OutOfMemoryError e) {
                copies.clear();
                System.out.printf(Locale.ROOT, "  kit + copies: OutOfMemoryError after %d copies%n", copies.size());
            }
            kit = null;
            copies.clear();
        }
    }

    private static double[] lineImage(int rows, int cols) {
        double[] im = new double[rows * cols];
        int r0 = rows <= 12 ? 5 : rows / 2;
        for (int r = r0; r <= r0 + 1; r++) for (int c = 8; c < cols - 8; c++) im[r * cols + c] = .2;
        return im;
    }
}
