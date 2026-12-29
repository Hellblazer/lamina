// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Protocol;

/**
 * What drives the field's input cells while a list is shown to {@link SearchLearner}. The default is the paper's pulse to the cell named by
 * each item ({@link Kg14Protocol#write}); another source may compute the cells from the items, so that the list need not name cells.
 */
public interface ListInput {

    /** Before the first step of a trial: return to rest. */
    void reset();

    /** The step at which the list's last pulse ends, when {@link WmEligibility} reads working memory; a source with its own timing overrides it. */
    default int lastPulseEnd(int[] list, double dt) {
        return Kg14Protocol.lastPulseEnd(list, dt);
    }

    /** Write the input of every cell for step {@code step}, and advance any state the source keeps by one step of {@code dt}. */
    void write(int[] list, long step, double dt, float[] input);
}
