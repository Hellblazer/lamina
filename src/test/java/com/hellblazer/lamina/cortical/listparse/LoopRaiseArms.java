// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Gates;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/**
 * r3b of the resonance investigation (diagnostic, not a ledger round): ResonantList.store's presentation loop under G with the read-back computed on the
 * test side, so that its sources and its f1 can be varied: OFF (no read-back), G (every chunk above 0, f1 half-maximum 1e-6 as printed), OWN (the committed
 * chunk's row only), LEARNED (rows committed to some list only), H.1, H.3, H.5 (every chunk, f1's half-maximum moved to .1, .3, .5; engineered). The term is
 * Engine.readBack's: Y_i += dt (1 - Y_i) H(Y_i) Σ_J f1(c_J) z_J M_Ji over c_J > 0. Arm G reproduces store's own read-back (checked against Engine.readBack on
 * every step, column gErr). Records the first chunk to cross .2 (time, and which list positions it holds), the committed chunk's crossing, c at 5L (store's
 * readout) and at 5L+10, and a per-unit time course (X sum, Y sum, committed c and its masking, best other c).
 * Arguments: seed, output directory.
 */
final class LoopRaiseArms {
    static final ResonantList.Options G = new ResonantList.Options(true, Kg14Gates.ON, true);
    static final float CROSS = .2f;            // engineering: KG14's selection threshold, the crossing recorded (Kg14Params.THRESHOLD)
    static final int AFTER = 10;               // engineering: units of silence after 5L, the settled reading D4 asks for
    static final String[] ARMS = {"OFF", "G", "OWN", "LEARNED", "H.1", "H.3", "H.5"};
    static final float[] HALF = {Float.NaN, Float.NaN, Float.NaN, Float.NaN, .1f, .3f, .5f};

    public static void main(String[] a) throws Exception {
        int seed = Integer.parseInt(a[0]);
        Path out = Path.of(a[1]);
        Files.createDirectories(out);
        var r = ListRecall.standard(MotorParams.working());
        var t = ListRecallStudy.train(6, seed, ResonantListStudy.listsOfRun3(6, 10, seed));
        var s = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        int nc = t.chunks(), spu = ListRecallStudy.STORE_STEPS;
        float[] m = s.rows(nc, false);
        boolean[] learned = new boolean[nc];
        for (int[] cs : t.committed()) for (int j : cs) learned[j] = true;
        var rl = new ResonantList(r, ResonantList.G_X, G);
        try (var sum = new PrintWriter(Files.newBufferedWriter(out.resolve("arms-" + seed + ".tsv")));
             var tc = new PrintWriter(Files.newBufferedWriter(out.resolve("course-" + seed + ".tsv")))) {
            sum.println("seed\tlist\tlen\tchunk\tarm\tfirstCross\ttFirst\tfirstHolds\tfirstBeforeItem4\ttCommitted\twinner5L\twinC5L\tcc5L\trank5L\twinner10\twinC10\tcc10\trank10\townRb\trestRb\tgErr");
            tc.println("seed\tlist\tarm\tt\tXsum\tYsum\tcc\tmaskCC\tbestOther");
            for (int i = 0; i < t.lists().length; i++) {
                if (t.committed()[i].length == 0) continue;
                int j = t.committed()[i][0];
                for (int k = 0; k < ARMS.length; k++) {
                    sum.println(run(rl, k, r, t.frozen(), j, t.lists()[i], m, learned, spu, seed, i, tc));
                    sum.flush();
                    tc.flush();
                }
            }
        }
        System.out.println("done " + seed);
    }

    static String run(ResonantList rl, int arm, ListRecall r, Kg14Description field, int chunk, int[] list, float[] m, boolean[] learned, int spu, int seed, int li,
                      PrintWriter tc) {
        int n = field.items(), nc = field.chunkCount();
        int[] set = list.clone();
        Arrays.sort(set);
        int[][] sets = field.sets();
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {set}, r.params().withTopDown(false)), 1);
        lp.reset();
        var e = rl.new Engine(field, 1);
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu);
        float dt = protocol.dt();
        long presented = protocol.steps(), at5L = Math.round(ListRecallStudy.window(list.length).to() * spu), end = at5L + (long) AFTER * spu;
        long item4 = list.length >= 4 ? Math.round(3 * ListParseProtocol.IOI * spu) : -1;
        float h = HALF[arm], h3 = Float.isNaN(h) ? r.params().f1Cube() : h * h * h;
        float[] y0 = new float[n], td = new float[n];
        int first = -1;
        long tFirst = -1, tCommitted = -1;
        double own = 0, rest = 0, gErr = 0;
        String r5 = null;
        for (long st = 0; st < end; st++) {
            if (st < presented) protocol.write(st, lp.input(), n, 0, 1); else Arrays.fill(lp.input(), 0f);
            float[] c = e.kg.upper().state();
            float[] lower = lp.lower().state();
            if (first < 0) for (int q = 0; q < nc; q++) if (c[q] > CROSS) { first = q; tFirst = st; break; }
            if (tCommitted < 0 && c[chunk] > CROSS) tCommitted = st;
            if (st == at5L) r5 = read(c, chunk, nc);
            if (st % spu == 0) {
                float xs = 0f, ys = 0f;
                for (int q = 0; q < n; q++) { xs += lower[q]; ys += lower[n + q]; }
                int bo = chunk == 0 ? 1 : 0;
                for (int q = 0; q < nc; q++) if (q != chunk && c[q] > c[bo]) bo = q;
                tc.printf(Locale.ROOT, "%d\t%d\t%s\t%.2f\t%.5f\t%.5f\t%.5f\t%.5f\t%.5f%n", seed, li, ARMS[arm], (double) st / spu, xs, ys, c[chunk], e.kg.masking(chunk, 0), c[bo]);
            }
            Arrays.fill(td, 0f);
            if (arm != 0) {
                for (int q = 0; q < nc; q++) {
                    float cq = c[q];
                    if (!(cq > 0f)) continue;
                    if (arm == 2 && q != chunk) continue;
                    if (arm == 3 && !learned[q]) continue;
                    float w = Kernels.hill(cq, 3, h3) * e.kg.chunkGate(q, 0);
                    double rowSum = 0;
                    for (int i = 0; i < n; i++) {
                        float d = w * m[q * n + i];
                        td[i] += d;
                        rowSum += (1f - lower[n + i]) * Kernels.heaviside(lower[n + i]) * (double) d;
                    }
                    if (q == chunk) own += dt * rowSum; else rest += dt * rowSum;
                }
            }
            if (arm == 1) { // check against the Engine's own read-back on a copy of Y
                System.arraycopy(lower, n, y0, 0, n);
                e.computeF1();
                e.readBack(lower, m, dt, e.readBackGated(), G.hForm(), 0);
                for (int i = 0; i < n; i++) {
                    float mine = y0[i] + dt * (1f - y0[i]) * Kernels.heaviside(y0[i]) * td[i];
                    gErr = Math.max(gErr, Math.abs(mine - lower[n + i]));
                    lower[n + i] = y0[i];
                }
            }
            for (int i = 0; i < n; i++) lower[n + i] += dt * (1f - lower[n + i]) * Kernels.heaviside(lower[n + i]) * td[i];
            e.loopStep(lower, dt);
            e.kg.step(dt);
            lp.step(dt);
        }
        String holds = "-";
        if (first >= 0) {
            StringBuilder hb = new StringBuilder();
            for (int p = 0; p < list.length; p++) for (int it : sets[first]) if (it == list[p]) hb.append(p + 1);
            hb.append('/').append(sets[first].length);
            holds = hb.toString();
        }
        return String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%s\t%d\t%s\t%s\t%s\t%s\t%s\t%s\t%.4e\t%.4e\t%.2e", seed, li, list.length, chunk, ARMS[arm], first,
                tFirst < 0 ? "-" : String.format(Locale.ROOT, "%.2f", (double) tFirst / spu), holds, item4 < 0 || tFirst < 0 ? "-" : String.valueOf(tFirst < item4),
                tCommitted < 0 ? "-" : String.format(Locale.ROOT, "%.2f", (double) tCommitted / spu), r5, read(e.kg.upper().state(), chunk, nc), own, rest, gErr);
    }

    private static String read(float[] c, int chunk, int nc) {
        int win = 0, rank = 1;
        for (int j = 0; j < nc; j++) {
            if (c[j] > c[win]) win = j;
            if (c[j] > c[chunk]) rank++;
        }
        return String.format(Locale.ROOT, "%d\t%.4f\t%.4f\t%d", win, c[win], c[chunk], rank);
    }
}
