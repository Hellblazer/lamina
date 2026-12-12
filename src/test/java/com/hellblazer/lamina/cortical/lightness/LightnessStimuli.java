// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import java.util.Random;

/**
 * The displays of the capability harness (lamina-8cv). Luminance is reflectance times illumination, I = rho E
 * (Hong and Grossberg 2004, eq B1). Sizes are pixels of the paper's 200 x 200 grid. Gilchrist's displays are not
 * printed in the paper (Figs 9-11 are images), so their geometry here is this harness's reading, recorded in
 * docs/lightness/README.md; the 30:1 illumination of the Mondrian over its surround is printed (section 3.4).
 */
final class LightnessStimuli {

    static final int N = 200;
    /** Illumination of the display field over its surround (section 3.4: "30 times"). */
    static final float FIELD_E = 30f;
    /** Reflectance of the ambient surround in the anchoring displays (this harness's choice). */
    static final float SURROUND_RHO = 0.3f;
    static final float BLACK = 0.03f, WHITE = 0.9f; // reflectances of the darkest and lightest patches (about 3% and 90%)

    /** [r0, r1) x [c0, c1). */
    record Rect(int r0, int r1, int c0, int c1) {
        /** The central half in each direction: the region averaged to read a patch's lightness (section 3.3). */
        Rect interior() {
            int dr = (r1 - r0) / 4, dc = (c1 - c0) / 4;
            return new Rect(r0 + dr, r1 - dr, c0 + dc, c1 - dc);
        }

        float mean(float[] img) {
            double s = 0;
            int n = 0;
            for (int r = r0; r < r1; r++) {
                for (int c = c0; c < c1; c++) {
                    s += img[r * N + c];
                    n++;
                }
            }
            return (float) (s / n);
        }

        float max(float[] img) {
            float m = -Float.MAX_VALUE;
            for (int r = r0; r < r1; r++) {
                for (int c = c0; c < c1; c++) m = Math.max(m, img[r * N + c]);
            }
            return m;
        }

        float min(float[] img) {
            float m = Float.MAX_VALUE;
            for (int r = r0; r < r1; r++) {
                for (int c = c0; c < c1; c++) m = Math.min(m, img[r * N + c]);
            }
            return m;
        }
    }

    /** A luminance image and the regions of interest, with the reflectance of each. */
    record Display(float[] image, Rect[] regions, float[] rho) {
        int indexOf(float reflectance) {
            for (int i = 0; i < rho.length; i++) if (rho[i] == reflectance) return i;
            throw new IllegalArgumentException("no region of reflectance " + reflectance);
        }
    }

    private LightnessStimuli() {}

    static float[] filled(float v) {
        float[] a = new float[N * N];
        java.util.Arrays.fill(a, v);
        return a;
    }

    static void paint(float[] img, Rect r, float lum) {
        for (int i = r.r0(); i < r.r1(); i++) {
            for (int j = r.c0(); j < r.c1(); j++) img[i * N + j] = lum;
        }
    }

    static float logUniform(Random rnd, float lo, float hi) {
        return (float) Math.exp(Math.log(lo) + rnd.nextDouble() * (Math.log(hi) - Math.log(lo)));
    }

    // ---- L1 ----

    /** A random Mondrian reflectance map: a background and 12 overlapping rectangles, reflectances log-uniform in [0.05, 0.9]. */
    static float[] mondrianReflectance(long seed) {
        Random rnd = new Random(seed);
        float[] rho = filled(logUniform(rnd, 0.05f, 0.9f));
        for (int k = 0; k < 12; k++) {
            int h = 20 + rnd.nextInt(51), w = 20 + rnd.nextInt(51);
            int r0 = rnd.nextInt(N - h), c0 = rnd.nextInt(N - w);
            paint(rho, new Rect(r0, r0 + h, c0, c0 + w), logUniform(rnd, 0.05f, 0.9f));
        }
        return rho;
    }

    static float[] scaled(float[] rho, float k) {
        float[] out = new float[rho.length];
        for (int i = 0; i < out.length; i++) out[i] = rho[i] * k;
        return out;
    }

    // ---- L2 ----

    /** A uniform surface rho under illumination E(i) = 1 + g i / (N - 1) along the rows (the shape of Fig 7, B3). */
    static float[] gradient(float rho, float g) {
        float[] out = new float[N * N];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) out[i * N + j] = rho * (1f + g * i / (N - 1));
        }
        return out;
    }

    /** A real reflectance edge across the middle row with the same luminance step as {@link #gradient}: rho below, rho (1 + g) above... under E = 1. */
    static float[] edge(float rho, float g) {
        float[] out = new float[N * N];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) out[i * N + j] = i < N / 2 ? rho : rho * (1f + g);
        }
        return out;
    }

    /**
     * The stimulus of Fig 7 and eqs B2, B3 as printed: two patches of reflectance 0.3 (40 &lt; i &lt; 70 and
     * 130 &lt; i &lt; 160, 85 &lt; j &lt; 115) on 0.1, under E = 1 + i / 125. Region 0 is the left patch (smaller i), region 1 the right.
     */
    static Display fig7() {
        float[] img = new float[N * N];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                boolean patch = ((i > 40 && i < 70) || (i > 130 && i < 160)) && j > 85 && j < 115;
                img[i * N + j] = (patch ? 0.3f : 0.1f) * (1f + i / 125f);
            }
        }
        return new Display(img, new Rect[] {new Rect(41, 70, 86, 115), new Rect(131, 160, 86, 115)}, new float[] {0.3f, 0.3f});
    }

    // ---- L3 ----

    /** Gray ladders of the articulation displays: 2, 5 and 10 patches, always including the darkest and the lightest. */
    static float[] ladder(int count) {
        float[] r = new float[count];
        for (int i = 0; i < count; i++) {
            r[i] = (float) Math.exp(Math.log(BLACK) + (Math.log(WHITE) - Math.log(BLACK)) * i / (count - 1));
        }
        r[0] = BLACK;
        r[count - 1] = WHITE;
        return r;
    }

    private static final Rect FIELD = new Rect(20, 180, 20, 180);

    /** Paint the field E = 30 over a surround of reflectance 0.3 at E = 1. */
    private static float[] fieldOnSurround() {
        return filled(SURROUND_RHO);
    }

    /** A rows x cols tiling of the field with the given reflectances in row-major order, each under E = 30. */
    static Display tiled(int rows, int cols, float[] rho) {
        float[] img = fieldOnSurround();
        Rect[] regions = new Rect[rows * cols];
        int h = (FIELD.r1() - FIELD.r0()) / rows, w = (FIELD.c1() - FIELD.c0()) / cols;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Rect cell = new Rect(FIELD.r0() + r * h, FIELD.r0() + (r + 1) * h, FIELD.c0() + c * w, FIELD.c0() + (c + 1) * w);
                regions[r * cols + c] = cell;
                paint(img, cell, rho[r * cols + c] * FIELD_E);
            }
        }
        return new Display(img, regions, rho.clone());
    }

    static float[] shuffled(float[] a, Random rnd) {
        float[] out = a.clone();
        for (int i = out.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            float t = out[i];
            out[i] = out[j];
            out[j] = t;
        }
        return out;
    }

    /** Cell size of the articulation displays: every count uses it, so a display differs from the next only in how many patches it has. */
    static final int CELL_H = 80, CELL_W = 32;

    /**
     * A rows x cols tiling of cells of {@code h} x {@code w} pixels centred in the image, the given reflectances in row-major order, each
     * under E = 30 over the ambient surround.
     */
    static Display tiledCells(int rows, int cols, int h, int w, float[] rho) {
        float[] img = fieldOnSurround();
        Rect[] regions = new Rect[rows * cols];
        int r0 = (N - rows * h) / 2, c0 = (N - cols * w) / 2;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Rect cell = new Rect(r0 + r * h, r0 + (r + 1) * h, c0 + c * w, c0 + (c + 1) * w);
                regions[r * cols + c] = cell;
                paint(img, cell, rho[r * cols + c] * FIELD_E);
            }
        }
        return new Display(img, regions, rho.clone());
    }

    /**
     * The articulation display of {@code count} patches (1 x 2, 1 x 5 or 2 x 5 cells of {@link #CELL_H} x {@link #CELL_W}), in a random
     * order. The cell is the same at every count: with the field fixed instead, a patch is 160 x 80 at two patches and 80 x 32 at ten, and
     * patch size alone moves the black patch's lightness by 0.16 of white (2 patches, 160 x 80 against 80 x 32, seeds 3000 to 3005).
     */
    static Display articulation(int count, long seed) {
        float[] order = shuffled(ladder(count), new Random(seed));
        return switch (count) {
            case 2 -> tiledCells(1, 2, CELL_H, CELL_W, order);
            case 5 -> tiledCells(1, 5, CELL_H, CELL_W, order);
            case 10 -> tiledCells(2, 5, CELL_H, CELL_W, order);
            default -> throw new IllegalArgumentException("count " + count);
        };
    }

    /** The 10-patch luminance staircase: ten strips in order of reflectance, black to white (Fig 10). */
    static Display staircase10() {
        return tiled(1, 10, ladder(10));
    }

    /** The ten strips of {@link #staircase10} in a random order: the same patches, widths and field, arranged by chance and not by reflectance. */
    static Display shuffledStrips10(long seed) {
        return tiled(1, 10, shuffled(ladder(10), new Random(seed)));
    }

    /** A 5-patch staircase of random intermediate grays between the black and the white, optionally insulated by a 16-pixel frame of reflectance {@code frameRho} (0 for none). */
    static Display insulated(long seed, float frameRho) {
        Random rnd = new Random(seed);
        float[] rho = new float[5];
        rho[0] = BLACK;
        rho[4] = WHITE;
        float[] mid = {logUniform(rnd, 0.05f, 0.9f), logUniform(rnd, 0.05f, 0.9f), logUniform(rnd, 0.05f, 0.9f)};
        java.util.Arrays.sort(mid);
        System.arraycopy(mid, 0, rho, 1, 3);
        float[] img = fieldOnSurround();
        Rect block = new Rect(50, 150, 40, 160);
        if (frameRho > 0f) {
            paint(img, new Rect(block.r0() - 16, block.r1() + 16, block.c0() - 16, block.c1() + 16), frameRho * FIELD_E);
        }
        Rect[] regions = new Rect[5];
        for (int k = 0; k < 5; k++) {
            regions[k] = new Rect(block.r0(), block.r1(), block.c0() + 24 * k, block.c0() + 24 * (k + 1));
            paint(img, regions[k], rho[k] * FIELD_E);
        }
        return new Display(img, regions, rho);
    }

    /**
     * The two-field ganzfeld of Fig 4 and Fig 12: the whole image is two regions of non-zero luminance. Region 0 is
     * the highest (luminance 1) on the left, region 1 (luminance {@code ratio}) on the right and {@code frac} of the width.
     */
    static Display twoField(float ratio, float frac) {
        float[] img = new float[N * N];
        int split = Math.round(N * (1f - frac));
        Rect hi = new Rect(0, N, 0, split), lo = new Rect(0, N, split, N);
        paint(img, hi, 1f);
        paint(img, lo, ratio);
        return new Display(img, new Rect[] {hi, lo}, new float[] {1f, ratio});
    }

    // ---- L4 ----

    /**
     * Simultaneous contrast (Fig 8): two identical gray patches of luminance {@code patch}, the left on a dark
     * surround (luminance {@code dark}) and the right on a light one ({@code light}). Region 0 is the patch on dark.
     */
    static Display simultaneous(float patch, float dark, float light, int size) {
        float[] img = new float[N * N];
        paint(img, new Rect(0, N, 0, N / 2), dark);
        paint(img, new Rect(0, N, N / 2, N), light);
        int half = size / 2;
        Rect left = new Rect(N / 2 - half, N / 2 + half, N / 4 - half, N / 4 + half);
        Rect right = new Rect(N / 2 - half, N / 2 + half, 3 * N / 4 - half, 3 * N / 4 + half);
        paint(img, left, patch);
        paint(img, right, patch);
        return new Display(img, new Rect[] {left, right}, new float[] {patch, patch});
    }
}
