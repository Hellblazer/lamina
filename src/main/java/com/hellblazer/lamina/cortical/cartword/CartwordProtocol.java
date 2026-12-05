// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import java.util.List;

/**
 * An input protocol and the run readings: item segments in milliseconds, the input amplitude (OR-2), the
 * time unit (OR-1), the step (OR-4), and the noise form (OR-5: deterministic, amplitude/5 to every item).
 * This is the record that holds protocol values (ART-j50p); onsets are read from the figures' input panels.
 */
public record CartwordProtocol(List<Segment> segments, float amplitude, float msPerUnit, float dt) {

    public CartwordProtocol {
        segments = List.copyOf(segments);
        float perMs = 1f / (dt * msPerUnit);
        if (Math.abs(perMs - Math.round(perMs)) > 1e-3f * perMs) { // engineering: steps per ms must be integral so segment edges land on steps
            throw new IllegalArgumentException("1 / (dt * msPerUnit) = " + perMs + " is not an integer");
        }
    }

    /** Steps per millisecond (an integer by construction). */
    public int stepsPerMs() {
        return Math.round(1f / (dt * msPerUnit));
    }

    /** Noise marker for {@link Segment#item}. */
    public static final int NOISE = -1;

    /** Item (0-based) or {@link #NOISE} on [fromMs, toMs). */
    public record Segment(float fromMs, float toMs, int item) {}

    public static final float AMPLITUDE = 0.1f; // OR-2: input amplitude
    public static final float MS_PER_UNIT = 10f; // OR-1: Phase 0 fit, docs/cartword/probe/time_unit_fit.tsv
    public static final float DT = 0.005f; // OR-4: explicit Euler step in model units

    public static CartwordProtocol fig3() {
        return of(new Segment(0f, 50f, 0), new Segment(50f, 100f, 1), new Segment(100f, 150f, 2)); // Fig 3 p. 448 input panel
    }

    public static CartwordProtocol fig5() {
        return of(new Segment(0f, 50f, 0), new Segment(100f, 150f, 2)); // Fig 5 p. 450 input panel
    }

    public static CartwordProtocol fig6() {
        return of(new Segment(0f, 50f, 0), new Segment(50f, 100f, NOISE), new Segment(100f, 150f, 2)); // Fig 6 p. 450 input panel
    }

    public static CartwordProtocol fig7() {
        return of(new Segment(0f, 50f, 0), new Segment(50f, 100f, NOISE), new Segment(100f, 150f, 4)); // Fig 7 p. 451 input panel
    }

    private static CartwordProtocol of(Segment... s) {
        return new CartwordProtocol(List.of(s), AMPLITUDE, MS_PER_UNIT, DT);
    }

    /** Milliseconds at step s, exact at whole and half milliseconds (no accumulated rounding). */
    public float ms(long step) {
        return (float) ((double) step / stepsPerMs());
    }

    /** Write member b's input at time tMs into an input buffer laid out [item][batch]. */
    public void write(float tMs, float[] input, int b, int batch) {
        for (int i = 0; i < ChunkCode.ITEMS; i++) {
            input[i * batch + b] = 0f;
        }
        for (Segment s : segments) {
            if (s.fromMs() <= tMs && tMs < s.toMs()) {
                if (s.item() == NOISE) {
                    for (int i = 0; i < ChunkCode.ITEMS; i++) {
                        input[i * batch + b] += amplitude / ChunkCode.ITEMS;
                    }
                } else {
                    input[s.item() * batch + b] += amplitude;
                }
            }
        }
    }
}
