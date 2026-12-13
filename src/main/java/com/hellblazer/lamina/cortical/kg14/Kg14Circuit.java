// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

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
import com.hellblazer.lamina.cortical.pathway.Gated;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.HillTimesGate;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.LearningLaw;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import java.util.Arrays;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static com.hellblazer.lamina.cortical.pathway.Source.otherScratch;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;

/**
 * The KG14 selective field (Kazerounian &amp; Grossberg 2014, eqs 2, 3, 6, 7, pp. 9-11), learning off, assembled
 * from the laminar kit (RDR-094 Step 3). No equation is written here; every term is a pathway record.
 *
 * <ul>
 *   <li>Eq 2, STORE 2 item activity x ({@link Layer4}): {@code dx_i/dt = (.01 I_i + y_i - x_i X - .7 x_i) I}
 *       with X and I the totals of x and of the input. The additive form ({@code e = 0}, ceiling 1, floor 0,
 *       decay .7): drives {@code .01 I} and {@code y}, off-surround {@code X} (the full total, the cell's own
 *       x included), rate gate {@code 0 + 1 I}.</li>
 *   <li>Eq 3, the copy y ({@link Layer6}): {@code dy_i/dt = 5 (x_i - y_i)(1 - I)}: decay 5, drive {@code 5 x},
 *       rate gate {@code 1 - I}.</li>
 *   <li>Eq 7, the habituative gate Z: {@code dZ_i/dt = .01 (1 - Z_i) - Z_i (.1 x_i + 3 x_i^2)}, a
 *       {@link Habituated} the x layer updates.</li>
 *   <li>Eq 6, the chunks c ({@link Layer23}): {@code 4 dc_J/dt = -.5 c + (1 - c) R (3 Σ_{i∈J} x_i Z_i W_iJ +
 *       30 |J| f(c)) - E (c + F)(L Σ_{k∉J} x_k Z_k + H m_J)}. The bottom-up and feedforward sums are
 *       {@link WeightedSum}s of the gated signal {@code x Z} run in the lower area (they read the items); m_J is
 *       the {@link FactoredMasking} of {@code g(c)}, {@code Σ_K g(c_K)|K|(1 + |K∩J|) / Σ_K |K|(1 + |K∩J|)}, the
 *       chunk J itself included; f and g are Hill signals of {@code [c]+} with exponent 2 and half-maxima .75
 *       and 1.</li>
 * </ul>
 *
 * <p>Readings where the print is silent, fixed here (RDR-094 discoveries 12 and 13): the feedforward
 * off-surround is printed {@code L Σ_{k≠i} x_k Z_k W_kJ} and glossed "which arrives from all working memory cells". Its i
 * is the index of the bottom-up sum, used outside that sum, so the print does not say which item is left out or whether the
 * weight W applies to an item outside J. It admits an all-cells reading weighted by W_kJ and RDR-094's reading as inhibition
 * from the items outside a chunk's set, which is the one built: every item outside J inhibiting with weight 1 (the probe's {@code out1}); f and g take {@code [c]+}; the
 * gains E, F, L, H, printed nowhere, are {@link Kg14Params#CHOSEN}, calibrated on the probe. The paper's
 * Figure 6A is not reproduced.
 *
 * <p>The pool of the masking term is the printed one unless a {@link Kg14Selection} says otherwise (lamina-377): the
 * printed field is the default of every constructor without one, and its trajectory is bit-identical to what it was
 * before the option existed ({@code Kg14BitIdentityTest}).
 *
 * <p>The chunk gates ({@link Kg14Gates}, RDR-103 Phase 1) are off in every constructor without one, and the field is
 * then the print, bit for bit. On, each chunk J carries a habituative gate {@code z_J} of its own activity, {@code
 * dz_J/dt = eps (1 - z_J) - z_J (lambda [c_J]+ + mu [c_J]+^2)} (GM00 eq A5, constants of eq 7, unscaled by eq 6's
 * factor 4), and the self-excitation of eq 6 becomes {@code R D |J| f(c_J) z_J}. Departure 1: KG14 prints the self
 * term ungated, GM00 eq A2 and GK11 eq 17 gate it. Departure 2: the gate's signal is {@code [c]+}. The chunk layer is
 * z's only writer. A learning law with the gates on is refused (RDR-103 Key Discovery 20).
 *
 * <p>Per-member state is the lower slab {@code [x][y][Z]} then the upper slab {@code [c]}, or {@code [c][z]} with the
 * gates on, each laid out {@code [variable][cell]}; the slabs are {@code [variable][cell][batch]}. c is at offset 0 of
 * the upper slab either way.
 */
public final class Kg14Circuit {

    private final Kg14Description description;
    private final int items;
    private final int chunks;
    private final int batch;
    private final AreaPair areas;
    private final InstarLaw law;
    private final float[] input;
    private final Kg14Gates gates;

    // lower slab and scratch: per-member slot of each variable's first cell
    private final int xAt = 0;
    private final int yAt;
    private final int zAt;
    private final int lowerState;
    private static final int S_ITOT = 0; // engineering: scratch layout
    private static final int S_XTOT = 1; // engineering: scratch layout
    private static final int S_BU = 2; // engineering: scratch layout
    private final int sFf;
    // upper slab and scratch
    private final int cAt = 0;
    private final int zcAt; // the chunk gates' first cell when they are on (the upper slab is [c][z]), else unused
    private static final int S_M = 0; // engineering: scratch layout

    /** The frozen field: learning off, as before K60. */
    public Kg14Circuit(Kg14Description d, int batch) {
        this(d, batch, null, Kg14Selection.PRINTED);
    }

    /** The frozen field with a masking pool other than the printed one (lamina-377). */
    public Kg14Circuit(Kg14Description d, int batch, Kg14Selection selection) {
        this(d, batch, null, selection);
    }

    /**
     * @param learning the precision of eq 12's weight update (kit record K60), or null for frozen weights; a law
     *                 attached refuses batch above 1
     */
    public Kg14Circuit(Kg14Description d, int batch, Precision learning) {
        this(d, batch, learning, Kg14Selection.PRINTED);
    }

    /**
     * @param learning  the precision of eq 12's weight update (kit record K60), or null for frozen weights; a law
     *                  attached refuses batch above 1
     * @param selection the pool of eq 6's masking term; {@link Kg14Selection#PRINTED} is the print
     */
    public Kg14Circuit(Kg14Description d, int batch, Precision learning, Kg14Selection selection) {
        this(d, batch, learning, selection, Kg14Params.LEARNING_RATE);
    }

    /**
     * Eq 12's rate other than the printed one: an engineering departure (RDR-100, lamina-fs7.22). The printed alpha is
     * {@link Kg14Params#LEARNING_RATE}, the default of every constructor without a rate.
     *
     * @param alpha the instar rate of eq 12, positive; used only when {@code learning} is not null
     */
    public Kg14Circuit(Kg14Description d, int batch, Precision learning, float alpha) {
        this(d, batch, learning, Kg14Selection.PRINTED, alpha);
    }

    /** {@link #Kg14Circuit(Kg14Description, int, Precision, float)} with a masking pool other than the printed one. */
    public Kg14Circuit(Kg14Description d, int batch, Precision learning, Kg14Selection selection, float alpha) {
        this(d, batch, learning, selection, alpha, Kg14Gates.OFF);
    }

    /** The frozen printed field with the per-chunk gate option (RDR-103 Phase 1). */
    public Kg14Circuit(Kg14Description d, int batch, Kg14Gates gates) {
        this(d, batch, null, Kg14Selection.PRINTED, Kg14Params.LEARNING_RATE, gates);
    }

    /**
     * The canonical constructor.
     *
     * @param gates the per-chunk gate option; on with a learning law is refused (RDR-103 Key Discovery 20)
     */
    public Kg14Circuit(Kg14Description d, int batch, Precision learning, Kg14Selection selection, float alpha,
                       Kg14Gates gates) {
        java.util.Objects.requireNonNull(gates, "gates");
        if (gates.on() && learning != null) {
            throw new IllegalArgumentException("the chunk gates are refused with a learning law (RDR-103 Key Discovery 20)");
        }
        this.gates = gates;
        if (!(alpha > 0f) || Float.isInfinite(alpha)) {
            throw new IllegalArgumentException("alpha " + alpha);
        }
        java.util.Objects.requireNonNull(d, "description");
        java.util.Objects.requireNonNull(selection, "selection");
        if (batch < 1) {
            throw new IllegalArgumentException("batch " + batch);
        }
        this.description = d;
        this.items = d.items();
        this.chunks = d.chunkCount();
        this.batch = batch;
        this.input = new float[items * batch];
        this.yAt = items;
        this.zAt = 2 * items; // engineering: slab layout, x then y then Z
        this.lowerState = 3 * items; // engineering: slab layout, x then y then Z
        this.sFf = S_BU + chunks;
        this.zcAt = chunks; // engineering: slab layout, c then z
        int B = batch, n = items, nc = chunks;
        Kg14Params p = d.params();

        // ---- lower area: x (eq 2), y (eq 3), Z (eq 7), and the two sums of eq 6 over x Z ----
        Layer4 xLayer = new Layer4(xAt * B, n, new Shunt(Kg14Params.X_DECAY, 1f, 0f, 1f, 0f),
                                   new Term[] {new Linear(Kg14Params.X_INPUT, Source.input(0)), new Linear(1f, cur(yAt * B))},
                                   new OffSurround(1f, scratch(S_XTOT * B), new Term[0]),
                                   new Habituated[] {new Habituated(Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU,
                                                                    zAt * B, cur(xAt * B), Signal.IDENTITY)},
                                   new RateGate(scratch(S_ITOT * B), 0f, 1f));
        Layer6 yLayer = new Layer6(yAt * B, n, new Shunt(Kg14Params.Y_RATE, 1f, 0f, 1f, 0f),
                                   new Term[] {new Linear(Kg14Params.Y_RATE, cur(xAt * B))}, new Modulatory[0],
                                   new OffSurround[0], new Habituated[0], new RateGate(scratch(S_ITOT * B), 1f, -1f));
        Term xz = new Gated(1f, cur(xAt * B), zAt * B);
        SparseRows weights = SparseRows.fromDense(d.w(), n, nc);
        CorticalModule lower = new CorticalModule(
            lowerState, S_BU + 2 * nc, batch, // engineering: scratch layout, the two totals then two sums of nc
            new Total[] {new Total(new Term[] {new Linear(1f, Source.input(0))}, n, S_ITOT * B),
                         new Total(new Term[] {new Linear(1f, cur(xAt * B))}, n, S_XTOT * B)},
            new WeightedSum[] {new WeightedSum(xz, weights, S_BU * B),
                               new WeightedSum(xz, d.complement(), n, nc, sFf * B)},
            new Masking[0], new Layer[] {xLayer, yLayer});

        // ---- upper area: c (eq 6) and its masking ----
        Signal f = Signal.hill(0f, Kg14Params.SIGNAL_EXPONENT, Kg14Params.F0 * Kg14Params.F0, true);
        Signal g = Signal.hill(0f, Kg14Params.SIGNAL_EXPONENT, Kg14Params.G0 * Kg14Params.G0, true);
        float[] selfCoef = new float[nc];
        for (int j = 0; j < nc; j++) {
            selfCoef[j] = Kg14Params.R * Kg14Params.D * d.chunkSize(j); // R D |J|
        }
        // gates on: the self term R D |J| f(c_J) times z_J (departure 1) and dz_J/dt = eps (1 - z_J) - z_J (lambda [c_J]+ + mu [c_J]+^2), GM00 eq A5, unscaled by eq 6's factor 4
        boolean gated = gates.on();
        Term self = gated ? new HillTimesGate(selfCoef, cur(cAt * B), f, zcAt * B) : new Hill(selfCoef, cur(cAt * B), f);
        Habituated[] chunkGates = gated ? new Habituated[] {new Habituated(gates.eps(), gates.lambda(), gates.mu(), zcAt * B,
                                                                           cur(cAt * B), Signal.thresholdLinear(0f))}
                                        : new Habituated[0];
        Layer23 cLayer = new Layer23(cAt * B, nc, new Shunt(Kg14Params.A, 1f, p.f(), Kg14Params.TIME_SCALE, 1f),
                                     new Term[] {new Linear(Kg14Params.R * Kg14Params.B, otherScratch(S_BU * B)), self},
                                     new Term[] {new Linear(p.e() * p.l(), otherScratch(sFf * B)),
                                                 new Linear(p.e() * p.h(), scratch(S_M * B))},
                                     chunkGates, RateGate.none(cur(cAt * B)));
        CorticalModule upper = new CorticalModule(gated ? 2 * nc : nc, nc, batch, new Total[0], new WeightedSum[0], // engineering: slab layout, c then z
                                                  new Masking[] {selection.masking(new Hill(1f, cur(cAt * B), g), d,
                                                                                   S_M * B)},
                                                  new Layer[] {cLayer});
        // eq 12, p. 011: dW_ij/dt = alpha f(c_j) [(1 - W_ij) x_i - W_ij sum_{k != i} x_k], the sum over every item (eq 13: x_i / sum x), f of eq 9 (the c signal)
        this.law = learning == null ? null
                                    : new InstarLaw(alpha, 1f, 1f, f, cAt, xAt, weights,
                                                    new float[weights.value().length], learning);
        this.areas = new AreaPair(lower, upper,
                                  new Projection(new Term[0], new Term[0], new Habituated[0], new Habituated[0]), null,
                                  law == null ? new LearningLaw[0] : new LearningLaw[] {law});
        reset();
    }

    public Kg14Description description() { return description; }

    /** Eq 12 on this field, or null when the weights are frozen. */
    public InstarLaw law() { return law; }

    /** Whether the step is staged (K57); the KG14 field has no chain and no equilibrium population. */
    public boolean staged() { return areas.staged(); }

    public int batch() { return batch; }

    public int items() { return items; }

    public int chunks() { return chunks; }

    /** Per-member state size: {@code [x][y][Z]} then {@code [c]}, or {@code [c][z]} with the gates on. */
    public int memberState() { return lowerState + (gates.on() ? 2 : 1) * chunks; } // engineering: slab layout, c then z

    /** The gate option this field was built with. */
    public Kg14Gates gates() { return gates; }

    /** The chunk gate z_J of member b (RDR-103); 1 when the gates are off. Z_i of the items is {@link #z}. */
    public float chunkGate(int j, int b) { return gates.on() ? areas.upper().state()[zcAt * batch + j * batch + b] : 1f; }

    public CorticalModule lower() { return areas.lower(); }

    public CorticalModule upper() { return areas.upper(); }

    /** The input buffer {@code [item][batch]}; write it before each {@link #step}. */
    public float[] input() { return input; }

    /** Rest: every activity 0 and every gate Z at its maximum 1. The weights are frozen. */
    public void reset() {
        Arrays.fill(areas.lower().state(), 0f);
        Arrays.fill(areas.upper().state(), 0f);
        areas.lower().fill(zAt * batch, items, 1f);
        if (gates.on()) {
            areas.upper().fill(zcAt * batch, chunks, 1f);
        }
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

    /** x_i of member b. */
    public float x(int i, int b) { return areas.lower().state()[xAt * batch + i * batch + b]; }

    /** y_i of member b. */
    public float y(int i, int b) { return areas.lower().state()[yAt * batch + i * batch + b]; }

    /** Z_i of member b. */
    public float z(int i, int b) { return areas.lower().state()[zAt * batch + i * batch + b]; }

    /** The bottom-up sum {@code Σ_{i∈J} x_i Z_i W_iJ} of member b, of the state the last step read. */
    public float bottomUp(int j, int b) { return areas.lower().scratch()[S_BU * batch + j * batch + b]; }

    /** The feedforward sum {@code Σ_{k∉J} x_k Z_k} of member b, of the state the last step read. */
    public float feedforward(int j, int b) { return areas.lower().scratch()[sFf * batch + j * batch + b]; }

    /** The masking m_J of member b, of the state the last step read. */
    public float masking(int j, int b) { return areas.upper().scratch()[S_M * batch + j * batch + b]; }

    /** c_J of member b. */
    public float c(int j, int b) { return areas.upper().state()[cAt * batch + j * batch + b]; }
}
