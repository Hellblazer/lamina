// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;
import com.hellblazer.lamina.cortical.listparse.*;
import java.util.*;
/** Donor check 1: on presented lists, the full gated loop G against G with the read-back removed (top-down off, bottom-up and gates on), GM00's own contrast. */
class LoopRaise {
    public static void main(String[] a) {
        int seed = Integer.parseInt(a[0]);
        var r = ListRecall.standard(MotorParams.working());
        var t = ListRecallStudy.train(6, seed, ResonantListStudy.listsOfRun3(6, 10, seed));
        var s = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        int n = 6, nc = t.chunks(), spu = ListRecallStudy.STORE_STEPS;
        float gx = 0.021125f;
        float[] m = s.rows(nc, false);
        var g = new ResonantList(r, gx, ResonantListModes.G);
        var off = ResonantListModes.readBackOff(r, gx);
        System.out.printf("seed %d, lists %d, store steps per unit %d; per list: committed chunk c at the end of presentation and its peak; layer 6 Y sum and max at the end%n", seed, t.lists().length, spu);
        System.out.println("list\tlen\tchunk\tG c_end\toff c_end\tG c_peak\toff c_peak\tG Ysum\toff Ysum\tG Ymax\toff Ymax");
        double[] acc = new double[8]; int higherEnd = 0, higherPeak = 0, higherY = 0, k = 0;
        for (int i = 0; i < t.lists().length; i++) {
            if (t.committed()[i].length == 0) continue;
            int j = t.committed()[i][0]; int[] list = t.lists()[i];
            var tg = new ResonantList.Trace(true); var to = new ResonantList.Trace(true);
            g.store(t.frozen(), j, list, m, ListRecallStudy.window(list.length), spu, tg);
            off.store(t.frozen(), j, list, m, ListRecallStudy.window(list.length), spu, to);
            int lg = tg.cued[0].length - 1, lo = to.cued[0].length - 1;
            double pg = 0, po = 0, yg = 0, yo = 0, mg = 0, mo = 0;
            for (float v : tg.cued[0]) pg = Math.max(pg, v);
            for (float v : to.cued[0]) po = Math.max(po, v);
            for (int q = 0; q < n; q++) { yg += tg.y[0][lg][q]; yo += to.y[0][lo][q]; mg = Math.max(mg, tg.y[0][lg][q]); mo = Math.max(mo, to.y[0][lo][q]); }
            double[] v = {tg.cued[0][lg], to.cued[0][lo], pg, po, yg, yo, mg, mo};
            for (int q = 0; q < 8; q++) acc[q] += v[q];
            if (v[0] > v[1]) higherEnd++; if (v[2] > v[3]) higherPeak++; if (v[4] > v[5]) higherY++; k++;
            System.out.printf(Locale.ROOT, "%d\t%d\t%d\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f%n", i, list.length, j, v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7]);
        }
        System.out.printf(Locale.ROOT, "mean over %d lists: c_end G %.4f off %.4f; c_peak G %.4f off %.4f; Ysum G %.4f off %.4f; Ymax G %.4f off %.4f%n", k,
                acc[0] / k, acc[1] / k, acc[2] / k, acc[3] / k, acc[4] / k, acc[5] / k, acc[6] / k, acc[7] / k);
        System.out.printf("G above read-back removed: chunk at end in %d of %d, chunk peak in %d, layer 6 sum in %d%n", higherEnd, k, higherPeak, higherY);
    }
}
