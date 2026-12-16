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
 * A time course of one prefix pair of the criterion (c) grid (lamina-4bx): the prefix chunk, the list chunk, the largest other chunk, their chunk gates, layer 4's
 * X and the loop's gates Z^X, sampled every .05 time unit, with the readout moved out so the field is seen in silence after the final item. Not a test and read by
 * no rule. Arguments: output directory, seed, pairs (comma separated), settle units, delays (comma separated), and optionally values of eq 6's inhibitory floor F
 * (comma separated, or - for none; the probe's field carries each in place of the trained field's, nothing else changed), and values of the gain on the signal that
 * depletes the loop's gates Z^X (the probe only; the trained field and the feed keep g_X).
 */
final class ResonantListTrace {

    private ResonantListTrace() {}

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int seed = Integer.parseInt(a[1]);
        int[] ks = Arrays.stream(a[2].split(",")).mapToInt(Integer::parseInt).toArray();
        int settle = Integer.parseInt(a[3]);
        double[] delays = Arrays.stream(a[4].split(",")).mapToDouble(Double::parseDouble).toArray();
        float[] fs = a.length > 5 && !a[5].equals("-") ? parse(a[5]) : new float[] {Float.NaN};
        float[] gs = a.length > 6 ? parse(a[6]) : new float[] {Float.NaN};
        Files.createDirectories(out);
        ListRecall r = ListRecall.standard(MotorParams.working());
        float gx = ResonantList.G_X;
        var p = ResonantListModes.prepare(seed, 6, ResonantListModes.PAIRS, r, gx, ResonantListModes.B1_STEPS, true);
        String[] names = {"G", "C1"};
        ResonantList.Options[] opts = {ResonantListModes.G, ResonantListModes.C1};
        try (var info = new PrintWriter(Files.newBufferedWriter(out.resolve("pairs.txt")))) {
            for (int k : ks) {
                int[] prefix = p.draw().prefixes()[k], list = p.draw().lists()[2 * k + 1];
                info.printf(Locale.ROOT, "seed %d pair %d prefix %s list %s final %d chunksP %s chunksL %s fate %s%n", seed, k, Arrays.toString(prefix), Arrays.toString(list),
                            p.finalItem(k), Arrays.toString(p.chunksOfP(k)), Arrays.toString(p.chunksOfL(k)), p.fates()[k]);
                for (float f : fs) for (float g : gs) {
                    String tag = (Float.isNaN(f) ? "" : "-F" + f) + (Float.isNaN(g) ? "" : "-Zg" + g);
                    for (int c = 0; c < opts.length; c++) {
                        var rl = Float.isNaN(g) ? new ResonantList(r, gx, opts[c]) : new ResonantList(r, gx, opts[c]).withGateSignalGain(g);
                        for (double d : delays) {
                            trace(out.resolve(String.format(Locale.ROOT, "s%d-p%d-%s-d%s%s.tsv", seed, k, names[c], d, tag)), rl, p, k, prefix, p.finalItem(k), d, settle, f);
                        }
                        // the whole list presented alone: what its chunk does with no prefix history beyond its own items
                        trace(out.resolve(String.format(Locale.ROOT, "s%d-p%d-%s-lone%s.tsv", seed, k, names[c], tag)), rl, p, k, list, -1, 0, settle, f);
                    }
                }
            }
        }
    }

    private static void trace(Path file, ResonantList rl, ResonantListModes.Pairs p, int k, int[] presented, int finalItem, double delay, int settle, float f) throws Exception {
        var field = p.t().frozen();
        if (!Float.isNaN(f)) {
            var g = field.params();
            field = new Kg14Description(field.items(), field.sets(), field.orders(), field.w(), new Kg14Params(g.e(), f, g.l(), g.h()));
        }
        int n = field.items(), nc = field.chunkCount(), spu = p.spu(), every = spu / 20;
        int[] cp = p.chunksOfP(k), cl = p.chunksOfL(k);
        boolean[] own = new boolean[nc];
        for (int j : cp) {
            own[j] = true;
        }
        for (int j : cl) {
            own[j] = true;
        }
        try (var w = new PrintWriter(Files.newBufferedWriter(file))) {
            var h = new StringBuilder("t\tcP\tcL\tcOther\tother\tzP\tzL");
            for (int i = 0; i < n; i++) {
                h.append("\tX").append(i);
            }
            for (int i = 0; i < n; i++) {
                h.append("\tY").append(i);
            }
            for (int i = 0; i < n; i++) {
                h.append("\tZx").append(i);
            }
            w.println(h);
            ResonantList.StepTrace t = (step, cs, zx, lower) -> {
                if (step % every != 0) {
                    return;
                }
                boolean gated = cs.length >= 2 * nc;
                int bp = best(cs, cp), bl = best(cs, cl), bo = -1;
                for (int j = 0; j < nc; j++) {
                    if (!own[j] && (bo < 0 || cs[j] > cs[bo])) {
                        bo = j;
                    }
                }
                var s = new StringBuilder(String.format(Locale.ROOT, "%.2f\t%.5f\t%.5f\t%.5f\t%d\t%.4f\t%.4f", (double) step / spu, cs[bp], cs[bl], bo < 0 ? Float.NaN : cs[bo], bo,
                                                        gated ? cs[nc + bp] : 1f, gated ? cs[nc + bl] : 1f));
                for (int i = 0; i < 2 * n; i++) {
                    s.append(String.format(Locale.ROOT, "\t%.5f", lower[i]));
                }
                for (int i = 0; i < n; i++) {
                    s.append(String.format(Locale.ROOT, "\t%.4f", zx[i]));
                }
                w.println(s);
            };
            var probe = rl.probePerformed(field, p.rows(), presented, finalItem, delay, spu, null, settle, t);
            w.printf(Locale.ROOT, "# onset step %d readout step %d performed %s%n", probe.probed().atOnset().step(), probe.probed().atReadout().step(),
                     Arrays.toString(probe.performed()));
        }
    }

    private static float[] parse(String s) {
        String[] t = s.split(",");
        float[] v = new float[t.length];
        for (int i = 0; i < t.length; i++) {
            v[i] = Float.parseFloat(t[i]);
        }
        return v;
    }

    private static int best(float[] c, int[] chunks) {
        int b = chunks[0];
        for (int j : chunks) {
            if (c[j] > c[b]) {
                b = j;
            }
        }
        return b;
    }
}
