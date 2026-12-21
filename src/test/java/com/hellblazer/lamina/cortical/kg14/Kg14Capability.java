// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.stats.SeedStreams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * The capability harness of lamina-fs7.22: does the KG14 field, after learning its chunks from naive weights, recognize
 * lists better than it did before learning. The bead's description is the spec and was declared before any run; this
 * class measures its four numbers on a frozen field, and one code path measures both sides.
 *
 * <p>A field is frozen weights over {@code Kg14Fixture.field(seed, 5)}'s chunks: before learning, W(0); after, the
 * {@code float(hi - lo)} copy of the learner's exact weights ({@link #frozen}). Each is read by a
 * {@link Kg14Circuit} with no law, a batch of every chunk, through {@link Kg14Readout#select} (eq 11's readout, from
 * rest, as the checkpoints read it). Chunk j codes list {@code orders[j]}, so the correct pick for list j is chunk j.
 *
 * <ol>
 *   <li>Exact pick: the number of lists whose winner is their own chunk.</li>
 *   <li>Margin, at the readout (the first step with some c above .2, or the horizon if none): the winner's c minus the
 *       best rival's, per list, and the signed margin of the list's own chunk (c_own minus the best other c; negative
 *       when a rival wins). The two agree on every list the field picks correctly. Median and minimum are reported.</li>
 *   <li>Order sensitivity: for each list of two or more items and each other order of the same items, the list is
 *       presented and the own-order chunk's c is compared with the permuted-order chunk's c at the readout; the fraction
 *       of those pairs where own is strictly larger (a tie is not a win).</li>
 *   <li>Noise: each list is presented with every pulse's amplitude multiplied by {@code 1 + level u}, u uniform on
 *       [-1, 1], an independent u per pulse of each draw, at levels 10, 20 and 30 percent, 20 draws per list and level.
 *       The fraction of presentations whose winner is the list's own chunk. The draws depend on the noise seed, level,
 *       draw and list only, never on the weights, so a field before and after learning meets the same draws.</li>
 * </ol>
 *
 * <p>The noise rides {@link Kg14Readout.StepObserver#before}: the observer scales the input column the readout has just
 * written, so the readout code is the production one. At amplitude 1 the observer leaves every input as written and the
 * picks are bit-identical to an observer-free {@link Kg14Readout#select} (tested).
 *
 * <p>Declared rules for "no worse" and "better" (this class; the bead states the bar, not these):
 * exact pick no worse = {@code after >= before}; margin better = median up and minimum not down; order better = fraction
 * up; noise better = the mean over the three levels up and no level down. Capability met on a seed = exact no worse and
 * at least two of margin, order, noise better; met overall = met on every seed run.
 */
public final class Kg14Capability {

    static final double DT = 1.0 / 256;
    static final double[] LEVELS = {0.10, 0.20, 0.30};
    static final int DRAWS = 20;
    static final int ITEMS = 5;

    private Kg14Capability() {}

    // ------------------------------------------------------------------------------------------ the field

    /**
     * The field with the exact weights {@code exact} (one per tap in the law's order, as a checkpoint record holds
     * them) frozen as {@code float(exact)}: the field {@link Kg14LearningProtocol.Learner#frozenDescription} builds.
     */
    static Kg14Description frozen(Kg14Description d, double[] exact) {
        SparseRows rows = layout(d);
        if (exact.length != rows.start()[rows.rows()]) {
            throw new IllegalArgumentException(exact.length + " weights for " + rows.start()[rows.rows()] + " taps");
        }
        int items = d.items(), chunks = d.chunkCount();
        float[] w = new float[items * chunks];
        for (int j = 0; j < chunks; j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                w[rows.column()[p] * chunks + j] = (float) exact[p];
            }
        }
        return new Kg14Description(items, d.sets(), d.orders(), w, d.params());
    }

    /** The law's tap layout for the field: chunk j's taps are {@code start[j] .. start[j+1]}, item columns ascending. */
    static SparseRows layout(Kg14Description d) {
        return new Kg14Circuit(d, 1, Precision.COMPENSATED).law().weights();
    }

    /** The exact weights of W(0): {@code float} values widened, one per tap in the law's order. */
    static double[] startWeights(Kg14Description d) {
        SparseRows rows = layout(d);
        float[] w = d.w();
        int chunks = d.chunkCount();
        double[] out = new double[rows.start()[rows.rows()]];
        for (int j = 0; j < chunks; j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                out[p] = w[rows.column()[p] * chunks + j];
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------ one readout

    /** A batch of readouts: each list's pick and the c of every chunk at its readout. */
    record Readout(Kg14Readout.Pick[] picks, float[][] c) {}

    /**
     * Present {@code lists[b]} to member b from rest through {@link Kg14Readout#select}, with pulse q of member b scaled
     * by {@code amp[b][q]} when {@code amp} is given, and keep every chunk's c at the member's readout: at the first step
     * whose end has some c above the threshold, or at the last step if none does.
     */
    static Readout read(Kg14Circuit circuit, int[][] lists, double dt, float[][] amp) {
        int batch = circuit.batch(), n = circuit.items(), nc = circuit.chunks();
        int steps = Kg14Protocol.steps(dt);
        float[][] c = new float[lists.length][];
        boolean[] done = new boolean[lists.length];
        double period = (double) Kg14Params.ALPHA + Kg14Params.BETA;
        var observer = new Kg14Readout.StepObserver() {
            @Override
            public void before(int step) {
                if (amp == null) {
                    return;
                }
                int q = (int) Math.floor(step * dt / period);
                float[] input = circuit.input();
                for (int b = 0; b < lists.length; b++) {
                    if (!done[b] && q < lists[b].length && amp[b][q] != 1f) {
                        for (int i = 0; i < n; i++) {
                            input[i * batch + b] *= amp[b][q];
                        }
                    }
                }
            }

            @Override
            public void after(int step, int[] winner) {
                float[] state = circuit.upper().state();
                for (int b = 0; b < lists.length; b++) {
                    if (done[b]) {
                        continue;
                    }
                    float max = state[b];
                    for (int j = 1; j < nc; j++) {
                        max = Math.max(max, state[j * batch + b]);
                    }
                    if (max > Kg14Params.THRESHOLD || step == steps - 1) {
                        float[] col = new float[nc];
                        for (int j = 0; j < nc; j++) {
                            col[j] = state[j * batch + b];
                        }
                        c[b] = col;
                        done[b] = true;
                    }
                }
            }
        };
        Kg14Readout.Pick[] picks = Kg14Readout.select(circuit, lists, dt, observer);
        for (int b = 0; b < lists.length; b++) {
            if (picks[b].winner() >= 0 && argmax(c[b]) != picks[b].winner()) {
                throw new IllegalStateException("list " + b + ": captured argmax " + argmax(c[b]) + " but the readout picked "
                                                + picks[b].winner());
            }
        }
        return new Readout(picks, c);
    }

    /** Amendment 1: a trial runs this many steps after its crossing ({@link Kg14LearningProtocol#POST_CROSSING} time units). */
    static int postSteps(double dt) { return Math.toIntExact(Math.round(Kg14LearningProtocol.POST_CROSSING / dt)); }

    /**
     * The clean readout of every list read at the end of its trial (amendment 1): c of every chunk {@code post} steps after
     * the member's crossing (the trial's end, OR-2), or at the horizon if that is first. Same stepping as
     * {@link Kg14Readout#select} (lists from rest, one batch) but it keeps stepping past the crossings; the crossing
     * pick must equal select's (tested). The input writes continue as in a learning trial.
     *
     * @return the crossing picks and, per list, c at the trial's end
     */
    static Readout readEnd(Kg14Circuit circuit, int[][] lists, double dt) {
        int batch = circuit.batch(), n = circuit.items(), nc = circuit.chunks();
        int steps = Kg14Protocol.steps(dt), post = postSteps(dt);
        float[] input = circuit.input();
        Arrays.fill(input, 0f);
        circuit.reset();
        int[] winner = new int[lists.length], cross = new int[lists.length];
        Arrays.fill(winner, -1);
        Arrays.fill(cross, steps);
        float[][] end = new float[lists.length][];
        int open = lists.length;
        for (int s = 0; s < steps && open > 0; s++) {
            for (int b = 0; b < lists.length; b++) {
                if (end[b] == null) {
                    Kg14Protocol.write(lists[b], s, dt, input, n, b, batch);
                }
            }
            circuit.step((float) dt);
            float[] c = circuit.upper().state();
            int taken = s + 1;
            for (int b = 0; b < lists.length; b++) {
                if (end[b] != null) {
                    continue;
                }
                if (winner[b] < 0) {
                    int arg = 0;
                    float max = c[b];
                    for (int j = 1; j < nc; j++) {
                        float v = c[j * batch + b];
                        if (v > max) {
                            max = v;
                            arg = j;
                        }
                    }
                    if (max > Kg14Params.THRESHOLD) {
                        winner[b] = arg;
                        cross[b] = taken;
                    }
                }
                if ((winner[b] >= 0 && taken == cross[b] + post) || taken == steps) {
                    float[] col = new float[nc];
                    for (int j = 0; j < nc; j++) {
                        col[j] = c[j * batch + b];
                    }
                    end[b] = col;
                    open--;
                }
            }
        }
        Kg14Readout.Pick[] picks = new Kg14Readout.Pick[lists.length];
        for (int b = 0; b < lists.length; b++) {
            picks[b] = new Kg14Readout.Pick(winner[b], cross[b]);
        }
        return new Readout(picks, end);
    }

    static int argmax(float[] c) {
        int arg = 0;
        for (int j = 1; j < c.length; j++) {
            if (c[j] > c[arg]) {
                arg = j;
            }
        }
        return arg;
    }

    /** The largest c other than index {@code skip}. */
    static float bestOther(float[] c, int skip) {
        float best = Float.NEGATIVE_INFINITY;
        for (int j = 0; j < c.length; j++) {
            if (j != skip && c[j] > best) {
                best = c[j];
            }
        }
        return best;
    }

    /** The winner's c minus the best rival's: never negative. */
    static double winnerMargin(float[] c) {
        int a = argmax(c);
        return (double) c[a] - bestOther(c, a);
    }

    /** The own chunk's c minus the best other c: negative when a rival has more. */
    static double ownMargin(float[] c, int own) {
        return (double) c[own] - bestOther(c, own);
    }

    // ------------------------------------------------------------------------------------------ the measures

    /**
     * One field's four measures.
     *
     * @param lists        lists presented (one per chunk)
     * @param exact        lists whose winner is their own chunk
     * @param noWinner     lists with no crossing by the horizon
     * @param winnerC      per list, the winner's c at the readout (the largest c)
     * @param margin       per list, winner's c minus the best rival's at the readout
     * @param ownMargin    per list, own c minus the best other c at the readout
     * @param endWinnerC   per list, c of the chunk the readout picked, at the trial's end (crossing + 1,280 steps)
     * @param endMargin    per list, the picked chunk's c minus the best other c at the trial's end (amendment 1: measure 2)
     * @param endOwnMargin per list, own c minus the best other c at the trial's end
     * @param steps        per list, steps at the readout
     * @param orderPairs   (list, other order of its items) pairs
     * @param orderWins    pairs where the own-order chunk's c is strictly larger
     * @param levels       noise levels
     * @param draws        draws per list and level
     * @param noiseCorrect per level, presentations won by the list's own chunk
     */
    record Measures(int lists, int exact, int noWinner, double[] winnerC, double[] margin, double[] ownMargin, double[] endWinnerC, double[] endMargin, double[] endOwnMargin, int[] steps, int orderPairs,
                    int orderWins, double[] levels, int draws, int[] noiseCorrect) {

        double[] rivalC() {
            double[] r = new double[margin.length];
            for (int j = 0; j < r.length; j++) {
                r[j] = winnerC[j] - margin[j];
            }
            return r;
        }

        /** Measure 2 under amendment 1: at the trial's end. */
        double medianEndMargin() { return median(endMargin); }

        double minEndMargin() { return min(endMargin); }

        double medianEndOwnMargin() { return median(endOwnMargin); }

        double minEndOwnMargin() { return min(endOwnMargin); }

        /** The margin before amendment 1: at the readout crossing. */
        double medianMargin() { return median(margin); }

        double minMargin() { return min(margin); }

        double medianOwnMargin() { return median(ownMargin); }

        double minOwnMargin() { return min(ownMargin); }

        double medianSteps() { return median(Arrays.stream(steps).asDoubleStream().toArray()); }

        double orderFraction() { return orderPairs == 0 ? Double.NaN : (double) orderWins / orderPairs; }

        double noiseFraction(int level) { return (double) noiseCorrect[level] / ((long) lists * draws); }

        double noiseMean() {
            double s = 0;
            for (int l = 0; l < noiseCorrect.length; l++) {
                s += noiseFraction(l);
            }
            return s / noiseCorrect.length;
        }
    }

    static double median(double[] v) {
        double[] s = v.clone();
        Arrays.sort(s);
        int n = s.length;
        return n % 2 == 1 ? s[n / 2] : 0.5 * (s[n / 2 - 1] + s[n / 2]);
    }

    static double min(double[] v) {
        return Arrays.stream(v).min().orElse(Double.NaN);
    }

    /** Measure the field: the clean readout of every list (measures 1 to 3), then the noise draws (measure 4). */
    static Measures measure(Kg14Description field, long noiseSeed, int draws, double[] levels, double dt) {
        int chunks = field.chunkCount();
        int[][] lists = field.orders();
        int[][] sets = field.sets();
        Kg14Circuit circuit = new Kg14Circuit(field, chunks);

        Readout clean = read(circuit, lists, dt, null);
        int exact = 0, noWinner = 0;
        double[] winnerC = new double[chunks], margin = new double[chunks], own = new double[chunks];
        double[] endWinnerC = new double[chunks], endMargin = new double[chunks], endOwn = new double[chunks];
        Readout end = readEnd(circuit, lists, dt);
        int[] steps = new int[chunks];
        for (int j = 0; j < chunks; j++) {
            int w = clean.picks()[j].winner();
            if (w == j) {
                exact++;
            }
            if (w < 0) {
                noWinner++;
            }
            steps[j] = clean.picks()[j].step();
            winnerC[j] = clean.c()[j][argmax(clean.c()[j])];
            margin[j] = winnerMargin(clean.c()[j]);
            own[j] = ownMargin(clean.c()[j], j);
            if (end.picks()[j].winner() != w || end.picks()[j].step() != clean.picks()[j].step()) {
                throw new IllegalStateException("list " + j + ": the end-of-trial readout crossed differently from Kg14Readout.select");
            }
            float[] e = end.c()[j];
            int pick = w >= 0 ? w : argmax(e);
            endWinnerC[j] = e[pick];
            endMargin[j] = (double) e[pick] - bestOther(e, pick);
            endOwn[j] = ownMargin(e, j);
        }

        int pairs = 0, wins = 0;
        for (int j = 0; j < chunks; j++) {
            if (sets[j].length < 2) {
                continue;
            }
            for (int k = 0; k < chunks; k++) {
                if (k != j && Arrays.equals(sets[k], sets[j])) {
                    pairs++;
                    if (clean.c()[j][j] > clean.c()[j][k]) {
                        wins++;
                    }
                }
            }
        }

        int[] noise = new int[levels.length];
        for (int l = 0; l < levels.length; l++) {
            for (int d = 0; d < draws; d++) {
                float[][] amp = amplitudes(lists, levels[l], noiseSeed, l, d);
                Readout r = read(circuit, lists, dt, amp);
                for (int j = 0; j < chunks; j++) {
                    if (r.picks()[j].winner() == j) {
                        noise[l]++;
                    }
                }
            }
        }
        return new Measures(chunks, exact, noWinner, winnerC, margin, own, endWinnerC, endMargin, endOwn, steps, pairs, wins, levels.clone(), draws, noise);
    }

    /**
     * The pulse amplitudes of one (level, draw): {@code 1 + level u} per pulse of every list, u uniform on [-1, 1]. The
     * stream depends on the noise seed, the level's index and the draw, and walks the lists and pulses in order.
     */
    static float[][] amplitudes(int[][] lists, double level, long noiseSeed, int levelIndex, int draw) {
        SplittableRandom rng = SeedStreams.kg14NoiseRng(noiseSeed, levelIndex, draw);
        float[][] amp = new float[lists.length][];
        for (int b = 0; b < lists.length; b++) {
            amp[b] = new float[lists[b].length];
            for (int q = 0; q < lists[b].length; q++) {
                amp[b][q] = (float) (1 + level * (2 * rng.nextDouble() - 1));
            }
        }
        return amp;
    }

    // ------------------------------------------------------------------------------------------ the verdict

    /** The declared rules over a before and after pair. */
    record Verdict(boolean exactNoWorse, boolean marginBetter, boolean orderBetter, boolean noiseBetter) {
        int betterCount() { return (marginBetter ? 1 : 0) + (orderBetter ? 1 : 0) + (noiseBetter ? 1 : 0); }

        boolean met() { return exactNoWorse && betterCount() >= 2; }
    }

    /** The margin rule before amendment 1 (read at the crossing), reported beside the amended one. */
    static boolean marginBetterAtCrossing(Measures before, Measures after) {
        return after.medianMargin() > before.medianMargin() && after.minMargin() >= before.minMargin();
    }

    static Verdict judge(Measures before, Measures after) {
        boolean exact = after.exact() >= before.exact();
        boolean margin = after.medianEndMargin() > before.medianEndMargin() && after.minEndMargin() >= before.minEndMargin();
        boolean order = after.orderFraction() > before.orderFraction();
        boolean noise = after.noiseMean() > before.noiseMean();
        for (int l = 0; l < before.levels().length; l++) {
            noise &= after.noiseFraction(l) >= before.noiseFraction(l);
        }
        return new Verdict(exact, margin, order, noise);
    }

    // ------------------------------------------------------------------------------------------ d_j and the gate

    /**
     * d_j = ||W_j - T_j|| / ||W_j(0) - T_j|| over chunk j's taps, for the chunks of two or more items; NaN for a singleton.
     *
     * @param t target per chunk and item, {@code [chunk][item]}
     */
    static double[] dj(SparseRows rows, double[] w0, double[] w, double[][] t) {
        double[] d = new double[rows.rows()];
        for (int j = 0; j < rows.rows(); j++) {
            int a = rows.start()[j], b = rows.start()[j + 1];
            if (b - a < 2) {
                d[j] = Double.NaN;
                continue;
            }
            double num = 0, den = 0;
            for (int p = a; p < b; p++) {
                double tp = t[j][rows.column()[p]];
                num += (w[p] - tp) * (w[p] - tp);
                den += (w0[p] - tp) * (w0[p] - tp);
            }
            d[j] = Math.sqrt(num) / Math.sqrt(den);
        }
        return d;
    }

    /** What the pass records say about learning: N3, the trial winners, the trials with none. */
    record Passes(int trials, int ownWins, int noWinner, double n3, int n3Trial) {}

    /** Read every pass file of {@code dir}: N3 is the largest non-winner gate integral over the winner's, over all trials. */
    static Passes scanPasses(Path dir, int passes) throws IOException {
        int trials = 0, own = 0, none = 0, at = -1;
        double n3 = 0;
        for (int p = 1; p <= passes; p++) {
            Kg14LearningProtocol.Pass pass = Kg14LearningProtocol.readPass(dir.resolve(Kg14LearningProtocol.passFile(p)));
            for (Kg14LearningProtocol.Trial t : pass.trials()) {
                trials++;
                if (t.winner() < 0) {
                    none++;
                    continue;
                }
                if (t.winner() == t.chunk()) {
                    own++;
                }
                double gw = t.gamma()[t.winner()];
                for (int j = 0; j < t.gamma().length; j++) {
                    if (j != t.winner()) {
                        double r = t.gamma()[j] / gw;
                        if (r > n3) {
                            n3 = r;
                            at = t.number();
                        }
                    }
                }
            }
        }
        return new Passes(trials, own, none, n3, at);
    }

    // ------------------------------------------------------------------------------------------ reports

    static String describe(String label, Measures m) {
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "%s%n", label));
        b.append(String.format(Locale.ROOT, "  1 exact pick      %d of %d lists (no winner on %d)%n", m.exact(), m.lists(), m.noWinner()));
        b.append(String.format(Locale.ROOT, "  2 margin (trial end, amendment 1)  picked chunk minus best other: median %.6f, min %.6f; own chunk minus best other: median %.6f, min %.6f%n",
                               m.medianEndMargin(), m.minEndMargin(), m.medianEndOwnMargin(), m.minEndOwnMargin()));
        b.append(String.format(Locale.ROOT, "  2 margin (crossing, old rule)      winner minus best rival: median %.6f, min %.6f; own chunk minus best other: median %.6f, min %.6f%n",
                               m.medianMargin(), m.minMargin(), m.medianOwnMargin(), m.minOwnMargin()));
        b.append(String.format(Locale.ROOT, "  3 order           own-order chunk beats permuted-order chunk on %d of %d pairs = %.6f%n", m.orderWins(), m.orderPairs(), m.orderFraction()));
        for (int l = 0; l < m.levels().length; l++) {
            b.append(String.format(Locale.ROOT, "  4 noise %2.0f%%      %d of %d presentations correct = %.6f%n", 100 * m.levels()[l], m.noiseCorrect()[l], m.lists() * m.draws(), m.noiseFraction(l)));
        }
        b.append(String.format(Locale.ROOT, "  readout step      median %.1f, min %.0f, max %d (time %.4f)%n", m.medianSteps(), min(Arrays.stream(m.steps()).asDoubleStream().toArray()),
                               Arrays.stream(m.steps()).max().orElse(0), m.medianSteps() * DT));
        b.append(String.format(Locale.ROOT, "  supplement        winner c at readout: median %.6f, min %.6f, max %.6f; best rival c: median %.3e, max %.3e%n",
                               median(m.winnerC()), min(m.winnerC()), Arrays.stream(m.winnerC()).max().orElse(Double.NaN), median(m.rivalC()),
                               Arrays.stream(m.rivalC()).max().orElse(Double.NaN)));
        return b.toString();
    }

    /** Per-list table of one readout. */
    static String listTable(Kg14Description d, Measures m) {
        StringBuilder b = new StringBuilder("chunk\tsize\tstep\twinnerC\tmargin\townMargin\tendWinnerC\tendMargin\tendOwnMargin\n");
        for (int j = 0; j < m.lists(); j++) {
            b.append(String.format(Locale.ROOT, "%d\t%d\t%d\t%.8e\t%.8e\t%.8e\t%.8e\t%.8e\t%.8e%n", j, d.chunkSize(j), m.steps()[j], m.winnerC()[j], m.margin()[j], m.ownMargin()[j], m.endWinnerC()[j], m.endMargin()[j], m.endOwnMargin()[j]));
        }
        return b.toString();
    }

    static double[][] probeTargets(Path file, int seed, int chunks) throws IOException {
        Map<String, Object> o = ProbeJson.object(ProbeJson.readGz(file));
        if (((Double) o.get("seed")).intValue() != seed) {
            throw new IllegalStateException(file + " is not seed " + seed);
        }
        if (!"all".equals(o.get("sum_over"))) {
            throw new IllegalStateException(file + " is not the printed-sum record");
        }
        double[][] t = ProbeJson.matrix(o.get("T"));
        if (t.length != chunks) {
            throw new IllegalStateException(t.length + " targets for " + chunks + " chunks");
        }
        return t;
    }

    // ------------------------------------------------------------------------------------------ the runs

    static long noiseSeed(int seed) { return SeedStreams.kg14NoiseSeed(seed); }

    /** Measure W(0) of each seed's field and write {@code before-seedN.txt} and {@code lists-before-seedN.tsv} into out. */
    static void before(Path out, int[] seeds) throws IOException {
        Files.createDirectories(out);
        for (int seed : seeds) {
            long t0 = System.nanoTime();
            Kg14Description field = Kg14Fixture.field(seed, ITEMS);
            Measures m = measure(frozen(field, startWeights(field)), noiseSeed(seed), DRAWS, LEVELS, DT);
            String text = describe("seed " + seed + " before learning, W(0), " + field.chunkCount() + " chunks", m);
            Files.writeString(out.resolve("before-seed" + seed + ".txt"), text);
            Files.writeString(out.resolve("lists-before-seed" + seed + ".tsv"), listTable(field, m));
            System.out.print(text);
            System.out.printf(Locale.ROOT, "  (%.0f s)%n", (System.nanoTime() - t0) / 1e9);
        }
    }

    /**
     * Run one seed: the measures on W(0), the span, the measures on the frozen weights after it, and the analysis. The
     * full record (about 660 MB of pass files at 440 passes) goes under {@code work}; the kept files go into {@code out}.
     *
     * @param targets T per chunk and item for d_j (the probe's)
     */
    static Verdict span(int seed, Kg14Description field, double[][] targets, int passes, int checkpointEvery, int draws,
                        Path work, Path out) throws IOException {
        Files.createDirectories(out);
        Files.createDirectories(work);
        long t0 = System.nanoTime();
        long noise = noiseSeed(seed);
        double[] w0 = startWeights(field);
        Measures before = measure(frozen(field, w0), noise, draws, LEVELS, DT);
        String head = describe("seed " + seed + " before learning, W(0), " + field.chunkCount() + " chunks", before);
        Files.writeString(out.resolve("before-seed" + seed + ".txt"), head);
        Files.writeString(out.resolve("lists-before-seed" + seed + ".tsv"), listTable(field, before));
        System.out.print(head);
        System.out.printf(Locale.ROOT, "  (before measured, %.0f s)%n", (System.nanoTime() - t0) / 1e9);

        Path records = work.resolve("records");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("seed", Integer.toString(seed));
        Kg14LearningProtocol.run(field, meta, Precision.COMPENSATED, DT, passes, checkpointEvery, records);
        System.out.printf(Locale.ROOT, "  (span of %d passes done, %.0f s)%n", passes, (System.nanoTime() - t0) / 1e9);

        int chunks = field.chunkCount();
        SparseRows rows = layout(field);
        Kg14LearningProtocol.Checkpoint last = Kg14LearningProtocol.readCheckpoint(records.resolve(Kg14LearningProtocol.checkpointFile(passes)));
        Measures after = measure(frozen(field, last.weights()), noise, draws, LEVELS, DT);
        String tail = describe("seed " + seed + " after " + passes + " passes, frozen float(hi - lo), " + chunks + " chunks", after);
        Files.writeString(out.resolve("after-seed" + seed + ".txt"), tail);
        Files.writeString(out.resolve("lists-after-seed" + seed + ".tsv"), listTable(field, after));
        System.out.print(tail);

        StringBuilder trajectory = new StringBuilder("passes\texactPicks\tmedian d_j\tmax d_j\tE1c (d_j <= .1)\tE1 (d_j < 1)\n");
        int multi = 0;
        for (int j = 0; j < chunks; j++) {
            if (field.chunkSize(j) > 1) {
                multi++;
            }
        }
        double[] dEnd = null;
        double[] prev = null;
        double worstRise = 0;
        for (int p = 0; p <= passes; p += checkpointEvery) {
            Kg14LearningProtocol.Checkpoint cp = Kg14LearningProtocol.readCheckpoint(records.resolve(Kg14LearningProtocol.checkpointFile(p)));
            int picks = 0;
            for (int j = 0; j < chunks; j++) {
                if (cp.winner()[j] == j) {
                    picks++;
                }
            }
            double[] d = dj(rows, w0, cp.weights(), targets);
            double[] real = Arrays.stream(d).filter(v -> !Double.isNaN(v)).toArray();
            long e1c = Arrays.stream(real).filter(v -> v <= 0.1).count(), e1 = Arrays.stream(real).filter(v -> v < 1).count();
            trajectory.append(String.format(Locale.ROOT, "%d\t%d\t%.6f\t%.6f\t%d\t%d%n", p, picks, median(real), Arrays.stream(real).max().orElse(Double.NaN), e1c, e1));
            if (prev != null) {
                for (int j = 0; j < chunks; j++) {
                    if (!Double.isNaN(d[j])) {
                        worstRise = Math.max(worstRise, d[j] - prev[j]);
                    }
                }
            }
            prev = d;
            dEnd = d;
        }
        Passes scan = scanPasses(records, passes);
        double[] real = Arrays.stream(dEnd).filter(v -> !Double.isNaN(v)).toArray();
        Verdict v = judge(before, after);
        StringBuilder s = new StringBuilder();
        s.append(String.format(Locale.ROOT, "seed %d, %d passes, %d trials, %d multi-item chunks%n", seed, passes, scan.trials(), multi));
        s.append(String.format(Locale.ROOT, "d_j at the end: median %.6f, max %.6f; E1c (d_j <= .1) %d of %d; E1 (d_j < 1) %d of %d; largest rise of d_j between checkpoints %.3e%n",
                               median(real), Arrays.stream(real).max().orElse(Double.NaN), Arrays.stream(real).filter(x -> x <= 0.1).count(), multi,
                               Arrays.stream(real).filter(x -> x < 1).count(), multi, worstRise));
        s.append(String.format(Locale.ROOT, "N3 (largest non-winner gate integral over the winner's): %.6e at trial %d%n", scan.n3(), scan.n3Trial()));
        s.append(String.format(Locale.ROOT, "learning trials: %d of %d won by the trial's own chunk, %d with no winner%n", scan.ownWins(), scan.trials(), scan.noWinner()));
        s.append(String.format(Locale.ROOT, "margin better under the old rule (at the crossing): %s%n", marginBetterAtCrossing(before, after)));
        s.append(String.format(Locale.ROOT, "verdict: exact no worse %s, margin better %s, order better %s, noise better %s -> capability %s%n",
                               v.exactNoWorse(), v.marginBetter(), v.orderBetter(), v.noiseBetter(), v.met() ? "MET" : "NOT MET"));
        s.append("trajectory (checkpoints):\n").append(trajectory);
        Files.writeString(out.resolve("span-seed" + seed + ".txt"), s.toString());
        System.out.print(s);

        // The kept record: the manifest and the checkpoints (23 at the full span), not the pass files.
        Path kept = Files.createDirectories(out.resolve("records"));
        try (var stream = Files.list(records)) {
            for (Path f : (Iterable<Path>) stream::iterator) {
                String name = f.getFileName().toString();
                if (!name.startsWith("pass-")) {
                    Files.copy(f, kept.resolve(name), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        System.out.printf(Locale.ROOT, "  (seed %d done, %.0f s)%n", seed, (System.nanoTime() - t0) / 1e9);
        return v;
    }

    /**
     * Measure 2 only (clean readouts, no noise draws), under both rules, for W(0) and for each checkpoint file given:
     * {@code margins <out> <seed> <checkpoint>...}. Writes {@code margins-seedN.txt}.
     */
    static void margins(Path out, int seed, List<Path> checkpoints) throws IOException {
        Files.createDirectories(out);
        Kg14Description field = Kg14Fixture.field(seed, ITEMS);
        StringBuilder b = new StringBuilder();
        List<String> labels = new ArrayList<>();
        List<Measures> ms = new ArrayList<>();
        labels.add("before (W(0))");
        ms.add(measure(frozen(field, startWeights(field)), noiseSeed(seed), 0, LEVELS, DT));
        for (Path cp : checkpoints) {
            Kg14LearningProtocol.Checkpoint c = Kg14LearningProtocol.readCheckpoint(cp);
            labels.add("after " + c.passes() + " passes");
            ms.add(measure(frozen(field, c.weights()), noiseSeed(seed), 0, LEVELS, DT));
        }
        for (int i = 0; i < ms.size(); i++) {
            Measures m = ms.get(i);
            b.append(String.format(Locale.ROOT, "seed %d %s: exact %d of %d; margin at trial end (amendment 1): median %.6f, min %.6f (own chunk: median %.6f, min %.6f); at the crossing (old rule): median %.6f, min %.6f%n",
                                   seed, labels.get(i), m.exact(), m.lists(), m.medianEndMargin(), m.minEndMargin(), m.medianEndOwnMargin(), m.minEndOwnMargin(), m.medianMargin(), m.minMargin()));
        }
        Measures first = ms.get(0), last = ms.get(ms.size() - 1);
        b.append(String.format(Locale.ROOT, "seed %d margin better under amendment 1 (median up, min not down): %s; under the old rule: %s%n", seed,
                               last.medianEndMargin() > first.medianEndMargin() && last.minEndMargin() >= first.minEndMargin(), marginBetterAtCrossing(first, last)));
        Files.writeString(out.resolve("margins-seed" + seed + ".txt"), b.toString());
        Files.writeString(out.resolve("lists-margins-before-seed" + seed + ".tsv"), listTable(field, first));
        Files.writeString(out.resolve("lists-margins-after-seed" + seed + ".tsv"), listTable(field, last));
        System.out.print(b);
    }

    /** Measure the frozen weights of a checkpoint record, no learning: writes {@code <label>-seedN.txt} and the list table. */
    static Measures remeasure(Path out, Path checkpoint, String label, int seed) throws IOException {
        Files.createDirectories(out);
        Kg14Description field = Kg14Fixture.field(seed, ITEMS);
        Kg14LearningProtocol.Checkpoint cp = Kg14LearningProtocol.readCheckpoint(checkpoint);
        Measures m = measure(frozen(field, cp.weights()), noiseSeed(seed), DRAWS, LEVELS, DT);
        String text = describe("seed " + seed + " " + label + ", checkpoint at " + cp.passes() + " passes, frozen float(hi - lo), " + field.chunkCount() + " chunks", m);
        Files.writeString(out.resolve(label + "-seed" + seed + ".txt"), text);
        Files.writeString(out.resolve("lists-" + label + "-seed" + seed + ".tsv"), listTable(field, m));
        System.out.print(text);
        return m;
    }

    /**
     * {@code before <out> <seed>...} measures W(0); {@code span <out> <work> <passes> <seed>} runs one seed and its
     * measures; {@code remeasure <out> <checkpoint file> <label> <seed>} measures a kept checkpoint.
     */
    public static void main(String[] args) throws IOException {
        List<String> a = new ArrayList<>(Arrays.asList(args));
        if (a.size() >= 3 && a.get(0).equals("before")) {
            before(Path.of(a.get(1)), a.subList(2, a.size()).stream().mapToInt(Integer::parseInt).toArray());
        } else if (a.size() == 5 && a.get(0).equals("span")) {
            int seed = Integer.parseInt(a.get(4));
            Kg14Description field = Kg14Fixture.field(seed, ITEMS);
            double[][] t = probeTargets(Path.of("docs/masking-field/rdr-099/probe_printed_trial0_seed" + seed + ".json.gz"), seed, field.chunkCount());
            span(seed, field, t, Integer.parseInt(a.get(3)), Kg14LearningProtocol.CHECKPOINT_PASSES, DRAWS,
                 Path.of(a.get(2)).resolve("seed" + seed), Path.of(a.get(1)));
        } else if (a.size() >= 4 && a.get(0).equals("margins")) {
            margins(Path.of(a.get(1)), Integer.parseInt(a.get(2)), a.subList(3, a.size()).stream().map(Path::of).toList());
        } else if (a.size() == 5 && a.get(0).equals("remeasure")) {
            remeasure(Path.of(a.get(1)), Path.of(a.get(2)), a.get(3), Integer.parseInt(a.get(4)));
        } else {
            System.err.println("usage: before <out> <seed>... | span <out> <work> <passes> <seed> | remeasure <out> <checkpoint> <label> <seed> | margins <out> <seed> <checkpoint>...");
            System.exit(2);
        }
    }
}
