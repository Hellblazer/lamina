// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.learning.LearningRecords;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * KG14's unsupervised learning protocol on the kit (RDR-099 Approach 1, "Readings where the papers are silent"): a
 * {@link Learner} drives {@link Kg14Circuit} with eq 12 attached ({@link InstarLaw}, alpha .001, f the c signal of
 * eq 9, the sum over every item as printed), one trial after another, and freezes a copy of its weights for a
 * batched checkpoint.
 *
 * <ul>
 *   <li>OR-1: every trial starts from rest, {@code x = y = c = 0} and every Z at 1; the weights (hi and lo) carry over
 *       and nothing else does.</li>
 *   <li>OR-2: a trial's crossing is the first step end at which some {@code c > .2} (eq 11), the winner is the argmax
 *       of c there (the lowest index on a tie), and the trial then runs {@link #POST_CROSSING} more time units whatever
 *       the time; with no crossing by {@link Kg14Params#T_END} it ends there with no winner.</li>
 *   <li>Trial k presents the list of chunk {@code (k - 1) mod chunks} (section 7.2, p. 15, cyclic order, 205 chunks on the
 *       5-item field): the chunk's own list, {@link Kg14Description#order}.</li>
 *   <li>OR-4: the input is the circuit's eq 2 term, {@code .01 I}; a list item writes amplitude 1 and the gain
 *       {@code X_INPUT} makes it .01. It is not scaled again here.</li>
 * </ul>
 *
 * <p>Each trial records its winner, its crossing and end steps (time is {@code step * dt}, exact on the dyadic grid),
 * the chunk gate integral {@code gamma_j = integral alpha f(c_j) sum_k x_k dt} over the trial (read from the slabs the
 * law reads, left point, in double: the quantity the Phase 0 probe calls gamma_j, and the exponent of control (f)), and
 * for every tap the change in the exact weight {@code hi - lo} over the trial.
 *
 * <p>A checkpoint copies the weights into a frozen circuit with a batch of every chunk and no law, presents all lists
 * from rest with {@link Kg14Readout#select}, and records each pick. Batching is exact because the weights are shared
 * and frozen. The copy is {@code float(hi - lo)}, the float nearest the exact value ({@link InstarLaw#frozen}); the
 * record also carries the exact weights, as doubles. A checkpoint touches neither hi nor lo of the learning circuit.
 *
 * <p>Record layouts are in {@code docs/masking-field/rdr-099/README.md}; {@link #readPass} and {@link #readCheckpoint}
 * read them back.
 */
public final class Kg14LearningProtocol {

    /** OR-2: time units a trial runs after its crossing. */
    public static final double POST_CROSSING = 5; // OR-2
    /** RDR-099 Approach 1: the span, passes of every chunk's list. */
    public static final int SPAN_PASSES = 440; // engineering: RDR-099 Approach 1, 90,200 trials on 205 chunks
    /** RDR-099 pre-declared criteria (KG14): a checkpoint after every this many passes. */
    public static final int CHECKPOINT_PASSES = 20; // engineering: RDR-099 pre-declared criteria, 23 checkpoints over the span

    private Kg14LearningProtocol() {}

    /**
     * One learning trial.
     *
     * @param number   k, from 1
     * @param chunk    the chunk whose own list was presented, or -1 for a list given by the caller
     * @param winner   chunk index, or -1 for none (OR-2)
     * @param cross    steps taken when it crossed, or -1
     * @param end      steps taken when the trial ended (time is end * dt)
     * @param gamma    per chunk, the gate integral of the trial
     * @param dW       per tap, the change in the exact weight hi - lo over the trial, taps in the law's order (chunk by
     *                 chunk, each chunk's items ascending)
     */
    public record Trial(int number, int chunk, int winner, int cross, int end, double[] gamma, double[] dW) {}

    /**
     * One checkpoint.
     *
     * @param passes  passes completed when it was taken
     * @param winner  per chunk, the chunk that won that chunk's own list from the frozen weights, or -1
     * @param step    per chunk, the steps at its crossing, or the horizon with none
     * @param weights exact weights hi - lo per tap
     */
    public record Checkpoint(int passes, int[] winner, int[] step, double[] weights) {}

    /** One pass file: its trials and the exact weights after the last of them. */
    public record Pass(int firstTrial, List<Trial> trials, double[] weights) {}

    /**
     * Called around each step of a trial: {@code before(s, c)} with the circuit the step reads, s the steps taken so far;
     * {@code after(s, c)} with the circuit it wrote, s the steps taken including this one.
     */
    public interface Observer {
        Observer NONE = new Observer() {};

        default void before(int step, Kg14Circuit circuit) {}

        default void after(int step, Kg14Circuit circuit) {}
    }

    /** The learning circuit and the trial and checkpoint runners. */
    public static final class Learner {

        private final Kg14Description description;
        private final double dt;
        private final float alpha;
        private final Kg14Circuit circuit;
        private final InstarLaw law;
        private final int items;
        private final int chunks;
        private final int taps;
        private final int[][] orders;
        private final int horizon;
        private final int post;
        private final double[] before;
        private final double[] gamma;

        /**
         * @param d         the field (weights W(0))
         * @param precision COMPENSATED for the record, PLAIN_FP32 for control (d)
         * @param dt        2^-k, k at least 2 (KG14's step is 2^-8)
         */
        public Learner(Kg14Description d, Precision precision, double dt) {
            this(d, precision, dt, Kg14Params.LEARNING_RATE);
        }

        /**
         * @param alpha eq 12's rate: the printed {@link Kg14Params#LEARNING_RATE} unless a study departs from it (an
         *              engineering departure, RDR-100, lamina-fs7.22)
         */
        public Learner(Kg14Description d, Precision precision, double dt, float alpha) {
            this(d, precision, dt, Kg14Protocol.steps(dt), alpha); // refuses a non-dyadic dt
        }

        /** Test seam: a horizon shorter than T_END, to put a crossing near it. */
        Learner(Kg14Description d, Precision precision, double dt, int horizon) {
            this(d, precision, dt, horizon, Kg14Params.LEARNING_RATE);
        }

        private Learner(Kg14Description d, Precision precision, double dt, int horizon, float alpha) {
            java.util.Objects.requireNonNull(precision, "precision");
            this.alpha = alpha;
            this.horizon = horizon;
            this.post = Math.toIntExact(Math.round(POST_CROSSING / dt)); // OR-2: 5 / dt is exact for dyadic dt
            this.description = d;
            this.dt = dt;
            this.circuit = new Kg14Circuit(d, 1, precision, alpha);
            this.law = circuit.law();
            this.items = d.items();
            this.chunks = d.chunkCount();
            this.taps = law.weights().value().length;
            this.orders = d.orders();
            this.before = new double[taps];
            this.gamma = new double[chunks];
        }

        public Kg14Circuit circuit() { return circuit; }

        public Kg14Description description() { return description; }

        public double dt() { return dt; }

        public float alpha() { return alpha; }

        public int taps() { return taps; }

        /** Trial k presents the own list of chunk {@code (k - 1) mod chunks}. */
        public Trial present(int number) {
            return present(number, Observer.NONE);
        }

        /** {@link #present(int)} with an observer of every step. */
        public Trial present(int number, Observer observer) {
            if (number < 1) {
                throw new IllegalArgumentException("trial " + number);
            }
            int chunk = (number - 1) % chunks;
            return run(number, chunk, orders[chunk], observer);
        }

        /** A trial on a list the caller gives (chunk -1): the same rest, crossing and end rules. */
        public Trial presentList(int number, int[] list, Observer observer) {
            return run(number, -1, list.clone(), observer);
        }

        private Trial run(int number, int chunk, int[] list, Observer observer) {
            for (int item : list) {
                if (item < 0 || item >= items) {
                    throw new IllegalArgumentException("item " + item + " outside [0, " + items + ")");
                }
            }
            circuit.reset(); // OR-1: x = y = c = 0, every Z = 1; the weights and their compensation stay
            Arrays.fill(circuit.input(), 0f);
            exact(before);
            Arrays.fill(gamma, 0.0);
            int stop = horizon, step = 0, winner = -1, cross = -1;
            while (step < stop) {
                Kg14Protocol.write(list, step, dt, circuit.input(), items, 0, 1);
                observer.before(step, circuit);
                accumulate();
                circuit.step((float) dt);
                step++;
                observer.after(step, circuit);
                if (cross < 0) {
                    float[] c = circuit.upper().state();
                    int arg = 0;
                    float max = c[0];
                    for (int j = 1; j < chunks; j++) {
                        if (c[j] > max) {
                            max = c[j];
                            arg = j;
                        }
                    }
                    if (max > Kg14Params.THRESHOLD) { // eq 11 p. 012
                        winner = arg;
                        cross = step;
                        stop = step + post; // OR-2: five more time units, whatever the time
                    }
                }
            }
            double[] dW = new double[taps];
            for (int p = 0; p < taps; p++) {
                dW[p] = law.exact(p) - before[p];
            }
            return new Trial(number, chunk, winner, cross, step, gamma.clone(), dW);
        }

        /**
         * Adds one step of {@code alpha f(c_j) sum_k x_k dt} to every chunk's gate integral, from the slabs the law is
         * about to read (left point), f of eq 9 on {@code [c]+}, in double.
         */
        private void accumulate() {
            float[] x = circuit.lower().state();
            float[] c = circuit.upper().state();
            double sum = 0;
            for (int i = 0; i < items; i++) {
                sum += x[i];
            }
            double k = (double) alpha * sum * dt;
            double half = (double) Kg14Params.F0 * Kg14Params.F0; // eq 9 p. 11: f(c) = c^2 / (c^2 + .75^2)
            for (int j = 0; j < chunks; j++) {
                double cj = c[j];
                if (cj > 0) {
                    double sq = cj * cj;
                    gamma[j] += k * sq / (sq + half);
                }
            }
        }

        private void exact(double[] out) {
            for (int p = 0; p < taps; p++) {
                out[p] = law.exact(p);
            }
        }

        /** The exact weights {@code hi - lo}, one per tap. */
        public double[] exactWeights() {
            double[] out = new double[taps];
            exact(out);
            return out;
        }

        /** The field with the weights the checkpoint freezes: {@code float(hi - lo)} in the description's dense layout. */
        public Kg14Description frozenDescription() {
            float[] frozen = new float[taps];
            law.frozen(frozen);
            SparseRows rows = law.weights();
            float[] w = new float[items * chunks];
            for (int j = 0; j < chunks; j++) {
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    w[rows.column()[p] * chunks + j] = frozen[p];
                }
            }
            return new Kg14Description(items, description.sets(), description.orders(), w, description.params());
        }

        /**
         * The checkpoint: every chunk's own list, presented from rest to a frozen copy of the weights with a batch of
         * every chunk and no law, and each pick recorded. The learning circuit is not touched.
         */
        public Checkpoint checkpoint(int passes) {
            Kg14Circuit frozen = new Kg14Circuit(frozenDescription(), chunks);
            Kg14Readout.Pick[] picks = Kg14Readout.select(frozen, orders, dt);
            int[] winner = new int[chunks], step = new int[chunks];
            for (int j = 0; j < chunks; j++) {
                winner[j] = picks[j].winner();
                step[j] = picks[j].step();
            }
            return new Checkpoint(passes, winner, step, exactWeights());
        }
    }

    // ------------------------------------------------------------------------------------------ records

    static String passFile(int pass) { return String.format("pass-%04d.rec", pass); }

    static String checkpointFile(int passes) { return String.format("checkpoint-%04d.rec", passes); }

    /**
     * Run {@code passes} passes of the protocol into {@code dir}: the manifest first, then checkpoint 0, then each pass
     * file and, after every {@code checkpointEvery} passes, a checkpoint. {@code meta} (seed, host, anything the scorer
     * needs to rebuild the field) goes into the manifest header beside the run's own parameters.
     */
    public static void run(Kg14Description d, Map<String, String> meta, Precision precision, double dt, int passes,
                           int checkpointEvery, Path dir) throws IOException {
        run(d, meta, precision, dt, passes, checkpointEvery, dir, Kg14Params.LEARNING_RATE);
    }

    /** {@link #run} at the rate {@code alpha} (an engineering departure from the printed rate when it differs; the manifest records it). */
    public static void run(Kg14Description d, Map<String, String> meta, Precision precision, double dt, int passes,
                           int checkpointEvery, Path dir, float alpha) throws IOException {
        if (passes < 1 || checkpointEvery < 1) {
            throw new IllegalArgumentException("passes " + passes + ", checkpoint every " + checkpointEvery);
        }
        Learner learner = new Learner(d, precision, dt, alpha);
        int chunks = d.chunkCount();
        List<LearningRecords.Entry> entries = new ArrayList<>();
        entries.add(new LearningRecords.Entry(LearningRecords.KIND_KG14_CHECKPOINT, 0, checkpointFile(0)));
        for (int p = 1; p <= passes; p++) {
            entries.add(new LearningRecords.Entry(LearningRecords.KIND_KG14_PASS, p, passFile(p)));
            if (p % checkpointEvery == 0) {
                entries.add(new LearningRecords.Entry(LearningRecords.KIND_KG14_CHECKPOINT, p, checkpointFile(p)));
            }
        }
        Map<String, String> header = new LinkedHashMap<>(meta);
        header.put("target", "kg14");
        header.put("items", Integer.toString(d.items()));
        header.put("chunks", Integer.toString(chunks));
        header.put("taps", Integer.toString(learner.taps()));
        header.put("dt", Double.toString(dt));
        header.put("precision", precision.name());
        header.put("passes", Integer.toString(passes));
        header.put("checkpointEvery", Integer.toString(checkpointEvery));
        header.put("postCrossing", Double.toString(POST_CROSSING));
        header.put("learningRate", Float.toString(alpha));
        header.put("gains", d.params().toString());
        LearningRecords.declare(dir, header, entries);

        writeCheckpoint(dir.resolve(checkpointFile(0)), learner.checkpoint(0));
        for (int p = 1; p <= passes; p++) {
            int done = p - 1; // passes completed before this one
            int first = done * chunks + 1;
            List<Trial> trials = new ArrayList<>(chunks);
            for (int t = 0; t < chunks; t++) {
                trials.add(learner.present(first + t));
            }
            writePass(dir.resolve(passFile(p)), new Pass(first, trials, learner.exactWeights()), chunks, learner.taps());
            if (p % checkpointEvery == 0) {
                writeCheckpoint(dir.resolve(checkpointFile(p)), learner.checkpoint(p));
            }
        }
    }

    /**
     * Pass file payload: {@code int firstTrial, int trials, int chunks, int taps}; per trial {@code int number, int chunk,
     * int winner, int cross, int end, double[chunks] gamma, double[taps] dW}; then {@code double[taps]} exact weights.
     */
    static void writePass(Path file, Pass pass, int chunks, int taps) throws IOException {
        try (LearningRecords.Writer w = LearningRecords.create(file, LearningRecords.KIND_KG14_PASS)) {
            DataOutputStream out = w.out();
            out.writeInt(pass.firstTrial());
            out.writeInt(pass.trials().size());
            out.writeInt(chunks);
            out.writeInt(taps);
            for (Trial t : pass.trials()) {
                out.writeInt(t.number());
                out.writeInt(t.chunk());
                out.writeInt(t.winner());
                out.writeInt(t.cross());
                out.writeInt(t.end());
                writeDoubles(out, t.gamma());
                writeDoubles(out, t.dW());
            }
            writeDoubles(out, pass.weights());
            w.finish();
        }
    }

    public static Pass readPass(Path file) throws IOException {
        try (LearningRecords.Reader r = LearningRecords.open(file, LearningRecords.KIND_KG14_PASS)) {
            DataInputStream in = r.in();
            int first = in.readInt(), n = in.readInt(), chunks = in.readInt(), taps = in.readInt();
            List<Trial> trials = new ArrayList<>(n);
            for (int t = 0; t < n; t++) {
                int number = in.readInt(), chunk = in.readInt(), winner = in.readInt(), cross = in.readInt(), end = in.readInt();
                trials.add(new Trial(number, chunk, winner, cross, end, readDoubles(in, chunks), readDoubles(in, taps)));
            }
            double[] weights = readDoubles(in, taps);
            r.finish();
            return new Pass(first, trials, weights);
        }
    }

    /**
     * Checkpoint file payload: {@code int passes, int chunks, int taps, int[chunks] winner, int[chunks] step,
     * double[taps]} exact weights.
     */
    static void writeCheckpoint(Path file, Checkpoint c) throws IOException {
        try (LearningRecords.Writer w = LearningRecords.create(file, LearningRecords.KIND_KG14_CHECKPOINT)) {
            DataOutputStream out = w.out();
            out.writeInt(c.passes());
            out.writeInt(c.winner().length);
            out.writeInt(c.weights().length);
            for (int v : c.winner()) {
                out.writeInt(v);
            }
            for (int v : c.step()) {
                out.writeInt(v);
            }
            writeDoubles(out, c.weights());
            w.finish();
        }
    }

    public static Checkpoint readCheckpoint(Path file) throws IOException {
        try (LearningRecords.Reader r = LearningRecords.open(file, LearningRecords.KIND_KG14_CHECKPOINT)) {
            DataInputStream in = r.in();
            int passes = in.readInt(), chunks = in.readInt(), taps = in.readInt();
            int[] winner = new int[chunks], step = new int[chunks];
            for (int j = 0; j < chunks; j++) {
                winner[j] = in.readInt();
            }
            for (int j = 0; j < chunks; j++) {
                step[j] = in.readInt();
            }
            double[] weights = readDoubles(in, taps);
            r.finish();
            return new Checkpoint(passes, winner, step, weights);
        }
    }

    private static void writeDoubles(DataOutputStream out, double[] v) throws IOException {
        for (double x : v) {
            out.writeDouble(x);
        }
    }

    private static double[] readDoubles(DataInputStream in, int n) throws IOException {
        double[] v = new double[n];
        for (int i = 0; i < n; i++) {
            v[i] = in.readDouble();
        }
        return v;
    }
}
