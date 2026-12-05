// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics.fidelity;

import com.hellblazer.lamina.dynamics.GatedItemWorkingMemory;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;

/**
 * Adapters that put the PRODUCTION classes behind {@link Subject}. Nothing here re-implements
 * an equation: each adapter loads a state into the real class, calls its real {@code step()},
 * and reads the state back. Ported from ART's {@code fidelity.Subjects}, keeping only the gated
 * item working memory's adapter.
 */
public final class Subjects {

    private Subjects() {}

    /**
     * {@link GatedItemWorkingMemory}: state layout {@code [x, y]} as in {@link ItemWmEq23}. The
     * production arrays are written directly, so any state — reachable or not — can be loaded.
     */
    public static Subject gatedItemWorkingMemory(GatedItemWorkingMemory mem) {
        int n = mem.getCapacity();
        return new Subject() {
            @Override public int stateSize() { return 2 * n; }

            @Override public void load(float[] state) {
                // A0 drives arbitrary states in any slot, so every slot is claimed first: the class's
                // slot contract (drive a slot only after add() claims it) is honoured, not bypassed.
                while (mem.getItemCount() < n) mem.add();
                System.arraycopy(state, 0, mem.x(), 0, n);
                System.arraycopy(state, n, mem.y(), 0, n);
            }

            @Override public void step(float[] input, float dt) { mem.step(input, dt); }

            @Override public void read(float[] out) {
                System.arraycopy(mem.x(), 0, out, 0, n);
                System.arraycopy(mem.y(), 0, out, n, n);
            }
        };
    }
}
