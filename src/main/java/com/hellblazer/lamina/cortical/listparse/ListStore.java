// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntFunction;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;

/**
 * The read-back store of list recall (lamina-qio, RDR-102): the outstar {@code M} from list chunks into LIST PARSE layer 6
 * (Grossberg &amp; Pearson 2008, equation numbers of the TR-08-002 manuscript, as in {@code ListParseParams}: eq 3's term {@code Σ_j f1(C_j) M_ji}, learned by eq 8, {@code dM_ji/dt = a2 g_j [Y_i - M_ji]}), with
 * the gate {@code g_j} taken from KG14's commitment instead of {@code f2(C_j)}.
 *
 * <p>Why the gate changes. The printed gate is {@code f2(C_j)} of LIST PARSE's own chunk field. That field holds {@code C} near
 * 1e-7 while a list is presented, so {@code f2} is about 1e-6, and the field mixes overlapping lists (the review of
 * {@code lamina/design-list-store-recall}, findings 2 to 4). Here the chunk that learns a list is the one KG14's learner committed to
 * it ({@link com.hellblazer.lamina.cortical.match.IdentityTags}); {@code g_j} is 1 for that chunk while the list's presentation
 * runs, over the {@link Window}, and 0 for every other chunk. The row of any other chunk is not touched.
 *
 * <p>What the row is. Eq 8 prints {@code a2 = 1} (Appendix A.5, p. 98; {@link ListParseParams#OUTSTAR_RATE}). With the gate open over the
 * whole presentation and the same Y repeated from rest, M carried across presentations, the end-of-presentation value eq 8 settles at is
 * {@code a ∫ exp(-a (T - t)) Y dt / (1 - exp(-aT))}, which weights late Y more than early Y. The row written here is the time mean
 * {@code ∫ g Y_i dt / ∫ g dt}: the limit of that value as {@code a2} goes to 0, and at any {@code a2} the mean of M over the presentation window at periodic state, but not the
 * endpoint at a2 = 1. The two keep the order of the items and differ in ratios (a list of five: first to last 10.2 in the mean, 2.0 at the
 * endpoint; RDR-102 erratum, {@code ListStoreTest.theMeanAndTheEndpointOfListsOfTwoToFiveItems}). The mean is an engineered rule written in one presentation
 * ({@link #fixedPointIsEq9sLimit} integrates eq 8 explicitly and agrees with it only at small {@code a2}). A later presentation of the
 * same chunk's list replaces the row: a chunk holds one list.
 *
 * <p>The presentation is the store of eq 2 and eq 3 with {@code Σ f1 M} omitted, as G08's simulations of novel sequences omit it
 * (A.3), so a row learned earlier does not enter a later list's Y. Every presentation starts from rest (the rest between
 * presentations the review's finding 10 asks for).
 *
 * <p>Chunks. A row belongs to a KG14 chunk, by the chunk's id: the chunk whose commitment gated the row's learning is the cell whose
 * activity reads it back ({@link ListRecall}). {@link #rows} is M for a field of {@code chunks} cells, the learned rows in place and every
 * other row at {@link ListParseParams#initialWeight()} (A.5), which is what an unlearned chunk reads back.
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
    static final float TAP_FLOOR = 1e-12f; // engineering: nonzero tap, five orders below any read-back that matters

    private record Entry(int chunk, int[] set, float[] m, int[] list) {}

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

    /** Number of chunks with a learned row. */
    public int learnedChunks() { return entries.size(); }

    /** Whether chunk {@code chunk} has a learned row. */
    public boolean learned(int chunk) { return find(chunk) >= 0; }

    /** A copy of chunk {@code chunk}'s learned row of M, or the initial weight for a chunk that has none. */
    public float[] row(int chunk) {
        int k = find(chunk);
        if (k >= 0) {
            return entries.get(k).m.clone();
        }
        float[] m = new float[items], lo = new float[items];
        Arrays.fill(m, params.initialWeight());
        return m;
    }

    private int find(int chunk) {
        for (int k = 0; k < entries.size(); k++) {
            if (entries.get(k).chunk == chunk) {
                return k;
            }
        }
        return -1;
    }

    /**
     * Learn {@code list} into KG14 chunk {@code chunk}'s row: present it to the store (eqs 2 and 3, no top-down) at
     * {@code stepsPerUnit}, with the gate of chunk {@code chunk} open over {@code window}, and set the row to the time mean of Y over the window (the class note says how that differs from eq 8's endpoint at a2 = 1).
     * A chunk that already has a row has it replaced.
     */
    public void learn(int chunk, int[] list, Window window, int stepsPerUnit) {
        put(chunk, list, fixedPoint(list, window, stepsPerUnit));
    }

    /**
     * The result of {@link #learnTopDown}: the row after the first presentation (from the A.5 initial weight), the row the passes settled at,
     * the passes run, and the largest tap change of the last pass.
     */
    public record TopDownRow(float[] first, float[] last, int passes, float change) {}

    /**
     * Study lever (lamina-qio, RDR-102 critical assumption 9), off unless this is called: learn {@code list} into KG14 chunk {@code chunk}'s row
     * with eq 3's top-down term {@code Σ_j f1(c_j) M_ji} on during the presentation, fed from the row as it is learned. Only the committed chunk's
     * cell is read (the others are not the list's): {@code f1At} gives its f1 at a time in units from the first onset, and {@code M_j} is the
     * chunk's current row, held for a presentation (eq 8's rate is slow against a presentation) and replaced by the time mean of that
     * presentation, from the A.5 initial weight; presentations repeat until no tap changes by more than {@code tolerance} or {@code maxPasses}
     * is reached. The term enters layer 6 by operator splitting at the step, as {@link ListRecall} adds it. The row stored is the last one.
     */
    public TopDownRow learnTopDown(int chunk, int[] list, Window window, int stepsPerUnit, DoubleUnaryOperator f1At, int maxPasses, float tolerance) {
        float[] first = null, m = new float[items];
        Arrays.fill(m, params.initialWeight());
        float change = 0f;
        int passes = 0;
        while (passes < maxPasses) {
            float[] next = fixedPoint(list, window, stepsPerUnit, f1At, m);
            passes++;
            change = 0f;
            for (int i = 0; i < items; i++) {
                change = Math.max(change, Math.abs(next[i] - m[i]));
            }
            m = next;
            if (first == null) {
                first = m.clone();
            }
            if (change <= tolerance) {
                break;
            }
        }
        put(chunk, list, m);
        return new TopDownRow(first, m.clone(), passes, change);
    }

    /** One row of {@link #learnResonantDraw}: the chunk, the index of its list in the draw, and what the passes did. */
    public record ResonantRow(int chunk, int list, TopDownRow row) {}

    /**
     * Reading b1 of RDR-103 (lamina-uii.1.4.4): learn {@code list} into KG14 chunk {@code chunk}'s row from {@link ResonantList#store}. The list is
     * presented from rest with the loop closed and the gates on, as {@code loop}'s options say, with every row learned so far in place and this
     * chunk's own row at the A.5 initial weight (as {@link #learnTopDown} starts); the row is the time mean of Y over {@code window} (eq 8's slow-learning limit) under the
     * commitment gate, and the presentation is repeated with the new row in place until no tap changes by more than {@code tolerance} or
     * {@code maxPasses} is reached. A row still changing at the cap is used as it stands; its passes and last change are in the result, and it is
     * not a failure. The row stored is the last one.
     */
    public TopDownRow learnResonant(ResonantList loop, Kg14Description field, int chunk, int[] list, Window window, int stepsPerUnit,
                                    int maxPasses, float tolerance) {
        int nc = field.chunkCount();
        int[] set = sorted(list);
        if (!Arrays.equals(field.sets()[chunk], set)) { // the refusal of put(), before the presentations that would precede it
            throw new IllegalArgumentException("chunk " + chunk + " has the item set " + Arrays.toString(field.sets()[chunk])
                                               + ", not " + Arrays.toString(set));
        }
        float[] all = rows(nc, false);
        float[] m = new float[items];
        Arrays.fill(m, params.initialWeight());
        float[] first = null;
        float change = 0f;
        int passes = 0;
        while (passes < maxPasses) {
            System.arraycopy(m, 0, all, chunk * items, items);
            float[] next = loop.store(field, chunk, list, all, window, stepsPerUnit, null);
            passes++;
            change = 0f;
            for (int i = 0; i < items; i++) {
                change = Math.max(change, Math.abs(next[i] - m[i]));
            }
            m = next;
            if (first == null) {
                first = m.clone();
            }
            if (change <= tolerance) {
                break;
            }
        }
        put(chunk, list, m);
        return new TopDownRow(first, m.clone(), passes, change);
    }

    /**
     * {@link #learnResonant} for a draw: the lists in the draw's order, and for each list its committed chunks (the twins, chunks of one item set that
     * differ in order) one at a time in chunk-index order, whatever order {@code committed[i]} names them in, each with the rows already learned in
     * the draw in place (lamina-uii.1.4.3). Returns a record for every row in the order they settled.
     *
     * @param committed the chunks that carry each list's committed identity, as {@code ListRecallStudy.Trained.committed()}
     * @param window    the gate's window for a list of the given length
     */
    public List<ResonantRow> learnResonantDraw(ResonantList loop, Kg14Description field, int[][] lists, int[][] committed,
                                               IntFunction<Window> window, int stepsPerUnit, int maxPasses, float tolerance) {
        if (lists.length != committed.length) {
            throw new IllegalArgumentException(lists.length + " lists, " + committed.length + " committed sets");
        }
        var out = new ArrayList<ResonantRow>();
        for (int i = 0; i < lists.length; i++) {
            for (int chunk : sorted(committed[i])) {
                out.add(new ResonantRow(chunk, i, learnResonant(loop, field, chunk, lists[i], window.apply(lists[i].length), stepsPerUnit,
                                                                maxPasses, tolerance)));
            }
        }
        return out;
    }

    private void put(int chunk, int[] list, float[] m) {
        int[] set = list.clone();
        Arrays.sort(set);
        int k = find(chunk);
        Entry e = new Entry(chunk, set, m, list.clone());
        if (k < 0) {
            entries.add(e);
            return;
        }
        if (!Arrays.equals(entries.get(k).set, set)) {
            throw new IllegalArgumentException("chunk " + chunk + " has the item set " + Arrays.toString(entries.get(k).set)
                                               + ", not " + Arrays.toString(set));
        }
        entries.set(k, e);
    }

    /**
     * Y of the stored list over the window, as the gate-weighted time average {@code ∫ g Y dt / ∫ g dt} with g = 1 on the window: eq 8's
     * limit as {@code a2} goes to 0 for this list and gate, not its endpoint at the printed a2 = 1 (see the class comment). Floored at 1e-12 where a tap must be nonzero.
     *
     * <p>In vector form: eq 8 over the item axis is {@code M += rate (Y - M)}, one outstar row, and the time average is that law at the
     * rate {@code 1/k} on the k-th open step ({@link #outstar}), a float running mean. Its increments (about 1e-7 at 200,000 open steps) are a few
     * ulps of the row, and rounding them one way each step drifts the mean (3e-5 of the row measured), so the update carries a Kahan
     * compensation, as the kit's outstar does in COMPENSATED mode (K60). The row, its compensation, the circuit and the protocol buffer are
     * the only state; the step allocates nothing.
     */
    float[] fixedPoint(int[] list, Window window, int stepsPerUnit) {
        return fixedPoint(list, window, stepsPerUnit, null, null);
    }

    /** {@link #fixedPoint} with, when {@code f1At} is given, eq 3's term {@code f1(c) row_i} added to Y_i at the step: the study lever of {@link #learnTopDown}. */
    private float[] fixedPoint(int[] list, Window window, int stepsPerUnit, DoubleUnaryOperator f1At, float[] row) {
        var d = ListParseDescription.of(items, new int[][] {sorted(list)}, params.withTopDown(false));
        var circuit = new ListParseKitCircuit(d, 1);
        circuit.reset();
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION,
                                             ListParseProtocol.IOI, stepsPerUnit);
        float dt = protocol.dt();
        long from = Math.round(window.from() * stepsPerUnit), to = Math.round(window.to() * stepsPerUnit); // times are double; the state is float
        long presented = protocol.steps();
        float[] m = new float[items], lo = new float[items];
        long open = 0;
        for (long s = 0; s < to; s++) {
            if (s < presented) {
                protocol.write(s, circuit.input(), items, 0, 1);
            } else {
                Arrays.fill(circuit.input(), 0f);
            }
            if (s >= from) { // the gate g_j = 1 of the committed chunk, read at the state before the step
                open++;
                outstar(m, lo, circuit, 1f / open);
            }
            if (f1At != null) { // eq 3's drive in its place in the shunting drive (1 - Y) (...), as ListRecall adds it; Y_i lies at [items + i] of the lower slab, batch 1
                float f1 = (float) f1At.applyAsDouble((double) s / stepsPerUnit); // times are double; the state is float
                float[] y = circuit.lower().state(); // re-read each step, the module may swap its buffers
                for (int i = 0; i < items; i++) {
                    y[items + i] += dt * (1f - y[items + i]) * f1 * row[i];
                }
            }
            circuit.step(dt);
        }
        for (int i = 0; i < items; i++) {
            m[i] = Math.max(m[i], TAP_FLOOR);
        }
        return m;
    }

    /**
     * Eq 8 integrated explicitly, {@code dM/dt = a2 g (Y - M)}, over {@code presentations} identical presentations: the check that
     * {@link #fixedPoint} is its limit as {@code a2} goes to 0 (at a2 = 1 it is the periodic endpoint, not the mean). Returns M after the last presentation, started from the initial weight.
     */
    float[] fixedPointIsEq9sLimit(int[] list, Window window, int stepsPerUnit, float a2, int presentations) {
        var d = ListParseDescription.of(items, new int[][] {sorted(list)}, params.withTopDown(false));
        var circuit = new ListParseKitCircuit(d, 1);
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION,
                                             ListParseProtocol.IOI, stepsPerUnit);
        float dt = protocol.dt();
        float rate = dt * a2; // g = 1
        long from = Math.round(window.from() * stepsPerUnit), to = Math.round(window.to() * stepsPerUnit);
        long presented = protocol.steps();
        float[] m = new float[items], lo = new float[items];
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
                    outstar(m, lo, circuit, rate);
                }
                circuit.step(dt);
            }
        }
        return m;
    }

    /**
     * One step of eq 8 for a row at a gate of 1, over the item axis: {@code M_i += rate (Y_i - M_i)}, in place, in float, the increment added
     * with a Kahan compensation {@code lo} (the error of the last add, carried into the next).
     */
    private void outstar(float[] m, float[] lo, ListParseKitCircuit circuit, float rate) {
        for (int i = 0; i < items; i++) {
            float inc = rate * (circuit.y(i, 0) - m[i]) - lo[i];
            float t = m[i] + inc;
            lo[i] = (t - m[i]) - inc;
            m[i] = t;
        }
    }

    /**
     * M for a field of {@code chunks} cells, {@code [chunk][item]}: the learned rows at their chunks, every other row at the initial weight.
     * {@code zeroM} sets every tap to {@link #TAP_FLOOR}, the control that reads nothing back.
     */
    public float[] rows(int chunks, boolean zeroM) {
        float[] m = new float[chunks * items];
        for (int j = 0; j < chunks; j++) {
            float[] r = zeroM ? null : row(j);
            for (int i = 0; i < items; i++) {
                m[j * items + i] = zeroM ? TAP_FLOOR : r[i];
            }
        }
        return m;
    }

    private static int[] sorted(int[] list) {
        int[] s = list.clone();
        Arrays.sort(s);
        return s;
    }
}
