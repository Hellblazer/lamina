// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.pathway.Precision;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The surface a LIST PARSE test may use (RDR-094 Step 2, RDR-099 Phase 4): construction from a
 * {@link ListParseDescription}, reset, one step of the whole circuit, member 0 of each population copied out,
 * and the description values the tests read (chunk size, overlap, masking denominator, parameters). The one
 * implementation, {@link Kit}, wraps {@link ListParseKitCircuit} at batch size 1, frozen or with eqs 6 and 8
 * attached ({@link Precision}).
 *
 * <p>Builders on {@link Impl}: {@link Impl#build} is the frozen circuit (no law, the bit-identical frozen path);
 * {@link Impl#learning} attaches eqs 6 and 8 (COMPENSATED, the production state, or PLAIN_FP32, the FP32 absorption
 * path); {@link Impl#workingMemory} is layers 4 and 6 alone, the circuit with an inert chunk field (W = M = 0, so C
 * stays 0 and nothing moves); {@link #load} sets the activities from outside.
 */
interface ListParseSubject extends ListParseSerialRecall.Memory {

    /** Builders, one per kind of subject. */
    final class Impl {
        private Impl() {}

        /** A frozen subject (no law) built from the description. */
        static Kit build(ListParseDescription d) {
            return new Kit(d, null);
        }

        /** A subject with eqs 6 and 8 attached at the given precision. */
        static Kit learning(ListParseDescription d, Precision precision) {
            return new Kit(d, precision);
        }

        /**
         * Layers 4 and 6 alone, as the working memory ran by itself: a circuit over {@code items} items whose
         * one chunk has W = M = 0, so the chunk stays at 0 and the weights do not move, with b = {@code b} and
         * the published e and F.
         */
        static Kit workingMemory(int items, float b) {
            var s = build(new ListParseDescription(items, new int[][] {{0}}, new float[items], new float[items],
                                                   ListParseParams.published().withB(b)));
            InertChunks.register(s); // the extension checks, after the test, that the chunk stayed exactly 0
            return s;
        }

        /** Chunk k connected to items 0..k. */
        static Kit prefixes(int items, float b, ListParseParams p) {
            return build(ListParseDescription.prefixes(items, p.withB(b)));
        }

        /** The chunks of {@code chunks}, W = M = .001. */
        static Kit of(int items, int[][] chunks, float b, ListParseParams p) {
            return build(ListParseDescription.of(items, chunks, p.withB(b)));
        }
    }

    /** Every activity 0; the weights are kept. */
    @Override
    void reset();

    /** One step of the whole circuit; {@code input[i]} is {@code I_i}. */
    @Override
    void step(float[] input, float dt);

    /** Whether the circuit feeds {@code Σ_j f1(C_j) M_ji} into layer 6, as the circuit itself holds it. */
    boolean topDown();

    /** Set X, Y and C (each copied in; the weights are kept). */
    void load(float[] x, float[] y, float[] c);

    /** Layer 4 X, copied out. */
    float[] x();

    /** Layer 6 Y, copied out. */
    @Override
    float[] y();

    /** Chunks C, copied out. */
    float[] c();

    int chunkSize(int j);

    int overlap(int j, int k);

    /** {@code Σ_k K(1 + K∧J)} of chunk j, as the implementation holds it. */
    double denominator(int j);

    ListParseParams params();

    /** The kit circuit at batch size 1, with or without eqs 6 and 8. */
    final class Kit implements ListParseSubject {
        private final ListParseKitCircuit circuit;
        private final float[] state;
        private final int items;
        private final int chunks;
        private final ListParseDescription description;

        Kit(ListParseDescription d) {
            this(d, null);
        }

        Kit(ListParseDescription d, Precision learning) {
            this.circuit = new ListParseKitCircuit(d, 1, learning);
            this.state = new float[circuit.memberState()];
            this.items = d.items();
            this.chunks = d.chunkCount();
            this.description = d;
        }

        ListParseKitCircuit circuit() { return circuit; }

        @Override public int getCapacity() { return circuit.items(); }

        @Override public boolean topDown() { return circuit.description().params().topDown(); }

        @Override public void reset() { circuit.reset(); }

        @Override
        public void step(float[] input, float dt) {
            System.arraycopy(input, 0, circuit.input(), 0, circuit.items());
            circuit.step(dt);
        }

        @Override
        public void load(float[] x, float[] y, float[] c) {
            int n = circuit.items();
            System.arraycopy(x, 0, state, 0, n);
            System.arraycopy(y, 0, state, n, n);
            System.arraycopy(c, 0, state, 2 * n, circuit.chunks());
            circuit.load(0, state);
        }

        private float[] slice(int from, int length) {
            circuit.read(0, state);
            return Arrays.copyOfRange(state, from, from + length);
        }

        @Override public float[] x() { return slice(0, circuit.items()); }

        @Override public float[] y() { return slice(circuit.items(), circuit.items()); }

        @Override public float[] c() { return slice(2 * circuit.items(), circuit.chunks()); }

        /** X_i, without a copy of the whole state. */
        float x(int i) { return circuit.x(i, 0); }

        /** Y_i, without a copy of the whole state. */
        float y(int i) { return circuit.y(i, 0); }

        /** C_j, without a copy of the whole state. */
        float c(int j) { return circuit.c(j, 0); }

        @Override public int chunkSize(int j) { return circuit.description().chunkSize(j); }

        @Override public int overlap(int j, int k) { return circuit.description().overlap(j, k); }

        @Override public double denominator(int j) { return circuit.description().maskingDenominator(j); }

        @Override public ListParseParams params() { return circuit.description().params(); }

        /** The tap of W for chunk j and item i, or -1 when the item is not in the chunk. */
        private int tap(int j, int i) {
            if (circuit.instar() == null) return -1;
            var rows = circuit.instar().weights();
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                if (rows.column()[p] == i) return p;
            }
            return -1;
        }

        /** Eq 6's W_ij, the float the kernel reads (hi); 0 off the chunk. */
        float wHi(int j, int i) {
            if (circuit.instar() == null) return description.w()[i * chunks + j];
            int p = tap(j, i);
            return p < 0 ? 0f : circuit.instar().weights().value()[p];
        }

        /** Eq 6's W_ij, the exact value hi - lo; 0 off the chunk. */
        double w(int j, int i) {
            if (circuit.instar() == null) return description.w()[i * chunks + j];
            int p = tap(j, i);
            return p < 0 ? 0.0 : circuit.instar().exact(p);
        }

        /** Eq 8's M_ji, the float the kernel reads (hi). */
        float mHi(int j, int i) {
            if (circuit.outstar() == null) return description.m()[j * items + i];
            int p = i * chunks + j;
            return (float) (circuit.outstar().exact(p) + circuit.outstar().lo(p));
        }

        /** Eq 8's M_ji, the exact value hi - lo. */
        double m(int j, int i) {
            return circuit.outstar() == null ? description.m()[j * items + i] : circuit.outstar().exact(i * chunks + j);
        }

        /** Every W entry hi, row-major {@code [chunk][item]}. */
        float[] wHi() {
            var out = new float[chunks * items];
            for (int j = 0; j < chunks; j++) for (int i = 0; i < items; i++) out[j * items + i] = wHi(j, i);
            return out;
        }

        /** Every W entry exact, row-major {@code [chunk][item]}. */
        double[] w() {
            var out = new double[chunks * items];
            for (int j = 0; j < chunks; j++) for (int i = 0; i < items; i++) out[j * items + i] = w(j, i);
            return out;
        }

        /** Every M entry exact, row-major {@code [chunk][item]}. */
        double[] m() {
            var out = new double[chunks * items];
            for (int j = 0; j < chunks; j++) for (int i = 0; i < items; i++) out[j * items + i] = m(j, i);
            return out;
        }

        /** Every M entry hi, row-major {@code [chunk][item]}. */
        float[] mHi() {
            var out = new float[chunks * items];
            for (int j = 0; j < chunks; j++) for (int i = 0; i < items; i++) out[j * items + i] = mHi(j, i);
            return out;
        }

        /** Eq 4: f1 of {@code [c]+}, in double. */
        double f1(double c) { return hill(c, params().f1Half()); }

        /** Eq 7: f2 of {@code [c]+}, in double. */
        double f2(double c) { return hill(c, ListParseParams.F2_HALF); }

        private static double hill(double c, double half) {
            if (c <= 0) return 0;
            double c3 = c * c * c;
            return c3 / (half * half * half + c3);
        }

        /** Eq 3's top-down sum {@code out_i = Σ_j f1(C_j) M_ji}. */
        void feedback(float[] out) {
            Arrays.fill(out, 0f);
            for (int j = 0; j < chunks; j++) {
                double g = f1(c(j));
                if (g == 0) continue;
                for (int i = 0; i < items; i++) out[i] += (float) (g * m(j, i));
            }
        }
    }
    /**
     * Holds every {@link Impl#workingMemory} subject to its contract: the one chunk has W = M = 0 and stays at exactly 0
     * for the whole test, so the layers 4 and 6 a test reads are the working memory alone. Register a class with
     * {@code @ExtendWith(ListParseSubject.InertChunks.class)}; after each test the extension reads C of every
     * working-memory subject built since the last check and fails the test if any entry is not 0. {@link #checked}
     * counts the subjects it has read, so a test can assert the check saw its subject (a pass over no subject is
     * visible).
     */
    final class InertChunks implements AfterEachCallback, AfterAllCallback {
        private static final List<ListParseSubject> LIVE = new CopyOnWriteArrayList<>();
        private static final java.util.concurrent.atomic.AtomicInteger CHECKED = new java.util.concurrent.atomic.AtomicInteger();

        static void register(ListParseSubject s) { LIVE.add(s); }

        /** Subjects read by the check since the JVM started. */
        static int checked() { return CHECKED.get(); }

        /** Subjects registered and not yet read. */
        static int pending() { return LIVE.size(); }

        /** Every pending subject's chunk activities, all exactly 0; the subjects are then dropped. */
        static void check(String where) {
            var batch = List.copyOf(LIVE);
            LIVE.removeAll(batch);
            for (ListParseSubject s : batch) {
                float[] c = s.c();
                for (int j = 0; j < c.length; j++) {
                    if (c[j] != 0f) {
                        throw new AssertionError(where + ": the inert chunk " + j + " of a working memory left 0 (C = " + c[j] + ")");
                    }
                }
                CHECKED.incrementAndGet();
            }
        }

        @Override
        public void afterEach(ExtensionContext context) {
            check(context.getRequiredTestMethod().getName() + " " + context.getDisplayName());
        }

        @Override
        public void afterAll(ExtensionContext context) {
            check(context.getDisplayName());
        }
    }
}
