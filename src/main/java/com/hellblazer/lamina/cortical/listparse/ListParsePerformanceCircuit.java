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
 * item input ({@link #input}) and V_m ({@link #setVolition}) before each step and reads the performances (called selections here) after.
 *
 * <p>A performance of item i is the target trace T_i (eq 15) rising past {@link MotorParams#PERFORMANCE_LEVEL}: the
 * selected plan has driven its target to the level an item performed alone reaches (half its peak), and the trajectory
 * generator's present position P_i (eq 17) is moving to it. The print says a selection is S_i past .5 (eq 14) and that the
 * winner "activates the trajectory generator through output to T_i", with P_i integrating {@code [D_i]+ G} until it
 * reaches T_i; it gives no discrete event or threshold for a performance, so the level is ours (see the performance
 * README). Counting S_i past .5 instead counts a near tie's loser, whose selection activity touches .5 for a few
 * hundredths of a unit with T_i near 0 and moves nothing. The cell re-arms when T_i falls to the level or below, so an
 * item whose target is driven up twice is counted twice. The performed sequence of member b is the items of its
 * performances in order. Counting every performance, not the first of each item, is what lets a study see perseveration.
 *
 * <p>With an item-order-rank front end ({@link ListParseRankCircuit}, lamina-gq5) the storage side has one cell per (item,
 * rank) and the front end writes its input each step from the plain item input; the performed item is the selected cell
 * modulo the item count. Without one nothing here changes.
 *
 * <p>The interface noise (A.2 adds zero-mean Gaussian noise to Y once, five time units after the recall cue, in a surrogate
 * read-out): {@link #setNoise} sets an offset added to each Y_i on its way to the motor circuit, from the step it is set
 * onward. The harness sets it five units after the cue by default (the print's timing; the printed model then recalls every
 * list of 2 to 7 items in exact order) or at t = 0 for the whole run ({@code held}, the harsher reading that gives errors at
 * L = 5 to 7). See the performance README, "Interface noise: the readings".
 */
public final class ListParsePerformanceCircuit {

    private final ListParseKitCircuit storage;
    private final ListParseMotorCircuit motor;
    private final ListParseRankCircuit ranks;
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
     * @param capacity most performances kept per member; the count goes on past it
     */
    public ListParsePerformanceCircuit(ListParseDescription d, MotorParams motorParams, int batch, int capacity) {
        this(d, motorParams, batch, capacity, null);
    }

    /**
     * With an item-order-rank front end (lamina-gq5): the caller writes the plain item input to {@link #input}, which is
     * then the front end's {@code [item][batch]} buffer, and the front end writes the storage side's input, one cell per
     * (item, rank). The description has {@code items * ranks} cells, cell {@code i + items * r}; the performed item is the
     * cell modulo the item count. With a null front end the circuit is the one above, bit for bit.
     *
     * @param ranks the front end, or null for none
     */
    public ListParsePerformanceCircuit(ListParseDescription d, MotorParams motorParams, int batch, int capacity,
                                       ListParseRankCircuit ranks) {
        if (ranks != null && (ranks.items() * ranks.ranks() != d.items() || ranks.batch() != batch)) {
            throw new IllegalArgumentException("front end " + ranks.items() + " x " + ranks.ranks() + " at batch "
                                               + ranks.batch() + " for " + d.items() + " cells at batch " + batch);
        }
        this.ranks = ranks;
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

    /** The item input {@code [item][batch]}, as {@link ListParseKitCircuit#input}; with a front end, the front end's. */
    public float[] input() { return ranks == null ? storage.input() : ranks.input(); }

    /** The item-order-rank front end, or null. */
    public ListParseRankCircuit ranks() { return ranks; }

    public void setVolition(int b, float vm) { motor.setVolition(b, vm); }

    /** Set the fixed offset added to Y_i of member b on its way into the motor circuit. */
    public void setNoise(int i, int b, float v) { noise[i * batch + b] = v; }

    /** Steps taken since construction or {@link #reset}. */
    public long steps() { return step; }

    /** Every activity 0, the performance log empty, the noise 0. */
    public void reset() {
        storage.reset();
        motor.reset();
        if (ranks != null) {
            ranks.reset();
        }
        java.util.Arrays.fill(noise, 0f);
        java.util.Arrays.fill(count, 0);
        java.util.Arrays.fill(above, false);
        step = 0;
    }

    /** One step of both circuits, then the performance log. */
    public void step(float dt) {
        float[] y = storage.lower().state();
        float[] in = motor.input();
        int n = items * batch;
        for (int k = 0; k < n; k++) {
            in[k] = y[yCellOffset + k] + noise[k];
        }
        if (ranks != null) {
            ranks.drive(storage.input());
        }
        motor.step(dt);
        storage.step(dt);
        if (ranks != null) {
            ranks.step(dt);
        }
        step++;
        for (int i = 0; i < items; i++) {
            for (int b = 0; b < batch; b++) {
                boolean now = motor.t(i, b) > MotorParams.PERFORMANCE_LEVEL;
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

    /** Performances member b has made (may exceed the capacity kept). */
    public int selections(int b) { return count[b]; }

    /** The item of member b's k-th performance, k below the smaller of {@link #selections} and the capacity. */
    public int selectedItem(int b, int k) { return selectedItem[b * capacity + k]; }

    /** The step count at which member b's k-th performance reached the level. */
    public long selectedStep(int b, int k) { return selectedStep[b * capacity + k]; }
}
