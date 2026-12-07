// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

/**
 * Circuit-level algebraic code run inside the staged step (K57 stage 4), after the integrated populations and phase
 * A', before the equilibrium populations: LAMINART's simple and complex cells (Raizada & Grossberg eqs 10-12, p. 21)
 * from v at t+dt. It writes into the slabs it is given, the next slabs during a step and the current ones when
 * {@link AreaPair#solveEquilibria} solves t = 0. Phase A' runs before it, so no reduction an equilibrium
 * population reads may read what the chain writes.
 */
@FunctionalInterface
public interface AlgebraicChain {

    void run(float[] lower, float[] upper);
}
