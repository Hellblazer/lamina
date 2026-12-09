// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.pathway.DenseMasking;
import com.hellblazer.lamina.cortical.pathway.FactoredMasking;
import com.hellblazer.lamina.cortical.pathway.Gated;
import com.hellblazer.lamina.cortical.pathway.GatedHill;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.HillOfGated;
import com.hellblazer.lamina.cortical.pathway.HillTimesGate;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Product;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.SoftmaxMasking;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import java.util.ArrayList;
import java.util.List;

/**
 * The staged step's construction-time analysis (K57), from the term graph of two areas: which reductions phase A'
 * recomputes, and the order of the equilibrium populations. Nothing here runs per step.
 *
 * <p>Every read and write is an interval of one area's state slab or scratch, in slab units. An equilibrium
 * population depends on another whose write interval one of its terms reads; the order is a topological sort of
 * those dependencies, ties broken by the population's index among its area's equilibria, the upper area first (so
 * x_V2, x_V1, y_V2, y_V1 for LAMINART); a cycle is refused. Phase A' is every reduction whose output an
 * equilibrium population reads. It runs before the equilibrium stage and in no order among its reductions, so an A'
 * reduction that reads an equilibrium population or another reduction's output is refused. The algebraic chain's
 * writes are not declared, so an A' reduction that reads a chain output is not detected here (it would read the
 * chain's value at t).
 */
final class StagePlan {

    private static final int STATE = 0, SCRATCH = 1;
    private static final int TOTAL = 0, SUM = 1;
    private static final int MASKING = 2; // engineering: reduction kind index
    private static final int AREAS = 2; // engineering: a pair has two areas
    private static final int KINDS = 3; // engineering: reduction kinds (total, weighted sum, masking)

    /** A half-open interval [from, to) of one area's state slab or scratch. */
    record Access(int area, int region, int from, int to) {
        boolean overlaps(Access o) {
            return area == o.area && region == o.region && from < o.to && o.from < to;
        }
    }

    /** One equilibrium population: its area (0 lower, 1 upper) and index among that area's equilibria. */
    record Step(int area, int index, EquilibriumLayer layer) {}

    private record Node(int area, int index, EquilibriumLayer layer, List<Access> reads, Access write) {
        String name() { return (area == 0 ? "lower" : "upper") + " equilibrium " + index + " at offset " + layer.offset(); }
    }

    private record Reduction(int area, int kind, int index, List<Access> reads, Access write) {
        String name() {
            return (area == 0 ? "lower" : "upper") + " " + (kind == TOTAL ? "total" : kind == SUM ? "weighted sum" : "masking")
                   + " " + index;
        }
    }

    final List<Step> order;
    final int[][][] prime; // [area][kind][indices]

    private StagePlan(List<Step> order, int[][][] prime) {
        this.order = order;
        this.prime = prime;
    }

    static StagePlan of(CorticalModule lower, CorticalModule upper) {
        int batch = lower.batch();
        CorticalModule[] areas = {lower, upper};
        List<Node> nodes = new ArrayList<>();
        List<Reduction> reductions = new ArrayList<>();
        for (int a = 0; a < AREAS; a++) {
            EquilibriumLayer[] eq = areas[a].equilibria();
            for (int k = 0; k < eq.length; k++) {
                int w = eq[k].cells() * batch;
                List<Access> reads = new ArrayList<>();
                for (Term t : eq[k].terms()) reads(t, a, w, batch, reads);
                nodes.add(new Node(a, k, eq[k], reads, new Access(a, STATE, eq[k].offset(), eq[k].offset() + w)));
            }
            Total[] totals = areas[a].totalDefs();
            for (int i = 0; i < totals.length; i++) {
                List<Access> reads = new ArrayList<>();
                for (Term t : totals[i].terms()) reads(t, a, totals[i].cells() * batch, batch, reads);
                reductions.add(new Reduction(a, TOTAL, i, reads,
                                             new Access(a, SCRATCH, totals[i].out(), totals[i].out() + batch)));
            }
            WeightedSum[] sums = areas[a].sumDefs();
            for (int i = 0; i < sums.length; i++) {
                List<Access> reads = new ArrayList<>();
                reads(sums[i].term(), a, sums[i].nSrc() * batch, batch, reads);
                reductions.add(new Reduction(a, SUM, i, reads,
                                             new Access(a, SCRATCH, sums[i].out(), sums[i].out() + sums[i].nDst() * batch)));
            }
            Masking[] maskings = areas[a].maskingDefs();
            for (int i = 0; i < maskings.length; i++) {
                List<Access> reads = new ArrayList<>();
                int n, out;
                Term term;
                switch (maskings[i]) {
                    case DenseMasking d -> { term = d.term(); n = d.n(); out = d.out(); }
                    case FactoredMasking f -> { term = f.term(); n = f.n(); out = f.out(); }
                    case SoftmaxMasking f -> { term = f.term(); n = f.n(); out = f.out(); }
                }
                reads(term, a, n * batch, batch, reads); // every masking pass reads n cells of the source
                reductions.add(new Reduction(a, MASKING, i, reads, new Access(a, SCRATCH, out, out + n * batch)));
            }
        }

        // phase A': the reductions an equilibrium reads. A' runs its reductions in kind order with no ordering among
        // them, so one that reads another reduction's output (A' or a phase-A value at t) is refused, as is one that
        // reads an equilibrium population, which is evaluated after A'.
        boolean[] inPrime = new boolean[reductions.size()];
        for (int r = 0; r < reductions.size(); r++) {
            for (Node n : nodes) if (any(n.reads(), reductions.get(r).write())) inPrime[r] = true;
        }
        for (int r = 0; r < reductions.size(); r++) {
            if (!inPrime[r]) continue;
            Reduction red = reductions.get(r);
            for (Node n : nodes) {
                if (any(red.reads(), n.write())) {
                    throw new IllegalArgumentException("phase A' " + red.name() + " reads " + n.name()
                                                       + ", which is evaluated after phase A'");
                }
            }
            for (Reduction other : reductions) {
                if (any(red.reads(), other.write())) {
                    throw new IllegalArgumentException("phase A' " + red.name() + " reads " + other.name()
                                                       + "; phase A' reductions have no order among them");
                }
            }
        }
        int[][][] prime = new int[AREAS][KINDS][];
        for (int a = 0; a < AREAS; a++) {
            for (int kind = 0; kind < KINDS; kind++) {
                List<Integer> idx = new ArrayList<>();
                for (int r = 0; r < reductions.size(); r++) {
                    Reduction red = reductions.get(r);
                    if (inPrime[r] && red.area() == a && red.kind() == kind) idx.add(red.index());
                }
                prime[a][kind] = idx.stream().mapToInt(Integer::intValue).toArray();
            }
        }

        // equilibrium order: topological, ties by index then upper area first
        nodes.sort((p, q) -> p.index() != q.index() ? Integer.compare(p.index(), q.index())
                                                     : Integer.compare(q.area(), p.area()));
        int n = nodes.size();
        boolean[][] after = new boolean[n][n]; // after[i][j]: i reads j's write
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                after[i][j] = any(nodes.get(i).reads(), nodes.get(j).write());
            }
            if (after[i][i]) {
                throw new IllegalArgumentException("equilibrium cycle: " + nodes.get(i).name() + " reads itself");
            }
        }
        boolean[] done = new boolean[n];
        List<Step> order = new ArrayList<>();
        while (order.size() < n) {
            int pick = -1;
            for (int i = 0; i < n && pick < 0; i++) {
                if (done[i]) continue;
                boolean ready = true;
                for (int j = 0; j < n; j++) if (after[i][j] && !done[j]) ready = false;
                if (ready) pick = i;
            }
            if (pick < 0) {
                List<String> left = new ArrayList<>();
                for (int i = 0; i < n; i++) if (!done[i]) left.add(nodes.get(i).name());
                throw new IllegalArgumentException("equilibrium cycle among " + left);
            }
            done[pick] = true;
            Node p = nodes.get(pick);
            order.add(new Step(p.area(), p.index(), p.layer()));
        }
        return new StagePlan(List.copyOf(order), prime);
    }

    /** Give each area its phase-A' subset. */
    void prime(CorticalModule lower, CorticalModule upper) {
        CorticalModule[] areas = {lower, upper};
        for (int a = 0; a < AREAS; a++) areas[a].prime(prime[a][TOTAL], prime[a][SUM], prime[a][MASKING]);
    }

    private static boolean any(List<Access> reads, Access write) {
        for (Access r : reads) if (r.overlaps(write)) return true;
        return false;
    }

    /**
     * The intervals a term reads, for a consumer of {@code width} slab values; GatedHill's enable is one value per
     * member ({@code batch} wide); the external input is not a slab.
     */
    private static void reads(Term t, int area, int width, int batch, List<Access> out) {
        switch (t) {
            case Linear l -> add(l.source(), area, width, out);
            case Rectified r -> add(r.source(), area, width, out);
            case Hill h -> add(h.source(), area, width, out);
            case Product p -> { add(p.source(), area, width, out); add(p.factor(), area, width, out); }
            case Gated g -> { add(g.source(), area, width, out); add(Source.cur(g.gate()), area, width, out); }
            case GatedHill g -> {
                add(g.source(), area, width, out);
                add(Source.cur(g.gate()), area, width, out);
                add(g.enable(), area, batch, out);
            }
            case HillOfGated g -> { add(g.source(), area, width, out); add(Source.cur(g.gate()), area, width, out); }
            case HillTimesGate g -> { add(g.source(), area, width, out); add(Source.cur(g.gate()), area, width, out); }
        }
    }

    private static void add(Source s, int area, int width, List<Access> out) {
        switch (s.buffer()) {
            case Source.CUR -> out.add(new Access(area, STATE, s.offset(), s.offset() + width));
            case Source.SCRATCH -> out.add(new Access(area, SCRATCH, s.offset(), s.offset() + width));
            case Source.OTHER_CUR -> out.add(new Access(1 - area, STATE, s.offset(), s.offset() + width));
            case Source.OTHER_SCRATCH -> out.add(new Access(1 - area, SCRATCH, s.offset(), s.offset() + width));
            default -> { } // INPUT: the external input, constant through the step
        }
    }
}
