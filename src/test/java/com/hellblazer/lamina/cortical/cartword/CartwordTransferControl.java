// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.hellblazer.lamina.cortical.pathway.SparseRows;

/**
 * Scratch positive control for the transfer probe (docs/cartword/capability/README.md, "Transfer probe"): can the word chunk
 * overtake a rival that leads at the final item's onset once the two things the record says hold the rival are removed?
 * At the final onset, and until the horizon, (1) the rival's top-down row of M = W^T is zeroed and (2) the word chunk's C^L is
 * clamped at max(C^L, 0) after every step. Four conditions: neither, both, cut only, clamp only.
 *
 * <p>Protocol: item 1 on [0, 50), random noise on [50, 100), silence, the final item for 50 ms at the onset; onsets 100, 130,
 * 160 ms; horizon 600 ms; words alternate; one circuit per trial (the weights are shared across a batch, so a per-trial cut
 * needs its own circuit). Run: {@code CartwordTransferControl [TRIALS] [SETTINGS] [OUTFILE]}.
 */
public final class CartwordTransferControl {

    static final float[] ONSETS = {100f, 130f, 160f};
    static final float HORIZON = 600f;
    static final int NONE = 0, BOTH = 1, CUT = 2, CLAMP = 3;
    static final String[] CONDITION = {"neither", "both", "cut only", "clamp only"};
    static final int N = ChunkCode.ITEMS, C = ChunkCode.CHUNKS;

    /** What one trial showed in one condition. */
    record Result(int rival, float rivalAtOnset, float wordAtOnset, boolean rivalLed, boolean wordEverLargest,
                  boolean wordEverLargestAbove, boolean wordLargestAtHorizon, boolean wordLargestAboveAtHorizon,
                  float marginAtHorizon, float wordAtHorizon, float rivalAtHorizon) {}

    static CartwordCapability.Trial trial(int i, float onset) {
        CartwordCapability.Trial t = new CartwordCapability.Trial();
        t.word = i % 2;
        t.noise = CartwordCapability.Noise.RANDOM;
        int[] w = CartwordCapability.WORDS[t.word];
        t.segments.add(new CartwordProtocol.Segment(0, 50, w[0]));
        t.segments.add(new CartwordProtocol.Segment(50, 100, CartwordProtocol.NOISE));
        t.segments.add(new CartwordProtocol.Segment(onset, onset + 50, w[2]));
        t.noiseFrom = 50;
        t.noiseTo = 100;
        t.finalOnset = onset;
        t.noiseSeed = new SplittableRandom(CartwordCapability.seedFor("XFER", i)).nextLong();
        return t;
    }

    /** The top-down weights M = W^T of the circuit, target item i's taps over source chunks, shared with the kernel. */
    static SparseRows topDownWeights(CartwordCircuit c) {
        SparseRows m = c.upper().sums()[0].byTarget(); // the first sum of the upper module is eq 13's top-down sum
        if (m.rows() != N || m.cols() != C) throw new IllegalStateException("sums()[0] is not the top-down sum");
        return m;
    }

    /** Zeroes row {@code rival} of M (the rival chunk's weights to every item), in place, as the kernel's own array. */
    static int cutRow(CartwordCircuit c, int rival) {
        SparseRows m = topDownWeights(c);
        int cut = 0;
        for (int i = 0; i < m.rows(); i++) {
            for (int p = m.start()[i]; p < m.start()[i + 1]; p++) {
                if (m.column()[p] == rival) {
                    m.value()[p] = 0f;
                    cut++;
                }
            }
        }
        return cut;
    }

    static Result run(CartwordCapability.Setting s, int i, float onset, int condition) {
        CartwordCapability.Trial t = trial(i, onset);
        CartwordCircuit c = s.circuit().apply(1);
        t.begin();
        int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
        long steps = (long) (HORIZON * spm);
        int word = CartwordCapability.chunkOf(t.word);
        boolean doCut = condition == BOTH || condition == CUT, doClamp = condition == BOTH || condition == CLAMP;
        float gammaL = s.gammaL();
        int rival = -1;
        float rivalAtOnset = Float.NaN, wordAtOnset = Float.NaN;
        boolean rivalLed = false, everLargest = false, everLargestAbove = false;
        boolean onsetSeen = false;
        int cutTaps = -1;
        for (long step = 0; step < steps; step++) {
            float ms = (float) ((double) step / spm);
            if (!onsetSeen && ms >= onset) {
                onsetSeen = true;
                int lead = argmax(c, -1);
                wordAtOnset = c.upperAt(CartwordCircuit.CL + word, 0);
                rival = argmax(c, word); // the largest C^L other than the word chunk
                rivalAtOnset = c.upperAt(CartwordCircuit.CL + rival, 0);
                rivalLed = lead != word;
                if (!rivalLed && condition != NONE) return null; // only trials where the rival led are scored
                if (doCut) cutTaps = cutRow(c, rival);
            }
            t.write(ms, s.amplitude(), c.input(), 0, 1);
            c.step(CartwordProtocol.DT);
            if (onsetSeen) {
                if (doClamp) {
                    float[] up = c.upper().state();
                    int slot = (CartwordCircuit.CL + word) * c.batch(); // batch 1: member 0
                    if (up[slot] < 0f) up[slot] = 0f;
                }
                float w = c.upperAt(CartwordCircuit.CL + word, 0);
                int top = argmax(c, -1);
                if (top == word) {
                    everLargest = true;
                    if (w > gammaL) everLargestAbove = true;
                }
            }
        }
        if (doCut && cutTaps <= 0) throw new IllegalStateException("no taps cut for rival " + rival);
        float w = c.upperAt(CartwordCircuit.CL + word, 0), r = c.upperAt(CartwordCircuit.CL + rival, 0);
        boolean largest = argmax(c, -1) == word;
        return new Result(rival, rivalAtOnset, wordAtOnset, rivalLed, everLargest, everLargestAbove, largest,
                          largest && w > gammaL, w - r, w, r);
    }

    /** The chunk with the largest C^L, skipping {@code skip} (-1: none). */
    static int argmax(CartwordCircuit c, int skip) {
        int a = -1;
        for (int j = 0; j < C; j++) {
            if (j == skip) continue;
            if (a < 0 || c.upperAt(CartwordCircuit.CL + j, 0) > c.upperAt(CartwordCircuit.CL + a, 0)) a = j;
        }
        return a;
    }

    static double median(List<Float> v) {
        if (v.isEmpty()) return Double.NaN;
        float[] a = new float[v.size()];
        for (int k = 0; k < a.length; k++) a[k] = v.get(k);
        Arrays.sort(a);
        return a.length % 2 == 1 ? a[a.length / 2] : 0.5 * (a[a.length / 2 - 1] + a[a.length / 2]);
    }


    /** Diagnostic: one trial's rival, items and top-down input every 50 ms after onset, per condition. {@code -Ddiag=D:130:TRIAL}. */
    static void diagnose(String spec) {
        String[] a = spec.split(":");
        CartwordCapability.Setting s = CartwordCapability.named(a[0]);
        float onset = Float.parseFloat(a[1]);
        int i = Integer.parseInt(a[2]);
        for (int condition = 0; condition < 4; condition++) {
            CartwordCapability.Trial t = trial(i, onset);
            CartwordCircuit c = s.circuit().apply(1);
            t.begin();
            int spm = Math.round(1f / (CartwordProtocol.DT * CartwordProtocol.MS_PER_UNIT));
            int word = CartwordCapability.chunkOf(t.word), rival = -1;
            boolean doCut = condition == BOTH || condition == CUT, doClamp = condition == BOTH || condition == CLAMP;
            System.out.println("== " + CONDITION[condition] + " trial " + i + " word chunk " + (word + 1));
            for (long step = 0; step < (long) (HORIZON * spm); step++) {
                float ms = (float) ((double) step / spm);
                if (rival < 0 && ms >= onset) {
                    rival = argmax(c, word);
                    if (doCut) System.out.println("cut taps " + cutRow(c, rival) + " rival chunk " + (rival + 1));
                    else System.out.println("rival chunk " + (rival + 1));
                }
                t.write(ms, s.amplitude(), c.input(), 0, 1);
                c.step(CartwordProtocol.DT);
                if (rival >= 0 && doClamp) {
                    float[] up = c.upper().state();
                    int slot = CartwordCircuit.CL + word;
                    if (up[slot] < 0f) up[slot] = 0f;
                }
                if (rival >= 0 && (step + 1) % (50L * spm) == 0 || (rival >= 0 && (step + 1) == (long) (onset * spm) + 1)) {
                    StringBuilder b = new StringBuilder(String.format("%4d ms word %.3f rival %.3f ZLrival %.3f | C^L", (step + 1) / spm,
                            c.upperAt(CartwordCircuit.CL + word, 0), c.upperAt(CartwordCircuit.CL + rival, 0), c.upperAt(CartwordCircuit.ZL + rival, 0)));
                    for (int j = 0; j < C; j++) b.append(String.format(" %.2f", c.upperAt(CartwordCircuit.CL + j, 0)));
                    b.append(" | X");
                    for (int k = 0; k < N; k++) b.append(String.format(" %.3f", c.upperAt(CartwordCircuit.X + k, 0)));
                    b.append(" | C^I");
                    for (int k = 0; k < N; k++) b.append(String.format(" %.3f", c.lowerAt(CartwordCircuit.CI + k, 0)));
                    b.append(" | td");
                    for (int k = 0; k < N; k++) b.append(String.format(" %.3f", c.upper().scratch()[CartwordCircuit.S_TD + k]));
                    b.append(String.format(" | b_J word %.4f rival %.4f, m_J word %.4f rival %.4f",
                            c.upper().scratch()[CartwordCircuit.S_BJ + word], c.upper().scratch()[CartwordCircuit.S_BJ + rival],
                            c.upper().scratch()[CartwordCircuit.S_M + word], c.upper().scratch()[CartwordCircuit.S_M + rival]));
                    System.out.println(b);
                }
            }
        }
    }

    /** Check: the leader at onset and the end state of {@code neither} against CartwordCapability.run on the same trials. {@code -Dcheck=D:130}. */
    static void check(String spec) {
        String[] a = spec.split(":");
        CartwordCapability.Setting s = CartwordCapability.named(a[0]);
        float onset = Float.parseFloat(a[1]);
        int mismatchLead = 0, mismatchEnd = 0, n = 0;
        for (int i = 0; i < 100; i++) {
            CartwordCapability.Obs o = CartwordCapability.run(s, new CartwordCapability.Trial[] {trial(i, onset)}, HORIZON, false)[0];
            Result r = run(s, i, onset, NONE);
            int w = CartwordCapability.chunkOf(i % 2);
            n++;
            float wordEnd = o.clEnd[w];
            if (Math.abs(wordEnd - r.wordAtHorizon()) > 1e-6f) mismatchEnd++;
            int lead = o.leadAtFinal;
            boolean harnessRivalLed = lead != w;
            boolean listRivalLed = r.rivalLed() && r.rival() >= N;
            if (harnessRivalLed && !r.rivalLed()) mismatchLead++; // the harness's 6/7 lead is a rival while mine says the word leads
            if (listRivalLed && !harnessRivalLed) mismatchLead++;
        }
        System.out.println("check " + spec + ": " + n + " trials, word C^L at horizon differs from CartwordCapability.run in " + mismatchEnd
                           + ", leader at onset differs in " + mismatchLead);
    }

    public static void main(String[] args) throws Exception {
        if (System.getProperty("check") != null) {
            check(System.getProperty("check"));
            return;
        }
        if (System.getProperty("diag") != null) {
            diagnose(System.getProperty("diag"));
            return;
        }
        int trials = args.length > 0 ? Integer.parseInt(args[0]) : 100;
        String[] settings = (args.length > 1 ? args[1] : "D,A,P").split(",");
        Path out = Path.of(args.length > 2 ? args[2] : "lab-out/donor3/out.txt");
        int threads = Integer.getInteger("threads", 8);
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        List<String> lines = new ArrayList<>();
        lines.add("# CartwordTransferControl: trials per condition " + trials + ", horizon " + HORIZON + " ms, onsets "
                  + Arrays.toString(ONSETS));
        lines.add("# rival: any = the largest C^L other than the word chunk's, list = that chunk is a list chunk (6 or 7); n = trials where the rival leads at onset; ever = word chunk is the largest C^L at some step after onset;"
                  + " ever>g = the same with C^L above gamma_L; end = word largest at the horizon; end>g = and above gamma_L;"
                  + " margin = median of (word - onset-rival) C^L at the horizon; wordEnd, rivalEnd = their median C^L at the horizon");
        lines.add("setting\tonset\tcondition\trival\tn\tever\tever>g\tend\tend>g\tmargin\twordEnd\trivalEnd\twordAtOnset(med)\trivalAtOnset(med)");
        try {
            for (String name : settings) {
                CartwordCapability.Setting s = CartwordCapability.named(name);
                for (float onset : ONSETS) {
                    long t0 = System.nanoTime();
                    // the neither run decides which trials the rival leads; the other conditions rerun those trials
                    List<Future<Result[]>> fs = new ArrayList<>();
                    for (int i = 0; i < trials; i++) {
                        final int ti = i;
                        fs.add(ex.submit(() -> {
                            Result[] r = new Result[4];
                            r[NONE] = run(s, ti, onset, NONE);
                            if (r[NONE].rivalLed()) {
                                for (int cnd = 1; cnd < 4; cnd++) r[cnd] = run(s, ti, onset, cnd);
                            }
                            return r;
                        }));
                    }
                    Result[][] all = new Result[trials][];
                    for (int i = 0; i < trials; i++) all[i] = fs.get(i).get();
                    for (int subset = 0; subset < 2; subset++) for (int cnd = 0; cnd < 4; cnd++) {
                        int n = 0, ever = 0, everA = 0, end = 0, endA = 0;
                        List<Float> margin = new ArrayList<>(), wEnd = new ArrayList<>(), rEnd = new ArrayList<>(),
                                    wOn = new ArrayList<>(), rOn = new ArrayList<>();
                        for (int i = 0; i < trials; i++) {
                            Result r = all[i][cnd];
                            if (r == null || !all[i][NONE].rivalLed() || (subset == 1 && all[i][NONE].rival() < N)) continue;
                            if (r.rival() != all[i][NONE].rival()) throw new IllegalStateException("rival differs across conditions");
                            n++;
                            if (r.wordEverLargest()) ever++;
                            if (r.wordEverLargestAbove()) everA++;
                            if (r.wordLargestAtHorizon()) end++;
                            if (r.wordLargestAboveAtHorizon()) endA++;
                            margin.add(r.marginAtHorizon());
                            wEnd.add(r.wordAtHorizon());
                            rEnd.add(r.rivalAtHorizon());
                            wOn.add(r.wordAtOnset());
                            rOn.add(r.rivalAtOnset());
                        }
                        lines.add(String.format("%s\t%.0f\t%s\t%s\t%d\t%d\t%d\t%d\t%d\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f", name, onset,
                                                CONDITION[cnd], subset == 0 ? "any" : "list", n, ever, everA, end, endA, median(margin), median(wEnd),
                                                median(rEnd), median(wOn), median(rOn)));
                    }
                    int rivalIs67 = 0;
                    for (Result[] r : all) if (r[NONE].rivalLed() && r[NONE].rival() >= N) rivalIs67++;
                    lines.add(String.format("# %s onset %.0f: %d of %d trials rival-led, %d of them with a list chunk as rival; %.1f s",
                                            name, onset, count(all), trials, rivalIs67, (System.nanoTime() - t0) / 1e9));
                    Files.createDirectories(out.getParent());
                    Files.write(out, lines);
                    System.out.println(lines.get(lines.size() - 1));
                }
            }
        } finally {
            ex.shutdownNow();
        }
        Files.createDirectories(out.getParent());
        Files.write(out, lines);
        lines.forEach(System.out::println);
    }

    private static int count(Result[][] all) {
        int n = 0;
        for (Result[] r : all) if (r[NONE].rivalLed()) n++;
        return n;
    }
}
