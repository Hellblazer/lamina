// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

import java.util.List;
import java.util.OptionalDouble;
import java.util.Random;

/**
 * What is not an equation of the ARTPHONE network (Grossberg, Boardman and Cohen 1997; RDR-108): the pulse
 * schedule, the window of eq 10 (p. 491), the trial series of Fig. 3 (p. 485, OR-6), the detection rule (OR-8) and
 * the boundary (OR-9).
 *
 * <p>Times are whole numbers of steps (OR-3). A step k uses the inputs of its own interval, so a pulse that is on
 * over steps {@code [on, off)} is on for {@code off - on} steps, and the window stays open for tau after step
 * {@code off - 1}. Items are numbered from 0.
 */
public final class ArtphoneProtocol {

    /** Every input lasts this long. */
    public static final int PULSE_MS = 30; // Fig 10 p. 492
    /** Warm-up trials of a series. */
    public static final int WARM_UP = 10; // Fig 3 p. 485
    /** Scored trials of a series. */
    public static final int SCORED = 100; // Fig 3 p. 485
    /** The two-stop proportion that marks the boundary. */
    private static final double HALF = 0.5; // OR-9

    /** A cluster is item 1 then item 2; a geminate is item 1 twice. */
    public enum Kind { CLUSTER, GEMINATE }

    /** No anchor, or a series weighted toward its shortest (LOW) or longest (HIGH) silence. */
    public enum Anchor { NONE, LOW, HIGH }

    /** One input: item {@code item} is on over steps {@code [on, off)}. */
    public record Pulse(int item, int on, int off) {
        public boolean covers(int step) { return step >= on && step < off; }
    }

    /** The inputs of one trial, in order of onset. */
    public record Trial(List<Pulse> pulses) {
        public Trial {
            pulses = List.copyOf(pulses);
            if (pulses.isEmpty()) {
                throw new IllegalArgumentException("a trial has at least one pulse");
            }
        }

        /** The first step at which every input is off for good. */
        public int end() {
            int end = 0;
            for (int k = 0; k < pulses.size(); k++) {
                end = Math.max(end, pulses.get(k).off());
            }
            return end;
        }
    }

    /**
     * The window w(t) of eq 10 (p. 491) for one network: 1 while the total input is at least epsilon and for tau
     * after the last such time, otherwise 0. It counts steps; call {@link #next} once per step.
     */
    public static final class Window {
        private final float epsilon;
        private final int hold;
        private int left;

        private Window(float epsilon, int hold) {
            this.epsilon = epsilon;
            this.hold = hold;
        }

        /** The window value of a step whose total input is {@code totalInput}. */
        public float next(float totalInput) {
            if (totalInput >= epsilon) {
                left = hold;
                return 1f;
            }
            if (left > 0) {
                left--;
                return 1f;
            }
            return 0f;
        }
    }

    private final ArtphoneParams params;
    private final int pulseSteps, holdSteps;

    public ArtphoneProtocol(ArtphoneParams params) {
        this.params = params;
        this.pulseSteps = params.steps(PULSE_MS);
        this.holdSteps = params.steps(params.tauMs());
    }

    /** One input to item 1. */
    public Trial single() {
        return new Trial(List.of(new Pulse(0, 0, pulseSteps)));
    }

    /** Item 1, then item 2 after {@code silenceMs} of silence. */
    public Trial cluster(int silenceMs) {
        return pair(1, silenceMs);
    }

    /** Item 1 twice, {@code silenceMs} of silence between. */
    public Trial geminate(int silenceMs) {
        return pair(0, silenceMs);
    }

    public Trial trial(Kind kind, int silenceMs) {
        return switch (kind) {
            case CLUSTER -> cluster(silenceMs);
            case GEMINATE -> geminate(silenceMs);
        };
    }

    private Trial pair(int second, int silenceMs) {
        int on = pulseSteps + params.steps(silenceMs);
        return new Trial(List.of(new Pulse(0, 0, pulseSteps), new Pulse(second, on, on + pulseSteps)));
    }

    /** A closed window. */
    public Window window() {
        return new Window(params.epsilon(), holdSteps);
    }

    /** The length of a trial: to the close of the window after its last input (OR-7). */
    public int trialSteps(Trial trial) {
        return trial.end() + holdSteps;
    }

    /**
     * Writes member b's column of the input buffer {@code [channel][batch]} of an {@link ArtphoneCircuit} for step
     * {@code step} of a trial: the item inputs, then the window of eq 10 over their total. Call it once per step, in
     * order, with the member's own window; past the trial's end it writes no input and the window runs out.
     */
    public void drive(Trial trial, int step, Window window, float[] input, int items, int batch, int b) {
        for (int i = 0; i < items; i++) {
            input[i * batch + b] = 0f;
        }
        List<Pulse> pulses = trial.pulses();
        for (int k = 0; k < pulses.size(); k++) {
            Pulse pulse = pulses.get(k);
            if (pulse.covers(step)) {
                input[pulse.item() * batch + b] = params.amplitude();
            }
        }
        float total = 0f;
        for (int i = 0; i < items; i++) {
            total += input[i * batch + b];
        }
        input[items * batch + b] = window.next(total);
    }

    // ---- the trial series of Fig. 3

    /** One of the six distributions of silences the paper simulates (Fig. 3 p. 485, OR-6). */
    public record Distribution(Kind kind, Anchor anchor) {

        private static final int CLUSTER_FIRST_MS = 15; // Fig 3 p. 485
        private static final int CLUSTER_STEP_MS = 10; // Fig 3 p. 485
        private static final int GEMINATE_FIRST_MS = 115; // Fig 3 p. 485
        private static final int GEMINATE_STEP_MS = 20; // Fig 3 p. 485
        private static final int VALUES = 11; // Fig 3 p. 485
        private static final int ANCHORED_VALUES = 8; // Fig 3 p. 485
        private static final int WEIGHT_UNANCHORED = 9; // OR-6
        private static final int WEIGHT_ANCHOR = 30; // OR-6
        private static final int WEIGHT_OTHER = 10; // OR-6

        /** The silences in ms, ascending: all 11 with no anchor, else the 8 shortest (LOW) or longest (HIGH). */
        public int[] silences() {
            int first = kind == Kind.CLUSTER ? CLUSTER_FIRST_MS : GEMINATE_FIRST_MS;
            int gap = kind == Kind.CLUSTER ? CLUSTER_STEP_MS : GEMINATE_STEP_MS;
            int[] out = new int[anchor == Anchor.NONE ? VALUES : ANCHORED_VALUES];
            int from = anchor == Anchor.HIGH ? VALUES - ANCHORED_VALUES : 0;
            for (int k = 0; k < out.length; k++) {
                out[k] = first + gap * (from + k);
            }
            return out;
        }

        /**
         * The weights of the draw, one per silence. The anchor value is the shortest silence for LOW and the longest
         * for HIGH, as the corpus note 1.12.311 reads "weighted toward"; OR-6 does not say which it is.
         */
        public int[] weights() {
            int[] out = new int[silences().length];
            for (int k = 0; k < out.length; k++) {
                out[k] = anchor == Anchor.NONE ? WEIGHT_UNANCHORED : WEIGHT_OTHER;
            }
            if (anchor != Anchor.NONE) {
                out[anchor == Anchor.LOW ? 0 : out.length - 1] = WEIGHT_ANCHOR;
            }
            return out;
        }

        /**
         * The silences of one series, in ms: {@link #WARM_UP} warm-up trials that alternate the shortest and longest
         * silence of this distribution, then {@link #SCORED} trials drawn at random with the weights (OR-6).
         */
        public int[] series(Random random) {
            int[] silences = silences(), weights = weights();
            int total = 0;
            for (int weight : weights) {
                total += weight;
            }
            int[] out = new int[WARM_UP + SCORED];
            for (int t = 0; t < WARM_UP; t++) {
                out[t] = silences[t % 2 == 0 ? 0 : silences.length - 1]; // OR-6: shortest and longest alternate
            }
            for (int t = WARM_UP; t < out.length; t++) {
                int draw = random.nextInt(total);
                int k = 0;
                while (draw >= weights[k]) {
                    draw -= weights[k++];
                }
                out[t] = silences[k];
            }
            return out;
        }
    }

    // ---- detection and boundary

    /**
     * The number of responses detected in the first {@code length} samples of one chunk's activity (OR-8). A local
     * maximum plus a Gaussian draw of standard deviation {@code sigma} above {@code theta} is a response. The next
     * local minimum plus its own draw is then a decision too: only if it is below theta can a later maximum count.
     * That one minimum decides; a later minimum does not reopen the chunk. A plateau is one extremum and takes one
     * draw; the ends of the trace are not extrema.
     */
    public static int responses(float[] trace, int length, float theta, float sigma, Random noise) {
        int responses = 0;
        int direction = 0; // the sign of the last change; a level stretch keeps it
        boolean armed = true, troughDue = false;
        for (int k = 1; k < length; k++) {
            float last = trace[k - 1], now = trace[k];
            if (now > last) {
                if (direction < 0 && troughDue) {
                    armed = last + sigma * noise.nextGaussian() < theta;
                    troughDue = false;
                }
                direction = 1;
            } else if (now < last) {
                if (direction > 0 && armed && last + sigma * noise.nextGaussian() > theta) {
                    responses++;
                    armed = false;
                    troughDue = true;
                }
                direction = -1;
            }
        }
        return responses;
    }

    /**
     * Whether a trial is a two-stop trial: at least two responses over its chunks, each chunk's trace read by
     * {@link #responses} in the order given.
     */
    public static boolean twoStop(float[][] chunks, int length, float theta, float sigma, Random noise) {
        int responses = 0;
        for (float[] chunk : chunks) {
            responses += responses(chunk, length, theta, sigma, noise);
        }
        return responses > 1;
    }

    /**
     * The boundary of a psychometric curve (OR-9): the silence at which the two-stop proportion, linearly
     * interpolated between the tested silences, first reaches 50 percent. Empty when it never does. A curve already
     * there at its shortest silence has its boundary at that silence, and {@link #censored} says so: that value is
     * only an upper bound on the crossing.
     *
     * @param silences    the tested silences, ascending
     * @param proportions the two-stop proportion at each
     */
    public static OptionalDouble boundary(int[] silences, double[] proportions) {
        return boundaryOf(silences, proportions);
    }

    /**
     * True when the curve is at or above 50 percent at its shortest silence, so the boundary lies at or below the
     * tested range and {@link #boundary} returns an upper bound, not a measured crossing.
     */
    public static boolean censored(double[] proportions) {
        return proportions.length > 0 && proportions[0] >= HALF;
    }

    private static OptionalDouble boundaryOf(int[] silences, double[] proportions) {
        if (silences.length != proportions.length) {
            throw new IllegalArgumentException(silences.length + " silences, " + proportions.length + " proportions");
        }
        for (double p : proportions) {
            if (Double.isNaN(p)) {
                throw new IllegalArgumentException("a proportion is not a number: a silence with no trials");
            }
        }
        for (int k = 0; k < proportions.length; k++) {
            if (proportions[k] >= HALF) {
                if (k == 0) {
                    return OptionalDouble.of(silences[0]);
                }
                double below = proportions[k - 1];
                double share = (HALF - below) / (proportions[k] - below);
                return OptionalDouble.of(silences[k - 1] + share * (silences[k] - silences[k - 1]));
            }
        }
        return OptionalDouble.empty();
    }
}
