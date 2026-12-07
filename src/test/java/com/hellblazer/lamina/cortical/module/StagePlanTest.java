// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.pathway.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static com.hellblazer.lamina.cortical.pathway.Source.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * K57's construction-time analysis ({@link StagePlan}) through every term slot: a read through any slot is a
 * dependency (own and other area) and puts the reduction that writes the region into phase A'; GatedHill's enable is
 * one value per member, so it does not reach a neighbouring reduction; the staged step allocates nothing.
 */
class StagePlanTest {

    static final int CELLS = StagedStepTest.CELLS, BATCH = StagedStepTest.BATCH, W = CELLS * BATCH;
    static final Shunt PLAIN = StagedStepTest.PLAIN;
    static final Signal SIG = Signal.hill(0f, 6, StagedStepTest.NU6, false);
    static final float[] COEF = {1f};

    static Projection proj() {
        return new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]);
    }

    static CorticalModule mod(int stateVars, int scratchCells, Total[] t, WeightedSum[] s, Layer... layers) {
        return new CorticalModule(stateVars * CELLS, scratchCells, BATCH, t, s, new Masking[0], layers);
    }

    /** every (kind, slot) reading the region at 'at' of buffer 'buf' (state or scratch) */
    static List<Object[]> termsReading(int buf, int at) {
        Function<Integer, Source> src = o -> new Source(buf, o);
        List<Object[]> out = new ArrayList<>();
        out.add(new Object[] {"Linear.source", new Linear(1f, src.apply(at))});
        out.add(new Object[] {"Rectified.source", new Rectified(1f, src.apply(at), 0f)});
        out.add(new Object[] {"Hill.source", new Hill(COEF, src.apply(at), SIG)});
        out.add(new Object[] {"Product.source", new Product(1f, src.apply(at), input(0))});
        out.add(new Object[] {"Product.factor", new Product(1f, input(0), src.apply(at))});
        out.add(new Object[] {"Gated.source", new Gated(1f, src.apply(at), 0)});
        out.add(new Object[] {"GatedHill.source", new GatedHill(1f, src.apply(at), SIG, 0, input(0))});
        out.add(new Object[] {"GatedHill.enable", new GatedHill(1f, input(0), SIG, 0, src.apply(at))});
        out.add(new Object[] {"HillOfGated.source", new HillOfGated(COEF, src.apply(at), SIG, 0)});
        out.add(new Object[] {"HillTimesGate.source", new HillTimesGate(COEF, src.apply(at), SIG, 0)});
        if (buf == CUR) {
            out.add(new Object[] {"Gated.gate", new Gated(1f, input(0), at)});
            out.add(new Object[] {"GatedHill.gate", new GatedHill(1f, input(0), SIG, at, input(0))});
            out.add(new Object[] {"HillOfGated.gate", new HillOfGated(COEF, input(0), SIG, at)});
            out.add(new Object[] {"HillTimesGate.gate", new HillTimesGate(COEF, input(0), SIG, at)});
        }
        return out;
    }

    /** E0 reads E1's region through each term slot: E1 must come first (own state, then the other area's). */
    @Test
    void dependencyThroughEveryTermSlot() {
        List<String> bad = new ArrayList<>();
        for (int bufKind = 0; bufKind < 2; bufKind++) {
            int buf = bufKind == 0 ? CUR : OTHER_CUR;
            for (Object[] c : termsReading(buf, W)) {
                Term t = (Term) c[1];
                EquilibriumLayer e0 = new EquilibriumLayer(2 * W, CELLS, PLAIN, new Term[] {t}, new Term[0]);
                EquilibriumLayer e1 = new EquilibriumLayer(W, CELLS, PLAIN, new Term[] {new Linear(1f, input(0))},
                                                           new Term[0]);
                CorticalModule lower, upper;
                if (buf == CUR) {
                    lower = mod(3, 1, new Total[0], new WeightedSum[0], e0, e1);
                    upper = mod(3, 1, new Total[0], new WeightedSum[0]);
                } else {
                    lower = mod(3, 1, new Total[0], new WeightedSum[0], e0);
                    upper = mod(3, 1, new Total[0], new WeightedSum[0], new Layer[] {
                    new EquilibriumLayer(W, CELLS, PLAIN, new Term[] {new Linear(1f, input(0))}, new Term[0])});
                }
                AreaPair p = new AreaPair(lower, upper, proj());
                List<Layer> order = p.equilibriumOrder();
                if (order.get(0) == e0) bad.add((buf == CUR ? "cur " : "otherCur ") + c[0]);
            }
        }
        assertEquals(List.of(), bad, "slots whose read was not seen as a dependency");
    }

    /** E0 reads a scratch region; the reduction that writes it must be in A' (own scratch, then the other area's). */
    @Test
    void aPrimeMembershipThroughEveryTermSlot() {
        List<String> bad = new ArrayList<>();
        for (int bufKind = 0; bufKind < 2; bufKind++) {
            int buf = bufKind == 0 ? SCRATCH : OTHER_SCRATCH;
            for (Object[] c : termsReading(SCRATCH, 0)) {
                Term t = bufKind == 0 ? (Term) c[1] : rebuild((String) c[0], OTHER_SCRATCH);
                EquilibriumLayer e0 = new EquilibriumLayer(3 * W, CELLS, PLAIN, new Term[] {t}, new Term[0]);
                WeightedSum s = new WeightedSum(new Linear(1f, input(0)), StagedStepTest.ring(), 0);
                WeightedSum decoy = new WeightedSum(new Linear(1f, input(0)), StagedStepTest.ring(), CELLS + 2 + 1);
                CorticalModule lower, upper;
                if (bufKind == 0) {
                    lower = mod(4, 3 * CELLS, new Total[0], new WeightedSum[] {s, decoy}, e0);
                    upper = mod(4, 3 * CELLS, new Total[0], new WeightedSum[0]);
                    new AreaPair(lower, upper, proj());
                    if (!lower.primeReductions().contains(s)) bad.add("scratch " + c[0]);
                } else {
                    lower = mod(4, 3 * CELLS, new Total[0], new WeightedSum[0], e0);
                    upper = mod(4, 3 * CELLS, new Total[0], new WeightedSum[] {s, decoy});
                    new AreaPair(lower, upper, proj());
                    if (!upper.primeReductions().contains(s)) bad.add("otherScratch " + c[0]);
                }
            }
        }
        assertEquals(List.of(), bad, "slots whose scratch read was not seen");
    }

    static Term rebuild(String name, int buf) {
        Source s = new Source(buf, 0);
        return switch (name) {
            case "Linear.source" -> new Linear(1f, s);
            case "Rectified.source" -> new Rectified(1f, s, 0f);
            case "Hill.source" -> new Hill(COEF, s, SIG);
            case "Product.source" -> new Product(1f, s, input(0));
            case "Product.factor" -> new Product(1f, input(0), s);
            case "Gated.source" -> new Gated(1f, s, 0);
            case "GatedHill.source" -> new GatedHill(1f, s, SIG, 0, input(0));
            case "GatedHill.enable" -> new GatedHill(1f, input(0), SIG, 0, s);
            case "HillOfGated.source" -> new HillOfGated(COEF, s, SIG, 0);
            case "HillTimesGate.source" -> new HillTimesGate(COEF, s, SIG, 0);
            default -> throw new IllegalArgumentException(name);
        };
    }

    /** A legitimate circuit refused: GatedHill's enable is a [batch] scalar, the plan reads cells*batch from it. */
    @Test
    void gatedHillEnableDoesNotReachTheNeighbouringReduction() {
        // lower state: y 0 (equilibrium, reads input), x W (equilibrium, GatedHill enabled by G), z-gate 2W
        EquilibriumLayer y = new EquilibriumLayer(0, CELLS, PLAIN, new Term[] {new Linear(1f, input(0))}, new Term[0]);
        EquilibriumLayer x = new EquilibriumLayer(W, CELLS, PLAIN,
                                                  new Term[] {new GatedHill(1f, input(0), SIG, 2 * W, scratch(0))},
                                                  new Term[0]);
        Total g = new Total(new Term[] {new Linear(1f, input(0))}, CELLS, 0); // G at scratch [0, BATCH)
        // a sum of y placed right after G: nobody that is read by an equilibrium population
        WeightedSum sumOfY = new WeightedSum(new Linear(1f, cur(0)), StagedStepTest.ring(), BATCH);
        CorticalModule lower = new CorticalModule(3 * CELLS, 1 + CELLS, BATCH, new Total[] {g},
                                                  new WeightedSum[] {sumOfY}, new Masking[0], new Layer[] {y, x});
        CorticalModule upper = mod(1, 1, new Total[0], new WeightedSum[0]);
        AreaPair p = new AreaPair(lower, upper, proj()); 
        assertEquals(List.of(g), lower.primeReductions());
    }




    @Test
    void noAllocationInTheStagedStep() {
        var f = StagedStepTest.fixture(true);
        float[] in = StagedStepTest.drive();
        for (int i = 0; i < 20000; i++) f.pair().step(in, .1f);
        var bean = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        for (int i = 0; i < 20000; i++) f.pair().step(in, .1f);
        long used = bean.getThreadAllocatedBytes(id) - before;
        assertTrue(used < 20000, "allocated " + used);
    }
}
