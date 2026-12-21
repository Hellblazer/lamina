// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;
import com.hellblazer.lamina.cortical.listparse.*;
import java.util.*;
/** RDR-103 Gap 1 diagnostic: each chunk cued with its own row read into layer 6, then with another cued chunk's row in its place. */
class GapOne {
    public static void main(String[] a) {
        int seed = Integer.parseInt(a[0]);
        var r = ListRecall.standard(MotorParams.working());
        var ls = ResonantListStudy.listsOfRun3(6, 10, seed);
        var t = ListRecallStudy.train(6, seed, ls);
        var s = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        int[] cells = Arrays.stream(t.committed()).flatMapToInt(Arrays::stream).distinct().toArray();
        int n = 6, nc = t.chunks(), B = cells.length;
        float[] own = s.rows(nc, false), foreign = own.clone();
        int[] from = new int[B];
        for (int b = 0; b < B; b++) { // the row of the next cued chunk whose row differs, cyclically, under each cued chunk
            int k = 1;
            while (k < B && Arrays.equals(Arrays.copyOfRange(own, cells[(b + k) % B] * n, cells[(b + k) % B] * n + n), Arrays.copyOfRange(own, cells[b] * n, cells[b] * n + n))) k++;
            from[b] = cells[(b + k) % B];
            System.arraycopy(own, from[b] * n, foreign, cells[b] * n, n);
        }
        var names = new String[] {"loop open", "loop, no gates", "loop and gates (G)"};
        var opts = new ResonantList.Options[] {ResonantList.Options.OPEN, new ResonantList.Options(true, Kg14Gates.OFF, false), ResonantListModes.G};
        float[] gains = {0f, 0.021125f, 0.021125f};
        int spu = r.stepsPerUnit(), cueEnd = Math.round(r.cueUnits() * spu), von = Math.round(r.volitionOn() * spu);
        System.out.printf("seed %d, cued chunks %d, cue units %s, volition on %s, spu %d%n", seed, B, r.cueUnits(), r.volitionOn(), spu);
        for (int o = 0; o < opts.length; o++) {
            var to = new ResonantList.Trace(true);
            var tf = new ResonantList.Trace(true);
            var rl = new ResonantList(r, gains[o], opts[o]);
            int[][] po = rl.recall(t.frozen(), cells, new ListRecall.Readout[] {new ListRecall.Readout(own, false)}, 1000L * seed, to)[0];
            int[][] pf = rl.recall(t.frozen(), cells, new ListRecall.Readout[] {new ListRecall.Readout(foreign, false)}, 1000L * seed, tf)[0];
            int steps = to.cued[0].length, last = steps - 1;
            double maxDc = 0, maxDcAfterCue = 0, sumO = 0, sumF = 0, minDc = 1e9; int changed = 0, foreignPerf = 0, ownHigher = 0;
            for (int b = 0; b < B; b++) {
                boolean ch = false;
                for (int q = 0; q < steps; q++) {
                    double d = Math.abs(to.cued[b][q] - tf.cued[b][q]);
                    ch |= d > 0; maxDc = Math.max(maxDc, d);
                    if (q >= cueEnd) maxDcAfterCue = Math.max(maxDcAfterCue, d);
                }
                if (ch) changed++;
                double dEnd = to.cued[b][last] - tf.cued[b][last]; minDc = Math.min(minDc, Math.abs(dEnd)); if (dEnd > 0) ownHigher++;
                sumO += to.cued[b][last]; sumF += tf.cued[b][last];
                foreignPerf += Arrays.equals(po[b], pf[b]) ? 1 : 0;
            }
            System.out.printf("%-20s changed %d of %d; max|dc| %.4g (after the cue %.4g); end: own above foreign in %d, smallest |dc| %.4g; mean cued c at end: own %.4f, foreign %.4f; same performance %d%n",
                    names[o], changed, B, maxDc, maxDcAfterCue, ownHigher, minDc, sumO / B, sumF / B, foreignPerf);
            for (int b = 0; b < Math.min(3, B); b++) {
                System.out.printf("  cue %d (foreign row of %d): own performs %s, foreign performs %s%n", cells[b], from[b], Arrays.toString(po[b]), Arrays.toString(pf[b]));
                for (double u : new double[] {1, 5, 10, 12, 15, 20, 40, 80, 110}) {
                    int q = (int) Math.min(last, Math.round(u * spu) - 1);
                    System.out.printf("    t %6.2f cued own %.4f foreign %.4f%n", u, to.cued[b][q], tf.cued[b][q]);
                }
            }
        }
    }
}
