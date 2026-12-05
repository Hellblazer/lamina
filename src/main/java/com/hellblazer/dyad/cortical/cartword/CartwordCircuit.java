// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.cartword;

import com.hellblazer.dyad.cortical.kernel.Signal;
import com.hellblazer.dyad.cortical.layer.Layer;
import com.hellblazer.dyad.cortical.layer.Layer23;
import com.hellblazer.dyad.cortical.layer.Layer4;
import com.hellblazer.dyad.cortical.layer.Layer6;
import com.hellblazer.dyad.cortical.layer.Shunt;
import com.hellblazer.dyad.cortical.module.AreaPair;
import com.hellblazer.dyad.cortical.module.CorticalModule;
import com.hellblazer.dyad.cortical.module.Projection;
import com.hellblazer.dyad.cortical.pathway.Driving;
import com.hellblazer.dyad.cortical.pathway.Habituated;
import com.hellblazer.dyad.cortical.pathway.Masking;
import com.hellblazer.dyad.cortical.pathway.Modulatory;
import com.hellblazer.dyad.cortical.pathway.OffSurround;
import com.hellblazer.dyad.cortical.pathway.Source;
import com.hellblazer.dyad.cortical.pathway.Total;
import com.hellblazer.dyad.cortical.pathway.WeightedSum;

import static com.hellblazer.dyad.cortical.pathway.Source.cur;
import static com.hellblazer.dyad.cortical.pathway.Source.otherCur;
import static com.hellblazer.dyad.cortical.pathway.Source.otherScratch;
import static com.hellblazer.dyad.cortical.pathway.Source.scratch;

/**
 * cARTWORD (Grossberg & Kazerounian 2011, eqs 4-20, pp. 452-455) assembled from the generic laminar parts:
 * a lower area (F, E, C^I: layers 6, 4, 2/3) and an upper area (Y, X, C^L: layers 6, 4, 2/3) joined by a
 * {@link Projection}. Every term of every equation is a pathway record; no equation is written here.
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
        this.batch = batch;
        this.input = new float[N * batch];
        int B = batch;

        // ---- cross-area pathways ----
        Signal yOut = Signal.hill(lp.gammaY(), lp.hillExponent(), lp.f1Half2(), true); // f1([Y - gamma_Y]+)
        Driving topDownF = new Driving(lp.topDownGain(), null, otherCur(Y * B), yOut, ZYF * B, false,
                                       otherScratch(S_G * B)); // eq 4: 3 G f1([Y-gY]+) Z^YF
        Driving ciToY = Driving.gated(up.driveIY() * up.e(), otherCur(CI * B), Signal.IDENTITY, ZIY * B); // eq 13
        Driving ciToX = Driving.gated(up.driveIY() * up.e(), otherCur(CI * B), Signal.IDENTITY, ZIX * B); // eq 15
        Habituated zyf = new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZYF * B, otherCur(Y * B),
                                        Signal.thresholdLinear(lp.gammaY())); // eq 7
        Habituated ziy = new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZIY * B, otherCur(CI * B), Signal.IDENTITY); // eq 14
        Habituated zix = new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZIX * B, otherCur(CI * B), Signal.IDENTITY); // eq 16
        Projection projection = new Projection(new Driving[] {ciToY, ciToX}, new Driving[] {topDownF},
                                               new Habituated[] {ziy, zix}, new Habituated[] {zyf});
        Driving[] bu = projection.bottomUp(), td = projection.topDown();
        Habituated[] buGates = projection.bottomUpGates(), tdGates = projection.topDownGates();

        // ---- lower area ----
        Shunt lowerShunt = new Shunt(lp.decay(), lp.ceiling(), 0f, 1f);
        Driving ciOut = Driving.of(1f, cur(CI * B), Signal.thresholdLinear(lp.gammaI())); // [C^I - gamma_I]+
        Layer6 fLayer = new Layer6(F * B, N, lowerShunt,
                                   new Driving[] {Driving.of(1f, Source.input(0), Signal.IDENTITY), // eq 4: I
                                                  Driving.of(lp.b(), cur(E * B), Signal.IDENTITY), // b E
                                                  ciOut, td[0]},
                                   new Modulatory[0],
                                   new OffSurround[] {new OffSurround(lp.surroundF(), scratch(S_FSUR * B), new Driving[] {ciOut})},
                                   new Habituated[] {tdGates[0]});
        Driving[] eSurTerms = {Driving.of(1f, Source.input(0), Signal.IDENTITY), Driving.of(1f, cur(F * B), Signal.IDENTITY)};
        Layer4 eLayer = new Layer4(E * B, N, lowerShunt,
                                   new Driving[] {Driving.of(lp.e(), Source.input(0), Signal.IDENTITY), // eq 8: e I
                                                  Driving.gated(lp.e(), cur(F * B), Signal.IDENTITY, ZFE * B)}, // e F Z^FE
                                   new OffSurround(lp.e(), scratch(S_ESUR * B), eSurTerms),
                                   new Habituated[] {new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZFE * B, cur(F * B),
                                                                    Signal.thresholdLinear(lp.gammaF()))}); // eq 9
        Layer23 ciLayer = new Layer23(CI * B, N, lowerShunt,
                                      new Driving[] {Driving.gated(lp.driveCI(), cur(E * B), Signal.IDENTITY, ZEI * B), // eq 10
                                                     Driving.of(lp.psi(), cur(CI * B),
                                                                Signal.hill(lp.gammaI(), lp.hillExponent(), lp.f2Half2(), true))},
                                      new Driving[0],
                                      new Habituated[] {new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZEI * B, cur(E * B),
                                                                       Signal.IDENTITY)}); // eq 11
        CorticalModule lower = new CorticalModule(LOWER_STATE, LOWER_SCRATCH, batch,
                                        new Total[] {new Total(new Driving[] {ciOut}, N, S_FSUR * B),
                                                     new Total(eSurTerms, N, S_ESUR * B)},
                                        new WeightedSum[0], new Masking[0],
                                        new Layer[] {fLayer, eLayer, ciLayer});

        // ---- upper area ----
        Shunt upperShunt = new Shunt(up.decay(), up.ceiling(), 0f, 1f);
        Layer6 yLayer = new Layer6(Y * B, N, upperShunt,
                                   new Driving[] {bu[0], Driving.of(up.d(), cur(X * B), Signal.IDENTITY)}, // eq 13
                                   new Modulatory[] {new Modulatory(up.eta(), scratch(S_TD * B))}, new OffSurround[0],
                                   new Habituated[] {buGates[0]});
        Driving[] xDrives = {bu[1], Driving.of(up.e(), cur(Y * B), Signal.IDENTITY)}; // eq 15
        Layer4 xLayer = new Layer4(X * B, N, upperShunt, xDrives,
                                   new OffSurround(up.surroundX(), scratch(S_XSUR * B), xDrives),
                                   new Habituated[] {buGates[1],
                                                     new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZXL * B, cur(X * B),
                                                                    Signal.IDENTITY)}); // eq 18
        float[] sizes = ChunkCode.sizes();
        Layer23 clLayer = new Layer23(CL * B, C, new Shunt(up.decay(), up.ceiling(), up.chunkFloor(), up.chunkTimeScale()),
                                      new Driving[] {Driving.of(1f, scratch(S_BJ * B), Signal.IDENTITY), // eq 17: b_J
                                                     new Driving(1f, sizes, cur(CL * B),
                                                                 Signal.hill(0f, up.hillExponent(), up.f2Half2(), up.rectifyChunkSignals()), ZL * B, true,
                                                                 null)}, // |J| f2([C Z]+)
                                      new Driving[] {Driving.of(1f, scratch(S_M * B), Signal.IDENTITY)}, // m_J
                                      new Habituated[] {new Habituated(gp.eps(), gp.lambda(), gp.mu(), ZL * B, cur(CL * B),
                                                                       Signal.IDENTITY)}); // eq 19
        float[] buCoef = new float[C];
        for (int j = 0; j < C; j++) {
            buCoef[j] = up.buGain() / sizes[j];
        }
        Driving clOut = Driving.of(1f, cur(CL * B), Signal.thresholdLinear(up.gammaL()));
        CorticalModule upper = new CorticalModule(UPPER_STATE, UPPER_SCRATCH, batch,
                                        new Total[] {new Total(new Driving[] {clOut}, C, S_G * B), // eq 6
                                                     new Total(xDrives, N, S_XSUR * B)},
                                        new WeightedSum[] {
                                        new WeightedSum(Driving.of(1f, cur(CL * B), Signal.hill(up.gammaL(), up.hillExponent(), up.f2Half2(), true)),
                                                        ChunkCode.topDown(up), null, C, N, S_TD * B), // eq 13 td
                                        new WeightedSum(Driving.gated(1f, cur(X * B), Signal.IDENTITY, ZXL * B),
                                                        ChunkCode.bottomUp(up), buCoef, N, C, S_BJ * B)}, // eq 17 b_J
                                        new Masking[] {new Masking(Driving.of(1f, cur(CL * B),
                                                                              Signal.hill(0f, up.hillExponent(), up.gHalf2(), up.rectifyChunkSignals())),
                                                                   ChunkCode.maskingKernel(up.maskingIncludesSelf()), C, S_M * B)}, // eq 17 m_J
                                        new Layer[] {yLayer, xLayer, clLayer});
        this.areas = new AreaPair(lower, upper, projection);
        reset();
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
