// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.module;

import com.hellblazer.dyad.cortical.pathway.Driving;
import com.hellblazer.dyad.cortical.pathway.Habituated;

/**
 * The pathways between two areas, named by direction, as data. Each pathway is a {@link Driving} that a
 * layer of the receiving area reads inside its own cell loop (source {@code OTHER_CUR} or
 * {@code OTHER_SCRATCH}, zero-copy); its gate lives in the receiving area's slab and is updated by the layer
 * listing the {@link Habituated}. A projection carries no step method: evaluating it in a pass of its own
 * would add a scratch write and a read per pathway per cell. The step sequence lives in {@link AreaPair}.
 *
 * @param bottomUp   lower-to-upper pathways, read by upper layers
 * @param topDown    upper-to-lower pathways, read by lower layers
 * @param bottomUpGates gates of the bottom-up pathways (upper slab)
 * @param topDownGates  gates of the top-down pathways (lower slab)
 */
public record Projection(Driving[] bottomUp, Driving[] topDown, Habituated[] bottomUpGates,
                         Habituated[] topDownGates) {

    public Projection {
        bottomUp = bottomUp.clone();
        topDown = topDown.clone();
        bottomUpGates = bottomUpGates.clone();
        topDownGates = topDownGates.clone();
    }
}
