// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Suppression diagnostic outside the verdict (lamina-uii.1.5.7): why the list chunk L does not take over under G after the final item. On the screen-passed
 * calibration pairs, under G and NORB at delay 0, it records eq 6's terms on L's best chunk at every step from 5 units before the final item's onset to 60 after,
 * in silence (the readout moved to the horizon, the motor phase not run). Eq 6: 4 dc/dt = -A c + (1 - c)(R B BU + R D |J| f(c) z) - (c + F)(E L FF + E H M).
 * The terms are read from the field's own sums of the state each step read, and every step checks that they reproduce the step's change in c.
 * Predictions and their reading: docs/list-resonance/suppress_rule.py. Arguments: output directory, threads.
 */
final class ResonantListSuppress {

    static final int HORIZON = 60;             // engineering: units of silence after the final item's onset
    static final int BEFORE = 5;               // engineering: units recorded before the onset
    static final double SAMPLE = .25;          // engineering: sampling of the written time course
    static final String[] CONDS = {"G", "NORB"};

    private ResonantListSuppress() {}

    private static final class Horizon extends RuntimeException {
        Horizon() { super(null, null, false, false); }
    }

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int threads = Integer.parseInt(a[1]);
        Files.createDirectories(out);
        ListRecall r = ListRecall.standard(MotorParams.working());
        float gx = ResonantList.G_X;
        var pool = Executors.newFixedThreadPool(threads);
        List<Future<List<String[]>>> fs = new ArrayList<>();
        for (int seed : ResonantListModes.CALIBRATION_SEEDS) {
            fs.add(pool.submit(() -> seedRows(seed, r, gx)));
        }
        try (var sum = new PrintWriter(Files.newBufferedWriter(out.resolve("probes.tsv")));
             var tc = new PrintWriter(Files.newBufferedWriter(out.resolve("terms.tsv")))) {
            sum.println("seed\tpair\tfate\tcond\tonsetLeader\tmaxRateError\tmaxRate\tsteps");
            tc.println("seed\tpair\tcond\tt\tjL\tcL\tcP\tcO\tBU\tFF\tM\tzL\texc\tinh\tpass\txL\tZL\txOut");
            for (var f : fs) {
                for (String[] row : f.get()) {
                    (row[0].equals("T") ? tc : sum).println(row[1]);
                }
            }
        } finally {
            pool.shutdown();
        }
        System.out.println("done " + out);
    }

    static List<String[]> seedRows(int seed, ListRecall r, float gx) {
        var p = ResonantListModes.prepare(seed, 6, ResonantListModes.PAIRS, r, gx, ResonantListModes.B1_STEPS, true);
        var arms = ResonantListModes.conditions(r, gx);
        List<String[]> rows = new ArrayList<>();
        for (int k = 0; k < p.fates().length; k++) {
            var fate = p.fates()[k];
            if (fate != ResonantListStudy.Fate.PASSED) {
                rows.add(new String[] {"S", String.format(Locale.ROOT, "%d\t%d\t%s\t-\t-\t-\t-\t-", seed, k, fate)});
                continue;
            }
            for (String cond : CONDS) {
                rows.addAll(probe(arms[Arrays.asList(ResonantListStrict.CONDS).indexOf(cond)], p, k, cond, seed));
            }
        }
        return rows;
    }

    static List<String[]> probe(ResonantList arm, ResonantListModes.Pairs p, int k, String cond, int seed) {
        var field = p.t().frozen();
        var g = field.params();
        int n = field.items(), nc = field.chunkCount(), spu = p.spu();
        int[] cp = p.chunksOfP(k), cl = p.chunksOfL(k), list = p.draw().lists()[2 * k + 1];
        boolean[] inP = new boolean[nc], inL = new boolean[nc], itemL = new boolean[n];
        for (int j : cp) inP[j] = true;
        for (int j : cl) inL[j] = true;
        for (int i : list) itemL[i] = true;
        long protocolSteps = new com.hellblazer.lamina.cortical.listparse.ListParseProtocol(p.draw().prefixes()[k], com.hellblazer.lamina.cortical.listparse.ListParseProtocol.AMPLITUDE,
                                                                                            com.hellblazer.lamina.cortical.listparse.ListParseProtocol.DURATION,
                                                                                            com.hellblazer.lamina.cortical.listparse.ListParseProtocol.IOI, spu).steps();
        long onset = protocolSteps, start = onset - (long) BEFORE * spu, horizon = onset + (long) HORIZON * spu, every = Math.round(SAMPLE * spu);
        double dt = 1.0 / spu;
        var acc = new Object() {
            float[] prev = null;
            double maxErr, maxRate;
            long steps;
            char onsetLeader = '?';
        };
        List<String[]> rows = new ArrayList<>();
        String key = String.format(Locale.ROOT, "%d\t%d\t%s", seed, k, cond);
        ResonantList.StepTrace t = new ResonantList.StepTrace() {
            @Override
            public void at(long step, float[] chunkState, float[] zx, float[] lower) {
                throw new IllegalStateException("the field overload is the one called");
            }

            @Override
            public void at(long step, Kg14Circuit kg, float[] zx, float[] lower) {
                float[] cs = new float[nc];
                for (int j = 0; j < nc; j++) cs[j] = kg.c(j, 0);
                if (step > start && acc.prev != null) {
                    // eq 6 on every chunk of L's set, from the state the step read: the sums are the field's, c and z the previous step's
                    for (int j : cl) {
                        double c = acc.prev[j], rate = rate(kg, field, g, j, c, acc.prev[nc + j]);
                        double err = Math.abs((cs[j] - c) / dt - rate);
                        acc.maxErr = Math.max(acc.maxErr, err);
                        acc.maxRate = Math.max(acc.maxRate, Math.abs(rate));
                    }
                    acc.steps++;
                }
                if (step >= start) {
                    float[] keep = new float[2 * nc];
                    System.arraycopy(cs, 0, keep, 0, nc);
                    for (int j = 0; j < nc; j++) keep[nc + j] = kg.chunkGate(j, 0);
                    acc.prev = keep;
                }
                int bp = best(cs, cp), bl = best(cs, cl), bo = -1;
                for (int j = 0; j < nc; j++) if (!inP[j] && !inL[j] && (bo < 0 || cs[j] > cs[bo])) bo = j;
                if (step == onset) {
                    acc.onsetLeader = leads(cs, bp, inP, nc) ? 'P' : leads(cs, bl, inL, nc) ? 'L' : 'N';
                }
                if (step >= start && (step - start) % every == 0 && acc.prev != null) {
                    double c = cs[bl], z = kg.chunkGate(bl, 0);
                    double bu = kg.bottomUp(bl, 0), ff = kg.feedforward(bl, 0), m = kg.masking(bl, 0);
                    double[] parts = parts(field, g, bl, c, z, bu, ff, m);
                    double xl = 0, zl = 0, xo = 0;
                    int nl = 0;
                    for (int i = 0; i < n; i++) {
                        if (itemL[i]) {
                            xl += kg.x(i, 0);
                            zl += kg.z(i, 0);
                            nl++;
                        } else {
                            xo += kg.x(i, 0);
                        }
                    }
                    rows.add(new String[] {"T", String.format(Locale.ROOT, "%s\t%.2f\t%d\t%.5f\t%.5f\t%.5f\t%.5g\t%.5g\t%.5g\t%.4f\t%.5g\t%.5g\t%.5g\t%.5g\t%.4f\t%.5g", key,
                                                              (double) (step - onset) / spu, bl, c, cs[bp], bo < 0 ? Double.NaN : cs[bo], bu, ff, m, z, parts[0], parts[1],
                                                              parts[2], xl, zl / nl, xo)});
                }
                if (step >= horizon) {
                    throw new Horizon();
                }
            }
        };
        var split = new ResonantList.ReadBackSplit(p.learned());
        try {
            arm.probePerformed(field, p.rows(), p.draw().prefixes()[k], p.finalItem(k), 0, spu, split, HORIZON, t);
            throw new IllegalStateException("probe ended before the horizon: " + key);
        } catch (Horizon h) {
            // the horizon reached; the motor phase is not run
        }
        rows.add(new String[] {"S", String.format(Locale.ROOT, "%d\t%d\tPASSED\t%s\t%c\t%.4g\t%.4g\t%d", seed, k, cond, acc.onsetLeader, acc.maxErr, acc.maxRate, acc.steps)});
        return rows;
    }

    /** Eq 6's three parts for chunk j: excitation (1 - c)(R B BU + R D |J| f(c) z), inhibition (c + F)(E L FF + E H M), passive -A c; unscaled by the factor 4. */
    static double[] parts(Kg14Description field, Kg14Params g, int j, double c, double z, double bu, double ff, double m) {
        double cp = Math.max(c, 0), f = cp * cp / (cp * cp + (double) Kg14Params.F0 * Kg14Params.F0);
        double exc = (1 - c) * (Kg14Params.R * Kg14Params.B * bu + Kg14Params.R * Kg14Params.D * field.sets()[j].length * f * z);
        double inh = (c + g.f()) * (g.e() * g.l() * ff + g.e() * g.h() * m);
        return new double[] {exc, inh, -Kg14Params.A * c};
    }

    static double rate(Kg14Circuit kg, Kg14Description field, Kg14Params g, int j, double c, double z) {
        double[] q = parts(field, g, j, c, z, kg.bottomUp(j, 0), kg.feedforward(j, 0), kg.masking(j, 0));
        return (q[0] - q[1] + q[2]) / Kg14Params.TIME_SCALE;
    }

    private static boolean leads(float[] c, int b, boolean[] in, int nc) {
        if (!(c[b] > Kg14Params.THRESHOLD)) return false;
        for (int j = 0; j < nc; j++) if (!in[j] && !((double) c[b] - c[j] > ResonantListLatency.MARGIN)) return false;
        return true;
    }

    private static int best(float[] c, int[] chunks) {
        int b = chunks[0];
        for (int j : chunks) if (c[j] > c[b]) b = j;
        return b;
    }
}
