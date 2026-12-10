// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    static LaminartCircuit circuit(LaminartCircuit.Options o) {
        return new LaminartCircuit(new LaminartLattice(12, 40, 2), 1, kernels(), kernels(), o);
    }

    @Test
    void thePrintIsTheDefaultAndMatchesTheCircuitBeforeOptions() {
        assertEquals(PRE_OPTIONS_HASH, hash(new LaminartCircuit(new LaminartLattice(12, 40, 2), 1, kernels(), kernels())));
        assertEquals(PRE_OPTIONS_HASH, hash(circuit(LaminartCircuit.Options.PRINT)));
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
}
