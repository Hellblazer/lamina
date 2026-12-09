// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Layer4;
import com.hellblazer.lamina.cortical.layer.Layer6;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.FactoredMasking;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.LearningLaw;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.OutstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static com.hellblazer.lamina.cortical.pathway.Source.otherScratch;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;

/**
 * LIST PARSE (Grossberg &amp; Pearson 2008, Appendix A.3-A.5, eqs 2-5) assembled from the laminar kit, learning
 * frozen (RDR-094 Step 2): a lower area holds the item working memory, layer 4 X (eq 2, {@link Layer4}) and
 * layer 6 Y (eq 3, {@link Layer6}); an upper area holds the list chunks C (eq 5, {@link Layer23}). No equation
 * is written here; every term is a pathway record.
 *
 * <ul>
 *   <li>Eq 2: drives {@code I} and {@code e[Y]+}; off-surround F times the total of those drives minus the
 *       cell's own; decay .1, ceiling 1, floor 0.</li>
 *   <li>Eq 3: drives {@code I}, {@code b[X]+} and, when {@link ListParseParams#topDown()}, the top-down
 *       {@code Σ_j f1(C_j) M_ji}, a {@link WeightedSum} run in the upper area (it reads the chunks) and read
 *       here from the other area's scratch.</li>
 *   <li>Eq 5: drives the bottom-up {@code 20/(10+J) Σ_i [X_i]+ W_ij}, a {@link WeightedSum} run in the lower
 *       area (it reads the items) with per-chunk coefficient 20/(10+J), and the self term {@code .001 J f1(C_j)},
 *       a {@link Hill} with a per-chunk coefficient (kit record K1); inhibition {@code 2 m_J} with m_J the
 *       {@link FactoredMasking} of {@code f1(C)}; decay .1, ceiling 1, floor 1, so the rate is
 *       {@code -.1C + (1-C) p - (C+1) 2 m_J}.</li>
 * </ul>
 *
 * <p>The reading options are fixed here, at construction: {@code inputFromLayer6} picks the bottom-up
 * source, {@code topDown} adds or omits the eq 3 term and its sum, {@code selfInhibition} is the masking's
 * {@code includeSelf}. With self-exclusion and a single chunk the masking sum is empty (the legacy field
 * gives inhibition 0, and {@link FactoredMasking} refuses a zero normalizer), so the chunk layer then carries
 * no inhibition term.
 *
 * <p>Learning (kit record K60, RDR-099): the constructor with a {@link Precision} attaches G08's instar, eq 6
 * ({@link InstarLaw}, a1 = d1 = 1, h1 = 2, the sum over every item k != i as printed), and outstar, eq 8
 * ({@link OutstarLaw}, a2 = 1, OR-5), both gated by f2 of eq 7 on {@code [C]+}. The instar's weights are the
 * {@link SparseRows} the bottom-up sum reads; the outstar's M is held {@code [item][chunk]}, the {@link SparseRows} by
 * target item the top-down sum reads when {@link ListParseParams#topDown()}, and it is written in either reading
 * (with the term off, nothing reads it). {@link #reset} clears the activities and keeps the weights and their
 * compensation. A law refuses batch above 1, and M must be nonzero throughout (a {@link SparseRows} tap is nonzero).
 *
 * <p>Per-member state is the lower slab {@code [X][Y]} then the upper slab {@code [C]}, each laid out
 * {@code [variable][cell]}; the slabs are {@code [variable][cell][batch]}.
 */
public final class ListParseKitCircuit {

    private final ListParseDescription description;
    private final int items;
    private final int chunks;
    private final int batch;
    private final AreaPair areas;
    private final InstarLaw instar;
    private final OutstarLaw outstar;
    private final float[] input;

    // lower slab and scratch, per-member slot of each variable's first cell
    private final int xAt = 0;
    private final int yAt;
    private final int lowerState;
    private static final int S_XSUR = 0; // engineering: scratch layout
    private static final int S_BU = 1; // engineering: scratch layout
    // upper slab and scratch
    private final int cAt = 0;
    private static final int S_M = 0; // engineering: scratch layout
    private final int sTd;

    /** The frozen field: learning off, as before K60. */
    public ListParseKitCircuit(ListParseDescription d, int batch) {
        this(d, batch, null);
    }

    /**
     * @param learning the precision of eqs 6 and 8's weight updates (kit record K60), or null for frozen weights; a law
     *                 attached refuses batch above 1
     */
    public ListParseKitCircuit(ListParseDescription d, int batch, Precision learning) {
        this.description = d;
        this.items = d.items();
        this.chunks = d.chunkCount();
        this.batch = batch;
        this.input = new float[items * batch];
        this.yAt = items;
        this.lowerState = 2 * items; // engineering: two item populations, X then Y
        this.sTd = chunks;
        int B = batch, n = items, nc = chunks;
        ListParseParams p = d.params();
        Signal f1 = Signal.hill(0f, 3, p.f1Cube(), p.rectifyF1()); // eq 4 p. 096: C^3 / (1e-6^3 + C^3)
        int[][] members = d.chunks();

        // ---- lower area: X (eq 2), Y (eq 3), and the bottom-up sum of eq 5 ----
        Shunt itemShunt = new Shunt(p.itemDecay(), 1f, 0f, 1f);
        Term[] xDrives = {new Linear(1f, Source.input(0)), new Rectified(p.e(), cur(yAt * B), 0f)};
        Layer4 xLayer = new Layer4(xAt * B, n, itemShunt, xDrives,
                                   new OffSurround(p.surround(), scratch(S_XSUR * B), xDrives),
                                   new Habituated[0], RateGate.none(cur(xAt * B)));
        Term[] yDrives = p.topDown()
                         ? new Term[] {new Linear(1f, Source.input(0)), new Rectified(p.b(), cur(xAt * B), 0f),
                                       new Linear(1f, otherScratch(sTd * B))}
                         : new Term[] {new Linear(1f, Source.input(0)), new Rectified(p.b(), cur(xAt * B), 0f)};
        Layer6 yLayer = new Layer6(yAt * B, n, itemShunt, yDrives, new Modulatory[0], new OffSurround[0],
                                   new Habituated[0], RateGate.none(cur(yAt * B)));
        float[] buCoef = new float[nc];
        for (int j = 0; j < nc; j++) {
            buCoef[j] = p.excitationGain() / (p.normalizer() + d.chunkSize(j)); // 20/(10+J)
        }
        Term buSource = new Rectified(1f, cur((p.inputFromLayer6() ? yAt : xAt) * B), 0f);
        SparseRows weights = SparseRows.fromDense(d.w(), n, nc);
        CorticalModule lower = new CorticalModule(lowerState, 1 + nc, batch,
                                                  new Total[] {new Total(xDrives, n, S_XSUR * B)},
                                                  new WeightedSum[] {new WeightedSum(buSource, weights, buCoef,
                                                                                     S_BU * B)},
                                                  new Masking[0], new Layer[] {xLayer, yLayer});

        // ---- upper area: C (eq 5), its masking, and the top-down sum of eq 3 ----
        float[] selfCoef = new float[nc];
        for (int j = 0; j < nc; j++) {
            selfCoef[j] = p.selfExcitation() * d.chunkSize(j); // .001 J
        }
        Term[] cDrives = {new Linear(1f, otherScratch(S_BU * B)), new Hill(selfCoef, cur(cAt * B), f1)};
        boolean masked = p.selfInhibition() || nc > 1;
        Term[] cInhibition = masked ? new Term[] {new Linear(p.inhibitionGain(), scratch(S_M * B))} : new Term[0];
        Layer23 cLayer = new Layer23(cAt * B, nc, new Shunt(p.chunkDecay(), 1f, 1f, 1f), cDrives, cInhibition,
                                     new Habituated[0], RateGate.none(cur(cAt * B)));
        Masking[] masking = masked
                            ? new Masking[] {new FactoredMasking(new Hill(1f, cur(cAt * B), f1), members, n,
                                                                 p.selfInhibition(), S_M * B)}
                            : new Masking[0];
        SparseRows topDownRows = learning == null ? null : itemMajor(d.m(), n, nc);
        WeightedSum[] topDown = !p.topDown() ? new WeightedSum[0]
                                : topDownRows == null
                                  ? new WeightedSum[] {new WeightedSum(new Hill(1f, cur(cAt * B), f1), d.m(), nc, n,
                                                                       sTd * B)}
                                  : new WeightedSum[] {new WeightedSum(new Hill(1f, cur(cAt * B), f1), topDownRows,
                                                                       sTd * B)};
        CorticalModule upper = new CorticalModule(nc, nc + n, batch, new Total[0], topDown, masking,
                                                  new Layer[] {cLayer});
        Projection projection = new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]);
        if (learning == null) {
            this.instar = null;
            this.outstar = null;
            this.areas = new AreaPair(lower, upper, projection);
        } else {
            // f2 acts on [C]+ as the legacy field does: eq 7 as printed is singular below 0
            Signal f2 = Signal.hill(0f, 3, ListParseParams.f2Cube(), true); // eq 7 p. 098: C^3 / (1e-5^3 + C^3)
            this.instar = new InstarLaw(ListParseParams.INSTAR_RATE, ListParseParams.INSTAR_GAIN,
                                        ListParseParams.INSTAR_COMPETITION, f2, cAt, xAt, weights,
                                        new float[weights.value().length], learning);
            this.outstar = new OutstarLaw(ListParseParams.OUTSTAR_RATE, f2, cAt, yAt, nc, n, topDownRows.value(),
                                          new float[topDownRows.value().length], learning, true);
            this.areas = new AreaPair(lower, upper, projection, null, new LearningLaw[] {instar, outstar});
        }
    }

    /** M as a {@link SparseRows} by target item with a tap on every chunk: entry {@code i * chunks + j} is M_ji. */
    private static SparseRows itemMajor(float[] m, int items, int chunks) {
        int[] start = new int[items + 1];
        int[] column = new int[items * chunks];
        float[] value = new float[items * chunks];
        for (int i = 0; i < items; i++) {
            start[i + 1] = start[i] + chunks;
            for (int j = 0; j < chunks; j++) {
                column[i * chunks + j] = j;
                value[i * chunks + j] = m[j * items + i];
            }
        }
        return new SparseRows(items, chunks, start, column, value);
    }

    /** Eq 6 on this field, or null when the weights are frozen. */
    public InstarLaw instar() { return instar; }

    /** Eq 8 on this field, or null when the weights are frozen; its M is {@code [item][chunk]}. */
    public OutstarLaw outstar() { return outstar; }

    public ListParseDescription description() { return description; }

    /** Whether the step is staged (K57); the LIST PARSE field has no chain and no equilibrium population. */
    public boolean staged() { return areas.staged(); }

    public int batch() { return batch; }

    public int items() { return items; }

    public int chunks() { return chunks; }

    /** Per-member state size: {@code [X][Y]} then {@code [C]}. */
    public int memberState() { return lowerState + chunks; }

    public CorticalModule lower() { return areas.lower(); }

    public CorticalModule upper() { return areas.upper(); }

    /** The input buffer {@code [item][batch]}; write it before each {@link #step}. */
    public float[] input() { return input; }

    /** Every activity 0. Nothing else resets: the weights are frozen, or learned and kept with their compensation. */
    public void reset() {
        java.util.Arrays.fill(areas.lower().state(), 0f);
        java.util.Arrays.fill(areas.upper().state(), 0f);
    }

    /** One simultaneous explicit Euler step of both areas. */
    public void step(float dt) {
        areas.step(input, dt);
    }

    /** Load member b from a {@link #memberState()} vector. */
    public void load(int b, float[] state) {
        areas.lower().load(b, state, 0);
        areas.upper().load(b, state, lowerState);
    }

    /** Read member b into a {@link #memberState()} vector. */
    public void read(int b, float[] out) {
        areas.lower().read(b, out, 0);
        areas.upper().read(b, out, lowerState);
    }

    /** X_i of member b. */
    public float x(int i, int b) { return areas.lower().state()[xAt * batch + i * batch + b]; }

    /** Y_i of member b. */
    public float y(int i, int b) { return areas.lower().state()[yAt * batch + i * batch + b]; }

    /** C_j of member b. */
    public float c(int j, int b) { return areas.upper().state()[cAt * batch + j * batch + b]; }
}
