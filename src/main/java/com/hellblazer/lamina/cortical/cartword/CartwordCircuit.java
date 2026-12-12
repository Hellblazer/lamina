// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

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
import com.hellblazer.lamina.cortical.pathway.GatedHill;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.HillOfGated;
import com.hellblazer.lamina.cortical.pathway.HillTimesGate;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static com.hellblazer.lamina.cortical.pathway.Source.otherCur;
import static com.hellblazer.lamina.cortical.pathway.Source.otherScratch;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;

/**
 * cARTWORD (Grossberg & Kazerounian 2011, eqs 4-20, pp. 452-455) assembled from the generic laminar parts:
 * a lower area (F, E, C^I: layers 6, 4, 2/3) and an upper area (Y, X, C^L: layers 6, 4, 2/3) joined by a
 * {@link Projection}. Every term of every equation is a pathway record; no equation is written here.
 *
 * <p>The default readings are the print with one reading of the text ({@link UpperParams#published()},
 * {@link CartwordProtocol#AMPLITUDE}): input amplitude 0.1 (OR-2), eq 17's self term {@code |J| f2([C^L]+) Z^L} with the
 * transmitter outside f2 (OR-8), and Z^L (eq 19) depleted by the raw {@code C^L} (OR-18). {@link UpperParams#readingA()} with
 * {@link CartwordProtocol#READING_A_AMPLITUDE} select reading A, the figure-fitted reading of RDR-093 (amplitude 0.05, Z^L depleted by
 * {@code [C^L - gamma_L]+}); {@link UpperParams#printed()} the literal print, {@code |J| f2([C^L Z^L]+)}.
 *
 * <p>Per-member state ({@link #MEMBER_STATE} values) is the lower slab then the upper slab, each laid out
 * {@code [variable][cell]}; the slabs themselves are {@code [variable][cell][batch]}.
 */
public final class CartwordCircuit {

    private static final int N = ChunkCode.ITEMS;
    private static final int C = ChunkCode.CHUNKS;

    // lower slab, per-member slot of each variable's first cell
    public static final int F = 0, E = N, CI = 2 * N, ZYF = 3 * N, ZFE = 4 * N, ZEI = 5 * N; // engineering: slab layout
    public static final int LOWER_STATE = 6 * N; // engineering: slab layout
    // upper slab
    public static final int Y = 0, X = N, ZIY = 2 * N, ZIX = 3 * N, ZXL = 4 * N, CL = 5 * N, ZL = 5 * N + C; // engineering: slab layout
    public static final int UPPER_STATE = 5 * N + 2 * C; // engineering: slab layout
    public static final int MEMBER_STATE = LOWER_STATE + UPPER_STATE;
    // scratch, per-member slots
    static final int S_FSUR = 0, S_ESUR = 1, LOWER_SCRATCH = 2; // engineering: scratch layout
    static final int S_G = 0, S_XSUR = 1, S_TD = 2, S_BJ = 2 + N, S_M = 2 + N + C, UPPER_SCRATCH = 2 + N + 2 * C; // engineering: scratch layout

    private final int batch;
    private final AreaPair areas;
    private final float[] input;

    public CartwordCircuit(int batch) {
        this(batch, LowerParams.published(), UpperParams.published(), GateParams.published());
    }

    public CartwordCircuit(int batch, LowerParams lp, UpperParams up, GateParams gp) {
        this(batch, lp, up, gp, Departures.PRINT);
    }

    /** {@code departures} is {@link Departures#PRINT} for the printed circuit (RDR-100). */
    public CartwordCircuit(int batch, LowerParams lp, UpperParams up, GateParams gp, Departures departures) {
        this.batch = batch;
        this.input = new float[N * batch];
        int B = batch;

        // ---- cross-area pathways ----
        Signal yOut = Signal.hill(lp.gammaY(), lp.hillExponent(), lp.f1Half2(), true); // f1([Y - gamma_Y]+)
        Term topDownF = new GatedHill(lp.topDownGain(), otherCur(Y * B), yOut, ZYF * B,
                                      otherScratch(S_G * B)); // eq 4: 3 G f1([Y-gY]+) Z^YF
        Term ciToY = new Gated(up.driveIY() * up.e(), otherCur(CI * B), ZIY * B); // eq 13
        Term ciToX = new Gated(up.driveIY() * up.e(), otherCur(CI * B), ZIX * B); // eq 15
        Habituated zyf = new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZYF * B, otherCur(Y * B),
                                        Signal.thresholdLinear(lp.gammaY())); // eq 7
        Habituated ziy = new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZIY * B, otherCur(CI * B), Signal.IDENTITY); // eq 14
        Habituated zix = new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZIX * B, otherCur(CI * B), Signal.IDENTITY); // eq 16
        Projection projection = new Projection(new Term[] {ciToY, ciToX}, new Term[] {topDownF},
                                               new Habituated[] {ziy, zix}, new Habituated[] {zyf});
        Term[] bu = projection.bottomUp(), td = projection.topDown();
        Habituated[] buGates = projection.bottomUpGates(), tdGates = projection.topDownGates();

        // ---- lower area ----
        Shunt lowerShunt = new Shunt(lp.decay(), lp.ceiling(), 0f, 1f);
        Term ciOut = new Rectified(1f, cur(CI * B), lp.gammaI()); // [C^I - gamma_I]+
        Layer6 fLayer = new Layer6(F * B, N, lowerShunt,
                                   new Term[] {new Linear(1f, Source.input(0)), // eq 4: I
                                               new Linear(lp.b(), cur(E * B)), // b E
                                               ciOut, td[0]},
                                   new Modulatory[0],
                                   new OffSurround[] {new OffSurround(lp.surroundF(), scratch(S_FSUR * B), new Term[] {ciOut})},
                                   new Habituated[] {tdGates[0]}, RateGate.none(cur(F * B)));
        Term[] eSurTerms = {new Linear(1f, Source.input(0)), new Linear(1f, cur(F * B))};
        Layer4 eLayer = new Layer4(E * B, N, lowerShunt,
                                   new Term[] {new Linear(lp.e(), Source.input(0)), // eq 8: e I
                                               new Gated(lp.e(), cur(F * B), ZFE * B)}, // e F Z^FE
                                   new OffSurround(lp.e(), scratch(S_ESUR * B), eSurTerms),
                                   new Habituated[] {new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZFE * B, cur(F * B),
                                                                    Signal.thresholdLinear(lp.gammaF()))},
                                   RateGate.none(cur(E * B))); // eq 9
        Layer23 ciLayer = new Layer23(CI * B, N, lowerShunt,
                                      new Term[] {new Gated(lp.driveCI(), cur(E * B), ZEI * B), // eq 10
                                                  new Hill(lp.psi(), cur(CI * B),
                                                           Signal.hill(lp.gammaI(), lp.hillExponent(), lp.f2Half2(), true))},
                                      new Term[0],
                                      new Habituated[] {new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZEI * B, cur(E * B),
                                                                       Signal.IDENTITY)},
                                      RateGate.none(cur(CI * B))); // eq 11
        CorticalModule lower = new CorticalModule(LOWER_STATE, LOWER_SCRATCH, batch,
                                        new Total[] {new Total(new Term[] {ciOut}, N, S_FSUR * B),
                                                     new Total(eSurTerms, N, S_ESUR * B)},
                                        new WeightedSum[0], new Masking[0],
                                        new Layer[] {fLayer, eLayer, ciLayer});

        // ---- upper area ----
        Shunt upperShunt = new Shunt(up.decay(), up.ceiling(), 0f, 1f);
        Layer6 yLayer = new Layer6(Y * B, N, upperShunt,
                                   new Term[] {bu[0], new Linear(up.d(), cur(X * B))}, // eq 13
                                   new Modulatory[] {new Modulatory(up.eta(), scratch(S_TD * B))}, new OffSurround[0],
                                   new Habituated[] {buGates[0]}, RateGate.none(cur(Y * B)));
        Term[] xDrives = {bu[1], new Linear(up.e(), cur(Y * B))}; // eq 15
        Layer4 xLayer = new Layer4(X * B, N, upperShunt, xDrives,
                                   new OffSurround(up.surroundX(), scratch(S_XSUR * B), xDrives),
                                   new Habituated[] {buGates[1],
                                                     new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZXL * B, cur(X * B),
                                                                    Signal.IDENTITY)},
                                   RateGate.none(cur(X * B))); // eq 18
        float[] sizes = ChunkCode.sizes();
        Layer23 clLayer = new Layer23(CL * B, C, new Shunt(up.decay(), up.ceiling(), up.chunkFloor(), up.chunkTimeScale()),
                                      new Term[] {new Linear(1f, scratch(S_BJ * B)), // eq 17: b_J
                                                  chunkSelf(up, sizes, B)}, // |J| f2 self-excitation (OR-8)
                                      new Term[] {new Linear(1f, scratch(S_M * B))}, // m_J
                                      new Habituated[] {new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZL * B, cur(CL * B),
                                                                       up.chunkGateThresholded()
                                                                       ? Signal.thresholdLinear(up.gammaL()) // OR-18: [C^L - gamma_L]+
                                                                       : Signal.IDENTITY)},
                                      RateGate.none(cur(CL * B))); // eq 19 as printed: C^L
        float[] buCoef = new float[C];
        for (int j = 0; j < C; j++) {
            buCoef[j] = up.buGain() * departures.buGainScale() / sizes[j];
        }
        Term clOut = new Rectified(1f, cur(CL * B), up.gammaL());
        CorticalModule upper = new CorticalModule(UPPER_STATE, UPPER_SCRATCH, batch,
                                        new Total[] {new Total(new Term[] {clOut}, C, S_G * B), // eq 6
                                                     new Total(xDrives, N, S_XSUR * B)},
                                        new WeightedSum[] {
                                        new WeightedSum(new Hill(1f, cur(CL * B), Signal.hill(up.gammaL(), up.hillExponent(), up.f2Half2(), true)),
                                                        ChunkCode.topDown(up), C, N, S_TD * B), // eq 13 td
                                        new WeightedSum(itemSignal(departures, B),
                                                        ChunkCode.bottomUp(up), buCoef, N, C, S_BJ * B)}, // eq 17 b_J
                                        new Masking[] {new FactoredMasking(new Hill(1f, cur(CL * B),
                                                                         Signal.hill(0f, up.hillExponent(), up.gHalf2(), up.rectifyChunkSignals())),
                                                                   ChunkCode.members(), N, up.maskingIncludesSelf(), S_M * B)}, // eq 17 m_J
                                        new Layer[] {yLayer, xLayer, clLayer});
        this.areas = new AreaPair(lower, upper, projection);
        reset();
    }

    /**
     * Eq 17's self-excitation (OR-8). Reading A, as the prose writes it (p. 455): {@code |J| f2([C^L_J]+) Z^L_J},
     * the transmitter outside f2. The printed alternative: {@code |J| f2([C^L_J Z^L_J]+)}, inside. The signal's
     * rectification is OR-6.
     */
    private static Term chunkSelf(UpperParams up, float[] sizes, int B) {
        Signal f2 = Signal.hill(0f, up.hillExponent(), up.f2Half2(), up.rectifyChunkSignals());
        return up.chunkSelfGateOutside() ? new HillTimesGate(sizes, cur(CL * B), f2, ZL * B)
                                         : new HillOfGated(sizes, cur(CL * B), f2, ZL * B);
    }

    /** Eq 17's item term {@code X_i Z^XL_i}; D1 passes X_i through a Hill signal first ({@link Departures}). */
    private static Term itemSignal(Departures d, int B) {
        float[] ones = new float[N];
        java.util.Arrays.fill(ones, 1f);
        return d.itemSignal() ? new HillTimesGate(ones, cur(X * B),
                                                  Signal.hill(d.itemThreshold(), 2, d.itemHalf2(), true), ZXL * B) // engineering: D1 item signal, exponent as f1, f2, g
                              : new Gated(1f, cur(X * B), ZXL * B);
    }

    public int batch() { return batch; }

    public CorticalModule lower() { return areas.lower(); }

    public CorticalModule upper() { return areas.upper(); }

    public Projection projection() { return areas.projection(); }

    /** The input buffer [item][batch]; write it before each {@link #step}. */
    public float[] input() { return input; }

    /** Activities 0, gates 1 (OR-3). */
    public void reset() {
        CorticalModule lower = areas.lower(), upper = areas.upper();
        java.util.Arrays.fill(lower.state(), 0f);
        java.util.Arrays.fill(upper.state(), 0f);
        lower.fill(ZYF * batch, 3 * N, 1f); // OR-3: gates start at 1 (three lower gates)
        upper.fill(ZIY * batch, 3 * N, 1f); // OR-3: gates start at 1 (three upper item gates)
        upper.fill(ZL * batch, C, 1f);
    }

    /** One simultaneous explicit Euler step of both areas. */
    public void step(float dt) {
        areas.step(input, dt);
    }

    /** Load member b from a {@link #MEMBER_STATE} vector. */
    public void load(int b, float[] state) {
        areas.lower().load(b, state, 0);
        areas.upper().load(b, state, LOWER_STATE);
    }

    /** Read member b into a {@link #MEMBER_STATE} vector. */
    public void read(int b, float[] out) {
        areas.lower().read(b, out, 0);
        areas.upper().read(b, out, LOWER_STATE);
    }

    /** Current value of a lower-slab slot for member b. */
    public float lowerAt(int slot, int b) { return areas.lower().state()[slot * batch + b]; }

    /** Current value of an upper-slab slot for member b. */
    public float upperAt(int slot, int b) { return areas.upper().state()[slot * batch + b]; }
}
