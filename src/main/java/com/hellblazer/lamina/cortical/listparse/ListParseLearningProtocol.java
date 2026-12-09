// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.learning.LearningRecords;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.OutstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The G08 presentation protocol with learning (RDR-099 Approach 2 and the G08 check): a {@link Learner} drives
 * {@link ListParseKitCircuit} with G08's instar, eq 6 ({@link InstarLaw}, the sum over every item k != i as printed),
 * and outstar, eq 8 ({@link OutstarLaw}, a2 = 1, OR-5), through the A.2 serial protocol of Fig 13
 * ({@link ListParseProtocol}: each item an input of .1 for 1 time unit, items 5 apart).
 *
 * <ul>
 *   <li>OR-1: every presentation starts from rest, every activity 0; the weights W and M (hi and lo) carry over and
 *       nothing else does.</li>
 *   <li>OR-6: the top-down term of eq 3 is the description's {@link ListParseParams#topDown()}; the protocol runs under
 *       either reading, the record says which. Eq 8 runs under both, since M is cheap, but only the top-down-on reading
 *       reads it.</li>
 *   <li>The window winners are read as {@code ListParseFigure13Test.winnerSequence} reads them: the argmax of C at
 *       {@code ioi * m - .1} (the end of window m) and at {@code ioi * (m - 1) + ioi / 2} (its middle), m = 1 to the
 *       list length, the window being the {@code ioi} time units after item m. The state is read at the start of the
 *       step whose time is that.</li>
 * </ul>
 *
 * <p>A checkpoint is the protocol's own frozen reading: the weights are copied into a frozen circuit with no law
 * ({@code float(hi - lo)}, {@link InstarLaw#frozen}), one presentation runs from rest, and the window winners (and C at
 * each window end) are recorded beside the exact weights. Checkpoint 0 is taken before any learning. A checkpoint
 * touches neither hi nor lo of the learning circuit.
 *
 * <p>Every weight in a record is the exact value {@code hi - lo}: W per tap (chunk by chunk, each chunk's items
 * ascending) and M item-major ({@code i * chunks + j} is M_ji). Layouts are in {@code docs/masking-field/rdr-099/README.md}.
 */
public final class ListParseLearningProtocol {

    /** RDR-099 G08 protocol: 100 presentations. */
    public static final int PRESENTATIONS = 100; // engineering: RDR-099 pre-declared criteria (G08 check), 100 presentations
    /** RDR-099 G08 protocol: a checkpoint after every this many presentations. */
    public static final int CHECKPOINT_PRESENTATIONS = 10; // engineering: RDR-099 pre-declared criteria (G08 check), 11 checkpoints over 100

    private ListParseLearningProtocol() {}

    /**
     * The window readings of one presentation.
     *
     * @param end  per window, the argmax of C at the window's end (chunk index)
     * @param mid  per window, the argmax of C at the window's middle
     * @param endC per window, every chunk's C at the window's end
     */
    public record Windows(int[] end, int[] mid, double[][] endC) {}

    /** One learning presentation: its window readings and the exact weights after it. */
    public record Presentation(int number, Windows windows, double[] w, double[] m) {}

    /** One checkpoint: the readings of the frozen presentation and the exact weights it froze. */
    public record Checkpoint(int presentations, Windows windows, double[] w, double[] m) {}

    /** One block file: consecutive presentations. */
    public record Block(int first, List<Presentation> presentations) {}

    /** Called at the start of each step of a presentation, with the circuit the step reads. */
    public interface Observer {
        Observer NONE = new Observer() {};

        default void before(long step, ListParseKitCircuit circuit) {}
    }

    /** The learning circuit and the presentation and checkpoint runners. */
    public static final class Learner {

        private final ListParseDescription description;
        private final ListParseProtocol protocol;
        private final Precision precision;
        private final ListParseKitCircuit circuit;
        private final InstarLaw instar;
        private final OutstarLaw outstar;
        private final int items;
        private final int chunks;
        private final int wTaps;
        private final int mEntries;
        private final long[] sampleStep; // window m's middle then end, in time order
        private int presentations;

        public Learner(ListParseDescription d, Precision precision, ListParseProtocol protocol) {
            this.description = d;
            this.protocol = protocol;
            this.precision = precision;
            this.circuit = new ListParseKitCircuit(d, 1, precision);
            this.instar = circuit.instar();
            this.outstar = circuit.outstar();
            this.items = d.items();
            this.chunks = d.chunkCount();
            this.wTaps = instar.weights().value().length;
            this.mEntries = items * chunks;
            this.sampleStep = sampleSteps(protocol);
        }

        public ListParseKitCircuit circuit() { return circuit; }

        public ListParseDescription description() { return description; }

        public ListParseProtocol protocol() { return protocol; }

        public int presentations() { return presentations; }

        public int wTaps() { return wTaps; }

        public int mEntries() { return mEntries; }

        /** One presentation from rest with eqs 6 and 8 live; the weights after it are in the result. */
        public Presentation present() {
            return present(Observer.NONE);
        }

        /** {@link #present()} with an observer of every step. */
        public Presentation present(Observer observer) {
            Windows w = presentOnce(circuit, protocol, sampleStep, chunks, observer);
            presentations++;
            return new Presentation(presentations, w, exactW(), exactM());
        }

        /** The exact weights {@code hi - lo}, one per tap of W. */
        public double[] exactW() {
            double[] out = new double[wTaps];
            for (int p = 0; p < wTaps; p++) {
                out[p] = instar.exact(p);
            }
            return out;
        }

        /** The exact M {@code hi - lo}, item-major. */
        public double[] exactM() {
            double[] out = new double[mEntries];
            for (int p = 0; p < mEntries; p++) {
                out[p] = outstar.exact(p);
            }
            return out;
        }

        /** The field with the weights a checkpoint freezes: {@code float(hi - lo)} of W and of M. */
        public ListParseDescription frozenDescription() {
            float[] fw = new float[wTaps];
            instar.frozen(fw);
            SparseRows rows = instar.weights();
            float[] w = new float[items * chunks];
            for (int j = 0; j < chunks; j++) {
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    w[rows.column()[p] * chunks + j] = fw[p];
                }
            }
            float[] fm = new float[mEntries];
            outstar.frozen(fm);
            float[] m = new float[mEntries];
            for (int j = 0; j < chunks; j++) {
                for (int i = 0; i < items; i++) {
                    m[j * items + i] = fm[i * chunks + j];
                }
            }
            return new ListParseDescription(items, description.chunks(), w, m, description.params());
        }

        /** Freeze, present once from rest on a circuit with no law, and read the window winners. */
        public Checkpoint checkpoint() {
            ListParseKitCircuit frozen = new ListParseKitCircuit(frozenDescription(), 1);
            Windows w = presentOnce(frozen, protocol, sampleStep, chunks, Observer.NONE);
            return new Checkpoint(presentations, w, exactW(), exactM());
        }
    }

    /** The steps at which window m's middle (even index) and end (odd) are read, in time order. */
    static long[] sampleSteps(ListParseProtocol p) {
        int windows = p.list().length;
        long spu = p.stepsPerUnit();
        if (spu % 10 != 0) { // engineering: the end reading is one tenth of a unit before the window's end
            throw new IllegalArgumentException("steps per unit " + spu + " is not a multiple of 10");
        }
        long[] at = new long[2 * windows]; // engineering: a middle and an end per window
        long period = (long) p.ioi() * spu;
        for (int w = 0; w < windows; w++) { // window w + 1 in the description's counting from 1
            long onset = w * period;
            at[2 * w] = onset + period / 2; // engineering: the middle, ioi/2 after the onset, as winnerSequence reads it
            at[2 * w + 1] = onset + period - spu / 10; // engineering: the end, .1 before the window's end, as winnerSequence reads it
        }
        return at;
    }

    /**
     * One presentation from rest on {@code circuit}, the window readings taken at the start of the sampled steps.
     * The circuit's laws, if any, run inside {@code step}.
     */
    static Windows presentOnce(ListParseKitCircuit circuit, ListParseProtocol protocol, long[] sampleStep, int chunks,
                               Observer observer) {
        int windows = sampleStep.length / 2; // engineering: a middle and an end per window
        int[] end = new int[windows], mid = new int[windows];
        double[][] endC = new double[windows][chunks];
        circuit.reset(); // OR-1: rest before every presentation; the weights stay
        float dt = protocol.dt();
        long steps = protocol.steps();
        int next = 0;
        for (long s = 0; s < steps; s++) {
            while (next < sampleStep.length && sampleStep[next] == s) {
                int m = next / 2; // engineering: a middle and an end per window
                int arg = argmax(circuit, chunks);
                if (next % 2 == 0) { // engineering: even index is the middle
                    mid[m] = arg;
                } else {
                    end[m] = arg;
                    for (int j = 0; j < chunks; j++) {
                        endC[m][j] = circuit.c(j, 0);
                    }
                }
                next++;
            }
            protocol.write(s, circuit.input(), circuit.items(), 0, 1);
            observer.before(s, circuit);
            circuit.step(dt);
        }
        return new Windows(end, mid, endC);
    }

    private static int argmax(ListParseKitCircuit c, int chunks) {
        int best = 0;
        for (int j = 1; j < chunks; j++) {
            if (c.c(j, 0) > c.c(best, 0)) {
                best = j;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------ records

    static String blockFile(int block) { return String.format("block-%03d.rec", block); }

    static String checkpointFile(int presentations) { return String.format("checkpoint-%03d.rec", presentations); }

    /**
     * Run {@code presentations} presentations into {@code dir}: the manifest first, then checkpoint 0, then a block file
     * per {@code checkpointEvery} presentations, each followed by a checkpoint. {@code presentations} must be a multiple
     * of {@code checkpointEvery}.
     */
    public static void run(ListParseDescription d, Map<String, String> meta, Precision precision,
                           ListParseProtocol protocol, int presentations, int checkpointEvery, Path dir)
    throws IOException {
        if (presentations < 1 || checkpointEvery < 1 || presentations % checkpointEvery != 0) {
            throw new IllegalArgumentException("presentations " + presentations + " is not a positive multiple of "
                                               + checkpointEvery);
        }
        Learner learner = new Learner(d, precision, protocol);
        List<LearningRecords.Entry> entries = new ArrayList<>();
        entries.add(new LearningRecords.Entry(LearningRecords.KIND_G08_CHECKPOINT, 0, checkpointFile(0)));
        for (int b = 1; b <= presentations / checkpointEvery; b++) {
            entries.add(new LearningRecords.Entry(LearningRecords.KIND_G08_BLOCK, b, blockFile(b)));
            entries.add(new LearningRecords.Entry(LearningRecords.KIND_G08_CHECKPOINT, b * checkpointEvery,
                                                  checkpointFile(b * checkpointEvery)));
        }
        Map<String, String> header = new LinkedHashMap<>(meta);
        header.put("target", "g08");
        header.put("items", Integer.toString(d.items()));
        header.put("chunks", Integer.toString(d.chunkCount()));
        header.put("wTaps", Integer.toString(learner.wTaps()));
        header.put("mEntries", Integer.toString(learner.mEntries()));
        header.put("windows", Integer.toString(protocol.list().length));
        header.put("topDown", Boolean.toString(d.params().topDown()));
        header.put("precision", precision.name());
        header.put("presentations", Integer.toString(presentations));
        header.put("checkpointEvery", Integer.toString(checkpointEvery));
        header.put("stepsPerUnit", Integer.toString(protocol.stepsPerUnit()));
        header.put("amplitude", Float.toString(protocol.amplitude()));
        header.put("duration", Integer.toString(protocol.duration()));
        header.put("ioi", Integer.toString(protocol.ioi()));
        LearningRecords.declare(dir, header, entries);

        writeCheckpoint(dir.resolve(checkpointFile(0)), learner.checkpoint());
        for (int b = 1; b <= presentations / checkpointEvery; b++) {
            List<Presentation> block = new ArrayList<>(checkpointEvery);
            for (int k = 0; k < checkpointEvery; k++) {
                block.add(learner.present());
            }
            writeBlock(dir.resolve(blockFile(b)), new Block(block.get(0).number(), block), learner.wTaps(),
                       learner.mEntries());
            writeCheckpoint(dir.resolve(checkpointFile(b * checkpointEvery)), learner.checkpoint());
        }
    }

    /**
     * Block file payload: {@code int first, int count, int windows, int chunks, int wTaps, int mEntries}; per presentation
     * {@code int number, int[windows] end, int[windows] mid, double[windows * chunks] endC, double[wTaps] w,
     * double[mEntries] m}, the weights exact and taken after the presentation.
     */
    static void writeBlock(Path file, Block block, int wTaps, int mEntries) throws IOException {
        Windows w0 = block.presentations().get(0).windows();
        try (LearningRecords.Writer w = LearningRecords.create(file, LearningRecords.KIND_G08_BLOCK)) {
            DataOutputStream out = w.out();
            out.writeInt(block.first());
            out.writeInt(block.presentations().size());
            out.writeInt(w0.end().length);
            out.writeInt(w0.endC()[0].length);
            out.writeInt(wTaps);
            out.writeInt(mEntries);
            for (Presentation p : block.presentations()) {
                out.writeInt(p.number());
                writeWindows(out, p.windows());
                writeDoubles(out, p.w());
                writeDoubles(out, p.m());
            }
            w.finish();
        }
    }

    public static Block readBlock(Path file) throws IOException {
        try (LearningRecords.Reader r = LearningRecords.open(file, LearningRecords.KIND_G08_BLOCK)) {
            DataInputStream in = r.in();
            int first = in.readInt(), n = in.readInt(), windows = in.readInt(), chunks = in.readInt();
            int wTaps = in.readInt(), mEntries = in.readInt();
            List<Presentation> out = new ArrayList<>(n);
            for (int k = 0; k < n; k++) {
                int number = in.readInt();
                Windows w = readWindows(in, windows, chunks);
                out.add(new Presentation(number, w, readDoubles(in, wTaps), readDoubles(in, mEntries)));
            }
            r.finish();
            return new Block(first, out);
        }
    }

    /**
     * Checkpoint file payload: {@code int presentations, int windows, int chunks, int wTaps, int mEntries,
     * int[windows] end, int[windows] mid, double[windows * chunks] endC, double[wTaps] w, double[mEntries] m}.
     */
    static void writeCheckpoint(Path file, Checkpoint c) throws IOException {
        try (LearningRecords.Writer w = LearningRecords.create(file, LearningRecords.KIND_G08_CHECKPOINT)) {
            DataOutputStream out = w.out();
            out.writeInt(c.presentations());
            out.writeInt(c.windows().end().length);
            out.writeInt(c.windows().endC()[0].length);
            out.writeInt(c.w().length);
            out.writeInt(c.m().length);
            writeWindows(out, c.windows());
            writeDoubles(out, c.w());
            writeDoubles(out, c.m());
            w.finish();
        }
    }

    public static Checkpoint readCheckpoint(Path file) throws IOException {
        try (LearningRecords.Reader r = LearningRecords.open(file, LearningRecords.KIND_G08_CHECKPOINT)) {
            DataInputStream in = r.in();
            int presentations = in.readInt(), windows = in.readInt(), chunks = in.readInt();
            int wTaps = in.readInt(), mEntries = in.readInt();
            Windows w = readWindows(in, windows, chunks);
            double[] wv = readDoubles(in, wTaps), mv = readDoubles(in, mEntries);
            r.finish();
            return new Checkpoint(presentations, w, wv, mv);
        }
    }

    private static void writeWindows(DataOutputStream out, Windows w) throws IOException {
        for (int v : w.end()) {
            out.writeInt(v);
        }
        for (int v : w.mid()) {
            out.writeInt(v);
        }
        for (double[] row : w.endC()) {
            writeDoubles(out, row);
        }
    }

    private static Windows readWindows(DataInputStream in, int windows, int chunks) throws IOException {
        int[] end = new int[windows], mid = new int[windows];
        for (int m = 0; m < windows; m++) {
            end[m] = in.readInt();
        }
        for (int m = 0; m < windows; m++) {
            mid[m] = in.readInt();
        }
        double[][] endC = new double[windows][];
        for (int m = 0; m < windows; m++) {
            endC[m] = readDoubles(in, chunks);
        }
        return new Windows(end, mid, endC);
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
