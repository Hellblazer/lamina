// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.FactoredMasking;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.SoftmaxMasking;
import com.hellblazer.lamina.cortical.pathway.Term;

/**
 * How the chunk field's masking term m_J of eq 6 is pooled (lamina-377). {@link #PRINTED} is KG14's own rule and
 * the default of {@link Kg14Circuit}. The other two are departures from the print, made so that a chunk's
 * selection holds as the field grows; each is recorded as such (RDR-100). Eq 6's other terms are unchanged under
 * all three.
 *
 * <p>Printed (eq 6 with eq 10's g): {@code m_J = Σ_K g(c_K) |K| (1 + |K∩J|) / D_J}, {@code D_J = Σ_K |K| (1 +
 * |K∩J|)}, the sum over every chunk K of the field including K = J. D_J grows with the field (1,214 at 205 chunks
 * for a one-item chunk, 19,674 at 3,609), so one active chunk's inhibition of J falls with the candidate count. That is arithmetic, not the cause of a superset's steal: the numerator sums
 * over the field too, and no single gain H is exact from 64 to 3,609 chunks (docs/masking-field/kg14-scale-learned/README.md).
 *
 * <p>{@link SizeNormalized}: {@code m_J = Σ_K g(c_K) |K| (1 + |K∩J|) / D_J(n0)}, with {@code D_J(n0) = S(n0) +
 * |J| T(n0)}, {@code S(n) = Σ_s s P(n, s)}, {@code T(n) = Σ_s s² P(n, s) / n}, {@code P(n, s) = n!/(n-s)!} the
 * number of ordered lists of s of n items, the sum over s = 1..4. D_J(n0) is the printed normalizer of the field
 * over {@code n0} items, the size the gains E, F, L, H were calibrated at (n0 = {@link #REFERENCE_ITEMS}, 205 chunks): at that size the
 * rule is the printed one, bit for bit. The numerator is the field's own, so the inhibition one active chunk
 * puts on J no longer falls as chunks are added. Source: the CF-N lesion of lamina-8jf's H1 diagnostic
 * (docs/masking-field/kg14-scale-study), made a rule. It contradicts KG14's conservation of synaptic sites
 * (the maximum total inhibition to a chunk is 1), which holds only at n0.
 *
 * <p>{@link SoftmaxPool}: {@code m_J = Σ_{K≠J} ω_JK e^{β g_K} g_K / Σ_{K≠J} ω_JK e^{β g_K}}, {@code ω_JK = |K|(1
 * + |K∩J|)}, {@code β = κ ln N} with N the chunk count and {@code κ = 2 / g(1) = 4}: a divisive normalization of
 * the off-surround by a softmax pool (Carandini and Heeger 2011, Nat Rev Neurosci 13:51), with the temperature of
 * a modern Hopfield retrieval (Ramsauer et al. 2020, ICLR 2021, "Hopfield Networks is All You Need", master
 * inequality (302): a pattern at separation Δ is retrieved when {@code Δ ≥ (1/β) ln(2 N² β M²) + 2/(β N)}, so
 * {@code β ≈ 2 ln N / Δ}; here Δ is g's ceiling {@code g(1) = 1/2}, c being held below 1 by eq 6's shunt). At
 * {@code κ = 0} the pool is the arithmetic mean over K ≠ J. That is the printed rule with K = J left out:
 * {@link Printed} (eq 6) sums over every K including J, so the pool at κ = 0 is a departure from the print in that one term. K = J is
 * excluded here because a sharp pool would make a chunk's own g the pool and the chunk would inhibit itself. The gains are the field's own {@link Kg14Params}.
 * Krotov and Hopfield 2016 (dense associative memory) is the same family of retrieval rule.
 */
public sealed interface Kg14Selection {

    /** KG14's rule, as printed. */
    Kg14Selection PRINTED = new Printed();

    /** The temperature constant of the candidate-count rule: 2 / g(1), g(1) = 1 / (1 + G0²) = 1/2 for G0 = 1. */
    double KAPPA = 2.0 * (1.0 + Kg14Params.G0 * Kg14Params.G0); // engineering: Ramsauer 2020 inequality 302, 2 ln N over g(1)

    /**
     * The item count of the field {@link Kg14Params#CHOSEN} was calibrated on: five items, 205 chunks (RDR-094 discovery 13,
     * T2 {@code dyad_rdr/094-measure-5-kg14-calibration-result}; the probe's calibration field is {@code Kg14Fixture.field(seed, 5)}).
     */
    int REFERENCE_ITEMS = 5; // engineering: the calibration field of RDR-094 discovery 13

    /** {@link #sizeNormalized(int)} at {@link #REFERENCE_ITEMS}. */
    static Kg14Selection sizeNormalized() {
        return new SizeNormalized(REFERENCE_ITEMS);
    }

    /** The printed normalizer held at the field over {@code referenceItems} items. */
    static Kg14Selection sizeNormalized(int referenceItems) {
        return new SizeNormalized(referenceItems);
    }

    /** The softmax-pooled off-surround with {@code β = KAPPA ln N}. */
    static Kg14Selection softmaxPool() {
        return new SoftmaxPool(KAPPA);
    }

    /** The masking pathway of the chunk layer for the field {@code d}, writing m at scratch offset {@code out}. */
    Masking masking(Term g, Kg14Description d, int out);

    /** Printed D_J of a chunk of {@code size} items in the complete field of lists of 1 to 4 of {@code items} items. */
    static double norm(int items, int size) {
        return total(items) + size * perItem(items);
    }

    /** {@code S(n) = Σ_K |K|}, K over every ordered list of 1 to {@link Kg14Params#MAX_LIST} of n items. */
    static double total(int items) {
        double sum = 0;
        for (int s = 1; s <= Math.min(items, Kg14Params.MAX_LIST); s++) {
            sum += s * lists(items, s);
        }
        return sum;
    }

    /** {@code T(n) = Σ_{K∋i} |K|} for one item i of the complete field (the same for every item). */
    static double perItem(int items) {
        double sum = 0;
        for (int s = 1; s <= Math.min(items, Kg14Params.MAX_LIST); s++) {
            sum += (double) s * s * lists(items, s) / items;
        }
        return sum;
    }

    /** {@code P(n, s)}, the number of ordered lists of s distinct items out of n. */
    static double lists(int items, int s) {
        double p = 1;
        for (int q = 0; q < s; q++) {
            p *= items - q;
        }
        return p;
    }

    /** See {@link Kg14Selection#PRINTED}. */
    record Printed() implements Kg14Selection {
        @Override
        public Masking masking(Term g, Kg14Description d, int out) {
            return new FactoredMasking(g, d.sets(), d.items(), true, out);
        }
    }

    /**
     * See {@link Kg14Selection}: the printed normalizer of the field over {@code referenceItems} items.
     *
     * @param referenceItems n0, at least {@link Kg14Params#MAX_LIST}
     */
    record SizeNormalized(int referenceItems) implements Kg14Selection {
        public SizeNormalized {
            if (referenceItems < Kg14Params.MAX_LIST) {
                throw new IllegalArgumentException("reference items " + referenceItems);
            }
        }

        @Override
        public Masking masking(Term g, Kg14Description d, int out) {
            double[] norm = new double[d.chunkCount()];
            for (int j = 0; j < norm.length; j++) {
                norm[j] = norm(referenceItems, d.chunkSize(j));
            }
            return new FactoredMasking(g, d.sets(), d.items(), true, out, norm);
        }
    }

    /**
     * See {@link Kg14Selection}: the softmax-pooled off-surround, {@code β = kappa ln N}.
     *
     * @param kappa temperature per natural log of the chunk count, finite and not negative
     */
    record SoftmaxPool(double kappa) implements Kg14Selection {
        public SoftmaxPool {
            if (!(kappa >= 0) || !Double.isFinite(kappa)) {
                throw new IllegalArgumentException("kappa " + kappa);
            }
        }

        /** The inverse temperature for a field of {@code chunks} candidates. */
        public double beta(int chunks) {
            return kappa * Math.log(chunks);
        }

        @Override
        public Masking masking(Term g, Kg14Description d, int out) {
            return new SoftmaxMasking(g, d.sets(), d.items(), beta(d.chunkCount()), out);
        }
    }
}
