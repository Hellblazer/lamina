// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The closed-loop gain test outside the verdict (lamina-uii.1.5.7), descriptive: whether any loop gain g gives both recognition and a winner the read-back
 * holds. The lists, the training and the field are the Phase 3 sweep's (seeds 11 to 18, {@link ResonantListModes#calibrationLists}); the rows are learned
 * once per seed by the b1 store at the calibrated {@link ResonantList#G_X} and held fixed, so only the probe's gain changes. Each list is presented alone with
 * no final item and read at 10 units after the presentation ends (the sweep's settled reading) and at 40.
 *
 * <p>Arms: LOOP, the sweep's options (loop closed, gates and H off) with zero rows, which must reproduce the sweep's per-list settled recognition
 * ({@code docs/list-resonance/calibrate/sweep-lists.tsv}); NORB, G with the read-back gate forced to 0; G, the read-back on. G against NORB at one gain is the
 * read-back's contribution.
 */
public final class ResonantListGain {

    static final double[] MULTIPLES = {1. / 8, 1. / 4, 1. / 2, 1, 2, 4, 8}; // the sweep's multiples of .0845 that recognize any list (calibrate/sweep.tsv)
    static final double X_RULE = .0845;          // engineering: the sweep's base gain, ResonantListModes's rule (calibrate/README.md)
    static final int AT = ResonantList.SETTLE_UNITS; // the settled reading, as the sweep's
    static final int LATE = 40;                  // engineering: the hold reading, 30 units after the settled one, inside latency2's +50 horizon
    static final String[] ARMS = {"LOOP", "NORB", "G"};
    static final String HEADER = "seed\tlist\tlength\tmultiple\tg\tarm\tchunk10\tc10\ttag10\tchunk40\tc40\ttag40\trec10\trec40\thold";

    private ResonantListGain() {}

    record Seed(ListRecallStudy.Trained t, float[] rows) {}

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        int threads = Integer.parseInt(a[1]);
        int[] seeds = a.length > 2 ? Arrays.stream(a[2].split(",")).mapToInt(Integer::parseInt).toArray() : ResonantListModes.CALIBRATION_SEEDS;
        double[] multiples = a.length > 3 ? Arrays.stream(a[3].split(",")).mapToDouble(Double::parseDouble).toArray() : MULTIPLES;
        Files.createDirectories(out);
        ListRecall r = ListRecall.standard(MotorParams.working());
        var pool = Executors.newFixedThreadPool(threads);
        var lock = new ReentrantLock();
        try (var w = new PrintWriter(Files.newBufferedWriter(out.resolve("lists.tsv")))) {
            w.println(HEADER);
            w.flush();
            List<Future<Seed>> prepared = new ArrayList<>();
            for (int seed : seeds) {
                prepared.add(pool.submit(() -> prepare(seed, r)));
            }
            List<Future<?>> runs = new ArrayList<>();
            for (int s = 0; s < seeds.length; s++) {
                Seed sd = prepared.get(s).get();
                for (double mult : multiples) {
                    for (String arm : ARMS) {
                        runs.add(pool.submit(() -> {
                            List<String> rows = rows(sd, r, mult, arm);
                            lock.lock();
                            try {
                                rows.forEach(w::println);
                                w.flush();
                            } finally {
                                lock.unlock();
                            }
                            return null;
                        }));
                    }
                }
            }
            for (var f : runs) {
                f.get();
            }
        } catch (ExecutionException e) {
            throw new IOException(e.getCause());
        } finally {
            pool.shutdown();
        }
        System.out.println("done " + out);
    }

    /** The sweep's draw of one seed, trained as the sweep trains it, with the rows the b1 store learns at the calibrated gain. */
    static Seed prepare(int seed, ListRecall r) {
        var t = ListRecallStudy.train(6, seed, ResonantListModes.calibrationLists(6, 10, seed)); // n 6, k 10: the sweep's (ResonantListModes.calibrate)
        float[] rows = ResonantListModes.b1Store(t, r, ResonantList.G_X, ResonantListModes.B1_STEPS, new ArrayList<>()).rows(t.chunks(), false);
        return new Seed(t, rows);
    }

    /** The arm at gain g: LOOP is the sweep's circuit with zero rows, NORB and G as {@link ResonantListModes#conditions} builds them. */
    static ResonantList arm(ListRecall r, float g, String arm) {
        return switch (arm) {
            case "LOOP" -> new ResonantList(r, g, new ResonantList.Options(true, Kg14Gates.OFF, false));
            case "NORB" -> new ResonantList(r, g, ResonantListModes.G).withReadBackGate(0f);
            case "G" -> new ResonantList(r, g, ResonantListModes.G);
            default -> throw new IllegalArgumentException("arm " + arm);
        };
    }

    static List<String> rows(Seed sd, ListRecall r, double mult, String arm) {
        var t = sd.t();
        float g = (float) (X_RULE * mult);
        float[] m = arm.equals("LOOP") ? new float[sd.rows().length] : sd.rows();
        var rl = arm(r, g, arm);
        int spu = r.stepsPerUnit();
        List<String> out = new ArrayList<>();
        for (int i = 0; i < t.lists().length; i++) {
            int[] list = t.lists()[i];
            var p = rl.probe(t.frozen(), m, list, -1, AT, spu, LATE - AT);
            var a10 = p.atOnset();
            var a40 = p.atReadout();
            int tag10 = a10.chunk() >= 0 ? t.tagOf()[a10.chunk()] : -1, tag40 = a40.chunk() >= 0 ? t.tagOf()[a40.chunk()] : -1;
            float c10 = a10.chunk() >= 0 ? a10.c()[a10.chunk()] : Float.NaN, c40 = a40.chunk() >= 0 ? a40.c()[a40.chunk()] : Float.NaN;
            for (float v : a40.c()) {
                if (!Float.isFinite(v)) {
                    throw new IllegalStateException("nonfinite c, seed " + t.seed() + " list " + i + " " + arm + " g " + g);
                }
            }
            int rec10 = tag10 == i ? 1 : 0, rec40 = tag40 == i ? 1 : 0, hold = rec10 == 1 && a40.chunk() == a10.chunk() ? 1 : 0;
            out.add(String.format(Locale.ROOT, "%d\t%d\t%d\t%s\t%.9g\t%s\t%d\t%.6g\t%d\t%d\t%.6g\t%d\t%d\t%d\t%d", t.seed(), i, list.length, mult, g, arm, a10.chunk(), c10,
                                  tag10, a40.chunk(), c40, tag40, rec10, rec40, hold));
        }
        return out;
    }
}
