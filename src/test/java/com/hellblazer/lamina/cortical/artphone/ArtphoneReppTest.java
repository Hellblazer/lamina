// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.HIGH;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.LOW;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.NONE;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Kind.CLUSTER;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Kind.GEMINATE;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Random;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * RDR-108 Phase 3 (Steps 7 and 8): the Repp simulations of Grossberg, Boardman and Cohen (1997, Journal of
 * Experimental Psychology: Human Perception and Performance 23, 481-503) on the production {@link ArtphoneCircuit}
 * through {@link ArtphoneProtocol}, at the Fig. 7 set and dt = 0.005 units. Six distributions of silences, eight
 * series each, 10 warm-up and 100 scored trials per series. The eight series of a distribution are the eight members
 * of one batch, run trial by trial in lockstep and padded to the longest trial of the set; a padded member has no
 * input and a closed window, so its r holds. r starts a series at 0 and carries across its trials.
 *
 * <p>Scored, as declared in RDR-108:
 * <ul>
 *   <li>Step 7, each distribution: the time average of r over the open-window time of the scored trials is within 15
 *       percent of {@code 1.9 exp(-s / 256) + 1.25} (eq 11 p. 491), s the mean silence in ms of those trials.</li>
 *   <li>Step 8: the cluster boundaries are ordered low, no, high anchor; the no-anchor cluster boundary is between 30
 *       and 80 ms; each of the six curves is higher at its longest silence than at its shortest. A cluster curve with
 *       no boundary, or a censored one, misses every target that needs it.</li>
 * </ul>
 *
 * <p>Reported and not scored: the three geminate boundaries and their order, the no-anchor geminate minus cluster gap,
 * the levels of the six curves, the trials drawn at each silence and the local maxima of the chunks per trial.
 *
 * <p>These rows are confirmations of the production circuit and not blind tests: simulations outside the kit (RDR-108
 * finding 8) met Step 7 and the cluster targets before this class existed, and the geminate rows were moved from
 * scored to reported with those simulations in hand. The run is not registered and its result is ungraded. The seeds
 * were fixed before the first run. Every measured value goes to {@code target/artphone-repp.txt} before any
 * assertion, each distribution's as it finishes.
 */
@Tag("slow")
class ArtphoneReppTest {

    private static final Path REPORT = Path.of("target", "artphone-repp.txt");

    private static final int ITEMS = 2;
    private static final int SERIES = 8;

    private static final double RATE_TOLERANCE = 0.15;
    private static final double BOUNDARY_FROM_MS = 30, BOUNDARY_TO_MS = 80;

    private static final List<ArtphoneProtocol.Distribution> DISTRIBUTIONS = List.of(
        distribution(CLUSTER, LOW), distribution(CLUSTER, NONE), distribution(CLUSTER, HIGH),
        distribution(GEMINATE, LOW), distribution(GEMINATE, NONE), distribution(GEMINATE, HIGH));

    /** One distribution's measurements over the scored trials of its eight series. */
    private record Result(ArtphoneProtocol.Distribution distribution, int[] silences, int[] trials, int[] twoStops,
                          double meanSilenceMs, double rAverage, double maximaMean, int maximaMax) {

        double[] proportions() {
            double[] out = new double[silences.length];
            for (int k = 0; k < out.length; k++) {
                out[k] = twoStops[k] / (double) trials[k];
            }
            return out;
        }

        /** Eq 11 p. 491 at the mean silence run. */
        double eq11() { return 1.9 * Math.exp(-meanSilenceMs / 256) + 1.25; }

        OptionalDouble boundary() { return ArtphoneProtocol.boundary(silences, proportions()); }

        boolean censored() { return ArtphoneProtocol.censored(proportions()); }

        String boundaryText() {
            OptionalDouble boundary = boundary();
            if (boundary.isEmpty()) {
                return "none";
            }
            return format("%.2f ms", boundary.getAsDouble())
                   + (censored() ? " (censored: at or above 0.5 at the shortest silence, an upper bound)" : "");
        }
    }

    private static final Map<ArtphoneProtocol.Distribution, Result> RESULTS = new LinkedHashMap<>();

    /** All six distributions and the report, before any assertion. */
    @BeforeAll
    static void measure() throws IOException {
        Files.deleteIfExists(REPORT);
        for (int d = 0; d < DISTRIBUTIONS.size(); d++) {
            long start = System.nanoTime();
            Result result = run(d, DISTRIBUTIONS.get(d));
            RESULTS.put(DISTRIBUTIONS.get(d), result);
            write(result, (System.nanoTime() - start) / 1e9);
        }
        summarize();
    }

    static List<ArtphoneProtocol.Distribution> distributions() {
        return DISTRIBUTIONS;
    }

    // ---- Step 7

    @ParameterizedTest
    @MethodSource("distributions")
    void theRateEstimateIsWithin15PercentOfEq11(ArtphoneProtocol.Distribution distribution) {
        Result result = RESULTS.get(distribution);
        double target = result.eq11();
        assertTrue(Math.abs(result.rAverage() - target) <= RATE_TOLERANCE * target,
                   () -> format("%s: r averages %.4f, eq 11 gives %.4f at %.2f ms, %+.2f percent", name(distribution),
                                result.rAverage(), target, result.meanSilenceMs(),
                                100 * (result.rAverage() / target - 1)));
    }

    // ---- Step 8

    @Test
    void theClusterBoundariesAreOrderedLowNoHighAnchor() {
        double low = clusterBoundary(LOW), none = clusterBoundary(NONE), high = clusterBoundary(HIGH);
        assertTrue(low < none && none < high,
                   () -> format("cluster boundaries: low %.2f, none %.2f, high %.2f ms", low, none, high));
    }

    @Test
    void theNoAnchorClusterBoundaryIsBetween30And80Ms() {
        double none = clusterBoundary(NONE);
        assertTrue(none >= BOUNDARY_FROM_MS && none <= BOUNDARY_TO_MS,
                   () -> format("no-anchor cluster boundary %.2f ms", none));
    }

    @ParameterizedTest
    @MethodSource("distributions")
    void theCurveIsHigherAtItsLongestSilenceThanAtItsShortest(ArtphoneProtocol.Distribution distribution) {
        double[] p = RESULTS.get(distribution).proportions();
        assertTrue(p[p.length - 1] > p[0],
                   () -> format("%s: %.3f at the longest silence, %.3f at the shortest", name(distribution),
                                p[p.length - 1], p[0]));
    }

    /** The measured cluster boundary; a failure when the curve has none or only an upper bound. */
    private static double clusterBoundary(ArtphoneProtocol.Anchor anchor) {
        Result result = RESULTS.get(distribution(CLUSTER, anchor));
        OptionalDouble boundary = result.boundary();
        assertTrue(boundary.isPresent() && !result.censored(),
                   () -> name(result.distribution()) + " has no measured boundary: " + result.boundaryText());
        return boundary.getAsDouble();
    }

    // ---- the run

    /** Seed of the trial order of series {@code series} of distribution {@code d}. */
    private static long orderSeed(int d, int series) {
        return 1_000_000_007L * (10 * d + series + 1);
    }

    /** Seed of the detection noise of series {@code series} of distribution {@code d}. */
    private static long noiseSeed(int d, int series) {
        return 998_244_353L * (10 * d + series + 1);
    }

    private static Result run(int d, ArtphoneProtocol.Distribution distribution) {
        ArtphoneParams p = ArtphoneParams.fig7();
        ArtphoneProtocol protocol = new ArtphoneProtocol(p);
        ArtphoneCircuit c = new ArtphoneCircuit(p, ITEMS, SERIES);
        int[] silences = distribution.silences();
        int longest = protocol.trialSteps(protocol.trial(distribution.kind(), silences[silences.length - 1]));

        int[][] series = new int[SERIES][];
        Random[] noise = new Random[SERIES];
        for (int b = 0; b < SERIES; b++) {
            series[b] = distribution.series(new Random(orderSeed(d, b)));
            noise[b] = new Random(noiseSeed(d, b));
        }
        ArtphoneProtocol.Trial[] trial = new ArtphoneProtocol.Trial[SERIES];
        ArtphoneProtocol.Window[] window = new ArtphoneProtocol.Window[SERIES];
        int[] length = new int[SERIES];
        float[][][] u = new float[SERIES][ITEMS][longest];

        int[] trials = new int[silences.length], twoStops = new int[silences.length];
        double rSum = 0, silenceSum = 0;
        long openSteps = 0, maximaSum = 0;
        int maximaMax = 0, scoredTrials = 0;

        for (int t = 0; t < ArtphoneProtocol.WARM_UP + ArtphoneProtocol.SCORED; t++) {
            boolean scored = t >= ArtphoneProtocol.WARM_UP;
            int steps = 0;
            for (int b = 0; b < SERIES; b++) {
                trial[b] = protocol.trial(distribution.kind(), series[b][t]);
                window[b] = protocol.window();
                length[b] = protocol.trialSteps(trial[b]);
                steps = Math.max(steps, length[b]);
                c.resetTrial(b);
            }
            for (int k = 0; k < steps; k++) {
                for (int b = 0; b < SERIES; b++) {
                    protocol.drive(trial[b], k, window[b], c.input(), ITEMS, SERIES, b);
                    if (scored && c.input()[ITEMS * SERIES + b] != 0f) {
                        rSum += c.r(b);
                        openSteps++;
                    }
                }
                c.step();
                for (int b = 0; b < SERIES; b++) {
                    if (k < length[b]) {
                        for (int i = 0; i < ITEMS; i++) {
                            u[b][i][k] = c.u(i, b);
                        }
                    }
                }
            }
            if (!scored) {
                continue;
            }
            for (int b = 0; b < SERIES; b++) {
                int at = Arrays.binarySearch(silences, series[b][t]);
                trials[at]++;
                if (ArtphoneProtocol.twoStop(u[b], length[b], p.theta(), p.sigma(), noise[b])) {
                    twoStops[at]++;
                }
                int maxima = 0;
                for (int i = 0; i < ITEMS; i++) {
                    maxima += maxima(u[b][i], length[b]);
                }
                maximaSum += maxima;
                maximaMax = Math.max(maximaMax, maxima);
                silenceSum += series[b][t];
                scoredTrials++;
            }
        }
        return new Result(distribution, silences, trials, twoStops, silenceSum / scoredTrials, rSum / openSteps,
                          maximaSum / (double) scoredTrials, maximaMax);
    }

    /** Local maxima in the first {@code length} samples, a plateau counted once. A reported count, not a decision. */
    private static int maxima(float[] trace, int length) {
        int maxima = 0, direction = 0;
        for (int k = 1; k < length; k++) {
            if (trace[k] > trace[k - 1]) {
                direction = 1;
            } else if (trace[k] < trace[k - 1]) {
                if (direction > 0) {
                    maxima++;
                }
                direction = -1;
            }
        }
        return maxima;
    }

    // ---- the report

    private static void write(Result r, double seconds) {
        int d = DISTRIBUTIONS.indexOf(r.distribution());
        report(format("%s (%.1f s)", name(r.distribution()), seconds));
        report(format("  seeds: trial order %d to %d, noise %d to %d", orderSeed(d, 0), orderSeed(d, SERIES - 1),
                      noiseSeed(d, 0), noiseSeed(d, SERIES - 1)));
        report(format("  mean silence %.3f ms; r average %.4f; eq 11 %.4f; difference %+.2f percent",
                      r.meanSilenceMs(), r.rAverage(), r.eq11(), 100 * (r.rAverage() / r.eq11() - 1)));
        double[] p = r.proportions();
        for (int k = 0; k < p.length; k++) {
            report(format("  silence %3d ms: %3d trials, %3d two-stop, proportion %.4f", r.silences()[k],
                          r.trials()[k], r.twoStops()[k], p[k]));
        }
        report("  boundary " + r.boundaryText());
        report(format("  local maxima per trial: mean %.3f, max %d", r.maximaMean(), r.maximaMax()));
    }

    private static void summarize() {
        report("summary");
        for (Result r : RESULTS.values()) {
            report("  " + name(r.distribution()) + " boundary " + r.boundaryText());
        }
        report("  cluster boundary order: " + order(CLUSTER));
        report("  geminate boundary order (reported): " + order(GEMINATE));
        OptionalDouble cluster = RESULTS.get(distribution(CLUSTER, NONE)).boundary();
        OptionalDouble geminate = RESULTS.get(distribution(GEMINATE, NONE)).boundary();
        report("  no-anchor geminate minus cluster gap (reported): "
               + (cluster.isPresent() && geminate.isPresent()
                  ? format("%.2f ms", geminate.getAsDouble() - cluster.getAsDouble()) : "no boundary to subtract"));
    }

    /** The anchors of one kind from the shortest boundary to the longest, or why there is no order. */
    private static String order(ArtphoneProtocol.Kind kind) {
        List<Result> results = RESULTS.values().stream().filter(r -> r.distribution().kind() == kind).toList();
        if (results.stream().anyMatch(r -> r.boundary().isEmpty())) {
            return "not defined, a curve has no boundary";
        }
        String order = String.join(", ", results.stream()
                                                .sorted((a, b) -> Double.compare(a.boundary().getAsDouble(),
                                                                                 b.boundary().getAsDouble()))
                                                .map(r -> r.distribution().anchor() + " "
                                                          + format("%.2f", r.boundary().getAsDouble()))
                                                .toList());
        return results.stream().anyMatch(Result::censored) ? order + " (a boundary is censored)" : order;
    }

    private static ArtphoneProtocol.Distribution distribution(ArtphoneProtocol.Kind kind,
                                                              ArtphoneProtocol.Anchor anchor) {
        return new ArtphoneProtocol.Distribution(kind, anchor);
    }

    private static String name(ArtphoneProtocol.Distribution d) {
        return d.kind() + " " + d.anchor();
    }

    private static String format(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }

    private static void report(String line) {
        System.out.println("== artphone " + line);
        try {
            Files.createDirectories(REPORT.getParent());
            Files.writeString(REPORT, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
