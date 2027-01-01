// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.pathway.Precision;

/**
 * Reads a trained KG14 field with no teacher and says which learned list, if any, was shown (lamina-kz3). On a partly trained field
 * {@link com.hellblazer.lamina.cortical.kg14.Kg14Readout} can pick an unused chunk over the one that learned the list. Here three things
 * are added to its trial: training's eligibility rule stays on ({@link WmEligibility}), the bottom-up input of a chunk that holds an
 * identity is scaled by {@code 1 + bias} ({@link CommitParams}), and the winner must match working memory in shape at the trial's end
 * ({@link MatchKind#SHAPE}). The bias, the shape match and its level are engineered (RDR-100), not printed. Nothing is learned.
 */
public final class Recognizer {

    private static final float NO_LEARNING = 1e-30f; // engineering: the learning rates must be positive; at this one no weight changes

    /**
     * @param bias      the advantage of a chunk that holds an identity
     * @param vigilance the shape match at or above which its identity is given
     */
    public record Params(float bias, float vigilance) {

        /**
         * The bias was chosen on the spare draws of docs/list-store-recall/repeats.md, the vigilance on those of recognizer.md beside it. It is for
         * pulses of even height: at 10 percent uneven it accepts 275 of 600 learned showings (recognizer.md).
         */
        public static final Params CHOSEN = new Params(.0003f, .9753985f); // engineering: repeats.md, recognizer.md, spare draws 201 to 208

        public Params {
            if (!(bias >= 0f) || !Float.isFinite(bias) || !(vigilance <= 1f)) {
                throw new IllegalArgumentException("bias " + bias + ", vigilance " + vigilance);
            }
        }
    }

    /**
     * @param winner   the chunk selected, or -1
     * @param identity the identity recognized, or {@link IdentityTags#NONE}: no winner, an unused one, or a match below the vigilance
     * @param match    the shape match of the field's leading chunk at the trial's end
     */
    public record Result(int winner, int identity, float match) {}

    private final SearchLearner field;
    private final int[] tagOf;
    private final Params params;
    private final float dt;

    /** @param tagOf the identity each chunk holds, or {@link IdentityTags#NONE} */
    public Recognizer(Kg14Description trained, int[] tagOf, double dt, Params params) {
        if (tagOf.length != trained.chunkCount()) {
            throw new IllegalArgumentException(tagOf.length + " tags for " + trained.chunkCount() + " chunks");
        }
        this.tagOf = tagOf.clone();
        this.params = params;
        this.dt = (float) dt;
        field = new SearchLearner(trained, Precision.COMPENSATED, dt, NO_LEARNING, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY),
                                  Kg14Params.T_END, new CommitParams(NO_LEARNING, params.bias()), true, null, new WmEligibility(trained));
    }

    /** One list, from rest, as the paper's pulses. */
    public Result recognize(int[] list) { return recognize(list, null); }

    /** One list, from rest, driven by {@code source}, or by the paper's pulses when it is null. */
    public Result recognize(int[] list, ListInput source) {
        for (int j = 0; j < tagOf.length; j++) {
            if (tagOf[j] != IdentityTags.NONE) {
                field.commitment().complete(j); // before every list: the field holds no tags of its own, so a trial's end withdraws them
            }
        }
        int w = field.presentList(1, list, IdentityTags.NONE, source).winner();
        var shape = new MatchReset(field.circuit().law().weights(), MatchParams.kg14(0f, MatchKind.SHAPE));
        shape.step(field.circuit().lower().state().clone(), 0, field.circuit().upper().state().clone(), 0, dt); // on copies: the field is not changed
        float match = shape.match();
        return new Result(w, w >= 0 && match >= params.vigilance() ? tagOf[w] : IdentityTags.NONE, match);
    }

    /** The field's weights, which recognition leaves as they were given. */
    public Kg14Description field() { return field.frozenDescription(); }
}
