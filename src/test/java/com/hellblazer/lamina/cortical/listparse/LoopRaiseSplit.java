// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Gates;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;
import com.hellblazer.lamina.cortical.kg14.ResonantListStudy;
import java.util.Arrays;
import java.util.Locale;

/** Donor check 1b (i180's request): ResonantList.store's presentation loop, three arms, with the winner and the read-back split recorded. Diagnostic only. */
final class LoopRaiseSplit {
    static final ResonantList.Options G = new ResonantList.Options(true, Kg14Gates.ON, true);

    record Out(int winner, float winC, float cc, int rank, int pos, int fullW, int maxFullW, double ownRb, double restRb, float ySum) {}

    static Out run(ResonantList rl, float gamma, ListRecall r, Kg14Description field, int chunk, int[] list, float[] m, int spu) {
        int n = field.items(), nc = field.chunkCount();
        int[] set = list.clone();
        Arrays.sort(set);
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {set}, r.params().withTopDown(false)), 1);
        lp.reset();
        var e = rl.new Engine(field, 1);
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu);
        float dt = protocol.dt();
        long to = Math.round(ListRecallStudy.window(list.length).to() * spu), presented = protocol.steps();
        boolean[] mask = new boolean[nc];
        mask[chunk] = true;
        var split = new ResonantList.ReadBackSplit(mask);
        boolean useGate = e.readBackGated(), useH = G.hForm();
        int maxFull = 0;
        for (long s = 0; s < to; s++) {
            if (s < presented) protocol.write(s, lp.input(), n, 0, 1); else Arrays.fill(lp.input(), 0f);
            float[] c = e.kg.upper().state();
            int full = 0;
            for (int j = 0; j < nc; j++) if (c[j] > 1e-5f) full++;
            maxFull = Math.max(maxFull, full);
            e.computeF1(gamma);
            float[] lower = lp.lower().state();
            e.splitReadBack(split, lower, m, dt, useGate, useH, false);
            e.readBack(lower, m, dt, useGate, useH, 0);
            e.loopStep(lower, dt);
            e.kg.step(dt);
            lp.step(dt);
        }
        float[] c = e.kg.upper().state();
        int win = 0, rank = 1, pos = 0, full = 0;
        for (int j = 0; j < nc; j++) {
            if (c[j] > c[win]) win = j;
            if (c[j] > c[chunk]) rank++;
            if (c[j] > 0f) pos++;
            if (c[j] > 1e-5f) full++;
        }
        float y = 0f;
        float[] lower = lp.lower().state();
        for (int i = 0; i < n; i++) y += lower[n + i];
        return new Out(win, c[win], c[chunk], rank, pos, full, maxFull, split.appliedCommittedBefore(), split.appliedRestBefore(), y);
    }

    public static void main(String[] a) {
        int seed = Integer.parseInt(a[0]);
        var r = ListRecall.standard(MotorParams.working());
        var t = ListRecallStudy.train(6, seed, ResonantListStudy.listsOfRun3(6, 10, seed));
        var s = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        int nc = t.chunks(), spu = ListRecallStudy.STORE_STEPS;
        float[] m = s.rows(nc, false);
        float gx = ResonantList.G_X;
        var full = new ResonantList(r, gx, G);
        ResonantList[] rls = {full.withReadBackGate(0f), full, full};
        float[] gam = {Float.NaN, Float.NaN, Kg14Params.THRESHOLD};
        String[] arm = {"A", "B", "C"};
        System.out.println("seed\tlist\tlen\tchunk\tarm\twinner\twinC\tcommittedC\trank\tabove0_end\tabove1e-5_end\tabove1e-5_max\treadback_own\treadback_rest\trest_share\tYsum");
        for (int i = 0; i < t.lists().length; i++) {
            if (t.committed()[i].length == 0) continue;
            int j = t.committed()[i][0];
            int[] list = t.lists()[i];
            for (int k = 0; k < 3; k++) {
                Out o = run(rls[k], gam[k], r, t.frozen(), j, list, m, spu);
                double tot = o.ownRb() + o.restRb();
                System.out.printf(Locale.ROOT, "%d\t%d\t%d\t%d\t%s\t%d\t%.4f\t%.4f\t%d\t%d\t%d\t%d\t%.4e\t%.4e\t%s\t%.4f%n", seed, i, list.length, j, arm[k], o.winner(), o.winC(),
                        o.cc(), o.rank(), o.pos(), o.fullW(), o.maxFullW(), o.ownRb(), o.restRb(), tot > 0 ? String.format(Locale.ROOT, "%.3f", o.restRb() / tot) : "-", o.ySum());
                System.out.flush();
            }
        }
    }
}
