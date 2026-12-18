// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;

import com.hellblazer.lamina.cortical.laminart.KitSequential;

/**
 * cARTWORD capability harness (lamina-1eg). The declarations are in docs/cartword/capability/README.md and were
 * written before any run. Each test draws randomized trials in rounds of {@link #ROUND} members of one batch,
 * scores them, and stops as soon as the Wilson interval of the pass proportion lies wholly on one side of
 * the bar {@link #BAR} (sequential stopping), or at {@link #MAX} trials. The interval's z is not 1.96 at every look:
 * the looks spend alpha by the spending function of {@link KitSequential} (lamina-x0u; with a fixed 1.96 the chance of
 * a PASS at a true proportion of the bar was 0.062 with rounds of 50 and 0.075 with rounds of 25 pairs, against 0.025).
 * Trial i of test T is drawn from a seed mixed from T and i alone, so a longer run contains the shorter one.
 *
 * <p>Readout (lamina-d21). A chunk "wins" when the word's chunk leads while the final item resonates ({@link Readout#LEAD}): at some whole ms it is
 * the largest C^L and above gamma_L while C^I of the final item is above the percept threshold. W1, W2a and W3 read the largest C^L at the end of the
 * run ({@link Readout#END}) until lamina-d21, which measures how long the lead lasts and so depends on the stop time; W2c had been moved to the lead
 * reading in lamina-x0u and is now scored by its deterministic onset boundary ({@link CartwordOnsetBoundary}) instead of a pass proportion over
 * this harness's jittered timing, whose score is the distribution function of the jitter at the model's boundary. W2a also needs the percept order
 * (item 1, then the middle item, then the final item).
 *
 * <p>The print does not reproduce its own figures under its own random noise (lamina-d21). W2a-R and W3-R fail at D, A and P and at half the step as a
 * property of the printed circuit: chunks 6 and 7 start from a symmetric state, the antisymmetric mode grows tenfold every 7 to 8 ms from 70 ms, and
 * the circuit commits by 90 to 110 ms, before the final item's working-memory activity can decide. The winner flips at a 1e-5 to 1e-4 relative excess
 * in the rival's noise input, and the paper's random noise differs by 6e-2 between the two middle items. The deterministic noise passes because chunks
 * 6 and 7 do bit-identical arithmetic, and the paper's Figs 6 and 7, whose chunks are level to 125 to 135 ms, were run with symmetric noise.
 * {@link CartwordNoiseAsymmetry} measures it; docs/cartword/capability/README.md has the records. Following the rule that where the printed model does
 * not reproduce its figure the class and the RDR say so, these two rows are expected FAIL and are recorded as properties of the print, not as defects of
 * the port. W4b is outside the paper's claims; W4c holds by construction and pins the code.
 *
 * <p>Run: {@code CartwordCapability SETTINGS OUTFILE [THREADS]} where SETTINGS is a comma list of setting names.
 */
public final class CartwordCapability {

    static final int ROUND = 50;
    static final int MAX = 400;
    static final double BAR = 0.90;
    static final double Z = 1.96;
    static final float HORIZON_MS = 600f; // Fig 3 p. 448: 600 ms trace
    static final int WORD_A = 0, WORD_B = 1; // "1-2-3" (chunk 6), "1-4-5" (chunk 7)
    static final int[][] WORDS = {{0, 1, 2}, {0, 3, 4}};
    static final int CHUNK_OF_WORD_A = 5, CHUNK_OF_WORD_B = 6;
    static final float PERCEPT = 0.5f; // eq 4 p. 452: gamma_I, the percept is [C^I - 0.5]+
    static final int N = ChunkCode.ITEMS, C = ChunkCode.CHUNKS;

    /** One scored setting: how to build the circuit and what input amplitude to drive it with. */
    public record Setting(String name, IntFunction<CartwordCircuit> circuit, float amplitude, float gammaL) {}

    /** The default reading (lamina-50b): the print with OR-8's prose self term, input amplitude 0.1. Named "D". */
    public static Setting production() {
        return new Setting("D", CartwordCircuit::new, CartwordProtocol.AMPLITUDE, 0.2f);
    }

    /** Reading A, the figure-fitted reading of RDR-093 and the production default until 2026-12-12: OR-18 thresholded, input amplitude 0.05. Named "A". */
    public static Setting readingA() {
        return new Setting("A", b -> new CartwordCircuit(b, LowerParams.published(), UpperParams.readingA(), GateParams.published()),
                           CartwordProtocol.READING_A_AMPLITUDE, 0.2f);
    }

    public static Setting printed() {
        return new Setting("P", b -> new CartwordCircuit(b, LowerParams.published(), UpperParams.printed(),
                                                         GateParams.published()),
                           CartwordProtocol.PRINTED_AMPLITUDE, 0.2f);
    }

    /** A setting with a departure (RDR-100), at the production reading A or the printed readings P. */
    public static Setting departed(String name, boolean printedReading, Departures d) {
        UpperParams up = printedReading ? UpperParams.printed() : UpperParams.readingA();
        return new Setting(name, b -> new CartwordCircuit(b, LowerParams.published(), up, GateParams.published(), d),
                           printedReading ? CartwordProtocol.PRINTED_AMPLITUDE : CartwordProtocol.READING_A_AMPLITUDE, 0.2f);
    }

    static Setting named(String n) {
        int d2 = n.indexOf("+D3:"); // "A+D3:0.02" is reading A with D3 at threshold 0.02, "P+D3:0.02" the printed readings
        if (d2 > 0) {
            String[] part = n.substring(d2 + 4).split(":g"); // an optional ":g0.8" scales the item gain (calibration probes)
            String[] th = part[0].split(":h"); // an optional ":h0.01" sets the half-saturation squared
            Departures d3 = th.length > 1 ? Departures.thresholdedItems(Float.parseFloat(th[0]), Float.parseFloat(th[1]))
                                          : Departures.thresholdedItems(Float.parseFloat(th[0]));
            if (part.length > 1) d3 = new Departures(true, d3.itemHalf2(), d3.buGainScale() * Float.parseFloat(part[1]), d3.itemThreshold());
            return departed(n, n.startsWith("P"), d3);
        }
        if (n.equals("A+OR7")) { // probe only: eq 17's masking sum over all K, self included (print), against OR-7's K != J
            UpperParams u = UpperParams.readingA();
            UpperParams self = new UpperParams(u.decay(), u.ceiling(), u.e(), u.driveIY(), u.d(), u.eta(), u.surroundX(),
                                               u.gammaL(), u.buGain(), u.chunkFloor(), u.chunkTimeScale(), u.f2Half2(),
                                               u.gHalf2(), u.diagonalWeight(), u.hillExponent(), u.rectifyChunkSignals(),
                                               true, u.chunkSelfGateOutside(), u.chunkGateThresholded());
            return new Setting(n, b -> new CartwordCircuit(b, LowerParams.published(), self, GateParams.published()),
                               CartwordProtocol.READING_A_AMPLITUDE, 0.2f);
        }
        return switch (n) {
            case "D" -> production();
            case "A" -> readingA();
            case "P" -> printed();
            case "A+D1" -> departed(n, false, Departures.D1);
            case "P+D1" -> departed(n, true, Departures.D1);
            default -> throw new IllegalArgumentException("unknown setting " + n);
        };
    }

    // ------------------------------------------------------------------ trials

    enum Noise {NONE, DET, RANDOM}

    /**
     * OR-19, an open reading: how long one random-noise draw is held, in model units. The paper stimulates one randomly
     * chosen feature "at each integration time step" (Sec. IV D 1) and gives no step, so the intensity of that noise
     * would be set by the step. The harness holds each draw for this time instead, so the integrated variance of the
     * noise input does not depend on dt. The value is OR-4's step, which leaves every result at the production dt as
     * it was.
     */
    public static final float NOISE_HOLD = 0.0025f;
    /** The hold in ms, and the guard that keeps a slot boundary from landing a float rounding below its step. */
    public static final double HOLD_MS = (double) NOISE_HOLD * CartwordProtocol.MS_PER_UNIT;
    public static final double SLOT_GUARD = 0.02;

    /** One member's input schedule: segments, noise form, amplitude multiplier and its own noise stream. */
    static final class Trial {
        final List<CartwordProtocol.Segment> segments = new ArrayList<>();
        Noise noise = Noise.NONE;
        float gain = 1f;
        float eps; // lamina-htl: signed relative excess on one middle item of deterministic noise
        long noiseSeed;
        SplittableRandom rng;
        float finalOnset = Float.NaN, noiseFrom = Float.NaN, noiseTo = Float.NaN;
        int word; // the word targeted
        private long[] slotOf; // per noise segment: the hold interval of its last draw
        private int[] feature; // per noise segment: the feature that draw chose

        void begin() {
            rng = new SplittableRandom(noiseSeed);
            slotOf = new long[segments.size()];
            feature = new int[segments.size()];
            java.util.Arrays.fill(slotOf, Long.MIN_VALUE);
        }

        void write(float tMs, float amplitude, float[] in, int b, int batch) {
            for (int i = 0; i < N; i++) in[i * batch + b] = 0f;
            for (int k = 0; k < segments.size(); k++) {
                CartwordProtocol.Segment s = segments.get(k);
                if (s.fromMs() <= tMs && tMs < s.toMs()) {
                    if (s.item() == CartwordProtocol.NOISE) {
                        if (noise == Noise.DET) {
                            float uniform = gain * amplitude / N;
                            int biasedItem = eps == 0f ? -1 : WORDS[eps > 0f ? 1 - word : word][1];
                            for (int i = 0; i < N; i++) {
                                in[i * batch + b] += i == biasedItem ? uniform * (1f + Math.abs(eps)) : uniform;
                            }
                        } else if (noise == Noise.RANDOM) {
                            long slot = (long) Math.floor(tMs / HOLD_MS + SLOT_GUARD);
                            if (slot != slotOf[k]) { // a new hold interval: draw once, keep it until the next
                                slotOf[k] = slot;
                                feature[k] = rng.nextInt(N);
                            }
                            in[feature[k] * batch + b] += gain * amplitude;
                        }
                    } else {
                        in[s.item() * batch + b] += gain * amplitude;
                    }
                }
            }
        }
    }

    /** What one member showed over the run. */
    static final class Obs {
        final float[] clEnd = new float[C];
        final float[] clMax = new float[C];
        final float[] ciMax = new float[N];
        final float[] firstCross = new float[N]; // ms of the first C^I_i > 0.5, or -1
        int leadAtFinal = -1; // chunk (5 or 6) with the larger C^L when the final item starts
        float leadMargin;
        float driveAtFinal; // 0.1 (X2 - X4) + 0.05 (X3 - X5) when the final item starts: positive favours chunk 6
        float maxExceed; // largest excursion outside the declared bounds
        boolean nonFinite;
        /** The lead reading: at some whole ms the word's chunk was the largest C^L and above gamma_L while C^I of the final item was above the percept threshold. */
        boolean wordLeadsWithFinal;
        // First suprathreshold leader while the presented final item is perceived.
        int firstLeaderWithFinal = -1;
        float firstLeadMargin = Float.NaN; // target minus rival at that same sample
        Obs() {
            java.util.Arrays.fill(firstCross, -1f);
        }
        int winner() {
            int w = 0;
            for (int j = 1; j < C; j++) if (clEnd[j] > clEnd[w]) w = j;
            return w;
        }
    }

    /** A calibration run draws its trials from a separate stream: {@code -Dcw.salt=cal}. Empty (the default) is the declared stream. */
    static final String SALT = System.getProperty("cw.salt", "");
    /** {@code -Dcw.only=W1,W2a} restricts a run to the tests whose names start with one of the prefixes. */
    static final String ONLY = System.getProperty("cw.only", "");

    static long seedFor(String test, int i) {
        long h = 0xcbf29ce484222325L;
        for (char ch : (test + SALT).toCharArray()) h = (h ^ ch) * 0x100000001b3L;
        h = (h ^ i) * 0x100000001b3L;
        return new SplittableRandom(h).nextLong();
    }

    static int ms(SplittableRandom r, int lo, int hi) {
        return lo + r.nextInt(hi - lo + 1);
    }

    /** "1-x-3" or "1-x-5" with x noise or silence; durations 40-60 ms, gaps 0-10 ms (the figures use 50 and 0). */
    static Trial word(SplittableRandom r, int word, Noise noise, boolean silentMiddle, float finalItem) {
        Trial t = new Trial();
        t.word = word;
        t.noise = noise;
        int d1 = ms(r, 40, 60), g1 = ms(r, 0, 10), d2 = ms(r, 40, 60), g2 = ms(r, 0, 10), d3 = ms(r, 40, 60);
        int[] w = WORDS[word];
        int a = 0, b = d1 + g1, c = b + d2 + g2;
        t.segments.add(new CartwordProtocol.Segment(a, a + d1, w[0]));
        if (noise != Noise.NONE) {
            t.segments.add(new CartwordProtocol.Segment(b, b + d2, CartwordProtocol.NOISE));
            t.noiseFrom = b;
            t.noiseTo = b + d2;
        } else if (!silentMiddle) {
            t.segments.add(new CartwordProtocol.Segment(b, b + d2, w[1]));
        }
        t.segments.add(new CartwordProtocol.Segment(c, c + d3, w[2]));
        t.finalOnset = c;
        t.noiseSeed = r.nextLong();
        return t;
    }

    /** A random item sequence of random length, durations and amplitude gain, with noise segments; W4. */
    static Trial stress(SplittableRandom r, Noise noise) {
        Trial t = new Trial();
        t.noise = noise;
        t.gain = new float[] {1f, 2f, 4f, 10f}[r.nextInt(4)];
        float at = 0f;
        int n = ms(r, 3, 8);
        for (int k = 0; k < n && at < 450f; k++) {
            int d = ms(r, 10, 100);
            int item = r.nextInt(N + 1) == N ? CartwordProtocol.NOISE : r.nextInt(N);
            t.segments.add(new CartwordProtocol.Segment(at, at + d, item));
            at += d + ms(r, 0, 30);
        }
        if (r.nextInt(4) == 0) { // all five items at once, held 100 ms
            for (int i = 0; i < N; i++) t.segments.add(new CartwordProtocol.Segment(200f, 300f, i));
        }
        t.noiseSeed = r.nextLong();
        return t;
    }

    /** Noise alone, 50 ms (the paper's noise segment) starting at 0, then silence. */
    static Trial noiseOnly(SplittableRandom r, Noise noise) {
        Trial t = new Trial();
        t.noise = noise;
        int on = ms(r, 0, 100);
        t.segments.add(new CartwordProtocol.Segment(on, on + 50f, CartwordProtocol.NOISE));
        t.noiseSeed = r.nextLong();
        return t;
    }

    // ------------------------------------------------------------------ the run

    static Obs[] run(Setting s, Trial[] trials, float horizonMs, boolean checkBounds) {
        int m = trials.length;
        CartwordCircuit c = s.circuit().apply(m);
        Obs[] obs = new Obs[m];
        for (int b = 0; b < m; b++) {
            obs[b] = new Obs();
            trials[b].begin();
        }
        float dt = CartwordProtocol.DT;
        int spm = Math.round(1f / (dt * CartwordProtocol.MS_PER_UNIT));
        long steps = (long) (horizonMs * spm);
        boolean[] atFinal = new boolean[m];
        for (long step = 0; step < steps; step++) {
            float t = (float) ((double) step / spm);
            for (int b = 0; b < m; b++) {
                Trial tr = trials[b];
                if (!atFinal[b] && !Float.isNaN(tr.finalOnset) && t >= tr.finalOnset) {
                    atFinal[b] = true;
                    float c6 = c.upperAt(CartwordCircuit.CL + CHUNK_OF_WORD_A, b);
                    float c7 = c.upperAt(CartwordCircuit.CL + CHUNK_OF_WORD_B, b);
                    obs[b].leadAtFinal = c6 >= c7 ? CHUNK_OF_WORD_A : CHUNK_OF_WORD_B;
                    obs[b].leadMargin = Math.abs(c6 - c7);
                    obs[b].driveAtFinal = weightedDrive(c, b);
                }
                tr.write(t, s.amplitude(), c.input(), b, m);
            }
            c.step(dt);
            if (step % spm == spm - 1) { // each whole ms
                float ms = (step + 1) / (float) spm;
                for (int b = 0; b < m; b++) {
                    Obs o = obs[b];
                    for (int i = 0; i < N; i++) {
                        float v = c.lowerAt(CartwordCircuit.CI + i, b);
                        o.ciMax[i] = Math.max(o.ciMax[i], v);
                        if (v > PERCEPT && o.firstCross[i] < 0f) o.firstCross[i] = ms;
                    }
                    for (int j = 0; j < C; j++) {
                        o.clMax[j] = Math.max(o.clMax[j], c.upperAt(CartwordCircuit.CL + j, b));
                    }
                    Trial tr = trials[b];
                    if ((!o.wordLeadsWithFinal || o.firstLeaderWithFinal < 0) && !Float.isNaN(tr.finalOnset)
                            && c.lowerAt(CartwordCircuit.CI + WORDS[tr.word][2], b) > PERCEPT) {
                        int word = chunkOf(tr.word), arg = 0;
                        for (int j = 1; j < C; j++) {
                            if (c.upperAt(CartwordCircuit.CL + j, b) > c.upperAt(CartwordCircuit.CL + arg, b)) arg = j;
                        }
                        if (c.upperAt(CartwordCircuit.CL + arg, b) > s.gammaL()) {
                            if (o.firstLeaderWithFinal < 0) {
                                o.firstLeaderWithFinal = arg;
                                o.firstLeadMargin = c.upperAt(CartwordCircuit.CL + word, b)
                                                   - c.upperAt(CartwordCircuit.CL + chunkOf(1 - tr.word), b);
                            }
                            if (arg == word) o.wordLeadsWithFinal = true;
                        }
                    }
                }
            }
            if (checkBounds && step % 4 == 0) checkBounds(c.lower().state(), c.upper().state(), m, obs); // the buffers swap every step
        }
        for (int b = 0; b < m; b++) {
            for (int j = 0; j < C; j++) obs[b].clEnd[j] = c.upperAt(CartwordCircuit.CL + j, b);
        }
        return obs;
    }

    /**
     * The bottom-up drive that separates chunk 6 (items 1-2-3) from chunk 7 (1-4-5): the working-memory activities
     * X of the items they do not share, weighted by the position each holds in its word, 0.1 (X2 - X4) + 0.05 (X3 - X5)
     * (1-based items). Its sign at the final item's onset predicts the winner in 88 to 93 of 100 random-noise trials;
     * the draws on item 2 against item 4 do not.
     */
    static float weightedDrive(CartwordCircuit c, int b) {
        float[] x = new float[N];
        for (int i = 0; i < N; i++) x[i] = c.upperAt(CartwordCircuit.X + i, b);
        return 0.1f * (x[1] - x[3]) + 0.05f * (x[2] - x[4]);
    }

    /** Declared bounds: every activity in [0, 1], C^L in [-1, 1] (inhibitory saturation 1), every gate in [0, 1]. */
    static void checkBounds(float[] lo, float[] up, int m, Obs[] obs) {
        for (int idx = 0; idx < lo.length; idx++) {
            excursion(lo[idx], 0f, 1f, idx % m, obs);
        }
        int clFrom = CartwordCircuit.CL * m, clTo = (CartwordCircuit.CL + C) * m;
        for (int idx = 0; idx < up.length; idx++) {
            float floor = idx >= clFrom && idx < clTo ? -1f : 0f;
            excursion(up[idx], floor, 1f, idx % m, obs);
        }
    }

    static void excursion(float v, float floor, float ceiling, int b, Obs[] obs) {
        if (Float.isNaN(v) || Float.isInfinite(v)) {
            obs[b].nonFinite = true;
        } else if (v > ceiling) {
            obs[b].maxExceed = Math.max(obs[b].maxExceed, v - ceiling);
        } else if (v < floor) {
            obs[b].maxExceed = Math.max(obs[b].maxExceed, floor - v);
        }
    }

    // ------------------------------------------------------------------ statistics

    static double[] wilson(int k, int n) { return wilson(k, n, Z); }

    static double[] wilson(int k, int n, double z) {
        double p = (double) k / n, z2 = z * z;
        double d = 1 + z2 / n, c = (p + z2 / (2 * n)) / d;
        double h = z * Math.sqrt(p * (1 - p) / n + z2 / (4.0 * n * n)) / d;
        return new double[] {Math.max(0, c - h), Math.min(1, c + h)};
    }

    /** A scored claim: a trial generator and a per-trial pass rule over rounds of members. */
    interface Claim {
        /** Pass count and diagnostics for trial indices [from, from+ROUND). */
        int[] round(Setting s, int from, StringBuilder diag);
    }

    record Verdict(String test, String setting, int k, int n, double lo, double hi, String verdict, double z, String diag) {
        String line() {
            return String.format("%s\t%s\t%d\t%d\t%.3f\t%.3f\t%.3f\t%s\t%.3f\t%s", test, setting, k, n, (double) k / n, lo,
                                 hi, verdict, z, diag);
        }
    }

    static final String HEADER = "test\tsetting\tk\tn\trate\twilson_lo\twilson_hi\tverdict\tz\tdiagnostics";

    /**
     * The z of each look of a rule that adds {@code size} trials a round up to {@link #MAX}: KitSequential's boundaries at the information
     * fractions size / MAX, 2 size / MAX, ..., 1. Eight looks for rounds of 50, sixteen for 25 pairs.
     */
    static double[] looksZ(int size) {
        if (size < 1 || MAX % size != 0) throw new IllegalArgumentException("a round of " + size + " does not divide " + MAX);
        int[] n = new int[MAX / size];
        for (int k = 0; k < n.length; k++) n[k] = size * (k + 1);
        return KitSequential.zAtLooks(n, MAX);
    }

    private static final java.util.Map<Integer, double[]> LOOKS = new java.util.concurrent.ConcurrentHashMap<>();

    static double[] looks(int size) { return LOOKS.computeIfAbsent(size, CartwordCapability::looksZ); }

    /** The verdict of the counts at look {@code look} (1-based) of a rule with rounds of {@code size}: PASS, FAIL or inconclusive. */
    static String decide(int k, int n, int size, int look) {
        double[] w = wilson(k, n, looks(size)[look - 1]);
        return w[0] >= BAR ? "PASS" : w[1] < BAR ? "FAIL" : "inconclusive";
    }

    /** Scores a claim under the rule that spends alpha across the looks. */
    static Verdict score(String test, Setting s, Claim claim) {
        return score(test, s, claim, true);
    }

    /**
     * {@code spending} false is for a claim that is one deterministic run repeated (W4c): there is no sampling error to spend alpha on, and
     * the fixed 1.96 interval only sets how many repeats the record shows.
     */
    static Verdict score(String test, Setting s, Claim claim, boolean spending) {
        int k = 0, n = 0, look = 0;
        StringBuilder diag = new StringBuilder();
        double[] w;
        double z = Z;
        String v;
        double[] zs = null;
        do {
            int[] r = claim.round(s, n, diag);
            if (spending && zs == null) zs = looks(r[1]);
            if (spending) z = zs[look];
            look++;
            k += r[0];
            n += r[1];
            w = wilson(k, n, z);
            v = w[0] >= BAR ? "PASS" : w[1] < BAR ? "FAIL" : "inconclusive";
        } while (v.equals("inconclusive") && n < MAX);
        return new Verdict(test, s.name(), k, n, w[0], w[1], v, z, diag.toString().replace('\n', ' '));
    }

    // ------------------------------------------------------------------ the claims

    static Trial[] draw(String test, int from, int count, java.util.function.BiFunction<SplittableRandom, Integer, Trial> f) {
        Trial[] t = new Trial[count];
        for (int i = 0; i < count; i++) t[i] = f.apply(new SplittableRandom(seedFor(test, from + i)), from + i);
        return t;
    }

    static boolean largestIs(Obs o, int chunk, float gammaL) {
        return o.winner() == chunk && o.clEnd[chunk] > gammaL;
    }

    /**
     * What counts as the word's chunk winning. END is the first record's reading, the largest C^L when the run stops; LEAD is the paper's
     * claim, the chunk most active while the final item resonates, which is an event of the first few hundred ms and does not move with the stop time.
     */
    enum Readout {END, LEAD}

    /** The readout every scored claim uses since lamina-d21. */
    static final Readout READOUT = Readout.LEAD;

    static boolean wins(Obs o, Trial t, float gammaL, Readout r) {
        return r == Readout.END ? largestIs(o, chunkOf(t.word), gammaL) : o.wordLeadsWithFinal;
    }

    static int chunkOf(int word) {
        return word == WORD_A ? CHUNK_OF_WORD_A : CHUNK_OF_WORD_B;
    }

    /** W1: the presented word's chunk leads while the final item resonates; both words, jittered timing. */
    static Claim w1() {
        return w1(READOUT);
    }

    static Claim w1(Readout readout) {
        return (s, from, diag) -> {
            Trial[] tr = draw("W1", from, ROUND, (r, i) -> {
                Trial t = word(r, i % 2, Noise.NONE, false, 0);
                return t;
            });
            Obs[] o = run(s, tr, HORIZON_MS, false);
            int k = 0;
            for (int i = 0; i < ROUND; i++) {
                boolean ok = wins(o[i], tr[i], s.gammaL(), readout);
                if (ok) k++;
                else diag.append("w").append(tr[i].word).append("->c").append(o[i].winner() + 1).append(' ');
            }
            return new int[] {k, ROUND};
        };
    }

    /** True when the trial restored its word: the chunk wins, the middle item is perceived, the rival word's items are not. */
    static boolean restored(Obs o, Trial t, float gammaL) {
        return restored(o, t, gammaL, READOUT);
    }

    static boolean restored(Obs o, Trial t, float gammaL, Readout readout) {
        int[] w = WORDS[t.word], rival = WORDS[1 - t.word];
        if (!wins(o, t, gammaL, readout)) return false;
        if (o.firstCross[w[1]] < 0f) return false;
        return o.firstCross[rival[1]] < 0f && o.firstCross[rival[2]] < 0f;
    }

    /** The percept order of a restoration: item 1 is perceived, then the middle item, then the final item. */
    static boolean perceivedInOrder(Obs o, Trial t) {
        int[] w = WORDS[t.word];
        float f1 = o.firstCross[w[0]], f2 = o.firstCross[w[1]], f3 = o.firstCross[w[2]];
        return f1 >= 0f && f1 < f2 && f2 < f3; // a missing percept is -1, so it fails one of the three
    }

    /** W2a: noise replaces the middle item; the word is restored, and perceived in order (items 1, middle, final). */
    static Claim w2(Noise noise) {
        return w2(noise, READOUT, true);
    }

    static Claim w2(Noise noise, Readout readout, boolean ordered) {
        return (s, from, diag) -> {
            Trial[] tr = draw("W2" + noise, from, ROUND, (r, i) -> word(r, i % 2, noise, false, 0));
            Obs[] o = run(s, tr, HORIZON_MS, false);
            int k = 0, chunk = 0, mid = 0, rivalFree = 0, inOrder = 0, lead = 0, leadWon = 0, pairWon = 0, driveWon = 0;
            for (int i = 0; i < ROUND; i++) {
                boolean ok = restored(o[i], tr[i], s.gammaL(), readout);
                if (ok && perceivedInOrder(o[i], tr[i])) inOrder++;
                if (ok && (!ordered || perceivedInOrder(o[i], tr[i]))) k++;
                int[] w = WORDS[tr[i].word], rv = WORDS[1 - tr[i].word];
                if (wins(o[i], tr[i], s.gammaL(), readout)) chunk++;
                if (o[i].firstCross[w[1]] >= 0f) mid++;
                if (o[i].firstCross[rv[1]] < 0f && o[i].firstCross[rv[2]] < 0f) rivalFree++;
                if (o[i].leadAtFinal == chunkOf(tr[i].word)) lead++;
                if (o[i].leadAtFinal == o[i].winner()) leadWon++;
                int driveLead = o[i].driveAtFinal >= 0f ? CHUNK_OF_WORD_A : CHUNK_OF_WORD_B;
                if (o[i].winner() == CHUNK_OF_WORD_A || o[i].winner() == CHUNK_OF_WORD_B) { // a singleton winner is no list chunk's
                    pairWon++;
                    if (o[i].winner() == driveLead) driveWon++;
                }
            }
            diag.append(String.format("chunkWins %d/%d, midPerceived %d, rivalSilent %d, restoredInOrder %d, chunkLeadingAtFinalOnset %d, winnerWasLeadAtFinalOnset %d, winnerIsChunk6or7 %d, ofThoseWinnerWasWeightedDriveLead %d; ",
                                      chunk, ROUND, mid, rivalFree, inOrder, lead, leadWon, pairWon, driveWon));
            return new int[] {k, ROUND};
        };
    }

    /**
     * W2b: silence replaces the middle item. Its absent half: the middle item is never perceived (no restoration). Its present half: items 1
     * and 3 are perceived (the silence breaks the percept, not the items on either side of it; Sec. IV C, Fig 5 p. 450: "1-_-3" leaves a
     * break in the resonant activity of items 1 and 3).
     */
    static Claim w2Silence() {
        return (s, from, diag) -> {
            Trial[] tr = draw("W2S", from, ROUND, (r, i) -> word(r, i % 2, Noise.NONE, true, 0));
            Obs[] o = run(s, tr, HORIZON_MS, false);
            int k = 0, absent = 0, present = 0;
            for (int i = 0; i < ROUND; i++) {
                int[] w = WORDS[tr[i].word];
                boolean gap = o[i].firstCross[w[1]] < 0f, ends = o[i].firstCross[w[0]] >= 0f && o[i].firstCross[w[2]] >= 0f;
                if (gap) absent++;
                if (ends) present++;
                if (gap && ends) k++;
            }
            diag.append(String.format("middleNeverPerceived %d/%d, items1and3Perceived %d/%d; ", absent, ROUND, present, ROUND));
            return new int[] {k, ROUND};
        };
    }

    /**
     * W2c over this harness's jittered timing: a diagnostic, not a scored claim since lamina-d21. Its pass proportion is the distribution
     * function of the jitter (final onset d1 + g1 + d2 + g2, d in 40-60 ms, g in 0-10 ms) at the model's deterministic boundary, so it says how
     * often the draw lands before the boundary and nothing about the claim; {@link CartwordOnsetBoundary} measures the boundary and sets it against
     * the paper's 100 ms. The claim: silence replaces the middle item and the word's chunk drives the resonance of the items on either side of it (Sec. IV C: the 1-2-3
     * chunk "becomes the most active cell" and its feedback gives a resonance of items 1 and 3 with a break). Pass: at some whole ms the word's
     * chunk is the largest C^L and above gamma_L while C^I of the final item is above the percept threshold, and the middle item is never
     * perceived. Until lamina-x0u W2c read the largest C^L at 600 ms, which measures how long the chunk's lead lasts and so depends on the
     * stop time.
     */
    static Claim w2SilenceChunk() {
        return (s, from, diag) -> {
            Trial[] tr = draw("W2S", from, ROUND, (r, i) -> word(r, i % 2, Noise.NONE, true, 0));
            Obs[] o = run(s, tr, HORIZON_MS, false);
            int k = 0;
            float latestWin = 0f, earliestLoss = 1e9f;
            for (int i = 0; i < ROUND; i++) {
                if (o[i].wordLeadsWithFinal && o[i].firstCross[WORDS[tr[i].word][1]] < 0f) {
                    k++;
                    latestWin = Math.max(latestWin, tr[i].finalOnset);
                } else {
                    earliestLoss = Math.min(earliestLoss, tr[i].finalOnset);
                }
            }
            diag.append(String.format("final item onset (ms): latest win %.0f, earliest loss %.0f; ", latestWin,
                                      earliestLoss));
            return new int[] {k, ROUND};
        };
    }

    /**
     * The trials of W3 for pairs {@code from} to {@code from + pairs - 1}: members 2p and 2p+1 share timings and the noise stream and differ in
     * the final item only. Pair p is drawn from the seed of its own index, so two rounds hold different pairs (until lamina-x0u the index was
     * from / 2 + p, and a round of 25 pairs advances from by 25, so round 2 repeated 13 of round 1's 25 pairs).
     */
    static Trial[] w3Trials(Noise noise, int from, int pairs) {
        Trial[] tr = new Trial[2 * pairs];
        for (int p = 0; p < pairs; p++) {
            tr[2 * p] = word(new SplittableRandom(seedFor("W3" + noise, from + p)), WORD_A, noise, false, 0);
            tr[2 * p + 1] = word(new SplittableRandom(seedFor("W3" + noise, from + p)), WORD_B, noise, false, 0);
        }
        return tr;
    }

    /**
     * W3: the same prefix and the same noise draw followed by 3 and by 5; each restores its own word. Members 2i and
     * 2i+1 share timings and the noise stream; they differ in the final item only.
     */
    static Claim w3(Noise noise) {
        return w3(noise, READOUT);
    }

    static Claim w3(Noise noise, Readout readout) {
        return (s, from, diag) -> {
            int pairs = ROUND / 2;
            Trial[] tr = w3Trials(noise, from, pairs);
            Obs[] o = run(s, tr, HORIZON_MS, false);
            int k = 0, same = 0, late = 0, lateOf = 0;
            for (int p = 0; p < pairs; p++) {
                Obs a = o[2 * p], b = o[2 * p + 1];
                boolean ra = restored(a, tr[2 * p], s.gammaL(), readout), rb = restored(b, tr[2 * p + 1], s.gammaL(), readout);
                if (ra && rb) k++;
                if (a.winner() == b.winner()) same++;
                for (int q : new int[] {2 * p, 2 * p + 1}) {
                    int mid = WORDS[tr[q].word][1];
                    if (restored(o[q], tr[q], s.gammaL(), readout)) {
                        lateOf++;
                        if (o[q].firstCross[mid] >= tr[q].finalOnset) late++;
                    }
                }
            }
            diag.append(String.format("pairsWithSameWinner %d/%d, restoredItemFirstPerceivedAfterFinalOnset %d/%d; ", same,
                                      pairs, late, lateOf));
            return new int[] {k, pairs};
        };
    }

    /** W4a: bounded and finite under random item, noise and 1-10x amplitude stress, 1500 ms. */
    static Claim w4Bounded() {
        return (s, from, diag) -> {
            Trial[] tr = draw("W4B", from, ROUND, (r, i) -> stress(r, i % 2 == 0 ? Noise.RANDOM : Noise.DET));
            Obs[] o = run(s, tr, 1500f, true);
            int k = 0;
            float worst = 0f;
            for (Obs x : o) {
                worst = Math.max(worst, x.maxExceed);
                if (!x.nonFinite && x.maxExceed <= 1e-3f) k++;
            }
            diag.append(String.format("worstExcursion %.2e; ", worst));
            return new int[] {k, ROUND};
        };
    }

    /**
     * W4b: a noise burst alone (50 ms, random or deterministic) leaves every chunk at or below gamma_L. Outside the paper's claims (lamina-d21): the paper says
     * only that noise gives a small response in the item layer (Sec. IV D 1), so this is a measurement of the circuit and not a miss; the row is kept as a record.
     */
    static Claim w4NoChunkFromNoise() {
        return (s, from, diag) -> {
            Trial[] tr = draw("W4N", from, ROUND, (r, i) -> noiseOnly(r, i % 2 == 0 ? Noise.RANDOM : Noise.DET));
            Obs[] o = run(s, tr, HORIZON_MS, false);
            int k = 0, percepts = 0;
            float worst = 0f;
            for (Obs x : o) {
                float m = 0f;
                for (int j = 0; j < C; j++) m = Math.max(m, x.clMax[j]);
                worst = Math.max(worst, m);
                if (m <= s.gammaL()) k++;
                for (int i = 0; i < N; i++) if (x.firstCross[i] >= 0f) { percepts++; break; }
            }
            diag.append(String.format("maxChunkActivity %.3f, trials with an item perceived %d/%d; ", worst, percepts, ROUND));
            return new int[] {k, ROUND};
        };
    }

    /**
     * W4c: with no input every state stays exactly at its start for 1500 ms (one deterministic run, reported as n = 1). A regression pin and not a claim
     * about the model: zero activities with unit gates are a fixed point of every printed term, so a correct circuit passes by construction and the
     * test can only fail on a term with a constant source (a bias or a floor that is not zero at rest).
     */
    static Claim w4Rest() {
        return (s, from, diag) -> {
            CartwordCircuit c = s.circuit().apply(1);
            float[] a = new float[CartwordCircuit.MEMBER_STATE], b = new float[CartwordCircuit.MEMBER_STATE];
            c.read(0, a);
            for (long k = 0; k < 1500L * 40; k++) c.step(CartwordProtocol.DT);
            c.read(0, b);
            return new int[] {java.util.Arrays.equals(a, b) ? 1 : 0, 1};
        };
    }

    // ------------------------------------------------------------------ driver

    static List<java.util.concurrent.Callable<Verdict>> tasks(List<Setting> settings, boolean skipDiag) {
        List<java.util.concurrent.Callable<Verdict>> t = new ArrayList<>();
        for (Setting s : settings) {
            add(t, "W1 word chunk wins", s, w1());
            add(t, "W2a restoration, noise deterministic 1/5", s, w2(Noise.DET));
            add(t, "W2a restoration, noise random per step", s, w2(Noise.RANDOM));
            add(t, "W2b silence, middle item never perceived", s, w2Silence());
            // W2c is scored by its onset boundary (CartwordOnsetBoundary), not by a pass proportion over this harness's jitter
            add(t, "W3 backward effect, noise deterministic 1/5", s, w3(Noise.DET));
            add(t, "W3 backward effect, noise random per step", s, w3(Noise.RANDOM));
            add(t, "W4a bounded and finite", s, w4Bounded());
            add(t, "W4b noise alone makes no chunk", s, w4NoChunkFromNoise());
            add(t, "W4c rest stays exactly at rest", s, w4Rest(), false);
        }
        return t;
    }

    private static void add(List<java.util.concurrent.Callable<Verdict>> t, String test, Setting s, Claim claim) {
        add(t, test, s, claim, true);
    }

    private static void add(List<java.util.concurrent.Callable<Verdict>> t, String test, Setting s, Claim claim, boolean spending) {
        boolean wanted = ONLY.isEmpty();
        for (String prefix : ONLY.split(",")) wanted |= !prefix.isEmpty() && test.startsWith(prefix);
        if (wanted) t.add(() -> score(test, s, claim, spending));
    }

    public static void main(String[] args) throws Exception {
        List<Setting> settings = new ArrayList<>();
        for (String n : args[0].split(",")) {
            settings.add(named(n));
        }
        int threads = args.length > 2 ? Integer.parseInt(args[2]) : Runtime.getRuntime().availableProcessors();
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        try {
            List<Future<Verdict>> fs = new ArrayList<>();
            for (var t : tasks(settings, false)) fs.add(ex.submit(t));
            for (Future<Verdict> f : fs) lines.add(f.get().line());
        } finally {
            ex.shutdownNow(); // a failed task must not leave idle pool threads holding the JVM (and the lab grant) open
        }
        PrintStream out = System.out;
        lines.forEach(out::println);
        Path file = Path.of(args[1]);
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        Files.write(file, lines);
    }
}
