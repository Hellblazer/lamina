// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * LIST PARSE with its performance side (Grossberg &amp; Pearson 2008, Appendix A.6-A.9): the storage circuit
 * ({@link ListParseKitCircuit}: layers 4 and 6 and the chunk field) and the motor circuit
 * ({@link ListParseMotorCircuit}) that reads layer 6's gradient Y, held in step. The storage circuit is not changed and
 * is not told of the motor circuit: Y goes one way, into the motor circuit's input, so with the performance side
 * unused (or attached and ignored) the storage trajectory is the storage circuit's own, bit for bit.
 *
 * <p>One step: copy Y (plus the member's fixed interface noise) and V_m into the motor input, step the motor circuit,
 * then step the storage circuit, so both read the same time point (simultaneous explicit Euler). The caller writes the
 * item input ({@link #input}) and V_m ({@link #setVolition}) before each step and reads the selections after.
 *
 * <p>A selection is an upward crossing of S_i past .5 (eq 14's fixed selection threshold); the cell re-arms when S_i
 * falls back to .5 or below, so a cell that is selected twice is counted twice. The performed sequence of member b is
 * the items of its selections in order. Counting every crossing, not the first of each item, is what lets a study see
 * perseveration.
 *
 * <p>The interface noise is the one reading the paper's noise trials leave to this circuit (A.2 adds zero-mean
 * Gaussian noise to Y once, in a surrogate read-out): {@link #setNoise} adds a fixed offset to each Y_i on its way to
 * the motor circuit for the whole run. See the performance README.
 */
public final class ListParsePerformanceCircuit {

    private final ListParseKitCircuit storage;
    private final ListParseMotorCircuit motor;
    private final int items;
    private final int batch;
    private final float[] noise;
    private final int yCellOffset;
    private final int[] selectedItem;
    private final long[] selectedStep;
    private final int[] count;
    private final boolean[] above;
    private final int capacity;
    private long step;

    /**
     * @param capacity most selections kept per member; the count goes on past it
     */
    public ListParsePerformanceCircuit(ListParseDescription d, MotorParams motorParams, int batch, int capacity) {
        this.storage = new ListParseKitCircuit(d, batch);
        this.items = d.items();
        this.batch = batch;
        this.motor = new ListParseMotorCircuit(items, batch, motorParams);
        this.noise = new float[items * batch];
        this.yCellOffset = items * batch; // Y follows X in the lower slab
        this.capacity = capacity;
        this.selectedItem = new int[capacity * batch];
        this.selectedStep = new long[capacity * batch];
        this.count = new int[batch];
        this.above = new boolean[items * batch];
    }

    public ListParseKitCircuit storage() { return storage; }

    public ListParseMotorCircuit motor() { return motor; }

    public int items() { return items; }

    public int batch() { return batch; }

    /** The item input {@code [item][batch]}, as {@link ListParseKitCircuit#input}. */
    public float[] input() { return storage.input(); }

    public void setVolition(int b, float vm) { motor.setVolition(b, vm); }

    /** Set the fixed offset added to Y_i of member b on its way into the motor circuit. */
    public void setNoise(int i, int b, float v) { noise[i * batch + b] = v; }

    /** Steps taken since construction or {@link #reset}. */
    public long steps() { return step; }

    /** Every activity 0, the selection log empty, the noise 0. */
    public void reset() {
        storage.reset();
        motor.reset();
        java.util.Arrays.fill(noise, 0f);
        java.util.Arrays.fill(count, 0);
        java.util.Arrays.fill(above, false);
        step = 0;
    }

    /** One step of both circuits, then the selection log. */
    public void step(float dt) {
        float[] y = storage.lower().state();
        float[] in = motor.input();
        int n = items * batch;
        for (int k = 0; k < n; k++) {
            in[k] = y[yCellOffset + k] + noise[k];
        }
        motor.step(dt);
        storage.step(dt);
        step++;
        for (int i = 0; i < items; i++) {
            for (int b = 0; b < batch; b++) {
                boolean now = motor.s(i, b) > MotorParams.S_THRESHOLD;
                if (now && !above[i * batch + b]) {
                    int c = count[b]++;
                    if (c < capacity) {
                        selectedItem[b * capacity + c] = i;
                        selectedStep[b * capacity + c] = step;
                    }
                }
                above[i * batch + b] = now;
            }
        }
    }

    /** Selections member b has made (may exceed the capacity kept). */
    public int selections(int b) { return count[b]; }

    /** The item of member b's k-th selection, k below the smaller of {@link #selections} and the capacity. */
    public int selectedItem(int b, int k) { return selectedItem[b * capacity + k]; }

    /** The step count at member b's k-th selection. */
    public long selectedStep(int b, int k) { return selectedStep[b * capacity + k]; }
}
