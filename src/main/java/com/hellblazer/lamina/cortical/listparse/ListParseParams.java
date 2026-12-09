// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * The constants of LIST PARSE eqs 2, 3 and 5 (Grossberg &amp; Pearson 2008, Appendix A.3-A.5, pp. 96-98 of the
 * manuscript), and the reading options the printed text leaves open, as data.
 *
 * <p>The fields are copied from the legacy {@code dynamics.ListParseMaskingField.Params} and
 * {@code ListParseWorkingMemory} rather than reused: ART-q1c2.6 deletes those classes, and the kit package
 * must not depend on them. The values are the same floats, so a description built from the legacy classes
 * runs the same equations.
 *
 * <p>The options, each fixed at construction so no role kernel branches on it:
 * <ul>
 *   <li>{@code selfInhibition}: the masking sum of eq 5 includes {@code k = j} (as printed) or not.</li>
 *   <li>{@code inputFromLayer6}: the chunks read {@code [Y]+} instead of {@code [X]+} (the A.5 heading
 *       "Layer 6-to-2/3 Adaptive Filter"); the printed eq 5 reads X.</li>
 *   <li>{@code topDown}: eq 3's {@code Σ_j f1(C_j) M_ji} on or off; the paper omits it in every simulation
 *       (A.3, novel sequences).</li>
 *   <li>{@code rectifyF1}: eq 4 acts on {@code [C]+}; as printed it is singular at {@code C = -1e-6}.</li>
 * </ul>
 *
 * @param itemDecay       eqs 2 and 3 passive decay
 * @param e               eq 2 layer 6 to layer 4 gain
 * @param surround        eq 2 off-surround gain F
 * @param b               eq 3 layer 4 to layer 6 gain
 * @param chunkDecay      eq 5 passive decay
 * @param excitationGain  eq 5 bottom-up gain (the 20 of 20/(10+J))
 * @param normalizer      eq 5 bottom-up normalizer (the 10 of 20/(10+J))
 * @param selfExcitation  eq 5 self-excitation per item (the .001 of .001 J)
 * @param inhibitionGain  eq 5 masking gain
 * @param f1Half          eq 4 half-activation point
 * @param initialWeight   A.5 initial W and M
 */
public record ListParseParams(float itemDecay, float e, float surround, float b, float chunkDecay,
                              float excitationGain, float normalizer, float selfExcitation,
                              float inhibitionGain, float f1Half, float initialWeight,
                              boolean selfInhibition, boolean inputFromLayer6, boolean topDown,
                              boolean rectifyF1) {

    public static final float ITEM_DECAY = 0.1f; // eq 2 p. 096
    public static final float E = 0.05f; // eq 2 p. 096: human data
    public static final float F = 1.25f; // eq 2 p. 096: human data
    public static final float B = 0.7f; // eq 3 p. 096: A.3 prose, human data (Table 3 prints .2)
    public static final float TABLE3_B = 0.2f; // eq 3 p. 056: Table 3, serial recall
    public static final float CHUNK_DECAY = 0.1f; // eq 5 p. 097
    public static final float EXCITATION_GAIN = 20f; // eq 5 p. 097
    public static final float NORMALIZER = 10f; // eq 5 p. 097
    public static final float SELF_EXCITATION = 0.001f; // eq 5 p. 097
    public static final float INHIBITION_GAIN = 2f; // eq 5 p. 097
    public static final float F1_HALF = 1e-6f; // eq 4 p. 096
    public static final float INITIAL_WEIGHT = 0.001f; // eq 6 p. 098: W(0) = .001; M(0) = .001 under eq 8, same page
    public static final float F2_HALF = 1e-5f; // eq 7 p. 098: half-activation point of f2
    public static final float INSTAR_RATE = 1f; // eq 6 p. 098: a1 = 1
    public static final float INSTAR_GAIN = 1f; // eq 6 p. 098: d1 = 1
    public static final float INSTAR_COMPETITION = 2f; // eq 6 p. 098: h1 = 2
    public static final float OUTSTAR_RATE = 1f; // OR-5: a2 = 1 (eq 8 p. 098)

    /** The printed constants, b = .7, f1 on {@code [C]+}, self-inclusive masking, chunks read X, no top-down. */
    public static ListParseParams published() {
        return new ListParseParams(ITEM_DECAY, E, F, B, CHUNK_DECAY, EXCITATION_GAIN, NORMALIZER,
                                   SELF_EXCITATION, INHIBITION_GAIN, F1_HALF, INITIAL_WEIGHT,
                                   true, false, false, true);
    }

    public ListParseParams withB(float v) {
        return new ListParseParams(itemDecay, e, surround, v, chunkDecay, excitationGain, normalizer, selfExcitation,
                                   inhibitionGain, f1Half, initialWeight, selfInhibition, inputFromLayer6, topDown,
                                   rectifyF1);
    }

    public ListParseParams withSelfInhibition(boolean v) {
        return new ListParseParams(itemDecay, e, surround, b, chunkDecay, excitationGain, normalizer, selfExcitation,
                                   inhibitionGain, f1Half, initialWeight, v, inputFromLayer6, topDown, rectifyF1);
    }

    public ListParseParams withInputFromLayer6(boolean v) {
        return new ListParseParams(itemDecay, e, surround, b, chunkDecay, excitationGain, normalizer, selfExcitation,
                                   inhibitionGain, f1Half, initialWeight, selfInhibition, v, topDown, rectifyF1);
    }

    public ListParseParams withTopDown(boolean v) {
        return new ListParseParams(itemDecay, e, surround, b, chunkDecay, excitationGain, normalizer, selfExcitation,
                                   inhibitionGain, f1Half, initialWeight, selfInhibition, inputFromLayer6, v, rectifyF1);
    }

    public ListParseParams withRectifyF1(boolean v) {
        return new ListParseParams(itemDecay, e, surround, b, chunkDecay, excitationGain, normalizer, selfExcitation,
                                   inhibitionGain, f1Half, initialWeight, selfInhibition, inputFromLayer6, topDown, v);
    }

    /** {@code h2} of the kit's Hill signal: {@code f1Half^3}, the same float product the legacy field uses. */
    public float f1Cube() {
        return f1Half * f1Half * f1Half;
    }

    /** {@code h2} of f2's Hill signal (eq 7): {@code F2_HALF^3}. */
    public static float f2Cube() {
        return F2_HALF * F2_HALF * F2_HALF;
    }
}
