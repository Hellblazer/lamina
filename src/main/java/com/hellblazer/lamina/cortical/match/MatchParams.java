// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

/**
 * The constants of {@link MatchReset}. ART 1 defines vigilance as {@code rho = P / Q} in eq 3.
 * ARTPHONE uses both vigilance {@code rho} and orienting gain {@code psi} (Grossberg, Boardman and Cohen 1997,
 * eq 13, p. 497). Its Fig. 18 uses {@code psi = 20} (p. 498). The continuous rule in RDR-100 uses engineered
 * defaults, including {@code psi = 1} in {@link #kg14(float)}.
 *
 * @param vigilance  rho in [0, 1]: a match below it excites the orienting node; {@link MatchKind#IDENTITY} takes 1 only (its gates do not
 *                   read it)
 * @param psi        gain of the orienting drive (ARTPHONE eq 13's psi)
 * @param tauA       time constant of the orienting node, time units
 * @param kappa      charging rate of a chunk's reset gate per unit of orienting activity and chunk signal
 * @param lambda     passive release of a reset gate per time unit; zero holds a reset for the rest of the trial
 * @param iota       shunting inhibition a fully charged reset gate puts on its chunk, per time unit
 * @param readout    half-maximum of the chunk's top-down readout signal and of its reset-charging signal (.1, half the selection level
 *                   of KG14 eq 11)
 * @param inputHalf  half-maximum of the input-on signal that lets the orienting node respond: the total item activity at which
 *                   it is half on
 * @param kind       how the item pattern is scored against the template; {@link MatchKind#OVERLAP} is the printed fuzzy AND,
 *                   {@link MatchKind#SHAPE} the engineered correlation of the deviations from the flat pattern
 */
public record MatchParams(float vigilance, float psi, float tauA, float kappa, float lambda, float iota, float readout, float inputHalf,
                          MatchKind kind) {

    /** The overlap match, as lamina-63u first built it. */
    public MatchParams(float vigilance, float psi, float tauA, float kappa, float lambda, float iota, float readout, float inputHalf) {
        this(vigilance, psi, tauA, kappa, lambda, iota, readout, inputHalf, MatchKind.OVERLAP);
    }

    public MatchParams {
        java.util.Objects.requireNonNull(kind, "kind");
        if (!(vigilance >= 0f && vigilance <= 1f)) {
            throw new IllegalArgumentException("vigilance " + vigilance);
        }
        if (kind == MatchKind.IDENTITY && vigilance != 1f) {
            throw new IllegalArgumentException("vigilance " + vigilance + " with the " + kind + " match, which takes 1");
        }
        if (!(psi >= 0f) || !(tauA > 0f) || !(kappa >= 0f) || !(lambda >= 0f) || !(iota >= 0f) || !(readout > 0f) || !(inputHalf > 0f)
            || !Float.isFinite(psi + tauA + kappa + lambda + iota + readout + inputHalf)) {
            throw new IllegalArgumentException("psi " + psi + ", tauA " + tauA + ", kappa " + kappa + ", lambda " + lambda + ", iota " + iota
                                               + ", readout " + readout + ", inputHalf " + inputHalf);
        }
    }

    /** The engineered constants of the KG14 field, with the given vigilance and the overlap match. */
    public static MatchParams kg14(float vigilance) {
        return kg14(vigilance, MatchKind.OVERLAP);
    }

    /** The engineered constants of the KG14 field, with the given vigilance and match. */
    public static MatchParams kg14(float vigilance, MatchKind kind) {
        return new MatchParams(vigilance, 1f, 1f / 32f, 100f, 0f, 64f, 0.1f, 0.005f, kind); // engineering: lamina-63u
    }

    /** The same constants at another vigilance; 0 is no search (the orienting node never fires). */
    public MatchParams withVigilance(float rho) {
        return new MatchParams(rho, psi, tauA, kappa, lambda, iota, readout, inputHalf, kind);
    }

    /** The same constants with another match. */
    public MatchParams withKind(MatchKind k) {
        return new MatchParams(vigilance, psi, tauA, kappa, lambda, iota, readout, inputHalf, k);
    }
}
