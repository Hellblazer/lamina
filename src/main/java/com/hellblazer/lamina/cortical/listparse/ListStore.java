// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The read-back store of list recall (lamina-qio, RDR-102): the outstar {@code M} from list chunks into LIST PARSE layer 6
 * (Grossberg &amp; Pearson 2008, eq 3's term {@code Σ_j f1(C_j) M_ji}, learned by eq 9, {@code dM_ji/dt = a2 g_j [Y_i - M_ji]}), with
 * the gate {@code g_j} taken from KG14's commitment instead of {@code f2(C_j)}.
 *
 * <p>Why the gate changes. The printed gate is {@code f2(C_j)} of LIST PARSE's own chunk field. That field holds {@code C} near
 * 1e-7 while a list is presented, so {@code f2} is about 1e-6, and the field mixes overlapping lists (the review of
 * {@code lamina/design-list-store-recall}, findings 2 to 4). Here the chunk that learns a list is the one KG14's learner committed to
 * it ({@link com.hellblazer.lamina.cortical.match.IdentityTags}); {@code g_j} is 1 for that chunk while the list's presentation
 * runs, over the {@link Window}, and 0 for every other chunk. The row of any other chunk is not touched.
 *
 * <p>Why the fixed point. Under repeated presentations of one list with the gate open over the window, eq 9 converges to
 * {@code M*_ji = ∫ g Y_i dt / ∫ g dt}, whatever {@code a2} is; {@code a2} is not printed, and at a gate of 1e-6 it would have to be
 * 1e5 to 1e6. The row is set to that fixed point from one presentation (an engineered departure; {@link #fixedPointIsEq9sLimit} is the
 * check that eq 9 integrated explicitly reaches it). A later presentation of the same chunk's list replaces the row: a chunk holds one
 * list.
 *
 * <p>The presentation is the store of eq 2 and eq 3 with {@code Σ f1 M} omitted, as G08's simulations of novel sequences omit it
 * (A.3), so a row learned earlier does not enter a later list's Y. Every presentation starts from rest (the rest between
 * presentations the review's finding 10 asks for).
 *
 * <p>Chunks. A chunk of this store is a LIST PARSE eq 5 cell over the item set of a KG14 chunk; the store keeps the KG14 chunk id
 * with it. {@link #description} gives the field the recall circuit runs: one cell per entry, the learned rows as M, every other M at
 * {@link ListParseParams#initialWeight()}.
 */
public final class ListStore {

    /**
     * The span of the presentation over which the gate is open, in time units from the first onset. The presentation of L items
     * lasts {@code L * ioi}; {@code to} past it holds the gate open through the rest that follows.
     */
    public record Window(double from, double to) {
        public Window {
            if (!(from >= 0) || !(to > from)) {
                throw new IllegalArgumentException("window " + from + " to " + to);
            }
        }
    }

    /** A tap of M is nonzero throughout ({@link com.hellblazer.lamina.cortical.pathway.SparseRows}): this is the floor, and the value of the zeroed control. */
    static final double TAP_FLOOR = 1e-12; // engineering: nonzero tap, five orders below any read-back that matters

    private record Entry(int chunk, int[] set, float[] m, boolean learned, int[] list) {}

    private final int items;
    private final ListParseParams params;
    private final List<Entry> entries = new ArrayList<>();

    public ListStore(int items) {
        this(items, ListParseParams.published());
    }

    /** @param params the constants of the store; the top-down term is forced off for a presentation and on for {@link #description} */
    public ListStore(int items, ListParseParams params) {
        if (items < 1) {
            throw new IllegalArgumentException("items " + items);
        }
        this.items = items;
        this.params = params;
    }

    public int items() { return items; }

    /** Number of chunk cells. */
    public int cells() { return entries.size(); }

    /** The cell of KG14 chunk {@code chunk}, or -1. */
    public int cell(int chunk) {
        for (int k = 0; k < entries.size(); k++) {
            if (entries.get(k).chunk == chunk) {
                return k;
            }
        }
        return -1;
    }

    /** The item set (ascending) of cell k. */
    public int[] set(int k) { return entries.get(k).set.clone(); }

    /** The list cell k learned, or null for an unlearned cell. */
    public int[] list(int k) {
        int[] l = entries.get(k).list;
        return l == null ? null : l.clone();
    }

    /** Whether cell k's row was learned. */
    public boolean learned(int k) { return entries.get(k).learned; }

    /** A copy of cell k's row of M. */
    public float[] row(int k) { return entries.get(k).m.clone(); }

    /** The KG14 chunk id of cell k. */
    public int chunk(int k) { return entries.get(k).chunk; }

    /** A cell for a KG14 chunk that has learned no list: its row stays at the initial weight. */
    public int addUnlearned(int chunk, int[] set) {
        checkNew(chunk);
        int[] s = set.clone();
        Arrays.sort(s);
        float[] m = new float[items];
        Arrays.fill(m, params.initialWeight());
        entries.add(new Entry(chunk, s, m, false, null));
        return entries.size() - 1;
    }

    private void checkNew(int chunk) {
        if (cell(chunk) >= 0) {
            throw new IllegalArgumentException("chunk " + chunk + " already has a cell");
        }
    }

    /**
     * Learn {@code list} into KG14 chunk {@code chunk}'s row: present it to the store (eqs 2 and 3, no top-down) at
     * {@code stepsPerUnit}, with the gate of chunk {@code chunk} open over {@code window}, and set the row to the fixed point of eq 9.
     * A chunk that already has a cell has its row replaced.
     *
     * @return the cell
     */
    public int learn(int chunk, int[] list, Window window, int stepsPerUnit) {
        int[] set = list.clone();
        Arrays.sort(set);
        float[] m = fixedPoint(list, window, stepsPerUnit);
        int k = cell(chunk);
        Entry e = new Entry(chunk, set, m, true, list.clone());
        if (k < 0) {
            entries.add(e);
            return entries.size() - 1;
        }
        if (!Arrays.equals(entries.get(k).set, set)) {
            throw new IllegalArgumentException("chunk " + chunk + " has the item set " + Arrays.toString(entries.get(k).set)
                                               + ", not " + Arrays.toString(set));
        }
        entries.set(k, e);
        return k;
    }

    /**
     * Y of the stored list over the window, as the gate-weighted time average {@code ∫ g Y dt / ∫ g dt} with g = 1 on the window: the fixed
     * point of eq 9 for this list and gate. Floored at 1e-12 where a tap must be nonzero.
     */
    float[] fixedPoint(int[] list, Window window, int stepsPerUnit) {
        var d = ListParseDescription.of(items, new int[][] {sorted(list)}, params.withTopDown(false));
        var circuit = new ListParseKitCircuit(d, 1);
        circuit.reset();
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION,
                                             ListParseProtocol.IOI, stepsPerUnit);
        float dt = protocol.dt();
        long from = Math.round(window.from() * stepsPerUnit), to = Math.round(window.to() * stepsPerUnit);
        long presented = protocol.steps();
        double[] sum = new double[items];
        long open = 0;
        for (long s = 0; s < to; s++) {
            if (s < presented) {
                protocol.write(s, circuit.input(), items, 0, 1);
            } else {
                Arrays.fill(circuit.input(), 0f);
            }
            if (s >= from) { // the gate g_j = 1 of the committed chunk, read at the state before the step
                for (int i = 0; i < items; i++) {
                    sum[i] += circuit.y(i, 0);
                }
                open++;
            }
            circuit.step(dt);
        }
        float[] m = new float[items];
        for (int i = 0; i < items; i++) {
            m[i] = (float) Math.max(sum[i] / open, TAP_FLOOR);
        }
        return m;
    }

    /**
     * Eq 9 integrated explicitly, {@code dM/dt = a2 g (Y - M)}, over {@code presentations} identical presentations: the check that
     * {@link #fixedPoint} is its limit. Returns M after the last presentation, started from the initial weight.
     */
    float[] fixedPointIsEq9sLimit(int[] list, Window window, int stepsPerUnit, double a2, int presentations) {
        var d = ListParseDescription.of(items, new int[][] {sorted(list)}, params.withTopDown(false));
        var circuit = new ListParseKitCircuit(d, 1);
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION,
                                             ListParseProtocol.IOI, stepsPerUnit);
        double dt = protocol.dt();
        long from = Math.round(window.from() * stepsPerUnit), to = Math.round(window.to() * stepsPerUnit);
        long presented = protocol.steps();
        double[] m = new double[items];
        Arrays.fill(m, params.initialWeight());
        for (int p = 0; p < presentations; p++) {
            circuit.reset();
            for (long s = 0; s < to; s++) {
                if (s < presented) {
                    protocol.write(s, circuit.input(), items, 0, 1);
                } else {
                    Arrays.fill(circuit.input(), 0f);
                }
                if (s >= from) {
                    for (int i = 0; i < items; i++) {
                        m[i] += dt * a2 * (circuit.y(i, 0) - m[i]);
                    }
                }
                circuit.step((float) dt);
            }
        }
        float[] out = new float[items];
        for (int i = 0; i < items; i++) {
            out[i] = (float) m[i];
        }
        return out;
    }

    /**
     * The field of the recall circuit: one chunk per cell over its item set, W at the initial weight, M the learned rows (or the
     * initial weight), the top-down term on. {@code zeroM} sets every M to 1e-12, the control that reads nothing back.
     */
    public ListParseDescription description(boolean zeroM) {
        if (entries.isEmpty()) {
            throw new IllegalStateException("no cells");
        }
        int nc = entries.size();
        int[][] chunks = new int[nc][];
        for (int k = 0; k < nc; k++) {
            chunks[k] = entries.get(k).set;
        }
        var d = ListParseDescription.of(items, chunks, params.withTopDown(true));
        float[] m = new float[nc * items];
        for (int k = 0; k < nc; k++) {
            for (int i = 0; i < items; i++) {
                m[k * items + i] = zeroM ? (float) TAP_FLOOR : entries.get(k).m[i];
            }
        }
        return new ListParseDescription(items, chunks, d.w(), m, d.params());
    }

    private static int[] sorted(int[] list) {
        int[] s = list.clone();
        Arrays.sort(s);
        return s;
    }
}
