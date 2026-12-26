// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.LongStream;

/**
 * The black-frame insulation measure of {@link LightnessCapability} on refined grids (lamina-tj7.13). A refinement by r
 * repeats each pixel r x r times, multiplies every radius and width by r and divides the horizontal-cell coupling by r
 * squared. The question and expectation are in docs/lightness/black-frame/expectation.md. Arguments: the output file, r,
 * the seeds (first-last or a comma list), threads.
 */
final class BlackFrameGrid {

    private BlackFrameGrid() { }

    static LightnessParams refined(LightnessParams p, int r) {
        return new LightnessParams(p.bz(), p.ci(), p.ciBar(), p.bh(), p.bs(), p.aH(), p.bH(), p.betaP(), p.lambdaP(), p.epsH() * r,
                                   p.alphaS() * r, p.alphaM() * r, p.epsES() * r, p.epsEM() * r, p.a(), p.b(), p.d(), p.wE(), p.wS(),
                                   p.wM(), p.wL(), p.biasS(), p.biasM(), p.bA(), p.cA(), p.tauPsi(), p.bPsi(), p.phi(), p.tPsi(),
                                   p.white(), p.zetaA() * r, p.epsA() * r, p.wA());
    }

    /** Divide the permeability table, the one place A7 enters the solve, by r squared. The class has no such setting. */
    private static void scaleCoupling(HorizontalCellNetwork network, int r) throws ReflectiveOperationException {
        var field = HorizontalCellNetwork.class.getDeclaredField("table");
        field.setAccessible(true);
        float[] table = (float[]) field.get(network);
        for (int i = 0; i < table.length; i++) table[i] /= r * r;
    }

    /** The black patch over white for one display, and the solver's steps and residual. */
    private static double[] patch(LightnessFrontEnd fe, LightnessStimuli.Display d, int r) {
        int n = LightnessStimuli.N, m = n * r;
        float[] image = new float[m * m];
        for (int i = 0; i < m; i++) for (int j = 0; j < m; j++) image[i * m + j] = d.image()[(i / r) * n + j / r];
        int steps = fe.process(image, LightnessCapability.HC_TOL);
        var q = d.regions()[0].interior();
        double sum = 0;
        for (int i = q.r0() * r; i < q.r1() * r; i++) for (int j = q.c0() * r; j < q.c1() * r; j++) sum += fe.lightness()[i * m + j];
        return new double[] {sum / ((q.r1() - q.r0()) * (q.c1() - q.c0()) * r * r) / fe.params().white(), steps, fe.horizontal().lastResidual()};
    }

    public static void main(String[] args) throws Exception {
        int r = Integer.parseInt(args[1]), threads = Integer.parseInt(args[3]);
        String[] range = args[2].split("-");
        long[] seeds = range.length == 2 ? LongStream.rangeClosed(Long.parseLong(range[0]), Long.parseLong(range[1])).toArray()
                                         : Arrays.stream(args[2].split(",")).mapToLong(Long::parseLong).toArray();
        List<String> out = new ArrayList<>();
        out.add("r\tseed\tnone\tblack\tchange\tsteps_none\tsteps_black\tworst_residual\tseconds");
        try (var pool = Executors.newFixedThreadPool(threads)) {
            var engines = new ThreadLocal<LightnessFrontEnd>();
            List<Future<String>> rows = new ArrayList<>();
            for (long seed : seeds) {
                rows.add(pool.submit(() -> {
                    var fe = engines.get();
                    if (fe == null) {
                        int m = LightnessStimuli.N * r;
                        fe = new LightnessFrontEnd(refined(LightnessParams.paper(), r), m, m);
                        scaleCoupling(fe.horizontal(), r);
                        engines.set(fe);
                    }
                    long t0 = System.nanoTime();
                    double[] none = patch(fe, LightnessStimuli.insulated(seed, 0f), r);
                    double[] black = patch(fe, LightnessStimuli.insulated(seed, LightnessStimuli.BLACK), r);
                    return String.format(Locale.ROOT, "%d\t%d\t%.6f\t%.6f\t%.6f\t%.0f\t%.0f\t%.2e\t%.1f", r, seed, none[0], black[0],
                                         Math.abs(black[0] - none[0]) / none[0], none[1], black[1], Math.max(none[2], black[2]),
                                         (System.nanoTime() - t0) / 1e9);
                }));
            }
            for (var row : rows) {
                out.add(row.get());
                Files.write(Path.of(args[0]), out); // after each display, so a stopped run keeps what it has
            }
        }
    }
}
