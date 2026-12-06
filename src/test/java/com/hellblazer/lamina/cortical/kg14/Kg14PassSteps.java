// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RDR-094 Step 4: the steps one pass of the 80-trial hold-out takes on the kit at the chosen step. Each trial
 * runs from rest to its crossing ({@link Kg14Readout.Pick#step()}, the horizon t = 30 for no winner). Prints
 * one line per field size: trials and total steps; the pass cost is each size's total times its step cost at
 * B = 1 from {@link Kg14StepBenchmark}. The readout's per-step argmax is outside the step cost, so a pass costs
 * slightly more than the unit. Given the benchmark's JSON result file ({@code -rf json}), it also prints the
 * pass cost: each size's steps times the role-kernel step cost in the {@code toCrossing} window (the steps a
 * pass counts), at B = 1 and B = 3, and how many passes fit in 8 hours at B = 1. Not run by surefire; run with
 * {@code java -cp <test classpath> com.hellblazer.lamina.cortical.kg14.Kg14PassSteps [jmh.json]}.
 */
public final class Kg14PassSteps {

    private Kg14PassSteps() {}

    public static void main(String[] args) throws IOException {
        double dt = Kg14KitTest.STEP;
        Map<Integer, long[]> bySize = new TreeMap<>();
        for (int n = 6; n <= 9; n++) {
            for (Kg14Fixture.Trial t : Kg14Fixture.picks(n)) {
                var circuit = new Kg14Circuit(Kg14Fixture.field(t.seed(), n), 1);
                var pick = Kg14Readout.select(circuit, new int[][] {t.list()}, dt)[0];
                long[] acc = bySize.computeIfAbsent(circuit.chunks(), k -> new long[3]);
                acc[0]++;
                acc[1] += pick.step();
                acc[2] += pick.winner() < 0 ? 1 : 0;
            }
        }
        long trials = 0, steps = 0;
        for (var e : bySize.entrySet()) {
            long[] a = e.getValue();
            System.out.printf("chunks %d: trials %d, steps %d, no winner %d%n", e.getKey(), a[0], a[1], a[2]);
            trials += a[0];
            steps += a[1];
        }
        if (trials != 80) {
            throw new IllegalStateException(trials + " hold-out trials, expected 80");
        }
        System.out.printf("total: trials %d, steps %d%n", trials, steps);
        if (args.length == 0) {
            return;
        }
        Map<String, Double> ns = roleKernelNs(Files.readString(Path.of(args[0])));
        double[] cost = new double[2];
        int[] batches = {1, 3};
        for (var e : bySize.entrySet()) {
            int items = itemsFor(e.getKey());
            StringBuilder line = new StringBuilder("chunks " + e.getKey() + ":");
            for (int q = 0; q < 2; q++) {
                Double perStep = ns.get(items + "/" + batches[q]);
                if (perStep == null) {
                    throw new IllegalStateException("no roleKernel toCrossing score for items " + items + " batch "
                                                    + batches[q]);
                }
                double seconds = e.getValue()[1] * perStep * 1e-9;
                cost[q] += seconds;
                line.append(String.format(" B=%d %.0f ns/step, %.2f s;", batches[q], perStep, seconds));
            }
            System.out.println(line);
        }
        System.out.printf("pass cost: B=1 %.2f s, B=3 %.2f s; passes in 8 h at B=1: %d%n", cost[0], cost[1],
                          (long) (8 * 3600 / cost[0]));
    }

    private static int itemsFor(int chunks) {
        for (int n = 4; n <= 9; n++) {
            if (Kg14Fixture.field(0, n).chunkCount() == chunks) {
                return n;
            }
        }
        throw new IllegalArgumentException("no item count gives " + chunks + " chunks");
    }

    /** "items/batch" to the score of roleKernel in the toCrossing window, from JMH's JSON result file. */
    static Map<String, Double> roleKernelNs(String json) {
        Pattern bench = Pattern.compile("\"benchmark\"\\s*:\\s*\"[^\"]*\\.(\\w+)\"");
        Pattern param = Pattern.compile("\"(batch|items|window)\"\\s*:\\s*\"(\\w+)\"");
        Pattern score = Pattern.compile("\"primaryMetric\"\\s*:\\s*\\{\\s*\"score\"\\s*:\\s*([0-9.eE+-]+)");
        Map<String, Double> out = new HashMap<>();
        for (String entry : json.split("\"jmhVersion\"")) {
            Matcher b = bench.matcher(entry);
            Matcher sc = score.matcher(entry);
            if (!b.find() || !sc.find() || !"roleKernel".equals(b.group(1))) {
                continue;
            }
            Map<String, String> params = new HashMap<>();
            Matcher pm = param.matcher(entry);
            while (pm.find()) {
                params.put(pm.group(1), pm.group(2));
            }
            if ("toCrossing".equals(params.get("window"))) {
                out.put(params.get("items") + "/" + params.get("batch"), Double.parseDouble(sc.group(1)));
            }
        }
        return out;
    }
}
