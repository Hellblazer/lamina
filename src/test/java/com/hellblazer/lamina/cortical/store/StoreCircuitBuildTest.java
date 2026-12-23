// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

/**
 * RDR-107 Step 1: the STORE circuit constructs and steps through its {@code AreaPair}, and one step of the
 * production circuit is the printed right-hand side.
 *
 * <p>The roles do not expose their shunt or gate, so the wiring is checked by its effect on one Euler step from a
 * loaded state: F1 moves by {@code dt (A I_i + y_i - x_i x - B x_i)} while an input is on (eq 7 p. 473, eq 2
 * p. 472 at B = 0) and F2 stays; with every input off F1 stays and F2 moves by {@code dt (x_i - y_i)} (eq 3
 * p. 472). A wrong e, a surround that left out the cell's own activity, or a gate on the wrong population would
 * each change one of these.
 */
class StoreCircuitBuildTest {

    private static final float DT = StoreParams.DT;
    /** One Euler step in float32 against the same expression in float32: a few units in the last place. */
    private static final float ULPS = 4e-7f;

    @ParameterizedTest(name = "B = {0}")
    @ValueSource(floats = {0f, 0.35f})
    void firstStepFromRest(float b) {
        StoreParams p = StoreParams.fig4(0.3f, b);
        StoreCircuit c = new StoreCircuit(p, 1);
        c.input()[0] = 1f;
        c.step(DT);
        assertEquals(DT * p.a(), c.x(0, 0), 0f, "x_1 after one step is dt A: nothing else is nonzero at rest");
        for (int i = 1; i < c.items(); i++) {
            assertEquals(0f, c.x(i, 0), 0f, "x of an item whose input is off");
        }
        for (int i = 0; i < c.items(); i++) {
            assertEquals(0f, c.y(i, 0), 0f, "y does not move while an input is on");
        }
    }

    @ParameterizedTest(name = "B = {0}")
    @ValueSource(floats = {0f, 0.35f, 0.7f})
    void oneStepIsThePrintedRightHandSide(float b) {
        StoreParams p = StoreParams.fig4(0.3f, b);
        StoreCircuit c = new StoreCircuit(p, 1);
        int n = c.items();
        Random r = new Random(20261223L);
        for (int trial = 0; trial < 200; trial++) {
            float[] s = new float[c.memberState()];
            for (int k = 0; k < s.length; k++) {
                s[k] = r.nextFloat();
            }
            int on = r.nextInt(n);

            // an input on: F1 moves by eq 7, F2 holds
            c.load(0, s);
            java.util.Arrays.fill(c.input(), 0f);
            c.input()[on] = 1f;
            c.step(DT);
            float total = 0f;
            for (int i = 0; i < n; i++) {
                total += s[i];
            }
            for (int i = 0; i < n; i++) {
                float in = i == on ? 1f : 0f;
                float rate = p.a() * in + s[n + i] - s[i] * total - p.b() * s[i];
                assertEquals(s[i] + DT * rate, c.x(i, 0), ULPS, "x_" + i + " with input " + on + " on, trial " + trial);
                assertEquals(s[n + i], c.y(i, 0), 0f, "y_" + i + " holds while an input is on");
            }

            // every input off: F1 holds, F2 moves by eq 3
            c.load(0, s);
            java.util.Arrays.fill(c.input(), 0f);
            c.step(DT);
            for (int i = 0; i < n; i++) {
                assertEquals(s[i], c.x(i, 0), 0f, "x_" + i + " holds between inputs");
                assertEquals(s[n + i] + DT * (s[i] - s[n + i]), c.y(i, 0), ULPS, "y_" + i + " between inputs");
            }
        }
    }

    @Test
    void batchMembersAreSeparateNetworks() {
        StoreParams p = StoreParams.fig4(1.1f, 0.35f);
        StoreCircuit one = new StoreCircuit(p, 1), three = new StoreCircuit(p, 3);
        Random r = new Random(7L);
        float[][] s = new float[3][one.memberState()];
        for (float[] m : s) {
            for (int k = 0; k < m.length; k++) {
                m[k] = r.nextFloat();
            }
        }
        for (int b = 0; b < 3; b++) {
            three.load(b, s[b]);
        }
        // a different input in each member: item 2 on, item 5 on, every input off
        int[] on = {2, 5, -1};
        for (int b = 0; b < 3; b++) {
            if (on[b] >= 0) {
                three.input()[on[b] * 3 + b] = 1f;
            }
        }
        for (int k = 0; k < 10; k++) {
            three.step(DT);
        }
        float[] got = new float[one.memberState()], want = new float[one.memberState()];
        for (int b = 0; b < 3; b++) {
            one.load(0, s[b]);
            java.util.Arrays.fill(one.input(), 0f);
            if (on[b] >= 0) {
                one.input()[on[b]] = 1f;
            }
            for (int k = 0; k < 10; k++) {
                one.step(DT);
            }
            one.read(0, want);
            three.read(b, got);
            for (int k = 0; k < want.length; k++) {
                assertEquals(want[k], got[k], 0f, "member " + b + " value " + k + " matches the run made singly, exactly");
            }
        }
    }

    @Test
    void stepCountsFollowTheDurationsAndTheStep() {
        StoreParams p = StoreParams.fig4(0.3f, 0f);
        assertEquals(5000, p.inputSteps());
        assertEquals(5000, p.intervalSteps());
        assertEquals(10000, p.withDt(0.005f).inputSteps());
    }

    /**
     * {@code present} and {@code interval} are the hand-stepped run: the item on in every member for
     * {@code alpha / dt} steps of the circuit's own dt, then every input off for {@code beta / dt} steps. The
     * durations are short and the step is not the default, so every step still moves the state and a wrong count,
     * a wrong dt or a wrong member fill each change a value.
     */
    @Test
    void presentAndIntervalAreTheHandSteppedRun() {
        StoreParams p = new StoreParams(0.3f, 0.35f, 0.1f, 0.05f, 7, 0.005f, 7);
        assertEquals(20, p.inputSteps());
        assertEquals(10, p.intervalSteps());
        StoreCircuit three = new StoreCircuit(p, 3), one = new StoreCircuit(p, 1);
        Random r = new Random(11L);
        float[][] s = new float[3][one.memberState()];
        for (int b = 0; b < 3; b++) {
            for (int k = 0; k < s[b].length; k++) {
                s[b][k] = r.nextFloat();
            }
            three.load(b, s[b]);
        }
        three.present(2);
        float[][] afterInput = new float[3][one.memberState()];
        for (int b = 0; b < 3; b++) {
            three.read(b, afterInput[b]);
        }
        three.interval();
        float[] got = new float[one.memberState()], want = new float[one.memberState()];
        for (int b = 0; b < 3; b++) {
            one.load(0, s[b]);
            java.util.Arrays.fill(one.input(), 0f);
            one.input()[2] = 1f;
            for (int k = 0; k < 20; k++) {
                one.step(0.005f);
            }
            one.read(0, want);
            for (int k = 0; k < want.length; k++) {
                assertEquals(want[k], afterInput[b][k], 0f, "member " + b + " value " + k + " after present(2)");
            }
            java.util.Arrays.fill(one.input(), 0f);
            for (int k = 0; k < 10; k++) {
                one.step(0.005f);
            }
            one.read(0, want);
            three.read(b, got);
            boolean moved = false;
            for (int k = 0; k < want.length; k++) {
                assertEquals(want[k], got[k], 0f, "member " + b + " value " + k + " after interval()");
                moved |= got[k] != afterInput[b][k];
            }
            assertTrue(moved, "the interval moved member " + b);
        }
    }

    @Test
    void parametersAreChecked() {
        assertThrows(IllegalArgumentException.class, () -> new StoreParams(0f, 0f, 1f, 1f, 7, 0.01f, 7));
        assertThrows(IllegalArgumentException.class, () -> new StoreParams(0.3f, -0.1f, 1f, 1f, 7, 0.01f, 7));
        assertThrows(IllegalArgumentException.class, () -> new StoreParams(0.3f, 0f, 1f, 1f, 7, 0.01f, 8));
        assertThrows(IllegalArgumentException.class, () -> new StoreCircuit(StoreParams.fig4(0.3f, 0f), 0));
        assertThrows(IllegalArgumentException.class, () -> new StoreParams(0.3f, 0f, 0.001f, 1f, 7, 0.01f, 7),
                     "an input shorter than half a step would run no step");
    }
}
