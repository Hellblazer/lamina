// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-n9v: {@link LaminartCircuit.Options}. The print is the default and leaves the circuit bit for bit as it was before
 * the options existed; each lever changes the state.
 */
class LaminartCircuitOptionsTest {

    /** A state hash of the kit after 400 steps on a synthetic kernel set, taken from the circuit before Options existed (HEAD, 2026-12-09). */
    static final long PRE_OPTIONS_HASH = -4870029238002924070L;

    static LaminartKernels kernels() {
        return new LaminartKernels(2, (r, k, dr, dc) -> (r == k ? 1 : .3) * Math.exp(-(dr * dr + dc * dc) / 4.) * .2,
                                   (r, k, dr, dc) -> (r == k ? .8 : .2) * Math.exp(-(dr * dr + dc * dc) / 6.) * .1, 4,
                                   (r, k, dr, dc) -> Math.exp(-(dr * dr + dc * dc) / 8.) * .15 * (dc == 0 ? .2 : 1));
    }

    static long hash(LaminartCircuit c) { return hash(c, .25f, 400); }

    static long hash(LaminartCircuit c, float strength, int steps) {
        float[] im = new float[12 * 40];
        for (int col = 8; col < 30; col++) {
            im[5 * 40 + col] = strength;
            im[6 * 40 + col] = strength;
        }
        c.stimulus(im, 0, .02f, 5.5f, 10f);
        for (int s = 0; s < steps; s++) c.step(.1f);
        long h = 1125899906842597L;
        for (float v : c.v1().state()) h = 31 * h + Float.floatToIntBits(v);
        for (float v : c.v2().state()) h = 31 * h + Float.floatToIntBits(v);
        return h;
    }

    /** The strong run's hash and the largest z any V1 and any V2 cell reached at any step (the F(z) paths are live when both pass PRINT's Gamma). */
    record StrongRun(long hash, float maxV1Z, float maxV2Z) {}

    /**
     * Strength 1, 1500 steps of 0.1, attention on (peak .02 at row 5.5, column 10, the stimulus call of {@link #hash}); the hash is
     * {@link #hash}'s and the maxima are read through {@code stateOffsets()[3]} (V1 z) and {@code v2StateOffsets()[1]} (V2 z).
     */
    static StrongRun strongRun(LaminartCircuit c) {
        float[] im = new float[12 * 40];
        for (int col = 8; col < 30; col++) {
            im[5 * 40 + col] = 1f;
            im[6 * 40 + col] = 1f;
        }
        c.stimulus(im, 0, .02f, 5.5f, 10f);
        int z1 = c.stateOffsets()[3], z2 = c.v2StateOffsets()[1], nk = 12 * 40 * 2;
        float m1 = 0f, m2 = 0f;
        for (int s = 0; s < 1500; s++) {
            c.step(.1f);
            for (int i = 0; i < nk; i++) {
                m1 = Math.max(m1, c.v1().state()[z1 + i]);
                m2 = Math.max(m2, c.v2().state()[z2 + i]);
            }
        }
        long h = 1125899906842597L;
        for (float v : c.v1().state()) h = 31 * h + Float.floatToIntBits(v);
        for (float v : c.v2().state()) h = 31 * h + Float.floatToIntBits(v);
        return new StrongRun(h, m1, m2);
    }

    static LaminartCircuit circuit(LaminartCircuit.Options o) {
        return new LaminartCircuit(new LaminartLattice(12, 40, 2), 1, kernels(), kernels(), o);
    }

    @Test
    void thePrintIsTheDefaultAndMatchesTheCircuitBeforeOptions() {
        assertEquals(PRE_OPTIONS_HASH, hash(new LaminartCircuit(new LaminartLattice(12, 40, 2), 1, kernels(), kernels())));
        assertEquals(PRE_OPTIONS_HASH, hash(circuit(LaminartCircuit.Options.PRINT)));
    }

    /** The second K = 2 pin (lamina-82r.1), taken from HEAD 0f69d52 before any production change; see {@link #strongRun}. */
    static final long STRONG_HASH = -1901003875542845631L; // max V1 z 0.467, max V2 z 0.478 on that run

    /**
     * Eq 13's Gamma of the hashed run: PRINT's, eq 14's 0.2. The 0.2582 of the core5-cg4 setting (RDR-101 line 51) is that
     * setting's, not this run's, which uses {@link LaminartCircuit.Options#PRINT}.
     */
    static final float GAMMA = LaminartCircuit.Options.PRINT.gamma();

    @Test
    void theStrongRunPassesGammaInV1AndV2AndIsPinned() {
        var run = strongRun(circuit(LaminartCircuit.Options.PRINT));
        assertTrue(run.maxV1Z() > GAMMA, "V1 z never passed Gamma: " + run.maxV1Z());
        assertTrue(run.maxV2Z() > GAMMA, "V2 z never passed Gamma: " + run.maxV2Z());
        assertEquals(STRONG_HASH, run.hash());
    }

    @Test
    void eachLeverChangesTheState() {
        var p = LaminartCircuit.Options.PRINT;
        var levers = java.util.List.of(p.withWPlusScale(.5f), p.withWMinusScale(2f), p.withHV1Scale(.8f), p.withHV2Scale(.8f), p.withTPlusV1Scale(.8f),
                                       p.withTPlusV2Scale(.4f), p.withTMinusScale(1.3f), p.withPsi(.7f), p.withGamma(.3f), p.withLambda(1f), p.withPhi(3f),
                                       p.withCGain(4f));
        long base = hash(circuit(p), 1f, 1500); // strong enough that V2's z passes Gamma, so every lever acts
        for (var o : levers) assertNotEquals(base, hash(circuit(o), 1f, 1500), "a lever left the state unchanged: " + o);
    }

    @Test
    void anOptionMustBeFiniteAndNotNegative() {
        assertThrows(IllegalArgumentException.class, () -> LaminartCircuit.Options.PRINT.withPsi(-1f));
        assertThrows(IllegalArgumentException.class, () -> LaminartCircuit.Options.PRINT.withGamma(Float.NaN));
    }

    @Test
    void theKitHarnessMapsASettingToOptionsAndRefusesLeversTheKitLacks() {
        var o = LaminartCapabilityKit.options(LaminartCapability.parse("x:wp=.5,wm=3,cg=17,lam=.99,h1=.94,h2=.93,tp1=.78,tp2=.63,psi=.55,gam=.26,tm=1.17,phi=2.2"));
        assertEquals(.5f, o.wPlusScale());
        assertEquals(3f, o.wMinusScale());
        assertEquals(.94f, o.hV1Scale());
        assertEquals(.93f, o.hV2Scale());
        assertEquals(.78f, o.tPlusV1Scale());
        assertEquals(.63f, o.tPlusV2Scale());
        assertEquals(17f, o.cGain());
        assertEquals(LaminartCircuit.Options.PRINT, LaminartCapabilityKit.options(Setting.PRINT));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapabilityKit.options(LaminartCapability.parse("x:wrap=1")));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapabilityKit.options(LaminartCapability.parse("x:sp=10")));
    }

    static LaminartCircuit crossCircuit(LaminartCircuit.CrossOrientation cross) {
        return new LaminartCircuit(new LaminartLattice(12, 40, 2), 1, kernels(), kernels(), LaminartCircuit.Options.PRINT, cross);
    }

    /** RDR-101 Step 1: both K = 2 hashes pass unchanged through the constructor that takes a CrossOrientation, with cross == null. */
    @Test
    void bothPinnedHashesPassThroughTheCrossOrientationConstructor() {
        assertEquals(PRE_OPTIONS_HASH, hash(crossCircuit(null)), "the 400-step hash at strength 0.25");
        var run = strongRun(crossCircuit(null));
        assertTrue(run.maxV1Z() > GAMMA && run.maxV2Z() > GAMMA, "z passes Gamma in V1 and V2");
        assertEquals(STRONG_HASH, run.hash(), "the strength 1, 1500-step hash");
    }

    @Test
    void aCrossOrientationAtTwoPlanesThrows() {
        assertThrows(IllegalArgumentException.class, () -> crossCircuit(new LaminartCircuit.CrossOrientation(2.5f, 0f)));
        assertThrows(IllegalArgumentException.class, () -> crossCircuit(new LaminartCircuit.CrossOrientation(0f, 0f)), "even an all-zero cross is not null");
    }

    @Test
    void aCrossOrientationGainMustBeFiniteAndNotNegative() {
        assertThrows(IllegalArgumentException.class, () -> new LaminartCircuit.CrossOrientation(-1f, 0f));
        assertThrows(IllegalArgumentException.class, () -> new LaminartCircuit.CrossOrientation(2.5f, Float.NaN));
    }
}
