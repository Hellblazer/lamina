// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;
import com.hellblazer.lamina.cortical.listparse.*;
import java.util.*;
/** Which RDR-103 gate drains the cued chunk in recall: each gate removed in turn, own row and another chunk's (differing) row read into layer 6. */
class GateDrain {
    public static void main(String[] a) {
        int seed = Integer.parseInt(a[0]);
        var r = ListRecall.standard(MotorParams.working());
        var t = ListRecallStudy.train(6, seed, ResonantListStudy.listsOfRun3(6, 10, seed));
        var s = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        int[] cells = Arrays.stream(t.committed()).flatMapToInt(Arrays::stream).distinct().toArray();
        int n = 6, nc = t.chunks(), B = cells.length;
        float[] own = s.rows(nc, false), foreign = own.clone();
        for (int b = 0; b < B; b++) {
            int k = 1;
            while (k < B && Arrays.equals(Arrays.copyOfRange(own, cells[(b + k) % B] * n, cells[(b + k) % B] * n + n), Arrays.copyOfRange(own, cells[b] * n, cells[b] * n + n))) k++;
            System.arraycopy(own, cells[(b + k) % B] * n, foreign, cells[b] * n, n);
        }
        float gx = 0.021125f;
        var on = new ResonantList.Options(true, Kg14Gates.ON, true);
        String[] names = {"G (all gates, loop)", "G, item gates Z^X held at 1", "G, read-back gate held at 1", "C1: z_J held at 1 (self and read-back)",
                "gates on, loop open", "loop, no gates (H form)", "loop open, no gates"};
        ResonantList[] rl = {new ResonantList(r, gx, on), new ResonantList(r, gx, on).withGateSignalGain(0f), new ResonantList(r, gx, on).withReadBackGate(1f),
                new ResonantList(r, gx, ResonantListModes.C1), new ResonantList(r, 0f, new ResonantList.Options(false, Kg14Gates.ON, true)),
                new ResonantList(r, gx, new ResonantList.Options(true, Kg14Gates.OFF, true)), new ResonantList(r, 0f, ResonantList.Options.OPEN)};
        int spu = r.stepsPerUnit(), cueEnd = Math.round(r.cueUnits() * spu);
        System.out.printf("seed %d, cued chunks %d (cue ends at %s units), g_X %s; c of the cued chunk, mean over cues [min, max]%n", seed, B, r.cueUnits(), gx);
        for (int o = 0; o < rl.length; o++) {
            var to = new ResonantList.Trace(false);
            var tf = new ResonantList.Trace(false);
            rl[o].recall(t.frozen(), cells, new ListRecall.Readout[] {new ListRecall.Readout(own, false)}, 1000L * seed, to);
            rl[o].recall(t.frozen(), cells, new ListRecall.Readout[] {new ListRecall.Readout(foreign, false)}, 1000L * seed, tf);
            int last = to.cued[0].length - 1;
            System.out.printf("%-40s end of cue own %s foreign %s | end own %s foreign %s | own above foreign at end %d of %d%n", names[o],
                    stat(to, cueEnd - 1), stat(tf, cueEnd - 1), stat(to, last), stat(tf, last), above(to, tf, last), B);
        }
    }
    static String stat(ResonantList.Trace t, int q) {
        double m = 0, lo = 1e9, hi = -1e9;
        for (float[] c : t.cued) { m += c[q]; lo = Math.min(lo, c[q]); hi = Math.max(hi, c[q]); }
        return String.format("%.3f [%.3f, %.3f]", m / t.cued.length, lo, hi);
    }
    static int above(ResonantList.Trace a, ResonantList.Trace b, int q) {
        int k = 0;
        for (int i = 0; i < a.cued.length; i++) if (a.cued[i][q] > b.cued[i][q]) k++;
        return k;
    }
}
