// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;

import java.util.Arrays;

/**
 * Fixed-input alternatives to the RDR-102 mean (lamina-uii.2). The assignment of lists to KG14
 * chunks stays fixed. Only the within-presentation weights of the Y samples change.
 */
public record StoreEndpoints(Row unit, Row f2) {
    public record Row(float[] taps, double mass) {}

    /** One pass maps a starting tap u to (1 - mass) u + sum. Its fixed point is sum / mass. */
    static final class Pass {
        private final double[] sum;
        private double mass;

        Pass(int items) { sum = new double[items]; }

        void add(float[] y, double b) {
            if (!(b >= 0 && b <= 1)) throw new IllegalArgumentException("step factor " + b);
            mass += b * (1 - mass);
            for (int i = 0; i < sum.length; i++) {
                sum[i] += b * (y[i] - sum[i]);
            }
        }

        Row endpoint(float initial) {
            float[] taps = new float[sum.length];
            for (int i = 0; i < sum.length; i++) {
                taps[i] = mass == 0 ? initial : Math.max(ListStore.TAP_FLOOR, (float) (sum[i] / mass));
                if (!Float.isFinite(taps[i])) throw new ArithmeticException("nonfinite tap " + i);
            }
            return new Row(taps, mass);
        }
    }

    /** Same circuit, clock, and pre-step sampling as ListStore.fixedPoint over [0, 5 * length). */
    public static StoreEndpoints compute(int items, int[] list, int stepsPerUnit) {
        var params = ListParseParams.published().withTopDown(false);
        int[] set = list.clone();
        Arrays.sort(set);
        var circuit = new ListParseKitCircuit(ListParseDescription.of(items, new int[][] {set}, params), 1);
        circuit.reset();
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION,
                                             ListParseProtocol.IOI, stepsPerUnit);
        var unit = new Pass(items);
        var f2 = new Pass(items);
        float[] y = new float[items];
        double b = (double) protocol.dt() * ListParseParams.OUTSTAR_RATE;
        float halfCube = ListParseParams.f2Cube();
        for (long s = 0; s < protocol.steps(); s++) {
            protocol.write(s, circuit.input(), items, 0, 1);
            for (int i = 0; i < items; i++) y[i] = circuit.y(i, 0);
            // Eq 7, with the same rectification below zero as ListParseKitCircuit.
            float gate = Kernels.hill(Math.max(0f, circuit.c(0, 0)), 3, halfCube);
            unit.add(y, b);
            f2.add(y, b * gate);
            circuit.step(protocol.dt());
        }
        return new StoreEndpoints(unit.endpoint(params.initialWeight()), f2.endpoint(params.initialWeight()));
    }
}
