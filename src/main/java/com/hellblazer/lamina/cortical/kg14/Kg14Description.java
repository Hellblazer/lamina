// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * One chunk per ordered list of 1 to {@link Kg14Params#MAX_LIST} distinct items, with KG14's unsupervised
 * weights (eq 8, p. 011): one vector r per list size s, uniform on the simplex, and the s! chunks of each item
 * set take the s! permutations of r, {@code W_iJ = (1/s)(1 - p_s) + r_perm(q) p_s} for the set's q-th item,
 * {@code p_s = p sqrt((s+1)/(s-1))}; singletons have W = 1. Chunks are enumerated as the probe enumerates them
 * ({@code kg14.py Field}): by size, then the item sets in lexicographic order, then the permutations of
 * {@code 0..s-1} in lexicographic order, so chunk indices are the probe's.
 *
 * @param items  item count n
 * @param sets   each chunk's item set, ascending
 * @param orders each chunk's items by descending weight, ties in set order: the list the chunk codes
 * @param w      bottom-up weights {@code W_iJ}, row-major {@code [item][chunk]}, zero off a chunk's set
 * @param params the gains
 */
public record Kg14Description(int items, int[][] sets, int[][] orders, float[] w, Kg14Params params) {

    public Kg14Description {
        Objects.requireNonNull(params, "params");
        if (items < 1) {
            throw new IllegalArgumentException("items " + items);
        }
        if (sets.length == 0 || orders.length != sets.length) {
            throw new IllegalArgumentException(sets.length + " sets, " + orders.length + " orders");
        }
        sets = deep(sets);
        orders = deep(orders);
        int nc = sets.length;
        for (int j = 0; j < nc; j++) {
            int[] set = sets[j];
            if (set.length == 0 || set.length > Kg14Params.LIST_CAP) {
                throw new IllegalArgumentException("set " + j + " has " + set.length + " items");
            }
            for (int q = 0; q < set.length; q++) {
                if (set[q] < 0 || set[q] >= items || (q > 0 && set[q] <= set[q - 1])) {
                    throw new IllegalArgumentException("set " + j + " is not ascending in [0, " + items + "): "
                                                       + Arrays.toString(set));
                }
            }
            int[] sorted = orders[j].clone();
            Arrays.sort(sorted);
            if (!Arrays.equals(sorted, set)) {
                throw new IllegalArgumentException("order " + j + " " + Arrays.toString(orders[j])
                                                   + " is not a permutation of " + Arrays.toString(set));
            }
        }
        if (w.length != Math.multiplyExact(items, nc)) {
            throw new IllegalArgumentException(w.length + " weights for " + items + " items x " + nc + " chunks");
        }
        w = w.clone();
        for (int j = 0; j < nc; j++) {
            boolean[] member = new boolean[items];
            for (int i : sets[j]) {
                member[i] = true;
            }
            for (int i = 0; i < items; i++) {
                float v = w[i * nc + j];
                if (!Float.isFinite(v) || (!member[i] && v != 0f)) {
                    throw new IllegalArgumentException("W[" + i + "][" + j + "] = " + v
                                                       + (member[i] ? "" : " off chunk " + j + "'s set"));
                }
            }
        }
    }

    /**
     * The field over {@code items} items from the r vectors: {@code r[s]} (length s) for s = 2..4, as double;
     * {@code r[0]} and {@code r[1]} are unused. W is computed in double and stored as float.
     */
    public static Kg14Description of(int items, double[][] r, Kg14Params params) {
        return of(items, r, params, Kg14Params.MAX_LIST);
    }

    /**
     * The field of every ordered list of 1 to {@code maxList} items, {@code maxList} at most {@link Kg14Params#LIST_CAP}; {@code r[s]} for
     * s = 2..maxList. With {@code maxList = }{@link Kg14Params#MAX_LIST} it is {@link #of(int, double[][], Kg14Params)}, bit for bit.
     */
    public static Kg14Description of(int items, double[][] r, Kg14Params params, int maxList) {
        if (maxList < 1 || maxList > Kg14Params.LIST_CAP) {
            throw new IllegalArgumentException("maxList " + maxList);
        }
        if (items < maxList) {
            throw new IllegalArgumentException("items " + items + " < " + maxList);
        }
        if (r == null || r.length <= maxList) {
            throw new IllegalArgumentException("r needs rows 2.." + maxList);
        }
        List<int[]> sets = new ArrayList<>(), orders = new ArrayList<>();
        List<double[]> weights = new ArrayList<>();
        for (int s = 1; s <= maxList; s++) {
            if (s > 1 && !onSimplex(r[s], s)) {
                throw new IllegalArgumentException("r[" + s + "] is not on the " + s + "-simplex: " + Arrays.toString(r[s]));
            }
            List<int[]> perms = permutations(s);
            for (int[] set : combinations(items, s)) {
                for (int[] perm : perms) {
                    double[] wj = new double[s];
                    if (s == 1) {
                        wj[0] = 1;
                    } else {
                        double p = Kg14Params.P * Math.sqrt((s + 1.0) / (s - 1.0)); // eq 8 p. 010; value p. 011
                        for (int q = 0; q < s; q++) {
                            wj[q] = (1.0 / s) * (1 - p) + r[s][perm[q]] * p;
                        }
                    }
                    sets.add(set);
                    weights.add(wj);
                    orders.add(byDescendingWeight(set, wj));
                }
            }
        }
        int nc = sets.size();
        float[] w = new float[Math.multiplyExact(items, nc)];
        for (int j = 0; j < nc; j++) {
            int[] set = sets.get(j);
            for (int q = 0; q < set.length; q++) {
                w[set[q] * nc + j] = (float) weights.get(j)[q];
            }
        }
        return new Kg14Description(items, sets.toArray(int[][]::new), orders.toArray(int[][]::new), w, params);
    }

    /** The field with r drawn uniformly on each simplex from {@code seed} (normalized exponentials). */
    public static Kg14Description seeded(int items, long seed, Kg14Params params) {
        return seeded(items, seed, params, Kg14Params.MAX_LIST);
    }

    /** {@link #seeded(int, long, Kg14Params)} over lists of 1 to {@code maxList} items; the r of sizes up to 4 are the same draws. */
    public static Kg14Description seeded(int items, long seed, Kg14Params params, int maxList) {
        Random rng = new Random(seed);
        double[][] r = new double[maxList + 1][];
        for (int s = 2; s <= maxList; s++) { // eq 8 p. 011: one r per size above 1
            r[s] = new double[s];
            double sum = 0;
            for (int q = 0; q < s; q++) {
                r[s][q] = -Math.log(1 - rng.nextDouble());
                sum += r[s][q];
            }
            for (int q = 0; q < s; q++) {
                r[s][q] /= sum;
            }
        }
        return of(items, r, params, maxList);
    }

    public int chunkCount() { return sets.length; }

    public int chunkSize(int j) { return sets[j].length; }

    @Override public int[][] sets() { return deep(sets); }

    @Override public int[][] orders() { return deep(orders); }

    @Override public float[] w() { return w.clone(); }

    /** The list chunk j codes. */
    public int[] order(int j) { return orders[j].clone(); }

    /** The 0/1 complement of membership, {@code [item][chunk]}: 1 where the item is outside the chunk's set. */
    public float[] complement() {
        int nc = sets.length;
        float[] out = new float[items * nc];
        Arrays.fill(out, 1f);
        for (int j = 0; j < nc; j++) {
            for (int i : sets[j]) {
                out[i * nc + j] = 0f;
            }
        }
        return out;
    }

    /** Whether chunk j codes exactly this list: the same items in the same order. */
    public boolean exact(int j, int[] list) {
        return Arrays.equals(orders[j], list);
    }

    /** Length s, every entry finite and non-negative, sum 1 to rounding; false for NaN. */
    private static boolean onSimplex(double[] v, int s) {
        if (v == null || v.length != s) {
            return false;
        }
        double sum = 0;
        for (double x : v) {
            if (!(Double.isFinite(x) && x >= 0)) {
                return false;
            }
            sum += x;
        }
        return Math.abs(sum - 1) <= 1e-9; // engineering: simplex check, rounding of a normalized double vector
    }

    private static int[] byDescendingWeight(int[] set, double[] wj) {
        Integer[] idx = new Integer[set.length];
        for (int q = 0; q < set.length; q++) {
            idx[q] = q;
        }
        Arrays.sort(idx, (a, b) -> Double.compare(wj[b], wj[a])); // stable: ties keep set order
        int[] out = new int[set.length];
        for (int q = 0; q < set.length; q++) {
            out[q] = set[idx[q]];
        }
        return out;
    }

    /** {@code itertools.combinations(range(n), s)}. */
    private static List<int[]> combinations(int n, int s) {
        List<int[]> out = new ArrayList<>();
        int[] c = new int[s];
        for (int q = 0; q < s; q++) {
            c[q] = q;
        }
        while (true) {
            out.add(c.clone());
            int q = s - 1;
            while (q >= 0 && c[q] == n - s + q) {
                q--;
            }
            if (q < 0) {
                return out;
            }
            c[q]++;
            for (int k = q + 1; k < s; k++) {
                c[k] = c[k - 1] + 1;
            }
        }
    }

    /** {@code itertools.permutations(range(s))}: lexicographic. */
    private static List<int[]> permutations(int s) {
        List<int[]> out = new ArrayList<>();
        permute(new int[s], new boolean[s], 0, out);
        return out;
    }

    private static void permute(int[] p, boolean[] used, int k, List<int[]> out) {
        if (k == p.length) {
            out.add(p.clone());
            return;
        }
        for (int v = 0; v < p.length; v++) {
            if (!used[v]) {
                used[v] = true;
                p[k] = v;
                permute(p, used, k + 1, out);
                used[v] = false;
            }
        }
    }

    private static int[][] deep(int[][] a) {
        int[][] out = new int[a.length][];
        for (int j = 0; j < a.length; j++) {
            if (a[j] == null) {
                throw new IllegalArgumentException("row " + j + " is null");
            }
            out[j] = a[j].clone();
        }
        return out;
    }
}
