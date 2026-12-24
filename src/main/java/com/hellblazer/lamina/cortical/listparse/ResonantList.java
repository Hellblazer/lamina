// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Gates;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;

import java.util.Arrays;
import java.util.Objects;
import java.util.SplittableRandom;

/**
 * The closed loop between KG14's chunk field and LIST PARSE's item layers (RDR-103). LIST PARSE's layer 4 {@code X} excites the chunks through
 * KG14's learned bottom-up weights and inhibits them through the feedforward off-surround of KG14's eq 6, and the chunk's read-back
 * ({@code Σ_J f1(c_J) z_J M_Ji}) enters layer 6: chunk, layer 6, layer 4 and chunk are one positive loop, which is the resonance; the chunk gates end it.
 *
 * <p>The loop. Each step, before KG14's own step, chunk J receives by operator splitting (the placement of RDR-102's cue)
 * <pre>
 *   c_J += (dt / 4) [ (1 - c_J) R B g_X Σ_{i∈J} [X_i]+ Z^X_i W_iJ  -  (c_J + F) E L g_X Σ_{k∉J} [X_k]+ Z^X_k ]
 *   dZ^X_i/dt = eps (1 - Z^X_i) - Z^X_i (lambda g_X [X_i]+ + mu (g_X [X_i]+)^2)
 * </pre>
 * the first term inside eq 6's excitatory factor {@code (1 - c)}, the second inside its inhibitory factor {@code (c + F)}. R B is eq 6's
 * bottom-up coefficient; E, F and L are the field's {@link Kg14Params}; every item outside J inhibits with weight 1, as {@link Kg14Circuit} reads
 * the print. Z^X is eq 7's gate on the signal {@code g_X [X]+}, one per item, serving both sums. KG14's own item layers get no input, so its own sums are
 * zero and these two terms replace them. g_X maps LIST PARSE's layer 4 onto the range KG14's gains were calibrated in; it is a constructor parameter with
 * no default (calibrated in Phase 3).
 *
 * <p>The read-back into layer 6, by operator splitting at the step as {@link ListRecall} adds it. In {@link #store}, {@link #probe} and, after the
 * cue, {@link #recall}: {@code Y_i += dt (1 - Y_i) H(Y_i) Σ_J f1(c_J) z_J M_Ji}, with z_J the chunk gate when the gates are on and H the Heaviside of
 * the live Y of the step when the H form is on. During the recall cue it is {@code Y_i += dt (1 - Y_i) Σ_J f1(c_J) M_Ji}, ungated and without H: the
 * volitional read-out of the cue (RDR-103 Key Discoveries 21 and 25). With every option off {@link #recall} is {@link ListRecall#run}, bit for bit.
 *
 * <p>The clock is LIST PARSE's: an item every {@link ListParseProtocol#IOI} units, KG14's chunk dynamics (eq 6's time scale 4) on that clock.
 * With the loop closed one run of the field cannot serve several readouts, so {@link #recall} runs the field once per readout.
 */
public final class ResonantList {

    /** The three options, each off in {@link #OPEN}. */
    public record Options(boolean loopClosed, Kg14Gates gates, boolean hForm) {
        public static final Options OPEN = new Options(false, Kg14Gates.OFF, false);

        public Options {
            Objects.requireNonNull(gates, "gates");
        }
    }

    /**
     * What a run records when one is passed (null records nothing and allocates nothing in the step loop). All at the state before each
     * step, after the cue of that step is written, as {@code ListRecall.FieldTrace} reads it; {@link #y} after the read-back of that step.
     */
    public static final class Trace {
        /** Whether {@link #y} is recorded. */
        public final boolean withY;
        /** {@code [member][step]}: c of the cued chunk ({@link #store}: the committed chunk). */
        public float[][] cued;
        /** {@code [member][step]}: the sum of c over every chunk. */
        public float[][] sum;
        /** {@code [member][step][item]}: layer 6 of the first readout ({@link #store}: of the presentation). Only when {@link #withY}. */
        public float[][][] y;

        public Trace(boolean withY) { this.withY = withY; }
    }

    /**
     * What {@link #settle} and {@link #probe} read: the chunk and the field's c at the reading.
     *
     * @param chunk the largest chunk when it is above KG14's threshold ({@link Kg14Params#THRESHOLD}, eq 11), else -1; the first of equals
     * @param c     c of every chunk at {@code step}
     * @param step  the step the reading was taken at: the number of steps taken since the first onset
     */
    public record Reading(int chunk, float[] c, long step) {}

    /**
     * A probe's two readings: at the final item's onset (the early winner) and {@link #SETTLE_UNITS} after it (the takeover). With no final item, the
     * onset is the time the item would have come after the delay, and the second reading is the screen's.
     */
    public record Probed(Reading atOnset, Reading atReadout) {}

    /**
     * Study lever (lamina-c5b, RDR-103's reported-only controls), off unless passed to {@link #probePerformed}: the read-back current into layer 6,
     * {@code sum_i sum_J f1(c_J) z_J M_Ji} (the term of eq 3 before the shunt and the H factor), integrated over time with {@code dt}, split by the source
     * chunk J into the chunks that {@code committed} names (those with a committed row) and every other chunk, and in two phases: before the final item's onset
     * (the prefix and the delay) and from the onset to the second reading. Beside it, the same split of the drive the step applies: the current after
     * the shunt {@code (1 - Y_i)} and the H factor {@code H(Y_i)}, which is what the step adds to {@code Y_i}, summed over the items. The first four are the
     * current before the shunt and H; the applied four are exactly the sum over the items of the increment of Y that the read-back makes. The steps counted
     * in each phase are kept. It only reads: the run is the run without it, bit for bit.
     */
    public static final class ReadBackSplit {
        private final boolean[] committed;
        private double committedBefore, restBefore, committedAfter, restAfter;
        private double appliedCommittedBefore, appliedRestBefore, appliedCommittedAfter, appliedRestAfter;
        private long stepsBefore, stepsAfter;

        /** @param committed for each chunk of the field, whether it has a committed row */
        public ReadBackSplit(boolean[] committed) {
            this.committed = committed.clone();
        }

        public double committedBefore() { return committedBefore; }

        public double restBefore() { return restBefore; }

        public double committedAfter() { return committedAfter; }

        public double restAfter() { return restAfter; }

        /** The drive after the shunt and H, by the same sources and phases ({@code Σ_i dt (1 - Y_i) H(Y_i) f1 z M_Ji}); what the step adds to Y. */
        public double appliedCommittedBefore() { return appliedCommittedBefore; }

        public double appliedRestBefore() { return appliedRestBefore; }

        public double appliedCommittedAfter() { return appliedCommittedAfter; }

        public double appliedRestAfter() { return appliedRestAfter; }

        /** The steps recorded before the final item's onset and from it to the second reading. */
        public long stepsBefore() { return stepsBefore; }

        public long stepsAfter() { return stepsAfter; }

        int chunks() { return committed.length; }

        void countStep(boolean after) {
            if (after) {
                stepsAfter++;
            } else {
                stepsBefore++;
            }
        }

        void add(int chunk, boolean after, double current, double applied) {
            if (committed[chunk]) {
                if (after) {
                    committedAfter += current;
                    appliedCommittedAfter += applied;
                } else {
                    committedBefore += current;
                    appliedCommittedBefore += applied;
                }
            } else if (after) {
                restAfter += current;
                appliedRestAfter += applied;
            } else {
                restBefore += current;
                appliedRestBefore += applied;
            }
        }
    }

    /** Time units after the presentation ends (or the final item's onset) at which the settled chunk is read. */
    public static final int SETTLE_UNITS = 10; // engineering: RDR-103's settled reading, 10 time units after the presentation ends, as RDR-102's recognition measure

    private static final int CAPACITY = 40; // engineering: performances kept per cue, as ListRecall

    /**
     * g_X, the gain that maps LIST PARSE's layer 4 onto KG14's range (Critical Assumption 9), a calibrated constant: the gain with the most lists recognized on
     * seeds 11 to 18 over g = .0845 x {1/64 ... 8}. The loop feed included the bottom-up sum and feedforward off-surround with the per-item gate Z^X on g_X [X_i]+.
     * The per-chunk gates z_J and the H form were off. Recognition was read at the settled chunk (the largest chunk above .2, 10 time units after the presentation ends), with ties going to the smaller gain.
     * The chosen gain, .0845 x 1/4, recognized 56 of 80 lists. The 80 lists comprise 56 distinct ordered lists and 38 distinct item sets.
     * The gain recognized 19 of 30 lists on held-out seeds 100 to 102 against STORE 2's x at 22. The records in docs/list-resonance/calibrate/ also report
     * RDR-102's first-crossing reading.
     */
    public static final float G_X = 0.021125f; // engineering: calibrated, RDR-103 Phase 3 recognition sweep at the settled chunk, seeds 11 to 18, held-out check seeds 100 to 102

    private final ListRecall recall;
    private final float gX;
    private final Options options;
    private final float readBackGate;
    private final float gateGain;
    private final float readBackThreshold;

    /** The circuit at the calibrated gain {@link #G_X}. */
    public ResonantList(ListRecall recall, Options options) {
        this(recall, G_X, options);
    }

    /**
     * @param recall  the cue, the motor side and the item layers' constants, as {@link ListRecall} holds them
     * @param gX      the gain that maps LIST PARSE's layer 4 onto KG14's range (Critical Assumption 9); tests and the sweep choose their own, the calibrated value is {@link #G_X}
     * @param options the loop, gate and H options
     */
    public ResonantList(ListRecall recall, float gX, Options options) {
        this(recall, gX, options, Float.NaN, gX, Float.NaN);
    }

    private ResonantList(ListRecall recall, float gX, Options options, float readBackGate, float gateGain, float readBackThreshold) {
        this.recall = Objects.requireNonNull(recall, "recall");
        if (!(gX >= 0f) || Float.isInfinite(gX)) {
            throw new IllegalArgumentException("g_X " + gX);
        }
        this.gX = gX;
        this.options = Objects.requireNonNull(options, "options");
        this.readBackGate = readBackGate;
        this.gateGain = gateGain;
        this.readBackThreshold = readBackThreshold;
    }

    /**
     * Test lever: force the z that multiplies the read-back {@code f1(c_J) z_J M_Ji} to {@code z} for every chunk. The chunk's own gate, and so
     * its self-excitation, is untouched. Only the read-back reads it.
     */
    public ResonantList withReadBackGate(float z) {
        return new ResonantList(recall, gX, options, z, gateGain, readBackThreshold);
    }

    /**
     * Test lever: the gain on the signal that depletes the loop's gates Z^X, {@code dZ^X/dt = eps (1 - Z^X) - Z^X (lambda s + mu s^2)} with
     * {@code s = g [X]+}, in place of g_X. The loop's feed keeps g_X; only the gates' own depletion reads it. The default is g_X.
     */
    public ResonantList withGateSignalGain(float g) {
        if (!(g >= 0f) || Float.isInfinite(g)) {
            throw new IllegalArgumentException("gate signal gain " + g);
        }
        return new ResonantList(recall, gX, options, readBackGate, g, readBackThreshold);
    }

    /**
     * Test lever, RDR-103 Alternative 3's threshold alone (lamina-uii.1.5.7 spike): in {@link #probe} and {@link #probePerformed} the read-back
     * signal is {@code f1([c_J - gamma]+)} in place of {@code f1(c_J)}, so that only a chunk past {@code gamma} reads its row back, as GK11 eq 13 and
     * GM00's {@code u_j+} threshold it. G08's f1 and its gain stay; GK11's f2 is not taken. {@link #store} and {@link #recall} keep f1(c_J). Off by default.
     */
    public ResonantList withReadBackThreshold(float gamma) {
        if (!(gamma >= 0f) || Float.isInfinite(gamma)) {
            throw new IllegalArgumentException("read-back threshold " + gamma);
        }
        return new ResonantList(recall, gX, options, readBackGate, gateGain, gamma);
    }

    // ------------------------------------------------------------------ the loop

    /** The loop's chunk terms over a field's sets and weights, built once so that a step allocates nothing. */
    private static final class Loop {
        private final int items, nc;
        private final int[][] sets;
        private final float[][] w; // W_iJ of each chunk's items, in the order of sets
        private final float riseCoef, fall, floor; // R B; E L; F
        private float[] v = new float[0];

        Loop(Kg14Description field) {
            items = field.items();
            nc = field.chunkCount();
            sets = field.sets();
            float[] dense = field.w();
            w = new float[nc][];
            for (int j = 0; j < nc; j++) {
                w[j] = new float[sets[j].length];
                for (int k = 0; k < sets[j].length; k++) {
                    w[j][k] = dense[sets[j][k] * nc + j]; // [item][chunk]
                }
            }
            Kg14Params p = field.params();
            riseCoef = Kg14Params.R * Kg14Params.B;
            fall = p.e() * p.l();
            floor = p.f();
        }

        void apply(float gX, float[] x, float[] zx, float[] c, int batch, float dt) {
            if (v.length != items * batch) {
                v = new float[items * batch];
            }
            float step = dt / Kg14Params.TIME_SCALE;
            for (int b = 0; b < batch; b++) {
                float total = 0f;
                for (int i = 0; i < items; i++) {
                    float s = gX * Math.max(x[i * batch + b], 0f) * zx[i * batch + b]; // the gated signal g_X [X]+ Z^X
                    v[i * batch + b] = s;
                    total += s;
                }
                for (int j = 0; j < nc; j++) {
                    float in = 0f, inside = 0f;
                    int[] set = sets[j];
                    float[] wj = w[j];
                    for (int k = 0; k < set.length; k++) {
                        float s = v[set[k] * batch + b];
                        in += s * wj[k];
                        inside += s;
                    }
                    int at = j * batch + b;
                    c[at] += step * ((1f - c[at]) * riseCoef * in - (c[at] + floor) * fall * (total - inside));
                }
            }
        }
    }

    /**
     * One split step of the loop's chunk terms on {@code c} ({@code [chunk][batch]}, in place) from LIST PARSE's layer 4 {@code x}
     * ({@code [item][batch]}) and the item gates {@code zx} ({@code [item][batch]}, not changed). Builds its tables on each call: for tests.
     */
    static void splitLoop(Kg14Description field, float gX, float[] x, float[] zx, float[] c, int batch, float dt) {
        new Loop(field).apply(gX, x, zx, c, batch, dt);
    }

    /**
     * One Euler step of Z^X ({@code [item][batch]}, in place) from layer 4 {@code x}: {@code dZ/dt = eps (1 - Z) - Z (lambda s + mu s^2)}
     * with {@code s = g_X [X]+}.
     *
     * <p>A known limit in single precision (lamina-tj7.16). The increment is added to {@code zx} without compensation. At 20,000 steps
     * per unit it is below half a float ulp at the item activities a run reaches (X at most .2121 on the measured draw), and Z^X stays
     * exactly 1; in double, and in float at 500 steps per unit, its minimum is .992021 (.992089 in float at 2,000 steps). The gate
     * therefore differs from the equation's by at most .8 percent ({@code ResonantListGatePrecisionTest}, slow, one draw: seed 100,
     * n = 5). Not measured: the effect on a scored outcome, because Z feeds back into X and the double comparison ran open-loop.
     * The update is left as it is so that earlier runs stay bit-identical; the outstar increments are compensated.
     */
    static void splitGate(float gX, float[] x, float[] zx, int batch, float dt) {
        for (int q = 0; q < zx.length; q++) {
            float s = gX * Math.max(x[q], 0f); // eq 7 p. 010, signal g_X X
            zx[q] += dt * Kernels.habituativeRate(zx[q], s, Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU);
        }
    }

    /** KG14's field with the loop's gates Z^X and the lists of active chunks, for {@code batch} members. */
    final class Engine { // package-private for the tests of the read-back split (lamina-c5b)
        final Kg14Circuit kg;
        final int batch, items, nc;
        private final Loop loop;
        private final float[] zx;
        private final int[][] act;
        private final float[][] f1;
        private final int[] actCount;
        private final float h3;

        Engine(Kg14Description field, int batch) {
            this.batch = batch;
            this.items = field.items();
            this.nc = field.chunkCount();
            this.kg = new Kg14Circuit(field, batch, null, Kg14Selection.PRINTED, Kg14Params.LEARNING_RATE, options.gates());
            kg.reset();
            this.loop = options.loopClosed() ? new Loop(field) : null;
            this.zx = new float[items * batch];
            Arrays.fill(zx, 1f);
            this.act = new int[batch][nc];
            this.f1 = new float[batch][nc];
            this.actCount = new int[batch];
            this.h3 = recall.params().f1Cube();
        }

        /** The chunk cells above 0 and their f1 (eq 4), as {@code ListRecall.run} builds them. */
        void computeF1() {
            computeF1(Float.NaN);
        }

        /** {@link #computeF1()}, or with {@code gamma} not NaN the chunk cells above {@code gamma} and their {@code f1([c - gamma]+)} (Alternative 3's threshold). */
        void computeF1(float gamma) {
            float[] c = kg.upper().state();
            boolean plain = Float.isNaN(gamma);
            for (int b = 0; b < batch; b++) {
                int k = 0;
                for (int j = 0; j < nc; j++) {
                    float cj = c[j * batch + b];
                    if (plain) {
                        if (cj > 0f) { // f1 acts on [c]+
                            act[b][k] = j;
                            f1[b][k++] = Kernels.hill(cj, 3, h3); // eq 4 p. 096: C^3 / (1e-6^3 + C^3)
                        }
                    } else if (cj > gamma) { // RDR-103 Alternative 3: GK11 eq 13 thresholds the read-back signal
                        act[b][k] = j;
                        f1[b][k++] = Kernels.hill(cj - gamma, 3, h3); // eq 4 p. 096 at [c - gamma]+
                    }
                }
                actCount[b] = k;
            }
        }

        /**
         * Member b's read-back into layer 6 ({@code lower} is LIST PARSE's lower slab, Y after X): {@code Y_i += dt (1 - Y_i) [H(Y_i)] Σ_J f1 [z_J] M_Ji}.
         * Plain (neither gate nor H) is {@code ListRecall.run}'s term, operation for operation.
         */
        void readBack(float[] lower, float[] m, float dt, boolean useGate, boolean useH, int b) {
            int yAt = items * batch;
            for (int i = 0; i < items; i++) {
                float td = 0f;
                for (int q = 0; q < actCount[b]; q++) {
                    int j = act[b][q];
                    td += useGate ? f1[b][q] * gateOf(j, b) * m[j * items + i] : f1[b][q] * m[j * items + i];
                }
                int at = yAt + i * batch + b;
                lower[at] += useH ? dt * (1f - lower[at]) * Kernels.heaviside(lower[at]) * td : dt * (1f - lower[at]) * td;
            }
        }

        /**
         * {@link ReadBackSplit}: member 0's read-back of this step, by source chunk, from the chunk cells and f1 of {@link #computeF1} and the Y that
         * {@link #readBack} is about to update (reads only; call it before {@code readBack}). The current is {@code dt f1 z Σ_i M_Ji}; the applied drive is
         * {@code dt f1 z Σ_i (1 - Y_i) [H(Y_i)] M_Ji}, the form of {@code readBack}, so that summed over the sources it is the sum of the increments of Y.
         */
        void splitReadBack(ReadBackSplit split, float[] lower, float[] m, float dt, boolean useGate, boolean useH, boolean after) {
            int yAt = items * batch;
            split.countStep(after);
            for (int q = 0; q < actCount[0]; q++) {
                int j = act[0][q];
                float w = useGate ? f1[0][q] * gateOf(j, 0) : f1[0][q];
                double sum = 0.0, applied = 0.0;
                for (int i = 0; i < items; i++) {
                    float mji = m[j * items + i];
                    float y = lower[yAt + i * batch];
                    sum += mji;
                    float room = 1f - y;
                    applied += (useH ? room * Kernels.heaviside(y) : room) * (double) mji;
                }
                split.add(j, after, (double) dt * w * sum, (double) dt * w * applied);
            }
        }

        private float gateOf(int j, int b) {
            return Float.isNaN(readBackGate) ? kg.chunkGate(j, b) : readBackGate;
        }

        boolean readBackGated() { return options.gates().on() || !Float.isNaN(readBackGate); }

        /** The loop's two split updates from LIST PARSE's layer 4 (the first block of {@code lower}), before KG14's own step; nothing with the loop open. */
        void loopStep(float[] lower, float dt) {
            if (loop != null) {
                loop.apply(gX, lower, zx, kg.upper().state(), batch, dt);
                splitGate(gateGain, lower, zx, batch, dt);
            }
        }
    }

    // ------------------------------------------------------------------ recall

    /**
     * Cue KG14 chunk {@code chunks[b]} in member b, working memory empty, once per readout when the loop is closed (one run of the field serves every
     * readout when it is open), and return per readout the items each member performed, as {@link ListRecall#run}.
     *
     * @param trace the field's trajectory of readout 0, or null
     */
    public int[][][] recall(Kg14Description field, int[] chunks, ListRecall.Readout[] readouts, long seed, Trace trace) {
        int batch = chunks.length, n = field.items(), nc = field.chunkCount(), nr = readouts.length;
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        var d = ListParseDescription.of(n, new int[][] {all}, recall.params().withTopDown(false)); // one inert cell, no top-down term: the read-back is added below
        var pcs = new ListParsePerformanceCircuit[nr];
        for (int r = 0; r < nr; r++) {
            pcs[r] = new ListParsePerformanceCircuit(d, recall.motor(), batch, CAPACITY);
            pcs[r].reset();
            if (readouts[r].m().length != nc * n) {
                throw new IllegalArgumentException("readout " + r + " has " + readouts[r].m().length + " weights, not " + nc * n);
            }
        }
        float noiseSd = recall.noiseSd();
        int spu = recall.stepsPerUnit();
        float[][] noise = new float[batch][n];
        if (noiseSd > 0f) {
            for (int b = 0; b < batch; b++) {
                var rng = new SplittableRandom(seed + b);
                for (int i = 0; i < n; i++) {
                    noise[b][i] = noiseSd * (float) gaussian(rng);
                }
            }
        }
        float total = recall.volitionOn() + (recall.runUnits() > 0 ? recall.runUnits() : 12f * 5 + 40f); // engineering: as ListRecall.run, a wide margin for a list of 5
        long end = Math.round((double) total * spu);
        if (trace != null) {
            trace.cued = new float[batch][(int) end];
            trace.sum = new float[batch][(int) end];
            if (trace.withY) {
                trace.y = new float[batch][(int) end][n];
            }
        }
        if (options.loopClosed()) {
            for (int r = 0; r < nr; r++) { // the loop closed: the field is read by layer 4, so each readout has its own run of it
                runLane(new Engine(field, batch), new int[] {r}, pcs, readouts, chunks, noise, end, r == 0 ? trace : null);
            }
        } else {
            int[] every = new int[nr];
            Arrays.setAll(every, r -> r);
            runLane(new Engine(field, batch), every, pcs, readouts, chunks, noise, end, trace);
        }
        int[][][] out = new int[nr][batch][];
        for (int r = 0; r < nr; r++) {
            for (int b = 0; b < batch; b++) {
                int k = Math.min(pcs[r].selections(b), CAPACITY);
                out[r][b] = new int[k];
                for (int q = 0; q < k; q++) {
                    out[r][b][q] = pcs[r].selectedItem(b, q);
                }
            }
        }
        return out;
    }

    /** One run of one field against the readouts {@code rs}: the step loop of {@link ListRecall#run} with the loop and the gated read-back added. */
    private void runLane(Engine e, int[] rs, ListParsePerformanceCircuit[] pcs, ListRecall.Readout[] readouts, int[] chunks, float[][] noise, long end,
                         Trace trace) {
        int batch = chunks.length, n = e.items, spu = recall.stepsPerUnit();
        float dt = 1f / spu;
        float cue = recall.cueGain() / Kg14Params.TIME_SCALE; // 4 dc/dt = ... + (1 - c) I
        long cueEnd = Math.round((double) recall.cueUnits() * spu);
        long von = Math.round((double) recall.volitionOn() * spu), noiseOn = von + (long) ListRecall.NOISE_DELAY * spu;
        float noiseSd = recall.noiseSd();
        boolean useGate = e.readBackGated(), useH = options.hForm();
        for (long s = 0; s < end; s++) {
            float[] c = e.kg.upper().state(); // [chunk][batch]; re-read each step, the module may swap its buffers
            if (s < cueEnd) {
                for (int b = 0; b < batch; b++) {
                    int at = chunks[b] * batch + b;
                    c[at] += dt * cue * (1f - c[at]);
                }
            }
            if (trace != null) {
                for (int b = 0; b < batch; b++) {
                    float sumC = 0f;
                    for (int j = 0; j < e.nc; j++) {
                        sumC += c[j * batch + b];
                    }
                    trace.cued[b][(int) s] = c[chunks[b] * batch + b];
                    trace.sum[b][(int) s] = sumC;
                }
            }
            e.computeF1();
            boolean cuePhase = s < cueEnd; // the cue's read-back is the volitional one: ungated, without H
            for (int r : rs) {
                var pc = pcs[r];
                float[] m = readouts[r].m();
                float[] lower = pc.storage().lower().state();
                Arrays.fill(pc.input(), 0f);
                for (int b = 0; b < batch; b++) {
                    pc.setVolition(b, s >= von ? 1f : 0f);
                    if (noiseSd > 0f && s == (readouts[r].noiseHeld() ? 0L : noiseOn)) {
                        for (int i = 0; i < n; i++) {
                            pc.setNoise(i, b, noise[b][i]);
                        }
                    }
                    e.readBack(lower, m, dt, !cuePhase && useGate, !cuePhase && useH, b);
                }
                if (trace != null && trace.withY && r == 0) {
                    for (int b = 0; b < batch; b++) {
                        for (int i = 0; i < n; i++) {
                            trace.y[b][(int) s][i] = lower[n * batch + i * batch + b];
                        }
                    }
                }
                e.loopStep(lower, dt); // one readout per lane when the loop is closed; with it open this does nothing
            }
            e.kg.step(dt);
            for (int r : rs) {
                pcs[r].step(dt);
            }
        }
    }

    // ------------------------------------------------------------------ store

    /**
     * Present {@code list} from rest to LIST PARSE with the options of this run and the rows {@code m} in place ({@code [chunk][item]}, as
     * {@link ListStore#rows}), and return the row of the committed chunk {@code chunk}: the gate-weighted time average of Y over {@code window}, eq 8's
     * limit as {@code a2} goes to 0 under the commitment gate (RDR-102 erratum), as {@link ListStore#learn} sets it, floored at {@link ListStore#TAP_FLOOR}. The loop runs through the
     * presentation, KG14's own item layers get no input, and the read-back of every chunk enters layer 6 as the options say. One presentation: the passes
     * to a settled row belong to the caller.
     *
     * @param trace the committed chunk's c, the field's total c and layer 6 of the presentation, or null
     */
    public float[] store(Kg14Description field, int chunk, int[] list, float[] m, ListStore.Window window, int stepsPerUnit, Trace trace) {
        int n = field.items(), nc = field.chunkCount();
        if (m.length != nc * n) {
            throw new IllegalArgumentException(m.length + " weights, not " + nc * n);
        }
        int[] set = list.clone();
        Arrays.sort(set);
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {set}, recall.params().withTopDown(false)), 1);
        lp.reset();
        var e = new Engine(field, 1);
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, stepsPerUnit);
        float dt = protocol.dt();
        long from = Math.round(window.from() * stepsPerUnit), to = Math.round(window.to() * stepsPerUnit);
        long presented = protocol.steps();
        float[] row = new float[n], lo = new float[n];
        long open = 0;
        if (trace != null) {
            trace.cued = new float[1][(int) to];
            trace.sum = new float[1][(int) to];
            if (trace.withY) {
                trace.y = new float[1][(int) to][n];
            }
        }
        boolean useGate = e.readBackGated(), useH = options.hForm();
        for (long s = 0; s < to; s++) {
            if (s < presented) {
                protocol.write(s, lp.input(), n, 0, 1);
            } else {
                Arrays.fill(lp.input(), 0f);
            }
            if (s >= from) { // the commitment gate g = 1 of the committed chunk, at the state before the step
                open++;
                outstar(row, lo, lp, 1f / open);
            }
            if (trace != null) {
                float[] c = e.kg.upper().state();
                float sumC = 0f;
                for (int j = 0; j < nc; j++) {
                    sumC += c[j];
                }
                trace.cued[0][(int) s] = c[chunk];
                trace.sum[0][(int) s] = sumC;
            }
            e.computeF1();
            float[] lower = lp.lower().state();
            e.readBack(lower, m, dt, useGate, useH, 0);
            if (trace != null && trace.withY) {
                for (int i = 0; i < n; i++) {
                    trace.y[0][(int) s][i] = lower[n + i];
                }
            }
            e.loopStep(lower, dt);
            e.kg.step(dt);
            lp.step(dt);
        }
        for (int i = 0; i < n; i++) {
            row[i] = Math.max(row[i], ListStore.TAP_FLOOR);
        }
        return row;
    }

    /** {@code M_i += rate (Y_i - M_i)} with a Kahan compensation: {@code ListStore}'s outstar, which is private there. */
    private static void outstar(float[] m, float[] lo, ListParseKitCircuit circuit, float rate) {
        for (int i = 0; i < m.length; i++) {
            float inc = rate * (circuit.y(i, 0) - m[i]) - lo[i];
            float t = m[i] + inc;
            lo[i] = (t - m[i]) - inc;
            m[i] = t;
        }
    }

    // ------------------------------------------------------------------ settle and probe

    /**
     * The scorer of the g_X sweep: present each list (one member each) to LIST PARSE with the options of this run and no read-back, and read, per list,
     * the largest chunk above {@link Kg14Params#THRESHOLD} {@link #SETTLE_UNITS} time units after the presentation ends ({@code L * IOI} units from the
     * first onset).
     */
    public Reading[] settle(Kg14Description field, int[][] lists, int stepsPerUnit) {
        return settleBoth(field, lists, stepsPerUnit).settled();
    }

    /**
     * The readings of {@link #settle} and, from the same run, the first crossing of each list (RDR-102's recognition measure, lamina-gxc): the largest chunk at the
     * first step at which any chunk of the list's member is above {@link Kg14Params#THRESHOLD}, through that member's settled reading, or -1 when none crosses.
     */
    public Settled settleBoth(Kg14Description field, int[][] lists, int stepsPerUnit) {
        return settleBoth(field, lists, stepsPerUnit, false);
    }

    /**
     * The Phase 3 calibration reading. Its archived first-crossing counts scan through the longest member's settled reading.
     * This horizon preserves the calibration diagnostic; the gain is chosen on the per-member settled readings.
     */
    public Settled settleBothForCalibration(Kg14Description field, int[][] lists, int stepsPerUnit) {
        return settleBoth(field, lists, stepsPerUnit, true);
    }

    private Settled settleBoth(Kg14Description field, int[][] lists, int stepsPerUnit, boolean batchCrossingHorizon) {
        int k = lists.length, n = field.items();
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {allItems(n)}, recall.params().withTopDown(false)), k);
        lp.reset();
        var e = new Engine(field, k);
        var protocols = new ListParseProtocol[k];
        long[] at = new long[k];
        long last = 0;
        for (int b = 0; b < k; b++) {
            protocols[b] = new ListParseProtocol(lists[b], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, stepsPerUnit);
            at[b] = protocols[b].steps() + (long) SETTLE_UNITS * stepsPerUnit;
            last = Math.max(last, at[b]);
        }
        float dt = 1f / stepsPerUnit;
        Reading[] out = new Reading[k];
        int[] first = new int[k];
        Arrays.fill(first, -1);
        float[] cc;
        for (long s = 0; s < last; s++) {
            for (int b = 0; b < k; b++) {
                protocols[b].write(s, lp.input(), n, b, k);
            }
            e.loopStep(lp.lower().state(), dt);
            e.kg.step(dt);
            lp.step(dt);
            cc = e.kg.upper().state();
            for (int b = 0; b < k; b++) {
                if (first[b] < 0 && (batchCrossingHorizon || s < at[b])) {
                    int arg = 0;
                    for (int j = 1; j < e.nc; j++) {
                        arg = cc[j * e.batch + b] > cc[arg * e.batch + b] ? j : arg;
                    }
                    first[b] = cc[arg * e.batch + b] > Kg14Params.THRESHOLD ? arg : -1;
                }
                if (s + 1 == at[b]) {
                    out[b] = reading(e, b, s + 1);
                }
            }
        }
        return new Settled(out, first);
    }

    /**
     * The transfer probe of criterion (c) (RDR-103 lines 459 to 514): with working memory at rest, the items of {@code prefix} are presented at the store's
     * item timing, then silence for {@code delay} time units, then {@code finalItem} for one item duration, with the loop and the read-back of the rows
     * {@code m} as the options say. The readings are of the field's c at the final item's onset ({@code L_P * IOI + delay} units from the first onset) and
     * {@link #SETTLE_UNITS} units after it. With {@code finalItem} -1 no final item is presented and the same two instants are read: the screen of
     * (c) reads P alone, at {@code delay} 0, at the second.
     */
    public Probed probe(Kg14Description field, float[] m, int[] prefix, int finalItem, double delay, int stepsPerUnit) {
        return probe(field, m, prefix, finalItem, delay, stepsPerUnit, SETTLE_UNITS);
    }

    /** {@link #probe} with the second reading {@code settleUnits} time units after the onset in place of {@link #SETTLE_UNITS}. */
    public Probed probe(Kg14Description field, float[] m, int[] prefix, int finalItem, double delay, int stepsPerUnit, int settleUnits) {
        if (settleUnits < 1) {
            throw new IllegalArgumentException("settle units " + settleUnits);
        }
        Reading[] r = probeTrace(field, m, prefix, finalItem, delay, stepsPerUnit, new int[] {0, settleUnits});
        return new Probed(r[0], r[1]);
    }

    /**
     * The run of {@link #probe}, read at each of {@code unitsAfterOnset} time units after the onset (0 is the onset), strictly increasing and the first not
     * negative. {@link #probe} is this run read at 0 and {@link #SETTLE_UNITS}.
     */
    public Reading[] probeTrace(Kg14Description field, float[] m, int[] prefix, int finalItem, double delay, int stepsPerUnit, int[] unitsAfterOnset) {
        if (unitsAfterOnset.length == 0 || unitsAfterOnset[0] < 0) {
            throw new IllegalArgumentException("reading times " + Arrays.toString(unitsAfterOnset));
        }
        for (int k = 1; k < unitsAfterOnset.length; k++) {
            if (unitsAfterOnset[k] <= unitsAfterOnset[k - 1]) {
                throw new IllegalArgumentException("reading times not increasing " + Arrays.toString(unitsAfterOnset));
            }
        }
        int n = field.items(), nc = field.chunkCount();
        if (m.length != nc * n) {
            throw new IllegalArgumentException(m.length + " weights, not " + nc * n);
        }
        var lp = new ListParseKitCircuit(ListParseDescription.of(n, new int[][] {allItems(n)}, recall.params().withTopDown(false)), 1);
        lp.reset();
        var e = new Engine(field, 1);
        var protocol = new ListParseProtocol(prefix, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, stepsPerUnit);
        long onset = protocol.steps() + Math.round(delay * stepsPerUnit);
        if (onset == 0) { // onset 0 would be a presentation with no prefix
            throw new IllegalArgumentException("no prefix");
        }
        long[] at = new long[unitsAfterOnset.length];
        for (int k = 0; k < at.length; k++) {
            at[k] = onset + (long) unitsAfterOnset[k] * stepsPerUnit;
        }
        long pulse = (long) ListParseProtocol.DURATION * stepsPerUnit;
        float dt = protocol.dt();
        boolean useGate = e.readBackGated(), useH = options.hForm();
        Reading[] out = new Reading[at.length];
        int next = 0;
        for (long s = 0; s < at[at.length - 1]; s++) {
            protocol.write(s, lp.input(), n, 0, 1);
            if (finalItem >= 0 && s >= onset && s < onset + pulse) {
                lp.input()[finalItem] = ListParseProtocol.AMPLITUDE;
            }
            e.computeF1(readBackThreshold);
            e.readBack(lp.lower().state(), m, dt, useGate, useH, 0);
            e.loopStep(lp.lower().state(), dt);
            e.kg.step(dt);
            lp.step(dt);
            if (s + 1 == at[next]) {
                out[next] = reading(e, 0, s + 1);
                next++;
            }
        }
        return out;
    }

    /** The settled readings of {@link #settle} and the first crossing of each list. */
    public record Settled(Reading[] settled, int[] first) {}

    /** The readings of {@link #probe} and the items the motor side performed after its volition rose at the second reading, in order. */
    public record PerformedProbe(Probed probed, int[] performed) {}

    /**
     * {@link #probe} with the motor side: LIST PARSE's layer 6 is the storage of a {@link ListParsePerformanceCircuit}, and its volition rises at the second reading
     * ({@link #SETTLE_UNITS} after the final item's onset), after which the items it performs are recorded (RDR-103 line 477: recorded, not scored). No noise, as
     * the presentation of (c) has none. The two readings are those of {@link #probe}: the motor side reads layer 6 and writes nothing into it before the volition
     * rises, and nothing after the second reading is read back into the readings.
     */
    public PerformedProbe probePerformed(Kg14Description field, float[] m, int[] prefix, int finalItem, double delay, int stepsPerUnit) {
        return probePerformed(field, m, prefix, finalItem, delay, stepsPerUnit, null);
    }

    /** {@link #probePerformed} with the read-back current of the steps up to the second reading recorded in {@code split} (null records nothing and adds no work to the step). */
    public PerformedProbe probePerformed(Kg14Description field, float[] m, int[] prefix, int finalItem, double delay, int stepsPerUnit, ReadBackSplit split) {
        return probePerformed(field, m, prefix, finalItem, delay, stepsPerUnit, split, SETTLE_UNITS, null);
    }

    /** A per-step observer of a probe (lamina-4bx): the step just taken, KG14's chunk-layer state (c, then the chunk gates when they are on), the loop's gates Z^X and layer 4's state. Null by default; it reads and changes nothing. */
    public interface StepTrace {
        void at(long step, float[] chunkState, float[] zx, float[] lower);

        /** The same step with KG14's field, whose accessors give eq 6's sums of the state the step read (lamina-uii.1.5.7); by default the chunk-layer state only. */
        default void at(long step, Kg14Circuit field, float[] zx, float[] lower) {
            at(step, field.upper().state(), zx, lower);
        }
    }

    /** {@link #probePerformed(Kg14Description, float[], int[], int, double, int, ReadBackSplit)} with the readout {@code settleUnits} after the final item's onset and an observer of each step. */
    public PerformedProbe probePerformed(Kg14Description field, float[] m, int[] prefix, int finalItem, double delay, int stepsPerUnit, ReadBackSplit split, int settleUnits,
                                         StepTrace trace) {
        int n = field.items(), nc = field.chunkCount();
        if (split != null && split.chunks() != nc) {
            throw new IllegalArgumentException(split.chunks() + " committed flags, not " + nc);
        }
        if (m.length != nc * n) {
            throw new IllegalArgumentException(m.length + " weights, not " + nc * n);
        }
        var pc = new ListParsePerformanceCircuit(ListParseDescription.of(n, new int[][] {allItems(n)}, recall.params().withTopDown(false)), recall.motor(), 1, CAPACITY);
        pc.reset();
        var e = new Engine(field, 1);
        var protocol = new ListParseProtocol(prefix, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, stepsPerUnit);
        long onset = protocol.steps() + Math.round(delay * stepsPerUnit), readout = onset + (long) settleUnits * stepsPerUnit;
        float performUnits = recall.runUnits() > 0 ? recall.runUnits() : 12f * 5 + 40f; // engineering: ListRecall.run's margin for a list of 5
        long end = readout + Math.round((double) performUnits * stepsPerUnit);
        long pulse = (long) ListParseProtocol.DURATION * stepsPerUnit;
        float dt = protocol.dt();
        boolean useGate = e.readBackGated(), useH = options.hForm();
        Reading first = null, second = null;
        for (long s = 0; s < end; s++) {
            Arrays.fill(pc.input(), 0f);
            if (s < readout) {
                protocol.write(s, pc.input(), n, 0, 1);
                if (finalItem >= 0 && s >= onset && s < onset + pulse) {
                    pc.input()[finalItem] = ListParseProtocol.AMPLITUDE;
                }
            }
            pc.setVolition(0, s >= readout ? 1f : 0f);
            e.computeF1(readBackThreshold);
            float[] lower = pc.storage().lower().state();
            if (split != null && s < readout) {
                e.splitReadBack(split, lower, m, dt, useGate, useH, s >= onset);
            }
            e.readBack(lower, m, dt, useGate, useH, 0);
            e.loopStep(lower, dt);
            e.kg.step(dt);
            pc.step(dt);
            if (trace != null) {
                trace.at(s + 1, e.kg, e.zx, pc.storage().lower().state());
            }
            if (s + 1 == onset) {
                first = reading(e, 0, s + 1);
            }
            if (s + 1 == readout) {
                second = reading(e, 0, s + 1);
            }
        }
        if (first == null) {
            throw new IllegalArgumentException("no prefix");
        }
        int k = Math.min(pc.selections(0), CAPACITY);
        int[] performed = new int[k];
        for (int q = 0; q < k; q++) {
            performed[q] = pc.selectedItem(0, q);
        }
        return new PerformedProbe(new Probed(first, second), performed);
    }

    private static int[] allItems(int n) {
        int[] all = new int[n];
        Arrays.setAll(all, i -> i);
        return all;
    }

    /** The largest chunk of member b above the selection threshold, and the field's c, at {@code step}. */
    private static Reading reading(Engine e, int b, long step) {
        float[] c = e.kg.upper().state();
        float[] mine = new float[e.nc];
        int arg = 0;
        for (int j = 0; j < e.nc; j++) {
            mine[j] = c[j * e.batch + b];
            if (mine[j] > mine[arg]) {
                arg = j;
            }
        }
        return new Reading(mine[arg] > Kg14Params.THRESHOLD ? arg : -1, mine, step);
    }

    private static double gaussian(SplittableRandom r) {
        double u1 = 1 - r.nextDouble(), u2 = r.nextDouble();
        return Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * u2); // engineering: Box-Muller, as ListRecall
    }
}
