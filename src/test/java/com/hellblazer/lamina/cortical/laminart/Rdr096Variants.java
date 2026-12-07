// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;

import java.util.List;

/**
 * The named variants of RDR-096's candidates D1 to D4 (ART-7l1h.15): the three values on which Grossberg & Raizada
 * (2000), Vision Research 40:1413-1432, Appendix A differs from Raizada & Grossberg (2001), which names no change to them
 * (T2 dyad_rdr/096-research-13). Each is a discrete reading with no fitted parameter, a {@link Params} of the FP64 copy:
 * V2's T+ scale, the kernel draw and the kernel reading are the printed model's, so the runner chooses the reading
 * ({@code Bin}) and the start as it does for every other case.
 *
 * <p>The id is the case name of the RDR's candidate table and the ledger's output layout
 * ({@code docs/laminart/rdr-096/phase1/<id>/...}). D4 is the three values together; it is one printed reading, not a
 * search over combinations, and never enters a pair. A figure whose source is the 2000 paper cannot count for D1 to D4
 * (its model already holds these values), and a V1-only figure can test D3 only (D1 and D2 are read at V2, so are
 * no-ops without V2, and D4 then equals D3).
 */
final class Rdr096Variants {

    private Rdr096Variants() {}

    /** The 2000 paper's values (p. 1427, p. 1430, p. 1429), against the 2001 paper's 1, 5 and 1.5 (pp. 23, 25, 25). */
    static final double V21_2000 = 1.5, V12_4_2000 = 2, LAMBDA_2000 = 2.5;

    /**
     * A candidate's id (the RDR's table), a one-line name, its parameters, whether a V1-only figure can test it (the RDR's
     * V1-only column), and whether a figure whose source is the 2000 paper can count for it (never, for D1 to D4: that
     * paper's model already holds these values). A scorer reads the two flags; they are not left to prose.
     */
    record Variant(String id, String name, Params params, boolean testableAtV1Only, boolean countsOnSource2000) {}

    static final Variant D1 = new Variant("D1", "V21 = 1.5 (eq 15 of 2000, eq 16 at equilibrium; printed 1)",
                                          Params.PRINTED.withV21(V21_2000), false, false);
    static final Variant D2 = new Variant("D2", "V12^4 = 2 (eq 23 of 2000; printed 5)", Params.PRINTED.withV12Y(V12_4_2000), false, false);
    static final Variant D3 = new Variant("D3", "lambda = 2.5 in eq 20 (printed 1.5)", Params.PRINTED.withLambda(LAMBDA_2000), true, false);
    static final Variant D4 = new Variant("D4", "D1, D2 and D3 together",
                                          Params.PRINTED.withV21(V21_2000).withV12Y(V12_4_2000).withLambda(LAMBDA_2000),
                                          false, false);

    /** In the RDR's order. */
    static final List<Variant> ALL = List.of(D1, D2, D3, D4);

    /** The variants that may enter a pair: D4 already combines three readings and never does. */
    static final List<Variant> PAIRABLE = List.of(D1, D2, D3);

    static Variant byId(String id) {
        return ALL.stream().filter(v -> v.id().equals(id)).findFirst()
                  .orElseThrow(() -> new IllegalArgumentException("no such RDR-096 D variant: " + id));
    }
}
