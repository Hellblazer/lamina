// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

/**
 * The LIST PARSE cognitive working memory coupled to its masking field, Grossberg &amp; Pearson (2008)
 * Appendix A.3-A.5: {@link ListParseWorkingMemory} (layers 4 and 6, Eqs 2-3) feeding
 * {@link ListParseMaskingField} (layer 2/3, Eqs 4-8).
 *
 * <p>One {@link #step} advances both by simultaneous explicit Euler: the chunk field reads
 * {@code X} and {@code Y} at time {@code t}, the working memory reads the feedback computed from
 * {@code C} at time {@code t}.
 *
 * <p><b>Top-down feedback</b> {@code Σ_j f1(C_j) M_ji} into layer 6 (Eq 3) is omitted by default,
 * as in the paper's simulations: "The feedback from layer 2/3 chunk cells is therefore assumed to be
 * negligible in the simulations, and the term is omitted" (Appendix A.3, sequences are novel).
 * {@code topDownFeedback = true} supplies it.
 *
 * <p><b>The {@code b} conflict.</b> Appendix A.3 prints {@code b = .7} for human data; Table 3 prints
 * {@code .2}. The default is {@code .7} ({@link ListParseWorkingMemory#PUBLISHED_B}), on the evidence of
 * Figure 12, which uses the same 6-item IOI-5 protocol as Figure 13: Figure 12b's final Y bars (.393,
 * .368, .341, .314, .290, .274) are matched by {@code b = .7} to .018 at the protocol recording time
 * t = 35 (cue at 30, record 5 later; A.2, Table 3), and to .0011 at a fitted t = 39.4 (one free
 * parameter, best fit over [26, 70]); the model's gradient is steeper than the bars'. {@code b = .2}
 * gives Y of .06..0.11 and a recency gradient at every t, missing by more than .1; Y1 at t = 30 is .397
 * against the figure's plateau of about .40 ({@code ListParseFigure13Test}, figure12_*). It is not
 * chosen by Figure 13's winner amplitude, which neither value reproduces. {@link #TABLE3_B} is
 * available, and {@code b} stays open if the chunks read layer 6
 * ({@link ListParseMaskingField.Params#inputFromLayer6()}): there {@code b = .2} and {@code .7} both
 * keep the winner sequence.
 *
 * @author Hal Hildebrand
 */
public final class ListParseCircuit {

    /** Layer 4 to layer 6 gain b as printed in Table 3 (Appendix A.3 prints .7). */
    public static final float TABLE3_B = 0.2f;

    private final ListParseWorkingMemory memory;
    private final ListParseMaskingField field;
    private final boolean topDownFeedback;
    private final float[] feedback;

    public ListParseCircuit(ListParseWorkingMemory memory, ListParseMaskingField field, boolean topDownFeedback) {
        if (memory.getCapacity() != field.getItemCount()) {
            throw new IllegalArgumentException("memory capacity " + memory.getCapacity()
                                               + " != field items " + field.getItemCount());
        }
        this.memory = memory;
        this.field = field;
        this.topDownFeedback = topDownFeedback;
        this.feedback = new float[memory.getCapacity()];
    }

    /** Published human working-memory parameters with {@code b}, no top-down feedback. */
    public static ListParseCircuit of(int nItems, int[][] chunkItems, float b,
                                      ListParseMaskingField.Params params) {
        return new ListParseCircuit(
            new ListParseWorkingMemory(nItems, ListParseWorkingMemory.PUBLISHED_E,
                                       ListParseWorkingMemory.PUBLISHED_F, b),
            new ListParseMaskingField(nItems, chunkItems, params), false);
    }

    /** The Figure 13 circuit: prefix chunks over {@code nItems} items. */
    public static ListParseCircuit prefixes(int nItems, float b, ListParseMaskingField.Params params) {
        return new ListParseCircuit(
            new ListParseWorkingMemory(nItems, ListParseWorkingMemory.PUBLISHED_E,
                                       ListParseWorkingMemory.PUBLISHED_F, b),
            ListParseMaskingField.prefixes(nItems, params), false);
    }

    /** One Euler step; {@code input[i]} is the bottom-up item input {@code I_i}. */
    public void step(float[] input, float dt) {
        float[] fb = null;
        if (topDownFeedback) {
            field.feedback(feedback);
            fb = feedback;
        }
        field.step(memory.x(), memory.y(), dt);
        memory.step(input, fb, dt);
    }

    public ListParseWorkingMemory memory() { return memory; }

    public ListParseMaskingField field() { return field; }

    public boolean topDownFeedback() { return topDownFeedback; }

    /** Zero the working memory and the chunk activities; learned weights are kept. */
    public void reset() {
        memory.reset();
        field.reset();
    }
}
