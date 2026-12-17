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
 * The closed-loop gain test outside the verdict (lamina-uii.1.5.7, docs/list-resonance/gain2/EXPECT.md), descriptive: whether any loop gain g gives both
 * recognition and a winner the read-back holds. The lists, the training and the field are the Phase 3 sweep's (seeds 11 to 18,
 * {@link ResonantListModes#calibrationLists}); the rows are learned once per seed by the b1 store at the calibrated {@link ResonantList#G_X} and held fixed,
 * so only the probe's gain changes. Each list is presented alone with no final item and read every {@link #EVERY} units from the end of the presentation
 * to {@link #LAST}.
 *
 * <p>Per list: rec10, the sweep's settled recognition (the identity at +10); tRec, the first reading that carries the list's identity; recBy, a first
 * recognition at or before {@link #REC_BY}; held, recBy and the chunk of the first recognition the largest above .2 at every later reading to
 * {@link #LAST}. Arms: LOOP, the sweep's options (loop closed, gates and H off) with zero rows, whose rec10 must reproduce
 * {@code docs/list-resonance/calibrate/sweep-lists.tsv}; NORB, G with the read-back gate forced to 0; G, the read-back on.
 */
public final class ResonantListGain {

    static final double[] MULTIPLES = {1. / 8, 1. / 4, 1. / 2, 1, 2, 4, 8}; // the sweep's multiples of .0845 that recognize any list (calibrate/sweep.tsv)
    static final double X_RULE = .0845;          // engineering: the sweep's base gain, ResonantListModes's rule (calibrate/README.md)
    static final int EVERY = 5;                  // engineering: the reading interval; a flip between two readings is not seen
    static final int LAST = 70;                  // engineering: the last reading, so a recognition at REC_BY is watched for 30 units
    static final int REC_BY = 40;                // engineering: the latest first recognition that leaves a 30-unit hold window before LAST
    static final int AT = ResonantList.SETTLE_UNITS; // the sweep's settled reading
    static final String[] ARMS = {"LOOP", "NORB", "G"};
    static final String HEADER = "seed\tlist\tlength\tmultiple\tg\tarm\trec10\ttRec\trecBy\theld\tchunkRec\ttrace";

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
            pool.shutdownNow(); // engineering: a failed task ends the run; the reader refuses a partial file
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

    static int[] readingTimes() {
        int[] at = new int[LAST / EVERY + 1];
        for (int k = 0; k < at.length; k++) {
            at[k] = k * EVERY;
        }
        return at;
    }

    static List<String> rows(Seed sd, ListRecall r, double mult, String arm) {
        var t = sd.t();
        float g = (float) (X_RULE * mult);
        float[] m = arm.equals("LOOP") ? new float[sd.rows().length] : sd.rows();
        var rl = arm(r, g, arm);
        int spu = r.stepsPerUnit();
        int[] at = readingTimes();
        List<String> out = new ArrayList<>();
        for (int i = 0; i < t.lists().length; i++) {
            int[] list = t.lists()[i];
            var tr = rl.probeTrace(t.frozen(), m, list, -1, 0, spu, at);
            for (var rd : tr) {
                for (float v : rd.c()) {
                    if (!Float.isFinite(v)) {
                        throw new IllegalStateException("nonfinite c, seed " + t.seed() + " list " + i + " " + arm + " g " + g);
                    }
                }
            }
            Judged j = judge(tr, at, t.tagOf(), i);
            StringBuilder trace = new StringBuilder();
            for (int k = 0; k < tr.length; k++) {
                int ch = tr[k].chunk();
                trace.append(k == 0 ? "" : ",").append(ch).append(':').append(ch >= 0 ? t.tagOf()[ch] : -1)
                     .append(':').append(String.format(Locale.ROOT, "%.4f", ch >= 0 ? tr[k].c()[ch] : 0f));
            }
            out.add(String.format(Locale.ROOT, "%d\t%d\t%d\t%s\t%.9g\t%s\t%d\t%d\t%d\t%d\t%d\t%s", t.seed(), i, list.length, mult, g, arm, j.rec10(), j.tRec(),
                                  j.recBy(), j.held(), j.chunkRec(), trace));
        }
        return out;
    }

    record Judged(int rec10, int tRec, int recBy, int held, int chunkRec) {}

    /** The scoring of one list's trace, as the class comment states it; tRec and chunkRec are -1 with no recognition by {@link #LAST}. */
    static Judged judge(ResonantList.Reading[] tr, int[] at, int[] tagOf, int list) {
        int rec10 = 0, first = -1;
        for (int k = 0; k < tr.length; k++) {
            boolean mine = tr[k].chunk() >= 0 && tagOf[tr[k].chunk()] == list;
            if (at[k] == AT && mine) {
                rec10 = 1;
            }
            if (first < 0 && mine) {
                first = k;
            }
        }
        if (first < 0) {
            return new Judged(rec10, -1, 0, 0, -1);
        }
        int chunk = tr[first].chunk(), recBy = at[first] <= REC_BY ? 1 : 0, held = recBy;
        for (int k = first + 1; k < tr.length && held == 1; k++) {
            if (tr[k].chunk() != chunk) {
                held = 0;
            }
        }
        return new Judged(rec10, at[first], recBy, held, chunk);
    }
}
