// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.WmEligibility;
import com.hellblazer.lamina.cortical.pathway.Precision;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/**
 * lamina-63u, the WM-eligibility round, before any learning: for each of the 205 lists, present it to the item working memory alone, read the
 * gated signal {@code x_i Z_i} (what the chunk field's bottom-up sum reads, eq 6) and compare the chunks {@link WmEligibility} names with the
 * teacher's item-set key ({@link Kg14CapabilityTeacher#setKey}). Working memory does not depend on the chunks or the weights (the circuit has no
 * chunk-to-item path), so the field's weights play no part; the census runs on the structured field. Read at the end of the presentation
 * (the step after the last pulse) and, as the other candidate, at the start of the trial.
 */
public final class Kg14CapabilityWmCensus {

    private Kg14CapabilityWmCensus() {}

    /** One list's WM read: the gated signal after {@code steps} steps of its presentation. */
    static float[] read(Kg14Circuit c, int[] list, int steps, double dt) {
        c.reset();
        Arrays.fill(c.input(), 0f);
        for (int s = 0; s < steps; s++) {
            Kg14Protocol.write(list, s, dt, c.input(), c.items(), 0, 1);
            c.step((float) dt);
        }
        float[] g = new float[c.items()];
        for (int i = 0; i < g.length; i++) {
            g[i] = c.x(i, 0) * c.z(i, 0);
        }
        return g;
    }

    static int endSteps(int[] list, double dt) {
        return Math.toIntExact(Math.round(((list.length - 1) * ((double) Kg14Params.ALPHA + Kg14Params.BETA) + Kg14Params.ALPHA) / dt));
    }

    record Census(int[] lists, int[] exact, int[] extra, int[] missing, int[] eligibleChunks, double[] minPresent, double[] maxAbsent) {}

    static Census census(Kg14Description d, float active, boolean atEnd) {
        double dt = Kg14Capability.DT;
        var c = new Kg14Circuit(d, 1, Precision.COMPENSATED, Kg14CapabilityTeacher.SELECTION, 1.0f);
        var wm = new WmEligibility(d, active);
        int[] key = Kg14CapabilityTeacher.setKey(d);
        int n = Kg14Params.MAX_LIST + 1;
        int[] lists = new int[n], exact = new int[n], extra = new int[n], missing = new int[n], elig = new int[n];
        double[] lo = new double[n], hi = new double[n];
        Arrays.fill(lo, Double.MAX_VALUE);
        for (int l = 0; l < d.chunkCount(); l++) {
            int[] list = d.orders()[l];
            float[] g = read(c, list, atEnd ? endSteps(list, dt) : 0, dt);
            wm.evaluate(g);
            int s = list.length, ex = 0, mi = 0, e = 0;
            for (int j = 0; j < d.chunkCount(); j++) {
                boolean teacher = key[j] == key[l];
                ex += wm.eligible(j) && !teacher ? 1 : 0;
                mi += !wm.eligible(j) && teacher ? 1 : 0;
                e += wm.eligible(j) ? 1 : 0;
            }
            for (int i = 0; i < g.length; i++) {
                final int item = i;
                boolean present = Arrays.stream(list).anyMatch(v -> v == item);
                if (present) {
                    lo[s] = Math.min(lo[s], g[i]);
                } else {
                    hi[s] = Math.max(hi[s], g[i]);
                }
            }
            lists[s]++;
            exact[s] += ex == 0 && mi == 0 ? 1 : 0;
            extra[s] += ex;
            missing[s] += mi;
            elig[s] += e;
        }
        return new Census(lists, exact, extra, missing, elig, lo, hi);
    }

    static String table(String title, Census c) {
        StringBuilder b = new StringBuilder(title).append('\n');
        b.append("| list size | lists | WM set equals the teacher's set | chunks WM names that the teacher does not | chunks the teacher names that WM does not | eligible chunks per list (mean; s!) | lowest x Z of a presented item | highest x Z of an absent item |\n|---|---|---|---|---|---|---|---|\n");
        int L = 0, E = 0, X = 0, M = 0;
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) {
            b.append(String.format(Locale.ROOT, "| %d | %d | %d | %d | %d | %.1f | %.6f | %.6f |%n", s, c.lists()[s], c.exact()[s], c.extra()[s], c.missing()[s], c.eligibleChunks()[s] / (double) c.lists()[s],
                                   c.minPresent()[s], c.maxAbsent()[s]));
            L += c.lists()[s];
            E += c.exact()[s];
            X += c.extra()[s];
            M += c.missing()[s];
        }
        b.append(String.format(Locale.ROOT, "| all | %d | %d | %d | %d | | | |%n", L, E, X, M));
        return b.toString();
    }

    /** {@code <out> <seed>}. */
    public static void main(String[] args) throws IOException {
        Path out = Path.of(args[0]);
        Files.createDirectories(out);
        Kg14Description d = Kg14CapabilityLearned.structured(Integer.parseInt(args[1]));
        StringBuilder b = new StringBuilder();
        b.append(table("WM read at the end of the presentation, threshold " + WmEligibility.ACTIVE + " on x Z", census(d, WmEligibility.ACTIVE, true)));
        b.append('\n').append(table("WM read at the start of the trial (nothing presented yet), threshold " + WmEligibility.ACTIVE, census(d, WmEligibility.ACTIVE, false)));
        b.append("\nthreshold sensitivity at the end of the presentation: lists (of 205) whose WM set equals the teacher's\n| threshold | lists equal | chunks extra | chunks missing |\n|---|---|---|---|\n");
        for (float th : new float[] {0f, 1e-6f, 1e-4f, WmEligibility.ACTIVE, 0.005f, 0.0057f, 0.0058f, 0.006f, 0.007f}) {
            Census c = census(d, th, true);
            b.append(String.format(Locale.ROOT, "| %s | %d | %d | %d |%n", th, Arrays.stream(c.exact()).sum(), Arrays.stream(c.extra()).sum(), Arrays.stream(c.missing()).sum()));
        }
        Files.writeString(out.resolve("census.md"), b.toString());
        System.out.print(b);
    }
}
