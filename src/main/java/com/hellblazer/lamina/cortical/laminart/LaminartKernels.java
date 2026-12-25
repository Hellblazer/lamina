// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * One area's digitized kernels as data (Raizada & Grossberg Figs 7 and 8, pp. 27 and 28; RDR-095 Phase 0): W+ and W- from
 * source orientation r to target k (eqs 17-19), and H (eq 20, read only at r = k), each a weight at source minus
 * target offset, nonzero within its radius. The circuit builds its rows from them (K50); no kernel is a formula.
 */
public record LaminartKernels(int wRadius, LaminartLattice.OrientedWeight wPlus, LaminartLattice.OrientedWeight wMinus,
                              int hRadius, LaminartLattice.OrientedWeight h) {}
