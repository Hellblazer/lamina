// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.pathway.OutstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListParseLearningRollbackTest {

    @Test
    void rejectedSecondLawDoesNotLeaveTheFirstLawAdvanced() {
        rejectAndRetry(ListParseParams.published().withSelfInhibition(false), 2.1f, OutstarLaw.class);
    }

    @Test
    void rejectedUpperPhaseBDoesNotLeaveEitherLawAdvanced() {
        rejectAndRetry(ListParseParams.published(), .5f, Layer23.class);
    }

    private static void rejectAndRetry(ListParseParams params, float dt, Class<?> rejectingClass) {
        var circuit = circuit(params);
        float[] lower = circuit.lower().state();
        float[] upper = circuit.upper().state();
        float[] instarHi = circuit.instar().weights().value();
        int[] before = bits(circuit);

        var failure = assertThrows(IllegalStateException.class, () -> circuit.step(dt));
        assertTrue(Arrays.stream(failure.getStackTrace()).anyMatch(frame -> frame.getClassName().equals(
                       rejectingClass.getName())), failure::toString);
        assertSame(lower, circuit.lower().state());
        assertSame(upper, circuit.upper().state());
        assertSame(instarHi, circuit.instar().weights().value());
        assertArrayEquals(before, bits(circuit));

        var fresh = circuit(params);
        fresh.step(.1f);
        circuit.step(.1f);
        assertArrayEquals(bits(fresh), bits(circuit));
    }

    private static ListParseKitCircuit circuit(ListParseParams params) {
        var circuit = new ListParseKitCircuit(ListParseDescription.prefixes(1, params), 1, Precision.COMPENSATED);
        circuit.load(0, new float[] {.25f, .125f, .5f});
        return circuit;
    }

    private static int[] bits(ListParseKitCircuit circuit) {
        var instar = circuit.instar();
        var outstar = circuit.outstar();
        float outstarLo = outstar.lo(0);
        // The positive Outstar hi in this fixture is recovered as (double(hi) - double(lo)) + double(lo).
        float outstarHi = (float) (outstar.exact(0) + outstarLo);
        return new int[] {
            Float.floatToRawIntBits(circuit.lower().state()[0]),
            Float.floatToRawIntBits(circuit.lower().state()[1]),
            Float.floatToRawIntBits(circuit.upper().state()[0]),
            Float.floatToRawIntBits(instar.weights().value()[0]),
            Float.floatToRawIntBits(instar.lo(0)),
            Float.floatToRawIntBits(outstarHi),
            Float.floatToRawIntBits(outstarLo)
        };
    }
}
