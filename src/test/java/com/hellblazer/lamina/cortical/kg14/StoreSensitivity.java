// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;
import com.hellblazer.lamina.cortical.listparse.StoreEndpoints;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** lamina-uii.2. Compare three writes on the same draw. No change to the RDR-102 or RDR-103 verdict. */
final class StoreSensitivity {
    private StoreSensitivity() {}

    record Arm(String name, float[] rows) {}
    record Draw(String report, boolean guarded) {}

    static boolean passesGuard(String arm, int exact, int held, int zero, int unlearned) {
        return switch (arm) {
            case "mean" -> exact == 10 && held == 10 && zero == 0 && unlearned == 0;
            case "unit", "f2" -> true; // Alternative failures are measured outcomes.
            default -> throw new IllegalArgumentException(arm);
        };
    }

    static Arm[] stores(ListRecallStudy.Trained t, ListStore mean, StringBuilder log) {
        int n = t.items();
        float[] a = mean.rows(t.chunks(), false);
        Arm[] arms = {new Arm("mean", a), new Arm("unit", a.clone()), new Arm("f2", a.clone())};
        for (int i = 0; i < t.lists().length; i++) {
            int[] list = t.lists()[i];
            if (t.committed()[i].length == 0) continue;
            var e = StoreEndpoints.compute(n, list, ListRecallStudy.STORE_STEPS);
            for (int chunk : t.committed()[i]) {
                System.arraycopy(e.unit().taps(), 0, arms[1].rows, chunk * n, n);
                System.arraycopy(e.f2().taps(), 0, arms[2].rows, chunk * n, n);
            }
            log.append("mass\t").append(t.seed()).append('\t').append(i).append('\t')
               .append(e.unit().mass()).append('\t').append(e.f2().mass())
               .append('\t').append(e.f2().mass() == 0 ? "shut" : "active").append('\n');
        }
        // Resolve repeated assignments in the same order as ListRecallStudy.learnStore before reading any taps.
        for (Arm arm : arms) {
            double[] ratios = new double[t.lists().length];
            int learned = 0, reversed = 0;
            for (int i = 0; i < t.lists().length; i++) {
                for (int chunk : t.committed()[i]) {
                    int[] list = t.lists()[i];
                    float[] taps = new float[list.length];
                    double[] adjacent = new double[list.length - 1];
                    int inversions = 0;
                    for (int j = 0; j < list.length; j++) {
                        taps[j] = arm.rows[chunk * n + list[j]];
                        if (j > 0) adjacent[j - 1] = (double) taps[j - 1] / taps[j];
                        for (int k = 0; k < j; k++) if (taps[k] < taps[j]) inversions++;
                    }
                    // One ratio per learned list, irrespective of how many twins it has.
                    double ratio = (double) taps[0] / taps[list.length - 1];
                    if (chunk == t.committed()[i][0]) ratios[learned++] = ratio;
                    reversed += inversions;
                    log.append("taps\t").append(t.seed()).append('\t').append(i).append('\t').append(chunk)
                       .append('\t').append(arm.name).append('\t').append(Arrays.toString(list)).append('\t')
                       .append(Arrays.toString(taps)).append('\t').append(ratio)
                       .append('\t').append(Arrays.toString(adjacent)).append('\t').append(inversions).append('\n');
                }
            }
            Arrays.sort(ratios, 0, learned);
            double median = learned == 0 ? Double.NaN : (ratios[(learned - 1) / 2] + ratios[learned / 2]) / 2;
            log.append("tapSummary\t").append(t.seed()).append('\t').append(arm.name).append('\t')
               .append(learned).append('\t').append(median).append('\t').append(reversed).append('\n');
        }
        return arms;
    }

    static Draw recall(int seed) {
        var t = ListRecallStudy.train(6, seed, ListRecallStudy.lists(6, 10, seed));
        var r = ListRecall.standard(MotorParams.working());
        var mean = ListRecallStudy.learnStore(t, ListRecallStudy::window, ListParseParams.published(), null, null);
        var log = new StringBuilder();
        boolean guarded = t.settled();
        int referenceExact = 0, referenceHeld = 0;
        for (Arm arm : stores(t, mean, log)) {
            // Preserve ListRecallStudy's cue order, noise stream, negative controls and all-twins scoring.
            var scored = ListRecallStudy.score(t, mean, (field, chunks, reads, noise) -> {
                reads[0] = new ListRecall.Readout(arm.rows, false);
                reads[2] = new ListRecall.Readout(arm.rows, true);
                return r.run(field, chunks, reads, noise);
            });
            int exact = 0, held = 0, zero = 0;
            for (int i = 0; i < t.lists().length; i++) {
                if (scored.exact()[i]) exact++;
                if (scored.exactHeld()[i]) held++;
                for (int[] z : scored.zeroM()[i]) if (z.length != 0) zero++;
                log.append("list\t").append(seed).append('\t').append(i).append('\t').append(arm.name)
                   .append('\t').append(scored.exact()[i]).append('\t').append(scored.exactHeld()[i])
                   .append('\t').append(Arrays.toString(t.lists()[i])).append('\t')
                   .append(Arrays.deepToString(scored.performed()[i])).append('\n');
            }
            int unlearned = scored.unlearned()[0].length == 0 ? 0 : 1;
            log.append("recall\t").append(seed).append('\t').append(arm.name).append('\t').append(t.settled())
               .append('\t').append(exact).append('\t').append(held).append('\t').append(zero).append('\t').append(unlearned).append('\n');
            if (arm.name.equals("mean")) {
                referenceExact = exact;
                referenceHeld = held;
            } else {
                log.append("recallDelta\t").append(seed).append('\t').append(arm.name)
                   .append('\t').append(exact - referenceExact).append('\t').append(held - referenceHeld).append('\n');
            }
            guarded &= passesGuard(arm.name, exact, held, zero, unlearned);
        }
        return new Draw(log.toString(), guarded);
    }

    static Draw transfer(int seed) {
        var r = ListRecall.standard(MotorParams.working());
        var p = ResonantListModes.prepare(seed, 6, 5, r, ResonantList.G_X, ResonantListModes.B1_STEPS, true);
        return transfer(p, r);
    }

    static Draw transfer(ResonantListModes.Pairs p, ListRecall r) {
        int seed = p.t().seed();
        var loop = new ResonantList(r, ResonantList.G_X, ResonantListModes.G);
        var mean = ListRecallStudy.learnStore(p.t(), ListRecallStudy::window, ListParseParams.published(), null, null);
        var log = new StringBuilder();
        var arms = stores(p.t(), mean, log);
        for (int d : new int[] {0, 2, 8}) {
            int referenceHits = 0;
            for (Arm arm : arms) {
                int scored = 0, early = 0, late = 0, hits = 0;
                for (int k = 0; k < p.fates().length; k++) {
                    var fate = p.fates()[k];
                    boolean onset = false, readout = false;
                    if (fate != ResonantListStudy.Fate.SCREENED_OUT) scored++;
                    if (fate == ResonantListStudy.Fate.PASSED) {
                        var trial = loop.probePerformed(p.t().frozen(), arm.rows, p.draw().prefixes()[k],
                                                        p.finalItem(k), d, p.spu()).probed();
                        onset = ResonantListStudy.strictLead(trial.atOnset().c(), p.chunksOfP(k));
                        readout = ResonantListStudy.strictLead(trial.atReadout().c(), p.chunksOfL(k));
                        if (onset) early++;
                        if (readout) late++;
                        if (onset && readout) hits++;
                    }
                    log.append("pair\t").append(seed).append('\t').append(k).append('\t').append(arm.name)
                       .append('\t').append(d).append('\t').append(fate).append('\t').append(onset)
                       .append('\t').append(readout).append('\n');
                }
                if (arm.name.equals("mean")) referenceHits = hits;
                log.append("transfer\t").append(seed).append('\t').append(arm.name).append('\t').append(d)
                   .append('\t').append(scored).append('\t').append(early).append('\t').append(late).append('\t').append(hits)
                   .append('\t').append(hits - referenceHits).append('\n');
            }
        }
        return new Draw(log.toString(), p.t().settled());
    }

    public static void main(String[] args) throws Exception {
        int[] seeds = switch (args[0]) {
            case "pilot" -> new int[] {100};
            case "recall" -> java.util.stream.IntStream.rangeClosed(100, 129).toArray();
            case "transfer" -> ResonantListModes.CALIBRATION_SEEDS;
            default -> throw new IllegalArgumentException("pilot, recall or transfer");
        };
        boolean valid = true;
        try (var pool = Executors.newFixedThreadPool(Integer.parseInt(args[1]))) {
            var draws = new ArrayList<Future<Draw>>();
            for (int seed : seeds) draws.add(pool.submit(() -> args[0].equals("transfer") ? transfer(seed) : recall(seed)));
            for (var future : draws) {
                var draw = future.get();
                System.out.print(draw.report);
                valid &= draw.guarded;
            }
        }
        if (!valid) throw new IllegalStateException("check training, mean replay and mean controls");
    }
}
