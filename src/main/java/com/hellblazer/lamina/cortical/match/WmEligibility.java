// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;

/**
 * Eligibility read from the circuit's own working memory instead of handed over by a teacher (lamina-63u, the WM-eligibility round). The
 * item-set rule of {@link IdentityTags} lets a chunk learn list l only if the chunk's item set is the list's. Here the list's item set is
 * the set of items active in working memory at the end of the presentation, and chunk j is eligible when every one of its items is active
 * and its size equals the number of active items, that is, when its item set is the active set.
 *
 * <p>The variable read is the gated signal {@code x_i Z_i} (the item activity of KG14 eq 2 times the habituative gate of eq 7): it is what
 * the chunk field's bottom-up sum {@code 3 sum_{i in J} x_i Z_i W_iJ} of eq 6 reads, so the rule reads working memory where the chunks do.
 * An item is active when {@code x_i Z_i} is above {@link #ACTIVE}.
 *
 * <p>The threshold is engineered and read from the trace (docs/masking-field/rdr-099/capability/calibrated-start/eligibility-wm): an item
 * that was not presented is never driven (eq 2's drive is {@code .01 I_i + y_i}, and both are 0 for it), so its {@code x_i Z_i} is exactly 0;
 * an item that was presented stands at {@code .0058} or more at the end of its pulse and at the end of the presentation for every one of the
 * 205 lists (the lowest is .005786, a one-item list; later items raise the earlier ones slightly). Every threshold in (0, .0057] gives the
 * same sets; {@link #ACTIVE} is a quarter of eq 2's input amplitude, 2.3 times below the weakest present item and above the 0 of an absent one.
 *
 * <p>No allocation after the constructor.
 */
public final class WmEligibility {

    /** The level above which an item's gated signal counts as active. */
    public static final float ACTIVE = Kg14Params.X_INPUT / 4; // engineering: a quarter of the eq 2 input amplitude, below the weakest presented item (.0058) and above 0

    private final int items;
    private final int[][] sets;
    private final float active;
    private final boolean[] on;
    private final boolean[] eligible;
    private int count;

    public WmEligibility(Kg14Description d) {
        this(d, ACTIVE);
    }

    /** @param active the level above which an item counts as active; at least 0 */
    public WmEligibility(Kg14Description d, float active) {
        if (!(active >= 0f)) {
            throw new IllegalArgumentException("active " + active);
        }
        this.items = d.items();
        this.sets = d.sets();
        this.active = active;
        this.on = new boolean[items];
        this.eligible = new boolean[sets.length];
    }

    /**
     * Read working memory: the active items, then the chunks whose item set is the active set.
     *
     * @param signal the gated signal {@code x_i Z_i}, item i at {@code signal[i]}
     * @return the number of active items
     */
    public int evaluate(float[] signal) {
        count = 0;
        for (int i = 0; i < items; i++) {
            on[i] = signal[i] > active;
            count += on[i] ? 1 : 0;
        }
        for (int j = 0; j < sets.length; j++) {
            boolean all = sets[j].length == count && count > 0;
            for (int i = 0; all && i < sets[j].length; i++) {
                all = on[sets[j][i]];
            }
            eligible[j] = all;
        }
        return count;
    }

    /** Whether chunk j is eligible at the last {@link #evaluate}. */
    public boolean eligible(int j) { return eligible[j]; }

    /** The last evaluation's eligibility per chunk, live (read, never written). */
    boolean[] mask() { return eligible; }

    /** The number of active items at the last evaluation. */
    public int activeItems() { return count; }

    public boolean active(int i) { return on[i]; }

    public int chunks() { return sets.length; }

    public int items() { return items; }
}
