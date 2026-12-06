// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A population's rate gate (kit record K5): the whole rate of member b is multiplied by
 * {@code g_b = bias + slope * total_b}, after the time scale, so a step is
 * {@code x + dt * (g_b * (shuntRate(...) / timeScale))}, in that order. {@code total} is a per-member scalar the module already
 * holds, read at {@code offset + b} (a {@link Total} in scratch, as {@link OffSurround} reads its total).
 * Kazerounian & Grossberg 2014 eqs 2 and 3: x moves only while an item is on ({@code bias 0, slope 1} on the
 * input total), y only between items ({@code bias 1, slope -1}). The habituative gates a population carries
 * are not gated: their law is separate.
 *
 * <p>{@link #none} is {@code (any own cell, 1, 0)}: {@code 1 + 0 * v} is exactly {@code 1.0f} for every finite
 * v, so an ungated population steps bit for bit as before K5, with no branch in the kernel.
 */
public record RateGate(Source total, float bias, float slope) {

    public RateGate {
        if (!Float.isFinite(bias) || !Float.isFinite(slope)) {
            throw new IllegalArgumentException("rate gate bias and slope must be finite: " + bias + ", " + slope);
        }
    }

    /**
     * No gate: factor exactly 1. The source is read at {@code offset + b} for each member b, so it must start
     * a cell's {@code [batch]} run of finite values, such as {@code Source.cur(offset)} of the layer itself.
     */
    public static RateGate none(Source anyOwnCell) {
        return new RateGate(anyOwnCell, 1f, 0f);
    }
}
