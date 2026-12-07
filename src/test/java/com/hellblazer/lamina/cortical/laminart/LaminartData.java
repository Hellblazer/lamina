// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads the RDR-095 Phase 0 data files (src/test/resources/com/hellblazer/lamina/cortical/laminart): kernels as
 * gray(64) colormap indices, stimuli as rasters. Formats and provenance: T2 dyad_rdr/095-phase0, Step 2.
 */
public final class LaminartData {

    private LaminartData() {}

    /** A square kernel, row-major, element (a, b) weighting the source at (row + a - n/2, col + b - n/2). */
    public record Kernel(int n, double[] w) {
        double at(int a, int b) { return w[a * n + b]; }

        /** Rotated 90 degrees counterclockwise (the Fig 7 caption's horizontal kernels; the kernels are near point-symmetric). */
        Kernel rot90() {
            var out = new double[n * n];
            for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) out[(n - 1 - b) * n + a] = w[a * n + b];
            return new Kernel(n, out);
        }
    }

    /** How a colormap entry becomes a value: the reading in force, or the Phase 3 sensitivity envelopes. */
    public enum Bin { CENTRE, FLOOR, CEILING, ZERO_AT_HALF }

    /** A kernel file as printed: the colormap range and one gray(64) index per entry, row-major. */
    private record Raw(double cmin, double cmax, int n, int[] idx) {
        double d() { return (cmax - cmin) / 64; }
    }

    private static Raw raw(String name) {
        double cmin = Double.NaN, cmax = Double.NaN;
        int n = -1;
        var vals = new ArrayList<Integer>();
        for (var line : lines("kernels/" + name + ".txt")) {
            var f = line.trim().split("\\s+");
            switch (f[0]) {
                case "cmin" -> cmin = Double.parseDouble(f[1]);
                case "cmax" -> cmax = Double.parseDouble(f[1]);
                case "size" -> n = Integer.parseInt(f[1]);
                default -> {
                    for (var t : f) vals.add(Integer.parseInt(t));
                }
            }
        }
        if (vals.size() != n * n) throw new IllegalStateException(name + ": " + vals.size() + " values for size " + n);
        var idx = new int[n * n];
        for (int i = 0; i < idx.length; i++) idx[i] = vals.get(i);
        return new Raw(cmin, cmax, n, idx);
    }

    /**
     * Kernel from its data file. Reading in force ({@link Bin#CENTRE}): entry 0 is 0 (outside the support, class I),
     * entry i > 0 is cmin + (i + 0.5) d, d = (cmax - cmin) / 64.
     */
    public static Kernel kernel(String name, Bin bin) {
        var raw = raw(name);
        double d = raw.d();
        var w = new double[raw.n * raw.n];
        for (int k = 0; k < w.length; k++) {
            int i = raw.idx[k];
            w[k] = switch (bin) {
                case CENTRE -> i == 0 ? 0 : raw.cmin + (i + .5) * d;
                case FLOOR -> i == 0 ? 0 : raw.cmin + i * d;
                case CEILING -> i == 0 ? 0 : raw.cmin + (i + 1) * d;
                case ZERO_AT_HALF -> raw.cmin + (i + .5) * d;
            };
        }
        return new Kernel(raw.n, w);
    }

    /**
     * RDR-096 power control: the kernel of one data file with every digitized entry drawn uniformly between its
     * {@link Bin#FLOOR} and {@link Bin#CEILING} readings, entry i > 0 at cmin + (i + u) d with u uniform on [0, 1); a
     * zero entry reads 0 and stays 0. Deterministic per (seed, file name), whatever the call order or thread: each file
     * has its own stream, so the eight kernel files of one seed are one draw of the circuit, and the circuit's k = 2
     * kernels are the drawn r1/k1 files rotated, not drawn again. A draw consumes one u per entry, zero entries
     * included, so an entry's value depends on its position and not on how many zeros precede it.
     *
     * @param seed 1 to 8 for the power control; any positive value is accepted
     */
    public static Kernel kernelDraw(String name, int seed) {
        if (seed < 1) throw new IllegalArgumentException("kernel draw seed must be positive: " + seed);
        var raw = raw(name);
        double d = raw.d();
        var rng = new java.util.SplittableRandom(streamSeed(seed, name));
        var w = new double[raw.n * raw.n];
        for (int k = 0; k < w.length; k++) {
            double u = rng.nextDouble();
            int i = raw.idx[k];
            w[k] = i == 0 ? 0 : raw.cmin + (i + u) * d;
        }
        return new Kernel(raw.n, w);
    }

    /** The stream seed of (seed, file name): a fixed mix, so it does not change between JVMs or runs. */
    private static long streamSeed(int seed, String name) {
        long h = 0xCBF29CE484222325L; // FNV-1a over the name's characters
        for (int i = 0; i < name.length(); i++) h = (h ^ name.charAt(i)) * 0x100000001B3L;
        return h ^ (seed * 0x9E3779B97F4A7C15L);
    }

    /** A stimulus raster: rows x cols, row 0 at the top; values as printed (0/1, or grey levels). */
    public record Raster(int rows, int cols, double[] v) {}

    public static Raster stimulus(String name) {
        int rows = -1, cols = -1;
        var vals = new ArrayList<Double>();
        for (var line : lines("stimuli/" + name + ".txt")) {
            var f = line.trim().split("\\s+");
            if (f[0].equals("size")) {
                rows = Integer.parseInt(f[1]);
                cols = Integer.parseInt(f[2]);
            } else {
                for (var t : f) vals.add(Double.parseDouble(t));
            }
        }
        var v = new double[rows * cols];
        for (int i = 0; i < v.length; i++) v[i] = vals.get(i);
        return new Raster(rows, cols, v);
    }

    static List<String> lines(String path) {
        var in = LaminartData.class.getResourceAsStream(path);
        if (in == null) throw new IllegalArgumentException("missing resource " + path);
        try (var r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            var out = new ArrayList<String>();
            for (String l; (l = r.readLine()) != null; ) if (!l.isBlank() && !l.startsWith("#")) out.add(l);
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
