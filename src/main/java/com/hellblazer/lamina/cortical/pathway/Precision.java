// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * How a learning law adds its increment to a slow weight (kit record K60, RDR-099 "Precision").
 *
 * <p>{@link #COMPENSATED}: the weight is a pair of floats (hi, lo), the update is Kahan's add and the exact value is
 * {@code hi - lo}. {@link #PLAIN_FP32}: {@code hi += inc}; it exists for control (d) and the Phase 4 absorption
 * assertions, where an increment below half an FP32 ulp must be dropped.
 */
public enum Precision {
    COMPENSATED,
    PLAIN_FP32
}
