// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

/**
 * The constants of the KG14-shaped selective field (Kazerounian &amp; Grossberg 2014, Frontiers in Psychology
 * 5:1053, eqs 1-10, pp. 9-11), learning off. The printed constants are statics; the four gains the paper
 * prints nowhere (E, F, L, H) are the record, and {@link #CHOSEN} is the point RDR-094 discovery 13 chose by
 * its pre-declared rule (T2 {@code dyad_rdr/094-measure-5-kg14-calibration-result}), as the decimals the probe
 * ran.
 *
 * @param e masking gain E
 * @param f inhibitory floor F
 * @param l feedforward off-surround gain L
 * @param h masking-field gain H
 */
public record Kg14Params(float e, float f, float l, float h) {

    public static final float ALPHA = 0.75f; // eq 1 p. 009: pulse duration
    public static final float BETA = 0.75f; // eq 1 p. 009: inter-pulse interval
    public static final float X_INPUT = 0.01f; // eq 2 p. 009: bottom-up input (p. 010's 0.1 is a misprint, measure 4)
    public static final float X_DECAY = 0.7f; // eq 2 p. 009
    public static final float Y_RATE = 5f; // eq 3 p. 010
    public static final float A = 0.5f; // eq 6 p. 010: chunk decay
    public static final float B = 3f; // eq 6 p. 010: bottom-up gain
    public static final float TIME_SCALE = 4f; // eq 6 p. 010: 4 dc/dt
    public static final float D = 30f; // eq 6 p. 011: self-excitation per item
    public static final float R = 1f; // eq 6 p. 010: R_j = 1 without learning (section 6.2.1)
    public static final float EPS = 0.01f; // eq 7 p. 010
    public static final float LAMBDA = 0.1f; // eq 7 p. 010
    public static final float MU = 3f; // eq 7 p. 010
    public static final float LEARNING_RATE = 0.001f; // eq 12 p. 12 (alpha value in section 7.2, p. 15)
    public static final double P = 3 / (10 * Math.sqrt(3)); // eq 8 p. 010; value p. 011: fluctuation coefficient p
    public static final float F0 = 0.75f; // eq 9 p. 011: half-maximum of f
    public static final float G0 = 1f; // eq 10 p. 011: half-maximum of g
    public static final int SIGNAL_EXPONENT = 2; // eq 9 p. 011: f and g are w^2 / (w^2 + half^2)
    public static final float THRESHOLD = 0.2f; // eq 11 p. 012: a chunk above it is selected
    public static final int MAX_LIST = 4; // engineering: the print's maximal list length, four (p. 008 item 5 counting rule; section 7.1)
    /** The longest list a {@link Kg14Description} accepts: KG14 prints chunks of 1 to {@link #MAX_LIST} items; lamina-qio's recall bar has lists of 5. */
    public static final int LIST_CAP = 5; // engineering: lamina-qio, the print simulates no list of 5 (section 7.1)
    public static final double T_END = 30; // engineering: the probe's horizon; no crossing by then is no winner

    /** E = 1, F = 10, H = 562.341, L = 17.7828 (RDR-094 discovery 13). */
    public static final Kg14Params CHOSEN = new Kg14Params(1f, 10f, 17.7828f, 562.341f); // engineering: calibrated, RDR-094 discovery 13

    public Kg14Params {
        if (!(e > 0f) || !(f >= 0f) || !(l >= 0f) || !(h >= 0f) || !Float.isFinite(e + f + l + h)) {
            throw new IllegalArgumentException("E " + e + ", F " + f + ", L " + l + ", H " + h);
        }
    }
}
