// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.recallspike;

import com.hellblazer.lamina.cortical.kg14.ListRecallSpikeBridge;
import com.hellblazer.lamina.cortical.kg14.ListRecallSpikeBridge.Draw;
import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListParseProtocol;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.TestStats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/**
 * lamina-qio: spikes on the unverified critical assumptions of RDR-102 (7, 8, 10, 11). Each states its expectation and its falsifier in its
 * README under {@code docs/list-store-recall/spikes/<name>/} before the run. Calibration seeds 11 to 18, never the bar's.
 *
 * <pre>
 *   suite6 &lt;out&gt; &lt;threads&gt;                 assumptions 8, 7 and 10 on the six-item draws of seeds 11 to 18 (one training serves all three)
 *   suite6b &lt;out&gt; &lt;threads&gt;                the part of suite6 its wall-clock cap cut short: assumption 10, and the check that the cue forms act on c
 *   field  &lt;out&gt; &lt;n&gt; &lt;threads&gt; &lt;seed&gt;...    assumption 11: the bar's protocol at n items, a draw per seed
 *   lists  &lt;n&gt; &lt;k&gt; &lt;seed0&gt; &lt;count&gt;       the lists of {@code count} draws as {@code draws.tsv} writes them (seed, tab, lists), for the counts in docs/list-store-recall/README.md
 * </pre>
 */
public final class RecallSpike {

    static final int[] SEEDS = {11, 12, 13, 14, 15, 16, 17, 18};
    static final int LISTS = 10;
    static final double Z95 = 1.96; // engineering: the plain 95 percent interval reported beside the counts

    private RecallSpike() {}

    // ------------------------------------------------------------------------------------------ helpers

    /** The chunks to cue: every committed chunk in list order, then the unlearned-chunk control. */
    static int[] members(Draw d) {
        List<Integer> m = new ArrayList<>();
        for (int[] c : d.committed()) {
            for (int j : c) {
                m.add(j);
            }
        }
        m.add(d.control());
        return m.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Lists exact: each has a committed chunk, and each of its committed chunks performed exactly the list. */
    static int exactLists(Draw d, int[][] performedByMember) {
        int exact = 0, q = 0;
        for (int i = 0; i < d.lists().length; i++) {
            boolean ok = d.committed()[i].length > 0;
            for (int c = 0; c < d.committed()[i].length; c++, q++) {
                ok &= Arrays.equals(performedByMember[q], d.lists()[i]);
            }
            exact += ok ? 1 : 0;
        }
        return exact;
    }

    /** Members of the readout that performed anything, over the committed members only (the control is the last member). */
    static int performing(int[][] performedByMember, int committedMembers) {
        int p = 0;
        for (int q = 0; q < committedMembers; q++) {
            p += performedByMember[q].length > 0 ? 1 : 0;
        }
        return p;
    }

    static ListRecall.Readout[] readouts(Draw d, ListStore s) {
        return new ListRecall.Readout[] {new ListRecall.Readout(s.rows(d.chunks(), false), false), new ListRecall.Readout(s.rows(d.chunks(), true), false),
                                         new ListRecall.Readout(s.rows(d.chunks(), false), true)};
    }

    static ListRecall.Readout[] readouts(Draw d, float[] m) {
        return new ListRecall.Readout[] {new ListRecall.Readout(m, false), new ListRecall.Readout(new ListStore(d.items()).rows(d.chunks(), true), false), new ListRecall.Readout(m, true)};
    }

    static <T> List<T> parallel(int threads, List<Supplier<T>> tasks) throws Exception {
        var pool = Executors.newFixedThreadPool(threads);
        try {
            List<java.util.concurrent.Future<T>> fs = new ArrayList<>();
            for (var t : tasks) {
                fs.add(pool.submit(t::get));
            }
            List<T> out = new ArrayList<>();
            for (var f : fs) {
                out.add(f.get());
            }
            return out;
        } finally {
            pool.shutdown();
        }
    }

    static void append(Path p, String s) throws IOException {
        Files.writeString(p, s, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    static void say(Path out, String s) throws IOException {
        System.out.print(s);
        append(out, s);
    }

    static double maxAbsDiff(float[][][] a, float[][][] b, int readout) {
        double worst = 0;
        for (int m = 0; m < a[readout].length; m++) {
            for (int k = 0; k < a[readout][m].length; k++) {
                worst = Math.max(worst, Math.abs(a[readout][m][k] - b[readout][m][k]));
            }
        }
        return worst;
    }

    /** {@code dtRatio} samples of a finer run line up with the coarser run's: both record every quarter time unit. */
    static double maxAbsDiffAcross(float[][][] coarse, float[][][] fine, int readout, int items) {
        double worst = 0;
        int samples = Math.min(coarse[readout][0].length, fine[readout][0].length) / items;
        for (int m = 0; m < coarse[readout].length; m++) {
            for (int k = 0; k < samples * items; k++) {
                worst = Math.max(worst, Math.abs(coarse[readout][m][k] - fine[readout][m][k]));
            }
        }
        return worst;
    }

    // ------------------------------------------------------------------------------------------ assumption 8

    private record SplitRow(int spu, int seed, int members, int baselineVsSplitDiffer, int splitVsFusedDiffer, double dyM, double dyHeld, int exactSplit, int exactFused, int exactHeldSplit,
                            int exactHeldFused, int zeroSplit, int zeroFused, int unlearnedSplit, int unlearnedFused, SpikeRecall.Result split, SpikeRecall.Result fused) {}

    static void splitting(Path out, List<Draw> draws, int threads) throws Exception {
        Files.createDirectories(out);
        Path tsv = out.resolve("split.tsv"), txt = out.resolve("split.out");
        Files.writeString(tsv, "spu\tseed\tmembers\tshipped_vs_split_differ\tsplit_vs_fused_differ\tmax_dY_M\tmax_dY_held\texact_split\texact_fused\theld_split\theld_fused\tzeroM_perf_split\tzeroM_perf_fused\tunlearned_split\tunlearned_fused\n");
        Files.writeString(txt, "assumption 8: operator splitting of eq 3's term against the same term inside layer 6's step\n");
        List<SplitRow> all = new ArrayList<>();
        for (int spu : new int[] {2000, 4000}) {
            List<Supplier<SplitRow>> tasks = new ArrayList<>();
            for (Draw d : draws) {
                tasks.add(() -> splitDraw(d, spu));
            }
            for (SplitRow r : parallel(threads, tasks)) {
                all.add(r);
                append(tsv, String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%.3e\t%.3e\t%d\t%d\t%d\t%d\t%d\t%d\t%d\t%d%n", r.spu, r.seed, r.members, r.baselineVsSplitDiffer, r.splitVsFusedDiffer, r.dyM,
                                         r.dyHeld, r.exactSplit, r.exactFused, r.exactHeldSplit, r.exactHeldFused, r.zeroSplit, r.zeroFused, r.unlearnedSplit, r.unlearnedFused));
            }
        }
        for (int spu : new int[] {2000, 4000}) {
            int members = 0, shippedDiffer = 0, differ = 0, es = 0, ef = 0, hs = 0, hf = 0, zs = 0, zf = 0, us = 0, uf = 0, lists = 0;
            double dyM = 0, dyHeld = 0;
            for (SplitRow r : all) {
                if (r.spu != spu) {
                    continue;
                }
                members += r.members;
                shippedDiffer += r.baselineVsSplitDiffer;
                differ += r.splitVsFusedDiffer;
                es += r.exactSplit;
                ef += r.exactFused;
                hs += r.exactHeldSplit;
                hf += r.exactHeldFused;
                zs += r.zeroSplit;
                zf += r.zeroFused;
                us += r.unlearnedSplit;
                uf += r.unlearnedFused;
                dyM = Math.max(dyM, r.dyM);
                dyHeld = Math.max(dyHeld, r.dyHeld);
                lists += LISTS;
            }
            say(txt, String.format(Locale.ROOT, "%d steps per unit: %d members cued (8 draws, the committed chunks and one unlearned control each); the shipped recall and the SPLIT variant performed differently in %d;%n"
                                                + "  SPLIT and FUSED performed differently in %d (over the M, M = 0 and held-noise readouts); exact lists of %d: split %d, fused %d; held noise: split %d, fused %d;%n"
                                                + "  M = 0 cues performing: split %d, fused %d; unlearned chunk performing: split %d, fused %d;%n"
                                                + "  largest |Y split - Y fused| over every sampled quarter unit, item and member: %.3e (M), %.3e (held noise)%n", spu, members, shippedDiffer, differ, lists, es, ef, hs, hf, zs, zf,
                                   us, uf, dyM, dyHeld));
        }
        // the step's own discretisation error, against which the splitting difference reads
        double splitAcross = 0, fusedAcross = 0, mixedAcross = 0;
        int acrossDiffer = 0;
        for (Draw d : draws) {
            SplitRow a = all.stream().filter(r -> r.spu == 2000 && r.seed == d.seed()).findFirst().orElseThrow();
            SplitRow b = all.stream().filter(r -> r.spu == 4000 && r.seed == d.seed()).findFirst().orElseThrow();
            // samples: 2000 per unit samples every 500 steps, 4000 every 1000 steps: the same quarter units
            splitAcross = Math.max(splitAcross, maxAbsDiff(a.split.y(), b.split.y(), 0));
            fusedAcross = Math.max(fusedAcross, maxAbsDiff(a.fused.y(), b.fused.y(), 0));
            mixedAcross = Math.max(mixedAcross, maxAbsDiff(a.split.y(), b.fused.y(), 0));
            for (int q = 0; q < a.split.performed()[0].length; q++) {
                acrossDiffer += Arrays.equals(a.split.performed()[0][q], b.split.performed()[0][q]) && Arrays.equals(a.fused.performed()[0][q], b.fused.performed()[0][q]) ? 0 : 1;
            }
        }
        say(txt, String.format(Locale.ROOT, "dt halved (2000 against 4000 steps per unit), M readout: largest |Y(2000) - Y(4000)| split %.3e, fused %.3e; split at 2000 against fused at 4000 %.3e; "
                                            + "members whose performed sequence changed with the step: %d%n", splitAcross, fusedAcross, mixedAcross, acrossDiffer));
    }

    static long trialSeed(long drawSeed) { return SeedStreams.listRecallTrialSeed(drawSeed); }

    private static SplitRow splitDraw(Draw d, int spu) {
        var r = ListRecall.standard(MotorParams.working()).withSteps(spu);
        ListStore s = d.store();
        int[] members = members(d);
        var ro = readouts(d, s);
        long seed = trialSeed(d.seed());
        int[][][] shipped = r.run(d.frozen(), members, ro, seed);
        var split = SpikeRecall.run(r, d.frozen(), members, ro, seed, SpikeRecall.Drive.SPLIT, SpikeRecall.CueForm.SHUNT, spu / 4);
        var fused = SpikeRecall.run(r, d.frozen(), members, ro, seed, SpikeRecall.Drive.FUSED, SpikeRecall.CueForm.SHUNT, spu / 4);
        int committed = members.length - 1, shippedDiffer = 0, differ = 0;
        for (int q = 0; q < ro.length; q++) {
            for (int m = 0; m < members.length; m++) {
                shippedDiffer += Arrays.equals(shipped[q][m], split.performed()[q][m]) ? 0 : 1;
                differ += Arrays.equals(split.performed()[q][m], fused.performed()[q][m]) ? 0 : 1;
            }
        }
        return new SplitRow(spu, d.seed(), members.length, shippedDiffer, differ, maxAbsDiff(split.y(), fused.y(), 0), maxAbsDiff(split.y(), fused.y(), 2), exactLists(d, split.performed()[0]),
                            exactLists(d, fused.performed()[0]), exactLists(d, split.performed()[2]), exactLists(d, fused.performed()[2]), performing(split.performed()[1], committed),
                            performing(fused.performed()[1], committed), split.performed()[0][committed].length > 0 ? 1 : 0, fused.performed()[0][committed].length > 0 ? 1 : 0, split, fused);
    }

    // ------------------------------------------------------------------------------------------ assumption 7

    static final float[] CUES = {1e-9f, 1e-8f, 1e-7f, 3e-7f, 1e-6f, 3e-6f, 1e-5f, 1e-3f, 1f, 100f};

    private record CueRow(String form, float cue, int seed, int exact, int held, int zero, int unlearned) {}

    static void cueForm(Path out, List<Draw> draws, int threads) throws Exception {
        Files.createDirectories(out);
        Path tsv = out.resolve("cue.tsv"), txt = out.resolve("cue.out");
        Files.writeString(tsv, "form\tcue_input\tseed\texact\theld\tzeroM_perf\tunlearned_perf\n");
        Files.writeString(txt, "assumption 7: the form of the cue's input to eq 6, 80 lists (seeds 11 to 18), the cue held 15 units\n");
        List<Supplier<List<CueRow>>> tasks = new ArrayList<>();
        for (Draw d : draws) {
            tasks.add(() -> cueDraw(d));
        }
        List<CueRow> all = new ArrayList<>();
        for (List<CueRow> rows : parallel(threads, tasks)) {
            all.addAll(rows);
        }
        for (CueRow r : all) {
            append(tsv, String.format(Locale.ROOT, "%s\t%g\t%d\t%d\t%d\t%d\t%d%n", r.form, r.cue, r.seed, r.exact, r.held, r.zero, r.unlearned));
        }
        say(txt, String.format(Locale.ROOT, "%-10s %-9s %12s %12s %16s %20s%n", "form", "cue I", "exact of 80", "held of 80", "M = 0 performing", "unlearned performing (of 8 draws)"));
        for (SpikeRecall.CueForm f : SpikeRecall.CueForm.values()) {
            for (float c : CUES) {
                int ex = 0, he = 0, ze = 0, un = 0;
                for (CueRow r : all) {
                    if (r.form.equals(f.name()) && r.cue == c) {
                        ex += r.exact;
                        he += r.held;
                        ze += r.zero;
                        un += r.unlearned;
                    }
                }
                say(txt, String.format(Locale.ROOT, "%-10s %-9g %12d %12d %16d %20d%n", f, c, ex, he, ze, un));
            }
        }
    }

    private static List<CueRow> cueDraw(Draw d) {
        var base = ListRecall.standard(MotorParams.working());
        ListStore s = d.store();
        int[] members = members(d);
        var ro = readouts(d, s);
        int committed = members.length - 1;
        List<CueRow> rows = new ArrayList<>();
        for (SpikeRecall.CueForm f : SpikeRecall.CueForm.values()) {
            for (float c : CUES) {
                var res = SpikeRecall.run(base.withCue(c, 15f), d.frozen(), members, ro, trialSeed(d.seed()), SpikeRecall.Drive.SPLIT, f, base.stepsPerUnit());
                rows.add(new CueRow(f.name(), c, d.seed(), exactLists(d, res.performed()[0]), exactLists(d, res.performed()[2]), performing(res.performed()[1], committed),
                                    res.performed()[0][committed].length > 0 ? 1 : 0));
            }
        }
        return rows;
    }

    /**
     * The cue forms act on the field: per form, at a cue inside the edge (1e-6) and at the standard cue, the largest c of the cued cell and the smallest c
     * of any other cell over the run, averaged over the committed chunks cued, and the lists replayed. The spike's counts alone would be the same if a
     * form did nothing; this is the check that they differ.
     */
    static void cueCheck(Path out, List<Draw> draws, int threads) throws Exception {
        Files.createDirectories(out);
        Path txt = out.resolve("cue-trace.out");
        Files.writeString(txt, "assumption 7: what each form does to c (largest c of the cued cell, smallest c of any other cell, over the run, mean over the committed chunks cued)\n");
        List<Supplier<List<String>>> tasks = new ArrayList<>();
        for (Draw d : draws) {
            tasks.add(() -> {
                var base = ListRecall.standard(MotorParams.working());
                int[] members = members(d);
                var ro = readouts(d, d.store());
                List<String> lines = new ArrayList<>();
                for (SpikeRecall.CueForm f : SpikeRecall.CueForm.values()) {
                    for (float c : new float[] {1e-6f, 1f}) {
                        var res = SpikeRecall.run(base.withCue(c, 15f), d.frozen(), members, ro, trialSeed(d.seed()), SpikeRecall.Drive.SPLIT, f, base.stepsPerUnit());
                        double hi = 0, lo = 0;
                        int k = members.length - 1;
                        for (int q = 0; q < k; q++) {
                            hi += res.cuedMax()[q];
                            lo += res.otherMin()[q];
                        }
                        lines.add(String.format(Locale.ROOT, "%s\t%g\t%d\t%.6g\t%.6g\t%d", f, c, d.seed(), hi / k, lo / k, exactLists(d, res.performed()[0])));
                    }
                }
                return lines;
            });
        }
        List<List<String>> all = parallel(threads, tasks);
        say(txt, String.format(Locale.ROOT, "%-10s %-9s %14s %18s %12s%n", "form", "cue I", "max c cued", "min c of others", "exact of 80"));
        for (SpikeRecall.CueForm f : SpikeRecall.CueForm.values()) {
            for (float c : new float[] {1e-6f, 1f}) {
                double hi = 0, lo = 0;
                int ex = 0, cnt = 0;
                for (var lines : all) {
                    for (String l : lines) {
                        String[] t = l.split("\t");
                        if (t[0].equals(f.name()) && Float.parseFloat(t[1]) == c) {
                            hi += Double.parseDouble(t[3]);
                            lo += Double.parseDouble(t[4]);
                            ex += Integer.parseInt(t[5]);
                            cnt++;
                        }
                    }
                }
                say(txt, String.format(Locale.ROOT, "%-10s %-9g %14.6g %18.6g %12d%n", f, c, hi / cnt, lo / cnt, ex));
            }
        }
    }

    // ------------------------------------------------------------------------------------------ assumption 10

    /**
     * The rows of the draw's lists learned in list order (the learner's presentation order) in one circuit, eq 3's term off. With {@code reset}
     * each presentation starts from rest (the store as shipped); without it the item layers' activity, working memory and the chunk layer, carry over
     * from the end of the previous presentation. {@code [list][item]}, the gate-weighted time average of Y over the presentation, as {@link ListStore}.
     */
    static float[][] presentInOrder(Draw d, boolean reset) {
        int n = d.items(), k = d.lists().length;
        int[][] sets = new int[k][];
        for (int i = 0; i < k; i++) {
            sets[i] = d.lists()[i].clone();
            Arrays.sort(sets[i]);
        }
        var desc = ListParseDescription.of(n, sets, ListParseParams.published().withTopDown(false));
        var circuit = new ListParseKitCircuit(desc, 1);
        circuit.reset();
        int spu = ListRecallSpikeBridge.STORE_STEPS;
        float[][] rows = new float[k][];
        for (int i = 0; i < k; i++) {
            if (reset) {
                circuit.reset();
            }
            var protocol = new ListParseProtocol(d.lists()[i], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu);
            float dt = protocol.dt();
            long to = Math.round(5.0 * d.lists()[i].length * spu); // the study's window: the presentation, from the first onset
            float[] m = new float[n], lo = new float[n];
            long open = 0;
            for (long s = 0; s < to; s++) {
                protocol.write(s, circuit.input(), n, 0, 1);
                open++;
                float rate = 1f / open;
                for (int j = 0; j < n; j++) { // ListStore.outstar: M += rate (Y - M), Kahan-compensated
                    float inc = rate * (circuit.y(j, 0) - m[j]) - lo[j];
                    float t = m[j] + inc;
                    lo[j] = (t - m[j]) - inc;
                    m[j] = t;
                }
                circuit.step(dt);
            }
            rows[i] = m;
            for (int j = 0; j < n; j++) {
                m[j] = Math.max(m[j], 1e-12f); // ListStore.TAP_FLOOR
            }
        }
        return rows;
    }

    private record CarryRow(int seed, int list, int length, int chunks, double absMaxVsRest, double relVsRest, double loopVsStore, boolean exactRest, boolean exactCarry, String carried) {}

    static void carryOver(Path out, List<Draw> draws, int threads) throws Exception {
        Files.createDirectories(out);
        Path tsv = out.resolve("carry.tsv"), txt = out.resolve("carry.out");
        Files.writeString(tsv, "seed\tlist\tlength\tchunks\tabs_max_row_diff\trel_to_largest_tap\tlooped_rest_vs_store\texact_rest\texact_carry\tcarry_performed\n");
        Files.writeString(txt, "assumption 10: the store with working memory and chunks carried over between presentations, eq 3's term off, lists in training order\n");
        List<Supplier<List<CarryRow>>> tasks = new ArrayList<>();
        for (Draw d : draws) {
            tasks.add(() -> carryDraw(d));
        }
        List<CarryRow> all = new ArrayList<>();
        for (List<CarryRow> rows : parallel(threads, tasks)) {
            all.addAll(rows);
        }
        int exactRest = 0, exactCarry = 0, tight = 0;
        double worstAbs = 0, worstRel = 0, worstLoop = 0;
        for (CarryRow r : all) {
            append(tsv, String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%.3e\t%.3e\t%.3e\t%b\t%b\t%s%n", r.seed, r.list, r.length, r.chunks, r.absMaxVsRest, r.relVsRest, r.loopVsStore, r.exactRest, r.exactCarry,
                                     r.carried));
            exactRest += r.exactRest ? 1 : 0;
            exactCarry += r.exactCarry ? 1 : 0;
            tight += r.absMaxVsRest <= 4e-3 ? 1 : 0;
            worstAbs = Math.max(worstAbs, r.absMaxVsRest);
            worstRel = Math.max(worstRel, r.relVsRest);
            worstLoop = Math.max(worstLoop, r.loopVsStore);
        }
        say(txt, String.format(Locale.ROOT, "%d lists in 8 draws: exact from rest %d, exact with carry-over %d; rows within 4e-3 of the from-rest rows (largest tap difference, absolute): %d lists;%n"
                                            + "  worst absolute row difference %.3e, worst relative to the row's largest tap %.3e; the looped from-rest rows differ from ListStore's by at most %.3e%n", all.size(), exactRest,
                               exactCarry, tight, worstAbs, worstRel, worstLoop));
    }

    private static List<CarryRow> carryDraw(Draw d) {
        var r = ListRecall.standard(MotorParams.working());
        ListStore s = d.store();
        float[][] rest = presentInOrder(d, true), carry = presentInOrder(d, false);
        float[] mRest = s.rows(d.chunks(), false), mCarry = mRest.clone();
        int n = d.items();
        for (int i = 0; i < d.lists().length; i++) {
            for (int j : d.committed()[i]) {
                System.arraycopy(carry[i], 0, mCarry, j * n, n);
            }
        }
        int[] members = members(d);
        var ro = new ListRecall.Readout[] {new ListRecall.Readout(mRest, false), new ListRecall.Readout(mCarry, false), new ListRecall.Readout(mCarry, true)};
        var res = SpikeRecall.run(r, d.frozen(), members, ro, trialSeed(d.seed()), SpikeRecall.Drive.SPLIT, SpikeRecall.CueForm.SHUNT, r.stepsPerUnit());
        List<CarryRow> rows = new ArrayList<>();
        int q = 0;
        for (int i = 0; i < d.lists().length; i++) {
            double abs = 0, loop = 0, top = 0;
            for (int j = 0; j < n; j++) {
                abs = Math.max(abs, Math.abs(carry[i][j] - rest[i][j]));
                top = Math.max(top, rest[i][j]);
            }
            for (int c = 0; c < d.committed()[i].length; c++) {
                float[] ref = s.row(d.committed()[i][c]);
                for (int j = 0; j < n; j++) {
                    loop = Math.max(loop, Math.abs(rest[i][j] - ref[j]));
                }
            }
            boolean exactRest = d.committed()[i].length > 0, exactCarry = exactRest;
            StringBuilder performed = new StringBuilder();
            for (int c = 0; c < d.committed()[i].length; c++, q++) {
                exactRest &= Arrays.equals(res.performed()[0][q], d.lists()[i]);
                exactCarry &= Arrays.equals(res.performed()[1][q], d.lists()[i]);
                performed.append(Arrays.toString(res.performed()[1][q])).append(' ');
            }
            rows.add(new CarryRow(d.seed(), i, d.lists()[i].length, d.committed()[i].length, abs, abs / top, loop, exactRest, exactCarry, Arrays.toString(d.lists()[i]) + "->" + performed));
        }
        return rows;
    }

    static void suite6(Path out, int threads) throws Exception {
        long t0 = System.nanoTime();
        List<Draw> draws = ListRecallSpikeBridge.trainAll(6, LISTS, SEEDS, threads);
        System.out.printf(Locale.ROOT, "trained %d draws in %.0f s, %d unsettled%n", draws.size(), (System.nanoTime() - t0) / 1e9, draws.stream().filter(d -> !d.settled()).count());
        for (String name : new String[] {"a8-splitting", "a7-cue-form", "a10-carry-over"}) {
            Path dir = out.resolve(name);
            long t1 = System.nanoTime();
            try {
                switch (name) {
                    case "a8-splitting" -> splitting(dir, draws, threads);
                    case "a7-cue-form" -> cueForm(dir, draws, threads);
                    default -> carryOver(dir, draws, threads);
                }
            } catch (Exception | Error e) { // one spike's failure must not cost the others their run
                Files.createDirectories(dir);
                append(dir.resolve("FAILED.txt"), e + "\n");
                e.printStackTrace();
            }
            System.out.printf(Locale.ROOT, "%s took %.0f s%n", name, (System.nanoTime() - t1) / 1e9);
        }
    }

    /** The two spikes of {@link #suite6} that its wall-clock cap cut short or left unverified: assumption 10, and the check that the cue forms act on c. */
    static void suite6b(Path out, int threads) throws Exception {
        List<Draw> draws = ListRecallSpikeBridge.trainAll(6, LISTS, SEEDS, threads);
        System.out.printf(Locale.ROOT, "trained %d draws, %d unsettled%n", draws.size(), draws.stream().filter(d -> !d.settled()).count());
        long t0 = System.nanoTime();
        carryOver(out.resolve("a10-carry-over"), draws, threads);
        System.out.printf(Locale.ROOT, "a10-carry-over took %.0f s%n", (System.nanoTime() - t0) / 1e9);
        t0 = System.nanoTime();
        cueCheck(out.resolve("a7-cue-form"), draws, threads);
        System.out.printf(Locale.ROOT, "a7 cue check took %.0f s%n", (System.nanoTime() - t0) / 1e9);
    }

    // ------------------------------------------------------------------------------------------ assumption 11

    static void field(Path out, int n, int threads, int[] seeds) throws Exception {
        Files.createDirectories(out);
        Path tsv = out.resolve("field.tsv"), txt = out.resolve("field.out");
        Files.writeString(tsv, "seed\tn\tchunks_in_field\tlists\tpasses\tsettled\tcommitted_chunks\trecognized\texact\texact_held\tzeroM_perf\tunlearned_perf\ttrain_s\tscore_s\tmisses\n");
        Files.writeString(txt, String.format(Locale.ROOT, "assumption 11: the bar's protocol at n = %d items, %d lists of 2 to 5 per draw, seeds %s%n", n, LISTS, Arrays.toString(seeds)));
        var pool = Executors.newFixedThreadPool(threads);
        try {
            var cs = new ExecutorCompletionService<String[]>(pool);
            for (int seed : seeds) {
                cs.submit(() -> {
                    long t0 = System.nanoTime();
                    Draw d = ListRecallSpikeBridge.train(n, LISTS, seed);
                    long t1 = System.nanoTime();
                    var sc = d.score(ListRecall.standard(MotorParams.working()), d.store());
                    long t2 = System.nanoTime();
                    int chunks = 0;
                    for (int[] c : d.committed()) {
                        chunks += c.length;
                    }
                    StringBuilder miss = new StringBuilder();
                    for (int i = 0; i < d.lists().length; i++) {
                        if (!sc.exactByList()[i]) {
                            miss.append(Arrays.toString(d.lists()[i])).append("->").append(Arrays.deepToString(sc.performed()[i])).append(' ');
                        }
                    }
                    String line = String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%b\t%d\t%d\t%d\t%d\t%d\t%d\t%.0f\t%.0f\t%s%n", seed, n, d.chunks(), sc.lists(), d.passes(), d.settled(), chunks, d.recognized(),
                                                sc.exact(), sc.held(), sc.zeroPerforming(), sc.unlearnedPerforming(), (t1 - t0) / 1e9, (t2 - t1) / 1e9, miss);
                    return new String[] {line, sc.lists() + " " + sc.exact() + " " + sc.held() + " " + (d.settled() ? 0 : 1) + " " + sc.zeroPerforming() + " " + sc.unlearnedPerforming() + " " + d.passes() + " "
                                                + chunks};
                });
            }
            long lists = 0, exact = 0, held = 0, unsettled = 0, zero = 0, unlearned = 0, chunks = 0;
            int maxPasses = 0;
            for (int q = 0; q < seeds.length; q++) {
                String[] res = cs.take().get();
                append(tsv, res[0]);
                System.out.print(res[0]);
                String[] c = res[1].split(" ");
                lists += Long.parseLong(c[0]);
                exact += Long.parseLong(c[1]);
                held += Long.parseLong(c[2]);
                unsettled += Long.parseLong(c[3]);
                zero += Long.parseLong(c[4]);
                unlearned += Long.parseLong(c[5]);
                maxPasses = Math.max(maxPasses, Integer.parseInt(c[6]));
                chunks += Long.parseLong(c[7]);
            }
            var w = TestStats.wilson(exact, lists, Z95);
            say(txt, String.format(Locale.ROOT, "n = %d: %d of %d lists exact (%s at z %.2f), held noise %d of %d; %d draws of %d at the cap of 40 passes (unsettled), most passes %d; committed chunks %d (%.1f per draw); "
                                                + "M = 0 cues performing %d; unlearned-chunk cues performing %d%n", n, exact, lists, w, Z95, held, lists, unsettled, seeds.length, maxPasses, chunks, (double) chunks / seeds.length, zero,
                                   unlearned));
            say(txt, String.format(Locale.ROOT, "falsifier (exact below 95%% of lists, or more than 1 draw unsettled): %s%n", exact < 0.95 * lists || unsettled > 1 ? "FIRED" : "did not fire"));
        } finally {
            pool.shutdown();
        }
    }

    public static void main(String[] a) throws Exception {
        switch (a[0]) {
            case "suite6" -> suite6(Path.of(a[1]), Integer.parseInt(a[2]));
            case "suite6b" -> suite6b(Path.of(a[1]), Integer.parseInt(a[2]));
            case "field" -> field(Path.of(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]), Arrays.stream(a, 4, a.length).mapToInt(Integer::parseInt).toArray());
            case "lists" -> {
                int n = Integer.parseInt(a[1]), k = Integer.parseInt(a[2]), seed0 = Integer.parseInt(a[3]), count = Integer.parseInt(a[4]);
                for (int seed = seed0; seed < seed0 + count; seed++) {
                    System.out.println(seed + "\t" + Arrays.deepToString(ListRecallSpikeBridge.lists(n, k, seed)).replace("\t", ""));
                }
            }
            default -> throw new IllegalArgumentException("unknown mode " + a[0]);
        }
    }
}
