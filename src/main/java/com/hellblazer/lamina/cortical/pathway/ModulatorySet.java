// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/** The {@link Modulatory} terms of a layer, flattened: {@code Σ coef * h * source_i} for a given h = H(x_i). */
public final class ModulatorySet {

    private final float[] coef;
    private final int[] buf, off;

    public ModulatorySet(Modulatory... terms) {
        int n = terms.length;
        coef = new float[n]; buf = new int[n]; off = new int[n];
        for (int t = 0; t < n; t++) {
            coef[t] = terms[t].coef();
            buf[t] = terms[t].source().buffer();
            off[t] = terms[t].source().offset();
        }
    }

    /** Sum of the terms at cell {@code base = i * batch + b}, each multiplied by the Heaviside value h. */
    public float eval(float[][] table, float h, int base) {
        float p = 0f;
        for (int t = 0; t < coef.length; t++) {
            p += coef[t] * h * table[buf[t]][off[t] + base];
        }
        return p;
    }
}
