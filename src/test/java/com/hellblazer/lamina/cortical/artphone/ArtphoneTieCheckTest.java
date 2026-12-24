// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.HIGH;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.LOW;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Anchor.NONE;
import static com.hellblazer.lamina.cortical.artphone.ArtphoneProtocol.Kind.CLUSTER;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

/**
 * lamina-k52: a measurement, not a gate. It reruns the three cluster distributions of {@link ArtphoneReppTest} to see
 * how their boundaries depend on the seeds and on the number of series, under four conditions:
 * <ol type="a">
 *   <li>the original seeds, 8 series;</li>
 *   <li>the original seed formula, 16 series;</li>
 *   <li>the second seed set, 8 series;</li>
 *   <li>the second seed set, 16 series.</li>
 * </ol>
 *
 * <p>The second seed set adds {@value #SEED_OFFSET} to the index {@code 10 d + series + 1} of the original seed
 * formula, for both the trial order and the detection noise. The offset was fixed before the first run.
 *
 * <p>With 16 series the original formula repeats seeds across distributions: series 10 to 15 of distribution d have the
 * seeds of series 0 to 5 of distribution d + 1. The second set, the same formula offset, does too.
 *
 * <p>Condition (a) is the harness check: {@link #run} is a copy of the run of {@link ArtphoneReppTest} with the series
 * count and seed offset as parameters, so it must give the boundaries 50.50, 65.00 and 65.00 ms of that class. Nothing
 * is asserted about (b) to (d) beyond that the run completes and every curve has trials at every silence. The curves go
 * to {@code target/artphone-tie-check.txt} before any assertion.
 */
@Tag("slow")
class ArtphoneTieCheckTest {

    private static final Path REPORT = Path.of("target", "artphone-tie-check.txt");

    private static final int ITEMS = 2;

    private static final long SEED_OFFSET = 1000;

    /** In the order of {@link ArtphoneReppTest}, so that the position here is its distribution index d. */
    private static final List<ArtphoneProtocol.Anchor> ANCHORS = List.of(LOW, NONE, HIGH);

    private record Condition(String name, long offset, int series) {}

    private static final Condition ORIGINAL = new Condition("a", 0, 8);

    private static final List<Condition> CONDITIONS = List.of(ORIGINAL, new Condition("b", 0, 16),
                                                              new Condition("c", SEED_OFFSET, 8),
                                                              new Condition("d", SEED_OFFSET, 16));

    private record Curve(int[] silences, int[] trials, int[] twoStops) {

        double[] proportions() {
            double[] out = new double[silences.length];
            for (int k = 0; k < out.length; k++) {
                out[k] = twoStops[k] / (double) trials[k];
            }
            return out;
        }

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

    private static final Map<Condition, Map<ArtphoneProtocol.Anchor, Curve>> CURVES = new LinkedHashMap<>();

    @BeforeAll
    static void measure() throws IOException {
        Files.deleteIfExists(REPORT);
        for (Condition condition : CONDITIONS) {
            report(format("condition %s: seed offset %d, %d series", condition.name(), condition.offset(),
                          condition.series()));
            Map<ArtphoneProtocol.Anchor, Curve> curves = new LinkedHashMap<>();
            for (int d = 0; d < ANCHORS.size(); d++) {
                long start = System.nanoTime();
                Curve curve = run(condition, d);
                curves.put(ANCHORS.get(d), curve);
                write(condition, d, curve, (System.nanoTime() - start) / 1e9);
            }
            CURVES.put(condition, curves);
        }
    }

    @Test
    void theOriginalSeedsReproduceTheBoundariesOfArtphoneReppTest() {
        double[] expected = { 50.50, 65.00, 65.00 };
        for (int d = 0; d < ANCHORS.size(); d++) {
            Curve curve = CURVES.get(ORIGINAL).get(ANCHORS.get(d));
            assertEquals(expected[d], curve.boundary().orElseThrow(), 0.005, ANCHORS.get(d).name());
        }
    }

    @Test
    void everyCurveHasTrialsAtEverySilence() {
        CURVES.forEach((condition, curves) -> curves.forEach((anchor, curve) -> {
            for (int k = 0; k < curve.silences().length; k++) {
                int silence = curve.silences()[k];
                assertTrue(curve.trials()[k] > 0,
                           () -> format("condition %s, %s: no trial at %d ms", condition.name(), anchor, silence));
            }
        }));
    }

    // ---- the run

    private static long orderSeed(Condition condition, int d, int series) {
        return 1_000_000_007L * (10 * d + series + 1 + condition.offset());
    }

    private static long noiseSeed(Condition condition, int d, int series) {
        return 998_244_353L * (10 * d + series + 1 + condition.offset());
    }

    private static Curve run(Condition condition, int d) {
        ArtphoneProtocol.Distribution distribution = new ArtphoneProtocol.Distribution(CLUSTER, ANCHORS.get(d));
        int members = condition.series();
        ArtphoneParams p = ArtphoneParams.fig7();
        ArtphoneProtocol protocol = new ArtphoneProtocol(p);
        ArtphoneCircuit c = new ArtphoneCircuit(p, ITEMS, members);
        int[] silences = distribution.silences();
        int longest = protocol.trialSteps(protocol.trial(distribution.kind(), silences[silences.length - 1]));

        int[][] series = new int[members][];
        Random[] noise = new Random[members];
        for (int b = 0; b < members; b++) {
            series[b] = distribution.series(new Random(orderSeed(condition, d, b)));
            noise[b] = new Random(noiseSeed(condition, d, b));
        }
        ArtphoneProtocol.Trial[] trial = new ArtphoneProtocol.Trial[members];
        ArtphoneProtocol.Window[] window = new ArtphoneProtocol.Window[members];
        int[] length = new int[members];
        float[][][] u = new float[members][ITEMS][longest];
        int[] trials = new int[silences.length], twoStops = new int[silences.length];

        for (int t = 0; t < ArtphoneProtocol.WARM_UP + ArtphoneProtocol.SCORED; t++) {
            int steps = 0;
            for (int b = 0; b < members; b++) {
                trial[b] = protocol.trial(distribution.kind(), series[b][t]);
                window[b] = protocol.window();
                length[b] = protocol.trialSteps(trial[b]);
                steps = Math.max(steps, length[b]);
                c.resetTrial(b);
            }
            for (int k = 0; k < steps; k++) {
                for (int b = 0; b < members; b++) {
                    protocol.drive(trial[b], k, window[b], c.input(), ITEMS, members, b);
                }
                c.step();
                for (int b = 0; b < members; b++) {
                    if (k < length[b]) {
                        for (int i = 0; i < ITEMS; i++) {
                            u[b][i][k] = c.u(i, b);
                        }
                    }
                }
            }
            if (t < ArtphoneProtocol.WARM_UP) {
                continue;
            }
            for (int b = 0; b < members; b++) {
                int at = Arrays.binarySearch(silences, series[b][t]);
                trials[at]++;
                if (ArtphoneProtocol.twoStop(u[b], length[b], p.theta(), p.sigma(), noise[b])) {
                    twoStops[at]++;
                }
            }
        }
        return new Curve(silences, trials, twoStops);
    }

    // ---- the report

    private static void write(Condition condition, int d, Curve curve, double seconds) {
        int last = condition.series() - 1;
        report(format("%s %s (%.1f s)", CLUSTER, ANCHORS.get(d), seconds));
        report(format("  seeds: trial order %d to %d, noise %d to %d", orderSeed(condition, d, 0),
                      orderSeed(condition, d, last), noiseSeed(condition, d, 0), noiseSeed(condition, d, last)));
        double[] p = curve.proportions();
        for (int k = 0; k < p.length; k++) {
            report(format("  silence %3d ms: %3d trials, %3d two-stop, proportion %.4f", curve.silences()[k],
                          curve.trials()[k], curve.twoStops()[k], p[k]));
        }
        report("  boundary " + curve.boundaryText());
    }

    private static String format(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }

    private static void report(String line) {
        try {
            Files.createDirectories(REPORT.getParent());
            Files.writeString(REPORT, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
