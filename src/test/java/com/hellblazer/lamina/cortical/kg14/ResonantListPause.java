// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/**
 * One learned list presented alone, then silence for a pause, then the motor side's volition: what is performed, and layer 4's X over the pause, with the loop
 * open or closed (lamina-4bx). Not a test and read by no rule. Arguments: output directory, seed, pair (its longer list is presented), condition (OPEN, C1 or G),
 * pauses in time units (comma separated).
 */
final class ResonantListPause {

    private ResonantListPause() {}

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int seed = Integer.parseInt(a[1]), k = Integer.parseInt(a[2]);
        String cond = a[3];
        int[] pauses = Arrays.stream(a[4].split(",")).mapToInt(Integer::parseInt).toArray();
        Files.createDirectories(out);
        ListRecall r = ListRecall.standard(MotorParams.working());
        float gx = ResonantList.G_X;
        var p = ResonantListModes.prepare(seed, 6, ResonantListModes.PAIRS, r, gx, ResonantListModes.B1_STEPS, true);
        ResonantList.Options o = switch (cond) {
            case "OPEN" -> ResonantList.Options.OPEN;
            case "C1" -> ResonantListModes.C1;
            case "G" -> ResonantListModes.G;
            default -> throw new IllegalArgumentException(cond);
        };
        var rl = new ResonantList(r, gx, o);
        var field = p.t().frozen();
        int[] list = p.draw().lists()[2 * k + 1], cl = p.chunksOfL(k);
        int n = field.items(), nc = field.chunkCount(), spu = p.spu(), every = spu / 2;
        try (var sum = new PrintWriter(Files.newBufferedWriter(out.resolve(String.format(Locale.ROOT, "s%d-p%d-%s.txt", seed, k, cond))))) {
            sum.printf(Locale.ROOT, "seed %d pair %d list %s chunksL %s cond %s%n", seed, k, Arrays.toString(list), Arrays.toString(cl), cond);
            for (int pause : pauses) {
                long[] readout = new long[1];
                try (var w = new PrintWriter(Files.newBufferedWriter(out.resolve(String.format(Locale.ROOT, "s%d-p%d-%s-pause%d.tsv", seed, k, cond, pause))))) {
                    var h = new StringBuilder("t\tcL\tzL");
                    for (int i = 0; i < n; i++) {
                        h.append("\tX").append(i);
                    }
                    for (int i = 0; i < n; i++) {
                        h.append("\tY").append(i);
                    }
                    w.println(h);
                    ResonantList.StepTrace t = (step, cs, zx, lower) -> {
                        if (step % every != 0) {
                            return;
                        }
                        int bl = cl[0];
                        for (int j : cl) {
                            if (cs[j] > cs[bl]) {
                                bl = j;
                            }
                        }
                        var s = new StringBuilder(String.format(Locale.ROOT, "%.1f\t%.5f\t%.4f", (double) step / spu, cs[bl], cs.length >= 2 * nc ? cs[nc + bl] : 1f));
                        for (int i = 0; i < 2 * n; i++) {
                            s.append(String.format(Locale.ROOT, "\t%.5f", lower[i]));
                        }
                        w.println(s);
                    };
                    var probe = rl.probePerformed(field, p.rows(), list, -1, 0, spu, null, pause, t);
                    readout[0] = probe.probed().atReadout().step();
                    String line = String.format(Locale.ROOT, "pause %d readout t %.1f chunk at readout %d performed %s", pause, (double) readout[0] / spu,
                                                probe.probed().atReadout().chunk(), Arrays.toString(probe.performed()));
                    w.println("# " + line);
                    sum.println(line);
                    sum.flush();
                }
            }
        }
    }
}
