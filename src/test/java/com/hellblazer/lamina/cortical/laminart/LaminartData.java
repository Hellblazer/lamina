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

    /**
     * Kernel from its data file. Reading in force ({@link Bin#CENTRE}): entry 0 is 0 (outside the support, class I),
     * entry i > 0 is cmin + (i + 0.5) d, d = (cmax - cmin) / 64.
     */
    public static Kernel kernel(String name, Bin bin) {
        double cmin = Double.NaN, cmax = Double.NaN;
        int n = -1;
        var vals = new ArrayList<Double>();
        for (var line : lines("kernels/" + name + ".txt")) {
            var f = line.trim().split("\\s+");
            switch (f[0]) {
                case "cmin" -> cmin = Double.parseDouble(f[1]);
                case "cmax" -> cmax = Double.parseDouble(f[1]);
                case "size" -> n = Integer.parseInt(f[1]);
                default -> {
                    double d = (cmax - cmin) / 64;
                    for (var t : f) {
                        int i = Integer.parseInt(t);
                        double v = switch (bin) {
                            case CENTRE -> i == 0 ? 0 : cmin + (i + .5) * d;
                            case FLOOR -> i == 0 ? 0 : cmin + i * d;
                            case CEILING -> i == 0 ? 0 : cmin + (i + 1) * d;
                            case ZERO_AT_HALF -> cmin + (i + .5) * d;
                        };
                        vals.add(v);
                    }
                }
            }
        }
        if (vals.size() != n * n) throw new IllegalStateException(name + ": " + vals.size() + " values for size " + n);
        var w = new double[n * n];
        for (int i = 0; i < w.length; i++) w[i] = vals.get(i);
        return new Kernel(n, w);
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
