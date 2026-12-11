// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;

/**
 * A public door to the kit circuit of a LAMINART capability setting for other packages' tests (lamina-y7q): the circuit
 * the capability runs build ({@link LaminartCapabilityKit.Kit}), on a lattice of its own size, from a setting spec.
 */
public final class LaminartKitSetting {

    private LaminartKitSetting() {}

    /** The setting of docs/laminart/capability/out/core5-cg4.spec. */
    public static final String CORE5_CG4 = "core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582";

    /** The kit circuit (V1 and V2, batch 1, the spec's K orientations (2 by default), centre-bin kernels) for {@code spec} on rows x cols. */
    public static LaminartCircuit circuit(String spec, int rows, int cols) {
        var st = LaminartCapability.parse(spec);
        int planes = st.orientations();
        return new LaminartCircuit(new LaminartLattice(rows, cols, planes), 1,
                                   LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, false), planes),
                                   LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, true), planes),
                                   LaminartCapabilityKit.options(st), st.cross());
    }

    /** Gamma of the setting (the circuit's own output threshold). */
    public static float gamma(String spec) { return (float) LaminartCapability.parse(spec).extras().gammaF(); }

    /** The time step of the capability runs. */
    public static float dt() { return (float) LaminartCapability.DT; }

    /** The stop rule of the capability runs: largest per-step |dz|/dt. */
    public static float rateTol() { return (float) LaminartCapabilityKit.RATE_TOL; }
}
