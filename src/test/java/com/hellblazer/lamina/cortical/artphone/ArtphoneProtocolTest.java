// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.HIGH;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.LOW;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.NONE;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Kind.CLUSTER;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Kind.GEMINATE;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * RDR-108 Step 2b: the parts of the ARTPHONE protocol that are not equations of the network. The window of eq 10
 * (p. 491), the detection rule (OR-8), the boundary (OR-9) and the trial series of Fig. 3 (OR-6).
 */
class ArtphoneProtocolTest {

    private static final float THETA = 0.22f;

    // ---- the window of eq 10

    @Test
    void theWindowClosesTauAfterAPulseAndReopensAtTheNext() {
        ArtphoneParams params = ArtphoneParams.fig7();
        ArtphoneProtocol protocol = new ArtphoneProtocol(params);
        ArtphoneProtocol.Trial trial = protocol.geminate(500);
        // one model unit is 10 ms and a step is 0.005 units, so 20 steps to the millisecond
        int pulse = 600, tau = 7000, second = pulse + 10000, end = second + pulse + tau;
        assertEquals(end, protocol.trialSteps(trial), "a trial runs to the close of the window (OR-7)");

        int items = 2, batch = 2, b = 1;
        float[] input = new float[(items + 1) * batch];
        ArtphoneProtocol.Window window = protocol.window();
        for (int k = 0; k < end + 100; k++) {
            protocol.drive(trial, k, window, input, items, batch, b);
            boolean pulsing = k < pulse || k >= second && k < second + pulse;
            boolean open = k < pulse + tau || k >= second && k < end;
            assertEquals(pulsing ? params.amplitude() : 0f, input[b], 0f, "item 1 at step " + k);
            assertEquals(0f, input[batch + b], 0f, "item 2 at step " + k);
            assertEquals(open ? 1f : 0f, input[items * batch + b], 0f, "window at step " + k);
            assertEquals(0f, input[0] + input[batch] + input[items * batch], 0f, "member 0 is not written");
        }
    }

    @Test
    void aClusterIsItemOneThenItemTwo() {
        ArtphoneProtocol protocol = new ArtphoneProtocol(ArtphoneParams.fig7());
        assertEquals(List.of(new ArtphoneProtocol.Pulse(0, 0, 600), new ArtphoneProtocol.Pulse(1, 900, 1500)),
                     protocol.cluster(15).pulses());
        assertEquals(List.of(new ArtphoneProtocol.Pulse(0, 0, 600), new ArtphoneProtocol.Pulse(0, 2900, 3500)),
                     protocol.geminate(115).pulses());
        assertEquals(List.of(new ArtphoneProtocol.Pulse(0, 0, 600)), protocol.single().pulses());
        assertEquals(protocol.cluster(45), protocol.trial(CLUSTER, 45));
        assertEquals(protocol.geminate(135), protocol.trial(GEMINATE, 135));
        ArtphoneProtocol coarse = new ArtphoneProtocol(ArtphoneParams.fig7().withDt(0.04f));
        assertThrows(IllegalArgumentException.class, () -> coarse.cluster(15), "15 ms is 37.5 steps of 0.4 ms");
    }

    // ---- detection, OR-8

    @Test
    void oneSuprathresholdPeakIsOneResponse() {
        assertEquals(1, silent(trace(0f, 0.3f, 0f)));
    }

    @Test
    void aTroughBelowThetaGivesTwoResponses() {
        assertEquals(2, silent(trace(0f, 0.3f, 0.1f, 0.3f, 0f)));
    }

    @Test
    void aTroughAboveThetaGivesOneResponse() {
        assertEquals(1, silent(trace(0f, 0.3f, 0.25f, 0.3f, 0f)));
    }

    @Test
    void peaksBelowThetaGiveNone() {
        assertEquals(0, silent(trace(0f, 0.2f, 0.05f, 0.21f, 0f)));
    }

    @Test
    void anUndetectedPeakDoesNotBlockALaterOne() {
        assertEquals(1, silent(trace(0f, 0.15f, 0.1f, 0.3f, 0f)));
    }

    /** OR-8 as written: the one minimum after a detected maximum decides whether a later maximum can count. */
    @Test
    void theNextMinimumAloneDecides() {
        assertEquals(1, silent(trace(0f, 0.3f, 0.25f, 0.3f, 0.1f, 0.3f, 0f)));
    }

    @Test
    void theEndsOfATraceAreNotExtrema() {
        assertEquals(0, silent(trace(0.3f, 0f)), "falling from the start");
        assertEquals(0, silent(trace(0f, 0.3f)), "still rising at the end");
        assertEquals(1, silent(trace(0f, 0.3f, 0f, 0.3f)), "the last rise has no maximum");
    }

    @Test
    void aPlateauIsOneExtremumWithOneDraw() {
        float[] flat = {0f, 0.1f, 0.1f, 0.2f, 0.3f, 0.3f, 0.3f, 0.2f, 0.1f, 0.1f, 0.1f, 0.2f, 0.3f, 0.3f, 0.1f, 0f};
        Constant noise = new Constant(0.0);
        assertEquals(2, ArtphoneProtocol.responses(flat, flat.length, THETA, 0.06f, noise));
        assertEquals(3, noise.draws, "a maximum, a minimum and a maximum; the shelf on the first rise is neither");
    }

    @Test
    void theDrawTimesSigmaIsAddedToThePeakAndToTheTrough() {
        float[] two = trace(0f, 0.2f, 0.18f, 0.2f, 0f);
        assertEquals(0, ArtphoneProtocol.responses(two, two.length, THETA, 0.06f, new Constant(0.0)));
        // one standard deviation up: the peak passes theta, and the trough (0.24) is no longer below it
        assertEquals(1, ArtphoneProtocol.responses(two, two.length, THETA, 0.06f, new Constant(1.0)));
        float[] deep = trace(0f, 0.3f, 0.21f, 0.3f, 0f);
        assertEquals(2, ArtphoneProtocol.responses(deep, deep.length, THETA, 0.06f, new Constant(0.0)));
        assertEquals(1, ArtphoneProtocol.responses(deep, deep.length, THETA, 0.06f, new Constant(0.5)));
    }

    @Test
    void onlyTheFirstLengthSamplesAreRead() {
        float[] two = trace(0f, 0.3f, 0.1f, 0.3f, 0f);
        assertEquals(1, ArtphoneProtocol.responses(two, 20, THETA, 0f, new Random(1L)));
    }

    @Test
    void aTwoStopTrialHasTwoResponsesOverTheChunks() {
        float[] one = trace(0f, 0.3f, 0f), none = trace(0f, 0.1f, 0f), two = trace(0f, 0.3f, 0.1f, 0.3f, 0f);
        Random noise = new Random(1L);
        assertTrue(ArtphoneProtocol.twoStop(new float[][] {one, one}, one.length, THETA, 0f, noise), "cluster");
        assertFalse(ArtphoneProtocol.twoStop(new float[][] {none, one}, one.length, THETA, 0f, noise), "reset");
        assertTrue(ArtphoneProtocol.twoStop(new float[][] {two, new float[two.length]}, two.length, THETA, 0f, noise),
                   "geminate");
    }

    // ---- boundary, OR-9

    @Test
    void theBoundaryIsInterpolatedAtTheFirstCrossing() {
        int[] silences = {15, 25, 35, 45};
        assertEquals(30.0, ArtphoneProtocol.boundary(silences, new double[] {0.1, 0.3, 0.7, 0.9}).orElseThrow(), 1e-12);
        assertEquals(23.0, ArtphoneProtocol.boundary(silences, new double[] {0.1, 0.6, 0.4, 0.8}).orElseThrow(), 1e-12);
        assertEquals(35.0, ArtphoneProtocol.boundary(silences, new double[] {0.1, 0.3, 0.5, 0.9}).orElseThrow(), 1e-12);
        assertEquals(15.0, ArtphoneProtocol.boundary(silences, new double[] {0.6, 0.7, 0.8, 0.9}).orElseThrow(), 0.0,
                     "already there at the shortest silence");
        assertTrue(ArtphoneProtocol.censored(new double[] {0.6, 0.7, 0.8, 0.9}), "an upper bound, not a crossing");
        assertFalse(ArtphoneProtocol.censored(new double[] {0.1, 0.3, 0.7, 0.9}));
    }

    @Test
    void aCurveThatNeverReachesHalfHasNoBoundary() {
        assertEquals(OptionalDouble.empty(),
                     ArtphoneProtocol.boundary(new int[] {15, 25, 35}, new double[] {0.1, 0.3, 0.49}));
    }

    @Test
    void aCurveMustHaveOneProportionPerSilence() {
        assertThrows(IllegalArgumentException.class,
                     () -> ArtphoneProtocol.boundary(new int[] {15, 25}, new double[] {0.1}));
        assertThrows(IllegalArgumentException.class,
                     () -> ArtphoneProtocol.boundary(new int[] {15, 25}, new double[] {0.1, Double.NaN}),
                     "a silence with no trials");
    }

    // ---- the trial series of Fig. 3, OR-6

    @Test
    void theSixDistributionsHaveTheSilencesAndWeightsOfFig3() {
        assertArrayEquals(new int[] {15, 25, 35, 45, 55, 65, 75, 85, 95, 105, 115}, dist(CLUSTER, NONE).silences());
        assertArrayEquals(new int[] {9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9}, dist(CLUSTER, NONE).weights());
        assertArrayEquals(new int[] {15, 25, 35, 45, 55, 65, 75, 85}, dist(CLUSTER, LOW).silences());
        assertArrayEquals(new int[] {30, 10, 10, 10, 10, 10, 10, 10}, dist(CLUSTER, LOW).weights());
        assertArrayEquals(new int[] {45, 55, 65, 75, 85, 95, 105, 115}, dist(CLUSTER, HIGH).silences());
        assertArrayEquals(new int[] {10, 10, 10, 10, 10, 10, 10, 30}, dist(CLUSTER, HIGH).weights());
        assertArrayEquals(new int[] {115, 135, 155, 175, 195, 215, 235, 255, 275, 295, 315},
                          dist(GEMINATE, NONE).silences());
        assertArrayEquals(new int[] {115, 135, 155, 175, 195, 215, 235, 255}, dist(GEMINATE, LOW).silences());
        assertArrayEquals(new int[] {175, 195, 215, 235, 255, 275, 295, 315}, dist(GEMINATE, HIGH).silences());
    }

    @Test
    void aSeriesIsTenAlternatingWarmUpTrialsAndOneHundredDrawn() {
        ArtphoneProtocol.Distribution low = dist(GEMINATE, LOW);
        int[] series = low.series(new Random(5L));
        assertEquals(ArtphoneProtocol.WARM_UP + ArtphoneProtocol.SCORED, series.length);
        for (int k = 0; k < 10; k++) {
            assertEquals(k % 2 == 0 ? 115 : 255, series[k], "warm-up trial " + k);
        }
        List<Integer> allowed = new ArrayList<>();
        for (int s : low.silences()) {
            allowed.add(s);
        }
        for (int k = 10; k < series.length; k++) {
            assertTrue(allowed.contains(series[k]), "trial " + k + " draws " + series[k]);
        }
        assertArrayEquals(series, low.series(new Random(5L)), "a seed fixes the series");
    }

    @Test
    void theDrawFollowsTheWeights() {
        ArtphoneProtocol.Distribution high = dist(CLUSTER, HIGH);
        Random rng = new Random(9L);
        int[] count = new int[116];
        for (int run = 0; run < 1000; run++) {
            int[] series = high.series(rng);
            for (int k = ArtphoneProtocol.WARM_UP; k < series.length; k++) {
                count[series[k]]++;
            }
        }
        for (int i = 0; i < high.silences().length; i++) {
            assertEquals(high.weights()[i] / 100.0, count[high.silences()[i]] / 100_000.0, 0.005,
                         "silence " + high.silences()[i]);
        }
    }

    private static ArtphoneProtocol.Distribution dist(ArtphoneProtocol.Kind kind, ArtphoneProtocol.Anchor anchor) {
        return new ArtphoneProtocol.Distribution(kind, anchor);
    }

    private static int silent(float[] trace) {
        return ArtphoneProtocol.responses(trace, trace.length, THETA, 0f, new Random(1L));
    }

    /** A piecewise linear trace through the given turning points, ten samples to a leg. */
    private static float[] trace(float... points) {
        int leg = 10;
        float[] t = new float[leg * (points.length - 1) + 1];
        t[0] = points[0];
        for (int p = 1; p < points.length; p++) {
            for (int k = 1; k <= leg; k++) {
                t[leg * (p - 1) + k] = k == leg ? points[p] : points[p - 1] + (points[p] - points[p - 1]) * k / leg;
            }
        }
        return t;
    }

    /** A noise source that returns one value and counts its draws. */
    private static final class Constant extends Random {
        private static final long serialVersionUID = 1L;
        private final double value;
        int draws;

        Constant(double value) {
            super(0L);
            this.value = value;
        }

        @Override
        public double nextGaussian() {
            draws++;
            return value;
        }
    }
}
