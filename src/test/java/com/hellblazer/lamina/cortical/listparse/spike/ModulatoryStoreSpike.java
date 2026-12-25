// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.spike;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kg14.ListRecallStudy;
import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListParseProtocol;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.stats.SeedStreams;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Spike B for RDR-103 (lamina-uii), Critical Assumptions 5 and 6: RDR-102's check of eq 3's top-down term during the store
 * ({@code ListStore.learnTopDown} fed by {@code ListRecall.cuedF1}) with one change, the read-back term multiplied by H(Y_i), the Heaviside of
 * the current layer 6 activity (GK11 eq 13, GM00 eq A1 form). {@code ListStore.fixedPoint} is private, so its loop is copied here, line for
 * line, with the factor added; with the factor off the copy is checked against {@code ListStore.learnTopDown} on a draw's first chunks. Nothing
 * in {@code src/main} changes.
 */
public final class ModulatoryStoreSpike {

    static final float TAP_FLOOR = 1e-12f; // engineering: ListStore.TAP_FLOOR, package-private there
    /** Heaviside on: the modulatory form. Off: the drive form, which must equal {@code learnTopDown}. */
    private final boolean modulatory;
    private final int items;
    private final ListParseParams params;

    ModulatoryStoreSpike(int items, ListParseParams params, boolean modulatory) {
        this.items = items;
        this.params = params;
        this.modulatory = modulatory;
    }

    /** The last row of {@code ListStore.learnTopDown}'s loop, with the H factor when {@code modulatory}; also the first-pass row and the pass count. */
    record Row(float[] first, float[] last, int passes, float change) {}

    Row learn(int[] list, ListStore.Window window, int stepsPerUnit, java.util.function.DoubleUnaryOperator f1At, int maxPasses, float tolerance) {
        float[] first = null, m = new float[items];
        Arrays.fill(m, params.initialWeight());
        float change = 0f;
        int passes = 0;
        while (passes < maxPasses) {
            float[] next = fixedPoint(list, window, stepsPerUnit, f1At, m);
            passes++;
            change = 0f;
            for (int i = 0; i < items; i++) {
                change = Math.max(change, Math.abs(next[i] - m[i]));
            }
            m = next;
            if (first == null) {
                first = m.clone();
            }
            if (change <= tolerance) {
                break;
            }
        }
        return new Row(first, m.clone(), passes, change);
    }

    private float[] fixedPoint(int[] list, ListStore.Window window, int stepsPerUnit, java.util.function.DoubleUnaryOperator f1At, float[] row) {
        int[] sorted = list.clone();
        Arrays.sort(sorted);
        var d = ListParseDescription.of(items, new int[][] {sorted}, params.withTopDown(false));
        var circuit = new ListParseKitCircuit(d, 1);
        circuit.reset();
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, stepsPerUnit);
        float dt = protocol.dt();
        long from = Math.round(window.from() * stepsPerUnit), to = Math.round(window.to() * stepsPerUnit);
        long presented = protocol.steps();
        float[] m = new float[items], lo = new float[items];
        long open = 0;
        for (long s = 0; s < to; s++) {
            if (s < presented) {
                protocol.write(s, circuit.input(), items, 0, 1);
            } else {
                Arrays.fill(circuit.input(), 0f);
            }
            if (s >= from) {
                open++;
                float rate = 1f / open;
                for (int i = 0; i < items; i++) { // ListStore.outstar: eq 8 at the rate 1/k, Kahan-compensated
                    float inc = rate * (circuit.y(i, 0) - m[i]) - lo[i];
                    float t = m[i] + inc;
                    lo[i] = (t - m[i]) - inc;
                    m[i] = t;
                }
            }
            float f1 = (float) f1At.applyAsDouble((double) s / stepsPerUnit);
            float[] y = circuit.lower().state(); // Y_i lies at [items + i] of the lower slab, batch 1
            for (int i = 0; i < items; i++) {
                float h = modulatory ? Kernels.heaviside(y[items + i]) : 1f; // GK11 eq 13: H(Y_i), strict, H(0) = 0
                y[items + i] += dt * (1f - y[items + i]) * f1 * row[i] * h;
            }
            circuit.step(dt);
        }
        for (int i = 0; i < items; i++) {
            m[i] = Math.max(m[i], TAP_FLOOR);
        }
        return m;
    }

    // ------------------------------------------------------------------------------------------ the study

    record DrawOut(int seed, String tsv, String line) {}

    static float[] rowsMatrix(ListRecallStudy.Trained t, ListStore base, Map<Integer, float[]> learned, ListParseParams pub, boolean zero) {
        int n = t.items(), nc = t.chunks();
        float[] m = new float[nc * n];
        for (int j = 0; j < nc; j++) {
            float[] r = zero ? null : learned.containsKey(j) ? learned.get(j) : base.row(j); // an unlearned chunk reads the initial weight, as ListStore.row
            for (int i = 0; i < n; i++) {
                m[j * n + i] = zero ? TAP_FLOOR : r[i];
            }
        }
        return m;
    }

    static long trialSeed(long drawSeed) { return SeedStreams.listRecallTrialSeed(drawSeed); }

    /** The scoring of {@code ListRecallStudy.score}, with the rows given as a matrix. */
    static ListRecallStudy.Scored scoreRows(ListRecallStudy.Trained t, ListRecall r, float[] mLearned, float[] mZero) {
        int k = t.lists().length;
        int control = ListRecallStudy.controlChunk(t);
        int total = 0;
        for (int[] c : t.committed()) {
            total += c.length;
        }
        int[] members = new int[total + 1];
        for (int i = 0, q = 0; i < k; i++) {
            for (int j : t.committed()[i]) {
                members[q++] = j;
            }
        }
        members[total] = control;
        var out = r.run(t.frozen(), members, new ListRecall.Readout[] {new ListRecall.Readout(mLearned, false), new ListRecall.Readout(mZero, false), new ListRecall.Readout(mLearned, true)}, trialSeed(t.seed()));
        int[][][] performed = new int[k][][], zeroM = new int[k][][], held = new int[k][][];
        boolean[] exact = new boolean[k], exactHeld = new boolean[k];
        for (int i = 0, q = 0; i < k; i++) {
            int m = t.committed()[i].length;
            performed[i] = new int[m][];
            zeroM[i] = new int[m][];
            held[i] = new int[m][];
            exact[i] = m > 0;
            exactHeld[i] = m > 0;
            for (int c = 0; c < m; c++, q++) {
                performed[i][c] = out[0][q];
                zeroM[i][c] = out[1][q];
                held[i][c] = out[2][q];
                exact[i] &= Arrays.equals(out[0][q], t.lists()[i]);
                exactHeld[i] &= Arrays.equals(out[2][q], t.lists()[i]);
            }
        }
        return new ListRecallStudy.Scored(performed, exact, held, exactHeld, zeroM, new int[][] {out[0][total]});
    }

    static DrawOut draw(ListRecallStudy.Trained t, ListRecall r) {
        var pub = ListParseParams.published();
        int n = t.items(), k = t.lists().length;
        ListStore off = ListRecallStudy.learnStore(t, ListRecallStudy::window, pub, null, null);
        int total = 0;
        for (int[] c : t.committed()) {
            total += c.length;
        }
        int[] members = new int[total];
        Map<Integer, Integer> at = new HashMap<>();
        for (int i = 0, q = 0; i < k; i++) {
            for (int j : t.committed()[i]) {
                at.put(j, q);
                members[q++] = j;
            }
        }
        float[][] trace = r.cuedF1(t.frozen(), members, (float) ListRecallStudy.TD_UNITS);
        float spu = r.stepsPerUnit();
        var mod = new ModulatoryStoreSpike(n, pub, true);
        var drive = new ModulatoryStoreSpike(n, pub, false);
        Map<Integer, float[]> onRows = new HashMap<>();
        Map<Integer, Row> onLog = new HashMap<>();
        Map<Integer, Integer> listOf = new HashMap<>();
        boolean copyChecked = true;
        int checks = 0;
        for (int i = 0; i < k; i++) {
            for (int j : t.committed()[i]) {
                float[] f = trace[at.get(j)];
                java.util.function.DoubleUnaryOperator f1At = time -> f[(int) Math.min(f.length - 1, Math.floor(time * spu))];
                var win = ListRecallStudy.window(t.lists()[i].length);
                Row row = mod.learn(t.lists()[i], win, ListRecallStudy.STORE_STEPS, f1At, ListRecallStudy.TD_PASSES, ListRecallStudy.TD_TOLERANCE);
                onRows.put(j, row.last());
                onLog.put(j, row);
                listOf.put(j, i);
                if (checks < 2 && i < 2) { // the copy with H off must equal ListStore.learnTopDown (the unchanged RDR-102 lever) on the first chunks of a draw
                    var ref = new ListStore(n, pub);
                    var rr = ref.learnTopDown(j, t.lists()[i], win, ListRecallStudy.STORE_STEPS, f1At, ListRecallStudy.TD_PASSES, ListRecallStudy.TD_TOLERANCE);
                    Row mine = drive.learn(t.lists()[i], win, ListRecallStudy.STORE_STEPS, f1At, ListRecallStudy.TD_PASSES, ListRecallStudy.TD_TOLERANCE);
                    copyChecked &= Arrays.equals(rr.last(), mine.last()) && rr.passes() == mine.passes();
                    checks++;
                }
            }
        }
        float[] mOff = off.rows(t.chunks(), false), mZero = off.rows(t.chunks(), true);
        float[] mOn = rowsMatrix(t, off, onRows, pub, false);
        var sOff = ListRecallStudy.score(t, r, off);
        var sOn = scoreRows(t, r, mOn, mZero);
        StringBuilder tsv = new StringBuilder();
        int gradientLists = 0, exOff = 0, exOn = 0, heldOff = 0, heldOn = 0, zeroOn = 0, unsettledRows = 0, offListOver = 0, offListNotFloor = 0;
        double worstRel = 0, worstAbs = 0, worstFirst = 0, worstOffRel = 0, worstOffAbs = 0;
        for (int i = 0; i < k; i++) {
            double abs = 0, rel = 0, first = 0, change = 0, offRel = 0, offAbs = 0;
            int passes = 0;
            boolean[] onList = new boolean[n];
            for (int it : t.lists()[i]) {
                onList[it] = true;
            }
            StringBuilder rowTxt = new StringBuilder();
            boolean gradient = true; // README "Criterion (b), on-list gradient": every committed chunk's stored row orders the on-list taps as the default row does
            for (int j : t.committed()[i]) {
                float[] a = off.row(j), b = onRows.get(j);
                gradient &= ListRecallStudy.gradientHolds(b, a, t.lists()[i]);
                Row e = onLog.get(j);
                float topOff = 0, topOn = 0;
                for (float v : a) {
                    topOff = Math.max(topOff, v);
                }
                for (float v : b) {
                    topOn = Math.max(topOn, v);
                }
                double chunkAbs = 0;
                for (int q = 0; q < n; q++) {
                    chunkAbs = Math.max(chunkAbs, Math.abs(b[q] - a[q]));
                    first = Math.max(first, Math.abs(e.first()[q] - a[q]) / topOff);
                    if (!onList[q]) { // criterion (b): no tap of an item off the list above 1e-2 of the row's largest tap
                        offRel = Math.max(offRel, b[q] / topOn);
                        offAbs = Math.max(offAbs, b[q]);
                        if (b[q] != TAP_FLOOR && b[q] != ListParseParams.INITIAL_WEIGHT) {
                            offListNotFloor++;
                        }
                    }
                }
                abs = Math.max(abs, chunkAbs);
                rel = Math.max(rel, chunkAbs / topOff);
                passes = Math.max(passes, e.passes());
                change = Math.max(change, e.change());
                if (e.change() > ListRecallStudy.TD_TOLERANCE) {
                    unsettledRows++;
                }
                rowTxt.append("off=").append(fmt(a)).append(" on=").append(fmt(b)).append(' ');
            }
            if (offRel > 1e-2) {
                offListOver++;
            }
            int zb = 0;
            for (int[] z : sOn.zeroM()[i]) {
                zb += z.length > 0 ? 1 : 0;
            }
            exOff += sOff.exact()[i] ? 1 : 0;
            exOn += sOn.exact()[i] ? 1 : 0;
            heldOff += sOff.exactHeld()[i] ? 1 : 0;
            heldOn += sOn.exactHeld()[i] ? 1 : 0;
            zeroOn += zb;
            gradientLists += gradient ? 1 : 0;
            worstRel = Math.max(worstRel, rel);
            worstAbs = Math.max(worstAbs, abs);
            worstFirst = Math.max(worstFirst, first);
            worstOffRel = Math.max(worstOffRel, offRel);
            worstOffAbs = Math.max(worstOffAbs, offAbs);
            tsv.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%.3e\t%.3e\t%.3e\t%d\t%.2e\t%b\t%b\t%b\t%b\t%d\t%.3e\t%.3e\t%s\t%s\t%s\t%b%n", t.seed(), i, t.lists()[i].length, t.committed()[i].length, abs, rel, first,
                                    passes, change, sOff.exact()[i], sOn.exact()[i], sOff.exactHeld()[i], sOn.exactHeld()[i], zb, offRel, offAbs, Arrays.toString(t.lists()[i]), rowTxt.toString().trim(),
                                    sOn.performed()[i].length == 0 ? "[]" : Arrays.deepToString(sOn.performed()[i]), gradient));
        }
        String line = String.format(Locale.ROOT, "seed %d: exact off %d on %d of %d; held off %d on %d; M = 0 cues performing (on) %d; unlearned chunk performed off %d on %d; rows not settled %d; "
                                                 + "row difference worst: abs %.3e, relative to the largest tap %.3e (first presentation %.3e); off-list tap worst: relative to the row's largest %.3e, absolute %.3e, "
                                                 + "lists over 1e-2 %d, off-list taps neither at the floor nor at the initial weight %d; on-list gradient as the default row in %d of %d lists; H-off copy equals ListStore.learnTopDown on %d chunks: %b%n", t.seed(), exOff, exOn,
                                    k, heldOff, heldOn, zeroOn, sOff.unlearned()[0].length, sOn.unlearned()[0].length, unsettledRows, worstAbs, worstRel, worstFirst, worstOffRel, worstOffAbs,
                                    offListOver, offListNotFloor, gradientLists, k, checks, copyChecked);
        return new DrawOut(t.seed(), tsv.toString(), line);
    }

    private static String fmt(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            sb.append(i == 0 ? "" : ",").append(String.format(Locale.ROOT, "%.3g", v[i]));
        }
        return sb.append(']').toString();
    }

    /** {@code <out> <threads> <seed>...}: seeds 11 to 18 only. */
    public static void main(String[] a) throws Exception {
        run(a, seed -> ListRecallStudy.lists(6, 10, seed));
    }

    /** {@link #main} with the lists of a draw drawn by {@code lists}: RDR-103 (lamina-usq) draws seeds 11 to 18 from the unhashed stream of the records it cites. */
    public static void run(String[] a, java.util.function.IntFunction<int[][]> lists) throws Exception {
        Path out = Path.of(a[0]);
        int threads = Integer.parseInt(a[1]);
        int[] seeds = Arrays.stream(a, 2, a.length).mapToInt(Integer::parseInt).toArray();
        for (int s : seeds) {
            if (s < 11 || s > 18) {
                throw new IllegalArgumentException("calibration seeds 11 to 18 only, got " + s);
            }
        }
        Files.createDirectories(out);
        var pool = java.util.concurrent.Executors.newFixedThreadPool(threads);
        ListRecall rec = ListRecall.standard(MotorParams.working());
        try {
            List<java.util.concurrent.Future<DrawOut>> fs = new ArrayList<>();
            for (int seed : seeds) {
                fs.add(pool.submit(() -> draw(ListRecallStudy.train(6, seed, lists.apply(seed)), rec)));
            }
            StringBuilder tsv = new StringBuilder("seed\tlist\tlength\tchunks\tabs_max\trel_largest_tap\trel_largest_first_pass\tpasses\tlast_change\texact_off\texact_on\theld_off\theld_on\t"
                                                  + "zeroM_cues_performing_on\toff_list_rel_largest\toff_list_abs_max\tlist_items\trows\tperformed_on\tgradient_on_list\n");
            for (var f : fs) {
                DrawOut d = f.get();
                tsv.append(d.tsv());
                System.out.print(d.line());
            }
            Files.writeString(out.resolve("modulatory.tsv"), tsv.toString());
        } finally {
            pool.shutdown();
        }
    }
}
