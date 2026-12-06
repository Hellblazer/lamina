// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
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
 * {@link ListParseKitCircuit} at batch size 1. {@link ListParseSplitTest} decides in code which tests move.
 *
 * <p>The legacy circuit runs as the original tests ran it, learning on ({@code Params.published()}); a moved
 * test is valid only if that leaves W and M bit-identical. {@link WeightsUnchanged} checks every legacy
 * subject a moved test can read, after each moved test, outside the test body.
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
     * W and M are unmoved in every legacy subject a moved test (one that takes an {@link Impl}) can read: those
     * built in {@code @BeforeAll} (shared runs) and those built during the test. A moved test whose legacy run
     * moved a weight is not a valid move, so the test fails here. A legacy-only test's own subjects are dropped
     * unchecked; the shared ones stay. After the class, at least one subject must have been checked if any
     * moved test ran, so a class whose tests build nothing on the legacy side cannot pass the check vacuously.
     */
    final class WeightsUnchanged implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback, AfterAllCallback {
        private static final ExtensionContext.Namespace NS = ExtensionContext.Namespace.create(WeightsUnchanged.class);

        @Override
        public void beforeAll(ExtensionContext context) {
            Legacy.LIVE.clear(); // nothing from an earlier class
            context.getStore(NS).put("moved", 0);
            context.getStore(NS).put("checked", 0);
        }

        @Override
        public void beforeEach(ExtensionContext context) {
            context.getStore(NS).put("mark", Legacy.LIVE.size());
        }

        @Override
        public void afterEach(ExtensionContext context) {
            int mark = context.getStore(NS).get("mark", Integer.class);
            var own = Legacy.LIVE.subList(mark, Legacy.LIVE.size());
            try {
                if (!Arrays.asList(context.getRequiredTestMethod().getParameterTypes()).contains(Impl.class)) {
                    return; // legacy-only: nothing moved, its own subjects are not checked
                }
                var classStore = classContext(context).getStore(NS);
                classStore.put("moved", classStore.get("moved", Integer.class) + 1);
                int checked = 0;
                for (Legacy s : Legacy.LIVE) {
                    if (!s.weightsUnchanged()) {
                        throw new AssertionError(context.getRequiredTestMethod().getName() + " "
                                                 + context.getDisplayName() + ": the legacy run moved W or M ("
                                                 + s.d.params() + ")");
                    }
                    checked++;
                }
                classStore.put("checked", classStore.get("checked", Integer.class) + checked);
            } finally {
                own.clear(); // this test's subjects go; the shared @BeforeAll ones stay
            }
        }

        /** The class's context: a parameterized invocation sits two levels below it. */
        private static ExtensionContext classContext(ExtensionContext c) {
            while (c.getTestMethod().isPresent()) {
                c = c.getParent().orElseThrow();
            }
            return c;
        }

        @Override
        public void afterAll(ExtensionContext context) {
            int moved = context.getStore(NS).get("moved", Integer.class);
            int checked = context.getStore(NS).get("checked", Integer.class);
            Legacy.LIVE.clear();
            if (moved > 0 && checked == 0) {
                throw new AssertionError(context.getDisplayName() + ": " + moved
                                         + " moved test(s) ran and no legacy subject was checked");
            }
        }
    }
}
