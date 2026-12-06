// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The surface a moved LIST PARSE test may use (RDR-094 Step 2): construction from a
 * {@link ListParseDescription}, reset, one step of the whole circuit, member 0 of each population copied out,
 * and the description values the tests read (chunk size, overlap, masking denominator, parameters). One
 * implementation per circuit: {@link Impl#LEGACY} wraps {@link ListParseCircuit}, {@link Impl#KIT} wraps
 * {@link ListParseKitCircuit} at batch size 1. {@link ListParseTestSplit} decides in code which tests move.
 *
 * <p>The legacy circuit runs as the original tests ran it, learning on ({@code Params.published()}); a moved
 * test is valid only if that leaves W and M bit-identical. {@link WeightsUnchanged} checks every legacy
 * subject after each test, outside the test body.
 */
interface ListParseSubject {

    enum Impl {
        LEGACY, KIT;

        /** A subject built from the description, with learning frozen on the kit. */
        ListParseSubject build(ListParseDescription d) {
            return this == LEGACY ? new Legacy(d) : new Kit(d);
        }

        /** As {@code ListParseCircuit.prefixes(n, b, params)}: chunk k connected to items 0..k. */
        ListParseSubject prefixes(int items, float b, ListParseParams p) {
            return build(ListParseDescription.prefixes(items, p.withB(b)));
        }

        /** As {@code ListParseCircuit.of(n, chunks, b, params)}. */
        ListParseSubject of(int items, int[][] chunks, float b, ListParseParams p) {
            return build(ListParseDescription.of(items, chunks, p.withB(b)));
        }
    }

    ListParseDescription description();

    /** Every activity 0; the weights are kept. */
    void reset();

    /** One step of the whole circuit; {@code input[i]} is {@code I_i}. */
    void step(float[] input, float dt);

    /** Layer 4 X, copied out. */
    float[] x();

    /** Layer 6 Y, copied out. */
    float[] y();

    /** Chunks C, copied out. */
    float[] c();

    int chunkSize(int j);

    int overlap(int j, int k);

    /** {@code Σ_k K(1 + K∧J)} of chunk j, as the implementation holds it. */
    double denominator(int j);

    ListParseParams params();

    /** The legacy circuit, configured from the description; W and M written from it. */
    final class Legacy implements ListParseSubject {
        private static final List<Legacy> LIVE = new ArrayList<>();

        private final ListParseDescription d;
        private final ListParseCircuit circuit;
        private final float[] w0;
        private final float[] m0;

        Legacy(ListParseDescription d) {
            ListParseParams p = d.params();
            if (p.itemDecay() != ListParseWorkingMemory.DECAY) {
                throw new IllegalArgumentException("legacy item decay is fixed at " + ListParseWorkingMemory.DECAY);
            }
            var pub = ListParseMaskingField.Params.published();
            var lp = new ListParseMaskingField.Params(p.chunkDecay(), p.excitationGain(), p.normalizer(),
                                                      p.selfExcitation(), p.inhibitionGain(), p.f1Half(), pub.f2Half(),
                                                      pub.a1(), pub.d1(), pub.h1(), pub.a2(), p.initialWeight(),
                                                      p.initialWeight(), p.rectifyF1(), pub.rectifyF2(),
                                                      p.selfInhibition(), pub.surroundAllItems(), pub.learning(),
                                                      p.inputFromLayer6());
            int n = d.items(), nc = d.chunkCount();
            var field = new ListParseMaskingField(n, d.chunks(), lp);
            float[] w = d.w(), m = d.m();
            for (int j = 0; j < nc; j++) {
                for (int i = 0; i < n; i++) {
                    field.w()[j * n + i] = w[i * nc + j];
                }
            }
            System.arraycopy(m, 0, field.m(), 0, m.length);
            this.d = d;
            this.circuit = new ListParseCircuit(new ListParseWorkingMemory(n, p.e(), p.surround(), p.b()), field,
                                                p.topDown());
            this.w0 = field.w().clone();
            this.m0 = field.m().clone();
            LIVE.add(this);
        }

        @Override public ListParseDescription description() { return d; }

        @Override public void reset() { circuit.reset(); }

        @Override public void step(float[] input, float dt) { circuit.step(input, dt); }

        @Override public float[] x() { return circuit.memory().x().clone(); }

        @Override public float[] y() { return circuit.memory().y().clone(); }

        @Override public float[] c() { return circuit.field().c().clone(); }

        @Override public int chunkSize(int j) { return circuit.field().chunkSize(j); }

        @Override public int overlap(int j, int k) { return circuit.field().overlap(j, k); }

        @Override public double denominator(int j) { return circuit.field().denominator(j); }

        @Override public ListParseParams params() { return d.params(); }

        /** W and M as constructed, bit for bit. */
        boolean weightsUnchanged() {
            return Arrays.equals(w0, circuit.field().w()) && Arrays.equals(m0, circuit.field().m());
        }
    }

    /** The kit circuit at batch size 1. */
    final class Kit implements ListParseSubject {
        private final ListParseKitCircuit circuit;
        private final float[] state;

        Kit(ListParseDescription d) {
            this.circuit = new ListParseKitCircuit(d, 1);
            this.state = new float[circuit.memberState()];
        }

        @Override public ListParseDescription description() { return circuit.description(); }

        @Override public void reset() { circuit.reset(); }

        @Override
        public void step(float[] input, float dt) {
            System.arraycopy(input, 0, circuit.input(), 0, circuit.items());
            circuit.step(dt);
        }

        private float[] slice(int from, int length) {
            circuit.read(0, state);
            return Arrays.copyOfRange(state, from, from + length);
        }

        @Override public float[] x() { return slice(0, circuit.items()); }

        @Override public float[] y() { return slice(circuit.items(), circuit.items()); }

        @Override public float[] c() { return slice(2 * circuit.items(), circuit.chunks()); }

        @Override public int chunkSize(int j) { return circuit.description().chunkSize(j); }

        @Override public int overlap(int j, int k) { return circuit.description().overlap(j, k); }

        @Override public double denominator(int j) { return circuit.description().maskingDenominator(j); }

        @Override public ListParseParams params() { return circuit.description().params(); }
    }

    /**
     * After each moved test (one that takes an {@link Impl}), every legacy subject built since the previous test
     * still holds the W and M it was built with. A moved test whose legacy run moved a weight is not a valid
     * move, so the test fails here.
     */
    final class WeightsUnchanged implements BeforeEachCallback, AfterEachCallback {
        /** Legacy subjects checked so far, over the whole run: a non-vacuity count. */
        static int checked;

        @Override
        public void beforeEach(ExtensionContext context) {
            Legacy.LIVE.clear(); // subjects built outside this class's tests are not this test's
        }

        @Override
        public void afterEach(ExtensionContext context) {
            var built = List.copyOf(Legacy.LIVE);
            Legacy.LIVE.clear();
            if (!Arrays.asList(context.getRequiredTestMethod().getParameterTypes()).contains(Impl.class)) {
                return; // a legacy-only test: nothing moved, nothing to check
            }
            for (Legacy s : built) {
                if (!s.weightsUnchanged()) {
                    throw new AssertionError(context.getRequiredTestMethod().getName() + " " + context.getDisplayName()
                                             + ": the legacy run moved W or M (" + s.d.params() + ")");
                }
                checked++;
            }
        }
    }
}
