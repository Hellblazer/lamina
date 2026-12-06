// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The probe's weights and picks (docs/masking-field/kg14-probe/export_fixture.py): the Dirichlet r vectors per
 * seed and item count, and every trial the probe ran (LSODA, reading out1, rectified, the chosen gains).
 */
final class Kg14Fixture {

    /**
     * One probe trial; winner -1 is none by t = 30. {@code rate} is the run's max eq 6 self-derivative times
     * dt, recorded only by the Euler rerun (NaN for the LSODA picks).
     */
    record Trial(int nItems, int seed, int[] list, int winner, int[] set, int[] order, boolean exact, double t,
                 double rate) {}

    private Kg14Fixture() {}

    /** r[s] for s = 2..4 of the probe's field over n items at seed. */
    static double[][] r(int seed, int n) {
        double[][] r = new double[Kg14Params.MAX_LIST + 1][];
        for (String line : lines("r-vectors.txt")) {
            String[] f = line.trim().split("\\s+");
            if (Integer.parseInt(f[0]) == seed && Integer.parseInt(f[1]) == n) {
                int s = Integer.parseInt(f[2]);
                r[s] = new double[s];
                for (int q = 0; q < s; q++) {
                    r[s][q] = Double.parseDouble(f[3 + q]);
                }
            }
        }
        for (int s = 2; s <= Kg14Params.MAX_LIST; s++) {
            if (r[s] == null) {
                throw new IllegalArgumentException("no r[" + s + "] for seed " + seed + ", " + n + " items");
            }
        }
        return r;
    }

    static Kg14Description field(int seed, int n) {
        return Kg14Description.of(n, r(seed, n), Kg14Params.CHOSEN);
    }

    static List<Trial> picks(int n) {
        List<Trial> out = new ArrayList<>();
        for (String line : lines("picks-" + n + ".txt")) {
            String[] f = line.split("\\|");
            out.add(new Trial(n, Integer.parseInt(f[0].trim()), ints(f[1]), Integer.parseInt(f[2].trim()), ints(f[3]),
                              ints(f[4]), Integer.parseInt(f[5].trim()) == 1, Double.parseDouble(f[6].trim()), Double.NaN));
        }
        return out;
    }

    /**
     * The hold-out trials integrated by the probe's equations in explicit Euler, double precision, at the kit's
     * step 2^-8 with the kit's readout ({@code rerun.py holdout 8}): the RDR-094 Step 3 rerun rule's reference.
     */
    static List<Trial> eulerHoldout() {
        List<Trial> out = new ArrayList<>();
        for (String line : lines(EULER_HOLDOUT)) {
            String[] f = line.split("\\|");
            int[] ns = ints(f[0]);
            out.add(new Trial(ns[0], ns[1], ints(f[1]), Integer.parseInt(f[2].trim()), ints(f[3]), ints(f[4]),
                              Integer.parseInt(f[5].trim()) == 1, Double.parseDouble(f[6].trim()),
                              Double.parseDouble(f[7].trim())));
        }
        return out;
    }

    static final String EULER_HOLDOUT = "euler-holdout-8.txt";

    /** The step the Euler hold-out was integrated at, read from the file's header ({@code dt = 2^-K}). */
    static double eulerHoldoutStep() {
        String header = header(EULER_HOLDOUT);
        var m = java.util.regex.Pattern.compile("dt = 2\\^-(\\d+)").matcher(header);
        if (!m.find()) throw new IllegalStateException("no step in header: " + header);
        return Math.scalb(1.0, -Integer.parseInt(m.group(1)));
    }

    /** The probe's W for the field over n items at seed, {@code [item][chunk]}, from weights-n-seed.txt. */
    static float[] probeWeights(int n, int seed, int chunks) {
        float[] w = new float[n * chunks];
        int entries = 0;
        for (String line : lines("weights-" + n + "-" + seed + ".txt")) {
            String[] f = line.trim().split("\\s+");
            int j = Integer.parseInt(f[0]), i = Integer.parseInt(f[1]);
            w[i * chunks + j] = (float) Double.parseDouble(f[2]);
            entries++;
        }
        if (entries == 0) throw new IllegalStateException("no weights for " + n + "/" + seed);
        return w;
    }

    private static String header(String name) {
        var in = Kg14Fixture.class.getResourceAsStream(name);
        if (in == null) throw new IllegalStateException("missing fixture " + name);
        try (var r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return r.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static int[] ints(String s) {
        String t = s.trim();
        return t.isEmpty() ? new int[0] : Arrays.stream(t.split("\\s+")).mapToInt(Integer::parseInt).toArray();
    }

    private static List<String> lines(String name) {
        var in = Kg14Fixture.class.getResourceAsStream(name);
        if (in == null) {
            throw new IllegalStateException("missing fixture " + name);
        }
        try (var r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return r.lines().filter(l -> !l.isBlank() && !l.startsWith("#")).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
