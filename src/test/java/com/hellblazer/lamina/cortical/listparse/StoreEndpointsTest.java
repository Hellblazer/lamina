// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreEndpointsTest {
    @Test
    void periodicRowAgreesWithRepeatedPassesIncludingAClosedStep() {
        var pass = new StoreEndpoints.Pass(2);
        pass.add(new float[] {1, 0}, .5);
        pass.add(new float[] {1, 1}, 0);
        pass.add(new float[] {0, 1}, .25);
        var row = pass.endpoint(.1f);
        assertEquals(.625, row.mass());
        assertArrayEquals(new float[] {.6f, .4f}, row.taps());
        double m = .1;
        for (int i = 0; i < 50; i++) {
            m += .5 * (1 - m);
            m += .25 * (0 - m);
        }
        assertEquals(m, row.taps()[0], 1e-7);
        var shut = new StoreEndpoints.Pass(1);
        shut.add(new float[] {1}, 0);
        assertEquals(.1f, shut.endpoint(.1f).taps()[0]);
        assertThrows(IllegalArgumentException.class, () -> shut.add(new float[] {1}, Double.NaN));
    }

    @Test
    void finiteRateAgreesWithListStoresDirectIntegratorAtEachLength() {
        int spu = ListStoreTest.SPU;
        var store = new ListStore(ListStoreTest.ITEMS);
        for (int[] list : ListStoreTest.LISTS) {
            var w = new ListStore.Window(0, 5.0 * list.length);
            var rows = StoreEndpoints.compute(ListStoreTest.ITEMS, list, spu);
            float[] direct = store.fixedPointIsEq9sLimit(list, w, spu, 1f, 3);
            assertArrayEquals(direct, rows.unit().taps(), 2e-5f);
            assertTrue(rows.f2().mass() > 0 && rows.f2().mass() < rows.unit().mass());
            assertTrue(rows.unit().taps()[list[0]] > rows.unit().taps()[list[list.length - 1]]);
        }
    }

    @Test
    void timeVaryingGateMatchesThePrintedCubicOnThePreStepState() {
        for (int[] list : ListStoreTest.LISTS) checkGate(list);
        checkGate(new int[] {1, 0});
    }

    private static void checkGate(int[] list) {
        int spu = ListStoreTest.SPU;
        var params = ListParseParams.published().withTopDown(false);
        int[] set = list.clone();
        java.util.Arrays.sort(set);
        var circuit = new ListParseKitCircuit(ListParseDescription.of(6, new int[][] {set}, params), 1);
        circuit.reset();
        var p = ListParseProtocol.serial(list).withStepsPerUnit(spu);
        // Independent backward product of the survival factors, retaining the entire Y history.
        int steps = Math.toIntExact(p.steps());
        double[] rate = new double[steps];
        float[][] y = new float[6][steps];
        for (int s = 0; s < steps; s++) {
            p.write(s, circuit.input(), 6, 0, 1);
            double c = Math.max(0, circuit.c(0, 0));
            rate[s] = p.dt() * Math.pow(c, 3) / (1e-15 + Math.pow(c, 3));
            for (int i = 0; i < 6; i++) y[i][s] = circuit.y(i, 0);
            circuit.step(p.dt());
        }
        double survival = 1, denominator = 0;
        double[] numerator = new double[6];
        for (int s = steps - 1; s >= 0; s--) {
            for (int i = 0; i < 6; i++) numerator[i] += survival * rate[s] * y[i][s];
            denominator += survival * rate[s];
            survival *= 1 - rate[s];
        }
        var actual = StoreEndpoints.compute(6, list, spu).f2();
        assertEquals(denominator, actual.mass(), 5e-7 * denominator);
        for (int i = 0; i < 6; i++) {
            double expected = Math.max(ListStore.TAP_FLOOR, numerator[i] / denominator);
            assertEquals(expected, actual.taps()[i], 2e-6 * expected, "item " + i);
        }
    }
}
