// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import java.util.Random;

/**
 * Grossberg &amp; Pearson (2008) immediate serial recall protocol on a {@link Memory} (the legacy
 * {@link ListParseWorkingMemory}, or the working memory of the kit circuit behind the same interface):
 * list presentation, the recall cue, and the noise / threshold / sort readout (Sections 5.2–5.6,
 * Appendix A.2, Table 3).
 *
 * <p><b>Presentation.</b> Item {@code i} is a pulse of magnitude .1 lasting one simulation time
 * unit (s.t.u., 100 ms), onset at {@code i · IOI}; serial recall uses a 500 ms IOI, 5 s.t.u.
 * The recall cue occurs one IOI after the onset of the last item. A retention interval, if any,
 * is added before the cue with no input (Figure 8c: no rehearsal).
 *
 * <p><b>Readout.</b> Layer 6 activities {@code Y} are recorded 5 s.t.u. after the recall cue.
 * Zero-mean Gaussian noise is added once to each. Repeatedly the largest is selected, compared to
 * the output threshold .165 (omitted if below), and zeroed. A list is correct when every item is
 * recalled in its presented position.
 *
 * <p><b>Noise.</b> Standard deviation .015, as Appendix A.2 states. GP08 prints three readings:
 * "standard deviation .015" (A.2), "variance .015" (Sections 5.1–5.2), "var = .23" (Table 3).
 * Only the A.2 reading reproduces Figures 8a and 8c; variance .015 puts whole-list recall at 55%
 * for two items, and variance .23 at 10%.
 *
 * @author Hal Hildebrand
 */
public final class ListParseSerialRecall {

    /** Input pulse magnitude (Appendix A.2). */
    public static final float PULSE_MAGNITUDE = 0.1f;
    /** Input pulse duration in s.t.u. (Appendix A.2). */
    public static final float PULSE_DURATION = 1f;
    /** Serial recall inter-onset interval in s.t.u., 500 ms (Appendix A.2). */
    public static final float SERIAL_IOI = 5f;
    /** Time from the recall cue to the noisy read of Y, s.t.u. (Appendix A.2). */
    public static final float READ_DELAY = 5f;
    /** Output (omission) threshold on noisy Y (Appendix A.2). */
    public static final float OUTPUT_THRESHOLD = 0.165f;
    /** Noise standard deviation on Y (Appendix A.2). */
    public static final float NOISE_SD = 0.015f;
    /** Simulation time units per second (one s.t.u. = 100 ms). */
    public static final float STU_PER_SECOND = 10f;

    private ListParseSerialRecall() {
    }

    /**
     * What a recall run needs of a working memory: clear it, step it with the item input, read layer 6.
     * {@link ListParseWorkingMemory} implements it; so does the kit subject of the LIST PARSE tests.
     */
    public interface Memory {
        int getCapacity();

        /** Every activity 0. */
        void reset();

        /** One step; {@code input[i]} is {@code I_i}. */
        void step(float[] input, float dt);

        /** Layer 6 activities Y; read, not kept, by the recall protocol. */
        float[] y();
    }

    /**
     * Present {@code length} items to a fresh memory and return the noise-free layer 6 gradient at
     * the read time, {@code READ_DELAY} after the recall cue.
     *
     * @param retentionStu unrehearsed delay inserted before the recall cue, in s.t.u.
     * @param stepsPerStu  Euler steps per s.t.u. (dt = 1 / stepsPerStu)
     */
    public static float[] storedGradient(Memory memory, int length, float retentionStu,
                                         int stepsPerStu) {
        if (length < 1 || length > memory.getCapacity()) {
            throw new IllegalArgumentException("length " + length + " outside 1.." + memory.getCapacity());
        }
        memory.reset();
        float dt = 1f / stepsPerStu;
        int ioiSteps = Math.round(SERIAL_IOI * stepsPerStu);
        int pulseSteps = Math.round(PULSE_DURATION * stepsPerStu);
        long cueStep = (long) length * ioiSteps + Math.round(retentionStu * stepsPerStu);
        long readStep = cueStep + Math.round(READ_DELAY * stepsPerStu);
        float[] input = new float[memory.getCapacity()];
        for (long s = 0; s < readStep; s++) {
            java.util.Arrays.fill(input, 0f);
            long item = s / ioiSteps;
            if (item < length && s - item * ioiSteps < pulseSteps) input[(int) item] = PULSE_MAGNITUDE;
            memory.step(input, dt);
        }
        float[] out = new float[length];
        System.arraycopy(memory.y(), 0, out, 0, length);
        return out;
    }

    /**
     * One recall trial: add noise once, then select by decreasing activity above threshold.
     *
     * @param scratch work array of at least {@code gradient.length}
     * @param recalled receives presented-item indices in recall order
     * @return number of items recalled (the rest were omitted)
     */
    public static int recallTrial(float[] gradient, float noiseSd, float threshold, Random rng,
                                  float[] scratch, int[] recalled) {
        int n = gradient.length;
        for (int i = 0; i < n; i++) scratch[i] = gradient[i] + noiseSd * (float) rng.nextGaussian();
        int count = 0;
        for (int r = 0; r < n; r++) {
            int best = -1;
            float bestV = Float.NEGATIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                if (scratch[i] > bestV) {
                    bestV = scratch[i];
                    best = i;
                }
            }
            if (bestV > threshold) recalled[count++] = best;
            scratch[best] = Float.NEGATIVE_INFINITY;
        }
        return count;
    }

    /** True when every item is recalled in its presented position. */
    public static boolean wholeListCorrect(int[] recalled, int count, int length) {
        if (count != length) return false;
        for (int i = 0; i < length; i++) if (recalled[i] != i) return false;
        return true;
    }

    /** Fraction of {@code trials} noise trials on {@code gradient} that recall the whole list correctly. */
    public static float wholeListAccuracy(float[] gradient, float noiseSd, float threshold, int trials,
                                          Random rng) {
        int n = gradient.length;
        float[] scratch = new float[n];
        int[] recalled = new int[n];
        int correct = 0;
        for (int t = 0; t < trials; t++) {
            int count = recallTrial(gradient, noiseSd, threshold, rng, scratch, recalled);
            if (wholeListCorrect(recalled, count, n)) correct++;
        }
        return (float) correct / trials;
    }
}
